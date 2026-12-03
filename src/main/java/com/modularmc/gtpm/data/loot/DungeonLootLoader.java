package com.modularmc.gtpm.data.loot;

import com.modularmc.gtpm.api.data.chemical.ChemicalHelper;
import com.modularmc.gtpm.api.data.chemical.material.Material;
import com.modularmc.gtpm.api.data.tag.TagPrefix;
import com.modularmc.gtpm.common.data.GTItems;
import com.modularmc.gtpm.common.data.GTMaterials;
import com.modularmc.gtpm.config.GTPMConfigHolder;
import com.modularmc.gtpm.data.loot.ChestGenHooks.RandomWeightLootFunction;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;

import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static net.minecraft.world.level.storage.loot.LootPool.lootPool;
import static net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem;
import static net.minecraft.world.level.storage.loot.functions.SetItemCountFunction.setCount;
import static net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition.randomChance;
import static net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly;
import static net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between;

public final class DungeonLootLoader {

    private static volatile Map<ResourceLocation, List<LootPool>> pools = Map.of();

    private DungeonLootLoader() {}

    public static void init() {
        var config = GTPMConfigHolder.INSTANCE.worldgen;
        if (!config.addLoot) {
            pools = Map.of();
            return;
        }

        Map<ResourceLocation, List<LootPool>> next = new HashMap<>();
        boolean extra = config.increaseDungeonLoot;
        next.put(BuiltInLootTables.SPAWN_BONUS_CHEST.location(), extra ?
                List.of(spawnBonusChestLoot().name("gtpm_chest").setRolls(between(0, 1)).build(),
                        spawnBonusChestLoot().name("gtpm_chest_extra").setRolls(between(1, 2)).build()) :
                List.of(spawnBonusChestLoot().name("gtpm_chest").setRolls(between(0, 1)).build()));
        addChest(next, BuiltInLootTables.SIMPLE_DUNGEON, DungeonLootLoader::simpleDungeonLoot, -1, 2, extra);
        addChest(next, BuiltInLootTables.DESERT_PYRAMID, DungeonLootLoader::desertPyramidLoot, -1, 3, extra);
        addChest(next, BuiltInLootTables.JUNGLE_TEMPLE, DungeonLootLoader::jungleTempleLoot, -1, 4, extra);
        addChest(next, BuiltInLootTables.ABANDONED_MINESHAFT, DungeonLootLoader::abandonedMineshaftLoot, -1, 2, extra);
        addChest(next, BuiltInLootTables.VILLAGE_WEAPONSMITH, DungeonLootLoader::villageWeaponsmithLoot, -1, 4, extra);
        addChest(next, BuiltInLootTables.STRONGHOLD_CROSSING, DungeonLootLoader::strongholdCrossingLoot, -1, 3, extra);
        addChest(next, BuiltInLootTables.STRONGHOLD_CORRIDOR, DungeonLootLoader::strongholdCorridorLoot, -2, 2, extra);

        next.get(BuiltInLootTables.SIMPLE_DUNGEON.location())
                .addFirst(lootPool().name("gtpm_dungeon_rare").setRolls(between(-2, 1))
                        .add(entry(GTItems.BOTTLE_PURPLE_DRINK, 15, 4, 8))
                        .add(lootTableItem(GTItems.SUS_RECORD))
                        .build());
        var chargedModule = GTItems.ZERO_POINT_MODULE.get().getChargedStack(Long.MAX_VALUE);
        next.get(BuiltInLootTables.JUNGLE_TEMPLE.location())
                .addFirst(lootPool().name("gtpm_temple_rare").setRolls(exactly(1)).when(randomChance(0.01f))
                        .add(lootTableItem(GTItems.ZERO_POINT_MODULE)
                                .apply(() -> new RandomWeightLootFunction(chargedModule, 1, 1)))
                        .build());
        next.put(BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER.location(),
                List.of(lootPool().name("gtpm_dispenser").setRolls(between(0, 1))
                        .add(entry(Items.FIRE_CHARGE, 1, 2, 8)).build()));
        next.replaceAll((id, loot) -> List.copyOf(loot));
        pools = Map.copyOf(next);
    }

