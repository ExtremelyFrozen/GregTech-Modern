package com.modularmc.gtpm.client.tooltip;

import com.modularmc.gtpm.api.tooltip.TipMeter;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.client.util.RenderUtil;
import com.modularmc.gtpm.core.mixins.client.GuiGraphicsAccessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.joml.Matrix4f;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ClientTipLine implements ClientTooltipComponent {

    private static final int LINE_HEIGHT = 10;
    private static final int BAR_HEIGHT = 4;
    private static final int BAR_MAX_WIDTH = 114;
    private static final int LIGHT = 0xF000F0;

    private final TooltipLayout.Row row;
    private final ObjectArrayList<FormattedCharSequence> text;
    private final int indent;
    private final int width;
    private final int meterWidth;

    public ClientTipLine(TooltipLayout.Row row) {
        this.row = row;
        Font font = Minecraft.getInstance().font;
        TipRole role = row.line().role();
        indent = indent(role);
        int contentWidth = Math.max(1, row.maxWidth() - indent);
        meterWidth = Math.min(BAR_MAX_WIDTH, contentWidth);
        var component = row.line().text().copy().withStyle(
                style -> style.getColor() == null ? style.withColor(textColor(role)) : style);
        text = new ObjectArrayList<>(1);
        Language language = Language.getInstance();
        font.getSplitter().splitLines(component, contentWidth, Style.EMPTY,
                (line, wrapped) -> text.add(language.getVisualOrder(line)));
        int measured = row.line().meter() == null ? 0 : meterWidth + indent;
        for (FormattedCharSequence line : text) measured = Math.max(measured, font.width(line) + indent);
        width = measured;
    }

    static int indent(TipRole role) {
        return switch (role) {
            case FEATURE, REQUIREMENT, BONUS, PENALTY, WARNING, SUPPORTED, UNSUPPORTED, DETAIL, KEY, LEFT_CLICK, RIGHT_CLICK, MIDDLE_CLICK, EXPAND -> 10;
            default -> 0;
        };
    }

    private static int textColor(TipRole role) {
        return switch (role) {
            case HEADING -> 0xE2C79B;
            case BONUS -> 0xA1E39C;
            case PENALTY, WARNING -> 0xFFAA91;
            case DETAIL, LORE, EXPAND -> 0xAAAAAA;
            case SUMMARY, STAT, SUPPORTED, UNSUPPORTED -> 0xE2ECF1;
            default -> 0xFFFFFF;
        };
    }

    @Override
    public int getHeight() {
        return row.topPadding() + text.size() * LINE_HEIGHT + (row.line().meter() == null ? 0 : BAR_HEIGHT + 2);
    }

    @Override
    public int getWidth(Font font) {
        return width;
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffer) {
        int top = y + row.topPadding();
        for (FormattedCharSequence line : text) {
            font.drawInBatch(line, x + indent, top, 0xFFFFFFFF, true, matrix, buffer,
                    Font.DisplayMode.NORMAL, 0, LIGHT);
            top += LINE_HEIGHT;
        }
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        Marker marker = marker(row.line().role());
        TipMeter meter = row.line().meter();
        if (marker == Marker.NONE && meter == null) return;

        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        int top = y + row.topPadding();
        if (marker != Marker.NONE) {
            drawMarker(graphics, buffer, x + 1, top + 1, marker,
                    0xFF000000 | markerColor(row.line().role()));
        }
        if (meter != null) {
            drawMeter(graphics, buffer, x + indent, top + text.size() * LINE_HEIGHT, meterWidth, meter);
        }
        ((GuiGraphicsAccessor) graphics).callFlushIfUnmanaged();
    }

    private static void drawMarker(GuiGraphics graphics, VertexConsumer buffer, int x, int y, Marker marker,
                                   int color) {
        for (int row = 0; row < marker.rows.length; row++) {
            int bits = marker.rows[row];
            for (int column = 0; column < 5; column++) {
                if ((bits & (16 >> column)) != 0) {
                    RenderUtil.fillHorizontalGradient(graphics, buffer, x + column, y + row, x + column + 1,
                            y + row + 1, 0, color, color);
                }
            }
        }
    }

    private static void drawMeter(GuiGraphics graphics, VertexConsumer buffer, int x, int y, int width,
                                  TipMeter meter) {
        RenderUtil.fillHorizontalGradient(graphics, buffer, x, y, x + width, y + BAR_HEIGHT, 0,
                0xFF211C29, 0xFF2C2C39);
        int innerWidth = width - 2;
        if (innerWidth <= 0) return;
        double total = 0.0;
        int offset = 0;
        for (int i = 0; i < meter.size() && offset < innerWidth; i++) {
            total = Math.clamp(total + Math.max(0.0, meter.fraction(i)), 0.0, 1.0);
            int end = (int) Math.round(total * innerWidth);
            if (end > offset) {
                RenderUtil.fillHorizontalGradient(graphics, buffer, x + 1 + offset, y + 1, x + 1 + end,
                        y + BAR_HEIGHT - 1, 0, meter.start(i), meter.end(i));
                offset = end;
            }
        }
    }

    private static int markerColor(TipRole role) {
        return switch (role) {
            case REQUIREMENT -> 0xE6BE81;
            case SUPPORTED -> 0xA1E39C;
            case UNSUPPORTED -> 0xFFAA91;
            case EXPAND, DETAIL -> 0xAAAAAA;
            case KEY, LEFT_CLICK, RIGHT_CLICK, MIDDLE_CLICK -> 0x8CDCE4;
            case FEATURE -> 0x91ACCE;
            default -> textColor(role);
        };
    }

    private static Marker marker(TipRole role) {
        return switch (role) {
            case FEATURE -> Marker.DOT;
            case REQUIREMENT -> Marker.ARROW;
            case BONUS -> Marker.PLUS;
            case PENALTY -> Marker.MINUS;
            case WARNING -> Marker.EXCLAMATION;
            case SUPPORTED -> Marker.CHECK;
            case UNSUPPORTED -> Marker.CROSS;
            case KEY, EXPAND -> Marker.KEY;
            case LEFT_CLICK -> Marker.LEFT;
            case RIGHT_CLICK -> Marker.RIGHT;
            case MIDDLE_CLICK -> Marker.MIDDLE;
            default -> Marker.NONE;
        };
    }

    private enum Marker {

        NONE(),
        DOT(0, 0, 0b01100, 0b01100),
        ARROW(0b01000, 0b00100, 0b00010, 0b00100, 0b01000),
        PLUS(0b00100, 0b00100, 0b11111, 0b00100, 0b00100),
        MINUS(0, 0, 0b11111),
        EXCLAMATION(0b00100, 0b00100, 0b00100, 0, 0b00100),
        CHECK(0, 0b00001, 0b10010, 0b01100),
        CROSS(0b10001, 0b01010, 0b00100, 0b01010, 0b10001),
        KEY(0b11111, 0b10001, 0b10001, 0b10101, 0b11111),
        LEFT(0b01110, 0b11101, 0b11111, 0b10001, 0b01110),
        RIGHT(0b01110, 0b10111, 0b11111, 0b10001, 0b01110),
        MIDDLE(0b01110, 0b10101, 0b10101, 0b10001, 0b01110);

        private final int[] rows;

        Marker(int... rows) {
            this.rows = rows;
        }
    }
}
