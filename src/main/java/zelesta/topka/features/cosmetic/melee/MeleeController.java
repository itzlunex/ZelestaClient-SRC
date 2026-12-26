package zelesta.topka.features.cosmetic.melee;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.item.Item;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.topka.features.cosmetic.CosmeticSlot;
import zelesta.topka.features.cosmetic.CosmeticsManager;

@Environment(EnvType.CLIENT)
public final class MeleeController {
    public static final MeleeController MAIN = new MeleeController();
    public static final MeleeController OFF_HAND = new MeleeController();
    private static final float FLOAT_VALUE = 0.2F;
    private static final float FLOAT_VALUE_2 = 0.2F;
    private static final float FLOAT_VALUE_3 = 0.2F;
    private static final float FLOAT_VALUE_4 = 0.3F;
    private static final float FLOAT_VALUE_5 = 2.0F;
    private final MeleeAnimator meleeAnimator = new MeleeAnimator();
    private final MeleeAnimator meleeAnimator2 = new MeleeAnimator();
    private final MeleeAnimator meleeAnimator3 = new MeleeAnimator();
    private MeleeModel meleeModel;
    private String text;
    private boolean flag;
    private MeleeSkin.Variant variant = MeleeSkin.Variant.DEFAULT;
    private float[] floatValues = new float[0];
    private float[] floatValues2 = new float[0];
    private float[] floatValues3 = new float[0];
    private float[] floatValues4 = new float[0];
    private float[] pose = new float[0];
    private boolean[] hidden = new boolean[0];
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private boolean flag2;
    private boolean flag3;
    private boolean flag4;
    private float floatValue5;
    private int minValue = Integer.MIN_VALUE;
    private float distanceTraveled;
    private float distanceTraveled2;
    private int intValue2;
    private long lastTime;
    private Item item;
    private int selectedSlot = -1;

    private MeleeController() {
    }

    public void reset() {
        this.meleeModel = null;
        this.text = null;
        this.meleeAnimator.clear();
        this.meleeAnimator2.clear();
        this.meleeAnimator3.clear();
        this.flag2 = false;
        this.flag3 = false;
        this.flag4 = false;
        this.intValue2 = 0;
        this.item = null;
        this.selectedSlot = -1;
        this.floatValue = 0.0F;
        this.floatValue3 = 0.0F;
        this.lastTime = 0L;
        this.minValue = Integer.MIN_VALUE;
    }

    public void stop() {
        if (this.meleeModel != null) {
            this.reset();
        }
    }

    public MeleeModel prepare(AbstractClientPlayerEntity player, Hand offHand) {
        MeleeSkin meleeSkin = CosmeticsManager.equipped(CosmeticSlot.MELEE);
        if (meleeSkin != null && player != null) {
            MeleeModel meleeModel = MeleeModels.get(meleeSkin);
            if (meleeModel == null) {
                return null;
            } else {
                this.flag = true;
                if (meleeModel != this.meleeModel || !meleeSkin.key().equals(this.text)) {
                    this.equip(meleeSkin, meleeModel);
                } else if (this.hasHeldItemChanged(player, offHand)) {
                    this.resetState();
                }

                this.advance(player, this.frameDelta());
                this.evaluatePose();
                return this.meleeModel;
            }
        } else {
            return null;
        }
    }

    public boolean consumeRendered() {
        boolean flagx = this.flag;
        this.flag = false;
        return flagx;
    }

    public boolean[] hidden() {
        return this.hidden;
    }

    public float[] pose() {
        return this.pose;
    }

    private String withSuffix(String text) {
        String s = this.variant.suffix();
        if (this.meleeModel != null && !s.isEmpty()) {
            String s1 = text + s;
            return this.meleeModel.hasClip(s1) ? s1 : text;
        } else {
            return text;
        }
    }

    private void playMain(String text, float var2) {
        MeleeClip meleeClip = this.meleeModel.clip(text);
        if (meleeClip != null) {
            this.beginBlend(this.floatValues, this.floatValues3, var2, true);
            this.meleeAnimator2.play(meleeClip, MeleeAnimator.Mode_fu.ONCE_STOP);
        }
    }

