// java
import org.dreambot.api.Client;
import org.dreambot.api.data.consumables.Food;
import org.dreambot.api.input.mouse.algorithm.MouseProfile;
import org.dreambot.api.methods.combat.Combat;
import org.dreambot.api.methods.container.impl.Inventory;
import org.dreambot.api.methods.item.GroundItems;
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
import org.dreambot.api.wrappers.items.GroundItem;
import org.dreambot.api.wrappers.interactive.Character;
import org.dreambot.api.wrappers.interactive.NPC;
import org.dreambot.api.input.Mouse;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

import static org.dreambot.api.methods.combat.Combat.getHealthPercent;
import static org.dreambot.api.methods.combat.Combat.setCombatStyle;
import static org.dreambot.api.methods.combat.CombatStyle.ATTACK;
import static org.dreambot.api.methods.combat.CombatStyle.DEFENCE;
import static org.dreambot.api.methods.combat.CombatStyle.RANGED_RAPID;
import static org.dreambot.api.methods.combat.CombatStyle.STRENGTH;
import static org.dreambot.api.methods.interactive.Players.getLocal;
import static org.dreambot.api.methods.magic.Normal.FIRE_BOLT;

@ScriptManifest(
        version = 0.31,
        author = "netcore",
        category = Category.COMBAT,
        name = "Kill and Loot!",
        description = "Helps you start out!"
)
public class Main extends AbstractScript {

    // (0) Debug toggle and helper
    private static final boolean DEBUG = false;
    private void dbg(String msg) { if (DEBUG) Logger.log("[DBG] " + msg); }
    private long lastHeartbeatAt = 0L;

    // (1) Fields and constants
    private GUI gui;
    private final Random random = new Random();

    private volatile boolean scriptStarted = false;
    private long scriptStartTime = 0L;
    private int scriptDuration = 9_999_999;
    private boolean hasExpBeenRead = false;
    private int startingExp = 0;
    private int mouseSpeed = getRandomInt(10, 20);
    private static final long EXP_LOG_INTERVAL_MS = 180_000L; // 3 min
    private long lastExpLogAt = 0L;

    // Combat tracking
    private boolean wasInCombat = false;
    private NPC currentTarget = null;
    private Tile lastKnownTargetTile = null;
    private final WeakHashMap<NPC, Integer> targetAttempts = new WeakHashMap<>();
    private final int maxAttemptsPerTarget = 2;

    // Attribution of manual attack
    private boolean initiatedCombat = false;
    private long initiatedUntil = 0L;

    // Aggressor debounce
    private long targetedUntil = 0L;

    // Combat stale watchdog
    private static final long COMBAT_STALE_MS = 2500L;
    private long lastCombatEvidenceAt = 0L;

    // Strong/confirmed combat evidence
    private static final long COMBAT_ENTER_CONFIRM_MS = 700L;
    private long combatEvidenceSince = 0L;
    private int lastHpPercent = -1;
    private long lastHpChangeAt = 0L;

    // Watchdog throttle and suppress retargeting after it fires
    private static final long WATCHDOG_COOLDOWN_MS = 12_000L;
    private long lastWatchdogAt = 0L;
    private long ignoreTargetingUntil = 0L;

    // Kill tracking and looting
    // (1.1) Timing knobs
    private static final long ENGAGE_VALID_MS = 8000;
    private static final long LOOT_SPAWN_WAIT_MS = 900;     // time for loot to appear
    private static final long LOOT_GIVE_UP_MS = 2000;       // consistent 5s give‑up

    // (1.2) Progress and idle-recovery
    private long lastProgressAt = 0L;
    private static final long IDLE_FAILSAFE_MS = 10_000;
    private long lastAttemptsClearAt = 0L;

    private final WeakHashMap<NPC, Engaged> engaged = new WeakHashMap<>();
    private final ArrayDeque<PendingLoot> lootQueue = new ArrayDeque<>();

