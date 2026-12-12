package net.pixeldreamstudios.soulscraft_tarnished_legacy.neoforge.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.BeasthunterSaifItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents vanilla's first-person item-use drop animation from hiding the Saw Cleaver's hinge transform.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "itemUsed", at = @At("HEAD"), cancellable = true)
    private void soulscraft_tarnished_legacy$keepTrickWeaponRaised(InteractionHand hand, CallbackInfo ci) {
        LocalPlayer player = this.minecraft.player;
        if (player != null && player.getItemInHand(hand).getItem() instanceof BeasthunterSaifItem) {
            ci.cancel();
        }
    }
}
