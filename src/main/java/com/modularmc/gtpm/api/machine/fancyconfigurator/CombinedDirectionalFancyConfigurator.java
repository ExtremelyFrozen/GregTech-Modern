package com.modularmc.gtpm.api.machine.fancyconfigurator;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.api.gui.ColorPattern;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTItemSlotElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.element.GTToggleButtonElement;
import com.modularmc.gtpm.api.gui.factory.CoverUIHelper;
import com.modularmc.gtpm.api.gui.factory.GTMachineUIContainerMenu;
import com.modularmc.gtpm.api.gui.fancy.FancyMachineUIWidget;
import com.modularmc.gtpm.api.gui.fancy.IFancyUIProvider;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.machine.MachineCoverContainer;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.machine.feature.DirectionalAutoOutputMachine;
import com.modularmc.gtpm.client.gui.fancy.DirectionalSceneFactory;
import com.modularmc.gtpm.common.machine.trait.AutoOutputTrait;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import it.unimi.dsi.fastutil.objects.ObjectList;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Fancy side page that composes directional machine controls around one shared scene.
 */
@TransVariants(keyPrefix = "gtpm.gui",
               value = {
                       @Variant(id = "auto_output.name",
                                source = "auto",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "自动")),
                       @Variant(id = "directional_setting.tab_tooltip",
                                source = "Change Directional Setting",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "更改方向设置")),
                       @Variant(id = "directional_setting.title",
                                source = "Directional Setting",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "方向设置")),
                       @Variant(id = "fluid_auto_output.disabled",
                                source = "Fluid Auto Output: §cDisabled",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "流体自动输出：§c已禁用")),
                       @Variant(id = "fluid_auto_output.enabled",
                                source = "Fluid Auto Output: §aEnabled",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "流体自动输出：§a已启用")),
                       @Variant(id = "fluid_auto_output.other_direction.0",
                                source = "Fluid Auto Output: §6Other Direction",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "流体自动输出：§6其他面")),
                       @Variant(id = "fluid_auto_output.other_direction.1",
                                source = "§7The machine's fluid output is set to another direction.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§7本机器的流体输出口不在当前面。")),
                       @Variant(id = "fluid_auto_output.other_direction.2",
                                source = "§7Click to move the output to the currently selected side.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7单击将输出口移动至当前面。")),
                       @Variant(id = "fluid_auto_output.unselected.0",
                                source = "Fluid Auto Output",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "流体自动输出")),
                       @Variant(id = "fluid_auto_output.unselected.1",
                                source = "§7Select a side of the machine to configure its output.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7选择机器的一面来配置输出。")),
                       @Variant(id = "item_auto_output.disabled",
                                source = "Item Auto Output: §cDisabled",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "物品自动输出：§c已禁用")),
                       @Variant(id = "item_auto_output.enabled",
                                source = "Item Auto Output: §aEnabled",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "物品自动输出：§a已启用")),
                       @Variant(id = "item_auto_output.other_direction.0",
                                source = "Item Auto Output: §6Other Direction",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "物品自动输出：§6其他面")),
                       @Variant(id = "item_auto_output.other_direction.1",
                                source = "§7The machine's item output is set to another direction.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§7本机器的物品输出口不在当前面。")),
                       @Variant(id = "item_auto_output.other_direction.2",
                                source = "§7Click to move the output to the currently selected side.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7单击将输出口移动至当前面。")),
                       @Variant(id = "item_auto_output.unselected.0",
                                source = "Item Auto Output",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "物品自动输出")),
                       @Variant(id = "item_auto_output.unselected.1",
                                source = "§7Select a side of the machine to configure its output.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7选择机器的一面来配置输出。")),
               })
public final class CombinedDirectionalFancyConfigurator implements IFancyUIProvider {

    public static final int PAGE_WIDTH = 168;
    public static final int PAGE_HEIGHT = 80;

    private static final int SCENE_MARGIN = 4;
    private static final int CONTROL_MARGIN = 6;
    private static final int CONTROL_SIZE = 18;
    private static final int CONTROL_GAP = 1;
    private static final int CONTROL_ROW_GAP = 3;
    private static final int CONTROL_GROUP_WIDTH = CONTROL_SIZE * 2 + CONTROL_GAP;
    private static final int ITEM_COLOR = 0xffff6e0f;
    private static final int FLUID_COLOR = 0xff00b4ff;

