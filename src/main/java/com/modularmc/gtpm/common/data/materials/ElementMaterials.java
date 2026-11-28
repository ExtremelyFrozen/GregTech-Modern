package com.modularmc.gtpm.common.data.materials;

import com.modularmc.gtpm.api.data.chemical.material.properties.ArmorProperty;
import com.modularmc.gtpm.api.data.chemical.material.properties.BlastProperty.GasTier;
import com.modularmc.gtpm.api.data.chemical.material.properties.HazardProperty;
import com.modularmc.gtpm.api.data.chemical.material.properties.PropertyKey;
import com.modularmc.gtpm.api.data.chemical.material.properties.ToolProperty;
import com.modularmc.gtpm.api.fluids.FluidBuilder;
import com.modularmc.gtpm.api.fluids.FluidState;
import com.modularmc.gtpm.api.fluids.attribute.FluidAttributes;
import com.modularmc.gtpm.api.fluids.store.FluidStorageKeys;
import com.modularmc.gtpm.api.item.tool.GTToolType;
import com.modularmc.gtpm.common.data.GTElements;
import com.modularmc.gtpm.common.data.GTMedicalConditions;

import com.modularmc.registrate.localization.MinecraftLocale;

import static com.modularmc.gtpm.api.GTValues.*;
import static com.modularmc.gtpm.api.data.chemical.material.info.MaterialFlags.*;
import static com.modularmc.gtpm.api.data.chemical.material.info.MaterialIconSet.*;
import static com.modularmc.gtpm.common.data.GTMaterials.*;
import static com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE;

public class ElementMaterials {

