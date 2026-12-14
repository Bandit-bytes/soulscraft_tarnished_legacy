package net.pixeldreamstudios.soulscraft_tarnished_legacy.fabric.loot;

import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.SoulsCraftTarnishedLegacy;

public final class TarnishedLootTableModifiers {
    private static final ResourceKey<LootTable> GHAST_LOOT =
            ResourceKey.create(
                    Registries.LOOT_TABLE,
                    ResourceLocation.withDefaultNamespace("entities/ghast")
            );

    private static final Map<ResourceKey<LootTable>, List<ResourceKey<LootTable>>> INJECTIONS = Map.ofEntries(
            Map.entry(BuiltInLootTables.RUINED_PORTAL, List.of(injection("night_cavalry_ruined_portal"))),
            Map.entry(BuiltInLootTables.PILLAGER_OUTPOST, List.of(injection("night_cavalry_outpost"))),
            Map.entry(GHAST_LOOT, List.of(injection("soul_in_a_bottle_ghast"))),
            Map.entry(BuiltInLootTables.WOODLAND_MANSION, List.of(injection("royal_wolf_mansion"))),
            Map.entry(BuiltInLootTables.ANCIENT_CITY, List.of(injection("royal_wolf_ancient_city"))),
            Map.entry(BuiltInLootTables.STRONGHOLD_CORRIDOR, List.of(injection("crucible_stronghold"))),
            Map.entry(BuiltInLootTables.STRONGHOLD_CROSSING, List.of(injection("crucible_stronghold"))),
            Map.entry(BuiltInLootTables.NETHER_BRIDGE, List.of(injection("black_knife_nether_bridge"))),
            Map.entry(BuiltInLootTables.STRONGHOLD_LIBRARY, List.of(injection("black_knife_stronghold_library"))),
            Map.entry(BuiltInLootTables.DESERT_PYRAMID, List.of(injection("erdtree_pyramid"))),
            Map.entry(BuiltInLootTables.BASTION_TREASURE, List.of(
                    injection("erdtree_bastion"),
                    injection("fallingstar_bastion_treasure")
            )),
            Map.entry(BuiltInLootTables.JUNGLE_TEMPLE, List.of(injection("unalloyed_needle_jungle_temple"))),
            Map.entry(BuiltInLootTables.BASTION_OTHER, List.of(injection("unalloyed_needle_bastion_other"))),
            Map.entry(BuiltInLootTables.END_CITY_TREASURE, List.of(
                    injection("destined_death_end_city"),
                    injection("fallingstar_end_city")
            )),
            Map.entry(BuiltInLootTables.ANCIENT_CITY_ICE_BOX, List.of(injection("destined_death_ice_box")))
    );

    private TarnishedLootTableModifiers() {
    }

    public static void init() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (!source.isBuiltin()) {
                return;
            }

            List<ResourceKey<LootTable>> injections = INJECTIONS.get(key);
            if (injections != null) {
                for (ResourceKey<LootTable> injection : injections) {
                    tableBuilder.withPool(
                            LootPool.lootPool()
                                    .setRolls(ConstantValue.exactly(1.0F))
                                    .add(NestedLootTable.lootTableReference(injection))
                    );
                }
            }
        });
    }

    private static ResourceKey<LootTable> injection(String injectionId) {
        return ResourceKey.create(
                Registries.LOOT_TABLE,
                SoulsCraftTarnishedLegacy.resource("injections/" + injectionId)
        );
    }
}
