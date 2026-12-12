package com.modularmc.gtpm.api.gui.fancy;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button.State;
import com.lowdragmc.lowdraglib2.gui.ui.style.PropertyRegistry;

import net.minecraft.network.chat.Component;

import java.util.List;

/** Adapts the cover's own title and controls to the machine configurator's floating tab. */
public record DirectionalCoverPanel(UIElement content, int width, int height) implements IFancyConfigurator {

    private static final int TITLE_HEIGHT = 20;

    @Override
    public Component getTitle() {
        return Component.empty();
    }

    @Override
    public IGuiTexture getIcon(State state) {
        return GuiTextures.CLOSE_ICON;
    }

    @Override
    public List<Component> getTooltips() {
        return List.of(Component.translatable("gui.close"));
    }

    @Override
    public int getConfiguratorWidth() {
        return Math.max(120, width);
    }

    @Override
    public int getConfiguratorHeight() {
        return Math.max(80, height - TITLE_HEIGHT);
    }

    @Override
    public UIElement createConfigurator() {
        UIElement body = new UIElement();
        body.setOverflowVisible(true);
        body.setAllowHitTest(false);
        if (content.getStyleBag().computeCandidate(PropertyRegistry.BACKGROUND) == GuiTextures.BACKGROUND) {
            content.getStyle().backgroundTexture(IGuiTexture.EMPTY);
        }
        // The provider's first row occupies the tab header. Keep interactive header controls reachable.
        UITemplate.setBounds(content, -1, -TITLE_HEIGHT, width, height);
        content.setAllowHitTest(false);
        body.addChild(content);
        return body;
    }
}
