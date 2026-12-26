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

package com.railwayteam.railways.mixin.compat.sable;

import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.annotation.mixin.ConditionalMixin;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.content.conductor.ConductorEntity;

import dev.ryanhcode.sable.sublevel.system.SubLevelTrackingSystem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

@ConditionalMixin(mods = Mods.SABLE)
@Mixin(SubLevelTrackingSystem.class)
public class MixinSubLevelTrackingSystem {
    @WrapOperation(method = "shouldLoad", at = @At(value = "INVOKE", target = "Lorg/joml/Vector3dc;distanceSquared(DDD)D"))
    private double loadForConductors(Vector3dc instance, double x, double y, double z, Operation<Double> original, Player player) {
        double dist = original.call(instance, x, y, z);
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.getCamera() instanceof ConductorEntity conductor) {
            return Math.min(dist, original.call(instance, conductor.getX(), conductor.getY(), conductor.getZ()));
        }
        return dist;
    }
}
