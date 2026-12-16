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

import static com.railwayteam.railways.util.BlockPosUtils.normalize;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.IConductorHoldingFakePlayer;
import com.railwayteam.railways.content.switches.TrackSwitch;
import com.railwayteam.railways.content.switches.TrackSwitchBlock.SwitchState;
import com.railwayteam.railways.mixin_interfaces.IBufferBlockCheckableNavigation;
import com.railwayteam.railways.mixin_interfaces.IBufferBlockedTrain;
import com.railwayteam.railways.mixin_interfaces.ICarriageBufferDistanceTracker;
import com.railwayteam.railways.mixin_interfaces.IDistanceTravelled;
import com.railwayteam.railways.mixin_interfaces.IGenerallySearchableNavigation;
import com.railwayteam.railways.mixin_interfaces.IHandcarTrain;
import com.railwayteam.railways.util.BlockPosUtils;
import com.railwayteam.railways.util.MixinVariables;
import com.railwayteam.railways.util.packet.SwitchDataUpdatePacket;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsBlock;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Navigation;
import com.simibubi.create.content.trains.entity.Train;

import net.createmod.catnip.data.Pair;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;

@Mixin(value = CarriageContraptionEntity.class, remap = false)
public abstract class MixinCarriageContraptionEntity extends OrientedContraptionEntity implements IDistanceTravelled {
    @Shadow
    private Carriage carriage;

