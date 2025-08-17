package com.brightcove.player.pictureinpicture;

import android.app.Activity;
import android.app.PendingIntent;
import android.app.RemoteAction;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.util.Log;
import android.util.Rational;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import com.brightcove.player.C1217R;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.pictureinpicture.BrightcovePictureInPictureParams;
import com.brightcove.player.util.LayoutUtil;
import com.brightcove.player.util.VideoUtil;
import com.brightcove.player.view.BaseVideoView;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes2.dex */
public class PictureInPictureManager {
    private static final String ACTION_MEDIA_CONTROL = "media_control";
    private static final int CONTROL_TYPE_PAUSE = 2;
    private static final int CONTROL_TYPE_PLAY = 1;
    public static final float DEFAULT_CLOSED_CAPTION_REDUCTION_SCALE_FACTOR = 0.5f;
    private static final String EXTRA_CONTROL_TYPE = "control_type";
    private static final int REQUEST_PAUSE = 2;
    private static final int REQUEST_PLAY = 1;
    private static final String TAG = "com.brightcove.player.pictureinpicture.PictureInPictureManager";
    private static final PictureInPictureManager mInstance = new PictureInPictureManager();
    private WeakReference<Activity> activityWeakReference;
    private Rational aspectRatio;
    private boolean closedCaptionsEnabled;
    private BroadcastReceiver mReceiver;
    private BaseVideoView mVideoView;
    private boolean onUserLeaveEnabled;
    private PictureInPictureComponent pictureInPictureComponent;
    private Rect sourceRectHint;
    private List<RemoteAction> userActions;
    private boolean wasFullScreen;
    private boolean wereClosedCaptionsEnabled;
    private float closedCaptionsScaleFactor = 0.5f;
    private BrightcovePictureInPictureParams.Builder pictureInPictureParamsBuilder = new BrightcovePictureInPictureParams.Builder();

    private PictureInPictureManager() {
    }

    public static PictureInPictureManager getInstance() {
        return mInstance;
    }

    public void registerActivity(Activity activity, BaseVideoView baseVideoView) {
        Activity registeredActivity = getRegisteredActivity();
        if (registeredActivity != null && registeredActivity == activity) {
            Log.w(TAG, "The activity is already registered with PictureInPictureManager:" + activity);
            return;
        }
        PictureInPictureComponent pictureInPictureComponent = this.pictureInPictureComponent;
        if (pictureInPictureComponent != null) {
            pictureInPictureComponent.removeListeners();
        }
        Log.v(TAG, "Registering Activity " + activity);
        this.mVideoView = baseVideoView;
        EventEmitter eventEmitter = baseVideoView.getEventEmitter();
        this.activityWeakReference = new WeakReference<>(activity);
        if (LayoutUtil.isLargeScreen(activity)) {
            this.closedCaptionsEnabled = true;
        }
        this.pictureInPictureComponent = new PictureInPictureComponent(eventEmitter);
        EventHandlerForAndroidOreo eventHandlerForAndroidOreo = new EventHandlerForAndroidOreo();
        this.pictureInPictureComponent.addListener(EventType.ENTER_PICTURE_IN_PICTURE_MODE, eventHandlerForAndroidOreo);
        this.pictureInPictureComponent.addListener(EventType.DID_ENTER_PICTURE_IN_PICTURE_MODE, eventHandlerForAndroidOreo);
        this.pictureInPictureComponent.addListener(EventType.DID_EXIT_PICTURE_IN_PICTURE_MODE, eventHandlerForAndroidOreo);
        this.pictureInPictureComponent.addListener(EventType.DID_PLAY, eventHandlerForAndroidOreo);
        this.pictureInPictureComponent.addListener(EventType.DID_PAUSE, eventHandlerForAndroidOreo);
    }

    public void unregisterActivity(Activity activity) {
        Activity registeredActivity = getRegisteredActivity();
        if (registeredActivity == null) {
            Log.w(TAG, "PictureInPictureManager did not find an activity registered. Did you forget to call registerActivity?");
            return;
        }
        if (registeredActivity == activity) {
            this.activityWeakReference.clear();
            this.activityWeakReference = null;
            this.pictureInPictureComponent.removeListeners();
            this.pictureInPictureComponent = null;
            this.mVideoView = null;
            return;
        }
        Log.w(TAG, String.format("The activity %s is different than the previously registered activity %s", activity, registeredActivity));
    }

