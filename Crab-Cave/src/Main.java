import org.dreambot.api.Client;
import org.dreambot.api.methods.combat.Combat;
import org.dreambot.api.methods.container.impl.Inventory;
import org.dreambot.api.methods.container.impl.bank.Bank;
import org.dreambot.api.methods.map.Tile;
import org.dreambot.api.methods.skills.Skills;
import org.dreambot.api.methods.walking.impl.Walking;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Sleep;
import org.dreambot.api.utilities.Logger;
import static org.dreambot.api.methods.combat.Combat.*;
import static org.dreambot.api.methods.combat.CombatStyle.*;
import static org.dreambot.api.methods.interactive.Players.*;
import static org.dreambot.api.methods.magic.Normal.FIRE_BOLT;
import java.awt.*;
import java.util.Random;
import org.dreambot.api.data.consumables.Food;
import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.event.impl.mouse.*;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.skills.Skill;
import org.dreambot.api.methods.magic.Magic;
import javax.swing.*;

//Metadata for the script
@ScriptManifest(version =  0.698, author = "netcore",
        category = Category.COMBAT,
        name ="Sand Crabs Quest Cave",
        description = "Get exp or banned trying!")
    /*
    TODO: -
        Arriving at spawn
        1. World Hop if it is contested
            - When uncontested hop, start from outside cave anyway
        2. If uncontested and spawn is scattered, kill crabs - wait for respawn
        3. Handle logging in at spawn and resetting spawn once

    TODO:
        Humanisation
        * Widen the total time gap, if you look at logs it is reliably between 10:20 and 10:40 which is too narrow
        1. More natural click intervals
        2. Dynamic variation in sleep timers - rare cases to afk 5 minutes after aggression timer etc
        3. Faster spawn resets currently it seems unnaturally slow see 1.
        4. Add random mouse of screen and longer spawn resets 70% fast 30% slow
        AntiBan
        1. Random mouse movements
        2. Random sleep timers
        3. Random combat style changes
        4. Random potion drinking
        5. Random food eating
        6. Random walking patterns
    */

public class Main extends AbstractScript {
    private GUI gui;
    private volatile boolean scriptStarted = false;
    private final Random random = new Random();
    private final long scriptStartTime = System.currentTimeMillis();
    int clickWait = getRandomInt(1_000, 2_000);
    int loadingWait = getRandomInt(3_000, 3_500);
    int mouseSpeed = getRandomInt(10, 20);
    //int startingExp = Skills.getExperience(Skill.RANGED);//Skill.STRENGTH); //MAGIC
    //int startingRangeLevel = Skills.getRealLevel(Skill.RANGED);//Skill.STRENGTH); //MAGIC
    int startingExp = 0; // Will be set after first loop
    int resetCount = 0;
    private int scriptDuration = 9999999;
    boolean hasExpBeenRead = false; // Flag to check if exp has been read

    @Override
    public void onStart() {
        SwingUtilities.invokeLater(() -> createGUI());
    }

