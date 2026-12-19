package net.bonushc.tplusplus.api.agent.legacyagent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.type.Door;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Raider;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Vex;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import com.google.common.base.Optional;

import net.bonushc.tplusplus.api.BotManager;
import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.TerminatorPlusPlusAPI;
import net.bonushc.tplusplus.api.agent.Agent;
import net.bonushc.tplusplus.api.event.BotDamageByPlayerEvent;
import net.bonushc.tplusplus.api.event.BotDeathEvent;
import net.bonushc.tplusplus.api.event.BotFallDamageEvent;
import net.bonushc.tplusplus.api.event.TerminatorLocateTargetEvent;
import net.bonushc.tplusplus.api.goals.FleeGoal;
import net.bonushc.tplusplus.api.goals.Goal;
import net.bonushc.tplusplus.api.goals.Goal.EndGoal;
import net.bonushc.tplusplus.api.talking.BotChatPrompt;
import net.bonushc.tplusplus.api.talking.BotChatPrompt.BotChatMessageTopic;
import net.bonushc.tplusplus.api.utils.BotUtils;
import net.bonushc.tplusplus.api.utils.MathUtils;
import net.bonushc.tplusplus.api.utils.PlayerUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils;

// Yes, this code is very unoptimized, I know.
public class LegacyAgent extends Agent {

    private static final Pattern NAME_PATTERN = Pattern.compile("[^A-Za-z]+");
    public final Set<Terminator> noFace = new HashSet<>();
    public final Set<LivingEntity> noJump = new HashSet<>();
    public final Set<Terminator> slow = new HashSet<>();
    private final LegacyBlockCheck blockCheck;
    private final Map<LivingEntity, BukkitRunnable> miningAnim = new HashMap<>();
    private final Set<Boat> boats = new HashSet<>();
    private static final int SAVE_LOCATION_DELAY = 17;
    private static final int SCARED_CHECK_DELAY = 13;
    private static final int PUSH_BOTS_DELAY = 5;
    private static final int TRY_PEARL_DELAY = 15;
    // previous position list
    private final Map<LivingEntity, Location> btList = new HashMap<>();
    // if the bots are in the same position they were last saveLocation() check, every second or two
    private final Map<LivingEntity, Boolean> btCheck = new HashMap<>();
    private final Map<LivingEntity, Location> towerList = new HashMap<>();
    private final Map<Block, Short> crackList = new HashMap<>();
    private final Map<BukkitRunnable, Integer> mining = new HashMap<>();
    public boolean offsets = true;
    private List<LivingEntity> botsInPlayerList;
    private EnumTargetGoal targetType;

    public static final Set<EntityType> CUSTOM_MOB_LIST = new HashSet<>();
    public static CustomListMode customListMode = CustomListMode.CUSTOM;

    public LegacyAgent(BotManager manager, Plugin plugin) {
        super(manager, plugin);

        this.targetType = EnumTargetGoal.NEAREST_VULNERABLE_PLAYER;
        this.blockCheck = new LegacyBlockCheck(this, plugin);
    }

    private static boolean checkSideBreak(Material type) {
        return !LegacyMats.BREAK.contains(type);// && !LegacyMats.LEAVES.contains(type);
    }
    
    @Override
    public boolean isTowering(LivingEntity entity) {
        return towerList.containsKey(entity);
    }

    @Override
    protected void tick() {
        botsInPlayerList = manager.fetch().stream().filter(t -> t.isInPlayerList()).map(b -> b.getBukkitEntity()).toList();
        manager.forEachBot(this::tickBot);
        manager.tickDeathGloats();
    }

    private void saveLocation(Terminator bot) {
        if (bot == null || !bot.isBotAlive()) {
            return;
        }

        final LivingEntity botEntity = bot.getBukkitEntity();

        Location prev = null;
        if (btList.containsKey(botEntity)) {
            prev = btList.get(botEntity);
        }

        Location loc = botEntity.getLocation();

        if (prev != null) {
            if (loc.getBlockX() == prev.getBlockX() && loc.getBlockZ() == prev.getBlockZ()) {
                btCheck.put(botEntity, true);
            } else {
                btCheck.put(botEntity, false);
            }
        }

        btList.put(botEntity, loc);
    }

