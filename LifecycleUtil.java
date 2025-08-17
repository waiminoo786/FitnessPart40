package com.brightcove.player.util;

import android.app.Activity;
import android.app.Fragment;
import android.content.res.Configuration;
import android.os.Bundle;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.view.BaseVideoView;
import java.util.HashMap;

@Emits(events = {EventType.SEEK_TO, EventType.ACTIVITY_CREATED, EventType.ACTIVITY_DESTROYED, EventType.ACTIVITY_PAUSED, EventType.ACTIVITY_RESTARTED, EventType.ACTIVITY_RESUMED, EventType.ACTIVITY_SAVE_INSTANCE_STATE, EventType.ACTIVITY_STARTED, EventType.ACTIVITY_STOPPED, EventType.CONFIGURATION_CHANGED, EventType.FRAGMENT_ACTIVITY_CREATED, EventType.FRAGMENT_CREATED_VIEW, EventType.FRAGMENT_DESTROYED, EventType.FRAGMENT_DESTROYED_VIEW, EventType.FRAGMENT_DETACHED, EventType.FRAGMENT_PAUSED, EventType.FRAGMENT_RESUMED, EventType.FRAGMENT_SAVE_INSTANCE_STATE, EventType.FRAGMENT_STARTED, EventType.FRAGMENT_STOPPED, EventType.FRAGMENT_VIEW_STATE_RESTORED})
@ListensFor(events = {EventType.ACTIVITY_DESTROYED, EventType.FRAGMENT_DESTROYED_VIEW})
/* loaded from: classes2.dex */
public class LifecycleUtil extends AbstractComponent {
    public static final String POSITION = "position";
    public static final String TAG = "LifecycleUtil";
    public static final String VIDEO_HEIGHT = "height";
    public static final String VIDEO_WIDTH = "width";
    public static final String WAS_PLAYING = "wasPlaying";
    public BaseVideoView baseVideoView;
    private long position;
    private int videoHeight;
    private int videoWidth;
    private boolean wasPlaying;

    private void onResume() {
    }

    public LifecycleUtil(BaseVideoView baseVideoView) {
        super(baseVideoView.getEventEmitter(), LifecycleUtil.class);
        this.baseVideoView = baseVideoView;
    }

    public void onConfigurationChanged(Configuration configuration) {
        HashMap map = new HashMap();
        map.put(AbstractEvent.CONFIGURATION, configuration);
        this.baseVideoView.getEventEmitter().emit(EventType.CONFIGURATION_CHANGED, map);
    }

    public void onActivityCreated(Bundle bundle) {
        HashMap map = new HashMap();
        if (bundle != null) {
            map.put(AbstractEvent.INSTANCE_STATE, bundle);
        }
        this.baseVideoView.getEventEmitter().emit(EventType.FRAGMENT_ACTIVITY_CREATED, map);
    }

    public void onCreate(Bundle bundle, Activity activity) {
        if (bundle != null) {
            this.position = bundle.getInt("position");
            this.wasPlaying = bundle.getBoolean(WAS_PLAYING);
            this.videoWidth = bundle.getInt("width");
            this.videoHeight = bundle.getInt("height");
        }
        HashMap map = new HashMap();
        map.put(AbstractEvent.ACTIVITY, activity);
        if (bundle != null) {
            map.put(AbstractEvent.INSTANCE_STATE, bundle);
        }
        this.baseVideoView.getEventEmitter().emit(EventType.ACTIVITY_CREATED, map);
    }

    public void onCreateView(Bundle bundle, Object obj) {
        if (bundle != null) {
            this.position = bundle.getLong("position");
            this.wasPlaying = bundle.getBoolean(WAS_PLAYING);
            this.videoWidth = bundle.getInt("width");
            this.videoHeight = bundle.getInt("height");
        }
        HashMap map = new HashMap();
        if (obj instanceof Fragment) {
            map.put(AbstractEvent.FRAGMENT, obj);
        } else {
            map.put(AbstractEvent.SUPPORT_FRAGMENT, obj);
        }
        if (bundle != null) {
            map.put(AbstractEvent.INSTANCE_STATE, bundle);
        }
        this.baseVideoView.getEventEmitter().emit(EventType.FRAGMENT_CREATED_VIEW, map);
    }

    public void activityOnStart() {
        onStart();
        this.baseVideoView.getEventEmitter().emit(EventType.ACTIVITY_STARTED);
    }

    public void fragmentOnStart() {
        onStart();
        this.baseVideoView.getEventEmitter().emit(EventType.FRAGMENT_STARTED);
    }

