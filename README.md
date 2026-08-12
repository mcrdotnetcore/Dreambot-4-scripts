# DreamBot 4 Scripts

A collection of personal Java scripts created for DreamBot 4.

Each script is stored in its own folder, with its Java source files located in the corresponding `src` directory.

## Feature Status

- ✅ Supported
- ❌ Not supported
- ⚠️ Partially supported or requires manual setup
- ➖ Not applicable

> [!NOTE]
> The feature statuses below are based on the current source code. Some scripts require specific starting locations, equipment, inventory contents, bank supplies, or game settings.

---

## BlowGlass-Bank

Crafts lantern lenses using molten glass while positioned at a bank.

### Features

| Feature | Status |
|---|:---:|
| GUI | ❌ |
| Banking | ✅ |
| Activity logging | ✅ |
| XP or profit tracking | ❌ |
| Automated travel | ❌ |
| Teleport to start | ❌ |
| World hopping | ❌ |
| Script timer | ❌ |

### What it does

- Opens the current bank.
- Withdraws 27 molten glass.
- Uses a glassblowing pipe on the molten glass.
- Selects the lantern lens crafting option.
- Waits for the inventory to finish processing.
- Deposits the finished lantern lenses.
- Repeats the process.

### Starting requirements

- Start next to a supported bank.
- Keep a glassblowing pipe in the inventory.
- Have molten glass available in the bank.

---

## BlowPipe-Buy-Catherby

Purchases soda ash and buckets of sand from the Catherby traders.

### Features

| Feature | Status |
|---|:---:|
| GUI | ❌ |
| Banking | ✅ |
| Activity logging | ✅ |
| XP or profit tracking | ❌ |
| Automated travel | ✅ |
| Teleport to start | ❌ |
| World hopping | ✅ |
| Script timer | ❌ |

### What it does

- Walks between the Catherby bank and the nearby traders.
- Purchases soda ash and buckets of sand.
- Checks the shop for available stock.
- Hops to another world when the required items are out of stock.
- Banks the purchased materials when the inventory is full.
- Includes randomized delays and occasional AFK periods.

### Starting requirements

- Start in or near Catherby.
- Have enough coins available to purchase the materials.
- Use an account that can access the selected worlds.

---

## Crab-Cave

Trains combat against Sand Crabs inside the quest cave near the Woodcutting Guild.

### Features

| Feature | Status |
|---|:---:|
| GUI | ✅ |
| Banking | ✅ |
| Activity logging | ✅ |
| XP or progress tracking | ✅ |
| Automated travel | ⚠️ |
| Teleport to start | ❌ |
| World hopping | ❌ |
| Script timer | ✅ |

### What it does

- Provides a GUI for configuring the script.
- Supports one-, two-, three-, or four-crab spawn locations.
- Supports melee, ranged, and magic combat.
- Allows Attack, Strength, or Defence selection for melee.
- Allows lobster or monkfish food selection.
- Can use super strength and super attack potions for melee.
- Can use ranging potions or magic potions.
- Enables auto-retaliate.
- Automatically eats when health becomes low.
- Uses extended AFK periods while the crabs remain aggressive.
- Walks away from the spawn to reset crab aggression.
- Tracks XP gained, XP per hour, resets, and estimated time until the next level.
- Can stop automatically after a selected number of hours.
- Can restock food, potions, runes, and teleport jewellery through the Grand Exchange bank.

### Starting requirements

- Select a spawn, combat type, food type, and melee style where applicable.
- Have suitable combat equipment equipped.
- Have the selected food and supplies available in the bank.
- Magic mode currently uses Fire Bolt.
- Automatic world hopping for contested spawns is not currently implemented.

---

## Edgeville-Smelting

Smelts gold ore using the Edgeville furnace.

### Features

| Feature | Status |
|---|:---:|
| GUI | ❌ |
| Banking | ✅ |
| Activity logging | ✅ |
| XP or progress tracking | ❌ |
| Automated travel | ✅ |
| Teleport to start | ❌ |
| World hopping | ❌ |
| Script timer | ❌ |

### What it does

- Walks to the Edgeville bank.
- Deposits the previous inventory.
- Withdraws 28 gold ore.
- Walks to the Edgeville furnace.
- Opens the smelting interface.
- Smelts the inventory.
- Returns to the bank and repeats.
- Includes randomized walking, mouse, and processing delays.

### Starting requirements

- Start in or near Edgeville.
- Have gold ore available in the bank.
- Ensure the correct product is selected by the configured smelting interface option.

---

## Edgeville-Smelt-Two-Items

Smelts copper ore and tin ore into bronze bars at Edgeville.

### Features

