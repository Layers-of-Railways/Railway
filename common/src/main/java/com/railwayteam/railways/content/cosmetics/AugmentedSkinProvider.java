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

package com.railwayteam.railways.content.cosmetics;

import java.util.UUID;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.util.DevCapeUtils;
import com.railwayteam.railways.util.Utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class AugmentedSkinProvider implements Supplier<PlayerSkin> {
    private static final ResourceLocation DEV_CAPE = Railways.asResource("textures/misc/dev_cape.png");
    private static final ResourceLocation DEVENV_SKIN = Railways.asResource("textures/misc/devenv_skin.png");

    private final UUID playerId;
    private final Supplier<PlayerSkin> inner;
    private @Nullable PlayerSkin innerCached = null;
    private @Nullable PlayerSkin cached = null;
    private boolean hadCape = false;

    public AugmentedSkinProvider(UUID playerId, Supplier<PlayerSkin> inner) {
        this.playerId = playerId;
        this.inner = inner;
    }

    @Override
    public PlayerSkin get() {
        boolean hasCape = DevCapeUtils.INSTANCE.useDevCape(playerId);
        PlayerSkin innerSkin = inner.get();
        PlayerSkin skin = innerSkin;
        if (cached == null || hadCape != hasCape || innerCached != skin) {
            boolean devEnv = Utils.isDevEnv();
            if (hasCape || devEnv) {
                skin = new PlayerSkin(
                    devEnv ? DEVENV_SKIN : skin.texture(),
                    devEnv ? null : skin.textureUrl(),
                    hasCape ? DEV_CAPE : skin.capeTexture(),
                    skin.elytraTexture(),
                    devEnv ? Model.WIDE : skin.model(),
                    skin.secure()
                );
            }

            hadCape = hasCape;
            cached = skin;
            innerCached = innerSkin;
        }
        return cached;
    }
}
