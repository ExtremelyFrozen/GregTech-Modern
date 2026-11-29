package com.modularmc.gtpm.api.tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Exposes ordinary component contents to text renderers and role information to the tooltip renderer. */
@NullMarked
public record TipLine(Component text, TipRole role, @Nullable TipMeter meter, TipSlot slot) implements Component {

    public TipLine(Component text, TipRole role, @Nullable TipMeter meter) {
        this(text, role, meter, role.slot());
    }

    public TipLine(Component text, TipRole role) {
        this(text, role, null);
    }

    @Override
    public Style getStyle() {
        return text.getStyle();
    }

    @Override
    public ComponentContents getContents() {
        return text.getContents();
    }

    @Override
    public List<Component> getSiblings() {
        return text.getSiblings();
    }

    @Override
    public FormattedCharSequence getVisualOrderText() {
        return text.getVisualOrderText();
    }
}
