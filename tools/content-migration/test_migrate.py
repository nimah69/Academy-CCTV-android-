import hashlib
import tempfile
import unittest
from pathlib import Path

import migrate


class MigrationTests(unittest.TestCase):
    def test_parser_keeps_nested_table_and_text_order(self):
        root=migrate.parse_fragment("<div><h2>Title</h2><table><tr><th>A</th></tr><tr><td>B</td></tr></table><p>End</p></div>")
        self.assertEqual(["Title","AB","End"], [x.text().strip() for x in root.children[0].children if isinstance(x,migrate.Node)])

    def test_script_and_remote_attributes_are_removed(self):
        root=migrate.parse_fragment('<div onclick="x()"><img src="https://example.com/a.png"><script>alert(1)</script><p>safe</p></div>')
        safe=migrate.safe_html(root.children[0])
        self.assertNotIn("onclick",safe); self.assertNotIn("https://",safe); self.assertNotIn("alert(1)",safe)
        self.assertIn("safe",safe)

    def test_blocks_keep_stable_source_hash_and_order(self):
        blocks,issues=migrate.convert_blocks("<h2>Heading</h2><p>Body</p><p>Second</p>","t1")
        self.assertEqual(["heading","paragraph","paragraph"],[b["type"] for b in blocks])
        self.assertEqual([1,2,3],[b["order"] for b in blocks])
        self.assertTrue(all(len(b["raw_sha256"])==64 for b in blocks))
        self.assertEqual([],issues)

    def test_interactive_quiz_and_lab_markup_is_not_duplicated_as_prose(self):
        blocks,issues=migrate.convert_blocks('<div class="exercise"><div class="q">Question?</div><button>A</button></div><div class="lab"><input id="x"></div><p>Lesson text</p>',"t1")
        self.assertEqual(["paragraph"],[x["type"] for x in blocks])
        self.assertEqual("Lesson text",blocks[0]["text"])

    def test_unmapped_element_is_not_silently_dropped(self):
        blocks,issues=migrate.convert_blocks("<custom-widget data-x='1'>payload</custom-widget>","t1")
        self.assertTrue(blocks)
        self.assertEqual("html_fragment",blocks[0]["type"])
        self.assertTrue(issues)

    def test_source_inventory_is_auto_discovered(self):
        idx={"chapters":[{"title":"C1","topic_ids":["t1","t2"]}],"topics":[{"html_id":"t1","title":"one"},{"html_id":"t2","title":"two"}]}
        selected=migrate.source_topics(idx)
        self.assertEqual(["t1","t2"],[x["topic"]["html_id"] for x in selected])

    def test_quiz_adapter_preserves_question_options_and_source_hash(self):
        idx={"quizzes":[{"source_ref":"#t1 .exercise[1]","topic_html_id":"t1","ordinal_in_topic":1,
            "question":"Q?","options":["A","B"],"correct_option_indexes":[1],"explanation":"Why","content_html":"<div>Q</div>"}]}
        result=migrate.convert_quizzes(idx,{"t1"})
        self.assertEqual("quiz:1f51f3638b7ae504",result[0]["native_id"])
        self.assertEqual(["A","B"],result[0]["options"])
        self.assertEqual(migrate.sha("<div>Q</div>"),result[0]["source_content_html_sha256"])

    def test_practice_adapter_preserves_all_answer_kinds_and_omits_visual_payload(self):
        idx={"practice_banks":[{"bank":1,"items":[
            {"id":"p1","t":1,"l":1,"y":"single","h":"S","q":"Q","o":["a"],"a":0,"w":"W","x":"X","s":"","e":0},
            {"id":"p2","t":2,"l":1,"y":"multi","h":"M","q":"Q","o":["a","b"],"a":[0,1],"w":"W","x":"X","s":"","e":0},
            {"id":"p3","t":3,"l":2,"y":"numeric","h":"N","q":"Q","o":None,"a":12,"w":"W","x":"X","s":"","e":[1,"m"]},
            {"id":"p4","t":4,"l":2,"y":"order","h":"O","q":"Q","o":["a","b"],"a":[1,0],"w":"W","x":"X","s":"","e":0},
            {"id":"p5","t":5,"l":1,"y":"spot","h":"P","q":"Q","o":[],"a":"D","w":"W","x":"X","s":"","e":0,"g":"<svg/>"}
        ]}]}
        topics=[{"topic":{"html_id":f"t{i}","learning_number":i}} for i in range(1,6)]
        result=migrate.convert_practices(idx,topics)
        self.assertEqual(["single","multi","numeric","order","spot"],[x["type"] for x in result])
        self.assertEqual([0,1],[x["answer"] for x in result[1:2]][0])
        self.assertEqual([1,"m"],result[2]["numeric_rule"])
        self.assertNotIn("g", result[4]["uninterpreted_source_fields"])
        self.assertEqual("Q", result[4]["prompt"])
        self.assertEqual("W", result[4]["explanation"])

    def test_visual_practice_keeps_text_but_not_svg_payload_in_full_bundle(self):
        source_hash = "a" * 64
        index = {
            "source": {"sha256": source_hash, "bytes": 0, "filename": "source-index.json"},
            "counts": {"html_sha256": source_hash},
            "chapters": [{"title": "C1", "topic_ids": ["t1"]}],
            "topics": [{"html_id": "t1", "learning_number": 1, "content_html": ""}],
            "practice_banks": [{"bank": 8, "items": [
                {"id": "p1", "t": 1, "l": 1, "y": "spot", "h": "تشخیص",
                 "q": "کدام بخش شکل؟", "o": [], "a": "zone-a", "w": "دلیل پاسخ",
                 "x": "خطای رایج", "s": "", "e": 0, "g": "<svg><circle/></svg>"}
            ]}],
            "quizzes": [], "labs": [], "appendices": [],
            "case_scenarios": [], "internal_links": [],
        }
        bundle = migrate.convert(index, None, None, None)
        self.assertEqual(1, len(bundle["practices"]))
        practice = bundle["practices"][0]
        self.assertEqual("کدام بخش شکل؟", practice["prompt"])
        self.assertEqual("دلیل پاسخ", practice["explanation"])
        self.assertEqual("zone-a", practice["answer"])
        self.assertNotIn("g", practice["uninterpreted_source_fields"])

    def test_lab_adapter_extracts_controls_and_does_not_copy_script(self):
        lab={"source_ref":"#t1 .lab[1]","topic_html_id":"t1","ordinal_in_topic":1,"category":"html_controls",
             "title":"Lab","content_html":'<label for="ip">IP</label><input id="ip" value="10.0.0.1"><button id="go">Run</button><script>evil()</script>'}
        result=migrate.convert_lab(lab,[])
        self.assertEqual(["ip","go"],[x["html_id"] for x in result["controls"]])
        self.assertEqual("IP",result["controls"][0]["label"])
        self.assertNotIn("evil()",result["safe_raw_html"])

    def test_native_reference_blocks_use_reader_contract_for_all_kinds(self):
        for kind in ("quiz_ref", "practice_ref", "lab_ref"):
            record={"native_id":f"{kind}:1","source_ref":f"#{kind}"}
            block=migrate.make_reference_block("t1",kind,record,7)
            self.assertEqual(kind,block["type"])
            self.assertEqual(record["native_id"],block["native_ref_id"])
            self.assertEqual(7,block["order"])
            self.assertEqual(migrate.sha(record["source_ref"]),block["raw_sha256"])

    def test_internal_reference_adapter_filters_to_selected_topics(self):
        idx={"internal_links":[{"href":"#t1","source_section_id":"t1","target_id":"t1","label":"one","target_exists":True},
                               {"href":"#t2","source_section_id":"t2","target_id":"t2","label":"two","target_exists":True}]}
        result=migrate.convert_internal_references(idx,{"t1"})
        self.assertEqual(1,len(result))
        self.assertEqual("t1",result[0]["source_section_id"])

    def test_appendix_and_case_scenario_adapters_preserve_source_identity(self):
        idx={"appendices":[{"html_id":"apB","display_label":"پیوست ب","title":"Ports","content_html":"<h2>Ports</h2><p>80</p>"}],
             "case_scenarios":[{"html_id":"ch1","appendix_html_id":"apE","title":"Scenario","full_text":"Full scenario","display_order":1}]}
        appendices,issues=migrate.convert_appendices(idx)
        scenarios=migrate.convert_scenarios(idx)
        self.assertEqual("appendix:apB",appendices[0]["native_id"])
        self.assertEqual("heading",appendices[0]["blocks"][0]["type"])
        self.assertEqual("ch1",scenarios[0]["html_id"])
        self.assertEqual("apE",scenarios[0]["appendix_html_id"])
        self.assertEqual("Full scenario",scenarios[0]["full_text"])
        self.assertEqual([],issues)

    def test_validation_marks_partial_import_for_review(self):
        idx={"counts":{"html_sha256":"a"*64},"chapters":[{"topic_ids":["t1","t2"]}],"topics":[{"html_id":"t1"},{"html_id":"t2"}]}
        bundle={"schema_version":1,"source":{"sha256":"a"*64},"fixture_scope":{},"topics":[{"native_id":"t1","source_content_html_sha256":migrate.sha(""),"blocks":[]}],"migration_audit":{"status":"PASS","review_items":[]}}
        result=migrate.validate(idx,bundle)
        self.assertEqual("NEEDS_REVIEW",result["status"])
        self.assertEqual(1,result["converted_topics"])


    def test_visual_elements_are_explicit_reviewable_figures(self):
        blocks, issues = migrate.convert_blocks('<svg aria-label="Network map"><circle/></svg>', "t1")
        self.assertEqual("figure", blocks[0]["type"])
        self.assertIn("visual_asset_requires_native_asset_pipeline", blocks[0]["omitted_reason"])
        self.assertEqual("svg", issues[0]["tag"])

    def test_callout_preserves_source_classes_and_label(self):
        blocks, issues = migrate.convert_blocks(
            '<div class="tip"><span class="lbl">نکته</span><p>متن آموزشی</p></div>', "t1"
        )
        self.assertEqual("callout", blocks[0]["type"])
        self.assertIn("tip", blocks[0]["classes"])
        self.assertEqual("نکته", blocks[0]["label"])

    def test_loose_text_next_to_a_label_is_kept(self):
        source='<div class="why"><span class="lbl">چرا مهم است</span>متن اصلی <b>درس</b><br>خط دوم</div>'
        blocks,_=migrate.convert_blocks(source,"t1")
        self.assertEqual(["چرا مهم است","متن اصلی درس\nخط دوم"],[x["text"] for x in blocks[0]["children"]])
        self.assertEqual([],migrate.missing_source_text(source,{"blocks":blocks}))

    def test_fidelity_check_reports_lost_text(self):
        self.assertEqual(["body"],migrate.missing_source_text("<div>body</div>",{"blocks":[]}))

    def test_motion_and_style_never_leak_into_text(self):
        blocks,_=migrate.convert_blocks('<div class="motion"><style>@keyframes a{}</style><div class="title">M</div></div><p>x</p>',"t1")
        self.assertEqual(["motion_omitted","paragraph"],[x["type"] for x in blocks])
        self.assertNotIn("keyframes",str([x.get("text") for x in blocks]))

    def test_references_keep_their_source_position(self):
        refs={"quiz_ref":[{"native_id":"quiz:1","source_ref":"#t1 .exercise[1]"}],"lab_ref":[]}
        blocks,issues=migrate.convert_blocks('<p>a</p><div class="exercise">q</div><p>b</p>',"t1",refs)
        self.assertEqual(["paragraph","quiz_ref","paragraph"],[x["type"] for x in blocks])
        self.assertEqual([],issues)

if __name__=="__main__": unittest.main()
