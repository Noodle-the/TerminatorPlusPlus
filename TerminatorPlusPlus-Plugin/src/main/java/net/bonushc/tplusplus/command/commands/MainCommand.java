package net.bonushc.tplusplus.command.commands;

import net.bonushc.tplusplus.TerminatorPlusPlus;
import net.bonushc.tplusplus.api.utils.ChatUtils;
import net.bonushc.tplusplus.command.CommandHandler;
import net.bonushc.tplusplus.command.CommandInstance;
import net.bonushc.tplusplus.command.annotation.Command;
import net.bonushc.tplusplus.utils.MCLogs;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class MainCommand extends CommandInstance {

    private BaseComponent[] rootInfo;

    public MainCommand(CommandHandler handler, String name, String description, String... aliases) {
        super(handler, name, description, aliases);
    }

    @Command
    public void root(CommandSender sender) {
        if (rootInfo == null) {
            rootInfoSetup();
        }

        sender.spigot().sendMessage(rootInfo);
    }

    @Command(
            name = "debuginfo",
            desc = "Upload debug info to mclo.gs"
    )
    public void debugInfo(CommandSender sender) {
        sender.sendMessage(ChatColor.GREEN + "Uploading debug info to mclogs...");
        String url = null;
        try {
            url = MCLogs.postInfo();
        } catch (Exception e) {
            String error = e.getMessage();
            sender.sendMessage(ChatColor.RED + "Failed to upload debug info to mclogs: " + error);
            return;
        }
        sender.sendMessage(ChatColor.GREEN + "Debug info uploaded to " + url);
    }


    private void rootInfoSetup() {
        ComponentBuilder message = new ComponentBuilder();
        String pluginName = TerminatorPlusPlus.getInstance().getName();

        message.append(ChatUtils.LINE + "\n");
        message.append(ChatColor.GOLD + pluginName + ChatColor.GRAY + " [v" + TerminatorPlusPlus.getVersion() + "]\n");
        message.append("\nPlugin Information:\n");
        message.append(ChatUtils.BULLET_FORMATTED + "Authors" + ChatUtils.BULLET_FORMATTED + ChatColor.LIGHT_PURPLE
            + "Noodle (++ Additions)" + ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "HorseNuggets (Original)\n");
        message.append("\n");
        message.event((ClickEvent) null);
        message.event((HoverEvent) null);
        message.append("\nPlugin Commands:\n");

        commandHandler.getCommands().forEach((name, command) -> {
            if (!name.equalsIgnoreCase(pluginName)) {
                message.append(ChatUtils.BULLET_FORMATTED + ChatColor.YELLOW + "/" + name + ChatUtils.BULLET_FORMATTED + command.getDescription() + "\n");
            }
        });

        message.append(ChatUtils.LINE);

        this.rootInfo = message.create();
    }
}
