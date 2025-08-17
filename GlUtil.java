package com.brightcove.player.video360;

import android.content.Context;
import android.opengl.GLES20;
import android.util.Log;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/* loaded from: classes2.dex */
public class GlUtil {
    private static final String TAG = "GlUtil";
    private static final int TEXTURE_BUFFER_SIZE = 1;

    private GlUtil() {
    }

    public static int generateExternalTexture() {
        int i;
        int[] iArr = new int[1];
        try {
            GLES20.glGenTextures(1, iArr, 0);
            i = iArr[0];
        } catch (RuntimeException e) {
            e = e;
            i = -1;
        }
        try {
            GLES20.glActiveTexture(33984);
            GLES20.glBindTexture(36197, i);
            GLES20.glTexParameterf(36197, 10241, 9729.0f);
            GLES20.glTexParameterf(36197, 10240, 9729.0f);
            GLES20.glTexParameteri(36197, 10242, 33071);
            GLES20.glTexParameteri(36197, 10243, 33071);
            return i;
        } catch (RuntimeException e2) {
            e = e2;
            Log.e(TAG, e.toString(), e);
            if (i != -1) {
                GLES20.glDeleteTextures(1, iArr, 0);
            }
            return -1;
        }
    }

    public static void checkGlError(String str) {
        int iGlGetError = GLES20.glGetError();
        if (iGlGetError != 0) {
            throw new OpenGLException(str, iGlGetError);
        }
    }

    public static String readRawTextFile(Context context, int i) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(context.getResources().openRawResource(i)));
        StringBuilder sb = new StringBuilder();
        while (true) {
            try {
                String line = bufferedReader.readLine();
                if (line != null) {
                    sb.append(line).append('\n');
                } else {
                    return sb.toString();
                }
            } catch (IOException unused) {
                return null;
            }
        }
    }
}
