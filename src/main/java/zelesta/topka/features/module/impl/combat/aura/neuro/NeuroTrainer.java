package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NeuroTrainer {
    private static final int INT_VALUE = 32;
    private static final float FLOAT_VALUE = 10.0F;
    private static final float FLOAT_VALUE_2 = 30.0F;
    private static final int INT_VALUE_2 = 2;
    private static final int INT_VALUE_3 = 12;
    private static final int INT_VALUE_4 = 24;
    private static final int INT_VALUE_5 = 3;
    private static final int INT_VALUE_6 = 100000;
    private static final int INT_VALUE_7 = 6;
    private static final int INT_VALUE_8 = 1500;
    private static final int INT_VALUE_9 = 150;
    private static final float FLOAT_VALUE_3 = 0.05F;
    private static final float FLOAT_VALUE_4 = 0.35F;
    private static final float FLOAT_VALUE_5 = 0.9F;
    private static final float FLOAT_VALUE_6 = 0.98F;
    private static final float FLOAT_VALUE_7 = 1.0E-8F;
    private static final float FLOAT_VALUE_8 = 0.01F;
    private static final float FLOAT_VALUE_9 = 0.05F;
    private static final float FLOAT_VALUE_10 = 1.0F;
    private static final float FLOAT_VALUE_11 = 0.995F;
    private static final float FLOAT_VALUE_12 = 2.0F;
    private static final float FLOAT_VALUE_13 = 0.25F;
    private static final float FLOAT_VALUE_14 = 0.5F;
    private static final float FLOAT_VALUE_15 = 0.001F;
    private static final float FLOAT_VALUE_16 = 0.04F;
    private static final float FLOAT_VALUE_17 = 0.95F;
    private static final int INT_VALUE_10 = 80;
    private static final float FLOAT_VALUE_18 = 0.5F;
    private static final float FLOAT_VALUE_19 = 0.8F;
    private static final double DOUBLE_VALUE = 3.6;
    public static final long STACK_BYTES = 16777216L;

    private NeuroTrainer() {
    }

    private static void priv_jer(Lkbt.Wdn var0, float[][] var1, float[][] var2, float[][] var3, float[][] var4, float var5, float var6, long var7) {
        double d0 = 0.0;

        for (float[] afloat : var2) {
            for (int i = 0; i < afloat.length; i++) {
                afloat[i] /= var5;
                d0 += (double)(afloat[i] * afloat[i]);
            }
        }

        float f2 = (float)Math.sqrt(d0);
        float f3 = f2 > 1.0F ? 1.0F / f2 : 1.0F;
        float f4 = 1.0F - (float)Math.pow(0.9F, (double)var7);
        float f5 = 1.0F - (float)Math.pow(0.98F, (double)var7);

        for (int k = 0; k < var1.length; k++) {
            float f = var0.decays(k) ? 0.01F : 0.0F;
            float[] afloat1 = var1[k];
            float[] afloat2 = var2[k];
            float[] afloat3 = var3[k];
            float[] afloat4 = var4[k];

            for (int j = 0; j < afloat1.length; j++) {
                float f1 = afloat2[j] * f3;
                afloat3[j] = 0.9F * afloat3[j] + 0.100000024F * f1;
                afloat4[j] = 0.98F * afloat4[j] + 0.01999998F * f1 * f1;
                afloat1[j] -= var6 * (afloat3[j] / f4 / ((float)Math.sqrt((double)(afloat4[j] / f5)) + 1.0E-8F) + f * afloat1[j]);
                afloat2[j] = 0.0F;
            }
        }
    }

    private static NeuroTrainer.Data_su priv_cer(Fqwa var0, List<List<NeuroFrame>> var1, long var2) {
        NeuroPolicy neuropolicy = new NeuroPolicy(var0);
        NeuroPlanner neuroplanner = new NeuroPlanner(new Random(var2));
        NeuroFeatures neurofeatures = new NeuroFeatures();
        float f = NeuroMotor.gridStep(0.5F);
        long i = 0L;
        long j = 0L;
        long k = 0L;
        int l = Math.max(1, var1.size() / 80);

        for (int i1 = 0; i1 < var1.size(); i1 += l) {
            List list = var1.get(i1);
            neuropolicy.reset();
            neuroplanner.reset();
            neurofeatures.reset();
            float f1 = ((NeuroFrame)list.get(0)).yaw();
            float f2 = ((NeuroFrame)list.get(0)).pitch();

            for (int j1 = 0; j1 + 1 < list.size(); j1++) {
                NeuroFrame neuroframe = ((NeuroFrame)list.get(j1)).withRotation(f1, f2);
                NeuroFrame neuroframe1 = (NeuroFrame)list.get(j1 + 1);
                neurofeatures.observe(neuroframe);
                neuropolicy.observe(neurofeatures.policyInputs());
                float[] afloat = NeuroFeatures.aimAngles(neuroframe, neuropolicy.aimHeight());
                boolean flag = neuroframe.cooldown() >= 0.8F && NeuroTrainData.reach(neuroframe) <= 3.6;
                float[] afloat1 = neuroplanner.choose(
                    neuropolicy,
                    f1,
                    f2,
                    neurofeatures.errorYaw(),
                    neurofeatures.errorPitch(),
                    NeuroFeatures.wrap(afloat[0] - f1),
                    afloat[1] - f2,
                    var0.style(),
                    f,
                    flag,
                    (var1x, var2x) -> NeuroFeatures.rayHit(neuroframe1.withRotation(var1x, var2x)) != null
                );
                f1 += afloat1[0];
                f2 = Math.clamp(f2 + afloat1[1], -90.0F, 90.0F);
                k++;
                if (NeuroFeatures.rayHit(neuroframe1.withRotation(f1, f2)) != null) {
                    i++;
                }

                if (NeuroFeatures.rayHit(neuroframe1) != null) {
                    j++;
                }
            }
        }

        return new NeuroTrainer.Data_su((float)i / (float)Math.max(1L, k), (float)j / (float)Math.max(1L, k));
    }

    private static void priv_rer(float[][] var0, float[][] var1) {
        for (int i = 0; i < var1.length; i++) {
            System.arraycopy(var1[i], 0, var0[i], 0, var1[i].length);
        }
    }

    private static void priv_ker(float[][] var0, float[][] var1, float var2) {
        for (int i = 0; i < var0.length; i++) {
            for (int j = 0; j < var0[i].length; j++) {
                var0[i][j] = var2 * var0[i][j] + (1.0F - var2) * var1[i][j];
            }
        }
    }

    private static float[][] priv_der(float[][] var0) {
        float[][] afloat = new float[var0.length][];

        for (int i = 0; i < var0.length; i++) {
            afloat[i] = new float[var0[i].length];
        }

        return afloat;
    }

    private static double[] priv_ter(
        ExecutorService var0, NeuroTrainer.Inner_rw[] var1, float[][] var2, List<NeuroTrainData.Train> var3, int[] var4, int var5, int var6, boolean var7
    ) {
        int i = var6 - var5;
        int j = Math.max(2, (i + var1.length - 1) / var1.length);
        ArrayList<Callable<Object>> arraylist = new ArrayList<>(var1.length);

        for (int k = 0; k < var1.length; k++) {
            int l = var5 + k * j;
            int i1 = Math.min(var6, l + j);
            if (l >= i1) {
                break;
            }

            NeuroTrainer.Inner_rw neurotrainer$inner_rw = var1[k];
            arraylist.add(() -> neurotrainer$inner_rw.run(var2, var3, var4, l, i1, var7));
        }

        double[] adouble = new double[2];

        try {
            for (Future future : var0.invokeAll(arraylist)) {
                double[] adouble1 = (double[])future.get();
                adouble[0] += adouble1[0];
                adouble[1] += adouble1[1];
            }

            return adouble;
        } catch (InterruptedException var15) {
            Thread.currentThread().interrupt();
            throw new CancellationException("training interrupted");
        } catch (ExecutionException var16) {
            throw new IllegalStateException(var16.getCause());
        }
    }

    private static NeuroTrainer.Data_se priv_ber(ExecutorService var0, NeuroTrainer.Inner_rw[] var1, float[][] var2, List<NeuroTrainData.Train> var3) {
        int[] aint = new int[var3.size()];
        int i = 0;

        while (i < aint.length) {
            aint[i] = i++;
        }

        for (NeuroTrainer.Inner_rw neurotrainer$inner_rw : var1) {
            neurotrainer$inner_rw.clearMetrics();
        }

        double d0 = 0.0;
        double d1 = 0.0;

        for (int b0 = 0; b0 < aint.length; b0 += 32) {
            double[] adouble = priv_ter(var0, var1, var2, var3, aint, b0, Math.min(aint.length, b0 + 32), false);
            d0 += adouble[0];
            d1 += adouble[1];
        }

        double[] adouble1 = new double[9];

        for (NeuroTrainer.Inner_rw neurotrainer$inner_rw1 : var1) {
            for (int j = 0; j < adouble1.length; j++) {
                adouble1[j] += neurotrainer$inner_rw1.metrics[j];
            }
        }

        return new NeuroTrainer.Data_se(
            (float)(d0 / Math.max(1.0E-6, d1)),
            (float)(adouble1[0] / Math.max(1.0, adouble1[1])),
            (float)(adouble1[2] / Math.max(1.0, adouble1[1])),
            (float)(adouble1[3] / Math.max(1.0, adouble1[4])),
            (float)(adouble1[5] / Math.max(1.0, adouble1[6])),
            (float)Math.clamp(adouble1[7] / Math.max(1.0E-6, adouble1[8]), 0.0, 0.9)
        );
    }

    private static float[][] priv_qer(float[][] var0) {
        float[][] afloat = new float[var0.length][];

        for (int i = 0; i < var0.length; i++) {
            afloat[i] = (float[])var0[i].clone();
        }

        return afloat;
    }

    private static Thread priv_ser(Runnable var0) {
        Thread thread = new Thread(null, var0, "zelesta-neuro-trainer", 16777216L);
        thread.setDaemon(true);
        thread.setPriority(1);
        return thread;
    }

    private static void priv_zer(int[] var0, Random var1) {
        for (int i = var0.length - 1; i > 0; i--) {
            int j = var1.nextInt(i + 1);
            int k = var0[i];
            var0[i] = var0[j];
            var0[j] = k;
        }
    }

    private static void priv_her(NeuroTrainer.Inner_rw[] var0, float[][] var1) {
        for (NeuroTrainer.Inner_rw neurotrainer$inner_rw : var0) {
            for (int i = 0; i < var1.length; i++) {
                float[] afloat = neurotrainer$inner_rw.gradients[i];
                float[] afloat1 = var1[i];

                for (int j = 0; j < afloat.length; j++) {
                    afloat1[j] += afloat[j];
                    afloat[j] = 0.0F;
                }
            }
        }
    }

    public static Fqwa train(List<NeuroRecord> var0, Fqwa var1, NeuroTrainer.Data_sf var2, NeuroTrainer.Callback_rh var3, BooleanSupplier var4) {
        long i = System.currentTimeMillis();
        long j = System.nanoTime();
        var3.publish("dataset", "stacking " + var0.size() + " records", "", 0.0F);
        NeuroTrainData neurotraindata = NeuroTrainData.build(
            var0,
            j,
            var2x -> var3.publish(
                    "dataset",
                    String.format(Locale.ROOT, "record %d/%d | %s", var2x + 1, var0.size(), var0.get(var2x).name()),
                    "",
                    0.04F * (float)var2x / (float)var0.size()
                )
        );
        if (neurotraindata.train.size() >= 24 && !neurotraindata.validation.isEmpty()) {
            Lkbt.Wdn lkbt$wdn = var2.mode().shape();
            boolean flag = var1 != null && var1.version() == 6 && var1.shape().equals(lkbt$wdn);
            Zhq zhq = flag ? var1.scaler() : neurotraindata.fitScaler();
            neurotraindata.scale(zhq);
            float[][] afloat = flag ? priv_qer(var1.parameters()) : Lkbt.initialize(lkbt$wdn, new Random(j));
            float f = var2.mode().rate * (flag ? 0.35F : 1.0F);
            int k = Math.clamp((long)(Runtime.getRuntime().availableProcessors() - 1), 1, Math.min(12, 16));
            NeuroTrainer.Inner_rw[] aneurotrainer$inner_rw = new NeuroTrainer.Inner_rw[k];

            for (int l = 0; l < k; l++) {
                aneurotrainer$inner_rw[l] = new NeuroTrainer.Inner_rw(lkbt$wdn, j + 10L + (long)l);
            }

            ExecutorService executorservice = Executors.newFixedThreadPool(k, NeuroTrainer::priv_ser);
            float[][] afloat1 = priv_der(afloat);
            float[][] afloat2 = priv_der(afloat);
            float[][] afloat3 = priv_der(afloat);
            float[][] afloat4 = priv_qer(afloat);
            float[][] afloat5 = priv_qer(afloat);
            long i1 = (long)var2.mode().minutes * 60000L;
            int j1 = (neurotraindata.train.size() + 32 - 1) / 32;
            int[] aint = new int[neurotraindata.train.size()];
            int k1 = 0;

            while (k1 < aint.length) {
                aint[k1] = k1++;
            }

            Random random = new Random(j + 1L);
            long l1 = 0L;
            int i2 = 0;
            int j2 = 100000;

            NeuroTrainer.Data_se neurotrainer$data_se;
            try {
                neurotrainer$data_se = priv_ber(executorservice, aneurotrainer$inner_rw, afloat4, neurotraindata.validation);
                long k2 = 0L;
                long l2 = Math.max(6L * (long)j1, 1500L);
                long j3 = System.currentTimeMillis();

                for (int k3 = 1; k3 <= j2; k3++) {
                    priv_zer(aint, random);
                    double d0 = 0.0;
                    double d1 = 0.0;

                    for (int b0 = 0; b0 < aint.length; b0 += 32) {
                        if (var4.getAsBoolean()) {
                            throw new CancellationException("training cancelled");
                        }

                        int l3 = Math.min(aint.length, b0 + 32);
                        double[] adouble = priv_ter(executorservice, aneurotrainer$inner_rw, afloat, neurotraindata.train, aint, b0, l3, true);
                        d0 += adouble[0];
                        d1 += adouble[1];
                        priv_her(aneurotrainer$inner_rw, afloat1);
                        l1++;
                        float f1 = i2 == 0 ? 0.0F : (float)l1 / (float)((long)j2 * (long)j1);
                        float f2 = f * Math.min(1.0F, (float)l1 / 150.0F) * (0.05F + 0.475F * (1.0F + (float)Math.cos(Math.PI * (double)Math.min(1.0F, f1))));
                        priv_jer(lkbt$wdn, afloat, afloat1, afloat2, afloat3, (float)Math.max(1.0E-6, adouble[1]), f2, l1);
                        priv_ker(afloat4, afloat, l1 < 150L ? 0.0F : 0.995F);
                        if ((l1 & 7L) == 0L) {
                            long i4 = System.currentTimeMillis() - j3;
                            long j4 = l1 - k2;
                            var3.publish(
                                "training",
                                String.format(Locale.ROOT, "epoch %d | step %,d | last improvement %,d steps ago | %s elapsed", k3, l1, j4, formatDuration(i4)),
                                String.format(
                                    Locale.ROOT,
                                    "loss %.3f | val %.3f | step error %.2f° | lr %.1e",
                                    d0 / Math.max(1.0E-6, d1),
                                    neurotrainer$data_se.loss(),
                                    neurotrainer$data_se.stepError(),
                                    f2
                                ),
                                0.04F + 0.90999997F * Math.min(1.0F, Math.max((float)i4 / (float)i1, Math.max((float)j4 / (float)l2, (float)k3 / (float)j2)))
                            );
                        }
                    }

                    i2++;
                    if (k3 == 1) {
                        long k4 = Math.max(1L, System.currentTimeMillis() - j3);
                        j2 = Math.clamp(i1 / k4, 3, 100000);
                    }

                    NeuroTrainer.Data_se neurotrainer$data_se1 = priv_ber(executorservice, aneurotrainer$inner_rw, afloat4, neurotraindata.validation);
                    if (neurotrainer$data_se1.loss() < neurotrainer$data_se.loss() - Math.abs(neurotrainer$data_se.loss()) * 0.001F) {
                        neurotrainer$data_se = neurotrainer$data_se1;
                        priv_rer(afloat5, afloat4);
                        k2 = l1;
                    } else if (i2 >= 3 && l1 - k2 >= l2) {
                        break;
                    }
                }
            } finally {
                executorservice.shutdownNow();
            }

            Fqwa.Vzc var58 = neurotraindata.style(neurotrainer$data_se.noiseCorrelation());
            var3.publish("closed loop test", "letting the brain aim on unseen fights", "", 0.95F);
            Fqwa fqwa = new Fqwa(6, lkbt$wdn, zhq, afloat5, var58, null);
            NeuroTrainer.Data_su var59 = priv_cer(fqwa, neurotraindata.validationBlocks, j + 2L);
            int i3 = flag ? var1.meta().generation() + 1 : 1;
            float f3 = Math.clamp(1.0F - neurotrainer$data_se.stepError() / Math.max(0.001F, neurotrainer$data_se.baselineError()), 0.0F, 1.0F);
            Fqwa.Xrm fqwa$xrm = new Fqwa.Xrm(
                i3,
                (flag ? var1.meta().epochs() : 0L) + (long)i2,
                (flag ? var1.meta().steps() : 0L) + l1,
                neurotraindata.frames,
                var0.size(),
                System.currentTimeMillis(),
                System.currentTimeMillis() - i,
                lkbt$wdn.parameterCount(),
                f3,
                neurotrainer$data_se.stepError(),
                neurotrainer$data_se.aimError(),
                neurotrainer$data_se.timingAccuracy(),
                var59.onTarget(),
                var59.humanOnTarget()
            );
            var3.publish("finishing", "done", "", 1.0F);
            return new Fqwa(6, lkbt$wdn, zhq, afloat5, var58, fqwa$xrm);
        } else {
            throw new IllegalArgumentException(
                String.format(
                    Locale.ROOT,
                    "not enough continuous combat: only %d training windows. Record at least 2 more minutes of active fighting",
                    neurotraindata.train.size()
                )
            );
        }
    }

    public static String formatDuration(long var0) {
        long i = var0 / 1000L;
        if (i >= 3600L) {
            return String.format(Locale.ROOT, "%dh %02dm %02ds", i / 3600L, i / 60L % 60L, i % 60L);
        } else {
            return i >= 60L ? String.format(Locale.ROOT, "%dm %02ds", i / 60L, i % 60L) : i + "s";
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Callback_rh {
        void publish(String var1, String var2, String var3, float var4);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_se(float loss, float stepError, float baselineError, float aimError, float timingAccuracy, float noiseCorrelation) {
    }

    @Environment(EnvType.CLIENT)
    public static record Data_sf(NeuroTrainer.Mode mode) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_su(float onTarget, float humanOnTarget) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_rw {
        public static final int METRICS = 9;
        private final Lkbt.Wdn wdn;
        private final NeuroGraph neuroGraph = new NeuroGraph(true);
        private final NeuroGraph neuroGraph2 = new NeuroGraph(false);
        public final float[][] gradients;
        public final double[] metrics = new double[9];
        private final List<NeuroGraph.Output> list = new ArrayList<>();
        private final Random random;
        private float[] floatValues = new float[0];
        private float[] floatValues2 = new float[0];
        private float[] floatValues3 = new float[0];
        private float[] floatValues4 = new float[0];
        private float[] floatValues5 = new float[0];
        private float[] floatValues6 = new float[0];
        private float[] floatValues7 = new float[0];

        public Inner_rw(Lkbt.Wdn var1, long var2) {
            this.random = new Random(var2);
            this.wdn = var1;
            int[][] aint = var1.dimensions();
            this.gradients = new float[aint.length][];

            for (int i = 0; i < aint.length; i++) {
                this.gradients[i] = new float[aint[i][0] * aint[i][1]];
            }
        }

        public double[] run(float[][] var1, List<NeuroTrainData.Train> var2, int[] var3, int var4, int var5, boolean var6) {
            int i = var5 - var4;
            this.priv_aaep(i);
            NeuroGraph neurograph = var6 ? this.neuroGraph : this.neuroGraph2;
            neurograph.clear();
            this.list.clear();
            NeuroGraph.Output[] aneurograph$output = Lkbt.bind(neurograph, this.wdn, var1, var6 ? this.gradients : null);
            Lkbt.Start lkbt$start = Lkbt.start(neurograph, this.wdn, i);
            int j = 0;

            for (int k = 0; k < i; k++) {
                j = Math.max(j, var2.get(var3[var4 + k]).length);
            }

            Arrays.fill(this.floatValues7, 0, i, Float.NaN);
            double d0 = 0.0;

            for (int l = 0; l < j; l++) {
                NeuroGraph.Output neurograph$output = neurograph.input(i, 54);

                for (int i1 = 0; i1 < i; i1++) {
                    NeuroTrainData.Train neurotraindata$train = var2.get(var3[var4 + i1]);
                    if (l < neurotraindata$train.length) {
                        System.arraycopy(neurotraindata$train.inputs, l * 54, neurograph$output.value, i1 * 54, 54);
                        if (var6) {
                            this.priv_yep(neurograph$output.value, i1 * 54);
                        }
                    } else {
                        Arrays.fill(neurograph$output.value, i1 * 54, (i1 + 1) * 54, 0.0F);
                    }
                }

                NeuroGraph.Output neurograph$output1 = Lkbt.step(neurograph, this.wdn, aneurograph$output, neurograph$output, lkbt$start).output();
                if (l >= 8) {
                    for (int j1 = 0; j1 < i; j1++) {
                        NeuroTrainData.Train neurotraindata$train1 = var2.get(var3[var4 + j1]);
                        boolean flag = l < neurotraindata$train1.length;
                        this.floatValues[j1 * 2] = flag ? neurotraindata$train1.steps[l * 2] : 0.0F;
                        this.floatValues[j1 * 2 + 1] = flag ? neurotraindata$train1.steps[l * 2 + 1] : 0.0F;
                        this.floatValues2[j1] = flag ? neurotraindata$train1.stepWeights[l] : 0.0F;
                        this.floatValues3[j1 * 2] = flag ? neurotraindata$train1.aims[l * 2] : 0.0F;
                        this.floatValues3[j1 * 2 + 1] = flag ? neurotraindata$train1.aims[l * 2 + 1] : 0.0F;
                        this.floatValues4[j1] = flag ? neurotraindata$train1.aimMask[l] : 0.0F;
                        this.floatValues5[j1] = flag ? neurotraindata$train1.attacks[l] : 0.0F;
                        this.floatValues6[j1] = flag ? neurotraindata$train1.attackMask[l] : 0.0F;
                        d0 += (double)this.floatValues2[j1];
                    }

                    this.list.add(neurograph.mixtureLoss(neurograph$output1, 3, this.floatValues, this.floatValues2, 0, 1.0F));
                    this.list.add(neurograph.regressionLoss(neurograph$output1, 15, 2, this.floatValues3, this.floatValues4, 0, 2.0F, 0.25F));
                    this.list.add(neurograph.binaryLoss(neurograph$output1, 17, this.floatValues5, this.floatValues6, 0, 0.5F));
                    if (!var6) {
                        this.priv_nep(neurograph$output1, i);
                    }
                }
            }

            if (var6) {
                neurograph.backward(this.list);
            }

            double d1 = 0.0;

            for (NeuroGraph.Output neurograph$output2 : this.list) {
                d1 += (double)neurograph$output2.value[0];
            }

            return new double[]{d1, d0};
        }

        private void priv_yep(float[] var1, int var2) {
            for (int i = 0; i < 54; i++) {
                var1[var2 + i] = var1[var2 + i] + 0.05F * (float)this.random.nextGaussian();
            }
        }

        private void priv_aaep(int var1) {
            if (this.floatValues2.length < var1) {
                this.floatValues = new float[var1 * 2];
                this.floatValues2 = new float[var1];
                this.floatValues3 = new float[var1 * 2];
                this.floatValues4 = new float[var1];
                this.floatValues5 = new float[var1];
                this.floatValues6 = new float[var1];
                this.floatValues7 = new float[var1];
            }
        }

        private void priv_nep(NeuroGraph.Output var1, int var2) {
            for (int i = 0; i < var2; i++) {
                if (!(this.floatValues2[i] > 0.0F)) {
                    this.floatValues7[i] = Float.NaN;
                } else {
                    int j = 0;

                    for (int k = 1; k < 3; k++) {
                        if (var1.get(i, k) > var1.get(i, j)) {
                            j = k;
                        }
                    }

                    for (int l = 0; l < 2; l++) {
                        float f = var1.get(i, 3 + 2 * j + l);
                        float f1 = this.floatValues[i * 2 + l];
                        this.metrics[0] = this.metrics[0] + (double)Math.abs(NeuroFeatures.unsquash(f) - NeuroFeatures.unsquash(f1)) * 0.5;
                        this.metrics[2] = this.metrics[2] + (double)Math.abs(NeuroFeatures.unsquash(f1)) * 0.5;
                    }

                    this.metrics[1]++;
                    float f2 = this.floatValues[i * 2] - var1.get(i, 3 + 2 * j);
                    if (!Float.isNaN(this.floatValues7[i])) {
                        this.metrics[7] = this.metrics[7] + (double)(f2 * this.floatValues7[i]);
                        this.metrics[8] = this.metrics[8] + (double)(f2 * f2);
                    }

                    this.floatValues7[i] = f2;
                }

                if (this.floatValues4[i] > 0.0F) {
                    this.metrics[3] = this.metrics[3]
                        + Math.hypot((double)(var1.get(i, 15) - this.floatValues3[i * 2]), (double)(var1.get(i, 16) - this.floatValues3[i * 2 + 1]));
                    this.metrics[4]++;
                }

                if (this.floatValues6[i] > 0.0F) {
                    boolean flag = var1.get(i, 17) > 0.0F;
                    if (flag == this.floatValues5[i] > 0.5F) {
                        this.metrics[5]++;
                    }

                    this.metrics[6]++;
                }
            }
        }

        public void clearMetrics() {
            Arrays.fill(this.metrics, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode {
        FAST(48, 64, 4, 12, 5, 0.003F),
        STANDARD(64, 96, 4, 16, 12, 0.002F),
        LARGE(96, 160, 8, 20, 25, 0.0012F);

        public final int embed;
        public final int hidden;
        public final int heads;
        public final int window;
        public final int minutes;
        public final float rate;

        private Mode(int var3, int var4, int var5, int var6, int var7, float var8) {
            this.embed = var3;
            this.hidden = var4;
            this.heads = var5;
            this.window = var6;
            this.minutes = var7;
            this.rate = var8;
        }

        public Lkbt.Wdn shape() {
            return new Lkbt.Wdn(54, this.embed, this.hidden, this.heads, this.window);
        }

        public static NeuroTrainer.Mode forFrames(int var0) {
            float f = (float)var0 / 1200.0F;
            if (f < 10.0F) {
                return FAST;
            } else {
                return f < 30.0F ? STANDARD : LARGE;
            }
        }
    }
}
