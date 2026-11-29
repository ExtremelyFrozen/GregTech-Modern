package com.modularmc.gtpm.common.data;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.block.MaterialBlock;
import com.modularmc.gtpm.api.block.MaterialPipeBlock;
import com.modularmc.gtpm.api.data.chemical.material.Material;
import com.modularmc.gtpm.api.data.chemical.material.properties.PropertyKey;
import com.modularmc.gtpm.api.data.tag.TagPrefix;
import com.modularmc.gtpm.api.item.MaterialBlockItem;
import com.modularmc.gtpm.api.item.MaterialPipeBlockItem;
import com.modularmc.gtpm.api.item.SurfaceRockBlockItem;
import com.modularmc.gtpm.api.registry.GTRegistries;
import com.modularmc.gtpm.api.registry.registrate.GTRegistrate;
import com.modularmc.gtpm.common.block.*;
import com.modularmc.gtpm.common.pipelike.cable.Insulation;
import com.modularmc.gtpm.common.pipelike.fluidpipe.FluidPipeType;
import com.modularmc.gtpm.common.pipelike.item.ItemPipeType;

import com.modularmc.mmclutils.utils.StringUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;
import com.modularmc.registrate.providers.core.ProviderType;
import com.modularmc.registrate.util.entry.BlockEntry;
import com.modularmc.registrate.util.nullness.NonNullBiConsumer;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;

import java.util.Map;

@SuppressWarnings("removal")
@TransVariants(keyPrefix = "block.gtpm",
               value = {
                       @Variant(id = "netherrack_nether_quartz_ore",
                                source = "Nether Quartz Ore",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "下界石英矿石")),
               })
public class GTMaterialBlocks {

    // Reference Table Builders
    static ImmutableTable.Builder<TagPrefix, Material, BlockEntry<? extends Block>> MATERIAL_BLOCKS_BUILDER = ImmutableTable
            .builder();
    static ImmutableMap.Builder<Material, BlockEntry<SurfaceRockBlock>> SURFACE_ROCK_BLOCKS_BUILDER = ImmutableMap
            .builder();
    static ImmutableTable.Builder<TagPrefix, Material, BlockEntry<CableBlock>> CABLE_BLOCKS_BUILDER = ImmutableTable
            .builder();
    static ImmutableTable.Builder<TagPrefix, Material, BlockEntry<FluidPipeBlock>> FLUID_PIPE_BLOCKS_BUILDER = ImmutableTable
            .builder();
    static ImmutableTable.Builder<TagPrefix, Material, BlockEntry<ItemPipeBlock>> ITEM_PIPE_BLOCKS_BUILDER = ImmutableTable
            .builder();

    // Reference Tables
    public static Table<TagPrefix, Material, BlockEntry<? extends Block>> MATERIAL_BLOCKS;
    public static Map<Material, BlockEntry<SurfaceRockBlock>> SURFACE_ROCK_BLOCKS;
    public static Table<TagPrefix, Material, BlockEntry<CableBlock>> CABLE_BLOCKS;
    public static Table<TagPrefix, Material, BlockEntry<FluidPipeBlock>> FLUID_PIPE_BLOCKS;
    public static Table<TagPrefix, Material, BlockEntry<ItemPipeBlock>> ITEM_PIPE_BLOCKS;

    // Material Blocks
    public static void generateMaterialBlocks() {
        GTPM.LOGGER.debug("Generating GTPM Material Blocks...");

        for (TagPrefix tagPrefix : GTRegistries.TAG_PREFIXES) {
            if (!TagPrefix.ORES.containsKey(tagPrefix) && tagPrefix.doGenerateBlock()) {
                for (Material material : GTRegistries.MATERIALS) {
                    GTRegistrate registrate = GTRegistrate.createIgnoringListenerErrors(material.getModid());
                    if (tagPrefix.doGenerateBlock(material)) {
                        registerMaterialBlock(tagPrefix, material, registrate);
                    }
                }
            }
        }
        GTPM.LOGGER.debug("Generating GTPM Material Blocks... Complete!");
    }

