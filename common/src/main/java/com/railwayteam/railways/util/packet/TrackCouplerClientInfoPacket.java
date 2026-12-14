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

package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.coupling.coupler.TrackCouplerBlockEntity;
import com.railwayteam.railways.content.coupling.coupler.TrackCouplerBlockEntity.ClientInfo;
import com.railwayteam.railways.registry.CRPackets;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public record TrackCouplerClientInfoPacket(BlockPos blockPos, TrackCouplerBlockEntity.ClientInfo info) implements ClientboundPacketPayload {
    public static final StreamCodec<RegistryFriendlyByteBuf, TrackCouplerClientInfoPacket> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, TrackCouplerClientInfoPacket::blockPos,
        ClientInfo.STREAM_CODEC, TrackCouplerClientInfoPacket::info,
        TrackCouplerClientInfoPacket::new
    );

    public TrackCouplerClientInfoPacket(TrackCouplerBlockEntity te) {
        this(te.getBlockPos(), te.getClientInfo());
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        Level level = player.level;
        if (level != null) {
            BlockEntity te = level.getBlockEntity(blockPos);
            if (te instanceof TrackCouplerBlockEntity couplerTile)
                couplerTile.setClientInfo(info);
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.TRACK_COUPLER_CLIENT_INFO;
    }
}
