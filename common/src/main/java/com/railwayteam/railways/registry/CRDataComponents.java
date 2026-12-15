/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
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

package com.railwayteam.railways.registry;

import java.util.UUID;
import java.util.function.UnaryOperator;

import com.mojang.serialization.Codec;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.palettes.PalettesColor;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentType.Builder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;

public class CRDataComponents {
    // for remote lens and conductor whistle, replaces "SelectedConductor"
    public static final DataComponentType<UUID> SELECTED_CONDUCTOR = register(
        "selected_conductor",
        b -> b.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC)
    );

    // for conductor whistle, replaces "SelectedTrain"
    public static final DataComponentType<UUID> SELECTED_TRAIN = register(
        "selected_train",
        b -> b.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC)
    );

    // for conductor whistle, replaces "SelectedColor"
    public static final DataComponentType<Byte> SELECTED_COLOR = register(
        "selected_conductor_color",
        b -> b.persistent(Codec.BYTE).networkSynchronized(ByteBufCodecs.BYTE)
    );

    public static final DataComponentType<PalettesColor> PAINT_COLOR = register(
        "paint_color",
        b -> b.persistent(PalettesColor.CODEC).networkSynchronized(PalettesColor.STREAM_CODEC)
    );

    // for paint pitchers, replaces "FillLevel"
    public static final DataComponentType<Integer> FILL_LEVEL = register(
        "fill_level",
        b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
    );

    // for shadow-realm wrenches, replaces "ShadowHammer"
    public static final DataComponentType<Unit> SHADOW_HAMMER = register(
        "shadow_hammer",
        b -> b.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
    );

    private static <T> DataComponentType<T> register(String name, UnaryOperator<Builder<T>> builder) {
        DataComponentType<T> type = builder.apply(DataComponentType.builder()).build();
        register(name, type);
        return type;
    }

    @ExpectPlatform
    public static <T> void register(String name, DataComponentType<T> type) {
        throw new AssertionError();
    }

    public static void register() {
        Railways.LOGGER.info("Registering data components for " + Railways.NAME);
    }
}
