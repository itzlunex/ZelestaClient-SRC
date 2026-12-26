package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.util.Arrays;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NeuroPolicy {
    private static final float FLOAT_VALUE = 0.5F;
    private static final float FLOAT_VALUE_2 = 0.95F;
    private static final float FLOAT_VALUE_3 = 0.35F;
    private final Fqwa brain;
    private final Lkbt.Wdn shape;
    private final NeuroGraph neuroGraph = new NeuroGraph(false);
    private final float[][] floatValues;
    private final float[] floatValues2;
    private final float[] floatValues3;
    private final float[][] floatValues4;
    private final float[][] floatValues5;
    private final float[] floatValues6 = new float[18];
    private final float[] floatValues7;
    private final float[] floatValues8 = new float[3];
    private final float[] inputs;
    private final int[] intValues;
    private boolean flag = true;
    private int count;

    public NeuroPolicy(Fqwa brain) {
        this.brain = brain;
        this.shape = brain.shape();
        this.floatValues = new float[3][this.shape.embed()];
        this.floatValues2 = new float[this.shape.hidden()];
        this.floatValues3 = new float[this.shape.hidden()];
        this.floatValues4 = new float[this.shape.window()][this.shape.hidden()];
        this.floatValues5 = new float[this.shape.window()][this.shape.hidden()];
        this.floatValues7 = new float[this.shape.hidden()];
        this.inputs = new float[this.shape.features()];
        this.intValues = new int[]{this.shape.features(), this.shape.embed(), this.shape.hidden(), this.shape.heads(), this.shape.window()};
    }

    public void reset() {
        for (float[] afloat : this.floatValues) {
            Arrays.fill(afloat, 0.0F);
        }

        Arrays.fill(this.floatValues2, 0.0F);
        Arrays.fill(this.floatValues3, 0.0F);
        this.count = 0;
    }

    public float step(int var1, int var2, float var3) {
        return NeuroFeatures.unsquash(this.mean(var1, var2) + (float)Math.exp((double)this.logStd(var1, var2)) * var3);
    }

    public float mean(int var1, int var2) {
        return this.floatValues6[3 + 2 * var1 + var2];
    }

    private void forwardSlow(float[] policyInputs) {
        NeuroGraph neuroGraph = this.neuroGraph;
        neuroGraph.clear();
        NeuroGraph.Output[] outputs = Lkbt.bind(neuroGraph, this.shape, this.brain.parameters(), null);
        Lkbt.Start start = new Lkbt.Start(this.shape.window());

        for (int i = 0; i < this.floatValues.length; i++) {
            start.history[i] = neuroGraph.constant(this.floatValues[i], 1, this.shape.embed());
        }

        start.recurrent = neuroGraph.constant(this.floatValues2, 1, this.shape.hidden());
        start.state = neuroGraph.constant(this.floatValues3, 1, this.shape.hidden());

        for (int k = 0; k < this.count; k++) {
            start.push(neuroGraph.constant(this.floatValues4[k], 1, this.shape.hidden()), neuroGraph.constant(this.floatValues5[k], 1, this.shape.hidden()));
        }

        NeuroGraph.Output recurrent = neuroGraph.input(1, this.shape.features());
        this.brain.scaler().applyInto(policyInputs, 0, recurrent.value, 0);
        Lkbt.Step step = Lkbt.step(neuroGraph, this.shape, outputs, recurrent, start);

        for (int j = 0; j < this.floatValues.length; j++) {
            System.arraycopy(start.history[j].value, 0, this.floatValues[j], 0, this.shape.embed());
        }

        System.arraycopy(start.recurrent.value, 0, this.floatValues2, 0, this.shape.hidden());
        System.arraycopy(start.state.value, 0, this.floatValues3, 0, this.shape.hidden());
        this.count = start.count;

        for (int l = 0; l < this.count; l++) {
            System.arraycopy(start.keys[l].value, 0, this.floatValues4[l], 0, this.shape.hidden());
            System.arraycopy(start.values[l].value, 0, this.floatValues5[l], 0, this.shape.hidden());
        }

        System.arraycopy(step.output().value, 0, this.floatValues6, 0, 18);
    }

    public float aimHeight() {
        return Math.clamp(this.floatValues6[16], 0.5F, 0.95F);
    }

    public float logStd(int var1, int var2) {
        return Math.clamp(this.floatValues6[9 + 2 * var1 + var2], -5.0F, 1.5F);
    }

    private void forwardNative(float[] inputs) {
        this.brain.scaler().applyInto(inputs, 0, this.inputs, 0);
        this.count = NeuroNative.step(
            this.intValues,
            this.inputs,
            this.floatValues,
            this.floatValues2,
            this.floatValues3,
            this.floatValues4,
            this.floatValues5,
            this.count,
            this.floatValues6,
            this.floatValues7
        );
    }

    public float aimLateral() {
        return Math.clamp(this.floatValues6[15], -0.35F, 0.35F);
    }

    public void observe(float[] policyInputs) {
        if (this.flag) {
            try {
                this.forwardNative(policyInputs);
            } catch (UnsatisfiedLinkError | IllegalArgumentException throwable) {
                this.flag = false;
                this.forwardSlow(policyInputs);
            }
        } else {
            this.forwardSlow(policyInputs);
        }

        float negativeInfinity = Float.NEGATIVE_INFINITY;

        for (int i = 0; i < 3; i++) {
            negativeInfinity = Math.max(negativeInfinity, this.floatValues6[i]);
        }

        float f1 = 0.0F;

        for (int j = 0; j < 3; j++) {
            this.floatValues8[j] = (float)Math.exp((double)(this.floatValues6[j] - negativeInfinity));
            f1 += this.floatValues8[j];
        }

        for (int k = 0; k < 3; k++) {
            this.floatValues8[k] = this.floatValues8[k] / f1;
        }
    }

    public float attackProbability() {
        return NeuroGraph.sigmoid(this.floatValues6[17]);
    }

    public int sampleComponent(Random random) {
        float f = random.nextFloat();

        for (int i = 0; i < 2; i++) {
            f -= this.floatValues8[i];
            if (f < 0.0F) {
                return i;
            }
        }

        return 2;
    }
}
