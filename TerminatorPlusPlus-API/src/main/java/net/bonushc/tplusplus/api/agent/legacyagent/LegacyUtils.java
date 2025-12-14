package net.bonushc.tplusplus.api.agent.legacyagent;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;

public class LegacyUtils {

    public static double lengthFreeSpace(Location a, Location b) {
        return lengthFreeSpace(10, a, b);
    }
    public static double lengthFreeSpace(int checkDensity, Location a, Location b) {
        Vector v = b.toVector().subtract(a.toVector());

        double m = 1 / (double) checkDensity;

        double l = v.length();
        
        double j = Math.floor(l * checkDensity);
        v.multiply(m / l);

        org.bukkit.World world = a.getWorld();
        if (world == null || !world.getEnvironment().equals(b.getWorld().getEnvironment()))
            return 0.0;

        for (int i = 0; i <= j; i++) {
            Block block = world.getBlockAt((a.toVector().add(v.clone().multiply(i))).toLocation(world));

            if (!LegacyMats.NO_HITBOX.contains(block.getType())) {
                return l * ((double)Math.max(0, i - 1) / j);
            }
        }

        return l;
    }

    public static boolean checkFreeSpace(Location a, Location b) {
        return checkFreeSpace(24, a, b);
    }
    public static boolean checkFreeSpace(int checkDensity, Location a, Location b) {
        Vector v = b.toVector().subtract(a.toVector());

        double m = 1 / (double) checkDensity;

        double l = v.length();
        
        double j = Math.floor(l * checkDensity);
        v.multiply(m / l);

        org.bukkit.World world = a.getWorld();
        if (world == null || !world.getEnvironment().equals(b.getWorld().getEnvironment()))
            return false;

        for (int i = 0; i <= j; i++) {
            Block block = world.getBlockAt((a.toVector().add(v.clone().multiply(i))).toLocation(world));

            if (!LegacyMats.NO_HITBOX.contains(block.getType())) {
                return false;
            }
        }

        return true;
    }

    public static boolean checkFreeSpace(Location a, Location b, int excludeBlockX, int excludeBlockY, int excludeBlockZ) {
        return checkFreeSpace(24, a, b, excludeBlockX, excludeBlockY, excludeBlockZ);
    }
    public static boolean checkFreeSpace(int checkDensity, Location a, Location b, int excludeBlockX, int excludeBlockY, int excludeBlockZ) {
        if (!a.getWorld().getEnvironment().equals(b.getWorld().getEnvironment()))
            return false;

        Vector v = b.toVector().subtract(a.toVector());

        double m = 1 / (double)checkDensity;

        double l = v.length();

        double j = Math.floor(l * checkDensity);
        v.multiply(m / l);

        org.bukkit.World world = a.getWorld();
        if (world == null || !world.getEnvironment().equals(b.getWorld().getEnvironment()))
            return false;

        for (int i = 0; i <= j; i++) {
            Block block = world.getBlockAt((a.toVector().add(v.clone().multiply(i))).toLocation(world));

            if (!(excludeBlockX == block.getX() && excludeBlockY == block.getY() && excludeBlockZ == block.getZ())
                && !LegacyMats.NO_HITBOX.contains(block.getType())) {
                return false;
            }
        }

        return true;
    }

    /** potentially VERY costly so be VERY careful. no repeat raytraced checks occur though */
    public static boolean checkFreeSpaceHD(int checkDensity, Location a, Location b, int excludeBlockX, int excludeBlockY, int excludeBlockZ) {
        if (!a.getWorld().getEnvironment().equals(b.getWorld().getEnvironment()))
            return false;

        Vector v = b.toVector().subtract(a.toVector());
        Vector dir = v.normalize();

        double m = 1 / (double)checkDensity;

        double l = v.length();

        double j = Math.floor(l * checkDensity);
        v.multiply(m / l);

        org.bukkit.World world = a.getWorld();
        if (world == null || !world.getEnvironment().equals(b.getWorld().getEnvironment()))
            return false;

        Set<Block> blocksChecked = new HashSet<Block>();
        for (int i = 0; i <= j; i++) {
            Block block = world.getBlockAt((a.toVector().add(v.clone().multiply(i))).toLocation(world));

            if ((excludeBlockX == block.getX() && excludeBlockY == block.getY() && excludeBlockZ == block.getZ())
                || LegacyMats.NO_HITBOX.contains(block.getType()))
                continue;

            if (!blocksChecked.contains(block)) {
                blocksChecked.add(block);
                var results = block.rayTrace(a, dir, l, FluidCollisionMode.NEVER);
                if (results != null) {
                    // System.out.println("raytrace collided with block: " + results.getHitBlock().getType().name());
                    return false;
                }
            }
        }

        return true;
    }

    public static Sound breakBlockSound(Block block) {
        return block.getBlockData().getSoundGroup().getBreakSound();
    }

    public static Sound hitBlockSound(Block block) {
        return block.getBlockData().getSoundGroup().getHitSound();
    }
}