    public void enterPictureInPictureMode() {
        if (isPictureInPictureEnabled()) {
            Activity registeredActivity = getRegisteredActivity();
            if (registeredActivity != null) {
                registeredActivity.enterPictureInPictureMode(getInstance().getBrightcovePictureInPictureParams().getAndroidPictureInPictureParams());
                return;
            } else {
                throwNoRegisteredActivityException();
                return;
            }
        }
        if (getRegisteredActivity() == null) {
            throwNoRegisteredActivityException();
        }
    }

    public boolean isInPictureInPictureMode() {
        Activity registeredActivity = getRegisteredActivity();
        return registeredActivity != null && registeredActivity.isInPictureInPictureMode();
    }

    public boolean isPictureInPictureEnabled() {
        Activity registeredActivity = getRegisteredActivity();
        return (registeredActivity == null || registeredActivity.isDestroyed() || this.mVideoView.getVideoDisplay().isCurrentVideo360Mode()) ? false : true;
    }

    public void onUserLeaveHint() {
        if (getInstance().getBrightcovePictureInPictureParams().isOnUserLeaveEnabled()) {
            enterPictureInPictureMode();
        }
    }

    public void onPictureInPictureModeChanged(boolean z, Configuration configuration) {
        HashMap map = new HashMap();
        map.put(AbstractEvent.CONFIGURATION, configuration);
        if (z) {
            emitEvent(EventType.DID_ENTER_PICTURE_IN_PICTURE_MODE, map);
        } else {
            emitEvent(EventType.DID_EXIT_PICTURE_IN_PICTURE_MODE, map);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Activity getRegisteredActivity() {
        WeakReference<Activity> weakReference = this.activityWeakReference;
        if (weakReference != null) {
            return weakReference.get();
        }
        return null;
    }

    private void emitEvent(String str, Map<String, Object> map) {
        EventEmitter eventEmitter;
        BaseVideoView baseVideoView = this.mVideoView;
        if (baseVideoView == null || (eventEmitter = baseVideoView.getEventEmitter()) == null) {
            return;
        }
        if (map != null && !map.isEmpty()) {
            eventEmitter.emit(str, map);
        } else {
            eventEmitter.emit(str);
        }
    }

    private void throwNoRegisteredActivityException() {
        throw new PictureInPictureManagerException("PictureInPictureManager did not find an activity registered. Did you forget to call registerActivity?");
    }

    private class PictureInPictureComponent extends AbstractComponent {
        PictureInPictureComponent(EventEmitter eventEmitter) {
            super(eventEmitter);
        }
    }

    private class EventHandlerForAndroidOreo implements EventListener {
        private EventHandlerForAndroidOreo() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            String type = event.getType();
            type.hashCode();
            switch (type) {
                case "enterPictureInPictureMode":
                    handleEnterPipMode();
                    break;
                case "didPause":
                case "didPlay":
                    handlePlayPause();
                    break;
                case "didExitPictureInPictureMode":
                    handleDidExitPipMode();
                    break;
                case "didEnterPictureInPictureMode":
                    handleDidEnterPipMode();
                    break;
            }
        }

        private void handleEnterPipMode() {
            PictureInPictureManager.this.enterPictureInPictureMode();
        }

        private void handleDidEnterPipMode() {
            EventEmitter eventEmitter = PictureInPictureManager.this.mVideoView.getEventEmitter();
            PictureInPictureManager pictureInPictureManager = PictureInPictureManager.this;
            pictureInPictureManager.wasFullScreen = pictureInPictureManager.mVideoView.isFullScreen();
            PictureInPictureManager pictureInPictureManager2 = PictureInPictureManager.this;
            pictureInPictureManager2.wereClosedCaptionsEnabled = VideoUtil.isClosedCaptionsEnabled(pictureInPictureManager2.mVideoView);
            if (!PictureInPictureManager.this.getBrightcovePictureInPictureParams().isClosedCaptionsEnabled() && PictureInPictureManager.this.wereClosedCaptionsEnabled) {
                VideoUtil.toggleClosedCaptions(PictureInPictureManager.this.mVideoView);
            }
            if (!PictureInPictureManager.this.wasFullScreen) {
                eventEmitter.emit(EventType.ENTER_FULL_SCREEN);
            }
            PictureInPictureManager.this.mReceiver = new BroadcastReceiver() { // from class: com.brightcove.player.pictureinpicture.PictureInPictureManager.EventHandlerForAndroidOreo.1
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    if (intent == null || !PictureInPictureManager.ACTION_MEDIA_CONTROL.equals(intent.getAction())) {
                        return;
                    }
                    int intExtra = intent.getIntExtra(PictureInPictureManager.EXTRA_CONTROL_TYPE, 0);
                    if (intExtra == 1) {
                        PictureInPictureManager.this.mVideoView.start();
                    } else {
                        if (intExtra != 2) {
                            return;
                        }
                        PictureInPictureManager.this.mVideoView.pause();
                    }
                }
            };
            Activity registeredActivity = PictureInPictureManager.this.getRegisteredActivity();
            if (registeredActivity != null) {
                registeredActivity.registerReceiver(PictureInPictureManager.this.mReceiver, new IntentFilter(PictureInPictureManager.ACTION_MEDIA_CONTROL));
            }
        }

        private void handleDidExitPipMode() {
            EventEmitter eventEmitter = PictureInPictureManager.this.mVideoView.getEventEmitter();
            if (!PictureInPictureManager.this.wasFullScreen) {
                eventEmitter.emit(EventType.EXIT_FULL_SCREEN);
            }
            if (PictureInPictureManager.this.wereClosedCaptionsEnabled && !VideoUtil.isClosedCaptionsEnabled(PictureInPictureManager.this.mVideoView)) {
                VideoUtil.toggleClosedCaptions(PictureInPictureManager.this.mVideoView);
            }
            Activity registeredActivity = PictureInPictureManager.this.getRegisteredActivity();
            if (registeredActivity != null) {
                registeredActivity.unregisterReceiver(PictureInPictureManager.this.mReceiver);
            }
            PictureInPictureManager.this.mReceiver = null;
        }

        private void handlePlayPause() {
            Activity registeredActivity = PictureInPictureManager.this.getRegisteredActivity();
            if (registeredActivity != null) {
                registeredActivity.setPictureInPictureParams(PictureInPictureManager.getInstance().getBrightcovePictureInPictureParams().getAndroidPictureInPictureParams());
            }
        }
    }