    // (2) onStart
    @Override
    public void onStart() {
        scriptStartTime = System.currentTimeMillis();
        lastProgressAt = scriptStartTime;
        lastCombatEvidenceAt = scriptStartTime;
        lastExpLogAt = scriptStartTime; // init XP log timer
        lastHpPercent = getHealthPercent();
        Logger.log("Starting Kill and Loot! now!");
        SwingUtilities.invokeLater(this::createGUI);
    }

    // (3) onLoop
    @Override
    public int onLoop() {
        if (!scriptStarted) return 400;

        // (3.1) Stop by timer
        if ((System.currentTimeMillis() - scriptStartTime) > scriptDuration * 60L * 60L * 1000L) {
            Logger.log("Script duration reached. Stopping script.");
            stop();
            return -1;
        }

        // (3.2) One-time exp baseline
        Skill currentSkill = getCurrentSkill();
        if (!hasExpBeenRead) {
            startingExp = Skills.getExperience(currentSkill);
            hasExpBeenRead = true;
        }

        // (3.3) HUD/stat updates and combat style
        getStats(currentSkill, startingExp);
        setSpeedAndCombat();

        long now = System.currentTimeMillis();

        // (3.x) Periodic XP log (every EXP_LOG_INTERVAL_MS)
        if (hasExpBeenRead && (now - lastExpLogAt) >= EXP_LOG_INTERVAL_MS) {
            int currentExp = Skills.getExperience(currentSkill);
            double xpPerHour = getExpPerHour(currentExp, startingExp);
            int expTillLevel = Skills.getExperienceToLevel(currentSkill);

            String ttl = "N/A";
            if (xpPerHour > 0) {
                double hoursToLevel = expTillLevel / xpPerHour;
                int hours = (int) hoursToLevel;
                int minutes = (int) Math.round((hoursToLevel - hours) * 60);
                ttl = (hours > 0) ? (hours + ":" + String.format("%02d", minutes) + " hr")
                        : (minutes + " min");
            }

            Logger.log(String.format("[XP] %s: %.0f xp/h, TTL %s",
                    currentSkill.name(), xpPerHour, ttl));
            lastExpLogAt = now;
        }

        // Track HP changes (damage = strong combat evidence)
        int hp = getHealthPercent();
        if (lastHpPercent == -1) lastHpPercent = hp;
        if (hp < lastHpPercent) lastHpChangeAt = now;
        lastHpPercent = hp;

        // (3.4) Resolve aggressor and interacting character
        NPC aggressor = findAggressor();
        if (aggressor != null) targetedUntil = now + 350;
        boolean recentlyTargeted = (now < targetedUntil) && (now >= ignoreTargetingUntil);

        Character ic = getLocal().getInteractingCharacter();
        NPC icNpc = (ic instanceof NPC) ? (NPC) ic : null;

        boolean playerInCombat = getLocal().isInCombat();
        boolean oppValid = icNpc != null
                && icNpc.exists()
                && icNpc.isInCombat()
                && getLocal().equals(icNpc.getInteractingCharacter());
        boolean tookRecentDamage = (now - lastHpChangeAt) <= 2000;

        // (3.5) Strong + debounced combat evidence (avoid false positives)
        boolean strongEvidence = playerInCombat || oppValid || tookRecentDamage;
        boolean rawEvidence = strongEvidence; // exclude soft signals like \`recentlyTargeted\` or idle animation

        if (rawEvidence) {
            if (combatEvidenceSince == 0L) combatEvidenceSince = now;
            lastCombatEvidenceAt = now;
        } else {
            combatEvidenceSince = 0L;
        }

        boolean inCombatNow =
                strongEvidence
                        || (combatEvidenceSince != 0L && (now - combatEvidenceSince) >= COMBAT_ENTER_CONFIRM_MS)
                        || ((now - lastCombatEvidenceAt) <= COMBAT_STALE_MS && playerInCombat);

        // (3.5b) Heartbeat every 5s
        if (DEBUG && now - lastHeartbeatAt > 5000) {
            Tile me = getLocal().getTile();
            dbg(String.format("HB inCombat=%s playerInCombat=%s oppValid=%s dmgRecent=%s targeted=%s lootQ=%d engaged=%d attempts=%d sinceProgress=%dms pos=%s plane=%d",
                    inCombatNow, playerInCombat, oppValid, tookRecentDamage, recentlyTargeted,
                    lootQueue.size(), engaged.size(), targetAttempts.size(), (now - lastProgressAt),
                    me != null ? (me.getX() + "," + me.getY()) : "null", me != null ? me.getZ() : -1));
            lastHeartbeatAt = now;
        }

        if(Inventory.isFull()) {
            while(Inventory.contains("Big bones")){
                Inventory.interact("Big bones");
                Logger.log("Burried bones!");
                Sleep.sleep(250, 750);
            }
        }

        // (3.6) ENTER combat (log once)
        if (inCombatNow && !wasInCombat) {
            lastProgressAt = now;
            boolean iInitiated = initiatedCombat && now < initiatedUntil;

            // Only log if evidence is strong; suppress misleading start logs
            if (strongEvidence) {
                Character opp = getLocal().getInteractingCharacter();
                if (opp instanceof NPC) {
                    NPC oppNpc = (NPC) opp;
                    Logger.log(iInitiated
                            ? "[Combat] Started: initiated by " + oppNpc.getName()
                            : "[Combat] Started: auto-aggro by " + oppNpc.getName());
                    currentTarget = oppNpc;
                    lastKnownTargetTile = oppNpc.getTile();
                    markEngaged(oppNpc, now);
                } else {
                    Logger.log(iInitiated ? "[Combat] Started: initiated" : "[Combat] Started: auto-aggro");
                }
            } else {
                dbg("Suppressed false combat start (weak evidence).");
            }
            int afkChance = getRandomInt(1, 60);
            int afkRoll = getRandomInt(1, 100);
            if(afkChance > afkRoll )
            {
                Mouse.moveOutsideScreen();
                Logger.log("AFK MODE");
            }
        }

        // (3.7) Maintain opponent context and engagement set
        if (inCombatNow) {
            Character opp = resolveOpponent();
            if (opp instanceof NPC) {
                NPC on = (NPC) opp;
                currentTarget = on;
                lastKnownTargetTile = on.getTile();
                markEngaged(on, now);
            } else if (currentTarget != null && currentTarget.exists()) {
                markEngaged(currentTarget, now);
            }
            if (aggressor != null) {
                markEngaged(aggressor, now);
            }
            // Treat real attack animation as progress
            if (getLocal().isAnimating()) {
                lastProgressAt = now;
            }
        }

        // (3.8) Harvest kills -> enqueue loot tiles
        reapKilledNPCs(now);

        // (3.9) EXIT combat (log once)
        if (!inCombatNow && wasInCombat) {
            Logger.log("[Combat] Ended");
            currentTarget = null;
            initiatedCombat = false;
            initiatedUntil = 0L;
            targetedUntil = 0L;
        }
        wasInCombat = inCombatNow;

        // Global combat-stuck watchdog
        if ((now - lastProgressAt) > IDLE_FAILSAFE_MS
                && lootQueue.isEmpty()
                && inCombatNow
                && (now - lastWatchdogAt) > WATCHDOG_COOLDOWN_MS) {

            Logger.log("Combat-stuck watchdog: clearing stale combat state. sinceProgress=" + (now - lastProgressAt) + "ms");
            lastWatchdogAt = now;

            // Suppress targeting bounce-back for a short window
            ignoreTargetingUntil = now + 1500;

            // Clear combat state
            lastCombatEvidenceAt = 0L; // forces \`inCombatNow=false\` next iteration
            targetedUntil = 0L;
            initiatedCombat = false;
            initiatedUntil = 0L;
            currentTarget = null;
            wasInCombat = false;

            // Try to move (toward opponent if reachable, else small nudge)
            boolean moved = false;
            Character opp = resolveOpponent();
            if (opp instanceof NPC) {
                NPC on = (NPC) opp;
                Tile t = on.getServerTile();
                if (t != null && on.canReach() && getLocal().distance(on) > 4.0) {
                    moved = Walking.walk(t);
                }
            }
            if (!moved) {
                Tile me = getLocal().getTile();
                if (me != null) {
                    Tile step = randomNearby(me, 2);
                    if (step != null) moved = Walking.walk(step);
                }
            }
            if (moved) {
                lastProgressAt = System.currentTimeMillis();
                Sleep.sleep(getRandomInt(250, 400));
            } else {
                Sleep.sleep(getRandomInt(150, 300));
            }
        }

        // (3.10) Looting
        if (!lootQueue.isEmpty()) {
            PendingLoot pl = lootQueue.peek();
            final PendingLoot plRef = pl;
            final Tile lootTile = plRef.tile;

            long sinceKill = now - plRef.killedAt;

            // (3.10.a) Wait for loot to appear
            if (sinceKill < LOOT_SPAWN_WAIT_MS) {
                if (!inCombatNow) Sleep.sleep(getRandomInt(120, 220));
                return getRandomInt(150, 250);
            }

            // (3.10.b) Try to find desired item(s) at the loot tile in priority order
            List<String> wantItems = (gui != null) ? gui.getItemNames() : Collections.emptyList();
            //Logger.log("Loot priority list: " + wantItems);
            GroundItem loot = null;
            for (String name : wantItems) {
                final String nameRef = name;
                GroundItem gi = GroundItems.closest(g ->
                        g != null
                                && g.exists()
                                && g.getName() != null
                                && g.getTile() != null
                                && g.getName().equalsIgnoreCase(nameRef)
                                && g.getTile().equals(lootTile));
                if (gi != null) {
                    loot = gi;
                    break;
                }
            }

            Logger.log("Ground Items " + loot);

            // If none of the desired items found on that tile, re-check a few times before giving up
            if (loot == null) {
                long elapsed = now - plRef.killedAt;
                if (elapsed >= LOOT_GIVE_UP_MS) {
                    Logger.log("Giving up on loot tile after " + elapsed + "ms");
                    lootQueue.poll(); // drop it
                } else {
                    // brief delay and recheck
                    Sleep.sleep(getRandomInt(150, 250));
                }
                return getRandomInt(200, 350);
            }

            // (3.10.c) Approach and take loot
            final GroundItem lootRef = loot;
            double dist = getLocal().getTile().distance(lootRef.getTile());
            boolean safeToApproach = !inCombatNow || dist <= 2.0;

            if (!lootRef.isOnScreen() || dist > 3.0) {
                if (safeToApproach) {
                    if (Walking.walk(lootRef)) {
                        lastProgressAt = System.currentTimeMillis();
                        final GroundItem waitRef = lootRef;
                        Sleep.sleepUntil(() ->
                                        !waitRef.exists()
                                                || waitRef.isOnScreen()
                                                || getLocal().getTile().distance(waitRef.getTile()) <= 3.0,
                                getRandomInt(450, 800));
                    }
                } else {
                    // Not safe to approach yet; retry soon
                    return getRandomInt(200, 350);
                }
            }

            if (lootRef.exists() && lootRef.isOnScreen() && lootRef.interact("Take")) {
                Logger.log("Looting: " + lootRef.getName());
                lastProgressAt = System.currentTimeMillis();
                final GroundItem takenRef = lootRef;
                boolean taken = Sleep.sleepUntil(() -> !takenRef.exists(), getRandomInt(900, 1400));
                if (!taken) {
                    Sleep.sleep(getRandomInt(200, 300));
                } else {
                    // Check if any more desired items remain on this tile
                    boolean moreLoot = false;
                    for (String name : wantItems) {
                        GroundItem gi = GroundItems.closest(g ->
                                g != null
                                        && g.exists()
                                        && g.getName() != null
                                        && g.getTile() != null
                                        && g.getName().equalsIgnoreCase(name)
                                        && g.getTile().equals(lootTile));
                        if (gi != null) {
                            moreLoot = true;
                            break;
                        }
                    }
                    if (!moreLoot) {
                        lootQueue.poll(); // only remove when all desired items are gone
                    }
                }
                return getRandomInt(200, 350);
            } else {
                // Retry shortly if click failed
                Sleep.sleep(getRandomInt(150, 250));
                return getRandomInt(200, 300);
            }
        }

        // (3.11) Attack logic with iterative candidate search and idle failsafe
        if (!inCombatNow && lootQueue.isEmpty()) {
            // (3.11.a) Periodically clear stale attempt caps
            if (now - lastAttemptsClearAt > 60_000) {
                dbg("Clearing attempt caps (periodic).");
                targetAttempts.clear();
                lastAttemptsClearAt = now;
            }

            List<String> enemyNames = (gui != null) ? gui.getEnemyNames() : Collections.emptyList();

            // For insight
            List<NPC> byName = NPCs.all(n ->
                    n != null && n.exists() && n.getName() != null && enemyNames.contains(n.getName()));
            int totalByName = byName.size();
            int reachableCnt = (int) byName.stream().filter(NPC::canReach).count();
            int freeCnt = (int) byName.stream().filter(n -> !n.isInCombat()).count();
            int underCapCnt = (int) byName.stream().filter(n -> targetAttempts.getOrDefault(n, 0) < maxAttemptsPerTarget).count();

            // (3.11.b) Gather all viable NPCs and sort by proximity
            Tile meTile = getLocal().getServerTile();
            if (meTile == null) return getRandomInt(250, 450);
            int myPlane = meTile.getZ();

            List<NPC> candidates = NPCs.all(n ->
                    n != null
                            && n.exists()
                            && n.getName() != null
                            && enemyNames.contains(n.getName())
                            && n.getTile() != null
                            && n.getTile().getZ() == myPlane
                            && n.canReach()
                            && !n.isInCombat()
                            && getLocal().distance(n) <= 15.0
                            && targetAttempts.getOrDefault(n, 0) < maxAttemptsPerTarget
            );
            candidates.sort(Comparator.comparingDouble(n -> getLocal().distance(n)));

            dbg(String.format("Select targets: byName=%d reachable=%d free=%d underCap=%d candidates=%d",
                    totalByName, reachableCnt, freeCnt, underCapCnt, candidates.size()));

            boolean attacked = false;
            for (NPC npc : candidates) {
                if (npc == null || !npc.exists()) continue;
                final NPC npcRef = npc;

                double d = getLocal().distance(npcRef);
                int curAttempts = targetAttempts.getOrDefault(npcRef, 0);
                dbg(String.format("Try NPC: %s d=%.2f onScreen=%s attempts=%d",
                        npcRef.getName(), d, npcRef.isOnScreen(), curAttempts));

                // Step closer if not visible
                if (!npcRef.isOnScreen() || d > 8.0) {
                    if (Walking.walk(npcRef)) {
                        lastProgressAt = System.currentTimeMillis();
                        Sleep.sleepUntil(() ->
                                        npcRef.isOnScreen()
                                                || getLocal().distance(npcRef) <= 6.0,
                                getRandomInt(450, 800));
                    }
                }

                if (npcRef.isOnScreen() && npcRef.interact("Attack")) {
                    Logger.log("[Combat] Initiating attack on: " + npcRef.getName());
                    initiatedCombat = true;
                    initiatedUntil = System.currentTimeMillis() + 4500;
                    lastProgressAt = System.currentTimeMillis();
                    currentTarget = npcRef;
                    lastKnownTargetTile = npcRef.getServerTile();
                    targetAttempts.put(npcRef, targetAttempts.getOrDefault(npcRef, 0) + 1);

                    Sleep.sleepUntil(() ->
                                    getLocal().isInCombat()
                                            || (resolveOpponent() == npcRef)
                                            || getLocal().isAnimating(),
                            getRandomInt(450, 850));
                    attacked = true;
                    break;
                } else {
                    targetAttempts.put(npcRef, targetAttempts.getOrDefault(npcRef, 0) + 1);
                    Sleep.sleep(getRandomInt(120, 200));
                }
            }

            // (3.11.c) Idle failsafe: if no progress, reset caps and force-try closest
            if (!attacked && (now - lastProgressAt) > IDLE_FAILSAFE_MS) {
                Logger.log("Idle failsafe triggered. sinceProgress=" + (now - lastProgressAt) + "ms");
                targetAttempts.clear();

                NPC fallback = NPCs.closest(n ->
                        n != null
                                && n.exists()
                                && n.getName() != null
                                && enemyNames.contains(n.getName())
                                && n.getTile() != null
                                && n.canReach()
                                && getLocal().distance(n) <= 15.0);

                if (fallback != null) {
                    final NPC npcRef = fallback;
                    if (!npcRef.isOnScreen()) {
                        if (Walking.walk(npcRef)) {
                            lastProgressAt = System.currentTimeMillis();
                            Sleep.sleepUntil(() ->
                                            npcRef.isOnScreen()
                                                    || getLocal().distance(npcRef) <= 6.0,
                                    getRandomInt(450, 800));
                        }
                    }
                    if (npcRef.isOnScreen() && npcRef.interact("Attack")) {
                        Logger.log("[Combat] Initiating attack on: " + npcRef.getName());
                        initiatedCombat = true;
                        initiatedUntil = System.currentTimeMillis() + 4500;
                        lastProgressAt = System.currentTimeMillis();
                        currentTarget = npcRef;
                        lastKnownTargetTile = npcRef.getTile();
                        Sleep.sleep(getRandomInt(300, 500));
                    } else {
                        Sleep.sleep(getRandomInt(200, 350));
                    }
                } else {
                    Sleep.sleep(getRandomInt(250, 400));
                }
            }
        }

        // (3.12) Simple eating
        if (getHealthPercent() < 70) {
            Food.eat(100, true);
            Sleep.sleep(getRandomInt(400, 700));
        }

        // (3.13) Default loop delay
        return getRandomInt(350, 650);
    }

