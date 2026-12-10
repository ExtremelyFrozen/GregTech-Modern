package com.modularmc.gtpm.api.gui.element;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.gui.texture.TextTexture;

import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextElement.TextStyle;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEventListener;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import com.lowdragmc.lowdraglib2.gui.ui.style.LayoutStyle;
import com.lowdragmc.lowdraglib2.gui.util.UISoundUtils;
import com.lowdragmc.lowdraglib2.registry.annotation.LDLRegister;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.LongSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * LDLib2 button facade for GTM pixel-positioned textured buttons.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@LDLRegister(name = GTPM.MOD_ID + "-button", group = GTPM.MOD_ID, registry = "ldlib2:ui_element")
public class GTButtonElement extends Button {

    @Nullable
    private UIEventListener clickHandler;

    public GTButtonElement() {}

    public GTButtonElement(int x, int y, int width, int height) {
        UITemplate.setBounds(this, x, y, width, height);
    }

    public GTButtonElement(int x, int y, int width, int height, IGuiTexture texture,
                           Consumer<UIEvent> clickHandler) {
        setButtonTexture(texture);
        setOnClick(clickHandler::accept);
        UITemplate.setBounds(this, x, y, width, height);
    }

    public GTButtonElement setButtonTexture(IGuiTexture texture) {
        buttonStyle(style -> style
                .baseTexture(texture)
                .hoverTexture(texture)
                .pressedTexture(texture));
        return this;
    }

    static GTButtonElement numericStep(int x, int width, int height, String sign, LongSupplier step,
                                       Consumer<UIEvent> onClick) {
        GTButtonElement button = new GTButtonElement(x, 0, width, height, GuiTextures.VANILLA_BUTTON, onClick) {

            private final TextTexture label = GuiTextures.text("").setColor(0x404040).setDropShadow(false);
            private long displayedStep;

            @Override
            @OnlyIn(Dist.CLIENT)
            public void drawBackgroundAdditional(GUIContext context) {
                super.drawBackgroundAdditional(context);
                long currentStep = step.getAsLong();
                if (displayedStep != currentStep) {
                    displayedStep = currentStep;
                    String text = sign + currentStep;
                    float available = width - 4;
                    label.updateText(text)
                            .scale(available / Math.max(available, Minecraft.getInstance().font.width(text)));
                }
                context.drawTexture(label, getPositionX(), getPositionY(), getSizeWidth(), getSizeHeight());
            }
        };
        button.noText();
        button.style(style -> style.tooltips(Component.translatable("gui.widget.incrementButton.default_tooltip")));
        return button;
    }

    public GTButtonElement setButtonTextures(IGuiTexture baseTexture, IGuiTexture hoverTexture,
                                             IGuiTexture pressedTexture) {
        buttonStyle(style -> style
                .baseTexture(baseTexture)
                .hoverTexture(hoverTexture)
                .pressedTexture(pressedTexture));
        return this;
    }

    @Override
    public GTButtonElement setOnClick(@Nullable UIEventListener clickHandler) {
        this.clickHandler = clickHandler;
        return this;
    }

    @Override
    protected void onMouseDown(UIEvent event) {
        if (event.button != 0 || !isActive()) {
            return;
        }
        GTPM.runOnClient(
                () -> UISoundUtils::playButtonClickSound);
        if (clickHandler != null) {
            clickHandler.handleEvent(event);
        }
        setButtonState(State.PRESSED);
    }

    @Override
    public GTButtonElement setText(Component text) {
        super.setText(text);
        return this;
    }

    @Override
    public GTButtonElement setText(String text) {
        super.setText(text);
        return this;
    }

    @Override
    public GTButtonElement setText(String text, boolean translate) {
        super.setText(text, translate);
        return this;
    }

    @Override
    public GTButtonElement textStyle(Consumer<TextStyle> style) {
        super.textStyle(style);
        return this;
    }

    @Override
    public GTButtonElement buttonStyle(Consumer<ButtonStyle> style) {
        super.buttonStyle(style);
        return this;
    }

    @Override
    public GTButtonElement noText() {
        super.noText();
        return this;
    }

    @Override
    public GTButtonElement enableText() {
        super.enableText();
        return this;
    }

    @Override
    public GTButtonElement layout(Consumer<LayoutStyle> layout) {
        super.layout(layout);
        return this;
    }
}
