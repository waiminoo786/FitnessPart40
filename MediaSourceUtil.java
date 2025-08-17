package com.brightcove.player.util;

import android.net.Uri;
import com.brightcove.player.C1216C;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.source.dash.manifest.AdaptationSet;
import com.google.android.exoplayer2.source.dash.manifest.DashManifest;
import com.google.android.exoplayer2.source.dash.manifest.RangedUri;
import com.google.android.exoplayer2.source.dash.manifest.Representation;
import com.google.android.exoplayer2.source.hls.HlsManifest;
import com.google.android.exoplayer2.source.hls.playlist.HlsMasterPlaylist;
import com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist;
import com.google.android.exoplayer2.util.MimeTypes;

/* loaded from: classes2.dex */
public final class MediaSourceUtil {
    public static String getBrightcoveRoleValue(int i) {
        return (i & 4096) != 0 ? "main" : (i & 8192) != 0 ? C1216C.DASH_ROLE_ALTERNATE_VALUE : (i & 16384) != 0 ? "caption" : (32768 & i) != 0 ? "subtitle" : (65536 & i) != 0 ? "supplementary" : (131072 & i) != 0 ? "commentary" : (262144 & i) != 0 ? "sub" : (i & 16) != 0 ? "dub" : (i & 512) != 0 ? "description" : "";
    }

    public static int findTrackType(Format format) {
        String str = format.containerMimeType;
        if (MimeTypes.isVideo(str)) {
            return 2;
        }
        if (MimeTypes.isAudio(str)) {
            return 1;
        }
        return MimeTypes.isText(str) ? 3 : -1;
    }

    public static String findRenditionUrl(Object obj, int i, Format format) {
        HlsMultivariantPlaylist hlsMultivariantPlaylist;
        if (obj instanceof DashManifest) {
            return findRenditionUrl((DashManifest) obj, i, format);
        }
        if (!(obj instanceof HlsManifest) || (hlsMultivariantPlaylist = ((HlsManifest) obj).multivariantPlaylist) == null) {
            return null;
        }
        return findRenditionUrl(hlsMultivariantPlaylist, i, format);
    }

    public static String findRenditionUrl(Object obj, Format format) {
        return findRenditionUrl(obj, findTrackType(format), format);
    }

    public static String findRenditionUrl(DashManifest dashManifest, int i, Format format) {
        int periodCount = dashManifest.getPeriodCount();
        for (int i2 = 0; i2 < periodCount; i2++) {
            for (AdaptationSet adaptationSet : dashManifest.getPeriod(i2).adaptationSets) {
                if (adaptationSet.type == i) {
                    for (Representation representation : adaptationSet.representations) {
                        if (format.f331id.equals(representation.format.f331id)) {
                            return findInitializationUri(representation).toString();
                        }
                    }
                }
            }
        }
        return null;
    }

    public static Uri findInitializationUri(Representation representation) {
        String str = representation.baseUrls.get(0).url;
        RangedUri indexUri = representation.getIndexUri();
        RangedUri initializationUri = representation.getInitializationUri();
        if (initializationUri != null && (indexUri = initializationUri.attemptMerge(indexUri, str)) == null) {
            indexUri = initializationUri;
        }
        return indexUri == null ? Uri.parse(representation.baseUrls.get(0).url) : indexUri.resolveUri(str);
    }

    @Deprecated
    public static String findRenditionUrl(HlsMasterPlaylist hlsMasterPlaylist, int i, Format format) {
        return findRenditionUrl((HlsMultivariantPlaylist) hlsMasterPlaylist, i, format);
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x0025  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String findRenditionUrl(com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist r3, int r4, com.google.android.exoplayer2.Format r5) {
        /*
            r0 = 0
            if (r4 == 0) goto L25
            r1 = 1
            if (r4 == r1) goto L21
            r1 = 2
            if (r4 == r1) goto L25
            r1 = 3
            if (r4 == r1) goto L1e
            java.util.ArrayList r4 = new java.util.ArrayList
            r4.<init>()
            java.util.List<com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist$Variant> r1 = r3.variants
            java.util.List<com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist$Rendition> r2 = r3.audios
            r4.addAll(r2)
            java.util.List<com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist$Rendition> r3 = r3.subtitles
            r4.addAll(r3)
            goto L28
        L1e:
            java.util.List<com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist$Rendition> r4 = r3.subtitles
            goto L23
        L21:
            java.util.List<com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist$Rendition> r4 = r3.audios
        L23:
            r1 = r0
            goto L28
        L25:
            java.util.List<com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist$Variant> r1 = r3.variants
            r4 = r0
        L28:
            if (r4 == 0) goto L4e
            boolean r3 = r4.isEmpty()
            if (r3 != 0) goto L4e
            java.util.Iterator r3 = r4.iterator()
        L34:
            boolean r4 = r3.hasNext()
            if (r4 == 0) goto L4e
            java.lang.Object r4 = r3.next()
            com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist$Rendition r4 = (com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist.Rendition) r4
            com.google.android.exoplayer2.Format r2 = r4.format
            if (r2 != r5) goto L34
            android.net.Uri r2 = r4.url
            if (r2 == 0) goto L34
            android.net.Uri r3 = r4.url
            java.lang.String r0 = r3.toString()
        L4e:
            if (r1 == 0) goto L74
            boolean r3 = r1.isEmpty()
            if (r3 != 0) goto L74
            java.util.Iterator r3 = r1.iterator()
        L5a:
            boolean r4 = r3.hasNext()
            if (r4 == 0) goto L74
            java.lang.Object r4 = r3.next()
            com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist$Variant r4 = (com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist.Variant) r4
            com.google.android.exoplayer2.Format r1 = r4.format
            if (r1 != r5) goto L5a
            android.net.Uri r1 = r4.url
            if (r1 == 0) goto L5a
            android.net.Uri r3 = r4.url
            java.lang.String r0 = r3.toString()
        L74:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.util.MediaSourceUtil.findRenditionUrl(com.google.android.exoplayer2.source.hls.playlist.HlsMultivariantPlaylist, int, com.google.android.exoplayer2.Format):java.lang.String");
    }

    public static int getBrightcoveRoleFlag(String str) {
        if (str == null) {
            return 0;
        }
        str.hashCode();
        switch (str) {
        }
        return 0;
    }
}
