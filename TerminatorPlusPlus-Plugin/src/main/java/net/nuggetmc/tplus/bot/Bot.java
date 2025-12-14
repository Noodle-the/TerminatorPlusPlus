package net.nuggetmc.tplus.bot;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Pair;

// import net.kyori.adventure.text.Component;
// import net.kyori.adventure.text.format.NamedTextColor;
// import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nuggetmc.tplus.TerminatorPlusPlus;
import net.nuggetmc.tplus.api.Terminator;
import net.nuggetmc.tplus.api.agent.Agent;
import net.nuggetmc.tplus.api.agent.legacyagent.EnumTargetGoal;
import net.nuggetmc.tplus.api.agent.legacyagent.LegacyEnts;
import net.nuggetmc.tplus.api.agent.legacyagent.LegacyMats;
import net.nuggetmc.tplus.api.agent.legacyagent.LegacyUtils;
import net.nuggetmc.tplus.api.event.BotDamageByPlayerEvent;
import net.nuggetmc.tplus.api.event.BotFallDamageEvent;
import net.nuggetmc.tplus.api.event.BotKilledByPlayerEvent;
import net.nuggetmc.tplus.api.extras.NamingHelper.NamePair;
import net.nuggetmc.tplus.api.goals.*;
import net.nuggetmc.tplus.api.goals.Goal.EndGoal;
import net.nuggetmc.tplus.api.talking.BotChatPrompt;
import net.nuggetmc.tplus.api.talking.BotChatPrompt.BotChatMessageTopic;
import net.nuggetmc.tplus.api.talking.BotChatPrompt.BotChatPersonality;
import net.nuggetmc.tplus.api.utils.*;
import net.nuggetmc.tplus.api.utils.WorldUtils.SearchBlockMode;
import net.nuggetmc.tplus.bot.stats.*;
import net.nuggetmc.tplus.nms.MockConnection;
import net.nuggetmc.tplus.utils.NMSUtils;

import org.bukkit.*;
import org.bukkit.World.Environment;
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
//import org.bukkit.entity.Damageable; // conflicts all around!! I hate it here!!!!
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.Trident;
import org.bukkit.entity.WindCharge;
import org.bukkit.entity.AbstractArrow.PickupStatus;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.logging.Level;

import javax.annotation.Nonnull;

import static java.util.Map.entry;

public class Bot extends ServerPlayer implements Terminator {
    
    private final TerminatorPlusPlus plugin;
    private final BukkitScheduler scheduler;
    private final Agent agent;
    public ItemStack defaultItem;
    private boolean shield;
    private boolean blocking;
    private boolean blockUse;
    private Vector velocity;
    private Vector oldVelocity;
    private boolean removeOnDeath;
    private int groundTicks;
    private int jumpTicks;
    private int noFallTicks;
    private int attackTicks;
    private int rangedAttackTicks;
    private int blockTicks;
    private int fallClutchTicks;
    private int extinguishTicks;
    private int safeTicks;
    private List<Block> standingOn = new ArrayList<>();
    private UUID targetPlayer = null;
    private boolean inPlayerList;

    // For tracking stats
    private int aliveTicks;
    private int kills;
    private static final int RECENT_MOVEMENTS_STORED = 15;
    private Location oldLocation;
    private List<Double> mostRecentMovements;
    private static final int LOD_MAX_LEVEL = 3;
    private static final int LOD_ALWAYS_CLUTCH_LEVEL = 2;
    private static final int LOD_ALWAYS_EXTINGUISH_LEVEL = 2;
    private static final int LOD_ALWAYS_PLACE_BLOCK_LEVEL = 1;
    private static final int LOD_DELETE_YOURSELF_TICKS = 7_200;
    private static final double LOD_LEVEL_DISTANCE = 15.0;
    private int LOD;
    private int lowestLODTicks;

    // Bot stats & other personalization stuff
    private Personality personality;
    private static final Map<Personality, Integer> personalityCosts = Map.ofEntries(
        entry(Personality.Normal, 0),
        entry(Personality.Aggressive, 4),
        entry(Personality.Mellow, -3),
        entry(Personality.Fearful, -6),
        entry(Personality.Pyromaniac, 6)
    );
    private int usedSkillPoints;
    private StatArmor statArmor;
    private StatConstitution statConstitution;
    private StatMobility statMobility;
    private StatOffense statOffense;
    private StatToolsAndWeapons statToolsAndWeapons;
    private Goal goal;
    private int boredomTicks;

    // Chat
    private BotChatPersonality chatPersonality;
    private static final double TALKATIVENESS_MAX = 0.8;
    private static final double TALKATIVENESS_MIN = 0.35;
    private double talkativeness;
    private float associatedHue;
    private TextColor chatMessageColor;
    private float panicChatProportionOfHeath;
    private long timeLastSentPanicText;

    // Potion/food stuff
    private PotionEffect currentDrinkingPotion;
    private static final int POTION_DRINK_TICKS = 28;
    private static final int FOOD_EAT_TICKS = 28;
    private ItemStack consumptionItem;
    private int consumptionTicks;

    // Cached values
    private static final double REUSE_BUILDING_BLOCK_CHANCE = 0.7;
    private Material desiredRepeatBuildingBlock;
    private int attacksBlockedByShieldCount;

    // Tools
    private static final int AXE_USAGE_RECALC_DELAY = 32;
    private boolean currentlyWantsToUseAxe;
    private ItemStack sword;
    private ItemStack pickaxe;
    private ItemStack axe;
    private ItemStack shovel;
    private ItemStack hoe;
    // Armor
    // no values to store! just always on its person.

    // Debug stuff
    private CraftArmorStand debugArmorStand;

