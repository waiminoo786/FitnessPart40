package com.brightcove.player.util;

import android.util.Log;
import com.brightcove.player.event.EventEmitter;
import java.util.HashMap;

/* loaded from: classes2.dex */
public final class EventEmitterUtil {
    private static final String TAG = "EventEmitterUtil";

    public static void emitError(EventEmitter eventEmitter, String str, Exception exc) {
        Log.e(TAG, str, exc);
        HashMap map = new HashMap();
        map.put("message", str + ": " + exc.getMessage());
        eventEmitter.emit("error", map);
    }

    public static void emitError(EventEmitter eventEmitter, String str) {
        Log.e(TAG, str);
        HashMap map = new HashMap();
        map.put("message", str);
        eventEmitter.emit("error", map);
    }
}
