package com.modularmc.gtpm.common.item.behavior;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.factory.HeldItemUIHelper;
import com.modularmc.gtpm.api.gui.factory.HeldItemUIHolder;
import com.modularmc.gtpm.api.gui.widget.BlockChoiceList;
import com.modularmc.gtpm.api.item.component.IItemUIFactory;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.machine.MultiblockMachineDefinition;
import com.modularmc.gtpm.api.machine.multiblock.MultiblockControllerMachine;
import com.modularmc.gtpm.api.multiblock.autobuild.MaterialRequest;
import com.modularmc.gtpm.api.multiblock.autobuild.MaterialSources;
import com.modularmc.gtpm.api.multiblock.autobuild.batch.BatchRequest;
import com.modularmc.gtpm.api.multiblock.autobuild.batch.BatchStatus;
import com.modularmc.gtpm.api.multiblock.autobuild.batch.StructureOperation;
import com.modularmc.gtpm.api.multiblock.autobuild.batch.StructureRequest;
import com.modularmc.gtpm.api.multiblock.autobuild.plan.BatchPlanner;
import com.modularmc.gtpm.api.multiblock.pattern.layout.PatternAxis;
import com.modularmc.gtpm.api.multiblock.pattern.match.PatternSelections;
import com.modularmc.gtpm.api.multiblock.preview.PreviewVisibility;
import com.modularmc.gtpm.api.multiblock.preview.StructurePreview;
import com.modularmc.gtpm.api.registry.GTRegistries;
import com.modularmc.gtpm.api.sync_system.annotations.ClientFieldChangeListener;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.annotations.ServerFieldChangeListener;
import com.modularmc.gtpm.api.sync_system.annotations.SyncBoth;
import com.modularmc.gtpm.api.sync_system.annotations.SyncToClient;
import com.modularmc.gtpm.api.sync_system.managed.ItemSyncHolder;
import com.modularmc.gtpm.api.sync_system.managed.SyncItem;
import com.modularmc.gtpm.api.sync_system.rpc.RPCMethod;
import com.modularmc.gtpm.api.sync_system.rpc.RPCSender;
import com.modularmc.gtpm.client.gui.ClientMultiblockPreviewElement;
import com.modularmc.gtpm.client.gui.multiblock.MultiblockLayout;
import com.modularmc.gtpm.client.gui.multiblock.MultiblockOptions;
import com.modularmc.gtpm.client.renderer.MultiblockInWorldPreviewRenderer;
import com.modularmc.gtpm.common.machine.owner.MachineOwner;
import com.modularmc.gtpm.config.GTPMConfigHolder;
import com.modularmc.gtpm.data.pattern.StructurePatternRegistry;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIContainerScreen;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.math.Size;

import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

import static com.modularmc.gtpm.client.gui.multiblock.MultiblockLayout.*;
import static com.modularmc.gtpm.client.gui.multiblock.MultiblockWidgets.*;

