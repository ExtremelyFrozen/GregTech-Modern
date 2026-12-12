package com.modularmc.gtpm.api.gui.widget;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.machine.MultiblockMachineDefinition;
import com.modularmc.gtpm.api.multiblock.MultiblockBlockInfo;
import com.modularmc.gtpm.api.multiblock.autobuild.batch.StructureOperation;
import com.modularmc.gtpm.api.multiblock.autobuild.batch.StructureRequest;
import com.modularmc.gtpm.api.multiblock.autobuild.plan.BatchPlanner;
import com.modularmc.gtpm.api.multiblock.preview.PreviewVisibility;
import com.modularmc.gtpm.api.multiblock.preview.StructurePreview;
import com.modularmc.gtpm.api.multiblock.structurepredicate.PatternPredicate;
import com.modularmc.gtpm.client.gui.ClientMultiblockPreviewElement;
import com.modularmc.gtpm.client.gui.multiblock.MultiblockLayout;
import com.modularmc.gtpm.client.gui.multiblock.MultiblockOptions;
import com.modularmc.gtpm.data.pattern.StructurePatternRegistry;
import com.modularmc.gtpm.integration.xei.multiblock.MultiblockInfo;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIScreen;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import com.lowdragmc.lowdraglib2.math.Size;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.vfyjxf.taffy.style.TaffyPosition;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import org.jspecify.annotations.NullMarked;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static com.modularmc.gtpm.client.gui.multiblock.MultiblockWidgets.*;

/** A recipe-viewer page owns its local choices, controls and client scene. */
@OnlyIn(Dist.CLIENT)
@NullMarked
@TransVariants(keyPrefix = "gtpm.multiblock.configuration",
               value = {
                       @Variant(id = "close_blocks",
                                source = "Close blocks",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "收起方块")),
                       @Variant(id = "measure.left",
                                source = "Left radius",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "左侧距离")),
                       @Variant(id = "measure.right",
                                source = "Right radius",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "右侧距离")),
                       @Variant(id = "measure.front",
                                source = "Front radius",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "前侧距离")),
                       @Variant(id = "measure.back",
                                source = "Back radius",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "后侧距离")),
                       @Variant(id = "measure.up",
                                source = "Ceiling height",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "上方距离")),
                       @Variant(id = "measure.down",
                                source = "Floor depth",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "下方距离")),
                       @Variant(id = "axis.depth",
                                source = "Depth",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "深度")),
                       @Variant(id = "axis.height",
                                source = "Height",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "高度")),
                       @Variant(id = "axis.width",
                                source = "Width",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "宽度")),
                       @Variant(id = "casings",
                                source = "No hatches",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "无舱室")),
                       @Variant(id = "compact",
                                source = "Back",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "返回")),
                       @Variant(id = "dimension",
                                source = "%s: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s：%s")),
                       @Variant(id = "edit",
                                source = "Choose blocks",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "选择方块")),
                       @Variant(id = "flip",
                                source = "Flip: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "翻转：%s")),
                       @Variant(id = "fullscreen",
                                source = "Expand",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "全屏")),
                       @Variant(id = "hatch_tier",
                                source = "Hatch tier",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "舱室等级")),
                       @Variant(id = "hidden",
                                source = "Show",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "显示")),
                       @Variant(id = "me",
                                source = "ME",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "ME")),
                       @Variant(id = "mode.build",
                                source = "Build",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "搭建")),
                       @Variant(id = "mode.demolish",
                                source = "Demolish",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "拆除")),
                       @Variant(id = "off",
                                source = "OFF",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "关")),
                       @Variant(id = "on",
                                source = "ON",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "开")),
                       @Variant(id = "repeat_axis",
                                source = "Repeat along %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "重复方向：%s")),
                       @Variant(id = "repeat_range",
                                source = "Range: %s–%s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "范围：%s–%s")),
                       @Variant(id = "replace",
                                source = "Replace",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "替换")),
                       @Variant(id = "required",
                                source = "Required",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "必需")),
                       @Variant(id = "select",
                                source = "Tiers and dimensions",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "等级与尺寸")),
                       @Variant(id = "selected",
                                source = "Included",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "已选")),
                       @Variant(id = "title",
                                source = "Structure",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "结构配置")),
                       @Variant(id = "toggle",
                                source = "%s: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s：%s")),
                       @Variant(id = "unselected",
                                source = "Excluded",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "未选")),
                       @Variant(id = "variant",
                                source = "Variant",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "样式")),
                       @Variant(id = "variant_index",
                                source = "Variant %s / %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "样式 %s / %s")),
                       @Variant(id = "visible",
                                source = "Hide",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "隐藏")),
                       @Variant(id = "world_preview",
                                source = "Show or hide this structure at the bound controller",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "在绑定主机的对应位置显示或隐藏此结构")),
               })
