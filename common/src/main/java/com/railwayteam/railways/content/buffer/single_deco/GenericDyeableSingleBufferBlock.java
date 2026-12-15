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

package com.railwayteam.railways.content.buffer.single_deco;

import javax.annotation.ParametersAreNonnullByDefault;

import com.mojang.serialization.MapCodec;
import com.tterrag.registrate.util.nullness.NonNullFunction;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class GenericDyeableSingleBufferBlock extends AbstractDyeableSingleBufferBlock {
    protected final VoxelShaper shaper;

    // this will need a better solution at some point, but this will have to do for now
    private final MapCodec<GenericDyeableSingleBufferBlock> codec;

    public GenericDyeableSingleBufferBlock(Properties properties, VoxelShaper shaper) {
        super(properties);
        this.shaper = shaper;
        this.codec = simpleCodec(createFactory(shaper));
    }

    public static NonNullFunction<Properties, GenericDyeableSingleBufferBlock> createFactory(VoxelShaper shaper) {
        return properties -> new GenericDyeableSingleBufferBlock(properties, shaper);
    }

    @Override
    protected BlockState cycleStyle(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    @Override
    protected VoxelShaper getShaper(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shaper;
    }

    @Override
    protected MapCodec<? extends AbstractDyeableSingleBufferBlock> codec() {
        return codec;
    }
}
