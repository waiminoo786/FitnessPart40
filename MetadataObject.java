package com.brightcove.player.model;

import android.util.Log;
import com.brightcove.player.util.ErrorUtil;
import com.brightcove.player.util.Objects;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes2.dex */
public abstract class MetadataObject implements Serializable {
    public static final String TAG = "MetadataObject";
    protected final Map<String, Object> properties;

    public MetadataObject(Map<String, Object> map) {
        HashMap map2 = new HashMap();
        this.properties = map2;
        if (map == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.PROPERTIES_REQUIRED));
        }
        map2.putAll(map);
    }

    public Map<String, Object> getProperties() {
        return this.properties;
    }

    public String getStringProperty(String str) {
        return getStringProperty(this.properties, str);
    }

    public static String getStringProperty(Map<String, Object> map, String str) {
        Objects.requireNonNull(map, "Properties map must not be null");
        Objects.requireNonNull(str, "Property Name must not be null");
        if (map.containsKey(str)) {
            Object obj = map.get(str);
            if (obj instanceof String) {
                return (String) obj;
            }
        }
        return null;
    }

    public Integer getIntegerProperty(String str) {
        return getIntegerProperty(this.properties, str);
    }

    public static Integer getIntegerProperty(Map<String, Object> map, String str) {
        if (map.containsKey(str)) {
            Object obj = map.get(str);
            if (obj == null) {
                return null;
            }
            if (obj instanceof Integer) {
                return (Integer) obj;
            }
            try {
                return Integer.valueOf(Integer.parseInt(obj.toString()));
            } catch (NumberFormatException unused) {
                Log.e(TAG, "Error converting value of <" + map.get(str) + "> for key '" + str + "'");
                return null;
            }
        }
        Log.w(TAG, "Could not find property with name '" + str + "'");
        return null;
    }

    public static Long getLongProperty(Map<String, Object> map, String str) {
        if (map.containsKey(str)) {
            Object obj = map.get(str);
            if (obj == null) {
                return null;
            }
            if (obj instanceof Long) {
                return (Long) obj;
            }
            try {
                return Long.valueOf(Long.parseLong(obj.toString()));
            } catch (NumberFormatException unused) {
                Log.e(TAG, "Error converting value of <" + map.get(str) + "> for key '" + str + "'");
                return null;
            }
        }
        Log.w(TAG, "Could not find property with name '" + str + "'");
        return null;
    }

    public String toString() {
        return "MetadataObject{properties: " + this.properties.size() + '}';
    }
}
