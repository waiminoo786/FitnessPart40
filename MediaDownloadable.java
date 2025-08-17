package com.brightcove.player.offline;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import com.brightcove.player.edge.OfflineStoreManager;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.Video;
import com.brightcove.player.network.DownloadManager;
import com.brightcove.player.network.DownloadStatus;
import com.brightcove.player.store.DownloadRequestSet;
import com.brightcove.player.store.OfflineVideo;
import com.brightcove.player.util.FileUtil;
import io.reactivex.functions.Consumer;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes2.dex */
public abstract class MediaDownloadable {
    public static final String AUDIO_LANGUAGES = "AUDIO_LANGUAGES";
    public static final String AUDIO_LANGUAGE_ROLES = "AUDIO_LANGUAGE_ROLES";
    public static final String CAPTIONS = "CAPTIONS";
    public static final String DEFAULT_MPD_NAME = "master.mpd";
    private static final ConcurrentHashMap<DeliveryType, Constructor<? extends MediaDownloadable>> DOWNLOADABLE_MAP = new ConcurrentHashMap<>();
    private static final String NO_MEDIA_FILE = ".nomedia";
    private static final String TAG = "com.brightcove.player.offline.MediaDownloadable";
    public static final String VIDEO_RENDITIONS = "VIDEO_RENDITIONS";
    protected final Context context;
    protected final DownloadEventListener downloadEventListener;
    protected final DownloadManager downloadManager;
    private Long downloadRequestSetKey;
    protected long estimatedSize;
    protected final RequestConfig requestConfig;
    private final OfflineStoreManager storeManager;
    protected final Video video;
    protected final Bundle configurationBundle = new Bundle();
    private final DownloadManager.Listener listener = new DownloadManager.Listener() { // from class: com.brightcove.player.offline.MediaDownloadable.1
        @Override // com.brightcove.player.network.DownloadManager.Listener
        public void onChanged(DownloadStatus downloadStatus) {
            if (downloadStatus.getCode() == -4) {
                MediaDownloadable.this.onMediaDownloadPaused(downloadStatus);
            } else {
                MediaDownloadable.this.onMediaDownloadProgress(downloadStatus);
            }
        }

        @Override // com.brightcove.player.network.DownloadManager.Listener
        public void onCompleted(DownloadStatus downloadStatus) throws SecurityException {
            MediaDownloadable.this.onMediaDownloadComplete(downloadStatus);
        }

        @Override // com.brightcove.player.network.DownloadManager.Listener
        public void onFailed(DownloadStatus downloadStatus) {
            MediaDownloadable.this.onMediaDownloadFailed(downloadStatus);
        }

        @Override // com.brightcove.player.network.DownloadManager.Listener
        public void onCancelled() throws SecurityException {
            MediaDownloadable.this.onMediaDownloadCancelled();
        }

        @Override // com.brightcove.player.network.DownloadManager.Listener
        public void onDeleted() throws SecurityException {
            MediaDownloadable.this.onMediaDownloadDeleted();
        }
    };

    public interface DownloadEventListener {
        void onDownloadCanceled(Video video);

        void onDownloadCompleted(Video video, DownloadStatus downloadStatus);

        void onDownloadDeleted(Video video);

        void onDownloadFailed(Video video, DownloadStatus downloadStatus);

        void onDownloadPaused(Video video, DownloadStatus downloadStatus);

        void onDownloadProgress(Video video, DownloadStatus downloadStatus);

        void onDownloadRequested(Video video);

        void onDownloadStarted(Video video, long j, Map<String, Serializable> map);
    }

    public interface MediaFormatListener {
        void onResult(MediaDownloadable mediaDownloadable, Bundle bundle);
    }

    public interface OnVideoSizeCallback {
        void onVideoSizeEstimated(long j);
    }

    public abstract void getMediaFormatTracksAvailable(MediaFormatListener mediaFormatListener);

    protected abstract HashMap<String, Serializable> getMediaProperties();

