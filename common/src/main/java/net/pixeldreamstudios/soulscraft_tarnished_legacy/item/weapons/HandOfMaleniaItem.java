package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.effect.BloodLossEffect;

public final class HandOfMaleniaItem extends TarnishedWeaponItem {
    public HandOfMaleniaItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties, "hand_of_malenia", "katana");
    }

    @Override
    protected void applyTrait(LivingEntity target, LivingEntity attacker) {
        BloodLossEffect.addBuildup(target, attacker);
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

        if (player instanceof ServerPlayer serverPlayer && WaterfowlDanceSkill.tryActivate(serverPlayer, this, hand)) {
            return InteractionResultHolder.sidedSuccess(stack, false);
        }
        return InteractionResultHolder.fail(stack);
    }
}