    /** Adds this reload's built-in extra loot pools to a freshly loaded chest table. */
    @ApiStatus.Internal
    public static void addPools(ResourceLocation id, LootTable table) {
        for (LootPool pool : pools.getOrDefault(id, List.of())) {
            if (table.getPool(pool.getName()) == null) table.addPool(pool);
        }
    }

    private static void addChest(Map<ResourceLocation, List<LootPool>> target, ResourceKey<LootTable> chest,
                                 Supplier<LootPool.Builder> loot, int min, int max, boolean extra) {
        var entries = new ArrayList<LootPool>(extra ? 2 : 1);
        entries.add(loot.get().name("gtpm_chest").setRolls(between(min, max)).build());
        if (extra) entries.add(loot.get().name("gtpm_chest_extra").setRolls(between(min, max)).build());
        target.put(chest.location(), entries);
    }

    private static LootPoolEntryContainer.Builder<?> entry(ItemLike item, int weight, int min, int max) {
        return lootTableItem(item).setWeight(weight).apply(setCount(between(min, max)));
    }

    private static LootPoolEntryContainer.Builder<?> entry(TagPrefix prefix, Material material, int weight,
                                                           int min, int max) {
        return entry(ChemicalHelper.get(prefix, material).getItem(), weight, min, max);
    }

    private static LootPool.Builder spawnBonusChestLoot() {
        return lootPool()
                .add(entry(GTItems.BOTTLE_PURPLE_DRINK, 1, 8, 16));
    }

    private static LootPool.Builder simpleDungeonLoot() {
        return lootPool()
                .add(entry(GTItems.BOTTLE_PURPLE_DRINK, 8, 4, 8))
                .add(entry(TagPrefix.ingot, GTMaterials.Silver, 12, 1, 6))
                .add(entry(TagPrefix.ingot, GTMaterials.Lead, 3, 1, 6))
                .add(entry(TagPrefix.ingot, GTMaterials.Steel, 6, 1, 6))
                .add(entry(TagPrefix.ingot, GTMaterials.Bronze, 6, 1, 6))
                .add(entry(TagPrefix.ingot, GTMaterials.Manganese, 6, 1, 6))
                .add(entry(TagPrefix.ingot, GTMaterials.DamascusSteel, 1, 1, 6))
                .add(entry(TagPrefix.gem, GTMaterials.Emerald, 2, 1, 6))
                .add(entry(TagPrefix.gem, GTMaterials.Ruby, 2, 1, 6))
                .add(entry(TagPrefix.gem, GTMaterials.Sapphire, 2, 1, 6))
                .add(entry(TagPrefix.gem, GTMaterials.GreenSapphire, 2, 1, 6))
                .add(entry(TagPrefix.gem, GTMaterials.Olivine, 2, 1, 6))
                .add(entry(TagPrefix.gem, GTMaterials.GarnetRed, 2, 1, 6))
                .add(entry(TagPrefix.gem, GTMaterials.GarnetYellow, 2, 1, 6))
                .add(entry(TagPrefix.dust, GTMaterials.Neodymium, 4, 1, 6))
                .add(entry(TagPrefix.dust, GTMaterials.Chromium, 4, 1, 6));
    }

    private static LootPool.Builder desertPyramidLoot() {
        return lootPool()
                .add(entry(TagPrefix.ingot, GTMaterials.Silver, 12, 4, 16))
                .add(entry(TagPrefix.ingot, GTMaterials.Platinum, 4, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.Ruby, 2, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.Sapphire, 2, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.GreenSapphire, 2, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.Olivine, 2, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.GarnetRed, 4, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.GarnetYellow, 4, 2, 8));
    }

