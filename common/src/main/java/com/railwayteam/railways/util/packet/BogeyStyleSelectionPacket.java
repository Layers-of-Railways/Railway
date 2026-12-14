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

package com.railwayteam.railways.util.packet;

import java.util.Optional;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.railwayteam.railways.content.bogey_menu.handler.BogeyMenuHandlerServer;
import com.railwayteam.railways.registry.CRPackets;
import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.bogey.BogeyStyle;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record BogeyStyleSelectionPacket(@NotNull BogeyStyle style, @Nullable BogeySize size) implements ServerboundPacketPayload {
    private static final StreamCodec<ByteBuf, BogeyStyle> STYLE_CODEC = ResourceLocation.STREAM_CODEC.map(
        loc -> AllBogeyStyles.BOGEY_STYLES.getOrDefault(loc, AllBogeyStyles.STANDARD),
        style -> style.id
    );

    private static final StreamCodec<ByteBuf, @Nullable BogeySize> SIZE_CODEC = ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC)
        .map(
            l -> l.flatMap(loc ->
                BogeySizes.allSortedIncreasing()
                    .stream()
                    .filter(s -> s.id().equals(loc))
                    .findFirst()).orElse(null),
            s -> s != null ? Optional.of(s.id()) : Optional.empty()
        );

    public static final StreamCodec<ByteBuf, BogeyStyleSelectionPacket> STREAM_CODEC = StreamCodec.composite(
        STYLE_CODEC, BogeyStyleSelectionPacket::style,
        SIZE_CODEC, BogeyStyleSelectionPacket::size,
        BogeyStyleSelectionPacket::new
    );

    public BogeyStyleSelectionPacket(@NotNull BogeyStyle style) {
        this(style, null);
    }

    @Override
    public void handle(ServerPlayer sender) {
        BogeyMenuHandlerServer.addStyle(sender.getUUID(), Pair.of(style, size));
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.BOGEY_STYLE_SELECTION;
    }
}
