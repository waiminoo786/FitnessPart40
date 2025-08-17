package com.brightcove.player.model;

import com.google.android.exoplayer2.util.MimeTypes;

/* loaded from: classes2.dex */
public enum DeliveryType {
    UNKNOWN("UNKNOWN"),
    MP4(MimeTypes.VIDEO_MP4),
    HLS("application/vnd.apple.mpegurl"),
    FLV(MimeTypes.VIDEO_FLV),
    WVM("video/wvm"),
    DASH("video/mpeg-dash");

    private final String type;

    DeliveryType(String str) {
        this.type = str;
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.type;
    }

    public static DeliveryType getDeliveryTypeByName(String str) {
        DeliveryType deliveryType = UNKNOWN;
        if (str == null) {
            return deliveryType;
        }
        DeliveryType deliveryType2 = MP4;
        if (!deliveryType2.type.equals(str) && !deliveryType2.name().equals(str)) {
            deliveryType2 = HLS;
            if (!deliveryType2.type.equals(str) && !deliveryType2.name().equals(str)) {
                deliveryType2 = FLV;
                if (!deliveryType2.type.equals(str) && !deliveryType2.name().equals(str)) {
                    deliveryType2 = WVM;
                    if (!deliveryType2.type.equals(str) && !deliveryType2.name().equals(str)) {
                        deliveryType2 = DASH;
                        if (!deliveryType2.type.equals(str) && !deliveryType2.name().equals(str)) {
                            return deliveryType;
                        }
                    }
                }
            }
        }
        return deliveryType2;
    }
}
