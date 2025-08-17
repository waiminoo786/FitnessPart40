package com.brightcove.player.model;

import android.os.Parcel;
import android.os.Parcelable;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.ErrorUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/* loaded from: classes2.dex */
public class Playlist extends MetadataObject implements Parcelable {
    public static final int PARCEL_OBJECT_TYPE = 2;
    private final List<Video> allVideos;
    private final List<Video> errorVideos;
    private final List<Video> videos;
    public static final Playlist EMPTY_PLAYLIST = new Playlist(Collections.emptyMap(), Collections.emptyList());
    public static Parcelable.Creator<Playlist> CREATOR = new Parcelable.Creator<Playlist>() { // from class: com.brightcove.player.model.Playlist.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Playlist createFromParcel(Parcel parcel) {
            int i = parcel.readInt();
            if (i != 2) {
                throw new IllegalArgumentException("Unknown parcel type: " + i);
            }
            return (Playlist) parcel.readSerializable();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Playlist[] newArray(int i) {
            return new Playlist[i];
        }
    };

    public static final class Fields {
        public static final String NAME = "name";
        public static final String SHORT_DESCRIPTION = "shortDescription";
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 2;
    }

    public Playlist(Map<String, Object> map) {
        super(map);
        this.videos = new ArrayList();
        this.allVideos = new ArrayList();
        this.errorVideos = new ArrayList();
    }

    public Playlist(Map<String, Object> map, List<Video> list) {
        super(map);
        this.videos = new ArrayList();
        this.allVideos = new ArrayList();
        this.errorVideos = new ArrayList();
        if (list == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.VIDEOS_REQUIRED));
        }
        processVideos(list);
    }

    private void processVideos(List<Video> list) {
        this.allVideos.addAll(list);
        for (Video video : list) {
            if (video.getStatus() == Video.Status.OK) {
                this.videos.add(video);
            } else {
                this.errorVideos.add(video);
            }
        }
    }

    public List<Video> getVideos() {
        return Collections.unmodifiableList(this.videos);
    }

    public List<Video> getErrorVideos() {
        return Collections.unmodifiableList(this.errorVideos);
    }

    public List<Video> getAllVideosAndErrors() {
        return Collections.unmodifiableList(this.allVideos);
    }

    public Integer getCount() {
        return Integer.valueOf(this.videos.size());
    }

    @Override // com.brightcove.player.model.MetadataObject
    public String toString() {
        StringBuilder sb = new StringBuilder("Playlist{");
        if (this.properties.get("name") != null) {
            sb.append("name: ");
            sb.append(this.properties.get("name"));
        }
        if (this.properties.get("shortDescription") != null) {
            sb.append(" shortDescription: ");
            sb.append(this.properties.get("shortDescription"));
        }
        sb.append(" videos: ");
        List<Video> list = this.videos;
        sb.append(list != null ? list.size() : 0);
        sb.append("}");
        return sb.toString();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(describeContents());
        parcel.writeSerializable(this);
    }
}
