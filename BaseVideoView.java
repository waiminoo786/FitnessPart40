package com.brightcove.player.view;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Pair;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.MediaController;
import com.brightcove.player.C1217R;
import com.brightcove.player.accessibility.BaseVideoViewAccessibilityDelegate;
import com.brightcove.player.analytics.Analytics;
import com.brightcove.player.captioning.BrightcoveCaptionFormat;
import com.brightcove.player.captioning.LoadCaptionsService;
import com.brightcove.player.concurrency.ConcurrencyClient;
import com.brightcove.player.controller.BrightcoveAudioTracksController;
import com.brightcove.player.controller.BrightcoveClosedCaptioningController;
import com.brightcove.player.controller.DefaultSourceSelectionController;
import com.brightcove.player.controller.FullScreenController;
import com.brightcove.player.controller.MediaControlsVisibilityManager;
import com.brightcove.player.controller.VideoPlaybackController;
import com.brightcove.player.display.VideoDisplayComponent;
import com.brightcove.player.display.VideoStillDisplayComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Component;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventEmitterImpl;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.event.RegisteringEventEmitter;
import com.brightcove.player.management.BrightcovePluginManager;
import com.brightcove.player.mediacontroller.BrightcoveMediaController;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import com.brightcove.player.pictureinpicture.PictureInPictureManager;
import com.brightcove.player.util.EventUtil;
import com.brightcove.player.util.NumberUtil;
import com.brightcove.player.util.VideoUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Emits(events = {EventType.DID_CHANGE_LIST, EventType.DID_SELECT_SOURCE, "error", "pause", "play", EventType.PREBUFFER_NEXT_VIDEO, EventType.READY_TO_PLAY, EventType.SEEK_TO, EventType.SELECT_SOURCE, EventType.SET_SOURCE, EventType.SET_VIDEO, "stop", EventType.WILL_CHANGE_VIDEO, EventType.ON_FRAME_AVAILABLE, EventType.PROJECTION_FORMAT_CHANGED})
@ListensFor(events = {EventType.ACTIVITY_CREATED, EventType.ACTIVITY_SAVE_INSTANCE_STATE, EventType.ACTIVITY_STARTED, EventType.AD_PROGRESS, EventType.BUFFERED_UPDATE, EventType.CAPTIONS_LANGUAGES, EventType.COMPLETED, EventType.DID_LOAD_CLOSED_CAPTIONS, EventType.DID_PAUSE, EventType.DID_PLAY, EventType.DID_SEEK_TO, EventType.DID_SET_SOURCE, EventType.DID_SET_VIDEO, EventType.DID_STOP, EventType.HIDE_SEEK_CONTROLS, "progress", EventType.SEEK_TO, EventType.SHOW_SEEK_CONTROLS, EventType.SOURCE_NOT_PLAYABLE, EventType.VIDEO_DURATION_CHANGED, EventType.WILL_CHANGE_VIDEO, EventType.WILL_INTERRUPT_CONTENT, EventType.WILL_RESUME_CONTENT})
/* loaded from: classes2.dex */
public abstract class BaseVideoView extends FrameLayout implements Component, MediaController.MediaPlayerControl {
    private static final String TAG = "BaseVideoView";
    protected BrightcoveAudioTracksController brightcoveAudioTracksController;
    protected BrightcoveClosedCaptioningController brightcoveClosedCaptioningController;
    private BrightcoveClosedCaptioningView brightcoveClosedCaptioningView;
    private int bufferedPercent;
    private ConcurrencyClient concurrencyClient;
    private int currentIndex;
    private boolean currentlyPlaying;

    @Deprecated
    protected int duration;
    protected long durationLong;
    protected EventEmitter eventEmitter;
    private FullScreenController fullScreenController;
    private boolean hasPendingPlay;
    private boolean hasSetSource;
    protected ImageView imageView;
    protected Map<String, Integer> listenerTokens;
    private MediaControlsVisibilityManager mediaControlsVisibilityManager;
    private MediaControlsWrapper mediaControlsWrapper;
    private MediaPlayer.OnCompletionListener onCompletionListener;
    private MediaPlayer.OnInfoListener onInfoListener;
    protected MediaPlayer.OnPreparedListener onPreparedListener;
    private List<OnVideoViewSizeChangedListener> onVideoViewSizeChangedListeners;
    protected VideoPlaybackController playbackController;

    @Deprecated
    protected int playheadPosition;
    protected long playheadPositionLong;
    protected BrightcovePluginManager pluginManager;
    protected DefaultSourceSelectionController sourceController;
    private boolean streamConcurrencyEnabled;
    protected VideoDisplayComponent videoDisplay;
    protected VideoStillDisplayComponent videoStillDisplay;
    private Map<Video, Source> videoToSourceMap;
    private ArrayList<Video> videos;

    private interface MediaControlsWrapper {
        void attachMediaController();

        BrightcoveMediaController getBrightcoveMediaController();

        MediaController getMediaController();

        void hideMediaControls();

        boolean isShowing();

        void setMediaPlayer(MediaController.MediaPlayerControl mediaPlayerControl);

        void showMediaControls();

        void toggleMediaControlsVisibility();

        void updatePausePlayState();
    }

