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

    public NeuroGraph.Output add(NeuroGraph.Output recurrent, NeuroGraph.Output b) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.ADD, recurrent.rows, recurrent.cols, recurrent, b, null);
        int i = 0;

        for (int j = recurrent.rows * recurrent.cols; i < j; i++) {
            node.value[i] = recurrent.value[i] + b.value[i];
        }

        return node;
    }

    public NeuroGraph.Output constant(float[] var1, int rows, int cols) {
        NeuroGraph.Output output = this.input(rows, cols);
        System.arraycopy(var1, 0, output.value, 0, rows * cols);
        return output;
    }

    public NeuroGraph.Output param(float[] var1, float[] gradient, int rows, int cols) {
        NeuroGraph.Output output = this.nextOutput();
        output.op = NeuroGraph.Mode_pk.PARAM;
        output.rows = rows;
        output.cols = cols;
        output.a = output.b = output.c = null;
        output.keys = output.values = null;
        output.value = var1;
        output.tracked = this.flag && gradient != null;
        output.grad = output.tracked ? gradient : null;
        return output;
    }

    public NeuroGraph.Output input(int rows, int cols) {
        return this.createNode(NeuroGraph.Mode_pk.INPUT, rows, cols, null, null, null);
    }

    public NeuroGraph.Output slice(NeuroGraph.Output a, int offset, int offset2) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.SLICE, a.rows, offset2, a, null, null);
        node.offset = offset;

        for (int i = 0; i < a.rows; i++) {
            System.arraycopy(a.value, i * a.cols + offset, node.value, i * offset2, offset2);
        }

        return node;
    }

    public NeuroGraph.Output tanh(NeuroGraph.Output a) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.TANH, a.rows, a.cols, a, null, null);
        int i = 0;

        for (int j = a.rows * a.cols; i < j; i++) {
            node.value[i] = (float)Math.tanh((double)a.value[i]);
        }

        return node;
    }

    public NeuroGraph.Output zeros(int rows, int cols) {
        NeuroGraph.Output output = this.input(rows, cols);
        Arrays.fill(output.value, 0, rows * cols, 0.0F);
        return output;
    }

    public NeuroGraph.Output mul(NeuroGraph.Output state, NeuroGraph.Output b) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.MUL, state.rows, state.cols, state, b, null);
        int i = 0;

        for (int j = state.rows * state.cols; i < j; i++) {
            node.value[i] = state.value[i] * b.value[i];
        }

        return node;
    }

    public void backward(List<NeuroGraph.Output> list) {
        for (NeuroGraph.Output output : list) {
            if (output.tracked) {
                output.grad[0]++;
            }
        }

        for (int i = this.intValue - 1; i >= 0; i--) {
            NeuroGraph.Output output = this.list.get(i);
            if (output.tracked && output.op != NeuroGraph.Mode_pk.PARAM && output.op != NeuroGraph.Mode_pk.INPUT) {
                this.backpropagate(output);
            }
        }
    }

    private NeuroGraph.Output nextOutput() {
        if (this.intValue == this.list.size()) {
            this.list.add(new NeuroGraph.Output());
        }

        return this.list.get(this.intValue++);
    }

    private void backpropagate(NeuroGraph.Output output) {
        NeuroGraph.Output a = output.a;
        NeuroGraph.Output b = output.b;
        NeuroGraph.Output output2 = output.c;
        float[] grad = output.grad;
        int i = output.rows * output.cols;
        switch (output.op) {
            case MATMUL:
                int cols = a.cols;
                int cols2 = output.cols;

                for (int k5 = 0; k5 < output.rows; k5++) {
                    int l5 = k5 * cols2;
                    int j6 = k5 * cols;

                    for (int k6 = 0; k6 < cols; k6++) {
                        int l6 = k6 * cols2;
                        if (a.tracked) {
                            float f4 = 0.0F;

                            for (int i1 = 0; i1 < cols2; i1++) {
                                f4 += grad[l5 + i1] * b.value[l6 + i1];
                            }

                            a.grad[j6 + k6] = a.grad[j6 + k6] + f4;
                        }

                        if (b.tracked) {
                            float f8 = a.value[j6 + k6];
                            if (f8 != 0.0F) {
                                for (int i7 = 0; i7 < cols2; i7++) {
                                    b.grad[l6 + i7] = b.grad[l6 + i7] + f8 * grad[l5 + i7];
                                }
                            }
                        }
                    }
                }
                break;
            case ADD_ROW:
                int cols3 = output.cols;

                for (int l4 = 0; l4 < i; l4++) {
                    if (a.tracked) {
                        a.grad[l4] = a.grad[l4] + grad[l4];
                    }

                    if (b.tracked) {
                        b.grad[l4 % cols3] = b.grad[l4 % cols3] + grad[l4];
                    }
                }
                break;
            case ADD:
                for (int j3 = 0; j3 < i; j3++) {
                    if (a.tracked) {
                        a.grad[j3] = a.grad[j3] + grad[j3];
                    }

                    if (b.tracked) {
                        b.grad[j3] = b.grad[j3] + grad[j3];
                    }
                }
                break;
            case MUL:
                for (int i3 = 0; i3 < i; i3++) {
                    if (a.tracked) {
                        a.grad[i3] = a.grad[i3] + grad[i3] * b.value[i3];
                    }

                    if (b.tracked) {
                        b.grad[i3] = b.grad[i3] + grad[i3] * a.value[i3];
                    }
                }
                break;
            case MUL_ROW:
                int cols4 = output.cols;

                for (int k4 = 0; k4 < i; k4++) {
                    int j5 = output.offset + k4 % cols4;
                    if (a.tracked) {
                        a.grad[k4] = a.grad[k4] + grad[k4] * b.value[j5];
                    }

                    if (b.tracked) {
                        b.grad[j5] = b.grad[j5] + grad[k4] * a.value[k4];
                    }
                }
                break;
            case SIGMOID:
                for (int k2 = 0; k2 < i; k2++) {
                    a.grad[k2] = a.grad[k2] + grad[k2] * output.value[k2] * (1.0F - output.value[k2]);
                }
                break;
            case TANH:
                for (int j2 = 0; j2 < i; j2++) {
                    a.grad[j2] = a.grad[j2] + grad[j2] * (1.0F - output.value[j2] * output.value[j2]);
                }
                break;
            case SILU:
                for (int i2 = 0; i2 < i; i2++) {
                    float f5 = sigmoid(a.value[i2]);
                    a.grad[i2] = a.grad[i2] + grad[i2] * (f5 + a.value[i2] * f5 * (1.0F - f5));
                }
                break;
            case LERP:
                for (int l1 = 0; l1 < i; l1++) {
                    if (a.tracked) {
                        a.grad[l1] = a.grad[l1] + grad[l1] * (1.0F - output2.value[l1]);
                    }

                    if (b.tracked) {
                        b.grad[l1] = b.grad[l1] + grad[l1] * output2.value[l1];
                    }

                    if (output2.tracked) {
                        output2.grad[l1] = output2.grad[l1] + grad[l1] * (b.value[l1] - a.value[l1]);
                    }
                }
                break;
            case RMS_NORM:
                int cols5 = output.cols;

                for (int j4 = 0; j4 < output.rows; j4++) {
                    float f6 = output.cache[j4];
                    float f1 = 0.0F;

                    for (int l = 0; l < cols5; l++) {
                        float f2 = a.value[j4 * cols5 + l] * f6;
                        float f3 = grad[j4 * cols5 + l];
                        if (b.tracked) {
                            b.grad[l] = b.grad[l] + f3 * f2;
                        }

                        f1 += f3 * b.value[l] * f2;
                    }

                    if (a.tracked) {
                        f1 /= (float)cols5;

                        for (int i6 = 0; i6 < cols5; i6++) {
                            float f7 = a.value[j4 * cols5 + i6] * f6;
                            a.grad[j4 * cols5 + i6] = a.grad[j4 * cols5 + i6]
                                + f6 * (grad[j4 * cols5 + i6] * b.value[i6] - f7 * f1);
                        }
                    }
                }
                break;
            case SLICE:
                for (int j1 = 0; j1 < output.rows; j1++) {
                    for (int i4 = 0; i4 < output.cols; i4++) {
                        a.grad[j1 * a.cols + output.offset + i4] = a.grad[j1 * a.cols
                                + output.offset
                                + i4]
                            + grad[j1 * output.cols + i4];
                    }
                }
                break;
            case ATTENTION:
                this.backpropAttention(output);
                break;
            case LOSS:
                float f = grad[0];
                int j = a.rows * a.cols;

                for (int k = 0; k < j; k++) {
                    a.grad[k] = a.grad[k] + f * output.cache[k];
                }
        }
    }

    private NeuroGraph.Output createNode(NeuroGraph.Mode_pk mode, int rows, int cols, NeuroGraph.Output a, NeuroGraph.Output b, NeuroGraph.Output output) {
        NeuroGraph.Output output2 = this.nextOutput();
        output2.op = mode;
        output2.rows = rows;
        output2.cols = cols;
        output2.a = a;
        output2.b = b;
        output2.c = output;
        output2.keys = output2.values = null;
        output2.cache = null;
        output2.value = this.allocateBuffer(rows * cols, false);
        output2.tracked = this.flag && (a != null && a.tracked || b != null && b.tracked || output != null && output.tracked);
        output2.grad = output2.tracked ? this.allocateBuffer(rows * cols, true) : null;
        return output2;
    }

    private NeuroGraph.Output finishLoss(NeuroGraph.Output a) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.LOSS, 1, 1, a, null, null);
        node.value[0] = 0.0F;
        node.cache = node.tracked ? this.allocateBuffer(a.rows * a.cols, true) : null;
        return node;
    }

    private float[] allocateBuffer(int rows, boolean var2) {
        float[] afloat;
        if (this.intValue2 < this.list2.size() && this.list2.get(this.intValue2).length >= rows) {
            afloat = this.list2.get(this.intValue2);
            if (var2) {
                Arrays.fill(afloat, 0, rows, 0.0F);
            }
        } else {
            afloat = new float[rows];
            if (this.intValue2 < this.list2.size()) {
                this.list2.set(this.intValue2, afloat);
            } else {
                this.list2.add(afloat);
            }
        }

        this.intValue2++;
        return afloat;
    }

    public NeuroGraph.Output binaryLoss(NeuroGraph.Output a, int var2, float[] var3, float[] var4, int var5, float var6) {
        NeuroGraph.Output output = this.finishLoss(a);
        double d0 = 0.0;

        for (int i = 0; i < a.rows; i++) {
            float f = var4[var5 + i] * var6;
            if (f != 0.0F) {
                int j = i * a.cols + var2;
                float f1 = a.value[j];
                float f2 = var3[var5 + i];
                d0 += (double)f * ((double)(Math.max(f1, 0.0F) - f1 * f2) + Math.log1p(Math.exp((double)(-Math.abs(f1)))));
                if (output.cache != null) {
                    output.cache[j] = f * (sigmoid(f1) - f2);
                }
            }
        }

        output.value[0] = (float)d0;
        return output;
    }

    private void backpropAttention(NeuroGraph.Output output) {
        NeuroGraph.Output a = output.a;
        NeuroGraph.Output b = output.b;
        int offset = output.offset;
        int rows = b.rows;
        int cols = b.cols;
        int cols2 = a.cols;
        int i1 = cols2 / rows;
        float f = 1.0F / (float)Math.sqrt((double)i1);
        float[] grad = output.grad;
        float[] afloat1 = new float[offset];

        for (int j1 = 0; j1 < a.rows; j1++) {
            for (int k1 = 0; k1 < rows; k1++) {
                int l1 = j1 * cols2 + k1 * i1;
                int i2 = (j1 * rows + k1) * offset;
                float f1 = 0.0F;

                for (int j2 = 0; j2 < offset; j2++) {
                    float f2 = output.cache[i2 + j2];
                    NeuroGraph.Output output2 = output.values[j2];
                    float f3 = 0.0F;

                    for (int k2 = 0; k2 < i1; k2++) {
                        f3 += grad[l1 + k2] * output2.value[l1 + k2];
                        if (output2.tracked) {
                            output2.grad[l1 + k2] = output2.grad[l1 + k2] + f2 * grad[l1 + k2];
                        }
                    }

                    afloat1[j2] = f3;
                    f1 += f2 * f3;
                }

                for (int l2 = 0; l2 < offset; l2++) {
                    float f4 = output.cache[i2 + l2] * (afloat1[l2] - f1);
                    if (b.tracked) {
                        b.grad[k1 * cols + (offset - 1 - l2)] = b.grad[k1 * cols + (offset - 1 - l2)] + f4;
                    }

                    NeuroGraph.Output output2 = output.keys[l2];
                    float f5 = f4 * f;

                    for (int i3 = 0; i3 < i1; i3++) {
                        if (a.tracked) {
                            a.grad[l1 + i3] = a.grad[l1 + i3] + f5 * output2.value[l1 + i3];
                        }

                        if (output2.tracked) {
                            output2.grad[l1 + i3] = output2.grad[l1 + i3] + f5 * a.value[l1 + i3];
                        }
                    }
                }
            }
        }
    }

    public NeuroGraph.Output silu(NeuroGraph.Output a) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.SILU, a.rows, a.cols, a, null, null);
        int i = 0;

        for (int j = a.rows * a.cols; i < j; i++) {
            node.value[i] = a.value[i] * sigmoid(a.value[i]);
        }

        return node;
    }

    public NeuroGraph.Output rmsNorm(NeuroGraph.Output recurrent, NeuroGraph.Output b) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.RMS_NORM, recurrent.rows, recurrent.cols, recurrent, b, null);
        node.cache = this.allocateBuffer(recurrent.rows, false);
        int cols = recurrent.cols;

        for (int j = 0; j < recurrent.rows; j++) {
            float f = 0.0F;

            for (int k = 0; k < cols; k++) {
                f += recurrent.value[j * cols + k] * recurrent.value[j * cols + k];
            }

            float f1 = 1.0F / (float)Math.sqrt((double)(f / (float)cols + 1.0E-5F));
            node.cache[j] = f1;

            for (int l = 0; l < cols; l++) {
                node.value[j * cols + l] = recurrent.value[j * cols + l] * f1 * b.value[l];
            }
        }

        return node;
    }

    public NeuroGraph.Output sigmoid(NeuroGraph.Output a) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.SIGMOID, a.rows, a.cols, a, null, null);
        int i = 0;

        for (int j = a.rows * a.cols; i < j; i++) {
            node.value[i] = sigmoid(a.value[i]);
        }

        return node;
    }

    public static float sigmoid(float var0) {
        if (var0 >= 0.0F) {
            return 1.0F / (1.0F + (float)Math.exp((double)(-var0)));
        } else {
            float f = (float)Math.exp((double)var0);
            return f / (1.0F + f);
        }
    }

    public NeuroGraph.Output matmul(NeuroGraph.Output recurrent, NeuroGraph.Output b) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.MATMUL, recurrent.rows, b.cols, recurrent, b, null);
        int cols = recurrent.cols;
        int cols2 = b.cols;
        float[] afloat = recurrent.value;
        float[] afloat1 = b.value;
        float[] afloat2 = node.value;

        for (int k = 0; k < recurrent.rows; k++) {
            int l = k * cols2;
            Arrays.fill(afloat2, l, l + cols2, 0.0F);
            int i1 = k * cols;

            for (int j1 = 0; j1 < cols; j1++) {
                float f = afloat[i1 + j1];
                if (f != 0.0F) {
                    int k1 = j1 * cols2;

                    for (int l1 = 0; l1 < cols2; l1++) {
                        afloat2[l + l1] = afloat2[l + l1] + f * afloat1[k1 + l1];
                    }
                }
            }
        }

        return node;
    }

    public NeuroGraph.Output mulRow(NeuroGraph.Output a, NeuroGraph.Output b, int var3) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.MUL_ROW, a.rows, a.cols, a, b, null);
        node.offset = var3 * a.cols;
        int cols = a.cols;

        for (int j = 0; j < a.rows; j++) {
            for (int k = 0; k < cols; k++) {
                node.value[j * cols + k] = a.value[j * cols + k] * b.value[node.offset + k];
            }
        }

        return node;
    }

    public NeuroGraph.Output addRow(NeuroGraph.Output a, NeuroGraph.Output b) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.ADD_ROW, a.rows, a.cols, a, b, null);
        int cols = a.cols;

        for (int j = 0; j < a.rows; j++) {
            for (int k = 0; k < cols; k++) {
                node.value[j * cols + k] = a.value[j * cols + k] + b.value[k];
            }
        }

        return node;
    }

    public NeuroGraph.Output lerp(NeuroGraph.Output a, NeuroGraph.Output b, NeuroGraph.Output output) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.LERP, a.rows, a.cols, a, b, output);
        int i = 0;

        for (int j = a.rows * a.cols; i < j; i++) {
            node.value[i] = a.value[i] + output.value[i] * (b.value[i] - a.value[i]);
        }

        return node;
    }

    public NeuroGraph.Output attention(NeuroGraph.Output a, NeuroGraph.Output[] keys, NeuroGraph.Output[] outputs, int offset, NeuroGraph.Output b) {
        NeuroGraph.Output node = this.createNode(NeuroGraph.Mode_pk.ATTENTION, a.rows, a.cols, a, b, null);
        node.keys = Arrays.copyOf(keys, offset);
        node.values = Arrays.copyOf(outputs, offset);

        for (int i = 0; i < offset; i++) {
            node.tracked = node.tracked | (keys[i].tracked || outputs[i].tracked);
        }

        if (node.tracked && node.grad == null) {
            node.grad = this.allocateBuffer(node.rows * node.cols, true);
        }

        int rows = b.rows;
        int cols = b.cols;
        int cols2 = a.cols;
        int l = cols2 / rows;
        float f = 1.0F / (float)Math.sqrt((double)l);
        node.cache = this.allocateBuffer(a.rows * rows * offset, false);
        node.offset = offset;
        Arrays.fill(node.value, 0, a.rows * cols2, 0.0F);

        for (int i1 = 0; i1 < a.rows; i1++) {
            for (int j1 = 0; j1 < rows; j1++) {
                int k1 = i1 * cols2 + j1 * l;
                int l1 = (i1 * rows + j1) * offset;
                float negativeInfinity = Float.NEGATIVE_INFINITY;

                for (int i2 = 0; i2 < offset; i2++) {
                    float[] afloat = keys[i2].value;
                    float f2 = 0.0F;

                    for (int j2 = 0; j2 < l; j2++) {
                        f2 += a.value[k1 + j2] * afloat[k1 + j2];
                    }

                    f2 = f2 * f + b.value[j1 * cols + (offset - 1 - i2)];
                    node.cache[l1 + i2] = f2;
                    negativeInfinity = Math.max(negativeInfinity, f2);
                }

                float f3 = 0.0F;

                for (int i3 = 0; i3 < offset; i3++) {
                    float f4 = (float)Math.exp((double)(node.cache[l1 + i3] - negativeInfinity));
                    node.cache[l1 + i3] = f4;
                    f3 += f4;
                }

                for (int j3 = 0; j3 < offset; j3++) {
                    float f5 = node.cache[l1 + j3] / f3;
                    node.cache[l1 + j3] = f5;
                    float[] afloat1 = outputs[j3].value;

                    for (int k2 = 0; k2 < l; k2++) {
                        node.value[k1 + k2] = node.value[k1 + k2] + f5 * afloat1[k1 + k2];
                    }
                }
            }
        }

        return node;
    }

    public NeuroGraph.Output mixtureLoss(NeuroGraph.Output a, int var2, float[] var3, float[] var4, int var5, float var6) {
        NeuroGraph.Output output = this.finishLoss(a);
        int cols = a.cols;
        float[] afloat = new float[var2];
        float[] afloat1 = new float[var2];
        double d0 = 0.0;

        for (int j = 0; j < a.rows; j++) {
            float f = var4[var5 + j] * var6;
            if (f != 0.0F) {
                int k = j * cols;
                float negativeInfinity = Float.NEGATIVE_INFINITY;

                for (int l = 0; l < var2; l++) {
                    negativeInfinity = Math.max(negativeInfinity, a.value[k + l]);
                }

                float f9 = 0.0F;

                for (int i1 = 0; i1 < var2; i1++) {
                    afloat[i1] = (float)Math.exp((double)(a.value[k + i1] - negativeInfinity));
                    f9 += afloat[i1];
                }

                float negativeInfinity2 = Float.NEGATIVE_INFINITY;

                for (int j1 = 0; j1 < var2; j1++) {
                    afloat[j1] /= f9;
                    float f2 = (float)Math.log((double)Math.max(afloat[j1], 1.0E-12F));

                    for (int k1 = 0; k1 < 2; k1++) {
                        float clamped = Math.clamp(a.value[k + 3 * var2 + 2 * j1 + k1], -5.0F, 1.5F);
                        float f4 = (var3[(var5 + j) * 2 + k1] - a.value[k + var2 + 2 * j1 + k1]) * (float)Math.exp((double)(-clamped));
                        f2 += -0.5F * f4 * f4 - clamped - 0.9189385F;
                    }

                    afloat1[j1] = f2;
                    negativeInfinity2 = Math.max(negativeInfinity2, f2);
                }

                float f11 = 0.0F;

                for (int l1 = 0; l1 < var2; l1++) {
                    f11 += (float)Math.exp((double)(afloat1[l1] - negativeInfinity2));
                }

                d0 -= (double)f * ((double)negativeInfinity2 + Math.log((double)f11));
                if (output.cache != null) {
                    for (int i2 = 0; i2 < var2; i2++) {
                        float f12 = (float)Math.exp((double)(afloat1[i2] - negativeInfinity2)) / f11;
                        output.cache[k + i2] = f * (afloat[i2] - f12);

                        for (int j2 = 0; j2 < 2; j2++) {
                            int k2 = k + 3 * var2 + 2 * i2 + j2;
                            float f5 = a.value[k2];
                            float clamped = Math.clamp(f5, -5.0F, 1.5F);
                            float f7 = (float)Math.exp((double)(-2.0F * clamped));
                            float f8 = var3[(var5 + j) * 2 + j2] - a.value[k + var2 + 2 * i2 + j2];
                            output.cache[k + var2 + 2 * i2 + j2] = -f * f12 * f8 * f7;
                            boolean flagx = f5 < -5.0F || f5 > 1.5F;
                            output.cache[k2] = flagx ? 0.0F : -f * f12 * (f8 * f8 * f7 - 1.0F);
                        }
                    }
                }
            }
        }

        output.value[0] = (float)d0;
        return output;
    }

    public NeuroGraph.Output regressionLoss(NeuroGraph.Output a, int var2, int var3, float[] var4, float[] var5, int var6, float var7, float var8) {
        NeuroGraph.Output output = this.finishLoss(a);
        double d0 = 0.0;

        for (int i = 0; i < a.rows; i++) {
            float f = var5[var6 + i] * var7;
            if (f != 0.0F) {
                for (int j = 0; j < var3; j++) {
                    int k = i * a.cols + var2 + j;
                    float f1 = a.value[k] - var4[(var6 + i) * var3 + j];
                    float f2 = Math.abs(f1);
                    d0 += (double)(f * (f2 <= var8 ? 0.5F * f1 * f1 : var8 * (f2 - 0.5F * var8)));
                    if (output.cache != null) {
                        output.cache[k] = f * Math.clamp(f1, -var8, var8);
                    }
                }
            }
        }

        output.value[0] = (float)d0;
        return output;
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
