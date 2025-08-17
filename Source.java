package com.brightcove.player.model;

import com.brightcove.player.util.Convert;
import com.brightcove.player.util.ErrorUtil;
import com.brightcove.player.util.FileUtil;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes2.dex */
public class Source extends SourceAwareMetadataObject {
    public static final String EXT_X_VERSION_4 = "4";
    public static final String EXT_X_VERSION_5 = "5";

    public static final class Fields {
        public static final String BIT_RATE = "bitRate";
        public static final String CODECS = "codecs";
        public static final String DURATION = "duration";
        public static final String ENCRYPTION = "encryption";
        public static final String ENCRYPTION_KEY_ROTATION = "key_rotation";
        public static final String ENCRYPTION_METHOD = "method";
        public static final String ENCRYPTION_METHOD_AES128 = "aes-128";
        public static final String EXT_X_VERSION = "ext_x_version";
        public static final String HAS_JOC = "has_joc";
        public static final String HEADERS = "headers";
        public static final String KEY_SYSTEMS = "key_systems";
        public static final String LICENSE_URL = "license_url";
        public static final String URL = "url";
        public static final String URL_PATH_AES_128 = "aes128";
        public static final String VMAP = "vmap";
        public static final String WIDEVINE_KEY_SYSTEM = "com.widevine.alpha";
    }

    public Source(Map<String, Object> map) {
        super(map);
    }

    public Source(String str) {
        super(new HashMap());
        initializeUrl(str);
    }

    public Source(String str, DeliveryType deliveryType) {
        this(str);
        initializeDeliveryType(deliveryType);
    }

    private void initializeUrl(String str) {
        if (str == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.URL_REQUIRED));
        }
        this.properties.put("url", str);
    }

    public boolean isLocal() {
        return FileUtil.StrictMode.isFile(Convert.toString(this.properties.get("url"), null));
    }

    public String getUrl() {
        return (String) this.properties.get("url");
    }

    public Integer getBitRate() {
        Object obj = this.properties.get(Fields.BIT_RATE);
        if (obj != null && (obj instanceof Integer)) {
            return (Integer) obj;
        }
        return -1;
    }

    public boolean hasKeySystem(String str) {
        Map map = (Map) this.properties.get(Fields.KEY_SYSTEMS);
        return map != null && map.containsKey(str);
    }

    public Map<String, Object> getKeySystem(String str) {
        return hasKeySystem(str) ? (Map) ((Map) this.properties.get(Fields.KEY_SYSTEMS)).get(str) : new HashMap();
    }

    public boolean hasHlseEncryption() {
        return this.properties.containsKey(Fields.ENCRYPTION) || getUrl().contains(Fields.URL_PATH_AES_128);
    }

    public static String getSourceUrl(Source source) {
        if (source == null) {
            return null;
        }
        return source.getUrl();
    }

    @Override // com.brightcove.player.model.MetadataObject
    public String toString() {
        StringBuilder sb = new StringBuilder("Source{deliveryType: ");
        sb.append(getDeliveryType().toString());
        sb.append(", url: ").append(getUrl() == null ? "N/A" : getUrl());
        sb.append("}");
        return sb.toString();
    }
}
