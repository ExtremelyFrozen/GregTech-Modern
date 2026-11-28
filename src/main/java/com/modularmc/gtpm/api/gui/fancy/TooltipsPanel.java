package com.modularmc.gtpm.api.gui.fancy;

import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTImageElement;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.HoverTooltips;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;

import net.minecraft.world.item.ItemStack;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

/**
 * LDLib2 right-side tooltip indicator panel for Fancy pages.
 */
public class TooltipsPanel extends UIElement {

    private static final int ICON_SIZE = 20;
    private static final int ICON_GAP = 2;

    private final ObjectArrayList<IFancyTooltip> tooltips = new ObjectArrayList<>();
    private int x;
    private int y;

    public TooltipsPanel(int x, int y) {
        this.x = x;
        this.y = y;
        UITemplate.setBounds(this, x, y, ICON_SIZE, 0);
    }

    public void clear() {
        tooltips.clear();
        refreshTooltips();
    }

    public void attachTooltips(IFancyTooltip... tooltips) {
        this.tooltips.addElements(this.tooltips.size(), tooltips);
        refreshTooltips();
    }

    public void moveTo(int x, int y) {
        this.x = x;
        this.y = y;
        refreshTooltips();
    }

    @Override
    public void screenTick() {
        refreshTooltips();
        super.screenTick();
    }

    private void refreshTooltips() {
        clearAllChildren();
        int offsetY = 0;
        for (IFancyTooltip tooltip : tooltips) {
            if (tooltip.showFancyTooltip()) {
                GTImageElement icon = new GTImageElement(0, offsetY, ICON_SIZE, ICON_SIZE,
                        tooltip.getFancyTooltipIcon());
                icon.addEventListener(UIEvents.HOVER_TOOLTIPS, event -> applyTooltip(event, tooltip));
                addChild(icon);
                offsetY += ICON_SIZE + ICON_GAP;
            }
        }
        if (offsetY > 0) {
            offsetY -= ICON_GAP;
        }
        UITemplate.setBounds(this, x, y, ICON_SIZE, offsetY);
    }

    private static void applyTooltip(UIEvent event, IFancyTooltip tooltip) {
        event.hoverTooltips = new HoverTooltips(tooltip.getFancyTooltip(), tooltip.getFancyComponent(), null,
                ItemStack.EMPTY);
    }
}
