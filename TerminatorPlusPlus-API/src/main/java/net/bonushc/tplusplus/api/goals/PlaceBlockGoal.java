package net.bonushc.tplusplus.api.goals;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

public class PlaceBlockGoal extends Goal {
    private final Location loc;
    private final Material block;
    private final int boredomTicks;
    
    public PlaceBlockGoal(Location loc, Material block) {
        this(loc, block, 200, false);
    }
    public PlaceBlockGoal(Location loc, Material block, int boredomTicks) {
        this(loc, block, boredomTicks, false);
    }
    public PlaceBlockGoal(Location loc, Material block, int boredomTicks, boolean igniteOnceDone) {
        this.loc = loc.clone();
        this.loc.set(this.loc.getBlockX() + 0.5, this.loc.getBlockY() + 0.5, this.loc.getBlockZ() + 0.5);
        this.block = block;
        this.boredomTicks = boredomTicks;
        if (igniteOnceDone) {
            this.setCompletionGoalGenerator(() -> {
                // Make it try to ignite it afterwards, if it was actually placed
                Block placed = this.loc.getBlock();
                if (!placed.getType().equals(Material.TNT))
                    return null;
                return new IgniteGoal(150, this.loc);
            });
        }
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
    public boolean isAngryAtPlayer() {
        return false;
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
}
