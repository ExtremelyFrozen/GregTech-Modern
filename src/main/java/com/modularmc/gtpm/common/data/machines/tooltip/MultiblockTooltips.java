package com.modularmc.gtpm.common.data.machines.tooltip;

import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public final class MultiblockTooltips {

    public static final TipSpec HEATING_COILS = REGISTRATE.tips("heating_coils", (tips, text) -> tips
            .details(TipSpec.builder()
                    .line(TipRole.HEADING, text.line(lang -> lang.source("Heating Coils")
                            .translation(MinecraftLocale.ZH_CN, "线圈加成")))
                    .line(TipRole.BONUS, text.line(lang -> lang
                            .source("For every §f900K§7 above the recipe temperature, a multiplicative §f95%%§7 energy multiplier is applied pre-overclocking.")
                            .translation(MinecraftLocale.ZH_CN, "每超过配方温度§f900K§7，耗能均将乘以§f95%%§7（不计超频）。")))
                    .line(TipRole.BONUS, text.line(lang -> lang
                            .source("For every §f1800K§7 above the recipe temperature, one overclock becomes §f100%% efficient§7 (perfect overclock).")
                            .translation(MinecraftLocale.ZH_CN, "每超过配方温度§f1800K§7，将一次超频的效率变为§f100%%§7（无损超频）。")))
                    .line(TipRole.BONUS, text.line(lang -> lang
                            .source("For every voltage tier above §bMV§7, temperature is increased by §f100K§7.")
                            .translation(MinecraftLocale.ZH_CN, "超过§fMV§7后的每一级电压，都会将温度提高§f100K§7。")))
                    .build()));

    public static final TipSpec ELECTRIC_BLAST_FURNACE = REGISTRATE.tips("electric_blast_furnace", (tips, text) -> tips
            .line(TipRole.LORE, text.line(lang -> lang.source("Where's the electric smoker?")
                    .translation(MinecraftLocale.ZH_CN, "电力高炉有了，那电力烟熏炉呢？")))
            .include(HEATING_COILS));

    public static final TipSpec RESEARCH_STATION = REGISTRATE.tips("research_station", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("More than just a Multiblock Scanner")
                    .translation(MinecraftLocale.ZH_CN, "不仅仅是一个多方块扫描仪")))
            .line(TipRole.FEATURE,
                    text.line(lang -> lang.source("Used to scan onto §fData Orbs§7 and §fData Modules§7.")
                            .translation(MinecraftLocale.ZH_CN, "用于扫描§f数据球§7和§f数据模块§7。")))
            .line(TipRole.REQUIREMENT, text.line(lang -> lang.source("Requires §fComputation§7 to work.")
                    .translation(MinecraftLocale.ZH_CN, "需要§f算力§7来进行工作。")))
            .line(TipRole.BONUS,
                    text.line(lang -> lang.source("Providing more Computation allows the recipe to run faster.")
                            .translation(MinecraftLocale.ZH_CN, "提供更多的算力可以使研究进展的更快。"))));

    public static final TipSpec HIGH_PERFORMANCE_COMPUTATION_ARRAY = REGISTRATE.tips("hpca", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Just your average Supercomputer")
                    .translation(MinecraftLocale.ZH_CN, "只是普通的超级计算机")))
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Used to generate §fComputation§7 (and heat).")
                    .translation(MinecraftLocale.ZH_CN, "用于生产§f算力§7（同时会产生热量）。")))
            .line(TipRole.REQUIREMENT,
                    text.line(
                            lang -> lang.source("Requires HPCA components to generate §fCWU/t§7 (Compute Work Units).")
                                    .translation(MinecraftLocale.ZH_CN, "需要HPCA组件来生产§fCWU/t§7（计算工作单元）。"))));

    private MultiblockTooltips() {}
}
