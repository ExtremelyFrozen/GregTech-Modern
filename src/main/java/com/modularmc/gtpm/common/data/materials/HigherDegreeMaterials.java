package com.modularmc.gtpm.common.data.materials;

import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.data.chemical.material.properties.BlastProperty.GasTier;
import com.modularmc.gtpm.api.data.chemical.material.properties.ToolProperty;
import com.modularmc.gtpm.api.fluids.FluidBuilder;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.api.GTValues.*;
import static com.modularmc.gtpm.api.data.chemical.material.info.MaterialFlags.*;
import static com.modularmc.gtpm.api.data.chemical.material.info.MaterialIconSet.*;
import static com.modularmc.gtpm.common.data.GTMaterials.*;
import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public class HigherDegreeMaterials {

    public static void register() {
        Electrotine = REGISTRATE.material("electrotine")
                .localization(text -> text.source("Electrotine")
                        .translation(MinecraftLocale.ZH_CN, "蓝石"))
                .dust().ore(5, 1, true)
                .color(0x83cbf5).secondaryColor(0x004585).iconSet(SHINY)
                .flags(DISABLE_DECOMPOSITION)
                .components(Redstone, 1, Electrum, 1)
                .register();

        EnderEye = REGISTRATE.material("ender_eye")
                .localization(text -> text.source("Ender Eye")
                        .translation(MinecraftLocale.ZH_CN, "末影之眼"))
                .gem(1)
                .color(0xb5e45a).secondaryColor(0x001430).iconSet(SHINY)
                .flags(GENERATE_PLATE, NO_SMASHING, NO_SMELTING, DECOMPOSITION_BY_CENTRIFUGING)
                .components(EnderPearl, 1, Blaze, 1)
                .register();

        Diatomite = REGISTRATE.material("diatomite")
                .localization(text -> text.source("Diatomite")
                        .translation(MinecraftLocale.ZH_CN, "硅藻土"))
                .dust(1).ore()
                .color(0xfffafa)
                .components(Flint, 8, Hematite, 1, Sapphire, 1)
                .register();

        RedSteel = REGISTRATE.material("red_steel")
                .localization(text -> text.source("Red Steel")
                        .translation(MinecraftLocale.ZH_CN, "红钢"))
                .ingot(3).fluid()
                .color(0xa09191).secondaryColor(0x500404).iconSet(METALLIC)
                .appendFlags(EXT_METAL, GENERATE_GEAR, GENERATE_BOLT_SCREW, GENERATE_LONG_ROD)
                .components(RoseGold, 1, Brass, 1, Steel, 2, BlackSteel, 4)
                .toolStats(ToolProperty.Builder.of(7.0F, 6.0F, 2560, 3)
                        .attackSpeed(0.1F).enchantability(21).build())
                .blast(b -> b.temp(1813, GasTier.LOW)
                        .blastStats(VA[HV], 1000))
                .register();

        BlueSteel = REGISTRATE.material("blue_steel")
                .localization(text -> text.source("Blue Steel")
                        .translation(MinecraftLocale.ZH_CN, "蓝钢"))
                .ingot(3).fluid()
                .color(0x779ac6).secondaryColor(0x191948).iconSet(METALLIC)
                .appendFlags(EXT_METAL, GENERATE_FRAME, GENERATE_GEAR, GENERATE_BOLT_SCREW, GENERATE_LONG_ROD)
                .components(SterlingSilver, 1, BismuthBronze, 1, Steel, 2, BlackSteel, 4)
                .toolStats(ToolProperty.Builder.of(15.0F, 6.0F, 1024, 3)
                        .attackSpeed(0.1F).enchantability(33).build())
                .blast(b -> b.temp(1813, GasTier.LOW)
                        .blastStats(VA[HV], 1000))
                .register();

        Basalt = REGISTRATE.material("basalt")
                .localization(text -> text.source("Basalt")
                        .translation(MinecraftLocale.ZH_CN, "玄武岩"))
                .dust(1)
                .color(0x5c5c5c).secondaryColor(0x1b2632).iconSet(ROUGH)
                .flags(NO_SMASHING, DECOMPOSITION_BY_CENTRIFUGING)
                .components(Olivine, 1, Calcite, 3, Flint, 8, DarkAsh, 4)
                .register();

        GraniticMineralSand = REGISTRATE.material("granitic_mineral_sand")
                .localization(text -> text.source("Granitic Mineral Sand")
                        .translation(MinecraftLocale.ZH_CN, "花岗岩矿砂"))
                .dust(1).ore()
                .color(0xd69077).secondaryColor(0x71352c).iconSet(SAND)
                .components(Magnetite, 1, Deepslate, 1)
                .flags(BLAST_FURNACE_CALCITE_DOUBLE)
                .register();

        Redrock = REGISTRATE.material("redrock")
                .localization(text -> text.source("Redrock")
                        .translation(MinecraftLocale.ZH_CN, "红岩"))
                .dust(1)
                .color(0xffa49e).secondaryColor(0x52362a).iconSet(ROUGH)
                .flags(NO_SMASHING, DECOMPOSITION_BY_CENTRIFUGING)
                .components(Calcite, 2, Flint, 1)
                .register();

        GarnetSand = REGISTRATE.material("garnet_sand")
                .localization(text -> text.source("Garnet Sand")
                        .translation(MinecraftLocale.ZH_CN, "石榴石砂"))
                .dust(1).ore()
                .color(0xcc4c25).secondaryColor(0x510b04).iconSet(SAND)
                .flags(DECOMPOSITION_BY_CENTRIFUGING)
                .components(Almandine, 1, Andradite, 1, Grossular, 1, Pyrope, 1, Spessartine, 1, Uvarovite, 1)
                .register();

        HSSG = REGISTRATE.material("hssg")
                .localization(text -> text.source("HSS-G")
                        .translation(MinecraftLocale.ZH_CN, "高速钢-G"))
                .ingot(3).fluid()
                .color(0x9cbabe).secondaryColor(0x032550).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_SMALL_GEAR, GENERATE_FRAME, GENERATE_SPRING, GENERATE_FINE_WIRE,
                        GENERATE_FOIL, GENERATE_GEAR)
                .components(TungstenSteel, 5, Chromium, 1, Molybdenum, 2, Vanadium, 1)
                .rotorStats(205, 140, 5.5f, 4000)
                .cableProperties(GTValues.V[6], 4, 2)
                .blast(b -> b.temp(4200, GasTier.MID)
                        .blastStats(VA[GTValues.EV], 1300)
                        .vacuumStats(VA[HV]))
                .register();

        RedAlloy = REGISTRATE.material("red_alloy")
                .localization(text -> text.source("Red Alloy")
                        .translation(MinecraftLocale.ZH_CN, "红色合金"))
                .ingot(0)
                .liquid(new FluidBuilder().temperature(1400))
                .color(0xc55252).secondaryColor(0xC80000).iconSet(METALLIC)
                .appendFlags(STD_METAL, GENERATE_FINE_WIRE, GENERATE_BOLT_SCREW, GENERATE_SPRING_SMALL,
                        DISABLE_DECOMPOSITION)
                .components(Copper, 1, Redstone, 4)
                .cableProperties(GTValues.V[0], 1, 0)
                .register();

        BasalticMineralSand = REGISTRATE.material("basaltic_mineral_sand")
                .localization(text -> text.source("Basaltic Mineral Sand")
                        .translation(MinecraftLocale.ZH_CN, "玄武岩矿砂"))
                .dust(1).ore()
                .color(0x5c5c5c).secondaryColor(0x283228).iconSet(SAND)
                .components(Magnetite, 1, Basalt, 1)
                .flags(BLAST_FURNACE_CALCITE_DOUBLE)
                .register();

        HSSE = REGISTRATE.material("hsse")
                .localization(text -> text.source("HSS-E")
                        .translation(MinecraftLocale.ZH_CN, "高速钢-E"))
                .ingot(4).fluid()
                .color(0x9d9cbe).secondaryColor(0x2b0350).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_FRAME, GENERATE_RING, GENERATE_GEAR)
                .components(HSSG, 6, Cobalt, 1, Manganese, 1, Silicon, 1)
                .toolStats(ToolProperty.Builder.of(5.0F, 10.0F, 3072, 4)
                        .attackSpeed(0.3F).enchantability(33).build())
                .rotorStats(280, 140, 8.0f, 5120)
                .blast(b -> b.temp(5000, GasTier.HIGH)
                        .blastStats(VA[GTValues.EV], 1400)
                        .vacuumStats(VA[HV]))
                .register();

        HSSS = REGISTRATE.material("hsss")
                .localization(text -> text.source("HSS-S")
                        .translation(MinecraftLocale.ZH_CN, "高速钢-S"))
                .ingot(4).fluid()
                .color(0xa482bf).secondaryColor(0x66000e).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_SMALL_GEAR, GENERATE_RING, GENERATE_FRAME, GENERATE_ROTOR,
                        GENERATE_ROUND, GENERATE_FOIL, GENERATE_GEAR)
                .components(HSSG, 6, Iridium, 2, Osmium, 1)
                .rotorStats(250, 180, 7.0f, 3000)
                .blast(b -> b.temp(5000, GasTier.HIGH)
                        .blastStats(VA[GTValues.EV], 1500)
                        .vacuumStats(VA[EV], 200))
                .register();

        IridiumMetalResidue = REGISTRATE.material("iridium_metal_residue")
                .localization(text -> text.source("Iridium Metal Residue")
                        .translation(MinecraftLocale.ZH_CN, "铱金属渣"))
                .dust()
                .color(0x484a5e).secondaryColor(0x3e1c38).iconSet(METALLIC)
                .flags(DISABLE_DECOMPOSITION)
                .components(Iridium, 1, Chlorine, 3, PlatinumSludgeResidue, 1)
                .register();

        Granite = REGISTRATE.material("granite")
                .localization(text -> text.source("Granite")
                        .translation(MinecraftLocale.ZH_CN, "花岗岩"))
                .dust()
                .color(0xd69077).secondaryColor(0x71352c).iconSet(ROUGH)
                .flags(DECOMPOSITION_BY_CENTRIFUGING)
                .components(SiliconDioxide, 4, Redrock, 1)
                .register();

        Brick = REGISTRATE.material("brick")
                .localization(text -> text.source("Brick")
                        .translation(MinecraftLocale.ZH_CN, "砖"))
                .dust()
                .color(0xc76245).secondaryColor(0x2d1610).iconSet(ROUGH)
                .flags(EXCLUDE_BLOCK_CRAFTING_RECIPES, NO_SMELTING, DECOMPOSITION_BY_CENTRIFUGING)
                .components(Clay, 1)
                .register();

        Fireclay = REGISTRATE.material("fireclay")
                .localization(text -> text.source("Fireclay")
                        .translation(MinecraftLocale.ZH_CN, "耐火黏土"))
                .dust()
                .color(0xffeab6).secondaryColor(0x84581c).iconSet(ROUGH)
                .flags(DECOMPOSITION_BY_CENTRIFUGING, NO_SMELTING)
                .components(Clay, 1, Brick, 1)
                .register();

        Diorite = REGISTRATE.material("diorite")
                .localization(text -> text.source("Diorite")
                        .translation(MinecraftLocale.ZH_CN, "闪长岩"))
                .dust()
                .color(0xe9e9e9).secondaryColor(0x7b7b7b)
                .iconSet(ROUGH)
                .flags(DECOMPOSITION_BY_CENTRIFUGING)
                .components(Mirabilite, 2, Clay, 7)
                .register();

        BlueAlloy = REGISTRATE.material("blue_alloy")
                .localization(text -> text.source("Blue Alloy")
                        .translation(MinecraftLocale.ZH_CN, "蓝色合金"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1400))
                .color(0x64B4FF).secondaryColor(0x3c7dba).iconSet(METALLIC)
                .flags(GENERATE_PLATE, GENERATE_BOLT_SCREW, DISABLE_DECOMPOSITION)
                .components(Electrotine, 4, Silver, 1)
                .cableProperties(GTValues.V[HV], 2, 1)
                .register();

        RadAway = REGISTRATE.material("rad_away")
                .localization(text -> text.source("Rad Away")
                        .translation(MinecraftLocale.ZH_CN, "消辐宁"))
                .dust()
                .color(0xe3a1d7).secondaryColor(0x9845a3).iconSet(ROUGH)
                .flags(DISABLE_DECOMPOSITION)
                .components(PotassiumIodide, 5, PrussianBlue, 3, DiethylenetriaminepentaaceticAcid, 5)
                .register();

        Blackstone = REGISTRATE.material("blackstone")
                .localization(text -> text.source("Blackstone")
                        .translation(MinecraftLocale.ZH_CN, "黑石"))
                .dust()
                .color(0x3c3947).secondaryColor(0x160f10).iconSet(ROUGH)
                .flags(NO_SMASHING)
                .components(DarkAsh, 2, Basalt, 1, Stone, 5)
                .register();
    }
}
