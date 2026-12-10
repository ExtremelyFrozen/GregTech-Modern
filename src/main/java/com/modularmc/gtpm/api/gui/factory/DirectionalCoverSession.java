package com.modularmc.gtpm.api.gui.factory;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.fancy.DirectionalCoverPanel;
import com.modularmc.gtpm.api.gui.fancy.FancyMachineUIWidget;
import com.modularmc.gtpm.api.gui.slot.DirectionalCoverSlot;
import com.modularmc.gtpm.api.sync_system.SyncFieldData;
import com.modularmc.gtpm.api.sync_system.rpc.RPCPacket;
import com.modularmc.gtpm.api.sync_system.rpc.RPCPacketDistributor;
import com.modularmc.gtpm.api.sync_system.rpc.RPCSender;
import com.modularmc.gtpm.client.gui.GTMachineContainerScreen;

import com.lowdragmc.lowdraglib2.gui.slot.LocalSlot;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.layout.LayoutProperties;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/** Owns the current cover editor and its handshake within one machine menu, on either game thread. */
@NullMarked
final class DirectionalCoverSession {

    private static final double INTERACTION_RANGE_PADDING = 4;

    private final GTMachineUIContainerMenu menu;
    private final FancyMachineUIWidget shell;
    private final List<DirectionalCoverSlot> slots;
    private @Nullable Editor editor;

    private record Editor(CoverUIHolder holder, DirectionalCoverPanel panel, List<ItemSlot> items) {}

    DirectionalCoverSession(GTMachineUIContainerMenu menu, FancyMachineUIWidget shell,
                            List<DirectionalCoverSlot> slots) {
        this.menu = menu;
        this.shell = shell;
        this.slots = slots;
        if (shell.getOpeningPlayer().level().isClientSide()) {
            shell.addEventListener(UIEvents.TICK, event -> tickClient());
        }
    }

    boolean open(CoverBehavior cover, ServerPlayer player) {
        if (editor != null || !(cover instanceof CoverUIProvider) || !isOpeningValid(player, cover)) return false;
        var holder = CoverUIHolder.directional(player, cover, shell.getHolder().getPos(),
                () -> isOpeningValid(player, cover), UUID.randomUUID());
        if (!holder.isStillValid(player)) return false;
        var opened = buildEditor(holder, player);
        if (opened == null) {
            holder.close(player);
            return false;
        }
        editor = opened;
        RPCPacketDistributor.rpcToPlayer(player, "show_directional_cover", menu.containerId, holder.getPos(),
                holder.getSide(), holder.getCoverDefinitionId(), holder.getActionSessionId(), opened.items().size());
        return true;
    }

    private boolean isOpeningValid(Player player, CoverBehavior cover) {
        return player.containerMenu == menu && menu.stillValid(player) && !player.isSpectator() &&
                player.canInteractWithBlock(shell.getHolder().getPos(), INTERACTION_RANGE_PADDING) &&
                shell.hasCoverPage(cover.coverHolder);
    }

    private @Nullable Editor buildEditor(CoverUIHolder holder, Player player) {
        try {
            var ui = holder.createCoverUI(player);
            UIElement content = ui.rootElement;
            var style = content.getStyleBag();
            var width = style.computeCandidate(LayoutProperties.WIDTH);
            var height = style.computeCandidate(LayoutProperties.HEIGHT);
            if (width == null || height == null || !width.isLength() || !height.isLength()) {
                throw new IllegalArgumentException("Directional cover UI requires fixed bounds");
            }

            int contentHeight = Math.round(height.getValue());
            for (UIElement child : List.copyOf(content.getChildren())) {
                if (UITemplate.isPlayerInventory(child)) {
                    contentHeight = Math.min(contentHeight, UITemplate.getBounds(child).y());
                    child.removeSelf();
                }
            }
            List<ItemSlot> items = content.selfAndAllChildren()
                    .filter(ItemSlot.class::isInstance)
                    .map(ItemSlot.class::cast)
                    .filter(item -> !(item.getSlot() instanceof LocalSlot))
                    .toList();
            if (items.size() > slots.size()) {
                throw new IllegalArgumentException("Directional cover UI requires " + items.size() +
                        " slots but the machine menu reserves " + slots.size());
            }
            var panel = new DirectionalCoverPanel(content, Math.max(32, Math.round(width.getValue())),
                    Math.max(1, contentHeight), holder.getDisplayName(), this::requestClose);
            ui.stylesheets.forEach(panel::addLocalStylesheet);
            return new Editor(holder, panel, items);
        } catch (RuntimeException exception) {
            GTPM.LOGGER.error("Could not build directional cover editor {} at {} on {}",
                    holder.getCoverDefinitionId(), holder.getPos(), holder.getSide(), exception);
            return null;
        }
    }

