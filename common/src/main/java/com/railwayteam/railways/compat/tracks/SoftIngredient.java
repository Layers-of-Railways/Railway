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

package com.railwayteam.railways.compat.tracks;

import org.jetbrains.annotations.NotNull;

import com.google.gson.internal.UnsafeAllocator;

import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Represents a special ingredient for datagen - it references an item that does not necessarily exist
 * <p>
 * This code is awful, but it should only run during datagen, so whatever
 */
public class SoftIngredient {
    public static Ingredient of(ResourceLocation item) {
        if (!GenericTrackCompat.isDataGen())
            return Ingredient.of(Items.STRUCTURE_VOID);

        SoftItem soft;
        try {
            soft = UnsafeAllocator.INSTANCE.newInstance(SoftItem.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        soft.holder = Holder.Reference.createStandAlone(EvilHolderOwner.INSTANCE, ResourceKey.create(Registries.ITEM, item));
        return Ingredient.of(() -> soft);
    }

    private enum EvilHolderOwner implements HolderOwner<Item> {
        INSTANCE;
    }

    private static class SoftItem extends Item {
        private Holder.Reference<Item> holder;

        public SoftItem(ResourceLocation id) {
            super(new Properties());
        }

        @Override
        @SuppressWarnings("deprecation")
        public @NotNull Reference<Item> builtInRegistryHolder() {
            return holder;
        }
    }
}
