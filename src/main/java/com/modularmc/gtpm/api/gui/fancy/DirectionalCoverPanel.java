package com.modularmc.gtpm.api.gui.fancy;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTImageElement;
import com.modularmc.gtpm.api.gui.texture.TextTexture;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIContainerMenu;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.layout.LayoutProperties;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import org.lwjgl.glfw.GLFW;

/** Movable frame for the directional cover menu and its return action. */
public final class DirectionalCoverPanel extends UIElement {

    private static final int HEADER_HEIGHT = 16;

    private final UIElement panel;
    private final int width;
    private final int height;
    private float x;
    private float y;
    private int screenWidth;
    private int screenHeight;

    private DirectionalCoverPanel(UIElement content, int width, int contentHeight, Component title, Runnable back) {
        this.width = width;
        this.height = contentHeight + HEADER_HEIGHT;
        panel = UITemplate.setBounds(new UIElement(), 0, 0, width, height);
        UITemplate.setBounds(content, 0, HEADER_HEIGHT, width, contentHeight);
        panel.addChild(content);

        int titleWidth = width - HEADER_HEIGHT;
        var header = new GTImageElement(0, 0, width, HEADER_HEIGHT, GuiTextures.TITLE_BAR_BACKGROUND);
        var label = new GTImageElement(4, 0, titleWidth - 8, HEADER_HEIGHT,
                GuiTextures.text(title.getString()).setColor(0xff404040).setDropShadow(false)
                        .setType(TextTexture.TextType.LEFT_HIDE).setWidth(titleWidth - 8));
        label.setAllowHitTest(false);
        header.addChild(label);
        header.addEventListener(UIEvents.MOUSE_DOWN, event -> {
            if (event.target == header && event.button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                header.startDrag(panel, null);
                event.hasHandler = true;
            }
        });
        header.addEventListener(UIEvents.DRAG_SOURCE_UPDATE, this::drag);

        GTButtonElement close = new GTButtonElement(titleWidth, 0, HEADER_HEIGHT, HEADER_HEIGHT,
                GuiTextures.CLOSE_ICON, event -> back.run());
        close.noText();
        header.addChild(close);
        panel.addChild(header);
        addChild(panel);

        addEventListener(UIEvents.KEY_DOWN, event -> {
            if (event.keyCode == GLFW.GLFW_KEY_ESCAPE) {
                back.run();
                event.stopPropagation();
                event.hasHandler = true;
            }
        });
    }

    /** Frames fixed-size providers. Responsive providers use their own screen layout. */
    public static UI wrap(UI ui, Component title, Runnable back) {
        var properties = ui.rootElement.getStyleBag();
        var width = properties.computeCandidate(LayoutProperties.WIDTH);
        var height = properties.computeCandidate(LayoutProperties.HEIGHT);
        if (ui.dynamicSize != null || width == null || !width.isLength() || width.getValue() < 32 ||
                height == null || !height.isLength())
            return ui;
        return UI.of(new DirectionalCoverPanel(ui.rootElement, Math.round(width.getValue()),
                Math.round(height.getValue()), title, back), ui.stylesheets, size -> size);
    }

    /** Selects the original direction in the server-reopened machine menu. */
    @OnlyIn(Dist.CLIENT)
    public static void restorePage(int containerId, BlockPos pos, Direction side) {
        var player = Minecraft.getInstance().player;
        if (player != null && player.containerMenu instanceof ModularUIContainerMenu menu &&
                menu.containerId == containerId &&
                menu.getModularUI().ui.rootElement instanceof FancyMachineUIWidget shell) {
            shell.restoreDirectionalPage(pos, side);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initScreen(int width, int height) {
        if (screenWidth == 0 || screenHeight == 0) {
            x = (width - this.width) * 0.5f;
            y = (height - this.height) * 0.5f;
        } else {
            x += (width - screenWidth) * 0.5f;
            y += (height - screenHeight) * 0.5f;
        }
        screenWidth = width;
        screenHeight = height;
        positionPanel();
        super.initScreen(width, height);
        var ui = getModularUI();
        if (ui != null && ui.getFocusedElement() == null) ui.requestFocus(this);
    }

    private void drag(UIEvent event) {
        if (event.dragHandler.getDraggingObject() != panel) return;
        var delta = getLocalMouseNormal(event.deltaX, event.deltaY);
        x += delta.x;
        y += delta.y;
        positionPanel();
        event.hasHandler = true;
    }

    private void positionPanel() {
        x = Math.clamp(x, 0, Math.max(0, screenWidth - width));
        y = Math.clamp(y, 0, Math.max(0, screenHeight - height));
        panel.getLayout().left(x).top(y);
    }
}
