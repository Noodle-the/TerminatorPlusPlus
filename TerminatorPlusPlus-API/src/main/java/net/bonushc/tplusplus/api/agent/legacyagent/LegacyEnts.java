package net.bonushc.tplusplus.api.agent.legacyagent;

import org.bukkit.entity.EntityType;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class LegacyEnts {
    public static final Set<EntityType> WANTS_TO_FIGHT = new HashSet<>(Arrays.asList(
        // Some passive creatures, because why not
        EntityType.COW,
        EntityType.CHICKEN,
        EntityType.MOOSHROOM,
        EntityType.PIG,
        EntityType.SHEEP,
        EntityType.SALMON,
        EntityType.COD,
        EntityType.TROPICAL_FISH,
        EntityType.SQUID,
        EntityType.GLOW_SQUID,
        EntityType.RABBIT,
        EntityType.BAT, // this is funny, I think
        EntityType.ARMADILLO,
        // Some "neutral" mobs
        EntityType.LLAMA,
        EntityType.SNOW_GOLEM,
        EntityType.PIGLIN,
        EntityType.DROWNED, // why is this neutral?
        EntityType.SPIDER,
        // A lot of (not too dangerous) hostile mobs
        EntityType.BOGGED,
        EntityType.ENDERMITE,
        EntityType.GUARDIAN, // this one could be funny
        EntityType.HUSK,
        EntityType.MAGMA_CUBE,
        // EntityType.PILLAGER, // no... they're on the same team...
        EntityType.SKELETON,
        EntityType.SLIME,
        EntityType.STRAY,
        EntityType.ZOMBIE,
        EntityType.ZOMBIE_VILLAGER
    ));
    public static final Set<EntityType> FIGHTS_BACK = new HashSet<>(Arrays.asList(
        EntityType.PUFFERFISH,
        EntityType.BEE,
        EntityType.DOLPHIN,
        EntityType.DROWNED,
        EntityType.ENDERMAN,
        EntityType.FOX,
        EntityType.GOAT,
        EntityType.IRON_GOLEM,
        EntityType.LLAMA,
        EntityType.PANDA,
        EntityType.PIGLIN,
        EntityType.POLAR_BEAR,
        EntityType.SPIDER,
        EntityType.TRADER_LLAMA,
        EntityType.WOLF,
        EntityType.ZOMBIFIED_PIGLIN,
        EntityType.BLAZE,
        EntityType.BOGGED,
        EntityType.BREEZE,
        // EntityType.CREAKING,
        EntityType.CREEPER,
        EntityType.ELDER_GUARDIAN,
        EntityType.ENDERMITE,
        EntityType.EVOKER,
        EntityType.GHAST,
        EntityType.GUARDIAN,
        EntityType.HOGLIN,
        EntityType.HUSK,
        EntityType.MAGMA_CUBE,
        EntityType.PHANTOM,
        EntityType.PIGLIN_BRUTE,
        EntityType.PILLAGER,
        EntityType.RAVAGER,
        EntityType.SHULKER,
        EntityType.SILVERFISH,
        EntityType.SKELETON,
        EntityType.SLIME,
        EntityType.STRAY,
        EntityType.VEX,
        EntityType.VINDICATOR,
        EntityType.WARDEN,
        EntityType.WITCH,
        EntityType.WITHER_SKELETON,
        EntityType.ZOGLIN,
        EntityType.ZOMBIE,
        EntityType.ZOMBIE_VILLAGER,
        EntityType.ENDER_DRAGON,
        EntityType.WITHER,
        EntityType.GIANT,
        EntityType.ILLUSIONER,

        EntityType.PLAYER // don't forget this one!
    ));
    public static final Set<EntityType> FIRE_PROOF = new HashSet<>(Arrays.asList(
        EntityType.STRIDER,
        EntityType.ZOMBIFIED_PIGLIN,
        EntityType.BLAZE,
        // EntityType.CREAKING,
        EntityType.MAGMA_CUBE,
        EntityType.WARDEN,
        EntityType.WITHER_SKELETON,
        EntityType.ZOGLIN,
        EntityType.ENDER_DRAGON,
        EntityType.WITHER
    ));
}
