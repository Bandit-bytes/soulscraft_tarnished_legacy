package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.sets;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.TarnishedArmorMaterials;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.util.CombatHelper;
import org.joml.Vector3f;

public final class MaleniaArmorItem extends TarnishedArmorItem {
    private static final int RALLY_WINDOW_TICKS = 80;
    private static final float MAX_RALLY_POOL = 10.0F;
    private static final float MAX_HEAL_PER_HIT = 2.5F;
    private static final DustParticleOptions CRIMSON_GOLD =
            new DustParticleOptions(new Vector3f(0.84F, 0.24F, 0.28F), 1.15F);

    private static final Map<UUID, RallyState> RALLY_STATES = new HashMap<>();

    public MaleniaArmorItem(Type type, Item.Properties properties) {
        super(TarnishedArmorMaterials.MALENIA, type, properties, "malenia", List.of(
                setModifier("malenia", Attributes.ATTACK_SPEED, 0.10D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
        ));
    }

    @Override
    protected void onDamaged(Player player, DamageSource source, float amount) {
        if (!(player.level() instanceof ServerLevel level) || amount <= 0.0F) {
            return;
        }
        long now = level.getGameTime();
        RallyState current = RALLY_STATES.get(player.getUUID());
        float existing = (current != null && now <= current.expiresAt()) ? current.pool() : 0.0F;
        float updatedPool = Math.min(MAX_RALLY_POOL, existing + amount * 0.75F);
        RALLY_STATES.put(player.getUUID(), new RallyState(updatedPool, now + RALLY_WINDOW_TICKS));
    }

    @Override
    protected void onAttackTarget(Player player, LivingEntity target, DamageSource source, float amount) {
        if (!(player.level() instanceof ServerLevel level)
                || target == player
                || CombatHelper.isFriendly(player, target)) {
            return;
        }
        RallyState state = RALLY_STATES.get(player.getUUID());
        if (state == null) {
            return;
        }
        long now = level.getGameTime();
        if (now > state.expiresAt() || state.pool() <= 0.05F) {
            RALLY_STATES.remove(player.getUUID());
            return;
        }

        float heal = Math.min(state.pool(), Math.min(MAX_HEAL_PER_HIT, Math.max(1.0F, amount * 0.35F)));
        if (heal <= 0.0F || player.getHealth() >= player.getMaxHealth()) {
            return;
        }

        player.heal(heal);
        float remaining = state.pool() - heal;
        if (remaining <= 0.05F) {
            RALLY_STATES.remove(player.getUUID());
        } else {
            RALLY_STATES.put(player.getUUID(), new RallyState(remaining, state.expiresAt()));
        }

        level.sendParticles(CRIMSON_GOLD, player.getX(), player.getY(0.6D), player.getZ(),
                10, 0.35D, 0.45D, 0.35D, 0.05D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45F, 1.45F);
    }

    public static void forget(UUID playerId) {
        RALLY_STATES.remove(playerId);
    }

    public static void clear() {
        RALLY_STATES.clear();
    }

    private record RallyState(float pool, long expiresAt) {}
}
