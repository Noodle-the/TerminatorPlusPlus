# Terminator Plus Plus

A server-side Paper plugin (for 1.21.1) which creates complex, human-like fake players, both funny and dangerous, to aid and hunt the players. Ties into natural game progression and controllable via commands. Made for Season 10 of the YouTube series [**Bonus HC**](https://youtu.be/R4abWNq1Uso) by [**Nappy3**](https://www.youtube.com/channel/UCTQoeyv1Mn8q43z2HZrRjUg). Forked and heavily modified by [**Noodle**](https://github.com/Noodle-the) from the existing plugin [TerminatorPlus](https://github.com/HorseNuggets/TerminatorPlus).

## Features

- Adds bot player entities which talk, move, and attack based on a goal-based state machine
- Custom implementation of a chat system where messages are colored, appear above player's heads, and distance-local
    - With bots bickering & chatting with you using a massive set of context-sensitive phrases and words *([check it out!](https://github.com/Noodle-the/TerminatorPlusPlus/blob/main/TerminatorPlusPlus-API/src/main/java/net/bonushc/tplusplus/api/talking/BotChatDict.java))*
    - Also includes a client-side resource pack to make above-head messages prettier
- Each bot is unique, with randomized traits such as:
    - **Skill values** with stat point allocation *(offense, mobility, tools/weapons, armor, & constitution)*
    - **Aggressiveness** *(temperament; e.g. mellow, aggressive, fearful)*
    - **Fighting style** *(panache; e.g. pyromaniac, angler)*
    - **Attitude** *(chatting personality)*
- Natural bot spawning over time w/ difficulty scaling as players spend more time and get more gear
- Custom progression goals with invasion-based mini-bosses and a climactic five-wave player raid
- Endless behavior, messages, and secrets so the bots always feel alive
- Command interface to customize bot spawning, behavior, and more

*Note: bot entities & progression are not saved on server restart*

## Installation

### From Distribution
- Download the .jar from the [latest release](https://github.com/Noodle-the/TerminatorPlusPlus/releases/latest)
- Place into the `plugins/` folder of a 1.21.1 PaperMC server
- Launch the server and enable bot spawns with `/bot progression spawnScriptedFirst` or `/bot spawning natural enable`

### From Source
- Download the source from the [latest release](https://github.com/Noodle-the/TerminatorPlusPlus/releases/latest)
- In the main directory, use Gradle with `./gradlew build` & `./gradlew clean`
- Locate built .jar in `build/libs/`

## Gallery

Early on, the bots are mostly peaceful. They engage in conversation and do wacky things:
*![A bot making conversation with the player](assets/images/interrogation.png)*

The further along you get, the more aggressive and inventive the bots become:
*![Intense "PVP" action during the raid](assets/images/raid.png)*

Regardless of if you're around, the bots have a life of their own:
*![A bot digging its own path in the Nether](assets/images/nether.png)*

And of course, check out the actual series the plugin was made for:
*[![Bonus HC All Stars ~ Episode 5](https://img.youtube.com/vi/fRFRhw6Rtdc/0.jpg)](https://www.youtube.com/watch?v=fRFRhw6Rtdc)*

## Commands

Below is information on (most) of the commands the plugin adds. Sub-commands sorted (generally) in descending usefulness. `<angle brackets>` indicate a required argument and `[square brackets]` indicate an optional one.

- `/terminatorplusplus` or `/tplusplus`
    - *Lists plugin information*
    - `debuginfo`: uploads sparse debug info log
- `/bot` or `/npc`
    - *Main command tree for spawning/reading/writing bot info*
    - `reset`: kills all living bots
    - `create <name> <skillPoints> [temperament] [panache] [location]`: creates a bot at the given location with the given specifications
    - `createNearby <skillPoints> [radius=60] [temperament] [panache]`: spawns a bot in a more natural way, with a random name, within in an approximate radius around the player
    - `info <bot-name>`: displays all info of specified bot
    - `count [total|separate]`: counts and lists living bots, both loaded & unloaded
    - `progression`: subtree of commands related to difficulty/player progression
        - `spawnScriptedFirst`: spawns the first bot of the season which begins natural progression upon death
        - `giveHead <index>` (index in [1,4]): gives head item used for progression. Breaking these heads once placed initiates an invasion, and once all four are beaten placing the heads in a diamond facing out starts a player raid
        - `add <milestone>`: force a milestone to be passed. Milestones dictate bot spawning/difficulty and if progression events can occur
        - `remove <milestone>`: force a milestone to be revoked (allows repeating head invasion events)
        - `reset`: resets all progression milestones
        - `view` or `check`: view all milestones and resultant current natural spawning difficulty
    - `spawning`: subtree of commands related to the ways bots spawn through non-command methods
        - `natural`: the natural bots that spawn near player over time
            - `checkEnabled`: checks enable state of natural spawning
            - `enable`: enables natural spawning
            - `disable`: disables natural spawning
            - `pause`: pauses natural spawning
            - `resume`: resumes natural spawning
            - `rate [multiplier]`: gets/sets spawnrate multiplier (default is 1)
            - `addLevels <min-value> [max-value=min-value]`: adds value in range to nat spawning level pool for each players
            - `checkLevels`: lists nat spawning level values stored for each player
            - `checkTimer`: prints time since natural progression begun
        - `troupe`: large groups of bots that spawn over large intervals
            - `check`: checks time remaining until next troupe
            - `setTime <minutes>`: sets time until next troupe
            - `spawnNow`: spawns a troupe (equivalent to setMins 0)
            - `resetTimer`: resets the troupe timer back to its natural start
        - `raid`: the player raid that acts as the goal of progression
            - `check`: lists info about all active raids
            - `initiate`: starts a new raid at the current position
            - `reset`: preemptively ends all active raids
            - `fastforward`: skips warmup timer/bot spawning of all active raids
            - `glow`: apply the glow effect to all alive raid bots (if they somehow get lost)
            - `fakeSpawn <player>`: spawns a wave 5 bot identical to those spawned the season (for recreation shots)
    - `settings`: subtree of commands which edit plugin/bot behavior. Enter only a setting name to get its value
        - `debugverbosity [int]` (default 0): checks/updates level of debug logging/info given. 0 is none
        - `talkingBots [Disabled|Chat|AboveHead|Both]` (default Both): whether/in what way bots send messages
        - `coloredChat [boolean]` (default true): whether bot & player message contents in chat are colorful
        - `advancementMessagesRanged [boolean]` (default true): whether bot advancement notifications are range-limited like chat messages
        - `spectatorLocalChat [boolean]` (default false): whether spectator messages are only seen by other spectators
        - `addplayerlist [boolean]` (default false): adds newly spawned bots to the player list; allows the bots to be affected by selectors \@a and \@p but also includes them in the server's player cap
    - `skin`: subtree of commands to manage the cache of MC skins the bots use
        - `pull <username>` caches a skin from the Mojang servers and prints it in string format
        - `clearFull`: clears all entries in the skin cache
        - `clearNull`: clears only null entries in the skin cache
- `/botenvironment` or `/botenv`
    - *Edits some environment variables the bots use. Unedited from original plugin.*

## Credits

- Programming/Design: [Noodle](https://github.com/Noodle-the)
- Testing Help/"Ideas Guy": [Nappy3](https://www.youtube.com/channel/UCTQoeyv1Mn8q43z2HZrRjUg)
- Original Plugin: [Evan Yu](https://github.com/Badbird5907) & [HorseNuggets](https://github.com/horsenuggets)

All work on this plugin was done manually, by humans. These goofy bots are the only AI worth keeping around! The code is kind of a mess (re: the 5k line behemoth  [Bot.java](https://github.com/Noodle-the/TerminatorPlusPlus/blob/main/TerminatorPlusPlus-Plugin/src/main/java/net/bonushc/tplusplus/bot/Bot.java)) because of feature creep and since it's built off a (no offense) sometimes arcane and minimally documented base. Poke around anyway! I'm very proud of what I made here.

## License

This plugin shares its license with the Eclipse Public License 2.0 copyleft license of the original plugin. If I had the choice I'd make it public domain.