    public MediaDownloadable(Context context, Video video, DownloadEventListener downloadEventListener, RequestConfig requestConfig) {
        this.context = context.getApplicationContext();
        this.video = video;
        this.downloadEventListener = downloadEventListener;
        requestConfig = requestConfig == null ? new RequestConfig() : requestConfig;
        this.requestConfig = requestConfig;
        requestConfig.setTitle(video.getName());
        OfflineStoreManager offlineStoreManager = OfflineStoreManager.getInstance(context);
        this.storeManager = offlineStoreManager;
        this.downloadManager = DownloadManager.getInstance(context);
        OfflineVideo offlineVideoFindOfflineVideo = offlineStoreManager.findOfflineVideo(video.getId());
        if (offlineVideoFindOfflineVideo != null) {
            setupDownloadRequestSet(offlineVideoFindOfflineVideo.getDownloadRequestSet());
        }
    }

    private void setupDownloadRequestSet(DownloadRequestSet downloadRequestSet) {
        if (downloadRequestSet != null) {
            this.downloadRequestSetKey = downloadRequestSet.getKey();
            this.estimatedSize = downloadRequestSet.getEstimatedSize();
            int statusCode = downloadRequestSet.getStatusCode();
            if (statusCode == 8 || statusCode == 16 || statusCode == 0) {
                return;
            }
            this.downloadManager.addListener(this.downloadRequestSetKey, this.listener);
        }
    }

    public static void registerDownloadable(DeliveryType deliveryType, Class<? extends MediaDownloadable> cls) {
        try {
            DOWNLOADABLE_MAP.put(deliveryType, cls.getConstructor(Context.class, Video.class, DownloadEventListener.class, RequestConfig.class));
        } catch (NoSuchMethodException e) {
            Log.e(TAG, "Failed to register media downloadable", e);
        }
    }

    public static MediaDownloadable create(Context context, Video video, DownloadEventListener downloadEventListener, RequestConfig requestConfig) {
        if (!video.isOfflinePlaybackAllowed()) {
            return null;
        }
        Map<DeliveryType, SourceCollection> sourceCollections = video.getSourceCollections();
        for (Map.Entry<DeliveryType, Constructor<? extends MediaDownloadable>> entry : DOWNLOADABLE_MAP.entrySet()) {
            if (sourceCollections.containsKey(entry.getKey())) {
                try {
                    return entry.getValue().newInstance(context, video, downloadEventListener, requestConfig);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to createLicenseManager media downloadable", e);
                }
            }
        }
        return null;
    }

    public static MediaDownloadable create(Context context, String str, DownloadEventListener downloadEventListener, RequestConfig requestConfig) {
        return create(context, Video.createVideo(str), downloadEventListener, requestConfig);
    }

    public void setVideoBitrate(int i) {
        this.requestConfig.setVideoBitrate(i);
    }

    private void deleteDownloadDirectory() {
        OfflineVideo offlineVideoFindOfflineVideo = this.storeManager.findOfflineVideo(this.video.getId());
        if (offlineVideoFindOfflineVideo != null) {
            UUID key = offlineVideoFindOfflineVideo.getKey();
            File downloadDirectory = offlineVideoFindOfflineVideo.getDownloadDirectory();
            if (downloadDirectory == null || key == null) {
                return;
            }
            String absolutePath = downloadDirectory.getAbsolutePath();
            if (!absolutePath.endsWith(key.toString()) || FileUtil.delete(downloadDirectory)) {
                return;
            }
            Log.w(TAG, "Failed to delete directory: " + absolutePath);
        }
    }

    public File getDownloadDirectory() throws IOException {
        String id = this.video.getId();
        OfflineVideo offlineVideoFindOfflineVideo = this.storeManager.findOfflineVideo(id);
        if (offlineVideoFindOfflineVideo == null) {
            OfflineVideo offlineVideo = new OfflineVideo();
            offlineVideo.setVideoId(id);
            offlineVideoFindOfflineVideo = (OfflineVideo) this.storeManager.saveEntity(offlineVideo);
        }
        File downloadDirectory = offlineVideoFindOfflineVideo.getDownloadDirectory();
        if (downloadDirectory != null) {
            return downloadDirectory;
        }
        File downloadPath = this.requestConfig.getDownloadPath();
        if (downloadPath == null) {
            downloadPath = this.context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        }
        if (downloadPath.isDirectory() || downloadPath.mkdirs()) {
            File file = new File(downloadPath, NO_MEDIA_FILE);
            if (!file.isFile()) {
                try {
                    file.createNewFile();
                } catch (IOException unused) {
                    Log.w(TAG, "Failed to createLicenseManager file: " + file.getAbsolutePath());
                }
            }
        } else {
            Log.w(TAG, "Download path is not valid:" + downloadPath.getAbsolutePath());
        }
        String string = offlineVideoFindOfflineVideo.getKey().toString();
        return !downloadPath.getAbsolutePath().endsWith(string) ? new File(downloadPath, string) : downloadPath;
    }

