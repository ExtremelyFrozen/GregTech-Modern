package com.modularmc.gtpm.common.data.machines.tooltip;

import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.machine.trait.NotifiableEnergyContainer;
import com.modularmc.gtpm.api.machine.trait.NotifiableLaserContainer;
import com.modularmc.gtpm.api.tooltip.TipLine;
import com.modularmc.gtpm.api.tooltip.TipMeter;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.common.machine.multiblock.part.DiodePartMachine;
import com.modularmc.gtpm.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.modularmc.gtpm.common.machine.multiblock.part.LaserHatchPartMachine;
import com.modularmc.gtpm.utils.FormattingUtil;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public final class EnergyHatchTooltips {

    private static final TipSpec INPUT = REGISTRATE.tips("energy_hatch.input", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Energy Input for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构输入能量"))));
    private static final TipSpec OUTPUT = REGISTRATE.tips("energy_hatch.output", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Energy Output for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构输出能量"))));
    private static final TipSpec SUBSTATION_INPUT = REGISTRATE.tips("substation_hatch.input", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Energy Input for the Power Substation")
                    .translation(MinecraftLocale.ZH_CN, "为蓄能变电站输入能量"))));
    private static final TipSpec SUBSTATION_OUTPUT = REGISTRATE.tips("substation_hatch.output", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Energy Output for the Power Substation")
                    .translation(MinecraftLocale.ZH_CN, "为蓄能变电站输出能量"))));
    private static final TipSpec LASER_INPUT = REGISTRATE.tips("laser_hatch.input", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Receives power over a distance")
                    .translation(MinecraftLocale.ZH_CN, "从远处接收能量"))));
    private static final TipSpec LASER_OUTPUT = REGISTRATE.tips("laser_hatch.output", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Transmits power over a distance")
                    .translation(MinecraftLocale.ZH_CN, "向远处传输能量"))));
    private static final TipSpec LASER_CABLES = REGISTRATE.tips("laser_hatch.cables", (tips, text) -> tips
            .line(TipRole.REQUIREMENT, text.line(lang -> lang.source("Laser cables must run in a straight line")
                    .translation(MinecraftLocale.ZH_CN, "激光线缆必须呈直线铺设"))));
    private static final TipSpec DIODE = REGISTRATE.tips("diode", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Routes energy in one direction and limits amperage")
                    .translation(MinecraftLocale.ZH_CN, "限制电流并允许能量单向流通")))
            .line(TipRole.RIGHT_CLICK, text.line(lang -> lang.source("Use a Soft Mallet to change the amperage limit")
                    .translation(MinecraftLocale.ZH_CN, "用软锤右击以切换电流上限"))));

    private static final TipSpec.Template VOLTAGE_IN = REGISTRATE.tipText("energy_hatch.voltage_in",
            lang -> lang.source("Input Voltage: §f%s EU/t (%s§f)")
                    .translation(MinecraftLocale.ZH_CN, "输入电压：§f%s EU/t（%s§f）"));
    private static final TipSpec.Template VOLTAGE_OUT = REGISTRATE.tipText("energy_hatch.voltage_out",
            lang -> lang.source("Output Voltage: §f%s EU/t (%s§f)")
                    .translation(MinecraftLocale.ZH_CN, "输出电压：§f%s EU/t（%s§f）"));
    private static final TipSpec.Template VOLTAGE_BOTH = REGISTRATE.tipText("diode.voltage",
            lang -> lang.source("Input / Output Voltage: §f%s EU/t (%s§f)")
                    .translation(MinecraftLocale.ZH_CN, "输入/输出电压：§f%s EU/t（%s§f）"));
    private static final TipSpec.Template DIODE_AMPS = REGISTRATE.tipText("diode.amperage",
            lang -> lang.source("Amperage Limit: §f%s–%s A")
                    .translation(MinecraftLocale.ZH_CN, "电流上限：§f%s–%s A"));
    private static final TipSpec.Template AMPERAGE_IN = REGISTRATE.tipText("energy_hatch.amperage_in",
            lang -> lang.source("Input Amperage: §f%s A")
                    .translation(MinecraftLocale.ZH_CN, "输入电流：§f%s A"));
    private static final TipSpec.Template AMPERAGE_OUT = REGISTRATE.tipText("energy_hatch.amperage_out",
            lang -> lang.source("Output Amperage: §f%s A")
                    .translation(MinecraftLocale.ZH_CN, "输出电流：§f%s A"));
    private static final TipSpec.Template CAPACITY = REGISTRATE.tipText("energy_hatch.capacity",
            lang -> lang.source("Energy Capacity: §f%s EU").translation(MinecraftLocale.ZH_CN, "能量缓存：§f%s EU"));
    private static final TipSpec.Template STORED_ENERGY = REGISTRATE.tipText("energy_hatch.stored",
            lang -> lang.source("Stored Energy: §f%s / %s EU").translation(MinecraftLocale.ZH_CN, "储能：§f%s / %s EU"));

    private EnergyHatchTooltips() {}

    public static TipSpec energyHatch(int tier, IO io, int amperage) {
        return stats(tier, io, amperage, EnergyHatchPartMachine.getHatchEnergyCapacity(tier, io, amperage))
                .include(io == IO.OUT ? OUTPUT : INPUT).include(PartTooltips.SHARED).build();
    }

    public static TipSpec substationHatch(int tier, IO io, int amperage) {
        return stats(tier, io, amperage, EnergyHatchPartMachine.getHatchEnergyCapacity(tier, io, amperage))
                .include(io == IO.OUT ? SUBSTATION_OUTPUT : SUBSTATION_INPUT).include(PartTooltips.SHARED).build();
    }

    public static TipSpec laserHatch(int tier, IO io, int amperage) {
        return stats(tier, io, amperage, LaserHatchPartMachine.getHatchEnergyCapacity(tier, amperage))
                .include(io == IO.OUT ? LASER_OUTPUT : LASER_INPUT)
                .include(LASER_CABLES).include(PartTooltips.EXCLUSIVE).build();
    }

    public static TipSpec diode(int tier) {
        return TipSpec.builder().include(DIODE)
                .line(TipRole.STAT,
                        VOLTAGE_BOTH.component(FormattingUtil.formatNumbers(GTValues.V[tier]), GTValues.VNF[tier]))
                .line(TipRole.STAT, DIODE_AMPS.component(DiodePartMachine.AmpMode.MODE_1A.getAmpValue(),
                        DiodePartMachine.MAX_AMPS))
                .include(PartTooltips.SHARED).build();
    }

    private static TipSpec.Builder stats(int tier, IO io, int amperage, long capacity) {
        TipSpec.Template voltage = io == IO.OUT ? VOLTAGE_OUT : VOLTAGE_IN;
        TipSpec.Template amps = io == IO.OUT ? AMPERAGE_OUT : AMPERAGE_IN;
        var capacityLine = new TipLine(CAPACITY.component(FormattingUtil.formatNumbers(capacity)), TipRole.STAT);
        return TipSpec.builder()
                .line(TipRole.STAT,
                        voltage.component(FormattingUtil.formatNumbers(GTValues.V[tier]), GTValues.VNF[tier]))
                .line(TipRole.STAT, amps.component(FormattingUtil.formatNumbers(amperage)))
                .dynamic((context, lines) -> {
                    var machine = context.machine();
                    if (machine != null) {
                        NotifiableEnergyContainer container = machine.getTrait(NotifiableEnergyContainer.TYPE);
                        if (container == null) container = machine.getTrait(NotifiableLaserContainer.TYPE);
                        if (container != null) {
                            long stored = container.getEnergyStored();
                            long maximum = container.getEnergyCapacity();
                            var text = STORED_ENERGY.component(FormattingUtil.formatNumbers(stored),
                                    FormattingUtil.formatNumbers(maximum));
                            lines.add(new TipLine(text, TipRole.STAT,
                                    TipMeter.of(stored, maximum, TipMeter.ENERGY_START, TipMeter.ENERGY_END)));
                            return;
                        }
                    }
                    lines.add(capacityLine);
                });
    }
}
