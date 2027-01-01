package net.bonushc.tplusplus;

import net.bonushc.tplusplus.api.TerminatorPlusPlusAPI;
import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.extras.NamingHelper;
import net.bonushc.tplusplus.api.extras.NamingHelper.NamePair;
import net.bonushc.tplusplus.bot.BotManagerImpl;
import net.bonushc.tplusplus.botspawning.Progression;
import net.bonushc.tplusplus.bridge.InternalBridgeImpl;
import net.bonushc.tplusplus.chat.ChatWorldManager;
import net.bonushc.tplusplus.command.CommandHandler;
import net.kyori.adventure.text.Component;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.logging.Level;

public class TerminatorPlusPlus extends JavaPlugin {

    public static final String REQUIRED_VERSION = "1.21.1";
    
    public enum BotTalkingMode
    {
        Disabled,
        Chat,
        AboveHead,
        Both,
    }

    private static TerminatorPlusPlus instance;
    private static String version;
    private static String mcVersion;
    private static int debugVerbosity = 0;
    private static boolean coloredChatMessages = true;
    private static boolean altAdvancementMessages = true;
    private static boolean spectatorMessagesLocal = false;
    private static BotTalkingMode botTalkingMode = BotTalkingMode.Both;
    public static final double PROXIMITY_CHAT_DISTANCE_PLAYERS = 60.0;
    public static final double PROXIMITY_CHAT_DISTANCE_BOTS = 52.5;
    public static final double DEATH_MESSAGE_DISTANCE_BOTS = 70.0;
    // vvv, breaks a lot of stuff if true (on entering different dimension,
    // vvv      wandering a bit too far, etc.), but it IS implemented...
    public static final boolean BOTS_DESPAWN_ON_UNLOAD = false;
    public static final boolean ALT_ADVANCEMENT_USERNAMES_COLORED = false;
    public static final double ALT_ADVANCEMENT_DISTANCE_BOT = 60.0;
    public static final double ALT_ADVANCEMENT_DISTANCE_PLAYER = 75.0;

    private static boolean correctVersion;

    private BotManagerImpl manager;
    private CommandHandler handler;
    private NamingHelper namingHelper;
    private ChatWorldManager chatWorldManager;

    public static TerminatorPlusPlus getInstance() {
        return instance;
    }

    public static void log(Level level, String message) {
        getInstance().getLogger().log(level, message);
    }

    public static void log(Level level, String message, Throwable exception) {
        getInstance().getLogger().log(level, message, exception);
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
            instance.manager.forEachBot((Terminator bot) -> {
                bot.updateDebugVerbosity(verbosity);
            });
        }
        debugVerbosity = verbosity;
    }

    public static boolean doAltAdvancementsMessages() {
        return altAdvancementMessages;
    }

    public static void setAltAdvancementsMessages(boolean value) {
        
        // Automatically turn off normal advancement messages if alt ones are enabled
        if (!altAdvancementMessages && value)
            for (var w : Bukkit.getWorlds())
                w.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        // And turn them on if you're turning it off
        // (this may be unwanted... but whatever)
        if (altAdvancementMessages && !value)
            for (var w : Bukkit.getWorlds())
                w.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, true);

        altAdvancementMessages = value;
    }

    public static boolean areSpectatorMessagesLocal() {
        return spectatorMessagesLocal;
    }

    public static void setSpectatorMessagesLocal(boolean value) {
        spectatorMessagesLocal = value;
    }

    public static boolean isChatColored() {
        return coloredChatMessages;
    }

    public static void setChatColored(boolean value) {
        coloredChatMessages = value;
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

    public Progression getProgression() {
        if (manager == null || manager.getNatBotSpawner() == null)
            return null;
        return manager.getNatBotSpawner().getProgression();
    }

    public NamingHelper getNamingHelper() {
        return namingHelper;
    }

    public NamePair generateNewNamePair() {
        return namingHelper.generateNewNamePair();
    }

    public ChatWorldManager getChatWorldManager() {
        return chatWorldManager;
    }

    @Override
    public void onEnable() {
        instance = this;
        version = getPluginMeta().getVersion();

        mcVersion = Bukkit.getServer().getMinecraftVersion();
        correctVersion = mcVersion.equals(REQUIRED_VERSION);
        getLogger().info("Running on version: " + mcVersion + ", required version: " + REQUIRED_VERSION + ", correct version: " + correctVersion);

        // Create Instances
        this.manager = new BotManagerImpl();
        this.handler = new CommandHandler(this);
        
        // Create Bonus HC-specific instance(s)
        this.namingHelper = new NamingHelper();
        this.chatWorldManager = new ChatWorldManager();
        this.chatWorldManager.setEnabled(true);

        TerminatorPlusPlusAPI.setBotManager(manager);
        TerminatorPlusPlusAPI.setInternalBridge(new InternalBridgeImpl());

        // Register event listeners
        this.registerEvents(manager, manager.getNatBotSpawner());

        // Default to alt advancements
        setAltAdvancementsMessages(true);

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

    public void sendGlobalChatMessage(Component message) {
        for (Player p : this.getServer().getOnlinePlayers()) {
            p.sendMessage(message);
        }
    }

    private void registerEvents(Listener... listeners) {
        Arrays.stream(listeners).forEach(li -> this.getServer().getPluginManager().registerEvents(li, this));
    }
}
