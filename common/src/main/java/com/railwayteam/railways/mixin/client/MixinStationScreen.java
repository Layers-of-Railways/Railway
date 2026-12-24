/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2026 The Railways Team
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

package com.railwayteam.railways.mixin.client;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.railwayteam.railways.content.schedule.StationLimit;
import com.railwayteam.railways.mixin_interfaces.ILimited;
import com.railwayteam.railways.api.mixincompat.ILimitedStationScreen;
import com.railwayteam.railways.registry.CRGuiTextures;
import com.railwayteam.railways.util.CRLang;
import com.railwayteam.railways.util.packet.StationEditLimitPacket;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainIconType;
import com.simibubi.create.content.trains.station.AbstractStationScreen;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.content.trains.station.StationScreen;
import com.simibubi.create.content.trains.station.TrainEditPacket;
import com.simibubi.create.foundation.gui.widget.Label;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.simibubi.create.foundation.gui.widget.SelectionScrollInput;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@Mixin(value = StationScreen.class, remap = false)
public abstract class MixinStationScreen extends AbstractStationScreen implements ILimitedStationScreen {
    @Shadow
    private EditBox trainNameBox;
    @Unique
    private StationLimit railways$limitMode;
    @Unique
    private Label railways$limitLabel;
    @Unique
    private ScrollInput railways$limitInput;
    @Unique
    private boolean railways$shouldShowLimit = true;
    @Unique
    private List<ResourceLocation> railways$iconTypes;
    @Unique
    private ScrollInput railways$iconTypeScroll;

    private MixinStationScreen(StationBlockEntity te, GlobalStation station) {
        super(te, station);
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/station/StationScreen;tickTrainDisplay()V"), remap = true)
    private void initCheckbox(CallbackInfo ci) {
        int x = guiLeft;
        int y = guiTop;

        int limitX = x + 103;
        int limitY = y + 102;
        railways$limitLabel = new Label(limitX + 2, limitY + 6, Component.empty()).withShadow();
        railways$limitInput = new SelectionScrollInput(limitX, limitY, 53, 16)
            .forOptions(CRLang.translatedOptions("station.train_limit", StationLimit.valuesAsString()))
            .titled(Component.translatable("railways.station.train_limit"))
            .addHint(Component.translatable("railways.station.train_limit.hint"))
            .calling(s -> {
                StationLimit mode = StationLimit.values()[s];
                railways$limitLabel.text = Component.translatable("railways.station.train_limit." + mode.getSerializedName() + ".short");
                railways$limitMode = mode;
            })
            .setState((station instanceof ILimited limited ? limited.railways$getStationLimit() : StationLimit.NORMAL).ordinal());
        railways$limitInput.onChanged();
        railways$limitInput.active = railways$limitLabel.active = railways$shouldShowLimit;
        if (railways$shouldShowLimit) {
            addRenderableWidget(railways$limitLabel);
            addRenderableWidget(railways$limitInput);
        }

        railways$iconTypes = TrainIconType.REGISTRY.keySet()
            .stream()
            .toList();
        railways$iconTypeScroll = new ScrollInput(x + 4, y + 17, 162, 14).titled(CreateLang.translateDirect("station.icon_type"));
        railways$iconTypeScroll.withRange(0, railways$iconTypes.size());
        railways$iconTypeScroll.withStepFunction(ctx -> -railways$iconTypeScroll.standardStep()
            .apply(ctx));
        railways$iconTypeScroll.calling(s -> {
            Train train = displayedTrain.get();
            if (train != null) {
                train.icon = TrainIconType.byId(railways$iconTypes.get(s));
                CatnipServices.NETWORK.sendToServer(new TrainEditPacket.Serverbound(train.id, trainNameBox.getValue(), train.icon.getId(), train.mapColorIndex));
            }
        });
        railways$iconTypeScroll.active = false;
    }

    @Override
    public void railways$setLimitControlsVisible(boolean visible) {
        railways$shouldShowLimit = visible;
        if (railways$limitInput.active && !visible) {
            railways$limitInput.active = railways$limitLabel.active = false;
            removeWidget(railways$limitInput);
            removeWidget(railways$limitLabel);
        } else if (!railways$limitInput.active && visible) {
            railways$limitInput.active = railways$limitLabel.active = true;
            addRenderableWidget(railways$limitInput);
            addRenderableWidget(railways$limitLabel);
        }
    }

    @Inject(method = "tickTrainDisplay", at = @At("HEAD"))
    private void tickIconScroll(CallbackInfo ci) {
        Train train = displayedTrain.get();

        if (train == null) {
            if (railways$iconTypeScroll.active) {
                railways$iconTypeScroll.active = false;
                removeWidget(railways$iconTypeScroll);
            }

            Train imminentTrain = getImminent();

            if (imminentTrain != null) {
                railways$iconTypeScroll.active = true;
                railways$iconTypeScroll.setState(railways$iconTypes.indexOf(imminentTrain.icon.getId()));
                addRenderableWidget(railways$iconTypeScroll);
            }
        }
    }

    @Inject(method = "renderWindow", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;II)V"))
    private void renderLimitScrollBackdrop(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        CRGuiTextures.STATION_LIMIT_OVERLAY.render(graphics, guiLeft + 89, guiTop + 103);
    }

    @Inject(method = "removed", at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/platform/services/NetworkHelper;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V", ordinal = 0))
    private void sendLimitMode(CallbackInfo ci) {
        if (railways$limitMode != null)
            CatnipServices.NETWORK.sendToServer(new StationEditLimitPacket(blockEntity.getBlockPos(), railways$limitMode));
    }
}