    public long getEstimatedSize() {
        return this.estimatedSize;
    }

    public void estimatedSize(OnVideoSizeCallback onVideoSizeCallback) {
        onVideoSizeCallback.onVideoSizeEstimated(this.estimatedSize);
    }

    public Bundle getConfigurationBundle() {
        Bundle bundle = new Bundle();
        bundle.putAll(this.configurationBundle);
        return bundle;
    }

    public void setConfigurationBundle(Bundle bundle) {
        if (bundle != null) {
            this.configurationBundle.clear();
            this.configurationBundle.putAll(bundle);
        }
    }

    protected void enqueueDownloadRequest(final DownloadManager.Request... requestArr) {
        if (this.downloadRequestSetKey != null) {
            throw new IllegalStateException("Downloads have been enqueued already for media: " + this.video.getName());
        }
        this.downloadManager.createDownloadRequestSet(this.requestConfig, this.estimatedSize, this.listener).subscribe(new Consumer() { // from class: com.brightcove.player.offline.MediaDownloadable$$ExternalSyntheticLambda0
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                this.f$0.m255xb9338100(requestArr, (DownloadRequestSet) obj);
            }
        });
    }

    /* renamed from: lambda$enqueueDownloadRequest$0$com-brightcove-player-offline-MediaDownloadable */
    /* synthetic */ void m255xb9338100(DownloadManager.Request[] requestArr, DownloadRequestSet downloadRequestSet) throws Exception {
        this.storeManager.saveOfflineVideo(this.video, getDownloadDirectory(), downloadRequestSet);
        onMediaDownloadStarted();
        this.downloadManager.enqueueDownload(downloadRequestSet, requestArr).subscribe();
        if (this.downloadRequestSetKey == null) {
            setupDownloadRequestSet(downloadRequestSet);
        }
    }

    protected void onMediaDownloadRequested() {
        Log.v(TAG, "Processing request to download media: " + this.video.getName());
        DownloadEventListener downloadEventListener = this.downloadEventListener;
        if (downloadEventListener != null) {
            downloadEventListener.onDownloadRequested(this.video);
        }
    }

    protected void onMediaDownloadStarted() {
        Log.d(TAG, "Started to download media: " + this.video.getName());
        DownloadEventListener downloadEventListener = this.downloadEventListener;
        if (downloadEventListener != null) {
            downloadEventListener.onDownloadStarted(this.video, this.estimatedSize, getMediaProperties());
        }
    }

    protected void onMediaDownloadPaused(DownloadStatus downloadStatus) {
        Log.v(TAG, "Paused download of media: " + this.video.getName());
        DownloadEventListener downloadEventListener = this.downloadEventListener;
        if (downloadEventListener != null) {
            downloadEventListener.onDownloadPaused(this.video, downloadStatus);
        }
    }

    protected void onMediaDownloadProgress(DownloadStatus downloadStatus) {
        Log.v(TAG, "Download in progress for media: " + this.video.getName());
        DownloadEventListener downloadEventListener = this.downloadEventListener;
        if (downloadEventListener != null) {
            downloadEventListener.onDownloadProgress(this.video, downloadStatus);
        }
    }

    protected void onMediaDownloadComplete(DownloadStatus downloadStatus) throws SecurityException {
        this.storeManager.saveOfflineVideo(this.video);
        Log.d(TAG, "Finished downloading media: " + this.video.getName());
        this.downloadManager.removeListener(this.listener);
        DownloadEventListener downloadEventListener = this.downloadEventListener;
        if (downloadEventListener != null) {
            downloadEventListener.onDownloadCompleted(this.video, downloadStatus);
        }
    }

    protected void onMediaDownloadFailed(DownloadStatus downloadStatus) {
        Log.w(TAG, String.format("Failed to download media[%s], reason[%d]", this.video.getName(), Integer.valueOf(downloadStatus.getReason())));
        this.downloadManager.removeListener(this.listener);
        DownloadEventListener downloadEventListener = this.downloadEventListener;
        if (downloadEventListener != null) {
            downloadEventListener.onDownloadFailed(this.video, downloadStatus);
        }
    }

    @OfflineStoreManager.CanChangeDownloadIdentifier
    protected void onMediaDownloadCancelled() throws SecurityException {
        Log.d(TAG, String.format("Cancelled download of media[%s]", this.video.getName()));
        this.downloadManager.removeListener(this.listener);
        deleteDownloadDirectory();
        DownloadEventListener downloadEventListener = this.downloadEventListener;
        if (downloadEventListener != null) {
            downloadEventListener.onDownloadCanceled(this.video);
        }
        this.storeManager.changeDownloadIdentifier(this.video);
    }

    @OfflineStoreManager.CanChangeDownloadIdentifier
    protected void onMediaDownloadDeleted() throws SecurityException {
        Log.d(TAG, String.format("Deleted downloaded media[%s]", this.video.getName()));
        this.downloadManager.removeListener(this.listener);
        deleteDownloadDirectory();
        DownloadEventListener downloadEventListener = this.downloadEventListener;
        if (downloadEventListener != null) {
            downloadEventListener.onDownloadDeleted(this.video);
        }
        this.storeManager.changeDownloadIdentifier(this.video);
    }

    public boolean requestDownload() {
        onMediaDownloadRequested();
        try {
            FileUtil.StrictMode.makeReadWriteDirectory(getDownloadDirectory());
            return true;
        } catch (IllegalArgumentException e) {
            Log.w(TAG, "Download path is not valid", e);
            return false;
        }
    }

    public int pauseDownload() {
        return this.downloadManager.pauseDownload(this.downloadRequestSetKey).getCode();
    }

    public int resumeDownload() {
        return this.downloadManager.resumeDownload(this.downloadRequestSetKey).getCode();
    }

    private boolean removeDownload(boolean z) {
        DownloadRequestSet downloadRequestSet;
        String id = this.video.getId();
        OfflineVideo offlineVideoFindOfflineVideo = this.storeManager.findOfflineVideo(id);
        if (offlineVideoFindOfflineVideo == null || (downloadRequestSet = offlineVideoFindOfflineVideo.getDownloadRequestSet()) == null) {
            return false;
        }
        if (!z && downloadRequestSet.getStatusCode() == 8) {
            return false;
        }
        this.downloadManager.addListener(downloadRequestSet.getKey(), this.listener);
        this.downloadManager.deleteDownload(downloadRequestSet);
        if (!z) {
            return true;
        }
        this.storeManager.deleteOfflineVideo(id);
        return true;
    }

    public boolean cancelDownload() {
        return removeDownload(false);
    }

    public boolean deleteDownload() {
        return removeDownload(true);
    }

    public DownloadStatus getDownloadStatus() {
        OfflineVideo offlineVideoFindOfflineVideo = this.storeManager.findOfflineVideo(this.video.getId());
        return this.downloadManager.getDownloadStatus(offlineVideoFindOfflineVideo == null ? null : offlineVideoFindOfflineVideo.getDownloadRequestSet());
    }

    protected DownloadManager.Request createDownloadRequest(Uri uri, Uri uri2) {
        return new DownloadManager.Request(uri).setLocalUri(uri2).setNotificationVisibility(2).setAllowedOverMobile(this.requestConfig.isMobileDownloadAllowed()).setAllowedOverWifi(this.requestConfig.isWifiDownloadAllowed()).setAllowedOverBluetooth(this.requestConfig.isBluetoothDownloadAllowed()).setAllowedOverRoaming(this.requestConfig.isRoamingDownloadAllowed()).setAllowedOverMetered(this.requestConfig.isMeteredDownloadAllowed()).setVisibleInDownloadsUi(false);
    }
}
