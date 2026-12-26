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

package com.railwayteam.railways.mixin;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonElement;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.mixin_interfaces.RecipeManagerDuck;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

@Mixin(value = RecipeManager.class, priority = 10000)
public class MixinRecipeManager implements RecipeManagerDuck {
    @Shadow
    private Multimap<RecipeType<?>, RecipeHolder<?>> byType;
    @Unique
    private Map<Recipe<?>, ResourceLocation> railways$reverseMap = ImmutableMap.of();

    @Override
    public @Nullable ResourceLocation railways$getRecipeId(Recipe<?> recipe) {
        return railways$reverseMap.get(recipe);
    }

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("TAIL"))
    private void buildReverseMap(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        Map<Recipe<?>, ResourceLocation> reverse = new HashMap<>();

        for (RecipeHolder<?> recipeHolder : byType.values()) {
            if (recipeHolder.id().getNamespace().equals(Railways.MOD_ID))
                reverse.put(recipeHolder.value(), recipeHolder.id());
            }

        railways$reverseMap = ImmutableMap.copyOf(reverse);
    }
}
