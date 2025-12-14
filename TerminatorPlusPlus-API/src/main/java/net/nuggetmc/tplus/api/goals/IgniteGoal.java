package net.nuggetmc.tplus.api.goals;

import net.nuggetmc.tplus.api.agent.legacyagent.EnumTargetGoal;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class IgniteGoal implements Goal {
    private final boolean dynamicLocation;
    private final int boredomTicks;
    private final Location loc;
    private EnumTargetGoal targetType;
    
    public IgniteGoal(int boredomTicks, Location loc) {
        this.dynamicLocation = false;
        this.boredomTicks = boredomTicks;
        this.loc = loc;
        this.targetType = null;
    }
    public IgniteGoal(int boredomTicks, EnumTargetGoal targetType) {
        this.dynamicLocation = true;
        this.boredomTicks = boredomTicks;
        this.loc = null;
        this.targetType = targetType;
    }

    @Override
    public String getName() {
        return "Ignite";
    }

    @Override
    public EndGoal getEndGoal() {
        return EndGoal.Burn;
    }

    @Override
    public EnumTargetGoal getTargetType() {
        return dynamicLocation ? targetType : null;
    }

    @Override
    public boolean isGoingTowards() {
        return true;
    }

    @Override
    public int getBaseBoredomTicks() {
        return boredomTicks;
    }

    @Override
    public ItemStack getDisplayItem() {
        return new ItemStack(Material.FLINT_AND_STEEL);
    }

    // ~ Misc data for various ~
    @Override
    public Material getBlockData() {
        return Material.FIRE;
    }
    @Override
    public Location getLocation() {
        return dynamicLocation ? null : loc;
    }
    @Override
    public boolean getBooleanData() {
        // this one returns if the bot should stop when it successfully ignites the location,
        // if it's an entity it's going after, it shouldn't!
        return !dynamicLocation;
    }
}
