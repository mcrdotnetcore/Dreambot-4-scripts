import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.container.impl.Inventory;
import org.dreambot.api.methods.magic.Magic;
import org.dreambot.api.methods.skills.Skill;
import org.dreambot.api.methods.skills.Skills;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Logger;
import org.dreambot.api.utilities.Sleep;
import org.dreambot.api.wrappers.items.Item;
import java.util.Random;
import static org.dreambot.api.methods.magic.Magic.*;
import static org.dreambot.api.methods.magic.Normal.HIGH_LEVEL_ALCHEMY;
import static org.dreambot.api.methods.magic.Normal.LOW_LEVEL_ALCHEMY;
import static org.dreambot.api.methods.magic.Normal.VARROCK_TELEPORT;
import static org.dreambot.api.methods.magic.Normal.CAMELOT_TELEPORT;
import org.dreambot.api.methods.worldhopper.WorldHopper;
import org.dreambot.api.methods.world.*;

//To do
// Add loop that randomises intensity, so every 5-10 minutes the player might take a 30 second to 60 second break
// After an hour can this be 4-7 minutes
// when logged out, wait a good 10-30 seconds before starting to relog in
// Add ability to go to bank and withdraw everything you need to get started (exclude restock for now)
// small menu to pick a few different teleports due to requirements(quests)
// ability to type in a text box what single item you want to alch (stackable only for now)

//Metadata for the script
@ScriptManifest(version =  0.34, author = "netcore",
        category = Category.MAGIC,
        name ="Tele Alch",
        description = "This will try and Tele-Alch items in your inventory.")

public class Telealch extends AbstractScript{
    private final Random random = new Random();
    private long lastExpBreak = System.currentTimeMillis();
    private final long expBreakInterval = 600_000; // 10 minutes in ms
    private long lastWorldHop = System.currentTimeMillis();
    private long worldHopInterval = getRandomMillis(70, 120); // 10 minutes in ms
    private long lastMicroBreak = System.currentTimeMillis();
    private long lastShortBreak = System.currentTimeMillis();
    private long lastLongBreak = System.currentTimeMillis();
    private long nextMicroBreak = getRandomMillis(0, 0, 45, 80); // 45-80 sec
    private long nextShortBreak = getRandomMillis(5, 10); // 5-10 min
    private long nextLongBreak = getRandomMillis(45, 60); // 60-70 min
    private MyInventory myInventory = new MyInventory(0,
            0, 0);
    private long totalMinutes = 0;
    private long scriptStartTime = System.currentTimeMillis();
    int mouseSpeed = getRandomInt(5, 10);
    int startingExp = Skills.getExperience(Skill.MAGIC);
    int startingMagicLevel = Skills.getRealLevel(Skill.MAGIC);
    int magicSkillChance = getRandomInt(30, 40);

