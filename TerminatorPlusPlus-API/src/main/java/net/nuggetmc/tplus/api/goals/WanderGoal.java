package net.nuggetmc.tplus.api.goals;

import net.nuggetmc.tplus.api.agent.legacyagent.EnumTargetGoal;
import net.nuggetmc.tplus.api.utils.WorldUtils;
import net.nuggetmc.tplus.api.utils.WorldUtils.SearchBlockMode;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class WanderGoal implements Goal {
    private static final double DEFAULT_WANDER_MIN_DIST = 15.0;
    private static final double DEFAULT_WANDER_MAX_DIST = 32.5;
    // private static final double DEFAULT_WANDER_HEIGHT = 8.0;

    private final int boredomTicks;
    private final Location loc;
    
    public WanderGoal(int boredomTicks, Location loc, boolean randomizePos) {
        this.boredomTicks = boredomTicks;
        if (randomizePos) // randomize the position a little bit
            this.loc = WorldUtils.getRandomBlockAboveGround(loc, DEFAULT_WANDER_MIN_DIST, DEFAULT_WANDER_MAX_DIST, SearchBlockMode.MoveMode());
        else // just use the position given
            this.loc = loc;
    }

    @Override
    public String getName() {
        return "Wander";
    }

    @Override
    public EndGoal getEndGoal() {
        return EndGoal.Move;
    }

    @Override
    public EnumTargetGoal getTargetType() {
        return null;
    }
    
    @Override
    public UUID getOverridingUUID() {
        return null;
    }

    @Override
    public boolean isGoingTowards() {
        return true;
    }

    @Override
    public double getOffsetRadius() {
        return 0.0;
    }

    @Override
    public int getBaseBoredomTicks() {
        return boredomTicks;
    }

    @Override
    public ItemStack getDisplayItem() {
        return null;
    }

    // ~ Misc data for various ~
    @Override
    public Material getBlockData() {
        return null;
    }
    @Override
    public Location getLocation() {
        return loc;
    }
    @Override
    public boolean getBooleanData() {
        return false;
    }
    @Override
    public double getDoubleData() {
        return 0;
    }
}
