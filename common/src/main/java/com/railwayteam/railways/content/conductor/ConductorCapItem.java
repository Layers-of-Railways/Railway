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

package com.railwayteam.railways.content.conductor;

import java.util.Locale;

import javax.annotation.Nonnull;

import com.railwayteam.railways.registry.CRArmorMaterials;

import org.jetbrains.annotations.NotNull;

import com.railwayteam.railways.Railways;
import com.simibubi.create.AllBlocks;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ConductorCapItem extends ArmorItem {
    public final DyeColor color;
    public final ResourceLocation textureId;
    public final String textureStr;

    protected ConductorCapItem(Properties props, DyeColor color) {
        super(CRArmorMaterials.CONDUCTOR_CAP, Type.HELMET, props);
        this.color = color;
        String colorName = color.getName().toLowerCase(Locale.ROOT);
        this.textureId = Railways.asResource("textures/entity/caps/%s_conductor_cap.png".formatted(colorName));
        this.textureStr = textureId.toString();
    }

    @ExpectPlatform
    public static ConductorCapItem create(Properties props, DyeColor color) {
        throw new AssertionError();
    }

    static boolean isCasing(Block block) {
        return block.equals(AllBlocks.ANDESITE_CASING.get());
    }

    static boolean isCasing(BlockState state) {
        return isCasing(state.getBlock());
    }

    static boolean isCasing(Level level, BlockPos pos) {
        return isCasing(level.getBlockState(pos));
    }

    @Nonnull
    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        if (isCasing(level, pos)) {
            if (level.isClientSide)
                return InteractionResult.SUCCESS;
            level.removeBlock(pos, false);
            ConductorEntity.spawn(level, pos, ctx.getItemInHand().copy());
            if (ctx.getPlayer() != null && !ctx.getPlayer().isCreative()) {
                ctx.getItemInHand().shrink(1);
                return InteractionResult.CONSUME;
            }
            return InteractionResult.SUCCESS;
        }
        return super.useOn(ctx);
    }
}
