package net.nuggetmc.tplus;

import net.nuggetmc.tplus.api.TerminatorPlusAPI;
import net.nuggetmc.tplus.bot.BotManagerImpl;
import net.nuggetmc.tplus.bridge.InternalBridgeImpl;
import net.nuggetmc.tplus.command.CommandHandler;
import net.nuggetmc.tplus.extras.NamingHelper;

import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class TerminatorPlusPlus extends JavaPlugin {

    public static final String REQUIRED_VERSION = "1.21.1";
    
    public enum BotTalkingMode {
        Disabled,
        Chat,
        AboveHead,
        Both,
    }

    private static TerminatorPlusPlus instance;
    private static String version;
    private static String mcVersion;
    private static int debugVerbosity = 0;
    private static BotTalkingMode botTalkingMode = BotTalkingMode.Both;

    private static boolean correctVersion;

    private BotManagerImpl manager;
    private CommandHandler handler;
    private NamingHelper namingHelper;

    public static TerminatorPlusPlus getInstance() {
        return instance;
    }

    public static boolean isDebugVerbosity(int minVerbosity) {
        return debugVerbosity >= minVerbosity;
    }

    public static int getDebugVerbosity() {
        return debugVerbosity;
    }

    public static void setDebugVerbosity(int verbosity) {
        // Update bots if they need it
        if (instance != null && instance.manager != null) {
            instance.manager.fetch().forEach(bot -> {
                bot.updateDebugVerbosity(verbosity);
            });
        }
        debugVerbosity = verbosity;
    }

    public static boolean doBotsTalk() {
        return !isBotTalkingMode(BotTalkingMode.Disabled);
    }

    public static boolean isBotTalkingMode(BotTalkingMode mode) {
        return botTalkingMode.equals(mode);
    }

    public static boolean doBotsTalkInChat() {
        return botTalkingMode.equals(BotTalkingMode.Chat)
            || botTalkingMode.equals(BotTalkingMode.Both);
    }

    public static boolean isBotChatProximity() {
        return botTalkingMode.equals(BotTalkingMode.Both);
    }

    public static boolean doBotsTalkAboveHeads() {
        return botTalkingMode.equals(BotTalkingMode.AboveHead)
            || botTalkingMode.equals(BotTalkingMode.Both);
    }

    public static BotTalkingMode getBotTalking() {
        return botTalkingMode;
    }

    public static void setBotTalking(BotTalkingMode mode) {
        botTalkingMode = mode;
    }

    public static String getVersion() {
        return version;
    }

    public static boolean isCorrectVersion() {
        return correctVersion;
    }

    public static String getMcVersion() {
        return mcVersion;
    }

    public BotManagerImpl getManager() {
        return manager;
    }

    public CommandHandler getHandler() {
        return handler;
    }

    public NamingHelper getNamingHelper() {
        return namingHelper;
    }

    @Override
    public void onEnable() {
        instance = this;
        version = getDescription().getVersion();

        mcVersion = Bukkit.getServer().getMinecraftVersion();
        correctVersion = mcVersion.equals(REQUIRED_VERSION);
        getLogger().info("Running on version: " + mcVersion + ", required version: " + REQUIRED_VERSION + ", correct version: " + correctVersion);

        // Create Instances
        this.manager = new BotManagerImpl();
        this.handler = new CommandHandler(this);
        
        // Create Bonus HC-specific instance(s)
        this.namingHelper = new NamingHelper();

        TerminatorPlusAPI.setBotManager(manager);
        TerminatorPlusAPI.setInternalBridge(new InternalBridgeImpl());

        // Register event listeners
        this.registerEvents(manager);

        if (!correctVersion) {
            for (int i = 0; i < 20; i++) { // Kids are stupid so we need to make sure they see this
                getLogger().severe("----------------------------------------");
                getLogger().severe("TerminatorPlus is not compatible with your server version!");
                getLogger().severe("You are running on version: " + mcVersion + ", required version: " + REQUIRED_VERSION);
                getLogger().severe("Either download the correct version of TerminatorPlus or update your server. (https://papermc.io/downloads)");
                getLogger().severe("----------------------------------------");
            }
        }
    }

    @Override
    public void onDisable() {
        manager.reset();
    }

    public void sendGlobalChatMessage(String message) {
        for (Player p : this.getServer().getOnlinePlayers()) {
            p.sendMessage(message);
        }
    }

    private void registerEvents(Listener... listeners) {
        Arrays.stream(listeners).forEach(li -> this.getServer().getPluginManager().registerEvents(li, this));
    }
}
