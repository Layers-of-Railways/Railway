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

package com.railwayteam.railways.mixin.distant_signals;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.content.semaphore.distant.IDistantSignalBoundary;
import com.railwayteam.railways.content.semaphore.distant.IMaybeDistantSignal;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import com.simibubi.create.content.trains.signal.SignalBoundary;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(SignalBlockEntity.class)
public abstract class MixinSignalBlockEntity extends SmartBlockEntity implements IMaybeDistantSignal {
    @Unique
    private SignalState railways$distantState = SignalState.INVALID;
    @Unique
    private int railways$wantsDistantStateTimeout = 0;

    private MixinSignalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean railways$wantsDistantState() {
        return railways$wantsDistantStateTimeout > 0;
    }

    @Override
    public void railways$setWantsDistantState(boolean wantsDistantState) {
        railways$wantsDistantStateTimeout = wantsDistantState ? 3 : 0;
    }

    @Override
    public SignalState railways$getDistantState() {
        return railways$wantsDistantState() ? railways$distantState : SignalState.INVALID;
    }

    @Inject(method = "write", at = @At("RETURN"))
    private void writeDistant(CompoundTag tag, Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (railways$wantsDistantState()) {
            NBTHelper.writeEnum(tag, "DistantState", railways$distantState);
        }
    }

    @Inject(method = "read", at = @At("RETURN"))
    private void readDistant(CompoundTag tag, Provider registries, boolean clientPacket, CallbackInfo ci) {
        railways$wantsDistantStateTimeout = tag.contains("DistantState") ? 3 : 0;
        railways$distantState = NBTHelper.readEnum(tag, "DistantState", SignalState.class);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/signal/SignalBlockEntity;getSignal()Lcom/simibubi/create/content/trains/signal/SignalBoundary;"))
    private SignalBoundary tickDistant(SignalBlockEntity instance, Operation<SignalBoundary> original) {
        SignalBoundary boundary = original.call(instance);
        railways$tickDistant$(boundary);
        return boundary;
    }

    @Unique
    private void railways$tickDistant$(SignalBoundary boundary) {
        if (boundary == null) {
            railways$enterDistantState(SignalState.INVALID);
            return;
        }

        IDistantSignalBoundary dsb = ((IDistantSignalBoundary) boundary);

        if (railways$wantsDistantState() != dsb.railways$getWantsDistantFor(worldPosition))
            dsb.railways$setWantsDistantFor(worldPosition, railways$wantsDistantState());

        if (!railways$wantsDistantState())
            return;

        railways$wantsDistantStateTimeout--;
        railways$enterDistantState(dsb.railways$getDistantStateFor(worldPosition));
    }

    @Unique
    private void railways$enterDistantState(SignalState distantState) {
        if (railways$distantState == distantState)
            return;
        railways$distantState = distantState;
        notifyUpdate();
    }
}
