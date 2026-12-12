package com.modularmc.gtpm.client.gui.multiblock;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.element.GTTextFieldElement;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.machine.multiblock.MultiblockControllerMachine;

import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.TextWrap;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;

import net.minecraft.network.chat.Component;

import org.jspecify.annotations.NullMarked;

import static com.modularmc.gtpm.client.gui.multiblock.MultiblockLayout.ROW;

/** Shared typography and hit targets for multiblock screens. */
@NullMarked
public final class MultiblockWidgets {

    public static final int INK = 0xff32383e;
    public static final int ACCENT = 0xff075c72;
    public static final int SUCCESS = 0xff14632b;
    public static final int DANGER = 0xff982520;

    private MultiblockWidgets() {}

    public static GTButtonElement button(int x, int y, int width, Component text) {
        var button = new GTButtonElement(x, y, width, ROW);
        var base = GuiTextures.VANILLA_BUTTON;
        button.setButtonTextures(base, GuiTextures.group(base, GuiTextures.colorRect(0x3825bbdc)),
                GuiTextures.group(base, GuiTextures.colorRect(0x40004455))).setText(text);
        button.getLayout().paddingAll(0);
        button.text.getLayout().widthPercent(100).heightPercent(100).marginAll(0).minWidth(0);
        button.textStyle(style -> style.adaptiveWidth(false).adaptiveHeight(false).fontSize(8)
                .textAlignHorizontal(Horizontal.CENTER).textAlignVertical(Vertical.CENTER)
                .textColor(INK).textShadow(false).textWrap(TextWrap.HIDE));
        button.getStyle().tooltips(text);
        return button;
    }

    public static GTButtonElement action(int x, int y, int width, Component text, Runnable action) {
        return button(x, y, width, text).setOnClick(event -> {
            event.stopPropagation();
            action.run();
        });
    }

    public static void selected(GTButtonElement button, boolean selected) {
        var base = GuiTextures.VANILLA_BUTTON;
        var active = GuiTextures.group(base, GuiTextures.colorRect(0x5025bbdc));
        button.setButtonTextures(selected ? active : base, GuiTextures.group(base, GuiTextures.colorRect(0x6825bbdc)),
                GuiTextures.group(base, GuiTextures.colorRect(0x40004455)));
        button.textStyle(style -> style.textColor(selected ? ACCENT : INK));
    }

    public static GTLabelElement label(int x, int y, int width, Component text) {
        var label = new GTLabelElement(x, y, width, 10, text);
        label.textStyle(style -> style.adaptiveWidth(false).adaptiveHeight(false).fontSize(9)
                .textAlignHorizontal(Horizontal.LEFT).textAlignVertical(Vertical.CENTER)
                .textColor(INK).textShadow(false).textWrap(TextWrap.HIDE));
        label.getStyle().tooltips(text);
        return label;
    }

    public static void styleInput(GTTextFieldElement input) {
        input.textFieldStyle(style -> style.fontSize(8).textColor(INK).textShadow(false)
                .focusOverlay(IGuiTexture.EMPTY));
        input.getStyle().backgroundTexture(GuiTextures.BACKGROUND_INVERSE);
    }

    public static Component text(String key, Object... arguments) {
        return Component.translatable("gtpm.multiblock.configuration." + key, arguments);
    }

    public static Component displayName(String name) {
        return name.equals(MultiblockControllerMachine.DEFAULT_STRUCTURE) ? text("main") : Component.translatable(name);
    }
}
