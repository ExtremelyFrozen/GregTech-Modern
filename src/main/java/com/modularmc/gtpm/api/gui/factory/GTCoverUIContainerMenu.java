package com.modularmc.gtpm.api.gui.factory;

import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.api.sync_system.managed.ISyncManaged;
import com.modularmc.gtpm.api.sync_system.managed.SyncMenu;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.Translation;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIContainerMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * LDLib2 container menu that owns the server-side close lifecycle for a cover UI.
 */
@Trans(key = "gtpm.gui.cover_setting.title",
       source = "Cover Settings",
       translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "覆盖板设置"))
public final class GTCoverUIContainerMenu extends ModularUIContainerMenu implements SyncMenu {

    private final CoverUIHolder holder;

    public GTCoverUIContainerMenu(MenuType<ModularUIContainerMenu> menuType, int containerId,
                                  Inventory inventory, CoverUIHolder holder) {
        super(menuType, containerId, inventory, holder);
        this.holder = holder;
    }

    @Override
    public @Nullable ISyncManaged getSyncManaged() {
        return holder.getCoverUIState();
    }

    boolean returnToMachine(CoverBehavior cover, ServerPlayer player) {
        return player.containerMenu == this && holder.returnToMachine(cover, player);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (inventory.player instanceof ServerPlayer player) syncToPlayer(player, containerId);
    }

    /**
     * Validates that a client action belongs to this player's active cover menu and its exact opened cover.
     */
    @ApiStatus.Internal
    public boolean matchesActionSession(ServerPlayer player, BlockPos pos, Direction side,
                                        ResourceLocation coverDefinitionId, UUID actionSessionId) {
        return player.containerMenu == this &&
                holder.matchesActionSession(player, pos, side, coverDefinitionId, actionSessionId) &&
                player.containerMenu == this;
    }

    /**
     * Resolves the trusted server interaction anchor after validating the exact active cover menu session.
     */
    @ApiStatus.Internal
    @Nullable
    public BlockPos getInteractionAnchorForAction(ServerPlayer player, BlockPos pos, Direction side,
                                                  ResourceLocation coverDefinitionId, UUID actionSessionId) {
        if (player.containerMenu != this) {
            return null;
        }
        BlockPos interactionAnchor = holder.getInteractionAnchorForAction(
                player, pos, side, coverDefinitionId, actionSessionId);
        return player.containerMenu == this ? interactionAnchor : null;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        holder.close(player);
    }
}
