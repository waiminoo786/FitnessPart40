package com.brightcove.player.util.collection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* loaded from: classes2.dex */
public class Multimap<K, V> {
    private Map<K, List<V>> map = new HashMap();

    public List<V> get(K k) {
        List<V> list = this.map.get(k);
        return list == null ? Collections.emptyList() : list;
    }

    public void put(K k, V v) {
        List<V> arrayList = this.map.get(k);
        if (arrayList == null) {
            arrayList = new ArrayList<>();
            this.map.put(k, arrayList);
        }
        arrayList.add(v);
    }

    public int size() {
        Iterator<List<V>> it = this.map.values().iterator();
        int size = 0;
        while (it.hasNext()) {
            size += it.next().size();
        }
        return size;
    }

    public boolean isEmpty() {
        return this.map.isEmpty();
    }
}
