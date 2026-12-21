/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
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

package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.schedule.StationLimit;
import com.railwayteam.railways.mixin_interfaces.ILimited;
import com.railwayteam.railways.registry.CRPackets;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.graph.TrackGraphLocation;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public class StationEditLimitPacket extends BlockEntityConfigurationPacket<StationBlockEntity> {
    public static final StreamCodec<ByteBuf, StationEditLimitPacket> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, packet -> packet.pos,
        StationLimit.STREAM_CODEC, packet -> packet.limit,
        StationEditLimitPacket::new
    );

    private final StationLimit limit;

    public StationEditLimitPacket(BlockPos pos, StationLimit limit) {
        super(pos);
        this.limit = limit;
    }

    @Override
    protected void applySettings(ServerPlayer player, StationBlockEntity be) {
        GlobalStation station = be.getStation();
        TrackGraphLocation graphLocation = be.edgePoint.determineGraphLocation();
        if (station instanceof ILimited limited && graphLocation != null && limit != limited.railways$getStationLimit()) {
            limited.railways$setStationLimit(limit);
            Create.RAILWAYS.sync.pointAdded(graphLocation.graph, station);
            Create.RAILWAYS.markTracksDirty();
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.STATION_EDIT_LIMIT;
    }
}
