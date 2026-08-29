package net.bonushc.tplusplus.bot.stats;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import net.bonushc.tplusplus.api.Terminator;

// verbose but whatever
public class StatToolsAndWeapons extends BotItemStat {
    // this includes all tool levels (but not the lack of them)
    private static final int TOOL_TIERS = 5;
    private static final int MAX_LEVEL = TOOL_TIERS * 2;

    @Override
    public int getMaxLevel() { return MAX_LEVEL; }
    @Override
    public int getWeight() {
        if (getLevel() == 0)
            return 3_000; // REALLY important that it gets a base weapon & tools for mining
        return 1_200 - (int)(levelFactor() * 1_050);
    }

    private final static MaterialPool[] possibleSwords = new MaterialPool[] {
        m(Material.AIR),           m(Material.WOODEN_SWORD),  m(Material.STONE_SWORD),
        m(Material.IRON_SWORD),    m(Material.DIAMOND_SWORD), m(Material.NETHERITE_SWORD)
    };
    private final static BotItemEnchant[] possibleSwordEnchants = new BotItemEnchant[] {
        new BotItemEnchant(Enchantment.SHARPNESS, 2),
        new BotItemEnchant(Enchantment.KNOCKBACK, 2),
        new BotItemEnchant(Enchantment.FIRE_ASPECT, 1),
    };
    private final static MaterialPool[] possiblePickaxes = new MaterialPool[] {
        m(Material.AIR),           m(Material.WOODEN_PICKAXE),  m(Material.STONE_PICKAXE),
        m(Material.IRON_PICKAXE),  m(Material.DIAMOND_PICKAXE), m(Material.NETHERITE_PICKAXE)
    };
    private final static MaterialPool[] possibleAxes = new MaterialPool[] {
        m(Material.AIR),       m(Material.WOODEN_AXE),  m(Material.STONE_AXE),
        m(Material.IRON_AXE),  m(Material.DIAMOND_AXE), m(Material.NETHERITE_AXE)
    };
    private final static MaterialPool[] possibleShovels = new MaterialPool[] {
        m(Material.AIR),          m(Material.WOODEN_SHOVEL),  m(Material.STONE_SHOVEL),
        m(Material.IRON_SHOVEL),  m(Material.DIAMOND_SHOVEL), m(Material.NETHERITE_SHOVEL)
    };
    private final static MaterialPool[] possibleHoes = new MaterialPool[] {
        m(Material.AIR),       m(Material.WOODEN_HOE),  m(Material.STONE_HOE),
        m(Material.IRON_HOE),  m(Material.DIAMOND_HOE), m(Material.NETHERITE_HOE)
    };
    private final static BotItemEnchant[] possibleToolEnchants = new BotItemEnchant[] {
        new BotItemEnchant(Enchantment.EFFICIENCY, 3),
    };

    private ItemStack overrideSword = null;
    private ItemStack overridePick = null;
    private ItemStack overrideAxe = null;
    private ItemStack overrideShovel = null;
    private ItemStack overrideHoe = null;

    public void setOverrideSword(ItemStack item)  { this.overrideSword = item; }
    public void setOverridePick(ItemStack item)   { this.overridePick = item; }
    public void setOverrideAxe(ItemStack item)    { this.overrideAxe = item; }
    public void setOverrideShovel(ItemStack item) { this.overrideShovel = item; }
    public void setOverrideHoe(ItemStack item)    { this.overrideHoe = item; }

    public void generateToolsAndWeapons(Terminator bot) {
        // index in tool arrays (doubles up for all except the first)
        int toolLevel = (this.getLevel() + 1) / 2;

        // second level of each one allows enchants (but not the no tools one, obviously)
        boolean enchant = this.getLevel() > 0 && (this.getLevel() % 2 == 0);
        int enchants = enchant ? 1 : 0;

        // Instantiate them
        bot.setSword(   overrideSword != null ? overrideSword : generateBotItem(toolLevel, possibleSwords, enchants, possibleSwordEnchants));
        bot.setPickaxe( overridePick != null ? overridePick : generateBotItem(toolLevel, possiblePickaxes, enchants, possibleToolEnchants));
        bot.setAxe(     overrideAxe != null ? overrideAxe : generateBotItem(toolLevel, possibleAxes, enchants, possibleToolEnchants));
        bot.setShovel(  overrideShovel != null ? overrideShovel : generateBotItem(toolLevel, possibleShovels, enchants, possibleToolEnchants));
        bot.setHoe(     overrideHoe != null ? overrideHoe : generateBotItem(toolLevel, possibleHoes, enchants, possibleToolEnchants));
    }
}
