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
    private static long lastTime;

    private CaveLights() {
    }

    public static void forget() {
        LIST.clear();
    }

    public static void render(zelesta.topka.features.module.impl.utils.CaveAnalyzer caveAnalyzer) {
        if (mc.world != null && mc.player != null && !mc.options.hudHidden && !caveAnalyzer.labels.is("Off")) {
            updateLabels(caveAnalyzer, mc.player.getEntityPos());
            if (!LIST.isEmpty()) {
                long now = System.nanoTime();
                float f = lastTime == 0L ? 0.0F : Math.min(0.1F, (float)(now - lastTime) / 1.0E9F);
                lastTime = now;
                renderLabels(caveAnalyzer, f);
            }
        }
    }

    private static void updateLabels(zelesta.topka.features.module.impl.utils.CaveAnalyzer caveAnalyzer, Vec3d entityPos) {
        for (CaveLights.Inner_mq inner : LIST) {
            inner.seen = false;
            inner.leads = false;
        }

        double d3 = (double)caveAnalyzer.range.getValue().floatValue() * 16.0 + 8.0;
        CaveLights.Inner_mq inner = null;
        double maxValue = Double.MAX_VALUE;
        int smallest = caveAnalyzer.smallest.getValue().intValue();
        int below = caveAnalyzer.below.getValue().intValue();
        int above = caveAnalyzer.above.getValue().intValue();

        for (DugRooms.Cave cave : CaveAnalyzer.caves()) {
            boolean flag = cave.rating() >= 5 && caveAnalyzer.nearest.getValue();
            if ((cave.rating() >= smallest || flag) && !(cave.y() > (double)(below + 8)) && !(cave.y() < (double)(above - 8))) {
                double length = Math.hypot(cave.x() - entityPos.x, cave.z() - entityPos.z);
                if (!(length > d3)) {
                    CaveLights.Inner_mq inner2 = labelNear(0, cave.x(), cave.y(), cave.z(), 20.0);
                    inner2.title = caveSizeName(cave.rating());
                    inner2.badge = Integer.toString(cave.rating());
                    inner2.color = INT_VALUES[Math.min(cave.rating(), INT_VALUES.length - 1)];
                    inner2.info = String.format(
                        Locale.ROOT, "%d x %d, %d high", cave.width(), cave.depth(), cave.height()
                    );
                    double length2 = Math.sqrt(length * length + (cave.y() - entityPos.y) * (cave.y() - entityPos.y));
                    if (flag && length2 < maxValue && length2 > 12.0) {
                        maxValue = length2;
                        inner = inner2;
                    }
                }
            }
        }

        if (inner != null) {
            inner.leads = true;
        }

        int color = 0xFF000000 | caveAnalyzer.dug.getValue();

        for (TunnelStretches.Tunnel tunnel : CaveAnalyzer.tunnels()) {
            double[] adouble = CaveAnalyzer.near(tunnel, entityPos);
            if (adouble != null && !(Math.hypot(adouble[0] - entityPos.x, adouble[2] - entityPos.z) > d3)) {
                CaveLights.Inner_mq inner2 = labelNear(
                    1,
                    tunnel.middle(tunnel.x()),
                    tunnel.middle(tunnel.y()),
                    tunnel.middle(tunnel.z()),
                    10.0
                );
                inner2.x = adouble[0];
                inner2.y = adouble[1];
                inner2.z = adouble[2];
                inner2.title = tunnel.drill() ? "Drill tunnel" : "Narrow tunnel";
                inner2.badge = "";
                inner2.color = color;
                inner2.info = String.format(
                    Locale.ROOT,
                    "%d blocks, %s",
                    Math.round(tunnel.length()),
                    CaveAnalyzer.kind(tunnel).toLowerCase(Locale.ROOT)
                );
            }
        }

        for (TunnelFinder.Room room : CaveAnalyzer.rooms()) {
            if (!(Math.hypot(room.x() - entityPos.x, room.z() - entityPos.z) > d3)) {
                CaveLights.Inner_mq inner2 = labelNear(2, room.x(), room.y(), room.z(), 8.0);
                inner2.title = "Dug room";
                inner2.badge = "";
                inner2.color = color;
                inner2.info = String.format(
                    Locale.ROOT, "%d x %d, %d high", room.width(), room.depth(), room.height()
                );
            }
        }
    }

    private static void renderLabels(zelesta.topka.features.module.impl.utils.CaveAnalyzer caveAnalyzer, float var1) {
        float halfFramebufferWidth = (float)mc.getWindow().getFramebufferWidth() / 2.0F;
        float halfFramebufferHeight = (float)mc.getWindow().getFramebufferHeight() / 2.0F;
        boolean flag = caveAnalyzer.labels.is("Always");
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        Iterator iterator = LIST.iterator();

        while (iterator.hasNext()) {
            CaveLights.Inner_mq inner = (CaveLights.Inner_mq)iterator.next();
            inner.away = (float)cameraPos.distanceTo(new Vec3d(inner.x, inner.y, inner.z));
            Vec3d vec = MathUtil.worldSpaceToScreenSpace(new Vec3d(inner.x, inner.y, inner.z));
            boolean flag1 = vec.z > 0.0 && vec.z < 1.0;
            inner.sx = flag1 ? (float)vec.x : -1000.0F;
            inner.sy = flag1 ? (float)vec.y : -1000.0F;
            inner.off = flag1
                ? (float)Math.hypot((double)(inner.sx - halfFramebufferWidth / 2.0F), (double)(inner.sy - halfFramebufferHeight / 2.0F)) / halfFramebufferHeight
                : 9.0F;
            boolean flag2 = inner.sx > -40.0F
                && inner.sx < halfFramebufferWidth + 40.0F
                && inner.sy > -10.0F
                && inner.sy < halfFramebufferHeight + 30.0F;
            float clamped = Math.clamp((inner.away - 5.0F) / 6.0F, 0.0F, 1.0F);
            float f3 = 1.0F - smoothStep(0.15F, 0.27F, inner.off);
            inner.want = inner.seen && flag2 ? clamped * (flag ? 1.0F : (inner.leads ? Math.max(0.72F, f3) : f3)) : 0.0F;
            if (!inner.seen && inner.alpha <= 0.01F) {
                iterator.remove();
            }
        }

        LIST.sort((inner, inner2) -> Float.compare(labelPriority(inner, flag), labelPriority(inner2, flag)));
        LIST_2.clear();
        int most = caveAnalyzer.most.getValue().intValue();
        Font font = FontRegistry.sf_medium;

        for (CaveLights.Inner_mq inner : LIST) {
            boolean flag3 = inner.want > 0.01F && most > 0;
            boolean flag4 = false;
            if (flag3 || inner.alpha > 0.01F) {
                float f4 = labelWidth(font, inner);
                float[] afloat = new float[]{
                    inner.sx - f4 / 2.0F - 3.0F,
                    inner.sy - 22.0F - 12.0F,
                    inner.sx + f4 / 2.0F + 3.0F,
                    inner.sy + 3.0F
                };

                for (float[] afloat1 : LIST_2) {
                    flag4 |= afloat[0] <= afloat1[2] && afloat[2] >= afloat1[0] && afloat[1] <= afloat1[3] && afloat[3] >= afloat1[1];
                }

                flag3 &= !flag4;
                if (flag3) {
                    LIST_2.add(afloat);
                    most--;
                }
            }

            float want = flag3 ? inner.want : 0.0F;
            inner.alpha = inner.alpha
                + (want - inner.alpha)
                    * (1.0F - (float)Math.exp((double)(-var1 * (want > inner.alpha ? 9.0F : (flag4 ? 22.0F : 7.0F)))));
            if (!(inner.sx < -900.0F)) {
                float inverseAlpha = inner.seen && inner.off < 2.0F && inner.away > 6.0F
                    ? 1.0F - inner.alpha
                    : 0.0F;
                if (inverseAlpha > 0.02F) {
                    Unnamed_Ddm.Inner_fn.rect(
                        inner.sx - 1.5F,
                        inner.sy - 1.5F,
                        3.0F,
                        3.0F,
                        ColorUtil.replAlpha(inner.color, 0.6F * inverseAlpha),
                        1.5F
                    );
                }

                if (inner.alpha > 0.02F) {
                    drawLabel(font, inner);
                }
            }
        }
    }

    private static float smoothStep(float var0, float var1, float off) {
        float clamped = Math.clamp((off - var0) / (var1 - var0), 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private static float labelPriority(CaveLights.Inner_mq inner, boolean var1) {
        return inner.want <= 0.01F ? 1000000.0F : (var1 ? inner.away + inner.off * 120.0F : (inner.off < 0.27F ? inner.off : (inner.leads ? 1.0F : 2.0F + inner.off)));
    }

    private static float labelWidth(Font font, CaveLights.Inner_mq inner) {
        String title = inner.title;
        String s1 = distanceText(inner);
        float width = font.getWidth(title + " " + s1, 8.0F);
        return Math.max(width, font.getWidth(inner.info, 6.5F)) + 24.0F;
    }

    private static String caveSizeName(int var0) {
        return switch (var0) {
            case 3 -> "Cave";
            case 4 -> "Roomy cave";
            case 5 -> "Big cave";
            case 6 -> "Huge cave";
            case 7 -> "Giant cave";
            default -> "Small cave";
        };
    }

    private static void drawLabel(Font font, CaveLights.Inner_mq inner) {
        float alpha = inner.alpha;
        float w = labelWidth(font, inner);
        float x = inner.sx - w / 2.0F;
        float y = inner.sy - 22.0F - 8.0F;
        Unnamed_Ddm.Inner_fn.rect(inner.sx - 0.5F, y + 22.0F, 1.0F, 5.0F, ColorUtil.replAlpha(inner.color, 0.5F * alpha), 0.5F);
        Unnamed_Ddm.Inner_fn.rect(x, y, w, 22.0F, ColorUtil.getRectColor(0.82F * alpha), 4.0F);
        Unnamed_Ddm.Inner_fn.outline(x, y, w, 22.0F, 0.5F, ColorUtil.replAlpha(inner.color, 0.45F * alpha), 4.0F);
        Unnamed_Ddm.Inner_fn.rect(x + 5.0F, y + 5.0F, 11.0F, 11.0F, ColorUtil.replAlpha(inner.color, 0.22F * alpha), 5.5F);
        if (inner.badge.isEmpty()) {
            Unnamed_Ddm.Inner_fn.rect(x + 8.5F, y + 8.5F, 4.0F, 4.0F, ColorUtil.replAlpha(inner.color, alpha), 2.0F);
        } else {
            font.drawCentered(inner.badge, x + 10.5F, y + 6.6F, 8.0F, ColorUtil.replAlpha(inner.color, alpha));
        }

        float x2 = x + 20.0F;
        font.draw(inner.title, x2, y + 3.0F, 8.0F, ColorUtil.replAlpha(GlassTheme.getTextColor(1.0F), alpha));
        String title = inner.title;
        font.draw(distanceText(inner), x2 + font.getWidth(title + " ", 8.0F), y + 3.0F, 8.0F, ColorUtil.replAlpha(inner.color, 0.95F * alpha));
        font.draw(inner.info, x2, y + 12.5F, 6.5F, ColorUtil.replAlpha(GlassTheme.getDarkTextColor(1.0F), alpha));
    }

    private static String distanceText(CaveLights.Inner_mq inner) {
        int away = Math.round(inner.away);
        return away + " m";
    }

    private static CaveLights.Inner_mq labelNear(int kind, double x, double y, double z, double var7) {
        CaveLights.Inner_mq inner = null;
        double d0 = var7 * var7;

        for (CaveLights.Inner_mq inner2 : LIST) {
            if (inner2.kind == kind && !inner2.seen) {
                double deltaX = inner2.x - x;
                double deltaY = inner2.y - y;
                double deltaZ = inner2.z - z;
                double d4 = deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
                if (d4 < d0) {
                    d0 = d4;
                    inner = inner2;
                }
            }
        }

        if (inner == null) {
            inner = new CaveLights.Inner_mq();
            inner.kind = kind;
            LIST.add(inner);
        }

        inner.seen = true;
        inner.x = x;
        inner.y = y;
        inner.z = z;
        return inner;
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
