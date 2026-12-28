import gzip
import json
import tempfile
import unittest
from pathlib import Path
import importlib.util

SCRIPT = Path(__file__).with_name("migrate.py")
SPEC = importlib.util.spec_from_file_location("unified_migrate", SCRIPT)
module = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(module)

BUILD_CHAPTERS_PATH = Path(__file__).with_name("build_chapters.py")
BUILD_CHAPTERS_SPEC = importlib.util.spec_from_file_location("build_chapters", BUILD_CHAPTERS_PATH)
build_chapters = importlib.util.module_from_spec(BUILD_CHAPTERS_SPEC)
BUILD_CHAPTERS_SPEC.loader.exec_module(build_chapters)

REGISTRY_GENERATOR_PATH = Path(__file__).with_name("generate_native_registry.py")
REGISTRY_GENERATOR_SPEC = importlib.util.spec_from_file_location("generate_native_registry", REGISTRY_GENERATOR_PATH)
registry_generator = importlib.util.module_from_spec(REGISTRY_GENERATOR_SPEC)
REGISTRY_GENERATOR_SPEC.loader.exec_module(registry_generator)


class ManifestTests(unittest.TestCase):
    def test_inventory_preserves_chapter_and_topic_order(self):
        index = {
            "chapters": [
                {"title": "فصل یک", "topic_ids": ["t1", "t2"]},
                {"title": "فصل دو", "topic_ids": ["t3"]},
            ],
            "topics": [
                {"html_id": "t1", "learning_number": 1},
                {"html_id": "t2", "learning_number": 2},
                {"html_id": "t3", "learning_number": 3},
            ],
            "quizzes": [{"topic_html_id": "t2"}],
            "labs": [{"topic_html_id": "t3"}],
            "practice_banks": [{"items": [{"t": 3}, {"t": 1}]}],
            "appendices": [{"html_id": "apA"}],
            "case_scenarios": [{}, {}],
            "internal_links": [{}, {}, {}],
        }
        data = module.inventory(index)
        self.assertEqual(["t1", "t2"], data["chapters"][0]["topic_ids"])
        self.assertEqual(["t3"], data["chapters"][1]["topic_ids"])
        self.assertEqual({"topics": 3, "quizzes": 1, "practices": 2, "labs": 1}, {
            key: data["totals"][key] for key in ("topics", "quizzes", "practices", "labs")
        })

    def test_manifest_marks_only_fully_present_chapters_converted(self):
        index = {
            "source": {"sha256": "abc"},
            "chapters": [{"title": "A", "topic_ids": ["t1", "t2"]}],
            "topics": [{"html_id": "t1"}, {"html_id": "t2"}],
        }
        manifest = module.build_manifest(index, {"topics": [{"native_id": "t1"}]})
        self.assertEqual("PARTIAL", manifest["inventory"]["chapters"][0]["migration"]["status"])
        self.assertEqual(1, manifest["inventory"]["chapters"][0]["migration"]["converted_topics"])

    def test_complete_record_coverage_detects_missing_visual_practices(self):
        index = {
            "topics": [{"html_id": "t1"}],
            "quizzes": [],
            "practice_banks": [{"items": [{"id": "p1"}]}],
            "labs": [],
            "appendices": [],
            "case_scenarios": [],
        }
        bundle = {"topics": [{"native_id": "t1"}], "quizzes": [], "practices": [],
                  "labs": [], "appendices": [], "scenarios": []}
        errors = module.collection_coverage_errors(index, bundle)
        self.assertTrue(any("practices coverage mismatch" in item for item in errors))
        self.assertTrue(any("practice ID coverage mismatch" in item for item in errors))

    def test_appendix_registry_covers_special_and_generic_modes(self):
        index = {"appendices": [{"html_id": x, "title": x} for x in
                                ("apA", "apB", "apC", "apD", "apE", "apF", "apG", "apH", "apI")]}
        plan = module.inventory(index)["appendices"]
        self.assertEqual(9, len(plan))
        self.assertEqual("build_appendix_a.py", plan[0]["builder"])
        self.assertEqual("existing-packaged-asset", plan[1]["builder"])
        self.assertEqual("build_appendix_static.py", plan[5]["builder"])
        self.assertEqual("build_appendix_h.py", plan[7]["builder"])
        self.assertEqual("validate_appendix_h.py", plan[7]["validator"])

    def test_registry_generator_uses_same_kotlin_pack_name_contract(self):
        self.assertEqual("Chapter01T1Pack", registry_generator.pack_name(1, "t1"))
        self.assertEqual("Chapter28T401Pack", registry_generator.pack_name(28, "t401"))

    def test_chapter_27_maps_all_eight_banks_without_hardcoded_topic_ids(self):
        index = {
            "chapters": [{"topic_ids": []} for _ in range(26)] + [
                {"topic_ids": [f"t{n}" for n in range(364, 372)]}
            ],
            "practice_banks": [{"bank": n, "items": []} for n in range(1, 9)],
        }
        mapping = build_chapters.bank_topic_map(index)
        self.assertEqual(8, len(mapping))
        self.assertEqual(list(range(1, 9)), list(mapping.values()))
        self.assertEqual("t371", list(mapping)[-1])

    def test_appendix_asset_names_are_stable(self):
        self.assertEqual("appendix-a-native.json.gz", module.appendix_asset_name("apA"))
        self.assertEqual("appendix-h-interview-native.json.gz", module.appendix_asset_name("apH"))
        self.assertEqual("appendix-i-native.json.gz", module.appendix_asset_name("apI"))

    def test_appendix_commands_route_to_correct_adapters(self):
        index, output = Path("source-index.json"), Path("out.json.gz")
        self.assertIn("build_appendix_e.py", module.appendix_builder_command("apE", index, output)[1])
        self.assertEqual(["--output", "out.json.gz"],
                         module.appendix_builder_command("apH", index, output)[2:])
        self.assertIn("--appendix", module.appendix_builder_command("apF", index, output))

    def test_generic_appendix_validation_checks_identity(self):
        with tempfile.TemporaryDirectory() as tmp:
            asset = Path(tmp) / "apB.json.gz"
            with gzip.open(asset, "wt", encoding="utf-8") as stream:
                json.dump({"native_id": "appendix:apB", "source_html_id": "apB",
                           "source_html_sha256": "abc"}, stream)
            result = module.validate_generic_appendix(asset, "apB")
        self.assertEqual("PASS", result["status"])
        self.assertEqual("appendix:apB", result["native_id"])

    def test_appendices_rebuild_without_html_and_match_the_app(self):
        # B, C, G and I are left out: their packaged assets never matched the generic builder.
        source_index = module.ROOT / "source" / "source-index.json"
        assets = module.ROOT / "app" / "src" / "main" / "assets"
        with tempfile.TemporaryDirectory() as tmp:
            for html_id in ("apA", "apD", "apE", "apF", "apH"):
                name = module.appendix_asset_name(html_id)
                built = Path(tmp) / name
                module.run_checked(module.appendix_builder_command(html_id, source_index, built), html_id)
                with gzip.open(built) as new, gzip.open(assets / name) as packaged:
                    self.assertTrue(new.read() == packaged.read(), f"{html_id} differs from the packaged asset")


if __name__ == "__main__":
    unittest.main()
