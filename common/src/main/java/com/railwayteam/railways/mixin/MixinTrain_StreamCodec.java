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

package com.railwayteam.railways.mixin;

import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.mixin_interfaces.IHandcarTrain;
import com.simibubi.create.content.trains.entity.Train;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

@Mixin(value = Train.class, priority = 523)
// random priority to ensure consistent order if another mod changes packets as well
public class MixinTrain_StreamCodec {
    @WrapOperation(method = "<clinit>", at = @At(value = "FIELD", target = "Lcom/simibubi/create/content/trains/entity/Train;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;", opcode = Opcodes.PUTSTATIC))
    private static void handcarCodec(StreamCodec<RegistryFriendlyByteBuf, Train> value, Operation<Void> original) {
        original.call(new StreamCodec<RegistryFriendlyByteBuf, Train>() {
            @Override
            public void encode(@NotNull RegistryFriendlyByteBuf buf, @NotNull Train train) {
                value.encode(buf, train);
                buf.writeBoolean(((IHandcarTrain) train).railways$isHandcar());
            }

            @Override
            public @NotNull Train decode(@NotNull RegistryFriendlyByteBuf buf) {
                Train train = value.decode(buf);
                ((IHandcarTrain) train).railways$setHandcar(buf.readBoolean());
                return train;
            }
        });
    }
}
