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

    public static float[][] initialize(Lkbt.Wdn var0, Random var1) {
        int[][] aint = var0.dimensions();
        float[][] afloat = new float[23][];

        for (int i = 0; i < 23; i++) {
            int j = aint[i][0];
            int k = aint[i][1];
            float[] afloat1 = new float[j * k];
            afloat[i] = afloat1;
            if (j > 1 && i != 3 && i != 15) {
                float f = (float)Math.sqrt(6.0 / (double)(j + k)) * priv_weg(i);

                for (int l = 0; l < afloat1.length; l++) {
                    afloat1[l] = (var1.nextFloat() * 2.0F - 1.0F) * f;
                }
            }
        }

        Arrays.fill(afloat[2], 1.0F);
        Arrays.fill(afloat[13], 1.0F);
        Arrays.fill(afloat[17], 1.0F);
        Arrays.fill(afloat[20], 1.0F);

        for (int i1 = 0; i1 < var0.embed(); i1++) {
            afloat[3][i1] = 1.0F;

            for (int i2 = 1; i2 < 4; i2++) {
                afloat[3][i2 * var0.embed() + i1] = (var1.nextFloat() * 2.0F - 1.0F) * 0.1F;
            }
        }

        for (int j1 = 0; j1 < var0.hidden(); j1++) {
            afloat[10][var0.hidden() + j1] = -2.0F;
        }

        for (int k1 = 0; k1 < var0.heads(); k1++) {
            for (int j2 = 0; j2 < var0.window(); j2++) {
                afloat[15][k1 * var0.window() + j2] = -0.1F * (float)j2 * (float)(k1 + 1) / (float)var0.heads();
            }
        }

        for (int l1 = 0; l1 < 3; l1++) {
            afloat[22][9 + 2 * l1] = -1.0F;
            afloat[22][9 + 2 * l1 + 1] = -1.0F;
        }

        afloat[22][16] = 0.9F;
        return afloat;
    }

    public static Lkbt.Start start(NeuroGraph var0, Lkbt.Wdn var1, int var2) {
        Lkbt.Start lkbt$start = new Lkbt.Start(var1.window());

        for (int i = 0; i < lkbt$start.history.length; i++) {
            lkbt$start.history[i] = var0.zeros(var2, var1.embed());
        }

        lkbt$start.recurrent = var0.zeros(var2, var1.hidden());
        lkbt$start.state = var0.zeros(var2, var1.hidden());
        return lkbt$start;
    }

    public static Lkbt.Step step(NeuroGraph var0, Lkbt.Wdn var1, NeuroGraph.Output[] var2, NeuroGraph.Output var3, Lkbt.Start var4) {
        int i = var1.hidden();
        NeuroGraph.Output neurograph$output = var0.silu(var0.rmsNorm(var0.addRow(var0.matmul(var3, var2[0]), var2[1]), var2[2]));
        NeuroGraph.Output neurograph$output1 = var0.mulRow(neurograph$output, var2[3], 0);

        for (int j = 1; j < 4; j++) {
            neurograph$output1 = var0.add(neurograph$output1, var0.mulRow(var4.history[j - 1], var2[3], j));
        }

        neurograph$output1 = var0.silu(var0.addRow(neurograph$output1, var2[4]));
        System.arraycopy(var4.history, 0, var4.history, 1, var4.history.length - 1);
        var4.history[0] = neurograph$output;
        NeuroGraph.Output neurograph$output16 = var0.addRow(var0.matmul(neurograph$output1, var2[5]), var2[7]);
        NeuroGraph.Output neurograph$output2 = var0.matmul(var4.recurrent, var2[6]);
        NeuroGraph.Output neurograph$output3 = var0.sigmoid(var0.add(var0.slice(neurograph$output16, 0, i), var0.slice(neurograph$output2, 0, i)));
        NeuroGraph.Output neurograph$output4 = var0.sigmoid(var0.add(var0.slice(neurograph$output16, i, i), var0.slice(neurograph$output2, i, i)));
        NeuroGraph.Output neurograph$output5 = var0.tanh(
            var0.add(var0.slice(neurograph$output16, 2 * i, i), var0.mul(neurograph$output3, var0.addRow(var0.slice(neurograph$output2, 2 * i, i), var2[8])))
        );
        var4.recurrent = var0.lerp(var4.recurrent, neurograph$output5, neurograph$output4);
        NeuroGraph.Output neurograph$output6 = var0.addRow(var0.matmul(neurograph$output1, var2[9]), var2[10]);
        var4.state = var0.lerp(var4.state, var0.slice(neurograph$output6, 0, i), var0.sigmoid(var0.slice(neurograph$output6, i, i)));
        NeuroGraph.Output neurograph$output7 = var0.silu(var0.addRow(var0.matmul(neurograph$output1, var2[11]), var2[12]));
        NeuroGraph.Output neurograph$output8 = var0.add(var4.recurrent, var0.mul(var4.state, neurograph$output7));
        NeuroGraph.Output neurograph$output9 = var0.matmul(var0.rmsNorm(neurograph$output8, var2[13]), var2[14]);
        var4.push(var0.slice(neurograph$output9, i, i), var0.slice(neurograph$output9, 2 * i, i));
        NeuroGraph.Output neurograph$output10 = var0.attention(var0.slice(neurograph$output9, 0, i), var4.keys, var4.values, var4.count, var2[15]);
        NeuroGraph.Output neurograph$output11 = var0.add(neurograph$output8, var0.matmul(neurograph$output10, var2[16]));
        NeuroGraph.Output neurograph$output12 = var0.matmul(var0.rmsNorm(neurograph$output11, var2[17]), var2[18]);
        NeuroGraph.Output neurograph$output13 = var0.mul(var0.silu(var0.slice(neurograph$output12, 0, 2 * i)), var0.slice(neurograph$output12, 2 * i, 2 * i));
        NeuroGraph.Output neurograph$output14 = var0.add(neurograph$output11, var0.matmul(neurograph$output13, var2[19]));
        NeuroGraph.Output neurograph$output15 = var0.addRow(var0.matmul(var0.rmsNorm(neurograph$output14, var2[20]), var2[21]), var2[22]);
        return new Lkbt.Step(neurograph$output15, neurograph$output14);
    }

    public static NeuroGraph.Output[] bind(NeuroGraph var0, Lkbt.Wdn var1, float[][] var2, float[][] var3) {
        int[][] aint = var1.dimensions();
        NeuroGraph.Output[] aneurograph$output = new NeuroGraph.Output[23];

        for (int i = 0; i < 23; i++) {
            aneurograph$output[i] = var0.param(var2[i], var3 == null ? null : var3[i], aint[i][0], aint[i][1]);
        }

        return aneurograph$output;
    }

    private static float priv_weg(int var0) {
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

        public void push(NeuroGraph.Output var1, NeuroGraph.Output var2) {
            if (this.count == this.keys.length) {
                System.arraycopy(this.keys, 1, this.keys, 0, this.count - 1);
                System.arraycopy(this.values, 1, this.values, 0, this.count - 1);
                this.count--;
            }

            this.keys[this.count] = var1;
            this.values[this.count] = var2;
            this.count++;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Step(NeuroGraph.Output output, NeuroGraph.Output trunk) {
    }

    @Environment(EnvType.CLIENT)
    public static record Wdn(int features, int embed, int hidden, int heads, int window) {
        public int[][] dimensions() {
            int i = this.hidden;
            return new int[][]{
                {this.features, this.embed},
                {1, this.embed},
                {1, this.embed},
                {4, this.embed},
                {1, this.embed},
                {this.embed, 3 * i},
                {i, 3 * i},
                {1, 3 * i},
                {1, i},
                {this.embed, 2 * i},
                {1, 2 * i},
                {this.embed, i},
                {1, i},
                {1, i},
                {i, 3 * i},
                {this.heads, this.window},
                {i, i},
                {1, i},
                {i, 4 * i},
                {2 * i, i},
                {1, i},
                {i, 18},
                {1, 18}
            };
        }

        public int parameterCount() {
            int i = 0;

            for (int[] aint : this.dimensions()) {
                i += aint[0] * aint[1];
            }

            return i;
        }

        public boolean decays(int var1) {
            int[] aint = this.dimensions()[var1];
            return aint[0] > 1 && var1 != 3 && var1 != 15;
        }
    }
}
