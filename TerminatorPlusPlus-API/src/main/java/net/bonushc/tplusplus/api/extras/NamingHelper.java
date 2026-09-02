package net.bonushc.tplusplus.api.extras;

import java.util.Map;
import java.util.Arrays;
import java.util.ArrayList;
import static java.util.Map.entry;

import javax.annotation.Nullable;

import net.bonushc.tplusplus.api.utils.MojangAPI;
import net.bonushc.tplusplus.api.utils.ShuffledArray;

public class NamingHelper {
    public static final String NAM_NAP = "Nappy";
    public static final String IGN_NAP = "Nappy3"; // formerly Allah111
    
    public static final String NAM_NOD = "Noodle";
    public static final String IGN_NOD = "In_No_Relation";
    
    public static final String NAM_LEG = "BlueLego";
    public static final String IGN_LEG = "BlueLego_"; // formerly BlueLego510
    
    public static final String NAM_HMY = "Hammy";
    public static final String IGN_HMY = "Monday_________"; // formerly GuyBehindSneaky
    
    public static final String NAM_ZAP = "Zapow";
    public static final String IGN_ZAP = "DaZapow";
    
    public static final String NAM_ORC = "Orca";
    public static final String IGN_ORC = "OrcaHedral";
    
    public static final String NAM_KAM = "Kamil";
    public static final String IGN_KAM = "KingKamil";
    
    public static final String NAM_LIL = "Lilli";
    public static final String IGN_LIL = "Lilli_B";
    
    public static final String NAM_COP = "Copper";
    public static final String IGN_COP = "c0pper";
    
    public static final String NAM_ROY = "BroiledRoily"; // just so it's different
    public static final String IGN_ROY = "Roily";
    
    public static final String NAM_STR = "Strato";
    public static final String IGN_STR = "StratoBlast74";
    
    // pronouns, name, pfp... never changing
    public static final String NAM_TRI = "Tri";
    public static final String IGN_TRI = "TriforceDeLink";
    
    public static final String NAM_ZEK = "Zeke";
    public static final String IGN_ZEK = "EzekielDudeMan";
    
    public static final String NAM_PNG = "Peng";
    public static final String IGN_PNG = "AnAngryPenguin1";
    
    public static final String NAM_ATH = "Aether";
    public static final String IGN_ATH = "AetherKnight64";
    
    public static final String NAM_JAM = "Jam";
    public static final String IGN_JAM = "Jam0799"; // formerly Jam_0800. we're screwed when this gets to 0
    
    public static final String NAM_GST = "Ghost";
    public static final String IGN_GST = "Ghostcowz";
    
    // forgot to add creeper in the season... [amended in the rerecording!]
    public static final String NAM_CRM = "Creeper";
    public static final String IGN_CRM = "Creeperman495";
    
    // same with sentret... it really is the winter of sentret.... [ditto!]
    public static final String NAM_SNT = "Sentret";
    public static final String IGN_SNT = "5entret";
    
    public static final String NAM_KSH = "Kashino";
    public static final String IGN_KSH = "Kashino55";
    
    public static final String NAM_NIK = "Nick";
    public static final String IGN_NIK = "Nyecholas"; // formerly "Sloshy_Comixxx"
    
    public static final String NAM_DAR = "Dario";
    public static final String IGN_DAR = "ddario";
    
    public static final String NAM_WAK = "Walker";
    public static final String IGN_WAK = "wjstie";
    
    public static final String NAM_PAD = "Paddy";
    public static final String IGN_PAD = "PaddyHarmonica";
    
    public static final String NAM_MAR = "Mario";
    public static final String IGN_MAR = "Mariojaymen1";
    
    public static final String NAM_TOL = "Toll";
    public static final String IGN_TOL = "WonderfulToll"; // formerly EnnuiPasquale
    
    public static final String NAM_OZY = "Ozzy";
    public static final String IGN_OZY = "ozzyntoby13";
    
    public static final String NAM_SOD = "Soda";
    public static final String IGN_SOD = "RocketBooster556";
    
    public static final String NAM_LUK = "Luke";
    public static final String IGN_LUK = "Bobblybob";
    
    public static final String NAM_FLT = "Fletchling";
    public static final String IGN_FLT = "FletchlingBird";
    
    public static final String NAM_PEP = "Pepe";
    public static final String IGN_PEP = "DumDumPeeps";
    
    public static final String NAM_NID = "Nidgey";
    public static final String IGN_NID = "Nidgeyy"; // formerly _Nidgey
    
    public static final String NAM__AJ = "AJ";
    public static final String IGN__AJ_SEASON = "Z0tch";
    public static final String IGN__AJ = "JohnC0"; // formerly Z0tch/MrPtezd/Super_Mayrio/BagpipeBovine, etc.
    
    // :\
    public static final String NAM_ELI = "Eli";
    public static final String IGN_ELI = "elisquaredy";
    
    public static final String NAM_CRK = "Crackbox";
    public static final String IGN_CRK = "Crackbox1"; // formerly PolychromePerkeo, crackbox1

    // (space intentionally left blank)
    public static final String NAM_KYR = "Kyrie";
    public static final String IGN_KYR = "Kyrie_Gamin";

    public static final String NAM_MSN = "Mason";
    public static final String IGN_MSN = "masonbozo"; // formerly SnowyPackel
    public static final String ALT_MSN = "masonALTSKINwow"; // because SOMEBODY had to be special...

    public static final ArrayList<String> SEASON_10_PLAYERS = new ArrayList<String>(
        Arrays.asList(NAM_NAP, NAM_NOD, NAM_LEG, NAM_HMY, NAM_CRK, NAM__AJ, NAM_NID, NAM_MSN)
    );

