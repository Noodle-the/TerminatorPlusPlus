package net.nuggetmc.tplus.extras;

import java.util.Random;

public class NamingHelper {
    public class NamePair {
        public String displayName;
        public String skinName;
        
        public NamePair()
        {
            this(null, null);
        }
        public NamePair(String display)
        {
            this(display, display);
        }
        public NamePair(String display, String skin)
        {
            displayName = display;
            skinName = skin;
        }
    }
    private final NamePair[] usableNamePairs;
    private final String[] backupSkinNames;
    private int namePairIndex;
    private int backupSkinIndex;

    public NamingHelper() {
        // Just initialize some constants we'll use later
        backupSkinNames = new String[]
        {
            "In_No_Relation",
            "Notch",
            "Herobrine",
            "Guy",
            "Nappy3",
            "test",
            "idk",
            "NotAPedo",
        };
        ShuffleArray(backupSkinNames);
        backupSkinIndex = 0;
        usableNamePairs = new NamePair[]
        {
            new NamePair("TriforceDeLink"),
            new NamePair("PaddyHarmonica"),
            new NamePair("hitlerguy1488", null),
            new NamePair("Nappy3's Evil Twin", "Nappy3"),
        };
        ShuffleArray(usableNamePairs);
        namePairIndex = 0;
    }

    public NamePair GenerateNewNamePair()
    {
        NamePair pair = new NamePair();

        // Get the display name because it's always defined
        NamePair selectedPair = usableNamePairs[namePairIndex];
        namePairIndex = (namePairIndex + 1) % usableNamePairs.length;
        pair.displayName = selectedPair.displayName;

        // Get a backup name if no skin name was specified
        if (selectedPair.skinName == null)
        {
            pair.skinName = backupSkinNames[backupSkinIndex];
            backupSkinIndex = (backupSkinIndex + 1) % backupSkinNames.length;
        }
        else
        {
            pair.skinName = selectedPair.skinName;
        }

        return pair;
    }
    
    private static void ShuffleArray(Object[] a)
    {
        Random rand = new Random();
        int j;
        Object temp;
        for (int i = 0; i < a.length; i++)
        {
            j = Math.abs(rand.nextInt()) % a.length;
            temp = a[j];
            a[j] = a[i];
            a[i] = temp;
        }
    }
}
