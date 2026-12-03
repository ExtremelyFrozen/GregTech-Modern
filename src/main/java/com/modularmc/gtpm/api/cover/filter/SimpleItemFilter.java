package com.modularmc.gtpm.api.cover.filter;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.element.GTPhantomItemSlotElement;
import com.modularmc.gtpm.api.gui.element.GTToggleButtonElement;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.item.datacomponents.LargeItemContent;
import com.modularmc.gtpm.api.sync_system.FieldCodecs;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.managed.ISyncAnnotated;
import com.modularmc.gtpm.common.data.GTDataComponents;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import static com.modularmc.gtpm.api.gui.UITemplate.setBounds;

public class SimpleItemFilter implements ItemFilter, ISyncAnnotated {

    public static final Codec<SimpleItemFilter> CODEC = FieldCodecs.createCodec(SimpleItemFilter::new);

    static {
        FieldCodecs.register(SimpleItemFilter.class, CODEC);
    }

    @Getter
    @SaveField
    protected boolean isBlackList;
    @Getter
    @SaveField
    protected boolean ignoreNbt;
    @SaveField
    private LargeItemContent[] storedMatches = new LargeItemContent[9];

    protected Consumer<SimpleItemFilter> itemWriter = filter -> {};
    protected Consumer<SimpleItemFilter> onUpdated = filter -> itemWriter.accept(filter);

    @Getter
    protected int maxStackSize = 1;

    private final List<GTPhantomItemSlotElement> matchSlots = new ArrayList<>();

    protected SimpleItemFilter() {
        Arrays.fill(storedMatches, LargeItemContent.EMPTY);
    }

    public SimpleItemFilter(boolean isBlackList, boolean ignoreNbt, List<ItemStack> matches) {
        this.isBlackList = isBlackList;
        this.ignoreNbt = ignoreNbt;
        Arrays.setAll(storedMatches, i -> i < matches.size() ? storeMatch(matches.get(i)) : LargeItemContent.EMPTY);
    }

    public static SimpleItemFilter loadFilter(ItemStack itemStack) {
        var saved = itemStack.get(GTDataComponents.SIMPLE_ITEM_FILTER);
        var handler = saved == null ? new SimpleItemFilter() : saved.copyConfiguration();
        handler.itemWriter = filter -> itemStack.set(GTDataComponents.SIMPLE_ITEM_FILTER, filter.copyConfiguration());
        return handler;
    }

    private SimpleItemFilter copyConfiguration() {
        return new SimpleItemFilter(isBlackList, ignoreNbt, Arrays.asList(getMatches()));
    }

    /** Returns a copy of the configured matches, including their saved quantities. */
    public ItemStack[] getMatches() {
        var matches = new ItemStack[9];
        Arrays.setAll(matches, this::matchStack);
        return matches;
    }

    private ItemStack matchStack(int index) {
        if (index >= storedMatches.length) return ItemStack.EMPTY;
        var match = storedMatches[index];
        return match.stored().copyWithCount((int) Math.min(match.amount(), Integer.MAX_VALUE));
    }

    private static LargeItemContent storeMatch(ItemStack stack) {
        return stack.isEmpty() ? LargeItemContent.EMPTY :
                new LargeItemContent(stack.copyWithCount(1), stack.getCount());
    }

    /** Applies settings from the editor using this filter's current per-slot limit. */
    public void applyConfiguration(SimpleItemFilter configuration) {
        isBlackList = configuration.isBlackList;
        ignoreNbt = configuration.ignoreNbt;
        for (int i = 0; i < storedMatches.length; i++) {
            var stack = configuration.matchStack(i);
            if (!ItemStack.matches(matchStack(i), stack)) {
                storedMatches[i] = storeMatch(stack.copyWithCount(Math.min(stack.getCount(), maxStackSize)));
            }
        }
        onUpdated.accept(this);
    }

    @Override
    public void setOnUpdated(Consumer<ItemFilter> onUpdated) {
        this.onUpdated = filter -> {
            this.itemWriter.accept(filter);
            onUpdated.accept(filter);
        };
    }

    @Override
    public boolean isBlank() {
        return !isBlackList && !ignoreNbt && Arrays.stream(storedMatches).allMatch(match -> match.amount() == 0);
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
        matchSlots.clear();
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

    private GTPhantomItemSlotElement createMatchSlot(int index, int x, int y) {
        GTPhantomItemSlotElement slot = new GTPhantomItemSlotElement(
                () -> matchStack(index),
                stack -> syncMatchSlot(index, stack),
                () -> maxStackSize).enableCursorInput();
        matchSlots.add(slot);
        setBounds(slot, x, y, 18, 18);
        return slot;
    }

    private void syncMatchSlot(int index, ItemStack stack) {
        storedMatches[index] = storeMatch(stack);
        onUpdated.accept(this);
    }

    private GTToggleButtonElement createToggleButton(int x, int y, IGuiTexture texture,
                                                     BooleanSupplier isPressed,
                                                     Consumer<Boolean> setPressed) {
        return new GTToggleButtonElement(x, y, 20, 20, texture, isPressed, setPressed);
    }

    @Override
    public boolean test(ItemStack itemStack) {
        return testItemCount(itemStack) > 0;
    }

    @Override
    public int testItemCount(ItemStack itemStack) {
        int totalItemCount = getTotalConfiguredItemCount(itemStack);

        if (isBlackList) {
            return (totalItemCount > 0) ? 0 : Integer.MAX_VALUE;
        }

        return totalItemCount;
    }

    public int getTotalConfiguredItemCount(ItemStack itemStack) {
        long totalCount = 0;
        for (var candidate : storedMatches) {
            boolean matching = ignoreNbt ? ItemStack.isSameItem(candidate.stored(), itemStack) :
                    ItemStack.isSameItemSameComponents(candidate.stored(), itemStack);
            if (matching) totalCount += Math.min(candidate.amount(), maxStackSize);
        }
        return (int) Math.min(totalCount, Integer.MAX_VALUE);
    }

    public void setMaxStackSize(int maxStackSize) {
        this.maxStackSize = maxStackSize;

        for (GTPhantomItemSlotElement slot : matchSlots) {
            slot.refreshFromSupplier();
        }
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SimpleItemFilter that)) return false;

        return isBlackList == that.isBlackList && ignoreNbt == that.ignoreNbt &&
                Arrays.equals(storedMatches, that.storedMatches);
    }

    @Override
    public int hashCode() {
        int result = Boolean.hashCode(isBlackList);
        result = 31 * result + Boolean.hashCode(ignoreNbt);
        return 31 * result + Arrays.hashCode(storedMatches);
    }
}
