package com.modularmc.gtpm.api.gui.factory;

import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.api.gui.fancy.FancyMachineUIWidget;
import com.modularmc.gtpm.api.gui.slot.DirectionalCoverSlot;

import com.lowdragmc.lowdraglib2.gui.factory.IContainerUIHolder;
import com.lowdragmc.lowdraglib2.gui.holder.ModularUIContainerMenu;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;

/** Machine menu with fixed slots that can be lent to a directional cover editor for one session. */
@NullMarked
public class GTMachineUIContainerMenu extends ModularUIContainerMenu {

    private static final int COVER_SLOT_COUNT = 32;
    private final @Nullable DirectionalCoverSession directionalCover;

    public GTMachineUIContainerMenu(MenuType<ModularUIContainerMenu> menuType, int containerId,
                                    Inventory inventory, IContainerUIHolder holder) {
        super(menuType, containerId, inventory, holder);
        if (getModularUI().ui.rootElement instanceof FancyMachineUIWidget shell) {
            // Reserve identical indices before the dynamic-slot protocol captures its fixed prefix.
            List<DirectionalCoverSlot> coverSlots = IntStream.range(0, COVER_SLOT_COUNT)
                    .mapToObj(index -> new DirectionalCoverSlot()).toList();
            coverSlots.forEach(this::addSlot);
            directionalCover = new DirectionalCoverSession(this, shell, coverSlots);
        } else {
            directionalCover = null;
        }
    }

    @Nullable
    DirectionalCoverSession getDirectionalCoverSession() {
        return directionalCover;
    }

    boolean openDirectionalCover(CoverBehavior cover, ServerPlayer player) {
        return directionalCover != null && directionalCover.open(cover, player);
    }

    public @Nullable CoverUIHolder getDirectionalCover() {
        return directionalCover == null ? null : directionalCover.getActiveHolder();
    }

    /** Closes the local editor and tells its server session to release the cover. */
    public boolean closeDirectionalCover() {
        return directionalCover != null && directionalCover.requestClose();
    }

    public boolean isOverDirectionalCover(double mouseX, double mouseY) {
        return directionalCover != null && directionalCover.isMouseOver(mouseX, mouseY);
    }

    void resetDirectionalCoverDrag() {
        resetQuickCraft();
    }

    @Override
    public void broadcastChanges() {
        if (directionalCover != null && inventory.player instanceof ServerPlayer player) {
            directionalCover.tickServer(player);
        }
        super.broadcastChanges();
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (directionalCover != null && player instanceof ServerPlayer serverPlayer) {
            directionalCover.validate(serverPlayer);
        }
        if (slotId >= 0 && (slotId >= slots.size() ||
                slots.get(slotId) instanceof DirectionalCoverSlot slot && !slot.isActive())) {
            resetQuickCraft();
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public boolean canDragTo(Slot slot) {
        return (!(slot instanceof DirectionalCoverSlot) || slot.isActive()) && super.canDragTo(slot);
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return (!(slot instanceof DirectionalCoverSlot) || slot.isActive()) &&
                super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    protected boolean isValidQuickMoveDestination(Slot slot, ItemStack stack, boolean fromPlayerSide) {
        if (fromPlayerSide && getDirectionalCover() != null && !(slot instanceof DirectionalCoverSlot)) return false;
        return super.isValidQuickMoveDestination(slot, stack, fromPlayerSide);
    }

    @Override
    public void removed(Player player) {
        if (directionalCover != null) directionalCover.clear();
        super.removed(player);
    }
}
