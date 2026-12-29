package net.bonushc.tplusplus.botspawning;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.PriorityQueue;
import java.util.logging.Level;

import static java.util.Map.entry;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Skull;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Rotatable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.util.Vector;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;

import net.bonushc.tplusplus.TerminatorPlusPlus;
import net.bonushc.tplusplus.api.BotManager;
import net.bonushc.tplusplus.api.NaturalSpawner;
import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.Terminator.DespawnCause;
import net.bonushc.tplusplus.api.Terminator.Panache;
import net.bonushc.tplusplus.api.Terminator.PanacheComparator;
import net.bonushc.tplusplus.api.Terminator.Temperment;
import net.bonushc.tplusplus.api.extras.NamingHelper;
import net.bonushc.tplusplus.api.extras.NamingHelper.NamePair;
import net.bonushc.tplusplus.api.utils.ColorUtils;
import net.bonushc.tplusplus.api.utils.MathUtils;
import net.bonushc.tplusplus.api.utils.PlayerUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils.SearchBlockMode;
import net.bonushc.tplusplus.bot.Bot;
import net.bonushc.tplusplus.botspawning.Progression.Milestone;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

public class NaturalBotSpawner implements NaturalSpawner, Listener {
    private static final int UPDATE_PERIOD = 20 /* ticks */ * 15 /* seconds */;
    private static final int NON_EVENT_MILESTONE_CHECK_PERIOD = 20 /* ticks */ * 5 /* seconds */;

    private static final double NAT_SPAWN_RADIUS_MIN = 80.0;
    private static final double NAT_SPAWN_RADIUS_MAX = 115.0;
    private static final double TROUPE_INTERNAL_RADIUS = 11.0;

    private static final int TROUPE_TIME_INITIAL = 20 /* ticks */ * 60 /* seconds */ * 12 /* minutes */;
    private static final int TROUPE_TIME_MIN = 20 /* ticks */ * 60 /* seconds */ * 26 /* minutes */;
    private static final int TROUPE_TIME_MAX = 20 /* ticks */ * 60 /* seconds */ * 32 /* minutes */;

    /** how many spwn on first nether entrance to just populate it */
    private static final int ENTERING_NETHER_BOTS_SPAWNED_COUNT = 3;
    private static final double ENTERING_NETHER_BOTS_RADIUS_MIN = 50.0;
    private static final double ENTERING_NETHER_BOTS_RADIUS_MAX = 80.0;

    private static final double INITIAL_POOLED_LEVELS_FAC_MIN = 0.20;
    private static final double INITIAL_POOLED_LEVELS_FAC_MAX = 0.70;
    
    private static final double HEAD_GRACE_PERIOD_RADIUS = 100.0;
    private static final int HEAD_GRACE_PERIOD_MIN_TROUPE_TIME = 20 /* ticks */ * 60 /* seconds */ * 5 /* minutes */;

    // you get ~1 medium leveled one per 6 minutes
    public static final double NATURAL_BOT_AVE_PER_PLAYER_PER_MIN = 1.0 / 6.0;
    public static final double NATURAL_BOT_AVE_PER_PLAYER_PER_SEC = NATURAL_BOT_AVE_PER_PLAYER_PER_MIN / 60.0;
    public static final double NATURAL_BOT_NETHER_MULTIPLIER = 0.75;
    public static final double NATURAL_BOT_MIN_LEVEL_MAX = 26.0; // min level at max difficulty
    public static final double NATURAL_BOT_MAX_LEVEL_MAX = 37.0; // max level at max difficulty
    public static final double NATURAL_BOT_MED_LEVEL_MAX = (NATURAL_BOT_MIN_LEVEL_MAX + NATURAL_BOT_MAX_LEVEL_MAX) * 0.5;

    public static final double SPAWNING_MULTIPLIER_MAX = 10.0;

    public static final int PLAYER_CAP_FOR_DIFFICULTY = 4;

    protected final Plugin plugin;
    protected final BotManager botManager;
    protected final BukkitScheduler scheduler;
    protected final Random random;

    private boolean enabled;
    private boolean paused;
    protected int taskIDSpawning;
    protected int taskIDProgressionCheck;
    protected class DangerData {
        private double storedLevels;
        private double rand;
        public DangerData() {
            this.storedLevels = 0.0;
            this.rand = random.nextDouble();
        }
        public boolean canSpawn(int botLevel) {
            return botLevel <= (int)storedLevels;
        }
        public void setStoredLevels(double amount) {
            this.storedLevels = Math.max(0.0, amount);
        }
        public void increaseStoredLevel(double amount) {
            this.storedLevels = Math.max(0.0, this.storedLevels + amount);
        }
        public void decreaseLevels(int botLevel) {
            this.storedLevels = Math.max(0.0, this.storedLevels - (double)botLevel);
            this.rand = random.nextDouble();
        }
        public int getDesiredBotLevel(int min, int max) {
            return min + (int)Math.round((max - min) * this.rand);
        }
    }
    protected Map<UUID, DangerData> accumulatedDanger;
    protected double spawningMultiplier;
    protected Progression progression;
    protected int troupeTimer;
    protected int progTimer;
    protected List<PlayerRaid> currentRaids;

    public NaturalBotSpawner(BotManager botManager, Plugin plugin) {
        this.plugin = plugin;
        this.botManager = botManager;
        this.scheduler = Bukkit.getScheduler();
        this.random = new Random();
        this.progression = new Progression(specialHeadData.size());
        resetTicksTilNextTroupe();
        this.currentRaids = new ArrayList<PlayerRaid>();

        this.paused = false;
        this.taskIDSpawning = -1;
        this.taskIDProgressionCheck = -1;
        this.accumulatedDanger = new HashMap<UUID, DangerData>();
        this.spawningMultiplier = 1.0;

        setNatSpawningEnabled(false); // start with it turned off...
    }

    @Override
    public boolean isNatSpawningEnabledAndUnpaused() { return enabled && !paused; }
    @Override
    public boolean isNatSpawningDisabledOrPaused() { return !enabled || paused; }

    @Override
    public boolean isNatSpawningEnabled() {
        return enabled;
    }

