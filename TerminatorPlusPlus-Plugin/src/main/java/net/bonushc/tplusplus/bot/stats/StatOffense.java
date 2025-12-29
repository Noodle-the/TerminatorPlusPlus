package net.bonushc.tplusplus.bot.stats;

import net.bonushc.tplusplus.api.Terminator;

public class StatOffense extends BotStat {
    @Override
    public int getMaxLevel() { return 9; }
    @Override
    public int getWeight() { return 1_100 - (int)(levelFactor() * 850); }
    
    // Melee attacks
    public int getBaseAttackDelay() {
        // Max delay is only 2 seconds, and doesn't go down that much with level
        // because the attacks get more powerful with level so it's dangerous as hell
        return (int)Math.ceil(10 + (1.0 - levelFactor()) * 30);
    }
    public double getAxeChanceAsBaseWeapon() { return Math.max(0.0, (levelFactor() - 0.25) * 0.3); }
    public double getAxeChanceAgainstShield() { return 0.0375 + levelFactor() * 0.2125; }
    public int getShieldCountToUseAxe() { return 2 + (int)Math.round(2 * (1.0 - levelFactorf())); }
    public double getBaseWhiffAttackChance() {
        // Should be pretty low I'm thinking
        return (1.0 - levelFactor()) * 0.05;
    }
    public double getDynamicWhiffAttackChance() {
        // This one only gains its full value if the player is sprinting perpendicular to the bot
        // (rarely fully met)
        // Also it's added to the base chance
        return 0.1 + (1.0 - levelFactor()) * 0.35;
    }
    public double getPyromaniacLavaBucketChance() {
        // Only becomes a threat at higher levels, and not even that common at that
        return Math.max(0.0, (levelFactor() - 0.4) * 0.515);
    }
    public double getSummonerBreezeChance() {
        // Just makes it much rarer to do a ranged attack when the player is almost dead
        // to make it a little easer; i.e. to fake clutches
        return Math.max(0.0, levelFactor() * 1.2 - 0.2) * 0.125;
    }
    public double getRangedSucceedChance(double playerHealthProportion) {
        // Just makes it much rarer to do a ranged attack when the player is almost dead
        // to make it a little easer; i.e. to fake clutches
        return Math.min(1.0, 0.009 + 4.0 * Math.pow(playerHealthProportion, 2.5));
    }
    public double getRangerFireworkCrossbowRatio() {
        // They (try) to use firework crossbows more at higher levels
        // (even though it's probably always a strategically awful decision)
        return Math.max(0.0, 0.075 + (Math.pow(levelFactor(), 0.7) + 0.4425));
    }
    public int getFireworkCrossbowBaseCharges() {
        // So they don't instakill you before you even have armor
        // but yeah this gets pretty darn scary
        return 2 + Math.round((float)levelFactor() * 4f);
    }
    public double getSpecialArrowChance(Terminator.Panache panache, boolean isCrossbow) {
        // Pretty rare for normal bots, pretty likely at high levels for rangers
        // Also slightly higher chance for crossbows, because of the longer charge time
        double baseChance = panache.equals(Terminator.Panache.Ranger)
            ? 0.1 + levelFactor() * 0.23333
            : 0.025 + levelFactor() * 0.10833;
        return isCrossbow ? baseChance * 1.5 : baseChance;
    }
    /** specifically when choosing a type of slowness arrow to shoot */
    public double getTurtleMasterArrowChance() {
        return 0.15 + levelFactor() * 0.625;
    }

    // Ranged attacks
    public int getRangedAttackDelay() {
        // Min is about 6 seconds, max is like 14
        // (lowered a LOT if the bot is circumstantially meant to do it more)
        return (int)Math.ceil(120 + (1.0 - levelFactor()) * 160);
    }
    public int getExtraProjectileChargeTime() {
        // Not a huge deal but it makes that slight difference in moment-to-moment combat
        return (int)Math.ceil((1.0 - levelFactor()) * 8);
    }
    public double getMaxProjectileSpread() {
        return Math.toRadians((1.0 - levelFactor()) * 3.0 + 0.25);
    }

    // Non-Ranged Alt-Attacks
    public int getNonRangedAltAttackDelay() {
        // Min is about ~16 seconds, max is like ~26
        return 320 + (int)Math.ceil((1.0 - levelFactor()) * 200);
    }
    public int getTNTAttackWeight() {
        // Compared to ~1000 for no action being considered
        return 3 + (int)(levelFactor() * 23.0);
    }
    public int getTicksBetweenPlacingAndIgnitingAttackTNT() {
        // Descriptive is *exactly* how I like it.
        return Math.max(4, 3 + (int)Math.ceil((1.0 - levelFactor()) * 14.0 + Math.random() * 6.0));
    }
}
