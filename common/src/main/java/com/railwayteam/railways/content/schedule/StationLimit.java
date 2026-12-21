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

package com.railwayteam.railways.content.schedule;

import java.util.Arrays;

import org.jetbrains.annotations.NotNull;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum StationLimit implements StringRepresentable {
    NORMAL("normal", false, false),
    LIMIT("limit", true, false),
    SIGNAL("signal", true, true);

    public static final Codec<StationLimit> CODEC = StringRepresentable.fromEnum(StationLimit::values);
    public static final StreamCodec<ByteBuf, StationLimit> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(StationLimit.class);

    private final String id;

    /** Whether approaching trains should cause a navigation penalty */
    public final boolean limitApproaching;

    /** Whether parked trains in the destination's signal block should cause a navigation penalty */
    public final boolean limitSignalBlock;

    StationLimit(String id, boolean limitApproaching, boolean limitSignalBlock) {
        this.id = id;
        this.limitApproaching = limitApproaching;
        this.limitSignalBlock = limitSignalBlock;
    }

    @Override
    public @NotNull String getSerializedName() {
        return id;
    }

    public static String[] valuesAsString() {
        StationLimit[] values = values();
        return Arrays.stream(values)
            .map(StationLimit::getSerializedName)
            .toList()
            .toArray(new String[values.length]);
    }
}
