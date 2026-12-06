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

package com.railwayteam.railways.registry.commands;

import static com.railwayteam.railways.multiloader.ClientCommands.literal;
import static com.railwayteam.railways.multiloader.ClientCommands.sendSuccess;

import org.spongepowered.asm.mixin.MixinEnvironment;

import com.mojang.brigadier.builder.ArgumentBuilder;

import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public class MixinAuditCommand {
    public static ArgumentBuilder<SharedSuggestionProvider, ?> register() {
        return literal("mixin_audit")
            .requires(cs -> cs.hasPermission(0))
            .executes(ctx -> {
                MixinEnvironment.getCurrentEnvironment().audit();
                sendSuccess(ctx.getSource(), Component.literal("Audited mixins (see log for details)"));
                return 1;
            });
    }
}