    public interface OnVideoViewSizeChangedListener {
        void onVideoViewSizeChange(int i, int i2, int i3, int i4);
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    public boolean canPause() {
        return true;
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    public boolean canSeekBackward() {
        return true;
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    public boolean canSeekForward() {
        return true;
    }

    protected abstract boolean canShowMediaControls();

    protected abstract VideoDisplayComponent createVideoDisplayComponent(EventEmitter eventEmitter);

    @Override // android.widget.MediaController.MediaPlayerControl
    public int getAudioSessionId() {
        return 0;
    }

    public abstract RenderView getRenderView();

    public abstract int getVideoHeight();

    public abstract int getVideoWidth();

    public boolean isHlsRecommended() {
        return false;
    }

    public void seekToLive() {
    }

    public BaseVideoView(Context context) {
        super(context);
        this.videos = new ArrayList<>();
        this.videoToSourceMap = new HashMap();
        this.currentIndex = -1;
        this.listenerTokens = new HashMap();
        init(context);
    }

    public BaseVideoView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public BaseVideoView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.videos = new ArrayList<>();
        this.videoToSourceMap = new HashMap();
        this.currentIndex = -1;
        this.listenerTokens = new HashMap();
        init(context);
    }

    public void addOnVideoViewSizeChangedListener(OnVideoViewSizeChangedListener onVideoViewSizeChangedListener) {
        if (this.onVideoViewSizeChangedListeners == null) {
            this.onVideoViewSizeChangedListeners = new ArrayList();
        }
        this.onVideoViewSizeChangedListeners.add(onVideoViewSizeChangedListener);
    }

    public void removeOnVideoViewSizeChangedListener(OnVideoViewSizeChangedListener onVideoViewSizeChangedListener) {
        List<OnVideoViewSizeChangedListener> list = this.onVideoViewSizeChangedListeners;
        if (list != null) {
            list.remove(onVideoViewSizeChangedListener);
        }
    }

    public void setStreamConcurrencyEnabled(boolean z) {
        this.streamConcurrencyEnabled = z;
        if (z) {
            this.concurrencyClient = new ConcurrencyClient(getContext(), this.eventEmitter, this);
        }
    }

    public void setStreamConcurrencyRequestHeaders(Map<String, String> map) {
        ConcurrencyClient concurrencyClient = this.concurrencyClient;
        if (concurrencyClient != null) {
            concurrencyClient.setRequestHeaders(map);
        }
    }

    public void setStreamConcurrencySessionsListener(ConcurrencyClient.SessionsListener sessionsListener) {
        ConcurrencyClient concurrencyClient = this.concurrencyClient;
        if (concurrencyClient != null) {
            concurrencyClient.setSessionsListener(sessionsListener);
        }
    }

    public void requestActiveSessions() {
        ConcurrencyClient concurrencyClient = this.concurrencyClient;
        if (concurrencyClient != null) {
            concurrencyClient.requestActiveSessions();
        }
    }

    public boolean isStreamConcurrencyEnabled() {
        return this.streamConcurrencyEnabled;
    }

    public final ConcurrencyClient getConcurrencyClient() {
        return this.concurrencyClient;
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        List<OnVideoViewSizeChangedListener> list = this.onVideoViewSizeChangedListeners;
        if (list != null) {
            Iterator<OnVideoViewSizeChangedListener> it = list.iterator();
            while (it.hasNext()) {
                it.next().onVideoViewSizeChange(i, i2, i3, i4);
            }
        }
    }

    @Override // android.view.View, android.view.ViewParent
    public void requestLayout() {
        super.requestLayout();
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            getChildAt(i).requestLayout();
        }
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        Log.i(TAG, "onTouchEvent");
        if (getPictureInPictureManager().isInPictureInPictureMode()) {
            return false;
        }
        toggleMediaControlsVisibility();
        return false;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (isAccessibilityFocused()) {
            return true;
        }
        return super.onInterceptTouchEvent(motionEvent);
    }

    protected void init(Context context) {
        Log.i(TAG, "init");
        setUpAccessibility();
        resetMetaData();
        this.playheadPosition = -1;
        this.playheadPositionLong = -1L;
        setClickable(true);
        setFocusable(true);
        setFocusableInTouchMode(true);
        ImageView imageView = new ImageView(context);
        this.imageView = imageView;
        addView(imageView);
    }

    private void setUpAccessibility() {
        setContentDescription(getResources().getString(C1217R.string.desc_video_player));
        setAccessibilityDelegate(new BaseVideoViewAccessibilityDelegate(this));
    }

    @Override // android.view.View
    public void setLayoutParams(ViewGroup.LayoutParams layoutParams) {
        Log.v(TAG, "setLayoutParams: " + layoutParams);
        super.setLayoutParams(layoutParams);
        if (layoutParams != null) {
            setChildLayoutParams(layoutParams);
        }
    }

    protected void setChildLayoutParams(ViewGroup.LayoutParams layoutParams) {
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(layoutParams.width, layoutParams.height);
        layoutParams2.gravity = 17;
        this.imageView.setLayoutParams(layoutParams2);
        BrightcoveClosedCaptioningView brightcoveClosedCaptioningView = this.brightcoveClosedCaptioningView;
        if (brightcoveClosedCaptioningView != null) {
            brightcoveClosedCaptioningView.setLayoutParams(layoutParams2);
        }
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        finishInitialization();
    }

    public void finishInitialization() {
        if (this.eventEmitter == null) {
            setEventEmitter(new EventEmitterImpl());
        }
        MediaControlsVisibilityManager mediaControlsVisibilityManager = new MediaControlsVisibilityManager(this);
        this.mediaControlsVisibilityManager = mediaControlsVisibilityManager;
        mediaControlsVisibilityManager.initListeners(this.eventEmitter);
        this.fullScreenController = new FullScreenController(this);
    }

    protected void resetMetaData() {
        this.bufferedPercent = 0;
        this.playheadPosition = 0;
        this.playheadPositionLong = 0L;
        this.duration = -1;
        this.durationLong = -1L;
        setCurrentlyPlaying(false);
    }

    public MediaController getMediaController() {
        MediaControlsWrapper mediaControlsWrapper = this.mediaControlsWrapper;
        if (mediaControlsWrapper != null) {
            return mediaControlsWrapper.getMediaController();
        }
        return null;
    }

