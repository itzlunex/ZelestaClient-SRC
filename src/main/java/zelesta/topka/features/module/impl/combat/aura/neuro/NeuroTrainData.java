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
    private float yawGain;
    private float pitchGain;

    private NeuroTrainData(long now) {
        this.random = new Random(now);
    }

    public void scale(Zhq scaler) {
        for (List<NeuroTrainData.Train> list : List.of(this.train, this.validation)) {
            for (NeuroTrainData.Train train : list) {
                for (int i = 0; i < train.length; i++) {
                    int j = i * 54;
                    scaler.applyInto(train.inputs, j, train.inputs, j);
                }
            }
        }
    }

    public static NeuroTrainData build(List<NeuroRecord> records, long now, IntConsumer intConsumer) {
        NeuroTrainData neuroTrainData = new NeuroTrainData(now);
        ArrayList<List<NeuroFrame>> list = new ArrayList<>();

        for (int i = 0; i < records.size(); i++) {
            intConsumer.accept(i);
            ArrayList<NeuroFrame> list2 = new ArrayList<>();

            for (NeuroFrame neuroFrame : records.get(i).frames()) {
                if (!list2.isEmpty() && !continues(list2.get(list2.size() - 1), neuroFrame)) {
                    neuroTrainData.addRecording(list2, list);
                    list2 = new ArrayList<>();
                }

                list2.add(neuroFrame);
            }

            neuroTrainData.addRecording(list2, list);
        }

        neuroTrainData.computeScaler(list);

        for (List<NeuroFrame> list2 : list) {
            List<NeuroFrame> list3 = list2.stream().map(NeuroFrame::mirrored).toList();

            for (List<NeuroFrame> validationBlock : List.of(list2, list3)) {
                neuroTrainData.buildSequence(validationBlock, null, neuroTrainData.train);
                if (neuroTrainData.random.nextFloat() < 1.0F) {
                    neuroTrainData.buildSequence(validationBlock, neuroTrainData.createAugmentation(validationBlock.size()), neuroTrainData.train);
                }
            }
        }

        for (List validationBlock : neuroTrainData.validationBlocks) {
            neuroTrainData.buildSequence(validationBlock, null, neuroTrainData.validation);
        }

        return neuroTrainData;
    }

    public Fqwa.Vzc style(float noiseCorrelation) {
        Fqwa.Vzc defaultStyle = Fqwa.DEFAULT_STYLE;
        return new Fqwa.Vzc(
            Math.clamp(percentile(this.list, 0.995F, defaultStyle.yawPeak()), 4.0F, 60.0F),
            Math.clamp(percentile(this.list2, 0.995F, defaultStyle.pitchPeak()), 2.0F, 40.0F),
            Math.clamp(percentile(this.list3, 0.995F, defaultStyle.yawAccel()), 2.0F, 50.0F),
            Math.clamp(percentile(this.list4, 0.995F, defaultStyle.pitchAccel()), 1.0F, 35.0F),
            this.yawGain,
            this.pitchGain,
            noiseCorrelation,
            (int)Math.clamp(Math.ceil((double)percentile(this.list5, 0.9F, (float)defaultStyle.maxAttackDelay())), 1.0, 5.0)
        );
    }

    private void computeScaler(List<List<NeuroFrame>> list) {
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;

        for (List list2 : list) {
            this.neuroFeatures.reset();

            for (int i = 0; i + 1 < list2.size(); i++) {
                NeuroFrame neuroFrame = (NeuroFrame)list2.get(i);
                NeuroFrame neuroFrame2 = (NeuroFrame)list2.get(i + 1);
                this.neuroFeatures.observe(neuroFrame);
                this.neuroFeatures.policyInputs();
                float errorYaw = this.neuroFeatures.errorYaw();
                float errorPitch = this.neuroFeatures.errorPitch();
                float f2 = NeuroFeatures.wrap(neuroFrame2.yaw() - neuroFrame.yaw());
                float f3 = neuroFrame2.pitch() - neuroFrame.pitch();
                if (!(Math.abs(errorYaw) > 30.0F) && !(Math.abs(errorPitch) > 30.0F) && !(Math.abs(f2) > 120.0F) && !(Math.abs(f3) > 60.0F)) {
                    d0 += (double)(errorYaw * f2);
                    d1 += (double)(errorYaw * errorYaw);
                    d2 += (double)(errorPitch * f3);
                    d3 += (double)(errorPitch * errorPitch);
                }
            }
        }

        Fqwa.Vzc defaultStyle = Fqwa.DEFAULT_STYLE;
        this.yawGain = d1 > 0.0 ? (float)Math.clamp(d0 / d1, 0.05, 0.9) : defaultStyle.yawGain();
        this.pitchGain = d3 > 0.0 ? (float)Math.clamp(d2 / d3, 0.05, 0.9) : defaultStyle.pitchGain();
    }

    public static double reach(NeuroFrame neuroFrame) {
        double d0 = neuroFrame.targetX() - neuroFrame.playerX();
        double d1 = neuroFrame.targetZ() - neuroFrame.playerZ();
        double d2 = neuroFrame.targetY() + (double)neuroFrame.targetHeight() * 0.5 - (neuroFrame.playerY() + (double)neuroFrame.eyeHeight());
        return Math.sqrt(d0 * d0 + d2 * d2 + d1 * d1);
    }

    public Zhq fitScaler() {
        int i = 0;

        for (NeuroTrainData.Train train : this.train) {
            i += train.length;
        }

        float[] afloat = new float[i * 54];
        int j = 0;

        for (NeuroTrainData.Train train : this.train) {
            System.arraycopy(train.inputs, 0, afloat, j, train.length * 54);
            j += train.length * 54;
        }

        return Zhq.fit(afloat, i, 54);
    }

    private void computeStyle(List<NeuroFrame> list) {
        float f = 0.0F;
        float f1 = 0.0F;
        int i = 0;

        for (int j = 0; j + 1 < list.size(); j++) {
            NeuroFrame neuroFrame = list.get(j);
            NeuroFrame neuroFrame2 = list.get(j + 1);
            float f2 = NeuroFeatures.wrap(neuroFrame2.yaw() - neuroFrame.yaw());
            float f3 = neuroFrame2.pitch() - neuroFrame.pitch();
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
            boolean flag = NeuroFeatures.rayHit(neuroFrame) != null && neuroFrame.cooldown() >= 0.9F && reach(neuroFrame) <= 3.6;
            if (!flag) {
                i = 0;
            } else if (neuroFrame2.has(256)) {
                this.list5.add((float)i);
                i = 0;
            } else {
                i++;
            }
        }
    }

    private float[][] createAugmentation(int validationBlockSize) {
        float[][] afloat = new float[validationBlockSize][2];
        float f = 0.0F;
        float f1 = 0.0F;

        for (int i = 0; i < validationBlockSize; i++) {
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

    private static float percentile(List<Float> list, float var1, float var2) {
        if (list.isEmpty()) {
            return var2;
        } else {
            float[] afloat = new float[list.size()];

            for (int i = 0; i < afloat.length; i++) {
                afloat[i] = list.get(i);
            }

            Arrays.sort(afloat);
            return afloat[Math.min(afloat.length - 1, (int)((float)afloat.length * var1))];
        }
    }

    private void addRecording(List<NeuroFrame> list, List<List<NeuroFrame>> list2) {
        if (list.size() >= 24) {
            for (NeuroFrame neuroFrame : list) {
                this.frames++;
                if (neuroFrame.has(256)) {
                    this.attacks++;
                }
            }

            for (int short1 = 0; short1 < list.size(); short1 += 192) {
                List list3 = list.subList(short1, Math.min(list.size(), short1 + 192));
                if (list3.size() >= 24) {
                    if (Math.floorMod(this.intValue++ * 7 + 3, 6) == 0) {
                        this.validationBlocks.add(list3);
                    } else {
                        this.computeStyle(list3);
                        list2.add(list3);
                    }
                }
            }
        }
    }

    private NeuroFrame frameAt(List<NeuroFrame> validationBlock, float[][] augmentation, int var3) {
        NeuroFrame neuroFrame = validationBlock.get(var3);
        return augmentation == null
            ? neuroFrame
            : neuroFrame.withRotation(neuroFrame.yaw() + augmentation[var3][0], Math.clamp(neuroFrame.pitch() + augmentation[var3][1], -90.0F, 90.0F));
    }

    public static boolean continues(NeuroFrame neuroFrame, NeuroFrame neuroFrame2) {
        int i = neuroFrame2.tick() - neuroFrame.tick();
        return i >= 1 && i <= 2 && neuroFrame2.targetId() == neuroFrame.targetId();
    }

    private void fillTargets(List<NeuroFrame> validationBlock, float[][] augmentation, float[] var3, int var4, NeuroTrainData.Train train, int var6) {
        NeuroFrame neuroFrame = validationBlock.get(var4);
        NeuroFrame neuroFrame2 = var4 + 1 < validationBlock.size() ? validationBlock.get(var4 + 1) : null;
        if (neuroFrame2 != null) {
            float f = NeuroFeatures.wrap(neuroFrame2.yaw() - neuroFrame.yaw());
            float f1 = neuroFrame2.pitch() - neuroFrame.pitch();
            if (augmentation != null) {
                f -= 0.3F * augmentation[var4][0];
                f1 -= 0.3F * augmentation[var4][1];
            }

            if (Math.abs(f) <= 120.0F && Math.abs(f1) <= 60.0F) {
                train.steps[var6 * 2] = NeuroFeatures.squash(f - this.yawGain * var3[0]);
                train.steps[var6 * 2 + 1] = NeuroFeatures.squash(f1 - this.pitchGain * var3[1]);
                train.stepWeights[var6] = attacksSoon(validationBlock, var4) ? 2.0F : 1.0F;
            }

            if (augmentation == null) {
                float[] afloat = NeuroFeatures.rayHit(neuroFrame);
                if (afloat != null) {
                    train.aims[var6 * 2] = afloat[0];
                    train.aims[var6 * 2 + 1] = Math.clamp(afloat[1], 0.0F, 1.1F);
                    train.aimMask[var6] = 1.0F;
                }

                if (afloat != null && neuroFrame.cooldown() >= 0.9F && reach(neuroFrame) <= 3.6) {
                    train.attacks[var6] = neuroFrame2.has(256) ? 1.0F : 0.0F;
                    train.attackMask[var6] = 1.0F;
                }
            }
        }
    }

    private static boolean attacksSoon(List<NeuroFrame> validationBlock, int var1) {
        for (int i = 1; i <= 4 && var1 + i < validationBlock.size(); i++) {
            if (validationBlock.get(var1 + i).has(256)) {
                return true;
            }
        }

        return false;
    }

    private void buildSequence(List<NeuroFrame> validationBlock, float[][] augmentation, List<NeuroTrainData.Train> train) {
        int validationBlockSize = validationBlock.size();
        float[][] afloat = new float[validationBlockSize][];
        float[][] afloat1 = new float[validationBlockSize][];
        this.neuroFeatures.reset();

        for (int j = 0; j < validationBlockSize; j++) {
            NeuroFrame neuroFrame = this.frameAt(validationBlock, augmentation, j);
            this.neuroFeatures.observe(neuroFrame);
            afloat[j] = this.neuroFeatures.policyInputs();
            afloat1[j] = new float[]{this.neuroFeatures.errorYaw(), this.neuroFeatures.errorPitch()};
        }

        for (int b0 = 0; b0 + 24 <= validationBlockSize; b0 += 24) {
            NeuroTrainData.Train train2 = new NeuroTrainData.Train();
            train2.length = Math.min(48, validationBlockSize - b0);

            for (int k = 0; k < train2.length; k++) {
                int l = b0 + k;
                System.arraycopy(afloat[l], 0, train2.inputs, k * 54, 54);
                this.fillTargets(validationBlock, augmentation, afloat1[l], l, train2, k);
            }

            train.add(train2);
            if (b0 + 48 >= validationBlockSize) {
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
