package net.nuggetmc.tplus.bot.stats;

public class StatHealth extends BotStat {
    @Override
    public int getMaxLevel() { return 4; }

    // Seconds it takes to regen half a heart
    // (Goes from 30 seconds to 3 seconds. Honestly shouldn't make that big of a difference
    //  in a battle, but it certainly will during a chase)
    public float getRegenTime() { return 30f - levelFactorf() * 27f; }
}
