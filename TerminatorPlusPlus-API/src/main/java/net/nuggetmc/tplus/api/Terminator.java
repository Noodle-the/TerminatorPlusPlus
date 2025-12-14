package net.nuggetmc.tplus.api;

import com.mojang.authlib.GameProfile;
import net.nuggetmc.tplus.api.agent.legacyagent.ai.NeuralNetwork;
import net.nuggetmc.tplus.api.goals.Goal;
import net.nuggetmc.tplus.api.talking.BotChatPrompt;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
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
    public static Personality getNamedPersonalityOrRandom(String name) {
        Personality p = getNamedPersonalityOrNull(name);
        if (name != null)
            return p;
        return getRandomPersonality();
    }
    public static Personality getRandomPersonality() {
        return PERSONALITIES[(int)(Math.random() * PERSONALITIES.length)];
    }

    String getBotName();

    Personality getBotPersonality();
    boolean isBotOfPersonality(Personality p);
    void setBotPersonalityOrRandomize(Personality p);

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

    // ~ Custom variables based on personality and bot's difficulty level ~
    
    // Tick delays
    byte getAttackDelay();
    void setAttackDelay(double multiplier);
    byte getBlockDelay();
    byte getWaterBucketDelay();
    byte getJumpDelay();

    // Floating point outputs
    double getSpeedFactor(double distance);
    double getMaxAtypicalMovementSpeed(); // fucked up name but means capping any movement that isn't through move() or swim()
    double getJumpSpeed();
    double getReach();
    double getScaredDistance();
    double getPyromaniacLavaBucketChance();

    // Random chances (these have built in delays)
    boolean calcCanWaterBucket();
    boolean calcCanWaterBucket(boolean prettyPlease);
    boolean calcCanJump();
    boolean calcCanPlaceBlock(boolean emergency);
    boolean calcCanPlaceBlock();

    // Other personality/context-based things
    Material getBuildingBlock();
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

    void jump();

    void walk(Vector velocity);

    void look(BlockFace face);

    void faceLocation(Location location);

    boolean attack(Entity target);

    void attemptBlockPlace(Location loc, Material type, boolean down);

    void attemptIgniteBlock(Location loc);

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

    Vector getOffset();

    Vector getVelocity();

    void setVelocity(Vector velocity);

    void addVelocity(Vector velocity);

    int getAliveTicks();

    int getNoFallTicks();

    boolean tickDelay(int ticks);

    void renderBot(Object packetListener, boolean login);

    UUID getTargetPlayer();

    void setTargetPlayer(UUID target);

    boolean isInPlayerList();

    World.Environment getDimension();

    void setShield(boolean b);
}