    @Override
    public int onLoop() {
        if (!scriptStarted) {
            return 1000; // Wait until started
        }
        if ((System.currentTimeMillis() - scriptStartTime) > scriptDuration * 60 * 60 * 1000L) {
            Logger.log("Script duration reached. Stopping script.");
            stop();
            return -1;
        }
        Skill currentSkill = getCurrentSkill();
        if (hasExpBeenRead == false) {
            startingExp = Skills.getExperience(currentSkill);
            int startingRangeLevel = Skills.getRealLevel(currentSkill);
            hasExpBeenRead = true; // Set the flag to true after reading exp
        }

        // get statistics
        getStats(currentSkill, startingExp);
        // set mouse speed and combat style
        setSpeedAndCombat();

        int foodId = gui.getSelectedFoodType();
        //int lobsterId = 379; //Check how many lobsters are in the inventory
        int mindFood = 1; // Minimum food required
        int minHealth = 90; // Minimum health required
        boolean hasSupplies = hasRequiredSupplies(foodId, mindFood, minHealth);
        if (!hasSupplies) {
            restockSupplies(foodId);
        }

        Logger.log("Current tile: " + getLocal().getTile());

        // Walks to the cave entrance from the Woodcutting Guild
        // add fail safe for when you are in the cave and it doesn't exit corrently.
        // if within 20 tiles of either cave inside or crab spawn, manually walk to the cave entrance and exit cave before calling the below
        //add logic to start anywhere here
        walkToCaveEntrance();

        //Tile crabTile = new Tile(1668, 9832); // 3 spawn
        //Tile crabTile = new Tile(1679, 9822); // 4 spawn
        Tile crabTile = getSelectedSpawn(); // Get the selected spawn from GUI
        Tile resetTile = new Tile(1645, 9848);

        Logger.log("AntiBan: Is mouse on screen: " + Mouse.isMouseInScreen());

        enterCave();

        // precheck 1: Check and eat food if health is under 70%
        checkAndEatFoodIfLow();
        // Step 1: Move to crabTile if not already there (loop until there)
        walkToCrabSpawn(crabTile);
        inventorySkillsManagement();

        // Step 2: If in combat, afk 4-9 min, click tile, sleep remaining
        if (getLocal().isInCombat()) {
            // first afk: 4-9 minutes
            long spawnStart = System.currentTimeMillis();
            // drink super potions
            drinkPotions(currentSkill);
            int firstAfk = doFirstAfk();
            checkAndEatFoodIfLow();
            //second afk: remaining time to 10+ minutes
            doSecondAfk(firstAfk, crabTile);
            // Wait until out of combat for 5-10 consecutive seconds, or 10 seconds max
            waitOutOfCombat();

            long spawnEnd = System.currentTimeMillis();
            long spawnDuration = spawnEnd - spawnStart;
            Logger.log("Spawn duration: " + formatMillisToMinSec((int) spawnDuration));
        }

        Logger.log("Resetting spawn");

        if (getLocal().isInCombat()) {
            Logger.log("Still in combat, waiting to reset spawn.");
            Sleep.sleep(10_000, 15_000); // Wait a bit before resetting spawn if still in combat
        }

        // Step 3: Move to resetTile, sleep, must reach resetTile before continuing
        if (!getLocal().isInCombat()) {
            resetCount = resetCount + 1;
            resetCrabSpawn(resetTile);
            Sleep.sleep(loadingWait);
            exitCave();
        }

        return 5_000; // Return a delay to control the loop frequency
    }

    private void walkToCrabSpawn(Tile crabTile) {
        Logger.log("Moving to spawn");
        while (!getLocal().getTile().equals(crabTile)) {
            Walking.walk(crabTile);
            Sleep.sleep(1_500, 2_500); // Shorter sleep for repeated checks
        }
    }

    private void resetCrabSpawn(Tile resetTile) {
        Logger.log("resetCrabSpawn: " + resetTile + "current tile: " + getLocal().getTile());
        while (!getLocal().getTile().equals(resetTile)) {
            Walking.walk(resetTile);
            Logger.log("Walking to reset tile: " + getLocal().getTile());
            Sleep.sleep(1_500, 2_500); // Shorter sleep for repeated checks
        }
    }

    private void exitCave(){
        Logger.log("Exit cave " + getLocal().getTile());
        Tile caveExit = new Tile(1646, 9849);
        Mouse.move(caveExit);
        Sleep.sleep(clickWait);
        Logger.log("Exit cave preclick tile " + getLocal().getTile());
        Mouse.click(MouseButton.LEFT_CLICK);
        Sleep.sleep(loadingWait);
        Logger.log("Exit cave post load tile " + getLocal().getTile());
    }

    private void enterCave(){
        Logger.log("Entering cave " + getLocal().getTile());
        Tile caveEntrance = new Tile(1644, 3449);
        Mouse.move(caveEntrance);
        Sleep.sleep(clickWait);
        Logger.log("Entering cave preclick tile " + getLocal().getTile());
        Mouse.click(MouseButton.LEFT_CLICK);
        Sleep.sleep(loadingWait);
        Logger.log("Entering cave post load tile " + getLocal().getTile());
    }

