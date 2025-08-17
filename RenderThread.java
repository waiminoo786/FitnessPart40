package com.brightcove.player.video360;

import android.content.Context;
import android.graphics.PointF;
import android.graphics.SurfaceTexture;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.Log;
import android.view.Choreographer;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import com.brightcove.player.video360.RotationMonitor;
import com.brightcove.player.view.RenderView;
import java.lang.ref.WeakReference;
import java.util.Locale;

/* loaded from: classes2.dex */
public class RenderThread extends HandlerThread {
    private static final int CAMERA_COUNT = 3;
    private static final float DRAG_FRICTION = 0.1f;
    public static final float FOVY = 70.0f;
    private static final float INITIAL_PITCH_DEGREES = 90.0f;
    private static final float INITIAL_ROLL_DEGREES = 90.0f;
    private static final int MATRIX_SIZE = 16;
    private static final float MAX_LATITUDE = 90.0f;
    private static final float MAX_LATITUDE_LIMIT = 89.0f;
    private static final float MIN_LATITUDE_LIMIT = -89.0f;
    public static final int MSG_FRAME_AVAILABLE = 4;
    public static final int MSG_ON_SCROLL = 6;
    public static final int MSG_SET_POSITION = 7;
    public static final int MSG_SURFACE_AVAILABLE = 1;
    public static final int MSG_SURFACE_CHANGED = 2;
    public static final int MSG_SURFACE_DESTROYED = 3;
    public static final int MSG_VSYNC = 5;
    private static final String RENDER_THREAD_NAME = "360RenderThread";
    private static final String TAG = "RenderThread";
    public static final float Z_FAR = 1000.0f;
    public static final float Z_NEAR = 1.0f;
    private final View.OnAttachStateChangeListener attachStateChangeListener;
    private final float[] camera;
    private final GestureDetector.SimpleOnGestureListener dragListener;
    private final GlRenderTarget eglRenderTarget;
    private boolean frameAvailable;
    private final Choreographer.FrameCallback frameCallback;
    private final GestureDetector gestureDetector;
    private Handler handler;
    private float latitude;
    private float longitude;
    private final float[] modelMatrix;
    private SurfaceTexture.OnFrameAvailableListener onFrameAvailableListener;
    private boolean pendingCameraUpdate;
    private final float[] projectionMatrix;
    private final WeakReference<RenderView> renderViewReference;
    private SphericalSceneRenderer renderer;
    private final RotationMonitor rotationMonitor;
    private final View.OnTouchListener touchListener;
    private int videoDecodeTextureId;
    private SurfaceTexture videoSurfaceTexture;
    private final float[] videoTextureMatrix;
    private final float[] viewMatrix;

