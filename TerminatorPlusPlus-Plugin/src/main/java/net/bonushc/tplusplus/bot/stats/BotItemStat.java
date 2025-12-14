package net.bonushc.tplusplus.bot.stats;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import net.bonushc.tplusplus.api.utils.ColorUtils;

public abstract class BotItemStat extends BotStat {
    protected static class BotItemEnchant {
        public Enchantment enchant;
        public int maxLevel;
        public BotItemEnchant(Enchantment enchant, int maxLevel) {
            this.enchant = enchant;
            this.maxLevel = maxLevel;
        }
    }
    protected static class MaterialPool {
        public Material[] options;
        public MaterialPool(Material[] options) {
            this.options = options;
        }
    }
    protected static MaterialPool m(Material m) {
        return new MaterialPool(new Material[]{ m });
    }
    protected static MaterialPool m(Material m1, Material m2) {
        return new MaterialPool(new Material[]{ m1, m2 });
    }
    protected ItemStack generateBotItem(int itemLevel, MaterialPool[] materialPool, int enchantCount, BotItemEnchant[] possibleEnchants) {
        return generateBotItem(itemLevel, materialPool, enchantCount, possibleEnchants, 0f);
    }
    protected ItemStack generateBotItem(int itemLevel, MaterialPool[] materialPool, int enchantCount, BotItemEnchant[] possibleEnchants, float hue) {
        if (materialPool == null || materialPool.length == 0)
            return null;
        
        Random rand = new Random();
        int itemIndex = itemLevel;
        if (itemIndex < 0) itemIndex = 0;
        if (itemIndex > materialPool.length) itemIndex = 0;
        Material[] options = materialPool[itemIndex].options;
        ItemStack item = new ItemStack(options[rand.nextInt(options.length)]);

        // Possibly enchant item
        if (enchantCount > 0
            && item != null && !item.getType().equals(Material.AIR)
            && possibleEnchants != null && possibleEnchants.length > 0) {
                
            List<BotItemEnchant> enchantPool = new ArrayList<BotItemEnchant>(possibleEnchants.length);
            for (BotItemEnchant element : possibleEnchants)
                enchantPool.add(element);
            if (enchantCount > enchantPool.size())
                enchantCount = enchantPool.size();
            BotItemEnchant curr = null;
            int enchantLevel;

            for (int i = 0; i < enchantCount; i++) {
                curr = enchantPool.remove(rand.nextInt(enchantPool.size()));
                enchantLevel = 1;
                if (curr.maxLevel > 1)
                    enchantLevel = rand.nextInt(1, curr.maxLevel);
                item.addEnchantment(curr.enchant, enchantLevel);
            }
        }

        ItemMeta itemMetaData = item.getItemMeta();

        // Randomize their damage (only applicable once/if it drops)
        if (itemMetaData instanceof org.bukkit.inventory.meta.Damageable) {
            org.bukkit.inventory.meta.Damageable damageable = (org.bukkit.inventory.meta.Damageable)itemMetaData;
            int maxDamage = item.getType().getMaxDurability(); // damageable.getMaxDamage(); <-- this one just doesn't work at all, by the way
            int damage = (int)Math.round(rand.nextDouble(0.5, 0.9) * maxDamage);
            damageable.setDamage(Math.min(damage, maxDamage - 1));
        }
        
        // Dye them randomly if they're leather; why not?
        if (itemMetaData != null && itemMetaData instanceof LeatherArmorMeta) {
            ((LeatherArmorMeta)itemMetaData).setColor(ColorUtils.fromHSV(hue, rand.nextFloat(0.65f, 0.975f), rand.nextFloat(0.7f, 1.f)));
        }

        item.setItemMeta(itemMetaData);
        return item;
    }
}