    private void walkToCaveEntrance() {
        Tile caveEntrance = new Tile(1643, 3450);
        double distance = getLocal().getTile().distance(caveEntrance);
        Logger.log("Walking to cave entrance outside if tile: " + getLocal().getTile());
        if(distance > 5) {
            Logger.log("Distance to cave entrance is " + distance + "Tiles, walking to cave entrance.");
            while(!getLocal().getTile().equals(caveEntrance)) {
                Walking.walk(caveEntrance);
                Logger.log("Walking to cave entrance: " + getLocal().getTile());
                Sleep.sleep(1_000, 2_500);
            }
        }
    }

    private int doFirstAfk() {
        int firstAfk = getRandomInt(240_000, 540_000);
        Mouse.moveOutsideScreen();
        Logger.log("AntiBan: Afking 1/2: " + formatMillisToMinSec(firstAfk) + " - Is mouse on screen: " + Mouse.isMouseInScreen());
        Sleep.sleep(firstAfk);
        return firstAfk;
    }

    private void doSecondAfk(int firstAfk, Tile crabTile) {
        //Tile crabTile = new Tile(1668, 9832);
        Mouse.move(crabTile);
        int afkClick = getRandomInt(2_000, 4_000);
        Sleep.sleep(afkClick);
        Mouse.click(MouseButton.LEFT_CLICK);
        Logger.log("Clicked to prevent logout");
        // Add a random 5-20 seconds to the total time
        int extraRandom = getRandomInt(5_000, 20_000);
        int totalAfkTime = getRandomInt(600_000, 610_000);
        int secondAfk = totalAfkTime - firstAfk + extraRandom; // 10 min / 15 sec + random
        if (secondAfk > 0) {
            Mouse.moveOutsideScreen();
            Logger.log("AntiBan: Afking 2/2: " + formatMillisToMinSec(secondAfk) + " - Is mouse on screen: " + Mouse.isMouseInScreen());
            Sleep.sleep(secondAfk);
        }
    }

    private void drinkPotions(Skill currentSkill){
        if(gui.isPotionsEnabled()){
            if(gui.getSelectedCombatType().equals("Melee")) {
                drinkSuperPotions();
            }
            else if (gui.getSelectedCombatType().equals("Range")) {
                drinkRangingPotions(currentSkill);
            }
            else if (gui.getSelectedCombatType().equals("Magic")) {
                drinkMagicPotions(currentSkill);
            }
        }
    }

    private void  drinkSuperPotions(){
        // Drink Super strength from lowest to highest dose
        String[] superStrengths = {"Super strength(1)", "Super strength(2)", "Super strength(3)", "Super strength(4)"};
        for (String name : superStrengths) {
            if (Inventory.contains(name)) {
                Inventory.interact(name);
                Logger.log("Sipped: " + name);
                int betweenSips = getRandomInt(3_000, 4_000);
                Sleep.sleep(betweenSips);
                break; // Only drink one dose per call
            }
        }

        // Drink Super attack from lowest to highest dose
        String[] superAttacks = {"Super attack(1)", "Super attack(2)", "Super attack(3)", "Super attack(4)"};
        for (String name : superAttacks) {
            if (Inventory.contains(name)) {
                Inventory.interact(name);
                Logger.log("Sipped: " + name);
                int afterSips = getRandomInt(3_000, 4_000);
                Sleep.sleep(afterSips);
                break; // Only drink one dose per call
            }
        }
    }

    private void drinkRangingPotions(Skill currentSkill){
        // Drink Ranging potion from lowest to highest dose
        String[] rangingPotions = {"Ranging potion(1)", "Ranging potion(2)", "Ranging potion(3)", "Ranging potion(4)"};
        for (String name : rangingPotions) {
            if (Inventory.contains(name)) {
                Inventory.interact(name);
                int betweenSips = getRandomInt(2_000, 4_000);
                Sleep.sleep(betweenSips);
                int rangeLevelBoosted = Skills.getBoostedLevel(currentSkill); //Skill.STRENGTH);
                Logger.log("Sipped: " + name + " Boosted Ranged level: " + rangeLevelBoosted);
                break; // Only drink one dose per call
            }
        }
    }

