package com.brightcove.player.model;

/* loaded from: classes2.dex */
public class Block extends StyledElement {

    @Deprecated
    protected Integer beginTime;
    protected long beginTimeLong;

    @Deprecated
    protected Integer endTime;
    protected long endTimeLong;
    protected String region;

    @Deprecated
    public int getBeginTime() {
        return this.beginTime.intValue();
    }

    public long getBeginTimeLong() {
        return this.beginTimeLong;
    }

    @Deprecated
    public void setBeginTime(int i) {
        this.beginTime = Integer.valueOf(i);
    }

    public void setBeginTime(long j) {
        this.beginTimeLong = j;
    }

    @Deprecated
    public int getEndTime() {
        return this.endTime.intValue();
    }

    public long getEndTimeLong() {
        return this.endTimeLong;
    }

    @Deprecated
    public void setEndTime(int i) {
        this.endTime = Integer.valueOf(i);
    }

    public void setEndTime(long j) {
        this.endTimeLong = j;
    }

    public String getRegion() {
        return this.region;
    }

    public void setRegion(String str) {
        this.region = str;
    }
}
