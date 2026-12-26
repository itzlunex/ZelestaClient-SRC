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
    private final Fqwa fqwa;
    private final Lkbt.Wdn wdn;
    private final NeuroGraph neuroGraph = new NeuroGraph(false);
    private final float[][] floatValues;
    private final float[] floatValues2;
    private final float[] floatValues3;
    private final float[][] floatValues4;
    private final float[][] floatValues5;
    private final float[] floatValues6 = new float[18];
    private final float[] floatValues7;
    private final float[] floatValues8 = new float[3];
    private final float[] floatValues9;
    private final int[] intValues;
    private boolean flag = true;
    private int intValue;

    public NeuroPolicy(Fqwa var1) {
        this.fqwa = var1;
        this.wdn = var1.shape();
        this.floatValues = new float[3][this.wdn.embed()];
        this.floatValues2 = new float[this.wdn.hidden()];
        this.floatValues3 = new float[this.wdn.hidden()];
        this.floatValues4 = new float[this.wdn.window()][this.wdn.hidden()];
        this.floatValues5 = new float[this.wdn.window()][this.wdn.hidden()];
        this.floatValues7 = new float[this.wdn.hidden()];
        this.floatValues9 = new float[this.wdn.features()];
        this.intValues = new int[]{this.wdn.features(), this.wdn.embed(), this.wdn.hidden(), this.wdn.heads(), this.wdn.window()};
    }

    public void reset() {
        for (float[] afloat : this.floatValues) {
            Arrays.fill(afloat, 0.0F);
        }

        Arrays.fill(this.floatValues2, 0.0F);
        Arrays.fill(this.floatValues3, 0.0F);
        this.intValue = 0;
    }

    public float step(int var1, int var2, float var3) {
        return NeuroFeatures.unsquash(this.mean(var1, var2) + (float)Math.exp((double)this.logStd(var1, var2)) * var3);
    }

    public float mean(int var1, int var2) {
        return this.floatValues6[3 + 2 * var1 + var2];
    }

    private void priv_sem(float[] var1) {
        NeuroGraph neurograph = this.neuroGraph;
        neurograph.clear();
        NeuroGraph.Output[] aneurograph$output = Lkbt.bind(neurograph, this.wdn, this.fqwa.parameters(), null);
        Lkbt.Start lkbt$start = new Lkbt.Start(this.wdn.window());

        for (int i = 0; i < this.floatValues.length; i++) {
            lkbt$start.history[i] = neurograph.constant(this.floatValues[i], 1, this.wdn.embed());
        }

        lkbt$start.recurrent = neurograph.constant(this.floatValues2, 1, this.wdn.hidden());
        lkbt$start.state = neurograph.constant(this.floatValues3, 1, this.wdn.hidden());

        for (int k = 0; k < this.intValue; k++) {
            lkbt$start.push(neurograph.constant(this.floatValues4[k], 1, this.wdn.hidden()), neurograph.constant(this.floatValues5[k], 1, this.wdn.hidden()));
        }

        NeuroGraph.Output neurograph$output = neurograph.input(1, this.wdn.features());
        this.fqwa.scaler().applyInto(var1, 0, neurograph$output.value, 0);
        Lkbt.Step lkbt$step = Lkbt.step(neurograph, this.wdn, aneurograph$output, neurograph$output, lkbt$start);

        for (int j = 0; j < this.floatValues.length; j++) {
            System.arraycopy(lkbt$start.history[j].value, 0, this.floatValues[j], 0, this.wdn.embed());
        }

        System.arraycopy(lkbt$start.recurrent.value, 0, this.floatValues2, 0, this.wdn.hidden());
        System.arraycopy(lkbt$start.state.value, 0, this.floatValues3, 0, this.wdn.hidden());
        this.intValue = lkbt$start.count;

        for (int l = 0; l < this.intValue; l++) {
            System.arraycopy(lkbt$start.keys[l].value, 0, this.floatValues4[l], 0, this.wdn.hidden());
            System.arraycopy(lkbt$start.values[l].value, 0, this.floatValues5[l], 0, this.wdn.hidden());
        }

        System.arraycopy(lkbt$step.output().value, 0, this.floatValues6, 0, 18);
    }

    public float aimHeight() {
        return Math.clamp(this.floatValues6[16], 0.5F, 0.95F);
    }

    public float logStd(int var1, int var2) {
        return Math.clamp(this.floatValues6[9 + 2 * var1 + var2], -5.0F, 1.5F);
    }

    private void priv_zem(float[] var1) {
        this.fqwa.scaler().applyInto(var1, 0, this.floatValues9, 0);
        this.intValue = NeuroNative.step(
            this.intValues,
            this.floatValues9,
            this.floatValues,
            this.floatValues2,
            this.floatValues3,
            this.floatValues4,
            this.floatValues5,
            this.intValue,
            this.floatValues6,
            this.floatValues7
        );
    }

    public float aimLateral() {
        return Math.clamp(this.floatValues6[15], -0.35F, 0.35F);
    }

    public void observe(float[] var1) {
        if (this.flag) {
            try {
                this.priv_zem(var1);
            } catch (UnsatisfiedLinkError | IllegalArgumentException var5) {
                this.flag = false;
                this.priv_sem(var1);
            }
        } else {
            this.priv_sem(var1);
        }

        float f = Float.NEGATIVE_INFINITY;

        for (int i = 0; i < 3; i++) {
            f = Math.max(f, this.floatValues6[i]);
        }

        float f1 = 0.0F;

        for (int j = 0; j < 3; j++) {
            this.floatValues8[j] = (float)Math.exp((double)(this.floatValues6[j] - f));
            f1 += this.floatValues8[j];
        }

        for (int k = 0; k < 3; k++) {
            this.floatValues8[k] = this.floatValues8[k] / f1;
        }
    }

    public float attackProbability() {
        return NeuroGraph.sigmoid(this.floatValues6[17]);
    }

    public int sampleComponent(Random var1) {
        float f = var1.nextFloat();

        for (int i = 0; i < 2; i++) {
            f -= this.floatValues8[i];
            if (f < 0.0F) {
                return i;
            }
        }

        return 2;
    }
}
