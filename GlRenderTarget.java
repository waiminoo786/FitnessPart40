package com.brightcove.player.video360;

import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;

/* loaded from: classes2.dex */
public class GlRenderTarget {
    private static final int COLOR_SIZE_IN_BIT = 8;
    private static final String TAG = "GlRenderTarget";
    private static final int VERSION_BUFFER_SIZE = 2;
    private EGLConfig config;
    private EGLDisplay display = EGL14.EGL_NO_DISPLAY;
    private EGLSurface surface = EGL14.EGL_NO_SURFACE;
    private EGLContext eglContext = EGL14.EGL_NO_CONTEXT;

    public GlRenderTarget() {
        initialize();
    }

    public boolean hasValidContext() {
        EGLContext eGLContext = this.eglContext;
        return (eGLContext == null || eGLContext == EGL14.EGL_NO_CONTEXT) ? false : true;
    }

    public boolean hasValidSurface() {
        EGLSurface eGLSurface = this.surface;
        return (eGLSurface == null || eGLSurface == EGL14.EGL_NO_SURFACE) ? false : true;
    }

    public void initialize() {
        EGLDisplay eGLDisplayEglGetDisplay = EGL14.eglGetDisplay(0);
        this.display = eGLDisplayEglGetDisplay;
        if (eGLDisplayEglGetDisplay == EGL14.EGL_NO_DISPLAY) {
            throw new OpenGLException("Failed to get Open GL Display!");
        }
        int[] iArr = new int[2];
        if (!EGL14.eglInitialize(this.display, iArr, 0, iArr, 1)) {
            throw new OpenGLException("Failed to initialize Open GL Display!");
        }
        EGLConfig[] eGLConfigArr = new EGLConfig[1];
        int[] iArr2 = new int[1];
        if (!EGL14.eglChooseConfig(this.display, new int[]{12324, 8, 12323, 8, 12322, 8, 12321, 8, 12352, 4, 12344}, 0, eGLConfigArr, 0, 1, iArr2, 0)) {
            throw new OpenGLException("Failed to choose Open GL configuration");
        }
        if (iArr2[0] <= 0) {
            throw new OpenGLException("No EGL config found for attribute list");
        }
        EGLConfig eGLConfig = eGLConfigArr[0];
        this.config = eGLConfig;
        EGLContext eGLContextEglCreateContext = EGL14.eglCreateContext(this.display, eGLConfig, EGL14.EGL_NO_CONTEXT, new int[]{12440, 2, 12344}, 0);
        this.eglContext = eGLContextEglCreateContext;
        if (eGLContextEglCreateContext == null) {
            throw new OpenGLException("Failed to create Open GL context");
        }
    }

    public void release() {
        EGL14.eglDestroySurface(this.display, this.surface);
        EGL14.eglDestroyContext(this.display, this.eglContext);
        this.display = EGL14.EGL_NO_DISPLAY;
        this.surface = EGL14.EGL_NO_SURFACE;
        this.eglContext = EGL14.EGL_NO_CONTEXT;
    }

    public void createRenderSurface(Object obj) {
        if (!hasValidContext()) {
            initialize();
        }
        this.surface = EGL14.eglCreateWindowSurface(this.display, this.config, obj, new int[]{12344}, 0);
        GlUtil.checkGlError("Failed to create Open GL surface");
        EGLSurface eGLSurface = this.surface;
        if (eGLSurface == null || eGLSurface == EGL14.EGL_NO_SURFACE) {
            return;
        }
        makeCurrent();
    }

    public void swapBuffers() {
        if (EGL14.eglSwapBuffers(this.display, this.surface)) {
            return;
        }
        GlUtil.checkGlError("Failed to swap Open GL buffers");
    }

    public void makeCurrent() {
        EGLDisplay eGLDisplay = this.display;
        EGLSurface eGLSurface = this.surface;
        if (EGL14.eglMakeCurrent(eGLDisplay, eGLSurface, eGLSurface, this.eglContext)) {
            return;
        }
        GlUtil.checkGlError("Failed to make surface current");
    }
}