    @Override
    public void setNatSpawningEnabled(boolean b) {
        enabled = b;

        if (b) {
            taskIDSpawning = scheduler.scheduleSyncRepeatingTask(plugin, this::natSpawningUpdate, 0, UPDATE_PERIOD);
            taskIDProgressionCheck = scheduler.scheduleSyncRepeatingTask(plugin, this::pollForNonEventMilestones, 0, NON_EVENT_MILESTONE_CHECK_PERIOD);
            // (don't reset milestones in case someone was doing some stuff with commands)
            this.progression.passMilestone(Milestone.Begin);
            this.setNatSpawningPaused(false);
            this.progTimer = 0;
            this.troupeTimer = TROUPE_TIME_INITIAL;

            // Actually!!! don't reset the levels and just randomize them
            this.addAllOnlinePlayersToLevelPool();
            double aveLevel = this.calcMaxBotLevel() + this.calcMinBotLevel();
            aveLevel *= 0.5;
            this.changePooledLevelsToExistingPlayers(
                aveLevel * INITIAL_POOLED_LEVELS_FAC_MIN,
                aveLevel * INITIAL_POOLED_LEVELS_FAC_MAX,
                true);
            // ^ this doesn't account for progression checks that may happen in the next few ticks,
            //      but I guess that's not a huge deal
            this.spawningMultiplier = 1.0;
        }
        else {
            if (taskIDSpawning != -1)
                scheduler.cancelTask(taskIDSpawning);
            if (taskIDProgressionCheck != -1)
                scheduler.cancelTask(taskIDProgressionCheck);
            this.progression.resetAll();
            this.setNatSpawningPaused(false);
            this.progTimer = 0;
            this.troupeTimer = TROUPE_TIME_INITIAL;
            this.resetPooledLevelsOnAllPlayers();
            this.spawningMultiplier = 1.0;
        }
    }

    @Override
    public boolean isNatSpawningPaused() {
        return paused;
    }
    @Override
    public void setNatSpawningPaused(boolean val) {
        this.paused = val;
    }
    @Override
    public double getSpawningMultipler() {
        return this.spawningMultiplier;
    }
    @Override
    public void setSpawningMultipler(double val) {
        this.spawningMultiplier = MathUtils.clamp(val, 0.0, SPAWNING_MULTIPLIER_MAX);
    }

    public Progression getProgression() {
        return progression;
    }

    public void resetPooledLevelsOnAllPlayers() {
        this.accumulatedDanger.clear();
    }

    private void addAllOnlinePlayersToLevelPool() {
        for (var p : Bukkit.getOnlinePlayers()) {
            if (PlayerUtils.isBot(p))
                continue;
            UUID uuid = p.getUniqueId();
            if (this.accumulatedDanger.containsKey(uuid))
                continue;
            this.accumulatedDanger.put(uuid, new DangerData());
        }
    }

    public void changePooledLevelsToExistingPlayers(double amountMin, double amountMax, boolean reset) {
        for (var v : this.accumulatedDanger.values()) {
            double val = amountMin + random.nextDouble() * (amountMax - amountMin);
            if (reset)
                v.setStoredLevels(val);
            else
                v.increaseStoredLevel(val);
        }
    }
    public void changePooledLevelsToExistingPlayers(double amountMin, double amountMax) {
        changePooledLevelsToExistingPlayers(amountMin, amountMax, false);
    }
    public void changePooledLevelsToExistingPlayers(double amount) {
        changePooledLevelsToExistingPlayers(amount, amount);
    }

    public List<Entry<String, Entry<Double, Entry<Integer, Double>>>> generatePlayerNameDangerPairs() {
        var list = new ArrayList<Entry<String, Entry<Double, Entry<Integer, Double>>>>(this.accumulatedDanger.size());
        int minBotLevel = this.calcMinBotLevel(), maxBotLevel = this.calcMaxBotLevel();
        double levelSpeed = this.calcLevelsPerPlayerPerSec();
        for (var e : this.accumulatedDanger.entrySet()) {
            double storedLevels = e.getValue().storedLevels;
            int targetLevel = e.getValue().getDesiredBotLevel(minBotLevel, maxBotLevel);
            double mins = levelSpeed == 0.0 ? Double.NaN : Math.max(0.0, targetLevel - storedLevels) / levelSpeed / 60.0;
            var entity = Bukkit.getEntity(e.getKey());
            list.add(entry(
                entity == null ? "<offline player>" : entity.getName(),
                entry(
                    storedLevels,
                    entry(
                        targetLevel,
                        mins
                    )
                )));
        }
        return list;
    }

    @Override
    public int tickTilNextTroupe() { return this.troupeTimer; }
    @Override
    public void setTicksTilNextTroupe(int ticks) {
        this.troupeTimer = Math.max(0, ticks);
    }
    @Override
    public void resetTicksTilNextTroupe() {
        setTicksTilNextTroupe(random.nextInt(TROUPE_TIME_MIN, TROUPE_TIME_MAX));
    }

    @Override
    public void initiatePlayerRaid(Location center) {
        PlayerRaid raid = new PlayerRaid(center, this, this.botManager, this.plugin);
        this.currentRaids.add(raid);
    }

    public List<PlayerRaid> getOngoingRaids() {
        return this.currentRaids;
    }
    public boolean isBotOfAnyRaid(UUID uuid) {
        if (this.currentRaids == null)
            return false;
        for (var raid : this.currentRaids) {
            if (raid.isBotPartOfRaid(uuid))
                return true;
        }
        return false;
    }

    @Override
    public void resetPlayerRaids() {
        for (var raid : this.currentRaids)
            raid.clearAndFlush();
        this.currentRaids.clear();
    }

    @Override
    public void fastForwardPlayerRaids() {
        for (var raid : this.currentRaids)
            raid.fastForward();
    }

    public int getProgTimer() {
        return this.progTimer;
    }

    protected double calcLevelsPerPlayerPerSec() {
        return calcLevelsPerPlayerPerSec(this.calcVulnerablePlayers().size());
    }
    protected double calcLevelsPerPlayerPerSec(int vulnerablePlayerCount) {
        double difficulty = this.progression.getDifficultyFactor();
        if (difficulty < 0)
            return 0.0;
        // do some calculations here!
        double val = (difficulty * NATURAL_BOT_MED_LEVEL_MAX) * NATURAL_BOT_AVE_PER_PLAYER_PER_SEC * spawningMultiplier;
        
        // scale amount of increase by # of players if it's over the thing
        if (vulnerablePlayerCount > PLAYER_CAP_FOR_DIFFICULTY)
            val *= (double)PLAYER_CAP_FOR_DIFFICULTY / (double)vulnerablePlayerCount;
        return val;
    }
    protected int calcMinBotLevel() {
        double difficulty = this.progression.getDifficultyFactor();
        if (difficulty < 0)
            return -1;
        // do some calculations here!
        return (int)Math.round(difficulty * NATURAL_BOT_MIN_LEVEL_MAX) + 1;
    }
    protected int calcMaxBotLevel() {
        double difficulty = this.progression.getDifficultyFactor();
        if (difficulty < 0)
            return -1;
        // do some calculations here!
        return (int)Math.round(difficulty * NATURAL_BOT_MAX_LEVEL_MAX) + 1;
    }

    public List<Player> calcVulnerablePlayers() {
        List<Player> vulnerablePlayers = new ArrayList<Player>();
        for (var p : Bukkit.getOnlinePlayers()) {
            // Exclude creatives, spectators, and bots (if they're registered on the player list)
            if (!canPassMilestone(p))
                continue;

            vulnerablePlayers.add(p);
        }
        return vulnerablePlayers;
    }

