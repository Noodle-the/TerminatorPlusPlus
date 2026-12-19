package net.bonushc.tplusplus.api.agent.legacyagent;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BoundingBox;

import com.google.common.base.Optional;

import net.bonushc.tplusplus.api.Terminator;
import net.bonushc.tplusplus.api.utils.BotUtils;
import net.bonushc.tplusplus.api.utils.PlayerUtils;
import net.bonushc.tplusplus.api.utils.WorldUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class LegacyBlockCheck {

    private final Plugin plugin;
    private final LegacyAgent agent;

    public LegacyBlockCheck(LegacyAgent agent, Plugin plugin) {
        this.plugin = plugin;
        this.agent = agent;
    }

    private void placeFinal(Terminator bot, LivingEntity player, Location loc) {
        if (LegacyMats.UNBREAKABLE.contains(loc.getBlock().getType()))
            return;
        Material buildingBlock = bot.getBuildingBlock();

        if (!loc.getBlock().getType().equals(buildingBlock)) {
            bot.setItem(new ItemStack(buildingBlock));
            try {
                loc.getBlock().setType(buildingBlock);
            } catch (NullPointerException e) {
                System.out.println("Could not place the damn block for some reason! Type: (" + buildingBlock.name() +
                    "), at loc: (" +
                    String.format("%.2f", loc.getX()) + ", " +
                    String.format("%.2f", loc.getY()) + ", " +
                    String.format("%.2f", loc.getZ()) + ")");
            }
            Sound placeSound = loc.getBlock().getBlockSoundGroup().getPlaceSound();
            for (Player p : Bukkit.getOnlinePlayers())
                if (!PlayerUtils.isBot(p))
                    p.playSound(loc, placeSound, SoundCategory.BLOCKS, 1, 1);

            // vv ????????? why
            // Block under = loc.clone().add(0, -1, 0).getBlock();
            // if (under.getType() == Material.LAVA) {
            //     under.setType(buildingBlock);
            // }
        }
    }

    public void placeBlock(Terminator bot, LivingEntity player, Block block, boolean force) {
        // Don't do it if it isn't forced and there's a player in the way
        if (!force && WorldUtils.isPlayerInsideBlock(block, 0.2))
            return;

        Location loc = block.getLocation();

        Block under = loc.clone().add(0, -1, 0).getBlock();

        // If the block 2+ blocks in the air, then place both blocks?
        // this is bad for a lot of different reasons...
        // if (LegacyMats.CANT_PLACE_BLOCKS_ON.contains(under.getType())) {
        //     placeFinal(bot, player, under.getLocation());
        //     Bukkit.getScheduler().runTaskLater(plugin, () -> {
        //         placeFinal(bot, player, block.getLocation());
        //     }, 2);
        //     return;
        // }

        Set<Block> face = new HashSet<>(Arrays.asList(loc.clone().add(1, 0, 0).getBlock(),
                loc.clone().add(-1, 0, 0).getBlock(),
                loc.clone().add(0, 0, 1).getBlock(),
                loc.clone().add(0, 0, -1).getBlock()));

        // Check if there's any solid blocks around it to be able to place it on
        boolean a = false;
        for (Block side : face)
            if (!LegacyMats.CANT_PLACE_BLOCKS_ADJ_TO.contains(side.getType()))
                a = true;

        // If there's solid blocks, then just do it!
        if (a) {
            placeFinal(bot, player, block.getLocation());
            return;
        }

        Set<Block> edge = new HashSet<>(Arrays.asList(loc.clone().add(1, -1, 0).getBlock(),
                loc.clone().add(-1, -1, 0).getBlock(),
                loc.clone().add(0, -1, 1).getBlock(),
                loc.clone().add(0, -1, -1).getBlock()));

        // Check if any slightly adjacent below edge block is solid
        boolean b = false;
        for (Block side : edge)
            if (!LegacyMats.CANT_PLACE_BLOCKS_ADJ_TO.contains(side.getType()))
                b = true;

        if (b && LegacyMats.CAN_BLOCK_UP.contains(under.getType())) {
            placeFinal(bot, player, loc.clone().add(0, -1, 0));
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (LegacyMats.CAN_BLOCK_UP.contains(under.getType()))
                    placeFinal(bot, player, block.getLocation());
            }, 2);
            return;
        }

        // Check if any corners below the block are solid
        Block c1 = loc.clone().add(1, -1, 1).getBlock();
        Block c2 = loc.clone().add(1, -1, -1).getBlock();
        Block c3 = loc.clone().add(-1, -1, 1).getBlock();
        Block c4 = loc.clone().add(-1, -1, -1).getBlock();

        boolean t = false;

        // +x
        if (!LegacyMats.CANT_PLACE_BLOCKS_ADJ_TO.contains(c1.getType()) || !LegacyMats.CANT_PLACE_BLOCKS_ADJ_TO.contains(c2.getType())) {

            Block b1 = loc.clone().add(1, -1, 0).getBlock();
            if (LegacyMats.CAN_BLOCK_UP.contains(b1.getType()))
                placeFinal(bot, player, b1.getLocation());

            t = true;

        }
        // -x
        else if (!LegacyMats.CANT_PLACE_BLOCKS_ADJ_TO.contains(c3.getType()) || !LegacyMats.CANT_PLACE_BLOCKS_ADJ_TO.contains(c4.getType())) {

            Block b1 = loc.clone().add(-1, -1, 0).getBlock();
            if (LegacyMats.CAN_BLOCK_UP.contains(b1.getType()))
                placeFinal(bot, player, b1.getLocation());

            t = true;
        }

        if (t) {
            // Place the block under
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Block b2 = loc.clone().add(0, -1, 0).getBlock();
                if (LegacyMats.CAN_BLOCK_UP.contains(b2.getType()))
                    placeFinal(bot, player, b2.getLocation());
            }, 2);

            // Place the block itself
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (LegacyMats.CAN_BLOCK_UP.contains(block.getType()))
                    placeFinal(bot, player, block.getLocation());
            }, 4);
            return;
        }

        // I (noodle) commented this out because it already plays a sound in placeFinal()
        // for (Player all : Bukkit.getOnlinePlayers())
        //     all.playSound(loc, Sound.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 1, 1);
        placeFinal(bot, player, block.getLocation());
    }
    
    public boolean tryPreMLG(Terminator bot, Location botLoc) {
        if(bot.isBotOnGround() || bot.getVelocity().getY() >= -0.8D || bot.getNoFallTicks() > 7)
            return false;
        if (tryPreMLG(bot, botLoc, 3))
            return true;
        return tryPreMLG(bot, botLoc, 2);
    }

    private boolean tryPreMLG(Terminator bot, Location botLoc, int blocksBelow) {
        // I'm going to be real, I don't really know what this thing is doing
        // because it has separate block-clutching checks elsewhere (like the clutch() function)

        BoundingBox box = bot.getBotBoundingBox();
        double[] xVals = new double[]{
                box.getMinX(),
                box.getMaxX() - 0.01
        };

        double[] zVals = new double[]{
                box.getMinZ(),
                box.getMaxZ() - 0.01
        };
        Set<Location> below2Set = new HashSet<>();

        for (double x : xVals) {
            for (double z : zVals) {
                Location below = botLoc.clone();
                below.setX(x);
                below.setZ(z);
                below.setY(bot.getLocation().getBlockY());
                for (int i = 0; i < blocksBelow - 1; i++) {
                    below.setY(below.getY() - 1);

                    // Blocks before must all be pass-through
                    Material type = below.getBlock().getType();
                    if (LegacyMats.isSolid(type) || LegacyMats.canStandOn(type))
                        return false;
                    below = below.clone();
                }
                below.setY(bot.getLocation().getBlockY() - blocksBelow);
                below2Set.add(below.getBlock().getLocation());
            }
        }

        // Second block below must have at least one unplaceable block (that is landable)
        boolean nether = bot.getDimension().equals(World.Environment.NETHER);
        Iterator<Location> itr = below2Set.iterator();
        while (itr.hasNext()) {
            Block next = itr.next().getBlock();
            boolean placeable = nether ? LegacyMats.canPlaceTwistingVines(next)
                : LegacyMats.canPlaceWater(next, Optional.absent());
            if (placeable || (!LegacyMats.isSolid(next.getType()) && !LegacyMats.canStandOn(next.getType())))
                itr.remove();
        }

        // Clutch
        if (!below2Set.isEmpty()) {
            // Check back with the bot to make sure we're actually allowed to be THIS GOOD at the game
            if (!bot.calcCanFallClutch())
                return false;

            List<Location> below2List = new ArrayList<>(below2Set);
            below2List.sort((a, b) -> {
                Block aBlock = a.clone().add(0, 1, 0).getBlock();
                Block bBlock = b.clone().add(0, 1, 0).getBlock();
                if (aBlock.getType().isAir() && !bBlock.getType().isAir())
                    return -1;
                if (!bBlock.getType().isAir() && aBlock.getType().isAir())
                    return 1;
                return Double.compare(BotUtils.getHorizSqDist(a, botLoc), BotUtils.getHorizSqDist(b, botLoc));
            });

            Location faceLoc = below2List.get(0);
            Location loc = faceLoc.clone().add(0, 1, 0);
            if (LegacyMats.UNBREAKABLE.contains(loc.getBlock().getType()))
                return false;
            bot.faceLocation(faceLoc);
            bot.look(BlockFace.DOWN);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                bot.faceLocation(faceLoc);
            }, 1);

            // Set the delay!!
            bot.setFallClutchDelay();

            // System.out.println("tryPreMLG() block place");
            Material buildingBlock = bot.getBuildingBlock();
            bot.punch();
            bot.setItem(new ItemStack(buildingBlock));
            loc.getBlock().setType(buildingBlock);
            Sound placeSound = loc.getBlock().getBlockSoundGroup().getPlaceSound();
            for (Player p : Bukkit.getOnlinePlayers())
                if (!PlayerUtils.isBot(p))
                    p.playSound(loc, placeSound, SoundCategory.BLOCKS, 1, 1);

            // I (noodle) am just making a guess here to say that this is supposed to return true here
            // because otherwise there's only one return statement and it's always false.
            return true;
        }

        return false;
    }

    public void clutch(Terminator bot, Location targetLoc) {
        // I believe this block clutches in the air if it's falling off of
        // something and doesn't want to fall?
        if (!bot.calcCanPlaceBlock())
            return;
            
        Location botLoc = bot.getLocation();

        if (targetLoc.getBlockY() < botLoc.getBlockY())
            return;

        Material type = botLoc.clone().add(0, -1, 0).getBlock().getType();
        Material type2 = botLoc.clone().add(0, -2, 0).getBlock().getType();

        if (!(LegacyMats.CANT_PLACE_BLOCKS_ADJ_TO.contains(type) && LegacyMats.CANT_PLACE_BLOCKS_ADJ_TO.contains(type2))) return;

        Location loc = botLoc.clone().add(0, -1, 0);

        if (LegacyMats.UNBREAKABLE.contains(loc.getBlock().getType()))
            return;

        Set<Block> face = new HashSet<>(Arrays.asList(
                loc.clone().add(1, 0, 0).getBlock(),
                loc.clone().add(-1, 0, 0).getBlock(),
                loc.clone().add(0, 0, 1).getBlock(),
                loc.clone().add(0, 0, -1).getBlock()
        ));

        Location at = null;
        for (Block side : face) {
            if (!LegacyMats.CANT_PLACE_BLOCKS_ADJ_TO.contains(side.getType())) {
                at = side.getLocation();
            }
        }

        if (at != null) {
            agent.slow.add(bot);
            agent.noFace.add(bot);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                bot.stand();
                agent.slow.remove(bot);
            }, 12);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                agent.noFace.remove(bot);
            }, 15);

            Location faceLoc = at.clone().add(0, -1.5, 0);

            bot.faceLocation(faceLoc);
            bot.look(BlockFace.DOWN);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                bot.faceLocation(faceLoc);
            }, 1);

            bot.setBlockDelay();

            // System.out.println("clutch() block place");
            Material buildingBlock = bot.getBuildingBlock();
            bot.punch();
            bot.sneak();
            bot.setItem(new ItemStack(buildingBlock));
            loc.getBlock().setType(buildingBlock);
            Sound placeSound = loc.getBlock().getBlockSoundGroup().getPlaceSound();
            for (Player p : Bukkit.getOnlinePlayers())
                if (!PlayerUtils.isBot(p))
                    p.playSound(loc, placeSound, SoundCategory.BLOCKS, 1, 1);
        }
    }
}
