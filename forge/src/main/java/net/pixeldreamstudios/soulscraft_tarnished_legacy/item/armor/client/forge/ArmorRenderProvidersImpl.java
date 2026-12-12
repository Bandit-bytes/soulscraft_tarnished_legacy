package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.client.forge;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ForgeMod;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class ArmorRenderProvidersImpl {
    private ArmorRenderProvidersImpl() {}

    public static Object create(Supplier<GeoArmorRenderer<?>> rendererFactory) {
        return new IClientItemExtensions() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(
                    LivingEntity livingEntity,
                    ItemStack itemStack,
                    EquipmentSlot equipmentSlot,
                    HumanoidModel<?> original
            ) {
                if (this.renderer == null) {
                    this.renderer = rendererFactory.get();
                }

                this.renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
                return this.renderer;
            }
        };
    }

    public static Object createItem(Supplier<BlockEntityWithoutLevelRenderer> rendererFactory) {
        return new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = rendererFactory.get();
                }
                return this.renderer;
            }
        };
    }

    public static void addExtendedReachModifier(ItemStack stack, UUID modifierId, String name, double bonus) {
        stack.addAttributeModifier(
                ForgeMod.ENTITY_REACH.get(),
                new AttributeModifier(modifierId, name, bonus, AttributeModifier.Operation.ADDITION),
                EquipmentSlot.MAINHAND
        );
    }
}
