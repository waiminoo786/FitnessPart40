package com.brightcove.player.util;

import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import com.brightcove.player.captioning.BrightcoveCaptionFormat;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventType;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.SourceFilterRule;
import com.brightcove.player.model.Video;
import com.brightcove.player.view.BaseVideoView;
import com.brightcove.player.view.BrightcoveClosedCaptioningView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* loaded from: classes2.dex */
public final class VideoUtil {
    private static final String HAS_JOC = "has_joc";
    private static final String TAG = "VideoUtil";
    private static final String WATERMARKING_URL_PLACEHOLDER = "{WMT}";

    public static boolean addCaptions(Video video, Map<String, String> map) {
        if (video.getProperties().containsKey(Video.Fields.CAPTION_SOURCES)) {
            return false;
        }
        ArrayList arrayList = new ArrayList();
        video.getProperties().put(Video.Fields.CAPTION_SOURCES, arrayList);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (entry != null && !entry.toString().isEmpty()) {
                arrayList.add(Pair.create(Uri.parse(entry.getValue()), BrightcoveCaptionFormat.createCaptionFormat("text/unknown", entry.getKey())));
            }
        }
        return true;
    }

    public static boolean toggleClosedCaptions(BaseVideoView baseVideoView) {
        boolean zIsClosedCaptionsEnabled = isClosedCaptionsEnabled(baseVideoView);
        EventEmitter eventEmitter = baseVideoView.getEventEmitter();
        if (eventEmitter != null) {
            eventEmitter.emit(EventType.TOGGLE_CLOSED_CAPTIONS, Collections.singletonMap("boolean", Boolean.valueOf(!zIsClosedCaptionsEnabled)));
        }
        return zIsClosedCaptionsEnabled;
    }

    public static boolean isClosedCaptionsEnabled(BaseVideoView baseVideoView) {
        BrightcoveClosedCaptioningView closedCaptioningView = baseVideoView.getClosedCaptioningView();
        return closedCaptioningView != null && closedCaptioningView.getMode() == BrightcoveClosedCaptioningView.ClosedCaptioningMode.ON;
    }

    public static void addClosedCaptionLanguagesMapToVideo(Video video) {
        List<Pair> list;
        HashMap map = new HashMap();
        if (video.getProperties().get(Video.Fields.CAPTION_SOURCES) == null || (list = (List) video.getProperties().get(Video.Fields.CAPTION_SOURCES)) == null) {
            return;
        }
        for (Pair pair : list) {
            map.put(((BrightcoveCaptionFormat) pair.second).language(), ((BrightcoveCaptionFormat) pair.second).label());
        }
        video.getProperties().put(Video.Fields.TEXT_LANGUAGES, map);
    }

    public static void removeSidecarClosedCaptionSources(Video video) {
        if (video.getProperties().get(Video.Fields.CAPTION_SOURCES) != null) {
            video.getProperties().remove(Video.Fields.CAPTION_SOURCES);
        }
    }

    public static void addWatermarkingToken(Video video, String str) {
        Iterator<SourceCollection> it = video.getSourceCollections().values().iterator();
        while (it.hasNext()) {
            for (Source source : it.next().getSources()) {
                if (source.getUrl().contains(WATERMARKING_URL_PLACEHOLDER) && !TextUtils.isEmpty(str)) {
                    String strReplace = source.getUrl().replace(WATERMARKING_URL_PLACEHOLDER, str);
                    source.getProperties().remove("url");
                    source.getProperties().put("url", strReplace);
                }
            }
        }
    }

    public static boolean isManifestTtlValid(Video video) {
        if (!video.getProperties().containsKey(Video.Fields.MANIFEST_URL_TTL) || video.getProperties().get(Video.Fields.MANIFEST_URL_TTL) == null || !(video.getProperties().get(Video.Fields.MANIFEST_URL_TTL) instanceof Long)) {
            return true;
        }
        return (Video.getLongProperty(video.getProperties(), Video.Fields.MANIFEST_TIMESTAMP) != null ? Video.getLongProperty(video.getProperties(), Video.Fields.MANIFEST_TIMESTAMP).longValue() : 0L) + Video.getLongProperty(video.getProperties(), Video.Fields.MANIFEST_URL_TTL).longValue() > System.currentTimeMillis();
    }

    public static void filterSourcesOnDeliveryType(Video video, DeliveryType deliveryType) {
        if (!video.getSourceCollections().containsKey(deliveryType)) {
            Log.v(TAG, "DeliveryType: " + deliveryType.name() + " was not found in the Video's SourceCollections key set. No sources will be filtered.");
            return;
        }
        for (DeliveryType deliveryType2 : DeliveryType.values()) {
            if (!deliveryType2.name().equals(deliveryType.name())) {
                video.getSourceCollections().remove(deliveryType2);
            }
        }
        video.getProperties().put(Video.Fields.PREFERRED_DELIVERY_TYPE, deliveryType);
    }

    public static void checkDolbyAtmosSources(Video video) {
        CodecUtil codecUtil = new CodecUtil();
        Iterator<SourceCollection> it = video.getSourceCollections().values().iterator();
        while (it.hasNext()) {
            if (it.next().getDeliveryType().equals(DeliveryType.DASH)) {
                filterSourcesOnKey(video, "has_joc", getDolbyAtmosSourceFilterRule(codecUtil));
            }
        }
    }

    public static void checkDolbyAtmosSources(Collection<Video> collection) {
        CodecUtil codecUtil = new CodecUtil();
        for (Video video : collection) {
            Iterator<SourceCollection> it = video.getSourceCollections().values().iterator();
            while (it.hasNext()) {
                if (it.next().getDeliveryType().equals(DeliveryType.DASH)) {
                    filterSourcesOnKey(video, "has_joc", getDolbyAtmosSourceFilterRule(codecUtil));
                }
            }
        }
    }

    private static SourceFilterRule getDolbyAtmosSourceFilterRule(CodecUtil codecUtil) {
        if (codecUtil.deviceHasDolbyAtmosSupport()) {
            return SourceFilterRule.KEEP_SOURCES_WITH_GIVEN_SOURCE_KEY;
        }
        return SourceFilterRule.REMOVE_SOURCES_WITH_GIVEN_SOURCE_KEY;
    }

    private static void filterSourcesOnKey(Video video, String str, SourceFilterRule sourceFilterRule) {
        Iterator<SourceCollection> it = video.getSourceCollections().values().iterator();
        while (it.hasNext()) {
            Set<Source> sources = it.next().getSources();
            Iterator<Source> it2 = sources.iterator();
            while (it2.hasNext()) {
                boolean zContainsKey = it2.next().getProperties().containsKey(str);
                if (sourceFilterRule == SourceFilterRule.KEEP_SOURCES_WITH_GIVEN_SOURCE_KEY) {
                    if (!sourceHasAtLeastOneGivenSourceKey(str, sources)) {
                        break;
                    } else if (!zContainsKey) {
                        it2.remove();
                    }
                } else if (zContainsKey) {
                    it2.remove();
                }
            }
        }
    }

    private static boolean sourceHasAtLeastOneGivenSourceKey(String str, Set<Source> set) {
        Iterator<Source> it = set.iterator();
        while (it.hasNext()) {
            if (it.next().getProperties().containsKey(str)) {
                return true;
            }
        }
        return false;
    }
}
