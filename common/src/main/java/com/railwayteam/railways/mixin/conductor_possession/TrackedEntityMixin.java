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

package com.railwayteam.railways.mixin.conductor_possession;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.ConductorPossessionController;
import com.railwayteam.railways.mixin.AccessorChunkMap;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkMap.TrackedEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Lets entities get sent to the client even though they're not in range of the player
 * <p>
 * Confirmed working with Security Craft
 */
@Mixin(value = TrackedEntity.class, priority = 1200)
public abstract class TrackedEntityMixin {
    @Shadow(aliases = {"this$0"})
    @Final
    ChunkMap field_18245;

    @Shadow
    @Final
    Entity entity;

    @Shadow
    protected abstract int getEffectiveRange();

    @Unique
    private boolean railway$shouldBeSent = false;

    /**
     * Checks if this entity is in range of a camera that is currently being viewed, and stores the result in the field
     * shouldBeSent
     */
    @Inject(method = "updatePlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/world/phys/Vec3;x:D", ordinal = 0, opcode = Opcodes.GETFIELD))
    private void railways$securitycraft$onUpdatePlayer(ServerPlayer player, CallbackInfo ci) {
        if (ConductorPossessionController.isPossessingConductor(player)) {
            int viewDistance$ = ((AccessorChunkMap) this.field_18245).railways$getPlayerViewDistance(player);
            double viewDistance = Math.min(this.getEffectiveRange(), viewDistance$ * 16);

            Vec3 relativePosToCamera = player.getCamera().position().subtract(entity.position());

            if (relativePosToCamera.x >= -viewDistance && relativePosToCamera.x <= viewDistance && relativePosToCamera.z >= -viewDistance && relativePosToCamera.z <= viewDistance)
                railway$shouldBeSent = true;
        }
    }

    /**
     * Enables entities that should be sent as well as security camera entities to be sent to the client
     */
    @Definition(id = "bl", local = @Local(type = boolean.class, ordinal = 0))
    @Expression("bl")
    @ModifyExpressionValue(method = "updatePlayer", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean railways$securitycraft$modifyFlag(boolean original, ServerPlayer player) {
        boolean shouldBeSent = this.railway$shouldBeSent;

        this.railway$shouldBeSent = false;
        return original || shouldBeSent || (entity instanceof ConductorEntity conductor && conductor == player.camera);
    }
}
