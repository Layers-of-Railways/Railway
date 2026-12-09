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

package com.railwayteam.railways.compat.tracks;

import static com.railwayteam.railways.base.data.CRTagGen.addOptionalTag;

import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

import org.jetbrains.annotations.ApiStatus;

import com.google.common.collect.ImmutableSet;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.custom_tracks.CustomTrackBlockStateGenerator;
import com.railwayteam.railways.content.custom_tracks.gen_template.OutputPrefixer;
import com.railwayteam.railways.content.custom_tracks.gen_template.TextureMaps;
import com.railwayteam.railways.content.custom_tracks.gen_template.TrackGenTemplate;
import com.railwayteam.railways.mixin.AccessorTrackMaterialFactory;
import com.railwayteam.railways.multiloader.CommonTags;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockItem;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackMaterialFactory;
import com.simibubi.create.content.trains.track.TrackModel;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullConsumer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public abstract class TrackCompatUtils {

    public static final Set<String> TRACK_COMPAT_MODS = ImmutableSet.of(
        "hexcasting",
        "byg", // Oh The Biomes You'll Go,
        "blue_skies",
        "twilightforest",
        "biomesoplenty",
        "natures_spirit",
        "create_dd", // Dreams 'n' Desires
        "quark",
        "tfc" // TerraFirmaCraft
    );

    public static boolean anyLoaded() {
        if (GenericTrackCompat.isDataGen() || CRConfigs.common().registerMissingTracks.get())
            return true;
        for (String mod : TRACK_COMPAT_MODS) {
            if (Mods.valueOf(mod.toUpperCase(Locale.ROOT)).isLoaded)
                return true;
        }
        return false;
    }

    @ApiStatus.Internal
    public static boolean mixinSkipLootLoading(ResourceLocation resourceLocation) {
        if (resourceLocation.getNamespace().equals(Railways.MOD_ID)) {
            for (String compatMod : TRACK_COMPAT_MODS) {
                if (resourceLocation.getPath().startsWith("blocks/track_" + compatMod)) {
                    return !GenericTrackCompat.get(compatMod).shouldRegisterMissing();
                }
            }
        }
        return false;
    }

    private static final CreateRegistrate REGISTRATE = Railways.registrate();

    public static BlockEntry<TrackBlock> makeTrack(TrackMaterial material) {
        return makeTrack(material, CustomTrackBlockStateGenerator.create(
            OutputPrefixer.COMPAT,
            TrackGenTemplate.DEFAULT,
            TextureMaps.STANDARD.map
        )::generate);
    }

    public static BlockEntry<TrackBlock> makeTrack(TrackMaterial material, boolean hideInCreativeTabs) {
        return makeTrack(material, CustomTrackBlockStateGenerator.create(
            OutputPrefixer.COMPAT,
            TrackGenTemplate.DEFAULT,
            TextureMaps.STANDARD.map
        )::generate, (t) -> {
        }, (p) -> p, hideInCreativeTabs);
    }

    public static BlockEntry<TrackBlock> makeTrack(TrackMaterial material, NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen) {
        return makeTrack(material, blockstateGen, (t) -> {
        });
    }

    public static BlockEntry<TrackBlock> makeTrack(TrackMaterial material, NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen, NonNullConsumer<? super TrackBlock> onRegister) {
        return makeTrack(material, blockstateGen, onRegister, (p) -> p);
    }

    public static BlockEntry<TrackBlock> makeTrack(TrackMaterial material, NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen, Function<BlockBehaviour.Properties, BlockBehaviour.Properties> collectProperties) {
        return makeTrack(material, blockstateGen, (t) -> {
        }, collectProperties);
    }

    public static BlockEntry<TrackBlock> makeTrack(TrackMaterial material, NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen, NonNullConsumer<? super TrackBlock> onRegister, Function<BlockBehaviour.Properties, BlockBehaviour.Properties> collectProperties) {
        return makeTrack(material, blockstateGen, onRegister, collectProperties, false);
    }

    public static BlockEntry<TrackBlock> makeTrack(TrackMaterial material, NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen, NonNullConsumer<? super TrackBlock> onRegister, Function<BlockBehaviour.Properties, BlockBehaviour.Properties> collectProperties, boolean hideInCreativeTabs) {
        String owningMod = material.id.getNamespace();
        String name = "track_" + owningMod + "_" + material.resourceName();

        addOptionalTag(Railways.asResource(name), AllTags.AllBlockTags.TRACKS.tag,
            CommonTags.RELOCATION_NOT_SUPPORTED.forge, CommonTags.RELOCATION_NOT_SUPPORTED.fabric,
            BlockTags.MINEABLE_WITH_PICKAXE); // pickaxe-mineable tag is moved here as Registrate cannot add optional tag in BlockBuilder
        if (material.trackType != CRTrackMaterials.CRTrackType.MONORAIL)
            addOptionalTag(Railways.asResource(name), AllTags.AllBlockTags.GIRDABLE_TRACKS.tag);

        return REGISTRATE.block(name, material::createBlock)
            .initialProperties(SharedProperties::stone)
            .properties(p -> collectProperties.apply(p)
                .mapColor(MapColor.METAL)
                .strength(0.8F)
                .sound(SoundType.METAL)
                .noOcclusion())
            .addLayer(() -> RenderType::cutoutMipped)
            .blockstate(blockstateGen)
            .lang(material.langName + " Train Track")
            .onRegister(onRegister)
            .onRegister(CreateRegistrate.blockModel(() -> TrackModel::new))
            .onRegister(CRTrackMaterials::addToBlockEntityType)
            .item(TrackBlockItem::new)
            .removeTab(hideInCreativeTabs ? null : CreativeModeTabs.SEARCH)
            .model((c, p) -> p.generated(c, ResourceLocation.fromNamespaceAndPath(owningMod, "item/track/track_" + material.resourceName())))
            .build()
            .register();
    }

    public static TrackMaterial buildCompatModels(GenericTrackCompat trackCompat, TrackMaterialFactory factory) {
        String namespace = ((AccessorTrackMaterialFactory) factory).getId().getNamespace();
        String path = ((AccessorTrackMaterialFactory) factory).getId().getPath();
        String prefix = "block/track/compat/" + namespace + "/" + path + "/";

        TrackMaterialFactory materialFactory = factory.customModels(
            () -> () -> PartialModel.of(Railways.asResource(prefix + "tie")),
            () -> () -> PartialModel.of(Railways.asResource(prefix + "segment_left")),
            () -> () -> PartialModel.of(Railways.asResource(prefix + "segment_right"))
        );

        String customLang = trackCompat.getLang(path);
        if (!path.equals(customLang))
            materialFactory.lang(customLang);

        return materialFactory.build();
    }
}
