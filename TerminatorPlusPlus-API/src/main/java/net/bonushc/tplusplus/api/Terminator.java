package net.bonushc.tplusplus.api;

import com.mojang.authlib.GameProfile;

import net.bonushc.tplusplus.api.goals.FollowGoal;
import net.bonushc.tplusplus.api.goals.Goal;
import net.bonushc.tplusplus.api.talking.BotChatPrompt;
import net.bonushc.tplusplus.api.talking.BotChatPrompt.BotChatPersonality;
import net.bonushc.tplusplus.api.utils.WeightedList;
import net.kyori.adventure.text.format.TextColor;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import java.util.UUID;

import javax.annotation.Nonnull;

public interface Terminator {
    public static final int APPROXIMATE_MAX_LEVEL = 55; // I will NOT remember to update this.
    private static int areaUnderTri(double left, double mid, double right, double t, int peak) {
        // (Assumes everything is ordered and non-intersecting)
        // triangle has points at:
        // - (left, 0)
        // - (mid, peak)
        // - (right, 0)
        if (t <= left || t >= right)
            return 0;
        double p1 = t < mid ? left : right;
        // p2 is mid
        return (int)Math.round(peak * (t - p1) / (mid - p1));
    }
    public enum Temperment { // How often they fight, and what actions they prefer
        Normal,
        Mellow,
        Aggressive,
        Fearful,
    } // turns out it's spelt "temperament"? Why didn't anyone tell me.
    public static final Temperment[] TEMPERMENTS = Temperment.values();
    public static Temperment getNamedTempermentOrRandom(String name, int skillPoints) {
        Temperment p = getNamedTempermentOrNull(name);
        if (p != null)
            return p;
        return getRandomTemperment(skillPoints);
    }
    public static Temperment getNamedTempermentOrNull(String name) {
        if (name == null)
            return null;

        String lowerCaseName = name.toLowerCase().trim();
        for (int i = 0; i < TEMPERMENTS.length; ++i)
            if (TEMPERMENTS[i].name().toLowerCase().equals(lowerCaseName))
                return TEMPERMENTS[i];

        return null;
    }
    public static Temperment getRandomTemperment(int skillPoints) {
        // Clamp & remap skill points in case the caller is devious or dubious
        double t = Math.clamp(skillPoints / APPROXIMATE_MAX_LEVEL, 0.0, 1.0);

        // Randomize all the stuff with weights dependent on the skill level
        WeightedList<Temperment> list = new WeightedList<Temperment>(TEMPERMENTS.length);
        list.addValue(Temperment.Normal, 1000);
        list.addValue(Temperment.Mellow, areaUnderTri(-0.2, 0.075, 0.7, t, 1100));
        list.addValue(Temperment.Fearful, areaUnderTri(-0.1, 0.1, 0.5, t, 800));
        list.addValue(Temperment.Aggressive, areaUnderTri(-0.2, 0.9, 100.0, t, 1150));
        return list.getRandom();
    }
    // Helper used in a couple other places
    public static class PanacheComparator implements Comparator<Entry<Panache, Integer>> {
        @Override
        public int compare(Entry<Panache, Integer> e1, Entry<Panache, Integer> e2) {
            return e1.getValue().compareTo(e2.getValue());
        }
    }
    public enum Panache { // This mostly encapsulates "attack style", but some other things too
        Normal,
        Pyromaniac, // lights fires & places TNT
        Ranger, // lots of bows & throwables
        Angler, // fish themed stuff (trident, pufferfish, etc.)
        Alchemist, // potions (offensive and defensive)
        Summoner, // spawn eggs (almost called them "admin")
        // Stretch goals:
        // Kleptomaniac, // steals items from the ground, containers, and inventories(?)
        // Glutton, // eats a lot of things
        // Beastmaster, // has a pack of dogs, parrots on the shoulders, and maybe rides a steed?
    }
    public static final Panache[] PANACHES = Panache.values();
    public static Panache getNamedPanacheOrRandom(String name, int skillPoints) {
        Panache p = getNamedPanacheOrNull(name);
        if (p != null)
            return p;
        return getRandomPanache(skillPoints);
    }
    public static Panache getNamedPanacheOrNull(String name) {
        if (name == null)
            return null;

        String lowerCaseName = name.toLowerCase().trim();
        for (int i = 0; i < PANACHES.length; ++i)
            if (PANACHES[i].name().toLowerCase().equals(lowerCaseName))
                return PANACHES[i];

        return null;
    }
    public static Panache getRandomPanache(int skillPoints) {
        // Clamp & remap skill points in case the caller is devious or dubious
        // double t = Math.clamp(skillPoints / APPROXIMATE_MAX_LEVEL, 0.0, 1.0);
        // // Randomize all the stuff with weights dependent on the skill level
        // WeightedList<Panache> list = new WeightedList<Panache>(PANACHES.length);
        // list.addValue(Panache.Normal,       1000);
        // list.addValue(Panache.Pyromaniac,   areaUnderTri(-0.1, 0.9, 100.0, t, 1150));
        // list.addValue(Panache.Ranger,       areaUnderTri(-0.05, 0.35, 100.0, t, 1000));
        // list.addValue(Panache.Angler,       areaUnderTri(0.1, 0.5, 1.5, t, 875));
        // list.addValue(Panache.Apothecary,   areaUnderTri(0.15, 0.9, 100.0, t, 1000));
        // list.addValue(Panache.Summoner,     areaUnderTri(0.2, 0.75, 1.75, t, 900));
        // return list.getRandom();
        
        // Actually just randomize it flatly. They should all be somewhat common
        return PANACHES[Math.min(PANACHES.length - 1, (int)Math.floor(Math.random() * PANACHES.length))];
    }
    public enum PanacheExtra { // extra little stuff to add to its personality
        None,
        Invisible, // alchemist who doesn't wear armor and tries to always be invisible
    }
    public static final PanacheExtra[] PANACHE_EXTRAS = PanacheExtra.values();

