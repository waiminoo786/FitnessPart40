package com.brightcove.player.network;

import android.R;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.res.Resources;
import android.net.NetworkInfo;
import android.net.Uri;
import android.util.Log;
import com.brightcove.player.data.Optional;
import com.brightcove.player.edge.OfflineStoreManager;
import com.brightcove.player.network.ConnectivityMonitor;
import com.brightcove.player.network.IDownloadManager;
import com.brightcove.player.offline.C1332R;
import com.brightcove.player.offline.RequestConfig;
import com.brightcove.player.store.DownloadRequest;
import com.brightcove.player.store.DownloadRequestSet;
import com.brightcove.player.util.Convert;
import com.brightcove.player.util.FileUtil;
import com.brightcove.player.util.Objects;
import com.liulishuo.filedownloader.BaseDownloadTask;
import com.liulishuo.filedownloader.FileDownloadLargeFileListener;
import com.liulishuo.filedownloader.FileDownloader;
import com.liulishuo.filedownloader.exception.FileDownloadGiveUpRetryException;
import com.liulishuo.filedownloader.exception.FileDownloadHttpException;
import com.liulishuo.filedownloader.exception.FileDownloadNetworkPolicyException;
import com.liulishuo.filedownloader.exception.FileDownloadOutOfSpaceException;
import com.transistorsoft.locationmanager.config.TSNotification;
import io.reactivex.Observable;
import io.reactivex.Scheduler;
import io.reactivex.schedulers.Schedulers;
import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.atomic.AtomicBoolean;

/* loaded from: classes2.dex */
public class DownloadManager implements IDownloadManager {
    private static final String ACCEPT_ENCODING_HEADER_KEY = "Accept-Encoding";
    private static final String ACCEPT_ENCODING_IDENTITY = "identity";
    private static final int BATCH_SIZE = 20;
    private static final int NOTIFICATION_ID = 1000;
    private static final int STATUS_DOWNLOADING_REPORT_FREQUENCY_MS = 250;
    private static final String TAG = "DownloadManager";
    private static volatile DownloadManager instance;
    private final ConnectivityMonitor.Listener connectivityListener;
    private final WeakReference<Context> contextReference;
    private ConcurrentSkipListSet<Long> currentDownloadsQueued = new ConcurrentSkipListSet<>();
    public final FileDownloadLargeFileListener downloadListener;
    private final Scheduler.Worker downloadQueueWorker;
    private AtomicBoolean isNextBatchReadyToBeQueued;
    private long lastTimeStatusDownloadingWasReported;
    private final WeakHashMap<Listener, Long> listenerMap;
    private NotificationChannel notificationChannel;
    private final Runnable queueBatchTask;
    private final Object requestSetLock;
    private final OfflineStoreManager storeManager;

    public interface Listener {
        void onCancelled();

        void onChanged(DownloadStatus downloadStatus);

        void onCompleted(DownloadStatus downloadStatus);

        void onDeleted();

        void onFailed(DownloadStatus downloadStatus);
    }

    /* renamed from: lambda$new$0$com-brightcove-player-network-DownloadManager, reason: not valid java name */
    /* synthetic */ void m6368lambda$new$0$combrightcoveplayernetworkDownloadManager(boolean z, NetworkInfo networkInfo) {
        if (z) {
            queueNextBatch();
            return;
        }
        try {
            FileDownloader.getImpl().pauseAll();
        } catch (IllegalStateException unused) {
            Log.w(TAG, "Failed to attempt pausing any active download.");
        }
    }

    /* renamed from: com.brightcove.player.network.DownloadManager$1 */
    class C13261 extends FileDownloadLargeFileListener {
        C13261() {
        }

        @Override // com.liulishuo.filedownloader.FileDownloadLargeFileListener
        protected void pending(BaseDownloadTask baseDownloadTask, long j, long j2) {
            com.brightcove.player.logging.Log.m207v(DownloadManager.TAG, "Waiting to start request # %d: path [%s], bytesDownloaded = %d, totalBytes = %d", Long.valueOf(baseDownloadTask.getId()), baseDownloadTask.getPath(), Long.valueOf(j), Long.valueOf(j2));
        }

        @Override // com.liulishuo.filedownloader.FileDownloadLargeFileListener
        protected void progress(BaseDownloadTask baseDownloadTask, long j, long j2) {
            long id = baseDownloadTask.getId();
            com.brightcove.player.logging.Log.m207v(DownloadManager.TAG, "Downloading request # %d: path [%s], bytesDownloaded = %d, totalBytes = %d", Long.valueOf(id), baseDownloadTask.getPath(), Long.valueOf(j), Long.valueOf(j2));
            onDownloadRequestStateChanged(Long.valueOf(id), 2, 0, j, j2);
        }