    // (4) Helpers

    // (4.1) Aggressor = NPC currently targeting us, reachable, close enough and on same plane
    private NPC findAggressor() {
        Tile me = getLocal().getTile();
        if (me == null) return null;
        int myPlane = me.getZ();
        final Tile meRef = me;
        final int planeRef = myPlane;
        return NPCs.closest(n ->
                n != null
                        && n.exists()
                        && n.getInteractingCharacter() != null
                        && getLocal().equals(n.getInteractingCharacter())
                        && n.getTile() != null
                        && n.getTile().getZ() == planeRef
                        && n.canReach()
                        && n.getTile().distance(meRef) <= 8.0
        );
    }

    // (4.2) Prefer our interacting character; otherwise the aggressor targeting us
    private Character resolveOpponent() {
        Character opp = getLocal().getInteractingCharacter();
        if (opp instanceof NPC) {
            NPC npc = (NPC) opp;
            if (npc.exists()
                    && npc.getTile() != null
                    && getLocal().getTile() != null
                    && npc.getTile().getZ() == getLocal().getTile().getZ()
                    && getLocal().distance(npc) <= 8.0) {
                return npc;
            }
        }
        NPC aggro = findAggressor();
        return aggro != null ? aggro : null;
    }

    // (4.3) Track engagements for loot attribution
    private void markEngaged(NPC npc, long now) {
        if (npc == null || !npc.exists()) return;
        Engaged e = engaged.get(npc);
        if (e == null) {
            e = new Engaged();
            engaged.put(npc, e);
        }
        e.lastTile = npc.getServerTile();
        e.lastEngagedAt = now;
    }

