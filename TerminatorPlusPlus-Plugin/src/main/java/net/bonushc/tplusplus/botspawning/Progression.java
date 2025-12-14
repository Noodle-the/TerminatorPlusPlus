package net.bonushc.tplusplus.botspawning;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.Material;

import net.bonushc.tplusplus.TerminatorPlusPlus;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;

public final class Progression {
    private static int mi = 0;
    public static enum Milestone {
        Begin           (mi++, 0.125),
        Time10Mins      (mi++, 0.175),
        IronArmor       (mi++, 0.25),
        Time20Mins      (mi++, 0.32),
        Diamonds        (mi++, 0.375),
        Time30Mins      (mi++, 0.4375),
        Time40Mins      (mi++, 0.5),
        Time50Mins      (mi++, 0.525),
        Enchanted       (mi++, 0.575),
        Head1           (mi++, 0.625),
        Head2           (mi++, 0.725),
        NetherEntered   (mi++, 0.925),
        Head3           (mi++, 1.0),
        Head4           (mi++, 1.0),
        RaidStarted     (mi++, -1.0), // don't spawn any naturally here!
        RaidCompleted   (mi++, -1.0); // you killed them all!

        private double difficulty;
        private int priority;
        Milestone(int priority, double difficulty) {
            this.priority = priority;
            this.difficulty = difficulty;
        }
        public double getLevel() {return this.difficulty; }

        public static class MilestoneComparator implements Comparator<Milestone> {
            public int compare(Milestone m1, Milestone m2) {
                if (m1.priority < m2.priority) return -1;
                if (m1.priority > m2.priority) return 1;
                return 0;
            }
        }
        public static class MilestoneComparatorReverse implements Comparator<Milestone> {
            public int compare(Milestone m1, Milestone m2) {
                if (m1.priority > m2.priority) return -1;
                if (m1.priority < m2.priority) return 1;
                return 0;
            }
        }
    }
    public final static Milestone[] MILESTONES = Milestone.values();

    public final static Set<Material> IRON_ARMOR_OR_BETTER = Set.of(
        Material.IRON_HELMET,
        Material.IRON_CHESTPLATE,
        Material.IRON_LEGGINGS,
        Material.IRON_BOOTS,
        Material.DIAMOND_HELMET,
        Material.DIAMOND_CHESTPLATE,
        Material.DIAMOND_LEGGINGS,
        Material.DIAMOND_BOOTS,
        Material.NETHERITE_HELMET,
        Material.NETHERITE_CHESTPLATE,
        Material.NETHERITE_LEGGINGS,
        Material.NETHERITE_BOOTS
    );

    private PriorityQueue<Milestone> passedMilestones;
    private Boolean[] headPlacementGraceUsed;

    public Progression(int headCount) {
        this.passedMilestones = new PriorityQueue<Milestone>(MILESTONES.length, new Milestone.MilestoneComparatorReverse());
        this.headPlacementGraceUsed = new Boolean[headCount];
        for (int i = 0; i < this.headPlacementGraceUsed.length; ++i)
            this.headPlacementGraceUsed[i] = false; // it's already initialized :)
    }

    public boolean hasPassedMilestone(Milestone m) {
        return passedMilestones.contains(m);
    }
    public boolean removeMilestone(Milestone m) {
        boolean removed = passedMilestones.remove(m);
        if (removed) {
            String message = "Milestone \"" + m.name() + "\" has been removed";
            if (TerminatorPlusPlus.isDebugVerbosity(1))
                Bukkit.broadcast(Component.text(ChatColor.RED + message));
            TerminatorPlusPlus.log(Level.INFO, message);
        }
        return removed;
    }
    /** @return true if milestone passed for the first time */
    public boolean passMilestone(Milestone m) {
        if (passedMilestones.contains(m))
            return false;
        passedMilestones.offer(m);
        String message = "Milestone \"" + m.name() + "\" has been passed";
        if (TerminatorPlusPlus.isDebugVerbosity(1))
            Bukkit.broadcast(Component.text(ChatColor.GREEN + message));
        TerminatorPlusPlus.log(Level.INFO, message);
        return true;
    }
    public void resetMilestones() {
        if (!passedMilestones.isEmpty()) {
            String message = "Milestones have been reset (" + passedMilestones.size() + " removed)";
            if (TerminatorPlusPlus.isDebugVerbosity(1))
                Bukkit.broadcast(Component.text(ChatColor.RED + message));
            TerminatorPlusPlus.log(Level.INFO, message);
        }
        passedMilestones.clear();
    }
    
    public boolean checkHeadGraceUsed(int hIndex) {
        if (hIndex < 0 || hIndex >= headPlacementGraceUsed.length)
            return false;
        return headPlacementGraceUsed[hIndex];
    }
    public void setHeadGraceUsed(int hIndex) {
        if (hIndex < 0 || hIndex >= headPlacementGraceUsed.length)
            return;
        String message = "Bot spawning grace period for head #" + (hIndex + 1) + " has been activated";
        if (TerminatorPlusPlus.isDebugVerbosity(1))
            Bukkit.broadcast(Component.text(ChatColor.GREEN + message));
        TerminatorPlusPlus.log(Level.INFO, message);
        headPlacementGraceUsed[hIndex] = true;
    }
    public void resetHeadGrace(int hIndex) {
        if (hIndex < 0 || hIndex >= headPlacementGraceUsed.length)
            return;
        headPlacementGraceUsed[hIndex] = false;
    }
    public void resetHeadGraces() {
        for (int i = 0; i < headPlacementGraceUsed.length; ++i)
            headPlacementGraceUsed[i] = false;
    }

    public void resetAll() {
        resetMilestones();
        resetHeadGraces();
    }

    public double getDifficultyFactor() {
        if (passedMilestones == null || passedMilestones.size() == 0)
            return 0.0;
        return passedMilestones.peek().getLevel();
    }
}
