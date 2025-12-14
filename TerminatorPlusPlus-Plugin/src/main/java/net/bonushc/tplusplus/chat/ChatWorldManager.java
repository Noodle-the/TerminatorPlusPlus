package net.bonushc.tplusplus.chat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import net.bonushc.tplusplus.TerminatorPlusPlus;
import net.kyori.adventure.text.Component;

public class ChatWorldManager {
    // Constants
    private static final long MESSAGE_ABOVE_HEAD_LIFETIME_MS = 6_500;
    private static final long MESSAGE_ABOVE_HEAD_LIFETIME_TICKS = MESSAGE_ABOVE_HEAD_LIFETIME_MS * 20 / 1000;
    private static final int MESSAGE_MAX_COUNT = 3;
    private static final Material BOTTOM_ITEM = Material.POLISHED_BLACKSTONE_BUTTON;
    private static final Material TOP_ITEM = Material.POLISHED_BLACKSTONE_BUTTON;

    // Helper class
    private static class MessageEntity {
        // public final Component message;
        public final org.bukkit.entity.Entity entity;
        public final org.bukkit.entity.Entity spacer;
        public long deletionTime;
        public MessageEntity(/*String message, */org.bukkit.entity.Entity entity, org.bukkit.entity.Entity spacer, long deletionTime)
        {
            // this.message = message;
            this.entity = entity;
            this.spacer = spacer;
            this.deletionTime = deletionTime;
        }
        public void removeEntities() {
            if (entity != null) entity.remove();
            if (spacer != null) spacer.remove();
        }
    }

    // Instance variables
    private final Map<UUID, List<MessageEntity>> messageEntitiesMap;
    private long globalTicker;
    private boolean enabled;
    private int taskID;

    public ChatWorldManager() {
        this.messageEntitiesMap = new HashMap<UUID, List<MessageEntity>>();
        this.globalTicker = 0;
        this.enabled = false;
        this.taskID = -1;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;

        if (this.enabled)
            taskID = Bukkit.getScheduler().scheduleSyncRepeatingTask(
                TerminatorPlusPlus.getInstance(), this::tick, 0, 1);
        else if (taskID != -1)
            Bukkit.getScheduler().cancelTask(taskID);
    }

    public void deleteAllMessageEntities() {
        // Remove entities
        for (var mes : messageEntitiesMap.values()) {
            if (mes == null) continue;
            for (var me : mes) {
                if (me == null) continue;
                me.removeEntities();
            }
        }
        // Clear the cache of them
        messageEntitiesMap.clear();
    }

