package com.brightcove.player.util;

import android.content.Context;
import io.reactivex.Observable;
import io.reactivex.schedulers.Schedulers;
import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.concurrent.Callable;

/* loaded from: classes2.dex */
public class FileUtil {
    private static final String FILE_SCHEME = "file";

    private FileUtil() {
    }

    public static File makeReadWriteDirectory(File file) {
        if (file == null || (!file.isDirectory() && !file.mkdirs())) {
            throw new IllegalArgumentException("Directory path is invalid: " + file);
        }
        if (!file.canRead()) {
            throw new IllegalArgumentException("Directory path is not readable: " + file);
        }
        if (file.canWrite()) {
            return file;
        }
        throw new IllegalArgumentException("Directory path is not writable: " + file);
    }

    public static boolean isFileValid(File file) {
        try {
            makeReadWriteDirectory(file);
            return true;
        } catch (IllegalArgumentException unused) {
            return false;
        }
    }

    public static File getExternalDirectory(Context context, String str, String str2) {
        File externalFilesDir = context.getExternalFilesDir(str);
        return str2 != null ? new File(externalFilesDir, str2) : externalFilesDir;
    }

    public static boolean delete(File file) {
        if (!file.exists()) {
            return true;
        }
        if (file.isDirectory()) {
            for (File file2 : file.listFiles()) {
                delete(file2);
            }
        }
        return file.delete();
    }

    public static String getFileName(String str) {
        String[] strArrSplit;
        String str2 = str.split("\\?")[0];
        if (str2 != null && !str2.isEmpty() && (strArrSplit = str2.split("/")) != null && strArrSplit.length > 0) {
            String str3 = strArrSplit[strArrSplit.length - 1];
            if (str3.contains(".")) {
                return str3;
            }
        }
        return "";
    }

    public static void closeQuietly(Closeable closeable) throws IOException {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException unused) {
            }
        }
    }

    public static void saveInputStream(File file, InputStream inputStream) throws Throwable {
        BufferedOutputStream bufferedOutputStream;
        BufferedOutputStream bufferedOutputStream2 = null;
        try {
            bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(file));
        } catch (Throwable th) {
            th = th;
        }
        try {
            byte[] bArr = new byte[1024];
            while (true) {
                int i = inputStream.read(bArr);
                if (i > 0) {
                    bufferedOutputStream.write(bArr, 0, i);
                    bufferedOutputStream.flush();
                } else {
                    closeQuietly(bufferedOutputStream);
                    return;
                }
            }
        } catch (Throwable th2) {
            th = th2;
            bufferedOutputStream2 = bufferedOutputStream;
            closeQuietly(bufferedOutputStream2);
            throw th;
        }
    }

    public static boolean isFile(String str) {
        return str != null && new File(str).isFile();
    }

    public static boolean isDirectory(String str) {
        return str != null && new File(str).isDirectory();
    }

    public static boolean exists(String str) {
        return str != null && new File(str).exists();
    }

    public static boolean hasFileScheme(URI uri) {
        return uri != null && "file".equals(uri.getScheme());
    }

    public static class StrictMode {
        public static File makeReadWriteDirectory(final File file) {
            return (File) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.util.FileUtil$StrictMode$$ExternalSyntheticLambda2
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return FileUtil.makeReadWriteDirectory(file);
                }
            }).subscribeOn(Schedulers.m5709io()).blockingSingle();
        }

        public static File getExternalDirectory(final Context context, final String str, final String str2) {
            return (File) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.util.FileUtil$StrictMode$$ExternalSyntheticLambda0
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return FileUtil.getExternalDirectory(context, str, str2);
                }
            }).subscribeOn(Schedulers.m5709io()).blockingSingle();
        }

        public static boolean delete(final File file) {
            return ((Boolean) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.util.FileUtil$StrictMode$$ExternalSyntheticLambda3
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return Boolean.valueOf(FileUtil.delete(file));
                }
            }).subscribeOn(Schedulers.m5709io()).blockingSingle()).booleanValue();
        }

        public static boolean isFile(final String str) {
            return ((Boolean) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.util.FileUtil$StrictMode$$ExternalSyntheticLambda4
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return Boolean.valueOf(FileUtil.isFile(str));
                }
            }).subscribeOn(Schedulers.m5709io()).blockingSingle()).booleanValue();
        }

        public static boolean isDirectory(final String str) {
            return ((Boolean) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.util.FileUtil$StrictMode$$ExternalSyntheticLambda1
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return Boolean.valueOf(FileUtil.isDirectory(str));
                }
            }).subscribeOn(Schedulers.m5709io()).blockingSingle()).booleanValue();
        }

        public static boolean exists(final String str) {
            return ((Boolean) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.util.FileUtil$StrictMode$$ExternalSyntheticLambda5
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return Boolean.valueOf(FileUtil.exists(str));
                }
            }).subscribeOn(Schedulers.m5709io()).blockingSingle()).booleanValue();
        }
    }
}
