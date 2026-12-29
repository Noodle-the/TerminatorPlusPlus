package net.bonushc.tplusplus.bot;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Pair;

import io.papermc.paper.potion.SuspiciousEffectEntry;
import io.papermc.paper.tag.EntityTags;
import net.bonushc.tplusplus.TerminatorPlusPlus;
import net.bonushc.tplusplus.api.BotManager;
import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.agent.Agent;
import net.bonushc.tplusplus.api.agent.legacyagent.EnumTargetGoal;
import net.bonushc.tplusplus.api.agent.legacyagent.LegacyEnts;
import net.bonushc.tplusplus.api.agent.legacyagent.LegacyMats;
import net.bonushc.tplusplus.api.agent.legacyagent.LegacyUtils;
import net.bonushc.tplusplus.api.event.BotDamageByPlayerEvent;
import net.bonushc.tplusplus.api.event.BotFallDamageEvent;
import net.bonushc.tplusplus.api.event.BotKilledByPlayerEvent;
import net.bonushc.tplusplus.api.extras.NamingHelper;
import net.bonushc.tplusplus.api.extras.NamingHelper.NamePair;
import net.bonushc.tplusplus.api.goals.*;
import net.bonushc.tplusplus.api.goals.Goal.EndGoal;
import net.bonushc.tplusplus.api.talking.BotChatConversationInfo;
import net.bonushc.tplusplus.api.talking.BotChatDict;
import net.bonushc.tplusplus.api.talking.BotChatPrompt;
import net.bonushc.tplusplus.api.talking.BotChatPrompt.BotChatMessageTopic;
import net.bonushc.tplusplus.api.talking.BotChatPrompt.BotChatPersonality;
import net.bonushc.tplusplus.api.utils.*;
import net.bonushc.tplusplus.api.utils.WorldUtils.SearchBlockMode;
import net.bonushc.tplusplus.bot.stats.*;
import net.bonushc.tplusplus.botspawning.NaturalBotSpawner;
import net.bonushc.tplusplus.nms.MockConnection;
import net.bonushc.tplusplus.utils.NMSUtils;
// import net.kyori.adventure.text.Component;
// import net.kyori.adventure.text.format.NamedTextColor;
// import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.util.HSVLike;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.bukkit.*;
import org.bukkit.World.Environment;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftArmorStand;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Egg;
import org.bukkit.entity.EnderPearl;
//import org.bukkit.entity.Damageable; // conflicts all around!! I hate it here!!!!
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Slime;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.Trident;
import org.bukkit.entity.WindCharge;
import org.bukkit.entity.AbstractArrow.PickupStatus;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CrossbowMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.MusicInstrumentMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.inventory.meta.WritableBookMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;
import java.util.logging.Level;

import javax.annotation.Nonnull;

import static java.util.Map.entry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

import org.bukkit.entity.Firework;
import org.bukkit.entity.HumanEntity;

public class Bot extends ServerPlayer implements Terminator {
    
    private final TerminatorPlusPlus plugin;
    private final BukkitScheduler scheduler;
    private final Agent agent;
    private String identifyingName;
    public ItemStack defaultItem;
    private boolean shield;
    private boolean blocking;
    private boolean blockUse;
    private Vector velocity;
    private Vector oldVelocity;
    private int groundTicks;
    private int jumpTicks;
    private int noFallTicks;
    private int attackTicks;
    private int rangedAttackTicks;
    private int nonRangedAltAttackTicks;
    private int blockTicks;
    private int fallClutchTicks;
    private int extinguishTicks;
    private int safeTicks;
    private List<Block> standingOn = new ArrayList<>();
    private UUID targetPlayer = null;
    private UUID lastTickTarget = null;
    private boolean inPlayerList;

    // For tracking stats
    private int aliveTicks;
    private int kills;
    private static final int RECENT_MOVEMENTS_STORED = 15;
    private Location oldLocation;
    private List<Double> mostRecentMovements;
    private static final int LOD_MAX_LEVEL = 3;
    private static final int LOD_ALWAYS_CLUTCH_LEVEL = 2;
    private static final int LOD_ALWAYS_EXTINGUISH_LEVEL = 1;
    private static final int LOD_ALWAYS_PLACE_BLOCK_LEVEL = 1;
    private static final int LOD_DELETE_YOURSELF_TICKS_MIN = 6_600; // 5.5 minutes
    private static final int LOD_DELETE_YOURSELF_TICKS_MAX = 9_600; // 8 minutes
    private static final double LOD_LEVEL_DISTANCE = 18.0;
    private static final double LOD_DELETE_SELF_RESPAWN_CHANCE = 0.66667;
    private final int LODDeleteYourselfTicks;
    private int LOD;
    private int lowestLODTicks;

    // "ghost-bot" correction
    private static final int POSITION_UPDATE_INTERVAL = 20 * 45;
    
    // Bot stats & other personalization stuff
    private boolean isScriptedFirstBot;
    private boolean extraDigPrevention;
    /** entity bot initially spawned around (may be null) */
    private UUID spawnedOnUUID;
    private Temperment temperment;
    private static final Map<Temperment, Integer> tempermentCosts = Map.ofEntries(
        entry(Temperment.Normal, 0),
        entry(Temperment.Aggressive, 4),
        entry(Temperment.Mellow, -3),
        entry(Temperment.Fearful, -5)
    );
    private Panache panache;
    private static final Map<Panache, Integer> panacheCosts = Map.ofEntries(
        entry(Panache.Normal, 0),
        entry(Panache.Pyromaniac, 4),
        entry(Panache.Ranger, 2),
        entry(Panache.Angler, 2),
        entry(Panache.Alchemist, 4),
        entry(Panache.Summoner, 3)
    );
    private PanacheExtra panacheExtra;
    private int usedSkillPoints;
    private int origAvailableSkillPoints;
    private final StatArmor statArmor;
    private final StatConstitution statConstitution;
    private final StatMobility statMobility;
    private final StatOffense statOffense;
    private final StatToolsAndWeapons statToolsAndWeapons;
    public static class StatSpecification {
        public final int minArmor;
        public final int minConstitution;
        public final int minMobility;
        public final int minOffense;
        public final int minToolsAndWeapons;
        public final int maxArmor;
        public final int maxConstitution;
        public final int maxMobility;
        public final int maxOffense;
        public final int maxToolsAndWeapons;
        public final ItemStack overrideHelmet;
        public final ItemStack overrideChestplate;
        public final ItemStack overrideLeggings;
        public final ItemStack overrideBoots;
        public final ItemStack overrideSword;
        public final ItemStack overridePick;
        public final ItemStack overrideAxe;
        public final ItemStack overrideShovel;
        public final ItemStack overrideHoe;
        public final boolean canArmorDownGradeForBuffs;
        public StatSpecification(int minArmor, int minConstitution,
            int minMobility, int minOffense, int minToolsAndWeapons)
        {
            this(minArmor, minConstitution,
                minMobility, minOffense, minToolsAndWeapons,
                -1, -1, -1, -1, -1, true);
        }
        public StatSpecification(int minArmor, int minConstitution,
            int minMobility, int minOffense, int minToolsAndWeapons,
            boolean canArmorDownGradeForBuffs)
        {
            this(minArmor, minConstitution,
                minMobility, minOffense, minToolsAndWeapons,
                -1, -1, -1, -1, -1, canArmorDownGradeForBuffs);
        }
        public StatSpecification(int minArmor, int minConstitution,
            int minMobility, int minOffense, int minToolsAndWeapons,
            int maxArmor, int maxConstitution,
            int maxMobility, int maxOffense, int maxToolsAndWeapons)
        {
            this(minArmor, minConstitution,
                minMobility, minOffense, minToolsAndWeapons,
                maxArmor, maxConstitution, maxMobility,
                maxOffense, maxToolsAndWeapons,
                null, null, null, null, null,
                null, null, null, null, true);
        }
        public StatSpecification(int minArmor, int minConstitution,
            int minMobility, int minOffense, int minToolsAndWeapons,
            int maxArmor, int maxConstitution,
            int maxMobility, int maxOffense, int maxToolsAndWeapons,
            boolean canArmorDownGradeForBuffs)
        {
            this(minArmor, minConstitution,
                minMobility, minOffense, minToolsAndWeapons,
                maxArmor, maxConstitution, maxMobility,
                maxOffense, maxToolsAndWeapons,
                null, null, null, null, null,
                null, null, null, null,
                canArmorDownGradeForBuffs);
        }
        public StatSpecification(int minArmor, int minConstitution,
            int minMobility, int minOffense, int minToolsAndWeapons,
            int maxArmor, int maxConstitution,
            int maxMobility, int maxOffense, int maxToolsAndWeapons,
            ItemStack overrideHelmet, ItemStack overrideChestplate,
            ItemStack overrideLeggings, ItemStack overrideBoots,
            ItemStack overrideSword, ItemStack overridePick,
            ItemStack overrideAxe, ItemStack overrideShovel,
            ItemStack overrideHoe)
        {
            this(minArmor, minConstitution,
                minMobility, minOffense, minToolsAndWeapons,
                maxArmor, maxConstitution, maxMobility,
                maxOffense, maxToolsAndWeapons,
                overrideHelmet, overrideChestplate,
                overrideLeggings, overrideBoots,
                overrideSword, overridePick,
                overrideAxe, overrideShovel,
                overrideHoe, true);
        }
        public StatSpecification(int minArmor, int minConstitution,
            int minMobility, int minOffense, int minToolsAndWeapons,
            int maxArmor, int maxConstitution,
            int maxMobility, int maxOffense, int maxToolsAndWeapons,
            ItemStack overrideHelmet, ItemStack overrideChestplate,
            ItemStack overrideLeggings, ItemStack overrideBoots,
            ItemStack overrideSword, ItemStack overridePick,
            ItemStack overrideAxe, ItemStack overrideShovel,
            ItemStack overrideHoe, boolean canArmorDownGradeForBuffs)
        {
            this.minArmor = minArmor;
            this.minConstitution = minConstitution;
            this.minMobility = minMobility;
            this.minOffense = minOffense;
            this.minToolsAndWeapons = minToolsAndWeapons;
            this.maxArmor = maxArmor;
            this.maxConstitution = maxConstitution;
            this.maxMobility = maxMobility;
            this.maxOffense = maxOffense;
            this.maxToolsAndWeapons = maxToolsAndWeapons;
            this.overrideHelmet = overrideHelmet;
            this.overrideChestplate = overrideChestplate;
            this.overrideLeggings = overrideLeggings;
            this.overrideBoots = overrideBoots;
            this.overrideSword = overrideSword;
            this.overridePick = overridePick;
            this.overrideAxe = overrideAxe;
            this.overrideShovel = overrideShovel;
            this.overrideHoe = overrideHoe;
            this.canArmorDownGradeForBuffs = canArmorDownGradeForBuffs;
        }
        public int minSum() {
            return minArmor + minConstitution +
                minMobility + minOffense + minToolsAndWeapons;
        }
        public boolean atMax(BotStat stat) {
            if (stat instanceof StatArmor a)
                return atMax(a, maxArmor);
            if (stat instanceof StatConstitution c)
                return atMax(c, maxConstitution);
            if (stat instanceof StatMobility m)
                return atMax(m, maxMobility);
            if (stat instanceof StatOffense o)
                return atMax(o, maxOffense);
            if (stat instanceof StatToolsAndWeapons t)
                return atMax(t, maxToolsAndWeapons);
            return false;
        }
        private boolean atMax(BotStat stat, int max) {
            if (max < 0) return false;
            return stat.getLevel() >= max;
        }
    }
    private Goal goal;
    private int boredomTicks;

    // Chat
    /** Min interval it can attempt to make conversation */
    private static final int CHAT_CONVERSATIONAL_START_DELAY = 250;
    private static final double CHAT_CONVERSATION_START_CHANCE_BASE = 0.15; // this will probably happen a lot so it can't be too high
    private static final double CHAT_CONVERSATION_START_CHANCE_FOLLOWING = 0.225;
    private static final double CHAT_CONVERSATION_START_CHANCE_SCRIPTED_FIRST = 0.7;
    /** BYPASSES NORMAL TALKATIVENESS CHECK */
    private static final double CHAT_CONVERSATION_BOT_CONTINUE_CHANCE = 0.35;
    /** On top of the starting message */
    private static final int CHAT_CONVERSATION_BOT_MAX_DEPTH = 3;
    private static final double CHAT_CONVERSATION_PLAYER_CONTINUE_CHANCE = 0.06;
    /** BYPASSES NORMAL TALKATIVENESS CHECK */
    private static final double CHAT_CONVERSATION_PLAYER_CONTINUE_CHANCE_MENTIONED = 0.5;
    private static final int CHAT_CONVERSATIONAL_INTERVAL_BOT_MIN = 45;
    private static final int CHAT_CONVERSATIONAL_INTERVAL_BOT_MAX = 120;
    private static final int CHAT_CONVERSATIONAL_INTERVAL_PLAYER_MIN = 20; // these are shorter because you don't need time to read your own message
    private static final int CHAT_CONVERSATIONAL_INTERVAL_PLAYER_MAX = 85;
    private static final long CHAT_CONVERSATION_MIN_RESPONSE_SEPARATION_MS = 5 * 1_000;
    private BotChatPersonality chatPersonality;
    private double talkativeness;
    private TextColor chatMessageColor;
    private float panicChatProportionOfHeath;
    private long timeLastSentPanicText;
    private long timeLastSentPlayerResponse;
    /** only updated for real players, not bots */
    private UUID lastConversedPlayer;

    // Potion/food stuff
    private PotionEffect currentDrinkingPotion;
    private static final int POTION_DRINK_TICKS = 28;
    private static final int FOOD_EAT_TICKS = 28;
    private ItemStack consumptionItem;
    private int consumptionTicks;
    private int nonVitalPotionTicks;

    // Cached values
    private static final double REUSE_BUILDING_BLOCK_CHANCE = 0.8;
    private Material desiredRepeatBuildingBlock;
    private int attacksBlockedByShieldCount;
    private static final int FLEEING_TURN_TO_FIGHTING_TICKS_BEFORE_FLEEING_AGAIN = 275;
    private int fleeingLastFoughtBackTime;
    private int fleeingHitsTaken;
    private double fleeingDamageTaken;
    private int pearlTicks;

    // Tools
    private static final int AXE_USAGE_RECALC_DELAY = 32;
    private boolean currentlyWantsToUseAxe;
    private ItemStack sword;
    private ItemStack pickaxe;
    private ItemStack axe;
    private ItemStack shovel;
    private ItemStack hoe;
    private BotProjectileData currProjAttack;
    // Armor
    // no values to store! just always on its person.

    // Debug stuff
    private CraftArmorStand debugArmorStand;

    private Bot(MinecraftServer minecraftServer, ServerLevel worldServer, GameProfile profile, TextColor color, boolean addToPlayerList) {
        super(minecraftServer, worldServer, profile, ClientInformation.createDefault());

        Random rand = new Random();

        this.plugin = TerminatorPlusPlus.getInstance();
        this.scheduler = Bukkit.getScheduler();
        this.agent = plugin.getManager().getAgent();
        this.defaultItem = new ItemStack(Material.AIR);
        this.velocity = new Vector(0, 0, 0);
        this.oldVelocity = velocity.clone();
        this.noFallTicks = 60;
        this.attackTicks = 0;
        this.rangedAttackTicks = 20;
        this.nonRangedAltAttackTicks = 20;
        this.blockTicks = 0;
        this.fallClutchTicks = 0;
        this.extinguishTicks = 0;
        this.jumpTicks = 0;
        this.safeTicks = 0;
        this.attacksBlockedByShieldCount = 0;
        this.fleeingLastFoughtBackTime = -10_000;
        this.fleeingHitsTaken = 0;
        this.fleeingDamageTaken = 0.0;
        this.isScriptedFirstBot = false;
        this.extraDigPrevention = false;
        this.spawnedOnUUID = null;
        this.setBotTempermentOrRandomize(Temperment.Normal, 0);
        this.setBotPanacheOrRandomize(Panache.Normal, 0);
        this.talkativeness = rand.nextDouble() * (TALKATIVENESS_MAX - TALKATIVENESS_MIN) + TALKATIVENESS_MIN;
        this.chatMessageColor = color;
        this.panicChatProportionOfHeath = rand.nextFloat(0.15f, 0.45f);
        this.timeLastSentPanicText = -200_000;
        this.timeLastSentPlayerResponse = -200_000;
        this.usedSkillPoints = 0;
        this.origAvailableSkillPoints = 0;
        this.statArmor = new StatArmor();
        this.statConstitution = new StatConstitution();
        this.statMobility = new StatMobility();
        this.statOffense = new StatOffense();
        this.statToolsAndWeapons = new StatToolsAndWeapons();
        this.currentDrinkingPotion = null;
        this.consumptionItem = null;
        this.consumptionTicks = 0;
        this.pearlTicks = rand.nextInt(0, 300);
        this.currProjAttack = null;
        this.nonVitalPotionTicks = 0;
        this.boredomTicks = 0;
        this.LOD = LOD_MAX_LEVEL;
        this.LODDeleteYourselfTicks = rand.nextInt(LOD_DELETE_YOURSELF_TICKS_MIN, LOD_DELETE_YOURSELF_TICKS_MAX);
        this.currentlyWantsToUseAxe = false;
        this.desiredRepeatBuildingBlock = null;
        this.oldLocation = null;
        this.mostRecentMovements = new ArrayList<Double>(RECENT_MOVEMENTS_STORED + 1);
        if (addToPlayerList) {
            minecraftServer.getPlayerList().getPlayers().add(this);
            inPlayerList = true;
        }

        //this.entityData.set(new EntityDataAccessor<>(16, EntityDataSerializers.BYTE), (byte) 0xFF);
    }

    public static Bot createBot(Location loc, NamePair names) {
        return createBot(loc, names, 0, null, null, null);
    }

    public static Bot createBot(Location loc, NamePair names, int skillPoints, Temperment temperment, Panache panache) {
        return createBot(loc, names, skillPoints, temperment, panache, null);
    }

    public static Bot createBot(Location loc, NamePair names, int skillPoints, Temperment temperment, Panache panache, StatSpecification statSpecs) {
        MinecraftServer nmsServer = ((CraftServer) Bukkit.getServer()).getServer();
        ServerLevel nmsWorld = ((CraftWorld) Objects.requireNonNull(loc.getWorld())).getHandle();

        UUID uuid = BotUtils.randomSteveUUID();

        // trim name & make it legal, just in case
        names.setDisplayName(ChatUtils.makeUsernameLegal(names.getDisplayName()));
        String identifyingName = names.getSkinName() == null ? names.getDisplayName() : names.getSkinName();
        TextColor color = ColorUtils.getTextColorFromUsername(identifyingName);
        CustomGameProfile profile = new CustomGameProfile(uuid, names.getDisplayName(), names.getOrGenerateTextures());

        boolean addPlayerList = TerminatorPlusPlus.getInstance().getManager().addToPlayerList();

        Bot bot = new Bot(nmsServer, nmsWorld, profile, color, addPlayerList);

        bot.connection = new ServerGamePacketListenerImpl(nmsServer, new MockConnection(), bot, CommonListenerCookie.createInitial(bot.getGameProfile(), false));

        // Make it remember its skin's name
        bot.identifyingName = identifyingName;

        // Set the personality
        bot.setBotTempermentOrRandomize(temperment, skillPoints);
        bot.setBotPanacheOrRandomize(panache, skillPoints);
        // Give more/less skill points based on personality
        if (skillPoints >= 0) {
            if (tempermentCosts.containsKey(bot.temperment))
                skillPoints -= tempermentCosts.get(bot.temperment);
            else
                TerminatorPlusPlus.log(Level.WARNING, "WARNING: no temperment cost tied to value \"" + bot.temperment.name()
                    + "\". There are likely other present bugs because of this");
            if (panacheCosts.containsKey(bot.panache))
                skillPoints -= panacheCosts.get(bot.panache);
            else
                TerminatorPlusPlus.log(Level.WARNING, "WARNING: no panache cost tied to value \"" + bot.panache.name()
                    + "\". There are likely other present bugs because of this");
            skillPoints = Math.max(0, skillPoints);
        }

        // ALLOCATE SKILL POINTS
        int pointsLeft = Math.max(0, skillPoints);
        if (statSpecs != null) {
            bot.statArmor.setLevel(statSpecs.minArmor);
            bot.statArmor.setOverrideHelmet(statSpecs.overrideHelmet);
            bot.statArmor.setOverrideChestplate(statSpecs.overrideChestplate);
            bot.statArmor.setOverrideLeggings(statSpecs.overrideLeggings);
            bot.statArmor.setOverrideBoots(statSpecs.overrideBoots);
            bot.statArmor.setCanDowngradeForBuffs(statSpecs.canArmorDownGradeForBuffs);
            bot.statConstitution.setLevel(statSpecs.minConstitution);
            bot.statMobility.setLevel(statSpecs.minMobility);
            bot.statOffense.setLevel(statSpecs.minOffense);
            bot.statToolsAndWeapons.setLevel(statSpecs.minToolsAndWeapons);
            bot.statToolsAndWeapons.setOverrideSword(statSpecs.overrideSword);
            bot.statToolsAndWeapons.setOverridePick(statSpecs.overridePick);
            bot.statToolsAndWeapons.setOverrideAxe(statSpecs.overrideAxe);
            bot.statToolsAndWeapons.setOverrideShovel(statSpecs.overrideShovel);
            bot.statToolsAndWeapons.setOverrideHoe(statSpecs.overrideHoe);
            pointsLeft -= statSpecs.minSum();
            pointsLeft = Math.max(0, pointsLeft);
        }
        bot.origAvailableSkillPoints = pointsLeft;
        WeightedList<BotStat> statPool = new WeightedList<BotStat>();
        statPool.addValue(bot.statArmor, bot.statArmor.getWeight());
        statPool.addValue(bot.statConstitution, bot.statConstitution.getWeight());
        statPool.addValue(bot.statMobility, bot.statMobility.getWeight());
        statPool.addValue(bot.statOffense, bot.statOffense.getWeight());
        statPool.addValue(bot.statToolsAndWeapons, bot.statToolsAndWeapons.getWeight());
        int i, origWeight; BotStat selected;
        while (pointsLeft > 0 && !statPool.isEmpty()) {
            i = statPool.getRandomI();
            selected = statPool.get(i);

            // TerminatorPlusPlus.log(Level.INFO, "++ considering \"" + statPool.get(i).getClass().getName()
            //     + "\", level: " + statPool.get(i).getLevel() + "/" + statPool.get(i).getMaxLevel());
            
            // Don't increment it if it's max level (in fact, remove it entirely)
            // Also do that if it's a stat we don't want to increase (based on personality)
            if (selected.isMaxLevel() ||
                (statSpecs != null && statSpecs.atMax(selected)) ||
                (bot.isBotOfPanacheExtra(PanacheExtra.Invisible) && selected instanceof StatArmor))
            {
                statPool.removeAt(i);
                continue;
            }
            // Otherwise, just increment it. And that's it, really
            // String s = "Iteration completed. Weights: Armor: " + bot.statArmor.getWeight()
            //     + ", Con: " + bot.statConstitution.getWeight()
            //     + ", Mobility: " + bot.statMobility.getWeight()
            //     + ", Offense: " + bot.statOffense.getWeight()
            //     + ", Tools: " + bot.statToolsAndWeapons.getWeight();
            // TerminatorPlusPlus.log(Level.INFO, s);
            origWeight = selected.getWeight();
            selected.incrementLevel();
            statPool.changeWeight(selected, origWeight, selected.getWeight());
            pointsLeft--;
        }
        bot.usedSkillPoints += skillPoints - pointsLeft;
        StringBuilder sb = new StringBuilder();
        sb.append("\nLEVELS FOR \"").append(bot.displayName).append("\" (skill points allocated: ").append(bot.usedSkillPoints).append("):").append('\n');
        sb.append("- Armor: ").append(bot.statArmor.getLevel()).append("/").append(bot.statArmor.getMaxLevel()).append('\n');
        sb.append("- Constitution: ").append(bot.statConstitution.getLevel()).append("/").append(bot.statConstitution.getMaxLevel()).append('\n');
        sb.append("- Mobility: ").append(bot.statMobility.getLevel()).append("/").append(bot.statMobility.getMaxLevel()).append('\n');
        sb.append("- Offense: ").append(bot.statOffense.getLevel()).append("/").append(bot.statOffense.getMaxLevel()).append('\n');
        sb.append("- Tools/Weapons: ").append(bot.statToolsAndWeapons.getLevel()).append("/").append(bot.statToolsAndWeapons.getMaxLevel());
        TerminatorPlusPlus.log(Level.INFO, sb.toString());

        // Does some debug stuff maybe
        bot.updateDebugVerbosity(TerminatorPlusPlus.getDebugVerbosity());

        bot.setPos(loc.getX(), loc.getY(), loc.getZ());
        bot.setRot(loc.getYaw(), loc.getPitch());
        bot.getBukkitEntity().setNoDamageTicks(0);
        if (addPlayerList) {
            Bukkit.getOnlinePlayers().forEach(p -> {
                if (!PlayerUtils.isBot(p))
                    ((CraftPlayer) p).getHandle().connection.send(
                        ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(bot)));
            });
            nmsWorld.addNewPlayer(bot);
        } else {
            Bukkit.getOnlinePlayers().forEach(p -> {
                if (!PlayerUtils.isBot(p))
                    ((CraftPlayer) p).getHandle().connection.send(
                        new ClientboundPlayerInfoUpdatePacket(
                            ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, bot));
            });
            nmsWorld.addFreshEntity(bot);
        }
        bot.renderAll();

