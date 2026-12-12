package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.client;

import dev.architectury.injectables.annotations.ExpectPlatform;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * GeckoLib for 1.20.1 hooks armor/item renderers differently per loader: Fabric uses its own
 * {@code RenderProvider}, Forge uses {@code IClientItemExtensions}. Each loader supplies the matching object.
 */
public final class ArmorRenderProviders {
    private ArmorRenderProviders() {}

    @ExpectPlatform
    public static Object create(Supplier<GeoArmorRenderer<?>> rendererFactory) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static Object createItem(Supplier<BlockEntityWithoutLevelRenderer> rendererFactory) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void addExtendedReachModifier(ItemStack stack, UUID modifierId, String name, double bonus) {
        throw new AssertionError();
    }
}
