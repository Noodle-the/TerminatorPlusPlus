package net.bonushc.tplusplus.api.talking;

import java.util.Map;
import static java.util.Map.entry;

import net.bonushc.tplusplus.api.Terminator.Panache;
import net.bonushc.tplusplus.api.talking.BotChatPrompt.BotChatMessageTopic;
import net.bonushc.tplusplus.api.talking.BotChatPrompt.BotChatPersonality;
import net.bonushc.tplusplus.api.utils.ChatUtils;
import net.bonushc.tplusplus.api.utils.ShuffledArray;

public class BotChatDict {
    /** How often conversation starters (try) to be on topic and not generic */
    private static final double CONVERSATION_CONTEXTUAL_CHANCE = 0.7;

    private static final ShuffledArray<String> CLUTCH = new ShuffledArray<>(new String[] {
        "<excl big><punct excited> Did anyone see that clutch<punct excited question>",
        "<excl big><punct excited> I'm an MLG pro<punct excited>",
        "I almost saw the light<punct pensive>",
        "See that<punct excited question> That was cooler than <noun good><punct excited>",
        "<excl><punct excited> I deserve <noun good> for that<punct excited>",
        "<clause><punct comma> that was <adv good> <adj good><punct excited>",
        "<excl big><punct pensive> I'm so <adj good><punct excited>",
        "<excl big><punct excited> And you thought I was <adj bad><punct excited question>",
        "<excl gloat><punct excited> I'm no <noun bad><punct>",
        "I knew I was a <pronoun good><punct excited>",
        "And put \"<pronoun good>\" on my resume<punct pensive>",
        "Call me the <adj good> <pronoun good><punct pensive>",
        "<noun good> has got nothing on me<punct excited>",
        "<excl big><punct excited> I clutch up <adv good><punct pensive>",
    });
    private static final ShuffledArray<String> NEARBY_PLAYER = new ShuffledArray<>(new String[] {
        "You can't run forever<punct pensive>",
        "Hey buddy<punct pensive> I'm coming for ya'<punct>",
        "I can smell your fear<punct>",
        "<excl><punct> You stink like <noun bad><punct excited>",
        "<clause><punct comma> you better run<punct pensive>",
        "Let's play a game. I'm the hunter, you're the prey<punct pensive>",
        "You're going down<punct comma> <entity name><punct pensive>",
        "You're such a <pronoun bad><punct>",
        "<pronoun bad><punct excited> <clause>, you hide <adv bad><punct>",
        "Hey <entity name><punct comma> You can't run<punct pensive>",
        "\"<entity name> died<punct>\" I like the sound of that <punct excited>",
        "<adj bad> <entity name><punct comma> <adj bad> <entity name><punct excited>",
        "<excl gloat><punct> <entity name> the <pronoun bad><punct excited>",
        "I'll have you saying \"<excl pain>\"<punct excited>",
        "<entity name> is on the menu tonight<punct excited>",
        "<entity name> will die <adv bad><punct excited> <excl gloat><punct excited>",
    });
    private static final ShuffledArray<String> NEARBY_NONPLAYER = new ShuffledArray<>(new String[] {
        "I'm on the hunt<punct excited>",
        "<excl big><punct excited> I love to hunt a <entity name><punct>",
        "Every <entity name> will be dead once I'm through<punct pensive>",
        "This <entity name> is just XP to me<punct>",
        "<excl gloat><punct excited> That's my battle cry<punct>",
        "I can smell the <entity name><punct pensive> Gross<punct excited>",
        "<excl gloat><punct> I near the <entity name><punct pensive>",
        "I see killing in my near future<punct pensive> <excl big><punct excited>",
        "<clause><punct comma> the chase is more exciting<punct>",
        "<entity name> for dinner sounds <adj good><punct excited>",
        "The <entity name> is better off dead<punct>",
    });
    private static final ShuffledArray<String> BORED = new ShuffledArray<>(new String[] {
        "<phrase bored><punct>",
        "<phrase bored><punct comma>",
        "<phrase bored><punct pensive>",
        "<phrase bored><punct question>",
        "<phrase bored><punct excited>",
        "<phrase bored><punct excited question>",
        "<excl><punct comma> <phrase bored><punct pensive>",
        "<phrase bored><punct comma> <clause><punct>",
        "<excl scared><punct> <phrase bored><punct question>",
        "<phrase bored><punct comma> <excl excited><punct excited>",
    });
    private static final String CONVERSATION_START = "<conv start>";
    private static final ShuffledArray<String> CONVERSATION_START_GENERIC = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> how's your day going<punct question>",
        "<entity name><punct comma> how've you been holding up<punct question>",
        "<entity name><punct comma> watch anything <adj good> lately<punct question>",
        "<entity name><punct comma> what's your opinion on <noun bad><punct question>",
        "<entity name><punct comma> opinion on <adj bad> <noun bad><punct question>",
        "<entity name><punct comma> do you like <noun good><punct question>",
        "<entity name><punct comma> opinion on <adj bad> <noun good><punct question>",
        "<entity name><punct comma> be honest<punct comma> am I a <pronoun bad><punct question>",
        "<entity name><punct comma> do you think I'm <adj good><punct question>",
        "<entity name><punct comma> I'm beginning to think you don't like me<punct pensive>",
        "<entity name><punct comma> are you a smart fella or a fart smella<punct question>",
        "<entity name> why are you dressed like that<punct excited question>",
        "Do you hate me<punct comma> <entity name><punct excited question>",
        "Am I a <pronoun bad> to you<punct comma> <entity name><punct question>",
        "Who do you think is going to die next<punct comma> <entity name><punct question>",
        "@<entity name> hop in vc<punct excited>",
        "Why aren'y you responding to my messages <entity name><punct excited question>",
        "Is my mic working<punct comma> <entity name><punct question>",
        "You feelin' good about this<punct comma> <entity name><punct question>",
        "Can I ask you a question<punct comma> <entity name><punct question>",
        "Are you doing okay <entity name><punct excited question>",
        "<excl gloat><punct excited> Can you file my taxes for me<punct comma> <entity name><punct question>",
    });
    private static final ShuffledArray<String> CONVERSATION_RESPOND_PLAYER = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> you're literally a bot<punct>",
        "<entity name><punct comma> I don't care<punct excited>",
        "<entity name><punct comma> can you quiet down<punct excited>",
        "<entity name><punct pensive> <excl excited><punct comma> please<punct excited>",
        "<entity name><punct> Please<punct pensive>",
        "<entity name><punct comma> can you speak up<punct question>",
        "<clause><punct comma> <entity name><punct comma> you're <adj bad><punct pensive>",
        "<entity name><punct comma> <clause><punct comma> you're <adj good><punct excited>",
        "<entity name><punct comma> <clause><punct comma> you're getting on my nerves<punct>",
        "Shut up <entity name><punct> <excl big><punct excited>",
        "@<entity name> shut it<punct excited>",
        "<entity name><punct excited question> <excl><punct>",
        "<entity name> speaks the <adj good> truth<punct excited>",
        "All <entity name> speaks is <adj bad> lies<punct>",
        "<entity name><punct comma> I don't think that's true<punct pensive>",
        "<entity name><punct question> You sure you want to say that<punct excited question>",
        "<entity name><punct excited question> That's going in the quotes channel<punct pensive>",
        "Can we ban <entity name><punct question>",
        "You're muted <entity name><punct pensive>",
        "Please speak up<punct comma> <entity name><punct excited>",
        "You orate <adv good><punct comma>, <entity name><punct excited>",
        "You speak <adv bad><punct comma>, <entity name><punct pensive>",
        "Thanks for your <adj good> comment<punct comma> <entity name><punct excited>",
        "I <adv good> agree with your previous statement<punct comma> <entity name><punct>",
        "I <adv bad> disagree with your previous statement<punct comma> <entity name><punct excited>",
        "I really can't stand your <adj bad> speech<punct comma> <entity name><punct>",
        "That's <adj bad> vibes<punct comma> <entity name><punct>",
        "<entity name><punct pensive> Get real<punct>",
        "<entity name><punct comma> you should've said \"<excl gloat>\"",
        "<entity name><punct comma> that comment reeks of <phobia><punct pensive>",
        "<entity name><punct pensive> That's going on the iceberg<punct excited>",
    });
    private static final ShuffledArray<String> CONVERSATION_RESPOND_BOT = new ShuffledArray<>(new String[] {
        "<entity name><punct comma> you peeve me to no end<punct pensive>",
        "<entity name><punct comma> awesome<punct excited> Please keep speaking<punct>",
        "<entity name><punct comma> you talk like a <pronoun bad><punct excited>",
        "<entity name><punct comma> you orate like a <pronoun good><punct excited>",
        "<entity name><punct comma> you're just wrong<punct excited>",
        "<entity name><punct comma> I agree <adv good><punct excited>",
        "<entity name><punct comma> I totally disagree<punct>",
        "<entity name><punct comma> I disagree <adv bad><punct>",
        "<entity name><punct excited question> are we for real<punct question>",
        "You're right<punct comma> <entity name><punct excited>",
        "Your statement is <adj good><punct comma> <entity name><punct>",
        "Disagreement meets your statement<punct comma> <entity name><punct>",
        "Your statement is <adj bad><punct comma> <entity name><punct>",
        "<excl><punct comma> <entity name> is <adv good> correct",
        "<excl big><punct comma> <entity name> is <adv bad> incorrect",
        "I can't understand you<punct comma> <entity name><punct>",
        "@<entity name> you're just wrong<punct pensive>",
        "<entity name><punct comma> You're one crazy <pronoun good><punct pensive>",
        "You're a real <pronoun bad><punct comma> <entity name><punct pensive>",
    });
    private static final ShuffledArray<String> SCARED = new ShuffledArray<>(new String[] {
        "<excl scared><punct excited>",
        "<excl scared><punct excited> <excl scared><punct pensive>",
        "I gotta get out of here<punct excited>",
        "Tell my family I love them<punct pensive>",
        "<excl excited><punct excited> I'm gonna die<punct excited>",
        "I'm too young to die<punct excited>",
        "<excl scared><punct excited> This is as bad as <noun bad><punct excited>",
        "PLEASE HAVE MERCY<punct excited><punct pensive>",
        "I'm dead<punct excited> I'm dead<punct excited>",
        "I'm fricked<punct excited> I'm fricked<punct excited>",
        "<excl scared><punct excited> I'm lugging<punct excited>",
        "<excl><punct pensive> You've got to be kidding me<punct pensive>",
        "<clause><punct comma> it's not looking good<punct excited>",
        "<excl><punct> this might be it<punct pensive>",
    });
    private static final ShuffledArray<String> DANGER = new ShuffledArray<>(new String[] {
        "<excl scared><punct pensive>",
        "<excl scared><punct pensive> <excl scared><punct excited>",
        "<excl pain><punct excited question>",
        "<excl scared><punct excited>",
        "<clause><punct comma> <excl scared><punct excited>",
        "Could someone help me out here<punct excited question>",
        "I am NOT making it out of this<punct pensive>",
        "Goodbye cruel world<punct pensive>",
        "It's over<punct pensive>",
        "No<punct excited> Stop<punct excited> I'm lagging<punct excited>",
        "Now you've done it<punct pensive>",
        "It was just a joke<punct excited> Please calm down <punct pensive>",
        "Avenge me<punct excited>",
        "<excl scared><punct excited> I think I see the light<punct pensive>",
        "<excl><punct> This is like really bad<punct>",
        "<clause><punct comma> this is uncalled for<punct>",
    });
    private static final ShuffledArray<String> KILL_NONPLAYER = new ShuffledArray<>(new String[] {
        "<excl gloat> <excl gloat>",
        "<excl gloat><punct> It didn't stand a chance<punct pensive>",
        "I love the smell of spilt blood<punct pensive>",
        "It fought <adv bad><punct pensive>",
        "<excl gloat><punct pensive> <excl big><punct excited>",
        "I'm <adv good> <adj good><punct excited>",
        "Drop dead<punct> <excl excited><punct excited>",
        "<excl big><punct excited> <excl gloat><punct excited>",
        "Such <adj bad> battles are beneath me<punct pensive>",
        "I didn't even need the loot<punct> <excl gloat><punct excited>",
        "<excl big><punct> This game is too easy<punct pensive>",
        "<excl gloat><punct excited> I'm <noun good><punct excited>",
    });
    private static final ShuffledArray<String> KILL_PLAYER_DIRECT = new ShuffledArray<>(new String[] {
        "<excl big><punct excited> I actually got one<punct excited>",
        "<excl big><punct excited> <excl gloat><punct pensive>",
        "Troll successful<punct> Returning to HQ<punct pensive>",
        "Shout it from the rooftops<punct excited> <entity name> was slain by me<punct pensive>",
        "<excl excited><punct excited> Another one down<punct excited>",
        "You'll never even get a proper burial<punct pensive>",
        "<entity name><punct comma> <clause><punct comma> you stood no chance<punct>",
        "<entity name><punct comma> it seems you met your match<punct>",
        "<excl gloat><punct excited> <entity name>'s head is rolling<punct excited>",
        "<excl big><punct excited> <entity name> started it<punct excited>",
        "Whoops<punct pensive> <entity name> you have to understand it was all in good fun<punct>",
    });
    private static final ShuffledArray<String> KILL_PLAYER_INDIRECT = new ShuffledArray<>(new String[] {
        "<excl gloat><punct excited> <entity name> noobed out<punct>",
        "This cast is so <adv bad> <adj bad><punct>",
        "<excl excited><punct excited> Another <pronoun bad> down",
        "<entity name>'s skills were simply <adj bad><punct pensive>",
        "Even your last words were <adj bad><punct pensive>",
        "A moment of silence<punct pensive> Psych<punct excited>",
        "It was nice knowing you<punct comma> <entity name><punct pensive> Not<punct excited>",
        "<entity name> was a <pronoun bad> 'til the very end<punct pensive>",
        "<clause><punct comma> <entity name> should've been dead a long time ago<punct>",
        "Oh <entity name><punct comma> what a tragedy<punct> <excl big><punct excited>",
        "<entity name><punct excited> Let the archangels take you<punct excited>",
    });
    private static final ShuffledArray<String> KILL_PLAYER_FINAL = new ShuffledArray<>(new String[] {
        "Another Bonus HC loss<punct pensive>", // I just hope it happens during the raid
    });
    private static final ShuffledArray<String> MOURN = new ShuffledArray<>(new String[] {
        "We lost a <adj good> <pronoun good> today<punct pensive>",
        "<entity name><punct excited> My <pronoun good><punct excited>",
        "You no-good <adj bad> MURDERERS<punct excited>",
        "<excl excited><punct excited> <entity name>'s dead<punct excited question>",
        "Is <entity name> really gone<punct excited question>",
        "A moment of silence<punct pensive>",
        "You <adj bad> murderers will go down <adv bad><punct pensive>",
        "<entity name><punct excited> I swear to <adv good> avenge you<punct>",
        "<excl big><punct excited> This death won't be forgotten<punct>",
        "<entity name><punct pensive> You fought <adv good><punct>",
        "You deserved <noun good><punct comma> but you only got death<punct pensive>",
        "Downed by a <pronoun bad><punct pensive>",
        "Goodbye <entity name><punct pensive>",
        "<entity name><punct comma> You were a <pronoun good><punct>",
        "<excl scared><punct excited> The winter of <entity name> is here<punct pensive>",
        "<excl scared><punct excited> How could you kill <entity name><punct excited question>",
        "<entity name><punct excited> We were supposed to be final two<punct excited>",
        "<entity name> was a <pronoun good> 'til the very end<punct pensive>",
        "<entity name><punct pensive> Move towards the light<punct excited>",
    });
    private static final ShuffledArray<String> GAVE_HIT_NONPLAYER = new ShuffledArray<>(new String[] {
        "This <entity name> ain't nothing to me<punct>",
        "<excl excited><punct excited> Take that<punct excited>",
        "<clause><punct comma> I'm a <pronoun good> for killing a <entity name><punct>",
        "<excl gloat><punct excited> Another hit<punct pensive>",
        "It'd be more fun if you were a player<punct pensive>",
        "<excl excited><punct excited> Just give me my XP already<punct excited>",
        "The only good <entity name> is a dead <entity name><punct>",
        "<excl gloat><punct> This <entity name> is a <pronoun bad><punct>",
        "At least try to fight back<punct comma> <entity name><punct excited>",
        "<excl><punct comma> <adj bad> excuse for a <entity name><punct>",
        "This thing isn't worth the durability<punct pensive>",
        "I've settled for fighting a <adj bad> <entity name><punct excited question>",
    });
    private static final ShuffledArray<String> GAVE_HIT_PLAYER = new ShuffledArray<>(new String[] {
        "You're going down<punct pensive>",
        "<excl><punct excited> Another hit<punct excited>",
        "Another hit<punct excited> <excl gloat><punct excited>",
        "How much health do you have<punct excited question>",
        "<excl><punct excited> You're as weak as <noun bad><punct>",
        "<clause><punct comma> you stand no chance<punct>",
        "My <adj good> strikes defeat your <adj bad> defenses<punct excited>",
        "I'm <adv good> good at PVP<punct>",
        "<entity name> will by slain my me<punct pensive>",
        "You're such a <adj bad> noob<punct>",
        "<pronoun bad><punct excited> <excl gloat><punct excited>",
        "<clause><punct comma> you fight <adv bad><punct>",
        "I'd love to kill <entity name><punct> <excl gloat>",
        "Just drop dead already<punct pensive>",
        "<excl big><punct excited> And <clause>, you're <adj bad><punct>",
        "<entity name> the <pronoun bad><punct excited>",
    });
    private static final ShuffledArray<String> RECEIVED_PLAYER_HIT = new ShuffledArray<>(new String[] {
        "<excl pain><punct comma> <entity name>, stop<punct excited>",
        "<excl pain><punct pensive> <entity name><punct excited>",
        "<excl pain><punct pensive>",
        "<entity name><punct excited> Why<punct excited question>",
        "<excl pain><punct> Actually it's not that bad<punct excited>",
        "This hurts you more than it hurts me<punct excited>",
        "<excl excited><punct> I knew I was bad at PVP<punct pensive>",
        "<excl pain><punct> That's the last time you'll hit me<punct pensive>",
        "I'll teach you not to pick on me<punct excited> <excl pain><punct pensive>",
        "You wouldn't hit a guy with glasses<punct excited question>",
        "What is wrong with you<punct excited question>",
        "Not fair<punct excited> I'm lagging<punct pensive>",
        "You're no <pronoun good><punct comma> you know<punct excited>",
        "You're a <pronoun bad> for picking on me<punct excited>",
        "<entity name><punct comma> Let's just talk<punct excited>",
        "<entity name><punct comma> Calm down<punct excited>",
        "<entity name> is the mole<punct excited>",
        "Mods<punct excited> <entity name> is killing me<punct excited>",
    });
    private static final ShuffledArray<String> RECEIVED_GENERIC_HIT = new ShuffledArray<>(new String[] {
        "<excl pain><punct pensive>",
        "<excl pain><punct pensive> <excl scared><punct>",
        "<excl><punct excited> <excl pain><punct>",
        "<excl pain><punct> <excl pain><punct>",
        "<excl excited><punct excited question> <excl pain><punct>",
        "I want it to stop<punct excited>",
        "Make it stop<punct excited>",
        "<excl scared><punct pensive>",
        "<excl pain><punct excited>",
        "<excl pain><punct comma> no more<punct excited>",
        "<punct excited> <excl pain><punct pensive>",
        "Stop<punct comma> I'm only a <pronoun good><punct excited>",
        "<excl pain><punct> I can't take much more<punct pensive>",
        "<excl><punct> That really hurts<punct>",
    });
    public static String getSentence(BotChatMessageTopic topic) {
        switch (topic) {
            case Clutch:
                return CLUTCH.getNext();
            case NearbyPlayer:
                return NEARBY_PLAYER.getNext();
            case NearbyNonPlayer:
                return NEARBY_NONPLAYER.getNext();
            case ConversationStart:
                return CONVERSATION_START;
            case ConversationRespondBot:
                return CONVERSATION_RESPOND_BOT.getNext();
            case ConversationRespondPlayer:
                return CONVERSATION_RESPOND_PLAYER.getNext();
            case Boredom:
                return BORED.getNext();
            case Scared:
                return SCARED.getNext();
            case InDanger:
                return DANGER.getNext();
            case GotAKillNonPlayer:
                return KILL_NONPLAYER.getNext();
            case GotAKillPlayerDirect:
                return KILL_PLAYER_DIRECT.getNext();
            case GotAKillPlayerIndirect:
                return KILL_PLAYER_INDIRECT.getNext();
            case GotTheFinalKill:
                return KILL_PLAYER_FINAL.getNext();
            case Mourn:
                return MOURN.getNext();
            case GotAHitPlayer:
                return GAVE_HIT_PLAYER.getNext();
            case GotAHitNonPlayer:
                return GAVE_HIT_NONPLAYER.getNext();
            case GotHitByPlayer:
                return RECEIVED_PLAYER_HIT.getNext();
            case GotHitGeneric:
                return RECEIVED_GENERIC_HIT.getNext();
            default:
                return "ERROR: NO SENTENCES FOR GIVEN TOPIC: " + topic.name();
        }
    }

    private static class MapPair {
        public final ShuffledArray<String> defaultMap;
        public final Map<BotChatPersonality, ShuffledArray<String>> mainMap;
        public final Map<Panache, ShuffledArray<String>> altMap;
        public MapPair(Map<BotChatPersonality, ShuffledArray<String>> mainMap)
        { this(null, mainMap, null); }
        public MapPair(Map<BotChatPersonality, ShuffledArray<String>> mainMap, Map<Panache, ShuffledArray<String>> altMap)
        { this(null, mainMap, altMap); }
        public MapPair(ShuffledArray<String> defaultMap)
        { this(defaultMap, null, null); }
        public MapPair(ShuffledArray<String> defaultMap, Map<BotChatPersonality, ShuffledArray<String>> mainMap, Map<Panache, ShuffledArray<String>> altMap)
        {
            this.defaultMap = defaultMap;
            this.mainMap = mainMap;
            this.altMap = altMap;
        }
    }
    private static final double TRY_PANACHE_PHRASE_CHANCE = 0.333;
    private static final Map<String, MapPair> phraseDict = Map.ofEntries(
        entry("punct", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{".",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"!","!!",","," .",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{".","..",",. "," .,."," "}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"(?)","(!)","(?)(!)"," .",";",":l","-"})
        ))),
        entry("punct comma", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{",",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{", ",",,",",,,"," ,,",",, ",", ,",",.",",,.",",.,",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{";",",",", ","',"," , ","; "," ;",",'",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"--","-o-",",w,",",m,",",-",";)",";-;","+",})
        ))),
        entry("punct pensive", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"...","..",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"....","....,"," ..."," .,..","...,,"}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"..."," ..."," .."," ....",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{" :(","(...)"," D:.."," :L \\:",";:."," ;m;",})
        ))),
        entry("punct question", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"?","??",".?"," ?","? ",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"??!","?!","!?","! ?","? !","?!?","!??",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{" .","?.","  ?","(?)","(??)","..?",".?.",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{":?","?-:","?\\",">?","(:?:)","]?","{?} ","/?"})
        ))),
        entry("punct excited", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"!","!!","! ",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"!!!","!!!!","!.!!"," !!"," !!!1",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"(!)"," !",".!",",!"," ,!",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"(!!)","!:D!!!!","!!;P"," xD!",";!","!:",})
        ))),
        entry("punct excited question", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"?","?!","!?",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"??!?!","??!?","!?!"," !?!!!","?!?","! ?!?",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{".?",".?!","?(!) "," ? !","? ","?."}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"(?!)","(?)(!)","!:O?"," ?!*O*","?.!,?!",})
        ))),
        entry("excl scared", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"Uh oh","Whoops","Aaahh","Help","Uh oh","Yikes","Nooo","Erm","It's time to go","Eek","This is BAD"}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"HELP","AAAAAHHHH","AAAAGGHHHHH","PLEASE HELP","NO NO NO","NO PLEASE","OH NO","SOMEBODY PLEASE"}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"oh no","it's all over","eek","no no","oh god","help me out here","it's not looking good","it's bad","nonono"}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"*tugs collar*",":/< uh oh","Zowie","Holy mackerel","The deepest darkest","What in tarnation","Dingly-dong darnit","Holy cow"})
        ))),
        entry("excl pain", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"Ow","Ouch","That hurts","Oof","That'll ache later","Uhk","Ahk",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"OWW","URGCH","GRAAH","IT HUURTS","THE PAIN","IT STINGS","AAHHG","OWWWWW",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"ouch","oof","oww","it stings","the pain","the grief","the humanity","i need a bandage","*wince*",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"Yeowch","Ouchie","*sharp teeth inhale*","Owie","Yeeek","Mmmmk","That's gonna leave a mark","Fiddlesticks"})
        ))),
        entry("excl big", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"Doh","Wow","Yo","lol","Booyah","Awesome","No freaking way","Skadoosh","ROFL","Kablamo",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"YEAAHH","BOOYAH","KABOOM","YOOOOO","I'M ON TOP OF THE WORLD","I'M A GOD","BOW BEFORE ME","TREMBLE",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"yippee","yay","wow","wowzers","huzzah","no flipping way","i can't believe it","unforgettable",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"Cool Beans","A-a-Awesome","AWESOMESAUCE","picking my nose rn",":-O",">:-D","That just happened","[CENSORED]",})
        ))),
        entry("excl excited", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"WOW","Crazy","Hooly","!!!","Oh my god","No way","I'm speechless","I can't-",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"WOOOOW","HA HA","HA HA HA","WHAT THE","WAOLSFHLOAFSJH","ASLOFKNHFL","PSYCHOPATHIC",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"oh","huh","wow","oh my","holy","wowza","unbelievable","jeez louise","there's no way",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"What the brap","I love bonus hc","Oh my glebs","Yahoo","!!!!!(!)!!(wow!!)","I've GOT to be dreaming",})
        ))),
        entry("excl gloat", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"I stay winning","#awesome","#victory","I'm just that cool","It's all skill",
                String.valueOf(Character.toChars(0x1F606)),String.valueOf(Character.toChars(0x1F642)),String.valueOf(Character.toChars(0x1F636)),
                String.valueOf(Character.toChars(0x1F62D)),}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"KISS MY REAR","#KILLER","BITE ME","SKILL iSSUE",String.valueOf(Character.toChars(0x1F602)),
                String.valueOf(Character.toChars(0x1F60E)),String.valueOf(Character.toChars(0x1F620)),String.valueOf(Character.toChars(0x2620)),
                String.valueOf(Character.toChars(0x1F61F)),}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"i'm the best","#lol","#imtoogood","i'm the g.o.a.t.",String.valueOf(Character.toChars(0x1F62D)),
                String.valueOf(Character.toChars(0x1F600)),String.valueOf(Character.toChars(0x1F610)),String.valueOf(Character.toChars(0x1F606)),
                String.valueOf(Character.toChars(0x1F603)),}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"#owned","#noobnation","#roflcopter","*does a little dance*","Only on a tuesday",
                String.valueOf(Character.toChars(0x1F619)),String.valueOf(Character.toChars(0x1F31A)),String.valueOf(Character.toChars(0x1F175)),
                String.valueOf(Character.toChars(0x1F4A9)),})
        ))),
        entry("excl", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"Cool","Okay","Huh","Interesting","Jeez","Wow","Gosh","Alright",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"WOAH","INSANE","CRAZY","OK","OH NO","WHAT","DANG","WOAH",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"yup","uh huh","wow","ok","um","incredible","i can't believe it","oh","golly",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"What","Why","Guh","Buh","Um","Okey dokey","Don't have a cow","I'm a little freakazoid",})
        ))),
        entry("adv good", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"really","amazingly","certainly","fabulously","perfectly","utterly","thoroughly","avidly",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"TERRIFYINGLY","CRAZILY","MURDEROUSLY","FEVERISHLY","VIOLENTLY","FERVENTLY","DREADFULLY",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"playfully","honestly","impressively","joyfully","lovingly","fittingly","precisely",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"ethically","facetiously","zestfully","spontaneously","glebsily","fruitily","freakishly",})
        ), Map.of(
            Panache.Angler, new ShuffledArray<>(new String[]{"fishily","marinely","grandly","navally","seafaringly","buoyantly",}),
            Panache.Alchemist, new ShuffledArray<>(new String[]{"radically","actively","cleverly","ingeniously","brilliantly","intelligently",}),
            Panache.Pyromaniac, new ShuffledArray<>(new String[]{"explosively","burningly","sizzlingly","flammably",}),
            Panache.Ranger, new ShuffledArray<>(new String[]{"cunningly","cleanly","artfully","stealthily","sneakily","strikingly",})
        ))),
        entry("adv bad", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"murderously","horribly","awfully","terribly","slowly","badly","stupidly","clumsily",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"PSYCHOTICALLY","POORLY","RABIDLY","FEEBLY","WEAKLY","ROTTENLY","CRUDELY",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"shoddily","hatefully","erroneously","abysmally","joylessly","dreadfully","greedily",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"ugly-like","uncharismatically","unethically","slowly","poobily","wretchedly","ludicrously",})
        ), Map.of(
            Panache.Angler, new ShuffledArray<>(new String[]{"fishily","brakishly","abyssally","frothily","sinkingly","coarsely",}),
            Panache.Alchemist, new ShuffledArray<>(new String[]{"inertly","latently","passively","listlessly","densely",}),
            Panache.Pyromaniac, new ShuffledArray<>(new String[]{"perishably","moistly","flamelessly","scaldingly","ashily",}),
            Panache.Ranger, new ShuffledArray<>(new String[]{"myopicly","blindly","brutally","disorderly","savagely","barbarously",})
        ))),
        entry("adj good", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"amazing","sweet","awesome","cool","good","groovy","clever","superb",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"SICK","CRAZY","BODACIOUS","DOPE","CRACKIN'","MERCILESS","LETHAL",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"modest","humble","genius","splendid","lovely","marvellous","sublime","sensational",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"attractive","brap-tastic","glebs-with-it","freaky","green","SOTY-worthy","kinda alright"})
        ), Map.of(
            Panache.Angler, new ShuffledArray<>(new String[]{"cambrian","marine","saltwater","edible","piscine","fishy",}),
            Panache.Alchemist, new ShuffledArray<>(new String[]{"reactive","organic","radical","ingenious","creative","intelligent","substantive",}),
            Panache.Pyromaniac, new ShuffledArray<>(new String[]{"torrid","burning","explosive","volatile","sizzling",}),
            Panache.Ranger, new ShuffledArray<>(new String[]{"sly","deft","adroit","astute","attentive","proficient",})
        ))),
        entry("adj bad", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"bad","horrible","ugly","disgusting","slimy","lame","awful","despicable","heartless",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"EVIL","CRUEL","WEIRD","PSYCHO","SQUEAMISH","STUPID","PITIFUL","MISERABLE","DIZZY",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"vile","paltry","odious","strange","sickly","fickle","destitute","wretched","languid",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"homophobic","gleb-sucking","weirdo","kooky","oafish","green","phallic",})
        ), Map.of(
            Panache.Angler, new ShuffledArray<>(new String[]{"briny","freshwater","brakish","landlubbing","floundering","thalassic",}),
            Panache.Alchemist, new ShuffledArray<>(new String[]{"alkalide","synthetic","dormant","emulsive","unstable","mercurial",}),
            Panache.Pyromaniac, new ShuffledArray<>(new String[]{"burnt","searing","ashy","scorched","moist","sweltering",}),
            Panache.Ranger, new ShuffledArray<>(new String[]{"myopic","beastly","mercilous","inhuman","tricksy","impish","boorish",})
        ))),
        entry("clause", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"frankly","really","honestly","overall","plainly","in truth","consequently"}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"THEN","UH","SO","OH","HUH","YEAH","YET","BASICALLY","IN SHORT",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"allegedly","briefly","supposedly","sincerely","hence","bluntly","ergo"}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"long story short","irregardless","therefore","so be it",":):):):(:):)","notwithstanding",":p",})
        ))),
        entry("noun good", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"five bucks","bragging rights","world peace","apple pie","love","positivity","comedy",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"A MILLION DOLLARS","BLOODSHED","VICTORY","COCAINE","CAFFEINE","BLOODBATHS","MYSELF",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"a balanced retirement fund","a nice book","a cup of joe","a good joke","peace and quiet","ratification",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"thirty-five pence","an 8-vein","a pizza pie","bonk.io","[CENSORED]","solo winning","a written confession",})
        ), Map.of(
            Panache.Angler, new ShuffledArray<>(new String[]{"fish","sea legs","20,000 leagues","bioluminescence",}),
            Panache.Alchemist, new ShuffledArray<>(new String[]{"a laboratory","<chemical>","reagents","a death ray","a catalyst","cold fusion",}),
            Panache.Pyromaniac, new ShuffledArray<>(new String[]{"arson","explosions","dynamite","fire","inferno",}),
            Panache.Ranger, new ShuffledArray<>(new String[]{"a full quiver","a trophy","a hefty bounty","a clean kill","ballistics",})
        ))),
        entry("noun bad", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"bedrock edition","murder","depression","<phobia>","a slap in the face","empty promises",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"LOVE","EPISODE 3","THE VOID","TAKING MY MEDS","INTERNAL SELF-REFLECTION","YOURSELF","CURSES",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"spaghetti code","javascript","this economy","e. coli","stubbing my toe","vulgarity","nullification",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"Bonus HC","our criminal justice system","tragicore","drop creepers","spelling it \"wierd\"","T-Raxi","1.12.2",})
        ), Map.of(
            Panache.Angler, new ShuffledArray<>(new String[]{"the poop deck","bait","the white whale","sharks","giant squid","gigantism",}),
            Panache.Alchemist, new ShuffledArray<>(new String[]{"the monster","<chemical>","nuclear meltdowns","toxic gas","spillage",}),
            Panache.Pyromaniac, new ShuffledArray<>(new String[]{"water","safety goggles","disarmament","fire alarms","emergency exits","a lack of oxygen",}),
            Panache.Ranger, new ShuffledArray<>(new String[]{"poaching","a messy death","chaos","roadkill","obscenities",})
        ))),
        entry("pronoun bad", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"jerk","moron","noob","idiot","doofus","oaf","chump","monster","flunky","schmuck",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"WASTE","BUFFOON","PRICK","DWEEB","LUNKHEAD","CRETIN","DORK","PRUDE","FIEND",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"pissant","dullard","halfwit","imbecile","dolt","dreg","numskull","dunce",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"ploob-stain","glebber","snob-gobbler","ignoramus","backup","chud","grifter",})
        ), Map.of(
            Panache.Angler, new ShuffledArray<>(new String[]{"landlubber","shark bait","fish food","fourth mate","barnacle",}),
            Panache.Alchemist, new ShuffledArray<>(new String[]{"creature","deformation","oxidant","lackey","behemoth",}),
            Panache.Pyromaniac, new ShuffledArray<>(new String[]{"safety inspector","firefighter","gelid","icicle","snow miser",}),
            Panache.Ranger, new ShuffledArray<>(new String[]{"beast","animal","swine","ogre","brute","amateur",})
        ))),
        entry("pronoun good", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"pro","expert","angel","hero","genius","prodigy","whiz","champ",}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"GOD","KILLER","HOTSHOT","SUPERSTAR","BIG SHOT","TRENDSETTER","IDOL","HACKER",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"dignitary","mvp","saint","virtuoso","celebrity","autocrat","whiz",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"wizard","commander-in-chief","puppetmaster","plicker","necromancer","fan favorite",})
        ), Map.of(
            Panache.Angler, new ShuffledArray<>(new String[]{"angler","first mate","captain","mariner","crab","shellfish",}),
            Panache.Alchemist, new ShuffledArray<>(new String[]{"chemist","apothecary","doctor","killer robot","mastermind","brainiac",}),
            Panache.Pyromaniac, new ShuffledArray<>(new String[]{"detonator","prometheus","pyromaniac","pheonix","heat miser",}),
            Panache.Ranger, new ShuffledArray<>(new String[]{"sniper","sharpshooter","gunslinger","hunter","assassin",})
        ))),
        entry("phrase bored", new MapPair(Map.of(
            BotChatPersonality.Normal, new ShuffledArray<>(new String[]{"I'm kinda hungry","Anybody watched anything good recently","The boredom is killing me",
            "When does the shindig start","What was I doing","This is kinda boring","Did I leave the stove on","Think I forgot my email password",
            "Minecraft is such a beautiful game","At least I don't have <phobia>","I've been going through it"}),
            BotChatPersonality.Manic, new ShuffledArray<>(new String[]{"MY BLOODLUST REMAINS UNQUENCHED","AAHJGDAAHAGGGH","IM GONNA KILL SOMEONE","JUST LEAVE ME ALONE",
            "I HATE EVERYTHING","I WOULD KILL FOR SOME ICE CREAM","RRRAAaaaAHHHHGGHGHHH","AMLKAKIOLEAOIPT3QTPJJ","IM GONNA FREAK OUT",
            "IDLE HANDS ARE THE DEVIL'S PLAYTHINGS","MY BLOOD IS BOILING","EVERYTHING HURTS","LIFE IS A WAKIN NIGHTMARE",}),
            BotChatPersonality.Wimp, new ShuffledArray<>(new String[]{"i'm at my wit's end","i read a cool book recently","i forgot what i was going to say",
            "i think i need to sit down","who even cares at this point","uuuuuuuugggghhhh","i'm so bored","i'm about to crash out","um<punct> I<punct pensive> um",
            "when does it all end","*sigh*","this pacing is to die for<punct> please someone die","I think I'm developing <phobia>",}),
            BotChatPersonality.Freak, new ShuffledArray<>(new String[]{"Pickles so green and meat so brown","Who farted","I hope this part gets cut out",
            "I hope nobody heard what I just said","I think someone's been cheating","I'm just trying to play for content","Bonus HC Frostbite was mid",
            "The scrapped attempt was better","Ooh<punct pensive> That's going on the iceberg","I got into Bonus HC and all I got was this stupid shirt"})
        ), Map.of(
            Panache.Angler, new ShuffledArray<>(new String[]{"Rest in peace Pip","At least it's better than scrubbing the poop deck",
            "Wish I was still up in the crow's nest","I miss the smell of the ocean","I just hope there's booty in it for me",
            "My favorite letter<punct excited question> It be the C","Yaaaaarg","I'm almost out of hardtack",}),
            Panache.Alchemist, new ShuffledArray<>(new String[]{"Still waiting for my potions to brew","No one wants so sip my delicious brew",
            "I'm running low on <chemical>","One day I will poison the whole ethics committee","<chemical> + <chemical> = <noun good>",
            "Have yet to take my daily dose of <chemical>","I put <chemical> in your dinner",}),
            Panache.Pyromaniac, new ShuffledArray<>(new String[]{"I'm running low on gunpowder","We need to bring back Los Alamos",
            "Only you can start forest fires","When do I get to blow up stuff","Whatever I touch<punct pensive> Starts to melt in my clutch",
            "Fire<punct excited> Fire<punct excited question> Fire","My wick is burning up fast",}),
            Panache.Ranger, new ShuffledArray<>(new String[]{"I think I misplaced my hunting permit","Not too many game animals 'round here",
            "All this nonsense is giving me eye strain","I better not see anyone messing with my bow<punct> Or my tie",
            "May my draw be quick and aim be steady","You better hope you don't get caught in my crosshairs","The pig doesn't concern itself with the opinions of horses",}),
            Panache.Summoner, new ShuffledArray<>(new String[]{"Got too many spawn eggs in my pockets","I keep telling people<punct comma> I'm not hacking",
            "./kill @r","'/give @p diamond 64","I can see the lines between the code","Anyone see that error message in the console","DDOS initiated",
            "Almost forgot to switch back to survival mode","I don't think I'm mad with power",})
        ))),
        entry("chemical", new MapPair(
            new ShuffledArray<>(new String[]{"phosphorus","iodine","lithium","sulfer","methadone","methylamine","carbon","uranium","potassium","polycarbonate",})
        )),
        entry("phobia", new MapPair(
            new ShuffledArray<>(new String[]{"arachnophobia","germophobia","aquaphobia","agoraphobia","bibliophobia","odontophobia","phobophobia","homophobia","hypochondria",})
        ))
    );
    public static String getPhrase(String expr, BotChatPersonality pers, Panache panache, Object extraData) {
        // First check for some special, contextual phrases
        switch (expr) {
            case "entity name":
                String entityName = ChatUtils.getNameFromGeneric(extraData);
                if (entityName != null)
                    return entityName;
                break;
            case "conv start":
                // try to get contextual conversation starter based on info provided
                // (or randomly choose not to)
                if (Math.random() < CONVERSATION_CONTEXTUAL_CHANCE &&
                    extraData instanceof BotChatConversationInfo info)
                {
                    String convStart = info.generatePhrase();
                    if (convStart != null)
                        return convStart;
                }
                // otherwise fall back on some generic ones
                return CONVERSATION_START_GENERIC.getNext();
            default:
                break;
        }

        var phraseMapPair = phraseDict.getOrDefault(expr, null);
        if (phraseMapPair != null) {
            ShuffledArray<String> possiblePhrases = null;
            // Sometimes try to go with the one based on panache
            // (it was weird special interests... just humor it)
            if (phraseMapPair.altMap != null && Math.random() < TRY_PANACHE_PHRASE_CHANCE)
                possiblePhrases = phraseMapPair.altMap.getOrDefault(panache, null);
            // But usually prefer main one (based off chat personality)
            if (possiblePhrases == null && phraseMapPair.mainMap != null)
                possiblePhrases = phraseMapPair.mainMap.getOrDefault(pers, null);
            // Also defaults to the non-mapped one if it still didn't find anything
            if (possiblePhrases == null)
                possiblePhrases = phraseMapPair.defaultMap;
            if (possiblePhrases != null && possiblePhrases.length() > 0) {
                return possiblePhrases.getNext();
            }
        }
        return "ERROR";
    }
}
