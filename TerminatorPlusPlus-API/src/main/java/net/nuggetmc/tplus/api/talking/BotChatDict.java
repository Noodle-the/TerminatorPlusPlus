package net.nuggetmc.tplus.api.talking;

import net.kyori.adventure.text.TextComponent;
import net.nuggetmc.tplus.api.talking.BotChatPrompt.BotChatMessageTopic;
import net.nuggetmc.tplus.api.talking.BotChatPrompt.BotChatPersonality;
import net.nuggetmc.tplus.api.utils.ChatUtils;
import net.nuggetmc.tplus.api.utils.MathUtils;

import java.util.Map;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import static java.util.Map.entry;

public class BotChatDict {
    private static final String[] CLUTCH = new String[] {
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
        "I should call myself the <adj good> <pronoun good><punct excited>",
    };
    private static final String[] NEARBY_PLAYER = new String[] {
        "You can't run forever<punct pensive>",
        "Hey buddy<punct pensive> I'm coming for ya'<punct>",
        "I can smell your fear<punct>",
        "<excl><punct> You stink like <noun bad><punct excited>",
        "<clause><punct comma> you better run<punct pensive>",
        "Let's play a game. I'm the hunter, you're the prey<punct pensive>",
        "You're going down<punct pensive>",
        "You're such a <pronoun bad><punct>",
        "<pronoun bad><punct excited> <clause>, you hide <adv bad><punct>",
        "Hey <entity name><punct> You can't run<punct pensive>",
        "\"<entity name> died<punct>\" I like the sound of that <punct excited>",
        "<adj bad> <entity name><punct comma> <adj bad> <entity name><punct excited>",
        "<excl gloat><punct> <entity name> the <pronoun bad><punct excited>",
        "I'll have you saying \"<excl pain>\"<punct excited>",
        "<entity name> is on the menu tonight<punct excited>",
    };
    private static final String[] NEARBY_NONPLAYER = new String[] {
        "I'm on the hunt<punct excited>",
        "<excl big><punct excited> I love to hunt a <entity name><punct>",
        "Every <entity name> will be dead once I'm through<punct pensive>",
        "This <entity name> is just XP to me<punct>",
        "<excl gloat><punct excited> That's my battle cry<punct>",
        "I can smell the <entity name><punct pensive> Gross<punct excited>",
        "<excl gloat><punct> I near the <entity name><punct pensive>",
        "I see killing in my near future<punct pensive> <excl big><punct excited>",
        "Usually<punct comma> the chase is more exciting<punct>",
        "<entity name> for dinner sounds <adj good><punct excited>",
    };
    private static final String[] BORED = new String[] {
        "<phrase bored><punct>",
        "<phrase bored><punct pensive>",
        "<phrase bored><punct excited>",
        "<phrase bored><punct excited question>",
        "<phrase bored><punct comma> <excl><punct>",
    };
    private static final String[] SCARED = new String[] {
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
        "<excl><punct pensive> You've got to be kidding me<punct pensive>",
        "<clause><punct comma> it's not looking good<punct excited>",
    };
    private static final String[] DANGER = new String[] {
        "<excl scared><punct pensive>",
        "<excl scared><punct pensive> <excl scared><punct excited>",
        "Could someone help me out here<punct excited question>",
        "I am NOT making it out of this<punct pensive>",
        "Goodbye cruel world<punct pensive>",
        "It's over<punct pensive>",
        "No<punct excited> Stop<punct excited> I'm lagging<punct excited>",
        "Now you've done it<punct pensive>",
        "It was just a joke<punct excited> Please calm down <punct pensive>",
        "OH NO BRO<punct excited>",
        "Avenge me<punct excited>",
        "<excl scared><punct excited> I think I see the light<punct pensive>",
    };
    private static final String[] KILL_NONPLAYER = new String[] {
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
    };
    private static final String[] KILL_PLAYER = new String[] {
        "<excl excited><punct excited> Another one down<punct excited>",
        "Just add it to my K/D<punct> <excl gloat><punct excited>",
        "Put it on my wiki page<punct pensive>",
        "<entity name>'s wiki stats don't look too hot<punct pensive>",
        "<excl big><punct excited> I actually got one<punct excited>",
        "<excl big><punct excited> <excl gloat><punct pensive>",
        "<excl gloat><punct excited> I'm <noun good><punct excited>",
        "This cast is so pathetically <adj bad><punct>",
        "<excl excited><punct excited> Another <pronoun bad> down",
        "<excl gloat><punct excited> <excl gloat><punct excited>",
        "Your skills were <adv bad> <adj bad><punct pensive>",
        "Troll successful<punct> Returning to HQ<punct pensive>",
    };
    private static final String[] KILL_PLAYER_FINAL = new String[] {
        "Another Bonus HC loss<punct pensive>",
    };
    private static final String[] MOURN = new String[] {
        "We lost a <adj good> soldier today<punct pensive>",
        "You no-good <adj bad> MURDERERS<punct excited>",
        "<excl excited><punct excited> My half twin just died<punct excited question>",
        "A moment of silence<punct pensive>",
        "You <adj bad> murderers will go down <adv bad><punct pensive>",
        "<excl big><punct excited> I swear to <adv good> avenge you<punct>",
        "<clause><punct comma> that was uncalled for<punct pensive>",
        "<entity name><punct pensive> You fought <adv good><punct>",
        "You deserved <noun good><punct comma> but you only got death<punct pensive>",
        "Downed by a <pronoun bad><punct pensive>",
        "Goodbye <entity name><punct pensive>",
        "<entity name><punct> You were a <pronoun good>",
    };
    private static final String[] GAVE_HIT_PLAYER = new String[] {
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
    };
    private static final String[] GAVE_HIT_NONPLAYER = new String[] {
        "This <entity name> ain't nothing to me<punct>",
        "<excl excited><punct excited> Take that<punct excited>",
        "<clause><punct comma> I'm a <pronoun good> for removing a <entity name> from this world<punct>",
        "It's all just PVP practice for me<punct excited>",
        "<excl gloat><punct excited> Another hit<punct pensive>",
        "It'd be more fun if you were a player<punct pensive>",
        "<excl excited><punct excited> Just give me my XP already<punct excited>",
        "The only good <entity name> is a dead <entity name><punct>",
        "<excl gloat><punct> This thing is a <pronoun bad><punct>",
        "At least try to fight back<punct comma> <entity name><punct excited>",
        "<excl><punct comma> <adj bad> excuse for a <entity name><punct>",
        "This thing isn't worth the durability<punct pensive>",
        "I've settled for fighting a <adj bad> <entity name><punct excited question>",
    };
    private static final String[] RECEIVED_PLAYER_HIT = new String[] {
        "<excl pain><punct comma> <entity name>, stop<punct excited>",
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
    };
    private static final String[] RECEIVED_GENERIC_HIT = new String[] {
        "<excl pain><punct pensive>",
        "<excl pain><punct pensive> <excl scared><punct>",
        "<excl><punct excited> <excl pain><punct>",
        "<excl pain><punct> <excl pain><punct>",
        "<excl excited><punct excited question> <excl pain><punct>",
        "I want it to stop<punct excited>",
        "<excl scared><punct pensive>",
        "<excl pain><punct excited>",
        "<excl pain><punct comma> no more<punct excited>",
        "<punct excited> <excl pain><punct pensive>",
        "Stop<punct comma> I'm only a <pronoun good><punct excited>",
    };
    public static String getSentence(BotChatMessageTopic topic) {
        switch (topic) {
            case Clutch:
                return randomItem(CLUTCH);
            case NearbyPlayer:
                return randomItem(NEARBY_PLAYER);
            case NearbyNonPlayer:
                return randomItem(NEARBY_NONPLAYER);
            case Boredom:
                return randomItem(BORED);
            case Scared:
                return randomItem(SCARED);
            case InDanger:
                return randomItem(DANGER);
            case GotAKillNonPlayer:
                return randomItem(KILL_NONPLAYER);
            case GotAKillPlayer:
                return randomItem(KILL_PLAYER);
            case GotTheFinalKill:
                return randomItem(KILL_PLAYER_FINAL);
            case Mourn:
                return randomItem(MOURN);
            case GotAHitPlayer:
                return randomItem(GAVE_HIT_PLAYER);
            case GotAHitNonPlayer:
                return randomItem(GAVE_HIT_NONPLAYER);
            case GotHitByPlayer:
                return randomItem(RECEIVED_PLAYER_HIT);
            case GotHitGeneric:
                return randomItem(RECEIVED_GENERIC_HIT);
            default:
                return "ERROR: NO SENTENCES FOR GIVEN TOPIC: " + topic.name();
        }
    }

