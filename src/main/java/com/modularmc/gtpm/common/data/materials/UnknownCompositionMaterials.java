package com.modularmc.gtpm.common.data.materials;

import com.modularmc.gtpm.api.data.chemical.material.properties.HazardProperty;
import com.modularmc.gtpm.api.data.chemical.material.properties.ToolProperty;
import com.modularmc.gtpm.api.fluids.FluidBuilder;
import com.modularmc.gtpm.api.fluids.attribute.FluidAttributes;
import com.modularmc.gtpm.api.item.tool.GTToolType;
import com.modularmc.gtpm.common.data.GTMedicalConditions;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.api.data.chemical.material.info.MaterialFlags.*;
import static com.modularmc.gtpm.api.data.chemical.material.info.MaterialIconSet.*;
import static com.modularmc.gtpm.api.data.tag.TagPrefix.dustSmall;
import static com.modularmc.gtpm.api.data.tag.TagPrefix.dustTiny;
import static com.modularmc.gtpm.common.data.GTMaterials.*;
import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public class UnknownCompositionMaterials {

    public static void register() {
        WoodGas = REGISTRATE.material("wood_gas")
                .localization(text -> text.source("Wood Gas")
                        .translation(MinecraftLocale.ZH_CN, "木煤气"))
                .gas()
                .color(0xDECD87).secondaryColor(0xdeb287)
                .register();

        WoodVinegar = REGISTRATE.material("wood_vinegar")
                .localization(text -> text.source("Wood Vinegar")
                        .translation(MinecraftLocale.ZH_CN, "木醋酸"))
                .fluid()
                .color(0xD45500).secondaryColor(0x905800)
                .register();

        WoodTar = REGISTRATE.material("wood_tar")
                .localization(text -> text.source("Wood Tar")
                        .translation(MinecraftLocale.ZH_CN, "木焦油"))
                .fluid()
                .color(0x3a271a).secondaryColor(0x28170B)
                .flags(STICKY, FLAMMABLE).register();

        CharcoalByproducts = REGISTRATE.material("charcoal_byproducts")
                .localization(text -> text.source("Charcoal Byproducts")
                        .translation(MinecraftLocale.ZH_CN, "木炭副产物"))
                .fluid().color(0x784421).register();

        Biomass = REGISTRATE.material("biomass")
                .localization(text -> text.source("Biomass")
                        .translation(MinecraftLocale.ZH_CN, "生物质"))
                .liquid(new FluidBuilder().customStill()).color(0x00FF00).register();

        BioDiesel = REGISTRATE.material("bio_diesel")
                .localization(text -> text.source("Bio Diesel")
                        .translation(MinecraftLocale.ZH_CN, "生物柴油"))
                .fluid().color(0xFF8000)
                .flags(FLAMMABLE, EXPLOSIVE).register();

        FermentedBiomass = REGISTRATE.material("fermented_biomass")
                .localization(text -> text.source("Fermented Biomass")
                        .translation(MinecraftLocale.ZH_CN, "发酵生物质"))
                .liquid(new FluidBuilder().temperature(300))
                .color(0x445500)
                .register();

        Creosote = REGISTRATE.material("creosote")
                .localization(text -> text.source("Creosote")
                        .translation(MinecraftLocale.ZH_CN, "杂酚油"))
                .liquid(new FluidBuilder().block(text -> text.source("Creosote")
                        .translation(MinecraftLocale.ZH_CN, "杂酚油")).customStill().burnTime(6400))
                .color(0x804000)
                .flags(STICKY).register();

        Diesel = REGISTRATE.material("diesel")
                .localization(text -> text.source("Diesel")
                        .translation(MinecraftLocale.ZH_CN, "柴油"))
                .liquid(new FluidBuilder().customStill()).flags(FLAMMABLE, EXPLOSIVE).register();

        RocketFuel = REGISTRATE.material("rocket_fuel")
                .localization(text -> text.source("Rocket Fuel")
                        .translation(MinecraftLocale.ZH_CN, "火箭燃料"))
                .fluid().flags(FLAMMABLE, EXPLOSIVE).color(0xBDB78C).register();

        Glue = REGISTRATE.material("glue")
                .localization(text -> text.source("Glue")
                        .translation(MinecraftLocale.ZH_CN, "胶水"))
                .liquid(new FluidBuilder().customStill()).flags(STICKY).register();

        Lubricant = REGISTRATE.material("lubricant")
                .localization(text -> text.source("Lubricant")
                        .translation(MinecraftLocale.ZH_CN, "润滑油"))
                .liquid(new FluidBuilder().customStill()).register();

        McGuffium239 = REGISTRATE.material("mc_guffium_239")
                .localization(text -> text.source("Mc Guffium 239")
                        .translation(MinecraftLocale.ZH_CN, "麦高芬-239"))
                .liquid(new FluidBuilder().customStill()).register();

        IndiumConcentrate = REGISTRATE.material("indium_concentrate")
                .localization(text -> text.source("Indium Concentrate")
                        .translation(MinecraftLocale.ZH_CN, "铟富集溶液"))
                .liquid(new FluidBuilder().attribute(FluidAttributes.ACID))
                .color(0x0E2950).register();

        SeedOil = REGISTRATE.material("seed_oil")
                .localization(text -> text.source("Seed Oil")
                        .translation(MinecraftLocale.ZH_CN, "种子油"))
                .liquid(new FluidBuilder().customStill())
                .color(0xFFFFFF)
                .flags(STICKY, FLAMMABLE).register();

        DrillingFluid = REGISTRATE.material("drilling_fluid")
                .localization(text -> text.source("Drilling Fluid")
                        .translation(MinecraftLocale.ZH_CN, "钻井液"))
                .fluid().color(0xFFFFAA).register();

        ConstructionFoam = REGISTRATE.material("construction_foam")
                .localization(text -> text.source("Construction Foam")
                        .translation(MinecraftLocale.ZH_CN, "建筑泡沫"))
                .fluid().color(0x808080).register();

        SulfuricHeavyFuel = REGISTRATE.material("sulfuric_heavy_fuel")
                .localization(text -> text.source("Sulfuric Heavy Fuel")
                        .translation(MinecraftLocale.ZH_CN, "含硫重燃油"))
                .liquid(new FluidBuilder().customStill()).flags(FLAMMABLE).register();

        HeavyFuel = REGISTRATE.material("heavy_fuel")
                .localization(text -> text.source("Heavy Fuel")
                        .translation(MinecraftLocale.ZH_CN, "重燃油"))
                .liquid(new FluidBuilder().customStill()).flags(FLAMMABLE).register();

        LightlyHydroCrackedHeavyFuel = REGISTRATE.material("lightly_hydro_cracked_heavy_fuel")
                .localization(text -> text.source("Lightly Hydro-Cracked Heavy Fuel")
                        .translation(MinecraftLocale.ZH_CN, "轻度加氢裂化重燃油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .color(0xFFFF00).flags(FLAMMABLE).register();

        SeverelyHydroCrackedHeavyFuel = REGISTRATE.material("severely_hydro_cracked_heavy_fuel")
                .localization(text -> text.source("Severely Hydro-Cracked Heavy Fuel")
                        .translation(MinecraftLocale.ZH_CN, "重度加氢裂化重燃油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .color(0xFFFF00).flags(FLAMMABLE).register();

        LightlySteamCrackedHeavyFuel = REGISTRATE.material("lightly_steam_cracked_heavy_fuel")
                .localization(text -> text.source("Lightly Steam-Cracked Heavy Fuel")
                        .translation(MinecraftLocale.ZH_CN, "轻度蒸汽裂化重燃油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .flags(FLAMMABLE).register();

        SeverelySteamCrackedHeavyFuel = REGISTRATE.material("severely_steam_cracked_heavy_fuel")
                .localization(text -> text.source("Severely Steam-Cracked Heavy Fuel")
                        .translation(MinecraftLocale.ZH_CN, "重度蒸汽裂化重燃油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .flags(FLAMMABLE).register();

        SulfuricLightFuel = REGISTRATE.material("sulfuric_light_fuel")
                .localization(text -> text.source("Sulfuric Light Fuel")
                        .translation(MinecraftLocale.ZH_CN, "含硫轻燃油"))
                .liquid(new FluidBuilder()
                        .customStill())
                .flags(FLAMMABLE).register();

        LightFuel = REGISTRATE.material("light_fuel")
                .localization(text -> text.source("Light Fuel")
                        .translation(MinecraftLocale.ZH_CN, "轻燃油"))
                .liquid(new FluidBuilder().customStill()).flags(FLAMMABLE).register();

        LightlyHydroCrackedLightFuel = REGISTRATE.material("lightly_hydro_cracked_light_fuel")
                .localization(text -> text.source("Lightly Hydro-Cracked Light Fuel")
                        .translation(MinecraftLocale.ZH_CN, "轻度加氢裂化轻燃油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .color(0xB7AF08).flags(FLAMMABLE).register();

        SeverelyHydroCrackedLightFuel = REGISTRATE.material("severely_hydro_cracked_light_fuel")
                .localization(text -> text.source("Severely Hydro-Cracked Light Fuel")
                        .translation(MinecraftLocale.ZH_CN, "重度加氢裂化轻燃油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .color(0xB7AF08).flags(FLAMMABLE).register();

        LightlySteamCrackedLightFuel = REGISTRATE.material("lightly_steam_cracked_light_fuel")
                .localization(text -> text.source("Lightly Steam-Cracked Light Fuel")
                        .translation(MinecraftLocale.ZH_CN, "轻度蒸汽裂化轻燃油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .flags(FLAMMABLE).register();

        SeverelySteamCrackedLightFuel = REGISTRATE.material("severely_steam_cracked_light_fuel")
                .localization(text -> text.source("Severely Steam-Cracked Light Fuel")
                        .translation(MinecraftLocale.ZH_CN, "重度蒸汽裂化轻燃油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .flags(FLAMMABLE).register();

        SulfuricNaphtha = REGISTRATE.material("sulfuric_naphtha")
                .localization(text -> text.source("Sulfuric Naphtha")
                        .translation(MinecraftLocale.ZH_CN, "含硫石脑油"))
                .liquid(new FluidBuilder().customStill()).flags(FLAMMABLE).register();

        Naphtha = REGISTRATE.material("naphtha")
                .localization(text -> text.source("Naphtha")
                        .translation(MinecraftLocale.ZH_CN, "石脑油"))
                .liquid(new FluidBuilder().customStill()).flags(FLAMMABLE).register();

        LightlyHydroCrackedNaphtha = REGISTRATE.material("lightly_hydro_cracked_naphtha")
                .localization(text -> text.source("Lightly Hydro-Cracked Naphtha")
                        .translation(MinecraftLocale.ZH_CN, "轻度加氢裂化石脑油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .color(0xBFB608).flags(FLAMMABLE).register();

        SeverelyHydroCrackedNaphtha = REGISTRATE.material("severely_hydro_cracked_naphtha")
                .localization(text -> text.source("Severely Hydro-Cracked Naphtha")
                        .translation(MinecraftLocale.ZH_CN, "重度加氢裂化石脑油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .color(0xBFB608).flags(FLAMMABLE).register();

        LightlySteamCrackedNaphtha = REGISTRATE.material("lightly_steam_cracked_naphtha")
                .localization(text -> text.source("Lightly Steam-Cracked Naphtha")
                        .translation(MinecraftLocale.ZH_CN, "轻度蒸汽裂化石脑油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .color(0xBFB608).flags(FLAMMABLE).register();

        SeverelySteamCrackedNaphtha = REGISTRATE.material("severely_steam_cracked_naphtha")
                .localization(text -> text.source("Severely Steam-Cracked Naphtha")
                        .translation(MinecraftLocale.ZH_CN, "重度蒸汽裂化石脑油"))
                .liquid(new FluidBuilder()
                        .temperature(775)
                        .customStill())
                .color(0xBFB608).flags(FLAMMABLE).register();

        SulfuricGas = REGISTRATE.material("sulfuric_gas")
                .localization(text -> text.source("Sulfuric Gas")
                        .translation(MinecraftLocale.ZH_CN, "含硫炼油气"))
                .gas(new FluidBuilder().customStill())
                .color(0xECDCCC).register();

        RefineryGas = REGISTRATE.material("refinery_gas")
                .localization(text -> text.source("Refinery Gas")
                        .translation(MinecraftLocale.ZH_CN, "炼油气"))
                .gas(new FluidBuilder().customStill())
                .color(0xB4B4B4)
                .flags(FLAMMABLE)
                .register();

        LightlyHydroCrackedGas = REGISTRATE.material("lightly_hydro_cracked_gas")
                .localization(text -> text.source("Lightly Hydro-Cracked Gas")
                        .translation(MinecraftLocale.ZH_CN, "轻度加氢裂化炼油气"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xA0A0A0)
                .flags(FLAMMABLE)
                .register();

        SeverelyHydroCrackedGas = REGISTRATE.material("severely_hydro_cracked_gas")
                .localization(text -> text.source("Severely Hydro-Cracked Gas")
                        .translation(MinecraftLocale.ZH_CN, "重度加氢裂化炼油气"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xC8C8C8)
                .flags(FLAMMABLE)
                .register();

        LightlySteamCrackedGas = REGISTRATE.material("lightly_steam_cracked_gas")
                .localization(text -> text.source("Lightly Steam-Cracked Gas")
                        .translation(MinecraftLocale.ZH_CN, "轻度蒸汽裂化炼油气"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xE0E0E0)
                .flags(FLAMMABLE)
                .register();

        SeverelySteamCrackedGas = REGISTRATE.material("severely_steam_cracked_gas")
                .localization(text -> text.source("Severely Steam-Cracked Gas")
                        .translation(MinecraftLocale.ZH_CN, "重度蒸汽裂化炼油气"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xE0E0E0).flags(FLAMMABLE).register();

        HydroCrackedEthane = REGISTRATE.material("hydro_cracked_ethane")
                .localization(text -> text.source("Hydro-Cracked Ethane")
                        .translation(MinecraftLocale.ZH_CN, "加氢裂化乙烷"))
                .gas(new FluidBuilder().temperature(775))
                .color(0x9696BC).flags(FLAMMABLE).register();

        HydroCrackedEthylene = REGISTRATE.material("hydro_cracked_ethylene")
                .localization(text -> text.source("Hydro-Cracked Ethylene")
                        .translation(MinecraftLocale.ZH_CN, "加氢裂化乙烯"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xA3A3A0).flags(FLAMMABLE).register();

        HydroCrackedPropene = REGISTRATE.material("hydro_cracked_propene")
                .localization(text -> text.source("Hydro-Cracked Propene")
                        .translation(MinecraftLocale.ZH_CN, "加氢裂化丙烯"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xBEA540).flags(FLAMMABLE).register();

        HydroCrackedPropane = REGISTRATE.material("hydro_cracked_propane")
                .localization(text -> text.source("Hydro-Cracked Propane")
                        .translation(MinecraftLocale.ZH_CN, "加氢裂化丙烷"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xBEA540).flags(FLAMMABLE).register();

        HydroCrackedButane = REGISTRATE.material("hydro_cracked_butane")
                .localization(text -> text.source("Hydro-Cracked Butane")
                        .translation(MinecraftLocale.ZH_CN, "加氢裂化丁烷"))
                .gas(new FluidBuilder().temperature(775))
                .color(0x852C18).flags(FLAMMABLE).register();

        HydroCrackedButene = REGISTRATE.material("hydro_cracked_butene")
                .localization(text -> text.source("Hydro-Cracked Butene")
                        .translation(MinecraftLocale.ZH_CN, "加氢裂化丁烯"))
                .gas(new FluidBuilder().temperature(775))
                .color(0x993E05).flags(FLAMMABLE).register();

        HydroCrackedButadiene = REGISTRATE.material("hydro_cracked_butadiene")
                .localization(text -> text.source("Hydro-Cracked Butadiene")
                        .translation(MinecraftLocale.ZH_CN, "加氢裂化丁二烯"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xAD5203).flags(FLAMMABLE).register();

        SteamCrackedEthane = REGISTRATE.material("steam_cracked_ethane")
                .localization(text -> text.source("Steam-Cracked Ethane")
                        .translation(MinecraftLocale.ZH_CN, "蒸汽裂化乙烷"))
                .gas(new FluidBuilder().temperature(775))
                .color(0x9696BC).flags(FLAMMABLE).register();

        SteamCrackedEthylene = REGISTRATE.material("steam_cracked_ethylene")
                .localization(text -> text.source("Steam-Cracked Ethylene")
                        .translation(MinecraftLocale.ZH_CN, "蒸汽裂化乙烯"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xA3A3A0).flags(FLAMMABLE).register();

        SteamCrackedPropene = REGISTRATE.material("steam_cracked_propene")
                .localization(text -> text.source("Steam-Cracked Propene")
                        .translation(MinecraftLocale.ZH_CN, "蒸汽裂化丙烯"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xBEA540).flags(FLAMMABLE).register();

        SteamCrackedPropane = REGISTRATE.material("steam_cracked_propane")
                .localization(text -> text.source("Steam-Cracked Propane")
                        .translation(MinecraftLocale.ZH_CN, "蒸汽裂化丙烷"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xBEA540).flags(FLAMMABLE).register();

        SteamCrackedButane = REGISTRATE.material("steam_cracked_butane")
                .localization(text -> text.source("Steam-Cracked Butane")
                        .translation(MinecraftLocale.ZH_CN, "蒸汽裂化丁烷"))
                .gas(new FluidBuilder().temperature(775))
                .color(0x852C18).flags(FLAMMABLE).register();

        SteamCrackedButene = REGISTRATE.material("steam_cracked_butene")
                .localization(text -> text.source("Steam-Cracked Butene")
                        .translation(MinecraftLocale.ZH_CN, "蒸汽裂化丁烯"))
                .gas(new FluidBuilder().temperature(775))
                .color(0x993E05).flags(FLAMMABLE).register();

        SteamCrackedButadiene = REGISTRATE.material("steam_cracked_butadiene")
                .localization(text -> text.source("Steam-Cracked Butadiene")
                        .translation(MinecraftLocale.ZH_CN, "蒸汽裂化丁二烯"))
                .gas(new FluidBuilder().temperature(775))
                .color(0xAD5203).flags(FLAMMABLE).register();

        LPG = REGISTRATE.material("lpg")
                .localization(text -> text.source("LPG")
                        .translation(MinecraftLocale.ZH_CN, "液化石油气"))
                .liquid(new FluidBuilder().customStill())
                .color(0xFCFCAC).flags(FLAMMABLE, EXPLOSIVE).register();

        RawGrowthMedium = REGISTRATE.material("raw_growth_medium")
                .localization(text -> text.source("Raw Growth Medium")
                        .translation(MinecraftLocale.ZH_CN, "培养基原液"))
                .fluid().color(0xA47351).register();

        SterileGrowthMedium = REGISTRATE.material("sterilized_growth_medium")
                .localization(text -> text.source("Sterilized Growth Medium")
                        .translation(MinecraftLocale.ZH_CN, "无菌培养基"))
                .fluid().color(0xAC876E).register();

        Oil = REGISTRATE.material("oil")
                .localization(text -> text.source("Oil")
                        .translation(MinecraftLocale.ZH_CN, "石油"))
                .liquid(new FluidBuilder().block(text -> text.source("Oil")
                        .translation(MinecraftLocale.ZH_CN, "石油")).customStill())
                .color(0x0A0A0A)
                .flags(STICKY, FLAMMABLE)
                .register();

        HeavyOil = REGISTRATE.material("heavy_oil")
                .localization(text -> text.source("Heavy Oil")
                        .translation(MinecraftLocale.ZH_CN, "重油"))
                .liquid(new FluidBuilder().block(text -> text.source("Heavy Oil")
                        .translation(MinecraftLocale.ZH_CN, "重油")).customStill())
                .color(0x0A0A0A)
                .flags(STICKY, FLAMMABLE)
                .register();

        RawOil = REGISTRATE.material("raw_oil")
                .localization(text -> text.source("Raw Oil")
                        .translation(MinecraftLocale.ZH_CN, "原油"))
                .liquid(new FluidBuilder().block(text -> text.source("Raw Oil")
                        .translation(MinecraftLocale.ZH_CN, "原油")).customStill())
                .color(0x0A0A0A)
                .flags(STICKY, FLAMMABLE)
                .register();

        LightOil = REGISTRATE.material("light_oil")
                .localization(text -> text.source("Light Oil")
                        .translation(MinecraftLocale.ZH_CN, "轻油"))
                .liquid(new FluidBuilder().block(text -> text.source("Light Oil")
                        .translation(MinecraftLocale.ZH_CN, "轻油")).customStill())
                .color(0x0A0A0A)
                .flags(STICKY, FLAMMABLE)
                .register();

        NaturalGas = REGISTRATE.material("natural_gas")
                .localization(text -> text.source("Natural Gas")
                        .translation(MinecraftLocale.ZH_CN, "天然气"))
                .gas(new FluidBuilder().block(text -> text.source("Natural Gas")
                        .translation(MinecraftLocale.ZH_CN, "天然气")).customStill())
                .flags(FLAMMABLE, EXPLOSIVE).register();

        Bacteria = REGISTRATE.material("bacteria")
                .localization(text -> text.source("Bacteria")
                        .translation(MinecraftLocale.ZH_CN, "细菌"))
                .fluid().color(0x808000).register();

        BacterialSludge = REGISTRATE.material("bacterial_sludge")
                .localization(text -> text.source("Bacterial Sludge")
                        .translation(MinecraftLocale.ZH_CN, "细菌浆液"))
                .fluid().color(0x355E3B).register();

        EnrichedBacterialSludge = REGISTRATE.material("enriched_bacterial_sludge")
                .localization(text -> text.source("Enriched Bacterial Sludge")
                        .translation(MinecraftLocale.ZH_CN, "富集细菌浆液"))
                .fluid().color(0x7FFF00).register();

        Mutagen = REGISTRATE.material("mutagen")
                .localization(text -> text.source("Mutagen")
                        .translation(MinecraftLocale.ZH_CN, "诱变剂"))
                .fluid().color(0x00FF7F).register();

        GelatinMixture = REGISTRATE.material("gelatin_mixture")
                .localization(text -> text.source("Gelatin Mixture")
                        .translation(MinecraftLocale.ZH_CN, "明胶混合物"))
                .fluid().color(0x588BAE).register();

        RawGasoline = REGISTRATE.material("raw_gasoline")
                .localization(text -> text.source("Raw Gasoline")
                        .translation(MinecraftLocale.ZH_CN, "粗汽油"))
                .fluid().color(0xFF6400).flags(FLAMMABLE).register();

        Gasoline = REGISTRATE.material("gasoline")
                .localization(text -> text.source("Gasoline")
                        .translation(MinecraftLocale.ZH_CN, "汽油"))
                .fluid().color(0xFAA500).flags(FLAMMABLE, EXPLOSIVE).register();

        HighOctaneGasoline = REGISTRATE.material("high_octane_gasoline")
                .localization(text -> text.source("High Octane Gasoline")
                        .translation(MinecraftLocale.ZH_CN, "高辛烷值汽油"))
                .fluid().color(0xFFA500).flags(FLAMMABLE, EXPLOSIVE).register();

        CoalGas = REGISTRATE.material("coal_gas")
                .localization(text -> text.source("Coal Gas")
                        .translation(MinecraftLocale.ZH_CN, "煤气"))
                .gas().color(0x333333).register();

        CoalTar = REGISTRATE.material("coal_tar")
                .localization(text -> text.source("Coal Tar")
                        .translation(MinecraftLocale.ZH_CN, "煤焦油"))
                .fluid().color(0x1A1A1A).flags(STICKY, FLAMMABLE).register();

        Gunpowder = REGISTRATE.material("gunpowder")
                .localization(text -> text.source("Gunpowder")
                        .translation(MinecraftLocale.ZH_CN, "火药"))
                .dust(0)
                .color(0xa4a4a4).secondaryColor(0x767676).iconSet(ROUGH)
                .flags(FLAMMABLE, EXPLOSIVE, NO_SMELTING, NO_SMASHING)
                .components(Saltpeter, 2, Sulfur, 1, Carbon, 3)
                .register();

        Oilsands = REGISTRATE.material("oilsands")
                .localization(text -> text.source("Oilsands")
                        .translation(MinecraftLocale.ZH_CN, "油砂"))
                .dust(1).ore()
                .color(0xe3c78a).secondaryColor(0x161e22).iconSet(SAND)
                .flags(FLAMMABLE)
                .register();

        RareEarth = REGISTRATE.material("rare_earth")
                .localization(text -> text.source("Rare Earth")
                        .translation(MinecraftLocale.ZH_CN, "稀土"))
                .dust(0)
                .color(0xffdc88).secondaryColor(0xe99673).iconSet(FINE)
                .register();

        Stone = REGISTRATE.material("stone")
                .localization(text -> text.source("Stone")
                        .translation(MinecraftLocale.ZH_CN, "石头"))
                .dust(2)
                .color(0x8f8f8f).secondaryColor(0x898989).iconSet(ROUGH)
                .flags(MORTAR_GRINDABLE, GENERATE_GEAR, NO_SMASHING, NO_SMELTING)
                .register();

        Lava = REGISTRATE.material("lava")
                .localization(text -> text.source("Lava")
                        .translation(MinecraftLocale.ZH_CN, "熔岩"))
                .fluid().color(0xFF4000).register();

        Netherite = REGISTRATE.material("netherite")
                .localization(text -> text.source("Netherite")
                        .translation(MinecraftLocale.ZH_CN, "下界合金"))
                .ingot().color(0x4b4042).secondaryColor(0x474447)
                .flags(FIRE_RESISTANT)
                .toolStats(ToolProperty.Builder.of(10.0F, 4.0F, 2032, 4)
                        .enchantability(21).build())
                .register();

        Glowstone = REGISTRATE.material("glowstone")
                .localization(text -> text.source("Glowstone")
                        .translation(MinecraftLocale.ZH_CN, "荧石"))
                .dust(1)
                .liquid(new FluidBuilder().temperature(500))
                .color(0xfcb34c).secondaryColor(0xce7533).iconSet(SHINY)
                .flags(NO_SMASHING, GENERATE_PLATE, EXCLUDE_PLATE_COMPRESSOR_RECIPE,
                        EXCLUDE_BLOCK_CRAFTING_BY_HAND_RECIPES)
                .register();

        NetherStar = REGISTRATE.material("nether_star")
                .localization(text -> text.source("Nether Star")
                        .translation(MinecraftLocale.ZH_CN, "下界之星"))
                .gem(4)
                .color(0xfeffc6).secondaryColor(0x7fd7e2)
                .iconSet(NETHERSTAR)
                .flags(NO_SMASHING, NO_SMELTING, GENERATE_LENS)
                .register();

        Endstone = REGISTRATE.material("endstone")
                .localization(text -> text.source("Endstone")
                        .translation(MinecraftLocale.ZH_CN, "末地石"))
                .dust(1)
                .color(0xf6fabd).secondaryColor(0xc5be8b).iconSet(ROUGH)
                .flags(NO_SMASHING)
                .register();

        Netherrack = REGISTRATE.material("netherrack")
                .localization(text -> text.source("Netherrack")
                        .translation(MinecraftLocale.ZH_CN, "地狱岩"))
                .dust(1)
                .color(0x7c4249).secondaryColor(0x400b0b).iconSet(ROUGH)
                .flags(NO_SMASHING, FLAMMABLE)
                .register();

        CetaneBoostedDiesel = REGISTRATE.material("cetane_boosted_diesel")
                .localization(text -> text.source("Cetane Boosted Diesel")
                        .translation(MinecraftLocale.ZH_CN, "高十六烷值柴油"))
                .liquid(new FluidBuilder().customStill())
                .color(0xC8FF00)
                .flags(FLAMMABLE, EXPLOSIVE)
                .register();

        Collagen = REGISTRATE.material("collagen")
                .localization(text -> text.source("Collagen")
                        .translation(MinecraftLocale.ZH_CN, "胶原"))
                .dust(1)
                .color(0xffadb7).secondaryColor(0x80471C).iconSet(ROUGH)
                .register();

        Gelatin = REGISTRATE.material("gelatin")
                .localization(text -> text.source("Gelatin")
                        .translation(MinecraftLocale.ZH_CN, "明胶"))
                .dust(1)
                .color(0xfaf7cb).secondaryColor(0x693d00).iconSet(ROUGH)
                .register();

        Agar = REGISTRATE.material("agar")
                .localization(text -> text.source("Agar")
                        .translation(MinecraftLocale.ZH_CN, "琼脂"))
                .dust(1)
                .color(0xbdd168).secondaryColor(0x403218).iconSet(ROUGH)
                .register();

        Milk = REGISTRATE.material("milk")
                .localization(text -> text.source("Milk")
                        .translation(MinecraftLocale.ZH_CN, "牛奶"))
                .liquid(new FluidBuilder()
                        .temperature(295)
                        .customStill())
                .color(0xfffbf0).secondaryColor(0xf6eac8).iconSet(FINE)
                .register();

        Cocoa = REGISTRATE.material("cocoa")
                .localization(text -> text.source("Cocoa")
                        .translation(MinecraftLocale.ZH_CN, "可可"))
                .dust(0)
                .color(0x976746).secondaryColor(0x301a0a).iconSet(FINE)
                .register();

        Wheat = REGISTRATE.material("wheat")
                .localization(text -> text.source("Wheat")
                        .translation(MinecraftLocale.ZH_CN, "小麦"))
                .dust(0)
                .color(0xdcbb65).secondaryColor(0x565138).iconSet(FINE)
                .register();

        Meat = REGISTRATE.material("meat")
                .localization(text -> text.source("Meat")
                        .translation(MinecraftLocale.ZH_CN, "肉"))
                .dust(1)
                .color(0xe85048).secondaryColor(0x470a06).iconSet(SAND)
                .register();

        Wood = REGISTRATE.material("wood")
                .localization(text -> text.source("Wood")
                        .translation(MinecraftLocale.ZH_CN, "木"))
                .wood()
                .color(0xc29f6d).secondaryColor(0x643200).iconSet(WOOD)
                .fluidPipeProperties(340, 5, false)
                .toolStats(ToolProperty.Builder.of(1.0F, 1.0F, 128, 1, GTToolType.SOFT_MALLET).build())
                .flags(GENERATE_PLATE, GENERATE_ROD, GENERATE_BOLT_SCREW, GENERATE_LONG_ROD, FLAMMABLE, GENERATE_GEAR,
                        GENERATE_FRAME)
                .register();

        Paper = REGISTRATE.material("paper")
                .localization(text -> text.source("Paper")
                        .translation(MinecraftLocale.ZH_CN, "纸"))
                .dust(0)
                .color(0xF9F9F9).secondaryColor(0xECECEC).iconSet(DULL)
                .flags(GENERATE_PLATE, FLAMMABLE, NO_SMELTING, NO_SMASHING,
                        MORTAR_GRINDABLE, EXCLUDE_PLATE_COMPRESSOR_RECIPE)
                .register();

        FishOil = REGISTRATE.material("fish_oil")
                .localization(text -> text.source("Fish Oil")
                        .translation(MinecraftLocale.ZH_CN, "鱼油"))
                .fluid()
                .color(0xDCC15D)
                .flags(STICKY, FLAMMABLE)
                .register();

        RubySlurry = REGISTRATE.material("ruby_slurry")
                .localization(text -> text.source("Ruby Slurry")
                        .translation(MinecraftLocale.ZH_CN, "红宝石浆液"))
                .fluid().color(0xff6464).register();

        SapphireSlurry = REGISTRATE.material("sapphire_slurry")
                .localization(text -> text.source("Sapphire Slurry")
                        .translation(MinecraftLocale.ZH_CN, "蓝宝石浆液"))
                .fluid().color(0x6464c8).register();

        GreenSapphireSlurry = REGISTRATE.material("green_sapphire_slurry")
                .localization(text -> text.source("Green Sapphire Slurry")
                        .translation(MinecraftLocale.ZH_CN, "绿色蓝宝石浆液"))
                .fluid().color(0x64c882).register();

        // These colors are much nicer looking than those in MC's EnumDyeColor
        DyeBlack = REGISTRATE.material("black_dye")
                .localization(text -> text.source("Black Dye")
                        .translation(MinecraftLocale.ZH_CN, "黑色染料"))
                .fluid().color(0x202020).register();

        DyeRed = REGISTRATE.material("red_dye")
                .localization(text -> text.source("Red Dye")
                        .translation(MinecraftLocale.ZH_CN, "红色染料"))
                .fluid().color(0xFF0000).register();

        DyeGreen = REGISTRATE.material("green_dye")
                .localization(text -> text.source("Green Dye")
                        .translation(MinecraftLocale.ZH_CN, "绿色染料"))
                .fluid().color(0x00FF00).register();

        DyeBrown = REGISTRATE.material("brown_dye")
                .localization(text -> text.source("Brown Dye")
                        .translation(MinecraftLocale.ZH_CN, "棕色染料"))
                .fluid().color(0x604000).register();

        DyeBlue = REGISTRATE.material("blue_dye")
                .localization(text -> text.source("Blue Dye")
                        .translation(MinecraftLocale.ZH_CN, "蓝色染料"))
                .fluid().color(0x0020FF).register();

        DyePurple = REGISTRATE.material("purple_dye")
                .localization(text -> text.source("Purple Dye")
                        .translation(MinecraftLocale.ZH_CN, "紫色染料"))
                .fluid().color(0x800080).register();

        DyeCyan = REGISTRATE.material("cyan_dye")
                .localization(text -> text.source("Cyan Dye")
                        .translation(MinecraftLocale.ZH_CN, "青色染料"))
                .fluid().color(0x00FFFF).register();

        DyeLightGray = REGISTRATE.material("light_gray_dye")
                .localization(text -> text.source("Light Gray Dye")
                        .translation(MinecraftLocale.ZH_CN, "淡灰色染料"))
                .fluid().color(0xC0C0C0).register();

        DyeGray = REGISTRATE.material("gray_dye")
                .localization(text -> text.source("Gray Dye")
                        .translation(MinecraftLocale.ZH_CN, "灰色染料"))
                .fluid().color(0x808080).register();

        DyePink = REGISTRATE.material("pink_dye")
                .localization(text -> text.source("Pink Dye")
                        .translation(MinecraftLocale.ZH_CN, "粉红色染料"))
                .fluid().color(0xFFC0C0).register();

        DyeLime = REGISTRATE.material("lime_dye")
                .localization(text -> text.source("Lime Dye")
                        .translation(MinecraftLocale.ZH_CN, "黄绿色染料"))
                .fluid().color(0x80FF80).register();

        DyeYellow = REGISTRATE.material("yellow_dye")
                .localization(text -> text.source("Yellow Dye")
                        .translation(MinecraftLocale.ZH_CN, "黄色染料"))
                .fluid().color(0xFFFF00).register();

        DyeLightBlue = REGISTRATE.material("light_blue_dye")
                .localization(text -> text.source("Light Blue Dye")
                        .translation(MinecraftLocale.ZH_CN, "淡蓝色染料"))
                .fluid().color(0x6080FF).register();

        DyeMagenta = REGISTRATE.material("magenta_dye")
                .localization(text -> text.source("Magenta Dye")
                        .translation(MinecraftLocale.ZH_CN, "品红色染料"))
                .fluid().color(0xFF00FF).register();

        DyeOrange = REGISTRATE.material("orange_dye")
                .localization(text -> text.source("Orange Dye")
                        .translation(MinecraftLocale.ZH_CN, "橙色染料"))
                .fluid().color(0xFF8000).register();

        DyeWhite = REGISTRATE.material("white_dye")
                .localization(text -> text.source("White Dye")
                        .translation(MinecraftLocale.ZH_CN, "白色染料"))
                .fluid().color(0xFFFFFF).register();

        ImpureEnrichedNaquadahSolution = REGISTRATE.material("impure_enriched_naquadah_solution")
                .localization(text -> text.source("Impure Enriched Naquadah Solution")
                        .translation(MinecraftLocale.ZH_CN, "含杂富集硅岩溶液"))
                .fluid().color(0x388438).register();

        EnrichedNaquadahSolution = REGISTRATE.material("enriched_naquadah_solution")
                .localization(text -> text.source("Enriched Naquadah Solution")
                        .translation(MinecraftLocale.ZH_CN, "富集硅岩溶液"))
                .fluid().color(0x3AAD3A).register();

        AcidicEnrichedNaquadahSolution = REGISTRATE.material("acidic_enriched_naquadah_solution")
                .localization(text -> text.source("Acidic Enriched Naquadah Solution")
                        .translation(MinecraftLocale.ZH_CN, "酸性富集硅岩溶液"))
                .liquid(new FluidBuilder().attribute(FluidAttributes.ACID))
                .color(0x3DD63D).register();

        EnrichedNaquadahWaste = REGISTRATE.material("enriched_naquadah_waste")
                .localization(text -> text.source("Enriched Naquadah Waste")
                        .translation(MinecraftLocale.ZH_CN, "富集硅岩废液"))
                .fluid().color(0x355B35).register();

        ImpureNaquadriaSolution = REGISTRATE.material("impure_naquadria_solution")
                .localization(text -> text.source("Impure Naquadria Solution")
                        .translation(MinecraftLocale.ZH_CN, "含杂超能硅岩溶液"))
                .fluid().color(0x518451).register();

        NaquadriaSolution = REGISTRATE.material("naquadria_solution")
                .localization(text -> text.source("Naquadria Solution")
                        .translation(MinecraftLocale.ZH_CN, "超能硅岩溶液"))
                .fluid().color(0x61AD61).register();

        AcidicNaquadriaSolution = REGISTRATE.material("acidic_naquadria_solution")
                .localization(text -> text.source("Acidic Naquadria Solution")
                        .translation(MinecraftLocale.ZH_CN, "酸性超能硅岩溶液"))
                .liquid(new FluidBuilder().attribute(FluidAttributes.ACID))
                .color(0x70D670).register();

        NaquadriaWaste = REGISTRATE.material("naquadria_waste")
                .localization(text -> text.source("Naquadria Waste")
                        .translation(MinecraftLocale.ZH_CN, "超能硅岩废液"))
                .fluid().color(0x425B42).register();

        Lapotron = REGISTRATE.material("lapotron")
                .localization(text -> text.source("Lapotron")
                        .translation(MinecraftLocale.ZH_CN, "兰波顿"))
                .gem()
                .color(0x7497ea).secondaryColor(0x1c0b39).iconSet(DIAMOND)
                .flags(DISABLE_MATERIAL_RECIPES)
                .ignoredTagPrefixes(dustTiny, dustSmall)
                .register();

        TreatedWood = REGISTRATE.material("treated_wood")
                .localization(text -> text.source("Treated Wood")
                        .translation(MinecraftLocale.ZH_CN, "防腐木"))
                .wood()
                .color(0x644218).secondaryColor(0x4e0b00).iconSet(WOOD)
                .fluidPipeProperties(340, 10, false)
                .flags(GENERATE_PLATE, FLAMMABLE, GENERATE_ROD, GENERATE_FRAME)
                .register();

        UUMatter = REGISTRATE.material("uu_matter")
                .localization(text -> text.source("UU-Matter")
                        .translation(MinecraftLocale.ZH_CN, "UU物质"))
                .liquid(new FluidBuilder()
                        .temperature(300)
                        .customStill())
                .register();

        PCBCoolant = REGISTRATE.material("pcb_coolant")
                .localization(text -> text.source("PCB Coolant")
                        .translation(MinecraftLocale.ZH_CN, "多氯联苯冷却液 "))
                .fluid().color(0xD5D69C)
                .hazard(HazardProperty.HazardTrigger.INHALATION, GTMedicalConditions.CARCINOGEN)
                .register();

        Sculk = REGISTRATE.material("sculk")
                .localization(text -> text.source("Sculk")
                        .translation(MinecraftLocale.ZH_CN, "幽匿"))
                .dust(1)
                .color(0x015a5c).secondaryColor(0x001616).iconSet(ROUGH)
                .register();

        Wax = REGISTRATE.material("wax")
                .localization(text -> text.source("Wax")
                        .translation(MinecraftLocale.ZH_CN, "蜡"))
                .gem().fluid()
                .color(0xfabf29)
                .flags(NO_SMELTING)
                .register();

        BauxiteSlurry = REGISTRATE.material("bauxite_slurry")
                .localization(text -> text.source("Bauxite Slurry")
                        .translation(MinecraftLocale.ZH_CN, "铝土浆液"))
                .fluid()
                .color(0x051650)
                .register();

        CrackedBauxiteSlurry = REGISTRATE.material("cracked_bauxite_slurry")
                .localization(text -> text.source("Cracked Bauxite Slurry")
                        .translation(MinecraftLocale.ZH_CN, "裂化铝土浆液"))
                .liquid(775)
                .color(0x052C50)
                .register();

        BauxiteSludge = REGISTRATE.material("bauxite_sludge")
                .localization(text -> text.source("Bauxite Sludge")
                        .translation(MinecraftLocale.ZH_CN, "铝土泥渣"))
                .fluid()
                .color(0x563D2D)
                .register();

        DecalcifiedBauxiteSludge = REGISTRATE.material("decalcified_bauxite_sludge")
                .localization(text -> text.source("Decalcified Bauxite Sludge")
                        .translation(MinecraftLocale.ZH_CN, "脱钙铝土泥渣"))
                .fluid()
                .color(0x6F2DA8)
                .register();

        BauxiteSlag = REGISTRATE.material("bauxite_slag")
                .localization(text -> text.source("Bauxite Slag")
                        .translation(MinecraftLocale.ZH_CN, "铝土矿渣"))
                .dust()
                .color(0x6F2DA8).iconSet(SAND)
                .register();
    }
}
