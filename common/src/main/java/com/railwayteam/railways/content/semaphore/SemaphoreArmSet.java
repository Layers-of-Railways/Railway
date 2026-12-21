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

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record SemaphoreArmSet(
    PartialModel arm,
    PartialModel armFlipped,
    PartialModel armUpsideDown,
    PartialModel armFlippedUpsideDown,
    PartialModel lamp,
    PartialModel glow
) {
    @Environment(EnvType.CLIENT)
    public PartialModel get(boolean flipped, boolean upsideDown) {
        return upsideDown
            ? (flipped ? armFlippedUpsideDown : armUpsideDown)
            : (flipped ? armFlipped : arm);
    }
}