        // Initialize items & such
        // (only if not enforced to be boring with negative skill point value)
        if (skillPoints >= 0) {
            bot.statArmor.generateArmor(bot, bot.isBotOfPanacheExtra(PanacheExtra.Invisible));
            bot.statToolsAndWeapons.generateToolsAndWeapons(bot);
        }

        // Reset some attack delays and such
        bot.rangedAttackTicks = (int)Math.ceil(bot.getRangedAttackDelay() * 0.65);
        bot.nonRangedAltAttackTicks = (int)Math.ceil(bot.getNonRangedAltAttackDelay() * 0.75);
        // Reset pearl delay given new info (don't want to always do it too soon)
        bot.setPearlDelay(skillPoints < 0 ? 500.0 : 1.0 + Math.random() * 1.5);

        TerminatorPlusPlus.getInstance().getManager().add(bot);

        return bot;
    }

    @Override
    public String getBotName() {
        return displayName;
    }

    @Override
    public String getBotIdentifyingName() {
        return identifyingName;
    }

    @Override
    public boolean isScriptedFirstBot() {
        return isScriptedFirstBot;
    }
    @Override
    public void setScriptedFirstBot(boolean val) {
        this.isScriptedFirstBot = val;
    }
    @Override
    public void setExtraDigPrevention(boolean val) {
        this.extraDigPrevention = val;
    }
    @Override
    public void setSpawnedOnEntity(UUID uuid) {
        this.spawnedOnUUID = uuid;
    }
    @Override
    public void despawnNaturally(DespawnCause cause) {
        // paddy lives it though
        if (this.isScriptedFirstBot)
            return;

        String extraDebugInfo = "";

        // Check if it can & should replace this bot with another
        var spawnOn = 
            this.spawnedOnUUID == null ? null
            : Math.random() < LOD_DELETE_SELF_RESPAWN_CHANCE
                ? Bukkit.getEntity(this.spawnedOnUUID)
            : null;
        // Don't do it if the player went in creative/spec though
        if (spawnOn != null && spawnOn instanceof Player p && PlayerUtils.isInvincible(p.getGameMode()))
            spawnOn = null;

        if (spawnOn != null) {
            // (technically abusable if player logs out right when it despawns, but
            //  I doubt anybody will be meta-gaming that hard.)
            // (also if it ran out of time,
            //      don't give it the player/entity info so this one will despawn for real,
            //      but unloaded ones should keep respawning because YOU CAN'T OUTRUN THEM!
            //      (though it will make them a LOT more dense with a low simulation distance...))
            plugin.getManager().getNatBotSpawner().spawnBotNaturallyOnLoc(
                spawnOn.getLocation(), this.origAvailableSkillPoints,
                cause.equals(DespawnCause.TimedOut) ? null : this.spawnedOnUUID,
                this.temperment, this.panache);
            extraDebugInfo = " in turn, spawning similar bot on same player \""
                + spawnOn.getName() + "\".";
        }

        switch (cause) {
            case TimedOut -> {
                TerminatorPlusPlus.log(Level.INFO, "Bot \"" + this.displayName +
                    "\" deleting itself because it hasn't near by a player in a long time ("
                    + String.format("%.2f", (this.lowestLODTicks / 20.0 / 60.0)) + " minutes)"
                    + extraDebugInfo);
            }
            case Unloaded -> {
                TerminatorPlusPlus.log(Level.INFO, "Bot \"" + this.displayName +
                    "\" deleting itself because it has been unloaded"
                    + extraDebugInfo);
            }
        }

        this.removeBot();
    }

    @Override
    public int getEntityId() {
        return getId();
    }

    private void renderAll() {
        Packet<?>[] packets = getRenderPacketsNoInfo();
        this.entityData.set(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE), (byte) 0x7F);
        Bukkit.getOnlinePlayers().forEach(p -> {
            if (!PlayerUtils.isBot(p))
                renderNoInfo(((CraftPlayer) p).getHandle().connection, packets, false);
        });
    }

    private void render(ServerGamePacketListenerImpl connection, Packet<?>[] packets, boolean login) {
        int i = 0;
        connection.send(packets[i++]);
        // (removed second send here because actual packet was entirely redundant. we love it folks!)
        connection.send(packets[i++]);

        if (login) {
            final int delayedI = i++;
            scheduler.runTaskLater(plugin, () -> connection.send(packets[delayedI]), 10);
        } else {
            connection.send(packets[i++]);
        }
    }

    private void renderNoInfo(ServerGamePacketListenerImpl connection, Packet<?>[] packets, boolean login) {
        int i = 0;
        connection.send(packets[i++]);
        connection.send(packets[i++]);

        if (login) {
            final int delayedI = i++;
            scheduler.runTaskLater(plugin, () -> connection.send(packets[delayedI]), 10);
        } else {
            connection.send(packets[i++]);
        }
    }

    public void render(ServerGamePacketListenerImpl connection, boolean login) {
        // this was bugged in the original code and always threw an error. Oh joy joy! I love open source code!
        render(connection, getRenderPackets(), login);
    }

    @Override
    public void renderBot(Object packetListener, boolean login) {
        if (!(packetListener instanceof ServerGamePacketListenerImpl))
            throw new IllegalArgumentException("packetListener must be a instance of ServerGamePacketListenerImpl");
        render((ServerGamePacketListenerImpl) packetListener, login);
    }

    private Packet<?>[] getRenderPackets() {
        return new Packet[]{
                new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, this),
                //new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, this),
                // ^ repeat line for no reason??? what is with this code...
                new ClientboundSetEntityDataPacket(this.getId(), NMSUtils.getEntityData(this.entityData)),
                new ClientboundRotateHeadPacket(this, (byte) ((this.yHeadRot * 256f) / 360f))
        };
    }

    private Packet<?>[] getRenderPacketsNoInfo() {
        return new Packet[]{
                new ClientboundAddEntityPacket(this.getId(), this.getUUID(), this.getX(), this.getY(), this.getZ(), this.getXRot(), this.getYRot(), this.getType(), 0, this.getDeltaMovement(), this.getYHeadRot()),
                //new ClientboundSetEntityDataPacket(this.getId(), this.entityData, true),
                new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, this),
                new ClientboundSetEntityDataPacket(this.getId(), this.entityData.packDirty()),
                new ClientboundRotateHeadPacket(this, (byte) ((this.yHeadRot * 256f) / 360f))
        };
    }

    @Override
    public void setDefaultItem(ItemStack item) {
        this.defaultItem = item;
    }

    @Override
    public Vector getVelocity() {
        return velocity.clone();
    }

    @Override
    public void setVelocity(Vector vector) {
        this.velocity = vector;
    }

    @Override
    public void addVelocity(Vector vector) { // This can cause lag? (maybe i fixed it with the new static method)
        if (MathUtils.isNotFinite(vector)) { // ^^^ ???                                        ^^^ ???
            velocity = vector;
            return;
        }

        velocity.add(vector);
    }

    @Override
    public int getAliveTicks() {
        return aliveTicks;
    }

    @Override
    public int getNoFallTicks() {
        return noFallTicks;
    }

    @Override
    public boolean tickDelay(int i) {
        return aliveTicks % i == 0;
    }

    @Override
    public int tickOffset(int i) {
        return aliveTicks % i;
    }

    private void sendPacket(Packet<?> packet) {
        Bukkit.getOnlinePlayers().forEach(p -> {
            if (!PlayerUtils.isBot(p))
                ((CraftPlayer) p).getHandle().connection.send(packet);
        });
    }

    private void sendPacketDistanced(Packet<?> packet, double minDist) {
        Location loc = this.getLocation();
        Bukkit.getOnlinePlayers().forEach(p -> {
            if (!PlayerUtils.isBot(p) && WorldUtils.realDistance(loc, p.getLocation()) >= minDist)
                ((CraftPlayer) p).getHandle().connection.send(packet);
        });
    }

    @Override
    public boolean isBotAlive() {
        return isAlive();
    }

    @Override
    public float getBotHealth() {
        return getHealth();
    }

    @Override
    public float getBotMaxHealth() {
        return getMaxHealth();
    }

    @Override
    public void tick() {
        loadChunks();

        // Recalculate if it wants to use the axe
        if (this.tickDelay(AXE_USAGE_RECALC_DELAY)) {
            currentlyWantsToUseAxe = 
                Math.random()
                < statOffense.getAxeChanceAsBaseWeapon();
        }

        super.tick();

        if (!isAlive()) return;

        aliveTicks++;

        if (jumpTicks > 0) --jumpTicks;
        if (noFallTicks > 0) --noFallTicks;
        if (attackTicks > 0) --attackTicks;
        if (rangedAttackTicks > 0) --rangedAttackTicks;
        if (nonRangedAltAttackTicks > 0) --nonRangedAltAttackTicks;
        if (blockTicks > 0) --blockTicks;
        if (fallClutchTicks > 0) --fallClutchTicks;
        if (extinguishTicks > 0) --extinguishTicks;
        if (nonVitalPotionTicks > 0) --nonVitalPotionTicks;
        if (boredomTicks > 0) --boredomTicks;
        if (pearlTicks > 0) --pearlTicks;
        if (this.tickDelay(75) && attacksBlockedByShieldCount > 0)
            --attacksBlockedByShieldCount;
        // safety timer counts up! and doesn't have a cap! and that's fine as long as the server
        // doesn't run for ~2.405 years. But if that happens there's much bigger problems to be worrying about
        // (3.405 actually. I accounted for the sign bit but wrote it wrong anyway)
        ++safeTicks;

        // Check for level of detail stuff
        // First, update level of detail every once in a while
        if (this.tickDelay(60)) {
            int min = LOD_MAX_LEVEL;
            Location botLoc = this.getLocation(), playerLoc;
            int currLOD;
            for (var player : Bukkit.getOnlinePlayers()) {
                // there are some gameplay changes made based on LOD, and it feels wrong to have
                // spectators able to influence the behavior/proficiency of enemies...
                if (player == null || PlayerUtils.isBot(player) || PlayerUtils.isInvincible(player.getGameMode()))
                    continue;
                playerLoc = player.getLocation();
                if (!playerLoc.getWorld().getEnvironment().equals(botLoc.getWorld().getEnvironment()))
                    continue;
                currLOD = (int)(WorldUtils.realDistance(playerLoc, botLoc) / LOD_LEVEL_DISTANCE);
                if (currLOD < min)
                    min = currLOD;
            }
            this.LOD = LOD_MAX_LEVEL - min;
            if (this.LOD > 0)
                this.lowestLODTicks = 0;
        }
        // Just delete yourself if you've been low LOD for too long (and you're not plot important)
        if (this.LOD == 0)
            ++this.lowestLODTicks;
        if (!this.isScriptedFirstBot
            && this.lowestLODTicks >= LODDeleteYourselfTicks
            // vvv this search isn't exactly O(1), but it's probably like never gonna run more than once per bot.
            && !plugin.getManager().getNatBotSpawner()
                .isBotOfAnyRaid(this.getBukkitEntity().getUniqueId()))
            this.despawnNaturally(DespawnCause.TimedOut);

        // Update some debug info in the name if it has to
        if (TerminatorPlusPlus.isDebugVerbosity(1))
            setDebugInfoAsName();

        if (checkGround()) {
            if (groundTicks < 5) groundTicks++;
        } else {
            groundTicks = 0;
        }

        updateLocation();

        if (!isAlive()) return;

        float health = getHealth();
        float maxHealth = getMaxHealth();
        float regenAmount = 0.0f;
        // Basic regen
        regenAmount += statConstitution.getBaseRegenPerTick((float)this.getLODFactor());
        // Extra out of combat regen
        regenAmount += statConstitution.getOutOfCombatRegenPerTick(this.safeTicks);
        float amount;

        amount = Math.min(health + regenAmount, maxHealth);

        setHealth(amount);

        fallDamageCheck();

        oldVelocity = velocity.clone();


        // Do projectile logic if it's trying to do that
        if (this.currProjAttack != null)
            if (this.currProjAttack.tickAndMaybeFire())
                this.currProjAttack = null;
        
        // Maybe try to start consuming something
        if (consumptionTicks == 0 && !this.areHandsOccupied()) {
            if (isBotOfPanache(Panache.Alchemist)
                && this.nonVitalPotionTicks == 0
                && Math.random() < this.statConstitution.getNonVitalPotionChance())
            {
                var botEntity = this.getBukkitEntity();
                double r;
                PotionType type = null;
                double delayFactor = 1.0;
                if (this.isBotOfPanacheExtra(PanacheExtra.Invisible)
                    && !botEntity.hasPotionEffect(PotionEffectType.INVISIBILITY))
                {
                    type = PotionType.LONG_INVISIBILITY;
                    delayFactor = 0.65;   
                }
                // Occasionally chance to choose one based on its current situation
                if (type == null) {
                    r = Math.random();
                    // In combat
                    if (isGoalToAttackEntity()) {
                        // strength
                        if (r < 0.35 && !botEntity.hasPotionEffect(PotionEffectType.STRENGTH))
                            type = PotionType.STRENGTH;
                    }
                    // Not in combat
                    else {
                        // (very rare) invis
                        if (r < 0.02 && !botEntity.hasPotionEffect(PotionEffectType.INVISIBILITY)
                            && !plugin.getManager().getNatBotSpawner()
                                .isBotOfAnyRaid(botEntity.getUniqueId()))
                            type = PotionType.INVISIBILITY;
                        // (uncommon) slow falling
                        else if (r < 0.11 && !botEntity.hasPotionEffect(PotionEffectType.SLOW_FALLING))
                            type = PotionType.SLOW_FALLING;
                        // (uncommon) jump boost
                        else if (r < 0.25 && !botEntity.hasPotionEffect(PotionEffectType.JUMP_BOOST))
                            type = PotionType.LEAPING;
                    }
                }
                // If couldn't decide on one, choose one of the all-purpose potions
                if (type == null) {
                    r = Math.random();
                    // Speed (more likely when running away)
                    if (r < (this.goal instanceof FleeGoal ? 0.6 : 0.2)
                        && !botEntity.hasPotionEffect(PotionEffectType.SPEED))
                        type = PotionType.SWIFTNESS;
                    // Health/regen when low
                    else if (r >= (this.getHealth() / this.getMaxHealth()))
                    {
                        if (Math.random() < 0.5 && botEntity.hasPotionEffect(PotionEffectType.REGENERATION))
                            type = PotionType.REGENERATION;
                        else if (botEntity.hasPotionEffect(PotionEffectType.HEALTH_BOOST))
                            type = PotionType.HEALING;
                    }
                }

                if (type != null && this.tryStartDrinkingPotion(type))
                    this.nonVitalPotionTicks = (int)Math.ceil(this.statConstitution.getNonVitalPotionDelay() * delayFactor);
            }
        }
        // Try to drink/eat
        if (consumptionTicks > 0) {
            // If in the middle of consuming it
            if (consumptionTicks > 1) {
                // Play sound every little less than 0.5 seconds(?)
                if (consumptionTicks % 4 == 0) {
                    World w = this.getLocation().getWorld();
                    if (w != null) {
                        Sound sound = currentDrinkingPotion != null
                            ? Sound.ENTITY_GENERIC_DRINK
                            : Sound.ENTITY_GENERIC_EAT;
                        Random rand = new Random();
                        // cancel previous sound & play new one
                        // actually it's really hard to cancel a sound so I just won't do that
                        // also I don't think the sounds get cancelled? someone on a forum said that but I think they're stupid?
                        w.playSound(this.getBukkitEntity(), sound, 0.3f, rand.nextFloat() * 0.3f + 0.85f);

                        // Spawn eating particles
                        if (currentDrinkingPotion == null) {
                            Vec3 vec = this.getViewVector(1.5f);
                            double radius = this.getBbWidth() * 0.5f;
                            vec.multiply(radius, radius, radius);
                            vec = this.getEyePosition(1.5f).add(vec);
                            w.spawnParticle(Particle.ITEM,
                                new Location(w, vec.x(), vec.y(), vec.z()),
                                rand.nextInt(2, 5),
                                rand.nextDouble() * 0.1 - 0.05,
                                rand.nextDouble() * 0.1 - 0.05,
                                rand.nextDouble() * 0.1 - 0.05,
                                consumptionItem);
                        }
                    }
                }

                // Set the holding item
                setItem(consumptionItem);
                // (this may reset the animation, but its item is overriden to often so this is still necessary)
            }
            // If you finished consuming it!
            if (--consumptionTicks == 0) {
                // potion
                if (currentDrinkingPotion != null)
                    finishDrinkingPotion(currentDrinkingPotion);
                // food stuff
                else
                    finishEatingFood(consumptionItem);
                // generic
                consumptionItem = null;
            }
        }

        // If it's in a good mood, and there's some players (or other bots) nearby,
        // sometimes try to make some friendly conversation
        if (this.tickDelay(CHAT_CONVERSATIONAL_START_DELAY)) {
            // reset it each time so it doesn't stay in the same conversation for like 10 minutes
            lastConversedPlayer = null;
            
            if (!this.isAngryAtPlayer()
                && Math.random() < this.getEffectiveTalkativeness())
            {
                Player p = null;
                // Extra chance to talk to the player it's following (if it is)
                if (Math.random() < CHAT_CONVERSATION_START_CHANCE_FOLLOWING &&
                    goal instanceof FollowGoal followGoal)
                {
                    org.bukkit.entity.Entity potentialP = Bukkit.getEntity(followGoal.getFollowingTarget());
                    if (potentialP instanceof Player p1 &&
                        WorldUtils.realDistance(this.getLocation(), p1.getLocation()) <= TerminatorPlusPlus.PROXIMITY_CHAT_DISTANCE_BOTS * 0.75)
                        p = p1;
                }
                // Otherwise there's a chance to randomly talk to someone nearby
                if (p == null &&
                    (!isScriptedFirstBot && Math.random() < CHAT_CONVERSATION_START_CHANCE_BASE
                    || isScriptedFirstBot && Math.random() < CHAT_CONVERSATION_START_CHANCE_SCRIPTED_FIRST))
                {
                    Location l = this.getLocation();
                    World w = l.getWorld();
                    UUID thisBotUUID = this.getBukkitEntity().getUniqueId();
                    Collection<LivingEntity> nearby = w.getNearbyLivingEntities(l,
                        TerminatorPlusPlus.PROXIMITY_CHAT_DISTANCE_BOTS * 0.75,
                        (LivingEntity le) -> {
                            // have to do this instead of using .getNearbyPlayers
                            // because bots aren't always registered on the same global player list
                            // (I think it's the same as the list on tab?)
                            // Also bots can talk to creative players, just not invisible ones
                            return le instanceof Player p1 && !p1.getGameMode().equals(GameMode.SPECTATOR)
                                && !p1.getUniqueId().equals(thisBotUUID)
                                && !p1.hasPotionEffect(PotionEffectType.INVISIBILITY);
                        });
                    if (!nearby.isEmpty())
                    {
                        var randomSelection = nearby.stream().skip((long)(Math.random() * nearby.size())).findFirst();
                        if (randomSelection.get() instanceof Player p1)
                            p = p1;
                    }
                }
                
                // If we found someone and passed our checks, then start that conversation!
                if (p != null)
                {
                    boolean sent = this.trySendChatMessage(
                        new BotChatPrompt(
                            BotChatMessageTopic.ConversationStart,
                            new BotChatConversationInfo(p)),
                        true);
                    if (sent) {
                        // Possibly queue up bot response if it's talking to one
                        Terminator otherBot = plugin.getManager().getBot(p);
                        if (otherBot != null)
                            otherBot.tryRespondToBotConversation(this, CHAT_CONVERSATION_BOT_MAX_DEPTH);
                        // Otherwise, note down the player it talked to so it can more easily respond
                        else
                            lastConversedPlayer = p.getUniqueId();
                    }
                }
            }
        }

        // Every once in a while, inform every player of this bot's position
        // (done to avoid the dreaded recurring "ghost-bot" bug, where
        //  a player comes across a bot performing actions but client-side
        //  seems frozen in place. It's become less common over time, but I 
        //  still don't know why it happens)
        if (tickDelay(POSITION_UPDATE_INTERVAL)) {
            // var be = this.getBukkitEntity();
            // Location loc = be.getLocation();
            // sendPacket(new ClientboundPlayerPositionPacket(
            //     loc.getX(), loc.getY(), loc.getZ(),
            //     be.getYaw(), be.getPitch(),
            //     RelativeMovement.ALL,
            //     Integer.MAX_VALUE));
            sendPacketDistanced(new ClientboundTeleportEntityPacket(this), 60.0);
        }

        doTick();
    }

    private void loadChunks() {
        net.minecraft.world.level.Level world = level();

        for (int i = chunkPosition().x - 1; i <= chunkPosition().x + 1; i++) {
            for (int j = chunkPosition().z - 1; j <= chunkPosition().z + 1; j++) {
                LevelChunk chunk = world.getChunk(i, j);

                if (!chunk.loaded) {
                    chunk.loaded = true;
                }
            }
        }
    }

    @Override
    public UUID getTargetPlayer() {
        return targetPlayer;
    }

    @Override
    public void setTargetPlayer(UUID target) {
        this.targetPlayer = target;
    }

    @Override
    public boolean isBotOnFire() {
        return this.isOnFire();
    }

    private void fallDamageCheck() { // TODO create a better bot event system in the future, also have bot.getAgent()
        if (groundTicks != 0 && noFallTicks == 0 && !(oldVelocity.getY() >= -0.8) && !isFallBlocked()) {
            BotFallDamageEvent event = new BotFallDamageEvent(this, new ArrayList<>(getStandingOn()));

            plugin.getManager().getAgent().onFallDamage(event);

            float damage = (float) Math.pow(3.6, -oldVelocity.getY());
            var botEntity = this.getBukkitEntity();
            if (botEntity.hasPotionEffect(PotionEffectType.JUMP_BOOST))
                damage -= botEntity.getPotionEffect(PotionEffectType.JUMP_BOOST).getAmplifier() + 1;

            if (!event.isCancelled() && damage > 0.0f) {
                hurt(damageSources().fall(), damage);
            }
        }
    }

    private boolean isFallBlocked() {
        AABB box = getBoundingBox();
        double[] xVals = new double[]{
                box.minX,
                box.maxX - 0.01
        };

        double[] zVals = new double[]{
                box.minZ,
                box.maxZ - 0.01
        };
        BoundingBox playerBox = new BoundingBox(box.minX, position().y - 0.01, box.minZ,
                box.maxX, position().y + getBbHeight(), box.maxZ);
        for (double x : xVals) {
            for (double z : zVals) {
                Location loc = new Location(getBukkitEntity().getWorld(), Math.floor(x), getLocation().getY(), Math.floor(z));
                Block block = loc.getBlock();
                if (block.getBlockData() instanceof Waterlogged wl && wl.isWaterlogged())
                    return true;
                if (BotUtils.NO_FALL.contains(loc.getBlock().getType()) && (BotUtils.overlaps(playerBox, loc.getBlock().getBoundingBox())
                        || loc.getBlock().getType().equals(Material.WATER) || loc.getBlock().getType().equals(Material.LAVA)))
                    return true;
            }
        }
        return false;
    }

    @Override
    public boolean isFalling() {
        return velocity.getY() < -0.8;
    }

    @Override
    public void block(int blockLength, int cooldown) {
        if (!shield || blockUse) return;
        startBlocking();
        scheduler.runTaskLater(plugin, () -> stopBlocking(cooldown), blockLength);
    }

    private void startBlocking() {
        this.blocking = true;
        this.blockUse = true;
        startUsingItem(InteractionHand.OFF_HAND);
        //sendPacket(new ClientboundSetEntityDataPacket(getId(), entityData, true));
        sendPacket(new ClientboundSetEntityDataPacket(getId(), entityData.packDirty()));
    }

    private void stopBlocking(int cooldown) {
        this.blocking = false;
        stopUsingItem();
        scheduler.runTaskLater(plugin, () -> this.blockUse = false, cooldown);
        //sendPacket(new ClientboundSetEntityDataPacket(getId(), entityData, true));
        sendPacket(new ClientboundSetEntityDataPacket(getId(), entityData.packDirty()));
    }

    @Override
    public boolean isBotBlocking() {
        return isBlocking();
    }

    @Override
    public void setShield(boolean enabled) { // doesn't check for totem or other offhand item
        this.shield = enabled;

        setItemOffhand(new org.bukkit.inventory.ItemStack(enabled ? Material.SHIELD : Material.AIR));
    }

    private void updateLocation() {
        double y;

        MathUtils.clean(velocity);

        if (isBotInWater()) {
            y = Math.min(velocity.getY() + 0.1, 0.1);
            addFriction(0.8);
            velocity.setY(y);
        } else {
            if (groundTicks != 0) {
                velocity.setY(0);
                addFriction(0.5);
                y = 0;
            } else {
                y = velocity.getY();
                velocity.setY(Math.max(y - 0.1, -3.5));
            }
        }

        this.move(MoverType.SELF, new Vec3(velocity.getX(), y, velocity.getZ()));
    }

    @Override
    public boolean isBotInWater() {
        Location loc = getLocation();

        for (int i = 0; i <= 2; i++) {
            Material type = loc.getBlock().getType();

            if (type == Material.WATER || type == Material.LAVA) {
                return true;
            }

            loc.add(0, 0.9, 0);
        }

        return false;
    }

    @Override
    public void setVelButOnlyIfOnGround(Vector vel) {
        // To make it a little less OP, it can only change direction while on the ground
        // (also this includes jumping, so it needs to be on the ground for that too obviously)
        if (groundTicks > 1) {
            // previously resets the so called "jumpTicks" to 4, but this isn't just done while jumping now
            velocity = vel;
        }
    }

    @Override
    public void jump(double distFromTarget) {
        if (!calcCanJump(distFromTarget))
            return;

        this.setVelButOnlyIfOnGround(velocity.add(new Vector(0, this.getJumpSpeed(), 0)));
        this.setJumpDelay();
    }

    @Override
    public double getJumpSpeed() {
        // just constant.
        // The original jumping speed was actually inconsistent, just like everything in this plugin,
        // between 0.4 and 0.5 -- so here's the compromise
        double speed = 0.5; // 0.4 is too low I decided.
        // Making them jump higher with level would be stupid,
        // but doing something with personality might be fun...

        var botEntity = this.getBukkitEntity();
        if (botEntity.hasPotionEffect(PotionEffectType.JUMP_BOOST))
            speed *= Math.pow(1.15, botEntity.getPotionEffect(PotionEffectType.JUMP_BOOST).getAmplifier() + 1);

        return speed;
    }

    @Override
    public double getReach() {
        // 3 is the minecraft default, so this makes them a tad bit more powerful, but with latency it's really whatever
        // (it was kinda too OP just a bit)
        return 3.0;
    }

    @Override
    public double getScaredDistance() {
        // This is a square distance I believe?
        // Currently this only applies to explosive hazards, and a TNT's radius is 4(?)
        //  (at least in terms of most block damage)
        // so like double that kinda almost idk
        return 8.5;
    }

    @Override
    public double getPyromaniacLavaBucketChance() {
        return statOffense.getPyromaniacLavaBucketChance();
    }

    @Override
    public void walk(Vector vel) {
        double max = 0.4; // (seems like default is actually like .21???)

        Vector sum = velocity.clone().add(vel);
        if (sum.length() > max) sum.normalize().multiply(max);

        velocity = sum;
    }

    // Combat
    @Override
    public boolean attack(org.bukkit.entity.Entity entity) {
        // Don't do it if the delay isn't up
        if (attackTicks != 0)
            return false;

        Random rand = new Random();

        // Get the weapon we'll be using
        ItemStack weapon;
        double attackDelayMultiplier = 1.0;
        // Exception if we want to use the axe to disarm a shield or just because
        if (currentlyWantsToUseAxe ||
            ((attacksBlockedByShieldCount >= statOffense.getShieldCountToUseAxe()
            || rand.nextDouble() < statOffense.getAxeChanceAgainstShield())
            && entity instanceof LivingEntity
            && PlayerUtils.isShieldActive((LivingEntity)entity)))
        {
            weapon = this.getAxe();
            if (weapon != null && !weapon.getType().equals(Material.AIR))
                // attack speed ratio actually changes between axe/sword types so this is the compromise
                attackDelayMultiplier = 1.575;
        }
        else
            weapon = this.getBaseWeapon();

        // Note that this is NOT the default damage! but some dumbfuck (sorry)
        // custom mapping made by the original plugin devs
        // double damage = ItemUtils.getLegacyAttackDamage(weapon == null ? null : weapon.getType());
        double damage = ItemUtils.getRebalancedAttackDamage(weapon == null ? null : weapon.getType());

        // Set the delay
        if (weapon != null && !weapon.getType().equals(Material.AIR))
            this.setAttackDelay(damage, attackDelayMultiplier);
        else // Less variable, and smaller, delay for open fist punching
            this.setAttackDelay(damage, 0.275, 4);

        // Decide if it will be a hit or miss
        // Largely based on how fast the target is moving perpendicular to the bot
        // (towards or away doesn't make it any harder to hit)
        boolean whiffsIt;
        Vector crossProduct;
        Location attackLoc = (entity instanceof LivingEntity) ? ((LivingEntity)entity).getEyeLocation() : entity.getLocation();
        Vector relVector;
        {
            // First, get the two vectors (target's movement & bot desired facing loc)
            Vector targetVel = entity.getVelocity();
            if (entity instanceof LivingEntity) // if looking at the eye
                relVector = attackLoc.toVector().subtract(this.getBukkitEntity().getEyeLocation().toVector());
            else
                relVector = attackLoc.toVector().subtract(this.getLocation().toVector());
            relVector.normalize();
            // The cross product of these vectors will be: targetSpeed * sin(angle between them)
            crossProduct = relVector.getCrossProduct(targetVel);
            // we don't care about going left or right or whatever so just take the absolute value
            double whiffFactor = Math.abs(crossProduct.length());
            // from here its max is targetSpeed, and min is 0 if target isn't moving perpendicular at all
            // (0.28 is about sprinting speed I think)
            whiffFactor = Math.clamp(whiffFactor / 0.28, 0.0, 1.0);
            // Turn it into whiffChance!
            whiffFactor = statOffense.getBaseWhiffAttackChance()
                + whiffFactor * statOffense.getDynamicWhiffAttackChance();
            // Then just roll it
            whiffsIt = Math.random() < whiffFactor;
        }

        if (whiffsIt) {
            // Calculate some vector to the side & kinda up or down
            Vector whiffOffset = new Vector(0.0, 1.0, 0.0).getCrossProduct(relVector);
            whiffOffset.multiply((rand.nextDouble() < 0.5 ? entity.getWidth() : -entity.getWidth()) * rand.nextDouble(1.0, 1.2));
            whiffOffset.setY(whiffOffset.getY() + rand.nextDouble() * 0.3 - 0.175); // (this is slightly biased downwards)
            faceLocation(attackLoc.clone().add(whiffOffset));
        }
        else
            faceLocation(attackLoc);
        setItem(weapon);
        punch();

        if (whiffsIt)
            return false;

        // Edit actual damage based off of potion effects
        var botEntity = this.getBukkitEntity();
        if (botEntity.hasPotionEffect(PotionEffectType.STRENGTH))
            damage += 3 * (botEntity.getPotionEffect(PotionEffectType.STRENGTH).getAmplifier() + 1);
        if (botEntity.hasPotionEffect(PotionEffectType.WEAKNESS))
            damage -= 4 * (botEntity.getPotionEffect(PotionEffectType.WEAKNESS).getAmplifier() + 1);
        
        // Do damage!
        if (entity instanceof org.bukkit.entity.Damageable) {
            // If not effective, play a sound and don't do anything else
            if (damage <= 0.0) {
                botEntity.playSound(botEntity, Sound.ENTITY_PLAYER_ATTACK_NODAMAGE, 0.7f, 1.0f);
                return false;
            }

            // Changed so it can still possibly regen if the player isn't attacking back
            if (entity instanceof Player)
                safeTicks = 0;

            org.bukkit.entity.Damageable damageable = (org.bukkit.entity.Damageable) entity;
            double healthBeforeHit = damageable.getHealth();
            
            // Actually apply damage
            var ds = org.bukkit.damage.DamageSource.builder(DamageType.PLAYER_ATTACK);
            ds.withCausingEntity(this.getBukkitEntity());
            ds.withDirectEntity(this.getBukkitEntity());
            ds.withDamageLocation(this.getLocation());
            damageable.damage(damage, ds.build());

            boolean didAnyDamage = healthBeforeHit > damageable.getHealth();

            // Send a gloating message if it killed it
            if (entity.isDead())
                this.trySendKillTargetChatMessage(entity, true);
            // Send a different gloting message if it merely hit
            else {
                this.trySendChatMessage(new BotChatPrompt(
                    entity instanceof Player ? BotChatMessageTopic.GotAHitPlayer : BotChatMessageTopic.GotAHitNonPlayer
                    , entity), 0.785);
            }

            if (didAnyDamage) {
                // Also light entity on fire if using fire aspect
                // (would love to do this before dealing damage, in case it's an entity that cooks its meat upon death or something,
                //  but .damage() checks for shields, so we gotta do it after that)
                if (weapon != null && weapon.containsEnchantment(Enchantment.FIRE_ASPECT)) {
                    int fireticks = 80 * weapon.getEnchantmentLevel(Enchantment.FIRE_ASPECT);
                    if (fireticks > damageable.getFireTicks())
                        damageable.setFireTicks(fireticks);
                }
            }
            // If it didn't do any damage, check if it's (probably) due to it shielding
            else if (entity instanceof LivingEntity le) {
                // this only checks if its shield is active. It could have resistance or something,
                // but I'm okay with that bug
                if (PlayerUtils.isShieldActive(le))
                {
                    // I'm also okay with the bug of multiple people shielding around it
                    if (attacksBlockedByShieldCount < 5)
                        attacksBlockedByShieldCount++;
                }
            }

            return true;
        }
        // just give up if you can't damage it... we've already done the animation
        return false;
    }

    @Override
    public void punch() {
        swing(InteractionHand.MAIN_HAND);
    }

    @Override
    public AltAttack getAltAttackFunc() {
        WeightedList<AltAttack> attacks = new WeightedList<AltAttack>();

        // This is performed every tick it can attack, as a possible substitute
        // so it probably shouldn't do something every tick.
        int bowWeight = 0, crossbowWeight = 0, fireworkCrossbowWeight = 0,
            pufferfishWeight = 0, tridentChance = 0, spawneggWeight = 0,
            windchargeWeight = 0, potionWeight = 0, tntWeight = 0,
            wackyWeight = 0, noActionWeight = 0;
        switch (this.panache) {
            case Normal:
                bowWeight = 25;
                crossbowWeight = 6;
                windchargeWeight = 15;
                wackyWeight = 3;
                noActionWeight = 1_000;
                break;
            case Ranger:
                bowWeight = 325;
                crossbowWeight = (int)Math.round(185 * this.statOffense.getRangerFireworkCrossbowRatio());
                fireworkCrossbowWeight = 185 - crossbowWeight;
                windchargeWeight = 160;
                wackyWeight = 18;
                noActionWeight = 1_000;
                break;
            case Angler:
                tridentChance = 225;
                pufferfishWeight = 175;
                wackyWeight = 9;
                noActionWeight = 1_000;
                break;
            case Alchemist:
                potionWeight = 400;
                wackyWeight = 15;
                noActionWeight = 1_000;
                break;
            case Summoner:
                spawneggWeight = 250;
                wackyWeight = 12;
                noActionWeight = 1_000;
                break;
            case Pyromaniac:
                // (their fire attacks are done separately because they were made before
                //  alternative attack methods were centralized)
                // (maybe they could have a flame bow or something but that'd be OP)
                // ((okay now I added a separate TNT attack, so whatever))
                tntWeight = this.statOffense.getTNTAttackWeight();
                wackyWeight = 3;
                noActionWeight = 1_000;
                break;
            default:
                break;
        }

        // Bow
        attacks.addValue((LivingEntity target) -> {
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            if (!passesSimpleProjectileSafetyChecks(target, -1.0, 1.5, 0.9))
                return false;
            return tryInitiateRangedAttack(target, RangedAttackType.Bow);
        }, bowWeight);
        // Crossbow
        attacks.addValue((LivingEntity target) -> {
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            if (!passesSimpleProjectileSafetyChecks(target, -1.0, 1.5, 0.9))
                return false;
            return tryInitiateRangedAttack(target, RangedAttackType.Crossbow);
        }, crossbowWeight);
        // Firework Crossbow
        attacks.addValue((LivingEntity target) -> {
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            if (!passesSimpleProjectileSafetyChecks(target, 2.0, 3.5, 1.5))
                return false;
            return tryInitiateRangedAttack(target, RangedAttackType.FireworkCrossbow);
        }, fireworkCrossbowWeight);
        // Pufferfish
        attacks.addValue((LivingEntity target) -> {
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            boolean againstPlayer = target instanceof Player;
            return againstPlayer
                && tryFishBucketAttack(target.getLocation(), EntityType.PUFFERFISH);
        }, pufferfishWeight);
        // Trident
        attacks.addValue((LivingEntity target) -> {
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            if (!passesSimpleProjectileSafetyChecks(target, -1.0, 2.25, 1.5))
                return false;
            return tryInitiateRangedAttack(target, RangedAttackType.Trident);
        }, tridentChance);
        // Spawn Egg
        attacks.addValue((LivingEntity target) -> {
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            boolean againstPlayer = target instanceof Player;
            if (!againstPlayer)
                return false;
            // Randomly choose entity to spawn
            double r = Math.random();
            if (r < this.statOffense.getSummonerBreezeChance())
                return trySpawnEggAttack(target.getLocation(), EntityType.BREEZE);
            r = Math.random();
            return trySpawnEggAttack(target.getLocation(),
                r < 0.40 ? EntityType.CREEPER :
                r < 0.6  ? EntityType.ZOMBIE :
                r < 0.75 ? EntityType.SKELETON :
                r < 0.85 ? EntityType.SLIME :
                r < 0.9  ? EntityType.SILVERFISH :
                r < 0.95 ? EntityType.HUSK :
                           EntityType.STRAY);
        }, spawneggWeight);
        // Wind Charge
        attacks.addValue((LivingEntity target) -> {
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            return tryInitiateRangedAttack(target, RangedAttackType.WindCharge);
        }, windchargeWeight);
        // Potion
        attacks.addValue((LivingEntity target) -> {
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            PotionType potion;
            // Maybe try to do weakness (if it needs to worry about damage)
            // (this will do it for ranged mobs, but that's funny so it's okay
            if (Math.random() < 0.21 && LegacyEnts.FIGHTS_BACK.contains(target.getType())
                && !target.hasPotionEffect(PotionEffectType.WEAKNESS))
                potion = PotionType.WEAKNESS;
            // Occasionally do slowness
            else if (Math.random() < 0.35
                && !target.hasPotionEffect(PotionEffectType.SLOWNESS))
                potion = PotionType.SLOWNESS;
            // Usually, or as a default, just do damage/health (wichever hurts more)
            else
                potion = EntityTags.UNDEADS.isTagged(target.getType())
                    ? PotionType.HEALING : PotionType.HARMING;
            return tryInitiateRangedAttack(target, RangedAttackType.SplashPotion, potion);
        }, potionWeight);
        // TNT placing
        attacks.addValue((LivingEntity target) -> {
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            return tryTNTAttack(target.getLocation());
        }, tntWeight);
        // Wacky items
        attacks.addValue((LivingEntity target) -> {
            if (Math.random() < 0.7)
                return false;
            if (target == null || !target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
                return false;
            double r = Math.random();
            // Snowball
            // (technically is actually effective against blazes...)
            if (r < 0.375)
                return tryInitiateRangedAttack(target, RangedAttackType.Snowball);
            // Egg
            if (r < 0.75)
                return tryInitiateRangedAttack(target, RangedAttackType.Egg);
            // Fish bucket
            r = Math.random();
            if (r < 0.5)
                return false;
            return tryFishBucketAttack(target.getLocation(),
                r < 0.65 ? EntityType.COD :
                r < 0.80 ? EntityType.SALMON :
                           EntityType.TROPICAL_FISH);
        }, wackyWeight);
        // No action
        attacks.addValue((x) -> { return false; }, noActionWeight);

        if (attacks.isEmpty())
            return null;
        return attacks.getRandom();
    }

    /** Quick and (hopefully) cheap tests for the safety of shooting a projectile at a target without friendly fire */
    private boolean passesSimpleProjectileSafetyChecks(LivingEntity target, double meDist, double youDist, double rayWidth) {
        LivingEntity botEnt = this.getBukkitEntity();
        Location l1 = botEnt.getEyeLocation();
        Location l2 = target.getEyeLocation(); // (it doesn't necessarily shoot at eye level, but it's good enough)
        if (meDist > 0.0 && !WorldUtils.getBotsInRange(l1, meDist, botEnt).isEmpty())
            return false;
        if (youDist > 0.0 && !WorldUtils.getBotsInRange(l2, youDist, botEnt).isEmpty())
            return false;
        if (rayWidth > 0.0 && !WorldUtils.isEntityRaycastClean(l1, l2, rayWidth, botEnt, target))
            return false;
        return true;
    }

    @Override 
    public boolean tryFishBucketAttack(Location targetLoc, EntityType fishType) {
        if (this.attackTicks != 0 || this.nonRangedAltAttackTicks != 0)
            return false;
        
        Location botLoc = this.getBukkitEntity().getEyeLocation();
        Location blockCenter = new Location(targetLoc.getWorld(),
            targetLoc.getBlockX() + 0.5, targetLoc.getBlockY() + 0.5, targetLoc.getBlockZ() + 0.5);
        // Distance check
        double dist = WorldUtils.realDistance(botLoc, blockCenter);
        if (dist < 1.0 || dist > this.getReach())
            return false;
        // Eyesight check
        if (!LegacyUtils.checkFreeSpace(6, botLoc, blockCenter))
            return false;
        
        if (attemptFishBucket(blockCenter, fishType) == null)
            return false;

        // Sets delay if it did it
        this.setAttackDelay(fishType.equals(EntityType.PUFFERFISH) ? 6.0 : 2.0, 1.5);
        this.nonRangedAltAttackTicks = getNonRangedAltAttackDelay();
        return true;
    }
    @Override 
    public boolean trySpawnEggAttack(Location targetLoc, EntityType entityType) {
        return this.tryAltAttackToTheSideOfTarget(
            targetLoc,
            (loc) -> { return this.attemptSpawnEgg(loc, entityType) != null; },
            null,
            1.8);
    }
    @Override
    public boolean tryTNTAttack(Location targetLoc) {
        return this.tryAltAttackToTheSideOfTarget(
            targetLoc,
            (loc) -> {
                // Place it
                this.attemptPlaceBlock(loc, Material.TNT, false, true);

                // Ignite it after a short while (presuming this is possible)
                // distance here is faked but that's just in case it ran a little bit away
                this.scheduler.runTaskLater(plugin, () -> {
                    // TerminatorPlusPlus.log(Level.WARNING, "TRYING TO BLOW IT UP NOW!!! block is currently: " + targetLoc.getBlock);
                    if (loc.getBlock().getType().equals(Material.TNT)
                        && WorldUtils.realDistance(loc, this.getLocation()) < this.getReach() * 2.0)
                    {
                        this.attemptIgniteBlock(loc, true);
                    }
                }, this.statOffense.getTicksBetweenPlacingAndIgnitingAttackTNT());

                return true;
            },
            (loc) -> { return LegacyMats.CAN_BLOCK_UP.contains(loc.getBlock().getType()); },
            2.0);
    }
    private boolean tryAltAttackToTheSideOfTarget(Location targetLoc,
        Predicate<Location> tryDoAttack, Predicate<Location> isLocationValid, double attackDelayMultiplier)
    {
        if (this.attackTicks != 0 || this.nonRangedAltAttackTicks != 0)
            return false;
        
        Location botLoc = this.getBukkitEntity().getEyeLocation();
        if (!targetLoc.getWorld().getEnvironment().equals(botLoc.getWorld().getEnvironment()))
            return false;
        Vector right = targetLoc.toVector().subtract(botLoc.toVector()).normalize()
            .crossProduct(new Vector(0.0, 1.0, 0.0));

        // Try some spaces to the left or right
        Location spawnLoc;
        boolean foundIt = false;
        double dist;
        int i = -1;
        do {
            ++i;
            spawnLoc = targetLoc.clone().add(right.clone().multiply(
                i == 0 ?  1.75 :
                i == 1 ? -1.75 : // what an awful design for this type of search...
                i == 2 ?  1.25 :
                         -1.25
            ));
            spawnLoc.setY(spawnLoc.getBlockY() + 0.1);
            // Distance check
            dist = botLoc.distance(spawnLoc);
            if (dist < 1.1 || dist > this.getReach())
                continue;
            // Extra parameter check
            if (isLocationValid != null && !isLocationValid.test(spawnLoc.clone()))
                continue;
            // Eyesight check
            if (!LegacyUtils.checkFreeSpace(6, botLoc, spawnLoc))
                continue;

            foundIt = true;
            break;
        } while (i < 4);
        if (!foundIt)
            return false;
        
        // Then, do it
        if (!tryDoAttack.test(spawnLoc.add(0.0, -0.05, 0.0)))
            return false;
        
        // Sets delay if it did it
        this.setAttackDelay(6.0, attackDelayMultiplier);
        this.nonRangedAltAttackTicks = getNonRangedAltAttackDelay();
        return true;
    }
    @Override
    public boolean tryInitiateRangedAttack(LivingEntity target, RangedAttackType attackType) {
        return tryInitiateRangedAttack(target, attackType, null);
    }
    @Override
    public boolean tryInitiateRangedAttack(LivingEntity target, RangedAttackType attackType, Object extraData) {
        if (this.rangedAttackTicks != 0 || this.areHandsOccupied())
            return false;
        if (!target.getWorld().getEnvironment().equals(this.getLocation().getWorld().getEnvironment()))
            return false;
        if (target instanceof HumanEntity &&
            Math.random() >= this.statOffense.getRangedSucceedChance(target.getHealth()
                / target.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()))
            return false;
        
        BotProjectileData proj = new BotProjectileData(target, attackType, this, extraData);

        // Don't shoot if it's too far or can't shoot to there
        if (proj.isOutOfRange() || !proj.isClearShot())
            return false;

        // Otherwise, store the projectile for shooting when it's done
        this.currProjAttack = proj;
        this.currProjAttack.initializeStuff();
        return true;
    }
    private static class BotProjectileData {
        // Things based on projectile type:
        private final RangedAttackType type;
        private Class<? extends Projectile> projClass;
        private double delayFactor;
        private double rangeMin;
        private double rangeMax;
        private double startingSpeed;
        @SuppressWarnings("unused") // i still believe it could work. in some universe.
        private double gravityFactor;
        private Sound sound;
        private Object extraData;
        private ItemStack holdingItem;
        private boolean isSpecialArrow;
        private boolean useUsingAnimation;
        // The 2 entities:
        private Bot bot;
        private LivingEntity target;
        // Things related to calculating locations, dirs, etc.
        private Location lastUsedTargetLoc;
        private double lastUsedEyeFactor;
        // private double lastUsedPhi;
        private double approxDistance;
        private boolean hasClearShot;
        private long worldTickLastUpdated;
        // Timer
        private int timer;
        public BotProjectileData(LivingEntity target, RangedAttackType type, Bot bot, Object extraData) {
            this.type = type;
            this.projClass = null;
            this.delayFactor = 1.0;
            this.rangeMin = 0.0;
            this.rangeMax = 25.0;
            this.startingSpeed = 1.5;
            this.gravityFactor = 1.0;
            this.sound = null;
            this.target = target;
            this.bot = bot;
            this.worldTickLastUpdated = -1;
            this.lastUsedEyeFactor = 1.0;
            this.lastUsedTargetLoc = target.getEyeLocation();
            this.approxDistance = lastUsedTargetLoc.distance(bot.getLocation());
            this.extraData = extraData;
            this.timer = 0; // default is it works instantly
            this.isSpecialArrow = false;
            this.useUsingAnimation = false;
            // this.lastUsedPhi = 0.0;
            Material mat = null;
            switch (type) {
                case Bow:
                    rangeMin = 9.0;
                    rangeMax = 50.0;
                    startingSpeed = 3.0; // normal bow speed
                    projClass = Arrow.class;
                    sound = Sound.ENTITY_ARROW_SHOOT;
                    mat = Material.BOW;
                    timer = 21 + (int)Math.round(Math.random() * 4);
                    isSpecialArrow = Math.random() <
                        bot.statOffense.getSpecialArrowChance(bot.panache, false);
                    useUsingAnimation = true;
                    break;
                case FireworkCrossbow:
                    rangeMin = 7.0;
                    rangeMax = 60.0; // if only to scare them :)
                    delayFactor = 1.8;
                    projClass = Firework.class;
                case Crossbow:
                    if (projClass == null) {
                        rangeMin = 6.0;
                        rangeMax = 35.0;
                        projClass = Arrow.class;
                        delayFactor = 1.0;
                        isSpecialArrow = Math.random() <
                            bot.statOffense.getSpecialArrowChance(bot.panache, true);
                    }
                    startingSpeed = 3.15; // normal crossbow speed
                    sound = Sound.ITEM_CROSSBOW_SHOOT;
                    mat = Material.CROSSBOW;
                    timer = 6 + (int)Math.round(Math.random() * 5); // just to "aim"
                    break;
                case Trident:
                    rangeMin = 6.5;
                    rangeMax = 45.0;
                    startingSpeed = 3.0 * 0.8; // the wiki says it has ""80% arrow strength""
                    delayFactor = 1.25;
                    projClass = Trident.class;
                    sound = Sound.ITEM_TRIDENT_THROW;
                    mat = Material.TRIDENT;
                    timer = 16 + (int)Math.round(Math.random() * 5); // wiki just says it's "faster than a bow"
                    useUsingAnimation = true;
                    break;
                case SplashPotion:
                    sound = Sound.ENTITY_SPLASH_POTION_THROW;
                    mat = Material.SPLASH_POTION;
                case LingeringPotion:
                    rangeMin = 3.5;
                    rangeMax = 8.25;
                    startingSpeed = 1.25; // ???
                    projClass = ThrownPotion.class;
                    if (sound == null) sound = Sound.ENTITY_LINGERING_POTION_THROW;
                    if (mat == null) mat = Material.LINGERING_POTION;
                    break;
                case WindCharge:
                    rangeMin = 10.0;
                    rangeMax = 45.0;
                    startingSpeed = 1.5; // ???
                    projClass = WindCharge.class;
                    sound = Sound.ENTITY_WIND_CHARGE_THROW;
                    mat = Material.WIND_CHARGE;
                    timer = 5 + (int)Math.round(Math.random() * 4); // just to "aim"
                    gravityFactor = 0.0;
                    break;
                case Egg:
                    projClass = Egg.class;
                    sound = Sound.ENTITY_EGG_THROW;
                    mat = Material.EGG;
                case Snowball:
                    rangeMin = 2.75;
                    rangeMax = 16.5;
                    startingSpeed = 1.25; // ???
                    delayFactor = 0.25;
                    if (projClass == null) projClass = Snowball.class;
                    if (sound == null) sound = Sound.ENTITY_SNOWBALL_THROW;
                    if (mat == null) mat = Material.SNOWBALL;
                    break;
            }
            if (timer > 0)
                timer += bot.statOffense.getExtraProjectileChargeTime();
            holdingItem = new ItemStack(mat);
            var itemMeta = holdingItem.getItemMeta();
            if (itemMeta != null) {
                if (itemMeta instanceof PotionMeta potionMeta)
                    potionMeta.setBasePotionType((PotionType)this.extraData);
                else if (itemMeta instanceof CrossbowMeta crossbowMeta) {
                    if (type == RangedAttackType.FireworkCrossbow)
                        crossbowMeta.addChargedProjectile(new ItemStack(Material.FIREWORK_ROCKET));
                    else
                        crossbowMeta.addChargedProjectile(new ItemStack(Material.ARROW));
                }
                holdingItem.setItemMeta(itemMeta);
            }
        }
        public void initializeStuff() {
            bot.setItem(holdingItem);
            if (this.useUsingAnimation) {
                bot.startUsingItem(InteractionHand.MAIN_HAND, true);
                this.bot.getBukkitEntity().setActiveItemRemainingTime(this.timer); // try to see if this works good?
            }
        }
        public boolean isOutOfRange() {
            recalcTargetPos();
            return approxDistance < rangeMin || approxDistance > rangeMax;
        }
        public boolean isClearShot() {
            recalcTargetPos();
            return hasClearShot;
        }
        public Vector calcShootingDir() {
            recalcTargetPos();
            return this.lastUsedTargetLoc.toVector().subtract(bot.getBukkitEntity().getEyeLocation().toVector()).normalize();
            // // Get direction to target
            // Vector toTarget = this.lastUsedTargetLoc.toVector().subtract(bot.getEyeLocation().toVector());
            // // Then override its vertical angle with the pre-calculated one
            // toTarget.setY(0.0);
            // Vector axis = toTarget.getCrossProduct(new Vector(0.0, 1.0, 0.0));
            // toTarget.rotateAroundNonUnitAxis(axis, this.lastUsedPhi);
            // return toTarget.normalize();
        }
        private void recalcTargetPos() {
            LivingEntity botEnt = bot.getBukkitEntity();

            long newWorldTick = botEnt.getWorld().getFullTime();
            if (this.worldTickLastUpdated == newWorldTick)
                return;
            
            if (target == null)
                return;
            if (!botEnt.getWorld().getEnvironment().equals(target.getWorld().getEnvironment())) {
                target = null;
                return;
            }
            
            // Do a slight bit of location prediction
            Vector vel = target.getVelocity();
            if (vel.length() > 6.0) vel = vel.normalize().multiply(6.0);
            vel.multiply(Math.min(approxDistance / startingSpeed, 1.25));
            Location targetLoc = this.target.getLocation();
            Location predictedPos;
            // don't predict vertical vel, because it probably won't keep ascending like that...
            predictedPos = targetLoc.clone().add(vel.getX(), 0.0, vel.getZ());

            // Try a few locations
            this.hasClearShot = false;
            Location shootLoc = botEnt.getEyeLocation();
            for (double eyeFactor = 1.0; eyeFactor > 0.01; eyeFactor -= 0.5) {
                Location l = predictedPos.clone().add(0.0, target.getEyeHeight() * eyeFactor, 0.0);
                if (LegacyUtils.checkFreeSpace(3, shootLoc, l)) {
                    this.lastUsedTargetLoc = l;
                    this.lastUsedEyeFactor = eyeFactor;
                    this.hasClearShot = true;
                    break;
                }
            }

            // If no clear shot but entity is still there (and probably moving)
            // then just use the last eye location you tried
            if (!this.hasClearShot)
                this.lastUsedTargetLoc = predictedPos.clone().add(0.0, 0.0 + target.getEyeHeight() * this.lastUsedEyeFactor, 0.0);
            
            this.approxDistance = lastUsedTargetLoc.distance(shootLoc);

            // (     this doesn't work because of drag, terminal velocity, and discrete-ness :'(    ))
            // // Calculate the angle above the horizon to shoot (accounting for gravity & everything)
            // // This is a stock ballistics equation I think but I solved it on my own
            // // quadratic form is: 0 = a tan(phi)^2 + b tan(phi) + c
            // //      - where a = g (d^2) / (2s^2), b = d, c = a - y,
            // //      - g=gravity(neg),                   d=lateral dist from target
            // //      - s=starting speed of projectile,   y=target y - shooter y
            // double g = this.gravityFactor * (0.08 * 20.0 * 20.0); // wiki says this is gravity in blocks/tick^2
            // double d = this.lastUsedTargetLoc.toVector().setY(0.0).distance(shootLoc.toVector().setY(0.0));
            // double s = this.startingSpeed;
            // double y = this.lastUsedTargetLoc.getY() - shootLoc.getY();

            // double a = g * d * d / (2.0 * s * s);
            // double b = -d;
            // double c = a + y;

            // // Find one of the zeroes!
            // double temp = Math.sqrt(b * b - 4.0 * a * c);
            // double zero1 = (-b + temp) / (2.0 * a);
            // double zero2 = (-b - temp) / (2.0 * a);
            // System.out.println("solutions are (in degrees): " + String.format("%.2f", Math.toDegrees(Math.atan(zero1)))
            //     + ", other: " + String.format("%.2f", Math.toDegrees(Math.atan(zero2))));
            // System.out.println(
            //     "~g: " + String.format("%.2f", g) +
            //     ", ~d: " + String.format("%.2f", d) +
            //     ", ~s: " + String.format("%.2f", s) +
            //     ", ~y: " + String.format("%.2f", y)
            // );
            // if (Double.isNaN(temp)) {
            //     // If you can't make the shot..... just try shooting it directly. whatever.
            //     this.lastUsedPhi = 0.0;
            //     return;
            // }
            // zero1 = Math.atan(zero1);
            // zero2 = Math.atan(zero2);
            // this.lastUsedPhi = Double.isNaN(zero1) || Math.abs(zero1) < Math.abs(zero2) ? zero1 : zero2;
            // if (Double.isNaN(this.lastUsedPhi))
            //     this.lastUsedPhi = 0.0;
        }
        public boolean tickAndMaybeFire() {
            recalcTargetPos();
            if (this.timer-- > 0) {
                // Look at the target
                bot.look(calcShootingDir(), false);
                // Make it hold the item
                // (actually don't do that, messes up the item animation if it keeps being set)
                // bot.setItem(holdingItem);
                return false;
            }
            fire(bot);
            // Special cases
            if (this.useUsingAnimation)
                this.bot.stopUsingItem();
            return true;
        }
        private void fire(Bot firingBot) {
            LivingEntity botEnt = firingBot.getBukkitEntity();

            // Extra logic to calculate special arrow data if it's indeed special
            PotionType arrowEffect = null;
            if (isSpecialArrow) {
                // Base chances for all entities
                if (target instanceof HumanEntity || Math.random() < 0.5) {
                    double rand = Math.random();
                    if (rand < 0.25)
                        this.projClass = SpectralArrow.class;
                    else if (rand < 0.5)
                        arrowEffect = PotionType.POISON;
                    else if (rand < 0.75)
                        arrowEffect = PotionType.WEAKNESS;
                    else {
                        if (Math.random() < bot.statOffense.getTurtleMasterArrowChance())
                            arrowEffect = PotionType.TURTLE_MASTER;
                        else
                            arrowEffect = PotionType.SLOWNESS;
                    }
                }
                // Some chances are just for non-human entities
                else {
                    double rand = Math.random();
                    if (rand < 0.25)
                        arrowEffect = PotionType.WIND_CHARGED;
                    else if (rand < 0.5)
                        arrowEffect = PotionType.WEAVING;
                    else if (rand < 0.75)
                        arrowEffect = PotionType.INFESTED;
                    else
                        arrowEffect = PotionType.OOZING;
                }
                // (I would make them hold this in their offhand when charging,
                //  but we're recording the (hopefully) final attempt in 4 days
                //  and I don't want to deal the totem disappearing)
            }

            // Randomize the direction slightly
            Random rand = new Random();
            Vector dir = calcShootingDir();
            double spreadMax = firingBot.statOffense.getMaxProjectileSpread();
            Vector axis1 = dir.getCrossProduct(new Vector(0.0, -1.0, 0.0));
            Vector axis2 = dir.getCrossProduct(new Vector(1.0, 0.0, 0.0)); // I think this does what I think it does
            dir.rotateAroundAxis(axis1, rand.nextDouble(-spreadMax, spreadMax));
            dir.rotateAroundAxis(axis2, rand.nextDouble(-spreadMax, spreadMax));
    
            // Looks in direction & shoots it
            firingBot.look(dir, false);
            Projectile projEntity = botEnt.launchProjectile(this.projClass, dir.multiply(this.startingSpeed));
    
            // Sets delay also
            firingBot.rangedAttackTicks = (int)Math.ceil(firingBot.getRangedAttackDelay() * this.delayFactor);
    
            // Make the sound effect!
            botEnt.getWorld().playSound(botEnt.getEyeLocation(),
                this.sound, 1.f, rand.nextFloat(0.9f, 1.125f));
    
            if (projEntity instanceof AbstractArrow arrow) {
                // Make sure arrows/arrow-likes can't be picked up
                arrow.setPickupStatus(PickupStatus.CREATIVE_ONLY);
                
                if (projEntity instanceof Trident) {
                    arrow.setDamage(8.0); // default trident damage
                    arrow.setCritical(false);
                } else {
                    arrow.setDamage(2.0); // default bow & crossbow damage
                    arrow.setCritical(true); // minecraft combat mechanics are so weird...
                }
    
                // Update the bow item as if it's shooting
                var itemMeta = holdingItem.getItemMeta();
                if (itemMeta instanceof CrossbowMeta crossbowMeta) {
                    crossbowMeta.setChargedProjectiles(null);
                    holdingItem.setItemMeta(itemMeta);
                }
                firingBot.setItem(holdingItem);
            }
            if (projEntity instanceof Arrow arrow) {
                if (arrowEffect != null)
                    arrow.setBasePotionType(arrowEffect);
            }
            if (projEntity instanceof Firework firework) {
                // Create & set firework data
                ItemStack fireworkItem = new ItemStack(Material.FIREWORK_ROCKET);
                FireworkMeta meta = (FireworkMeta)fireworkItem.getItemMeta();
                meta.setPower(rand.nextInt(2, 4));
                List<FireworkEffect> effects = new ArrayList<FireworkEffect>(6);
                HSVLike baseColor = bot.chatMessageColor.asHSV();
                int additionalEffects = bot.statOffense.getFireworkCrossbowBaseCharges();
                for (int i = Math.min(6, additionalEffects + rand.nextInt(0, 2)); i > 0; i--) {
                    Color effectCol = ColorUtils.fromHSV(
                        MathUtils.clamp(baseColor.h() + (float)rand.nextDouble(-0.05, 0.05), 0f, 1f),
                        MathUtils.clamp(baseColor.s() + (float)rand.nextDouble(-0.2, 0.2), 0f, 1f),
                        MathUtils.clamp(baseColor.v() + (float)rand.nextDouble(-0.2, 0.2), 0f, 1f));
                    var builder = FireworkEffect.builder();
                    builder.with(switch (rand.nextInt(0, 8)) {
                        case 0 -> FireworkEffect.Type.CREEPER;
                        case 1 -> FireworkEffect.Type.STAR;
                        case 2 -> FireworkEffect.Type.BALL_LARGE;
                        case 3 -> FireworkEffect.Type.BURST;
                        case 4 -> FireworkEffect.Type.BURST;
                        default -> FireworkEffect.Type.BALL;
                    });
                    builder.withColor(effectCol);
                    if (rand.nextFloat() < 0.15f) builder.withTrail();
                    if (rand.nextFloat() < 0.25f) builder.withFlicker();
                    if (rand.nextFloat() < 0.3f) {
                        if (rand.nextFloat() < 0.5f) // to white
                            builder.withFade(Color.fromRGB(0xFAFAFA));
                        else // to black
                            builder.withFade(Color.fromRGB(0x333333));
                    }
                    effects.add(builder.build());
                }
                meta.addEffects(effects);
                firework.setFireworkMeta(meta);

                // Update the bow item if it's shooting
                var itemMeta = holdingItem.getItemMeta();
                if (itemMeta instanceof CrossbowMeta crossbowMeta) {
                    crossbowMeta.setChargedProjectiles(null);
                    holdingItem.setItemMeta(itemMeta);
                }
                firingBot.setItem(holdingItem);
            }
            if (projEntity instanceof ThrowableProjectile) {
                // Look like you've just thrown it
                firingBot.setItem(null);
                firingBot.punch();
            }
            // Set the potion type if it's a potion
            if (projEntity instanceof ThrownPotion potion) {
                // Create item that will define the effect
                ItemStack potionItem = new ItemStack(
                    this.type == RangedAttackType.LingeringPotion
                    ? Material.LINGERING_POTION : Material.SPLASH_POTION);
                PotionMeta meta = (PotionMeta)potionItem.getItemMeta();
                meta.setBasePotionType((PotionType)this.extraData);
                potionItem.setItemMeta(meta);
    
                // Give that item to the projectile
                potion.setItem(potionItem);
            }
        }
    }

    public boolean checkGround() {
        double vy = velocity.getY();

        if (vy > 0) {
            return false;
        }

        return checkStandingOn();
    }

    public boolean checkStandingOn() {
        World world = getBukkitEntity().getWorld();
        AABB box = getBoundingBox();

        double[] xVals = new double[]{
                box.minX,
                box.maxX
        };

        double[] zVals = new double[]{
                box.minZ,
                box.maxZ
        };
        BoundingBox playerBox = new BoundingBox(box.minX, position().y - 0.01, box.minZ,
                box.maxX, position().y + getBbHeight(), box.maxZ);
        List<Block> standingOn = new ArrayList<>();
        List<Location> locations = new ArrayList<>();

        for (double x : xVals) {
            for (double z : zVals) {
                Location loc = new Location(world, x, position().y - 0.01, z);
                Block block = world.getBlockAt(loc);

                if ((LegacyMats.isSolid(block.getType()) || LegacyMats.canStandOn(block.getType())) && BotUtils.overlaps(playerBox, block.getBoundingBox())) {
                    if (!locations.contains(block.getLocation())) {
                        standingOn.add(block);
                        locations.add(block.getLocation());
                    }
                }
            }
        }

        //Fence/wall check
        for (double x : xVals) {
            for (double z : zVals) {
                Location loc = new Location(world, x, position().y - 0.51, z);
                Block block = world.getBlockAt(loc);
                BoundingBox blockBox = loc.getBlock().getBoundingBox();
                BoundingBox modifiedBox = new BoundingBox(blockBox.getMinX(), blockBox.getMinY(), blockBox.getMinZ(), blockBox.getMaxX(),
                        blockBox.getMinY() + 1.5, blockBox.getMaxZ());

                if ((LegacyMats.FENCE.contains(block.getType()) || LegacyMats.GATES.contains(block.getType()))
                        && LegacyMats.isSolid(block.getType()) && BotUtils.overlaps(playerBox, modifiedBox)) {
                    if (!locations.contains(block.getLocation())) {
                        standingOn.add(block);
                        locations.add(block.getLocation());
                    }
                }
            }
        }

        //Closest block comes first
        Collections.sort(standingOn, (a, b) ->
                Double.compare(BotUtils.getHorizSqDist(a.getLocation(), getLocation()), BotUtils.getHorizSqDist(b.getLocation(), getLocation())));

        this.standingOn = standingOn;
        return !standingOn.isEmpty();
    }

    @Override
    public List<Block> getStandingOn() {
        return standingOn;
    }

    @Override
    public boolean isBotOnGround() {
        return groundTicks != 0;
    }

    @Override
    public boolean areHandsOccupied() {
        return consumptionTicks != 0
            || currProjAttack != null;
    }

    // ~ SECTION FOR CUSTOM VARIABLES & SUCH THAT I, NOODLE, ADDED ~

    // Tick delays
    @Override
    public int getAttackDelay(double weaponDamage) {
        // Delay mostly based upon level
        int delay = statOffense.getBaseAttackDelay();
        
        // Also add some randomization, just for fun!
        // at max, changes it by a second in either direction
        // (this one's randomness doesn't change with level, because I don't want
        //  the super high level ones to spam completely, and you need some low level
        //  ones to still pose a decent threat)
        delay += Math.round((Math.random() * 2.0 - 1.0) * 15);

        // Slight changes based on personality
        if (isBotOfTemperment(Temperment.Aggressive))
            delay -= 3;
        else if (isBotOfTemperment(Temperment.Mellow))
            delay += 5;

        // Weak weapons are faster to make it that slight bit more balanced
        // (1.5 seconds faster for punch damage, gone to normal by the time you get to iron sword damage)
        delay -= (int)Math.round(MathUtils.remap(weaponDamage, 1.0, 6.0, 30.0, 0.0));
        
        // Clamp it, just in case
        if (delay < 0)
            delay = 0;

        return delay;
    }
    @Override
    public void setAttackDelay(double weaponDamage, double multiplier) {
        attackTicks = (int)Math.ceil(getAttackDelay(weaponDamage) * multiplier);
    }
    @Override
    public void setAttackDelay(double weaponDamage, double multiplier, int extraTicks) {
        attackTicks = (int)Math.ceil(getAttackDelay(weaponDamage) * multiplier) + extraTicks;
    }
    @Override
    public int getAttackTicks() { return this.attackTicks; }
    @Override
    public int getRangedAttackDelay() {
        // Delay mostly based upon level
        int delay = statOffense.getRangedAttackDelay();
        
        // Also add a LOT of randomization, just for fun!
        delay += Math.round((Math.random() * 2.0 - 1.0) * 60);

        // Slight changes based on personality
        if (isBotOfTemperment(Temperment.Mellow))
            delay += 20;
        else if (isBotOfPanache(Panache.Alchemist))
            delay += 90; // this means potion throwing. Very dangerous!!!
        else if (isBotOfPanache(Panache.Ranger))
            delay /= 2;
        
        // Clamp it, just in case
        delay = Math.max(delay, 30);

        return delay;
    }
    @Override
    public int getNonRangedAltAttackDelay() {
        // Delay mostly based upon level
        int delay = statOffense.getNonRangedAltAttackDelay();
        
        // Also add a LOT of randomization, just for fun!
        delay += Math.round((Math.random() * 2.0 - 1.0) * 40);
        
        // Clamp it, just in case
        delay = Math.max(delay, 60);

        return delay;
    }
    @Override
    public int getBlockDelay() {
        int delay = statMobility.calcRandomizedBlockDelay();

        // Slight changes based on personality
        if (isBotOfTemperment(Temperment.Mellow))
            delay /= 2; // the zen mindset of the mellow bots makes them nearly perfect builders!
        
        // Much lower if it's towering
        if (agent.isTowering(this.getBukkitEntity()))
            delay -= 12;
        
        // Level-of-detail modification
        if (this.LOD <= LOD_ALWAYS_PLACE_BLOCK_LEVEL)
            delay = 0;
        
        // Clamp it, just in case
        if (delay < 0)
            delay = 0;

        return delay;
    }
    @Override
    public void setBlockDelay() {
        blockTicks = getBlockDelay();
    }
    @Override
    public int getFallClutchDelay() {
        int delay = statMobility.calcRandomizedFallClutchDelay();

        // Slight changes based on personality
        if (isBotOfTemperment(Temperment.Mellow))
            delay -= 22; // the zen mindset of the mellow bots makes them perfect clutch-ers
        
        // Level-of-detail modification
        if (this.LOD <= LOD_ALWAYS_CLUTCH_LEVEL)
            delay = 0;

        // Clamp it, just in case
        if (delay < 0)
            delay = 0;

        return delay;
    }
    @Override
    public void setFallClutchDelay() {
        fallClutchTicks = getFallClutchDelay();
    }
    @Override
    public int getExtinguishSelfDelay() {
        int delay = statMobility.calcRandomizedExtinguishSelfDelay();

        // Slight changes based on goal context
        if (this.isGoalInvolvedWithEntity())
            delay += 40;
        
        // Level-of-detail modification
        if (this.LOD <= LOD_ALWAYS_EXTINGUISH_LEVEL)
            delay = 0;

        // Clamp it, just in case
        if (delay < 0)
            delay = 0;

        return delay;
    }
    @Override
    public void setExtinguishSelfDelay() {
        extinguishTicks = getExtinguishSelfDelay();
    }
    @Override
    public int getJumpDelay() {
        int delay = statMobility.calcRandomizedJumpDelay();

        // Slight changes based on personality
        if (isBotOfTemperment(Temperment.Mellow))
            delay += 5;
        else if (isBotOfTemperment(Temperment.Fearful))
            delay -= 5; // they're jumpy
        
        // Clamp it, just in case
        if (delay < 3)
            delay = 3;

        return delay;
    }
    @Override
    public void setJumpDelay() {
        jumpTicks = getJumpDelay();
    }
    @Override
    public void setPearlDelay() { setPearlDelay(1.0); }
    @Override
    public void setPearlDelay(double multiplier) {
        int delay = statMobility.calcRandomizedPearlDelay();

        // Slight changes based on personality
        if (isBotOfTemperment(Temperment.Fearful))
            delay -= 40; // they're more worried about... positioning?
        if (isBotOfPanache(Panache.Ranger))
            delay -= 30;
        else if (isBotOfPanache(Panache.Summoner))
            // to give them something else useful, really. Let's say they got them in creative mode
            delay -= 110;
        
        // Scale it
        delay = (int)Math.round(delay * multiplier);

        // Clamp it, just in case
        if (delay < 100)
            delay = 100;

        this.pearlTicks = delay;
    }

    // Floating point outputs
    @Override
    public double getSpeedFactor(double distance, boolean isSwimming) {
        double factor = 1.0;

        // Changes based upon bot state
        {
            // Slight changes to speed based upon level
            // from 90% to 105%
            factor *= statMobility.getBaseSpeedMultiplier();
    
            // Other changes to speed based on personality
            if (isBotOfTemperment(Temperment.Mellow))
                factor *= .85;
            if (isSwimming && isBotOfPanache(Panache.Angler))
                factor *= 1.125; // it's half-fish
        }
        // Changes based upon distance (i.e. rubber banding)
        {
            if (distance >= 20.0)
                factor *= 1.15;
            else if (distance >= 8.0)
                factor *= 1.0;
            else if (distance >= 1.25)
                factor *= 0.825;
            else
                factor *= 0.525; // this is pretty much to avoid it jumping back and forth too much
        }
        // POTION EFFECTS!! BECAUSE IT'S ALL JUST A FUCKING FACADE!!!
        {
            var botEntity = this.getBukkitEntity();
            if (botEntity.hasPotionEffect(PotionEffectType.SPEED))
                factor *= Math.pow(1.2, botEntity.getPotionEffect(PotionEffectType.SPEED).getAmplifier() + 1);
            if (botEntity.hasPotionEffect(PotionEffectType.SLOWNESS))
                factor *= Math.pow(0.85, botEntity.getPotionEffect(PotionEffectType.SLOWNESS).getAmplifier() + 1);
        }

        // Also slows down if it's fiddling with something
        if (this.areHandsOccupied())
            factor *= 0.5;

        return factor;
    }

    @Override
    public double getMaxAtypicalMovementSpeed() {
        return statMobility.getAtypicalMovementSpeed();
    }

    // Random chances (these have built in delays)
    @Override
    public boolean calcCanFallClutch() {
        return calcCanFallClutch(false);
    }
    @Override
    public boolean calcCanFallClutch(boolean prettyPlease) {
        if (this.LOD > LOD_ALWAYS_CLUTCH_LEVEL && fallClutchTicks != 0 && (!prettyPlease || Math.random() >= 0.25))
            return false;

        double chance = statMobility.getBaseFallClutchChance();

        if (prettyPlease)
            chance *= 2.0;

        // Modification based on personality
        if (isBotOfTemperment(Temperment.Mellow))
            chance = 1.0; // this is what they're putting all their mental energy towards

        // Level-of-detail modification
        if (this.LOD <= LOD_ALWAYS_CLUTCH_LEVEL)
            chance = 1.0;

        // this one is done in LegacyAgent, so the tick check has to be done here
        if (chance > Math.random())
            return true;
        return false;
    }
    @Override
    public boolean calcCanExtinguishSelf() {
        return this.calcCanExtinguishSelf(false);
    }
    @Override
    public boolean calcCanExtinguishSelf(boolean prettyPlease) {
        if (this.LOD > LOD_ALWAYS_EXTINGUISH_LEVEL && extinguishTicks != 0
            && (!prettyPlease || Math.random() >= 0.25))
            return false;

        double chance = statMobility.getBaseExtinguishSelfChance();

        // Less likely to do it when attacking or otherwise involved actively with an entity
        // This is because they're more "distracted",
        // but really it's just so lighting them on fire is a better strategy and so you can't stunlock them with fire aspect
        if (this.isGoalInvolvedWithEntity())
            chance *= 0.3;

        // Extra allowance in case it's dire
        if (prettyPlease)
            chance *= 2.65;

        // Level-of-detail modification
        if (this.LOD <= LOD_ALWAYS_EXTINGUISH_LEVEL)
            chance = 1.0;

        // this one is done in LegacyAgent, so the tick check has to be done here
        if (chance > Math.random()) {
            setExtinguishSelfDelay();
            return true;
        }
        return false;
    }
    @Override
    public boolean calcCanJump(double distFromTarget) {
        if (jumpTicks != 0)
            return false;

        double chance = MathUtils.remap(
            distFromTarget,
            5.0,
            20.0,
            statMobility.getBaseJumpChanceNear(),
            statMobility.getBaseJumpChanceFar());

        // changes based on personality
        if (isBotOfTemperment(Temperment.Mellow))
            chance -= 0.125;

        // it is MUCH liklier to do it if it needs to tower
        // (this is still used when pillaring even though the usual movement code isn't run;
        //   that horrible decoupling is the fault of the original devs, don't blame me)
        if (agent.isTowering(this.getBukkitEntity()))
            chance += 0.45;

        // Much less likely to do it if it's occupied
        if (this.areHandsOccupied())
            chance *= 0.35;

        // Clamp it just in case
        chance = Math.max(chance, 0.06667);

        if (chance > Math.random())
            return true;
        return false;
    }
    @Override
    public boolean calcCanPlaceBlock() {
        return calcCanPlaceBlock(false);
    }
    @Override
    public boolean calcCanPlaceBlock(boolean emergency) {
        // chance to bypass timer if it's REALLY important
        if (this.LOD > LOD_ALWAYS_PLACE_BLOCK_LEVEL && blockTicks != 0 && (!emergency || Math.random() >= 0.25))
            return false;

        double chance = statMobility.getBasePlaceBlockChance();

        // changes based on personality
        if (isBotOfTemperment(Temperment.Aggressive))
            chance += 0.15;
        else if (isBotOfTemperment(Temperment.Mellow))
            chance += 0.225; // they're focusing.

        // More likely to be able to place successfully when it's pillaring
        if (agent.isTowering(this.getBukkitEntity()))
            chance += 0.25;
        
        // Level-of-detail modification
        if (this.LOD <= LOD_ALWAYS_PLACE_BLOCK_LEVEL)
            chance = 1.0;

        if (chance > Math.random())
            return true;
        return false;
    }

    // Other personality/context-based things
    @Override
    public Material getBuildingBlock() {
        // the roll that decides it all...
        double rand = Math.random();

        // Reuse last used building block most of the time
        if (desiredRepeatBuildingBlock != null
            && rand < REUSE_BUILDING_BLOCK_CHANCE)
            return desiredRepeatBuildingBlock;
        
        boolean canReuseBlock = true;
        Material block = null;

        // Changes based upon dimension
        if (this.getDimension().equals(World.Environment.NETHER)) {
            // Most common is blackstone
            if (rand < 0.35)
                block = Material.BLACKSTONE;

            // Then cobble
            else if (rand < 0.7)
                block = Material.COBBLESTONE;

            // And sometimes fleshstone
            else if (rand < 0.9)
                block = Material.NETHERRACK;

            // And even rarer, the nether wood types
            else {
                if (Math.random() < 0.5)
                    block = Material.CRIMSON_PLANKS;
                else
                    block = Material.WARPED_PLANKS;
            }
        }
        else {
            // Personality overrides some rolls
            if (isBotOfPanache(Panache.Pyromaniac)) {
                if (rand < 0.15) {
                    canReuseBlock = false;
                    block = Material.TNT; // :)
                }
                else if (rand < 0.325)
                {
                    rand = Math.random();
                    if (rand < 0.2)
                        block = Material.WHITE_WOOL;
                    else if (rand < 0.4)
                        block = Material.BLACK_WOOL;
                    else if (rand < 0.6)
                        block = Material.ORANGE_WOOL;
                    else if (rand < 0.8)
                        block = Material.LIGHT_BLUE_WOOL;
                    else
                        block = Material.PURPLE_WOOL;
                }
            }
            else if (isBotOfPanache(Panache.Angler)) {
                if (rand < 0.025) {
                    canReuseBlock = false;
                    block = Material.DRIED_KELP;
                }
                else if (rand < 0.04) {
                    canReuseBlock = false;
                    block = Material.DARK_PRISMARINE;
                }
                else if (rand < 0.05) {
                    canReuseBlock = false;
                    block = Material.PRISMARINE;
                }
            }
                

            if (block == null) {
                // Primary block is a mix between cobble/cobbled deepslate/planks based on height
                // deepslate: -16 to 7
                // planks: 64 to 200
                if (rand < 0.925)
                {
                    double y = this.getY();
                    if (y < 32)
                    {
                        if (Math.random() > (y + 20.0) / 23.0)
                            block = Material.COBBLED_DEEPSLATE;
                    }
                    else
                    {
                        if (Math.random() < (y - 50.0) / 30.0)
                        {
                            rand = Math.random();
                            if (rand < 0.300)
                                block = Material.OAK_PLANKS;
                            else if (rand < 0.550)
                                block = Material.SPRUCE_PLANKS;
                            else if (rand < 0.700)
                                block = Material.BIRCH_PLANKS;
                            else if (rand < 0.825)
                                block = Material.DARK_OAK_PLANKS;
                            else if (rand < 0.900)
                                block = Material.JUNGLE_PLANKS;
                            else if (rand < 0.940)
                                block = Material.CHERRY_PLANKS;
                            else if (rand < 0.970)
                                block = Material.ACACIA_PLANKS;
                            else
                                block = Material.MANGROVE_PLANKS;
                        }
                    }
    
                    // Normal pool
                    if (block == null) {
                        rand = Math.random();
                        
                        if (rand < 0.85)
                            block = Material.COBBLESTONE;
    
                        // Some other types of stone, for some reason
                        else if (rand < 0.9)
                            block = Material.GRANITE;
                        else if (rand < 0.95)
                            block = Material.ANDESITE;
                        else
                            block = Material.DIORITE;
                    }
                }
                // Then dirt
                else
                    block = Material.DIRT;
            }
        }

        if (canReuseBlock)
            desiredRepeatBuildingBlock = block;
        else
            desiredRepeatBuildingBlock = null;
        return block;
    }
    @SuppressWarnings("unchecked")
    private static final WeightedList<Material> SILLY_BLOCKS = new WeightedList<Material>(
        new WeightedList.Pair<>(Material.BRICK_WALL, 100),
        new WeightedList.Pair<>(Material.ACACIA_FENCE, 70),
        new WeightedList.Pair<>(Material.IRON_BARS, 130),
        new WeightedList.Pair<>(Material.SEA_LANTERN, 100),
        new WeightedList.Pair<>(Material.GLOWSTONE, 100),
        new WeightedList.Pair<>(Material.TORCH, 800),
        new WeightedList.Pair<>(Material.WAXED_WEATHERED_CUT_COPPER_STAIRS, 130),
        new WeightedList.Pair<>(Material.RED_WOOL, 40),
        new WeightedList.Pair<>(Material.ORANGE_WOOL, 40),
        new WeightedList.Pair<>(Material.GREEN_WOOL, 40),
        new WeightedList.Pair<>(Material.WHITE_WOOL, 40),
        new WeightedList.Pair<>(Material.YELLOW_GLAZED_TERRACOTTA, 40),
        new WeightedList.Pair<>(Material.PINK_GLAZED_TERRACOTTA, 40),
        new WeightedList.Pair<>(Material.MAGENTA_GLAZED_TERRACOTTA, 40),
        new WeightedList.Pair<>(Material.GLASS, 400),
        new WeightedList.Pair<>(Material.LIME_STAINED_GLASS, 70),
        new WeightedList.Pair<>(Material.BLACK_CANDLE, 50),
        new WeightedList.Pair<>(Material.CYAN_CANDLE, 50),
        new WeightedList.Pair<>(Material.COARSE_DIRT, 60),
        new WeightedList.Pair<>(Material.ROOTED_DIRT, 60),
        new WeightedList.Pair<>(Material.NETHER_WART_BLOCK, 50),
        new WeightedList.Pair<>(Material.WARPED_WART_BLOCK, 50),
        new WeightedList.Pair<>(Material.DRIED_KELP_BLOCK, 60),
        new WeightedList.Pair<>(Material.CRAFTING_TABLE, 700),
        new WeightedList.Pair<>(Material.CHEST, 525),
        new WeightedList.Pair<>(Material.TRAPPED_CHEST, 50),
        new WeightedList.Pair<>(Material.BARREL, 300),
        new WeightedList.Pair<>(Material.STONECUTTER, 400),
        new WeightedList.Pair<>(Material.SCAFFOLDING, 500),
        new WeightedList.Pair<>(Material.OAK_LOG, 80),
        new WeightedList.Pair<>(Material.BIRCH_LOG, 80),
        new WeightedList.Pair<>(Material.LOOM, 300),
        new WeightedList.Pair<>(Material.COMPOSTER, 300),
        new WeightedList.Pair<>(Material.CAKE, 400),
        new WeightedList.Pair<>(Material.TNT, 350)
    );
    @Override
    public Material getSillyBuildingBlock() {
        // this doesn't have to be a full block or anything
        return SILLY_BLOCKS.getRandom();
    }
    @Override
    public Material getFoodItem() {
        Random rand = new Random();
        double r = rand.nextDouble();
        // Try to make part of its personality dictate its food
        Material f;
        if (rand.nextBoolean()) {
            f = tryGetFoodItem(this.panache, r);
            if (f != null) return f;
            f = tryGetFoodItem(this.temperment, r);
            if (f != null) return f;
        }
        else {
            f = tryGetFoodItem(this.temperment, r);
            if (f != null) return f;
            f = tryGetFoodItem(this.panache, r);
            if (f != null) return f;
        }
        // If there's still nothing, just go with the good-old default
        r = rand.nextDouble();
        if (r < 0.25) return Material.COOKED_PORKCHOP;
        if (r < 0.5) return Material.APPLE;
        if (r < 0.8) return Material.BREAD;
        return Material.COOKED_BEEF;
    }
    private Material tryGetFoodItem(Panache p, double r) {
        switch(p) {
            case Panache.Pyromaniac -> {
                // it. cooks things
                if (r < 0.1) return Material.COOKED_COD;
                if (r < 0.2) return Material.COOKED_RABBIT;
                if (r < 0.3) return Material.COOKED_SALMON;
                if (r < 0.45) return Material.BAKED_POTATO;
            }
            case Panache.Ranger -> {
                // it hunts game; poaching victims
                if (r < 0.1) return Material.RABBIT;
                if (r < 0.2) return Material.COOKED_RABBIT;
                if (r < 0.3) return Material.RABBIT_STEW;
                if (r < 0.4) return Material.CHICKEN;
                if (r < 0.5) return Material.COOKED_CHICKEN;
            }
            case Panache.Angler -> {
                // self explanatory
                if (r < 0.10) return Material.SALMON;
                if (r < 0.25) return Material.COOKED_SALMON;
                if (r < 0.35) return Material.COD;
                if (r < 0.50) return Material.COOKED_COD;
                if (r < 0.60) return Material.TROPICAL_FISH;
                if (r < 0.75) return Material.DRIED_KELP;
                // I would put pufferfish here but I think I might sometimes make them eat it so maybe not
            }
            case Panache.Alchemist -> {
                // it does wacky experiments or something
                // I'd love to put suspicious stew right here but that's require a lot of specialized code...
                if (r < 0.2) return Material.HONEY_BOTTLE;
                if (r < 0.3) return Material.MUSHROOM_STEW;
                if (r < 0.4) return Material.GOLDEN_CARROT;
            }
            case Panache.Summoner -> {
                // it has access to exotic animals (wish there were more...)
                // yeah, I guess this one just uses creative or something
                if (r < 0.2) return Material.COOKIE;
                if (r < 0.3) return Material.GOLDEN_CARROT;
                if (r < 0.4) return Material.PUMPKIN_PIE;
            }
            default -> { return null; }
        }
        return null;
    }
    private Material tryGetFoodItem(Temperment t, double r) {
        switch (t) {
            case Temperment.Aggressive -> {
                if (r < 0.2) return Material.COOKED_CHICKEN;
                if (r < 0.3) return Material.ROTTEN_FLESH;
                if (r < 0.4) return Material.COOKED_MUTTON;
            }
            case Temperment.Fearful -> {
                // this one's food sucks!
                if (r < 0.3) return Material.COOKIE;
                if (r < 0.4) return Material.MELON_SLICE;
                if (r < 0.5) return Material.DRIED_KELP;
            }
            case Temperment.Mellow -> {
                // this one's a vegan or something!
                if (r < 0.3) return Material.PUMPKIN_PIE;
                if (r < 0.4) return Material.BEETROOT;
                if (r < 0.5) return Material.SWEET_BERRIES;
                if (r < 0.65) return Material.APPLE;
                if (r < 0.85) return Material.POTATO;
                return Material.CARROT;
            }
            default -> { return null; }
        }
        return null;
    }
    @Override
    public ItemStack getPanacheItem() {
        Random rand = new Random();
        double roll = rand.nextDouble();
        Material m;
        int count = 1;
        switch (this.panache) {
            case Pyromaniac:
                if (roll < 0.235)
                    m = Material.TNT;
                else if (roll < 0.275)
                    m = Material.TNT_MINECART;
                else if (roll < 0.7) {
                    m = Material.GUNPOWDER;
                    count = rand.nextInt(2, 6);
                }
                else
                    m = Material.FLINT_AND_STEEL;
                break;
            case Ranger:
                if (roll < 0.3)
                    m = Material.BOW;
                else if (roll < 0.6)
                    m = Material.BOW;
                else if (roll < 0.65) {
                    m = Material.BREEZE_ROD;
                    count = rand.nextInt(1, 4);
                }
                else {
                    m = Material.WIND_CHARGE;
                    count = rand.nextInt(2, 7);
                }
                break;
            case Angler:
                // Trident somewhat rarely
                // (I want people to get these because usually they're just not relevant at all)
                if (roll < 0.2)
                    m = Material.TRIDENT;
                // Fish bucket usually
                else if (roll < 0.65) {
                    roll = rand.nextDouble();
                    m =
                        roll < 0.40 ? Material.PUFFERFISH_BUCKET :
                        roll < 0.60 ? Material.SALMON_BUCKET :
                        roll < 0.80 ? Material.COD_BUCKET :
                                      Material.TROPICAL_FISH_BUCKET;
                }
                // Then fishing rods also
                // (too lazy to add enchants to them :D)
                else
                    m = Material.FISHING_ROD;
                break;
            case Alchemist:
                boolean isSplash = roll < 0.5;
                roll = rand.nextDouble();
                PotionType type;
                if (isSplash)
                    type =
                        roll < 0.25 ? PotionType.HARMING :
                        roll < 0.50 ? PotionType.HEALING :
                        roll < 0.75 ? PotionType.WEAKNESS :
                                      PotionType.SLOWNESS;
                else // drinkable
                    type =
                        roll < 0.15 ? PotionType.FIRE_RESISTANCE :
                        roll < 0.30 ? PotionType.INVISIBILITY :
                        roll < 0.40 ? PotionType.WATER_BREATHING :
                        roll < 0.60 ? PotionType.HEALING :
                        roll < 0.70 ? PotionType.LEAPING :
                        roll < 0.85 ? PotionType.SWIFTNESS :
                                      PotionType.REGENERATION;
                ItemStack item = new ItemStack(isSplash ? Material.SPLASH_POTION : Material.POTION);
                PotionMeta meta = (PotionMeta)item.getItemMeta();
                meta.setBasePotionType(type);
                item.setItemMeta(meta);
                return item;
            case Summoner:
                if (roll < 0.375) return null;
                m = roll < 0.4 ? Material.END_CRYSTAL // lol!
                    : roll < 0.75 ? Material.CREEPER_SPAWN_EGG
                    : roll < 0.825 ? Material.ZOMBIE_SPAWN_EGG
                    : roll < 0.875 ? Material.BREEZE_SPAWN_EGG
                    : roll < 0.925 ? Material.SLIME_SPAWN_EGG
                    : Material.SKELETON_SPAWN_EGG;
                break;
            case Normal:
                if (roll < 0.025) {
                    m = Material.HEAVY_CORE;
                    break;
                }
            default:
                return null;
        }
        ItemStack item = new ItemStack(m, count);
        // Damage it if it's damageable
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof Damageable damageable) {
            int maxDamage = m.getMaxDurability();
            if (maxDamage > 0) {
                damageable.setDamage(Math.min(maxDamage - 1,
                    rand.nextInt((int)Math.floor(maxDamage * 0.375), (int)Math.floor(maxDamage * 0.9) + 1)));
                item.setItemMeta(meta);
            }
        }
        return item;
    }
    @Override
    public ItemStack getFunnyItem() {
        Random rand = new Random();
        double roll = rand.nextDouble();
        ItemStack item;
        if (roll < 0.0325) // just cuz, sometimes give/show a diamond!
            item = new ItemStack(Material.DIAMOND, 1);
        else if (roll < 0.1) { // mini #1 reference
            item = new ItemStack(Material.YELLOW_STAINED_GLASS);
            var meta = item.getItemMeta();
            meta.displayName(net.kyori.adventure.text.Component.text("Lucky Glass",
                TextColor.color(0xfcd825), TextDecoration.BOLD));
            item.setItemMeta(meta);
        }
        else if (roll < 0.16) { // mini #2 reference
            item = new ItemStack(Material.STICK);
            var meta = item.getItemMeta();
            meta.displayName(net.kyori.adventure.text.Component.text("Boomstick",
                TextColor.color(0xf92525), TextDecoration.BOLD));
            meta.setEnchantmentGlintOverride(true);
            item.setItemMeta(meta);
        }
        else if (roll < 0.225) { // just for you!
            item = new ItemStack(Material.POPPY);
            var meta = item.getItemMeta();
            meta.displayName(net.kyori.adventure.text.Component.text("From a secret admirer...",
                TextColor.color(0xFFFFFF), TextDecoration.ITALIC));
            item.setItemMeta(meta);
        }
        else if (roll < 0.315) { // aahhh!
            item = new ItemStack(Material.REDSTONE, rand.nextInt(1, 9));
            var meta = item.getItemMeta();
            meta.displayName(net.kyori.adventure.text.Component.text("Blood", TextColor.color(255, 50, 50)));
            item.setItemMeta(meta);
        }
        else if (roll < 0.4) { // it's cool if they drop
            int disc = rand.nextInt(1, 12);
            item = new ItemStack(
                disc == 0  ? Material.MUSIC_DISC_13 :
                disc == 1  ? Material.MUSIC_DISC_CHIRP :
                disc == 2  ? Material.MUSIC_DISC_MELLOHI :
                disc == 3  ? Material.MUSIC_DISC_WARD :
                disc == 4  ? Material.MUSIC_DISC_CAT :
                disc == 5  ? Material.MUSIC_DISC_FAR :
                disc == 6  ? Material.MUSIC_DISC_STAL :
                disc == 7  ? Material.MUSIC_DISC_11 :
                disc == 8  ? Material.MUSIC_DISC_BLOCKS :
                disc == 9  ? Material.MUSIC_DISC_MALL :
                disc == 10 ? Material.MUSIC_DISC_STRAD :
                             Material.MUSIC_DISC_WAIT
            );
        }
        else if (roll < 0.5) { // real currency reference
            item = new ItemStack(Material.SUNFLOWER, rand.nextInt(2, 17));
            var meta = item.getItemMeta();
            meta.displayName(net.kyori.adventure.text.Component
                .text("Swagbux").color(TextColor.color(0xFFFB19)));
            item.setItemMeta(meta);
        }
        else if (roll < 0.6) { // my favorite one
            item = new ItemStack(Material.PAPER);
            var meta = item.getItemMeta();
            meta.displayName(net.kyori.adventure.text.Component.text("5 Bucks"));
            item.setItemMeta(meta);
        }
        else if (roll < 0.7) { // easy use, easy laugh
            item = new ItemStack(Material.NAME_TAG);
            var meta = item.getItemMeta();
            roll = random.nextDouble();
            meta.displayName(net.kyori.adventure.text.Component.text(
                roll < 0.2  ? NamingHelper.IGN_NAP :
                roll < 0.35 ? NamingHelper.IGN_DAR :
                roll < 0.5  ? "BagpipeBovine" :
                roll < 0.65 ? "MrPtezd" :
                roll < 0.85 ? "Grumm" :
                              "jeb_"));
            item.setItemMeta(meta);
        }
        else if (roll < 0.77) { // unexpected funny sentences
            item = new ItemStack(Material.WRITABLE_BOOK);
            var meta = (WritableBookMeta)item.getItemMeta();
            roll = random.nextDouble();
            meta.addPage(
                roll < 0.3 ? BotChatDict.getSentence(BotChatMessageTopic.Boredom) :
                roll < 0.6 ? this.getBotName() + " was here" :
                roll < 0.8 ? "behind you." :
                             "made you look");
            item.setItemMeta(meta);
        }
        else if (roll < 0.82) { // it's an interactable item we wouldn't get otherwise, that's enough
            item = new ItemStack(Material.GOAT_HORN);
            var meta = (MusicInstrumentMeta)item.getItemMeta();
            roll = random.nextDouble();
            meta.setInstrument(
                roll < 0.4  ? MusicInstrument.PONDER_GOAT_HORN :
                roll < 0.75 ? MusicInstrument.SING_GOAT_HORN :
                              MusicInstrument.SEEK_GOAT_HORN);
            item.setItemMeta(meta);
        }
        else if (roll < 0.86) { // leads to emergent gameplay!
            item = new ItemStack(Material.SUSPICIOUS_STEW);
            var meta = (SuspiciousStewMeta)item.getItemMeta();
            if (random.nextBoolean())
                meta.addCustomEffect(SuspiciousEffectEntry.create(PotionEffectType.REGENERATION, 200), true);
            else
                meta.addCustomEffect(SuspiciousEffectEntry.create(PotionEffectType.WITHER, 200), true);
            item.setItemMeta(meta);
        }
        else if (roll < 0.92) // self-explanatory
            item = new ItemStack(Material.SEA_PICKLE, rand.nextInt(3, 14));
        else if (roll < 0.96) // it's funny if they have a billion priceless paintings
            item = new ItemStack(Material.PAINTING, rand.nextInt(1, 48));
        else // supersized reference
            item = new ItemStack(Material.SALMON_BUCKET);
        return item;
    }
    @Override
    public ItemStack getChestItem() {
        Random rand = new Random();
        double roll = rand.nextDouble();
        // Usually a somewhat boring item
        if (roll < 0.375) {
            Material m;
            // randomizes type
            switch (rand.nextInt(0, 8))
            {
                case 0: m = Material.STICK; break;
                case 1: m = Material.STRING; break;
                case 2: m = Material.TORCH; break;
                case 3: m = Material.ROTTEN_FLESH; break;
                case 4: m = Material.PAPER; break;
                case 5: m = Material.CLOCK; break;
                case 6: m = Material.IRON_NUGGET; break;
                default:
                case 7: m = Material.COBWEB; break;
            }
            // randomize size also
            return new ItemStack(m, rand.nextInt(1, 5));
        }
        // Sometimes blocks
        if (roll < 0.575) {
            Material block = this.getBuildingBlock();
            // also randomize the stack size
            return new ItemStack(block, rand.nextInt(1, Math.min(5, block.getMaxStackSize() + 1)));
        }
        // Sometimes food
        if (roll < 0.825) {
            Material food = this.getFoodItem();
            // also randomize the stack size
            return new ItemStack(food, rand.nextInt(1, Math.min(5, food.getMaxStackSize() + 1)));
        }
        // Sometimes panache-based
        if (roll < 0.9) {
            var item = getPanacheItem();
            if (item != null)
                return item;
        }
        // Rarely a silly item
        return getFunnyItem();
    }
    @Override
    public TextColor getChatMessageColor() {
        return this.chatMessageColor;
    }
    @Override
    public boolean isAngryAtPlayer() {
        return this.goal != null && this.goal.isAngryAtPlayer();
    }

    // ~ SECTION OVER! ~

    // Chat stuff
    @Override
    public void setBaseTalkativeness(double val) {
        this.talkativeness = Math.clamp(val, 0.0, 1.0);
    }
    @Override
    public double getBaseTalkativeness() {
        return talkativeness;
    }
    @Override
    public double getEffectiveTalkativeness() {
        // extra check so invis bots (with no armor) don't talk
        double effectiveTalkativeness = this.talkativeness;
        if (this.getBukkitEntity().hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            double visibility = 1.0;
            var item = this.getItemBySlot(EquipmentSlot.HEAD);
            if (item == null || item.isEmpty()) visibility -= 0.15;
            item = this.getItemBySlot(EquipmentSlot.BODY);
            if (item == null || item.isEmpty()) visibility -= 0.4;
            item = this.getItemBySlot(EquipmentSlot.LEGS);
            if (item == null || item.isEmpty()) visibility -= 0.35;
            item = this.getItemBySlot(EquipmentSlot.FEET);
            if (item == null || item.isEmpty()) visibility -= 0.1;
            effectiveTalkativeness = Math.max(0.0, effectiveTalkativeness * visibility);
        }
        return effectiveTalkativeness;
    }
    @Override
    public BotChatPersonality getChatPersonality() {
        return this.chatPersonality;
    }
    @Override
    public boolean tryRespondToBotConversation(Terminator other, int maxDepth) {
        if (other == null || maxDepth < 1)
            return false;
        // Copy all normal checks out here so we don't waste the scheduler's time
        Random rand = new Random();
        if (rand.nextDouble() >= CHAT_CONVERSATION_BOT_CONTINUE_CHANCE)
            return false;
        // decided to bypass this check just because it's so funny when they talk to each other
        // if (rand.nextDouble() >= this.getEffectiveTalkativeness())
        //     return false;
        
        scheduler.runTaskLater(plugin, () -> {
            // (decided it was funnier if bots can respond to dead ones)
            // if (!other.isBotAlive())
            //     return;

            // Actually send the message
            BotChatPrompt prompt = new BotChatPrompt(
                BotChatPrompt.BotChatMessageTopic.ConversationRespondBot, (Player)other.getBukkitEntity());
            this.trySendChatMessage(prompt, true);

            // maybe try to respond... again!
            if (maxDepth > 1)
                other.tryRespondToBotConversation(this, maxDepth - 1);
        }, rand.nextInt(CHAT_CONVERSATIONAL_INTERVAL_BOT_MIN, CHAT_CONVERSATIONAL_INTERVAL_BOT_MAX));
        return true;
    }
    @Override
    public boolean tryRespondToPlayerConversation(Player other, String message) {
        if (other == null)
            return false;
        if (System.currentTimeMillis() - timeLastSentPlayerResponse
            < CHAT_CONVERSATION_MIN_RESPONSE_SEPARATION_MS)
            return false;
        // Copy all normal checks out here so we don't waste the scheduler's time
        if (this.isAngryAtPlayer())
            return false;
        // we're more likely to reply if it's prompted (we started it or the player mentioned us)
        // (this probably doesn't happen often, so it makes us REAL likely to reply)
        boolean prompted = (lastConversedPlayer != null && lastConversedPlayer.equals(other.getUniqueId()))
            || message.contains(this.getBotName().toLowerCase())
            || message.contains(this.getBotIdentifyingName().toLowerCase())
            || message.contains(ChatUtils.getNameFromPlayer(this.getBukkitEntity()).toLowerCase());
        Random rand = new Random();
        if ((prompted && rand.nextDouble() >= CHAT_CONVERSATION_PLAYER_CONTINUE_CHANCE_MENTIONED) ||
            (!prompted && rand.nextDouble() >= CHAT_CONVERSATION_PLAYER_CONTINUE_CHANCE
                    && rand.nextDouble() >= this.getEffectiveTalkativeness()))
            return false;

        scheduler.runTaskLater(plugin, () -> {
            if (this.isAngryAtPlayer())
                return;

            // Actually send the message
            BotChatPrompt prompt = new BotChatPrompt(
                BotChatPrompt.BotChatMessageTopic.ConversationRespondPlayer, other);
            this.trySendChatMessage(prompt, true);
        }, rand.nextInt(CHAT_CONVERSATIONAL_INTERVAL_PLAYER_MIN, CHAT_CONVERSATIONAL_INTERVAL_PLAYER_MAX));
        this.timeLastSentPlayerResponse = System.currentTimeMillis();
        return true;
    }
    @Override
    public boolean trySendKillTargetChatMessage(org.bukkit.entity.Entity entity, boolean direct) {
        if (entity == null)
            return false;
        UUID targetUUID = entity.getUniqueId();
        if (plugin.getManager().hasBeenDeathGloated(targetUUID))
            return false;
        BotChatMessageTopic topic;
        if (entity instanceof Player) {
            // Check if this is the final player
            boolean killedLastPlayer = true;
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!PlayerUtils.isInvincible(p.getGameMode()) &&
                    !PlayerUtils.isBot(p) &&
                    !p.isDead())
                {
                    killedLastPlayer = false;
                    break;
                }
            }
            topic = killedLastPlayer
                ? BotChatMessageTopic.GotTheFinalKill
                : direct
                ? BotChatMessageTopic.GotAKillPlayerDirect
                : BotChatMessageTopic.GotAKillPlayerIndirect;
        }
        else
            topic = BotChatMessageTopic.GotAKillNonPlayer;
        if (!this.trySendChatMessage(new BotChatPrompt(topic, entity), true))
            return false;
        plugin.getManager().declareDeathGloated(targetUUID);
        return true;
    }
    @Override
    public boolean trySendChatMessage(BotChatPrompt prompt, boolean alwaysSend) {
        return trySendChatMessage(prompt, 0.0, alwaysSend);
    }
    @Override
    public boolean trySendChatMessage(BotChatPrompt prompt, double extraFailChance) {
        return trySendChatMessage(prompt, extraFailChance, false);
    }
    private boolean trySendChatMessage(BotChatPrompt prompt, double extraFailChance, boolean alwaysSend) {
        if (!TerminatorPlusPlus.doBotsTalk())
            return false;

        if (!alwaysSend) {
            if (Math.random() < extraFailChance)
                return false;

            if (Math.random() >= getEffectiveTalkativeness())
                return false;
        }
        
        // Get the message first
        String genMessage = prompt.generateChatMessage(this.chatPersonality, this.panache);
        net.kyori.adventure.text.Component message;
        
        // Sending it in chat is easy
        if (TerminatorPlusPlus.doBotsTalkInChat()) {
            // Generate the message w/ the username (and possibly with color)
            message = net.kyori.adventure.text.Component.text('<' + this.displayName + "> ").append(
                TerminatorPlusPlus.isChatColored()
                ? net.kyori.adventure.text.Component.text(genMessage, this.chatMessageColor)
                : net.kyori.adventure.text.Component.text(genMessage));

            // Just send it to all players
            if (!TerminatorPlusPlus.isBotChatProximity())
                plugin.sendGlobalChatMessage(message);
            // Except for if it has to have a proximity check
            else {
                Location botLoc = this.getLocation();
                for (Player p : plugin.getServer().getOnlinePlayers()) {
                    if (WorldUtils.realDistance(botLoc, p.getLocation()) <= TerminatorPlusPlus.PROXIMITY_CHAT_DISTANCE_BOTS)
                        p.sendMessage(message);
                }
            }
        }
        // Putting it above its head is a little more difficult
        if (TerminatorPlusPlus.doBotsTalkAboveHeads())
        {
            message = net.kyori.adventure.text.Component.text(genMessage, this.chatMessageColor);
            // But we don't have to worry about it. Send it off to another method to worry about!
            plugin.getChatWorldManager()
                .createOverheadChatMessage(this.getBukkitEntity(), message);
        }
        return true;
    }

    // The higher this value is, the closer the Y is to the original (asymptotically)
    // - if target's below, it prioritizes horizontal movement
    // - if target's above, it prioritizes vertical movement
    // ^ this is optimized for hills basically. Don't dig down if you can just walk down,
    //   and don't dig into them if you can jump/pillar up
    private static final double MOVE_NEG_Y_STRETCH_FACTOR = -2.25;
    private static final double MOVE_POS_Y_STRETCH_FACTOR = -29.0;
    private static final double MOVE_POS_Y_CUTOFF = 24.0;
    private static final double MOVE_POS_Y_DIG_PREV_SF_MIN = 0.835;
    private static final double MOVE_POS_Y_DIG_PREV_SF_MAX = 1.4;
    private static final double MOVE_POS_Y_DIG_PREV_C = 15.0;
    private static final double MOVE_POS_Y_DIG_PREV_EX = 1.4;
    @Override
    public double transformMoveY(double baseY, double horizDist) {
        // No clamp if it's negative, because it just levels out
        // -- and we want it to just more horizontally if it's really laterally far away
        if (baseY < 0.0)
            return MOVE_NEG_Y_STRETCH_FACTOR * Math.log(baseY / MOVE_NEG_Y_STRETCH_FACTOR + 1.0);

        if (this.extraDigPrevention) {
            double stretchFac = MathUtils.remap(horizDist, 2.5, 30.0,
                MOVE_POS_Y_DIG_PREV_SF_MIN, MOVE_POS_Y_DIG_PREV_SF_MAX);
            if (baseY > MOVE_POS_Y_DIG_PREV_C) {
                return
                    Math.pow(stretchFac * MOVE_POS_Y_DIG_PREV_C, MOVE_POS_Y_DIG_PREV_EX)
                    + baseY - MOVE_POS_Y_DIG_PREV_C;
            }
            return
                Math.pow(stretchFac * baseY, MOVE_POS_Y_DIG_PREV_EX);
        }

        // We gotta clamp it though if it's positive. We don't want it trying to pillar up to y=1000
        if (baseY > MOVE_POS_Y_CUTOFF) {
            return
                MOVE_POS_Y_STRETCH_FACTOR * Math.log(MOVE_POS_Y_CUTOFF / MOVE_POS_Y_STRETCH_FACTOR + 1.0)
                + baseY - MOVE_POS_Y_CUTOFF;
        }
        return MOVE_POS_Y_STRETCH_FACTOR * Math.log(baseY / MOVE_POS_Y_STRETCH_FACTOR + 1.0);
    }

    @Override
    public Temperment getBotTemperment() {
        return this.temperment;
    }
    @Override
    public void setBotTempermentOrRandomize(Temperment t, int skillPoints) {
        if (t == null)
            t = Terminator.getRandomTemperment(skillPoints);
        this.temperment = t;
        this.chatPersonality = BotChatPrompt.convertToChatPersonality(this.temperment);
    }
    @Override
    public boolean isBotOfTemperment(Temperment t) {
        return this.temperment == t;
    }

    @Override
    public Panache getBotPanache() {
        return this.panache;
    }
    @Override
    public void setBotPanacheOrRandomize(Panache p, int skillPoints) {
        if (p == null)
            p = Terminator.getRandomPanache(skillPoints);
        this.panache = p;
        // Also randomize panache extra if applicable
        switch (this.panache) {
            case Alchemist:
                double invisChance = 0.02
                    + 0.18 * Math.max(1.0, skillPoints / NaturalBotSpawner.NATURAL_BOT_MAX_LEVEL_MAX);
                if (skillPoints > 18 &&
                    !plugin.getManager().getNatBotSpawner()
                        .isBotOfAnyRaid(this.getBukkitEntity().getUniqueId()) &&
                    Math.random() < invisChance)
                {
                    this.panacheExtra = PanacheExtra.Invisible;
                    break;
                }
            default:
                this.panacheExtra = PanacheExtra.None;
                break;
        }
    }
    @Override
    public boolean isBotOfPanache(Panache p) {
        return this.panache.equals(p);
    }
    @Override
    public boolean isBotOfPanacheExtra(PanacheExtra pe) {
        return this.panacheExtra.equals(pe);
    }

    @Override
    public void trackNewTickLocation(Location loc) {
        // If no previous location, just silently jot it down and move on
        if (oldLocation == null) {
            oldLocation = loc;
            return;
        }

        // If in a different dimension, SCRAP EVERYTHING!
        if (!oldLocation.getWorld().getEnvironment().equals(loc.getWorld().getEnvironment())) {
            oldLocation = loc;
            mostRecentMovements.clear();
            return;
        }

        mostRecentMovements.add(0, oldLocation.distance(loc));
        while (mostRecentMovements.size() > RECENT_MOVEMENTS_STORED) {
            mostRecentMovements.removeLast();
        }
        oldLocation = loc;
    }

    @Override
    public double getCurrentCumulativeSpeed(int collectiveTickCount) {
        int actuallyCounted = collectiveTickCount < mostRecentMovements.size()
            ? collectiveTickCount : mostRecentMovements.size();
        if (actuallyCounted <= 0)
            return 0.0;
        
        double sum = 0.0;
        for (int i = 0; i < actuallyCounted; ++i) {
            sum += mostRecentMovements.get(i);
        }
        return sum / mostRecentMovements.size() / 15.0;
    }

    private void setDebugInfoAsName() {
        // setNewNameAndSendPackets(
        //     displayName
        //     + " [" + NamedTextColor.GREEN + (goal == null ? "null" : goal.getName()) + ChatColor.RESET
        //     + ": " + NamedTextColor.BLUE + boredomTicks + ChatColor.RESET
        //     + "]"
        // );
    }

    private void setNewNameAndSendPackets(String name) {
        // // Turns out this doesn't work because the bot is a mock-player, and the game profile's fake username overrides
        // // any custom entity name given... oh well...
        // // ^ that stuff is NOT true by the way! it's because the packets just weren't getting distributed
        // // actually it's a completely different issue; there's not an easy way to change the bot's game profile.
        // this.getBukkitEntity().setCustomName(name);
        // sendPacket(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, this));
    }

    @Override
    public void updateDebugVerbosity(int newVerbosity) {
        // Create the debug armor stand if it has to
        if (newVerbosity >= 3) {
            if (this.debugArmorStand == null) {
                this.debugArmorStand = (CraftArmorStand)this.getLocation().getWorld().spawnEntity(this.getLocation(), EntityType.ARMOR_STAND, false);
                this.debugArmorStand.setGlowing(true);
                this.debugArmorStand.setGravity(false);
                this.debugArmorStand.setInvulnerable(true);
                this.debugArmorStand.setCustomName(this.displayName + "'s Target");
                //this.debugArmorStand.setCustomName(net.minecraft.network.chat.Component.literal(this.getDisplayName() + "'s Target"));
                this.debugArmorStand.setCustomNameVisible(true);
            }
        }
        else {
            if (this.debugArmorStand != null) {
                this.debugArmorStand.remove();
            }
        }

        // Reset the name if it has to
        if (newVerbosity >= 1)
            setDebugInfoAsName();
        else
            setNewNameAndSendPackets(this.displayName);

    }

    @Override
    public void tryUpdateDebugTargetPos(Location loc) {
        if (debugArmorStand != null) {
            // // don't think you need this for different dimensions, if that's even relevant
            // if (!debugArmorStand.getLocation().getWorld().getEnvironment().equals(loc.getWorld().getEnvironment()))
            //     debugArmorStand.teleport(loc);
            // else
            //     debugArmorStand.
            debugArmorStand.teleport(loc);
        }
    }

    @Override
    public void trySetDebugTargetPosVisibility(boolean visible) {
        if (debugArmorStand != null) {
            debugArmorStand.setVisible(visible);
        }
    }

    @Override
    public int getBoredomDelay() {
        return boredomTicks;
    }

    @Override
    public void setBoredomDelay(int boredomTicks) {
        this.boredomTicks = boredomTicks;
    }

    @Override
    public Goal getGoal() {
        return goal;
    }

    @Override
    public void setGoal(Goal goal) {
        // Set/reset some counters
        if (goal instanceof FleeGoal && !(this.goal instanceof FleeGoal)) {
            this.fleeingDamageTaken = 0.0;
            this.fleeingHitsTaken = 0;
        }

        // Set boredom
        if (goal == null)
            this.setBoredomDelay(0);
        else
            this.setBoredomDelay(goal.getBaseBoredomTicks());

        // Set goal itself
        this.goal = goal;
        if (TerminatorPlusPlus.isDebugVerbosity(2))
            plugin.sendGlobalChatMessage("Bot \""
                + this.displayName + "\" changed goal to: "
                + (goal == null ? "null" : goal.getName())
                + ", boredom ticks: " + this.boredomTicks);
    }

    private boolean tryToRandomlyAttackNearbyNonPlayerEntity() {
        List<UUID> possibleEntities = new ArrayList<UUID>();
        UUID curr, botID = this.getBukkitEntity().getUniqueId();
        boolean lowHealth = this.getBotHealth() <= this.getMaxHealth() / 3.0;
        for (var entity : this.getLocation().getWorld().getNearbyEntities(
            this.getBotBoundingBox().expand(35.0),
            e -> {
                return
                    LegacyEnts.WANTS_TO_FIGHT.contains(e.getType()) &&
                    // ALSO don't try to attack one that will fight back if we're too low on health...
                    !(lowHealth && LegacyEnts.FIGHTS_BACK.contains(e.getType()));
            }))
        {
            curr = entity.getUniqueId();
            if (!curr.equals(botID)) {
                possibleEntities.add(curr);
            }
        }

        // Select one and try to attack it if we found any
        if (!possibleEntities.isEmpty()) {
            UUID selected = possibleEntities.get(
                MathUtils.clamp(
                    (int)(Math.random() * possibleEntities.size()),
                    0, possibleEntities.size())
                );
            setAttackGoal(selected, false);
            return true;
        }
        return false;
    }

    @Override
    public void selfSetNewGoal() {
        double rand = Math.random();
        Goal newGoal = null;
        this.goal = null;
        // Some personalities have a set overriding starting/boredom goal
        if (isBotOfTemperment(Temperment.Mellow)) {
            // (this one doesn't attack if not provoked)
            // chance to wander
            if (rand < 0.375)
                newGoal = new WanderGoal(425, this.getLocation(), true);
            // chance to follow, but it's chill about it :)
            else if (rand < 0.725)
                newGoal = tryCreateFollowGoal(false);
            // otherwise it builds some bullshit
            if (newGoal == null)
                newGoal = new PlaceBlockGoal(
                    WorldUtils.getRandomBlockAboveGround(this.getLocation(), 2.0, 6.5, SearchBlockMode.PlaceMode()),
                    this.getSillyBuildingBlock(), 150);
        }
        else if (isBotOfTemperment(Temperment.Aggressive)) {
            // Always attack
            setAttackGoal();
        }
        // If nothing is preferred to start with, they each have their own random chances
        if (newGoal == null && this.goal == null) {
            double extraRandomMobAttackChance = 0.0;
            boolean doNonAttackGoals = true;

            if (isBotOfPanache(Panache.Pyromaniac)) {
                // Chance to just place TNT down somewhere (& ignite it)
                if (rand < (0.075 + this.statOffense.levelFactor() * 0.075)) {
                    final Location placeLoc = WorldUtils.getRandomBlockAboveGround(this.getLocation(),
                        2.5, 10.0, SearchBlockMode.PlaceMode());
                    if (placeLoc != null) {
                        newGoal = new PlaceBlockGoal(placeLoc, Material.TNT, 300, true);
                    }
                }
                // Random chance to try to- FIRE! FIRE! FIRE!
                if (newGoal == null && rand < 0.335) {
                    // Search for TNT in a radius, and prioritize lighting it
                    Location fireLoc = WorldUtils.findBlockInRange(Material.TNT, this.getLocation(), 10);
                    // Otherwise, just light some random block on fire, that's still fun
                    if (fireLoc == null)
                        fireLoc = WorldUtils.getRandomBlockAboveGround(this.getLocation(),
                            2.0, 8.0, SearchBlockMode.PlaceMode());
                    newGoal = new IgniteGoal(375, fireLoc.getBlock().getLocation());
                }
                extraRandomMobAttackChance += 0.1;
            }
            else if (isBotOfTemperment(Temperment.Aggressive)) {
                extraRandomMobAttackChance += 0.05; // (don't do it by that much because you mostly want to fight players)
                doNonAttackGoals = false;
            }

            // Otherwise, just take the basic selection
            if (newGoal == null) {
                if (doNonAttackGoals) {
                    // chance to wander
                    if (rand < 0.275)
                        newGoal = new WanderGoal(450, this.getLocation(), true);
                    // chance to follow a player around
                    else if (rand < 0.4)
                        trySetFollowGoal(!isBotOfTemperment(Temperment.Mellow)); // mellow bots should never get here, but it's a principled lifestyle
                    // chance to build some bullshit
                    else if (rand < 0.525)
                        newGoal = new PlaceBlockGoal(
                            WorldUtils.getRandomBlockAboveGround(this.getLocation(), 2.0, 8.0, SearchBlockMode.PlaceMode()),
                            this.getSillyBuildingBlock(), 325);
                }
                if (newGoal == null) {
                    // Chance to start a fight, unprovoked
                    if (rand >= (0.65 + extraRandomMobAttackChance) || !tryToRandomlyAttackNearbyNonPlayerEntity())
                        // Chance to try to attack for a little bit
                        setAttackGoal();
                }
            }
        }
        if (newGoal == null) {
            if (this.goal == null)
                TerminatorPlusPlus.log(Level.WARNING, "selfSetNewGoal() didn't set its own goal with temperment \""
                    + temperment.name() + "\" and panache \"" + panache.name() + "\"");
        }
        else
            this.setGoal(newGoal);
    }

    @Override
    public FollowGoal tryCreateFollowGoal(boolean canMenace) {
        // Find nearest player
        Location loc = this.getLocation();
        Player nearest = null;
        double distSqd, minDistSqd = 300.0 * 300.0; // max of like 300 blocks for feasibility reasons
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (PlayerUtils.isBot(p) || PlayerUtils.isInvincible(p.getGameMode()))
                continue;
            distSqd = WorldUtils.realDistanceSquared(loc, p.getLocation());
            if (distSqd >= minDistSqd)
                continue;
            minDistSqd = distSqd;
            nearest = p;
        }

        if (nearest == null)
            return null;
        return createFollowGoal(nearest.getUniqueId(), canMenace);
    }
    @Override
    public FollowGoal createFollowGoal(@NotNull UUID specifiedTarget, boolean canMenace) {
        // it should do this for a while (35 to 90 seconds)
        int boredTime = 700 + (int)(Math.random() * 1_100);
        return new FollowGoal(boredTime, this, specifiedTarget, canMenace);
    }
    @Override
    public boolean trySetFollowGoal(boolean canMenace) {
        FollowGoal followGoal = tryCreateFollowGoal(canMenace);
        if (followGoal == null)
            return false;
        this.setGoal(followGoal);
        return true;
    }
    @Override
    public void setFollowGoal(@NotNull UUID target, boolean canMenace) {
        this.setGoal(this.createFollowGoal(target, canMenace));
    }

    @Override
    public void setAttackGoal() {
        setAttackGoal(null, true);
    }
    @Override
    public void setAttackGoal(UUID specifiedTarget, boolean targetIsPlayer) {
        int boredTime = 350 + (int)(Math.random() * 550);

        // Edit the boredom time based on its temperment
        if (isBotOfTemperment(Temperment.Aggressive))
            boredTime = (int)(boredTime * 1.8);
        else if (isBotOfTemperment(Temperment.Mellow))
            boredTime = (int)(boredTime * 0.7);

        // They all just attack normally...
        // except for the pyromaniac.
        if (isBotOfPanache(Panache.Pyromaniac)) {
            this.setGoal(
                specifiedTarget != null ?
                new IgniteGoal(boredTime, specifiedTarget, true)
                : new IgniteGoal(boredTime, EnumTargetGoal.NEAREST_VULNERABLE_PLAYER));
            return;
        }
        this.setGoal(
            specifiedTarget != null ? 
            new AttackGoal(this, boredTime, specifiedTarget, targetIsPlayer)
            : new AttackGoal(this, boredTime));
    }

    @Override
    public boolean isGoalInvolvedWithEntity() {
        return this.goal != null &&
            (this.goal.getEndGoal().equals(EndGoal.Attack) ||
             this.goal.getTargetType() != null ||
             this.goal.getOverridingUUID() != null);
    }

    @Override
    public boolean isGoalToAttackEntity() {
        return this.goal != null &&
            (this.goal.getEndGoal().equals(EndGoal.Attack) ||
             (this.goal.getEndGoal().equals(EndGoal.Burn) &&
              this.goal.getTargetType() != null ||
              this.goal.getOverridingUUID() != null));
    }

    @Override
    public UUID getLastTickTarget() {
        return this.lastTickTarget;
    }

    @Override
    public void setLastTickTarget(UUID target) {
        this.lastTickTarget = target;
    }

    @Override
    public double getLODFactor() {
        return (double)this.LOD / (double)LOD_MAX_LEVEL;
    }
    @Override
    public boolean isMaxLOD() {
        return this.LOD == LOD_MAX_LEVEL;
    }
    @Override
    public boolean isMinLOD() {
        return this.LOD == 0;
    }
    @Override
    public double getTimeSpentAtLowestLOD() {
        return this.lowestLODTicks / 20.0;
    }
    @Override
    public double getDespawnTime() {
        return this.LODDeleteYourselfTicks / 20.0;
    }

    @Override
    public void addFriction(double factor) {
        double frictionMin = 0.01;

        double x = velocity.getX();
        double z = velocity.getZ();

        velocity.setX(Math.abs(x) < frictionMin ? 0 : x * factor);
        velocity.setZ(Math.abs(z) < frictionMin ? 0 : z * factor);
    }

    @Override
    public void removeVisually() {
        this.removeTab();
        this.setDead();
    }

    @Override
    public void removeBot() {
        // Remove the debug stuff if it exists
        updateDebugVerbosity(0);

        plugin.getManager().remove(this);

        if (Bukkit.isPrimaryThread()) {
            this.remove(RemovalReason.DISCARDED);
        } else {
            scheduler.runTask(plugin, () -> this.remove(RemovalReason.DISCARDED));
        }
        this.removeVisually();
        if (inPlayerList)
            this.server.getPlayerList().getPlayers().remove(this);
    }

    private void removeTab() {
        sendPacket(new ClientboundPlayerInfoRemovePacket(Arrays.asList(this.getUUID())));
    }

    private void setDead() {
        sendPacket(new ClientboundRemoveEntitiesPacket(getId()));

        this.dead = true;
        this.inventoryMenu.removed(this);
        if (this.containerMenu != null) {
            this.containerMenu.removed(this);
        }
    }

    private void dieCheck() {
        // I replaced HashSet with ConcurrentHashMap.newKeySet which creates a "ConcurrentHashSet"
        // this should fix the concurrentmodificationexception mentioned above, I used the ConcurrentHashMap.newKeySet to make a "ConcurrentHashSet"
        plugin.getManager().remove(this);

        // Remove the bot entirely after a short death delay
        scheduler.runTaskLater(plugin, () -> {
            // Remove the bot itself
            this.removeBot();
        }, 20);

        this.removeTab();
    }

    @Override
    public void die(@Nonnull DamageSource damageSource) {
        // Remove the debug stuff if it exists
        updateDebugVerbosity(0);

        Random rand = new Random();

        // Possibly drop items/tools
        this.randomlyDropItem(getSword(), 0.25);
        this.randomlyDropItem(getPickaxe(), 0.085);
        this.randomlyDropItem(getAxe(), 0.075);
        this.randomlyDropItem(getShovel(), 0.05);
        this.randomlyDropItem(getHoe(), 0.05);
        // Possibly drop armor
        var equipment = this.getBukkitEntity().getEquipment();
        this.randomlyDropItem(equipment.getHelmet(), 0.16);
        this.randomlyDropItem(equipment.getChestplate(), 0.16);
        this.randomlyDropItem(equipment.getLeggings(), 0.16);
        this.randomlyDropItem(equipment.getBoots(), 0.16);
        // DON'T DROP THE OFFHAND ITEM!! totems are OP and if it has a shield or whatever that's useless
        // Randomly drop some building blocks maybe too
        Material droppedBlock = this.desiredRepeatBuildingBlock;
        double blockDropChance = 0.25;
        if (droppedBlock != null && !droppedBlock.equals(Material.AIR)) {
            droppedBlock = this.getBuildingBlock();
            blockDropChance *= 0.5;
        }
        this.randomlyDropItem(droppedBlock,
            rand.nextInt(
                1 + (int)Math.ceil(6.0 * statMobility.levelFactor()),
                17 + (int)Math.ceil(16 * statMobility.levelFactor())),
            blockDropChance);
        // And some food. Even though they don't eat like normal people do
        for (int i = 0; i < 2; ++i)
            this.randomlyDropItem(getFoodItem(),
                rand.nextInt(
                    -(int)Math.ceil((1.0 - this.statConstitution.levelFactor()) * 3.0) - 3,
                    (int)Math.ceil(this.statConstitution.levelFactor() * 4.0) + 3),
                this.statConstitution.levelFactor() * 0.35 + 0.25);
        // And some themed items based on its panache
        if (rand.nextDouble() < 0.25)
            for (int i = 0; i < 2; i++)
                this.randomlyDropItem(getPanacheItem(), 0.3667);
        // And pearls sometimes
        int pearlCount = rand.nextDouble() < this.statMobility.calcPearlDropChance() ? 1 : 0;
        if (rand.nextDouble() < this.statMobility.calcPearlDropChance()) pearlCount++;
        if (pearlCount > 0)
            this.randomlyDropItem(Material.ENDER_PEARL, pearlCount, 1.0);
        // And maybe a funny item on rare occasion...
        if (rand.nextDouble() < 0.0325)
            for (int i = 0; i < 2; i++)
                this.randomlyDropItem(getFunnyItem(), 0.75);

        // Also drop some XP (doesn't try to check if player caused the kill because that's too finicky)
        // normal zombie experience is 5. A level 0 bot should give a little under 3x that
        // A fully leveled bot should give ~12x that or something
        int orbCount = rand.nextInt(3, 5);
        for (int i = 0; i < orbCount; i++) {
            ExperienceOrb xpOrb = this.getLocation().getWorld().spawn(this.getLocation(), ExperienceOrb.class);
            xpOrb.setExperience(Math.max(1,
                (int)Math.round(
                    (this.usedSkillPoints * 1.2 + rand.nextDouble(-1.5, 1.5))
                    / (double)orbCount)
                ));
        }

        // Remove all items from the body (because that's what happens to a player model when they die)
        ItemStack emptyItem = new ItemStack(Material.AIR);
        for (var slot : EquipmentSlot.values())
            this.setItem(emptyItem, slot);

        // Possibly activate natural spawns now if this was the scripted first bot encounter
        if (this.isScriptedFirstBot) {
            TerminatorPlusPlus.log(Level.INFO, "Scripted first bot has died. Natural spawning is now enabled.");
            var natSpawner = plugin.getManager().getNatBotSpawner();
            if (!natSpawner.isNatSpawningEnabled()) {
                natSpawner.setNatSpawningEnabled(true);
                // (sound effect?)
            }
        }

        super.die(damageSource);
        this.dieCheck();

        // Have a possibility for other bots to mourn
        if (TerminatorPlusPlus.doBotsTalk()) {
            int thisID = this.getEntityId();
            var botManager = plugin.getManager();
            if (botManager.getBotCount() > 0) {
                // Do a search for bots that might want to mourn (if they're in vicinity)
                List<Terminator> possibleMourners = new ArrayList<Terminator>();
                Location botLoc = this.getLocation();
                botManager.forEachBot((Terminator bot) -> {
                    if (bot.getEntityId() != thisID
                        && WorldUtils.realDistance(botLoc, bot.getLocation()) <= 35.0)
                    {
                        possibleMourners.add(bot);
                    }
                });

                // Calculate the chance for them to mourn
                // (chance becomes less likely the more bots there are so the # of messages should about stay the same)
                // (but only when in chat, because above head mode doesn't clog up anything if you're not near them)
                double baseChanceToMourn;
                if (TerminatorPlusPlus.doBotsTalkInChat())
                    baseChanceToMourn = 1.5 / (double)possibleMourners.size();
                else
                    baseChanceToMourn = 0.625;
                
                // TerminatorPlusPlus.log(Level.INFO, "mourners: " + possibleMourners.size() + ", chance: " + baseChanceToMourn);

                // Have a possibility of making any number of them mourn
                final String deadbotName = this.displayName;
                for (Terminator bot : possibleMourners) {
                    if (rand.nextDouble() < baseChanceToMourn
                        && rand.nextDouble() < bot.getEffectiveTalkativeness() * 1.1)
                    {
                        // Because of the delay here, to not burden the system with expensive delays, we just do all the checks ahead of time
                        scheduler.runTaskLater(plugin, () -> {
                            bot.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.Mourn, deadbotName), true);
                        }, rand.nextInt(10, 60));
                    }
                }
            }
        }
    }

    // vvv why does it override this??? it just works normally anyway
    // @Override
    // public void push(@Nonnull Entity entity) {
    //     System.out.println("trying to push entity \"" + entity.getName().getString() + "\"");
    //     if (!this.isPassengerOfSameVehicle(entity) && !entity.noPhysics && !this.noPhysics) {
    //         double d0 = entity.getX() - this.getX();
    //         double d1 = entity.getZ() - this.getZ();
    //         double d2 = Mth.absMax(d0, d1);
    //         if (d2 >= 0.009999999776482582D) {
    //             d2 = Math.sqrt(d2);
    //             d0 /= d2;
    //             d1 /= d2;
    //             double d3 = 1.0D / d2;
    //             if (d3 > 1.0D) {
    //                 d3 = 1.0D;
    //             }
    //             d0 *= d3;
    //             d1 *= d3;
    //             d0 *= 0.05000000074505806D;
    //             d1 *= 0.05000000074505806D;
    //             if (!this.isVehicle()) {
    //                 velocity.add(new Vector(-d0, 0.0D, -d1));
    //             }
    //             if (!entity.isVehicle()) {
    //                 entity.push(d0, 0.0D, d1);
    //                 System.out.println("- pushing entity \"" + entity.getName().getString() + "\"");
    //             }
    //         }
    //     }
    // }

    @SuppressWarnings("null")
    @Override
    public boolean hurt(@Nonnull DamageSource damagesource, float f) {
        Entity attacker = damagesource.getEntity();
        
        float damage;

        // Prevent bots from damaging eachother with potions
        // would be a cool side effect if they didn't all kill eachother during the raid
        boolean botCaused = attacker != null
            && attacker instanceof net.minecraft.world.entity.player.Player
            && PlayerUtils.isBot(((net.minecraft.world.entity.player.Player)attacker).getBukkitEntity());
        if (botCaused) {
            var directEntity = damagesource.getDirectEntity();
            if (directEntity != null && directEntity.getType().equals(net.minecraft.world.entity.EntityType.POTION))
                return false;
        }

        boolean playerCaused = attacker != null
            && attacker instanceof ServerPlayer
            && !PlayerUtils.isBot(((ServerPlayer)attacker).getBukkitEntity());
        boolean alreadySentChatMessage = false;

        Player killer;
        
        if (playerCaused) {
            killer = ((ServerPlayer) attacker).getBukkitEntity();

            BotDamageByPlayerEvent event = new BotDamageByPlayerEvent(this, killer, f);

            agent.onPlayerDamage(event);

            if (event.isCancelled()) {
                return false;
            }

            damage = event.getDamage();

            // Maybe get scared and run away
            boolean gotScared = false;
            if (isBotOfTemperment(Temperment.Fearful)) {
                gotScared = true;
                boolean currentlyFleeing = this.getGoal() instanceof FleeGoal;
                boolean ableToFlee = (this.aliveTicks - this.fleeingLastFoughtBackTime)
                    >= FLEEING_TURN_TO_FIGHTING_TICKS_BEFORE_FLEEING_AGAIN;
                // If it's already fleeing, increment some counters
                if (currentlyFleeing) {
                    this.fleeingDamageTaken += damage;
                    if (damage > 0.01)
                        this.fleeingHitsTaken += 1;

                    // Maybe don't be scared anymore if it's being wailed on; running away doesn't seem to be working out for it
                    if ((this.fleeingDamageTaken >= this.getBotMaxHealth() * 0.25 ||
                            this.fleeingHitsTaken >= 3))
                    {
                        if (ableToFlee)
                            this.fleeingLastFoughtBackTime = this.aliveTicks;
                        gotScared = false;
                    }
                }
                
                // Maybe make it start fleeing if it wasn't already
                if (ableToFlee && gotScared && (damage > 0.75 || getHealth() <= 5.5f)) {
                    // Make it say something if it's just starting to flee
                    if (!(this.getGoal() instanceof FleeGoal))
                        alreadySentChatMessage =
                            this.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.Scared, killer), 0.0);
                    this.setGoal(new FleeGoal(75 + (int)(Math.random() * 100.0), attacker.getUUID(), true, 20.0));
                }
            }
            // unless it's scared, ATTACK THAT FUCKING PLAYER!!!!
            if (!gotScared && !damagesource.isCreativePlayer()) {
                setAttackGoal();
            }
        } else {
            killer = null;
            damage = f;
        }

        boolean damaged = super.hurt(damagesource, damage);

        if (!damaged && blocking) {
            getBukkitEntity().getWorld().playSound(getLocation(), Sound.ITEM_SHIELD_BLOCK, 1, 1);
        }

        // Respond to an attack/damage
        if (damaged) {
            if (playerCaused)
                safeTicks = 0;

            if (attacker != null) {
                if (playerCaused && !isAlive()) {
                    agent.onBotKilledByPlayer(new BotKilledByPlayerEvent(this, killer));
    
                } else {
                    kb(getLocation(), attacker.getBukkitEntity().getLocation(), attacker);
                }
            }

            // Possibly drink a potion or something in response
            else {
                DamageCause cause = this.getBukkitEntity().getLastDamageCause().getCause();
                if (cause.compareTo(DamageCause.DROWNING) == 0 && Math.random() < statConstitution.getPotionWaterBreathChance())
                    tryStartDrinkingPotion(PotionType.WATER_BREATHING);
                if (cause.compareTo(DamageCause.LAVA) == 0 && Math.random() < statConstitution.getPotionFireResChance())
                    tryStartDrinkingPotion(PotionType.FIRE_RESISTANCE);
            }

            // Possibly send a chat message about this...
            if (!alreadySentChatMessage && this.isAlive())
            {
                // If it got below a certain threshold, tell about that
                if ((this.getBotHealth() - damage) <= this.getBotMaxHealth() * panicChatProportionOfHeath &&
                    (System.currentTimeMillis() - this.timeLastSentPanicText) > 20_000)
                {
                    if (this.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.InDanger), 0.0))
                        this.timeLastSentPanicText = System.currentTimeMillis();
                }
                // If it just got hit, maybe talk about that
                else {
                    if (killer != null && killer instanceof Player)
                        this.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.GotHitByPlayer, killer), 0.925);
                    else
                        this.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.GotHitGeneric, killer), 0.97);
                }
            }
        }

        return damaged;
    }

    private void kb(Location loc1, Location loc2, Entity attacker) {
        Vector vel = loc1.toVector().subtract(loc2.toVector()).setY(0).normalize().multiply(0.3);

        if (isBotOnGround()) vel.multiply(0.8).setY(getJumpSpeed());
        if (attacker.getBukkitEntity() instanceof Player p && p.getInventory().getItemInMainHand().getItemMeta() != null) {
            if (p.getInventory().getItemInMainHand().getItemMeta().hasEnchant(Enchantment.KNOCKBACK) && attacker.getBukkitEntity() instanceof Player) {
                int kbLevel = p.getInventory().getItemInMainHand().getItemMeta().getEnchants().get(Enchantment.KNOCKBACK);
                if (kbLevel == 1) {
                    vel.multiply(1.05).setY(getJumpSpeed());
                } else {
                    vel.multiply(1.9).setY(getJumpSpeed());
                }
            }
        }
        velocity = vel;
    }

    @Override
    public int getKills() {
        return kills;
    }

    @Override
    public void incrementKills() {
        kills++;
    }

    @Override
    public Location getLocation() {
        return getBukkitEntity().getLocation();
    }

    // Tools stuff!
    @Override
    public ItemStack getBaseWeapon() {
        // Uses the selected weapon unless the overriding oxymoronic "default item" is supplied
        if (this.defaultItem != null && !this.defaultItem.getType().equals(Material.AIR))
            return this.defaultItem;
        // Only use the axe as a default sometimes, when the stat decides it
        return currentlyWantsToUseAxe ? this.axe : this.sword;
    }
    @Override
    public ItemStack getSword() { return this.sword; }
    @Override
    public void setSword(ItemStack sword) { this.sword = sword; }
    @Override
    public ItemStack getPickaxe() { return this.pickaxe; }
    @Override
    public void setPickaxe(ItemStack pickaxe) { this.pickaxe = pickaxe; }
    @Override
    public ItemStack getAxe() { return this.axe; }
    @Override
    public void setAxe(ItemStack axe) { this.axe = axe; }
    @Override
    public ItemStack getShovel() { return this.shovel; }
    @Override
    public void setShovel(ItemStack shovel) { this.shovel = shovel; }
    @Override
    public ItemStack getHoe() { return this.hoe; }
    @Override
    public void setHoe(ItemStack hoe) { this.hoe = hoe; }
    @Override
    public List<ItemStack> getAllTools() {
        var arr = new ArrayList<ItemStack>(5);
        // a sword is a tool. speaking philosophically, but also it breaks cobwebs and stuff
        if (this.sword != null) arr.add(this.sword);
        if (this.pickaxe != null) arr.add(this.pickaxe);
        if (this.axe != null) arr.add(this.axe);
        if (this.shovel != null) arr.add(this.shovel);
        if (this.hoe != null) arr.add(this.hoe);
        return arr;
    }

    public void dropItem(ItemStack item) {
        this.getLocation().getWorld().dropItemNaturally(this.getLocation(), item);
    }
    @Override
    public boolean randomlyDropItem(Material item, int stackSize, double chance) {
        if (item == null || item.equals(Material.AIR) || stackSize == 0 || Math.random() >= chance)
            return false;
        ItemStack itemStack = new ItemStack(item);
        itemStack.setAmount(Math.min(stackSize, item.getMaxStackSize()));
        dropItem(itemStack);
        return true;
    }
    @Override
    public boolean randomlyDropItem(ItemStack item, double chance) {
        // held items are WAY more likely to be dropped
        if (getMainHandItem().getBukkitStack().equals(item))
            chance += 0.7;

        if (item == null || item.getType().equals(Material.AIR) || Math.random() >= chance)
            return false;
        // Drop the item!
        dropItem(item);
        return true;
    }

    @Override
    public BoundingBox getBotBoundingBox() {
        return getBukkitEntity().getBoundingBox();
    }

    @Override
    public void setBotPitch(float pitch) {
        super.setXRot(pitch);
    }

    @Override
    public void faceLocation(Location loc) {
        look(loc.toVector().subtract(getLocation().toVector()), false);
    }

    @Override
    public void look(BlockFace face) {
        look(face.getDirection(), face == BlockFace.DOWN || face == BlockFace.UP);
    }

    private void look(Vector dir, boolean keepYaw) {
        float yaw, pitch;

        if (keepYaw) {
            yaw = this.getYRot();
            pitch = MathUtils.fetchPitch(dir);
        } else {
            float[] vals = MathUtils.fetchYawPitch(dir);
            yaw = vals[0];
            pitch = vals[1];

            sendPacket(new ClientboundRotateHeadPacket(getBukkitEntity().getHandle(), (byte) (yaw * 256 / 360f)));
        }

        setRot(yaw, pitch);
    }

    // Placing/modifying blocks or the world
    @Override
    public boolean attemptPlaceBlock(Location loc, Material type, boolean down) {
        return attemptPlaceBlock(loc, type, down, false);
    }
    @Override
    public boolean attemptPlaceBlock(Location loc, Material type, boolean down, boolean force) {
        if (down) {
            look(BlockFace.DOWN);
        } else {
            faceLocation(loc);
        }

        // Get the item associated.
        // some special exceptions, or barrier if nothing is found
        ItemStack item;
        try {
            item = new org.bukkit.inventory.ItemStack(type);
        }
        catch (IllegalArgumentException e) {

            if (type.equals(Material.FIRE))
                item = new org.bukkit.inventory.ItemStack(Material.FLINT_AND_STEEL);
            else
                item = new org.bukkit.inventory.ItemStack(Material.BARRIER);
        }

        setItem(item);
        punch();

        Block block = loc.getBlock();
        if (LegacyMats.UNBREAKABLE.contains(block.getType()))
            return false;

        World world = loc.getWorld();

        // If not forced, check if an entity is occupying that block
        // (but only players because we don't care about anyone else, really)
        if (!force)
            if (WorldUtils.isPlayerInsideBlock(block, 0.2))
                return false;

        this.setBlockDelay();

        block.setType(type);
        if (world != null)
            world.playSound(loc, block.getBlockSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1, 1);
        return true;
    }
    @Override
    public boolean attemptPutFlavorItemsInBlockInv(Block b, int maxStacks, boolean randomSlots) {
        if (b == null) return false;
        if (!(b.getState() instanceof BlockInventoryHolder invHolder))
            return false;
        var inv = invHolder.getInventory();
        if (inv.getSize() <= 0) return false;

        if (randomSlots) {
            // Check available slots
            List<Integer> availableSlots = new ArrayList<Integer>(inv.getSize());
            for (int i = 0; i < inv.getSize(); ++i) {
                var item = inv.getItem(i);
                if (item == null || item.getType().equals(Material.AIR))
                    availableSlots.add(i);
            }
            if (availableSlots.isEmpty()) return false;
            // Put random items in slots
            for (int i = Math.min(maxStacks, availableSlots.size()); i > 0; --i) {
                int index = availableSlots.get(
                    MathUtils.clamp(
                        (int)(Math.random() * availableSlots.size()),
                        0, availableSlots.size() - 1));
                inv.setItem(index, this.getChestItem());
            }
        } else {
            // Put random items in order
            int placed = 0;
            ItemStack existing;
            for (int i = 0; i < inv.getSize(); ++i) {
                existing = inv.getItem(i);
                if (existing != null && !existing.isEmpty()
                    || Math.random() < 0.05) // random chance just to space it out a little
                    continue;
                inv.setItem(i, this.getChestItem());
                if (++placed >= maxStacks)
                    break;
            }
            if (placed == 0) return false;
        }
        return true;
    }
    @Override
    public boolean attemptPlaceWater(boolean isClutch, Location loc, boolean force) {
        return attemptPlaceLiquid(isClutch, loc, force, false);
    }
    @Override
    public boolean attemptPlaceLiquid(boolean isClutch, Location loc, boolean force, boolean isLava) {
        Block block = loc.getBlock();
        if (LegacyMats.UNBREAKABLE.contains(block.getType()))
            return false;
        Waterlogged waterlogData = null;
        if (!isLava && block.getBlockData() instanceof Waterlogged) {
            waterlogData = (Waterlogged)block.getBlockData();
            if (!waterlogData.isWaterlogged())
                waterlogData = null;
        }

        World w = loc.getWorld();

        // Short circuit if desired block is already there
        // if (isLava ? (block.getType() == Material.LAVA)
        //     : block.getType() == Material.WATER && waterlogData != null)
        //     return true;
        // (doesn't do this anymore actually because it might be flowing and there's not a nice way to check for that)

        // Checks if it's placable, unless it's forced
        if (!force && !isLava && waterlogData == null
            && !LegacyMats.CAN_BLOCK_UP.contains(block.getType()))
        {
            return false;
        }

        // Aesthetic stuff
        this.look(BlockFace.DOWN);
        this.punch();
        this.setItem(new org.bukkit.inventory.ItemStack(Material.BUCKET));
        w.playSound(loc, isLava ? Sound.ITEM_BUCKET_EMPTY_LAVA : Sound.ITEM_BUCKET_EMPTY, 1, 1);

        // Nether checks
        boolean evaporated = !isLava && w.getEnvironment().equals(Environment.NETHER);

        // Actually placing the liquid (or not, I guess)
        if (evaporated) {
            Location center = block.getLocation();
            center.setX(center.getBlockX() + 0.5);
            center.setY(center.getBlockY() + 0.5);
            center.setZ(center.getBlockZ() + 0.5);
            w.playSound(center, Sound.ENTITY_GENERIC_BURN, 0.4f, (float)Math.random() * 0.4f + 2.0f);
            w.spawnParticle(Particle.LARGE_SMOKE, center, 6);
            return true;
        }

        if (waterlogData == null)
            loc.getBlock().setType(isLava ? Material.LAVA : Material.WATER);
        else {
            waterlogData.setWaterlogged(true);
            block.setBlockData(waterlogData);
        }

        // Leave it how you found it!
        scheduler.runTaskLater(plugin, () -> {
            Block schedBlock = loc.getBlock();
            Waterlogged schedWaterData = null;
            if (!isLava && schedBlock.getBlockData() instanceof Waterlogged) {
                schedWaterData = (Waterlogged)schedBlock.getBlockData();
                if (!schedWaterData.isWaterlogged())
                    schedWaterData = null;
            }

            if (isLava ? (schedBlock.getType() == Material.LAVA)
                : schedBlock.getType() == Material.WATER || schedWaterData != null)
            {
                if (isClutch)
                    this.setFallClutchDelay();
                else if (!isLava)
                    // that's the only other case really. well actually placing fish also but whatever
                    this.setExtinguishSelfDelay();
                
                // Aesthetics
                this.faceLocation(loc);
                this.setItem(new ItemStack(isLava ? Material.LAVA_BUCKET : Material.WATER_BUCKET));
                loc.getWorld().playSound(loc, isLava ? Sound.ITEM_BUCKET_FILL_LAVA : Sound.ITEM_BUCKET_FILL, 1, 1);

                // Empty block
                if (schedWaterData == null)
                    schedBlock.setType(Material.AIR);
                else {
                    schedWaterData.setWaterlogged(true);
                    schedBlock.setBlockData(schedWaterData);
                }
            }
        }, 5);
        return true;
    }
    @Override
    public boolean attemptIgniteBlock(Location loc, boolean force) {
        // share block delay so TNT place & light isn't instantaneous
        if (!force && blockTicks != 0)
            return false;

        faceLocation(loc);

        setItem(new org.bukkit.inventory.ItemStack(Material.FLINT_AND_STEEL));
        punch();

        Block block = loc.getBlock();
        World world = loc.getWorld();

        this.setBlockDelay();

        // Don't even bother if the block is just water
        if (LegacyMats.WATER.contains(block.getType())) {
            if (world != null) {
                world.playSound(loc, Sound.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1f, 1);
                world.playSound(loc, Sound.ENTITY_GENERIC_EXTINGUISH_FIRE, SoundCategory.BLOCKS, .8f, 1);
            }
            return false;
        }

        // Place down fire if the block is air and has solid ground below it
        if (!block.getType().equals(Material.FIRE) &&
            LegacyMats.CAN_BLOCK_UP.contains(block.getType()) &&
            !LegacyMats.AIR.contains(block.getRelative(BlockFace.DOWN).getType())) {
            block.setType(Material.FIRE);
            if (world != null)
                world.playSound(loc, Sound.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1f, 1);
            return true;
        }
        // Otherwise, try to ignite the block itself
        else {
            Block above = block.getRelative(BlockFace.UP);

            // Special case for spawning TNT because there's no way to do it naturally??
            if (block.getType().equals(Material.TNT)) {
                block.setType(Material.AIR);
                TNTPrimed tnt = world.spawn(block.getLocation().add(0.5, 0.0, 0.5), TNTPrimed.class);
                tnt.setFuseTicks(80);
                return true;
            }
            else if (LegacyMats.CAN_BLOCK_UP.contains(above.getType())) // or the block above it??
            {
                above.setType(Material.FIRE);
                if (world != null)
                    world.playSound(above.getLocation().add(0.5, 0.5, 0.5), Sound.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1f, 1);
                return true;
            }
        }
        return false;
    }
    @Override 
    public org.bukkit.entity.Entity attemptFishBucket(Location loc, EntityType fishType) {
        // Place the water
        if (!attemptPlaceWater(false, loc, false))
            return null;

        // Then spawn the entity
        var entity = loc.getWorld().spawnEntity(loc, fishType, true);
        return entity;
    }
    @Override
    public org.bukkit.entity.Entity attemptSpawnEgg(Location loc, EntityType entityType) {
        // Spawn it
        org.bukkit.entity.Entity entity;
        // some safety stuff for ones that are dangerous to entirely randomize
        if (entityType.equals(EntityType.SLIME) || entityType.equals(EntityType.MAGMA_CUBE)) {
            entity = loc.getWorld().spawnEntity(loc, entityType, false);
            if (entity instanceof Slime slime)
                slime.setSize(new Random().nextInt(0, 2));
        } else {
            entity = loc.getWorld().spawnEntity(loc, entityType, true);
        }


        // Aesthetic stuff
        // Apparently there's no better way to do this? This is the hackiest thing ever
        Material spawnEggMaterial;
        try {
            spawnEggMaterial = Material.valueOf(entityType.name() + "_SPAWN_EGG");
        } catch (IllegalArgumentException e) {
            // cod is default-looking enough.
            spawnEggMaterial = Material.COD_SPAWN_EGG;
        }
        setItem(new ItemStack(spawnEggMaterial));
        punch();
        this.look(loc.toVector().subtract(this.getBukkitEntity().getEyeLocation().toVector()), false);
        return entity;
    }
    @Override
    public boolean attemptPearlTo(Location loc) {
        // if (!this.tickDelay(120)) // for debugging
        //     return false;
        // has to have at least 2.5 hearts after pearling (doesn't account for enchants, but whatever)
        if (pearlTicks != 0 || this.getHealth() < 10.0)
            return false;
        Random rand = new Random();
        if (rand.nextDouble() < this.statMobility.getPearlChance())
            return false;
        var bukkitEnt = this.getBukkitEntity();
        Location throwLoc = bukkitEnt.getEyeLocation();
        double dumbDist = throwLoc.distance(loc);
        if (dumbDist < 8.5)
            return false;

        // Get direction and randomize
        Vector dir = loc.toVector().subtract(throwLoc.toVector());
        if (dir.getX() == 0.0 && dir.getZ() == 0.0)
            dir.setX(0.1);
        dir.normalize();
        double maxAngle = this.statMobility.calcPearlSpread();
        dir.rotateAroundNonUnitAxis(new Vector(0.0, 1.0, 0.0),
            rand.nextDouble(-maxAngle, maxAngle)); // yaw
        double pitchFac = MathUtils.remap(dumbDist, 3.0, 40.0, 0.0, 1.0);
        dir.rotateAroundNonUnitAxis(dir.getCrossProduct(new Vector(0.0, 1.0, 0.0)),
            rand.nextDouble(Math.toRadians(-5.0 + pitchFac * 15.0), Math.toRadians(0.5 + pitchFac * 19.5))); // pitch

        // Check if dir gets you kinda close
        // (this is a dumb check, but it's better than chucking it straight into a wall)
        double traceDist = Math.min(16.0, dumbDist);
        if (LegacyUtils.lengthFreeSpace(4, throwLoc,
            throwLoc.clone().add(dir.clone().multiply(traceDist)))
            < traceDist - 1.0)
            return false;

        // Aesthetic stuff
        throwLoc.getWorld().playSound(throwLoc, Sound.ENTITY_ENDER_PEARL_THROW, 0.5f, rand.nextFloat(0.33f, 0.5f));
        this.look(dir, false);
        this.setItem(null);
        this.punch();

        // Throw the thing
        bukkitEnt.launchProjectile(EnderPearl.class);

        this.setPearlDelay();
        return true;
    }

    // Consumables
    @Override
    public  boolean tryStartDrinkingPotion(PotionType type) {
        // Only does the first effect b/c we don't really care
        PotionEffect effect = type.getPotionEffects().get(0);
        return this.tryStartDrinkingPotion(type, effect.getType(), effect.getDuration(), effect.getAmplifier());
    }
    @Override
    public boolean tryStartDrinkingPotion(PotionType visualType, PotionEffectType effectType, int duration, int amplifier) {
        if (consumptionTicks != 0 || this.areHandsOccupied())
            return false;
        this.currentDrinkingPotion = new PotionEffect(effectType, duration, amplifier, false, true);
        this.consumptionTicks = POTION_DRINK_TICKS;

        consumptionItem = new ItemStack(Material.POTION, 1);
        PotionMeta meta = (PotionMeta) consumptionItem.getItemMeta();
        meta.setBasePotionType(visualType);
        consumptionItem.setItemMeta(meta);
        setItem(consumptionItem);
        startUsingItem(InteractionHand.MAIN_HAND);
        this.getBukkitEntity().setActiveItemRemainingTime(this.consumptionTicks);
        
        // (sound is actually played separately because it has to repeat)
        return true;
    }
    private void finishDrinkingPotion(PotionEffect effect) {
        // apply the effect
        this.getBukkitLivingEntity().addPotionEffect(effect);
        currentDrinkingPotion = null;
        // empty the bottle (and remove it shortly after if it hasn't already been replaced)
        this.completeUsingItem();
        setItem(new ItemStack(Material.GLASS_BOTTLE));
        scheduler.runTaskLater(plugin, () -> {
            if (this.getBukkitEntity().getItemInHand().getType().equals(Material.GLASS_BOTTLE))
                this.setItem(null);
        }, 10 + (int)(Math.random() * 10));
    }

    @Override
    public boolean tryStartEatingFood(Material type) {
        if (consumptionTicks != 0 || this.areHandsOccupied())
            return false;
        
        consumptionItem = new ItemStack(type);
        this.currentDrinkingPotion = null; // just in case
        // not all food has the same consumption time but idk how to find it and I doubt they'll be eating dried kelp.
        this.consumptionTicks = FOOD_EAT_TICKS;
        setItem(consumptionItem);
        startUsingItem(InteractionHand.MAIN_HAND);
        this.getBukkitEntity().setActiveItemRemainingTime(this.consumptionTicks);

        // MAKE IT DO THE ANIMATION SOMEHOW!!!!!
        // [    idk how :(    ]
        // there isn't an eating animation in 3rd person. How did I not remember that.
        return true;
    }
    private void finishEatingFood(ItemStack item) {
        this.completeUsingItem();
        // The rest of this is unimplemented for now.
        // (it will remain this way probably)

        // Play burp sound (may be redundant?)
        World w = this.getLocation().getWorld();
        if (w != null)
            w.playSound(this.getBukkitEntity(), Sound.ENTITY_PLAYER_BURP, 1f, (float)Math.random() * 0.2f + 0.9f);
    }

    @Override
    public void setItem(org.bukkit.inventory.ItemStack item) {
        setItem(item, EquipmentSlot.MAINHAND);
    }

    @Override
    public void setItemOffhand(org.bukkit.inventory.ItemStack item) {
        setItem(item, EquipmentSlot.OFFHAND);
    }

    @Override
    public void setItem(org.bukkit.inventory.ItemStack item, org.bukkit.inventory.EquipmentSlot slot) {
        EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
        setItem(item, nmsSlot);
    }

    public void setItem(org.bukkit.inventory.ItemStack item, net.minecraft.world.entity.EquipmentSlot slot) {
        if (item == null) item = defaultItem;

        var inventory = getBukkitEntity().getInventory();

        switch (slot) {
            case MAINHAND:
                inventory.setItemInMainHand(item);
                break;
            case OFFHAND:
                inventory.setItemInOffHand(item);
                break;
            case HEAD:
                inventory.setHelmet(item);
                break;
            case CHEST:
                inventory.setChestplate(item);
                break;
            case LEGS:
                inventory.setLeggings(item);
                break;
            case FEET:
                inventory.setBoots(item);
                break;
            default:
                break;
        }

        //System.out.println("slot = " + slot);
        //System.out.println("item = " + item);
        sendEquipmentPackageToClients(item, slot);
    }

    private void sendEquipmentPackageToClients(ItemStack item, EquipmentSlot slot) {
        sendPacket(new ClientboundSetEquipmentPacket(getId(), new ArrayList<>(Collections.singletonList(
                new Pair<>(slot, CraftItemStack.asNMSCopy(item))
        ))));
    }

    @Override
    public void swim() {
        // They don't go the speed they should if they were actually swimming, so don't do this actually
        // getBukkitEntity().setSwimming(true);
        // registerPose(Pose.SWIMMING);

        // Just stand in the water. whatever.
        this.stand();
    }

    @Override
    public void sneak() {
        getBukkitEntity().setSneaking(true);
        registerPose(Pose.CROUCHING);
    }

    @Override
    public void stand() {
        Player player = getBukkitEntity();
        player.setSneaking(false);
        //player.setSwimming(false); //depricated and useless, apparently!
        //                              ^^ I, noodle, didn't write this, but I think it's really funny

        registerPose(Pose.STANDING);
    }

    private void registerPose(Pose pose) {
        var poseAccessor = new EntityDataAccessor<>(6, EntityDataSerializers.POSE);
        // Don't do anything if there is no change
        // unnecessary network operations are not preferred!
        if (entityData.get(poseAccessor).equals(pose)) return;
        // Set the data server-side
        entityData.set(poseAccessor, pose);
        // Send it to the clients by getting it in the required format
        var poseItem = entityData.getItem(poseAccessor);
        if (poseItem == null) return;
        var poseValue = poseItem.value();
        if (poseValue == null) return;
        sendPacket(new ClientboundSetEntityDataPacket(getId(), List.of(poseItem.value())));
    }

    @Override
    public void doTick() {
        detectEquipmentUpdatesPublic();
        baseTick();
    }

    @Override
    public boolean isInPlayerList() {
        return inPlayerList;
    }

    @Override
    public World.Environment getDimension() {
        return getBukkitEntity().getWorld().getEnvironment();
    }
}
