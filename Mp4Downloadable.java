package com.brightcove.player.offline;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import com.brightcove.player.network.DownloadManager;
import com.brightcove.player.network.DownloadStatus;
import com.brightcove.player.offline.MediaDownloadable;
import com.brightcove.player.util.FileUtil;
import java.io.File;
import java.io.Serializable;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* loaded from: classes2.dex */
public class Mp4Downloadable extends MediaDownloadable {
    private static final String TAG = "MediaDownloadable";
    private String mediaUrl;
    private String stillImageLocalPath;
    private String thumbnailLocalPath;
    private String videoLocalPath;

    public Mp4Downloadable(Context context, Video video, MediaDownloadable.DownloadEventListener downloadEventListener, RequestConfig requestConfig) {
        super(context, video, downloadEventListener, requestConfig);
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    public void getMediaFormatTracksAvailable(MediaDownloadable.MediaFormatListener mediaFormatListener) {
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList(MediaDownloadable.VIDEO_RENDITIONS, new ArrayList<>());
        bundle.putParcelableArrayList(MediaDownloadable.AUDIO_LANGUAGES, new ArrayList<>());
        bundle.putStringArrayList(MediaDownloadable.AUDIO_LANGUAGE_ROLES, new ArrayList<>());
        bundle.putParcelableArrayList(MediaDownloadable.CAPTIONS, new ArrayList<>());
        mediaFormatListener.onResult(this, bundle);
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    public boolean requestDownload() {
        super.requestDownload();
        Iterator<Source> it = this.video.getSourceCollections().get(DeliveryType.MP4).getSources().iterator();
        if (it.hasNext()) {
            this.mediaUrl = it.next().getUrl();
        }
        boolean z = !TextUtils.isEmpty(this.mediaUrl);
        if (z) {
            enqueueDownloadRequest((DownloadManager.Request[]) getRequestList().toArray(new DownloadManager.Request[0]));
        }
        return z;
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    public void estimatedSize(MediaDownloadable.OnVideoSizeCallback onVideoSizeCallback) {
        onVideoSizeCallback.onVideoSizeEstimated(this.estimatedSize);
    }

    private List<DownloadManager.Request> getRequestList() {
        ArrayList arrayList = new ArrayList();
        Uri uri = Uri.parse(this.mediaUrl);
        Uri uriFromFile = Uri.fromFile(new File(getDownloadDirectory(), FileUtil.getFileName(this.mediaUrl)));
        this.videoLocalPath = uriFromFile.toString();
        arrayList.add(appendTitleAndDescription(createDownloadRequest(uri, uriFromFile)));
        Object obj = this.video.getProperties().get(Video.Fields.THUMBNAIL);
        if (obj != null) {
            Uri uriFromFile2 = Uri.fromFile(new File(getDownloadDirectory(), "thumbnail_" + FileUtil.getFileName(obj.toString())));
            this.thumbnailLocalPath = uriFromFile2.toString();
            DownloadManager.Request requestCreateDownloadRequest = createDownloadRequest(Uri.parse(obj.toString()), uriFromFile2);
            String str = this.video.getName() + " - Thumbnail Image";
            requestCreateDownloadRequest.setTitle(str);
            requestCreateDownloadRequest.setDescription("Offline copy of " + str);
            arrayList.add(requestCreateDownloadRequest);
        }
        Object obj2 = this.video.getProperties().get(Video.Fields.STILL_IMAGE_URI);
        if (obj2 != null) {
            Uri uriFromFile3 = Uri.fromFile(new File(getDownloadDirectory(), "poster_" + FileUtil.getFileName(obj2.toString())));
            this.stillImageLocalPath = uriFromFile3.toString();
            DownloadManager.Request requestCreateDownloadRequest2 = createDownloadRequest(Uri.parse(obj2.toString()), uriFromFile3);
            String str2 = this.video.getName() + " - Still Image";
            requestCreateDownloadRequest2.setTitle(str2);
            requestCreateDownloadRequest2.setDescription("Offline copy of " + str2);
            arrayList.add(requestCreateDownloadRequest2);
        }
        return arrayList;
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    protected void onMediaDownloadComplete(DownloadStatus downloadStatus) throws SecurityException {
        if (this.videoLocalPath != null) {
            Iterator<Source> it = this.video.getSourceCollections().get(DeliveryType.MP4).getSources().iterator();
            while (it.hasNext()) {
                it.next().getProperties().put("url", this.videoLocalPath);
            }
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

    private DownloadManager.Request appendTitleAndDescription(DownloadManager.Request request) {
        String name = this.video.getName() == null ? "" : this.video.getName();
        request.setTitle(name);
        request.setDescription("Offline copy of " + name);
        return request;
    }

    @Override // com.brightcove.player.offline.MediaDownloadable
    protected HashMap<String, Serializable> getMediaProperties() {
        return (HashMap) Collections.EMPTY_MAP;
    }
}
