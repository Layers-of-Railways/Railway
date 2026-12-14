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

import java.util.UUID;

import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.util.DevCapeUtils;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ConfigureDevCapeS2CPacket(UUID uuid, boolean useDevCape) implements ClientboundPacketPayload {
    public static final StreamCodec<ByteBuf, ConfigureDevCapeS2CPacket> STREAM_CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, ConfigureDevCapeS2CPacket::uuid,
        ByteBufCodecs.BOOL, ConfigureDevCapeS2CPacket::useDevCape,
        ConfigureDevCapeS2CPacket::new
    );

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        DevCapeUtils.usageStatusClientside.put(uuid, useDevCape);
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.CONFIGURE_DEV_CAPE_S2C;
    }
}
