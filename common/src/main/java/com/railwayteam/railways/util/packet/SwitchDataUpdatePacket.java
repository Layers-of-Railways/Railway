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

import org.jetbrains.annotations.NotNull;

import com.railwayteam.railways.content.switches.TrackSwitchBlock;
import com.railwayteam.railways.content.switches.TrainHUDSwitchExtension;
import com.railwayteam.railways.registry.CRPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.StreamCodec;

public class SwitchDataUpdatePacket implements ClientboundPacketPayload {
    public static final StreamCodec<ByteBuf, SwitchDataUpdatePacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public @NotNull SwitchDataUpdatePacket decode(@NotNull ByteBuf buf) {
            if (buf.readBoolean()) {
                return SwitchDataUpdatePacket.cleared();
            } else {
                return new SwitchDataUpdatePacket(
                    TrackSwitchBlock.SwitchState.values()[buf.readInt()],
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean()
                );
            }
        }

        @Override
        public void encode(@NotNull ByteBuf buf, @NotNull SwitchDataUpdatePacket value) {
            buf.writeBoolean(value.clear);
            if (value.clear) return;
            buf.writeInt(value.state.ordinal());
            buf.writeBoolean(value.automatic);
            buf.writeBoolean(value.isWrong);
            buf.writeBoolean(value.isLocked);
        }
    };

    private final TrackSwitchBlock.SwitchState state;
    private final boolean automatic;
    private final boolean isWrong;
    private final boolean isLocked;
    private final boolean clear;

    private SwitchDataUpdatePacket(TrackSwitchBlock.SwitchState state, boolean automatic, boolean isWrong, boolean isLocked, boolean clear) {
        this.state = state;
        this.automatic = automatic;
        this.isWrong = isWrong;
        this.isLocked = isLocked;
        this.clear = clear;
    }

    public SwitchDataUpdatePacket(@NotNull TrackSwitchBlock.SwitchState state, boolean automatic, boolean isWrong, boolean isLocked) {
        this(state, automatic, isWrong, isLocked, false);
    }

    private SwitchDataUpdatePacket() {
        this(null, false, false, false, true);
    }

    public static SwitchDataUpdatePacket cleared() {
        return new SwitchDataUpdatePacket();
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        if (clear) {
            TrainHUDSwitchExtension.switchState = null;
        } else {
            TrainHUDSwitchExtension.switchState = state;
            TrainHUDSwitchExtension.isAutomaticSwitch = automatic;
            TrainHUDSwitchExtension.isWrong = isWrong;
            TrainHUDSwitchExtension.isLocked = isLocked;
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.SWITCH_DATA_UPDATE;
    }
}