    protected void natSpawningUpdate() {
        if (isNatSpawningDisabledOrPaused())
            return;

        // Calculate level increase
        var vulnerablePlayers = calcVulnerablePlayers();
        double levelIncreasePerPlayer = (calcLevelsPerPlayerPerSec(vulnerablePlayers.size()) / 20.0)
            * (double)UPDATE_PERIOD;
        if (levelIncreasePerPlayer < 0)
            return;

        // Calculate bounds for bot level
        int minLevel = calcMinBotLevel(), maxLevel = calcMaxBotLevel();
        if (minLevel < 0 || maxLevel < 0)
            return;

        // Get players that are able to be spawned on
        UUID uuid;
        DangerData dangerData;
        int botLevel;
        for (var vulnPlayer : vulnerablePlayers) {
            // Change danger increase based on environment
            double thisPlayerIncrease = levelIncreasePerPlayer;
            Location loc = vulnPlayer.getLocation();
            if (loc != null && loc.getWorld().getEnvironment().equals(Environment.NETHER))
                thisPlayerIncrease *= NATURAL_BOT_NETHER_MULTIPLIER;

            // Update danger value
            uuid = vulnPlayer.getUniqueId();
            dangerData = this.accumulatedDanger.get(uuid);
            if (dangerData == null) {
                dangerData = new DangerData();
                this.accumulatedDanger.put(uuid, dangerData);
            }
            dangerData.increaseStoredLevel(thisPlayerIncrease);

            // Potentially spawn bots if of high enough level
            botLevel = dangerData.getDesiredBotLevel(minLevel, maxLevel);
            if (!dangerData.canSpawn(botLevel))
                continue;
            
            spawnBotNaturallyOnPlayer(vulnPlayer, botLevel);
            dangerData.decreaseLevels(botLevel);
        }

        // Don't bother with any extra spawning if there's nobody playing anyway
        if (vulnerablePlayers.isEmpty())
            return;

        // Troupe spawning check
        this.troupeTimer = Math.max(0, this.troupeTimer - UPDATE_PERIOD);
        if (this.troupeTimer == 0)
            spawnTroupe(Math.max(1, Math.min(2, vulnerablePlayers.size() / 2 + 1)),
                vulnerablePlayers.get(random.nextInt(vulnerablePlayers.size())));

        // Timer increment & checks
        this.progTimer += UPDATE_PERIOD;
        if (this.progTimer > 20 * 60 * 10)
            this.progression.passMilestone(Milestone.Time10Mins);
        if (this.progTimer > 20 * 60 * 20)
            this.progression.passMilestone(Milestone.Time20Mins);
        if (this.progTimer > 20 * 60 * 30)
            this.progression.passMilestone(Milestone.Time30Mins);
        if (this.progTimer > 20 * 60 * 40)
            this.progression.passMilestone(Milestone.Time40Mins);
        if (this.progTimer > 20 * 60 * 50)
            this.progression.passMilestone(Milestone.Time50Mins);
    }

    public void spawnScriptedMellowBot(World w) {
        // Get suitable spawn location at spawn
        double spawnRadius = w.getGameRuleValue(GameRule.SPAWN_RADIUS);
        Location loc = w.getSpawnLocation();
        if (loc == null)
            return;
        loc = WorldUtils.getRandomBlockAboveGround(loc, 0.0, spawnRadius, SearchBlockMode.MoveMode());
        // JUST FUCKING SPAAAWN IT!!!!
        spawnBotAtLoc(loc, -1, null, Temperment.Mellow, Panache.Normal, true);
    }
    public void spawnBotNaturallyOnPlayer(Player p, int skillPoints) {
        spawnBotNaturallyOnLoc(p.getLocation(), skillPoints, p.getUniqueId(), null, null);
    }
    public void spawnBotNaturallyOnLoc(Location loc, int skillPoints) {
        spawnBotNaturallyOnLoc(loc, skillPoints, null, null, null);
    }
    public void spawnBotNaturallyOnLoc(Location baseLoc, int skillPoints, UUID spawnedOn) {
        spawnBotNaturallyOnLoc(baseLoc, skillPoints, spawnedOn, null, null);
    }
    public void spawnBotNaturallyOnLoc(Location baseLoc, int skillPoints, UUID spawnedOn, Temperment temperment, Panache panache) {
        final Location loc = WorldUtils.getRandomBlockAboveGround(baseLoc,
            NAT_SPAWN_RADIUS_MIN, NAT_SPAWN_RADIUS_MAX, SearchBlockMode.MoveMode());
        spawnBotAtLoc(loc, skillPoints, spawnedOn);
    }