    public static final Map<String, String[]> STATIC_SKINS = Map.ofEntries(
        // Paddy keeps changing skins. GRAHH! The yoshi one will always be your true self!
        entry(IGN_PAD, new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTc0NDU2NDQxMTgyNiwKICAicHJvZmlsZUlkIiA6ICI4YmM4YWRkNDU0Mjk0YTA3OWRkNTcyZjM4MmIzYmExOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJCb29jaWZlciIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mZTYyM2YyMjc4MTFmYTYyY2ZjMDk1MGM5MjZiOThkMmM3YjlkZGIwZmQwMzI3OGNiN2MxZGViNzVkMzdiOTY5IgogICAgfQogIH0KfQ==", "wgB5tVpQuuQ3Qn6DXKElup8M7PndEaQFxKZwTVfvD8eswNrnOY7xITfi7gZMUKoC5xHoUdMuv/Lj+C0iC0CDhqx26nviDIMJqhQ0X5a7ggsGNbFXNPMY+teGOGviGm+BRD9IXkZ2c0c3cAe5HzeOjnNQUMFqmzdZDyVhJ0vE05BT1Df5+5u1rlPnbyV2zcViZEsiV1i5Z1h8s4q3fLHmzxmwfWJRfdk6F9Q4M7FdAN4WD8d9nXnOCqkl0wSTg81hhUGBoVGfI0l2aUvC51/SbUrnTXPVmhWrbDaSnksvVCO0pdrkZXE2uzrLHgXL7mCivAo34lhsR+oSiq5hT+7Z8VXddV65zNMAXDIxFoq/m/IeoAj0f1vexWNBOXnxBVieqtNteJ02lzcrCSx1twWiVCia1PdvAiOKB7DtzbJehHv2Lp+T8wlANK0nFLux4yqbt2JQcByOEhZAqdl8o4BBLNWnwDezHdzWpZ1X7WNjaa+url19LOEANmR9KWlfvTxb6LNw8MJdCDAGz2HAlTho6SqjRF7uovrf/2iKC1SvFwYCkguj5uyDG0Dh+PBSTRtje+60AZwtptesKYQ2QCYu+3aD40t/cJLrKPEYeW2L751lp0SKsbu7rZopUBMNY2uQ1VHefnRQUBwhnX4m57icb9PQn0fLIehM6Y4rRj7n4MY="}),
        // Nidgey changed skins the day of session two for another recording. Everybody say "thanks nidgey!"
        // (not necessary for non-season stuff though)
        // entry(IGN_NID, new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTc0NTAwMjU2MzM0OSwKICAicHJvZmlsZUlkIiA6ICI3NjMyZjA5ZmJhM2M0MDBiODEyOWMzYmVhNTQxNDRlNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJfTmlkZ2V5IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2Q2NTE0NjYyYTVjYjI1NjJmMTI3MjA2ZWM4MWQ1MGJmYzZkMTUwYzc0M2VjMDhhMjlhNzhlZjZmZTYzZTU1ODEiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", "pcIqNwQY2fSJX4unNdLIJEtSIM5tstB2aggUfkczLOUnCYMoBMMv4WTCgBQibfPBA9aYBE7P0SbJt3zeMptAYXt3Abi9Neof3VLZQsk9JX8/xIMtJJb3LMk25qxKClsLbAfmxnuYHKsQZOIqg+Z+Uh2IzPiBB4Hx6uSfDCEz24eSAP6whNcG9OkWR0LImUCdOEiI1QNJ43khzTXL5uR1TRTP4/Dk0W6APBxMVTk1gZdar4vT4eiloseizyvEdFKesosdMi03QkbLvgvnTTiqQxWRYiE776Kl9KOkQtk4g7FE70rUN5aaa9Rf55+03sMyYfmyyE2MsQtcl4yxW/V/fKm5RqWJAvch/dLF2UbcLa3KatNUsWtHtPdgPMXDlYiK1Q2W9kuu1zKqsn9noIRoRTZF9jjm/N1/yMa9NtaNstktJ749EGF6V1NEE8o8NVkC98crnR+1hkzfFULepukaLqTPuKhgD/93xNhgPkstnso+ZUzKtTxZ95s8WJUXXKCem6j6YsYQyB5jKf7+SoqqdvSQ569URiOB1sbpl0IeHwsKgwwB8tNOHDcwpU3yuSqZVQ5H6IbJADKlCRSsB3LBbuc4W5PWuUjxSUz/8To+sPRt8wxjrqdhhXzR0O+3Mv6XzMqYjTCQBDmHi8UEmPsH5A4I7gxZ77wf8tn0JYx9sCA="}),
        entry(ALT_MSN, new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTc2NTk1OTQzNTMxOCwKICAicHJvZmlsZUlkIiA6ICI1OGYzMWRmOGEwZWY0ZGY3ODE1MmY1YjczM2Q4ODQ2MSIsCiAgInByb2ZpbGVOYW1lIiA6ICJGbHVycmJyYWluIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzZiYjU4ZmFjYzJlMmM3ZGQ4ZGFjODNjZDFhOWIxMjE0N2I3ZjI2NzJhMzg0YzNkODRlYjllNDU1Mzg1MjVhNGEiCiAgICB9CiAgfQp9", "UTr8gzOnNNHMA4I56/lPPRFr3rk+Bn3KCTNNe9vCC+gWSSHFzllFZy57PIW+9+zMxCKrwnUkYLY14lYHRqk2GTW5jMM8VceQ7Sl4dz6EI+sQ2eI5v9GcSxbJC5vT0OfBk8oFaXeHo+FoUJ/n1zzCj1zC/Kdqh6jVXC1AK/+6COBikTUIb2Z+ukUNM3WWFAwTUak/nWNbicJHUGs56zZogkQdMRj1t99eqrvFY+Egeo94ITC9bFq1rX9NpFYFeV2dwtUsTVWIG3PWY082dmoBhu4+62e8YwK1BIVPitnBjfHanp3Z9wZxrZpOKXpakjEw+Pi5itHQ28o+Kqe3DPzeYlI5De06CNrznwTuDMHY/ymwzvqL38uOg5m6oOOFH4ipggPCV57iM6XGUc4jCiis9DrvWtnxguy1SiVUN7d84hjAQ5krx444DxBVXf+zVE2mDtJMeMn3wm0RIgHz6/s0VuhHIiyDQj19wZw+N+7zr2LkSS9jgNaikG4yTquKPTjyK4ONOwa/ynOcHIXN+S68ynT8xLW9ryhGqA1eO521Ib/GhD0SAgC69o7Wo3D7Mmjgs2yVbNt1UtPXu1woRT4nTNHHZWSu/lwl2eIk9fnz8fgzsZOdcj2NdjvoM+i5GddQRrDr1wJP/9epqrewwfsBaE3qudmyhHKcSgGagwrfrWc="})
    );

    public static class NamePair {
        private String displayName;
        private String skinName;
        private String[] skinTextures;
        
        private NamePair()
        {
            this(null, null, null);
        }
        private NamePair(String display, String skin, String[] textures)
        {
            // if (display == null)
            //     throw new IllegalArgumentException("Display name cannot be null");
            // if (skin == null && textures == null)
            //     throw new IllegalArgumentException("Skin IGN and overriding skin texture cannot both be null");
            displayName = display;
            skinName = skin;
            skinTextures = textures;
        }

        public static NamePair newWithIGN(String displayAndSkin) {
            return new NamePair(displayAndSkin, displayAndSkin, null);
        }
        public static NamePair newWithIGN(String display, String skin) {
            return new NamePair(display, skin, null);
        }
        public static NamePair newWithTextures(String display, String[] textures) {
            return new NamePair(display, null, textures);
        }

        public String getDisplayName() { return displayName; }
        public void setDisplayName(String newName) { this.displayName = newName; }
        @Nullable
        public String getSkinName() { return skinName; }
        public boolean isSkinSpecifiedByName() { return skinName != null; }
        public String[] getOrGenerateTextures() {
            if (skinTextures != null)
                return skinTextures;

            // Needs a skin name to get the. skin.
            if (skinName == null)
                throw new IllegalArgumentException("Cannot generate skin from null IGN");
            // Special case for static ones
            skinTextures = STATIC_SKINS.getOrDefault(skinName, null);
            // Query mojang servers if texture for IGN is unknown and not overridden
            if (skinTextures == null)
                skinTextures = MojangAPI.getSkin(skinName);
            return skinTextures;
        }

        public void overrideTextures(String[] skinTextures) {
            this.skinTextures = skinTextures;
        }

        public NamePair shallowCopy() {
            return new NamePair(this.displayName, this.skinName, this.skinTextures);
        }
    }
    private final ShuffledArray<PotentialName> usableNames;
    private final ShuffledArray<Object> backupSkins;

    private static class PotentialName {
        public String displayName;
        public String specifiedSkin;
    }
    private static PotentialName entryCombined(String name) {
        var n = new PotentialName();
        n.displayName = name;
        n.specifiedSkin = name;
        return n;
    }
    private static PotentialName entrySeparate(String name, String skin) {
        var n = new PotentialName();
        n.displayName = name;
        n.specifiedSkin = skin;
        return n;
    }
    @SuppressWarnings("unused")
    private static PotentialName entryRandomSkin(String name) {
        var n = new PotentialName();
        n.displayName = name;
        n.specifiedSkin = null;
        return n;
    }

    public NamingHelper() {
        // Just initialize some constants we'll use later
        // (this one is either the username that'll be used for the skin, or the full cached skin "textures" array)
        backupSkins = new ShuffledArray<Object>(new Object[]
        {
            IGN_NOD,
            IGN_LEG,
            IGN_NAP,
            IGN_HMY,
            "Notch",
            // chicken
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0NDY2Mjg2MSwKICAicHJvZmlsZUlkIiA6ICI5MmRlYWZhOTQzMDc0MmQ5YjAwMzg4NjAxNTk4ZDZjMCIsCiAgInByb2ZpbGVOYW1lIiA6ICJNSEZfQ2hpY2tlbiIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS85MTZiOGU5ODM4OWM1NDFiYjM2NDUzODUwYmNiZDFmN2JjNWE1N2RhNjJkY2M1MDUwNjA0MDk3MzdlYzViNzJhIgogICAgfQogIH0KfQ==", "kUAF6KT6gq88YQPVDHpEktiWMWKY6BxswDh/efyP4JYzWvuAXbSjav90ZcIkGtHFKswUq1s8K50G8zUF1OWlb2Qk0zri7FdGhg+5Gfq0XWRYeXvRsRn0s1IrC3yeu4pl1Upg6YuzW+nRuVnupoxjSP6S6L2lnDxFZRS2GZsoq/ahU7QYriWngD5uHhlrcMjxXYs15pLoRq6xvQ/RJNoCtRur7sFul3f177nhkNr1t5tmrw0SeBitjx7EGEMRoW6bPhewtoNdIwgGfKRIv3zayXc0c44xKKKZJEdGq8ZyIEMeIGRdHEri0cD8yrW6JcE3eW2hwGSfSnen+ZEwYxLO9b9taqPgXImuksMMuTiRineMcWI6IWGXTFiB486CFRG2Ne3JI3YsczW7Tik9bLiOtIX3jLtHndmtEeAp1QIM5pLIr8w+MpJgqokLCimam4pCfE+8ezxq3mlCjkkyHdtSLK7Huf7AaPuzXn4kAzIuDPwB2QwoCecwOePoY9lwC41Ie3aFT5QIDrqRTGILMzb4ERgYxt0ehM8oj4jL4W97fsLXJa8coCqKp+RLrmnljY1/f+KuQLuwvm5rR2jdtylpxNfxDAqykQswIVCfl0WrqZUASQgkWerLailfb/KHZYWNodx494sJCZyrKtW5WXcorropmGBRmKcNsLeB1Qb/WG0="},
            // zombie
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0NDY4OTEyMCwKICAicHJvZmlsZUlkIiA6ICJkYWNhMmMzZDcxOWI0MWY1YjYyNGU0MDM5ZTZjMDRiZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJNSEZfWm9tYmllIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2Q5N2U0MjU5Mzc5YTA2ZjI0ODQzYzFiYjQyZjJkZjM1YzEzZjgwMWFkMDc5ZjcxNWJkZWQ0ODhkYjhmNTdjMyIKICAgIH0KICB9Cn0=", "i27tXnZaPA5plTaAhkgph+yg/O2+yLBOjlNi1ToxUpddPtjOYoIT4QH1IX5mg3eXeH2nEOLxY8r72l2xnwd9zjVzJi3TIFiwzcwGc8I+twIAk5dmLIWuDJxepVhBV3e0Dj1MNJuRLuyTD5Jt5SXPhDbGDGWIgArWMp2yGeDh/gJiNuSi0pVzvQ78yKJi8FEnbFBYK/ADhUA31lFnnOreXRIbNcPbMzEqyr1usT1vUSuHisaIY5GuG+/W/3tZ/q1nkZY1DuDcvubBRjESJZ3BrmAXMlZ/64+dcy2C12O3iJlPABXB7BDSoOOv5VSh8S4GKkIZtyLRjW1tSPpDo+eJP5Wd3FEQm/nwOn3ESuQdgEmfVZrS8dJD5ZESTerDPbuHD35THyjDyCvGC6naxCu2NJSDLh2f+iDaJzB6vANMgA7AIdchHESiAVlC4aj7PYKHQzQ3Q6Uv0yaKlQDz2Fv0/SA/91wYNzjtjebBw7/MylvZ80H0GleNZUC5JOrpkf0wRXqlsPOgoopceNgq4v4dDsmYg/clGLC+toZ2Ctx2IGaIVmcpgk58uiHFF1vNIkxWr1fR4qbFl7u6Y3sv/kUiWT5OXImOCh6b9h26pFs392eJb7jDibJdeXYcAkJnHAYprh/ihVP7khi2n8ROdMThdVCQspSPkopUSY3wQxUq1lE="},
            // villager
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0NDcwMDk3MSwKICAicHJvZmlsZUlkIiA6ICJiZDQ4MjczOTc2N2M0NWRjYTFmOGMzM2M0MDUzMDk1MiIsCiAgInByb2ZpbGVOYW1lIiA6ICJNSEZfVmlsbGFnZXIiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjRiZDgzMjgxM2FjMzhlNjg2NDg5MzhkN2EzMmY2YmEyOTgwMWFhZjMxNzQwNDM2N2YyMTRiNzhiNGQ0NzU0YyIKICAgIH0KICB9Cn0=", "a5T9+E9eiJZxX3QOmzDg6LLIJE6VZj/qLzyBvYxLrzN9vcZJeRYmihoVUFlwBCA/sIxVU/XdYeiA1h5LU6OCNwBuXmHLNx+L20VNSwrdliITgZKg1287lamN/Kne+XPSKjotMTSfwysScZOWg5d9GA9KYQBBmeOLEJEGizw0z0Q/Liwkj0+G+5ckpiCkuj59XHOSvAMIQQ57jwb+OQjXzYW5v4HTgc6z2wXXYT0iCngf1A6LSoHzPcl1NGOLE1X+yFn3L8W4AFcwmFXO3SJtbDZg5CtqwgUdh8UsswquEtAlKDPKPVc9g5dANyHgxGHE1gbmm6Dzb6naKj8N9JJ1LNilKzltWxOKygM/w0sBLFRH6uALUkbyeCUmLLT5JU0C5kwMP2ipLg7yeNxD6hhzsi//4f/zqMU7xtg9spL32LWXfDD4n01/u7kNIzOeF8NmX97qGlk2JGJDnmk60awc1f57E/1j4nkzRslOj7xRHpRB5qmqHg9fl9qHQ4x+VRxxY8z7UvpOJZPILuZ/URo06gZFUBAzdvhPDwdA7jmKPynCnEA99m1/aF0ZoAOMvbDLFxPNmn14MjNSuuJurosIEGizp/0lfdLREd/qpFXr0Ld/IG9rQxv+DG9VSMEtnffsFYXo1FgZs+6Jimg7Q8Va3dtREn/MPK+po3HvRWDMZ64="},
            // creeper
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0NDk4NTA0OCwKICAicHJvZmlsZUlkIiA6ICI2OTY1ODFkZjQyNTY0MDI4YjU1ZTk0NTJiNGRlNDBiNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJDcmVlcGVyIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzNlOGUwYzQwYjBlOTMxYzc3YzI2NGViMGEwNTBkN2U2ZWJiZTVhYmYzZWE5MmFlMTQ3NTQ4ZTVkM2VjN2JkODIiCiAgICB9LAogICAgIkNBUEUiIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2NkOWQ4MmFiMTdmZDkyMDIyZGJkNGE4NmNkZTRjMzgyYTc1NDBlMTE3ZmFlN2I5YTI4NTM2NTg1MDVhODA2MjUiCiAgICB9CiAgfQp9", "guWGnlFtd7Wt30YyycDsBWmskeuAYOaV+u2btDHdNSTuWhpiFzJIUrg+b2L4n6cmYRrwCqO3EHVTPo+JYgbPOQCxoQqXADuQm/1BWbvWHK8VJN2941gTrP9V5x5gALQ0hCf7Sye/sImsQQ1EtxSYSW2gOrxUrHeyCjgzdU0Fm1EajA0HiM5wytedrS+6rFrHoXiv8vNPG+7Gw/ZsrY7e7inmeOIKlb6CZeAZVyTL6trtzKwwbxJCG6IdvzHy5D8xe/75Wxh7z1OLOOCwgGdSCE1MUTgsZTz0ia3rUt5hnUC6Qoc5drOdDSRXQyN4gvyK+Bd4XO04AOyB2Xi27cdKE/txz5YMvhCWV3azCSznAodXDGixpN/WBJ24eLpJE0JxOqY0wt/fXmR1RtWFmcoOdA1dCzISrdQLEB19tN1KDMlcYCygoF5v8QCoU/r7McX0jkyVegyLwIBvPnFBq8gGB45lHwvSGQ7orJ93A7lzP9nVz41enox/Mnc6iuEySK91PbVPh94zg1J+HV5UHj9km/XCAlzzZEHJM5t6k3lZzGQTmqDO3YwW66eceEowfmgdMZyiILM+91F7s46vzePHLUFtYUl14HdzC6RMMbKzZexo0nWzb7xnIa4NcaINIrV9psjF3jMXuiAOzwms5Vx0jhEu/JRtYeSfANDBn8w8m80="},
            // perry the platupus
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0MzM3NjUzOCwKICAicHJvZmlsZUlkIiA6ICI5NzQ4ZGEwZGY1MGI0ZDg0YjY3NGEzZjUxNjlhNjQ3YyIsCiAgInByb2ZpbGVOYW1lIiA6ICJMdWtpbHVrMjMxIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzcxNTZlMWYwMzY1MGIzYjdhOGQ2YzVhYjk4NmIxZGFlZGYwZWU0MWRjMmUzNjgzN2Y2OWM4MDQ4NTBmYTgxYTEiCiAgICB9CiAgfQp9", "oSYrlKLm0tHBD8ohyy3CUJVzOCrQE4r1srTBa/cHwEPXp5ih9ZowamuVc6dRVy2KYRuDvR52oiiLhDbGThytZgLhkGkZdhtlwQIzQ4UZr8GaFYKLx4X+E85x1PcdJiY7CS1g+ZwrZZbfIUpVdkL+vQNRWg89vD9TLOkmo2RQG2hQhAnYNU0A3zsgrXY3kKN90hjC3cVkiNr7pE49Jd3sojb95yIGRYEXWYsWxuoWh+6I1v0vqQRLitSlnPLZFedE2b50amByy6ngWtDP1/pIQ0qZQ8JqYZLV54jnIT1DGvK+pXXJAXhLJ7f1c3rY0Gg0qmIxdgcw0UdGL4BTtJYwdhqKtHne9deLIy2spDDyewDXI3JWc4WSew32RypYpwCCcDbqa9s40Bn4Is6RwmYRXvZEtiyn5dQjb0BxJbA9XyqPqptf5QRL0b5CIbB1pvur+kMBxedRLI/veabpEnGfVji6quNU2JbktJKobv/nr4uTg+X3ZngcezjPaXY5NxHnIJ93IB8KBWIPhLhsoB2+1c33wcYNQULSUVNPpez5uz4x/KGOrlQMY4pLkgMVMKSu21nPvd/FWQNeYVblgz4Gq7XVWDHG2xntWscac2Z4THVrwAO7678m++BosQRvNsyU7RbxemROBlVeMJQLcDpOeK94Cbeo4qEpPRMpiL7vmGA="},
            // walter white
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0MzQ3OTYxNCwKICAicHJvZmlsZUlkIiA6ICI1MzU3ZjNhMmY3YTI0NTk4YTRlZDUxNzFlYThlZGE2MSIsCiAgInByb2ZpbGVOYW1lIiA6ICJqb3Zhbl9maXRpbGoiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTU0MGQxNjRmZjM3YzQwYjkxNmVkNjU4YjZjZTBiY2JlYjQ0OGI5MWUzYTIwZDViZmIxZTllZmY1NDcxNTc4MyIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", "Ut3eIxuUi/umBIBoTsdI7HK1cKs/8ECUVcRknnXfUcjtFHBA85my5y920jA755Ciq0n4BlbUP6RoxnjrFhgk2+hGmKbP3AIKvebeP4S5K/Fxu6W6IUOrDuqQnjBExdBhvyBRJLvYN4mYS1C6Z6TlL/h4i8vn04GG3e10jWmaO4HwVMoEEsXWeZovMNBvWQ704SNQUYuWze+chNLQvZejhuJou005OJELRIkl1COaUkgXdlaXUY92YsPR9BL1Gi3x3SMuxWqJtTvxDKsguXBdMLJx6Vh89JUkV9VgF49wun9s0wrHzskT8n55VaaAfPDWNjBkYfaBBy+6GgybUVuO9L5uvybj7WRq0QwkSCUzo5VAtZF96aeE8WwU7NUgY8rZNMsVkO4S1SnyaWTOIjif++9S23hmirMi0UfP8BoioiMO/MBdq39hMcpftLjXPSALjYWMdP9oMFneMcfAxrsLViUQTqfROu2mZX3U8tKKSp5RMbwOlJB06z9s+drE2uNbaHhbOg6yptP7Qx9f9ARxL6CWdX4Em+iE53dquR8riLhpdSt11R/00HkHCASOPdHqkzxi7X1yGrITsIW+tHvRUkYEtnaq8IucSK934VX00vwBWlG3YL6G07WIk6FBTmxpGyD6WuHDA1EN4CrDnB2mexUdpA4V4wzUuEt1h/1p3yU="},
            // cobblestone texture
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0MzY4NTExNiwKICAicHJvZmlsZUlkIiA6ICI4NWNjODViM2QwMzU0OTQ1OGVlZWNlOWVhNDk3YjRhNCIsCiAgInByb2ZpbGVOYW1lIiA6ICJTdGFuaW5uYSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS83YzM5YTU0NzA1Y2UzZWI2ZWVmY2YxMTAyNDUzMjBiMTg5YTZiNzkwYTI3ZGNkZmY0NTc0MzVhNzAxZmRlNjcwIgogICAgfQogIH0KfQ==", "vMFvQd+UCp7z1edW+v+dPkkX6E5TxidqfrJCbzKDwKUhDKqFPAH8lvyvT6fCTXvlSeX2DiYaoXjOtQUuWLdW6P3AtiBH8Ao1e5GtyJtQ6aOysayzFLokD3bVqzPwiO4Q2hEtM75/HpWy1mxQLHASyu+VjUiPCDHlV1irbYGP9V0UMswZTq/1p+8uliB5tUUt7tu3I1trIzjn6WGRCauWFIruBBqYH7tPUEagiuhbB22d82CKuyqHEIjvKVp9SNf8V37C3kEiLxKHerElDzDuOXRSE5d/Cvjg/aBbYGe3A/vsqPdu5dP7kcL7r7Oh1S8dJ9hE37xYBuPdM7PV/ONVJBNAvl6aSMzRkgMFBKFjF9MDvQ2BAXyd6hHjPhDESIWptIZob65U2MHy8fPkVz9KyfAuqe7nnvWNAr561dSM8Zw/8EwBmE4xbz5eLyWo9AdW65qMdZ08xaZHEKQms6hiJxSiKer33EdLFq5dOxZvFiHaAbPzBtZDQ4fY+61UXhS2t1Y+Y6y89Kp4+TxISqjvfKRkvSXAdHTpvk2DoG77nFMXppaEGItRnUQW/gT8hr3EoW1Sdhh2nycj5rfc6adspgj3kM5NnVJwfvyMR9EG4N8H0GRGPbcp/ZIy7sI5M+U/d9dIExMn4Q5Kb8fHKyf28U38gKpCm6OvpBuazH6BR7k="},
            // herobrine
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0Mzc0MTIzOSwKICAicHJvZmlsZUlkIiA6ICIwZWM0NzVhYjVmNTg0MzFlOTM0ZDJhYzFmYmE5Yjk4YiIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGVWYWxsZV9ZVCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS81MmUwZThlMzZmNjhkOWEwM2ViM2EyNTdkMDJmZjViNzk0OTExYmU5NjdmYWRkNTljZTUxMjA4NTY4NWExMjA4IgogICAgfQogIH0KfQ==", "N0xW/YuzeWec45I2/z++/sDTM6tw4XCjsUmrU29MioS2flB5vgzDsD+zjvLR0NtLemrhPw1AHyv2vWSMcPJtJ+jN+IkRSixrs7q7hlQKMd+wCqU/1mnq443xUe9UX3okMD+PpqC60Aw52u/hdXiZVPLLle0a4NgykO9dn/Eqhg3ZI9w4j5+GfbSGltLhJPx9z1Y4oQou+STNIvpz9+UbStvpaQPjUIK+MACT1Bw04H4Tbl9xXqIuooQh0ebTmoyMAtsatCYuL2FznUPoizP4OzuNwhBYyYp+ikmTHL/8yxGNVjg49jolIbtiY1uLAxH4BB3gqK3foUD1N4Q70EP+0hcsrNi8/16K/hpfM2AsbYqgCtcQQezMgbbm2Wwy+o5xurbuwC2D2Js+CoiyqFminpxyAg2qUn5Fwe/ArAyrfP9UTxLjaRK2FE+q5h5tGNF83+doDqLo09pbNPk63PkYklj4uD4L3JnthhjqVR5u3t6uNqL8ok2ZF+N2gD3ij4BEWGX9ELlxiQjHdIKwDJzTAmyXBDsgXuB9NrG4bdWAnpyXtt/NMEiIP3N1edE0u8dKMwZPwz38FU7s+BfY1NppoHiun+2SNjKgvYKyVHb1tDWQ+0c8Vx4hTsEloMW7slMcV0e9e8+sHof7lf/51q59F8rcaEJujWgiPTgoEurM1Zs="},
            // herobrine in a pink suit
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0Mzc3NjUxMywKICAicHJvZmlsZUlkIiA6ICI2Mjg2ZGU2MTY3MmU0NGQ1OTAzMzJiNDZmYWNiZjBjYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJBbHBoYXRvc3QiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWZkOWQ1Nzg4N2I1MDk1MTEwYmQzZDEzZmY4MGNiZTcxNGMwY2Q2ZDM4NmJmZDIzZDkzZjZiZWZiNDIxNWEzOCIKICAgIH0sCiAgICAiQ0FQRSIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2I0MGE5MmUzMmI1N2ZkNzMyYTAwZmMzMjVlN2FmYjAwYTdjYTc0OTM2YWQ1MGQ4ZTg2MDE1MmU0ODJjZmJkZSIKICAgIH0KICB9Cn0=", "hP8OwMDVjNBy2Mj1B0jG21v/ZzXBLlhZuetkGcOccS1v7HD2FoQYKGbxAkXmXtkK+zegLv651cs84o6J1mNjYITog0sW54XOKWWvW7A4gn3h9Rd0a7xOqoU1eWkzyzVS9eyaA+ihwMLcW4b2REBMDgirfUkF3X4115gj3Ks7ddXx8iplDDg/EqmLenkhTU3vTzL7tWrPxPEDRkTPhZB6UX2MKaL3AiRbn/T2ay4iapbk8LZ1R3Bdx38F+SyW2Ew6WSEYDnlg2V55O2uvREb0RGU2H6kw5A+e8VEGV7F2IxWht822Xt82cusNaalraEB4dRqiLJYcPaHRluBeFogCXzzmfKUsWAGm1XbD0r9MieRPJlIOIBHchDkXw8/KzQs7C12kuft3y5pIOcXfwDdNV1ExWs54UXKC6qU5nZR+Itp0Jja/QaXi9AQ5nwofHnNDfmW9cxU7x93o8NfWZGt3DCqY7YejPSQgroAZ8Ga76JpegtHgI886O4HhBBrYWRBqYP/p5aUhluJUFTYy76C2p5cxBvPrwfv/R6I6IFISWGfYwdQ1jpoRi+Y5vRxDyej9R7gNYZiIYIKoSZNca7EubaRKIKNzHoqUa8qjynlLXS0m/TTCPHvoouSWhlL6qaIAmk3Olrzp3iB5PcT/Bs1vbjNQouA2fbR8LXttFUJ+mEg="},
            // upside down split head steve
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0MzgzMTg5OCwKICAicHJvZmlsZUlkIiA6ICI3MjkxYjRmMmRlNjY0ZjMxYjA3MDBkNTEyOTEwY2JiMSIsCiAgInByb2ZpbGVOYW1lIiA6ICJrbG9jNjk0MjAiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjRjNWFmZGJmZDgyOTlmMTE1OWI2YTYwNjk0NTkwZjI0OGFkYjgzYzA5ZDg5YmM4ZjM0MDk5ZjM1ZmJjMjRlMCIKICAgIH0KICB9Cn0=", "bb0PPMZOLHv8ASCkg82U5TC/1e1tnGdDopkTjvod1YEc4e95adyzwNu6jSJj21SCwdy0nRpaEOkAURonzfoGjMkPVqXCujbT0cKkzoK5JzGG7drTY6FGt3ciHDAQL8r75mp9sSkYARmbTyfTXkrzo5BX0NsTM2yh84G8uxpDGc+ntY3Vky+yqXlqrtz1WM79q0YzZCUY35lVunB2lSnav4D4mIl0aaG+OS7Q7ZCXUvTTGXise7SXs5SG9h/m5N/kJwBtPCc5gEk5Xk2dma+1ooq+aiyFK+hQUUgBU5JXCPCDbPSzoMDyXx2Ocd210NjvDW6cnWSgFpRhTTI16A04HlT5+qvaOoaYk0xHqU+NthbRibowwT72YUWp2IkZ5qtCnWV6m08c9W7a0hDe5RL/6EJBezLV/A26sNtS+h+copizhoD4ntSflEqmZOWPFEAGZ8gBaPw2DUaAUSO9po9T5cevy0GsTFtfGFmeHoCbDDnCtMymkTzH9MgFQKuWbSJOSDWtG2a0RWJO0+RHnhNQ9T2lGnvX7Mz1nNlO86wrW7ziRGvBZ+XpGyg4SDXlCp7wTBNwKLMXNt/VcaRa3039BRCm3gt4AgCA3XF7hDXQXvgUWJrVpnQUpz02It+p/wt4B8eprZLJMRF0UiyuhjsrAncYoHt148uy2hYGFVI8Thw="},
            // mario (sethbling style?)
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0Mzg3MDEwMywKICAicHJvZmlsZUlkIiA6ICI4ZGI2Y2RmNmNiOWU0MjI0YWNiZDAwMzY5Y2JiMWQ5YyIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGVMdWNrc3RlcjIxIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2I0YmE2NmMxNDZlODM0NzllYWNjMDYxN2Y3NzY5MGQ4M2M3MmJkODQ1MWY5M2NjYTc2MGFlNTg2YzAzMjhkYjUiCiAgICB9CiAgfQp9", "dvfEqOcQxb1VYzlCKXBN9kTmwGOYHnch0cOhQdxN9ZiJQAjMHqAR0O4G6Y52OKQmV7dI4pbbm/Zsvz7BS8I1vF2+x4nKRTBgOn/Skj4DTu9cEEfKMJHj1LI4hvOoCqjP/LgK42ft2bZeTPAhsJkz3/W4RV50Z7GCCPcyKOaC8FsWFfwcdw/D9kj6gbPXmr0AmcTEDqIaMzhArCOrb08eZjHmhWbfNccx+tb+K3MP+3ao88vg9GZikuL4lTMCG5xcV4IMFueELAvelI8J5Ri+s75OmgwjjIU1USLSwRFunwUoreAmq6jWEQkreMhG7xgAW2WLNmym8fvuYc0OrORmfP0PaZL8qGLLTIUQH0DqtmFnbIgHDDjkaC1Y6/xtGCF2UQBvnwPzY10FPFHzdpwQWIl2kDxrY2E+g0kxCTys2yK+CW5bHTMnXYt2D54+QhAA3Xdx7lPlCSsvHoFZ6UkNJOEWURjCGDDX2qkLHRScZGyny9xoAXvsqWYlFttB9q4jRmxE+8b4OFT0+Rsg4W4VrRWM26Y168+ia/QAnuMqrCMbUlV3AHT8vsoV09Ps+N67O+wyrF16sdB/UGssoetYMx6JkmXHPQ1SgxFGPX6JuzMmjL8ZaIPCtmNHsKve3RTy5PgSgP4JrvCO/CgtDIDTFqQcs4Vr+59tNoUckIFN5Ow="},
            // all black
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0Mzg5NjQyOSwKICAicHJvZmlsZUlkIiA6ICIzOGNjZWFlY2M1MjM0MGMzYTNlNDFmZjM5M2ZmZTVkOSIsCiAgInByb2ZpbGVOYW1lIiA6ICIxdHpEcmVhZCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS85NDViMWJmZDM4NDY1YTNlNjhhNjBkMzUwMWUyMGQyN2RkYTk0N2I4OTE1Mjc4NWY4MDBiNTQzMDBkZGJlNGIzIgogICAgfQogIH0KfQ==", "nU7FKCqhCRejcJMFYKlcKewJKqyosvKMzn5H6TLZGP025hdSKMahi2ZhEu57Jn3SM4oeD9uLV9NExg732i3KgA1PwSnWHbCpjMVGv7/i3bhPrV9hUDjxVoF8x9Iv7knOowZfc1NOU607E3JslTMG/QDoWFxDOFb2TPPd/BL62RvDpcifXHIV7IHQRuR8zmmC3cEZmNXPoFFCKCaXa/ULW+23LxEf3YIi1YTSRqkW1P5p95x7xAsQHj+sqJfKOWyxiP+BZpKU10/0tmeQEpgq+NJ83GZKonpD0cct7tgGfpecEr09M/YOHXHSX/uMdcBaWRDwcGTQy6QEYj+SI3b5lafFxPs9+moi3q3jIPJS/JASDTiSYpshYrnJfvMFp7XyYicTDcp5/85Oi0bPx3OPg0uWACB4uDOtq7RxNi0L2irVeJcSeIASlhqqopiW+mLY4rL+nVtPrrgFOFkNf/6CSpeuuIS6kgBn6hdcpJS0Fg7TLWEnexip5lpacT454uhiuvFQ1GM2H8NKkcb42lfrevFvUg/gNzsHIHZpSvrIxyb+F53n4Gh3pGoIbCGZA+C68V6Kd9MNTsdvu2yo1PNithRqvwOwFnKpbCSTG2NTOD0K4EGX+p4PowvYe0ORUtZWD/FowI1BCmTDyeVIEGomLrielKhiytdOmrruzzwbCR4="},
            // troll face business suit
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0Mzk0NzE3NSwKICAicHJvZmlsZUlkIiA6ICI1YWRlNTNjOTJiMzQ0MjAyYmJhZmY2OTM4MGJlN2NkMCIsCiAgInByb2ZpbGVOYW1lIiA6ICJKZXJyZHVmcmVzbmUiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGFhMmYxM2VjN2VkMGJiMWMzZjRjNThhZTNkNDJiZWVlMWFhYjdmYmRjZGFmNDZjNjlmMjJjMDEzZmZlOTc4MCIKICAgIH0sCiAgICAiQ0FQRSIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2Q5ZDgyYWIxN2ZkOTIwMjJkYmQ0YTg2Y2RlNGMzODJhNzU0MGUxMTdmYWU3YjlhMjg1MzY1ODUwNWE4MDYyNSIKICAgIH0KICB9Cn0=", "T3WvZFG68f75McX08eeNK0XVwghY/PlvXIfTP+D/aAh6Fu5UdRMIPmS0Vpym0yi41Y0vCZ6muTHbdS1H4xPokti39ejJeIvZ4HBUcMmIoGAgSMd+BICkHCwJ9qx50FE7w1TtOqr7pBn41PODStTs8FOK6sQvA4qIPwdx4aDaItHskNJyoIfWKKUhhY4m6glXZE7olKrDyJVeAvH9bKAw/FJw0511yAEY/ti4MjUj4EXn4duaBrHShTfZtXF3ZMzmg1Hk9BnLFeBjjnK2Ts+6VknWVD4QvTtjR6umxtRR1Jep8aCCxWtBlEfMOxevHJaQeBwVBQHZ2k/b37QW+Cfl+eyP10R8Nc+++j0+sdEXhrdZ/wOpHbF9kRhbhINT7Qu6m9hV4wDWCWZDujFjrDSDeFuHTUsd+PZFvDcja39TM6vNrl/qhnj7L5iiSQO0JIxsOc0Wfj9Q9LlPcTPqxSkkOsi5ZNrOa3w0erbd8huRjHWkJ+GNGNk56P04OUhtRWw/UejhZjkF9A2aj+hwvlDHLmh0ti4ri7S7xJ/oNc0Sjz/NJ1/BVgrgKFYOD/7jYBQKnETQ4WzG/icGkB1aplwmXszE/W4vmM93EzKiQUdj96uwl9UvcHUUMo5zwlXHDblDLSCDbdVlfAz7ogcN4mWW1EDLuvWIAi2Kui/NhqnEsiQ="},
            // winnie the pooh
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0Mzk2Nzk4NCwKICAicHJvZmlsZUlkIiA6ICIyYjMzMDI4NWE3MmM0OGRiYTlmYWNkZTY3NDYzNTVkOSIsCiAgInByb2ZpbGVOYW1lIiA6ICIxYl9IeXBlcmlvbiIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS85NWM3NzE2Y2E0ZWUzMTRhMjIzOTg5NzJjYjVlN2U2ZDM4NGQ3ZjI4ZTg4ZTg1NjAwNWVmMWIyODU4ZThkYzU1IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=", "NDROuXf8vBKKPeNu9PD4xQ11vkdL/lkT4blyI/r0uoJVUEDx7F7+xKavVVa13P9SwljPcoTq5hYoie5l8QvXT1ycPLAi/2bUO7iLraXueNWmrAvYmfJ3uLBPUBNtyhofXv4BtbLfo6VbGKRctdqEFZJoGBTix45Ay5vIvOj/nYGCoFpv4QJJ13B8dGI3tTbIFuBLMf7xcxNCeGyuE02Wp9KLZ+UaL+h9hLJ2N66+Sfv1h2bGaSiEzWM92dVljSDsJ4M4C0oQg0cb9vp7o97wZnQHZsPzSo60WkzvHyTiH8glgMWr+ScIuoruZ9P+xqnuu8W4sl1f62lf2E2T47aKoOSZe9AUy3sMbRl9D923J8CseOkbU7kyYLUvAH7YBbmWPZpSGQ4TY7qpjksRY2uWk7UrKoyNJ9PKmuhBUO4rLSBBx7BgG+prDo8543ofKPsUOlD/NUW6fSMGCuwtF4+mEnOhjDaw655qLqbeqsWLj7dvhKocBwnkXiloTmwSI3XFoLs33rVRKBBrzsPeiXVIrGSwQ2uRVhUAZhS3dejUhmYIF+ot91hjsCjLJKEB4x26kuO9p8TQumejgvOEOK4COyCpsODZvMwDIc5VfX5wf8DbjvHwIaWYX2jOgZbnkEqxXLAOjX2BIqtfygb/4KF9/DmvJYDRFrlRoIIhkqkVeUU="},
            // long nosed villager
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0Mzk5MTI5MSwKICAicHJvZmlsZUlkIiA6ICI1ODA0ZjhiZmVmMzY0MDU4YWZjMTJjMjYyZDZiZmFjMiIsCiAgInByb2ZpbGVOYW1lIiA6ICJCb25kZVBvd2VyMTIzIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzY0Yzg1MThmODc2MDMzNjE4Y2RkZDdiOGVmYTk5ZjI5NGJlMjYwOWNmOTk1Njg3M2I5MWRkZTg3NmU4NTMyYyIKICAgIH0KICB9Cn0=", "FZYtxuPyju2/nL7jcgndlqxtlC2R5lsQLQwcQCJFIN7J/SDDmiM75hepDx8vpqeD8ajPGlXSP8Z8gYIc5Kab/Gv5JvFLLdOB4vpak3q2k45glmBXVTDwfFejoTSPg84nDr4JJ7VnnJPIkLzskqWTrQP88TwAq+BkY/hgb1goyWiJK16/XvINMkoTCEJ5WH71biThlK5wGxs7bGibe+iwqLKqcOCv4+HMFJgzBH3L1Lm/xMnsYwtpWQSlPb/Q2XpJijS8VJgYzf14hRm/4pLlZfWIHi468gqlvL0JKPIjca1dUuRO3PmK9FcCsw4LbIEcC2CQ6xKNohu62yTSneda7fFUCpZOXceMDEsg12qm2utQ5kIxdwD312EvmHng7JeI4bCnM49Voa2iCR0cHBrsmgX8KN7vnKbbwd6hnxxXc6r2w4IiZWKp934eDfHI6OBhjreq1Bae18PG51u5Cu4TxVvPOapZrXravFcnLWl9BSaXwoKaKmzXVK4xscnglWQK9SUP+Mv6I6AumuaOrKwRd/OBfb5wYC1cn07oorsUv2T3Nvco/8ZOJLw9+Xp/EF7HO5gVRMHCB5mIdMB7qCbAWCuuqFzu/7D5Si0zNW+kfBHbmW8O2ptCEzjJ6O504EuSwyMHf+mRMeH8KeMf6+A+9j4tCgLI5iagnSAV50N6nvU="},
            // chromatic abberation steve
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0NDA3MjgyMCwKICAicHJvZmlsZUlkIiA6ICIzZmViMTY2ZWNlNzc0NjRhYThmZjQ0YjYwZDdjMTZmMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJKZXN1c0Jyb3MiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjY2MGEzNDI4ZjMwNGZiODkxMTkxYzUwNGRjMzI3ZThkYjc1OTFmZGFhZDY1OWFjYzYzMmMyMzExNDM5MTllYiIKICAgIH0KICB9Cn0=", "rIiWSE8uA/5DOiZmLMlehTT5oA8aWCjWUUnw6DohjWfHTC4hiqF8QMNLciKVu+VVuR5ZcyZzgzww3goS3POtY/Beg5YiClYitF1dE7umMTYu7dOT/FWgu1Vw18lgqGy6o/isSW7YKe2wIH2WxtUTJJjUd3TtYSSMJHgi4HWm+OPIlyB7FD7kcD2Flp0RQLULtQWjpS1uRK7o6x91keWoajgIydRvprXI2K5rzO/Lr34TNasc4x0KJLFk4lq1K2eGJap3u0xo2YFG7DNSnIcLRpRmIDc9CnPc8M2j71ztgAF7cedYWk6hXSp37eSLp4lHc1TysxdzklPcnC+peSc+XrJlHKVYNyIQ2wKInNYuBDNhI5dzZZ9jq6Ck0+DTHReC+r1hvlvqdTmqiLgvR07wT58RLLiq9ARxFiEIyXAen7qJmLW9vxQ5+n6r0uG4Z/jIr5nVKukSRUeVcQshboK2tjZygXGZ8K0B2fzpE/eIo2GzJjLbgvPsi66P7gkzN6ZB2CrrHTvgtZAdWbyP409QaVGmFYBkIy7JDs1M5Jf37sqvptcaqOugpaDfFMWqySFGyHk2MaCKAD341frt5iMc4geI88U0Fk0l2x7fvTztRYoaiIbBOSPTP1B9LyTnMTU/GQVFCNUHj1G9Y35Vu8YDRO4JMVwNKe1QqZPLZUsfyXM="},
            // backwards steve
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0NDExODU2OCwKICAicHJvZmlsZUlkIiA6ICI1Yzg3NmNlOTY5YTc0MzQ0YWQ4MjM4Y2M2MGM0OTllMSIsCiAgInByb2ZpbGVOYW1lIiA6ICJsZW95ZWg2MjIiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTY4NTZjYTVhMmQ0YzUwMWQzN2E2OTYzOThhYmFiNDA5OTkwZDkwODFmMDIxOTRkOWU0YzE2Njk5ZWE5NmNhNCIKICAgIH0KICB9Cn0=", "TmqYWMTDxRSiZhVdr+6yrqyR0MZPvE67MecC7NWW23HD6I8ffdBjzuTscIOe20kmFmaLrFea8WHwQC7WYNEiuRjCdE5q9kjy8IbCPR3pJrUzWNmcV/on7+zNvU8J886awcIpqq9SoaxVu1s+QHRY9Hs26SfyJ0BxF1SwhdEjyMFQfrgfcHW4pyiwUuplMbGrV3NQyawaMexPffbvNuXFLL+JQktuwNHydVbwevMy7nIDcfERf/ZwU5+Cm3QbkdKyJgKOPGzSLZzfxugZWoplFIgGo3sJg1+m7w4tIX41TG2jqMFHJd2v01AuMMC1B7h07sKzKEx2+GdOUkdOnTvuFM/Gq+8SQHxhgiolyjJmVXx+2AuLWfY8tk3s3Xnf9hr58lURQQqO4z/4MIYqKa75nEOSEgbKfD0I9+dpJEJrhDc1pOkdRR/H7gRTrapCxhFSlVZJh0Skq4l9+a67GQ1L8RNKplF308wOYtVm1CsRlNNKoenw8pT+4Gq8REE8/RA9EHkuOhfb+Ea/UEo9zq4//Z9W3O8Sh9c8k01rTFwybhJsAmzjpag45sqUnargn8St4jPbbn9vQr7PDgAlDzNNqgLkt5BK3RcmAobEB++y61QKQdsDo/tWov+TbD2nX7QoeSU05QPqquz9ffyydmMr0bOus+pTsX9+n5hApbZOq5A="},
            // garfield
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0NDA5NjM0MiwKICAicHJvZmlsZUlkIiA6ICI2N2QwNTNmNmI1YjM0N2M0YjI0ZDE2MzE4NmQyMDI2MSIsCiAgInByb2ZpbGVOYW1lIiA6ICJQc3ljaDc4IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2FiYWExNGYzNTJlODg5YzAxNWJiMzBmYTVhZGU3MmZmYzliOGVhOTc5ZWUxZjk5MDRhZjMxYzk5YzMzODg0ZjYiCiAgICB9CiAgfQp9", "dK8OKLg9QIqRU40a6k71nqEzpAHdtYsYCOTXuK2zcAkD8P7Kt8lJbtJlP07TttEoN+DnaW/giHf1yg3/YVZgxDJycu56mBWJBbpYPVUuo0s3oIOfY/WEXwR0Ug0Wj4S/UrAiUCFJGZk7B7dUcBqooX9du12vHHbc3H78/YU6P2x7qN9B2seuwTQmykY2SnBNyFgkeLjWkBhO01Hh+mrVEOAEGulJGzV+2RU/auJ2SRKdqrAIEY9omROAOk8MM/mWzmSiEbO29pJB5sKZvRVDpcJCRR6oxTp1lPSQwPBiv+lPf0j5rxO5OFp4oLYTNY8ZOcAUDAr9Z8C/i/TRRvRfgE5G+vxWCq6BgnaBzWOaNLbG1EkwxmbEN5dmWBlcfa4wJGx5EyKiGhHvBkOTQyaJ83AyWmLnEFYsCkBNMASD8NhIXsGqNC6up37oeru7j63SvH5l8ALl/ich8Ywq7MNcVTcgvDa3xiC2olqK0UqT9Gh1uDKulMrb7d3D+yG1m7VUKE6BQfVO4FgTKz+WCQF60S5mu/GLpfqS0Z1191n7V2cBRu8Wk3bHzjdX+XhO+dfKEMDZD43DFpJifnexFX1JMaERzC1mEt+7oy4RznmRv6uVWs5CR1reJdK0Zpbb0/rYVdEJ3mPn/KehojA2siUPnWovV6UvwrEBaquPucAWVjs="},
            // pig in sunglasses
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0NDE4MzU1MSwKICAicHJvZmlsZUlkIiA6ICJhNTliNWJjODcyOGQ0ZjQ2OWIwODlhYTI1NTNmM2M4MyIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGF0R3V5TXVnZ3N5IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2NiNDQ5ZGZmYmM4YzJjZWRlNGY2MjFjMjE4Y2ZmMDgzYzg4ZTMzZjY3YzE3YmQ0YjZhOTU0YmUwNjE4ZTdiODciCiAgICB9CiAgfQp9", "sLcJ5xX8ZmekV8WIsPaAsA/o0AC47vMrnkyk+tG/qJqmDu6JdhalG6Q4nOboh12bazsdEvE5M70bSEtwNwmcGZcH3SfDmUIqoyOJ23KmHCht4r3aHgqH6zHaP8N16zyOGneEPHZu73XMJSdHrsCHSWHjYa8EziQS1sIwuc/4s66yBknVS5TfvNaVwPzEm/AgS3P8/WLFxyweE0OhvbPMbak6Vm9u8iUM+Od0wYEYZk7gSo/ZSKX/hNSwWviuiSfKyuTN+UlW583cLcMvqRiMhSwmnfn97auTFhPX2MycC/wTJDHAaBmk/eK00uKNvEeP3EUckDEbS+QY90YhLA05UZdpLOm78OUYpLw9iUYSWWvd87t7qBNdC9ughiEH4GeEtwQSnUUQUAG+BjnQpv6q6VTovcWd2Wx/D1UopyxDnWfwRqK3S4wOxPVSERKVOav2ywz3ew7gezEVP6+awt5a4NWEmMJ4PsacEKQe2LWSchNuMgIJduspMp+fcQsVUh/Uv6PL1wpfRg/ERihhDVNVG+Bp5/Wk/2ANeJruTwby5SQImFqc45ZiKGhVpmg7lGFuIYOQx23ydUnWewI21Gvlqx+w8JHDDV3OD/iZ4LAM7b+mGsYaIZL2KhvV++aKrxtY3MCa+hm/xRi66LRkd0NEiAmHt5jg5wCHUV0vuPRsr4k="},
            // monkey
            new String[] {"ewogICJ0aW1lc3RhbXAiIDogMTczOTE0NDIxNTAyMiwKICAicHJvZmlsZUlkIiA6ICIxNTgxNzExYjAyNjA0YjdkODI4NmIzOTlkOGI5OGY5OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJTdXJnZTBfMCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS82ZTI4NGFjOTY2ODAzZDY5M2EwNzliZWM3Y2MxMzc5OGNiMzY2MDU0MGNjZjhmZGNmZTg3OGQ4MzM4NjFkNmQwIgogICAgfQogIH0KfQ==", "s1eZ1g27/rT4vf7oVnYoxnI1OpyCORrNUvFr4H7B+SGZv6FVrb6QlU8qsVVRnA8abpy86ukMEbJ8PgLt5wcoq0l7ljai8Gnst0NkbrCRbdVVpqaOL2LsGckVsDWTGZA8kgCcR3TkIojgAFhorAKPqTeQn1un5H0zurdsQ3L1+9rSKhUYbNWqyyCZYt8dlP2aq15b5mkgB35OMjI4BaMcZjrs46cSipX+D5cLABm+qCfQqwDBf+ocA/D0avovtqDx7vf4L4gXzpQwkgZLz5BDFYvqtFmgRqchlhWV440S8J/wrC0gwhg0ostHEpbsNE0CwzWJvziCGNCWh/tnhWjn0S5eZ14wKugK6rgNxcnRuPamWg0QrJVzex9WbSyieNvSjWEqcuWVPpkyFTF9wF0/wdNgM93dx8O30wI9wcq/q9Snx878SBC5k9lWjvzmPes4kmJgN8+/0zjgmC/zvUvqssW7FX9T9yrC6WKirddSd0jRX82uxzJ+8lhBh1juT0E34x57FUQGVNySLPTFQHOh8YnElbk3sdcICVhMmhqNZxUf+HRJkhcAw+gtJQPoPNXmSN3ay1QE9FIn+kmwK5T8o0iJWOr7f71fbR7Ziv2h3k7AWYcJwNzECtemGSu1vI+zlsbsgEY76W+1GOZEgp379GW+TdgBmhC8WNdMnj7Z0zk="},
        });
        usableNames = new ShuffledArray<PotentialName>(new PotentialName[]
        {
            // Bonus HC guests!
            entryCombined(IGN_NAP),
            entryCombined(IGN_NOD),
            entryCombined(IGN_LEG),
            entryCombined(IGN_HMY),
            entryCombined(IGN_ZAP),
            entryCombined(IGN_ORC),
            // entryCombined(IGN_KYR),
            entryCombined(IGN_KAM),
            // entryCombined(IGN_LIL),
            entryCombined(IGN_COP),
            entryCombined(IGN_ROY),
            entryCombined(IGN_STR),
            // tri removed just for session 2
            // entryCombined(IGN_TRI), // Originally tri wasn't included. to my surprise, every playtester thought it was funny
            entryCombined(IGN_ZEK),
            entryCombined(IGN_PNG),
            entryCombined(IGN_ATH),
            entryCombined(IGN_JAM),
            entryCombined(IGN_GST),
            entryCombined(IGN_CRM),
            entryCombined(IGN_SNT),
            entryCombined(IGN_KSH),
            entryCombined(IGN_NIK),
            entryCombined(IGN_DAR), // lol
            entryCombined(IGN_WAK),
            entryCombined(IGN_PAD),
            entryCombined(IGN_MAR),
            entryCombined(IGN_TOL),
            entryCombined(IGN_OZY),
            entryCombined(IGN_SOD),
            entryCombined(IGN_LUK),
            entryCombined(IGN_FLT),
            entryCombined(IGN_PEP),
            entryCombined(IGN_NID),
            entryCombined(IGN__AJ),
            // entryCombined(IGN_ELI),
            entryCombined(IGN_CRK),
            entrySeparate(IGN_MSN, ALT_MSN), // uses the alt hard-coded evil skin
            
            // all the players but just their actual names
            entrySeparate(NAM_NAP, IGN_NAP),
            entrySeparate(NAM_NOD, IGN_NOD),
            entrySeparate(NAM_LEG, IGN_LEG),
            entrySeparate(NAM_HMY, IGN_HMY),
            entrySeparate(NAM_ZAP, IGN_ZAP),
            entrySeparate(NAM_ORC, IGN_ORC),
            // entrySeparate(NAM_KYR, IGN_KYR),
            entrySeparate(NAM_KAM, IGN_KAM),
            // entrySeparate(NAM_LIL, IGN_LIL),
            entrySeparate(NAM_COP, IGN_COP),
            entrySeparate(NAM_ROY, IGN_ROY),
            entrySeparate(NAM_STR, IGN_STR),
            // entrySeparate(NAM_TRI, IGN_TRI), // half chance for the funny ones
            entrySeparate(NAM_ZEK, IGN_ZEK),
            entrySeparate(NAM_PNG, IGN_PNG),
            entrySeparate(NAM_ATH, IGN_ATH),
            entrySeparate(NAM_JAM, IGN_JAM),
            entrySeparate(NAM_GST, IGN_GST),
            entrySeparate(NAM_CRM, IGN_CRM),
            entrySeparate(NAM_SNT, IGN_SNT),
            entrySeparate(NAM_KSH, IGN_KSH),
            entrySeparate(NAM_NIK, IGN_NIK),
            // entrySeparate(NAM_DAR, IGN_DAR), // half chance for the funny ones
            entrySeparate(NAM_WAK, IGN_WAK),
            entrySeparate(NAM_PAD, IGN_PAD),
            entrySeparate(NAM_MAR, IGN_MAR),
            entrySeparate(NAM_TOL, IGN_TOL),
            entrySeparate(NAM_OZY, IGN_OZY),
            entrySeparate(NAM_SOD, IGN_SOD),
            entrySeparate(NAM_LUK, IGN_LUK),
            entrySeparate(NAM_FLT, IGN_FLT),
            entrySeparate(NAM_PEP, IGN_PEP),
            entrySeparate(NAM_NID, IGN_NID),
            entrySeparate(NAM__AJ, IGN__AJ),
            // entrySeparate(NAM_ELI, IGN_ELI),
            entrySeparate(NAM_CRK, IGN_CRK),
            entrySeparate(NAM_MSN, IGN_MSN),
            
            // // jokes for each player
            // // (nappy said I need to remove these GRAAAHHH!!!!)
            // entrySeparate("Allah111", IGN_NAP),
            // entrySeparate("xX_BigAlfredo_Xx", IGN_NOD),
            // entrySeparate("RedLego_", IGN_LEG),
            // entrySeparate("Dylan/Hammy", IGN_HMY),
            // entrySeparate("ZaDapow", IGN_ZAP),
            // entrySeparate("decagon_fan", IGN_ORC),
            // // entrySeparate("", IGN_KYR), // it's not even funny
            // entrySeparate("camel", IGN_KAM),
            // // entrySeparate("Billi_L", IGN_LIL),
            // entrySeparate("c00per", IGN_COP),
            // entrySeparate("roily!reviews", IGN_ROY),
            // entrySeparate("AwesomeProgress", IGN_STR),
            // entrySeparate("hitlerguy1488", IGN_TRI), // it's so funny, dude
            // entrySeparate("MeekialDudeMan", IGN_ZEK),
            // entrySeparate("FlightlessBird", IGN_PNG),
            // entrySeparate("Knight", IGN_ATH),
            // entrySeparate("Jelly_0900", IGN_JAM),
            // entrySeparate("DropShadower", IGN_GST),
            // entrySeparate("CreeperWoman496", IGN_CRM),
            // entrySeparate("SummerOfSentret", IGN_SNT),
            // entrySeparate("K4$H1N0", IGN_KSH),
            // entrySeparate("NicksRoommate!", IGN_NIK),
            // entrySeparate("lolcowSUPREME", IGN_DAR), // EDIT: a lolcow to the very end...
            // entrySeparate("wuhjiccy", IGN_WAK),
            // entrySeparate("homonculus", IGN_PAD),
            // entrySeparate("PlergPlergPlerg", IGN_MAR),
            // entrySeparate("_forWhomTheBell", IGN_TOL),
            // entrySeparate("toby", IGN_OZY),
            // entrySeparate("soder.awesome", IGN_SOD),
            // entrySeparate("SnobblySlob", IGN_LUK),
            // entrySeparate("fletching", IGN_FLT),
            // entrySeparate("pe_pe_pe", IGN_PEP),
            // entrySeparate("fridgey", IGN_NID),
            // entrySeparate("ay_jay_weary", IGN__AJ), // alt: MrPtezd
            // // entrySeparate("Eli^2", IGN_ELI),
            // entrySeparate("cracker.box", IGN_CRK),
            // entrySeparate("MC_Expert_37", ALT_MSN),
            
            // // ones where the skin is filled in (random names)
            // entryRandomSkin("Player"),
            // entryRandomSkin("Person"),
            // entryRandomSkin("Satan"),
            // entryRandomSkin("123"),
            // entryRandomSkin("BonusHCFan"),
            // entryRandomSkin("NoodlecoreFan"),
            // entryRandomSkin("thumbs_up"),
            // entryRandomSkin("PorbisLover"),
            // entryRandomSkin("Glebsmiser"),
            // entryRandomSkin("Brapster"),
            // entryRandomSkin("xX_Gamer_Xx"),
            // entryRandomSkin("MrSkunky"),
            // entryRandomSkin("MsSkunky"),
            // entryRandomSkin("the_grue"),
            // entryRandomSkin("1stDeath"),
            // entryRandomSkin("T-Raxi"),
            // entryRandomSkin("TheScrapper"),
            // entryRandomSkin("THIS_IS_A_BUG"),
            // entryRandomSkin("."),
            // entryRandomSkin("poop9"),
        });
    }

    public NamePair generateNewNamePair()
    {
        NamePair pair = new NamePair();

        // Get the display name because it's always defined
        PotentialName selectedPair = usableNames.getNext();
        pair.displayName = selectedPair.displayName;

        // Get a backup name/texture if no skin name was specified
        Object selectedBackup;
        if (selectedPair.specifiedSkin != null)
            pair.skinName = selectedPair.specifiedSkin;
        else
        {
            // Select the next one up
            selectedBackup = backupSkins.getNext();
            // If it's a name, just treat it as a name
            if (selectedBackup instanceof String)
                pair.skinName = (String)selectedBackup;
            else
                pair.skinTextures = (String[])selectedBackup;
        }
        
        return pair;
    }
}
