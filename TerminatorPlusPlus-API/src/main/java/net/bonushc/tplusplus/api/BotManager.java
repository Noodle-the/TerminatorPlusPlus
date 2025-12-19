package net.bonushc.tplusplus.api;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.bonushc.tplusplus.api.Terminator.Panache;
import net.bonushc.tplusplus.api.Terminator.Temperment;
import net.bonushc.tplusplus.api.agent.Agent;
import net.bonushc.tplusplus.api.extras.NamingHelper.NamePair;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface BotManager {
    // can't be "protected"? really?
    // It's an interface. It's supposed to be inherited. ???
    // EDIT: I guess I get the logic, but it doesn't check out for fields
    public static Set<UUID> allBotUUIDs = new HashSet<UUID>();

    Set<Terminator> fetch();

    Agent getAgent();

    NaturalSpawner getNatSpawner();

    void add(Terminator bot);

    Terminator getFirst(String name, Location target);

    List<String> fetchNames();

    public static class LoadedNamePair {
        public final List<String> loaded;
        public final List<String> unloaded;
        public LoadedNamePair(List<String> loaded, List<String> unloaded) {
            this.loaded = loaded;
            this.unloaded = unloaded;
        }
    }
    LoadedNamePair fetchNamesSeparate();

    // Terminator createBot(Location loc, String name, String skin, String signature);

    // Terminator createBot(Location loc, String name, String skin, String signature, int skillPoints, Temperment temperment, Panache panache);

    Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location location);

    Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location location, int skillPoints);

    Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location location, int skillPoints,
        Temperment temperment, Panache panache);

    Set<Terminator> createBots(CommandSender sender, NamePair names, int n, Location location,
        int skillPoints, Temperment temperment, Panache panache, boolean spawnParticles);

    Set<Terminator> createBots(Location loc, NamePair names, int n);

    Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints);

    Set<Terminator> createBots(Location loc, NamePair names, int n, int skillPoints, Temperment temperment, Panache panache);

    Set<Terminator> createBots(Location loc, NamePair names, int n,
        int skillPoints, Temperment temperment, Panache panache, boolean spawnParticles);

    void remove(Terminator bot);

    void reset();

    /**
     * Get a bot from a Player object
     *
     * @param player
     * @return
     * @deprecated Use {@link #getBot(UUID)} instead as this may no longer work
     */
    @Deprecated
    Terminator getBot(Player player);

    Terminator getBot(UUID uuid);

    Terminator getBot(int entityId);

    boolean hasBeenDeathGloated(UUID entityUUID);

    int ticksSinceBeenDeathGloated(UUID entityUUID);
    
    void declareDeathGloated(UUID entityUUID);

    void tickDeathGloats();

    boolean isMobTarget();

    void setMobTarget(boolean mobTarget);

    boolean addToPlayerList();

    void setAddToPlayerList(boolean addPlayerList);
}
