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

package com.railwayteam.railways.registry;

import static com.railwayteam.railways.util.TextUtils.snakeCaseToTitleCase;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.google.common.collect.ImmutableList;
import com.railwayteam.railways.ModSetup;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.BuilderTransformers;
import com.railwayteam.railways.base.data.recipe.RailwaysRecipeProvider.Ingredients;
import com.railwayteam.railways.content.conductor.ConductorCapItem;
import com.railwayteam.railways.content.conductor.remote_lens.RemoteLensItem;
import com.railwayteam.railways.content.minecarts.MinecartJukebox;
import com.railwayteam.railways.content.minecarts.MinecartWorkbench;
import com.railwayteam.railways.content.palettes.painting.EmptyPaintPitcherItem;
import com.railwayteam.railways.content.palettes.painting.PaintBrushItem;
import com.railwayteam.railways.content.palettes.painting.PaintPitcherItem;
import com.railwayteam.railways.multiloader.CommonTags;
import com.railwayteam.railways.registry.CRPalettes.DyedOnlyPalettesColorList;
import com.railwayteam.railways.util.TextUtils;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.entry.ItemEntry;

import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MinecartItem;

public class CRItems {
    private static final CreateRegistrate REGISTRATE = Railways.registrate();

    public static final TagKey<Item> CONDUCTOR_CAPS = CRTags.AllItemTags.CONDUCTOR_CAPS.tag;

