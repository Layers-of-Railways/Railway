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

package com.railwayteam.railways.content.semaphore;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.registry.CRBlockPartials;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum SemaphoreType {
    REGULAR,
    BRASS,
    DISTANT;

    @Environment(EnvType.CLIENT)
    public SemaphoreArmSet getArms() {
        boolean swap = CRConfigs.client().swapSemaphoreColors.get();
        return switch (this) {
            case REGULAR -> CRBlockPartials.SEMAPHORE_ARMS_RED;
            case BRASS -> swap ? CRBlockPartials.SEMAPHORE_ARMS_WHITE : CRBlockPartials.SEMAPHORE_ARMS_YELLOW;
            case DISTANT -> swap ? CRBlockPartials.SEMAPHORE_ARMS_YELLOW : CRBlockPartials.SEMAPHORE_ARMS_WHITE;
        };
    }
}
