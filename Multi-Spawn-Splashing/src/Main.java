import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.interactive.NPCs;
import org.dreambot.api.methods.magic.Magic;
import org.dreambot.api.methods.map.Tile;
import org.dreambot.api.methods.skills.Skill;
import org.dreambot.api.methods.skills.Skills;
import org.dreambot.api.methods.walking.impl.Walking;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Logger;
import org.dreambot.api.utilities.Sleep;
import org.dreambot.api.wrappers.interactive.NPC;
import org.dreambot.api.methods.container.impl.Inventory;
import java.util.Random;
import static org.dreambot.api.methods.interactive.Players.getLocal;
import static org.dreambot.api.methods.magic.Normal.FIRE_STRIKE;
import static org.dreambot.api.methods.magic.Normal.WIND_STRIKE;
import javax.swing.SwingUtilities;
import java.awt.Canvas;
import org.dreambot.api.Client;

/*
 1. Option between wind strike and fire strike
    - Radio button
 2. Slider for short and long AFK times
    2.a average AFK minimum 8 minutes, maximum 25 minutes
    2.b long AFK minimum 30 minutes, maximum 60 minutes
    2.c percentage chance for average AFK time (default 80%) 60-80%
     - Three individual sliders, one for each of the above
 3. End Script timer - 1 to 4 hours
    - Slider with 15 minute increments
 4. Button to start script, loop does not start until button is pressed
    - Button at the bottom in the middle
*/

@ScriptManifest(version =  0.62, author = "netcore",
        category = Category.MAGIC,
        name ="Splash Port Sarim",
        description = "Splash script for Port Sarim")

public class Main extends AbstractScript {
    private SplashScriptGUI gui;
    private volatile boolean scriptStarted = false;
    private final Random random = new Random();
    //Tile catherbySpot = new Tile(2804, 3428);
    private long scriptStartTime = System.currentTimeMillis();
    int mouseSpeed = getRandomInt(10, 20);
    int startingExp = Skills.getExperience(Skill.MAGIC);
    int startingMagicLevel = Skills.getRealLevel(Skill.MAGIC);
    int resetCount = 0;
    private long totalMinutes = 0;
    private long expMinutes = 0;
    private long nonExpMinutes = 0;
    private int lastAfkMinutes = 0; // To display last AFK duration
    private int averageAfk;
    private int longAfk;
    private int afkChancePercent;
    private int scriptDuration = 9999999;
    private NPC npcTarget;
    private int avgAfkMin;
    private int avgAfkMax;
    private int longAfkMin;
    private int longAfkMax;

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

        int betweenActions = getRandomInt(2_500, 4_500); // Random time between actions
        int walkActions = getRandomInt(1_500, 2_500); // Random time for walking actions
        setSpeedAndCombat();
        Sleep.sleep(walkActions);

        Tile selectedSpot = getSelectedSpot();
        Logger.log("Selected spot for splashing: " + selectedSpot);

        double distance = getLocal().getTile().distance(selectedSpot);
        if(distance > 2) {
            Logger.log("Walking to splash spot");
            while(!getLocal().getTile().equals(selectedSpot)) {
                Walking.walk(selectedSpot);
                Sleep.sleep(walkActions);
                Sleep.sleep(walkActions);
            }
        }

        getStats();
        Sleep.sleep(walkActions);

        //default NPC target
        npcTarget = getNpcTarget();

        while(getLocal().isInCombat()){
            if(npcTarget != null && npcTarget.isInCombat()) {
                npcTarget.interact("Attack");
                Logger.log("Continue splashing on " + npcTarget.getName());
                Sleep.sleep(betweenActions);
                break;
            }
        }
        while(!getLocal().isInCombat()) {
            if(npcTarget != null && !npcTarget.isInCombat()) {
                npcTarget.interact("Attack");
                Logger.log("Start splashing on " + npcTarget.getName());
                Sleep.sleep(betweenActions);
                break;
            }
        }

        inventorySkillsManagement();

        // 80% chance to take an average AFK time (12-22 minutes), 20% chance to take a long AFK time (22-30 minutes)
        //int afkTime = random.nextInt(100) < afkChancePercent ? averageAfk : longAfk;
        int averageAfk = getRandomInt(avgAfkMin, avgAfkMax);
        int longAfk = getRandomInt(longAfkMin, longAfkMax);
        int afkTime = random.nextInt(100) < afkChancePercent ? averageAfk : longAfk;
        lastAfkMinutes = afkTime / 60000;
        totalMinutes += lastAfkMinutes;
        expMinutes += Math.min(20, lastAfkMinutes);
        nonExpMinutes += Math.max(0, lastAfkMinutes - 20);
        Mouse.moveOutsideScreen();
        Logger.log("AntiBan: Is mouse on screen: " + Mouse.isMouseInScreen());
        Logger.log("AFK for " + lastAfkMinutes + " minutes");
        Sleep.sleep(afkTime);

        resetCount = resetCount + 1;

