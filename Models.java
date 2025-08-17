package com.brightcove.player.store;

import io.requery.meta.EntityModel;
import io.requery.meta.EntityModelBuilder;

/* loaded from: classes2.dex */
public class Models {
    public static final EntityModel DEFAULT = new EntityModelBuilder("default").addType(DownloadRequestSet.$TYPE).addType(DownloadRequest.$TYPE).addType(OfflineVideo.$TYPE).build();

    private Models() {
    }
}
