package com.brightcove.player.network;

import android.net.Uri;
import com.brightcove.player.network.DownloadManager;
import com.brightcove.player.offline.RequestConfig;
import com.brightcove.player.store.DownloadRequestSet;
import io.reactivex.Observable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Map;

/* loaded from: classes2.dex */
public interface IDownloadManager {

    public interface IRequest {

        @Retention(RetentionPolicy.SOURCE)
        public @interface Visibility {
        }

        String getDescription();

        long getEstimatedSize();

        Map<String, String> getHeaders();

        Uri getLocalUri();

        String getMimeType();

        int getNotificationVisibility();

        Uri getRemoteUri();

        String getTitle();

        boolean isAllowScanningByMediaScanner();

        boolean isAllowedOverBluetooth();

        boolean isAllowedOverMetered();

        boolean isAllowedOverMobile();

        boolean isAllowedOverRoaming();

        boolean isAllowedOverWifi();

        boolean isVisibleInDownloadsUi();
    }

    Observable<DownloadRequestSet> createDownloadRequestSet(RequestConfig requestConfig, long j, DownloadManager.Listener listener);

    boolean deleteDownload(DownloadRequestSet downloadRequestSet);

    boolean deleteDownload(Long l);

    Observable<DownloadRequestSet> enqueueDownload(DownloadRequestSet downloadRequestSet, IRequest... iRequestArr);

    DownloadStatus getDownloadStatus(DownloadRequestSet downloadRequestSet);

    DownloadStatus getDownloadStatus(Long l);

    DownloadStatus pauseDownload(DownloadRequestSet downloadRequestSet);

    DownloadStatus pauseDownload(Long l);

    DownloadStatus resumeDownload(DownloadRequestSet downloadRequestSet);

    DownloadStatus resumeDownload(Long l);
}
