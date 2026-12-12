package com.modularmc.gtpm.api.gui.slot;

import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/** A stable vanilla menu index that forwards to a mounted cover widget's slot on the game thread. */
@NullMarked
public final class DirectionalCoverSlot extends Slot {

    private static final SimpleContainer EMPTY_CONTAINER = new SimpleContainer(0);
    private @Nullable ItemSlot element;
    private @Nullable Slot delegate;

    public DirectionalCoverSlot() {
        super(EMPTY_CONTAINER, 0, 0, 0);
    }

    public void mount(ItemSlot element) {
        this.element = element;
        delegate = element.getSlot();
        element.bind(this);
    }

    public boolean unmount() {
        if (delegate == null) return false;
        element = null;
        delegate = null;
        return true;
    }

    @Override
    public boolean isActive() {
        return element != null && element.isActiveInHierarchy() && delegate != null && delegate.isActive();
    }

    @Override
    public ItemStack getItem() {
        return delegate == null ? ItemStack.EMPTY : delegate.getItem();
    }

    @Override
    public void set(ItemStack stack) {
        if (delegate != null) delegate.set(stack);
    }

    @Override
    public void setByPlayer(ItemStack stack, ItemStack previous) {
        if (delegate != null) delegate.setByPlayer(stack, previous);
    }

    @Override
    public void setChanged() {
        if (delegate != null) delegate.setChanged();
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return isActive() && delegate != null && delegate.mayPlace(stack);
    }

    @Override
    public boolean mayPickup(Player player) {
        return isActive() && delegate != null && delegate.mayPickup(player);
    }

    @Override
    public ItemStack remove(int amount) {
        return delegate == null ? ItemStack.EMPTY : delegate.remove(amount);
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        if (delegate != null) delegate.onTake(player, stack);
    }

    @Override
    public int getMaxStackSize() {
        return delegate == null ? 0 : delegate.getMaxStackSize();
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return delegate == null ? 0 : delegate.getMaxStackSize(stack);
    }

    @Override
    public ItemStack safeInsert(ItemStack stack, int amount) {
        return isActive() && delegate != null ? delegate.safeInsert(stack, amount) : stack;
    }

    @Override
    public boolean allowModification(Player player) {
        return isActive() && delegate != null && delegate.allowModification(player);
    }

    @Override
    public boolean isSameInventory(Slot other) {
        Slot otherDelegate = other instanceof DirectionalCoverSlot coverSlot ? coverSlot.delegate : other;
        return delegate != null && otherDelegate != null && delegate.isSameInventory(otherDelegate);
    }
}
