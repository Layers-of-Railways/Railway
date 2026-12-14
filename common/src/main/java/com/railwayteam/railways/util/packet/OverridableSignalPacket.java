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

import org.jetbrains.annotations.Nullable;

import com.railwayteam.railways.content.distant_signals.IOverridableSignal;
import com.railwayteam.railways.registry.CRPackets;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public record OverridableSignalPacket(
    BlockPos blockPos,
    @Nullable BlockPos signalPos,
    SignalBlockEntity.SignalState signalState,
    int ticks,
    boolean distantSignal
) implements ClientboundPacketPayload {
    public static final StreamCodec<ByteBuf, OverridableSignalPacket> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, OverridableSignalPacket::blockPos,
        CatnipStreamCodecBuilders.nullable(BlockPos.STREAM_CODEC), OverridableSignalPacket::signalPos,
        CatnipStreamCodecBuilders.ofEnum(SignalBlockEntity.SignalState.class), OverridableSignalPacket::signalState,
        ByteBufCodecs.VAR_INT, OverridableSignalPacket::ticks,
        ByteBufCodecs.BOOL, OverridableSignalPacket::distantSignal,
        OverridableSignalPacket::new
    );

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        Level level = player.level;
        if (level != null) {
            BlockEntity te = level.getBlockEntity(blockPos);
            if (te instanceof IOverridableSignal overridableSignal) {
                SignalBlockEntity signalBE = null;
                if (signalPos != null && level.getBlockEntity(signalPos) instanceof SignalBlockEntity signal)
                    signalBE = signal;
                overridableSignal.railways$refresh(signalBE, signalState, ticks, distantSignal);
            }
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.OVERRIDABLE_SIGNAL;
    }
}
