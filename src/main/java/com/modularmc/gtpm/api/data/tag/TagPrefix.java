package com.modularmc.gtpm.api.data.tag;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.block.MaterialBlock;
import com.modularmc.gtpm.api.block.OreBlock;
import com.modularmc.gtpm.api.data.chemical.material.ItemMaterialData;
import com.modularmc.gtpm.api.data.chemical.material.MarkerMaterial;
import com.modularmc.gtpm.api.data.chemical.material.Material;
import com.modularmc.gtpm.api.data.chemical.material.info.MaterialFlags;
import com.modularmc.gtpm.api.data.chemical.material.info.MaterialIconType;
import com.modularmc.gtpm.api.data.chemical.material.properties.OreProperty;
import com.modularmc.gtpm.api.data.chemical.material.properties.PropertyKey;
import com.modularmc.gtpm.api.data.chemical.material.stack.MaterialStack;
import com.modularmc.gtpm.api.item.MaterialBlockItem;
import com.modularmc.gtpm.api.item.TagPrefixItem;
import com.modularmc.gtpm.api.item.tool.GTToolType;
import com.modularmc.gtpm.api.registry.GTRegistries;
import com.modularmc.gtpm.api.registry.registrate.GTRegistrate;
import com.modularmc.gtpm.api.registry.registrate.provider.GTLanguageProvider;
import com.modularmc.gtpm.api.sync_system.FieldCodecs;
import com.modularmc.gtpm.common.data.GTBlocks;
import com.modularmc.gtpm.common.data.GTMaterialBlocks;
import com.modularmc.gtpm.common.data.GTMaterialItems;
import com.modularmc.gtpm.common.data.GTMaterials;
import com.modularmc.gtpm.config.GTPMConfigHolder;
import com.modularmc.gtpm.data.recipe.CustomTags;
import com.modularmc.gtpm.integration.xei.widgets.GTOreByProduct;
import com.modularmc.gtpm.utils.FormattingUtil;
import com.modularmc.gtpm.utils.TagUtil;
import com.modularmc.gtpm.utils.memoization.MemoizedBlockSupplier;

import com.modularmc.mmclutils.utils.StringUtils;
import com.modularmc.registrate.localization.LocalizationDeclaration;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;
import com.modularmc.registrate.providers.core.ProviderType;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import com.google.common.base.Preconditions;
import com.google.common.collect.Table;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

import static com.modularmc.gtpm.api.data.tag.TagPrefix.Conditions.*;
import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

@TransVariants(keyPrefix = "metaitem",
               value = {
                       @Variant(id = "crushed.tooltip.purify",
                                source = "Right click a Cauldron to get Purified Ore",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "右击盛有水的炼药锅以清洗")),
                       @Variant(id = "dust.tooltip.purify",
                                source = "Right click a Cauldron to get clean Dust",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "右击盛有水的炼药锅以清洗")),
               })
@SuppressWarnings("unused")
@Accessors(chain = true, fluent = true)
public class TagPrefix {

    public final static Map<String, TagPrefix> PREFIXES = new HashMap<>();
    public static final Map<TagPrefix, OreType> ORES = new Object2ObjectLinkedOpenHashMap<>();

