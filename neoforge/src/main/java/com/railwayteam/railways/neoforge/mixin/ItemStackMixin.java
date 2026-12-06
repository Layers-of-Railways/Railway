/*
 * Steam 'n' Rails
 * Copyright (c) 2025-2026 The Railways Team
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

package com.railwayteam.railways.neoforge.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import com.railwayteam.railways.mixin_interfaces.ItemStackDuck;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.registries.ForgeRegistries;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements ItemStackDuck {
    @Mutable
    @Shadow
    @Final
    private @Nullable Item item;

    @Mutable
    @Shadow
    @Final
    private Holder.Reference<Item> delegate;

    @Shadow
    protected abstract void forgeInit();

    @Override
    public void railways$setItem(Item item) {
        this.item = item;
        this.delegate = ForgeRegistries.ITEMS.getDelegateOrThrow(item);
        this.forgeInit();
    }
}
