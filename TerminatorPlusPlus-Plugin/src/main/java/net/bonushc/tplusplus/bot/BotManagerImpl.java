package net.bonushc.tplusplus.bot;

import net.bonushc.tplusplus.TerminatorPlusPlus;
import net.bonushc.tplusplus.api.BotManager;
import net.bonushc.tplusplus.api.NaturalSpawner;
import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.Terminator.Panache;
import net.bonushc.tplusplus.api.Terminator.Temperment;
import net.bonushc.tplusplus.api.agent.Agent;
import net.bonushc.tplusplus.api.agent.legacyagent.LegacyAgent;
import net.bonushc.tplusplus.api.event.BotDeathEvent;
import net.bonushc.tplusplus.api.extras.NamingHelper.NamePair;
import net.bonushc.tplusplus.api.utils.ColorUtils;
import net.bonushc.tplusplus.api.utils.PlayerUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils;
import net.bonushc.tplusplus.botspawning.NaturalBotSpawner;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.potion.PotionEffectTypeCategory;
import org.bukkit.util.Vector;

import com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent;

import io.papermc.paper.event.player.AsyncChatEvent;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.stream.Collectors;

import static java.util.Map.entry;

public class BotManagerImpl extends BotManager implements Listener {

    private final Agent agent;
    private final NaturalBotSpawner natBotSpawner;
    private final Map<UUID, Terminator> bots;
    private final NumberFormat numberFormat;
    private static final int DEATH_GLOAT_TRACKER_BUFFER_SIZE = 4;
    private final List<List<UUID>> deathGloatTrackers;
    private int deathGloatTrackerI;

    public boolean joinMessages = false;
    private boolean mobTarget = false;
    private boolean addPlayerList = false;

    public BotManagerImpl() {
        this.agent = new LegacyAgent(this, TerminatorPlusPlus.getInstance());
        this.natBotSpawner = new NaturalBotSpawner(this, TerminatorPlusPlus.getInstance());
        this.bots = new ConcurrentHashMap<UUID, Terminator>(); //should fix concurrentmodificationexception
        this.numberFormat = NumberFormat.getInstance(Locale.US);
        deathGloatTrackers = new ArrayList<List<UUID>>(DEATH_GLOAT_TRACKER_BUFFER_SIZE);
        for (int i = 0; i < DEATH_GLOAT_TRACKER_BUFFER_SIZE; ++i) {
            deathGloatTrackers.add(new ArrayList<UUID>());
        }
        this.deathGloatTrackerI = 0;

        super.setInstance(this);
    }

    @Override
    public Collection<Terminator> fetch() {
        return bots.values();
    }

    @Override
    public void add(Terminator bot) {
        if (joinMessages) {
            // Bukkit.broadcastMessage(ChatColor.YELLOW + (bot.getBotName() + " joined the game"));
            Bukkit.broadcast(Component.text("<yellow>" + bot.getBotName() + " joined the game"));
        }

        bots.put(bot.getBukkitEntity().getUniqueId(), bot);
    }

    @Override
    public Terminator getFirst(String name, Location target) {
        if (target != null) {
            Terminator closest = null;
            for (Terminator bot : bots.values()) {
                if (name.equals(bot.getBotName())
                    && (closest == null
                        || WorldUtils.realDistanceSquared(target, bot.getLocation())
                         < WorldUtils.realDistanceSquared(target, closest.getLocation())))
                {
                    closest = bot;
                }
            }
            return closest;
        }
        for (Terminator bot : bots.values()) {
            if (name.equals(bot.getBotName())) {
                return bot;
            }
        }

        return null;
    }

    @Override
    public List<String> fetchNames() {
        return bots.values().stream().map(terminator -> {
            if (terminator instanceof Bot bot) return bot.getName().getString();
            else return terminator.getBotName();
        }).collect(Collectors.toList());
    }

    @Override
    public LoadedNamePair fetchNamesSeparate() {
        List<String> loaded = new ArrayList<String>(), unloaded = new ArrayList<String>();
        bots.values().forEach((t) -> {
            String name = t instanceof Bot bot
                ? bot.getName().getString()
                : t.getBotName();
            if (t.getLocation().isChunkLoaded())
                loaded.add(name);
            else
                unloaded.add(name);
        });
        return new LoadedNamePair(loaded, unloaded);
    }

    // @Override
    // public Terminator createBot(Location loc, String name, String skin, String sig) {
    //     return Bot.createBot(loc, name, new String[]{skin, sig}, 0, null, null);
    // }

