package net.nuggetmc.tplus.api.goals;

import net.nuggetmc.tplus.api.agent.legacyagent.EnumTargetGoal;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

public class FleeGoal implements Goal {
    private final int boredomTicks;
    private final double acceptableDist;
    private UUID attacker;

    public FleeGoal() {
        this(null);
    }
    public FleeGoal(double acceptableDist) {
        this(null, acceptableDist);
    }
    public FleeGoal(UUID attacker) {
        this(attacker, Double.POSITIVE_INFINITY);
    }
    public FleeGoal(UUID attacker, double acceptableDist) {
        this(187, attacker, acceptableDist); // 12.5 seconds by default
    }
    public FleeGoal(int boredomTicks) {
        this(boredomTicks, null);
    }
    public FleeGoal(int boredomTicks, double acceptableDist) {
        this(boredomTicks, null, acceptableDist);
    }
    public FleeGoal(int boredomTicks, UUID attacker) {
        this(boredomTicks, attacker, Double.POSITIVE_INFINITY);
    }
    public FleeGoal(int boredomTicks, UUID attacker, double acceptableDist) {
        this.boredomTicks = boredomTicks;
        this.attacker = attacker;
        this.acceptableDist = acceptableDist;
    }

    @Override
    public String getName() {
        return "Flee";
    }

    @Override
    public EndGoal getEndGoal() {
        return EndGoal.Move;
    }

    @Override
    public EnumTargetGoal getTargetType() {
        // only specify target this way if there's no specific attacker it's running from
        return attacker == null ? EnumTargetGoal.NEAREST_VULNERABLE_PLAYER : null;
    }

    @Override
    public UUID getOverridingUUID() {
        return attacker;
    }

    @Override
    public boolean isGoingTowards() {
        return false; // just run away!! This implementation may be misguided, but whatever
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
        // specify location this way if that's how it's done
        if (attacker == null)
            return null;
        Entity e = Bukkit.getEntity(attacker);
        return e == null ? null : e.getLocation();
        // this doesn't account for the entity being in another dimension but... whatever I don't care that much
    }
    @Override
    public boolean getBooleanData() {
        return false;
    }
    @Override
    public double getDoubleData() {
        return acceptableDist;
    }
}
