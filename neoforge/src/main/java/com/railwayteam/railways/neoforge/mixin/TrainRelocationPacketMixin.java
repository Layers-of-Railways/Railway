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

package com.railwayteam.railways.neoforge.mixin;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.railwayteam.railways.content.shadow_realm.ShadowRealm.RestorationTarget;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainRelocationPacket;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// earlier priority to bypass OPAC protections, which freak out about there being no entity associated with the relocation
@Mixin(value = TrainRelocationPacket.class, priority = 500)
public class TrainRelocationPacketMixin {
    @Shadow
    UUID trainId;

    @Shadow
    BlockPos pos;

    @Shadow
    private BezierTrackPointLocation hoveredBezier;

    @Shadow
    private boolean direction;

    @Shadow
    Vec3 lookAngle;

    @WrapOperation(method = "handle", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;canInteractWithBlock(Lnet/minecraft/core/BlockPos;D)Z"))
    private boolean unrestrictRange1(ServerPlayer instance, BlockPos pos, double distance, Operation<Boolean> original, @Local(name = "sender") ServerPlayer sender) {
        if (sender.isCreative() && CRConfigs.server().unlimitedCreativeRelocation.get())
            return true;

        return original.call(instance, pos, distance);
    }

    @WrapOperation(method = "handle", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;canInteractWithEntity(Lnet/minecraft/world/entity/Entity;D)Z"))
    private boolean unrestrictRange2(ServerPlayer instance, Entity entity, double distance, Operation<Boolean> original, @Local(name = "sender") ServerPlayer sender) {
        if (sender.isCreative() && CRConfigs.server().unlimitedCreativeRelocation.get())
            return true;

        return original.call(instance, entity, distance);
    }

    @WrapOperation(method = "handle", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/TrainRelocator;relocate(Lcom/simibubi/create/content/trains/entity/Train;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/simibubi/create/content/trains/track/BezierTrackPointLocation;ZLnet/minecraft/world/phys/Vec3;Z)Z"), remap = false)
    private boolean relocateShadowTrain(Train train, Level level, BlockPos pos, BezierTrackPointLocation bezier,
                                        boolean bezierDirection, Vec3 lookAngle, boolean simulate,
                                        Operation<Boolean> original, ServerPlayer sender) {
        if (sender == null) {
            ShadowRealm.LOGGER.warn("Received TrainRelocationPacket without sender, ignoring");
            return bezierDirection;
        }

        RestorationTarget target = new RestorationTarget(sender.level(), pos, hoveredBezier, direction, lookAngle);
        CallbackInfo ci = new CallbackInfo("", true);
        // todo check this still works
        ShadowRealm.handleTrainRelocationPacket(sender, trainId, target, ci);
        if (ci.isCancelled()) {
            return bezierDirection;
        } else {
            return original.call(train, level, pos, bezier, bezierDirection, lookAngle, simulate);
        }
    }
}
