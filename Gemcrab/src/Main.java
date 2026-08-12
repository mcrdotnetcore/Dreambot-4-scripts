// java
import org.dreambot.api.Client;
import org.dreambot.api.data.consumables.Food;
import org.dreambot.api.input.Mouse;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.combat.CombatStyle;
import org.dreambot.api.methods.container.impl.Inventory;
import org.dreambot.api.methods.dialogues.Dialogues;
import org.dreambot.api.methods.interactive.NPCs;
import org.dreambot.api.methods.map.Tile;
import org.dreambot.api.methods.skills.Skill;
import org.dreambot.api.methods.skills.Skills;
import org.dreambot.api.methods.walking.impl.Walking;
import org.dreambot.api.script.AbstractScript;
import javax.swing.SwingUtilities;

import static org.dreambot.api.methods.combat.Combat.*;
import static org.dreambot.api.methods.combat.CombatStyle.STRENGTH;
import static org.dreambot.api.methods.interactive.Players.getLocal;

import org.dreambot.api.methods.interactive.GameObjects;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;
import org.dreambot.api.utilities.Logger;
import org.dreambot.api.utilities.Sleep;
import org.dreambot.api.wrappers.interactive.GameObject;
import org.dreambot.api.wrappers.interactive.NPC;

import java.awt.Canvas;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@ScriptManifest(version =  0.13, author = "netcore",
        category = Category.COMBAT,
        name ="GemCrab Killa",
        description = "Helps you start out!")
public class Main extends AbstractScript {

    private GUI gui;
    private boolean scriptStarted = false;

    // Original-style timer: hours set by GUI; large number disables
    private int scriptDuration = 9_999_999;
    private long scriptStartAt = 0L;

    // XP logging
    private boolean hasExpBeenRead = false;
    private int startingExp = 0;
    private static final long EXP_LOG_INTERVAL_MS = 180_000L; // 3 minutes
    private long lastExpLogAt = 0L;

    // Cache user selections so we can read them after GUI is disposed
    private String selectedCombatType = null;
    private String selectedCombatStyle = null;

    private static final List<Location> LOCATIONS = Arrays.asList(
            new Location(new Tile(1352, 3122, 0), new Tile(1350, 3123, 0)),
            new Location(new Tile(1245, 3038, 0), new Tile(1245, 3035, 0)),
            new Location(new Tile(1277, 3168, 0), new Tile(1278, 3167, 0))
    );

    private static class Location {
        final Tile reset;
        final Tile exit;
        Location(Tile reset, Tile exit) { this.reset = reset; this.exit = exit; }
    }

    private static final int CAVE_EXIT_ID = 57631;

    private final Random random = new Random();
    int clickWait = getRandomInt(1_000, 2_000);
    int loadingWait = getRandomInt(3_000, 3_500);

    @Override
    public void onStart() {
        // init XP log timer
        lastExpLogAt = System.currentTimeMillis();
        createGUI();
    }

