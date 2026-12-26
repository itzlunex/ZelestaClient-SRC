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
        AttackEntityCallback.EVENT.register((AttackEntityCallback)(var0, var1, var2, var3, var4) -> {
            if (var1.isClient() && var3 instanceof LivingEntity livingentity) {
                livingEntity = livingentity;
                lastAttackMillis = System.currentTimeMillis();
            }

            return ActionResult.PASS;
        });
    }

    public static LivingEntity owner(long var0, boolean var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.world == null) {
            livingEntity = null;
            return null;
        } else {
            if (livingEntity != null
                && (
                    livingEntity.isRemoved()
                        || livingEntity.getEntityWorld() != minecraftclient.world
                        || System.currentTimeMillis() - lastAttackMillis > var0
                )) {
                livingEntity = null;
            }

            AttackAura attackaura = AttackAura.get();
            if (attackaura != null
                && attackaura.isEnabled()
                && AttackAura.target != null
                && AttackAura.target.isAlive()
                && !AttackAura.target.isRemoved()) {
                return AttackAura.target;
            } else if (livingEntity != null) {
                return livingEntity.isInvisibleTo(minecraftclient.player) ? null : livingEntity;
            } else {
                return var2
                        && minecraftclient.targetedEntity instanceof LivingEntity livingentity
                        && livingentity.isAlive()
                        && !livingentity.isInvisibleTo(minecraftclient.player)
                    ? livingentity
                    : null;
            }
        }
    }

    public static long lastAttackMillis() {
        return lastAttackMillis;
    }
}