public final class PatternPreviewWidget extends UIElement {

    public static final int WIDTH = MultiblockLayout.WIDTH;
    public static final int HEIGHT = MultiblockLayout.HEIGHT;

    private final MultiblockMachineDefinition definition;
    private final MultiblockInfo info;
    private final UIElement main = new UIElement();
    private final ClientMultiblockPreviewElement preview;
    private final BlockChoiceList blocks;
    private final MultiblockOptions options = new MultiblockOptions();
    private final Object2ObjectMap<String, StructureRequest> pendingStructures = new Object2ObjectLinkedOpenHashMap<>();
    private final GTLabelElement title;
    private final GTButtonElement edit;
    private final GTButtonElement fullscreen;
    private final boolean expanded;
    private boolean editing;
    private int selectedStructure;
    private MultiblockLayout layout = MultiblockLayout.fit(Size.of(WIDTH, HEIGHT), false);
    private long observedGeneration;
    private int dimensionTicks;
    private boolean refreshOptions;

    private PatternPreviewWidget(MultiblockInfo info, boolean expanded) {
        this.info = info;
        definition = info.getDefinition();
        this.expanded = expanded;
        UITemplate.setBounds(this, 0, 0, WIDTH, HEIGHT);
        getLayout().positionType(TaffyPosition.RELATIVE);
        setOverflowVisible(true);
        main.getStyle().backgroundTexture(GuiTextures.BACKGROUND);
        main.setOverflowVisible(false);
        addChild(main);
        var initial = info.resolvePreview();
        observedGeneration = initial.generation();
        title = label(6, 6, 246, definition.getBlock().getName());
        main.addChild(title);
        preview = new ClientMultiblockPreviewElement(180, 176, new PreviewVisibility(initial.value()), false);
        preview.setOnSelected(this::showCandidates);
        main.addChild(preview);
        blocks = new BlockChoiceList((group, id) -> changeStructure(structure -> structure.withTierChoice(group, id)));
        blocks.setDisplay(false);
        addChild(blocks);
        main.addChild(options);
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
        fullscreen = button(0, 0, 40, text(expanded ? "compact" : "fullscreen"));
        fullscreen.getStyle().tooltips(text(expanded ? "compact" : "fullscreen"));
        fullscreen.setOnClick(event -> {
            if (expanded) Minecraft.getInstance().screen.onClose();
            else openFullscreen();
            event.stopPropagation();
        });
        main.addChildren(edit, fullscreen);
        title.getStyle().zIndex(1);
        options.getStyle().zIndex(1);
        edit.getStyle().zIndex(1);
        fullscreen.getStyle().zIndex(1);
        rebuildOptions();
    }

    public static ModularUI createModularUI(MultiblockInfo info) {
        var root = new PatternPreviewWidget(info, false);
        return ModularUI.of(UI.of(root, root::resize));
    }

    /** Starts a new recipe page with default choices, including when LDLib reuses its cached UI. */
    public void reset() {
        if (info.isResuming()) return;
        info.reset();
        pendingStructures.clear();
        dimensionTicks = 0;
        refreshOptions = false;
        selectedStructure = 0;
        editing = false;
        edit.setText(text("edit"));
        edit.getStyle().tooltips(text("edit"));
        options.verticalScroller.setNormalizedValue(0);
        blocks.setDisplay(false);
        blocks.close();
        var resolved = info.resolvePreview();
        observedGeneration = resolved.generation();
        preview.reset(resolved.value());
        rebuildOptions();
        blocks.setInteractive(true);
    }

