package com.brightcove.player.render;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import com.brightcove.player.captioning.BrightcoveCaptionFormat;
import com.brightcove.player.display.ExoPlayerVideoDisplayComponent;
import com.brightcove.player.edge.OfflineStoreManager;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.util.MediaSourceUtil;
import com.brightcove.player.util.Objects;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.TracksInfo;
import com.google.android.exoplayer2.source.TrackGroup;
import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.ExoTrackSelection;
import com.google.android.exoplayer2.trackselection.MappingTrackSelector;
import com.google.android.exoplayer2.trackselection.TrackSelectionArray;
import com.google.android.exoplayer2.trackselection.TrackSelectionOverrides;
import com.google.android.exoplayer2.util.Util;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes2.dex */
public class TrackSelectorHelper {
    private DeliveryType deliveryType;
    private final Map<Integer, String> mAudioTracksMap = new LinkedHashMap();
    private final Map<String, String> mFormatTracksMap = new LinkedHashMap();
    private final ExoPlayer player;
    private ImmutableList<TracksInfo.TrackGroupInfo> trackGroupInfos;
    private TrackSelectionArray trackSelections;
    private final DefaultTrackSelector trackSelector;

    public TrackSelectorHelper(ExoPlayer exoPlayer, DefaultTrackSelector defaultTrackSelector) {
        this.player = (ExoPlayer) Objects.requireNonNull(exoPlayer, "Exoplayer cannot be null");
        this.trackSelector = (DefaultTrackSelector) Objects.requireNonNull(defaultTrackSelector, "TrackSelector cannot be null");
    }