    public void createOverheadChatMessage(Entity chatter, Component message) {
        // Create the entity itself
        Location loc = chatter.getLocation();
        org.bukkit.entity.Item e = (org.bukkit.entity.Item)loc.getWorld().spawn(loc, org.bukkit.entity.Item.class);
        e.customName(message);
        e.setCustomNameVisible(true);
        e.setInvulnerable(true);
        e.setNoPhysics(true);
        e.setGravity(false);
        e.setPersistent(true);
        e.setPortalCooldown(Integer.MAX_VALUE);
        e.setUnlimitedLifetime(true);
        e.setCanMobPickup(false);
        e.setCanPlayerPickup(false);
        ItemStack item1 = new ItemStack(TOP_ITEM);
        ItemMeta meta1 = item1.getItemMeta();
        meta1.setCustomModelData(1111111); // invis in resource pack
        item1.setItemMeta(meta1);
        e.setItemStack(item1);

        // Create an invisible little thing for it to ride so it can be more spaced out
        org.bukkit.entity.Item e2 = (org.bukkit.entity.Item)loc.getWorld().spawn(loc, org.bukkit.entity.Item.class);
        e2.setInvulnerable(true);
        e2.setNoPhysics(true);
        e2.setGravity(false);
        e2.setPersistent(true);
        e2.setPortalCooldown(Integer.MAX_VALUE);
        e2.setUnlimitedLifetime(true);
        e2.setCanMobPickup(false);
        e2.setCanPlayerPickup(false);
        ItemStack item2 = new ItemStack(BOTTOM_ITEM);
        ItemMeta meta2 = item2.getItemMeta();
        meta2.setCustomModelData(1111111); // invis in resource pack
        item2.setItemMeta(meta2);
        e2.setItemStack(item2);
        
        // other good(?) items
        // Material.POLISHED_BLACKSTONE_BUTTON

        // Find the existing message entities
        UUID chatterUUID = chatter.getUniqueId();
        List<MessageEntity> messageEntities = messageEntitiesMap.getOrDefault(chatterUUID, null);
        // Or create the list if it doesn't exist
        if (messageEntities == null) {
            messageEntities = new ArrayList<MessageEntity>(MESSAGE_MAX_COUNT);
            messageEntitiesMap.put(chatterUUID, messageEntities);
        }

        // Remove the oldest message(s?) if there's too many
        for (int i = messageEntities.size() - 1; i >= MESSAGE_MAX_COUNT - 1; i--) {
            // Don't need to remove passengers because it's top-down
            messageEntities.get(i).removeEntities();
            messageEntities.remove(i);
        }

        // Make it ride the bot (and make any messages above it ride this one)
        chatter.addPassenger(e2);
        e2.addPassenger(e);
        if (messageEntities.size() >= 1)
            e.addPassenger(messageEntities.get(0).spacer);

        // Save it for later
        messageEntities.addFirst(new MessageEntity(/*message, */e, e2,
            globalTicker + MESSAGE_ABOVE_HEAD_LIFETIME_TICKS));

        // Make a little plink sound to add the "game feel" or whatever
        // var soundData = BotChatPrompt.getChatSound(this.chatPersonality);
        // loc.getWorld().playSound(loc, soundData.sound, 1f, soundData.basePitch + (float)Math.random() * 0.4f - 0.2f);
        // (it's generic now so it's just a constnat sound)
        loc.getWorld().playSound(loc, Sound.BLOCK_BEEHIVE_ENTER, 1f, 1.65f + (float)Math.random() * 0.4f - 0.2f);
    }

    public void tick() {
        UUID uuid;
        List<MessageEntity> mes;
        MessageEntity me;
        Entity mule;
        Entity chatter = null;
        int i;
        var entries = messageEntitiesMap.entrySet();
        Collection<Entry<UUID, List<MessageEntity>>> toRemove = new ArrayList<Entry<UUID, List<MessageEntity>>>();

        // Get all worlds to search
        List<World> worlds = Bukkit.getWorlds();

        // Check all chatter entities, to see if either their messages have expired
        //  or if the entity has died/doesn't exist anymore
        outerLoop:
        for (var entry : entries) {
            // Try to fetch the entity first
            uuid = entry.getKey();
            if (uuid == null)
                chatter = null;
            else {
                worldCheckLoop:
                for (i = 0; i < worlds.size(); i++) {
                    chatter = worlds.get(i).getEntity(uuid);
                    if (chatter != null)
                        break worldCheckLoop;
                }
            }
            mes = entry.getValue();
            // Remove it if no longer exists or doesn't have any current messages
            //  (the latter case should've alreadu had it removed, but whatever)
            if (chatter == null || 
                mes == null || mes.size() == 0)
            {
                toRemove.add(entry);
                continue outerLoop;
            }
            
            perChatterLoop:
            for (i = 0; i < mes.size(); i++) {
                me = mes.get(i);
    
                // Remove this message if it's expiration is upon us
                if (me.deletionTime <= globalTicker) {
                    // Make it not ride anything anymore before deleting it
                    mule = i == 0 ? chatter : mes.get(i - 1).entity;
                    mule.removePassenger(me.entity);
                    // And make whatever was riding it now ride what it was riding (if applicable)
                    if (mes.size() > i + 1)
                        mule.addPassenger(mes.get(i + 1).spacer);
                    // Remove entities & list entry
                    me.removeEntities();
                    mes.remove(i);
                    // so the loop still works
                    --i;
                    continue perChatterLoop;
                }
            }
        }
        entries.removeAll(toRemove);

        // Delete all the associated entites with the ones removed
        for (var removedEntry : toRemove) {
            for (var removedEntities : removedEntry.getValue()) {
                removedEntities.removeEntities();
            }
        }

        ++globalTicker;
    }
}