    private static LootPool.Builder jungleTempleLoot() {
        return lootPool()
                .add(entry(TagPrefix.ingot, GTMaterials.Bronze, 12, 4, 16))
                .add(entry(TagPrefix.gem, GTMaterials.Ruby, 2, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.Sapphire, 2, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.GreenSapphire, 2, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.Olivine, 2, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.GarnetRed, 4, 2, 8))
                .add(entry(TagPrefix.gem, GTMaterials.GarnetYellow, 4, 2, 8));
    }

    private static LootPool.Builder abandonedMineshaftLoot() {
        return lootPool()
                .add(entry(TagPrefix.ingot, GTMaterials.Silver, 12, 1, 4))
                .add(entry(TagPrefix.ingot, GTMaterials.Lead, 3, 1, 4))
                .add(entry(TagPrefix.ingot, GTMaterials.Steel, 6, 1, 4))
                .add(entry(TagPrefix.ingot, GTMaterials.Bronze, 6, 1, 4))
                .add(entry(TagPrefix.ingot, GTMaterials.Manganese, 6, 1, 4))
                .add(entry(TagPrefix.gem, GTMaterials.Sapphire, 2, 1, 4))
                .add(entry(TagPrefix.gem, GTMaterials.GreenSapphire, 2, 1, 4))
                .add(entry(TagPrefix.gem, GTMaterials.Olivine, 2, 1, 4))
                .add(entry(TagPrefix.gem, GTMaterials.GarnetRed, 2, 1, 4))
                .add(entry(TagPrefix.gem, GTMaterials.GarnetYellow, 2, 1, 4))
                .add(entry(TagPrefix.gem, GTMaterials.Ruby, 2, 1, 4))
                .add(entry(TagPrefix.gem, GTMaterials.Emerald, 2, 1, 4))
                .add(entry(TagPrefix.ingot, GTMaterials.DamascusSteel, 1, 3, 12))
                .add(entry(TagPrefix.ingot, GTMaterials.DamascusSteel, 1, 1, 4));
    }

    private static LootPool.Builder villageWeaponsmithLoot() {
        return lootPool()
                .add(entry(TagPrefix.dust, GTMaterials.Chromium, 6, 1, 4))
                .add(entry(TagPrefix.dust, GTMaterials.Neodymium, 6, 2, 8))
                .add(entry(TagPrefix.ingot, GTMaterials.Manganese, 12, 2, 8))
                .add(entry(TagPrefix.ingot, GTMaterials.Steel, 12, 4, 12))
                .add(entry(TagPrefix.ingot, GTMaterials.Bronze, 12, 4, 12))
                .add(entry(TagPrefix.ingot, GTMaterials.Brass, 12, 4, 12))
                .add(entry(TagPrefix.ingot, GTMaterials.DamascusSteel, 1, 4, 12));
    }

    private static LootPool.Builder strongholdCrossingLoot() {
        return lootPool()
                .add(entry(TagPrefix.ingot, GTMaterials.DamascusSteel, 6, 4, 8))
                .add(entry(TagPrefix.ingot, GTMaterials.Steel, 12, 8, 16))
                .add(entry(TagPrefix.ingot, GTMaterials.Bronze, 12, 8, 16))
                .add(entry(TagPrefix.ingot, GTMaterials.Manganese, 12, 4, 8))
                .add(entry(TagPrefix.dust, GTMaterials.Neodymium, 6, 4, 8))
                .add(entry(TagPrefix.dust, GTMaterials.Chromium, 6, 2, 4));
    }

    private static LootPool.Builder strongholdCorridorLoot() {
        return lootPool()
                .add(entry(TagPrefix.ingot, GTMaterials.DamascusSteel, 1, 2, 8))
                .add(entry(TagPrefix.ingot, GTMaterials.DamascusSteel, 1, 3, 12));
    }
}
