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

package com.railwayteam.railways.mixin.conductor_possession;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.server.level.ChunkMap;

/**
 * This mixin makes sure that chunks near cameras are properly sent to the player viewing it, as well as fixing block updates
 * not getting sent to chunks loaded by cameras
 * <p>
 * Confirmed compatible with SecurityCraft
 */
@Mixin(value = ChunkMap.class, priority = 1200)
public abstract class ChunkMapMixin {
    // TODO: rewrite using ServerPlayer#getChunkTrackingView once we can debug
    /*@Shadow
    int viewDistance;

    @Shadow
    protected abstract void updateChunkTracking(ServerPlayer player, ChunkPos chunkPos, MutableObject<ClientboundLevelChunkWithLightPacket> packetCache, boolean wasLoaded, boolean load);

    *//**
     * Fixes block updates not getting sent to chunks loaded by cameras by returning the camera's SectionPos to the distance
     * checking methods
     *//*
    @SuppressWarnings("UnresolvedMixinReference")
    @Redirect(method = {
        "getPlayers",
        "lambda$setViewDistance$0", "m_ntjylyau", "method_17219" // these 3 all refer to the same thing with different mappings
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getLastSectionPos()Lnet/minecraft/core/SectionPos;"))
    private SectionPos railways$securitycraft$getCameraSectionPos(ServerPlayer player) {
        if (ConductorPossessionController.isPossessingConductor(player) || player.getCamera().getClass().getName().equals("net.geforcemods.securitycraft.entity.camera.SecurityCamera"))
            return SectionPos.of(player.getCamera());

        return player.getLastSectionPos();
    }

    *//**
     * Tracks chunks loaded by cameras to send them to the client, and tracks chunks around the player to properly update them
     * when they stop viewing a camera
     *//*
    @Inject(method = "move", at = @At(value = "TAIL"))
    private void railways$securitycraft$trackCameraLoadedChunks(ServerPlayer player, CallbackInfo callback) {
        if (!(player.getCamera() instanceof ConductorEntity camera)) {
            // Do not consume the marker while the player is viewing some other camera or spectator entity.
            if (player.getCamera() == player && ConductorEntity.hasRecentlyDismounted(player)) {
                SectionPos playerPos = player.getLastSectionPos();

                // Resend the chunks around the player's body once. These chunks may have missed block and block-entity updates during possession.
                for (int x = playerPos.x() - viewDistance - 1; x <= playerPos.x() + viewDistance + 1; x++) {
                    for (int z = playerPos.z() - viewDistance - 1; z <= playerPos.z() + viewDistance + 1; z++) {
                        if (ChunkTrackingView.isInViewDistance(playerPos.x(), playerPos.z(), viewDistance, x, z)) {
                            updateChunkTracking(player, new ChunkPos(x, z), new MutableObject<>(), false, true);
                        }
                    }
                }
            }

            return;
        }

        if (camera.hasSentChunks()) {
            return;
        }

        SectionPos oldPos = camera.oldSectionPos;
        SectionPos newPos = SectionPos.of(camera);
        SectionPos playerPos = player.getLastSectionPos();

        camera.oldSectionPos = newPos;

        // Unload chunks that left the camera's viewing area.
        if (oldPos != null) {
            for (int x = oldPos.x() - viewDistance - 1; x <= oldPos.x() + viewDistance + 1; x++) {
                for (int z = oldPos.z() - viewDistance - 1; z <= oldPos.z() + viewDistance + 1; z++) {
                    boolean wasLoaded = ChunkTrackingView.isInViewDistance(oldPos.x(), oldPos.z(), viewDistance, x, z);
                    boolean stillLoaded = ChunkTrackingView.isInViewDistance(newPos.x(), newPos.z(), viewDistance, x, z);
                    boolean playerLoaded = ChunkTrackingView.isInViewDistance(playerPos.x(), playerPos.z(), viewDistance, x, z);

                    if (wasLoaded && !stillLoaded && !playerLoaded) {
                        updateChunkTracking(player, new ChunkPos(x, z), new MutableObject<>(), true, false);
                    }
                }
            }
        }

        // Load chunks newly entering the camera's viewing area.
        for (int x = newPos.x() - viewDistance - 1; x <= newPos.x() + viewDistance + 1; x++) {
            for (int z = newPos.z() - viewDistance - 1; z <= newPos.z() + viewDistance + 1; z++) {
                boolean wasLoaded = oldPos != null && ChunkTrackingView.isInViewDistance(oldPos.x(), oldPos.z(), viewDistance, x, z);
                boolean shouldLoad = ChunkTrackingView.isInViewDistance(newPos.x(), newPos.z(), viewDistance, x, z);
                boolean playerLoaded = ChunkTrackingView.isInViewDistance(playerPos.x(), playerPos.z(), viewDistance, x, z);

                if (shouldLoad && !wasLoaded && !playerLoaded) {
                    updateChunkTracking(player, new ChunkPos(x, z), new MutableObject<>(), false, true);
                }
            }
        }

        camera.setHasSentChunks(true);
    }*/
}
