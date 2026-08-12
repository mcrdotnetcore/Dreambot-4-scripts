# DreamBot 4 Scripts

A collection of personal Java scripts created for DreamBot 4.

Each script is stored in its own folder, with the Java source files located inside the corresponding `src` directory.

## Scripts

- **BlowGlass-Bank**
  - Withdraws 27 molten glass from the current bank.
  - Uses a glassblowing pipe to craft lantern lenses.
  - Deposits the finished lantern lenses and repeats the process.
  - Assumes a glassblowing pipe is already in the inventory.

- **BlowPipe-Buy-Catherby**
  - Walks between the Catherby bank and the nearby shop traders.
  - Purchases soda ash and buckets of sand.
  - Hops to another world when the shop runs out of stock.
  - Banks the purchased materials when the inventory is full.
  - Includes randomized delays and occasional AFK periods.

- **Crab-Cave**
  - Trains combat against Sand Crabs inside the quest cave near the Woodcutting Guild.
  - Allows selection of one-, two-, three-, or four-crab spawn locations.
  - Supports melee, ranged, and magic combat.
  - Allows Attack, Strength, or Defence selection when using melee.
  - Supports lobster or monkfish food.
  - Can use super combat-style potions, ranging potions, or magic potions.
  - Automatically eats, enables auto-retaliate, and resets crab aggression.
  - Can restock food, potions, runes, and teleport jewellery through the Grand Exchange bank.
  - Includes XP tracking, randomized AFK periods, and an optional script timer.

- **Edgeville-Smelting**
  - Withdraws 28 gold ore from the Edgeville bank.
  - Walks between the Edgeville bank and furnace.
  - Smelts the ore, returns to the bank, deposits the results, and repeats.
  - Includes randomized walking, mouse, and processing delays.

- **Edgeville-Smelt-Two-Items**
  - Withdraws 14 copper ore and 14 tin ore from the Edgeville bank.
  - Walks to the Edgeville furnace and smelts the ores into bronze bars.
  - Returns to the bank, deposits the bars, and repeats.
  - Includes randomized walking, mouse, and processing delays.

- **Fletch-Arrows**
  - Combines mithril arrowtips with headless arrows.
  - Selects the Make All option and waits for the inventory to finish processing.
  - Uses randomized mouse speeds and processing delays.

- **Gemcrab**
  - Trains combat against Gemstone Crabs.
  - Supports melee, ranged, and magic combat.
  - Allows Attack, Strength, or Defence selection when using melee.
  - Uses the appropriate combat style and available combat potions.
  - Automatically eats when health becomes low.
  - Handles multiple predefined crab cave locations and attempts to exit when no crab is available.
  - Tracks XP per hour and estimated time until the next level.
  - Includes an optional one-to-six-hour script timer.

- **Kill-&-Loot-All**
  - A configurable combat and looting script.
  - Allows one or more enemy names to be entered in priority order.
  - Allows desired loot items to be entered in priority order.
  - Supports melee, ranged, and magic combat.
  - Allows Attack, Strength, or Defence selection when using melee.
  - Finds reachable enemies, initiates combat, tracks kills, and collects selected drops.
  - Automatically eats when health falls below 70%.
  - Buries big bones when the inventory becomes full.
  - Includes combat-stuck and idle recovery logic.
  - Tracks XP and supports an optional script timer.

- **Multi-Spawn-Splashing**
  - Trains Magic by splashing Wind Strike or Fire Strike.
  - Can splash Seagulls at Port Sarim or Chickens near Ardougne.
  - Can randomly select between the supported locations.
  - Walks to one of several predefined splashing tiles.
  - Provides configurable average and long AFK durations.
  - Allows adjustment of the chance of taking an average-length AFK period.
  - Tracks Magic XP, XP per hour, and estimated time until the next level.
  - Includes an optional one-to-six-hour script timer.

- **Pick-Up-Wine-HunterGuild**
  - Collects Eclipse red from the upper floor of the Hunter Guild.
  - Hops worlds when no Eclipse red is available.
  - Uses the ladders to travel between the collection area and bank.
  - Banks all collected items when the inventory becomes full.
  - Tracks the number of Eclipse red collected and an estimated total value.
  - Includes randomized delays and occasional AFK periods.

- **Smithing-Varrock-West**
  - Withdraws mithril bars from the Varrock West bank.
  - Walks between the bank and the nearby anvil.
  - Smiths all available mithril bars into mithril arrowtips.
  - Deposits the finished arrowtips and repeats.
  - Includes randomized walking, mouse, and processing delays.

- **Tele-Alch**
  - Trains Magic by combining Camelot Teleport with item alchemy.
  - High-alchemises rune arrows when High Level Alchemy is available.
  - Falls back to Low Level Alchemy when required.
  - Tracks law runes, nature runes, and rune arrows in the inventory.
  - Includes randomized micro, short, and long breaks.
  - Periodically hops to a random members, non-PvP world.
  - Logs Magic XP, XP per hour, and estimated time until the next level.
  - Does not currently include automatic banking or restocking.

## Notes

- These scripts are personal projects and may require specific starting locations, inventory setups, equipment, runes, or bank contents.
- Item names, object IDs, NPC IDs, and map coordinates may need updating following game or DreamBot API changes.
- Review and test each script before running it for an extended period.
- Use these scripts at your own risk.