    private void drinkMagicPotions(Skill currentSkill){
        // Drink Ranging potion from lowest to highest dose
        String[] magicPotions = {"Magic potion(1)", "Magic potion(2)", "Magic potion(3)", "Magic potion(4)"};
        for (String name : magicPotions) {
            if (Inventory.contains(name)) {
                Inventory.interact(name);
                int betweenSips = getRandomInt(2_000, 4_000);
                Sleep.sleep(betweenSips);
                int rangeLevelBoosted = Skills.getBoostedLevel(currentSkill); //Skill.STRENGTH);
                break; // Only drink one dose per call
            }
        }
    }

    private boolean hasRequiredSupplies(int foodId, int minFood, int minHealth) {
        int currentFood = Inventory.count(foodId);
        int currentHealth = getLocal().getHealthPercent();
        boolean sufficient = currentFood >= minFood;
        if (!sufficient) {
            Logger.log("We have " + currentFood + " food and only " + currentHealth + "% health left. Going to bank for food.");
        }
        return sufficient;
    }

    private void restockSupplies(int foodId) {
        Tile geTeleTile = new Tile(3162, 3477);

        Walking.walk(geTeleTile);
        Sleep.sleep(1_000, 2_500);
        Tile geBankTile = new Tile(3167, 3488);
        Walking.walk(geBankTile);
        Sleep.sleep(3_000, 4_500);
        Logger.log("Arrived to Grand Exchange");

        //Bank.open
        //GrandExchange.open
        int bankingPause = getRandomInt(1_000, 2_500);
        Bank.open();
        Sleep.sleep(3_000, 4_500);
        Bank.depositAllItems();
        Sleep.sleep(3_000, 4_500);

        String[] ringOfWealth = {"Ring of wealth (1)", "Ring of wealth (2)", "Ring of wealth (3)", "Ring of wealth (4)", "Ring of wealth (5)"};
        String[] skillsNecklace = {"Skills necklace(1)", "Skills necklace(2)", "Skills necklace(3)", "Skills necklace(4)", "Skills necklace(5)", "Skills necklace(6)"};

        if(getHealthPercent() < 95) {
            Bank.withdraw("Lobster", 6);
            Bank.close();
            while(getHealthPercent() < 100) {
                Food.eat(100, true);
                Sleep.sleep(2_500, 3_000);
            }
            Bank.open();
            Sleep.sleep(3_000, 4_500);
            Bank.depositAllItems();
        }

        for (String name : ringOfWealth) {
            if (Bank.contains(name)) {
                Bank.withdraw(name, 1);
                Sleep.sleep(bankingPause);
                break;
            }
        }
        for (String name : skillsNecklace) {
            if (Bank.contains(name)) {
                Bank.withdraw(name, 1);
                Sleep.sleep(bankingPause);
                break;
            }
        }

        if(gui.getSelectedCombatType().equals("Melee")) {
            Bank.withdraw("Super strength(4)", 4);
            Sleep.sleep(bankingPause);
            Bank.withdraw("Super attack(4)", 4);
            Sleep.sleep(bankingPause);
        }
        else if (gui.getSelectedCombatType().equals("Range")) {
            Bank.withdraw("Ranging potion(4)", 4);
            Sleep.sleep(bankingPause);
        }
        else if (gui.getSelectedCombatType().equals("Magic")) {
            Bank.withdrawAll("Chaos rune");
            Bank.withdrawAll("Air rune");
            Bank.withdraw("Magic potion(4)", 3);
            Sleep.sleep(bankingPause);
        }

        Bank.withdrawAll(foodId);
        Sleep.sleep(4_000, 5_000);

        Tile woodcuttingGuild = new Tile(1660, 3501);
        while (!getLocal().getTile().equals(woodcuttingGuild)) {
            Walking.walk(woodcuttingGuild);
            Sleep.sleep(500, 1_500); // Shorter sleep for repeated checks
        }
    }

