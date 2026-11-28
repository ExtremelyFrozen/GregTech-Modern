package com.modularmc.gtpm.api.machine;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.block.MetaMachineBlock;
import com.modularmc.gtpm.api.block.property.GTBlockStateProperties;
import com.modularmc.gtpm.api.blockentity.BlockEntityCreationInfo;
import com.modularmc.gtpm.api.blockentity.ConfigCopyHelper;
import com.modularmc.gtpm.api.blockentity.ICopyable;
import com.modularmc.gtpm.api.blockentity.IGregtechBlockEntity;
import com.modularmc.gtpm.api.blockentity.IPaintable;
import com.modularmc.gtpm.api.capability.GTCapabilityHelper;
import com.modularmc.gtpm.api.capability.IControllable;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.api.data.RotationState;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.fancy.IFancyTooltip;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.item.tool.GTToolType;
import com.modularmc.gtpm.api.item.tool.GridHighlightTexture;
import com.modularmc.gtpm.api.item.tool.IToolGridHighlight;
import com.modularmc.gtpm.api.item.tool.ToolHelper;
import com.modularmc.gtpm.api.machine.feature.*;
import com.modularmc.gtpm.api.machine.feature.multiblock.IMultiPart;
import com.modularmc.gtpm.api.machine.property.GTMachineModelProperties;
import com.modularmc.gtpm.api.machine.trait.MachineTrait;
import com.modularmc.gtpm.api.machine.trait.MachineTraitHolder;
import com.modularmc.gtpm.api.machine.trait.MachineTraitType;
import com.modularmc.gtpm.api.machine.trait.feature.IFrontFacingTrait;
import com.modularmc.gtpm.api.machine.trait.feature.IInteractionTrait;
import com.modularmc.gtpm.api.machine.trait.feature.IRenderingTrait;
import com.modularmc.gtpm.api.misc.*;
import com.modularmc.gtpm.api.multiblock.util.RelativeDirection;
import com.modularmc.gtpm.api.sync_system.SyncDataHolder;
import com.modularmc.gtpm.api.sync_system.SyncFieldData;
import com.modularmc.gtpm.api.sync_system.annotations.RerenderOnChanged;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.annotations.SyncToClient;
import com.modularmc.gtpm.api.sync_system.managed.ManagedSyncBlockEntity;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.api.transfer.fluid.IFluidHandlerModifiable;
import com.modularmc.gtpm.client.model.IBlockEntityRendererBakedModel;
import com.modularmc.gtpm.client.model.machine.MachineRenderState;
import com.modularmc.gtpm.client.util.RenderUtil;
import com.modularmc.gtpm.common.cover.FluidFilterCover;
import com.modularmc.gtpm.common.cover.ItemFilterCover;
import com.modularmc.gtpm.common.cover.data.ManualIOMode;
import com.modularmc.gtpm.common.data.GTDataComponents;
import com.modularmc.gtpm.common.data.item.GTItemAbilities;
import com.modularmc.gtpm.common.item.behavior.IntCircuitBehaviour;
import com.modularmc.gtpm.common.item.behavior.MachineConfigCopyBehaviour;
import com.modularmc.gtpm.common.machine.owner.MachineOwner;
import com.modularmc.gtpm.common.machine.owner.PlayerOwner;
import com.modularmc.gtpm.common.machine.trait.AutoOutputTrait;
import com.modularmc.gtpm.common.network.packets.PacketRPCBlockEntity;
import com.modularmc.gtpm.utils.ExtendedUseOnContext;
import com.modularmc.gtpm.utils.GTStringUtils;
import com.modularmc.gtpm.utils.GTUtil;
import com.modularmc.gtpm.utils.data.TagCompatibilityFixer;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.utils.virtuallevel.DummyWorld;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.AccessLevel;
import lombok.Getter;
import org.jetbrains.annotations.*;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

@TransVariants(keyPrefix = "gtpm",
               value = {
                       @Variant(id = "gui.chunkmode.disabled.0",
                                source = "Chunk Mode Disabled: Click to Enable.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "区块模式§c禁用§r：单击启用。")),
                       @Variant(id = "gui.chunkmode.disabled.1",
                                source = "§7Switching requires an idle machine.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7切换需要机器待机。")),
                       @Variant(id = "gui.chunkmode.enabled.0",
                                source = "Chunk Mode Enabled: Click to Disable.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "区块模式§a启用§r：单击禁用。")),
                       @Variant(id = "gui.chunkmode.enabled.1",
                                source = "§7Switching requires an idle machine.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7切换需要机器待机。")),
                       @Variant(id = "gui.output_setting.title",
                                source = "Output Settings",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "输出设置")),
                       @Variant(id = "gui.output_setting.tooltips.0",
                                source = "left-click to tune the item auto output",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "左键单击以自动输出物品")),
                       @Variant(id = "gui.output_setting.tooltips.1",
                                source = "right-click to tune the fluid auto output.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "右键单击以自动输出流体")),
                       @Variant(id = "gui.silktouch.disabled.0",
                                source = "Silk Touch Disabled: Click to Enable.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "精准采集已禁用：单击启用。")),
                       @Variant(id = "gui.silktouch.disabled.1",
                                source = "§7Switching requires an idle machine.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7切换需要机器待机。")),
                       @Variant(id = "gui.silktouch.enabled.0",
                                source = "Silk Touch Enabled: Click to Disable.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "精准采集已启用：单击禁用。")),
                       @Variant(id = "gui.silktouch.enabled.1",
                                source = "§7Switching requires an idle machine.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7切换需要机器待机。")),
                       @Variant(id = "gui.toggle_view.disabled",
                                source = "Toggle View (Fluids)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "切换视图（流体）")),
                       @Variant(id = "gui.toggle_view.enabled",
                                source = "Toggle View (Items)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "切换视图（物品）")),
                       @Variant(id = "machine.muffle.off",
                                source = "Sound Muffling: Disabled",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "静音：已禁用")),
                       @Variant(id = "machine.muffle.on",
                                source = "Sound Muffling: Enabled",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "静音：已启用")),
               })