    private View getView() {
        Object renderView = getRenderView();
        if (renderView instanceof View) {
            return (View) renderView;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTracking(View view) {
        this.rotationMonitor.startTracking();
        if (view == null) {
            view = getView();
        }
        if (view instanceof View) {
            view.setOnTouchListener(this.touchListener);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopTracking(View view) {
        this.rotationMonitor.stopTracking();
        if (view == null) {
            view = getView();
        }
        if (view instanceof View) {
            view.setOnTouchListener(null);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public RenderThread(RenderView renderView) {
        super(RENDER_THREAD_NAME);
        this.frameCallback = new ChoreographerCallback();
        this.videoTextureMatrix = new float[16];
        this.modelMatrix = new float[16];
        this.viewMatrix = new float[16];
        this.projectionMatrix = new float[16];
        this.camera = new float[3];
        this.videoDecodeTextureId = -1;
        this.longitude = 90.0f;
        GestureDetector.SimpleOnGestureListener simpleOnGestureListener = new GestureDetector.SimpleOnGestureListener() { // from class: com.brightcove.player.video360.RenderThread.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onDown(MotionEvent motionEvent) {
                return true;
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent2, float f, float f2) {
                int iRound = Math.round(f);
                int iRound2 = Math.round(f2);
                Log.v(RenderThread.TAG, String.format(Locale.getDefault(), "Scroll Detected: distanceX[%d] distanceY[%d]", Integer.valueOf(iRound), Integer.valueOf(iRound2)));
                RenderThread.this.moveCameraByPixels(iRound, iRound2);
                return super.onScroll(motionEvent, motionEvent2, f, f2);
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                RenderView renderView2 = RenderThread.this.getRenderView();
                if (renderView2 != null) {
                    Object parent = renderView2.getParent();
                    if (parent instanceof View) {
                        ((View) parent).onTouchEvent(motionEvent);
                    }
                }
                return super.onSingleTapUp(motionEvent);
            }
        };
        this.dragListener = simpleOnGestureListener;
        this.touchListener = new View.OnTouchListener() { // from class: com.brightcove.player.video360.RenderThread.2
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                return RenderThread.this.gestureDetector.onTouchEvent(motionEvent);
            }
        };
        View.OnAttachStateChangeListener onAttachStateChangeListener = new View.OnAttachStateChangeListener() { // from class: com.brightcove.player.video360.RenderThread.3
            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewAttachedToWindow(View view) {
                RenderThread.this.startTracking(view);
            }

            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewDetachedFromWindow(View view) {
                RenderThread.this.stopTracking(view);
            }
        };
        this.attachStateChangeListener = onAttachStateChangeListener;
        this.renderViewReference = new WeakReference<>(renderView);
        this.eglRenderTarget = new GlRenderTarget();
        Context context = renderView.getContext();
        this.gestureDetector = new GestureDetector(context, simpleOnGestureListener);
        RotationMonitor rotationMonitor = new RotationMonitor(context);
        this.rotationMonitor = rotationMonitor;
        rotationMonitor.setListener(new RotationMonitor.Listener() { // from class: com.brightcove.player.video360.RenderThread.4
            @Override // com.brightcove.player.video360.RotationMonitor.Listener
            public void onDetected(int i, float f, float f2, float f3) {
                Log.v(RenderThread.TAG, String.format(Locale.getDefault(), "Initial position: orientation[%d], azimuth[%f] pitch[%f] roll[%f]", Integer.valueOf(i), Float.valueOf(f), Float.valueOf(f2), Float.valueOf(f3)));
                float f4 = f3 < 0.0f ? f3 + 90.0f : 90.0f - f3;
                boolean z = i == 1 || i == 3;
                RenderThread renderThread = RenderThread.this;
                if (z) {
                    f4 = -f4;
                }
                renderThread.setCameraByDegrees(f, f4);
            }

            @Override // com.brightcove.player.video360.RotationMonitor.Listener
            public void onChanged(int i, float f, float f2, float f3, float f4, float f5, float f6) {
                if (Math.sqrt(f5 * f5) < 1.0d) {
                    RenderThread.this.moveCameraByDegrees(f4, f6);
                }
            }
        });
        if (renderView instanceof View) {
            ((View) renderView).addOnAttachStateChangeListener(onAttachStateChangeListener);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RenderView getRenderView() {
        WeakReference<RenderView> weakReference = this.renderViewReference;
        if (weakReference == null) {
            return null;
        }
        return weakReference.get();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moveCameraByPixels(float f, float f2) {
        Message messageObtain = Message.obtain();
        messageObtain.what = 6;
        messageObtain.obj = new PointF((-f) * 0.1f, (-f2) * 0.1f);
        this.handler.sendMessage(messageObtain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCameraByDegrees(float f, float f2) {
        Message messageObtain = Message.obtain();
        messageObtain.what = 7;
        messageObtain.obj = new PointF(90.0f, f2);
        this.handler.sendMessage(messageObtain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moveCameraByDegrees(float f, float f2) {
        Message messageObtain = Message.obtain();
        messageObtain.what = 6;
        messageObtain.obj = new PointF(-f, f2);
        this.handler.sendMessage(messageObtain);
    }

    public boolean isVrMode() {
        SphericalSceneRenderer sphericalSceneRenderer = this.renderer;
        return sphericalSceneRenderer != null && sphericalSceneRenderer.isVrMode();
    }

    public void setVrMode(boolean z) {
        SphericalSceneRenderer sphericalSceneRenderer = this.renderer;
        if (sphericalSceneRenderer != null) {
            sphericalSceneRenderer.setVrMode(z);
        }
    }

    public void notifySurfaceAvailable(Object obj, int i, int i2) {
        Message messageObtain = Message.obtain();
        messageObtain.what = 1;
        messageObtain.obj = obj;
        messageObtain.arg1 = i;
        messageObtain.arg2 = i2;
        this.handler.sendMessage(messageObtain);
    }

    public void notifySurfaceChanged(Surface surface, int i, int i2) {
        Message messageObtain = Message.obtain();
        messageObtain.what = 2;
        messageObtain.obj = surface;
        messageObtain.arg1 = i;
        messageObtain.arg2 = i2;
        this.handler.sendMessage(messageObtain);
    }

    public void notifySurfaceDestroyed() {
        this.handler.sendEmptyMessage(3);
    }

    @Override // java.lang.Thread
    public synchronized void start() {
        super.start();
        startTracking(null);
        this.handler = new Handler(getLooper()) { // from class: com.brightcove.player.video360.RenderThread.5
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                switch (message.what) {
                    case 1:
                        RenderThread.this.onSurfaceAvailable(message.obj, message.arg1, message.arg2);
                        break;
                    case 2:
                        RenderThread.this.onSurfaceChanged(message.obj, message.arg1, message.arg2);
                        break;
                    case 3:
                        RenderThread.this.onSurfaceDestroyed();
                        break;
                    case 4:
                        RenderThread.this.onFrameAvailable();
                        break;
                    case 5:
                        RenderThread.this.onVSync();
                        break;
                    case 6:
                        RenderThread.this.onScroll((PointF) message.obj);
                        break;
                    case 7:
                        RenderThread.this.onSetPosition((PointF) message.obj);
                        break;
                }
            }
        };
    }

    public Surface getVideoDecodeSurface() {
        if (!this.eglRenderTarget.hasValidContext()) {
            throw new IllegalStateException("Cannot get video decode surface without GL context");
        }
        this.videoDecodeTextureId = GlUtil.generateExternalTexture();
        SurfaceTexture surfaceTexture = new SurfaceTexture(this.videoDecodeTextureId);
        this.videoSurfaceTexture = surfaceTexture;
        surfaceTexture.setOnFrameAvailableListener(new SurfaceTexture.OnFrameAvailableListener() { // from class: com.brightcove.player.video360.RenderThread$$ExternalSyntheticLambda0
            @Override // android.graphics.SurfaceTexture.OnFrameAvailableListener
            public final void onFrameAvailable(SurfaceTexture surfaceTexture2) {
                this.f$0.m256xb7e67c20(surfaceTexture2);
            }
        });
        return new Surface(this.videoSurfaceTexture);
    }

    /* renamed from: lambda$getVideoDecodeSurface$0$com-brightcove-player-video360-RenderThread */
    /* synthetic */ void m256xb7e67c20(SurfaceTexture surfaceTexture) {
        this.handler.sendEmptyMessage(4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSurfaceAvailable(Object obj, int i, int i2) {
        SurfaceTexture surfaceTexture;
        Log.d(RENDER_THREAD_NAME, "onSurfaceAvailable w: " + i + " h: " + i2);
        RenderView renderView = getRenderView();
        if (renderView == null || this.eglRenderTarget.hasValidSurface()) {
            return;
        }
        this.eglRenderTarget.createRenderSurface(obj);
        Choreographer.getInstance().postFrameCallback(this.frameCallback);
        GLES20.glViewport(0, 0, i, i2);
        GlUtil.checkGlError("glViewport");
        Matrix.perspectiveM(this.projectionMatrix, 0, 70.0f, i / i2, 1.0f, 1000.0f);
        Matrix.setIdentityM(this.viewMatrix, 0);
        Matrix.setRotateM(this.modelMatrix, 0, 90.0f, 1.0f, 0.0f, 0.0f);
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        this.renderer = new SphericalSceneRenderer(renderView.getContext());
        renderView.setSurface(getVideoDecodeSurface());
        SurfaceTexture.OnFrameAvailableListener onFrameAvailableListener = this.onFrameAvailableListener;
        if (onFrameAvailableListener == null || (surfaceTexture = this.videoSurfaceTexture) == null) {
            return;
        }
        onFrameAvailableListener.onFrameAvailable(surfaceTexture);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSurfaceChanged(Object obj, int i, int i2) {
        Log.d(RENDER_THREAD_NAME, "onSurfaceChanged w: " + i + " h: " + i2);
        GLES20.glViewport(0, 0, i, i2);
        GlUtil.checkGlError("glViewport");
        Matrix.perspectiveM(this.projectionMatrix, 0, 70.0f, i / i2, 1.0f, 1000.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSurfaceDestroyed() {
        stopTracking(null);
        RenderView renderView = getRenderView();
        if (renderView != null) {
            renderView.release();
        }
        int i = this.videoDecodeTextureId;
        if (i != -1) {
            GLES20.glDeleteTextures(1, new int[]{i}, 0);
            this.videoDecodeTextureId = -1;
        }
        SurfaceTexture surfaceTexture = this.videoSurfaceTexture;
        if (surfaceTexture != null) {
            surfaceTexture.release();
            this.videoSurfaceTexture = null;
            this.frameAvailable = false;
        }
        this.pendingCameraUpdate = false;
        this.eglRenderTarget.release();
        SphericalSceneRenderer sphericalSceneRenderer = this.renderer;
        if (sphericalSceneRenderer != null) {
            sphericalSceneRenderer.release();
            this.renderer = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVSync() {
        if (!this.eglRenderTarget.hasValidContext() || this.renderer == null) {
            return;
        }
        Choreographer.getInstance().postFrameCallback(this.frameCallback);
        if (this.eglRenderTarget.hasValidContext()) {
            if (this.frameAvailable || this.pendingCameraUpdate) {
                this.eglRenderTarget.makeCurrent();
                this.videoSurfaceTexture.updateTexImage();
                this.videoSurfaceTexture.getTransformMatrix(this.videoTextureMatrix);
                updateCamera();
                this.renderer.onDrawFrame(this.videoDecodeTextureId, this.videoTextureMatrix, this.modelMatrix, this.viewMatrix, this.projectionMatrix);
                this.eglRenderTarget.swapBuffers();
                if (this.frameAvailable) {
                    this.frameAvailable = false;
                }
                if (this.pendingCameraUpdate) {
                    this.pendingCameraUpdate = false;
                }
            }
        }
    }

    private void updateCamera() {
        this.latitude = Math.max(MIN_LATITUDE_LIMIT, Math.min(MAX_LATITUDE_LIMIT, this.latitude));
        double radians = (float) Math.toRadians(90.0f - r1);
        double radians2 = (float) Math.toRadians(this.longitude);
        this.camera[0] = (float) (Math.sin(radians) * 100.0d * Math.cos(radians2));
        this.camera[1] = (float) (Math.cos(radians) * 100.0d);
        this.camera[2] = (float) (Math.sin(radians) * 100.0d * Math.sin(radians2));
        float[] fArr = this.viewMatrix;
        float[] fArr2 = this.camera;
        Matrix.setLookAtM(fArr, 0, fArr2[0], fArr2[1], fArr2[2], 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onFrameAvailable() {
        this.frameAvailable = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSetPosition(PointF pointF) {
        Log.v(TAG, String.format(Locale.getDefault(), "Setting camera position:azimuth[%f] roll[%f]", Float.valueOf(pointF.x), Float.valueOf(pointF.y)));
        this.longitude = pointF.x;
        this.latitude = pointF.y;
        this.pendingCameraUpdate = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onScroll(PointF pointF) {
        this.longitude += pointF.x;
        this.latitude += pointF.y;
        this.pendingCameraUpdate = true;
    }

    private class ChoreographerCallback implements Choreographer.FrameCallback {
        private ChoreographerCallback() {
        }

        @Override // android.view.Choreographer.FrameCallback
        public void doFrame(long j) {
            RenderThread.this.handler.sendEmptyMessage(5);
        }
    }

    public void setOnFrameAvailableListener(SurfaceTexture.OnFrameAvailableListener onFrameAvailableListener) {
        this.onFrameAvailableListener = onFrameAvailableListener;
    }
}
