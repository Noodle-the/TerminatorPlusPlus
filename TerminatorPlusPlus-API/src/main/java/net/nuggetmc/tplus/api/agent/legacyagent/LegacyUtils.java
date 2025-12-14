package net.nuggetmc.tplus.api.agent.legacyagent;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;

public class LegacyUtils {

    public static boolean checkFreeSpace(Location a, Location b) {
        return checkFreeSpace(24, a, b);
    }
    public static boolean checkFreeSpace(int checkDensity, Location a, Location b) {
        Vector v = b.toVector().subtract(a.toVector());

        double m = 1 / (double) checkDensity;

        double j = Math.floor(v.length() * checkDensity);
        v.multiply(m / v.length());

        org.bukkit.World world = a.getWorld();
        if (world == null) return false;

        for (int i = 0; i <= j; i++) {
            Block block = world.getBlockAt((a.toVector().add(v.clone().multiply(i))).toLocation(world));

            // Checks for 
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
        Vector v = b.toVector().subtract(a.toVector());

        double m = 1 / (double)checkDensity;

        double j = Math.floor(v.length() * checkDensity);
        v.multiply(m / v.length());

        org.bukkit.World world = a.getWorld();
        if (world == null) return false;

        for (int i = 0; i <= j; i++) {
            Block block = world.getBlockAt((a.toVector().add(v.clone().multiply(i))).toLocation(world));

            if (!(excludeBlockX == block.getX() && excludeBlockY == block.getY() && excludeBlockZ == block.getZ())
                && !LegacyMats.NO_HITBOX.contains(block.getType())) {
                return false;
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
