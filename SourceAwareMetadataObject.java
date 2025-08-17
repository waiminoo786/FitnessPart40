package com.brightcove.player.model;

import com.brightcove.player.util.ErrorUtil;
import java.util.Map;

/* loaded from: classes2.dex */
public abstract class SourceAwareMetadataObject extends MetadataObject {

    public static final class Fields {
        public static final String DELIVERY_TYPE = "deliveryType";
    }

    public SourceAwareMetadataObject(Map<String, Object> map) {
        super(map);
    }

    protected void initializeDeliveryType(DeliveryType deliveryType) {
        if (deliveryType == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.DELIVERY_TYPE_REQUIRED));
        }
        this.properties.put(Fields.DELIVERY_TYPE, deliveryType);
    }

    public DeliveryType getDeliveryType() {
        Object obj = this.properties.get(Fields.DELIVERY_TYPE);
        if (obj instanceof DeliveryType) {
            return (DeliveryType) obj;
        }
        return DeliveryType.UNKNOWN;
    }
}
