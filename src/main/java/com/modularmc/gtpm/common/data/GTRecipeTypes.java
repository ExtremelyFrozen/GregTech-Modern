package com.modularmc.gtpm.common.data;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.GTCEuAPI;
import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.block.ICoilType;
import com.modularmc.gtpm.api.capability.recipe.FluidRecipeCapability;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.capability.recipe.ItemRecipeCapability;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.element.GTFluidSlotElement;
import com.modularmc.gtpm.api.gui.element.GTItemSlotElement;
import com.modularmc.gtpm.api.gui.texture.ResourceTexture;
import com.modularmc.gtpm.api.recipe.*;
import com.modularmc.gtpm.api.recipe.RecipeCondition;
import com.modularmc.gtpm.api.recipe.content.Content;
import com.modularmc.gtpm.api.recipe.ingredient.SizedIngredientExtensions;
import com.modularmc.gtpm.api.recipe.ui.GTRecipeTypeUI.RecipeUISize;
import com.modularmc.gtpm.api.sound.ExistingSoundEntry;
import com.modularmc.gtpm.common.machine.multiblock.electric.FusionReactorMachine;
import com.modularmc.gtpm.common.machine.trait.customlogic.*;
import com.modularmc.gtpm.common.recipe.condition.AdjacentFluidCondition;
import com.modularmc.gtpm.data.recipe.builder.GTRecipeBuilder;
import com.modularmc.gtpm.integration.xei.GTXEIHelper;
import com.modularmc.gtpm.integration.xei.entry.fluid.FluidEntryList;
import com.modularmc.gtpm.integration.xei.entry.fluid.FluidHolderSetList;
import com.modularmc.gtpm.integration.xei.handlers.fluid.CycleFluidEntryHandler;
import com.modularmc.gtpm.integration.xei.handlers.item.CycleItemEntryHandler;
import com.modularmc.gtpm.utils.FormattingUtil;
import com.modularmc.mmclutils.utils.MathUtils;
import com.modularmc.gtpm.utils.ResearchManager;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.Translation;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.utils.LocalizationUtils;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import dev.vfyjxf.taffy.style.TaffyPosition;
import lombok.experimental.ExtensionMethod;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.modularmc.gtpm.api.gui.texture.ProgressTexture.FillDirection.*;
import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

