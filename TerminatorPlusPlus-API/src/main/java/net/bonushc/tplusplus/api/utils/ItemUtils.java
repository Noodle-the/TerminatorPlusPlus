package net.bonushc.tplusplus.api.utils;

import org.bukkit.Material;

public class ItemUtils {

    public static double getRealAttackDamage(Material m) {
        if (m == null)
            return 1;
        // I, noodle, put all of these in-game values in
        switch (m) {
            default:
            case WOODEN_HOE:
            case STONE_HOE:
            case GOLDEN_HOE:
            case IRON_HOE:
            case DIAMOND_HOE:
            case NETHERITE_HOE:
                return 1;
            case WOODEN_PICKAXE:
            case GOLDEN_PICKAXE:
                return 2;
            case WOODEN_SHOVEL:
            case GOLDEN_SHOVEL:
                return 2.5;
            case STONE_PICKAXE:
                return 3;
            case STONE_SHOVEL:
                return 3.5;
            case WOODEN_SWORD:
            case GOLDEN_SWORD:
            case IRON_PICKAXE:
                return 4;
            case IRON_SHOVEL:
                return 4.5;
            case STONE_SWORD:
            case DIAMOND_PICKAXE:
                return 5;
            case DIAMOND_SHOVEL:
                return 5.5;
            case IRON_SWORD:
            case NETHERITE_PICKAXE:
                return 6;
            case NETHERITE_SHOVEL:
                return 6.5;
            case WOODEN_AXE:
            case GOLDEN_AXE:
            case DIAMOND_SWORD:
                return 7;
            case NETHERITE_SWORD:
                return 8;
            case STONE_AXE:
            case IRON_AXE:
            case DIAMOND_AXE:
                return 9;
            case NETHERITE_AXE:
                return 10;
        }
    }

    public static double getRebalancedAttackDamage(Material m) {
        if (m == null)
            return 1;
        // These are rebalanced mostly to make the axes scale more
        // (because in-game they're mostly balanced based on attack speed, which
        //  is more-or-less constant between the axes for the bots)
        switch (m) {
            default:
            case WOODEN_HOE:
            case STONE_HOE:
            case GOLDEN_HOE:
            case IRON_HOE:
            case DIAMOND_HOE:
            case NETHERITE_HOE:
                return 1;
            case WOODEN_PICKAXE:
            case GOLDEN_PICKAXE:
                return 2;
            case WOODEN_SHOVEL:
            case GOLDEN_SHOVEL:
                return 2.5;
            case STONE_PICKAXE:
                return 3;
            case STONE_SHOVEL:
                return 3.5;
            case WOODEN_SWORD:
            case GOLDEN_SWORD:
            case IRON_PICKAXE:
                return 4;
            case IRON_SHOVEL:
                return 4.5;
            case STONE_SWORD:
            case DIAMOND_PICKAXE:
                return 5;
            case DIAMOND_SHOVEL:
                return 5.5;
            case IRON_SWORD:
            case NETHERITE_PICKAXE:
            case WOODEN_AXE:
            case GOLDEN_AXE:
                return 6;
            case NETHERITE_SHOVEL:
                return 6.5;
            case DIAMOND_SWORD:
            case STONE_AXE:
                return 7;
            case NETHERITE_SWORD:
            case IRON_AXE:
                return 8;
            case DIAMOND_AXE:
                return 9;
            case NETHERITE_AXE:
                return 10;
        }
    }

    public static double getLegacyAttackDamage(Material m) {
        if (m == null)
            return 1;
        // These are the nonsense ones in the original plugin
        switch (m) {
            default:
                return 0.25;
            case WOODEN_SHOVEL:
            case GOLDEN_SHOVEL:
            case WOODEN_HOE:
            case GOLDEN_HOE:
            case STONE_HOE:
            case IRON_HOE:
            case DIAMOND_HOE:
            case NETHERITE_HOE:
                return 1;
            case WOODEN_PICKAXE:
            case GOLDEN_PICKAXE:
            case STONE_SHOVEL:
                return 2;
            case WOODEN_AXE:
            case GOLDEN_AXE:
            case STONE_PICKAXE:
            case IRON_SHOVEL:
                return 3;
            case WOODEN_SWORD:
            case GOLDEN_SWORD:
            case STONE_AXE:
            case IRON_PICKAXE:
            case DIAMOND_SHOVEL:
                return 4;
            case STONE_SWORD:
            case IRON_AXE:
            case DIAMOND_PICKAXE:
            case NETHERITE_SHOVEL:
                return 5;
            case IRON_SWORD:
            case DIAMOND_AXE:
            case NETHERITE_PICKAXE:
                return 6;
            case DIAMOND_SWORD:
            case NETHERITE_AXE:
                return 7;
            case NETHERITE_SWORD: // why does the sword do more damage than the fuckin' axe?
                return 8;
        }
    }
}
