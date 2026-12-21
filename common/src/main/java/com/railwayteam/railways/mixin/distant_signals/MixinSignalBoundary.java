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

import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.content.semaphore.distant.IDistantSignalBoundary;
import com.railwayteam.railways.content.semaphore.distant.IMaybeDistantSignal;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.signal.SignalBlock.SignalType;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import com.simibubi.create.content.trains.signal.SignalBoundary;
import com.simibubi.create.content.trains.signal.SignalPropagator;

import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

@Mixin(SignalBoundary.class)
public class MixinSignalBoundary implements IDistantSignalBoundary {
    @Shadow
    public Couple<Map<BlockPos, Boolean>> blockEntities;
    @Shadow
    public Couple<SignalType> types;
    @Shadow
    private Couple<Map<UUID, Boolean>> chainedSignals;

    @Unique
    private Couple<Boolean> railways$wantsDistant;
    @Unique
    private Couple<SignalState> railways$cachedDistantStates;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initDistant(CallbackInfo ci) {
        railways$wantsDistant = Couple.create(() -> false);
        railways$cachedDistantStates = Couple.create(() -> SignalState.INVALID);
    }

    @Inject(method = "blockEntityAdded", at = @At("HEAD"))
    private void addDistantState(BlockEntity blockEntity, boolean front, CallbackInfo ci) {
        if (blockEntities.get(front).isEmpty())
            railways$wantsDistant.set(front, blockEntity instanceof IMaybeDistantSignal mds && mds.railways$wantsDistantState());
    }

    @Override
    public boolean railways$getWantsDistantFor(BlockPos blockEntity) {
        return railways$wantsDistant.get(blockEntities.getFirst()
            .containsKey(blockEntity));
    }

    @Override
    public void railways$setWantsDistantFor(BlockPos blockEntity, boolean wantsDistant) {
        railways$wantsDistant.set(blockEntities.getFirst().containsKey(blockEntity), wantsDistant);
    }

    @Override
    public SignalState railways$getDistantStateFor(BlockPos blockEntity) {
        for (boolean first : Iterate.trueAndFalse) {
            Map<BlockPos, Boolean> set = blockEntities.get(first);
            if (set.containsKey(blockEntity))
                return railways$wantsDistant.get(first)
                    ? railways$cachedDistantStates.get(first)
                    : SignalState.INVALID;
        }
        return SignalState.INVALID;
    }

    @Inject(method = "read(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;ZLcom/simibubi/create/content/trains/graph/DimensionPalette;)V", at = @At("RETURN"))
    private void readDistant(CompoundTag nbt, HolderLookup.Provider registries, boolean migration, DimensionPalette dimensions, CallbackInfo ci) {
        for (int i = 1; i <= 2; i++)
            railways$wantsDistant.set(i == 1, nbt.getBoolean("WantsDistant" + i));
        for (int i = 1; i<= 2; i++)
            railways$cachedDistantStates.set(i == 1, NBTHelper.readEnum(nbt, "DistantState" + i, SignalState.class));
    }

    @Inject(method = "write(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Lcom/simibubi/create/content/trains/graph/DimensionPalette;)V", at = @At("RETURN"))
    private void writeDistant(CompoundTag nbt, HolderLookup.Provider registries, DimensionPalette dimensions, CallbackInfo ci) {
        for (int i = 1; i <= 2; i++)
            nbt.putBoolean("WantsDistant" + i, railways$wantsDistant.get(i == 1));
        for (int i = 1; i <= 2; i++)
            NBTHelper.writeEnum(nbt, "DistantState" + i, railways$cachedDistantStates.get(i == 1));
    }

    @Inject(
        method = "tickState",
        at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/data/Couple;set(ZLjava/lang/Object;)V"),
        slice = @Slice(
            to = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/signal/SignalEdgeGroup;isOccupiedUnless(Lcom/simibubi/create/content/trains/signal/SignalBoundary;)Z")
        ),
        remap = false
    )
    private void setStateInvalid(TrackGraph graph, CallbackInfo ci, @Local(name = "current") boolean current) {
        railways$cachedDistantStates.set(current, SignalState.INVALID);
    }

    @Inject(
        method = "tickState",
        at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/data/Couple;set(ZLjava/lang/Object;)V"),
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/signal/SignalEdgeGroup;isOccupiedUnless(Lcom/simibubi/create/content/trains/signal/SignalBoundary;)Z")
        ),
        remap = false
    )
    private void setState(TrackGraph graph, CallbackInfo ci, @Local(name = "current") boolean current) {
        railways$cachedDistantStates.set(current, railways$resolveDistantChain(graph, current));
    }

    @Unique
    private SignalState railways$resolveDistantChain(TrackGraph graph, boolean side) {
        if (types.get(side) != SignalType.ENTRY_SIGNAL)
            return SignalState.INVALID;
        if (!railways$wantsDistant.get(side))
            return SignalState.INVALID;

        if (chainedSignals.get(side) == null)
            chainedSignals.set(side, SignalPropagator.collectChainedSignals(graph, (SignalBoundary) (Object) this, side));

        int mostRestrictive = SignalState.GREEN.ordinal();
        boolean invalid = false;

        for (Entry<UUID, Boolean> entry : chainedSignals.get(side).entrySet()) {
            UUID uuid = entry.getKey();
            boolean sideOfOther = entry.getValue();
            SignalBoundary otherSignal = graph.getPoint(EdgePointType.SIGNAL, uuid);
            if (otherSignal == null) {
                invalid = true;
                break;
            }
            if (otherSignal.blockEntities.get(sideOfOther).isEmpty())
                continue;
            SignalState otherState = otherSignal.cachedStates.get(sideOfOther);
            mostRestrictive = Math.min(mostRestrictive, otherState.ordinal());
        }
        if (invalid) {
            chainedSignals.set(side, null);
            return SignalState.INVALID;
        }
        return SignalState.values()[mostRestrictive];
    }
}
