package net.nuggetmc.tplus.bot;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Pair;

import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nuggetmc.tplus.TerminatorPlus;
import net.nuggetmc.tplus.api.Terminator;
import net.nuggetmc.tplus.api.agent.Agent;
import net.nuggetmc.tplus.api.agent.legacyagent.EnumTargetGoal;
import net.nuggetmc.tplus.api.agent.legacyagent.LegacyMats;
import net.nuggetmc.tplus.api.agent.legacyagent.ai.NeuralNetwork;
import net.nuggetmc.tplus.api.event.BotDamageByPlayerEvent;
import net.nuggetmc.tplus.api.event.BotFallDamageEvent;
import net.nuggetmc.tplus.api.event.BotKilledByPlayerEvent;
import net.nuggetmc.tplus.api.goals.*;
import net.nuggetmc.tplus.api.utils.*;
import net.nuggetmc.tplus.nms.MockConnection;
import net.nuggetmc.tplus.utils.NMSUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftArmorStand;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
//import org.bukkit.entity.Damageable; // conflicts all around!! I hate it here!!!!
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
// import org.bukkit.inventory.meta.Damageable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.*;

public class Bot extends ServerPlayer implements Terminator {

    private static Personality[] ALL_PERSONALITIES = null;
    public static Personality getNamedOrRandomPersonality(String name) {
        if (name == null)
            return getRandomPersonality();

        if (ALL_PERSONALITIES == null)
            ALL_PERSONALITIES = Personality.values();

        String lowerCaseName = name.toLowerCase().trim();
        for (int i = 0; i < ALL_PERSONALITIES.length; ++i)
            if (ALL_PERSONALITIES[i].name().toLowerCase().equals(lowerCaseName))
                return ALL_PERSONALITIES[i];

        return getRandomPersonality();
    }
    public static Personality getRandomPersonality() {
        if (ALL_PERSONALITIES == null)
            ALL_PERSONALITIES = Personality.values();

        return ALL_PERSONALITIES[(int)(Math.random() * ALL_PERSONALITIES.length)];
    }
    
    private final TerminatorPlus plugin;
    private final BukkitScheduler scheduler;
    private final Agent agent;
    private final Vector offset;
    public ItemStack defaultItem;
    private NeuralNetwork network;
    private boolean shield;
    private boolean blocking;
    private boolean blockUse;
    private Vector velocity;
    private Vector oldVelocity;
    private boolean removeOnDeath;
    private byte groundTicks;
    private byte jumpTicks;
    private byte noFallTicks;
    private byte attackTicks;
    private byte blockTicks;
    private byte waterBucketTicks;
    private List<Block> standingOn = new ArrayList<>();
    private UUID targetPlayer = null;
    private boolean inPlayerList;

    // For tracking stats
    private int aliveTicks;
    private int kills;
    private static final int RECENT_MOVEMENTS_STORED = 15;
    private Location oldLocation;
    private List<Double> mostRecentMovements;

    // Noodle-added variables relating bot customization and personalization
    public static final int MAX_LEVEL = 5; // [0,5]
    private int level;
    private Personality personality;
    private Goal goal;
    private int boredomTicks;

    // Tools
    private ItemStack sword;
    private ItemStack pickaxe;
    private ItemStack axe;
    private ItemStack shovel;
    private ItemStack hoe;
    // Armor
    private ItemStack helmet;
    private ItemStack chestplate;
    private ItemStack leggings;
    private ItemStack boots;

    // Debug stuff
    private CraftArmorStand debugArmorStand;

    private Bot(MinecraftServer minecraftServer, ServerLevel worldServer, GameProfile profile, boolean addToPlayerList) {
        super(minecraftServer, worldServer, profile, ClientInformation.createDefault());

        this.plugin = TerminatorPlus.getInstance();
        this.scheduler = Bukkit.getScheduler();
        this.agent = plugin.getManager().getAgent();
        this.defaultItem = new ItemStack(Material.AIR);
        this.velocity = new Vector(0, 0, 0);
        this.oldVelocity = velocity.clone();
        this.noFallTicks = 60;
        this.attackTicks = 0;
        this.blockTicks = 0;
        this.waterBucketTicks = 0;
        this.level = 0;
        this.personality = Personality.Normal;
        this.boredomTicks = 0;
        this.removeOnDeath = true;
        this.oldLocation = null;
        this.mostRecentMovements = new ArrayList<Double>(RECENT_MOVEMENTS_STORED + 1);
        this.offset = MathUtils.circleOffset(3);
        if (addToPlayerList) {
            minecraftServer.getPlayerList().getPlayers().add(this);
            inPlayerList = true;
        }

        // Just default some values I guess. Think Hava actually does this on its own? but idk

        //this.entityData.set(new EntityDataAccessor<>(16, EntityDataSerializers.BYTE), (byte) 0xFF);
    }

    public static Bot createBot(Location loc, String name) {
        return createBot(loc, name, MojangAPI.getSkin(name), 0, Personality.Normal);
    }

