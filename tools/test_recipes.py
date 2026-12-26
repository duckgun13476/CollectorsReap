import json
from pathlib import Path
import unittest


class RecipeTests(unittest.TestCase):
    def test_brewing_conditions(self):
        condition = {"type": "neoforge:mod_loaded", "modid": "brewinandchewin"}
        found = set()
        for source in ("main", "generated"):
            data = Path(__file__).resolve().parents[1] / "src" / source / "resources/data"
            for path in data.glob("*/recipe/**/*.json"):
                recipe = json.loads(path.read_text(encoding="utf-8"))
                kind = recipe.get("type", "")
                if kind.startswith("brewinandchewin:"):
                    with self.subTest(path=path):
                        self.assertIn(condition, recipe.get("neoforge:conditions", []))
                    found.add(kind)
        self.assertIn("brewinandchewin:fermenting", found)
        self.assertIn("brewinandchewin:keg_pouring", found)


if __name__ == "__main__":
    unittest.main()
