package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.SoulsCraftTarnishedLegacy;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.effect.BloodLossEffect;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.client.BeasthunterSaifRenderer;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.util.CombatHelper;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class BeasthunterSaifItem extends TarnishedWeaponItem implements GeoItem {
    private static final String EXTENDED_KEY = "beasthunter_saif_extended";
    private static final String CONTROLLER = "transform";
    private static final int TRANSFORM_COOLDOWN_TICKS = 15;

    private static final ResourceLocation REACH_MODIFIER_ID =
            SoulsCraftTarnishedLegacy.resource("beasthunter_saif_extended_reach");

    private static final RawAnimation CLOSED_IDLE = RawAnimation.begin().thenLoop("closed_idle");
    private static final RawAnimation OPEN_IDLE = RawAnimation.begin().thenLoop("open_idle");
    private static final RawAnimation UNFOLD_ANIM = RawAnimation.begin().thenPlay("unfold");
    private static final RawAnimation FOLD_ANIM = RawAnimation.begin().thenPlay("fold");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public BeasthunterSaifItem(Tier tier, Properties properties) {
        super(tier, properties, "beasthunter_saif", "trick_weapon");
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    public static boolean isExtended(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBoolean(EXTENDED_KEY);
    }

    public static void setExtended(ItemStack stack, boolean extended) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(EXTENDED_KEY, extended));
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, attributesForState(extended));
    }

    public static ItemAttributeModifiers attributesForState(boolean extended) {
        double damage = extended ? 10.5D : 7.5D;   // +1 base = 11.5 extended / 8.5 folded
        double speed = extended ? -2.6D : -1.9D;   // 1.4/s sweeping extended vs 2.1/s swift folded
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speed, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                );
        if (extended) {
            builder.add(
                    Attributes.ENTITY_INTERACTION_RANGE,
                    new AttributeModifier(REACH_MODIFIER_ID, 1.25D, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND
            );
        }
        return builder.build();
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

    // Fabric API (FabricItem) hook: suppress vanilla re-equip bob when custom data / attributes toggle.
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    // NeoForge (IItemExtension) hook: suppress vanilla re-equip bob when custom data / attributes toggle.
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean hit = super.hurtEnemy(stack, target, attacker);
        if (!target.level().isClientSide() && target.isAlive()) {
            if (!isExtended(stack)) {
                // Folded Saif: rapid rush momentum + Blood Loss buildup
                BloodLossEffect.addBuildup(target, attacker);
                attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, false, true));
            } else if (attacker instanceof Player player && target.level() instanceof ServerLevel level) {
                // Extended Saif: wide sweeping cleave against nearby foes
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
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        boolean extended = isExtended(stack);
        tooltip.add(Component.translatable(
                extended
                        ? "weapon.soulscraft_tarnished_legacy.beasthunter_saif.form.extended"
                        : "weapon.soulscraft_tarnished_legacy.beasthunter_saif.form.folded"
        ).withStyle(extended ? ChatFormatting.AQUA : ChatFormatting.RED));
        super.appendHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private BeasthunterSaifRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new BeasthunterSaifRenderer();
                }
                return this.renderer;
            }
        });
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