| Feature | Status |
|---|:---:|
| GUI | ❌ |
| Banking | ✅ |
| Activity logging | ✅ |
| XP or progress tracking | ❌ |
| Automated travel | ✅ |
| Teleport to start | ❌ |
| World hopping | ❌ |
| Script timer | ❌ |

### What it does

- Walks to the Edgeville bank.
- Deposits the previous inventory.
- Withdraws 14 copper ore.
- Withdraws 14 tin ore.
- Walks to the Edgeville furnace.
- Smelts the ores into bronze bars.
- Returns to the bank and repeats.
- Includes randomized walking, mouse, and processing delays.

### Starting requirements

- Start in or near Edgeville.
- Have copper ore and tin ore available in the bank.
- Ensure the correct product is selected by the configured smelting interface option.

---

## Fletch-Arrows

Combines mithril arrowtips with headless arrows.

### Features

| Feature | Status |
|---|:---:|
| GUI | ❌ |
| Banking | ❌ |
| Activity logging | ✅ |
| XP or progress tracking | ❌ |
| Automated travel | ❌ |
| Teleport to start | ❌ |
| World hopping | ❌ |
| Script timer | ❌ |

### What it does

- Uses mithril arrowtips on headless arrows.
- Selects the Make All option.
- Waits for the inventory to finish processing.
- Uses randomized mouse speeds and processing delays.
- Repeats while the required materials remain available.

### Starting requirements

- Have mithril arrowtips in the expected inventory slot.
- Have headless arrows in the expected inventory slot.
- Start with the inventory open and ready for processing.
- Banking and automatic material restocking are not implemented.

---

## Gemcrab

Trains combat against Gemstone Crabs.

### Features

| Feature | Status |
|:---|:---:|
| GUI | ✅ |
| Banking | ❌ |
| Activity logging | ✅ |
| XP or progress tracking | ✅ |
| Automated travel | ⚠️ |
| Teleport to start | ❌ |
| World hopping | ❌ |
| Script timer | ✅ |

### What it does

- Provides a GUI for combat and timer configuration.
- Supports melee, ranged, and magic combat.
- Allows Attack, Strength, or Defence selection for melee.
- Uses the selected combat style.
- Attacks nearby Gemstone Crabs.
- Uses available super attack and super strength potions for melee.
- Uses available ranging or magic potions for other combat styles.
- Automatically eats when health falls below 70%.
- Handles several predefined Gemstone Crab cave locations.
- Attempts to use the nearest cave exit when no crab is available.
- Handles level-up and click-to-continue dialogue.
- Tracks XP per hour and estimated time until the next level.
- Can stop automatically after one to six hours.

### Starting requirements

- Start at a supported Gemstone Crab location.
- Select a combat type and melee style where applicable.
- Bring appropriate combat equipment, food, potions, ammunition, or runes.
- Banking and automatic supply restocking are not implemented.

---

## Kill-&-Loot-All

A configurable combat and looting script that can target different NPCs and collect selected drops.

### Features

| Feature | Status |
|---|:---:|
| GUI | ✅ |
| Banking | ❌ |
| Activity logging | ✅ |
| XP or progress tracking | ✅ |
| Automated travel | ⚠️ |
| Teleport to start | ❌ |
| World hopping | ❌ |
| Script timer | ✅ |

### What it does

- Provides a GUI for combat, enemy, loot, and timer configuration.
- Accepts multiple enemy names in priority order.
- Accepts multiple loot item names in priority order.
- Supports melee, ranged, and magic combat.
- Allows Attack, Strength, or Defence selection for melee.
- Uses ranged rapid when ranged combat is selected.
- Uses Fire Bolt when magic combat is selected.
- Finds nearby reachable enemies and initiates combat.
- Tracks enemies engaged by the player.
- Detects defeated enemies and checks their death tile for selected loot.
- Walks to and collects selected drops.
- Automatically eats when health falls below 70%.
- Buries big bones when the inventory is full.
- Includes stuck-combat detection and idle recovery.
- Logs combat events and periodic XP statistics.
- Can stop automatically after one to six hours.

### Starting requirements

- Start near the enemies you want to attack.
- Enter enemy names exactly as they appear in the game.
- Enter loot names exactly as they appear in the game.
- Bring suitable combat equipment, food, ammunition, or runes.
- The script only searches for enemies within a limited distance.
- Banking and automatic supply restocking are not implemented.

---

## Multi-Spawn-Splashing

Trains Magic by splashing low-level combat spells at Port Sarim or Ardougne.

### Features

| Feature | Status |
|---|:---:|
| GUI | ✅ |
| Banking | ❌ |
| Activity logging | ✅ |
| XP or progress tracking | ✅ |
| Automated travel | ✅ |
| Teleport to start | ❌ |
| World hopping | ❌ |
| Script timer | ✅ |

