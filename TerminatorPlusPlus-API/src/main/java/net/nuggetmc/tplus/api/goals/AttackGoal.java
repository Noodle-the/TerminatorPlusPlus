package net.nuggetmc.tplus.api.goals;

import net.nuggetmc.tplus.api.agent.legacyagent.EnumTargetGoal;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import net.nuggetmc.tplus.api.Terminator;

public class AttackGoal implements Goal {
    private final int boredomTicks;
    private final Terminator bot;
    private final UUID target;

    public AttackGoal(Terminator bot) {
        this(bot, -1); // by default, this is the final state unless interrupted.
    }
    public AttackGoal(Terminator bot, int boredomTicks) {
        this.bot = bot;
        this.boredomTicks = boredomTicks;
        this.target = null;
    }
    public AttackGoal(Terminator bot, UUID target) {
        this(bot, -1, target); // by default, this is the final state unless interrupted.
    }
    public AttackGoal(Terminator bot, int boredomTicks, UUID target) {
        this.bot = bot;
        this.boredomTicks = boredomTicks;
        this.target = target;
    }

    @Override
    public String getName() {
        return "Attack";
    }

    @Override
    public EndGoal getEndGoal() {
        return EndGoal.Attack;
    }

    @Override
    public EnumTargetGoal getTargetType() {
        return target == null ? EnumTargetGoal.NEAREST_VULNERABLE_PLAYER : null;
    }

    @Override
    public UUID getOverridingUUID() {
        return target;
    }

    @Override
    public boolean isGoingTowards() {
        return true;
    }

    @Override
    public double getOffsetRadius() {
        return 1.4;
    }

    @Override
    public int getBaseBoredomTicks() {
        return boredomTicks; 
    }

    @Override
    public ItemStack getDisplayItem() {
        return bot.getBaseWeapon();
    }

    // ~ Misc data for various ~
    @Override
    public Material getBlockData() {
        return null;
    }
    @Override
    public Location getLocation() {
        return null;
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
