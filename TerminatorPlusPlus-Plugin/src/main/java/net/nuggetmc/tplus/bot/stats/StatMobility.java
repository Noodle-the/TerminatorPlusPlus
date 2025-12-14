package net.nuggetmc.tplus.bot.stats;

public class StatMobility extends BotStat {
    @Override
    public int getMaxLevel() { return 9; }
    @Override
    public int getWeight() { return 900 - (int)(levelFactor() * 725); }

    // Movement stuff
    public double getBaseSpeedMultiplier() {
        // From 95% to like 107%? idk it's crazy when they're fast
        return levelFactor() * 0.12 + 0.95;
    }
    public double getAtypicalMovementSpeed() {
        // typical walking speed is ~0.4 I believe.
        return levelFactor() * 0.225 + 0.3;
    }
    
    // Tick delays
    public int calcRandomizedBlockDelay() {
        return (int)Math.ceil(
            // Delay mostly based upon level
            // max delay is only about 1 second, they need to build kinda fast
            35.0 - levelFactor() * 29.0 +
            // Also add some randomization, just for fun!
            // at max, only changes it by a little over a second in either direction
            (Math.random() * 2.0 - 1.0) *
            ((1.0 - levelFactor()) * 30.0)
            );
    }
    public int calcRandomizedFallClutchDelay() {
        return (int)Math.ceil(
            // Delay mostly based upon level
            // max typical delay is 4 seconds, which should hopefully give
            // enough time to juke them out and maybe kill them from fall damage?
            //  also the randomization of this and the chance helps too
            (1.0 - levelFactor()) * 80 +
            // Also add some randomization, just for fun!
            // (this can only add to the delay)
            Math.random() *
            ((1.0 - levelFactor()) * 35.0)
            );
    }
    public int calcRandomizedExtinguishSelfDelay() {
        return (int)Math.ceil(
            // Delay mostly based upon level
            // max typical delay is 4 seconds, which should hopefully give
            // enough time to juke them out and maybe kill them from fall damage?
            //  also the randomization of this and the chance helps too
            (1.0 - levelFactor()) * 80 +
            // Also add some randomization, just for fun!
            // (this can only add to the delay)
            Math.random() *
            ((1.0 - levelFactor()) * 35.0)
            );
    }
    public int calcRandomizedJumpDelay() {
        return (int)Math.ceil(
            // Delay mostly based upon level
            10 + (1.0 - levelFactor()) * 12 +
            // Also add some randomization, just for fun!
            // (max ranges half a second in either direction)
            (Math.random() * 2.0 - 1.0) *
            ((1.0 - levelFactor()) * 10.0)
            );
    }
    public int calcRandomizedPearlDelay() {
        return Math.max(100, (int)Math.ceil(
            // Delay mostly based upon level
            // from 
            200 + (1.0 - levelFactor()) * 1_200 +
            // Also add A LOT of randomization
            // (max ranges 12 seconds in either direction)
            (Math.random() * 2.0 - 1.0) * 240
            ));
    }

    // Probabilities/chances
    public double getBaseFallClutchChance() {
        // Chance ranges from 20% to 100%
        return levelFactor() * 0.8 + 0.2;
    }
    public double getBaseExtinguishSelfChance() {
        // Chance ranges from 17.5% to 90%
        return levelFactor() * 0.725 + 0.175;
    }
    // When it's right up next to the target
    public double getBaseJumpChanceNear() {
        // Chance ranges from 10% to 40%
        // note that these are low because they are run ~20 times a second
        return levelFactor() * 0.40 + 0.10;
    }
    // this is, like, really far away (20 blocks or so :D)
    public double getBaseJumpChanceFar() {
        // Chance ranges from 35% to 75%
        //           ^^^--->                           ^^^
        return levelFactor() * 0.40 + 0.35;
    }
    public double getBasePlaceBlockChance() {
        // Chance ranges from 20% to 65%
        // note that these are (kinda) low because they are (often) run ~20 times a second
        return levelFactor() * 0.45 + 0.2;
    }
    public double getPearlChance() {
        // Chance ranges from 2.5% to 10%
        // note that these are (kinda) low because they are (often) run ~20 times a second
        return levelFactor() * 0.1 + 0.025;
    }

    // Misc
    public double calcPearlSpread() {
        return Math.toRadians(5.0 + (1.0 - levelFactor()) * 15.0);
    }
    public double calcPearlDropChance() {
        return .015 + levelFactor() * .055;
    }
}
