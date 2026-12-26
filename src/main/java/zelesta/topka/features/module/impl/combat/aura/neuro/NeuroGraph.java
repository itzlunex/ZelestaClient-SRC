package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NeuroGraph {
    private static final float FLOAT_VALUE = 1.0E-5F;
    private static final float FLOAT_VALUE_2 = 0.9189385F;
    public static final float MIN_LOG_STD = -5.0F;
    public static final float MAX_LOG_STD = 1.5F;
    private final boolean flag;
    private final List<NeuroGraph.Output> list = new ArrayList<>();
    private final List<float[]> list2 = new ArrayList<>();
    private int intValue;
    private int intValue2;

    public NeuroGraph(boolean var1) {
        this.flag = var1;
    }

    public void clear() {
        this.intValue = 0;
        this.intValue2 = 0;
    }

    public NeuroGraph.Output add(NeuroGraph.Output var1, NeuroGraph.Output var2) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.ADD, var1.rows, var1.cols, var1, var2, null);
        int i = 0;

        for (int j = var1.rows * var1.cols; i < j; i++) {
            neurograph$output.value[i] = var1.value[i] + var2.value[i];
        }

        return neurograph$output;
    }

    public NeuroGraph.Output constant(float[] var1, int var2, int var3) {
        NeuroGraph.Output neurograph$output = this.input(var2, var3);
        System.arraycopy(var1, 0, neurograph$output.value, 0, var2 * var3);
        return neurograph$output;
    }

    public NeuroGraph.Output param(float[] var1, float[] var2, int var3, int var4) {
        NeuroGraph.Output neurograph$output = this.priv_bbek();
        neurograph$output.op = NeuroGraph.Mode_pk.PARAM;
        neurograph$output.rows = var3;
        neurograph$output.cols = var4;
        neurograph$output.a = neurograph$output.b = neurograph$output.c = null;
        neurograph$output.keys = neurograph$output.values = null;
        neurograph$output.value = var1;
        neurograph$output.tracked = this.flag && var2 != null;
        neurograph$output.grad = neurograph$output.tracked ? var2 : null;
        return neurograph$output;
    }

    public NeuroGraph.Output input(int var1, int var2) {
        return this.priv_aaek(NeuroGraph.Mode_pk.INPUT, var1, var2, null, null, null);
    }

    public NeuroGraph.Output slice(NeuroGraph.Output var1, int var2, int var3) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.SLICE, var1.rows, var3, var1, null, null);
        neurograph$output.offset = var2;

        for (int i = 0; i < var1.rows; i++) {
            System.arraycopy(var1.value, i * var1.cols + var2, neurograph$output.value, i * var3, var3);
        }

        return neurograph$output;
    }

    public NeuroGraph.Output tanh(NeuroGraph.Output var1) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.TANH, var1.rows, var1.cols, var1, null, null);
        int i = 0;

        for (int j = var1.rows * var1.cols; i < j; i++) {
            neurograph$output.value[i] = (float)Math.tanh((double)var1.value[i]);
        }

        return neurograph$output;
    }

    public NeuroGraph.Output zeros(int var1, int var2) {
        NeuroGraph.Output neurograph$output = this.input(var1, var2);
        Arrays.fill(neurograph$output.value, 0, var1 * var2, 0.0F);
        return neurograph$output;
    }

    public NeuroGraph.Output mul(NeuroGraph.Output var1, NeuroGraph.Output var2) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.MUL, var1.rows, var1.cols, var1, var2, null);
        int i = 0;

        for (int j = var1.rows * var1.cols; i < j; i++) {
            neurograph$output.value[i] = var1.value[i] * var2.value[i];
        }

        return neurograph$output;
    }

    public void backward(List<NeuroGraph.Output> var1) {
        for (NeuroGraph.Output neurograph$output : var1) {
            if (neurograph$output.tracked) {
                neurograph$output.grad[0]++;
            }
        }

        for (int i = this.intValue - 1; i >= 0; i--) {
            NeuroGraph.Output neurograph$output1 = this.list.get(i);
            if (neurograph$output1.tracked && neurograph$output1.op != NeuroGraph.Mode_pk.PARAM && neurograph$output1.op != NeuroGraph.Mode_pk.INPUT) {
                this.priv_mek(neurograph$output1);
            }
        }
    }

    private NeuroGraph.Output priv_bbek() {
        if (this.intValue == this.list.size()) {
            this.list.add(new NeuroGraph.Output());
        }

        return this.list.get(this.intValue++);
    }

    private void priv_mek(NeuroGraph.Output var1) {
        NeuroGraph.Output neurograph$output = var1.a;
        NeuroGraph.Output neurograph$output1 = var1.b;
        NeuroGraph.Output neurograph$output2 = var1.c;
        float[] afloat = var1.grad;
        int i = var1.rows * var1.cols;
        switch (var1.op) {
            case MATMUL:
                int l3 = neurograph$output.cols;
                int i5 = var1.cols;

                for (int k5 = 0; k5 < var1.rows; k5++) {
                    int l5 = k5 * i5;
                    int j6 = k5 * l3;

                    for (int k6 = 0; k6 < l3; k6++) {
                        int l6 = k6 * i5;
                        if (neurograph$output.tracked) {
                            float f4 = 0.0F;

                            for (int i1 = 0; i1 < i5; i1++) {
                                f4 += afloat[l5 + i1] * neurograph$output1.value[l6 + i1];
                            }

                            neurograph$output.grad[j6 + k6] = neurograph$output.grad[j6 + k6] + f4;
                        }

                        if (neurograph$output1.tracked) {
                            float f8 = neurograph$output.value[j6 + k6];
                            if (f8 != 0.0F) {
                                for (int i7 = 0; i7 < i5; i7++) {
                                    neurograph$output1.grad[l6 + i7] = neurograph$output1.grad[l6 + i7] + f8 * afloat[l5 + i7];
                                }
                            }
                        }
                    }
                }
                break;
            case ADD_ROW:
                int k3 = var1.cols;

                for (int l4 = 0; l4 < i; l4++) {
                    if (neurograph$output.tracked) {
                        neurograph$output.grad[l4] = neurograph$output.grad[l4] + afloat[l4];
                    }

                    if (neurograph$output1.tracked) {
                        neurograph$output1.grad[l4 % k3] = neurograph$output1.grad[l4 % k3] + afloat[l4];
                    }
                }
                break;
            case ADD:
                for (int j3 = 0; j3 < i; j3++) {
                    if (neurograph$output.tracked) {
                        neurograph$output.grad[j3] = neurograph$output.grad[j3] + afloat[j3];
                    }

                    if (neurograph$output1.tracked) {
                        neurograph$output1.grad[j3] = neurograph$output1.grad[j3] + afloat[j3];
                    }
                }
                break;
            case MUL:
                for (int i3 = 0; i3 < i; i3++) {
                    if (neurograph$output.tracked) {
                        neurograph$output.grad[i3] = neurograph$output.grad[i3] + afloat[i3] * neurograph$output1.value[i3];
                    }

                    if (neurograph$output1.tracked) {
                        neurograph$output1.grad[i3] = neurograph$output1.grad[i3] + afloat[i3] * neurograph$output.value[i3];
                    }
                }
                break;
            case MUL_ROW:
                int l2 = var1.cols;

                for (int k4 = 0; k4 < i; k4++) {
                    int j5 = var1.offset + k4 % l2;
                    if (neurograph$output.tracked) {
                        neurograph$output.grad[k4] = neurograph$output.grad[k4] + afloat[k4] * neurograph$output1.value[j5];
                    }

                    if (neurograph$output1.tracked) {
                        neurograph$output1.grad[j5] = neurograph$output1.grad[j5] + afloat[k4] * neurograph$output.value[k4];
                    }
                }
                break;
            case SIGMOID:
                for (int k2 = 0; k2 < i; k2++) {
                    neurograph$output.grad[k2] = neurograph$output.grad[k2] + afloat[k2] * var1.value[k2] * (1.0F - var1.value[k2]);
                }
                break;
            case TANH:
                for (int j2 = 0; j2 < i; j2++) {
                    neurograph$output.grad[j2] = neurograph$output.grad[j2] + afloat[j2] * (1.0F - var1.value[j2] * var1.value[j2]);
                }
                break;
            case SILU:
                for (int i2 = 0; i2 < i; i2++) {
                    float f5 = sigmoid(neurograph$output.value[i2]);
                    neurograph$output.grad[i2] = neurograph$output.grad[i2] + afloat[i2] * (f5 + neurograph$output.value[i2] * f5 * (1.0F - f5));
                }
                break;
            case LERP:
                for (int l1 = 0; l1 < i; l1++) {
                    if (neurograph$output.tracked) {
                        neurograph$output.grad[l1] = neurograph$output.grad[l1] + afloat[l1] * (1.0F - neurograph$output2.value[l1]);
                    }

                    if (neurograph$output1.tracked) {
                        neurograph$output1.grad[l1] = neurograph$output1.grad[l1] + afloat[l1] * neurograph$output2.value[l1];
                    }

                    if (neurograph$output2.tracked) {
                        neurograph$output2.grad[l1] = neurograph$output2.grad[l1] + afloat[l1] * (neurograph$output1.value[l1] - neurograph$output.value[l1]);
                    }
                }
                break;
            case RMS_NORM:
                int k1 = var1.cols;

                for (int j4 = 0; j4 < var1.rows; j4++) {
                    float f6 = var1.cache[j4];
                    float f1 = 0.0F;

                    for (int l = 0; l < k1; l++) {
                        float f2 = neurograph$output.value[j4 * k1 + l] * f6;
                        float f3 = afloat[j4 * k1 + l];
                        if (neurograph$output1.tracked) {
                            neurograph$output1.grad[l] = neurograph$output1.grad[l] + f3 * f2;
                        }

                        f1 += f3 * neurograph$output1.value[l] * f2;
                    }

                    if (neurograph$output.tracked) {
                        f1 /= (float)k1;

                        for (int i6 = 0; i6 < k1; i6++) {
                            float f7 = neurograph$output.value[j4 * k1 + i6] * f6;
                            neurograph$output.grad[j4 * k1 + i6] = neurograph$output.grad[j4 * k1 + i6]
                                + f6 * (afloat[j4 * k1 + i6] * neurograph$output1.value[i6] - f7 * f1);
                        }
                    }
                }
                break;
            case SLICE:
                for (int j1 = 0; j1 < var1.rows; j1++) {
                    for (int i4 = 0; i4 < var1.cols; i4++) {
                        neurograph$output.grad[j1 * neurograph$output.cols + var1.offset + i4] = neurograph$output.grad[j1 * neurograph$output.cols
                                + var1.offset
                                + i4]
                            + afloat[j1 * var1.cols + i4];
                    }
                }
                break;
            case ATTENTION:
                this.priv_nek(var1);
                break;
            case LOSS:
                float f = afloat[0];
                int j = neurograph$output.rows * neurograph$output.cols;

                for (int k = 0; k < j; k++) {
                    neurograph$output.grad[k] = neurograph$output.grad[k] + f * var1.cache[k];
                }
        }
    }

    private NeuroGraph.Output priv_aaek(NeuroGraph.Mode_pk var1, int var2, int var3, NeuroGraph.Output var4, NeuroGraph.Output var5, NeuroGraph.Output var6) {
        NeuroGraph.Output neurograph$output = this.priv_bbek();
        neurograph$output.op = var1;
        neurograph$output.rows = var2;
        neurograph$output.cols = var3;
        neurograph$output.a = var4;
        neurograph$output.b = var5;
        neurograph$output.c = var6;
        neurograph$output.keys = neurograph$output.values = null;
        neurograph$output.cache = null;
        neurograph$output.value = this.priv_ael(var2 * var3, false);
        neurograph$output.tracked = this.flag && (var4 != null && var4.tracked || var5 != null && var5.tracked || var6 != null && var6.tracked);
        neurograph$output.grad = neurograph$output.tracked ? this.priv_ael(var2 * var3, true) : null;
        return neurograph$output;
    }

    private NeuroGraph.Output priv_yek(NeuroGraph.Output var1) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.LOSS, 1, 1, var1, null, null);
        neurograph$output.value[0] = 0.0F;
        neurograph$output.cache = neurograph$output.tracked ? this.priv_ael(var1.rows * var1.cols, true) : null;
        return neurograph$output;
    }

    private float[] priv_ael(int var1, boolean var2) {
        float[] afloat;
        if (this.intValue2 < this.list2.size() && this.list2.get(this.intValue2).length >= var1) {
            afloat = this.list2.get(this.intValue2);
            if (var2) {
                Arrays.fill(afloat, 0, var1, 0.0F);
            }
        } else {
            afloat = new float[var1];
            if (this.intValue2 < this.list2.size()) {
                this.list2.set(this.intValue2, afloat);
            } else {
                this.list2.add(afloat);
            }
        }

        this.intValue2++;
        return afloat;
    }

    public NeuroGraph.Output binaryLoss(NeuroGraph.Output var1, int var2, float[] var3, float[] var4, int var5, float var6) {
        NeuroGraph.Output neurograph$output = this.priv_yek(var1);
        double d0 = 0.0;

        for (int i = 0; i < var1.rows; i++) {
            float f = var4[var5 + i] * var6;
            if (f != 0.0F) {
                int j = i * var1.cols + var2;
                float f1 = var1.value[j];
                float f2 = var3[var5 + i];
                d0 += (double)f * ((double)(Math.max(f1, 0.0F) - f1 * f2) + Math.log1p(Math.exp((double)(-Math.abs(f1)))));
                if (neurograph$output.cache != null) {
                    neurograph$output.cache[j] = f * (sigmoid(f1) - f2);
                }
            }
        }

        neurograph$output.value[0] = (float)d0;
        return neurograph$output;
    }

    private void priv_nek(NeuroGraph.Output var1) {
        NeuroGraph.Output neurograph$output = var1.a;
        NeuroGraph.Output neurograph$output1 = var1.b;
        int i = var1.offset;
        int j = neurograph$output1.rows;
        int k = neurograph$output1.cols;
        int l = neurograph$output.cols;
        int i1 = l / j;
        float f = 1.0F / (float)Math.sqrt((double)i1);
        float[] afloat = var1.grad;
        float[] afloat1 = new float[i];

        for (int j1 = 0; j1 < neurograph$output.rows; j1++) {
            for (int k1 = 0; k1 < j; k1++) {
                int l1 = j1 * l + k1 * i1;
                int i2 = (j1 * j + k1) * i;
                float f1 = 0.0F;

                for (int j2 = 0; j2 < i; j2++) {
                    float f2 = var1.cache[i2 + j2];
                    NeuroGraph.Output neurograph$output2 = var1.values[j2];
                    float f3 = 0.0F;

                    for (int k2 = 0; k2 < i1; k2++) {
                        f3 += afloat[l1 + k2] * neurograph$output2.value[l1 + k2];
                        if (neurograph$output2.tracked) {
                            neurograph$output2.grad[l1 + k2] = neurograph$output2.grad[l1 + k2] + f2 * afloat[l1 + k2];
                        }
                    }

                    afloat1[j2] = f3;
                    f1 += f2 * f3;
                }

                for (int l2 = 0; l2 < i; l2++) {
                    float f4 = var1.cache[i2 + l2] * (afloat1[l2] - f1);
                    if (neurograph$output1.tracked) {
                        neurograph$output1.grad[k1 * k + (i - 1 - l2)] = neurograph$output1.grad[k1 * k + (i - 1 - l2)] + f4;
                    }

                    NeuroGraph.Output neurograph$output3 = var1.keys[l2];
                    float f5 = f4 * f;

                    for (int i3 = 0; i3 < i1; i3++) {
                        if (neurograph$output.tracked) {
                            neurograph$output.grad[l1 + i3] = neurograph$output.grad[l1 + i3] + f5 * neurograph$output3.value[l1 + i3];
                        }

                        if (neurograph$output3.tracked) {
                            neurograph$output3.grad[l1 + i3] = neurograph$output3.grad[l1 + i3] + f5 * neurograph$output.value[l1 + i3];
                        }
                    }
                }
            }
        }
    }

    public NeuroGraph.Output silu(NeuroGraph.Output var1) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.SILU, var1.rows, var1.cols, var1, null, null);
        int i = 0;

        for (int j = var1.rows * var1.cols; i < j; i++) {
            neurograph$output.value[i] = var1.value[i] * sigmoid(var1.value[i]);
        }

        return neurograph$output;
    }

    public NeuroGraph.Output rmsNorm(NeuroGraph.Output var1, NeuroGraph.Output var2) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.RMS_NORM, var1.rows, var1.cols, var1, var2, null);
        neurograph$output.cache = this.priv_ael(var1.rows, false);
        int i = var1.cols;

        for (int j = 0; j < var1.rows; j++) {
            float f = 0.0F;

            for (int k = 0; k < i; k++) {
                f += var1.value[j * i + k] * var1.value[j * i + k];
            }

            float f1 = 1.0F / (float)Math.sqrt((double)(f / (float)i + 1.0E-5F));
            neurograph$output.cache[j] = f1;

            for (int l = 0; l < i; l++) {
                neurograph$output.value[j * i + l] = var1.value[j * i + l] * f1 * var2.value[l];
            }
        }

        return neurograph$output;
    }

    public NeuroGraph.Output sigmoid(NeuroGraph.Output var1) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.SIGMOID, var1.rows, var1.cols, var1, null, null);
        int i = 0;

        for (int j = var1.rows * var1.cols; i < j; i++) {
            neurograph$output.value[i] = sigmoid(var1.value[i]);
        }

        return neurograph$output;
    }

    public static float sigmoid(float var0) {
        if (var0 >= 0.0F) {
            return 1.0F / (1.0F + (float)Math.exp((double)(-var0)));
        } else {
            float f = (float)Math.exp((double)var0);
            return f / (1.0F + f);
        }
    }

    public NeuroGraph.Output matmul(NeuroGraph.Output var1, NeuroGraph.Output var2) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.MATMUL, var1.rows, var2.cols, var1, var2, null);
        int i = var1.cols;
        int j = var2.cols;
        float[] afloat = var1.value;
        float[] afloat1 = var2.value;
        float[] afloat2 = neurograph$output.value;

        for (int k = 0; k < var1.rows; k++) {
            int l = k * j;
            Arrays.fill(afloat2, l, l + j, 0.0F);
            int i1 = k * i;

            for (int j1 = 0; j1 < i; j1++) {
                float f = afloat[i1 + j1];
                if (f != 0.0F) {
                    int k1 = j1 * j;

                    for (int l1 = 0; l1 < j; l1++) {
                        afloat2[l + l1] = afloat2[l + l1] + f * afloat1[k1 + l1];
                    }
                }
            }
        }

        return neurograph$output;
    }

    public NeuroGraph.Output mulRow(NeuroGraph.Output var1, NeuroGraph.Output var2, int var3) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.MUL_ROW, var1.rows, var1.cols, var1, var2, null);
        neurograph$output.offset = var3 * var1.cols;
        int i = var1.cols;

        for (int j = 0; j < var1.rows; j++) {
            for (int k = 0; k < i; k++) {
                neurograph$output.value[j * i + k] = var1.value[j * i + k] * var2.value[neurograph$output.offset + k];
            }
        }

        return neurograph$output;
    }

    public NeuroGraph.Output addRow(NeuroGraph.Output var1, NeuroGraph.Output var2) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.ADD_ROW, var1.rows, var1.cols, var1, var2, null);
        int i = var1.cols;

        for (int j = 0; j < var1.rows; j++) {
            for (int k = 0; k < i; k++) {
                neurograph$output.value[j * i + k] = var1.value[j * i + k] + var2.value[k];
            }
        }

        return neurograph$output;
    }

    public NeuroGraph.Output lerp(NeuroGraph.Output var1, NeuroGraph.Output var2, NeuroGraph.Output var3) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.LERP, var1.rows, var1.cols, var1, var2, var3);
        int i = 0;

        for (int j = var1.rows * var1.cols; i < j; i++) {
            neurograph$output.value[i] = var1.value[i] + var3.value[i] * (var2.value[i] - var1.value[i]);
        }

        return neurograph$output;
    }

    public NeuroGraph.Output attention(NeuroGraph.Output var1, NeuroGraph.Output[] var2, NeuroGraph.Output[] var3, int var4, NeuroGraph.Output var5) {
        NeuroGraph.Output neurograph$output = this.priv_aaek(NeuroGraph.Mode_pk.ATTENTION, var1.rows, var1.cols, var1, var5, null);
        neurograph$output.keys = Arrays.copyOf(var2, var4);
        neurograph$output.values = Arrays.copyOf(var3, var4);

        for (int i = 0; i < var4; i++) {
            neurograph$output.tracked = neurograph$output.tracked | (var2[i].tracked || var3[i].tracked);
        }

        if (neurograph$output.tracked && neurograph$output.grad == null) {
            neurograph$output.grad = this.priv_ael(neurograph$output.rows * neurograph$output.cols, true);
        }

        int l2 = var5.rows;
        int j = var5.cols;
        int k = var1.cols;
        int l = k / l2;
        float f = 1.0F / (float)Math.sqrt((double)l);
        neurograph$output.cache = this.priv_ael(var1.rows * l2 * var4, false);
        neurograph$output.offset = var4;
        Arrays.fill(neurograph$output.value, 0, var1.rows * k, 0.0F);

        for (int i1 = 0; i1 < var1.rows; i1++) {
            for (int j1 = 0; j1 < l2; j1++) {
                int k1 = i1 * k + j1 * l;
                int l1 = (i1 * l2 + j1) * var4;
                float f1 = Float.NEGATIVE_INFINITY;

                for (int i2 = 0; i2 < var4; i2++) {
                    float[] afloat = var2[i2].value;
                    float f2 = 0.0F;

                    for (int j2 = 0; j2 < l; j2++) {
                        f2 += var1.value[k1 + j2] * afloat[k1 + j2];
                    }

                    f2 = f2 * f + var5.value[j1 * j + (var4 - 1 - i2)];
                    neurograph$output.cache[l1 + i2] = f2;
                    f1 = Math.max(f1, f2);
                }

                float f3 = 0.0F;

                for (int i3 = 0; i3 < var4; i3++) {
                    float f4 = (float)Math.exp((double)(neurograph$output.cache[l1 + i3] - f1));
                    neurograph$output.cache[l1 + i3] = f4;
                    f3 += f4;
                }

                for (int j3 = 0; j3 < var4; j3++) {
                    float f5 = neurograph$output.cache[l1 + j3] / f3;
                    neurograph$output.cache[l1 + j3] = f5;
                    float[] afloat1 = var3[j3].value;

                    for (int k2 = 0; k2 < l; k2++) {
                        neurograph$output.value[k1 + k2] = neurograph$output.value[k1 + k2] + f5 * afloat1[k1 + k2];
                    }
                }
            }
        }

        return neurograph$output;
    }

    public NeuroGraph.Output mixtureLoss(NeuroGraph.Output var1, int var2, float[] var3, float[] var4, int var5, float var6) {
        NeuroGraph.Output neurograph$output = this.priv_yek(var1);
        int i = var1.cols;
        float[] afloat = new float[var2];
        float[] afloat1 = new float[var2];
        double d0 = 0.0;

        for (int j = 0; j < var1.rows; j++) {
            float f = var4[var5 + j] * var6;
            if (f != 0.0F) {
                int k = j * i;
                float f1 = Float.NEGATIVE_INFINITY;

                for (int l = 0; l < var2; l++) {
                    f1 = Math.max(f1, var1.value[k + l]);
                }

                float f9 = 0.0F;

                for (int i1 = 0; i1 < var2; i1++) {
                    afloat[i1] = (float)Math.exp((double)(var1.value[k + i1] - f1));
                    f9 += afloat[i1];
                }

                float f10 = Float.NEGATIVE_INFINITY;

                for (int j1 = 0; j1 < var2; j1++) {
                    afloat[j1] /= f9;
                    float f2 = (float)Math.log((double)Math.max(afloat[j1], 1.0E-12F));

                    for (int k1 = 0; k1 < 2; k1++) {
                        float f3 = Math.clamp(var1.value[k + 3 * var2 + 2 * j1 + k1], -5.0F, 1.5F);
                        float f4 = (var3[(var5 + j) * 2 + k1] - var1.value[k + var2 + 2 * j1 + k1]) * (float)Math.exp((double)(-f3));
                        f2 += -0.5F * f4 * f4 - f3 - 0.9189385F;
                    }

                    afloat1[j1] = f2;
                    f10 = Math.max(f10, f2);
                }

                float f11 = 0.0F;

                for (int l1 = 0; l1 < var2; l1++) {
                    f11 += (float)Math.exp((double)(afloat1[l1] - f10));
                }

                d0 -= (double)f * ((double)f10 + Math.log((double)f11));
                if (neurograph$output.cache != null) {
                    for (int i2 = 0; i2 < var2; i2++) {
                        float f12 = (float)Math.exp((double)(afloat1[i2] - f10)) / f11;
                        neurograph$output.cache[k + i2] = f * (afloat[i2] - f12);

                        for (int j2 = 0; j2 < 2; j2++) {
                            int k2 = k + 3 * var2 + 2 * i2 + j2;
                            float f5 = var1.value[k2];
                            float f6 = Math.clamp(f5, -5.0F, 1.5F);
                            float f7 = (float)Math.exp((double)(-2.0F * f6));
                            float f8 = var3[(var5 + j) * 2 + j2] - var1.value[k + var2 + 2 * i2 + j2];
                            neurograph$output.cache[k + var2 + 2 * i2 + j2] = -f * f12 * f8 * f7;
                            boolean flagx = f5 < -5.0F || f5 > 1.5F;
                            neurograph$output.cache[k2] = flagx ? 0.0F : -f * f12 * (f8 * f8 * f7 - 1.0F);
                        }
                    }
                }
            }
        }

        neurograph$output.value[0] = (float)d0;
        return neurograph$output;
    }

    public NeuroGraph.Output regressionLoss(NeuroGraph.Output var1, int var2, int var3, float[] var4, float[] var5, int var6, float var7, float var8) {
        NeuroGraph.Output neurograph$output = this.priv_yek(var1);
        double d0 = 0.0;

        for (int i = 0; i < var1.rows; i++) {
            float f = var5[var6 + i] * var7;
            if (f != 0.0F) {
                for (int j = 0; j < var3; j++) {
                    int k = i * var1.cols + var2 + j;
                    float f1 = var1.value[k] - var4[(var6 + i) * var3 + j];
                    float f2 = Math.abs(f1);
                    d0 += (double)(f * (f2 <= var8 ? 0.5F * f1 * f1 : var8 * (f2 - 0.5F * var8)));
                    if (neurograph$output.cache != null) {
                        neurograph$output.cache[k] = f * Math.clamp(f1, -var8, var8);
                    }
                }
            }
        }

        neurograph$output.value[0] = (float)d0;
        return neurograph$output;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_pk {
        INPUT,
        PARAM,
        MATMUL,
        ADD_ROW,
        ADD,
        MUL,
        MUL_ROW,
        SIGMOID,
        TANH,
        SILU,
        LERP,
        RMS_NORM,
        SLICE,
        ATTENTION,
        LOSS;
    }

    @Environment(EnvType.CLIENT)
    public static final class Output {
        public NeuroGraph.Mode_pk op;
        public int rows;
        public int cols;
        public float[] value;
        public float[] grad;
        public float[] cache;
        public NeuroGraph.Output a;
        public NeuroGraph.Output b;
        public NeuroGraph.Output c;
        public NeuroGraph.Output[] keys;
        public NeuroGraph.Output[] values;
        public int offset;
        public boolean tracked;

        public float get(int var1, int var2) {
            return this.value[var1 * this.cols + var2];
        }
    }
}
