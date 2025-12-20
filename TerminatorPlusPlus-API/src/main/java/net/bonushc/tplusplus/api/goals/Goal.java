package net.bonushc.tplusplus.api.goals;

import java.util.UUID;
import java.util.function.Supplier;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import net.bonushc.tplusplus.api.agent.legacyagent.EnumTargetGoal;

// Basically describes a state for the bot to be in
// breaks down goals like "chasing target", "wandering",
// or "placing block" or whatever
public abstract class Goal {
    // What decides when the bot naturally ends its 
    public enum EndGoal {
        Attack, // attack the target entity
        Place, // place a block at the given location
        Burn, // burn the given block
        Move, // just get close to the location/target
        None, // this is dangerous, and the goal ending at all relies on boredom ticks being set properly
    }

    public abstract String getName();

    public abstract EndGoal getEndGoal();

    /** Whether the goal currently involves being (or acting) violent/mad, for chatting/flavor functions */
    public abstract boolean isAngryAtPlayer();

    /** @return may be null if it isn't using opting for entity auto-targetting */
    public EnumTargetGoal getTargetType() { return null; }

    public UUID getOverridingUUID() { return null; }

    /** @return if it's trying to go towards or away from the target location */
    public boolean isGoingTowards() { return true; }

    /**
     * Whether going to a place next to the target, or if it'll go to the target directly
     * 0 is right up next to it, larger number is further away
     */
    public abstract double getOffsetRadius();

    /**
     * base ticks for the bot to become bored and fuck off to do something else
     * -1 is disable, otherwise may be edited b/c of bot state
     */
    public abstract int getBaseBoredomTicks();

    /** the item (or nothing) that is put in its hand when it has the goal */
    public ItemStack getDisplayItem() { return null; }

    // For queueing up multiple goals. Probably a better way to do this, but whatever
    private Supplier<Goal> goalGenerator = null;
    public final void setCompletionGoalGenerator(Supplier<Goal> generator) {
        goalGenerator = generator;
    }
    /** @return A goal to be queued up after this one is completed (if it is) */
    public final Goal generateCompletionGoal() { return goalGenerator == null ? null : goalGenerator.get(); }

    // ~ Misc data for various use cases ~
    public Material getBlockData() { return null; }
    public Location getLocation() { return null; }
    public boolean getBooleanData() { return false; }
    public double getDoubleData() { return 0.0; }
    // ~ Misc section end! ~
}
