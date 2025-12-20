package net.bonushc.tplusplus.api.goals;

import org.bukkit.Location;

import net.bonushc.tplusplus.api.utils.WorldUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils.SearchBlockMode;

public class WanderGoal extends Goal {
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
    public boolean isAngryAtPlayer() {
        return false;
    }

    @Override
    public double getOffsetRadius() {
        return 0.0;
    }

    @Override
    public int getBaseBoredomTicks() {
        return boredomTicks;
    }

    // ~ Misc data for various ~
    @Override
    public Location getLocation() {
        return loc;
    }
}
