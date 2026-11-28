package com.modularmc.gtpm.common.data.blocks.tooltip;

import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public final class BlockTooltips {

    public static final TipSpec BRITTLE_CHARCOAL = REGISTRATE.tips("brittle_charcoal", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Produced by the Charcoal Pile Igniter.")
                    .translation(MinecraftLocale.ZH_CN, "产自木炭堆点火器。")))
            .line(TipRole.BONUS, text.line(lang -> lang.source("Mine this to get Charcoal.")
                    .translation(MinecraftLocale.ZH_CN, "挖掘可掉落木炭。"))));

    public static final TipSpec LASER_PIPE = REGISTRATE.tips("laser_pipe", (tips, text) -> tips
            .line(TipRole.FEATURE,
                    text.line(lang -> lang.source("§7Transmitting power with §fno loss§7 in straight lines")
                            .translation(MinecraftLocale.ZH_CN, "§f无损§7传递能量，仅限直线摆放"))));

    public static final TipSpec OPTICAL_PIPE = REGISTRATE.tips("optical_pipe", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang.source("§7Transmitting §fComputation§7 or §fResearch Data§7")
                    .translation(MinecraftLocale.ZH_CN, "§7传递§f算力§7或§f研究数据§7"))));

    public static final TipSpec BRONZE_CASING = REGISTRATE.tips("bronze_steam_casing", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang.source("For your first Steam Machines")
                    .translation(MinecraftLocale.ZH_CN, "用来制作你的第一批蒸汽机器"))));

    public static final TipSpec STEEL_CASING = REGISTRATE.tips("steel_steam_casing", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang.source("For improved Steam Machines")
                    .translation(MinecraftLocale.ZH_CN, "用来制作更高等级的蒸汽机器"))));

    public static final TipSpec FILTER_CASING = REGISTRATE.tips("filter_casing", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Creates a §aParticle-Free§7 environment")
                    .translation(MinecraftLocale.ZH_CN, "创建一个§a无尘§7环境"))));

    public static final TipSpec STERILIZING_FILTER_CASING = REGISTRATE.tips("sterilizing_filter_casing",
            (tips, text) -> tips
                    .line(TipRole.FEATURE, text.line(lang -> lang.source("Creates a §aSterilized§7 environment")
                            .translation(MinecraftLocale.ZH_CN, "创造一个§a无菌§7环境"))));

    private BlockTooltips() {}
}
