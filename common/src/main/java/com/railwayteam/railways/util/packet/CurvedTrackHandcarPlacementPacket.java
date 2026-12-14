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

package com.railwayteam.railways.util.packet;

import org.apache.commons.lang3.mutable.MutableObject;

import com.railwayteam.railways.content.handcar.HandcarItem;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.trains.graph.TrackGraphLocation;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackTargetingBlockItem;
import com.simibubi.create.foundation.utility.CreateLang;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public record CurvedTrackHandcarPlacementPacket(BlockPos pos, BlockPos targetPos, int segment, boolean front, int slot) implements ServerboundPacketPayload {
    public static final StreamCodec<ByteBuf, CurvedTrackHandcarPlacementPacket> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, CurvedTrackHandcarPlacementPacket::pos,
        BlockPos.STREAM_CODEC, CurvedTrackHandcarPlacementPacket::targetPos,
        ByteBufCodecs.VAR_INT, CurvedTrackHandcarPlacementPacket::segment,
        ByteBufCodecs.BOOL, CurvedTrackHandcarPlacementPacket::front,
        ByteBufCodecs.VAR_INT, CurvedTrackHandcarPlacementPacket::slot,
        CurvedTrackHandcarPlacementPacket::new
    );

    private void actuallyHandle(ServerPlayer player, TrackBlockEntity be) {
        if (slot < 0 || slot >= 9 || player.getInventory().selected != slot)
            return;
        ItemStack stack = player.getInventory().getItem(slot);
        if (!(stack.getItem() instanceof HandcarItem handcarItem))
            return;

        BezierConnection bc = be.getConnections().get(targetPos);
        if (bc == null) return;

        MutableObject<TrackTargetingBlockItem.OverlapResult> result = new MutableObject<>(null);
        MutableObject<TrackGraphLocation> resultLoc = new MutableObject<>(null);
        HandcarItem.withGraphLocation(player.level, pos, front,
            new BezierTrackPointLocation(targetPos, segment), (overlap, location) -> {
                result.setValue(overlap);
                resultLoc.setValue(location);
            });

        TrackMaterial.TrackType trackType = bc.getMaterial().trackType;
        if (!(trackType == TrackMaterial.TrackType.STANDARD || trackType == CRTrackMaterials.CRTrackType.UNIVERSAL))
            return;

        if (result.getValue() == null) return;

        if (result.getValue().feedback != null) {
            player.displayClientMessage(CreateLang.translateDirect(result.getValue().feedback)
                .withStyle(ChatFormatting.RED), true);
            AllSoundEvents.DENY.play(player.level, null, pos, .5f, 1);
            return;
        }

        TrackGraphLocation loc = resultLoc.getValue();
        if (loc == null)
            return;

        if (handcarItem.placeHandcar(loc, player.level, player, pos)) {
            if (!player.isCreative())
                stack.shrink(1);
        }
    }

    @Override
    public void handle(ServerPlayer sender) {
        Level world = sender.level;
        if (world == null || !world.isLoaded(pos))
            return;
        if (!pos.closerThan(sender.blockPosition(), 64))
            return;
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof TrackBlockEntity tbe) {
            actuallyHandle(sender, tbe);
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.CURVED_TRACK_HANDCAR_PLACEMENT;
    }
}
