package com.brightcove.player.util;

import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.util.Log;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.regex.Pattern;

/* loaded from: classes2.dex */
public class CodecUtil {
    public static final String ATMOS_AUDIO_CODEC_PATTERN = "audio/(a|ea|e)c(3|-3)-?j?o?c?";
    public static final String EC3_CODEC_PATTERN_STRING = "(a|ea|e)c(3|-3)-?j?o?c?";
    private static final String TAG = "CodecUtil";
    private Boolean deviceHasDolbyAtmosSupport = null;

    public ArrayList<MediaCodecInfo> getMediaCodecInfoList() {
        ArrayList<MediaCodecInfo> arrayList = new ArrayList<>();
        try {
            arrayList.addAll(Arrays.asList(new MediaCodecList(1).getCodecInfos()));
        } catch (Exception e) {
            Log.e(TAG, "Impossible to get media codec list: " + e.getMessage());
        }
        return arrayList;
    }

    public boolean deviceHasDolbyAtmosSupport() {
        Boolean bool = this.deviceHasDolbyAtmosSupport;
        if (bool == null) {
            ArrayList<MediaCodecInfo> mediaCodecInfoList = getMediaCodecInfoList();
            Pattern patternCompile = Pattern.compile(ATMOS_AUDIO_CODEC_PATTERN, 2);
            Iterator<MediaCodecInfo> it = mediaCodecInfoList.iterator();
            while (true) {
                if (!it.hasNext()) {
                    Log.d(TAG, "Dolby Atmos is not supported");
                    this.deviceHasDolbyAtmosSupport = false;
                    return false;
                }
                for (String str : it.next().getSupportedTypes()) {
                    if (patternCompile.matcher(str).matches()) {
                        Log.d(TAG, "Dolby Atmos is supported");
                        this.deviceHasDolbyAtmosSupport = true;
                        return true;
                    }
                }
            }
        } else {
            return bool.booleanValue();
        }
    }
}
