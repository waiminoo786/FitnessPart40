package com.brightcove.player.offline;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import com.brightcove.player.captioning.BrightcoveCaptionFormat;
import com.brightcove.player.dash.BrightcoveDashManifestParser;
import com.brightcove.player.dash.DashUtil;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.MediaFormat;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import com.brightcove.player.network.DownloadManager;
import com.brightcove.player.network.DownloadStatus;
import com.brightcove.player.offline.MediaDownloadable;
import com.brightcove.player.util.Convert;
import com.brightcove.player.util.FileUtil;
import com.brightcove.player.util.MediaSourceUtil;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.source.dash.manifest.AdaptationSet;
import com.google.android.exoplayer2.source.dash.manifest.DashManifest;
import com.google.android.exoplayer2.source.dash.manifest.DashManifestParser;
import com.google.android.exoplayer2.source.dash.manifest.Period;
import com.google.android.exoplayer2.source.dash.manifest.Representation;
import com.google.android.exoplayer2.upstream.Loader;
import com.google.android.exoplayer2.util.MimeTypes;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/* loaded from: classes2.dex */
public class DashDownloadable extends MediaDownloadable implements Loader.Callback<MediaPresentationDescriptionLoadable> {
    private static final String DEFAULT_AUDIO_ROLE = "MAIN";
    private static final String TAG = "DashDownloadable";
    private static final int TRY_TO_LOAD_ONCE = 1;
    private final List<String> availableAudioLanguageRoles;
    private final List<MediaFormat> availableAudioLanguages;
    private final List<MediaFormat> availableCaptions;
    private final List<MediaFormat> availableVideoRenditions;
    private final Map<String, Representation> cachedRepresentationMap;
    private Representation defaultVideoRepresentation;
    private File manifestFile;
    private DashManifest mediaPresentationDescription;
    private String mediaUrl;
    private final DashManifestParser mpdParser;
    private String stillImageLocalPath;
    private String thumbnailLocalPath;

