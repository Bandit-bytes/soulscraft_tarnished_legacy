package net.pixeldreamstudios.soulscraft_tarnished_legacy.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.config.TarnishedConfig;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.registry.LootConditionRegistry;

public record RelicChanceCondition(float chance) implements LootItemCondition {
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

    public static final class Serializer
            implements net.minecraft.world.level.storage.loot.Serializer<RelicChanceCondition> {
        @Override
        public void serialize(JsonObject json, RelicChanceCondition condition, JsonSerializationContext context) {
            json.addProperty("chance", condition.chance());
        }

        @Override
        public RelicChanceCondition deserialize(JsonObject json, JsonDeserializationContext context) {
            return new RelicChanceCondition(GsonHelper.getAsFloat(json, "chance"));
        }
    }
}
