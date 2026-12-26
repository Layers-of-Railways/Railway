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

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.toolbox.MountedToolbox;
import com.railwayteam.railways.util.EntityUtils;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandler;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

@Mixin(value = ToolboxHandler.class, remap = false)
public abstract class MixinToolboxHandler {

    @Shadow
    public static void syncData(Player player) {
        throw new AssertionError();
    }

    @Inject(method = {"onLoad", "onUnload"}, at = @At("HEAD"), cancellable = true)
    private static void railways$keepMountedToolboxesOutOfMap(ToolboxBlockEntity be, CallbackInfo ci) {
        if (be instanceof MountedToolbox)
            ci.cancel();
    }

    @Inject(
        method = "entityTick",
        remap = false,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;isLoaded(Lnet/minecraft/core/BlockPos;)Z",
            remap = true
        )
    )
    private static void railways$connectConductorToolboxes(Entity entity, Level world, CallbackInfo ci,
                                                           @Local ServerPlayer player, @Local(ordinal = 0) CompoundTag compound, @Local(ordinal = 0) int i,
                                                           @Local String key, @Local(ordinal = 1) CompoundTag data, @Local(ordinal = 1) int slot) {
        if (!data.hasUUID("EntityUUID") || !(world instanceof ServerLevel level))
            return;
        UUID uuid = data.getUUID("EntityUUID");
        Entity toolboxHolder = level.getEntity(uuid);
        if (toolboxHolder instanceof ConductorEntity conductor) {
            MountedToolbox toolbox = conductor.getToolbox();
            if (toolbox != null)
                toolbox.connectPlayer(slot, player, i);
        } else {
            compound.remove(key);
            syncData(player);
        }
    }

    @ModifyVariable(
        method = "unequip",
        remap = false,
        at = @At(value = "INVOKE_ASSIGN",
            target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;",
            remap = true
        )
    )
    @SuppressWarnings("InvalidInjectorMethodSignature")
    private static BlockEntity railways$getConductorToolbox(BlockEntity be,
                                                            Player player, int hotbarSlot, boolean keepItems) {
        if (!(player.level instanceof ServerLevel level))
            return be;
        CompoundTag toolboxData = EntityUtils.getPersistentData(player).getCompound("CreateToolboxData");
        String key = String.valueOf(hotbarSlot);
        CompoundTag data = toolboxData.getCompound(key);
        if (!data.hasUUID("EntityUUID"))
            return be;
        UUID uuid = data.getUUID("EntityUUID");
        Entity entity = level.getEntity(uuid);
        if (!(entity instanceof ConductorEntity conductor) || !conductor.isCarryingToolbox())
            return be;
        return conductor.getToolbox();
    }
}
