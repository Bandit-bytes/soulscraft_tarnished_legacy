package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.registry.TarnishedDamageTypes;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.util.CombatHelper;
import org.joml.Vector3f;

public final class BlackKnifeSkill {
    static final int COOLDOWN_TICKS = 140;
    private static final int MAX_STEPS = 10;
    private static final double STEP_DISTANCE = 1.4D;
    private static final double ARC_RADIUS = 1.45D;

    private static final DustParticleOptions CRIMSON_WAVE =
            new DustParticleOptions(new Vector3f(0.82F, 0.08F, 0.12F), 1.7F);
    private static final DustParticleOptions DARK_CORE =
            new DustParticleOptions(new Vector3f(0.08F, 0.02F, 0.04F), 1.5F);

    private static final List<DeathWave> ACTIVE_WAVES = new ArrayList<>();

    private BlackKnifeSkill() {}

    static boolean tryActivate(ServerPlayer player, Item item, InteractionHand hand) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 start = player.getEyePosition().add(look.scale(0.8D)).subtract(0.0D, 0.2D, 0.0D);

        player.swing(hand, true);
        player.getCooldowns().addCooldown(item, COOLDOWN_TICKS);

        ServerLevel level = player.serverLevel();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.9F, 1.45F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.1F, 1.25F);

        ACTIVE_WAVES.add(new DeathWave(player.getUUID(), start, look, new HashSet<>(), 0));
        return true;
    }

    public static void tick(MinecraftServer server) {
        if (ACTIVE_WAVES.isEmpty()) {
            return;
        }
        Iterator<DeathWave> it = ACTIVE_WAVES.iterator();
        while (it.hasNext()) {
            DeathWave wave = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(wave.playerId);
            if (player == null || !player.isAlive()) {
                it.remove();
                continue;
            }
            if (!advanceWave(player.serverLevel(), player, wave)) {
                it.remove();
            }
        }
    }

    private static boolean advanceWave(ServerLevel level, ServerPlayer player, DeathWave wave) {
        wave.step++;
        Vec3 pos = wave.origin.add(wave.direction.scale(wave.step * STEP_DISTANCE));

        // Stop if wave hits a solid block
        if (!level.getBlockState(net.minecraft.core.BlockPos.containing(pos)).getCollisionShape(level,
                net.minecraft.core.BlockPos.containing(pos)).isEmpty()) {
            level.sendParticles(CRIMSON_WAVE, pos.x, pos.y, pos.z, 16, 0.4D, 0.4D, 0.4D, 0.08D);
            return false;
        }

        // Render sweeping crimson-black crescent blade arc
        Vec3 right = wave.direction.cross(new Vec3(0.0D, 1.0D, 0.0D));
        if (right.lengthSqr() < 0.001D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            right = right.normalize();
        }
        Vec3 up = right.cross(wave.direction).normalize();

        for (int i = -4; i <= 4; i++) {
            double frac = i / 4.0D;
            Vec3 arcPos = pos
                    .add(right.scale(frac * 1.15D))
                    .add(up.scale(frac * 0.45D))
                    .subtract(wave.direction.scale(frac * frac * 0.45D));
            level.sendParticles(CRIMSON_WAVE, arcPos.x, arcPos.y, arcPos.z, 2, 0.04D, 0.04D, 0.04D, 0.01D);
            level.sendParticles(DARK_CORE, arcPos.x, arcPos.y, arcPos.z, 1, 0.06D, 0.06D, 0.06D, 0.01D);
        }
        level.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 3, 0.25D, 0.2D, 0.25D, 0.02D);

        AABB hitBox = new AABB(
                pos.x - ARC_RADIUS, pos.y - 1.0D, pos.z - ARC_RADIUS,
                pos.x + ARC_RADIUS, pos.y + 1.0D, pos.z + ARC_RADIUS
        );
        for (Entity entity : level.getEntities(player, hitBox, Entity::isAlive)) {
            if (!(entity instanceof LivingEntity target)
                    || target == player
                    || CombatHelper.isFriendly(player, target)
                    || !wave.hitIds.add(target.getId())) {
                continue;
            }
            float bonus = Mth.clamp(target.getMaxHealth() * 0.08F, 2.0F, 16.0F);
            target.invulnerableTime = 0;
            target.hurt(TarnishedDamageTypes.source(TarnishedDamageTypes.BLADE_OF_DEATH, player), 7.0F + bonus);
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1), player);
            level.sendParticles(CRIMSON_WAVE, target.getX(), target.getY(0.55D), target.getZ(),
                    18, 0.35D, 0.45D, 0.35D, 0.08D);
        }

        return wave.step < MAX_STEPS;
    }

    public static void forget(UUID playerId) {
        ACTIVE_WAVES.removeIf(w -> w.playerId.equals(playerId));
    }

    public static void clear() {
        ACTIVE_WAVES.clear();
    }

    private static final class DeathWave {
        final UUID playerId;
        final Vec3 origin;
        final Vec3 direction;
        final Set<Integer> hitIds;
        int step;

        DeathWave(UUID playerId, Vec3 origin, Vec3 direction, Set<Integer> hitIds, int step) {
            this.playerId = playerId;
            this.origin = origin;
            this.direction = direction;
            this.hitIds = hitIds;
            this.step = step;
        }
    }
}