    // @Override
    // public Terminator createBot(Location loc, String name, String skin, String sig, int level, Temperment temperment, Panache panache) {
    //     return Bot.createBot(loc, name, new String[]{skin, sig}, level, temperment, panache);
    // }

    @Override
    public Agent getAgent() {
        return agent;
    }

    @Override
    public NaturalSpawner getNatSpawner() {
        return natBotSpawner;
    }

    public NaturalBotSpawner getNatBotSpawner() {
        return natBotSpawner;
    }

    @Override
    public Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location loc) {
        return createBots(sender, names, n, loc, 0, null, null);
    }

    @Override
    public Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location loc, int skillPoints) {
        return createBots(sender, names, n, loc, skillPoints, null, null);
    }

    @Override
    public Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location loc, int skillPoints, Temperment temperment, Panache panache) {
        return createBots(sender, names, n, loc, skillPoints, temperment, panache, true);
    }

    @Override
    public Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location location,
        int skillPoints, Temperment temperment, Panache panache, boolean spawnParticles)
    {
        long timestamp = System.currentTimeMillis();

        if (n < 1) n = 1;

        // Pre-calc personality stuff if there's only one (just for logging)
        if (n == 1) {
            if (temperment == null)
                temperment = Terminator.getRandomTemperment(skillPoints);
            if (panache == null)
                panache = Terminator.getRandomPanache(skillPoints);
        }

        if (sender != null) {
            String message = "Creating " + (n == 1 ? "new bot" : "<red>" + numberFormat.format(n) + "<reset>" + " new bots")
                    + " with name " + "<green>" + names.getDisplayName().replace("%", "<light_purple>%" + "<reset>")
                    + (names.isSkinSpecifiedByName() ? "<reset>" + " and skin " + "<green>" + names.getSkinName() : "")
                    + "<reset>, skill points <green>" + skillPoints + "<reset> and Temperment <green>"
                    + (temperment == null ? "unspecified" : temperment.name()) + "<reset> and Panache <green>"
                    + (panache == null ? "unspecified" : panache.name()) + "<reset>...";
            sender.sendRichMessage(message);
        }

        Set<Terminator> bots;
        if (location != null) {
            bots = createBots(location, names, n, skillPoints, temperment, panache, spawnParticles);
        } else {
            if (sender instanceof Player player)
                bots = createBots(player.getLocation(), names, n, skillPoints, temperment, panache, spawnParticles);
            else {
                Location l = new Location(Bukkit.getWorlds().get(0), 0, 0, 0);
                if (sender != null)
                    // sender.sendMessage(ChatColor.RED + "No location specified, defaulting to " + l + ".");
                    sender.sendRichMessage("<red>No location specified, defaulting to " + l.getX() + ", " + l.getY() + ", " + l.getZ() + ".");
                bots = createBots(l, names, n, skillPoints, temperment, panache, spawnParticles);
            }
        }

        if (sender != null)
            // sender.sendMessage("Process completed (" + ChatColor.RED + ((System.currentTimeMillis() - timestamp) / 1000D) + "s" + ChatColor.RESET + ").");
            sender.sendRichMessage("Process completed (<red>" + ((System.currentTimeMillis() - timestamp) / 1000D) + "s<reset>).");

        return bots;
    }

    @Override
    public Set<Terminator> createBots(Location loc, NamePair names, int n) {
        return createBots(loc, names, n, 0, null, null, true, null);
    }

    @Override
    public Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints) {
        return createBots(loc, names, n, skillPoints, null, null, true, null);
    }

    @Override
    public Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints, Temperment temperment, Panache panache) {
        return createBots(loc, names, n, skillPoints, temperment, panache, true, null);
    }

    @Override
    public Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints,
        Temperment temperment, Panache panache, boolean spawnParticles)
    {
        return createBots(loc, names, n, skillPoints, temperment, panache, spawnParticles, null);
    }

    @Override
    public Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints,
        Temperment temperment, Panache panache, boolean spawnParticles, Object extraData)
    {
        Set<Terminator> bots = new HashSet<>();
        World world = loc.getWorld();

        double f = n < 100 ? .004 * n : .4;
        NamePair newNamePair;

        Bot.StatSpecification statSpecs = null;
        if (extraData instanceof Bot.StatSpecification b)
            statSpecs = b;

        for (int i = 0; i < n; i++) {
            newNamePair = names.shallowCopy();
            newNamePair.setDisplayName(newNamePair.getDisplayName().replace("%", String.valueOf(i)));
            Bot bot = statSpecs != null
                ? Bot.createBot(loc, newNamePair, skillPoints, temperment, panache, statSpecs)
                : Bot.createBot(loc, newNamePair, skillPoints, temperment, panache);

            if (i >= 1) {
                bot.setVelocity(randomVelocity().multiply(f));
            }

            bots.add(bot);
        }

        if (spawnParticles && world != null) {
            world.spawnParticle(Particle.CLOUD, loc, 100, 1, 1, 1, 0.5);
        }

        return bots;
    }

    private Vector randomVelocity() {
        return new Vector(Math.random() - 0.5, 0.5, Math.random() - 0.5).normalize();
    }

    @Override
    public void remove(Terminator bot) {
        bots.remove(bot.getBukkitEntity().getUniqueId());
    }

    @Override
    public void reset() {
        // Remove all the bots
        if (!bots.isEmpty()) {
            bots.values().forEach(Terminator::removeBot);
            bots.clear();
        }

        // Stop any queued tasks
        agent.stopAllTasks();

        // Remove any message entities if they're still there
        TerminatorPlusPlus.getInstance().getChatWorldManager().deleteAllMessageEntities();
    }


    @Override
    public Terminator getBot(Player player) { // potentially memory intensive
        return bots.get(player.getUniqueId());
    }

    @Override
    public Terminator getBot(UUID uuid) {
        return bots.get(uuid);
    }

    @Override
    public int getBotCount() {
        return bots.size();
    }

    @Override
    public void forEachBot(java.util.function.Consumer<? super Terminator> task) {
        bots.values().forEach(task);
    }

    @Override
    public boolean hasBeenDeathGloated(UUID entityUUID) {
        for (int i = 0; i < deathGloatTrackers.size(); ++i) {
            if (deathGloatTrackers.get(i).contains(entityUUID))
                return true;
        }
        return false;
    }

    @Override
    public int ticksSinceBeenDeathGloated(UUID entityUUID) {
        for (int wrapped, i = 0; i < deathGloatTrackers.size(); ++i) {
            wrapped = (deathGloatTrackerI + i) % deathGloatTrackers.size();
            if (deathGloatTrackers.get(wrapped).contains(entityUUID))
                return wrapped;
        }
        return -1;
    }
    
    @Override
    public void declareDeathGloated(UUID entityUUID) {
        deathGloatTrackers.get(deathGloatTrackerI).add(entityUUID);
    }
    
    @Override
    public void tickDeathGloats() {
        // step onwards to next last used list
        deathGloatTrackerI = (deathGloatTrackerI + 1) % deathGloatTrackers.size();
        deathGloatTrackers.get(deathGloatTrackerI).clear();
    }

    @Override
    public boolean isMobTarget() {
        return mobTarget;
    }

    @Override
    public void setMobTarget(boolean mobTarget) {
        this.mobTarget = mobTarget;
    }

    @Override
    public boolean addToPlayerList() {
        return addPlayerList;
    }

    @Override
    public void setAddToPlayerList(boolean addPlayerList) {
        this.addPlayerList = addPlayerList;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        ServerGamePacketListenerImpl connection = ((CraftPlayer) event.getPlayer()).getHandle().connection;
        bots.values().forEach(bot -> bot.renderBot(connection, true));
    }

    @EventHandler
    public void onPotionSplashEvent(PotionSplashEvent event) {
        // Check if a bot threw the potion
        var thrownPotion = event.getEntity();
        if (thrownPotion == null)
            return;
        var source = thrownPotion.getShooter();
        if (source == null ||
            !(source instanceof Player p) ||
            !PlayerUtils.isBot(p))
            return;
        // Confirm that the effect is harmful
        boolean isHarmful = false;
        for (var effect : thrownPotion.getEffects()) {
            if (effect.getType().getCategory().equals(PotionEffectTypeCategory.HARMFUL)) {
                isHarmful = true;
                break;
            }
        }
        if (!isHarmful)
            return;
        // Prevent them from harming other bots
        for (var entity : event.getAffectedEntities()) {
            if (!PlayerUtils.isBot(entity))
                continue;
            event.setIntensity(entity, 0.0);
        }
    }

    @EventHandler
    public void onPlayerChat(AsyncChatEvent event) {
        final Player player = event.getPlayer();
        if (PlayerUtils.isBot(player))
            return;
        final Component message = event.message();
        final boolean isGhost = player.getGameMode().equals(GameMode.SPECTATOR);
        final boolean proximity = TerminatorPlusPlus.isBotChatProximity();
        final boolean colored = TerminatorPlusPlus.isChatColored();
        String identifyingName = player.getName();
        final TextColor playerColor = colored
            ? ColorUtils.getTextColorFromUsername(identifyingName)
            : null;

        // Cancel event & send individually (only if it has to edit it though)
        if (proximity || colored) {
            // Compose the full message
            Component fullChatMessage = Component.text('<' + player.getName() + "> ");
            if (colored) {
                // Ghost names are grayed out a bit
                if (isGhost)
                    fullChatMessage = fullChatMessage.color(NamedTextColor.GRAY);
                fullChatMessage = fullChatMessage.append(message.color(playerColor));
            }
            else
                fullChatMessage = fullChatMessage.append(message);
            final Component finalChatMessage = fullChatMessage;
            
            // Schedule it because getNearbyPlayers is synchronous only
            Bukkit.getScheduler().runTask(TerminatorPlusPlus.getInstance(), () -> {
                // If not proximity chat, just send it to everyone
                if (!proximity) {
                    Bukkit.getOnlinePlayers().forEach((Player p) -> {
                        if (PlayerUtils.isBot(p))
                            return;
                        p.sendMessage(finalChatMessage);
                    });
                    return;
                }
                // Otherwise, we gotta do a distance check
                for (Player p : player.getLocation().getNearbyPlayers(
                    TerminatorPlusPlus.PROXIMITY_CHAT_DISTANCE_PLAYERS))
                {
                    // (if enabled, ghosts can only send messages to ghosts)
                    if (!TerminatorPlusPlus.areSpectatorMessagesLocal()
                        || !isGhost || p.getGameMode() == GameMode.SPECTATOR)
                        p.sendMessage(finalChatMessage);
                }
            });
            event.setCancelled(true);
        }

        // Make the message also go above the player's head if enabled
        // (but ghosts can't do that for obvious reasons)
        if (TerminatorPlusPlus.doBotsTalkAboveHeads() && !isGhost) {
            // Generate a consistent color based on the player's name
            
            // Schedule it because this is an async function
            Bukkit.getScheduler().runTask(TerminatorPlusPlus.getInstance(), () -> {
                // Just let the manager put it above the player's head
                TerminatorPlusPlus.getInstance().getChatWorldManager()
                    .createOverheadChatMessage(player, message.color(playerColor));
            });
        }

        // Do a check for nearby bots (but only really nearby), because they may want to reply
        if (!isGhost) {
            final Location loc = player.getLocation();
            var nearbyBots = new PriorityQueue<Entry<Terminator, Double>>(new BotDistComparator());
            for (Terminator t : this.bots.values()) {
                double dist = WorldUtils.realDistance(loc, t.getLocation());
                if (dist > TerminatorPlusPlus.PROXIMITY_CHAT_DISTANCE_PLAYERS * 0.75 ||
                    dist > TerminatorPlusPlus.PROXIMITY_CHAT_DISTANCE_BOTS)
                    continue; // proximity dist used even when not proximity. that's okay.
                nearbyBots.add(entry(t, dist));
            }
            // Poll the nearest (max of 2) that are willing to speak on this matter
            if (!nearbyBots.isEmpty()) {
                int probablySpoken = 0;
                String messageStr = ((TextComponent)message).content().toLowerCase();
                do {
                    if (nearbyBots.remove().getKey().tryRespondToPlayerConversation(player, messageStr))
                        ++probablySpoken;
                } while (!nearbyBots.isEmpty()
                    && probablySpoken < 2);
            }
        }   
    }
    // Helper used in a couple other places
    private static class BotDistComparator implements Comparator<Entry<Terminator, Double>> {
        @Override
        public int compare(Entry<Terminator, Double> e1, Entry<Terminator, Double> e2) {
            return e1.getValue().compareTo(e2.getValue());
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        
        // Proximity death messages for bots
        Player player = event.getEntity();
        Terminator bot = getBot(player);
        if (bot != null) {
            // Call bot-specific death functions
            agent.onBotDeath(new BotDeathEvent(event, bot));

            // Only send the death message to nearby players if proximity chat is on
            World w = bot.getLocation().getWorld();
            if (w.getGameRuleValue(GameRule.SHOW_DEATH_MESSAGES)
                && TerminatorPlusPlus.isBotChatProximity())
            {
                // Cancel the normal message
                Component deathMessage = event.deathMessage();
                event.deathMessage(null);
    
                // Send it to nearby players
                Location deathLoc = event.getPlayer().getLocation();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (PlayerUtils.isBot(p))
                        continue;
                    if (WorldUtils.realDistance(deathLoc, p.getLocation())
                        <= TerminatorPlusPlus.DEATH_MESSAGE_DISTANCE_BOTS)
                        p.sendMessage(deathMessage);
                }
            }
        }
        else if (TerminatorPlusPlus.doBotsTalk() && !PlayerUtils.isInvincible(player.getGameMode())) {
            // Check back in two ticks, and if nobody's gloated yet, well, someone's gotta do it.
            final UUID deadUUID = player.getUniqueId();
            final Location deathLoc = player.getLocation();
            Bukkit.getScheduler().runTaskLater(TerminatorPlusPlus.getInstance(), () -> {
                if (this.hasBeenDeathGloated(deadUUID))
                    return;

                // Find the nearest bot able to talk
                double tempDist;
                double dist =
                    (TerminatorPlusPlus.doBotsTalkInChat()
                    && !TerminatorPlusPlus.doBotsTalkAboveHeads()
                    && TerminatorPlusPlus.isBotChatProximity())
                    ? TerminatorPlusPlus.PROXIMITY_CHAT_DISTANCE_BOTS
                    : Double.POSITIVE_INFINITY;
                Terminator closest = null;
                for (Terminator t : this.bots.values()) {
                    if (!t.isBotAlive())
                        continue;
                    tempDist = WorldUtils.realDistanceSquared(deathLoc, t.getLocation());
                    if (tempDist >= dist)
                        continue;
                    dist = tempDist;
                    closest = t;
                }

                // If we found something, then make it say a few words
                if (closest != null)
                    closest.trySendKillTargetChatMessage(Bukkit.getEntity(deadUUID), false);
            }, 2);
        }
    }

    @EventHandler
    public void onPlayerAdvancementCriterionGrantEvent(PlayerAdvancementCriterionGrantEvent event) {
        if (!TerminatorPlusPlus.doAltAdvancementsMessages()
            || !event.getAdvancementProgress().isDone())
            return;

        // Send a mock advancement message if it would (if it wasn't disabled)
        var p = event.getPlayer();
        if (p == null)
            return;
        if (p.getGameMode().equals(GameMode.SPECTATOR))
            return;
        var w = p.getWorld();
        if (w == null || w.getGameRuleValue(GameRule.ANNOUNCE_ADVANCEMENTS))
            return;
        var adv = event.getAdvancement();
        if (adv == null)
            return;
        var disp = adv.getDisplay();
        if (disp == null || !disp.doesAnnounceToChat())
            return;

        Component message = p.displayName();
        if (TerminatorPlusPlus.ALT_ADVANCEMENT_USERNAMES_COLORED)
        {
            String identifyingName = null;
            Terminator terminator = getBot(p);
            if (terminator != null)
                identifyingName = terminator.getBotIdentifyingName();
            if (identifyingName == null)
                identifyingName = p.getName();
            message = message.color(ColorUtils.getTextColorFromUsername(identifyingName));
        }
        message = message.append(Component.text(" has made the advancement ", TextColor.color(0xFFFFFF))).append(
            (Component.text('[').append(disp.title()).append(Component.text(']')))
                .color(TextColor.color(0x54fb54)));
        
        // Send the message to people (all of them for normal players, or only nearby ones )
        if (!PlayerUtils.isBot(p)) {
            for (var other : p.getLocation().getNearbyPlayers(TerminatorPlusPlus.ALT_ADVANCEMENT_DISTANCE_BOT)) {
                if (other == null || PlayerUtils.isBot(other))
                    continue;
                other.sendMessage(message);
            }
        }
        else {
            for (var other : p.getLocation().getNearbyPlayers(TerminatorPlusPlus.ALT_ADVANCEMENT_DISTANCE_PLAYER)) {
                if (other == null || PlayerUtils.isBot(other))
                    continue;
                other.sendMessage(message);
            }
        }
    }

    @EventHandler
    public void onMobTarget(EntityTargetLivingEntityEvent event) {
        // Don't allow mobs to target bots, unless that setting was set, or the bot is the
        // one that provoked the fight
        if (mobTarget || event.getTarget() == null)
            return;

        Terminator bot = getBot(event.getTarget().getUniqueId());
        // ^ this was previous cast to a Bot. You're the one that made it an interface! dumbass!
        if (bot != null) {
            // Only prevent targetting it if the bot isn't targetting the mob
            if (bot.getGoal() == null || bot.getGoal().getOverridingUUID() == null
                || !bot.getGoal().getOverridingUUID().equals(event.getEntity().getUniqueId()))
            {
                event.setCancelled(true);
            }
        }
    }
}