    public void spawnTroupe(int troupeSize, LivingEntity tonightsBiggestLoser) {
        int minBotLevel = this.calcMinBotLevel();
        int maxBotLevel = this.calcMaxBotLevel();
        if (minBotLevel < 0 || maxBotLevel < 0)
            return;
        
        Location baseLoc = WorldUtils.getRandomBlockAboveGround(tonightsBiggestLoser.getLocation(),
            NAT_SPAWN_RADIUS_MIN, NAT_SPAWN_RADIUS_MAX, SearchBlockMode.MoveMode());
        Location loc;
        int skillPoints;
        if (TerminatorPlusPlus.isDebugVerbosity(1))
            Bukkit.broadcast(Component.text("Troupe spawning, centralized at ")
                .append(Component.text(
                    String.format("%.1f", baseLoc.getX()) + ", " +
                    String.format("%.1f", baseLoc.getY()) + ", " +
                    String.format("%.1f", baseLoc.getZ())).color(TextColor.color(.2f, 1.f, .2f)))
                .append(Component.text(", skill points: [" + minBotLevel + ", " + maxBotLevel + "]")));
        for (int i = 0; i < troupeSize; ++i) {
            loc = WorldUtils.getRandomBlockAboveGround(baseLoc,
                0.0, TROUPE_INTERNAL_RADIUS, SearchBlockMode.MoveMode());
            skillPoints = Math.round(minBotLevel + (troupeSize == 1 ? 0.5f : (float)i / (troupeSize - 1)) * (float)(maxBotLevel - minBotLevel));
            // troupe bots don't respawn if despawned. potentially dangerous if they spawn and immedietly unload? that's disabled though so whatever
            spawnBotAtLoc(loc, skillPoints, null, Temperment.Aggressive, null);
        }
        resetTicksTilNextTroupe();
    }
    protected static final double SURGE_TALKATIVENESS_FACTOR = 0.5;
    public void spawnSurge(final SpecialHeadData headData, final Location center) {
        // Aethetic stuff
        World w = center.getWorld();
        // (sound)
        w.playSound(center, Sound.ENTITY_WITHER_DEATH, 1.0f, 1.0f);
        // (particles)
        var dustOptions = new Particle.DustOptions(Color.fromRGB(headData.color.value()), 1.5f);
        w.spawnParticle(Particle.DUST, center, 40, 1.1, 1.1, 1.1, dustOptions);

        // Make a cute little data structure to make panache distribution about equal
        var panacheQueue = new PriorityQueue<Entry<Panache, Integer>>(Terminator.PANACHES.length, new PanacheComparator());
        List<Panache> randomized = new ArrayList<Panache>(Terminator.PANACHES.length);
        for (int i = 0; i < Terminator.PANACHES.length; ++i)
            if (!Terminator.PANACHES[i].equals(Panache.Normal))
                randomized.add(Terminator.PANACHES[i]);
        Collections.shuffle(randomized);
        for (int i = 0; i < randomized.size(); ++i)
            panacheQueue.add(entry(randomized.get(i), 0));

        // Spawn bots in a ~even 
        int playerCount = 0;
        for (var p : Bukkit.getOnlinePlayers())
            if (p != null && !PlayerUtils.isInvincible(p.getGameMode()) && !PlayerUtils.isBot(p))
                ++playerCount;
        // Just arbirarily cap it (don't want 100 bots if there's a huge event or something)
        //                              (or maybe I do want that?)
        playerCount = Math.min(playerCount, 20);
        int botCount = headData.surgeBotCountBase + headData.surgeBotCountPerPlayer * playerCount;
        double angle;
        final double angleDelta = Math.toRadians(5.0) + (2.0 * Math.PI) / botCount;
        final double angleOffset = random.nextDouble(0.0, 2.0 * Math.PI);
        for (int i = 0; i < botCount; ++i) {
            // Calculate bot data
            angle = angleOffset + (double)i / (double)botCount * 2.0 * Math.PI;
            Location baseLoc = WorldUtils.getRandomBlockAboveGround(center,
                headData.surgeBotSpawnRadiusMin, headData.surgeBotSpawnRadiusMax,
                SearchBlockMode.MoveMode(),
                angle - angleDelta, angle + angleDelta);
            if (headData.surgeSpawnOnSurface)
                baseLoc.setY(w.getHighestBlockYAt(baseLoc));
            final Location loc = baseLoc;
            final int skillPoints = (int)Math.ceil(
                (botCount == 1 ? 0.5 : (double)i / (double)(botCount - 1)) * (headData.botLevelMax - headData.botLevelMin))
                + headData.botLevelMin;
            var pEntry = panacheQueue.remove();
            panacheQueue.offer(entry(pEntry.getKey(), pEntry.getValue() + 1));
            final Panache panache = pEntry.getKey();
            // Spawn it! (uses the same asynchronous trick as I do everywhere else)
            // (the skins should be all loaded by now, but still)
            scheduler.runTaskAsynchronously(plugin, () -> {
                final NamePair namePair = NamePair.newWithIGN(/*headData.name,*/ headData.username);
                namePair.getOrGenerateTextures();

                scheduler.runTask(plugin, () -> {
                    var spawnedBots = botManager.createBots(loc, namePair, 1, skillPoints,
                        Temperment.Aggressive, panache, true, headData.statSpecs);

                    for (var bot : spawnedBots) {
                        // Make them (slightly) less talkative than normal, just cuz there's a bunch
                        bot.setBaseTalkativeness(bot.getBaseTalkativeness() * SURGE_TALKATIVENESS_FACTOR);
                            
                        // We have to set this here, so the bot knows that it is part of a raid when
                        // setting its extra panache (right now this is only for invisibility, but whatever)
                        // (it's a pretty lame hack but I gotta do it)
                        bot.setBotPanacheOrRandomize(panache, skillPoints);

                        // Give haste to bots on surface, just so they get to the players a bit faster
                        // (they have to mine down a lot, anyway)
                        if (headData.surgeSpawnOnSurface)
                            bot.getBukkitEntity().addPotionEffect(
                                new PotionEffect(PotionEffectType.HASTE, 72_000,
                                    0, true, false, false));
                    }
                });
            });
        }
    }

    protected void spawnBotAtLoc(Location loc, int skillPoints, UUID spawnedOn) {
        spawnBotAtLoc(loc, skillPoints, spawnedOn, null, null, false);
    }
    protected void spawnBotAtLoc(Location loc, int skillPoints, UUID spawnedOn, Temperment temperment, Panache panache) {
        spawnBotAtLoc(loc, skillPoints, spawnedOn, temperment, panache, false);
    }
    protected void spawnBotAtLoc(Location loc, int skillPoints, UUID spawnedOn, Temperment temperment, Panache panache, boolean isScriptedFirstBot) {
        final int realSkillPoints = isScriptedFirstBot
            ? -1 // negative value is encoded to make it not spawn with any armor/weapons/anything extra
            : skillPoints;
        // Do this next part asyncronously, because name/texture gen can take a while
        scheduler.runTaskAsynchronously(plugin, () -> {
            final NamePair namePair = 
                isScriptedFirstBot
                ? NamePair.newWithIGN(NamingHelper.IGN_PAD)
                : TerminatorPlusPlus.getInstance().generateNewNamePair();
            namePair.getOrGenerateTextures(); // this part contacts mojang's servers so it can take time
    
            scheduler.runTask(plugin, () -> {
                // Display a join message for the first bot only
                if (isScriptedFirstBot)
                    Bukkit.broadcast(Component.text(namePair.getDisplayName() + " joined the game")
                        .color(TextColor.color(0xFFFF55)));

                if (TerminatorPlusPlus.isDebugVerbosity(1))
                    Bukkit.broadcast(Component.text("Bot ")
                        .append(Component.text(namePair.getDisplayName()).color(TextColor.color(.2f, 1.f, .2f)))
                        .append(Component.text(" (skill points: " + realSkillPoints + ") naturally spawned at location "))
                        .append(Component.text("(" +
                            String.format("%.1f", loc.getX()) + ", " +
                            String.format("%.1f", loc.getY()) + ", " +
                            String.format("%.1f", loc.getZ()) + ")").color(TextColor.color(.2f, 1.f, .2f))));
                var bots = botManager.createBots(loc, namePair, 1, realSkillPoints, temperment, panache, !isScriptedFirstBot);

                for (var bot : bots) {
                    bot.setSpawnedOnEntity(spawnedOn);
                    if (isScriptedFirstBot) {
                        bot.setScriptedFirstBot(true);
                        // the first one should be a bit of a blabbermouth, because it's just so funny
                        bot.setBaseTalkativeness(Terminator.TALKATIVENESS_MIN
                            + (Terminator.TALKATIVENESS_MAX - Terminator.TALKATIVENESS_MIN) * 0.75);
                    }
                }
            });
        });
    }