    private Size resize(Size screen) {
        layout = MultiblockLayout.fit(screen, expanded);
        layout.placePage(main, title, edit, fullscreen, preview, blocks, true);
        rebuildOptions();
        return Size.of(layout.width(), layout.height());
    }

    private String structureName() {
        return definition.getStructureOrder().get(selectedStructure);
    }

    private void showCandidates(StructurePreview.Cell selected) {
        preview.clearCandidates();
        var seen = new ReferenceOpenHashSet<PatternPredicate>();
        for (var contribution : selected.contributions()) {
            var request = info.getStructures().get(contribution.structureName());
            var layout = definition.getPattern(contribution.structureName())
                    .expandLayout(request.repetitions().toIntArray(), request.choices());
            var key = contribution.cellKey();
            for (var cell : layout.getCells()) {
                if (cell.unit() != key.unitIndex() || cell.repetition() != key.repetition() ||
                        cell.inner() != key.innerSlice() || cell.row() != key.row() || cell.column() != key.column())
                    continue;
                var predicate = cell.predicate();
                if (!seen.add(predicate)) break;
                Stream.concat(predicate.common.stream(), predicate.limited.stream()).forEach(rule -> {
                    for (var choice : rule.getPreviewChoices(definition)) {
                        var items = choice.candidates().stream().map(MultiblockBlockInfo::getItemStackForm)
                                .filter(item -> !item.isEmpty()).collect(ObjectImmutableList.toList());
                        var tips = new ObjectArrayList<>(choice.getTooltips(predicate));
                        tips.addAll(rule.getToolTips(null));
                        preview.addCandidates(items, tips);
                    }
                });
                break;
            }
        }
    }

    private void rebuildOptions() {
        options.begin(layout.sidebar(), expanded);
        String name = structureName();
        var structure = pendingStructures.getOrDefault(name, info.getStructures().get(name));
        var order = definition.getStructureOrder();
        if (order.size() > 1) {
            options.step(displayName(name), () -> switchStructure(-1), () -> switchStructure(1), true, true);
            boolean selected = info.getIncluded().contains(name);
            boolean required = info.getIncluded().stream()
                    .anyMatch(included -> info.getStructures().get(included).mode() == StructureOperation.BUILD &&
                            definition.getRequiredStructures(included).contains(name));
            boolean locked = required || selected && info.getIncluded().size() == 1;
            options.row(text(locked ? "required" : selected ? "selected" : "unselected"),
                    () -> applyChange(() -> info.setIncluded(name, !selected))).setActive(!locked);
        }
        options.toggle(text("casings"), info.isNoHatchMode(),
                () -> applyChange(() -> info.setNoHatchMode(!info.isNoHatchMode())));
        if (definition.isAllowFlip()) {
            options.row(text("flip", text(structure.flipMode() ? "on" : "off")),
                    () -> changeStructure(value -> value.withFlipMode(!value.flipMode())));
        }
        var pattern = definition.getPattern(name);
        options.parameters(pattern, structure.repetitions().toIntArray(), structure.choices(),
                Object2IntMaps.emptyMap(), (dimension, value) -> {
                    var current = pendingStructures.getOrDefault(name, info.getStructures().get(name));
                    int[] resized = pattern.resizeLayout(current.repetitions().toIntArray(), current.choices(),
                            dimension.index(), value);
                    pendingStructures.put(name, new BatchPlanner().normalizeChoices(definition,
                            current.withRepetitions(new IntArrayList(resized))));
                }, (key, value) -> changeStructure(current -> current.withChoice(key, value)),
                () -> dimensionTicks = 5);
        options.finish(layout.sideX(), layout.top(), layout.contentHeight());
        var choices = new BatchPlanner().activeTierChoiceOptions(definition, info.getStructures().get(name));
        blocks.setChoices(choices, structure.tierChoices());
        boolean available = !choices.isEmpty();
        edit.setActive(available);
        if (!available) {
            editing = false;
            edit.setText(text("edit"));
            edit.getStyle().tooltips(text("edit"));
            blocks.setDisplay(false);
            blocks.close();
        }
    }

