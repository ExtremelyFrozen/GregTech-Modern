package com.modularmc.gtpm.common.machine.multiblock.electric.research;

import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.blockentity.BlockEntityCreationInfo;
import com.modularmc.gtpm.api.capability.*;
import com.modularmc.gtpm.api.capability.recipe.EURecipeCapability;
import com.modularmc.gtpm.api.capability.recipe.FluidRecipeCapability;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.computation.ComputationProducer;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTComponentPanelElement;
import com.modularmc.gtpm.api.gui.element.GTImageElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.element.GTProgressBarElement;
import com.modularmc.gtpm.api.gui.element.GTScrollerViewElement;
import com.modularmc.gtpm.api.gui.fancy.FancyMachineUIWidget;
import com.modularmc.gtpm.api.gui.fancy.TooltipsPanel;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.gui.texture.ProgressTexture;
import com.modularmc.gtpm.api.gui.util.TimedProgressSupplier;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.machine.TickableSubscription;
import com.modularmc.gtpm.api.machine.feature.multiblock.IMaintenanceMachine;
import com.modularmc.gtpm.api.machine.feature.multiblock.IMultiPart;
import com.modularmc.gtpm.api.machine.multiblock.MultiblockDisplayText;
import com.modularmc.gtpm.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.modularmc.gtpm.api.machine.trait.WorkLogic;
import com.modularmc.gtpm.api.misc.EnergyContainerList;
import com.modularmc.gtpm.api.multiblock.util.RelativeDirection;
import com.modularmc.gtpm.api.sync_system.SyncDataHolder;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.annotations.SyncToClient;
import com.modularmc.gtpm.api.sync_system.managed.ISyncManaged;
import com.modularmc.gtpm.api.transfer.fluid.FluidHandlerList;
import com.modularmc.gtpm.common.machine.multiblock.part.hpca.HPCAComponentPartMachine;
import com.modularmc.gtpm.common.machine.trait.hpca.HPCAComponentTrait;
import com.modularmc.gtpm.common.machine.trait.hpca.HPCAComputationProviderTrait;
import com.modularmc.gtpm.common.machine.trait.hpca.HPCACoolantProviderTrait;
import com.modularmc.gtpm.config.GTPMConfigHolder;
import com.modularmc.gtpm.utils.GTTransferUtils;
import com.modularmc.gtpm.utils.GTUtil;

import com.modularmc.mmclutils.utils.NumberUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.FillDirection;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.ScrollDisplay;
import com.lowdragmc.lowdraglib2.gui.ui.data.ScrollerMode;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;
import com.lowdragmc.lowdraglib2.gui.ui.event.HoverTooltips;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import lombok.AccessLevel;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.DoubleSupplier;
import java.util.function.IntFunction;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.modularmc.gtpm.data.recipe.CustomTags.HPCA_COOLANTS;

