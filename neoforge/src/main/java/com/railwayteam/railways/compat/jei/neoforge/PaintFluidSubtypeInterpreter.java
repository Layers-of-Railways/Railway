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

package com.railwayteam.railways.compat.jei.neoforge;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.PaintFluid;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;

import net.neoforged.neoforge.fluids.FluidStack;

public class PaintFluidSubtypeInterpreter implements ISubtypeInterpreter<FluidStack> {
    @Override
    public @Nullable Object getSubtypeData(@NotNull FluidStack ingredient, @NotNull UidContext context) {
        return PaintFluid.getColor(ingredient).orElse(null);
    }

    @Override
    public @NotNull String getLegacyStringSubtypeInfo(@NotNull FluidStack ingredient, @NotNull UidContext context) {
        return PaintFluid.getColor(ingredient)
            .map(PalettesColor::getSerializedName)
            .orElse("");
    }
}
