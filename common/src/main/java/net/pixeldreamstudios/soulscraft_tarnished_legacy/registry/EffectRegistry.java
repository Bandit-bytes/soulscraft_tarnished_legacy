package net.pixeldreamstudios.soulscraft_tarnished_legacy.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.SoulsCraftTarnishedLegacy;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.effect.BloodLossEffect;

public final class EffectRegistry {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(SoulsCraftTarnishedLegacy.MOD_ID, Registries.MOB_EFFECT);

    public static final RegistrySupplier<MobEffect> BLOOD_LOSS =
            EFFECTS.register("blood_loss", BloodLossEffect::new);

    private EffectRegistry() {}

    /**
     * The registry's own holder for Blood Loss. Use this instead of {@link #BLOOD_LOSS} wherever a
     * {@code Holder<MobEffect>} is needed: Architectury's RegistrySupplier implements Holder but is not a
     * {@code Holder.Reference}, so the vanilla effect codec refuses to save it ("Unregistered holder") and
     * it doesn't match the holders entities load from NBT.
     */
    public static Holder<MobEffect> bloodLoss() {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(BLOOD_LOSS.get());
    }

    public static void init() {
        EFFECTS.register();
    }
}
