package net.nuggetmc.tplus.api.talking;

import net.nuggetmc.tplus.api.talking.BotChatPrompt.BotChatMessageTopic;
import net.nuggetmc.tplus.api.talking.BotChatPrompt.BotChatPersonality;

import java.util.Map;
import static java.util.Map.entry;

public class BotChatDict {
    private static final String[] CLUTCH = new String[] {
        "<exclamation big><punctuation excited> Did anyone see that clutch<punctuation excited question>",
        "<exclamation big><punctuation excited> I'm an MLG pro<punctuation excited>",
        "I almost saw the light<punctuation pensive>",
        "See that<punctuation excited question> That was cooler than <noun good><punctuation excited>",
        "<exclamation><punctuation excited> I deserve <noun good> for that<punctuation excited>",
        "<clause>, that was <adverb good> <adjective good><punctuation excited>",
        "<exclamation big><punctuation pensive> I'm so <adjective good><punctuation excited>",
        "<exclamation big><punctuation excited> And you thought I was <adjective bad><punctuation excited question>",
        "<exclamation gloat><punctuation excited> I'm no <noun bad><punctuation>",
    };
    private static final String[] NEARBY = new String[] {
        "You can't run forever<punctuation pensive>",
        "Hey buddy<punctuation pensive> I'm coming for ya'<punctuation>",
        "I can smell your fear<punctuation>",
        "<exclamation><punctuation> You stink like <noun bad><punctuation excited>",
        "<clause>, you better run<punctuation pensive>",
        "Let's play a game. I'm the hunter, you're the prey<punctuation pensive>",
        "You're going down<punctuation pensive>",
        "You're such a <pronoun bad><punctuation>",
        "<pronoun bad><punctuation excited> <clause>, you hide <adverb bad><punctuation>",
    };
    private static final String[] BORED = new String[] {
        "<phrase bored><punctuation>",
        "<phrase bored><punctuation pensive>",
        "<phrase bored><punctuation excited>",
        "<phrase bored><punctuation excited question>",
    };
    private static final String[] SCARED = new String[] {
        "<exclamation scared><punctuation excited>",
        "<exclamation scared><punctuation excited> <exclamation scared><punctuation pensive>",
        "I gotta get out of here<punctuation excited>",
        "Tell my family I love them<punctuation pensive>",
        "<exclamation excited><punctuation excited> I'm gonna die<punctuation excited>",
        "I'm too young to die<punctuation excited>",
        "<exclamation scared><punctuation excited> This is as bad as <noun bad><punctuation excited>",
        "PLEASE HAVE MERCY<punctuation excited><punctuation pensive>",
        "I'm dead<punctuation excited> I'm dead<punctuation excited>",
        "I'm fricked<punctuation excited> I'm fricked<punctuation excited>",
        "<exclamation><punctuation pensive> You've got to be kidding me<punctuation pensive>",
        "<clause>, it's not looking good<punctuation excited>",
    };
    private static final String[] DANGER = new String[] {
        "<exclamation scared><punctuation pensive>",
        "<exclamation scared><punctuation pensive> <exclamation scared><punctuation excited>",
        "Could someone help me out here<punctuation excited question>",
        "I am NOT making it out of this<punctuation pensive>",
        "You wouldn't hit a guy with glasses<punctuation excited question>",
        "Goodbye cruel world<punctuation pensive>",
        "It's over<punctuation pensive>",
        "No<punctuation excited> Stop<punctuation excited> I'm lagging<punctuation excited>",
        "Now you've done it<punctuation pensive>",
        "It was just a joke<punctuation excited> Please calm down <punctuation pensive>",
        "What is wrong with you<punctuation excited question>",
        "OH NO BRO<punctuation excited>",
        "Avenge me<punctuation excited>",
        "<exclamation scared><punctuation excited> I think I see the light<punctuation pensive>",
    };
    private static final String[] KILL = new String[] {
        "<exclamation excited><punctuation excited> Another one down<punctuation excited>",
        "Just add it to my K/D<punctuation> <exclamation gloat><punctuation excited>",
        "I love the smell of spilt blood<punctuation pensive>",
        "<exclamation big><punctuation excited> I'm actually got one<punctuation excited>",
        "<exclamation big><punctuation excited> <exclamation gloat><punctuation pensive>",
        "<exclamation gloat><punctuation excited> I'm <noun good><punctuation excited>",
        "This cast is so pathetically <adjective bad><punctuation>",
        "<exclamation excited><punctuation excited> Another <pronoun bad> down",
        "<exclamation gloat><punctuation excited> <exclamation gloat><punctuation excited>",
        "Your skills were <adverb bad> <adjective bad><punctuation pensive>",
        "Downed by a <pronoun bad><punctuation pensive>",
    };
    private static final String[] FINAL_KILL = new String[] {
        "Another Bonus HC loss<punctuation pensive>",
    };
    private static final String[] MOURN = new String[] {
        "We lost a <adjective good> soldier today<punctuation pensive>",
        "You no-good <adjective bad> MURDERERS<punctuation excited>",
        "<exclamation excited><punctuation excited> My half twin just died<punctuation excited question>",
        "A moment of silence<punctuation pensive>",
        "You <adjective bad> murderers will go down <adverb bad><punctuation pensive>",
        "<exclamation big><punctuation excited> I swear to <adverb good> avenge you<punctuation>",
        "<clause>, that was uncalled for<punctuation pensive>",
        "<punctuation pensive> You fought <adverb good>, soldier<punctuation>",
        "You deserved <noun good>, but you only got death<punctuation pensive>",
    };
    private static final String[] HIT = new String[] {
        "You're going down<punctuation pensive>",
        "<exclamation><punctuation excited> Another hit<punctuation excited>",
        "How much health do you have<punctuation excited question>",
        "<exclamation><punctuation excited> You're as weak as <noun bad><punctuation>",
        "<clause>, you stand no chance<punctuation>",
        "My <adjective good> strikes defeat your <adjective bad> defenses<punctuation excited>",
        "I'm <adverb good> good at PVP<punctuation>",
        "You're such a <adjective bad> noob<punctuation>",
        "<pronoun bad><punctuation excited> <exclamation gloat><punctuation excited>",
        "<clause>, you fight <adverb bad><punctuation>",
    };
    public static String getSentence(BotChatMessageTopic topic) {
        switch (topic) {
            case Clutch:
                return randomItem(CLUTCH);
            case Nearby:
                return randomItem(NEARBY);
            case Boredom:
                return randomItem(BORED);
            case Scared:
                return randomItem(SCARED);
            case InDanger:
                return randomItem(DANGER);
            case GotAKill:
                return randomItem(KILL);
            case GotTheFinalKill:
                return randomItem(FINAL_KILL);
            case Mourn:
                return randomItem(MOURN);
            case GotAHit:
                return randomItem(HIT);
            default:
                return "ERROR: NO SENTENCES FOR GIVEN TOPIC: " + topic.name();
        }
    }

