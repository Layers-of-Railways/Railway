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

package com.railwayteam.railways.neoforge.events;

import com.railwayteam.railways.content.fuel.LiquidFuelManager;
import com.railwayteam.railways.content.fuel.psi.PortableFuelInterfaceBlockEntity;
import com.railwayteam.railways.content.fuel.tank.FuelTankBlockEntity;
import com.railwayteam.railways.content.palettes.painting.neoforge.EmptyPaintPitcherItemImpl;
import com.railwayteam.railways.content.palettes.painting.neoforge.PaintPitcherItemImpl;
import com.railwayteam.railways.events.CommonEvents;

import net.minecraft.server.level.ServerPlayer;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber
public class CommonEventsNeoForge {
    @SubscribeEvent
    public static void onWorldTick(LevelTickEvent.Pre event) {
        CommonEvents.onWorldTickStart(event.getLevel());
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            CommonEvents.onPlayerJoin(player);
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        EmptyPaintPitcherItemImpl.registerCapabilities(event);
        PaintPitcherItemImpl.registerCapabilities(event);
        FuelTankBlockEntity.registerCapabilities(event);
        PortableFuelInterfaceBlockEntity.registerCapabilities(event);
    }

    /*private static final ResourceLocation conductorItemCap = Railways.asResource("conductor_item_capability");

    @SubscribeEvent
    public static void onCapabilitiesAttach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof ConductorEntity conductor) {
            event.addCapability(conductorItemCap, new ICapabilityProvider() {
                @NotNull
                @Override
                public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
                    if (cap != ForgeCapabilities.ITEM_HANDLER)
                        return LazyOptional.empty();
                    MountedToolbox toolbox = conductor.getToolbox();
                    if (toolbox == null)
                        return LazyOptional.empty();
                    return toolbox.getCapability(cap);
                }
            });
        }
    }*/

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD)
            CommonEvents.onTagsUpdated();
    }

    @SubscribeEvent
    public static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(LiquidFuelManager.ReloadListener.INSTANCE);
    }
}
