package net.nuggetmc.tplus.bot;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.nuggetmc.tplus.TerminatorPlusPlus;
import net.nuggetmc.tplus.api.BotManager;
import net.nuggetmc.tplus.api.Terminator;
import net.nuggetmc.tplus.api.Terminator.Personality;
import net.nuggetmc.tplus.api.agent.Agent;
import net.nuggetmc.tplus.api.agent.legacyagent.LegacyAgent;
import net.nuggetmc.tplus.api.event.BotDeathEvent;
import net.nuggetmc.tplus.api.extras.NamingHelper.NamePair;
import net.nuggetmc.tplus.api.utils.ColorUtils;

import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.util.Vector;

import io.papermc.paper.event.player.AsyncChatEvent;

import java.text.NumberFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BotManagerImpl implements BotManager, Listener {

    private final Agent agent;
    private final Set<Terminator> bots;
    private final NumberFormat numberFormat;

    public boolean joinMessages = false;
    private boolean mobTarget = false;
    private boolean addPlayerList = false;

    public BotManagerImpl() {
        this.agent = new LegacyAgent(this, TerminatorPlusPlus.getInstance());
        this.bots = ConcurrentHashMap.newKeySet(); //should fix concurrentmodificationexception
        this.numberFormat = NumberFormat.getInstance(Locale.US);
    }

    @Override
    public Set<Terminator> fetch() {
        return bots;
    }

    @Override
    public void add(Terminator bot) {
        if (joinMessages) {
            // Bukkit.broadcastMessage(ChatColor.YELLOW + (bot.getBotName() + " joined the game"));
            Bukkit.broadcast(MiniMessage.miniMessage().deserialize("<yellow>" + bot.getBotName() + " joined the game"));
        }

        bots.add(bot);
    }

    @Override
    public Terminator getFirst(String name, Location target) {
        if (target != null) {
            Terminator closest = null;
            for (Terminator bot : bots) {
                if (name.equals(bot.getBotName()) && (closest == null
                        || target.distanceSquared(bot.getLocation()) < target.distanceSquared(closest.getLocation()))) {
                    closest = bot;
                }
            }
            return closest;
        }
        for (Terminator bot : bots) {
            if (name.equals(bot.getBotName())) {
                return bot;
            }
        }

        return null;
    }

    @Override
    public List<String> fetchNames() {
        //return bots.stream().map(Bot::getBotName).map(component -> component.getString()).collect(Collectors.toList());
        return bots.stream().map(terminator -> {
            if (terminator instanceof Bot bot) return bot.getName().getString();
            else return terminator.getBotName();
        }).collect(Collectors.toList());
    }

    // @Override
    // public Terminator createBot(Location loc, String name, String skin, String sig) {
    //     return Bot.createBot(loc, name, new String[]{skin, sig}, 0, Personality.Normal);
    // }

    // @Override
    // public Terminator createBot(Location loc, String name, String skin, String sig, int level, Personality personality) {
    //     return Bot.createBot(loc, name, new String[]{skin, sig}, level, personality);
    // }

    @Override
    public Agent getAgent() {
        return agent;
    }

    @Override
    public void createBots(CommandSender sender, NamePair names, int n, Location loc) {
        createBots(sender, names, n, loc, 0, null);
    }

    @Override
    public void createBots(CommandSender sender, NamePair names, int n, Location loc, int skillPoints) {
        createBots(sender, names, n, loc, skillPoints, null);
    }

    @Override
    public void createBots(CommandSender sender, NamePair names, int n, Location location, int skillPoints, Personality personality) {
        long timestamp = System.currentTimeMillis();

        if (n < 1) n = 1;

        // Pre-calc personality if there's only one (just for logging)
        if (n == 1 && personality == null)
            personality = Terminator.getRandomPersonality(skillPoints);

        if (sender != null) {
            String message = "Creating " + (n == 1 ? "new bot" : "<red>" + numberFormat.format(n) + "<reset>" + " new bots")
                    + " with name " + "<green>" + names.getDisplayName().replace("%", "<light_purple>%" + "<reset>")
                    + (names.isSkinSpecifiedByName() ? "<reset>" + " and skin " + "<green>" + names.getSkinName() : "")
                    + "<reset>, skill points <green>" + skillPoints + "<reset> and Personality <green>"
                    + (personality == null ? "unspecified" : personality.name()) + "<reset>...";
            sender.sendRichMessage(message);
        }

        if (location != null) {
            createBots(location, names, n, skillPoints, personality);
        } else {
            if (sender instanceof Player player)
                createBots(player.getLocation(), names, n, skillPoints, personality);
            else {
                Location l = new Location(Bukkit.getWorlds().get(0), 0, 0, 0);
                if (sender != null)
                    // sender.sendMessage(ChatColor.RED + "No location specified, defaulting to " + l + ".");
                    sender.sendRichMessage("<red>No location specified, defaulting to " + l.getX() + ", " + l.getY() + ", " + l.getZ() + ".");
                createBots(l, names, n, skillPoints, personality);
            }
        }

        if (sender != null)
            // sender.sendMessage("Process completed (" + ChatColor.RED + ((System.currentTimeMillis() - timestamp) / 1000D) + "s" + ChatColor.RESET + ").");
            sender.sendRichMessage("Process completed (<red>" + ((System.currentTimeMillis() - timestamp) / 1000D) + "s<reset>).");
    }

    @Override
    public Set<Terminator> createBots(Location loc, NamePair names, int n) {
        return createBots(loc, names, n, 0, null);
    }

    @Override
    public Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints) {
        return createBots(loc, names, n, skillPoints, null);
    }

    @Override
    public Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints, Personality personality) {
        Set<Terminator> bots = new HashSet<>();
        World world = loc.getWorld();

        double f = n < 100 ? .004 * n : .4;
        NamePair newNamePair;

        for (int i = 0; i < n; i++) {
            newNamePair = names.shallowCopy();
            newNamePair.setDisplayName(newNamePair.getDisplayName().replace("%", String.valueOf(i)));
            Bot bot = Bot.createBot(loc, newNamePair, skillPoints, personality);

            if (i >= 1) {
                bot.setVelocity(randomVelocity().multiply(f));
            }

            bots.add(bot);
        }

        if (world != null) {
            world.spawnParticle(Particle.CLOUD, loc, 100, 1, 1, 1, 0.5);
        }

        return bots;
    }

    private Vector randomVelocity() {
        return new Vector(Math.random() - 0.5, 0.5, Math.random() - 0.5).normalize();
    }

    @Override
    public void remove(Terminator bot) {
        bots.remove(bot);
    }

    @Override
    public void reset() {
        // Remove all the bots
        if (!bots.isEmpty()) {
            bots.forEach(Terminator::removeBot);
            bots.clear(); // Not always necessary, but a good security measure
        }

        // Stop any queued tasks
        agent.stopAllTasks();

        // Remove any message entities if they're still there
        TerminatorPlusPlus.getInstance().getChatWorldManager().deleteAllMessageEntities();
    }


    @Override
    public Terminator getBot(Player player) { // potentially memory intensive
        int id = player.getEntityId();
        return getBot(id);
    }

    @Override
    public Terminator getBot(UUID uuid) {
        for (Terminator bot : bots) {
            if (bot.getBukkitEntity().getUniqueId() == uuid) {
                return bot;
            }
        }
        return null;
        // Entity entity = Bukkit.getEntity(uuid);
        // if (entity == null) return null;
        // return getBot(entity.getEntityId());
    }

    @Override
    public Terminator getBot(int entityId) {
        for (Terminator bot : bots) {
            if (bot.getEntityId() == entityId) {
                return bot;
            }
        }
        return null;
    }

    public int getBotCount() {
        return bots.size();
    }

    public void forEachBot(java.util.function.Consumer<? super Terminator> task) {
        bots.forEach(task);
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
        bots.forEach(bot -> bot.renderBot(connection, true));
    }

    @EventHandler
    public void onPlayerChat(AsyncChatEvent event) {
        var player = event.getPlayer();
        if (player == null)
            return;

        Component message = event.message();
        boolean isGhost = player.getGameMode() == GameMode.SPECTATOR;
        TextColor color = ColorUtils.getTextColorFromUsername(player.getName());

        // Cancel event & send individually if proximity chat enabled
        if (TerminatorPlusPlus.isBotChatProximity()) {
            // Schedule it because getNearbyPlayers is synchronous only
            Component fullChatMessage = Component.text('<' + player.getName() + "> ")
                .append(TerminatorPlusPlus.isChatColored() ? message.color(color) : message);
            Bukkit.getScheduler().runTask(TerminatorPlusPlus.getInstance(), () -> {
                for (Player p : player.getLocation().getNearbyPlayers(
                    TerminatorPlusPlus.PROXIMITY_CHAT_DISTANCE_PLAYERS))
                {
                    // (ghosts can only send messages to ghosts)
                    if (!isGhost || p.getGameMode() == GameMode.SPECTATOR)
                        p.sendMessage(fullChatMessage);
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
                    .createOverheadChatMessage(player, message.color(color));
            });
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        
        Terminator bot = getBot(event.getEntity().getEntityId());
        if (bot != null) {
            // Call normal death functions
            agent.onBotDeath(new BotDeathEvent(event, bot));

            // Only send the death message to nearby players if proximity chat is on
            if (TerminatorPlusPlus.isBotChatProximity()) {
                // Cancel the normal message
                Component deathMessage = event.deathMessage();
                event.deathMessage(null);
    
                // Send it to nearby players
                Location deathLoc = event.getPlayer().getLocation();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (deathLoc.distance(p.getLocation())
                        <= TerminatorPlusPlus.DEATH_MESSAGE_DISTANCE_BOTS)
                        p.sendMessage(deathMessage);
                }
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
