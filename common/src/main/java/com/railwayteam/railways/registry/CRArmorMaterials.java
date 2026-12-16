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

package com.railwayteam.railways.registry;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

import org.jetbrains.annotations.ApiStatus.Internal;

import com.railwayteam.railways.Railways;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.crafting.Ingredient;

public class CRArmorMaterials {
    public static final Holder<ArmorMaterial> CONDUCTOR_CAP = register(
        "conductor_cap",
        newDefense(),
        0,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        0,
        0,
        () -> Ingredient.EMPTY
    );

    private static EnumMap<ArmorItem.Type, Integer> newDefense() {
        EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            map.put(type, 0);
        }
        return map;
    }

    @SuppressWarnings("SameParameterValue")
    private static Holder<ArmorMaterial> register(
        String name,
        EnumMap<ArmorItem.Type, Integer> defense,
        int enchantmentValue,
        Holder<SoundEvent> equipSound,
        float toughness,
        float knockbackResistance,
        Supplier<Ingredient> repairIngredient
    ) {
        List<Layer> layers = List.of(new ArmorMaterial.Layer(Railways.asResource(name)));
        EnumMap<ArmorItem.Type, Integer> defenseClone = new EnumMap<>(ArmorItem.Type.class);
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            defenseClone.put(type, defense.get(type));
        }

        return register(name, new ArmorMaterial(
            defenseClone,
            enchantmentValue,
            equipSound,
            repairIngredient,
            layers,
            toughness,
            knockbackResistance
        ));
    }

    @ExpectPlatform
    @Internal
    public static Holder<ArmorMaterial> register(String name, ArmorMaterial material) {
        throw new AssertionError();
    }

    public static void register() {
        Railways.LOGGER.info("Registering armor materials for " + Railways.NAME);
    }
}
