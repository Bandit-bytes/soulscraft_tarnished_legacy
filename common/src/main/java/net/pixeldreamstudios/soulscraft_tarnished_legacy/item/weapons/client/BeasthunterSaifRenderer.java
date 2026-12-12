package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.BeasthunterSaifItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class BeasthunterSaifRenderer extends GeoItemRenderer<BeasthunterSaifItem> {
    public BeasthunterSaifRenderer() {
        super(new BeasthunterSaifModel());
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            BeasthunterSaifItem animatable,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            float red,
            float green,
            float blue,
            float alpha
    ) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
        if (!isReRender
                && (this.renderPerspective == ItemDisplayContext.GUI || this.renderPerspective == ItemDisplayContext.FIXED)
                && BeasthunterSaifItem.isExtended(this.currentItemStack)) {
            // Re-center and fit the unfolded blade neatly inside the 16x16 inventory/item-frame slot.
            poseStack.translate(0.0F, -0.4623F, -0.3476F);
            poseStack.scale(0.646F, 0.646F, 0.646F);
        }
    }
}