    public static Bot createBot(Location loc, String name, int level, Personality personality) {
        return createBot(loc, name, MojangAPI.getSkin(name), level, personality);
    }

    public static Bot createBot(Location loc, String name, String[] skin) {
        return createBot(loc, name, skin, 0, Personality.Normal);
    }

    public static Bot createBot(Location loc, String name, String[] skin, int level, Personality personality) {
        MinecraftServer nmsServer = ((CraftServer) Bukkit.getServer()).getServer();
        ServerLevel nmsWorld = ((CraftWorld) Objects.requireNonNull(loc.getWorld())).getHandle();

        UUID uuid = BotUtils.randomSteveUUID();

        CustomGameProfile profile = new CustomGameProfile(uuid, ChatUtils.trim16(name), skin);

        boolean addPlayerList = TerminatorPlus.getInstance().getManager().addToPlayerList();

        Bot bot = new Bot(nmsServer, nmsWorld, profile, addPlayerList);

        bot.connection = new ServerGamePacketListenerImpl(nmsServer, new MockConnection(), bot, CommonListenerCookie.createInitial(bot.getGameProfile(), false));

        bot.level = level;
        bot.personality = personality;

        // Does some debug stuff maybe
        bot.updateDebugVerbosity(TerminatorPlus.getDebugVerbosity());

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

        bot.initTools(bot.level);
        // Chance to take 1 level down in armor to trade for a totem
        int baseArmorLevel = bot.level;
        if (baseArmorLevel >= 1 && Math.random() < 0.07) {
            baseArmorLevel -= 1;
            bot.setItemOffhand(new ItemStack(Material.TOTEM_OF_UNDYING));
        }
        bot.initArmor(baseArmorLevel);

        TerminatorPlus.getInstance().getManager().add(bot);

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

    @Override
    public NeuralNetwork getNeuralNetwork() {
        return network;
    }

    @Override
    public void setNeuralNetwork(NeuralNetwork network) {
        this.network = network;
    }

    @Override
    public boolean hasNeuralNetwork() {
        return network != null;
    }

    private void renderAll() {
        Packet<?>[] packets = getRenderPacketsNoInfo();
        this.entityData.set(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE), (byte) 0x7F);
        Bukkit.getOnlinePlayers().forEach(p -> renderNoInfo(((CraftPlayer) p).getHandle().connection, packets, false));
    }

    private void render(ServerGamePacketListenerImpl connection, Packet<?>[] packets, boolean login) {
        connection.send(packets[0]);
        connection.send(packets[1]);
        connection.send(packets[2]);

        if (login) {
            scheduler.runTaskLater(plugin, () -> connection.send(packets[3]), 10);
        } else {
            connection.send(packets[3]);
        }
    }

    private void renderNoInfo(ServerGamePacketListenerImpl connection, Packet<?>[] packets, boolean login) {
        connection.send(packets[0]);
        connection.send(packets[1]);

        if (login) {
            scheduler.runTaskLater(plugin, () -> connection.send(packets[2]), 10);
        } else {
            connection.send(packets[2]);
        }
    }

    public void render(ServerGamePacketListenerImpl connection, boolean login) {
        render(connection, getRenderPackets(), login);
    }

    @Override
    public void renderBot(Object packetListener, boolean login) {
        if (!(packetListener instanceof ServerGamePacketListenerImpl)) {
            throw new IllegalArgumentException("packetListener must be a instance of ServerGamePacketListenerImpl");
        }
        render((ServerGamePacketListenerImpl) packetListener, login);
    }