        @Override // com.liulishuo.filedownloader.FileDownloadLargeFileListener
        protected void paused(BaseDownloadTask baseDownloadTask, long j, long j2) {
            long id = baseDownloadTask.getId();
            com.brightcove.player.logging.Log.m207v(DownloadManager.TAG, "Paused request # %d: path [%s], bytesDownloaded = %d, totalBytes = %d", Long.valueOf(id), baseDownloadTask.getPath(), Long.valueOf(j), Long.valueOf(j2));
            onDownloadRequestStateChanged(Long.valueOf(id), -1, 4, j, j2);
        }

        @Override // com.liulishuo.filedownloader.FileDownloadListener
        protected void completed(BaseDownloadTask baseDownloadTask) {
            int i;
            int i2;
            long j;
            long j2;
            String path = baseDownloadTask.getPath();
            long id = baseDownloadTask.getId();
            if (FileUtil.StrictMode.isFile(path)) {
                long largeFileSoFarBytes = baseDownloadTask.getLargeFileSoFarBytes();
                long largeFileTotalBytes = baseDownloadTask.getLargeFileTotalBytes();
                i = 0;
                com.brightcove.player.logging.Log.m207v(DownloadManager.TAG, "Finished download of [%s], bytesDownloaded = %d, totalBytes = %d", path, Long.valueOf(largeFileSoFarBytes), Long.valueOf(largeFileTotalBytes));
                i2 = 8;
                j = largeFileSoFarBytes;
                j2 = largeFileTotalBytes;
            } else {
                i = 1001;
                i2 = -1;
                j = 0;
                j2 = 0;
            }
            onDownloadRequestStateChanged(Long.valueOf(id), i2, i, j, j2);
        }

        @Override // com.liulishuo.filedownloader.FileDownloadListener
        protected void error(BaseDownloadTask baseDownloadTask, Throwable th) {
            long id = baseDownloadTask.getId();
            long largeFileSoFarBytes = baseDownloadTask.getLargeFileSoFarBytes();
            long largeFileTotalBytes = baseDownloadTask.getLargeFileTotalBytes();
            com.brightcove.player.logging.Log.m206v(DownloadManager.TAG, "Failed to download request # %d: path [%s], bytesDownloaded = %d, totalBytes = %d", th, Long.valueOf(id), baseDownloadTask.getPath(), Long.valueOf(largeFileSoFarBytes), Long.valueOf(largeFileTotalBytes));
            if (th instanceof FileDownloadNetworkPolicyException) {
                onDownloadRequestStateChanged(Long.valueOf(id), -1, 2, largeFileSoFarBytes, largeFileTotalBytes);
                return;
            }
            if (th instanceof FileDownloadOutOfSpaceException) {
                onDownloadRequestStateChanged(Long.valueOf(id), 16, 1006, largeFileSoFarBytes, largeFileTotalBytes);
                return;
            }
            if (th instanceof FileDownloadHttpException) {
                onDownloadRequestStateChanged(Long.valueOf(id), 16, 1002, largeFileSoFarBytes, largeFileTotalBytes);
                return;
            }
            if ((th instanceof FileDownloadGiveUpRetryException) || (th instanceof IOException)) {
                onDownloadRequestStateChanged(Long.valueOf(id), -1, 1, largeFileSoFarBytes, largeFileTotalBytes);
            } else if (th instanceof NullPointerException) {
                onDownloadRequestStateChanged(Long.valueOf(id), -1, 1000, largeFileSoFarBytes, largeFileTotalBytes);
            } else {
                onDownloadRequestStateChanged(Long.valueOf(id), 16, 1000, largeFileSoFarBytes, largeFileTotalBytes);
            }
        }

        @Override // com.liulishuo.filedownloader.FileDownloadListener
        protected void warn(BaseDownloadTask baseDownloadTask) {
            com.brightcove.player.logging.Log.m209w(DownloadManager.TAG, "Downloading already downloaded [%s]", baseDownloadTask.getPath());
        }

        private void onDownloadRequestStateChanged(final Long l, final int i, final int i2, final long j, final long j2) {
            DownloadManager.this.downloadQueueWorker.schedule(new Runnable() { // from class: com.brightcove.player.network.DownloadManager$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m253xfae81c29(i, l, i2, j, j2);
                }
            });
        }