    private void checkAndEatFoodIfLow() {
        int preEatHealth = getLocal().getHealthPercent();
        boolean ate = false;

        while(getLocal().getHealthPercent() < 75) {
            Food.eat(75, true); // Eat food until health is above 75%
            Sleep.sleep(2_000, 3_000); // Wait a second before checking again
            ate = true;

            if(!ate){
                break;
            }
        }

        if (ate) {
            Logger.log("Health " + preEatHealth + "% eating to " + getLocal().getHealthPercent() + "%");
        }
        else if(!ate){
            Logger.log("Health " + preEatHealth + "% is above 75%, no need to eat.");
        }
    }

    private boolean spawnChecks(int foodId, int minFood, int minHealth) {
        Logger.log("Spawn Check");
        if (!hasRequiredSupplies(foodId, minFood, minHealth)) {
            restockSupplies(foodId);
            return true; // Restock happened, restart loop
        }
        checkAndEatFoodIfLow();
        return false; // No restock, continue
    }

    private void waitOutOfCombat() {
        // Wait until out of combat for 5-10 consecutive seconds, or 10 seconds max
        // add random event check here so this doesn't trigger during a random event but starts after
        int waitTime = 0;
        int outOfCombatTime = 0;
        int requiredOutOfCombat = getRandomInt(5_000, 10_000); // 5-10 seconds
        Logger.log("Resetting in 10 seconds or if out of combat for " + (requiredOutOfCombat / 1000) + " seconds");
        while (waitTime < 10_000) { // 10 seconds max
            if (!getLocal().isInCombat()) {
                outOfCombatTime += 1_000;
                if (outOfCombatTime >= requiredOutOfCombat) {
                    break;
                }
            } else {
                outOfCombatTime = 0;
            }
            waitTime += 1_000;
        }
    }

    private void inventorySkillsManagement() {
        Skill currentSkill = getCurrentSkill();
        int skillChance = getRandomInt(30, 40);
        int inventoryChance = getRandomInt(60, 90);
        int tabActions = getRandomInt(1_500, 2_500);

        if (random.nextInt(100) < skillChance) {
            //if(!Tab.isOpen(Tab.SKILLS)) {
            Logger.log("Opening skills tab (chance: " + skillChance + "%)");
            Skills.open();
            Sleep.sleep(tabActions);
            Skills.hoverSkill(currentSkill);
            Sleep.sleep(2_000, 4_000);
            //}
        }

        if (random.nextInt(100) < inventoryChance) {
            if (!Inventory.isOpen()) {
                Logger.log("Opening inventory (chance: " + inventoryChance + "%)");
                Inventory.open();
                Sleep.sleep(tabActions);
            }
        }
    }

    private Tile getSelectedSpawn(){
        String selectedSpawn = gui.getSelectedSpawn();
        switch (selectedSpawn) {
            case "1":
                return new Tile(1670, 9823); // Crab Spawn 1
            case "2":
                return new Tile(1673, 9830); // Crab Spawn 2 - Top
                //return new Tile(1671, 9822); // Crab Spawn 2 - bottom
            case "3":
                return new Tile(1668, 9832); // Crab Spawn 3
            case "4":
                return new Tile(1679, 9822); // Crab Spawn 4
            default:
                Logger.log("No valid spawn selected, defaulting to Crab Spawn 3");
                return new Tile(1668, 9832); // Default to Crab Spawn 3
        }
    }

    private Skill getCurrentSkill() {
        String combatSkillType = gui.getSelectedCombatType();
        switch (combatSkillType) {
            case "Melee":
                String combatStyle = gui.getSelectedCombatStyle();
                switch (combatStyle) {
                    case "Attack":
                         return Skill.ATTACK;
                    case "Strength":
                        return Skill.STRENGTH;
                    case "Defence":
                        return Skill.DEFENCE;
                    default:
                        return Skill.STRENGTH;
                }
            case "Range":
                return Skill.RANGED;
            case "Magic":
                return Skill.MAGIC;
            default:
                Logger.log("No valid combat type selected, defaulting to Strength");
                return Skill.STRENGTH; // Default to Strength
        }
    }

