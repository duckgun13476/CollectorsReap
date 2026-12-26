import json
import unittest
from pathlib import Path


class CopperCupTests(unittest.TestCase):
    def test_cup_variants_extend_the_miners_delight_item_map(self):
        resources = Path(__file__).resolve().parents[1] / "src/main/resources"
        pack = resources / "datapacks/minersdelight"
        path = Path("data/minersdelight/data_maps/item/cup_variant.json")
        self.assertTrue((pack / "pack.mcmeta").is_file())
        self.assertFalse((resources / path).exists())
        self.assertFalse((resources / "data/miners_delight/cup_conversion/collectorsreap_conversions.json").exists())
        mapping = json.loads((pack / path).read_text(encoding="utf-8"))
        self.assertFalse(mapping.get("replace", False))
        for soup in ("portobello_rice_soup", "dragon_stew", "lucuma_gazpacho",
                     "clam_meatball_stew", "prawn_stew", "platinum_bass_stew"):
            with self.subTest(soup=soup):
                self.assertEqual(mapping["values"]["collectorsreap:" + soup],
                                 {"cup_variant": "collectorsreap:" + soup + "_cup"})


if __name__ == "__main__":
    unittest.main()