    public BrightcoveMediaController getBrightcoveMediaController() {
        MediaControlsWrapper mediaControlsWrapper = this.mediaControlsWrapper;
        if (mediaControlsWrapper != null) {
            return mediaControlsWrapper.getBrightcoveMediaController();
        }
        return null;
    }

    public PictureInPictureManager getPictureInPictureManager() {
        return PictureInPictureManager.getInstance();
    }

    protected DefaultSourceSelectionController createSourceSelectionController(EventEmitter eventEmitter) {
        return new DefaultSourceSelectionController(eventEmitter);
    }

    public void setEventEmitter(EventEmitter eventEmitter) {
        this.eventEmitter = RegisteringEventEmitter.build(eventEmitter, getClass());
        this.playbackController = new VideoPlaybackController(eventEmitter);
        this.sourceController = createSourceSelectionController(eventEmitter);
        this.videoStillDisplay = new VideoStillDisplayComponent(this.imageView, eventEmitter);
        this.pluginManager = new BrightcovePluginManager(eventEmitter);
        this.brightcoveClosedCaptioningController = new BrightcoveClosedCaptioningController(this, getContext());
        this.videoDisplay = createVideoDisplayComponent(eventEmitter);
        this.brightcoveAudioTracksController = new BrightcoveAudioTracksController(this, getContext());
        initListeners();
    }

    public EventEmitter getEventEmitter() {
        EventEmitter eventEmitter = this.eventEmitter;
        if (eventEmitter == null) {
            return null;
        }
        return ((RegisteringEventEmitter) eventEmitter).getRootEmitter();
    }

    public int getMeasuredVideoWidth() {
        return getRenderView().getMeasuredVideoWidth();
    }

    public int getMeasuredVideoHeight() {
        return getRenderView().getMeasuredVideoHeight();
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    @Deprecated
    public int getDuration() {
        return this.duration;
    }

    public long getDurationLong() {
        return this.durationLong;
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    @Deprecated
    public int getCurrentPosition() {
        return this.playheadPosition;
    }

    public long getCurrentPositionLong() {
        return this.playheadPositionLong;
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    public int getBufferPercentage() {
        return this.bufferedPercent;
    }

    public boolean isFullScreen() {
        return this.fullScreenController.isFullScreen();
    }

    protected class OnProgressListener implements EventListener {
        protected OnProgressListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            long integerProperty;
            long integerProperty2;
            if (BaseVideoView.this.isPlaying()) {
                if (event.properties.containsKey("durationLong")) {
                    integerProperty = event.getLongProperty("durationLong");
                } else {
                    integerProperty = event.getIntegerProperty("duration");
                }
                if ((integerProperty > -1 && integerProperty != BaseVideoView.this.durationLong) || (integerProperty > -1 && integerProperty != ((long) BaseVideoView.this.duration))) {
                    Log.v(BaseVideoView.TAG, String.format(Locale.getDefault(), "Changing duration to %d.", Long.valueOf(integerProperty)));
                    BaseVideoView.this.duration = NumberUtil.safeLongToInt(integerProperty);
                    BaseVideoView.this.durationLong = integerProperty;
                    if (BaseVideoView.this.mediaControlsWrapper instanceof LegacyMediaControlsWrapper) {
                        BaseVideoView.this.showMediaController();
                    }
                }
                if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG)) {
                    integerProperty2 = event.getLongProperty(AbstractEvent.PLAYHEAD_POSITION_LONG);
                } else {
                    integerProperty2 = event.getIntegerProperty(AbstractEvent.PLAYHEAD_POSITION);
                }
                if (integerProperty2 <= -1 || integerProperty2 == BaseVideoView.this.playheadPositionLong) {
                    return;
                }
                BaseVideoView.this.playheadPosition = NumberUtil.safeLongToInt(integerProperty2);
                BaseVideoView.this.playheadPositionLong = integerProperty2;
            }
        }
    }