### What it does

- Provides a GUI for spell, location, AFK, and timer configuration.
- Supports Wind Strike and Fire Strike.
- Can splash Seagulls at Port Sarim.
- Can splash Chickens near Ardougne.
- Can randomly select between the supported locations.
- Walks to one of several predefined splashing tiles.
- Sets the selected spell as the autocast spell.
- Attacks the appropriate NPC for the selected location.
- Provides configurable average and long AFK durations.
- Allows adjustment of the chance of taking an average-length AFK period.
- Occasionally checks the Skills and Inventory tabs.
- Tracks Magic XP, XP per hour, and estimated time until the next level.
- Can stop automatically after one to six hours.

### Starting requirements

- Start somewhere from which the selected location can be reached by walking.
- Equip gear that produces a sufficiently low Magic attack bonus for splashing.
- Bring enough runes for the selected spell.
- Banking and automatic rune restocking are not implemented.

---

## Pick-Up-Wine-HunterGuild

Collects Eclipse red from the upper floor of the Hunter Guild.

### Features

| Feature | Status |
|---|:---:|
| GUI | ❌ |
| Banking | ✅ |
| Activity logging | ✅ |
| Pickup or profit tracking | ✅ |
| Automated travel | ✅ |
| Teleport to start | ❌ |
| World hopping | ✅ |
| Script timer | ❌ |

### What it does

- Walks to the predefined Eclipse red collection tile.
- Collects Eclipse red from the ground.
- Tracks the total number collected.
- Calculates an estimated value using a fixed value per item.
- Hops to another world when no Eclipse red is available.
- Uses ladders to travel between the collection floor and bank floor.
- Banks all items when the inventory becomes full.
- Returns to the collection area and continues.
- Includes randomized delays and occasional AFK periods.

### Starting requirements

- Start inside or near the supported Hunter Guild area.
- Have access to the required section of the Hunter Guild.
- Use an account that can access the selected worlds.
- The estimated item value is hard-coded and may not match the current market price.

---

## Smithing-Varrock-West

Smiths mithril arrowtips at the Varrock West anvil.

### Features

| Feature | Status |
|---|:---:|
| GUI | ❌ |
| Banking | ✅ |
| Activity logging | ✅ |
| XP or progress tracking | ❌ |
| Automated travel | ✅ |
| Teleport to start | ❌ |
| World hopping | ❌ |
| Script timer | ❌ |

### What it does

- Walks to the Varrock West bank.
- Deposits completed mithril arrowtips.
- Withdraws all available mithril bars.
- Walks to the nearby anvil.
- Opens the Smithing interface.
- Selects Make All for mithril arrowtips.
- Waits for the inventory to finish processing.
- Returns to the bank and repeats.

### Starting requirements

- Start in or near Varrock West.
- Have mithril bars available in the bank.
- Have a hammer available in the inventory or tool storage.
- Have the Smithing level required to create mithril arrowtips.

---

## Tele-Alch

Trains Magic by combining Camelot Teleport with item alchemy.

### Features

| Feature | Status |
|---|:---:|
| GUI | ❌ |
| Banking | ❌ |
| Activity logging | ✅ |
| XP or progress tracking | ✅ |
| Automated travel | ➖ |
| Teleport to start | ❌ |
| World hopping | ✅ |
| Script timer | ❌ |

### What it does

- Tracks law runes, nature runes, and rune arrows in the inventory.
- Casts High Level Alchemy on rune arrows when available.
- Falls back to Low Level Alchemy when High Level Alchemy is unavailable.
- Casts Camelot Teleport between alchemy actions.
- Includes randomized delays between spells.
- Takes randomized micro, short, and long breaks.
- Occasionally checks the Magic skill.
- Periodically hops to a random members, non-PvP world.
- Logs Magic XP, XP per hour, and estimated time until the next level.
- Stops performing actions when the required runes or items are unavailable.

### Starting requirements

- Use the standard spellbook.
- Have law runes for Camelot Teleport.
- Have nature runes for alchemy.
- Have rune arrows available to alchemise.
- Meet the Magic level requirements for the selected spells.
- Banking and automatic supply restocking are not implemented.
- The Camelot teleport is part of the training method and is not used to travel to a starting location.

---

## General Notes

- These scripts are personal projects and may require additional testing.
- Review the source code and starting requirements before running a script.
- Some scripts use fixed NPC IDs, object IDs, inventory slots, map coordinates, or interface options.
- Game updates or DreamBot API changes may require these values to be updated.
- Item prices used for profit estimates may be hard-coded and can become outdated.
- Test scripts for short periods before running them for an extended session.
- Use these scripts at your own risk.
