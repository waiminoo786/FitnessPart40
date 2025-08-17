package com.brightcove.player.util;

import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import java.util.HashMap;

/* loaded from: classes2.dex */
public class EventUtil {
    public static void emit(EventEmitter eventEmitter, String str, Video video) {
        if (video == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.VIDEO_REQUIRED));
        }
        HashMap map = new HashMap();
        map.put("video", video);
        eventEmitter.emit(str, map);
    }

    public static void emit(EventEmitter eventEmitter, String str, Video video, Source source) {
        if (video == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.VIDEO_REQUIRED));
        }
        if (source == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.SOURCE_REQUIRED));
        }
        HashMap map = new HashMap();
        map.put("video", video);
        map.put("source", source);
        eventEmitter.emit(str, map);
    }
}