        /* renamed from: lambda$onDownloadRequestStateChanged$0$com-brightcove-player-network-DownloadManager$1 */
        /* synthetic */ void m253xfae81c29(int i, Long l, int i2, long j, long j2) {
            DownloadRequestSet downloadRequestSetFindDownloadRequestSetByKey;
            boolean z;
            synchronized (DownloadManager.this.requestSetLock) {
                boolean z2 = i == 8;
                DownloadRequest downloadRequestUpdateDownloadRequestStatusByDownloadId = DownloadManager.this.storeManager.updateDownloadRequestStatusByDownloadId(l, i, i2, j, j2, !z2);
                if (downloadRequestUpdateDownloadRequestStatusByDownloadId == null || downloadRequestUpdateDownloadRequestStatusByDownloadId.getRequestSet() == null) {
                    downloadRequestSetFindDownloadRequestSetByKey = null;
                } else {
                    Long key = downloadRequestUpdateDownloadRequestStatusByDownloadId.getRequestSet().getKey();
                    downloadRequestSetFindDownloadRequestSetByKey = DownloadManager.this.storeManager.findDownloadRequestSetByKey(key);
                    if (z2) {
                        boolean zIsDownloadCompleted = DownloadManager.this.storeManager.isDownloadCompleted(key);
                        DownloadManager.this.currentDownloadsQueued.remove(l);
                        z = zIsDownloadCompleted;
                    } else {
                        z = false;
                    }
                    if (z2 && downloadRequestSetFindDownloadRequestSetByKey != null) {
                        DownloadManager.this.storeManager.updateDownloadRequestSetStatus(downloadRequestSetFindDownloadRequestSetByKey, i, i2, downloadRequestUpdateDownloadRequestStatusByDownloadId, z);
                    }
                }
                DownloadManager.this.reportStatusChange(downloadRequestSetFindDownloadRequestSetByKey);
                if ((i == 8 || i == 16) && DownloadManager.this.currentDownloadsQueued.size() == 0 && DownloadManager.this.isNextBatchReadyToBeQueued.getAndSet(false)) {
                    DownloadManager.this.queueNextBatch();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportStatusChange(DownloadRequestSet downloadRequestSet) {
        if (downloadRequestSet != null) {
            Long key = downloadRequestSet.getKey();
            DownloadStatus downloadStatus = getDownloadStatus(downloadRequestSet);
            int code = downloadStatus.getCode();
            if (code != -4) {
                postStatusNotification(downloadRequestSet, downloadStatus);
                if (code == 8) {
                    onDownloadCompleted(key.longValue(), downloadStatus);
                    return;
                }
                if (code == 16) {
                    onDownloadFailed(key.longValue(), downloadStatus);
                    return;
                }
                if (code == 2) {
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if (jCurrentTimeMillis - this.lastTimeStatusDownloadingWasReported > 250) {
                        this.lastTimeStatusDownloadingWasReported = jCurrentTimeMillis;
                        onDownloadChanged(key.longValue(), downloadStatus);
                        return;
                    }
                    return;
                }
                onDownloadChanged(key.longValue(), downloadStatus);
            }
        }
    }

    private DownloadManager(Context context) {
        ConnectivityMonitor.Listener listener = new ConnectivityMonitor.Listener() { // from class: com.brightcove.player.network.DownloadManager$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.network.ConnectivityMonitor.Listener
            public final void onConnectivityChanged(boolean z, NetworkInfo networkInfo) {
                this.f$0.m6368lambda$new$0$combrightcoveplayernetworkDownloadManager(z, networkInfo);
            }
        };
        this.connectivityListener = listener;
        this.listenerMap = new WeakHashMap<>();
        Scheduler.Worker workerCreateWorker = Schedulers.single().createWorker();
        this.downloadQueueWorker = workerCreateWorker;
        this.requestSetLock = new Object();
        this.downloadListener = new C13261();
        this.queueBatchTask = new Runnable() { // from class: com.brightcove.player.network.DownloadManager.2
            @Override // java.lang.Runnable
            public void run() {
                ConnectivityMonitor connectivityMonitor = ConnectivityMonitor.getInstance(DownloadManager.this.getContext());
                if (connectivityMonitor.isConnected()) {
                    boolean z = !connectivityMonitor.isWifiConnection();
                    List<DownloadRequest> listFindDownloadsToBeQueued = DownloadManager.this.storeManager.findDownloadsToBeQueued(20, z);
                    int iAddDownloadRequestToQueue = 0;
                    while (iAddDownloadRequestToQueue == 0 && listFindDownloadsToBeQueued.size() > 0) {
                        iAddDownloadRequestToQueue = DownloadManager.this.addDownloadRequestToQueue(listFindDownloadsToBeQueued);
                        if (iAddDownloadRequestToQueue == 0) {
                            listFindDownloadsToBeQueued = DownloadManager.this.storeManager.findDownloadsToBeQueued(20, z);
                        }
                    }
                    DownloadManager.this.isNextBatchReadyToBeQueued.set(true);
                }
            }
        };
        Context applicationContext = context.getApplicationContext();
        this.contextReference = new WeakReference<>(applicationContext);
        this.storeManager = OfflineStoreManager.getInstance(context);
        this.isNextBatchReadyToBeQueued = new AtomicBoolean(true);
        FileDownloader.setup(context);
        createNotificationChannel();
        workerCreateWorker.schedule(new Runnable() { // from class: com.brightcove.player.network.DownloadManager$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m6369lambda$new$1$combrightcoveplayernetworkDownloadManager();
            }
        });
        ConnectivityMonitor.getInstance(applicationContext).addListener(listener);
    }

    /* renamed from: lambda$new$1$com-brightcove-player-network-DownloadManager, reason: not valid java name */
    /* synthetic */ void m6369lambda$new$1$combrightcoveplayernetworkDownloadManager() {
        searchInvalidStatus();
        queueNextBatch();
    }

    public static DownloadManager getInstance(Context context) {
        if (instance == null) {
            synchronized (DownloadManager.class) {
                if (instance == null) {
                    instance = new DownloadManager(context);
                }
            }
        }
        return instance;
    }

    /* JADX WARN: Removed duplicated region for block: B:8:0x0014  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean addListener(java.lang.Long r3, com.brightcove.player.network.DownloadManager.Listener r4) {
        /*
            r2 = this;
            java.util.WeakHashMap<com.brightcove.player.network.DownloadManager$Listener, java.lang.Long> r0 = r2.listenerMap
            monitor-enter(r0)
            if (r3 == 0) goto L14
            java.util.WeakHashMap<com.brightcove.player.network.DownloadManager$Listener, java.lang.Long> r1 = r2.listenerMap     // Catch: java.lang.Throwable -> L17
            boolean r1 = r1.containsKey(r4)     // Catch: java.lang.Throwable -> L17
            if (r1 != 0) goto L14
            java.util.WeakHashMap<com.brightcove.player.network.DownloadManager$Listener, java.lang.Long> r2 = r2.listenerMap     // Catch: java.lang.Throwable -> L17
            r2.put(r4, r3)     // Catch: java.lang.Throwable -> L17
            r2 = 1
            goto L15
        L14:
            r2 = 0
        L15:
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L17
            return r2
        L17:
            r2 = move-exception
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L17
            throw r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.network.DownloadManager.addListener(java.lang.Long, com.brightcove.player.network.DownloadManager$Listener):boolean");
    }

    public boolean removeListener(Listener listener) {
        boolean z;
        synchronized (this.listenerMap) {
            z = this.listenerMap.remove(listener) != null;
        }
        return z;
    }

    private HashMap<Listener, Long> getListeners() {
        HashMap<Listener, Long> map;
        synchronized (this.listenerMap) {
            map = new HashMap<>(this.listenerMap);
        }
        return map;
    }

    private void searchInvalidStatus() {
        byte status;
        FileDownloader impl = FileDownloader.getImpl();
        List<DownloadRequest> listFindCurrentDownloadBatchInProgress = this.storeManager.findCurrentDownloadBatchInProgress(500);
        while (listFindCurrentDownloadBatchInProgress.size() > 0) {
            for (DownloadRequest downloadRequest : listFindCurrentDownloadBatchInProgress) {
                if (impl.isServiceConnected()) {
                    status = impl.getStatus(Convert.toInt(downloadRequest.getDownloadId()), Convert.toString(downloadRequest.getLocalUri()));
                    impl.clear(Convert.toInt(downloadRequest.getDownloadId()), Convert.toString(downloadRequest.getLocalUri()));
                } else {
                    status = 0;
                }
                int statusCode = downloadRequest.getStatusCode();
                if (status == 0 && (statusCode == 1 || statusCode == -4 || statusCode == 2)) {
                    this.storeManager.updateDownloadRequestStatusByDownloadId(downloadRequest.getDownloadId(), -1, 1, 0L, 0L, true);
                }
            }
            listFindCurrentDownloadBatchInProgress = this.storeManager.findCurrentDownloadBatchInProgress(500);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Context getContext() {
        WeakReference<Context> weakReference = this.contextReference;
        Context context = weakReference == null ? null : weakReference.get();
        if (context != null) {
            return context;
        }
        throw new IllegalStateException("No application context!");
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public Observable<DownloadRequestSet> createDownloadRequestSet(final RequestConfig requestConfig, final long j, final Listener listener) {
        return Observable.fromCallable(new Callable() { // from class: com.brightcove.player.network.DownloadManager$$ExternalSyntheticLambda3
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m246x2bb4c784(requestConfig, j, listener);
            }
        }).subscribeOn(Schedulers.m5709io());
    }

    /* renamed from: lambda$createDownloadRequestSet$2$com-brightcove-player-network-DownloadManager */
    /* synthetic */ DownloadRequestSet m246x2bb4c784(RequestConfig requestConfig, long j, Listener listener) throws Exception {
        DownloadRequestSet downloadRequestSetCreateDownloadRequestSet = this.storeManager.createDownloadRequestSet(requestConfig, j);
        addListener(downloadRequestSetCreateDownloadRequestSet.getKey(), listener);
        return downloadRequestSetCreateDownloadRequestSet;
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public Observable<DownloadRequestSet> enqueueDownload(final DownloadRequestSet downloadRequestSet, final IDownloadManager.IRequest... iRequestArr) {
        return Observable.fromCallable(new Callable() { // from class: com.brightcove.player.network.DownloadManager$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m248x73e4dd44(downloadRequestSet, iRequestArr);
            }
        }).subscribeOn(Schedulers.m5709io());
    }

    /* renamed from: lambda$enqueueDownload$3$com-brightcove-player-network-DownloadManager */
    /* synthetic */ DownloadRequestSet m248x73e4dd44(DownloadRequestSet downloadRequestSet, IDownloadManager.IRequest[] iRequestArr) throws Exception {
        DownloadRequestSet downloadRequestSetAddDownloadRequests = this.storeManager.addDownloadRequests(downloadRequestSet, iRequestArr);
        queueNextBatch();
        return downloadRequestSetAddDownloadRequests;
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public DownloadStatus pauseDownload(DownloadRequestSet downloadRequestSet) {
        return downloadRequestSet == null ? new DownloadStatus() : pauseDownload(downloadRequestSet.getKey());
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public DownloadStatus pauseDownload(final Long l) {
        return (DownloadStatus) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.network.DownloadManager$$ExternalSyntheticLambda6
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m251x303c8c74(l);
            }
        }).subscribeOn(Schedulers.m5709io()).blockingFirst();
    }

    /* renamed from: lambda$pauseDownload$5$com-brightcove-player-network-DownloadManager */
    /* synthetic */ DownloadStatus m251x303c8c74(final Long l) throws Exception {
        this.downloadQueueWorker.schedule(new Runnable() { // from class: com.brightcove.player.network.DownloadManager$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m250xbac26633(l);
            }
        });
        return getDownloadStatus(l);
    }

