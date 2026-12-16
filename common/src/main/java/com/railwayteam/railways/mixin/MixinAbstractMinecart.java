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

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.railwayteam.railways.content.minecarts.MinecartJukebox;
import com.railwayteam.railways.content.minecarts.MinecartWorkbench;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.AbstractMinecart.Type;
import net.minecraft.world.item.ItemStack;

@Mixin(AbstractMinecart.class)
public class MixinAbstractMinecart {
    @Inject(
        method = "createMinecart",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void railways$createCustomMinecarts(ServerLevel level, double x, double y, double z, Type type, ItemStack stack, Player player, CallbackInfoReturnable<AbstractMinecart> cir) {
        if (type == MinecartJukebox.TYPE) {
            MinecartJukebox cart = new MinecartJukebox(level, x, y, z);
            EntityType.createDefaultStackConfig(level, stack, player).accept(cart);
            cir.setReturnValue(cart);
        }
        if (type == MinecartWorkbench.TYPE) {
            MinecartWorkbench cart = new MinecartWorkbench(level, x, y, z);
            EntityType.createDefaultStackConfig(level, stack, player).accept(cart);
            cir.setReturnValue(cart);
        }
    }
}
