package com.brightcove.player.store;

import ch.qos.logback.core.joran.action.Action;
import com.brightcove.player.model.Video;
import io.requery.CascadeAction;
import io.requery.Persistable;
import io.requery.ReferentialAction;
import io.requery.meta.Attribute;
import io.requery.meta.AttributeBuilder;
import io.requery.meta.Cardinality;
import io.requery.meta.QueryAttribute;
import io.requery.meta.QueryExpression;
import io.requery.meta.Type;
import io.requery.meta.TypeBuilder;
import io.requery.proxy.EntityProxy;
import io.requery.proxy.PreInsertListener;
import io.requery.proxy.PreUpdateListener;
import io.requery.proxy.Property;
import io.requery.proxy.PropertyState;
import io.requery.util.function.Function;
import io.requery.util.function.Supplier;
import java.io.File;
import java.util.UUID;

/* loaded from: classes2.dex */
public class OfflineVideo extends AbstractOfflineVideo implements Persistable {
    public static final Type<OfflineVideo> $TYPE;
    public static final QueryAttribute<OfflineVideo, File> DOWNLOAD_DIRECTORY;
    public static final QueryAttribute<OfflineVideo, DownloadRequestSet> DOWNLOAD_REQUEST_SET;
    public static final QueryExpression<Long> DOWNLOAD_REQUEST_SET_ID;
    public static final QueryAttribute<OfflineVideo, UUID> KEY;
    public static final QueryAttribute<OfflineVideo, Video> VIDEO;
    public static final QueryAttribute<OfflineVideo, String> VIDEO_ID;
    private PropertyState $downloadDirectory_state;
    private PropertyState $downloadRequestSet_state;
    private PropertyState $key_state;
    private final transient EntityProxy<OfflineVideo> $proxy;
    private PropertyState $videoId_state;
    private PropertyState $video_state;

