package com.brightcove.player.offline;

import com.google.android.exoplayer2.source.dash.manifest.DashManifest;
import com.google.android.exoplayer2.source.dash.manifest.DashManifestParser;
import com.google.android.exoplayer2.upstream.Loader;
import java.io.File;

/* loaded from: classes2.dex */
public class MediaPresentationDescriptionLoadable implements Loader.Loadable {
    private static final String TAG = "com.brightcove.player.offline.MediaPresentationDescriptionLoadable";
    private File downloadDirectory;
    private File manifestFile;
    private String manifestUrl;
    private DashManifest mediaPresentationDescription;
    private DashManifestParser mpdParser;

    @Override // com.google.android.exoplayer2.upstream.Loader.Loadable
    public void cancelLoad() {
    }

    public MediaPresentationDescriptionLoadable(DashManifestParser dashManifestParser, String str, File file) {
        this.mpdParser = dashManifestParser;
        this.downloadDirectory = file;
        this.manifestUrl = str;
    }

    public DashManifest getResult() {
        return this.mediaPresentationDescription;
    }

    /* JADX WARN: Removed duplicated region for block: B:38:0x00b3  */
    /* JADX WARN: Removed duplicated region for block: B:45:0x00c5  */
    @Override // com.google.android.exoplayer2.upstream.Loader.Loadable
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void load() throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 207
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.offline.MediaPresentationDescriptionLoadable.load():void");
    }

    public File getManifestFile() {
        return this.manifestFile;
    }
}
