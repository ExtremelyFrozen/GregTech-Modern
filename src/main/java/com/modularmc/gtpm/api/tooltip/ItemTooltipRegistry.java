package com.modularmc.gtpm.api.tooltip;

import net.minecraft.world.item.Item;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import org.jspecify.annotations.NullMarked;

/** Associates registered item instances with their tooltip declarations. */
@NullMarked
public final class ItemTooltipRegistry {

    private static final Reference2ObjectOpenHashMap<Item, TipSpec> TIPS = new Reference2ObjectOpenHashMap<>();

    static {
        TIPS.defaultReturnValue(TipSpec.EMPTY);
    }

    private ItemTooltipRegistry() {}

    /** Called by Registrate's item registration callbacks. */
    public static void register(Item item, TipSpec spec) {
        TIPS.merge(item, spec, (previous, next) -> TipSpec.builder().include(previous).include(next).build());
    }

    public static TipSpec get(Item item) {
        return TIPS.get(item);
    }
}
