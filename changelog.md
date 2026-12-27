## Version History


# 1.5.40 (NeoForge 1.21.1)

- Require Farmer's Delight 1.3.1 or newer for the dragon fruit models and use the current block and item tags.

# 1.5.39 (NeoForge 1.21.1)

- Require the tested Let Fish Love Reborn 1.1.1 build when installed so that fish breeding and roe use the expected API.

# 1.5.38 (NeoForge 1.21.1)

- Require Boatload 6.0.2 when installed to preserve Lucuma boat types on placement and recovery.

# 1.5.37 (NeoForge 1.21.1)

- Raised the build and minimum runtime version of NeoForge to 21.1.235.

# 1.5.36 (NeoForge 1.21.1)

- Platinum bass and tiger prawns can breed, lay roe and hatch with Let Fish Love Reborn 1.1.1 on NeoForge 21.1.231 or newer. Existing roe IDs are preserved.

# 1.5.35 (NeoForge 1.21.1)

- Lucuma furnace boats and large boats now place and operate as Boatload boats. Existing item IDs are preserved.

# 1.5.34 (NeoForge 1.21.1)

- Panettone now follows the remaining slices when targeted or collided with, in all four directions.

# 1.5.33 (NeoForge 1.21.1)

- Urchin Darts now use their intended base damage of 1.5 for both ordinary and boosted throws.

# 1.5.32 (NeoForge 1.21.1)

- Hide disabled items and unavailable Woodworks blocks in the creative tab and JEI, using the item represented by each block.

# 1.5.31 (NeoForge 1.21.1)

- Shimmering Apples and Vernal Purge now send one removal event per effect. A veto keeps the original effect without granting a replacement.

# 1.5.30 (NeoForge 1.21.1)

- Corrosion works from level I and respects the attacker’s creative mode. Thrown tridents take five durability damage per level.

# 1.5.29 (NeoForge 1.21.1)

- Restore pink dragon fruit models from seedlings to ripe fruit, including plants growing on ropes.

# 1.5.28 (NeoForge 1.21.1)

- Clams and chieftain crabs now keep their names, health and mob flags when bucketed and released. Clams retain their variant.

# 1.5.27 (NeoForge 1.21.1)

- Surge now advances on the original hit without multiplying each Volatility splash or cycling through extra levels.

# 1.5.26 (NeoForge 1.21.1)

- Volatility splash hits preserve existing Resistance and no longer grant an unintended Resistance effect to nearby mobs.

# 1.5.25 (NeoForge 1.21.1)

- Prevent Volatility and adzuki gummies from changing which targets phantoms and pets can attack.

# 1.5.24 (NeoForge 1.21.1)

- Restore crafting and cooking recipes that referenced empty ingredient tags, including lime cookies and chieftain crab. Lime pie still requires bottled milk.

# 1.5.23 (NeoForge 1.21.1)

- Restore whole-body swimming and suffocation poses for platinum bass and tiger prawns. Prevent the renderer from rolling an already sideways model a second time.

# 1.5.22 (NeoForge 1.21.1)

- Stop the swimming animation when platinum bass and tiger prawns run out of air or die.

# 1.5.21 (NeoForge 1.21.1)

- Use an axe on either half of a tall, unripe lime or pomegranate bush to pause natural growth. Successful bonemeal growth or pollination clears the pruning effect.

# 1.5.20 (NeoForge 1.21.1)

- Restore six copper cup soup conversions for Miner's Delight 1.4.5 and return the empty copper cup after eating.

# 1.5.19 (NeoForge 1.21.1)

- Preserve effect flags, hidden effects and infinite durations when drinking Limbo Brew.

# 1.5.18 (NeoForge 1.21.1)

- Round Surge damage to the nearest half point.

# 1.5.17 (NeoForge 1.21.1)

- Match drink and food visibility to Tsuki and Mystia’s Izakaya. Require Create for the optional gummy mixing recipes.

# 1.5.16 (NeoForge 1.21.1)

