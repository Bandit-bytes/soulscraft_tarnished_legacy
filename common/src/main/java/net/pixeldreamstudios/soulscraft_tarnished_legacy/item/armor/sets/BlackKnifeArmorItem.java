package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.sets;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.TarnishedArmorMaterials;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.registry.TarnishedDamageTypes;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.util.CombatHelper;
import org.joml.Vector3f;

public final class BlackKnifeArmorItem extends TarnishedArmorItem {
    private static final int AMBUSH_REVEAL_TICKS = 100;
    private static final float AMBUSH_BONUS_DAMAGE = 5.0F;
    private static final DustParticleOptions VEIL_TEAL =
            new DustParticleOptions(new Vector3f(0.32F, 0.72F, 0.68F), 1.3F);

    private static final Map<UUID, Long> REVEALED_UNTIL = new HashMap<>();

    public BlackKnifeArmorItem(Type type, Item.Properties properties) {
        super(TarnishedArmorMaterials.BLACK_KNIFE, type, properties, "black_knife", List.of(
                setModifier("black_knife", Attributes.MOVEMENT_SPEED, 0.15D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
        ));
    }

    @Override
    protected void tickFullSet(Player player) {
        super.tickFullSet(player);
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        Long revealedUntil = REVEALED_UNTIL.get(player.getUUID());
        if (revealedUntil != null && now < revealedUntil) {
            return;
        }
        if (player.isCrouching()) {
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, true, false, true));
        }
    }

    @Override
    protected void onAttackTarget(Player player, LivingEntity target, DamageSource source, float amount) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (source.is(TarnishedDamageTypes.BLADE_OF_DEATH)
                || !player.hasEffect(MobEffects.INVISIBILITY)
                || target == player
                || CombatHelper.isFriendly(player, target)) {
            return;
        }
        long now = level.getGameTime();
        Long revealedUntil = REVEALED_UNTIL.get(player.getUUID());
        if (revealedUntil != null && now < revealedUntil) {
            return;
        }

        REVEALED_UNTIL.put(player.getUUID(), now + AMBUSH_REVEAL_TICKS);
        player.removeEffect(MobEffects.INVISIBILITY);

        target.invulnerableTime = 0;
        target.hurt(TarnishedDamageTypes.source(TarnishedDamageTypes.BLADE_OF_DEATH, player), AMBUSH_BONUS_DAMAGE);

        level.sendParticles(VEIL_TEAL, target.getX(), target.getY(0.55D), target.getZ(),
                18, 0.35D, 0.45D, 0.35D, 0.08D);
        level.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY(0.5D), target.getZ(),
                12, 0.3D, 0.4D, 0.3D, 0.04D);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.15F, 1.35F);
    }

    public static void forget(UUID playerId) {
        REVEALED_UNTIL.remove(playerId);
    }

    public static void clear() {
        REVEALED_UNTIL.clear();
    }
}
