package com.modularmc.gtpm.common.machine.multiblock.electric;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.blockentity.BlockEntityCreationInfo;
import com.modularmc.gtpm.api.capability.IEnergyContainer;
import com.modularmc.gtpm.api.capability.recipe.EURecipeCapability;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.data.tag.TagPrefix;
import com.modularmc.gtpm.api.data.worldgen.bedrockore.WeightedMaterial;
import com.modularmc.gtpm.api.gui.fancy.ConfiguratorPanel;
import com.modularmc.gtpm.api.machine.fancyconfigurator.VoidingModeConfigurator;
import com.modularmc.gtpm.api.machine.fancyconfigurator.WorkingEnabledConfigurator;
import com.modularmc.gtpm.api.machine.multiblock.MultiblockDisplayText;
import com.modularmc.gtpm.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.modularmc.gtpm.api.misc.EnergyContainerList;
import com.modularmc.gtpm.common.data.GTBlocks;
import com.modularmc.gtpm.common.data.GTMaterialBlocks;
import com.modularmc.gtpm.common.data.GTMaterials;
import com.modularmc.gtpm.common.machine.trait.BedrockOreMinerLogic;
import com.modularmc.gtpm.common.machine.trait.FluidDrillLogic;
import com.modularmc.gtpm.utils.GTUtil;

import com.modularmc.mmclutils.utils.NumberUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@TransVariants(keyPrefix = "gtpm.multiblock.ore_rig",
               value = {
                       @Variant(id = "drilled_ore_entry",
                                source = " - %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = " - %s")),
                       @Variant(id = "drilled_ores_list",
                                source = "Ores:",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "矿石：")),
                       @Variant(id = "ore_amount",
                                source = "Drilling Rate: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "钻进速率：%s")),
               })
public class BedrockOreMinerMachine extends WorkableElectricMultiblockMachine {

    @Getter
    private final int tier;

    public BedrockOreMinerMachine(BlockEntityCreationInfo info, int tier) {
        super(info, new BedrockOreMinerLogic());
        this.tier = tier;
    }

    @NotNull
    @Override
    public BedrockOreMinerLogic getRecipeLogic() {
        return (BedrockOreMinerLogic) super.getRecipeLogic();
    }

    public int getEnergyTier() {
        var energyContainers = this.getCapabilitiesFlat(IO.IN, EURecipeCapability.CAP);
        if (energyContainers.isEmpty()) return this.tier;
        var energyCont = new EnergyContainerList(energyContainers.stream().filter(IEnergyContainer.class::isInstance)
                .map(IEnergyContainer.class::cast).toList());
        return Math.min(this.tier + 1,
                Math.max(this.tier, GTUtil.getFloorTierByVoltage(energyCont.getEffectiveVoltage())));
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        boolean formed = isFormed();
        MultiblockDisplayText.builder(textList, formed);
        if (!formed) return;

        int energyTier = getEnergyTier();
        textList.add(Component.translatable("gtpm.multiblock.max_energy_per_tick",
                GTValues.V[energyTier], GTValues.VNF[energyTier]));
        textList.add(Component.translatable("gtpm.multiblock.ore_rig.drilled_ores_list")
                .withStyle(ChatFormatting.GREEN));

        var logic = getRecipeLogic();
        List<WeightedMaterial> veinMaterials = logic.getVeinMaterials();
        if (veinMaterials == null) {
            Component noOre = Component.translatable("gtpm.multiblock.fluid_rig.no_fluid_in_area")
                    .withStyle(ChatFormatting.RED);
            textList.add(Component.translatable("gtpm.multiblock.ore_rig.drilled_ore_entry", noOre)
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        for (WeightedMaterial entry : veinMaterials) {
            Component oreInfo = entry.material().getLocalizedName().withStyle(ChatFormatting.GREEN);
            textList.add(Component.translatable("gtpm.multiblock.ore_rig.drilled_ore_entry", oreInfo)
                    .withStyle(ChatFormatting.GRAY));
        }
        float tickRate = getLevel().tickRateManager().tickrate();
        float orePerSecond = Mth.floor(logic.getOreToProduce() * tickRate / FluidDrillLogic.MAX_PROGRESS);
        Component amountInfo = Component.literal(NumberUtils.formatGrouped(orePerSecond) + "/s")
                .withStyle(ChatFormatting.BLUE);
        textList.add(Component.translatable("gtpm.multiblock.ore_rig.ore_amount", amountInfo)
                .withStyle(ChatFormatting.GRAY));
    }

    public static int getDepletionChance(int tier) {
        if (tier == GTValues.MV)
            return 1;
        if (tier == GTValues.HV)
            return 2;
        if (tier == GTValues.EV)
            return 8;
        return 1;
    }

    public static int getRigMultiplier(int tier) {
        if (tier == GTValues.MV)
            return 1;
        if (tier == GTValues.HV)
            return 4;
        if (tier == GTValues.EV)
            return 16;
        return 1;
    }

    public static Block getCasingState(int tier) {
        if (tier == GTValues.MV)
            return GTBlocks.CASING_STEEL_SOLID.get();
        if (tier == GTValues.HV)
            return GTBlocks.CASING_TITANIUM_STABLE.get();
        if (tier == GTValues.EV)
            return GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get();
        return GTBlocks.CASING_STEEL_SOLID.get();
    }

    @SuppressWarnings("DataFlowIssue")
    public static Block getFrameState(int tier) {
        if (tier == GTValues.MV)
            return GTMaterialBlocks.MATERIAL_BLOCKS.get(TagPrefix.frameGt, GTMaterials.Steel).get();
        if (tier == GTValues.HV)
            return GTMaterialBlocks.MATERIAL_BLOCKS.get(TagPrefix.frameGt, GTMaterials.Titanium).get();
        if (tier == GTValues.EV)
            return GTMaterialBlocks.MATERIAL_BLOCKS.get(TagPrefix.frameGt, GTMaterials.TungstenSteel).get();
        return GTMaterialBlocks.MATERIAL_BLOCKS.get(TagPrefix.frameGt, GTMaterials.Steel).get();
    }

    public static ResourceLocation getBaseTexture(int tier) {
        if (tier == GTValues.MV)
            return GTPM.id("block/casings/solid/machine_casing_solid_steel");
        if (tier == GTValues.HV)
            return GTPM.id("block/casings/solid/machine_casing_stable_titanium");
        if (tier == GTValues.EV)
            return GTPM.id("block/casings/solid/machine_casing_robust_tungstensteel");
        return GTPM.id("block/casings/solid/machine_casing_solid_steel");
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel configuratorPanel) {
        VoidingModeConfigurator.attachConfigurators(configuratorPanel,
                BedrockOreMinerMachine.this);
        configuratorPanel.attachConfigurators(new WorkingEnabledConfigurator(
                BedrockOreMinerMachine.this));
    }
}