    private MixinCarriageContraptionEntity(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Unique
    private boolean railways$fakePlayer = false;

    @Unique
    private double railways$distanceTravelled;

    @Inject(method = "control", at = @At("HEAD"))
    private void recordFakePlayer(BlockPos controlsLocalPos, Collection<Integer> heldControls, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (player.getGameProfile() == ConductorEntity.FAKE_PLAYER_PROFILE)
            railways$fakePlayer = true;
    }

    @WrapOperation(method = "control", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/CarriageContraptionEntity;canInteractWithBlock(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/phys/Vec3;D)Z", remap = true))
    private boolean railways$closerThan(CarriageContraptionEntity instance, Player player, Vec3 vec3, double distance, Operation<Boolean> original) {
        if (railways$fakePlayer) {
            railways$fakePlayer = false;
            return true;
        }
        return original.call(instance, player, vec3, distance);
    }

    @WrapOperation(method = "control", at = @At(value = "FIELD", target = "Lcom/simibubi/create/content/trains/entity/Train;throttle:D", opcode = Opcodes.GETFIELD))
    private double conductorSpeedControl(Train instance, Operation<Double> original, BlockPos controlsLocalPos, Collection<Integer> heldControls, Player player) {
        if (player instanceof IConductorHoldingFakePlayer conductorHolder && conductorHolder.getConductor() != null) {
            return Math.abs(conductorHolder.getConductor().getThrottle()) / 15.0d;
        }
        return original.call(instance);
    }

    @Inject(method = "control", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/Train;maxSpeed()F"))
    private void showSwitchOverlay(BlockPos controlsLocalPos, Collection<Integer> heldControls, Player player,
                                   CallbackInfoReturnable<Boolean> cir) {
        if (!(player instanceof ServerPlayer))
            return;
        Navigation nav = carriage.train.navigation;

        StructureBlockInfo info = contraption.getBlocks()
            .get(controlsLocalPos);
        Direction initialOrientation = getInitialOrientation().getCounterClockWise();
        boolean inverted = false;
        if (info != null && info.state().hasProperty(ControlsBlock.FACING))
            inverted = !info.state().getValue(ControlsBlock.FACING)
                .equals(initialOrientation);

        int targetSpeed = 0;
        if (heldControls.contains(0))
            targetSpeed++;
        if (heldControls.contains(1))
            targetSpeed--;

        if (inverted) {
            targetSpeed *= -1;
        }

        boolean spaceDown = heldControls.contains(4);

        double directedSpeed = targetSpeed != 0 ? targetSpeed : carriage.train.speed;
        boolean previouslySkippingSwitches = MixinVariables.temporarilySkipSwitches;
        MixinVariables.temporarilySkipSwitches = true;
        boolean forward = !carriage.train.doubleEnded || (directedSpeed != 0 ? directedSpeed > 0 : !inverted);
        Pair<TrackSwitch, Pair<Boolean, Optional<SwitchState>>> lookAheadData;
        try {
            lookAheadData = ((IGenerallySearchableNavigation) nav).railways$findNearestApproachableSwitch(forward);
        } finally {
            MixinVariables.temporarilySkipSwitches = previouslySkippingSwitches;
        }
        TrackSwitch lookAhead = lookAheadData == null ? null : lookAheadData.getFirst();
        boolean headOn = lookAheadData != null && lookAheadData.getSecond().getFirst();
        Optional<SwitchState> targetState = lookAheadData == null ? Optional.empty() : lookAheadData.getSecond().getSecond();

        if (lookAhead != null) {
            // try to reserve switch
            if (CRConfigs.server().flipDistantSwitches.get() && spaceDown && lookAhead.isAutomatic()
                && !lookAhead.isLocked() && !carriage.train.navigation.isActive()) {
                if (headOn) {
                    lookAhead.trySetSwitchState(SwitchState.fromSteerDirection(carriage.train.manualSteer, forward));
                } else targetState.ifPresent(lookAhead::trySetSwitchState);
            }
            boolean wrong = headOn ?
                SwitchState.fromSteerDirection(carriage.train.manualSteer, forward) != lookAhead.getSwitchState() :
                targetState.isPresent() && lookAhead.getSwitchState() != targetState.get();
            displayApproachSwitchMessage(player, lookAhead, wrong);
        } else
            cleanUpApproachSwitchMessage(player);
    }

    @Inject(method = "control", at = @At("TAIL"))
    private void railways$handcarHungerDepletion(BlockPos controlsLocalPos, Collection<Integer> heldControls, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (((IHandcarTrain) this.carriage.train).railways$isHandcar()
            && !player.getItemInHand(InteractionHand.MAIN_HAND).is(AllItems.EXTENDO_GRIP.get()))
            player.causeFoodExhaustion((float) Math.abs(carriage.train.speed) * CRConfigs.server().handcarHungerMultiplier.getF());
    }

    @Unique
    boolean railways$switchMessage = false;
    @Unique
    private WeakReference<Player> railways$switchMessagePlayer = new WeakReference<>(null);
    @Unique
    private SwitchState railways$lastSwitchState;
    @Unique
    private boolean railways$lastSwitchAutomatic;
    @Unique
    private boolean railways$lastSwitchWrong;
    @Unique
    private boolean railways$lastSwitchLocked;

    @Unique
    private void displayApproachSwitchMessage(Player player, TrackSwitch sw, boolean isWrong) {
        SwitchState state = sw.getSwitchState();
        boolean automatic = sw.isAutomatic();
        boolean locked = sw.isLocked();
        if (railways$switchMessage && player == railways$switchMessagePlayer.get() &&
            state == railways$lastSwitchState && automatic == railways$lastSwitchAutomatic &&
            isWrong == railways$lastSwitchWrong && locked == railways$lastSwitchLocked)
            return;
        sendSwitchInfo(player, state, automatic, isWrong, locked);
        railways$switchMessage = true;
        railways$switchMessagePlayer = new WeakReference<>(player);
        railways$lastSwitchState = state;
        railways$lastSwitchAutomatic = automatic;
        railways$lastSwitchWrong = isWrong;
        railways$lastSwitchLocked = locked;
    }

    @Unique
    private void cleanUpApproachSwitchMessage(Player player) {
        if (!railways$switchMessage)
            return;
        if (player instanceof ServerPlayer sp)
            CatnipServices.NETWORK.sendToClient(sp, SwitchDataUpdatePacket.cleared());
        railways$switchMessage = false;
        railways$switchMessagePlayer.clear();
        railways$lastSwitchState = null;
    }

    @Unique
    private void sendSwitchInfo(Player player, SwitchState state, boolean automatic, boolean isWrong, boolean isLocked) {
        if (player instanceof ServerPlayer sp)
            CatnipServices.NETWORK.sendToClient(sp, new SwitchDataUpdatePacket(state, automatic, isWrong, isLocked));
    }

    @Inject(method = "updateTrackGraph", at = @At(value = "FIELD", target = "Lcom/simibubi/create/content/trains/entity/Train;graph:Lcom/simibubi/create/content/trains/graph/TrackGraph;", opcode = Opcodes.H_PUTFIELD, ordinal = 0), cancellable = true)
    private void cancelDerailing(CallbackInfo ci) {
        if (CRConfigs.client().skipClientDerailing.get())
            ci.cancel();
    }

    @Inject(method = "tickContraption", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/CarriageContraptionEntity;tickActors()V"))
    private void setupBufferDistanceData(CallbackInfo ci) {
        ICarriageBufferDistanceTracker distanceTracker = (ICarriageBufferDistanceTracker) carriage;
        if (level.isClientSide) return;

        if (distanceTracker.railways$getLeadingDistance() != null && distanceTracker.railways$getTrailingDistance() != null)
            return;

        BlockPos leadingBogeyPos = null;
        BlockPos trailingBogeyPos = null;

        CarriageContraption cc = (CarriageContraption) contraption;

        BlockPos maxPos = new BlockPos(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
        BlockPos minPos = new BlockPos(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);

        for (Map.Entry<BlockPos, StructureBlockInfo> info : contraption.getBlocks().entrySet()) {
            minPos = BlockPosUtils.min(minPos, info.getKey());
            maxPos = BlockPosUtils.max(maxPos, info.getKey());
            if (info.getValue().state.getBlock() instanceof AbstractBogeyBlock<?>) {
                if (leadingBogeyPos == null) {
                    leadingBogeyPos = info.getKey();
                } else if (trailingBogeyPos == null) {
                    if (normalize(info.getKey().subtract(leadingBogeyPos)).equals(cc.getAssemblyDirection().getNormal())) {
                        trailingBogeyPos = info.getKey();
                    } else {
                        trailingBogeyPos = leadingBogeyPos;
                        leadingBogeyPos = info.getKey();
                    }
                }
            }
        }

        Direction.Axis axis = cc.getAssemblyDirection().getAxis();
        boolean forward = cc.getAssemblyDirection().getAxisDirection() == Direction.AxisDirection.POSITIVE;

        int leadingBounds = (int) (forward ? minPos.get(axis) : maxPos.get(axis));
        int trailingBounds = (int) (forward ? maxPos.get(axis) : minPos.get(axis));

        int leadingDistance = leadingBogeyPos == null ? 0 : Math.abs(leadingBounds - leadingBogeyPos.get(axis));
        if (trailingBogeyPos == null)
            trailingBogeyPos = leadingBogeyPos;
        int trailingDistance = trailingBogeyPos == null ? 0 : Math.abs(trailingBounds - trailingBogeyPos.get(axis));
        distanceTracker.railways$setLeadingDistance(leadingDistance);
        distanceTracker.railways$setTrailingDistance(trailingDistance);
    }

    @Inject(method = "control", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/Train;getCurrentStation()Lcom/simibubi/create/content/trains/station/GlobalStation;"))
    private void noBufferOverrun(BlockPos controlsLocalPos, Collection<Integer> heldControls, Player player,
                                 CallbackInfoReturnable<Boolean> cir, @Local(name = "targetSpeed") LocalIntRef targetSpeedRef) {
        double targetSpeed = targetSpeedRef.get();
        if (targetSpeed == 0) return;

        IBufferBlockedTrain bufferBlockedTrain = (IBufferBlockedTrain) carriage.train;

        // The control blocked update in Navigation assumes the train is going forward if it is stationary, so we need an extra check here
        if (!bufferBlockedTrain.railways$isControlBlocked() && bufferBlockedTrain.railways$getBlockedSign() == 0 && targetSpeed < 0) {
            ((IBufferBlockCheckableNavigation) carriage.train.navigation).railways$updateControlsBlock(true);
        }

        if (bufferBlockedTrain.railways$isControlBlocked()) {
            double blockedSign = bufferBlockedTrain.railways$getBlockedSign();
            if ((blockedSign == 0 && targetSpeed > 0) || blockedSign == Mth.sign(targetSpeed)) {
                targetSpeedRef.set(0);
            }
        }
    }

    @WrapOperation(method = "tickContraption", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/CarriageBogey;updateAngles(Lcom/simibubi/create/content/trains/entity/CarriageContraptionEntity;D)V", ordinal = 0))
    private void storeDistanceTravelled(CarriageBogey instance, CarriageContraptionEntity entity, double distanceMoved, Operation<Void> original) {
        original.call(instance, entity, distanceMoved);
        railways$distanceTravelled = distanceMoved;
    }

    @Override
    public double railways$getDistanceTravelled() {
        return railways$distanceTravelled;
    }
}
