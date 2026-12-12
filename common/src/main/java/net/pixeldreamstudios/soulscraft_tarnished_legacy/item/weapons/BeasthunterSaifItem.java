package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.effect.BloodLossEffect;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.client.ArmorRenderProviders;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.client.BeasthunterSaifRenderer;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.util.CombatHelper;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class BeasthunterSaifItem extends TarnishedWeaponItem implements GeoItem {
    private static final String EXTENDED_KEY = "beasthunter_saif_extended";
    private static final String CONTROLLER = "transform";
    private static final int TRANSFORM_COOLDOWN_TICKS = 15;

    private static final UUID EXTENDED_REACH_UUID = UUID.nameUUIDFromBytes(
            "soulscraft_tarnished_legacy:beasthunter_saif_extended_reach".getBytes(StandardCharsets.UTF_8)
    );

    private static final RawAnimation CLOSED_IDLE = RawAnimation.begin().thenLoop("closed_idle");
    private static final RawAnimation OPEN_IDLE = RawAnimation.begin().thenLoop("open_idle");
    private static final RawAnimation UNFOLD_ANIM = RawAnimation.begin().thenPlay("unfold");
    private static final RawAnimation FOLD_ANIM = RawAnimation.begin().thenPlay("fold");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private Supplier<Object> renderProvider;

    public BeasthunterSaifItem(Tier tier, Properties properties) {
        // Folded default stats: tier bonus 4.5 + 3 + 1 base = 8.5 damage, -1.9 speed (2.1/s)
        super(tier, 3, -1.9F, properties, "beasthunter_saif", "trick_weapon");
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    public static boolean isExtended(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(EXTENDED_KEY);
    }

    public static void setExtended(ItemStack stack, boolean extended) {
        stack.getOrCreateTag().putBoolean(EXTENDED_KEY, extended);
        stack.removeTagKey("AttributeModifiers");
        if (extended) {
            // Extended stats: +10.5 (= 11.5 total), -2.6 speed (1.4/s), +1.25 reach (on Forge)
            stack.addAttributeModifier(
                    Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 10.5D, AttributeModifier.Operation.ADDITION),
                    EquipmentSlot.MAINHAND
            );
            stack.addAttributeModifier(
                    Attributes.ATTACK_SPEED,
                    new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.6D, AttributeModifier.Operation.ADDITION),
                    EquipmentSlot.MAINHAND
            );
            ArmorRenderProviders.addExtendedReachModifier(stack, EXTENDED_REACH_UUID, "Weapon modifier", 1.25D);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level instanceof ServerLevel serverLevel && GeoItem.getId(stack) == Long.MAX_VALUE) {
            GeoItem.getOrAssignId(stack, serverLevel);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (level instanceof ServerLevel serverLevel) {
            boolean nowExtended = !isExtended(stack);
            setExtended(stack, nowExtended);
            player.getCooldowns().addCooldown(this, TRANSFORM_COOLDOWN_TICKS);

            long id = GeoItem.getOrAssignId(stack, serverLevel);
            stopTriggeredAnim(player, id, CONTROLLER, nowExtended ? "fold" : "unfold");
            triggerAnim(player, id, CONTROLLER, nowExtended ? "unfold" : "fold");

            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    nowExtended ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE,
                    SoundSource.PLAYERS, 1.05F, nowExtended ? 1.20F : 0.88F);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS, 0.70F, nowExtended ? 1.30F : 1.00F);

            Vec3 sparkPos = player.getEyePosition().add(player.getLookAngle().scale(0.85D)).subtract(0.0D, 0.25D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.CRIT, sparkPos.x, sparkPos.y, sparkPos.z,
                    8, 0.18D, 0.18D, 0.18D, 0.12D);
        }
        // Return CONSUME (never SUCCESS) so right-clicking never triggers an arm swing that hides the transform.
        return InteractionResultHolder.consume(stack);
    }

    // Fabric API 1.20.1 (FabricItem) hook: suppress vanilla re-equip bob when NBT/attributes toggle.
    public boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    // Forge 1.20.1 (IForgeItem) hook: suppress vanilla re-equip bob when NBT/attributes toggle.
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean hit = super.hurtEnemy(stack, target, attacker);
        if (!target.level().isClientSide() && target.isAlive()) {
            if (!isExtended(stack)) {
                BloodLossEffect.addBuildup(target, attacker);
                attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, false, true));
            } else if (attacker instanceof Player player && target.level() instanceof ServerLevel level) {
                performExtendedCleave(level, player, target);
            }
        }
        return hit;
    }

    @Override
    protected void applyTrait(LivingEntity target, LivingEntity attacker) {
        // Handled in hurtEnemy based on active trick form
    }

    private static void performExtendedCleave(ServerLevel level, Player player, LivingEntity primaryTarget) {
        AABB sweepBox = primaryTarget.getBoundingBox().inflate(2.2D, 0.8D, 2.2D);
        for (Entity entity : level.getEntities(player, sweepBox, Entity::isAlive)) {
            if (!(entity instanceof LivingEntity extra)
                    || extra == player
                    || extra == primaryTarget
                    || CombatHelper.isFriendly(player, extra)) {
                continue;
            }
            if (extra.distanceToSqr(primaryTarget) <= 2.6D * 2.6D) {
                extra.hurt(player.damageSources().playerAttack(player), 5.5F);
            }
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK,
                primaryTarget.getX(), primaryTarget.getY(0.55D), primaryTarget.getZ(),
                1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        boolean extended = isExtended(stack);
        tooltip.add(Component.translatable(
                extended
                        ? "weapon.soulscraft_tarnished_legacy.beasthunter_saif.form.extended"
                        : "weapon.soulscraft_tarnished_legacy.beasthunter_saif.form.folded"
        ).withStyle(extended ? ChatFormatting.AQUA : ChatFormatting.RED));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    // Fabric GeckoLib 4.8.4 hook
    @Override
    public void createRenderer(Consumer<Object> consumer) {
        consumer.accept(createItemRenderProvider());
    }

    // Fabric GeckoLib 4.8.4 only; resolved lazily because GeoItem.makeRenderer does not exist on Forge.
    @Override
    public Supplier<Object> getRenderProvider() {
        if (this.renderProvider == null) {
            this.renderProvider = GeoItem.makeRenderer(this);
        }
        return this.renderProvider;
    }

    // Forge 1.20.1 hook (matches Item#initializeClient(Consumer<IClientItemExtensions>) by erasure)
    public void initializeClient(Consumer<Object> consumer) {
        consumer.accept(createItemRenderProvider());
    }

    private Object createItemRenderProvider() {
        return ArmorRenderProviders.createItem(BeasthunterSaifRenderer::new);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, CONTROLLER, 2, state -> {
            ItemStack stack = state.getData(DataTickets.ITEMSTACK);
            return state.setAndContinue(isExtended(stack) ? OPEN_IDLE : CLOSED_IDLE);
        })
                .triggerableAnim("unfold", UNFOLD_ANIM)
                .triggerableAnim("fold", FOLD_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