    private static final IGuiTexture ITEM_MODE_OFF = GuiTextures.group(
            GuiTextures.VANILLA_BUTTON,
            GuiTextures.IO_CONFIG_ITEM_MODES_BUTTON.getSubTexture(0, 0, 1, 1 / 3f));
    private static final IGuiTexture ITEM_MODE_OUTPUT = GuiTextures.group(
            GuiTextures.VANILLA_BUTTON,
            GuiTextures.IO_CONFIG_ITEM_MODES_BUTTON.getSubTexture(0, 1 / 3f, 1, 1 / 3f));
    private static final IGuiTexture ITEM_MODE_AUTO = GuiTextures.group(
            GuiTextures.VANILLA_BUTTON,
            GuiTextures.IO_CONFIG_ITEM_MODES_BUTTON.getSubTexture(0, 2 / 3f, 1, 1 / 3f));
    private static final IGuiTexture FLUID_MODE_OFF = GuiTextures.group(
            GuiTextures.VANILLA_BUTTON,
            GuiTextures.IO_CONFIG_FLUID_MODES_BUTTON.getSubTexture(0, 0, 1, 1 / 3f));
    private static final IGuiTexture FLUID_MODE_OUTPUT = GuiTextures.group(
            GuiTextures.VANILLA_BUTTON,
            GuiTextures.IO_CONFIG_FLUID_MODES_BUTTON.getSubTexture(0, 1 / 3f, 1, 1 / 3f));
    private static final IGuiTexture FLUID_MODE_AUTO = GuiTextures.group(
            GuiTextures.VANILLA_BUTTON,
            GuiTextures.IO_CONFIG_FLUID_MODES_BUTTON.getSubTexture(0, 2 / 3f, 1, 1 / 3f));
    private static final IGuiTexture COVER_CONFIG_TEXTURE = GuiTextures.group(GuiTextures.IO_CONFIG_COVER_SETTINGS);

    private final MetaMachine machine;
    private final Player player;
    private final MachineCoverContainer coverContainer;
    @Nullable
    private final DirectionalAutoOutputMachine output;

    private int pageWidth = PAGE_WIDTH;
    private int pageHeight = PAGE_HEIGHT;
    @Nullable
    private Direction selectedSide;

    enum OutputMode {
        OFF,
        OUTPUT,
        AUTO,
    }

    public CombinedDirectionalFancyConfigurator(MetaMachine machine, Player player) {
        this.machine = machine;
        this.player = player;
        this.coverContainer = machine.getCoverContainer();
        this.output = findDirectionalOutput(machine);
    }

    private static @Nullable DirectionalAutoOutputMachine findDirectionalOutput(MetaMachine machine) {
        DirectionalAutoOutputMachine output = machine instanceof DirectionalAutoOutputMachine directOutput ?
                directOutput : machine.getTrait(AutoOutputTrait.TYPE);
        if (output == null || (!output.supportsAutoOutputItems() && !output.supportsAutoOutputFluids())) {
            return null;
        }
        return output;
    }

    @Override
    public UIElement createUIWidget(FancyMachineUIWidget shell) {
        var frame = shell.getPageBounds();
        pageWidth = frame.width() - 2 * SCENE_MARGIN;
        pageHeight = frame.height();
        int sceneWidth = pageWidth - 2 * SCENE_MARGIN;
        int sceneHeight = pageHeight - 2 * SCENE_MARGIN;
        UIElement root = UITemplate.setBounds(new UIElement(), 0, 0, pageWidth, pageHeight);
        root.style(style -> style.backgroundTexture(GuiTextures.BACKGROUND_INVERSE));

        UIElement sceneContainer = UITemplate.setBounds(new UIElement(), SCENE_MARGIN, SCENE_MARGIN,
                sceneWidth, sceneHeight);
        sceneContainer.style(style -> style.backgroundTexture(ColorPattern.BLACK.rectTexture()));
        root.addChild(sceneContainer);

        if (supportsItemOutput()) {
            root.addChild(new ItemAutoOutputLabel(sceneWidth));
        }
        if (supportsFluidOutput()) {
            root.addChild(new FluidAutoOutputLabel(sceneWidth));
        }
        if (supportsItemOutput()) {
            root.addChild(createItemControls());
        }
        if (supportsFluidOutput()) {
            root.addChild(createFluidControls());
        }
        root.addChild(new CoverControls());

        if (machine.isRemote()) {
            GTPM.runOnClient(
                    () -> () -> DirectionalSceneFactory.attachScene(sceneContainer, machine, output,
                            sceneWidth, sceneHeight, this::handleSceneFaceClick));
        }
        return root;
    }

