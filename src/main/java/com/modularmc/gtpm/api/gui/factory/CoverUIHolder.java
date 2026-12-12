package com.modularmc.gtpm.api.gui.factory;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.capability.GTCapabilityHelper;
import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.api.sync_system.managed.ISyncManaged;

import com.lowdragmc.lowdraglib2.gui.factory.IContainerUIHolder;
import com.lowdragmc.lowdraglib2.gui.holder.ModularUIContainerMenu;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.BooleanSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * LDLib2 menu holder for cover UIs opened from a coverable block face.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class CoverUIHolder implements UICoverHolder, MenuProvider, IContainerUIHolder {

    private final Player player;
    private final BlockPos pos;
    private final BlockPos interactionAnchor;
    private final BooleanSupplier interactionAnchorValid;
    private final Direction side;
    private final ResourceLocation coverDefinitionId;
    @Nullable
    private final CoverBehavior openedCover;
    @Nullable
    private UUID actionSessionId;
    private boolean serverCloseNotified;
    private @Nullable ISyncManaged coverUIState;

    public CoverUIHolder(Player player, CoverBehavior cover) {
        this(player, cover.coverHolder.getBlockPos(), cover.attachedSide, cover.coverDefinition.getId(),
                requireProvider(cover), null, cover.coverHolder.getBlockPos(), () -> true);
    }

    /**
     * Creates a server holder whose action distance and continued validity belong to a validated interaction anchor.
     */
    CoverUIHolder(ServerPlayer player, CoverBehavior cover, BlockPos interactionAnchor,
                  BooleanSupplier interactionAnchorValid) {
        this(player, cover.coverHolder.getBlockPos(), cover.attachedSide, cover.coverDefinition.getId(),
                requireProvider(cover), null, interactionAnchor, interactionAnchorValid);
    }

    public CoverUIHolder(Player player, BlockPos pos, Direction side,
                         ResourceLocation coverDefinitionId, UUID actionSessionId) {
        this(player, pos, side, coverDefinitionId, null, actionSessionId, pos, () -> true);
    }

    /**
     * Reconstructs the client holder with the server-displayed interaction anchor but no authoritative validity.
     */
    public CoverUIHolder(Player player, BlockPos pos, BlockPos interactionAnchor, Direction side,
                         ResourceLocation coverDefinitionId, UUID actionSessionId) {
        this(player, pos, side, coverDefinitionId, null, actionSessionId, interactionAnchor, () -> true);
    }

    private CoverUIHolder(Player player, BlockPos pos, Direction side,
                          ResourceLocation coverDefinitionId,
                          @Nullable CoverBehavior openedCover,
                          @Nullable UUID actionSessionId,
                          BlockPos interactionAnchor,
                          BooleanSupplier interactionAnchorValid) {
        this.player = player;
        this.pos = pos;
        this.interactionAnchor = interactionAnchor;
        this.interactionAnchorValid = interactionAnchorValid;
        this.side = side;
        this.coverDefinitionId = coverDefinitionId;
        this.openedCover = openedCover;
        this.actionSessionId = actionSessionId;
    }

    static ModularUIContainerMenu read(int windowId, Inventory inventory, RegistryFriendlyByteBuf data) {
        CoverUIHolder holder = new CoverUIHolder(inventory.player,
                data.readBlockPos(), data.readBlockPos(), data.readEnum(Direction.class), data.readResourceLocation(),
                data.readUUID());
        return new GTCoverUIContainerMenu(UIRegistry.MENU.get(), windowId, inventory, holder);
    }

    static CoverUIHolder directional(Player player, CoverBehavior cover, BlockPos interactionAnchor,
                                     BooleanSupplier interactionAnchorValid, UUID sessionId) {
        return new CoverUIHolder(player, cover.coverHolder.getBlockPos(), cover.attachedSide,
                cover.coverDefinition.getId(), requireProvider(cover), sessionId,
                interactionAnchor, interactionAnchorValid);
    }

    @Override
    public BlockPos getPos() {
        return pos;
    }

    /**
     * Returns the server-selected interaction anchor for client display only.
     *
     * <p>
     * Action authorization resolves this value again from the active server menu and never trusts this accessor on a
     * client-created holder.
     */
    @ApiStatus.Internal
    public BlockPos getInteractionAnchor() {
        return interactionAnchor;
    }

    @Override
    public Direction getSide() {
        return side;
    }

    @Override
    public ResourceLocation getCoverDefinitionId() {
        return coverDefinitionId;
    }

    @Override
    public UUID getActionSessionId() {
        UUID sessionId = actionSessionId;
        if (sessionId == null) {
            throw new IllegalStateException("Cover UI holder is not bound to an open action session.");
        }
        return sessionId;
    }

    @Nullable
    @Override
    public CoverBehavior getCover() {
        Level level = player.level();
        if (!level.isLoaded(pos)) {
            return null;
        }

        var coverable = GTCapabilityHelper.getCoverable(level, pos, side);
        if (coverable == null) {
            return null;
        }

        CoverBehavior cover = coverable.getCoverAtSide(side);
        if (cover == null || !cover.coverDefinition.getId().equals(coverDefinitionId)) {
            return null;
        }
        if (openedCover != null && cover != openedCover) {
            return null;
        }
        return cover;
    }

    @Override
    public boolean isStillValid(Player player) {
        if (this.player != player || !isInteractionAnchorValid()) {
            return false;
        }
        boolean providerValid = getCover() instanceof CoverUIProvider uiProvider &&
                uiProvider.canCreateUI(player, this);
        return providerValid && isInteractionAnchorValid();
    }

    @Override
    public Component getDisplayName() {
        CoverBehavior cover = getCover();
        if (cover != null && !cover.getAttachItem().isEmpty()) {
            return cover.getAttachItem().getHoverName();
        }
        return Component.translatable(coverDefinitionId.toLanguageKey("cover"));
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        if (!(player instanceof ServerPlayer) || this.player != player) {
            throw new IllegalStateException("Cover UI menu must be created for its original server player.");
        }
        requireInteractionAnchorValid("before menu creation");
        if (actionSessionId != null) {
            throw new IllegalStateException("Cover UI holder cannot create more than one menu session.");
        }
        actionSessionId = UUID.randomUUID();
        GTCoverUIContainerMenu menu = new GTCoverUIContainerMenu(
                UIRegistry.MENU.get(), containerId, playerInventory, this);
        requireInteractionAnchorValid("after menu creation");
        return menu;
    }

    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeBlockPos(interactionAnchor);
        buffer.writeEnum(side);
        buffer.writeResourceLocation(coverDefinitionId);
        buffer.writeUUID(getActionSessionId());
    }

    @Override
    public ModularUI createUI(Player player) {
        return UIRegistry.createUI(createCoverUI(player), player);
    }

    UI createCoverUI(Player player) {
        requireInteractionAnchorValid("before UI creation");
        if (!(getCover() instanceof CoverUIProvider uiProvider)) {
            throw new IllegalStateException("Cover does not expose an LDLib2 UI for the opened holder.");
        }
        if (!uiProvider.canCreateUI(player, this)) {
            throw new IllegalStateException("Cover rejected the opened LDLib2 UI holder.");
        }
        UI ui = uiProvider.createUI(player, this);
        if (ui == null) {
            throw new IllegalStateException("Cover LDLib2 UI provider returned null.");
        }
        coverUIState = ui.rootElement instanceof ISyncManaged managed ? managed : null;
        requireInteractionAnchorValid("after UI creation");
        return ui;
    }

    @Nullable
    ISyncManaged getCoverUIState() {
        return coverUIState;
    }

    void close(Player player) {
        if (player.level().isClientSide || serverCloseNotified) {
            return;
        }
        serverCloseNotified = true;
        if (!(openedCover instanceof CoverUIProvider openedProvider)) {
            return;
        }
        try {
            openedProvider.onUIClosed();
        } catch (RuntimeException exception) {
            GTPM.LOGGER.error("Failed to close LDLib2 cover UI {} for player {} at {} on {}", coverDefinitionId,
                    player.getGameProfile().getName(), pos, side, exception);
        }
    }

    boolean matchesActionSession(ServerPlayer player, BlockPos pos, Direction side,
                                 ResourceLocation coverDefinitionId, UUID actionSessionId) {
        return openedCover != null && !serverCloseNotified && isInteractionAnchorValid() &&
                this.player == player && this.pos.equals(pos) &&
                this.side == side && this.coverDefinitionId.equals(coverDefinitionId) &&
                actionSessionId.equals(this.actionSessionId) && isStillValid(player) && !serverCloseNotified &&
                getCover() == openedCover && isInteractionAnchorValid();
    }

    @Nullable
    BlockPos getInteractionAnchorForAction(ServerPlayer player, BlockPos pos, Direction side,
                                           ResourceLocation coverDefinitionId, UUID actionSessionId) {
        return matchesActionSession(player, pos, side, coverDefinitionId, actionSessionId) ?
                interactionAnchor : null;
    }

    boolean isInteractionAnchorValid() {
        try {
            return interactionAnchorValid.getAsBoolean();
        } catch (RuntimeException exception) {
            GTPM.LOGGER.error("Failed to validate cover UI interaction anchor {} for cover {} at {} on {}",
                    interactionAnchor, coverDefinitionId, pos, side, exception);
            return false;
        }
    }

    private void requireInteractionAnchorValid(String phase) {
        if (isInteractionAnchorValid()) {
            return;
        }
        GTPM.LOGGER.warn("Rejecting cover UI {} because interaction anchor {} is invalid {}",
                coverDefinitionId, interactionAnchor, phase);
        throw new IllegalStateException("Cover UI interaction anchor is invalid " + phase + '.');
    }

    private static CoverBehavior requireProvider(CoverBehavior cover) {
        if (cover instanceof CoverUIProvider) {
            return cover;
        }
        throw new IllegalArgumentException("Cover does not expose an LDLib2 UI.");
    }
}