    public List<Format> getAvailableFormatList(int i) {
        if (this.trackSelector.getCurrentMappedTrackInfo() == null) {
            return Collections.emptyList();
        }
        TrackGroupArray trackGroups = this.trackSelector.getCurrentMappedTrackInfo().getTrackGroups(getRendererIndex(i));
        int i2 = trackGroups == null ? 0 : trackGroups.length;
        if (i2 == 0) {
            return Collections.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        for (int i3 = 0; i3 < i2; i3++) {
            TrackGroup trackGroup = trackGroups.get(i3);
            if (trackGroup != null && trackGroup.length > 0) {
                arrayList.add(trackGroup.getFormat(0));
            }
        }
        return arrayList;
    }

    public void selectCaption(BrightcoveCaptionFormat brightcoveCaptionFormat) {
        List<Format> availableFormatList = getAvailableFormatList(3);
        if (availableFormatList.isEmpty()) {
            return;
        }
        for (int i = 0; i < availableFormatList.size(); i++) {
            Format format = availableFormatList.get(i);
            String str = format.sampleMimeType == null ? "" : format.sampleMimeType;
            String string = !TextUtils.isEmpty(format.language) ? format.language : ExoPlayerVideoDisplayComponent.resourceBundle.getString(ExoPlayerVideoDisplayComponent.UNKNOWN_CC);
            String strNormalizeLanguageCode = Util.normalizeLanguageCode(brightcoveCaptionFormat.language());
            if ((strNormalizeLanguageCode != null && strNormalizeLanguageCode.equals(string)) || (brightcoveCaptionFormat.language().equals(string) && brightcoveCaptionFormat.type().equals(str))) {
                int rendererIndex = getRendererIndex(3);
                DefaultTrackSelector.ParametersBuilder parametersBuilderBuildUponParameters = this.trackSelector.buildUponParameters();
                parametersBuilderBuildUponParameters.setRendererDisabled(rendererIndex, false);
                MappingTrackSelector.MappedTrackInfo currentMappedTrackInfo = this.trackSelector.getCurrentMappedTrackInfo();
                if (currentMappedTrackInfo != null) {
                    parametersBuilderBuildUponParameters.setTrackSelectionOverrides(generateTrackSelectionOverrides(format, currentMappedTrackInfo.getTrackGroups(rendererIndex)));
                }
                this.trackSelector.setParameters(parametersBuilderBuildUponParameters);
                return;
            }
        }
    }

    private TrackSelectionOverrides generateTrackSelectionOverrides(Format format, TrackGroupArray trackGroupArray) {
        TrackSelectionOverrides.Builder builder = new TrackSelectionOverrides.Builder();
        for (int i = 0; i < trackGroupArray.length; i++) {
            TrackGroup trackGroup = trackGroupArray.get(i);
            if (format == trackGroup.getFormat(0)) {
                builder.addOverride(new TrackSelectionOverrides.TrackSelectionOverride(trackGroup));
            }
        }
        return builder.build();
    }

    private TrackSelectionOverrides generateTrackSelectionOverrides(TrackGroupArray trackGroupArray) {
        TrackSelectionOverrides.Builder builder = new TrackSelectionOverrides.Builder();
        for (int i = 0; i < trackGroupArray.length; i++) {
            builder.addOverride(new TrackSelectionOverrides.TrackSelectionOverride(trackGroupArray.get(i)));
        }
        return builder.build();
    }

    public void selectAudio(String str) {
        int iIntValue;
        if (this.mAudioTracksMap.containsValue(str)) {
            for (Integer num : this.mAudioTracksMap.keySet()) {
                String str2 = this.mAudioTracksMap.get(num);
                if (!TextUtils.isEmpty(str2) && (str2.equals(str) || str2.equals(Util.normalizeLanguageCode(str)))) {
                    iIntValue = num.intValue();
                    break;
                }
            }
            iIntValue = -1;
        } else {
            iIntValue = -1;
        }
        if (iIntValue != -1) {
            int rendererIndex = getRendererIndex(1);
            MappingTrackSelector.MappedTrackInfo currentMappedTrackInfo = this.trackSelector.getCurrentMappedTrackInfo();
            if (currentMappedTrackInfo != null) {
                TrackGroupArray trackGroups = currentMappedTrackInfo.getTrackGroups(rendererIndex);
                if (iIntValue < 0 || iIntValue >= trackGroups.length) {
                    return;
                }
                TrackSelectionOverrides.TrackSelectionOverride trackSelectionOverride = new TrackSelectionOverrides.TrackSelectionOverride(trackGroups.get(iIntValue));
                TrackSelectionOverrides.Builder builder = new TrackSelectionOverrides.Builder();
                builder.addOverride(trackSelectionOverride);
                DefaultTrackSelector defaultTrackSelector = this.trackSelector;
                defaultTrackSelector.setParameters(defaultTrackSelector.buildUponParameters().setTrackSelectionOverrides(builder.build()));
            }
        }
    }

    @Deprecated
    public void applySelectionOverride(int i, SelectionOverrideCreator selectionOverrideCreator) {
        Objects.requireNonNull(selectionOverrideCreator, "SelectionOverrideCreator cannot be null");
        int rendererIndex = getRendererIndex(i);
        MappingTrackSelector.MappedTrackInfo currentMappedTrackInfo = this.trackSelector.getCurrentMappedTrackInfo();
        if (currentMappedTrackInfo != null) {
            TrackGroupArray trackGroups = currentMappedTrackInfo.getTrackGroups(rendererIndex);
            for (int i2 = 0; i2 < trackGroups.length; i2++) {
                DefaultTrackSelector.SelectionOverride selectionOverrideCreate = selectionOverrideCreator.create(trackGroups, i2, this.trackSelector.getParameters());
                if (selectionOverrideCreate != SelectionOverrideCreator.EMPTY_SELECTION_OVERRIDE) {
                    DefaultTrackSelector defaultTrackSelector = this.trackSelector;
                    defaultTrackSelector.setParameters(defaultTrackSelector.buildUponParameters().setSelectionOverride(rendererIndex, trackGroups, selectionOverrideCreate));
                }
            }
        }
    }

    public void applyTrackSelectionOverrides(int i, TrackSelectionOverrideCreator trackSelectionOverrideCreator) {
        int rendererIndex = getRendererIndex(i);
        MappingTrackSelector.MappedTrackInfo currentMappedTrackInfo = this.trackSelector.getCurrentMappedTrackInfo();
        if (currentMappedTrackInfo != null) {
            TrackGroupArray trackGroups = currentMappedTrackInfo.getTrackGroups(rendererIndex);
            for (int i2 = 0; i2 < trackGroups.length; i2++) {
                TrackSelectionOverrides.TrackSelectionOverride trackSelectionOverrideCreate = trackSelectionOverrideCreator.create(trackGroups, i2, this.trackSelector.getParameters());
                if (trackSelectionOverrideCreate != TrackSelectionOverrideCreator.EMPTY_TRACK_SELECTION_OVERRIDES) {
                    TrackSelectionOverrides.Builder builder = new TrackSelectionOverrides.Builder();
                    builder.addOverride(trackSelectionOverrideCreate);
                    TrackSelectionOverrides trackSelectionOverridesBuild = builder.build();
                    DefaultTrackSelector defaultTrackSelector = this.trackSelector;
                    defaultTrackSelector.setParameters(defaultTrackSelector.buildUponParameters().setTrackSelectionOverrides(trackSelectionOverridesBuild));
                }
            }
        }
    }

    public String getSelectedAudioLanguage() {
        if (this.trackGroupInfos != null) {
            Format selectedFormat = getSelectedFormat(1);
            if (selectedFormat != null) {
                String audioString = getAudioString(selectedFormat, this.deliveryType, true);
                if (this.mAudioTracksMap.containsValue(audioString)) {
                    return audioString;
                }
                if (this.deliveryType == DeliveryType.HLS) {
                    return selectedFormat.label;
                }
                if (this.deliveryType == DeliveryType.DASH) {
                    return selectedFormat.language;
                }
            }
        } else if (this.trackSelections != null) {
            ExoTrackSelection exoTrackSelection = (ExoTrackSelection) this.trackSelections.get(getRendererIndex(1));
            if (exoTrackSelection != null) {
                return this.mFormatTracksMap.get(exoTrackSelection.getSelectedFormat().f331id);
            }
        }
        return this.mAudioTracksMap.isEmpty() ? "" : this.mAudioTracksMap.get(0);
    }

    /* JADX WARN: Code restructure failed: missing block: B:28:0x000a, code lost:
    
        continue;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private com.google.android.exoplayer2.Format getSelectedFormat(int r6) {
        /*
            r5 = this;
            com.google.common.collect.ImmutableList<com.google.android.exoplayer2.TracksInfo$TrackGroupInfo> r5 = r5.trackGroupInfos
            r0 = 0
            if (r5 != 0) goto L6
            return r0
        L6:
            com.google.common.collect.UnmodifiableIterator r5 = r5.iterator()
        La:
            boolean r1 = r5.hasNext()
            if (r1 == 0) goto L3b
            java.lang.Object r1 = r5.next()
            com.google.android.exoplayer2.TracksInfo$TrackGroupInfo r1 = (com.google.android.exoplayer2.TracksInfo.TrackGroupInfo) r1
            int r2 = r1.getTrackType()
            if (r2 != r6) goto La
            boolean r2 = r1.isSelected()
            if (r2 == 0) goto La
            com.google.android.exoplayer2.source.TrackGroup r2 = r1.getTrackGroup()
            int r3 = r2.length
            int r3 = r3 + (-1)
        L2a:
            r4 = -1
            if (r3 <= r4) goto La
            boolean r4 = r1.isTrackSelected(r3)
            if (r4 == 0) goto L38
            com.google.android.exoplayer2.Format r5 = r2.getFormat(r3)
            return r5
        L38:
            int r3 = r3 + (-1)
            goto L2a
        L3b:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.render.TrackSelectorHelper.getSelectedFormat(int):com.google.android.exoplayer2.Format");
    }

    @Deprecated
    public void updateTracksSelectionArray(TrackSelectionArray trackSelectionArray) {
        this.trackSelections = trackSelectionArray;
    }

    public void updateTracksGroupInfos(ImmutableList<TracksInfo.TrackGroupInfo> immutableList) {
        if (immutableList != null) {
            this.trackGroupInfos = ImmutableList.copyOf((Collection) immutableList);
        }
    }

    public void enableTrack(int i) {
        DefaultTrackSelector.ParametersBuilder parametersBuilderBuildUponParameters = this.trackSelector.buildUponParameters();
        int rendererIndex = getRendererIndex(i);
        parametersBuilderBuildUponParameters.setRendererDisabled(rendererIndex, false);
        MappingTrackSelector.MappedTrackInfo currentMappedTrackInfo = this.trackSelector.getCurrentMappedTrackInfo();
        if (currentMappedTrackInfo != null) {
            parametersBuilderBuildUponParameters.setTrackSelectionOverrides(generateTrackSelectionOverrides(currentMappedTrackInfo.getTrackGroups(rendererIndex)));
        }
        this.trackSelector.setParameters(parametersBuilderBuildUponParameters);
    }

    public void disableTrack(int i) {
        DefaultTrackSelector defaultTrackSelector = this.trackSelector;
        defaultTrackSelector.setParameters(defaultTrackSelector.buildUponParameters().setRendererDisabled(getRendererIndex(i), true));
    }

    public Map<Integer, String> getAudioTracksIndexMap(Context context, DeliveryType deliveryType, boolean z) {
        Format format;
        this.mAudioTracksMap.clear();
        this.deliveryType = deliveryType;
        if (this.trackSelector.getCurrentMappedTrackInfo() == null) {
            return Collections.emptyMap();
        }
        TrackGroupArray trackGroups = this.trackSelector.getCurrentMappedTrackInfo().getTrackGroups(getRendererIndex(1));
        int i = trackGroups == null ? 0 : trackGroups.length;
        if (i == 0) {
            return Collections.emptyMap();
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        LinkedHashMap linkedHashMap2 = new LinkedHashMap();
        for (int i2 = 0; i2 < i; i2++) {
            TrackGroup trackGroup = trackGroups.get(i2);
            if (trackGroup != null && trackGroup.length > 0) {
                if (z) {
                    int i3 = 0;
                    while (true) {
                        if (i3 >= trackGroup.length) {
                            format = null;
                            break;
                        }
                        format = trackGroup.getFormat(i3);
                        if (isFormatOffline(context, format)) {
                            break;
                        }
                        i3++;
                    }
                } else {
                    format = trackGroup.getFormat(0);
                }
                if (format != null) {
                    linkedHashMap2.put(Integer.valueOf(i2), format);
                    linkedHashMap.put(Integer.valueOf(i2), getAudioString(format, deliveryType, false));
                }
            }
        }
        saveFormatsInTracksMap(deliveryType, false);
        if (linkedHashMap.size() > 1) {
            ArrayList arrayList = new ArrayList(linkedHashMap.keySet());
            ArrayList arrayList2 = new ArrayList(linkedHashMap.values());
            int i4 = 0;
            while (i4 < arrayList2.size()) {
                String str = (String) arrayList2.get(i4);
                int i5 = i4 + 1;
                boolean z2 = false;
                for (int i6 = i5; i6 < arrayList2.size(); i6++) {
                    if (str.compareTo((String) arrayList2.get(i6)) == 0) {
                        int iIntValue = ((Integer) arrayList.get(i6)).intValue();
                        linkedHashMap.put(Integer.valueOf(iIntValue), getAudioString((Format) linkedHashMap2.get(Integer.valueOf(iIntValue)), deliveryType, true));
                        saveFormatsInTracksMap(deliveryType, true);
                        z2 = true;
                    }
                }
                if (z2) {
                    int iIntValue2 = ((Integer) arrayList.get(i4)).intValue();
                    linkedHashMap.put(Integer.valueOf(iIntValue2), getAudioString((Format) linkedHashMap2.get(Integer.valueOf(iIntValue2)), deliveryType, true));
                }
                i4 = i5;
            }
        }
        this.mAudioTracksMap.putAll(linkedHashMap);
        return linkedHashMap;
    }

    private void saveFormatsInTracksMap(DeliveryType deliveryType, boolean z) {
        TrackGroupArray trackGroups = this.trackSelector.getCurrentMappedTrackInfo().getTrackGroups(getRendererIndex(1));
        for (int i = 0; i < trackGroups.length; i++) {
            TrackGroup trackGroup = trackGroups.get(i);
            for (int i2 = 0; i2 < trackGroup.length; i2++) {
                Format format = trackGroup.getFormat(i2);
                this.mFormatTracksMap.put(format.f331id, getAudioString(format, deliveryType, z));
            }
        }
    }

    private String getAudioString(Format format, DeliveryType deliveryType, boolean z) {
        StringBuilder sb = new StringBuilder();
        if (deliveryType == DeliveryType.HLS) {
            sb.append(format.label);
        } else {
            sb.append(format.language);
            if (z) {
                sb.append(" (");
                sb.append(MediaSourceUtil.getBrightcoveRoleValue(format.roleFlags));
                sb.append(")");
            }
        }
        return sb.toString();
    }

    public int getRendererIndex(int i) {
        MappingTrackSelector.MappedTrackInfo currentMappedTrackInfo = this.trackSelector.getCurrentMappedTrackInfo();
        if (currentMappedTrackInfo != null) {
            for (int i2 = 0; i2 < currentMappedTrackInfo.getRendererCount(); i2++) {
                if (this.player.getRendererType(i2) == i) {
                    return i2;
                }
            }
        }
        return -1;
    }

    public List<Format> findOfflineFormatList(Context context, List<Format> list) {
        ArrayList arrayList = new ArrayList();
        for (Format format : list) {
            if (isFormatOffline(context, format)) {
                arrayList.add(format);
            }
        }
        return arrayList;
    }

    private boolean isFormatOffline(Context context, Format format) {
        OfflineStoreManager offlineStoreManager = OfflineStoreManager.getInstance(context);
        String strFindRenditionUrl = MediaSourceUtil.findRenditionUrl(this.player.getCurrentManifest(), MediaSourceUtil.findTrackType(format), format);
        return (TextUtils.isEmpty(strFindRenditionUrl) || offlineStoreManager.findOfflineAssetUri(Uri.parse(strFindRenditionUrl)) == null) ? false : true;
    }
}
