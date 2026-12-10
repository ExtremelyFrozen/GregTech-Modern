package com.modularmc.gtpm.api.capability;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.blockentity.ConfigCopyHelper;
import com.modularmc.gtpm.api.blockentity.ICopyable;
import com.modularmc.gtpm.api.blockentity.IGregtechBlockEntity;
import com.modularmc.gtpm.api.blockentity.ITickSubscription;
import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.api.cover.CoverDefinition;
import com.modularmc.gtpm.api.gui.factory.CoverUIHelper;
import com.modularmc.gtpm.api.gui.fancy.DirectionalCoverPanel;
import com.modularmc.gtpm.api.item.tool.ToolHelper;
import com.modularmc.gtpm.api.machine.TickableSubscription;
import com.modularmc.gtpm.api.registry.GTRegistries;
import com.modularmc.gtpm.api.sync_system.SyncFieldData;
import com.modularmc.gtpm.api.sync_system.managed.ISyncManaged;
import com.modularmc.gtpm.api.sync_system.rpc.RPCMethod;
import com.modularmc.gtpm.api.sync_system.rpc.RPCSender;
import com.modularmc.gtpm.api.transfer.fluid.IFluidHandlerModifiable;
import com.modularmc.gtpm.common.data.datacomponents.CoverConfigCopyData;
import com.modularmc.gtpm.common.item.behavior.CoverPlaceBehavior;
import com.modularmc.gtpm.utils.GTUtil;

