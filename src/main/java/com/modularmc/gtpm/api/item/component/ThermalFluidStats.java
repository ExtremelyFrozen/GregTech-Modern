package com.modularmc.gtpm.api.item.component;

import com.modularmc.gtpm.api.data.chemical.material.properties.FluidPipeProperties;
import com.modularmc.gtpm.api.misc.forge.SimpleThermalFluidHandlerItemStack;
import com.modularmc.gtpm.api.misc.forge.ThermalFluidHandlerItemStack;
import com.modularmc.gtpm.api.tooltip.TipLine;
import com.modularmc.gtpm.api.tooltip.TipMeter;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.client.TooltipsHandler;
import com.modularmc.gtpm.utils.FormattingUtil;
import com.modularmc.gtpm.utils.GTUtil;

import com.modularmc.mmclutils.utils.NumberUtils;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidUtil;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ThermalFluidStats implements IItemComponent, IComponentCapability, IAddInformation {

    public final int capacity;
    public final int maxFluidTemperature;
    public final boolean gasProof;
    public final boolean acidProof;
    public final boolean cryoProof;
    public final boolean plasmaProof;
    public final boolean allowPartialFill;

    protected ThermalFluidStats(int capacity, int maxFluidTemperature, boolean gasProof, boolean acidProof,
                                boolean cryoProof, boolean plasmaProof, boolean allowPartialFill) {
        this.capacity = capacity;
        this.maxFluidTemperature = maxFluidTemperature;
        this.gasProof = gasProof;
        this.acidProof = acidProof;
        this.cryoProof = cryoProof;
        this.plasmaProof = plasmaProof;
        this.allowPartialFill = allowPartialFill;
    }

    public static ThermalFluidStats create(int capacity, int maxFluidTemperature, boolean gasProof, boolean acidProof,
                                           boolean cryoProof, boolean plasmaProof, boolean allowPartialFill) {
        return new ThermalFluidStats(capacity, maxFluidTemperature, gasProof, acidProof, cryoProof, plasmaProof,
                allowPartialFill);
    }

    public static ThermalFluidStats create(int capacity, @NotNull FluidPipeProperties properties,
                                           boolean allowPartialFill) {
        return new ThermalFluidStats(capacity, properties.getMaxFluidTemperature(), properties.isGasProof(),
                properties.isAcidProof(), properties.isCryoProof(), properties.isPlasmaProof(), allowPartialFill);
    }

    @Override
    public void attachCapabilities(RegisterCapabilitiesEvent event, Item item) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, unused) -> {
            if (allowPartialFill) {
                return new ThermalFluidHandlerItemStack(stack, capacity, maxFluidTemperature, gasProof, acidProof,
                        cryoProof, plasmaProof);
            }
            return new SimpleThermalFluidHandlerItemStack(stack, capacity, maxFluidTemperature, gasProof, acidProof,
                    cryoProof, plasmaProof);
        }, item);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents,
                                TooltipFlag isAdvanced) {
        FluidUtil.getFluidContained(stack).ifPresentOrElse(tank -> {
            tooltipComponents.add(new TipLine(
                    Component.translatable("gtpm.universal.tooltip.fluid_stored", tank.getHoverName(),
                            tank.getAmount()),
                    TipRole.STAT, TipMeter.of(tank.getAmount(), capacity, TipMeter.FLUID_START, TipMeter.FLUID_END)));
            TooltipsHandler.appendFluidTooltips(tank, tooltipComponents::add, isAdvanced, context);
        }, () -> {
            tooltipComponents.add(new TipLine(Component.translatable("gtpm.universal.tooltip.fluid_storage_capacity",
                    NumberUtils.formatGrouped(capacity)), TipRole.STAT,
                    TipMeter.of(0, capacity, TipMeter.FLUID_START, TipMeter.FLUID_END)));
        });
        if (GTUtil.isShiftDown()) {
            tooltipComponents.add(Component.translatable("gtpm.fluid_pipe.max_temperature",
                    FormattingUtil.formatTemperature(maxFluidTemperature)));
            if (gasProof) tooltipComponents.add(Component.translatable("gtpm.fluid_pipe.gas_proof"));
            else tooltipComponents.add(Component.translatable("gtpm.fluid_pipe.not_gas_proof"));
            if (plasmaProof) tooltipComponents.add(Component.translatable("gtpm.fluid_pipe.plasma_proof"));
            if (cryoProof) tooltipComponents.add(Component.translatable("gtpm.fluid_pipe.cryo_proof"));
            if (acidProof) tooltipComponents.add(Component.translatable("gtpm.fluid_pipe.acid_proof"));
        } else if (gasProof || cryoProof || plasmaProof || acidProof) {
            tooltipComponents.add(Component.translatable("gtpm.tooltip.fluid_pipe_hold_shift"));
        }
    }
}
