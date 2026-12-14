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

package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.cycle_menu.TagCycleHandlerServer;
import com.railwayteam.railways.registry.CRPackets;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

public record TagCycleSelectionPacket(Item target) implements ServerboundPacketPayload {
    public static final StreamCodec<RegistryFriendlyByteBuf, TagCycleSelectionPacket> STREAM_CODEC =
        ByteBufCodecs.registry(Registries.ITEM).map(TagCycleSelectionPacket::new, TagCycleSelectionPacket::target);

    @Override
    public void handle(ServerPlayer sender) {
        TagCycleHandlerServer.select(sender, target);
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.TAG_CYCLE_SELECTION;
    }
}
