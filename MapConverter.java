package com.brightcove.player.store;

import android.text.TextUtils;
import com.brightcove.player.util.Convert;
import io.requery.Converter;
import java.io.Serializable;
import java.util.Collections;
import java.util.Map;

/* loaded from: classes2.dex */
public class MapConverter<K extends Serializable, V extends Serializable> implements Converter<Map<K, V>, String> {
    @Override // io.requery.Converter
    public Integer getPersistedSize() {
        return null;
    }

    @Override // io.requery.Converter
    public Class<Map<K, V>> getMappedType() {
        return (Class<Map<K, V>>) Collections.emptyMap().getClass();
    }

    @Override // io.requery.Converter
    public Class<String> getPersistedType() {
        return String.class;
    }

    @Override // io.requery.Converter
    public String convertToPersisted(Map<K, V> map) {
        if (map == null) {
            return null;
        }
        return Convert.toJsonString(map);
    }

    @Override // io.requery.Converter
    public Map<K, V> convertToMapped(Class<? extends Map<K, V>> cls, String str) {
        if (TextUtils.isEmpty(str)) {
            return Collections.emptyMap();
        }
        return Collections.unmodifiableMap((Map) Convert.Lazy.UTC_GSON.fromJson(str, (Class) cls));
    }
}
