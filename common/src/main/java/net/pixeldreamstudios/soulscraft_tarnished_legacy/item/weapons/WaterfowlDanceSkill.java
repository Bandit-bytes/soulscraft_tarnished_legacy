package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.effect.BloodLossEffect;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.registry.TarnishedDamageTypes;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.util.CombatHelper;
import org.joml.Vector3f;

public final class WaterfowlDanceSkill {
    static final int COOLDOWN_TICKS = 180;

    private static final DustParticleOptions SILVER_SLASH =
            new DustParticleOptions(new Vector3f(0.92F, 0.90F, 0.80F), 1.35F);
    private static final DustParticleOptions SCARLET_BLOOM =
            new DustParticleOptions(new Vector3f(0.80F, 0.16F, 0.22F), 1.25F);

    private static final List<PendingFlurry> FLURRIES = new ArrayList<>();

    private WaterfowlDanceSkill() {}

    static boolean tryActivate(ServerPlayer player, Item item, InteractionHand hand) {
        long now = player.server.getTickCount();
        player.getCooldowns().addCooldown(item, COOLDOWN_TICKS);

        // Schedule 3 rapid Waterfowl slash bursts (ticks +0, +5, +10)
        FLURRIES.add(new PendingFlurry(player.getUUID(), hand, now, 1));
        FLURRIES.add(new PendingFlurry(player.getUUID(), hand, now + 5, 2));
        FLURRIES.add(new PendingFlurry(player.getUUID(), hand, now + 10, 3));
        return true;
    }

    public static void tick(MinecraftServer server) {
        if (FLURRIES.isEmpty()) {
            return;
        }
        long now = server.getTickCount();
        List<PendingFlurry> due = new ArrayList<>();
        Iterator<PendingFlurry> it = FLURRIES.iterator();
        while (it.hasNext()) {
            PendingFlurry flurry = it.next();
            if (now >= flurry.executeAt()) {
                due.add(flurry);
                it.remove();
            }
        }
        for (PendingFlurry flurry : due) {
            ServerPlayer player = server.getPlayerList().getPlayer(flurry.playerId());
            if (player != null && player.isAlive()) {
                executeBurst(player.serverLevel(), player, flurry.hand(), flurry.stage());
            }
        }
    }

    private static void executeBurst(ServerLevel level, ServerPlayer player, InteractionHand hand, int stage) {
        Vec3 forward = horizontalLook(player);
        double lunge = stage == 1 ? 0.72D : (stage == 2 ? 0.56D : 0.40D);
        player.push(forward.x * lunge, stage == 1 ? 0.18D : 0.08D, forward.z * lunge);
        player.hurtMarked = true;
        player.swing(hand, true);

        double radius = stage == 3 ? 4.0D : 3.3D;
        float damage = stage == 3 ? 8.0F : (stage == 2 ? 6.0F : 5.0F);
        Vec3 center = player.position().add(forward.scale(1.0D)).add(0.0D, 1.0D, 0.0D);

        // Crescent ring of steel-gold and scarlet slash arcs
        int points = stage == 3 ? 28 : 20;
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0D * i) / points;
            double r = radius * (0.70D + 0.25D * Math.sin(angle * 3.0D + stage));
            double px = center.x + Math.cos(angle) * r;
            double py = center.y + Math.sin(angle * 2.0D + stage) * 0.45D;
            double pz = center.z + Math.sin(angle) * r;
            level.sendParticles(SILVER_SLASH, px, py, pz, 1, 0.04D, 0.04D, 0.04D, 0.02D);
            if (i % 3 == 0) {
                level.sendParticles(SCARLET_BLOOM, px, py, pz, 1, 0.05D, 0.05D, 0.05D, 0.02D);
            }
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y, center.z,
                stage == 3 ? 4 : 2, 1.0D, 0.4D, 1.0D, 0.0D);

        float pitch = stage == 1 ? 1.35F : (stage == 2 ? 1.50F : 0.95F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, stage == 3 ? 1.35F : 1.05F, pitch);

        AABB hitBox = new AABB(
                center.x - radius, center.y - 1.6D, center.z - radius,
                center.x + radius, center.y + 1.8D, center.z + radius
        );
        for (Entity entity : level.getEntities(player, hitBox, Entity::isAlive)) {
            if (!(entity instanceof LivingEntity target)
                    || target == player
                    || CombatHelper.isFriendly(player, target)) {
                continue;
            }
            if (target.position().distanceToSqr(player.position()) > (radius + 0.8D) * (radius + 0.8D)) {
                continue;
            }
            target.invulnerableTime = 0;
            target.hurt(TarnishedDamageTypes.source(TarnishedDamageTypes.WATERFOWL_DANCE, player), damage);
            if (stage == 3 && target.isAlive()) {
                BloodLossEffect.addBuildup(target, player);
            }
        }
    }

    private static Vec3 horizontalLook(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        return flat.lengthSqr() < 0.0001D ? new Vec3(0.0D, 0.0D, 1.0D) : flat.normalize();
    }

    public static void forget(UUID playerId) {
        FLURRIES.removeIf(f -> f.playerId().equals(playerId));
    }

    public static void clear() {
        FLURRIES.clear();
    }

    private record PendingFlurry(UUID playerId, InteractionHand hand, long executeAt, int stage) {}
}
