package com.modularmc.gtpm.common.data.machines;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.data.RotationState;
import com.modularmc.gtpm.api.machine.MachineDefinition;
import com.modularmc.gtpm.api.machine.multiblock.PartAbility;
import com.modularmc.gtpm.common.data.machines.tooltip.AEPartTooltips;
import com.modularmc.gtpm.integration.ae2.machine.*;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.api.GTValues.EV;
import static com.modularmc.gtpm.api.GTValues.LuV;
import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

@SuppressWarnings("unused")
public class GTAEMachines {

    public final static MachineDefinition ITEM_IMPORT_BUS_ME = REGISTRATE
            .machine("me_input_bus", MEInputBusPartMachine::new)
            .localization(text -> text
                    .source("ME Input Bus")
                    .translation(MinecraftLocale.ZH_CN, "ME输入总线"))
            .tier(EV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS)
            .colorOverlayTieredHullModel(GTPM.id("block/overlay/appeng/me_input_bus"))
            .tips(AEPartTooltips.ITEM_INPUT)
            .register();

    public final static MachineDefinition STOCKING_IMPORT_BUS_ME = REGISTRATE
            .machine("me_stocking_input_bus", MEStockingBusPartMachine::new)
            .localization(text -> text
                    .source("ME Stocking Input Bus")
                    .translation(MinecraftLocale.ZH_CN, "ME库存输入总线"))
            .tier(LuV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS)
            .colorOverlayTieredHullModel(GTPM.id("block/overlay/appeng/me_input_bus"))
            .tips(AEPartTooltips.STOCKING_ITEMS)
            .register();

    public final static MachineDefinition ITEM_EXPORT_BUS_ME = REGISTRATE
            .machine("me_output_bus", MEOutputBusPartMachine::new)
            .localization(text -> text
                    .source("ME Output Bus")
                    .translation(MinecraftLocale.ZH_CN, "ME输出总线"))
            .tier(EV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.EXPORT_ITEMS)
            .colorOverlayTieredHullModel(GTPM.id("block/overlay/appeng/me_output_bus"))
            .tips(AEPartTooltips.ITEM_OUTPUT)
            .register();

    public final static MachineDefinition FLUID_IMPORT_HATCH_ME = REGISTRATE
            .machine("me_input_hatch", MEInputHatchPartMachine::new)
            .localization(text -> text
                    .source("ME Input Hatch")
                    .translation(MinecraftLocale.ZH_CN, "ME输入仓"))
            .tier(EV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_FLUIDS)
            .colorOverlayTieredHullModel(GTPM.id("block/overlay/appeng/me_input_hatch"))
            .tips(AEPartTooltips.FLUID_INPUT)
            .register();

    public final static MachineDefinition STOCKING_IMPORT_HATCH_ME = REGISTRATE
            .machine("me_stocking_input_hatch", MEStockingHatchPartMachine::new)
            .localization(text -> text
                    .source("ME Stocking Input Hatch")
                    .translation(MinecraftLocale.ZH_CN, "ME库存输入仓"))
            .tier(LuV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_FLUIDS)
            .colorOverlayTieredHullModel(GTPM.id("block/overlay/appeng/me_input_hatch"))
            .tips(AEPartTooltips.STOCKING_FLUIDS)
            .register();

    public final static MachineDefinition FLUID_EXPORT_HATCH_ME = REGISTRATE
            .machine("me_output_hatch", MEOutputHatchPartMachine::new)
            .localization(text -> text
                    .source("ME Output Hatch")
                    .translation(MinecraftLocale.ZH_CN, "ME输出仓"))
            .tier(EV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.EXPORT_FLUIDS)
            .colorOverlayTieredHullModel(GTPM.id("block/overlay/appeng/me_output_hatch"))
            .tips(AEPartTooltips.FLUID_OUTPUT)
            .register();
    public static final MachineDefinition ME_PATTERN_BUFFER = REGISTRATE
            .machine("me_pattern_buffer", MEPatternBufferPartMachine::new)
            .tier(LuV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
            .rotationState(RotationState.ALL)
            .colorOverlayTieredHullModel(GTPM.id("block/overlay/appeng/me_buffer_hatch"))
            .localization(text -> text
                    .source("ME Pattern Buffer")
                    .translation(MinecraftLocale.ZH_CN, "ME样板总成"))
            .tips(AEPartTooltips.PATTERN_BUFFER)
            .register();
    public static final MachineDefinition ME_PATTERN_BUFFER_PROXY = REGISTRATE
            .machine("me_pattern_buffer_proxy", MEPatternBufferProxyPartMachine::new)
            .tier(LuV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
            .rotationState(RotationState.ALL)
            .colorOverlayTieredHullModel(GTPM.id("block/overlay/appeng/me_buffer_hatch_proxy"))
            .localization(text -> text
                    .source("ME Pattern Buffer Proxy")
                    .translation(MinecraftLocale.ZH_CN, "ME样板总成镜像"))
            .tips(AEPartTooltips.PATTERN_BUFFER_PROXY)
            .register();

    public static void init() {}
}
