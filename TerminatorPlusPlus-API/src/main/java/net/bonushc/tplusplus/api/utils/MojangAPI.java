package net.bonushc.tplusplus.api.utils;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class MojangAPI {

    private static final boolean CACHE_ENABLED = true;

    private static final Map<String, String[]> CACHE = new HashMap<>();

    public static void clearCache(boolean onlyNulls) {
        if (onlyNulls) {
            CACHE.entrySet().removeIf((Entry<String, String[]> entry)
                -> { return entry.getValue() == null; });
        } else
            CACHE.clear();
    }

    public static String[] getSkin(String name) {
        if (CACHE_ENABLED && CACHE.containsKey(name)) {
            return CACHE.get(name);
        }
        
        String[] values = pullFromAPI(name);
        CACHE.put(name, values);
        return values;
    }

    // CATCHING NULL ILLEGALSTATEEXCEPTION BAD!!!! eventually fix from the getAsJsonObject thingy
    private static String[] pullFromAPI(String name) {
        try {
            String uuid = JsonParser.parseReader(new InputStreamReader(new URL("https://api.mojang.com/users/profiles/minecraft/" + name)
                    .openStream())).getAsJsonObject().get("id").getAsString();
            JsonObject property = JsonParser
                    .parseReader(new InputStreamReader(new URL("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid + "?unsigned=false")
                            .openStream())).getAsJsonObject().get("properties").getAsJsonArray().get(0).getAsJsonObject();
            return new String[] {property.get("value").getAsString(), property.get("signature").getAsString()};
        } catch (IOException | IllegalStateException e) {
            return null;
        }
    }
}
