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

import com.railwayteam.railways.content.conductor.ConductorEntity;

import com.railwayteam.railways.registry.CRPackets;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;

public record CameraMoveS2CPacket(int id, ServerboundMovePlayerPacket.PosRot packet) implements ClientboundPacketPayload {
    public static final StreamCodec<FriendlyByteBuf, CameraMoveS2CPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, CameraMoveS2CPacket::id,
        ServerboundMovePlayerPacket.PosRot.STREAM_CODEC, CameraMoveS2CPacket::packet,
        CameraMoveS2CPacket::new
    );

    public CameraMoveS2CPacket(ConductorEntity entity, ServerboundMovePlayerPacket.PosRot packet) {
        this(entity.getId(), packet);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(id) instanceof ConductorEntity conductor && mc.cameraEntity == conductor) {
//            conductor.absMoveTo(packet.getX(mc.cameraEntity.getX()), packet.getY(mc.cameraEntity.getY()), packet.getZ(mc.cameraEntity.getZ()), packet.getYRot(mc.cameraEntity.getYRot()), packet.getXRot(mc.cameraEntity.getXRot()));
            double d0 = packet.getX(conductor.getX());
            double d1 = packet.getY(conductor.getY());
            double d2 = packet.getZ(conductor.getZ());
            conductor.syncPacketPositionCodec(d0, d1, d2);
            if (true) {
                conductor.setPos(d0, d1, d2);
                float f = Mth.wrapDegrees(packet.getYRot(conductor.getYRot()));
                float f1 = Mth.wrapDegrees(packet.getXRot(conductor.getXRot()));
                conductor.lerpTo(d0, d1, d2, f, f1, 3);
                conductor.setOnGround(packet.isOnGround());
            }
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.CAMERA_MOVE_S2C;
    }
}
