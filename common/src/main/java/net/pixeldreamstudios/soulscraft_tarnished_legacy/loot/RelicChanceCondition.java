package net.pixeldreamstudios.soulscraft_tarnished_legacy.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.config.TarnishedConfig;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.registry.LootConditionRegistry;

public record RelicChanceCondition(float chance) implements LootItemCondition {
    public static final MapCodec<RelicChanceCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("chance").forGetter(RelicChanceCondition::chance)
            ).apply(instance, RelicChanceCondition::new)
    );

    @Override
    public LootItemConditionType getType() {
        return LootConditionRegistry.RELIC_CHANCE.get();
    }

    @Override
    public boolean test(LootContext context) {
        double effective = Mth.clamp(
                this.chance * TarnishedConfig.get().relicLootChanceMultiplier(),
                0.0D,
                1.0D
        );
        return effective > 0.0D && context.getRandom().nextDouble() < effective;
    }
}