    private boolean mount(Editor opened) {
        try {
            menu.resetDirectionalCoverDrag();
            for (int index = 0; index < opened.items().size(); index++) {
                var item = opened.items().get(index);
                slots.get(index).mount(item);
                menu.asModularUIHolderMenu().ldlib2$addSlot(item);
            }
            shell.addChild(opened.panel());
            return true;
        } catch (RuntimeException exception) {
            var holder = opened.holder();
            GTPM.LOGGER.error("Could not mount directional cover editor {} at {} on {}",
                    holder.getCoverDefinitionId(), holder.getPos(), holder.getSide(), exception);
            clear();
            return false;
        }
    }

    @Nullable
    CoverUIHolder getActiveHolder() {
        var current = editor;
        return current != null && current.panel().getParent() == shell ? current.holder() : null;
    }

    boolean isMouseOver(double mouseX, double mouseY) {
        var current = editor;
        return current != null && current.panel().isMouseOver((float) mouseX, (float) mouseY);
    }

    boolean requestClose() {
        var current = editor;
        if (current == null || !shell.getOpeningPlayer().level().isClientSide()) return false;
        RPCPacketDistributor.rpcToServer("close_directional_cover", menu.containerId,
                current.holder().getActionSessionId());
        clear();
        return true;
    }

    void clear() {
        var current = editor;
        if (current == null) return;
        editor = null;
        if (shell.getOpeningPlayer().level().isClientSide()) {
            var drag = menu.getModularUI().getDragHandler();
            if (drag.getDraggingObject() == current.panel()) drag.stopDrag();
        }
        for (int index = 0; index < current.items().size(); index++) {
            var slot = slots.get(index);
            if (slot.unmount()) menu.asModularUIHolderMenu().ldlib2$addSlot(new ItemSlot(slot));
        }
        menu.resetDirectionalCoverDrag();
        if (current.panel().removeSelf()) {
            if (shell.getOpeningPlayer().level().isClientSide()) {
                GTPM.runOnClient(() -> () -> {
                    Client.clearSlotInteraction(menu);
                    menu.getModularUI().requestFocus(shell);
                });
            }
        }
        current.holder().close(shell.getOpeningPlayer());
    }

    void validate(ServerPlayer player) {
        var current = editor;
        if (current != null && !current.holder().isStillValid(player)) {
            UUID sessionId = current.holder().getActionSessionId();
            clear();
            RPCPacketDistributor.rpcToPlayer(player, "hide_directional_cover", menu.containerId, sessionId);
        }
    }

    void tickServer(ServerPlayer player) {
        validate(player);
        var holder = getActiveHolder();
        var managed = holder == null ? null : holder.getCoverUIState();
        if (managed == null) return;
        var storage = managed.getSyncDataHolder();
        boolean fullSync = storage.isFullSyncPending();
        if (storage.scanAndMarkChanges(player.registryAccess())) {
            RPCPacketDistributor.rpcToPlayer(player, "directional_cover_fields", menu.containerId,
                    holder.getActionSessionId(), fullSync, storage.getPendingChanges());
        }
    }

    private void tickClient() {
        var holder = getActiveHolder();
        if (holder == null) return;
        if (!shell.isShowingDirection(holder.getPos(), holder.getSide()) || holder.getCover() == null) {
            requestClose();
            return;
        }
        var managed = holder.getCoverUIState();
        if (managed == null) return;
        var changes = managed.getSyncDataHolder()
                .collectServerNetworkChanges(shell.getOpeningPlayer().registryAccess());
        if (!changes.isEmpty()) {
            RPCPacketDistributor.rpcToServer("directional_cover_fields", menu.containerId, holder.getActionSessionId(),
                    false, changes);
        }
    }

    private @Nullable Editor editorFor(UUID sessionId) {
        var current = editor;
        return current != null && current.holder().getActionSessionId().equals(sessionId) ? current : null;
    }

    private static @Nullable DirectionalCoverSession find(@Nullable Player player, int containerId) {
        if (player == null || !(player.containerMenu instanceof GTMachineUIContainerMenu menu) ||
                menu.containerId != containerId)
            return null;
        return menu.getDirectionalCoverSession();
    }

