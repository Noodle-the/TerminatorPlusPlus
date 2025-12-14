package net.bonushc.tplusplus.api;

public class TerminatorPlusPlusAPI {
    private static InternalBridge internalBridge;
    private static BotManager botManager;

    public static InternalBridge getInternalBridge() {
        return internalBridge;
    }

    public static void setInternalBridge(InternalBridge internalBridge) {
        TerminatorPlusPlusAPI.internalBridge = internalBridge;
    }

    public static BotManager getBotManager() {
        return botManager;
    }

    public static void setBotManager(BotManager botManager) {
        TerminatorPlusPlusAPI.botManager = botManager;
    }
}