@Trans(key = "gtpm.recipe.byproduct_tier",
       source = "Byproducts from %s§r+",
       translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s§r+时有副产品"))
@ExtensionMethod(SizedIngredientExtensions.class)
public class GTRecipeTypes {

    public static final String STEAM = "steam";
    public static final String ELECTRIC = "electric";
    public static final String GENERATOR = "generator";
    public static final String MULTIBLOCK = "multiblock";
    public static final String DUMMY = "dummy";

    //////////////////////////////////////
    // ********* Steam **********//
    //////////////////////////////////////
    public final static GTRecipeType STEAM_BOILER_RECIPES = REGISTRATE.recipeType("steam_boiler").group(STEAM)
            .localization(text -> text
                    .source("Steam Boiler")
                    .translation(MinecraftLocale.ZH_CN, "蒸汽锅炉"))
            .setMaxIOSize(1, 0, 1, 1)
            .setProgressBar(GuiTextures.progressBar(
                    (ResourceTexture) GuiTextures.PROGRESS_BAR_BOILER_FUEL.get(true), DOWN_TO_UP))
            .setMaxTooltips(1)
            .onRecipeBuild((builder, provider) -> {
                // all LBB recipes' duration is 1/4 the small boiler recipe's duration
                int duration = builder.duration / 4;
                if (duration > 0) {
                    GTRecipeTypes.LARGE_BOILER_RECIPES.copyFrom(builder).duration(duration).save(provider);
                }
            })
            .setSound(GTSoundEntries.FURNACE)
            .register();

    //////////////////////////////////////
    // ********* Common *********//
    //////////////////////////////////////
    public final static GTRecipeType FURNACE_RECIPES = REGISTRATE.recipeType("electric_furnace").group(ELECTRIC)
            .proxyRecipe(RecipeType.SMELTING)
            .localization(text -> text
                    .source("Electric Furnace")
                    .translation(MinecraftLocale.ZH_CN, "电炉"))
            .setMaxIOSize(1, 1, 0, 0).setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.EUt(4))
            .setSlotOverlay(false, false, GuiTextures.FURNACE_OVERLAY_1)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setSteamProgressBar(GuiTextures.PROGRESS_BAR_ARROW_STEAM, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.FURNACE)
            .register();

    public final static GTRecipeType ALLOY_SMELTER_RECIPES = REGISTRATE.recipeType("alloy_smelter").group(ELECTRIC)
            .localization(text -> text
                    .source("Alloy Smelter")
                    .translation(MinecraftLocale.ZH_CN, "合金炉"))
            .setMaxIOSize(2, 1, 0, 0).setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.FURNACE_OVERLAY_1)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setIconSupplier(() -> GTMachines.ALLOY_SMELTER[GTValues.LV].asStack())
            .setSteamProgressBar(GuiTextures.PROGRESS_BAR_ARROW_STEAM, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.FURNACE)
            .register();

    public final static GTRecipeType ARC_FURNACE_RECIPES = REGISTRATE.recipeType("arc_furnace").group(ELECTRIC)
            .localization(text -> text
                    .source("Arc Furnace")
                    .translation(MinecraftLocale.ZH_CN, "电弧炉"))
            .setMaxIOSize(1, 4, 1, 1)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARC_FURNACE, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ARC)
            .onRecipeBuild((recipeBuilder, provider) -> {
                if (recipeBuilder.input.getOrDefault(FluidRecipeCapability.CAP, Collections.emptyList()).isEmpty() &&
                        recipeBuilder.tickInput.getOrDefault(FluidRecipeCapability.CAP, Collections.emptyList())
                                .isEmpty()) {
                    recipeBuilder.inputFluids(GTMaterials.Oxygen.getFluid(recipeBuilder.duration));
                }
            })
            .addCustomRecipeLogic(ArcFurnaceLogic.INSTANCE)
            .register();

    public final static GTRecipeType ASSEMBLER_RECIPES = REGISTRATE.recipeType("assembler").group(ELECTRIC)
            .localization(text -> text
                    .source("Assembler")
                    .translation(MinecraftLocale.ZH_CN, "组装机"))
            .setMaxIOSize(9, 1, 1, 0)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.SLOT)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ASSEMBLER, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ASSEMBLER)
            .register();

    public final static GTRecipeType AUTOCLAVE_RECIPES = REGISTRATE.recipeType("autoclave").group(ELECTRIC)
            .localization(text -> text
                    .source("Autoclave")
                    .translation(MinecraftLocale.ZH_CN, "高压釜"))
            .setMaxIOSize(2, 2, 1, 1)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.DUST_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.CRYSTAL_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_CRYSTALLIZATION, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.FURNACE)
            .register();

    public final static GTRecipeType BENDER_RECIPES = REGISTRATE.recipeType("bender").group(ELECTRIC)
            .localization(text -> text
                    .source("Bender")
                    .translation(MinecraftLocale.ZH_CN, "卷板机"))
            .setMaxIOSize(2, 1, 0, 0)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, false, GuiTextures.BENDER_OVERLAY)
            .setSlotOverlay(false, false, true, GuiTextures.INT_CIRCUIT_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_BENDING, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.MOTOR)
            .register();

    public final static GTRecipeType BREWING_RECIPES = REGISTRATE.recipeType("brewery").group(ELECTRIC)
            .localization(text -> text
                    .source("Brewery")
                    .translation(MinecraftLocale.ZH_CN, "酿造室"))
            .setMaxIOSize(1, 0, 1, 1)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.duration(128).EUt(4))
            .setSlotOverlay(false, false, GuiTextures.BREWER_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, LEFT_TO_RIGHT))
            .addCustomRecipeLogic(BreweryLogic.INSTANCE)
            .setSound(GTSoundEntries.CHEMICAL)
            .register();

    public final static GTRecipeType MACERATOR_RECIPES = REGISTRATE.recipeType("macerator").group(ELECTRIC)
            .localization(text -> text
                    .source("Macerator")
                    .translation(MinecraftLocale.ZH_CN, "研磨机"))
            .setMaxIOSize(1, 4, 0, 0)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.duration(150).EUt(2))
            .setSlotOverlay(false, false, GuiTextures.CRUSHED_ORE_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.DUST_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_MACERATE, LEFT_TO_RIGHT))
            .setIconSupplier(() -> GTMachines.MACERATOR[GTValues.LV].asStack())
            .setSteamProgressBar(GuiTextures.PROGRESS_BAR_MACERATE_STEAM, LEFT_TO_RIGHT)
            .addCustomRecipeLogic(MaceratorLogic.INSTANCE)
            .setSound(GTSoundEntries.MACERATOR)
            .addDataInfo(data -> LocalizationUtils.format("gtpm.recipe.byproduct_tier", GTValues.VNF[GTValues.HV]))
            .register();

    public final static GTRecipeType CANNER_RECIPES = REGISTRATE.recipeType("canner").group(ELECTRIC)
            .localization(text -> text
                    .source("Canner")
                    .translation(MinecraftLocale.ZH_CN, "装罐机"))
            .setMaxIOSize(2, 2, 1, 1)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, false, GuiTextures.CANNER_OVERLAY)
            .setSlotOverlay(false, false, true, GuiTextures.CANISTER_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.CANISTER_OVERLAY)
            .setSlotOverlay(false, true, GuiTextures.DARK_CANISTER_OVERLAY)
            .setSlotOverlay(true, true, GuiTextures.DARK_CANISTER_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_CANNER, LEFT_TO_RIGHT))
            .addCustomRecipeLogic(CannerLogic.INSTANCE)
            .setSound(GTSoundEntries.BATH)
            .register();

    public final static GTRecipeType CENTRIFUGE_RECIPES = REGISTRATE.recipeType("centrifuge").group(ELECTRIC)
            .localization(text -> text
                    .source("Centrifuge")
                    .translation(MinecraftLocale.ZH_CN, "离心机"))
            .setMaxIOSize(2, 6, 1, 6)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.EUt(5))
            .setSlotOverlay(false, false, false, GuiTextures.EXTRACTOR_OVERLAY)
            .setSlotOverlay(false, false, true, GuiTextures.CANISTER_OVERLAY)
            .setSlotOverlay(false, true, true, GuiTextures.CENTRIFUGE_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_EXTRACT, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.CENTRIFUGE)
            .register();

    public final static GTRecipeType CHEMICAL_BATH_RECIPES = REGISTRATE.recipeType("chemical_bath").group(ELECTRIC)
            .localization(text -> text
                    .source("Chemical Bath")
                    .translation(MinecraftLocale.ZH_CN, "化学浸洗机"))
            .setMaxIOSize(1, 6, 1, 1).setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.EUt(GTValues.VA[GTValues.LV]))
            .setSlotOverlay(false, false, true, GuiTextures.BREWER_OVERLAY)
            .setSlotOverlay(true, false, false, GuiTextures.DUST_OVERLAY)
            .setSlotOverlay(true, false, true, GuiTextures.DUST_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_MIXER, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.BATH)
            .register();

    public final static GTRecipeType CHEMICAL_RECIPES = REGISTRATE.recipeType("chemical_reactor").group(ELECTRIC)
            .localization(text -> text
                    .source("Chemical Reactor")
                    .translation(MinecraftLocale.ZH_CN, "化学反应釜"))
            .setMaxIOSize(2, 2, 3, 2)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.EUt(GTValues.VA[GTValues.LV]))
            .setSlotOverlay(false, false, false, GuiTextures.MOLECULAR_OVERLAY_1)
            .setSlotOverlay(false, false, true, GuiTextures.MOLECULAR_OVERLAY_2)
            .setSlotOverlay(false, true, false, GuiTextures.MOLECULAR_OVERLAY_3)
            .setSlotOverlay(false, true, true, GuiTextures.MOLECULAR_OVERLAY_4)
            .setSlotOverlay(true, false, GuiTextures.VIAL_OVERLAY_1)
            .setSlotOverlay(true, true, GuiTextures.VIAL_OVERLAY_2)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, LEFT_TO_RIGHT))
            .setSound(GTValues.FOOLS.getAsBoolean() ? GTSoundEntries.SCIENCE : GTSoundEntries.CHEMICAL)
            .onRecipeBuild((recipeBuilder, provider) -> GTRecipeTypes.LARGE_CHEMICAL_RECIPES.copyFrom(recipeBuilder)
                    .save(provider))
            .register();

    public final static GTRecipeType COMPRESSOR_RECIPES = REGISTRATE.recipeType("compressor").group(ELECTRIC)
            .localization(text -> text
                    .source("Compressor")
                    .translation(MinecraftLocale.ZH_CN, "压缩机"))
            .setMaxIOSize(1, 1, 0, 0)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.duration(200).EUt(2))
            .setSlotOverlay(false, false, GuiTextures.COMPRESSOR_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_COMPRESS, LEFT_TO_RIGHT))
            .setIconSupplier(() -> GTMachines.COMPRESSOR[GTValues.LV].asStack())
            .setSteamProgressBar(GuiTextures.PROGRESS_BAR_COMPRESS_STEAM, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.COMPRESSOR)
            .register();

    public final static GTRecipeType CUTTER_RECIPES = REGISTRATE.recipeType("cutter").group(ELECTRIC)
            .localization(text -> text
                    .source("Cutter")
                    .translation(MinecraftLocale.ZH_CN, "切割机"))
            .setMaxIOSize(1, 2, 1, 0)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.SAWBLADE_OVERLAY)
            .setSlotOverlay(true, false, false, GuiTextures.CUTTER_OVERLAY)
            .setSlotOverlay(true, false, true, GuiTextures.DUST_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_SLICE, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.CUT)
            .onRecipeBuild((recipeBuilder, provider) -> {
                if (recipeBuilder.input.getOrDefault(FluidRecipeCapability.CAP, Collections.emptyList()).isEmpty() &&
                        recipeBuilder.tickInput.getOrDefault(FluidRecipeCapability.CAP, Collections.emptyList())
                                .isEmpty()) {
                    recipeBuilder
                            .copy(recipeBuilder.id.withSuffix("_water"))
                            .inputFluids(GTMaterials.Water.getFluid((int) MathUtils.clamp(
                                    recipeBuilder.duration * recipeBuilder.EUt() / 320, 4, 1000)))
                            .duration(recipeBuilder.duration * 2)
                            .save(provider);

                    recipeBuilder
                            .copy(recipeBuilder.id.withSuffix("_distilled_water"))
                            .inputFluids(GTMaterials.DistilledWater.getFluid((int) MathUtils.clamp(
                                    recipeBuilder.duration * recipeBuilder.EUt() / 426, 3, 750)))
                            .duration((int) (recipeBuilder.duration * 1.5))
                            .save(provider);

                    // Don't call buildAndRegister as we are mutating the original recipe and already in the middle of a
                    // buildAndRegister call.
                    // Adding a second call will result in duplicate recipe generation attempts
                    recipeBuilder.inputFluids(GTMaterials.Lubricant.getFluid((int) MathUtils.clamp(
                            recipeBuilder.duration * recipeBuilder.EUt() / 1280, 1, 250)));
                }
            })
            .register();

    public final static GTRecipeType DISTILLERY_RECIPES = REGISTRATE.recipeType("distillery").group(ELECTRIC)
            .localization(text -> text
                    .source("Distillery")
                    .translation(MinecraftLocale.ZH_CN, "蒸馏室"))
            .setMaxIOSize(1, 1, 1, 1)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, true, GuiTextures.BEAKER_OVERLAY_1)
            .setSlotOverlay(true, true, GuiTextures.BEAKER_OVERLAY_4)
            .setSlotOverlay(true, false, GuiTextures.DUST_OVERLAY)
            .setSlotOverlay(false, false, GuiTextures.INT_CIRCUIT_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.BOILER)
            .register();

    public final static GTRecipeType ELECTROLYZER_RECIPES = REGISTRATE.recipeType("electrolyzer").group(ELECTRIC)
            .localization(text -> text
                    .source("Electrolyzer")
                    .translation(MinecraftLocale.ZH_CN, "电解机"))
            .setMaxIOSize(2, 6, 1, 6)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, false, GuiTextures.LIGHTNING_OVERLAY_1)
            .setSlotOverlay(false, false, true, GuiTextures.CANISTER_OVERLAY)
            .setSlotOverlay(false, true, true, GuiTextures.LIGHTNING_OVERLAY_2)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_EXTRACT, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ELECTROLYZER)
            .register();

    public final static GTRecipeType ELECTROMAGNETIC_SEPARATOR_RECIPES = REGISTRATE
            .recipeType("electromagnetic_separator").group(ELECTRIC)
            .localization(text -> text
                    .source("Electromagnetic Separator")
                    .translation(MinecraftLocale.ZH_CN, "电磁选矿机"))
            .setMaxIOSize(1, 3, 0, 0).setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.CRUSHED_ORE_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.DUST_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_MAGNET, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ARC)
            .register();

    public final static GTRecipeType EXTRACTOR_RECIPES = REGISTRATE.recipeType("extractor").group(ELECTRIC)
            .localization(text -> text
                    .source("Extractor")
                    .translation(MinecraftLocale.ZH_CN, "提取机"))
            .setMaxIOSize(1, 1, 0, 1)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.duration(400).EUt(2))
            .setSlotOverlay(false, false, GuiTextures.EXTRACTOR_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_EXTRACT, LEFT_TO_RIGHT))
            .setIconSupplier(() -> GTMachines.EXTRACTOR[GTValues.LV].asStack())
            .setSteamProgressBar(GuiTextures.PROGRESS_BAR_EXTRACT_STEAM, LEFT_TO_RIGHT)
            .register();

    public final static GTRecipeType EXTRUDER_RECIPES = REGISTRATE.recipeType("extruder").group(ELECTRIC)
            .localization(text -> text
                    .source("Extruder")
                    .translation(MinecraftLocale.ZH_CN, "压模器"))
            .setMaxIOSize(2, 1, 0, 0)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, true, GuiTextures.MOLD_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_EXTRUDER, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.COMPRESSOR)
            .register();

    public final static GTRecipeType FERMENTING_RECIPES = REGISTRATE.recipeType("fermenter").group(ELECTRIC)
            .localization(text -> text
                    .source("Fermenter")
                    .translation(MinecraftLocale.ZH_CN, "发酵槽"))
            .setMaxIOSize(1, 1, 1, 1)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.EUt(2))
            .setSlotOverlay(false, false, true, GuiTextures.DUST_OVERLAY)
            .setSlotOverlay(true, false, true, GuiTextures.DUST_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.CHEMICAL)
            .register();

    public final static GTRecipeType FLUID_HEATER_RECIPES = REGISTRATE.recipeType("fluid_heater").group(ELECTRIC)
            .localization(text -> text
                    .source("Fluid Heater")
                    .translation(MinecraftLocale.ZH_CN, "流体加热器"))
            .setMaxIOSize(1, 0, 1, 1)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, true, GuiTextures.HEATING_OVERLAY_1)
            .setSlotOverlay(true, true, GuiTextures.HEATING_OVERLAY_2)
            .setSlotOverlay(false, false, GuiTextures.INT_CIRCUIT_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.BOILER)
            .register();

    public final static GTRecipeType FLUID_SOLIDFICATION_RECIPES = REGISTRATE.recipeType("fluid_solidifier")
            .group(ELECTRIC)
            .localization(text -> text
                    .source("Fluid Solidifier")
                    .translation(MinecraftLocale.ZH_CN, "流体固化器"))
            .setMaxIOSize(1, 1, 1, 0).setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.SOLIDIFIER_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.COOLING)
            .register();

    public final static GTRecipeType FORGE_HAMMER_RECIPES = REGISTRATE.recipeType("forge_hammer").group(ELECTRIC)
            .localization(text -> text
                    .source("Forge Hammer")
                    .translation(MinecraftLocale.ZH_CN, "锻造锤"))
            .setMaxIOSize(1, 1, 0, 0)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.HAMMER_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_HAMMER, UP_TO_DOWN))
            .setIconSupplier(() -> GTMachines.FORGE_HAMMER[GTValues.LV].asStack())
            .setSteamProgressBar(GuiTextures.PROGRESS_BAR_HAMMER_STEAM, UP_TO_DOWN)
            .setSound(GTSoundEntries.FORGE_HAMMER)
            .register();

    public final static GTRecipeType FORMING_PRESS_RECIPES = REGISTRATE.recipeType("forming_press").group(ELECTRIC)
            .localization(text -> text
                    .source("Forming Press")
                    .translation(MinecraftLocale.ZH_CN, "冲压机床"))
            .setMaxIOSize(6, 1, 0, 0).setEUIO(IO.IN)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_COMPRESS, LEFT_TO_RIGHT))
            .addCustomRecipeLogic(FormingPressLogic.INSTANCE)
            .setSound(GTSoundEntries.COMPRESSOR)
            .register();

    public final static GTRecipeType LATHE_RECIPES = REGISTRATE.recipeType("lathe").group(ELECTRIC)
            .localization(text -> text
                    .source("Lathe")
                    .translation(MinecraftLocale.ZH_CN, "车床"))
            .setMaxIOSize(1, 2, 0, 0).setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.PIPE_OVERLAY_1)
            .setSlotOverlay(true, false, false, GuiTextures.PIPE_OVERLAY_2)
            .setSlotOverlay(true, false, true, GuiTextures.DUST_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_LATHE, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.CUT)
            .register();

    public final static GTRecipeType MIXER_RECIPES = REGISTRATE.recipeType("mixer").group(ELECTRIC)
            .localization(text -> text
                    .source("Mixer")
                    .translation(MinecraftLocale.ZH_CN, "搅拌机"))
            .setMaxIOSize(6, 1, 2, 1).setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.DUST_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.DUST_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_MIXER, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.MIXER)
            .register();

    public final static GTRecipeType ORE_WASHER_RECIPES = REGISTRATE.recipeType("ore_washer").group(ELECTRIC)
            .localization(text -> text
                    .source("Ore Washer")
                    .translation(MinecraftLocale.ZH_CN, "洗矿厂"))
            .setMaxIOSize(2, 3, 1, 0)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.duration(400).EUt(16))
            .setSlotOverlay(false, false, GuiTextures.CRUSHED_ORE_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.DUST_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_BATH, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.BATH)
            .register();

    public final static GTRecipeType PACKER_RECIPES = REGISTRATE.recipeType("packer").group(ELECTRIC)
            .localization(text -> text
                    .source("Packer")
                    .translation(MinecraftLocale.ZH_CN, "打包机"))
            .setMaxIOSize(2, 2, 0, 0)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.EUt(12).duration(10))
            .setSlotOverlay(false, false, true, GuiTextures.BOX_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.BOXED_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_UNPACKER, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ASSEMBLER)
            .register();

    public final static GTRecipeType POLARIZER_RECIPES = REGISTRATE.recipeType("polarizer").group(ELECTRIC)
            .localization(text -> text
                    .source("Polarizer")
                    .translation(MinecraftLocale.ZH_CN, "两极磁化机"))
            .setMaxIOSize(1, 1, 0, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_MAGNET, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ARC)
            .register();

    public final static GTRecipeType LASER_ENGRAVER_RECIPES = REGISTRATE.recipeType("laser_engraver").group(ELECTRIC)
            .localization(text -> text
                    .source("Laser Engraver")
                    .translation(MinecraftLocale.ZH_CN, "激光蚀刻机"))
            .setMaxIOSize(2, 1, 0, 0).setEUIO(IO.IN)
            .setSlotOverlay(false, false, true, GuiTextures.LENS_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ELECTROLYZER)
            .register();

    public final static GTRecipeType SIFTER_RECIPES = REGISTRATE.recipeType("sifter").group(ELECTRIC)
            .localization(text -> text
                    .source("Sifter")
                    .translation(MinecraftLocale.ZH_CN, "筛选机"))
            .setMaxIOSize(1, 6, 0, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_SIFT, UP_TO_DOWN))
            .setSound(new ExistingSoundEntry(SoundEvents.SAND_PLACE, SoundSource.BLOCKS))
            .register();

    public final static GTRecipeType THERMAL_CENTRIFUGE_RECIPES = REGISTRATE.recipeType("thermal_centrifuge")
            .group(ELECTRIC)
            .localization(text -> text
                    .source("Thermal Centrifuge")
                    .translation(MinecraftLocale.ZH_CN, "热力离心机"))
            .setMaxIOSize(1, 3, 0, 0).setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.duration(400).EUt(30))
            .setSlotOverlay(false, false, GuiTextures.CRUSHED_ORE_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.DUST_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.CENTRIFUGE)
            .register();

    public final static GTRecipeType WIREMILL_RECIPES = REGISTRATE.recipeType("wiremill").group(ELECTRIC)
            .localization(text -> text
                    .source("Wiremill")
                    .translation(MinecraftLocale.ZH_CN, "线材轧机"))
            .setMaxIOSize(2, 1, 0, 0)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.WIREMILL_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_WIREMILL, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.MOTOR)
            .register();

    public final static GTRecipeType CIRCUIT_ASSEMBLER_RECIPES = REGISTRATE.recipeType("circuit_assembler")
            .group(ELECTRIC)
            .localization(text -> text
                    .source("Circuit Assembler")
                    .translation(MinecraftLocale.ZH_CN, "电路组装机"))
            .setMaxIOSize(6, 1, 1, 0).setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_CIRCUIT_ASSEMBLER, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ASSEMBLER)
            .onRecipeBuild((recipeBuilder, provider) -> {
                if (recipeBuilder.input.getOrDefault(FluidRecipeCapability.CAP, Collections.emptyList()).isEmpty() &&
                        recipeBuilder.tickInput.getOrDefault(FluidRecipeCapability.CAP, Collections.emptyList())
                                .isEmpty()) {
                    recipeBuilder.copy(recipeBuilder.id.withSuffix("_soldering_alloy"))
                            .inputFluids(GTMaterials.SolderingAlloy
                                    .getFluid(Math.max(1, (GTValues.L / 2) * recipeBuilder.getSolderMultiplier())))
                            .save(provider);

                    // Don't call buildAndRegister as we are mutating the original recipe and already in the middle of a
                    // buildAndRegister call.
                    // Adding a second call will result in duplicate recipe generation attempts
                    recipeBuilder.inputFluids(
                            GTMaterials.Tin.getFluid(Math.max(1, GTValues.L * recipeBuilder.getSolderMultiplier())));
                }
            })
            .register();

    public final static GTRecipeType GAS_COLLECTOR_RECIPES = REGISTRATE.recipeType("gas_collector").group(ELECTRIC)
            .localization(text -> text
                    .source("Gas Collector")
                    .translation(MinecraftLocale.ZH_CN, "集气室"))
            .setMaxIOSize(1, 0, 0, 1).setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.INT_CIRCUIT_OVERLAY)
            .setSlotOverlay(true, true, GuiTextures.CENTRIFUGE_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_GAS_COLLECTOR, LEFT_TO_RIGHT))
            .setOffsetVoltageText(true)
            .setSound(GTSoundEntries.COOLING)
            .register();

    public final static GTRecipeType AIR_SCRUBBER_RECIPES = REGISTRATE.recipeType("air_scrubber").group(ELECTRIC)
            .localization(text -> text
                    .source("Air Scrubber")
                    .translation(MinecraftLocale.ZH_CN, "空气净化器"))
            .setMaxIOSize(1, 3, 1, 3).setEUIO(IO.IN)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_GAS_COLLECTOR, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.COOLING)
            .register();

    public static final GTRecipeType RESEARCH_STATION_RECIPES = REGISTRATE.recipeType("research_station")
            .group(ELECTRIC)
            .localization(text -> text
                    .source("Research Station")
                    .translation(MinecraftLocale.ZH_CN, "研究站"))
            .setMaxIOSize(2, 1, 0, 0)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setSlotOverlay(false, false, GuiTextures.SCANNER_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.RESEARCH_STATION_OVERLAY)
            .setScanner(true)
            .setMaxTooltips(4)
            .setSound(GTValues.FOOLS.getAsBoolean() ? GTSoundEntries.SCIENCE : GTSoundEntries.COMPUTATION)
            .register();

    public final static GTRecipeType ROCK_BREAKER_RECIPES = REGISTRATE.recipeType("rock_breaker").group(ELECTRIC)
            .localization(text -> text
                    .source("Rock Breaker")
                    .translation(MinecraftLocale.ZH_CN, "碎岩机"))
            .setMaxIOSize(1, 4, 0, 0)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, false, GuiTextures.DUST_OVERLAY)
            .setSlotOverlay(true, false, GuiTextures.CRUSHED_ORE_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_MACERATE, LEFT_TO_RIGHT))
            .setIconSupplier(() -> GTMachines.ROCK_CRUSHER[GTValues.LV].asStack())
            .setSteamProgressBar(GuiTextures.PROGRESS_BAR_MACERATE_STEAM, LEFT_TO_RIGHT)
            .setUiBuilder(GTRecipeTypes::addRockBreakerFluidSlots)
            .setSound(GTSoundEntries.FIRE)
            .register();

    public static final GTRecipeType SCANNER_RECIPES = REGISTRATE.recipeType("scanner").group(ELECTRIC)
            .localization(text -> text
                    .source("Scanner")
                    .translation(MinecraftLocale.ZH_CN, "扫描仪"))
            .setMaxIOSize(2, 1, 1, 0)
            .setSlotOverlay(false, false, GuiTextures.DATA_ORB_OVERLAY)
            .setSlotOverlay(false, false, true, GuiTextures.SCANNER_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .addCustomRecipeLogic(new ResearchManager.DataStickCopyScannerLogic())
            .setScanner(true)
            .setSound(GTSoundEntries.ELECTROLYZER)
            .register();

    //////////////////////////////////////
    // ******* Generator *******//
    //////////////////////////////////////
    public final static GTRecipeType COMBUSTION_GENERATOR_FUELS = REGISTRATE.recipeType("combustion_generator")
            .group(GENERATOR)
            .localization(text -> text
                    .source("Combustion Generator")
                    .translation(MinecraftLocale.ZH_CN, "内燃发电机"))
            .setMaxIOSize(0, 0, 1, 0).setEUIO(IO.OUT)
            .setSlotOverlay(false, true, true, GuiTextures.FURNACE_OVERLAY_2)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.COMBUSTION)
            .register();

    public final static GTRecipeType GAS_TURBINE_FUELS = REGISTRATE.recipeType("gas_turbine").group(GENERATOR)
            .localization(text -> text
                    .source("Gas Turbine")
                    .translation(MinecraftLocale.ZH_CN, "燃气轮机"))
            .setMaxIOSize(0, 0, 1, 0)
            .setEUIO(IO.OUT)
            .setSlotOverlay(false, true, true, GuiTextures.DARK_CANISTER_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_GAS_COLLECTOR, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.TURBINE)
            .register();

    public final static GTRecipeType STEAM_TURBINE_FUELS = REGISTRATE.recipeType("steam_turbine").group(GENERATOR)
            .localization(text -> text
                    .source("Steam Turbine")
                    .translation(MinecraftLocale.ZH_CN, "蒸汽涡轮"))
            .setMaxIOSize(0, 0, 1, 1)
            .setEUIO(IO.OUT)
            .setSlotOverlay(false, true, true, GuiTextures.CENTRIFUGE_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_GAS_COLLECTOR, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.TURBINE)
            .register();

    public final static GTRecipeType PLASMA_GENERATOR_FUELS = REGISTRATE.recipeType("plasma_generator").group(GENERATOR)
            .localization(text -> text
                    .source("Plasma Generator")
                    .translation(MinecraftLocale.ZH_CN, "等离子燃料"))
            .setMaxIOSize(0, 0, 1, 1).setEUIO(IO.OUT)
            .setSlotOverlay(false, true, true, GuiTextures.CENTRIFUGE_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_GAS_COLLECTOR, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.TURBINE)
            .register();

    //////////////////////////////////////
    // ******* Multiblock *******//
    //////////////////////////////////////
    public final static GTRecipeType LARGE_BOILER_RECIPES = REGISTRATE.recipeType("large_boiler").group(MULTIBLOCK)
            .localization(text -> text
                    .source("Large Boiler")
                    .translation(MinecraftLocale.ZH_CN, "大型锅炉"))
            .setMaxIOSize(1, 0, 1, 1)
            .setProgressBar(GuiTextures.progressBar(
                    (ResourceTexture) GuiTextures.PROGRESS_BAR_BOILER_FUEL.get(true), DOWN_TO_UP))
            .setMaxTooltips(1)
            .setSound(GTSoundEntries.FURNACE)
            .register();

    public final static GTRecipeType COKE_OVEN_RECIPES = REGISTRATE.recipeType("coke_oven").group(MULTIBLOCK)
            .localization(text -> text
                    .source("Coke Oven")
                    .translation(MinecraftLocale.ZH_CN, "焦炉"))
            .setMaxIOSize(1, 1, 0, 1)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setMaxTooltips(1)
            .setSound(GTSoundEntries.FIRE)
            .register();

    public final static GTRecipeType PRIMITIVE_BLAST_FURNACE_RECIPES = REGISTRATE.recipeType("primitive_blast_furnace")
            .group(MULTIBLOCK)
            .localization(text -> text
                    .source("Primitive Blast Furnace")
                    .translation(MinecraftLocale.ZH_CN, "土高炉"))
            .setMaxIOSize(3, 3, 0, 0)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setMaxTooltips(1)
            .setSound(GTSoundEntries.FIRE)
            .register();

    public final static GTRecipeType BLAST_RECIPES = REGISTRATE.recipeType("electric_blast_furnace").group(MULTIBLOCK)
            .localization(text -> text
                    .source("Electric Blast Furnace")
                    .translation(MinecraftLocale.ZH_CN, "电力高炉"))
            .setMaxIOSize(3, 3, 1, 1).setEUIO(IO.IN)
            .addDataInfo(data -> {
                int temp = RecipeData.getInt(data, "ebf_temp");
                return LocalizationUtils.format("gtpm.recipe.temperature", FormattingUtil.formatTemperature(temp));
            })
            .addDataInfo(data -> {
                int temp = RecipeData.getInt(data, "ebf_temp");
                ICoilType requiredCoil = ICoilType.getMinRequiredType(temp);

                if (requiredCoil != null && !requiredCoil.getMaterial().isNull()) {
                    return LocalizationUtils.format("gtpm.recipe.coil.tier",
                            I18n.get(requiredCoil.getMaterial().getUnlocalizedName()));
                }
                return "";
            })
            .setUiBuilder((recipe, root, rootSize) -> addHeatingCoilSlot(recipe, root, rootSize, 32))
            .setSound(GTSoundEntries.FURNACE)
            .register();

    public final static GTRecipeType DISTILLATION_RECIPES = REGISTRATE.recipeType("distillation_tower")
            .group(MULTIBLOCK)
            .localization(text -> text
                    .source("Distillation Tower")
                    .translation(MinecraftLocale.ZH_CN, "蒸馏塔"))
            .setMaxIOSize(0, 1, 1, 12).setEUIO(IO.IN)
            .setSound(GTSoundEntries.CHEMICAL)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, LEFT_TO_RIGHT))
            .onRecipeBuild((recipeBuilder, provider) -> {
                if (RecipeData.getBoolean(recipeBuilder.data, "disable_distillery")) return;
                if (recipeBuilder.output.containsKey(FluidRecipeCapability.CAP)) {
                    Content inputContent = recipeBuilder.input.get(FluidRecipeCapability.CAP).getFirst();
                    SizedFluidIngredient input = FluidRecipeCapability.CAP.of(inputContent.getContent());
                    ItemStack[] outputs = recipeBuilder.output.containsKey(ItemRecipeCapability.CAP) ?
                            ItemRecipeCapability.CAP
                                    .of(recipeBuilder.output.get(ItemRecipeCapability.CAP).getFirst().getContent())
                                    .getItems() :
                            null;
                    ItemStack outputItem = outputs == null || outputs.length == 0 ? ItemStack.EMPTY : outputs[0];
                    if (input.ingredient().isEmpty()) return;
                    List<Content> contents = recipeBuilder.output.get(FluidRecipeCapability.CAP);
                    for (int i = 0; i < contents.size(); ++i) {
                        Content outputContent = contents.get(i);
                        SizedFluidIngredient output = FluidRecipeCapability.CAP.of(outputContent.getContent());
                        if (output.ingredient().hasNoFluids()) continue;
                        GTRecipeBuilder builder = DISTILLERY_RECIPES
                                .recipeBuilder(recipeBuilder.id.getPath() + "_to_" +
                                        BuiltInRegistries.FLUID.getKey(output.getFluids()[0].getFluid()).getPath())
                                .EUt(Math.max(1, recipeBuilder.EUt() / 4))
                                .tier(recipeBuilder.tier)
                                .circuitMeta(i + 1);

                        int ratio = RecipeHelper.getRatioForDistillery(input, output, outputItem);
                        int recipeDuration = (int) (recipeBuilder.duration * OverclockingLogic.STD_DURATION_FACTOR_INV);
                        boolean shouldDivide = ratio != 1;

                        boolean fluidsDivisible = RecipeHelper.isFluidStackDivisibleForDistillery(input, ratio) &&
                                RecipeHelper.isFluidStackDivisibleForDistillery(output, ratio);

                        SizedFluidIngredient dividedInputFluid = input
                                .copyWithAmount(Math.max(1, input.amount() / ratio));
                        SizedFluidIngredient dividedOutputFluid = output
                                .copyWithAmount(Math.max(1, output.amount() / ratio));

                        if (shouldDivide && fluidsDivisible) {
                            builder.chance(inputContent.chance)
                                    .tierChanceBoost(inputContent.tierChanceBoost)
                                    .inputFluids(dividedInputFluid)
                                    .chance(outputContent.chance)
                                    .tierChanceBoost(outputContent.tierChanceBoost)
                                    .outputFluids(dividedOutputFluid)
                                    .duration(Math.max(1, recipeDuration / ratio));
                        } else if (!shouldDivide) {
                            if (!outputItem.isEmpty()) {
                                builder.outputItems(outputItem);
                            }
                            builder.conditions.addAll(recipeBuilder.conditions);
                            builder.chance(inputContent.chance)
                                    .tierChanceBoost(inputContent.tierChanceBoost)
                                    .inputFluids(input)
                                    .chance(outputContent.chance)
                                    .tierChanceBoost(outputContent.tierChanceBoost)
                                    .outputFluids(output)
                                    .duration(recipeDuration)
                                    .save(provider);
                            continue;
                        }

                        if (!outputItem.isEmpty()) {
                            boolean itemsDivisible = outputItem.getCount() % ratio == 0 && fluidsDivisible;

                            if (fluidsDivisible && itemsDivisible) {
                                ItemStack stack = outputItem.copy();
                                stack.setCount(stack.getCount() / ratio);

                                builder.outputItems(stack);
                            }
                        }
                        builder.save(provider);
                    }
                }
            })
            .register();

    public final static GTRecipeType PYROLYSE_RECIPES = REGISTRATE.recipeType("pyrolyse_oven").group(MULTIBLOCK)
            .localization(text -> text
                    .source("Pyrolyse Oven")
                    .translation(MinecraftLocale.ZH_CN, "热解炉"))
            .setMaxIOSize(2, 1, 1, 1)
            .setEUIO(IO.IN)
            .setSound(GTSoundEntries.FIRE)
            .register();

    public final static GTRecipeType CRACKING_RECIPES = REGISTRATE.recipeType("cracker").group(MULTIBLOCK)
            .localization(text -> text
                    .source("Cracker")
                    .translation(MinecraftLocale.ZH_CN, "裂化机"))
            .setMaxIOSize(1, 0, 2, 2)
            .setEUIO(IO.IN)
            .setSlotOverlay(false, true, GuiTextures.CRACKING_OVERLAY_1)
            .setSlotOverlay(true, true, GuiTextures.CRACKING_OVERLAY_2)
            .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_CRACKING, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.FIRE)
            .register();

    public final static GTRecipeType IMPLOSION_RECIPES = REGISTRATE.recipeType("implosion_compressor").group(MULTIBLOCK)
            .localization(text -> text
                    .source("Implosion Compressor")
                    .translation(MinecraftLocale.ZH_CN, "聚爆压缩机"))
            .setMaxIOSize(3, 2, 0, 0).setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.duration(20).EUt(GTValues.VA[GTValues.LV]))
            .setSlotOverlay(false, false, true, GuiTextures.IMPLOSION_OVERLAY_1)
            .setSlotOverlay(false, false, false, GuiTextures.IMPLOSION_OVERLAY_2)
            .setSlotOverlay(true, false, true, GuiTextures.DUST_OVERLAY)
            .setSound(new ExistingSoundEntry(SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS))
            .register();

    public final static GTRecipeType VACUUM_RECIPES = REGISTRATE.recipeType("vacuum_freezer").group(MULTIBLOCK)
            .localization(text -> text
                    .source("Vacuum Freezer")
                    .translation(MinecraftLocale.ZH_CN, "真空冷冻机"))
            .setMaxIOSize(1, 1, 2, 1)
            .setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.EUt(GTValues.VA[GTValues.MV]))
            .setSound(GTSoundEntries.COOLING)
            .register();

    public final static GTRecipeType ASSEMBLY_LINE_RECIPES = REGISTRATE.recipeType("assembly_line").group(MULTIBLOCK)
            .localization(text -> text
                    .source("Assembly Line")
                    .translation(MinecraftLocale.ZH_CN, "装配线"))
            .setMaxIOSize(16, 1, 4, 0).setEUIO(IO.IN)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ASSEMBLER)
            .setHasResearchSlot(true)
            .onRecipeBuild(ResearchManager::createDefaultResearchRecipe)
            .register();

    public static final GTRecipeType LARGE_CHEMICAL_RECIPES = REGISTRATE.recipeType("large_chemical_reactor")
            .group(MULTIBLOCK)
            .localization(text -> text
                    .source("Large Chemical Reactor")
                    .translation(MinecraftLocale.ZH_CN, "大型化学反应釜"))
            .setMaxIOSize(3, 3, 5, 4).setEUIO(IO.IN)
            .prepareBuilder(recipeBuilder -> recipeBuilder.EUt(GTValues.VA[GTValues.LV]))
            .setSlotOverlay(false, false, false, GuiTextures.MOLECULAR_OVERLAY_1)
            .setSlotOverlay(false, false, true, GuiTextures.MOLECULAR_OVERLAY_2)
            .setSlotOverlay(false, true, false, GuiTextures.MOLECULAR_OVERLAY_3)
            .setSlotOverlay(false, true, true, GuiTextures.MOLECULAR_OVERLAY_4)
            .setSlotOverlay(true, false, GuiTextures.VIAL_OVERLAY_1)
            .setSlotOverlay(true, true, GuiTextures.VIAL_OVERLAY_2)
            .setSound(GTValues.FOOLS.getAsBoolean() ? GTSoundEntries.SCIENCE : GTSoundEntries.CHEMICAL)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, LEFT_TO_RIGHT))
            .setSmallRecipeMap(CHEMICAL_RECIPES)
            .register();

    public static final GTRecipeType FUSION_RECIPES = REGISTRATE.recipeType("fusion_reactor").group(MULTIBLOCK)
            .localization(text -> text
                    .source("Fusion Reactor")
                    .translation(MinecraftLocale.ZH_CN, "核聚变反应堆"))
            .setMaxIOSize(0, 0, 2, 1)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.progressBar(GuiTextures.PROGRESS_BAR_FUSION, LEFT_TO_RIGHT))
            .setSound(GTSoundEntries.ARC)
            .setOffsetVoltageText(true)
            .setMaxTooltips(4)
            .setUiBuilder(FusionReactorMachine::addEUToStartLabel)
            .register();

    public static final GTRecipeType DUMMY_RECIPES = REGISTRATE.recipeType("dummy").group(DUMMY)
            .localization(text -> text
                    .source("Dummy")
                    .translation(MinecraftLocale.ZH_CN, "占位符"))
            .setXEIVisible(false)
            .register();

    private static void addRockBreakerFluidSlots(GTRecipeDefinition recipe, UIElement root,
                                                 RecipeUISize rootSize) {
        List<HolderSet<Fluid>> fluids = new ArrayList<>();
        for (RecipeCondition condition : recipe.conditions) {
            if (condition instanceof AdjacentFluidCondition adjacentFluid) {
                fluids.addAll(adjacentFluid.getOrInitFluids(recipe.data));
            }
        }
        if (fluids.isEmpty()) {
            return;
        }

        int xOffset = 35;
        int yOffset = 0;
        int i = 0;
        for (HolderSet<Fluid> set : fluids) {
            if (set.size() == 0) {
                continue;
            }
            List<FluidEntryList> slots = Collections.singletonList(FluidHolderSetList.of(set, 1000));
            CycleFluidEntryHandler handler = new CycleFluidEntryHandler(slots);
            GTFluidSlotElement tank = new GTFluidSlotElement()
                    .setFluidTank(handler, 0)
                    .setBackgroundTexture(GuiTextures.FLUID_SLOT)
                    .setShowAmount(false)
                    .setAllowClickFilled(false)
                    .setAllowClickDrained(false)
                    .setIngredientIO(GTXEIHelper.input())
                    .xeiRecipeSlot();
            layoutElement(tank, rootSize.width() - 30 - xOffset, rootSize.height() - 30 + yOffset, 18, 18);
            root.addChild(tank);

            i++;
            xOffset = 20 * (2 - (i % 3)) - 5;
            yOffset = 20 * (i / 3);
        }
    }

    static void addHeatingCoilSlot(GTRecipeDefinition recipe, UIElement root,
                                   RecipeUISize rootSize, int yOffset) {
        int temp = RecipeData.getInt(recipe.data, "ebf_temp");
        List<List<ItemStack>> items = new ArrayList<>();
        items.add(GTCEuAPI.HEATING_COILS.entrySet().stream()
                .filter(coil -> coil.getKey().getCoilTemperature() >= temp)
                .map(coil -> new ItemStack(coil.getValue().get())).toList());
        CycleItemEntryHandler handler = CycleItemEntryHandler.createFromStacks(items);
        GTItemSlotElement slot = new GTItemSlotElement(handler, 0)
                .setCanPutItems(false)
                .setCanTakeItems(false)
                .setIngredientIO(GTXEIHelper.catalyst())
                .setBackgroundTexture(GuiTextures.SLOT)
                .xeiRecipeSlot();
        layoutElement(slot, rootSize.width() - 25, rootSize.height() - yOffset, 18, 18);
        root.addChild(slot);
    }

    private static void layoutElement(UIElement element, int x, int y, int width, int height) {
        element.layout(layout -> {
            layout.positionType(TaffyPosition.ABSOLUTE);
            layout.left(x);
            layout.top(y);
            layout.width(width);
            layout.height(height);
        });
    }

    public static void init() {
        GCYMRecipeTypes.init();
    }

    public @Nullable static GTRecipeType get(String name) {
        RecipeType<?> type = BuiltInRegistries.RECIPE_TYPE.get(GTPM.id(name));
        if (type instanceof GTRecipeType gtType) {
            return gtType;
        }
        return null;
    }
}
