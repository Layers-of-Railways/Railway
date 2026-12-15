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

package com.railwayteam.railways.content.buffer.headstock;

import javax.annotation.ParametersAreNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRShapes;
import com.railwayteam.railways.util.AdventureUtils;
import com.railwayteam.railways.util.client.OcclusionTestLevel;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import com.simibubi.create.content.decoration.copycat.CopycatSpecialCases;
import com.simibubi.create.content.decoration.copycat.WaterloggedCopycatBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatHeadstockBlock extends WaterloggedCopycatBlock implements BlockStateBlockItemGroup.GroupedBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<HeadstockStyle> STYLE = HeadstockBlock.STYLE;
    public static final BooleanProperty UPSIDE_DOWN = HeadstockBlock.UPSIDE_DOWN;

    public static final MapCodec<CopycatHeadstockBlock> CODEC = simpleCodec(CopycatHeadstockBlock::new);

    public CopycatHeadstockBlock(Properties pProperties) {
        super(pProperties);
        registerDefaultState(defaultBlockState()
            .setValue(FACING, Direction.NORTH)
            .setValue(STYLE, HeadstockStyle.BUFFER)
            .setValue(UPSIDE_DOWN, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, STYLE, UPSIDE_DOWN));
    }

    @Override
    public boolean isAcceptedRegardless(BlockState material) {
        return CopycatSpecialCases.isBarsMaterial(material);
    }

    @Override
    public boolean isIgnoredConnectivitySide(BlockAndTintGetter reader, BlockState state, Direction face,
                                             BlockPos fromPos, BlockPos toPos) {
        Direction facing = state.getValue(FACING);
        BlockState toState = reader.getBlockState(toPos);

        BlockPos diff = fromPos.subtract(toPos);
        int coord = facing.getAxis()
            .choose(diff.getX(), diff.getY(), diff.getZ());

        if (!(toState.getBlock() instanceof CopycatHeadstockBlock))
            return facing != face.getOpposite();
//            return !(coord != 0 && coord == facing.getAxisDirection().getStep());

        return facing == toState.getValue(FACING)
            .getOpposite()
            && !(coord != 0 && coord == facing.getAxisDirection()
            .getStep());
    }

    @Override
    public boolean canConnectTexturesToward(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState state) {
        Direction facing = state.getValue(FACING);
        boolean upsideDown = state.getValue(UPSIDE_DOWN);
        BlockState toState = reader.getBlockState(toPos);

        if (toPos.equals(fromPos.relative(facing)))
            return false;

        if (toPos.equals(upsideDown ? fromPos.above() : fromPos.below()))
            return false;

        BlockPos diff = fromPos.subtract(toPos);
        int coord = facing.getAxis()
            .choose(diff.getX(), diff.getY(), diff.getZ());

        if (!(toState.getBlock() instanceof CopycatHeadstockBlock))
            return coord != -facing.getAxisDirection()
                .getStep();

//        if (isOccluded(state, toState, facing.getOpposite()))
        Direction delta = Direction.fromDelta(diff.getX(), diff.getY(), diff.getZ());
        if (isOccluded(state, toState, delta == null ? Direction.UP : delta))
            return true;
        if ((state.getValue(UPSIDE_DOWN) ? Direction.UP : Direction.DOWN) == delta)
            return false;
        if (toState.setValue(WATERLOGGED, false) == state.setValue(WATERLOGGED, false) && coord == 0)
            return true;

        return false;
    }

    @Override
    public boolean canFaceBeOccluded(BlockState state, Direction face) {
        return state.getValue(FACING)
            .getOpposite() == face;
    }

    @Override
    public boolean shouldFaceAlwaysRender(BlockState state, Direction face) {
        if (state.getValue(FACING) == face)
            return true;

        return face.getAxis().isVertical() && (face == Direction.DOWN ^ state.getValue(UPSIDE_DOWN));
    }

    // Can't use @Override because PortingLib's interface injection doesn't exist in common, but this method is supported cross-platform because of it anyway
    @SuppressWarnings("unused")
    public boolean supportsExternalFaceHiding(BlockState state) {
        return true;
    }

    // Can't use @Override because PortingLib's interface injection doesn't exist in common, but this method is supported cross-platform because of it anyway
    @SuppressWarnings("unused")
    public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState,
                                     Direction dir) {
        pos = pos.immutable();
        BlockPos otherPos = pos.relative(dir);
        BlockState material = getMaterial(level, pos);
        BlockState otherMaterial = getMaterial(level, otherPos);

        // should hopefully never happen, but just in case
        if (material == null) material = AllBlocks.COPYCAT_BASE.getDefaultState();
        if (otherMaterial == null) otherMaterial = AllBlocks.COPYCAT_BASE.getDefaultState();

        if (state.is(this) == neighborState.is(this)) {
            if (CopycatSpecialCases.isBarsMaterial(material)
                && CopycatSpecialCases.isBarsMaterial(otherMaterial))
                return state.getValue(FACING) == neighborState.getValue(FACING)
                    && state.getValue(UPSIDE_DOWN) == neighborState.getValue(UPSIDE_DOWN);
            if (material.skipRendering(otherMaterial, dir.getOpposite()))
                return isOccluded(state, neighborState, dir.getOpposite());

            OcclusionTestLevel occlusionTestLevel = new OcclusionTestLevel(level);
            occlusionTestLevel.setBlock(pos, material);
            occlusionTestLevel.setBlock(otherPos, otherMaterial);
            if (material.isSolidRender(occlusionTestLevel, pos) && otherMaterial.isSolidRender(occlusionTestLevel, otherPos))
                if (!Block.shouldRenderFace(otherMaterial, occlusionTestLevel, pos, dir.getOpposite(), otherPos)) {
                    occlusionTestLevel.clear();
                    return isOccluded(state, neighborState, dir.getOpposite());
                }

            occlusionTestLevel.clear();
        }

        return state.getValue(FACING) == dir.getOpposite()
            && material.skipRendering(neighborState, dir.getOpposite());
    }

    private static boolean isOccluded(BlockState state, BlockState other, Direction pDirection) {
        state = state.setValue(WATERLOGGED, false);
        other = other.setValue(WATERLOGGED, false);
        Direction facing = state.getValue(FACING);
        boolean upsideDown = state.getValue(UPSIDE_DOWN);
        boolean otherUpsideDown = other.getValue(UPSIDE_DOWN);
        if (facing.getOpposite() == other.getValue(FACING) && pDirection == facing && upsideDown == otherUpsideDown)
            return true;
        if (other.getValue(FACING) != facing)
            return false;
        if (otherUpsideDown != upsideDown)
            return pDirection == (upsideDown ? Direction.UP : Direction.DOWN);
        return pDirection.getAxis() != facing.getAxis() && pDirection.getAxis().isHorizontal();
    }

    @Override
    public BlockEntityType<? extends CopycatBlockEntity> getBlockEntityType() {
        return CRBlockEntities.COPYCAT_HEADSTOCK.get();
    }

    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        // call the super method to only pop out the copycatted block, not cycling the style
        InteractionResult result = super.onWrenched(state, context);
        if (result.consumesAction()) return result;

        // IWrenchable default implementation, to not accidentally call onWrenched twice
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (world instanceof ServerLevel) {
            if (player != null && !player.isCreative())
                Block.getDrops(state, (ServerLevel) world, pos, world.getBlockEntity(pos), player, context.getItemInHand())
                    .forEach(itemStack -> {
                        player.getInventory().placeItemBackInInventory(itemStack);
                    });
            state.spawnAfterBreak((ServerLevel) world, pos, ItemStack.EMPTY, true);
            world.destroyBlock(pos, false);
            IWrenchable.playRemoveSound(world, pos);
        }
        return InteractionResult.SUCCESS;
    }

    // copied directly from {@link IWrenchable}, because java doesn't support IWrenchable.super if we're not directly implementing it...
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        InteractionResult result = IWrenchable$onWrenched(state, context);
        if (result.consumesAction()) return result;
        return super.onWrenched(state, context);
    }

    private InteractionResult IWrenchable$onWrenched(BlockState state, UseOnContext context) {
        Level world = context.getLevel();
        BlockState rotated = getRotatedBlockState(state, context.getClickedFace());
        if (rotated == state)
            return InteractionResult.PASS;
        if (!rotated.canSurvive(world, context.getClickedPos()))
            return InteractionResult.PASS;

        KineticBlockEntity.switchToBlockState(world, context.getClickedPos(), updateAfterWrenched(rotated, context));

        BlockEntity be = context.getLevel()
            .getBlockEntity(context.getClickedPos());
        if (be instanceof GeneratingKineticBlockEntity) {
            ((GeneratingKineticBlockEntity) be).reActivateSource = true;
        }

        if (world.getBlockState(context.getClickedPos()) != state)
            IWrenchable.playRotateSound(world, context.getClickedPos());

        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state != null) {
            if (context.getClickedFace().getAxis().isVertical()) {
                state = state.setValue(FACING, context.getHorizontalDirection().getOpposite());
            } else {
                state = state.setValue(FACING, context.getClickedFace());
                if (context.getClickLocation().y - (double) context.getClickedPos().getY() < 0.5) {
                    state = state.setValue(UPSIDE_DOWN, true);
                }
            }
        }
        return state; // withWater() is already handled by super
    }

    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CRBlocks.HEADSTOCK.get().getShape(state, level, pos, context);
    }

    protected VoxelShape getHeadstockShape(BlockState state) {
        return CRShapes.HEADSTOCK_PLAIN.get(state.getValue(FACING));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (AdventureUtils.isAdventure(player))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        ItemInteractionResult result = onBlockEntityUseItemOn(level, pos, be -> {
            if (be instanceof CopycatHeadstockBlockEntity copycatHeadstock) {
                return copycatHeadstock.applyDyeIfValid(player.getItemInHand(hand));
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        });
        if (result.consumesAction()) return result;
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Environment(EnvType.CLIENT)
    public static ItemColor wrappedItemColor() {
        return new WrappedItemColor();
    }

    @Environment(EnvType.CLIENT)
    public static class WrappedItemColor implements ItemColor {

        @Override
        public int getColor(ItemStack itemStack, int i) {
            return GrassColor.get(0.5D, 1.0D);
        }

    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return CRBlocks.COPYCAT_HEADSTOCK_GROUP.get(state.getValue(STYLE)).asStack();
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