        return 1000;
    }

    private void inventorySkillsManagement() {
        int magicSkillChance = getRandomInt(30, 40);
        int inventoryChance = getRandomInt(60, 90);
        int tabActions = getRandomInt(1_500, 2_500);

        if (random.nextInt(100) < magicSkillChance) {
                Logger.log("Opening skills tab (chance: " + magicSkillChance + "%)");
                Skills.open();
                Sleep.sleep(tabActions);
                Skills.hoverSkill(Skill.MAGIC);
                Sleep.sleep(2_000, 4_000);
        }

        if (random.nextInt(100) < inventoryChance) {
            if (!Inventory.isOpen()) {
                Logger.log("Opening inventory (chance: " + inventoryChance + "%)");
                Inventory.open();
                Sleep.sleep(tabActions);
            }
        }
    }

    private void setSpeedAndCombat(){

        MouseProfile.setSpeed(mouseSpeed);

        if (gui != null) {
            String selectedSpell = gui.getSelectedSpell();
            if ("Fire Strike".equals(selectedSpell)) {
                if (Magic.getAutocastSpell() != FIRE_STRIKE) {
                    Magic.setAutocastSpell(FIRE_STRIKE);
                }
            } else if ("Wind Strike".equals(selectedSpell)) {
                if (Magic.getAutocastSpell() != WIND_STRIKE) {
                    Magic.setAutocastSpell(WIND_STRIKE);
                }
            }
        }
    }

    // Define tile arrays for each location
    private final Tile[] portSarimTiles = {
            new Tile(3026, 3204),
            new Tile(3029, 3205),
            new Tile(3028, 3207)
    };

    private final Tile[] ardougnePierTiles = {
            new Tile(2693, 3268),
            new Tile(2693, 3272),
            new Tile(2693, 3278)
    };

    // Returns a random tile from the selected location
    private Tile getSelectedSpot() {
        int splashLocation = gui.getSplashLocation();
        Logger.log("Selected splash location: " + splashLocation);
        switch (splashLocation) {
            case 0: // Port Sarim
                return portSarimTiles[random.nextInt(portSarimTiles.length)];
            case 1: // Ardougne Pier
                return ardougnePierTiles[random.nextInt(ardougnePierTiles.length)];
            case 2: // Random
                Tile[][] allLocations = {portSarimTiles, ardougnePierTiles};
                Tile[] randomLocation = allLocations[random.nextInt(allLocations.length)];
                return randomLocation[random.nextInt(randomLocation.length)];
            default:
                return portSarimTiles[random.nextInt(portSarimTiles.length)];
        }
    }

    private NPC getNpcTarget() {
        if (isWithinDistance(portSarimTiles, 10)) {
            return NPCs.closest("Seagull");
        } else if (isWithinDistance(ardougnePierTiles, 10)) {
            return NPCs.closest("Chicken");
        }
        return null;
    }

    // Utility method
    private boolean isWithinDistance(Tile[] tiles, int distance) {
        Tile playerTile = getLocal().getTile();
        for (Tile tile : tiles) {
            if (playerTile.distance(tile) <= distance) {
                return true;
            }
        }
        return false;
    }

    private void getStats(){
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
        double expPercent = totalMinutes > 0 ? (expMinutes * 100.0) / totalMinutes : 0.0;

        Logger.log("[AFK Summary] Gaining experience " + String.format("%.2f", expPercent) + "% of the time");
        Logger.log("Current Magic Level: " + magicLevel + " Starting Magic Level: " + startingMagicLevel);
        Logger.log("Exp Gained: " + (currentExp - startingExp) + " over " + resetCount + " resets in " + timeString);
        Logger.log("Exp/Hour: " + (int)expPerHour + " Exp till next level: " + expTillLevel + " Time to next level: " + timeToLevelString);
    }

    private int getRandomInt(int min, int max) {
        return random.nextInt((max - min) + 1) + min;
    }

    private double getExpPerHour(int currentExp) {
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
        gui = new SplashScriptGUI();
        gui.getStartButton().addActionListener(e -> {
            scriptStarted = true;
            // Get slider values from GUI and convert to ms
            afkChancePercent = gui.getAvgAfkChance();
            avgAfkMin = gui.getAvgAfkSliderMin() * 60_000;
            avgAfkMax = gui.getAvgAfkSliderMax() * 60_000;
            longAfkMin = gui.getLongAfkSliderMin() * 60_000;
            longAfkMax = gui.getLongAfkSliderMax() * 60_000;
            int splashLocation = gui.getSplashLocation();
            averageAfk = getRandomInt(avgAfkMin, avgAfkMax);
            longAfk = getRandomInt(longAfkMin, longAfkMax);
            boolean timerEnabled = gui.isScriptTimerEnabled();
            if (timerEnabled) {
                scriptDuration = gui.getEndScriptSlider(); // in hours
            }
            else {
                scriptDuration = 9999999; // effectively infinite
            }

            // Log the values here
            Logger.log("Min avg: " + (avgAfkMin / 60_000));
            Logger.log("Max avg: " + (avgAfkMax / 60_000));
            Logger.log("Min Long: " + (longAfkMin / 60_000));
            Logger.log("Max Long: " + (longAfkMax / 60_000));
            Logger.log("Avg Chance: " + afkChancePercent + "%");
            Logger.log("Script Duration: " + scriptDuration + " hours");

            gui.dispose();
        });
        Canvas canvas = Client.getInstance().getCanvas();
        if (canvas != null) {
            gui.setLocationRelativeTo(canvas);
        } else {
            gui.setLocationRelativeTo(null);
        }
    }
}
