package net.nuggetmc.tplus.api;

import com.mojang.authlib.GameProfile;
import net.nuggetmc.tplus.api.goals.Goal;
import net.nuggetmc.tplus.api.talking.BotChatPrompt;
import net.nuggetmc.tplus.api.utils.WeightedList;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.UUID;

public interface Terminator {
    public enum Personality {
        Normal,
        Mellow,
        Aggressive,
        Pyromaniac,
        Fearful,
    }
    public static final Personality[] PERSONALITIES = Personality.values();
    public static Personality getNamedPersonalityOrNull(String name) {
        if (name == null)
            return null;

        String lowerCaseName = name.toLowerCase().trim();
        for (int i = 0; i < PERSONALITIES.length; ++i)
            if (PERSONALITIES[i].name().toLowerCase().equals(lowerCaseName))
                return PERSONALITIES[i];

        return null;
    }
    public static Personality getNamedPersonalityOrRandomNonWeighted(String name) {
        Personality p = getNamedPersonalityOrNull(name);
        if (name != null)
            return p;
        return getRandomPersonalityNonWeighted();
    }
    public static Personality getRandomPersonalityNonWeighted() {
        return PERSONALITIES[(int)(Math.random() * PERSONALITIES.length)];
    }
    public static Personality getNamedPersonalityOrRandom(String name, int skillPoints) {
        Personality p = getNamedPersonalityOrNull(name);
        if (name != null)
            return p;
        return getRandomPersonality(skillPoints);
    }
    public static final int APPROXIMATE_MAX_LEVEL = 50; // I will NOT remember to update this.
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
    public static Personality getRandomPersonality(int skillPoints) {
        // Clamp & remap skill points in case the caller is devious or dubious
        double t = Math.clamp(skillPoints / APPROXIMATE_MAX_LEVEL, 0.0, 1.0);

        // Randomize all the stuff with weights dependent on the skill level
        WeightedList<Personality> list = new WeightedList<Personality>(PERSONALITIES.length);
        list.addValue(Personality.Normal, 1000);
        list.addValue(Personality.Aggressive, areaUnderTri(-0.2, 0.9, 100.0, t, 1150));
        list.addValue(Personality.Pyromaniac, areaUnderTri(-0.75, 0.875, 100.0, t, 1150));
        list.addValue(Personality.Fearful, areaUnderTri(-0.1, 0.1, 0.5, t, 800));
        list.addValue(Personality.Mellow, areaUnderTri(-0.2, 0.075, 0.7, t, 1100));
        return list.getRandom();
    }

    String getBotName();

    Personality getBotPersonality();
    boolean isBotOfPersonality(Personality p);
    void setBotPersonalityOrRandomize(Personality p, int skillPoints);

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

    boolean randomlyDropItem(Material item, int maxStackSize, double chance);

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
    int getAttackDelay();
    void setAttackDelay(double multiplier);
    void setAttackDelay(double multiplier, int extraTicks);
    int getAttackTicks();
    int getRangedAttackDelay();
    void setRangedAttackDelay();
    int getRangedAttackTicks();
    int getBlockDelay();
    void setBlockDelay();
    int getFallClutchDelay();
    void setFallClutchDelay();
    int getExtinguishSelfDelay();
    void setExtinguishSelfDelay();
    int getJumpDelay();
    void setJumpDelay();

    // Floating point outputs
    double getSpeedFactor(double distance);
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
    ItemStack getFunnyItem();
    float getBotAssociatedHue();

    // ~ End of that section ~

    // Chat message stuff
    boolean trySendChatMessage(BotChatPrompt topic, boolean alwaysSend);
    boolean trySendChatMessage(BotChatPrompt topic, double extraFailChance);
    double getTalkativeness();

    // function to apply to the Y values of vectors for when the bot is figuring out where to go
    // (for dep-prioritizing vertical movement when tracking something far away)
    double transformMoveY(double baseY);

    boolean calcLineOfSight(Object entity); // this has to be done genericly due to type conflicts or something

    void setGoal(Goal goal);

    // have the bot's personality decide a new goal on its own
    // (mostly context-independent)    
    void selfSetNewGoal(boolean firstGoal);

    void setAttackGoal(); // set the goal to its default attack mode
    void setAttackGoal(UUID specifiedTarget);

    boolean isGoalInvolvedWithEntity();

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
        boolean attemptAltAttack(LivingEntity target);
    }
    public AltAttack getAltAttackFunc();
    public static enum RangedAttackType {
        Crossbow,
        Trident,
        SplashPotion,
        LingeringPotion,
        WindCharge,
        Egg,
        Snowball,
    }
    boolean tryFishBucketAttack(Location targetLoc, EntityType fishType);
    boolean trySpawnEggAttack(Location targetLoc, EntityType entityType);
    boolean tryInitiateRangedAttack(LivingEntity target, RangedAttackType type);
    boolean tryInitiateRangedAttack(LivingEntity target, RangedAttackType type, Object extraData);

    // Placing/modifying blocks or the world
    boolean attemptBlockPlace(Location loc, Material type, boolean down);
    boolean attemptPlaceWater(boolean isClutch, Location loc, boolean force);
    boolean attemptPlaceLiquid(boolean isClutch, Location loc, boolean force, boolean isLava);
    boolean attemptIgniteBlock(Location loc);
    Entity attemptFishBucket(Location loc, EntityType fishType);
    Entity attemptSpawnEgg(Location loc, EntityType entityType);

    // Consumption
    boolean tryStartDrinkingPotion(PotionType visualType, PotionEffectType effectType, int duration, int amplifier);
    boolean tryStartEatingFood(Material type);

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
