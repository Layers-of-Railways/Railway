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

package com.railwayteam.railways.mixin_interfaces;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.trains.entity.Train;

public interface ILimitedGlobalStation extends ILimited {
    boolean railways$isStationEnabled();

    Train railways$getDisablingTrain();

    Train railways$orDisablingTrain(@Nullable Train before, @NotNull Train except);

    /**
     * Get a parked train in the same signal block as this station
     * @param except the train trying to navigate to/through here
     * @return the parked train
     */
    @Nullable Train railways$getSignalBlockDisablingTrain(@NotNull Train except);
}
