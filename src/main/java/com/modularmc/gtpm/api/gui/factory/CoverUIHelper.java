package com.modularmc.gtpm.api.gui.factory;

import com.modularmc.gtpm.api.cover.CoverBehavior;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * Centralizes cover UI opening through GTM's LDLib2 cover holder.
 */
public final class CoverUIHelper {

    private CoverUIHelper() {}

    /**
     * Opens the UI for a cover attached to a block face.
     *
     * @return {@code true} when the menu was opened by the current bridge implementation.
     */
    public static boolean open(CoverBehavior cover, ServerPlayer player) {
        return open(cover, player, cover.coverHolder.getBlockPos(), () -> true);
    }

    /** Opens a cover editor in the player's active machine menu. */
    public static boolean openFromDirection(CoverBehavior cover, ServerPlayer player) {
        return player.containerMenu instanceof GTMachineUIContainerMenu menu &&
                menu.openDirectionalCover(cover, player);
    }

    /** Resolves the current cover editor holder for menu-bound widgets. */
    public static @Nullable CoverUIHolder getActiveHolder(@Nullable AbstractContainerMenu menu) {
        if (menu instanceof GTCoverUIContainerMenu coverMenu) return (CoverUIHolder) coverMenu.uiHolder;
        if (menu instanceof GTMachineUIContainerMenu machineMenu) return machineMenu.getDirectionalCover();
        return null;
    }

    /** Validates a cover widget action against its exact cover and current editor session. */
    public static boolean matchesActionSession(ServerPlayer player, CoverBehavior cover, UUID sessionId) {
        var menu = player.containerMenu;
        var holder = getActiveHolder(menu);
        return holder != null && holder.getCover() == cover && menu.stillValid(player) &&
                holder.matchesActionSession(player, cover.coverHolder.getBlockPos(), cover.attachedSide,
                        cover.coverDefinition.getId(), sessionId) &&
                player.containerMenu == menu;
    }

    /**
     * Opens a cover UI whose interaction distance is anchored to another validated server position.
     *
     * <p>
     * The anchor validity belongs to this menu opening and is rechecked for every action. The client never supplies
     * the authoritative anchor or its validity.
     */
    public static boolean open(CoverBehavior cover, ServerPlayer player, BlockPos interactionAnchor,
                               BooleanSupplier interactionAnchorValid) {
        if (cover instanceof CoverUIProvider uiProvider) {
            CoverUIHolder holder = new CoverUIHolder(
                    player, cover, interactionAnchor, interactionAnchorValid);
            if (holder.isInteractionAnchorValid() && uiProvider.canCreateUI(player, holder) &&
                    holder.isInteractionAnchorValid()) {
                return UIRegistry.open(player, UIRegistry.COVER, holder);
            }
        }
        return false;
    }

    /**
     * Returns whether the cover exposes an LDLib2 cover UI route.
     */
    public static boolean hasUI(CoverBehavior cover) {
        return cover instanceof CoverUIProvider;
    }

    /**
     * Returns whether the cover can open its LDLib2 menu for the supplied player.
     */
    public static boolean canOpen(CoverBehavior cover, Player player) {
        if (cover instanceof CoverUIProvider uiProvider) {
            CoverUIHolder holder = new CoverUIHolder(player, cover);
            return uiProvider.canCreateUI(player, holder);
        }
        return false;
    }
}
