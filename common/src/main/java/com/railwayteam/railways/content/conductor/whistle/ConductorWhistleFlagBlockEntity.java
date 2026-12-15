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

package com.railwayteam.railways.content.conductor.whistle;

import java.util.List;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.schedule.Schedule;
import com.simibubi.create.content.trains.schedule.destination.DestinationInstruction;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ConductorWhistleFlagBlockEntity extends SmartBlockEntity implements TransformableBlockEntity {

    public TrackTargetingBehaviour<GlobalStation> station;
    private boolean tickedOnce = false;
    private DyeColor color = DyeColor.RED;

    public ConductorWhistleFlagBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(100);
    }

    protected String targetStationName() {
        return ConductorWhistleItem.SPECIAL_MARKER + this.getBlockPos().toShortString();
    }

    DyeColor getColor() {
        return color;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level.isClientSide)
            return;

        if (station.getEdgePoint() == null)
            station.tick();
        if (station.getEdgePoint() != null)
            station.getEdgePoint().name = targetStationName();

        if (tickedOnce) {
            boolean found = false;
            for (Train train : Create.RAILWAYS.trains.values()) {
                Schedule schedule = train.runtime == null ? null : train.runtime.getSchedule();
                if (schedule != null && schedule.entries.size() == 1 && schedule.entries.get(0).instruction instanceof DestinationInstruction destInst &&
                    destInst.getData() != null && destInst.getData().getString("Text").equals(targetStationName())) {
                    if (!train.runtime.completed) {
                        found = true;
                        break;
                    } else {
                        train.runtime.discardSchedule();
                    }
                }
            }
            if (!found) {
                level.setBlock(this.getBlockPos(), Blocks.AIR.defaultBlockState(), 3);
                return;
            }
        } else {
            tickedOnce = true;
        }
    }

    @Override
    public void transform(BlockEntity blockEntity, StructureTransform transform) {
        station.transform(blockEntity, transform);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        station = new TrackTargetingBehaviour<>(this, EdgePointType.STATION);
        behaviours.add(station);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putByte("SelectedColor", ConductorEntity.idFrom(color));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        color = ConductorEntity.colorFrom(tag.getByte("SelectedColor"));
    }
}
