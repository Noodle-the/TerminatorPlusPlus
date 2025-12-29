package net.bonushc.tplusplus.api.talking;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.utils.ChatUtils;
import net.bonushc.tplusplus.api.utils.PlayerUtils;
import net.bonushc.tplusplus.api.utils.ShuffledArray;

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
    private static final ShuffledArray<String> PHRASES_HOLD_DIAMOND = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> feeling generous<punct question>",
        "<entity name><punct comma> got enough to share with the class<punct question>",
        "<entity name><punct comma> you rich <pronoun bad><punct pensive>",
        "Stop flaunting your wealth, <entity name><punct>",
        "Drop the diamonds<punct comma> <entity name><punct excited>",
        "Share the wealth<punct comma> <entity name><punct excited>",
    });
    private static final ShuffledArray<String> PHRASES_HOLD = new ShuffledArray<>(new String[] {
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
        "<entity name>'s carrying a <context><punct question> This world is unfair<punct pensive>",
        "<entity name><punct excited> Drop the <context><punct>",
        "<excl><punct comma> I wish I had a <context><punct pensive>",
        "<clause><punct comma> <entity name><punct comma> your <context> is unimpressive<punct>",
    });
    private static final ShuffledArray<String> PHRASES_ARMOR = new ShuffledArray<>(new String[] {
        "You really think that <context> will save you<punct question>",
        "<entity name>'s <context> is doing them no favors<punct pensive>",
        "<entity name><punct comma> upgrade your <context><punct>",
        "<entity name><punct excited> <adj good> <context><punct excited>",
        "<entity name><punct comma> <adj bad> <context><punct pensive>",
        "Gimme that <context><punct comma> <entity name><punct>",
        "<entity name><punct comma> that <context><punct question> Really<punct question>",
    });
    private static final ShuffledArray<String> PHRASES_MANY_ARROWS = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> you look like a pincushion<punct excited>",
        "<entity name> is looking like a hedgehog<punct pensive>",
        "Bad day at the arrow factory<punct comma> <entity name><punct question>",
        "Skeletons can't be that hard to kill<punct comma> <entity name><punct>",
    });
    private static final ShuffledArray<String> PHRASES_ON_FIRE = new ShuffledArray<>(new String[] {
        "<entity name><punct excited> You're on fire<punct excited>",
        "<entity name><punct excited> Get to water quick<punct excited>",
        "<entity name><punct comma> wish I could help you<punct pensive>",
        "<entity name><punct comma> your gameplay is fire<punct excited>",
        "Burn<punct comma> <entity name><punct comma> burn<punct>",
        "Looks like that burns<punct comma> <entity name><punct pensive>",
    });
    private static final ShuffledArray<String> PHRASES_IN_WATER = new ShuffledArray<>(new String[] {
        "Breaststroke<punct comma> <entity name><punct>",
        "<entity name><punct comma> you forgot your swimsuit<punct>",
        "<entity name> really does need a bath<punct>",
        "Try not to drown, <entity name><punct pensive>",
        "Everybody, <entity name>'s drowning<punct excited>",
    });
    private static final ShuffledArray<String> PHRASES_LOW_HEALTH = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> you're a <context> heart hero<punct excited>",
        "Check tab<punct exclamation> <entity name>'s on <context> hearts<punct excited>",
        "<entity name><punct comma> need some help<punct excited question>",
        "<entity name> might die<punct pensive>",
        "<entity name><punct excited> Gapple<punct comma> now<punct excited>",
        "<entity name> needs healing<punct excited>",
        "<entity name>'s a noob lol",
        "<entity name> might be noobing out<punct pensive>",
        "<entity name> is the next death<punct excited>",
    });
    private static final ShuffledArray<String> PHRASES_SPRINTING = new ShuffledArray<>(new String[] {
        "What's got you in such a hurry<punct comma> <entity name><punct question>",
        "<entity name> doesn't have time for this<punct>",
        "Run<punct comma> <entity name><punct excited>",
        "Get that exercise<punct comma> <entity name><punct excited>",
        "<entity name><punct comma> <excl><punct comma> get that cardio<punct excited>",
    });
    private static final ShuffledArray<String> PHRASES_SNEAKING = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> what are we sneaking for<punct question>",
        "<entity name><punct comma> what's the holdup<punct question>",
        "Careful <entity name><punct excited>",
        "Get a move on<punct comma> <entity name><punct>",
    });
    private static final ShuffledArray<String> PHRASES_HUNGRY = new ShuffledArray<>(new String[] {
        "Eat something<punct comma> <entity name><punct>",
        "<entity name><punct comma> are you out of food<punct question>",
        "<entity name><punct comma> could you spare a morsel<punct question>",
    });
    private static final ShuffledArray<String> PHRASES_SLEEPING = new ShuffledArray<>(new String[] {
        "Nighty night <entity name><punct>",
        "Sweet dreams <entity name><punct excited>",
        "<entity name><punct excited> Wake up<punct excited>",
        "<entity name><punct comma> this is no time for dozing off<punct pensive>",
    });
    private static final ShuffledArray<String> PHRASES_SHOULD_SLEEPING = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> it's nighttime<punct comma> sleep<punct excited>",
        "I hate phantoms<punct pensive> Sleep <entity name<punct excited>",
        "Getting tired<punct comma> <entity name><punct question>",
        "Can somebody please sleep<punct excited> <entity name><punct excited question>",
        "THE PHANTOMS ARE COMING<punct excited> <entity name><punct comma> sleep<punct excited>",
    });
    private static final ShuffledArray<String> PHRASES_EXP_LEVEL = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> enchant<punct excited> You've got <context> levels<punct excited>",
        "<entity name> has <context> levels<punct pensive> In case anybody wants them<punct>",
    });
    private static final ShuffledArray<String> PHRASES_OPERATOR = new ShuffledArray<>(new String[] {
        "<entity name> is an op<punct>",
        "<entity name><punct comma> could you /give me some food<punct question>",
        "<entity name><punct comma> /kill @r PLEASE<punct excited>",
        "Someone needs to /deop <entity name><punct pensive>",
    });
    private static final ShuffledArray<String> PHRASES_TEMPERMENT_NORMAL = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> you're so completely normal<punct>",
        "<entity name> isn't a <pronoun good> or a <pronoun bad><punct>",
        "I'd share a <noun good> with <entity name><punct>",
        "Please play for content<punct comma> <entity name><punct excited>",
        "<excl><punct excited> <entity name> is so uninteresting<punct excited>",
    });
    private static final ShuffledArray<String> PHRASES_TEMPERMENT_MELLOW = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> you're the chillest bot I know<punct>",
        "<excl><punct comma> <entity name><punct comma> let's hang out sometime<punct excited>",
        "<entity name> wouldn't hurt a <adj bad> fly<punct>",
        "<entity name> deserves a <noun good><punct excited>",
        "<entity name> might seem chill<punct pensive> But I know the real <entity name><punct>",
    });
    private static final ShuffledArray<String> PHRASES_TEMPERMENT_AGGRESSIVE = new ShuffledArray<>(new String[] {
        "<entity name> is a <adj bad> psycho<punct excited>",
        "<entity name> would even hurt a <adj good> fly<punct excited>",
        "Everybody stay away from <entity name><punct excited>",
        "Please mellow out, <entity name><punct pensive>",
        "<entity name> is a real softie on the inside<punct>",
        "I hate <noun bad> like <entity name> hates <noun good><punct>",
    });
    private static final ShuffledArray<String> PHRASES_TEMPERMENT_FEARFUL = new ShuffledArray<>(new String[] {
        "Grow a spine<punct comma> <entity name><punct>",
        "Hey <entity name><punct comma> BOO<punct excited>",
        "I heard <entity name> has <phobia><punct>",
        "Hey <entity name><punct comma> is it true you have <phobia><punct question>",
        "<entity name><punct comma> you're giving me <phobia> <adv bad><punct>",
    });
    private static final ShuffledArray<String> PHRASES_PANACHE_NORMAL = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> your combat skills are adequately <adj good><punct>",
        "<entity name><punct comma> I find you <adv noun> plain<punct pensive>",
        "<entity name>'s idea of a good day is <noun good><punct>",
        "I don't think you're half <adj bad><punct comma> <entity name><punct>",
        "Anybody else think <entity name> is boring<punct excited question>",
    });
    private static final ShuffledArray<String> PHRASES_PANACHE_ANGLER = new ShuffledArray<>(new String[] {
        "<excl big><punct comma> I think <entity name> has scurvy<punct pensive>",
        "<entity name> sure does catch a good fish<punct>",
        "<entity name> called me a landlubber<punct pensive> <excl pain><punct excited>",
        "<punct big><punct excited> Pretty sure <entity name> is illiterate<punct pensive>",
        "<entity name> reeks <adv bad><punct pensive>",
    });
    private static final ShuffledArray<String> PHRASES_PANACHE_ALCHEMIST = new ShuffledArray<>(new String[] {
        "<excl scared><punct excited> Pretty sure <entity name> is doping<punct pensive>",
        "<clause><punct comma> <entity name> is not sober<punct>",
        "<entity name> is <adv good> intelligent<punct excited>",
        "<entity name><punct comma> when did you get blaze powder<punct excited question>",
        "<entity name><punct comma> hand me some of those potions<punct>",
    });
    private static final ShuffledArray<String> PHRASES_PANACHE_PYROMANIAC = new ShuffledArray<>(new String[] {
        "<entity name> is an arsonist<punct pensive> <excl scared><punct excited>",
        "<entity name><punct comma> be careful with that TNT<punct pensive>",
        "<entity name> sure likes to blow <adj bad> stuff up<punct>",
        "<entity name><punct comma> cool it with the pyromania<punct> I've got <phobia><punct excited>",
        "I didn't burn your house down<punct comma> <entity name> did",
    });
    private static final ShuffledArray<String> PHRASES_PANACHE_RANGER = new ShuffledArray<>(new String[] {
        "<entity name> saw what you did<punct>",
        "<entity name><punct excited> Don't shoot<punct comma> I'm friendly<punct excited>",
        "<entity name>'s got 20/20 vision<punct>",
        "<entity name><punct comma> I found your sniper's nest<punct>",
        "<excl scared><punct excited> Put that bow away <entity name><punct excited>",
    });
    private static final ShuffledArray<String> PHRASES_PANACHE_SUMMONER = new ShuffledArray<>(new String[] {
        "I think <entity name> is hacking<punct pensive>",
        "<entity name><punct comma> spawn eggs are cheating<punct pensive>",
        "<excl scared><punct excited> I saw <entity name> TP<punct excited>",
        "<entity name><punct comma> hand me some of those notch apples<punct pensive>",
        "<entity name><punct comma> do you ever play fair<punct question>",
    });
    private static final ShuffledArray<String> PHRASES_CHAT_PERSONALITY_NORMAL = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> you talk so normal<punct pensive>",
        "I can't stand <entity name>'s <adj bad> banality<punct excited>",
        "<excl><punct comma> <entity name> doesn't get out enough<punct>",
        "<entity name> is both <adj good> and <adj bad><punct>",
        "<clause><punct comma> <entity name> is <adv good> typical<punct pensive>",
    });
    private static final ShuffledArray<String> PHRASES_CHAT_PERSONALITY_MANIC = new ShuffledArray<>(new String[] {
        "Please slow down<punct comma> <entity name><punct pensive>",
        "Did anyone hear what <entity name> just said<punct excited question> <excl pain><punct pensive>",
        "Take a chill pull<punct comma> <entity name><punct>",
        "Calm down for just one second of your <adj bad> life<punct comma> <entity name><punct excited>",
        "<excl excited><punct excited> <excl big><punct excited> <entity name><punct excited>",
    });
    private static final ShuffledArray<String> PHRASES_CHAT_PERSONALITY_WIMP = new ShuffledArray<>(new String[] {
        "I could beat up <entity name><punct>",
        "<excl><punct> We need to protect <entity name> at all costs<punct excited>",
        "<entity name><punct pensive> are you doing okay<punct pensive><punct question>",
        "<entity name> couldn't hurt a fly<punct> <excl excited><punct excited>",
        "<entity name><punct comma> I'm going to have to ask you to speak up<punct>",
    });
    private static final ShuffledArray<String> PHRASES_CHAT_PERSONALITY_FREAK = new ShuffledArray<>(new String[] {
        "<excl scared><punct pensive> Did you catch what <entity name> just said<punct excited question>",
        "<excl excited><punct excited> I did not know <entity name> was that freaky<punct excited>",
        "<entity name> should legit be in a ward<punct>",
        "<entity name><punct comma> we really need to put you down<punct pensive>",
        "<entity name><punct comma> can you PLEASE just be <adv good> normal<punct> ONCE<punct excited question>",
    });
    private class PhraseGenerator {
        private final ShuffledArray<String> possiblePhrases;
        private final String plugWord;

        public PhraseGenerator(ShuffledArray<String> possiblePhrases) {
            this(possiblePhrases, null);
        }
        public PhraseGenerator(ShuffledArray<String> possiblePhrases, String plugWord) {
            this.possiblePhrases = possiblePhrases;
            this.plugWord = plugWord;
        }

        public String generate() {
            String base = possiblePhrases.getNext();
            if (plugWord == null)
                return base;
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
            return new PhraseGenerator(PHRASES_HOLD_DIAMOND).generate();
        // Main hand (most important)
        addItemIfNotNothing(phraseBook, PHRASES_HOLD, is1);
        // Offhand (usually shield so not very important)
        if (rand.nextDouble() < 0.125) addItemIfNotNothing(phraseBook, PHRASES_HOLD, is1);
        // Armor
        if (rand.nextDouble() < 0.3) addItemIfNotNothing(phraseBook, PHRASES_ARMOR, inv.getHelmet());
        if (rand.nextDouble() < 0.3) addItemIfNotNothing(phraseBook, PHRASES_ARMOR, inv.getChestplate());
        if (rand.nextDouble() < 0.3) addItemIfNotNothing(phraseBook, PHRASES_ARMOR, inv.getLeggings());
        if (rand.nextDouble() < 0.3) addItemIfNotNothing(phraseBook, PHRASES_ARMOR, inv.getBoots());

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
        Terminator t = PlayerUtils.getBot(p);
        if (t != null) {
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
            if (!p.isSleeping()) {
                Location loc = p.getLocation();
                World w = loc.getWorld();
                if (w.getEnvironment().equals(Environment.NORMAL) && !w.isDayTime() &&
                    loc.getBlockY() + 20 >= w.getHighestBlockYAt(loc))
                {
                    phraseBook.add(new PhraseGenerator(PHRASES_SHOULD_SLEEPING));
                }
            }
            if (p.getLevel() >= 14 && rand.nextDouble() < 0.3)
                phraseBook.add(new PhraseGenerator(PHRASES_EXP_LEVEL, Integer.toString(p.getLevel())));
            if (p.isOp() && rand.nextDouble() < 0.2)
                phraseBook.add(new PhraseGenerator(PHRASES_OPERATOR));
        }

        if (phraseBook.isEmpty())
            return null;
        return phraseBook.get(rand.nextInt(0, phraseBook.size())).generate();
    }

    private void addItemIfNotNothing(List<PhraseGenerator> list, ShuffledArray<String> phrases, ItemStack item) {
        if (item == null || item.getType() == Material.AIR)
            return;
        list.add(new PhraseGenerator(phrases, ChatUtils.uppercaseUnderscoredToSpaced(item.getType().name())));
    }
}