@TransVariants(keyPrefix = "gtpm",
               value = {
                       @Variant(id = "multiblock.computation.non_bridging",
                                source = "Non-bridging connection found",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "发现非桥接连接")),
                       @Variant(id = "multiblock.computation.non_bridging.detailed",
                                source = "A Reception Hatch is linked to a machine which cannot bridge",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "算力数据仓与一台无法桥接的机器连接")),
                       @Variant(id = "multiblock.hpca.computation",
                                source = "Providing: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "提供：%s")),
                       @Variant(id = "multiblock.hpca.energy",
                                source = "Using: %s / %s EU/t (%s)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "使用：%s / %s EU/t (%s)")),
                       @Variant(id = "multiblock.hpca.error_damaged",
                                source = "Damaged component in structure!",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "计算组件损坏！")),
                       @Variant(id = "multiblock.hpca.error_temperature",
                                source = "Temperature above 100C, components may be damaged!",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "温度超过100℃，可能导致计算组件损坏！")),
                       @Variant(id = "multiblock.hpca.info_bridging_disabled",
                                source = "Bridging Disabled",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "桥接已关闭")),
                       @Variant(id = "multiblock.hpca.info_bridging_enabled",
                                source = "Bridging Enabled",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "桥接已启动")),
                       @Variant(id = "multiblock.hpca.info_coolant_name",
                                source = "PCB Coolant",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "多氯联苯冷却液")),
                       @Variant(id = "multiblock.hpca.info_max_computation",
                                source = "Max CWU/t: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "最大算力：%s")),
                       @Variant(id = "multiblock.hpca.info_max_coolant_required",
                                source = "Coolant Needed: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "冷却液需求：%s mB/t")),
                       @Variant(id = "multiblock.hpca.info_max_cooling_available",
                                source = "Cooling Available: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "冷却可用：%s")),
                       @Variant(id = "multiblock.hpca.info_max_cooling_demand",
                                source = "Cooling Demand: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "冷却需求：%s")),
                       @Variant(id = "multiblock.hpca.temperature",
                                source = "Temperature: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "温度：%s")),
                       @Variant(id = "multiblock.hpca.warning_low_cooling",
                                source = "- Not enough cooling",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "- 冷却不足")),
                       @Variant(id = "multiblock.hpca.warning_multiple_bridges",
                                source = "- Multiple bridges in structure (provides no additional benefit)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "- 多个桥接组件（没有额外好处）")),
                       @Variant(id = "multiblock.hpca.warning_no_computation",
                                source = "- No computation providers",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "- 没有计算组件")),
                       @Variant(id = "multiblock.hpca.warning_structure_header",
                                source = "Structure Warnings:",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "结构警告：")),
                       @Variant(id = "multiblock.hpca.warning_temperature",
                                source = "Temperature above 50C, components may be damaged at 100C!",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "温度超过50℃，超过100℃时可能导致计算组件损坏！")),
                       @Variant(id = "multiblock.hpca.warning_temperature_active_cool",
                                source = "Fully utilizing active coolers",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "充分利用主动冷却组件")),
                       @Variant(id = "universal.liters",
                                source = "%s mB",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s mB")),
                       @Variant(id = "multiblock.hpca.hover_for_info",
                                source = "Hover for details",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "悬停以显示细节")),
               })
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class HPCAMachine extends WorkableElectricMultiblockMachine
                         implements IOpticalComputationProvider, ComputationProducer {

    private static final int PAGE_WIDTH = 190;
    private static final int PAGE_HEIGHT = 125;

    private static final double IDLE_TEMPERATURE = 200;
    private static final double WARNING_TEMPERATURE = 500;
    private static final double DAMAGE_TEMPERATURE = 1000;

    private IMaintenanceMachine maintenance;
    private EnergyContainerList energyContainer;
    private IFluidHandler coolantHandler;
    @Getter(AccessLevel.PACKAGE)
    @SaveField
    @SyncToClient
    private final HPCAGridHandler hpcaHandler;
    @Getter(AccessLevel.PACKAGE)
    @SyncToClient
    private List<Component> hpcaInfoText = List.of();

    private boolean hasNotEnoughEnergy;

    @SaveField
    private double temperature = IDLE_TEMPERATURE; // start at idle temperature

    private final TimedProgressSupplier progressSupplier;

    @Nullable
    protected TickableSubscription tickSubs;

    public HPCAMachine(BlockEntityCreationInfo info) {
        super(info);
        this.energyContainer = EnergyContainerList.EMPTY;
        this.progressSupplier = new TimedProgressSupplier(200, 47, false);
        this.hpcaHandler = new HPCAGridHandler(this);
    }

    @Override
    public void formStructure(String structureName) {
        super.formStructure(structureName);
        if (!DEFAULT_STRUCTURE.equals(structureName)) return;
        List<IEnergyContainer> energyContainers = new ArrayList<>();
        List<IFluidHandler> coolantContainers = new ArrayList<>();
        List<HPCAComponentTrait> componentTraits = new ArrayList<>();
        Long2ObjectMap<IO> ioMap = getMultiblockState(DEFAULT_STRUCTURE).getFacts().getOrDefault("ioMap",
                Long2ObjectMaps.emptyMap());
        for (IMultiPart part : getParts()) {
            IO io = ioMap.getOrDefault(part.self().getBlockPos().asLong(), IO.BOTH);

            componentTraits.addAll(part.self().getTraits(HPCAComponentTrait.TYPE));

            if (part instanceof IMaintenanceMachine maintenanceMachine) {
                this.maintenance = maintenanceMachine;
            }
            if (io == IO.NONE || io == IO.OUT) continue;
            var handlerLists = part.getRecipeHandlers();
            for (var handlerList : handlerLists) {
                if (!handlerList.isValid(io)) continue;

                handlerList.getCapability(EURecipeCapability.CAP).stream()
                        .filter(IEnergyContainer.class::isInstance)
                        .map(IEnergyContainer.class::cast)
                        .forEach(energyContainers::add);
                handlerList.getCapability(FluidRecipeCapability.CAP).stream()
                        .filter(IFluidHandler.class::isInstance)
                        .map(IFluidHandler.class::cast)
                        .forEach(coolantContainers::add);
            }
        }
        this.energyContainer = new EnergyContainerList(energyContainers);
        this.coolantHandler = new FluidHandlerList(coolantContainers);
        this.hpcaHandler.onStructureForm(componentTraits);

        scheduleForNextServerTick(this::updateTickSubscription);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        scheduleForNextServerTick(this::updateTickSubscription);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        hpcaInfoText = List.of();
        if (tickSubs != null) {
            tickSubs.unsubscribe();
            tickSubs = null;
        }
    }

    protected void updateTickSubscription() {
        if (isFormed) {
            tickSubs = subscribeServerTick(tickSubs, this::tick);
        } else if (tickSubs != null) {
            tickSubs.unsubscribe();
            tickSubs = null;
        }
    }

    @Override
    public void invalidateStructure(String structureName) {
        super.invalidateStructure(structureName);
        if (!DEFAULT_STRUCTURE.equals(structureName)) return;
        this.updateActive(false);
        this.energyContainer = EnergyContainerList.EMPTY;
        this.hpcaHandler.onStructureInvalidate();
    }

    @Override
    public int requestCWUt(int cwut, boolean simulate, @NotNull Collection<IOpticalComputationProvider> seen) {
        seen.add(this);
        return isActive() && isWorkingEnabled() && !hasNotEnoughEnergy ? hpcaHandler.allocateCWUt(cwut, simulate) : 0;
    }

    @Override
    public int getMaxCWUt(@NotNull Collection<IOpticalComputationProvider> seen) {
        seen.add(this);
        return isActive() && isWorkingEnabled() ? hpcaHandler.getMaxCWUt() : 0;
    }

    @Override
    public boolean canBridge(@NotNull Collection<IOpticalComputationProvider> seen) {
        seen.add(this);
        // don't show a problem if the structure is not yet formed
        return !isFormed() || hpcaHandler.hasHPCABridge();
    }

    @Override
    public int getOfferedCWUt() {
        return isActive() && isWorkingEnabled() && !hasNotEnoughEnergy ? hpcaHandler.getMaxCWUt() : 0;
    }

    @Override
    public void applyProducedCWUt(int allocatedCWUt) {
        if (allocatedCWUt > 0) {
            hpcaHandler.setAllocatedCWUt(allocatedCWUt);
        }
    }

    @Override
    public boolean canBridgeComputation() {
        return hpcaHandler.hasHPCABridge();
    }

    public void tick() {
        if (isWorkingEnabled()) consumeEnergy();
        if (isActive()) {
            // forcibly use active coolers at full rate if temperature is half-way to damaging temperature
            double midpoint = (DAMAGE_TEMPERATURE - IDLE_TEMPERATURE) / 2;
            double temperatureChange = hpcaHandler.calculateTemperatureChange(coolantHandler, temperature >= midpoint) /
                    2.0;
            if (temperature + temperatureChange <= IDLE_TEMPERATURE) {
                temperature = IDLE_TEMPERATURE;
            } else {
                temperature += temperatureChange;
            }
            if (temperature >= DAMAGE_TEMPERATURE) {
                hpcaHandler.attemptDamageHPCA();
            }
            hpcaHandler.tick();
        } else {
            hpcaHandler.clearComputationCache();
            // passively cool (slowly) if not active
            temperature = Math.max(IDLE_TEMPERATURE, temperature - 0.25);
        }
        this.updateActive(this.getEnergyContainer().getEnergyStored() > 0);
    }

    private void updateActive(boolean active) {
        for (var part : getParts()) {
            part.self().getTraitOptional(HPCAComponentTrait.TYPE).ifPresent(t -> t.setActive(active));
        }
    }

    private void consumeEnergy() {
        long energyToConsume = hpcaHandler.getCurrentEUt();
        boolean hasMaintenance = GTPMConfigHolder.INSTANCE.machines.enableMaintenance && this.maintenance != null;
        if (hasMaintenance) {
            // 10% more energy per maintenance problem
            energyToConsume += maintenance.getNumMaintenanceProblems() * energyToConsume / 10;
        }

        if (this.hasNotEnoughEnergy && energyContainer.getInputPerSec() > 19L * energyToConsume) {
            this.hasNotEnoughEnergy = false;
        }

        if (this.energyContainer.getEnergyStored() >= energyToConsume) {
            if (!hasNotEnoughEnergy) {
                long consumed = this.energyContainer.removeEnergy(energyToConsume);
                if (consumed == energyToConsume) {
                    getWorkLogic().setStatus(WorkLogic.Status.WORKING);
                } else {
                    this.hasNotEnoughEnergy = true;
                    getWorkLogic().setWaiting(Component.translatable("gtpm.recipe_logic.insufficient_in")
                            .append(": ").append(EURecipeCapability.CAP.getName()));
                }
            }
        } else {
            this.hasNotEnoughEnergy = true;
            getWorkLogic().setWaiting(Component.translatable("gtpm.recipe_logic.insufficient_in")
                    .append(": ").append(EURecipeCapability.CAP.getName()));
        }
    }

    private void gatherClientComponentGrid() {
        if (!isRemote()) {
            return;
        }
        if (isFormed) {
            hpcaHandler.tryGatherClientComponents(getLevel(), getBlockPos(), getFrontFacing(), getUpwardsFacing(),
                    isFlipped);
        } else {
            hpcaHandler.clearClientComponents();
        }
    }

    private static final class HPCAStatusGridElement extends UIElement {

        private static final int GRID_SIZE = 3;
        private static final int ICON_SIZE = 13;
        private static final int ICON_STEP = 15;

        private final Supplier<List<Component>> tooltipSupplier;
        private final IntFunction<IGuiTexture> componentTextureSupplier;
        private final List<GTImageElement> componentImages = new ArrayList<>(GRID_SIZE * GRID_SIZE);

        private HPCAStatusGridElement(DoubleSupplier progressSupplier,
                                      Supplier<List<Component>> tooltipSupplier,
                                      IntFunction<IGuiTexture> componentTextureSupplier,
                                      ProgressTexture progressTexture) {
            this.tooltipSupplier = tooltipSupplier;
            this.componentTextureSupplier = componentTextureSupplier;
            UITemplate.setBounds(this, 134, 39, 47, 47);
            setId("hpca_status_grid");
            addEventListener(UIEvents.HOVER_TOOLTIPS, this::addInfoTooltip);

            GTProgressBarElement progress = new GTProgressBarElement(progressSupplier);
            progress.setProgressTexture(progressTexture.getEmptyBarArea(), progressTexture.getFilledBarArea());
            progress.setFillDirection(FillDirection.LEFT_TO_RIGHT);
            UITemplate.setBounds(progress, 0, 0, 47, 47);
            addChild(progress);

            for (int row = 0; row < GRID_SIZE; row++) {
                for (int column = 0; column < GRID_SIZE; column++) {
                    int index = row * GRID_SIZE + column;
                    GTImageElement image = new GTImageElement(
                            2 + ICON_STEP * column,
                            2 + ICON_STEP * row,
                            ICON_SIZE,
                            ICON_SIZE,
                            componentTextureSupplier.apply(index));
                    componentImages.add(image);
                    addChild(image);
                }
            }
        }

        @Override
        public void screenTick() {
            for (int index = 0; index < componentImages.size(); index++) {
                componentImages.get(index).setTexture(componentTextureSupplier.apply(index));
            }
            super.screenTick();
        }

        private void addInfoTooltip(UIEvent event) {
            List<Component> tooltips = tooltipSupplier.get();
            if (!tooltips.isEmpty()) {
                event.hoverTooltips = new HoverTooltips(tooltips, null, null, null);
            }
        }
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        boolean formed = isFormed();
        var display = MultiblockDisplayText.builder(textList, formed)
                .setWorkingStatus(true, hpcaHandler.cachedCWUt > 0) // transform into two-state system for display
                .setWorkingStatusKeys(
                        "gtpm.multiblock.idling",
                        "gtpm.multiblock.idling",
                        "gtpm.multiblock.data_bank.providing")
                .addCustom(tl -> {
                    if (formed) {
                        // Energy Usage
                        tl.add(Component.translatable(
                                "gtpm.multiblock.hpca.energy",
                                NumberUtils.formatGrouped(hpcaHandler.cachedEUt),
                                NumberUtils.formatGrouped(hpcaHandler.getMaxEUt()),
                                GTValues.VNF[GTUtil.getTierByVoltage(hpcaHandler.getMaxEUt())])
                                .withStyle(ChatFormatting.GRAY));

                        // Provided Computation
                        Component cwutInfo = Component.literal(
                                hpcaHandler.cachedCWUt + " / " + hpcaHandler.getMaxCWUt() + " CWU/t")
                                .withStyle(ChatFormatting.AQUA);
                        tl.add(Component.translatable(
                                "gtpm.multiblock.hpca.computation",
                                cwutInfo).withStyle(ChatFormatting.GRAY));
                    }
                })
                .addWorkingStatusLine()
                .addLowPowerLine(hasNotEnoughEnergy);
        if (formed) {
            var temperatureText = Component.literal(Math.round(temperature / 10.0) + "\u00B0C")
                    .withStyle(getDisplayTemperatureColor());
            textList.add(Component.translatable("gtpm.multiblock.hpca.temperature", temperatureText)
                    .withStyle(ChatFormatting.GRAY));
            if (temperature >= DAMAGE_TEMPERATURE) {
                textList.add(Component.translatable("gtpm.multiblock.hpca.error_temperature")
                        .withStyle(ChatFormatting.RED));
            } else if (temperature >= WARNING_TEMPERATURE) {
                textList.add(Component.translatable("gtpm.multiblock.hpca.warning_temperature")
                        .withStyle(ChatFormatting.YELLOW));
                if (isActive()) {
                    textList.add(Component.translatable("gtpm.multiblock.hpca.warning_temperature_active_cool")
                            .withStyle(ChatFormatting.GRAY));
                }
            }
            hpcaHandler.addWarnings(textList);
            hpcaHandler.addErrors(textList);
            if (maintenance != null) {
                display.addMaintenanceProblemLines(maintenance.getMaintenanceProblems());
            }
        }
        List<Component> info = formed ? hpcaHandler.createInfoText() : List.of();
        if (!hpcaInfoText.equals(info)) {
            hpcaInfoText = info;
        }
    }

    private ChatFormatting getDisplayTemperatureColor() {
        if (temperature < WARNING_TEMPERATURE) {
            return ChatFormatting.GREEN;
        } else if (temperature < 750) {
            return ChatFormatting.YELLOW;
        }
        return ChatFormatting.RED;
    }

    // Handles the logic of this structure's specific HPCA component grid
    public static class HPCAGridHandler implements ISyncManaged {

        @Getter
        private final SyncDataHolder syncDataHolder = new SyncDataHolder(this);

        @Nullable // for testing
        private final HPCAMachine controller;

        // structure info
        private final List<HPCAComponentTrait> components = new ObjectArrayList<>();
        private final Set<HPCACoolantProviderTrait> coolantProviders = new ObjectOpenHashSet<>();
        private final Set<HPCAComputationProviderTrait> computationProviders = new ObjectOpenHashSet<>();
        private int numBridges;

        // transaction info
        /** How much CWU/t is currently allocated for this tick. */
        @Getter
        private int allocatedCWUt;

        // cached gui info
        // holding these values past the computation clear because GUI is too "late" to read the state in time
        @SyncToClient
        private long cachedEUt;
        @SyncToClient
        private int cachedCWUt;

        public HPCAGridHandler(@Nullable HPCAMachine controller) {
            this.controller = controller;
        }

        @Override
        public @Nullable ISyncManaged getParentSyncObject() {
            return controller;
        }

        public void onStructureForm(Collection<HPCAComponentTrait> components) {
            reset();
            for (var component : components) {
                this.components.add(component);
                if (component instanceof HPCACoolantProviderTrait coolantProvider) {
                    this.coolantProviders.add(coolantProvider);
                }
                if (component instanceof HPCAComputationProviderTrait computationProvider) {
                    this.computationProviders.add(computationProvider);
                }
                if (component.allowBridging()) {
                    this.numBridges++;
                }
            }
        }

        private void onStructureInvalidate() {
            reset();
        }

        private void reset() {
            clearComputationCache();
            components.clear();
            coolantProviders.clear();
            computationProviders.clear();
            numBridges = 0;
        }

        private void clearComputationCache() {
            allocatedCWUt = 0;
            if (cachedCWUt != 0) {
                cachedCWUt = 0;
                syncDataHolder.markClientSyncFieldDirty("cachedCWUt");
            }
        }

        public void tick() {
            if (cachedCWUt != allocatedCWUt) {
                cachedCWUt = allocatedCWUt;
                syncDataHolder.markClientSyncFieldDirty("cachedCWUt");
            }
            cachedEUt = getCurrentEUt();
            syncDataHolder.markClientSyncFieldDirty("cachedEUt");
            if (allocatedCWUt != 0) {
                allocatedCWUt = 0;
            }
        }

        /**
         * Calculate the temperature differential this tick given active computation and consume coolant.
         *
         * @param coolantTank         The tank to drain coolant from.
         * @param forceCoolWithActive Whether active coolers should forcibly cool even if temperature is already
         *                            decreasing due to passive coolers. Used when the HPCA is running very hot.
         * @return The temperature change, can be positive or negative.
         */
        public double calculateTemperatureChange(IFluidHandler coolantTank, boolean forceCoolWithActive) {
            // calculate temperature increase
            int maxCWUt = Math.max(1, getMaxCWUt()); // avoids dividing by 0 and the behavior is no different
            int maxCoolingDemand = getMaxCoolingDemand();

            // temperature increase is proportional to the amount of actively used computation
            // a * (b / c)
            int temperatureIncrease = (int) Math.round(1.0 * maxCoolingDemand * allocatedCWUt / maxCWUt);

            // calculate temperature decrease
            long maxPassiveCooling = 0;
            long maxActiveCooling = 0;
            int maxCoolantDrain = 0;

            for (var coolantProvider : coolantProviders) {
                if (coolantProvider.isActiveCooler()) {
                    maxActiveCooling += coolantProvider.getCoolingAmount();
                    maxCoolantDrain += coolantProvider.getMaxCoolantPerTick();
                } else {
                    maxPassiveCooling += coolantProvider.getCoolingAmount();
                }
            }

            double temperatureChange = temperatureIncrease - maxPassiveCooling;
            // quick exit if no active cooling/coolant drain is present
            if (maxActiveCooling == 0 && maxCoolantDrain == 0) {
                return temperatureChange;
            }
            if (forceCoolWithActive || maxActiveCooling <= temperatureChange) {
                // try to fully utilize active coolers
                int remainingCoolant = maxCoolantDrain;
                for (var fluid : BuiltInRegistries.FLUID.getTagOrEmpty(HPCA_COOLANTS)) {
                    FluidStack drained = GTTransferUtils.drainFluidAccountNotifiableList(coolantTank,
                            new FluidStack(fluid, remainingCoolant), IFluidHandler.FluidAction.EXECUTE);
                    remainingCoolant -= drained.getAmount();
                    if (remainingCoolant <= 0) break;
                }
                if (remainingCoolant <= 0) {
                    // coolant requirement was fully met
                    temperatureChange -= maxActiveCooling;
                } else {
                    // coolant requirement was only partially met, cool proportional to fluid amount drained
                    // a * (b / c)
                    int coolantDrained = maxCoolantDrain - remainingCoolant;
                    temperatureChange -= maxActiveCooling * (1.0 * coolantDrained / maxCoolantDrain);
                }
            } else if (temperatureChange > 0) {
                // try to partially utilize active coolers to stabilize to zero
                double temperatureToDecrease = Math.min(temperatureChange, maxActiveCooling);
                int coolantToDrain = Math.max(1, (int) (maxCoolantDrain * (temperatureToDecrease / maxActiveCooling)));
                int remainingCoolant = coolantToDrain;
                for (var fluid : BuiltInRegistries.FLUID.getTagOrEmpty(HPCA_COOLANTS)) {
                    FluidStack drained = GTTransferUtils.drainFluidAccountNotifiableList(coolantTank,
                            new FluidStack(fluid, remainingCoolant), IFluidHandler.FluidAction.EXECUTE);
                    remainingCoolant -= drained.getAmount();
                    if (remainingCoolant <= 0) break;
                }
                if (remainingCoolant <= 0) {
                    // successfully stabilized to zero
                    return 0;
                } else {
                    // coolant requirement was only partially met, cool proportional to fluid amount drained
                    // a * (b / c)
                    int coolantDrained = (coolantToDrain - remainingCoolant);
                    temperatureChange -= temperatureToDecrease * (1.0 * coolantDrained / coolantToDrain);
                }
            }
            return temperatureChange;
        }

        /**
         * Roll a 1/200 chance to damage a HPCA component marked as damageable. Randomly selects the component.
         * If called every tick, this succeeds on average once every 10 seconds.
         */
        public void attemptDamageHPCA() {
            // 1% chance each tick to damage a component if running too hot
            if (GTValues.RNG.nextInt(200) == 0) {
                // randomize which component is actually damaged
                List<HPCAComponentTrait> candidates = new ArrayList<>();
                for (var component : components) {
                    if (component.canBeDamaged()) {
                        candidates.add(component);
                    }
                }
                if (!candidates.isEmpty()) {
                    candidates.get(GTValues.RNG.nextInt(candidates.size())).setDamaged(true);
                }
            }
        }

        /** Allocate computation on a given request. Allocates for one tick. */
        public int allocateCWUt(int cwut, boolean simulate) {
            if (cwut == 0) return 0;
            int maxCWUt = getMaxCWUt();
            int availableCWUt = maxCWUt - this.allocatedCWUt;
            int toAllocate = Math.min(cwut, availableCWUt);
            if (!simulate) {
                this.allocatedCWUt += toAllocate;
            }
            return toAllocate;
        }

        public void setAllocatedCWUt(int allocatedCWUt) {
            this.allocatedCWUt = Math.max(0, Math.min(allocatedCWUt, getMaxCWUt()));
        }

        /** The maximum amount of CWUs (Compute Work Units) created per tick. */
        public int getMaxCWUt() {
            int maxCWUt = 0;
            for (var computationProvider : computationProviders) {
                maxCWUt += computationProvider.getCWUPerTick();
            }
            return maxCWUt;
        }

        /** The current EU/t this HPCA should use, considering passive drain, current computation, etc.. */
        public long getCurrentEUt() {
            long maximumCWUt = Math.max(1, getMaxCWUt()); // behavior is no different setting this to 1 if it is 0
            long maximumEUt = getMaxEUt();
            long upkeepEUt = getUpkeepEUt();

            if (maximumEUt == upkeepEUt) {
                return maximumEUt;
            }

            // energy draw is proportional to the amount of actively used computation
            // a + c(b - a) / d
            return upkeepEUt + ((maximumEUt - upkeepEUt) * allocatedCWUt / maximumCWUt);
        }

        /** The amount of EU/t this HPCA uses just to stay on with 0 output computation. */
        public long getUpkeepEUt() {
            long upkeepEUt = 0;
            for (var component : components) {
                upkeepEUt += component.upkeepEUt();
            }
            return upkeepEUt;
        }

        /** The maximum EU/t that this HPCA could ever use with the given configuration. */
        public long getMaxEUt() {
            long maximumEUt = 0;
            for (var component : components) {
                maximumEUt += component.maxEUt();
            }
            return maximumEUt;
        }

        /** Whether this HPCA has a Bridge to allow connecting to other HPCA's */
        public boolean hasHPCABridge() {
            return numBridges > 0;
        }

        /** Whether this HPCA has any cooling providers which are actively cooled. */
        public boolean hasActiveCoolers() {
            for (var coolantProvider : coolantProviders) {
                if (coolantProvider.isActiveCooler()) return true;
            }
            return false;
        }

        /** How much cooling this HPCA can provide. NOT related to coolant fluid consumption. */
        public int getMaxCoolingAmount() {
            int maxCooling = 0;
            for (var coolantProvider : coolantProviders) {
                maxCooling += coolantProvider.getCoolingAmount();
            }
            return maxCooling;
        }

        /** How much cooling this HPCA can require. NOT related to coolant fluid consumption. */
        public int getMaxCoolingDemand() {
            int maxCooling = 0;
            for (var computationProvider : computationProviders) {
                maxCooling += computationProvider.getCoolingPerTick();
            }
            return maxCooling;
        }

        /** How much coolant this HPCA can consume in a tick, in mB/t. */
        public int getMaxCoolantDemand() {
            int maxCoolant = 0;
            for (var coolantProvider : coolantProviders) {
                maxCoolant += coolantProvider.getMaxCoolantPerTick();
            }
            return maxCoolant;
        }

        public void addInfo(List<Component> textList) {
            // Max Computation
            MutableComponent data = Component.literal(Integer.toString(getMaxCWUt())).withStyle(ChatFormatting.AQUA);
            textList.add(Component.translatable("gtpm.multiblock.hpca.info_max_computation", data)
                    .withStyle(ChatFormatting.GRAY));

            // Cooling
            ChatFormatting coolingColor = getMaxCoolingAmount() < getMaxCoolingDemand() ? ChatFormatting.RED :
                    ChatFormatting.GREEN;
            data = Component.literal(Integer.toString(getMaxCoolingDemand())).withStyle(coolingColor);
            textList.add(Component.translatable("gtpm.multiblock.hpca.info_max_cooling_demand", data)
                    .withStyle(ChatFormatting.GRAY));

            data = Component.literal(Integer.toString(getMaxCoolingAmount())).withStyle(coolingColor);
            textList.add(Component.translatable("gtpm.multiblock.hpca.info_max_cooling_available", data)
                    .withStyle(ChatFormatting.GRAY));

            // Coolant Required
            if (getMaxCoolantDemand() > 0) {
                data = Component.translatable("gtpm.universal.liters", getMaxCoolantDemand())
                        .withStyle(ChatFormatting.YELLOW).append(" ");
                Component coolantName = Component.translatable("gtpm.multiblock.hpca.info_coolant_name")
                        .withStyle(ChatFormatting.YELLOW);
                data.append(coolantName);
            } else {
                data = Component.literal("0").withStyle(ChatFormatting.GREEN);
            }
            textList.add(Component.translatable("gtpm.multiblock.hpca.info_max_coolant_required", data)
                    .withStyle(ChatFormatting.GRAY));

            // Bridging
            if (numBridges > 0) {
                textList.add(Component.translatable("gtpm.multiblock.hpca.info_bridging_enabled")
                        .withStyle(ChatFormatting.GREEN));
            } else {
                textList.add(Component.translatable("gtpm.multiblock.hpca.info_bridging_disabled")
                        .withStyle(ChatFormatting.RED));
            }
        }

        /** Captures the authoritative structural statistics sent to the LDLib2 status-grid tooltip. */
        List<Component> createInfoText() {
            List<Component> text = new ArrayList<>();
            addInfo(text);
            return List.copyOf(text);
        }

        public void addWarnings(List<Component> textList) {
            int start = textList.size();
            if (numBridges > 1) {
                textList.add(Component.translatable("gtpm.multiblock.hpca.warning_multiple_bridges")
                        .withStyle(ChatFormatting.GRAY));
            }
            if (computationProviders.isEmpty()) {
                textList.add(Component.translatable("gtpm.multiblock.hpca.warning_no_computation")
                        .withStyle(ChatFormatting.GRAY));
            }
            if (getMaxCoolingDemand() > getMaxCoolingAmount()) {
                textList.add(Component.translatable("gtpm.multiblock.hpca.warning_low_cooling")
                        .withStyle(ChatFormatting.GRAY));
            }
            if (textList.size() != start) {
                textList.add(start, Component.translatable("gtpm.multiblock.hpca.warning_structure_header")
                        .withStyle(ChatFormatting.YELLOW));
            }
        }

        public void addErrors(List<Component> textList) {
            if (components.stream().anyMatch(HPCAComponentTrait::isDamaged)) {
                textList.add(
                        Component.translatable("gtpm.multiblock.hpca.error_damaged").withStyle(ChatFormatting.RED));
            }
        }

        public IGuiTexture getComponentTexture(int index) {
            if (components.size() <= index) {
                return GuiTextures.BLANK_TRANSPARENT;
            }
            if (components.get(index).getMachine() instanceof HPCAComponentPartMachine componentPartMachine)
                return componentPartMachine.getComponentIcon();
            return GuiTextures.BLANK_TRANSPARENT;
        }

        public void tryGatherClientComponents(Level world, BlockPos pos, Direction frontFacing,
                                              Direction upwardsFacing, boolean flip) {
            Direction relativeUp = RelativeDirection.UP.getRelative(frontFacing, upwardsFacing, flip);

            if (components.isEmpty()) {
                BlockPos testPos = pos
                        .relative(frontFacing.getOpposite(), 3)
                        .relative(relativeUp, 3);

                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        BlockPos tempPos = testPos.relative(frontFacing, j).relative(relativeUp.getOpposite(), i);
                        MetaMachine be = MetaMachine.getMachine(world, tempPos);
                        if (be == null) continue;
                        var trait = be.getTrait(HPCAComponentTrait.TYPE);
                        if (trait != null) {
                            components.add(trait);
                        }
                        // if here without a hatch, something went wrong, better to skip than add a null into the mix.
                    }
                }
            }
        }

        public void clearClientComponents() {
            components.clear();
        }
    }

    @Override
    public UIElement createUIWidget(FancyMachineUIWidget shell) {
        gatherClientComponentGrid();

        UIElement root = UITemplate.setBounds(new UIElement(), 0, 0, PAGE_WIDTH, PAGE_HEIGHT);
        root.style(style -> style.backgroundTexture(GuiTextures.BACKGROUND_INVERSE));

        GTScrollerViewElement screen = new GTScrollerViewElement(4, 4, 124, 117);
        screen.style(style -> style.backgroundTexture(getScreenTexture()));
        screen.viewPort(viewPort -> viewPort
                .layout(layout -> layout.paddingAll(0))
                .style(style -> style.backgroundTexture(getScreenTexture())));
        screen.scrollerStyle(style -> style
                .mode(ScrollerMode.VERTICAL)
                .verticalScrollDisplay(ScrollDisplay.AUTO)
                .horizontalScrollDisplay(ScrollDisplay.NEVER));

        GTLabelElement title = new GTLabelElement(4, 5, 116, 10,
                getBlockState().getBlock().getDescriptionId(), true);
        title.textStyle(style -> style
                .textColor(0x404040)
                .textShadow(false)
                .textAlignHorizontal(Horizontal.LEFT)
                .textAlignVertical(Vertical.CENTER));
        screen.addScrollViewChild(title);
        screen.addScrollViewChild(new GTComponentPanelElement(4, 17, this::getDisplay)
                .setMaxWidthLimit(110)
                .clickHandler(HPCAMachine.this::handleDisplayClick));
        root.addChild(screen);

        ProgressTexture progressTexture = GuiTextures.progressBar(GuiTextures.HPCA_COMPONENT_OUTLINE);
        root.addChild(new HPCAStatusGridElement(
                () -> hpcaHandler.cachedCWUt > 0 ? progressSupplier.getAsDouble() : 0,
                () -> hpcaInfoText,
                hpcaHandler::getComponentTexture,
                progressTexture));
        return root;
    }

    @Override
    public void attachTooltips(TooltipsPanel tooltipsPanel) {
        for (IMultiPart part : getParts()) {
            if (part instanceof IMaintenanceMachine maintenanceMachine) {
                maintenanceMachine.attachMaintenanceTooltips(tooltipsPanel);
            }
        }
    }
}
