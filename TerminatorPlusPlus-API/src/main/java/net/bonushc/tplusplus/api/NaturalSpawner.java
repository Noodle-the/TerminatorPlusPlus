package net.bonushc.tplusplus.api;

import org.bukkit.Location;

public interface NaturalSpawner {
    
    public boolean isNatSpawningEnabledAndUnpaused();
    public boolean isNatSpawningDisabledOrPaused();

    public boolean isNatSpawningEnabled();
    public void setNatSpawningEnabled(boolean val);

    public boolean isNatSpawningPaused();
    public void setNatSpawningPaused(boolean val);

    public double getSpawningMultipler();
    public void setSpawningMultipler(double val);

    public int tickTilNextTroupe();
    public void setTicksTilNextTroupe(int ticks);
    public void resetTicksTilNextTroupe();

    public void initiatePlayerRaid(Location center);
    public void resetPlayerRaids();
    public void fastForwardPlayerRaids();
}