    @Override // com.google.android.exoplayer2.upstream.Loader.Callback
    public void onLoadCanceled(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable, long j, long j2, boolean z) {
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    public void getMediaFormatTracksAvailable(final MediaDownloadable.MediaFormatListener mediaFormatListener) {
        if (this.mediaPresentationDescription == null) {
            new Loader("dashDownloader").startLoading(getMPDDownloadable(), new Loader.Callback<MediaPresentationDescriptionLoadable>() { // from class: com.brightcove.player.offline.DashDownloadable.1
                @Override // com.google.android.exoplayer2.upstream.Loader.Callback
                public void onLoadCanceled(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable, long j, long j2, boolean z) {
                }

                @Override // com.google.android.exoplayer2.upstream.Loader.Callback
                public Loader.LoadErrorAction onLoadError(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable, long j, long j2, IOException iOException, int i) {
                    return Loader.createRetryAction(false, -9223372036854775807L);
                }

                @Override // com.google.android.exoplayer2.upstream.Loader.Callback
                public void onLoadCompleted(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable, long j, long j2) {
                    if (DashDownloadable.this.setupManifestFromLoadable(mediaPresentationDescriptionLoadable)) {
                        DashDownloadable.this.onMediaFormatListenerSuccess(mediaFormatListener);
                    }
                }
            }, 1);
        } else {
            onMediaFormatListenerSuccess(mediaFormatListener);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onMediaFormatListenerSuccess(MediaDownloadable.MediaFormatListener mediaFormatListener) {
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList(MediaDownloadable.VIDEO_RENDITIONS, (ArrayList) this.availableVideoRenditions);
        bundle.putParcelableArrayList(MediaDownloadable.AUDIO_LANGUAGES, (ArrayList) this.availableAudioLanguages);
        bundle.putStringArrayList(MediaDownloadable.AUDIO_LANGUAGE_ROLES, (ArrayList) this.availableAudioLanguageRoles);
        bundle.putParcelableArrayList(MediaDownloadable.CAPTIONS, (ArrayList) this.availableCaptions);
        mediaFormatListener.onResult(this, bundle);
    }

    public DashDownloadable(Context context, Video video, MediaDownloadable.DownloadEventListener downloadEventListener, RequestConfig requestConfig) {
        super(context, video, downloadEventListener, requestConfig);
        this.mpdParser = new BrightcoveDashManifestParser();
        this.cachedRepresentationMap = new HashMap();
        this.availableVideoRenditions = new ArrayList();
        this.availableAudioLanguages = new ArrayList();
        this.availableAudioLanguageRoles = new ArrayList();
        this.availableCaptions = new ArrayList();
    }

    private Format getFormat() {
        Representation representation = this.defaultVideoRepresentation;
        if (representation != null) {
            return representation.format;
        }
        return null;
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    public boolean requestDownload() {
        super.requestDownload();
        DashManifest dashManifest = this.mediaPresentationDescription;
        if (dashManifest == null) {
            MediaPresentationDescriptionLoadable mPDDownloadable = getMPDDownloadable();
            if (mPDDownloadable == null) {
                return false;
            }
            new Loader("dashDownloader").startLoading(mPDDownloadable, this, 1);
            return true;
        }
        requestDownload(dashManifest, this.manifestFile);
        return false;
    }

    private MediaPresentationDescriptionLoadable getMPDDownloadable() {
        Iterator<Source> it = this.video.getSourceCollections().get(DeliveryType.DASH).getSources().iterator();
        if (it.hasNext()) {
            this.mediaUrl = it.next().getUrl();
        }
        if (!TextUtils.isEmpty(this.mediaUrl)) {
            return new MediaPresentationDescriptionLoadable(this.mpdParser, this.mediaUrl, getDownloadDirectory());
        }
        return null;
    }

    private void requestDownload(DashManifest dashManifest, File file) {
        if (this.mediaPresentationDescription == null && this.manifestFile == null) {
            this.mediaPresentationDescription = dashManifest;
            this.manifestFile = file;
            cacheManifestValues(dashManifest);
        }
        enqueueDownloadRequest((DownloadManager.Request[]) getRequestList(dashManifest).toArray(new DownloadManager.Request[0]));
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    public void estimatedSize(final MediaDownloadable.OnVideoSizeCallback onVideoSizeCallback) {
        DashManifest dashManifest = this.mediaPresentationDescription;
        if (dashManifest == null) {
            new Loader("dashDownloader").startLoading(getMPDDownloadable(), new Loader.Callback<MediaPresentationDescriptionLoadable>() { // from class: com.brightcove.player.offline.DashDownloadable.2
                @Override // com.google.android.exoplayer2.upstream.Loader.Callback
                public void onLoadCompleted(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable, long j, long j2) {
                    if (DashDownloadable.this.setupManifestFromLoadable(mediaPresentationDescriptionLoadable)) {
                        DashDownloadable dashDownloadable = DashDownloadable.this;
                        dashDownloadable.estimatedSize = dashDownloadable.estimateSizeFromManifest(dashDownloadable.mediaPresentationDescription);
                    } else {
                        DashDownloadable.this.estimatedSize = 0L;
                    }
                    onVideoSizeCallback.onVideoSizeEstimated(DashDownloadable.this.estimatedSize);
                }

                @Override // com.google.android.exoplayer2.upstream.Loader.Callback
                public void onLoadCanceled(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable, long j, long j2, boolean z) {
                    onVideoSizeCallback.onVideoSizeEstimated(0L);
                }

                @Override // com.google.android.exoplayer2.upstream.Loader.Callback
                public Loader.LoadErrorAction onLoadError(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable, long j, long j2, IOException iOException, int i) {
                    onVideoSizeCallback.onVideoSizeEstimated(0L);
                    return Loader.createRetryAction(false, -9223372036854775807L);
                }
            }, 1);
        } else {
            cacheManifestValues(dashManifest);
            this.estimatedSize = estimateSizeFromManifest(this.mediaPresentationDescription);
            onVideoSizeCallback.onVideoSizeEstimated(this.estimatedSize);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean setupManifestFromLoadable(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable) {
        if (mediaPresentationDescriptionLoadable != null) {
            this.manifestFile = mediaPresentationDescriptionLoadable.getManifestFile();
            DashManifest result = mediaPresentationDescriptionLoadable.getResult();
            this.mediaPresentationDescription = result;
            if (result != null) {
                cacheManifestValues(result);
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long estimateSizeFromManifest(DashManifest dashManifest) {
        this.estimatedSize = 0L;
        List<Representation> renditionsToDownload = getRenditionsToDownload();
        if (dashManifest.getPeriodDurationMs(0) > 0) {
            double micros = TimeUnit.MILLISECONDS.toMicros(r3) / 8000000.0d;
            Iterator<Representation> it = renditionsToDownload.iterator();
            while (it.hasNext()) {
                if (it.next() != null) {
                    this.estimatedSize = (long) (this.estimatedSize + (r2.format.bitrate * micros));
                }
            }
        }
        return this.estimatedSize;
    }

    private void cacheManifestValues(DashManifest dashManifest) {
        int periodCount = dashManifest.getPeriodCount();
        this.availableVideoRenditions.clear();
        this.availableAudioLanguages.clear();
        this.availableAudioLanguageRoles.clear();
        this.availableCaptions.clear();
        this.cachedRepresentationMap.clear();
        for (int i = 0; i < periodCount; i++) {
            Period period = dashManifest.getPeriod(i);
            long periodDurationMs = dashManifest.getPeriodDurationMs(i);
            long j = periodDurationMs == -1 ? -9223372036854775807L : periodDurationMs * 1000;
            for (AdaptationSet adaptationSet : period.adaptationSets) {
                cacheRepresentations(adaptationSet);
                if (adaptationSet.type == 2) {
                    for (Representation representation : DashUtil.getVideoRepresentationList(this.context, adaptationSet)) {
                        String mediaMimeType = DashUtil.getMediaMimeType(representation.format);
                        if (mediaMimeType != null) {
                            this.availableVideoRenditions.add(DashUtil.getTrackFormat(2, representation.format, mediaMimeType, j));
                        }
                    }
                } else {
                    Representation highestRepresentation = DashUtil.getHighestRepresentation(adaptationSet);
                    String mediaMimeType2 = DashUtil.getMediaMimeType(highestRepresentation != null ? highestRepresentation.format : null);
                    if (mediaMimeType2 != null) {
                        if (adaptationSet.type == 1) {
                            this.availableAudioLanguages.add(DashUtil.getTrackFormat(1, highestRepresentation.format, mediaMimeType2, j));
                            this.availableAudioLanguageRoles.add("");
                        } else if (adaptationSet.type == 3) {
                            this.availableCaptions.add(DashUtil.getTrackFormat(3, highestRepresentation.format, mediaMimeType2, j));
                        }
                    }
                }
            }
        }
        ArrayList<MediaFormat> arrayList = new ArrayList<>();
        if (this.availableAudioLanguages.size() != 0) {
            arrayList.add(this.availableAudioLanguages.get(0));
        }
        setConfigurationToBundle(arrayList, 1);
    }

    @Override // com.google.android.exoplayer2.upstream.Loader.Callback
    public void onLoadCompleted(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable, long j, long j2) {
        if (setupManifestFromLoadable(mediaPresentationDescriptionLoadable)) {
            enqueueDownloadRequest((DownloadManager.Request[]) getRequestList(this.mediaPresentationDescription).toArray(new DownloadManager.Request[0]));
        }
    }

    @Override // com.google.android.exoplayer2.upstream.Loader.Callback
    public Loader.LoadErrorAction onLoadError(MediaPresentationDescriptionLoadable mediaPresentationDescriptionLoadable, long j, long j2, IOException iOException, int i) {
        return Loader.createRetryAction(false, -9223372036854775807L);
    }

    private void setConfigurationToBundle(ArrayList<MediaFormat> arrayList, int i) {
        if (i == 1) {
            this.configurationBundle.putParcelableArrayList(MediaDownloadable.AUDIO_LANGUAGES, arrayList);
        } else {
            if (i != 3) {
                return;
            }
            this.configurationBundle.putParcelableArrayList(MediaDownloadable.CAPTIONS, arrayList);
        }
    }

    private void cacheRepresentations(AdaptationSet adaptationSet) {
        for (Representation representation : adaptationSet.representations) {
            this.cachedRepresentationMap.put(representation.format.f331id, representation);
        }
    }

    private List<Representation> getRenditionsToDownload() {
        ArrayList arrayList = new ArrayList();
        if (this.defaultVideoRepresentation == null) {
            this.defaultVideoRepresentation = DashUtil.findRepresentationByBitrate(findCachedRepresentations((ArrayList) this.availableVideoRenditions), this.requestConfig.getVideoBitrate());
        }
        Representation representation = this.defaultVideoRepresentation;
        if (representation != null) {
            arrayList.add(representation);
        }
        ArrayList<MediaFormat> parcelableArrayList = this.configurationBundle.getParcelableArrayList(MediaDownloadable.AUDIO_LANGUAGES);
        ArrayList<MediaFormat> parcelableArrayList2 = this.configurationBundle.getParcelableArrayList(MediaDownloadable.CAPTIONS);
        if (parcelableArrayList2 == null || parcelableArrayList2.isEmpty()) {
            parcelableArrayList2 = getDefaultVideoCaptions();
        }
        arrayList.addAll(findCachedRepresentations(parcelableArrayList));
        arrayList.addAll(findCachedRepresentations(parcelableArrayList2));
        return arrayList;
    }

    private ArrayList<MediaFormat> getDefaultVideoCaptions() {
        ArrayList<MediaFormat> arrayList = new ArrayList<>();
        List list = (List) this.video.getProperties().get(Video.Fields.CAPTION_SOURCES);
        HashSet<String> hashSet = new HashSet();
        if (list != null && !list.isEmpty()) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                BrightcoveCaptionFormat brightcoveCaptionFormat = (BrightcoveCaptionFormat) ((Pair) it.next()).second;
                if (brightcoveCaptionFormat.hasInBandMetadataTrackDispatchType() && brightcoveCaptionFormat.isDefault()) {
                    hashSet.add(brightcoveCaptionFormat.language());
                }
            }
        }
        for (String str : hashSet) {
            Iterator<MediaFormat> it2 = this.availableCaptions.iterator();
            while (true) {
                if (it2.hasNext()) {
                    MediaFormat next = it2.next();
                    if (str.equals(next.language)) {
                        arrayList.add(next);
                        break;
                    }
                }
            }
        }
        return arrayList;
    }

    private List<Representation> findCachedRepresentations(ArrayList<MediaFormat> arrayList) {
        ArrayList arrayList2 = new ArrayList();
        if (arrayList != null) {
            Iterator<MediaFormat> it = arrayList.iterator();
            while (it.hasNext()) {
                Representation representation = this.cachedRepresentationMap.get(it.next().trackId);
                if (representation != null) {
                    arrayList2.add(representation);
                }
            }
        }
        return arrayList2;
    }

    private long getRepresentationDurationUs(DashManifest dashManifest, Representation representation) {
        if (representation == null) {
            return -9223372036854775807L;
        }
        int periodCount = dashManifest.getPeriodCount();
        for (int i = 0; i < periodCount; i++) {
            Iterator<AdaptationSet> it = dashManifest.getPeriod(i).adaptationSets.iterator();
            while (it.hasNext()) {
                Iterator<Representation> it2 = it.next().representations.iterator();
                while (it2.hasNext()) {
                    if (it2.next() == representation) {
                        long periodDurationMs = dashManifest.getPeriodDurationMs(i);
                        if (periodDurationMs > 0) {
                            return TimeUnit.MILLISECONDS.toMicros(periodDurationMs);
                        }
                    }
                }
            }
        }
        return -9223372036854775807L;
    }

    private List<DownloadManager.Request> getRequestList(DashManifest dashManifest) {
        ArrayList arrayList = new ArrayList();
        ExecutorService executorServiceNewCachedThreadPool = Executors.newCachedThreadPool();
        ArrayList arrayList2 = new ArrayList();
        this.estimatedSize = 0L;
        for (final Representation representation : getRenditionsToDownload()) {
            if (representation != null) {
                final long representationDurationUs = getRepresentationDurationUs(dashManifest, representation);
                arrayList2.add(executorServiceNewCachedThreadPool.submit(new Callable() { // from class: com.brightcove.player.offline.DashDownloadable$$ExternalSyntheticLambda0
                    @Override // java.util.concurrent.Callable
                    public final Object call() {
                        return this.f$0.m254x6a1d1f62(representation, representationDurationUs);
                    }
                }));
                this.estimatedSize += (representationDurationUs * representation.format.bitrate) / 8000000;
            }
        }
        Iterator it = arrayList2.iterator();
        while (it.hasNext()) {
            try {
                arrayList.addAll((Collection) ((Future) it.next()).get());
            } catch (InterruptedException | ExecutionException e) {
                Log.w(TAG, "Exception creating video request list", e);
            }
        }
        executorServiceNewCachedThreadPool.shutdownNow();
        Object obj = this.video.getProperties().get(Video.Fields.THUMBNAIL);
        if (obj != null) {
            Uri thumbnailLocalUri = getThumbnailLocalUri();
            this.thumbnailLocalPath = thumbnailLocalUri.toString();
            DownloadManager.Request requestCreateDownloadRequest = createDownloadRequest(Uri.parse(obj.toString()), thumbnailLocalUri);
            String str = this.video.getName() + " - Thumbnail Image";
            requestCreateDownloadRequest.setTitle(str);
            requestCreateDownloadRequest.setDescription("Offline copy of " + str);
            arrayList.add(requestCreateDownloadRequest);
        }
        Object obj2 = this.video.getProperties().get(Video.Fields.STILL_IMAGE_URI);
        if (obj2 != null) {
            Uri posterLocalUri = getPosterLocalUri();
            this.stillImageLocalPath = posterLocalUri.toString();
            DownloadManager.Request requestCreateDownloadRequest2 = createDownloadRequest(Uri.parse(obj2.toString()), posterLocalUri);
            String str2 = this.video.getName() + " - Still Image";
            requestCreateDownloadRequest2.setTitle(str2);
            requestCreateDownloadRequest2.setDescription("Offline copy of " + str2);
            arrayList.add(requestCreateDownloadRequest2);
        }
        return arrayList;
    }

    private Uri getThumbnailLocalUri() {
        Object obj = this.video.getProperties().get(Video.Fields.THUMBNAIL);
        if (obj == null) {
            return null;
        }
        return Uri.fromFile(new File(getDownloadDirectory(), "thumbnail_" + FileUtil.getFileName(obj.toString())));
    }

    private Uri getPosterLocalUri() {
        Object obj = this.video.getProperties().get(Video.Fields.STILL_IMAGE_URI);
        if (obj == null) {
            return null;
        }
        return Uri.fromFile(new File(getDownloadDirectory(), "poster_" + FileUtil.getFileName(obj.toString())));
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    protected void onMediaDownloadComplete(DownloadStatus downloadStatus) throws SecurityException {
        if (this.manifestFile == null) {
            this.manifestFile = new File(getDownloadDirectory(), MediaDownloadable.DEFAULT_MPD_NAME);
            Uri thumbnailLocalUri = getThumbnailLocalUri();
            if (thumbnailLocalUri != null) {
                this.thumbnailLocalPath = thumbnailLocalUri.toString();
            }
            Uri posterLocalUri = getPosterLocalUri();
            if (posterLocalUri != null) {
                this.stillImageLocalPath = posterLocalUri.toString();
            }
        }
        if (this.manifestFile != null) {
            DashUtil.replaceVideoSourceUri(this.video, this.manifestFile.toString());
        }
        Map<String, Object> properties = this.video.getProperties();
        String str = this.thumbnailLocalPath;
        if (str != null) {
            properties.put(Video.Fields.THUMBNAIL, str);
        }
        String str2 = this.stillImageLocalPath;
        if (str2 != null) {
            properties.put(Video.Fields.STILL_IMAGE_URI, URI.create(str2));
        }
        super.onMediaDownloadComplete(downloadStatus);
    }

    private DownloadManager.Request createInitializationFileDownloadRequest(Representation representation, File file, File file2) {
        File file3;
        Uri uriFindInitializationUri = MediaSourceUtil.findInitializationUri(representation);
        if (representation instanceof Representation.MultiSegmentRepresentation) {
            file3 = new File(file2, uriFindInitializationUri.getLastPathSegment());
        } else {
            file3 = new File(file, uriFindInitializationUri.getLastPathSegment());
        }
        return appendTitleAndDescription(createDownloadRequest(uriFindInitializationUri, Uri.fromFile(file3)), representation);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: createDashDownloadRequest, reason: merged with bridge method [inline-methods] */
    public List<DownloadManager.Request> m254x6a1d1f62(Representation representation, long j) {
        ArrayList arrayList = new ArrayList();
        File downloadDirectory = getDownloadDirectory();
        File file = new File(downloadDirectory, representation.format.f331id);
        arrayList.add(createInitializationFileDownloadRequest(representation, downloadDirectory, file));
        if (representation instanceof Representation.MultiSegmentRepresentation) {
            Representation.MultiSegmentRepresentation multiSegmentRepresentation = (Representation.MultiSegmentRepresentation) representation;
            long firstSegmentNum = multiSegmentRepresentation.getFirstSegmentNum();
            long segmentCount = (multiSegmentRepresentation.getSegmentCount(j) + firstSegmentNum) - 1;
            while (firstSegmentNum <= segmentCount) {
                Uri uriResolveUri = multiSegmentRepresentation.getSegmentUrl(firstSegmentNum).resolveUri(representation.baseUrls.get(0).url);
                arrayList.add(appendTitleAndDescription(createDownloadRequest(uriResolveUri, Uri.fromFile(new File(file, uriResolveUri.getLastPathSegment()))), representation));
                firstSegmentNum++;
            }
        }
        return arrayList;
    }

    private DownloadManager.Request appendTitleAndDescription(DownloadManager.Request request, Representation representation) {
        StringBuilder sb = new StringBuilder(Convert.toString(this.video.getName()));
        String str = representation.format.containerMimeType;
        if (MimeTypes.isVideo(str)) {
            sb.append(" - Video Track");
        } else if (MimeTypes.isAudio(str)) {
            sb.append(" - Audio Track");
        } else if (MimeTypes.isText(str)) {
            sb.append(" - Text Track");
        } else {
            sb.append(" - Other Track");
        }
        String string = sb.toString();
        request.setTitle(string);
        request.setDescription("Offline copy of " + string);
        return request;
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    protected HashMap<String, Serializable> getMediaProperties() {
        HashMap<String, Serializable> map = new HashMap<>();
        Format format = getFormat();
        if (format != null) {
            map.put(AbstractEvent.RENDITION_URL, MediaSourceUtil.findRenditionUrl(this.mediaPresentationDescription, format));
            map.put(AbstractEvent.RENDITION_WIDTH, Integer.valueOf(format.width));
            map.put(AbstractEvent.RENDITION_HEIGHT, Integer.valueOf(format.height));
            map.put(AbstractEvent.RENDITION_MIME_TYPE, format.containerMimeType);
            map.put(AbstractEvent.RENDITION_INDICATED_BPS, Integer.valueOf(format.bitrate));
        }
        return map;
    }
}