    private static final Map<String, Map<BotChatPersonality, String[]>> phraseDict = Map.ofEntries(
        entry("punct", Map.of(
            BotChatPersonality.Normal, new String[]{".",},
            BotChatPersonality.Manic, new String[]{"!","!!",","," .",},
            BotChatPersonality.Wimp, new String[]{".","..",",. "," .,."," "},
            BotChatPersonality.Freak, new String[]{"(?)","(!)","(?)(!)"," .",";",":l","-"}
        )),
        entry("punct comma", Map.of(
            BotChatPersonality.Normal, new String[]{",",},
            BotChatPersonality.Manic, new String[]{", ",",,",",,,"," ,,",",, ",", ,",",.",",,.",",.,",},
            BotChatPersonality.Wimp, new String[]{";",",",", ","',"," , ","; "," ;",",'",},
            BotChatPersonality.Freak, new String[]{"--","-o-",",w,",",m,",",-",";)",";-;","+",}
        )),
        entry("punct excited", Map.of(
            BotChatPersonality.Normal, new String[]{"!","!!",},
            BotChatPersonality.Manic, new String[]{"!!!","!!!!","!.!!"," !!"," !!!1",},
            BotChatPersonality.Wimp, new String[]{"(!)"," !",".!",",!"," ,!",},
            BotChatPersonality.Freak, new String[]{"(!!)","!:D!!!!","!!;P"," xD!",";!","!:",}
        )),
        entry("punct pensive", Map.of(
            BotChatPersonality.Normal, new String[]{"...","..",},
            BotChatPersonality.Manic, new String[]{"....","....,"," ..."," .,..","...,,"},
            BotChatPersonality.Wimp, new String[]{"..."," ..."," .."," ....",},
            BotChatPersonality.Freak, new String[]{" :(","(...)"," D:.."," :L \\:",";:."," ;m;",}
        )),
        entry("punct excited question", Map.of(
            BotChatPersonality.Normal, new String[]{"?","?!","!?",},
            BotChatPersonality.Manic, new String[]{"??!?!","??!?","!?!"," !?!!!","?!?","! ?!?",},
            BotChatPersonality.Wimp, new String[]{".?",".?!","?(!) "," ? !","? ","?."},
            BotChatPersonality.Freak, new String[]{"(?!)","(?)(!)","!:O?"," ?!*O*","?.!,?!",}
        )),
        entry("excl scared", Map.of(
            BotChatPersonality.Normal, new String[]{"Uh oh","Whoops","Aaahh","Help","Uh oh","Yikes","Nooo","Erm","It's time to go"},
            BotChatPersonality.Manic, new String[]{"HELP","AAAAAHHHH","AAAAGGHHHHH","PLEASE HELP","NO NO NO","NO PLEASE","OH NO",},
            BotChatPersonality.Wimp, new String[]{"oh no","it's all over","eek","no no","oh god","help me out here","somebody please","it's not looking good",},
            BotChatPersonality.Freak, new String[]{"*tugs collar*",":/< uh oh","This is BAD","Holy mackerel","The deepest darkest","What in tarnation","Dingly-dong darnit",}
        )),
        entry("excl pain", Map.of(
            BotChatPersonality.Normal, new String[]{"Ow","Ouch","That hurts","Oof","That'll ache later","I need healing","Uhk",},
            BotChatPersonality.Manic, new String[]{"OWW","URGCH","GRAAH","IT HUURTS","THE PAIN","IT STINGS","AAHHG",},
            BotChatPersonality.Wimp, new String[]{"ouch","oof","oww","it stings","the pain","the grief","i need a bandage",},
            BotChatPersonality.Freak, new String[]{"Yeowch","Ouchie","Owww","Owie","Yeeek","Mmmmk","That's gonna leave a mark",}
        )),
        entry("excl big", Map.of(
            BotChatPersonality.Normal, new String[]{"Doh","Wow","Yo","Yay","lol","Booyah","Awesome","No freaking way",},
            BotChatPersonality.Manic, new String[]{"YEAAHH","BOOYAH","WOAAAH","YOOOOO","I'M ON TOP OF THE WORLD","I'M A GOD","BOW BEFORE ME",},
            BotChatPersonality.Wimp, new String[]{"yippee","yay","wow","huzzah","no flipping way","i can't believe it","unforgettable",},
            BotChatPersonality.Freak, new String[]{"Cool Beans","A-a-Awesome","AWESOMESAUCE","picking my nose rn",":-O",">:-D","That just happened","[CENSORED]",}
        )),
        entry("excl excited", Map.of(
            BotChatPersonality.Normal, new String[]{"WOW","Crazy","Hooly","!!!","Oh my god","No way","I'm speechless",},
            BotChatPersonality.Manic, new String[]{"WOOOOW","JESUS H CHRIST","HA HA","HA HA HA","WHAT THE","WAOLSFHLOAFSJH","ASLOFKNHFL",},
            BotChatPersonality.Wimp, new String[]{"oh","huh","wow","oh my","holy","wowza","unbelievable",},
            BotChatPersonality.Freak, new String[]{"I'm a wiener","It's all over my screen","What the brap","I love bonus hc","Oh my glebs","Yahoo","Bazinga",}
        )),
        entry("excl gloat", Map.of(
            BotChatPersonality.Normal, new String[]{"I stay winning","#awesome","#victory","I'm just that cool",String.valueOf(Character.toChars(0x1F606)),
                String.valueOf(Character.toChars(0x1F642)),String.valueOf(Character.toChars(0x1F636)),String.valueOf(Character.toChars(0x1F62D)),},
            BotChatPersonality.Manic, new String[]{"KISS MY REAR","#KILLER","#HAHAHA",String.valueOf(Character.toChars(0x1F602)),String.valueOf(Character.toChars(0x1F60E)),
                String.valueOf(Character.toChars(0x1F620)),String.valueOf(Character.toChars(0x2620)),String.valueOf(Character.toChars(0x1F61F)),},
            BotChatPersonality.Wimp, new String[]{"i'm the best","#lol","#imtoogood",String.valueOf(Character.toChars(0x1F62D)),String.valueOf(Character.toChars(0x1F600)),
                String.valueOf(Character.toChars(0x1F610)),String.valueOf(Character.toChars(0x1F606)),String.valueOf(Character.toChars(0x1F603)),},
            BotChatPersonality.Freak, new String[]{"#owned","#rekt","#epicwin","*does a little dance*","Only on a tuesday",String.valueOf(Character.toChars(0x1F619)),
                String.valueOf(Character.toChars(0x1F31A)),String.valueOf(Character.toChars(0x1F175)),String.valueOf(Character.toChars(0x1F4A9)),}
        )),
        entry("excl", Map.of(
            BotChatPersonality.Normal, new String[]{"Cool","Okay","Huh","Interesting","Jeez","Wow","Oh god",},
            BotChatPersonality.Manic, new String[]{"WOAH","INSANE","CRAZY","OK","OH NO","WHAT",},
            BotChatPersonality.Wimp, new String[]{"yup","uh huh","wow","ok","um","incredible","i can't believe it",},
            BotChatPersonality.Freak, new String[]{"What","Why","Guh","Um","Okey dokey","Cowabunga","I'm a little freakazoid",}
        )),
        entry("adv good", Map.of(
            BotChatPersonality.Normal, new String[]{"really","amazingly","certainly","fabulously","perfectly","utterly","superbly",},
            BotChatPersonality.Manic, new String[]{"TERRIFYINGLY","CRAZILY","MURDEROUSLY","FEVERISHLY","VIOLENTLY","ANGRILY","DREADFULLY",},
            BotChatPersonality.Wimp, new String[]{"amusingly","honestly","impressively","intelligently","joyfully","lovingly","fervently",},
            BotChatPersonality.Freak, new String[]{"ethically","luckily","zestfully","spontaneously","glebsily","fruitily","freakily",}
        )),
        entry("adv bad", Map.of(
            BotChatPersonality.Normal, new String[]{"murderously","horribly","awfully","terribly","slowly","rottenly","stupidly",},
            BotChatPersonality.Manic, new String[]{"PSYCHOTICALLY","CRINGILY","POORLY","RABIDLY","AVIDLY","BADLY","ROTTENLY",},
            BotChatPersonality.Wimp, new String[]{"shoddily","hatefully","unimpressively","clumsily","joylessly","dreadfully","greedily",},
            BotChatPersonality.Freak, new String[]{"ugly-like","uncharismatically","unethically","slowly","poobily","wretchedly","pissily",}
        )),
        entry("adj good", Map.of(
            BotChatPersonality.Normal, new String[]{"amazing","sweet","awesome","cool","good","nice","trendy",},
            BotChatPersonality.Manic, new String[]{"SICK","AWESOME","CRAZY","COOOL","BODACIOUS","DOPE","CRACKIN'",},
            BotChatPersonality.Wimp, new String[]{"modest","kinda cool","humble","genius","intelligent","lovely","marvellous","superb",},
            BotChatPersonality.Freak, new String[]{"MLG","attractive","brap-tastic","glebs-with-it","freaky","freakazoid","SOTY-worthy",}
        )),
        entry("adj bad", Map.of(
            BotChatPersonality.Normal, new String[]{"bad","horrible","ugly","disgusting","cringy","lame","awful","despicable",},
            BotChatPersonality.Manic, new String[]{"EVIL","POOR","WEIRD","PSYCHO","LOSING","STUPID","PITIFUL","CHEAP","MISERABLE"},
            BotChatPersonality.Wimp, new String[]{"vile","paltry","odious","strange","oafish","dense","destitute","wretched",},
            BotChatPersonality.Freak, new String[]{"cringe","homophobic","gleb-sucking","weirdo","wacko","plooby","phallic",}
        )),
        entry("clause", Map.of(
            BotChatPersonality.Normal, new String[]{"Frankly","Really","Honestly","So","Overall","Plainly","In truth",},
            BotChatPersonality.Manic, new String[]{"THEN","UH","SO","IN FACT","OH","HUH","YEAH",},
            BotChatPersonality.Wimp, new String[]{"uh","really","supposedly","sincerely","from now on","irregardless","bluntly",},
            BotChatPersonality.Freak, new String[]{"In the grand scheme of things","And for my next trick","Therefore","Hereby allwithout","So be it",":):):):):):)","Notwithstanding",":p",}
        )),
        entry("noun good", Map.of(
            BotChatPersonality.Normal, new String[]{"pancakes","Bonus HC","world peace","apple pie","twenty bucks","love",},
            BotChatPersonality.Manic, new String[]{"A MILLION DOLLARS","BLOODSHED","VICTORY","COCAINE","CAFFEINE","MURDER",},
            BotChatPersonality.Wimp, new String[]{"a nice book","a cup of joe","five dollars","diamonds","peace and quiet","getting along",},
            BotChatPersonality.Freak, new String[]{"your mom","clyde","an 8-vein of lapis","a pizza pie","bonk.io","[CENSORED]",}
        )),
        entry("noun bad", Map.of(
            BotChatPersonality.Normal, new String[]{"bedrock edition","anime","Mussolini","murder","depression","drop creepers",},
            BotChatPersonality.Manic, new String[]{"HUMAN CONNECTION","LOVE","EPISODE 3","THE VOID","TAKING MY MEDS","INTERNAL SELF-REFLECTION",},
            BotChatPersonality.Wimp, new String[]{"hatred","spaghetti code","javascript","this economy","e. coli",},
            BotChatPersonality.Freak, new String[]{"your mom","Bonus HC","our criminal justice system","tragicore","spelling it \"wierd\"","the grinch","1.12.2","Noob nation",}
        )),
        entry("pronoun bad", Map.of(
            BotChatPersonality.Normal, new String[]{"jerk","moron","noob","idiot","doofus","oaf","chump",},
            BotChatPersonality.Manic, new String[]{"WASTE","BUFFOON","PRICK","DWEEB","LUNKHEAD","CRETIN","DORK",},
            BotChatPersonality.Wimp, new String[]{"pissant","dullard","halfwit","dolt","dreg","numskull","dunce",},
            BotChatPersonality.Freak, new String[]{"ploob-stain","glebber","jaggoff","schmuck","nincompoop","big-wig","jerkweed",}
        )),
        entry("pronoun good", Map.of(
            BotChatPersonality.Normal, new String[]{"pro","expert","angel","hero","genius","prodigy","guru",},
            BotChatPersonality.Manic, new String[]{"GOD","KILLER","MASTERMIND","SUPERSTAR","OVERLORD","BIG SHOT","TRENDSETTER",},
            BotChatPersonality.Wimp, new String[]{"dignitary","mvp","saint","virtuoso","whizz","celebrity","noble",},
            BotChatPersonality.Freak, new String[]{"wizard","commander-in-chief","puppetmaster","plicker","VIP","high-demon","necromancer",}
        )),
        entry("phrase bored", Map.of(
            BotChatPersonality.Normal, new String[]{"I'm kinda hungry","Anybody watched anything good recently","The boredom is killing me",
            "I could do for some cake","What was I doing","This is kinda boring","Did I leave the stove on",
            "Minecraft is such a beautiful game",},
            BotChatPersonality.Manic, new String[]{"MY BLOODLUST REMAINS UNQUENCHED","AAHJGDAAHAGGGH","IM GONNA KILL SOMEONE","JUST LEAVE ME ALONE",
            "I HATE EVERYTHING","I WOULD KILL FOR SOME ICE CREAM","RRRAAAAAAHHHHGGHGHHH","IM GONNA FREAK OUT"},
            BotChatPersonality.Wimp, new String[]{"i'm at my wit's end","i read a cool book recently","i forgot what i was going to say",
            "i think i need to sit down","who even cares at this point","uuuuuuuugggghhhh","i'm so bored","i'm about to crash out"},
            BotChatPersonality.Freak, new String[]{"Pickles so green and meat so brown","Who farted","Anybody up for some burgers after this",
            "I hope this part gets cut out","I hope nobody heard what I just said","I feel like someone's been cheating","I'm just trying to play for content",
            "Bonus HC Frostbite was mid"}
        ))
    );
    private static final Map<String, String> usernameDict = Map.ofEntries(
        entry("Nappy3", "Nappy"),
        entry("In_No_Relation", "Noodle"),
        entry("BlueLego_", "Lego"),
        entry("Monday_________", "Hammy"),
        entry("elisquaredy", "Eli"),
        entry("DaZapow", "Zapow"),
        entry("OrcaHedral", "Orca"),
        entry("KingKamil", "Kamil"),
        entry("Lilli_B", "Lilli"),
        entry("c0pper", "Copper"),
        entry("Roily", "Roily"),
        entry("StratoBlast74", "Strato"),
        entry("TriforceDeLink", "Tri"),
        entry("EzekielDudeMan", "Zeke"),
        entry("AnAngryPenguin1", "Peng"),
        entry("AetherKnight64", "Aether"),
        entry("Jam_0800", "Jam"),
        entry("Ghostcowz", "Ghost"),
        entry("Kashino55", "Kashino"),
        entry("Nyecholas", "Nyeck"),
        entry("ddario", "Dario"),
        entry("wjstie", "Walker"),
        entry("PaddyHarmonica", "Paddy"),
        entry("Mariojaymen1", "Plerg"),
        entry("EnnuiPasquale", "Ennui"),
        entry("ozzyntoby13", "Ozzy"),
        entry("RocketBooster556", "Soda"),
        entry("Bobblybob", "Luke"),
        entry("FletchlingBird", "Fletch"),
        entry("DumDumPeeps", "Pepe")
    );
    public static String getPhrase(String expr, BotChatPersonality pers, Object extraData) {
        // First check for some special, contextual phrases
        switch (expr) {
            case "entity name":
                if (extraData instanceof Player) {
                    String name = ((Player)extraData).getName();
                    return usernameDict.getOrDefault(name, name);
                }
                if (extraData instanceof Entity) {
                    Entity e = (Entity)extraData;
                    var name = e.customName();
                    if (name != null) {
                        String s = ((TextComponent)name).content();
                        if (s.length() > 0)
                            return s;//ChatUtils.pascalToSpaced(s);
                    }
                    return ChatUtils.uppercaseUnderscoredToSpaced(e.getType().name());
                }
                // or sometimes just given the name directly. that works too
                if (extraData instanceof String)
                    return (String)extraData;
            default:
                break;
        }

        Map<BotChatPersonality, String[]> phraseMap = phraseDict.getOrDefault(expr, null);
        if (phraseMap != null) {
            String[] possiblePhrases = phraseMap.getOrDefault(pers, null);
            if (possiblePhrases != null && possiblePhrases.length > 0) {
                return possiblePhrases[(int)(Math.random() * possiblePhrases.length)];
            }
        }
        return "ERROR";
    }

    private static <T> T randomItem(T[] arr) {
        return arr[MathUtils.clamp((int)(Math.random() * arr.length), 0, arr.length)];
    }
}
