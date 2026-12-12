package com.modularmc.gtpm.common.machine.multiblock.part;

import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.blockentity.BlockEntityCreationInfo;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.element.GTComponentPanelElement;
import com.modularmc.gtpm.api.gui.element.GTItemSlotElement;
import com.modularmc.gtpm.api.gui.element.GTScrollerViewElement;
import com.modularmc.gtpm.api.gui.factory.MachineUIHolder;
import com.modularmc.gtpm.api.gui.fancy.TooltipsPanel;
import com.modularmc.gtpm.api.item.tool.GTToolType;
import com.modularmc.gtpm.api.item.tool.ToolHelper;
import com.modularmc.gtpm.api.machine.TickableSubscription;
import com.modularmc.gtpm.api.machine.feature.multiblock.IMaintenanceMachine;
import com.modularmc.gtpm.api.machine.multiblock.part.TieredPartMachine;
import com.modularmc.gtpm.api.machine.property.GTMachineModelProperties;
import com.modularmc.gtpm.api.machine.trait.NotifiableItemStackHandler;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.annotations.SyncToClient;
import com.modularmc.gtpm.api.sync_system.rpc.RPCMethod;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.client.model.machine.MachineRenderState;
import com.modularmc.gtpm.common.data.GTItems;
import com.modularmc.gtpm.common.data.machines.tooltip.MaintenanceTooltips;
import com.modularmc.gtpm.utils.ExtendedUseOnContext;
import com.modularmc.gtpm.utils.FormattingUtil;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.ScrollDisplay;
import com.lowdragmc.lowdraglib2.gui.ui.data.ScrollerMode;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleSupplier;

import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

