package com.modularmc.gtpm.integration.ae2.gui.element;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.element.GTTextFieldElement;
import com.modularmc.gtpm.api.machine.fancyconfigurator.ButtonConfigurator;
import com.modularmc.gtpm.integration.ae2.machine.MEPatternBufferPartMachine;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.Translation;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;

import net.minecraft.network.chat.Component;

import dev.vfyjxf.taffy.style.AlignContent;
import dev.vfyjxf.taffy.style.AlignItems;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Opening-scoped Pattern Buffer name editor that keeps draft text local until explicit confirmation.
 */
@Trans(key = "gui.gtpm.rename.desc",
       source = "Rename Pattern Buffer",
       translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "重命名样板总成"))
public final class MEPatternBufferNameEditorElement extends UIElement {

    private static final int WIDTH = 132;
    private static final int HEIGHT = 42;

    private final GTTextFieldElement textField;
    private boolean closeMenuOnEscape;

    private MEPatternBufferNameEditorElement(MEPatternBufferPartMachine machine, Component title) {
        UITemplate.setBounds(this, 0, 0, 0, 0);
        getLayout().widthPercent(100).heightPercent(100)
                .alignItems(AlignItems.CENTER).justifyContent(AlignContent.CENTER);
        getStyle().zIndex(400);
        setFocusable(true);

        var frame = new UIElement();
        frame.getLayout().width(WIDTH).height(HEIGHT);
        UITemplate.setBackgroundTexture(frame, GuiTextures.BACKGROUND);
        frame.addChild(new GTLabelElement(6, 5, WIDTH - 12, 10, title));

        textField = new GTTextFieldElement(6, 19, WIDTH - 30, 16).setAnyString();
        var confirm = new GTButtonElement(WIDTH - 22, 19, 16, 16,
                GuiTextures.group(GuiTextures.VANILLA_BUTTON, GuiTextures.BUTTON_CHECK),
                event -> submit(machine)).noText();
        confirm.getStyle().tooltips(Component.translatable("gui.done"));
        frame.addChildren(textField, confirm);
        addChild(frame);

        addEventListener(UIEvents.MOUSE_DOWN, event -> {
            if (event.target == this) close();
        });
        stopInteractionEventsPropagation();
        addEventListener(UIEvents.KEY_DOWN, event -> {
            if (event.keyCode == GLFW.GLFW_KEY_ESCAPE) {
                close();
                event.stopPropagation();
            } else if (event.keyCode == GLFW.GLFW_KEY_ENTER || event.keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                submit(machine);
                event.stopPropagation();
            }
        }, true);
    }

    /** Creates the pencil button for the current machine menu. */
    public static ButtonConfigurator createConfigurator(MEPatternBufferPartMachine machine) {
        var title = Component.translatable("gui.gtpm.rename.desc");
        var editor = new MEPatternBufferNameEditorElement(machine, title);
        return new ButtonConfigurator(GuiTextures.text("\u270e"), event -> {
            var ui = event.currentElement.getModularUI();
            if (machine.isRemote() && ui != null && editor.getParent() == null) {
                editor.textField.setText(machine.getCustomName(), false);
                editor.closeMenuOnEscape = ui.shouldCloseOnEsc();
                ui.shouldCloseOnEsc(false);
                ui.ui.getRootElement().addChild(editor);
                editor.textField.focus();
            }
        }).setTooltips(List.of(title));
    }

    private void submit(MEPatternBufferPartMachine machine) {
        machine.rpcToServer("setMEPatternBufferName", textField.getText());
        close();
    }

    private void close() {
        var ui = getModularUI();
        if (ui != null) {
            ui.shouldCloseOnEsc(closeMenuOnEscape);
        }
        textField.blur();
        blur();
        removeSelf();
    }
}
