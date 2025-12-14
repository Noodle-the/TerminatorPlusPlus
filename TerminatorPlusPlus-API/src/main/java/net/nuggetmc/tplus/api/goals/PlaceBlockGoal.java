package net.nuggetmc.tplus.api.goals;

import net.nuggetmc.tplus.api.agent.legacyagent.EnumTargetGoal;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class PlaceBlockGoal implements Goal {
    private final Location loc;
    private final Material block;
    private final int boredomTicks;
    
    public PlaceBlockGoal(Location loc, Material block) {
        this(loc, block, 200);
    }
    public PlaceBlockGoal(Location loc, Material block, int boredomTicks) {
        this.loc = loc.clone();
        this.loc.set(this.loc.getBlockX() + 0.5, this.loc.getBlockY() + 0.5, this.loc.getBlockZ() + 0.5);
        this.block = block;
        this.boredomTicks = boredomTicks;
    }

    @Override
    public String getName() {
        return "Place Block";
    }

    @Override
    public EndGoal getEndGoal() {
        return EndGoal.Place;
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
        return 1.25;
    }

    @Override
    public int getBaseBoredomTicks() {
        return boredomTicks;
    }

    @Override
    public ItemStack getDisplayItem() {
        return new ItemStack(block);
    }

    // ~ Misc data for various ~
    @Override
    public Material getBlockData() {
        return block;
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