    /* renamed from: lambda$pauseDownload$4$com-brightcove-player-network-DownloadManager */
    /* synthetic */ void m250xbac26633(Long l) {
        this.storeManager.findDownloadRequestSetByKey(l);
        removeDownloadRequestFromQueue(this.storeManager.pauseDownloadRequestSet(l), true);
        DownloadStatus downloadStatus = getDownloadStatus(l);
        if (downloadStatus.code == -4) {
            cancelStatusNotification(l.longValue());
            onDownloadChanged(l.longValue(), downloadStatus);
        } else {
            com.brightcove.player.logging.Log.m209w(TAG, "Tried to pause but got status:" + downloadStatus.code, new Object[0]);
        }
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public DownloadStatus resumeDownload(DownloadRequestSet downloadRequestSet) {
        return downloadRequestSet == null ? new DownloadStatus() : resumeDownload(downloadRequestSet.getKey());
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public DownloadStatus resumeDownload(final Long l) {
        Optional optional = (Optional) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.network.DownloadManager$$ExternalSyntheticLambda8
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m252xd6439886(l);
            }
        }).subscribeOn(Schedulers.m5709io()).blockingFirst();
        if (optional.isPresent()) {
            DownloadRequestSet downloadRequestSet = (DownloadRequestSet) optional.get();
            DownloadStatus downloadStatus = getDownloadStatus(downloadRequestSet);
            postStatusNotification(downloadRequestSet, downloadStatus);
            onDownloadChanged(l.longValue(), downloadStatus);
            queueNextBatch();
            return downloadStatus;
        }
        return new DownloadStatus();
    }

    /* renamed from: lambda$resumeDownload$6$com-brightcove-player-network-DownloadManager */
    /* synthetic */ Optional m252xd6439886(Long l) throws Exception {
        return new Optional(this.storeManager.resumeDownloadRequestSet(l));
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public boolean deleteDownload(Long l) {
        return deleteDownload(this.storeManager.findDownloadRequestSetByKey(l));
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public boolean deleteDownload(DownloadRequestSet downloadRequestSet) {
        boolean zBooleanValue;
        if (downloadRequestSet == null) {
            return false;
        }
        synchronized (this.requestSetLock) {
            final Long key = downloadRequestSet.getKey();
            boolean z = downloadRequestSet.getStatusCode() == 8;
            zBooleanValue = ((Boolean) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.network.DownloadManager$$ExternalSyntheticLambda4
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return this.f$0.m247xd557ea45(key);
                }
            }).subscribeOn(Schedulers.m5709io()).blockingFirst()).booleanValue();
            if (zBooleanValue) {
                cancelStatusNotification(key.longValue());
                if (z) {
                    onDownloadDeleted(key.longValue());
                } else {
                    onDownloadCancelled(key.longValue());
                }
            }
        }
        return zBooleanValue;
    }

    /* renamed from: lambda$deleteDownload$7$com-brightcove-player-network-DownloadManager */
    /* synthetic */ Boolean m247xd557ea45(Long l) throws Exception {
        removeDownloadRequestFromQueue(this.storeManager.markRequestSetForRemoval(l), false);
        return Boolean.valueOf(this.storeManager.deleteDownloadRequestSet(l));
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public DownloadStatus getDownloadStatus(Long l) {
        return getDownloadStatus(this.storeManager.findDownloadRequestSetByKey(l));
    }

    @Override // com.brightcove.player.network.IDownloadManager
    public DownloadStatus getDownloadStatus(final DownloadRequestSet downloadRequestSet) {
        return (DownloadStatus) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.network.DownloadManager$$ExternalSyntheticLambda7
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m249xce0bb8a9(downloadRequestSet);
            }
        }).subscribeOn(Schedulers.m5709io()).blockingSingle();
    }

    /* renamed from: lambda$getDownloadStatus$8$com-brightcove-player-network-DownloadManager */
    /* synthetic */ DownloadStatus m249xce0bb8a9(DownloadRequestSet downloadRequestSet) throws Exception {
        DownloadStatus downloadStatus = new DownloadStatus();
        DownloadRequestSet downloadRequestSet2 = (DownloadRequestSet) this.storeManager.refreshEntity(downloadRequestSet);
        if (downloadRequestSet2 != null) {
            downloadStatus.setCode(downloadRequestSet2.getStatusCode());
            downloadStatus.setReason(downloadRequestSet2.getReasonCode());
            downloadStatus.bytesDownloaded = downloadRequestSet2.getBytesDownloaded();
            downloadStatus.actualSize = downloadRequestSet2.getActualSize();
            downloadStatus.estimatedSize = downloadRequestSet2.getEstimatedSize();
            downloadStatus.time = downloadRequestSet2.getModifiedTime();
        }
        return downloadStatus;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void queueNextBatch() {
        this.downloadQueueWorker.schedule(this.queueBatchTask);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int addDownloadRequestToQueue(Collection<DownloadRequest> collection) {
        FileDownloader impl = FileDownloader.getImpl();
        int i = 0;
        for (DownloadRequest downloadRequest : collection) {
            DownloadRequestSet downloadRequestSet = (DownloadRequestSet) this.storeManager.refreshEntity(downloadRequest.getRequestSet());
            if (downloadRequestSet == null || !downloadRequestSet.isMarkedForDeletion()) {
                File file = new File(Convert.toString(downloadRequest.getLocalUri()).replace("file://", ""));
                File file2 = new File(file.getParent());
                if (!file2.isDirectory() && !file2.mkdirs()) {
                    com.brightcove.player.logging.Log.m209w(TAG, "Failed to create path: %s", file2.getAbsolutePath());
                }
                BaseDownloadTask callbackProgressTimes = impl.create(downloadRequest.getRemoteUri().toString()).setCallbackProgressTimes(0);
                callbackProgressTimes.setPath(file.getAbsolutePath());
                if (isVtt(file) || isImage(file)) {
                    callbackProgressTimes.addHeader("Accept-Encoding", "identity");
                }
                if (!downloadRequest.isAllowedOverMobile()) {
                    callbackProgressTimes.setWifiRequired(true);
                }
                Map<String, String> headers = downloadRequest.getHeaders();
                if (headers != null) {
                    for (Map.Entry<String, String> entry : headers.entrySet()) {
                        callbackProgressTimes.addHeader(entry.getKey(), entry.getValue());
                    }
                }
                callbackProgressTimes.setSyncCallback(true);
                callbackProgressTimes.setListener(this.downloadListener);
                long jStart = callbackProgressTimes.start();
                if (this.storeManager.updateDownloadId(downloadRequest.getKey(), Long.valueOf(jStart))) {
                    i++;
                    this.currentDownloadsQueued.add(Long.valueOf(jStart));
                } else {
                    com.brightcove.player.logging.Log.m207v(TAG, "Download request #%d was removed while queuing", downloadRequest.getKey());
                    callbackProgressTimes.pause();
                }
            }
        }
        return i;
    }

    private boolean isVtt(File file) {
        Objects.requireNonNull(file, String.format("The file %s can not be null", file));
        return file.getAbsolutePath().endsWith(".vtt");
    }

    private boolean isImage(File file) {
        Objects.requireNonNull(file, String.format("The file %s can not be null", file));
        return file.getAbsolutePath().endsWith(".jpg") || file.getAbsolutePath().endsWith(".jpeg") || file.getAbsolutePath().endsWith(".png");
    }

    private void removeDownloadRequestFromQueue(Collection<DownloadRequest> collection, boolean z) {
        FileDownloader impl = FileDownloader.getImpl();
        this.currentDownloadsQueued.clear();
        for (DownloadRequest downloadRequest : collection) {
            long j = Convert.toLong(downloadRequest.getDownloadId());
            String strReplace = Convert.toString(downloadRequest.getLocalUri()).replace("file://", "");
            int i = (int) j;
            byte status = impl.getStatus(i, strReplace);
            if (status != 0 && status != -3) {
                impl.clear(i, strReplace);
                if (z) {
                    this.storeManager.updateDownloadRequestStatusByDownloadId(Long.valueOf(j), -1, 4, 0L, 0L, false);
                }
            }
        }
        queueNextBatch();
    }

    private void cancelStatusNotification(long j) {
        ((NotificationManager) getContext().getSystemService(TSNotification.NAME)).cancel((int) (j + 1000));
    }

    private void onDownloadChanged(long j, DownloadStatus downloadStatus) {
        Listener key;
        for (Map.Entry<Listener, Long> entry : getListeners().entrySet()) {
            if (entry.getValue().longValue() == j && (key = entry.getKey()) != null) {
                key.onChanged(downloadStatus);
            }
        }
    }

    private void onDownloadCompleted(long j, DownloadStatus downloadStatus) {
        Listener key;
        for (Map.Entry<Listener, Long> entry : getListeners().entrySet()) {
            if (entry.getValue().longValue() == j && (key = entry.getKey()) != null) {
                key.onCompleted(downloadStatus);
            }
        }
    }

    private void onDownloadCancelled(long j) {
        Listener key;
        for (Map.Entry<Listener, Long> entry : getListeners().entrySet()) {
            if (entry.getValue().longValue() == j && (key = entry.getKey()) != null) {
                key.onCancelled();
            }
        }
    }

    private void onDownloadDeleted(long j) {
        Listener key;
        for (Map.Entry<Listener, Long> entry : getListeners().entrySet()) {
            if (entry.getValue().longValue() == j && (key = entry.getKey()) != null) {
                key.onDeleted();
            }
        }
    }

    private void onDownloadFailed(long j, DownloadStatus downloadStatus) {
        Listener key;
        for (Map.Entry<Listener, Long> entry : getListeners().entrySet()) {
            if (entry.getValue().longValue() == j && (key = entry.getKey()) != null) {
                key.onFailed(downloadStatus);
            }
        }
    }

    private void postStatusNotification(DownloadRequestSet downloadRequestSet, DownloadStatus downloadStatus) {
        Context context = getContext();
        int code = downloadStatus.getCode();
        int notificationVisibility = downloadRequestSet.getNotificationVisibility();
        if (notificationVisibility != 2) {
            if (notificationVisibility != 3 || code == 8) {
                Resources resources = context.getResources();
                Notification.Builder contentText = new Notification.Builder(context).setContentTitle(downloadRequestSet.getTitle()).setSmallIcon(R.drawable.stat_sys_download_done).setContentText(resources.getString(downloadStatus.getStatusMessage()));
                contentText.setCategory("progress");
                boolean z = code == 2 || code == -1 || code == 1;
                if (z) {
                    contentText.setOngoing(true).setSmallIcon(R.drawable.stat_sys_download);
                    double progress = downloadStatus.getProgress();
                    contentText.setProgress(100, (int) progress, Double.isNaN(progress) || progress > 100.0d);
                } else if (code == 4 || code == 16) {
                    contentText.setSubText(resources.getString(downloadStatus.getReasonMessage()));
                }
                contentText.setChannelId(this.notificationChannel.getId());
                int iLongValue = (int) (downloadRequestSet.getKey().longValue() + 1000);
                NotificationManager notificationManager = (NotificationManager) context.getSystemService(TSNotification.NAME);
                if (!z) {
                    notificationManager.cancel(iLongValue);
                }
                notificationManager.notify(iLongValue, contentText.build());
            }
        }
    }

    private void createNotificationChannel() {
        Context context = getContext();
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(TSNotification.NAME);
        if (notificationManager != null) {
            NotificationChannel notificationChannel = new NotificationChannel(context.getString(C1332R.string.offline_playback_notification_channel_id), context.getString(C1332R.string.offline_playback_notification_channel_name), 2);
            this.notificationChannel = notificationChannel;
            notificationManager.createNotificationChannel(notificationChannel);
        }
    }

    public void setNotificationChannel(NotificationChannel notificationChannel) {
        Objects.requireNonNull(notificationChannel, "NotificationChannel can not be null");
        Context context = getContext();
        this.notificationChannel = notificationChannel;
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(TSNotification.NAME);
        if (notificationManager != null) {
            notificationManager.deleteNotificationChannel(context.getString(C1332R.string.offline_playback_notification_channel_id));
            notificationManager.createNotificationChannel(this.notificationChannel);
        }
    }

    public NotificationChannel getNotificationChannelById(String str) {
        NotificationManager notificationManager = (NotificationManager) getContext().getSystemService(TSNotification.NAME);
        if (notificationManager == null) {
            return null;
        }
        for (NotificationChannel notificationChannel : notificationManager.getNotificationChannels()) {
            if (str.equals(notificationChannel.getId())) {
                return notificationChannel;
            }
        }
        return null;
    }

    public void removeNotificationChannelById(String str) {
        NotificationManager notificationManager = (NotificationManager) getContext().getSystemService(TSNotification.NAME);
        if (notificationManager != null) {
            notificationManager.deleteNotificationChannel(str);
        }
    }

    public List<NotificationChannel> getAllNotificationChannels() {
        NotificationManager notificationManager = (NotificationManager) getContext().getSystemService(TSNotification.NAME);
        if (notificationManager != null) {
            return notificationManager.getNotificationChannels();
        }
        return null;
    }

    public static class Request implements IDownloadManager.IRequest {
        boolean allowScanningByMediaScanner;
        private boolean allowedOverBluetooth;
        private boolean allowedOverMetered;
        private boolean allowedOverMobile;
        private boolean allowedOverRoaming;
        private boolean allowedOverWifi;
        private String description;
        long estimatedSize;
        private Map<String, String> headers;
        private Uri localUri;
        private String mimeType;
        int notificationVisibility;
        private Uri remoteUri;
        private String title;
        private boolean visibleInDownloadsUi;

        public Request(Uri uri) {
            this.remoteUri = uri;
        }

        public Request(Uri uri, Uri uri2) {
            this(uri);
            this.localUri = uri2;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public Uri getRemoteUri() {
            return this.remoteUri;
        }

        public Request setRemoteUri(Uri uri) {
            this.remoteUri = uri;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public Uri getLocalUri() {
            return this.localUri;
        }

        public Request setLocalUri(Uri uri) {
            this.localUri = uri;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public String getMimeType() {
            return this.mimeType;
        }

        public Request setMimeType(String str) {
            this.mimeType = str;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public Map<String, String> getHeaders() {
            return this.headers;
        }

        public Request setHeaders(Map<String, String> map) {
            this.headers = map;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public long getEstimatedSize() {
            return this.estimatedSize;
        }

        public Request setEstimatedSize(long j) {
            this.estimatedSize = j;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public String getTitle() {
            return this.title;
        }

        public Request setTitle(String str) {
            this.title = str;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public String getDescription() {
            return this.description;
        }

        public Request setDescription(String str) {
            this.description = str;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public boolean isAllowScanningByMediaScanner() {
            return this.allowScanningByMediaScanner;
        }

        public Request setAllowScanningByMediaScanner(boolean z) {
            this.allowScanningByMediaScanner = z;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public boolean isAllowedOverMobile() {
            return this.allowedOverMobile;
        }

        public Request setAllowedOverMobile(boolean z) {
            this.allowedOverMobile = z;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public boolean isAllowedOverWifi() {
            return this.allowedOverWifi;
        }

        public Request setAllowedOverWifi(boolean z) {
            this.allowedOverWifi = z;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public boolean isAllowedOverBluetooth() {
            return this.allowedOverBluetooth;
        }

        public Request setAllowedOverBluetooth(boolean z) {
            this.allowedOverBluetooth = z;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public boolean isAllowedOverRoaming() {
            return this.allowedOverRoaming;
        }

        public Request setAllowedOverRoaming(boolean z) {
            this.allowedOverRoaming = z;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public boolean isAllowedOverMetered() {
            return this.allowedOverMetered;
        }

        public Request setAllowedOverMetered(boolean z) {
            this.allowedOverMetered = z;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public boolean isVisibleInDownloadsUi() {
            return this.visibleInDownloadsUi;
        }

        public Request setVisibleInDownloadsUi(boolean z) {
            this.visibleInDownloadsUi = z;
            return this;
        }

        @Override // com.brightcove.player.network.IDownloadManager.IRequest
        public int getNotificationVisibility() {
            return this.notificationVisibility;
        }

        public Request setNotificationVisibility(int i) {
            this.notificationVisibility = i;
            return this;
        }
    }
}
