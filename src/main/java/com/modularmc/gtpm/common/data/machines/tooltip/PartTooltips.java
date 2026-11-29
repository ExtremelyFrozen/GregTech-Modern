package com.modularmc.gtpm.common.data.machines.tooltip;

import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.common.machine.multiblock.part.DualHatchPartMachine;
import com.modularmc.gtpm.common.machine.multiblock.part.FluidHatchPartMachine;
import com.modularmc.gtpm.common.machine.multiblock.part.ItemBusPartMachine;
import com.modularmc.gtpm.common.machine.multiblock.part.MufflerPartMachine;
import com.modularmc.gtpm.common.machine.multiblock.part.ParallelHatchPartMachine;
import com.modularmc.gtpm.common.machine.multiblock.part.ReservoirHatchPartMachine;
import com.modularmc.gtpm.common.machine.multiblock.part.SteamHatchPartMachine;
import com.modularmc.gtpm.common.machine.multiblock.part.SteamItemBusPartMachine;
import com.modularmc.gtpm.utils.FormattingUtil;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

/** Reusable descriptions and capacity rows for multiblock parts. */
public final class PartTooltips {

    public static final TipSpec SHARED = REGISTRATE.tips("part_sharing.shared", (tips, text) -> tips
            .line(TipRole.SUPPORTED, text.line(lang -> lang.source("Can be shared by multiple multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "可由多个多方块结构共享"))));
    public static final TipSpec EXCLUSIVE = REGISTRATE.tips("part_sharing.exclusive", (tips, text) -> tips
            .line(TipRole.UNSUPPORTED, text.line(lang -> lang.source("Cannot be shared by multiple multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "不可由多个多方块结构共享"))));

    private static final TipSpec.Template ITEM_SLOTS = REGISTRATE.tipText("part.item_slots",
            lang -> lang.source("Item Slots: §f%s").translation(MinecraftLocale.ZH_CN, "物品槽位数量：§f%s"));
    private static final TipSpec.Template FLUID_CAPACITY = REGISTRATE.tipText("part.fluid_capacity",
            lang -> lang.source("Fluid Capacity: §f%s mB").translation(MinecraftLocale.ZH_CN, "流体容量：§f%s mB"));
    private static final TipSpec.Template MULTIPLE_TANKS = REGISTRATE.tipText("part.multiple_tanks",
            lang -> lang.source("Fluid Capacity: §f%s§7 tanks, §f%s mB§7 each")
                    .translation(MinecraftLocale.ZH_CN, "流体容量：共 §f%s§7 个流体槽，每个 §f%s mB"));
    private static final TipSpec.Template PARALLEL_CAPACITY = REGISTRATE.tipText("parallel_hatch",
            lang -> lang.source("Allows up to %s recipes to run in parallel.")
                    .translation(MinecraftLocale.ZH_CN, "允许同时处理至多 %s 个配方。"));
    private static final TipSpec.Template RECOVERY_CHANCE = REGISTRATE.tipText("muffler_hatch.recovery",
            lang -> lang.source("Recovery Chance: §f%s").translation(MinecraftLocale.ZH_CN, "回收概率：§f%s"));

    public static final TipSpec ITEM_INPUT = REGISTRATE.tips("item_bus.input", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Item Input for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构输入物品"))));
    public static final TipSpec ITEM_OUTPUT = REGISTRATE.tips("item_bus.output", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Item Output for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构输出物品"))));
    public static final TipSpec FLUID_INPUT = REGISTRATE.tips("fluid_hatch.input", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Fluid Input for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构输入流体"))));
    public static final TipSpec FLUID_OUTPUT = REGISTRATE.tips("fluid_hatch.output", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Fluid Output for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构输出流体"))));
    private static final TipSpec DUAL_INPUT = REGISTRATE.tips("dual_hatch.input", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Item and Fluid Input for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构输入物品和流体"))));
    private static final TipSpec DUAL_OUTPUT = REGISTRATE.tips("dual_hatch.output", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Item and Fluid Output for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构输出物品和流体"))));

    private static final TipSpec STEAM_ONLY = REGISTRATE.tips("steam_part.requirement", (tips, text) -> tips
            .line(TipRole.REQUIREMENT, text.line(lang -> lang.source("Requires a steam multiblock")
                    .translation(MinecraftLocale.ZH_CN, "需要蒸汽多方块结构"))));
    public static final TipSpec STEAM_HATCH = REGISTRATE.tips("steam_input_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Supplies steam to the multiblock")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构供应蒸汽")))
            .include(fluidStorage(1, SteamHatchPartMachine.INITIAL_TANK_CAPACITY))
            .include(STEAM_ONLY)
            .include(SHARED));
    private static final TipSpec ITEM_PASSTHROUGH = REGISTRATE.tips("item_passthrough_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Transfers items from one side to the other")
                    .translation(MinecraftLocale.ZH_CN, "将物品从一侧传输到另一侧"))));
    private static final TipSpec FLUID_PASSTHROUGH = REGISTRATE.tips("fluid_passthrough_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Transfers fluids from one side to the other")
                    .translation(MinecraftLocale.ZH_CN, "将流体从一侧输送到另一侧"))));
    public static final TipSpec RESERVOIR = REGISTRATE.tips("reservoir_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Automatically refills its water tank")
                    .translation(MinecraftLocale.ZH_CN, "自动补满内部水槽")))
            .include(fluidStorage(1, ReservoirHatchPartMachine.FLUID_AMOUNT))
            .include(SHARED));
    public static final TipSpec COKE_OVEN = REGISTRATE.tips("coke_oven_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Allows automation access for the Coke Oven")
                    .translation(MinecraftLocale.ZH_CN, "使焦炉能够自动化")))
            .include(EXCLUSIVE));
    public static final TipSpec PUMP = REGISTRATE.tips("pump_hatch", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Primitive Fluid Output for the Water Pump")
                    .translation(MinecraftLocale.ZH_CN, "为原始水泵输出流体")))
            .include(SHARED));
    public static final TipSpec TANK_VALVE = REGISTRATE.tips("tank_valve", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Fills and drains multiblock tanks")
                    .translation(MinecraftLocale.ZH_CN, "用于吞吐多方块储罐中的流体")))
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Automatically outputs when facing down")
                    .translation(MinecraftLocale.ZH_CN, "正面向下时自动输出")))
            .include(EXCLUSIVE));
    private static final TipSpec MUFFLER = REGISTRATE.tips("muffler_hatch", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Recovers waste from machines")
                    .translation(MinecraftLocale.ZH_CN, "从机器中回收废料")))
            .line(TipRole.WARNING, text.line(lang -> lang.source("DO NOT OBSTRUCT THE OUTPUT!")
                    .translation(MinecraftLocale.ZH_CN, "§l切 勿 阻 隔 输 出 口！")))
            .include(SHARED));
    public static final TipSpec ROTOR_HOLDER = REGISTRATE.tips("rotor_holder", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Rotor Holder for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构固定转子，")))
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Holds Rotor in place so it will not fly away")
                    .translation(MinecraftLocale.ZH_CN, "使其不能飞走")))
            .include(EXCLUSIVE));

    private PartTooltips() {}

    public static TipSpec itemBus(int tier, IO io) {
        return TipSpec.builder().include(io == IO.OUT ? ITEM_OUTPUT : ITEM_INPUT)
                .include(itemStorage(ItemBusPartMachine.itemSlots(tier)))
                .include(SHARED).build();
    }

    public static TipSpec steamBus(IO io) {
        return TipSpec.builder().include(itemBus(SteamItemBusPartMachine.TIER, io))
                .include(STEAM_ONLY).build();
    }

    public static TipSpec fluidHatch(TipSpec description, int tier, int initialCapacity, int tanks) {
        return TipSpec.builder().include(description)
                .include(fluidStorage(tanks, FluidHatchPartMachine.getTankCapacity(initialCapacity, tier)))
                .include(SHARED).build();
    }

    public static TipSpec itemPassthrough(int tier) {
        return TipSpec.builder().include(ITEM_PASSTHROUGH)
                .include(itemStorage(ItemBusPartMachine.itemSlots(tier)))
                .include(SHARED).build();
    }

    public static TipSpec fluidPassthrough(int tier) {
        return fluidHatch(FLUID_PASSTHROUGH, tier, FluidHatchPartMachine.INITIAL_TANK_CAPACITY_1X, 1);
    }

    public static TipSpec dualHatch(int tier, IO io) {
        int itemSlots = DualHatchPartMachine.itemSlots(tier);
        int tanks = DualHatchPartMachine.tankSlotsForInventory(itemSlots);
        return TipSpec.builder().include(io == IO.OUT ? DUAL_OUTPUT : DUAL_INPUT)
                .include(itemStorage(itemSlots))
                .include(fluidStorage(tanks,
                        DualHatchPartMachine.getTankCapacity(DualHatchPartMachine.INITIAL_TANK_CAPACITY, tier)))
                .include(SHARED).build();
    }

    public static TipSpec parallelHatch(int tier) {
        return TipSpec.builder()
                .line(TipRole.STAT, PARALLEL_CAPACITY.component(ParallelHatchPartMachine.parallelCapacity(tier)))
                .include(EXCLUSIVE).build();
    }

    public static TipSpec muffler(int tier) {
        return TipSpec.builder().include(MUFFLER)
                .line(TipRole.STAT, RECOVERY_CHANCE.component(MufflerPartMachine.recoveryPercent(tier) + "%"))
                .build();
    }

    public static TipSpec itemStorage(int slots) {
        return TipSpec.builder().line(TipRole.STAT, ITEM_SLOTS.component(slots)).build();
    }

    public static TipSpec fluidStorage(int tanks, long capacityPerTank) {
        String capacity = FormattingUtil.formatNumbers(capacityPerTank);
        return TipSpec.builder()
                .line(TipRole.STAT,
                        tanks == 1 ? FLUID_CAPACITY.component(capacity) : MULTIPLE_TANKS.component(tanks, capacity))
                .build();
    }
}