    public static void register() {
        Actinium = REGISTRATE.material("actinium")
                .localization(text -> text.source("Actinium")
                        .translation(MinecraftLocale.ZH_CN, "锕"))
                .color(0xC3D1FF).secondaryColor(0x397090).iconSet(METALLIC)
                .element(GTElements.Ac)
                .register();

        Aluminium = REGISTRATE.material("aluminium")
                .localization(text -> text.source("Aluminium")
                        .translation(MinecraftLocale.ZH_CN, "铝"))
                .ingot()
                .liquid(new FluidBuilder().temperature(933))
                .ore()
                .color(0x7db9d8).secondaryColor(0x756ac9c)
                .appendFlags(EXT2_METAL, GENERATE_GEAR, GENERATE_SMALL_GEAR, GENERATE_RING, GENERATE_FRAME,
                        GENERATE_SPRING, GENERATE_SPRING_SMALL, GENERATE_FINE_WIRE)
                .element(GTElements.Al)
                .toolStats(ToolProperty.Builder.of(6.0F, 7.5F, 768, 2)
                        .enchantability(14).build())
                .rotorStats(100, 140, 2.0f, 128)
                .cableProperties(V[EV], 1, 1)
                .fluidPipeProperties(1166, 100, true)
                .blast(1700, GasTier.LOW)
                .register();

        Americium = REGISTRATE.material("americium")
                .localization(text -> text.source("Americium")
                        .translation(MinecraftLocale.ZH_CN, "镅"))
                .ingot(3)
                .liquid(new FluidBuilder().temperature(1449))
                .plasma()
                .color(0x287869).iconSet(RADIOACTIVE)
                .appendFlags(EXT_METAL, GENERATE_FOIL, GENERATE_FINE_WIRE)
                .element(GTElements.Am)
                .itemPipeProperties(64, 64)
                .register();

        Antimony = REGISTRATE.material("antimony")
                .localization(text -> text.source("Antimony")
                        .translation(MinecraftLocale.ZH_CN, "锑"))
                .ingot()
                .liquid(new FluidBuilder().temperature(904))
                .color(0xeaeaff).secondaryColor(0x8181bd).iconSet(SHINY)
                .flags(MORTAR_GRINDABLE)
                .element(GTElements.Sb)
                .register();

        Argon = REGISTRATE.material("argon")
                .localization(text -> text.source("Argon")
                        .translation(MinecraftLocale.ZH_CN, "氩"))
                .gas().plasma()
                .color(0x00FF00)
                .element(GTElements.Ar)
                .register();

        Arsenic = REGISTRATE.material("arsenic")
                .localization(text -> text.source("Arsenic")
                        .translation(MinecraftLocale.ZH_CN, "砷"))
                .dust()
                .gas(new FluidBuilder()
                        .state(FluidState.GAS)
                        .temperature(887))
                .color(0x9c9c8d).secondaryColor(0x676756)
                .element(GTElements.As)
                .hazard(HazardProperty.HazardTrigger.INHALATION, GTMedicalConditions.ARSENICOSIS)
                .register();

        Astatine = REGISTRATE.material("astatine")
                .localization(text -> text.source("Astatine")
                        .translation(MinecraftLocale.ZH_CN, "砹"))
                .color(0x65204f).secondaryColor(0x17212b)
                .element(GTElements.At)
                .register();

        Barium = REGISTRATE.material("barium")
                .localization(text -> text.source("Barium")
                        .translation(MinecraftLocale.ZH_CN, "钡"))
                .dust()
                .color(0xede192).secondaryColor(0xa7ad4d).iconSet(METALLIC)
                .element(GTElements.Ba)
                .register();

        Berkelium = REGISTRATE.material("berkelium")
                .localization(text -> text.source("Berkelium")
                        .translation(MinecraftLocale.ZH_CN, "锫"))
                .color(0x645A88).iconSet(RADIOACTIVE)
                .element(GTElements.Bk)
                .register();

        Beryllium = REGISTRATE.material("beryllium")
                .localization(text -> text.source("Beryllium")
                        .translation(MinecraftLocale.ZH_CN, "铍"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1560))
                .ore()
                .color(0x73d73d).secondaryColor(0x184537).iconSet(METALLIC)
                .appendFlags(STD_METAL)
                .hazard(HazardProperty.HazardTrigger.SKIN_CONTACT, GTMedicalConditions.BERYLLIOSIS, false)
                .element(GTElements.Be)
                .register();

        Bismuth = REGISTRATE.material("bismuth")
                .localization(text -> text.source("Bismuth")
                        .translation(MinecraftLocale.ZH_CN, "铋"))
                .ingot(1)
                .liquid(new FluidBuilder().temperature(545))
                .color(0x5fdddd).secondaryColor(0x517385).iconSet(METALLIC)
                .element(GTElements.Bi)
                .register();

        Bohrium = REGISTRATE.material("bohrium")
                .localization(text -> text.source("Bohrium")
                        .translation(MinecraftLocale.ZH_CN, "𬭛"))
                .color(0xde67ff).secondaryColor(0xDC57FF).iconSet(RADIOACTIVE)
                .element(GTElements.Bh)
                .register();

        Boron = REGISTRATE.material("boron")
                .localization(text -> text.source("Boron")
                        .translation(MinecraftLocale.ZH_CN, "硼"))
                .dust()
                .color(0xbffdbf).secondaryColor(0x6d7058)
                .element(GTElements.B)
                .register();

        Bromine = REGISTRATE.material("bromine")
                .localization(text -> text.source("Bromine")
                        .translation(MinecraftLocale.ZH_CN, "溴"))
                .liquid(new FluidBuilder().attribute(FluidAttributes.ACID))
                .color(0x912200).secondaryColor(0x080101).iconSet(SHINY)
                .element(GTElements.Br)
                .register();

        Caesium = REGISTRATE.material("caesium")
                .localization(text -> text.source("Caesium")
                        .translation(MinecraftLocale.ZH_CN, "铯"))
                .dust()
                .color(0xd1821c).secondaryColor(0x231f14).iconSet(SHINY)
                .element(GTElements.Cs)
                .register();

        Calcium = REGISTRATE.material("calcium")
                .localization(text -> text.source("Calcium")
                        .translation(MinecraftLocale.ZH_CN, "钙"))
                .dust()
                .color(0xFFF5DE).secondaryColor(0xa4a4a4).iconSet(METALLIC)
                .element(GTElements.Ca)
                .register();

        Californium = REGISTRATE.material("californium")
                .localization(text -> text.source("Californium")
                        .translation(MinecraftLocale.ZH_CN, "锎"))
                .color(0xA85A12).iconSet(RADIOACTIVE)
                .element(GTElements.Cf)
                .register();

        Carbon = REGISTRATE.material("carbon")
                .localization(text -> text.source("Carbon")
                        .translation(MinecraftLocale.ZH_CN, "碳"))
                .dust()
                .liquid(new FluidBuilder().temperature(4600))
                .color(0x333030).secondaryColor(0x221c1c)
                .element(GTElements.C)
                .register();

        Cadmium = REGISTRATE.material("cadmium")
                .localization(text -> text.source("Cadmium")
                        .translation(MinecraftLocale.ZH_CN, "镉"))
                .dust()
                .color(0x636377).secondaryColor(0x431a34).iconSet(SHINY)
                .element(GTElements.Cd)
                .hazard(HazardProperty.HazardTrigger.ANY, GTMedicalConditions.POISON)
                .register();

        Cerium = REGISTRATE.material("cerium")
                .localization(text -> text.source("Cerium")
                        .translation(MinecraftLocale.ZH_CN, "铈"))
                .dust()
                .liquid(new FluidBuilder().temperature(1068))
                .color(0x87917D).secondaryColor(0x5e6458).iconSet(METALLIC)
                .element(GTElements.Ce)
                .register();

        Chlorine = REGISTRATE.material("chlorine")
                .localization(text -> text.source("Chlorine")
                        .translation(MinecraftLocale.ZH_CN, "氯"))
                .gas(new FluidBuilder().state(FluidState.GAS).customStill())
                .element(GTElements.Cl)
                // TODO hazard
                .register();

        Chromium = REGISTRATE.material("chromium")
                .localization(text -> text.source("Chromium")
                        .translation(MinecraftLocale.ZH_CN, "铬"))
                .ingot(3)
                .liquid(new FluidBuilder().temperature(2180))
                .color(0xf3e0ea).secondaryColor(0x441f2e).iconSet(SHINY)
                .appendFlags(EXT_METAL, GENERATE_ROTOR)
                .element(GTElements.Cr)
                .rotorStats(130, 155, 3.0f, 512)
                .fluidPipeProperties(2180, 35, true, true, false, false)
                .blast(1700, GasTier.LOW)
                .hazard(HazardProperty.HazardTrigger.SKIN_CONTACT, GTMedicalConditions.CARCINOGEN)
                .register();

        Cobalt = REGISTRATE.material("cobalt")
                .localization(text -> text.source("Cobalt")
                        .translation(MinecraftLocale.ZH_CN, "钴"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1768))
                .ore() // leave for TiCon ore processing
                .color(0x5050FA).secondaryColor(0x2d2d7a).iconSet(METALLIC)
                .appendFlags(EXT_METAL, GENERATE_FINE_WIRE)
                .element(GTElements.Co)
                .cableProperties(V[LV], 2, 2)
                .itemPipeProperties(2560, 2.0f)
                .register();

        Copernicium = REGISTRATE.material("copernicium")
                .localization(text -> text.source("Copernicium")
                        .translation(MinecraftLocale.ZH_CN, "鿔"))
                .color(0x565c5d).secondaryColor(0xffd34b).iconSet(RADIOACTIVE)
                .element(GTElements.Cn)
                // .radioactiveHazard(1)
                .register();

        Copper = REGISTRATE.material("copper")
                .localization(text -> text.source("Copper")
                        .translation(MinecraftLocale.ZH_CN, "铜"))
                .ingot(1)
                .liquid(new FluidBuilder().temperature(1358))
                .ore()
                .color(0xe77c56).secondaryColor(0xe4673e).iconSet(BRIGHT)
                .appendFlags(EXT_METAL, MORTAR_GRINDABLE, GENERATE_SPRING, GENERATE_SPRING_SMALL, GENERATE_RING,
                        GENERATE_FINE_WIRE, GENERATE_ROTOR)
                .element(GTElements.Cu)
                .cableProperties(V[MV], 1, 2)
                .fluidPipeProperties(1696, 6, true)
                .register();

        Curium = REGISTRATE.material("curium")
                .localization(text -> text.source("Curium")
                        .translation(MinecraftLocale.ZH_CN, "锔"))
                .color(0x7B544E).iconSet(RADIOACTIVE)
                .element(GTElements.Cm)
                // .radioactiveHazard(1)
                .register();

        Darmstadtium = REGISTRATE.material("darmstadtium")
                .localization(text -> text.source("Darmstadtium")
                        .translation(MinecraftLocale.ZH_CN, "𫟼"))
                .ingot().fluid()
                .color(0x578062).iconSet(RADIOACTIVE)
                .appendFlags(EXT2_METAL, GENERATE_ROTOR, GENERATE_DENSE, GENERATE_SMALL_GEAR)
                .element(GTElements.Ds)
                .register();

        Deuterium = REGISTRATE.material("deuterium")
                .localization(text -> text.source("Deuterium")
                        .translation(MinecraftLocale.ZH_CN, "氘"))
                .gas(new FluidBuilder().state(FluidState.GAS).customStill())
                .element(GTElements.D)
                .register();

        Dubnium = REGISTRATE.material("dubnium")
                .localization(text -> text.source("Dubnium")
                        .translation(MinecraftLocale.ZH_CN, "𬭊"))
                .color(0xc7ddde).secondaryColor(0x00f3ff).iconSet(RADIOACTIVE)
                .element(GTElements.Db)
                .register();

        Dysprosium = REGISTRATE.material("dysprosium")
                .localization(text -> text.source("Dysprosium")
                        .translation(MinecraftLocale.ZH_CN, "镝"))
                .color(0x6a664b).secondaryColor(0x423307)
                .iconSet(METALLIC)
                .element(GTElements.Dy)
                .register();

        Einsteinium = REGISTRATE.material("einsteinium")
                .localization(text -> text.source("Einsteinium")
                        .translation(MinecraftLocale.ZH_CN, "锿"))
                .color(0xCE9F00).iconSet(RADIOACTIVE)
                .element(GTElements.Es)
                .register();

        Erbium = REGISTRATE.material("erbium")
                .localization(text -> text.source("Erbium")
                        .translation(MinecraftLocale.ZH_CN, "铒"))
                .color(0xeccbdb).secondaryColor(0x5d625a)
                .iconSet(METALLIC)
                .element(GTElements.Er)
                .register();

        Europium = REGISTRATE.material("europium")
                .localization(text -> text.source("Europium")
                        .translation(MinecraftLocale.ZH_CN, "铕"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1099))
                .color(0x20FFFF).secondaryColor(0x429393).iconSet(METALLIC)
                .appendFlags(STD_METAL, GENERATE_LONG_ROD, GENERATE_FINE_WIRE, GENERATE_SPRING, GENERATE_SPRING_SMALL,
                        GENERATE_FOIL, GENERATE_FRAME)
                .element(GTElements.Eu)
                .cableProperties(V[UHV], 2, 32)
                .fluidPipeProperties(7750, 300, true)
                .blast(b -> b.temp(6000, GasTier.MID)
                        .blastStats(VA[IV], 180)
                        .vacuumStats(VA[HV]))
                .register();

        Fermium = REGISTRATE.material("fermium")
                .localization(text -> text.source("Fermium")
                        .translation(MinecraftLocale.ZH_CN, "镄"))
                .color(0xc99fe7).secondaryColor(0x890085).iconSet(METALLIC)
                .element(GTElements.Fm)
                // .radioactiveHazard(1)
                .register();

        Flerovium = REGISTRATE.material("flerovium")
                .localization(text -> text.source("Flerovium")
                        .translation(MinecraftLocale.ZH_CN, "𫓧"))
                .color(0x2a384e).secondaryColor(0xd2ff00)
                .iconSet(RADIOACTIVE)
                .element(GTElements.Fl)
                .register();

        Fluorine = REGISTRATE.material("fluorine")
                .localization(text -> text.source("Fluorine")
                        .translation(MinecraftLocale.ZH_CN, "氟"))
                .gas(new FluidBuilder().state(FluidState.GAS).customStill())
                .element(GTElements.F)
                .hazard(HazardProperty.HazardTrigger.SKIN_CONTACT, GTMedicalConditions.CHEMICAL_BURNS, false)
                .register();

        Francium = REGISTRATE.material("francium")
                .localization(text -> text.source("Francium")
                        .translation(MinecraftLocale.ZH_CN, "钫"))
                .color(0xAAAAAA).secondaryColor(0x0000ff).iconSet(RADIOACTIVE)
                .element(GTElements.Fr)
                .register();

        Gadolinium = REGISTRATE.material("gadolinium")
                .localization(text -> text.source("Gadolinium")
                        .translation(MinecraftLocale.ZH_CN, "钆"))
                .color(0x828a7a).secondaryColor(0x363420).iconSet(METALLIC)
                .element(GTElements.Gd)
                .register();

        Gallium = REGISTRATE.material("gallium")
                .localization(text -> text.source("Gallium")
                        .translation(MinecraftLocale.ZH_CN, "镓"))
                .ingot()
                .liquid(new FluidBuilder().temperature(303))
                .color(0x7a84ca).secondaryColor(0x13132e).iconSet(SHINY)
                .appendFlags(STD_METAL, GENERATE_FOIL)
                .element(GTElements.Ga)
                .register();

        Germanium = REGISTRATE.material("germanium")
                .localization(text -> text.source("Germanium")
                        .translation(MinecraftLocale.ZH_CN, "锗"))
                .color(0x4a4a4a).secondaryColor(0x2d2612).iconSet(SHINY)
                .element(GTElements.Ge)
                .register();

        Gold = REGISTRATE.material("gold")
                .localization(text -> text.source("Gold")
                        .translation(MinecraftLocale.ZH_CN, "金"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1337))
                .ore()
                .color(0xfdf55f).secondaryColor(0xf25833).iconSet(SHINY)
                .appendFlags(EXT2_METAL, GENERATE_RING, MORTAR_GRINDABLE, EXCLUDE_BLOCK_CRAFTING_BY_HAND_RECIPES,
                        GENERATE_SPRING, GENERATE_SPRING_SMALL, GENERATE_FINE_WIRE, GENERATE_FOIL)
                .element(GTElements.Au)
                .cableProperties(V[HV], 3, 2)
                .fluidPipeProperties(1671, 25, true, true, false, false)
                .register();

        Hafnium = REGISTRATE.material("hafnium")
                .localization(text -> text.source("Hafnium")
                        .translation(MinecraftLocale.ZH_CN, "铪"))
                .color(0x99999A).secondaryColor(0x2b4a3a).iconSet(SHINY)
                .element(GTElements.Hf)
                .register();

        Hassium = REGISTRATE.material("hassium")
                .localization(text -> text.source("Hassium")
                        .translation(MinecraftLocale.ZH_CN, "𬭶"))
                .color(0x738786).secondaryColor(0x62ffd5)
                .iconSet(RADIOACTIVE)
                .element(GTElements.Hs)
                .register();

        Holmium = REGISTRATE.material("holmium")
                .localization(text -> text.source("Holmium")
                        .translation(MinecraftLocale.ZH_CN, "钬"))
                .color(0xf6fc9c).secondaryColor(0xa3a3a3)
                .iconSet(METALLIC)
                .element(GTElements.Ho)
                .register();

        Hydrogen = REGISTRATE.material("hydrogen")
                .localization(text -> text.source("Hydrogen")
                        .translation(MinecraftLocale.ZH_CN, "氢"))
                .gas()
                .color(0x0000B5)
                .element(GTElements.H)
                .register();

        Helium = REGISTRATE.material("helium")
                .localization(text -> text.source("Helium")
                        .translation(MinecraftLocale.ZH_CN, "氦"))
                .gas(new FluidBuilder().state(FluidState.GAS).customStill())
                .plasma()
                .liquid(new FluidBuilder()
                        .temperature(4)
                        .color(0xFCFF90)
                        .name("liquid_helium")
                        .translation("gtpm.fluid.liquid_generic"))
                .element(GTElements.He)
                .register();
        Helium.getProperty(PropertyKey.FLUID).setPrimaryKey(FluidStorageKeys.GAS);

        Helium3 = REGISTRATE.material("helium_3")
                .localization(text -> text.source("Helium 3")
                        .translation(MinecraftLocale.ZH_CN, "氦-3"))
                .gas(new FluidBuilder()
                        .customStill()
                        .translation("gtpm.fluid.generic"))
                .element(GTElements.He3)
                .register();

        Indium = REGISTRATE.material("indium")
                .localization(text -> text.source("Indium")
                        .translation(MinecraftLocale.ZH_CN, "铟"))
                .ingot()
                .liquid(new FluidBuilder().temperature(430))
                .color(0x5c3588).secondaryColor(0x2b0b4a).iconSet(SHINY)
                .element(GTElements.In)
                .register();

        Iodine = REGISTRATE.material("iodine")
                .localization(text -> text.source("Iodine")
                        .translation(MinecraftLocale.ZH_CN, "碘"))
                .dust()
                .color(0x3e4467).secondaryColor(0x021e40).iconSet(SHINY)
                .element(GTElements.I)
                .register();

        Iridium = REGISTRATE.material("iridium")
                .localization(text -> text.source("Iridium")
                        .translation(MinecraftLocale.ZH_CN, "铱"))
                .ingot(3)
                .liquid(new FluidBuilder().temperature(2719))
                .color(0x99fede).secondaryColor(0x6cd1cf).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_FINE_WIRE, GENERATE_GEAR, GENERATE_FRAME)
                .element(GTElements.Ir)
                .rotorStats(130, 115, 3.0f, 2560)
                .fluidPipeProperties(3398, 250, true, false, true, false)
                .blast(b -> b.temp(4500, GasTier.HIGH)
                        .blastStats(VA[IV], 1100)
                        .vacuumStats(VA[EV], 250))
                .register();

