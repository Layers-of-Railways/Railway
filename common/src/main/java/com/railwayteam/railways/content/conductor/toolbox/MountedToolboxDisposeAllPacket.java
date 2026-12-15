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

package com.railwayteam.railways.content.conductor.toolbox;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.registry.CRPackets;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandler;

import dev.architectury.injectables.annotations.ExpectPlatform;
import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public record MountedToolboxDisposeAllPacket(int toolboxCarrierId) implements ServerboundPacketPayload {
    public static final StreamCodec<ByteBuf, MountedToolboxDisposeAllPacket> STREAM_CODEC = ByteBufCodecs.INT.map(
        MountedToolboxDisposeAllPacket::new,
        MountedToolboxDisposeAllPacket::toolboxCarrierId
    );

    public MountedToolboxDisposeAllPacket(ConductorEntity entity) {
        this(entity.getId());
    }

    @Override
    public void handle(ServerPlayer player) {
        Level world = player.level;
        if (world.getEntity(toolboxCarrierId) instanceof ConductorEntity conductorEntity) {

            double maxRange = ToolboxHandler.getMaxRange(player);
            if (player.distanceToSqr(conductorEntity) > maxRange
                * maxRange)
                return;

            MountedToolbox toolbox = conductorEntity.getToolbox();
            if (toolbox == null)
                return;
            boolean sendData = doDisposal(toolbox, player, conductorEntity);

            if (sendData)
                ToolboxHandler.syncData(player);
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.MOUNTED_TOOLBOX_DISPOSE_ALL;
    }

    @ExpectPlatform
    public static boolean doDisposal(MountedToolbox toolbox, ServerPlayer player, ConductorEntity conductor) {
        throw new AssertionError();
    }
}
