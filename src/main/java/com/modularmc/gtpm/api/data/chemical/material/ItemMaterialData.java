package com.modularmc.gtpm.api.data.chemical.material;

import com.modularmc.gtpm.api.data.chemical.material.MarkerMaterials.Color;
import com.modularmc.gtpm.api.data.chemical.material.stack.ItemMaterialInfo;
import com.modularmc.gtpm.api.data.chemical.material.stack.MaterialEntry;
import com.modularmc.gtpm.api.data.tag.TagPrefix;
import com.modularmc.gtpm.api.registry.GTRegistries;
import com.modularmc.gtpm.common.data.GTMaterialItems;
import com.modularmc.gtpm.common.data.GTMaterials;
import com.modularmc.gtpm.data.recipe.misc.StoneMachineRecipes;
import com.modularmc.gtpm.data.recipe.misc.WoodMachineRecipes;
import com.modularmc.gtpm.utils.memoization.MemoizedBlockSupplier;

import com.modularmc.mmclutils.api.inventory.ItemStackStrategy;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.Translation;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.DeferredHolder;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

@NullMarked
@Trans(key = "tag.item.c.ingots.clay",
       source = "Clay Ingot",
       translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "黏土锭"))
public class ItemMaterialData {

    /** Used for custom material data for items that do not fall into the normal "prefix, material" pair */
    public static final Map<Item, ItemMaterialInfo> ITEM_MATERIAL_INFO = new Object2ObjectOpenHashMap<>();
    private static final Map<Item, ItemMaterialInfo> REGISTERED_MATERIAL_INFO = new Object2ObjectOpenHashMap<>();
    private static boolean generatingRecipes;

    /** Mapping of an item to a "prefix, material" pair */
    public static final List<Pair<Supplier<? extends Item>, MaterialEntry>> ITEM_MATERIAL_ENTRY = new ArrayList<>();
    public static final Map<Item, MaterialEntry> ITEM_MATERIAL_ENTRY_COLLECTED = new Object2ObjectOpenHashMap<>();
    /** Mapping of a tag to a "prefix, material" pair */
    public static final Map<TagKey<Item>, MaterialEntry> TAG_MATERIAL_ENTRY = new Object2ObjectLinkedOpenHashMap<>();
    /** Mapping of a fluid to a material */
    public static final Map<Fluid, Material> FLUID_MATERIAL = new Object2ObjectOpenHashMap<>();
    /** Mapping of all items that represent a "prefix, material" pair */
    public static final Map<MaterialEntry, List<Supplier<? extends Item>>> MATERIAL_ENTRY_ITEM_MAP = new Object2ObjectOpenHashMap<>();
    public static final Map<MaterialEntry, List<Supplier<? extends Block>>> MATERIAL_ENTRY_BLOCK_MAP = new Object2ObjectOpenHashMap<>();
    /** Mapping of stone type blockState to "prefix, material" */
    public static final Map<Supplier<BlockState>, TagPrefix> ORES_INVERSE = new Object2ReferenceOpenHashMap<>();

    public static final Map<ItemStack, List<ItemStack>> UNRESOLVED_ITEM_MATERIAL_INFO = new Object2ObjectOpenCustomHashMap<>(
            ItemStackStrategy.comparingAllButCount());

    public static void registerMaterialInfo(ItemLike item, ItemMaterialInfo materialInfo) {
        Item key = item.asItem();
        if (!generatingRecipes) REGISTERED_MATERIAL_INFO.put(key, materialInfo);
        ITEM_MATERIAL_INFO.put(key, materialInfo);
    }

    public static @Nullable ItemMaterialInfo getMaterialInfo(ItemLike item) {
        return ITEM_MATERIAL_INFO.get(item.asItem());
    }

    public static void clearMaterialInfo(ItemLike item) {
        Item key = item.asItem();
        if (!generatingRecipes) REGISTERED_MATERIAL_INFO.remove(key);
        ITEM_MATERIAL_INFO.remove(key);
    }

