package com.modularmc.gtpm.api.transfer.item;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import org.jetbrains.annotations.NotNull;

public abstract class ItemHandlerDelegate implements IItemHandlerModifiable {

    public IItemHandlerModifiable delegate;

    public ItemHandlerDelegate(IItemHandlerModifiable delegate) {
        this.delegate = delegate;
    }

    protected void setDelegate(IItemHandlerModifiable delegate) {
        this.delegate = delegate;
    }

    /** Returns the current target for a single inventory operation. */
    protected IItemHandlerModifiable getDelegate() {
        return delegate;
    }

    //////////////////////////////////////
    // ****** OVERRIDE THESE ******//
    //////////////////////////////////////

    @Override
    public int getSlots() {
        return getDelegate().getSlots();
    }

    @Override
    @NotNull
    public ItemStack getStackInSlot(int slot) {
        return getDelegate().getStackInSlot(slot);
    }

    @Override
    public void setStackInSlot(int slot, @NotNull ItemStack stack) {
        getDelegate().setStackInSlot(slot, stack);
    }

    @Override
    @NotNull
    public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        return getDelegate().insertItem(slot, stack, simulate);
    }

    @Override
    @NotNull
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return getDelegate().extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return getDelegate().getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return getDelegate().isItemValid(slot, stack);
    }
}
