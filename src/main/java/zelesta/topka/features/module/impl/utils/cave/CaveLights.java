package zelesta.topka.features.module.impl.utils.cave;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class CaveLights implements IMinecraft {
    private static final float FLOAT_VALUE = 8.0F;
    private static final float FLOAT_VALUE_2 = 6.5F;
    private static final float FLOAT_VALUE_3 = 22.0F;
    private static final float FLOAT_VALUE_4 = 0.15F;
    private static final float FLOAT_VALUE_5 = 0.27F;
    private static final int INT_VALUE = 5;
    private static final int[] INT_VALUES = new int[]{-7097124, -7097124, -7097124, -7097124, -5651998, -4204801, -2968321, -1791745};
    private static final List<CaveLights.Inner_mq> LIST = new ArrayList<>();
    private static final List<float[]> LIST_2 = new ArrayList<>();
    private static long longValue;

    private CaveLights() {
    }

    public static void forget() {
        LIST.clear();
    }

    public static void render(zelesta.topka.features.module.impl.utils.CaveAnalyzer var0) {
        if (mc.world != null && mc.player != null && !mc.options.hudHidden && !var0.labels.is("Off")) {
            priv_mnb(var0, mc.player.getEntityPos());
            if (!LIST.isEmpty()) {
                long i = System.nanoTime();
                float f = longValue == 0L ? 0.0F : Math.min(0.1F, (float)(i - longValue) / 1.0E9F);
                longValue = i;
                priv_aanb(var0, f);
            }
        }
    }

    private static void priv_mnb(zelesta.topka.features.module.impl.utils.CaveAnalyzer var0, Vec3d var1) {
        for (CaveLights.Inner_mq cavelights$inner_mq : LIST) {
            cavelights$inner_mq.seen = false;
            cavelights$inner_mq.leads = false;
        }

        double d3 = (double)var0.range.getValue().floatValue() * 16.0 + 8.0;
        CaveLights.Inner_mq cavelights$inner_mq1 = null;
        double d0 = Double.MAX_VALUE;
        int i = var0.smallest.getValue().intValue();
        int j = var0.below.getValue().intValue();
        int k = var0.above.getValue().intValue();

        for (DugRooms.Cave dugrooms$cave : CaveAnalyzer.caves()) {
            boolean flag = dugrooms$cave.rating() >= 5 && var0.nearest.getValue();
            if ((dugrooms$cave.rating() >= i || flag) && !(dugrooms$cave.y() > (double)(j + 8)) && !(dugrooms$cave.y() < (double)(k - 8))) {
                double d1 = Math.hypot(dugrooms$cave.x() - var1.x, dugrooms$cave.z() - var1.z);
                if (!(d1 > d3)) {
                    CaveLights.Inner_mq cavelights$inner_mq3 = priv_nnb(0, dugrooms$cave.x(), dugrooms$cave.y(), dugrooms$cave.z(), 20.0);
                    cavelights$inner_mq3.title = priv_ynb(dugrooms$cave.rating());
                    cavelights$inner_mq3.badge = Integer.toString(dugrooms$cave.rating());
                    cavelights$inner_mq3.color = INT_VALUES[Math.min(dugrooms$cave.rating(), INT_VALUES.length - 1)];
                    cavelights$inner_mq3.info = String.format(
                        Locale.ROOT, "%d x %d, %d high", dugrooms$cave.width(), dugrooms$cave.depth(), dugrooms$cave.height()
                    );
                    double d2 = Math.sqrt(d1 * d1 + (dugrooms$cave.y() - var1.y) * (dugrooms$cave.y() - var1.y));
                    if (flag && d2 < d0 && d2 > 12.0) {
                        d0 = d2;
                        cavelights$inner_mq1 = cavelights$inner_mq3;
                    }
                }
            }
        }

        if (cavelights$inner_mq1 != null) {
            cavelights$inner_mq1.leads = true;
        }

        int l = 0xFF000000 | var0.dug.getValue();

        for (TunnelStretches.Tunnel tunnelstretches$tunnel : CaveAnalyzer.tunnels()) {
            double[] adouble = CaveAnalyzer.near(tunnelstretches$tunnel, var1);
            if (adouble != null && !(Math.hypot(adouble[0] - var1.x, adouble[2] - var1.z) > d3)) {
                CaveLights.Inner_mq cavelights$inner_mq2 = priv_nnb(
                    1,
                    tunnelstretches$tunnel.middle(tunnelstretches$tunnel.x()),
                    tunnelstretches$tunnel.middle(tunnelstretches$tunnel.y()),
                    tunnelstretches$tunnel.middle(tunnelstretches$tunnel.z()),
                    10.0
                );
                cavelights$inner_mq2.x = adouble[0];
                cavelights$inner_mq2.y = adouble[1];
                cavelights$inner_mq2.z = adouble[2];
                cavelights$inner_mq2.title = tunnelstretches$tunnel.drill() ? "Drill tunnel" : "Narrow tunnel";
                cavelights$inner_mq2.badge = "";
                cavelights$inner_mq2.color = l;
                cavelights$inner_mq2.info = String.format(
                    Locale.ROOT,
                    "%d blocks, %s",
                    Math.round(tunnelstretches$tunnel.length()),
                    CaveAnalyzer.kind(tunnelstretches$tunnel).toLowerCase(Locale.ROOT)
                );
            }
        }

        for (TunnelFinder.Room tunnelfinder$room : CaveAnalyzer.rooms()) {
            if (!(Math.hypot(tunnelfinder$room.x() - var1.x, tunnelfinder$room.z() - var1.z) > d3)) {
                CaveLights.Inner_mq cavelights$inner_mq4 = priv_nnb(2, tunnelfinder$room.x(), tunnelfinder$room.y(), tunnelfinder$room.z(), 8.0);
                cavelights$inner_mq4.title = "Dug room";
                cavelights$inner_mq4.badge = "";
                cavelights$inner_mq4.color = l;
                cavelights$inner_mq4.info = String.format(
                    Locale.ROOT, "%d x %d, %d high", tunnelfinder$room.width(), tunnelfinder$room.depth(), tunnelfinder$room.height()
                );
            }
        }
    }

    private static void priv_aanb(zelesta.topka.features.module.impl.utils.CaveAnalyzer var0, float var1) {
        float f = (float)mc.getWindow().getFramebufferWidth() / 2.0F;
        float f1 = (float)mc.getWindow().getFramebufferHeight() / 2.0F;
        boolean flag = var0.labels.is("Always");
        Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
        Iterator iterator = LIST.iterator();

        while (iterator.hasNext()) {
            CaveLights.Inner_mq cavelights$inner_mq = (CaveLights.Inner_mq)iterator.next();
            cavelights$inner_mq.away = (float)vec3d.distanceTo(new Vec3d(cavelights$inner_mq.x, cavelights$inner_mq.y, cavelights$inner_mq.z));
            Vec3d vec3d1 = MathUtil.worldSpaceToScreenSpace(new Vec3d(cavelights$inner_mq.x, cavelights$inner_mq.y, cavelights$inner_mq.z));
            boolean flag1 = vec3d1.z > 0.0 && vec3d1.z < 1.0;
            cavelights$inner_mq.sx = flag1 ? (float)vec3d1.x : -1000.0F;
            cavelights$inner_mq.sy = flag1 ? (float)vec3d1.y : -1000.0F;
            cavelights$inner_mq.off = flag1
                ? (float)Math.hypot((double)(cavelights$inner_mq.sx - f / 2.0F), (double)(cavelights$inner_mq.sy - f1 / 2.0F)) / f1
                : 9.0F;
            boolean flag2 = cavelights$inner_mq.sx > -40.0F
                && cavelights$inner_mq.sx < f + 40.0F
                && cavelights$inner_mq.sy > -10.0F
                && cavelights$inner_mq.sy < f1 + 30.0F;
            float f2 = Math.clamp((cavelights$inner_mq.away - 5.0F) / 6.0F, 0.0F, 1.0F);
            float f3 = 1.0F - priv_anc(0.15F, 0.27F, cavelights$inner_mq.off);
            cavelights$inner_mq.want = cavelights$inner_mq.seen && flag2 ? f2 * (flag ? 1.0F : (cavelights$inner_mq.leads ? Math.max(0.72F, f3) : f3)) : 0.0F;
            if (!cavelights$inner_mq.seen && cavelights$inner_mq.alpha <= 0.01F) {
                iterator.remove();
            }
        }

        LIST.sort((var1x, var2x) -> Float.compare(priv_bbnb(var1x, flag), priv_bbnb(var2x, flag)));
        LIST_2.clear();
        int i = var0.most.getValue().intValue();
        Font font = FontRegistry.sf_medium;

        for (CaveLights.Inner_mq cavelights$inner_mq1 : LIST) {
            boolean flag3 = cavelights$inner_mq1.want > 0.01F && i > 0;
            boolean flag4 = false;
            if (flag3 || cavelights$inner_mq1.alpha > 0.01F) {
                float f4 = priv_tnc(font, cavelights$inner_mq1);
                float[] afloat = new float[]{
                    cavelights$inner_mq1.sx - f4 / 2.0F - 3.0F,
                    cavelights$inner_mq1.sy - 22.0F - 12.0F,
                    cavelights$inner_mq1.sx + f4 / 2.0F + 3.0F,
                    cavelights$inner_mq1.sy + 3.0F
                };

                for (float[] afloat1 : LIST_2) {
                    flag4 |= afloat[0] <= afloat1[2] && afloat[2] >= afloat1[0] && afloat[1] <= afloat1[3] && afloat[3] >= afloat1[1];
                }

                flag3 &= !flag4;
                if (flag3) {
                    LIST_2.add(afloat);
                    i--;
                }
            }

            float f5 = flag3 ? cavelights$inner_mq1.want : 0.0F;
            cavelights$inner_mq1.alpha = cavelights$inner_mq1.alpha
                + (f5 - cavelights$inner_mq1.alpha)
                    * (1.0F - (float)Math.exp((double)(-var1 * (f5 > cavelights$inner_mq1.alpha ? 9.0F : (flag4 ? 22.0F : 7.0F)))));
            if (!(cavelights$inner_mq1.sx < -900.0F)) {
                float f6 = cavelights$inner_mq1.seen && cavelights$inner_mq1.off < 2.0F && cavelights$inner_mq1.away > 6.0F
                    ? 1.0F - cavelights$inner_mq1.alpha
                    : 0.0F;
                if (f6 > 0.02F) {
                    Unnamed_Ddm.Inner_fn.rect(
                        cavelights$inner_mq1.sx - 1.5F,
                        cavelights$inner_mq1.sy - 1.5F,
                        3.0F,
                        3.0F,
                        ColorUtil.replAlpha(cavelights$inner_mq1.color, 0.6F * f6),
                        1.5F
                    );
                }

                if (cavelights$inner_mq1.alpha > 0.02F) {
                    priv_cnc(font, cavelights$inner_mq1);
                }
            }
        }
    }

    private static float priv_anc(float var0, float var1, float var2) {
        float f = Math.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private static float priv_bbnb(CaveLights.Inner_mq var0, boolean var1) {
        return var0.want <= 0.01F ? 1000000.0F : (var1 ? var0.away + var0.off * 120.0F : (var0.off < 0.27F ? var0.off : (var0.leads ? 1.0F : 2.0F + var0.off)));
    }

    private static float priv_tnc(Font var0, CaveLights.Inner_mq var1) {
        String s2 = var1.title;
        String s1 = priv_bnc(var1);
        float f = var0.getWidth(s2 + " " + s1, 8.0F);
        return Math.max(f, var0.getWidth(var1.info, 6.5F)) + 24.0F;
    }

    private static String priv_ynb(int var0) {
        return switch (var0) {
            case 3 -> "Cave";
            case 4 -> "Roomy cave";
            case 5 -> "Big cave";
            case 6 -> "Huge cave";
            case 7 -> "Giant cave";
            default -> "Small cave";
        };
    }

    private static void priv_cnc(Font var0, CaveLights.Inner_mq var1) {
        float f = var1.alpha;
        float f1 = priv_tnc(var0, var1);
        float f2 = var1.sx - f1 / 2.0F;
        float f3 = var1.sy - 22.0F - 8.0F;
        Unnamed_Ddm.Inner_fn.rect(var1.sx - 0.5F, f3 + 22.0F, 1.0F, 5.0F, ColorUtil.replAlpha(var1.color, 0.5F * f), 0.5F);
        Unnamed_Ddm.Inner_fn.rect(f2, f3, f1, 22.0F, ColorUtil.getRectColor(0.82F * f), 4.0F);
        Unnamed_Ddm.Inner_fn.outline(f2, f3, f1, 22.0F, 0.5F, ColorUtil.replAlpha(var1.color, 0.45F * f), 4.0F);
        Unnamed_Ddm.Inner_fn.rect(f2 + 5.0F, f3 + 5.0F, 11.0F, 11.0F, ColorUtil.replAlpha(var1.color, 0.22F * f), 5.5F);
        if (var1.badge.isEmpty()) {
            Unnamed_Ddm.Inner_fn.rect(f2 + 8.5F, f3 + 8.5F, 4.0F, 4.0F, ColorUtil.replAlpha(var1.color, f), 2.0F);
        } else {
            var0.drawCentered(var1.badge, f2 + 10.5F, f3 + 6.6F, 8.0F, ColorUtil.replAlpha(var1.color, f));
        }

        float f4 = f2 + 20.0F;
        var0.draw(var1.title, f4, f3 + 3.0F, 8.0F, ColorUtil.replAlpha(GlassTheme.getTextColor(1.0F), f));
        String s = var1.title;
        var0.draw(priv_bnc(var1), f4 + var0.getWidth(s + " ", 8.0F), f3 + 3.0F, 8.0F, ColorUtil.replAlpha(var1.color, 0.95F * f));
        var0.draw(var1.info, f4, f3 + 12.5F, 6.5F, ColorUtil.replAlpha(GlassTheme.getDarkTextColor(1.0F), f));
    }

    private static String priv_bnc(CaveLights.Inner_mq var0) {
        int i = Math.round(var0.away);
        return i + " m";
    }

    private static CaveLights.Inner_mq priv_nnb(int var0, double var1, double var3, double var5, double var7) {
        CaveLights.Inner_mq cavelights$inner_mq = null;
        double d0 = var7 * var7;

        for (CaveLights.Inner_mq cavelights$inner_mq1 : LIST) {
            if (cavelights$inner_mq1.kind == var0 && !cavelights$inner_mq1.seen) {
                double d1 = cavelights$inner_mq1.x - var1;
                double d2 = cavelights$inner_mq1.y - var3;
                double d3 = cavelights$inner_mq1.z - var5;
                double d4 = d1 * d1 + d2 * d2 + d3 * d3;
                if (d4 < d0) {
                    d0 = d4;
                    cavelights$inner_mq = cavelights$inner_mq1;
                }
            }
        }

        if (cavelights$inner_mq == null) {
            cavelights$inner_mq = new CaveLights.Inner_mq();
            cavelights$inner_mq.kind = var0;
            LIST.add(cavelights$inner_mq);
        }

        cavelights$inner_mq.seen = true;
        cavelights$inner_mq.x = var1;
        cavelights$inner_mq.y = var3;
        cavelights$inner_mq.z = var5;
        return cavelights$inner_mq;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_mq {
        public int kind;
        public double x;
        public double y;
        public double z;
        public String title = "";
        public String info = "";
        public String badge = "";
        public int color;
        public float alpha;
        public boolean seen;
        public boolean leads;
        public float sx;
        public float sy;
        public float away;
        public float off;
        public float want;
    }
}