    private Bot(MinecraftServer minecraftServer, ServerLevel worldServer, GameProfile profile, boolean addToPlayerList) {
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
        this.rangedAttackTicks = 0;
        this.blockTicks = 0;
        this.fallClutchTicks = 0;
        this.extinguishTicks = 0;
        this.jumpTicks = 0;
        this.safeTicks = 0;
        this.attacksBlockedByShieldCount = 0;
        this.setBotPersonalityOrRandomize(Personality.Normal, 0);
        this.talkativeness = rand.nextDouble() * (TALKATIVENESS_MAX - TALKATIVENESS_MIN) + TALKATIVENESS_MIN;
        this.associatedHue = rand.nextFloat();
        this.chatMessageColor = ColorUtils.getRandomTextColor(associatedHue, rand);
        this.panicChatProportionOfHeath = rand.nextFloat(0.15f, 0.45f);
        this.timeLastSentPanicText = Long.MIN_VALUE;
        this.usedSkillPoints = 0;
        this.statArmor = new StatArmor();
        this.statConstitution = new StatConstitution();
        this.statMobility = new StatMobility();
        this.statOffense = new StatOffense();
        this.statToolsAndWeapons = new StatToolsAndWeapons();
        this.currentDrinkingPotion = null;
        this.consumptionItem = null;
        this.consumptionTicks = 0;
        this.boredomTicks = 0;
        this.LOD = LOD_MAX_LEVEL;
        this.currentlyWantsToUseAxe = false;
        this.desiredRepeatBuildingBlock = null;
        this.removeOnDeath = true;
        this.oldLocation = null;
        this.mostRecentMovements = new ArrayList<Double>(RECENT_MOVEMENTS_STORED + 1);
        if (addToPlayerList) {
            minecraftServer.getPlayerList().getPlayers().add(this);
            inPlayerList = true;
        }

        // Just default some values I guess. Think Hava actually does this on its own? but idk

        //this.entityData.set(new EntityDataAccessor<>(16, EntityDataSerializers.BYTE), (byte) 0xFF);
    }

    public static Bot createBot(Location loc, NamePair names) {
        return createBot(loc, names, 0, null);
    }

