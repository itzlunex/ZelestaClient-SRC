package zelesta.hud.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import zelesta.topka.features.module.impl.combat.AttackAura;

@Environment(EnvType.CLIENT)
public final class TargetTracker {
    private static LivingEntity livingEntity;
    private static long lastAttackMillis;

    private TargetTracker() {
    }

    public static void register() {
        AttackEntityCallback.EVENT.register((AttackEntityCallback)(player, world, hand, entity, entityHit) -> {
            if (world.isClient() && entity instanceof LivingEntity living) {
                livingEntity = living;
                lastAttackMillis = System.currentTimeMillis();
            }

            return ActionResult.PASS;
        });
    }

    public static LivingEntity owner(long var0, boolean var2) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            livingEntity = null;
            return null;
        } else {
            if (livingEntity != null
                && (
                    livingEntity.isRemoved()
                        || livingEntity.getEntityWorld() != client.world
                        || System.currentTimeMillis() - lastAttackMillis > var0
                )) {
                livingEntity = null;
            }

            AttackAura attackAura = AttackAura.get();
            if (attackAura != null
                && attackAura.isEnabled()
                && AttackAura.target != null
                && AttackAura.target.isAlive()
                && !AttackAura.target.isRemoved()) {
                return AttackAura.target;
            } else if (livingEntity != null) {
                return livingEntity.isInvisibleTo(client.player) ? null : livingEntity;
            } else {
                return var2
                        && client.targetedEntity instanceof LivingEntity living
                        && living.isAlive()
                        && !living.isInvisibleTo(client.player)
                    ? living
                    : null;
            }
        }
    }

    public static long lastAttackMillis() {
        return lastAttackMillis;
    }
}