    public static final Codec<TagPrefix> CODEC = Codec.STRING.flatXmap(
            str -> Optional.ofNullable(get(str)).map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "invalid TagPrefix: " + str)),
            prefix -> DataResult.success(prefix.name));

    static {
        FieldCodecs.register(TagPrefix.class, CODEC);
    }

    public static void init() {}

    public static TagPrefix get(String name) {
        return GTRegistries.TAG_PREFIXES.get(GTPM.id(name));
    }

    public boolean isEmpty() {
        return this == NULL_PREFIX;
    }

    public static final TagPrefix NULL_PREFIX = REGISTRATE.tagPrefix("null")
            .localization(text -> text.source("%s Null")
                    .translation(MinecraftLocale.ZH_CN, "%s Null"))
            .register();

    @TransVariants(keyPrefix = "tag.item.c",
                   value = {
                           @Variant(id = "ores",
                                    source = "Ores",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "矿石")),
                           @Variant(id = "ores_in_ground.stone",
                                    source = "Ores in Stone",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于石头的矿石")),
                   })
    public static final TagPrefix ore = REGISTRATE.tagPrefix("stone")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("%s Ore")
                    .translation(MinecraftLocale.ZH_CN, "%s矿石"))
            .registerOre(
                    Blocks.STONE::defaultBlockState, () -> GTMaterials.Stone, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/stone"), false, false, true)
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.granite",
           source = "Ores in Granite",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于花岗岩的矿石"))
    public static final TagPrefix oreGranite = REGISTRATE.tagPrefix("granite")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Granite %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "花岗岩%s矿石"))
            .registerOre(
                    Blocks.GRANITE::defaultBlockState, () -> GTMaterials.Granite, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DIRT).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/granite"))
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.diorite",
           source = "Ores in Diorite",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于闪长岩的矿石"))
    public static final TagPrefix oreDiorite = REGISTRATE.tagPrefix("diorite")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Diorite %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "闪长岩%s矿石"))
            .registerOre(
                    Blocks.DIORITE::defaultBlockState, () -> GTMaterials.Diorite, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/diorite"))
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.andesite",
           source = "Ores in Andesite",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于安山岩的矿石"))
    public static final TagPrefix oreAndesite = REGISTRATE.tagPrefix("andesite")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Andesite %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "安山岩%s矿石"))
            .registerOre(
                    Blocks.ANDESITE::defaultBlockState, () -> GTMaterials.Andesite, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DIRT).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/andesite"))
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.red_granite",
           source = "Ores in Red Granite",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于红花岗岩的矿石"))
    public static final TagPrefix oreRedGranite = REGISTRATE.tagPrefix("red_granite")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Red Granite %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "红花岗岩%s矿石"))
            .registerOre(() -> GTBlocks.RED_GRANITE.getDefaultState(), () -> GTMaterials.RedGranite,
                    BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).requiresCorrectToolForDrops()
                            .strength(3.0F, 3.0F),
                    GTPM.id("block/red_granite"))
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.marble",
           source = "Ores in Marble",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于大理岩的矿石"))
    public static final TagPrefix oreMarble = REGISTRATE.tagPrefix("marble")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Marble %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "大理岩%s矿石"))
            .registerOre(
                    () -> GTBlocks.MARBLE.getDefaultState(), () -> GTMaterials.Marble, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(3.0F, 3.0F),
                    GTPM.id("block/marble"))
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.deepslate",
           source = "Ores in Deepslate",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于深板岩的矿石"))
    public static final TagPrefix oreDeepslate = REGISTRATE.tagPrefix("deepslate")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Deepslate %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "深板岩%s矿石"))
            .registerOre(
                    Blocks.DEEPSLATE::defaultBlockState, () -> GTMaterials.Deepslate, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.DEEPSLATE).requiresCorrectToolForDrops().strength(4.5F, 3.0F)
                            .sound(SoundType.DEEPSLATE),
                    ResourceLocation.withDefaultNamespace("block/deepslate"), false, false, true)
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.tuff",
           source = "Ores in Tuff",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于凝灰岩的矿石"))
    public static final TagPrefix oreTuff = REGISTRATE.tagPrefix("tuff")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Tuff %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "凝灰岩%s矿石"))
            .registerOre(
                    Blocks.TUFF::defaultBlockState, () -> GTMaterials.Tuff, BlockBehaviour.Properties.of()
                            .mapColor(MapColor.TERRACOTTA_GRAY).requiresCorrectToolForDrops().strength(3.0F, 3.0F)
                            .sound(SoundType.TUFF),
                    ResourceLocation.withDefaultNamespace("block/tuff"))
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.sand",
           source = "Ores in Sand",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于沙子的矿石"))
    public static final TagPrefix oreSand = REGISTRATE.tagPrefix("sand")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_SHOVEL)
            .localization(text -> text.source("Sand %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "沙子%s矿石"))
            .registerOre(Blocks.SAND::defaultBlockState, () -> GTMaterials.SiliconDioxide,
                    BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.SNARE)
                            .strength(0.5F).sound(SoundType.SAND),
                    ResourceLocation.withDefaultNamespace("block/sand"), false, true, false)
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.red_sand",
           source = "Ores in Red Sand",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于红沙的矿石"))
    public static final TagPrefix oreRedSand = REGISTRATE.tagPrefix("redSand")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_SHOVEL)
            .localization(text -> text.source("Red Sand %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "红沙%s矿石"))
            .registerOre(Blocks.RED_SAND::defaultBlockState, () -> GTMaterials.SiliconDioxide,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.SNARE)
                            .strength(0.5F).sound(SoundType.SAND),
                    ResourceLocation.withDefaultNamespace("block/red_sand"), false, true, false)
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.gravel",
           source = "Ores in Gravel",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于沙砾的矿石"))
    public static final TagPrefix oreGravel = REGISTRATE.tagPrefix("gravel")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_SHOVEL)
            .localization(text -> text.source("Gravel %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "沙砾%s矿石"))
            .registerOre(Blocks.GRAVEL::defaultBlockState, () -> GTMaterials.Flint,
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.SNARE)
                            .strength(0.6F).sound(SoundType.GRAVEL),
                    ResourceLocation.withDefaultNamespace("block/gravel"), false, true, false)
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.basalt",
           source = "Ores in Basalt",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于玄武岩的矿石"))
    public static final TagPrefix oreBasalt = REGISTRATE.tagPrefix("basalt")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Basalt %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "玄武岩%s矿石"))
            .registerOre(Blocks.BASALT::defaultBlockState, () -> GTMaterials.Basalt,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                            .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.5F, 4.2F)
                            .sound(SoundType.BASALT),
                    ResourceLocation.withDefaultNamespace("block/basalt"), true)
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.netherrack",
           source = "Ores in Netherrack",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于下界岩的矿石"))
    public static final TagPrefix oreNetherrack = REGISTRATE.tagPrefix("netherrack")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Nether %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "下界岩%s矿石"))
            .registerOre(Blocks.NETHERRACK::defaultBlockState, () -> GTMaterials.Netherrack,
                    BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops().strength(3.0F, 3.0F).sound(SoundType.NETHER_ORE),
                    ResourceLocation.withDefaultNamespace("block/netherrack"), true, false, true)
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.blackstone",
           source = "Ores in Blackstone",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于黑石的矿石"))
    public static final TagPrefix oreBlackstone = REGISTRATE.tagPrefix("blackstone")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("Blackstone %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "黑石%s矿石"))
            .registerOre(Blocks.BLACKSTONE::defaultBlockState, () -> GTMaterials.Blackstone,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                            .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                            .strength(3.0F, 3.0F),
                    ResourceLocation.withDefaultNamespace("block/blackstone"), true, false, false)
            .register();

    @Trans(key = "tag.item.c.ores_in_ground.endstone",
           source = "Ores in End Stone",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "赋存于末地石的矿石"))
    public static final TagPrefix oreEndstone = REGISTRATE.tagPrefix("endstone")
            .oreTagPrefix()
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .localization(text -> text.source("End %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "末地石%s矿石"))
            .registerOre(Blocks.END_STONE::defaultBlockState, () -> GTMaterials.Endstone,
                    BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops().strength(4.5F, 9.0F),
                    ResourceLocation.withDefaultNamespace("block/end_stone"), true, false, true)
            .register();

    @Trans(key = "tag.item.c.raw_materials",
           source = "Raw Materials",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "粗矿"))
    public static final TagPrefix rawOre = REGISTRATE.tagPrefix("raw")
            .localization(text -> text.source("Raw %s")
                    .translation(MinecraftLocale.ZH_CN, "粗%s"))
            .idPattern("raw_%s")
            .defaultTagPath("raw_materials/%s")
            .unformattedTagPath("raw_materials")
            .materialIconType(MaterialIconType.rawOre)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .register();

    public static final TagPrefix rawOreBlock = REGISTRATE.tagPrefix("rawOreBlock")
            .localization(text -> text.source("Block of Raw %s")
                    .translation(MinecraftLocale.ZH_CN, "粗%s块"))
            .idPattern("raw_%s_block")
            .defaultTagPath("storage_blocks/raw_%s")
            .unformattedTagPath("storage_blocks")
            .materialIconType(MaterialIconType.rawOreBlock)
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .unificationEnabled(true)
            .generateBlock(true)
            .generationCondition(hasOreProperty)
            .register();

    @Trans(key = "tag.item.c.refined_ores",
           source = "Refined Ores",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "精炼矿石"))
    public static final TagPrefix crushedRefined = REGISTRATE.tagPrefix("refinedOre")
            .localization(text -> text.source("Refined %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "精炼%s矿石"))
            .idPattern("refined_%s_ore")
            .defaultTagPath("refined_ores/%s")
            .defaultTagPath("refined_ores")
            .materialIconType(MaterialIconType.crushedRefined)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .register();

    @TransVariants(keyPrefix = "tag.item.c",
                   value = {
                           @Variant(id = "purified_ores",
                                    source = "Purified Ores",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "纯净矿石")),
                           @Variant(id = "siftables",
                                    source = "Siftable Materials",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可筛选材料")),
                   })
    public static final TagPrefix crushedPurified = REGISTRATE.tagPrefix("purifiedOre")
            .localization(text -> text.source("Purified %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "纯净%s矿石"))
            .idPattern("purified_%s_ore")
            .defaultTagPath("purified_ores/%s")
            .defaultTagPath("purified_ores")
            .customTagPredicate("siftables", false, m -> m.hasProperty(PropertyKey.GEM))
            .materialIconType(MaterialIconType.crushedPurified)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .register();

    @Trans(key = "tag.item.c.crushed_ores",
           source = "Crushed Ores",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "粉碎矿石"))
    public static final TagPrefix crushed = REGISTRATE.tagPrefix("crushedOre")
            .localization(text -> text.source("Crushed %s Ore")
                    .translation(MinecraftLocale.ZH_CN, "粉碎%s矿石"))
            .idPattern("crushed_%s_ore")
            .defaultTagPath("crushed_ores/%s")
            .unformattedTagPath("crushed_ores")
            .materialIconType(MaterialIconType.crushed)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .tooltip((mat, tooltips) -> tooltips.add(Component.translatable("metaitem.crushed.tooltip.purify")))
            .register();

    // A hot Ingot, which has to be cooled down by a Vacuum Freezer.
    @Trans(key = "tag.item.c.hot_ingots",
           source = "Hot Ingots",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "热锭"))
    public static final TagPrefix ingotHot = REGISTRATE.tagPrefix("hotIngot")
            .localization(text -> text.source("Hot %s Ingot")
                    .translation(MinecraftLocale.ZH_CN, "热%s锭"))
            .idPattern("hot_%s_ingot")
            .defaultTagPath("hot_ingots/%s")
            .unformattedTagPath("hot_ingots")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.ingotHot)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(
                    hasBlastProperty.and(mat -> mat.getProperty(PropertyKey.BLAST).getBlastTemperature() > 1750))
            .register();

    // A regular Ingot.
    @Trans(key = "tag.item.c.ingots",
           source = "Ingots",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "锭"))
    public static final TagPrefix ingot = REGISTRATE.tagPrefix("ingot")
            .localization(text -> text.source("%s Ingot")
                    .translation(MinecraftLocale.ZH_CN, "%s锭"))
            .defaultTagPath("ingots/%s")
            .unformattedTagPath("ingots")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.ingot)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasIngotProperty)
            .register();

    // A regular Gem worth one Dust.
    @Trans(key = "tag.item.c.gems",
           source = "Gems",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "宝石"))
    public static final TagPrefix gem = REGISTRATE.tagPrefix("gem")
            .localization(text -> text.source("%s")
                    .translation(MinecraftLocale.ZH_CN, "%s"))
            .defaultTagPath("gems/%s")
            .unformattedTagPath("gems")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.gem)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasGemProperty)
            .register();

    // A regular Gem worth one small Dust.
    @Trans(key = "tag.item.c.chipped_gems",
           source = "Chipped Gems",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "破碎宝石"))
    public static final TagPrefix gemChipped = REGISTRATE.tagPrefix("chippedGem")
            .localization(text -> text.source("Chipped %s")
                    .translation(MinecraftLocale.ZH_CN, "破碎的%s"))
            .idPattern("chipped_%s_gem")
            .defaultTagPath("chipped_gems/%s")
            .unformattedTagPath("chipped_gems")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.gemChipped)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(
                    hasGemProperty.and(unused -> GTPMConfigHolder.INSTANCE.recipes.generateLowQualityGems))
            .register();

    // A regular Gem worth two small Dusts.
    @Trans(key = "tag.item.c.flawed_gems",
           source = "Flawed Gems",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "有瑕宝石"))
    public static final TagPrefix gemFlawed = REGISTRATE.tagPrefix("flawedGem")
            .localization(text -> text.source("Flawed %s")
                    .translation(MinecraftLocale.ZH_CN, "有瑕的%s"))
            .idPattern("flawed_%s_gem")
            .defaultTagPath("flawed_gems/%s")
            .unformattedTagPath("flawed_gems")
            .materialAmount(GTValues.M / 2)
            .materialIconType(MaterialIconType.gemFlawed)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(
                    hasGemProperty.and(unused -> GTPMConfigHolder.INSTANCE.recipes.generateLowQualityGems))
            .register();

    // A regular Gem worth two Dusts.
    @Trans(key = "tag.item.c.flawless_gems",
           source = "Flawless Gems",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "无瑕宝石"))
    public static final TagPrefix gemFlawless = REGISTRATE.tagPrefix("flawlessGem")
            .localization(text -> text.source("Flawless %s")
                    .translation(MinecraftLocale.ZH_CN, "无瑕的%s"))
            .idPattern("flawless_%s_gem")
            .defaultTagPath("flawless_gems/%s")
            .unformattedTagPath("flawless_gems")
            .materialAmount(GTValues.M * 2)
            .maxStackSize(32)
            .materialIconType(MaterialIconType.gemFlawless)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasGemProperty)
            .register();

    // A regular Gem worth four Dusts.
    @Trans(key = "tag.item.c.exquisite_gems",
           source = "Exquisite Gems",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "精致宝石"))
    public static final TagPrefix gemExquisite = REGISTRATE.tagPrefix("exquisiteGem")
            .localization(text -> text.source("Exquisite %s")
                    .translation(MinecraftLocale.ZH_CN, "精致的%s"))
            .idPattern("exquisite_%s_gem")
            .defaultTagPath("exquisite_gems/%s")
            .unformattedTagPath("exquisite_gems")
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.gemExquisite)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasGemProperty)
            .register();

    // 1/4th of a Dust.
    @Trans(key = "tag.item.c.small_dusts",
           source = "Small Piles of Dust",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "小堆粉"))
    public static final TagPrefix dustSmall = REGISTRATE.tagPrefix("smallDust")
            .localization(text -> text.source("Small Pile of %s Dust")
                    .translation(MinecraftLocale.ZH_CN, "小堆%s粉"))
            .idPattern("small_%s_dust")
            .defaultTagPath("small_dusts/%s")
            .unformattedTagPath("small_dusts")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.dustSmall)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasDustProperty)
            .register();

    // 1/9th of a Dust.
    @Trans(key = "tag.item.c.tiny_dusts",
           source = "Tiny Piles of Dust",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "小撮粉"))
    public static final TagPrefix dustTiny = REGISTRATE.tagPrefix("tinyDust")
            .localization(text -> text.source("Tiny Pile of %s Dust")
                    .translation(MinecraftLocale.ZH_CN, "小撮%s粉"))
            .idPattern("tiny_%s_dust")
            .defaultTagPath("tiny_dusts/%s")
            .unformattedTagPath("tiny_dusts")
            .materialAmount(GTValues.M / 9)
            .materialIconType(MaterialIconType.dustTiny)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasDustProperty)
            .register();

    // Dust with impurities. 1 Unit of Main Material and 1/9 - 1/4 Unit of secondary Material
    @Trans(key = "tag.item.c.impure_dusts",
           source = "Impure Dusts",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "含杂粉"))
    public static final TagPrefix dustImpure = REGISTRATE.tagPrefix("impureDust")
            .localization(text -> text.source("Impure Pile of %s Dust")
                    .translation(MinecraftLocale.ZH_CN, "含杂%s粉"))
            .idPattern("impure_%s_dust")
            .defaultTagPath("impure_dusts/%s")
            .unformattedTagPath("impure_dusts")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.dustImpure)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .tooltip((mat, tooltips) -> tooltips.add(Component.translatable("metaitem.dust.tooltip.purify")))
            .register();

    // Pure Dust worth of one Ingot or Gem.
    @Trans(key = "tag.item.c.pure_dusts",
           source = "Purified Dusts",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "洁净粉"))
    public static final TagPrefix dustPure = REGISTRATE.tagPrefix("pureDust")
            .localization(text -> text.source("Purified Pile of %s Dust")
                    .translation(MinecraftLocale.ZH_CN, "洁净%s粉"))
            .idPattern("pure_%s_dust")
            .defaultTagPath("pure_dusts/%s")
            .unformattedTagPath("pure_dusts")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.dustPure)
            .unificationEnabled(true)
            .generateItem(true)
            .generationCondition(hasOreProperty)
            .tooltip((mat, tooltips) -> tooltips.add(Component.translatable("metaitem.dust.tooltip.purify")))
            .register();

    @Trans(key = "tag.item.c.dusts",
           source = "Dusts",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "粉"))
    public static final TagPrefix dust = REGISTRATE.tagPrefix("dust")
            .localization(text -> text.source("%s Dust")
                    .translation(MinecraftLocale.ZH_CN, "%s粉"))
            .defaultTagPath("dusts/%s")
            .unformattedTagPath("dusts")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.dust)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasDustProperty)
            .register();

    // A Nugget.
    @Trans(key = "tag.item.c.nuggets",
           source = "Nuggets",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "粒"))
    public static final TagPrefix nugget = REGISTRATE.tagPrefix("nugget")
            .localization(text -> text.source("%s Nugget")
                    .translation(MinecraftLocale.ZH_CN, "%s粒"))
            .defaultTagPath("nuggets/%s")
            .unformattedTagPath("nuggets")
            .materialAmount(GTValues.M / 9)
            .materialIconType(MaterialIconType.nugget)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasIngotProperty)
            .register();

    // 9 Plates combined in one Item.
    @Trans(key = "tag.item.c.dense_plates",
           source = "Dense Plates",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "致密板"))
    public static final TagPrefix plateDense = REGISTRATE.tagPrefix("densePlate")
            .localization(text -> text.source("Dense %s Plate")
                    .translation(MinecraftLocale.ZH_CN, "致密%s板"))
            .idPattern("dense_%s_plate")
            .defaultTagPath("dense_plates/%s")
            .unformattedTagPath("dense_plates")
            .materialAmount(GTValues.M * 9)
            .maxStackSize(7)
            .materialIconType(MaterialIconType.plateDense)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_DENSE))
            .register();

    // 2 Plates combined in one Item
    @Trans(key = "tag.item.c.double_plates",
           source = "Double Plates",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "双层板"))
    public static final TagPrefix plateDouble = REGISTRATE.tagPrefix("doublePlate")
            .localization(text -> text.source("Double %s Plate")
                    .translation(MinecraftLocale.ZH_CN, "双层%s板"))
            .idPattern("double_%s_plate")
            .defaultTagPath("double_plates/%s")
            .unformattedTagPath("double_plates")
            .materialAmount(GTValues.M * 2)
            .maxStackSize(32)
            .materialIconType(MaterialIconType.plateDouble)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasIngotProperty
                    .and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE) && !mat.hasFlag(MaterialFlags.NO_SMASHING)))
            .register();

    // Regular Plate made of one Ingot/Dust.
    @Trans(key = "tag.item.c.plates",
           source = "Plates",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "板"))
    public static final TagPrefix plate = REGISTRATE.tagPrefix("plate")
            .localization(text -> text.source("%s Plate")
                    .translation(MinecraftLocale.ZH_CN, "%s板"))
            .defaultTagPath("plates/%s")
            .unformattedTagPath("plates")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.plate)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
            .register();

    // Round made of 1 Nugget
    @Trans(key = "tag.item.c.rounds",
           source = "Rounds",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "滚珠"))
    public static final TagPrefix round = REGISTRATE.tagPrefix("round")
            .localization(text -> text.source("%s Round")
                    .translation(MinecraftLocale.ZH_CN, "%s滚珠"))
            .defaultTagPath("rounds/%s")
            .unformattedTagPath("rounds")
            .materialAmount(GTValues.M / 9)
            .materialIconType(MaterialIconType.round)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_ROUND))
            .register();

    // Foil made of 1/4 Ingot/Dust.
    @Trans(key = "tag.item.c.foils",
           source = "Foils",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "箔"))
    public static final TagPrefix foil = REGISTRATE.tagPrefix("foil")
            .localization(text -> text.source("%s Foil")
                    .translation(MinecraftLocale.ZH_CN, "%s箔"))
            .defaultTagPath("foils/%s")
            .unformattedTagPath("foils")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.foil)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_FOIL))
            .register();

    // Stick made of an Ingot.
    @Trans(key = "tag.item.c.rods.long",
           source = "Long Rods",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "长杆"))
    public static final TagPrefix rodLong = REGISTRATE.tagPrefix("longRod")
            .localization(text -> text.source("Long %s Rod")
                    .translation(MinecraftLocale.ZH_CN, "长%s杆"))
            .idPattern("long_%s_rod")
            .defaultTagPath("rods/long/%s")
            .unformattedTagPath("rods/long")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.rodLong)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_LONG_ROD))
            .register();

    // Stick made of half an Ingot.
    @Trans(key = "tag.item.c.rods",
           source = "Rods",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "杆"))
    public static final TagPrefix rod = REGISTRATE.tagPrefix("rod")
            .localization(text -> text.source("%s Rod")
                    .translation(MinecraftLocale.ZH_CN, "%s杆"))
            .defaultTagPath("rods/%s")
            .unformattedTagPath("rods")
            .materialAmount(GTValues.M / 2)
            .materialIconType(MaterialIconType.rod)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_ROD))
            .register();

    // consisting out of 1/8 Ingot or 1/4 Stick.
    @Trans(key = "tag.item.c.bolts",
           source = "Bolts",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "螺栓"))
    public static final TagPrefix bolt = REGISTRATE.tagPrefix("bolt")
            .localization(text -> text.source("%s Bolt")
                    .translation(MinecraftLocale.ZH_CN, "%s螺栓"))
            .defaultTagPath("bolts/%s")
            .unformattedTagPath("bolts")
            .materialAmount(GTValues.M / 8)
            .materialIconType(MaterialIconType.bolt)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_BOLT_SCREW))
            .register();

    // consisting out of 1/9 Ingot.
    @Trans(key = "tag.item.c.screws",
           source = "Screws",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "螺丝"))
    public static final TagPrefix screw = REGISTRATE.tagPrefix("screw")
            .localization(text -> text.source("%s Screw")
                    .translation(MinecraftLocale.ZH_CN, "%s螺丝"))
            .defaultTagPath("screws/%s")
            .unformattedTagPath("screws")
            .materialAmount(GTValues.M / 9)
            .materialIconType(MaterialIconType.screw)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_BOLT_SCREW))
            .register();

    // consisting out of 1/2 Stick.
    @Trans(key = "tag.item.c.rings",
           source = "Rings",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "环"))
    public static final TagPrefix ring = REGISTRATE.tagPrefix("ring")
            .localization(text -> text.source("%s Ring")
                    .translation(MinecraftLocale.ZH_CN, "%s环"))
            .defaultTagPath("rings/%s")
            .unformattedTagPath("rings")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.ring)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_RING))
            .register();

    // consisting out of 1 Fine Wire.
    @Trans(key = "tag.item.c.small_springs",
           source = "Small Springs",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "小型弹簧"))
    public static final TagPrefix springSmall = REGISTRATE.tagPrefix("smallSpring")
            .localization(text -> text.source("Small %s Spring")
                    .translation(MinecraftLocale.ZH_CN, "小型%s弹簧"))
            .idPattern("small_%s_spring")
            .defaultTagPath("small_springs/%s")
            .unformattedTagPath("small_springs")
            .materialAmount(GTValues.M / 4)
            .materialIconType(MaterialIconType.springSmall)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(
                    mat -> mat.hasFlag(MaterialFlags.GENERATE_SPRING_SMALL) && !mat.hasFlag(MaterialFlags.NO_SMASHING))
            .register();

    // consisting out of 2 Sticks.
    @Trans(key = "tag.item.c.springs",
           source = "Springs",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "弹簧"))
    public static final TagPrefix spring = REGISTRATE.tagPrefix("spring")
            .localization(text -> text.source("%s Spring")
                    .translation(MinecraftLocale.ZH_CN, "%s弹簧"))
            .defaultTagPath("springs/%s")
            .unformattedTagPath("springs")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.spring)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(
                    mat -> mat.hasFlag(MaterialFlags.GENERATE_SPRING) && !mat.hasFlag(MaterialFlags.NO_SMASHING))
            .register();

    // consisting out of 1/8 Ingot or 1/4 Wire.
    @Trans(key = "tag.item.c.fine_wires",
           source = "Fine Wires",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "细导线"))
    public static final TagPrefix wireFine = REGISTRATE.tagPrefix("fineWire")
            .localization(text -> text.source("Fine %s Wire")
                    .translation(MinecraftLocale.ZH_CN, "细%s导线"))
            .idPattern("fine_%s_wire")
            .defaultTagPath("fine_wires/%s")
            .unformattedTagPath("fine_wires")
            .materialAmount(GTValues.M / 8)
            .materialIconType(MaterialIconType.wireFine)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_FINE_WIRE))
            .register();

    // consisting out of 4 Plates, 1 Ring and 1 Screw.
    @Trans(key = "tag.item.c.rotors",
           source = "Rotors",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "转子"))
    public static final TagPrefix rotor = REGISTRATE.tagPrefix("rotor")
            .localization(text -> text.source("%s Rotor")
                    .translation(MinecraftLocale.ZH_CN, "%s转子"))
            .defaultTagPath("rotors/%s")
            .unformattedTagPath("rotors")
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.rotor)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_ROTOR))
            .register();

    // Consisting of 1 Plate.
    @Trans(key = "tag.item.c.small_gears",
           source = "Small Gears",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "小型齿轮"))
    public static final TagPrefix gearSmall = REGISTRATE.tagPrefix("smallGear")
            .localization(text -> text.source("Small %s Gear")
                    .translation(MinecraftLocale.ZH_CN, "小型%s齿轮"))
            .idPattern("small_%s_gear")
            .defaultTagPath("small_gears/%s")
            .unformattedTagPath("small_gears")
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.gearSmall)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_SMALL_GEAR))
            .register();

    // Consisting of 4 Plates.
    @Trans(key = "tag.item.c.gears",
           source = "Gears",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "齿轮"))
    public static final TagPrefix gear = REGISTRATE.tagPrefix("gear")
            .localization(text -> text.source("%s Gear")
                    .translation(MinecraftLocale.ZH_CN, "%s齿轮"))
            .defaultTagPath("gears/%s")
            .unformattedTagPath("gears")
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.gear)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_GEAR))
            .register();

    // 3/4 of a Plate or Gem used to shape a Lens. Normally only used on Transparent Materials.
    @Trans(key = "tag.item.c.lenses",
           source = "Lenses",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "透镜"))
    public static final TagPrefix lens = REGISTRATE.tagPrefix("lens")
            .localization(text -> text.source("%s Lens")
                    .translation(MinecraftLocale.ZH_CN, "%s透镜"))
            .defaultTagPath("lenses/%s")
            .unformattedTagPath("lenses")
            .materialAmount((GTValues.M * 3) / 4)
            .materialIconType(MaterialIconType.lens)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(mat -> mat.hasFlag(MaterialFlags.GENERATE_LENS))
            .register();

    @Trans(key = "tag.item.c.dyes",
           source = "Dyes",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "染料"))
    public static final TagPrefix dye = REGISTRATE.tagPrefix("dye")
            .localization(text -> text.source("%s Dye")
                    .translation(MinecraftLocale.ZH_CN, "%s染料"))
            .defaultTagPath("dyes/%s")
            .unformattedTagPath("dyes")
            .materialAmount(-1)
            .register();

    // made of 4 Ingots.
    public static final TagPrefix toolHeadBuzzSaw = REGISTRATE.tagPrefix("buzzSawBlade")
            .localization(text -> text.source("%s Buzzsaw Blade")
                    .translation(MinecraftLocale.ZH_CN, "%s圆锯锯片"))
            .itemTable(() -> GTMaterialItems.MATERIAL_ITEMS)
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadBuzzSaw)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasNoCraftingToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getProperty(PropertyKey.TOOL).hasType(GTToolType.BUZZSAW_LV)))
            .register();

    // made of 1 Ingots.
    public static final TagPrefix toolHeadScrewdriver = REGISTRATE.tagPrefix("screwdriverTip")
            .localization(text -> text.source("%s Screwdriver Tip")
                    .translation(MinecraftLocale.ZH_CN, "%s螺丝刀刀头"))
            .itemTable(() -> GTMaterialItems.MATERIAL_ITEMS)
            .materialAmount(GTValues.M)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadScrewdriver)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasNoCraftingToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_LONG_ROD))
                    .and(mat -> mat.getProperty(PropertyKey.TOOL).hasType(GTToolType.SCREWDRIVER_LV)))
            .register();

    // made of 4 Ingots.
    public static final TagPrefix toolHeadDrill = REGISTRATE.tagPrefix("drillHead")
            .localization(text -> text.source("%s Drill Head")
                    .translation(MinecraftLocale.ZH_CN, "%s钻头"))
            .itemTable(() -> GTMaterialItems.MATERIAL_ITEMS)
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadDrill)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getProperty(PropertyKey.TOOL).hasType(GTToolType.DRILL_LV)))
            .register();

    // made of 2 Ingots.
    public static final TagPrefix toolHeadChainsaw = REGISTRATE.tagPrefix("chainsawHead")
            .localization(text -> text.source("%s Chainsaw Head")
                    .translation(MinecraftLocale.ZH_CN, "%s链锯头"))
            .itemTable(() -> GTMaterialItems.MATERIAL_ITEMS)
            .materialAmount(GTValues.M * 2)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadChainsaw)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getProperty(PropertyKey.TOOL).hasType(GTToolType.CHAINSAW_LV)))
            .register();

    // made of 4 Ingots.
    public static final TagPrefix toolHeadWrench = REGISTRATE.tagPrefix("wrenchTip")
            .localization(text -> text.source("%s Wrench Tip")
                    .translation(MinecraftLocale.ZH_CN, "%s扳手顶"))
            .itemTable(() -> GTMaterialItems.MATERIAL_ITEMS)
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadWrench)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasNoCraftingToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getProperty(PropertyKey.TOOL).hasType(GTToolType.WRENCH_LV)))
            .register();

    public static final TagPrefix toolHeadWireCutter = REGISTRATE.tagPrefix("wireCutterHead")
            .localization(text -> text.source("%s Wire Cutter Head")
                    .translation(MinecraftLocale.ZH_CN, "%s剪线钳钳头"))
            .itemTable(() -> GTMaterialItems.MATERIAL_ITEMS)
            .materialAmount(GTValues.M * 4)
            .maxStackSize(16)
            .materialIconType(MaterialIconType.toolHeadWireCutter)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasNoCraftingToolProperty.and(mat -> mat.hasFlag(MaterialFlags.GENERATE_PLATE))
                    .and(mat -> mat.getProperty(PropertyKey.TOOL).hasType(GTToolType.WIRE_CUTTER_LV)))
            .register();

    // made of 5 Ingots.
    public static final TagPrefix turbineBlade = REGISTRATE.tagPrefix("turbineBlade")
            .localization(text -> text.source("%s Turbine Blade")
                    .translation(MinecraftLocale.ZH_CN, "%s涡轮扇叶"))
            .itemTable(() -> GTMaterialItems.MATERIAL_ITEMS)
            .materialAmount(GTValues.M * 10)
            .materialIconType(MaterialIconType.turbineBlade)
            .unificationEnabled(true)
            .enableRecycling()
            .generateItem(true)
            .generationCondition(hasRotorProperty
                    .and(m -> m.hasFlags(MaterialFlags.GENERATE_BOLT_SCREW, MaterialFlags.GENERATE_PLATE) &&
                            !m.hasProperty(PropertyKey.GEM)))
            .register();

    // Storage Block consisting out of 9 Ingots/Gems/Dusts.
    @Trans(key = "tag.item.c.storage_blocks",
           source = "Storage Blocks",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "存储方块"))
    public static final TagPrefix block = REGISTRATE.tagPrefix("block")
            .localization(text -> text.source("Block of %s")
                    .translation(MinecraftLocale.ZH_CN, "%s块"))
            .defaultTagPath("storage_blocks/%s")
            .unformattedTagPath("storage_blocks")
            .materialAmount(GTValues.M * 9)
            .materialIconType(MaterialIconType.block)
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .generateBlock(true)
            .generationCondition(material -> material.hasProperty(PropertyKey.INGOT) ||
                    material.hasProperty(PropertyKey.GEM) || material.hasFlag(MaterialFlags.FORCE_GENERATE_BLOCK))
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefix log = REGISTRATE.tagPrefix("log")
            .localization(text -> text.source("%s Log")
                    .translation(MinecraftLocale.ZH_CN, "%s原木"))
            .unformattedTagPath("logs", true)
            .register();
    public static final TagPrefix planks = REGISTRATE.tagPrefix("planks")
            .localization(text -> text.source("%s Planks")
                    .translation(MinecraftLocale.ZH_CN, "%s木板"))
            .unformattedTagPath("planks", true)
            .register();
    public static final TagPrefix slab = REGISTRATE.tagPrefix("slab")
            .localization(text -> text.source("%s Slab")
                    .translation(MinecraftLocale.ZH_CN, "%s台阶"))
            .unformattedTagPath("slabs", true)
            .register();
    public static final TagPrefix stairs = REGISTRATE.tagPrefix("stairs")
            .localization(text -> text.source("%s Stairs")
                    .translation(MinecraftLocale.ZH_CN, "%s楼梯"))
            .unformattedTagPath("stairs", true)
            .register();
    public static final TagPrefix fence = REGISTRATE.tagPrefix("fence")
            .localization(text -> text.source("%s Fence")
                    .translation(MinecraftLocale.ZH_CN, "%s栅栏"))
            .unformattedTagPath("fences")
            .register();
    public static final TagPrefix fenceGate = REGISTRATE.tagPrefix("fenceGate")
            .localization(text -> text.source("%s Fence Gate")
                    .translation(MinecraftLocale.ZH_CN, "%s栅栏门"))
            .unformattedTagPath("fence_gates")
            .register();
    public static final TagPrefix door = REGISTRATE.tagPrefix("door")
            .localization(text -> text.source("%s Door")
                    .translation(MinecraftLocale.ZH_CN, "%s门"))
            .unformattedTagPath("doors", true)
            .register();

    // Prefix to determine which kind of Rock this is.
    // Also has a base tag path of only the material, for things like obsidian etc.
    public static final TagPrefix rock = REGISTRATE.tagPrefix("rock")
            .localization(text -> text.source("%s")
                    .translation(MinecraftLocale.ZH_CN, "%s"))
            .defaultTagPath("%ss")
            .tagLocalization("endstones", text -> text.source("End Stone")
                    .translation(MinecraftLocale.ZH_CN, "末地石"))
            .tagLocalization("marbles", text -> text.source("Marble")
                    .translation(MinecraftLocale.ZH_CN, "大理岩"))
            .miningToolTag(BlockTags.MINEABLE_WITH_PICKAXE)
            .unificationEnabled(false)
            .generateBlock(true) // generate a block but not really, for TagPrefix#setIgnoredBlock
            .generationCondition((material) -> false)
            .register();

    @Trans(key = "tag.item.c.frames",
           source = "Frames",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "框架"))
    public static final TagPrefix frameGt = REGISTRATE.tagPrefix("frame")
            .localization(text -> text.source("%s Frame")
                    .translation(MinecraftLocale.ZH_CN, "%s框架"))
            .defaultTagPath("frames/%s")
            .unformattedTagPath("frames")
            .materialAmount(GTValues.M * 2)
            .materialIconType(MaterialIconType.frameGt)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .unificationEnabled(true)
            .enableRecycling()
            .generateBlock(true)
            .blockProperties(() -> RenderType::translucent, BlockBehaviour.Properties::noOcclusion)
            .generationCondition(material -> material.hasProperty(PropertyKey.DUST) &&
                    material.hasFlag(MaterialFlags.GENERATE_FRAME))
            .register();

    // Pipes
    public static final TagPrefix pipeTinyFluid = REGISTRATE.tagPrefix("pipeTinyFluid")
            .localization(text -> text.source("Tiny %s Fluid Pipe")
                    .translation(MinecraftLocale.ZH_CN, "微型%s流体管道"))
            .itemTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M / 2)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeSmallFluid = REGISTRATE.tagPrefix("pipeSmallFluid")
            .localization(text -> text.source("Small %s Fluid Pipe")
                    .translation(MinecraftLocale.ZH_CN, "小型%s流体管道"))
            .itemTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeNormalFluid = REGISTRATE.tagPrefix("pipeNormalFluid")
            .localization(text -> text.source("Normal %s Fluid Pipe")
                    .translation(MinecraftLocale.ZH_CN, "标准%s流体管道"))
            .itemTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 3)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeLargeFluid = REGISTRATE.tagPrefix("pipeLargeFluid")
            .localization(text -> text.source("Large %s Fluid Pipe")
                    .translation(MinecraftLocale.ZH_CN, "大型%s流体管道"))
            .itemTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 6)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeHugeFluid = REGISTRATE.tagPrefix("pipeHugeFluid")
            .localization(text -> text.source("Huge %s Fluid Pipe")
                    .translation(MinecraftLocale.ZH_CN, "巨型%s流体管道"))
            .itemTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 12)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefix pipeQuadrupleFluid = REGISTRATE.tagPrefix("pipeQuadrupleFluid")
            .localization(text -> text.source("Quadruple %s Fluid Pipe")
                    .translation(MinecraftLocale.ZH_CN, "四重%s流体管道"))
            .itemTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 4)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeNonupleFluid = REGISTRATE.tagPrefix("pipeNonupleFluid")
            .localization(text -> text.source("Nonuple %s Fluid Pipe")
                    .translation(MinecraftLocale.ZH_CN, "九重%s流体管道"))
            .itemTable(() -> GTMaterialBlocks.FLUID_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 9)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefix pipeSmallItem = REGISTRATE.tagPrefix("pipeSmallItem")
            .localization(text -> text.source("Small %s Item Pipe")
                    .translation(MinecraftLocale.ZH_CN, "小型%s物品管道"))
            .itemTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeNormalItem = REGISTRATE.tagPrefix("pipeNormalItem")
            .localization(text -> text.source("Normal %s Item Pipe")
                    .translation(MinecraftLocale.ZH_CN, "标准%s物品管道"))
            .itemTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 3)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeLargeItem = REGISTRATE.tagPrefix("pipeLargeItem")
            .localization(text -> text.source("Large %s Item Pipe")
                    .translation(MinecraftLocale.ZH_CN, "大型%s物品管道"))
            .itemTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 6)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeHugeItem = REGISTRATE.tagPrefix("pipeHugeItem")
            .localization(text -> text.source("Huge %s Item Pipe")
                    .translation(MinecraftLocale.ZH_CN, "巨型%s物品管道"))
            .itemTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M * 12)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefix pipeSmallRestrictive = REGISTRATE.tagPrefix("pipeSmallRestrictive")
            .localization(text -> text.source("Small Restrictive %s Item Pipe")
                    .translation(MinecraftLocale.ZH_CN, "小型低优先%s物品管道"))
            .itemTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .materialAmount(GTValues.M)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeNormalRestrictive = REGISTRATE.tagPrefix("pipeNormalRestrictive")
            .localization(text -> text.source("Normal Restrictive %s Item Pipe")
                    .translation(MinecraftLocale.ZH_CN, "标准低优先%s物品管道"))
            .itemTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH).materialAmount(GTValues.M * 3)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeLargeRestrictive = REGISTRATE.tagPrefix("pipeLargeRestrictive")
            .localization(text -> text.source("Large Restrictive %s Item Pipe")
                    .translation(MinecraftLocale.ZH_CN, "大型低优先%s物品管道"))
            .itemTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH).materialAmount(GTValues.M * 6)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix pipeHugeRestrictive = REGISTRATE.tagPrefix("pipeHugeRestrictive")
            .localization(text -> text.source("Huge Restrictive %s Item Pipe")
                    .translation(MinecraftLocale.ZH_CN, "巨型低优先%s物品管道"))
            .itemTable(() -> GTMaterialBlocks.ITEM_PIPE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH).materialAmount(GTValues.M * 12)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    // Wires and cables
    public static final TagPrefix wireGtHex = REGISTRATE.tagPrefix("wireGtHex")
            .localization(text -> text.source("16x %s Wire")
                    .translation(MinecraftLocale.ZH_CN, "16x%s导线"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 8)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix wireGtOctal = REGISTRATE.tagPrefix("wireGtOctal")
            .localization(text -> text.source("8x %s Wire")
                    .translation(MinecraftLocale.ZH_CN, "8x%s导线"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 4)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix wireGtQuadruple = REGISTRATE.tagPrefix("wireGtQuadruple")
            .localization(text -> text.source("4x %s Wire")
                    .translation(MinecraftLocale.ZH_CN, "4x%s导线"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 2)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix wireGtDouble = REGISTRATE.tagPrefix("wireGtDouble")
            .localization(text -> text.source("2x %s Wire")
                    .translation(MinecraftLocale.ZH_CN, "2x%s导线"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix wireGtSingle = REGISTRATE.tagPrefix("wireGtSingle")
            .localization(text -> text.source("1x %s Wire")
                    .translation(MinecraftLocale.ZH_CN, "1x%s导线"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M / 2)
            .materialIconType(MaterialIconType.wire)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    public static final TagPrefix cableGtHex = REGISTRATE.tagPrefix("cableGtHex")
            .localization(text -> text.source("16x %s Cable")
                    .translation(MinecraftLocale.ZH_CN, "16x%s线缆"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 8)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix cableGtOctal = REGISTRATE.tagPrefix("cableGtOctal")
            .localization(text -> text.source("8x %s Cable")
                    .translation(MinecraftLocale.ZH_CN, "8x%s线缆"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 4)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix cableGtQuadruple = REGISTRATE.tagPrefix("cableGtQuadruple")
            .localization(text -> text.source("4x %s Cable")
                    .translation(MinecraftLocale.ZH_CN, "4x%s线缆"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M * 2)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix cableGtDouble = REGISTRATE.tagPrefix("cableGtDouble")
            .localization(text -> text.source("2x %s Cable")
                    .translation(MinecraftLocale.ZH_CN, "2x%s线缆"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M)
            .unificationEnabled(true)
            .enableRecycling()
            .register();
    public static final TagPrefix cableGtSingle = REGISTRATE.tagPrefix("cableGtSingle")
            .localization(text -> text.source("1x %s Cable")
                    .translation(MinecraftLocale.ZH_CN, "1x%s线缆"))
            .itemTable(() -> GTMaterialBlocks.CABLE_BLOCKS)
            .miningToolTag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WIRE_CUTTER)
            .materialAmount(GTValues.M / 2)
            .unificationEnabled(true)
            .enableRecycling()
            .register();

    @Trans(key = "tag.item.c.surface_rocks",
           source = "Surface Rocks",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "地表岩石"))
    public static final TagPrefix surfaceRock = REGISTRATE.tagPrefix("surfaceRock")
            .localization(text -> text.source("%s Surface Rock")
                    .translation(MinecraftLocale.ZH_CN, "地表岩石（%s）"))
            .defaultTagPath("surface_rocks/%s")
            .unformattedTagPath("surface_rocks")
            .materialAmount(GTValues.M / 3)
            .register();

    public static class Conditions {

        public static final Predicate<Material> hasToolProperty = mat -> mat.hasProperty(PropertyKey.TOOL);
        public static final Predicate<Material> hasNoCraftingToolProperty = hasToolProperty
                .and(mat -> !mat.getProperty(PropertyKey.TOOL).isIgnoreCraftingTools());
        public static final Predicate<Material> hasOreProperty = mat -> mat.hasProperty(PropertyKey.ORE);
        public static final Predicate<Material> hasGemProperty = mat -> mat.hasProperty(PropertyKey.GEM);
        public static final Predicate<Material> hasDustProperty = mat -> mat.hasProperty(PropertyKey.DUST);
        public static final Predicate<Material> hasIngotProperty = mat -> mat.hasProperty(PropertyKey.INGOT);
        public static final Predicate<Material> hasBlastProperty = mat -> mat.hasProperty(PropertyKey.BLAST);
        public static final Predicate<Material> hasRotorProperty = mat -> mat.hasProperty(PropertyKey.ROTOR);
    }

    public record OreType(Supplier<BlockState> stoneType, Supplier<Material> material,
                          Supplier<BlockBehaviour.Properties> template, ResourceLocation baseModelLocation,
                          boolean isDoubleDrops, boolean isSand, boolean shouldDropAsItem) {}

    public record BlockProperties(Supplier<Supplier<RenderType>> renderType,
                                  UnaryOperator<BlockBehaviour.Properties> properties) {}

    @Getter
    public final String name;
    private final GTRegistrate registrate;
    @Getter
    @Setter
    private String idPattern;

    protected final List<TagType> tags = new ArrayList<>();
    @Setter
    @Getter
    public String langValue;

    @Getter
    private @Nullable LocalizationDeclaration localization;

    @Getter
    @Setter
    private long materialAmount = -1;

    @Setter
    @Getter
    private boolean unificationEnabled;
    @Setter
    @Getter
    private boolean generateRecycling = false;
    @Setter
    private boolean generateItem;
    @Getter
    @Setter
    private ItemConstructor itemConstructor = TagPrefixItem::new;
    @Setter
    private boolean generateBlock;
    @Getter
    @Setter
    private BlockConstructor blockConstructor = MaterialBlock::new;
    @Getter
    @Setter
    private BlockItemConstructor blockItemConstructor = MaterialBlockItem::new;
    @Getter
    @Setter
    private BlockProperties blockProperties = new BlockProperties(() -> RenderType::translucent,
            UnaryOperator.identity());

    @Getter
    @Setter
    private @Nullable Predicate<Material> generationCondition;

    @Nullable
    @Getter
    @Setter
    private MaterialIconType materialIconType;

    @Setter
    private Supplier<Table<TagPrefix, Material, ? extends Supplier<? extends ItemLike>>> itemTable;

    @Nullable
    @Getter
    @Setter
    private BiConsumer<Material, List<Component>> tooltip;

    private final Map<Material, Collection<Supplier<? extends ItemLike>>> ignoredMaterials = new HashMap<>();
    private final Object2FloatMap<Material> materialAmounts = new Object2FloatOpenHashMap<>();

    @Getter
    @Setter
    private int maxStackSize = 64;

    @Getter
    private final List<MaterialStack> secondaryMaterials = new ArrayList<>();

    @Getter
    protected final Set<TagKey<Block>> miningToolTag = new HashSet<>();

    /** Use {@link GTRegistrate#tagPrefix(String)} to open the registration chain. */
    @ApiStatus.Internal
    public TagPrefix(GTRegistrate registrate, String name) {
        this.registrate = registrate;
        this.name = name;
        String lowerCaseUnder = getLowerCaseName();
        this.idPattern = "%s_" + lowerCaseUnder;
        this.langValue = "%s " + FormattingUtil.toEnglishName(lowerCaseUnder);
    }

    public TagPrefix register() {
        // Material codecs resolve prefix names from the shared GT namespace.
        var id = GTPM.id(getLowerCaseName());
        GTRegistries.register(GTRegistries.TAG_PREFIXES, id, this);
        if (GTPM.isDataGen()) {
            registrate.addDataGeneratorFirst(ProviderType.LANG, provider -> {
                if (GTRegistries.TAG_PREFIXES.get(id) != this) return;

                String key = getUnlocalizedName();
                if (localization == null || !localization.source().equals(langValue)) {
                    provider.add(key, langValue);
                } else {
                    GTLanguageProvider.addLocalization(provider, registrate, key, localization);
                }
            });
        }
        return this;
    }

    public TagPrefix localization(Consumer<LocalizationDeclaration.Builder> configure) {
        var text = new LocalizationDeclaration.Builder();
        configure.accept(text);
        localization = text.build();
        langValue = localization.source();
        return this;
    }

    private TagPrefix tagLocalization(String path, Consumer<LocalizationDeclaration.Builder> configure) {
        if (GTPM.isDataGen()) {
            var id = TagUtil.createItemTag(path).location();
            registrate.addDefaultLocalization(itemTagTranslationKey(id), () -> {
                var text = new LocalizationDeclaration.Builder();
                configure.accept(text);
                return text.build();
            });
        }
        return this;
    }

    /** Applies the shared ore defaults to a material prefix declaration. */
    public TagPrefix oreTagPrefix() {
        return defaultTagPath("ores/%s")
                .prefixOnlyTagPath("ores_in_ground/%s")
                .unformattedTagPath("ores")
                .materialIconType(MaterialIconType.ore)
                .unificationEnabled(true)
                .blockConstructor(OreBlock::new)
                .generationCondition(hasOreProperty);
    }

    public void addSecondaryMaterial(MaterialStack secondaryMaterial) {
        Preconditions.checkNotNull(secondaryMaterial, "secondaryMaterial");
        secondaryMaterials.add(secondaryMaterial);
    }

    public TagPrefix registerOre(Supplier<BlockState> stoneType, Supplier<Material> material,
                                 BlockBehaviour.Properties properties, ResourceLocation baseModelLocation) {
        return registerOre(stoneType, material, properties, baseModelLocation, false);
    }

    public TagPrefix registerOre(Supplier<BlockState> stoneType, Supplier<Material> material,
                                 BlockBehaviour.Properties properties, ResourceLocation baseModelLocation,
                                 boolean doubleDrops) {
        return registerOre(stoneType, material, properties, baseModelLocation, doubleDrops, false, false);
    }

    public TagPrefix registerOre(Supplier<BlockState> stoneType, Supplier<Material> material,
                                 BlockBehaviour.Properties properties, ResourceLocation baseModelLocation,
                                 boolean doubleDrops, boolean isSand, boolean shouldDropAsItem) {
        return registerOre(stoneType, material, () -> properties, baseModelLocation, doubleDrops, isSand,
                shouldDropAsItem);
    }

    public TagPrefix registerOre(Supplier<BlockState> stoneType, Supplier<Material> material,
                                 Supplier<BlockBehaviour.Properties> properties, ResourceLocation baseModelLocation,
                                 boolean doubleDrops, boolean isSand, boolean shouldDropAsItem) {
        ORES.put(this,
                new OreType(stoneType, material, properties, baseModelLocation, doubleDrops, isSand, shouldDropAsItem));
        if (shouldDropAsItem) {
            GTOreByProduct.addOreByProductPrefix(this);
        }
        return this;
    }

    public TagPrefix defaultTagPath(String path) {
        return this.defaultTagPath(path, false);
    }

    public TagPrefix defaultTagPath(String path, boolean isVanilla) {
        this.tags.add(TagType.withDefaultFormatter(path, isVanilla));
        return this;
    }

    public TagPrefix prefixTagPath(String path) {
        this.tags.add(TagType.withPrefixFormatter(path));
        return this;
    }

    public TagPrefix prefixOnlyTagPath(String path) {
        this.tags.add(TagType.withPrefixOnlyFormatter(path));
        return this;
    }

    public TagPrefix unformattedTagPath(String path) {
        return unformattedTagPath(path, false);
    }

    public TagPrefix unformattedTagPath(String path, boolean isVanilla) {
        this.tags.add(TagType.withNoFormatter(path, isVanilla));
        return this;
    }

    public TagPrefix customTagPath(String path, BiFunction<TagPrefix, Material, TagKey<Item>> formatter) {
        this.tags.add(TagType.withCustomFormatter(path, formatter));
        return this;
    }

    public TagPrefix customTagPredicate(String path, boolean isVanilla, Predicate<Material> materialPredicate) {
        this.tags.add(TagType.withCustomFilter(path, isVanilla, materialPredicate));
        return this;
    }

    public TagPrefix miningToolTag(TagKey<Block> tag) {
        this.miningToolTag.add(tag);
        return this;
    }

    public TagPrefix blockProperties(Supplier<Supplier<RenderType>> renderType,
                                     UnaryOperator<BlockBehaviour.Properties> properties) {
        return this.blockProperties(new BlockProperties(renderType, properties));
    }

    public TagPrefix enableRecycling() {
        this.generateRecycling = true;
        return this;
    }

    public long getMaterialAmount(@NotNull Material material) {
        if (material.isNull() || !isAmountModified(material)) {
            return this.materialAmount;
        }
        return (long) (GTValues.M * materialAmounts.getFloat(material));
    }

    @Unmodifiable
    public List<TagKey<Item>> getItemParentTags() {
        return tags.stream()
                .filter(TagType::isParentTag)
                .map(type -> type.getTag(this, GTMaterials.NULL))
                .toList();
    }

    @Unmodifiable
    public List<TagKey<Item>> getItemTags(@NotNull Material mat) {
        return tags.stream()
                .filter(type -> !type.isParentTag())
                .map(type -> type.getTag(this, mat))
                .filter(Objects::nonNull)
                .toList();
    }

    @Unmodifiable
    public List<TagKey<Item>> getAllItemTags(@NotNull Material mat) {
        return tags.stream()
                .map(type -> type.getTag(this, mat))
                .filter(Objects::nonNull)
                .toList();
    }

    /** Registers the names of the tags that are created for this material and prefix. */
    @ApiStatus.Internal
    public void localizeMaterialTags(Material material) {
        if (!GTPM.isDataGen() || !GTPM.MOD_ID.equals(material.getModid()) || material.isNull()) return;

        for (TagType type : tags) {
            if (!type.isMaterialSpecific()) continue;
            TagKey<Item> tag = type.getTag(this, material);
            if (tag == null) continue;
            ResourceLocation id = tag.location();
            if (!id.getNamespace().equals("c")) continue;

            // Ore variants share a material tag across all host rocks.
            TagPrefix prefix = id.getPath().startsWith("ores/") ? ore : this;
            REGISTRATE.addDefaultLocalization(itemTagTranslationKey(id),
                    () -> prefix.materialTagLocalization(material));
        }

        if (this == crushed) {
            var oreProperty = material.getProperty(PropertyKey.ORE);
            if (oreProperty != null) {
                var washFluid = oreProperty.getWashedIn().first();
                if (!washFluid.isNull()) CustomTags.localizeChemicalBathTag(washFluid);
            }
        }
    }

    private LocalizationDeclaration materialTagLocalization(Material material) {
        // Chemical dye materials already carry the full dye name. Color markers carry only the color.
        if (this == dye && !(material instanceof MarkerMaterial)) {
            var name = material.getLocalization();
            return name != null ? name : LocalizationDeclaration.sourceText(material.getDefaultTranslation());
        }
        var template = localization != null && localization.source().equals(langValue) ?
                localization : LocalizationDeclaration.sourceText(langValue);
        return material.formatLocalization(template);
    }

    private static String itemTagTranslationKey(ResourceLocation id) {
        return id.toLanguageKey("tag.item").replace('/', '.');
    }

    @Unmodifiable
    public List<TagKey<Block>> getBlockTags(@NotNull Material mat) {
        return tags.stream()
                .filter(type -> !type.isParentTag())
                .map(type -> type.getTag(this, mat))
                .map(itemTagKey -> TagKey.create(Registries.BLOCK, itemTagKey.location()))
                .toList();
    }

    @Unmodifiable
    public List<TagKey<Block>> getAllBlockTags(@NotNull Material mat) {
        return tags.stream()
                .map(type -> type.getTag(this, mat))
                .map(itemTagKey -> TagKey.create(Registries.BLOCK, itemTagKey.location()))
                .toList();
    }

    public boolean hasItemTable() {
        return itemTable != null;
    }

    public Supplier<? extends ItemLike> getItemFromTable(Material material) {
        return itemTable.get().get(this, material);
    }

    public boolean doGenerateItem() {
        return generateItem;
    }

    public boolean doGenerateItem(Material material) {
        return generateItem && !isIgnored(material) &&
                (generationCondition == null || generationCondition.test(material)) ||
                (hasItemTable() && this.itemTable.get() != null && getItemFromTable(material) != null);
    }

    public boolean doGenerateBlock() {
        return generateBlock;
    }

    public boolean doGenerateBlock(Material material) {
        return generateBlock && !isIgnored(material) &&
                (generationCondition == null || generationCondition.test(material)) ||
                hasItemTable() && this.itemTable.get() != null && getItemFromTable(material) != null;
    }

    public MaterialIconType getMaterialIconType(Material material) {
        // special case emissive ores
        if (materialIconType == MaterialIconType.ore && material.hasProperty(PropertyKey.ORE)) {
            OreProperty oreProp = material.getProperty(PropertyKey.ORE);
            if (oreProp.isEmissive()) {
                return MaterialIconType.oreEmissive;
            }
        }
        return materialIconType;
    }

    public String getLowerCaseName() {
        return StringUtils.toLowerUnderscore(this.name);
    }

    public String getUnlocalizedName() {
        return "tagprefix." + getLowerCaseName();
    }

    public MutableComponent getLocalizedName(Material material) {
        return Component.translatable(getUnlocalizedName(material), material.getLocalizedName());
    }

    @TransVariants(keyPrefix = "tagprefix.polymer",
                   value = {
                           @Variant(id = "dense_plate",
                                    source = "Dense %s Sheet",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "致密%s片")),
                           @Variant(id = "double_plate",
                                    source = "Double %s Sheet",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "双层%s片")),
                           @Variant(id = "dust",
                                    source = "%s Pulp",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s末")),
                           @Variant(id = "foil",
                                    source = "Thin %s Sheet",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "薄%s片")),
                           @Variant(id = "ingot",
                                    source = "%s Ingot",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s条")),
                           @Variant(id = "nugget",
                                    source = "%s Chip",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s颗粒")),
                           @Variant(id = "plate",
                                    source = "%s Sheet",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s片")),
                           @Variant(id = "small_dust",
                                    source = "Small Pile of %s Pulp",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "小堆%s末")),
                           @Variant(id = "tiny_dust",
                                    source = "Tiny Pile of %s Pulp",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "小撮%s末")),
                   })
    private static final String POLYMER_TRANSLATION_PREFIX = "tagprefix.polymer.";

    public String getUnlocalizedName(Material material) {
        String matSpecificKey = String.format("item.%s.%s", material.getModid(),
                this.idPattern.formatted(material.getName()));
        if (Language.getInstance().has(matSpecificKey)) {
            return matSpecificKey;
        }
        if (material.hasProperty(PropertyKey.POLYMER)) {
            String localizationKey = POLYMER_TRANSLATION_PREFIX + getLowerCaseName();
            // Not every polymer tag prefix gets a special name
            if (Language.getInstance().has(localizationKey)) {
                return localizationKey;
            }
        }

        return getUnlocalizedName();
    }

    public boolean isIgnored(Material material) {
        return ignoredMaterials.containsKey(material);
    }

    @SafeVarargs
    public final void setIgnored(Material material, Supplier<? extends ItemLike>... items) {
        setIgnored(material, Arrays.asList(items));
    }

    public void setIgnored(Material material, Collection<Supplier<? extends ItemLike>> items) {
        ignoredMaterials.computeIfAbsent(material, m -> new HashSet<>()).addAll(items);
        if (!items.isEmpty()) {
            ItemMaterialData.registerMaterialEntries(items, this, material);
        }
    }

    public void setIgnored(Material material, ItemLike... items) {
        // go through setIgnoredBlock to wrap if this is a block prefix
        if (this.doGenerateBlock()) {
            this.setIgnoredBlock(material, Arrays.stream(items)
                    .filter(Block.class::isInstance)
                    .map(Block.class::cast)
                    .toArray(Block[]::new));
            // also add possible item-only entries
            this.setIgnored(material, Arrays.stream(items)
                    .filter(item -> !(item instanceof Block))
                    .map(item -> (Supplier<ItemLike>) () -> item)
                    .collect(Collectors.toSet()));
        } else {
            this.setIgnored(material, Arrays.stream(items)
                    .map(item -> (Supplier<ItemLike>) () -> item)
                    .collect(Collectors.toSet()));
        }
    }

    public void setIgnoredBlock(Material material, Block... blocks) {
        this.setIgnored(material, Arrays.stream(blocks)
                .map(block -> new MemoizedBlockSupplier<>(() -> block))
                .collect(Collectors.toSet()));
    }

    public void setIgnored(Material material) {
        ignoredMaterials.computeIfAbsent(material, m -> new HashSet<>());
    }

    public void removeIgnored(Material material) {
        ignoredMaterials.remove(material);
    }

    public @Unmodifiable Map<Material, @Unmodifiable Collection<Supplier<? extends ItemLike>>> getIgnored() {
        return Collections.unmodifiableMap(ignoredMaterials);
    }

    public boolean isAmountModified(Material material) {
        return materialAmounts.containsKey(material);
    }

    public void modifyMaterialAmount(@NotNull Material material, float amount) {
        materialAmounts.put(material, amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TagPrefix tagPrefix = (TagPrefix) o;
        return name.equals(tagPrefix.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    public static Iterable<TagPrefix> values() {
        return GTRegistries.TAG_PREFIXES;
    }

    @Override
    public String toString() {
        return name;
    }

    @FunctionalInterface
    public interface ItemConstructor {

        Item create(Item.Properties properties, TagPrefix prefix, Material material);
    }

    @FunctionalInterface
    public interface BlockConstructor {

        Block create(Block.Properties properties, TagPrefix prefix, Material material);
    }

    @FunctionalInterface
    public interface BlockItemConstructor {

        BlockItem create(Block block, Item.Properties properties, TagPrefix prefix, Material material);
    }
}
