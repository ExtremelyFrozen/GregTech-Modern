package com.modularmc.gtpm.api.cover.filter;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTItemSlotElement;
import com.modularmc.gtpm.api.gui.factory.CoverUIHolder;
import com.modularmc.gtpm.api.gui.factory.GTCoverUIContainerMenu;
import com.modularmc.gtpm.api.gui.factory.HeldItemMenu;
import com.modularmc.gtpm.api.gui.factory.HeldItemUIHolder;
import com.modularmc.gtpm.api.machine.MachineCoverContainer;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.sync_system.SyncDataHolder;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.annotations.SyncToClient;
import com.modularmc.gtpm.api.sync_system.managed.ISyncManaged;
import com.modularmc.gtpm.api.sync_system.rpc.RPCMethod;
import com.modularmc.gtpm.api.sync_system.rpc.RPCPacket;
import com.modularmc.gtpm.api.sync_system.rpc.RPCPacketDistributor;
import com.modularmc.gtpm.api.sync_system.rpc.RPCSender;
import com.modularmc.gtpm.api.transfer.item.CustomItemStackHandler;
import com.modularmc.gtpm.common.data.GTDataComponents;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.world.item.ItemStack;

import lombok.Getter;
import org.jspecify.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class FilterHandler<T, F extends Filter<T, F>> implements ISyncManaged {

    @Getter
    private final SyncDataHolder syncDataHolder = new SyncDataHolder(this);

    private final ISyncManaged container;

    @SaveField
    @SyncToClient
    @Getter
    private ItemStack filterItem = ItemStack.EMPTY;
    @SyncToClient
    private int filterRevision;

    private @Nullable F filter;
    private ItemStack loadedItem = ItemStack.EMPTY;
    private @Nullable CustomItemStackHandler filterSlot;

    private Consumer<F> onFilterLoaded = (filter) -> {};
    private Consumer<F> onFilterRemoved = (filter) -> {};
    private Consumer<F> onFilterUpdated = (filter) -> {};

    public FilterHandler(ISyncManaged container) {
        this.container = container;
    }

    protected abstract F loadFilter(ItemStack filterItem);

    protected abstract F getEmptyFilter();

    protected abstract boolean canInsertFilterItem(ItemStack itemStack);

    //////////////////////////////////
    // ***** PUBLIC API ******//
    //////////////////////////////////

    public UIElement createFilterSlotUI(int xPos, int yPos) {
        GTItemSlotElement slot = new GTItemSlotElement(getFilterSlot(), 0)
                .setBackgroundTexture(GuiTextures.group(GuiTextures.SLOT, GuiTextures.FILTER_SLOT_OVERLAY));
        return UITemplate.setBounds(slot, xPos, yPos, 18, 18);
    }

    public UIElement createFilterConfigUI(int xPos, int yPos, int width, int height) {
        return UITemplate.setBounds(new UIElement() {

            private @Nullable F displayedFilter;
            private int displayedRevision = -1;

            @Override
            public void screenTick() {
                super.screenTick();
                var ui = getModularUI();
                if (ui == null || !(ui.getMenu() instanceof GTCoverUIContainerMenu menu) ||
                        !(menu.uiHolder instanceof CoverUIHolder holder))
                    return;
                int revision = filterRevision;
                if (displayedRevision == revision && displayedFilter instanceof TagFilter<?, ?> && isChildFocused()) {
                    return;
                }
                F current = filterItem.isEmpty() ? null : getFilter();
                if (displayedFilter == current && displayedRevision == revision) return;
                displayedFilter = current;
                displayedRevision = revision;
                clearAllChildren();
                if (current != null) {
                    ItemStack edited = loadedItem;
                    UUID session = holder.getActionSessionId();
                    current.setOnUpdated(updated -> {
                        onFilterUpdated.accept(updated);
                        rpcToServer("editCoverFilter", session, revision, edited.copyWithCount(1));
                    });
                    addChild(current.openConfigurator(0, 0));
                }
            }
        }, xPos, yPos, width, height);
    }

    public boolean isFilterPresent() {
        return !filterItem.isEmpty();
    }

    public F getFilter() {
        if (loadedItem != filterItem && !(GTPM.isClientThread() && ItemStack.matches(loadedItem, filterItem))) {
            loadFilterFromItem();
        }
        return filter == null ? getEmptyFilter() : filter;
    }

    public boolean test(T resource) {
        return getFilter().test(resource);
    }

    public FilterHandler<T, F> onFilterLoaded(Consumer<F> onFilterLoaded) {
        this.onFilterLoaded = onFilterLoaded;
        return this;
    }

    public FilterHandler<T, F> onFilterRemoved(Consumer<F> onFilterRemoved) {
        this.onFilterRemoved = onFilterRemoved;
        return this;
    }

    public FilterHandler<T, F> onFilterUpdated(Consumer<F> onFilterUpdated) {
        this.onFilterUpdated = onFilterUpdated;
        return this;
    }

    ///////////////////////////////////////
    // ***** FILTER HANDLING ******//
    ///////////////////////////////////////

    private CustomItemStackHandler getFilterSlot() {
        if (this.filterSlot == null) {
            this.filterSlot = new CustomItemStackHandler(this.filterItem) {

                @Override
                public int getSlotLimit(int slot) {
                    return 1;
                }
            };

            this.filterSlot.setFilter(this::canInsertFilterItem);
            this.filterSlot.setNonMutatingEmptySlotCapacityQueryEnabled(true);
            this.filterSlot.setOnContentsChanged(this::updateFilter);
        }

        return this.filterSlot;
    }

    public void setFilterItem(ItemStack item) {
        getFilterSlot().setStackInSlot(0, item);
    }

    private void updateFilter() {
        if (GTPM.isClientThread()) return;
        ItemStack current = getFilterSlot().getStackInSlot(0);
        if (current == filterItem) return;
        this.filterItem = current;
        filterRevision++;
        loadFilterFromItem();
        markAsChanged();
    }

    private void loadFilterFromItem() {
        loadedItem = filterItem;
        if (this.filter != null) {
            F removedFilter = this.filter;
            this.filter = null;
            this.onFilterRemoved.accept(removedFilter);
        }

        if (!this.filterItem.isEmpty()) {
            this.filter = loadFilter(this.filterItem);
            filter.setOnUpdated(updated -> {
                this.onFilterUpdated.accept(updated);
                if (!GTPM.isClientThread()) markAsChanged();
            });
            if (filter instanceof SmartItemFilter smart && !filterItem.has(GTDataComponents.SMART_ITEM_FILTER) &&
                    container instanceof CoverBehavior cover &&
                    cover.coverHolder instanceof MachineCoverContainer mcc) {
                var machine = MetaMachine.getMachine(mcc.getLevel(), mcc.getBlockPos());
                if (machine != null) {
                    smart.setModeFromMachine(machine.getDefinition().getName());
                }
            }
            this.onFilterLoaded.accept(this.filter);
        }
    }

    @RPCMethod
    private void editCoverFilter(RPCSender sender, UUID session, int revision, ItemStack configured) {
        var player = sender.asPlayer();
        if (player == null || !(container instanceof CoverBehavior cover) ||
                !(player.containerMenu instanceof GTCoverUIContainerMenu menu) ||
                !menu.matchesActionSession(player, cover.coverHolder.getBlockPos(), cover.attachedSide,
                        cover.coverDefinition.getId(), session))
            return;
        if (revision == filterRevision && ItemStack.isSameItem(filterItem, configured) && !filterItem.isEmpty()) {
            applyConfiguration(getFilter(), configured);
        }
    }

    /** Binds a built-in filter item's local editor to its open held-item menu. */
    public static <F extends Filter<?, F>> UIElement openHeldConfigurator(HeldItemUIHolder holder,
                                                                          Function<ItemStack, F> loader,
                                                                          int x, int y) {
        ItemStack configured = holder.getOpenedStack().copyWithCount(1);
        F editor = loader.apply(configured);
        var player = holder.getPlayer();
        if (player.level().isClientSide()) {
            editor.setOnUpdated(updated -> {
                if (player.containerMenu instanceof HeldItemMenu menu && menu.getItemHolder() == holder) {
                    RPCPacketDistributor.rpcToServer("edit_held_filter", menu.containerId, configured);
                }
            });
        }
        return editor.openConfigurator(x, y);
    }

    @RPCPacket("edit_held_filter")
    private static void editHeldFilter(RPCSender sender, int menuId, ItemStack configured) {
        var player = sender.asPlayer();
        if (player == null || !(player.containerMenu instanceof HeldItemMenu menu) || menu.containerId != menuId ||
                !menu.stillValid(player))
            return;
        var holder = menu.getItemHolder();
        ItemStack held = holder.getHeld();
        if (!holder.isHoldingOpenedStack() || held.isEmpty() || !ItemStack.isSameItem(held, configured)) return;
        var item = held.getItem();
        if (ItemFilter.FILTERS.containsKey(item)) {
            applyConfiguration(ItemFilter.loadFilter(held), configured);
        } else if (FluidFilter.FILTERS.containsKey(item)) {
            applyConfiguration(FluidFilter.loadFilter(held), configured);
        }
    }

    private static void applyConfiguration(Filter<?, ?> filter, ItemStack config) {
        if (filter instanceof SimpleItemFilter simple) {
            var value = config.get(GTDataComponents.SIMPLE_ITEM_FILTER);
            if (value != null) simple.applyConfiguration(value);
        } else if (filter instanceof SimpleFluidFilter simple) {
            var value = config.get(GTDataComponents.SIMPLE_FLUID_FILTER);
            if (value != null) simple.applyConfiguration(value);
        } else if (filter instanceof TagFilter<?, ?> tag) {
            var value = config.get(GTDataComponents.TAG_FILTER_EXPRESSION);
            if (value != null) tag.applyExpressionEdit(value);
        } else if (filter instanceof SmartItemFilter smart) {
            var value = config.get(GTDataComponents.SMART_ITEM_FILTER);
            if (value != null) smart.setFilterMode(value);
        }
    }

    @Override
    public @Nullable ISyncManaged getParentSyncObject() {
        return container;
    }
}
