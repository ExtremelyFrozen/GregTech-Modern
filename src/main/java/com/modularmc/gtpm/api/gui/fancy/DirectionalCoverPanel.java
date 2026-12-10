package com.modularmc.gtpm.api.gui.fancy;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTImageElement;
import com.modularmc.gtpm.api.gui.texture.TextTexture;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;

import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import org.lwjgl.glfw.GLFW;

/** Movable cover editor displayed over the existing machine page. */
public final class DirectionalCoverPanel extends UIElement {

    private static final int HEADER_HEIGHT = 16;

    private final int width;
    private final int height;
    private float x;
    private float y = -HEADER_HEIGHT;

    public DirectionalCoverPanel(UIElement content, int width, int contentHeight, Component title, Runnable close) {
        this.width = width;
        this.height = contentHeight + HEADER_HEIGHT;
        UITemplate.setBounds(this, 0, -HEADER_HEIGHT, width, height);
        style(style -> style.zIndex(300).overflowVisible(true));
        setFocusable(true);
        UITemplate.setBounds(content, 0, HEADER_HEIGHT, width, contentHeight);
        addChild(content);

        int titleWidth = width - HEADER_HEIGHT;
        var header = new GTImageElement(0, 0, width, HEADER_HEIGHT, GuiTextures.TITLE_BAR_BACKGROUND);
        var label = new GTImageElement(4, 0, titleWidth - 8, HEADER_HEIGHT,
                GuiTextures.text(title.getString()).setColor(0xff404040).setDropShadow(false)
                        .setType(TextTexture.TextType.LEFT_HIDE).setWidth(titleWidth - 8));
        label.setAllowHitTest(false);
        header.addChild(label);
        header.addEventListener(UIEvents.MOUSE_DOWN, event -> {
            if (event.target == header && event.button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                header.startDrag(this, null);
                event.hasHandler = true;
            }
        });
        header.addEventListener(UIEvents.DRAG_SOURCE_UPDATE, this::drag);

        GTButtonElement closeButton = new GTButtonElement(titleWidth, 0, HEADER_HEIGHT, HEADER_HEIGHT,
                GuiTextures.CLOSE_ICON, event -> close.run());
        closeButton.noText();
        header.addChild(closeButton);
        addChild(header);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initScreen(int width, int height) {
        super.initScreen(width, height);
        var ui = getModularUI();
        if (ui != null) positionPanel(width, height);
    }

    @OnlyIn(Dist.CLIENT)
    public void show() {
        var ui = getModularUI();
        x = (ui.getWidth() - width) * 0.5f;
        initScreen(ui.getScreenWidth(), ui.getScreenHeight());
        ui.requestFocus(this);
    }

    private void drag(UIEvent event) {
        var ui = getModularUI();
        if (ui == null || event.dragHandler.getDraggingObject() != this) return;
        var delta = getLocalMouseNormal(event.deltaX, event.deltaY);
        x += delta.x;
        y += delta.y;
        positionPanel(ui.getScreenWidth(), ui.getScreenHeight());
        event.hasHandler = true;
    }

    private void positionPanel(int screenWidth, int screenHeight) {
        var ui = getModularUI();
        float left = (screenWidth - ui.getWidth()) * 0.5f;
        float top = (screenHeight - ui.getHeight()) * 0.5f;
        x = Math.clamp(x, -left, Math.max(0, screenWidth - width) - left);
        y = Math.clamp(y, -top, Math.max(0, screenHeight - Math.min(height, 32)) - top);
        getLayout().left(x).top(y);
    }
}
