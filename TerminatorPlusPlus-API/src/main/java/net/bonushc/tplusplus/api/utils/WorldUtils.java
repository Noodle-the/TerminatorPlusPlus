package net.bonushc.tplusplus.api.utils;

import java.util.Collection;
import java.util.Random;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import net.bonushc.tplusplus.api.agent.legacyagent.LegacyMats;
import net.bonushc.tplusplus.api.agent.legacyagent.LegacyUtils;

public class WorldUtils {

    public static boolean isPlayerInsideBlock(Block block, double allowance) {
        allowance = Math.min(allowance, 0.5);
        
        var collisions = block.getWorld().getNearbyEntities(
            new BoundingBox(
                block.getX() + 0.2, block.getY() + 0.2, block.getZ() + 0.2,
                block.getX() + 0.8, block.getY() + 0.8, block.getZ() + 0.8),
            (e) ->
            {
                return e.getType().equals(EntityType.PLAYER)
                    && !(e instanceof net.bonushc.tplusplus.api.Terminator);
            });
        return !collisions.isEmpty();
    }

    public static boolean inSameDimension(Location l1, Location l2) {
        return l1.getWorld().getEnvironment().equals(l2.getWorld().getEnvironment());
    }

    /** THIS ONE ACTUALLY ACCOUNTS FOR DIFFERENT DIMENSIONS! */
    public static double realDistanceSquared(Location l1, Location l2) {
        if (l1.getWorld().getEnvironment().equals(l2.getWorld().getEnvironment()))
            return l1.distanceSquared(l2);
        return Double.POSITIVE_INFINITY;
    }
    /** THIS ONE ACTUALLY ACCOUNTS FOR DIFFERENT DIMENSIONS! */
    public static double realDistance(Location l1, Location l2) {
        if (l1.getWorld().getEnvironment().equals(l2.getWorld().getEnvironment()))
            return l1.distance(l2);
        return Double.POSITIVE_INFINITY;
    }
    /** THIS ONE ACTUALLY ACCOUNTS FOR DIFFERENT DIMENSIONS! */
    public static double realDistanceSquared(Vector v1, World w1, Vector v2, World w2) {
        if (w1.getEnvironment().equals(w2.getEnvironment()))
            return v1.distanceSquared(v2);
        return Double.POSITIVE_INFINITY;
    }
    /** THIS ONE ACTUALLY ACCOUNTS FOR DIFFERENT DIMENSIONS! */
    public static double realDistance(Vector v1, World w1, Vector v2, World w2) {
        if (w1.getEnvironment().equals(w2.getEnvironment()))
            return v1.distance(v2);
        return Double.POSITIVE_INFINITY;
    }

    public static Collection<LivingEntity> getBotsInRange(Location l, double dist, Entity exclude) {
        World w = l.getWorld();
        return w.getNearbyLivingEntities(l, dist, (LivingEntity le) -> {
            return le != null && PlayerUtils.isBot(le) && !le.equals(exclude);
        });
    }

    public static boolean isEntityRaycastClean(Location l1, Location l2, double width, LivingEntity exclude1, LivingEntity exclude2) {
        World w = l1.getWorld();
        if (!w.getEnvironment().equals(l2.getWorld().getEnvironment()))
            return false;
        double dist = l1.distance(l2);
        Vector dir = l2.toVector().subtract(l1.toVector()).multiply(1.0 / dist);
        try {
            dir.checkFinite();
        } catch (IllegalArgumentException e) {
            return false;
        }
        RayTraceResult result = w.rayTraceEntities(l1, dir, dist, width, (Entity e) -> {
            return !e.equals(exclude1) && !e.equals(exclude2)
                && e instanceof LivingEntity le && !le.isDead();
        });
        return result == null ? true : result.getHitEntity() == null;
    }