    String getBotName();
    /** The name used for its skin and/or chat color */
    String getBotIdentifyingName();

    void setScriptedFirstBot(boolean val);
    boolean isScriptedFirstBot();
    void setExtraDigPrevention(boolean val);
    /**
     * Specifies which entity (player) it spawned on, because sometimes instead of despawning,
     * they spawn a same-level bot on that player again
     */
    void setSpawnedOnEntity(UUID uuid);
    public enum DespawnCause {
        TimedOut,
        Unloaded,
    }
    void despawnNaturally(DespawnCause cause);

    Temperment getBotTemperment();
    boolean isBotOfTemperment(Temperment t);
    void setBotTempermentOrRandomize(Temperment t, int skillPoints);
    Panache getBotPanache();
    boolean isBotOfPanache(Panache t);
    void setBotPanacheOrRandomize(Panache p, int skillPoints);
    boolean isBotOfPanacheExtra(PanacheExtra t);

    int getEntityId();

    GameProfile getGameProfile();

    LivingEntity getBukkitEntity();

    Goal getGoal();

    Location getLocation();

    // Tools/weapon stuff!
    ItemStack getBaseWeapon();
    ItemStack getSword();
    void setSword(ItemStack sword);
    ItemStack getPickaxe();
    void setPickaxe(ItemStack pickaxe);
    ItemStack getAxe();
    void setAxe(ItemStack axe);
    ItemStack getShovel();
    void setShovel(ItemStack shovel);
    ItemStack getHoe();
    void setHoe(ItemStack hoe);
    List<ItemStack> getAllTools();

    boolean randomlyDropItem(Material item, int stackSize, double chance);

    boolean randomlyDropItem(ItemStack item, double chance);

    BoundingBox getBotBoundingBox();

    boolean isBotAlive(); //Has to be named like this because paper re-obfuscates it

    float getBotHealth();

    float getBotMaxHealth();