    private void switchStructure(int delta) {
        selectedStructure = Math.floorMod(selectedStructure + delta, definition.getStructureOrder().size());
        blocks.close();
        options.verticalScroller.setNormalizedValue(0);
        rebuildOptions();
    }

    private void openFullscreen() {
        var client = Minecraft.getInstance();
        var parent = client.screen;
        var root = new PatternPreviewWidget(info, true);
        root.selectedStructure = selectedStructure;
        root.pendingStructures.putAll(pendingStructures);
        root.dimensionTicks = dimensionTicks;
        pendingStructures.clear();
        dimensionTicks = 0;
        root.rebuildOptions();
        client.setScreen(new ModularUIScreen(ModularUI.of(UI.of(root, root::resize)), definition.getBlock().getName()) {

            @Override
            public void onClose() {
                selectedStructure = root.selectedStructure;
                pendingStructures.putAll(root.pendingStructures);
                dimensionTicks = root.dimensionTicks;
                root.pendingStructures.clear();
                root.dimensionTicks = 0;
                if (dimensionTicks == 0) publishPreview();
                else rebuildOptions();
                info.setResuming(true);
                try {
                    client.setScreen(parent);
                } finally {
                    info.setResuming(false);
                }
            }
        });
    }

    private void changeStructure(UnaryOperator<StructureRequest> update) {
        if (dimensionTicks > 0) {
            String name = structureName();
            pendingStructures.put(name,
                    new BatchPlanner().normalizeChoices(definition,
                            update.apply(pendingStructures.getOrDefault(name, info.getStructures().get(name)))));
            dimensionTicks = 5;
            rebuildOptions();
            return;
        }
        applyChange(() -> info.setStructure(new BatchPlanner().normalizeChoices(definition,
                update.apply(info.getStructures().get(structureName())))));
    }

    private void applyChange(Runnable update) {
        try {
            update.run();
            if (dimensionTicks == 0) publishPreview();
            else {
                dimensionTicks = 5;
                rebuildOptions();
            }
        } catch (RuntimeException exception) {
            showFailure(exception);
        }
    }

    private void publishPreview() {
        var resolved = info.resolvePreview();
        observedGeneration = resolved.generation();
        preview.setPreview(resolved.value());
        if (options.editing()) refreshOptions = true;
        else rebuildOptions();
        blocks.setInteractive(true);
    }

    private void showFailure(RuntimeException exception) {
        observedGeneration = StructurePatternRegistry.generation();
        GTPM.LOGGER.error("Failed to resolve multiblock preview for {}", definition.getId(), exception);
        preview.setPreview(new StructurePreview(definition.getId(), "reload-" + observedGeneration, false,
                ObjectList.of(), ObjectList.of(), ObjectList.of()));
        blocks.setInteractive(false);
        options.interactive(false);
    }

    @Override
    public void screenTick() {
        super.screenTick();
        if (dimensionTicks > 0 && !options.hasError() &&
                --dimensionTicks == 0) {
            applyChange(() -> {
                pendingStructures.values().forEach(info::setStructure);
                pendingStructures.clear();
            });
        }
        if (refreshOptions && !options.editing()) {
            refreshOptions = false;
            rebuildOptions();
        }
        if (StructurePatternRegistry.generation() != observedGeneration) {
            pendingStructures.clear();
            dimensionTicks = 0;
            try {
                publishPreview();
            } catch (RuntimeException exception) {
                showFailure(exception);
            }
        }
    }

    @Override
    public void drawBackgroundAdditional(GUIContext context) {
        RenderSystem.enableBlend();
        super.drawBackgroundAdditional(context);
    }
}
