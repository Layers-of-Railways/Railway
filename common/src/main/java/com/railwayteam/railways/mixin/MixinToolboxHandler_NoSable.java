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

package com.railwayteam.railways.mixin;

import java.util.List;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.railwayteam.railways.annotation.mixin.ConditionalMixin;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandler;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

@ConditionalMixin(mods = Mods.SABLE, applyIfPresent = false)
@Mixin(value = ToolboxHandler.class, remap = false)
public abstract class MixinToolboxHandler_NoSable {
    @Inject(method = "getNearest", at = @At("RETURN"))
    private static void railways$findNearbyConductors(LevelAccessor world, Player player, int maxAmount,
                                                      CallbackInfoReturnable<List<ToolboxBlockEntity>> cir) {
        Set<ConductorEntity> conductors = ConductorEntity.WITH_TOOLBOXES.get(world);
        if (conductors.isEmpty())
            return;

        Vec3 playerPos = player.position();
        double maxRange = ToolboxHandler.getMaxRange(player);
        double maxRangeSqr = maxRange * maxRange;

        List<ToolboxBlockEntity> toolboxes = cir.getReturnValue();

        for (ConductorEntity conductor : conductors) {
            if (ToolboxHandler.distance(playerPos, conductor.blockPosition()) < maxRangeSqr)
                toolboxes.add(conductor.getToolbox());
        }

        toolboxes.sort((be1, be2) -> {
            double d1 = ToolboxHandler.distance(playerPos, be1.getBlockPos());
            double d2 = ToolboxHandler.distance(playerPos, be2.getBlockPos());
            return Double.compare(d1, d2);
        });

        while (toolboxes.size() > maxAmount) {
            toolboxes.removeLast();
        }
    }
}
