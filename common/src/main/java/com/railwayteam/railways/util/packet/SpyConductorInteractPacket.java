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

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.ConductorPossessionController;

import com.railwayteam.railways.registry.CRPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public record SpyConductorInteractPacket(BlockPos pos) implements ServerboundPacketPayload {
    public static final StreamCodec<ByteBuf, SpyConductorInteractPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
        SpyConductorInteractPacket::new,
        SpyConductorInteractPacket::pos
    );

    @Override
    public void handle(ServerPlayer sender) {
        ConductorEntity conductor;
        if ((conductor = ConductorPossessionController.getPossessingConductor(sender)) != null) {
            conductor.onSpyInteract(pos);
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.SPY_CONDUCTOR_INTERACT;
    }
}