    private static void registerMaterialBlock(TagPrefix tagPrefix, Material material, GTRegistrate registrate) {
        MATERIAL_BLOCKS_BUILDER.put(tagPrefix, material, registrate
                .block(tagPrefix.idPattern().formatted(material.getName()),
                        properties -> tagPrefix.blockConstructor().create(properties, tagPrefix, material))
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> tagPrefix.blockProperties().properties().apply(p).noLootTable())
                .addLayer(tagPrefix.blockProperties().renderType())
                .transform(GTBlocks.unificationBlock(tagPrefix, material))
                .setData(ProviderType.BLOCKSTATE, NonNullBiConsumer.noop())
                .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                .setData(ProviderType.LOOT, NonNullBiConsumer.noop())
                .color(() -> MaterialBlock::tintedColor)
                .item((b, p) -> tagPrefix.blockItemConstructor().create(b, p, tagPrefix, material))
                .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop())
                .color(() -> () -> MaterialBlockItem.tintColor(material))
                .build()
                .register());
    }

    // Material Ore Blocks
    public static void generateOreBlocks() {
        GTPM.LOGGER.debug("Generating GTPM Ore Blocks...");
        for (Material material : GTRegistries.MATERIALS) {
            if (allowOreBlock(material)) {
                GTRegistrate registrate = GTRegistrate.createIgnoringListenerErrors(material.getModid());
                registerOreBlock(material, registrate);
            }
        }
        GTPM.LOGGER.debug("Generating GTPM Ore Blocks... Complete!");
    }

    private static boolean allowOreBlock(Material material) {
        return material.hasProperty(PropertyKey.ORE);
    }

    private static void registerOreBlock(Material material, GTRegistrate registrate) {
        for (var ore : TagPrefix.ORES.entrySet()) {
            if (ore.getKey().isIgnored(material)) continue;
            var oreTag = ore.getKey();
            final TagPrefix.OreType oreType = ore.getValue();
            String typePrefix = "";
            if (oreTag != TagPrefix.ore) {
                typePrefix = StringUtils.toLowerUnderscore(oreTag.name) + "_";
            }
            var entry = registrate.block("%s%s_ore".formatted(typePrefix, material.getName()),
                    properties -> oreTag.blockConstructor().create(properties, oreTag, material))
                    .initialProperties(() -> {
                        if (oreType.stoneType().get().isAir()) {
                            // if the block is not registered (yet), fallback to stone
                            return Blocks.IRON_ORE;
                        }
                        return oreType.stoneType().get().getBlock();
                    })
                    .properties(properties -> GTBlocks.copy(oreType.template().get(), properties).noLootTable())
                    .transform(GTBlocks.unificationBlock(oreTag, material))
                    .blockstate(() -> NonNullBiConsumer.noop())
                    .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                    .setData(ProviderType.LOOT, NonNullBiConsumer.noop())
                    .color(() -> MaterialBlock::tintedColor)
                    .item((b, p) -> oreTag.blockItemConstructor().create(b, p, oreTag, material))
                    .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop())
                    .color(() -> () -> MaterialBlockItem.tintColor(material))
                    .build()
                    .register();
            MATERIAL_BLOCKS_BUILDER.put(oreTag, material, entry);
        }
    }

    public static void buildMaterialBlockTable() {
        MATERIAL_BLOCKS = MATERIAL_BLOCKS_BUILDER.build();
        MATERIAL_BLOCKS_BUILDER = null;
    }

    // Material Ore Indicator Piles
    public static void generateOreIndicators() {
        GTPM.LOGGER.debug("Generating GTPM Surface Rock Indicator Blocks...");
        for (Material material : GTRegistries.MATERIALS) {
            if (allowOreIndicator(material)) {
                GTRegistrate registrate = GTRegistrate.createIgnoringListenerErrors(material.getModid());
                registerOreIndicator(material, registrate);
            }
        }
        SURFACE_ROCK_BLOCKS = SURFACE_ROCK_BLOCKS_BUILDER.build();
        SURFACE_ROCK_BLOCKS_BUILDER = null;
        GTPM.LOGGER.debug("Generating GTPM Surface Rock Indicator Blocks... Complete!");
    }

    private static boolean allowOreIndicator(Material material) {
        return material.hasProperty(PropertyKey.ORE);
    }

    private static void registerOreIndicator(Material material, GTRegistrate registrate) {
        var entry = registrate
                .block("%s_indicator".formatted(material.getName()), p -> new SurfaceRockBlock(p, material))
                .initialProperties(() -> Blocks.GRAVEL)
                .properties(p -> p.noLootTable().strength(0.25f))
                .addLayer(() -> RenderType::cutoutMipped)
                .transform(GTBlocks.unificationBlock(TagPrefix.surfaceRock, material))
                .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                .setData(ProviderType.LOOT, NonNullBiConsumer.noop())
                .setData(ProviderType.BLOCKSTATE, NonNullBiConsumer.noop())
                .color(() -> SurfaceRockBlock::tintedBlockColor)
                .item((b, p) -> SurfaceRockBlockItem.create(b, p, material))
                .color(() -> SurfaceRockBlock::tintedItemColor)
                .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop())
                .build()
                .register();
        SURFACE_ROCK_BLOCKS_BUILDER.put(material, entry);
    }

    // Material Cable & Wire Blocks
    public static void generateCableBlocks() {
        GTPM.LOGGER.debug("Generating GTPM Cable/Wire Blocks...");
        for (Insulation insulation : Insulation.values()) {
            for (Material material : GTRegistries.MATERIALS) {
                if (allowCableBlock(material, insulation)) {
                    GTRegistrate registrate = GTRegistrate.createIgnoringListenerErrors(material.getModid());
                    registerCableBlock(material, insulation, registrate);
                }
            }
        }
        CABLE_BLOCKS = CABLE_BLOCKS_BUILDER.build();
        CABLE_BLOCKS_BUILDER = null;
        GTPM.LOGGER.debug("Generating GTPM Cable/Wire Blocks... Complete!");
    }

    private static boolean allowCableBlock(Material material, Insulation insulation) {
        return material.hasProperty(PropertyKey.WIRE) && !insulation.tagPrefix.isIgnored(material) &&
                !(insulation.isCable() && material.getProperty(PropertyKey.WIRE).isSuperconductor());
    }

    private static void registerCableBlock(Material material, Insulation insulation, GTRegistrate registrate) {
        var entry = registrate
                .block("%s_%s".formatted(material.getName(), insulation.name),
                        p -> new CableBlock(p, insulation, material))
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.dynamicShape().noOcclusion().noLootTable().forceSolidOn())
                .addLayer(() -> RenderType::cutoutMipped)
                .addLayer(() -> RenderType::translucent)
                .transform(GTBlocks.unificationBlock(insulation.tagPrefix, material))
                .blockstate(() -> NonNullBiConsumer.noop())
                .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                .setData(ProviderType.LOOT, NonNullBiConsumer.noop())
                .color(() -> MaterialPipeBlock::tintedColor)
                .item(MaterialPipeBlockItem::new)
                .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop())
                .color(() -> MaterialPipeBlockItem::tintColor)
                .build()
                .register();
        CABLE_BLOCKS_BUILDER.put(insulation.tagPrefix, material, entry);
    }

    // Material Fluid Pipe Blocks
    public static void generateFluidPipeBlocks() {
        GTPM.LOGGER.debug("Generating GTPM Fluid Pipe Blocks...");
        for (var fluidPipeType : FluidPipeType.values()) {
            for (Material material : GTRegistries.MATERIALS) {
                if (allowFluidPipeBlock(material, fluidPipeType)) {
                    GTRegistrate registrate = GTRegistrate.createIgnoringListenerErrors(material.getModid());
                    registerFluidPipeBlock(material, fluidPipeType, registrate);
                }
            }
        }
        FLUID_PIPE_BLOCKS = FLUID_PIPE_BLOCKS_BUILDER.build();
        FLUID_PIPE_BLOCKS_BUILDER = null;
        GTPM.LOGGER.debug("Generating GTPM Fluid Pipe Blocks... Complete!");
    }

    private static boolean allowFluidPipeBlock(Material material, FluidPipeType fluidPipeType) {
        return material.hasProperty(PropertyKey.FLUID_PIPE) && !fluidPipeType.tagPrefix.isIgnored(material);
    }

    private static void registerFluidPipeBlock(Material material, FluidPipeType fluidPipeType,
                                               GTRegistrate registrate) {
        var entry = registrate
                .block("%s_%s_fluid_pipe".formatted(material.getName(), fluidPipeType.name),
                        p -> new FluidPipeBlock(p, fluidPipeType, material))
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> {
                    if (GTBlocks.doMetalPipe(material)) {
                        p.sound(GTSoundTypes.METAL_PIPE);
                    }
                    return p.dynamicShape().noOcclusion().noLootTable().forceSolidOn();
                })
                .addLayer(() -> RenderType::cutoutMipped)
                .addLayer(() -> RenderType::translucent)
                .transform(GTBlocks.unificationBlock(fluidPipeType.tagPrefix, material))
                .blockstate(() -> NonNullBiConsumer.noop())
                .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                .setData(ProviderType.LOOT, NonNullBiConsumer.noop())
                .color(() -> MaterialPipeBlock::tintedColor)
                .item(MaterialPipeBlockItem::new)
                .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop())
                .color(() -> MaterialPipeBlockItem::tintColor)
                .build()
                .register();
        FLUID_PIPE_BLOCKS_BUILDER.put(fluidPipeType.tagPrefix, material, entry);
    }

    // Material Item Pipe Blocks
    public static void generateItemPipeBlocks() {
        GTPM.LOGGER.debug("Generating GTPM Item Pipe Blocks...");
        for (var itemPipeType : ItemPipeType.values()) {
            for (Material material : GTRegistries.MATERIALS) {
                if (allowItemPipeBlock(material, itemPipeType)) {
                    GTRegistrate registrate = GTRegistrate.createIgnoringListenerErrors(material.getModid());
                    registerItemPipeBlock(material, itemPipeType, registrate);
                }
            }
        }
        ITEM_PIPE_BLOCKS = ITEM_PIPE_BLOCKS_BUILDER.build();
        ITEM_PIPE_BLOCKS_BUILDER = null;
        GTPM.LOGGER.debug("Generating GTPM Item Pipe Blocks... Complete!");
    }

    private static boolean allowItemPipeBlock(Material material, ItemPipeType itemPipeType) {
        return material.hasProperty(PropertyKey.ITEM_PIPE) && !itemPipeType.getTagPrefix().isIgnored(material);
    }

    private static void registerItemPipeBlock(Material material, ItemPipeType itemPipeType, GTRegistrate registrate) {
        var entry = registrate
                .block("%s_%s_item_pipe".formatted(material.getName(), itemPipeType.name),
                        p -> new ItemPipeBlock(p, itemPipeType, material))
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> {
                    if (GTBlocks.doMetalPipe(material)) {
                        p.sound(GTSoundTypes.METAL_PIPE);
                    }
                    return p.dynamicShape().noOcclusion().noLootTable().forceSolidOn();
                })
                .addLayer(() -> RenderType::cutoutMipped)
                .addLayer(() -> RenderType::translucent)
                .transform(GTBlocks.unificationBlock(itemPipeType.getTagPrefix(), material))
                .blockstate(() -> NonNullBiConsumer.noop())
                .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                .setData(ProviderType.LOOT, NonNullBiConsumer.noop())
                .color(() -> MaterialPipeBlock::tintedColor)
                .item(MaterialPipeBlockItem::new)
                .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop())
                .color(() -> MaterialPipeBlockItem::tintColor)
                .build()
                .register();
        ITEM_PIPE_BLOCKS_BUILDER.put(itemPipeType.getTagPrefix(), material, entry);
    }
}