    boolean isBotOnFire();

    boolean isFalling();

    boolean isBotBlocking();

    void block(int length, int cooldown);

    boolean isBotInWater();

    boolean isBotOnGround();

    List<Block> getStandingOn();

    boolean areHandsOccupied();

    // ~ Custom variables based on personality and bot's difficulty level ~
    
    // Tick delays
    int getAttackDelay(double weaponDamage);
    void setAttackDelay(double weaponDamage, double multiplier);
    void setAttackDelay(double weaponDamage, double multiplier, int extraTicks);
    int getAttackTicks();
    int getRangedAttackDelay();
    int getNonRangedAltAttackDelay();
    int getBlockDelay();
    void setBlockDelay();
    int getFallClutchDelay();
    void setFallClutchDelay();
    int getExtinguishSelfDelay();
    void setExtinguishSelfDelay();
    int getJumpDelay();
    void setJumpDelay();
    void setPearlDelay();
    void setPearlDelay(double multiplier);

    // Floating point outputs
    double getSpeedFactor(double distance, boolean isSwimming);
    double getMaxAtypicalMovementSpeed(); // fucked up name but means capping any movement that isn't through move() or swim()
    double getJumpSpeed();
    double getReach();
    double getScaredDistance();
    double getPyromaniacLavaBucketChance();

    // Random chances (these have built in delays)
    boolean calcCanFallClutch();
    boolean calcCanFallClutch(boolean prettyPlease);
    boolean calcCanExtinguishSelf();
    boolean calcCanExtinguishSelf(boolean prettyPlease);
    boolean calcCanJump(double distFromTarget);
    boolean calcCanPlaceBlock(boolean emergency);
    boolean calcCanPlaceBlock();

    // Other personality/context-based things
    Material getBuildingBlock();
    Material getSillyBuildingBlock();
    Material getFoodItem();
    ItemStack getPanacheItem();
    ItemStack getFunnyItem();
    ItemStack getChestItem();
    TextColor getChatMessageColor();
    /** Doesn't effect gameplay, just something for chat/flavor */
    boolean isAngryAtPlayer();

    // ~ End of that section ~

    // Chat message stuff
    /** @return whether it passes initial checks */
    boolean tryRespondToBotConversation(Terminator other, int maxDepth);
    /**
     * @param message please make this all lowercase, k thanks
     * @return whether it passes initial checks
     * */
    boolean tryRespondToPlayerConversation(Player other, String message);
    boolean trySendKillTargetChatMessage(Entity entity, boolean direct);
    boolean trySendChatMessage(BotChatPrompt topic, boolean alwaysSend);
    boolean trySendChatMessage(BotChatPrompt topic, double extraFailChance);
    public static final double TALKATIVENESS_MIN = 0.25;
    public static final double TALKATIVENESS_MAX = 0.60;
    void setBaseTalkativeness(double val);
    double getBaseTalkativeness();
    double getEffectiveTalkativeness();
    BotChatPersonality getChatPersonality();

    // function to apply to the Y values of vectors for when the bot is figuring out where to go
    // (for dep-prioritizing vertical movement when tracking something far away)
    double transformMoveY(double baseY, double horizDist);

    void setGoal(Goal goal);

    // have the bot's personality/state decide a new goal on its own
    // (mostly context-independent)    
    void selfSetNewGoal();

    FollowGoal tryCreateFollowGoal(boolean canMenace);
    FollowGoal createFollowGoal(@NotNull UUID target, boolean canMenace);
    boolean trySetFollowGoal(boolean canMenace);
    void setFollowGoal(@NotNull UUID target, boolean canMenace);

    /** Set the goal to its default attack mode */
    void setAttackGoal();
    void setAttackGoal(UUID specifiedTarget, boolean targetIsPlayer);

    boolean isGoalInvolvedWithEntity();
    boolean isGoalToAttackEntity();
    
    UUID getLastTickTarget();
    void setLastTickTarget(UUID target);