    static {
        QueryAttribute<OfflineVideo, File> queryAttributeBuild = new AttributeBuilder("downloadDirectory", File.class).setProperty(new Property<OfflineVideo, File>() { // from class: com.brightcove.player.store.OfflineVideo.2
            @Override // io.requery.proxy.Property
            public File get(OfflineVideo offlineVideo) {
                return offlineVideo.downloadDirectory;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, File file) {
                offlineVideo.downloadDirectory = file;
            }
        }).setPropertyName("downloadDirectory").setPropertyState(new Property<OfflineVideo, PropertyState>() { // from class: com.brightcove.player.store.OfflineVideo.1
            @Override // io.requery.proxy.Property
            public PropertyState get(OfflineVideo offlineVideo) {
                return offlineVideo.$downloadDirectory_state;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, PropertyState propertyState) {
                offlineVideo.$downloadDirectory_state = propertyState;
            }
        }).setGenerated(false).setLazy(false).setNullable(true).setUnique(false).setConverter(new FileConverter()).build();
        DOWNLOAD_DIRECTORY = queryAttributeBuild;
        QueryAttribute queryAttributeBuild2 = new AttributeBuilder("downloadRequestSet", Long.class).setGenerated(false).setLazy(false).setNullable(true).setUnique(false).setForeignKey(true).setReferencedClass(DownloadRequestSet.class).setReferencedAttribute(new Supplier<Attribute>() { // from class: com.brightcove.player.store.OfflineVideo.4
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // io.requery.util.function.Supplier
            public Attribute get() {
                return DownloadRequestSet.KEY;
            }
        }).setDeleteAction(ReferentialAction.CASCADE).setUpdateAction(ReferentialAction.CASCADE).setCascadeAction(CascadeAction.SAVE, CascadeAction.DELETE).setMappedAttribute(new Supplier<Attribute>() { // from class: com.brightcove.player.store.OfflineVideo.3
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // io.requery.util.function.Supplier
            public Attribute get() {
                return DownloadRequestSet.OFFLINE_VIDEO;
            }
        }).build();
        DOWNLOAD_REQUEST_SET_ID = queryAttributeBuild2;
        QueryAttribute<OfflineVideo, DownloadRequestSet> queryAttributeBuild3 = new AttributeBuilder("downloadRequestSet", DownloadRequestSet.class).setProperty(new Property<OfflineVideo, DownloadRequestSet>() { // from class: com.brightcove.player.store.OfflineVideo.8
            @Override // io.requery.proxy.Property
            public DownloadRequestSet get(OfflineVideo offlineVideo) {
                return offlineVideo.downloadRequestSet;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, DownloadRequestSet downloadRequestSet) {
                offlineVideo.downloadRequestSet = downloadRequestSet;
            }
        }).setPropertyName("downloadRequestSet").setPropertyState(new Property<OfflineVideo, PropertyState>() { // from class: com.brightcove.player.store.OfflineVideo.7
            @Override // io.requery.proxy.Property
            public PropertyState get(OfflineVideo offlineVideo) {
                return offlineVideo.$downloadRequestSet_state;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, PropertyState propertyState) {
                offlineVideo.$downloadRequestSet_state = propertyState;
            }
        }).setGenerated(false).setLazy(false).setNullable(true).setUnique(false).setForeignKey(true).setReferencedClass(DownloadRequestSet.class).setReferencedAttribute(new Supplier<Attribute>() { // from class: com.brightcove.player.store.OfflineVideo.6
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // io.requery.util.function.Supplier
            public Attribute get() {
                return DownloadRequestSet.KEY;
            }
        }).setDeleteAction(ReferentialAction.CASCADE).setUpdateAction(ReferentialAction.CASCADE).setCascadeAction(CascadeAction.SAVE, CascadeAction.DELETE).setCardinality(Cardinality.ONE_TO_ONE).setMappedAttribute(new Supplier<Attribute>() { // from class: com.brightcove.player.store.OfflineVideo.5
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // io.requery.util.function.Supplier
            public Attribute get() {
                return DownloadRequestSet.OFFLINE_VIDEO;
            }
        }).build();
        DOWNLOAD_REQUEST_SET = queryAttributeBuild3;
        QueryAttribute<OfflineVideo, String> queryAttributeBuild4 = new AttributeBuilder("videoId", String.class).setProperty(new Property<OfflineVideo, String>() { // from class: com.brightcove.player.store.OfflineVideo.10
            @Override // io.requery.proxy.Property
            public String get(OfflineVideo offlineVideo) {
                return offlineVideo.videoId;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, String str) {
                offlineVideo.videoId = str;
            }
        }).setPropertyName("videoId").setPropertyState(new Property<OfflineVideo, PropertyState>() { // from class: com.brightcove.player.store.OfflineVideo.9
            @Override // io.requery.proxy.Property
            public PropertyState get(OfflineVideo offlineVideo) {
                return offlineVideo.$videoId_state;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, PropertyState propertyState) {
                offlineVideo.$videoId_state = propertyState;
            }
        }).setGenerated(false).setLazy(false).setNullable(false).setUnique(true).build();
        VIDEO_ID = queryAttributeBuild4;
        QueryAttribute<OfflineVideo, Video> queryAttributeBuild5 = new AttributeBuilder("video", Video.class).setProperty(new Property<OfflineVideo, Video>() { // from class: com.brightcove.player.store.OfflineVideo.12
            @Override // io.requery.proxy.Property
            public Video get(OfflineVideo offlineVideo) {
                return offlineVideo.video;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, Video video) {
                offlineVideo.video = video;
            }
        }).setPropertyName("video").setPropertyState(new Property<OfflineVideo, PropertyState>() { // from class: com.brightcove.player.store.OfflineVideo.11
            @Override // io.requery.proxy.Property
            public PropertyState get(OfflineVideo offlineVideo) {
                return offlineVideo.$video_state;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, PropertyState propertyState) {
                offlineVideo.$video_state = propertyState;
            }
        }).setGenerated(false).setLazy(false).setNullable(true).setUnique(false).setConverter(new VideoConverter()).build();
        VIDEO = queryAttributeBuild5;
        QueryAttribute<OfflineVideo, UUID> queryAttributeBuild6 = new AttributeBuilder(Action.KEY_ATTRIBUTE, UUID.class).setProperty(new Property<OfflineVideo, UUID>() { // from class: com.brightcove.player.store.OfflineVideo.14
            @Override // io.requery.proxy.Property
            public UUID get(OfflineVideo offlineVideo) {
                return offlineVideo.key;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, UUID uuid) {
                offlineVideo.key = uuid;
            }
        }).setPropertyName(Action.KEY_ATTRIBUTE).setPropertyState(new Property<OfflineVideo, PropertyState>() { // from class: com.brightcove.player.store.OfflineVideo.13
            @Override // io.requery.proxy.Property
            public PropertyState get(OfflineVideo offlineVideo) {
                return offlineVideo.$key_state;
            }

            @Override // io.requery.proxy.Property
            public void set(OfflineVideo offlineVideo, PropertyState propertyState) {
                offlineVideo.$key_state = propertyState;
            }
        }).setKey(true).setGenerated(false).setLazy(false).setNullable(true).setUnique(false).build();
        KEY = queryAttributeBuild6;
        $TYPE = new TypeBuilder(OfflineVideo.class, "OfflineVideo").setBaseType(AbstractOfflineVideo.class).setCacheable(true).setImmutable(false).setReadOnly(false).setStateless(false).setView(false).setFactory(new Supplier<OfflineVideo>() { // from class: com.brightcove.player.store.OfflineVideo.16
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // io.requery.util.function.Supplier
            public OfflineVideo get() {
                return new OfflineVideo();
            }
        }).setProxyProvider(new Function<OfflineVideo, EntityProxy<OfflineVideo>>() { // from class: com.brightcove.player.store.OfflineVideo.15
            @Override // io.requery.util.function.Function
            public EntityProxy<OfflineVideo> apply(OfflineVideo offlineVideo) {
                return offlineVideo.$proxy;
            }
        }).addAttribute(queryAttributeBuild3).addAttribute(queryAttributeBuild).addAttribute(queryAttributeBuild5).addAttribute(queryAttributeBuild4).addAttribute(queryAttributeBuild6).addExpression(queryAttributeBuild2).build();
    }