    // ~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~
    //          EVENTS (MOSTLY MILESTONE/PROGRESSION CHECKING)
    // ~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~!~~
    @EventHandler
    public void onEntitiesUnloadEvent(EntitiesUnloadEvent event) {
        if (!TerminatorPlusPlus.BOTS_DESPAWN_ON_UNLOAD)
            return;
        // Despawn unloaded bots
        var entities = event.getEntities();
        if (entities == null) return;
        for (var e : entities) {
            if (!(e instanceof Player) || !PlayerUtils.isBot(e))
                continue;
            // if it actually is a bot, try to despawn it
            var bot = this.botManager.getBot(e.getUniqueId());
            if (bot == null)
                continue;
            bot.despawnNaturally(DespawnCause.Unloaded);
        }
    }
    public boolean canPassMilestone(Player p) {
        return p != null &&
            !PlayerUtils.isInvincible(p.getGameMode()) &&
            !PlayerUtils.isBot(p);
    }
    public void pollForNonEventMilestones() {
        if (isNatSpawningDisabledOrPaused())
            return;

        // item/inventory checks
        for (var p : Bukkit.getOnlinePlayers()) {
            // Someone messing around in creative doesn't count
            if (!canPassMilestone(p))
                continue;
            
            // Dimension check
            if (p.getWorld().getEnvironment().equals(Environment.NETHER))
                this.progression.passMilestone(Milestone.NetherEntered);
                
            // Inventory checks
            {
                var inv = p.getInventory();
    
                // check for iron armor
                for (var armor : inv.getArmorContents())
                    if (armor != null && Progression.IRON_ARMOR_OR_BETTER.contains(armor.getType()))
                        this.progression.passMilestone(Milestone.IronArmor);
    
                // check for diamonds & player heads (unfortunately rather slow. but whatever)
                for (var item : inv.getStorageContents()) {
                    if (item == null)
                        continue;

                    if (item.getType().equals(Material.DIAMOND))
                        this.progression.passMilestone(Milestone.Diamonds);
    
                    passMilestoneBySpecialHeadID(getSpecialHeadID(item));
                }
            }
        }
    }
    @EventHandler
    public void onEnchantItem(EnchantItemEvent event) {
        if (isNatSpawningDisabledOrPaused())
            return;
        Player p = event.getEnchanter();
        if (!canPassMilestone(p))
            return;
        this.progression.passMilestone(Milestone.Enchanted);
    }
    @EventHandler
    public void onEntityPickupItemEvent(EntityPickupItemEvent event) {
        if (isNatSpawningDisabledOrPaused())
            return;
        if (!(event.getEntity() instanceof Player p)
            || !canPassMilestone(p))
            return;
        if (event.getItem() == null)
            return;
        // diamond check
        var itemstack = event.getItem().getItemStack();
        if (itemstack != null && itemstack.getType().equals(Material.DIAMOND))
            this.progression.passMilestone(Milestone.Diamonds);
        // player head check
        passMilestoneBySpecialHeadID(getSpecialHeadID(itemstack));
        // (tick-based event still needed in case items are gotten through chests or commands)
    }
    @EventHandler
    public void onPlayerArmorChange(PlayerArmorChangeEvent event) {
        if (isNatSpawningDisabledOrPaused())
            return;
        var p = event.getPlayer();
        if (!canPassMilestone(p))
            return;
        var newItem = event.getNewItem();
        if (newItem == null)
            return;
        if (Progression.IRON_ARMOR_OR_BETTER.contains(newItem.getType()))
            this.progression.passMilestone(Milestone.IronArmor);
    }
    @SuppressWarnings("unused")
    @EventHandler
    public void onPlayerPortal(PlayerPortalEvent event) {
        if (isNatSpawningDisabledOrPaused())
            return;
        var p = event.getPlayer();
        if (!canPassMilestone(p))
            return;
        Location loc = event.getTo();
        if (loc.getWorld().getEnvironment().equals(Environment.NETHER)) {
            if (!this.progression.hasPassedMilestone(Milestone.NetherEntered)) {
                // pass the milestone FIRST
                this.progression.passMilestone(Milestone.NetherEntered);
                // give first person to enter the nether a few bots to spawn on them
                // just so it feels populated a bit
                int minLevel = this.calcMinBotLevel();
                int maxLevel = this.calcMaxBotLevel();
                for (int i = 0; i < ENTERING_NETHER_BOTS_SPAWNED_COUNT; ++i) {
                    double factor = ENTERING_NETHER_BOTS_SPAWNED_COUNT <= 1
                        ? 0.5
                        : ((double)i / (ENTERING_NETHER_BOTS_SPAWNED_COUNT - 1));
                    this.spawnBotAtLoc(WorldUtils.getRandomBlockAboveGround(
                            loc,
                            ENTERING_NETHER_BOTS_RADIUS_MIN, ENTERING_NETHER_BOTS_RADIUS_MAX,
                            SearchBlockMode.MoveMode()),
                        minLevel + (int)Math.round(factor * (maxLevel - minLevel)), null);
                }
            }
        }
    }
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        var block = event.getBlock();
        int headID = getSpecialHeadID(block);
        if (headID == 0 || this.hasPassedMilestoneBySpecialHeadID(headID))
            return;
        TerminatorPlusPlus.log(Level.INFO, "Progression Player Head #" + headID + " has been mined for the first time");
        // Initiate a surge, since this is the first time it's happening
        Location center = block.getLocation().add(0.5, 0.5, 0.5);
        this.passMilestoneBySpecialHeadID(headID);
        var headData = specialHeadData.get(headID - 1);
        spawnSurge(headData, center);
    }
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        var block = event.getBlock();
        int headID = getSpecialHeadID(block);
        if (headID == 0 || this.progression.hasPassedMilestone(Milestone.RaidStarted))
            return;
        // Start a grace period if this is the first time the head has been placed
        // (just to give some time to chill and gear up for next time)
        if (!this.progression.checkHeadGraceUsed(headID)
            && block.getWorld().getEnvironment().equals(Environment.NORMAL))
        {
            // (and if it's somewhat close to spawn, in case someone
            //  places it at the structure for some reason)
            Location spawn = block.getWorld().getSpawnLocation();
            if (block.getLocation().distance(spawn) <= HEAD_GRACE_PERIOD_RADIUS) {
                // Reset pooled levels
                this.resetPooledLevelsOnAllPlayers();
                // Delay next troupe by just a tad
                this.troupeTimer = Math.max(this.troupeTimer, HEAD_GRACE_PERIOD_MIN_TROUPE_TIME);
                this.progression.setHeadGraceUsed(headID);
                TerminatorPlusPlus.log(Level.INFO, "Grace period for head #" + (headID + 1)
                    + " has been activated; all bot spawning delayed");
            }
        }
        // Only do it once all heads have been collected by the players
        // (prevents potential cheese of taking all 3 and placing them without breaking the final one)
        for (int i = 1; i <= PROGRESSION_HEAD_COUNT; ++i)
            if (!this.hasPassedMilestoneBySpecialHeadID(i))
                return;
        // TerminatorPlusPlus.log(Level.INFO, "Progression Player Head #" + headID + " has been placed");
        
        // Check for the 3 other skulls in the right position and orientations
        var IDsNeeded = new ArrayList<Integer>();
        for (int i = 1; i <= PROGRESSION_HEAD_COUNT; ++i)
            IDsNeeded.add(i);
        IDsNeeded.remove((Integer)headID);
        BlockData blockData = block.getBlockData();
        if (blockData == null || !(blockData instanceof Rotatable rot))
            return;
        BlockFace face = rot.getRotation();
        // TerminatorPlusPlus.log(Level.INFO, "direction is: " + face.name() + ", vector: (" +
        //     String.format("%.2f", face.getDirection().getX()) + ", " +
        //     String.format("%.2f", face.getDirection().getY()) + ", " +
        //     String.format("%.2f", face.getDirection().getZ()) + ")");
        if (!face.isCartesian())
            return;
        Vector front = face.getDirection().multiply(-1.0);
        if (Math.abs(front.getY()) > 0.1)
            return;
        Vector side = front.getCrossProduct(new Vector(0.0, 1.0, 0.0));
        int id;
        // Back and to the left
        Block backRight = block.getLocation().subtract(front).add(side).getBlock();
        BlockState backRightState = backRight.getState();
        BlockData backRightData = backRight.getBlockData();
        id = backRightState == null ||
            !(backRightState instanceof Skull) ||
            backRightData == null ||
            !(backRightData instanceof Rotatable rbr) ||
            rbr.getRotation().getDirection().multiply(-1.0).dot(side) < 0.95
            ? 0 : getSpecialHeadID(backRight);
        if (id == 0)
            return;
        if (!IDsNeeded.remove((Integer)id))
            return;
        // Back back
        Block backBack = block.getLocation().subtract(front).subtract(front).getBlock();
        BlockState backBackState = backBack.getState();
        BlockData backBackData = backBack.getBlockData();
        id = backBackState == null ||
            !(backBackState instanceof Skull) ||
            backBackData == null ||
            !(backBackData instanceof Rotatable rbb) ||
            rbb.getRotation().getDirection().multiply(-1.0).dot(front.clone().multiply(-1.0)) < 0.95
            ? 0 : getSpecialHeadID(backBack);
        if (id == 0)
            return;
        if (!IDsNeeded.remove((Integer)id))
            return;
        // Back and to the right
        Block backLeft = block.getLocation().subtract(front).subtract(side).getBlock();
        BlockState backLeftState = backLeft.getState();
        BlockData backLeftData = backLeft.getBlockData();
        id = backLeftState == null ||
            !(backLeftState instanceof Skull) ||
            backLeftData == null ||
            !(backLeftData instanceof Rotatable rbl) ||
            rbl.getRotation().getDirection().multiply(-1.0).dot(side.clone().multiply(-1.0)) < 0.95
            ? 0 : getSpecialHeadID(backLeft);
        if (id == 0)
            return;
        if (!IDsNeeded.remove((Integer)id))
            return;

        // Make sure there weren't any duplicates or any other funny business
        if (IDsNeeded.size() > 0)
            return;

        // Fun effects!
        Location center = block.getLocation().subtract(front).add(0.5, 0.5, 0.5);
        World w = center.getWorld();
        w.strikeLightningEffect(center.clone().add(0.0, -0.5, 0.0));
        for (int i = 1; i <= PROGRESSION_HEAD_COUNT; ++i) {
            var dustOptions = new Particle.DustOptions(Color.fromRGB(specialHeadData.get(i - 1).color.value()), 1.7f);
            w.spawnParticle(Particle.DUST, center, 30, 2.0, 2.0, 2.0, dustOptions);
        }

        // Start the bot raid!
        // good luck. you're going to need it.
        this.initiatePlayerRaid(center);
    }
    @EventHandler
    public void onItemSpawn(ItemSpawnEvent event) {
        var entity = event.getEntity();
        ItemStack item = entity.getItemStack();
        ItemMeta meta = item.getItemMeta();
        int headID = getSpecialHeadID(item);
        boolean isHeadCompass = meta instanceof CompassMeta cm
            && cm.isLodestoneCompass() && cm.displayName() instanceof Component c
            && c.hasStyling();
        if (headID == 0 && !isHeadCompass)
            return;
        
        // Make the item invincible, glowing, etc.        
        // Edit the item & its metadata
        meta.setFireResistant(true);
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        // Edit the entity itself
        entity.setItemStack(item);
        if (isHeadCompass) {
            if (meta.hasDisplayName()) {
                entity.customName(meta.displayName().color(TextColor.color(0xFFFFFF)));
                entity.setCustomNameVisible(true);
            }
        } else {
            var headData = specialHeadData.get(headID - 1);
            entity.customName(Component.text(headData.name + "'s Head").color(headData.color));
            entity.setCustomNameVisible(true);
        }
        entity.setGlowing(true);
        entity.setInvulnerable(true);
        entity.setPersistent(true);
        entity.setPortalCooldown(Integer.MAX_VALUE);
        entity.setVisibleByDefault(true);
        entity.setCanMobPickup(false);
        entity.setUnlimitedLifetime(true);
        entity.setWillAge(false);
    }
    protected int getSpecialHeadID(ItemStack item) {
        if (item == null)
            return 0;
        Material m = item.getType();
        if (!(m.equals(Material.PLAYER_HEAD) || m.equals(Material.PLAYER_WALL_HEAD)))
            return 0;
        var meta = item.getItemMeta();
        if (!(meta instanceof SkullMeta skullMeta))
            return 0;
        return getSpecialHeadID(skullMeta.getPlayerProfile());
    }
    protected int getSpecialHeadID(Block block) {
        Material m = block.getType();
        if (!(m.equals(Material.PLAYER_HEAD) || m.equals(Material.PLAYER_WALL_HEAD)))
            return 0;
        var data = block.getState();
        if (data == null || !(data instanceof Skull skull))
            return 0;
        return getSpecialHeadID(skull.getPlayerProfile());
    }
    protected int getSpecialHeadID(PlayerProfile profile) {
        if (profile == null)
            return 0;
        int foundID = 0;
        for (var property : profile.getProperties()) {
            // Find texture property
            if (property.getName().equals("textures")) {
                for (int i = 0; i < specialHeadData.size(); ++i) {
                    if (property.getValue().equals(specialHeadData.get(i).textures[0])) {
                        foundID = i + 1;
                        return foundID;
                    }
                }
            }
        }
        return foundID;
    }
    public static int PROGRESSION_HEAD_COUNT = 4;
    protected static PlayerProfile[] specialHeadProfiles = new PlayerProfile[] {
        null, null, null, null,
    };
    public static class SpecialHeadData {
        public final String name;
        public final String username;
        public final TextColor color;
        public final String[] textures;
        public final int surgeBotCountBase;
        public final int surgeBotCountPerPlayer;
        public final double surgeBotSpawnRadiusMin;
        public final double surgeBotSpawnRadiusMax;
        public final boolean surgeSpawnOnSurface;
        public final int botLevelMin;
        public final int botLevelMax;
        public final Bot.StatSpecification statSpecs;
        public SpecialHeadData(String name, String username, TextColor color, String[] textures,
            int surgeBotCountBase, int surgeBotCountPerPlayer, double surgeBotSpawnRadiusMin,
            double surgeBotSpawnRadiusMax, boolean surgeSpawnOnSurface, int botLevelMin, int botLevelMax,
            Bot.StatSpecification statSpecs)
        {
            this.name = name;
            this.username = username;
            this.color = color;
            this.textures = textures;
            this.surgeBotCountBase = surgeBotCountBase;
            this.surgeBotCountPerPlayer = surgeBotCountPerPlayer;
            this.surgeBotSpawnRadiusMin = surgeBotSpawnRadiusMin;
            this.surgeBotSpawnRadiusMax = surgeBotSpawnRadiusMax;
            this.surgeSpawnOnSurface = surgeSpawnOnSurface;
            this.botLevelMin = botLevelMin;
            this.botLevelMax = botLevelMax;
            this.statSpecs = statSpecs;
        }
        public SpecialHeadData(String name, String username, String[] textures,
            int surgeBotCountBase, int surgeBotCountPerPlayer, double surgeBotSpawnRadiusMin,
            double surgeBotSpawnRadiusMax, boolean surgeSpawnOnSurface, int botLevelMin, int botLevelMax,
            Bot.StatSpecification statSpecs)
        {
            this(name, username, ColorUtils.getTextColorFromUsername(username), textures,
                surgeBotCountBase, surgeBotCountPerPlayer, surgeBotSpawnRadiusMin,
                surgeBotSpawnRadiusMax, surgeSpawnOnSurface, botLevelMin, botLevelMax,
                statSpecs);
        }
    }
    public static final List<SpecialHeadData> specialHeadData = List.of(
        new SpecialHeadData(
            NamingHelper.NAM_NOD,
            NamingHelper.IGN_NOD,
            new String[] {
                "ewogICJ0aW1lc3RhbXAiIDogMTc0MTk4NTM5MzMxNiwKICAicHJvZmlsZUlkIiA6ICI4NTBmM2M3NTFlYzA0ZmY4YTgzZDk5MWEyZWI2N2FlNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJJbl9Ob19SZWxhdGlvbiIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8zYjQ3OWU1OTRhZDBhMDFjNGEzOTMwMmYxY2NmM2NhYWE1YWVlZDE4ZTljYzM0YjRmODc5MzU0NDkxNThjYzk4IgogICAgfQogIH0KfQ==",
                "YNN/N9Mit4dCQ5fnDOFCzx3cnvRgX2/Ba6i3Dhjno+OLsp/roRyrA1OVNEfW/VedWUeQJ2MS2J7lptSsYLXYttmx+efUHdf/4WiRPnPS1DuUoLwHSSbxeMKiLuKK2K15Miw8OZ40G1B6NPgC1g/kXoIqI265empi102fLUblkdAcbW+9aZWLQSsSc4xPUfCVc18dp2FzzCJNs6Gv4wf7tqhj7QAxq1ixngMp6uQ9l/XKfXHve/YEeYcAUHu5CkKdS9wyhXe7M8IG9IumrW67BHfhTZXzk9/ZELaMxNbZapTJU+GCrr/PxMgERkrwYI48ZZmh5y3nvm1dd272zF+iJCTdSFoexdDsS04alXiPSCIlbrwfoMRlBLahfJHQ/EB5ZeXORoIkKStBL7lZA4HQCXxTB4UrAblcAyA/qNn/00jREPTMlNS4kcs4lwHswIejBKntgr40JsA4ODLLdjEBFUKMai3aGEEgbm7qCohTo2uJkXvV2ZuSv9+0AGvr1SFR+Vtb1of8fpqYqviYOb+mESXkpXO5KyiCAEgtIejGFEAFBeCrPXVBqIaaK8dgY2iBuOiF6rXhWlht6oFy3fHUshNGZcrFqpgZr6byjuT99z9CxQf2SZrOhiLrCoWT/BaXd+MJqBAqaFUNxN1CmfdZiI5hbS+MtZvpvr5u6rza+rA="
            },
            2, 1, 50.0, 70.0, false, 10, 15,
            new Bot.StatSpecification(0, 0, 2, 1, 1)
        ),
        new SpecialHeadData(
            NamingHelper.NAM_LEG,
            NamingHelper.IGN_LEG,
            new String[] {
                "ewogICJ0aW1lc3RhbXAiIDogMTc0MTk4NTM0MzM1OCwKICAicHJvZmlsZUlkIiA6ICI4NTBmM2M3NTFlYzA0ZmY4YTgzZDk5MWEyZWI2N2FlNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJJbl9Ob19SZWxhdGlvbiIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9hNjUzNDI0YzEzNGM3YTI5YmEzOGViNjIwMGVmOGNkNzc0YWI0ZDcxYjljODFhMDkzZDcxMmRmNmQxZmNhMDk1IgogICAgfQogIH0KfQ==",
                "ImXrlmqqSdMaf8gPDmGaxo5+v0S0ki1EMTijcvRB/yToTXLqUyKg6AbFIJHt8Kp0Fr32LLSpe26WsW8jsVTCSqyYnh75C0tyYj0LT32aPS8Q1TtR7/Dt8l4AJRUBsMUSdW52yZflOE0b5t3L/bYN8AWYMw0rZjMvUH7tyjgH1VT6PxHq6OtmMlLax5ky/i7QtL7MNSOwCPD5N1L2G8dVXl6rY0+m9l99kNhdzFe08H+bxNiJ9/rEj+SOehuDNlwCzxUk+iurn/ZCw1SAu1Vnfc128I/DTNZ5I1Hc2D398nz6nw5m+VMsRHs8HGM7wuj7NsTGvBDKtuUlR2xG7qs0OEdo7zYAEqMkIt8hzY8sJY7/78+NSMAQRIL/XGdnZh9vxvdmL3nKzdp/QZ+uEPDDL6+FxIhfkuR2bcd6AAWxazvHnOS8NkQ6/wgnDdVgfAytCiC3vEDbXD16pl1UuVwjGquqj8T6lEf/lgZ5cgPGP8XaNLmUBkR1DflxFjJ2M+QDK0ZrpTkGsVg6GrqiZDylyOy7SDsz1qUiKJjbZmNUdtPLmPBJ8LjmS9kO5D0wIdbt+W3VNssSA0wTa0jBQ6+/tm4TXR2mI4Z9pOIm9EW3xd0tXy34AN9Rrxvp05o7k9l7HJ5fV0V0mYMxl7SE3WA3lKeDonkC1HGsP8DvGTpRfN8="
            },
            4, 1, 45.0, 60.0, true, 15, 20,
            new Bot.StatSpecification(4, 0, 3, 1, 3)
        ),
        new SpecialHeadData(
            NamingHelper.NAM_HMY,
            NamingHelper.IGN_HMY,
            new String[] {
                "ewogICJ0aW1lc3RhbXAiIDogMTc0MTk4NTMwNzY0MSwKICAicHJvZmlsZUlkIiA6ICI4NTBmM2M3NTFlYzA0ZmY4YTgzZDk5MWEyZWI2N2FlNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJJbl9Ob19SZWxhdGlvbiIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS84MjhkOGI5NDQwZjI0NTIzMmE0ODk2NmI2ZWMzNzRiODg0YmZiMGNjMTk5OTlhZTViNDA0ZDBjNGZkYTFkZGUxIgogICAgfQogIH0KfQ==",
                "wZ/SvYAufIZgfzXXyjBU3AvERQCHQMUoEsheu1yCrzH7b4IFFQ0T1nIPpf3sSodsq0sNNaoQvwufiHpvtrk8PO/dM9V8WPRnvDM4/Xc7Vbed37gWHUQrEYjEkHtwFpUNLIFZnxzhBHtevBfWmV/wOqkTLNfok3Hex3LTYHKY8k15TY61c0jGCC8I8fzBQ4xrCYtJjq4d/oYwcPGzrKlD7ZXK3GGbRwy1WnlbLcBOpq/Ao3m28l2oggoAsk8po5KWGZVRJlxrXF+6v64wAgwEfvaVdcVSy36yuFqY2FrNuk+Brzvw/dclfYKR6bJv6X3uli3auoJ4ZD0Us4b/wxK5feJlV4giaxaYivN0eFH8g72ujyKX76yTwIX+Hm5jdFPe5tWPauFZvFrvBfw6UCnDwGrnDiKA8wmDh7Sgcm9KQ7MJnq3tNVAaLNOKRkWSux0ycZvdnyp/1ZFonzopWPExXMYLmnoJ2+l//ln7Lf3eEYvd+qotS3AJVFDAvJ5lNczVnR4M3FTvoONLFdzIAz22x/UyrTxO2qMa5NtJz37ANtosEHHwhMR73W2J32ngAdV3cHoZgo2FkpI9Eaw36+GiOBAzVui9LbL5C9yG609paJKkHVmmwzBHc7J6ho/Ars8gkcSlUWQiso4vZjpD3BsIyQLzyfY6JChwxB6qP3GOxtc="
            },
            5, 1, 50.0, 70.0, false, 29, 34,
            new Bot.StatSpecification(8, 0, 3, 2, 6, false)
        ),
        new SpecialHeadData(
            NamingHelper.NAM_NAP,
            NamingHelper.IGN_NAP,
            new String[] {
                "ewogICJ0aW1lc3RhbXAiIDogMTc0MTk4NTQ0Mjc2NiwKICAicHJvZmlsZUlkIiA6ICI4NTBmM2M3NTFlYzA0ZmY4YTgzZDk5MWEyZWI2N2FlNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJJbl9Ob19SZWxhdGlvbiIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS84NzExMjlhYWE5YmJiMTc1ZDdlMWNmZWUwMzgxMTE1ZWZjN2U3Yjc5ZGM4YTczNjNlYTYzOGI4MjcxNGJiMTAzIgogICAgfQogIH0KfQ==",
                "Lhcpn1Jj28HC8FDqkSD0U2IMBz43r96oxGxIaPHtk5VMkr3ammNQbfCQsk72Xcnj2EwDyW1FdHZKO74joY4g97KhHVeus/R10eYm6IwCJBir7uS6nyUZoldvsqkApysl2uBNOrwOa5KzBIJIAK4jb+3XQhyxvMfrzsYHtgHYMNhV2XTi0ZD7rvZL6gniZqYL5EO7UTHpYhag9BRP5OENREBZ0McHpc3zm8wDZp8+gnMhWzOqW1aKXARnET3q31Kp1jjATORNM9aM0Q4MKRffl3z7/d+/yc4QF+QjiOAXcHXsLa+bRhu+qkpihRNNf08+My38rgDKThP1Eyh6hmF1VBDcd1l4u9JaPkZjfN1yhq76RdO4Nj1R5/zspqnbhHADd/o1rDZ5/zwwYOsffOIQl8kBr02Z5cSaEwRKOo0et5N776rJHj+xIgNYyq8/KudgvZXxLsGyWuBu1eDWY8cHcho7/CeMN2JRxqxe5Wv5927X2x8LJ9VbOWGcJTFTW3bQYX4hPcf4plV38ay55T5KvgxyMTq+GURpEBEDbmX1I/dRSiTV9mAE1PJoBy5p44cuIqk1DCdbDRq9mozYCOYt1HC30xBECoTyWbbIiEiKi8nei0lKoxy4S132mAFIzPGkSlZ4zAkO5O0P+mqX6A+LCdx/fHyqv3QaIWxARCUS72Y="
            },
            5, 1, 45.0, 60.0, false, 34, 39,
            new Bot.StatSpecification(9, 0, 4, 3, 7, 11, -1, -1, -1, -1, false)
        )
    );
    public static ItemStack generateSpecialHead(int id) {
        if (id <= 0 || id >= 5)
            return null;
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        var meta = (SkullMeta)item.getItemMeta();
        int index = id - 1; // he he

        PlayerProfile profile = specialHeadProfiles[index];
        var headEntry = specialHeadData.get(index);
        // Generate the profile if it doesn't exist yet
        if (profile == null) {
            profile = Bukkit.getOfflinePlayer(headEntry.name).getPlayerProfile();
            profile.setProperty(new ProfileProperty("textures", headEntry.textures[0]));
            specialHeadProfiles[index] = profile;
        }
        meta.setPlayerProfile(profile);
        meta.displayName(Component.text(headEntry.name + "'s Head").color(headEntry.color));
        
        item.setItemMeta(meta);
        return item;
    }
    protected boolean passMilestoneBySpecialHeadID(int id) {
        var milestone = getMilestoneBySpecialHeadID(id);
        if (milestone != null)
            return this.progression.passMilestone(milestone);
        return false;
    }
    protected boolean hasPassedMilestoneBySpecialHeadID(int id) {
        var milestone = getMilestoneBySpecialHeadID(id);
        if (milestone != null)
            return this.progression.hasPassedMilestone(milestone);
        return false;
    }
    protected Milestone getMilestoneBySpecialHeadID(int id) {
        switch (id) {
            case 1:
                return Milestone.Head1;
            case 2:
                return Milestone.Head2;
            case 3:
                return Milestone.Head3;
            case 4:
                return Milestone.Head4;
            default:
                return null;
        }
    }
}
