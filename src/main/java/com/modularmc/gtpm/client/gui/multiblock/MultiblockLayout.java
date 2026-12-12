package com.modularmc.gtpm.client.gui.multiblock;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.gui.widget.BlockChoiceList;
import com.modularmc.gtpm.client.gui.ClientMultiblockPreviewElement;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.math.Size;

import org.jspecify.annotations.NullMarked;

/** Logical GUI pixels shared by the recipe viewer, building terminal and structure exporter. */
@NullMarked
public record MultiblockLayout(int width, int height, boolean expanded, int sidebar) {

    public static final int WIDTH = 300;
    public static final int HEIGHT = 200;
    public static final int GAP = 4;
    public static final int ROW = 16;
    public static final int STEP = ROW + GAP;

    public static MultiblockLayout fit(Size screen, boolean expanded) {
        int width = expanded ? screen.getWidth() : Math.min(WIDTH, screen.getWidth());
        int height = expanded ? screen.getHeight() : Math.min(HEIGHT, screen.getHeight());
        return new MultiblockLayout(width, height, expanded, expanded ? Math.clamp(width / 3, 104, 144) : 104);
    }

    public int inset() {
        return expanded && width >= 320 && height >= HEIGHT ? 8 : GAP;
    }

    public int top() {
        return inset() + STEP;
    }

    public int right() {
        return width - inset();
    }

    public int sideX() {
        return right() - sidebar;
    }

    public int contentHeight() {
        return height - top() - inset();
    }

    public int previewWidth() {
        return sideX() - GAP - inset();
    }

    public void placePreview(ClientMultiblockPreviewElement preview) {
        preview.setFullscreen(expanded);
        preview.getLayout().left(inset()).top(top());
        preview.resize(previewWidth(), contentHeight());
    }

    public void placePage(UIElement main, GTLabelElement title, GTButtonElement edit, GTButtonElement fullscreen,
                          ClientMultiblockPreviewElement preview, BlockChoiceList blocks, boolean recipe) {
        UITemplate.setBounds(main, 0, 0, width, height);
        main.getStyle().backgroundTexture(expanded ? IGuiTexture.EMPTY : GuiTextures.BACKGROUND);
        // Both recipe viewers can put a native button at the top-right of the recipe.
        int end = right() - (recipe && !expanded ? STEP : 0);
        int start = end - 60 - GAP - 40;
        title.getLayout().left(inset() + 2).top(inset() + 3).width(start - inset() - 2 - GAP);
        title.textStyle(style -> style.textColor(expanded ? 0xffffffff : MultiblockWidgets.INK).textShadow(expanded));
        UITemplate.setBounds(edit, start, inset(), 60, ROW);
        UITemplate.setBounds(fullscreen, end - 40, inset(), 40, ROW);
        placePreview(preview);
        blocks.setFullscreen(expanded);
        blocks.resize(expanded ? sideX() - GAP - BlockChoiceList.WIDTH : width + GAP, top(), contentHeight());
    }
}
