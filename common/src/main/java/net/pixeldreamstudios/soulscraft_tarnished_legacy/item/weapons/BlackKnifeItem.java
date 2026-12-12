package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.registry.TarnishedDamageTypes;
import org.joml.Vector3f;

public final class BlackKnifeItem extends TarnishedWeaponItem {
    private static final DustParticleOptions DEATH_EMBER =
            new DustParticleOptions(new Vector3f(0.75F, 0.08F, 0.12F), 1.25F);

    public BlackKnifeItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties, "black_knife", "dagger");
    }

    @Override
    protected void applyTrait(LivingEntity target, LivingEntity attacker) {
        if (roll(attacker, 0.25F)) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0), attacker);
            float sap = Mth.clamp(target.getMaxHealth() * 0.06F, 2.0F, 12.0F);
            target.invulnerableTime = 0;
            target.hurt(TarnishedDamageTypes.source(TarnishedDamageTypes.BLADE_OF_DEATH, attacker), sap);
            if (target.level() instanceof ServerLevel level) {
                level.sendParticles(DEATH_EMBER, target.getX(), target.getY(0.55D), target.getZ(),
                        12, 0.3D, 0.35D, 0.3D, 0.05D);
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        if (player instanceof ServerPlayer serverPlayer && BlackKnifeSkill.tryActivate(serverPlayer, this, hand)) {
            return InteractionResultHolder.sidedSuccess(stack, false);
        }
        return InteractionResultHolder.fail(stack);
    }
}