    public static TagKey<Item> makeItemTag(String mod, String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(mod, path));
    }

    private static ItemBuilder<? extends Item, ?> makeMinecart(String name, AbstractMinecart.Type type) {
        return REGISTRATE.item(name, (props) -> new MinecartItem(type, props))
            .model((ctx, prov) -> prov.withExistingParent(name, prov.mcLoc("item/minecart")).texture("layer0", prov.modLoc("item/" + name)));
    }

    public static Item woolByColor(DyeColor color) {
        return switch (color) {
            case WHITE -> Items.WHITE_WOOL;
            case ORANGE -> Items.ORANGE_WOOL;
            case MAGENTA -> Items.MAGENTA_WOOL;
            case LIGHT_BLUE -> Items.LIGHT_BLUE_WOOL;
            case YELLOW -> Items.YELLOW_WOOL;
            case LIME -> Items.LIME_WOOL;
            case PINK -> Items.PINK_WOOL;
            case GRAY -> Items.GRAY_WOOL;
            case LIGHT_GRAY -> Items.LIGHT_GRAY_WOOL;
            case CYAN -> Items.CYAN_WOOL;
            case PURPLE -> Items.PURPLE_WOOL;
            case BLUE -> Items.BLUE_WOOL;
            case BROWN -> Items.BROWN_WOOL;
            case GREEN -> Items.GREEN_WOOL;
            case RED -> Items.RED_WOOL;
            case BLACK -> Items.BLACK_WOOL;
        };
    }

    public static final ItemEntry<? extends Item> ITEM_BENCHCART = makeMinecart("benchcart", MinecartWorkbench.TYPE)
        .recipe((ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, ctx.get()).requires(Items.MINECART).requires(CommonTags.WORKBENCH.tag)
            .unlockedBy("hasitem", InventoryChangeTrigger.TriggerInstance.hasItems(Items.MINECART)).save(prov))
        .lang("Minecart with Workbench")
        .register();
    public static final ItemEntry<? extends Item> ITEM_JUKEBOXCART = makeMinecart("jukeboxcart", MinecartJukebox.TYPE)
        .recipe((ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, ctx.get()).requires(Items.MINECART).requires(Items.JUKEBOX)
            .unlockedBy("hasitem", InventoryChangeTrigger.TriggerInstance.hasItems(Items.MINECART)).save(prov))
        .lang("Minecart with Jukebox")
        .register();

    public static final ItemEntry<? extends RemoteLensItem> REMOTE_LENS = REGISTRATE.item("remote_lens", RemoteLensItem::new)
        .lang("Remote Lens")
        .register();

    public static final EnumMap<DyeColor, ItemEntry<ConductorCapItem>> ITEM_CONDUCTOR_CAP = new EnumMap<>(DyeColor.class);
    public static final EnumMap<DyeColor, ItemEntry<SequencedAssemblyItem>> ITEM_INCOMPLETE_CONDUCTOR_CAP = new EnumMap<>(DyeColor.class);

    public static final Map<TrackMaterial, ItemEntry<SequencedAssemblyItem>> ITEM_INCOMPLETE_TRACK = new HashMap<>();

    static {
        for (DyeColor color : DyeColor.values()) {
            String colorName = TextUtils.titleCaseConversion(color.getName().replace("_", " "));
            String colorReg = color.getName().toLowerCase(Locale.ROOT);
            ITEM_INCOMPLETE_CONDUCTOR_CAP.put(color, REGISTRATE.item(colorReg + "_incomplete_conductor_cap", SequencedAssemblyItem::new)
                .model(((dataGenContext, itemModelProvider) -> itemModelProvider.withExistingParent(colorReg + "_incomplete_conductor_cap", itemModelProvider.modLoc("item/incomplete_conductor_cap"))
                    .texture("cap", itemModelProvider.modLoc("entity/caps/" + colorReg + "_conductor_cap"))))
                .lang("Incomplete " + colorName + " Conductor's Cap")
                .register());
            ITEM_CONDUCTOR_CAP.put(color, REGISTRATE.item(colorReg + "_conductor_cap", p -> ConductorCapItem.create(p, color))
                .model(((dataGenContext, itemModelProvider) -> itemModelProvider.withExistingParent(colorReg + "_conductor_cap", itemModelProvider.modLoc("item/conductor_cap"))
                    .texture("cap", itemModelProvider.modLoc("entity/caps/" + colorReg + "_conductor_cap"))))
                .lang(colorName + " Conductor's Cap")
                .tag(CONDUCTOR_CAPS)
                .properties(p -> p.stacksTo(1))
                .recipe((ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ctx.get()) // combat because of armor
                    .requires(CONDUCTOR_CAPS)
                    .requires(Ingredients.dye(color))
                    .unlockedBy("hasitem", RegistrateRecipeProvider.has(CONDUCTOR_CAPS))
                    .save(prov, Railways.asResource("dying_existing_cap_" + colorReg)))
                .register());
        }

        for (TrackMaterial material : TrackMaterial.allFromMod(Railways.MOD_ID)) {
            ITEM_INCOMPLETE_TRACK.put(material, REGISTRATE.item("track_incomplete_" + material.resourceName(), SequencedAssemblyItem::new)
                .model((c, p) -> p.generated(c, Railways.asResource("item/track_incomplete/" + c.getName())))
                .lang("Incomplete " + material.langName + " Track")
                .register());
        }
    }

    static {
        ModSetup.usePalettesTab();
    }

    public static final ItemEntry<? extends PaintBrushItem> PAINT_BRUSH = REGISTRATE.item("paint_brush", PaintBrushItem::new)
        .properties(p -> p.durability(250))
        .lang("Paint Brush")
        .tag(ItemTags.VANISHING_ENCHANTABLE, ItemTags.DURABILITY_ENCHANTABLE)
        .register();

    public static final ItemEntry<? extends Item> EMPTY_PAINT_PITCHER = REGISTRATE.item("empty_paint_pitcher", EmptyPaintPitcherItem::create)
        .lang("Empty Paint Pitcher")
        .tag(AllTags.AllItemTags.UPRIGHT_ON_BELT.tag)
        .register();

    public static final ItemEntry<? extends PaintPitcherItem> SANDY_PITCHER = REGISTRATE.item("sandy_paint_pitcher", p -> PaintPitcherItem.create(p, null))
        .transform(BuilderTransformers.paintPitcher())
        .properties(p -> p.stacksTo(1))
        .tag(AllTags.AllItemTags.UPRIGHT_ON_BELT.tag)
        .tag(CRTags.AllItemTags.FILLED_PAINT_PITCHERS.tag)
        .lang("Sandy Paint Pitcher")
        .register();

    public static final DyedOnlyPalettesColorList<ItemEntry<? extends PaintPitcherItem>> PAINT_PITCHERS = new DyedOnlyPalettesColorList<>((color) -> {
        String colorReg = color.getSerializedName();
        String colorName = snakeCaseToTitleCase(colorReg);
        return REGISTRATE.item(colorReg + "_paint_pitcher", p -> PaintPitcherItem.create(p, color))
            .transform(BuilderTransformers.paintPitcher())
            .properties(p -> p.stacksTo(1))
            .tag(AllTags.AllItemTags.UPRIGHT_ON_BELT.tag)
            .tag(CRTags.AllItemTags.FILLED_PAINT_PITCHERS.tag)
            .lang(colorName + " Paint Pitcher")
            .register();
    });

    public static final List<ItemEntry<? extends PaintPitcherItem>> FILLED_PITCHERS = ImmutableList.<ItemEntry<? extends PaintPitcherItem>>builder()
        .addAll(PAINT_PITCHERS)
        .add(SANDY_PITCHER)
        .build();

    static {
        ModSetup.useBaseTab();
    }

    private static ItemEntry<SequencedAssemblyItem> sequencedIngredient(String name) {
        return REGISTRATE.item(name, SequencedAssemblyItem::new)
            .register();
    }

    @SuppressWarnings("EmptyMethod")
    public static void register() {
    }
}