@TransVariants(keyPrefix = "gtpm.multiblock.autobuild",
               value = {
                       @Variant(id = "commit_material_failed",
                                source = "Could not commit material for %s.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "无法提交位置 %s 的材料。")),
                       @Variant(id = "count_overflow",
                                source = "Automatic-build material counts exceeded the supported range.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "自动搭建材料数量超出支持范围。")),
                       @Variant(id = "failed",
                                source = "Auto-build failed.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "自动搭建失败。")),
                       @Variant(id = "invalid_repeat",
                                source = "Invalid repeat count: %d.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "无效重复次数：%d。")),
                       @Variant(id = "invalid_target_level",
                                source = "The player and multiblock controller are not in the same server level.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "玩家与多方块主机不在同一个服务端维度。")),
                       @Variant(id = "invalid_tier",
                                source = "Invalid tier %2$d for category %1$s.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "类别 %1$s 的等级 %2$d 无效。")),
                       @Variant(id = "missing_material",
                                source = "Missing material for %s.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "位置 %s 缺少材料。")),
                       @Variant(id = "no_candidate",
                                source = "No placeable candidate for %s.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "位置 %s 没有可放置候选。")),
                       @Variant(id = "pattern_unavailable",
                                source = "Multiblock structure pattern is not available: %s.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "多方块结构样式不可用：%s。")),
                       @Variant(id = "player_inventory_unavailable",
                                source = "The player's inventory is unavailable.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "玩家物品栏不可用。")),
                       @Variant(id = "refund_failed",
                                source = "Committed automatic-build material could not be returned to its source.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "已提交的自动搭建材料无法返还原来源。")),
                       @Variant(id = "status.failed",
                                source = "Failed",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "失败")),
                       @Variant(id = "status.partial_success",
                                source = "Partially successful",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "部分成功")),
                       @Variant(id = "status.success",
                                source = "Successful",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "成功")),
                       @Variant(id = "success",
                                source = "Auto-build completed: placed %d, removed %d, stages %d.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "自动搭建完成：放置 %d，拆除 %d，阶段 %d。")),
                       @Variant(id = "terminal.access_denied",
                                source = "You do not have permission to use this controller.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "你没有权限操作这台主机。")),
                       @Variant(id = "terminal.controller_missing",
                                source = "The bound controller is missing or has been replaced.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "已绑定的主机不存在或已被替换。")),
                       @Variant(id = "terminal.open_failed",
                                source = "Could not open the terminal interface.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "无法打开终端界面。")),
                       @Variant(id = "terminal.out_of_range",
                                source = "The bound controller is out of reach.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "已绑定的主机超出操作范围。")),
                       @Variant(id = "terminal.unbound",
                                source = "Bind the terminal to a multiblock controller first.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "请先将终端绑定至多方块主机。")),
                       @Variant(id = "terminal.unloaded",
                                source = "The bound controller's chunk is not loaded.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "已绑定主机所在的区块尚未加载。")),
                       @Variant(id = "terminal.wrong_dimension",
                                source = "The bound controller is in another dimension.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "已绑定的主机位于其他维度。")),
                       @Variant(id = "unknown_tier_category",
                                source = "Unknown tier block category: %s.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "未知等级方块类别：%s。")),
                       @Variant(id = "unloaded",
                                source = "Target position is not loaded: %s.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "目标位置未加载：%s。")),
                       @Variant(id = "unsupported_liquid_candidate",
                                source = "Liquid candidate is not supported: %s.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "暂不支持流体候选：%s。")),
                       @Variant(id = "pattern_reloaded_incompatible",
                                source = "The multiblock pattern changed incompatibly. Reopen the terminal.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "多方块结构样式发生了不兼容变更，请重新打开终端。")),
                       @Variant(id = "terminal.flip",
                                source = "Flip: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "翻转：%s")),
                       @Variant(id = "terminal.mode.build",
                                source = "Build",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "搭建")),
                       @Variant(id = "terminal.mode.demolish",
                                source = "Demolish",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "拆除")),
                       @Variant(id = "terminal.no_hatch",
                                source = "No hatch: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "无舱室：%s")),
                       @Variant(id = "terminal.no_result",
                                source = "No batch result yet",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "暂无批次结果")),
                       @Variant(id = "terminal.off",
                                source = "Off",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "关")),
                       @Variant(id = "terminal.on",
                                source = "On",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "开")),
                       @Variant(id = "terminal.repeat",
                                source = "Repeat section %s: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "重复段%s：%s")),
                       @Variant(id = "terminal.replace",
                                source = "Replace: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "替换：%s")),
                       @Variant(id = "terminal.structure_locked",
                                source = "[Locked] %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "[锁定] %s")),
                       @Variant(id = "terminal.structure_selected",
                                source = "[Selected] %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "[已选] %s")),
                       @Variant(id = "terminal.structure_unselected",
                                source = "[Unselected] %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "[未选] %s")),
                       @Variant(id = "terminal.tier",
                                source = "%s: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s：%s")),
                       @Variant(id = "execution_failed",
                                source = "Automatic building failed; the bound terminal session was closed.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "自动搭建失败，已关闭绑定的终端会话。")),
                       @Variant(id = "execution_result",
                                source = "Auto-build %s: %s placed, %s removed",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "自动搭建%s：放置%s，拆除%s")),
                       @Variant(id = "terminal.bound",
                                source = "Bound to %s at %s.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "已绑定至 %s，坐标：%s。")),
                       @Variant(id = "terminal.execute",
                                source = "Execute",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "执行")),
                       @Variant(id = "terminal.result",
                                source = "%s · P:%s R:%s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s · 放置:%s 拆除:%s")),
               })
@NullMarked
public class TerminalBehavior extends ItemSyncHolder implements IItemUIFactory, SyncItem {

    @Getter
    @Setter
    @SaveField
    private BlockPos position = BlockPos.ZERO;
    @Getter
    @Setter
    @SaveField
    private ResourceLocation dimension = Level.OVERWORLD.location();
    @Getter
    @Setter
    @SaveField
    private @Nullable ResourceLocation definitionId;
    @Getter
    @SaveField
    @SyncBoth
    private boolean replaceMode;
    @Getter
    @SaveField
    @SyncBoth
    private boolean noHatchMode = true;
    @SaveField
    @SyncBoth
    private boolean flipMode;
    @SaveField
    @SyncBoth
    private StructureOperation mode = StructureOperation.BUILD;
    @SaveField
    @SyncBoth
    private final Object2ObjectMap<String, ResourceLocation> tierChoices = new Object2ObjectLinkedOpenHashMap<>();
    @SaveField
    @SyncBoth
    private final Object2IntMap<PatternAxis> dimensions = new Object2IntOpenHashMap<>();
    @SaveField
    @SyncBoth
    private final Object2ObjectMap<String, String> choices = new Object2ObjectLinkedOpenHashMap<>();
    @SaveField
    @SyncBoth
    private final ObjectSet<String> selectedStructures = new ObjectLinkedOpenHashSet<>(
            ObjectList.of(MultiblockControllerMachine.DEFAULT_STRUCTURE));
    @Getter
    @SyncToClient
    private final Object2ObjectMap<String, StructureRequest> structures = new Object2ObjectLinkedOpenHashMap<>();
    @Getter
    @SyncToClient
    private final ObjectSet<String> included = new ObjectLinkedOpenHashSet<>();
    @Getter
    @SyncToClient
    private @Nullable StructurePreview preview;
    @Getter
    @SyncToClient
    private @Nullable BatchStatus status;
    @Getter
    @SyncToClient
    private int placed;
    @Getter
    @SyncToClient
    private int removed;
    private boolean refreshUI;
    private @Nullable MultiblockControllerMachine openedController;
    private @Nullable ServerPlayer openedPlayer;
    private ObjectList<MaterialRequest.Result> boundSources = ObjectList.of();
    private long patternGeneration;

    /** The registered component creates independent annotated state for each opened stack. */
    public TerminalBehavior() {
        this(ItemStack.EMPTY, RegistryAccess.EMPTY);
    }

    public TerminalBehavior(ItemStack stack, RegistryAccess registries) {
        super(stack, registries);
    }

    @ClientFieldChangeListener(fieldName = { "replaceMode", "noHatchMode", "structures", "included",
            "preview",
            "status", "placed", "removed" })
    public void onTerminalChanged() {
        refreshUI = true;
    }

    @ServerFieldChangeListener(fieldName = { "flipMode", "mode", "tierChoices", "dimensions", "choices",
            "selectedStructures" })
    public void onSelectionChanged() {
        initialize(openedController.getDefinition());
        refresh();
    }

    @RPCMethod
    public void execute(RPCSender sender, long fingerprint) {
        var player = sender.asPlayer();
        if (fingerprint != Long.parseUnsignedLong(preview.fingerprint(), 16)) return;
        try {
            var result = openedController.autoBuildBatch(player, createRequest(boundSources), fingerprint);
            status = result.status();
            placed = result.placed();
            removed = result.removed();
            player.displayClientMessage(Component.translatable("gtpm.multiblock.autobuild.execution_result",
                    Component
                            .translatable("gtpm.multiblock.autobuild.status." + status.name().toLowerCase(Locale.ROOT)),
                    placed, removed), true);
            refresh();
        } catch (RuntimeException exception) {
            GTPM.LOGGER.error("Terminal execution failed for {}", definitionId, exception);
            player.displayClientMessage(Component.translatable("gtpm.multiblock.autobuild.execution_failed"), true);
            player.closeContainer();
        }
    }

    private void initialize(MultiblockMachineDefinition definition) {
        structures.clear();
        included.clear();
        var planner = new BatchPlanner();
        for (String name : definition.getStructureOrder()) {
            var request = planner.defaultStructureOptions(definition, name);
            var pattern = definition.getPattern(name);
            for (var choice : pattern.getChoiceDescriptors()) {
                String branch = choices.get(choice.id());
                if (choice.alternatives().contains(branch)) request = request.withChoice(choice.path(), branch);
            }
            var restored = PatternSelections.of(request.choices());
            for (var entry : choices.object2ObjectEntrySet())
                restored = restored.with(entry.getKey(), entry.getValue());
            request = planner.normalizeChoices(definition, new StructureRequest(name, request.repetitions(),
                    request.tierChoices(), request.flipMode(), request.mode(), restored));
            int[] repetitions = request.repetitions().toIntArray();
            var axes = pattern.getSourceDefinition().getAxes();
            for (var repeat : pattern.getRepeatDescriptors()) {
                if (repeat.minimum() == repeat.maximum()) continue;
                var axis = PatternAxis.of(switch (repeat.axis()) {
                    case DEPTH -> axes.getDepth();
                    case HEIGHT -> axes.getHeight();
                    case WIDTH -> axes.getWidth();
                });
                if (dimensions.containsKey(axis)) {
                    repetitions = pattern.resizeLayout(repetitions, request.choices(), repeat.index(),
                            dimensions.getInt(axis));
                }
            }
            var tiers = new Object2ObjectLinkedOpenHashMap<>(request.tierChoices());
            tiers.putAll(tierChoices);
            request = new StructureRequest(name, new IntArrayList(repetitions), tiers,
                    definition.isAllowFlip() && flipMode, mode, request.choices());
            structures.put(name, normalize(definition, request));
            if (selectedStructures.contains(name)) included.add(name);
        }
        choices.keySet().removeIf(key -> (key.startsWith("$") || key.startsWith("@measure:")) &&
                structures.values().stream().noneMatch(request -> request.choices().containsKey(key)));
        for (var request : structures.values()) {
            for (var entry : request.choices().object2ObjectEntrySet()) {
                if (!entry.getValue().equals(choices.get(entry.getKey())))
                    choices.put(entry.getKey(), entry.getValue());
            }
        }
        if (included.isEmpty()) included.add(MultiblockControllerMachine.DEFAULT_STRUCTURE);
        for (String name : new ObjectArrayList<>(included)) includeDependencies(definition, name);
        patternGeneration = StructurePatternRegistry.generation();
    }

    private StructureRequest normalize(MultiblockMachineDefinition definition, StructureRequest request) {
        request = new BatchPlanner().normalizeChoices(definition, request);
        var domains = new BatchPlanner().activeTierChoiceOptions(definition, request);
        var tiers = new Object2ObjectLinkedOpenHashMap<String, ResourceLocation>();
        for (var entry : domains.object2ObjectEntrySet()) {
            ResourceLocation current = request.tierChoices().get(entry.getKey());
            tiers.put(entry.getKey(), entry.getValue().contains(current) ? current : entry.getValue().getFirst());
        }
        return new StructureRequest(request.structureName(), request.repetitions(), tiers,
                request.flipMode(), request.mode(), request.choices());
    }

    private void includeDependencies(MultiblockMachineDefinition definition, String name) {
        if (structures.get(name).mode() != StructureOperation.BUILD) return;
        for (String dependency : definition.getRequiredStructures(name)) {
            included.add(dependency);
            structures.put(dependency, structures.get(dependency).withMode(StructureOperation.BUILD));
        }
    }

    private BatchRequest createRequest(ObjectList<MaterialRequest.Result> sources) {
        var definition = openedController.getDefinition();
        return new BatchRequest(definition.getStructureOrder().stream().filter(included::contains)
                .map(structures::get).collect(ObjectArrayList.toList()), replaceMode, noHatchMode, sources);
    }

    @ServerFieldChangeListener(fieldName = { "replaceMode", "noHatchMode" })
    public void refresh() {
        var definition = openedController.getDefinition();
        if (patternGeneration != StructurePatternRegistry.generation()) initialize(definition);
        boundSources = MaterialSources.request(openedPlayer, new MaterialRequest(ObjectList.of(), getStack(), null));
        preview = StructurePreview.bound(definition.getId(),
                new BatchPlanner().resolveBatch(openedController, openedPlayer, createRequest(boundSources)));
    }

    @Override
    public TerminalBehavior createSyncHolder(ItemStack stack, RegistryAccess registries) {
        return new TerminalBehavior(stack, registries);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack itemStack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        if (MetaMachine.getMachine(level, blockPos) instanceof MultiblockControllerMachine controller) {
            if (player instanceof ServerPlayer serverPlayer &&
                    !bind(controller, serverPlayer, context.getHand(), itemStack)) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(ItemStack item, Level level, Player player,
                                                  InteractionHand usedHand) {
        if (player instanceof ServerPlayer serverPlayer &&
                !openBound(serverPlayer, usedHand, item)) {
            return InteractionResultHolder.fail(item);
        }
        return InteractionResultHolder.sidedSuccess(item, level.isClientSide);
    }

    @Override
    public boolean canCreateUI(HeldItemUIHolder holder, Player player) {
        return definitionId != null &&
                GTRegistries.MACHINES.get(definitionId) instanceof MultiblockMachineDefinition &&
                isUIStillValid(holder, player);
    }

    @Override
    public boolean isUIStillValid(HeldItemUIHolder holder, Player player) {
        if (definitionId == null || !ItemStack.isSameItem(holder.getHeld(), holder.getOpenedStack()) ||
                !dimension.equals(player.level().dimension().location())) {
            return false;
        }
        if (player.level().isClientSide) return true;
        if (!player.level().isLoaded(position)) return false;
        MultiblockControllerMachine controller = boundController(player);
        return controller != null && (openedController == null || openedController == controller) &&
                holder.getHeld() == getStack() &&
                canAccess(controller, player, holder.getHand(), holder.getHeld());
    }

    @Override
    public UI createUI(HeldItemUIHolder holder, Player player) {
        var definition = (MultiblockMachineDefinition) GTRegistries.MACHINES.get(definitionId);
        initialize(definition);
        if (player instanceof ServerPlayer serverPlayer) {
            openedController = boundController(player);
            openedPlayer = serverPlayer;
            refresh();
            var root = new UIElement() {

                private int refreshTicks;

                @Override
                public void serverTick() {
                    super.serverTick();
                    if (++refreshTicks < 20) return;
                    refreshTicks = 0;
                    try {
                        refresh();
                    } catch (RuntimeException exception) {
                        GTPM.LOGGER.error("Closed terminal after refresh failed for {}", definition.getId(),
                                exception);
                        player.closeContainer();
                    }
                }

                @Override
                protected void onRemoved() {
                    openedController = null;
                    openedPlayer = null;
                    super.onRemoved();
                }
            };
            UITemplate.setBounds(root, 0, 0, WIDTH, HEIGHT);
            return UI.of(root);
        }

        class Page extends UIElement {

            private final UIElement main = new UIElement();
            private final ClientMultiblockPreviewElement preview;
            private final BlockChoiceList blocks;
            private final MultiblockOptions options = new MultiblockOptions();
            private final Object2IntMap<PatternAxis> pendingDimensions = new Object2IntOpenHashMap<>();
            private final GTButtonElement execute;
            private final GTButtonElement fullscreen;
            private final GTButtonElement edit;
            private final GTLabelElement title;
            private final GTLabelElement result = label(0, 0, 104, Component.empty())
                    .setFontSize(8).setTextAlignHorizontal(Horizontal.CENTER);
            private final GTButtonElement visibility;
            private @Nullable StructurePreview displayedPreview;
            private boolean expanded;
            private boolean editing;
            private boolean worldVisible;
            private boolean awaitingPreview;
            private int dimensionTicks;
            private int selectedStructure;
            private MultiblockLayout layout = MultiblockLayout.fit(Size.of(WIDTH, HEIGHT), false);

            Page() {
                var empty = new StructurePreview(definition.getId(), "awaiting-server", false,
                        ObjectList.of(), ObjectList.of(), ObjectList.of());

                UITemplate.setBounds(this, 0, 0, WIDTH, HEIGHT);
                setOverflowVisible(true);
                main.getStyle().backgroundTexture(GuiTextures.BACKGROUND);
                main.setOverflowVisible(false);
                addChild(main);
                title = label(6, 6, 244, definition.getBlock().getName());
                title.getStyle().tooltips(Component.literal(dimension + " @ " + position.toShortString()));
                preview = new ClientMultiblockPreviewElement(180, 176, new PreviewVisibility(empty), true);
                blocks = new BlockChoiceList((group, id) -> change(() -> tierChoices.put(group, id)));
                blocks.setDisplay(false);
                visibility = action(0, 0, 40, text("hidden"),
                        () -> MultiblockInWorldPreviewRenderer.togglePreview(position, TerminalBehavior.this.preview,
                                structureName(), GTPMConfigHolder.INSTANCE.client.inWorldPreviewDuration * 20));
                visibility.getStyle().tooltips(text("world_preview")).zIndex(1);
                visibility.setDisplay(definition.isRenderWorldPreview());
                execute = button(0, 0, layout.sidebar(), text("mode.build"));
                execute.setOnClick(event -> {
                    rpcToServer("execute", Long.parseUnsignedLong(TerminalBehavior.this.preview.fingerprint(), 16));
                    event.stopPropagation();
                });
                edit = button(0, 0, 60, text("edit"));
                edit.getStyle().tooltips(text("edit"));
                edit.setOnClick(event -> {
                    editing = !editing;
                    edit.setText(text(editing ? "close_blocks" : "edit"));
                    edit.getStyle().tooltips(text(editing ? "close_blocks" : "edit"));
                    blocks.setDisplay(editing);
                    if (!editing) blocks.close();
                    event.stopPropagation();
                });
                fullscreen = button(0, 0, 40, text("fullscreen"));
                fullscreen.getStyle().tooltips(text("fullscreen"));
                fullscreen.setOnClick(event -> {
                    expanded = !expanded;
                    fullscreen.setText(text(expanded ? "compact" : "fullscreen"));
                    fullscreen.getStyle().tooltips(text(expanded ? "compact" : "fullscreen"));
                    var ui = getModularUI();
                    ui.init(ui.getScreenWidth(), ui.getScreenHeight());
                    ((ModularUIContainerScreen) ui.getScreen()).init();
                    event.stopPropagation();
                });
                main.addChildren(title, preview, options, result, visibility, execute, edit, fullscreen);
                title.getStyle().zIndex(1);
                options.getStyle().zIndex(1);
                result.getStyle().zIndex(1);
                execute.getStyle().zIndex(1);
                edit.getStyle().zIndex(1);
                fullscreen.getStyle().zIndex(1);
                addChild(blocks);
                rebuildOptions();
                updateDisplay();
            }

            private Size resize(Size screen) {
                layout = MultiblockLayout.fit(screen, expanded);
                layout.placePage(main, title, edit, fullscreen, preview, blocks, false);
                rebuildOptions();
                return Size.of(layout.width(), layout.height());
            }

            private String structureName() {
                return definition.getStructureOrder().get(selectedStructure);
            }

            private void rebuildOptions() {
                options.begin(layout.sidebar(), expanded);
                String name = structureName();
                var structure = structures.get(name);
                boolean required = included.stream()
                        .anyMatch(entry -> structures.get(entry).mode() == StructureOperation.BUILD &&
                                definition.getRequiredStructures(entry).contains(name));
                if (definition.getStructureOrder().size() > 1) {
                    options.step(displayName(name), () -> switchStructure(-1), () -> switchStructure(1), true, true);
                    boolean locked = required || included.contains(name) && included.size() == 1;
                    if (locked) {
                        options.caption(text("required"));
                    } else {
                        options.row(text(included.contains(name) ? "selected" : "unselected"), () -> change(() -> {
                            if (!selectedStructures.remove(name)) selectedStructures.add(name);
                        }));
                    }
                }
                options.pair(text("mode.build"), text("mode.demolish"), structure.mode() == StructureOperation.DEMOLISH,
                        () -> change(() -> mode = mode == StructureOperation.BUILD ?
                                StructureOperation.DEMOLISH : StructureOperation.BUILD),
                        required);
                options.toggle(text("replace"), replaceMode, () -> {
                    replaceMode = !replaceMode;
                    rebuildOptions();
                });
                options.toggle(text("casings"), noHatchMode, () -> {
                    noHatchMode = !noHatchMode;
                    rebuildOptions();
                });
                if (definition.isAllowFlip()) {
                    options.row(text("flip", text(structure.flipMode() ? "on" : "off")),
                            () -> change(() -> flipMode = !flipMode));
                }
                options.parameters(definition.getPattern(name), structure.repetitions().toIntArray(),
                        structure.choices(), pendingDimensions,
                        (dimension, value) -> pendingDimensions.put(dimension.axis(), value),
                        (key, value) -> change(() -> choices.put(key, value)), () -> {
                            dimensionTicks = 5;
                            updateInteractivity();
                        });
                int bottom = layout.height() - layout.inset();
                int footer = bottom - ROW - GAP - 10;
                UITemplate.setBounds(result, layout.sideX(), footer, layout.sidebar(), 10);
                result.textStyle(style -> style.textColor(expanded ? 0xffffffff : INK).textShadow(expanded));
                int actionX = layout.sideX();
                if (definition.isRenderWorldPreview()) {
                    worldVisible = MultiblockInWorldPreviewRenderer.isPreviewVisible(position, name);
                    visibility.setText(text(worldVisible ? "visible" : "hidden"));
                    UITemplate.setBounds(visibility, actionX, bottom - ROW, 40, ROW);
                    actionX += 40 + GAP;
                }
                UITemplate.setBounds(execute, actionX, bottom - ROW, layout.right() - actionX, ROW);
                execute.setText(text(mode == StructureOperation.BUILD ? "mode.build" : "mode.demolish"));
                execute.getStyle().tooltips(Component.translatable("gtpm.multiblock.autobuild.terminal.execute"));
                execute.textStyle(style -> style.textColor(mode == StructureOperation.BUILD ? SUCCESS : DANGER));
                options.finish(layout.sideX(), layout.top(), footer - GAP - layout.top());
                var tiers = new BatchPlanner().activeTierChoiceOptions(definition, structure);
                blocks.setChoices(tiers, structure.tierChoices());
                boolean available = !tiers.isEmpty();
                edit.setActive(available);
                if (!available) {
                    editing = false;
                    edit.setText(text("edit"));
                    edit.getStyle().tooltips(text("edit"));
                    blocks.setDisplay(false);
                    blocks.close();
                }
                updateInteractivity();
            }

            private void switchStructure(int delta) {
                selectedStructure = Math.floorMod(selectedStructure + delta, definition.getStructureOrder().size());
                blocks.close();
                options.verticalScroller.setNormalizedValue(0);
                rebuildOptions();
            }

            private void change(Runnable update) {
                update.run();
                awaitingPreview = true;
                initialize(definition);
                rebuildOptions();
            }

            private void updateDisplay() {
                if (dimensionTicks == 0 && TerminalBehavior.this.preview != null &&
                        TerminalBehavior.this.preview != displayedPreview) {
                    awaitingPreview = false;
                    displayedPreview = TerminalBehavior.this.preview;
                    preview.setPreview(displayedPreview);
                    MultiblockInWorldPreviewRenderer.updatePreview(position, displayedPreview,
                            GTPMConfigHolder.INSTANCE.client.inWorldPreviewDuration * 20);
                }
                var feedback = status == null ? Component.empty() :
                        Component.translatable("gtpm.multiblock.autobuild.terminal.result",
                                Component.translatable("gtpm.multiblock.autobuild.status." +
                                        status.name().toLowerCase(Locale.ROOT)),
                                placed, removed);
                result.setValue(feedback);
                result.getStyle().tooltips(feedback);
                updateInteractivity();
            }

            private void updateInteractivity() {
                boolean ready = TerminalBehavior.this.preview != null;
                options.interactive(ready);
                blocks.setInteractive(ready);
                boolean settled = ready && dimensionTicks == 0 && !awaitingPreview;
                execute.setActive(settled);
                visibility.setActive(settled);
            }

            @Override
            public void screenTick() {
                super.screenTick();
                if (dimensionTicks > 0 && !options.hasError() &&
                        --dimensionTicks == 0) {
                    if (!pendingDimensions.isEmpty()) {
                        dimensions.putAll(pendingDimensions);
                        pendingDimensions.clear();
                        awaitingPreview = true;
                        displayedPreview = TerminalBehavior.this.preview;
                        initialize(definition);
                        refreshUI = true;
                    }
                    updateInteractivity();
                }
                if (refreshUI) {
                    if (dimensionTicks == 0 && !options.editing()) {
                        refreshUI = false;
                        rebuildOptions();
                    }
                    updateDisplay();
                }
                if (definition.isRenderWorldPreview()) {
                    boolean visible = MultiblockInWorldPreviewRenderer.isPreviewVisible(position,
                            structureName());
                    if (worldVisible != visible) {
                        worldVisible = visible;
                        visibility.setText(text(visible ? "visible" : "hidden"));
                    }
                }
            }
        }

        var root = new Page();
        return UI.of(root, root::resize);
    }

    private static boolean bind(MultiblockControllerMachine controller, ServerPlayer player, InteractionHand hand,
                                ItemStack terminal) {
        if (!canAccess(controller, player, hand, terminal)) return reject(player, "access_denied");
        TerminalBehavior data = (TerminalBehavior) ItemSyncHolder.create(terminal, player.registryAccess());
        data.position = controller.getBlockPos().immutable();
        data.dimension = player.level().dimension().location();
        data.definitionId = controller.getDefinition().getId();
        data.saveToStack();
        player.displayClientMessage(Component.translatable("gtpm.multiblock.autobuild.terminal.bound",
                controller.getDefinition().getBlock().getName(), controller.getBlockPos().toShortString()), true);
        return true;
    }

    private static boolean openBound(ServerPlayer player, InteractionHand hand, ItemStack terminal) {
        TerminalBehavior data = (TerminalBehavior) ItemSyncHolder.create(terminal, player.registryAccess());
        if (data.definitionId == null) return reject(player, "unbound");
        if (!data.dimension.equals(player.level().dimension().location())) return reject(player, "wrong_dimension");
        if (!player.level().isLoaded(data.position)) return reject(player, "unloaded");
        MultiblockControllerMachine controller = data.boundController(player);
        if (controller == null) return reject(player, "controller_missing");
        if (player.distanceToSqr(Vec3.atCenterOf(data.position)) > 64) return reject(player, "out_of_range");
        if (!canAccess(controller, player, hand, terminal)) return reject(player, "access_denied");
        try {
            return HeldItemUIHelper.open(player, hand) || reject(player, "open_failed");
        } catch (RuntimeException exception) {
            GTPM.LOGGER.error("Failed to open terminal bound to {} at {} for {}", data.definitionId,
                    data.position, player.getGameProfile().getName(), exception);
            return reject(player, "open_failed");
        }
    }

    private @Nullable MultiblockControllerMachine boundController(Player player) {
        return MetaMachine.getMachine(player.level(),
                position) instanceof MultiblockControllerMachine controller &&
                definitionId.equals(controller.getDefinition().getId()) ? controller : null;
    }

    private static boolean canAccess(MultiblockControllerMachine controller, Player player,
                                     InteractionHand hand, ItemStack terminal) {
        return !player.isSpectator() && player.getItemInHand(hand) == terminal &&
                controller.getLevel() == player.level() &&
                player.distanceToSqr(Vec3.atCenterOf(controller.getBlockPos())) <= 64 &&
                player.level().mayInteract(player, controller.getBlockPos()) &&
                MachineOwner.canOpenOwnerMachine(player, controller) &&
                MachineOwner.canBreakOwnerMachine(player, controller);
    }

    private static boolean reject(ServerPlayer player, String reason) {
        player.displayClientMessage(Component.translatable("gtpm.multiblock.autobuild.terminal." + reason), true);
        return false;
    }
}
