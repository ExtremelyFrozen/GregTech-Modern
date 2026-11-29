package com.modularmc.gtpm.common.machine.multiblock.part;

import com.modularmc.gtpm.api.blockentity.BlockEntityCreationInfo;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.cover.filter.FilterHandler;
import com.modularmc.gtpm.api.cover.filter.FilterHandlers;
import com.modularmc.gtpm.api.cover.filter.ItemFilter;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTItemSlotElement;
import com.modularmc.gtpm.api.gui.fancy.ConfiguratorPanel;
import com.modularmc.gtpm.api.gui.fancy.FancyMachineUIWidget;
import com.modularmc.gtpm.api.machine.MachineDefinition;
import com.modularmc.gtpm.api.machine.TickableSubscription;
import com.modularmc.gtpm.api.machine.fancyconfigurator.CircuitFancyConfigurator;
import com.modularmc.gtpm.api.machine.fancyconfigurator.DistinctPartConfigurator;
import com.modularmc.gtpm.api.machine.fancyconfigurator.WorkingEnabledConfigurator;
import com.modularmc.gtpm.api.machine.feature.IHasCircuitSlot;
import com.modularmc.gtpm.api.machine.feature.multiblock.IDistinctPart;
import com.modularmc.gtpm.api.machine.multiblock.MultiblockControllerMachine;
import com.modularmc.gtpm.api.machine.multiblock.part.TieredIOPartMachine;
import com.modularmc.gtpm.api.machine.trait.NotifiableItemStackHandler;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.annotations.ServerFieldChangeListener;
import com.modularmc.gtpm.api.sync_system.annotations.SyncBoth;
import com.modularmc.gtpm.api.sync_system.annotations.SyncToClient;
import com.modularmc.gtpm.common.data.GTMachines;
import com.modularmc.gtpm.common.item.behavior.IntCircuitBehaviour;
import com.modularmc.gtpm.config.GTPMConfigHolder;
import com.modularmc.gtpm.integration.xei.GTXEIHelper;
import com.modularmc.gtpm.utils.ExtendedUseOnContext;
import com.modularmc.gtpm.utils.GTTransferUtils;
import com.modularmc.gtpm.utils.ISubscription;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import lombok.AccessLevel;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

@Trans(key = "cover.item_filter.title",
       source = "Item Filter",
       translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "物品过滤卡"))
@TransVariants(keyPrefix = "gtpm.bus",
               value = {
                       @Variant(id = "collapse_true",
                                source = "Bus will collapse Items",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "已启用物品堆叠自动合并")),
                       @Variant(id = "collapse_false",
                                source = "Bus will not collapse Items",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "已禁用物品堆叠自动合并")),
                       @Variant(id = "collapse.error",
                                source = "Bus must be attached to multiblock first",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "总线位于已成型的多方块结构后方可进行该操作")),
               })