    @Override
    public IGuiTexture getTabIcon() {
        return GuiTextures.TOOL_COVER_SETTINGS;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gtpm.gui.directional_setting.title");
    }

    @Override
    public List<Component> getTabTooltips() {
        return ObjectList.of(Component.translatable("gtpm.gui.directional_setting.tab_tooltip"));
    }

    @Override
    public int getPageWidth() {
        return pageWidth;
    }

    @Override
    public int getPageHeight() {
        return pageHeight;
    }

    /** Checks that the editor still belongs to this page's selected machine face. */
    public boolean isSelectedDirection(BlockPos pos, Direction side) {
        return selectedSide == side && machine.getBlockPos().equals(pos);
    }

    boolean handleSceneFaceClick(Direction side, int button) {
        if (selectedSide != side) {
            if (player.containerMenu instanceof GTMachineUIContainerMenu menu) menu.closeDirectionalCover();
            selectedSide = side;
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && supportsItemOutput()) {
            configureSelectedItemOutputSide();
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && supportsFluidOutput()) {
            configureSelectedFluidOutputSide();
        }
        return true;
    }

    boolean configureSelectedItemOutputSide() {
        Direction side = selectedSide;
        if (side == null || !supportsItemOutput()) {
            return false;
        }
        if (output.getItemOutputDirection() == side) {
            output.setAllowAutoOutputItems(!output.isAutoOutputItems());
        } else {
            if (!output.canSetItemOutputDirection(side)) {
                return false;
            }
            output.setAllowAutoOutputItems(false);
            output.setItemOutputDirection(side);
        }
        return true;
    }

    boolean configureSelectedFluidOutputSide() {
        Direction side = selectedSide;
        if (side == null || !supportsFluidOutput()) {
            return false;
        }
        if (output.getFluidOutputDirection() == side) {
            output.setAllowAutoOutputFluids(!output.isAutoOutputFluids());
        } else {
            if (!output.canSetFluidOutputDirection(side)) {
                return false;
            }
            output.setAllowAutoOutputFluids(false);
            output.setFluidOutputDirection(side);
        }
        return true;
    }

    OutputMode getItemOutputMode() {
        Direction side = selectedSide;
        if (output == null || side == null || output.getItemOutputDirection() != side) {
            return OutputMode.OFF;
        }
        return output.isAutoOutputItems() ? OutputMode.AUTO : OutputMode.OUTPUT;
    }

    OutputMode getFluidOutputMode() {
        Direction side = selectedSide;
        if (output == null || side == null || output.getFluidOutputDirection() != side) {
            return OutputMode.OFF;
        }
        return output.isAutoOutputFluids() ? OutputMode.AUTO : OutputMode.OUTPUT;
    }

    private UIElement createItemControls() {
        UIElement controls = UITemplate.setBounds(new UIElement(), CONTROL_MARGIN,
                pageHeight - CONTROL_MARGIN - CONTROL_SIZE, CONTROL_GROUP_WIDTH, CONTROL_SIZE);
        controls.addChild(new ItemOutputModeButton());
        controls.addChild(new GTToggleButtonElement(CONTROL_SIZE + CONTROL_GAP, 0, CONTROL_SIZE, CONTROL_SIZE,
                GuiTextures.BUTTON_ITEM_OUTPUT,
                output::allowsItemInputFromOutputSide, output::setAllowItemInputFromOutputSide)
                .setShouldUseBaseBackground()
                .setTooltipText("gtpm.gui.item_auto_output.allow_input"));
        return controls;
    }

    private UIElement createFluidControls() {
        int y = pageHeight - CONTROL_MARGIN - CONTROL_SIZE;
        if (output.supportsAutoOutputItems()) {
            y -= CONTROL_SIZE + CONTROL_ROW_GAP;
        }
        UIElement controls = UITemplate.setBounds(new UIElement(), CONTROL_MARGIN, y,
                CONTROL_GROUP_WIDTH, CONTROL_SIZE);
        controls.addChild(new FluidOutputModeButton());
        controls.addChild(new GTToggleButtonElement(CONTROL_SIZE + CONTROL_GAP, 0, CONTROL_SIZE, CONTROL_SIZE,
                GuiTextures.BUTTON_FLUID_OUTPUT,
                output::allowsFluidInputFromOutputSide, output::setAllowFluidInputFromOutputSide)
                .setShouldUseBaseBackground()
                .setTooltipText("gtpm.gui.fluid_auto_output.allow_input"));
        return controls;
    }

