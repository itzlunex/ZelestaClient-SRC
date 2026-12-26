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
    private int intValue = Integer.MIN_VALUE;
    private float floatValue6;
    private float floatValue7;
    private int intValue2;
    private long longValue;
    private Item item;
    private int intValue3 = -1;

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
        this.intValue3 = -1;
        this.floatValue = 0.0F;
        this.floatValue3 = 0.0F;
        this.longValue = 0L;
        this.intValue = Integer.MIN_VALUE;
    }

    public void stop() {
        if (this.meleeModel != null) {
            this.reset();
        }
    }

    public MeleeModel prepare(AbstractClientPlayerEntity var1, Hand var2) {
        MeleeSkin meleeskin = CosmeticsManager.equipped(CosmeticSlot.MELEE);
        if (meleeskin != null && var1 != null) {
            MeleeModel meleemodel = MeleeModels.get(meleeskin);
            if (meleemodel == null) {
                return null;
            } else {
                this.flag = true;
                if (meleemodel != this.meleeModel || !meleeskin.key().equals(this.text)) {
                    this.priv_fbp(meleeskin, meleemodel);
                } else if (this.priv_gbp(var1, var2)) {
                    this.priv_obp();
                }

                this.priv_lbp(var1, this.priv_wbp());
                this.priv_abq();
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

    private String priv_pbp(String var1) {
        String s = this.variant.suffix();
        if (this.meleeModel != null && !s.isEmpty()) {
            String s1 = var1 + s;
            return this.meleeModel.hasClip(s1) ? s1 : var1;
        } else {
            return var1;
        }
    }

    private void priv_ybp(String var1, float var2) {
        MeleeClip meleeclip = this.meleeModel.clip(var1);
        if (meleeclip != null) {
            this.priv_bbbp(this.floatValues, this.floatValues3, var2, true);
            this.meleeAnimator2.play(meleeclip, MeleeAnimator.Mode_fu.ONCE_STOP);
        }
    }

    private void priv_obp() {
        this.flag2 = false;
        this.flag3 = false;
        this.flag4 = false;
        this.meleeAnimator2.clear();
        this.meleeAnimator3.clear();
        this.floatValue = 0.0F;
        this.floatValue3 = 0.0F;
    }

    private boolean priv_gbp(AbstractClientPlayerEntity var1, Hand var2) {
        Item itemx = var1.getStackInHand(var2).getItem();
        int i = var2 == Hand.MAIN_HAND ? var1.getInventory().getSelectedSlot() : -1;
        if (itemx == this.item && i == this.intValue3) {
            return false;
        } else {
            this.item = itemx;
            this.intValue3 = i;
            return true;
        }
    }

    private float priv_wbp() {
        long i = System.nanoTime();
        if (this.longValue != 0L && !MinecraftClient.getInstance().isPaused()) {
            float f = (float)(i - this.longValue) / 1.0E9F;
            this.longValue = i;
            return Math.max(0.0F, Math.min(f, 0.25F));
        } else {
            this.longValue = i;
            return 0.0F;
        }
    }

    private void priv_mbp(AbstractClientPlayerEntity var1) {
        boolean flagx = var1.isSprinting() && this.meleeAnimator2.isStopped();
        if (!this.flag3) {
            if (flagx && this.meleeModel.hasClip(this.priv_pbp("run_start"))) {
                this.flag3 = true;
                this.flag4 = false;
                this.priv_aabp(this.priv_pbp("run_start"), MeleeAnimator.Mode_fu.ONCE_HOLD, 0.2F);
            }
        } else if (!flagx) {
            this.flag3 = false;
            this.flag4 = false;
            this.priv_aabp(this.priv_pbp("run_end"), MeleeAnimator.Mode_fu.ONCE_HOLD, 0.3F);
        } else {
            if (!this.flag4 && this.meleeAnimator3.isHolding()) {
                this.flag4 = true;
                this.floatValue5 = this.priv_nbp(var1);
                this.priv_aabp(this.priv_pbp("run"), MeleeAnimator.Mode_fu.LOOP, 0.2F);
            }

            if (this.flag4 && var1.isOnGround()) {
                float f = (this.priv_nbp(var1) - this.floatValue5) % 2.0F;
                if (f < 0.0F) {
                    f += 2.0F;
                }

                this.meleeAnimator3.setProgress(f / 2.0F);
            }
        }
    }

    private void priv_aabp(String var1, MeleeAnimator.Mode_fu var2, float var3) {
        MeleeClip meleeclip = this.meleeModel.clip(var1);
        if (meleeclip == null) {
            this.meleeAnimator3.clear();
        } else {
            this.priv_bbbp(this.floatValues2, this.floatValues4, var3, false);
            this.meleeAnimator3.play(meleeclip, var2);
        }
    }

    private float priv_nbp(AbstractClientPlayerEntity var1) {
        if (var1.age != this.intValue) {
            this.floatValue6 = var1.age == this.intValue + 1 ? this.floatValue7 : var1.distanceTraveled;
            this.floatValue7 = var1.distanceTraveled;
            this.intValue = var1.age;
        }

        return MathHelper.lerp(MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false), this.floatValue6, this.floatValue7);
    }

    private static void priv_tbq(float[] var0) {
        Arrays.fill(var0, 0.0F);

        for (int b0 = 0; b0 < var0.length; b0 += 9) {
            var0[b0 + 6] = 1.0F;
            var0[b0 + 7] = 1.0F;
            var0[b0 + 8] = 1.0F;
        }
    }

    private static void priv_bbq(float[] var0, float[] var1, float var2, float var3) {
        if (!(var3 <= 0.0F) && !(var2 <= 0.0F)) {
            float f = 1.0F - var2 / var3;

            for (int i = 0; i < var0.length; i++) {
                var0[i] = var1[i] + (var0[i] - var1[i]) * f;
            }
        }
    }

    private void priv_abq() {
        priv_tbq(this.floatValues);
        this.meleeAnimator.evaluate(this.floatValues);
        if (this.meleeAnimator2.isActive()) {
            this.meleeAnimator2.evaluate(this.floatValues);
        }

        priv_bbq(this.floatValues, this.floatValues3, this.floatValue, this.floatValue2);
        priv_tbq(this.floatValues2);
        if (this.meleeAnimator3.isActive()) {
            this.meleeAnimator3.evaluate(this.floatValues2);
        }

        priv_bbq(this.floatValues2, this.floatValues4, this.floatValue3, this.floatValue4);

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

    private void priv_lbp(AbstractClientPlayerEntity var1, float var2) {
        this.meleeAnimator.advance(var2);
        this.meleeAnimator2.advance(var2);
        this.meleeAnimator3.advance(var2);
        this.floatValue = Math.max(0.0F, this.floatValue - var2);
        this.floatValue3 = Math.max(0.0F, this.floatValue3 - var2);
        if (!this.flag2) {
            String s = this.priv_pbp("draw_1");
            boolean flagx = this.meleeModel.hasClip(s) && ThreadLocalRandom.current().nextBoolean();
            this.priv_ybp(flagx ? s : this.priv_pbp("draw"), 0.0F);
            this.flag2 = true;
        }

        this.priv_mbp(var1);
    }

    private void priv_bbbp(float[] var1, float[] var2, float var3, boolean var4) {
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

    private void priv_fbp(MeleeSkin var1, MeleeModel var2) {
        this.item = null;
        this.intValue3 = -1;
        this.meleeModel = var2;
        this.text = var1.key();
        int i = var2.boneCount();
        int j = i * 9;
        this.floatValues = new float[j];
        this.floatValues2 = new float[j];
        this.floatValues3 = new float[j];
        this.floatValues4 = new float[j];
        this.pose = new float[j];
        this.hidden = new boolean[i];
        List list = var1.variants;
        this.variant = list.isEmpty() ? MeleeSkin.Variant.DEFAULT : (MeleeSkin.Variant)list.get(ThreadLocalRandom.current().nextInt(list.size()));
        var2.markBranches(this.variant.hiddenBones(), this.hidden);
        this.priv_obp();
        this.meleeAnimator.play(var2.clip(this.priv_pbp("static_idle")), MeleeAnimator.Mode_fu.LOOP);
        this.longValue = 0L;
    }

    public void onInspect() {
        if (this.meleeModel != null && this.flag2) {
            String s = this.priv_pbp("inspect_1");
            boolean flagx = this.meleeModel.hasClip(s) && ThreadLocalRandom.current().nextBoolean();
            this.priv_ybp(flagx ? s : this.priv_pbp("inspect"), 0.2F);
        }
    }

    public static void resetAll() {
        MAIN.reset();
        OFF_HAND.reset();
    }

    public void onAttack(boolean var1) {
        if (this.meleeModel != null && this.flag2) {
            if (var1) {
                String s = this.priv_pbp("melee_" + (this.intValue2 + 1));
                this.intValue2 = (this.intValue2 + 1) % 2;
                this.priv_ybp(s, 0.2F);
            } else {
                this.priv_ybp(this.priv_pbp("melee_3"), 0.2F);
            }
        }
    }
}
