package com.brightcove.player.video360;

import android.opengl.EGL14;
import android.opengl.GLUtils;

/* loaded from: classes2.dex */
public class OpenGLException extends RuntimeException {
    public final int errorCode;
    public final String errorDescription;

    public OpenGLException(String str) {
        this(str, EGL14.eglGetError());
    }

    public OpenGLException(String str, int i) {
        super(str);
        this.errorCode = i;
        this.errorDescription = GLUtils.getEGLErrorString(i);
    }
}