    @Override
    public int onLoop() {
        if (!scriptStarted) return 300;

        // Close level-up / click-to-continue popups
        if (handleClickToContinue()) {
            return 400;
        }

        // Stop after `scriptDuration` hours
        if (scriptStartAt > 0) {
            long elapsed = System.currentTimeMillis() - scriptStartAt;
            if (elapsed >= scriptDuration * 3_600_000L) {
                Logger.log("Script timer elapsed. Stopping.");
                stop();
                return -1;
            }
        }

        // Determine the skill being trained based on cached GUI choice
        Skill currentSkill = getCurrentSkill();

        // One-time XP baseline
        if (!hasExpBeenRead) {
            startingExp = Skills.getExperience(currentSkill);
            hasExpBeenRead = true;
        }

        // Throttled XP/hour log with TTL
        long now = System.currentTimeMillis();
        if (hasExpBeenRead && (now - lastExpLogAt) >= EXP_LOG_INTERVAL_MS) {
            int currentExp = Skills.getExperience(currentSkill);
            double xpPerHour = getExpPerHour(currentExp, startingExp);
            int expTillLevel = Skills.getExperienceToLevel(currentSkill);

            String ttl = "N/A";
            if (xpPerHour > 0) {
                double hoursToLevel = expTillLevel / xpPerHour;
                int hours = (int) hoursToLevel;
                int minutes = (int) Math.round((hoursToLevel - hours) * 60);
                ttl = (hours > 0) ? (hours + ":" + String.format("%02d", minutes) + " hr") : (minutes + " min");
            }

            Logger.log(String.format("[XP] %s: %.0f xp/h, TTL %s", currentSkill.name(), xpPerHour, ttl));
            lastExpLogAt = now;
        }

        int mouseSpeed = getRandomInt(10, 20);
        MouseProfile.setSpeed(mouseSpeed);
        applySelectedCombatStyle();

        while (!getLocal().isInCombat()) {
            Sleep.sleep(1_500, 2_500);
            NPC gemCrab = NPCs.closest("Gemstone Crab");
            if (gemCrab == null) {
                int afkTimeBeforeNextCrab = getRandomInt(15_000, 90_000);
                Logger.log("No Crab waiting " + (afkTimeBeforeNextCrab / 1000) + " seconds");
                Sleep.sleep(afkTimeBeforeNextCrab);
                Location loc = getClosestLocationByReset();
                //resetCrabSpawn(loc.reset);
                Sleep.sleep(1_000, 1_500);
                exitCave(loc.exit);
                return 5_000;
            }

            drinkPotions(currentSkill);
            gemCrab.interact("Attack");
            Logger.log("Attacking Crab");
            while (getHealthPercent() < 70) {
                Food.eat(100, true);
                Sleep.sleep(2_500, 3_000);
            }
            Mouse.moveOutsideScreen();
            Sleep.sleep(3_000, 5_000);
        }
        return 1000;
    }

    private static int getRandomInt(int min, int max) {
        return new Random().nextInt((max - min) + 1) + min;
    }

    private Location getClosestLocationByReset() {
        Location best = LOCATIONS.get(0);
        double bestDist = best.reset.distance();
        for (int i = 1; i < LOCATIONS.size(); i++) {
            Location loc = LOCATIONS.get(i);
            double d = loc.reset.distance();
            if (d < bestDist) { bestDist = d; best = loc; }
        }
        return best;
    }

    private void resetCrabSpawn(Tile resetTile) {
        while (!getLocal().getTile().equals(resetTile)) {
            Walking.walk(resetTile);
            Sleep.sleep(1_000, 2_500);
        }
    }

    private void exitCave(Tile caveExit) {
        if (getLocal().getTile().distance(caveExit) > 8) {
            Walking.walk(caveExit);
            Sleep.sleepUntil(() -> getLocal().getTile().distance(caveExit) <= 6, 6_000);
        }
        GameObject exit = findExitObjectNear(caveExit);
        if (exit == null) return;

        if (!exit.isOnScreen()) {
            Walking.walk(exit.getTile());
            Sleep.sleepUntil(exit::isOnScreen, 4_000);
        }

        String action = pickExitAction(exit);
        if (action == null) return;

        Tile beforeTile = getLocal().getTile();
        int beforePlane = beforeTile.getZ();

        for (int attempts = 0; attempts < 3; attempts++) {
            if (!exit.isOnScreen()) {
                Walking.walk(exit.getTile());
                Sleep.sleep(200, 450);
            }
            if (exit.interact(action)) {
                boolean moved = Sleep.sleepUntil(
                        () -> getLocal().getTile().getZ() != beforePlane || !getLocal().getTile().equals(beforeTile),
                        loadingWait + getRandomInt(800, 1200)
                );
                if (moved) return;
            }
            Sleep.sleep(250, 500);
            exit = findExitObjectNear(caveExit);
            if (exit == null) return;
        }
    }

    private String pickExitAction(GameObject go) {
        if (go == null) return null;
        String[] preferred = new String[]{"Crawl-through", "Crawl through", "Enter", "Exit"};
        for (String a : preferred) if (go.hasAction(a)) return a;
        String[] actions = go.getActions();
        if (actions != null) for (String a : actions) if (a != null && !a.trim().isEmpty()) return a;
        return null;
    }

