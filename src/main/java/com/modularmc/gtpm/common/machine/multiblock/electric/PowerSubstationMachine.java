package com.modularmc.gtpm.common.machine.multiblock.electric;

import com.modularmc.gtpm.api.blockentity.BlockEntityCreationInfo;
import com.modularmc.gtpm.api.capability.IEnergyContainer;
import com.modularmc.gtpm.api.capability.IEnergyInfoProvider;
import com.modularmc.gtpm.api.capability.recipe.EURecipeCapability;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTComponentPanelElement;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.element.GTScrollerViewElement;
import com.modularmc.gtpm.api.gui.factory.MachineUIHolder;
import com.modularmc.gtpm.api.gui.fancy.ConfiguratorPanel;
import com.modularmc.gtpm.api.gui.fancy.FancyMachineUIWidget;
import com.modularmc.gtpm.api.gui.fancy.IFancyUIProvider;
import com.modularmc.gtpm.api.gui.fancy.TooltipsPanel;
import com.modularmc.gtpm.api.machine.ConditionalSubscriptionHandler;
import com.modularmc.gtpm.api.machine.fancyconfigurator.WorkingEnabledConfigurator;
import com.modularmc.gtpm.api.machine.feature.IFancyUIMachine;
import com.modularmc.gtpm.api.machine.feature.multiblock.IDisplayUIMachine;
import com.modularmc.gtpm.api.machine.feature.multiblock.IMaintenanceMachine;
import com.modularmc.gtpm.api.machine.feature.multiblock.IMultiPart;
import com.modularmc.gtpm.api.machine.multiblock.IBatteryData;
import com.modularmc.gtpm.api.machine.multiblock.MultiblockDisplayText;
import com.modularmc.gtpm.api.machine.multiblock.WorkableMultiblockMachine;
import com.modularmc.gtpm.api.machine.trait.MachineTrait;
import com.modularmc.gtpm.api.machine.trait.MachineTraitType;
import com.modularmc.gtpm.api.machine.trait.WorkLogic;
import com.modularmc.gtpm.api.misc.EnergyContainerList;
import com.modularmc.gtpm.api.sync_system.FieldCodecs;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.config.GTPMConfigHolder;

import com.modularmc.mmclutils.utils.NumberUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.ScrollDisplay;
import com.lowdragmc.lowdraglib2.gui.ui.data.ScrollerMode;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;