public class ItemBusPartMachine extends TieredIOPartMachine
                                implements IDistinctPart, IHasCircuitSlot {

    @Getter
    @SaveField
    private final NotifiableItemStackHandler inventory;
    @Nullable
    protected TickableSubscription autoIOSubs;
    @Nullable
    protected ISubscription inventorySubs;
    @Getter(AccessLevel.PROTECTED)
    private boolean hasCircuitSlot = true;
    @Getter
    @SaveField
    @SyncToClient
    protected boolean circuitSlotEnabled;
    @Getter
    @SaveField
    protected final NotifiableItemStackHandler circuitInventory;
    @Getter
    @SaveField
    @SyncBoth
    private boolean isDistinct = false;
    @SaveField
    @SyncToClient
    @Getter
    protected final FilterHandler<ItemStack, ItemFilter> filterHandler;

    public ItemBusPartMachine(BlockEntityCreationInfo info, int tier, IO io) {
        super(info, tier, io);
        this.inventory = attachTrait(createInventory());
        this.circuitSlotEnabled = true;
        this.circuitInventory = attachTrait(createCircuitItemHandler(io)).shouldSearchContent(false);
        filterHandler = FilterHandlers.item(this);

        inventory.setFilter(this::matchesFilter);
    }

    //////////////////////////////////////
    // ***** Initialization ******//
    //////////////////////////////////////

    protected int getInventorySize() {
        return itemSlots(getTier());
    }

    public static int itemSlots(int tier) {
        int sizeRoot = 1 + Math.min(9, tier);
        return sizeRoot * sizeRoot;
    }

    protected NotifiableItemStackHandler createInventory() {
        return new NotifiableItemStackHandler(getInventorySize(), io);
    }

    protected boolean matchesFilter(ItemStack stack) {
        if (filterHandler.isFilterPresent())
            return filterHandler.getFilter().test(stack);
        return true;
    }

    protected NotifiableItemStackHandler createCircuitItemHandler(IO io) {
        if (io == IO.IN) {
            return new NotifiableItemStackHandler(1, IO.IN, IO.NONE)
                    .setFilter(IntCircuitBehaviour::isIntegratedCircuit)
                    .shouldDropInventoryInWorld(!GTPMConfigHolder.INSTANCE.machines.ghostCircuit);
        } else {
            hasCircuitSlot = false;
            setCircuitSlotEnabled(false);
            return new NotifiableItemStackHandler(0, IO.NONE);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        scheduleForNextServerTick(this::updateInventorySubscription);
        getHandlerList().setDistinct(isDistinct);
        getHandlerList().setColor(getPaintingColor());
        inventorySubs = getInventory().addChangedListener(this::updateInventorySubscription);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (inventorySubs != null) {
            inventorySubs.unsubscribe();
            inventorySubs = null;
        }
    }

    @Override
    public void onPaintingColorChanged(int color) {
        getHandlerList().setColor(color, true);
    }

    @Override
    public void setDistinct(boolean distinct) {
        isDistinct = io != IO.OUT && distinct;
        getHandlerList().setDistinctAndNotify(isDistinct);
    }

    @ServerFieldChangeListener(fieldName = "isDistinct")
    private void onDistinctChanged(boolean oldDistinct, boolean newDistinct) {
        getHandlerList().setDistinctAndNotify(newDistinct);
    }

    @Override
    public void addedToController(MultiblockControllerMachine controller, String structureName) {
        if (hasCircuitSlot && !controller.allowCircuitSlots()) {
            if (!GTPMConfigHolder.INSTANCE.machines.ghostCircuit) {
                circuitInventory.dropInventoryInWorld();
            } else {
                circuitInventory.setStackInSlot(0, ItemStack.EMPTY);
            }
            setCircuitSlotEnabled(false);
        }
        super.addedToController(controller, structureName);
    }

    @Override
    public void removedFromController(MultiblockControllerMachine controller, String structureName) {
        super.removedFromController(controller, structureName);
        if (!hasCircuitSlot) return;
        for (var c : controllers) {
            if (!c.allowCircuitSlots()) {
                return;
            }
        }
        setCircuitSlotEnabled(true);
    }

    @Override
    public int tintColor(int index) {
        if (index == 9) return getRealColor();
        return -1;
    }

    public void setCircuitSlotEnabled(boolean enabled) {
        circuitSlotEnabled = enabled;
    }

    //////////////////////////////////////
    // ******** Auto IO *********//
    //////////////////////////////////////

    @Override
    public void onNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        super.onNeighborChanged(block, fromPos, isMoving);
        updateInventorySubscription();
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        updateInventorySubscription(newFacing);
    }

    protected void updateInventorySubscription() {
        updateInventorySubscription(getFrontFacing());
    }

    protected void updateInventorySubscription(Direction newFacing) {
        if (isWorkingEnabled() && ((io.support(IO.OUT) && !getInventory().isEmpty()) || io.support(IO.IN)) &&
                GTTransferUtils.hasAdjacentItemHandler(getLevel(), getBlockPos(), newFacing)) {
            autoIOSubs = subscribeServerTick(autoIOSubs, this::autoIO);
        } else if (autoIOSubs != null) {
            autoIOSubs.unsubscribe();
            autoIOSubs = null;
        }
    }

    protected void autoIO() {
        if (getOffsetTimer() % 5 == 0) {
            if (isWorkingEnabled()) {
                if (io == IO.OUT) {
                    getInventory().exportToNearby(getFrontFacing());
                } else if (io == IO.IN) {
                    getInventory().importFromNearby(getFrontFacing());
                } else if (io == IO.BOTH) {
                    getInventory().importFromNearby(getFrontFacing());
                    getInventory().exportToNearby(getFrontFacing().getOpposite());
                }
            }
            updateInventorySubscription();
        }
    }

    @Override
    protected void onWorkingEnabledChanged() {
        super.onWorkingEnabledChanged();
        updateInventorySubscription();
    }

    @Override
    protected InteractionResult onScrewdriverClick(ExtendedUseOnContext context) {
        InteractionResult superResult = super.onScrewdriverClick(context);
        if (superResult != InteractionResult.PASS) return superResult;
        if (io == IO.BOTH) return InteractionResult.PASS;
        if (context.getPlayer().isShiftKeyDown()) {
            if (swapIO()) {
                return InteractionResult.sidedSuccess(isRemote());
            }
        }
        return InteractionResult.PASS;
    }

    public boolean swapIO() {
        BlockPos blockPos = getBlockPos();
        MachineDefinition newDefinition = null;
        if (io.support(IO.IN)) {
            newDefinition = GTMachines.ITEM_EXPORT_BUS[this.getTier()];
        } else if (io.support(IO.OUT)) {
            newDefinition = GTMachines.ITEM_IMPORT_BUS[this.getTier()];
        }
        if (newDefinition == null) return false;

        BlockState newBlockState = newDefinition.getBlock().defaultBlockState();
        getLevel().setBlockAndUpdate(blockPos, newBlockState);

        if (getLevel().getBlockEntity(blockPos) instanceof ItemBusPartMachine newMachine) {
            // We don't set the circuit or distinct buses, since
            // that doesn't make sense on an output bus.
            // Furthermore, existing inventory items
            // and conveyors will drop to the floor on block override.
            newMachine.setFrontFacing(this.getFrontFacing());
            newMachine.setUpwardsFacing(this.getUpwardsFacing());
            newMachine.setPaintingColor(this.getPaintingColor());
        }
        return true;
    }

    //////////////////////////////////////
    // ********** GUI ***********//
    //////////////////////////////////////

    /**
     * Determines whether this definition may reuse the generic holder-scoped LDLib2 Item Bus page.
     */

    int getInventoryPageWidth() {
        return 18 * getRowSize() + 16;
    }

    int getInventoryPageHeight() {
        return 18 * getColumnSize() + 16;
    }

    private int getRowSize() {
        return getInventorySize() == 8 ? 4 : (int) Math.sqrt(getInventorySize());
    }

    private int getColumnSize() {
        return getInventorySize() == 8 ? 2 : (int) Math.sqrt(getInventorySize());
    }

    private GTItemSlotElement createInventorySlot(int index, int x, int y) {
        GTItemSlotElement slot = new GTItemSlotElement(getInventory().storage, index)
                .setCanPutItems(io.support(IO.IN))
                .setCanTakeItems(true)
                .setBackgroundTexture(GuiTextures.SLOT)
                .setIngredientIO(io.support(IO.IN) ? GTXEIHelper.input() : GTXEIHelper.output());
        return UITemplate.setBounds(slot, x, y, 18, 18);
    }

    /**
     * Captures the validated opening-scoped holder for all Item Bus page actions and contextual tabs.
     */

    @Override
    public UIElement createUIWidget(FancyMachineUIWidget shell) {
        int rowSize = getRowSize();
        int columnSize = getColumnSize();
        UIElement root = UITemplate.setBounds(new UIElement(), 0, 0,
                getInventoryPageWidth(), getInventoryPageHeight());
        UIElement container = UITemplate.setBounds(new UIElement(), 4, 4,
                18 * rowSize + 8, 18 * columnSize + 8);
        UITemplate.setBackgroundTexture(container, GuiTextures.BACKGROUND_INVERSE);

        int index = 0;
        for (int y = 0; y < columnSize; y++) {
            for (int x = 0; x < rowSize; x++) {
                container.addChild(createInventorySlot(index++, 4 + x * 18, 4 + y * 18));
            }
        }

        if (io == IO.OUT) {
            UIElement filterSlot = filterHandler.createFilterSlotUI(
                    71 + (18 * rowSize) / 2, 35 + 9 * rowSize);
            filterSlot.style(style -> style.tooltips(Component.translatable("cover.item_filter.title")));
            root.addChild(filterSlot);
        }
        root.addChild(container);
        return root;
    }

    @Override
    public int getPageWidth() {
        return ItemBusPartMachine.this.getInventoryPageWidth();
    }

    @Override
    public int getPageHeight() {
        return ItemBusPartMachine.this.getInventoryPageHeight();
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel configuratorPanel) {
        configuratorPanel.attachConfigurators(new WorkingEnabledConfigurator(
                ItemBusPartMachine.this));
        if (io != IO.IN) {
            return;
        }
        DistinctPartConfigurator.attachConfigurators(configuratorPanel, ItemBusPartMachine.this);
        if (isHasCircuitSlot() && isCircuitSlotEnabled()) {
            configuratorPanel.attachConfigurators(new CircuitFancyConfigurator(
                    ItemBusPartMachine.this));
        }
    }
}
