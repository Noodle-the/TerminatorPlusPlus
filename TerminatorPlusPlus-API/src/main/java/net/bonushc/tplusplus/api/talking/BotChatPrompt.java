package net.bonushc.tplusplus.api.talking;

import static java.util.Map.entry;
import java.util.Map;
import java.util.Random;
import java.util.Stack;

import org.bukkit.Sound;

import net.bonushc.tplusplus.api.Terminator.Panache;
import net.bonushc.tplusplus.api.Terminator.Temperment;

public class BotChatPrompt {
    public enum BotChatMessageTopic {
        Clutch,
        NearbyPlayer,
        NearbyNonPlayer,
        Boredom,
        ConversationStart,
        ConversationRespondPlayer,
        ConversationRespondBot,
        Scared,
        InDanger,
        GotAKillNonPlayer,
        GotAKillPlayerDirect,
        GotAKillPlayerIndirect,
        GotTheFinalKill,
        Mourn,
        GotAHitNonPlayer,
        GotAHitPlayer,
        GotHitGeneric,
        GotHitByPlayer,
    }
    public enum BotChatPersonality {
        Normal,
        Manic,
        Wimp,
        Freak,
    }
    private static final BotChatPersonality[] allPersonalities = BotChatPersonality.values();
    public static BotChatPersonality convertToChatPersonality(Temperment temperment) {
        Random rand = new Random();
        double firstRand = rand.nextDouble();
        switch (temperment) {
            case Normal:
                if (firstRand < 0.5)
                    return BotChatPersonality.Normal;
                break;
            case Mellow:
                if (firstRand < 0.75)
                    return BotChatPersonality.Wimp;
                if (firstRand < 0.8)
                    return BotChatPersonality.Freak;
                break;
            case Fearful:
                if (firstRand < 0.4)
                    return BotChatPersonality.Wimp;
                if (firstRand < 0.6)
                    return BotChatPersonality.Freak;
                if (firstRand < 0.8)
                    return BotChatPersonality.Manic;
                break;
            case Aggressive:
                if (firstRand < 0.4)
                    return BotChatPersonality.Manic;
                if (firstRand < 0.525)
                    return BotChatPersonality.Freak;
                break;
            default:
                return null; // we don't want undefined ones!
        }
        // Any fallthroughs are just randomized, for a little more variety
        return allPersonalities[rand.nextInt(0, allPersonalities.length)];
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

    private static class MessageStackFrame {
        public final String message;
        public int index;
        public MessageStackFrame(String message) {
            this.message = message;
            this.index = 0;
        }
    }
    private static final Map<Character, Character> shiftMap = Map.ofEntries(
        entry('`','~'), entry('q','Q'),  entry('a','A'),  entry('z','Z'),
        entry('1','!'), entry('w','W'),  entry('s','S'),  entry('x','X'),
        entry('2','@'), entry('e','E'),  entry('d','D'),  entry('c','C'),
        entry('3','#'), entry('r','R'),  entry('f','F'),  entry('v','V'),
        entry('4','$'), entry('t','T'),  entry('g','G'),  entry('b','B'),
        entry('5','%'), entry('y','Y'),  entry('h','H'),  entry('n','N'),
        entry('6','^'), entry('u','U'),  entry('j','J'),  entry('m','M'),
        entry('7','&'), entry('i','I'),  entry('k','K'),  entry(',','<'),
        entry('8','*'), entry('o','O'),  entry('l','L'),  entry('.','>'),
        entry('9','('), entry('p','P'),  entry(';',':'),  entry('/','?'),
        entry('0',')'), entry('[','{'),  entry('\'','"'),
        entry('-','_'), entry(']','}'),
        entry('=','+'), entry('\\','|')
        );
    private char getShiftedVer(char c) {
        return shiftMap.getOrDefault(c, c);
    }
    private boolean needsShift(char c) {
        return shiftMap.containsValue(c);
    }
    public String generateChatMessage(BotChatPersonality chatPersonality, Panache panache) {
        StringBuilder sb = new StringBuilder();

        // then actually get to the message part
        // get the sentence outline
        String baseSentence = BotChatDict.getSentence(this.topic);

        double lowerChance = 0.0;
        double upperChance = 0.0;
        double shiftInertia = 0.0;
        switch (chatPersonality) {
            case Manic:
                upperChance = 1.0;
                break;
            case Wimp:
                lowerChance = 1.0;
                break;
            case Freak:
                shiftInertia = 0.15;
                upperChance = 0.0175;
                break;
            default:
                shiftInertia = 0.035;
                lowerChance = 0.015;
                break;
        }
        
        // iterate through it (each part after being split into tokens) and add each part to the SB
        // possible generating phrases to fill in the holes
        Stack<MessageStackFrame> messageStack = new Stack<MessageStackFrame>();
        messageStack.add(new MessageStackFrame(baseSentence));
        MessageStackFrame curr;
        Random rand = new Random();
        boolean escaped = false, skipChar = false;
        boolean holdingShift = false;
        char c;
        int j, i;
        while (!messageStack.isEmpty())
        {
            curr = messageStack.peek();
            i = curr.index;

            // pop stack frame if it's out of bounds
            // (done at the beginning because the control flow of this function is weird)
            if (i >= curr.message.length()) {
                messageStack.pop();
                continue;
            }

            c = curr.message.charAt(i);
            // Escape the next character if the tell is given
            if (c == '/') {
                escaped = true;
                skipChar = true;
            }
            // Replace phrase if this is the start of one (add it to the stack)
            if (!escaped && c == '<') {
                // See if there is an end to the phrase
                j = curr.message.indexOf('>', i);
                if (i + 1 < j) {
                    messageStack.push(
                        new MessageStackFrame(
                            BotChatDict.getPhrase(curr.message.substring(i + 1, j), chatPersonality, panache, this.data)));
                    i = j;
                }
            }
            // Otherwise, just add the next character
            else if (!skipChar) {
                // Chance to change its case
                // by inertia:
                if (holdingShift) {
                    // sb.append('$'); // for debugging it. turns out it was the random caps that ruined it.
                    c = getShiftedVer(c);
                }
                // randomly:
                {
                    if (rand.nextDouble() < upperChance)
                        c = Character.toUpperCase(c);
                    else if (rand.nextDouble() < lowerChance)
                        c = Character.toLowerCase(c);
                }
                // Otherwise just add the character and move on
                sb.append(c);

                // Possibly save shift value for next time if it has enough inertia
                holdingShift = (holdingShift || needsShift(c)) && rand.nextDouble() < shiftInertia;
                escaped = false;
            }

            // Update index
            curr.index = i + 1;
            skipChar = false;
        }

        // Build the string
        return sb.toString();
    }
}