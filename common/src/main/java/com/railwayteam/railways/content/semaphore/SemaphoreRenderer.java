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

package com.railwayteam.railways.content.semaphore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.simibubi.create.foundation.render.RenderTypes;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class SemaphoreRenderer extends SafeBlockEntityRenderer<SemaphoreBlockEntity> {
    public SemaphoreRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderSafe(SemaphoreBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        ms.pushPose();
        BlockState blockState = te.getBlockState();

        float yRot = AngleHelper.horizontalAngle(blockState.getValue(NixieTubeBlock.FACING)) + 180;

        TransformStack<PoseTransformStack> msr = TransformStack.of(ms);
        msr.center()
            .rotateYDegrees(yRot)
            .uncenter();

        float pos = te.armPosition.getValue(partialTicks);

        float target = te.armPosition.getChaseTarget();

        pos = (2 * pos - 1) * (target - 0.5f) + 0.5f;//flips pos between 0 and 1 depending on target

        float fallTime = 0.3f;
        if (pos < fallTime)
            pos = 1f - pos * pos / (fallTime * fallTime);
        else {

            pos = (pos - fallTime) / (1f - fallTime);
            float bounce = (float) (Math.exp(-pos * 4.0) * Math.sin(pos * Math.PI * 3.0));
            float smoothing = 0.1f;
            bounce = (float) Math.sqrt(bounce * bounce + smoothing * smoothing) - smoothing;
            pos = bounce / 3f;
        }

        pos = -(2 * pos - 1) * (target - 0.5f) + 0.5f;

        float angle = pos * 0.78f;

        boolean top = pos < 0.2;
        boolean bottom = pos > 0.8;
        boolean flipped = blockState.getValue(SemaphoreBlock.FLIPPED);
        boolean upside_down = blockState.getValue(SemaphoreBlock.UPSIDE_DOWN);
        PartialModel arm = te.type.getArms().get(flipped, upside_down);
        CachedBuffers.partial(arm, blockState)
            .light(light)
            .rotateCentered(angle * (upside_down ? -1 : 1), Direction.EAST)
            .renderInto(ms, buffer.getBuffer(RenderType.solid()));

        float renderTime = AnimationTickHolder.getRenderTime(te.getLevel());

        top = top && (renderTime % 40 < 3 || te.isValid);


        if ((top || bottom)) {
            ms.pushPose();
            if (upside_down) {
                if (bottom)
                    ms.translate(8 / 16.0, 9 / 16.0, 15 / 16.0);
                else
                    ms.translate(8 / 16.0, 4 / 16.0, 14 / 16.0);
            } else {
                if (bottom)
                    ms.translate(8 / 16.0, 7 / 16.0, 15 / 16.0);
                else
                    ms.translate(8 / 16.0, 12 / 16.0, 14 / 16.0);
            }

            boolean simplifiedRendering = CRConfigs.client().simplifySemaphoreRendering.get();


            if (!simplifiedRendering)
                CachedBuffers.partial(AllPartialModels.SIGNAL_WHITE_CUBE, blockState)
                    .light(0xF000F0)
                    .disableDiffuse()
                    .scale(1, 1, 1)
                    .renderInto(ms, buffer.getBuffer(RenderType.translucent()));


            CachedBuffers
                .partial(
                    bottom ? AllPartialModels.SIGNAL_WHITE_GLOW : te.type.getArms().glow(),
                    blockState)
                .light(0xF000F0)
                .disableDiffuse()
                .scale(1.5f, 2, 2)
                .scale(simplifiedRendering ? 1 + 10/16f : 1)
                .renderInto(ms, buffer.getBuffer(RenderTypes.additive()));

            CachedBuffers
                .partial(bottom ? CRBlockPartials.SEMAPHORE_LAMP_WHITE : te.type.getArms().lamp(), blockState)
                .light(0xF000F0)
                .disableDiffuse()
                .scale(1 + 1 / 16f)
                .renderInto(ms, buffer.getBuffer(simplifiedRendering ? RenderType.solid() : RenderTypes.additive()));


            ms.popPose();
        }

        ms.popPose();
    }
}
