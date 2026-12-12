package net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.client;

import net.minecraft.resources.ResourceLocation;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.SoulsCraftTarnishedLegacy;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.BeasthunterSaifItem;
import software.bernie.geckolib.model.GeoModel;

public final class BeasthunterSaifModel extends GeoModel<BeasthunterSaifItem> {
    private static final ResourceLocation MODEL =
            SoulsCraftTarnishedLegacy.resource("geo/item/beasthunter_saif.geo.json");
    private static final ResourceLocation TEXTURE =
            SoulsCraftTarnishedLegacy.resource("textures/item/beasthunter_saif.png");
    private static final ResourceLocation ANIMATIONS =
            SoulsCraftTarnishedLegacy.resource("animations/item/beasthunter_saif.animation.json");

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getModelResource(BeasthunterSaifItem animatable) {
        return MODEL;
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureResource(BeasthunterSaifItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(BeasthunterSaifItem animatable) {
        return ANIMATIONS;
    }
}
