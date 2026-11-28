package com.modularmc.gtpm.common.data.machines.tooltip;

import com.modularmc.gtpm.api.tooltip.TipLine;
import com.modularmc.gtpm.api.tooltip.TipMeter;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.common.data.GTDataComponents;
import com.modularmc.gtpm.common.machine.storage.DrumMachine;
import com.modularmc.gtpm.common.machine.storage.QuantumChestMachine;
import com.modularmc.gtpm.common.machine.storage.QuantumTankMachine;
import com.modularmc.gtpm.utils.FormattingUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

public final class StorageTooltips {

    private StorageTooltips() {}

    public static TipSpec tank(long capacity) {
        return TipSpec.builder()
                .line(TipRole.SUMMARY, Component.translatable("gtpm.machine.quantum_tank.tooltip"))
                .line(TipRole.STAT, Component.translatable("gtpm.universal.tooltip.fluid_storage_capacity",
                        FormattingUtil.formatNumbers(capacity)))
                .dynamic((context, lines) -> {
                    FluidStack fluid;
                    long amount;
                    if (context.machine() instanceof QuantumTankMachine tank) {
                        fluid = tank.getStored();
                        amount = tank.getStoredAmount();
                    } else if (context.machine() instanceof DrumMachine drum) {
                        fluid = drum.getStored();
                        amount = fluid.getAmount();
                    } else {
                        var content = context.stack().get(GTDataComponents.LARGE_FLUID_CONTENT);
                        if (content == null) {
                            fluid = context.stack()
                                    .getOrDefault(GTDataComponents.FLUID_CONTENT, SimpleFluidContent.EMPTY)
                                    .copy();
                            amount = fluid.getAmount();
                        } else {
                            fluid = content.stored();
                            amount = content.amount();
                        }
                    }
                    if (amount == 0 && !fluid.isEmpty()) amount = fluid.getAmount();
                    Component text = Component.translatable("gtpm.universal.tooltip.fluid_stored", fluid.getHoverName(),
                            FormattingUtil.formatNumbers(amount));
                    lines.add(new TipLine(text, TipRole.STAT,
                            TipMeter.of(amount, capacity, TipMeter.FLUID_START, TipMeter.FLUID_END)));
                })
                .build();
    }

    public static TipSpec chest(long capacity) {
        return TipSpec.builder()
                .line(TipRole.SUMMARY, Component.translatable("gtpm.machine.quantum_chest.tooltip"))
                .dynamic((context, lines) -> {
                    ItemStack item;
                    long amount;
                    if (context.machine() instanceof QuantumChestMachine chest) {
                        item = chest.getStored();
                        amount = chest.getStoredAmount();
                    } else {
                        var storage = context.stack().get(GTDataComponents.LARGE_ITEM_CONTENT);
                        item = storage == null ? ItemStack.EMPTY : storage.stored();
                        amount = storage == null ? 0 : storage.amount();
                    }
                    Component capacityText = Component.translatable("gtpm.universal.tooltip.item_storage_total",
                            FormattingUtil.formatNumbers(capacity));
                    Component meterText = capacityText;
                    if (!item.isEmpty()) {
                        lines.add(new TipLine(capacityText, TipRole.STAT));
                        meterText = Component.translatable("gtpm.universal.tooltip.item_stored", item.getHoverName(),
                                FormattingUtil.formatNumbers(amount));
                    }
                    lines.add(new TipLine(meterText, TipRole.STAT,
                            TipMeter.of(amount, capacity, TipMeter.FLUID_START, TipMeter.FLUID_END)));
                })
                .build();
    }
}
