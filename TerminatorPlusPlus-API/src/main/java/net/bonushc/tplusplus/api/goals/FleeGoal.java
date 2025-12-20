package net.bonushc.tplusplus.api.goals;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

import net.bonushc.tplusplus.api.agent.legacyagent.EnumTargetGoal;

public class FleeGoal extends Goal {
    private final int boredomTicks;
    private final double acceptableDist;
    private UUID attacker;
    private boolean fleeingFromPlayer;

    public FleeGoal() {
        this(null, true);
    }
    public FleeGoal(double acceptableDist) {
        this(null, true, acceptableDist);
    }
    public FleeGoal(UUID attacker, boolean fleeingFromPlayer) {
        this(attacker, fleeingFromPlayer, Double.POSITIVE_INFINITY);
    }
    public FleeGoal(UUID attacker, boolean fleeingFromPlayer, double acceptableDist) {
        this(187, attacker, fleeingFromPlayer, acceptableDist); // 12.5 seconds by default
    }
    public FleeGoal(int boredomTicks) {
        this(boredomTicks, null, true);
    }
    public FleeGoal(int boredomTicks, double acceptableDist) {
        this(boredomTicks, null, true, acceptableDist);
    }
    public FleeGoal(int boredomTicks, UUID attacker, boolean fleeingFromPlayer) {
        this(boredomTicks, attacker, fleeingFromPlayer, Double.POSITIVE_INFINITY);
    }
    public FleeGoal(int boredomTicks, UUID attacker, boolean fleeingFromPlayer, double acceptableDist) {
        this.boredomTicks = boredomTicks;
        this.attacker = attacker;
        this.acceptableDist = acceptableDist;
        this.fleeingFromPlayer = fleeingFromPlayer;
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
    public boolean isAngryAtPlayer() {
        // it's mad about being in this position in the first place
        return this.fleeingFromPlayer;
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

    // ~ Misc data for various ~
    @Override
    public Location getLocation() {
        // specify location this way if that's how it's done
        if (attacker == null)
            return null;
        Entity e = Bukkit.getEntity(attacker);
        return e == null ? null : e.getLocation();
        // this doesn't account for the entity being in another dimension but... whatever I don't care that much
        // (actually the location's dimension is tested anyways so it's chill)
    }
    @Override
    public double getDoubleData() {
        return acceptableDist;
    }
}
