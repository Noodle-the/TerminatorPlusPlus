package net.nuggetmc.tplus.api.utils;

import java.util.Random;

import org.bukkit.*;

import net.nuggetmc.tplus.api.agent.legacyagent.LegacyMats;

public class WorldUtils {

    public static Location findBlockInRange(Material type, Location center, int sqRadius) {
        World w = center.getWorld();
        Location loc = center.clone();
        int x = center.getBlockX(), y = center.getBlockY(), z = center.getBlockZ();
        int dx, dy, dz, outline, outlineCount;

        // Searches in shells from the center outwards
        for (int i = 0; i <= sqRadius; i++) {
            // Top layer
            dy = i;
            for (dx = 0; dx <= i; ++dx) {
                for (dz = 0; dz <= i; ++dz) {
                    if (w.getBlockAt(x + dx, y + dy, z + dz).getType().equals(type)) {
                        loc.set(x + dx, y + dy, z + dz);
                        return loc;
                    }
                }
            }

            // Middle shells or whatever
            for (dy = i - 1; dy > -i; --dy) {
                // trace a square outline in XZ space
                outlineCount = i * 8;
                // bit shifting and caching these results would probably speed this up a lot, but this is Java. And Minecraft.
                // so we don't really care about that
                for (outline = 0; outline < outlineCount; ++outline) {
                    // -X side
                    if (outline < i * 2 + 1) {
                        dx = -i;
                        dz = -i + outline;
                    }
                    // -Z side
                    else if (outline < i * 4) {
                        dx = -i + 1 + (outline - (i * 2 + 1));
                        dz = -i;
                    }
                    // +X side
                    else if (outline < i * 6 + 1) {
                        dx = i;
                        dz = -i + (outline - (i * 4));
                    }
                    // +Z side
                    else { // if (outline < i * 8)
                        dx = -i + 1 + (outline - (i * 6 + 1));
                        dz = i;
                    }
                    
                    // Once coord is calculated, just check that block
                    if (w.getBlockAt(x + dx, y + dy, z + dz).getType().equals(type)) {
                        loc.set(x + dx, y + dy, z + dz);
                        return loc;
                    }
                }
            }

            // Bottom layer
            dy = i;
            for (dx = 0; dx <= i; ++dx) {
                for (dz = 0; dz <= i; ++dz) {
                    if (w.getBlockAt(x + dx, y + dy, z + dz).getType().equals(type)) {
                        loc.set(x + dx, y + dy, z + dz);
                        return loc;
                    }
                }
            }
        }

        return null;
    }

    private static enum LiquidMode {
        Prevent,
        TreatAsAir,
        TreatAsSolid,
    }
    public static class SearchBlockMode {
        public final boolean isStandable;
        public final LiquidMode waterMode;
        public final LiquidMode lavaMode;
        private SearchBlockMode(boolean isStandable, LiquidMode waterMode, LiquidMode lavaMode) {
            this.isStandable = isStandable;
            this.waterMode = waterMode;
            this.lavaMode = lavaMode;
        }

        public static SearchBlockMode MoveMode() {
            return new SearchBlockMode(true, LiquidMode.TreatAsSolid, LiquidMode.Prevent);
        }
        public static SearchBlockMode PlaceMode() {
            return new SearchBlockMode(false, LiquidMode.Prevent, LiquidMode.Prevent);
        }
    }
    private static boolean isM1Valid(Material m0, Material m1, SearchBlockMode searchMode) {
        boolean m0Solid;
        if (m0.equals(Material.WATER)) {
            if (searchMode.waterMode.equals(LiquidMode.Prevent))
                return false;
            m0Solid = searchMode.waterMode.equals(LiquidMode.TreatAsSolid);
        } else if (m0.equals(Material.LAVA)) {
            if (searchMode.lavaMode.equals(LiquidMode.Prevent))
                return false;
            m0Solid = searchMode.lavaMode.equals(LiquidMode.TreatAsSolid);
        }
        else
            m0Solid = !(searchMode.isStandable ? LegacyMats.CAN_STAND_IN : LegacyMats.CAN_BLOCK_UP).contains(m0);

        boolean m1Solid;
        if (m1.equals(Material.WATER)) {
            if (searchMode.waterMode.equals(LiquidMode.Prevent))
                return false;
            m1Solid = searchMode.waterMode.equals(LiquidMode.TreatAsSolid);
        } else if (m1.equals(Material.LAVA)) {
            if (searchMode.lavaMode.equals(LiquidMode.Prevent))
                return false;
            m1Solid = searchMode.lavaMode.equals(LiquidMode.TreatAsSolid);
        }
        else
            m1Solid = !(searchMode.isStandable ? LegacyMats.CAN_STAND_IN : LegacyMats.CAN_BLOCK_UP).contains(m1);
            
        
        return m0Solid && !m1Solid;
    }

    private static final int MAX_RANDOM_TRIES = 6;
    public static Location getRandomBlockAboveGround(Location center, double minRadius, double maxRadius, SearchBlockMode searchMode) {
        Random rand = new Random();
        double theta, radius;
        Location loc = null, temp;

        for (int i = 0; i < MAX_RANDOM_TRIES; i++) {
            theta = rand.nextDouble() * 2.0 * Math.PI;
            radius = rand.nextDouble() * (maxRadius - minRadius) + minRadius;
            loc = center.clone().add(Math.sin(theta) * radius, 0.0, Math.cos(theta) * radius);
            //System.out.println("-loc in contention: ("
            //    + String.format("%.1f", loc.getX()) + ", "
            //    + String.format("%.1f", loc.getY()) + ", "
            //    + String.format("%.1f", loc.getZ()) + ")");
            temp = getBlockAboveGroundSameXZ(loc, searchMode);
            if (temp != null) {
                loc = temp;
                break;
            }
        }

        //System.out.println("Random location: ("
        //    + String.format("%.1f", loc.getX()) + ", "
        //    + String.format("%.1f", loc.getY()) + ", "
        //    + String.format("%.1f", loc.getZ()) + ")");
        return loc; // so it still returns something even if the final one doesn't work out
    }

    private static final int HEIGHT_SEARCH = 15;
    public static Location getBlockAboveGroundSameXZ(Location loc, SearchBlockMode searchMode) {
        // return loc;
        World w = loc.getWorld();
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();

        // Try above
        for (int dy = 0; dy <= HEIGHT_SEARCH; ++dy) {
            if (isM1Valid(w.getBlockAt(x, y + dy - 1, z).getType(), w.getBlockAt(x, y + dy, z).getType(), searchMode))
                return new Location(w, x + 0.5, y + dy, z + 0.5);
        }

        // Try below
        for (int dy = -1; dy >= -HEIGHT_SEARCH; --dy) {
            if (isM1Valid(w.getBlockAt(x, y + dy - 1, z).getType(), w.getBlockAt(x, y + dy, z).getType(), searchMode))
                return new Location(w, x + 0.5, y + dy, z + 0.5);
        }

        return null;
    }
}
