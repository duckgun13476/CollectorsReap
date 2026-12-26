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

    def test_create_gummies_require_both_mods(self):
        root = Path(__file__).resolve().parents[1] / "src/main/resources/data/collectorsreap/recipe"
        for flavor in ("black_tea", "green_tea", "yellow_tea", "coffee"):
            with self.subTest(flavor=flavor):
                path = root / "integration/create/mixing/gummy" / (flavor + ".json")
                recipe = json.loads(path.read_text(encoding="utf-8"))
                for mod in ("create", "mystias_izakaya" if flavor == "coffee" else "tsuki"):
                    self.assertIn({"type": "neoforge:mod_loaded", "modid": mod},
                                  recipe["neoforge:conditions"])

    def test_drink_sources(self):
        root = Path(__file__).resolve().parents[1] / "src/main/resources/data/collectorsreap/recipe"
        for folder in ("brewing", "pouring"):
            for path in (root / folder).glob("*.json"):
                name = path.stem.split("_from_")[0]
                if "limbo_brew" in name:
                    provider = "mystias_izakaya"
                elif any(key in name for key in ("tea", "vernal_purge", "sweet_recovery", "mint_limeade")):
                    provider = "tsuki"
                else:
                    continue
                with self.subTest(path=path):
                    recipe = json.loads(path.read_text(encoding="utf-8"))
                    self.assertIn({"type": "neoforge:mod_loaded", "modid": provider},
                                  recipe["neoforge:conditions"])


if __name__ == "__main__":
    unittest.main()
