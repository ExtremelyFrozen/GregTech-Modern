package com.modularmc.gtpm.api.gui.fancy;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTImageElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.element.GTScrollerViewElement;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;

import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * LDLib2 page switcher page for the Fancy shell.
 */
@TransVariants(keyPrefix = "gtpm.gui.title_bar",
               value = {
                       @Variant(id = "page_switcher",
                                source = "Pages",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "页面")),
               })
public class PageSwitcher implements IFancyUIProvider {

    private static final int WIDTH = 176;
    private static final int HEIGHT = 166;
    private static final int BUTTON_SIZE = 25;
    private static final int ICON_SIZE = 17;
    private static final int COLUMN_WIDTH = 30;
    private static final int ROW_HEIGHT = 30;
    private static final int MAX_COLUMNS = 5;
    private static final int TEXT_COLOR = 0x404040;

    private final Consumer<IFancyUIProvider> onPageSwitched;
    private final UIElement container;
    private final GTScrollerViewElement scrollableGroup;

    private List<IFancyUIProvider> pages = List.of();
    private IFancyUIProvider currentPage;

    public PageSwitcher(Consumer<IFancyUIProvider> onPageSwitched) {
        this.onPageSwitched = onPageSwitched;
        this.container = UITemplate.setBounds(new UIElement(), 0, 0, WIDTH, HEIGHT);
        this.scrollableGroup = new GTScrollerViewElement(8, 8, WIDTH - 16, HEIGHT - 16);
        container.addChild(scrollableGroup);
    }

    public void setPageList(List<IFancyUIProvider> allPages, IFancyUIProvider currentPage) {
        this.pages = allPages;
        this.currentPage = currentPage;
        rebuildPageButtons();
    }

    @Override
    public UIElement createUIWidget(FancyMachineUIWidget shell) {
        return container;
    }

    private void rebuildPageButtons() {
        scrollableGroup.clearAllScrollViewChildren();
        var groupedPages = pages.stream().collect(Collectors.groupingBy(page -> {
            PageGroupingData groupingData = page.getPageGroupingData();
            return groupingData == null ? new PageGroupingData(null, -1) : groupingData;
        }));

        int currentY = 0;
        for (PageGroupingData group : groupedPages.keySet().stream()
                .sorted(Comparator.comparingInt(PageGroupingData::groupPositionWeight))
                .toList()) {
            if (group.groupKey() != null) {
                GTLabelElement label = new GTLabelElement(0, currentY, 150, 10, group.groupKey(), true);
                label.textStyle(style -> style
                        .textColor(TEXT_COLOR)
                        .textShadow(false)
                        .textAlignHorizontal(Horizontal.LEFT)
                        .textAlignVertical(Vertical.CENTER));
                scrollableGroup.addScrollViewChild(label);
                currentY += 12;
            }

            List<IFancyUIProvider> groupPages = groupedPages.get(group);
            for (int index = 0; index < groupPages.size(); index++) {
                IFancyUIProvider page = groupPages.get(index);
                int x = index % MAX_COLUMNS * COLUMN_WIDTH;
                int y = currentY + index / MAX_COLUMNS * ROW_HEIGHT;
                scrollableGroup.addScrollViewChild(createPageButton(page, x, y));
            }
            if (!groupPages.isEmpty()) {
                currentY += ((groupPages.size() - 1) / MAX_COLUMNS + 1) * ROW_HEIGHT;
            }
        }
    }

    @Override
    public IGuiTexture getTabIcon() {
        return GuiTextures.text("+").setDropShadow(false).setColor(0x000000);
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gtpm.gui.title_bar.page_switcher");
    }

    @Override
    public int getPageWidth() {
        return WIDTH;
    }

    @Override
    public int getPageHeight() {
        return HEIGHT;
    }

    @Override
    public boolean hasPlayerInventory() {
        return false;
    }

    private UIElement createPageButton(IFancyUIProvider page, int x, int y) {
        UIElement pageElement = UITemplate.setBounds(new UIElement(), x, y, BUTTON_SIZE, BUTTON_SIZE);
        GTButtonElement button = new GTButtonElement(0, 0, BUTTON_SIZE, BUTTON_SIZE);
        button.noText();
        if (page == currentPage) {
            button.setButtonTextures(GuiTextures.BUTTON, GuiTextures.BUTTON, GuiTextures.BUTTON);
        } else {
            button.setButtonTexture(GuiTextures.BUTTON);
        }
        button.setOnClick(event -> onPageSwitched.accept(page));
        button.style(style -> style.tooltips(page.getTitle()));
        GTImageElement icon = new GTImageElement(4, 4, ICON_SIZE, ICON_SIZE, page.getTabIcon());
        icon.setAllowHitTest(false);
        button.addChild(icon);
        pageElement.addChild(button);
        return pageElement;
    }
}
