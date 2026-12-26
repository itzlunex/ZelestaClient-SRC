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
    public boolean canHit(AttackAura attackAura) {
        boolean flagx;
        if (isMovingForwardJump() && !mc.player.isOnGround() && RotationMathUtil.canCritEnvironment() && !RotationMathUtil.canCrit()) {
            flagx = true;
        } else {
            flagx = false;
        }

        boolean flag1;
        if (!flagx && attackAura.cursorOnTarget(mc.player.getYaw(), mc.player.getPitch())) {
            flag1 = true;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private static boolean isMovingForwardJump() {
        PlayerInput playerInput = mc.player.input.playerInput;
        boolean flagx;
        if (playerInput.forward() && playerInput.jump()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private static float pitchTo(Box boundingBox) {
        Vec3d eyePos = mc.player.getEyePos();
        return (float)(
            -Math.toDegrees(
                Math.atan2(
                    boundingBox.minY + boundingBox.getLengthY() * 0.85F - eyePos.y,
                    Math.hypot(boundingBox.getCenter().x - eyePos.x, boundingBox.getCenter().z - eyePos.z)
                )
            )
        );
    }

    @Override
    public boolean allowsAttack(AttackAura attackAura, LivingEntity target) {
        return this.neuroRotation.allowsAttack();
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
        if (!this.flag && NeuroManager.brain() == null) {
            this.flag = true;
            ChatUtil.addChatMessage(
                "§cNeuro: no trained brain yet. Use §f.neuro record§c, fight, §f.neuro stop§c, then §f.neuro train§c. A plain tracker is used until then."
            );
        }

        if (!isMovingForwardJump()) {
            this.neuroRotation.rotate(attackAura, target, isOutOfReach);
        } else {
            attackAura.aimPitch = pitchTo(target.getBoundingBox());
            this.predictRotation.onRotation(attackAura, target, predictedAimPoint, isOutOfReach);
        }
    }

    @Override
    public void onAttack() {
        this.neuroRotation.onAttack();
        this.predictRotation.onAttack();
    }
}
