package com.railwayteam.railways.neoforge.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.serialization.DynamicOps;
import com.railwayteam.railways.compat.tracks.TrackCompatUtils;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootDataType;

@Mixin(LootDataType.class)
public class MixinLootDataType {
    @Inject(method = "deserialize", at = @At("HEAD"), cancellable = true)
    private <V> void skipMissingLoot(ResourceLocation resourceLocation, DynamicOps<V> ops, V value, CallbackInfoReturnable<Optional<?>> cir) {
        if (TrackCompatUtils.mixinSkipLootLoading(resourceLocation)) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
