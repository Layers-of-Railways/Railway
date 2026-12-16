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

package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.railwayteam.railways.mixin.AccessorTrainRelocator;
import com.railwayteam.railways.registry.CRPackets;
import com.simibubi.create.content.trains.entity.Train;

import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record ShadowTrainRestorePacket(Train train) implements ClientboundPacketPayload {
    public static final StreamCodec<RegistryFriendlyByteBuf, ShadowTrainRestorePacket> STREAM_CODEC =
        Train.STREAM_CODEC.map(ShadowTrainRestorePacket::new, ShadowTrainRestorePacket::train);

    @Override
    public void handle(LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player == null) return;

            AccessorTrainRelocator.railways$setRelocatingTrain(ShadowRealm.MARKER);
            AccessorTrainRelocator.railways$setRelocatingOrigin(mc.player.blockPosition());
            AccessorTrainRelocator.railways$setRelocatingEntityId(-1);
            ShadowRealm.clientShadowRestoringTrain = train;
        });
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.SHADOW_TRAIN_RESTORE;
    }
}
