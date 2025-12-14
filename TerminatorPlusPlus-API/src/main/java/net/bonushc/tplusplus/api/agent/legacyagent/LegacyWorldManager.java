package net.bonushc.tplusplus.api.agent.legacyagent;

import org.bukkit.Location;

public class LegacyWorldManager {

    /*
     * This is where the respawning queue will be managed
     */

    public static boolean aboveGround(Location loc) {
        int y = 1;

        while (y < 25) {
            if (!LegacyMats.AIR.contains(loc.clone().add(0, y, 0).getBlock().getType())) {
                return false;
            }

            y++;
        }

        return true;
    }
}