    protected void initListeners() {
        addListener(EventType.SOURCE_NOT_PLAYABLE, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView.1
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                BaseVideoView.this.eventEmitter.emit("stop");
            }
        });
        addListener(EventType.VIDEO_DURATION_CHANGED, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView.2
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                long integerProperty;
                if (event.properties.containsKey("durationLong")) {
                    integerProperty = event.getLongProperty("durationLong");
                } else {
                    integerProperty = event.getIntegerProperty("duration");
                }
                if (integerProperty > 0) {
                    Log.v(BaseVideoView.TAG, String.format(Locale.getDefault(), "videoDurationChanged: changing duration to %d.", Long.valueOf(integerProperty)));
                    BaseVideoView.this.duration = NumberUtil.safeLongToInt(integerProperty);
                    BaseVideoView.this.durationLong = integerProperty;
                    BaseVideoView.this.showMediaController();
                }
            }
        });
        OnProgressListener onProgressListener = new OnProgressListener();
        addListener("progress", onProgressListener);
        addListener(EventType.AD_PROGRESS, onProgressListener);
        addListener(EventType.DID_SET_SOURCE, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView.3
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                BaseVideoView.this.onPrepared();
                Video video = (Video) event.properties.get("video");
                if (video != null && !video.equals(BaseVideoView.this.getCurrentVideo()) && BaseVideoView.this.videos.indexOf(video) >= 0) {
                    BaseVideoView.this.currentIndex++;
                }
                BaseVideoView.this.hasSetSource = true;
                if (BaseVideoView.this.hasPendingPlay) {
                    BaseVideoView.this.hasPendingPlay = false;
                    HashMap map = new HashMap();
                    map.put("video", BaseVideoView.this.getCurrentVideo());
                    BaseVideoView.this.eventEmitter.emit("play", map);
                }
            }
        });
        addListener(EventType.DID_SET_VIDEO, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView.4
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                Video video = (Video) event.properties.get("video");
                if (BaseVideoView.this.brightcoveClosedCaptioningView != null) {
                    BaseVideoView.this.brightcoveClosedCaptioningView.clear();
                }
                BaseVideoView.this.setupClosedCaptioningRendering(video);
            }
        });
        addListener(EventType.COMPLETED, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda4
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6528lambda$initListeners$0$combrightcoveplayerviewBaseVideoView(event);
            }
        });
        addListener(EventType.BUFFERED_UPDATE, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda5
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6529lambda$initListeners$1$combrightcoveplayerviewBaseVideoView(event);
            }
        });
        addListener(EventType.SEEK_TO, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda6
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6530lambda$initListeners$2$combrightcoveplayerviewBaseVideoView(event);
            }
        });
        addListener(EventType.DID_SEEK_TO, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda7
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6531lambda$initListeners$3$combrightcoveplayerviewBaseVideoView(event);
            }
        });
        addListener(EventType.DID_PLAY, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda8
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6532lambda$initListeners$4$combrightcoveplayerviewBaseVideoView(event);
            }
        });
        addListener(EventType.DID_STOP, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda9
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6533lambda$initListeners$5$combrightcoveplayerviewBaseVideoView(event);
            }
        });
        addListener(EventType.DID_PAUSE, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda10
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6534lambda$initListeners$6$combrightcoveplayerviewBaseVideoView(event);
            }
        });
        addListener(EventType.WILL_INTERRUPT_CONTENT, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda11
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6536lambda$initListeners$8$combrightcoveplayerviewBaseVideoView(event);
            }
        });
        addListener(EventType.WILL_RESUME_CONTENT, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m6537lambda$initListeners$9$combrightcoveplayerviewBaseVideoView(event);
            }
        });
        addListener(EventType.DID_LOAD_CLOSED_CAPTIONS, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView.5
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                if (BaseVideoView.this.brightcoveClosedCaptioningView != null) {
                    if (event.properties.containsKey(AbstractEvent.TTML_DOCUMENT) || event.properties.containsKey(AbstractEvent.WEBVTT_DOCUMENT)) {
                        if (BaseVideoView.this.brightcoveClosedCaptioningView.getParent() == null) {
                            BaseVideoView baseVideoView = BaseVideoView.this;
                            baseVideoView.addView(baseVideoView.brightcoveClosedCaptioningView);
                            return;
                        }
                        return;
                    }
                    if (BaseVideoView.this.brightcoveClosedCaptioningView.getParent() != null) {
                        BaseVideoView baseVideoView2 = BaseVideoView.this;
                        baseVideoView2.removeView(baseVideoView2.brightcoveClosedCaptioningView);
                    }
                }
            }
        });
        addListener(EventType.CAPTIONS_LANGUAGES, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView.6
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                List list = (List) event.properties.get(AbstractEvent.LANGUAGES);
                if (list != null && !list.isEmpty()) {
                    BaseVideoView.this.setupClosedCaptioningRendering();
                } else {
                    BaseVideoView.this.disableClosedCaptioningRendering();
                }
            }
        });
    }

    /* renamed from: lambda$initListeners$0$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6528lambda$initListeners$0$combrightcoveplayerviewBaseVideoView(Event event) {
        MediaPlayer.OnCompletionListener onCompletionListener = this.onCompletionListener;
        if (onCompletionListener != null) {
            onCompletionListener.onCompletion(null);
        }
        this.playheadPosition = 0;
        this.playheadPositionLong = 0L;
        setCurrentlyPlaying(false);
    }

    /* renamed from: lambda$initListeners$1$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6529lambda$initListeners$1$combrightcoveplayerviewBaseVideoView(Event event) {
        this.bufferedPercent = event.getIntegerProperty(AbstractEvent.PERCENT_COMPLETE);
    }

    /* renamed from: lambda$initListeners$2$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6530lambda$initListeners$2$combrightcoveplayerviewBaseVideoView(Event event) {
        long integerProperty;
        if (event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG)) {
            integerProperty = event.getLongProperty(AbstractEvent.SEEK_POSITION_LONG);
        } else {
            integerProperty = event.getIntegerProperty(AbstractEvent.SEEK_POSITION);
        }
        if (integerProperty > -1) {
            this.playheadPosition = NumberUtil.safeLongToInt(integerProperty);
            this.playheadPositionLong = integerProperty;
        }
    }

    /* renamed from: lambda$initListeners$3$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6531lambda$initListeners$3$combrightcoveplayerviewBaseVideoView(Event event) {
        long integerProperty;
        if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG)) {
            integerProperty = event.getLongProperty(AbstractEvent.PLAYHEAD_POSITION_LONG);
        } else {
            integerProperty = event.getIntegerProperty(AbstractEvent.PLAYHEAD_POSITION);
        }
        if (integerProperty > -1) {
            this.playheadPosition = NumberUtil.safeLongToInt(integerProperty);
            this.playheadPositionLong = integerProperty;
        }
    }

    /* renamed from: lambda$initListeners$4$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6532lambda$initListeners$4$combrightcoveplayerviewBaseVideoView(Event event) {
        setCurrentlyPlaying(true);
        prebufferNextVideo();
    }

    /* renamed from: lambda$initListeners$5$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6533lambda$initListeners$5$combrightcoveplayerviewBaseVideoView(Event event) {
        resetMetaData();
    }

    /* renamed from: lambda$initListeners$6$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6534lambda$initListeners$6$combrightcoveplayerviewBaseVideoView(Event event) {
        setCurrentlyPlaying(false);
    }

    /* renamed from: lambda$initListeners$8$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6536lambda$initListeners$8$combrightcoveplayerviewBaseVideoView(Event event) {
        this.currentlyPlaying = false;
        MediaControlsWrapper mediaControlsWrapper = this.mediaControlsWrapper;
        if (mediaControlsWrapper != null) {
            mediaControlsWrapper.hideMediaControls();
            this.eventEmitter.once("progress", new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda2
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event2) {
                    this.f$0.m6535lambda$initListeners$7$combrightcoveplayerviewBaseVideoView(event2);
                }
            });
        }
    }

    /* renamed from: lambda$initListeners$7$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6535lambda$initListeners$7$combrightcoveplayerviewBaseVideoView(Event event) {
        showMediaController();
    }

    /* renamed from: lambda$initListeners$9$com-brightcove-player-view-BaseVideoView, reason: not valid java name */
    /* synthetic */ void m6537lambda$initListeners$9$combrightcoveplayerviewBaseVideoView(Event event) {
        this.currentlyPlaying = true;
    }

    protected void adjustPosterImageViewSize(int i, int i2) {
        ImageView imageView = this.imageView;
        if (imageView != null) {
            ViewGroup.LayoutParams layoutParams = imageView.getLayoutParams();
            if (layoutParams.width == i && layoutParams.height == i2) {
                return;
            }
            layoutParams.width = i;
            layoutParams.height = i2;
            this.imageView.setLayoutParams(layoutParams);
        }
    }

    protected void onPrepared() {
        MediaPlayer.OnPreparedListener onPreparedListener = this.onPreparedListener;
        if (onPreparedListener != null) {
            onPreparedListener.onPrepared(this.videoDisplay.getMediaPlayer());
        }
        if (this.onInfoListener != null) {
            this.videoDisplay.getMediaPlayer().setOnInfoListener(this.onInfoListener);
        }
    }

    public void setOnCompletionListener(MediaPlayer.OnCompletionListener onCompletionListener) {
        this.onCompletionListener = onCompletionListener;
    }

    public void clearOnCompletionListener() {
        this.onCompletionListener = null;
    }

    public void setOnInfoListener(MediaPlayer.OnInfoListener onInfoListener) {
        this.onInfoListener = onInfoListener;
    }

    public void setOnPreparedListener(MediaPlayer.OnPreparedListener onPreparedListener) {
        this.onPreparedListener = onPreparedListener;
    }

    public void clearOnPreparedListener() {
        this.onPreparedListener = null;
    }

    public void setMediaController(BrightcoveMediaController brightcoveMediaController) {
        MediaControlsWrapper mediaControlsWrapper = this.mediaControlsWrapper;
        if (mediaControlsWrapper != null && mediaControlsWrapper.getBrightcoveMediaController() != null && this.mediaControlsWrapper.getBrightcoveMediaController() != brightcoveMediaController) {
            this.mediaControlsWrapper.getBrightcoveMediaController().removeListeners();
        }
        this.mediaControlsWrapper = brightcoveMediaController != null ? new BrightcoveMediaControlsWrapper(brightcoveMediaController) : new NoMediaControlsWrapper();
    }

    public void setMediaController(MediaController mediaController) {
        this.mediaControlsWrapper = mediaController != null ? new LegacyMediaControlsWrapper(mediaController) : new NoMediaControlsWrapper();
    }

    public void toggleMediaControlsVisibility() {
        MediaControlsWrapper mediaControlsWrapper = this.mediaControlsWrapper;
        if (mediaControlsWrapper == null) {
            showMediaController();
        } else {
            mediaControlsWrapper.toggleMediaControlsVisibility();
        }
    }

    protected boolean hasPlayer() {
        return this.videoDisplay.getMediaPlayer() != null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showMediaController() {
        if (this.mediaControlsWrapper == null) {
            setDefaultMediaController();
        }
        this.mediaControlsWrapper.showMediaControls();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDefaultMediaController() {
        setMediaController(new BrightcoveMediaController(this));
    }

    private class LegacyMediaControlsWrapper implements MediaControlsWrapper {
        private MediaController mediaController;
        private boolean showing;

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public BrightcoveMediaController getBrightcoveMediaController() {
            return null;
        }

        public LegacyMediaControlsWrapper(MediaController mediaController) {
            this.mediaController = mediaController;
            attachMediaController();
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public MediaController getMediaController() {
            return this.mediaController;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void hideMediaControls() {
            MediaController mediaController;
            if (!BaseVideoView.this.canShowMediaControls() || (mediaController = this.mediaController) == null) {
                return;
            }
            mediaController.hide();
            this.showing = false;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public boolean isShowing() {
            return this.showing;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void setMediaPlayer(MediaController.MediaPlayerControl mediaPlayerControl) {
            MediaController mediaController = this.mediaController;
            if (mediaController != null) {
                mediaController.setMediaPlayer(mediaPlayerControl);
            }
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void showMediaControls() {
            MediaController mediaController;
            if (!BaseVideoView.this.canShowMediaControls() || (mediaController = this.mediaController) == null) {
                return;
            }
            mediaController.show();
            this.showing = true;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void toggleMediaControlsVisibility() {
            if (this.mediaController == null || !BaseVideoView.this.canShowMediaControls()) {
                return;
            }
            if (this.mediaController.isShowing()) {
                this.mediaController.hide();
            } else {
                this.mediaController.show();
            }
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void updatePausePlayState() {
            MediaController mediaController = this.mediaController;
            if (mediaController != null) {
                mediaController.setMediaPlayer(BaseVideoView.this);
            }
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void attachMediaController() {
            Log.v(BaseVideoView.TAG, "attachMediaController...");
            MediaController mediaController = this.mediaController;
            if (mediaController != null) {
                mediaController.setMediaPlayer(BaseVideoView.this);
                this.mediaController.setAnchorView(BaseVideoView.this.getParent() instanceof View ? (View) BaseVideoView.this.getParent() : BaseVideoView.this);
                if (BaseVideoView.this.hasPlayer()) {
                    this.mediaController.setEnabled(true);
                    BaseVideoView.this.mediaControlsVisibilityManager.setVisibilityState();
                    showMediaControls();
                    if (BaseVideoView.this.playheadPositionLong > 0 || BaseVideoView.this.playheadPosition > 0) {
                        Log.v(BaseVideoView.TAG, "MediaController is quietly jumping to where we left off.");
                    }
                }
            }
        }
    }

    private class BrightcoveMediaControlsWrapper implements MediaControlsWrapper {
        private BrightcoveMediaController mediaController;

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void attachMediaController() {
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public MediaController getMediaController() {
            return null;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void updatePausePlayState() {
        }

        public BrightcoveMediaControlsWrapper(BrightcoveMediaController brightcoveMediaController) {
            this.mediaController = brightcoveMediaController;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public BrightcoveMediaController getBrightcoveMediaController() {
            return this.mediaController;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void hideMediaControls() {
            this.mediaController.hide();
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public boolean isShowing() {
            return this.mediaController.isShowing();
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void setMediaPlayer(MediaController.MediaPlayerControl mediaPlayerControl) {
            throw new UnsupportedOperationException("The legacy media controls wrapper does not support the Brightcove media controller.");
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void showMediaControls() {
            this.mediaController.show();
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void toggleMediaControlsVisibility() {
            if (isShowing()) {
                hideMediaControls();
            } else {
                showMediaControls();
            }
        }
    }

    private class NoMediaControlsWrapper implements MediaControlsWrapper {
        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void attachMediaController() {
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public BrightcoveMediaController getBrightcoveMediaController() {
            return null;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public MediaController getMediaController() {
            return null;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void hideMediaControls() {
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public boolean isShowing() {
            return false;
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void showMediaControls() {
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void toggleMediaControlsVisibility() {
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void updatePausePlayState() {
        }

        public NoMediaControlsWrapper() {
        }

        @Override // com.brightcove.player.view.BaseVideoView.MediaControlsWrapper
        public void setMediaPlayer(MediaController.MediaPlayerControl mediaPlayerControl) {
            throw new UnsupportedOperationException("The no media controls wrapper does not support the Brightcove media controller.");
        }
    }

    public void onControllerHide() {
        Log.i(TAG, "onControllerHide");
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    public boolean isPlaying() {
        return this.currentlyPlaying;
    }

    private void setCurrentlyPlaying(boolean z) {
        this.currentlyPlaying = z;
        MediaControlsWrapper mediaControlsWrapper = this.mediaControlsWrapper;
        if (mediaControlsWrapper != null) {
            mediaControlsWrapper.updatePausePlayState();
        }
        setKeepScreenOn(this.currentlyPlaying);
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    public void start() {
        if (this.hasSetSource) {
            this.hasPendingPlay = false;
            HashMap map = new HashMap();
            map.put("video", getCurrentVideo());
            this.eventEmitter.emit("play", map);
            return;
        }
        if (!this.videos.isEmpty()) {
            this.hasPendingPlay = true;
        } else {
            Log.e(TAG, "No video to play.");
        }
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    public void pause() {
        HashMap map = new HashMap();
        map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(this.playheadPosition));
        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(this.playheadPositionLong));
        map.put("video", getCurrentVideo());
        this.eventEmitter.emit("pause", map);
    }

    public void stopPlayback() {
        HashMap map = new HashMap();
        map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(this.playheadPosition));
        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(this.playheadPositionLong));
        map.put("video", getCurrentVideo());
        this.eventEmitter.emit("stop", map);
    }

    @Override // android.widget.MediaController.MediaPlayerControl
    @Deprecated
    public void seekTo(int i) {
        Log.d(TAG, "Seeking to " + i);
        HashMap map = new HashMap();
        map.put(AbstractEvent.SEEK_POSITION, Integer.valueOf(i));
        map.put(AbstractEvent.SEEK_POSITION_LONG, Integer.valueOf(i));
        map.put("video", getCurrentVideo());
        this.playheadPosition = i;
        this.playheadPositionLong = i;
        this.eventEmitter.emit(EventType.SEEK_TO, map);
    }

    public void seekTo(long j) {
        Log.d(TAG, "Seeking to " + j);
        HashMap map = new HashMap();
        map.put(AbstractEvent.SEEK_POSITION, Long.valueOf(j));
        map.put(AbstractEvent.SEEK_POSITION_LONG, Long.valueOf(j));
        map.put("video", getCurrentVideo());
        this.playheadPosition = NumberUtil.safeLongToInt(j);
        this.playheadPositionLong = j;
        this.eventEmitter.emit(EventType.SEEK_TO, map);
    }

    public Video setVideoPath(String str) throws IndexOutOfBoundsException {
        if (hasNextVideo()) {
            this.eventEmitter.emit(EventType.PREBUFFER_NEXT_VIDEO);
        }
        this.videos.clear();
        this.videoToSourceMap.clear();
        Video videoCreateVideo = Video.createVideo(str);
        add(videoCreateVideo);
        return videoCreateVideo;
    }

    public Video setVideoURI(Uri uri) {
        return setVideoPath(uri.toString());
    }

    public Video setVideoPath(String str, Map<String, String> map) throws IndexOutOfBoundsException {
        if (hasNextVideo()) {
            this.eventEmitter.emit(EventType.PREBUFFER_NEXT_VIDEO);
        }
        this.videos.clear();
        this.videoToSourceMap.clear();
        Video videoCreateVideo = Video.createVideo(str);
        VideoUtil.addCaptions(videoCreateVideo, map);
        add(videoCreateVideo);
        return videoCreateVideo;
    }

    public void add(Video video) throws IndexOutOfBoundsException {
        add(this.videos.size(), video);
    }

    public void add(int i, Video video) throws IndexOutOfBoundsException {
        VideoUtil.checkDolbyAtmosSources(video);
        this.videos.add(i, video);
        emitDidChangeList();
        updateIndex(i, 1);
    }

    private void updateIndex(int i, int i2) {
        int i3 = this.currentIndex;
        if (i3 == -1 || i3 == i) {
            setCurrentIndexPrivate(i);
            return;
        }
        if (i < i3) {
            this.currentIndex = i3 + i2;
        } else if (i3 >= 0 && i3 + 1 == i && this.currentlyPlaying) {
            prebufferNextVideo();
        }
    }

    public void addAll(Collection<Video> collection) throws IndexOutOfBoundsException {
        VideoUtil.checkDolbyAtmosSources(collection);
        addAll(this.videos.size(), collection);
    }

    public void addAll(int i, Collection<Video> collection) throws IndexOutOfBoundsException {
        this.videos.addAll(i, collection);
        emitDidChangeList();
        updateIndex(i, collection.size());
    }

    public Video get(int i) {
        return this.videos.get(i);
    }

    public int getCurrentIndex() {
        return this.currentIndex;
    }

    public Video getCurrentVideo() {
        int i = this.currentIndex;
        if (i < 0 || i >= this.videos.size()) {
            return null;
        }
        return this.videos.get(this.currentIndex);
    }

    public void setCurrentIndex(int i) throws IndexOutOfBoundsException {
        if (i == this.currentIndex) {
            return;
        }
        if (i < 0 || i >= this.videos.size()) {
            throw new IndexOutOfBoundsException();
        }
        setCurrentIndexPrivate(i);
    }

    private void setCurrentIndexPrivate(final int i) {
        if (i == -1) {
            this.hasSetSource = false;
            if (this.currentIndex == -1) {
                return;
            }
        }
        this.hasSetSource = false;
        final int nextId = Event.getNextId();
        this.eventEmitter.once(EventType.WILL_CHANGE_VIDEO, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView.7
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                if (event.getId() == nextId) {
                    BaseVideoView.this.resetMetaData();
                    BaseVideoView.this.currentIndex = i;
                    Video video = (Video) event.properties.get(AbstractEvent.NEXT_VIDEO);
                    if (video != null) {
                        if (BaseVideoView.this.mediaControlsWrapper == null) {
                            BaseVideoView.this.setDefaultMediaController();
                        }
                        EventUtil.emit(BaseVideoView.this.eventEmitter, EventType.SET_VIDEO, video);
                        return;
                    }
                    BaseVideoView.this.eventEmitter.emit(EventType.SET_SOURCE);
                    return;
                }
                if (event.getId() < nextId) {
                    BaseVideoView.this.eventEmitter.once(EventType.WILL_CHANGE_VIDEO, this);
                }
            }
        });
        HashMap map = new HashMap();
        map.put("index", Integer.valueOf(this.currentIndex));
        map.put(AbstractEvent.CURRENT_VIDEO, getCurrentVideo());
        map.put(AbstractEvent.NEXT_VIDEO, (i < 0 || i >= this.videos.size()) ? null : this.videos.get(i));
        map.put("id", Integer.valueOf(nextId));
        this.eventEmitter.emit(EventType.WILL_CHANGE_VIDEO, map);
    }

    public List<Video> getList() {
        return Collections.unmodifiableList(this.videos);
    }

    public void remove(int i) throws IndexOutOfBoundsException {
        this.videoToSourceMap.remove(this.videos.remove(i));
        int i2 = this.currentIndex;
        if (i2 > i) {
            this.currentIndex = i2 - 1;
        } else if (this.videos.isEmpty()) {
            setCurrentIndexPrivate(-1);
        } else {
            int i3 = this.currentIndex;
            if (i3 == i) {
                if (i == this.videos.size()) {
                    setCurrentIndex(i - 1);
                } else if (i < this.videos.size()) {
                    setCurrentIndexPrivate(i);
                }
            } else if (i3 + 1 == i && this.currentlyPlaying) {
                prebufferNextVideo();
            }
        }
        emitDidChangeList();
    }

    public void clear() {
        boolean z = this.videos.size() > 0;
        this.videos.clear();
        this.videoToSourceMap.clear();
        setCurrentIndexPrivate(-1);
        if (z) {
            emitDidChangeList();
        }
    }

    public VideoPlaybackController getPlaybackController() {
        return this.playbackController;
    }

    public DefaultSourceSelectionController getSourceController() {
        return this.sourceController;
    }

    public VideoDisplayComponent getVideoDisplay() {
        return this.videoDisplay;
    }

    public VideoStillDisplayComponent getVideoStillDisplay() {
        return this.videoStillDisplay;
    }

    public Analytics getAnalytics() {
        VideoDisplayComponent videoDisplayComponent = this.videoDisplay;
        if (videoDisplayComponent != null) {
            return videoDisplayComponent.getAnalytics();
        }
        return null;
    }

    private void emitDidChangeList() {
        HashMap map = new HashMap();
        map.put(AbstractEvent.LIST, this.videos);
        this.eventEmitter.emit(EventType.DID_CHANGE_LIST, map);
    }

    private void prebufferNextVideo() {
        if (hasNextVideo()) {
            final Video video = this.videos.get(this.currentIndex + 1);
            Source source = this.videoToSourceMap.get(video);
            if (source != null) {
                EventUtil.emit(this.eventEmitter, EventType.PREBUFFER_NEXT_VIDEO, video, source);
                return;
            }
            HashMap map = new HashMap();
            map.put("video", video);
            this.eventEmitter.request(EventType.SELECT_SOURCE, map, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda3
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event) {
                    this.f$0.m258x5da694a(video, event);
                }
            });
            return;
        }
        this.eventEmitter.emit(EventType.PREBUFFER_NEXT_VIDEO);
    }

    /* renamed from: lambda$prebufferNextVideo$10$com-brightcove-player-view-BaseVideoView */
    /* synthetic */ void m258x5da694a(Video video, Event event) {
        Source source = (Source) event.properties.get("source");
        this.videoToSourceMap.put(video, source);
        EventUtil.emit(this.eventEmitter, EventType.DID_SELECT_SOURCE, video, source);
        EventUtil.emit(this.eventEmitter, EventType.PREBUFFER_NEXT_VIDEO, video, source);
    }

    private boolean hasNextVideo() {
        return this.videos.size() > 1 && this.currentIndex + 1 < this.videos.size();
    }

    public void addSubtitleSource(Uri uri, BrightcoveCaptionFormat brightcoveCaptionFormat) {
        Video currentVideo = getCurrentVideo();
        final Pair<Uri, BrightcoveCaptionFormat> pairCreate = Pair.create(uri, brightcoveCaptionFormat);
        if (currentVideo != null) {
            addSubtitlePair(currentVideo, pairCreate);
        } else {
            this.eventEmitter.once(EventType.WILL_CHANGE_VIDEO, new EventListener() { // from class: com.brightcove.player.view.BaseVideoView$$ExternalSyntheticLambda0
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event) {
                    this.f$0.m257x799744be(pairCreate, event);
                }
            });
        }
    }

    /* renamed from: lambda$addSubtitleSource$11$com-brightcove-player-view-BaseVideoView */
    /* synthetic */ void m257x799744be(Pair pair, Event event) {
        Video video = (Video) event.properties.get(AbstractEvent.NEXT_VIDEO);
        if (video != null) {
            addSubtitlePair(video, pair);
        }
    }

    public void setSubtitleLocale(String str) {
        boolean z;
        List<Pair> list = (List) getCurrentVideo().getProperties().get(Video.Fields.CAPTION_SOURCES);
        if (list != null) {
            for (Pair pair : list) {
                if (!((Uri) pair.first).equals(Uri.EMPTY) && ((BrightcoveCaptionFormat) pair.second).language().equals(str)) {
                    this.brightcoveClosedCaptioningController.setLocaleCode(str);
                    LoadCaptionsService loadCaptionsService = this.brightcoveClosedCaptioningController.getLoadCaptionsService();
                    if (loadCaptionsService != null) {
                        loadCaptionsService.loadCaptions((Uri) pair.first, ((BrightcoveCaptionFormat) pair.second).type());
                    } else {
                        Log.e(TAG, "setSubtitleLocale: LoadCaptionsService is null");
                    }
                    z = true;
                }
            }
            z = false;
        } else {
            z = false;
        }
        if (z) {
            return;
        }
        Log.e(TAG, "setSubtitleLocale: subtitle for locale," + str + ", not found.");
    }

    public BrightcoveClosedCaptioningView getClosedCaptioningView() {
        return this.brightcoveClosedCaptioningView;
    }

    public BrightcoveClosedCaptioningController getClosedCaptioningController() {
        return this.brightcoveClosedCaptioningController;
    }

    public BrightcoveAudioTracksController getAudioTracksController() {
        return this.brightcoveAudioTracksController;
    }

    public void setClosedCaptioningEnabled(boolean z) {
        this.brightcoveClosedCaptioningController.saveClosedCaptioningState(z);
    }

    private void addSubtitlePair(Video video, Pair<Uri, BrightcoveCaptionFormat> pair) {
        List arrayList = (List) video.getProperties().get(Video.Fields.CAPTION_SOURCES);
        if (arrayList == null) {
            arrayList = new ArrayList();
            video.getProperties().put(Video.Fields.CAPTION_SOURCES, arrayList);
        }
        arrayList.add(pair);
    }

    public void addListener(String str, EventListener eventListener) {
        this.listenerTokens.put(str, Integer.valueOf(this.eventEmitter.mo198on(str, eventListener)));
    }

    public void removeListener(String str) {
        this.eventEmitter.off(str, this.listenerTokens.get(str).intValue());
    }

    public void removeListeners() {
        for (String str : this.listenerTokens.keySet()) {
            this.eventEmitter.off(str, this.listenerTokens.get(str).intValue());
        }
        this.listenerTokens.clear();
    }

    protected void setupClosedCaptioningRendering(Video video) {
        Log.v(TAG, "setupClosedCaptioningRendering");
        BrightcoveClosedCaptioningController brightcoveClosedCaptioningController = this.brightcoveClosedCaptioningController;
        if (brightcoveClosedCaptioningController != null) {
            if (brightcoveClosedCaptioningController.checkIfCaptionsExist(video)) {
                setupClosedCaptioningRendering();
            } else {
                disableClosedCaptioningRendering();
            }
        }
    }

    public void setupClosedCaptioningRendering() {
        if (this.brightcoveClosedCaptioningView == null) {
            Log.v(TAG, "Setting up the Closed Captioning View.");
            BrightcoveClosedCaptioningView brightcoveClosedCaptioningView = new BrightcoveClosedCaptioningView(getContext());
            this.brightcoveClosedCaptioningView = brightcoveClosedCaptioningView;
            brightcoveClosedCaptioningView.initialize(this.eventEmitter, this);
            addView(this.brightcoveClosedCaptioningView);
        }
    }

    public void disableClosedCaptioningRendering() {
        if (this.brightcoveClosedCaptioningView != null) {
            Log.v(TAG, "Disabling Closed Captioning View.");
            this.brightcoveClosedCaptioningView.clear();
            removeView(this.brightcoveClosedCaptioningView);
            this.brightcoveClosedCaptioningView = null;
        }
    }

    protected void emitErrorEvent(String str) {
        Log.e(TAG, str);
        HashMap map = new HashMap();
        map.put("errorMessage", str);
        this.eventEmitter.emit("error", map);
    }

    public ImageView getStillView() {
        return this.imageView;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        BrightcoveMediaController brightcoveMediaController = getBrightcoveMediaController();
        boolean z = brightcoveMediaController != null && brightcoveMediaController.dispatchKeyEvent(keyEvent);
        return z ? z : super.dispatchKeyEvent(keyEvent);
    }
}