    private List<RemoteAction> getDefaultRemoteActionList() {
        ArrayList arrayList = new ArrayList();
        Activity registeredActivity = getRegisteredActivity();
        if (registeredActivity != null) {
            BaseVideoView baseVideoView = this.mVideoView;
            boolean z = baseVideoView != null && baseVideoView.isPlaying();
            int i = z ? 2 : 1;
            int i2 = z ? 2 : 1;
            int i3 = z ? C1217R.drawable.ic_pause_24dp : C1217R.drawable.ic_play_arrow_24dp;
            String string = registeredActivity.getString(z ? C1217R.string.desc_pause : C1217R.string.desc_play);
            arrayList.add(new RemoteAction(Icon.createWithResource(registeredActivity, i3), string, string, PendingIntent.getBroadcast(registeredActivity, i, new Intent(ACTION_MEDIA_CONTROL).putExtra(EXTRA_CONTROL_TYPE, i2), AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL)));
        } else {
            throwNoRegisteredActivityException();
        }
        return arrayList;
    }

    public BrightcovePictureInPictureParams getBrightcovePictureInPictureParams() {
        return this.pictureInPictureParamsBuilder.setAspectRatio(this.aspectRatio).setActions(getUserActions()).setSourceRectHint(this.sourceRectHint).setClosedCaptionsReductionScaleFactor(this.closedCaptionsScaleFactor).setClosedCaptionsEnabled(this.closedCaptionsEnabled).setOnUserLeaveEnabled(this.onUserLeaveEnabled).build();
    }

    public PictureInPictureManager setAspectRatio(Rational rational) {
        this.aspectRatio = rational;
        return this;
    }

    private List<RemoteAction> getUserActions() {
        ArrayList arrayList = new ArrayList();
        List<RemoteAction> list = this.userActions;
        if (list != null) {
            arrayList.addAll(list);
        }
        arrayList.addAll(getDefaultRemoteActionList());
        return arrayList;
    }

    public PictureInPictureManager setUserActions(List<RemoteAction> list) {
        this.userActions = list;
        return this;
    }

    public PictureInPictureManager setSourceRectHint(Rect rect) {
        this.sourceRectHint = rect;
        return this;
    }

    public PictureInPictureManager setClosedCaptionsEnabled(boolean z) {
        this.closedCaptionsEnabled = z;
        return this;
    }

    public PictureInPictureManager setOnUserLeaveEnabled(boolean z) {
        this.onUserLeaveEnabled = z;
        return this;
    }

    public PictureInPictureManager setClosedCaptionsReductionScaleFactor(float f) {
        if (f > 0.0f && f <= 1.0f) {
            this.closedCaptionsScaleFactor = f;
        }
        return this;
    }
}