    public static Bot createBot(Location loc, NamePair names, int skillPoints, Personality personality) {
        MinecraftServer nmsServer = ((CraftServer) Bukkit.getServer()).getServer();
        ServerLevel nmsWorld = ((CraftWorld) Objects.requireNonNull(loc.getWorld())).getHandle();

        UUID uuid = BotUtils.randomSteveUUID();

        // trim name just in case
        names.setDisplayName(ChatUtils.trim16(names.getDisplayName()));

        CustomGameProfile profile = new CustomGameProfile(uuid, names.getDisplayName(), names.getOrGenerateTextures());

        boolean addPlayerList = TerminatorPlusPlus.getInstance().getManager().addToPlayerList();

        Bot bot = new Bot(nmsServer, nmsWorld, profile, addPlayerList);

        bot.connection = new ServerGamePacketListenerImpl(nmsServer, new MockConnection(), bot, CommonListenerCookie.createInitial(bot.getGameProfile(), false));
        
        // Set the personality
        bot.setBotPersonalityOrRandomize(personality, skillPoints);
        // Give more/less skill points based on personality
        if (personalityCosts.containsKey(bot.personality))
            skillPoints -= personalityCosts.get(bot.personality);
        else
            TerminatorPlusPlus.log(Level.WARNING, "WARNING: no personality cost tied to value \"" + bot.personality.name()
                + "\". There are likely other present bugs because of this");

        // ALLOCATE SKILL POINTS
        int pointsLeft = skillPoints;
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
            if (selected.isMaxLevel()) {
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
            Bukkit.getOnlinePlayers().forEach(p -> ((CraftPlayer) p).getHandle().connection.send(
                    ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(bot))));
            nmsWorld.addNewPlayer(bot);
        } else {
            Bukkit.getOnlinePlayers().forEach(p -> ((CraftPlayer) p).getHandle().connection.send(
                    new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, bot)));
            nmsWorld.addFreshEntity(bot);
        }
        bot.renderAll();

        // Initialize items & such
        bot.statArmor.generateArmor(bot);
        bot.statToolsAndWeapons.generateToolsAndWeapons(bot);

        TerminatorPlusPlus.getInstance().getManager().add(bot);

        return bot;
    }

    @Override
    public String getBotName() {
        return displayName;
    }

    @Override
    public int getEntityId() {
        return getId();
    }

    private void renderAll() {
        Packet<?>[] packets = getRenderPacketsNoInfo();
        this.entityData.set(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE), (byte) 0x7F);
        Bukkit.getOnlinePlayers().forEach(p -> renderNoInfo(((CraftPlayer) p).getHandle().connection, packets, false));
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
        if (MathUtils.isNotFinite(vector)) {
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
        Bukkit.getOnlinePlayers().forEach(p -> ((CraftPlayer) p).getHandle().connection.send(packet));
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
        if (blockTicks > 0) --blockTicks;
        if (fallClutchTicks > 0) --fallClutchTicks;
        if (extinguishTicks > 0) --extinguishTicks;
        if (boredomTicks > 0) --boredomTicks;
        if (this.tickDelay(75) && attacksBlockedByShieldCount > 0)
            --attacksBlockedByShieldCount;
        // safety timer counts up! and doesn't have a cap! and that's fine as long as the server
        // doesn't run for ~2.405 years. But if that happens there's much bigger problems to be worrying about
        ++safeTicks;

        // Check for level of detail stuff
        // Just delete yourself if you've been low LOD for
        if (this.LOD == 0)
            ++this.lowestLODTicks;
        if (this.lowestLODTicks >= LOD_DELETE_YOURSELF_TICKS) {
            TerminatorPlusPlus.log(Level.INFO, "Bot \"" + this.displayName + "\" deleting itself because it hasn't near by a player in a long time");
            this.remove(RemovalReason.DISCARDED);
        }
        // Update level of detail every once in a while
        if (this.tickDelay(60)) {
            int min = LOD_MAX_LEVEL;
            Location botLoc = this.getLocation(), playerLoc;
            int currLOD;
            for (var player : Bukkit.getOnlinePlayers()) {
                if (player.getGameMode().equals(GameMode.SPECTATOR))
                    continue;
                playerLoc = player.getLocation();
                if (!playerLoc.getWorld().getEnvironment().equals(botLoc.getWorld().getEnvironment()))
                    continue;
                currLOD = (int)(playerLoc.distance(botLoc) / LOD_LEVEL_DISTANCE);
                if (currLOD < min)
                    min = currLOD;
            }
            this.LOD = LOD_MAX_LEVEL - min;
            if (this.LOD > 0)
                this.lowestLODTicks = 0;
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

        // Update some debug info in the name if it has to
        if (TerminatorPlusPlus.isDebugVerbosity(1)) {
            setDebugInfoAsName();
        }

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
        regenAmount += statConstitution.getBaseRegenPerTick(this.LOD / (float)LOD_MAX_LEVEL);
        // Extra out of combat regen
        regenAmount += statConstitution.getOutOfCombatRegenPerTick(this.safeTicks);
        float amount;

        amount = Math.min(health + regenAmount, maxHealth);

        setHealth(amount);

        fallDamageCheck();

        oldVelocity = velocity.clone();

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

            if (!event.isCancelled()) {
                hurt(damageSources().fall(), (float) Math.pow(3.6, -oldVelocity.getY()));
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

        MathUtils.clean(velocity); // TODO lag????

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
        return 0.5; // 0.4 is too low I decided.
        // Making them jump higher with level would be stupid,
        // but doing something with personality might be fun...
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

        // Set the delay
        if (weapon != null && !weapon.getType().equals(Material.AIR))
            this.setAttackDelay(attackDelayMultiplier);
        else // Less variable, and smaller, delay for open fist punching
            this.setAttackDelay(0.15, 5);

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
        
        // Do damage!
        if (entity instanceof org.bukkit.entity.Damageable) {
            // Changed so it can still possibly regen if the player isn't attacking back
            if (entity instanceof Player)
                safeTicks = 0;

            // Note that this is NOT the default damage! but some dumbfuck (sorry)
            // custom mapping made by the original plugin devs
            double damage = ItemUtils.getLegacyAttackDamage(weapon);

            org.bukkit.entity.Damageable damageable = (org.bukkit.entity.Damageable) entity;
            double healthBeforeHit = damageable.getHealth();
            
            var ds = org.bukkit.damage.DamageSource.builder(DamageType.PLAYER_ATTACK);
            ds.withCausingEntity(this.getBukkitEntity());
            ds.withDirectEntity(this.getBukkitEntity());
            ds.withDamageLocation(this.getLocation());
            damageable.damage(damage, ds.build());

            boolean didAnyDamage = healthBeforeHit > damageable.getHealth();

            // Send a gloating message if it killed it
            if (entity.isDead()) {
                BotChatMessageTopic topic;
                if (entity instanceof Player) {
                    // Check if this is the final player
                    boolean killedLastPlayer = true;
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (!PlayerUtils.isInvincible(p.getGameMode()) && !p.isDead()) {
                            killedLastPlayer = false;
                            break;
                        }
                    }
                    topic = killedLastPlayer
                        ? BotChatMessageTopic.GotTheFinalKill
                        : BotChatMessageTopic.GotAKillPlayer;
                }
                else
                    topic = BotChatMessageTopic.GotAKillNonPlayer;
                this.trySendChatMessage(new BotChatPrompt(topic, entity), true);
            }
            // Send a different gloting message if it just hit
            else {
                this.trySendChatMessage(new BotChatPrompt(
                    entity instanceof Player ? BotChatMessageTopic.GotAHitPlayer : BotChatMessageTopic.GotAHitNonPlayer
                    , entity), 0.785);
            }

            // If it didn't do any damage, check if it's probably) due to it shielding
            if (!didAnyDamage && entity instanceof LivingEntity) {
                // this only checks if its shield is active. It could have resistance or something,
                // but I'm okay with that bug
                if (PlayerUtils.isShieldActive((LivingEntity)entity))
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
        // This is performed every tick it can attack, as a possible substitute
        // so it probably shouldn't do something every tick.
        switch (this.personality) {
            // Add angler
            // Add ranger
            // Add potion guy
            // Add spawn egg guy
            case Normal:
            case Mellow:
            case Aggressive:
            case Pyromaniac:
            case Fearful:
            default:
                return (LivingEntity target) -> {
                    double r = Math.random();
                    if (r < 0.8)
                        return false;
                    r = Math.random();
                    if (r < 0.35)
                        return tryInitiateRangedAttack(target, RangedAttackType.Crossbow);
                    if (r < 0.55)
                        return tryInitiateRangedAttack(target, RangedAttackType.Trident);
                    if (r < 0.6)
                        return tryFishBucketAttack(target.getLocation(), EntityType.PUFFERFISH);
                    if (r < 0.65)
                        return trySpawnEggAttack(target.getLocation(), EntityType.CREEPER);
                    if (r < 0.7)
                        return tryInitiateRangedAttack(target, RangedAttackType.Snowball);
                    if (r < 0.75)
                        return tryInitiateRangedAttack(target, RangedAttackType.Egg);
                    if (r < 0.85)
                        return tryInitiateRangedAttack(target, RangedAttackType.WindCharge);
                    if (r < 0.925)
                        return tryInitiateRangedAttack(target, RangedAttackType.SplashPotion, PotionType.HARMING);
                    return tryInitiateRangedAttack(target, RangedAttackType.SplashPotion, PotionType.WEAKNESS);
                };
                //return null;
        }
    }

    @Override 
    public boolean tryFishBucketAttack(Location targetLoc, EntityType fishType) {
        if (this.attackTicks != 0)
            return false;
        
        Location botLoc = this.getBukkitEntity().getEyeLocation();
        Location blockCenter = new Location(targetLoc.getWorld(),
            targetLoc.getBlockX() + 0.5, targetLoc.getBlockY() + 0.5, targetLoc.getBlockZ() + 0.5);
        // Distance check
        double dist = botLoc.distance(blockCenter);
        if (dist < 1.0 || dist > this.getReach())
            return false;
        // Eyesight check
        if (!LegacyUtils.checkFreeSpace(6, botLoc, blockCenter))
            return false;
        // Sets delay if it's going to do it
        this.setAttackDelay(1.5);
        // Then, do it
        return attemptFishBucket(blockCenter, fishType) != null;
    }
    @Override 
    public boolean trySpawnEggAttack(Location targetLoc, EntityType entityType) {
        if (this.attackTicks != 0)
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
                i == 1 ? -1.75 :
                i == 2 ?  1.25 :
                         -1.25
            ));
            spawnLoc.setY(spawnLoc.getBlockY() + 0.1);
            // Distance check
            dist = botLoc.distance(spawnLoc);
            if (dist < 1.1 || dist > this.getReach())
                continue;
            // Eyesight check
            if (!LegacyUtils.checkFreeSpace(6, botLoc, spawnLoc))
                continue;

            foundIt = true;
            break;
        } while (i < 4);
        if (!foundIt)
            return false;
        
        // Sets delay if it's going to do it
        this.setAttackDelay(2.0);

        // Then, do it
        return attemptSpawnEgg(spawnLoc.add(0.0, -0.05, 0.0), entityType) != null;
    }
    @Override
    public boolean tryInitiateRangedAttack(LivingEntity target, RangedAttackType attackType) {
        return tryInitiateRangedAttack(target, attackType, null);
    }
    @Override
    public boolean tryInitiateRangedAttack(LivingEntity target, RangedAttackType attackType, Object extraData) {
        if (this.rangedAttackTicks != 0)
            return false;
        
        double rangeMin = 0.0, rangeMax = 25.0, startingSpeed = 1.5;
        Class<? extends Projectile> projClass = null;
        Sound throwSound = null;
        switch (attackType) {
            case Crossbow:
                rangeMin = 6.0;
                rangeMax = 35.0;
                startingSpeed = 3.05; // this is a little under the normal crossbow speed
                projClass = Arrow.class;
                throwSound = Sound.ITEM_CROSSBOW_SHOOT;
                break;
            case Trident:
                rangeMin = 6.5;
                rangeMax = 40.0;
                startingSpeed = 1.9; // ???
                projClass = Trident.class;
                throwSound = Sound.ITEM_TRIDENT_THROW;
                break;
            case SplashPotion:
                throwSound = Sound.ENTITY_SPLASH_POTION_THROW;
            case LingeringPotion:
                rangeMin = 3.5;
                rangeMax = 7.5;
                startingSpeed = 1.25; // ???
                projClass = ThrownPotion.class;
                if (throwSound == null)
                    throwSound = Sound.ENTITY_LINGERING_POTION_THROW;
                break;
            case WindCharge:
                rangeMin = 10.0;
                rangeMax = 45.0;
                startingSpeed = 1.5; // ???
                projClass = WindCharge.class;
                throwSound = Sound.ENTITY_WIND_CHARGE_THROW;
                break;
            case Egg:
                projClass = Egg.class;
                throwSound = Sound.ENTITY_EGG_THROW;
            case Snowball:
                rangeMin = 2.75;
                rangeMax = 16.5;
                startingSpeed = 1.25; // ???
                if (projClass == null)
                    projClass = Snowball.class;
                if (throwSound == null)
                    throwSound = Sound.ENTITY_SNOWBALL_THROW;
                break;
        }
        double approxDistance = target.getLocation().distance(this.getLocation());
        if (approxDistance < rangeMin || approxDistance > rangeMax)
            return false;
        Vector vel = target.getVelocity();
        vel.multiply(approxDistance / startingSpeed);

        // Try location 1 (aiming at head)
        Location shootLoc = this.getBukkitEntity().getEyeLocation();
        Vector dir = null;
        Location l1 = target.getLocation().add(vel.getX(), vel.getY() + target.getEyeHeight(), vel.getZ());
        if (LegacyUtils.checkFreeSpace(3, shootLoc, l1))
            dir = l1.toVector().subtract(shootLoc.toVector()).normalize();

        // Try location 2 (aiming at legs kinda)
        if (dir == null) {
            Location l2 = target.getLocation().add(vel.getX(), vel.getY() + target.getEyeHeight() * 0.5, vel.getZ());
            if (LegacyUtils.checkFreeSpace(3, shootLoc, l2))
                dir = l2.toVector().subtract(shootLoc.toVector()).normalize();
        }

        // Shoot if it's a clear shot
        if (dir != null) {
            // Randomize the direction slightly
            Random rand = new Random();
            double spreadMax = statOffense.getMaxProjectileSpread();
            dir.rotateAroundX(rand.nextDouble(-spreadMax, spreadMax));
            dir.rotateAroundY(rand.nextDouble(-spreadMax, spreadMax));
            dir.rotateAroundZ(rand.nextDouble(-spreadMax, spreadMax));

            // Looks in direction & shoots it
            this.look(dir, false);
            Projectile projEntity = this.getBukkitEntity().launchProjectile(projClass, dir.multiply(startingSpeed));

            // Sets delay also
            this.setRangedAttackDelay();

            // Make the sound effect!
            this.getLocation().getWorld().playSound(this.getBukkitEntity().getEyeLocation(), throwSound, 1.f, rand.nextFloat(0.9f, 1.1f));

            if (projEntity instanceof AbstractArrow) {
                // Make sure arrows/arrow-likes can't be picked up
                AbstractArrow proj = (AbstractArrow)projEntity;
                proj.setPickupStatus(PickupStatus.CREATIVE_ONLY);
                proj.setCritical(false);

                // Also use the crossbow model if it's shooting
                if (attackType == RangedAttackType.Crossbow)
                    setItem(new ItemStack(Material.CROSSBOW));
            }
            if (projEntity instanceof ThrowableProjectile) {
                // Look like you've just thrown it
                setItem(null);
                punch();
            }
            // Set the potion type if it's a potion
            if (projEntity instanceof ThrownPotion) {
                // Create item that will define the effect
                ItemStack potionItem = new ItemStack(
                    attackType == RangedAttackType.LingeringPotion
                    ? Material.LINGERING_POTION : Material.SPLASH_POTION);
                PotionMeta meta = (PotionMeta) potionItem.getItemMeta();
                meta.setBasePotionType((PotionType)extraData);
                potionItem.setItemMeta(meta);

                // Give that item to the projectile
                ThrownPotion potion = (ThrownPotion)projEntity;
                potion.setItem(potionItem);
            }
            return true;
        }
        return false;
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
        return consumptionTicks != 0; // && any other condition I add later
    }

    // ~ SECTION FOR CUSTOM VARIABLES & SUCH THAT I, NOODLE, ADDED ~

    // Tick delays
    @Override
    public int getAttackDelay() {
        // Delay mostly based upon level
        int delay = statOffense.getBaseAttackDelay();
        
        // Also add some randomization, just for fun!
        // at max, changes it by a second in either direction
        // (this one's randomness doesn't change with level, because I don't want
        //  the super high level ones to spam completely, and you need some low level
        //  ones to still pose a decent threat)
        delay += Math.round((Math.random() * 2.0 - 1.0) * 15);

        // Slight changes based on personality
        if (isBotOfPersonality(Personality.Aggressive))
            delay -= 3;
        else if (isBotOfPersonality(Personality.Mellow))
            delay += 5;
        
        // Clamp it, just in case
        if (delay < 0)
            delay = 0;

        return delay;
    }
    @Override
    public void setAttackDelay(double multiplier) {
        attackTicks = (int)Math.ceil(getAttackDelay() * multiplier);
    }
    @Override
    public void setAttackDelay(double multiplier, int extraTicks) {
        attackTicks = (int)Math.ceil(getAttackDelay() * multiplier) + extraTicks;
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
        if (isBotOfPersonality(Personality.Mellow))
            delay += 20;
        // else if (isBotOfPersonality(Personality.Ranger))
        //     delay /= 2;
        
        // Clamp it, just in case
        if (delay < 0)
            delay = 0;

        return delay;
    }
    @Override
    public void setRangedAttackDelay() {
        rangedAttackTicks = (int)Math.ceil(getRangedAttackDelay());
    }
    @Override
    public int getRangedAttackTicks() { return this.rangedAttackTicks; }
    @Override
    public int getBlockDelay() {
        int delay = statMobility.calcRandomizedBlockDelay();

        // Slight changes based on personality
        if (isBotOfPersonality(Personality.Mellow))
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
        if (isBotOfPersonality(Personality.Mellow))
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
        extinguishTicks = getFallClutchDelay();
    }
    @Override
    public int getJumpDelay() {
        int delay = statMobility.calcRandomizedJumpDelay();

        // Slight changes based on personality
        if (isBotOfPersonality(Personality.Mellow))
            delay += 5;
        else if (isBotOfPersonality(Personality.Fearful))
            delay -= 5;
        
        // Clamp it, just in case
        if (delay < 3)
            delay = 3;

        return delay;
    }
    @Override
    public void setJumpDelay() {
        jumpTicks = getJumpDelay();
    }

    // Floating point outputs
    @Override
    public double getSpeedFactor(double distance) {
        double factor = 1.0;

        // Changes based upon bot state
        {
            // Slight changes to speed based upon level
            // from 90% to 105%
            factor *= statMobility.getBaseSpeedMultiplier();
    
            // Other changes to speed based on personality
            if (isBotOfPersonality(Personality.Mellow))
                factor *= .85;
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

        // Also slows down if it's eating/drinking something
        if (consumptionTicks != 0)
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
        if (isBotOfPersonality(Personality.Mellow))
            chance = 1.0; // this is what they're putting all their mental energy towards

        // Level-of-detail modification
        if (this.LOD <= LOD_ALWAYS_CLUTCH_LEVEL)
            chance = 1.0;

        // this one is done in LegacyAgent, so the tick check has to be done here
        if (chance > Math.random()) {
            return true;
        }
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
        if (isBotOfPersonality(Personality.Mellow))
            chance -= 0.125;

        // it is MUCH liklier to do it if it needs to tower
        // (this is still used when pillaring even though the usual movement code isn't run;
        //   that horrible decoupling is the fault of the original devs, don't blame me)
        if (agent.isTowering(this.getBukkitEntity()))
            chance += 0.45;

        // Clamp it just in case
        chance = Math.max(chance, 0.06667);

        if (chance > Math.random()) {
            return true;
        }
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
        if (isBotOfPersonality(Personality.Aggressive))
            chance += 0.15;
        else if (isBotOfPersonality(Personality.Mellow))
            chance += 0.225; // they're focusing.

        // More likely to be able to place successfully when it's pillaring
        if (agent.isTowering(this.getBukkitEntity()))
            chance += 0.25;
        
        // Level-of-detail modification
        if (this.LOD <= LOD_ALWAYS_PLACE_BLOCK_LEVEL)
            chance = 1.0;

        if (chance > Math.random()) {
            return true;
        }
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
            if (rand < 0.6)
                block = Material.BLACKSTONE;

            // Then cobble
            else if (rand < 0.9)
                block = Material.COBBLESTONE;

            // And sometimes fleshstone
            else
                block = Material.NETHERRACK;
        }
        else {
            // Personality overrides some rolls
            if (isBotOfPersonality(Personality.Pyromaniac)) {
                if (rand < 0.15) {
                    canReuseBlock = false;
                    block = Material.TNT; // :)
                }
                else if (rand < 0.325)
                    block = Material.WHITE_WOOL;
            }
                

            if (block == null) {
                // Primary block is a mix between cobble/cobbled deepslate/planks based on height
                // deepslate: -16 to 7
                // planks: 64 to 200
                if (rand < 0.775)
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
                            block = Material.OAK_PLANKS;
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
    private static final Material[] SILLY_BLOCKS = new Material[] {
        Material.BRICK_WALL,
        Material.ACACIA_FENCE,
        Material.IRON_BARS,
        Material.SEA_LANTERN,
        Material.GLOWSTONE,
        Material.TORCH,
        Material.WAXED_WEATHERED_CUT_COPPER_STAIRS,
        Material.RED_WOOL,
        Material.ORANGE_WOOL,
        Material.GREEN_WOOL,
        Material.WHITE_WOOL,
        Material.YELLOW_GLAZED_TERRACOTTA,
        Material.PINK_GLAZED_TERRACOTTA,
        Material.MAGENTA_GLAZED_TERRACOTTA,
        Material.GLASS,
        Material.GLASS,
        Material.LIME_STAINED_GLASS,
        Material.BLACK_CANDLE,
        Material.CYAN_CANDLE,
        Material.COARSE_DIRT,
        Material.ROOTED_DIRT,
        Material.NETHER_WART_BLOCK,
        Material.WARPED_WART_BLOCK,
        Material.DRIED_KELP_BLOCK,
        Material.CRAFTING_TABLE,
        Material.CRAFTING_TABLE,
        Material.CRAFTING_TABLE,
        Material.STONECUTTER,
        Material.SCAFFOLDING,
        Material.OAK_LOG,
        Material.LOOM,
        Material.COMPOSTER,
        Material.CAKE,
        Material.TNT,
    };
    @Override
    public Material getSillyBuildingBlock() {
        // this doesn't have to be a full block or anything
        return SILLY_BLOCKS[MathUtils.clamp((int)(Math.random() * SILLY_BLOCKS.length), 0, SILLY_BLOCKS.length - 1)];
    }
    @Override
    public ItemStack getFunnyItem() {
        double roll = Math.random();
        ItemStack item;
        // just cuz, sometimes give/show a diamond!
        if (roll < 0.05)
            item = new ItemStack(Material.DIAMOND, 1);
        // just for you!
        else if (roll < 0.3) {
            item = new ItemStack(Material.POPPY);
            var meta = item.getItemMeta();
            meta.displayName(net.kyori.adventure.text.Component.text("From a secret admirer...",
                TextColor.color(255, 255, 255), TextDecoration.ITALIC));
            item.setItemMeta(meta);
        }
        else if (roll < 0.55) {
            item = new ItemStack(Material.REDSTONE, (int)(Math.random() * 8) + 1);
            var meta = item.getItemMeta();
            meta.displayName(net.kyori.adventure.text.Component.text("Blood", TextColor.color(255, 50, 50)));
            item.setItemMeta(meta);
        }
        else if (roll < 0.75) {
            item = new ItemStack(Material.MUSIC_DISC_11);
        }
        else {
            item = new ItemStack(Material.PAPER);
            var meta = item.getItemMeta();
            meta.displayName(net.kyori.adventure.text.Component.text("5 Bucks"));
            item.setItemMeta(meta);
        }
        return item;
    }
    @Override
    public float getBotAssociatedHue() {
        return associatedHue;
    }

    // ~ SECTION OVER! ~

    // Chat stuff
    @Override
    public double getTalkativeness() {
        return talkativeness;
    }
    @Override
    public boolean trySendChatMessage(BotChatPrompt prompt, boolean alwaysSend) {
        return trySendChatMessage(prompt, 0.0, false);
    }
    @Override
    public boolean trySendChatMessage(BotChatPrompt prompt, double extraFailChance) {
        return trySendChatMessage(prompt, extraFailChance, false);
    }
    private boolean trySendChatMessage(BotChatPrompt prompt, double extraFailChance, boolean alwaysSend) {
        if (TerminatorPlusPlus.doBotsTalk() &&
            (alwaysSend ||
            (Math.random() < this.talkativeness
            && Math.random() >= extraFailChance)))
        {
            // Get the message first
            String genMessage = prompt.generateChatMessage(this.chatPersonality);
            net.kyori.adventure.text.Component message;
            
            // Sending it in chat is easy
            if (TerminatorPlusPlus.doBotsTalkInChat()) {
                // Generate the message w/ the username (and possibly with color)
                message = net.kyori.adventure.text.Component.text('<' + this.displayName + "> ").append(
                    TerminatorPlusPlus.isChatColored() ?
                    net.kyori.adventure.text.Component.text(genMessage, this.chatMessageColor)
                    :
                    net.kyori.adventure.text.Component.text(genMessage));

                // Just send it to all players
                if (!TerminatorPlusPlus.isBotChatProximity())
                    TerminatorPlusPlus.getInstance().sendGlobalChatMessage(message);
                // Except for if it has to have a proximity check
                else {
                    Location botLoc = this.getLocation();
                    for (Player p : TerminatorPlusPlus.getInstance().getServer().getOnlinePlayers()) {
                        if (botLoc.distance(p.getLocation()) <= TerminatorPlusPlus.PROXIMITY_CHAT_DISTANCE_BOTS)
                            p.sendMessage(message);
                    }
                }
            }
            // Putting it above its head is a little more difficult
            if (TerminatorPlusPlus.doBotsTalkAboveHeads())
            {
                message = net.kyori.adventure.text.Component.text(genMessage, this.chatMessageColor);
                // But we don't have to worry about it. Send it off to another method to worry about!
                TerminatorPlusPlus.getInstance().getChatWorldManager()
                    .createOverheadChatMessage(this.getBukkitEntity(), message);
            }
            return true;
        }
        return false;
    }

    // The higher this value is, the closer the Y is to the original (asymptotically)
    // - if target's below, it prioritizes horizontal movement
    // - if target's above, it prioritizes vertical movement
    // ^ this is optimized for hills basically. Don't dig down if you can just walk down,
    //   and don't dig into them if you can jump/pillar up
    private static final double MOVE_NEG_Y_STRETCH_FACTOR = -2.25;
    private static final double MOVE_POS_Y_STRETCH_FACTOR = -29.0;
    private static final double MOVE_POS_Y_CUTOFF = 24.0;
    @Override
    public double transformMoveY(double baseY) {
        // No clamp if it's negative, because it just levels out
        // -- and we want it to just more horizontally if it's really laterally far away
        if (baseY < 0.0)
            return MOVE_NEG_Y_STRETCH_FACTOR * Math.log(baseY / MOVE_NEG_Y_STRETCH_FACTOR + 1.0);

        // We gotta clamp it though if it's positive. We don't want it trying to pillar up to y=1000
        if (baseY > MOVE_POS_Y_CUTOFF) {
            return
                MOVE_POS_Y_STRETCH_FACTOR * Math.log(MOVE_POS_Y_CUTOFF / MOVE_POS_Y_STRETCH_FACTOR + 1.0)
                + (baseY - MOVE_POS_Y_CUTOFF);
        }
        return MOVE_POS_Y_STRETCH_FACTOR * Math.log(baseY / MOVE_POS_Y_STRETCH_FACTOR + 1.0);
    }

    @Override
    public boolean calcLineOfSight(Object entity) {
        return this.hasLineOfSight((Entity)entity);
    }

    @Override
    public Personality getBotPersonality() {
        return this.personality;
    }

    @Override
    public void setBotPersonalityOrRandomize(Personality p, int skillPoints) {
        if (p == null) {
            p = Terminator.getRandomPersonality(skillPoints);
        }

        this.personality = p;
        this.chatPersonality = BotChatPrompt.convertToChatPersonality(this.personality);
    }

    @Override
    public boolean isBotOfPersonality(Personality p) {
        return this.personality == p;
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
        // // Turns out this doesn't work because the bot is a mock-player, and the game profile fake username overrides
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
        if (newVerbosity >= 1) {
            setDebugInfoAsName();
        }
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
        if (goal == null)
            this.setBoredomDelay(0);
        else
            this.setBoredomDelay(goal.getBaseBoredomTicks());
        this.goal = goal;
        if (TerminatorPlusPlus.isDebugVerbosity(2))
            TerminatorPlusPlus.getInstance().sendGlobalChatMessage("Bot \""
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
        if (possibleEntities.size() > 0) {
            setAttackGoal(possibleEntities.get(
                MathUtils.clamp(
                    (int)(Math.random() * possibleEntities.size()),
                    0, possibleEntities.size())
                ));
            return true;
        }
        return false;
    }

    @Override
    public void selfSetNewGoal(boolean firstGoal) {
        double rand = Math.random();
        Goal newGoal = null;
        if (firstGoal) {
            // Some personalities have a set starting/boredom goal
            switch (this.personality) {
                case Personality.Mellow:
                    if (rand < 0.375)
                        newGoal = new WanderGoal(350 + (int)(rand * 400), this.getLocation(), true);
                    else
                        rand = Math.random();
                    break;
                case Personality.Aggressive:
                    newGoal = new AttackGoal(this); // just do it forever! yay!
                    break;
                default:
                    break;
            }
        }
        // Otherwise (or if nothing is preferred to start with), they each have their own random chances
        if (newGoal == null) {
            switch (this.personality) {
                case Personality.Mellow:
                    // chance to wander
                    if (rand < 0.6)
                        newGoal = new WanderGoal(425, this.getLocation(), true);
                    // otherwise it builds some bullshit
                    else
                        newGoal = new PlaceBlockGoal(
                            WorldUtils.getRandomBlockAboveGround(this.getLocation(), 2.0, 6.5, SearchBlockMode.PlaceMode()),
                            this.getSillyBuildingBlock(), 150);
                    // this one doesn't attack if not provoked.
                    break;
                case Personality.Aggressive:
                    newGoal = new AttackGoal(this); // shouldn't even ever get to this point!
                    break;
                case Personality.Pyromaniac:
                    // Chance to just place TNT down somewhere
                    if (rand < 0.075)
                        newGoal = new PlaceBlockGoal(
                            WorldUtils.getRandomBlockAboveGround(this.getLocation(), 2.5, 10.0, SearchBlockMode.PlaceMode()),
                            Material.TNT, 300);
                    // Random chance to try to- FIRE! FIRE! FIRE!
                    if (rand < 0.3375) {
                        // Search for TNT in a radius, and prioritize lighting it
                        Location fireLoc = WorldUtils.findBlockInRange(Material.TNT, this.getLocation(), 10);
                        // Otherwise, just light some random block on fire, that's still fun
                        if (fireLoc == null)
                            fireLoc = WorldUtils.getRandomBlockAboveGround(this.getLocation(), 2.0, 8.0, SearchBlockMode.PlaceMode());
                        newGoal = new IgniteGoal(375, fireLoc.getBlock().getLocation());
                    }
                    // chance to wander
                    else if (rand < 0.6)
                        newGoal = new WanderGoal(350, this.getLocation(), true);
                    else {
                        // chance to start a fight, unprovoked
                        if (rand < 0.75 && tryToRandomlyAttackNearbyNonPlayerEntity())
                            break;
                        // chance to attack, but only for a given amount of time
                        newGoal = new IgniteGoal(350 + (int)(Math.random() * 250), EnumTargetGoal.NEAREST_VULNERABLE_PLAYER);
                    }
                    break;
                case Personality.Fearful:
                case Personality.Normal:
                    // chance to wander
                    if (rand < 0.35)
                        newGoal = new WanderGoal(450, this.getLocation(), true);
                    // chance to build some bullshit
                    else if (rand < 0.5)
                        newGoal = new PlaceBlockGoal(
                            WorldUtils.getRandomBlockAboveGround(this.getLocation(), 2.0, 8.0, SearchBlockMode.PlaceMode()),
                            this.getSillyBuildingBlock(), 325);
                    else {
                        // chance to start a fight, unprovoked
                        if (rand < 0.65 && tryToRandomlyAttackNearbyNonPlayerEntity())
                            break;
                        // chance to try to attack for a little bit
                        newGoal = new AttackGoal(this, 325 + (int)(Math.random() * 300));
                    }
                    break;
            }
        }
        if (newGoal != null)
            this.setGoal(newGoal);
    }

    @Override
    public void setAttackGoal() {
        setAttackGoal(null);
    }
    @Override
    public void setAttackGoal(UUID specifiedTarget) {
        int boredTime = 350 + (int)(Math.random() * 550);

        // They all just attack normally...
        // except for the pyromaniac.
        if (isBotOfPersonality(Personality.Pyromaniac)) {
            this.setGoal(
                specifiedTarget != null ?
                new IgniteGoal(boredTime, specifiedTarget)
                : new IgniteGoal(boredTime, EnumTargetGoal.NEAREST_VULNERABLE_PLAYER));
            return;
        }

        // All the other ones only differ in terms of how persistent they are
        if (isBotOfPersonality(Personality.Aggressive))
            boredTime = -1;
        else if (isBotOfPersonality(Personality.Mellow))
            boredTime = (int)(boredTime * 0.7);
        this.setGoal(
            specifiedTarget != null ? 
            new AttackGoal(this, boredTime, specifiedTarget)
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

    public void setRemoveOnDeath(boolean enabled) {
        this.removeOnDeath = enabled;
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
        if (removeOnDeath) {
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
        if (desiredRepeatBuildingBlock != null && !desiredRepeatBuildingBlock.equals(Material.AIR))
            this.randomlyDropItem(desiredRepeatBuildingBlock,
                (int)Math.round(rand.nextDouble() * 3 * (statMobility.levelFactor())) + 4, 0.135);
        // And maybe a funny item on rare occasion...
        if (rand.nextDouble() < 0.03)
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

        super.die(damageSource);
        this.dieCheck();

        // Have a possibility for other bots to mourn
        if (TerminatorPlusPlus.doBotsTalk()) {
            int thisID = this.getEntityId();
            var botManager = TerminatorPlusPlus.getInstance().getManager();
            if (botManager.getBotCount() > 0) {
                // Do a search for bots that might want to mourn (if they're in vicinity)
                List<Terminator> possibleMourners = new ArrayList<Terminator>();
                Location botLoc = this.getLocation();
                botManager.forEachBot((Terminator bot) -> {
                    if (bot.getEntityId() != thisID
                        && bot.getLocation().distance(botLoc) <= 35.0)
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
                        && rand.nextDouble() < bot.getTalkativeness() * 1.1)
                    {
                        // Because of the delay here, to not burden the system with expensive delays, we just do all the checks ahead of time
                        scheduler.runTaskLater(plugin, () -> {
                            bot.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.Mourn, deadbotName), true);
                        }, rand.nextInt(5, 30));
                    }
                }
            }
        }
    }

    @Override
    public void push(@Nonnull Entity entity) {
        if (!this.isPassengerOfSameVehicle(entity) && !entity.noPhysics && !this.noPhysics) {
            double d0 = entity.getX() - this.getZ();
            double d1 = entity.getX() - this.getZ();
            double d2 = Mth.absMax(d0, d1);
            if (d2 >= 0.009999999776482582D) {
                d2 = Math.sqrt(d2);
                d0 /= d2;
                d1 /= d2;
                double d3 = 1.0D / d2;
                if (d3 > 1.0D) {
                    d3 = 1.0D;
                }

                d0 *= d3;
                d1 *= d3;
                d0 *= 0.05000000074505806D;
                d1 *= 0.05000000074505806D;

                if (!this.isVehicle()) {
                    velocity.add(new Vector(-d0, 0.0D, -d1));
                }

                if (!entity.isVehicle()) {
                    entity.push(d0, 0.0D, d1);
                }
            }
        }
    }

    @SuppressWarnings("null")
    @Override
    public boolean hurt(@Nonnull DamageSource damagesource, float f) {
        Entity attacker = damagesource.getEntity();
        
        float damage;

        boolean playerInstance = attacker != null && attacker instanceof ServerPlayer;
        boolean alreadySentChatMessage = false;

        Player killer;
        
        if (playerInstance) {
            killer = ((ServerPlayer) attacker).getBukkitEntity();

            BotDamageByPlayerEvent event = new BotDamageByPlayerEvent(this, killer, f);

            agent.onPlayerDamage(event);

            if (event.isCancelled()) {
                return false;
            }

            damage = event.getDamage();

            // unless it's scared, ATTACK THAT FUCKING PLAYER!!!!
            if (isBotOfPersonality(Personality.Fearful) && (damage > 0.75 || getHealth() <= 5.5f)) {
                if (!(this.getGoal() instanceof FleeGoal))
                    alreadySentChatMessage = this.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.Scared, killer), 0.0);
                this.setGoal(new FleeGoal(75 + (int)(Math.random() * 100), attacker.getUUID(), 20.0));
            }
            else if (!damagesource.isCreativePlayer()) {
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
            if (playerInstance)
                safeTicks = 0;

            if (attacker != null) {
                if (playerInstance && !isAlive()) {
                    agent.onBotKilledByPlayer(new BotKilledByPlayerEvent(this, killer));
    
                } else {
                    kb(getLocation(), attacker.getBukkitEntity().getLocation(), attacker);
                }
            }

            // Possibly drink a potion or something in response
            else {
                DamageCause cause = this.getBukkitEntity().getLastDamageCause().getCause();
                if (cause.compareTo(DamageCause.DROWNING) == 0 && Math.random() < statConstitution.getPotionWaterBreathChance())
                    tryStartDrinkingPotion(PotionType.WATER_BREATHING, PotionEffectType.WATER_BREATHING, 600, 0);
                if (cause.compareTo(DamageCause.LAVA) == 0 && Math.random() < statConstitution.getPotionFireResChance())
                    tryStartDrinkingPotion(PotionType.FIRE_RESISTANCE, PotionEffectType.FIRE_RESISTANCE, 600, 0);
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
        if (attacker.getBukkitEntity() instanceof Player && ((Player) attacker.getBukkitEntity()).getInventory().getItemInMainHand().getItemMeta() != null) {
            if (((Player) attacker.getBukkitEntity()).getInventory().getItemInMainHand().getItemMeta().hasEnchant(Enchantment.KNOCKBACK) && attacker.getBukkitEntity() instanceof Player) {
                int kbLevel = ((Player) attacker.getBukkitEntity()).getInventory().getItemInMainHand().getItemMeta().getEnchants().get(Enchantment.KNOCKBACK);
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
        // a sword is a tool. speaking philosophically, but also it breaks cobwebs and stuff
        return List.of(this.sword, this.pickaxe, this.axe, this.shovel, this.hoe);
    }

    public void dropItem(ItemStack item) {
        this.getLocation().getWorld().dropItemNaturally(this.getLocation(), item);
    }
    @Override
    public boolean randomlyDropItem(Material item, int maxStackSize, double chance) {
        if (item == null || item.equals(Material.AIR) || maxStackSize == 0 || Math.random() >= chance)
            return false;
        ItemStack itemStack = new ItemStack(item);
        itemStack.setAmount((int)Math.round(Math.random() * (maxStackSize - 1)) + 1);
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
    public boolean attemptBlockPlace(Location loc, Material type, boolean down) {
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
        World world = loc.getWorld();

        this.setBlockDelay();

        // if (!LegacyMats.isSolid(block.getType())) {
            block.setType(type);
            if (world != null)
                world.playSound(loc, block.getBlockSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1, 1);
            return true;
        // }
        // return false;
    }
    @Override
    public boolean attemptPlaceWater(boolean isClutch, Location loc, boolean force) {
        return attemptPlaceLiquid(isClutch, loc, force, false);
    }
    @Override
    public boolean attemptPlaceLiquid(boolean isClutch, Location loc, boolean force, boolean isLava) {
        Block block = loc.getBlock();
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
    public boolean attemptIgniteBlock(Location loc) {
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
        var entity = loc.getWorld().spawnEntity(loc, entityType, true);
        if (entity == null)
            return null;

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

    // Consumables
    @Override
    public boolean tryStartDrinkingPotion(PotionType visualType, PotionEffectType effectType, int duration, int amplifier) {
        if (consumptionTicks != 0)
            return false;
        this.currentDrinkingPotion = new PotionEffect(effectType, duration, amplifier);
        this.consumptionTicks = POTION_DRINK_TICKS;

        consumptionItem = new ItemStack(Material.POTION, 1);
        PotionMeta meta = (PotionMeta) consumptionItem.getItemMeta();
        meta.setBasePotionType(visualType);
        consumptionItem.setItemMeta(meta);
        setItem(consumptionItem);
        
        // (sound is actually played separately because it has to repeat)
        return true;
    }
    private void finishDrinkingPotion(PotionEffect effect) {
        // apply the effect
        effect.apply(this.getBukkitLivingEntity());
        currentDrinkingPotion = null;
        // empty the bottle (and remove it shortly after if it hasn't already been replaced)
        setItem(new ItemStack(Material.GLASS_BOTTLE));
        scheduler.runTaskLater(plugin, () -> {
            if (this.getBukkitEntity().getItemInHand().getType().equals(Material.GLASS_BOTTLE))
                this.setItem(null);
        }, 10 + (int)(Math.random() * 10));
    }

    @Override
    public boolean tryStartEatingFood(Material type) {
        if (consumptionTicks != 0)
            return false;
        
        consumptionItem = new ItemStack(type);
        this.currentDrinkingPotion = null; // just in case
        // not all food has the same consumption time but idk how to find it and I doubt they'll be eating dried kelp.
        this.consumptionTicks = FOOD_EAT_TICKS;
        setItem(consumptionItem);

        // MAKE IT DO THE ANIMATION SOMEHOW!!!!!
        // [    idk how :(    ]
        // there isn't an eating animation in 3rd person. How did I not remember that.
        return true;
    }
    private void finishEatingFood(ItemStack item) {
        // The rest of this is unimplemented for now.

        // Play burp sound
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
        getBukkitEntity().setSwimming(true);
        registerPose(Pose.SWIMMING);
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
        //entityData.set(new EntityDataAccessor<>(6, EntityDataSerializers.POSE), pose);
        //sendPacket(new ClientboundSetEntityDataPacket(getId(), entityData, false));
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
