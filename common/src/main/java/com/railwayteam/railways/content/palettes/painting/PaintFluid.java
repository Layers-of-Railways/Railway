/*
 * Steam 'n' Rails
 * Copyright (c) 2025 The Railways Team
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

package com.railwayteam.railways.content.palettes.painting;

import java.util.Optional;

import org.jetbrains.annotations.Contract;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.registry.CRDataComponents;

import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentPatch;

import net.neoforged.neoforge.common.MutableDataComponentHolder;

public class PaintFluid {
    public static final String LANG_PREFIX = "fluid.railways.paint.";

    public static Optional<PalettesColor> getColor(DataComponentHolder holder) {
        if (holder == null) return Optional.empty();
        return Optional.ofNullable(holder.get(CRDataComponents.PAINT_COLOR));
    }

    @Contract("_, !null -> param1")
    public static <T extends MutableDataComponentHolder> T setColor(T holder, PalettesColor color) {
        if (color == null) return holder;
        holder.set(CRDataComponents.PAINT_COLOR, color);
        return holder;
    }

    public static DataComponentPatch patchColor(PalettesColor color) {
        return DataComponentPatch.builder().set(CRDataComponents.PAINT_COLOR, color).build();
    }
}
