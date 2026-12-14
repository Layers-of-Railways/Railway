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

import com.railwayteam.railways.mixin.AccessorTrain;
import com.railwayteam.railways.registry.CRPackets;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.trains.entity.Train;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;

public record ChopTrainEndPacket(UUID trainId, int numberOfCarriages, boolean doubleEnded) implements ClientboundPacketPayload {
    public static final StreamCodec<ByteBuf, ChopTrainEndPacket> STREAM_CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, ChopTrainEndPacket::trainId,
        ByteBufCodecs.VAR_INT, ChopTrainEndPacket::numberOfCarriages,
        ByteBufCodecs.BOOL, ChopTrainEndPacket::doubleEnded,
        ChopTrainEndPacket::new
    );

    public ChopTrainEndPacket(Train train, int numberOfCarriages, boolean doubleEnded) {
        this(train.id, numberOfCarriages, doubleEnded);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        Level level = player.level;
        if (level != null) {
            Train train = CreateClient.RAILWAYS.trains.get(trainId);
            if (train != null) {
                for (int i = 0; i < numberOfCarriages; i++) {
                    train.carriages.removeLast();
                    train.carriageSpacing.removeLast();
                }
                double[] originalStress = ((AccessorTrain) train).railways$getStress();
                double[] newStress = new double[originalStress.length - numberOfCarriages];
                System.arraycopy(originalStress, 0, newStress, 0, newStress.length);
                ((AccessorTrain) train).railways$setStress(newStress);
                train.doubleEnded = doubleEnded;
            }
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.CHOP_TRAIN_END;
    }
}
