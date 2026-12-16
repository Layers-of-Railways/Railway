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

package com.railwayteam.railways.content.custom_tracks;

import org.jetbrains.annotations.Nullable;

import com.railwayteam.railways.content.custom_tracks.casing.CasingChecker;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.util.AdventureUtils;
import com.railwayteam.railways.util.EntityUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class CustomTrackBlock {
    @Nullable
    public static ItemInteractionResult casingUse(ItemStack handStack,  BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (AdventureUtils.isAdventure(player))
            return ItemInteractionResult.FAIL;
        /*if (AllItems.BRASS_HAND.isIn(handStack)) {
            TrackPropagator.onRailAdded(world, pos, state);
            return InteractionResult.SUCCESS;
        }*/
        Block newBlock;
        if (handStack.getItem() instanceof BlockItem blockItem && CasingChecker.isValid(newBlock = blockItem.getBlock())) {
            if (world.isClientSide) return ItemInteractionResult.SUCCESS;
            Block currentCasing = IHasTrackCasing.getTrackCasing(world, pos);
            if (currentCasing == newBlock) {
                return (IHasTrackCasing.setAlternateModel(world, pos, !IHasTrackCasing.isAlternate(world, pos))) ?
                    ItemInteractionResult.SUCCESS : ItemInteractionResult.FAIL;
            } else {
                if (!player.isCreative()) {
                    handStack.shrink(1);
                    player.setItemInHand(hand, handStack);
                    if (currentCasing != null) {
                        ItemStack casingStack = new ItemStack(currentCasing);
                        EntityUtils.givePlayerItem(player, casingStack);
                    }
                }
                IHasTrackCasing.setTrackCasing(world, pos, newBlock);
            }
            return ItemInteractionResult.SUCCESS;
        } else if (handStack.isEmpty()) {
            Block currentCasing = IHasTrackCasing.getTrackCasing(world, pos);
            if (currentCasing != null) {
                if (world.isClientSide) return ItemInteractionResult.SUCCESS;
                handStack = new ItemStack(currentCasing);
                IHasTrackCasing.setTrackCasing(world, pos, null);
                if (!player.isCreative())
                    EntityUtils.givePlayerItem(player, handStack);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return null;
    }
}
