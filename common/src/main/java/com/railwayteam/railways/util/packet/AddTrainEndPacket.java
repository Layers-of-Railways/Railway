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

public record AddTrainEndPacket(UUID trainId, UUID backTrainId, int middleSpacing, boolean doubleEnded) implements ClientboundPacketPayload {
    public static final StreamCodec<ByteBuf, AddTrainEndPacket> STREAM_CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, AddTrainEndPacket::trainId,
        UUIDUtil.STREAM_CODEC, AddTrainEndPacket::backTrainId,
        ByteBufCodecs.VAR_INT, AddTrainEndPacket::middleSpacing,
        ByteBufCodecs.BOOL, AddTrainEndPacket::doubleEnded,
        AddTrainEndPacket::new
    );

    public AddTrainEndPacket(Train train, Train backTrain, int middleSpacing, boolean doubleEnded) {
        this(train.id, backTrain.id, middleSpacing, doubleEnded);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        Level level = player.level;
        if (level != null) {
            Train train = CreateClient.RAILWAYS.trains.get(trainId);
            Train backTrain = CreateClient.RAILWAYS.trains.get(backTrainId);
            if (train != null && backTrain != null) {
                train.carriages.addAll(backTrain.carriages);
                backTrain.carriages.clear();

                train.carriageSpacing.add(middleSpacing);
                train.carriageSpacing.addAll(backTrain.carriageSpacing);
                backTrain.carriageSpacing.clear();

                double[] newStress = new double[((AccessorTrain) train).railways$getStress().length + ((AccessorTrain) backTrain).railways$getStress().length + 1];
                System.arraycopy(((AccessorTrain) train).railways$getStress(), 0, newStress, 0, ((AccessorTrain) train).railways$getStress().length);
                newStress[((AccessorTrain) train).railways$getStress().length] = 0;
                System.arraycopy(((AccessorTrain) backTrain).railways$getStress(), 0, newStress, ((AccessorTrain) train).railways$getStress().length + 1, ((AccessorTrain) backTrain).railways$getStress().length);
                ((AccessorTrain) train).railways$setStress(newStress);
                train.doubleEnded = doubleEnded;

                train.carriages.forEach(c -> c.setTrain(train));

                CreateClient.RAILWAYS.trains.remove(backTrainId);
            }
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.ADD_TRAIN_END;
    }
}
