package com.brightcove.player.model;

import com.brightcove.player.util.ErrorUtil;
import com.brightcove.player.util.NumberUtil;
import java.util.Map;
import java.util.Objects;
import kotlinx.serialization.json.internal.AbstractJsonLexerKt;

/* loaded from: classes2.dex */
public class CuePoint extends MetadataObject implements Comparable<CuePoint> {
    private static final int PREROLL_POSTROLL_DEFAULT_POSITION = 0;

    @Deprecated
    private final int position;
    private final long positionLong;
    private final PositionType positionType;
    private final CuePointType type;

    public enum PositionType {
        BEFORE,
        POINT_IN_TIME,
        AFTER
    }

    public enum CuePointType {
        AD,
        CODE;

        @Override // java.lang.Enum
        public String toString() {
            return name().toLowerCase();
        }
    }

    @Deprecated
    public CuePoint(PositionType positionType, String str, Map<String, Object> map) {
        this(positionType, CuePointType.valueOf(str.toUpperCase()), map);
    }

    public CuePoint(PositionType positionType, CuePointType cuePointType, Map<String, Object> map) {
        super(map);
        if (positionType == PositionType.POINT_IN_TIME) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.OTHER_CONSTRUCTOR));
        }
        this.positionType = (PositionType) Objects.requireNonNull(positionType, ErrorUtil.getMessage(ErrorUtil.NEED_VALID_NON_NULL_INITIALIZER, PositionType.class.getSimpleName()));
        this.type = (CuePointType) Objects.requireNonNull(cuePointType, ErrorUtil.getMessage(ErrorUtil.NEED_VALID_NON_NULL_INITIALIZER, CuePointType.class.getSimpleName()));
        this.position = 0;
        this.positionLong = 0L;
    }

    @Deprecated
    public CuePoint(int i, String str, Map<String, Object> map) {
        this(i, CuePointType.valueOf(str.toUpperCase()), map);
    }

    @Deprecated
    public CuePoint(int i, CuePointType cuePointType, Map<String, Object> map) {
        super(map);
        this.type = (CuePointType) Objects.requireNonNull(cuePointType, ErrorUtil.getMessage(ErrorUtil.NEED_VALID_NON_NULL_INITIALIZER, CuePointType.class.getSimpleName()));
        this.position = i;
        this.positionLong = i;
        this.positionType = PositionType.POINT_IN_TIME;
    }

    public CuePoint(long j, CuePointType cuePointType, Map<String, Object> map) {
        super(map);
        this.type = (CuePointType) Objects.requireNonNull(cuePointType, ErrorUtil.getMessage(ErrorUtil.NEED_VALID_NON_NULL_INITIALIZER, CuePointType.class.getSimpleName()));
        this.position = NumberUtil.safeLongToInt(j);
        this.positionLong = j;
        this.positionType = PositionType.POINT_IN_TIME;
    }

    public PositionType getPositionType() {
        return this.positionType;
    }

    @Deprecated
    public int getPosition() {
        if (this.positionType != PositionType.POINT_IN_TIME) {
            throw new IllegalStateException(ErrorUtil.getMessage(ErrorUtil.INVALID_POINT_IN_TIME, this.positionType.toString()));
        }
        return this.position;
    }

    public long getPositionLong() {
        if (this.positionType != PositionType.POINT_IN_TIME) {
            throw new IllegalStateException(ErrorUtil.getMessage(ErrorUtil.INVALID_POINT_IN_TIME, this.positionType.toString()));
        }
        return this.positionLong;
    }

    @Deprecated
    public String getType() {
        return this.type.toString();
    }

    public CuePointType getCuePointType() {
        return this.type;
    }

    /* JADX WARN: Code restructure failed: missing block: B:24:0x003c, code lost:
    
        if (r0 > r5) goto L11;
     */
    @Override // java.lang.Comparable
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int compareTo(com.brightcove.player.model.CuePoint r6) {
        /*
            r5 = this;
            com.brightcove.player.model.CuePoint$PositionType r0 = r5.positionType
            com.brightcove.player.model.CuePoint$PositionType r1 = com.brightcove.player.model.CuePoint.PositionType.BEFORE
            r2 = -1
            if (r0 != r1) goto Le
            com.brightcove.player.model.CuePoint$PositionType r0 = r6.positionType
            com.brightcove.player.model.CuePoint$PositionType r1 = com.brightcove.player.model.CuePoint.PositionType.BEFORE
            if (r0 == r1) goto Le
            goto L40
        Le:
            com.brightcove.player.model.CuePoint$PositionType r0 = r5.positionType
            com.brightcove.player.model.CuePoint$PositionType r1 = com.brightcove.player.model.CuePoint.PositionType.AFTER
            r3 = 1
            if (r0 != r1) goto L1d
            com.brightcove.player.model.CuePoint$PositionType r0 = r6.positionType
            com.brightcove.player.model.CuePoint$PositionType r1 = com.brightcove.player.model.CuePoint.PositionType.AFTER
            if (r0 == r1) goto L1d
        L1b:
            r2 = r3
            goto L40
        L1d:
            com.brightcove.player.model.CuePoint$PositionType r0 = r5.positionType
            com.brightcove.player.model.CuePoint$PositionType r1 = com.brightcove.player.model.CuePoint.PositionType.POINT_IN_TIME
            if (r0 != r1) goto L3f
            com.brightcove.player.model.CuePoint$PositionType r0 = r6.positionType
            com.brightcove.player.model.CuePoint$PositionType r1 = com.brightcove.player.model.CuePoint.PositionType.BEFORE
            if (r0 != r1) goto L2a
            goto L1b
        L2a:
            com.brightcove.player.model.CuePoint$PositionType r0 = r6.positionType
            com.brightcove.player.model.CuePoint$PositionType r1 = com.brightcove.player.model.CuePoint.PositionType.AFTER
            if (r0 != r1) goto L31
            goto L40
        L31:
            long r0 = r5.positionLong
            long r5 = r6.positionLong
            int r4 = (r0 > r5 ? 1 : (r0 == r5 ? 0 : -1))
            if (r4 >= 0) goto L3a
            goto L40
        L3a:
            int r5 = (r0 > r5 ? 1 : (r0 == r5 ? 0 : -1))
            if (r5 <= 0) goto L3f
            goto L1b
        L3f:
            r2 = 0
        L40:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.model.CuePoint.compareTo(com.brightcove.player.model.CuePoint):int");
    }

    public boolean equals(Object obj) {
        return (obj instanceof CuePoint) && compareTo((CuePoint) obj) == 0;
    }

    public int hashCode() {
        return NumberUtil.safeLongToInt((((this.positionType.hashCode() * 31) + this.positionLong) * 31) + this.type.hashCode());
    }

    @Override // com.brightcove.player.model.MetadataObject
    public String toString() {
        StringBuilder sbAppend = new StringBuilder("CuePoint {position:").append(this.positionLong).append(" positionType:");
        Object obj = this.positionType;
        Object obj2 = AbstractJsonLexerKt.NULL;
        if (obj == null) {
            obj = AbstractJsonLexerKt.NULL;
        }
        StringBuilder sbAppend2 = sbAppend.append(obj).append(" type:");
        CuePointType cuePointType = this.type;
        if (cuePointType != null) {
            obj2 = cuePointType;
        }
        return sbAppend2.append(obj2).append("}").toString();
    }
}