    public static void breakWithEffects(Block block, ItemStack tool, boolean makeParticles) {
        // Play sound
        Sound breakSound = LegacyUtils.breakBlockSound(block);
        if (breakSound != null) {
            for (Player p : Bukkit.getOnlinePlayers())
                if (!PlayerUtils.isBot(p))
                    p.playSound(block.getLocation(), breakSound, SoundCategory.BLOCKS, 1f, 1f);
        }

        // Do particles
        if (makeParticles) {
            block.getWorld().spawnParticle(
                Particle.BLOCK,
                block.getLocation().add(0.5, 0.5, 0.5),
                (int)Math.ceil(Math.random() * 10) + 30,
                0.325, 0.325, 0.325,
                block.getBlockData());
        }

        // Break it
        block.breakNaturally(tool);
    }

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
            m0Solid = !(searchMode.isStandable ? LegacyMats.NO_HITBOX : LegacyMats.CAN_BLOCK_UP).contains(m0);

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
            m1Solid = !(searchMode.isStandable ? LegacyMats.NO_HITBOX : LegacyMats.CAN_BLOCK_UP).contains(m1);
            
        
        return m0Solid && !m1Solid;
    }

    private static final int MAX_RANDOM_TRIES = 6;
    public static Location getRandomBlockAboveGround(Location center, double minRadius, double maxRadius, SearchBlockMode searchMode) {
        return getRandomBlockAboveGround(center, minRadius, maxRadius, searchMode, 0.0, 2.0 * Math.PI);
    }
    public static Location getRandomBlockAboveGround(Location center, double minRadius, double maxRadius,
        SearchBlockMode searchMode, double minRadians, double maxRadians)
    {
        if (maxRadians < minRadians)
            throw new IllegalArgumentException("Max angle cannot be smaller than the min angle");
        if (maxRadius < minRadius)
            throw new IllegalArgumentException("Max radius cannot be smaller than the min radius");

        Random rand = new Random();
        double theta = 0.0, radius = 0.0;
        Location loc = null, temp;
        int maxHeight = center.getWorld().getLogicalHeight(), minHeight = center.getWorld().getMinHeight();

        for (int i = 0; i < MAX_RANDOM_TRIES; i++) {
            theta = rand.nextDouble(minRadians, maxRadians);
            radius = rand.nextDouble(minRadius, maxRadius);
            loc = center.clone().add(Math.sin(theta) * radius, 0.0, Math.cos(theta) * radius);
            loc.setY(Math.clamp(loc.getY(), minHeight, maxHeight));
            temp = getBlockAboveGroundSameXZ(loc, searchMode);
            if (temp != null) {
                loc = temp;
                break;
            }
        }
        return loc; // so it still returns something even if the final one doesn't work out
    }

    private static final int HEIGHT_SEARCH = 40;
    public static Location getBlockAboveGroundSameXZ(Location loc, SearchBlockMode searchMode) {
        // return loc;
        World w = loc.getWorld();
        int minHeight = w.getMinHeight();
        int maxHeight = w.getLogicalHeight(); // <-- nether roof fix
        int x = loc.getBlockX(), z = loc.getBlockZ();
        // If base loc is way high above ground, just default to the ground itself
        int y = Math.min(loc.getBlockY(), w.getHighestBlockYAt(x, z));
        y = MathUtils.clamp(y, minHeight, maxHeight);

        // Try above
        int maxDY = Math.min(Math.max(0, maxHeight - y), HEIGHT_SEARCH);
        for (int dy = 0; dy <= maxDY; ++dy)
            if (isM1Valid(w.getBlockAt(x, y + dy - 1, z).getType(), w.getBlockAt(x, y + dy, z).getType(), searchMode))
                return new Location(w, x + 0.5, y + dy, z + 0.5);

        // Try below
        int minY = Math.max(Math.min(0, minHeight - y), -HEIGHT_SEARCH);
        for (int dy = -1; dy >= minY; --dy)
            if (isM1Valid(w.getBlockAt(x, y + dy - 1, z).getType(), w.getBlockAt(x, y + dy, z).getType(), searchMode))
                return new Location(w, x + 0.5, y + dy, z + 0.5);
        return null;
    }
}