    @Override
    public int onLoop(){
        MouseProfile.setSpeed(mouseSpeed);
        long now = System.currentTimeMillis();

        // Long break logic
        if (now - lastLongBreak > nextLongBreak) {
            int longBreak = getRandomInt(240_000, 420_000); // 4-7 min
            Logger.info("Taking a long break for " + (longBreak / 1000) + " seconds.");
            Mouse.moveOutsideScreen();
            sleep(longBreak);
            lastLongBreak = now;
            nextLongBreak = getRandomMillis(60, 70);
            lastShortBreak = now; // reset short break timer
            nextShortBreak = getRandomMillis(5, 10);
            magicSkillChance = getRandomInt(60, 90);
            inventorySkillsManagement(magicSkillChance);
            return 1200;
        }

        // Short break logic
        else if (now - lastShortBreak > nextShortBreak) {
            int shortBreak = getRandomInt(20_000, 60_000); // 20-60 sec
            Logger.info("Taking a short break for " + (shortBreak / 1000) + " seconds.");
            Logger.info("Inventory updated: Law runes = " + myInventory.lawRunes +
                ", Nature runes = " + myInventory.natureRunes +
               ", Rune arrows = " + myInventory.runeArrows);
            Mouse.moveOutsideScreen();
            sleep(shortBreak);
            lastShortBreak = now;
            nextShortBreak = getRandomMillis(5, 10);
            magicSkillChance = getRandomInt(30, 40);
            inventorySkillsManagement(magicSkillChance);
            return 1200;
        }

        // Micro break logic
        else if (now - lastMicroBreak > nextMicroBreak) {
            int microBreak = getRandomInt(5_000, 12_000); // 5-9 sec
            Logger.info("Taking a micro break for " + (microBreak / 1000) + " seconds.");
            Mouse.moveOutsideScreen();
            sleep(microBreak);
            lastMicroBreak = now;
            nextMicroBreak = getRandomMillis(0, 0, 45, 80); // 45-80 sec
            return 1200;
            }

        else if (now - lastExpBreak >= expBreakInterval) {
            getStats();
            lastExpBreak = now;
            return 1200;
        }

        else if(now - lastWorldHop > worldHopInterval) {
            worldHop();
            lastWorldHop = now;
            worldHopInterval = getRandomMillis(70, 120); // 70-120 minutes
            return 1200;
        }

        // 1. Get the current inventory state
        getInventory();
//        Logger.info("Inventory updated: Law runes=" + myInventory.lawRunes +
//                ", Nature runes=" + myInventory.natureRunes +
//                ", Rune arrows=" + myInventory.runeArrows);

        // 2. Check if the player can teleport
        if (CanTele() != null) {
            org.dreambot.api.methods.magic.Normal alchSpell = CanAlch();
            int betweenActions = getRandomInt(500, 1000);
            //Logger.info(betweenActions + "ms between actions");
            sleep(betweenActions);
            // 3. Alch
            if (alchSpell != null) {
                Alchemy(alchSpell);
                int alchInt = getRandomInt(750, 1750);
                //Logger.info("alch sleep " + alchInt + "ms");
                sleep(alchInt);
            }
            // 4. Teleport
            Teleport();
            int teleInt = getRandomInt(500, 1200);
            //Logger.info("tele sleep " + teleInt);
            sleep(teleInt);
        }
        else if (CanTele() == null && CanAlch() == null) {
            Logger.info("No actions possible: missing runes or items.");
        }

        // 5. Start the loop again
        int returnInt = getRandomInt(1000, 2000);
        return returnInt;
    }

    private void getStats() {
        int magicLevel = Skills.getRealLevel(Skill.MAGIC);
        int currentExp = Skills.getExperience(Skill.MAGIC);
        int expTillLevel = Skills.getExperienceToLevel(Skill.MAGIC);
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
        double expPerHour = getExpPerHour(currentExp);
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
        double expPercent = totalMinutes > 0 ? (elapsedMinutes * 100.0) / totalMinutes : 0.0;

        Logger.log("[AFK Summary] Gaining experience " + String.format("%.2f", expPercent) + "% of the time");
        Logger.log("Current Magic Level: " + magicLevel + " Starting Magic Level: " + startingMagicLevel);
        // Remove or define resetCount if needed
        Logger.log("Exp Gained: " + (currentExp - startingExp) + " over " + timeString);
        Logger.log("Exp/Hour: " + (int)expPerHour + " Exp till next level: " + expTillLevel + " Time to next level: " + timeToLevelString);
    }

    private double getExpPerHour(int currentExp) {
        long elapsedMillis = System.currentTimeMillis() - scriptStartTime;
        double elapsedHours = elapsedMillis / 3600000.0;
        if (elapsedHours == 0) return 0;
        int expGained = currentExp - startingExp;
        return expGained / elapsedHours;
    }

    private long getRandomMillis(int minMinutes, int maxMinutes, int minSeconds, int maxSeconds) {
        int totalMillis = 0;
        if (minMinutes > 0 || maxMinutes > 0) {
            totalMillis += (minMinutes * 60_000) + random.nextInt((maxMinutes - minMinutes + 1) * 60_000);
        }
        if (minSeconds > 0 || maxSeconds > 0) {
            totalMillis += (minSeconds * 1000) + random.nextInt((maxSeconds - minSeconds + 1) * 1000);
        }
        return totalMillis;
    }

    private long getRandomMillis(int minMinutes, int maxMinutes) {
        return (minMinutes * 60_000L) + random.nextInt((maxMinutes - minMinutes + 1) * 60_000);
    }

