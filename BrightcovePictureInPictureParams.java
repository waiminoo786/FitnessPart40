package com.brightcove.player.pictureinpicture;

import android.app.PictureInPictureParams;
import android.app.RemoteAction;
import android.graphics.Rect;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Rational;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public final class BrightcovePictureInPictureParams implements Parcelable {
    public static final Parcelable.Creator<BrightcovePictureInPictureParams> CREATOR = new Parcelable.Creator<BrightcovePictureInPictureParams>() { // from class: com.brightcove.player.pictureinpicture.BrightcovePictureInPictureParams.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BrightcovePictureInPictureParams createFromParcel(Parcel parcel) {
            return new BrightcovePictureInPictureParams(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BrightcovePictureInPictureParams[] newArray(int i) {
            return new BrightcovePictureInPictureParams[i];
        }
    };
    private Rational mAspectRatio;
    private boolean mClosedCaptionsEnabled;
    private float mClosedCaptionsReductionScaleFactor;
    private boolean mOnUserLeaveEnabled;
    private Rect mSourceRectHint;
    private List<RemoteAction> mUserActions;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public static class Builder {
        private Rational mAspectRatio;
        private boolean mClosedCaptionsEnabled;
        private float mClosedCaptionsReductionScaleFactor = 1.0f;
        private boolean mOnUserLeaveEnabled;
        private Rect mSourceRectHint;
        private List<RemoteAction> mUserActions;

        public Builder setAspectRatio(Rational rational) {
            this.mAspectRatio = rational;
            return this;
        }

        public Builder setActions(List<RemoteAction> list) {
            if (this.mUserActions != null) {
                this.mUserActions = null;
            }
            if (list != null) {
                this.mUserActions = new ArrayList(list);
            }
            return this;
        }

        public Builder setSourceRectHint(Rect rect) {
            if (rect == null) {
                this.mSourceRectHint = null;
            } else {
                this.mSourceRectHint = new Rect(rect);
            }
            return this;
        }

        public Builder setClosedCaptionsEnabled(boolean z) {
            this.mClosedCaptionsEnabled = z;
            return this;
        }

        public Builder setOnUserLeaveEnabled(boolean z) {
            this.mOnUserLeaveEnabled = z;
            return this;
        }

        public Builder setClosedCaptionsReductionScaleFactor(float f) {
            if (f > 0.0f && f <= 1.0f) {
                this.mClosedCaptionsReductionScaleFactor = f;
            }
            return this;
        }

        public BrightcovePictureInPictureParams build() {
            return new BrightcovePictureInPictureParams(this.mAspectRatio, this.mUserActions, this.mSourceRectHint, this.mClosedCaptionsEnabled, this.mOnUserLeaveEnabled, this.mClosedCaptionsReductionScaleFactor);
        }
    }

    BrightcovePictureInPictureParams() {
    }

    BrightcovePictureInPictureParams(Parcel parcel) {
        if (parcel.readInt() != 0) {
            readRationalParcel(parcel);
        }
        if (parcel.readInt() != 0) {
            readRemoteActionParcel(parcel);
        }
        if (parcel.readInt() != 0) {
            this.mSourceRectHint = (Rect) Rect.CREATOR.createFromParcel(parcel);
        }
        if (parcel.readInt() != 0) {
            this.mClosedCaptionsEnabled = true;
        }
        if (parcel.readInt() != 0) {
            this.mOnUserLeaveEnabled = true;
        }
        this.mClosedCaptionsReductionScaleFactor = parcel.readFloat();
    }

    private void readRationalParcel(Parcel parcel) {
        this.mAspectRatio = new Rational(parcel.readInt(), parcel.readInt());
    }

    private void readRemoteActionParcel(Parcel parcel) {
        ArrayList arrayList = new ArrayList();
        this.mUserActions = arrayList;
        parcel.readList(arrayList, RemoteAction.class.getClassLoader());
    }

    BrightcovePictureInPictureParams(Rational rational, List<RemoteAction> list, Rect rect, boolean z, boolean z2, float f) {
        this.mAspectRatio = rational;
        this.mUserActions = list;
        this.mSourceRectHint = rect;
        this.mClosedCaptionsEnabled = z;
        this.mOnUserLeaveEnabled = z2;
        this.mClosedCaptionsReductionScaleFactor = f;
    }

    public void copyOnlySet(BrightcovePictureInPictureParams brightcovePictureInPictureParams) {
        if (brightcovePictureInPictureParams.hasSetAspectRatio()) {
            this.mAspectRatio = brightcovePictureInPictureParams.mAspectRatio;
        }
        if (brightcovePictureInPictureParams.hasSetActions()) {
            this.mUserActions = brightcovePictureInPictureParams.mUserActions;
        }
        if (brightcovePictureInPictureParams.hasSourceBoundsHint()) {
            this.mSourceRectHint = new Rect(brightcovePictureInPictureParams.getSourceRectHint());
        }
    }

    public float getAspectRatio() {
        Rational rational = this.mAspectRatio;
        if (rational != null) {
            return rational.floatValue();
        }
        return 0.0f;
    }

    public Rational getAspectRatioRational() {
        return this.mAspectRatio;
    }

    public boolean hasSetAspectRatio() {
        return this.mAspectRatio != null;
    }

    public List<RemoteAction> getActions() {
        return this.mUserActions;
    }

    public boolean hasSetActions() {
        return this.mUserActions != null;
    }

    public void truncateActions(int i) {
        List<RemoteAction> list = this.mUserActions;
        if (list != null) {
            this.mUserActions = list.subList(0, Math.min(list.size(), i));
        }
    }

    public Rect getSourceRectHint() {
        return this.mSourceRectHint;
    }

    public boolean hasSourceBoundsHint() {
        Rect rect = this.mSourceRectHint;
        return (rect == null || rect.isEmpty()) ? false : true;
    }

    public boolean isClosedCaptionsEnabled() {
        return this.mClosedCaptionsEnabled;
    }

    public boolean isOnUserLeaveEnabled() {
        return this.mOnUserLeaveEnabled;
    }

    public float getClosedCaptionsReductionScaleFactor() {
        return this.mClosedCaptionsReductionScaleFactor;
    }

    public PictureInPictureParams getAndroidPictureInPictureParams() {
        return new PictureInPictureParams.Builder().setActions(this.mUserActions).setAspectRatio(this.mAspectRatio).setSourceRectHint(this.mSourceRectHint).build();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        if (this.mAspectRatio != null) {
            parcel.writeInt(1);
            parcel.writeInt(this.mAspectRatio.getNumerator());
            parcel.writeInt(this.mAspectRatio.getDenominator());
        } else {
            parcel.writeInt(0);
        }
        if (this.mUserActions != null) {
            parcel.writeInt(1);
            parcel.writeList(this.mUserActions);
        } else {
            parcel.writeInt(0);
        }
        if (this.mSourceRectHint != null) {
            parcel.writeInt(1);
            this.mSourceRectHint.writeToParcel(parcel, 0);
        } else {
            parcel.writeInt(0);
        }
        parcel.writeInt(this.mClosedCaptionsEnabled ? 1 : 0);
        parcel.writeInt(this.mOnUserLeaveEnabled ? 1 : 0);
        parcel.writeFloat(this.mClosedCaptionsReductionScaleFactor);
    }
}
