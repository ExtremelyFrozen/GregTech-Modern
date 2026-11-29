---
title: "Turbine 示例"
---

### Turbine 示例

!!! note "上游示例"
    本页示例面向 GregTech CEu Modern。GTPM 1.21.1 的数据包和附属模组入口见[整合包制作](../../index.md#upstream-kubejs)。

下面是一个使用 LargeTurbineMachine 类创建自定义大型涡轮的 Multiblock 示例。

### Multiblock 结构

=== "JavaScript"
    ```js title="hyper_gas_turbine.js"
    // In order to use multiblock logic extending beyond the normal WorkableElectricMultiblockMachine, (This is the multiblock type used by default for kubejs) you need to load a class. LargeTurbineMachines such as the gas, steam, and plasma turbines use this class.
    const $LargeTurbineMachine = Java.loadClass("com.gregtechceu.gtceu.common.machine.multiblock.generator.LargeTurbineMachine")

    GTCEuStartupEvents.registry('gtceu:machine', event => {
        event.create('hyper_gas_turbine', 'multiblock')
            .machine((holder) => new $LargeTurbineMachine(holder, GTValues.LuV)) // The value shows one rotor holder tier above the recommended minimum rotor holder. The tier of rotor holder provides a boost based on the efficiency stat.
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeTypes("gas_turbine")
            .recipeModifiers([GTRecipeModifiers.OC_NON_PERFECT_SUBTICK, GTRecipeModifiers.BATCH_MODE, (machine, recipe) => $LargeTurbineMachine.recipeModifier(machine, recipe)])
            .appearanceBlock(GTBlocks.CASING_STAINLESS_TURBINE)
            .pattern(definition => FactoryBlockPattern.start()
                    .aisle("BBBBBBB", "BBBCBBB", "BBBDBBB", "BBBCBBB", "BBBBBBB")
                    .aisle("BBBCBBB", "BBCACBB", "BBCFCBB", "BBCACBB", "BBBCBBB")
                    .aisle("BBCCCBB", "BCAAACB", "BCAFACB", "BCAFACB", "BBCCCBB")
                    .aisle("BCCCCCB", "CAAFAAC", "CFFFFFC", "CAFFFAC", "BCCECCB")
                    .aisle("BBCCCBB", "BCAAACB", "BCAFACB", "BCAFACB", "BBCCCBB")
                    .aisle("BBBCBBB", "BBCACBB", "BBCFCBB", "BBCACBB", "BBBCBBB")
                    .aisle("BBBBBBB", "BBBCBBB", "BBBGBBB", "BBBCBBB", "BBBBBBB")
                .where("A", Predicates.blocks("minecraft:air"))
                .where("B", Predicates.any())
                .where("C", Predicates.blocks("gtceu:stainless_steel_turbine_casing")
                    .or(Predicates.abilities(PartAbility.OUTPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2).setPreviewCount(1))
                    .or(Predicates.abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                    .or(Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1)))
                .where("D", Predicates.ability(PartAbility.MUFFLER).setExactLimit(1))
                .where("E", Predicates.ability(PartAbility.ROTOR_HOLDER).setExactLimit(1))
                .where("F", Predicates.blocks("gtceu:stainless_steel_frame"))
                .where("G", Predicates.controller(Predicates.blocks(definition.get())))
                .build())
            .workableCasingModel("gtceu:block/casings/mechanic/machine_casing_turbine_stainless_steel",
                "gtceu:block/multiblock/generator/large_gas_turbine")
    });
    ```

=== "Java"
    ```java title="MultiMachines.java"
    public static final MultiblockMachineDefinition HYPER_GAS_TURBINE = REGISTRATE
            .multiblock("hyper_gas_turbine", (holder) -> new LargeTurbineMachine(holder, GTValues.LuV)) // The value shows one rotor holder tier above the recommended minimum rotor holder. The tier of rotor holder provides a boost based on the efficiency stat.
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTRecipeTypes.GAS_TURBINE_FUELS)
            .recipeModifiers(GTRecipeModifiers.OC_NON_PERFECT_SUBTICK, GTRecipeModifiers.BATCH_MODE, LargeTurbineMachine::recipeModifier)
            .appearanceBlock(GTBlocks.CASING_STAINLESS_TURBINE)
            .pattern(definition -> FactoryBlockPattern.start()
                .aisle("BBBBBBB", "BBBCBBB", "BBBDBBB", "BBBCBBB", "BBBBBBB")
                .aisle("BBBCBBB", "BBCACBB", "BBCECBB", "BBCACBB", "BBBCBBB")
                .aisle("BBCCCBB", "BCAAACB", "BCAEACB", "BCAEACB", "BBCCCBB")
                .aisle("BCCCCCB", "CAAEAAC", "CEEEEEC", "CAEEEAC", "BCCFCCB")
                .aisle("BBCCCBB", "BCAAACB", "BCAEACB", "BCAEACB", "BBCCCBB")
                .aisle("BBBCBBB", "BBCACBB", "BBCECBB", "BBCACBB", "BBBCBBB")
                .aisle("BBBBBBB", "BBBCBBB", "BBBGBBB", "BBBCBBB", "BBBBBBB")
                .where("A", Predicates.blocks("minecraft:air"))
                .where("B", Predicates.any())
                .where("C", Predicates.blocks("gtceu:stainless_steel_turbine_casing")
                    .or(Predicates.abilities(PartAbility.OUTPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2).setPreviewCount(1))
                    .or(Predicates.abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                    .or(Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1)))
                .where("D", Predicates.ability(PartAbility.MUFFLER).setExactLimit(1))
                .where("F", Predicates.ability(PartAbility.ROTOR_HOLDER).setExactLimit(1))
                .where("E", Predicates.blocks("gtceu:stainless_steel_frame"))
                .where("G", Predicates.controller(Predicates.blocks(definition.get())))
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/steam/bronze/bottom"),
                    GTCEu.id("block/machines/compressor"))
            .register();
    ```


### 语言文件

```json title="en_us.json"
{
    "block.gtceu.hyper_gas_turbine": "Hyper Gas Turbine",
}
```








