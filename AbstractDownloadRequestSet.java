package com.brightcove.player.store;

import io.requery.CascadeAction;
import io.requery.Entity;
import io.requery.Generated;
import io.requery.Key;
import io.requery.Nullable;
import io.requery.OneToMany;
import io.requery.OneToOne;
import io.requery.PreInsert;
import io.requery.meta.QueryAttribute;
import io.requery.query.Expression;
import io.requery.query.LogicalCondition;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

@Entity
/* loaded from: classes2.dex */
public abstract class AbstractDownloadRequestSet implements IdentifiableEntity<DownloadRequestSet, Long> {
    long actualSize;
    long bytesDownloaded;
    long createTime;

    @OneToMany(cascade = {CascadeAction.SAVE, CascadeAction.DELETE})
    Set<DownloadRequest> downloadRequests;
    long estimatedSize;

    @Key
    @Generated
    Long key;
    int notificationVisibility;

    @OneToOne
    @Nullable
    OfflineVideo offlineVideo;
    int reasonCode;
    int statusCode;

    @Nullable
    String title;
    long updateTime;

    @PreInsert
    public void onBeforeInsert() {
        this.createTime = System.currentTimeMillis();
    }

    public long getModifiedTime() {
        long j = this.updateTime;
        return j == 0 ? this.createTime : j;
    }

    public List<Long> getDownloadRequestIds() {
        ArrayList arrayList = new ArrayList();
        Iterator<DownloadRequest> it = ((DownloadRequestSet) this).getDownloadRequests().iterator();
        while (it.hasNext()) {
            arrayList.add(it.next().getKey());
        }
        return arrayList;
    }

    public boolean isMarkedForDeletion() {
        int statusCode = ((DownloadRequestSet) this).getStatusCode();
        return statusCode == -2 || statusCode == -3;
    }

    @Override // com.brightcove.player.store.IdentifiableEntity
    public LogicalCondition<? extends Expression<Long>, ?> getIdentityCondition(Long l) {
        return (LogicalCondition) DownloadRequestSet.KEY.mo5713eq((QueryAttribute<DownloadRequestSet, Long>) l);
    }

    @Override // com.brightcove.player.store.IdentifiableEntity
    public LogicalCondition<? extends Expression<Long>, ?> getIdentityCondition() {
        return getIdentityCondition(getKey());
    }
}
