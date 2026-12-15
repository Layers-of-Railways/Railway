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

package com.railwayteam.railways.content.conductor.whistle;

import org.jetbrains.annotations.NotNull;

import com.mojang.serialization.MapCodec;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRShapes;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ConductorWhistleFlagBlock extends Block implements IBE<ConductorWhistleFlagBlockEntity> {
    public static final MapCodec<ConductorWhistleFlagBlock> CODEC = simpleCodec(ConductorWhistleFlagBlock::new);

    public ConductorWhistleFlagBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public Class<ConductorWhistleFlagBlockEntity> getBlockEntityClass() {
        return ConductorWhistleFlagBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ConductorWhistleFlagBlockEntity> getBlockEntityType() {
        return CRBlockEntities.CONDUCTOR_WHISTLE_FLAG.get();
    }

    @Override
    protected void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        IBE.onRemove(pState, pLevel, pPos, pNewState);
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return CRShapes.CONDUCTOR_WHISTLE_FLAG;
    }

    @Override
    protected @NotNull MapCodec<? extends ConductorWhistleFlagBlock> codec() {
        return CODEC;
    }
}