    /**
     * Register Material Entry for an item
     *
     * @param supplier      a supplier to the item
     * @param materialEntry the entry to register
     */
    public static void registerMaterialEntry(Supplier<? extends ItemLike> supplier, MaterialEntry materialEntry) {
        registerItemEntry(supplier, materialEntry);
        ITEM_MATERIAL_ENTRY.add(Pair.of(() -> supplier.get().asItem(), materialEntry));
        var blockSupplier = convertToBlock(supplier);
        if (blockSupplier != null) {
            registerBlockEntry(blockSupplier, materialEntry);
        }
    }

    /**
     * @see #registerMaterialEntry(Supplier, MaterialEntry)
     */
    public static void registerMaterialEntries(Collection<Supplier<? extends ItemLike>> items,
                                               TagPrefix tagPrefix, Material material) {
        if (!items.isEmpty()) {
            MaterialEntry entry = new MaterialEntry(tagPrefix, material);
            for (var supplier : items) {
                registerMaterialEntry(supplier, entry);
            }
        }
    }

    /**
     * @see #registerMaterialEntry(Supplier, MaterialEntry)
     */
    public static void registerMaterialEntry(Supplier<? extends ItemLike> item, TagPrefix tagPrefix,
                                             Material material) {
        registerMaterialEntry(item, new MaterialEntry(tagPrefix, material));
    }

    /**
     * @see #registerMaterialEntry(Supplier, MaterialEntry)
     */
    public static void registerMaterialEntry(ItemLike item, TagPrefix tagPrefix, Material material) {
        registerMaterialEntry(() -> item, new MaterialEntry(tagPrefix, material));
    }

    private static void registerItemEntry(Supplier<? extends ItemLike> supplier, MaterialEntry materialEntry) {
        var items = MATERIAL_ENTRY_ITEM_MAP.computeIfAbsent(materialEntry, k -> new ObjectArrayList<>());
        boolean first = items.isEmpty();
        items.add(() -> supplier.get().asItem());
        if (TagPrefix.ORES.containsKey(materialEntry.tagPrefix()) &&
                !ORES_INVERSE.containsValue(materialEntry.tagPrefix())) {
            ORES_INVERSE.put(TagPrefix.ORES.get(materialEntry.tagPrefix()).stoneType(), materialEntry.tagPrefix());
        }
        if (!materialEntry.isEmpty()) {
            if (first) materialEntry.tagPrefix().localizeMaterialTags(materialEntry.material());
            for (TagKey<Item> tag : materialEntry.tagPrefix().getAllItemTags(materialEntry.material())) {
                TAG_MATERIAL_ENTRY.putIfAbsent(tag, materialEntry);
            }
        }
    }

    private static void registerBlockEntry(Supplier<? extends Block> supplier, MaterialEntry materialEntry) {
        MATERIAL_ENTRY_BLOCK_MAP.computeIfAbsent(materialEntry, k -> new ArrayList<>())
                .add(supplier);
    }

    @SuppressWarnings("unchecked")
    public static @Nullable Supplier<? extends Block> convertToBlock(Supplier<? extends ItemLike> supplier) {
        if (supplier instanceof DeferredHolder<?, ?> registryObject) {
            var key = registryObject.getKey();
            if (key.isFor(Registries.BLOCK)) {
                return (Supplier<? extends Block>) registryObject;
            }
        } else if (supplier instanceof MemoizedBlockSupplier<?> blockSupplier) {
            return blockSupplier;
        }
        return null;
    }

