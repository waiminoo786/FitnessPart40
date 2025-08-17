package com.brightcove.player.offline;

import android.content.Context;
import android.os.Environment;
import java.io.File;

/* loaded from: classes2.dex */
public class ExternalFileCreator implements DownloadFileCreator {
    @Override // com.brightcove.player.offline.DownloadFileCreator
    public File getDownloadsFolder(Context context) {
        return context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
    }
}