    private void resetState() {
        this.flag2 = false;
        this.flag3 = false;
        this.flag4 = false;
        this.meleeAnimator2.clear();
        this.meleeAnimator3.clear();
        this.floatValue = 0.0F;
        this.floatValue3 = 0.0F;
    }

    private boolean hasHeldItemChanged(AbstractClientPlayerEntity player, Hand offHand) {
        Item item = player.getStackInHand(offHand).getItem();
        int selectedSlot = offHand == Hand.MAIN_HAND ? player.getInventory().getSelectedSlot() : -1;
        if (item == this.item && selectedSlot == this.selectedSlot) {
            return false;
        } else {
            this.item = item;
            this.selectedSlot = selectedSlot;
            return true;
        }
    }

    private float frameDelta() {
        long lastTime = System.nanoTime();
        if (this.lastTime != 0L && !MinecraftClient.getInstance().isPaused()) {
            float f = (float)(lastTime - this.lastTime) / 1.0E9F;
            this.lastTime = lastTime;
            return Math.max(0.0F, Math.min(f, 0.25F));
        } else {
            this.lastTime = lastTime;
            return 0.0F;
        }
    }

    private void updateMovement(AbstractClientPlayerEntity player) {
        boolean flagx = player.isSprinting() && this.meleeAnimator2.isStopped();
        if (!this.flag3) {
            if (flagx && this.meleeModel.hasClip(this.withSuffix("run_start"))) {
                this.flag3 = true;
                this.flag4 = false;
                this.playOverlay(this.withSuffix("run_start"), MeleeAnimator.Mode_fu.ONCE_HOLD, 0.2F);
            }
        } else if (!flagx) {
            this.flag3 = false;
            this.flag4 = false;
            this.playOverlay(this.withSuffix("run_end"), MeleeAnimator.Mode_fu.ONCE_HOLD, 0.3F);
        } else {
            if (!this.flag4 && this.meleeAnimator3.isHolding()) {
                this.flag4 = true;
                this.floatValue5 = this.updateDistance(player);
                this.playOverlay(this.withSuffix("run"), MeleeAnimator.Mode_fu.LOOP, 0.2F);
            }

            if (this.flag4 && player.isOnGround()) {
                float f = (this.updateDistance(player) - this.floatValue5) % 2.0F;
                if (f < 0.0F) {
                    f += 2.0F;
                }

                this.meleeAnimator3.setProgress(f / 2.0F);
            }
        }
    }

    private void playOverlay(String text, MeleeAnimator.Mode_fu onceHold, float var3) {
        MeleeClip meleeClip = this.meleeModel.clip(text);
        if (meleeClip == null) {
            this.meleeAnimator3.clear();
        } else {
            this.beginBlend(this.floatValues2, this.floatValues4, var3, false);
            this.meleeAnimator3.play(meleeClip, onceHold);
        }
    }

