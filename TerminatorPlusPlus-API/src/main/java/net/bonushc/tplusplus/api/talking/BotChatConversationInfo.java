package net.bonushc.tplusplus.api.talking;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import net.bonushc.tplusplus.api.Terminator;

public class BotChatConversationInfo {
    private final Player p;

    public BotChatConversationInfo(Player p) {
        this.p = p;
    }
    
    public Player getPlayer() {
        return p;
    }

    private static final String PLUG = "<context>";
    // I could make these ShuffledArray's, but there's not too many of each,
    // and they shouldn't come up too often so I think the saved complexity is worth it
    private static final String[] PHRASES_HOLD_DIAMOND = new String[] {
        "<entity name><punct comma> feeling generous<punct question>",
        "<entity name><punct comma> got enough to share with the class<punct question>",
        "Stop flaunting your wealth, <entity name><punct>",
        "Drop the diamonds, <entity name><punct excited>",
    };
    private static final String[] PHRASES_HOLD = new String[] {
        "Nice <context> you got there<punct comma> <entity name><punct excited>",
        "<excl big><punct excited> Is that a <context><punct excited question>",
        "<entity name><punct comma> what're you holding that <context> for<punct question>",
        "Holding that <context><punct question> Show off<punct pensive>",
        "Hey <entity name><punct comma> that's a <adj good> <context><punct excited>",
        "<clause><punct comma> <entity name><punct comma> that's a <adj bad> <context><punct pensive>",
        "Only a <pronoun bad> lugs around a <context><punct excited>",
        "Carrying a <context><punct excited question> <entity name> must be a <pronoun good><punct excited>",
        "<entity name>'s <context> is <adj good><punct excited>",
        "Hand over the <context><punct comma> <entity name><punct>",
    };
    private static final String[] PHRASES_ARMOR = new String[] {
        "You really think that <context> will save you<punct question>",
        "<entity name>'s <context> is doing them no favors<punct pensive>",
        "<entity name><punct comma> upgrade your <context><punct>",
        "<entity name><punct excited> <adj good> <context><punct excited>",
        "<entity name><punct comma> <adj bad> <context><punct pensive>",
        "Gimme that <context><punct comma> <entity name><punct>",
    };
    private static final String[] PHRASES_MANY_ARROWS = new String[] {
        "<entity name><punct comma> you look like a pincushion<punct excited>",
        "<entity name> is looking like a hedgehog<punct pensive>",
        "Bad day at the arrow factory<punct comma> <entity name><punct question>",
    };
    private static final String[] PHRASES_ON_FIRE = new String[] {
        "<entity name><punct excited> You're on fire<punct excited>",
        "<entity name><punct excited> Get to water quick<punct excited>",
        "<entity name><punct comma> wish I could help you<punct pensive>",
        "<entity name><punct comma> your gameplay is fire<punct excited>",
        "Burn<punct comma> <entity name><punct comma> burn<punct>",
        "Looks like it burns<punct comma> <entity name><punct pensive>",
    };
    private static final String[] PHRASES_IN_WATER = new String[] {
        "Breaststroke<pucnt comma> <entity name><punct>",
        "<entity name><pucnt comma> you forgot your swimsuit<punct>",
        "<entity name> really does need a bath<punct>",
        "Try not to drown, <entity name><pucnt pensive>",
        "Everybody, <entity name>'s drowning<pucnt excited>",
    };
    private static final String[] PHRASES_LOW_HEALTH = new String[] {
        "<entity name><punct comma> you're a <context> heart hero<punct excited>",
        "Check tab<punct exclamation> <entity name>'s on <context> hearts<punct excited>",
        "<entity name><punct comma> need some help<punct excited question>",
        "<entity name> might die<punct pensive>",
        "<entity name><punct excited> Gapple<punct comma> now<punct excited>",
        "<entity name> needs healing<punct excited>",
        "<entity name>'s a noob lol",
        "<entity name> might be noobing out<punct pensive>",
    };
    private static final String[] PHRASES_SPRINTING = new String[] {
        "What's got you in such a hurry<punct comma> <entity name><punct question>",
        "<entity name> doesn't have time for this<punct>",
        "Run<punct comma> <entity name><punct excited>",
        "Get that exercise<punct comma> <entity name><punct excited>",
        "<entity name><punct comma> <excl><punct comma> get that cardio<punct excited>",
    };
    private static final String[] PHRASES_SNEAKING = new String[] {
        "<entity name><punct comma> what are we sneaking for<punct question>",
        "<entity name><punct comma> what's the holdup<punct question>",
        "Careful <entity name><punct excited>",
        "Get a move on<punct comma> <entity name><punct>",
    };
    private static final String[] PHRASES_HUNGRY = new String[] {
        "Eat something<punct comma> <entity name><punct>",
        "<entity name><punct comma> are you out of food<punct question>",
        "<entity name><punct comma> could you spare a morsel<punct question>",
    };
    private static final String[] PHRASES_SLEEPING = new String[] {
        "Nighty night <entity name><punct>",
        "Sweet dreams <entity name><punct excited>",
        "<entity name><punct excited> Wake up<punct excited>",
        "<entity name><punct comma> this is no time for dozing off<punct pensive>",
    };
    private static final String[] PHRASES_EXP_LEVEL = new String[] {
        "<entity name><punct comma> enchant<punct excited> You've got <context> levels<punct excited>",
    };
    private static final String[] PHRASES_OPERATOR = new String[] {
        "<entity name> is an op<punct>",
        "<entity name><punct comma> could you /give me some food<punct question>",
        "<entity name><punct comma> /kill @r PLEASE<punct excited>",
        "Someone needs to /deop <entity name><punct pensive>",
    };
    private static final String[] PHRASES_TEMPERMENT_NORMAL = new String[] {
        "",
    };
    private static final String[] PHRASES_TEMPERMENT_MELLOW = new String[] {
        "",
    };
    private static final String[] PHRASES_TEMPERMENT_AGGRESSIVE = new String[] {
        "",
    };
    private static final String[] PHRASES_TEMPERMENT_FEARFUL = new String[] {
        "",
    };
    private static final String[] PHRASES_PANACHE_NORMAL = new String[] {
        "",
    };
    private static final String[] PHRASES_PANACHE_ANGLER = new String[] {
        "",
    };
    private static final String[] PHRASES_PANACHE_ALCHEMIST = new String[] {
        "",
    };
    private static final String[] PHRASES_PANACHE_PYROMANIAC = new String[] {
        "",
    };
    private static final String[] PHRASES_PANACHE_RANGER = new String[] {
        "",
    };
    private static final String[] PHRASES_PANACHE_SUMMONER = new String[] {
        "",
    };
    private static final String[] PHRASES_CHAT_PERSONALITY_NORMAL = new String[] {
        "",
    };
    private static final String[] PHRASES_CHAT_PERSONALITY_MANIC = new String[] {
        "",
    };
    private static final String[] PHRASES_CHAT_PERSONALITY_WIMP = new String[] {
        "",
    };
    private static final String[] PHRASES_CHAT_PERSONALITY_FREAK = new String[] {
        "",
    };
    private class PhraseGenerator {
        private final String[] possiblePhrases;
        private final String plugWord;

