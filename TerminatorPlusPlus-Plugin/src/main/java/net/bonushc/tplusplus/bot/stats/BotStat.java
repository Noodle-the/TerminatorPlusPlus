package net.bonushc.tplusplus.bot.stats;

// import java.util.function.Consumer;

public abstract class BotStat {
    public abstract int getMaxLevel();
    // Weight when randomizing stats, updated every time level is changed.
    // (Default at level 0 is ~1,000)
    public abstract int getWeight();

    protected int level;
    
    public BotStat() {
        this.level = 0;
    }

    public final boolean isMaxLevel() { return this.level >= getMaxLevel(); }
    public final void incrementLevel() { this.level = Math.min(this.level + 1, getMaxLevel()); }
    public final int getLevel() { return this.level; }
    public final void setLevel(int newLevel) { this.level = Math.max(newLevel, 0); }
    public final double levelFactor() { return (double)this.level / getMaxLevel(); }
    public final float levelFactorf() { return (float)this.level / getMaxLevel(); }

    // private final Consumer<Integer>[] updateFuncs;
    // protected BotStat(Consumer<Integer>[] updateFuncs)
    // {
    //     this.updateFuncs = updateFuncs;
    //     this.level = 0;
    // }

    // public final void recalcVariables() {
    //     if (updateFuncs == null)
    //         return;
    //     Integer levelButAnObject = this.level;
    //     for (int i = 0; i < updateFuncs.length; i++)
    //         updateFuncs[i].accept(levelButAnObject);
    // }
    // well these things don't work because you can't invoke member variables in a call to a constructor(?)
}
