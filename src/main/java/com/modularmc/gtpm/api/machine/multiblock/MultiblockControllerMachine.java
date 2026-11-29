package com.modularmc.gtpm.api.machine.multiblock;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.block.MetaMachineBlock;
import com.modularmc.gtpm.api.block.property.GTBlockStateProperties;
import com.modularmc.gtpm.api.blockentity.BlockEntityCreationInfo;
import com.modularmc.gtpm.api.gui.factory.MachineUIHolder;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.machine.MultiblockMachineDefinition;
import com.modularmc.gtpm.api.machine.feature.multiblock.IMultiPart;
import com.modularmc.gtpm.api.machine.property.GTMachineModelProperties;
import com.modularmc.gtpm.api.machine.trait.multiblock.MultiblockMachineTrait;
import com.modularmc.gtpm.api.multiblock.MultiblockState;
import com.modularmc.gtpm.api.multiblock.MultiblockWorldSavedData;
import com.modularmc.gtpm.api.multiblock.autobuild.BuildProblem;
import com.modularmc.gtpm.api.multiblock.autobuild.batch.BatchRequest;
import com.modularmc.gtpm.api.multiblock.autobuild.batch.BatchResult;
import com.modularmc.gtpm.api.multiblock.autobuild.batch.StructureResult;
import com.modularmc.gtpm.api.multiblock.autobuild.plan.BatchPlan;
import com.modularmc.gtpm.api.multiblock.autobuild.plan.BatchPlanner;
import com.modularmc.gtpm.api.multiblock.error.PatternStringError;
import com.modularmc.gtpm.api.multiblock.index.ChunkStructureAccess;
import com.modularmc.gtpm.api.multiblock.pattern.match.MultiBlockPattern;
import com.modularmc.gtpm.api.sync_system.annotations.ClientFieldChangeListener;
import com.modularmc.gtpm.api.sync_system.annotations.RerenderOnChanged;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.annotations.SyncToClient;
import com.modularmc.gtpm.api.sync_system.rpc.RPCMethod;
import com.modularmc.gtpm.api.sync_system.rpc.RPCSender;
import com.modularmc.gtpm.client.model.machine.MachineRenderState;
import com.modularmc.gtpm.client.renderer.MultiblockInWorldPreviewRenderer;
import com.modularmc.gtpm.common.machine.multiblock.part.ParallelHatchPartMachine;
import com.modularmc.gtpm.config.GTPMConfigHolder;
import com.modularmc.gtpm.data.pattern.StructurePatternRegistry;
import com.modularmc.gtpm.utils.ExtendedUseOnContext;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIContainerMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@TransVariants(keyPrefix = "gtpm.multiblock",
               value = {
                       @Variant(id = "autobuild.planning_failed",
                                source = "Automatic-build planning failed.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "自动搭建规划失败。")),
                       @Variant(id = "pattern.error.constraint",
                                source = "§cMultiblock structure constraints are not satisfied§r",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§c多方块结构未满足匹配约束§r")),
               })
@NullMarked
public class MultiblockControllerMachine extends MetaMachine {

    public static final String DEFAULT_STRUCTURE = "main";

    private final Map<String, MultiblockState> multiblockStates = new LinkedHashMap<>();
    @SyncToClient
    @RerenderOnChanged
    private final Map<String, Boolean> formedStructures = new LinkedHashMap<>();
    private final Map<String, List<IMultiPart>> structureParts = new LinkedHashMap<>();
    private final List<IMultiPart> parts = new ArrayList<>();
    private @Nullable MultiblockState checkedPatternState;
    private boolean checkedPatternMatched;
    private @Nullable String committingStructure;
    private @Nullable ParallelHatchPartMachine parallelHatch = null;
    @SyncToClient
    private @Nullable BlockPos parallelHatchPos;
    @Getter
    @SyncToClient
    @RerenderOnChanged
    private BlockPos[] partPositions = new BlockPos[0];

    /**
     * Whether the main multiblock structure is formed.
     * <br>
     * NOTE: even machine is formed, it doesn't mean to workable!
     * Its parts maybe invalid due to chunk unload.
     */
    @Getter
    @SaveField
    @SyncToClient
    @RerenderOnChanged
    protected boolean isFormed;

    public enum StructureCheckStatus {
        IDLE,
        CHECKING
    }

    @Getter
    @SyncToClient
    private StructureCheckStatus structureCheckStatus = StructureCheckStatus.IDLE;

    public void setStructureCheckStatus(StructureCheckStatus status) {
        if (structureCheckStatus == status) return;
        structureCheckStatus = status;
        syncDataHolder.markClientSyncFieldDirty("structureCheckStatus");
    }

    @Getter
    @SaveField
    @SyncToClient
    protected boolean isFlipped;

    public MultiblockControllerMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    //////////////////////////////////////
    // *** Multiblock Lifecycle ***//
    //////////////////////////////////////

    @Override
    public void onLoad() {
        super.onLoad();
        if (getLevel() instanceof ServerLevel serverLevel) {
            MultiblockWorldSavedData.getOrCreate(serverLevel).registerController(this);
        }
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (getLevel() instanceof ServerLevel serverLevel) {
            var data = MultiblockWorldSavedData.getOrCreate(serverLevel);
            data.unregisterController(this);
            for (var state : multiblockStates.values()) data.removeMapping(state);
        }
    }

    /**
     * Called when a named structure is formed, have to be called after {@link #checkPattern(String)}.
     * (server-side / fake scene only)
     * <br>
     * Trigger points:
     * <br>
     * 1 - Blocks in structure changed but still formed.
     * <br>
     * 2 - Literally, structure formed.
     */
    public void formStructure(String structureName) {
        structureName = validateStructureName(structureName);
        setStructureFormed(structureName, true);

        MultiblockState state = getMultiblockState(structureName);
        List<IMultiPart> newParts = new ArrayList<>();
        Set<IMultiPart> set = state.getFacts().getOrDefault("parts", Collections.emptySet());
        for (IMultiPart part : set) {
            if (shouldAddPartToController(part)) {
                newParts.add(part);
            }
        }
        newParts.sort(getPartSorter());
        replaceStructureParts(structureName, newParts);
        for (var part : newParts) {
            boolean alreadyAttached = part.hasController(getBlockPos(), structureName);
            part.addedToController(this, structureName);
            if (!alreadyAttached) notifyPartDependency(part);
        }
        rebuildParts();

        for (var trait : getAllTraits()) {
            if (trait instanceof MultiblockMachineTrait multiblockMachineTrait)
                multiblockMachineTrait.onStructureFormed(structureName);
        }
        if (committingStructure == null && getLevel() instanceof ServerLevel serverLevel) {
            MultiblockWorldSavedData.getOrCreate(serverLevel).onStructureFormed(state, this);
        }
    }

    /**
     * Publishes a completed candidate on the server thread after controller-specific validation. Callbacks may
     * reject formation; only their final accepted state is registered. A stale candidate only requests a new check.
     */
    public final boolean commitStructure(MultiblockState candidate, boolean matched) {
        String structureName = candidate.getStructureName();
        MultiblockState state = getMultiblockState(structureName);
        MultiBlockPattern pattern = getPattern(structureName);
        long generation = StructurePatternRegistry.generation();
        var initialFacts = state.getFacts();
        var initialCache = state.getMatchCache();
        var initialFront = getFrontFacing();
        var initialUp = getUpwardsFacing();
        long version = state.getChangeVersion();
        var data = MultiblockWorldSavedData.getOrCreate((ServerLevel) getLevel());
        boolean accepted = validatePatternResult(candidate, matched);
        if (generation != StructurePatternRegistry.generation() || getPattern(structureName) != pattern ||
                state.getFacts() != initialFacts || state.getMatchCache() != initialCache ||
                getFrontFacing() != initialFront || getUpwardsFacing() != initialUp ||
                state.getChangeVersion() != version ||
                candidate.getController() != this || !candidate.isMatchCurrent()) {
            data.requestPatternCheck(state);
            return false;
        }
        if (!accepted) {
            if (!candidate.hasError())
                candidate.setError(new PatternStringError("gtpm.multiblock.pattern.error.constraint"));
            if (isStructureFormed(structureName)) invalidateStructure(structureName);
            state.applyMatch(candidate);
            if (DEFAULT_STRUCTURE.equals(structureName)) setStructureCheckStatus(StructureCheckStatus.IDLE);
            data.addMapping(state);
            return false;
        }
        boolean refresh = !isStructureFormed(structureName) || candidate.getFacts() != initialFacts;
        state.applyMatch(candidate);
        if (DEFAULT_STRUCTURE.equals(structureName)) {
            setFlipped(state.isNeededFlip());
            setStructureCheckStatus(StructureCheckStatus.IDLE);
        }
        if (!refresh) {
            data.addMapping(state);
            return true;
        }
        committingStructure = structureName;
        try {
            formStructure(structureName);
            if (!isStructureFormed(structureName)) {
                if (structureParts.containsKey(structureName)) invalidateStructure(structureName);
                state.setError(new PatternStringError("gtpm.multiblock.pattern.error.constraint"));
                data.addMapping(state);
                return false;
            }
            data.onStructureFormed(state, this);
            return true;
        } catch (RuntimeException exception) {
            try {
                invalidateStructure(structureName);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
                data.onStructureInvalidated(state, this);
            }
            throw exception;
        } finally {
            committingStructure = null;
        }
    }

    /**
     * Called when a named structure is invalid. (server-side / fake scene only)
     * <br>
     * Trigger points:
     * <br>
     * 1 - Blocks in structure changed.
     * <br>
     * 2 - Before controller machine removed.
     */
    public void invalidateStructure(String structureName) {
        structureName = validateStructureName(structureName);
        if (checkedPatternState != null && checkedPatternState.getStructureName().equals(structureName)) {
            checkedPatternMatched = false;
            return;
        }
        setStructureFormed(structureName, false);
        detachStructureParts(structureName);

        if (getLevel() instanceof ServerLevel serverLevel) {
            MultiblockWorldSavedData.getOrCreate(serverLevel).onStructureInvalidated(getMultiblockState(structureName),
                    this);
        }

        for (var trait : getAllTraits()) {
            if (trait instanceof MultiblockMachineTrait multiblockMachineTrait)
                multiblockMachineTrait.onStructureInvalid(structureName);
        }
    }

    public void invalidateAllStructures() {
        Set<String> structureNames = new LinkedHashSet<>(multiblockStates.keySet());
        structureNames.addAll(formedStructures.keySet());
        structureNames.addAll(getDefinition().getStructureNames());
        for (String structureName : structureNames) {
            invalidateStructure(structureName);
        }
    }

    /**
     * Called from part, when part is invalid due to chunk unload or broken.
     */
    public void onPartUnload() {
        boolean anyPartRemoved = false;
        for (var entry : structureParts.entrySet()) {
            if (entry.getValue().removeIf(part -> part.self().isRemoved())) {
                getMultiblockState(entry.getKey()).setError(MultiblockState.UNLOAD_ERROR);
                anyPartRemoved = true;
            }
        }
        parts.removeIf(part -> part.self().isRemoved());
        if (!anyPartRemoved) {
            for (String structureName : getDefinition().getStructureNames()) {
                getMultiblockState(structureName).setError(MultiblockState.UNLOAD_ERROR);
            }
        }
        if (getLevel() instanceof ServerLevel serverLevel) {
            MultiblockWorldSavedData.getOrCreate(serverLevel).registerController(this);
        }
        rebuildParts();
    }

    //////////////////////////////////////
    // ***** Getters ******//
    /// ///////////////////////////////////

    @Override
    public MultiblockMachineDefinition getDefinition() {
        return (MultiblockMachineDefinition) super.getDefinition();
    }

    /**
     * Get the named MultiblockState. It records all structure-related information.
     */
    public MultiblockState getMultiblockState(String structureName) {
        if (checkedPatternState != null && checkedPatternState.getStructureName().equals(structureName)) {
            return checkedPatternState;
        }
        structureName = validateStructureName(structureName);
        return multiblockStates.computeIfAbsent(structureName,
                name -> new MultiblockState(getLevel(), getBlockPos(), name));
    }

    public boolean isStructureFormed(String structureName) {
        structureName = validateStructureName(structureName);
        return formedStructures.getOrDefault(structureName, false);
    }

    public @Nullable BlockState getPartAppearance(IMultiPart part, Direction side, BlockState sourceState,
                                                  BlockPos sourcePos) {
        String structureName = part.getSubstructureName(this);
        if (structureName != null && isStructureFormed(structureName)) {
            return getDefinition().getPartAppearance().apply(this, part, side);
        }
        return null;
    }

    public Comparator<IMultiPart> getPartSorter() {
        return getDefinition().getPartSorter().apply(this);
    }

    /**
     * Get all parts
     */
    public List<IMultiPart> getParts() {
        // for the client side, when the chunk unloaded
        if (parts.size() != this.partPositions.length) {
            parts.clear();
            for (var pos : this.partPositions) {
                if (getMachine(getLevel(), pos) instanceof IMultiPart part) {
                    parts.add(part);
                }
            }
        }
        return this.parts;
    }

    /**
     * The instance of {@link ParallelHatchPartMachine} attached to this Controller.
     * <p>
     * Note that this will return a singular instance, and will not account for multiple attached IParallelHatches
     *
     * @return an {@link Optional} of the attached IParallelHatch, empty if one is not attached
     */
    public Optional<ParallelHatchPartMachine> getParallelHatch() {
        var level = getLevel();
        if (level != null && level.isClientSide()) {
            BlockPos pos = parallelHatchPos;
            if (pos != null && level.hasChunkAt(pos) &&
                    getMachine(level, pos) instanceof ParallelHatchPartMachine hatch) {
                return Optional.of(hatch);
            }
            return Optional.empty();
        }
        return Optional.ofNullable(parallelHatch);
    }

    /**
     *
     * @return Whether batching is enabled on this multiblock
     */
    public boolean isBatchEnabled() {
        return false;
    }

    public void setFlipped(boolean flipped) {
        isFlipped = flipped;
        syncDataHolder.markClientSyncFieldDirty("isFlipped");
    }

    @SuppressWarnings("unused")
    @ClientFieldChangeListener(fieldName = "partPositions")
    protected void onPartsUpdated() {
        parts.clear();
        for (var pos : partPositions) {
            if (getMachine(getLevel(), pos) instanceof IMultiPart part) {
                parts.add(part);
            }
        }
    }

    protected void updatePartPositions() {
        this.partPositions = this.parts.isEmpty() ? new BlockPos[0] :
                this.parts.stream().map(part -> part.self().getBlockPos()).toArray(BlockPos[]::new);
        syncDataHolder.markClientSyncFieldDirty("partPositions");
    }

    public void setBatchEnabled(boolean batch) {}

    /**
     * should add part to the part list.
     */
    public boolean shouldAddPartToController(IMultiPart part) {
        return true;
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        if (oldFacing != newFacing) requestAllPatternChecks();
    }

    public boolean allowFlip() {
        return getDefinition().isAllowFlip();
    }

    @Override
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
                requestAllPatternChecks();
            }
        }
    }

    @Override
    public void setFrontFacing(Direction facing) {
        super.setFrontFacing(facing);

        if (getLevel() != null && !getLevel().isClientSide) {
            requestAllPatternChecks();
        }
    }

    /**
     * Show the preview of the main structure.
     */
    @Override
    public InteractionResult onUse(ExtendedUseOnContext context) {
        if (!isFormed() && context.getPlayer().isShiftKeyDown()) {
            if (isRemote()) {
                MultiblockInWorldPreviewRenderer.showPreview(getBlockPos(), this,
                        GTPMConfigHolder.INSTANCE.client.inWorldPreviewDuration * 20);
            }
            return InteractionResult.SUCCESS;
        }
        return super.onUse(context);
    }

    public boolean allowCircuitSlots() {
        return true;
    }

    //////////////////////////////////////
    // *** Pattern checking ***//
    //////////////////////////////////////

    /**
     * Get named structure pattern.
     * You can override it to create dynamic patterns.
     */
    public MultiBlockPattern getPattern(String structureName) {
        structureName = validateStructureName(structureName);
        return getDefinition().getPattern(structureName);
    }

    /**
     * Resolves and executes a batch only if it still matches the fingerprint displayed by a bound terminal.
     */
    public BatchResult autoBuildBatch(ServerPlayer player, BatchRequest request,
                                      long expectedPlanFingerprint) {
        BuildProblem targetProblem = BatchExecutor.validateTarget(this, player);
        if (targetProblem != null) return batchFailure(request, targetProblem);
        try {
            BatchPlan plan = new BatchPlanner().resolveWorld(this, player, request);
            return BatchExecutor.execute(this, player, request, plan, expectedPlanFingerprint);
        } catch (RuntimeException exception) {
            GTPM.LOGGER.error("Failed to execute automatic-build batch for {}", getDefinition().getId(), exception);
            return batchFailure(request, new BuildProblem(getBlockPos(),
                    Component.translatable("gtpm.multiblock.autobuild.planning_failed")));
        }
    }

    private BatchResult batchFailure(BatchRequest request, BuildProblem problem) {
        return BatchResult.of(request.structures().stream()
                .map(options -> new StructureResult(options.structureName(), options.mode(), false, 0, 0,
                        ObjectList.of(problem)))
                .collect(ObjectImmutableList.toList()));
    }

    /**
     * Get lock for pattern checking.
     */
    @Getter
    private final Lock patternLock = new ReentrantLock();

    /** Accepts manual checks only from the player whose valid menu still owns this controller. */
    @RPCMethod
    public void requestStructureCheck(RPCSender sender, boolean recheck) {
        var player = sender.asPlayer();
        if (player == null || !(player.containerMenu instanceof ModularUIContainerMenu menu) ||
                !(menu.uiHolder instanceof MachineUIHolder holder) || holder.getMachine() != this ||
                !menu.stillValid(player))
            return;
        if (!recheck && isFormed()) return;
        setStructureCheckStatus(StructureCheckStatus.CHECKING);
        var data = MultiblockWorldSavedData.getOrCreate((ServerLevel) getLevel());
        for (String name : getDefinition().getStructureOrder()) {
            if (recheck) data.recheckPatternFirst(getMultiblockState(name));
            else data.requestPatternCheck(getMultiblockState(name));
        }
    }

    /**
     * Check a named MultiBlock Pattern. Just checking pattern without any other logic.
     * Runs synchronously on the server thread for callers that need an immediate result. Automatic detection
     * queues each named structure independently and invokes overrides against its completed candidate.
     *
     * @return whether it can be formed.
     */
    public boolean checkPattern(String structureName) {
        if (checkedPatternState != null && checkedPatternState.getStructureName().equals(structureName)) {
            return checkedPatternMatched;
        }
        structureName = validateStructureName(structureName);
        MultiBlockPattern pattern = getPattern(structureName);
        return pattern.checkPatternAt(getMultiblockState(structureName), false);
    }

    /** Runs existing controller overrides once against a completed server-thread candidate, without rematching. */
    public boolean validatePatternResult(MultiblockState candidate, boolean matched) {
        checkedPatternState = candidate;
        checkedPatternMatched = matched;
        try {
            return checkPattern(candidate.getStructureName()) && checkedPatternMatched;
        } finally {
            checkedPatternState = null;
        }
    }

    protected String validateStructureName(String structureName) {
        if (!getDefinition().getStructureNames().contains(structureName)) {
            throw new IllegalArgumentException("Unknown multiblock structure '" + structureName + "' for " +
                    getDefinition().getId());
        }
        return structureName;
    }

    private void setStructureFormed(String structureName, boolean formed) {
        formedStructures.put(structureName, formed);
        syncDataHolder.markClientSyncFieldDirty("formedStructures");
        if (DEFAULT_STRUCTURE.equals(structureName)) {
            isFormed = formed;
            syncDataHolder.markClientSyncFieldDirty("isFormed");
            MachineRenderState renderState = getRenderState();
            if (renderState.hasProperty(GTMachineModelProperties.IS_FORMED)) {
                setRenderState(renderState.setValue(GTMachineModelProperties.IS_FORMED, formed));
            }
        }
    }

    private void replaceStructureParts(String structureName, List<IMultiPart> newParts) {
        List<IMultiPart> oldParts = structureParts.getOrDefault(structureName, Collections.emptyList());
        Set<IMultiPart> newPartSet = Collections.newSetFromMap(new IdentityHashMap<>());
        newPartSet.addAll(newParts);
        for (IMultiPart oldPart : oldParts) {
            if (!newPartSet.contains(oldPart)) {
                oldPart.removedFromController(this, structureName);
                notifyPartDependency(oldPart);
            }
        }
        structureParts.put(structureName, newParts);
    }

    private void detachStructureParts(String structureName) {
        List<IMultiPart> oldParts = structureParts.remove(structureName);
        RuntimeException failure = null;
        if (oldParts != null) {
            for (IMultiPart part : oldParts) {
                try {
                    part.removedFromController(this, structureName);
                    notifyPartDependency(part);
                } catch (RuntimeException exception) {
                    if (failure == null) failure = exception;
                    else failure.addSuppressed(exception);
                }
            }
        }
        rebuildParts();
        if (failure != null) throw failure;
    }

    private void notifyPartDependency(IMultiPart part) {
        if (getLevel() instanceof ServerLevel serverLevel) {
            BlockPos position = part.self().getBlockPos();
            var chunk = serverLevel.getChunkSource().getChunkNow(position.getX() >> 4, position.getZ() >> 4);
            if (chunk != null) ((ChunkStructureAccess) chunk).gtceu$notifyStructureChange(position);
        }
    }

    private void rebuildParts() {
        this.parts.clear();
        this.parallelHatch = null;
        Set<IMultiPart> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (List<IMultiPart> structurePartList : structureParts.values()) {
            for (IMultiPart part : structurePartList) {
                if (seen.add(part)) {
                    this.parts.add(part);
                    if (part instanceof ParallelHatchPartMachine pHatch) {
                        parallelHatch = pHatch;
                    }
                }
            }
        }
        BlockPos pos = parallelHatch == null ? null : parallelHatch.getBlockPos();
        if (!Objects.equals(parallelHatchPos, pos)) {
            parallelHatchPos = pos;
            syncDataHolder.markClientSyncFieldDirty("parallelHatchPos");
        }
        this.parts.sort(getPartSorter());
        updatePartPositions();
    }

    private boolean hasPendingStructureSearch() {
        for (String structureName : getDefinition().getStructureNames()) {
            MultiblockState state = getMultiblockState(structureName);
            if (state.hasError() || !isStructureFormed(structureName)) {
                return true;
            }
        }
        return false;
    }

    private void requestAllPatternChecks() {
        if (getLevel() instanceof ServerLevel serverLevel) {
            var data = MultiblockWorldSavedData.getOrCreate(serverLevel);
            for (String structureName : getDefinition().getStructureNames()) {
                data.requestPatternCheck(getMultiblockState(structureName));
            }
        }
    }
}
