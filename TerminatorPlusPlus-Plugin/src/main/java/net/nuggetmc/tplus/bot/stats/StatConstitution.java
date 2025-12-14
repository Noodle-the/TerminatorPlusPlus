package net.nuggetmc.tplus.bot.stats;

import net.nuggetmc.tplus.api.utils.MathUtils;

public class StatConstitution extends BotStat {
    @Override
    public int getMaxLevel() { return 4; }
    @Override
    public int getWeight() { return 650 - (int)(levelFactor() * 300); }

    public float getRegenPerTick(int notInCombatTicks) {
        return
            // Base regen:
            // (30 to 5 seconds per half heart)
            // (not too OP, but might give a slight edge in battle)
            (1f / (30f - levelFactorf() * 25f)) / 20f +
            // Non-combat regen:
            // (starts from 6 secs of not getting hit, max calculate above)
            // (actual value is always constant, 1.5 half-hearts per second)
            (float)MathUtils.remapI(
                notInCombatTicks,
                120,
                // Time for max regen goes from 70 seconds to 30
                (int)Math.ceil((1.0 - this.levelFactor()) * 800) + 600,
                0.0, 1.5 / 20.0);
    }

    // Chances of doing stuff that saves it
    public double getPotionFireResChance() { return levelFactor() * 0.6 + 0.4; }
    public double getPotionWaterBreathChance() { return levelFactor() * 0.625 + 0.33; }
}