    private boolean supportsItemOutput() {
        return output != null && output.supportsAutoOutputItems();
    }

    private boolean supportsFluidOutput() {
        return output != null && output.supportsAutoOutputFluids();
    }

    private @Nullable CoverBehavior getSelectedCover() {
        Direction side = selectedSide;
        return side == null ? null : coverContainer.getCoverAtSide(side);
    }

    private List<Component> getItemModeTooltips() {
        Direction side = selectedSide;
        if (side == null) {
            return ObjectList.of(Component.translatable("gtpm.gui.item_auto_output.unselected.0"),
                    Component.translatable("gtpm.gui.item_auto_output.unselected.1"));
        }
        if (output.getItemOutputDirection() != side) {
            return ObjectList.of(Component.translatable("gtpm.gui.item_auto_output.other_direction.0"),
                    Component.translatable("gtpm.gui.item_auto_output.other_direction.1"),
                    Component.translatable("gtpm.gui.item_auto_output.other_direction.2"));
        }
        return ObjectList.of(Component.translatable(output.isAutoOutputItems() ?
                "gtpm.gui.item_auto_output.enabled" : "gtpm.gui.item_auto_output.disabled"));
    }

    private IGuiTexture getItemModeTexture() {
        return switch (getItemOutputMode()) {
            case OFF -> ITEM_MODE_OFF;
            case OUTPUT -> ITEM_MODE_OUTPUT;
            case AUTO -> ITEM_MODE_AUTO;
        };
    }

    private List<Component> getFluidModeTooltips() {
        Direction side = selectedSide;
        if (side == null) {
            return ObjectList.of(Component.translatable("gtpm.gui.fluid_auto_output.unselected.0"),
                    Component.translatable("gtpm.gui.fluid_auto_output.unselected.1"));
        }
        if (output.getFluidOutputDirection() != side) {
            return ObjectList.of(Component.translatable("gtpm.gui.fluid_auto_output.other_direction.0"),
                    Component.translatable("gtpm.gui.fluid_auto_output.other_direction.1"),
                    Component.translatable("gtpm.gui.fluid_auto_output.other_direction.2"));
        }
        return ObjectList.of(Component.translatable(output.isAutoOutputFluids() ?
                "gtpm.gui.fluid_auto_output.enabled" : "gtpm.gui.fluid_auto_output.disabled"));
    }

    private IGuiTexture getFluidModeTexture() {
        return switch (getFluidOutputMode()) {
            case OFF -> FLUID_MODE_OFF;
            case OUTPUT -> FLUID_MODE_OUTPUT;
            case AUTO -> FLUID_MODE_AUTO;
        };
    }

    private final class ItemOutputModeButton extends GTButtonElement {

        private ItemOutputModeButton() {
            super(0, 0, CONTROL_SIZE, CONTROL_SIZE, ITEM_MODE_OFF,
                    CombinedDirectionalFancyConfigurator.this::onItemOutputModeClick);
            noText();
            refreshState();
        }

        @Override
        public void screenTick() {
            refreshState();
            super.screenTick();
        }

        private void refreshState() {
            setButtonTexture(getItemModeTexture());
            List<Component> tooltips = getItemModeTooltips();
            style(style -> style.tooltips(tooltips.toArray(Component[]::new)));
        }
    }

    private final class FluidOutputModeButton extends GTButtonElement {

        private FluidOutputModeButton() {
            super(0, 0, CONTROL_SIZE, CONTROL_SIZE, FLUID_MODE_OFF,
                    CombinedDirectionalFancyConfigurator.this::onFluidOutputModeClick);
            noText();
            refreshState();
        }

        @Override
        public void screenTick() {
            refreshState();
            super.screenTick();
        }

        private void refreshState() {
            setButtonTexture(getFluidModeTexture());
            List<Component> tooltips = getFluidModeTooltips();
            style(style -> style.tooltips(tooltips.toArray(Component[]::new)));
        }
    }

    private final class ItemAutoOutputLabel extends GTLabelElement {

        private ItemAutoOutputLabel(int sceneWidth) {
            super(SCENE_MARGIN, SCENE_MARGIN, sceneWidth / 2, 9,
                    Component.translatable("gtpm.gui.auto_output.name"));
            setTextColor(ITEM_COLOR);
            setTextShadow(false);
            setAllowHitTest(false);
            refreshVisibility();
        }

