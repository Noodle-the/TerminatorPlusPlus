package net.bonushc.tplusplus.botspawning;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;

import static java.util.Map.entry;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LargeFireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.util.Vector;

import net.bonushc.tplusplus.TerminatorPlusPlus;
import net.bonushc.tplusplus.api.BotManager;
import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.Terminator.Panache;
import net.bonushc.tplusplus.api.Terminator.PanacheComparator;
import net.bonushc.tplusplus.api.Terminator.Temperment;
import net.bonushc.tplusplus.api.extras.NamingHelper;
import net.bonushc.tplusplus.api.extras.NamingHelper.NamePair;
import net.bonushc.tplusplus.api.utils.MathUtils;
import net.bonushc.tplusplus.api.utils.PlayerUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils.SearchBlockMode;
import net.bonushc.tplusplus.bot.Bot;
import net.bonushc.tplusplus.bot.Bot.StatSpecification;
import net.bonushc.tplusplus.botspawning.PlayerRaid.WaveData.WaveWeather;
import net.bonushc.tplusplus.botspawning.Progression.Milestone;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar.Color;
import net.kyori.adventure.bossbar.BossBar.Overlay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class PlayerRaid {
    protected static class WaveData {
        public enum WaveWeather {
            Clear,
            Rain,
            Storm,
        }
        public final int botCount;
        public final int minBotLevel;
        public final int maxBotLevel;
        public final Color bossBarColor;
        public final TextColor bossTextColor;
        public final int warmupTime;
        public final int spawningTime;
        public final long timeOfDay;
        public final WaveWeather weather;
        public final double fireballsPerSec;
        public final double angle;
        public final double approxRadius;
        public final boolean finalRound;
        public final Bot.StatSpecification statSpecs;
        public WaveData(int botCount, int minBotLevel, int maxBotLevel, double degrees, double approxRadius, Color bossBarColor,
            TextColor bossTextColor, WaveWeather weather, double fireballsPerSec, int warmupTime, int spawningTime, long timeOfDay,
            Bot.StatSpecification statSpecs)
        {
            this(botCount, minBotLevel, maxBotLevel, degrees, approxRadius, bossBarColor,
                bossTextColor, weather, fireballsPerSec, warmupTime, spawningTime, timeOfDay, false, statSpecs);
        }
        public WaveData(int botCount, int minBotLevel, int maxBotLevel, double approxRadius, Color bossBarColor,
            TextColor bossTextColor, WaveWeather weather, double fireballsPerSec, int warmupTime, int spawningTime, long timeOfDay,
            Bot.StatSpecification statSpecs)
        {
            // final wave doesn't have specified angle
            this(botCount, minBotLevel, maxBotLevel, 0.0f, approxRadius, bossBarColor,
                bossTextColor, weather, fireballsPerSec, warmupTime, spawningTime, timeOfDay, true, statSpecs);
        }
        public WaveData(int botCount, int minBotLevel, int maxBotLevel, double degrees, double approxRadius, Color bossBarColor,
            TextColor bossTextColor, WaveWeather weather, double fireballsPerSec, int warmupTime, int spawningTime, long timeOfDay,
            boolean finalWave, Bot.StatSpecification statSpecs)
        {
            this.botCount = botCount;
            this.minBotLevel = minBotLevel;
            this.maxBotLevel = maxBotLevel;
            this.bossBarColor = bossBarColor;
            this.bossTextColor = bossTextColor;
            this.warmupTime = warmupTime;
            this.spawningTime = spawningTime;
            this.timeOfDay = timeOfDay;
            this.weather = weather;
            this.fireballsPerSec = fireballsPerSec;
            this.angle = Math.toRadians(degrees);
            this.approxRadius = approxRadius;
            this.finalRound = finalWave;
            this.statSpecs = statSpecs;
        }
    }
    protected static final List<WaveData> WAVES = List.of(
        new WaveData(20, 0, 6,
            0.0, 70.0,
            Color.WHITE, TextColor.color(0xFFFFFF),
            WaveWeather.Clear, 0.0,
            20 * 30, 20 * 12, 15_000L,
            new StatSpecification(0, 0, 0, 1, 1)),
        new WaveData(16, 8, 15,
            90.0, 70.0,
            Color.YELLOW, TextColor.color(0xEFF254),
            WaveWeather.Clear, 0.0,
            20 * 20, 20 * 12, 16_500L,
            new StatSpecification(1, 0, 0, 2, 3)),
        new WaveData(12, 16, 24,
            -90.0, 70.0,
            Color.BLUE, TextColor.color(0x00B7EC),
            WaveWeather.Rain, 0.3,
            20 * 20, 20 * 12, 18_000L,
            new StatSpecification(5, 0, 0, 2, 4)),
        new WaveData(10, 25, 31,
            180.0, 70.0,
            Color.PURPLE, TextColor.color(0x844DCC),
            WaveWeather.Storm, 1.0,
            20 * 20, 20 * 12, 19_500L,
            new StatSpecification(7, 0, 0, 3, 5)),
        new WaveData(8, 39, 45,
            35.0,
            Color.RED, TextColor.color(0xFF5555),
            WaveWeather.Storm, 1.8,
            20 * 20, 20 * 16, 21_000L,
            new StatSpecification(8, 0, 0, 4, 6))
    );
    protected static final int WAVE_COUNT = WAVES.size();
    protected static final NamePair[] FINAL_ROUND_NAMES = new NamePair[] {
        // (most noob)
        NamePair.newWithIGN(NamingHelper.IGN_MSN, NamingHelper.ALT_MSN),
        NamePair.newWithIGN(NamingHelper.IGN_NID),
        NamePair.newWithIGN(NamingHelper.IGN_CRK),
        NamePair.newWithIGN(NamingHelper.IGN__AJ),
        // NamePair.newWithIGN(NamingHelper.IGN_ELI),
        NamePair.newWithIGN(NamingHelper.IGN_LEG),
        NamePair.newWithIGN(NamingHelper.IGN_HMY),
        NamePair.newWithIGN(NamingHelper.IGN_NAP),
        NamePair.newWithIGN(NamingHelper.IGN_NOD),
        // (least noob) (lol!)
    };

    protected static final int RAID_TICK_DELAY = 2 /* ticks */;

    protected static final int WEATHER_TIME = 20 /* ticks */ * 60 /* seconds */ * 15 /* minutes */;
    protected static final long TIME_CHANGE_DELTA_NEAR = 4;
    protected static final long TIME_CHANGE_DELTA_FAR = 27;
    protected static final long TIME_CHANGE_DELTA_DIST = 8_000;
    protected static final double FIREBALL_RADIUS_STANDARD_DEV = 30.0;
    protected static final double FIREBALL_SPAWN_HEIGHT_MIN = 85.0;
    protected static final double FIREBALL_SPAWN_HEIGHT_MAX = 100.0;
    protected static final double FIREBALL_SPEED = 1.5;
    protected static final double BOSS_BAR_RANGE = 250.0;
    protected static final double SPAWN_ANGLE_RANDOMIZATION = 46.0; // goes in both directions

    protected static final double BOT_TALKATIVENESS_FACTOR = 1.0 / 6.75;

    protected static final Sound SOUND_RAID_START = Sound.ENTITY_LIGHTNING_BOLT_THUNDER; // now it actually spawns lightning so this is kinda useless...
    protected static final Sound SOUND_RAID_END = Sound.UI_TOAST_CHALLENGE_COMPLETE;
    protected static final Sound SOUND_WARMUP_START = Sound.EVENT_MOB_EFFECT_RAID_OMEN;
    protected static final Sound SOUND_WARMUP_TICK = Sound.ITEM_LODESTONE_COMPASS_LOCK;//Sound.BLOCK_CHISELED_BOOKSHELF_INSERT;//Sound.ENTITY_ILLUSIONER_CAST_SPELL;
    protected static final Sound SOUND_WAVE_START = Sound.ENTITY_ILLUSIONER_PREPARE_BLINDNESS;
    // protected static final Sound SOUND_WAVE_END = Sound.ITEM_TRIDENT_THUNDER; // <-- would just overlap with the other one...
    protected static final Sound SOUND_RAIDBOT_DIE = Sound.EVENT_MOB_EFFECT_BAD_OMEN;
    // Sound.ENTITY_WITHER_DEATH <-- another good ominous ambient one if I need it
    protected void playGlobalSoundToPlayers(Sound sound, float vol, float pitch) {
        for (var p : Bukkit.getOnlinePlayers())
            if (!PlayerUtils.isBot(p))
                p.playSound(p, sound, SoundCategory.MASTER, vol, pitch);
    }

    protected static final Set<BossBar.Flag> bossBarFlags = Set.of(
        // BossBar.Flag.CREATE_WORLD_FOG, // this is just annoying
        BossBar.Flag.DARKEN_SCREEN // not a significant effect, but nappy wanted something, so whatever
        );

    protected static class RaidBotSpawningData {
        public final int skillPoints;
        public final Panache panache;
        public NamePair specifiedName;
        public final double angleoffset;
        public final double approxRadius;
        public final int spawnTime;
        public final boolean doLightingEffect;
        public final Bot.StatSpecification statSpecs;
        public RaidBotSpawningData(int skillPoints, Panache panache, NamePair specifiedName,
            double angleoffset, double approxRadius, int spawnTime, boolean doLightingEffec,
            Bot.StatSpecification statSpecs)
        {
            this.skillPoints = skillPoints;
            this.panache = panache;
            this.specifiedName = specifiedName;
            this.angleoffset = angleoffset;
            this.approxRadius = approxRadius;
            this.spawnTime = spawnTime;
            this.doLightingEffect = doLightingEffec;
            this.statSpecs = statSpecs;
        }
    }
    
    protected NaturalBotSpawner natSpawner;
    protected BotManager botManager;
    protected Plugin plugin;
    protected BukkitScheduler scheduler;
    protected Random random;

    protected int waveIndex;
    protected double angleOffset;
    protected int warmupTimer;
    protected int warmupTimerMax;
    protected int ticksIntoWave;
    protected Set<UUID> livingRaiders;
    protected List<RaidBotSpawningData> botsToSpawn;
    protected int botsWaitingToBeSpawned;
    protected BossBar bossBar;
    protected final Location center;
    protected int taskID = -1;

    protected static Map<Environment, Integer> timeTaskIDs = null;
    protected static Map<Environment, Long> targetTimes = null;

    protected WaveData currWave() {
        if (waveIndex < 0 || waveIndex >= WAVE_COUNT)
            return null;
        return WAVES.get(waveIndex);
    }

    public int getWave() { return this.waveIndex; }
    public int getLastWave() { return WAVE_COUNT; }
    public Location getCenter() { return center.clone(); }

    public PlayerRaid(Location center, NaturalBotSpawner natSpawner, BotManager botManager, Plugin plugin) {
        this.natSpawner = natSpawner;
        this.botManager = botManager;
        this.plugin = plugin;
        this.scheduler = Bukkit.getScheduler();
        this.random = new Random();

        this.waveIndex = 0;
        this.angleOffset = random.nextDouble(2.0 * Math.PI);
        this.warmupTimer = 0;
        this.warmupTimerMax = 0;
        this.ticksIntoWave = 0;
        this.livingRaiders = new HashSet<UUID>();
        this.botsToSpawn = new ArrayList<RaidBotSpawningData>();
        this.botsWaitingToBeSpawned = 0;
        this.bossBar = BossBar.bossBar(
            this.getBossBarComponent(this.waveIndex, true,
                (int)Math.ceil(WAVES.get(this.waveIndex).warmupTime / 20.0)),
            0.0f, // starts at 0% and then jumps to 100% for a cool little starting animation
            WAVES.get(this.waveIndex).bossBarColor, Overlay.PROGRESS, bossBarFlags);
        this.center = center.clone();

        this.natSpawner.setNatSpawningPaused(true);
        this.natSpawner.getProgression().passMilestone(Milestone.RaidStarted);

        World w = center.getWorld();
        w.setGameRule(GameRule.DO_MOB_SPAWNING, false);
        w.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);

        // DELETE ALL NON-RAID BOTS IN THE FUCKING WOOOOOOORLD!!!
        botManager.forEachBot((Terminator bot) -> {
            if (!bot.getLocation().getWorld().getEnvironment().equals(w.getEnvironment()))
                return;
            // Check all existing raids (including this one for some reason?)
            UUID uuid = bot.getBukkitEntity().getUniqueId();
            boolean inRaid = false;
            for (var raid : natSpawner.getOngoingRaids()) {
                if (raid.isBotPartOfRaid(uuid)) {
                    inRaid = true;
                    break;
                }
            }
            if (inRaid)
                return;
            bot.removeBot();
        });
        // Reset pooled levels of all players too
        natSpawner.resetPooledLevelsOnAllPlayers();

        taskID = scheduler.scheduleSyncRepeatingTask(plugin, this::raidTick, 0, RAID_TICK_DELAY);

        initiateWaveWarmup();
    }

    protected void changeTargetTime(long time) {
        if (timeTaskIDs == null)
            timeTaskIDs = new HashMap<Environment, Integer>();
        if (targetTimes == null)
            targetTimes = new HashMap<Environment, Long>();
        Environment env = this.center.getWorld().getEnvironment();

        targetTimes.put(env, time);

        // Queue up the task if it's not already
        if (timeTaskIDs.getOrDefault(env, -1) == -1) {
            final World world = this.center.getWorld();
            int id = scheduler.scheduleSyncRepeatingTask(plugin, () -> {
                long target = PlayerRaid.targetTimes.get(world.getEnvironment());
                long curr = world.getTime();
                if (curr != target) {
                    long delta = Math.round(MathUtils.remapL(target >= curr ? target - curr : target + 24_000L - curr,
                        0L, TIME_CHANGE_DELTA_DIST, TIME_CHANGE_DELTA_NEAR, TIME_CHANGE_DELTA_FAR));
                    curr = Math.min(target, curr + delta);
                    if (curr != target)
                        curr %= 24_000;
                    world.setTime(curr);
                }
                if (curr == target && PlayerRaid.timeTaskIDs.containsKey(world.getEnvironment()))
                {
                    scheduler.cancelTask(timeTaskIDs.get(world.getEnvironment()));
                    PlayerRaid.timeTaskIDs.remove(world.getEnvironment());
                }
            }, 0, 1);
            timeTaskIDs.put(env, id);
        }
    }

    public void raidTick() {
        // Show boss bar to all players within range
        for (var p : Bukkit.getOnlinePlayers()) {
            if (WorldUtils.realDistance(p.getLocation(), this.center) <= BOSS_BAR_RANGE)
                p.showBossBar(bossBar);
            else
                p.hideBossBar(bossBar);
        }

        WaveData wave = this.currWave();

        // Warmup phase
        if (this.warmupTimer != 0) {
            this.warmupTimer = Math.max(0, this.warmupTimer - RAID_TICK_DELAY);

            // Progress bar stuff
            float warmupProgress = (float)this.warmupTimer / (float)this.warmupTimerMax;
            this.bossBar.progress(warmupProgress);
            this.updateBossBarTitle(this.waveIndex, true, (int)Math.ceil(this.warmupTimer / 20.0));

            // Start raid phase if warmup has ended
            if (this.warmupTimer == 0)
                executeNextWave();

            // Play effect every once in a while
            else if (((this.warmupTimerMax - this.warmupTimer) / RAID_TICK_DELAY) % 10 == 0)
                playGlobalSoundToPlayers(SOUND_WARMUP_TICK, 0.35f, 0.85f + warmupProgress * 0.25f);
        }
        // Raid phase
        else {
            this.ticksIntoWave += RAID_TICK_DELAY;

            // Check status of remaining raiders
            List<UUID> removed = new ArrayList<UUID>();
            for (var uuid : this.livingRaiders) {
                Entity entity = this.center.getWorld().getEntity(uuid);
                if (entity == null || entity.isDead())
                    removed.add(uuid);
            }
            boolean somethingDied = !removed.isEmpty();
            this.livingRaiders.removeAll(removed);

            // Do a little sound effect if something died
            if (somethingDied)
                playGlobalSoundToPlayers(SOUND_RAIDBOT_DIE, 0.4f, random.nextFloat(0.725f, 1.275f));
            
            // Maybe spawn new bots
            // (we're assuming they're sorted. which they are)
            while (!this.botsToSpawn.isEmpty() &&
                this.ticksIntoWave >= this.botsToSpawn.get(0).spawnTime)
            {
                this.spawnBot(this.botsToSpawn.get(0));
                this.botsToSpawn.remove(0);
            }

            // Progress bar update
            int botsNotYetKilled = this.livingRaiders.size()
                + this.botsWaitingToBeSpawned
                + this.botsToSpawn.size();
            this.bossBar.progress(MathUtils.clamp((float)(botsNotYetKilled) / wave.botCount, 0.0f, 1.0f));
            this.updateBossBarTitle(this.waveIndex, false, botsNotYetKilled);
            
            // Start next wave if all raiders have died (and no more are spawning)
            if (this.botsToSpawn.isEmpty() && this.livingRaiders.size() == 0)
                advanceWave();
        }

        wave = currWave();
        // Fireballs!
        if (wave != null && wave.fireballsPerSec > 0.0) {
            double floatingCount = wave.fireballsPerSec * (RAID_TICK_DELAY / 20.0);
            int count = (int)floatingCount;
            // round up or down, using fractional component as the change
            if (random.nextDouble() < (floatingCount - Math.floor(floatingCount)))
                count++;
            
            // Spawn some of them!!!!
            for (int i = 0; i < count; ++i) {
                World w = this.center.getWorld();
                // Randomize fireball XZ location around center
                double dx = MathUtils.clamp(random.nextGaussian(), -3.0, 3.0);
                double dz = MathUtils.clamp(random.nextGaussian(), -3.0, 3.0);
                Location loc = this.center.clone().add(
                    0.5 + dx * FIREBALL_RADIUS_STANDARD_DEV, 0.0, 0.5 + dz * FIREBALL_RADIUS_STANDARD_DEV);
                // Place it above the surface
                loc.setY(Math.max(
                    w.getHighestBlockYAt(loc),
                    w.getHighestBlockYAt(this.center))
                    + random.nextDouble(FIREBALL_SPAWN_HEIGHT_MIN, FIREBALL_SPAWN_HEIGHT_MAX));
                // Actually spawn it
                LargeFireball fireball = (LargeFireball)w.spawn(loc, LargeFireball.class);
                fireball.setAcceleration(new Vector(0.0, 0.0, 0.0));
                fireball.setAcceleration(new Vector(0.0, -FIREBALL_SPEED, 0.0));
                fireball.setIsIncendiary(true);
                fireball.setYield(1.25f);
            }
        }
    }

    protected void advanceWave() {
        if (++this.waveIndex < WAVE_COUNT)
            initiateWaveWarmup();
        else
            completeRaid();
    }

    protected void initiateWaveWarmup() {
        // Reset any leftover bots (that shouldn't be here, but whatever)
        botsToSpawn.clear();

        var wave = this.currWave();
        // Reset warmup timer
        this.warmupTimer = wave.warmupTime;
        this.warmupTimerMax = this.warmupTimer;
        // Change the time of day
        changeTargetTime(wave.timeOfDay);
        // Change progress bar
        this.bossBar.progress(0.0f);
        this.bossBar.color(wave.bossBarColor);
        this.bossBar.name(this.bossBar.name().color(wave.bossTextColor));
        // Change weather maybe
        World w = this.center.getWorld();
        switch (wave.weather) {
            case Clear:
                w.setThundering(false);
                w.setStorm(false);
                w.setClearWeatherDuration(WEATHER_TIME);
                break;
            case Rain:
                w.setThundering(false);
                w.setStorm(true);
                w.setWeatherDuration(WEATHER_TIME);
                break;
            case Storm:
                w.setThundering(true);
                w.setStorm(true);
                w.setWeatherDuration(WEATHER_TIME);
                break;
        }
        // Play a sound effect
        if (this.waveIndex == 0)
            playGlobalSoundToPlayers(SOUND_RAID_START, 1.35f, 0.8f);
        else
            playGlobalSoundToPlayers(SOUND_WARMUP_START, 1.2f, 1.0f);
    }

    protected void executeNextWave() {
        // Reset/change some minor stuff
        this.ticksIntoWave = 0;
        this.bossBar.progress(0.0f);

        var wave = this.currWave();

        // Sound queue!
        playGlobalSoundToPlayers(SOUND_WAVE_START, 1.5f, 1.0f);

        // Make a cute little data structure to make panache distribution about equal
        var panacheQueue = new PriorityQueue<Entry<Panache, Integer>>(Terminator.PANACHES.length, new PanacheComparator());
        List<Panache> randomized = new ArrayList<Panache>(Terminator.PANACHES.length);
        for (int i = 0; i < Terminator.PANACHES.length; ++i)
            if (!Terminator.PANACHES[i].equals(Panache.Normal))
                randomized.add(Terminator.PANACHES[i]);
        Collections.shuffle(randomized);
        for (int i = 0; i < randomized.size(); ++i)
            panacheQueue.add(entry(randomized.get(i), 0));

        // Calculate when and where the bots are going to spawn
        this.botsWaitingToBeSpawned = 0;
        botsToSpawn.clear();
        for (int i = 0; i < wave.botCount; ++i) {
            double factor = i / (double)(wave.botCount - 1);
            double factorCyclic = i / (double)wave.botCount;
            double factorDefaultHalf = wave.botCount == 0 ? 0.5 : factor;
            var pEntry = panacheQueue.remove();
            panacheQueue.offer(entry(pEntry.getKey(), pEntry.getValue() + 1));
            botsToSpawn.add(new RaidBotSpawningData(
                Math.round(wave.minBotLevel + (float)factorDefaultHalf * (wave.maxBotLevel - wave.minBotLevel)),
                pEntry.getKey(),
                wave.finalRound ? FINAL_ROUND_NAMES[i % FINAL_ROUND_NAMES.length] : null,
                this.angleOffset
                    + (wave.finalRound ? factorCyclic * 2.0 * Math.PI : wave.angle
                    + Math.toRadians(random.nextDouble(-SPAWN_ANGLE_RANDOMIZATION, SPAWN_ANGLE_RANDOMIZATION))),
                wave.approxRadius,
                Math.round((float)factor * wave.spawningTime),
                wave.finalRound,
                wave.statSpecs
            ));
        }
    }

    protected void updateBossBarTitle(int waveIndex, boolean isWarmup, int data) {
        this.bossBar.name(getBossBarComponent(waveIndex, isWarmup, data));
    }
    protected Component getBossBarComponent(int waveIndex, boolean isWarmup, int data) {
        return Component.text(String.format(
                isWarmup ? "Wave %d in %d..." : "Wave %d | %d Players Remain",
                waveIndex + 1, data))
            .style(Style.style(TextDecoration.BOLD))
            .color(WAVES.get(waveIndex).bossTextColor);
    }

    public boolean isBotPartOfRaid(UUID uuid) {
        return this.livingRaiders.contains(uuid);
    }

    protected void spawnBot(RaidBotSpawningData data) {
        // First, asynchronously get the skin of the bot
        ++this.botsWaitingToBeSpawned;
        if (data.specifiedName == null)
            data.specifiedName = TerminatorPlusPlus.getInstance().generateNewNamePair();
        scheduler.runTaskAsynchronously(plugin, () -> {
            data.specifiedName.getOrGenerateTextures();

            // Then do the rest of it synchronously
            scheduler.runTask(plugin, () -> {
                // Can only get the location now (world might change between then and now)
                double angleDiff = Math.toRadians(2.0);
                Location loc = WorldUtils.getRandomBlockAboveGround(this.center,
                    data.approxRadius * 0.9, data.approxRadius * 1.1,
                    SearchBlockMode.MoveMode(),
                    data.angleoffset - angleDiff, data.angleoffset + angleDiff);
                // also just make sure it's the top of the world
                // (might not make sense in some schenarios, but for the season it's good)
                if (!loc.getWorld().getEnvironment().equals(Environment.NETHER)) {
                    // max() should be unecessary but I'm paranoid.
                    loc.setY(Math.max(loc.getY(), loc.getWorld().getHighestBlockYAt(loc)));
                }

                // todo: maybe specify panache?
                var addedBots = this.botManager.createBots(loc, data.specifiedName, 1,
                    data.skillPoints, Temperment.Aggressive, data.panache, true, data.statSpecs);

                for (var bot : addedBots) {
                    // Because it's synchronous this shouldn't cause any concurrency issues(?)
                    this.livingRaiders.add(bot.getBukkitEntity().getUniqueId());
                    // Give it haste just so it doesn't get stuck underground as often.
                    // it's real annoying when that happens
                    bot.getBukkitEntity().addPotionEffect(
                        new PotionEffect(PotionEffectType.HASTE, 36000, 0, true, false, false));
                    // (also do this to hopefully stop them)
                    bot.setExtraDigPrevention(true);
                    // We have to set this here, so the bot knows that it is part of a raid when
                    // setting its extra panache (right now this is only for invisibility, but whatever)
                    // (it's a pretty lame hack but I gotta do it)
                    bot.setBotPanacheOrRandomize(data.panache, data.skillPoints);
                    // Also make them less talkative
                    bot.setBaseTalkativeness(bot.getBaseTalkativeness() * BOT_TALKATIVENESS_FACTOR);
                }

                // THUNDERBOLTS AND LIGHTNING
                if (data.doLightingEffect)
                    loc.getWorld().strikeLightningEffect(loc);

                --this.botsWaitingToBeSpawned;

                // Some debug stuff
                if (TerminatorPlusPlus.isDebugVerbosity(1))
                    Bukkit.broadcast(Component.text("Raid bot \"")
                        .append(Component.text(data.specifiedName.getDisplayName()).color(TextColor.color(0x6FF778)))
                        .append(Component.text("\": "))
                        .append(Component.text(data.panache == null ? "null" : data.panache.name()).color(TextColor.color(0xFCF341)))
                        .append(Component.text(" ("))
                        .append(Component.text("skill points: " + data.skillPoints).color(TextColor.color(0xFCF341)))
                        .append(Component.text(") spawned at location "))
                        .append(Component.text("(" +
                            String.format("%.1f", loc.x()) + ", " +
                            String.format("%.1f", loc.y()) + ", " +
                            String.format("%.1f", loc.z()) + ")").color(TextColor.color(0x6FF778))));
            });
        });
    }

    public int getLivingRaiderCount() {
        return this.livingRaiders.size();
    }
    public boolean makeRaidBotsGlow(int duration) {
        var effect = new PotionEffect(PotionEffectType.GLOWING, duration, 0, true, false, false);
        boolean appliedAnything = false;
        for (var uuid : this.livingRaiders) {
            var e = center.getWorld().getEntity(uuid);
            if (e == null || !(e instanceof LivingEntity le))
                continue;
            le.addPotionEffect(effect);
            appliedAnything = true;
        }
        return appliedAnything;
    }

    public void completeRaid() {
        // Sweet (sweet) victory
        playGlobalSoundToPlayers(SOUND_RAID_END, 1.1f, 1.0f);

        // Set the weather to clear for a while
        World w = this.center.getWorld();
        w.setClearWeatherDuration(WEATHER_TIME);
        w.setStorm(false);

        // You beat it! yay!
        this.natSpawner.getProgression().passMilestone(Milestone.RaidCompleted);

        // Deal with anything that hasn't been
        clearAndFlush();
    }

    public void clearAndFlush() {
        // Calc if this is the last one
        int raidsInWorld = 0;
        var raids = this.natSpawner.getOngoingRaids();
        for (var raid : raids)
            if (raid.center.getWorld().getEnvironment().equals(this.center.getWorld().getEnvironment()))
                ++raidsInWorld;
        boolean lastRaid = raids.size() <= 1;
        boolean lastRaidInWorld = raidsInWorld <= 1;

        // Clear scheduled tasks
        if (taskID != -1)
            scheduler.cancelTask(taskID);
        // Remove associated bots
        for (var uuid : livingRaiders)
            Bukkit.getEntity(uuid).remove();
        // Remove progress bar
        for (var p : Bukkit.getOnlinePlayers())
            p.hideBossBar(bossBar);
        // Resume natural spawning
        // (special milestone makes them not spawn, but just don't have it paused anymore)
        if (lastRaid)
            this.natSpawner.setNatSpawningPaused(false);
        // Put time back to "normal"
        if (lastRaidInWorld) {
            World w = this.center.getWorld();
            w.setGameRule(GameRule.DO_MOB_SPAWNING, true);
            w.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
            changeTargetTime(23250L);
        }
    }
}
