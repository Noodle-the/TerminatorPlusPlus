package net.bonushc.tplusplus.bot.stats;

import net.bonushc.tplusplus.api.utils.MathUtils;

public class StatConstitution extends BotStat {
    @Override
    public int getMaxLevel() { return 4; }
    @Override
    public int getWeight() { return 650 - (int)(levelFactor() * 300); }

    // 1 is max detail, 0 is really low/far away
    public float getBaseRegenPerTick(float LOD_level) {
        return
            // Base, always happening regen:
            // (30 to 5 seconds per half heart)
            // (not too OP, but might give a slight edge in battle)
            (1f / (30f - levelFactorf() * 25f) +
            // Extra regen for low level of detail/far bots:
            // (Max is over half a heart per second)
            // (they need to stay healthy when they're not near the player!)
            (1f - LOD_level) * 1.25f)
            / 20f; // <-- to make it per-tick
    }
    public float getOutOfCombatRegenPerTick(int safeTicks) {
        return
            // (starts from 6 secs of not getting hit, max calculate above)
            // (actual value is always constant, 1.5 half-hearts per second)
            (float)MathUtils.remapI(
                safeTicks,
                120,
                // Time for max regen goes from 70 seconds to 30
                (int)Math.ceil((1.0 - this.levelFactor()) * 800) + 600,
                0.0, 1.5 / 20.0
            );
    }

    // Chances of doing stuff that saves it
    public double getPotionFireResChance() { return levelFactor() * 0.6 + 0.4; }
    public double getPotionWaterBreathChance() { return levelFactor() * 0.625 + 0.33; }

    // (Non-vital) potion values
    public int getNonVitalPotionDelay() {
        // Ranges from 15 seconds to 65
        return 1_300 - (int)Math.floor(this.levelFactor() * 1_000);
    }
    public double getNonVitalPotionChance() {
        // This happens just about every tick so it's pretty low
        return 0.03 + this.levelFactor() * 0.1;
    }
}
