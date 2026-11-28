package com.modularmc.gtpm.common.data.machines.tooltip;

import com.modularmc.gtpm.api.item.MetaMachineItem;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.common.machine.multiblock.part.ParallelHatchPartMachine;
import com.modularmc.gtpm.config.GTPMConfigHolder;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import net.minecraft.network.chat.Component;

import java.util.function.IntSupplier;

import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

/** Reusable, styled item tooltip groups for machine registration. */
@TransVariants(keyPrefix = "gtpm.universal.tooltip",
               value = {
                       @Variant(id = "amperage_in",
                                source = "§eAmperage IN: §f%dA",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§e输入电流：§f%dA")),
                       @Variant(id = "amperage_in_out",
                                source = "§eAmperage IN/OUT: §f%dA",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§e输入/输出电流：§f%dA")),
                       @Variant(id = "base_production_fluid",
                                source = "§eBase Production: §f%d mB/t",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§e基础产出速率：§f%d mB/t")),
                       @Variant(id = "deprecated",
                                source = "§4§lWARNING:§r§4 DEPRECATED. WILL BE REMOVED IN A FUTURE VERSION.§r",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§4§l警告：§r§4已弃用。将在未来版本中移除。§r")),
                       @Variant(id = "energy_storage_capacity",
                                source = "§cEnergy Capacity: §r%d EU",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§c能量缓存：§r%d EU")),
                       @Variant(id = "fluid_storage_capacity",
                                source = "§9Fluid Capacity: §f%d mB",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§9流体容量：§f%d mB")),
                       @Variant(id = "fluid_storage_capacity_mult",
                                source = "§9Fluid Capacity: §f%d §7Tanks, §f%d mB §7each",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§9流体容量：§r共§f%d§7个流体槽，每个§f%d mB§7")),
                       @Variant(id = "fluid_stored",
                                source = "§2Fluid Stored: §f%s, %d mB",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§2内部流体：%2$d mB§f%1$s")),
                       @Variant(id = "fluid_transfer_rate",
                                source = "§bTransfer Rate: §f%d mB/t",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b传输速率：§f%d mB/t")),
                       @Variant(id = "item_storage_capacity",
                                source = "§6Item Slots: §f%d",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§6物品槽位数量：§f%d")),
                       @Variant(id = "item_stored",
                                source = "§dItem Stored: §f%s, %d items",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§d内部物品：§f%2$d个%1$s")),
                       @Variant(id = "item_transfer_rate",
                                source = "§bTransfer Rate: §f%d items/s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b传输速率：§f%d物品/s")),
                       @Variant(id = "item_transfer_rate_stacks",
                                source = "§bTransfer Rate: §f%d stacks/s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b传输速率：§f%d组/s")),
                       @Variant(id = "max_voltage_in",
                                source = "§aMax Voltage IN: §f%d (%s§f)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§a最大输入电压：§f%d（%s§f）")),
                       @Variant(id = "max_voltage_in_out",
                                source = "§aMax Voltage IN/OUT: §f%d EU/t (%s§f)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§a最大输入/输出电压：§f%d EU/t（%s§f）")),
                       @Variant(id = "max_voltage_out",
                                source = "§aMax Voltage OUT: §f%d (%s§f)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§a最大输出电压：§f%d（%s§f）")),
                       @Variant(id = "parallel",
                                source = "§dMax Parallel: §f%d",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§d最大并行：§f%d")),
                       @Variant(id = "produces_fluid",
                                source = "§eProduces: §f%d mB/t",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§e产出速率：§f%d mB/t")),
                       @Variant(id = "requires_redstone",
                                source = "§4Requires Redstone power",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§4需要红石信号")),
                       @Variant(id = "uses_per_op",
                                source = "Uses §f%d EU/operation",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "每次工作时消耗§f%d EU§7")),
                       @Variant(id = "uses_per_second",
                                source = "Uses §f%d EU/s §7while working",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "工作时消耗§f%d EU/s§7")),
                       @Variant(id = "voltage_in",
                                source = "§aVoltage IN: §f%d EU/t (%s§f)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§a输入电压：§f%d EU/t（%s§f）")),
                       @Variant(id = "voltage_in_out",
                                source = "§aVoltage IN/OUT: §f%d EU/t (%s§f)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§a输入/输出电压：§f%d EU/t（%s§f）")),
                       @Variant(id = "voltage_out",
                                source = "§aVoltage OUT: §f%d EU/t (%s§f)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§a输出电压：§f%d EU/t（%s§f）")),
                       @Variant(id = "working_area",
                                source = "§bWorking Area: §f%dx%d",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b工作范围：§f%dx%d")),
                       @Variant(id = "working_area_chunks",
                                source = "§bWorking Area: §f%dx%d Chunks",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§b工作范围：§f%dx%d 区块")),
                       @Variant(id = "working_area_chunks_max",
                                source = "§bMax Working Area: §f%dx%d Chunks",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§b最大工作范围：§f%dx%d 区块")),
               })
public final class MachineTooltips {

    @Trans(key = MachineTooltips.PARALLELIZABLE,
           source = "Can parallelize with Parallel Control Hatches.",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "通过并行控制仓让机器同时处理多个相同配方。"))
    private static final String PARALLELIZABLE = "gtpm.multiblock.parallelizable.tooltip";

    @Trans(key = MachineTooltips.EXACTLY_ONE_ENERGY_HATCH,
           source = "§fAccepts Exactly §6One §fEnergy Hatch.",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§f只允许有且仅有§6一个§f能源仓。"))
    private static final String EXACTLY_ONE_ENERGY_HATCH = "gtpm.multiblock.exact_hatch_1.tooltip";

    @Trans(key = MachineTooltips.ITEM_BUS_IMPORT,
           source = "Item Input for Multiblocks",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "为多方块结构输入物品"))
    private static final String ITEM_BUS_IMPORT = "gtpm.machine.item_bus.import.tooltip";

    @Trans(key = MachineTooltips.ITEM_BUS_EXPORT,
           source = "Item Output for Multiblocks",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "为多方块结构输出物品"))
    private static final String ITEM_BUS_EXPORT = "gtpm.machine.item_bus.export.tooltip";

    public static final TipSpec PARALLEL_HATCH = REGISTRATE.tips("parallel_hatch", (tips, text) -> {
        var capacity = text.template(lang -> lang.source("Allows up to %s recipes to run in parallel.")
                .translation(MinecraftLocale.ZH_CN, "允许同时处理至多 %s 个配方。"));
        tips.dynamicLine(TipRole.STAT, context -> {
            if (context.stack().getItem() instanceof MetaMachineItem item) {
                return capacity.component(ParallelHatchPartMachine.parallelCapacity(item.getDefinition().getTier()));
            }
            return null;
        }).line(TipRole.UNSUPPORTED, Component.translatable("gtpm.part_sharing.disabled"));
    });

    private static final TipSpec PIPELINE = REGISTRATE.tips("long_distance_pipeline", (tips, text) -> tips
            .line(TipRole.FEATURE,
                    text.line(lang -> lang.source("Connect with §fLong Distance Pipe§7 blocks to create a pipeline.")
                            .translation(MinecraftLocale.ZH_CN, "使用§f长距离管道§7方块连接管道接口以创建管路。")))
            .line(TipRole.REQUIREMENT,
                    text.line(lang -> lang.source("Pipelines must have exactly §f1 Input§7 and §f1 Output§7 endpoint.")
                            .translation(MinecraftLocale.ZH_CN, "管路必须有且仅有一个§f1输入§7接口和一个§f1输出§7接口。")))
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Only pipeline endpoints need to be §fchunk-loaded§7.")
                    .translation(MinecraftLocale.ZH_CN, "只有管道接口需要被§f区块加载§7。"))));

    public static final TipSpec ITEM_PIPELINE = pipeline("item_pipeline",
            () -> GTPMConfigHolder.INSTANCE.machines.ldItemPipeMinDistance);
    public static final TipSpec FLUID_PIPELINE = pipeline("fluid_pipeline",
            () -> GTPMConfigHolder.INSTANCE.machines.ldFluidPipeMinDistance);

    public static final TipSpec MUFFLER_HATCH = REGISTRATE.tips("muffler_hatch", (tips, text) -> tips
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Recovers waste from machines")
                    .translation(MinecraftLocale.ZH_CN, "从机器中回收废料")))
            .dynamicLine(TipRole.STAT, context -> {
                if (context.stack().getItem() instanceof MetaMachineItem item) {
                    return Component.translatable("gtpm.muffler.recovery_tooltip",
                            Math.max(1, item.getDefinition().getTier() * 10));
                }
                return null;
            })
            .line(TipRole.SUPPORTED, Component.translatable("gtpm.part_sharing.enabled"))
            .line(TipRole.WARNING, text.line(lang -> lang.source("DO NOT OBSTRUCT THE OUTPUT!")
                    .translation(MinecraftLocale.ZH_CN, "§l切 勿 阻 隔 输 出 口！"))));

    public static final TipSpec ROTOR_HOLDER = REGISTRATE.tips("rotor_holder", (tips, text) -> tips
            .line(TipRole.SUMMARY, text.line(lang -> lang.source("Rotor Holder for Multiblocks")
                    .translation(MinecraftLocale.ZH_CN, "为多方块结构固定转子，")))
            .line(TipRole.FEATURE, text.line(lang -> lang.source("Holds Rotor in place so it will not fly away")
                    .translation(MinecraftLocale.ZH_CN, "使其不能飞走")))
            .line(TipRole.UNSUPPORTED, Component.translatable("gtpm.part_sharing.disabled")));

    public static final TipSpec SINGLE_ENERGY_HATCH = TipSpec.builder()
            .line(TipRole.REQUIREMENT, Component.translatable(EXACTLY_ONE_ENERGY_HATCH)).build();

    private MachineTooltips() {}

    private static TipSpec pipeline(String name, IntSupplier minDistance) {
        return REGISTRATE.tips(name, (tips, text) -> {
            var distance = text.template(lang -> lang.source("§bMinimum Endpoint Distance: §f%s Blocks")
                    .translation(MinecraftLocale.ZH_CN, "§b最低接口间距：§f%s格方块"));
            tips.include(PIPELINE).dynamicLine(TipRole.STAT, context -> {
                int minimum = minDistance.getAsInt();
                return minimum > 0 ? distance.component(minimum) : null;
            });
        });
    }

    public static Component itemInput() {
        return Component.translatable(ITEM_BUS_IMPORT);
    }

    public static Component itemOutput() {
        return Component.translatable(ITEM_BUS_EXPORT);
    }

    public static Component singleEnergyHatch() {
        return Component.translatable(EXACTLY_ONE_ENERGY_HATCH);
    }

    public static Component parallelizable() {
        return Component.translatable(PARALLELIZABLE);
    }

    @TransVariants(keyPrefix = "gtpm.machine",
                   value = {
                           @Variant(id = "available_recipe_map_1.tooltip",
                                    source = "Available Recipe Types: %s",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可用配方类型：%s")),
                           @Variant(id = "available_recipe_map_2.tooltip",
                                    source = "Available Recipe Types: %s, %s",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可用配方类型：%s，%s")),
                           @Variant(id = "available_recipe_map_3.tooltip",
                                    source = "Available Recipe Types: %s, %s, %s",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                                text = "可用配方类型：%s，%s，%s")),
                           @Variant(id = "available_recipe_map_4.tooltip",
                                    source = "Available Recipe Types: %s, %s, %s, %s",
                                    translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                                text = "可用配方类型：%s，%s，%s，%s")),
                   })
    private static final String AVAILABLE_RECIPES = "gtpm.machine.available_recipe_map_";

    public static Component recipeTypes(Component... names) {
        if (names.length < 1 || names.length > 4) {
            throw new IllegalArgumentException("Expected one to four recipe types");
        }
        return Component.translatable(AVAILABLE_RECIPES + names.length + ".tooltip", (Object[]) names);
    }
}
