package com.modularmc.gtpm.api.gui.fancy;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTImageElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.factory.MachineUIHolder;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.gui.texture.TextTexture;
import com.modularmc.gtpm.config.GTPMConfigHolder;

import com.lowdragmc.lowdraglib2.gui.slot.LocalSlot;
import com.lowdragmc.lowdraglib2.gui.sync.rpc.RPCEmitter;
import com.lowdragmc.lowdraglib2.gui.sync.rpc.RPCEventBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button.State;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.event.HoverTooltips;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.layout.LayoutProperties;
import com.lowdragmc.lowdraglib2.gui.ui.style.PropertyRegistry;
import com.lowdragmc.lowdraglib2.gui.ui.style.animation.Transition;
import com.lowdragmc.lowdraglib2.math.interpolate.Eases;
import com.lowdragmc.lowdraglib2.utils.animation.Animation;

import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * LDLib2 left-side Fancy configurator panel.
 */
public class ConfiguratorPanel extends UIElement {

    private static final int TAB_SIZE = 24;
    private static final int TAB_GAP = 2;
    private static final int ICON_SIZE = 16;
    private static final int EXPANDED_GAP = 2;

    private final List<Tab> tabs = new ArrayList<>();
    @Getter
    private final Player player;
    @Getter
    @Setter
    private MachineUIHolder holder;
    private int x;
    private int y;
    private int border = 4;
    private IGuiTexture texture = GuiTextures.BACKGROUND;

    @Nullable
    private Tab expanded;

