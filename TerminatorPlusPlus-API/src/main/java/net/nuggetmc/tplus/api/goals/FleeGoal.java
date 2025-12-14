package net.nuggetmc.tplus.api.goals;

import net.nuggetmc.tplus.api.agent.legacyagent.EnumTargetGoal;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class FleeGoal implements Goal {
    private final int boredomTicks;
    private UUID attacker;

    public FleeGoal() {
        this(null);
    }
    public FleeGoal(UUID attacker) {
        this(187, attacker); // 12.5 seconds by default
    }
    public FleeGoal(int boredomTicks) {
        this(boredomTicks, null);
    }
    public FleeGoal(int boredomTicks, UUID attacker) {
        this.boredomTicks = boredomTicks;
        this.attacker = attacker;
    }

    @Override
    public String getName() {
        return "Flee";
    }

    @Override
    public EndGoal getEndGoal() {
        return EndGoal.None;
    }

    @Override
    public EnumTargetGoal getTargetType() {
        // only specify target this way if there's no specific attacker it's running from
        return attacker == null ? EnumTargetGoal.NEAREST_VULNERABLE_PLAYER : null;
    }

    @Override
    public boolean isGoingTowards() {
        return false; // just run away!! This implementation may be misguided, but whatever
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
        return attacker == null ? null : Bukkit.getEntity(attacker).getLocation();
        // this doesn't account for the entity being in another dimension but... whatever I don't care that much
    }
    @Override
    public boolean getBooleanData() {
        return false;
    }
}
