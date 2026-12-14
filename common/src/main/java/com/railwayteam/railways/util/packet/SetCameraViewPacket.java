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

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.ConductorPossessionController;

import com.railwayteam.railways.registry.CRPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public record SetCameraViewPacket(int id) implements ClientboundPacketPayload {
    public static final StreamCodec<ByteBuf, SetCameraViewPacket> STREAM_CODEC = ByteBufCodecs.INT.map(
        SetCameraViewPacket::new,
        SetCameraViewPacket::id
    );

    public SetCameraViewPacket(Entity camera) {
        this(camera.getId());
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void handle(LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();
        Entity entity = player.level.getEntity(id);
        boolean isCamera = entity instanceof ConductorEntity;

        if (isCamera || entity instanceof Player) {
            mc.setCameraEntity(entity);

            if (isCamera) {
/*                ConductorPossessionController.previousCameraType = mc.options.getCameraType();
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.gui.setOverlayMessage(Utils.localize("mount.onboard", mc.options.keyShift.getTranslatedKeyMessage()), false);*/
                ConductorPossessionController.setRenderPosition(entity);
                if (player != null) {
                    player.xxa = 0.0f;
                    player.zza = 0.0f;
                    player.setJumping(false);
                }
            }
/*            else if (ConductorPossessionController.previousCameraType != null)
                mc.options.setCameraType(CameraController.previousCameraType);*/

            mc.levelRenderer.allChanged();

/*            if (isCamera) {
                CameraController.resetOverlaysAfterDismount = true;
                CameraController.saveOverlayStates();
                OverlayRegistry.enableOverlay(ForgeIngameGui.EXPERIENCE_BAR_ELEMENT, false);
                OverlayRegistry.enableOverlay(ForgeIngameGui.JUMP_BAR_ELEMENT, false);
                OverlayRegistry.enableOverlay(ForgeIngameGui.POTION_ICONS_ELEMENT, false);
                OverlayRegistry.enableOverlay(ClientHandler.cameraOverlay, true);
                OverlayRegistry.enableOverlay(ClientHandler.hotbarBindOverlay, false);
            }*/
        }
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CRPackets.SET_CAMERA_VIEW;
    }
}
