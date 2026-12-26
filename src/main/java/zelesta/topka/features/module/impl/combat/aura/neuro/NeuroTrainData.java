package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.IntConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NeuroTrainData {
    public static final int WINDOW = 48;
    public static final int BURN_IN = 8;
    private static final int INT_VALUE = 24;
    private static final int INT_VALUE_2 = 192;
    private static final int INT_VALUE_3 = 24;
    private static final int INT_VALUE_4 = 6;
    private static final float FLOAT_VALUE = 1.0F;
    private static final float FLOAT_VALUE_2 = 0.06666667F;
    private static final float FLOAT_VALUE_3 = 30.0F;
    private static final double DOUBLE_VALUE = 0.05;
    private static final double DOUBLE_VALUE_2 = 0.9;
    private static final float FLOAT_VALUE_4 = 8.0F;
    private static final float FLOAT_VALUE_5 = 3.0F;
    private static final float FLOAT_VALUE_6 = 0.7F;
    private static final float FLOAT_VALUE_7 = 120.0F;
    private static final float FLOAT_VALUE_8 = 60.0F;
    private static final float FLOAT_VALUE_9 = 0.9F;
    private static final double DOUBLE_VALUE_3 = 3.6;
    private static final float FLOAT_VALUE_10 = 2.0F;
    private static final int INT_VALUE_5 = 4;
    private static final float FLOAT_VALUE_11 = 1.1F;
    private static final float FLOAT_VALUE_12 = 0.995F;
    private static final float FLOAT_VALUE_13 = 0.9F;
    public final List<NeuroTrainData.Train> train = new ArrayList<>();
    public final List<NeuroTrainData.Train> validation = new ArrayList<>();
    public final List<List<NeuroFrame>> validationBlocks = new ArrayList<>();
    private final List<Float> list = new ArrayList<>();
    private final List<Float> list2 = new ArrayList<>();
    private final List<Float> list3 = new ArrayList<>();
    private final List<Float> list4 = new ArrayList<>();
    private final List<Float> list5 = new ArrayList<>();
    private final NeuroFeatures neuroFeatures = new NeuroFeatures();
    private final Random random;
    public int frames;
    public int attacks;
    private int intValue;
    private float floatValue;
    private float floatValue2;

    private NeuroTrainData(long var1) {
        this.random = new Random(var1);
    }

    public void scale(Zhq var1) {
        for (List<NeuroTrainData.Train> listx : List.of(this.train, this.validation)) {
            for (NeuroTrainData.Train neurotraindata$train : listx) {
                for (int i = 0; i < neurotraindata$train.length; i++) {
                    int j = i * 54;
                    var1.applyInto(neurotraindata$train.inputs, j, neurotraindata$train.inputs, j);
                }
            }
        }
    }

    public static NeuroTrainData build(List<NeuroRecord> var0, long var1, IntConsumer var3) {
        NeuroTrainData neurotraindata = new NeuroTrainData(var1);
        ArrayList<List<NeuroFrame>> arraylist = new ArrayList<>();

        for (int i = 0; i < var0.size(); i++) {
            var3.accept(i);
            ArrayList<NeuroFrame> arraylist1 = new ArrayList<>();

            for (NeuroFrame neuroframe : var0.get(i).frames()) {
                if (!arraylist1.isEmpty() && !continues(arraylist1.get(arraylist1.size() - 1), neuroframe)) {
                    neurotraindata.priv_yeh(arraylist1, arraylist);
                    arraylist1 = new ArrayList<>();
                }

                arraylist1.add(neuroframe);
            }

            neurotraindata.priv_yeh(arraylist1, arraylist);
        }

        neurotraindata.priv_aaeh(arraylist);

        for (List<NeuroFrame> list1 : arraylist) {
            List<NeuroFrame> list3x = list1.stream().map(NeuroFrame::mirrored).toList();

            for (List<NeuroFrame> listx : List.of(list1, list3x)) {
                neurotraindata.priv_aei(listx, null, neurotraindata.train);
                if (neurotraindata.random.nextFloat() < 1.0F) {
                    neurotraindata.priv_aei(listx, neurotraindata.priv_bbeh(listx.size()), neurotraindata.train);
                }
            }
        }

        for (List list2x : neurotraindata.validationBlocks) {
            neurotraindata.priv_aei(list2x, null, neurotraindata.validation);
        }

        return neurotraindata;
    }

    public Fqwa.Vzc style(float var1) {
        Fqwa.Vzc fqwa$vzc = Fqwa.DEFAULT_STYLE;
        return new Fqwa.Vzc(
            Math.clamp(priv_hei(this.list, 0.995F, fqwa$vzc.yawPeak()), 4.0F, 60.0F),
            Math.clamp(priv_hei(this.list2, 0.995F, fqwa$vzc.pitchPeak()), 2.0F, 40.0F),
            Math.clamp(priv_hei(this.list3, 0.995F, fqwa$vzc.yawAccel()), 2.0F, 50.0F),
            Math.clamp(priv_hei(this.list4, 0.995F, fqwa$vzc.pitchAccel()), 1.0F, 35.0F),
            this.floatValue,
            this.floatValue2,
            var1,
            (int)Math.clamp(Math.ceil((double)priv_hei(this.list5, 0.9F, (float)fqwa$vzc.maxAttackDelay())), 1.0, 5.0)
        );
    }

    private void priv_aaeh(List<List<NeuroFrame>> var1) {
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;

        for (List listx : var1) {
            this.neuroFeatures.reset();

            for (int i = 0; i + 1 < listx.size(); i++) {
                NeuroFrame neuroframe = (NeuroFrame)listx.get(i);
                NeuroFrame neuroframe1 = (NeuroFrame)listx.get(i + 1);
                this.neuroFeatures.observe(neuroframe);
                this.neuroFeatures.policyInputs();
                float f = this.neuroFeatures.errorYaw();
                float f1 = this.neuroFeatures.errorPitch();
                float f2 = NeuroFeatures.wrap(neuroframe1.yaw() - neuroframe.yaw());
                float f3 = neuroframe1.pitch() - neuroframe.pitch();
                if (!(Math.abs(f) > 30.0F) && !(Math.abs(f1) > 30.0F) && !(Math.abs(f2) > 120.0F) && !(Math.abs(f3) > 60.0F)) {
                    d0 += (double)(f * f2);
                    d1 += (double)(f * f);
                    d2 += (double)(f1 * f3);
                    d3 += (double)(f1 * f1);
                }
            }
        }

        Fqwa.Vzc fqwa$vzc = Fqwa.DEFAULT_STYLE;
        this.floatValue = d1 > 0.0 ? (float)Math.clamp(d0 / d1, 0.05, 0.9) : fqwa$vzc.yawGain();
        this.floatValue2 = d3 > 0.0 ? (float)Math.clamp(d2 / d3, 0.05, 0.9) : fqwa$vzc.pitchGain();
    }

    public static double reach(NeuroFrame var0) {
        double d0 = var0.targetX() - var0.playerX();
        double d1 = var0.targetZ() - var0.playerZ();
        double d2 = var0.targetY() + (double)var0.targetHeight() * 0.5 - (var0.playerY() + (double)var0.eyeHeight());
        return Math.sqrt(d0 * d0 + d2 * d2 + d1 * d1);
    }

    public Zhq fitScaler() {
        int i = 0;

        for (NeuroTrainData.Train neurotraindata$train : this.train) {
            i += neurotraindata$train.length;
        }

        float[] afloat = new float[i * 54];
        int j = 0;

        for (NeuroTrainData.Train neurotraindata$train1 : this.train) {
            System.arraycopy(neurotraindata$train1.inputs, 0, afloat, j, neurotraindata$train1.length * 54);
            j += neurotraindata$train1.length * 54;
        }

        return Zhq.fit(afloat, i, 54);
    }

    private void priv_cei(List<NeuroFrame> var1) {
        float f = 0.0F;
        float f1 = 0.0F;
        int i = 0;

        for (int j = 0; j + 1 < var1.size(); j++) {
            NeuroFrame neuroframe = var1.get(j);
            NeuroFrame neuroframe1 = var1.get(j + 1);
            float f2 = NeuroFeatures.wrap(neuroframe1.yaw() - neuroframe.yaw());
            float f3 = neuroframe1.pitch() - neuroframe.pitch();
            if (Math.abs(f2) <= 120.0F && Math.abs(f3) <= 60.0F) {
                this.list.add(Math.abs(f2));
                this.list2.add(Math.abs(f3));
                if (j > 0) {
                    this.list3.add(Math.abs(f2 - f));
                    this.list4.add(Math.abs(f3 - f1));
                }
            }

            f = f2;
            f1 = f3;
            boolean flag = NeuroFeatures.rayHit(neuroframe) != null && neuroframe.cooldown() >= 0.9F && reach(neuroframe) <= 3.6;
            if (!flag) {
                i = 0;
            } else if (neuroframe1.has(256)) {
                this.list5.add((float)i);
                i = 0;
            } else {
                i++;
            }
        }
    }

    private float[][] priv_bbeh(int var1) {
        float[][] afloat = new float[var1][2];
        float f = 0.0F;
        float f1 = 0.0F;

        for (int i = 0; i < var1; i++) {
            if (i >= 8 && this.random.nextFloat() < 0.06666667F) {
                f += (float)this.random.nextGaussian() * 8.0F;
                f1 += (float)this.random.nextGaussian() * 3.0F;
            }

            afloat[i][0] = f;
            afloat[i][1] = f1;
            f *= 0.7F;
            f1 *= 0.7F;
        }

        return afloat;
    }

    private static float priv_hei(List<Float> var0, float var1, float var2) {
        if (var0.isEmpty()) {
            return var2;
        } else {
            float[] afloat = new float[var0.size()];

            for (int i = 0; i < afloat.length; i++) {
                afloat[i] = var0.get(i);
            }

            Arrays.sort(afloat);
            return afloat[Math.min(afloat.length - 1, (int)((float)afloat.length * var1))];
        }
    }

    private void priv_yeh(List<NeuroFrame> var1, List<List<NeuroFrame>> var2) {
        if (var1.size() >= 24) {
            for (NeuroFrame neuroframe : var1) {
                this.frames++;
                if (neuroframe.has(256)) {
                    this.attacks++;
                }
            }

            for (int short1 = 0; short1 < var1.size(); short1 += 192) {
                List listx = var1.subList(short1, Math.min(var1.size(), short1 + 192));
                if (listx.size() >= 24) {
                    if (Math.floorMod(this.intValue++ * 7 + 3, 6) == 0) {
                        this.validationBlocks.add(listx);
                    } else {
                        this.priv_cei(listx);
                        var2.add(listx);
                    }
                }
            }
        }
    }

    private NeuroFrame priv_tei(List<NeuroFrame> var1, float[][] var2, int var3) {
        NeuroFrame neuroframe = var1.get(var3);
        return var2 == null
            ? neuroframe
            : neuroframe.withRotation(neuroframe.yaw() + var2[var3][0], Math.clamp(neuroframe.pitch() + var2[var3][1], -90.0F, 90.0F));
    }

    public static boolean continues(NeuroFrame var0, NeuroFrame var1) {
        int i = var1.tick() - var0.tick();
        return i >= 1 && i <= 2 && var1.targetId() == var0.targetId();
    }

    private void priv_bei(List<NeuroFrame> var1, float[][] var2, float[] var3, int var4, NeuroTrainData.Train var5, int var6) {
        NeuroFrame neuroframe = var1.get(var4);
        NeuroFrame neuroframe1 = var4 + 1 < var1.size() ? var1.get(var4 + 1) : null;
        if (neuroframe1 != null) {
            float f = NeuroFeatures.wrap(neuroframe1.yaw() - neuroframe.yaw());
            float f1 = neuroframe1.pitch() - neuroframe.pitch();
            if (var2 != null) {
                f -= 0.3F * var2[var4][0];
                f1 -= 0.3F * var2[var4][1];
            }

            if (Math.abs(f) <= 120.0F && Math.abs(f1) <= 60.0F) {
                var5.steps[var6 * 2] = NeuroFeatures.squash(f - this.floatValue * var3[0]);
                var5.steps[var6 * 2 + 1] = NeuroFeatures.squash(f1 - this.floatValue2 * var3[1]);
                var5.stepWeights[var6] = priv_jei(var1, var4) ? 2.0F : 1.0F;
            }

            if (var2 == null) {
                float[] afloat = NeuroFeatures.rayHit(neuroframe);
                if (afloat != null) {
                    var5.aims[var6 * 2] = afloat[0];
                    var5.aims[var6 * 2 + 1] = Math.clamp(afloat[1], 0.0F, 1.1F);
                    var5.aimMask[var6] = 1.0F;
                }

                if (afloat != null && neuroframe.cooldown() >= 0.9F && reach(neuroframe) <= 3.6) {
                    var5.attacks[var6] = neuroframe1.has(256) ? 1.0F : 0.0F;
                    var5.attackMask[var6] = 1.0F;
                }
            }
        }
    }

    private static boolean priv_jei(List<NeuroFrame> var0, int var1) {
        for (int i = 1; i <= 4 && var1 + i < var0.size(); i++) {
            if (var0.get(var1 + i).has(256)) {
                return true;
            }
        }

        return false;
    }

    private void priv_aei(List<NeuroFrame> var1, float[][] var2, List<NeuroTrainData.Train> var3) {
        int i = var1.size();
        float[][] afloat = new float[i][];
        float[][] afloat1 = new float[i][];
        this.neuroFeatures.reset();

        for (int j = 0; j < i; j++) {
            NeuroFrame neuroframe = this.priv_tei(var1, var2, j);
            this.neuroFeatures.observe(neuroframe);
            afloat[j] = this.neuroFeatures.policyInputs();
            afloat1[j] = new float[]{this.neuroFeatures.errorYaw(), this.neuroFeatures.errorPitch()};
        }

        for (int b0 = 0; b0 + 24 <= i; b0 += 24) {
            NeuroTrainData.Train neurotraindata$train = new NeuroTrainData.Train();
            neurotraindata$train.length = Math.min(48, i - b0);

            for (int k = 0; k < neurotraindata$train.length; k++) {
                int l = b0 + k;
                System.arraycopy(afloat[l], 0, neurotraindata$train.inputs, k * 54, 54);
                this.priv_bei(var1, var2, afloat1[l], l, neurotraindata$train, k);
            }

            var3.add(neurotraindata$train);
            if (b0 + 48 >= i) {
                break;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Train {
        public final float[] inputs = new float[2592];
        public final float[] steps = new float[96];
        public final float[] stepWeights = new float[48];
        public final float[] aims = new float[96];
        public final float[] aimMask = new float[48];
        public final float[] attacks = new float[48];
        public final float[] attackMask = new float[48];
        public int length;
    }
}
