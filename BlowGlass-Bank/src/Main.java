import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.container.impl.bank.Bank;
import org.dreambot.api.methods.input.Keyboard;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Logger;
import org.dreambot.api.methods.widget.helpers.ItemProcessing;
import org.dreambot.api.utilities.Sleep;
import java.util.Random;
import org.dreambot.api.wrappers.items.Item;
import org.dreambot.api.methods.container.impl.Inventory;

@ScriptManifest(version =  0.1, author = "netcore",
        category = Category.COMBAT,
        name ="Craft item at bank",
        description = "Helps you craft!")

public class Main extends AbstractScript {
    @Override
    public void onStart() {
        Logger.log("started");
    }

    @Override
    public int onLoop() {

        int mouseSpeed = getRandomInt(10, 20);
        MouseProfile.setSpeed(mouseSpeed);
        if(!Bank.isOpen()){
            Bank.open();
        }
        Sleep.sleep(2_000, 3_000);
        Bank.withdraw("Molten glass", 27);
        Sleep.sleep(1_000, 2_000);
        Bank.close();
        Sleep.sleep(1_000, 2_000);
        Inventory.interact("Glassblowing pipe", "Use");
        Sleep.sleep(1_000, 1_500);
        Inventory.use("Molten glass");
        Sleep.sleep(1_000, 5_000);
        Keyboard.type("7");
        int craftTime = getRandomInt(45_000, 60_000);
        //ItemProcessing.makeAll("Unpowered Orb");
        Mouse.moveOutsideScreen();
        Logger.log("Crafting for " + craftTime + " ms");
        Sleep.sleep(craftTime);

        Bank.open();
        Bank.depositAll("Lantern lens");
        Sleep.sleep(500, 1_000);

        return 1000;
    }

    private static int getRandomInt(int min, int max) {return new Random().nextInt((max - min) + 1) + min;}
}