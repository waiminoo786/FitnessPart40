package com.brightcove.player.video360;

import android.opengl.GLES20;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/* loaded from: classes2.dex */
public class Sphere {
    public static final int FLOAT_SIZE = 4;
    public static final int SHORT_SIZE = 2;
    private ShortBuffer[] mIndices;
    private int[] mNumIndices;
    private int mTotalIndices;
    private FloatBuffer mVertices;

    public int getVerticesStride() {
        return 20;
    }

    public Sphere(int i, float f, float f2, float f3, float f4, int i2) {
        int i3;
        int i4 = i + 1;
        int i5 = i4 * i4;
        if (i5 > 32767) {
            throw new RuntimeException("nSlices " + i + " too big for vertex");
        }
        this.mTotalIndices = i * i * 6;
        float f5 = i;
        float f6 = 3.1415927f / f5;
        float f7 = 6.2831855f / f5;
        this.mVertices = ByteBuffer.allocateDirect(i5 * 5 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mIndices = new ShortBuffer[i2];
        this.mNumIndices = new int[i2];
        int i6 = ((this.mTotalIndices / i2) / 6) * 6;
        int i7 = 0;
        while (true) {
            i3 = i2 - 1;
            if (i7 >= i3) {
                break;
            }
            this.mNumIndices[i7] = i6;
            i7++;
        }
        this.mNumIndices[i3] = this.mTotalIndices - (i6 * i3);
        for (int i8 = 0; i8 < i2; i8++) {
            this.mIndices[i8] = ByteBuffer.allocateDirect(this.mNumIndices[i8] * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        }
        int i9 = i4 * 5;
        float[] fArr = new float[i9];
        int i10 = 0;
        while (i10 < i4) {
            int i11 = 0;
            while (i11 < i4) {
                int i12 = i11 * 5;
                float f8 = i10;
                double d = f6 * f8;
                float[] fArr2 = fArr;
                float fSin = (float) Math.sin(d);
                float f9 = i11;
                float f10 = f6;
                double d2 = f7 * f9;
                int i13 = i4;
                float fSin2 = (float) Math.sin(d2);
                float fCos = (float) Math.cos(d);
                float fCos2 = (float) Math.cos(d2);
                float f11 = fSin * f4;
                fArr2[i12 + 0] = f + (fSin2 * f11);
                fArr2[i12 + 1] = f2 + (f11 * fCos2);
                fArr2[i12 + 2] = f3 + (fCos * f4);
                fArr2[i12 + 3] = f9 / f5;
                fArr2[i12 + 4] = (1.0f - f8) / f5;
                i11++;
                fArr = fArr2;
                f6 = f10;
                f7 = f7;
                i4 = i13;
            }
            float[] fArr3 = fArr;
            this.mVertices.put(fArr3, 0, i9);
            i10++;
            fArr = fArr3;
            f6 = f6;
            i4 = i4;
        }
        int i14 = i4;
        short[] sArr = new short[max(this.mNumIndices)];
        int i15 = 0;
        int i16 = 0;
        for (int i17 = 0; i17 < i; i17++) {
            int i18 = 0;
            while (i18 < i) {
                int i19 = i17 + 1;
                int i20 = i18 + 1;
                int i21 = this.mNumIndices[i15];
                if (i16 >= i21) {
                    this.mIndices[i15].put(sArr, 0, i21);
                    i15++;
                    i16 = 0;
                }
                int i22 = i16 + 1;
                int i23 = i17 * i14;
                short s = (short) (i23 + i18);
                sArr[i16] = s;
                int i24 = i22 + 1;
                int i25 = i19 * i14;
                sArr[i22] = (short) (i18 + i25);
                int i26 = i24 + 1;
                short s2 = (short) (i25 + i20);
                sArr[i24] = s2;
                int i27 = i26 + 1;
                sArr[i26] = s;
                int i28 = i27 + 1;
                sArr[i27] = s2;
                i16 = i28 + 1;
                sArr[i28] = (short) (i23 + i20);
                i18 = i20;
            }
        }
        this.mIndices[i15].put(sArr, 0, this.mNumIndices[i15]);
        this.mVertices.position(0);
        for (int i29 = 0; i29 < i2; i29++) {
            this.mIndices[i29].position(0);
        }
    }

    public FloatBuffer getVertices() {
        return this.mVertices;
    }

    private int max(int[] iArr) {
        int i = iArr[0];
        for (int i2 = 1; i2 < iArr.length; i2++) {
            int i3 = iArr[i2];
            if (i3 > i) {
                i = i3;
            }
        }
        return i;
    }

    public void draw() {
        int i = 0;
        while (true) {
            ShortBuffer[] shortBufferArr = this.mIndices;
            if (i >= shortBufferArr.length) {
                return;
            }
            GLES20.glDrawElements(4, this.mNumIndices[i], 5123, shortBufferArr[i]);
            i++;
        }
    }
}