    public OfflineVideo() {
        EntityProxy<OfflineVideo> entityProxy = new EntityProxy<>(this, $TYPE);
        this.$proxy = entityProxy;
        entityProxy.modifyListeners().addPreUpdateListener(new PreUpdateListener<OfflineVideo>() { // from class: com.brightcove.player.store.OfflineVideo.17
            @Override // io.requery.proxy.PreUpdateListener
            public void preUpdate(OfflineVideo offlineVideo) {
                OfflineVideo.this.onBeforeUpdate();
            }
        });
        entityProxy.modifyListeners().addPreInsertListener(new PreInsertListener<OfflineVideo>() { // from class: com.brightcove.player.store.OfflineVideo.18
            @Override // io.requery.proxy.PreInsertListener
            public void preInsert(OfflineVideo offlineVideo) {
                OfflineVideo.this.onBeforeInsert();
            }
        });
    }

    public File getDownloadDirectory() {
        return (File) this.$proxy.get(DOWNLOAD_DIRECTORY);
    }

    public void setDownloadDirectory(File file) {
        this.$proxy.set(DOWNLOAD_DIRECTORY, file);
    }

    public DownloadRequestSet getDownloadRequestSet() {
        return (DownloadRequestSet) this.$proxy.get(DOWNLOAD_REQUEST_SET);
    }

    public void setDownloadRequestSet(DownloadRequestSet downloadRequestSet) {
        this.$proxy.set(DOWNLOAD_REQUEST_SET, downloadRequestSet);
    }

    public String getVideoId() {
        return (String) this.$proxy.get(VIDEO_ID);
    }

    public void setVideoId(String str) {
        this.$proxy.set(VIDEO_ID, str);
    }

    public Video getVideo() {
        return (Video) this.$proxy.get(VIDEO);
    }

    public void setVideo(Video video) {
        this.$proxy.set(VIDEO, video);
    }

    @Override // com.brightcove.player.store.IdentifiableEntity
    public UUID getKey() {
        return (UUID) this.$proxy.get(KEY);
    }

    public void setKey(UUID uuid) {
        this.$proxy.set(KEY, uuid);
    }

    public boolean equals(Object obj) {
        return (obj instanceof OfflineVideo) && ((OfflineVideo) obj).$proxy.equals(this.$proxy);
    }

    public int hashCode() {
        return this.$proxy.hashCode();
    }

    public String toString() {
        return this.$proxy.toString();
    }
}
