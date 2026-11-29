package com.modularmc.gtpm.common.data.items.tooltip;

import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.client.util.TooltipHelper;
import com.modularmc.gtpm.utils.FormattingUtil;

import com.modularmc.registrate.localization.MinecraftLocale;

import net.minecraft.network.chat.Component;

import static com.modularmc.gtpm.common.cover.ConveyorCover.CONVEYOR_SCALING;
import static com.modularmc.gtpm.common.cover.PumpCover.PUMP_SCALING;
import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public final class ItemTooltips {

    public static final TipSpec PORTABLE_SCANNER = REGISTRATE.tips("portable_scanner", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Scans blocks and machines for information.")
                    .translation(MinecraftLocale.ZH_CN, "扫描方块和机器以获取信息。"))));

    private static final TipSpec SOLAR_PANEL = REGISTRATE.tips("solar_panel", (tips, text) -> {
        var lore = text.template(lang -> lang.source("May the Sun be with you.")
                .translation(MinecraftLocale.ZH_CN, "愿太阳与你同在。"));
        tips.dynamicLine(TipRole.LORE, context -> lore.component().withStyle(TooltipHelper.RAINBOW_HSL_SLOW))
                .line(TipRole.FEATURE, text.line(lang -> lang
                        .source("Produces §fEnergy§7 from the §eSun§7 as §fCover§7.")
                        .translation(MinecraftLocale.ZH_CN, "§7作§f覆盖板§7时利用§e太阳§7生产§f能量§7。")));
    });

    public static final TipSpec BASIC_SOLAR_PANEL = TipSpec.builder()
            .include(SOLAR_PANEL).line(TipRole.STAT, voltageOut(1, GTValues.ULV)).build();

    private static final TipSpec PUMP = REGISTRATE.tips("electric_pump", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang
                    .source("§7Transfers §fFluids§7 at specific rates as §fCover§7.")
                    .translation(MinecraftLocale.ZH_CN, "§7作§f覆盖板§7时以特定速率传输§f流体§7。"))));

    private static final TipSpec REGULATOR = REGISTRATE.tips("fluid_regulator", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang
                    .source("§7Limits §fFluids§7 to specific quantities as §fCover§7.")
                    .translation(MinecraftLocale.ZH_CN, "§7作§f覆盖板§7时限制§f流体§7的流量。"))));

    private static final TipSpec CONVEYOR = REGISTRATE.tips("conveyor_module", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang
                    .source("§7Transfers §fItems§7 at specific rates as §fCover§7.")
                    .translation(MinecraftLocale.ZH_CN, "§7作§f覆盖板§7时以特定速率传输§f物品§7。"))));

    private static final TipSpec ROBOT_ARM = REGISTRATE.tips("robot_arm", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang
                    .source("§7Limits §fItems§7 to specific quantities as §fCover§7.")
                    .translation(MinecraftLocale.ZH_CN, "作§f覆盖板§7时限制§f物品§7到特定数量。"))));

    public static final TipSpec INFINITE_WATER = REGISTRATE.tips("infinite_water_cover", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang
                    .source("§7Fills attached containers with §9Water§7 as §fCover§7.")
                    .translation(MinecraftLocale.ZH_CN, "§7作§f覆盖板§7时为所附着的容器供§9水§7。")))
            .line(TipRole.STAT, Component.translatable("gtpm.universal.tooltip.produces_fluid", 16_000 / 20)));

    public static final TipSpec FACE_MASK = protection("gtpm.hazard_trigger.inhalation");
    public static final TipSpec RUBBER_GLOVES = protection("gtpm.hazard_trigger.skin_contact");

    private ItemTooltips() {}

    public static TipSpec solarPanel(int tier) {
        return TipSpec.builder().include(SOLAR_PANEL).line(TipRole.STAT, voltageOut(GTValues.V[tier], tier)).build();
    }

    public static TipSpec pump(int tier) {
        return fluidTransfer(PUMP, tier);
    }

    public static TipSpec regulator(int tier) {
        return fluidTransfer(REGULATOR, tier);
    }

    public static TipSpec conveyor(int tier) {
        return itemTransfer(CONVEYOR, tier);
    }

    public static TipSpec robotArm(int tier) {
        return itemTransfer(ROBOT_ARM, tier);
    }

    private static TipSpec fluidTransfer(TipSpec feature, int tier) {
        return TipSpec.builder().include(feature)
                .line(TipRole.STAT, Component.translatable("gtpm.universal.tooltip.fluid_transfer_rate",
                        FormattingUtil.formatNumbers(PUMP_SCALING.applyAsInt(tier))))
                .build();
    }

    private static TipSpec itemTransfer(TipSpec feature, int tier) {
        int items = CONVEYOR_SCALING.applyAsInt(tier);
        var transfer = items >= 64 && items % 64 == 0 ?
                Component.translatable("gtpm.universal.tooltip.item_transfer_rate_stacks", items / 64) :
                Component.translatable("gtpm.universal.tooltip.item_transfer_rate", items);
        return TipSpec.builder().include(feature).line(TipRole.STAT, transfer).build();
    }

    private static Component voltageOut(long voltage, int tier) {
        return Component.translatable("gtpm.universal.tooltip.voltage_out", voltage, GTValues.VNF[tier]);
    }

    private static TipSpec protection(String effect) {
        return TipSpec.builder()
                .group(Component.translatable("gtpm.hazard_trigger.protection.description"),
                        TipSpec.builder().line(TipRole.SUPPORTED, Component.translatable(effect)).build())
                .build();
    }
}
