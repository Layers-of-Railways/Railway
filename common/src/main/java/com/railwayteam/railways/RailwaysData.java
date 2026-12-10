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

package com.railwayteam.railways;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Function;

import com.railwayteam.railways.base.data.CRTagGen;
import com.railwayteam.railways.base.data.RailwaysHatOffsetGenerator;
import com.railwayteam.railways.base.data.compat.emi.EmiExcludedTagGen;
import com.railwayteam.railways.base.data.compat.emi.EmiRecipeDefaultsGen;
import com.railwayteam.railways.base.data.lang.CRLangGen;
import com.railwayteam.railways.base.data.recipe.RailwaysMechanicalCraftingRecipeGen;
import com.railwayteam.railways.base.data.recipe.RailwaysSequencedAssemblyRecipeGen;
import com.railwayteam.railways.base.data.recipe.RailwaysStandardRecipeGen;
import com.railwayteam.railways.base.data.recipe.processing.RailwaysItemApplicationRecipeGen;
import com.railwayteam.railways.base.data.recipe.processing.RailwaysMixingRecipeGen;
import com.railwayteam.railways.registry.CRAdvancements;
import com.tterrag.registrate.providers.ProviderType;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

public class RailwaysData {
    private static BiFunction<PackOutput, CompletableFuture<Provider>, ? extends DataProvider> noProvider(
        Function<PackOutput, ? extends DataProvider> factory
    ) {
        return (output, $) -> factory.apply(output);
    }

    public static final List<BiFunction<PackOutput, CompletableFuture<Provider>, ? extends DataProvider>> PROVIDERS = List.of(
        RailwaysSequencedAssemblyRecipeGen::new,
        RailwaysStandardRecipeGen::new,
        RailwaysMechanicalCraftingRecipeGen::new,
        RailwaysMixingRecipeGen::new,
        RailwaysItemApplicationRecipeGen::new,
        CRAdvancements::new,
        noProvider(EmiExcludedTagGen::new),
        noProvider(EmiRecipeDefaultsGen::new),
        RailwaysHatOffsetGenerator::new
    );

    public static void addRegistrateDataGenerators() {
        Railways.registrate().addDataGenerator(ProviderType.BLOCK_TAGS, CRTagGen::generateBlockTags);
        Railways.registrate().addDataGenerator(ProviderType.ITEM_TAGS, CRTagGen::generateItemTags);
        Railways.registrate().addDataGenerator(ProviderType.LANG, CRLangGen::generate);
    }
}
