package com.modularmc.gtpm.integration.ae2.machine;

import com.modularmc.gtpm.api.blockentity.BlockEntityCreationInfo;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.factory.MachineUIHolder;
import com.modularmc.gtpm.api.gui.fancy.ConfiguratorPanel;
import com.modularmc.gtpm.api.gui.fancy.FancyMachineUIWidget;
import com.modularmc.gtpm.api.gui.util.FluidContainerSlotInteraction;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.machine.MultiblockMachineDefinition;
import com.modularmc.gtpm.api.machine.TickableSubscription;
import com.modularmc.gtpm.api.machine.fancyconfigurator.ButtonConfigurator;
import com.modularmc.gtpm.api.machine.fancyconfigurator.CircuitFancyConfigurator;
import com.modularmc.gtpm.api.machine.fancyconfigurator.FancyInvConfigurator;
import com.modularmc.gtpm.api.machine.fancyconfigurator.FancyTankConfigurator;
import com.modularmc.gtpm.api.machine.feature.IDataStickInteractable;
import com.modularmc.gtpm.api.machine.multiblock.MultiblockControllerMachine;
import com.modularmc.gtpm.api.machine.trait.NotifiableFluidTank;
import com.modularmc.gtpm.api.machine.trait.NotifiableItemStackHandler;
import com.modularmc.gtpm.api.recipe.handler.RecipeHandlerList;
import com.modularmc.gtpm.api.recipe.ingredient.SizedIngredientExtensions;
import com.modularmc.gtpm.api.sync_system.ContextualFieldCodec;
import com.modularmc.gtpm.api.sync_system.ContextualFieldCodec.Context;
import com.modularmc.gtpm.api.sync_system.FieldCodecs;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.annotations.SyncToClient;
import com.modularmc.gtpm.api.sync_system.rpc.RPCMethod;
import com.modularmc.gtpm.api.sync_system.rpc.RPCSender;
import com.modularmc.gtpm.api.transfer.item.CustomItemStackHandler;
import com.modularmc.gtpm.common.data.GTDataComponents;
import com.modularmc.gtpm.common.data.machines.GTAEMachines;
import com.modularmc.gtpm.common.item.behavior.IntCircuitBehaviour;
import com.modularmc.gtpm.integration.ae2.gui.element.MEPatternBufferNameEditorElement;
import com.modularmc.gtpm.integration.ae2.gui.element.MEPatternBufferPageElement;
import com.modularmc.gtpm.integration.ae2.machine.trait.InternalSlotRecipeHandler;

import com.modularmc.mmclutils.api.inventory.FluidStackStrategy;
import com.modularmc.mmclutils.api.inventory.ItemStackStrategy;
import com.modularmc.mmclutils.utils.FluidUtils;
import com.modularmc.mmclutils.utils.ItemUtils;
import com.modularmc.mmclutils.utils.MathUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.*;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageHelper;
import appeng.crafting.pattern.EncodedPatternItem;
import appeng.helpers.patternprovider.PatternContainer;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.*;
import it.unimi.dsi.fastutil.objects.Object2LongOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.ExtensionMethod;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;
import org.jetbrains.annotations.VisibleForTesting;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@TransVariants(keyPrefix = "gui.gtpm",
               value = {
                       @Variant(id = "refund_all.desc",
                                source = "Return Stored Contents to AE2",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "将共享库存返还到AE2")),
                       @Variant(id = "share_inventory.desc.0",
                                source = "Shares inserted items with all patterns within buffer!",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "与总成内的所有样板共享物品！")),
                       @Variant(id = "share_inventory.desc.1",
                                source = "Allows powerful automation by storing catalysts",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "保存不消耗的催化剂，实现更高效的自动化")),
                       @Variant(id = "share_inventory.title",
                                source = "Shared Item Inventory",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "共享物品库存")),
                       @Variant(id = "share_tank.desc.0",
                                source = "Shares inserted fluids/gasses/etc. with all patterns within buffer!",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "与总成内的所有样板共享流体！")),
                       @Variant(id = "share_tank.title",
                                source = "Shared Tank Inventory",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "共享流体库存")),
               })