@TransVariants(keyPrefix = "gtpm.multiblock.power_substation",
               value = {
                       @Variant(id = "average_in",
                                source = "§7Avg. Input: %s §7EU/t",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7平均输入：%s §7EU/t")),
                       @Variant(id = "average_in_hover",
                                source = "The average inserted EU into the Power Substation's internal energy bank",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "蓄能变电站内部的平均功率输入")),
                       @Variant(id = "average_out",
                                source = "§7Avg. Output: %s §7EU/t",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7平均输出：%s §7EU/t")),
                       @Variant(id = "average_out_hover",
                                source = "The average extracted EU out of the Power Substation's internal energy bank",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "蓄能变电站内部的平均功率输出")),
                       @Variant(id = "capacity",
                                source = "§7Capacity: %s §7EU",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7容量：%s §7EU")),
                       @Variant(id = "passive_drain",
                                source = "§7Passive Drain: %s §7EU/t",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7被动损失：%s §7EU/t")),
                       @Variant(id = "stored",
                                source = "§7Stored: %s §7EU",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7存储：%s §7EU")),
                       @Variant(id = "time_days",
                                source = "%s Days",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s天")),
                       @Variant(id = "time_forever",
                                source = "Forever",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "永远")),
                       @Variant(id = "time_hours",
                                source = "%s Hours",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s时")),
                       @Variant(id = "time_minutes",
                                source = "%s Minutes",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s分")),
                       @Variant(id = "time_seconds",
                                source = "%s Seconds",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s秒")),
                       @Variant(id = "time_to_drain",
                                source = "§7Time to drain: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7预计耗空时间：%s")),
                       @Variant(id = "time_to_fill",
                                source = "§7Time to fill: %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7预计充满时间：%s")),
                       @Variant(id = "time_years",
                                source = "%s Years",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s年")),
                       @Variant(id = "under_one_hour_left",
                                source = "Less than 1 hour until fully drained!",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "不到一小时就会完全耗光！")),
               })
public class PowerSubstationMachine extends WorkableMultiblockMachine
                                    implements IEnergyInfoProvider, IDisplayUIMachine, IFancyUIMachine {

    private static final int PAGE_WIDTH = 190;
    private static final int PAGE_HEIGHT = 125;

    // Structure Constants
    public static final int MAX_BATTERY_LAYERS = 18;
    public static final int MIN_CASINGS = 14;

    // Passive Drain Constants
    // 1% capacity per 24 hours
    public static final long PASSIVE_DRAIN_DIVISOR = 20 * 60 * 60 * 24 * 100;
    // no more than 100kEU/t per storage block
    public static final long PASSIVE_DRAIN_MAX_PER_STORAGE = 100_000L;

    // Match Context Headers
    public static final String PMC_BATTERY_HEADER = "PSSBattery_";

    private static final BigInteger BIG_INTEGER_MAX_LONG = BigInteger.valueOf(Long.MAX_VALUE);

    private @Nullable IMaintenanceMachine maintenance;

    @SaveField
    private PowerStationEnergyBank energyBank;

    private EnergyContainerList inputHatches;
    private EnergyContainerList outputHatches;
    private long passiveDrain;

    // Stats tracked for UI display
    private long netInLastSec;
    @Getter
    private long inputPerSec;
    private long netOutLastSec;
    @Getter
    private long outputPerSec;

    protected final ConditionalSubscriptionHandler tickSubscription;

    public PowerSubstationMachine(BlockEntityCreationInfo info) {
        super(info);
        this.inputHatches = EnergyContainerList.EMPTY;
        this.outputHatches = EnergyContainerList.EMPTY;
        this.tickSubscription = new ConditionalSubscriptionHandler(this, this::transferEnergyTick, this::isFormed);
        this.energyBank = attachTrait(new PowerStationEnergyBank(List.of()));
    }

    @Override
    public void formStructure(String structureName) {
        super.formStructure(structureName);
        if (!DEFAULT_STRUCTURE.equals(structureName)) return;
        this.maintenance = null;
        List<IEnergyContainer> inputs = new ArrayList<>();
        List<IEnergyContainer> outputs = new ArrayList<>();
        Long2ObjectMap<IO> ioMap = getMultiblockState(DEFAULT_STRUCTURE).getFacts().getOrDefault("ioMap",
                Long2ObjectMaps.emptyMap());
        for (IMultiPart part : getParts()) {
            IO io = ioMap.getOrDefault(part.self().getBlockPos().asLong(), IO.BOTH);
            if (io == IO.NONE) continue;
            if (part instanceof IMaintenanceMachine maintenanceMachine) {
                this.maintenance = maintenanceMachine;
            }
            var handlerLists = part.getRecipeHandlers();
            for (var handlerList : handlerLists) {
                if (!handlerList.isValid(io)) continue;

                var containers = handlerList.getCapability(EURecipeCapability.CAP).stream()
                        .filter(IEnergyContainer.class::isInstance)
                        .map(IEnergyContainer.class::cast)
                        .toList();

                if (handlerList.getHandlerIO().support(IO.IN)) {
                    inputs.addAll(containers);
                } else if (handlerList.getHandlerIO().support(IO.OUT)) {
                    outputs.addAll(containers);
                }

                traitSubscriptions
                        .add(handlerList.subscribe(tickSubscription::updateSubscription, EURecipeCapability.CAP));
            }
        }
        this.inputHatches = new EnergyContainerList(inputs);
        this.outputHatches = new EnergyContainerList(outputs);

        List<IBatteryData> batteries = new ArrayList<>();
        for (Map.Entry<String, Object> battery : getMultiblockState(DEFAULT_STRUCTURE).getFacts().entrySet()) {
            if (battery.getKey().startsWith(PMC_BATTERY_HEADER) &&
                    battery.getValue() instanceof BatteryMatchWrapper wrapper) {
                for (int i = 0; i < wrapper.amount; i++) {
                    batteries.add(wrapper.partType);
                }
            }
        }
        if (batteries.isEmpty()) {
            // only empty batteries found in the structure
            invalidateStructure(structureName);
            return;
        }
        energyBank.rebuild(batteries);
        this.passiveDrain = this.energyBank.getPassiveDrainPerTick();

        tickSubscription.updateSubscription();
    }

    @Override
    public void invalidateStructure(String structureName) {
        // don't null out energyBank since it holds the stored energy, which
        // we need to hold on to across rebuilds to not void all energy if a
        // multiblock part or block other than the controller is broken.
        super.invalidateStructure(structureName);
        if (DEFAULT_STRUCTURE.equals(structureName)) {
            resetTransferRuntimeState();
        }
    }

    @Override
    public void onUnload() {
        resetTransferRuntimeState();
        super.onUnload();
    }

    @Override
    public void onPartUnload() {
        super.onPartUnload();
        resetTransferRuntimeState();
    }

    private void resetTransferRuntimeState() {
        this.maintenance = null;
        this.inputHatches = EnergyContainerList.EMPTY;
        this.outputHatches = EnergyContainerList.EMPTY;
        this.passiveDrain = 0;
        this.netInLastSec = 0;
        this.inputPerSec = 0;
        this.netOutLastSec = 0;
        this.outputPerSec = 0;
        tickSubscription.unsubscribe();
    }

    protected void transferEnergyTick() {
        if (!getLevel().isClientSide) {
            if (getOffsetTimer() % 20 == 0) {
                // active here is just used for rendering
                getWorkLogic()
                        .setStatus(energyBank.hasEnergy() ? WorkLogic.Status.WORKING : WorkLogic.Status.IDLE);
                inputPerSec = netInLastSec;
                outputPerSec = netOutLastSec;
                netInLastSec = 0;
                netOutLastSec = 0;
            }

            if (isWorkingEnabled() && isFormed()) {
                // Bank from Energy Input Hatches
                long energyBanked = energyBank.fill(inputHatches.getEnergyStored());
                inputHatches.changeEnergy(-energyBanked);
                netInLastSec += energyBanked;

                // Passive drain
                long energyPassiveDrained = energyBank.drain(getPassiveDrain());
                netOutLastSec += energyPassiveDrained;

                // Debank to Dynamo Hatches
                long energyDebanked = energyBank
                        .drain(outputHatches.getEnergyCapacity() - outputHatches.getEnergyStored());
                outputHatches.changeEnergy(energyDebanked);
                netOutLastSec += energyDebanked;
            }
        }
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        IDisplayUIMachine.super.addDisplayText(textList);
        boolean formed = isFormed();
        MultiblockDisplayText.builder(textList, formed);
        if (formed) {
            if (!isWorkingEnabled()) {
                textList.add(Component.translatable("gtpm.multiblock.work_paused"));
            } else if (isActive()) {
                textList.add(Component.translatable("gtpm.multiblock.running"));
            } else {
                textList.add(Component.translatable("gtpm.multiblock.idling"));
            }

            Style styleGold = Style.EMPTY.withColor(ChatFormatting.GOLD);
            Style styleDarkRed = Style.EMPTY.withColor(ChatFormatting.DARK_RED);
            Style styleGreen = Style.EMPTY.withColor(ChatFormatting.GREEN);
            Style styleRed = Style.EMPTY.withColor(ChatFormatting.RED);

            if (getWorkLogic().isWaiting()) {
                textList.add(Component.translatable("gtpm.multiblock.waiting").setStyle(styleRed));
            }

            BigInteger stored = energyBank.getStored();
            BigInteger capacity = energyBank.getCapacity();
            MutableComponent storedComponent = Component.literal(NumberUtils.formatGrouped(stored));
            textList.add(Component.translatable("gtpm.multiblock.power_substation.stored",
                    storedComponent.setStyle(styleGold)));

            MutableComponent capacityComponent = Component.literal(NumberUtils.formatGrouped(capacity));
            textList.add(Component.translatable("gtpm.multiblock.power_substation.capacity",
                    capacityComponent.setStyle(styleGold)));

            MutableComponent passiveDrainComponent = Component.literal(
                    NumberUtils.formatGrouped(getPassiveDrain()));
            textList.add(Component.translatable("gtpm.multiblock.power_substation.passive_drain",
                    passiveDrainComponent.setStyle(styleDarkRed)));

            MutableComponent averageInputComponent = Component.literal(
                    NumberUtils.formatGrouped(inputPerSec / 20));
            textList.add(Component
                    .translatable("gtpm.multiblock.power_substation.average_in",
                            averageInputComponent.setStyle(styleGreen))
                    .withStyle(Style.EMPTY.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                            Component.translatable("gtpm.multiblock.power_substation.average_in_hover")))));

            MutableComponent averageOutputComponent = Component.literal(
                    NumberUtils.formatGrouped(Math.abs(outputPerSec / 20)));
            textList.add(Component
                    .translatable("gtpm.multiblock.power_substation.average_out",
                            averageOutputComponent.setStyle(styleRed))
                    .withStyle(Style.EMPTY.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                            Component.translatable("gtpm.multiblock.power_substation.average_out_hover")))));

            long netPerSecond = (long) ((inputPerSec - outputPerSec) / 20.0 *
                    getLevel().tickRateManager().tickrate());
            if (netPerSecond > 0) {
                BigInteger timeToFillSeconds = capacity.subtract(stored).divide(BigInteger.valueOf(netPerSecond));
                textList.add(Component.translatable("gtpm.multiblock.power_substation.time_to_fill",
                        getTimeToFillDrainText(timeToFillSeconds).setStyle(styleGreen)));
            } else if (netPerSecond < 0) {
                BigInteger timeToDrainSeconds = stored.divide(BigInteger.valueOf(netPerSecond).negate());
                textList.add(Component.translatable("gtpm.multiblock.power_substation.time_to_drain",
                        getTimeToFillDrainText(timeToDrainSeconds).setStyle(styleRed)));
            }
        }
        getDefinition().getAdditionalDisplay().accept(this, textList);
    }

    private static MutableComponent getTimeToFillDrainText(BigInteger timeToFillSeconds) {
        if (timeToFillSeconds.compareTo(BIG_INTEGER_MAX_LONG) > 0) {
            // too large to represent in a java Duration
            timeToFillSeconds = BIG_INTEGER_MAX_LONG;
        }

        Duration duration = Duration.ofSeconds(timeToFillSeconds.longValue());
        String key;
        long fillTime;
        if (duration.getSeconds() <= 180) {
            fillTime = duration.getSeconds();
            key = "gtpm.multiblock.power_substation.time_seconds";
        } else if (duration.toMinutes() <= 180) {
            fillTime = duration.toMinutes();
            key = "gtpm.multiblock.power_substation.time_minutes";
        } else if (duration.toHours() <= 72) {
            fillTime = duration.toHours();
            key = "gtpm.multiblock.power_substation.time_hours";
        } else if (duration.toDays() <= 730) { // 2 years
            fillTime = duration.toDays();
            key = "gtpm.multiblock.power_substation.time_days";
        } else if (duration.toDays() / 365 < 1_000_000) {
            fillTime = duration.toDays() / 365;
            key = "gtpm.multiblock.power_substation.time_years";
        } else {
            return Component.translatable("gtpm.multiblock.power_substation.time_forever");
        }

        return Component.translatable(key, NumberUtils.formatGrouped(fillTime));
    }

    public long getPassiveDrain() {
        if (GTPMConfigHolder.INSTANCE.machines.enableMaintenance) {
            IMaintenanceMachine maintenanceMachine = maintenance;
            if (maintenanceMachine == null) {
                for (IMultiPart part : getParts()) {
                    if (part instanceof IMaintenanceMachine foundMaintenance) {
                        maintenanceMachine = foundMaintenance;
                        this.maintenance = foundMaintenance;
                        break;
                    }
                }
            }
            if (maintenanceMachine == null) {
                throw new IllegalStateException("Formed Power Substation has no maintenance part.");
            }
            int multiplier = 1 + maintenanceMachine.getNumMaintenanceProblems();
            double modifier = maintenanceMachine.getDurationMultiplier();
            return (long) (passiveDrain * multiplier * modifier);
        }
        return passiveDrain;
    }

    public String getStored() {
        return NumberUtils.formatGrouped(energyBank.getStored());
    }

    public String getCapacity() {
        return NumberUtils.formatGrouped(energyBank.getCapacity());
    }

    @Override
    public EnergyInfo getEnergyInfo() {
        return new EnergyInfo(energyBank.getCapacity(), energyBank.getStored());
    }

    @Override
    public boolean supportsBigIntEnergyValues() {
        return true;
    }

    public static class PowerStationEnergyBank extends MachineTrait {

        public static final MachineTraitType<PowerStationEnergyBank> TYPE = new MachineTraitType<>(
                PowerStationEnergyBank.class);
        public static final Codec<PowerStationEnergyBank> CODEC = RecordCodecBuilder.create(instance -> instance
                .group(Codec.LONG_STREAM.xmap(LongStream::toArray, Arrays::stream).fieldOf("storage")
                        .forGetter(PowerStationEnergyBank::copyStorage),
                        Codec.LONG_STREAM.xmap(LongStream::toArray, Arrays::stream).fieldOf("maximums")
                                .forGetter(PowerStationEnergyBank::copyMaximums))
                .apply(instance, PowerStationEnergyBank::new));

        static {
            FieldCodecs.register(PowerStationEnergyBank.class, CODEC);
        }

        @Override
        public MachineTraitType<PowerStationEnergyBank> getTraitType() {
            return TYPE;
        }

        private long[] storage;
        private long[] maximums;
        @Getter
        private BigInteger capacity;
        private int index;

        public PowerStationEnergyBank(List<IBatteryData> batteries) {
            super();
            setupBatteries(batteries);
        }

        private PowerStationEnergyBank(long[] storage, long[] maximums) {
            if (storage.length != maximums.length) {
                throw new IllegalArgumentException("Power Substation power bank storage and capacity sizes differ");
            }
            this.storage = storage.clone();
            this.maximums = maximums.clone();
            this.capacity = summarize(this.maximums);
            updateIndex();
        }

        public void setupBatteries(List<IBatteryData> batteries) {
            storage = new long[batteries.size()];
            maximums = new long[batteries.size()];
            for (int i = 0; i < batteries.size(); i++) {
                maximums[i] = batteries.get(i).getCapacity();
            }
            capacity = summarize(maximums);
        }

        /**
         * Rebuild the power storage with a new list of batteries.
         * Will use existing stored power and try to map it onto new batteries.
         * If there was more power before the rebuild operation, it will be lost.
         */
        public void rebuild(List<IBatteryData> batteries) {
            if (batteries.isEmpty()) {
                throw new IllegalArgumentException("Cannot rebuild Power Substation power bank with no batteries!");
            }
            long[] oldStorage = storage.clone();
            setupBatteries(batteries);
            for (long stored : oldStorage) {
                fill(stored);
            }
        }

        /**
         * @return Amount filled into storage
         */
        public long fill(long amount) {
            if (storage.length == 0) return 0;

            // ensure index
            if (index != storage.length - 1 && storage[index] == maximums[index]) {
                index++;
            }

            long maxFill = Math.min(maximums[index] - storage[index], amount);

            // storage is completely full
            if (maxFill == 0 && index == storage.length - 1) {
                return 0;
            }

            // fill this "battery" as much as possible
            storage[index] += maxFill;
            amount -= maxFill;

            // try to fill other "batteries" if necessary
            if (amount > 0 && index != storage.length - 1) {
                return maxFill + fill(amount);
            }

            // other fill not necessary, either because the storage is now completely full,
            // or we were able to consume all the energy in this "battery"
            return maxFill;
        }

        /**
         * @return Amount drained from storage
         */
        public long drain(long amount) {
            if (storage.length == 0) return 0;

            // ensure index
            if (index != 0 && storage[index] == 0) {
                index--;
            }

            long maxDrain = Math.min(storage[index], amount);

            // storage is completely empty
            if (maxDrain == 0 && index == 0) {
                return 0;
            }

            // drain this "battery" as much as possible
            storage[index] -= maxDrain;
            amount -= maxDrain;

            // try to drain other "batteries" if necessary
            if (amount > 0 && index != 0) {
                index--;
                return maxDrain + drain(amount);
            }

            // other drain not necessary, either because the storage is now completely empty,
            // or we were able to drain all the energy from this "battery"
            return maxDrain;
        }

        public BigInteger getStored() {
            return summarize(storage);
        }

        public boolean hasEnergy() {
            for (long l : storage) {
                if (l > 0) return true;
            }
            return false;
        }

        private long[] copyStorage() {
            return storage.clone();
        }

        private long[] copyMaximums() {
            return maximums.clone();
        }

        private void updateIndex() {
            index = 0;
            for (int i = storage.length - 1; i >= 0; i--) {
                if (storage[i] > 0) {
                    index = i;
                    return;
                }
            }
        }

        private static BigInteger summarize(long[] values) {
            BigInteger retVal = BigInteger.ZERO;
            long currentSum = 0;
            for (long value : values) {
                if (currentSum != 0 && value > Long.MAX_VALUE - currentSum) {
                    // will overflow if added
                    retVal = retVal.add(BigInteger.valueOf(currentSum));
                    currentSum = 0;
                }
                currentSum += value;
            }
            if (currentSum != 0) {
                retVal = retVal.add(BigInteger.valueOf(currentSum));
            }
            return retVal;
        }

        @VisibleForTesting
        public long getPassiveDrainPerTick() {
            long[] maximumsExcl = new long[maximums.length];
            int index = 0;
            int numExcl = 0;
            for (long maximum : maximums) {
                if (maximum / PASSIVE_DRAIN_DIVISOR >= PASSIVE_DRAIN_MAX_PER_STORAGE) {
                    numExcl++;
                } else {
                    maximumsExcl[index++] = maximum;
                }
            }
            maximumsExcl = Arrays.copyOf(maximumsExcl, index);
            BigInteger capacityExcl = summarize(maximumsExcl);

            return capacityExcl.divide(BigInteger.valueOf(PASSIVE_DRAIN_DIVISOR))
                    .add(BigInteger.valueOf(PASSIVE_DRAIN_MAX_PER_STORAGE * numExcl))
                    .longValue();
        }
    }

    @Getter
    public static class BatteryMatchWrapper {

        private final IBatteryData partType;
        private int amount;

        public BatteryMatchWrapper(IBatteryData partType) {
            this.partType = partType;
        }

        public BatteryMatchWrapper increment() {
            amount++;
            return this;
        }
    }

    @Override
    public UI createUI(Player player, MachineUIHolder holder) {
        return createDisplayUI(new FancyMachineUIWidget(this, player.getInventory(), holder,
                getPageWidth(), getPageHeight()), this);
    }

    @Override
    public UIElement createUIWidget(FancyMachineUIWidget shell) {
        UIElement root = UITemplate.setBounds(new UIElement(), 0, 0, PAGE_WIDTH, PAGE_HEIGHT);
        root.style(style -> style.backgroundTexture(GuiTextures.BACKGROUND_INVERSE));

        GTScrollerViewElement screen = new GTScrollerViewElement(4, 4, 182, 117);
        screen.style(style -> style.backgroundTexture(getScreenTexture()));
        screen.viewPort(viewPort -> viewPort
                .layout(layout -> layout.paddingAll(0))
                .style(style -> style.backgroundTexture(getScreenTexture())));
        screen.scrollerStyle(style -> style
                .mode(ScrollerMode.VERTICAL)
                .verticalScrollDisplay(ScrollDisplay.AUTO)
                .horizontalScrollDisplay(ScrollDisplay.NEVER));

        GTLabelElement title = new GTLabelElement(4, 5, 174, 10,
                getBlockState().getBlock().getDescriptionId(), true);
        title.textStyle(style -> style
                .textColor(0x404040)
                .textShadow(false)
                .textAlignHorizontal(Horizontal.LEFT)
                .textAlignVertical(Vertical.CENTER));
        screen.addScrollViewChild(title);
        screen.addScrollViewChild(new GTComponentPanelElement(4, 17,
                this::getDisplay)
                .setMaxWidthLimit(150)
                .clickHandler(PowerSubstationMachine.this::handleDisplayClick));
        root.addChild(screen);
        return root;
    }

    @Override
    public int getPageWidth() {
        return PAGE_WIDTH;
    }

    @Override
    public int getPageHeight() {
        return PAGE_HEIGHT;
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel configuratorPanel) {
        configuratorPanel.attachConfigurators(new WorkingEnabledConfigurator(
                PowerSubstationMachine.this));
    }

    @Override
    public void attachTooltips(TooltipsPanel tooltipsPanel) {
        for (IMultiPart part : getParts()) {
            if (part instanceof IMaintenanceMachine maintenanceMachine) {
                maintenanceMachine.attachMaintenanceTooltips(tooltipsPanel);
            }
        }
    }

    @Override
    public List<IFancyUIProvider> getSubTabs() {
        return new ObjectArrayList<>(getParts());
    }
}