@TransVariants(keyPrefix = "gtpm",
               value = {
                       @Variant(id = "machine.maintenance_hatch_tape_slot.tooltip",
                                source = "Insert Tape to prevent problems",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "放入胶带以防止出现故障")),
                       @Variant(id = "machine.maintenance_hatch_tool_slot.tooltip",
                                source = "Click slot with empty hand when required tools are in inventory to solve problems",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "所需工具处于物品栏时空手点击该槽位来维护")),
                       @Variant(id = "maintenance.configurable_duration.modify",
                                source = "Modify Duration:",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "修改耗时：")),
                       @Variant(id = "maintenance.configurable_duration",
                                source = "Duration: %fx",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "处理耗时：%fx")),
                       @Variant(id = "maintenance.configurable_duration.unchanged_description",
                                source = "Recipes will run at normal speed. Change configuration to update.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "配方以正常速度运行。更改配置以更新。")),
                       @Variant(id = "maintenance.configurable_duration.changed_description",
                                source = "Recipes will run with %fx duration, applied before overclocking.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "配方处理速度现为正常速度（不计超频）的%f倍。")),
                       @Variant(id = "maintenance.configurable_time",
                                source = "Time: %fx",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "故障概率：%fx")),
                       @Variant(id = "maintenance.configurable_time.unchanged_description",
                                source = "Maintenance problems will occur at normal rate. Change configuration to update.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "故障的发生概率为正常值。更改配置以更新。")),
                       @Variant(id = "maintenance.configurable_time.changed_description",
                                source = "Maintenance problems will occur at %fx the normal rate.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "故障的发生概率现为正常值的%f倍。")),
               })
public class MaintenanceHatchPartMachine extends TieredPartMachine
                                         implements IMaintenanceMachine {

    private static final float MAX_DURATION_MULTIPLIER = 1.1f;
    private static final float MIN_DURATION_MULTIPLIER = 0.9f;
    private static final float DURATION_ACTION_AMOUNT = 0.01f;
    @Getter
    private final boolean isConfigurable;
    @SaveField
    private final NotifiableItemStackHandler itemStackHandler;
    @Getter
    @SaveField
    @SyncToClient
    private boolean isTaped;
    @Getter
    @Setter
    @SaveField
    protected int timeActive;
    @Getter
    @SaveField
    @SyncToClient
    protected byte maintenanceProblems = startProblems();
    @Getter
    @SaveField
    @SyncToClient
    private float durationMultiplier = 1f;
    @Nullable
    protected TickableSubscription maintenanceSubs;

    public MaintenanceHatchPartMachine(BlockEntityCreationInfo info, boolean isConfigurable) {
        super(info, isConfigurable ? GTValues.HV : GTValues.LV);
        this.isConfigurable = isConfigurable;
        this.itemStackHandler = attachTrait(createInventory());
        this.itemStackHandler.setFilter(itemStack -> itemStack.is(GTItems.DUCT_TAPE.get()));
    }

    //////////////////////////////////////
    // ****** Initialization ******//
    //////////////////////////////////////
    protected NotifiableItemStackHandler createInventory() {
        return new NotifiableItemStackHandler(1, IO.BOTH, IO.BOTH);
    }

    @Override
    public byte startProblems() {
        return ALL_PROBLEMS;
    }

    //////////////////////////////////////
    // ********* Logic **********//
    //////////////////////////////////////
    @Override
    public void setMaintenanceProblems(byte problems) {
        this.maintenanceProblems = problems;
        updateMaintenanceSubscription();
        syncDataHolder.markClientSyncFieldDirty("maintenanceProblems");
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!isRemote()) {
            updateMaintenanceSubscription();

            // fix the model being invalid after the tape property rename
            MachineRenderState renderState = getRenderState();
            if (renderState.hasProperty(GTMachineModelProperties.IS_TAPED) &&
                    this.isTaped != renderState.getValue(GTMachineModelProperties.IS_TAPED)) {
                setRenderState(renderState.setValue(GTMachineModelProperties.IS_TAPED, this.isTaped));
            }
        }
    }

    protected void updateMaintenanceSubscription() {
        if (hasMaintenanceProblems()) {
            maintenanceSubs = subscribeServerTick(maintenanceSubs, this::update);
        } else if (maintenanceSubs != null) {
            maintenanceSubs.unsubscribe();
            maintenanceSubs = null;
        }
    }

    public void update() {
        if (getOffsetTimer() % 20 == 0) {
            if (hasMaintenanceProblems()) {
                if (consumeDuctTape(this.itemStackHandler, 0)) {
                    fixAllMaintenanceProblems();
                    setTaped(true);
                }
            } else {
                updateMaintenanceSubscription();
            }
        }
    }

    /**
     * Fixes the maintenance problems of this hatch's Multiblock Controller
     *
     * @param entityPlayer the player performing the fixing
     */
    private void fixMaintenanceProblems(@Nullable Player entityPlayer) {
        if (!hasMaintenanceProblems())
            return;

        if (entityPlayer != null) {
            // Fix automatically on slot click by player in Creative Mode
            if (entityPlayer.isCreative()) {
                fixAllMaintenanceProblems();
                return;
            }
            // Then for every slot in the player's main inventory, try to duct tape fix
            for (int i = 0; i < entityPlayer.getInventory().items.size(); i++) {
                if (consumeDuctTape(new InvWrapper(entityPlayer.getInventory()), i)) {
                    fixAllMaintenanceProblems();
                    setTaped(true);
                    return;
                }
            }
            // Lastly for each problem the multi has, try to fix with tools
            fixProblemsWithTools(getMaintenanceProblems(), entityPlayer);
        }
    }

    /**
     *
     * Handles duct taping for manual and auto-taping use
     *
     * @param handler is the handler to get duct tape from
     * @param slot    is the inventory slot to check for tape
     * @return true if tape was consumed, else false
     */
    private boolean consumeDuctTape(IItemHandler handler, int slot) {
        var stored = handler.getStackInSlot(slot);
        if (!stored.isEmpty() && stored.is(GTItems.DUCT_TAPE.get())) {
            return handler.extractItem(slot, 1, false).is(GTItems.DUCT_TAPE.get());
        }
        return false;
    }

    private boolean consumeDuctTape(Player player, InteractionHand hand) {
        var held = player.getItemInHand(hand);
        if (!held.isEmpty() && held.is(GTItems.DUCT_TAPE.get())) {
            if (!player.isCreative()) {
                held.shrink(1);
            }
            return true;
        }
        return false;
    }

    /**
     * Attempts to fix a provided maintenance problem with a tool in the player's
     * inventory, if the tool exists.
     *
     * @param problems     Problem Flags
     * @param entityPlayer Target Player which their inventory would be scanned for tools to fix
     */
    private void fixProblemsWithTools(byte problems, Player entityPlayer) {
        List<@Nullable GTToolType> toolsToMatch = Arrays.asList(new GTToolType[6]);
        boolean proceed = false;
        for (byte index = 0; index < 6; index++) {
            if (((problems >> index) & 1) == 0) {
                proceed = true;
                switch (index) {
                    case 0 -> toolsToMatch.set(0, GTToolType.WRENCH);
                    case 1 -> toolsToMatch.set(1, GTToolType.SCREWDRIVER);
                    case 2 -> toolsToMatch.set(2, GTToolType.SOFT_MALLET);
                    case 3 -> toolsToMatch.set(3, GTToolType.HARD_HAMMER);
                    case 4 -> toolsToMatch.set(4, GTToolType.WIRE_CUTTER);
                    case 5 -> toolsToMatch.set(5, GTToolType.CROWBAR);
                }
            }
        }
        if (!proceed) {
            return;
        }

        for (int i = 0; i < toolsToMatch.size(); i++) {
            GTToolType toolToMatch = toolsToMatch.get(i);
            if (toolToMatch != null) {
                // Try to use the item in the player's "hand" (under the cursor)
                ItemStack heldItem = entityPlayer.containerMenu.getCarried();
                if (ToolHelper.is(heldItem, toolToMatch)) {
                    fixProblemWithTool(i, heldItem, entityPlayer);

                    if (allMaintenanceToolsMatched(toolsToMatch)) {
                        return;
                    }
                }

                // Then try all the remaining inventory slots
                for (ItemStack itemStack : entityPlayer.getInventory().items) {
                    if (ToolHelper.is(itemStack, toolToMatch)) {
                        fixProblemWithTool(i, itemStack, entityPlayer);

                        if (allMaintenanceToolsMatched(toolsToMatch)) {
                            return;
                        }
                    }
                }

                if (entityPlayer instanceof ServerPlayer player) {
                    for (ItemStack stack : entityPlayer.getInventory().items) {
                        if (ToolHelper.is(stack, toolToMatch)) {
                            setMaintenanceFixed(i);
                            ToolHelper.damageItem(stack, player, 1);
                            if (allMaintenanceToolsMatched(toolsToMatch)) {
                                return;
                            }
                        }
                    }
                }

            }
        }
    }

    private void fixProblemWithTool(int problemIndex, ItemStack stack, Player player) {
        setMaintenanceFixed(problemIndex);
        if (player instanceof ServerPlayer serverPlayer) {
            ToolHelper.damageItem(stack, serverPlayer, 1);
        }
        setTaped(false);
    }

    /**
     * Fixes every maintenance problem of the controller
     */
    public void fixAllMaintenanceProblems() {
        for (int i = 0; i < 6; i++) setMaintenanceFixed(i);
    }

    @Override
    public boolean isFullAuto() {
        return false;
    }

    @Override
    public void setTaped(boolean isTaped) {
        if (this.isTaped != isTaped) {
            this.isTaped = isTaped;
            setRenderState(getRenderState().setValue(GTMachineModelProperties.IS_TAPED, isTaped));
        }
    }

    @Override
    public float getTimeMultiplier() {
        return timeMultiplierOf(durationMultiplier);
    }

    private static float timeMultiplierOf(float durationMultiplier) {
        float result = durationMultiplier < 1.0f ? -20 * durationMultiplier + 21 : -8 * durationMultiplier + 9;
        return BigDecimal.valueOf(result)
                .setScale(2, RoundingMode.HALF_UP)
                .floatValue();
    }

    public static TipSpec configurableTips() {
        return MaintenanceTooltips.maintenance(REGISTRATE.tips("configurable_maintenance_hatch", (tips, text) -> {
            var example = text.template(lang -> lang.source("Duration ×%s, maintenance check rate ×%s")
                    .translation(MinecraftLocale.ZH_CN, "配方耗时 ×%s，维护检查频率 ×%s"));
            var current = text.template(lang -> lang.source("Current setting: §f%s×§7 duration, §f%s×§7 check rate")
                    .translation(MinecraftLocale.ZH_CN, "当前设定：耗时 §f%s×§7，检查频率 §f%s×"));
            String min = FormattingUtil.formatNumber2Places(MIN_DURATION_MULTIPLIER);
            String max = FormattingUtil.formatNumber2Places(MAX_DURATION_MULTIPLIER);
            tips.line(TipRole.SUMMARY,
                    text.line(lang -> lang.source("Adjusts recipe duration and maintenance check rate")
                            .translation(MinecraftLocale.ZH_CN, "调节配方耗时与维护检查频率")))
                    .line(TipRole.STAT, text.line(lang -> lang.source("Recipe Duration Multiplier: §f%s× to %s×")
                            .translation(MinecraftLocale.ZH_CN, "配方耗时倍率：§f%s× 至 %s×"), min, max))
                    .dynamicLine(TipRole.STAT, context -> {
                        if (context.machine() instanceof MaintenanceHatchPartMachine hatch) {
                            return current.component(FormattingUtil.formatNumber2Places(hatch.getDurationMultiplier()),
                                    FormattingUtil.formatNumber2Places(hatch.getTimeMultiplier()));
                        }
                        return null;
                    })
                    .details(TipSpec.builder()
                            .line(TipRole.DETAIL, example.component(min,
                                    FormattingUtil.formatNumber2Places(timeMultiplierOf(MIN_DURATION_MULTIPLIER))))
                            .line(TipRole.DETAIL, example.component(max,
                                    FormattingUtil.formatNumber2Places(timeMultiplierOf(MAX_DURATION_MULTIPLIER))))
                            .line(TipRole.DETAIL,
                                    text.line(lang -> lang
                                            .source("Shorter recipes increase the rate of maintenance checks")
                                            .translation(MinecraftLocale.ZH_CN, "缩短配方耗时时，维护检查会更加频繁")))
                            .build());
        }));
    }

    //////////////////////////////////////
    // ******* INTERACTION *******//
    //////////////////////////////////////

    @Override
    public InteractionResult onUseWithItem(ExtendedUseOnContext context) {
        if (hasMaintenanceProblems()) {
            if (consumeDuctTape(context.getPlayer(), context.getHand())) {
                fixAllMaintenanceProblems();
                setTaped(true);
                return InteractionResult.SUCCESS;
            }
        }
        return super.onUseWithItem(context);
    }

    //////////////////////////////////////
    // ******** GUI *********//
    //////////////////////////////////////

    @Override
    public UI createUI(Player player, MachineUIHolder holder) {
        int rootWidth = isConfigurable ? 150 : 8 + 18;
        int rootHeight = isConfigurable ? 70 : 8 + 20 + 18;
        UIElement root = new UIElement();
        UITemplate.setBounds(root, 0, 0, rootWidth, rootHeight);
        root.style(style -> style.backgroundTexture(GuiTextures.BACKGROUND_INVERSE));
        if (isConfigurable) {
            GTScrollerViewElement display = new GTScrollerViewElement(4, 4, rootWidth - 8, rootHeight - 8);
            display.viewPort(port -> port.layout(layout -> layout.paddingAll(0))
                    .style(style -> style.backgroundTexture(GuiTextures.DISPLAY)));
            display.scrollerStyle(style -> style.mode(ScrollerMode.VERTICAL)
                    .verticalScrollDisplay(ScrollDisplay.NEVER).horizontalScrollDisplay(ScrollDisplay.NEVER)
                    .minScrollPixel(13).maxScrollPixel(13));
            display.addScrollViewChild(createDurationPanel(player, holder));
            root.addChild(display);
        }
        root.addChild(createDuctTapeSlot(rootWidth));
        root.addChild(createMaintenanceButton(player, holder, rootWidth));
        return UI.of(root);
    }

    private GTComponentPanelElement createDurationPanel(Player player, MachineUIHolder holder) {
        return new GTComponentPanelElement(4, 5, list -> {
            list.add(getTextWidgetText("duration", this::getDurationMultiplier));
            list.add(getTextWidgetText("time", this::getTimeMultiplier));
            var buttonText = Component.translatable("gtpm.maintenance.configurable_duration.modify");
            buttonText.append(" ");
            buttonText.append(GTComponentPanelElement.withButton(Component.literal("[-]"), "sub"));
            buttonText.append(" ");
            buttonText.append(GTComponentPanelElement.withButton(Component.literal("[+]"), "add"));
            list.add(buttonText);
        }).setMaxWidthLimit(150 - 8 - 8 - 4).clickHandler((componentData, clickData) -> {
            switch (componentData) {
                case "sub" -> adjustDuration(player, holder, -1);
                case "add" -> adjustDuration(player, holder, 1);
                default -> throw new IllegalArgumentException("Unknown maintenance duration action: " + componentData);
            }
        });
    }

    private GTItemSlotElement createDuctTapeSlot(int rootWidth) {
        GTItemSlotElement slot = new GTItemSlotElement(itemStackHandler, 0)
                .setBackgroundTexture(GuiTextures.group(GuiTextures.SLOT, GuiTextures.DUCT_TAPE_OVERLAY))
                .setOnAddedTooltips((slotElement, tooltips) -> tooltips.add(Component.translatable(
                        "gtpm.machine.maintenance_hatch_tape_slot.tooltip")));
        return UITemplate.setBounds(slot, rootWidth - 4 - 18, 4, 18, 18);
    }

    private GTButtonElement createMaintenanceButton(Player player, MachineUIHolder holder, int rootWidth) {
        GTButtonElement button = new GTButtonElement(rootWidth - 4 - 18, 4 + 20, 18, 18,
                GuiTextures.MAINTENANCE_BUTTON, event -> fixMaintenanceProblems(player, holder));
        button.style(style -> style.tooltips("gtpm.machine.maintenance_hatch_tool_slot.tooltip"));
        return button;
    }

    private static Component getTextWidgetText(String type, DoubleSupplier multiplier) {
        Component tooltip;
        if (multiplier.getAsDouble() == 1.0) {
            tooltip = Component.translatable("gtpm.maintenance.configurable_" + type + ".unchanged_description");
        } else {
            tooltip = Component.translatable("gtpm.maintenance.configurable_" + type + ".changed_description",
                    FormattingUtil.formatNumber2Places(multiplier.getAsDouble()));
        }
        return Component
                .translatable("gtpm.maintenance.configurable_" + type,
                        FormattingUtil.formatNumber2Places(multiplier.getAsDouble()))
                .setStyle(Style.EMPTY.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, tooltip)));
    }

    private void adjustDuration(Player player, MachineUIHolder holder, int direction) {
        adjustDurationMultiplier(direction);
        if (player.level().isClientSide()) {
            holder.getMachine().rpcToServer("adjustDurationMultiplier", direction);
        }
    }

    private void fixMaintenanceProblems(Player player, MachineUIHolder holder) {
        if (player.level().isClientSide()) {
            holder.getMachine().rpcToServer("fixMaintenanceProblemsForAction");
        } else if (player instanceof ServerPlayer serverPlayer) {
            fixMaintenanceProblems(serverPlayer);
        }
    }

    @RPCMethod
    @ApiStatus.Internal
    public void fixMaintenanceProblemsForAction(@NotNull ServerPlayer player) {
        fixMaintenanceProblems(player);
    }

    @RPCMethod
    private void adjustDurationMultiplier(int direction) {
        if (!isConfigurable) {
            return;
        }
        setDurationMultiplier(Mth.clamp(durationMultiplier + direction * DURATION_ACTION_AMOUNT,
                MIN_DURATION_MULTIPLIER, MAX_DURATION_MULTIPLIER));
    }

    private void setDurationMultiplier(float durationMultiplier) {
        this.durationMultiplier = durationMultiplier;
        syncDataHolder.markClientSyncFieldDirty("durationMultiplier");
    }

    private static boolean allMaintenanceToolsMatched(List<@Nullable GTToolType> toolsToMatch) {
        for (GTToolType toolToMatch : toolsToMatch) {
            if (toolToMatch != null) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void attachTooltips(TooltipsPanel panel) {
        attachMaintenanceTooltips(panel);
    }
}