    public static void reinitializeMaterialData() {
        // Clear old data
        MATERIAL_ENTRY_ITEM_MAP.clear();
        MATERIAL_ENTRY_BLOCK_MAP.clear();
        ITEM_MATERIAL_ENTRY.clear();
        FLUID_MATERIAL.clear();

        // Restore vanilla unification entries before adding generated material items.
        registerMaterialEntry(Items.CLAY_BALL, TagPrefix.ingot, GTMaterials.Clay);

        registerMaterialEntry(Items.BLACK_DYE, TagPrefix.dye, Color.Black);
        registerMaterialEntry(Items.RED_DYE, TagPrefix.dye, Color.Red);
        registerMaterialEntry(Items.GREEN_DYE, TagPrefix.dye, Color.Green);
        registerMaterialEntry(Items.BROWN_DYE, TagPrefix.dye, Color.Brown);
        registerMaterialEntry(Items.BLUE_DYE, TagPrefix.dye, Color.Blue);
        registerMaterialEntry(Items.PURPLE_DYE, TagPrefix.dye, Color.Purple);
        registerMaterialEntry(Items.CYAN_DYE, TagPrefix.dye, Color.Cyan);
        registerMaterialEntry(Items.LIGHT_GRAY_DYE, TagPrefix.dye, Color.LightGray);
        registerMaterialEntry(Items.GRAY_DYE, TagPrefix.dye, Color.Gray);
        registerMaterialEntry(Items.PINK_DYE, TagPrefix.dye, Color.Pink);
        registerMaterialEntry(Items.LIME_DYE, TagPrefix.dye, Color.Lime);
        registerMaterialEntry(Items.YELLOW_DYE, TagPrefix.dye, Color.Yellow);
        registerMaterialEntry(Items.LIGHT_BLUE_DYE, TagPrefix.dye, Color.LightBlue);
        registerMaterialEntry(Items.MAGENTA_DYE, TagPrefix.dye, Color.Magenta);
        registerMaterialEntry(Items.ORANGE_DYE, TagPrefix.dye, Color.Orange);
        registerMaterialEntry(Items.WHITE_DYE, TagPrefix.dye, Color.White);

        for (TagPrefix prefix : GTRegistries.TAG_PREFIXES) {
            prefix.getIgnored().forEach((mat, items) -> registerMaterialEntries(items, prefix, mat));
        }
        GTMaterialItems.toUnify
                .forEach((materialEntry, supplier) -> registerMaterialEntry(supplier, materialEntry));
        WoodMachineRecipes.registerMaterialInfo();
        StoneMachineRecipes.registerMaterialInfo();
    }

    /** Rebuilds the effective material data for a recipe generation pass. */
    @ApiStatus.Internal
    public static void withRecipeMaterialInfo(Runnable generate) {
        var previous = new Object2ObjectOpenHashMap<>(ITEM_MATERIAL_INFO);
        generatingRecipes = true;
        ITEM_MATERIAL_INFO.clear();
        ITEM_MATERIAL_INFO.putAll(REGISTERED_MATERIAL_INFO);
        UNRESOLVED_ITEM_MATERIAL_INFO.clear();
        try {
            generate.run();
        } catch (RuntimeException | Error failure) {
            ITEM_MATERIAL_INFO.clear();
            ITEM_MATERIAL_INFO.putAll(previous);
            throw failure;
        } finally {
            UNRESOLVED_ITEM_MATERIAL_INFO.clear();
            generatingRecipes = false;
        }
    }

    @ApiStatus.Internal
    public static void resolveItemMaterialInfos() {
        var pending = UNRESOLVED_ITEM_MATERIAL_INFO.keySet().toArray(ItemStack[]::new);
        // Preserve the actual output count when looking up a recipe by an input stack.
        var outputs = new Object2ObjectOpenCustomHashMap<ItemStack, ItemStack>(pending.length,
                ItemStackStrategy.comparingAllButCount());
        for (var output : pending) outputs.put(output, output);
        for (var output : pending) resolveMaterialInfo(output, outputs);
    }

    private static @Nullable ItemMaterialInfo resolveMaterialInfo(ItemStack stack, Map<ItemStack, ItemStack> outputs) {
        var inputs = UNRESOLVED_ITEM_MATERIAL_INFO.get(stack);
        if (inputs == null) return getMaterialInfo(stack.getItem());
        var output = outputs.remove(stack);
        if (output == null) return null; // Skip an input that would close a recipe cycle.

        var materials = new Reference2LongOpenHashMap<Material>();
        for (var input : inputs) {
            var info = resolveMaterialInfo(input, outputs);
            if (info == null) continue;
            for (var material : info.getMaterials()) {
                materials.addTo(material.material(), material.amount() * input.getCount() / output.getCount());
            }
        }
        UNRESOLVED_ITEM_MATERIAL_INFO.remove(output);
        var info = getMaterialInfo(output.getItem());
        if (!materials.isEmpty()) {
            if (info != null) {
                for (var material : info.getMaterials()) materials.addTo(material.material(), material.amount());
            }
            info = new ItemMaterialInfo(materials);
            ITEM_MATERIAL_INFO.put(output.getItem(), info);
        }
        return info;
    }
}
