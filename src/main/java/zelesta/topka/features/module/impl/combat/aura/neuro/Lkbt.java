package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.util.Arrays;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Lkbt {
    public static final int CONV_TAPS = 4;
    public static final int MIXTURES = 3;
    public static final int MIXTURE_WIDTH = 15;
    public static final int AIM_OUTPUT = 15;
    public static final int ATTACK_OUTPUT = 17;
    public static final int OUTPUTS = 18;
    private static final int INT_VALUE = 0;
    private static final int INT_VALUE_2 = 1;
    private static final int INT_VALUE_3 = 2;
    private static final int INT_VALUE_4 = 3;
    private static final int INT_VALUE_5 = 4;
    private static final int INT_VALUE_6 = 5;
    private static final int INT_VALUE_7 = 6;
    private static final int INT_VALUE_8 = 7;
    private static final int INT_VALUE_9 = 8;
    private static final int INT_VALUE_10 = 9;
    private static final int INT_VALUE_11 = 10;
    private static final int INT_VALUE_12 = 11;
    private static final int INT_VALUE_13 = 12;
    private static final int INT_VALUE_14 = 13;
    private static final int INT_VALUE_15 = 14;
    private static final int INT_VALUE_16 = 15;
    private static final int INT_VALUE_17 = 16;
    private static final int INT_VALUE_18 = 17;
    private static final int INT_VALUE_19 = 18;
    private static final int INT_VALUE_20 = 19;
    private static final int INT_VALUE_21 = 20;
    private static final int INT_VALUE_22 = 21;
    private static final int INT_VALUE_23 = 22;
    public static final int PARAMETER_TENSORS = 23;

    private Lkbt() {
    }

    public static float[][] initialize(Lkbt.Wdn shape, Random random) {
        int[][] dimensions = shape.dimensions();
        float[][] afloat = new float[23][];

        for (int i = 0; i < 23; i++) {
            int j = dimensions[i][0];
            int k = dimensions[i][1];
            float[] afloat1 = new float[j * k];
            afloat[i] = afloat1;
            if (j > 1 && i != 3 && i != 15) {
                float f = (float)Math.sqrt(6.0 / (double)(j + k)) * decayFor(i);

                for (int l = 0; l < afloat1.length; l++) {
                    afloat1[l] = (random.nextFloat() * 2.0F - 1.0F) * f;
                }
            }
        }

        Arrays.fill(afloat[2], 1.0F);
        Arrays.fill(afloat[13], 1.0F);
        Arrays.fill(afloat[17], 1.0F);
        Arrays.fill(afloat[20], 1.0F);

        for (int i1 = 0; i1 < shape.embed(); i1++) {
            afloat[3][i1] = 1.0F;

            for (int i2 = 1; i2 < 4; i2++) {
                afloat[3][i2 * shape.embed() + i1] = (random.nextFloat() * 2.0F - 1.0F) * 0.1F;
            }
        }

        for (int j1 = 0; j1 < shape.hidden(); j1++) {
            afloat[10][shape.hidden() + j1] = -2.0F;
        }

        for (int k1 = 0; k1 < shape.heads(); k1++) {
            for (int j2 = 0; j2 < shape.window(); j2++) {
                afloat[15][k1 * shape.window() + j2] = -0.1F * (float)j2 * (float)(k1 + 1) / (float)shape.heads();
            }
        }

        for (int l1 = 0; l1 < 3; l1++) {
            afloat[22][9 + 2 * l1] = -1.0F;
            afloat[22][9 + 2 * l1 + 1] = -1.0F;
        }

        afloat[22][16] = 0.9F;
        return afloat;
    }

    public static Lkbt.Start start(NeuroGraph neuroGraph, Lkbt.Wdn shape, int rows) {
        Lkbt.Start start = new Lkbt.Start(shape.window());

        for (int i = 0; i < start.history.length; i++) {
            start.history[i] = neuroGraph.zeros(rows, shape.embed());
        }

        start.recurrent = neuroGraph.zeros(rows, shape.hidden());
        start.state = neuroGraph.zeros(rows, shape.hidden());
        return start;
    }

    public static Lkbt.Step step(NeuroGraph neuroGraph, Lkbt.Wdn shape, NeuroGraph.Output[] outputs, NeuroGraph.Output a, Lkbt.Start start) {
        int cols = shape.hidden();
        NeuroGraph.Output a2 = neuroGraph.silu(neuroGraph.rmsNorm(neuroGraph.addRow(neuroGraph.matmul(a, outputs[0]), outputs[1]), outputs[2]));
        NeuroGraph.Output a3 = neuroGraph.mulRow(a2, outputs[3], 0);

        for (int j = 1; j < 4; j++) {
            a3 = neuroGraph.add(a3, neuroGraph.mulRow(start.history[j - 1], outputs[3], j));
        }

        a3 = neuroGraph.silu(neuroGraph.addRow(a3, outputs[4]));
        System.arraycopy(start.history, 0, start.history, 1, start.history.length - 1);
        start.history[0] = a2;
        NeuroGraph.Output a4 = neuroGraph.addRow(neuroGraph.matmul(a3, outputs[5]), outputs[7]);
        NeuroGraph.Output a5 = neuroGraph.matmul(start.recurrent, outputs[6]);
        NeuroGraph.Output a6 = neuroGraph.sigmoid(neuroGraph.add(neuroGraph.slice(a4, 0, cols), neuroGraph.slice(a5, 0, cols)));
        NeuroGraph.Output output = neuroGraph.sigmoid(neuroGraph.add(neuroGraph.slice(a4, cols, cols), neuroGraph.slice(a5, cols, cols)));
        NeuroGraph.Output b = neuroGraph.tanh(
            neuroGraph.add(neuroGraph.slice(a4, 2 * cols, cols), neuroGraph.mul(a6, neuroGraph.addRow(neuroGraph.slice(a5, 2 * cols, cols), outputs[8])))
        );
        start.recurrent = neuroGraph.lerp(start.recurrent, b, output);
        NeuroGraph.Output a7 = neuroGraph.addRow(neuroGraph.matmul(a3, outputs[9]), outputs[10]);
        start.state = neuroGraph.lerp(start.state, neuroGraph.slice(a7, 0, cols), neuroGraph.sigmoid(neuroGraph.slice(a7, cols, cols)));
        NeuroGraph.Output b2 = neuroGraph.silu(neuroGraph.addRow(neuroGraph.matmul(a3, outputs[11]), outputs[12]));
        NeuroGraph.Output a8 = neuroGraph.add(start.recurrent, neuroGraph.mul(start.state, b2));
        NeuroGraph.Output a9 = neuroGraph.matmul(neuroGraph.rmsNorm(a8, outputs[13]), outputs[14]);
        start.push(neuroGraph.slice(a9, cols, cols), neuroGraph.slice(a9, 2 * cols, cols));
        NeuroGraph.Output a10 = neuroGraph.attention(neuroGraph.slice(a9, 0, cols), start.keys, start.values, start.count, outputs[15]);
        NeuroGraph.Output a11 = neuroGraph.add(a8, neuroGraph.matmul(a10, outputs[16]));
        NeuroGraph.Output a12 = neuroGraph.matmul(neuroGraph.rmsNorm(a11, outputs[17]), outputs[18]);
        NeuroGraph.Output a13 = neuroGraph.mul(neuroGraph.silu(neuroGraph.slice(a12, 0, 2 * cols)), neuroGraph.slice(a12, 2 * cols, 2 * cols));
        NeuroGraph.Output trunk = neuroGraph.add(a11, neuroGraph.matmul(a13, outputs[19]));
        NeuroGraph.Output output2 = neuroGraph.addRow(neuroGraph.matmul(neuroGraph.rmsNorm(trunk, outputs[20]), outputs[21]), outputs[22]);
        return new Lkbt.Step(output2, trunk);
    }

    public static NeuroGraph.Output[] bind(NeuroGraph neuroGraph, Lkbt.Wdn shape, float[][] var2, float[][] gradients) {
        int[][] dimensions = shape.dimensions();
        NeuroGraph.Output[] outputs = new NeuroGraph.Output[23];

        for (int i = 0; i < 23; i++) {
            outputs[i] = neuroGraph.param(var2[i], gradients == null ? null : gradients[i], dimensions[i][0], dimensions[i][1]);
        }

        return outputs;
    }

    private static float decayFor(int var0) {
        return switch (var0) {
            case 16, 19 -> 0.5F;
            case 21 -> 0.1F;
            default -> 1.0F;
        };
    }

    @Environment(EnvType.CLIENT)
    public static final class Start {
        public final NeuroGraph.Output[] history = new NeuroGraph.Output[3];
        public final NeuroGraph.Output[] keys;
        public final NeuroGraph.Output[] values;
        public NeuroGraph.Output recurrent;
        public NeuroGraph.Output state;
        public int count;

        public Start(int var1) {
            this.keys = new NeuroGraph.Output[var1];
            this.values = new NeuroGraph.Output[var1];
        }

        public void push(NeuroGraph.Output output, NeuroGraph.Output output2) {
            if (this.count == this.keys.length) {
                System.arraycopy(this.keys, 1, this.keys, 0, this.count - 1);
                System.arraycopy(this.values, 1, this.values, 0, this.count - 1);
                this.count--;
            }

            this.keys[this.count] = output;
            this.values[this.count] = output2;
            this.count++;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Step(NeuroGraph.Output output, NeuroGraph.Output trunk) {
    }

    @Environment(EnvType.CLIENT)
    public static record Wdn(int features, int embed, int hidden, int heads, int window) {
        public int[][] dimensions() {
            int hidden = this.hidden;
            return new int[][]{
                {this.features, this.embed},
                {1, this.embed},
                {1, this.embed},
                {4, this.embed},
                {1, this.embed},
                {this.embed, 3 * hidden},
                {hidden, 3 * hidden},
                {1, 3 * hidden},
                {1, hidden},
                {this.embed, 2 * hidden},
                {1, 2 * hidden},
                {this.embed, hidden},
                {1, hidden},
                {1, hidden},
                {hidden, 3 * hidden},
                {this.heads, this.window},
                {hidden, hidden},
                {1, hidden},
                {hidden, 4 * hidden},
                {2 * hidden, hidden},
                {1, hidden},
                {hidden, 18},
                {1, 18}
            };
        }

        public int parameterCount() {
            int i = 0;

            for (int[] dimension : this.dimensions()) {
                i += dimension[0] * dimension[1];
            }

            return i;
        }

        public boolean decays(int var1) {
            int[] dimension = this.dimensions()[var1];
            return dimension[0] > 1 && var1 != 3 && var1 != 15;
        }
    }
}
