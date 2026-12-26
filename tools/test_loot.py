from pathlib import Path
import json
import unittest


DATA = Path(__file__).resolve().parents[1] / "src/main/resources/data/collectorsreap"


class LootTests(unittest.TestCase):
    def test_weighted_additions(self):
        expected = {
            "chests/abandoned_mineshaft": [("lime", 8, 1, 2)],
            "chests/bastion_hoglin_stable": [("pomegranate_slice", 10, 4, 12)],
            "chests/bastion_other": [("pomegranate_slice", 10, 6, 16)],
            "chests/buried_treasure": [("lunar_pearl", 2, 2, 7)],
            "chests/shipwreck_treasure": [("lunar_pearl", 14, 4, 8)],
            "chests/simple_dungeon": [("lime_seeds", 10, 2, 4)],
            "gameplay/fishing/fish": [
                ("platinum_bass", 7, 1, 1), ("tiger_prawn", 9, 1, 1),
                ("urchin", 9, 1, 1), ("clam", 10, 1, 1),
            ],
        }
        for table, drops in expected.items():
            with self.subTest(table=table):
                file = DATA / "remolders/loot" / (Path(table).name + ".json")
                resource = json.loads(file.read_text(encoding="utf-8"))
                self.assertEqual(resource["selector"], "minecraft:loot_table/" + table)
                action = resource["remolder"]
                actions = action["remolders"] if action["type"] == "sequence" else [action]
                self.assertEqual(len(actions), len(drops))
                for step, (item, weight, low, high) in zip(actions, drops):
                    self.assertEqual(step["type"], "add")
                    self.assertEqual(step["target"], "pools[0].entries[]")
                    entry = step["value"]
                    self.assertEqual(entry["name"], "collectorsreap:" + item)
                    self.assertEqual(entry["weight"], weight)
                    self.assertIn({"condition": "collectorsreap:enabled", "item": item}, entry["conditions"])
                    if high > 1:
                        count = entry["functions"][0]["count"]
                        self.assertEqual((count["min"], count["max"]), (low, high))
                    else:
                        check = entry["conditions"][0]
                        for term in check.get("terms", [check]):
                            self.assertIn("biomes", term["predicate"])


if __name__ == "__main__":
    unittest.main()