@ExtensionMethod(SizedIngredientExtensions.class)
public class MEPatternBufferPartMachine extends MEBusPartMachine
                                        implements ICraftingProvider, PatternContainer, IDataStickInteractable {

    protected static final int MAX_PATTERN_COUNT = 27;

    private final InternalInventory internalPatternInventory = new InternalInventory() {

        @Override
        public int size() {
            return MAX_PATTERN_COUNT;
        }

        @Override
        public ItemStack getStackInSlot(int slotIndex) {
            return patternInventory.getStackInSlot(slotIndex);
        }

        @Override
        public void setItemDirect(int slotIndex, ItemStack stack) {
            patternInventory.setStackInSlot(slotIndex, stack);
            patternInventory.onContentsChanged(slotIndex);
            onPatternChange(slotIndex);
        }
    };

    @Getter
    @SaveField
    @SyncToClient
    // Maybe an Expansion Option in the future? a bit redundant for rn. Maybe Packdevs want to add their own
    // version.
    private final CustomItemStackHandler patternInventory = new CustomItemStackHandler(MAX_PATTERN_COUNT);

    @Getter
    @SaveField
    protected final NotifiableItemStackHandler shareInventory;

    @Getter
    @SaveField
    protected final NotifiableFluidTank shareTank;

    @Getter
    @SaveField
    protected final InternalSlot[] internalInventory = new InternalSlot[MAX_PATTERN_COUNT];

    private final BiMap<IPatternDetails, InternalSlot> detailsSlotMap = HashBiMap.create(MAX_PATTERN_COUNT);

    @SyncToClient
    @SaveField
    @Getter
    private String customName = "";

    private boolean needPatternSync;

    @SaveField
    private final Set<BlockPos> proxies = new ObjectOpenHashSet<>();
    private final Set<MEPatternBufferProxyPartMachine> proxyMachines = new ReferenceOpenHashSet<>();

    @Getter
    protected final InternalSlotRecipeHandler internalRecipeHandler;

    @Nullable
    protected TickableSubscription updateSubs;

    public MEPatternBufferPartMachine(BlockEntityCreationInfo info) {
        super(info, IO.IN);
        patternInventory.setOnContentsChanged(() -> getSyncDataHolder().markClientSyncFieldDirty("patternInventory"));
        this.patternInventory.setFilter(stack -> stack.getItem() instanceof EncodedPatternItem<?>);
        for (int i = 0; i < this.internalInventory.length; i++) {
            this.internalInventory[i] = new InternalSlot();
        }
        getMainNode().addService(ICraftingProvider.class, this);
        this.shareInventory = attachTrait(new NotifiableItemStackHandler(9, IO.IN, IO.NONE));
        this.shareTank = attachTrait(new NotifiableFluidTank(9, 8 * FluidType.BUCKET_VOLUME, IO.IN, IO.NONE));
        this.internalRecipeHandler = new InternalSlotRecipeHandler(this, internalInventory);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!isRemote()) {
            for (int i = 0; i < patternInventory.getSlots(); i++) {
                var pattern = patternInventory.getStackInSlot(i);
                var patternDetails = PatternDetailsHelper.decodePattern(pattern, getLevel());
                if (patternDetails != null) {
                    this.detailsSlotMap.put(patternDetails, this.internalInventory[i]);
                }
            }
            needPatternSync = true;
        }
    }

    @Override
    public List<RecipeHandlerList> getRecipeHandlers() {
        return internalRecipeHandler.getSlotHandlers();
    }

    @Override
    public boolean isWorkingEnabled() {
        return true;
    }

    public void setCustomName(String newName) {
        if (customName.equals(newName)) {
            return;
        }
        customName = newName;
    }

    @Override
    public void setWorkingEnabled(boolean ignored) {}

    @Override
    public boolean isDistinct() {
        return true;
    }

    @Override
    public void setDistinct(boolean ignored) {}

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        this.updateSubscription();
    }

    protected void updateSubscription() {
        if (getMainNode().isOnline()) {
            updateSubs = subscribeServerTick(updateSubs, this::update);
        } else if (updateSubs != null) {
            updateSubs.unsubscribe();
            updateSubs = null;
        }
    }

    protected void update() {
        if (needPatternSync) {
            ICraftingProvider.requestUpdate(getMainNode());
            this.needPatternSync = false;
        }
    }

    public void addProxy(MEPatternBufferProxyPartMachine proxy) {
        proxies.add(proxy.getBlockPos());
        proxyMachines.add(proxy);
    }

    public void removeProxy(MEPatternBufferProxyPartMachine proxy) {
        proxies.remove(proxy.getBlockPos());
        proxyMachines.remove(proxy);
    }

    @UnmodifiableView
    public Set<MEPatternBufferProxyPartMachine> getProxies() {
        var level = getLevel();
        if (level == null) {
            return Collections.unmodifiableSet(proxyMachines);
        }
        Set<MEPatternBufferProxyPartMachine> resolvedProxies = new ReferenceOpenHashSet<>();
        Set<BlockPos> stalePositions = new ObjectOpenHashSet<>();
        for (var pos : List.copyOf(proxies)) {
            MetaMachine machine = MetaMachine.getMachine(level, pos);
            if (machine instanceof MEPatternBufferProxyPartMachine proxy) {
                if (proxy.getBuffer() == this) {
                    resolvedProxies.add(proxy);
                } else {
                    stalePositions.add(pos);
                }
            } else if (machine != null) {
                stalePositions.add(pos);
            }
        }
        proxies.removeAll(stalePositions);
        proxyMachines.clear();
        proxyMachines.addAll(resolvedProxies);
        return Collections.unmodifiableSet(proxyMachines);
    }

    private void refundAllContents() {
        for (InternalSlot internalSlot : internalInventory) {
            internalSlot.refund();
        }
    }

    @VisibleForTesting
    public void onPatternChange(int index) {
        if (isRemote()) return;

        // remove old if applicable
        var internalInv = internalInventory[index];
        var newPattern = patternInventory.getStackInSlot(index);
        var newPatternDetails = PatternDetailsHelper.decodePattern(newPattern, getLevel());
        var oldPatternDetails = detailsSlotMap.inverse().remove(internalInv);
        if (newPatternDetails != null) {
            detailsSlotMap.forcePut(newPatternDetails, internalInv);
        }
        if (oldPatternDetails != null && !oldPatternDetails.equals(newPatternDetails)) {
            internalInv.refund();
        }

        needPatternSync = true;
    }

    //////////////////////////////////////
    // ********** GUI ***********//
    //////////////////////////////////////

    public int getPageWidth() {
        return MEPatternBufferPageElement.WIDTH;
    }

    public int getPageHeight() {
        return MEPatternBufferPageElement.HEIGHT;
    }

    @RPCMethod
    public void setMEPatternBufferName(String name) {
        setCustomName(name);
    }

    @RPCMethod
    public void refundMEPatternBufferContents() {
        refundAllContents();
    }

    public int getMEPatternBufferShareTankCount() {
        return shareTank.getStorages().length;
    }

    @RPCMethod
    public void clickMEPatternBufferShareTank(RPCSender sender, int tankIndex, boolean shiftDown) {
        var player = sender.asPlayer();
        new FluidContainerSlotInteraction(shareTank.getStorages()[tankIndex], true, true)
                .click(player, shiftDown);
    }

    /**
     * Owns one menu opening's page-local state, holder, actions, and directional subpage.
     */

    @Override
    public List<IPatternDetails> getAvailablePatterns() {
        return detailsSlotMap.keySet().stream().toList();
    }

    @Override
    public boolean pushPattern(IPatternDetails patternDetails, KeyCounter[] inputHolder) {
        if (!isFormed() || !getMainNode().isActive() || !detailsSlotMap.containsKey(patternDetails) ||
                !checkInput(inputHolder)) {
            return false;
        }

        var slot = detailsSlotMap.get(patternDetails);
        if (slot != null) {
            slot.pushPattern(patternDetails, inputHolder);
            return true;
        }
        return false;
    }

    @Override
    public boolean isBusy() {
        return false;
    }

    private boolean checkInput(KeyCounter[] inputHolder) {
        for (KeyCounter input : inputHolder) {
            var illegal = input.keySet().stream()
                    .map(AEKey::getType)
                    .map(AEKeyType::getId)
                    .anyMatch(id -> !id.equals(AEKeyType.items().getId()) && !id.equals(AEKeyType.fluids().getId()));
            if (illegal) return false;
        }
        return true;
    }

    @Override
    public @Nullable IGrid getGrid() {
        return getMainNode().getGrid();
    }

    @Override
    public InternalInventory getTerminalPatternInventory() {
        return internalPatternInventory;
    }

    @Override
    public PatternContainerGroup getTerminalGroup() {
        // Has controller
        if (isFormed()) {
            MultiblockControllerMachine controller = getControllers().first();
            MultiblockMachineDefinition controllerDefinition = controller.getDefinition();
            // has customName
            if (!customName.isEmpty()) {
                return new PatternContainerGroup(
                        AEItemKey.of(controllerDefinition.asStack()),
                        Component.literal(customName),
                        Collections.emptyList());
            } else {
                ItemStack circuitStack = isHasCircuitSlot() ? circuitInventory.storage.getStackInSlot(0) :
                        ItemStack.EMPTY;
                int circuitConfiguration = circuitStack.isEmpty() ? -1 :
                        IntCircuitBehaviour.getCircuitConfiguration(circuitStack);

                Component groupName = circuitConfiguration != -1 ?
                        Component.translatable(controllerDefinition.getDescriptionId())
                                .append(" - " + circuitConfiguration) :
                        Component.translatable(controllerDefinition.getDescriptionId());

                return new PatternContainerGroup(
                        AEItemKey.of(controllerDefinition.asStack()), groupName, Collections.emptyList());
            }
        } else {
            if (!customName.isEmpty()) {
                return new PatternContainerGroup(
                        AEItemKey.of(GTAEMachines.ME_PATTERN_BUFFER.getItem()),
                        Component.literal(customName),
                        Collections.emptyList());
            } else {
                return new PatternContainerGroup(
                        AEItemKey.of(GTAEMachines.ME_PATTERN_BUFFER.getItem()),
                        GTAEMachines.ME_PATTERN_BUFFER.get().getDefinition().getItem().getDescription(),
                        Collections.emptyList());
            }
        }
    }

    @Override
    public void onMachineDestroyed() {
        super.onMachineDestroyed();
        patternInventory.dropInventoryInWorld(getLevel(), getBlockPos());
    }

    @Override
    public InteractionResult onDataStickShiftUse(Player player, ItemStack dataStick) {
        dataStick.set(GTDataComponents.DATA_COPY_POS, getBlockPos());
        return InteractionResult.SUCCESS;
    }

    public record BufferData(Object2LongMap<ItemStack> items, Object2LongMap<FluidStack> fluids) {}

    public BufferData mergeInternalSlots() {
        var items = new Object2LongOpenCustomHashMap<>(ItemStackStrategy.comparingAllButCount());
        var fluids = new Object2LongOpenHashMap<FluidStack>();
        for (InternalSlot slot : internalInventory) {
            slot.itemInventory.object2LongEntrySet().fastForEach(e -> items.addTo(e.getKey(), e.getLongValue()));
            slot.fluidInventory.object2LongEntrySet().fastForEach(e -> fluids.addTo(e.getKey(), e.getLongValue()));
        }
        return new BufferData(items, fluids);
    }

    public class InternalSlot {

        static {
            ContextualFieldCodec<InternalSlot> codec = InternalSlot::codec;
            FieldCodecs.registerContextual(InternalSlot.class, codec);
        }

        /** Decodes both inventories before replacing the live slot and invalidates its cached views once. */
        public static Codec<InternalSlot> codec(Context<InternalSlot> context) {
            return RecordCodecBuilder.create(instance -> instance.group(
                    amountCodec(ItemStack.OPTIONAL_CODEC).listOf().fieldOf("items")
                            .forGetter((InternalSlot slot) -> slot.itemInventory.object2LongEntrySet().stream()
                                    .map(entry -> Pair.of(entry.getKey(), entry.getLongValue())).toList()),
                    amountCodec(FluidStack.OPTIONAL_CODEC).listOf().fieldOf("fluids")
                            .forGetter((InternalSlot slot) -> slot.fluidInventory.object2LongEntrySet().stream()
                                    .map(entry -> Pair.of(entry.getKey(), entry.getLongValue())).toList()))
                    .apply(instance, (items, fluids) -> {
                        InternalSlot slot = Objects.requireNonNull(context.currentValue(),
                                "Pattern buffer internal slot must be initialized");
                        slot.itemInventory.clear();
                        for (Pair<ItemStack, Long> item : items) {
                            slot.itemInventory.put(item.getFirst(), item.getSecond().longValue());
                        }
                        slot.fluidInventory.clear();
                        for (Pair<FluidStack, Long> fluid : fluids) {
                            slot.fluidInventory.put(fluid.getFirst(), fluid.getSecond().longValue());
                        }
                        slot.onContentsChanged();
                        return slot;
                    }));
        }

        private static <T> Codec<Pair<T, Long>> amountCodec(Codec<T> stackCodec) {
            return RecordCodecBuilder.create(instance -> instance.group(
                    stackCodec.fieldOf("stack").forGetter(Pair<T, Long>::getFirst),
                    Codec.LONG.fieldOf("amount").forGetter(Pair<T, Long>::getSecond))
                    .apply(instance, Pair::of));
        }

        @Getter
        @Setter
        private Runnable onContentsChanged = () -> {};

        private final Object2LongOpenCustomHashMap<ItemStack> itemInventory = new Object2LongOpenCustomHashMap<>(
                ItemStackStrategy.comparingAllButCount());
        private final Object2LongOpenCustomHashMap<FluidStack> fluidInventory = new Object2LongOpenCustomHashMap<>(
                FluidStackStrategy.comparingAllButAmount());
        private @Nullable List<ItemStack> itemStacks = null;
        private @Nullable List<FluidStack> fluidStacks = null;

        public InternalSlot() {}

        public boolean isItemEmpty() {
            return itemInventory.isEmpty();
        }

        public boolean isFluidEmpty() {
            return fluidInventory.isEmpty();
        }

        public Object2LongOpenCustomHashMap<ItemStack> getItemInventoryForSerialization() {
            return itemInventory;
        }

        public Object2LongOpenCustomHashMap<FluidStack> getFluidInventoryForSerialization() {
            return fluidInventory;
        }

        public void onContentsChanged() {
            itemStacks = null;
            fluidStacks = null;
            onContentsChanged.run();
        }

        private void add(AEKey what, long amount) {
            if (amount <= 0L) return;
            if (what instanceof AEItemKey itemKey) {
                var stack = itemKey.toStack();
                itemInventory.addTo(stack, amount);
            } else if (what instanceof AEFluidKey fluidKey) {
                var stack = fluidKey.toStack(1);
                fluidInventory.addTo(stack, amount);
            }
        }

        public List<ItemStack> getItems() {
            if (itemStacks == null) {
                var stacks = new ObjectArrayList<ItemStack>(itemInventory.size());
                for (var entries = itemInventory.object2LongEntrySet().fastIterator(); entries.hasNext();) {
                    var entry = entries.next();
                    stacks.addAll(ItemUtils.split(entry.getKey(), entry.getLongValue(), Integer.MAX_VALUE));
                }
                itemStacks = stacks;
            }
            return itemStacks;
        }

        public List<FluidStack> getFluids() {
            if (fluidStacks == null) {
                var stacks = new ObjectArrayList<FluidStack>(fluidInventory.size());
                for (var entries = fluidInventory.object2LongEntrySet().fastIterator(); entries.hasNext();) {
                    var entry = entries.next();
                    stacks.addAll(FluidUtils.split(entry.getKey(), entry.getLongValue()));
                }
                fluidStacks = stacks;
            }
            return fluidStacks;
        }

        public void refund() {
            var network = getMainNode().getGrid();
            if (network != null) {
                MEStorage networkInv = network.getStorageService().getInventory();
                var energy = network.getEnergyService();

                for (var it = itemInventory.object2LongEntrySet().iterator(); it.hasNext();) {
                    var entry = it.next();
                    var stack = entry.getKey();
                    var count = entry.getLongValue();
                    if (stack.isEmpty() || count == 0) {
                        it.remove();
                        continue;
                    }

                    var key = AEItemKey.of(stack);
                    if (key == null) continue;

                    long inserted = StorageHelper.poweredInsert(energy, networkInv, key, count, actionSource);
                    if (inserted > 0) {
                        count -= inserted;
                        if (count == 0) it.remove();
                        else entry.setValue(count);
                    }
                }

                for (var it = fluidInventory.object2LongEntrySet().iterator(); it.hasNext();) {
                    var entry = it.next();
                    var stack = entry.getKey();
                    var amount = entry.getLongValue();
                    if (stack.isEmpty() || amount == 0) {
                        it.remove();
                        continue;
                    }

                    var key = AEFluidKey.of(stack);
                    if (key == null) continue;

                    long inserted = StorageHelper.poweredInsert(energy, networkInv, key, amount, actionSource);
                    if (inserted > 0) {
                        amount -= inserted;
                        if (amount == 0) it.remove();
                        else entry.setValue(amount);
                    }
                }
                onContentsChanged();
            }
        }

        public void pushPattern(IPatternDetails patternDetails, KeyCounter[] inputHolder) {
            patternDetails.pushInputsToExternalInventory(inputHolder, this::add);
            onContentsChanged();
        }

        public List<SizedIngredient> handleItemInternal(List<SizedIngredient> left, boolean simulate) {
            boolean changed = false;
            for (var it = left.listIterator(); it.hasNext();) {
                var ingredient = it.next();
                if (ingredient.ingredient().hasNoItems()) {
                    it.remove();
                    continue;
                }

                var items = ingredient.getItems();
                if (items.length == 0 || items[0].isEmpty()) {
                    it.remove();
                    continue;
                }

                int amount = items[0].getCount();
                for (var it2 = itemInventory.object2LongEntrySet().iterator(); it2.hasNext();) {
                    var entry = it2.next();
                    var stack = entry.getKey();
                    var count = entry.getLongValue();
                    if (stack.isEmpty() || count == 0) {
                        it2.remove();
                        continue;
                    }
                    if (!ingredient.test(stack)) continue;
                    int extracted = Math.min(MathUtils.saturatedCast(count), amount);
                    if (!simulate && extracted > 0) {
                        changed = true;
                        count -= extracted;
                        if (count == 0) it2.remove();
                        else entry.setValue(count);
                    }
                    amount -= extracted;

                    if (amount <= 0) {
                        it.remove();
                        break;
                    }
                }

                if (amount > 0) {
                    it.set(ingredient.copyWithCount(amount));
                }
            }
            if (changed) onContentsChanged();
            return left;
        }

        public List<SizedFluidIngredient> handleFluidInternal(List<SizedFluidIngredient> left,
                                                              boolean simulate) {
            boolean changed = false;
            for (var it = left.listIterator(); it.hasNext();) {
                var ingredient = it.next();
                if (ingredient.ingredient().hasNoFluids()) {
                    it.remove();
                    continue;
                }

                var fluids = ingredient.getFluids();
                if (fluids.length == 0 || fluids[0].isEmpty()) {
                    it.remove();
                    continue;
                }

                int amount = fluids[0].getAmount();
                for (var it2 = fluidInventory.object2LongEntrySet().iterator(); it2.hasNext();) {
                    var entry = it2.next();
                    var stack = entry.getKey();
                    var count = entry.getLongValue();
                    if (stack.isEmpty() || count == 0) {
                        it2.remove();
                        continue;
                    }
                    if (!ingredient.test(stack)) continue;
                    int extracted = Math.min(MathUtils.saturatedCast(count), amount);
                    if (!simulate && extracted > 0) {
                        changed = true;
                        count -= extracted;
                        if (count == 0) it2.remove();
                        else entry.setValue(count);
                    }
                    amount -= extracted;

                    if (amount <= 0) {
                        it.remove();
                        break;
                    }
                }

                if (amount > 0) {
                    it.set(ingredient.copyWithAmount(amount));
                }
            }

            if (changed) onContentsChanged();
            return left;
        }
    }

    @Override
    public UIElement createUIWidget(FancyMachineUIWidget shell) {
        Player player = shell.getOpeningPlayer();
        MachineUIHolder holder = shell.getHolder(this);
        return new MEPatternBufferPageElement(MEPatternBufferPartMachine.this, player.level(), holder);
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel configuratorPanel) {
        Player player = configuratorPanel.getPlayer();

        configuratorPanel.attachConfigurators(new ButtonConfigurator(
                GuiTextures.group(GuiTextures.BUTTON, GuiTextures.REFUND_OVERLAY), event -> {
                    if (player.level().isClientSide()) {
                        rpcToServer("refundMEPatternBufferContents");
                    }
                }).setTooltips(List.of(Component.translatable("gui.gtpm.refund_all.desc"))));
        if (isHasCircuitSlot() && isCircuitSlotEnabled()) {
            configuratorPanel.attachConfigurators(new CircuitFancyConfigurator(
                    MEPatternBufferPartMachine.this));
        }
        configuratorPanel.attachConfigurators(new FancyInvConfigurator(
                shareInventory.storage, Component.translatable("gui.gtpm.share_inventory.title"))
                .setTooltips(List.of(
                        Component.translatable("gui.gtpm.share_inventory.desc.0"),
                        Component.translatable("gui.gtpm.share_inventory.desc.1"))));
        configuratorPanel.attachConfigurators(new FancyTankConfigurator(
                shareTank.getStorages(), Component.translatable("gui.gtpm.share_tank.title"))
                .setTankClickHandler((tankIndex, event) -> {
                    if (!player.level().isClientSide() ||
                            FluidUtil.getFluidHandler(player.containerMenu.getCarried()).isEmpty()) {
                        return false;
                    }
                    rpcToServer("clickMEPatternBufferShareTank", tankIndex, event.isShiftDown());
                    return true;
                })
                .setTooltips(List.of(
                        Component.translatable("gui.gtpm.share_tank.desc.0"),
                        Component.translatable("gui.gtpm.share_inventory.desc.1"))));
        configuratorPanel.attachConfigurators(MEPatternBufferNameEditorElement.createConfigurator(this));
    }
}
