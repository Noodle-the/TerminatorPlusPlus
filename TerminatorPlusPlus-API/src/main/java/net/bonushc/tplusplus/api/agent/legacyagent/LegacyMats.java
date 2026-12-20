package net.bonushc.tplusplus.api.agent.legacyagent;

import org.bukkit.Axis;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.Bisected.Half;
import org.bukkit.block.data.type.*;

import com.google.common.base.Optional;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class LegacyMats {

    public static final Set<Material> AIR = new HashSet<>(Arrays.asList(
        Material.WATER,
        Material.BUBBLE_COLUMN,
        Material.FIRE,
        Material.LAVA,
        Material.SNOW,
        Material.CAVE_AIR,
        Material.VINE,
        Material.FERN,
        Material.LARGE_FERN,
        Material.SHORT_GRASS,
        Material.TALL_GRASS,
        Material.SEAGRASS,
        Material.TALL_SEAGRASS,
        Material.KELP,
        Material.KELP_PLANT,
        Material.SUNFLOWER,
        Material.AIR,
        Material.VOID_AIR,
        Material.FIRE,
        Material.SOUL_FIRE
    ));

    public static final Set<Material> NO_CRACK = new HashSet<>(Arrays.asList(
        Material.WATER,
        Material.BUBBLE_COLUMN,
        Material.FIRE,
        Material.LAVA,
        Material.CAVE_AIR,
        Material.VOID_AIR,
        Material.AIR,
        Material.SOUL_FIRE
    ));

    public static final Set<Material> BREAK = new HashSet<>(Arrays.asList(
        Material.AIR,
        Material.CAVE_AIR,
        Material.VOID_AIR,
        Material.WATER,
        Material.BUBBLE_COLUMN,
        Material.LAVA,
        Material.TALL_GRASS,
        Material.CAVE_AIR,
        Material.VINE,
        Material.FERN,
        Material.LARGE_FERN,
        Material.SUGAR_CANE,
        Material.TWISTING_VINES,
        Material.TWISTING_VINES_PLANT,
        Material.WEEPING_VINES,
        Material.WEEPING_VINES_PLANT,
        Material.SEAGRASS,
        Material.TALL_SEAGRASS,
        Material.KELP,
        Material.KELP_PLANT,
        Material.SUNFLOWER,
        Material.TORCHFLOWER,
        Material.PITCHER_PLANT,
        Material.FIRE,
        Material.SOUL_FIRE
    ));

    public static final Set<Material> UNBREAKABLE = new HashSet<>(Arrays.asList(
        // Naturally spawning ones
        Material.BEDROCK,
        //Material.MOVING_PISTON, // no. they won't be beated by block 36. they're better than that
        Material.END_PORTAL_FRAME,
        Material.END_GATEWAY,
        Material.END_PORTAL, // nether portals are okay to break though

        // Creative/meta blocks
        Material.BARRIER,
        Material.STRUCTURE_BLOCK,
        //Material.STRUCTURE_VOID, // I think this one is okay to break(?) idk it'll never happen anyway
        Material.JIGSAW,
        Material.COMMAND_BLOCK,
        Material.REPEATING_COMMAND_BLOCK,
        Material.CHAIN_COMMAND_BLOCK,

        // Twist-important ones
        Material.LODESTONE,
        Material.TRIAL_SPAWNER,
        Material.VAULT,
        Material.PLAYER_HEAD,
        Material.PLAYER_WALL_HEAD
    ));

    public static final Set<Material> CAN_BLOCK_UP = new HashSet<>(Arrays.asList(
        Material.AIR,
        Material.CAVE_AIR,
        Material.VOID_AIR,
        Material.WATER,
        Material.SNOW, // well... should only do it when it's shallow, but whatever
        Material.BUBBLE_COLUMN,
        Material.LAVA,
        Material.ALLIUM,
        Material.AZURE_BLUET,
        // Material.BAMBOO_SAPLING,
        Material.BEETROOTS,
        // Material.BIRCH_SAPLING,
        Material.BLUE_ORCHID,
        Material.BROWN_MUSHROOM,
        // Material.CHERRY_SAPLING,
        Material.CORNFLOWER,
        Material.CRIMSON_FUNGUS,
        Material.CRIMSON_ROOTS,
        Material.DANDELION,
        // Material.DARK_OAK_SAPLING,
        Material.DEAD_BUSH,
        Material.FERN,
        Material.FIRE,
        Material.SOUL_FIRE,
        Material.HANGING_ROOTS,
        // Material.JUNGLE_SAPLING,
        Material.KELP,
        Material.LARGE_FERN,
        Material.LILAC,
        Material.LILY_OF_THE_VALLEY,
        // Material.MANGROVE_PROPAGULE,
        Material.NETHER_SPROUTS,
        // Material.OAK_SAPLING,
        Material.ORANGE_TULIP,
        Material.OXEYE_DAISY,
        Material.PEONY,
        Material.PINK_PETALS,
        Material.PINK_TULIP,
        // Material.PITCHER_CROP,
        // Material.PITCHER_PLANT,
        Material.POPPY,
        Material.RED_MUSHROOM,
        Material.RED_TULIP,
        Material.ROSE_BUSH,
        Material.SEAGRASS,
        Material.SHORT_GRASS,
        Material.SMALL_DRIPLEAF,
        // Material.SPRUCE_SAPLING,
        Material.SUNFLOWER,
        Material.TALL_GRASS,
        Material.TALL_SEAGRASS,
        Material.VINE,
        Material.TWISTING_VINES,
        Material.TWISTING_VINES_PLANT,
        Material.WEEPING_VINES,
        Material.WEEPING_VINES_PLANT,
        Material.WARPED_FUNGUS,
        Material.WARPED_ROOTS,
        Material.WHITE_TULIP
    ));

    public static final Set<Material> NO_HITBOX = new HashSet<>(Arrays.asList(
        Material.AIR,
        Material.CAVE_AIR,
        Material.VOID_AIR,
        Material.WATER,
        Material.BUBBLE_COLUMN,
        Material.LAVA,
        // Wooden stuff
        Material.ACACIA_BUTTON,
        Material.ACACIA_SIGN,
        Material.ACACIA_SAPLING,
        Material.ACACIA_PRESSURE_PLATE,
        Material.OAK_BUTTON,
        Material.OAK_SIGN,
        Material.OAK_SAPLING,
        Material.OAK_PRESSURE_PLATE,
        Material.SPRUCE_BUTTON,
        Material.SPRUCE_SIGN,
        Material.SPRUCE_SAPLING,
        Material.SPRUCE_PRESSURE_PLATE,
        Material.BIRCH_BUTTON,
        Material.BIRCH_SIGN,
        Material.BIRCH_SAPLING,
        Material.BIRCH_PRESSURE_PLATE,
        Material.JUNGLE_BUTTON,
        Material.JUNGLE_SIGN,
        Material.JUNGLE_SAPLING,
        Material.JUNGLE_PRESSURE_PLATE,
        Material.DARK_OAK_BUTTON,
        Material.DARK_OAK_SIGN,
        Material.DARK_OAK_SAPLING,
        Material.DARK_OAK_PRESSURE_PLATE,
        Material.MANGROVE_BUTTON,
        Material.MANGROVE_SIGN,
        Material.MANGROVE_PROPAGULE,
        Material.MANGROVE_PRESSURE_PLATE,
        Material.CRIMSON_BUTTON,
        Material.CRIMSON_SIGN,
        Material.CRIMSON_STEM,
        Material.CRIMSON_PRESSURE_PLATE,
        Material.WARPED_BUTTON,
        Material.WARPED_SIGN,
        Material.WARPED_STEM,
        Material.WARPED_PRESSURE_PLATE,
        Material.CHERRY_BUTTON,
        Material.CHERRY_SIGN,
        Material.CHERRY_SAPLING,
        Material.CHERRY_PRESSURE_PLATE,
        Material.BAMBOO_BUTTON,
        Material.BAMBOO_SIGN,
        Material.BAMBOO_SAPLING,
        Material.BAMBOO_PRESSURE_PLATE,
        // Flowers & greenery
        Material.ALLIUM,
        Material.AZURE_BLUET,
        Material.BLUE_ORCHID,
        Material.BROWN_MUSHROOM,
        Material.CAVE_VINES,
        Material.CAVE_VINES_PLANT,
        Material.CORNFLOWER,
        Material.CRIMSON_FUNGUS,
        Material.CRIMSON_ROOTS,
        Material.DANDELION,
        Material.DEAD_BUSH,
        Material.FERN,
        Material.FROGSPAWN,
        Material.GLOW_LICHEN,
        Material.HANGING_ROOTS,
        Material.KELP,
        Material.KELP_PLANT,
        Material.LARGE_FERN,
        Material.LILAC,
        Material.LILY_OF_THE_VALLEY,
        Material.LILY_PAD,
        Material.MELON_STEM,
        Material.MOSS_CARPET,
        Material.NETHER_SPROUTS,
        Material.NETHER_WART,
        Material.ORANGE_TULIP,
        Material.OXEYE_DAISY,
        Material.PEONY,
        Material.PINK_PETALS,
        Material.PINK_TULIP,
        Material.PITCHER_CROP,
        Material.POPPY,
        Material.POTATOES,
        Material.PUMPKIN_STEM,
        Material.RED_MUSHROOM,
        Material.RED_TULIP,
        Material.ROSE_BUSH,
        Material.SEAGRASS,
        Material.SHORT_GRASS,
        Material.SMALL_DRIPLEAF,
        Material.SPORE_BLOSSOM,
        Material.SUGAR_CANE,
        Material.SUNFLOWER,
        Material.TALL_GRASS,
        Material.TALL_SEAGRASS,
        Material.TORCHFLOWER_CROP,
        Material.TWISTING_VINES,
        Material.VINE,
        Material.WARPED_FUNGUS,
        Material.WARPED_ROOTS,
        Material.WEEPING_VINES,
        Material.WEEPING_VINES_PLANT,
        Material.WHITE_TULIP,
        Material.BIG_DRIPLEAF_STEM,
        // Coral
        Material.TUBE_CORAL,
        Material.TUBE_CORAL_FAN,
        Material.TUBE_CORAL_WALL_FAN,
        Material.BRAIN_CORAL,
        Material.BRAIN_CORAL_FAN,
        Material.BRAIN_CORAL_WALL_FAN,
        Material.BUBBLE_CORAL,
        Material.BUBBLE_CORAL_FAN,
        Material.BUBBLE_CORAL_WALL_FAN,
        Material.FIRE_CORAL,
        Material.FIRE_CORAL_FAN,
        Material.FIRE_CORAL_WALL_FAN,
        Material.HORN_CORAL,
        Material.HORN_CORAL_FAN,
        Material.HORN_CORAL_WALL_FAN,
        Material.DEAD_TUBE_CORAL,
        Material.DEAD_TUBE_CORAL_FAN,
        Material.DEAD_TUBE_CORAL_WALL_FAN,
        Material.DEAD_BRAIN_CORAL,
        Material.DEAD_BRAIN_CORAL_FAN,
        Material.DEAD_BRAIN_CORAL_WALL_FAN,
        Material.DEAD_BUBBLE_CORAL,
        Material.DEAD_BUBBLE_CORAL_FAN,
        Material.DEAD_BUBBLE_CORAL_WALL_FAN,
        Material.DEAD_FIRE_CORAL,
        Material.DEAD_FIRE_CORAL_FAN,
        Material.DEAD_FIRE_CORAL_WALL_FAN,
        Material.DEAD_HORN_CORAL,
        Material.DEAD_HORN_CORAL_FAN,
        Material.DEAD_HORN_CORAL_WALL_FAN,
        // Banners
        Material.WHITE_BANNER,
        Material.LIGHT_GRAY_BANNER,
        Material.GRAY_BANNER,
        Material.BLACK_BANNER,
        Material.BROWN_BANNER,
        Material.RED_BANNER,
        Material.ORANGE_BANNER,
        Material.YELLOW_BANNER,
        Material.LIME_BANNER,
        Material.GREEN_BANNER,
        Material.CYAN_BANNER,
        Material.LIGHT_BLUE_BANNER,
        Material.BLUE_BANNER,
        Material.PURPLE_BANNER,
        Material.MAGENTA_BANNER,
        Material.PINK_BANNER,
        Material.WHITE_WALL_BANNER,
        Material.LIGHT_GRAY_WALL_BANNER,
        Material.GRAY_WALL_BANNER,
        Material.BLACK_WALL_BANNER,
        Material.BROWN_WALL_BANNER,
        Material.RED_WALL_BANNER,
        Material.ORANGE_WALL_BANNER,
        Material.YELLOW_WALL_BANNER,
        Material.LIME_WALL_BANNER,
        Material.GREEN_WALL_BANNER,
        Material.CYAN_WALL_BANNER,
        Material.LIGHT_BLUE_WALL_BANNER,
        Material.BLUE_WALL_BANNER,
        Material.PURPLE_WALL_BANNER,
        Material.MAGENTA_WALL_BANNER,
        Material.PINK_WALL_BANNER,
        // Carpets
        Material.WHITE_CARPET,
        Material.LIGHT_GRAY_CARPET,
        Material.GRAY_CARPET,
        Material.BLACK_CARPET,
        Material.BROWN_CARPET,
        Material.RED_CARPET,
        Material.ORANGE_CARPET,
        Material.YELLOW_CARPET,
        Material.LIME_CARPET,
        Material.GREEN_CARPET,
        Material.CYAN_CARPET,
        Material.LIGHT_BLUE_CARPET,
        Material.BLUE_CARPET,
        Material.PURPLE_CARPET,
        Material.MAGENTA_CARPET,
        Material.PINK_CARPET,
        // Crops
        Material.BEETROOTS,
        Material.CARROTS,
        Material.WHEAT,
        // Rails
        Material.ACTIVATOR_RAIL,
        Material.DETECTOR_RAIL,
        Material.POWERED_RAIL,
        Material.RAIL,
        // Misc
        Material.FIRE,
        Material.SOUL_FIRE,
        Material.TRIPWIRE,
        Material.TRIPWIRE_HOOK,
        Material.HEAVY_WEIGHTED_PRESSURE_PLATE,
        Material.LIGHT_WEIGHTED_PRESSURE_PLATE,
        Material.LADDER,
        Material.LEVER,
        Material.POLISHED_BLACKSTONE_BUTTON,
        Material.POLISHED_BLACKSTONE_PRESSURE_PLATE,
        Material.STONE_BUTTON,
        Material.STONE_PRESSURE_PLATE,
        Material.COMPARATOR,
        Material.REDSTONE_TORCH,
        Material.TORCH,
        Material.WALL_TORCH,
        Material.SOUL_TORCH,
        Material.SOUL_WALL_TORCH,
        Material.REDSTONE_WALL_TORCH,
        Material.REDSTONE_WIRE,
        Material.REPEATER
    ));

    public static final Set<Material> WATER = new HashSet<>(Arrays.asList(
        Material.WATER,
        Material.BUBBLE_COLUMN,
        Material.SEAGRASS,
        Material.TALL_SEAGRASS,
        Material.KELP,
        Material.KELP_PLANT
    ));

    public static final Set<Material> CANT_PLACE_BLOCKS_ADJ_TO = new HashSet<>(Arrays.asList(
        Material.AIR,
        Material.CAVE_AIR,
        Material.SNOW,
        Material.VINE,
        Material.FERN,
        Material.LARGE_FERN,
        Material.SUGAR_CANE,
        // Material.TWISTING_VINES, // you can place blocks adjacent to these, right?
        // Material.WEEPING_VINES,
        Material.FIRE,
        Material.SOUL_FIRE
    ));

    public static final Set<Material> FALL = new HashSet<>(Arrays.asList(
        Material.AIR,
        Material.TALL_GRASS,
        Material.SNOW,
        Material.CAVE_AIR,
        Material.VINE,
        Material.FERN,
        Material.LARGE_FERN,
        Material.SUGAR_CANE,
        Material.TWISTING_VINES,
        Material.TWISTING_VINES_PLANT,
        Material.WEEPING_VINES,
        Material.WEEPING_VINES_PLANT,
        Material.SEAGRASS,
        Material.TALL_SEAGRASS,
        Material.KELP,
        Material.KELP_PLANT,
        Material.SUNFLOWER,
        Material.WATER,
        Material.BUBBLE_COLUMN
    ));

    public static final Set<Material> FENCE = new HashSet<>(concatTypes(new ArrayList<>(),
        Arrays.asList(Material.GLASS_PANE, Material.IRON_BARS), Arrays.asList(Fence.class, Wall.class)));

    public static final Set<Material> GATES = new HashSet<>(concatTypes(Gate.class));

    public static final Set<Material> OBSTACLES = new HashSet<>(concatTypes(Lists.newArrayList(
        Material.IRON_BARS,
        Material.CHAIN,
        Material.END_ROD,
        Material.LIGHTNING_ROD,
        Material.COBWEB,
        Material.SWEET_BERRY_BUSH,
        Material.FLOWER_POT,
        Material.GLASS_PANE
    ), Arrays.asList(), Arrays.asList(GlassPane.class), m -> m.name().startsWith("POTTED_")));

    //Notice: We exclude blocks that cannot exist without a solid block below (such as rails or crops)
    public static final Set<Material> NONSOLID = new HashSet<>(concatTypes(Lists.newArrayList(
        Material.COBWEB,
        Material.END_GATEWAY,
        Material.END_PORTAL,
        Material.NETHER_PORTAL,
        Material.CAVE_VINES_PLANT,
        Material.GLOW_LICHEN,
        Material.HANGING_ROOTS,
        Material.POWDER_SNOW,
        Material.SCULK_VEIN,
        Material.STRING,
        Material.TRIPWIRE_HOOK,
        Material.LADDER,
        Material.VINE,
        Material.SOUL_WALL_TORCH,
        Material.REDSTONE_WALL_TORCH,
        Material.WALL_TORCH,
        Material.WEEPING_VINES_PLANT,
        Material.WEEPING_VINES,
        Material.CAVE_VINES_PLANT,
        Material.CAVE_VINES
    ), Arrays.asList(), Arrays.asList(Switch.class, CoralWallFan.class, WallSign.class), m -> m.name().endsWith("_WALL_BANNER")));

    public static final Set<Material> LEAVES = new HashSet<>(concatTypes(Leaves.class));

    public static final Set<Material> INSTANT_BREAK = new HashSet<>(concatTypes(Lists.newArrayList(
        Material.TALL_GRASS,
        Material.SHORT_GRASS,
        Material.FERN,
        Material.LARGE_FERN,
        Material.KELP_PLANT,
        Material.DEAD_BUSH,
        Material.WHEAT_SEEDS,
        Material.POTATOES,
        Material.CARROTS,
        Material.BEETROOT_SEEDS,
        Material.PUMPKIN_STEM,
        Material.MELON_STEM,
        Material.SUGAR_CANE,
        Material.SWEET_BERRY_BUSH,
        Material.LILY_PAD,
        Material.DANDELION,
        Material.POPPY,
        Material.BLUE_ORCHID,
        Material.ALLIUM,
        Material.AZURE_BLUET,
        Material.RED_TULIP,
        Material.ORANGE_TULIP,
        Material.WHITE_TULIP,
        Material.PINK_TULIP,
        Material.OXEYE_DAISY,
        Material.CORNFLOWER,
        Material.LILY_OF_THE_VALLEY,
        Material.WITHER_ROSE,
        Material.SUNFLOWER,
        Material.LILAC,
        Material.ROSE_BUSH,
        Material.PEONY,
        Material.NETHER_WART,
        Material.FLOWER_POT,
        Material.AZALEA,
        Material.FLOWERING_AZALEA,
        Material.REPEATER,
        Material.COMPARATOR,
        Material.REDSTONE_WIRE,
        Material.REDSTONE_TORCH,
        Material.REDSTONE_WALL_TORCH,
        Material.TORCH,
        Material.WALL_TORCH,
        Material.SOUL_TORCH,
        Material.SOUL_WALL_TORCH,
        Material.SCAFFOLDING,
        Material.SLIME_BLOCK,
        Material.HONEY_BLOCK,
        Material.TNT,
        Material.TRIPWIRE,
        Material.TRIPWIRE_HOOK,
        Material.SPORE_BLOSSOM,
        Material.RED_MUSHROOM,
        Material.BROWN_MUSHROOM,
        Material.CRIMSON_FUNGUS,
        Material.WARPED_FUNGUS,
        Material.CRIMSON_ROOTS,
        Material.WARPED_ROOTS,
        Material.HANGING_ROOTS,
        Material.WEEPING_VINES,
        Material.WEEPING_VINES_PLANT,
        Material.TWISTING_VINES,
        Material.TWISTING_VINES_PLANT,
        Material.CAVE_VINES,
        Material.CAVE_VINES_PLANT,
        Material.SEA_PICKLE
    ), Arrays.asList(), Arrays.asList(Sapling.class, CoralWallFan.class), m -> m.name().endsWith("_CORAL_FAN") || m.name().endsWith("_CORAL")
        || m.name().startsWith("POTTED_")));

    private static List<Material> concatTypes(Class<?>... types) {
        return concatTypes(new ArrayList<>(), Arrays.asList(types));
    }

    private static List<Material> concatTypes(List<Material> materials, List<Class<?>> types) {
        return concatTypes(materials, Arrays.asList(), types);
    }

    private static List<Material> concatTypes(List<Material> materials, List<Material> exclusions, List<Class<?>> types) {
        return concatTypes(materials, exclusions, types, m -> false);
    }

    private static List<Material> concatTypes(List<Material> materials, List<Material> exclusions, List<Class<?>> types, Predicate<Material> otherFilter) {
        materials.addAll(Stream.of(Material.values()).filter(m -> (types.contains(m.data) || otherFilter.test(m))
            && !exclusions.contains(m) && !m.isLegacy()).toList());
        return materials;
    }

    /**
     * Checks for non-solid blocks that can hold an entity up.
     */
    public static boolean canStandOn(Material mat) {
        if(mat == Material.END_ROD || mat == Material.FLOWER_POT || mat == Material.REPEATER || mat == Material.COMPARATOR
            || mat == Material.SNOW || mat == Material.LADDER || mat == Material.VINE || mat == Material.SCAFFOLDING
            || mat == Material.AZALEA || mat == Material.FLOWERING_AZALEA || mat == Material.BIG_DRIPLEAF
            || mat == Material.CHORUS_FLOWER || mat == Material.CHORUS_PLANT || mat == Material.COCOA
            || mat == Material.LILY_PAD || mat == Material.SEA_PICKLE)
            return true;

        if(mat.name().endsWith("_CARPET"))
            return true;

        if(mat.name().startsWith("POTTED_"))
            return true;

        if((mat.name().endsWith("_HEAD") || mat.name().endsWith("_SKULL")) && !mat.name().equals("PISTON_HEAD"))
            return true;

        if(mat.data == Candle.class)
            return true;
        return false;
    }

    public static boolean canPlaceWater(Block block, Optional<Double> entityYPos) {
        if (isSolid(block.getType())) {
            if (block.getType() == Material.CHAIN && ((Chain)block.getBlockData()).getAxis() == Axis.Y
                && !((Chain)block.getBlockData()).isWaterlogged())
                return false;
            if ((block.getType().data == Leaves.class || block.getType() == Material.MANGROVE_ROOTS
                || block.getType() == Material.IRON_BARS || block.getType().name().endsWith("GLASS_PANE"))
                && !((Waterlogged)block.getBlockData()).isWaterlogged())
                return false;
            if (block.getType().data == Slab.class && ((Slab)block.getBlockData()).getType() == Slab.Type.TOP
                && !((Slab)block.getBlockData()).isWaterlogged())
                return false;
            if (block.getType().data == Stairs.class && ((Stairs)block.getBlockData()).getHalf() == Bisected.Half.TOP
                && !((Stairs)block.getBlockData()).isWaterlogged())
                return false;
            if (block.getType().data == Stairs.class && ((Stairs)block.getBlockData()).getHalf() == Bisected.Half.BOTTOM
                && !((Stairs)block.getBlockData()).isWaterlogged()
                && (!entityYPos.isPresent() || (int)entityYPos.get().doubleValue() != block.getLocation().getBlockY()))
                return false;
            if ((block.getType().data == Fence.class || block.getType().data == Wall.class)
                && !((Waterlogged)block.getBlockData()).isWaterlogged())
                return false;
            if (block.getType() == Material.LIGHTNING_ROD && !((LightningRod)block.getBlockData()).isWaterlogged()
                && (((LightningRod)block.getBlockData()).getFacing() == BlockFace.UP || ((LightningRod)block.getBlockData()).getFacing() == BlockFace.DOWN))
                return false;
            if (block.getType().data == TrapDoor.class && (((TrapDoor)block.getBlockData()).getHalf() == Half.TOP
                || (((TrapDoor)block.getBlockData()).getHalf() == Half.BOTTOM && ((TrapDoor)block.getBlockData()).isOpen()))
                && !((TrapDoor)block.getBlockData()).isWaterlogged())
                return false;
            return true;
        } else {
            if (block.getType().name().endsWith("_CARPET"))
                return true;
            if (block.getType().data == Candle.class)
                return true;
            if (block.getType().name().startsWith("POTTED_"))
                return true;
            if ((block.getType().name().endsWith("_HEAD") || block.getType().name().endsWith("_SKULL"))
                && !block.getType().name().equals("PISTON_HEAD"))
                return true;
            switch (block.getType()) {
                case SNOW:
                case AZALEA:
                case FLOWERING_AZALEA:
                case CHORUS_FLOWER:
                case CHORUS_PLANT:
                case COCOA:
                case LILY_PAD:
                case SEA_PICKLE:
                case END_ROD:
                case FLOWER_POT:
                case SCAFFOLDING:
                case COMPARATOR:
                case REPEATER:
                    return true;
                default:
                    break;
            }
        }
        return false;
    }

    public static boolean canPlaceTwistingVines(Block block) {
        if (isSolid(block.getType())) {
            if (block.getType().data == Leaves.class)
                return false;
            if (block.getType().name().endsWith("_CORAL_FAN") || block.getType().name().endsWith("_CORAL")
                || block.getType().name().endsWith("_CORAL_WALL_FAN"))
                return false;
            if (block.getType().name().endsWith("GLASS_PANE"))
                return false;
            if (block.getType().data == Slab.class && ((Slab)block.getBlockData()).getType() == Slab.Type.BOTTOM)
                return false;
            if (block.getType().data == Stairs.class && ((Stairs)block.getBlockData()).getHalf() == Bisected.Half.BOTTOM)
                return false;
            if (block.getType().data == Fence.class || block.getType().data == Wall.class)
                return false;
            if (block.getType().name().endsWith("_BANNER"))
                return false;
            if (block.getType().name().endsWith("_WALL_BANNER"))
                return false;
            if (block.getType().data == Bed.class)
                return false;
            if (block.getType().name().endsWith("CANDLE_CAKE"))
                return false;
            if (block.getType().data == Door.class)
                return false;
            if (block.getType().data == Gate.class)
                return false;
            if (block.getType() == Material.PISTON_HEAD && ((PistonHead)block.getBlockData()).getFacing() != BlockFace.UP)
                return false;
            if (block.getType().data == Piston.class && ((Piston)block.getBlockData()).getFacing() != BlockFace.DOWN
                && ((Piston)block.getBlockData()).isExtended())
                return false;
            if (block.getType().data == TrapDoor.class && (((TrapDoor)block.getBlockData()).getHalf() == Half.BOTTOM
                || ((TrapDoor)block.getBlockData()).isOpen()))
                return false;
            switch (block.getType()) {
                case POINTED_DRIPSTONE:
                case SMALL_AMETHYST_BUD:
                case MEDIUM_AMETHYST_BUD:
                case LARGE_AMETHYST_BUD:
                case AMETHYST_CLUSTER:
                case BAMBOO:
                case CACTUS:
                case DRAGON_EGG:
                case TURTLE_EGG:
                case CHAIN:
                case IRON_BARS:
                case LANTERN:
                case SOUL_LANTERN:
                case ANVIL:
                case BREWING_STAND:
                case CHEST:
                case ENDER_CHEST:
                case TRAPPED_CHEST:
                case ENCHANTING_TABLE:
                case GRINDSTONE:
                case LECTERN:
                case STONECUTTER:
                case BELL:
                case CAKE:
                case CAMPFIRE:
                case SOUL_CAMPFIRE:
                case CAULDRON:
                case COMPOSTER:
                case CONDUIT:
                case END_PORTAL_FRAME:
                case FARMLAND:
                case DAYLIGHT_DETECTOR:
                case HONEY_BLOCK:
                case HOPPER:
                case LIGHTNING_ROD:
                case SCULK_SENSOR:
                case SCULK_SHRIEKER:
                    return false;
                default:
            }
            return true;
        } else {
            switch (block.getType()) {
                case CHORUS_FLOWER:
                case SCAFFOLDING:
                case AZALEA:
                case FLOWERING_AZALEA:
                    return true;
                case SNOW:
                    return ((Snow)block.getBlockData()).getLayers() == 1 || ((Snow)block.getBlockData()).getLayers() == 8;
                default:
            }
        }
        return false;
    }

    public static boolean shouldReplace(Block block, double entityYPos, boolean nether) {
        if ((int)entityYPos != block.getLocation().getBlockY())
            return false;
        if (nether) {
            return false;
        } else {
            if (block.getType().name().endsWith("_CORAL_FAN") || block.getType().name().endsWith("_CORAL")
                || block.getType().name().endsWith("_CORAL_WALL_FAN"))
                return true;
            if (block.getType().data == Slab.class && ((Slab)block.getBlockData()).getType() == Slab.Type.BOTTOM)
                return true;
            if (block.getType().data == Stairs.class && !((Stairs)block.getBlockData()).isWaterlogged())
                return true;
            if (block.getType().data == Chain.class && !((Chain)block.getBlockData()).isWaterlogged())
                return true;
            if (block.getType().data == Candle.class)
                return true;
            if (block.getType().data == TrapDoor.class && !((TrapDoor)block.getBlockData()).isWaterlogged())
                return true;
            switch (block.getType()) {
                case POINTED_DRIPSTONE:
                case SMALL_AMETHYST_BUD:
                case MEDIUM_AMETHYST_BUD:
                case LARGE_AMETHYST_BUD:
                case AMETHYST_CLUSTER:
                case SEA_PICKLE:
                case LANTERN:
                case SOUL_LANTERN:
                case CHEST:
                case ENDER_CHEST:
                case TRAPPED_CHEST:
                case CAMPFIRE:
                case SOUL_CAMPFIRE:
                case CONDUIT:
                case LIGHTNING_ROD:
                case SCULK_SENSOR:
                case SCULK_SHRIEKER:
                    return true;
                default:
            }
            return false;
        }
    }

    /**
     * This set stores solid materials that are added by mods.
     */
    public static final Set<Material> SOLID_MATERIALS = new HashSet<>();

    public static boolean isSolid(Material mat) {
        return mat.isSolid() || SOLID_MATERIALS.contains(mat);
    }
}