    private void onStart() {
        if (this.baseVideoView.getCurrentIndex() != -1) {
            restoreState();
        } else {
            this.baseVideoView.getEventEmitter().once(EventType.VIDEO_DURATION_CHANGED, new EventListener() { // from class: com.brightcove.player.util.LifecycleUtil.1
                @Override // com.brightcove.player.event.EventListener
                @Default
                public void processEvent(Event event) {
                    LifecycleUtil.this.restoreState();
                }
            });
        }
        resumePlaybackIfNeeded();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreState() {
        if (this.position > 0) {
            HashMap map = new HashMap();
            map.put(AbstractEvent.SEEK_POSITION, Long.valueOf(this.position));
            map.put(AbstractEvent.SEEK_POSITION_LONG, Long.valueOf(this.position));
            map.put(AbstractEvent.RESTORE_SEEK_POSITION, Long.valueOf(this.position));
            map.put(AbstractEvent.RESTORE_SEEK_POSITION_LONG, Long.valueOf(this.position));
            map.put("video", this.baseVideoView.getCurrentVideo());
            this.eventEmitter.emit(EventType.SEEK_TO, map);
            this.position = -1L;
        }
        if (this.videoWidth <= 0 || this.videoHeight <= 0) {
            return;
        }
        this.baseVideoView.getRenderView().setVideoSize(this.videoWidth, this.videoHeight);
        this.videoWidth = -1;
        this.videoHeight = -1;
    }

    public void activityOnPause() {
        onPause();
        this.baseVideoView.getEventEmitter().emit(EventType.ACTIVITY_PAUSED);
    }

    public void fragmentOnPause() {
        onPause();
        this.baseVideoView.getEventEmitter().emit(EventType.FRAGMENT_PAUSED);
    }

    private void onPause() {
        if (this.baseVideoView.isPlaying()) {
            this.wasPlaying = true;
        } else {
            this.wasPlaying = false;
        }
        this.position = this.baseVideoView.getCurrentPositionLong();
        this.videoWidth = this.baseVideoView.getVideoWidth();
        this.videoHeight = this.baseVideoView.getVideoHeight();
    }

    public void activityOnResume() {
        onResume();
        this.baseVideoView.getEventEmitter().emit(EventType.ACTIVITY_RESUMED);
    }

    public void fragmentOnResume() {
        onResume();
        this.eventEmitter.emit(EventType.FRAGMENT_RESUMED);
    }

    public void onRestart() {
        this.baseVideoView.getEventEmitter().emit(EventType.ACTIVITY_RESTARTED);
    }

    public void activityOnDestroy() {
        onDestroy();
        this.baseVideoView.getEventEmitter().emit(EventType.ACTIVITY_DESTROYED);
    }

    public void fragmentOnDestroy() {
        onDestroy();
        this.baseVideoView.getEventEmitter().emit(EventType.FRAGMENT_DESTROYED);
    }

    private void onDestroy() {
        this.baseVideoView.getEventEmitter().mo198on(EventType.ACTIVITY_DESTROYED, new EventListener() { // from class: com.brightcove.player.util.LifecycleUtil.2
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                LifecycleUtil.this.baseVideoView.getEventEmitter().off();
            }
        });
    }

    public void onDestroyView() {
        this.eventEmitter.emit(EventType.FRAGMENT_DESTROYED_VIEW);
    }

    public void onDetach() {
        this.eventEmitter.emit(EventType.FRAGMENT_DETACHED);
    }

    public void activityOnStop() {
        onStop();
        this.baseVideoView.getEventEmitter().emit(EventType.ACTIVITY_STOPPED);
    }

    public void fragmentOnStop() {
        onStop();
        this.eventEmitter.emit(EventType.FRAGMENT_STOPPED);
    }

    private void onStop() {
        this.baseVideoView.pause();
        this.baseVideoView.stopPlayback();
    }

    private void resumePlaybackIfNeeded() {
        if (this.wasPlaying) {
            if (this.baseVideoView.getCurrentIndex() != -1) {
                this.baseVideoView.start();
            } else {
                this.baseVideoView.getEventEmitter().once(EventType.VIDEO_DURATION_CHANGED, new EventListener() { // from class: com.brightcove.player.util.LifecycleUtil.3
                    @Override // com.brightcove.player.event.EventListener
                    @Default
                    public void processEvent(Event event) {
                        LifecycleUtil.this.baseVideoView.start();
                    }
                });
            }
        }
    }

    public void activityOnSaveInstanceState(Bundle bundle) {
        onSaveInstanceState(bundle);
        HashMap map = new HashMap();
        map.put(AbstractEvent.INSTANCE_STATE, bundle);
        this.baseVideoView.getEventEmitter().emit(EventType.ACTIVITY_SAVE_INSTANCE_STATE, map);
    }

    public void fragmentOnSaveInstanceState(Bundle bundle) {
        onSaveInstanceState(bundle);
        HashMap map = new HashMap();
        map.put(AbstractEvent.INSTANCE_STATE, bundle);
        this.baseVideoView.getEventEmitter().emit(EventType.FRAGMENT_SAVE_INSTANCE_STATE, map);
    }

    private void onSaveInstanceState(Bundle bundle) {
        bundle.putLong("position", this.position);
        bundle.putBoolean(WAS_PLAYING, this.wasPlaying);
    }

    public void onViewStateRestored(Bundle bundle) {
        HashMap map = new HashMap();
        if (bundle != null) {
            map.put(AbstractEvent.INSTANCE_STATE, bundle);
        }
        this.eventEmitter.emit(EventType.FRAGMENT_VIEW_STATE_RESTORED, map);
    }
}
