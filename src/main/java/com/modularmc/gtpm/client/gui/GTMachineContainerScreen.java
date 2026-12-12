package com.modularmc.gtpm.client.gui;

import com.modularmc.gtpm.api.gui.factory.GTMachineUIContainerMenu;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIContainerScreen;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import org.lwjgl.glfw.GLFW;

/** Keeps vanilla container input aligned with floating editors on a GT machine screen. */
public final class GTMachineContainerScreen extends ModularUIContainerScreen {

    private final GTMachineUIContainerMenu machineMenu;

    public GTMachineContainerScreen(GTMachineUIContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        machineMenu = menu;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return keyCode == GLFW.GLFW_KEY_ESCAPE && machineMenu.closeDirectionalCover() ||
                super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton) &&
                machineMenu.getModularUI().hitTestAtScreen((float) mouseX, (float) mouseY) == null;
    }

    /** Clears any vanilla click or distribution preview that referred to the editor's previous slots. */
    public void clearCoverSlotInteraction() {
        isQuickCrafting = false;
        quickCraftSlots.clear();
        hoveredSlot = null;
    }
}
