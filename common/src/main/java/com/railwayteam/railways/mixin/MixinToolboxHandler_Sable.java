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

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.railwayteam.railways.annotation.mixin.ConditionalMixin;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandler;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.createmod.catnip.data.WorldAttached;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

// we must load before sable
@ConditionalMixin(mods = Mods.SABLE)
@Mixin(value = ToolboxHandler.class, remap = false, priority = 800)
public abstract class MixinToolboxHandler_Sable {
    @Shadow
    @Final
    public static WorldAttached<WeakHashMap<BlockPos, ToolboxBlockEntity>> toolboxes;

    @Inject(method = "getNearest", at = @At("HEAD"), cancellable = true)
    private static void railways$findNearbyConductors(LevelAccessor world, Player player, int maxAmount,
                                                      CallbackInfoReturnable<List<ToolboxBlockEntity>> cir) {
        Set<ConductorEntity> conductors = ConductorEntity.WITH_TOOLBOXES.get(world);
        if (conductors.isEmpty())
            return;

        Vec3 playerPos = player.position();
        double maxRange = ToolboxHandler.getMaxRange(player);
        double maxRangeSqr = maxRange * maxRange;

        List<ToolboxBlockEntity> toolboxes$ = toolboxes.get(world)
            .keySet()
            .stream()
            .filter(p -> railways$getDistance(world, playerPos, p) < maxRangeSqr)
            .sorted(Comparator.comparingDouble(p -> railways$getDistance(world, playerPos, p)))
            .limit(maxAmount)
            .map(toolboxes.get(world)::get)
            .filter(ToolboxBlockEntity::isFullyInitialized)
            .collect(Collectors.toList());

        for (ConductorEntity conductor : conductors) {
            if (railways$getDistance(world, playerPos, conductor.blockPosition()) < maxRangeSqr)
                toolboxes$.add(conductor.getToolbox());
        }

        toolboxes$.sort(Comparator.comparingDouble(be -> railways$getDistance(world, playerPos, be.getBlockPos())));

        while (toolboxes$.size() > maxAmount) {
            toolboxes$.removeLast();
        }

        cir.setReturnValue(toolboxes$);
    }

    @Unique
    private static double railways$getDistance(final LevelAccessor level, final Vec3 pos, final BlockPos bPos) {
        return SableCompanion.INSTANCE.distanceSquaredWithSubLevels((Level) level, pos, bPos.getX() + 0.5, bPos.getY(), bPos.getZ() + 0.5);
    }
}
