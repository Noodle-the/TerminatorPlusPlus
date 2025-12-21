package net.bonushc.tplusplus.api;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.bonushc.tplusplus.api.Terminator.Panache;
import net.bonushc.tplusplus.api.Terminator.Temperment;
import net.bonushc.tplusplus.api.agent.Agent;
import net.bonushc.tplusplus.api.extras.NamingHelper.NamePair;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public abstract class BotManager {
    private static BotManager instance = null;
    public static BotManager getInstance() {
        return instance;
    }
    protected static void setInstance(BotManager manager) {
        instance = manager;
    }

    public abstract Collection<Terminator> fetch();

    public abstract Agent getAgent();

    public abstract NaturalSpawner getNatSpawner();

    public abstract void add(Terminator bot);

    public abstract Terminator getFirst(String name, Location target);

    public abstract List<String> fetchNames();

    public static class LoadedNamePair {
        public final List<String> loaded;
        public final List<String> unloaded;
        public LoadedNamePair(List<String> loaded, List<String> unloaded) {
            this.loaded = loaded;
            this.unloaded = unloaded;
        }
    }
    public abstract LoadedNamePair fetchNamesSeparate();

    // public abstract Terminator createBot(Location loc, String name, String skin, String signature);

    // public abstract Terminator createBot(Location loc, String name, String skin, String signature, int skillPoints, Temperment temperment, Panache panache);

    public abstract Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location location);

    public abstract Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location location, int skillPoints);

    public abstract Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location location, int skillPoints,
        Temperment temperment, Panache panache);

    public abstract Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location location,
        int skillPoints, Temperment temperment, Panache panache, boolean spawnParticles);

    public abstract Set<Terminator> createBots(Location loc, NamePair names, int n);

    public abstract Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints);

    public abstract Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints, Temperment temperment, Panache panache);

    public abstract Set<Terminator> createBots(Location loc, NamePair names, int n,
        int skillPoints, Temperment temperment, Panache panache, boolean spawnParticles);

    public abstract Set<Terminator> createBots(Location loc, NamePair names, int n,
        int skillPoints, Temperment temperment, Panache panache, boolean spawnParticles, Object extraData);

    public abstract void remove(Terminator bot);

    public abstract void reset();

    public abstract Terminator getBot(Player player);

    public abstract Terminator getBot(UUID uuid);
    
    public abstract int getBotCount();

    public abstract void forEachBot(java.util.function.Consumer<? super Terminator> task);

    public abstract boolean hasBeenDeathGloated(UUID entityUUID);

    public abstract int ticksSinceBeenDeathGloated(UUID entityUUID);
    
    public abstract void declareDeathGloated(UUID entityUUID);

    public abstract void tickDeathGloats();

    public abstract boolean isMobTarget();

    public abstract void setMobTarget(boolean mobTarget);

    public abstract boolean addToPlayerList();

    public abstract void setAddToPlayerList(boolean addPlayerList);
}
