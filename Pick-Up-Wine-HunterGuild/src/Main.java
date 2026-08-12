// java
import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.container.impl.Inventory;
import org.dreambot.api.methods.container.impl.bank.Bank;
import org.dreambot.api.methods.interactive.GameObjects;
import org.dreambot.api.methods.item.GroundItems;
import org.dreambot.api.methods.map.Tile;
import org.dreambot.api.methods.walking.impl.Walking;
import org.dreambot.api.methods.world.World;
import org.dreambot.api.methods.world.Worlds;
import org.dreambot.api.methods.worldhopper.WorldHopper;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Logger;
import org.dreambot.api.utilities.Sleep;
import org.dreambot.api.wrappers.interactive.GameObject;
import org.dreambot.api.wrappers.items.GroundItem;
import java.util.Arrays;
import java.util.List;

import java.util.Random;

import static org.dreambot.api.methods.interactive.Players.getLocal;

@ScriptManifest(version =  0.15, author = "netcore",
        category = Category.COMBAT,
        name ="Buy Eclipse red",
        description = "get red get money!")

public class Main extends AbstractScript {
    private final Random random = new Random();
    private static final int L3LadderDown = 52620;
    private static final int L2LadderDown = 52614;
    private static final int L2LadderUp = 52620;
    private static final int L1LadderUp = 52614;

    private List<World> normalizedWorlds;
    private int currentWorldIndex = 0;

    // Pickup counter fields
    private int pickups = 0;
    private int lastInventoryCount = 0;

    @Override
    public void onStart() {
        // Get all normalized worlds and sort by world number
        normalizedWorlds = Worlds.getNormalizedWorlds();
        normalizedWorlds.sort((w1, w2) -> Integer.compare(w1.getWorld(), w2.getWorld()));
        Logger.log("Loaded " + normalizedWorlds.size() + " normalized worlds");

        // Initialize pickup tracking from current inventory
        lastInventoryCount = Inventory.count("Eclipse red");
        pickups = 0;
    }

    @Override
    public int onLoop() {
        int mouseSpeed = getRandomInt(10, 20);
        MouseProfile.setSpeed(mouseSpeed);

        Tile bankTile = new Tile(1543, 3041, 0);
        Tile wineTile = new Tile(1555, 3035, 2);

        if(Inventory.isFull()){
            goDownToL1();
            while (!getLocal().getServerTile().equals(bankTile)) {
                Walking.walk(bankTile);
                Sleep.sleep(1_500, 2_000);
            }
            bankAllItems();
            Sleep.sleep(1_500, 2_500);
            goUpToL3();
            while (!getLocal().getServerTile().equals(wineTile)) {
                Walking.walk(wineTile);
                Sleep.sleep(1_500, 2_000);
            }
        }

        if(getLocal().getServerTile().distance(wineTile) > 0) {
            while(!getLocal().getTile().equals(wineTile)){
                Walking.walk(wineTile);
                Sleep.sleep(2_500, 4_000);
            }
        }
        if(getLocal().getServerTile().equals(wineTile)) {
            GroundItem lootItem = GroundItems.closest("Eclipse red");

            if (lootItem != null) {
                int before = Inventory.count("Eclipse red");

                // Attempt pickup
                lootItem.interact("Take");
                Sleep.sleep(500, 1_200);

                int after = Inventory.count("Eclipse red");
                if (after > before) {
                    pickups += (after - before);
                    lastInventoryCount = after;
                    int goldValue = (pickups * 700); // assuming each Eclipse red is worth 700 gold
                    Logger.log("Picked up Eclipse red. Total picked: " + pickups + " (gold: " + goldValue + ")");
                }
            }
            else {
                if (normalizedWorlds != null && !normalizedWorlds.isEmpty()) {
                    World world = normalizedWorlds.get(currentWorldIndex);
                    Logger.log("Hopping to W" + world.getWorld());
                    WorldHopper.hopWorld(world);

                    // Move to next world, wrap back to start if at end
                    currentWorldIndex = (currentWorldIndex + 1) % normalizedWorlds.size();

                    int afkChance = random.nextInt(100);

                    if (afkChance < 1) {
                        int sleepTime = random.nextInt(180_001) + 120_000; // 120_000 to 300_000
                        Logger.log("long afk - sleeping for " + (sleepTime / 1000) + " seconds");
                        Mouse.moveOutsideScreen();
                        Sleep.sleep(sleepTime);
                    } else if (afkChance < 7) {
                        int sleepTime = random.nextInt(10_001) + 10_000; // 10_000 to 20_000
                        Logger.log("medium afk - sleeping for " + (sleepTime / 1000) + " seconds");
                        Mouse.moveOutsideScreen();
                        Sleep.sleep(sleepTime);
                    } else if (afkChance < 20) {
                        int sleepTime = random.nextInt(5_001) + 5_000; // 5_000 to 10_000
                        Logger.log("short afk - sleeping for " + (sleepTime / 1000) + " seconds");
                        Mouse.moveOutsideScreen();
                        Sleep.sleep(sleepTime);
                    }
                }
            }
        }

        return 2_000;
    }

    private void bankAllItems() {
        if (!Bank.isOpen()) {
            Bank.open();
            Sleep.sleep(1_000, 2_000);
        }
        if (Bank.isOpen()) {
            Logger.log("Banking all items");
            Bank.depositAllItems();
            Sleep.sleep(1_000, 2_000);
        }
    }

    private void goUpToL3() {
        // Climb from L1 to L2
        GameObject l1Ladder = GameObjects.closest(L1LadderUp);
        if (l1Ladder != null) {
            Logger.log("Climbing L1 ladder");
            l1Ladder.interact("Climb-up");
            Sleep.sleep(2_000, 3_000);
        }

        // Climb from L2 to L3
        GameObject l2Ladder = GameObjects.closest(L2LadderUp);
        if (l2Ladder != null) {
            Logger.log("Climbing L2 ladder");
            l2Ladder.interact("Climb-up");
            Sleep.sleep(2_000, 3_000);
        }
    }

    private void goDownToL1() {
        // Climb from L3 to L2
        GameObject l3Ladder = GameObjects.closest(L3LadderDown);
        if (l3Ladder != null) {
            Logger.log("Climbing down L3 ladder");
            l3Ladder.interact("Climb-down");
            Sleep.sleep(2_000, 3_000);
        }

        // Climb from L2 to L1
        GameObject l2Ladder = GameObjects.closest(L2LadderDown);
        if (l2Ladder != null) {
            Logger.log("Climbing down L2 ladder");
            l2Ladder.interact("Climb-down");
            Sleep.sleep(2_000, 3_000);
        }
    }

    private static int getRandomInt(int min, int max) {
        return new Random().nextInt((max - min) + 1) + min;
    }
}