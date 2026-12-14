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

import com.railwayteam.railways.mixin.AccessorCarriageContraptionEntity;
import com.railwayteam.railways.mixin_interfaces.IUpdateCount;
import com.railwayteam.railways.registry.CRPackets;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public record CarriageContraptionEntityUpdatePacket(int id, int carriageIndex, UUID trainId) implements ClientboundPacketPayload {
    public static final StreamCodec<ByteBuf, CarriageContraptionEntityUpdatePacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, CarriageContraptionEntityUpdatePacket::id,
        ByteBufCodecs.VAR_INT, CarriageContraptionEntityUpdatePacket::carriageIndex,
        UUIDUtil.STREAM_CODEC, CarriageContraptionEntityUpdatePacket::trainId,
        CarriageContraptionEntityUpdatePacket::new
    );

    public CarriageContraptionEntityUpdatePacket(CarriageContraptionEntity target, Train train) {
        this(target.getId(), target.carriageIndex, train.id);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        Level level = player.level;
        if (level != null) {
            Entity target = level.getEntity(this.id);
            if (target instanceof CarriageContraptionEntity cce) {
                cce.trainId = trainId;
                ((AccessorCarriageContraptionEntity) cce).railways$setCarriage(null);
                cce.carriageIndex = carriageIndex;
                ((AccessorCarriageContraptionEntity) cce).railways$bindCarriage();
                ((IUpdateCount) cce).railways$markUpdate();
            }
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.CARRIAGE_CONTRAPTION_ENTITY_UPDATE;
    }
}
