package net.bonushc.tplusplus.api.goals;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import net.bonushc.tplusplus.api.agent.legacyagent.EnumTargetGoal;

public class IgniteGoal extends Goal {
    private final boolean entityTarget;
    private final int boredomTicks;
    private final Location loc;
    private final EnumTargetGoal targetType;
    private final UUID specifiedTarget;
    private final boolean targetIsPlayer;
    
    public IgniteGoal(int boredomTicks, Location loc) {
        this.entityTarget = false;
        this.boredomTicks = boredomTicks;
        this.loc = loc.clone();
        this.loc.set(this.loc.getBlockX() + 0.5, this.loc.getBlockY() + 0.5, this.loc.getBlockZ() + 0.5);
        this.targetType = null;
        this.specifiedTarget = null;
        this.targetIsPlayer = true;
    }
    public IgniteGoal(int boredomTicks, EnumTargetGoal targetType) {
        this.entityTarget = true;
        this.boredomTicks = boredomTicks;
        this.loc = null;
        this.targetType = targetType;
        this.specifiedTarget = null;
        this.targetIsPlayer = true;
    }
    public IgniteGoal(int boredomTicks, UUID specificTarget, boolean targetIsPlayer) {
        this.entityTarget = true;
        this.boredomTicks = boredomTicks;
        this.loc = null;
        this.targetType = null;
        this.specifiedTarget = specificTarget;
        this.targetIsPlayer = targetIsPlayer;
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
    public boolean isAngryAtPlayer() {
        // non-murderous arson is actually rather calming
        return targetIsPlayer;
    }

    @Override
    public EnumTargetGoal getTargetType() {
        return targetType;
    }

    @Override
    public UUID getOverridingUUID() {
        return specifiedTarget;
    }

    @Override
    public double getOffsetRadius() {
        return 1.6;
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
        return entityTarget ? null : loc;
    }
    @Override
    public boolean getBooleanData() {
        // this one returns if the bot should stop when it successfully ignites the location,
        // if it's an entity it's going after, it shouldn't!
        return !entityTarget;
    }
}
