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

import javax.annotation.Nullable;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.railwayteam.railways.content.schedule.StationLimit;
import com.railwayteam.railways.mixin_interfaces.ILimitedGlobalStation;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.graph.EdgeData;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.signal.SignalBoundary;
import com.simibubi.create.content.trains.signal.SignalEdgeGroup;
import com.simibubi.create.content.trains.signal.SingleBlockEntityEdgePoint;
import com.simibubi.create.content.trains.station.GlobalStation;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;

@Mixin(value = GlobalStation.class, remap = false)
public abstract class MixinGlobalStation extends SingleBlockEntityEdgePoint implements ILimitedGlobalStation {
    @Shadow
    @Nullable
    public abstract Train getNearestTrain();

    @Shadow
    @Nullable
    public abstract Train getImminentTrain();

    @Unique
    private StationLimit railways$limit = StationLimit.NORMAL;

    @Override
    public boolean railways$isStationEnabled() {
        return !railways$limit.limitApproaching || (getNearestTrain()) == null;
    }

    @Override
    public Train railways$getDisablingTrain() {
        if (!railways$limit.limitApproaching)
            return null;
        return (getNearestTrain());
    }

    @Override
    public @Nullable Train railways$getSignalBlockDisablingTrain(@NotNull Train except) {
        if (!railways$limit.limitSignalBlock)
            return null;

        TrackGraph graph = except.graph;
        TrackEdge edge = graph.getConnection(edgeLocation.map(graph::locateNode));
        if (edge == null)
            return null;

        double position = getLocationOn(edge);
        EdgeData signalData = edge.getEdgeData();

        UUID groupId;
        if (signalData.hasSignalBoundaries()) {
            SignalBoundary nextBoundary = signalData.next(EdgePointType.SIGNAL, position);
            if (nextBoundary == null) {
                double d;
                SignalBoundary prev = null;
                SignalBoundary current = signalData.next(EdgePointType.SIGNAL, 0);
                while (current != null) {
                    prev = current;
                    d = current.getLocationOn(edge);
                    current = signalData.next(EdgePointType.SIGNAL, d);
                }
                groupId = prev == null ? null : prev.getGroup(edge.node2);
            } else {
                groupId = nextBoundary.getGroup(edge.node1);
            }
        } else {
            groupId = signalData.getEffectiveEdgeGroupId(graph);
        }

        if (groupId == null)
            return null;

        SignalEdgeGroup group = Create.RAILWAYS.signalEdgeGroups.get(groupId);
        if (group == null)
            return null;

        for (Train train : group.trains) {
            if (train != except && train.currentStation != null && train.currentStation != getId())
                return train;
        }

        return null;
    }

    @Override
    public Train railways$orDisablingTrain(@Nullable Train before, @NotNull Train except) {
        if (before == null || before == except)
            before = railways$getDisablingTrain();
        return before;
    }

    @Override
    public void railways$setStationLimit(StationLimit limit) {
        this.railways$limit = limit;
    }

    @Override
    public StationLimit railways$getStationLimit() {
        return railways$limit;
    }

    @Inject(method = "read(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;ZLcom/simibubi/create/content/trains/graph/DimensionPalette;)V", at = @At("TAIL"), remap = true)
    private void readLimit(CompoundTag nbt, HolderLookup.Provider registries, boolean migration, DimensionPalette dimensions, CallbackInfo ci) {
        if (nbt.contains("LimitEnabled")) {
            railways$limit = nbt.getBoolean("LimitEnabled") ? StationLimit.LIMIT : StationLimit.NORMAL;
        } else if (nbt.contains("Railways_Limit")) {
            railways$limit = StationLimit.CODEC.decode(NbtOps.INSTANCE, nbt.get("Railways_Limit"))
                .result()
                .map(Pair::getFirst)
                .orElse(StationLimit.NORMAL);
        } else {
            railways$limit = StationLimit.NORMAL;
        }
    }

    @Inject(method = "read(Lnet/minecraft/network/FriendlyByteBuf;Lcom/simibubi/create/content/trains/graph/DimensionPalette;)V", at = @At("TAIL"), remap = true)
    private void readNetLimit(FriendlyByteBuf buffer, DimensionPalette dimensions, CallbackInfo ci) {
        railways$limit = StationLimit.STREAM_CODEC.decode(buffer);
    }

    @Inject(method = "write(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Lcom/simibubi/create/content/trains/graph/DimensionPalette;)V", at = @At("TAIL"), remap = true)
    private void writeLimit(CompoundTag nbt, HolderLookup.Provider registries, DimensionPalette dimensions, CallbackInfo ci) {
        if (railways$limit != null) {
            DataResult<Tag> limit = StationLimit.CODEC.encodeStart(NbtOps.INSTANCE, railways$limit);
            nbt.put("Railways_Limit", limit.getOrThrow());
        }
    }

    @Inject(method = "write(Lnet/minecraft/network/FriendlyByteBuf;Lcom/simibubi/create/content/trains/graph/DimensionPalette;)V", at = @At("TAIL"), remap = true)
    private void writeNetLimit(FriendlyByteBuf buffer, DimensionPalette dimensions, CallbackInfo ci) {
        StationLimit.STREAM_CODEC.encode(buffer, railways$limit == null ? StationLimit.NORMAL : railways$limit);
    }
}
