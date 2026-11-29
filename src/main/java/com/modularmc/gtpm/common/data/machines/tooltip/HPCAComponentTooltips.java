package com.modularmc.gtpm.common.data.machines.tooltip;

import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.client.util.TooltipHelper;
import com.modularmc.gtpm.common.data.GTMaterials;
import com.modularmc.gtpm.common.machine.trait.hpca.HPCAComponentTrait;
import com.modularmc.gtpm.common.machine.trait.hpca.HPCAComputationProviderTrait;
import com.modularmc.gtpm.common.machine.trait.hpca.HPCACoolantProviderTrait;
import com.modularmc.gtpm.utils.FormattingUtil;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public final class HPCAComponentTooltips {

    private static final TipSpec.Template UPKEEP = REGISTRATE.tipText("hpca_component.upkeep",
            lang -> lang.source("Upkeep Energy: §f%s EU/t").translation(MinecraftLocale.ZH_CN, "维持耗能：§f%s EU/t"));
    private static final TipSpec.Template MAX_ENERGY = REGISTRATE.tipText("hpca_component.max_energy",
            lang -> lang.source("Max Energy Use: §f%s EU/t").translation(MinecraftLocale.ZH_CN, "最大耗能：§f%s EU/t"));
    private static final TipSpec.Template COMPUTATION = REGISTRATE.tipText("hpca_component.computation",
            lang -> lang.source("Computation: §f%s CWU/t").translation(MinecraftLocale.ZH_CN, "算力：§f%s CWU/t"));
    private static final TipSpec.Template COOLING_REQUIRED = REGISTRATE.tipText("hpca_component.cooling_required",
            lang -> lang.source("Requires up to §f%s cooling").translation(MinecraftLocale.ZH_CN, "最多需要 §f%s 冷却"));
    private static final TipSpec.Template COOLING_PROVIDED = REGISTRATE.tipText("hpca_component.cooling_provided",
            lang -> lang.source("Cooling Provided: §f%s").translation(MinecraftLocale.ZH_CN, "提供冷却：§f%s"));
    private static final TipSpec.Template COOLANT = REGISTRATE.tipText("hpca_component.coolant",
            lang -> lang.source("Requires up to §f%s mB/t§7 of %s")
                    .translation(MinecraftLocale.ZH_CN, "最多需要 §f%s mB/t§7 的%s"));
    private static final TipSpec ACTIVE_COOLING = REGISTRATE.tips("hpca_component.active_cooling", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Active Cooling")
                    .translation(MinecraftLocale.ZH_CN, "主动冷却"))));
    private static final TipSpec PASSIVE_COOLING = REGISTRATE.tips("hpca_component.passive_cooling",
            (tips, text) -> tips
                    .line(TipRole.SUMMARY, text.line(lang -> lang.source("Passive Cooling")
                            .translation(MinecraftLocale.ZH_CN, "被动冷却"))));
    private static final TipSpec BRIDGE = REGISTRATE.tips("hpca_component.bridge", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Allows the HPCA to connect to Network Switches")
                    .translation(MinecraftLocale.ZH_CN, "允许 HPCA 连接网络交换机"))));
    private static final TipSpec OVERHEAT = REGISTRATE.tips("hpca_component.overheat", (tips, text) -> {
        var warning = text.template(lang -> lang.source("HPCA overheating can damage this component")
                .translation(MinecraftLocale.ZH_CN, "HPCA 过热可能损坏此组件"));
        tips.dynamicLine(TipRole.WARNING,
                context -> warning.component().withStyle(TooltipHelper.BLINKING_ORANGE.getCurrent()));
    });

    private HPCAComponentTooltips() {}

    public static TipSpec component(HPCAComponentTrait specification) {
        var tips = TipSpec.builder().include(PartTooltips.EXCLUSIVE);
        if (specification.upkeepEUt() > 0 && specification.upkeepEUt() != specification.maxEUt()) {
            tips.line(TipRole.STAT, UPKEEP.component(FormattingUtil.formatNumbers(specification.upkeepEUt())));
        }
        if (specification.maxEUt() > 0) {
            tips.line(TipRole.STAT, MAX_ENERGY.component(FormattingUtil.formatNumbers(specification.maxEUt())));
        }
        if (specification instanceof HPCAComputationProviderTrait computation) {
            tips.line(TipRole.STAT, COMPUTATION.component(computation.getCWUPerTick()))
                    .line(TipRole.REQUIREMENT, COOLING_REQUIRED.component(computation.getCoolingPerTick()));
        } else if (specification instanceof HPCACoolantProviderTrait cooling) {
            tips.include(cooling.isActiveCooler() ? ACTIVE_COOLING : PASSIVE_COOLING)
                    .line(TipRole.STAT, COOLING_PROVIDED.component(cooling.getCoolingAmount()));
            if (cooling.isActiveCooler()) {
                tips.line(TipRole.REQUIREMENT,
                        COOLANT.component(cooling.getMaxCoolantPerTick(), GTMaterials.PCBCoolant.getLocalizedName()));
            }
        }
        if (specification.allowBridging()) tips.include(BRIDGE);
        if (specification.canBeDamaged()) tips.include(OVERHEAT);
        return tips.build();
    }
}
