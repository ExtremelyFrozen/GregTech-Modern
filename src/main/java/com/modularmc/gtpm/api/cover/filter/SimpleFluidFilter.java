package com.modularmc.gtpm.api.cover.filter;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.element.GTPhantomFluidSlotElement;
import com.modularmc.gtpm.api.gui.element.GTToggleButtonElement;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.sync_system.FieldCodecs;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.managed.ISyncAnnotated;
import com.modularmc.gtpm.common.data.GTDataComponents;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import com.mojang.serialization.Codec;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import static com.modularmc.gtpm.api.gui.UITemplate.setBounds;

public class SimpleFluidFilter implements FluidFilter, ISyncAnnotated {

    public static final Codec<SimpleFluidFilter> CODEC = FieldCodecs.createCodec(SimpleFluidFilter::new);

    static {
        FieldCodecs.register(SimpleFluidFilter.class, CODEC);
    }
    @Getter
    @SaveField
    protected boolean isBlackList;
    @Getter
    @SaveField
    protected boolean ignoreNbt;
    @Getter
    @SaveField(nbtKey = "storedMatches")
    protected FluidStack[] matches = new FluidStack[9];

    protected Consumer<SimpleFluidFilter> itemWriter = filter -> {};
    protected Consumer<SimpleFluidFilter> onUpdated = filter -> itemWriter.accept(filter);

    @Getter
    protected int maxStackSize = 1;

    private final List<GTPhantomFluidSlotElement> fluidSlots = new ArrayList<>();

    protected SimpleFluidFilter() {
        Arrays.fill(matches, FluidStack.EMPTY);
    }

    protected SimpleFluidFilter(boolean isBlackList, boolean ignoreNbt, List<FluidStack> matches) {
        this.isBlackList = isBlackList;
        this.ignoreNbt = ignoreNbt;
        Arrays.setAll(this.matches, i -> i < matches.size() ? matches.get(i).copy() : FluidStack.EMPTY);
    }

    public static SimpleFluidFilter loadFilter(ItemStack itemStack) {
        var saved = itemStack.get(GTDataComponents.SIMPLE_FLUID_FILTER);
        var handler = saved == null ? new SimpleFluidFilter() : saved.copyConfiguration();
        handler.itemWriter = filter -> itemStack.set(GTDataComponents.SIMPLE_FLUID_FILTER, filter.copyConfiguration());
        return handler;
    }

    private SimpleFluidFilter copyConfiguration() {
        return new SimpleFluidFilter(isBlackList, ignoreNbt, Arrays.asList(matches));
    }

    /** Applies settings from the editor using this filter's current per-slot limit. */
    public void applyConfiguration(SimpleFluidFilter configuration) {
        isBlackList = configuration.isBlackList;
        ignoreNbt = configuration.ignoreNbt;
        for (int i = 0; i < matches.length; i++) {
            var stack = i < configuration.matches.length ? configuration.matches[i] : FluidStack.EMPTY;
            if (!FluidStack.matches(matches[i], stack)) {
                matches[i] = stack.copyWithAmount(Math.min(stack.getAmount(), maxStackSize));
            }
        }
        onUpdated.accept(this);
    }

    @Override
    public void setOnUpdated(Consumer<FluidFilter> onUpdated) {
        this.onUpdated = filter -> {
            this.itemWriter.accept(filter);
            onUpdated.accept(filter);
        };
    }

    @Override
    public boolean isBlank() {
        return !isBlackList && !ignoreNbt && Arrays.stream(matches).allMatch(FluidStack::isEmpty);
    }

    public void setBlackList(boolean blackList) {
        isBlackList = blackList;
        onUpdated.accept(this);
    }

    public void setIgnoreNbt(boolean ingoreNbt) {
        this.ignoreNbt = ingoreNbt;
        onUpdated.accept(this);
    }

    @Override
    public UIElement openConfigurator(int x, int y) {
        UIElement group = new UIElement();
        setBounds(group, x, y, 18 * 3 + 25, 18 * 3);
        fluidSlots.clear();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int index = i * 3 + j;
                group.addChild(createMatchSlot(index, i * 18, j * 18));
            }
        }
        group.addChild(createToggleButton(18 * 3 + 5, 0,
                GuiTextures.BUTTON_BLACKLIST, this::isBlackList, this::setBlackList));
        group.addChild(createToggleButton(18 * 3 + 5, 20,
                GuiTextures.BUTTON_FILTER_NBT, this::isIgnoreNbt, this::setIgnoreNbt));
        return group;
    }

    private GTPhantomFluidSlotElement createMatchSlot(int index, int x, int y) {
        GTPhantomFluidSlotElement slot = new GTPhantomFluidSlotElement(
                () -> matches[index],
                fluidStack -> syncMatchSlot(index, fluidStack),
                () -> maxStackSize).enableCursorInput();
        fluidSlots.add(slot);
        setBounds(slot, x, y, 18, 18);
        return slot;
    }

    private void syncMatchSlot(int index, FluidStack fluidStack) {
        matches[index] = fluidStack;
        onUpdated.accept(this);
    }

    private GTToggleButtonElement createToggleButton(int x, int y, IGuiTexture texture,
                                                     BooleanSupplier isPressed,
                                                     Consumer<Boolean> setPressed) {
        return new GTToggleButtonElement(x, y, 20, 20, texture, isPressed, setPressed);
    }

    @Override
    public boolean test(FluidStack other) {
        return testFluidAmount(other) > 0L;
    }

    @Override
    public int testFluidAmount(FluidStack fluidStack) {
        int totalFluidAmount = getTotalConfiguredFluidAmount(fluidStack);

        if (isBlackList) {
            return (totalFluidAmount > 0) ? 0 : Integer.MAX_VALUE;
        }

        return totalFluidAmount;
    }

    public int getTotalConfiguredFluidAmount(FluidStack fluidStack) {
        long totalAmount = 0;

        for (var candidate : matches) {
            boolean matching = ignoreNbt ? FluidStack.isSameFluid(candidate, fluidStack) :
                    FluidStack.isSameFluidSameComponents(candidate, fluidStack);
            if (matching) totalAmount += Math.min(candidate.getAmount(), maxStackSize);
        }

        return (int) Math.min(totalAmount, Integer.MAX_VALUE);
    }

    public void setMaxStackSize(int maxStackSize) {
        this.maxStackSize = maxStackSize;

        for (GTPhantomFluidSlotElement slot : fluidSlots) {
            slot.refreshFromSupplier();
        }
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SimpleFluidFilter that)) return false;

        if (isBlackList != that.isBlackList || ignoreNbt != that.ignoreNbt || matches.length != that.matches.length)
            return false;
        for (int i = 0; i < matches.length; i++) {
            if (!FluidStack.matches(matches[i], that.matches[i])) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = Boolean.hashCode(isBlackList);
        result = 31 * result + Boolean.hashCode(ignoreNbt);
        for (FluidStack match : matches) {
            result = 31 * result + FluidStack.hashFluidAndComponents(match);
            result = 31 * result + match.getAmount();
        }
        return result;
    }
}
