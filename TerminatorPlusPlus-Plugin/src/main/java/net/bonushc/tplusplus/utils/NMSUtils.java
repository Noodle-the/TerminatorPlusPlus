package net.bonushc.tplusplus.utils;

//import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.network.syncher.SynchedEntityData;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public class NMSUtils {
    private static String itemsByIdFieldName;

    static {
        // This used to be looking for a "Int2ObjectMap" of synched data. That's just not what is defined in the class.
        // idk if this is a version difference or if this was always a bug, but it's just an array. So 2 hours (marginal exaggeration)
        //  of painful debugging just to change a few lines here.
        
        // find a private final field in SynchedEntityData that is an Int2ObjectMap<SynchedEntityData.DataItem<?>> (nope! an array actually)
        Class<SynchedEntityData> clazz = SynchedEntityData.class;
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            if (field.getType().equals(SynchedEntityData.DataItem[].class) && Modifier.isPrivate(field.getModifiers()) && Modifier.isFinal(field.getModifiers())) {
                itemsByIdFieldName = field.getName();
                break;
            }
        }
        if (itemsByIdFieldName == null) {
            throw new RuntimeException("Could not find itemsById field in SynchedEntityData");
        }
    }

    //@SuppressWarnings("unchecked")
    // ^ not needed anymore.
    public static List<SynchedEntityData.DataValue<?>> getEntityData(SynchedEntityData synchedEntityData) {
        SynchedEntityData.DataItem<?>[] array = null;
        try {
            Field field = synchedEntityData.getClass().getDeclaredField(itemsByIdFieldName);
            field.setAccessible(true);
            array = (SynchedEntityData.DataItem<?>[]) field.get(synchedEntityData);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        List<SynchedEntityData.DataValue<?>> entityData = new ArrayList<>();
        for (SynchedEntityData.DataItem<?> dataItem : array) {
            entityData.add(dataItem.value());
        }
        return entityData;

        // old code:
        // Int2ObjectMap<SynchedEntityData.DataItem<?>> map = null;
        // try {
        //     Field field = synchedEntityData.getClass().getDeclaredField(itemsByIdFieldName);
        //     field.setAccessible(true);
        //     map = (Int2ObjectMap<SynchedEntityData.DataItem<?>>) field.get(synchedEntityData);
        // } catch (NoSuchFieldException | IllegalAccessException e) {
        //     throw new RuntimeException(e);
        // }
        // List<SynchedEntityData.DataValue<?>> entityData = new ArrayList<>();
        // for (SynchedEntityData.DataItem<?> dataItem : map.values()) {
        //     entityData.add(dataItem.value());
        // }
        // return entityData;
    }
}
