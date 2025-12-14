package net.nuggetmc.tplus.api.goals;

import net.nuggetmc.tplus.api.agent.legacyagent.EnumTargetGoal;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

// Basically describes a state for the bot to be in
// breaks down goals like "chasing target", "wandering",
// or "placing block" or whatever
public interface Goal {
    // What decides when the bot naturally ends its 
    public enum EndGoal {
        Attack, // attack the target entity
        Place, // place a block at the given location
        Burn, // burn the given block
        Move, // just get close to the location/target
        None, // this is dangerous, and the goal ending at all relies on boredom ticks being set properly
    }

    String getName();

    EndGoal getEndGoal();

    EnumTargetGoal getTargetType(); // may be null if it isn't

    UUID getOverridingUUID();

    // if it's trying to go towards or away from the target location
    boolean isGoingTowards();

    // Whether going to a place next to the target, or if it'll go to the target directly
    // 0 is right up next to it, larger number is further away
    double getOffsetRadius();

    // base ticks for the bot to become bored and fuck off to do something else
    // -1 is disable, otherwise may be edited b/c of bot state
    int getBaseBoredomTicks();

    // the item (or nothing) that is put in its hand when it has the goal
    ItemStack getDisplayItem();

    // ~ Misc data for various use cases ~
    Material getBlockData();
    Location getLocation();
    boolean getBooleanData();
    double getDoubleData();
    // ~ Misc section end! ~
}