- Skip fermentation and keg pouring recipes when Brewin’ and Chewin’ is absent.

# 1.5.15 (NeoForge 1.21.1)

- Restored weighted chest loot and biome-specific fishing drops with Blueprint 8.

# 1.5.14 (NeoForge 1.21.1)

- Pinned the build dependencies and added Java 21 builds for Windows and Linux.

# 1.5.13 (NeoForge 1.21.1)

The 1.5.6 patch series now uses consecutive patch versions.

- 1.5.13 (patch 7)
- 1.5.12 (patch 6)
- 1.5.11 (patch 5)
- 1.5.10 (patch 4)
- 1.5.9 (patch 3)
- 1.5.8 (patch 2)
- 1.5.7 (patch 1)

# 1.5.5

### Updates
- Added Straw Brush
- Added Lucuma Cannoli
- Shrunk bounding box for early stages of Sniffer plants
- Dragon Bushes can now be collected with Shears or Silk Touch
	- Otherwise, they now drop Pink Dragon Fruit instead of Dragon Fruit Seeds
- Lime Bush patches are now a bit more common in Flower Forests

### Fixes
- Added back missing [Jade](https://www.curseforge.com/minecraft/mc-mods/jade) support for fruit bush growth

### Translations
- Updated ru_ru (merged [#67](https://github.com/brnbrd/CollectorsReap/pull/67))


# 1.5.4

### Updates
- Added Prawn Spread
- Added Carbonara Pasta
- Added Stuffed Pasta Shells
- Added Bullet Pepper Popper (for [My Nether's Delight](https://www.curseforge.com/minecraft/mc-mods/my-nethers-delight))
- Added Cannoli
- Added Coffee Cannoli (for [Farmer's Respite](https://www.curseforge.com/minecraft/mc-mods/farmers-respite))
- Added Chocolate Cannoli (for [Neapolitan](https://www.curseforge.com/minecraft/mc-mods/neapolitan))
- Added Mint Cannoli (for [Neapolitan](https://www.curseforge.com/minecraft/mc-mods/neapolitan))
- Added Strawberry Cannoli (for [Neapolitan](https://www.curseforge.com/minecraft/mc-mods/neapolitan))
- Added Vanilla Cannoli (for [Neapolitan](https://www.curseforge.com/minecraft/mc-mods/neapolitan))
- Spicy Grenadine Jelly now provides Pungent for 1:00
- Vanilla Gummy now provides Vanilla Scent for 0:20
- Added Mob Effect tag `collectorsreap:unobtainable_from_panettone`
- Added config variable `panettone_duration` to define the length of Panettone's effect
- Added Panettone backup recipes for when `forge:cooked_nuts` or `forge:nuts` tags are empty
- Urchin Dart now applies Poison II for 0:08 (was 0:05)
- Urchin Dart now does 1.5 base damage (was 2)

### Fixes
- Fixed Heaven's Cream recipe using an empty tag for Glow Berries


# 1.5.3

### Fixes
- Fixed Panettone effect applying to all foods


# 1.5.2

### Updates
- Added Panettone

### Fixes
- Fixed Sniffer plants not being plantable on all types of Farmland


# 1.5.1

### Updates
- Added new Sniffer plants:
  - Damselflower
  - Moontear
  - Skull Lily
  - Bulbous Rose
  - Heartpetals
- Changed Rarity tooltip of Gilded Lucuma to Rare
- Added translations for item tags

### Fixes
- Added some missing block tags
- Fixed count on some block loot tables


# 1.5

### Updates
- [Blueprint](https://www.curseforge.com/minecraft/mc-mods/blueprint) 7.1.3+ is now a required dependency
- Added Rebound effect
  - Provides a chance to recover health when taking damage
- Added Lucuma woodset and fruit
  - Sapling can be found in Ancient City chests or received in trade from a Wandering Trader
  - Lucuma Boat with Furnace and Large Lucuma Boat are available with [Boatload](https://www.curseforge.com/minecraft/mc-mods/boatload)
- Added Lucuma Gummy
- Added Gilded Lucuma
- Added Lucuma Bread
- Added Lucuma Pudding
- Added Lucuma Gazpacho
- Added Lucuma Cake
- Added Lucuma Ice Cream, Block, and Milkshake (for [Neapolitan](https://www.curseforge.com/minecraft/mc-mods/neapolitan))
- Added Sunny Ice Cream (for [Neapolitan](https://www.curseforge.com/minecraft/mc-mods/neapolitan))
- Added Heaven's Cream (for [Brewin' and Chewin'](https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin))
- Added Vernal Purge (for [Farmer's Respite](https://www.curseforge.com/minecraft/mc-mods/farmers-respite))
  - Clears harmful effects
- Added Limbo Brew (for [Farmer's Respite](https://www.curseforge.com/minecraft/mc-mods/farmers-respite))
  - Extends beneficial effects
- Added Sweet Recovery (for [Farmer's Respite](https://www.curseforge.com/minecraft/mc-mods/farmers-respite))
- Added Wild Rice Soup Cup (for [Miner's Delight +](https://www.curseforge.com/minecraft/mc-mods/miners-delight-plus))
- Added Dragon Stew Cup (for [Miner's Delight +](https://www.curseforge.com/minecraft/mc-mods/miners-delight-plus))
- Added Lucuma Gazpacho Cup (for [Miner's Delight +](https://www.curseforge.com/minecraft/mc-mods/miners-delight-plus))
- Added Clam and Meatball Stew Cup (for [Miner's Delight +](https://www.curseforge.com/minecraft/mc-mods/miners-delight-plus))
- Added Prawn Stew Cup (for [Miner's Delight +](https://www.curseforge.com/minecraft/mc-mods/miners-delight-plus))
- Added Platinum Bass Stew Cup (for [Miner's Delight +](https://www.curseforge.com/minecraft/mc-mods/miners-delight-plus))
- Added Carrot Gummy
- Added Prickly Pear Gummy (for [Smidgeon o' Bliss REMASTERED](https://www.curseforge.com/minecraft/mc-mods/smidgeon-o-bliss-remastered))
- Added Peanut Gummy (for [Smidgeon o' Bliss REMASTERED](https://www.curseforge.com/minecraft/mc-mods/smidgeon-o-bliss-remastered))
- Added Asparagus Aspic (for [Smidgeon o' Bliss REMASTERED](https://www.curseforge.com/minecraft/mc-mods/smidgeon-o-bliss-remastered))
- Added Wild Berry Gummy (for [Windswept!](https://www.curseforge.com/minecraft/mc-mods/windsweptmod))
- Added Bullet Pepper Gummy (for [My Nether's Delight](https://www.curseforge.com/minecraft/mc-mods/my-nethers-delight))
- Added Hemp Gummy (for [Nirvana](https://www.curseforge.com/minecraft/mc-mods/nirvana))
- Lunar Pearls can now be found in shipwreck and buried treasure chests
- Strawberry Jam Bun now provides 8 nutrition and Instant Health
  - Can now be crafted using Strawberry Jam from [Smidgeon o' Bliss REMASTERED](https://www.curseforge.com/minecraft/mc-mods/smidgeon-o-bliss-remastered)
- Added a backup recipe for Reanimator's Garden, not requiring ingredients from [Atmospheric](https://www.curseforge.com/minecraft/mc-mods/atmospheric)
- Renamed `Veggie Wrap` to `Portobello Wrap` in English translations
- Moved all items to a Collector's Reap creative tab

### Fixes
- Fixed some gummy recipes using outdated tags
- Fixed some items not being always edible
- Fixed Pearl trim material not displaying properly with some templates


# 1.4.1

### Fixes
- Fixed startup crash without [Brewin' and Chewin'](https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin)
- Tropical Shaved Ice is no longer enabled without [Neapolitan](https://www.curseforge.com/minecraft/mc-mods/neapolitan)
- Dragon's Passion is no longer enabled without [Atmospheric](https://www.curseforge.com/minecraft/mc-mods/atmospheric)


# 1.4

### Updates
- Added Surge effect
  - Increases melee damage; gaining amplifier with successful strikes
  - Resets upon landing a hit at maximum amplifier
- Added Pink Dragon Fruit
  - Dragon Bush can be found in the Badlands biome
- Added Pink Dragon Fruit Gummy
- Added Pink Dragon Fruit Cake
- Added Dried Pink Dragon Fruit
- Added Pink Noodles
- Added Dragon Stew
- Added Tropical Shaved Ice
- Added Dragon's Passion
- Added Pink Dragon Fruit Ice Cream and Block (for [Neapolitan](https://www.curseforge.com/minecraft/mc-mods/neapolitan))
- Added Pink Dragon Fruit Milkshake (for [Neapolitan](https://www.curseforge.com/minecraft/mc-mods/neapolitan))
- Added Deific Blood (for [Brewin' and Chewin'](https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin))
- Added Hermit's Sour (for [Brewin' and Chewin'](https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin))
- Added Rosé Moon (for [Brewin' and Chewin'](https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin))
- Added Reanimator's Garden (for [Brewin' and Chewin'](https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin) and [Atmospheric](https://www.curseforge.com/minecraft/mc-mods/atmospheric))
- Added Cream Cheese
- All Limeade variants can now be brewed in a Kettle with [Farmer's Respite](https://www.curseforge.com/minecraft/mc-mods/farmers-respite)
  - Limeade can now be strengthened by adding Honey
- Lime Green Tea is now brewed from Green Tea with [Farmer's Respite](https://www.curseforge.com/minecraft/mc-mods/farmers-respite)
- Pomegranate Black Tea is now brewed from Black Tea with [Farmer's Respite](https://www.curseforge.com/minecraft/mc-mods/farmers-respite)
- Clam Chowder now provides Comfort for 3:00
- Lime Gummy now provides Corrosion for 0:10
- Pomegranate Gummy now provides Volatility for 0:10
- Apple Gummy now provides Comfort for 0:45
- Vanilla Gummy now provides Vanilla Scent for 0:10
- Glow Berry Gummy will now provide Tracer III in presence of [Cosmopolitan](https://www.curseforge.com/minecraft/mc-mods/cosmopolitan)
- Urchin Dart can be crafted using `forge:nuggets/copper`
- Powder Cannon from [My Nether's Delight](https://www.curseforge.com/minecraft/mc-mods/my-nethers-delight) can be used as an Urchin Dart shooter
- Added more Coaster item models for [Brewin' and Chewin'](https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin)

### Fixes
- Some items that previously didn't display effects in their tooltip now do
- Fixed Key Lime Pie texture alignment


## 1.3.4

### Updates
- Added ability to breed Platinum Bass for Platinum Bass Roe
  - [Let Fish Love](https://www.curseforge.com/minecraft/mc-mods/let-fish-love) must be installed
  - `Raw Tiger Prawn` is the breeding item
- Added ability to breed Tiger Prawn for Tiger Prawn Roe
  - [Let Fish Love](https://www.curseforge.com/minecraft/mc-mods/let-fish-love) must be installed
  - `Seagrass` is the breeding item
- Added models for some items when placed on Coasters from [Brewin' and Chewin'](https://www.curseforge.com/minecraft/mc-mods/brewin-and-chewin)
- Added support for growing crops in [Botany Pots](https://www.curseforge.com/minecraft/mc-mods/botany-pots)
- Stew/Soup recipes have been modified to have a maximum of four ingredients
- Pearly Claw now only provides block reach
- Gummies now display effects in their tooltip

### Fixes
- Many updates to spawn rates and conditions
- Fixed pearl armor trim using incorrect item
- Updated accuracy of hitboxes for all mobs
