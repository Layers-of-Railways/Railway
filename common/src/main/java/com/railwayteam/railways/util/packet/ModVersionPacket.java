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

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.RailwaysBuildInfo;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.events.ClientEvents;
import com.railwayteam.railways.registry.CRPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ModVersionPacket(String version) implements ClientboundPacketPayload {
    public static final StreamCodec<ByteBuf, ModVersionPacket> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(
        ModVersionPacket::new,
        ModVersionPacket::version
    );

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        if (!RailwaysBuildInfo.VERSION.equals(version) && player != null) {
            String msg = "Steam 'n' Rails version mismatch: Server is using version " + version + ", you are using version " + RailwaysBuildInfo.VERSION + ". This may cause problems.";
            Railways.LOGGER.warn(msg);
            player.displayClientMessage(
                Component.literal(msg).withStyle(ChatFormatting.DARK_RED),
                false
            );
        }
        boolean useDevCape = CRConfigs.client().useDevCape.get();
        CatnipServices.NETWORK.sendToServer(new ConfigureDevCapeC2SPacket(useDevCape));
        ClientEvents.previousDevCapeSetting = useDevCape;
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.MOD_VERSION;
    }
}
