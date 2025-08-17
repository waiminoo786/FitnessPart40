package com.brightcove.player.util;

import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import com.brightcove.player.captioning.BrightcoveCaptionFormat;
import com.brightcove.player.edge.EdgeTask;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.SourceAwareMetadataObject;
import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.Video;
import com.brightcove.player.model.VideoFields;
import com.google.android.exoplayer2.source.rtsp.SessionDescription;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.internal.LinkedTreeMap;
import com.google.gson.reflect.TypeToken;
import com.huawei.location.lite.common.log.logwrite.LogWriteConstants;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URISyntaxException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import org.apache.commons.lang3.CharUtils;

/* loaded from: classes2.dex */
public final class Convert {
    private static final char[] HEX_LOOKUP = "0123456789ABCDEF".toCharArray();
    private static final String TAG = "Convert";

    private Convert() {
    }

    public static String toString(Object obj, String str) {
        if (obj == null) {
            return str;
        }
        if (obj instanceof String) {
            return (String) obj;
        }
        try {
            return obj.toString();
        } catch (Throwable unused) {
            return str;
        }
    }

    public static String toString(Object obj) {
        return toString(obj, "");
    }

    public static boolean toBoolean(Object obj) {
        boolean z = obj != null;
        if (!z) {
            return z;
        }
        if (obj instanceof Boolean) {
            return ((Boolean) obj).booleanValue();
        }
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue() != 0.0d;
        }
        return Boolean.parseBoolean(toString(obj, "false"));
    }

    public static long toLong(Object obj, long j) {
        if (obj == null) {
            return j;
        }
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        try {
            return Long.parseLong(toString(obj, String.valueOf(j)));
        } catch (NumberFormatException unused) {
            return j;
        }
    }

    public static long toLong(Object obj) {
        return toLong(obj, 0L);
    }

    public static int toInt(Object obj, int i) {
        if (obj == null) {
            return i;
        }
        if (obj instanceof Number) {
            return ((Number) obj).intValue();
        }
        try {
            return Integer.parseInt(toString(obj, String.valueOf(i)));
        } catch (NumberFormatException unused) {
            return i;
        }
    }

    public static int toInt(Object obj) {
        return toInt(obj, 0);
    }

    public static <T> Set<T> toSet(T[] tArr) {
        HashSet hashSet = new HashSet();
        if (tArr != null) {
            hashSet.addAll(Arrays.asList(tArr));
        }
        return hashSet;
    }

    public static <T> List<T> toList(Set<T> set) {
        ArrayList arrayList = new ArrayList();
        if (set != null) {
            arrayList.addAll(set);
        }
        return arrayList;
    }

    public static <T> Set<T> toSet(Collection<T> collection) {
        HashSet hashSet = new HashSet();
        if (collection != null) {
            hashSet.addAll(collection);
        }
        return hashSet;
    }

    public static long[] toPrimitiveLongArray(Collection<? extends Number> collection) {
        int i = 0;
        if (collection == null) {
            return new long[0];
        }
        long[] jArr = new long[collection.size()];
        for (Number number : collection) {
            if (number != null) {
                jArr[i] = number.longValue();
                i++;
            }
        }
        return jArr;
    }

    public static Long[] toLongArray(Collection<? extends Number> collection) {
        int i = 0;
        if (collection == null) {
            return new Long[0];
        }
        Long[] lArr = new Long[collection.size()];
        Iterator<? extends Number> it = collection.iterator();
        while (it.hasNext()) {
            lArr[i] = Long.valueOf(it.next().longValue());
            i++;
        }
        return lArr;
    }

    public static Long[] toLongArray(long[] jArr) {
        int i = 0;
        if (jArr == null) {
            return new Long[0];
        }
        Long[] lArr = new Long[jArr.length];
        int length = jArr.length;
        int i2 = 0;
        while (i < length) {
            lArr[i2] = Long.valueOf(jArr[i]);
            i++;
            i2++;
        }
        return lArr;
    }

    public static URI toURI(Object obj) {
        if (obj instanceof URI) {
            return (URI) obj;
        }
        if (obj == null) {
            return null;
        }
        return URI.create(toString(obj));
    }

    public static String toHexString(byte[] bArr) {
        if (bArr == null || bArr.length == 0) {
            return "";
        }
        char[] cArr = new char[bArr.length * 2];
        int i = 0;
        for (byte b : bArr) {
            int i2 = b & 255;
            int i3 = i + 1;
            char[] cArr2 = HEX_LOOKUP;
            cArr[i] = cArr2[i2 >>> 4];
            i = i3 + 1;
            cArr[i3] = cArr2[i2 & 15];
        }
        return new String(cArr);
    }

    public static class Lazy {
        static Type STRING_OBJECT_MAP_TYPE = new TypeToken<Map<String, Object>>() { // from class: com.brightcove.player.util.Convert.Lazy.1
        }.getType();
        static Type BRIGHTCOVE_CAPTION_MAP_TYPE = new TypeToken<Pair<Uri, BrightcoveCaptionFormat>>() { // from class: com.brightcove.player.util.Convert.Lazy.2
        }.getType();
        static Type SOURCE_COLLECTION_MAP_TYPE = new TypeToken<LinkedHashMap<DeliveryType, SourceCollection>>() { // from class: com.brightcove.player.util.Convert.Lazy.3
        }.getType();
        static Type SOURCES_HASH_TYPE = new TypeToken<HashSet<URI>>() { // from class: com.brightcove.player.util.Convert.Lazy.4
        }.getType();
        public static final Gson UTC_GSON = new GsonBuilder().enableComplexMapKeySerialization().registerTypeHierarchyAdapter(Uri.class, new UriAdapter()).registerTypeAdapter(Video.class, new VideoAdapter()).registerTypeAdapter(Date.class, new UtcDateAdapter()).registerTypeAdapter(Source.class, new SourceAdapter()).registerTypeAdapter(SourceCollection.class, new SourceCollectionAdapter()).create();
        private static final Gson PROPERTIES_GSON = new GsonBuilder().enableComplexMapKeySerialization().registerTypeAdapter(URI.class, new JavaUriAdapter()).registerTypeAdapter(Uri.class, new UriAdapter()).registerTypeAdapter(BRIGHTCOVE_CAPTION_MAP_TYPE, new CaptionSourcesAdapter()).registerTypeAdapter(BrightcoveCaptionFormat.class, new BrightcoveCaptionFormatAdapter()).registerTypeAdapter(STRING_OBJECT_MAP_TYPE, new PropertiesMapAdapter()).create();

        private static class VideoAdapter implements JsonDeserializer<Video> {
            private VideoAdapter() {
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.google.gson.JsonDeserializer
            @Video.CanSetDownloadIdentifier
            @Video.CanSetLicenseKeySetId
            @Video.CanSetLicenseExpiryDate
            public Video deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException, SecurityException {
                JsonObject asJsonObject = jsonElement.getAsJsonObject();
                Map map = (Map) Lazy.PROPERTIES_GSON.fromJson(asJsonObject.get("properties"), Lazy.STRING_OBJECT_MAP_TYPE);
                Map map2 = (Map) jsonDeserializationContext.deserialize(asJsonObject.get("sourceCollectionMap"), Lazy.SOURCE_COLLECTION_MAP_TYPE);
                Video video = new Video(map, new HashSet(map2.values()), (List) jsonDeserializationContext.deserialize(asJsonObject.get(VideoFields.CUE_POINTS), ArrayList.class));
                Date date = (Date) jsonDeserializationContext.deserialize(asJsonObject.get("licenseExpiryDate"), Date.class);
                byte[] bArr = (byte[]) jsonDeserializationContext.deserialize(asJsonObject.get("licenseKeySetId"), byte[].class);
                UUID uuid = (UUID) jsonDeserializationContext.deserialize(asJsonObject.get("downloadId"), UUID.class);
                video.setLicenseExpiryDate(date);
                video.setOfflinePlaybackLicenseKey(bArr);
                video.setDownloadId(uuid);
                return video;
            }
        }

        private static class SourceAdapter implements JsonDeserializer<Source> {
            private SourceAdapter() {
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.google.gson.JsonDeserializer
            public Source deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                JsonObject asJsonObject = jsonElement.getAsJsonObject().get("properties").getAsJsonObject();
                HashMap map = new HashMap();
                for (Map.Entry<String, JsonElement> entry : asJsonObject.entrySet()) {
                    String key = entry.getKey();
                    if (key.equals(SourceAwareMetadataObject.Fields.DELIVERY_TYPE)) {
                        map.put(entry.getKey(), DeliveryType.getDeliveryTypeByName(entry.getValue().getAsString()));
                    } else if (key.equals(Source.Fields.KEY_SYSTEMS)) {
                        map.put(key, (Map) jsonDeserializationContext.deserialize(entry.getValue(), HashMap.class));
                    } else {
                        try {
                            JsonElement value = entry.getValue();
                            if (!value.isJsonObject() && !value.isJsonArray()) {
                                map.put(entry.getKey(), entry.getValue().getAsString());
                            }
                        } catch (ClassCastException e) {
                            Log.w(Convert.TAG, "Deserialized value is not a String.", e);
                        } catch (IllegalStateException e2) {
                            Log.w(Convert.TAG, "Deserialized value is an Array instead of a String.", e2);
                        }
                    }
                }
                return new Source(map);
            }
        }

        private static class SourceCollectionAdapter implements JsonDeserializer<SourceCollection> {
            private SourceCollectionAdapter() {
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.google.gson.JsonDeserializer
            public SourceCollection deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                HashSet hashSet;
                HashMap map = new HashMap();
                if (jsonElement.isJsonObject()) {
                    hashSet = new HashSet(Arrays.asList((Source[]) jsonDeserializationContext.deserialize(jsonElement.getAsJsonObject().get("sources"), Source[].class)));
                    for (Map.Entry<String, JsonElement> entry : jsonElement.getAsJsonObject().get("properties").getAsJsonObject().entrySet()) {
                        if (entry.getKey().equals(SourceAwareMetadataObject.Fields.DELIVERY_TYPE)) {
                            map.put(entry.getKey(), DeliveryType.getDeliveryTypeByName(entry.getValue().getAsString()));
                        } else {
                            try {
                                map.put(entry.getKey(), entry.getValue().getAsString());
                            } catch (ClassCastException e) {
                                Log.w(Convert.TAG, "Deserialized value is not a String.", e);
                            } catch (IllegalStateException e2) {
                                Log.w(Convert.TAG, "Deserialized value is an Array instead of a String.", e2);
                            }
                        }
                    }
                } else {
                    hashSet = null;
                }
                if (hashSet != null) {
                    return new SourceCollection(map, hashSet);
                }
                return new SourceCollection(map);
            }
        }

        private static class BrightcoveCaptionFormatAdapter implements JsonDeserializer<BrightcoveCaptionFormat> {
            private BrightcoveCaptionFormatAdapter() {
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.google.gson.JsonDeserializer
            public BrightcoveCaptionFormat deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                if (!jsonElement.isJsonObject()) {
                    return null;
                }
                JsonObject asJsonObject = jsonElement.getAsJsonObject();
                String asString = asJsonObject.get("language").getAsString();
                String asString2 = asJsonObject.get(SessionDescription.ATTR_TYPE).getAsString();
                boolean asBoolean = asJsonObject.get("hasInBandMetadataTrackDispatchType").getAsBoolean();
                return BrightcoveCaptionFormat.builder().language(asString).type(asString2).hasInBandMetadataTrackDispatchType(asBoolean).isDefault(asJsonObject.get("isDefault").getAsBoolean()).build();
            }
        }

        private static class CaptionSourcesAdapter implements JsonDeserializer<Pair<Uri, BrightcoveCaptionFormat>> {
            private CaptionSourcesAdapter() {
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.google.gson.JsonDeserializer
            public Pair<Uri, BrightcoveCaptionFormat> deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                if (!jsonElement.isJsonObject()) {
                    return null;
                }
                JsonObject asJsonObject = jsonElement.getAsJsonObject();
                return new Pair<>((Uri) jsonDeserializationContext.deserialize(asJsonObject.get("first"), Uri.class), (BrightcoveCaptionFormat) jsonDeserializationContext.deserialize(asJsonObject.get("second"), BrightcoveCaptionFormat.class));
            }
        }

        private static class PropertiesMapAdapter implements JsonSerializer<Map<String, Object>>, JsonDeserializer<Map<String, Object>> {
            private PropertiesMapAdapter() {
            }

            /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
            @Override // com.google.gson.JsonDeserializer
            public Map<String, Object> deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                Video.ProjectionFormat projectionFormat;
                if (jsonElement.isJsonObject()) {
                    JsonObject asJsonObject = jsonElement.getAsJsonObject();
                    if (asJsonObject.has(Video.Fields.CAPTION_SOURCES) || asJsonObject.has("projectionFormat")) {
                        HashMap map = new HashMap();
                        for (Map.Entry<String, JsonElement> entry : asJsonObject.entrySet()) {
                            String key = entry.getKey();
                            key.hashCode();
                            char c = 65535;
                            switch (key.hashCode()) {
                                case -1992146644:
                                    if (key.equals(Video.Fields.THUMBNAIL_SOURCES)) {
                                        c = 0;
                                        break;
                                    }
                                    break;
                                case -1992012396:
                                    if (key.equals("duration")) {
                                        c = 1;
                                        break;
                                    }
                                    break;
                                case -1858576348:
                                    if (key.equals("published_at")) {
                                        c = 2;
                                        break;
                                    }
                                    break;
                                case -1761228046:
                                    if (key.equals(Video.Fields.CAPTION_SOURCES)) {
                                        c = 3;
                                        break;
                                    }
                                    break;
                                case -1747792199:
                                    if (key.equals(Video.Fields.LONG_DESCRIPTION)) {
                                        c = 4;
                                        break;
                                    }
                                    break;
                                case -1724546052:
                                    if (key.equals("description")) {
                                        c = 5;
                                        break;
                                    }
                                    break;
                                case -1547328826:
                                    if (key.equals("poster_sources")) {
                                        c = 6;
                                        break;
                                    }
                                    break;
                                case -953780442:
                                    if (key.equals("projectionFormat")) {
                                        c = 7;
                                        break;
                                    }
                                    break;
                                case -885554659:
                                    if (key.equals(Video.Fields.ODRM_PLAYBACK_ALLOWED)) {
                                        c = '\b';
                                        break;
                                    }
                                    break;
                                case -502535537:
                                    if (key.equals("reference_id")) {
                                        c = '\t';
                                        break;
                                    }
                                    break;
                                case -295464393:
                                    if (key.equals("updated_at")) {
                                        c = '\n';
                                        break;
                                    }
                                    break;
                                case -279439957:
                                    if (key.equals(Video.Fields.POSTER_SOURCES)) {
                                        c = 11;
                                        break;
                                    }
                                    break;
                                case -257774363:
                                    if (key.equals("offline_enabled")) {
                                        c = '\f';
                                        break;
                                    }
                                    break;
                                case 3355:
                                    if (key.equals("id")) {
                                        c = CharUtils.f6829CR;
                                        break;
                                    }
                                    break;
                                case 3373707:
                                    if (key.equals("name")) {
                                        c = 14;
                                        break;
                                    }
                                    break;
                                case 3552281:
                                    if (key.equals("tags")) {
                                        c = 15;
                                        break;
                                    }
                                    break;
                                case 107016440:
                                    if (key.equals(Video.Fields.PUBLISHER_ID)) {
                                        c = 16;
                                        break;
                                    }
                                    break;
                                case 530612185:
                                    if (key.equals(Video.Fields.STILL_IMAGE_URI)) {
                                        c = 17;
                                        break;
                                    }
                                    break;
                                case 1193338725:
                                    if (key.equals("thumbnail_sources")) {
                                        c = 18;
                                        break;
                                    }
                                    break;
                                case 1330532588:
                                    if (key.equals(Video.Fields.THUMBNAIL)) {
                                        c = 19;
                                        break;
                                    }
                                    break;
                                case 1369680106:
                                    if (key.equals("created_at")) {
                                        c = 20;
                                        break;
                                    }
                                    break;
                                case 1558986526:
                                    if (key.equals(EdgeTask.ECONOMICS)) {
                                        c = 21;
                                        break;
                                    }
                                    break;
                            }
                            switch (c) {
                                case 0:
                                    map.put(Video.Fields.THUMBNAIL_SOURCES, new HashSet(convertToUris((String[]) jsonDeserializationContext.deserialize(entry.getValue(), String[].class))));
                                    break;
                                case 1:
                                    map.put(key, Integer.valueOf(entry.getValue().getAsInt()));
                                    break;
                                case 2:
                                case '\n':
                                case 20:
                                    try {
                                        map.put(key, UtcDateAdapter.newFormatter().parse(entry.getValue().getAsString()));
                                        break;
                                    } catch (ParseException e) {
                                        e.printStackTrace();
                                        break;
                                    }
                                case 3:
                                    JsonArray asJsonArray = entry.getValue().getAsJsonArray();
                                    ArrayList arrayList = new ArrayList();
                                    for (int i = 0; i < asJsonArray.size(); i++) {
                                        Pair pair = (Pair) jsonDeserializationContext.deserialize(asJsonArray.get(i), Lazy.BRIGHTCOVE_CAPTION_MAP_TYPE);
                                        if (pair != null) {
                                            arrayList.add(pair);
                                        }
                                    }
                                    map.put(Video.Fields.CAPTION_SOURCES, arrayList);
                                    break;
                                case 4:
                                case 5:
                                case '\t':
                                case '\r':
                                case 14:
                                case 16:
                                case 19:
                                case 21:
                                    map.put(key, entry.getValue().getAsString());
                                    break;
                                case 6:
                                    map.put(Video.Fields.POSTER_SOURCES, (Set) jsonDeserializationContext.deserialize(entry.getValue(), Lazy.SOURCES_HASH_TYPE));
                                    break;
                                case 7:
                                    if (entry.getValue().getAsString().equals(Video.ProjectionFormat.EQUIRECTANGULAR.name)) {
                                        projectionFormat = Video.ProjectionFormat.EQUIRECTANGULAR;
                                    } else {
                                        projectionFormat = Video.ProjectionFormat.NORMAL;
                                    }
                                    map.put(entry.getKey(), projectionFormat);
                                    break;
                                case '\b':
                                case '\f':
                                    map.put(key, Boolean.valueOf(entry.getValue().getAsBoolean()));
                                    break;
                                case 11:
                                    map.put(Video.Fields.POSTER_SOURCES, new HashSet(convertToUris((String[]) jsonDeserializationContext.deserialize(entry.getValue(), String[].class))));
                                    break;
                                case 15:
                                    map.put(key, (List) jsonDeserializationContext.deserialize(entry.getValue(), ArrayList.class));
                                    break;
                                case 17:
                                    try {
                                        map.put(key, new URI(entry.getValue().getAsString()));
                                        break;
                                    } catch (URISyntaxException e2) {
                                        e2.printStackTrace();
                                        break;
                                    }
                                case 18:
                                    map.put(Video.Fields.THUMBNAIL_SOURCES, (Set) jsonDeserializationContext.deserialize(entry.getValue(), Lazy.SOURCES_HASH_TYPE));
                                    break;
                            }
                        }
                        return map;
                    }
                }
                return (Map) jsonDeserializationContext.deserialize(jsonElement, LinkedTreeMap.class);
            }

            private List<URI> convertToUris(String[] strArr) {
                ArrayList arrayList = new ArrayList();
                if (strArr != null) {
                    for (String str : strArr) {
                        if (str != null) {
                            try {
                                arrayList.add(new URI(str));
                            } catch (URISyntaxException e) {
                                Log.e(Convert.TAG, "Error parsing URI: " + e);
                            }
                        }
                    }
                }
                return arrayList;
            }

            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(Map<String, Object> map, Type type, JsonSerializationContext jsonSerializationContext) {
                return jsonSerializationContext.serialize(map, LinkedTreeMap.class);
            }
        }

        private static class UtcDateAdapter implements JsonSerializer<Date>, JsonDeserializer<Date> {
            private UtcDateAdapter() {
            }

            public static SimpleDateFormat newFormatter() {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                return simpleDateFormat;
            }

            @Override // com.google.gson.JsonDeserializer
            public Date deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                try {
                    return newFormatter().parse(jsonElement.getAsString());
                } catch (ParseException e) {
                    throw new JsonParseException(e);
                }
            }

            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(Date date, Type type, JsonSerializationContext jsonSerializationContext) {
                return new JsonPrimitive(newFormatter().format(date));
            }
        }

        private static class UriAdapter implements JsonSerializer<Uri>, JsonDeserializer<Uri> {
            private UriAdapter() {
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.google.gson.JsonDeserializer
            public Uri deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                JsonElement jsonElement2;
                if (jsonElement.isJsonObject() && (jsonElement2 = jsonElement.getAsJsonObject().get("uriString")) != null) {
                    String asString = jsonElement2.getAsString();
                    if (!TextUtils.isEmpty(asString)) {
                        return Uri.parse(asString);
                    }
                }
                return null;
            }

            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(Uri uri, Type type, JsonSerializationContext jsonSerializationContext) {
                return new JsonPrimitive(uri.toString());
            }
        }

        private static class JavaUriAdapter implements JsonDeserializer<URI> {
            private JavaUriAdapter() {
            }

            @Override // com.google.gson.JsonDeserializer
            public URI deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                JsonElement jsonElement2;
                if (jsonElement.isJsonObject() && (jsonElement2 = jsonElement.getAsJsonObject().get(LogWriteConstants.SRC)) != null) {
                    String asString = jsonElement2.getAsString();
                    if (!TextUtils.isEmpty(asString)) {
                        try {
                            return new URI(asString);
                        } catch (URISyntaxException e) {
                            e.printStackTrace();
                        }
                    }
                }
                return null;
            }
        }
    }

    public static String toJsonString(Object obj) {
        return Lazy.UTC_GSON.toJson(obj);
    }
}
