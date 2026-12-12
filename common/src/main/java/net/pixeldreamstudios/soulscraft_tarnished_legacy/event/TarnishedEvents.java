package net.pixeldreamstudios.soulscraft_tarnished_legacy.event;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.world.entity.player.Player;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.sets.BlackKnifeArmorItem;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.sets.MaleniaArmorItem;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.armor.sets.TarnishedArmorItem;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.shields.TarnishedShieldItem;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.BlackKnifeSkill;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.StarscourgeSkill;
import net.pixeldreamstudios.soulscraft_tarnished_legacy.item.weapons.WaterfowlDanceSkill;

public final class TarnishedEvents {
    private TarnishedEvents() {}

    public static void init() {
        TickEvent.SERVER_POST.register(server -> {
            StarscourgeSkill.tick(server);
            BlackKnifeSkill.tick(server);
            WaterfowlDanceSkill.tick(server);
        });
        LifecycleEvent.SERVER_STOPPED.register(server -> {
            StarscourgeSkill.clear();
            BlackKnifeSkill.clear();
            WaterfowlDanceSkill.clear();
            BlackKnifeArmorItem.clear();
            MaleniaArmorItem.clear();
        });
        PlayerEvent.PLAYER_QUIT.register(player -> {
            StarscourgeSkill.forget(player.getUUID());
            BlackKnifeSkill.forget(player.getUUID());
            WaterfowlDanceSkill.forget(player.getUUID());
            BlackKnifeArmorItem.forget(player.getUUID());
            MaleniaArmorItem.forget(player.getUUID());
        });

        TickEvent.PLAYER_POST.register(player -> {
            if (!player.level().isClientSide()) {
                TarnishedArmorItem.tickPlayer(player);
            }
        });

        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
            if (entity.level().isClientSide() || amount <= 0.0F) {
                return EventResult.pass();
            }

            if (entity instanceof Player player) {
                if (player.isDamageSourceBlocked(source)) {
                    if (player.getUseItem().getItem() instanceof TarnishedShieldItem shield) {
                        shield.onBlock(player, source, amount);
                    }
                    TarnishedArmorItem.onPlayerBlocked(player, source, amount);
                } else {
                    TarnishedArmorItem.onPlayerDamaged(player, source, amount);
                }
            }

            if (source.getEntity() instanceof Player attacker && attacker != entity) {
                TarnishedArmorItem.onPlayerAttacked(attacker, entity, source, amount);
            }
            return EventResult.pass();
        });
    }
}
