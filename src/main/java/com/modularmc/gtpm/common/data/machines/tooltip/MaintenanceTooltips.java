package com.modularmc.gtpm.common.data.machines.tooltip;

import com.modularmc.gtpm.api.machine.multiblock.CleanroomType;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.config.GTPMConfigHolder;

import com.modularmc.registrate.localization.MinecraftLocale;

import net.minecraft.network.chat.Component;

import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public final class MaintenanceTooltips {

    private static final TipSpec DISABLED = REGISTRATE.tips("maintenance_hatch.disabled", (tips, text) -> tips
            .line(TipRole.UNSUPPORTED,
                    text.line(lang -> lang.source("Maintenance is disabled by the server configuration")
                            .translation(MinecraftLocale.ZH_CN, "服务端配置已关闭维护机制"))));
    public static final TipSpec MANUAL = maintenance(REGISTRATE.tips("maintenance_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Repairs multiblock faults with tools or duct tape")
                    .translation(MinecraftLocale.ZH_CN, "使用工具或胶带修复多方块结构的维护故障")))));
    public static final TipSpec AUTOMATIC = maintenance(REGISTRATE.tips("auto_maintenance_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Automatically handles multiblock maintenance")
                    .translation(MinecraftLocale.ZH_CN, "自动维护多方块结构")))));
    private static final TipSpec.Template CLEANROOM = REGISTRATE.tipText("cleaning_maintenance_hatch.cleanroom",
            lang -> lang.source("Provides a §f%s§r environment")
                    .translation(MinecraftLocale.ZH_CN, "提供§f%s§r环境"));

    private MaintenanceTooltips() {}

    public static TipSpec maintenance(TipSpec active) {
        return TipSpec.builder()
                .deferred(context -> GTPMConfigHolder.INSTANCE.machines.enableMaintenance ? active : DISABLED)
                .include(PartTooltips.EXCLUSIVE).build();
    }

    public static TipSpec cleaning(CleanroomType cleanroom) {
        return TipSpec.builder().include(AUTOMATIC)
                .line(TipRole.SUPPORTED, CLEANROOM.component(Component.translatable(cleanroom.translationKey())))
                .build();
    }
}
