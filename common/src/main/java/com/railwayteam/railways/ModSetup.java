/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2025 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.railwayteam.railways;

import com.railwayteam.railways.compat.tracks.mods.BiomesOPlentyTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.BlueSkiesTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.BygTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.DreamsAndDesiresTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.HexCastingTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.NaturesSpiritTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.QuarkTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.TFCTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.TwilightForestTrackCompat;
import com.railwayteam.railways.content.custom_tracks.casing.CasingCollisionUtils;
import com.railwayteam.railways.registry.CRArmorMaterials;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBlockSetTypes;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.railwayteam.railways.registry.CRContainerTypes;
import com.railwayteam.railways.registry.CRCreativeModeTabs;
import com.railwayteam.railways.registry.CRDataComponents;
import com.railwayteam.railways.registry.CRDataFixers;
import com.railwayteam.railways.registry.CRDisplaySources;
import com.railwayteam.railways.registry.CRDisplayTargets;
import com.railwayteam.railways.registry.CREdgePointTypes;
import com.railwayteam.railways.registry.CREntities;
import com.railwayteam.railways.registry.CRExtraRegistration;
import com.railwayteam.railways.registry.CRFluids;
import com.railwayteam.railways.registry.CRInteractionBehaviours;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.registry.CRPalettes;
import com.railwayteam.railways.registry.CRPortalTracks;
import com.railwayteam.railways.registry.CRSchedule;
import com.railwayteam.railways.registry.CRSounds;
import com.railwayteam.railways.registry.CRSpriteShifts;
import com.railwayteam.railways.registry.CRTags;
import com.railwayteam.railways.registry.CRTrackMaterials;

import dev.architectury.injectables.annotations.ExpectPlatform;

public class ModSetup {

    @ExpectPlatform
    public static void useBaseTab() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void useTracksTab() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void usePalettesTab() {
        throw new AssertionError();
    }

    public static void register() {
        useBaseTab();
        CRBlockSetTypes.register();
        CRTrackMaterials.register();
        CRBogeyStyles.register();
        CRCreativeModeTabs.register();
        CRItems.register();
        CRFluids.register();
        CRSpriteShifts.register();
        CRDisplaySources.register();
        CRDisplayTargets.register();
        CRBlockEntities.register();
        CRBlocks.register();
        Railways.platformBasedRegistration();
        CRPalettes.register();
        CRContainerTypes.register();
        CREntities.register();
        CRSounds.register();
        CRTags.register();
        CRDataComponents.register();
        CRArmorMaterials.register();
        CREdgePointTypes.register();
        CRSchedule.register();
        CRDataFixers.register();
        CRExtraRegistration.register();
        CasingCollisionUtils.register();
        CRInteractionBehaviours.register();
        CRPortalTracks.register();

        // Compat
        useTracksTab();
        HexCastingTrackCompat.register();
        BygTrackCompat.register();
        BlueSkiesTrackCompat.register();
        TwilightForestTrackCompat.register();
        BiomesOPlentyTrackCompat.register();
        NaturesSpiritTrackCompat.register();
        DreamsAndDesiresTrackCompat.register();
        QuarkTrackCompat.register();
        TFCTrackCompat.register();
    }
}
