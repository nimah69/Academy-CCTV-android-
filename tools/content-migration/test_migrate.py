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

    def test_unmapped_element_is_not_silently_dropped(self):
        blocks,issues=migrate.convert_blocks("<custom-widget data-x='1'>payload</custom-widget>","t1")
        self.assertTrue(blocks)
        self.assertEqual("html_fragment",blocks[0]["type"])
        self.assertTrue(issues)

    def test_source_inventory_is_auto_discovered(self):
        idx={"chapters":[{"title":"C1","topic_ids":["t1","t2"]}],"topics":[{"html_id":"t1","title":"one"},{"html_id":"t2","title":"two"}]}
        selected=migrate.source_topics(idx)
        self.assertEqual(["t1","t2"],[x["topic"]["html_id"] for x in selected])

    def test_validation_marks_partial_import_for_review(self):
        idx={"counts":{"html_sha256":"a"*64},"chapters":[{"topic_ids":["t1","t2"]}],"topics":[{"html_id":"t1"},{"html_id":"t2"}]}
        bundle={"schema_version":1,"source":{"sha256":"a"*64},"fixture_scope":{},"topics":[{"native_id":"t1","source_content_html_sha256":migrate.sha(""),"blocks":[]}],"migration_audit":{"status":"PASS","review_items":[]}}
        result=migrate.validate(idx,bundle)
        self.assertEqual("NEEDS_REVIEW",result["status"])
        self.assertEqual(1,result["converted_topics"])

if __name__=="__main__": unittest.main()