    private Packet<?>[] getRenderPackets() {
        return new Packet[]{
                new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, this),
                new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, this),
                //new ClientboundSetEntityDataPacket(this.getId(), this.entityData, true),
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
    public Vector getOffset() {
        return offset;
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

        super.tick();

        if (!isAlive()) return;

        aliveTicks++;

        if (jumpTicks > 0) --jumpTicks;
        if (noFallTicks > 0) --noFallTicks;
        if (attackTicks > 0) --attackTicks;
        if (blockTicks > 0) --blockTicks;
        if (waterBucketTicks > 0) --waterBucketTicks;
        if (boredomTicks > 0) --boredomTicks;

        // Update some debug info in the name if it has to
        if (TerminatorPlus.isDebugVerbosity(1)) {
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
        float regenAmount = 0.025f;
        float amount;

        if (health < maxHealth - regenAmount) {
            amount = health + regenAmount;
        } else {
            amount = maxHealth;
        }

        setHealth(amount);

        fallDamageCheck();

        oldVelocity = velocity.clone();

        doTick();
    }

    private void loadChunks() {
        Level world = level();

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
    public void changeVel(Vector vel) {
        // To make it a little less OP, it can only change direction while on the ground
        // (also this includes jumping, so it needs to be on the ground for that too obviously)
        if (groundTicks > 1) {
            // previously resets the so called "jumpTicks" to 4
            velocity = vel;
        }
    }

    @Override
    public void jump() {
        if (calcCanJump())
            changeVel(velocity.add(new Vector(0, this.getJumpSpeed(), 0)));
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
    public void walk(Vector vel) {
        double max = 0.4;

        Vector sum = velocity.clone().add(vel);
        if (sum.length() > max) sum.normalize().multiply(max);

        velocity = sum;
    }

    @Override
    public boolean attack(org.bukkit.entity.Entity entity) {
        // Don't do it if the delay isn't up
        if (attackTicks != 0)
            return false;
        attackTicks = getAttackDelay();

        ItemStack weapon = getWeapon();
        faceLocation(entity.getLocation());
        setItem(weapon);
        punch();

        // Note that this is NOT the default damage! but some dumbfuck (sorry)
        // custom mapping made by the original plugin devs
        double damage = ItemUtils.getLegacyAttackDamage(weapon);

        if (entity instanceof org.bukkit.entity.Damageable) {
            ((org.bukkit.entity.Damageable) entity).damage(damage, getBukkitEntity());
            return true;
        }
        return false;
    }

    @Override
    public void punch() {
        swing(InteractionHand.MAIN_HAND);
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

    // ~ SECTION FOR CUSTOM VARIABLES & SUCH THAT I, NOODLE, ADDED ~

    // Tick delays
    @Override
    public byte getAttackDelay() {
        byte delay = 10; // minimum delay of 10. They're (not quite) perfect!

        // Delay mostly based upon level
        // (max delay is only 1.5 seconds, and doesn't go down that much with level
        //  because the attacks get more powerful with level so it's dangerous as hell)
        delay += (1.0 - this.level / (double)MAX_LEVEL) * 15;
        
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
    public byte getBlockDelay() {
        byte delay = 0; // minimum delay of 0. They're too perfect!

        // Delay mostly based upon level
        // max delay is only 1 second, they need to build kinda fast
        delay += (1.0 - this.level / (double)MAX_LEVEL) * 15;
        
        // Also add some randomization, just for fun!
        // at max, only changes it by a little over a second in either direction
        delay += Math.round((Math.random() * 2.0 - 1.0) *
            ((1.0 - this.level / (double)MAX_LEVEL) * 20.0));

        // Slight changes based on personality
        if (isBotOfPersonality(Personality.Mellow))
            delay = 0; // the zen mindset of the mellow bots makes them perfect builders
        
        // Clamp it, just in case
        if (delay < 0)
            delay = 0;

        return delay;
    }
    @Override
    public byte getWaterBucketDelay() {
        byte delay = 0; // minimum delay of 0. They're too perfect!

        // Delay mostly based upon level
        // max typical delay is 4 seconds, which should hopefully give
        // enough time to juke them out and maybe kill them from fall damage?
        //  also the randomization of this and the chance helps too
        delay += (1.0 - this.level / (double)MAX_LEVEL) * 60;
        
        // Also add some randomization, just for fun!
        // (max ranges from 0 to 30)
        delay += Math.round(Math.random() *
            ((1.0 - this.level / (double)MAX_LEVEL) * 30.0));

        // Slight changes based on personality
        if (isBotOfPersonality(Personality.Mellow))
            delay = 0; // the zen mindset of the mellow bots makes them perfect clutch-ers
        
        // Clamp it, just in case
        if (delay < 0)
            delay = 0;

        return delay;
    }
    @Override
    public byte getJumpDelay() {
        byte delay = 4; // original base delay of 4

        // Delay mostly based upon level
        delay += (1.0 - this.level / (double)MAX_LEVEL) * 7;

        // Slight changes based on personality
        if (isBotOfPersonality(Personality.Mellow))
            delay += 2;
        else if (isBotOfPersonality(Personality.Fearful))
            delay -= 2;
        
        // Also add some randomization, just for fun!
        // (max ranges from 6 to 0 in both directions)
        delay += Math.round((Math.random() * 2.0 - 1.0) *
            ((1.0 - this.level / (double)MAX_LEVEL) * 6.0));
        
        // Clamp it, just in case
        if (delay < 3)
            delay = 3;

        return delay;
    }

    // Floating point outputs
    @Override
    public double getSpeedFactor(double distance) {
        double factor = 1.0;

        // Changes based upon bot state
        {
            // Slight changes to speed based upon level
            // from 90% to 105%
            factor *= (this.level / (double)MAX_LEVEL) * 0.12 + 0.95;
    
            // Other changes to speed based on personality
            if (isBotOfPersonality(Personality.Mellow))
                factor *= .8;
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
                factor *= 0.6; // this is pretty much to avoid it jumping back and forth
        }

        return factor;
    }

    @Override
    public double getMaxAtypicalMovementSpeed() {
        // typical walking speed is ~0.4 I believe.
        return (this.level / (double)MAX_LEVEL) * 0.225 + 0.3;
    }

    // Random chances (these have built in delays)
    @Override
    public boolean calcCanWaterBucket() {
        if (waterBucketTicks != 0)
            return false;

        // Chance ranges from 20% to 100%
        double chance = (this.level / (double)MAX_LEVEL) * 0.8 + 0.2;

        // Modification based on personality
        if (isBotOfPersonality(Personality.Mellow))
            chance = 1.0; // this is what they're putting all their mental energy towards

        // this one is done in LegacyAgent, so the tick check has to be done here
        if (chance > Math.random()) {
            waterBucketTicks = getWaterBucketDelay();
            return true;
        }
        return false;
    }
    @Override
    public boolean calcCanJump() {
        if (jumpTicks != 0)
            return false;

        // Chance ranges from 05% to 60%
        // note that these are low because they are run 15 times a second
        double chance = (this.level / (double)MAX_LEVEL) * 0.55 + 0.05;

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
            jumpTicks = getJumpDelay();
            return true;
        }
        return false;
    }
    @Override
    public boolean calcCanPlaceBlock() {
        if (blockTicks != 0)
            return false;

        // Chance ranges from 50% to 100%
        double chance = (this.level / (double)MAX_LEVEL) * 0.5 + 0.5;

        // changes based on personality
        if (isBotOfPersonality(Personality.Aggressive))
            chance += 0.75;
        else if (isBotOfPersonality(Personality.Mellow))
            chance = 1.0; // they're focusing.

        if (chance > Math.random()) {
            blockTicks = getBlockDelay();
            return true;
        }
        return false;
    }

    // Other personality/context-based things
    @Override
    public Material getBuildingBlock() {
        // the roll that decides it all...
        double rand = Math.random();

        // Changes based upon dimension
        if (this.getDimension() == World.Environment.NETHER) {
            // Most common is blackstone
            if (rand < 0.6)
                return Material.BLACKSTONE;

            // Then cobble
            if (rand < 0.9)
                return Material.COBBLESTONE;

            // And sometimes fleshstone
            return Material.NETHERRACK;
        }
        else {
            // Personality overrides some rolls
            if (isBotOfPersonality(Personality.Pyromaniac)) {
                if (rand < 0.075)
                    return Material.TNT; // :)
                else if (rand < 0.265)
                    return Material.WHITE_WOOL;
            }
                

            // Primary block is a mix between cobble/cobbled deepslate/planks based on height
            // deepslate: -16 to 7
            // planks: 64 to 200
            if (rand < 0.6)
            {
                double y = this.getY();
                if (y < 32)
                {
                    if (Math.random() > (y + 16.0) / 23.0)
                        return Material.COBBLED_DEEPSLATE;
                }
                else
                {
                    if (Math.random() < (y - 64.0) / 136.0)
                        return Material.OAK_PLANKS;
                }
                return Material.COBBLESTONE;
            }

            // Then dirt
            if (rand < 0.8)
                return Material.DIRT;

            // Then the other types of stone, for some reason
            if (rand < 0.80667)
                return Material.GRANITE;
            if (rand < 0.91333)
                return Material.ANDESITE;
            return Material.DIORITE;
        }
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
            meta.displayName(net.kyori.adventure.text.Component.text("From a secret admirer...", TextColor.color(255, 255, 255), TextDecoration.ITALIC));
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

    // ~ SECTION OVER! ~

    // The higher this value is, the closer the Y is to the original (asymptotically)
    // - if target's below, it prioritizes horizontal movement
    // - if target's above, it prioritizes vertical movement
    // ^ this is optimized for hills basically. Don't dig down if you can just walk down,
    //   and don't dig into them if you can jump/pillar up
    private static final double MOVE_NEG_Y_STRETCH_FACTOR = -2.25;
    private static final double MOVE_POS_Y_STRETCH_FACTOR = -29.0;
    private static final double MOVE_POS_Y_POS_CUTOFF = 24.0;
    @Override
    public double transformMoveY(double baseY) {
        // Just the normal equation if it's negative
        if (baseY < 0.0) {
            return MOVE_NEG_Y_STRETCH_FACTOR * Math.log(baseY / MOVE_NEG_Y_STRETCH_FACTOR + 1.0);
        }

        // We gotta clamp it though if it's positive. We don't want it trying to pillar up to y=1000
        if (baseY > MOVE_POS_Y_POS_CUTOFF) {
            return
                MOVE_POS_Y_STRETCH_FACTOR * Math.log(MOVE_POS_Y_POS_CUTOFF / MOVE_POS_Y_STRETCH_FACTOR + 1.0)
                + (baseY - MOVE_POS_Y_POS_CUTOFF);
        }
        return MOVE_POS_Y_STRETCH_FACTOR * Math.log(baseY / MOVE_POS_Y_STRETCH_FACTOR + 1.0);
    }

    @Override
    public boolean calcLineOfSight(Object entity) {
        return this.hasLineOfSight((Entity)entity);
    }
    
    @Override
    public int getBotLevel() {
        return this.level;
    }
    
    @Override
    public void setBotLevel(int level) {
        this.level = level;
    }

    @Override
    public Personality getBotPersonality() {
        return this.personality;
    }

    @Override
    public void setBotPersonality(Personality p) {
        this.personality = p;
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
        // Turns out this doesn't work because the bot is a mock-player, and the game profile fake username overrides
        // any custom entity name given... oh well...
        this.setCustomName(
            net.minecraft.network.chat.Component.literal(
                (displayName + " [" + (goal == null ? "null" : goal.getName()) + ": " + boredomTicks + "]")
                )
            );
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
                this.debugArmorStand.setCustomName("[" + this.level + "] " + this.displayName + "'s Target");
                //this.debugArmorStand.setCustomName(net.minecraft.network.chat.Component.literal("[" + this.level + "] " + this.getDisplayName() + "'s Target"));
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
            this.setCustomNameVisible(false); // is this correct?
        }
        else
            this.setCustomName(Component.literal(displayName));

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
        if (TerminatorPlus.isDebugVerbosity(2))
            TerminatorPlus.getInstance().sendGlobalChatMessage("Bot \""
                + this.displayName + "\" changed goal to: "
                + (goal == null ? "null" : goal.getName())
                + ", boredom ticks: " + this.boredomTicks);
    }

    @Override
    public void selfSetNewGoal(boolean firstGoal) {
        double rand = Math.random();
        Goal newGoal = null;
        if (firstGoal) {
            // Some personalities have a set starting goal
            switch (this.personality) {
                case Personality.Mellow:
                    newGoal = new WanderGoal(350 + (int)(rand * 400), this.getLocation(), true);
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
                            WorldUtils.getRandomBlockAboveGround(this.getLocation(), 6.0),
                            this.getBuildingBlock(), 150);
                    // this one doesn't attack if not provoked.
                    break;
                case Personality.Aggressive:
                    newGoal = new AttackGoal(this); // shouldn't even ever get to this point!
                    break;
                case Personality.Pyromaniac:
                    // Random chance to try to- FIRE! FIRE! FIRE!
                    if (rand < 0.3) {
                        // Search for TNT in a radius, and prioritize lighting it
                        Location fireLoc = WorldUtils.findBlockInRange(Material.TNT, this.getLocation(), 10);
                        // Otherwise, just light some random block on fire, that's still fun
                        if (fireLoc == null)
                            fireLoc = WorldUtils.getRandomBlockAboveGround(this.getLocation(), 8.0);
                        newGoal = new IgniteGoal(375, fireLoc);
                    }
                    // chance to wander
                    else if (rand < 0.6)
                        newGoal = new WanderGoal(350, this.getLocation(), true);
                    // chance to attack, but only for a given amount of time
                    else
                        newGoal = new IgniteGoal(350 + (int)(Math.random() * 250), EnumTargetGoal.NEAREST_VULNERABLE_PLAYER);
                    break;
                case Personality.Fearful:
                case Personality.Normal:
                    // chance to wander
                    if (rand < 0.35)
                        newGoal = new WanderGoal(450, this.getLocation(), true);
                    // chance to build some bullshit
                    else if (rand < 0.5)
                        newGoal = new PlaceBlockGoal(
                            WorldUtils.getRandomBlockAboveGround(this.getLocation(), 8.0),
                            this.getBuildingBlock(), 325);
                    // chance to try to attack for a little bit
                    else
                        newGoal = new AttackGoal(this, 325 + (int)(Math.random() * 300));
                    break;
                default:
                    break;
            }
        }
        // so the compiler forces it to be set (well it doesn't do that anymore unfortunately...)
        this.setGoal(newGoal);
    }

    @Override
    public void setAttackGoal() {
        int boredTime = 350 + (int)(Math.random() * 550);

        // They all just attack normally...
        // except for the pyromaniac.
        if (isBotOfPersonality(Personality.Pyromaniac)) {
            this.setGoal(new IgniteGoal(boredTime, EnumTargetGoal.NEAREST_VULNERABLE_PLAYER));
            return;
        }

        // All the other ones only differ in terms of how persistent they are
        if (isBotOfPersonality(Personality.Aggressive))
            boredTime = -1;
        else if (isBotOfPersonality(Personality.Mellow))
            boredTime = (int)(boredTime * 0.7);
        this.setGoal(new AttackGoal(this, boredTime));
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

            scheduler.runTaskLater(plugin, this::removeBot, 20);

            this.removeTab();
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        // Remove the debug stuff if it exists
        updateDebugVerbosity(0);

        Random rand = new Random();

        // Possibly drop items/tools
        for (ItemStack item : getAllTools()) {
            this.randomlyDropItem(item, 0.1);
        }
        // Possibly drop armor
        var equipment = this.getBukkitEntity().getEquipment();
        this.randomlyDropItem(equipment.getHelmet(), 0.06);
        this.randomlyDropItem(equipment.getChestplate(), 0.06);
        this.randomlyDropItem(equipment.getLeggings(), 0.06);
        this.randomlyDropItem(equipment.getBoots(), 0.06);
        // DON'T DROP THE OFFHAND ITEM!! totems are OP and if it has a shield or whatever that's useless
        // Randomly drop some building blocks maybe too
        for (int i = 0; i < 3; i++)
            this.randomlyDropItem(getBuildingBlock(), (int)Math.round(rand.nextDouble() * 2 * (level)) + 2, 0.06);
        // And maybe a funny item on rare occasion...
        if (rand.nextDouble() < 0.03) {
            for (int i = 0; i < 2; i++)
                this.randomlyDropItem(getFunnyItem(), 0.75);
        }

        // Also drop some XP (doesn't try to check if player caused the kill because that's too finicky)
        // normal zombie experience is 5. A level 0 bot should give a little under 3x that
        // A fully leveled bot should give ~12x that or something
        for (int i = 0; i < 3; i++) {
            ExperienceOrb xpOrb = this.getLocation().getWorld().spawn(this.getLocation(), ExperienceOrb.class);
            xpOrb.setExperience((int)Math.round(3 * (level * 0.725 + 1) + rand.nextDouble(-1.0, 1.0)));
        }

        super.die(damageSource);
        this.dieCheck();
    }

    @Override
    public void push(Entity entity) {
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

    @Override
    public boolean hurt(DamageSource damagesource, float f) {
        Entity attacker = damagesource.getEntity();

        float damage;

        boolean playerInstance = attacker != null && attacker instanceof ServerPlayer;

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
            if (isBotOfPersonality(Personality.Fearful))
                this.setGoal(new FleeGoal(75 + (int)(Math.random() * 100), attacker.getUUID()));
            else if (!damagesource.isCreativePlayer())
                setAttackGoal();
        } else {
            killer = null;
            damage = f;
        }

        boolean damaged = super.hurt(damagesource, damage);

        if (!damaged && blocking) {
            getBukkitEntity().getWorld().playSound(getLocation(), Sound.ITEM_SHIELD_BLOCK, 1, 1);
        }

        if (damaged && attacker != null) {
            if (playerInstance && !isAlive()) {
                agent.onBotKilledByPlayer(new BotKilledByPlayerEvent(this, killer));

            } else {
                kb(getLocation(), attacker.getBukkitEntity().getLocation(), attacker);
            }
        }

        return damaged;
    }

    private void kb(Location loc1, Location loc2, Entity attacker) {
        Vector vel = loc1.toVector().subtract(loc2.toVector()).setY(0).normalize().multiply(0.3);

        if (isBotOnGround()) vel.multiply(0.8).setY(0.4);
        if (attacker.getBukkitEntity() instanceof Player && ((Player) attacker.getBukkitEntity()).getInventory().getItemInMainHand().getItemMeta() != null) {
            if (((Player) attacker.getBukkitEntity()).getInventory().getItemInMainHand().getItemMeta().hasEnchant(Enchantment.KNOCKBACK) && attacker.getBukkitEntity() instanceof Player) {
                int kbLevel = ((Player) attacker.getBukkitEntity()).getInventory().getItemInMainHand().getItemMeta().getEnchants().get(Enchantment.KNOCKBACK);
                if (kbLevel == 1) {
                    vel.multiply(1.05).setY(.4);
                } else {
                    vel.multiply(1.9).setY(.4);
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

    @Override
    public double getReach() {
        // 3 is the minecraft default, so this makes them a tad bit more powerful, but with latency it's really whatever
        return 3.125;
    }

    // Tools stuff!
    private static class BotItemEnchant {
        public Enchantment enchant;
        public int maxLevel;
        public BotItemEnchant(Enchantment enchant, int maxLevel) {
            this.enchant = enchant;
            this.maxLevel = maxLevel;
        }
    }
    private static ItemStack generateBotItem(int itemLevel, Material[] possibleItems, int enchantCount, BotItemEnchant[] possibleEnchants) {
        if (possibleItems == null || possibleItems.length == 0)
            return null;
        
        Random rand = new Random();
        int itemIndex = itemLevel;
        if (itemIndex < 0) itemIndex = 0;
        if (itemIndex > possibleItems.length) itemIndex = 0;
        ItemStack item = new ItemStack(possibleItems[itemIndex]);

        // Possibly enchant item
        if (enchantCount > 0
            && item != null && !item.getType().equals(Material.AIR)
            && possibleEnchants != null && possibleEnchants.length > 0) {
                
            List<BotItemEnchant> enchantPool = new ArrayList<BotItemEnchant>(possibleEnchants.length);
            for (BotItemEnchant element : possibleEnchants)
                enchantPool.add(element);
            if (enchantCount > enchantPool.size())
                enchantCount = enchantPool.size();
            BotItemEnchant curr = null;
            int enchantLevel;

            for (int i = 0; i < enchantCount; i++) {
                curr = enchantPool.remove(rand.nextInt(enchantPool.size()));
                enchantLevel = 1;
                if (curr.maxLevel > 1)
                    enchantLevel = rand.nextInt(1, curr.maxLevel);
                item.addEnchantment(curr.enchant, enchantLevel);
            }
        }

        ItemMeta itemMetaData = item.getItemMeta();

        // Randomize their damage (only applicable once/if it drops)
        if (itemMetaData instanceof org.bukkit.inventory.meta.Damageable) {
            org.bukkit.inventory.meta.Damageable damageable = (org.bukkit.inventory.meta.Damageable)itemMetaData;
            int maxDamage = item.getType().getMaxDurability(); // damageable.getMaxDamage(); <-- this one just doesn't work at all, by the way
            int damage = (int)Math.round(rand.nextDouble(0.5, 0.9) * maxDamage);
            damageable.setDamage(Math.min(damage, maxDamage - 1));
        }
        
        // Dye them randomly if they're leather; why not?
        if (itemMetaData != null && itemMetaData instanceof LeatherArmorMeta) {
            ((LeatherArmorMeta)itemMetaData).setColor(ColorUtils.getRandomColor(rand.nextFloat(0.75f, 0.975f), rand.nextFloat(0.8f, 1.f)));
        }

        item.setItemMeta(itemMetaData);
        return item;
    }
    private final static Material[] possibleSwords = new Material[] {
        Material.AIR,           Material.WOODEN_SWORD,  Material.STONE_SWORD,
        Material.IRON_SWORD,    Material.DIAMOND_SWORD, Material.NETHERITE_SWORD
    };
    private final static BotItemEnchant[] possibleSwordEnchants = new BotItemEnchant[] {
        new BotItemEnchant(Enchantment.SHARPNESS, 2),
        new BotItemEnchant(Enchantment.KNOCKBACK, 2),
        new BotItemEnchant(Enchantment.FIRE_ASPECT, 1),
    };
    private final static Material[] possiblePickaxes = new Material[] {
        Material.AIR,           Material.WOODEN_PICKAXE,  Material.STONE_PICKAXE,
        Material.IRON_PICKAXE,  Material.DIAMOND_PICKAXE, Material.NETHERITE_PICKAXE
    };
    private final static Material[] possibleAxes = new Material[] {
        Material.AIR,       Material.WOODEN_AXE,  Material.STONE_AXE,
        Material.IRON_AXE,  Material.DIAMOND_AXE, Material.NETHERITE_AXE
    };
    private final static Material[] possibleShovels = new Material[] {
        Material.AIR,          Material.WOODEN_SHOVEL,  Material.STONE_SHOVEL,
        Material.IRON_SHOVEL,  Material.DIAMOND_SHOVEL, Material.NETHERITE_SHOVEL
    };
    private final static Material[] possibleHoes = new Material[] {
        Material.AIR,       Material.WOODEN_HOE,  Material.STONE_HOE,
        Material.IRON_HOE,  Material.DIAMOND_HOE, Material.NETHERITE_HOE
    };
    private final static BotItemEnchant[] possibleToolEnchants = new BotItemEnchant[] {
        new BotItemEnchant(Enchantment.EFFICIENCY, 3),
    };
    private final static Material[] possibleHelmets = new Material[] {
        Material.AIR,           Material.LEATHER_HELMET, Material.CHAINMAIL_HELMET,
        Material.GOLDEN_HELMET, Material.IRON_HELMET,    Material.DIAMOND_HELMET
    };
    private final static Material[] possibleChestplates = new Material[] {
        Material.AIR,               Material.LEATHER_CHESTPLATE, Material.CHAINMAIL_CHESTPLATE,
        Material.GOLDEN_CHESTPLATE, Material.IRON_CHESTPLATE,    Material.DIAMOND_CHESTPLATE
    };
    private final static Material[] possibleLeggings = new Material[] {
        Material.AIR,             Material.LEATHER_LEGGINGS, Material.CHAINMAIL_LEGGINGS,
        Material.GOLDEN_LEGGINGS, Material.IRON_LEGGINGS,    Material.DIAMOND_LEGGINGS
    };
    private final static Material[] possibleBoots = new Material[] {
        Material.AIR,          Material.LEATHER_BOOTS, Material.CHAINMAIL_BOOTS,
        Material.GOLDEN_BOOTS, Material.IRON_BOOTS,    Material.DIAMOND_BOOTS
    };
    private final static BotItemEnchant[] possibleArmorEnchants = new BotItemEnchant[] {
        new BotItemEnchant(Enchantment.PROTECTION, 2),
        new BotItemEnchant(Enchantment.FIRE_PROTECTION, 4),
        new BotItemEnchant(Enchantment.PROJECTILE_PROTECTION, 4),
        new BotItemEnchant(Enchantment.THORNS, 2),
    };
    @Override
    public void initTools(int baseToolLevel) {
        int toolLevel = baseToolLevel;

        // Randomly decrease quality of tools but allow enchants on them
        int enchants = 0;
        Random rand = new Random();
        if (toolLevel >= 2 && rand.nextDouble() < .05) // random chance for a SECOND ENCHANT?!!?!
        {
            toolLevel -= 1;
            enchants += 1;
        }
        if (rand.nextDouble() < .3333)
        {
            // this can happen with wood, just means they stay get the enchants but without
            // the decrease in tool level. That's fine in my books
            if (toolLevel >= 2)
                toolLevel -= 1;
            enchants += 1;
        }
        if (toolLevel < 0) toolLevel = 0; // can't have tool level be negative!

        // Instantiate them
        this.sword =    generateBotItem(toolLevel, possibleSwords, enchants, possibleSwordEnchants);
        this.pickaxe =  generateBotItem(toolLevel, possiblePickaxes, enchants, possibleToolEnchants);
        this.axe =      generateBotItem(toolLevel, possibleAxes, enchants, possibleToolEnchants);
        this.shovel =   generateBotItem(toolLevel, possibleShovels, enchants, possibleToolEnchants);
        this.hoe =      generateBotItem(toolLevel, possibleHoes, enchants, possibleToolEnchants);
    }
    @Override
    public ItemStack getWeapon() {
        // Uses the sword unless the overriding oxymoronic "default item" is supplied
        if (this.defaultItem != null && this.defaultItem.getType() != Material.AIR)
            return this.defaultItem;
        return this.sword;
    }
    @Override
    public ItemStack getSword() { return this.sword; }
    @Override
    public ItemStack getPickaxe() { return this.pickaxe; }
    @Override
    public ItemStack getAxe() { return this.axe; }
    @Override
    public ItemStack getShovel() { return this.shovel; }
    @Override
    public ItemStack getHoe() { return this.hoe; }
    @Override
    public List<ItemStack> getAllTools() {
        // a sword is a tool. speaking philosophically, but also it breaks cobwebs and stuff
        return List.of(this.sword, this.pickaxe, this.axe, this.shovel, this.hoe);
    }

    // Armor stuff!
    @Override
    public void initArmor(int baseArmorLevel) {
        int armorLevel = baseArmorLevel;

        // Randomly decrease quality of tools but allow enchants on them
        int enchants = 0;
        Random rand = new Random();
        if (armorLevel >= 2 && rand.nextDouble() < .05) // random chance for a SECOND ENCHANT?!!?!
        {
            armorLevel -= 1;
            enchants += 1;
        }
        if (rand.nextDouble() < .3333)
        {
            // this can happen with leather, just means they stay get the enchants but without
            // the decrease in armor value. That's fine in my books
            if (armorLevel >= 2)
                armorLevel -= 1;
            enchants += 1;
        }
        if (armorLevel < 0) armorLevel = 0; // can't have tool level be negative!

        // Save them
        helmet =        generateBotItem(armorLevel, possibleHelmets, enchants, possibleArmorEnchants);
        chestplate =    generateBotItem(armorLevel, possibleChestplates, enchants, possibleArmorEnchants);
        leggings =      generateBotItem(armorLevel, possibleLeggings, enchants, possibleArmorEnchants);
        boots =         generateBotItem(armorLevel, possibleBoots, enchants, possibleArmorEnchants);

        // Set them
        setItem(helmet, EquipmentSlot.HEAD);
        setItem(chestplate, EquipmentSlot.CHEST);
        setItem(leggings, EquipmentSlot.LEGS);
        setItem(boots, EquipmentSlot.FEET);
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

    @Override
    public void attemptBlockPlace(Location loc, Material type, boolean down) {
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

        // if (!LegacyMats.isSolid(block.getType())) {
            block.setType(type);
            if (world != null)
                world.playSound(loc, block.getBlockSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1, 1);
        // }
    }

    @Override
    public void attemptIgniteBlock(Location loc) {
        faceLocation(loc);

        setItem(new org.bukkit.inventory.ItemStack(Material.FLINT_AND_STEEL));
        punch();

        Block block = loc.getBlock();
        World world = loc.getWorld();

        // Place down fire if the block is air and has solid ground below it
        if (!block.getType().equals(Material.FIRE) &&
            LegacyMats.AIR.contains(block.getType()) &&
            !LegacyMats.AIR.contains(loc.clone().add(0.0, -1.0, 0.0).getBlock().getType())) {
            block.setType(Material.FIRE);
            if (world != null)
                world.playSound(loc, Sound.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1, 1);
        }
        // Otherwise, try to ignite the block itself
        else {
            Location above = loc.clone().add(0.0, 1.0, 0.0);

            if (block.getType().equals(Material.TNT)) {
                block.setType(Material.AIR);
                TNTPrimed tnt = world.spawn(block.getLocation().add(0.5, 0.0, 0.5), TNTPrimed.class);
                tnt.setFuseTicks(80);
            }
            else if (LegacyMats.AIR.contains(above.getBlock().getType())) // or the block above it??
            {
                above.getBlock().setType(Material.FIRE);
                if (world != null)
                    world.playSound(above, Sound.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1, 1);
            }
        }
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
    public void setItem(ItemStack item, org.bukkit.inventory.EquipmentSlot slot) {
        EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
        setItem(item, nmsSlot);
    }

    public void setItem(org.bukkit.inventory.ItemStack item, EquipmentSlot slot) {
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
