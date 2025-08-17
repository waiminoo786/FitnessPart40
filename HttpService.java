package com.brightcove.player.network;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import ch.qos.logback.classic.spi.CallerData;
import com.brightcove.player.util.ErrorUtil;
import com.brightcove.player.util.Objects;
import com.brightcove.player.util.StringUtil;
import com.google.firebase.perf.network.FirebasePerfUrlConnection;
import com.huawei.hms.framework.common.ContainerUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import kotlinx.serialization.json.internal.AbstractJsonLexerKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/* loaded from: classes2.dex */
public class HttpService {
    public static final int DEFAULT_CONNECT_TIMEOUT = 10000;
    public static final int DEFAULT_READ_TIMEOUT = 10000;
    public static final String TAG = "HttpService";
    private int connectTimeout;
    private int readTimeout;

    private enum Method {
        GET,
        POST,
        DELETE
    }

    public HttpService() {
        this.connectTimeout = 10000;
        this.readTimeout = 10000;
    }

    public HttpService(int i, int i2) {
        this.connectTimeout = i;
        this.readTimeout = i2;
    }

    public int getConnectTimeout() {
        return this.connectTimeout;
    }

    public int getReadTimeout() {
        return this.readTimeout;
    }

    public static URI buildURIWithQueryParameters(String str, Map<String, Object> map) throws URISyntaxException, UnsupportedEncodingException {
        if (str == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.BASE_URL_REQUIRED));
        }
        StringBuilder sb = new StringBuilder(str);
        if (map == null || map.size() == 0) {
            return new URI(sb.toString());
        }
        if (str.contains(CallerData.f197NA)) {
            sb.append(ContainerUtils.FIELD_DELIMITER);
        } else {
            sb.append(CallerData.f197NA);
        }
        Iterator<Map.Entry<String, Object>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Object> next = it.next();
            if (next != null && next.getKey() != null && next.getValue() != null) {
                sb.append(URLEncoder.encode(next.getKey(), "UTF-8"));
                sb.append(ContainerUtils.KEY_VALUE_DELIMITER);
                sb.append(URLEncoder.encode(next.getValue().toString(), "UTF-8"));
                if (it.hasNext()) {
                    sb.append(ContainerUtils.FIELD_DELIMITER);
                }
            }
        }
        return new URI(sb.toString());
    }

    public String doGetRequest(URI uri) throws IOException {
        return doGetRequest(uri, new HashMap());
    }

    public HttpResponse runGetRequest(URI uri) throws IOException {
        return runGetRequest(uri, new HashMap());
    }

    public String doGetRequest(URI uri, Map<String, String> map) throws IOException {
        return doRequest(Method.GET, uri, map);
    }

    public HttpResponse runGetRequest(URI uri, Map<String, String> map) throws IOException {
        return runRequest(Method.GET, uri, map);
    }

    public String doPostRequest(URI uri) throws IOException {
        return doPostRequest(uri, new HashMap());
    }

    public HttpResponse runPostRequest(URI uri, Map<String, String> map) throws IOException {
        return runRequest(Method.POST, uri, map);
    }

    public String doPostRequest(URI uri, Map<String, String> map) throws IOException {
        return doRequest(Method.POST, uri, map);
    }

    public String doDeleteRequest(URI uri, Map<String, String> map) throws IOException {
        return doRequest(Method.DELETE, uri, map);
    }

    public HttpResponse runDeleteRequest(URI uri, Map<String, String> map) throws IOException {
        return runRequest(Method.DELETE, uri, map);
    }

    private String doRequest(Method method, URI uri, Map<String, String> map) throws IOException {
        return doRequest(method, uri, map, null);
    }

    private HttpResponse runRequest(Method method, URI uri, Map<String, String> map) throws IOException {
        return runRequest(method, uri, map, null);
    }

    private String doRequest(Method method, URI uri, Map<String, String> map, String str) throws IOException {
        return runRequest(method, uri, map, str).getResponseBody();
    }

    private HttpResponse runRequest(Method method, URI uri, Map<String, String> map, String str) throws Throwable {
        String str2;
        StringBuilder sb;
        Objects.requireNonNull(uri, ErrorUtil.getMessage(ErrorUtil.URI_REQUIRED));
        Objects.requireNonNull(map, ErrorUtil.getMessage(ErrorUtil.HEADERS_REQUIRED));
        Objects.requireNonNull(method, "Method cannot be null");
        HttpResponse httpResponse = new HttpResponse();
        URL url = uri.toURL();
        Log.d(TAG, "issuing " + method + " request: " + url.toString() + ", headers: " + map);
        URLConnection uRLConnection = null;
        try {
            try {
                URLConnection uRLConnection2 = (URLConnection) FirebasePerfUrlConnection.instrument(url.openConnection());
                try {
                    uRLConnection2.setConnectTimeout(this.connectTimeout);
                    uRLConnection2.setReadTimeout(this.readTimeout);
                    if (uRLConnection2 instanceof HttpURLConnection) {
                        HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnection2;
                        httpURLConnection.setConnectTimeout(this.connectTimeout);
                        httpURLConnection.setReadTimeout(this.readTimeout);
                        httpURLConnection.setRequestMethod(method.toString());
                        for (Map.Entry<String, String> entry : map.entrySet()) {
                            if (!StringUtil.isEmpty(entry.getKey()) && !StringUtil.isEmpty(entry.getValue())) {
                                httpURLConnection.setRequestProperty(entry.getKey(), entry.getValue());
                            }
                        }
                        if (!StringUtil.isEmpty(str)) {
                            httpURLConnection.setDoOutput(true);
                            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(httpURLConnection.getOutputStream());
                            outputStreamWriter.write(str, 0, str.length());
                            outputStreamWriter.flush();
                            outputStreamWriter.close();
                        }
                        String strInputStreamToString = inputStreamToString(httpURLConnection.getInputStream());
                        httpResponse.setResponseCode(httpURLConnection.getResponseCode());
                        httpResponse.setResponseBody(strInputStreamToString);
                        String str3 = TAG;
                        Log.d(str3, "response: " + strInputStreamToString);
                        Log.d(str3, "code: " + httpURLConnection.getResponseCode());
                        Log.d(str3, "message: " + httpURLConnection.getResponseMessage());
                    }
                    if (uRLConnection2 instanceof HttpURLConnection) {
                        ((HttpURLConnection) uRLConnection2).disconnect();
                    }
                    str2 = TAG;
                    sb = new StringBuilder("URLConnection nulled - count: ");
                } catch (IOException | ArrayIndexOutOfBoundsException e) {
                    e = e;
                    uRLConnection = uRLConnection2;
                    e.printStackTrace();
                    if (uRLConnection instanceof HttpURLConnection) {
                        HttpURLConnection httpURLConnection2 = (HttpURLConnection) uRLConnection;
                        InputStream errorStream = httpURLConnection2.getErrorStream();
                        if (errorStream != null) {
                            String strInputStreamToString2 = inputStreamToString(errorStream);
                            httpResponse.setResponseCode(httpURLConnection2.getResponseCode());
                            httpResponse.setResponseBody(strInputStreamToString2);
                        }
                        if (uRLConnection instanceof HttpURLConnection) {
                            ((HttpURLConnection) uRLConnection).disconnect();
                        }
                        str2 = TAG;
                        sb = new StringBuilder("URLConnection nulled - count: ");
                        Log.d(str2, sb.append(-1).toString());
                        return httpResponse;
                    }
                    if (e instanceof ArrayIndexOutOfBoundsException) {
                        throw new IOException(e);
                    }
                    throw e;
                } catch (Throwable th) {
                    th = th;
                    uRLConnection = uRLConnection2;
                    if (uRLConnection instanceof HttpURLConnection) {
                        ((HttpURLConnection) uRLConnection).disconnect();
                    }
                    Log.d(TAG, "URLConnection nulled - count: -1");
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (IOException | ArrayIndexOutOfBoundsException e2) {
            e = e2;
        }
        Log.d(str2, sb.append(-1).toString());
        return httpResponse;
    }

    public Bitmap doImageGetRequest(URI uri) throws Throwable {
        URLConnection uRLConnection;
        if (uri == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.URI_REQUIRED));
        }
        URL url = uri.toURL();
        String str = TAG;
        Log.d(str, "issuing GET request: " + url.toString());
        URLConnection uRLConnection2 = null;
        try {
            uRLConnection = (URLConnection) FirebasePerfUrlConnection.instrument(url.openConnection());
        } catch (Throwable th) {
            th = th;
        }
        try {
            uRLConnection.setConnectTimeout(this.connectTimeout);
            uRLConnection.setReadTimeout(this.readTimeout);
            Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(uRLConnection.getInputStream());
            if (uRLConnection != null && (uRLConnection instanceof HttpURLConnection)) {
                ((HttpURLConnection) uRLConnection).disconnect();
            }
            Log.v(str, "doImageGetRequest: total memory = " + Runtime.getRuntime().totalMemory());
            return bitmapDecodeStream;
        } catch (Throwable th2) {
            th = th2;
            uRLConnection2 = uRLConnection;
            if (uRLConnection2 != null && (uRLConnection2 instanceof HttpURLConnection)) {
                ((HttpURLConnection) uRLConnection2).disconnect();
            }
            throw th;
        }
    }

    public Bitmap doImageGetRequest(URI uri, int i, int i2) throws IOException {
        if (uri == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.URI_REQUIRED));
        }
        return decodeSampledBitmap(uri.toURL(), i, i2);
    }

    private static int calculateInSampleSize(BitmapFactory.Options options, int i, int i2) {
        int i3 = options.outHeight;
        int i4 = options.outWidth;
        String str = TAG;
        Log.v(str, "calculateInSampleSize: height = " + i3 + ", width = " + i4 + ", maxWidth = " + i + ", maxHeight = " + i2);
        int i5 = i4 * i2;
        int i6 = i * i3;
        if (i5 > i6) {
            i2 = i6 / i4;
        } else if (i5 < i6) {
            i = i5 / i3;
        }
        Log.v(str, "calculateInSampleSize: maxWidth = " + i + ", maxHeight = " + i2);
        int i7 = 1;
        if (i3 > i2 || i4 > i) {
            int i8 = i3 / 2;
            int i9 = i4 / 2;
            while (i8 / i7 > i2 && i9 / i7 > i) {
                i7 *= 2;
            }
        }
        return i7;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v2, types: [java.net.URLConnection] */
    /* JADX WARN: Type inference failed for: r2v3 */
    /* JADX WARN: Type inference failed for: r2v5 */
    private Bitmap decodeSampledBitmap(URL url, int i, int i2) throws Throwable {
        ?? r2;
        URLConnection uRLConnection;
        BitmapFactory.Options options = new BitmapFactory.Options();
        HttpURLConnection httpURLConnection = null;
        try {
            r2 = (URLConnection) FirebasePerfUrlConnection.instrument(url.openConnection());
        } catch (Throwable th) {
            th = th;
        }
        try {
            r2.setConnectTimeout(this.connectTimeout);
            r2.setReadTimeout(this.readTimeout);
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(r2.getInputStream(), null, options);
            options.inSampleSize = calculateInSampleSize(options, i, i2);
            if (r2 != 0 && (r2 instanceof HttpURLConnection)) {
                ((HttpURLConnection) r2).disconnect();
            }
            String str = TAG;
            Log.v(str, "decodeSampledBitmap: total memory = " + Runtime.getRuntime().totalMemory());
            try {
                uRLConnection = (URLConnection) FirebasePerfUrlConnection.instrument(url.openConnection());
            } catch (Throwable th2) {
                th = th2;
            }
            try {
                uRLConnection.setConnectTimeout(this.connectTimeout);
                uRLConnection.setReadTimeout(this.readTimeout);
                options.inJustDecodeBounds = false;
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(uRLConnection.getInputStream(), null, options);
                if (uRLConnection != null && (uRLConnection instanceof HttpURLConnection)) {
                    ((HttpURLConnection) uRLConnection).disconnect();
                }
                Log.v(str, "decodeSampledBitmap: total memory = " + Runtime.getRuntime().totalMemory());
                return bitmapDecodeStream;
            } catch (Throwable th3) {
                th = th3;
                r2 = uRLConnection;
                if (r2 != 0 && (r2 instanceof HttpURLConnection)) {
                    ((HttpURLConnection) r2).disconnect();
                }
                throw th;
            }
        } catch (Throwable th4) {
            th = th4;
            httpURLConnection = r2;
            if (httpURLConnection != null && (httpURLConnection instanceof HttpURLConnection)) {
                httpURLConnection.disconnect();
            }
            throw th;
        }
    }

    public JSONObject doJSONGetRequest(URI uri) throws JSONException, IOException {
        return doJSONGetRequest(uri, new HashMap());
    }

    public JSONObject doJSONGetRequest(URI uri, Map<String, String> map) throws JSONException, IOException {
        return doJSONRequest(Method.GET, uri, map, null);
    }

    public JSONObject doJSONPostRequest(URI uri) throws JSONException, IOException {
        return doJSONPostRequest(uri, new HashMap());
    }

    public JSONObject doJSONPostRequest(URI uri, Map<String, String> map) throws JSONException, IOException {
        return doJSONRequest(Method.POST, uri, map, null);
    }

    public JSONObject doJSONPostRequest(URI uri, Map<String, String> map, String str) throws JSONException, IOException {
        return doJSONRequest(Method.POST, uri, map, str);
    }

    private JSONObject doJSONRequest(Method method, URI uri, Map<String, String> map, String str) throws JSONException, IOException {
        String strDoRequest = doRequest(method, uri, map, str);
        if (StringUtil.isEmpty(strDoRequest) || strDoRequest.equals(AbstractJsonLexerKt.NULL)) {
            return null;
        }
        String strTrim = strDoRequest.trim();
        String str2 = TAG;
        if (Log.isLoggable(str2, 3)) {
            Log.d(str2, "JSON response:\n" + strTrim);
        }
        if (strTrim.startsWith("[") && strTrim.endsWith("]")) {
            strTrim = strTrim.substring(1, strTrim.length() - 1);
        }
        return parseToJSONObject(strTrim);
    }

    public HttpResponse runJSONGetRequest(URI uri) throws JSONException, IOException {
        return runJSONGetRequest(uri, new HashMap());
    }

    public HttpResponse runJSONGetRequest(URI uri, Map<String, String> map) throws JSONException, IOException {
        return runJSONRequest(Method.GET, uri, map, null);
    }

    public HttpResponse runJSONPostRequest(URI uri) throws JSONException, IOException {
        return runJSONPostRequest(uri, new HashMap());
    }

    public HttpResponse runJSONPostRequest(URI uri, Map<String, String> map) throws JSONException, IOException {
        return runJSONRequest(Method.POST, uri, map, null);
    }

    public HttpResponse runJSONPostRequest(URI uri, Map<String, String> map, String str) throws JSONException, IOException {
        return runJSONRequest(Method.POST, uri, map, str);
    }

    private HttpResponse runJSONRequest(Method method, URI uri, Map<String, String> map, String str) throws Throwable {
        HttpResponse httpResponseRunRequest = runRequest(method, uri, map, str);
        if (httpResponseRunRequest.getResponseBody().equals(AbstractJsonLexerKt.NULL)) {
            return null;
        }
        httpResponseRunRequest.setResponseBody(httpResponseRunRequest.getResponseBody().trim());
        String str2 = TAG;
        if (Log.isLoggable(str2, 3)) {
            Log.d(str2, "JSON response:\n" + httpResponseRunRequest.getResponseBody());
        }
        if (httpResponseRunRequest.getResponseBody().startsWith("[") && httpResponseRunRequest.getResponseBody().endsWith("]")) {
            httpResponseRunRequest.setResponseBody(httpResponseRunRequest.getResponseBody().substring(1, httpResponseRunRequest.getResponseBody().length() - 1));
        }
        JSONObject toJSONObject = parseToJSONObject(httpResponseRunRequest.getResponseBody());
        if (toJSONObject.length() == 0) {
            httpResponseRunRequest.setResponseBody("");
        } else {
            httpResponseRunRequest.setResponseBodyJSON(toJSONObject);
        }
        return httpResponseRunRequest;
    }

    public static String inputStreamToString(InputStream inputStream) throws IOException {
        return readerToString(new InputStreamReader(inputStream));
    }

    public static String readerToString(Reader reader) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader bufferedReader = new BufferedReader(reader);
        while (true) {
            try {
                String line = bufferedReader.readLine();
                if (line != null) {
                    sb.append(line);
                } else {
                    bufferedReader.close();
                    return sb.toString();
                }
            } catch (Throwable th) {
                bufferedReader.close();
                throw th;
            }
        }
    }

    public static JSONObject parseToJSONObject(String str) throws JSONException {
        if (str == null || str.trim().isEmpty()) {
            return new JSONObject();
        }
        Object objNextValue = new JSONTokener(str).nextValue();
        if (objNextValue instanceof JSONObject) {
            return (JSONObject) objNextValue;
        }
        if (objNextValue instanceof JSONArray) {
            throw new JSONException(ErrorUtil.getMessage(ErrorUtil.JSON_ARRAY));
        }
        throw new JSONException(String.format(Locale.getDefault(), ErrorUtil.getMessage(ErrorUtil.UNEXPECTED_TYPE), objNextValue.getClass().getName()));
    }
}
