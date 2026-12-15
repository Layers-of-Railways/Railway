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

package com.railwayteam.railways.neoforge;

import java.util.concurrent.CompletableFuture;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.RailwaysData;

import com.railwayteam.railways.base.data.neoforge.GeneratedEntriesProvider;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import net.neoforged.neoforge.data.event.GatherDataEvent;

public class RailwaysDataNeoForge {
    public static void gatherDataHighPriority(GatherDataEvent event) {
        if (event.getMods().contains(Railways.MOD_ID))
            RailwaysData.addRegistrateDataGenerators();
    }

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();

        CompletableFuture<Provider> lookupProvider$ = event.getLookupProvider();

        GeneratedEntriesProvider generatedEntriesProvider = new GeneratedEntriesProvider(output, lookupProvider$);
        generator.addProvider(event.includeServer(), generatedEntriesProvider);
        CompletableFuture<Provider> lookupProvider = generatedEntriesProvider.getRegistryProvider();

        RailwaysData.PROVIDERS.forEach(func -> {
            DataProvider provider = func.apply(output, lookupProvider);
            generator.addProvider(event.includeServer(), provider);
        });
    }
}