        public PhraseGenerator(String[] possiblePhrases) {
            this(possiblePhrases, null);
        }
        public PhraseGenerator(String[] possiblePhrases, String plugWord) {
            this.possiblePhrases = possiblePhrases;
            this.plugWord = plugWord;
        }

        public String generate(Random rand) {
            String base = possiblePhrases[rand.nextInt(0, possiblePhrases.length)];
            return base.replace(PLUG, plugWord);
        }
    }
    public String generatePhrase() {
        // Try to find some notable features
        // (we're mostly just having fun here, there's no reason )
        Random rand = new Random();
        List<PhraseGenerator> phraseBook = new ArrayList<PhraseGenerator>();

        // Holding/wearing items
        PlayerInventory inv = p.getInventory();
        // Diamonds override all
        ItemStack is1 = inv.getItemInMainHand();
        ItemStack is2 = inv.getItemInOffHand();
        if (is1.getType() == Material.DIAMOND ||
            is2.getType() == Material.DIAMOND)
            return new PhraseGenerator(PHRASES_HOLD_DIAMOND).generate(rand);
        // Main hand (most important)
        addItemIfNotNothing(phraseBook, PHRASES_HOLD, is1);
        // Offhand (usually shield so not very important)
        if (rand.nextDouble() < 0.1) addItemIfNotNothing(phraseBook, PHRASES_HOLD, is1);
        // Armor
        if (rand.nextDouble() < 0.3) addItemIfNotNothing(phraseBook, PHRASES_ARMOR, inv.getHelmet());
        if (rand.nextDouble() < 0.3) addItemIfNotNothing(phraseBook, PHRASES_ARMOR, inv.getChestplate());
        if (rand.nextDouble() < 0.3) addItemIfNotNothing(phraseBook, PHRASES_ARMOR, inv.getLeggings());
        if (rand.nextDouble() < 0.3) addItemIfNotNothing(phraseBook, PHRASES_ARMOR, inv.getBoots());
        if (rand.nextDouble() < 0.3) addItemIfNotNothing(phraseBook, PHRASES_ARMOR, inv.getItemInOffHand());

        // Misc. player state
        if (p.getArrowsInBody() >= 5)
            phraseBook.add(new PhraseGenerator(PHRASES_MANY_ARROWS));
        if (p.getFireTicks() > 0)
            phraseBook.add(new PhraseGenerator(PHRASES_ON_FIRE));
        if (p.isInWaterOrBubbleColumn())
            phraseBook.add(new PhraseGenerator(PHRASES_IN_WATER));
        if (p.getHealth() <= p.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue() * 0.45)
            phraseBook.add(new PhraseGenerator(PHRASES_LOW_HEALTH,
                Integer.toString(Math.max(1, (int)((float)p.getHealth() * 0.5f)))));

        // Ones specific to bots
        if (p instanceof  Terminator t) {
            // Personality-based
            switch (t.getBotTemperment()) {
                case Normal ->      { phraseBook.add(new PhraseGenerator(PHRASES_TEMPERMENT_NORMAL)); }
                case Mellow ->      { phraseBook.add(new PhraseGenerator(PHRASES_TEMPERMENT_MELLOW)); }
                case Aggressive ->  { phraseBook.add(new PhraseGenerator(PHRASES_TEMPERMENT_AGGRESSIVE)); }
                case Fearful ->     { phraseBook.add(new PhraseGenerator(PHRASES_TEMPERMENT_FEARFUL)); }
            }
            switch (t.getBotPanache()) {
                case Normal ->      { phraseBook.add(new PhraseGenerator(PHRASES_PANACHE_NORMAL)); }
                case Angler ->      { phraseBook.add(new PhraseGenerator(PHRASES_PANACHE_ANGLER)); }
                case Alchemist ->   { phraseBook.add(new PhraseGenerator(PHRASES_PANACHE_ALCHEMIST)); }
                case Pyromaniac ->  { phraseBook.add(new PhraseGenerator(PHRASES_PANACHE_PYROMANIAC)); }
                case Ranger ->      { phraseBook.add(new PhraseGenerator(PHRASES_PANACHE_RANGER)); }
                case Summoner ->    { phraseBook.add(new PhraseGenerator(PHRASES_PANACHE_SUMMONER)); }
            }
            switch (t.getChatPersonality()) {
                case Normal ->  { phraseBook.add(new PhraseGenerator(PHRASES_CHAT_PERSONALITY_NORMAL)); }
                case Manic ->   { phraseBook.add(new PhraseGenerator(PHRASES_CHAT_PERSONALITY_MANIC)); }
                case Wimp ->    { phraseBook.add(new PhraseGenerator(PHRASES_CHAT_PERSONALITY_WIMP)); }
                case Freak ->   { phraseBook.add(new PhraseGenerator(PHRASES_CHAT_PERSONALITY_FREAK)); }
            }
        }
        // Ones specific to players
        else {
            // Movement
            if (p.isSprinting())
                phraseBook.add(new PhraseGenerator(PHRASES_SPRINTING));
            if (p.isSneaking())
                phraseBook.add(new PhraseGenerator(PHRASES_SNEAKING));

            // Misc. player state
            if (p.getFoodLevel() <= 10)
                phraseBook.add(new PhraseGenerator(PHRASES_HUNGRY));
            if (p.isSleeping())
                phraseBook.add(new PhraseGenerator(PHRASES_SLEEPING));
            if (rand.nextDouble() < 0.3)
                phraseBook.add(new PhraseGenerator(PHRASES_EXP_LEVEL, Integer.toString(p.getLevel())));
            if (p.isOp() && rand.nextDouble() < 0.2)
                phraseBook.add(new PhraseGenerator(PHRASES_OPERATOR));
        }

        if (phraseBook.isEmpty())
            return null;
        return phraseBook.get(rand.nextInt(0, phraseBook.size())).generate(rand);
    }

    private void addItemIfNotNothing(List<PhraseGenerator> list, String[] phrases, ItemStack item) {
        if (item == null || item.getType() == Material.AIR)
            return;
        list.add(new PhraseGenerator(phrases, item.displayName().examinableName()));
    }
}
