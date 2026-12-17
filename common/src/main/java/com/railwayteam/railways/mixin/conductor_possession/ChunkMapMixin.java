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
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.content.conductor.ConductorEntity;

import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * This mixin makes sure that chunks near cameras are properly sent to the player viewing it, as well as fixing block updates
 * not getting sent to chunks loaded by cameras
 * <p>
 * Confirmed compatible with SecurityCraft
 */
@Mixin(value = ChunkMap.class, priority = 1200)
public abstract class ChunkMapMixin {
    @Shadow
    abstract int getPlayerViewDistance(ServerPlayer player);

    @Shadow
    protected abstract void markChunkPendingToSend(ServerPlayer player, ChunkPos chunkPos);

    @Shadow
    private static void dropChunk(ServerPlayer player, ChunkPos chunkPos) {
        throw new AssertionError("Mixin failed to apply");
    }

    @Shadow
    private static void markChunkPendingToSend(ServerPlayer player, LevelChunk chunk) {
        throw new AssertionError("Mixin failed to apply");
    }

    /**
     * Sends chunks loaded by mounted conductors to the client.
     * Also drops chunks that were near a dismounted conductor.
     */
    @Inject(method = "updateChunkTracking", at = @At("HEAD"))
    private void railways$securitycraft$onUpdateChunkTracking(ServerPlayer player, CallbackInfo ci) {
        int viewDistance = getPlayerViewDistance(player);

        if (!(player.getCamera() instanceof ConductorEntity camera)) {
            // Do not consume the marker while the player is viewing some other camera or spectator entity.
            if (player.getCamera() == player && ConductorEntity.hasRecentlyDismounted(player)) {
                SectionPos playerPos = player.getLastSectionPos();

                // Resend the chunks around the player's body once. These chunks may have missed block and block-entity updates during possession.
                for (int x = playerPos.x() - viewDistance - 1; x <= playerPos.x() + viewDistance + 1; x++) {
                    for (int z = playerPos.z() - viewDistance - 1; z <= playerPos.z() + viewDistance + 1; z++) {
                        if (ChunkTrackingView.isInViewDistance(playerPos.x(), playerPos.z(), viewDistance, x, z)) {
                            markChunkPendingToSend(player, new ChunkPos(x, z));
                        }
                    }
                }
            }

            return;
        }

        if (camera.hasSentChunks()) {
            return;
        }

        ChunkPos oldPos = camera.oldChunkPos;
        ChunkPos newPos = camera.chunkPosition();
        SectionPos playerPos = player.getLastSectionPos();

        camera.oldChunkPos = newPos;

        // Unload chunks that left the camera's viewing area.
        if (oldPos != null) {
            for (int x = oldPos.x - viewDistance - 1; x <= oldPos.x + viewDistance + 1; x++) {
                for (int z = oldPos.z - viewDistance - 1; z <= oldPos.z + viewDistance + 1; z++) {
                    boolean wasLoaded = ChunkTrackingView.isInViewDistance(oldPos.x, oldPos.z, viewDistance, x, z);
                    boolean stillLoaded = ChunkTrackingView.isInViewDistance(newPos.x, newPos.z, viewDistance, x, z);
                    boolean playerLoaded = ChunkTrackingView.isInViewDistance(playerPos.x(), playerPos.z(), viewDistance, x, z);

                    if (wasLoaded && !stillLoaded && !playerLoaded) {
                        dropChunk(player, new ChunkPos(x, z));
                    }
                }
            }
        }

        // Load chunks newly entering the camera's viewing area.
        for (int x = newPos.x - viewDistance - 1; x <= newPos.x + viewDistance + 1; x++) {
            for (int z = newPos.z - viewDistance - 1; z <= newPos.z + viewDistance + 1; z++) {
                boolean wasLoaded = oldPos != null && ChunkTrackingView.isInViewDistance(oldPos.x, oldPos.z, viewDistance, x, z);
                boolean shouldLoad = ChunkTrackingView.isInViewDistance(newPos.x, newPos.z, viewDistance, x, z);
                // on the initial possession, we want to send all chunks to the conductor
                boolean playerLoaded = oldPos != null && ChunkTrackingView.isInViewDistance(playerPos.x(), playerPos.z(), viewDistance, x, z);

                if (shouldLoad && !wasLoaded && !playerLoaded) {
                    markChunkPendingToSend(player, new ChunkPos(x, z));
                }
            }
        }

        camera.setHasSentChunks(true);
    }

    /**
     * Allows chunks that are forceloaded near a currently active conductor to be sent to the player mounting the conductor.
     */
    @Inject(method = "onChunkReadyToSend", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getChunkTrackingView()Lnet/minecraft/server/level/ChunkTrackingView;"))
    private void railways$securitycraft$sendChunksToCameras(LevelChunk chunk, CallbackInfo ci, @Local ServerPlayer player) {
        ChunkPos pos = chunk.getPos();

        if ((player.getCamera() instanceof ConductorEntity camera && camera.getCameraChunks().contains(pos)))
            markChunkPendingToSend(player, chunk);
    }

    /**
     * Fixes block updates not getting sent to chunks around mounted conductors by marking all nearby chunks as tracked
     */
    @Inject(method = "isChunkTracked", at = @At("HEAD"), cancellable = true)
    private void railways$securitycraft$onIsChunkTracked(ServerPlayer player, int x, int z, CallbackInfoReturnable<Boolean> cir) {
        if ((player.getCamera() instanceof ConductorEntity camera && camera.getCameraChunks().contains(x, z)) && !player.connection.chunkSender.isPending(ChunkPos.asLong(x, z)))
            cir.setReturnValue(true);
    }

    @Inject(method = "dropChunk", at = @At("HEAD"), cancellable = true)
    private static void noDropConductorViewed(ServerPlayer player, ChunkPos chunkPos, CallbackInfo ci) {
        if (player.getCamera() instanceof ConductorEntity camera && camera.getCameraChunks().contains(chunkPos.x, chunkPos.z))
            ci.cancel();
    }
}
