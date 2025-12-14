package net.nuggetmc.tplus.api.talking;

import net.nuggetmc.tplus.api.Terminator.Personality;
import java.util.Random;

import org.bukkit.Sound;

public class BotChatPrompt {
    public enum BotChatMessageTopic {
        Clutch,
        Nearby,
        Boredom,
        Scared,
        InDanger,
        GotAKill,
        GotTheFinalKill,
        Mourn,
        GotAHit,
    }
    public enum BotChatPersonality {
        Normal,
        Manic,
        Wimp,
        Freak,
    }
    private static final BotChatPersonality[] allPersonalities = BotChatPersonality.values();
    public static BotChatPersonality convertToChatPersonality(Personality personality) {
        Random rand = new Random();
        switch (personality) {
            case Normal:
                return rand.nextDouble() < 0.7 ? BotChatPersonality.Normal : allPersonalities[rand.nextInt(allPersonalities.length)];
            case Mellow:
                return rand.nextDouble() < 0.94 ? BotChatPersonality.Wimp : BotChatPersonality.Freak;
            case Aggressive:
                return BotChatPersonality.Manic;
            case Pyromaniac:
                return rand.nextDouble() < 0.94 ? BotChatPersonality.Manic : BotChatPersonality.Freak;
            case Fearful:
                return rand.nextDouble() < 0.75 ? BotChatPersonality.Wimp : BotChatPersonality.Freak;
            default:
                return null; // we don't want undefined ones!
        }
    }
    public static class ChatSoundData {
        public final Sound sound;
        public final float basePitch;
        public ChatSoundData(Sound sound, float basePitch) {
            this.sound = sound;
            this.basePitch = basePitch;
        }
    }
    private static final boolean USE_SAME_SOUND_FOR_ALL = true;
    public static ChatSoundData getChatSound(BotChatPersonality personality) {
        if (USE_SAME_SOUND_FOR_ALL)
            // has a nice pop to it
            return new ChatSoundData(Sound.BLOCK_BEEHIVE_ENTER, 1.65f);
        
        // MORE GOOD KINDA BASIC ONES:
        // Sound.
        // 
        // I used all the good ones or they're commented out...
            
        switch (personality) {
            case Normal:
                // it's ok. pretty plain
                return new ChatSoundData(Sound.BLOCK_CRAFTER_CRAFT, 1.1f);
            case Manic:
                // it's metal, dude
                return new ChatSoundData(Sound.BLOCK_VAULT_CLOSE_SHUTTER, 1.2f);
                // return new ChatSoundData(Sound.BLOCK_BONE_BLOCK_HIT, 1.15f);
                // return new ChatSoundData(Sound.BLOCK_CHAIN_HIT, 0.9f);
            case Wimp:
                // a little sing-song voice
                return new ChatSoundData(Sound.BLOCK_AMETHYST_BLOCK_HIT, 1.125f);
            case Freak:
                // they're always moist
                return new ChatSoundData(Sound.BLOCK_WET_SPONGE_BREAK, 0.9f);
                // return new ChatSoundData(Sound.BLOCK_WET_SPONGE_HIT, 0.9f);
            default:
                return null; // we don't want undefined ones!
        }
    }

    private final BotChatMessageTopic topic;
    private final Object data;

    public BotChatPrompt(BotChatMessageTopic topic) {
        this(topic, null);
    }
    public BotChatPrompt(BotChatMessageTopic topic, Object data) {
        this.topic = topic;
        this.data = data;
    }

    public BotChatMessageTopic getTopic() {
        return topic;
    }

    public Object getGenericData() {
        return data;
    }

    @SuppressWarnings("unchecked")
    public <T> T getData() {
        try {
            return (T)this.data;
        }
        catch (ClassCastException e) {
            return null;
        }
    }

    public static class BotTalkReturnVal {
        public String plainMessage;
        public String chatMessage;
    }
    public BotTalkReturnVal generateFullChatMessage(String botName, BotChatPersonality chatPersonality, boolean addUsername) {
        StringBuilder sb = new StringBuilder();

        // then actually get to the message part
        // get the sentence outline
        String baseSentence = BotChatDict.getSentence(this.topic);

        double lowerChance = 0.0;
        double upperChance = 0.0;
        switch (chatPersonality) {
            case Manic:
                upperChance = 1.0;
                break;
            case Wimp:
                lowerChance = 1.0;
                break;
            case Freak:
                upperChance = 0.17;
                lowerChance = 0.17;
                break;
            default:
                break;
        }
        lowerChance = 1.0 - lowerChance;
        
        // iterate through it (each part after being split into tokens) and add each part to the SB
        // possible generating phrases to fill in the holes
        char c;
        int j;
        Random rand = new Random();
        double r;
        boolean escaped = false;
        for (int i = 0; i < baseSentence.length(); ++i)
        {
            c = baseSentence.charAt(i);
            // Escape the next character if the tell is given
            if (c == '/') {
                escaped = true;
                continue;
            }
            // Replace phrase if this is the start of one
            if (!escaped && c == '<') {
                // See if there is an end to the phrase
                j = baseSentence.indexOf('>', i);
                if (i + 1 < j) {
                    sb.append(BotChatDict.getPhrase(baseSentence.substring(i + 1, j), chatPersonality));
                    i = j;
                    continue;
                }
            }
            // Chance to change its case
            r = rand.nextDouble();
            if (r < upperChance)
                c = Character.toUpperCase(c);
            else if (r < lowerChance)
                c = Character.toLowerCase(c);
            // Otherwise just add the character and move on
            sb.append(c);
            escaped = false;
        }

        // Build the normal string
        var res = new BotTalkReturnVal();
        res.plainMessage = sb.toString();

        // Maybe add the bot's name to a version of it
        if (addUsername) {
            sb.insert(0, "> ");
            sb.insert(0, botName);
            sb.insert(0, '<');
            res.chatMessage = sb.toString();
        }
        
        return res;
    }
}