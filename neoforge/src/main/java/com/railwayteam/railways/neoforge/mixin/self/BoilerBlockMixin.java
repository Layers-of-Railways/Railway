/*
 * Steam 'n' Rails
 * Copyright (c) 2024 The Railways Team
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

package com.railwayteam.railways.neoforge.mixin.self;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;

import com.railwayteam.railways.content.palettes.boiler.BoilerBlock;
import com.simibubi.create.foundation.block.render.ReducedDestroyEffects;

import net.minecraft.world.level.block.Block;

import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

@Mixin(BoilerBlock.class)
public class BoilerBlockMixin extends Block {
    public BoilerBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeClient(Consumer<IClientBlockExtensions> consumer) {
        consumer.accept(new ReducedDestroyEffects());
    }
}
