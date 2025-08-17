package com.brightcove.player.network;

import android.os.Parcel;
import android.os.Parcelable;
import com.brightcove.player.offline.C1332R;
import com.brightcove.player.util.Convert;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* loaded from: classes2.dex */
public class DownloadStatus implements Parcelable {
    public static final Parcelable.Creator<DownloadStatus> CREATOR = new Parcelable.Creator<DownloadStatus>() { // from class: com.brightcove.player.network.DownloadStatus.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DownloadStatus createFromParcel(Parcel parcel) {
            DownloadStatus downloadStatus = new DownloadStatus();
            downloadStatus.setCode(parcel.readInt());
            downloadStatus.setReason(parcel.readInt());
            downloadStatus.bytesDownloaded = parcel.readLong();
            downloadStatus.actualSize = parcel.readLong();
            downloadStatus.estimatedSize = parcel.readLong();
            downloadStatus.time = parcel.readLong();
            return downloadStatus;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DownloadStatus[] newArray(int i) {
            return new DownloadStatus[i];
        }
    };
    public static final int ERROR_CANNOT_RESUME = 1008;
    public static final int ERROR_DEVICE_NOT_FOUND = 1007;
    public static final int ERROR_FILE_ALREADY_EXISTS = 1009;
    public static final int ERROR_FILE_ERROR = 1001;
    public static final int ERROR_HTTP_DATA_ERROR = 1004;
    public static final int ERROR_INSUFFICIENT_SPACE = 1006;
    public static final int ERROR_NONE = 0;
    public static final int ERROR_TOO_MANY_REDIRECTS = 1005;
    public static final int ERROR_UNHANDLED_HTTP_CODE = 1002;
    public static final int ERROR_UNKNOWN = 1000;
    public static final int PAUSED_QUEUED_FOR_WIFI = 3;
    public static final int PAUSED_UNKNOWN = 4;
    public static final int PAUSED_WAITING_FOR_NETWORK = 2;
    public static final int PAUSED_WAITING_TO_RETRY = 1;
    public static final int STATUS_CANCELLING = -2;
    public static final int STATUS_COMPLETE = 8;
    public static final int STATUS_DELETING = -3;
    public static final int STATUS_DOWNLOADING = 2;
    public static final int STATUS_FAILED = 16;
    public static final int STATUS_NOT_QUEUED = 0;
    public static final int STATUS_PAUSED = -4;
    public static final int STATUS_PENDING = 1;
    public static final int STATUS_QUEUEING = -1;
    public static final int STATUS_RETRY = 4;
    long actualSize;
    long bytesDownloaded;
    long estimatedSize;
    long time;
    int code = 0;
    int reason = 0;

    @Retention(RetentionPolicy.SOURCE)
    public @interface ReasonCode {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusCode {
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public static DownloadStatus createForInvalidDownloadsFile() {
        DownloadStatus downloadStatus = new DownloadStatus();
        downloadStatus.setCode(0);
        downloadStatus.setReason(1007);
        return downloadStatus;
    }

    public String toString() {
        return Convert.toJsonString(this);
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof DownloadStatus)) {
            return false;
        }
        DownloadStatus downloadStatus = (DownloadStatus) obj;
        return this.code == downloadStatus.code && this.reason == downloadStatus.reason && this.bytesDownloaded == downloadStatus.bytesDownloaded && this.actualSize == downloadStatus.actualSize && this.estimatedSize == downloadStatus.estimatedSize;
    }

    public int hashCode() {
        int i = this.code + this.reason;
        long j = this.bytesDownloaded;
        int i2 = i + ((int) (j ^ (j >>> 32)));
        long j2 = this.actualSize;
        return i2 + ((int) (j2 ^ (j2 >>> 32)));
    }

    public boolean isMarkedForDeletion() {
        int i = this.code;
        return i == -2 || i == -3;
    }

    public int getStatusMessage() {
        return toStatusMessage(this.code);
    }

    public static int toStatusMessage(int i) {
        if (i == -4) {
            return C1332R.string.odrm_download_paused;
        }
        if (i == -3) {
            return C1332R.string.odrm_download_deleting;
        }
        if (i == -2) {
            return C1332R.string.odrm_download_cancelling;
        }
        if (i == -1) {
            return C1332R.string.odrm_download_queuing;
        }
        if (i == 1) {
            return C1332R.string.odrm_download_pending;
        }
        if (i == 2) {
            return C1332R.string.odrm_download_running;
        }
        if (i == 4) {
            return C1332R.string.odrm_download_waiting_retry;
        }
        if (i == 8) {
            return C1332R.string.odrm_download_complete;
        }
        if (i == 16) {
            return C1332R.string.odrm_download_failed;
        }
        return C1332R.string.odrm_download_not_queued;
    }

    public int getReasonMessage() {
        return toReasonMessage(this.reason);
    }

    public static int toReasonMessage(int i) {
        if (i == 1) {
            return C1332R.string.odrm_paused_waiting_to_retry;
        }
        if (i == 2) {
            return C1332R.string.odrm_paused_waiting_for_network;
        }
        if (i == 3) {
            return C1332R.string.odrm_paused_waiting_for_wifi;
        }
        if (i != 4) {
            switch (i) {
                case 1000:
                    return C1332R.string.odrm_error_unknown;
                case 1001:
                    return C1332R.string.odrm_error_file_error;
                case 1002:
                    return C1332R.string.odrm_error_unhandled_http_code;
                default:
                    switch (i) {
                        case 1004:
                            return C1332R.string.odrm_error_http_data_error;
                        case 1005:
                            return C1332R.string.odrm_error_too_many_redirects;
                        case 1006:
                            return C1332R.string.odrm_error_insufficient_space;
                        case 1007:
                            return C1332R.string.odrm_error_device_not_found;
                        case 1008:
                            return C1332R.string.odrm_error_cannot_resume;
                        case 1009:
                            return C1332R.string.odrm_error_file_already_exists;
                        default:
                            return C1332R.string.odrm_download_pending;
                    }
            }
        }
        return C1332R.string.odrm_paused_unknown;
    }

    public long getTime() {
        return this.time;
    }

    public int getCode() {
        return this.code;
    }

    void setCode(int i) {
        if (i == 1) {
            this.code = 1;
            return;
        }
        if (i == 2) {
            this.code = 2;
            return;
        }
        if (i == 4) {
            this.code = 4;
            return;
        }
        if (i == 8) {
            this.code = 8;
        } else if (i == 16) {
            this.code = 16;
        } else {
            this.code = i;
        }
    }

    void setReason(int i) {
        this.reason = i;
    }

    public int getReason() {
        return this.reason;
    }

    public long getBytesDownloaded() {
        return this.bytesDownloaded;
    }

    public long getActualSize() {
        return this.actualSize;
    }

    public long getEstimatedSize() {
        return this.estimatedSize;
    }

    public long getMaxSize() {
        return Math.max(this.actualSize, this.estimatedSize);
    }

    public double getProgress() {
        long maxSize = getMaxSize();
        if (maxSize == 0) {
            return Double.NaN;
        }
        return (this.bytesDownloaded * 100.0d) / maxSize;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.code);
        parcel.writeInt(this.reason);
        parcel.writeLong(this.bytesDownloaded);
        parcel.writeLong(this.actualSize);
        parcel.writeLong(this.estimatedSize);
        parcel.writeLong(this.time);
    }
}
