package zelesta.topka.other.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Easings {
    public static final double c1 = 1.70158;
    public static final double c2 = 2.5949095;
    public static final double c3 = 2.70158;
    public static final double c4 = Math.PI * 2.0 / 3.0;
    public static final double c5 = Math.PI * 4.0 / 9.0;
    public static final Easing LINEAR = var0 -> var0;
    public static final Easing IOS = bezier(0.32, 0.72, 0.0, 1.0);
    public static final Easing IOS_SPRING = spring(11.0, 0.72);
    public static final Easing QUAD_IN = powIn(2);
    public static final Easing QUAD_OUT = powOut(2);
    public static final Easing QUAD_IN_OUT = powIN_OUT(2.0);
    public static final Easing CUBIC_IN = powIn(3);
    public static final Easing CUBIC_OUT = powOut(3);
    public static final Easing CUBIC_IN_OUT = powIN_OUT(3.0);
    public static final Easing QUART_IN = powIn(4);
    public static final Easing QUART_OUT = powOut(4);
    public static final Easing QUART_IN_OUT = powIN_OUT(4.0);
    public static final Easing QUINT_IN = powIn(5);
    public static final Easing QUINT_OUT = powOut(5);
    public static final Easing QUINT_IN_OUT = powIN_OUT(5.0);
    public static final Easing SINE_IN = var0 -> 1.0 - Math.cos(var0 * Math.PI / 2.0);
    public static final Easing SINE_OUT = var0 -> Math.sin(var0 * Math.PI / 2.0);
    public static final Easing SINE_IN_OUT = var0 -> -(Math.cos(Math.PI * var0) - 1.0) / 2.0;
    public static final Easing CIRC_IN = var0 -> 1.0 - Math.sqrt(1.0 - Math.pow(var0, 2.0));
    public static final Easing CIRC_OUT = var0 -> Math.sqrt(1.0 - Math.pow(var0 - 1.0, 2.0));
    public static final Easing CIRC_IN_OUT = var0 -> var0 < 0.5
            ? (1.0 - Math.sqrt(1.0 - Math.pow(2.0 * var0, 2.0))) / 2.0
            : (Math.sqrt(1.0 - Math.pow(-2.0 * var0 + 2.0, 2.0)) + 1.0) / 2.0;
    public static final Easing ELASTIC_IN = var0 -> var0 != 0.0 && var0 != 1.0
            ? Math.pow(-2.0, 10.0 * var0 - 10.0) * Math.sin((var0 * 10.0 - 10.75) * (Math.PI * 2.0 / 3.0))
            : var0;
    public static final Easing ELASTIC_OUT = var0 -> var0 != 0.0 && var0 != 1.0
            ? Math.pow(2.0, -10.0 * var0) * Math.sin((var0 * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) + 1.0
            : var0;
    public static final Easing ELASTIC_IN_OUT = var0 -> {
        if (var0 != 0.0 && var0 != 1.0) {
            return var0 < 0.5
                ? -(Math.pow(2.0, 20.0 * var0 - 10.0) * Math.sin((20.0 * var0 - 11.125) * (Math.PI * 4.0 / 9.0))) / 2.0
                : Math.pow(2.0, -20.0 * var0 + 10.0) * Math.sin((20.0 * var0 - 11.125) * (Math.PI * 4.0 / 9.0)) / 2.0 + 1.0;
        } else {
            return var0;
        }
    };
    public static final Easing EXPO_IN = var0 -> var0 != 0.0 ? Math.pow(2.0, 10.0 * var0 - 10.0) : var0;
    public static final Easing EXPO_OUT = var0 -> var0 != 1.0 ? 1.0 - Math.pow(2.0, -10.0 * var0) : var0;
    public static final Easing EXPO_IN_OUT = var0 -> {
        if (var0 != 0.0 && var0 != 1.0) {
            return var0 < 0.5 ? Math.pow(2.0, 20.0 * var0 - 10.0) / 2.0 : (2.0 - Math.pow(2.0, -20.0 * var0 + 10.0)) / 2.0;
        } else {
            return var0;
        }
    };
    public static final Easing BACK_IN = var0 -> 2.70158 * Math.pow(var0, 3.0) - 1.70158 * Math.pow(var0, 2.0);
    public static final Easing BACK_OUT_SMOOTH = var0 -> 1.0 + 2.70158 * Math.pow(var0 - 1.0, 3.0) + 1.70158 * Math.pow(var0 - 1.0, 2.0);
    public static final Easing BACK_OUT = var0 -> 1.0 + 2.70158 * Math.pow(var0 - 1.0, 3.0) + 1.70158 * Math.pow(var0 - 1.0, 2.0);
    public static final Easing BACK_IN_OUT = var0 -> var0 < 0.5
            ? Math.pow(2.0 * var0, 2.0) * (7.189819 * var0 - 2.5949095) / 2.0
            : (Math.pow(2.0 * var0 - 2.0, 2.0) * (3.5949095 * (var0 * 2.0 - 2.0) + 2.5949095) + 2.0) / 2.0;
    public static final Easing BOUNCE_OUT = var0 -> {
        double d0 = 7.5625;
        double d1 = 2.75;
        if (var0 < 1.0 / d1) {
            return d0 * Math.pow(var0, 2.0);
        } else if (var0 < 2.0 / d1) {
            return d0 * Math.pow(var0 - 1.5 / d1, 2.0) + 0.75;
        } else {
            return var0 < 2.5 / d1 ? d0 * Math.pow(var0 - 2.25 / d1, 2.0) + 0.9375 : d0 * Math.pow(var0 - 2.625 / d1, 2.0) + 0.984375;
        }
    };
    public static final Easing BOUNCE_IN = var0 -> 1.0 - BOUNCE_OUT.ease(1.0 - var0);
    public static final Easing BOUNCE_IN_OUT = var0 -> var0 < 0.5
            ? (1.0 - BOUNCE_OUT.ease(1.0 - 2.0 * var0)) / 2.0
            : (1.0 + BOUNCE_OUT.ease(2.0 * var0 - 1.0)) / 2.0;

    public static Easing powIN_OUT(double var0) {
        return var2 -> var2 < 0.5 ? Math.pow(2.0, var0 - 1.0) * Math.pow(var2, var0) : 1.0 - Math.pow(-2.0 * var2 + 2.0, var0) / 2.0;
    }

    public static Easing powIn(double var0) {
        return var2 -> Math.pow(var2, var0);
    }

    public static Easing powIn(int var0) {
        return powIn((double)var0);
    }

    private static double cubicBezier(double var0, double var2, double var4) {
        double d0 = 1.0 - var0;
        return 3.0 * d0 * d0 * var0 * var2 + 3.0 * d0 * var0 * var0 * var4 + var0 * var0 * var0;
    }

    public static Easing powOut(double var0) {
        return var2 -> 1.0 - Math.pow(1.0 - var2, var0);
    }

    public static Easing powOut(int var0) {
        return powOut((double)var0);
    }

    public static Easing bezier(double var0, double var2, double var4, double var6) {
        return var8 -> {
            if (!(var8 <= 0.0) && !(var8 >= 1.0)) {
                double d0 = 0.0;
                double d1 = 1.0;
                double d2 = var8;

                for (int i = 0; i < 16; i++) {
                    d2 = (d0 + d1) / 2.0;
                    if (cubicBezier(d2, var0, var4) < var8) {
                        d0 = d2;
                    } else {
                        d1 = d2;
                    }
                }

                return cubicBezier(d2, var2, var6);
            } else {
                return Math.clamp(var8, 0.0, 1.0);
            }
        };
    }

    private Easings() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Easing spring(double var0, double var2) {
        double d0 = var2 * var0;
        double d1 = var0 * Math.sqrt(1.0 - var2 * var2);
        return var4x -> var4x >= 1.0 ? 1.0 : 1.0 - Math.exp(-d0 * var4x) * (Math.cos(d1 * var4x) + d0 / d1 * Math.sin(d1 * var4x));
    }
}
