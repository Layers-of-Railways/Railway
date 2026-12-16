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

package com.railwayteam.railways.neoforge;

import java.net.URI;
import java.util.HashSet;
import java.util.Set;

import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.ConfigurationFactory;
import org.apache.logging.log4j.core.config.ConfigurationSource;
import org.apache.logging.log4j.core.config.Configurator;

import com.railwayteam.railways.ModSetupLate;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.config.neoforge.CRConfigsImpl;
import com.railwayteam.railways.content.fuel.tank.FuelTankBlock;
import com.railwayteam.railways.multiloader.CommandRegistrar;
import com.railwayteam.railways.registry.CRPotatoProjectileTypes;
import com.railwayteam.railways.registry.neoforge.CRArmorMaterialsImpl;
import com.railwayteam.railways.registry.neoforge.CRBlockEntitiesImpl;
import com.railwayteam.railways.registry.neoforge.CRBlocksImpl;
import com.railwayteam.railways.registry.neoforge.CRCreativeModeTabsImpl;
import com.railwayteam.railways.registry.neoforge.CRDataComponentsImpl;
import com.railwayteam.railways.registry.neoforge.CRMountedStorageTypesImpl;
import com.railwayteam.railways.registry.neoforge.CRParticleTypesParticleEntryImpl;
import com.railwayteam.railways.util.Utils;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Railways.MOD_ID)
@EventBusSubscriber
public class RailwaysImpl {
    static IEventBus modEventBus;

    public RailwaysImpl(IEventBus modEventBus, ModContainer modContainer) {
        restoreLoggers();
        RailwaysImpl.modEventBus = modEventBus;
        CRCreativeModeTabsImpl.register(modEventBus);
        CRDataComponentsImpl.register(modEventBus);
        CRArmorMaterialsImpl.register(modEventBus);
        Railways.init();

        CRConfigsImpl.register(ModLoadingContext.get(), modContainer);

        CRParticleTypesParticleEntryImpl.register(modEventBus);

        modEventBus.addListener(RailwaysImpl::onCommonSetup);
        modEventBus.addListener(EventPriority.HIGHEST, RailwaysDataNeoForge::gatherDataHighPriority);
        modEventBus.addListener(EventPriority.LOWEST, RailwaysDataNeoForge::gatherData);
    }

    public static void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(Railways::postRegistrationInit);
    }

    @SubscribeEvent
    public static void onRegistration(RegisterEvent event) {
        if (event.getRegistryKey().equals(CreateRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION)) {
            CRPotatoProjectileTypes.registerBlockHitActions();
        }

        if (event.getRegistryKey().equals(Registries.TRIGGER_TYPE)) {
            ModSetupLate.registerAdvancements();
        }
    }

    public static void finalizeRegistrate() {
        Railways.registrate().registerEventListeners(modEventBus);
    }

    private static final Set<CommandRegistrar> commandRegistrars = new HashSet<>();

    public static void registerCommands(CommandRegistrar registrar) {
        commandRegistrars.add(registrar);
    }

    @SubscribeEvent
    public static void onCommandRegistration(RegisterCommandsEvent event) {
        CommandSelection selection = event.getCommandSelection();
        boolean dedicated = selection == CommandSelection.ALL || selection == CommandSelection.DEDICATED;
        commandRegistrars.forEach(registrar -> registrar.register(event.getDispatcher(), dedicated, event.getBuildContext()));
    }

    private static void restoreLoggers() {
        if (Utils.isDevEnv()) {

            if (Boolean.getBoolean("railways.dev.skipLoggerRestoration")) {
                return;
            }

            // restore our logging config, since forge likes to nuke it for fun
            for (String prop : new String[]{"log4j.configurationFile", "log4j2.configurationFile"}) {
                String file = System.getProperty(prop);
                if (file != null) {
                    Configurator.reconfigure(ConfigurationFactory.getInstance().getConfiguration(
                        LoggerContext.getContext(),
                        ConfigurationSource.fromUri(URI.create(file))
                    ));
                    break;
                }
            }
        }
    }

    public static void platformBasedRegistration() {
        BlockMovementChecks.registerAttachedCheck((BlockState state, Level world, BlockPos pos, Direction direction) -> {
            if (state.getBlock() instanceof FuelTankBlock && ConnectivityHandler.isConnected(world, pos, pos.relative(direction)))
                return CheckResult.SUCCESS;
            return CheckResult.PASS;
        });

        CRMountedStorageTypesImpl.init();
        CRBlocksImpl.init();
        CRBlockEntitiesImpl.init();
    }
}
