/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2025 The Railways Team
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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.mixin_interfaces.CarriageBogeyUtils;
import com.railwayteam.railways.mixin_interfaces.ICarriageBufferDistanceTracker;
import com.railwayteam.railways.mixin_interfaces.ICarriageConductors;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.util.MixinVariables;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TravellingPoint;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.graph.TrackGraph;

import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

@Mixin(value = Carriage.class, remap = false)
public abstract class MixinCarriage implements ICarriageConductors, ICarriageBufferDistanceTracker {

    @Shadow
    public Train train;

    @Shadow
    public abstract CarriageBogey leadingBogey();

    @Shadow
    public abstract CarriageBogey trailingBogey();

    @Shadow
    public abstract TravellingPoint getLeadingPoint();

    @Shadow
    public abstract TravellingPoint getTrailingPoint();

    private final List<UUID> railways$controllingConductors = new ArrayList<>();

    @Override
    public List<UUID> railways$getControllingConductors() {
        return railways$controllingConductors;
    }

    @Unique
    private @Nullable Integer railways$leadingBufferDistance = null;
    @Unique
    private @Nullable Integer railways$trailingBufferDistance = null;

    @Override
    public @Nullable Integer railways$getLeadingDistance() {
        return railways$leadingBufferDistance;
    }

    @Override
    public @Nullable Integer railways$getTrailingDistance() {
        return railways$trailingBufferDistance;
    }

    @Override
    public void railways$setLeadingDistance(int distance) {
        railways$leadingBufferDistance = distance;
    }

    @Override
    public void railways$setTrailingDistance(int distance) {
        railways$trailingBufferDistance = distance;
    }

    @WrapOperation(method = "updateConductors", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/CarriageContraptionEntity;checkConductors()Lnet/createmod/catnip/data/Couple;"))
    private Couple<Boolean> addControllingConductors(CarriageContraptionEntity instance, Operation<Couple<Boolean>> original) {
        railways$controllingConductors.clear();
        if (instance.getContraption() instanceof CarriageContraption cc) {
            for (Entity passenger : instance.getPassengers()) {
                if (!(passenger instanceof ConductorEntity))
                    continue;
                BlockPos seatOf = cc.getSeatOf(passenger.getUUID());
                if (seatOf == null)
                    continue;
                Couple<Boolean> validSides = cc.conductorSeats.get(seatOf);
                if (validSides == null)
                    continue;
                if (validSides.getFirst() || validSides.getSecond())
                    railways$controllingConductors.add(passenger.getUUID());
            }
        }
        return original.call(instance);
    }

    @Inject(method = "write", at = @At("RETURN"))
    private void writeControllingConductors(DimensionPalette dimensions, HolderLookup.Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag tag = cir.getReturnValue();
        ListTag listTag = new ListTag();
        for (UUID uuid : railways$controllingConductors) {
            CompoundTag uuidTag = new CompoundTag();
            uuidTag.putUUID("UUID", uuid);
            listTag.add(uuidTag);
        }
        tag.put("ControllingConductors", listTag);

        if (railways$leadingBufferDistance != null)
            tag.putInt("LeadingBufferDistance", railways$leadingBufferDistance);
        if (railways$trailingBufferDistance != null)
            tag.putInt("TrailingBufferDistance", railways$trailingBufferDistance);
    }

    @Inject(method = "read", at = @At("RETURN"))
    private static void readControllingConductors(CompoundTag tag, HolderLookup.Provider registries, TrackGraph graph, DimensionPalette dimensions, CallbackInfoReturnable<Carriage> cir) {
        Carriage carriage = cir.getReturnValue();
        List<UUID> controllingConductors = ((ICarriageConductors) carriage).railways$getControllingConductors();
        controllingConductors.clear();
        if (tag.contains("ControllingConductors", Tag.TAG_LIST)) {
            ListTag listTag = tag.getList("ControllingConductors", Tag.TAG_COMPOUND);
            for (Tag item : listTag) {
                if (item instanceof CompoundTag uuidTag && uuidTag.hasUUID("UUID")) {
                    controllingConductors.add(uuidTag.getUUID("UUID"));
                }
            }
        }

        if (tag.contains("LeadingBufferDistance", Tag.TAG_INT))
            ((ICarriageBufferDistanceTracker) carriage).railways$setLeadingDistance(tag.getInt("LeadingBufferDistance"));

        if (tag.contains("TrailingBufferDistance", Tag.TAG_INT))
            ((ICarriageBufferDistanceTracker) carriage).railways$setTrailingDistance(tag.getInt("TrailingBufferDistance"));
    }

    @Inject(method = "travel", at = @At("HEAD"))
    private void markTravelStart(Level level, TrackGraph graph, double distance, TravellingPoint toFollowForward,
                                 TravellingPoint toFollowBackward, int type, CallbackInfoReturnable<Double> cir) {
        if (train.navigation.isActive()) // only do automatic stuff when automatically operated
            MixinVariables.trackEdgeCarriageTravelling = true;
    }

    @Inject(method = "travel", at = @At("RETURN"))
    private void markTravelEnd(Level level, TrackGraph graph, double distance, TravellingPoint toFollowForward,
                               TravellingPoint toFollowBackward, int type, CallbackInfoReturnable<Double> cir) {
        MixinVariables.trackEdgeCarriageTravelling = false;
    }

    @ModifyExpressionValue(method = "isOnIncompatibleTrack", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/bogey/AbstractBogeyBlock;isOnIncompatibleTrack(Lcom/simibubi/create/content/trains/entity/Carriage;Z)Z", ordinal = 0))
    private boolean allowUniversalTrackLeading(boolean original) {
        return railways$isIncompatible(original, true);
    }

    @ModifyExpressionValue(method = "isOnIncompatibleTrack", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/bogey/AbstractBogeyBlock;isOnIncompatibleTrack(Lcom/simibubi/create/content/trains/entity/Carriage;Z)Z", ordinal = 1))
    private boolean allowUniversalTrackTrailing(boolean original) {
        return railways$isIncompatible(original, false);
    }

    @Unique
    private boolean railways$isIncompatible(boolean original, boolean leading) {
        CarriageBogey bogey = leading ? leadingBogey() : trailingBogey();
        TravellingPoint point = leading ? getLeadingPoint() : getTrailingPoint();
        if (point.edge == null)
            return false;
        if (point.edge.getTrackMaterial().trackType == CRTrackMaterials.CRTrackType.UNIVERSAL)
            return false;
        if (CarriageBogeyUtils.getType(bogey).getTrackType(bogey.getStyle()) == CRTrackMaterials.CRTrackType.UNIVERSAL)
            return false;
        return original;
    }

    @Inject(method = "manageEntities", at = @At("HEAD"), cancellable = true)
    private void allowTravellingWithoutLevel(Level level, CallbackInfo ci) {
        if (level == null) ci.cancel();
    }
}
