package net.bonushc.tplusplus.command.commands;

import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.util.Vector;

import net.bonushc.tplusplus.TerminatorPlusPlus;
import net.bonushc.tplusplus.TerminatorPlusPlus.BotTalkingMode;
import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.Terminator.Panache;
import net.bonushc.tplusplus.api.Terminator.Temperment;
import net.bonushc.tplusplus.api.agent.legacyagent.LegacyAgent;
import net.bonushc.tplusplus.api.extras.NamingHelper;
import net.bonushc.tplusplus.api.extras.NamingHelper.NamePair;
import net.bonushc.tplusplus.api.utils.ChatUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils.SearchBlockMode;
import net.bonushc.tplusplus.api.utils.MojangAPI;
import net.bonushc.tplusplus.bot.BotManagerImpl;
import net.bonushc.tplusplus.bot.Bot.StatSpecification;
import net.bonushc.tplusplus.botspawning.NaturalBotSpawner;
import net.bonushc.tplusplus.botspawning.PlayerRaid;
import net.bonushc.tplusplus.botspawning.Progression;
import net.bonushc.tplusplus.botspawning.Progression.Milestone;
import net.bonushc.tplusplus.command.CommandHandler;
import net.bonushc.tplusplus.command.CommandInstance;
import net.bonushc.tplusplus.command.annotation.*;
import net.bonushc.tplusplus.utils.Debugger;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class BotCommand extends CommandInstance {

    private final TerminatorPlusPlus plugin;
    private final BotManagerImpl manager;
    private final LegacyAgent agent;
    private final BukkitScheduler scheduler;
    private final DecimalFormat formatter;

    public BotCommand(CommandHandler handler, String name, String description, String... aliases) {
        super(handler, name, description, aliases);

        this.plugin = TerminatorPlusPlus.getInstance();
        this.manager = plugin.getManager();
        this.agent = (LegacyAgent) manager.getAgent();
        this.scheduler = Bukkit.getScheduler();
        this.formatter = new DecimalFormat("0.##");
    }

    @Command
    public void root(CommandSender sender) {
        this.commandHandler.sendRootInfo(this, sender);
    }

    @Command(
        name = "create",
        desc = "Create a bot at an exact position.",
        autofill = "createAutofill"
    )
    public void create(CommandSender sender, @Arg("name") String name, @Arg("skillPoints") int skillPoints,
        @OptArg("temperment") String givenTemperment, @OptArg("panache") String givenPanache, @TextArg @OptArg("loc") String loc)
    {
        // for invalid skill points
        if (skillPoints < 0)
        {
            sender.sendMessage("Cannot create bot with negative skill points of: " + skillPoints + ".");
            return;
        }
        // fuckin' no set max skill level [this is false now?]
        
        Location location = (sender instanceof Player) ? ((Player) sender).getLocation() : new Location(Bukkit.getWorlds().get(0), 0, 0, 0);
        if (loc != null && !loc.isEmpty()) {
            Player player = Bukkit.getPlayer(loc);
            if (player != null) {
                location = player.getLocation();
            } else {
                String[] split = loc.split(" ");
                if (split.length >= 3) {
                    try {
                        double x = Double.parseDouble(split[0]);
                        double y = Double.parseDouble(split[1]);
                        double z = Double.parseDouble(split[2]);
                        World world = Bukkit.getWorld(split.length >= 4 ? split[3] : location.getWorld().getName());
                        location = new Location(world, x, y, z);
                    } catch (NumberFormatException e) {
                        sender.sendMessage("The location '" + ChatColor.YELLOW + loc + ChatColor.RESET + "' is not valid!");
                        return;
                    }
                } else {
                    sender.sendMessage("The location '" + ChatColor.YELLOW + loc + ChatColor.RESET + "' is not valid!");
                    return;
                }
            }
        } else {
            if (!(sender instanceof Player)) {
                sender.sendMessage("Spawning bot at 0, 0, 0 in world " + location.getWorld().getName() + " because no location was specified.");
            }
        }

        // Do some of this asynchronously because getting the skin can take FOREVER
        final Location finalLocation = location;
        var scheduler = Bukkit.getScheduler();
        var temperment = Terminator.getNamedTempermentOrNull(givenTemperment);
        var panache = Terminator.getNamedPanacheOrNull(givenPanache);
        scheduler.runTaskAsynchronously(plugin, () -> {
            NamePair names = NamePair.newWithIGN(name);
            names.getOrGenerateTextures();

            // We can't actually generate it not on the main thread because of bukkit
            // & general minecraft stuff sooo
            scheduler.runTask(plugin, () -> {
                manager.createBots(sender, names, 1, finalLocation, skillPoints, temperment, panache);
            });
        });
    }

    @Autofill
    public List<String> createAutofill(CommandSender sender, String[] args) {
        List<String> output = new ArrayList<>();

        if (args.length == 3) {
            // Skill points
            // (unfortunately no max anymore really)

            // for (int i = 0; i <= Bot.MAX_LEVEL; ++i)
            //     output.add(String.valueOf(i));
        } else if (args.length == 4) {
            // Temperment
            for (var t : Terminator.TEMPERMENTS)
                output.add(t.name().toLowerCase());
        } else if (args.length == 5) {
            // Panache
            for (var p : Terminator.PANACHES)
                output.add(p.name().toLowerCase());
        }

        return output;
    }

    @Command(
        name = "createNearby",
        desc = "Spawns a random player bot somewhere near the executing player.",
        autofill = "createNearbyAutofill"
    )
    public void createNearby(CommandSender sender, @Arg("skillPoints") int skillPoints, @OptArg("radius") double radius,
        @OptArg("temperment") String givenTemperment, @OptArg("panache") String givenPanache)
    {
        // Error handling for no given player
        if (!(sender instanceof Player))
        {
            sender.sendMessage("Cannot create a bot nearby player, because command sender is not a player.");
            return;
        }
        // for invalid skill points
        if (skillPoints < 0)
        {
            sender.sendMessage("Cannot create bot with negative skill points of: " + skillPoints + ".");
            return;
        }
        // unfortunately no given max for skill points. might implement something to figure it out though...

        // radius defaults to 0.0 if no argument given
        radius = radius == 0.0 ? 60.0 : radius < 0.0 ? -radius : radius;

        // Randomize location to somewhere kinda nearby
        Location location = WorldUtils.getRandomBlockAboveGround(((Player) sender).getLocation(), radius * 0.8, radius * 1.2, SearchBlockMode.MoveMode());
        // sometimes it fails so just fail if it fails!
        if (location == null) {
            sender.sendMessage("Could not generate a spawn location for bot.");
            return;
        }
        
        // Randomize name & personality and spawn it asynchronously
        var namePair = TerminatorPlusPlus.getInstance().getNamingHelper().generateNewNamePair();
        var temperment = Terminator.getNamedTempermentOrRandom(givenTemperment, skillPoints);
        var panache = Terminator.getNamedPanacheOrRandom(givenPanache, skillPoints); // it works if temperment is set but panache is null???
        var scheduler = Bukkit.getScheduler();
        scheduler.runTaskAsynchronously(plugin, () -> {
            namePair.getOrGenerateTextures();

            // We can't actually generate it not on the main thread because of bukkit
            // & general minecraft stuff sooo
            scheduler.runTask(plugin, () -> {
                var bots = manager.createBots(sender, namePair, 1, location, skillPoints, temperment, panache);
                // TerminatorPlusPlus.getInstance().sendGlobalChatMessage("Someone has rizzen nearby...");
                if (TerminatorPlusPlus.isDebugVerbosity(1)) {
                    TerminatorPlusPlus.getInstance().sendGlobalChatMessage(
                        "New bot is located at "
                            + String.format("%.1f", location.getX()) + ", "
                            + String.format("%.1f", location.getY()) + ", "
                            + String.format("%.1f", location.getZ()) + "). Skill Points: "
                            + skillPoints + ", Temperment: " + temperment + ", Panache: " + panache
                        );
                }

                UUID uuid = sender instanceof Entity e ? e.getUniqueId() : null;
                for (var bot : bots)
                    bot.setSpawnedOnEntity(uuid);
            });
        });
    }

    @Autofill
    public List<String> createNearbyAutofill(CommandSender sender, String[] args) {
        List<String> output = new ArrayList<>();

        if (args.length == 2) {
            // Skill Points
            // (no way to do this anymore because there's so many values now :) )

            // for (int i = 0; i <= Bot.MAX_LEVEL; ++i)
            //     output.add(String.valueOf(i));
        } else if (args.length == 3) {
            // Radius
            // (just put some defaults there)
            output.add("40.0");
            output.add("80.0");
            output.add("120.0");
        } else if (args.length == 4) {
            // Temperment
            for (var t : Terminator.TEMPERMENTS)
                output.add(t.name().toLowerCase());
        } else if (args.length == 5) {
            // Panache
            for (var p : Terminator.PANACHES)
                output.add(p.name().toLowerCase());
        }

        return output;
    }

    @Command(
        name = "progression",
        desc = "View and modify the current progression of the natural spawning system.",
        autofill = "progressionAutofill"
    )
    public void progression(CommandSender sender, List<String> args) {
        String arg1 = args.isEmpty() ? null : args.get(0);
        String arg2 = args.size() < 2 ? null : args.get(1);

        boolean didSomething = true;
        if (arg1 == null) {
            didSomething = false;
        } else if (arg1.equalsIgnoreCase("giveHead")) {
            // it's not an innuendo it's not an innuendo
            if (!(sender instanceof Player)) {
                sender.sendMessage("Cannot give progression head to non-player");
            } else {
                // Find the head selected
                int id = 0;
                try {
                    id = Integer.parseInt(arg2);
                } catch (Exception e) { }
                var head = NaturalBotSpawner.generateSpecialHead(id);
                if (head == null) {
                    sender.sendMessage("Head ID must be " + ChatColor.GOLD + "[1, " + NaturalBotSpawner.PROGRESSION_HEAD_COUNT + "]");
                } else {
                    Player p = (Player)sender;
                    sender.sendMessage("Progression head " + ChatColor.GOLD + "#" + id + ChatColor.RESET + " given to " + p.getName() + ".");
                    p.getInventory().addItem(head);
                }
            }
        } else if (arg1.equalsIgnoreCase("spawnScriptedFirst")) {
            // this one is really simple
            if (sender instanceof Player p) {
                World w = p.getWorld();
                TerminatorPlusPlus.log(Level.INFO, "Spawning scripted first bot at world spawn in dimension "
                    + ChatColor.GOLD + w.getEnvironment().name() + ChatColor.RESET + "...");
                TerminatorPlusPlus.getInstance().getManager().getNatBotSpawner().spawnScriptedMellowBot(w);
            }
            else
                TerminatorPlusPlus.log(Level.INFO, "Cannot spawn scripted bot when world of command sender is undefined.");
        } else if (arg1.equalsIgnoreCase("view")
            || arg1.equalsIgnoreCase("check"))
        {
            sender.sendMessage(ChatUtils.LINE);
            sender.sendMessage(ChatColor.GOLD + "Milestone Progress:");
            var progression = TerminatorPlusPlus.getInstance().getProgression();
            for (var m : Progression.MILESTONES)
                sender.sendMessage(ChatUtils.BULLET_FORMATTED +
                    m.name() + ChatUtils.BULLET_FORMATTED +
                    (progression.hasPassedMilestone(m) ? ChatColor.GOLD + "passed" : ChatColor.GRAY + "not passed"));
            sender.sendMessage(ChatUtils.LINE);
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + "Resultant Difficulty: " + ChatColor.BOLD
                + String.format("%.2f", progression.getDifficultyFactor()));
            sender.sendMessage(ChatUtils.LINE);
        } else if (arg1.equalsIgnoreCase("reset")) {
            TerminatorPlusPlus.getInstance().getProgression().resetAll();
            sender.sendMessage(ChatColor.RED + "Reset" + ChatColor.RESET + " all progression milestones.");
        } else {
            boolean add = arg1.equalsIgnoreCase("add");
            boolean remove = arg1.equalsIgnoreCase("remove");
            if (add || remove) {
                Milestone selected = null;
                for (var potential : Progression.MILESTONES) {
                    if (potential.name().equalsIgnoreCase(arg2)) {
                        selected = potential;
                        break;
                    }
                }
                if (selected != null) {
                    if (add) {
                        TerminatorPlusPlus.getInstance().getProgression().passMilestone(selected);
                    }
                    else {
                        TerminatorPlusPlus.getInstance().getProgression().removeMilestone(selected);
                    }
                    sender.sendMessage("Attempted to " +
                        (add ? ChatColor.GREEN + "pass" + ChatColor.RESET
                        : ChatColor.RED + "remove" + ChatColor.RESET) +
                        " milestone \"" + ChatColor.GOLD + selected.name() + ChatColor.RESET + "\".");
                }
                else
                    didSomething = false;
            }
            else
                didSomething = false;
        }
        if (!didSomething) {
            sender.sendMessage(ChatUtils.LINE);
            sender.sendMessage(ChatColor.GOLD + "Progression Settings:");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "view/check" + ChatUtils.BULLET_FORMATTED + "View all milestones and resultant current natural spawning difficulty.");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "add <milestone>" + ChatUtils.BULLET_FORMATTED + "Force a milestone to be passed.");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "remove <milestone>" + ChatUtils.BULLET_FORMATTED + "Force a milestone to be revoked.");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "reset" + ChatUtils.BULLET_FORMATTED + "Resets all progression milestones.");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "giveHead" + ChatUtils.BULLET_FORMATTED + "Gives head item for one of four invasion waves/raid spawning.");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "spawnScriptedFirst" + ChatUtils.BULLET_FORMATTED + "Spawns the first bot of the season which begins natural progression upon death");
            sender.sendMessage(ChatUtils.LINE);
        }
    }

    @Autofill
    public List<String> progressionAutofill(CommandSender sender, String[] args) {
        List<String> output = new ArrayList<>();

        if (args.length == 2) {
            output.add("view");
            output.add("add");
            output.add("remove");
            output.add("reset");
            output.add("giveHead");
            output.add("spawnScriptedFirst");
        } else if (args.length == 3) {
            if (args[1].equalsIgnoreCase("add") || args[1].equalsIgnoreCase("remove"))
                for (var milestone : Progression.MILESTONES)
                    output.add(milestone.name());
            else if (args[1].equalsIgnoreCase("giveHead"))
                for (int i = 1; i <= NaturalBotSpawner.PROGRESSION_HEAD_COUNT; ++i)
                    output.add(Integer.toString(i));
        }

        return output;
    }

    @Command(
        name = "spawning",
        desc = "View and manage bot spawning settings.",
        autofill = "spawningAutofill"
    )
    public void spawning(CommandSender sender, List<String> args) {
        String arg1 = args.isEmpty() ? null : args.get(0);
        String arg2 = args.size() < 2 ? null : args.get(1);
        String arg3 = args.size() < 3 ? null : args.get(2);
        String arg4 = args.size() < 4 ? null : args.get(3);
        String arg5 = args.size() < 5 ? null : args.get(4);
        String arg6 = args.size() < 6 ? null : args.get(5);

        if (arg1 == null) {
            sender.sendMessage(ChatUtils.LINE);
            sender.sendMessage(ChatColor.GOLD + "Spawning Commands:");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "natural" + ChatUtils.BULLET_FORMATTED + "Natural spawning of bots on players");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "troupe" + ChatUtils.BULLET_FORMATTED + "Troupe of bots spawning on a long timer");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "raid" + ChatUtils.BULLET_FORMATTED + "For the player raid event");
            sender.sendMessage(ChatUtils.LINE);
        }
        else if (arg1.equalsIgnoreCase("natural")) {
            if (arg2 == null || arg2.length() == 0) {
                sender.sendMessage(ChatUtils.LINE);
                sender.sendMessage(ChatColor.GOLD + "Natural Spawning Commands:");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "checkEnabled" + ChatUtils.BULLET_FORMATTED + "Checks enable state of natural spawning");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "enable" + ChatUtils.BULLET_FORMATTED + "Enables natural spawning");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "disable" + ChatUtils.BULLET_FORMATTED + "Disables natural spawning");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "pause" + ChatUtils.BULLET_FORMATTED + "Pauses natural spawning");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "resume" + ChatUtils.BULLET_FORMATTED + "Resumes natural spawning");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "addLevels <min-value> [max-value]" + ChatUtils.BULLET_FORMATTED + "Adds value in range to nat spawning level pool for each players");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "checkLevels" + ChatUtils.BULLET_FORMATTED + "Lists nat spawning level values stored for each player");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "checkTimer" + ChatUtils.BULLET_FORMATTED + "Prints time since natural progression begun");
                sender.sendMessage(ChatUtils.LINE);
            } else if (arg2.equalsIgnoreCase("checkEnabled")) {
                var ns = TerminatorPlusPlus.getInstance().getManager().getNatSpawner();
                sender.sendMessage("Natural spawning is " +
                    (ns.isNatSpawningEnabled()
                        ? (ns.isNatSpawningPaused()
                            ? ChatColor.BLUE + "paused"
                            : ChatColor.GREEN + "enabled")
                        : ChatColor.GRAY + "disabled")
                    + ChatColor.RESET + ".");
            } else if (arg2.equalsIgnoreCase("enable")) {
                sender.sendMessage(ChatColor.GREEN + "Enabled" + ChatColor.RESET + " natural bot spawning.");
                TerminatorPlusPlus.getInstance().getManager().getNatSpawner().setNatSpawningEnabled(true);
            } else if (arg2.equalsIgnoreCase("disable")) {
                sender.sendMessage(ChatColor.GRAY + "Disabled" + ChatColor.RESET + " natural bot spawning.");
                TerminatorPlusPlus.getInstance().getManager().getNatSpawner().setNatSpawningEnabled(false);
            } else if (arg2.equalsIgnoreCase("pause")) {
                sender.sendMessage(ChatColor.GRAY + "Paused" + ChatColor.RESET + " natural bot spawning.");
                TerminatorPlusPlus.getInstance().getManager().getNatSpawner().setNatSpawningPaused(true);
            } else if (arg2.equalsIgnoreCase("resume")) {
                sender.sendMessage(ChatColor.GREEN + "Resumed" + ChatColor.RESET + " natural bot spawning.");
                TerminatorPlusPlus.getInstance().getManager().getNatSpawner().setNatSpawningPaused(false);
            } else if (arg2.equalsIgnoreCase("addLevels")) {
                boolean invalid = false;
                double levelsMin = 0.0;
                double levelsMax = 0.0;
                try {
                    levelsMin = Double.parseDouble(arg3);
                }
                catch (Exception e) {
                    invalid = true;
                }
                if (invalid)
                    sender.sendMessage("Level count/min \"" + ChatColor.RED + arg3 + ChatColor.RESET
                        + "\" must be a valid decimal number.");
                else {
                    // Same min/max, AKA it's a constant
                    if (arg4 == null || arg4.trim().length() == 0) {
                        TerminatorPlusPlus.getInstance().getManager().getNatBotSpawner().changePooledLevelsToExistingPlayers(levelsMin);
                        sender.sendMessage("Added " + ChatColor.GOLD + String.format("%.1f", levelsMin) + ChatColor.RESET
                            + " levels to each existing player pool.");
                    } else {
                        // Different min/max
                        try {
                            levelsMax = Double.parseDouble(arg4);
                        }
                        catch (Exception e) {
                            invalid = true;
                        }
                        if (invalid)
                            sender.sendMessage("Level count max \"" + ChatColor.RED + arg3 + ChatColor.RESET
                                + "\" must be a valid decimal number.");
                        else {
                            if (levelsMax < levelsMin) {
                                double temp = levelsMax;
                                levelsMax = levelsMin;
                                levelsMin = temp;
                            }
                            TerminatorPlusPlus.getInstance().getManager().getNatBotSpawner().changePooledLevelsToExistingPlayers(levelsMin, levelsMax);
                            sender.sendMessage("Added between "
                                + ChatColor.GOLD + String.format("%.1f", levelsMin) + ChatColor.RESET
                                + " and "
                                + ChatColor.GOLD + String.format("%.1f", levelsMax) + ChatColor.RESET
                                + " levels to each existing player pool.");
                        }
                    }
                }
            } else if (arg2.equalsIgnoreCase("rate")) {
                if (arg3 == null || arg3.length() == 0)
                    sender.sendMessage("Current nat spawning multipler is: " + ChatColor.BLUE
                        + String.format("%.1f", TerminatorPlusPlus.getInstance().getManager().getNatSpawner().getSpawningMultipler())
                        + ChatColor.RESET + ".");
                else {
                    boolean invalid = false;
                    double newRate = 0.0;
                    try {
                        newRate = Double.parseDouble(arg3);
                    }
                    catch (Exception e) {
                        invalid = true;
                    }
                    if (invalid)
                        sender.sendMessage("Nat spawning rate multipler \"" + ChatColor.RED + arg3 + ChatColor.RESET
                            + "\" must be a valid decimal number.");
                    else {
                        var natSpawner = TerminatorPlusPlus.getInstance().getManager().getNatSpawner();
                        natSpawner.setSpawningMultipler(newRate);
                        sender.sendMessage("New nat spawning multipler set to " + ChatColor.BLUE
                            + String.format("%.1f", natSpawner.getSpawningMultipler()) + ChatColor.RESET
                            + ".");
                    }
                }
            } else if (arg2.equalsIgnoreCase("checkLevels")) {
                sender.sendMessage(ChatUtils.LINE);
                sender.sendMessage("Players & Current Danger Progress:");
                for (var pair : TerminatorPlusPlus.getInstance().getManager()
                    .getNatBotSpawner().generatePlayerNameDangerPairs())
                    sender.sendMessage(ChatUtils.BULLET_FORMATTED +
                        ChatColor.GOLD + pair.getKey() + ChatColor.RESET +
                        ChatUtils.BULLET_FORMATTED +
                        ChatColor.RED + String.format("%.2f", pair.getValue().getKey()) + ChatColor.RESET +
                        "/" + ChatColor.GRAY + pair.getValue().getValue().getKey() +
                        ChatColor.GREEN + " (" + String.format("%.2f", pair.getValue().getValue().getValue()) + " mins)");
                sender.sendMessage(ChatUtils.LINE);
            } else if (arg2.equalsIgnoreCase("checkTimer")) {
                var natBotSpawner = TerminatorPlusPlus.getInstance().getManager().getNatBotSpawner();
                sender.sendMessage("Current time into progression: " + ChatColor.GOLD +
                    (natBotSpawner.getProgTimer() / 20.0 / 60.0) +
                    " mins" + ChatColor.RESET + ".");
            }
        } else if (arg1.equalsIgnoreCase("troupe")) {
            if (arg2 == null) {
                sender.sendMessage(ChatUtils.LINE);
                sender.sendMessage(ChatColor.GOLD + "Troupe Spawning Commands:");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "check" + ChatUtils.BULLET_FORMATTED + "Checks time remaining until next troupe");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "setTime <minutes>" + ChatUtils.BULLET_FORMATTED + "Sets time until next troupe");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "spawnNow" + ChatUtils.BULLET_FORMATTED + "Spawns a troupe (equivalent to setMins 0)");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "resetTimer" + ChatUtils.BULLET_FORMATTED + "Resets the troupe timer back to its natural start");
                sender.sendMessage(ChatUtils.LINE);
            }
            else if (arg2.equalsIgnoreCase("check")) {
                int ticksLeft  = TerminatorPlusPlus.getInstance().getManager().getNatSpawner().tickTilNextTroupe();
                sender.sendMessage("Troupe timer remaining: " + ChatColor.GOLD +
                    String.format("%.2f", ticksLeft / 20.0 / 60.0) + " minutes" + ChatColor.RESET + " from now.");
            } else if (arg2.equalsIgnoreCase("setTime")) {
                double mins = -1.0;
                try {
                    mins = Double.parseDouble(arg3);
                }
                catch (Exception e) { }
                if (mins < 0.0)
                    sender.sendMessage("Timer value \"" + ChatColor.RED + arg3 + ChatColor.RESET
                        + "\" must be a non-negative decimal number.");
                else {
                    TerminatorPlusPlus.getInstance().getManager().getNatSpawner().setTicksTilNextTroupe((int)Math.round(mins * 20.0 * 60.0));
                    sender.sendMessage("Troupe timer set to " + ChatColor.GOLD + mins + " minutes" + ChatColor.RESET + " from now.");
                }
            }  else if (arg2.equalsIgnoreCase("spawnNow")) {
                TerminatorPlusPlus.getInstance().getManager().getNatSpawner().setTicksTilNextTroupe(0);
                sender.sendMessage("Troupe timer set to " + ChatColor.GOLD + "0" + ChatColor.RESET + ". Will spawn on next update.");
            } else if (arg2.equalsIgnoreCase("resetTimer")) {
                TerminatorPlusPlus.getInstance().getManager().getNatSpawner().resetTicksTilNextTroupe();
                int ticksLeft  = TerminatorPlusPlus.getInstance().getManager().getNatSpawner().tickTilNextTroupe();
                sender.sendMessage("Troupe timer reset to its max value: " + ChatColor.GOLD +
                    String.format("%.2f", ticksLeft / 20.0 / 60.0) + " minutes" + ChatColor.RESET + " from now.");
            }
        } else if (arg1.equalsIgnoreCase("raid")) {
            if (arg2 == null) {
                sender.sendMessage(ChatUtils.LINE);
                sender.sendMessage(ChatColor.GOLD + "Player Raid Spawning Commands:");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "check" + ChatUtils.BULLET_FORMATTED + "Lists info about all active raids");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "initiate" + ChatUtils.BULLET_FORMATTED + "Starts a new raid at the current position");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "reset" + ChatUtils.BULLET_FORMATTED + "Preemptively ends all active raids");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "glow" + ChatUtils.BULLET_FORMATTED + "Apply the glow effect to all alive raid bots");
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "fakeSpawn <player>" + ChatUtils.BULLET_FORMATTED + "Spawns a wave 5 bot identical to that in the season (for recreation shots)");
                sender.sendMessage(ChatUtils.LINE);
            }
            else if (arg2.equalsIgnoreCase("check")) {
                var raids = TerminatorPlusPlus.getInstance().getManager().getNatBotSpawner().getOngoingRaids();
                sender.sendMessage(ChatUtils.LINE);
                sender.sendMessage(ChatColor.GOLD + Integer.toString(raids.size()) + " Current Raid(s)" + (raids.isEmpty() ? "" : ":"));
                for (var r : raids) {
                    Location loc = r.getCenter();
                    sender.sendMessage(ChatUtils.BULLET_FORMATTED +
                        ChatColor.GOLD + loc.getWorld().getEnvironment().name() +
                        ChatColor.RESET + ": " +
                        ChatColor.BLUE + "(" +
                            String.format("%.1f", loc.x()) + ", " +
                            String.format("%.1f", loc.y()) + ", " +
                            String.format("%.1f", loc.z()) +
                        ")" + ChatColor.RESET + " - Wave: " + (r.getWave() + 1) + "/" + r.getLastWave() + ".");
                }
                sender.sendMessage(ChatUtils.LINE);
            } else if (arg2.equalsIgnoreCase("initiate")) {
                if (sender instanceof Player p) {
                    TerminatorPlusPlus.getInstance().getManager().getNatBotSpawner()
                        .initiatePlayerRaid(p.getLocation());
                    sender.sendMessage("Initiating player bot raid at player position.");
                }
                else {
                    sender.sendMessage(ChatColor.RED + "ERROR:" + ChatColor.RESET
                        + " Cannot initiate raid without player position.");
                }
            } else if (arg2.equalsIgnoreCase("reset")) {
                var natSpawner = TerminatorPlusPlus.getInstance().getManager().getNatBotSpawner();
                sender.sendMessage("Resetting all " + natSpawner.getOngoingRaids().size() + " player raid(s).");
                natSpawner.resetPlayerRaids();
            } else if (arg2.equalsIgnoreCase("fastforward")) {
                var natSpawner = TerminatorPlusPlus.getInstance().getManager().getNatBotSpawner();
                sender.sendMessage("Fast forwarding all " + natSpawner.getOngoingRaids().size() + " player raid(s).");
                natSpawner.fastForwardPlayerRaids();
            } else if (arg2.equalsIgnoreCase("glow")) {
                var natSpawner = TerminatorPlusPlus.getInstance().getManager().getNatBotSpawner();
                int count = 0;
                for (var raid : natSpawner.getOngoingRaids()) {
                    if (raid == null)
                        continue;
                    count += raid.getLivingRaiderCount();
                    raid.makeRaidBotsGlow(1_200);
                }
                if (count == 0)
                    sender.sendMessage("Unable to make raiders glow; " + ChatColor.RED + "No living raiders.");
                else
                    sender.sendMessage("Made " + ChatColor.GOLD + count + ChatColor.RESET + " bot raiders glow.");
            } else if (arg2.equalsIgnoreCase("fakeSpawn")) {
                if (arg3 == null) {
                    sender.sendMessage(ChatColor.RED + "No player name provided. Please provide one!");
                } else {
                    String playerName;
                    playerName = arg3.trim();
                    if (!NamingHelper.SEASON_10_PLAYERS.contains(playerName)) {
                        sender.sendMessage(ChatColor.RED + "Player name not recognized. Were they in the season?");
                    } else {
                        Location loc = null;
                        if (sender instanceof Player p) {
                            loc = p.getLocation();
                        }
                        else {
                            sender.sendMessage(ChatColor.RED + "ERROR:" + ChatColor.RESET
                                + " Can't run this command if not run by player. Due to my poor programming. Sorry!");
                        }
                        if (loc != null) {
                            double overrideX, overrideY, overrideZ;
                            if (arg4 != null && arg5 != null && arg6 != null) {
                                try {
                                    overrideX = Double.parseDouble(arg4.trim());
                                    overrideY = Double.parseDouble(arg5.trim());
                                    overrideZ = Double.parseDouble(arg6.trim());
                                    loc.setX(overrideX);
                                    loc.setY(overrideY);
                                    loc.setZ(overrideZ);
                                } catch (Exception e) {
                                    sender.sendMessage(ChatColor.RED + "Custom position cannot be parsed, falling back to sender position");
                                }
                            }

                            var details = PlayerRaid.getFinalRoundSeasonPlayerDetails(playerName);
                            Location finalLoc = loc.clone();

                            sender.sendMessage("Spawning '" + ChatColor.GREEN + playerName + ChatColor.RESET + "'");
                            scheduler.runTaskAsynchronously(plugin, () -> {
                                details.namepair.getOrGenerateTextures();

                                // We can't actually generate it not on the main thread because of bukkit
                                // & general minecraft stuff sooo
                                scheduler.runTask(plugin, () -> {
                                    var addedBots = manager.createBots(finalLoc, details.namepair, 1, details.skillPoints,
                                        Temperment.Aggressive, Panache.Normal, true,
                                        new StatSpecification(0, 0, 0, 0, 0, -1, -1, -1, -1, -1,
                                            details.helmet, details.chestplate, details.leggings, details.boots, details.sword,
                                            null, null, null, null, false));

                                    for (var bot : addedBots) { bot.setBaseTalkativeness(0.0); }
                                    finalLoc.getWorld().strikeLightningEffect(finalLoc);
                                });
                            });
                        }
                    }
                }
            }
        }
    }

    @Autofill
    public List<String> spawningAutofill(CommandSender sender, String[] args) {
        List<String> output = new ArrayList<>();
        if (args.length == 2) {
            output.add("natural");
            output.add("troupe");
            output.add("raid");
        } else if (args.length == 3) {
            if (args[1].equalsIgnoreCase("natural")) {
                output.add("checkEnabled");
                output.add("enable");
                output.add("disable");
                output.add("pause");
                output.add("resume");
                output.add("addLevels");
                output.add("checkLevels");
                //output.add("checkTimer"); // not really useful so it's not listed
                output.add("rate");
            } else if (args[1].equalsIgnoreCase("raid")) {
                output.add("check");
                output.add("initiate");
                output.add("reset");
                output.add("fastforward");
                output.add("glow");
                output.add("fakeSpawn");
            } else if (args[1].equalsIgnoreCase("troupe")) {
                output.add("check");
                output.add("setTime");
                output.add("spawnNow");
                output.add("resetTimer");
            }
        } else if (args.length == 4) {
            if (args[1].equalsIgnoreCase("natural")
                && args[2].equalsIgnoreCase("addLevels")) {
                output.add("10.0");
                output.add("20.0");
                output.add("30.0");
                output.add("40.0");
            } else if (args[1].equalsIgnoreCase("natural")
                && args[2].equalsIgnoreCase("rate")) {
                output.add("0.5");
                output.add("1.0");
                output.add("2.0");
                output.add("5.0");
            } else if (args[1].equalsIgnoreCase("raid")
                && args[2].equalsIgnoreCase("fakeSpawn")) {
                for (String name : NamingHelper.SEASON_10_PLAYERS) {
                    output.add(name);
                }
            } else if (args[1].equalsIgnoreCase("troupe")
                && args[2].equalsIgnoreCase("setTime")) {
                output.add("0.5");
                output.add("5.0");
                output.add("10.0");
                output.add("15.0");
            }
        }
        return output;
    }

    @Command(
        name = "info",
        desc = "Information about loaded bots.",
        autofill = "infoAutofill"
    )
    public void info(CommandSender sender, @Arg("bot-name") String name) {
        if (name == null) {
            sender.sendMessage("Must provide name of specific bot.");
            return;
        }

        sender.sendMessage("Processing request...");

        scheduler.runTaskAsynchronously(plugin, () -> {
            try {
                Terminator bot = manager.getFirst(name, (sender instanceof Player pl) ? pl.getLocation() : null);

                if (bot == null) {
                    sender.sendMessage("Could not find bot " + ChatColor.GREEN + name + ChatColor.RESET + "!");
                    return;
                }

                String botName = bot.getBotName();
                float h = bot.getBotHealth();
                float mh = bot.getBotMaxHealth();
                String strHth = (h > mh * 0.5 ? ChatColor.GREEN : h > mh * 0.25 ? ChatColor.YELLOW : ChatColor.RED)
                    + formatter.format(h) + ChatColor.GRAY
                    + "/" + ChatColor.GREEN + formatter.format(mh);
                World w = bot.getBukkitEntity().getWorld();
                String strWld = ChatColor.YELLOW + w.getName() + ChatColor.RESET + " - " + ChatColor.GREEN + w.getEnvironment().name();
                Location loc = bot.getLocation();
                String strLoc = ChatColor.YELLOW + formatter.format(loc.getX()) + ", " + formatter.format(loc.getY()) + ", " + formatter.format(loc.getZ());
                Vector vel = bot.getVelocity();
                String strVel = ChatColor.AQUA + formatter.format(vel.getX()) + ", " + formatter.format(vel.getY()) + ", " + formatter.format(vel.getZ());
                String strLOD = ChatColor.LIGHT_PURPLE + String.format("%.2f", bot.getLODFactor());
                String strDsp = ChatColor.LIGHT_PURPLE + String.format("%.2f", bot.getTimeSpentAtLowestLOD() / 60.0)
                    + " mins/" + String.format("%.2f", bot.getDespawnTime() / 60.0);
                String strTemp = ChatColor.RED + bot.getBotTemperment().name();
                String strPan = ChatColor.BLUE + bot.getBotPanache().name();
                String strPer = ChatColor.GOLD + bot.getChatPersonality().name();

                sender.sendMessage(ChatUtils.LINE);
                sender.sendMessage(ChatColor.GREEN + botName);
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + "Health: " + strHth);
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + "World: " + strWld);
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + "Position: " + strLoc);
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + "Velocity: " + strVel);
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + "Level of Detail: " + strLOD + ChatColor.RESET + "; Despawn Timer: " + strDsp);
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + "Temperment: " + strTemp);
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + "Panache: " + strPan);
                sender.sendMessage(ChatUtils.BULLET_FORMATTED + "Chat Personality: " + strPer);
                sender.sendMessage(ChatUtils.LINE);
            } catch (Exception e) {
                sender.sendMessage(ChatUtils.EXCEPTION_MESSAGE);
            }
        });
    }

    @Autofill
    public List<String> infoAutofill(CommandSender sender, String[] args) {
        return args.length == 2 ? manager.fetchNames() : new ArrayList<>();
    }

    @Command(
        name = "count",
        desc = "Counts the amount of bots on screen by name.",
        // aliases = {
        //         "list"
        // },
        autofill = "countAutofill"
    )
    public void count(CommandSender sender, @OptArg("type") String type) {
        boolean isSeparate = type != null && type.trim().toLowerCase().equals("separate");
        // Separate count
        if (isSeparate) {
            var rets = manager.fetchNamesSeparate();
            var loaded = rets.loaded;
            var unloaded = rets.unloaded;
            Map<String, Integer>
                freqMapLoaded = loaded.stream().collect(Collectors.toMap(s -> s, s -> 1, Integer::sum)),
                freqMapUnloaded = unloaded.stream().collect(Collectors.toMap(s -> s, s -> 1, Integer::sum));
            List<Entry<String, Integer>>
                entriesLoaded = freqMapLoaded.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).collect(Collectors.toList()),
                entriesUnloaded = freqMapUnloaded.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).collect(Collectors.toList());

            sender.sendMessage(ChatUtils.LINE);
            sender.sendMessage("-- " + ChatColor.GOLD + ChatColor.UNDERLINE + "Unloaded" + ChatColor.RESET + " --");
            entriesUnloaded.forEach(en -> sender.sendMessage(ChatColor.GOLD + en.getKey()
                + ChatColor.RESET + " - " + ChatColor.BLUE + en.getValue().toString() + ChatColor.RESET));
            sender.sendMessage("Total bots (unloaded): " + ChatColor.BLUE + freqMapUnloaded.values().stream().reduce(0, Integer::sum) + ChatColor.RESET);

            sender.sendMessage("-- " + ChatColor.GREEN + ChatColor.UNDERLINE + "Loaded" + ChatColor.RESET + " --");
            entriesLoaded.forEach(en -> sender.sendMessage(ChatColor.GREEN + en.getKey()
                + ChatColor.RESET + " - " + ChatColor.BLUE + en.getValue().toString() + ChatColor.RESET));
            sender.sendMessage("Total bots (loaded): " + ChatColor.BLUE + freqMapLoaded.values().stream().reduce(0, Integer::sum) + ChatColor.RESET);
            sender.sendMessage(ChatUtils.LINE);
            return;
        }
        // Total count
        List<String> names = manager.fetchNames();
        Map<String, Integer> freqMap = names.stream().collect(Collectors.toMap(s -> s, s -> 1, Integer::sum));
        List<Entry<String, Integer>> entries = freqMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).collect(Collectors.toList());

        sender.sendMessage(ChatUtils.LINE);
        entries.forEach(en -> sender.sendMessage(ChatColor.GREEN + en.getKey()
                + ChatColor.RESET + " - " + ChatColor.BLUE + en.getValue().toString() + ChatColor.RESET));
        sender.sendMessage("Total bots: " + ChatColor.BLUE + freqMap.values().stream().reduce(0, Integer::sum) + ChatColor.RESET);
        sender.sendMessage(ChatUtils.LINE);
    }

    @Autofill
    public List<String> countAutofill(CommandSender sender, String[] args) {
        if (args.length != 2)
            return new ArrayList<String>();
        return List.of("total", "separate");
    }

    @Command(
        name = "reset",
        desc = "Remove all loaded bots."
    )
    public void reset(CommandSender sender) {
        sender.sendMessage("Removing every bot...");
        int size = manager.getBotCount();
        manager.reset();
        sender.sendMessage("Removed " + ChatColor.RED + ChatUtils.NUMBER_FORMAT.format(size) + ChatColor.RESET + " entit" + (size == 1 ? "y" : "ies") + ".");
    }

    /*
     * EVENTUALLY, we should make a command parent hierarchy system soon too! (so we don't have to do this crap)
     * basically, in the @Command annotation, you can include a "parent" for the command, so it will be a subcommand under the specified parent
     * ^ yeah, that's not happening.
     */
    @Command(
        name = "settings",
        desc = "Make changes to the global configuration file and bot-specific settings.",
        aliases = "options",
        autofill = "settingsAutofill"
    )
    public void settings(CommandSender sender, List<String> args) {
        String arg1 = args.isEmpty() ? null : args.get(0);
        String arg2 = args.size() < 2 ? null : args.get(1);

        String extra = ChatColor.GRAY + " [" + ChatColor.YELLOW + "/bot settings" + ChatColor.GRAY + "]";

        boolean noActualOptions = false;
        if (arg1 == null) {
            noActualOptions = true;
        } else if (arg1.equalsIgnoreCase("addplayerlist")) {
            if (arg2 == null) {
                sender.sendMessage("Adding bots to the player list is currently " + (manager.addToPlayerList() ? ChatColor.GREEN + "enabled" : ChatColor.RED + "disabled") + ChatColor.RESET + ".");
                return;
            }
            if (!arg2.equals("true") && !arg2.equals("false")) {
                sender.sendMessage(ChatColor.RED + "You must specify true or false!");
                return;
            }
            manager.setAddToPlayerList(Boolean.parseBoolean(arg2));
            sender.sendMessage("Adding bots to the player list is now " + (manager.addToPlayerList() ? ChatColor.GREEN + "enabled" : ChatColor.RED + "disabled") + ChatColor.RESET + ".");
        } else if (arg1.equalsIgnoreCase("debugverbosity")) {
            if (arg2 == null) {
                sender.sendMessage("Current debug verbosity level is: " + TerminatorPlusPlus.getDebugVerbosity());
                return;
            }
            try {
                int debugLevel = Integer.parseInt(arg2.trim());
                if (debugLevel < 0) debugLevel = 0;
                TerminatorPlusPlus.setDebugVerbosity(debugLevel);
                sender.sendMessage("Debug verbosity set to level " + debugLevel + ".");
            }
            catch (NumberFormatException e) {
                sender.sendMessage("Verbosity argument \"" + arg2 + "\" is not a valid integer.");
            }
        } else if (arg1.equalsIgnoreCase("talkingBots")) {
            if (arg2 == null) {
                sender.sendMessage("Current bot talking mode: " + TerminatorPlusPlus.getBotTalking().name() + ".");
                return;
            }
            BotTalkingMode mode = null;
            String namedMode = arg2.trim().toLowerCase();
            for (BotTalkingMode possibleMode : BotTalkingMode.values()) {
                if (namedMode.equals(possibleMode.name().toLowerCase())) {
                    mode = possibleMode;
                    break;
                }
            }
            if (mode == null) {
                sender.sendMessage("Invalid bot talking mode given of \"" + arg2.trim() + "\"");
                return;
            }
            TerminatorPlusPlus.setBotTalking(mode);
            sender.sendMessage("Bot talking mode set to: " + mode + ".");
        } else if (arg1.equalsIgnoreCase("advancementMessagesRanged")) {
            if (arg2 == null) {
                sender.sendMessage("Are bot advancement messages ranged-based: "
                    + (TerminatorPlusPlus.doAltAdvancementsMessages() ? "yes" : "no") + '.');
                return;
            }
            boolean value = Boolean.parseBoolean(arg2.trim().toLowerCase());
            TerminatorPlusPlus.setAltAdvancementsMessages(value);
            sender.sendMessage("Bot advancement messages are set to be "
                + (value ? ChatColor.GOLD + "based on range" : ChatColor.GREEN + "global")
                + ChatColor.RESET + ".");
        } else if (arg1.equalsIgnoreCase("spectatorLocalChat")) {
            if (arg2 == null) {
                sender.sendMessage("Are spectator messages local: "
                    + (TerminatorPlusPlus.areSpectatorMessagesLocal() ? "yes" : "no") + '.');
                return;
            }
            boolean value = Boolean.parseBoolean(arg2.trim().toLowerCase());
            TerminatorPlusPlus.setSpectatorMessagesLocal(value);
            sender.sendMessage("Spectator local messages are now "
                + (value ? ChatColor.GOLD + "only seen by other spectators" : ChatColor.GREEN + "seen by all players")
                + ChatColor.RESET + ".");
        } else if (arg1.equalsIgnoreCase("coloredChat")) {
            if (arg2 == null) {
                sender.sendMessage("Are chat messaged colored: " + (TerminatorPlusPlus.isChatColored() ? "yes" : "no") + '.');
                return;
            }
            boolean value = Boolean.parseBoolean(arg2.trim().toLowerCase());
            TerminatorPlusPlus.setChatColored(value);
            sender.sendMessage("Bot talking mode set to: " + value + ".");
        } else {
            noActualOptions = true;
        }

        if (noActualOptions) {
            sender.sendMessage(ChatUtils.LINE);
            sender.sendMessage(ChatColor.GOLD + "Bot Settings" + extra);
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "debugverbosity" + ChatUtils.BULLET_FORMATTED + "Checks/updates level of debug logging/info given. 0 is none.");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "talkingBots" + ChatUtils.BULLET_FORMATTED + "Whether/in what way bots send messages (disabled, in chat, or above their heads).");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "coloredChat" + ChatUtils.BULLET_FORMATTED + "Whether bot & player message contents in chat are colorful.");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "advancementMessagesRanged" + ChatUtils.BULLET_FORMATTED + "Whether bot advancement notifications are range-limited (intercepts all normal advancement messages).");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "spectatorLocalChat" + ChatUtils.BULLET_FORMATTED + "Whether spectator messages are only seen by other spectators.");
            sender.sendMessage(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "addplayerlist" + ChatUtils.BULLET_FORMATTED + "Adds newly spawned bots to the player list. This allows the bots to be affected by player selectors like @a and @p.");
            sender.sendMessage(ChatUtils.LINE);
        }
    }

    @Autofill
    public List<String> settingsAutofill(CommandSender sender, String[] args) {
        List<String> output = new ArrayList<>();

        // More settings:
        // setitem
        // tpall
        // tprandom
        // hidenametags or nametags <show/hide>
        // sitall
        // lookall

        // ^^ what is that about? those are referenced nowhere else here

        if (args.length == 2) {
            output.add("debugverbosity");
            output.add("talkingBots");
            output.add("coloredChat");
            output.add("advancementMessagesRanged");
            output.add("spectatorLocalChat");
            output.add("addplayerlist");
        } else if (args.length == 3) {
            if (args[1].equalsIgnoreCase("debugverbosity")) {
                output.add("0");
                output.add("1");
                output.add("2");
                output.add("3"); // might go more than that but whatever
            }
            else if (args[1].equalsIgnoreCase("talkingBots")) {
                for (var possibleMode : BotTalkingMode.values()) {
                    output.add(possibleMode.name());
                }
            }
            else if (args[1].equalsIgnoreCase("coloredChat")
                  || args[1].equalsIgnoreCase("advancementMessagesRanged")
                  || args[1].equalsIgnoreCase("spectatorLocalChat")
                  || args[1].equalsIgnoreCase("addplayerlist")) {
                output.add("true");
                output.add("false");
            }
        }

        return output;
    }

    @Command(
        name = "skin",
        desc = "Operations related to skin fetching & caching.",
        autofill = "skinAutofill"
    )
    public void skin(CommandSender sender, @Arg("operation") String op, @OptArg("arg1") String arg1) {
        if (op.equals("clearNull")) {
            MojangAPI.clearCache(true);
            sender.sendMessage(ChatColor.GREEN + "Skin cache null entries successfully cleared");
            TerminatorPlusPlus.log(Level.INFO, "Skin cache null entries cleared via command by sender \"" + sender.getName() + "\"");
        } else if (op.equals("clearFull")) {
            MojangAPI.clearCache(false);
            sender.sendMessage(ChatColor.GREEN + "Skin cache successfully emptied");
            TerminatorPlusPlus.log(Level.INFO, "Skin cache emptied via command by sender \"" + sender.getName() + "\"");
        } else if (op.equals("pull")) {
            if (arg1 == null || arg1.length() < 1) {
                sender.sendMessage(ChatColor.RED + "Cannot get skin of null/empty username");
                return;
            }
            // Pull the skin
            NamePair pair = NamePair.newWithIGN(arg1);
            String[] texture = pair.getOrGenerateTextures();
            // Generate the output
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            for (int i = 0; i < texture.length; i++) {
                sb.append('"').append(texture[i]).append('"');
                if (i != texture.length - 1)
                    sb.append(", ");
            }
            sb.append(']');

            // Send & format the output
            String networkString = "Skin \"" + arg1 + "\" received from Mojang's database: " + sb.toString();
            sender.sendMessage(networkString);
            TerminatorPlusPlus.log(Level.INFO, networkString);
        } else {
            sender.sendMessage(ChatColor.RED + "Invalid arguments; please specify a valid skin operation");
        }
    }

    @Autofill
    public List<String> skinAutofill(CommandSender sender, String[] args) {
        List<String> output = new ArrayList<>();
        if (args.length == 2) {
            output.add("pull");
            output.add("clearNull");
            output.add("clearFull");
        }
        return output;
    }


    @Command(
            name = "debug",
            desc = "Debug plugin code.",
            visible = false,
            autofill = "debugAutofill"
    )
    public void debug(CommandSender sender, @Arg("expression") String expression) {
        new Debugger(sender).execute(expression);
    }

    @Autofill
    public List<String> debugAutofill(CommandSender sender, String[] args) {
        return args.length == 2 ? new ArrayList<>(Debugger.AUTOFILL_METHODS) : new ArrayList<>();
    }

    private double parseDoubleOrRelative(String pos, Location loc, int type) {
        if (loc == null || pos.length() == 0 || pos.charAt(0) != '~')
            return Double.parseDouble(pos);
        double relative = pos.length() == 1 ? 0 : Double.parseDouble(pos.substring(1));
        switch (type) {
            case 0:
                return relative + Math.round(loc.getX() * 1000) / 1000D;
            case 1:
                return relative + Math.round(loc.getY() * 1000) / 1000D;
            case 2:
                return relative + Math.round(loc.getZ() * 1000) / 1000D;
            default:
                return 0;
        }
    }
}
