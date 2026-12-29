package net.bonushc.tplusplus.bot.stats;

import java.util.Random;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.utils.ColorUtils;

// verbose but whatever
public class StatArmor extends BotItemStat {
    // this includes all armor levels (but not the lack of it)
    private static final int ARMOR_TIERS = 6;
    private static final int MAX_LEVEL = ARMOR_TIERS * 2;

    @Override
    public int getMaxLevel() { return MAX_LEVEL; }
    @Override
    public int getWeight() { return 1_000 - (int)(levelFactor() * 900); }

    private final static MaterialPool[] possibleHelmets = new MaterialPool[] {
        m(Material.AIR),        m(Material.LEATHER_HELMET), m(Material.GOLDEN_HELMET),
        m(Material.GOLDEN_HELMET, Material.IRON_HELMET),    m(Material.IRON_HELMET),
        m(Material.IRON_HELMET,   Material.DIAMOND_HELMET), m(Material.DIAMOND_HELMET)
    };
    private final static MaterialPool[] possibleChestplates = new MaterialPool[] {
        m(Material.AIR),            m(Material.LEATHER_CHESTPLATE), m(Material.GOLDEN_CHESTPLATE),
        m(Material.GOLDEN_CHESTPLATE, Material.IRON_CHESTPLATE),    m(Material.IRON_CHESTPLATE),
        m(Material.IRON_CHESTPLATE,   Material.DIAMOND_CHESTPLATE), m(Material.DIAMOND_CHESTPLATE)
    };
    private final static MaterialPool[] possibleLeggings = new MaterialPool[] {
        m(Material.AIR),          m(Material.LEATHER_LEGGINGS), m(Material.GOLDEN_LEGGINGS),
        m(Material.GOLDEN_LEGGINGS, Material.IRON_LEGGINGS),    m(Material.IRON_LEGGINGS),
        m(Material.IRON_LEGGINGS,   Material.DIAMOND_LEGGINGS), m(Material.DIAMOND_LEGGINGS)
    };
    private final static MaterialPool[] possibleBoots = new MaterialPool[] {
        m(Material.AIR),       m(Material.LEATHER_BOOTS), m(Material.GOLDEN_BOOTS),
        m(Material.GOLDEN_BOOTS, Material.IRON_BOOTS),    m(Material.IRON_BOOTS),
        m(Material.IRON_BOOTS,   Material.DIAMOND_BOOTS), m(Material.DIAMOND_BOOTS)
    };
    private final static BotItemEnchant[] possibleArmorEnchants = new BotItemEnchant[] {
        new BotItemEnchant(Enchantment.PROTECTION, 2),
        new BotItemEnchant(Enchantment.FIRE_PROTECTION, 4),
        new BotItemEnchant(Enchantment.PROJECTILE_PROTECTION, 4),
        new BotItemEnchant(Enchantment.THORNS, 2),
    };

    private ItemStack overrideHelmet = null;
    private ItemStack overrideChestplate = null;
    private ItemStack overrideLeggings = null;
    private ItemStack overrideBoots = null;
    private boolean canDowngradeForBuffs = true;

    public void setOverrideHelmet(ItemStack item)       { this.overrideHelmet = item; }
    public void setOverrideChestplate(ItemStack item)   { this.overrideChestplate = item; }
    public void setOverrideLeggings(ItemStack item)     { this.overrideLeggings = item; }
    public void setOverrideBoots(ItemStack item)        { this.overrideBoots = item; }
    public void setCanDowngradeForBuffs(boolean val)    { this.canDowngradeForBuffs = val; }

    public void generateArmor(Terminator bot, boolean wantsToBeInvis) {
        Random rand = new Random();
        int effectiveLevel = this.getLevel();
        
        // Generate which armor pieces will actually be worn
        boolean genHelmet = true, genChestplate = true, genLeggings = true, genBoots = true;
        if (canDowngradeForBuffs && (wantsToBeInvis || (effectiveLevel <= MAX_LEVEL - 1 && rand.nextFloat() < 0.2f))) {
            genHelmet = false;
            effectiveLevel += 1;
        }
        if (canDowngradeForBuffs && (wantsToBeInvis || (effectiveLevel <= MAX_LEVEL - 1 && rand.nextFloat() < 0.15f))) {
            genLeggings = false;
            effectiveLevel += 1; // should be like 1.5 but we're working with ints here
        }
        if (canDowngradeForBuffs && (wantsToBeInvis || (effectiveLevel <= MAX_LEVEL - 1 && rand.nextFloat() < 0.15f))) {
            genBoots = false;
            effectiveLevel += 1;
        }
        if (canDowngradeForBuffs && (wantsToBeInvis || (effectiveLevel <= MAX_LEVEL - 2 && rand.nextFloat() < 0.1f))) {
            genChestplate = false;
            effectiveLevel += 2;
        }

        // Do some extra stuff if we have enough free points & roll the chance
        // (this isn't considered a "downgrade for buffs" because it's fun if it happens in the raid)
        if (effectiveLevel >= 2 && rand.nextFloat() < 0.07f) {
            // go down 1.5 full armor levels to get a totem
            effectiveLevel = Math.max(effectiveLevel - 3, 0); // intentionally gives grace factor of 1
            bot.setItemOffhand(new ItemStack(Material.TOTEM_OF_UNDYING));
        }
        
        // index in armor arrays (doubles up for all except the first)
        int armorLevel = (effectiveLevel + 1) / 2;
        // second level of each one allows enchants (but not the no tools one, obviously)
        boolean enchant = effectiveLevel > 0 && (effectiveLevel % 2 == 0);
        int enchants = enchant ? 1 : 0;

        // Generate & set them
        float hue = ColorUtils.getHueNormalized(bot.getChatMessageColor()) * 360.0f;
        if (overrideHelmet != null)
            bot.setItem(overrideHelmet, EquipmentSlot.HEAD);
        else {
            if (genHelmet)
                bot.setItem(generateBotItem(armorLevel, possibleHelmets, enchants, possibleArmorEnchants, hue), EquipmentSlot.HEAD);
        }
        if (overrideChestplate != null)
            bot.setItem(overrideChestplate, EquipmentSlot.CHEST);
        else {
            if (genChestplate)
                bot.setItem(generateBotItem(armorLevel, possibleChestplates, enchants, possibleArmorEnchants, hue), EquipmentSlot.CHEST);
        }
        if (overrideLeggings != null)
            bot.setItem(overrideLeggings, EquipmentSlot.LEGS);
        else {
            if (genLeggings)
                bot.setItem(generateBotItem(armorLevel, possibleLeggings, enchants, possibleArmorEnchants, hue), EquipmentSlot.LEGS);
        }
        if (overrideBoots != null)
            bot.setItem(overrideBoots, EquipmentSlot.FEET);
        else {
            if (genBoots)
                bot.setItem(generateBotItem(armorLevel, possibleBoots, enchants, possibleArmorEnchants, hue), EquipmentSlot.FEET);
        }
    }
}
