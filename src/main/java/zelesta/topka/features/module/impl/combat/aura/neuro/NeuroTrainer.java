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

    private static void adamStep(Lkbt.Wdn shape, float[][] var1, float[][] var2, float[][] var3, float[][] var4, float var5, float var6, long var7) {
        double d0 = 0.0;

        for (float[] afloat : var2) {
            for (int i = 0; i < afloat.length; i++) {
                afloat[i] /= var5;
                d0 += (double)(afloat[i] * afloat[i]);
            }
        }

        float length = (float)Math.sqrt(d0);
        float f3 = length > 1.0F ? 1.0F / length : 1.0F;
        float f4 = 1.0F - (float)Math.pow(0.9F, (double)var7);
        float f5 = 1.0F - (float)Math.pow(0.98F, (double)var7);

        for (int k = 0; k < var1.length; k++) {
            float f = shape.decays(k) ? 0.01F : 0.0F;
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

    private static NeuroTrainer.Data_su evaluateFreeRun(Fqwa brain, List<List<NeuroFrame>> validationBlocks, long var2) {
        NeuroPolicy neuroPolicy = new NeuroPolicy(brain);
        NeuroPlanner neuroPlanner = new NeuroPlanner(new Random(var2));
        NeuroFeatures neuroFeatures = new NeuroFeatures();
        float f = NeuroMotor.gridStep(0.5F);
        long i = 0L;
        long j = 0L;
        long k = 0L;
        int l = Math.max(1, validationBlocks.size() / 80);

        for (int i1 = 0; i1 < validationBlocks.size(); i1 += l) {
            List list = validationBlocks.get(i1);
            neuroPolicy.reset();
            neuroPlanner.reset();
            neuroFeatures.reset();
            float yaw = ((NeuroFrame)list.get(0)).yaw();
            float pitch = ((NeuroFrame)list.get(0)).pitch();

            for (int j1 = 0; j1 + 1 < list.size(); j1++) {
                NeuroFrame neuroFrame = ((NeuroFrame)list.get(j1)).withRotation(yaw, pitch);
                NeuroFrame neuroFrame2 = (NeuroFrame)list.get(j1 + 1);
                neuroFeatures.observe(neuroFrame);
                neuroPolicy.observe(neuroFeatures.policyInputs());
                float[] afloat = NeuroFeatures.aimAngles(neuroFrame, neuroPolicy.aimHeight());
                boolean isOutOfReach = neuroFrame.cooldown() >= 0.8F && NeuroTrainData.reach(neuroFrame) <= 3.6;
                float[] afloat1 = neuroPlanner.choose(
                    neuroPolicy,
                    yaw,
                    pitch,
                    neuroFeatures.errorYaw(),
                    neuroFeatures.errorPitch(),
                    NeuroFeatures.wrap(afloat[0] - yaw),
                    afloat[1] - pitch,
                    brain.style(),
                    f,
                    isOutOfReach,
                    (yaw2, pitch2) -> NeuroFeatures.rayHit(neuroFrame2.withRotation(yaw2, pitch2)) != null
                );
                yaw += afloat1[0];
                pitch = Math.clamp(pitch + afloat1[1], -90.0F, 90.0F);
                k++;
                if (NeuroFeatures.rayHit(neuroFrame2.withRotation(yaw, pitch)) != null) {
                    i++;
                }

                if (NeuroFeatures.rayHit(neuroFrame2) != null) {
                    j++;
                }
            }
        }

        return new NeuroTrainer.Data_su((float)i / (float)Math.max(1L, k), (float)j / (float)Math.max(1L, k));
    }

    private static void copyInto(float[][] parameters, float[][] var1) {
        for (int i = 0; i < var1.length; i++) {
            System.arraycopy(var1[i], 0, parameters[i], 0, var1[i].length);
        }
    }

    private static void updateAverage(float[][] var0, float[][] var1, float var2) {
        for (int i = 0; i < var0.length; i++) {
            for (int j = 0; j < var0[i].length; j++) {
                var0[i][j] = var2 * var0[i][j] + (1.0F - var2) * var1[i][j];
            }
        }
    }

    private static float[][] zerosLike(float[][] var0) {
        float[][] afloat = new float[var0.length][];

        for (int i = 0; i < var0.length; i++) {
            afloat[i] = new float[var0[i].length];
        }

        return afloat;
    }

    private static double[] runBatch(
        ExecutorService executorService, NeuroTrainer.Inner_rw[] inner_rws, float[][] var2, List<NeuroTrainData.Train> train, int[] var4, int var5, int var6, boolean var7
    ) {
        int i = var6 - var5;
        int j = Math.max(2, (i + inner_rws.length - 1) / inner_rws.length);
        ArrayList<Callable<Object>> list = new ArrayList<>(inner_rws.length);

        for (int k = 0; k < inner_rws.length; k++) {
            int l = var5 + k * j;
            int i1 = Math.min(var6, l + j);
            if (l >= i1) {
                break;
            }

            NeuroTrainer.Inner_rw inner = inner_rws[k];
            list.add(() -> inner.run(var2, train, var4, l, i1, var7));
        }

        double[] adouble = new double[2];

        try {
            for (Future future : executorService.invokeAll(list)) {
                double[] adouble1 = (double[])future.get();
                adouble[0] += adouble1[0];
                adouble[1] += adouble1[1];
            }

            return adouble;
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new CancellationException("training interrupted");
        } catch (ExecutionException executionException) {
            throw new IllegalStateException(executionException.getCause());
        }
    }

    private static NeuroTrainer.Data_se evaluate(ExecutorService executorService, NeuroTrainer.Inner_rw[] inner_rws, float[][] var2, List<NeuroTrainData.Train> validation) {
        int[] aint = new int[validation.size()];
        int i = 0;

        while (i < aint.length) {
            aint[i] = i++;
        }

        for (NeuroTrainer.Inner_rw inner : inner_rws) {
            inner.clearMetrics();
        }

        double d0 = 0.0;
        double d1 = 0.0;

        for (int b0 = 0; b0 < aint.length; b0 += 32) {
            double[] adouble = runBatch(executorService, inner_rws, var2, validation, aint, b0, Math.min(aint.length, b0 + 32), false);
            d0 += adouble[0];
            d1 += adouble[1];
        }

        double[] adouble1 = new double[9];

        for (NeuroTrainer.Inner_rw inner : inner_rws) {
            for (int j = 0; j < adouble1.length; j++) {
                adouble1[j] += inner.metrics[j];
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

    private static float[][] deepCopy(float[][] var0) {
        float[][] afloat = new float[var0.length][];

        for (int i = 0; i < var0.length; i++) {
            afloat[i] = (float[])var0[i].clone();
        }

        return afloat;
    }

    private static Thread createThread(Runnable action) {
        Thread thread = new Thread(null, action, "zelesta-neuro-trainer", 16777216L);
        thread.setDaemon(true);
        thread.setPriority(1);
        return thread;
    }

    private static void shuffle(int[] var0, Random random) {
        for (int i = var0.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int k = var0[i];
            var0[i] = var0[j];
            var0[j] = k;
        }
    }

    private static void collectGradients(NeuroTrainer.Inner_rw[] inner_rws, float[][] var1) {
        for (NeuroTrainer.Inner_rw inner : inner_rws) {
            for (int i = 0; i < var1.length; i++) {
                float[] gradient = inner.gradients[i];
                float[] afloat1 = var1[i];

                for (int j = 0; j < gradient.length; j++) {
                    afloat1[j] += gradient[j];
                    gradient[j] = 0.0F;
                }
            }
        }
    }

    public static Fqwa train(List<NeuroRecord> records, Fqwa existing, NeuroTrainer.Data_sf data, NeuroTrainer.Callback_rh callback, BooleanSupplier booleanSupplier) {
        long now = System.currentTimeMillis();
        long now2 = System.nanoTime();
        callback.publish("dataset", "stacking " + records.size() + " records", "", 0.0F);
        NeuroTrainData neuroTrainData = NeuroTrainData.build(
            records,
            now2,
            var2x -> callback.publish(
                    "dataset",
                    String.format(Locale.ROOT, "record %d/%d | %s", var2x + 1, records.size(), records.get(var2x).name()),
                    "",
                    0.04F * (float)var2x / (float)records.size()
                )
        );
        if (neuroTrainData.train.size() >= 24 && !neuroTrainData.validation.isEmpty()) {
            Lkbt.Wdn shape = data.mode().shape();
            boolean flag = existing != null && existing.version() == 6 && existing.shape().equals(shape);
            Zhq scaler = flag ? existing.scaler() : neuroTrainData.fitScaler();
            neuroTrainData.scale(scaler);
            float[][] afloat = flag ? deepCopy(existing.parameters()) : Lkbt.initialize(shape, new Random(now2));
            float f = data.mode().rate * (flag ? 0.35F : 1.0F);
            int clamped = Math.clamp((long)(Runtime.getRuntime().availableProcessors() - 1), 1, Math.min(12, 16));
            NeuroTrainer.Inner_rw[] inner_rws = new NeuroTrainer.Inner_rw[clamped];

            for (int l = 0; l < clamped; l++) {
                inner_rws[l] = new NeuroTrainer.Inner_rw(shape, now2 + 10L + (long)l);
            }

            ExecutorService executorService = Executors.newFixedThreadPool(clamped, NeuroTrainer::createThread);
            float[][] afloat1 = zerosLike(afloat);
            float[][] afloat2 = zerosLike(afloat);
            float[][] afloat3 = zerosLike(afloat);
            float[][] afloat4 = deepCopy(afloat);
            float[][] parameters = deepCopy(afloat);
            long i1 = (long)data.mode().minutes * 60000L;
            int j1 = (neuroTrainData.train.size() + 32 - 1) / 32;
            int[] aint = new int[neuroTrainData.train.size()];
            int k1 = 0;

            while (k1 < aint.length) {
                aint[k1] = k1++;
            }

            Random random = new Random(now2 + 1L);
            long l1 = 0L;
            int i2 = 0;
            int clamped2 = 100000;

            NeuroTrainer.Data_se data2;
            try {
                data2 = evaluate(executorService, inner_rws, afloat4, neuroTrainData.validation);
                long k2 = 0L;
                long l2 = Math.max(6L * (long)j1, 1500L);
                long now3 = System.currentTimeMillis();

                for (int k3 = 1; k3 <= clamped2; k3++) {
                    shuffle(aint, random);
                    double d0 = 0.0;
                    double d1 = 0.0;

                    for (int b0 = 0; b0 < aint.length; b0 += 32) {
                        if (booleanSupplier.getAsBoolean()) {
                            throw new CancellationException("training cancelled");
                        }

                        int l3 = Math.min(aint.length, b0 + 32);
                        double[] adouble = runBatch(executorService, inner_rws, afloat, neuroTrainData.train, aint, b0, l3, true);
                        d0 += adouble[0];
                        d1 += adouble[1];
                        collectGradients(inner_rws, afloat1);
                        l1++;
                        float f1 = i2 == 0 ? 0.0F : (float)l1 / (float)((long)clamped2 * (long)j1);
                        float f2 = f * Math.min(1.0F, (float)l1 / 150.0F) * (0.05F + 0.475F * (1.0F + (float)Math.cos(Math.PI * (double)Math.min(1.0F, f1))));
                        adamStep(shape, afloat, afloat1, afloat2, afloat3, (float)Math.max(1.0E-6, adouble[1]), f2, l1);
                        updateAverage(afloat4, afloat, l1 < 150L ? 0.0F : 0.995F);
                        if ((l1 & 7L) == 0L) {
                            long deltaNow = System.currentTimeMillis() - now3;
                            long j4 = l1 - k2;
                            callback.publish(
                                "training",
                                String.format(Locale.ROOT, "epoch %d | step %,d | last improvement %,d steps ago | %s elapsed", k3, l1, j4, formatDuration(deltaNow)),
                                String.format(
                                    Locale.ROOT,
                                    "loss %.3f | val %.3f | step error %.2f° | lr %.1e",
                                    d0 / Math.max(1.0E-6, d1),
                                    data2.loss(),
                                    data2.stepError(),
                                    f2
                                ),
                                0.04F + 0.90999997F * Math.min(1.0F, Math.max((float)deltaNow / (float)i1, Math.max((float)j4 / (float)l2, (float)k3 / (float)clamped2)))
                            );
                        }
                    }

                    i2++;
                    if (k3 == 1) {
                        long deltaNow = Math.max(1L, System.currentTimeMillis() - now3);
                        clamped2 = Math.clamp(i1 / deltaNow, 3, 100000);
                    }

                    NeuroTrainer.Data_se data3 = evaluate(executorService, inner_rws, afloat4, neuroTrainData.validation);
                    if (data3.loss() < data2.loss() - Math.abs(data2.loss()) * 0.001F) {
                        data2 = data3;
                        copyInto(parameters, afloat4);
                        k2 = l1;
                    } else if (i2 >= 3 && l1 - k2 >= l2) {
                        break;
                    }
                }
            } finally {
                executorService.shutdownNow();
            }

            Fqwa.Vzc style = neuroTrainData.style(data2.noiseCorrelation());
            callback.publish("closed loop test", "letting the brain aim on unseen fights", "", 0.95F);
            Fqwa brain = new Fqwa(6, shape, scaler, parameters, style, null);
            NeuroTrainer.Data_su data3 = evaluateFreeRun(brain, neuroTrainData.validationBlocks, now2 + 2L);
            int generation = flag ? existing.meta().generation() + 1 : 1;
            float clamped3 = Math.clamp(1.0F - data2.stepError() / Math.max(0.001F, data2.baselineError()), 0.0F, 1.0F);
            Fqwa.Xrm meta = new Fqwa.Xrm(
                generation,
                (flag ? existing.meta().epochs() : 0L) + (long)i2,
                (flag ? existing.meta().steps() : 0L) + l1,
                neuroTrainData.frames,
                records.size(),
                System.currentTimeMillis(),
                System.currentTimeMillis() - now,
                shape.parameterCount(),
                clamped3,
                data2.stepError(),
                data2.aimError(),
                data2.timingAccuracy(),
                data3.onTarget(),
                data3.humanOnTarget()
            );
            callback.publish("finishing", "done", "", 1.0F);
            return new Fqwa(6, shape, scaler, parameters, style, meta);
        } else {
            throw new IllegalArgumentException(
                String.format(
                    Locale.ROOT,
                    "not enough continuous combat: only %d training windows. Record at least 2 more minutes of active fighting",
                    neuroTrainData.train.size()
                )
            );
        }
    }

    public static String formatDuration(long deltaNow) {
        long i = deltaNow / 1000L;
        if (i >= 3600L) {
            return String.format(Locale.ROOT, "%dh %02dm %02ds", i / 3600L, i / 60L % 60L, i % 60L);
        } else {
            return i >= 60L ? String.format(Locale.ROOT, "%dm %02ds", i / 60L, i % 60L) : i + "s";
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Callback_rh {
        void publish(String text, String text2, String text3, float var4);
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
        private final Lkbt.Wdn shape;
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

        public Inner_rw(Lkbt.Wdn shape, long var2) {
            this.random = new Random(var2);
            this.shape = shape;
            int[][] dimensions = shape.dimensions();
            this.gradients = new float[dimensions.length][];

            for (int i = 0; i < dimensions.length; i++) {
                this.gradients[i] = new float[dimensions[i][0] * dimensions[i][1]];
            }
        }

        public double[] run(float[][] var1, List<NeuroTrainData.Train> validation, int[] var3, int var4, int var5, boolean var6) {
            int rows = var5 - var4;
            this.ensureCapacity(rows);
            NeuroGraph neuroGraph = var6 ? this.neuroGraph : this.neuroGraph2;
            neuroGraph.clear();
            this.list.clear();
            NeuroGraph.Output[] outputs = Lkbt.bind(neuroGraph, this.shape, var1, var6 ? this.gradients : null);
            Lkbt.Start start = Lkbt.start(neuroGraph, this.shape, rows);
            int j = 0;

            for (int k = 0; k < rows; k++) {
                j = Math.max(j, validation.get(var3[var4 + k]).length);
            }

            Arrays.fill(this.floatValues7, 0, rows, Float.NaN);
            double d0 = 0.0;

            for (int l = 0; l < j; l++) {
                NeuroGraph.Output recurrent = neuroGraph.input(rows, 54);

                for (int i1 = 0; i1 < rows; i1++) {
                    NeuroTrainData.Train train = validation.get(var3[var4 + i1]);
                    if (l < train.length) {
                        System.arraycopy(train.inputs, l * 54, recurrent.value, i1 * 54, 54);
                        if (var6) {
                            this.addNoise(recurrent.value, i1 * 54);
                        }
                    } else {
                        Arrays.fill(recurrent.value, i1 * 54, (i1 + 1) * 54, 0.0F);
                    }
                }

                NeuroGraph.Output a = Lkbt.step(neuroGraph, this.shape, outputs, recurrent, start).output();
                if (l >= 8) {
                    for (int j1 = 0; j1 < rows; j1++) {
                        NeuroTrainData.Train train = validation.get(var3[var4 + j1]);
                        boolean flag = l < train.length;
                        this.floatValues[j1 * 2] = flag ? train.steps[l * 2] : 0.0F;
                        this.floatValues[j1 * 2 + 1] = flag ? train.steps[l * 2 + 1] : 0.0F;
                        this.floatValues2[j1] = flag ? train.stepWeights[l] : 0.0F;
                        this.floatValues3[j1 * 2] = flag ? train.aims[l * 2] : 0.0F;
                        this.floatValues3[j1 * 2 + 1] = flag ? train.aims[l * 2 + 1] : 0.0F;
                        this.floatValues4[j1] = flag ? train.aimMask[l] : 0.0F;
                        this.floatValues5[j1] = flag ? train.attacks[l] : 0.0F;
                        this.floatValues6[j1] = flag ? train.attackMask[l] : 0.0F;
                        d0 += (double)this.floatValues2[j1];
                    }

                    this.list.add(neuroGraph.mixtureLoss(a, 3, this.floatValues, this.floatValues2, 0, 1.0F));
                    this.list.add(neuroGraph.regressionLoss(a, 15, 2, this.floatValues3, this.floatValues4, 0, 2.0F, 0.25F));
                    this.list.add(neuroGraph.binaryLoss(a, 17, this.floatValues5, this.floatValues6, 0, 0.5F));
                    if (!var6) {
                        this.computeOutputGradients(a, rows);
                    }
                }
            }

            if (var6) {
                neuroGraph.backward(this.list);
            }

            double d1 = 0.0;

            for (NeuroGraph.Output output : this.list) {
                d1 += (double)output.value[0];
            }

            return new double[]{d1, d0};
        }

        private void addNoise(float[] var1, int var2) {
            for (int i = 0; i < 54; i++) {
                var1[var2 + i] = var1[var2 + i] + 0.05F * (float)this.random.nextGaussian();
            }
        }

        private void ensureCapacity(int rows) {
            if (this.floatValues2.length < rows) {
                this.floatValues = new float[rows * 2];
                this.floatValues2 = new float[rows];
                this.floatValues3 = new float[rows * 2];
                this.floatValues4 = new float[rows];
                this.floatValues5 = new float[rows];
                this.floatValues6 = new float[rows];
                this.floatValues7 = new float[rows];
            }
        }

        private void computeOutputGradients(NeuroGraph.Output a, int rows) {
            for (int i = 0; i < rows; i++) {
                if (!(this.floatValues2[i] > 0.0F)) {
                    this.floatValues7[i] = Float.NaN;
                } else {
                    int j = 0;

                    for (int k = 1; k < 3; k++) {
                        if (a.get(i, k) > a.get(i, j)) {
                            j = k;
                        }
                    }

                    for (int l = 0; l < 2; l++) {
                        float f = a.get(i, 3 + 2 * j + l);
                        float f1 = this.floatValues[i * 2 + l];
                        this.metrics[0] = this.metrics[0] + (double)Math.abs(NeuroFeatures.unsquash(f) - NeuroFeatures.unsquash(f1)) * 0.5;
                        this.metrics[2] = this.metrics[2] + (double)Math.abs(NeuroFeatures.unsquash(f1)) * 0.5;
                    }

                    this.metrics[1]++;
                    float f2 = this.floatValues[i * 2] - a.get(i, 3 + 2 * j);
                    if (!Float.isNaN(this.floatValues7[i])) {
                        this.metrics[7] = this.metrics[7] + (double)(f2 * this.floatValues7[i]);
                        this.metrics[8] = this.metrics[8] + (double)(f2 * f2);
                    }

                    this.floatValues7[i] = f2;
                }

                if (this.floatValues4[i] > 0.0F) {
                    this.metrics[3] = this.metrics[3]
                        + Math.hypot((double)(a.get(i, 15) - this.floatValues3[i * 2]), (double)(a.get(i, 16) - this.floatValues3[i * 2 + 1]));
                    this.metrics[4]++;
                }

                if (this.floatValues6[i] > 0.0F) {
                    boolean flag = a.get(i, 17) > 0.0F;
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

        private Mode(int embed, int hidden, int heads, int window, int minutes, float rate) {
            this.embed = embed;
            this.hidden = hidden;
            this.heads = heads;
            this.window = window;
            this.minutes = minutes;
            this.rate = rate;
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
