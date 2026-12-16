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

import java.util.function.Function;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Function8;
import com.railwayteam.railways.mixin_interfaces.IHandcarTrain;
import com.simibubi.create.content.trains.entity.Train;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

@Mixin(value = Train.class, priority = 523)
// random priority to ensure consistent order if another mod changes packets as well
public class MixinTrain_StreamCodec {
    @SuppressWarnings("unchecked")
    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/codecs/stream/CatnipLargerStreamCodecs;composite(Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lcom/mojang/datafixers/util/Function8;)Lnet/minecraft/network/codec/StreamCodec;"))
    private static <B, C, T1, T2, T3, T4, T5, T6, T7, T8> StreamCodec<B, C> handcarCodec(
        StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
        StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
        StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
        StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
        StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
        StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
        StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
        StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
        Function8<T1, T2, T3, T4, T5, T6, T7, T8, C> factory,
        Operation<StreamCodec<B, C>> original
    ) {
        final StreamCodec<RegistryFriendlyByteBuf, Train> value = (StreamCodec<RegistryFriendlyByteBuf, Train>) original.call(
            codec1, getter1,
            codec2, getter2,
            codec3, getter3,
            codec4, getter4,
            codec5, getter5,
            codec6, getter6,
            codec7, getter7,
            codec8, getter8,
            factory
        );
        return (StreamCodec<B, C>) new StreamCodec<RegistryFriendlyByteBuf, Train>() {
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
        };
    }
}
