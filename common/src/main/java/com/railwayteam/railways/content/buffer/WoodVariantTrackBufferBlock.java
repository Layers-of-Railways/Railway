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

package com.railwayteam.railways.content.buffer;

import javax.annotation.ParametersAreNonnullByDefault;

import com.mojang.serialization.MapCodec;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.util.AdventureUtils;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class WoodVariantTrackBufferBlock extends TrackBufferBlock<WoodVariantTrackBufferBlockEntity> {
    protected WoodVariantTrackBufferBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public Class<WoodVariantTrackBufferBlockEntity> getBlockEntityClass() {
        return WoodVariantTrackBufferBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WoodVariantTrackBufferBlockEntity> getBlockEntityType() {
        return CRBlockEntities.TRACK_BUFFER_WOOD_VARIANT.get();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (AdventureUtils.isAdventure(player))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        ItemInteractionResult result = onBlockEntityUseItemOn(level, pos, be -> be.applyMaterialIfValid(player.getItemInHand(hand)));
        if (result.consumesAction()) return result;
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected abstract MapCodec<? extends WoodVariantTrackBufferBlock> codec();
}
