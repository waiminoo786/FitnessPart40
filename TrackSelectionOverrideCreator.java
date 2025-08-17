package com.brightcove.player.render;

import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.TrackSelectionOverrides;
import java.util.Collections;

/* loaded from: classes2.dex */
public interface TrackSelectionOverrideCreator {
    public static final TrackSelectionOverrides.TrackSelectionOverride EMPTY_TRACK_SELECTION_OVERRIDES = new TrackSelectionOverrides.TrackSelectionOverride(null, Collections.emptyList());
    public static final TrackSelectionOverrideCreator EMPTY = new TrackSelectionOverrideCreator() { // from class: com.brightcove.player.render.TrackSelectionOverrideCreator$$ExternalSyntheticLambda0
        @Override // com.brightcove.player.render.TrackSelectionOverrideCreator
        public final TrackSelectionOverrides.TrackSelectionOverride create(TrackGroupArray trackGroupArray, int i, DefaultTrackSelector.Parameters parameters) {
            return TrackSelectionOverrideCreator.EMPTY_TRACK_SELECTION_OVERRIDES;
        }
    };

    TrackSelectionOverrides.TrackSelectionOverride create(TrackGroupArray trackGroupArray, int i, DefaultTrackSelector.Parameters parameters);
}
