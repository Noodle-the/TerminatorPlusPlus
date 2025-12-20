package net.bonushc.tplusplus.api.goals;

import java.util.Random;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.utils.WorldUtils;

public class FollowGoal extends Goal {
    private static final double NEARBY_DIST_MIN = 3.0;
    private static final double NEARBY_DIST_MAX = 20.0;
    private static final double BASE_STARE_DIST_MIN = 3.5;
    private static final double BASE_STARE_DIST_MAX = 15.0;
    private static final double STARE_DIST_RANDOMIZATION = 2.5;
    private static final double STARE_DIST_RANDOMIZATION_PERIOD_MIN = 4.5;
    private static final double STARE_DIST_RANDOMIZATION_PERIOD_MAX = 8.5;
    private static final int WANDER_TICKS_MIN = 180;
    private static final int WANDER_TICKS_MAX = 530;
    private static final int STARE_TICKS_MIN = 70;
    private static final int STARE_TICKS_MAX = 300;
    private static final int NONMENACE_TICKS_MIN = 100;
    private static final int NONMENACE_TICKS_MAX = 475;
    private static final int MENACE_TICKS_MIN = 7;
    private static final int MENACE_TICKS_MAX = 200;

    private int boredomTicks;
    private final Terminator bot;
    private final UUID target;
    private Location targetLoc;
    private final double stareDist;
    private final double stareDistPeriod;
    private int boredomStareTreshold;
    private int boredomWanderTreshold;
    /**
     * Whether it can scare the player by pulling out a weapon or not.
     * It's all play though!
    */
    private boolean canMenace;
    private int boredomMenaceTreshold;
    private int boredomUnmenaceTreshold;
    
    public FollowGoal(int boredomTicks, Terminator bot, Entity target, boolean canMenace)
    {
        this(boredomTicks, bot, target.getUniqueId(), canMenace);
    }
    
    public FollowGoal(int boredomTicks, Terminator bot, UUID target, boolean canMenace) {
        this.boredomTicks = boredomTicks;
        this.bot = bot;
        this.target = target;
        this.canMenace = canMenace;
        this.targetLoc = generateWanderLoc();

        Random rand = new Random();
        this.stareDist = rand.nextDouble(BASE_STARE_DIST_MIN, BASE_STARE_DIST_MAX);
        this.stareDistPeriod = rand.nextDouble(STARE_DIST_RANDOMIZATION_PERIOD_MIN, STARE_DIST_RANDOMIZATION_PERIOD_MAX);
        generateNewBoredomThresholds(boredomTicks);
        generateNewMenaceThresholds(boredomTicks);

        // When you reach the randomized spot, just make a new one centered around its new location
        // also update the max boredom timer
        this.setCompletionGoalGenerator(() -> {
            // regenerate target location
            this.targetLoc = generateWanderLoc();
            // update max boredom
            this.boredomTicks = this.bot.getBoredomDelay();
            // funny little trick I pull right here
            return this;
        });
    }

    private Location generateWanderLoc() {
        Entity e = Bukkit.getEntity(target);
        return e == null 
            ? null
            : WorldUtils.getRandomBlockAboveGround(e.getLocation(),
            NEARBY_DIST_MIN, NEARBY_DIST_MAX, WorldUtils.SearchBlockMode.MoveMode());
    }

    /**
     * True: staring at the target and keeping a certain distance, because it's creepy as hell
     * False: just wandering to places around the target
     */
    private boolean isStaring() {
        int timer = this.bot.getBoredomDelay();
        // If past second calculated thresholds, generate new ones
        if (timer < this.boredomWanderTreshold)
            generateNewBoredomThresholds(timer);

        // Then we only need to check the top threshold
        return timer <= this.boredomStareTreshold;
    }

    private void generateNewBoredomThresholds(int currBoredomTimer) {
        Random rand = new Random();
        this.boredomStareTreshold = Math.max(0, currBoredomTimer - rand.nextInt(WANDER_TICKS_MIN, WANDER_TICKS_MAX));
        this.boredomWanderTreshold = Math.max(0, this.boredomStareTreshold - rand.nextInt(STARE_TICKS_MIN, STARE_TICKS_MAX));
    }

    private boolean isMenacing() {
        int timer = this.bot.getBoredomDelay();
        // If past second calculated thresholds, generate new ones
        if (timer < this.boredomUnmenaceTreshold)
            generateNewMenaceThresholds(timer);

        // Then we only need to check the top threshold
        return timer <= this.boredomMenaceTreshold;
    }

    private void generateNewMenaceThresholds(int currBoredomTimer) {
        Random rand = new Random();
        this.boredomMenaceTreshold = Math.max(0, currBoredomTimer - rand.nextInt(NONMENACE_TICKS_MIN, NONMENACE_TICKS_MAX));
        this.boredomUnmenaceTreshold = Math.max(0, this.boredomMenaceTreshold - rand.nextInt(MENACE_TICKS_MIN, MENACE_TICKS_MAX));
    }

    @Override
    public String getName() {
        return "Follow";
    }

    @Override
    public EndGoal getEndGoal() {
        return isStaring()
            ? EndGoal.None
            : EndGoal.Move;
    }

    @Override
    public boolean isAngry() {
        return isMenacing(); // so psyche you out even more
    }

    public UUID getFollowingTarget() {
        return target;
    }

    @Override
    public UUID getOverridingUUID() {
        return isStaring()
            ? target
            : null;
    }

    @Override
    public double getOffsetRadius() {
        return isStaring()
            ? Math.max(1.5,
                stareDist + Math.sin(this.bot.getAliveTicks() * 0.05 / this.stareDistPeriod) * STARE_DIST_RANDOMIZATION)
            : 1.5;
    }

    @Override
    public int getBaseBoredomTicks() {
        return boredomTicks;
    }

    @Override
    public ItemStack getDisplayItem() {
        return canMenace && isMenacing()
            ? this.bot.getBaseWeapon()
            : null;
    }

    // ~ Misc data for various ~
    @Override
    public Location getLocation() {
        return isStaring()
            ? null
            : targetLoc;
    }
}