    private static final Map<String, Map<BotChatPersonality, String[]>> phraseDict = Map.ofEntries(
        entry("punctuation", Map.of(
            BotChatPersonality.Normal, new String[]{".",},
            BotChatPersonality.Manic, new String[]{"!","!!",","," .",},
            BotChatPersonality.Wimp, new String[]{".","..",",. "," .,."," "},
            BotChatPersonality.Freak, new String[]{"(?)","(!)","(?)(!)"," .",";",":l","-"}
        )),
        entry("punctuation excited", Map.of(
            BotChatPersonality.Normal, new String[]{"!","!!",},
            BotChatPersonality.Manic, new String[]{"!!!","!!!!","!.!!"," !!"," !!!1",},
            BotChatPersonality.Wimp, new String[]{"(!)"," !",".!",",!"," ,!",},
            BotChatPersonality.Freak, new String[]{"(!!)","!:D!!!!","!!;P"," xD!",";",":",}
        )),
        entry("punctuation pensive", Map.of(
            BotChatPersonality.Normal, new String[]{"...","..",},
            BotChatPersonality.Manic, new String[]{"....","....,"," ..."," .,..","...,,"},
            BotChatPersonality.Wimp, new String[]{"..."," ..."," .."," ....",},
            BotChatPersonality.Freak, new String[]{" :(","(...)"," D:.."," :L \\:",";:."," ;m;",}
        )),
        entry("punctuation excited question", Map.of(
            BotChatPersonality.Normal, new String[]{"?","?!","!?",},
            BotChatPersonality.Manic, new String[]{"??!?!","??!?","!?!"," !?!!!","?!?","! ?!?",},
            BotChatPersonality.Wimp, new String[]{".?",".?!","?(!) "," ? !","? ","?."},
            BotChatPersonality.Freak, new String[]{"(?!)","(?)(!)","!:O?"," ?!*O*","?.!,?!",}
        )),
        entry("exclamation scared", Map.of(
            BotChatPersonality.Normal, new String[]{"Uh oh","Whoops","Aaahh","Help","Uh oh","Yikes","Nooo",},
            BotChatPersonality.Manic, new String[]{"HELP","AAAAAHHHH","AAAAGGHHHHH","PLEASE HELP","NO NO NO","NO PLEASE","OH NO",},
            BotChatPersonality.Wimp, new String[]{"oh no","it's all over","no no","oh god","help me out here","somebody please","it's not looking good",},
            BotChatPersonality.Freak, new String[]{"*tugs collar*",":< uh oh","This is BAD","Holy mackerel","Erm","What in tarnation",}
        )),
        entry("exclamation big", Map.of(
            BotChatPersonality.Normal, new String[]{"Wow","Yo","Yay","lol","Booyah","Awesome","No freaking way",},
            BotChatPersonality.Manic, new String[]{"YEAAHH","BOOYAH","WOAAAH","YOOOOO","I'M ON TOP OF THE WORLD","I'M A GOD","BOW BEFORE ME",},
            BotChatPersonality.Wimp, new String[]{"yippee","yay","wow","huzzah","no flipping way","i can't believe it","unforgettable",},
            BotChatPersonality.Freak, new String[]{"Cool Beans","A-a-Awesome","AWESOMESAUCE","picking my nose rn",":-O",">:-D","That just happened","[CENSORED]",}
        )),
        entry("exclamation excited", Map.of(
            BotChatPersonality.Normal, new String[]{"WOW","Crazy","Hooly","!!!","Oh my god","No way","I'm speechless",},
            BotChatPersonality.Manic, new String[]{"WOOOOW","JESUS H CHRIST","HA HA","HA HA HA","WHAT THE","WAOLSFHLOAFSJH","ASLOFKNHFL",},
            BotChatPersonality.Wimp, new String[]{"oh","huh","wow","oh my","holy","wowza","unbelievable",},
            BotChatPersonality.Freak, new String[]{"I'm a wiener","It's all over my screen","What the brap","I love bonus hc","Oh my glebs","Yahoo","Bazinga",}
        )),
        entry("exclamation gloat", Map.of(
            BotChatPersonality.Normal, new String[]{"I stay winning","#awesome","I'm just that cool",String.valueOf(Character.toChars(0x1F606)),
                String.valueOf(Character.toChars(0x1F642)),String.valueOf(Character.toChars(0x1F636)),String.valueOf(Character.toChars(0x1F62D)),},
            BotChatPersonality.Manic, new String[]{"KISS MY REAR","#KILLER",String.valueOf(Character.toChars(0x1F602)),String.valueOf(Character.toChars(0x1F60E)),
                String.valueOf(Character.toChars(0x1F620)),String.valueOf(Character.toChars(0x2620)),String.valueOf(Character.toChars(0x1F61F)),},
            BotChatPersonality.Wimp, new String[]{"i'm the best","#lol",String.valueOf(Character.toChars(0x1F62D)),String.valueOf(Character.toChars(0x1F600)),
                String.valueOf(Character.toChars(0x1F610)),String.valueOf(Character.toChars(0x1F606)),String.valueOf(Character.toChars(0x1F603)),},
            BotChatPersonality.Freak, new String[]{"#owned","#rekt","Only on a tuesday",String.valueOf(Character.toChars(0x1F619)),
                String.valueOf(Character.toChars(0x1F31A)),String.valueOf(Character.toChars(0x1F175)),String.valueOf(Character.toChars(0x1F4A9)),}
        )),
        entry("exclamation", Map.of(
            BotChatPersonality.Normal, new String[]{"Cool","Okay","Huh","Interesting","Jeez","Wow","Oh god",},
            BotChatPersonality.Manic, new String[]{"WOAH","INSANE","CRAZY","OK","OH NO","WHAT",},
            BotChatPersonality.Wimp, new String[]{"yup","uh huh","wow","ok","um","incredible","i can't believe it",},
            BotChatPersonality.Freak, new String[]{"What","Why","Guh","Um","Okey dokey","Cowabunga","I'm a little freakazoid",}
        )),
        entry("adverb good", Map.of(
            BotChatPersonality.Normal, new String[]{"really","amazingly","certainly","fabulously","perfectly","utterly","superbly",},
            BotChatPersonality.Manic, new String[]{"TERRIFYINGLY","CRAZILY","MURDEROUSLY","FEVERISHLY","VIOLENTLY","ANGRILY","DREADFULLY",},
            BotChatPersonality.Wimp, new String[]{"amusingly","honestly","impressively","intelligently","joyfully","lovingly","fervently",},
            BotChatPersonality.Freak, new String[]{"ethically","luckily","zestfully","spontaneously","glebsily","fruitily","freakily",}
        )),
        entry("adverb bad", Map.of(
            BotChatPersonality.Normal, new String[]{"murderously","horribly","awfully","terribly","slowly","rottenly","stupidly",},
            BotChatPersonality.Manic, new String[]{"PSYCHOTICALLY","CRINGILY","POORLY","RABIDLY","AVIDLY","BADLY","ROTTENLY",},
            BotChatPersonality.Wimp, new String[]{"shoddily","hatefully","unimpressively","clumsily","joylessly","dreadfully","greedily",},
            BotChatPersonality.Freak, new String[]{"ugly-like","uncharismatically","unethically","slowly","poobily","wretchedly","pissily",}
        )),
        entry("adjective good", Map.of(
            BotChatPersonality.Normal, new String[]{"amazing","sweet","awesome","cool","good","nice","trendy",},
            BotChatPersonality.Manic, new String[]{"SICK","AWESOME","CRAZY","COOOL","BODACIOUS","DOPE","CRACKIN'",},
            BotChatPersonality.Wimp, new String[]{"modest","kinda cool","humble","genius","intelligent","lovely","marvellous",},
            BotChatPersonality.Freak, new String[]{"MLG","attractive","brap-tastic","glebs-with-it","freaky","freakazoid","SOTY-worthy",}
        )),
        entry("adjective bad", Map.of(
            BotChatPersonality.Normal, new String[]{"bad","horrible","ugly","disgusting","cringy","lame","awful",},
            BotChatPersonality.Manic, new String[]{"EVIL","POOR","WEIRD","PSYCHO","LOSING","STUPID","PITIFUL",},
            BotChatPersonality.Wimp, new String[]{"miserable","paltry","odious","strange","oafish","dense","destitute",},
            BotChatPersonality.Freak, new String[]{"cringe","homophobic","gleb-sucking","weirdo","wacko","plooby","phallic",}
        )),
        entry("clause", Map.of(
            BotChatPersonality.Normal, new String[]{"Frankly","Really","Honestly","So","Overall","Plainly","In truth",},
            BotChatPersonality.Manic, new String[]{"THEN","UH","SO","IN FACT","OH","HUH","YEAH",},
            BotChatPersonality.Wimp, new String[]{"uh","really","supposedly","sincerely","from now on","irregardless","bluntly",},
            BotChatPersonality.Freak, new String[]{"In the grand scheme of things","Therefore","Hereby allwithout","So be it",":):):):):):)","Notwithstanding",":p",}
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
            BotChatPersonality.Wimp, new String[]{"hatered","spaghetti code","javascript","this economy","e. coli",},
            BotChatPersonality.Freak, new String[]{"your mom","Bonus HC","our criminal justice system","tragicore","spelling it \"wierd\"","the grinch","1.12.2",}
        )),
        entry("pronoun bad", Map.of(
            BotChatPersonality.Normal, new String[]{"jerk","moron","noob","idiot","doofus","oaf","chump",},
            BotChatPersonality.Manic, new String[]{"WASTE","BUFFOON","PRICK","DWEEB","LUNKHEAD","CRETIN","DORK",},
            BotChatPersonality.Wimp, new String[]{"pissant","dullard","halfwit","dolt","dreg","numskull","dunce",},
            BotChatPersonality.Freak, new String[]{"ploob-stain","glebber","jaggoff","schmuck","nincompoop","plicker","jerkweed",}
        )),
        entry("phrase bored", Map.of(
            BotChatPersonality.Normal, new String[]{"I'm kinda hungry","Anybody watched anything good recently","The boredom is killing me",
            "I could do for some cake","What was I doing","This is kinda boring","Did I leave the stove on",},
            BotChatPersonality.Manic, new String[]{"MY BLOODLUST REMAINS UNQUENCHED","AAHJGDAAHAGGGH","IM GONNA KILL SOMEONE","JUST LEAVE ME ALONE",
            "I HATE EVERYTHING","I WOULD KILL FOR SOME ICE CREAM","RRRAAAAAAHHHHGGHGHHH",},
            BotChatPersonality.Wimp, new String[]{"i'm at my wit's end","i read a cool book recently","i forgot what i was going to say",
            "i think i need to sit down","who even cares at this point","uuuuuuuugggghhhh","i'm so bored",},
            BotChatPersonality.Freak, new String[]{"Pickles so green and meat so brown","Who farted","Anybody up for some burgers after this",
            "I hope this part gets cut out","I hope nobody heard what I just said","I feel like someone's been cheating","I'm just trying to play for content",}
        ))
    );
    public static String getPhrase(String expr, BotChatPersonality pers) {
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
        return arr[(int)(Math.random() * arr.length)];
    }
}
