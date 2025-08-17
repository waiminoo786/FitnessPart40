package com.brightcove.player.store;

import io.requery.PreInsert;
import io.requery.PreUpdate;
import io.requery.Superclass;

@Superclass
/* loaded from: classes2.dex */
public abstract class BaseEntity {
    protected long createTime;
    protected long updateTime;

    @PreInsert
    public void onBeforeInsert() {
        this.createTime = System.currentTimeMillis();
    }

    @PreUpdate
    public void onBeforeUpdate() {
        this.updateTime = System.currentTimeMillis();
    }

    public long getModifiedTime() {
        long j = this.updateTime;
        return j == 0 ? this.createTime : j;
    }
}
