package com.brightcove.player.model;

import android.util.Log;
import com.brightcove.player.model.StyledElement;
import com.brightcove.player.util.StringUtil;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes2.dex */
public class LengthVtt extends Length {
    public static final String TAG = "LengthVtt";
    public static final Pattern PATTERN_PERCENTAGE = Pattern.compile("^([0-9.]+)(%)$");
    public static final Pattern PATTERN_LINE = Pattern.compile("^([0-9.-]+)$");

    public LengthVtt(String str) {
        this(0.0d, StyledElement.Unit.UNDEFINED);
        if (StringUtil.isEmpty(str)) {
            throw new IllegalArgumentException("must provide a non-empty expression String");
        }
        Matcher matcher = PATTERN_PERCENTAGE.matcher(str);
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
        Matcher matcher2 = PATTERN_LINE.matcher(str);
        if (matcher2.find() && matcher2.groupCount() == 1) {
            String strGroup3 = matcher2.group(1);
            if (StringUtil.isEmpty(strGroup3)) {
                throw new IllegalArgumentException("invalid number format: " + strGroup3);
            }
            this.value = Double.valueOf(Double.parseDouble(strGroup3));
            this.unit = StyledElement.Unit.LINE;
            return;
        }
        Log.w(TAG, "unmatched: " + str);
    }

    public LengthVtt(double d, StyledElement.Unit unit) {
        super(d, unit);
    }
}
