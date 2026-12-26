package zelesta.topka.features.module.impl.combat.aura.neuro;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.features.module.impl.combat.aura.rotation.AuraRotation;
import zelesta.topka.features.module.impl.combat.aura.rotation.PredictRotation;
import zelesta.topka.other.utils.math.RotationMathUtil;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class NeuroController implements AuraRotation {
    private final NeuroRotation neuroRotation = new NeuroRotation();
    private final PredictRotation predictRotation = new PredictRotation();
    private boolean flag;

    @Override
    public void reset() {
        this.neuroRotation.reset();
        this.predictRotation.reset();
        this.flag = false;
    }

    @Override
    public boolean canHit(AttackAura var1) {
        boolean flagx;
        if (priv_wen() && !mc.player.isOnGround() && RotationMathUtil.canCritEnvironment() && !RotationMathUtil.canCrit()) {
            flagx = true;
        } else {
            flagx = false;
        }

        boolean flag1;
        if (!flagx && var1.cursorOnTarget(mc.player.getYaw(), mc.player.getPitch())) {
            flag1 = true;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private static boolean priv_wen() {
        PlayerInput playerinput = mc.player.input.playerInput;
        boolean flagx;
        if (playerinput.forward() && playerinput.jump()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private static float priv_len(Box var0) {
        Vec3d vec3d = mc.player.getEyePos();
        return (float)(
            -Math.toDegrees(
                Math.atan2(
                    var0.minY + var0.getLengthY() * 0.85F - vec3d.y,
                    Math.hypot(var0.getCenter().x - vec3d.x, var0.getCenter().z - vec3d.z)
                )
            )
        );
    }

    @Override
    public boolean allowsAttack(AttackAura var1, LivingEntity var2) {
        return this.neuroRotation.allowsAttack();
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        if (!this.flag && NeuroManager.brain() == null) {
            this.flag = true;
            ChatUtil.addChatMessage(
                "§cNeuro: no trained brain yet. Use §f.neuro record§c, fight, §f.neuro stop§c, then §f.neuro train§c. A plain tracker is used until then."
            );
        }

        if (!priv_wen()) {
            this.neuroRotation.rotate(var1, var2, var4);
        } else {
            var1.aimPitch = priv_len(var2.getBoundingBox());
            this.predictRotation.onRotation(var1, var2, var3, var4);
        }
    }

    @Override
    public void onAttack() {
        this.neuroRotation.onAttack();
        this.predictRotation.onAttack();
    }
}
