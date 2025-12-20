package net.bonushc.tplusplus.api.goals;

import java.util.UUID;

import org.bukkit.inventory.ItemStack;

import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.agent.legacyagent.EnumTargetGoal;

public class AttackGoal extends Goal {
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
    public boolean isAngry() {
        return true; // even if it's attacking a mob and not a player, it's still generally angry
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
}
