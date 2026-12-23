import json
import tempfile
import unittest
from pathlib import Path
import importlib.util

SCRIPT = Path(__file__).with_name("migrate.py")
SPEC = importlib.util.spec_from_file_location("unified_migrate", SCRIPT)
module = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(module)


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
        with tempfile.TemporaryDirectory() as tmp:
            html = Path(tmp) / "index.html"
            html.write_text("<html/>", encoding="utf-8")
            manifest = module.build_manifest(index, html, {"topics": [{"native_id": "t1"}]})
        self.assertEqual("PARTIAL", manifest["inventory"]["chapters"][0]["migration"]["status"])
        self.assertEqual(1, manifest["inventory"]["chapters"][0]["migration"]["converted_topics"])


if __name__ == "__main__":
    unittest.main()
