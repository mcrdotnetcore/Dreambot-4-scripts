import org.dreambot.api.Client;
import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.container.impl.bank.Bank;
import org.dreambot.api.methods.input.Keyboard;
import org.dreambot.api.methods.map.Tile;
import org.dreambot.api.methods.walking.impl.Walking;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Logger;
import org.dreambot.api.utilities.Sleep;
import org.dreambot.api.wrappers.interactive.GameObject;
import static org.dreambot.api.methods.interactive.Players.getLocal;
import org.dreambot.api.methods.interactive.GameObjects;
import java.util.Random;

@ScriptManifest(version =  0.12, author = "netcore",
        category = Category.COMBAT,
        name ="Smelt two items",
        description = "Helps you smelt!")
public class Main extends AbstractScript {
    @Override
    public void onStart() {
        Logger.log("started");
    }

    @Override
    public int onLoop() {
        int mouseSpeed = getRandomInt(10, 20);
        MouseProfile.setSpeed(mouseSpeed);

        Tile edgeBankTile = getRandomEdgeBankTile();
        Walking.walk(edgeBankTile);
        Sleep.sleep(1_500, 2_500);
        Bank.open();
        Sleep.sleep(2_000, 3_000);
        Bank.depositAllItems();
        Sleep.sleep(2_000, 3_000);

        //String buckSand = "Bucket of sand";
        //String sodaAsh = "Soda ash";
        //String ironOre = "Iron ore";
        String mithrilOre = "Copper ore";
        String coalOre = "Tin ore";
        if (Bank.contains(mithrilOre) && Bank.contains(coalOre)) {
            Bank.withdraw(mithrilOre, 14);
            Sleep.sleep(1_000, 2_000);
            Bank.withdraw(coalOre, 14);
            Sleep.sleep(1_000, 2_000);
            Bank.close();
        }

        Tile edgeSmelterSpot = getRandomFurnaceTile();
        Walking.walk(edgeSmelterSpot);
        Sleep.sleep(1_500, 2_500);

        Tile edgeFurnace = new Tile(3110, 3499);
        smeltAtFurnace(edgeFurnace);

        return 1000;
    }

    private static final Tile[] EDGE_BANK_TILES = {
            new Tile(3097, 3494),
            new Tile(3096, 3494),
            new Tile(3095, 3494),
            new Tile(3097, 3495),
            new Tile(3096, 3495),
            new Tile(3095, 3495)
    };

    private Tile getRandomEdgeBankTile() {
        int idx = getRandomInt(0, EDGE_BANK_TILES.length - 1);
        return EDGE_BANK_TILES[idx];
    }

    private static final int FURNACE_ID = 16469;

    private static final Tile[] FURNACE_TILES = {
            new Tile(3109, 3499),
            new Tile(3109, 3498),
            new Tile(3108, 3500),
            new Tile(3108, 3499),
            new Tile(3108, 3498),
    };

    private Tile getRandomFurnaceTile() {
        int idx = getRandomInt(0, FURNACE_TILES.length - 1);
        return FURNACE_TILES[idx];
    }

    private void smeltAtFurnace(Tile furnaceTile) {
        if (getLocal().getTile().distance(furnaceTile) > 8) {
            Walking.walk(furnaceTile);
            Sleep.sleepUntil(() -> getLocal().getTile().distance(furnaceTile) <= 6, 6_000);
        }
        GameObject furnace = findFurnaceObjectNear(furnaceTile);
        if (furnace == null) return;

        if (!furnace.isOnScreen()) {
            Walking.walk(furnace.getTile());
            Sleep.sleepUntil(furnace::isOnScreen, 4_000);
        }

        String action = pickFurnaceAction(furnace);
        if (action == null) return;

        Tile beforeTile = getLocal().getTile();

        for (int attempts = 0; attempts < 3; attempts++) {
            if (!furnace.isOnScreen()) {
                Walking.walk(furnace.getTile());
                Sleep.sleep(200, 450);
            }
            if (furnace.interact(action)) {
                Logger.log("Clicked furnace with action: " + action);
                Sleep.sleep(1_500, 2_500); // Wait for interface
                Keyboard.type("1");        // Select iron bar
                Mouse.moveOutsideScreen();
                int smeltTime = getRandomInt(40_000, 50_000); //(20_000, 35_000); iron ore
                Logger.log(smeltTime);
                Sleep.sleep(smeltTime); // Wait for smelting
                Logger.log("Finished smelting or timed out");
                return;
            }
            Sleep.sleep(250, 500);
            furnace = findFurnaceObjectNear(furnaceTile);
            if (furnace == null) return;
        }
    }

    private String pickFurnaceAction(GameObject go) {
        if (go == null) return null;
        String[] preferred = new String[]{"Smelt", "Use"};
        for (String a : preferred) if (go.hasAction(a)) return a;
        String[] actions = go.getActions();
        if (actions != null) for (String a : actions) if (a != null && !a.trim().isEmpty()) return a;
        return null;
    }

    private GameObject findFurnaceObjectNear(Tile tile) {
        GameObject byId = GameObjects.closest(FURNACE_ID);
        if (byId != null && byId.getTile() != null && byId.getTile().distance(tile) <= 5) return byId;
        return GameObjects.closest(go ->
                go != null && go.getTile() != null &&
                        go.getTile().distance(tile) <= 3 &&
                        go.hasAction("Smelt")
        );
    }

    private static int getRandomInt(int min, int max) {
        return new Random().nextInt((max - min) + 1) + min;
    }
}