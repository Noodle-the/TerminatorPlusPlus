package net.nuggetmc.tplus.command.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.nuggetmc.tplus.TerminatorPlusPlus;
import net.nuggetmc.tplus.api.utils.ChatUtils;
import net.nuggetmc.tplus.command.CommandHandler;
import net.nuggetmc.tplus.command.CommandInstance;
import net.nuggetmc.tplus.command.annotation.Command;
import net.nuggetmc.tplus.utils.MCLogs;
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
        sender.sendMessage(NamedTextColor.GREEN + "Uploading debug info to mclogs...");
        String url = null;
        try {
            url = MCLogs.postInfo();
        } catch (Exception e) {
            String error = e.getMessage();
            sender.sendMessage(NamedTextColor.RED + "Failed to upload debug info to mclogs: " + error);
            return;
        }
        sender.sendMessage(NamedTextColor.GREEN + "Debug info uploaded to " + url);
    }


    private void rootInfoSetup() {
        ComponentBuilder message = new ComponentBuilder();
        String pluginName = TerminatorPlusPlus.getInstance().getName();

        message.append(ChatUtils.LINE + "\n");
        message.append(NamedTextColor.GOLD + pluginName + NamedTextColor.GRAY + " [v" + TerminatorPlusPlus.getVersion() + "]\n");
        message.append("\nPlugin Information:\n");
        message.append(ChatUtils.BULLET_FORMATTED + "Author" + ChatUtils.BULLET_FORMATTED + NamedTextColor.LIGHT_PURPLE
            + "Noodle" + ChatUtils.BULLET_FORMATTED + NamedTextColor.YELLOW + "HorseNuggets\n");
        message.append("\n");
        message.event((ClickEvent) null);
        message.event((HoverEvent) null);
        message.append("\nPlugin Commands:\n");

        commandHandler.getCommands().forEach((name, command) -> {
            if (!name.equalsIgnoreCase(pluginName)) {
                message.append(ChatUtils.BULLET_FORMATTED + NamedTextColor.YELLOW + "/" + name + ChatUtils.BULLET_FORMATTED + command.getDescription() + "\n");
            }
        });

        message.append(ChatUtils.LINE);

        this.rootInfo = message.create();
    }
}
