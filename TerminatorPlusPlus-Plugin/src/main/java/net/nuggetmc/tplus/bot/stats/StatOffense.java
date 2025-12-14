package net.nuggetmc.tplus.bot.stats;

public class StatOffense extends BotStat {
    @Override
    public int getMaxLevel() { return 9; }
    @Override
    public int getWeight() { return 1_100 - (int)(levelFactor() * 850); }
    
    public byte getBaseAttackDelay() {
        // Max delay is only ~1.5 seconds, and doesn't go down that much with level
        // because the attacks get more powerful with level so it's dangerous as hell
        return (byte)Math.ceil((1.0 - levelFactor()) * 30);
    }
    public double getAxeChanceAsBaseWeapon() { return Math.max(0.0, (levelFactor() - 0.25) * 0.3); }
    public double getAxeChanceAgainstShield() { return 0.025 + levelFactor() * 0.225; }
    public int getShieldCountToUseAxe() { return (int)Math.round(2 + (3 * (1.0 - levelFactorf()))); }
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
}