import com.modularmc.mmclutils.utils.DirectionUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public interface ICoverable extends ITickSubscription, ISyncManaged, ICopyable {

    IGregtechBlockEntity getHolder();

    @RPCMethod
    default boolean placeDirectionalCover(RPCSender sender, Direction side) {
        var player = sender.asPlayer();
        var carried = player.containerMenu.getCarried();
        var definition = CoverPlaceBehavior.findCoverDefinition(carried);
        if (definition == null) return false;
        var previous = getCoverAtSide(side);
        if (previous == null) {
            if (!placeCoverOnSide(side, carried, definition, player)) return false;
            if (!player.isCreative()) carried.shrink(1);
        } else {
            if (carried.getCount() != 1 || ItemStack.isSameItemSameComponents(carried, previous.getPickItem()))
                return false;
            var replacement = definition.createCoverBehavior(this, side);
            if (!canPlaceCoverOnSide(definition, side) || !replacement.canAttach()) return false;
            var item = previous.getPickItem().copy();
            if (!replaceCoverOnSide(side, previous, replacement, carried, player)) return false;
            player.containerMenu.setCarried(item);
        }
        player.containerMenu.broadcastChanges();
        return true;
    }

    @RPCMethod
    default boolean removeDirectionalCover(RPCSender sender, Direction side) {
        var player = sender.asPlayer();
        if (!player.containerMenu.getCarried().isEmpty()) return false;
        var cover = getCoverAtSide(side);
        if (cover == null) return false;
        var item = cover.getPickItem().copy();
        if (!removeCover(false, side, player)) return false;
        player.containerMenu.setCarried(item);
        player.containerMenu.broadcastChanges();
        return true;
    }

    @RPCMethod
    default boolean openDirectionalCover(RPCSender sender, Direction side) {
        ServerPlayer player = sender.asPlayer();
        var cover = getCoverAtSide(side);
        return player != null && cover != null && CoverUIHelper.openFromDirection(cover, player);
    }

    @RPCMethod
    default boolean returnFromDirectionalCover(RPCSender sender, Direction side) {
        ServerPlayer player = sender.asPlayer();
        var cover = getCoverAtSide(side);
        return player != null && cover != null && CoverUIHelper.returnFromDirection(cover, player);
    }

    @RPCMethod
    default void restoreDirectionalCoverPage(RPCSender sender, int containerId, Direction side) {
        if (sender.isServer()) {
            GTPM.runOnClient(() -> () -> DirectionalCoverPanel.restorePage(containerId, getBlockPos(), side));
        }
    }

    @Override
    default ISyncManaged getParentSyncObject() {
        return getHolder();
    }

    default Level getLevel() {
        return getHolder().getLevel();
    }

    default BlockPos getBlockPos() {
        return getHolder().getBlockPos();
    }

    default BlockState getBlockState() {
        return getHolder().getBlockState();
    }

    default long getOffsetTimer() {
        return getHolder().getOffsetTimer();
    }

    default boolean isRemoved() {
        return getHolder().isRemoved();
    }

    default void notifyBlockUpdate() {
        getHolder().notifyBlockUpdate();
    }

    default void scheduleNeighborShapeUpdate() {
        getHolder().scheduleNeighborShapeUpdate();
    }

    @Nullable
    @Override
    default TickableSubscription subscribeServerTick(Runnable runnable) {
        return getHolder().subscribeServerTick(runnable);
    }

    @Override
    default void unsubscribe(@Nullable TickableSubscription current) {
        getHolder().unsubscribe(current);
    }

    boolean canPlaceCoverOnSide(CoverDefinition definition, Direction side);

    double getCoverPlateThickness();

    Direction getFrontFacing();

    boolean shouldRenderBackSide();

    IItemHandlerModifiable getItemHandlerCap(@Nullable Direction side, boolean useCoverCapability);

    IFluidHandlerModifiable getFluidHandlerCap(@Nullable Direction side, boolean useCoverCapability);

    /**
     * Internal method, do not call yourself.
     * <br>
     * Use {@link ICoverable#removeCover(boolean, Direction, Player)} and
     * {@link ICoverable#placeCoverOnSide(Direction, ItemStack, CoverDefinition, ServerPlayer)} instead
     *
     * @param coverBehavior the cover to set, or {@code null} to remove an existing cover
     * @param side          the side to set the cover for
     */
    @ApiStatus.Internal
    void setCoverAtSide(@Nullable CoverBehavior coverBehavior, Direction side);

    @Nullable
    CoverBehavior getCoverAtSide(Direction side);

    default boolean placeCoverOnSide(Direction side, ItemStack itemStack, CoverDefinition coverDefinition,
                                     @Nullable ServerPlayer player) {
        CoverBehavior coverBehavior = coverDefinition.createCoverBehavior(this, side);
        if (!canPlaceCoverOnSide(coverDefinition, side) || !coverBehavior.canAttach()) {
            return false;
        }
        if (getCoverAtSide(side) != null) {
            removeCover(side, player);
        }
        coverBehavior.onAttached(itemStack, player);
        coverBehavior.onLoad();
        setCoverAtSide(coverBehavior, side);
        notifyBlockUpdate();
        scheduleNeighborShapeUpdate();
        // TODO achievement
        // AdvancementTriggers.FIRST_COVER_PLACE.trigger((PlayerMP) player);
        return true;
    }

    /**
     * Replaces an expected cover with a replacement whose placement rules have already been validated.
     * <p>
     * This conditional exchange exists for slot-style interactions that must return the old cover separately instead
     * of dropping it. The caller must invoke {@link #canPlaceCoverOnSide(CoverDefinition, Direction)} and
     * {@link CoverBehavior#canAttach()} before this method. Their results are intentionally not recomputed after the
     * old cover is removed.
     *
     * @param side             side whose cover is exchanged
     * @param expectedCover    exact cover that was present during validation
     * @param replacementCover pre-created and pre-validated replacement behavior
     * @param itemStack        stack used to initialize the replacement behavior
     * @param player           player performing the exchange, or {@code null} for a non-player operation
     * @return {@code true} when the expected cover was still present and the exchange completed, otherwise
     *         {@code false} without changing cover state
     */
    @ApiStatus.Internal
    default boolean replaceCoverOnSide(Direction side, CoverBehavior expectedCover, CoverBehavior replacementCover,
                                       ItemStack itemStack, @Nullable ServerPlayer player) {
        if (replacementCover.coverHolder != this || replacementCover.attachedSide != side) {
            throw new IllegalArgumentException("Replacement cover belongs to a different holder or side.");
        }
        if (getCoverAtSide(side) != expectedCover) {
            return false;
        }
        if (!removeCover(false, side, player)) {
            throw new IllegalStateException("Expected cover could not be removed during a validated exchange.");
        }
        replacementCover.onAttached(itemStack, player);
        replacementCover.onLoad();
        setCoverAtSide(replacementCover, side);
        notifyBlockUpdate();
        scheduleNeighborShapeUpdate();
        return true;
    }

    default boolean removeCover(boolean dropItself, Direction side, @Nullable Player player) {
        CoverBehavior coverBehavior = getCoverAtSide(side);
        if (coverBehavior == null) {
            return false;
        }
        List<ItemStack> drops = coverBehavior.getAdditionalDrops();
        if (dropItself) {
            drops.add(coverBehavior.getPickItem());
        }
        coverBehavior.onRemoved();
        setCoverAtSide(null, side);
        for (ItemStack dropStack : drops) {
            if (player != null && player.getInventory().add(dropStack))
                continue;

            Block.popResource(getLevel(), getBlockPos(), dropStack);

        }
        notifyBlockUpdate();
        scheduleNeighborShapeUpdate();
        return true;
    }

    /**
     * Drop all attached covers on the ground
     */
    default void dropAllCovers() {
        for (Direction side : GTUtil.DIRECTIONS) {
            removeCover(side, null);
        }
    }

    default boolean removeCover(Direction side, @Nullable Player player) {
        return removeCover(true, side, player);
    }

    default List<CoverBehavior> getCovers() {
        return Arrays.stream(GTUtil.DIRECTIONS).map(this::getCoverAtSide).filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    default void onLoad() {
        for (CoverBehavior cover : getCovers()) {
            cover.onLoad();
        }
    }

    default void onUnload() {
        for (CoverBehavior cover : getCovers()) {
            cover.onUnload();
        }
    }

    default void onNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        for (CoverBehavior cover : getCovers()) {
            cover.onNeighborChanged(block, fromPos, isMoving);
        }
    }

    default boolean hasAnyCover() {
        for (Direction facing : GTUtil.DIRECTIONS) {
            if (getCoverAtSide(facing) != null) {
                return true;
            }
        }
        return false;
    }

    default boolean hasCover(Direction facing) {
        return getCoverAtSide(facing) != null;
    }

    default boolean isRemote() {
        return getLevel() == null ? GTPM.isClientThread() : getLevel().isClientSide;
    }

    default VoxelShape[] addCoverCollisionBoundingBox() {
        double plateThickness = getCoverPlateThickness();
        List<VoxelShape> shapes = new ArrayList<>();
        if (plateThickness > 0.0) {
            for (Direction side : GTUtil.DIRECTIONS) {
                if (getCoverAtSide(side) != null) {
                    var coverBox = getCoverPlateBox(side, plateThickness);
                    shapes.add(coverBox);
                }
            }
        }
        return shapes.toArray(VoxelShape[]::new);
    }

    static boolean doesCoverCollide(Direction side, List<VoxelShape> collisionBox, double plateThickness) {
        if (side == null) {
            return false;
        }

        if (plateThickness > 0.0) {
            var coverPlateBox = getCoverPlateBox(side, plateThickness);
            var aabbs = coverPlateBox.toAabbs();
            for (AABB aabb : aabbs) {
                if (Shapes.collide(side.getAxis(), aabb, collisionBox, plateThickness) < plateThickness) {
                    return true;
                }

            }
        }
        return false;
    }

    @Nullable
    static Direction rayTraceCoverableSide(ICoverable coverable, Player player) {
        HitResult rayTrace = ToolHelper.getPlayerDefaultRaytrace(player);
        if (rayTrace.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        return traceCoverSide((BlockHitResult) rayTrace);
    }

    default boolean hasDynamicCovers() {
        for (Direction face : GTUtil.DIRECTIONS) {
            CoverBehavior cover = this.getCoverAtSide(face);
            if (cover != null && cover.getDynamicRenderer().get() != null) return true;
        }
        return false;
    }

    @Nullable
    static Direction traceCoverSide(@Nullable BlockHitResult result) {
        return determineGridSideHit(result);
    }

    @Nullable
    static Direction determineGridSideHit(@Nullable BlockHitResult result) {
        if (result == null) return null;
        return DirectionUtils.gridSide(result.getDirection(),
                (float) (result.getLocation().x - result.getBlockPos().getX()),
                (float) (result.getLocation().y - result.getBlockPos().getY()),
                (float) (result.getLocation().z - result.getBlockPos().getZ()));
    }

    static VoxelShape getCoverPlateBox(Direction side, double plateThickness) {
        return switch (side) {
            case UP -> Shapes.box(0.0, 1.0 - plateThickness, 0.0, 1.0, 1.0, 1.0);
            case DOWN -> Shapes.box(0.0, 0.0, 0.0, 1.0, plateThickness, 1.0);
            case NORTH -> Shapes.box(0.0, 0.0, 0.0, 1.0, 1.0, plateThickness);
            case SOUTH -> Shapes.box(0.0, 0.0, 1.0 - plateThickness, 1.0, 1.0, 1.0);
            case WEST -> Shapes.box(0.0, 0.0, 0.0, plateThickness, 1.0, 1.0);
            case EAST -> Shapes.box(1.0 - plateThickness, 0.0, 0.0, 1.0, 1.0, 1.0);
        };
    }

    static boolean canPlaceCover(CoverDefinition coverDef, ICoverable coverable) {
        for (Direction facing : GTUtil.DIRECTIONS) {
            if (coverable.canPlaceCoverOnSide(coverDef, facing)) {
                var cover = coverDef.createCoverBehavior(coverable, facing);
                if (cover.canAttach()) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    default BlockState getBlockAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
                                          BlockState sourceState, BlockPos sourcePos) {
        if (hasCover(side)) {
            return getCoverAtSide(side).getAppearance(sourceState, sourcePos);
        }
        return null;
    }

    private @Nullable CoverConfigCopyData.Entry createCoverConfig(HolderLookup.Provider registries,
                                                                  @Nullable CoverBehavior cover) {
        if (cover == null) return null;
        return new CoverConfigCopyData.Entry(GTRegistries.COVERS.getKey(cover.coverDefinition),
                cover.getAttachItem(), cover.copyConfig(registries));
    }

    private void applyCoverConfig(ServerPlayer player, HolderLookup.Provider registries, Direction dir,
                                  CoverConfigCopyData.Entry entry) {
        ResourceLocation id = entry.id();
        var def = GTRegistries.COVERS.get(id);
        ItemStack stack = entry.attachItem().copy();
        if (def == null) return;

        placeCoverOnSide(dir, stack, def, player);

        CoverBehavior placedCover = getCoverAtSide(dir);
        if (placedCover != null && !entry.config().isEmpty()) {
            placedCover.pasteConfig(player, registries, entry.config());
        }
    }

    @Override
    default SyncFieldData copyConfig(HolderLookup.Provider registries) {
        Map<Direction, CoverConfigCopyData.Entry> covers = new EnumMap<>(Direction.class);
        for (Direction dir : GTUtil.DIRECTIONS) {
            CoverConfigCopyData.Entry entry = createCoverConfig(registries, getCoverAtSide(dir));
            if (entry != null) {
                covers.put(dir, entry);
            }
        }
        CoverConfigCopyData data = new CoverConfigCopyData(covers);
        if (data.isEmpty()) {
            return ICopyable.super.copyConfig(registries);
        }
        return ConfigCopyHelper.withFields(ICopyable.super.copyConfig(registries),
                fields -> fields.put(CoverConfigCopyData.KEY, CoverConfigCopyData.CODEC, data, registries));
    }

    @Override
    default void pasteConfig(ServerPlayer player, HolderLookup.Provider registries, SyncFieldData config) {
        for (Direction side : GTUtil.DIRECTIONS) {
            removeCover(side, player);
        }

        CoverConfigCopyData data = config.read(CoverConfigCopyData.KEY, CoverConfigCopyData.CODEC, registries);
        if (data != null) {
            for (Map.Entry<Direction, CoverConfigCopyData.Entry> entry : data.covers().entrySet()) {
                applyCoverConfig(player, registries, entry.getKey(), entry.getValue());
            }
        }
    }

    @Override
    default List<ItemStack> getItemsRequiredToPaste() {
        Map<Item, Integer> allDrops = new HashMap<>();
        List<ItemStack> rawDrops = new ArrayList<>();

        for (Direction side : GTUtil.DIRECTIONS) {
            var cover = getCoverAtSide(side);
            if (cover != null) rawDrops.add(cover.getAttachItem());
        }

        for (Direction side : GTUtil.DIRECTIONS) {
            var cover = getCoverAtSide(side);
            if (cover != null) rawDrops.addAll(cover.getAdditionalDrops());
        }

        for (var drop : rawDrops) {
            if (allDrops.containsKey(drop.getItem())) {
                allDrops.put(drop.getItem(), allDrops.get(drop.getItem()) + drop.getCount());
            } else {
                allDrops.put(drop.getItem(), drop.getCount());
            }
        }

        List<ItemStack> mergedStacks = new ArrayList<>();
        allDrops.forEach((k, v) -> mergedStacks.add(new ItemStack(k, v)));
        return mergedStacks;
    }
}
