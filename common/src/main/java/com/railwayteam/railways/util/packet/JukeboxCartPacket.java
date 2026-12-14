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

import com.railwayteam.railways.content.minecarts.MinecartJukebox;

import com.railwayteam.railways.registry.CRPackets;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record JukeboxCartPacket(int id, ItemStack record) implements ClientboundPacketPayload {
    public static final StreamCodec<RegistryFriendlyByteBuf, JukeboxCartPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, JukeboxCartPacket::id,
        ItemStack.OPTIONAL_STREAM_CODEC, JukeboxCartPacket::record,
        JukeboxCartPacket::new
    );

    public JukeboxCartPacket(Entity target, ItemStack disc) {
        this(target.getId(), disc);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        Level level = player.level;
        if (level != null) {
            Entity target = level.getEntity(this.id);
            if (target instanceof MinecartJukebox juke) {
                juke.insertRecord(this.record);
            }
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.JUKEBOX_CART;
    }
}
