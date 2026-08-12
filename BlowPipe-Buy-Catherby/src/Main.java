import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.container.impl.Inventory;
import org.dreambot.api.methods.container.impl.Shop;
import org.dreambot.api.methods.container.impl.bank.Bank;
import org.dreambot.api.methods.map.Tile;
import org.dreambot.api.methods.walking.impl.Walking;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Logger;
import org.dreambot.api.utilities.Sleep;
import static org.dreambot.api.methods.interactive.Players.getLocal;
import java.util.Random;
import org.dreambot.api.wrappers.interactive.NPC;
import org.dreambot.api.methods.worldhopper.WorldHopper;
import org.dreambot.api.methods.world.World;
import org.dreambot.api.methods.world.Worlds;
import java.util.List;

@ScriptManifest(version =  0.23, author = "netcore",
        category = Category.COMBAT,
        name ="Buy blowpipe items",
        description = "Helps you buy!")
public class Main extends AbstractScript {
    private final Random random = new Random();

    private List<World> normalizedWorlds;
    private int currentWorldIndex = 0;

    @Override
    public void onStart() {
        Logger.log("started");
        // Get all normalized worlds and sort by world number
        normalizedWorlds = Worlds.getNormalizedWorlds();
        normalizedWorlds.sort((w1, w2) -> Integer.compare(w1.getWorld(), w2.getWorld()));
        Logger.log("Loaded " + normalizedWorlds.size() + " normalized worlds");
    }

    @Override
    public int onLoop() {
        int mouseSpeed = getRandomInt(10, 20);
        MouseProfile.setSpeed(mouseSpeed);
        NPC currentTrader = null;


        Tile npcSpot = getRandomNPCTile();
        Tile catherbyBankTile = getRandomCatherbyBankTile();

        if (!Inventory.isOpen()) {
            Inventory.open();
        }

        if(Inventory.isFull()){
            Logger.log("Inventory full");
            Shop.close();
            if(getLocal().getTile().distance(catherbyBankTile) > 5) {
                while(!getLocal().getTile().equals(catherbyBankTile)){
                    Walking.walk(catherbyBankTile);
                    Sleep.sleep(2_500, 4_000);
                }
            }
            Bank.open();
            if(random.nextInt(100) < 10){
                Logger.log("Long afk");
                Sleep.sleep(20_000, 40_000);
            }
            else{
                Sleep.sleep(1_000, 2_000);
            }
            Bank.depositAll("Bucket of sand");
            Sleep.sleep(500, 1_000);
            Bank.depositAll("Soda ash");
            Sleep.sleep(500, 1_000);

        }
        else if(!Inventory.isFull()){
            Logger.log("Inventory not full");
            if (getLocal().getTile().distance(npcSpot) > 5) {
                while(!getLocal().getTile().equals(npcSpot)){
                    Walking.walk(npcSpot);
                    Sleep.sleep(2_500, 4_000);
                }
            }
            currentTrader = getClosestTrader();
            Logger.log(currentTrader);

            currentTrader.interact("Trade");
            Sleep.sleep(1_500, 3_000);
            Shop.purchaseTen("Soda ash");
            Sleep.sleep(1_000, 2_000);
            Shop.purchaseTen("Bucket of sand");
            Sleep.sleep(1_000, 2_000);
            if(Shop.count("Bucket of Sand", "Soda ash") == 0){
                Logger.log("No stock");
                Shop.close();
                if(!Inventory.isFull()){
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
                        } else if (afkChance < 5) {
                            int sleepTime = random.nextInt(10_001) + 10_000; // 10_000 to 20_000
                            Logger.log("medium afk - sleeping for " + (sleepTime / 1000) + " seconds");
                            Mouse.moveOutsideScreen();
                            Sleep.sleep(sleepTime);
                        } else if (afkChance < 10) {
                            int sleepTime = random.nextInt(5_001) + 5_000; // 5_000 to 10_000
                            Logger.log("short afk - sleeping for " + (sleepTime / 1000) + " seconds");
                            Mouse.moveOutsideScreen();
                            Sleep.sleep(sleepTime);
                        }
                    }
                }
            }
        }

        return 1000;
    }

    private NPC getClosestTrader() {
        NPC npc1 = org.dreambot.api.methods.interactive.NPCs.closest(1331);
        NPC npc2 = org.dreambot.api.methods.interactive.NPCs.closest(1334);

        if (npc1 != null && npc2 != null) {
            double dist1 = npc1.getTile().distance(getLocal().getTile());
            double dist2 = npc2.getTile().distance(getLocal().getTile());
            return dist1 <= dist2 ? npc1 : npc2;
        } else if (npc1 != null) {
            return npc1;
        } else if (npc2 != null) {
            return npc2;
        }
        return null;
    }

    private static final Tile[] CATHERBY_BANK_TILES = {
            new Tile(2807, 3441),
            new Tile(2808, 3441),
            new Tile(2809, 3441),
            new Tile(2807, 3440),
            new Tile(2808, 3440),
            new Tile(2809, 3440)
    };

    private Tile getRandomCatherbyBankTile() {
        int idx = getRandomInt(0, CATHERBY_BANK_TILES.length - 1);
        return CATHERBY_BANK_TILES[idx];
    }

    private static final int[] NPC_ID = {
            1331,
            1334
    };

    private static final Tile[] NPC_TILES = {
            new Tile(2799, 3414),
            new Tile(2800, 3414),
            new Tile(2801, 3414),
            new Tile(2799, 3413),
            new Tile(2800, 3413),
            new Tile(2801, 3413)
    };

    private Tile getRandomNPCTile() {
        int idx = getRandomInt(0, NPC_TILES.length - 1);
        return NPC_TILES[idx];
    }

    private static int getRandomInt(int min, int max) {
        return new Random().nextInt((max - min) + 1) + min;
    }
}