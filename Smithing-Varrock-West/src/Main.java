import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.container.impl.bank.Bank;
import org.dreambot.api.methods.input.Keyboard;
import org.dreambot.api.methods.interactive.GameObjects;
import org.dreambot.api.methods.map.Tile;
import org.dreambot.api.methods.walking.impl.Walking;
import org.dreambot.api.methods.widget.helpers.Smithing;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Logger;
import org.dreambot.api.utilities.Sleep;
import org.dreambot.api.wrappers.interactive.GameObject;

import java.util.Random;

import static org.dreambot.api.methods.interactive.Players.getLocal;

@ScriptManifest(version =  0.1, author = "netcore",
        category = Category.COMBAT,
        name ="Smith stuff",
        description = "Helps you smith!")
public class Main extends AbstractScript {


    @Override
    public int onLoop() {
        int mouseSpeed = getRandomInt(10, 20);
        MouseProfile.setSpeed(mouseSpeed);

        Tile varrockBankTile = getRandomVarrockBankTile();
        Walking.walk(varrockBankTile);
        Sleep.sleep(1_500, 2_500);
        Bank.open();
        Sleep.sleep(2_000, 3_000);
        //Bank.depositAllItems();
        Bank.depositAll("Mithril arrowtips");
        Sleep.sleep(2_000, 3_000);

        String ironBar = "Mithril bar";
        String coalOre = "Coal";
        if (Bank.contains(ironBar)){// && Bank.contains(coalOre)) {
            //Bank.withdraw("Hammer", 1);
            Bank.withdrawAll(ironBar);
            Sleep.sleep(1_000, 2_000);
            //Bank.withdraw(coalOre, 20);
            //Sleep.sleep(1_000, 2_000);
            Bank.close();
        }

        Tile varrockSmitherSpot = getRandomSmitherTile();
        Walking.walk(varrockSmitherSpot);
        Sleep.sleep(1_500, 2_500);

        Tile varrockSmither = new Tile(3188, 3426);
        smithtAtSmither(varrockSmither);

        return 0;
    }

    private static final Tile[] VARROCK_BANK_TILES = {
            new Tile(3185, 3437),
            new Tile(3185, 3436),
            new Tile(3185, 3435),
            new Tile(3184, 3437),
            new Tile(3184, 3436),
            new Tile(3184, 3435)
    };

    private Tile getRandomVarrockBankTile() {
        int idx = getRandomInt(0, VARROCK_BANK_TILES.length - 1);
        return VARROCK_BANK_TILES[idx];
    }

    private static final int SMITHER_ID = 2097;

    private static final Tile[] SMITHER_TILES = {
            new Tile(3187, 3427),
            new Tile(3188, 3427),
            new Tile(3189, 3427),
            new Tile(3187, 3426),
            new Tile(3189, 3426),
            new Tile(3187, 3425)
    };

    private Tile getRandomSmitherTile() {
        int idx = getRandomInt(0, SMITHER_TILES.length - 1);
        return SMITHER_TILES[idx];
    }

    private void smithtAtSmither(Tile furnaceTile) {
        Logger.log(furnaceTile);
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
                if(Smithing.isOpen()){
                    Smithing.makeAll("Mithril arrowtips");
                    Logger.log("Smith interface opened");
                }

                //Keyboard.type("1");        // Select iron bar
                Mouse.moveOutsideScreen();
                int smeltTime = getRandomInt(85_000, 105_000); //(20_000, 35_000); iron ore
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
        String[] preferred = new String[]{"Smith"};
        for (String a : preferred) if (go.hasAction(a)) return a;
        String[] actions = go.getActions();
        if (actions != null) for (String a : actions) if (a != null && !a.trim().isEmpty()) return a;
        return null;
    }

    private GameObject findFurnaceObjectNear(Tile tile) {
        GameObject byId = GameObjects.closest(SMITHER_ID);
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