    /** 1.0 is max level of detail, 0.0 is lowest */
    double getLODFactor();
    boolean isMaxLOD();
    boolean isMinLOD();
    /** in seconds */
    double getTimeSpentAtLowestLOD();
    /** in seconds */
    double getDespawnTime();

    int getBoredomDelay();

    void setBoredomDelay(int boredomTicks);

    void trackNewTickLocation(Location loc);

    double getCurrentCumulativeSpeed(int collectiveTickCount);

    // Debug armor stand stuff
    void updateDebugVerbosity(int newVerbosity);
    void tryUpdateDebugTargetPos(Location loc);
    void trySetDebugTargetPosVisibility(boolean visible);

    void setBotPitch(float pitch);

    default void setBotXRot(float pitch) {
        setBotPitch(pitch);
    }

    void setVelButOnlyIfOnGround(Vector velocity);
    void jump(double distFromTarget);

    void walk(Vector velocity);

    void look(BlockFace face);

    void faceLocation(Location location);

    // Combat
    boolean attack(Entity target);
    public static interface AltAttack {
        boolean attemptAltAttack(@Nonnull LivingEntity target);
    }
    public AltAttack getAltAttackFunc();
    public static enum RangedAttackType {
        Bow,
        Crossbow,
        FireworkCrossbow,
        Trident,
        SplashPotion,
        LingeringPotion,
        WindCharge,
        Egg,
        Snowball,
    }
    boolean tryFishBucketAttack(Location targetLoc, EntityType fishType);
    boolean trySpawnEggAttack(Location targetLoc, EntityType entityType);
    boolean tryTNTAttack(Location targetLoc);
    boolean tryInitiateRangedAttack(LivingEntity target, RangedAttackType type);
    boolean tryInitiateRangedAttack(LivingEntity target, RangedAttackType type, Object extraData);

    // Placing/modifying blocks or the world
    boolean attemptPlaceBlock(Location loc, Material type, boolean down);
    boolean attemptPlaceBlock(Location loc, Material type, boolean down, boolean force);
    public static final double POPULATE_PLACED_CONTAINER_CHANCE = 0.625;
    /** how far away every player has to be in order to populate a placed thing */
    public static final double POPULATE_PLACED_CONTAINER_DIST = 6.0;
    boolean attemptPutFlavorItemsInBlockInv(Block b, int maxStacks, boolean randomSlots);
    boolean attemptPlaceWater(boolean isClutch, Location loc, boolean force);
    boolean attemptPlaceLiquid(boolean isClutch, Location loc, boolean force, boolean isLava);
    boolean attemptIgniteBlock(Location loc, boolean force);
    Entity attemptFishBucket(Location loc, EntityType fishType);
    Entity attemptSpawnEgg(Location loc, EntityType entityType);
    // Dunno where else to put this one
    boolean attemptPearlTo(Location loc);

    // Consumption
    boolean tryStartDrinkingPotion(PotionType type);
    boolean tryStartDrinkingPotion(PotionType visualType, PotionEffectType effectType, int duration, int amplifier);
    boolean tryStartEatingFood(Material type);

    // Animation stuff
    void punch();
    void swim();
    void sneak();
    void stand();

    void addFriction(double factor);

    void removeVisually();
    void removeBot();

    int getKills();
    void incrementKills();

    void setItem(ItemStack item);
    void setItem(ItemStack item, org.bukkit.inventory.EquipmentSlot slot);
    void setItemOffhand(ItemStack item);
    void setDefaultItem(ItemStack item);

    Vector getVelocity();
    void setVelocity(Vector velocity);
    void addVelocity(Vector velocity);

    int getAliveTicks();
    int getNoFallTicks();

    boolean tickDelay(int ticks);
    int tickOffset(int ticks);

    void renderBot(Object packetListener, boolean login);

    UUID getTargetPlayer();
    void setTargetPlayer(UUID target);

    boolean isInPlayerList();

    World.Environment getDimension();

    void setShield(boolean b);
}