    private float updateDistance(AbstractClientPlayerEntity player) {
        if (player.age != this.minValue) {
            this.distanceTraveled = player.age == this.minValue + 1 ? this.distanceTraveled2 : player.distanceTraveled;
            this.distanceTraveled2 = player.distanceTraveled;
            this.minValue = player.age;
        }

        return MathHelper.lerp(MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false), this.distanceTraveled, this.distanceTraveled2);
    }

    private static void resetPose(float[] var0) {
        Arrays.fill(var0, 0.0F);

        for (int b0 = 0; b0 < var0.length; b0 += 9) {
            var0[b0 + 6] = 1.0F;
            var0[b0 + 7] = 1.0F;
            var0[b0 + 8] = 1.0F;
        }
    }

    private static void blendTowards(float[] var0, float[] var1, float var2, float var3) {
        if (!(var3 <= 0.0F) && !(var2 <= 0.0F)) {
            float f = 1.0F - var2 / var3;

            for (int i = 0; i < var0.length; i++) {
                var0[i] = var1[i] + (var0[i] - var1[i]) * f;
            }
        }
    }

    private void evaluatePose() {
        resetPose(this.floatValues);
        this.meleeAnimator.evaluate(this.floatValues);
        if (this.meleeAnimator2.isActive()) {
            this.meleeAnimator2.evaluate(this.floatValues);
        }

        blendTowards(this.floatValues, this.floatValues3, this.floatValue, this.floatValue2);
        resetPose(this.floatValues2);
        if (this.meleeAnimator3.isActive()) {
            this.meleeAnimator3.evaluate(this.floatValues2);
        }

        blendTowards(this.floatValues2, this.floatValues4, this.floatValue3, this.floatValue4);

        for (int b0 = 0; b0 < this.pose.length; b0 += 9) {
            for (int i = 0; i < 3; i++) {
                int j = b0 + i;
                int k = b0 + 3 + i;
                int l = b0 + 6 + i;
                this.pose[j] = this.floatValues[j] + this.floatValues2[j];
                this.pose[k] = this.floatValues[k] + this.floatValues2[k];
                this.pose[l] = this.floatValues[l] * this.floatValues2[l];
            }
        }
    }

    private void advance(AbstractClientPlayerEntity player, float frameDelta) {
        this.meleeAnimator.advance(frameDelta);
        this.meleeAnimator2.advance(frameDelta);
        this.meleeAnimator3.advance(frameDelta);
        this.floatValue = Math.max(0.0F, this.floatValue - frameDelta);
        this.floatValue3 = Math.max(0.0F, this.floatValue3 - frameDelta);
        if (!this.flag2) {
            String s = this.withSuffix("draw_1");
            boolean flagx = this.meleeModel.hasClip(s) && ThreadLocalRandom.current().nextBoolean();
            this.playMain(flagx ? s : this.withSuffix("draw"), 0.0F);
            this.flag2 = true;
        }

        this.updateMovement(player);
    }

    private void beginBlend(float[] var1, float[] var2, float var3, boolean var4) {
        float f = 0.0F;
        if (var3 > 0.0F) {
            System.arraycopy(var1, 0, var2, 0, var1.length);
            f = var3;
        }

        if (var4) {
            this.floatValue2 = var3;
            this.floatValue = f;
        } else {
            this.floatValue4 = var3;
            this.floatValue3 = f;
        }
    }

    private void equip(MeleeSkin meleeSkin, MeleeModel meleeModel) {
        this.item = null;
        this.selectedSlot = -1;
        this.meleeModel = meleeModel;
        this.text = meleeSkin.key();
        int boneCount = meleeModel.boneCount();
        int j = boneCount * 9;
        this.floatValues = new float[j];
        this.floatValues2 = new float[j];
        this.floatValues3 = new float[j];
        this.floatValues4 = new float[j];
        this.pose = new float[j];
        this.hidden = new boolean[boneCount];
        List variants = meleeSkin.variants;
        this.variant = variants.isEmpty() ? MeleeSkin.Variant.DEFAULT : (MeleeSkin.Variant)variants.get(ThreadLocalRandom.current().nextInt(variants.size()));
        meleeModel.markBranches(this.variant.hiddenBones(), this.hidden);
        this.resetState();
        this.meleeAnimator.play(meleeModel.clip(this.withSuffix("static_idle")), MeleeAnimator.Mode_fu.LOOP);
        this.lastTime = 0L;
    }

    public void onInspect() {
        if (this.meleeModel != null && this.flag2) {
            String s = this.withSuffix("inspect_1");
            boolean flagx = this.meleeModel.hasClip(s) && ThreadLocalRandom.current().nextBoolean();
            this.playMain(flagx ? s : this.withSuffix("inspect"), 0.2F);
        }
    }

    public static void resetAll() {
        MAIN.reset();
        OFF_HAND.reset();
    }

    public void onAttack(boolean var1) {
        if (this.meleeModel != null && this.flag2) {
            if (var1) {
                String s = this.withSuffix("melee_" + (this.intValue2 + 1));
                this.intValue2 = (this.intValue2 + 1) % 2;
                this.playMain(s, 0.2F);
            } else {
                this.playMain(this.withSuffix("melee_3"), 0.2F);
            }
        }
    }
}