    public ConfiguratorPanel(Player player, MachineUIHolder holder, int x, int y) {
        this.player = player;
        this.holder = holder;
        this.x = x;
        this.y = y;
        UITemplate.setBounds(this, x, y, TAB_SIZE, 0);
        setAllowHitTest(false);
        style(style -> style.overflowVisible(true));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendExtraAreas(List<Rect2i> extraAreas) {
        if (!isDisplayed() || !isVisible()) return;
        // The panel is only an anchor. Each tab clips its contents to its own animated frame.
        for (var tab : getChildren()) {
            if (!tab.isDisplayed() || !tab.isVisible()) continue;
            extraAreas.add(new Rect2i(Math.round(tab.getPositionX()), Math.round(tab.getPositionY()),
                    Math.round(tab.getSizeWidth()), Math.round(tab.getSizeHeight())));
        }
    }

    public void clear() {
        clearAllChildren();
        tabs.clear();
        expanded = null;
        updatePanelBounds();
    }

    public int getTabSize() {
        return TAB_SIZE;
    }

    public int getPanelContentHeight() {
        return Math.max(0, tabs.size() * (TAB_SIZE + TAB_GAP) - TAB_GAP);
    }

    public ConfiguratorPanel setBorder(int border) {
        this.border = border;
        rebuildTabs();
        return this;
    }

    public ConfiguratorPanel setTexture(IGuiTexture texture) {
        this.texture = texture;
        rebuildTabs();
        return this;
    }

    public void moveTo(int x, int y) {
        this.x = x;
        this.y = y;
        updatePanelBounds();
    }

    public void attachConfigurators(IFancyConfigurator... configurators) {
        for (IFancyConfigurator configurator : configurators) {
            Tab tab = new Tab(configurator, tabs.size());
            tabs.add(tab);
            addChild(tab);
        }
        updatePanelBounds();
    }

    public void expandTab(Tab tab) {
        expanded = tab;
        tab.expand();
        int index = 0;
        for (Tab otherTab : tabs) {
            if (otherTab != tab) {
                otherTab.collapseTo(0, index * (TAB_SIZE + TAB_GAP));
                index++;
            }
        }
    }

    public void collapseTab() {
        if (expanded == null) return;
        var ui = getModularUI();
        if (ui != null && ui.getDragHandler().getDraggingObject() == expanded) ui.getDragHandler().stopDrag();
        for (int index = 0; index < tabs.size(); index++) {
            tabs.get(index).collapseTo(0, index * (TAB_SIZE + TAB_GAP));
        }
        expanded = null;
    }

    private void rebuildTabs() {
        List<IFancyConfigurator> configurators = tabs.stream().map(tab -> tab.configurator).toList();
        clear();
        attachConfigurators(configurators.toArray(IFancyConfigurator[]::new));
    }

    private void updatePanelBounds() {
        UITemplate.setBounds(this, x, y, TAB_SIZE, getPanelContentHeight());
    }

    /**
     * A collapsed or expanded configurator tab in the LDLib2 Fancy configurator panel.
     */
    public class Tab extends UIElement {

        private final IFancyConfigurator configurator;
        private final GTButtonElement button;
        private final GTImageElement icon;

        @Nullable
        private final UIElement view;
        @Nullable
        private final RPCEmitter slotVisibility;
        private float dragX;
        private float dragY;

        private Tab(IFancyConfigurator configurator, int index) {
            this.configurator = configurator;
            UITemplate.setBounds(this, 0, index * (TAB_SIZE + TAB_GAP), TAB_SIZE, TAB_SIZE);
            UITemplate.setBackgroundTexture(this, texture);
            setOverflowVisible(false);
            addEventListener(UIEvents.MOUSE_DOWN, this::onPanelPress);
            addEventListener(UIEvents.DRAG_SOURCE_UPDATE, this::onPanelDrag);
            addEventListener(UIEvents.MOUSE_UP, event -> event.hasHandler = true);
            addEventListener(UIEvents.MOUSE_WHEEL, event -> event.hasHandler = true);

            this.button = new GTButtonElement(0, 0, TAB_SIZE, TAB_SIZE, IGuiTexture.EMPTY,
                    this::onClick) {

                @Override
                protected void setButtonState(State state) {
                    super.setButtonState(state);
                    icon.setTexture(configurator.getIcon(state));
                }
            };
            button.noText();
            button.getLayout().leftAuto().right(0);
            button.style(style -> style.zIndex(1));
            button.addEventListener(UIEvents.HOVER_TOOLTIPS, this::applyTooltip);
            button.addEventListener(UIEvents.MOUSE_WHEEL, this::onMouseWheel);
            button.addEventListener(UIEvents.MOUSE_DOWN, this::onMiddleClick);

            this.icon = new GTImageElement(TAB_SIZE - ICON_SIZE - border, border, ICON_SIZE, ICON_SIZE,
                    configurator.getIcon(State.DEFAULT));
            icon.setAllowHitTest(false);
            button.addChild(icon);
            addChild(button);

            if (configurator instanceof IFancyConfiguratorButton) {
                this.view = null;
                this.slotVisibility = null;
            } else {
                this.view = createView(configurator);
                this.view.setVisible(false);
                this.view.setActive(false);
                addChild(this.view);
                // Only permanent inventory tabs need server-side selection. Covers have a separate slot session.
                boolean hasSlots = !(this instanceof FloatingTab) && view.selfAndAllChildren().anyMatch(
                        child -> child instanceof ItemSlot item && !(item.getSlot() instanceof LocalSlot));
                this.slotVisibility = hasSlots ? addRPCEvent(RPCEventBuilder.simple(Boolean.class, view::setActive)) :
                        null;
            }
        }

        /** Whether this tab's bound slots can participate in menu actions on this side. */
        public boolean hasOpenInventory() {
            return view != null && view.isActive();
        }

        private void setViewOpen(boolean open) {
            if (view == null || view.isActive() == open) return;
            view.setVisible(open);
            view.setActive(open);
            if (slotVisibility != null && player.level().isClientSide()) slotVisibility.send(open);
        }

        @Override
        public void screenTick() {
            icon.setTexture(configurator.getIcon(button.getState()));
            super.screenTick();
        }

        @Override
        protected void onLayoutChanged() {
            super.onLayoutChanged();
            if (expanded == this && view != null) {
                // Moving a parent changes absolute slot coordinates without changing the slot's own layout.
                view.selfAndAllChildren().filter(ItemSlot.class::isInstance)
                        .map(ItemSlot.class::cast).forEach(ItemSlot::updateSlotPosition);
            }
        }

        private UIElement createView(IFancyConfigurator configurator) {
            int bodyWidth = configurator.getConfiguratorWidth();
            int bodyHeight = configurator.getConfiguratorHeight();
            int width = Math.max(TAB_SIZE, bodyWidth + border * 2);
            int height = bodyHeight + TAB_SIZE + border;
            UIElement createdView = UITemplate.setBounds(new UIElement(), 0, 0, width, height);
            UITemplate.setBackgroundTexture(createdView, texture);
            createdView.style(style -> style.overflowVisible(true));
            createdView.setAllowHitTest(false);

            UIElement configuratorBody = configurator.createConfigurator();
            UITemplate.setBounds(configuratorBody, border, TAB_SIZE, bodyWidth, bodyHeight);
            createdView.addChild(configuratorBody);
            int titleWidth = Math.max(0, bodyWidth - TAB_SIZE - 5);
            TextTexture titleText = GuiTextures.text(configurator.getTitle().getString())
                    .setType(TextTexture.TextType.LEFT_HIDE).setWidth(titleWidth);
            GTImageElement title = new GTImageElement(border + 5, border, titleWidth,
                    TAB_SIZE - border, titleText);
            title.setAllowHitTest(false);
            createdView.addChild(title);
            configuratorBody.addEventListener(UIEvents.LAYOUT_CHANGED, event -> {
                int actualWidth = Math.round(configuratorBody.getSizeWidth());
                int actualHeight = Math.round(configuratorBody.getSizeHeight());
                int viewWidth = Math.max(TAB_SIZE, actualWidth + border * 2);
                int viewHeight = actualHeight + TAB_SIZE + border;
                var bounds = UITemplate.getBounds(createdView);
                if (bounds.width() == viewWidth && bounds.height() == viewHeight) return;
                createdView.getLayout().width(viewWidth).height(viewHeight);
                int available = Math.max(0, actualWidth - TAB_SIZE - 5);
                title.getLayout().width(available);
                titleText.setWidth(available);
                if (expanded == this) setExpandedBounds(viewWidth, viewHeight);
            });
            return createdView;
        }

        private void onMouseWheel(UIEvent event) {
            if (configurator instanceof IFancyCustomMouseWheelAction mouseWheelAction &&
                    mouseWheelAction.mouseWheelMove(event)) {
                event.stopImmediatePropagation();
                event.hasHandler = true;
            }
        }

        private void onMiddleClick(UIEvent event) {
            if (event.button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE &&
                    configurator instanceof IFancyCustomMiddleClickAction middleClickAction) {
                middleClickAction.onMiddleClick(event);
                event.stopImmediatePropagation();
                event.hasHandler = true;
            }
        }

        protected void onClick(UIEvent event) {
            if (configurator instanceof IFancyConfiguratorButton configuratorButton) {
                configuratorButton.onClick(event);
                return;
            }
            if (expanded == this) {
                collapseTab();
            } else {
                expandTab(this);
            }
        }

        private void expand() {
            if (view == null) {
                return;
            }
            usePanelTransition(false);
            var bounds = UITemplate.getBounds(view);
            setExpandedBounds(bounds.width(), bounds.height());
            setViewOpen(true);
            style(style -> style.zIndex(300));
        }

        private void setExpandedBounds(int viewWidth, int viewHeight) {
            float expandedX = -viewWidth + (tabs.size() > 1 ? -EXPANDED_GAP : TAB_SIZE);
            float expandedY = 0;
            var ui = getModularUI();
            if (ui != null) {
                float panelX = ConfiguratorPanel.this.getPositionX();
                float panelY = ConfiguratorPanel.this.getPositionY();
                expandedX = Math.max(-panelX, Math.min(expandedX, ui.getScreenWidth() - panelX - viewWidth));
                expandedY = Math.max(-panelY, Math.min(0, ui.getScreenHeight() - panelY - viewHeight));
            }
            getLayout().left(expandedX).top(expandedY).width(viewWidth).height(viewHeight);
        }

        private void collapseTo(int x, int y) {
            usePanelTransition(true);
            setViewOpen(false);
            UITemplate.setBounds(this, x, y, TAB_SIZE, TAB_SIZE);
            dragX = dragY = 0;
            getLayout().marginLeft(0).marginTop(0);
            style(style -> style.zIndex(0));
        }

        private void applyTooltip(UIEvent event) {
            event.hoverTooltips = new HoverTooltips(configurator.getTooltips(), null, null, ItemStack.EMPTY);
        }

        private void usePanelTransition(boolean animateDragOffset) {
            float duration = GTPMConfigHolder.INSTANCE.client.animationTime / 1000f;
            if (duration <= 0) return;
            Animation animation = new Animation(duration, 0, Eases.QUAD_OUT);
            getStyle().set(PropertyRegistry.TRANSITION, new Transition(animateDragOffset ? Map.of(
                    LayoutProperties.LEFT, animation, LayoutProperties.TOP, animation,
                    LayoutProperties.WIDTH, animation, LayoutProperties.HEIGHT, animation,
                    LayoutProperties.MARGIN_LEFT, animation, LayoutProperties.MARGIN_TOP, animation) :
                    Map.of(
                            LayoutProperties.LEFT, animation, LayoutProperties.TOP, animation,
                            LayoutProperties.WIDTH, animation, LayoutProperties.HEIGHT, animation)));
        }

        private void onPanelPress(UIEvent event) {
            if (expanded == this && event.button == GLFW.GLFW_MOUSE_BUTTON_LEFT &&
                    (event.target == this || event.target instanceof GTLabelElement) &&
                    isMouseOver(getPositionX(), getPositionY(), getSizeWidth() - TAB_SIZE, TAB_SIZE, event.x,
                            event.y)) {
                startDrag(this, null);
            }
            event.hasHandler = true;
        }

        private void onPanelDrag(UIEvent event) {
            if (expanded != this || event.dragHandler.getDraggingObject() != this) return;
            var delta = ConfiguratorPanel.this.getLocalMouseNormal(event.deltaX, event.deltaY);
            dragX += delta.x;
            dragY += delta.y;
            // A render transform does not move LDLib's cached XEI exclusions or vanilla slot positions.
            // Keep the drag offset separate from the animated left/top of the expanding tab.
            getLayout().marginLeft(Math.round(dragX)).marginTop(Math.round(dragY));
            event.hasHandler = true;
        }
    }

    /** Temporary editor using the same anchor and drag geometry as the ordinary configurator tabs. */
    public final class FloatingTab extends Tab {

        private final Runnable close;

        public FloatingTab(IFancyConfigurator configurator, Runnable close) {
            super(configurator, 0);
            this.close = close;
            setFocusable(true);
        }

        public void open() {
            ConfiguratorPanel.this.addChild(this);
            expandTab(this);
            if (player.level().isClientSide()) {
                var ui = getModularUI();
                initScreen(ui.getScreenWidth(), ui.getScreenHeight());
                focus();
            }
        }

        @Override
        protected void onClick(UIEvent event) {
            event.hasHandler = true;
            event.stopImmediatePropagation();
            close.run();
        }

        @Override
        protected void onRemoved() {
            if (expanded == this) expanded = null;
            super.onRemoved();
        }
    }
}