        @Override
        public void screenTick() {
            refreshVisibility();
            super.screenTick();
        }

        private void refreshVisibility() {
            setVisible(output.isAutoOutputItems() && output.getItemOutputDirection() != null);
        }
    }

    private final class FluidAutoOutputLabel extends GTLabelElement {

        private FluidAutoOutputLabel(int sceneWidth) {
            super(SCENE_MARGIN + sceneWidth / 2, SCENE_MARGIN, sceneWidth / 2, 9,
                    Component.translatable("gtpm.gui.auto_output.name"));
            setTextColor(FLUID_COLOR);
            setTextShadow(false);
            setTextAlignHorizontal(Horizontal.RIGHT);
            setAllowHitTest(false);
            refreshVisibility();
        }

        @Override
        public void screenTick() {
            refreshVisibility();
            super.screenTick();
        }

        private void refreshVisibility() {
            setVisible(output.isAutoOutputFluids() && output.getFluidOutputDirection() != null);
        }
    }

    // The parent must keep ticking while both controls are disabled, so selecting a face can reveal them.
    private final class CoverControls extends UIElement {

        private final GTButtonElement configure = new GTButtonElement(0, 0, CONTROL_SIZE, CONTROL_SIZE,
                COVER_CONFIG_TEXTURE, CombinedDirectionalFancyConfigurator.this::onCoverConfigClick).noText();
        private final GTItemSlotElement slot = new GTItemSlotElement();

        private CoverControls() {
            UITemplate.setBounds(this, pageWidth - CONTROL_MARGIN - CONTROL_GROUP_WIDTH,
                    pageHeight - CONTROL_MARGIN - CONTROL_SIZE, CONTROL_GROUP_WIDTH, CONTROL_SIZE);
            setAllowHitTest(false);
            UITemplate.setBounds(slot, CONTROL_SIZE + CONTROL_GAP, 0, CONTROL_SIZE, CONTROL_SIZE);
            slot.setCanPutItems(false).setCanTakeItems(false);
            slot.setBackgroundTexture(GuiTextures.group(GuiTextures.SLOT, GuiTextures.IO_CONFIG_COVER_SLOT_OVERLAY));
            slot.addEventListener(UIEvents.MOUSE_DOWN, CombinedDirectionalFancyConfigurator.this::onCoverSlotClick);
            addChildren(configure, slot);
            refreshState();
        }

        @Override
        public void screenTick() {
            refreshState();
            super.screenTick();
        }

        private void refreshState() {
            CoverBehavior cover = getSelectedCover();
            boolean configurable = cover != null && CoverUIHelper.canOpen(cover, player);
            configure.setVisible(configurable);
            configure.setActive(configurable);
            slot.setVisible(selectedSide != null);
            slot.setActive(selectedSide != null);
            ItemStack item = cover == null ? ItemStack.EMPTY : cover.getAttachItem();
            if (!ItemStack.matches(item, slot.getValue())) slot.setItem(item.copy(), false);
        }
    }

    private void onItemOutputModeClick(UIEvent event) {
        if (configureSelectedItemOutputSide()) {
            event.stopImmediatePropagation();
            event.hasHandler = true;
        }
    }

    private void onFluidOutputModeClick(UIEvent event) {
        if (configureSelectedFluidOutputSide()) {
            event.stopImmediatePropagation();
            event.hasHandler = true;
        }
    }

    private void onCoverSlotClick(UIEvent event) {
        Direction side = selectedSide;
        if (side == null || (event.button != GLFW.GLFW_MOUSE_BUTTON_LEFT &&
                event.button != GLFW.GLFW_MOUSE_BUTTON_RIGHT)) {
            return;
        }
        coverContainer.rpcToServer(player.containerMenu.getCarried().isEmpty() && getSelectedCover() != null ?
                "removeDirectionalCover" : "placeDirectionalCover", side);
        event.stopImmediatePropagation();
        event.hasHandler = true;
    }

    private void onCoverConfigClick(UIEvent event) {
        Direction side = selectedSide;
        CoverBehavior cover = getSelectedCover();
        if (side == null || cover == null || !CoverUIHelper.canOpen(cover, player)) {
            return;
        }
        if (player.containerMenu instanceof GTMachineUIContainerMenu menu && menu.getDirectionalCover() != null) {
            menu.closeDirectionalCover();
        } else {
            coverContainer.rpcToServer("openDirectionalCover", player.containerMenu.containerId, side);
        }
        event.stopImmediatePropagation();
        event.hasHandler = true;
    }
}
