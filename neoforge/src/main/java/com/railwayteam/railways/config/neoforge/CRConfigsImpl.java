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

package com.railwayteam.railways.config.neoforge;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import org.apache.commons.lang3.tuple.Pair;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.toml.TomlParser;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.config.CClient;
import com.railwayteam.railways.config.CCommon;
import com.railwayteam.railways.config.CServer;
import com.railwayteam.railways.util.Utils;

import net.createmod.catnip.config.ConfigBase;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@EventBusSubscriber
public class CRConfigsImpl {
    private static final Map<ModConfig.Type, ConfigBase> CONFIGS = new EnumMap<>(ModConfig.Type.class);

    private static CClient client;
    private static CCommon common;
    private static CServer server;

    public static CClient client() {
        return client;
    }

    public static CCommon common() {
        return common;
    }

    public static CServer server() {
        return server;
    }

    public static ConfigBase byType(ModConfig.Type type) {
        return CONFIGS.get(type);
    }

    private static <T extends ConfigBase> T register(Supplier<T> factory, ModConfig.Type side) {
        Pair<T, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(builder -> {
            T config = factory.get();
            config.registerAll(builder);
            return config;
        });

        T config = specPair.getLeft();
        config.specification = specPair.getRight();
        CONFIGS.put(side, config);
        return config;
    }

    private static void registerCommon() {
        client = register(CClient::new, ModConfig.Type.CLIENT);
        common = register(CCommon::new, ModConfig.Type.COMMON);
        server = register(CServer::new, ModConfig.Type.SERVER);
    }

    public static void register(ModLoadingContext context, ModContainer container) {
        registerCommon();

        for (Map.Entry<ModConfig.Type, ConfigBase> pair : CONFIGS.entrySet())
            container.registerConfig(pair.getKey(), pair.getValue().specification);
    }

    @SubscribeEvent
    public static void onLoad(ModConfigEvent.Loading event) {
        for (ConfigBase config : CONFIGS.values())
            if (config.specification == event.getConfig()
                .getSpec())
                config.onLoad();
    }

    @SubscribeEvent
    public static void onReload(ModConfigEvent.Reloading event) {
        for (ConfigBase config : CONFIGS.values())
            if (config.specification == event.getConfig()
                .getSpec())
                config.onReload();
    }

    private static void preloadValues() {
        Path configDir = Utils.configDir();
        Path commonConfig = configDir.resolve(Railways.MOD_ID + "-common.toml");
        try (Reader reader = new FileReader(commonConfig.toFile())) {
            CommentedConfig config = new TomlParser().parse(reader);
            cachedDisableDatafixer = config.<Boolean>getRaw("disableDatafixer");
            cachedRegisterMissingTracks = config.<Boolean>getRaw("registerMissingTracks");
        } catch (IOException | ParsingException e) {
            cachedDisableDatafixer = null;
            cachedRegisterMissingTracks = null;
        }

        if (cachedDisableDatafixer == null)
            cachedDisableDatafixer = false;

        if (cachedRegisterMissingTracks == null)
            cachedRegisterMissingTracks = false;
    }


    private static Boolean cachedDisableDatafixer;
    private static Boolean cachedRegisterMissingTracks;

    public static boolean getDisableDatafixer() {
        if (common != null)
            return common.disableDatafixer.get();

        if (cachedDisableDatafixer == null) {
            preloadValues();
        }

        return cachedDisableDatafixer;
    }

    public static boolean getRegisterMissingTracks() {
        if (common != null)
            return common.registerMissingTracks.get();

        if (cachedRegisterMissingTracks == null) {
            preloadValues();
        }

        return cachedRegisterMissingTracks;
    }
}