        Iron = REGISTRATE.material("iron")
                .localization(text -> text.source("Iron")
                        .translation(MinecraftLocale.ZH_CN, "铁"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1811))
                .plasma()
                .ore()
                .color(0xeeeeee).secondaryColor(0x979797).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, MORTAR_GRINDABLE, GENERATE_ROTOR, GENERATE_SMALL_GEAR, GENERATE_GEAR,
                        GENERATE_SPRING_SMALL, GENERATE_SPRING, GENERATE_ROUND, EXCLUDE_BLOCK_CRAFTING_BY_HAND_RECIPES,
                        BLAST_FURNACE_CALCITE_TRIPLE)
                .element(GTElements.Fe)
                .toolStats(ToolProperty.Builder.of(2.0F, 2.0F, 256, 2)
                        .enchantability(14).addTypes(GTToolType.MORTAR).build())
                .rotorStats(115, 115, 2.5f, 256)
                .cableProperties(V[MV], 2, 3)
                .register();

        Krypton = REGISTRATE.material("krypton")
                .localization(text -> text.source("Krypton")
                        .translation(MinecraftLocale.ZH_CN, "氪"))
                .gas(new FluidBuilder()
                        .customStill()
                        .translation("gtpm.fluid.generic"))
                .color(0x80FF80)
                .element(GTElements.Kr)
                .register();

        Lanthanum = REGISTRATE.material("lanthanum")
                .localization(text -> text.source("Lanthanum")
                        .translation(MinecraftLocale.ZH_CN, "镧"))
                .dust()
                .liquid(new FluidBuilder().temperature(1193))
                .color(0xd17d50).secondaryColor(0x4a3560).iconSet(METALLIC)
                .element(GTElements.La)
                .register();

        Lawrencium = REGISTRATE.material("lawrencium")
                .localization(text -> text.source("Lawrencium")
                        .translation(MinecraftLocale.ZH_CN, "铹"))
                .color(0x5D7575)
                .iconSet(RADIOACTIVE)
                .element(GTElements.Lr)
                .register();

        Lead = REGISTRATE.material("lead")
                .localization(text -> text.source("Lead")
                        .translation(MinecraftLocale.ZH_CN, "铅"))
                .ingot(1)
                .liquid(new FluidBuilder().temperature(600))
                .ore()
                .color(0x7e6f82).secondaryColor(0x290633)
                .appendFlags(EXT2_METAL, MORTAR_GRINDABLE, GENERATE_ROTOR, GENERATE_SPRING, GENERATE_SPRING_SMALL,
                        GENERATE_FINE_WIRE)
                .element(GTElements.Pb)
                .cableProperties(V[ULV], 2, 2)
                .fluidPipeProperties(1200, 32, true)
                .hazard(HazardProperty.HazardTrigger.INHALATION, GTMedicalConditions.WEAK_POISON)
                .register();

        Lithium = REGISTRATE.material("lithium")
                .localization(text -> text.source("Lithium")
                        .translation(MinecraftLocale.ZH_CN, "锂"))
                .dust()
                .liquid(new FluidBuilder().temperature(454))
                .ore()
                .color(0xd7e7ee).secondaryColor(0xBDC7DB)
                .element(GTElements.Li)
                .register();

        Livermorium = REGISTRATE.material("livermorium")
                .localization(text -> text.source("Livermorium")
                        .translation(MinecraftLocale.ZH_CN, "𫟷"))
                .color(0x939393).secondaryColor(0xff5e5e).iconSet(RADIOACTIVE)
                .element(GTElements.Lv)
                .register();

        Lutetium = REGISTRATE.material("lutetium")
                .localization(text -> text.source("Lutetium")
                        .translation(MinecraftLocale.ZH_CN, "镥"))
                .dust()
                .liquid(new FluidBuilder().temperature(1925))
                .color(0x00ccff).secondaryColor(0x4c687a).iconSet(METALLIC)
                .element(GTElements.Lu)
                .register();

        Magnesium = REGISTRATE.material("magnesium")
                .localization(text -> text.source("Magnesium")
                        .translation(MinecraftLocale.ZH_CN, "镁"))
                .dust()
                .liquid(new FluidBuilder().temperature(923))
                .color(0xd6e3ff).secondaryColor(0x594d19).iconSet(FINE)
                .element(GTElements.Mg)
                .register();

        Mendelevium = REGISTRATE.material("mendelevium")
                .localization(text -> text.source("Mendelevium")
                        .translation(MinecraftLocale.ZH_CN, "钔"))
                .color(0x1D4ACF).iconSet(RADIOACTIVE)
                .element(GTElements.Md)
                .register();

        Manganese = REGISTRATE.material("manganese")
                .localization(text -> text.source("Manganese")
                        .translation(MinecraftLocale.ZH_CN, "锰"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1519))
                .color(0x88a669).secondaryColor(0xCDE1B9)
                .appendFlags(STD_METAL, GENERATE_FOIL, GENERATE_BOLT_SCREW)
                .element(GTElements.Mn)
                .rotorStats(100, 115, 2.0f, 512)
                .register();

        Meitnerium = REGISTRATE.material("meitnerium")
                .localization(text -> text.source("Meitnerium")
                        .translation(MinecraftLocale.ZH_CN, "鿏"))
                .color(0x4f3c82).secondaryColor(0x6e90ff).iconSet(RADIOACTIVE)
                .element(GTElements.Mt)
                .register();

        Mercury = REGISTRATE.material("mercury")
                .localization(text -> text.source("Mercury")
                        .translation(MinecraftLocale.ZH_CN, "汞"))
                .fluid()
                .color(0xE6DCDC).iconSet(DULL)
                .element(GTElements.Hg)
                .hazard(HazardProperty.HazardTrigger.ANY, GTMedicalConditions.WEAK_POISON)
                .register();

        Molybdenum = REGISTRATE.material("molybdenum")
                .localization(text -> text.source("Molybdenum")
                        .translation(MinecraftLocale.ZH_CN, "钼"))
                .ingot()
                .liquid(new FluidBuilder().temperature(2896))
                .ore()
                .color(0xc1c1ce).secondaryColor(0x404068).iconSet(SHINY)
                .element(GTElements.Mo)
                .flags(GENERATE_FOIL, GENERATE_BOLT_SCREW)
                .rotorStats(100, 115, 2.0f, 512)
                .register();

        Moscovium = REGISTRATE.material("moscovium")
                .localization(text -> text.source("Moscovium")
                        .translation(MinecraftLocale.ZH_CN, "镆"))
                .color(0x2a1b40).secondaryColor(0xbd91ff).iconSet(RADIOACTIVE)
                .element(GTElements.Mc)
                .register();

        Neodymium = REGISTRATE.material("neodymium")
                .localization(text -> text.source("Neodymium")
                        .translation(MinecraftLocale.ZH_CN, "钕"))
                .ingot().fluid().ore()
                .color(0x6c5863).secondaryColor(0x2c1919).iconSet(METALLIC)
                .appendFlags(STD_METAL, GENERATE_ROD, GENERATE_BOLT_SCREW)
                .element(GTElements.Nd)
                .rotorStats(100, 115, 2.0f, 512)
                .blast(1297, GasTier.MID)
                .register();

        Neon = REGISTRATE.material("neon")
                .localization(text -> text.source("Neon")
                        .translation(MinecraftLocale.ZH_CN, "氖"))
                .gas()
                .color(0xFAB4B4)
                .element(GTElements.Ne)
                .register();

        Neptunium = REGISTRATE.material("neptunium")
                .localization(text -> text.source("Neptunium")
                        .translation(MinecraftLocale.ZH_CN, "镎"))
                .color(0x284D7B).iconSet(RADIOACTIVE)
                .element(GTElements.Np)
                // .radioactiveHazard(1)
                .register();

        Nickel = REGISTRATE.material("nickel")
                .localization(text -> text.source("Nickel")
                        .translation(MinecraftLocale.ZH_CN, "镍"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1728))
                .plasma()
                .ore()
                .color(0xccdff5).secondaryColor(0x59563a).iconSet(METALLIC)
                .appendFlags(STD_METAL, MORTAR_GRINDABLE)
                .element(GTElements.Ni)
                .cableProperties(V[LV], 3, 3)
                .itemPipeProperties(2048, 1.0f)
                .register();

        Nihonium = REGISTRATE.material("nihonium")
                .localization(text -> text.source("Nihonium")
                        .translation(MinecraftLocale.ZH_CN, "鿭"))
                .color(0x323957).secondaryColor(0xbfabff).iconSet(RADIOACTIVE)
                .element(GTElements.Nh)
                .register();

        Niobium = REGISTRATE.material("niobium")
                .localization(text -> text.source("Niobium")
                        .translation(MinecraftLocale.ZH_CN, "铌"))
                .ingot().fluid()
                .color(0xb494b4).secondaryColor(0x4b3f4d).iconSet(BRIGHT)
                .element(GTElements.Nb)
                .blast(b -> b.temp(2750, GasTier.MID)
                        .blastStats(VA[HV], 900))
                .register();

        Nitrogen = REGISTRATE.material("nitrogen")
                .localization(text -> text.source("Nitrogen")
                        .translation(MinecraftLocale.ZH_CN, "氮"))
                .gas().plasma()
                .color(0x00BFC1)
                .element(GTElements.N)
                .register();

        Nobelium = REGISTRATE.material("nobelium")
                .localization(text -> text.source("Nobelium")
                        .translation(MinecraftLocale.ZH_CN, "锘"))
                .color(0x3e4758).secondaryColor(0x43deff)
                .iconSet(RADIOACTIVE)
                .element(GTElements.No)
                .register();

        Oganesson = REGISTRATE.material("oganesson")
                .localization(text -> text.source("Oganesson")
                        .translation(MinecraftLocale.ZH_CN, "鿫"))
                .color(0x443936).secondaryColor(0xff1dbd).iconSet(RADIOACTIVE)
                .element(GTElements.Og)
                .register();

        Osmium = REGISTRATE.material("osmium")
                .localization(text -> text.source("Osmium")
                        .translation(MinecraftLocale.ZH_CN, "锇"))
                .ingot(4)
                .liquid(new FluidBuilder().temperature(3306))
                .color(0x54afff).secondaryColor(0x6e6eff).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_FOIL)
                .element(GTElements.Os)
                .rotorStats(160, 185, 4.0f, 1280)
                .cableProperties(V[LuV], 4, 2)
                .itemPipeProperties(256, 8.0f)
                .blast(b -> b.temp(4500, GasTier.HIGH)
                        .blastStats(VA[LuV], 1000)
                        .vacuumStats(VA[EV], 300))
                .register();

        Oxygen = REGISTRATE.material("oxygen")
                .localization(text -> text.source("Oxygen")
                        .translation(MinecraftLocale.ZH_CN, "氧"))
                .gas()
                .liquid(new FluidBuilder()
                        .temperature(85)
                        .color(0x6688DD)
                        .name("liquid_oxygen")
                        .translation("gtpm.fluid.liquid_generic"))
                .plasma()
                .color(0x4CC3FF)
                .element(GTElements.O)
                .register();
        Oxygen.getProperty(PropertyKey.FLUID).setPrimaryKey(FluidStorageKeys.GAS);

        Palladium = REGISTRATE.material("palladium")
                .localization(text -> text.source("Palladium")
                        .translation(MinecraftLocale.ZH_CN, "钯"))
                .ingot().fluid().ore()
                .color(0xbd92b5).secondaryColor(0x535b14).iconSet(SHINY)
                .appendFlags(EXT_METAL, GENERATE_FOIL, GENERATE_FINE_WIRE)
                .element(GTElements.Pd)
                .blast(b -> b.temp(1828, GasTier.LOW)
                        .blastStats(VA[HV], 900)
                        .vacuumStats(VA[HV], 150))
                .register();

        Phosphorus = REGISTRATE.material("phosphorus")
                .localization(text -> text.source("Phosphorus")
                        .translation(MinecraftLocale.ZH_CN, "磷"))
                .dust()
                .color(0x77332c).secondaryColor(0x220202)
                .element(GTElements.P)
                .register();

        Polonium = REGISTRATE.material("polonium")
                .localization(text -> text.source("Polonium")
                        .translation(MinecraftLocale.ZH_CN, "钋"))
                .color(0x163b27).secondaryColor(0x00ff78)
                .iconSet(RADIOACTIVE)
                .element(GTElements.Po)
                // .radioactiveHazard(1)
                .register();

        Platinum = REGISTRATE.material("platinum")
                .localization(text -> text.source("Platinum")
                        .translation(MinecraftLocale.ZH_CN, "铂"))
                .ingot()
                .liquid(new FluidBuilder().temperature(2041))
                .ore()
                .color(0xfff4ba).secondaryColor(0x8d8d71).iconSet(SHINY)
                .appendFlags(EXT2_METAL, GENERATE_FOIL, GENERATE_FINE_WIRE, GENERATE_RING, GENERATE_SPRING_SMALL,
                        GENERATE_SPRING)
                .element(GTElements.Pt)
                .cableProperties(V[IV], 2, 1)
                .itemPipeProperties(512, 4.0f)
                .register();

        Plutonium239 = REGISTRATE.material("plutonium_239")
                .localization(text -> text.source("Plutonium 239")
                        .translation(MinecraftLocale.ZH_CN, "钚-239"))
                .ingot(3)
                .liquid(new FluidBuilder().temperature(913))
                .ore(true)
                .color(0xba2727).secondaryColor(0x222730).iconSet(RADIOACTIVE)
                .element(GTElements.Pu239)
                .radioactiveHazard(1.5f)
                .register();

        Plutonium241 = REGISTRATE.material("plutonium_241")
                .localization(text -> text.source("Plutonium 241")
                        .translation(MinecraftLocale.ZH_CN, "钚-241"))
                .ingot(3)
                .liquid(new FluidBuilder().temperature(913))
                .color(0xff4c4c).secondaryColor(0x222730).iconSet(RADIOACTIVE)
                .appendFlags(EXT_METAL)
                .element(GTElements.Pu241)
                .radioactiveHazard(1.5f)
                .register();

        Potassium = REGISTRATE.material("potassium")
                .localization(text -> text.source("Potassium")
                        .translation(MinecraftLocale.ZH_CN, "钾"))
                .dust(1)
                .liquid(new FluidBuilder().temperature(337))
                .color(0xd2e1f2).secondaryColor(0x6189b8).iconSet(METALLIC)
                .element(GTElements.K)
                .register();

        Praseodymium = REGISTRATE.material("praseodymium")
                .localization(text -> text.source("Praseodymium")
                        .translation(MinecraftLocale.ZH_CN, "镨"))
                .color(0x718060).secondaryColor(0x3f3447).iconSet(METALLIC)
                .element(GTElements.Pr)
                .register();

        Promethium = REGISTRATE.material("promethium")
                .localization(text -> text.source("Promethium")
                        .translation(MinecraftLocale.ZH_CN, "钷"))
                .color(0x814947).secondaryColor(0xd0ff71)
                .iconSet(RADIOACTIVE)
                .element(GTElements.Pm)
                // .radioactiveHazard(1)
                .register();

        Protactinium = REGISTRATE.material("protactinium")
                .localization(text -> text.source("Protactinium")
                        .translation(MinecraftLocale.ZH_CN, "镤"))
                .color(0xA78B6D).iconSet(RADIOACTIVE)
                .element(GTElements.Pa)
                // .radioactiveHazard(1)
                .register();

        Radon = REGISTRATE.material("radon")
                .localization(text -> text.source("Radon")
                        .translation(MinecraftLocale.ZH_CN, "氡"))
                .gas()
                .color(0xFF39FF)
                .element(GTElements.Rn)
                .radioactiveHazard(1)
                .register();

        Radium = REGISTRATE.material("radium")
                .localization(text -> text.source("Radium")
                        .translation(MinecraftLocale.ZH_CN, "镭"))
                .color(0x838361).secondaryColor(0x89ff21).iconSet(RADIOACTIVE)
                .element(GTElements.Ra)
                // .radioactiveHazard(1)
                .register();

        Rhenium = REGISTRATE.material("rhenium")
                .localization(text -> text.source("Rhenium")
                        .translation(MinecraftLocale.ZH_CN, "铼"))
                .color(0xcbcfd7).secondaryColor(0x37393d).iconSet(SHINY)
                .element(GTElements.Re)
                .register();

        Rhodium = REGISTRATE.material("rhodium")
                .localization(text -> text.source("Rhodium")
                        .translation(MinecraftLocale.ZH_CN, "铑"))
                .ingot().fluid()
                .color(0xfd46b1).secondaryColor(0xDC0C58).iconSet(BRIGHT)
                .appendFlags(EXT2_METAL, GENERATE_GEAR, GENERATE_FINE_WIRE)
                .element(GTElements.Rh)
                .blast(b -> b.temp(2237, GasTier.MID)
                        .blastStats(VA[EV], 1200)
                        .vacuumStats(VA[HV]))
                .register();

        Roentgenium = REGISTRATE.material("roentgenium")
                .localization(text -> text.source("Roentgenium")
                        .translation(MinecraftLocale.ZH_CN, "𬬭"))
                .color(0x388c48).secondaryColor(0x198a92).iconSet(RADIOACTIVE)
                .element(GTElements.Rg)
                .register();

        Rubidium = REGISTRATE.material("rubidium")
                .localization(text -> text.source("Rubidium")
                        .translation(MinecraftLocale.ZH_CN, "铷"))
                .color(0xde0f0f).secondaryColor(0x3a1f1f).iconSet(SHINY)
                .element(GTElements.Rb)
                .register();

        Ruthenium = REGISTRATE.material("ruthenium")
                .localization(text -> text.source("Ruthenium")
                        .translation(MinecraftLocale.ZH_CN, "钌"))
                .ingot().fluid()
                .color(0xa2cde0).secondaryColor(0x3c7285).iconSet(SHINY)
                .flags(GENERATE_FOIL, GENERATE_GEAR)
                .element(GTElements.Ru)
                .blast(b -> b.temp(2607, GasTier.MID)
                        .blastStats(VA[EV], 900)
                        .vacuumStats(VA[HV], 200))
                .register();

        Rutherfordium = REGISTRATE.material("rutherfordium")
                .localization(text -> text.source("Rutherfordium")
                        .translation(MinecraftLocale.ZH_CN, "𬬻"))
                .color(0x6b6157).secondaryColor(0xFFF6A1).iconSet(RADIOACTIVE)
                .element(GTElements.Rf)
                .register();

        Samarium = REGISTRATE.material("samarium")
                .localization(text -> text.source("Samarium")
                        .translation(MinecraftLocale.ZH_CN, "钐"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1345))
                .color(0xc2c289).secondaryColor(0x235254).iconSet(METALLIC)
                .flags(GENERATE_LONG_ROD)
                .element(GTElements.Sm)
                .blast(b -> b.temp(5400, GasTier.HIGH)
                        .blastStats(VA[EV], 1500)
                        .vacuumStats(VA[HV], 200))
                .register();

        Scandium = REGISTRATE.material("scandium")
                .localization(text -> text.source("Scandium")
                        .translation(MinecraftLocale.ZH_CN, "钪"))
                .color(0xb1b2ac).secondaryColor(0x1c3433)
                .iconSet(METALLIC)
                .element(GTElements.Sc)
                .register();

        Seaborgium = REGISTRATE.material("seaborgium")
                .localization(text -> text.source("Seaborgium")
                        .translation(MinecraftLocale.ZH_CN, "𬭳"))
                .color(0x19C5FF).secondaryColor(0xff19b2).iconSet(RADIOACTIVE)
                .element(GTElements.Sg)
                .register();

        Selenium = REGISTRATE.material("selenium")
                .localization(text -> text.source("Selenium")
                        .translation(MinecraftLocale.ZH_CN, "硒"))
                .color(0xffdf77).secondaryColor(0x055d28).iconSet(SHINY)
                .element(GTElements.Se)
                .register();

        Silicon = REGISTRATE.material("silicon")
                .localization(text -> text.source("Silicon")
                        .translation(MinecraftLocale.ZH_CN, "硅"))
                .ingot().fluid()
                .color(0x707078).secondaryColor(0x10293b).iconSet(METALLIC)
                .flags(GENERATE_FOIL)
                .element(GTElements.Si)
                .blast(2273) // no gas tier for silicon
                .register();

        Silver = REGISTRATE.material("silver")
                .localization(text -> text.source("Silver")
                        .translation(MinecraftLocale.ZH_CN, "银"))
                .ingot()
                .liquid(new FluidBuilder().temperature(1235))
                .ore()
                .color(0xDCDCFF).secondaryColor(0x5a4705).iconSet(SHINY)
                .appendFlags(EXT2_METAL, MORTAR_GRINDABLE, GENERATE_FINE_WIRE, GENERATE_RING)
                .element(GTElements.Ag)
                .cableProperties(V[HV], 1, 1)
                .register();

        Sodium = REGISTRATE.material("sodium")
                .localization(text -> text.source("Sodium")
                        .translation(MinecraftLocale.ZH_CN, "钠"))
                .dust()
                .color(0x7c80ff).secondaryColor(0x2b30a3).iconSet(METALLIC)
                .element(GTElements.Na)
                .register();

        Strontium = REGISTRATE.material("strontium")
                .localization(text -> text.source("Strontium")
                        .translation(MinecraftLocale.ZH_CN, "锶"))
                .color(0x7a7953).secondaryColor(0x4c0b06).iconSet(METALLIC)
                .element(GTElements.Sr)
                .register();

        Sulfur = REGISTRATE.material("sulfur")
                .localization(text -> text.source("Sulfur")
                        .translation(MinecraftLocale.ZH_CN, "硫"))
                .dust().ore()
                .color(0xfdff31).secondaryColor(0xffb400)
                .flags(FLAMMABLE)
                .element(GTElements.S)
                .register();

        Tantalum = REGISTRATE.material("tantalum")
                .localization(text -> text.source("Tantalum")
                        .translation(MinecraftLocale.ZH_CN, "钽"))
                .ingot()
                .liquid(new FluidBuilder().temperature(3290))
                .color(0xa8a7c6).secondaryColor(0x1f2b20).iconSet(METALLIC)
                .appendFlags(STD_METAL, GENERATE_FOIL, GENERATE_FINE_WIRE)
                .element(GTElements.Ta)
                .register();

        Technetium = REGISTRATE.material("technetium")
                .localization(text -> text.source("Technetium")
                        .translation(MinecraftLocale.ZH_CN, "锝"))
                .color(0x7430e1).secondaryColor(0x7430e1).iconSet(RADIOACTIVE)
                .element(GTElements.Tc)
                // .radioactiveHazard(1)
                .register();

        Tellurium = REGISTRATE.material("tellurium")
                .localization(text -> text.source("Tellurium")
                        .translation(MinecraftLocale.ZH_CN, "碲"))
                .color(0x8fea66).secondaryColor(0x00bfff)
                .iconSet(RADIOACTIVE)
                .element(GTElements.Te)
                .register();

        Tennessine = REGISTRATE.material("tennessine")
                .localization(text -> text.source("Tennessine")
                        .translation(MinecraftLocale.ZH_CN, "鿬"))
                .color(0x785cc4).secondaryColor(0x7959d4).iconSet(RADIOACTIVE)
                .element(GTElements.Ts)
                .register();

        Terbium = REGISTRATE.material("terbium")
                .localization(text -> text.source("Terbium")
                        .translation(MinecraftLocale.ZH_CN, "铽"))
                .color(0xcedab4).secondaryColor(0x263640)
                .iconSet(METALLIC)
                .element(GTElements.Tb)
                .register();

        Thorium = REGISTRATE.material("thorium")
                .localization(text -> text.source("Thorium")
                        .translation(MinecraftLocale.ZH_CN, "钍"))
                .ingot()
                .liquid(new FluidBuilder().temperature(2023))
                .ore()
                .color(0x25411b).secondaryColor(0x051E05).iconSet(SHINY)
                .appendFlags(STD_METAL, GENERATE_ROD)
                .element(GTElements.Th)
                .register();

        Thallium = REGISTRATE.material("thallium")
                .localization(text -> text.source("Thallium")
                        .translation(MinecraftLocale.ZH_CN, "铊"))
                .color(0x5d6b8e).secondaryColor(0x815b63).iconSet(SHINY)
                .element(GTElements.Tl)
                // .poison(PoisonProperty.PoisonType.CONTACT)
                .register();

        Thulium = REGISTRATE.material("thulium")
                .localization(text -> text.source("Thulium")
                        .translation(MinecraftLocale.ZH_CN, "铥"))
                .color(0x467681).secondaryColor(0x682c2c)
                .iconSet(METALLIC)
                .element(GTElements.Tm)
                .register();

        Tin = REGISTRATE.material("tin")
                .localization(text -> text.source("Tin")
                        .translation(MinecraftLocale.ZH_CN, "锡"))
                .ingot(1)
                .liquid(new FluidBuilder().temperature(505))
                .plasma()
                .ore()
                .color(0xfafeff).secondaryColor(0x4e676c)
                .appendFlags(EXT2_METAL, MORTAR_GRINDABLE, GENERATE_ROTOR, GENERATE_SPRING, GENERATE_SPRING_SMALL,
                        GENERATE_FINE_WIRE)
                .element(GTElements.Sn)
                .cableProperties(V[LV], 1, 1)
                .itemPipeProperties(4096, 0.5f)
                .register();

        Titanium = REGISTRATE.material("titanium") // todo Ore? Look at EBF recipe here if we do Ti ores
                .localization(text -> text.source("Titanium")
                        .translation(MinecraftLocale.ZH_CN, "钛"))
                .ingot(3).fluid()
                .color(0xed8eea).secondaryColor(0xff64bc).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_ROTOR, GENERATE_SMALL_GEAR, GENERATE_GEAR, GENERATE_FRAME)
                .element(GTElements.Ti)
                .toolStats(ToolProperty.Builder.of(8.0F, 6.0F, 1536, 3)
                        .enchantability(14).build())
                .armorStats(ArmorProperty.Builder.of(48, new int[] { 4, 9, 7, 4 })
                        .enchantability(18).toughness(5.0f).knockbackResistance(0.4f).build())
                .rotorStats(130, 115, 3.0f, 1600)
                .fluidPipeProperties(2426, 150, true)
                .blast(b -> b.temp(1941, GasTier.MID)
                        .blastStats(VA[HV], 1500)
                        .vacuumStats(VA[HV]))
                .register();

        Tritium = REGISTRATE.material("tritium")
                .localization(text -> text.source("Tritium")
                        .translation(MinecraftLocale.ZH_CN, "氚"))
                .gas(new FluidBuilder().state(FluidState.GAS).customStill())
                .color(0xff316b).secondaryColor(0xd00000)
                .iconSet(METALLIC)
                .element(GTElements.T)
                .radioactiveHazard(1)
                .register();

        Tungsten = REGISTRATE.material("tungsten")
                .localization(text -> text.source("Tungsten")
                        .translation(MinecraftLocale.ZH_CN, "钨"))
                .ingot(3)
                .liquid(new FluidBuilder().temperature(3695))
                .color(0x3b3a32).secondaryColor(0x2a2800).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_SPRING, GENERATE_SPRING_SMALL, GENERATE_FOIL, GENERATE_GEAR,
                        GENERATE_FRAME)
                .element(GTElements.W)
                .rotorStats(130, 115, 3.0f, 2560)
                .cableProperties(V[IV], 2, 2)
                .fluidPipeProperties(4618, 50, true, true, false, true)
                .blast(b -> b.temp(3600, GasTier.MID)
                        .blastStats(VA[EV], 1800)
                        .vacuumStats(VA[HV], 300))
                .register();

        Uranium238 = REGISTRATE.material("uranium_238")
                .localization(text -> text.source("Uranium 238")
                        .translation(MinecraftLocale.ZH_CN, "铀-238"))
                .ingot(3)
                .liquid(new FluidBuilder().temperature(1405))
                .color(0x1d891d).secondaryColor(0x33342c).iconSet(RADIOACTIVE)
                .appendFlags(EXT_METAL)
                .element(GTElements.U238)
                .radioactiveHazard(1)
                .register();

        Uranium235 = REGISTRATE.material("uranium_235")
                .localization(text -> text.source("Uranium 235")
                        .translation(MinecraftLocale.ZH_CN, "铀-235"))
                .ingot(3)
                .liquid(new FluidBuilder().temperature(1405))
                .color(0x46FA46).secondaryColor(0x33342c).iconSet(RADIOACTIVE)
                .appendFlags(EXT_METAL)
                .element(GTElements.U235)
                .radioactiveHazard(1)
                .register();

        Vanadium = REGISTRATE.material("vanadium")
                .localization(text -> text.source("Vanadium")
                        .translation(MinecraftLocale.ZH_CN, "钒"))
                .ingot().fluid()
                .color(0x696d76).secondaryColor(0x240808).iconSet(METALLIC)
                .element(GTElements.V)
                .blast(2183, GasTier.MID)
                .register();

        Xenon = REGISTRATE.material("xenon")
                .localization(text -> text.source("Xenon")
                        .translation(MinecraftLocale.ZH_CN, "氙"))
                .gas()
                .color(0x00FFFF)
                .element(GTElements.Xe)
                .register();

        Ytterbium = REGISTRATE.material("ytterbium")
                .localization(text -> text.source("Ytterbium")
                        .translation(MinecraftLocale.ZH_CN, "镱"))
                .color(0xA7A7A7).iconSet(METALLIC)
                .element(GTElements.Yb)
                .register();

        Yttrium = REGISTRATE.material("yttrium")
                .localization(text -> text.source("Yttrium")
                        .translation(MinecraftLocale.ZH_CN, "钇"))
                .ingot().fluid()
                .color(0x7d8072).secondaryColor(0x15161a).iconSet(METALLIC)
                .element(GTElements.Y)
                .blast(1799)
                .register();

        Zinc = REGISTRATE.material("zinc")
                .localization(text -> text.source("Zinc")
                        .translation(MinecraftLocale.ZH_CN, "锌"))
                .ingot(1)
                .liquid(new FluidBuilder().temperature(693))
                .color(0xEBEBFA).secondaryColor(0x232c30).iconSet(METALLIC)
                .appendFlags(STD_METAL, MORTAR_GRINDABLE, GENERATE_FOIL, GENERATE_RING, GENERATE_FINE_WIRE)
                .element(GTElements.Zn)
                .register();

        Zirconium = REGISTRATE.material("zirconium")
                .localization(text -> text.source("Zirconium")
                        .translation(MinecraftLocale.ZH_CN, "锆"))
                .color(0xb99b7e).secondaryColor(0x271813).iconSet(METALLIC)
                .element(GTElements.Zr)
                .register();

        Naquadah = REGISTRATE.material("naquadah")
                .localization(text -> text.source("Naquadah")
                        .translation(MinecraftLocale.ZH_CN, "硅岩"))
                .ingot(4)
                .liquid(new FluidBuilder().customStill())
                .ore()
                .color(0x323232, false).secondaryColor(0x1e251b).iconSet(METALLIC)
                .appendFlags(EXT_METAL, GENERATE_FOIL, GENERATE_SPRING, GENERATE_FINE_WIRE, GENERATE_BOLT_SCREW)
                .element(GTElements.Nq)
                .rotorStats(160, 105, 4.0f, 1280)
                .cableProperties(V[ZPM], 2, 2)
                .fluidPipeProperties(3776, 200, true, false, true, true)
                .blast(b -> b.temp(5000, GasTier.HIGH)
                        .blastStats(VA[IV], 600)
                        .vacuumStats(VA[EV], 150))
                .register();

        NaquadahEnriched = REGISTRATE.material("enriched_naquadah")
                .localization(text -> text.source("Enriched Naquadah")
                        .translation(MinecraftLocale.ZH_CN, "富集硅岩"))
                .ingot(4)
                .liquid(new FluidBuilder().customStill())
                .color(0x3C3C3C, false).secondaryColor(0x122f06).iconSet(METALLIC)
                .appendFlags(EXT_METAL, GENERATE_FOIL)
                .element(GTElements.Nq1)
                .blast(b -> b.temp(7000, GasTier.HIGH)
                        .blastStats(VA[IV], 1000)
                        .vacuumStats(VA[EV], 150))
                .register();

        Naquadria = REGISTRATE.material("naquadria")
                .localization(text -> text.source("Naquadria")
                        .translation(MinecraftLocale.ZH_CN, "超能硅岩"))
                .ingot(3)
                .liquid(new FluidBuilder().customStill())
                .color(0x1E1E1E, false).secondaryColor(0x59b3ff).iconSet(RADIOACTIVE)
                .appendFlags(EXT_METAL, GENERATE_FOIL, GENERATE_GEAR, GENERATE_FINE_WIRE, GENERATE_BOLT_SCREW)
                .element(GTElements.Nq2)
                .blast(b -> b.temp(9000, GasTier.HIGH)
                        .blastStats(VA[ZPM], 1200)
                        .vacuumStats(VA[LuV], 200))
                .radioactiveHazard(3)
                .register();

        Neutronium = REGISTRATE.material("neutronium")
                .localization(text -> text.source("Neutronium")
                        .translation(MinecraftLocale.ZH_CN, "中子素"))
                .ingot(6)
                .liquid(new FluidBuilder().temperature(100_000))
                .color(0xFFFFFF).secondaryColor(0x000000)
                .appendFlags(EXT_METAL, GENERATE_BOLT_SCREW, GENERATE_FRAME, GENERATE_GEAR, GENERATE_LONG_ROD)
                .element(GTElements.Nt)
                .toolStats(ToolProperty.Builder.of(180.0F, 100.0F, 65535, 6)
                        .attackSpeed(0.5F).enchantability(33).magnetic().unbreakable().build())
                .rotorStats(400, 250, 12.0f, 655360)
                .fluidPipeProperties(100_000, 5000, true, true, true, true)
                .radioactiveHazard(10)
                .register();

        Tritanium = REGISTRATE.material("tritanium")
                .localization(text -> text.source("Tritanium")
                        .translation(MinecraftLocale.ZH_CN, "三钛"))
                .ingot(6)
                .liquid(new FluidBuilder().temperature(25_000))
                .color(0xc35769).secondaryColor(0x210840).iconSet(METALLIC)
                .appendFlags(EXT2_METAL, GENERATE_FRAME, GENERATE_RING, GENERATE_SMALL_GEAR, GENERATE_ROUND,
                        GENERATE_FOIL, GENERATE_FINE_WIRE, GENERATE_GEAR)
                .element(GTElements.Tr)
                .cableProperties(V[UV], 1, 8)
                .rotorStats(220, 220, 6.0f, 10240)
                .register();

        Duranium = REGISTRATE.material("duranium")
                .localization(text -> text.source("Duranium")
                        .translation(MinecraftLocale.ZH_CN, "铿铀"))
                .ingot(5)
                .liquid(new FluidBuilder().temperature(7500))
                .color(0xf3e7a9).secondaryColor(0x9c9487).iconSet(BRIGHT)
                .appendFlags(EXT_METAL, GENERATE_FOIL, GENERATE_GEAR, GENERATE_BOLT_SCREW, GENERATE_LONG_ROD)
                .element(GTElements.Dr)
                .toolStats(ToolProperty.Builder.of(14.0F, 12.0F, 8192, 5)
                        .attackSpeed(0.3F).enchantability(33).magnetic().build())
                .fluidPipeProperties(9625, 500, true, true, true, true)
                .register();

        Trinium = REGISTRATE.material("trinium")
                .localization(text -> text.source("Trinium")
                        .translation(MinecraftLocale.ZH_CN, "凯金"))
                .ingot(7).fluid()
                .color(0x81808a).secondaryColor(0x351d4b).iconSet(SHINY)
                .flags(GENERATE_FOIL, GENERATE_BOLT_SCREW, GENERATE_GEAR, GENERATE_SPRING)
                .element(GTElements.Ke)
                .cableProperties(V[ZPM], 6, 4)
                .blast(b -> b.temp(7200, GasTier.HIGH)
                        .blastStats(VA[LuV], 1500)
                        .vacuumStats(VA[IV], 300))
                .register();
    }
}