    private void getStats(Skill currentSkill, int startingExp) {
        int rangeLevel = Skills.getRealLevel(currentSkill); //Skill.STRENGTH); //MAGIC
        int currentExp = Skills.getExperience(currentSkill); //Skill.STRENGTH); //MAGIC
        int expTillLevel = Skills.getExperienceToLevel(currentSkill); //Skill.STRENGTH); //MAGIC
        long elapsedMillis = System.currentTimeMillis() - scriptStartTime;
        long elapsedSeconds = elapsedMillis / 1000;
        long elapsedMinutes = elapsedSeconds / 60;
        String timeString;
        if (elapsedMinutes < 60) {
            timeString = elapsedMinutes + " min";
        } else {
            long hours = elapsedMinutes / 60;
            long minutes = elapsedMinutes % 60;
            timeString = hours + ":" + String.format("%02d", minutes) + " hr";
        }
        double expPerHour = getExpPerHour(currentExp, startingExp);
        String timeToLevelString = "N/A";
        if (expPerHour > 0) {
            double hoursToLevel = expTillLevel / expPerHour;
            int hours = (int) hoursToLevel;
            int minutes = (int) Math.round((hoursToLevel - hours) * 60);
            if (hours > 0) {
                timeToLevelString = hours + ":" + String.format("%02d", minutes) + " hr";
            } else {
                timeToLevelString = minutes + " min";
            }
        }
        //Logger.log("Current Ranged Level: " + rangeLevel + " Starting Ranged Level: " + startingRangeLevel);
        Logger.log("Exp Gained: " + (currentExp - startingExp) + " over " + resetCount + " resets in " + timeString);
        Logger.log("Exp/Hour: " + (int)expPerHour + " Exp till next level: " + expTillLevel + " Time to next level: " + timeToLevelString);
    }

    private void setSpeedAndCombat(){
        MouseProfile.setSpeed(mouseSpeed);
        Combat.toggleAutoRetaliate(true); // Enable auto-retaliate

        String combatType = gui.getSelectedCombatType();
        if (combatType != null) {
            switch (combatType) {
                case "Melee":
                    String combatStyle = gui.getSelectedCombatStyle();
                    switch (combatStyle) {
                        case "Attack":
                            setCombatStyle(ATTACK);
                            break;
                        case "Strength":
                            setCombatStyle(STRENGTH);
                            break;
                        case "Defence":
                            setCombatStyle(DEFENCE);
                            break;
                        default:
                            setCombatStyle(STRENGTH);
                            break;
                    }
                    break;
                case "Range":
                    setCombatStyle(RANGED_RAPID);
                    break;
                case "Magic":
                    Magic.setAutocastSpell(FIRE_BOLT);
                    break;
                default:
                    // do I need a default case here?
                    break;
            }
        }

        Logger.log("Mouse Speed: " + String.format("%.2f", MouseProfile.getSpeed()) + " Combat Style: " + getCombatStyle() + " Auto retaliate: " + Combat.isAutoRetaliateOn());
    }

    private int getRandomInt(int min, int max) {
        return random.nextInt((max - min) + 1) + min;
    }

    private double getExpPerHour(int currentExp, int startingExp) {
        long elapsedMillis = System.currentTimeMillis() - scriptStartTime;
        double elapsedHours = elapsedMillis / 3600000.0;
        if (elapsedHours == 0) return 0;
        int expGained = currentExp - startingExp;
        return expGained / elapsedHours;
    }

    private String formatMillisToMinSec(int millis) {
        int totalSeconds = millis / 1000;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    private void createGUI() {
        gui = new GUI();
        gui.getStartButton().addActionListener(e -> {
            scriptStarted = true;
            boolean timerEnabled = gui.isScriptTimerEnabled();
            if (timerEnabled) {
                scriptDuration = gui.getEndScriptSlider(); // in hours
            }
            else {
                scriptDuration = 9999999; // effectively infinite
            }
            gui.dispose();
        });
        Canvas canvas = Client.getInstance().getCanvas();
        if (canvas != null) {
            gui.setLocationRelativeTo(canvas);
        }
        else {
            gui.setLocationRelativeTo(null);
        }
    }
}