    private int getRandomInt(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    public org.dreambot.api.methods.magic.Normal CanAlch() {
        if (Magic.canCast(HIGH_LEVEL_ALCHEMY)
                && myInventory.natureRunes > 0
                && myInventory.runeArrows > 0) {
            return HIGH_LEVEL_ALCHEMY;
        }
        if (Magic.canCast(LOW_LEVEL_ALCHEMY)
                && myInventory.natureRunes > 0
                && myInventory.runeArrows > 0) {
            return LOW_LEVEL_ALCHEMY;
        }
        return null;
    }

    public org.dreambot.api.methods.magic.Normal CanTele(){
        if (Magic.canCast(CAMELOT_TELEPORT)
                && myInventory.lawRunes > 0){
            return CAMELOT_TELEPORT;
        }
            Logger.log("You do not have the skill or runes to cast Camelot teleport.");
            return null;
    }

    // Method to cast teleport spell
    public void Teleport(){
        int teleCount = 0;
        boolean teleCasted = Magic.castSpell(CAMELOT_TELEPORT);

        if (teleCasted) {
            teleCount = teleCount + 1;
            //Logger.log(teleCount + " : Teleport casted: " + MyInventory.lawRuneConst + ":  remaining" + myInventory.lawRunes);
        }
        else{
            Logger.log("Failed to cast teleport spell. Check your runes or spellbook.");
        }
    }

    // Method to perform high alchemy
    public void Alchemy(org.dreambot.api.methods.magic.Normal alchSpell) {
        int alchCount = 0;
        Item runeArrow = Inventory.get(Item -> Item != null && Item.getName().equals(MyInventory.runeArrowConst));
        int betweenAlch = getRandomInt(500, 1000);
        boolean alchCasted = Magic.castSpellOn(alchSpell, runeArrow);

        if (alchCasted){
            alchCount = alchCount + 1;
            //Logger.log(alchCount + " High Alchemy's casted on: " + MyInventory.runeArrowConst +
                    //"remaining " + MyInventory.natureRuneConst + ": " + myInventory.natureRunes + " " +
                    //MyInventory.runeArrowConst + ": " + myInventory.runeArrows);
        }
        else{
            Logger.log("Failed to cast high alchemy spell. Check your arrows, runes or spellbook.");
        }
    }

    public void worldHop(){
        World world = Worlds.getRandomWorld(w -> w.isMembers() && !w.isPVP() && w.getMinimumLevel() == 0);
        Logger.log("Hopped to world: " + Worlds.getCurrentWorld());
        WorldHopper.hopWorld(world);
        Mouse.moveOutsideScreen();
        Sleep.sleep(10_000, 15_000);
        magicSkillChance = getRandomInt(80, 90);
        inventorySkillsManagement(magicSkillChance);
        Logger.log("Hopped to world: " + Worlds.getCurrentWorld());
    }

    private void inventorySkillsManagement(int magicSkillChance) {
        //int magicSkillChance = getRandomInt(30, 40);
        int tabActions = getRandomInt(1_500, 2_500);

        if (random.nextInt(100) < magicSkillChance) {
            Logger.log("Opening skills tab (chance: " + magicSkillChance + "%)");
            Skills.open();
            Sleep.sleep(tabActions);
            Skills.hoverSkill(Skill.MAGIC);
            Sleep.sleep(3_000, 5_000);
        }
    }

    // Method to get the current inventory state
    public void getInventory(){
        Inventory.getInventoryWidget();
        myInventory.lawRunes = Inventory.count("Law rune");
        myInventory.natureRunes = Inventory.count("Nature rune");
        myInventory.runeArrows = Inventory.count("Rune arrow");
    }

    // Class to hold the inventory state
    public static class MyInventory {
        public static final String lawRuneConst = "Law rune";
        public static final String natureRuneConst = "Nature rune";
        public static final String runeArrowConst = "Rune arrow";

        public int lawRunes; //id 563
        public int natureRunes; //id 561
        public int runeArrows; //id 892

        public MyInventory(int lawRunes, int natureRunes, int runeArrows) {
            this.lawRunes = lawRunes;
            this.natureRunes = natureRunes;
            this.runeArrows = runeArrows;
        }
    }
}