    @RPCPacket("show_directional_cover")
    private static void show(RPCSender sender, int containerId, BlockPos pos, Direction side,
                             ResourceLocation definition,
                             UUID sessionId, int itemCount) {
        if (sender.isServer()) {
            GTPM.runOnClient(() -> () -> Client.show(containerId, pos, side, definition, sessionId, itemCount));
        }
    }

    @RPCPacket("ready_directional_cover")
    private static void ready(RPCSender sender, int containerId, UUID sessionId) {
        ServerPlayer player = sender.asPlayer();
        var session = find(player, containerId);
        if (player == null || session == null) return;
        session.validate(player);
        var opened = session.editorFor(sessionId);
        if (opened != null && session.getActiveHolder() == null) {
            if (session.mount(opened)) {
                session.menu.broadcastFullState();
            } else {
                RPCPacketDistributor.rpcToPlayer(player, "hide_directional_cover", containerId, sessionId);
            }
        }
    }

    @RPCPacket("close_directional_cover")
    private static void close(RPCSender sender, int containerId, UUID sessionId) {
        var session = find(sender.asPlayer(), containerId);
        if (session != null && session.editorFor(sessionId) != null) session.clear();
    }

    @RPCPacket("hide_directional_cover")
    private static void hide(RPCSender sender, int containerId, UUID sessionId) {
        if (sender.isServer()) GTPM.runOnClient(() -> () -> Client.hide(containerId, sessionId));
    }

    @RPCPacket("directional_cover_fields")
    private static void syncFields(RPCSender sender, int containerId, UUID sessionId, boolean fullSync,
                                   SyncFieldData changes) {
        if (sender.isServer()) {
            GTPM.runOnClient(() -> () -> Client.syncFields(containerId, sessionId, fullSync, changes));
            return;
        }
        var player = sender.asPlayer();
        var session = find(player, containerId);
        if (player == null || session == null || session.editorFor(sessionId) == null) return;
        session.validate(player);
        var holder = session.getActiveHolder();
        var managed = holder == null ? null : holder.getCoverUIState();
        if (managed != null) managed.getSyncDataHolder().applyServerNetworkUpdate(player.registryAccess(), changes);
    }

    @OnlyIn(Dist.CLIENT)
    private static final class Client {

        static void clearSlotInteraction(GTMachineUIContainerMenu menu) {
            if (menu.getModularUI().getScreen() instanceof GTMachineContainerScreen screen) {
                screen.clearCoverSlotInteraction();
            }
        }

        static void show(int containerId, BlockPos pos, Direction side, ResourceLocation definition, UUID sessionId,
                         int itemCount) {
            var player = Minecraft.getInstance().player;
            var session = find(player, containerId);
            if (player == null || session == null) return;
            if (session.editorFor(sessionId) != null) return;
            if (session.editor == null && session.shell.isShowingDirection(pos, side)) {
                var lookup = new CoverUIHolder(player, pos, side, definition, sessionId);
                var cover = lookup.getCover();
                if (cover instanceof CoverUIProvider) {
                    var holder = CoverUIHolder.directional(player, cover, session.shell.getHolder().getPos(),
                            () -> player.containerMenu == session.menu, sessionId);
                    if (holder.isStillValid(player)) {
                        var opened = session.buildEditor(holder, player);
                        if (opened != null && opened.items().size() == itemCount) {
                            session.editor = opened;
                            clearSlotInteraction(session.menu);
                            if (session.mount(opened)) {
                                opened.panel().show();
                                RPCPacketDistributor.rpcToServer("ready_directional_cover", containerId, sessionId);
                                return;
                            }
                        }
                    }
                }
            }
            RPCPacketDistributor.rpcToServer("close_directional_cover", containerId, sessionId);
        }

        static void hide(int containerId, UUID sessionId) {
            var session = find(Minecraft.getInstance().player, containerId);
            if (session != null && session.editorFor(sessionId) != null) session.clear();
        }

        static void syncFields(int containerId, UUID sessionId, boolean fullSync, SyncFieldData changes) {
            var player = Minecraft.getInstance().player;
            var session = find(player, containerId);
            if (player == null || session == null || session.editorFor(sessionId) == null) return;
            var holder = session.getActiveHolder();
            var managed = holder == null ? null : holder.getCoverUIState();
            if (managed != null) {
                managed.getSyncDataHolder().applyClientNetworkUpdate(player.registryAccess(), changes, fullSync, true);
            }
        }
    }
}
