package com.brightcove.player.util;

import android.content.Context;
import android.graphics.Point;
import android.view.Display;
import android.view.WindowManager;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.mediacodec.MediaCodecUtil;
import com.google.android.exoplayer2.source.dash.manifest.Representation;
import com.google.android.exoplayer2.util.Util;
import java.util.List;

/* loaded from: classes2.dex */
public final class VideoFormatSelectorUtil {
    private static final float FRACTION_TO_CONSIDER_FULLSCREEN = 0.98f;

    public static int[] selectVideoFormatsForDefaultDisplay(Context context, List<? extends Representation> list, String[] strArr, boolean z) throws MediaCodecUtil.DecoderQueryException {
        Point viewportSize = getViewportSize(context);
        return selectVideoFormats(list, strArr, z, true, viewportSize.x, viewportSize.y);
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x0064  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static int[] selectVideoFormats(java.util.List<? extends com.google.android.exoplayer2.source.dash.manifest.Representation> r17, java.lang.String[] r18, boolean r19, boolean r20, int r21, int r22) throws com.google.android.exoplayer2.mediacodec.MediaCodecUtil.DecoderQueryException {
        /*
            r0 = r17
            java.util.ArrayList r1 = new java.util.ArrayList
            r1.<init>()
            int r2 = com.google.android.exoplayer2.mediacodec.MediaCodecUtil.maxH264DecodableFrameSize()
            int r3 = r17.size()
            r4 = 2147483647(0x7fffffff, float:NaN)
            r5 = 0
        L13:
            if (r5 >= r3) goto L6d
            java.lang.Object r6 = r0.get(r5)
            com.google.android.exoplayer2.source.dash.manifest.Representation r6 = (com.google.android.exoplayer2.source.dash.manifest.Representation) r6
            com.google.android.exoplayer2.Format r6 = r6.format
            r7 = r18
            r8 = r19
            boolean r9 = isFormatPlayable(r6, r7, r8, r2)
            if (r9 == 0) goto L64
            java.lang.Integer r9 = java.lang.Integer.valueOf(r5)
            r1.add(r9)
            int r9 = r6.width
            if (r9 <= 0) goto L64
            int r9 = r6.height
            if (r9 <= 0) goto L64
            int r9 = r6.width
            int r10 = r6.height
            r11 = r20
            r12 = r21
            r13 = r22
            android.graphics.Point r9 = getMaxVideoSizeInViewport(r11, r12, r13, r9, r10)
            int r10 = r6.width
            int r14 = r6.height
            int r10 = r10 * r14
            int r14 = r6.width
            int r15 = r9.x
            float r15 = (float) r15
            r16 = 1065017672(0x3f7ae148, float:0.98)
            float r15 = r15 * r16
            int r15 = (int) r15
            if (r14 < r15) goto L6a
            int r6 = r6.height
            int r9 = r9.y
            float r9 = (float) r9
            float r9 = r9 * r16
            int r9 = (int) r9
            if (r6 < r9) goto L6a
            if (r10 >= r4) goto L6a
            r4 = r10
            goto L6a
        L64:
            r11 = r20
            r12 = r21
            r13 = r22
        L6a:
            int r5 = r5 + 1
            goto L13
        L6d:
            int r2 = r1.size()
            int r2 = r2 + (-1)
        L73:
            if (r2 < 0) goto L9c
            java.lang.Object r3 = r1.get(r2)
            java.lang.Integer r3 = (java.lang.Integer) r3
            int r3 = r3.intValue()
            java.lang.Object r3 = r0.get(r3)
            com.google.android.exoplayer2.source.dash.manifest.Representation r3 = (com.google.android.exoplayer2.source.dash.manifest.Representation) r3
            com.google.android.exoplayer2.Format r3 = r3.format
            int r5 = r3.width
            if (r5 <= 0) goto L99
            int r5 = r3.height
            if (r5 <= 0) goto L99
            int r5 = r3.width
            int r3 = r3.height
            int r5 = r5 * r3
            if (r5 <= r4) goto L99
            r1.remove(r2)
        L99:
            int r2 = r2 + (-1)
            goto L73
        L9c:
            int[] r0 = toArray(r1)
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.util.VideoFormatSelectorUtil.selectVideoFormats(java.util.List, java.lang.String[], boolean, boolean, int, int):int[]");
    }

    private static int[] toArray(List<Integer> list) {
        if (list == null) {
            return null;
        }
        int size = list.size();
        int[] iArr = new int[size];
        for (int i = 0; i < size; i++) {
            iArr[i] = list.get(i).intValue();
        }
        return iArr;
    }

    private static boolean isFormatPlayable(Format format, String[] strArr, boolean z, int i) {
        if (strArr != null && !Util.contains(strArr, format.containerMimeType)) {
            return false;
        }
        if (!z || (format.width < 1280 && format.height < 720)) {
            return format.width <= 0 || format.height <= 0 || format.width * format.height <= i;
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x0010  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static android.graphics.Point getMaxVideoSizeInViewport(boolean r3, int r4, int r5, int r6, int r7) {
        /*
            if (r3 == 0) goto L10
            r3 = 1
            r0 = 0
            if (r6 <= r7) goto L8
            r1 = r3
            goto L9
        L8:
            r1 = r0
        L9:
            if (r4 <= r5) goto Lc
            goto Ld
        Lc:
            r3 = r0
        Ld:
            if (r1 == r3) goto L10
            goto L13
        L10:
            r2 = r5
            r5 = r4
            r4 = r2
        L13:
            int r3 = r6 * r4
            int r0 = r7 * r5
            if (r3 < r0) goto L23
            android.graphics.Point r3 = new android.graphics.Point
            int r4 = com.google.android.exoplayer2.util.Util.ceilDivide(r0, r6)
            r3.<init>(r5, r4)
            return r3
        L23:
            android.graphics.Point r5 = new android.graphics.Point
            int r3 = com.google.android.exoplayer2.util.Util.ceilDivide(r3, r7)
            r5.<init>(r3, r4)
            return r5
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.util.VideoFormatSelectorUtil.getMaxVideoSizeInViewport(boolean, int, int, int, int):android.graphics.Point");
    }

    private static Point getViewportSize(Context context) {
        if (Util.MODEL != null && Util.MODEL.startsWith("BRAVIA") && context.getPackageManager().hasSystemFeature("com.sony.dtv.hardware.panel.qfhd")) {
            return new Point(3840, 2160);
        }
        return getDisplaySize(((WindowManager) context.getSystemService("window")).getDefaultDisplay());
    }

    private static Point getDisplaySize(Display display) {
        Point point = new Point();
        getDisplaySizeV17(display, point);
        return point;
    }

    private static void getDisplaySizeV17(Display display, Point point) {
        display.getRealSize(point);
    }

    private VideoFormatSelectorUtil() {
    }
}
