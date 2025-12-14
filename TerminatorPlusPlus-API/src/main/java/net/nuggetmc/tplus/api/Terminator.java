package net.nuggetmc.tplus.api;

import com.mojang.authlib.GameProfile;
import net.nuggetmc.tplus.api.agent.legacyagent.ai.NeuralNetwork;
import net.nuggetmc.tplus.api.goals.Goal;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlot;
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

    String getBotName();

    int getBotLevel(); // gets the difficulty level of the bot

    Personality getBotPersonality();
    boolean isBotOfPersonality(Personality p);

    int getEntityId();

    GameProfile getGameProfile();

    LivingEntity getBukkitEntity();

    NeuralNetwork getNeuralNetwork();

    void setNeuralNetwork(NeuralNetwork neuralNetwork);

    boolean hasNeuralNetwork();

    Goal getGoal();

    Location getLocation();

    double getReach();

    // Tools/weapon stuff!
    void initTools(int baseToolLevel);
    ItemStack getWeapon();
    ItemStack getSword();
    ItemStack getPickaxe();
    ItemStack getAxe();
    ItemStack getShovel();
    ItemStack getHoe();
    List<ItemStack> getAllTools();

    // Armor stuff
    void initArmor(int baseArmorLevel);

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
    byte getBlockDelay();
    byte getWaterBucketDelay();
    byte getJumpDelay();

    // Floating point outputs
    double getSpeedFactor(double distance);
    double getMaxAtypicalMovementSpeed(); // fucked up name but means capping any movement that isn't through move() or swim()
    double getJumpSpeed();

    // Random chances (these have built in delays)
    boolean calcCanWaterBucket(); // this one is done in LegacyAgent, so the tick check has to be done here
    boolean calcCanJump();
    boolean calcCanPlaceBlock();

    // Other personality/context-based things
    Material getBuildingBlock();
    ItemStack getFunnyItem();

    // ~ End of that section ~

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

    void setBotLevel(int level);

    void setBotPersonality(Personality p);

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

    void changeVel(Vector velocity);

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

    void setItem(ItemStack item, EquipmentSlot slot);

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
