package net.nuggetmc.tplus.bot.stats;

import net.nuggetmc.tplus.api.Terminator;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

// verbose but whatever
public class StatToolsAndWeapons extends BotItemStat {
    // this includes all tool levels (but not the lack of them)
    private static final int TOOL_TIERS = 5;
    private static final int MAX_LEVEL = TOOL_TIERS * 2;

    @Override
    public int getMaxLevel() { return MAX_LEVEL; }

    private final static Material[] possibleSwords = new Material[] {
        Material.AIR,           Material.WOODEN_SWORD,  Material.STONE_SWORD,
        Material.IRON_SWORD,    Material.DIAMOND_SWORD, Material.NETHERITE_SWORD
    };
    private final static BotItemEnchant[] possibleSwordEnchants = new BotItemEnchant[] {
        new BotItemEnchant(Enchantment.SHARPNESS, 2),
        new BotItemEnchant(Enchantment.KNOCKBACK, 2),
        new BotItemEnchant(Enchantment.FIRE_ASPECT, 1),
    };
    private final static Material[] possiblePickaxes = new Material[] {
        Material.AIR,           Material.WOODEN_PICKAXE,  Material.STONE_PICKAXE,
        Material.IRON_PICKAXE,  Material.DIAMOND_PICKAXE, Material.NETHERITE_PICKAXE
    };
    private final static Material[] possibleAxes = new Material[] {
        Material.AIR,       Material.WOODEN_AXE,  Material.STONE_AXE,
        Material.IRON_AXE,  Material.DIAMOND_AXE, Material.NETHERITE_AXE
    };
    private final static Material[] possibleShovels = new Material[] {
        Material.AIR,          Material.WOODEN_SHOVEL,  Material.STONE_SHOVEL,
        Material.IRON_SHOVEL,  Material.DIAMOND_SHOVEL, Material.NETHERITE_SHOVEL
    };
    private final static Material[] possibleHoes = new Material[] {
        Material.AIR,       Material.WOODEN_HOE,  Material.STONE_HOE,
        Material.IRON_HOE,  Material.DIAMOND_HOE, Material.NETHERITE_HOE
    };
    private final static BotItemEnchant[] possibleToolEnchants = new BotItemEnchant[] {
        new BotItemEnchant(Enchantment.EFFICIENCY, 3),
    };

    public void generateToolsAndWeapons(Terminator bot) {
        // index in tool arrays (doubles up for all except the first)
        int toolLevel = (this.getLevel() + 1) / 2;

        // second level of each one allows enchants (but not the no tools one, obviously)
        boolean enchant = this.getLevel() > 0 && (this.getLevel() % 2 == 0);
        int enchants = enchant ? 1 : 0;

        // Instantiate them
        bot.setSword(   generateBotItem(toolLevel, possibleSwords, enchants, possibleSwordEnchants));
        bot.setPickaxe( generateBotItem(toolLevel, possiblePickaxes, enchants, possibleToolEnchants));
        bot.setAxe(     generateBotItem(toolLevel, possibleAxes, enchants, possibleToolEnchants));
        bot.setShovel(  generateBotItem(toolLevel, possibleShovels, enchants, possibleToolEnchants));
        bot.setHoe(     generateBotItem(toolLevel, possibleHoes, enchants, possibleToolEnchants));
    }
}