    // (4.4) Enqueue loot tiles for recently despawned engaged NPCs
    private void reapKilledNPCs(long now) {
        List<NPC> toRemove = new ArrayList<>();
        for (Map.Entry<NPC, Engaged> kv : engaged.entrySet()) {
            NPC npc = kv.getKey();
            Engaged e = kv.getValue();
            if (npc == null || e == null) continue;

            boolean gone = !npc.exists();
            boolean recent = (now - e.lastEngagedAt) <= ENGAGE_VALID_MS;

            if (gone && recent && e.lastTile != null) {
                lootQueue.add(new PendingLoot(e.lastTile, now));
                dbg("Enqueued loot tile: " + e.lastTile.getX() + "," + e.lastTile.getY() + " z=" + e.lastTile.getZ());
                toRemove.add(npc);
            } else if (!recent) {
                toRemove.add(npc);
            }
        }
        for (NPC n : toRemove) engaged.remove(n);
    }

    // (4.5) Random int helper
    private int getRandomInt(int min, int max) {
        return random.nextInt((max - min) + 1) + min;
    }

    // (4.6) Stats and overlays (logic only; drawing omitted)
    private void getStats(Skill currentSkill, int startingExp) {
        int currentExp = Skills.getExperience(currentSkill);
        int expTillLevel = Skills.getExperienceToLevel(currentSkill);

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
            timeToLevelString = (hours > 0) ? (hours + ":" + String.format("%02d", minutes) + " hr")
                    : (minutes + " min");
        }
        // Optional: hook up to a paint if desired.
    }

    // (4.7) Determine training skill based on GUI selections
    private Skill getCurrentSkill() {
        String combatSkillType = (gui != null) ? gui.getSelectedCombatType() : null;
        if (combatSkillType == null) return Skill.STRENGTH;

        switch (combatSkillType) {
            case "Melee": {
                String combatStyle = (gui != null) ? gui.getSelectedCombatStyle() : null;
                if (combatStyle == null) return Skill.STRENGTH;
                switch (combatStyle) {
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

    // (4.8) Apply mouse speed and combat style/autocast
    private void setSpeedAndCombat() {
        MouseProfile.setSpeed(mouseSpeed);
        Combat.toggleAutoRetaliate(true);

        String combatType = (gui != null) ? gui.getSelectedCombatType() : null;
        if (combatType == null) return;

        switch (combatType) {
            case "Melee": {
                String combatStyle = (gui != null) ? gui.getSelectedCombatStyle() : null;
                if (combatStyle == null) {
                    setCombatStyle(STRENGTH);
                    break;
                }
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
            }
            case "Range":
                setCombatStyle(RANGED_RAPID);
                break;
            case "Magic":
                Magic.setAutocastSpell(FIRE_BOLT);
                break;
            default:
                break;
        }
    }

    // (4.9) Exp/hour helper
    private double getExpPerHour(int currentExp, int startingExp) {
        long elapsedMillis = System.currentTimeMillis() - scriptStartTime;
        double elapsedHours = elapsedMillis / 3_600_000.0;
        if (elapsedHours <= 0) return 0;
        int expGained = currentExp - startingExp;
        return expGained / elapsedHours;
    }

    // (4.10) Random nearby tile helper (used by watchdog)
    private Tile randomNearby(Tile base, int radius) {
        if (base == null || radius <= 0) return base;
        int dx = random.nextInt(radius * 2 + 1) - radius;
        int dy = random.nextInt(radius * 2 + 1) - radius;
        return new Tile(base.getX() + dx, base.getY() + dy, base.getZ());
    }

    // (5) GUI bootstrap
    private void createGUI() {
        gui = new GUI();
        gui.getStartButton().addActionListener(e -> {
            Logger.log("Script set to running!");
            scriptStarted = true;
            boolean timerEnabled = gui.isScriptTimerEnabled();
            if (timerEnabled) {
                scriptDuration = gui.getEndScriptSlider(); // hours
            } else {
                scriptDuration = 9_999_999;
            }
            gui.dispose();
        });

        Canvas canvas = Client.getInstance().getCanvas();
        if (canvas != null) {
            gui.setLocationRelativeTo(canvas);
        } else {
            gui.setLocationRelativeTo(null);
        }
    }

    // (6) Holder types
    private static class Engaged {
        Tile lastTile;
        long lastEngagedAt;
    }

    private static class PendingLoot {
        final Tile tile;
        final long killedAt;

        PendingLoot(Tile tile, long killedAt) {
            this.tile = tile;
            this.killedAt = killedAt;
        }
    }
}