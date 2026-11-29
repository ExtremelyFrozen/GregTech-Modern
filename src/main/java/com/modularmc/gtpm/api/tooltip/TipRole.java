package com.modularmc.gtpm.api.tooltip;

/** Selects the presentation of a line in a tooltip. */
public enum TipRole {

    PLAIN(TipSlot.FEATURES),
    SUMMARY(TipSlot.SUMMARY),
    HEADING(TipSlot.FEATURES),
    STAT(TipSlot.STATS),
    FEATURE(TipSlot.FEATURES),
    REQUIREMENT(TipSlot.REQUIREMENTS),
    BONUS(TipSlot.MODIFIERS),
    PENALTY(TipSlot.MODIFIERS),
    WARNING(TipSlot.CONDITIONS),
    SUPPORTED(TipSlot.FEATURES),
    UNSUPPORTED(TipSlot.FEATURES),
    DETAIL(TipSlot.FEATURES),
    LORE(TipSlot.LORE),
    KEY(TipSlot.CONTROLS),
    LEFT_CLICK(TipSlot.CONTROLS),
    RIGHT_CLICK(TipSlot.CONTROLS),
    MIDDLE_CLICK(TipSlot.CONTROLS),
    EXPAND(TipSlot.DETAILS);

    private final TipSlot slot;

    TipRole(TipSlot slot) {
        this.slot = slot;
    }

    public TipSlot slot() {
        return slot;
    }
}