    private void tickBot(Terminator bot) {
        if (!bot.isBotAlive()) {
            return;
        }

        // Occasionally save the current location to detect if it's actually moving
        if (bot.tickDelay(SAVE_LOCATION_DELAY)) {
            saveLocation(bot);
        }

        // Get some basic info to work off of (pt. 1)
        Location botLoc = bot.getLocation();

        // Push away other bots (for some reason it doesn't do this normally...
        //  even though it does for every other entity in the game)
        if (bot.tickDelay(PUSH_BOTS_DELAY))
        {
            // en masse, the effective delay is about half of this, because each bot separately pushes on the other
            Location otherLoc;
            Vector delta;
            double t;
            Entity botEntity = bot.getBukkitEntity();
            double width = botEntity.getWidth();
            for (var other : botLoc.getWorld().getNearbyEntities(bot.getBotBoundingBox(),
                (e) -> {
                    if (e == botEntity || !e.getType().equals(EntityType.PLAYER) || !(e instanceof Player p))
                        return false;
                    if (p.getGameMode().equals(GameMode.SPECTATOR))
                        return false;
                    return PlayerUtils.isBot(p); // this is the hackiest hack in the world. but it works!
                }))
            {
                otherLoc = other.getLocation();
                delta = new Vector( // vector to other
                    otherLoc.getX() - botLoc.getX(),
                    0.0,
                    otherLoc.getZ() - botLoc.getZ());
                if (delta.getX() == 0.0 && delta.getZ() == 0.0)
                    delta.setX(0.01);
                t = Math.min(Math.abs(delta.getX()), Math.abs(delta.getZ()));
                t = MathUtils.remap(t, 0.0, width, 0.16, 0.0825);
                delta.normalize().multiply(t);
                bot.setVelocity(bot.getVelocity().subtract(delta));
                other.setVelocity(other.getVelocity().add(delta));
            }
        }

        // FEAR CHECK
        // Occasionally interrupt what it's doing and run away from some imminent hazards
        // (this means explosives)
        // (TNT minecarts could be abused because of their usual lack of ticking)
        if (bot.tickDelay(SCARED_CHECK_DELAY)) {
            int minScaredTicks = Integer.MAX_VALUE;
            int currScaredTicks;
            UUID spookiestEntity = null;

            for (Entity entity : botLoc.getWorld().getNearbyEntities(
                bot.getBotBoundingBox().expand(bot.getScaredDistance()),
                e -> {
                    var type = e.getType();
                    return type.equals(EntityType.TNT) ||
                        (type.equals(EntityType.CREEPER) && ((Creeper)e).getFuseTicks() > 0);
                })) {
                // If it found something to be scared of! find out how long it should be scared for
                if (entity.getType().equals(EntityType.TNT))
                    currScaredTicks = ((TNTPrimed)entity).getFuseTicks();
                else // creeper ticks are inverted because they're always an entity or something idk
                {
                    Creeper c = (Creeper)entity;
                    currScaredTicks = c.getMaxFuseTicks() - c.getFuseTicks();
                    // ^ this technically might be an off-by-one, but idk how to check
                    // and also it doesn't matter whatsoever
                }

                if (currScaredTicks < minScaredTicks) {
                    minScaredTicks = currScaredTicks;
                    spookiestEntity = entity.getUniqueId();
                }
            }

            if (spookiestEntity != null) {
                if (!(bot.getGoal() instanceof FleeGoal))
                    bot.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.Scared, spookiestEntity), 0.0);
                // clamp the ticks just in case someone puts down a 10-hour fuse TNT or something...
                minScaredTicks = Math.max(Math.min(minScaredTicks + 7, 120), 15);
                bot.setGoal(new FleeGoal(minScaredTicks, spookiestEntity, false, 11.0));
            }
        }

        // Get some basic info to work off of (pt. 2)
        Goal goal = bot.getGoal();

        // Get info about the goal
        LivingEntity livingTarget = null;
        Location targetLoc = null;
        Location actualUneditedTargetLoc = null;
        if (goal != null) {
            if (goal.getOverridingUUID() != null) {
                var entity = Bukkit.getEntity(goal.getOverridingUUID());
                if (entity != null) {
                    if (entity instanceof LivingEntity le)
                        livingTarget = le;
                    actualUneditedTargetLoc = entity.getLocation();
                }
            }
            else if (goal.getTargetType() != null) {
                livingTarget = locateTarget(bot, botLoc, goal.getTargetType());
                if (livingTarget != null)
                actualUneditedTargetLoc = livingTarget.getLocation().clone();
            }
            else { // otherwise, target location set manually
                livingTarget = null;
                actualUneditedTargetLoc = goal.getLocation();
                if (actualUneditedTargetLoc != null)
                    // just in case the goal was recklessly sending us an object already in use
                    actualUneditedTargetLoc = actualUneditedTargetLoc.clone();
            }
            if (actualUneditedTargetLoc != null)
                targetLoc = actualUneditedTargetLoc.clone();
        }

        // ~~~~~~~~ Various checks & placing blocks ~~~~~~~~
        blockCheck.tryPreMLG(bot, botLoc);

        // Fucks off if it doesn't have a target or is bored
        Entity lastTickTarget = bot.getLastTickTarget() == null ? null : Bukkit.getEntity(bot.getLastTickTarget());
        bot.setLastTickTarget(livingTarget == null ? null : livingTarget.getUniqueId());
        boolean indirectKillLast = lastTickTarget != null && lastTickTarget.isDead();
        boolean indirectKillNow = livingTarget != null && livingTarget.isDead();
        if (goal == null || actualUneditedTargetLoc == null || !WorldUtils.inSameDimension(actualUneditedTargetLoc, botLoc)
            || targetLoc == null || bot.getBoredomDelay() == 0 || indirectKillLast || indirectKillNow)
        {
            // Sends a gloating message if the entity it was chasing was killed indirectly
            if (indirectKillNow)
                bot.trySendKillTargetChatMessage(livingTarget, false);
            else if (indirectKillLast)
                bot.trySendKillTargetChatMessage(lastTickTarget, false);
            else if (bot.getBoredomDelay() == 0)
                bot.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.Boredom), 0.933);
            // reset goal if it needs to, except if it's indefinite
            if (bot.getBoredomDelay() != -1 || goal == null)
                bot.selfSetNewGoal();
            stopMining(bot);
            bot.trySetDebugTargetPosVisibility(false);
            bot.trackNewTickLocation(bot.getLocation());
            return;
        }

        // Invert the target location if it's going away from it
        // (there isn't really a better way to do this without changing a TON of different code)
        Location baseTargetLoc = targetLoc.clone();
        boolean runningAway = !goal.isGoingTowards();
        if (runningAway) {
            // get vector from bot pos to "target"
            Vector toTarget = targetLoc.toVector().subtract(botLoc.toVector());
            // Also default to +X direction if it's the zero vector
            // (only really a problem when running away, even though the chances are infinitesimal basically)
            if (toTarget.getX() == 0.0 && toTarget.getZ() == 0) {
                toTarget.setX(-0.1);
            }
            // then subtract that from bot pos to get the target position fully reflected across
            // (also multiply it by a bit so it's a constant distance away, in case that'd be a problem)
            targetLoc = botLoc.clone().subtract(toTarget.normalize().multiply(40.0));
        }
        Location facingLoc = targetLoc.clone();

        // Maybe use a pearl to get closer to the target
        if (bot.tickDelay(TRY_PEARL_DELAY) && !bot.areHandsOccupied())
            bot.attemptPearlTo(targetLoc.clone().add(0.0, bot.getBukkitEntity().getEyeHeight(), 0.0));

        // Also modify the target Y value so it prioritizes going horizontally before vertically
        // (we don't like when it just digs down and tunnels to the target)
        // ((again, there isn't a less-scuffed way to do this really))
        double horizDist = new Vector(botLoc.getX(), 0.0, botLoc.getZ()).distance(new Vector(targetLoc.getX(), 0.0, targetLoc.getZ()));
        targetLoc.setY(botLoc.getY() + bot.transformMoveY(targetLoc.getY() - botLoc.getY(), horizDist));

        // Getting more preliminary info
        LivingEntity botPlayer = bot.getBukkitEntity();
        Location targetOffset = targetLoc.clone();
        {
            // Get direction of offset
            Vector toBot = botPlayer.getLocation().toVector()
                .subtract(targetOffset.toVector()).setY(0.0);
            if (toBot.getX() == 0.0 && toBot.getZ() == 0.0)
                toBot = new Vector(1.0, 0.0, 0.0);
            else
                toBot.normalize();

            // Calculate the offset radius to use
            double offset = goal.getOffsetRadius();
            // if it's going after an entity, change distance based off of entity's size
            if (livingTarget != null)
                offset += Math.min(1.2, livingTarget.getWidth() * 0.5);

            // Calculate the actual offset (adjective) position
            targetOffset.add(toBot.multiply(offset));
        }

        // Everything after this can override it, but just as a default: look where you're going please
        if (bot.tickDelay(random.nextInt(2, 5)))
            bot.faceLocation(facingLoc);
        // Also do some debug stuff if it can
        bot.tryUpdateDebugTargetPos(targetOffset);
        bot.trySetDebugTargetPosVisibility(true);

        blockCheck.clutch(bot, targetLoc);

        fallDamageCheck(bot);

        // ~~~~~~~~ Movement, in air, water, or land ~~~~~~~~
        this.checkAllDirectionsAndMove(bot, botLoc, botPlayer, targetLoc, targetOffset, runningAway);

        // Location is probably (hopefully) different after the movement calls, so update it
        botLoc = bot.getLocation();
        boolean handsOccupied = bot.areHandsOccupied();

        // ~~~~~~~~ Tries to complete goal if it can ~~~~~~~~
        boolean completedGoal = false;
        int excitementTicks = 0; // extra ticks to stave off boredom. If it's getting real close to its goal
        switch (goal.getEndGoal()) {
            case EndGoal.Burn:
                if (handsOccupied)
                    break;
                Location burnBlockLoc = new Location(
                    actualUneditedTargetLoc.getWorld(),
                    actualUneditedTargetLoc.blockX(),
                    actualUneditedTargetLoc.blockY(),
                    actualUneditedTargetLoc.blockZ());
                Material blockType = burnBlockLoc.getBlock().getType();
                // If it's trying to ignite an entity, and it's already done that (or it fails the random delay check),
                // then try to attack it instead! (aka fall through to case below it)
                if (livingTarget == null || (!LegacyEnts.FIRE_PROOF.contains(livingTarget.getType())
                    && livingTarget.getFireTicks() <= 0 && bot.tickDelay(5)
                    && !LegacyMats.WATER.contains(blockType) && !blockType.equals(Material.LAVA))) {

                    if (!miningAnim.containsKey(botPlayer) && (goal.getBooleanData() || bot.calcCanPlaceBlock())) {
                        Location blockCenter = burnBlockLoc.clone().add(0.5, 0.5, 0.5);
                        Location botEyePos = bot.getBukkitEntity().getEyeLocation();
                        double distanceFromBlock = WorldUtils.realDistance(botEyePos, blockCenter);
                        if (distanceFromBlock <= bot.getReach()) {
                            // Also check if you have eyeline to the block itself, meaning to the air right up until the block itself
                            if (LegacyUtils.checkFreeSpace(botEyePos, blockCenter,
                                blockCenter.getBlockX(), blockCenter.getBlockY(),blockCenter.getBlockZ()))
                            {
                                // static target (single location)
                                if (goal.getBooleanData()) {
                                    // These special goal blocks are always placed. No check here
                                    bot.attemptIgniteBlock(blockCenter, false);
                                    completedGoal = true;
                                }
                                // dynamic target (attacking entity)
                                else {
                                    boolean lavaBucket = Math.random() < bot.getPyromaniacLavaBucketChance()
                                        && distanceFromBlock >= 0.85;
                                    // Chance to use a lava bucket instead if it's lucky and not too far away
                                    if (lavaBucket)
                                    {
                                        bot.attemptPlaceLiquid(false, blockCenter, false, true);
                                    }
                                    else
                                        bot.attemptIgniteBlock(blockCenter, false); // see comment above
                                    excitementTicks = Math.clamp(150 - bot.getBoredomDelay(), 0, 70);

                                    // Also set attack delay because we don't want it like spamming you with an axe right after this
                                    bot.setAttackDelay(lavaBucket ? 8.0 : 3.0, 0.875);
                                }
                            }
                        }
                    }
                    break;
                }
            case EndGoal.Attack:
                if (handsOccupied || bot.getAttackTicks() != 0)
                    break;
                // if no target is set, I really don't know what to do about that.
                if (livingTarget != null && !miningAnim.containsKey(botPlayer)) {
                    // Possibly try to do an alternate attack
                    var altAttack = bot.getAltAttackFunc();
                    boolean didAltAttack = altAttack != null && altAttack.attemptAltAttack(livingTarget);
                    // Otherwise just attack normally
                    if (!didAltAttack) {
                        Location botEyeLoc = botPlayer.getEyeLocation();
                        Location targetEyeLoc = livingTarget == null ? actualUneditedTargetLoc.clone() : livingTarget.getEyeLocation();
                        double distFromTarget = WorldUtils.realDistance(botEyeLoc, targetEyeLoc);

                        // Possibly send a chat message if it's near the target but not quite close enough to attack
                        if (distFromTarget > 4.0 && distFromTarget < 25.0 && bot.tickDelay(140)) {
                            bot.trySendChatMessage(new BotChatPrompt(
                                livingTarget instanceof Player ? BotChatMessageTopic.NearbyPlayer : BotChatMessageTopic.NearbyNonPlayer
                                , livingTarget), 0.725);
                        }

                        if (distFromTarget < 2.75 * bot.getReach() &&
                            (LegacyUtils.checkFreeSpace(botEyeLoc, targetEyeLoc) || //bot.calcLineOfSight(livingTarget)
                            LegacyUtils.checkFreeSpace(botEyeLoc, actualUneditedTargetLoc))) {
                            if (attack(bot, livingTarget, botLoc)) {
                                // add a little excitement if it's getting too bored and it actually hit something
                                excitementTicks = Math.clamp(140 - bot.getBoredomDelay(), 0, 50);
                            }
                        }
                    }
                }
                break;
            case EndGoal.Place:
                if (handsOccupied)
                    break;
                if (!miningAnim.containsKey(botPlayer)) {
                    Location blockCenter = new Location(
                        actualUneditedTargetLoc.getWorld(),
                        actualUneditedTargetLoc.blockX() + 0.5,
                        actualUneditedTargetLoc.blockY() + 0.5,
                        actualUneditedTargetLoc.blockZ() + 0.5);
                    if (WorldUtils.realDistance(botLoc, blockCenter) <= bot.getReach()
                        && LegacyUtils.checkFreeSpace(botLoc, blockCenter)) {
                        // These special goal blocks are always placed. No check here
                        if (bot.attemptPlaceBlock(blockCenter, goal.getBlockData(), false)) {
                            // maybe put some items in there if it's a chest-like block. we're having fun here.
                            if (random.nextDouble() < Terminator.POPULATE_PLACED_CONTAINER_CHANCE) {
                                // Check if any players within short distance
                                // (nappy says it's "unrealistic" for the bots to put things in chests
                                //  real fast when the player is right next to them. WHATEVER!)
                                boolean alone = true;
                                for (var p : botLoc.getWorld()
                                    .getNearbyPlayers(blockCenter, Terminator.POPULATE_PLACED_CONTAINER_DIST))
                                {
                                    if (p != null
                                        && !PlayerUtils.isBot(p)
                                        && !PlayerUtils.isInvincible(p.getGameMode()))
                                    {
                                        alone = false;
                                        break;
                                    }
                                }
                                if (alone)
                                    bot.attemptPutFlavorItemsInBlockInv(blockCenter.getBlock(),
                                        random.nextInt(1, 6), false);
                            }
                            Block b = blockCenter.getBlock();
                            // Randomly rotate it if it can be
                            if (b.getBlockData() instanceof Directional directional) {
                                var faces = directional.getFaces();
                                BlockFace[] faceArr = new BlockFace[faces.size()];
                                faces.toArray(faceArr);
                                if (faceArr.length > 0) {
                                    directional.setFacing(faceArr[
                                        MathUtils.clamp(
                                            (int)(Math.random() * faceArr.length),
                                            0, faceArr.length)]);
                                    b.setBlockData(directional);
                                }
                            }
                            completedGoal = true;
                        }
                    }
                }
                break;
            case EndGoal.Move:
                // Goal completed if it got to the location
                if (goal.isGoingTowards())
                    completedGoal = WorldUtils.realDistance(targetOffset, botLoc) <= 1.5;
                // If it's running away, and it's far enough away, then good enough
                else {
                    completedGoal = WorldUtils.realDistance(baseTargetLoc, botLoc) >= goal.getDoubleData();
                }
                break;
            case EndGoal.None:
                // nothing to do really
                break;
        }
        // Just clear the goal if it's over with
        if (completedGoal) {
            Goal nextGoal = goal.generateCompletionGoal();
            bot.setGoal(nextGoal); // this is null if it's not specified, so that's fine
        }
        else
            bot.setBoredomDelay(bot.getBoredomDelay() + excitementTicks);

        // track new position (this is used later (or earlier?) for checking if it gets stuck on something)
        bot.trackNewTickLocation(bot.getLocation());
    }

    // Have to split this up because of the way it uses return statements
    // and there's no arbitrary goto's in Java! Grrrrrr.....
    private void checkAllDirectionsAndMove(Terminator bot, Location botLoc, LivingEntity botPlayer, Location targetLoc, Location targetOffset, boolean runningAway)
    {
        boolean waterGround = (LegacyMats.WATER.contains(botLoc.clone().add(0, -0.1, 0).getBlock().getType())
                && !LegacyMats.AIR.contains(botLoc.clone().add(0, -0.6, 0).getBlock().getType()));
        boolean waterBobbing = (LegacyMats.AIR.contains(botLoc.clone().add(0, 0.25, 0).getBlock().getType())
                && LegacyMats.WATER.contains(botLoc.clone().add(0, -0.25, 0).getBlock().getType()));
        boolean submerged = LegacyMats.WATER.contains(botLoc.getBlock().getType())
            && LegacyMats.WATER.contains(botLoc.getBlock().getRelative(BlockFace.UP).getType());

        // Calculate factor for trying to get unstuck
        // (there's a problem where it won't realize it's on the corner of a block and therefore won't
        // mine it and will just keep running into it. This is to avoid that if it sees it's been lackin')
        double stuckCorrection =
            Math.toRadians(1.0 - Math.clamp(
                (bot.getCurrentCumulativeSpeed(9) - 0.005) / 0.05,
            0, 1) * 45.0);
        stuckCorrection = Math.sin(Math.PI * 2.0 * (bot.tickOffset(23) / 23.0)) * stuckCorrection;

        byte sideResult = 1;

        boolean wasPillaringLastTick = towerList.containsKey(botPlayer);
        if (wasPillaringLastTick) {
            if (botLoc.getBlockY() > targetLoc.getBlockY()) {
                towerList.remove(botPlayer);
                resetHand(bot, botPlayer);
            }
        }

        Block block1 = botPlayer.getEyeLocation().getBlock();
        Block block2 = botLoc.getBlock().getRelative(BlockFace.UP);
        if (block1.equals(block2))
            block2 = null;

        // Do some checks for if the bot is staying still/needs to move up or down
        boolean withinTargetXZ = false, sameXZ = false;

        // Checks if it's in the same block it was about a second ago
        if (btCheck.containsKey(botPlayer)) sameXZ = btCheck.get(botPlayer);

        // Check if it's around the same Y axis as the target
        if (Math.abs(botLoc.getBlockX() - targetOffset.getBlockX()) <= 3 &&
                Math.abs(botLoc.getBlockZ() - targetOffset.getBlockZ()) <= 3) {
            withinTargetXZ = true;
        }

        boolean bothXZ = withinTargetXZ || sameXZ; // checkSide() has to do with bothXZ? why?

        // Does most of the checks which include mining only if it's on the ground or some equivalent
        boolean isSturdy = waterGround || bot.isBotOnGround() || onBoat(botPlayer);

        boolean handsOccupied = bot.areHandsOccupied();
        boolean blocked = false;

        // Block clutches and blocks up fire/lava, and deals with other hazards
        if (!handsOccupied)
            miscellaneousChecks(bot, targetLoc);

        // Possibly breaks blocks above itself/in front of its face, and maybe pillars upwards
        // this has to be outside the normal "sturdy ground" checks because the pillaring does have to be done in the air
        // (the first check here used to be bothXZ, but I don't think it should be like that? POSSIBLE REMOVE???????????)
        if (!handsOccupied && withinTargetXZ && checkUp(bot, targetLoc, botPlayer, sameXZ, isSturdy, submerged, waterBobbing, wasPillaringLastTick)) {
            //System.out.println("- exited at checkUp()");
            blocked = true;
        }

        boolean moved = false;
        boolean inWater = bot.getBukkitEntity().isInWaterOrBubbleColumn();
        if (!blocked && (isSturdy || inWater)) {
            // Checks surroundings and breaks blocks or otherwise reacts
            if (!handsOccupied &&
                (checkAt(bot, block1, botPlayer) ||
                (block2 != null && checkAt(bot, block2, botPlayer))))
            {
                //System.out.println("- exited at checkAt()");
                blocked = true;
            }
            else if (!handsOccupied && checkFenceAndGates(bot, botLoc.getBlock(), botPlayer)) {
                //System.out.println("- exited at checkFenceAndGates()");
                blocked = true;
            }
            else if (!handsOccupied && checkObstacles(bot, botLoc.getBlock(), botPlayer)) {
                //System.out.println("- exited at checkObstacles()");
                blocked = true;
            }
            // Possibly mine down if we're above the target and somewhat close?
            else if (!handsOccupied && checkDown(bot, botPlayer, targetLoc, bothXZ)) {
                //System.out.println("- exited at checkDown()");
                blocked = true;
            }
            else if (!handsOccupied && sameXZ) sideResult = checkSide(bot, targetLoc, botPlayer);

            if (!blocked && !inWater) {
                switch (sideResult) {
                    case 1:
                        if (!handsOccupied) resetHand(bot, botPlayer);
                        if (!waterGround) {
                            moved = true;
                            move(bot, botPlayer, botLoc, targetOffset, stuckCorrection, runningAway);
                        }
                        break; // this used to be a return. but it didn't have to be!
                    case 2:
                        if (!waterGround) {
                            moved = true;
                            move(bot, botPlayer, botLoc, targetOffset, stuckCorrection, runningAway);
                        }
                        break;
                }
            }
        }
        if (!moved && inWater) {
            // "anim" is a check for if it's actually swimming or just wading in water
            // (or otherwise walking on the ground while submerged)
            swim(bot, targetOffset, botPlayer, targetLoc, stuckCorrection, runningAway);
            // used to only do swimming animation when: LegacyMats.WATER.contains(botLoc.clone().add(0, -1, 0).getBlock().getType())
        }
    }

    private void move(Terminator bot, LivingEntity botPlayer, Location botLoc, Location targetOffset, double stuckCorrection, boolean runningAway) {
        Vector position = botLoc.toVector();
        Vector vel = targetOffset.toVector().subtract(position);
        vel.setY(0.0);
        vel.normalize();

        // if (bot.tickDelay(5)) bot.faceLocation(targetLoc); // fuc* you.
        if (!bot.isBotOnGround()) return; // calling this a second time later on

        bot.stand(); // eventually create a memory system so packets do not have to be sent every tick
        // ^.^ ok I did that ^^^

        try {
            vel.add(bot.getVelocity());
        } catch (IllegalArgumentException e) {
            if (MathUtils.isNotFinite(vel)) {
                MathUtils.clean(vel);
            }
        }

        if (vel.length() > 1) vel.normalize();

        double effectiveDist = runningAway ? 10.0 : WorldUtils.realDistance(botLoc, targetOffset);

        // Account for bot's speed factor & rubber banding
        vel.multiply(bot.getSpeedFactor(effectiveDist, false) * 0.39);

        // // Reverse if it's running away  (done in a different way now)
        // if (!towards)
        //     vel.multiply(-1.0);

        if (slow.contains(bot)) {
            // Slow bots can't jump? idk what that's about
            vel.setY(0).multiply(0.5);
        }
        // Jumping (it always tries to do this when on the ground)
        else if (!noJump.contains(botPlayer) && bot.calcCanJump(effectiveDist)) {
            // (previous value was 0.4, though that's too small usually)
            vel.setY(bot.getJumpSpeed());
            bot.setJumpDelay();
        }

        // Stuck correction!
        vel.rotateAroundAxis(new Vector(0, 1, 0), stuckCorrection);

        // ????? idk what this was doing here. I just removed it
        // vel.setY(vel.getY() - Math.random() * 0.05);

        bot.setVelButOnlyIfOnGround(vel);
    }

    private void fallDamageCheck(Terminator bot) {
        if (bot.isFalling()) {
            bot.look(BlockFace.DOWN);

            Material itemType;

            if (bot.getDimension().equals(World.Environment.NETHER)) {
                itemType = Material.TWISTING_VINES;
            } else {
                itemType = Material.WATER_BUCKET;
            }

            bot.setItem(new ItemStack(itemType));
        }
    }

    @Override
    public void onBotDeath(BotDeathEvent event) {
        if (!drops) {
            event.getDrops().clear();
        }
    }

    @Override
    public void onPlayerDamage(BotDamageByPlayerEvent event) {
        Terminator bot = event.getBot();
        Location loc = bot.getLocation();
        Player player = event.getPlayer();

        double dot = loc.toVector().subtract(player.getLocation().toVector()).normalize().dot(loc.getDirection());

        if (bot.isBotBlocking() && dot >= -0.1) {
            player.getWorld().playSound(bot.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1, 1);
            event.setCancelled(true);
        }
    }

    @Override
    public void onFallDamage(BotFallDamageEvent event) {
        // Attempts to water bucket clutch
        Terminator bot = event.getBot();

        if (!bot.calcCanFallClutch()) return;

        World world = bot.getBukkitEntity().getWorld();

        bot.look(BlockFace.DOWN);

        Material itemType;
        Material placeType;
        Sound sound;
        Location groundLoc = null;
        boolean nether = bot.getDimension().equals(World.Environment.NETHER);
        double yPos = bot.getBukkitEntity().getLocation().getY();

        if (nether) {
            itemType = Material.TWISTING_VINES;
            sound = Sound.BLOCK_WEEPING_VINES_PLACE;
            placeType = itemType;

            for (Block block : event.getStandingOn()) {
                if (LegacyMats.canPlaceTwistingVines(block)) {
                    groundLoc = block.getLocation();
                    break;
                }
            }
        } else {
            itemType = Material.WATER_BUCKET;
            sound = Sound.ITEM_BUCKET_EMPTY;
            placeType = Material.WATER;

            for (Block block : event.getStandingOn()) {
                if (LegacyMats.canPlaceWater(block, Optional.of(yPos))) {
                    groundLoc = block.getLocation();
                    break;
                }
            }
        }

        if (groundLoc == null) return;

        Location loc = !LegacyMats.shouldReplace(groundLoc.getBlock(), yPos, nether) ? groundLoc.add(0, 1, 0) : groundLoc;
        boolean waterloggable = !nether && loc.getBlock().getBlockData() instanceof Waterlogged;
        boolean waterlogged = waterloggable && ((Waterlogged)loc.getBlock().getBlockData()).isWaterlogged();

        event.setCancelled(true);

        if (!loc.getBlock().getType().equals(placeType) &&
            !LegacyMats.UNBREAKABLE.contains(loc.getBlock().getType()) &&
            !waterlogged)
        {
            bot.punch();
            if (waterloggable) {
                Waterlogged data = (Waterlogged)loc.getBlock().getBlockData();
                data.setWaterlogged(true);
                loc.getBlock().setBlockData(data);
            } else
                loc.getBlock().setType(placeType);
            world.playSound(loc, sound, 1, 1);

            // Make sure to set the delay
            bot.setFallClutchDelay();

            // Send a message about it maybe
            bot.trySendChatMessage(new BotChatPrompt(BotChatMessageTopic.Clutch), 0.615);

            if (itemType == Material.WATER_BUCKET) {
                bot.setItem(new ItemStack(Material.BUCKET));

                scheduler.runTaskLater(plugin, () -> {
                    Block block = loc.getBlock();

                    boolean waterloggedNow = !nether && block.getBlockData() instanceof Waterlogged
                        && ((Waterlogged)block.getBlockData()).isWaterlogged();
                    if (block.getType() == Material.WATER || waterloggedNow) {
                        bot.look(BlockFace.DOWN);
                        bot.setItem(new ItemStack(Material.WATER_BUCKET));
                        world.playSound(loc, Sound.ITEM_BUCKET_FILL, 1, 1);
                        if (waterloggedNow) {
                            Waterlogged data = (Waterlogged)loc.getBlock().getBlockData();
                            data.setWaterlogged(false);
                            loc.getBlock().setBlockData(data);
                        } else
                            block.setType(Material.AIR);
                    }
                }, 5);
            }
        }
    }

    private void swim(Terminator bot, Location targetLocOffset, LivingEntity playerNPC, Location targetLoc, double stuckCorrection, boolean runningAway)
    {
        // why is this check here? were they planning on putting pig bots in here???
        // (ok we don't need to be that obstinate, it's useful notation. I say only after overusing the operator myself.)
        if (playerNPC instanceof Player p)
            p.setSneaking(false);

        Location botPos = bot.getLocation();
        Vector vector = targetLocOffset.toVector().subtract(botPos.toVector());
        double effectiveDist = runningAway ? 10.0 : WorldUtils.realDistance(targetLocOffset, botPos);
        double swimSpeedFactor = bot.getSpeedFactor(effectiveDist, true);

        // NEVER swim down if it's above you
        if (botPos.getBlockY() < targetLoc.getBlockY()) {
            vector.setY(0);
        }

        vector.normalize().multiply(0.05);
        vector.multiply(swimSpeedFactor);
        vector.setY(vector.getY() * 1.2);

        // It can now mine while in the water, so don't do this!
        // if (miningAnim.containsKey(playerNPC)) {
        //     BukkitRunnable task = miningAnim.get(playerNPC);
        //     if (task != null) {
        //         task.cancel();
        //         miningAnim.remove(playerNPC);
        //     }
        // }

        if (!bot.getBukkitEntity().isOnGround()) {
            bot.swim();
        } else {
            // If it's walking while submerged, don't swim vertically
            // and just walk slowly
            vector.setY(0);
            vector.multiply(0.7);
        }

        // stuck correction!
        vector.rotateAroundAxis(new Vector(0, 1, 0), stuckCorrection);

        // // (done in a different way now)
        // if (!towards)
        //     vector.multiply(-1.0);

        // Retain original velocity (BUT NOT ANY POSITIVE VERTICAL PART IF IT'S SWIMMING DOWN,
        //  because swimming entities automatically float without AI and stuff I think?)
        Vector origVel = bot.getVelocity();
        if (vector.getY() < 0) {
            if (origVel.getY() > 0) {
                origVel.setY(0f);
                vector.setY(vector.getY() * 3.0f);
            }
            else
                vector.setY(vector.getY() * 2.6f);
        }
        vector.add(origVel);
        // clamp swimming down speed          (wtf is this equation?)
        double maxSwimSpeed = -0.3 * Math.min((1.0 - swimSpeedFactor) * 0.3 + 1.0, 0.85);
        if (vector.getY() <= maxSwimSpeed)
            vector.setY(maxSwimSpeed);

        // bot.faceLocation(targetLoc); // RAAAAAAGGGH! YOU DON'T NEED THIS LINE EVERYWHERE ALL THE TIME!!!
        // bot.addVelocity(vector);
        bot.setVelocity(vector);
    }

    private void tryCenterOnBlock(Terminator bot, LivingEntity botPlayer, Location targetLoc, boolean alsoJump) {
        // Gets the center of the XZ it will pillar up in
        Location locBlock = botPlayer.getLocation();
        locBlock.setX(locBlock.getBlockX() + 0.5);
        locBlock.setZ(locBlock.getBlockZ() + 0.5);

        // Gets velocity to center itself on that block
        Vector vector = locBlock.toVector().subtract(botPlayer.getLocation().toVector()).setY(0f);
        if (vector.length() > 1) vector = vector.normalize();
        double distFromTarget = targetLoc == null ? 6.5 : WorldUtils.realDistance(botPlayer.getLocation(), targetLoc);
        vector.multiply(bot.getSpeedFactor(distFromTarget, false) * 0.175);

        // Adds it to the original vel and clamps it
        Vector move = bot.getVelocity().add(vector);
        double moveSpeed = bot.getMaxAtypicalMovementSpeed();
        if (move.length() > moveSpeed) // you telling me there's no clampLength function!?!!?
            move = move.normalize().multiply(moveSpeed);

        // Maybe jump also!
        if (alsoJump && !noJump.contains(botPlayer) && bot.calcCanJump(distFromTarget)) {
            move.setY(bot.getJumpSpeed());
            bot.setJumpDelay();
        }

        bot.setVelocity(move);
    }

    private void stopMining(Terminator bot) {
        LivingEntity playerNPC = bot.getBukkitEntity();
        if (miningAnim.containsKey(playerNPC)) {
            BukkitRunnable task = miningAnim.get(playerNPC);
            if (task != null) {
                task.cancel();
                miningAnim.remove(playerNPC);
            }
        }
    }

    private byte checkSide(Terminator npc, Location targetLoc, LivingEntity playerNPC) {  // make it so they don't jump when checking side
        Location a = playerNPC.getEyeLocation();
        Location b = targetLoc.add(0, 1, 0);

        if (WorldUtils.realDistance(npc.getLocation(), targetLoc) < 2.9 && LegacyUtils.checkFreeSpace(a, b)) {
            resetHand(npc, playerNPC);
            return 1;
        }

        LegacyLevel level = checkNearby(targetLoc, npc);

        if (level == null) {
            resetHand(npc, playerNPC);
            return 1;
        } else if (level.isSide() || level == LegacyLevel.BELOW || level == LegacyLevel.ABOVE) {
            return 0;
        } else {
            return 2;
        }
    }

    private LegacyLevel checkNearby(Location targetLoc, Terminator npc) {
        LivingEntity player = npc.getBukkitEntity();

        // npc.faceLocation(targetLoc);
        // ^ why is this exact line repeated in like every function????

        BlockFace dir = player.getFacing();
        LegacyLevel level = null;
        Block get = null;

        BoundingBox box = player.getBoundingBox();
        double[] xVals = new double[]{
                box.getMinX(),
                box.getMaxX() - 0.01
        };

        double[] zVals = new double[]{
                box.getMinZ(),
                box.getMaxZ() - 0.01
        };
        List<Location> locStanding = new ArrayList<>();
        for (double x : xVals) {
            for (double z : zVals) {
                Location loc = new Location(player.getWorld(), Math.floor(x), npc.getLocation().getBlockY(), Math.floor(z));
                if (!locStanding.contains(loc))
                    locStanding.add(loc);
            }
        }
        Collections.sort(locStanding, (a, b) ->
            Double.compare(BotUtils.getHorizSqDist(a, player.getLocation()), BotUtils.getHorizSqDist(b, player.getLocation())));

        // Break potential obstructing walls
        for (Location loc : locStanding) {
            boolean up = false;
            get = loc.getBlock();
            if (!LegacyMats.FENCE.contains(get.getType())) {
                up = true;
                get = loc.add(0, 1, 0).getBlock();
                if (!LegacyMats.FENCE.contains(get.getType())) {
                    get = null;
                }
            }

            if (get != null) {
                int distanceX = get.getLocation().getBlockX() - player.getLocation().getBlockX();
                int distanceZ = get.getLocation().getBlockZ() - player.getLocation().getBlockZ();
                if (distanceX == 1 && distanceZ == 0) {
                    if (dir == BlockFace.NORTH || dir == BlockFace.SOUTH) {
                        npc.faceLocation(get.getLocation());
                        level = up ? LegacyLevel.EAST : LegacyLevel.EAST_D;
                    }
                } else if (distanceX == -1 && distanceZ == 0) {
                    if (dir == BlockFace.NORTH || dir == BlockFace.SOUTH) {
                        npc.faceLocation(get.getLocation());
                        level = up ? LegacyLevel.WEST : LegacyLevel.WEST_D;
                    }
                } else if (distanceX == 0 && distanceZ == 1) {
                    if (dir == BlockFace.EAST || dir == BlockFace.WEST) {
                        npc.faceLocation(get.getLocation());
                        level = up ? LegacyLevel.SOUTH : LegacyLevel.SOUTH_D;
                    }
                } else if (distanceX == 0 && distanceZ == -1) {
                    if (dir == BlockFace.EAST || dir == BlockFace.WEST) {
                        npc.faceLocation(get.getLocation());
                        level = up ? LegacyLevel.NORTH : LegacyLevel.NORTH_D;
                    }
                }

                if (level != null) {
                    preBreak(npc, player, get, level);
                    return level;
                }
            }
        }

        switch (dir) {
            case NORTH:
                get = player.getLocation().add(0, 1, -1).getBlock();
                if (checkSideBreak(get.getType())) {
                    level = LegacyLevel.NORTH;
                } else if (checkSideBreak(get.getLocation().add(0, -1, 0).getBlock().getType())) {
                    get = get.getLocation().add(0, -1, 0).getBlock();
                    level = LegacyLevel.NORTH_D;
                } else if (LegacyMats.FENCE.contains(get.getLocation().add(0, -2, 0).getBlock().getType())) {
                    get = get.getLocation().add(0, -2, 0).getBlock();
                    level = LegacyLevel.NORTH_D_2;
                } else {
                    Block standing = npc.getStandingOn().isEmpty() ? null : npc.getStandingOn().get(0);
                    if(standing == null)
                        break;
                    boolean obstructed = standing.getLocation().getBlockY() == player.getLocation().getBlockY()
                        || (standing.getLocation().getBlockY() + 1 == player.getLocation().getBlockY()
                        && (LegacyMats.FENCE.contains(standing.getType()) || LegacyMats.GATES.contains(standing.getType())));
                    if(obstructed) {
                        Block belowStanding = standing.getLocation().add(0, -1, 0).getBlock();
                        if(!LegacyMats.BREAK.contains(belowStanding.getType()) && !LegacyMats.NONSOLID.contains(belowStanding.getType())) {
                            //Break standing block
                            get = standing;
                            level = LegacyLevel.BELOW;
                        } else {
                            //Break above
                            Block above = npc.getLocation().add(0, 2, 0).getBlock();
                            Block aboveSide = get.getLocation().add(0, 1, 0).getBlock();
                            if(!LegacyMats.BREAK.contains(above.getType())) {
                                get = above;
                                level = LegacyLevel.ABOVE;
                            } else if(!LegacyMats.BREAK.contains(aboveSide.getType())) {
                                get = aboveSide;
                                level = LegacyLevel.NORTH_U;
                            }
                        }
                    }
                }
                break;
            case SOUTH:
                get = player.getLocation().add(0, 1, 1).getBlock();
                if (checkSideBreak(get.getType())) {
                    level = LegacyLevel.SOUTH;
                } else if (checkSideBreak(get.getLocation().add(0, -1, 0).getBlock().getType())) {
                    get = get.getLocation().add(0, -1, 0).getBlock();
                    level = LegacyLevel.SOUTH_D;
                } else if (LegacyMats.FENCE.contains(get.getLocation().add(0, -2, 0).getBlock().getType())) {
                    get = get.getLocation().add(0, -2, 0).getBlock();
                    level = LegacyLevel.SOUTH_D_2;
                } else {
                    Block standing = npc.getStandingOn().isEmpty() ? null : npc.getStandingOn().get(0);
                    if(standing == null)
                        break;
                    boolean obstructed = standing.getLocation().getBlockY() == player.getLocation().getBlockY()
                        || (standing.getLocation().getBlockY() + 1 == player.getLocation().getBlockY()
                        && (LegacyMats.FENCE.contains(standing.getType()) || LegacyMats.GATES.contains(standing.getType())));
                    if(obstructed) {
                        Block belowStanding = standing.getLocation().add(0, -1, 0).getBlock();
                        if(!LegacyMats.BREAK.contains(belowStanding.getType()) && !LegacyMats.NONSOLID.contains(belowStanding.getType())) {
                            //Break standing block
                            get = standing;
                            level = LegacyLevel.BELOW;
                        } else {
                            //Break above
                            Block above = npc.getLocation().add(0, 2, 0).getBlock();
                            Block aboveSide = get.getLocation().add(0, 1, 0).getBlock();
                            if(!LegacyMats.BREAK.contains(above.getType())) {
                                get = above;
                                level = LegacyLevel.ABOVE;
                            } else if(!LegacyMats.BREAK.contains(aboveSide.getType())) {
                                get = aboveSide;
                                level = LegacyLevel.SOUTH_U;
                            }
                        }
                    }
                }
                break;
            case EAST:
                get = player.getLocation().add(1, 1, 0).getBlock();
                if (checkSideBreak(get.getType())) {
                    level = LegacyLevel.EAST;
                } else if (checkSideBreak(get.getLocation().add(0, -1, 0).getBlock().getType())) {
                    get = get.getLocation().add(0, -1, 0).getBlock();
                    level = LegacyLevel.EAST_D;
                } else if (LegacyMats.FENCE.contains(get.getLocation().add(0, -2, 0).getBlock().getType())) {
                    get = get.getLocation().add(0, -2, 0).getBlock();
                    level = LegacyLevel.EAST_D_2;
                } else {
                    Block standing = npc.getStandingOn().isEmpty() ? null : npc.getStandingOn().get(0);
                    if(standing == null)
                        break;
                    boolean obstructed = standing.getLocation().getBlockY() == player.getLocation().getBlockY()
                        || (standing.getLocation().getBlockY() + 1 == player.getLocation().getBlockY()
                        && (LegacyMats.FENCE.contains(standing.getType()) || LegacyMats.GATES.contains(standing.getType())));
                    if(obstructed) {
                        Block belowStanding = standing.getLocation().add(0, -1, 0).getBlock();
                        if(!LegacyMats.BREAK.contains(belowStanding.getType()) && !LegacyMats.NONSOLID.contains(belowStanding.getType())) {
                            //Break standing block
                            get = standing;
                            level = LegacyLevel.BELOW;
                        } else {
                            //Break above
                            Block above = npc.getLocation().add(0, 2, 0).getBlock();
                            Block aboveSide = get.getLocation().add(0, 1, 0).getBlock();
                            if(!LegacyMats.BREAK.contains(above.getType())) {
                                get = above;
                                level = LegacyLevel.ABOVE;
                            } else if(!LegacyMats.BREAK.contains(aboveSide.getType())) {
                                get = aboveSide;
                                level = LegacyLevel.EAST_U;
                            }
                        }
                    }
                }
                break;
            case WEST:
                get = player.getLocation().add(-1, 1, 0).getBlock();
                if (checkSideBreak(get.getType())) {
                    level = LegacyLevel.WEST;
                } else if (checkSideBreak(get.getLocation().add(0, -1, 0).getBlock().getType())) {
                    get = get.getLocation().add(0, -1, 0).getBlock();
                    level = LegacyLevel.WEST_D;
                } else if (LegacyMats.FENCE.contains(get.getLocation().add(0, -2, 0).getBlock().getType())) {
                    get = get.getLocation().add(0, -2, 0).getBlock();
                    level = LegacyLevel.WEST_D_2;
                } else {
                    Block standing = npc.getStandingOn().isEmpty() ? null : npc.getStandingOn().get(0);
                    if(standing == null)
                        break;
                    boolean obstructed = standing.getLocation().getBlockY() == player.getLocation().getBlockY()
                        || (standing.getLocation().getBlockY() + 1 == player.getLocation().getBlockY()
                        && (LegacyMats.FENCE.contains(standing.getType()) || LegacyMats.GATES.contains(standing.getType())));
                    if(obstructed) {
                        Block belowStanding = standing.getLocation().add(0, -1, 0).getBlock();
                        if(!LegacyMats.BREAK.contains(belowStanding.getType()) && !LegacyMats.NONSOLID.contains(belowStanding.getType())) {
                            //Break standing block
                            get = standing;
                            level = LegacyLevel.BELOW;
                        } else {
                            //Break above
                            Block above = npc.getLocation().add(0, 2, 0).getBlock();
                            Block aboveSide = get.getLocation().add(0, 1, 0).getBlock();
                            if(!LegacyMats.BREAK.contains(above.getType())) {
                                get = above;
                                level = LegacyLevel.ABOVE;
                            } else if(!LegacyMats.BREAK.contains(aboveSide.getType())) {
                                get = aboveSide;
                                level = LegacyLevel.WEST_U;
                            }
                        }
                    }
                }
                break;
            default:
                break;
        }

        if (level == LegacyLevel.EAST_D || level == LegacyLevel.WEST_D || level == LegacyLevel.NORTH_D || level == LegacyLevel.SOUTH_D
                || level == LegacyLevel.EAST_D_2 || level == LegacyLevel.WEST_D_2 || level == LegacyLevel.NORTH_D_2 || level == LegacyLevel.SOUTH_D_2) {
            if (get == null ||
                    (LegacyMats.AIR.contains(player.getLocation().add(0, 2, 0).getBlock().getType())
                    && LegacyMats.AIR.contains(get.getLocation().add(0, 2, 0).getBlock().getType())
                    && !LegacyMats.FENCE.contains(get.getType()) && !LegacyMats.GATES.contains(get.getType()))) {
                return null;
            }
        }
        if (level == LegacyLevel.ABOVE || level == LegacyLevel.BELOW) {
            Block check;

            check = switch (dir) {
                case NORTH -> player.getLocation().add(0, 2, -1).getBlock();
                case SOUTH -> player.getLocation().add(0, 2, 1).getBlock();
                case EAST -> player.getLocation().add(1, 2, 0).getBlock();
                case WEST -> player.getLocation().add(-1, 2, 0).getBlock();
                default -> null;
            };
            if (LegacyMats.AIR.contains(player.getLocation().add(0, 2, 0).getBlock().getType())
                && (check == null || LegacyMats.AIR.contains(check.getType())))
                return null;
        }

        if (level != null) {
            if (level == LegacyLevel.BELOW) {
                noJump.add(player);
                scheduler.runTaskLater(plugin, () -> {
                    noJump.remove(player);
                }, 8);

                npc.look(BlockFace.DOWN);
                tryCenterOnBlock(npc, player, targetLoc, false);
            } else if (level == LegacyLevel.ABOVE)
                npc.look(BlockFace.UP);
            preBreak(npc, player, get, level);
        }

        return level;
    }

    private boolean checkUp(Terminator bot, Location targetLoc, LivingEntity botPlayer, boolean sameXZ, boolean isSturdy, boolean submerged, boolean waterBobbing, boolean wasPillaringLastTick) {
        Location botLoc = botPlayer.getLocation();
        Material mMinus1 = botLoc.clone().add(0, -1, 0).getBlock().getType();

        // Do some checks if it has to/will have to travel up
        if (botLoc.getBlockY() < targetLoc.getBlockY() - 1
            || (wasPillaringLastTick && (botLoc.getBlockY() < targetLoc.getBlockY()
                || (botLoc.getBlockY() == targetLoc.getBlockY() && LegacyMats.BREAK.contains(mMinus1)))
                ))
        {
            // Gets 2 blocks the bot is in, plus the one above it
            // I'll call this its "vertical line" I guess
            Material m0 = botLoc.getBlock().getType();
            Material m1 = botLoc.clone().add(0, 1, 0).getBlock().getType();
            Material m2 = botLoc.clone().add(0, 2, 0).getBlock().getType();

            // If its vertical line is open (and it can't swim there), try to pillar up
            if (!submerged &&
                LegacyMats.BREAK.contains(m0) && LegacyMats.BREAK.contains(m1) // body needs to be not in substantial blocks (i.e. free to move)
                && (LegacyMats.BREAK.contains(m2) // and either the block above must be free (so it can jump)
                    || (wasPillaringLastTick && LegacyMats.BREAK.contains(mMinus1)))) // or the bot is currently in the middle of a jump
            {
                // This line doesn't account for the different blocks I added. It's also redundant anyway, this is set in a nested function.
                // npc.setItem(new ItemStack(Material.COBBLESTONE));

                // Stop mining! if it's doing t
                if (miningAnim.containsKey(botPlayer)) {
                    BukkitRunnable task = miningAnim.get(botPlayer);
                    if (task != null) {
                        task.cancel();
                        miningAnim.remove(botPlayer);
                    }
                }

                // Remember that you're trying to pillar for next time!
                if (!towerList.containsKey(botPlayer)) {
                    towerList.put(botPlayer, botLoc.clone());
                }

                // Look down but not always if it's just kinda trying to pillar
                // (always does it if it actually places the block)
                // if (Math.random() < 0.175)
                //     bot.look(BlockFace.DOWN);
                // (actually only do it when you're placing the block!)

                // this is m(-1) effectively
                Block place = botLoc.getBlock().getRelative(BlockFace.DOWN);

                // Attempts to jump/center itself on the pillaring axis
                if (bot.isBotOnGround()) {
                    // Don't sneak for this!
                    bot.stand();

                    tryCenterOnBlock(bot, botPlayer, targetLoc, true);

                    return true;
                }
                // Places the god damn block so it can actually pillar! if it can that is
                // used to check is m0 was water, but I don't see the point in that, so WHATEVER!
                else if (LegacyMats.BREAK.contains(place.getType()))
                { // (^^^ you don't need this check, do you? (you dolt!) blocking up water is absolutely fine)

                    if (Math.random() < 0.225) // <-- this is just so they don't look super robotic by sneaking every time
                        bot.sneak();
                    // npc.setItem(new ItemStack(Material.COBBLESTONE)); // see note further above
                    bot.punch();
                    bot.look(BlockFace.DOWN);

                    scheduler.runTaskLater(plugin, () -> {
                        bot.look(BlockFace.DOWN);
                    }, 1);

                    if (bot.calcCanPlaceBlock()) {
                        // this old function is long and most if it is seemingly purposeless... I think it's time to put it down.
                        // (actually it prevents some bugs where it clips through the block so maybe it's doing something right...)
                        blockCheck.placeBlock(bot, botPlayer, place, false);
                        // bot.attemptPlaceBlock(botLoc.clone().subtract(0, -1, 0), bot.getBuildingBlock(), true);
                    }
                }

                return false;

            }
            // Only bother with any of the mining checks if it's on solid ground or something similar
            // (doesn't do that check anymore, because it might actually need to mine up while swimming)
            // if (isSturdy)
            {
                // If it's in the open, but the block above it is substantial, then try to mine upwards
                if (LegacyMats.BREAK.contains(m0) && LegacyMats.BREAK.contains(m1) && !LegacyMats.BREAK.contains(m2)) {
                    Block block = bot.getLocation().add(0, 2, 0).getBlock();
                    bot.look(BlockFace.UP);
                    preBreak(bot, botPlayer, block, LegacyLevel.ABOVE);

                    // Also try and center itself if it can "walk there"
                    if (bot.isBotOnGround()) {
                        tryCenterOnBlock(bot, botPlayer, targetLoc, false);
                    }

                    return true;
                }
                // If its head is in a block, try to break out of it
                // but only if it's near the target? I don't get this one.
                else if (sameXZ && LegacyMats.BREAK.contains(m1)) {
                    Block block = bot.getStandingOn().isEmpty() ? null : bot.getStandingOn().get(0);
                    if (block != null && block.getLocation().getBlockY() == botLoc.getBlockY()
                        && !LegacyMats.BREAK.contains(block.getType())) {
                            bot.look(BlockFace.DOWN);

                        tryCenterOnBlock(bot, botPlayer, targetLoc, false);
                        preBreak(bot, botPlayer, block, LegacyLevel.BELOW);
                        return true;
                    }
                }
            }
        }

        // If it's bobbing on the top of the water, it might need to break an extra
        if (waterBobbing) {
            // Calculate which block its forehead is rubbing against, and if it should break it
            // (only check orthogonal adjacents & if we're kinda going towards it)
            Vector faceDir = targetLoc.toVector().subtract(botLoc.toVector()).setY(0.0).normalize();
            Vector orthoFaceDir = faceDir.clone();
            if (Math.abs(orthoFaceDir.getZ()) > orthoFaceDir.getX()) {
                double val = orthoFaceDir.getZ();
                orthoFaceDir.setX(0.0);
                orthoFaceDir.setZ(val / Math.abs(val));
            }
            else {
                double val = orthoFaceDir.getX();
                orthoFaceDir.setX(val / Math.abs(val));
                orthoFaceDir.setZ(0.0);
            }
            Location foreheadLoc = botLoc.clone().add(0, botPlayer.getHeight() + 0.05, 0);
            Block block = foreheadLoc.clone().toCenterLocation().add(orthoFaceDir).getBlock();
            if (faceDir.dot(orthoFaceDir) >= 0.5
                && !LegacyMats.AIR.contains(block.getType())
                && !LegacyMats.BREAK.contains(block.getType()))
            {
                bot.faceLocation(block.getLocation().toCenterLocation());

                tryCenterOnBlock(bot, botPlayer, targetLoc, false);
                preBreak(bot, botPlayer, block, LegacyLevel.BELOW);
                return true;
            }
        }

        // If it got here, no included checks had to be acted upon
        return false;
    }

    private boolean checkDown(Terminator bot, LivingEntity botPlayer, Location targetLoc, boolean bothXZ) {
        // possibly a looser check for c
        // ^ what is this referring to?

        // if there's no blocks in the way of the target, we got no work to do here
        if (LegacyUtils.checkFreeSpace(bot.getLocation(), targetLoc) || LegacyUtils.checkFreeSpace(botPlayer.getEyeLocation(), targetLoc))
            return false;

        // Try to mine down if we're above the target, standing on a block, and haven't been moving laterally for a bit
        if (bothXZ && bot.getLocation().getBlockY() > targetLoc.getBlockY() + 1) {
            Block block = bot.getStandingOn().isEmpty() ? null : bot.getStandingOn().get(0);
            if (block == null)
                return false;
            bot.look(BlockFace.DOWN);

            tryCenterOnBlock(bot, botPlayer, targetLoc, false);
            preBreak(bot, botPlayer, block, LegacyLevel.BELOW);
            return true;
        } else {
            Location a = targetLoc.clone();
            Location b = botPlayer.getLocation();

            a.setY(0);
            b.setY(0);

            // if we're somewhat close (laterally/XZ) from the target and significantly above it
            // also mine downwards. THIS HAPPENS REGARDLESS OF IF WE'RE STANDING STILL
            if (bot.getLocation().getBlockY() > (targetLoc.getBlockY() + 10.0) && WorldUtils.realDistance(a, b) < 10.0) {
                Block block = bot.getStandingOn().isEmpty() ? null : bot.getStandingOn().get(0);
                if (block == null)
                    return false;
                bot.look(BlockFace.DOWN);

                tryCenterOnBlock(bot, botPlayer, null, false);
                preBreak(bot, botPlayer, block, LegacyLevel.BELOW);
                return true;

            } else {
                return false;
            }
        }
    }

    private boolean checkFenceAndGates(Terminator bot, Block block, LivingEntity player) {
        if (LegacyMats.FENCE.contains(block.getType()) || LegacyMats.GATES.contains(block.getType())) {
            preBreak(bot, player, block, LegacyLevel.AT_D);
            return true;
        }

        return false;
    }

    private boolean checkObstacles(Terminator bot, Block block, LivingEntity player) {
        if (LegacyMats.OBSTACLES.contains(block.getType()) || isDoorObstacle(block)) {
            preBreak(bot, player, block, LegacyLevel.AT_D);
            return true;
        }

        return false;
    }

    private boolean isDoorObstacle(Block block) {
        if (block.getType().data == Door.class)
            return true;
        return block.getType().data == TrapDoor.class && ((TrapDoor)block.getBlockData()).isOpen();
    }

    private boolean checkAt(Terminator bot, Block block, LivingEntity player) {
        var type = block.getType();
        if (LegacyMats.BREAK.contains(type) || LegacyMats.NO_HITBOX.contains(type)) {
            return false;
        } else {
            preBreak(bot, player, block, LegacyLevel.AT);
            return true;
        }
    }

    private void preBreak(Terminator bot, LivingEntity player, Block block, LegacyLevel level) {
        // DON'T BREAK THESE REALLY IMPORTANT ONES!!!
        if (LegacyMats.UNBREAKABLE.contains(block.getType()))
            return;

        List<ItemStack> tools = bot.getAllTools();
        ItemStack optimal = new ItemStack(Material.AIR);
        float optimalSpeed = Float.NEGATIVE_INFINITY;

        for (ItemStack tool : tools) {
            if (tool == null)
                continue;

            float destroySpeed = block.getDestroySpeed(tool, true);
            if (destroySpeed > optimalSpeed) {
                optimal = tool;
                optimalSpeed = destroySpeed;
            }
        }
        // Apply haste
        if (player.hasPotionEffect(PotionEffectType.HASTE))
            optimalSpeed *= Math.pow(
                1.2,
                player.getPotionEffect(PotionEffectType.HASTE).getAmplifier() + 1);
        // Slower if in the air/swimming
        if (!player.isOnGround())
            optimalSpeed *= 0.5;
        // min speed isn't too slow, just so they're not stuck forever
        // (isn't set as minimum above because we still visually want to use the optimal tool)
        optimalSpeed = Math.max(optimalSpeed,  0.3f);
        optimalSpeed *= 1.0 + (1.0 - bot.getLODFactor()) * 0.55; // <-- mine faster when further away because nobody can ever see lol!
        int destroyTime = (int)Math.ceil(20.0 * block.getType().getHardness() / optimalSpeed);

        bot.setItem(optimal);

        if (level.isSideDown() || level.isSideDown2()) {
            bot.setBotPitch(69);

            scheduler.runTaskLater(plugin, () -> {
                btCheck.put(player, true);
            }, 5);
        } else if (level.isSideUp()) {
            bot.setBotPitch(-53);
        }else if (level == LegacyLevel.AT_D || level == LegacyLevel.AT) {
            Location blockLoc = block.getLocation().add(0.5, -1, 0.5);
            bot.faceLocation(blockLoc);
        }

        if (!miningAnim.containsKey(player)) {

            BukkitRunnable task = new BukkitRunnable() {

                @Override
                public void run() {
                    bot.punch();
                }
            };

            task.runTaskTimer(plugin, 0, 4);
            taskList.add(task);
            miningAnim.put(player, task);
        }

        blockBreakEffect(bot, player, block, optimal, destroyTime, new LegacyLevel.LevelWrapper(level));
    }

    private void blockBreakEffect(Terminator bot, LivingEntity player, Block block, ItemStack tool, int destroyTime, LegacyLevel.LevelWrapper wrapper) {

        if (LegacyMats.NO_CRACK.contains(block.getType())) return;

        // Only 1 bot can break it at once
        if (!crackList.containsKey(block)) {
            final Material originalType = block.getType();

            BukkitRunnable task = new BukkitRunnable() {

                @Override
                public void run() {
                    int ticks = mining.get(this);

                    // Commented out code that does some weird stuff that doesn't make much sense to me
                    // // Calculate block it's currently looking at
                    // // in order to cancel it if it is interrupted
                    // Block cur;
                    // if (wrapper.getLevel() == null)
                    //  cur = player.getLocation().add(0, 1, 0).getBlock();
                    // else if (wrapper.getLevel() == LegacyLevel.BELOW)
                    //  cur = bot.getStandingOn().isEmpty() ? null : bot.getStandingOn().get(0);
                    // else
                    //  cur = wrapper.getLevel().offset(player.getLocation()).getBlock();
                    // // Fix boat clutching while breaking block
                    // // As a side effect, the bot is able to break multiple blocks at once while over lava
                    // // (Boat clutching no longer happens. Unsure what this really does if I'm being honest)
                    // if (cur != null &&
                    //     (wrapper.getLevel().isSideAt() || wrapper.getLevel().isSideUp())
                    //  && bot.getLocation().add(0, -2, 0).getBlock().getType() == Material.LAVA
                    //  && block.getLocation().clone().add(0, 1, 0).equals(cur.getLocation())) {
                    //  cur = block;
                    //  wrapper.setLevel(wrapper.getLevel().sideDown());
                    // }
                    // if (cur != null &&
                    //     (wrapper.getLevel().isSideAt() || wrapper.getLevel().isSideDown())
                    //  && bot.getLocation().add(0, -1, 0).getBlock().getType() == Material.LAVA
                    //  && block.getLocation().clone().add(0, -1, 0).equals(cur.getLocation())) {
                    //  cur = block;
                    //  wrapper.setLevel(wrapper.getLevel().sideUp());
                    // }

                    // Base cases
                    boolean halt = player.isDead() ||
                        //!block.equals(cur) ||
                        block == null || block.isEmpty() ||
                        !block.getType().equals(originalType);

                    // Additional, costlier cases
                    if (!halt) {
                        // just to get to the center of the block, because that's the best estimation here (but not too much I guess?)
                        double effectiveReach = bot.getReach() + 0.35;

                        // Semi-cheap distance check
                        Location center = block.getLocation().toCenterLocation();
                        Location eye = player.getEyeLocation();
                        double dist = WorldUtils.realDistance(center, eye);
                        halt |= dist > effectiveReach;

                        // Or expensive line of sight check
                        // (but it's kinda buggy so allow adjacent blocks being broken)
                        if (!halt
                            && WorldUtils.realDistance(center, eye.toCenterLocation()) > 1.5
                            && WorldUtils.realDistance(center, player.getLocation().toCenterLocation()) > 1.5)
                        {
                            halt |= !LegacyUtils.checkFreeSpaceHD(5, player.getEyeLocation(),
                                block.getLocation().toCenterLocation(), block.getX(), block.getY(), block.getZ());
                        }

                        // (somehow check if to-target vector is in opposite direction as vector to block (dot product))
                        // (this is going unimplemented because we record in less than 48 hours.)
                        // (second time around, just rediscovered this, and now it's less than 12 hours.)
                    }

                    // Stop mining if it needs to
                    if (halt)
                    {
                        this.cancel();

                        TerminatorPlusPlusAPI.getInternalBridge().sendBlockDestructionPacket(crackList.get(block), block, -1);

                        crackList.remove(block);
                        mining.remove(this);
                        return;
                    }

                    // Rotate the bot's body to be facing its mining direction
                    if (wrapper.getLevel().isSideDown() || wrapper.getLevel().isSideDown2())
                        bot.setBotPitch(69);
                    else if (wrapper.getLevel().isSideUp())
                        bot.setBotPitch(-53);
                    else if (wrapper.getLevel().isSide())
                        bot.setBotPitch(0);

                    // Make sure it's doing the animation
                    bot.punch();

                    // Break the block if the time is up
                    if (ticks >= destroyTime) {
                        this.cancel();

                        TerminatorPlusPlusAPI.getInternalBridge().sendBlockDestructionPacket(crackList.get(block), block, -1);

                        WorldUtils.breakWithEffects(block, tool, bot.isMaxLOD());

                        if (wrapper.getLevel() == LegacyLevel.ABOVE) {
                            noJump.add(player);

                            scheduler.runTaskLater(plugin, () -> {
                                noJump.remove(player);
                            }, 8);
                        }

                        crackList.remove(block);
                        mining.remove(this);
                        return;
                    }

                    Sound hitSound = LegacyUtils.hitBlockSound(block);
                    if (hitSound != null && ticks % 4 == 0) {
                        for (Player p : Bukkit.getOnlinePlayers())
                            if (!PlayerUtils.isBot(p))
                                p.playSound(block.getLocation(), hitSound, SoundCategory.BLOCKS, 0.325f, 1f);
                    }

                    // There's now other (smarter) checks, but I'll keep this here just in case.
                    if (block.getType() == Material.BARRIER || block.getType() == Material.BEDROCK || block.getType() == Material.END_PORTAL_FRAME
                            || block.getType() == Material.STRUCTURE_BLOCK || block.getType() == Material.STRUCTURE_BLOCK
                            || block.getType() == Material.COMMAND_BLOCK || block.getType() == Material.REPEATING_COMMAND_BLOCK
                            || block.getType() == Material.CHAIN_COMMAND_BLOCK)
                        return;

                    if (LegacyMats.INSTANT_BREAK.contains(block.getType())) { // instant break blocks
                        WorldUtils.breakWithEffects(block, tool, bot.isMaxLOD());
                        return;
                    }

                    TerminatorPlusPlusAPI.getInternalBridge().sendBlockDestructionPacket(crackList.get(block), block, (int)((float)ticks / destroyTime * 9));

                    mining.put(this, ticks + 2); // does check every other tick, so yeah
                }
            };

            taskList.add(task);
            mining.put(task, 0);
            crackList.put(block, (short) random.nextInt(2000));
            task.runTaskTimer(plugin, 0, 2);
        }
    }

    private void miscellaneousChecks(Terminator bot, Location targetLoc) {
        LivingEntity botPlayer = bot.getBukkitEntity();
        World world = botPlayer.getWorld();
        Location loc = bot.getLocation();
        // originally this was == NETHER. horribly stupid original devs... this is java! why would the syntax be clean!
        // or at least I think this doesn't work because the bug stopped when I changed this
        boolean inNether = bot.getDimension().equals(World.Environment.NETHER);

        // Extinguish self if it can
        if (bot.isBotOnFire()) {
            if (!inNether && bot.calcCanExtinguishSelf()) {
                bot.attemptPlaceWater(false, loc, true);
            }
        }

        Material atType = loc.getBlock().getType();

        // Extinguishes fire if it's standing in it
        if (atType == Material.FIRE || atType == Material.SOUL_FIRE) {
            if (inNether) {
                if (bot.calcCanPlaceBlock()) {
                    bot.setBlockDelay();

                    bot.look(BlockFace.DOWN);
                    bot.punch();
                    world.playSound(loc, Sound.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1, 1);
                    loc.getBlock().setType(Material.AIR);
                }
            } else {
                if (bot.calcCanExtinguishSelf()) {
                    bot.attemptPlaceWater(false, loc, true);
                    world.playSound(loc, Sound.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1, 1);
                }
            }
        }

        // Extinguishes lava if it's standing in it
        if (atType == Material.LAVA) {
            if (inNether) {
                if (bot.calcCanPlaceBlock(true))
                    bot.attemptPlaceBlock(loc, bot.getBuildingBlock(), false, true);
            } else {
                if (bot.calcCanExtinguishSelf(true))
                    bot.attemptPlaceWater(false, loc, true);
            }
        }

        Location head = loc.clone().add(0, 1, 0);
        Material headType = head.getBlock().getType();

        // Extinguishes lava if its head is in it
        if (headType == Material.LAVA) {
            if (inNether) {
                if (bot.calcCanPlaceBlock(true))
                    bot.attemptPlaceBlock(head, bot.getBuildingBlock(), false, true);
            } else {
                if (bot.calcCanExtinguishSelf(true))
                    bot.attemptPlaceWater(false, loc, true);
            }
        }

        // Extinguishes fire if its head is in it
        if (headType == Material.FIRE || headType == Material.SOUL_FIRE) {
            if (inNether) {
                if (bot.calcCanPlaceBlock()) {
                    bot.setBlockDelay();

                    bot.look(BlockFace.DOWN);
                    bot.punch();
                    world.playSound(head, Sound.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1, 1);
                    head.getBlock().setType(Material.AIR);
                }
            } else {
                if (bot.calcCanExtinguishSelf())
                    bot.attemptPlaceWater(false, loc, true);
            }
        }

        Location under = loc.clone().add(0, -1, 0);
        Material underType = under.getBlock().getType();

        // Extinguishes fire beneath it
        if ((underType == Material.FIRE || underType == Material.SOUL_FIRE) && bot.calcCanPlaceBlock()) {
            bot.setBlockDelay();

            Block place = under.getBlock();
            bot.look(BlockFace.DOWN);
            bot.punch();
            world.playSound(under, Sound.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1, 1);
            place.setType(Material.AIR);
        }

        Location under2 = loc.clone().add(0, -2, 0);
        Material under2Type = under2.getBlock().getType();

        // Replaces magma if it's standing on it
        if (under2Type == Material.MAGMA_BLOCK) {
            if (bot.calcCanPlaceBlock()) {
                bot.attemptPlaceBlock(under2, bot.getBuildingBlock(), true, true);
            }
        }

        // This places a block beneath itself if it's falling, but not falling too far
        // but also it only does it if it's above water??
        // but only if it's below the target entity? All I know is that it's not pillaring
        // (also I made it not do it underwater because I think it's trying to stop its fall,
        //      but that's obviously not necessary when swimming)
        // (OK! it just blocks up water if it's 1 block deep to run faster)
        if (!bot.getBukkitEntity().isInWater() && botPlayer.getLocation().getBlockY() <= targetLoc.getBlockY() + 1) {
            if (!miningAnim.containsKey(botPlayer)) {
                Vector vel = botPlayer.getVelocity();

                if (vel.getY() >= -0.6) {
                    if (loc.clone().add(0, -0.6, 0).getBlock().getType() == Material.WATER
                            && !LegacyMats.NO_CRACK.contains(under2Type)
                            && botPlayer.getEyeLocation().getBlock().getType().isAir()) {

                        Block place = loc.clone().add(0, -1, 0).getBlock();
                        if (LegacyMats.WATER.contains(place.getType()) && bot.calcCanPlaceBlock()) {
                            //                        not really sure if this is an emergency.  ^^^

                            // Location mlgLoc = place.getLocation(); // literally just unused. okay???

                            bot.attemptPlaceBlock(place.getLocation(), bot.getBuildingBlock(), true);
                        }
                    }
                }
            }
        }

        // underType = loc.clone().add(0, -0.6, 0).getBlock().getType();
        underType = loc.clone().add(0, -1, 0).getBlock().getType();

        // Boat clutching over lava
        // (though it's just block clutching now)
        if (underType == Material.LAVA) {
            // Just try to block up the lava (even if it doesn't really make sense)
            if (bot.calcCanPlaceBlock(true)) {
                Block place = loc.clone().add(0, -1, 0).getBlock();
                bot.attemptPlaceBlock(place.getLocation(), bot.getBuildingBlock(), true, true);
            }
        }
    }

    private void resetHand(Terminator bot, LivingEntity playerNPC) {
        // if (!noFace.contains(bot)) { // LESSLAG if there is no if statement here
        //     bot.faceLocation(targetLoc);
        // }
        // ^^^ no reason for this to be here???

        if (miningAnim.containsKey(playerNPC)) {
            BukkitRunnable task = miningAnim.get(playerNPC);
            if (task != null) {
                task.cancel();
                miningAnim.remove(playerNPC);
            }
        }

        // Default item is nothing, but a goal might specify something
        // but only actually set it sometimes because otherwise if an item is put in its hand for cosmetic purposes,
        // we want it to stay there for at least a little bit of time
        Goal goal = bot.getGoal();
        if (goal == null)
            bot.setItem(null);
        else
            if (random.nextDouble() < 0.15)
                bot.setItem(goal.getDisplayItem());
    }

    private boolean onBoat(LivingEntity player) {
        Set<Boat> cache = new HashSet<>();

        boolean check = false;

        for (Boat boat : boats) {
            if (!player.getWorld().equals(boat.getWorld())) continue;

            if (boat.isDead()) {
                cache.add(boat);
                continue;
            }

            if (player.getLocation().distance(boat.getLocation()) < 1) {
                check = true;
                break;
            }
        }

        boats.removeAll(cache);

        return check;
    }

    private boolean attack(Terminator bot, LivingEntity target, Location loc) {
        if ((target instanceof Player p && PlayerUtils.isInvincible(p.getGameMode()))
            || target.getNoDamageTicks() >= 5
            || WorldUtils.realDistance(loc, target.getLocation()) > bot.getReach())
            return false;

        return bot.attack(target);
    }

    public EnumTargetGoal getTargetType() {
        return targetType;
    }

    public void setTargetType(EnumTargetGoal targetType) {
        this.targetType = targetType;
    }

    private LivingEntity locateTarget(Terminator bot, Location loc, EnumTargetGoal... targetGoal) {
        LivingEntity botLE = bot.getBukkitEntity();
        LivingEntity result = null;

        EnumTargetGoal g = targetType;
        if (targetGoal.length > 0) g = targetGoal[0];
        switch (g) {
            default -> {
                return null;
            }
            case NEAREST_PLAYER -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!botsInPlayerList.contains(player) && inSameDimension(botLE, player) && validateCloserEntity(player, loc, result)) {
                        result = player;
                    }
                }
            }
            case NEAREST_VULNERABLE_PLAYER ->{
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!botsInPlayerList.contains(player) && inSameDimension(botLE, player) && !PlayerUtils.isInvincible(player.getGameMode())
                        && validateCloserEntity(player, loc, result)) {
                        result = player;
                    }
                }
            }
            case NEAREST_HOSTILE -> {
                for (LivingEntity entity : bot.getBukkitEntity().getWorld().getLivingEntities()) {
                    if ((entity instanceof Monster || (customListMode == CustomListMode.HOSTILE && CUSTOM_MOB_LIST.contains(entity.getType())))
                        && inSameDimension(botLE, entity) && validateCloserEntity(entity, loc, result)) {
                        result = entity;
                    }
                }
            }
            case NEAREST_RAIDER -> {
                for (LivingEntity entity : bot.getBukkitEntity().getWorld().getLivingEntities()) {
                    boolean raider = entity instanceof Raider || (entity instanceof Vex vex && vex.getSummoner() instanceof Raider);
                    if ((raider || (customListMode == CustomListMode.RAIDER && CUSTOM_MOB_LIST.contains(entity.getType())))
                        && inSameDimension(botLE, entity) && validateCloserEntity(entity, loc, result)) {
                        result = entity;
                    }
                }
            }
            case NEAREST_MOB -> {
                for (LivingEntity entity : bot.getBukkitEntity().getWorld().getLivingEntities()) {
                    if ((entity instanceof Mob || (customListMode == CustomListMode.MOB && CUSTOM_MOB_LIST.contains(entity.getType())))
                        && inSameDimension(botLE, entity) && validateCloserEntity(entity, loc, result)) {
                        result = entity;
                    }
                }
            }
            case NEAREST_BOT -> {
                for (Terminator otherBot : manager.fetch()) {
                    if (bot != otherBot) {
                        LivingEntity player = otherBot.getBukkitEntity();

                        if (inSameDimension(botLE, player) && validateCloserEntity(player, loc, result)) {
                            result = player;
                        }
                    }
                }
            }
            case NEAREST_BOT_DIFFER -> {
                String name = bot.getBotName();

                for (Terminator otherBot : manager.fetch()) {
                    if (bot != otherBot) {
                        LivingEntity player = otherBot.getBukkitEntity();

                        if (inSameDimension(botLE, player) && !name.equals(otherBot.getBotName())
                            && validateCloserEntity(player, loc, result)) {
                            result = player;
                        }
                    }
                }
            }
            case NEAREST_BOT_DIFFER_ALPHA -> {
                String name = NAME_PATTERN.matcher(bot.getBotName()).replaceAll("");

                for (Terminator otherBot : manager.fetch()) {
                    if (bot != otherBot) {
                        LivingEntity player = otherBot.getBukkitEntity();

                        if (!name.equals(NAME_PATTERN.matcher(otherBot.getBotName()).replaceAll(""))
                            && inSameDimension(botLE, otherBot.getBukkitEntity()) && validateCloserEntity(player, loc, result)) {
                            result = player;
                        }
                    }
                }
            }
            case CUSTOM_LIST -> {
                for (LivingEntity entity : bot.getBukkitEntity().getWorld().getLivingEntities()) {
                    if (customListMode == CustomListMode.CUSTOM && CUSTOM_MOB_LIST.contains(entity.getType())
                        && inSameDimension(botLE, entity) && validateCloserEntity(entity, loc, result)) {
                        result = entity;
                    }
                }
            }
            case PLAYER -> {
                if (bot.getTargetPlayer() != null) {
                    Player player = Bukkit.getPlayer(bot.getTargetPlayer());
                    if (player != null && !botsInPlayerList.contains(player) && inSameDimension(botLE, player)
                        && validateCloserEntity(player, loc, null)) {
                        result = player;
                    }
                }
            }
        }
        TerminatorLocateTargetEvent event = new TerminatorLocateTargetEvent(bot, result);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return null;
        return event.getTarget();
    }

    private boolean inSameDimension(LivingEntity e1, LivingEntity e2) {
        return e1.getLocation().getWorld().getEnvironment().equals(e2.getLocation().getWorld().getEnvironment());
    }

    private boolean validateCloserEntity(LivingEntity entity, Location loc, LivingEntity result) {
        return loc.getWorld() == entity.getWorld() && !entity.isDead()
                && (result == null || loc.distanceSquared(entity.getLocation()) < loc.distanceSquared(result.getLocation()));
    }

    @Override
    public void stopAllTasks() {
        super.stopAllTasks();

        Iterator<Entry<Block, Short>> itr = crackList.entrySet().iterator();
        while(itr.hasNext()) {
            Block block = itr.next().getKey();
            TerminatorPlusPlusAPI.getInternalBridge().sendBlockDestructionPacket(crackList.get(block), block, -1);
            itr.remove();
        }
        mining.clear();
    }
}
