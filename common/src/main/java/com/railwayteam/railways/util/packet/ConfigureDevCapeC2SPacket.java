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

import com.railwayteam.railways.multiloader.PlayerSelection;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.util.DevCapeUtils;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public record ConfigureDevCapeC2SPacket(boolean useDevCape) implements ServerboundPacketPayload {
    public static final StreamCodec<ByteBuf, ConfigureDevCapeC2SPacket> STREAM_CODEC = ByteBufCodecs.BOOL.map(
        ConfigureDevCapeC2SPacket::new,
        ConfigureDevCapeC2SPacket::useDevCape
    );

    @Override
    public void handle(ServerPlayer sender) {
        DevCapeUtils.usageStatusServerside.put(sender.getUUID(), useDevCape);

        CRPackets.PACKETS.sendTo(PlayerSelection.all(), new ConfigureDevCapeS2CPacket(sender.getUUID(), useDevCape));
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.CONFIGURE_DEV_CAPE_C2S;
    }
}
