package net.pixeldreamstudios.soulscraft_tarnished_legacy.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.SoulsCraftTarnishedLegacy;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.loot.RelicChanceCondition;

public final class LootConditionRegistry {
    public static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
            DeferredRegister.create(
                    SoulsCraftTarnishedLegacy.MOD_ID,
                    Registries.LOOT_CONDITION_TYPE
            );

    public static final RegistrySupplier<LootItemConditionType> RELIC_CHANCE =
            LOOT_CONDITIONS.register(
                    "relic_chance",
                    () -> new LootItemConditionType(new RelicChanceCondition.Serializer())
            );

    private LootConditionRegistry() {}

    public static void init() {
        LOOT_CONDITIONS.register();
    }
}
