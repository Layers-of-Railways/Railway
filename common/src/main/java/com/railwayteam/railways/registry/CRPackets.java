/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2024 The Railways Team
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

package com.railwayteam.railways.registry;

import java.util.Locale;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.conductor.toolbox.MountedToolboxDisposeAllPacket;
import com.railwayteam.railways.content.conductor.toolbox.MountedToolboxEquipPacket;
import com.railwayteam.railways.content.custom_tracks.casing.SlabUseOnCurvePacket;
import com.railwayteam.railways.util.packet.AddTrainEndPacket;
import com.railwayteam.railways.util.packet.BogeyStyleSelectionPacket;
import com.railwayteam.railways.util.packet.CameraMoveC2SPacket;
import com.railwayteam.railways.util.packet.CameraMoveS2CPacket;
import com.railwayteam.railways.util.packet.CarriageContraptionEntityUpdatePacket;
import com.railwayteam.railways.util.packet.ChopTrainEndPacket;
import com.railwayteam.railways.util.packet.ConfigureDevCapeC2SPacket;
import com.railwayteam.railways.util.packet.ConfigureDevCapeS2CPacket;
import com.railwayteam.railways.util.packet.CurvedTrackHandcarPlacementPacket;
import com.railwayteam.railways.util.packet.DismountCameraPacket;
import com.railwayteam.railways.util.packet.JukeboxCartPacket;
import com.railwayteam.railways.util.packet.ModVersionPacket;
import com.railwayteam.railways.util.packet.MountedToolboxSyncPacket;
import com.railwayteam.railways.util.packet.OverridableSignalPacket;
import com.railwayteam.railways.util.packet.SetCameraViewPacket;
import com.railwayteam.railways.util.packet.ShadowTrainRestorePacket;
import com.railwayteam.railways.util.packet.SpyConductorInteractPacket;
import com.railwayteam.railways.util.packet.StationEditLimitPacket;
import com.railwayteam.railways.util.packet.SwitchDataUpdatePacket;
import com.railwayteam.railways.util.packet.TagCycleSelectionPacket;
import com.railwayteam.railways.util.packet.TrackCouplerClientInfoPacket;

import net.createmod.catnip.net.base.BasePacketPayload;
import net.createmod.catnip.net.base.BasePacketPayload.PacketTypeProvider;
import net.createmod.catnip.net.base.CatnipPacketRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public enum CRPackets implements PacketTypeProvider {
    // C2S
    MOUNTED_TOOLBOX_DISPOSE_ALL(MountedToolboxDisposeAllPacket.class, MountedToolboxDisposeAllPacket.STREAM_CODEC),
    MOUNTED_TOOLBOX_EQUIP(MountedToolboxEquipPacket.class, MountedToolboxEquipPacket.STREAM_CODEC),
    SLAB_USE_ON_CURVE(SlabUseOnCurvePacket.class, SlabUseOnCurvePacket.STREAM_CODEC),
    BOGEY_STYLE_SELECTION(BogeyStyleSelectionPacket.class, BogeyStyleSelectionPacket.STREAM_CODEC),
    DISMOUNT_CAMERA(DismountCameraPacket.class, DismountCameraPacket.STREAM_CODEC),
    CAMERA_MOVE_C2S(CameraMoveC2SPacket.class, CameraMoveC2SPacket.STREAM_CODEC),
    SPY_CONDUCTOR_INTERACT(SpyConductorInteractPacket.class, SpyConductorInteractPacket.STREAM_CODEC),
    CONFIGURE_DEV_CAPE_C2S(ConfigureDevCapeC2SPacket.class, ConfigureDevCapeC2SPacket.STREAM_CODEC),
    TAG_CYCLE_SELECTION(TagCycleSelectionPacket.class, TagCycleSelectionPacket.STREAM_CODEC),
    CURVED_TRACK_HANDCAR_PLACEMENT(CurvedTrackHandcarPlacementPacket.class, CurvedTrackHandcarPlacementPacket.STREAM_CODEC),
    STATION_EDIT_LIMIT(StationEditLimitPacket.class, StationEditLimitPacket.STREAM_CODEC),

    // S2C
    JUKEBOX_CART(JukeboxCartPacket.class, JukeboxCartPacket.STREAM_CODEC),
    MOUNTED_TOOLBOX_SYNC(MountedToolboxSyncPacket.class, MountedToolboxSyncPacket.STREAM_CODEC),
    MOD_VERSION(ModVersionPacket.class, ModVersionPacket.STREAM_CODEC),
    CARRIAGE_CONTRAPTION_ENTITY_UPDATE(CarriageContraptionEntityUpdatePacket.class, CarriageContraptionEntityUpdatePacket.STREAM_CODEC),
    CHOP_TRAIN_END(ChopTrainEndPacket.class, ChopTrainEndPacket.STREAM_CODEC),
    ADD_TRAIN_END(AddTrainEndPacket.class, AddTrainEndPacket.STREAM_CODEC),
    TRACK_COUPLER_CLIENT_INFO(TrackCouplerClientInfoPacket.class, TrackCouplerClientInfoPacket.STREAM_CODEC),
    OVERRIDABLE_SIGNAL(OverridableSignalPacket.class, OverridableSignalPacket.STREAM_CODEC),
    SWITCH_DATA_UPDATE(SwitchDataUpdatePacket.class, SwitchDataUpdatePacket.STREAM_CODEC),
    SET_CAMERA_VIEW(SetCameraViewPacket.class, SetCameraViewPacket.STREAM_CODEC),
    CAMERA_MOVE_S2C(CameraMoveS2CPacket.class, CameraMoveS2CPacket.STREAM_CODEC),
    CONFIGURE_DEV_CAPE_S2C(ConfigureDevCapeS2CPacket.class, ConfigureDevCapeS2CPacket.STREAM_CODEC),
    SHADOW_TRAIN_RESTORE(ShadowTrainRestorePacket.class, ShadowTrainRestorePacket.STREAM_CODEC)
    ;

    private final CatnipPacketRegistry.PacketType<?> type;

    <T extends BasePacketPayload> CRPackets(Class<T> clazz, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        String name = this.name().toLowerCase(Locale.ROOT);
        this.type = new CatnipPacketRegistry.PacketType<>(
            new CustomPacketPayload.Type<>(Railways.asResource(name)),
            clazz, codec
        );
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> getType() {
        return (CustomPacketPayload.Type<T>) this.type.type();
    }

    public static void register() {
        CatnipPacketRegistry packetRegistry = new CatnipPacketRegistry(Railways.MOD_ID, 15); // increment version on changes
        for (CRPackets packet : CRPackets.values()) {
            packetRegistry.registerPacket(packet.type);
        }
        packetRegistry.registerAllPackets();
    }
}
