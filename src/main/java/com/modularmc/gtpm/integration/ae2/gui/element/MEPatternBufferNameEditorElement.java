package com.modularmc.gtpm.integration.ae2.gui.element;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTTextFieldElement;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.integration.ae2.machine.MEPatternBufferPartMachine;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.Translation;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;

import net.minecraft.network.chat.Component;

import lombok.Getter;

/**
 * Opening-scoped Pattern Buffer name editor that keeps draft text local until explicit confirmation.
 */
@Trans(key = "gui.gtpm.rename.desc",
       source = "Rename Pattern Buffer",
       translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "重命名样板总成"))
public final class MEPatternBufferNameEditorElement extends UIElement {

    public static final int HEIGHT = 12;

    private final MEPatternBufferPartMachine machine;
    @Getter
    private final GTTextFieldElement textField;
    @Getter
    private final GTButtonElement toggleButton;
    @Getter
    private boolean editing;

    public MEPatternBufferNameEditorElement(int x, int y, int width, MEPatternBufferPartMachine machine) {
        this.machine = machine;
        UITemplate.setBounds(this, x, y, width, HEIGHT);
        setAllowHitTest(false);

        int buttonX = width - HEIGHT;
        textField = new GTTextFieldElement(0, 0, buttonX - 4, HEIGHT)
                .setAnyString()
                .setText(machine.getCustomName(), false);
        textField.setVisible(false);
        textField.setActive(false);
        addChild(textField);

        toggleButton = new GTButtonElement(buttonX, 0, HEIGHT, HEIGHT,
                editTexture(), this::toggleEditing).noText();
        toggleButton.style(style -> style.tooltips(Component.translatable("gui.gtpm.rename.desc")));
        addChild(toggleButton);
    }

    @Override
    public void screenTick() {
        if (!editing) {
            textField.setText(machine.getCustomName(), false);
        }
        super.screenTick();
    }

    private void toggleEditing(UIEvent event) {
        if (!editing) {
            if (!machine.isRemote()) {
                return;
            }
            textField.setText(machine.getCustomName(), false);
            editing = true;
            textField.setVisible(true);
            textField.setActive(true);
            toggleButton.setButtonTexture(confirmTexture());
            toggleButton.getStyle().tooltips(Component.translatable("gui.done"));
            return;
        }

        editing = false;
        textField.setVisible(false);
        textField.setActive(false);
        toggleButton.setButtonTexture(editTexture());
        toggleButton.getStyle().tooltips(Component.translatable("gui.gtpm.rename.desc"));
        if (machine.isRemote()) {
            machine.rpcToServer("setMEPatternBufferName", textField.getText());
        }
    }

    private static IGuiTexture editTexture() {
        return GuiTextures.group(GuiTextures.VANILLA_BUTTON, GuiTextures.text("\u270e"));
    }

    private static IGuiTexture confirmTexture() {
        return GuiTextures.group(GuiTextures.VANILLA_BUTTON, GuiTextures.text("\u2714"));
    }
}
