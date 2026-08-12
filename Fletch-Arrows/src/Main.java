import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.container.impl.Inventory;
import org.dreambot.api.methods.input.Keyboard;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Logger;
import org.dreambot.api.utilities.Sleep;
import org.dreambot.api.wrappers.items.Item;

import java.util.Random;

@ScriptManifest(version =  0.1, author = "netcore",
        category = Category.COMBAT,
        name ="Fletch Arrows",
        description = "Helps you Fletch!")
public class Main extends AbstractScript {

    @Override
    public int onLoop() {
        int mouseSpeed = getRandomInt(10, 20);
        MouseProfile.setSpeed(mouseSpeed);

        Item arrowTip = Inventory.get(42); //40 iron 41 steel 42 mithril
        arrowTip.useOn(53);
        Sleep.sleep(1_000, 2_000);
        Keyboard.type("1");

        int fletchTime = getRandomInt(11_000, 20_000);
        Logger.log("Fletching arrows " + fletchTime + " ms");
        Mouse.moveOutsideScreen();
        Sleep.sleep(fletchTime);

        return 0;
    }

    private static int getRandomInt(int min, int max) {
        return new Random().nextInt((max - min) + 1) + min;
    }
}
