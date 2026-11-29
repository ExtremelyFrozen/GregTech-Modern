package com.modularmc.gtpm.common.data.machines.tooltip;

import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.common.machine.multiblock.part.DataAccessHatchMachine;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.common.data.GTMachines.CREATIVE_TOOLTIPS;
import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public final class ResearchPartTooltips {

    public static final TipSpec COMPUTATION_INPUT = REGISTRATE.tips("computation_receiver_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Receives computation for multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构接收算力")))
            .include(PartTooltips.EXCLUSIVE));
    public static final TipSpec COMPUTATION_OUTPUT = REGISTRATE.tips("computation_transmitter_hatch",
            (tips, text) -> tips
                    .line(TipRole.SUMMARY, text.line(lang -> lang.source("Transmits computation from multiblocks")
                            .translation(MinecraftLocale.ZH_CN, "从多方块结构传输算力")))
                    .include(PartTooltips.EXCLUSIVE));
    public static final TipSpec DATA_INPUT = REGISTRATE.tips("data_receiver_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Receives research data for multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构接收研究数据")))
            .include(PartTooltips.EXCLUSIVE));
    public static final TipSpec DATA_OUTPUT = REGISTRATE.tips("data_transmitter_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Transmits research data from multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "从多方块结构传输研究数据")))
            .include(PartTooltips.EXCLUSIVE));
    public static final TipSpec OBJECT_HOLDER = REGISTRATE.tips("object_holder", (tips, text) -> tips
            .line(TipRole.SUMMARY,
                    text.line(lang -> lang.source("Holds the research object and data item for the Research Station")
                            .translation(MinecraftLocale.ZH_CN, "为研究站存放研究对象和数据物品")))
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Both slots lock during research")
                    .translation(MinecraftLocale.ZH_CN, "研究期间两个槽位都会锁定"))));

    private static final TipSpec DATA_ACCESS = REGISTRATE.tips("data_access_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Provides research data to multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "向多方块结构提供研究数据"))));
    private static final TipSpec.Template SLOTS = REGISTRATE.tipText("data_access_hatch.slots",
            lang -> lang.source("Data Item Slots: §f%s").translation(MinecraftLocale.ZH_CN, "数据物品槽位：§f%s"));
    public static final TipSpec CREATIVE_DATA_ACCESS = REGISTRATE.tips("creative_data_access_hatch",
            (tips, text) -> tips
                    .line(TipRole.SUMMARY, text.line(lang -> lang.source("Provides access to all research data")
                            .translation(MinecraftLocale.ZH_CN, "允许访问所有研究数据")))
                    .dynamic((context, lines) -> CREATIVE_TOOLTIPS.accept(context.stack(), lines))
                    .include(PartTooltips.SHARED));

    private ResearchPartTooltips() {}

    public static TipSpec dataAccessHatch(int tier) {
        return TipSpec.builder().include(DATA_ACCESS)
                .line(TipRole.STAT, SLOTS.component(DataAccessHatchMachine.dataSlots(tier)))
                .include(PartTooltips.EXCLUSIVE).build();
    }
}
