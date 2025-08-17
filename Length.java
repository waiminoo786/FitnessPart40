package com.brightcove.player.model;

import android.util.Log;
import com.brightcove.player.model.StyledElement;
import com.brightcove.player.util.StringUtil;
import java.io.Serializable;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes2.dex */
public class Length implements Serializable {
    public static final Pattern PATTERN = Pattern.compile("^([0-9.-]+)(%|px|ems|pt)$");
    public static final String TAG = "Length";
    protected StyledElement.Unit unit;
    protected Double value;

    public Length(String str) {
        if (StringUtil.isEmpty(str)) {
            throw new IllegalArgumentException("must provide a non-empty expression String");
        }
        Matcher matcher = PATTERN.matcher(str);
        if (matcher.find() && matcher.groupCount() >= 2) {
            String strGroup = matcher.group(1);
            String strGroup2 = matcher.group(2);
            if (StringUtil.isEmpty(strGroup)) {
                throw new IllegalArgumentException("invalid number format: " + strGroup);
            }
            if (StringUtil.isEmpty(strGroup2)) {
                throw new IllegalArgumentException("invalid unit format: " + strGroup2);
            }
            this.value = Double.valueOf(Double.parseDouble(strGroup));
            this.unit = StyledElement.Unit.fromString(strGroup2.toUpperCase(Locale.US));
            return;
        }
        Log.w(TAG, "unmatched: " + str);
    }

    public Length(double d, StyledElement.Unit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("must provide a Unit");
        }
        this.value = Double.valueOf(d);
        this.unit = unit;
    }

    public double getValue() {
        return this.value.doubleValue();
    }

    public StyledElement.Unit getUnit() {
        return this.unit;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Length length = (Length) obj;
        return Double.compare(length.value.doubleValue(), this.value.doubleValue()) == 0 && this.unit == length.unit;
    }

    public int hashCode() {
        long jDoubleToLongBits = this.value.doubleValue() != 0.0d ? Double.doubleToLongBits(this.value.doubleValue()) : 0L;
        return (((int) (jDoubleToLongBits ^ (jDoubleToLongBits >>> 32))) * 31) + this.unit.hashCode();
    }
}