    private GameObject findExitObjectNear(Tile tile) {
        GameObject byId = GameObjects.closest(CAVE_EXIT_ID);
        if (byId != null && byId.getTile() != null && byId.getTile().distance(tile) <= 5) return byId;
        return GameObjects.closest(go ->
                go != null && go.getTile() != null &&
                        go.getTile().distance(tile) <= 3 &&
                        go.hasAction("Crawl-through")
        );
    }

    // Determine training skill from cached selections
    private Skill getCurrentSkill() {
        String type = selectedCombatType;
        if (type == null) return Skill.STRENGTH;

        switch (type) {
            case "Melee": {
                String style = selectedCombatStyle;
                if (style == null) return Skill.STRENGTH;
                switch (style) {
                    case "Attack": return Skill.ATTACK;
                    case "Strength": return Skill.STRENGTH;
                    case "Defence": return Skill.DEFENCE;
                    default: return Skill.STRENGTH;
                }
            }
            case "Range": return Skill.RANGED;
            case "Magic": return Skill.MAGIC;
            default: return Skill.STRENGTH;
        }
    }

    // XP/hour helper using script start time
    private double getExpPerHour(int currentExp, int startingExp) {
        long elapsedMillis = System.currentTimeMillis() - scriptStartAt;
        double elapsedHours = elapsedMillis / 3_600_000.0;
        if (elapsedHours <= 0) return 0;
        int expGained = currentExp - startingExp;
        return expGained / elapsedHours;
    }

    // 3) Add this helper method in Main
    private void applySelectedCombatStyle() {
        CombatStyle style = CombatStyle.STRENGTH; // default

        String type = selectedCombatType;
        String melee = selectedCombatStyle;

        if ("Melee".equals(type)) {
            if ("Attack".equals(melee)) {
                style = CombatStyle.ATTACK;
            } else if ("Strength".equals(melee)) {
                style = CombatStyle.STRENGTH;
            } else if ("Defence".equals(melee)) {
                style = CombatStyle.DEFENCE;
            }
        } else if ("Range".equals(type)) {
            style = CombatStyle.RANGED_RAPID;
        } else if ("Magic".equals(type)) {
            style = CombatStyle.MAGIC;
        }

        setCombatStyle(style);
    }

    // Helper to close level-up / dialogue "continue" prompts
    private boolean handleClickToContinue() {
        if (Dialogues.canContinue()) {
            if (Dialogues.continueDialogue()) {
                Sleep.sleep(300, 600); // small human-like delay
                return true;
            }
        }
        return false;
    }

    private void drinkPotions(Skill currentSkill){
        //if(gui.isPotionsEnabled()){
            if(gui.getSelectedCombatType().equals("Melee")) {
                drinkSuperPotions();
            }
            else if (gui.getSelectedCombatType().equals("Range")) {
                drinkRangingPotions(currentSkill);
            }
            else if (gui.getSelectedCombatType().equals("Magic")) {
                drinkMagicPotions(currentSkill);
            }
        //}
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

    // (5) GUI bootstrap — original logic on EDT
    private void createGUI() {
        SwingUtilities.invokeLater(() -> {
            gui = new GUI();

            gui.getStartButton().addActionListener(e -> {
                if (scriptStarted) return; // guard against duplicate starts
                Logger.log("Script set to running!");

                // cache selections before disposing the GUI
                selectedCombatType = gui.getSelectedCombatType();
                selectedCombatStyle = gui.getSelectedCombatStyle();

                scriptStarted = true;

                boolean timerEnabled = gui.isScriptTimerEnabled();
                scriptDuration = timerEnabled ? gui.getEndScriptSlider() : 9_999_999;
                scriptStartAt = System.currentTimeMillis();

                gui.dispose();
            });

            Canvas canvas = Client.getInstance().getCanvas();
            if (canvas != null) {
                gui.setLocationRelativeTo(canvas);
            } else {
                gui.setLocationRelativeTo(null);
            }
            gui.setVisible(true);
        });
    }
}