public class MetaMachine extends ManagedSyncBlockEntity implements IGregtechBlockEntity, IToolGridHighlight,
                         IFancyTooltip, IPaintable, IMachineFeature, ICopyable {

    @Getter
    protected final SyncDataHolder syncDataHolder = new SyncDataHolder(this);

    @Getter
    @SaveField
    @SyncToClient
    @Nullable
    private UUID ownerUUID;

    @Getter
    @SyncToClient
    @SaveField(nbtKey = "cover")
    protected final MachineCoverContainer coverContainer;

    @Getter
    @SaveField
    @SyncToClient
    @RerenderOnChanged
    private int paintingColor = -1;

    @Getter
    @SaveField
    @SyncToClient
    @RerenderOnChanged
    private MachineRenderState renderState;
    @Getter(value = AccessLevel.PROTECTED)
    private final long offset = GTValues.RNG.nextInt(20);

    @Getter
    @SaveField
    @SyncToClient
    protected final MachineTraitHolder traitHolder;

    private final List<TickableSubscription> serverTicks;
    private final List<TickableSubscription> waitingToAdd;

    public MetaMachine(BlockEntityCreationInfo info) {
        super(info);
        this.renderState = getDefinition().defaultRenderState();
        this.traitHolder = new MachineTraitHolder(this);
        this.coverContainer = attachTrait(new MachineCoverContainer(this));
        this.serverTicks = new ArrayList<>();
        this.waitingToAdd = new ArrayList<>();
    }

    @Override
    public SyncDataHolder getRootStorage() {
        return syncDataHolder;
    }

    @Override
    public PacketRPCBlockEntity createRPCPacket(byte[] data) {
        return new PacketRPCBlockEntity(this, data);
    }

    @Override
    public ServerLevel getServerLevel() {
        return (ServerLevel) getLevel();
    }

    @Override
    public ChunkPos getTrackingPos() {
        return new ChunkPos(getBlockPos());
    }

    //////////////////////////////////////
    // ***** Machine Lifecycle ******//
    //////////////////////////////////////

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        TagCompatibilityFixer.fixMachineAutoOutputTag(tag);
        super.loadAdditional(tag, registries);
    }

    /**
     * Called when this machine is loaded.<br>
     * On the server side, the entire world may not be loaded when this method is called.<br>
     * On the client side, this method is called before this machine's data has been received.<br>
     * To schedule code to run on the first full world tick, see {@link #scheduleForNextServerTick(Runnable)}
     */
    @MustBeInvokedByOverriders
    public void onLoad() {
        getAllTraits().forEach(MachineTrait::onMachineLoad);

        // update the painted model property if the machine is painted
        MachineRenderState renderState = getRenderState();
        if (renderState.hasProperty(GTMachineModelProperties.IS_PAINTED) &&
                this.isPainted() != renderState.getValue(GTMachineModelProperties.IS_PAINTED)) {
            setRenderState(renderState.setValue(GTMachineModelProperties.IS_PAINTED, this.isPainted()));
        }

        // Force model data refresh on client when BlockEntity finishes loading,
        // in case the chunk was rendered before this BlockEntity was available
        if (isRemote()) {
            scheduleRenderUpdate();
        }
    }

    /**
     * Schedules a callback to be executed on the next server tick. Only works on the server-side. <br>
     * Should be called from methods such as {@link #onLoad()}, when the world may not be fully loaded.
     *
     * @param runnable The callback to execute
     */
    public final void scheduleForNextServerTick(Runnable runnable) {
        if (getLevel() instanceof ServerLevel serverLevel) {
            serverLevel.getServer().tell(new TickTask(0, runnable));
        }
    }

    @Override
    public final void setRemoved() {
        super.setRemoved();
        onUnload();
    }

    @Override
    public final void clearRemoved() {
        super.clearRemoved();
        onLoad();
    }

    @MustBeInvokedByOverriders
    public void onUnload() {
        getAllTraits().forEach(MachineTrait::onMachineUnload);

        for (TickableSubscription serverTick : serverTicks) {
            serverTick.unsubscribe();
        }
        serverTicks.clear();
    }

    public void onMachinePlaced(@Nullable LivingEntity player, ItemStack stack) {
        if (player instanceof ServerPlayer sPlayer) {
            ownerUUID = sPlayer.getUUID();
        }
    }

    public void onMachineDestroyed() {
        getAllTraits().forEach(MachineTrait::onMachineDestroyed);
    }

    public void modifyDrops(List<ItemStack> drops) {}

    /**
     * Applies item stack component data when this machine is placed.
     *
     * @param componentInput Component Input
     */
    protected void applyImplicitComponents(DataComponentInput componentInput) {
        if (getLevel() == null) return;

        SyncFieldData itemData = componentInput.get(GTDataComponents.ITEM_DATA);
        if (itemData != null && !itemData.isEmpty()) {
            syncDataHolder.deserializeItemFieldData(getLevel().registryAccess(), itemData);
        }
    }

    /**
     * Saves this machine's data to item stack components.
     *
     * @param components Component Builder
     */
    public void collectImplicitComponents(DataComponentMap.Builder components) {
        if (getLevel() == null) return;

        SyncFieldData itemData = syncDataHolder.serializeToItemFieldData(getLevel().registryAccess());
        if (!itemData.isEmpty()) {
            components.set(GTDataComponents.ITEM_DATA, itemData);
        }
    }

    //////////////////////////////////////
    // ***** Tickable Manager ****//
    //////////////////////////////////////

    /**
     * For initialization. To get level and property fields after auto sync, you can subscribe it in {@link #onLoad()}
     * event.
     */
    @Nullable
    public TickableSubscription subscribeServerTick(Runnable runnable) {
        if (!isRemote()) {
            var subscription = new TickableSubscription(runnable);
            waitingToAdd.add(subscription);
            return subscription;
        } else if (getLevel() instanceof DummyWorld) {
            var subscription = new TickableSubscription(runnable);
            waitingToAdd.add(subscription);
            return subscription;
        }
        return null;
    }

    public void unsubscribe(@Nullable TickableSubscription current) {
        if (current != null) {
            current.unsubscribe();
        }
    }

    public final void serverTick() {
        super.serverTick();
        executeTick();
    }

    public boolean isFirstDummyWorldTick = true;

    @OnlyIn(Dist.CLIENT)
    public void clientTick() {
        if (getLevel() instanceof DummyWorld) {
            if (isFirstDummyWorldTick) {
                isFirstDummyWorldTick = false;
                onLoad();
            }
            executeTick();
        }
    }

    private void executeTick() {
        if (!waitingToAdd.isEmpty()) {
            serverTicks.addAll(waitingToAdd);
            waitingToAdd.clear();
        }

        for (var iter = serverTicks.iterator(); iter.hasNext();) {
            var tickable = iter.next();
            if (tickable.isStillSubscribed()) {
                tickable.run();
            }
            if (isRemoved()) break;
            if (!tickable.isStillSubscribed()) {
                iter.remove();
            }
        }
    }

    //////////////////////////////////////
    // ******* Machine Traits *******//
    //////////////////////////////////////

    /**
     * @return An unmodifiable list of all traits attached to this machine.
     */
    public @Unmodifiable List<MachineTrait> getAllTraits() {
        return traitHolder.getAllTraits();
    }

    /**
     * Returns traits in stable attachment order for client-to-server sync target identities.
     */
    public @Unmodifiable List<MachineTrait> getSyncTraits() {
        return traitHolder.getSyncTraits();
    }

    /**
     * Attaches a trait to this machine, with the default trait callback priority of 1.
     *
     * @param trait The trait to attach
     * @return The attached trait
     */
    public <T extends MachineTrait> T attachTrait(T trait) {
        return traitHolder.attachTrait(trait);
    }

    /**
     * Attaches a trait to this machine.
     *
     * @param trait            The trait to attach
     * @param callbackPriority The trait's callback priority. Traits with a higher priority will have their events fired
     *                         first, which may prevent traits with a lower priority from handling some events.
     * @return The attached trait
     */
    public <T extends MachineTrait> T attachTrait(T trait, int callbackPriority) {
        return traitHolder.attachTrait(trait, callbackPriority);
    }

    /**
     * Registers a trait with data to be saved or synced to the client.
     * Do not register a persistent trait and also store that trait as a syncable machine field, otherwise the trait
     * data will be duplicated. Use only one sync method.
     *
     * @param traitName Unique identifier for this trait.
     * @param trait     The trait to register
     */
    public void attachPersistentTrait(String traitName, MachineTrait trait) {
        traitHolder.attachTrait(trait);
        traitHolder.registerPersistentTrait(traitName, trait);
    }

    /**
     * Gets a trait registered by {@code registerPersistentTrait}
     *
     * @param traitName the unique identifier for the trait
     * @return the trait, or null if not present
     */
    public @Nullable <T extends MachineTrait> T getPersistentTrait(String traitName) {
        return traitHolder.getPersistentTrait(traitName);
    }

    /**
     * Gets the first trait (trait with highest priority) of a specified type
     *
     * @param type The trait type to get
     * @return The trait, or null if no traits of the given type are present.
     */
    public <T extends MachineTrait> @Nullable T getTrait(MachineTraitType<T> type) {
        return traitHolder.getTrait(type);
    }

    /**
     * Gets the first trait (trait with highest priority) of a specified type
     *
     * @param type The trait type to get
     * @return An optional result containing the trait if present.
     */
    public <T extends MachineTrait> Optional<T> getTraitOptional(MachineTraitType<T> type) {
        return Optional.ofNullable(getTrait(type));
    }

    /**
     * Get all traits with the specified type.
     *
     * @return An unmodifiable list containing all traits of the specified type.
     */
    public <T extends MachineTrait> @Unmodifiable List<T> getTraits(MachineTraitType<T> type) {
        return traitHolder.getTraits(type);
    }

    //////////////////////////////////////
    // ******* Interaction *******//
    //////////////////////////////////////

    /**
     * Called when a player clicks this machine with a tool
     *
     * @return SUCCESS / CONSUME (will damage tool) / FAIL if something happened, so tools will get damaged and
     *         animations will be played
     */
    public final Pair<@Nullable GTToolType, InteractionResult> onToolClick(ExtendedUseOnContext context) {
        // the side hit from the machine grid
        var player = context.getPlayer();
        if (player == null) return Pair.of(null, InteractionResult.PASS);

        var toolType = context.getToolType();

        Pair<@Nullable GTToolType, InteractionResult> result = null;

        // Prioritize covers
        CoverBehavior cover = getCoverContainer().getCoverAtSide(context.getGridSide());
        if (cover != null) {
            result = cover.onToolClick(context);
            if (result.getSecond() != InteractionResult.PASS) return result;

            if (toolType.contains(GTToolType.CROWBAR)) {
                getCoverContainer().removeCover(context.getGridSide(), player);
                return Pair.of(GTToolType.CROWBAR, InteractionResult.sidedSuccess(isRemote()));
            }
        }

        if (toolType.contains(GTToolType.SCREWDRIVER)) {
            result = Pair.of(GTToolType.SCREWDRIVER, onScrewdriverClick(context));
        } else if (toolType.contains(GTToolType.SOFT_MALLET)) {
            result = Pair.of(GTToolType.SOFT_MALLET, onSoftMalletClick(context));
        } else if (toolType.contains(GTToolType.WRENCH)) {
            result = Pair.of(GTToolType.WRENCH, onWrenchClick(context));
        } else if (toolType.contains(GTToolType.CROWBAR)) {
            result = Pair.of(GTToolType.CROWBAR, onCrowbarClick(context));
        } else if (toolType.contains(GTToolType.HARD_HAMMER)) {
            result = Pair.of(GTToolType.HARD_HAMMER, onHardHammerClick(context));
        }

        if (result != null && result.getSecond() != InteractionResult.PASS) return result;

        for (var trait : getAllTraits()) {
            if (trait instanceof IInteractionTrait interactionTrait) {
                var r = interactionTrait.onToolClick(context);
                if (r.getSecond() != InteractionResult.PASS) return r;
            }
        }

        return result != null ? result : Pair.of(null, InteractionResult.PASS);
    }

    protected InteractionResult onHardHammerClick(ExtendedUseOnContext context) {
        if (!context.getItemInHand().canPerformAction(GTItemAbilities.HAMMER_MUTE)) {
            return InteractionResult.PASS;
        }
        if (this instanceof IMufflableMachine mufflableMachine) {
            if (!isRemote()) {
                mufflableMachine.setMuffled(!mufflableMachine.isMuffled());
                context.getPlayer().sendSystemMessage(Component.translatable(mufflableMachine.isMuffled() ?
                        "gtpm.machine.muffle.on" : "gtpm.machine.muffle.off"));
            }
            return InteractionResult.sidedSuccess(isRemote());
        }
        return InteractionResult.PASS;
    }

    protected InteractionResult onCrowbarClick(ExtendedUseOnContext context) {
        return InteractionResult.PASS;
    }

    protected InteractionResult onWrenchClick(ExtendedUseOnContext context) {
        var player = context.getPlayer();
        var gridSide = context.getGridSide();
        if (gridSide == getFrontFacing() && allowExtendedFacing()) {
            setUpwardsFacing(player.isShiftKeyDown() ? getUpwardsFacing().getCounterClockWise() :
                    getUpwardsFacing().getClockWise());
            return InteractionResult.sidedSuccess(isRemote());
        }
        if (player.isShiftKeyDown()) {
            if (gridSide == getFrontFacing() || !isFacingValid(gridSide)) {
                return InteractionResult.FAIL;
            }
            setFrontFacing(gridSide);
            return InteractionResult.sidedSuccess(isRemote());
        }
        return InteractionResult.PASS;
    }

    protected InteractionResult onSoftMalletClick(ExtendedUseOnContext context) {
        var controllable = GTCapabilityHelper.getControllable(getLevel(), getBlockPos(), context.getGridSide());
        if (controllable == null) return InteractionResult.PASS;
        if (!context.getItemInHand().canPerformAction(GTItemAbilities.MALLET_PAUSE)) {
            return InteractionResult.PASS;
        }
        if (!isRemote()) {
            controllable.setWorkingEnabled(!controllable.isWorkingEnabled());
            context.getPlayer().sendSystemMessage(Component.translatable(controllable.isWorkingEnabled() ?
                    "behaviour.soft_hammer.enabled" : "behaviour.soft_hammer.disabled_cycle"));
        }
        return InteractionResult.sidedSuccess(getLevel().isClientSide);
    }

    protected InteractionResult onScrewdriverClick(ExtendedUseOnContext context) {
        if (isRemote()) return InteractionResult.SUCCESS;
        return InteractionResult.PASS;
    }

    /**
     * Called when a machine is right clicked with an item.
     */
    public InteractionResult onUseWithItem(ExtendedUseOnContext context) {
        var types = context.getToolType();
        var itemStack = context.getItemInHand();
        var player = context.getPlayer();
        if (!types.isEmpty() && ToolHelper.canUse(itemStack) || types.isEmpty() && player.isShiftKeyDown()) {
            var result = onToolClick(context);
            if (result.getSecond() == InteractionResult.CONSUME && player instanceof ServerPlayer serverPlayer) {
                ToolHelper.playToolSound(result.getFirst(), serverPlayer);

                if (!serverPlayer.isCreative()) {
                    ToolHelper.damageItem(itemStack, serverPlayer, 1);
                }
            }
            if (result.getSecond() != InteractionResult.PASS) return result.getSecond();
        }
        return InteractionResult.PASS;
    }

    /**
     * Called when a machine is right clicked without an item.
     */
    public InteractionResult onUse(ExtendedUseOnContext context) {
        if (context.getPlayer().isShiftKeyDown()) {
            var cover = coverContainer.getCoverAtSide(context.getClickedFace());
            if (cover != null) cover.onScrewdriverClick(context);
        }

        for (var trait : getAllTraits()) {
            if (trait instanceof IInteractionTrait interactionTrait) {
                InteractionResult result = interactionTrait.onUse(context);
                if (result != InteractionResult.PASS) return result;
            }
        }
        return InteractionResult.PASS;
    }

    /**
     * Called when a machine is left clicked.
     *
     * @return true to cancel the click event, false to continue processing
     */
    public boolean onLeftClick(Player player, InteractionHand hand, @Nullable Direction face) {
        return false;
    }

    //////////////////////////////////////
    // ********** MISC ***********//
    //////////////////////////////////////

    @Nullable
    public static MetaMachine getMachine(BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof MetaMachine m) {
            return m;
        }
        return null;
    }

    public void notifyBlockUpdate() {
        if (getLevel() != null) {
            getLevel().updateNeighborsAt(getBlockPos(), getLevel().getBlockState(getBlockPos()).getBlock());
        }
    }

    public @UnknownNullability Level getLevel() {
        return super.getLevel();
    }

    public void setOwnerUUID(UUID uuid) {
        ownerUUID = uuid;
        syncDataHolder.markClientSyncFieldDirty("ownerUUID");
    }

    @Override
    public boolean triggerEvent(int id, int para) {
        if (id == 1) { // chunk re render
            if (level != null && level.isClientSide) {
                scheduleRenderUpdate();
            }
            return true;
        }
        return false;
    }

    public void setRenderState(MachineRenderState renderState) {
        this.renderState = renderState;
        if (level != null && !level.isClientSide) {
            syncDataHolder.markClientSyncFieldDirty("renderState");
        }
        scheduleRenderUpdate();
    }

    public void setPaintingColor(int color) {
        if (color == this.paintingColor) return;

        this.paintingColor = color;
        syncDataHolder.markClientSyncFieldDirty("paintingColor");
        this.onPaintingColorChanged(color);

        MachineRenderState renderState = getRenderState();
        if (renderState.hasProperty(GTMachineModelProperties.IS_PAINTED)) {
            setRenderState(renderState.setValue(GTMachineModelProperties.IS_PAINTED, this.isPainted()));
        }
    }

    public void onPaintingColorChanged(int color) {}

    @Override
    public boolean shouldRenderGrid(Player player, BlockPos pos, BlockState state, ItemStack held,
                                    Set<GTToolType> toolTypes) {
        if (toolTypes.contains(GTToolType.WRENCH) || held.canPerformAction(GTItemAbilities.WRENCH_ROTATE)) {
            return true;
        }

        for (var trait : getAllTraits()) {
            if (trait instanceof IRenderingTrait renderingTrait) {
                var result = renderingTrait.shouldRenderGridOverlay(player, pos, state, held, toolTypes);
                if (result) return true;
            }
        }

        return false;
    }

    @Override
    public @Nullable GridHighlightTexture sideTips(Player player, BlockPos pos, BlockState state,
                                                   Set<GTToolType> toolTypes, ItemStack held, Direction side) {
        if (toolTypes.contains(GTToolType.WRENCH) || held.canPerformAction(GTItemAbilities.WRENCH_ROTATE)) {
            if (!player.isShiftKeyDown()) {
                if (isFacingValid(side) || (allowExtendedFacing() && hasFrontFacing() && side == getFrontFacing())) {
                    return GridHighlightTexture.TOOL_FRONT_FACING_ROTATION;
                }
            }
        } else if (toolTypes.contains(GTToolType.SOFT_MALLET) || held.canPerformAction(GTItemAbilities.MALLET_PAUSE)) {
            if (this instanceof IControllable controllable) {
                return controllable.isWorkingEnabled() ? GridHighlightTexture.TOOL_START :
                        GridHighlightTexture.TOOL_PAUSE;
            }
        } else if (toolTypes.contains(GTToolType.HARD_HAMMER) || held.canPerformAction(GTItemAbilities.HAMMER_MUTE)) {
            if (this instanceof IMufflableMachine mufflableMachine) {
                return mufflableMachine.isMuffled() ? GridHighlightTexture.TOOL_SOUND :
                        GridHighlightTexture.TOOL_MUTE;
            }
        }

        for (var trait : getAllTraits()) {
            if (trait instanceof IRenderingTrait renderingTrait) {
                var result = renderingTrait.getGridOverlayIcon(player, pos, state, toolTypes, held, side);
                if (result != null) return result;
            }
        }

        return null;
    }

    public void addDebugOverlayText(Consumer<String> lines) {
        lines.accept(ChatFormatting.UNDERLINE + "Targeted Machine: ");
        lines.accept(this.getDefinition().getId().toString());

        // add render state info
        MachineRenderState renderState = this.getRenderState();
        for (var property : renderState.getValues().entrySet()) {
            lines.accept(GTStringUtils.getPropertyValueString(property));
        }
    }

    public MachineDefinition getDefinition() {
        if (getBlockState().getBlock() instanceof MetaMachineBlock machineBlock) {
            return machineBlock.getDefinition();
        } else {
            throw new IllegalStateException(
                    "MetaMachine created for an incompatible block: " + getBlockState().getBlock());
        }
    }

    public RotationState getRotationState() {
        return getDefinition().getRotationState();
    }

    /**
     * Called to obtain list of AxisAlignedBB used for collision testing, highlight rendering
     * and ray tracing this meta tile entity's block in world
     */
    public void addCollisionBoundingBox(List<VoxelShape> collisionList) {
        collisionList.add(Shapes.block());
    }

    public static Direction getFrontFacing(@Nullable MetaMachine machine) {
        return machine == null ? Direction.NORTH : machine.getFrontFacing();
    }

    public Direction getFrontFacing() {
        return getRotationState() == RotationState.NONE ? Direction.NORTH :
                getBlockState().getValue(getRotationState().property);
    }

    public final boolean hasFrontFacing() {
        return getRotationState() != RotationState.NONE;
    }

    public boolean isFacingValid(Direction facing) {
        if (hasFrontFacing() && facing == getFrontFacing()) return false;

        for (var trait : getAllTraits()) {
            if (trait instanceof IFrontFacingTrait modifyFacingTrait) {
                if (!modifyFacingTrait.isValidFrontFace(facing)) return false;
            }
        }

        return getRotationState().test(facing);
    }

    public void setFrontFacing(Direction facing) {
        var oldFacing = getFrontFacing();

        if (allowExtendedFacing()) {
            var newUpwardsFacing = RelativeDirection.simulateAxisRotation(facing, oldFacing, getUpwardsFacing());
            setUpwardsFacing(newUpwardsFacing);
        }

        var blockState = getBlockState();
        if (isFacingValid(facing)) {
            getLevel().setBlockAndUpdate(getBlockPos(), blockState.setValue(getRotationState().property, facing));
        }

        if (getLevel() != null && !getLevel().isClientSide) {
            notifyBlockUpdate();
        }
    }

    @MustBeInvokedByOverriders
    public void updateModelData(ModelData.Builder builder) {
        for (MachineTrait trait : getAllTraits()) {
            if (trait instanceof IRenderingTrait renderingTrait) renderingTrait.updateModelData(builder);
        }
    }

    @Override
    public ModelData getModelData() {
        ModelData.Builder data = super.getModelData().derive();
        updateModelData(data);
        return data.build();
    }

    public Direction getUpwardsFacing() {
        return this.allowExtendedFacing() ? this.getBlockState().getValue(GTBlockStateProperties.UPWARDS_FACING) :
                Direction.NORTH;
    }

    public void setUpwardsFacing(Direction upwardsFacing) {
        if (!getDefinition().isAllowExtendedFacing()) {
            return;
        }
        if (upwardsFacing.getAxis() == Direction.Axis.Y) {
            GTPM.LOGGER.error("Tried to set upwards facing to invalid facing {}! Skipping", upwardsFacing);
            return;
        }
        var blockState = getBlockState();
        if (blockState.getBlock() instanceof MetaMachineBlock &&
                blockState.getValue(GTBlockStateProperties.UPWARDS_FACING) != upwardsFacing) {
            getLevel().setBlockAndUpdate(getBlockPos(),
                    blockState.setValue(GTBlockStateProperties.UPWARDS_FACING, upwardsFacing));
            if (getLevel() != null && !getLevel().isClientSide) {
                notifyBlockUpdate();
            }
        }
    }

    public void onRotated(Direction oldFacing, Direction newFacing) {}

    public boolean allowExtendedFacing() {
        return getDefinition().isAllowExtendedFacing();
    }

    public int tintColor(int index) {
        // index < -100 => emission if shimmer is installed.
        if (index == 1 || index == -111) {
            return getRealColor();
        }
        return -1;
    }

    public void onNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        getAllTraits().forEach(t -> t.onMachineNeighborChanged(block, fromPos, isMoving));
    }

    public void animateTick(RandomSource random) {}

    public BlockState getBlockAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
                                         @Nullable BlockState sourceState, @Nullable BlockPos sourcePos) {
        var appearance = getCoverContainer().getBlockAppearance(state, level, pos, side, sourceState, sourcePos);
        if (appearance != null) return appearance;
        if (this instanceof IMultiPart part && part.isFormed()) {
            appearance = part.getFormedAppearance(sourceState, sourcePos, side);
            if (appearance != null) return appearance;
        }
        return getDefinition().getAppearance().get();
    }

    public final long getOffsetTimer() {
        if (getLevel() == null) return getOffset();
        else if (getLevel().isClientSide()) return GTValues.CLIENT_TIME + getOffset();

        var server = getLevel().getServer();
        if (server == null) return getOffset();
        return server.getTickCount() + getOffset();
    }

    @Override
    public boolean isRemote() {
        return IGregtechBlockEntity.super.isRemote();
    }

    ////////////////////////////////
    // ***** Redstone Signals ****//
    ////////////////////////////////

    public int getOutputSignal(@Nullable Direction side) {
        if (side == null) return 0;

        // For some reason, Minecraft requests the output signal from the opposite side...
        CoverBehavior cover = getCoverContainer().getCoverAtSide(side.getOpposite());
        if (cover == null) return 0;

        return cover.getRedstoneSignalOutput();
    }

    public int getOutputDirectSignal(@Nullable Direction side) {
        // IDK what this does but MC wants it
        return 0;
    }

    public int getAnalogOutputSignal() {
        return 0;
    }

    public boolean canConnectRedstone(Direction side) {
        // For some reason, Minecraft requests the output signal from the opposite side...
        CoverBehavior cover = getCoverContainer().getCoverAtSide(side);
        if (cover == null) return false;

        return cover.canConnectRedstone();
    }

    //////////////////////////////////////
    // ****** Ownership ********//
    //////////////////////////////////////

    public @Nullable MachineOwner getOwner() {
        return MachineOwner.getOwner(ownerUUID);
    }

    public @Nullable PlayerOwner getPlayerOwner() {
        return MachineOwner.getPlayerOwner(ownerUUID);
    }

    //////////////////////////////////////
    // ****** Capability ********//
    //////////////////////////////////////

    public Predicate<ItemStack> getItemCapFilter(@Nullable Direction side, IO io) {
        if (side != null) {
            var cover = getCoverContainer().getCoverAtSide(side);
            if (cover instanceof ItemFilterCover filterCover) {
                if (!filterCover.getFilterMode().filters(io)) {
                    if (filterCover.getAllowFlow() == ManualIOMode.DISABLED) {
                        return item -> false;
                    }
                    if (filterCover.getAllowFlow() == ManualIOMode.UNFILTERED) {
                        return item -> true;
                    }
                }
                return filterCover.getItemFilter();
            }
        }
        return item -> true;
    }

    public Predicate<FluidStack> getFluidCapFilter(@Nullable Direction side, IO io) {
        if (side != null) {
            var cover = getCoverContainer().getCoverAtSide(side);
            if (cover instanceof FluidFilterCover filterCover) {
                if (!filterCover.getFilterMode().filters(io)) {
                    if (filterCover.getAllowFlow() == ManualIOMode.DISABLED) {
                        return fluid -> false;
                    }
                    if (filterCover.getAllowFlow() == ManualIOMode.UNFILTERED) {
                        return fluid -> true;
                    }
                }
                return filterCover.getFluidFilter();
            }
        }
        return fluid -> true;
    }

    @Nullable
    public IItemHandlerModifiable getItemHandlerCap(@Nullable Direction side, boolean useCoverCapability) {
        var list = getAllTraits().stream()
                .filter(IItemHandlerModifiable.class::isInstance)
                .filter(t -> t.hasCapability(side))
                .map(IItemHandlerModifiable.class::cast)
                .toList();

        if (list.isEmpty()) return null;

        var io = IO.BOTH;
        var autoOutputTrait = getTrait(AutoOutputTrait.TYPE);
        if (side != null && autoOutputTrait != null && autoOutputTrait.getItemOutputDirection() == side &&
                !autoOutputTrait.allowsItemInputFromOutputSide()) {
            io = IO.OUT;
        }

        IOFilteredInvWrapper handlerList = new IOFilteredInvWrapper(list, io,
                getItemCapFilter(side, IO.IN), getItemCapFilter(side, IO.OUT));
        if (!useCoverCapability || side == null) return handlerList;

        CoverBehavior cover = getCoverContainer().getCoverAtSide(side);
        return cover != null ? cover.getItemHandlerCap(handlerList) : handlerList;
    }

    @Nullable
    public IFluidHandlerModifiable getFluidHandlerCap(@Nullable Direction side, boolean useCoverCapability) {
        var list = getAllTraits().stream()
                .filter(IFluidHandler.class::isInstance)
                .filter(t -> t.hasCapability(side))
                .map(IFluidHandler.class::cast)
                .toList();

        if (list.isEmpty()) return null;

        var io = IO.BOTH;
        var autoOutputTrait = getTrait(AutoOutputTrait.TYPE);
        if (side != null && autoOutputTrait != null && autoOutputTrait.getFluidOutputDirection() == side &&
                !autoOutputTrait.allowsFluidInputFromOutputSide()) {
            io = IO.OUT;
        }

        IOFluidHandlerList handlerList = new IOFluidHandlerList(list, io, getFluidCapFilter(side, IO.IN),
                getFluidCapFilter(side, IO.OUT));
        if (!useCoverCapability || side == null) return handlerList;

        CoverBehavior cover = getCoverContainer().getCoverAtSide(side);
        return cover != null ? cover.getFluidHandlerCap(handlerList) : handlerList;
    }

    //////////////////////////////////////
    // ******** GUI *********//
    //////////////////////////////////////
    @Override
    public IGuiTexture getFancyTooltipIcon() {
        return GuiTextures.INFO_ICON;
    }

    @Override
    public final List<Component> getFancyTooltip() {
        var tooltips = new ObjectArrayList<Component>();
        onAddFancyInformationTooltip(tooltips);
        return tooltips;
    }

    @Override
    public boolean showFancyTooltip() {
        return !getFancyTooltip().isEmpty();
    }

    public void onAddFancyInformationTooltip(List<Component> tooltips) {
        getDefinition().appendTooltips(new TipSpec.Context(getDefinition().asStack(), this, GTUtil.isShiftDown()),
                tooltips);
        String mainKey = String.format("%s.machine.%s.tooltip", getDefinition().getId().getNamespace(),
                getDefinition().getId().getPath());
        if (Language.getInstance().has(mainKey)) {
            tooltips.addFirst(Component.translatable(mainKey));
        }
    }

    @Override
    public int getDefaultPaintingColor() {
        return getDefinition().getDefaultPaintingColor();
    }

    @SuppressWarnings("unchecked")
    @OnlyIn(Dist.CLIENT)
    public AABB getRenderBoundingBox() {
        BakedModel model = RenderUtil.getModelForState(this.getBlockState());

        if (model instanceof IBlockEntityRendererBakedModel<?> modelWithBER) {
            if (modelWithBER.getBlockEntityType() == this.getType()) {
                return ((IBlockEntityRendererBakedModel<MetaMachine>) modelWithBER)
                        .getRenderBoundingBox(this);
            }
        }
        return AABB.encapsulatingFullBlocks(worldPosition.offset(-1, 0, -1), worldPosition.offset(2, 2, 2));
    }

    private static final String COVER = "cover";
    private static final String FACING_DIR = "front_facing";
    private static final String ITEM_OUTPUT_SIDE = "output_direction_item";
    private static final String ITEM_AUTO_OUTPUT = "item_auto_output";
    private static final String ALLOW_ITEM_IN_FROM_OUT = "allow_input_from_output_item";
    private static final String FLUID_OUTPUT_SIDE = "output_direction_fluid";
    private static final String FLUID_AUTO_OUTPUT = "fluid_auto_output";
    private static final String ALLOW_FLUID_IN_FROM_OUT = "allow_input_from_output_fluid";
    private static final String MUFFLED = "muffled";
    private static final String CIRCUIT = "circuit_config";

    @Override
    public SyncFieldData copyConfig(HolderLookup.Provider registries) {
        SyncFieldData config = ConfigCopyHelper.withFields(ICopyable.super.copyConfig(registries), fields -> fields
                .put(SyncFieldData.key(FACING_DIR),
                        MachineConfigCopyBehaviour.directionToString(getFrontFacing())));

        var outputTrait = getTrait(AutoOutputTrait.TYPE);
        if (outputTrait != null && outputTrait.supportsAutoOutputItems() &&
                outputTrait.getItemOutputDirection() != null) {
            config = ConfigCopyHelper.withFields(config, fields -> fields
                    .put(SyncFieldData.key(ITEM_OUTPUT_SIDE),
                            MachineConfigCopyBehaviour.directionToString(outputTrait.getItemOutputDirection()))
                    .put(SyncFieldData.key(ITEM_AUTO_OUTPUT),
                            outputTrait.isAutoOutputItems())
                    .put(SyncFieldData.key(ALLOW_ITEM_IN_FROM_OUT),
                            outputTrait.allowsItemInputFromOutputSide()));
        }

        if (outputTrait != null && outputTrait.supportsAutoOutputFluids() &&
                outputTrait.getFluidOutputDirection() != null) {
            config = ConfigCopyHelper.withFields(config, fields -> fields
                    .put(SyncFieldData.key(FLUID_OUTPUT_SIDE),
                            MachineConfigCopyBehaviour.directionToString(outputTrait.getFluidOutputDirection()))
                    .put(SyncFieldData.key(FLUID_AUTO_OUTPUT),
                            outputTrait.isAutoOutputFluids())
                    .put(SyncFieldData.key(ALLOW_FLUID_IN_FROM_OUT),
                            outputTrait.allowsFluidInputFromOutputSide()));
        }

        if (this instanceof IMufflableMachine mufflableMachine) {
            config = ConfigCopyHelper.withFields(config, fields -> fields
                    .put(SyncFieldData.key(MUFFLED),
                            mufflableMachine.isMuffled()));
        }

        if (this instanceof IHasCircuitSlot circuitMachine) {
            var circuit = IntCircuitBehaviour
                    .getCircuitConfiguration(circuitMachine.getCircuitInventory().getStackInSlot(0));
            if (circuitMachine.isCircuitSlotEnabled() && circuit != 0) {
                config = ConfigCopyHelper.withFields(config, fields -> fields
                        .put(SyncFieldData.key(CIRCUIT),
                                circuit));
            }
        }

        return ConfigCopyHelper.merge(config, getCoverContainer().copyConfig(registries));
    }

    @Override
    public void pasteConfig(ServerPlayer player, HolderLookup.Provider registries, SyncFieldData config) {
        var outputTrait = getTrait(AutoOutputTrait.TYPE);
        if (outputTrait != null) {
            if (ConfigCopyHelper.contains(config, ITEM_OUTPUT_SIDE)) {
                outputTrait.setItemOutputDirection(
                        MachineConfigCopyBehaviour
                                .stringToDirection(ConfigCopyHelper.getString(config, ITEM_OUTPUT_SIDE)));
            }
            if (ConfigCopyHelper.contains(config, ITEM_AUTO_OUTPUT)) {
                outputTrait.setAllowAutoOutputItems(ConfigCopyHelper.getBoolean(config, ITEM_AUTO_OUTPUT));
            }
            if (ConfigCopyHelper.contains(config, ALLOW_ITEM_IN_FROM_OUT)) {
                outputTrait
                        .setAllowItemInputFromOutputSide(ConfigCopyHelper.getBoolean(config, ALLOW_ITEM_IN_FROM_OUT));
            }
            if (ConfigCopyHelper.contains(config, FLUID_OUTPUT_SIDE)) {
                outputTrait.setFluidOutputDirection(
                        MachineConfigCopyBehaviour
                                .stringToDirection(ConfigCopyHelper.getString(config, FLUID_OUTPUT_SIDE)));
            }
            if (ConfigCopyHelper.contains(config, FLUID_AUTO_OUTPUT)) {
                outputTrait.setAllowAutoOutputFluids(ConfigCopyHelper.getBoolean(config, FLUID_AUTO_OUTPUT));
            }
            if (ConfigCopyHelper.contains(config, ALLOW_FLUID_IN_FROM_OUT)) {
                outputTrait
                        .setAllowFluidInputFromOutputSide(ConfigCopyHelper.getBoolean(config, ALLOW_FLUID_IN_FROM_OUT));
            }
        }

        Direction facingDir = Direction.byName(ConfigCopyHelper.getString(config, FACING_DIR));
        if (facingDir != null) {
            setFrontFacing(facingDir);
        }

        if (this instanceof IMufflableMachine mufflableMachine && ConfigCopyHelper.contains(config, MUFFLED)) {
            mufflableMachine.setMuffled(ConfigCopyHelper.getBoolean(config, MUFFLED));
        }

        if (this instanceof IHasCircuitSlot circuitMachine && ConfigCopyHelper.contains(config, CIRCUIT)) {
            circuitMachine.getCircuitInventory().setStackInSlot(0,
                    IntCircuitBehaviour.stack(ConfigCopyHelper.getInt(config, CIRCUIT)));
        }

        getCoverContainer().pasteConfig(player, registries, config);
    }

    @Override
    public List<ItemStack> getItemsRequiredToPaste() {
        return coverContainer.getItemsRequiredToPaste();
    }
}
