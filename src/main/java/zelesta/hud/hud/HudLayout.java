package zelesta.hud.hud;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.FogRenderer.FogType;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.HudSettingsModule;
import zelesta.hud.module.impl.hud.CarDashModule;
import zelesta.hud.module.impl.hud.LyricsModule;
import zelesta.hud.module.impl.hud.WatermarkModule;
import zelesta.hud.render.Shapes;
import zelesta.hud.render.gpu.GaussianBlur;
import zelesta.mixins.GameRendererAccessor;
import zelesta.topka.features.module.impl.render.cars.CarPrompt;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.other.config.ConfigStorage;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;
import zelesta.topka.other.utils.render.GlassBlurRenderer;
import zelesta.topka.other.utils.render.MirageGlassPipeline;
import zelesta.topka.other.utils.render.SceneSnapshot;

@Environment(EnvType.CLIENT)
public final class HudLayout {
    private static final HudContext CONTEXT = new HudContext();
    private static List<HudElement> list;
    private static boolean editing;
    private static boolean flag;
    private static HudElement hudElement;
    private static HudElement hudElement2;
    private static float floatValue;
    private static float floatValue2;
    private static HudElement hudElement3;
    private static HudElement hudElement4;
    private static HudElement hudElement5;
    private static boolean flag2;
    private static final List<HudElement> LIST = new ArrayList<>(32);
    private static final List<HudLayout.Data_d> LIST_2 = new ArrayList<>(32);
    private static final List<HudLayout.Data_af> LIST_3 = new ArrayList<>(32);
    private static final List<HudLayout.Data_d> LIST_4 = new ArrayList<>(32);
    private static final List<float[]> LIST_5 = new ArrayList<>(32);
    private static final List<float[]> LIST_6 = new ArrayList<>(4);
    private static final float FLOAT_VALUE = 0.3F;
    private static final float FLOAT_VALUE_2 = 0.04F;

    private static void priv_xm(float var0, float var1) {
        float[] afloat = hudElement.bounds;
        float f = afloat[2];
        float f1 = afloat[3];
        float[] afloat1 = position(hudElement, f, f1, var0, var1);
        float[] afloat2 = new float[]{afloat1[0], afloat1[1], f, f1};

        for (HudLayout.Data_d hudlayout$data_d : LIST_2) {
            HudElement hudelement = hudlayout$data_d.element();
            float[] afloat3 = hudelement.bounds;
            boolean flagx = afloat3[1] < afloat2[1] && priv_em(afloat3, afloat2) && afloat2[1] - afloat3[1] - hudlayout$data_d.visualHeight() <= 20.0F;
            if (hudlayout$data_d.stackable() && (hudelement == hudElement || flagx)) {
                float f2 = Math.max(hudlayout$data_d.visualHeight() / hudelement.drawnScaleFactor, hudelement.minimumStackHeight());
                hudelement.restingContentHeight = f2;
                hudelement.smallestContentHeight = f2;
            }
        }
    }

    private HudLayout() {
    }

    public static HudContext context() {
        return CONTEXT;
    }

    public static float[] position(HudElement var0, float var1, float var2, float var3, float var4) {
        float[] afloat = underWatermark(var0, var1, var2, var3);
        return afloat != null ? afloat : priv_lm(var0, var1, var2, var3, var4, false);
    }

    public static List<HudElement> elements() {
        if (list == null) {
            ArrayList arraylist = new ArrayList();

            for (HudModule hudmodule : HudModules.all()) {
                if (hudmodule instanceof HudElement hudelement) {
                    arraylist.add(hudelement);
                }
            }

            list = List.copyOf(arraylist);
        }

        return list;
    }

    public static void render(DrawContext var0, float var1, boolean var2, boolean var3) {
        if (!var3) {
            if (flag) {
                priv_zm();
            }

            HudContext hudcontext = CONTEXT;
            if (hudcontext.beginPhase(var0, var1, var2)) {
                boolean flagx = HudModules.hud().animations();
                float f = (float)var0.getScaledWindowWidth();
                float f1 = (float)var0.getScaledWindowHeight();
                LIST.clear();

                for (HudElement hudelement : elements()) {
                    boolean flag1 = hudelement.isEnabled() && !var3 && (var2 || hudelement.hasEnoughInfo(hudcontext));
                    hudelement.presence.setOwner(flag1 ? 1.0 : 0.0);
                    if (!flagx) {
                        hudelement.presence.snap(flag1 ? 1.0 : 0.0);
                    }

                    float f2 = hudelement.presence.getFloat();
                    if (!(f2 > 0.004F) && !flag1) {
                        if (hudelement.measured || hudelement.placed) {
                            hudcontext.forget(hudelement);
                        }

                        hudelement.bounds[2] = 0.0F;
                        hudelement.bounds[3] = 0.0F;
                        hudelement.measured = false;
                        hudelement.placed = false;
                        hudelement.justEnabled = false;
                        hudelement.clearPush();
                    } else {
                        LIST.add(hudelement);
                        hudelement.rollMotion();
                    }
                }

                HudElement hudelement1 = hudElement2 != null ? hudElement2 : hudElement3;
                if (hudelement1 != null && LIST.remove(hudelement1)) {
                    LIST.add(hudelement1);
                }

                LIST_2.clear();

                for (HudElement hudelement2 : LIST) {
                    hudcontext.element(hudelement2, 1.0F);

                    try {
                        HudLayout.Data_d hudlayout$data_d = priv_sm(hudcontext, hudelement2, hudelement2.presence.getFloat(), f, f1, flagx);
                        if (hudlayout$data_d != null) {
                            LIST_2.add(hudlayout$data_d);
                        }
                    } catch (RuntimeException var12) {
                        hudcontext.resetClips();
                        HudModules.fail(hudelement2, var12);
                    }
                }

                if (hudElement != null && hudcontext.mc.player != null) {
                    priv_xm(f, f1);
                    hudElement = null;
                }

                if (!var2) {
                    priv_im(f, f1);
                }

                priv_gm(f, f1, flagx);
                if (flag2 && editing && hudElement2 == null && hudElement3 == null && (hudElement5 == null || !hudElement5.reshaping())) {
                    commitNow();
                }

                if (!var2 && !LIST_2.isEmpty()) {
                    var0.createNewRootLayer();
                }

                if (!var2 && CarPrompt.active() && HudModules.byId("car_dash") instanceof CarDashModule cardashmodule) {
                    hudcontext.element(cardashmodule, 1.0F);
                    CarPrompt.render(hudcontext);
                }

                boolean flag2x = false;

                for (HudLayout.Data_d hudlayout$data_d1 : LIST_2) {
                    if (hudlayout$data_d1.tracked()) {
                        priv_fm(hudcontext, hudlayout$data_d1, flagx);
                        flag2x = true;
                    }
                }

                if (flag2x) {
                    var0.createNewRootLayer();
                }

                for (HudLayout.Data_d hudlayout$data_d2 : LIST_2) {
                    if (!hudlayout$data_d2.tracked()) {
                        priv_fm(hudcontext, hudlayout$data_d2, flagx);
                    }
                }

                GaussianBlur.flush();
                GlassBlurRenderer.flush();
                MirageGlassPipeline.flush();
            }
        }
    }

    private static void priv_aam(HudElement var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        HudAnchor hudanchor = HudAnchor.nearest(var1 + var3 / 2.0F, var2 + var4 / 2.0F, var5, var6);
        float f = var1 + hudanchor.fx() * var3 - hudanchor.fx() * var5;
        float f1 = var2 + hudanchor.fy() * var4 - hudanchor.fy() * var6;
        var0.place(hudanchor, (float)Math.round(f * 2.0F) / 2.0F, (float)Math.round(f1 * 2.0F) / 2.0F);
    }

    private static boolean priv_em(float[] var0, float[] var1) {
        return var0[0] + var0[2] > var1[0] && var1[0] + var1[2] > var0[0];
    }

    private static float[] priv_lm(HudElement var0, float var1, float var2, float var3, float var4, boolean var5) {
        if (var0.isCustomPosition()) {
            HudAnchor hudanchor = var0.anchor();
            float f = hudanchor.fx() * var3 + var0.x() - hudanchor.fx() * var1;
            float f1 = hudanchor.fy() * var4 + var0.y() - hudanchor.fy() * var2;
            f = Math.clamp(f, 0.0F, Math.max(0.0F, var3 - var1));
            f1 = Math.clamp(f1, 0.0F, Math.max(0.0F, var4 - var2));
            return new float[]{f, f1};
        } else {
            return priv_mm(var0, var1, var2, var3, var4, var5);
        }
    }

    private static HudLayout.Data_d priv_sm(HudContext var0, HudElement var1, float var2, float var3, float var4, boolean var5) {
        if (!var0.preview && !var1.hasEnoughInfo(var0) && var2 <= 0.005F) {
            return null;
        } else {
            Measure measure = var1.measure(var0);
            if (measure != null && (var0.preview || !(measure.getWidth() <= 0.0F) || !(measure.getHeight() <= 0.0F))) {
                if (!var1.measured || !var5) {
                    var1.animatedWidth.snap((double)measure.getWidth());
                    var1.animatedHeight.snap((double)measure.getHeight());
                    var1.measured = true;
                }

                float f = Math.max(1.0F, var1.animatedWidth.setOwner((double)measure.getWidth()).getFloat());
                float f1 = Math.max(1.0F, var1.animatedHeight.setOwner((double)measure.getHeight()).getFloat());
                var1.innerWidth = f;
                var1.contentHeight = f1;
                float f2 = Math.max(1.0F, measure.getHeight());
                if (!var0.preview || var0.mc.player != null) {
                    float f3 = Math.max(f2, var1.minimumStackHeight());
                    if (var1.restingContentHeight <= 0.0F) {
                        var1.restingContentHeight = f3;
                        var1.smallestContentHeight = f3;
                    } else if (!var0.preview) {
                        var1.smallestContentHeight = Math.min(var1.smallestContentHeight, f3);
                    }
                }

                float f11 = var1.scaleFactor();
                boolean flagx = var1 == hudElement3;
                if (!var1.placed || !var5 || flagx) {
                    var1.animatedScale.snap((double)f11);
                }

                float f4 = Math.max(0.1F, var1.animatedScale.setOwner((double)f11).getFloat());
                var1.drawnScaleFactor = f4;
                boolean flag1 = var1 == hudElement2;
                float f5 = f * f4;
                float f6 = f1 * f4;
                float[] afloat = var0.preview ? null : var1.trackedPosition(var0, f5, f6, var3, var4);
                float[] afloat1 = underWatermark(var1, f5, f6, var3);
                float[] afloat2 = flag1
                    ? new float[]{Math.clamp(floatValue, 0.0F, Math.max(0.0F, var3 - f5)), Math.clamp(floatValue2, 0.0F, Math.max(0.0F, var4 - f6))}
                    : (afloat != null ? afloat : (afloat1 != null ? afloat1 : priv_lm(var1, f5, f6, var3, var4, false)));
                if (!var1.placed || !var5 || afloat != null || flagx || flag1) {
                    if (!var1.placed) {
                        var1.justEnabled = true;
                    }

                    var1.animatedX.snap((double)afloat2[0]);
                    var1.animatedY.snap((double)afloat2[1]);
                    var1.placed = true;
                }

                float f7 = afloat != null ? afloat2[0] : var1.animatedX.setOwner((double)afloat2[0]).getFloat();
                float f8 = afloat != null ? afloat2[1] : var1.animatedY.setOwner((double)afloat2[1]).getFloat();
                float f9 = Math.clamp(var2, 0.0F, 1.0F);
                float f10 = f9 * f9 * (3.0F - 2.0F * f9);
                if (var1.popsIn() && afloat == null && !flag1 && !flagx) {
                    f8 += (1.0F - f10) * 6.0F;
                }

                var1.bounds[0] = f7;
                var1.bounds[1] = f8;
                var1.bounds[2] = f5;
                var1.bounds[3] = f6;
                var1.drawnScale = var1.displayScale(f10);
                return new HudLayout.Data_d(var1, f10, Math.max(f2, f1) * f4, afloat == null && afloat1 == null, afloat != null);
            } else {
                return null;
            }
        }
    }

    private static void priv_im(float var0, float var1) {
        LIST_3.clear();

        for (HudLayout.Data_d hudlayout$data_d : LIST_2) {
            HudElement hudelement = hudlayout$data_d.element();
            if (hudlayout$data_d.stackable() && (!(hudelement instanceof CarDashModule) || hudelement.isCustomPosition())) {
                float[] afloat = hudelement.bounds;
                float f = hudelement.restingContentHeight * hudelement.drawnScaleFactor;
                float f1 = hudelement.smallestContentHeight * hudelement.drawnScaleFactor;
                float f2 = priv_lm(hudelement, afloat[2], f, var0, var1, true)[1];
                float f3 = priv_lm(hudelement, afloat[2], f1, var0, var1, true)[1];
                LIST_3.add(new HudLayout.Data_af(afloat, afloat[1], f2, f, f3 + f1, f1, hudlayout$data_d.visualHeight()));
            }
        }

        LIST_3.sort((var0x, var1x) -> Float.compare(var0x.restingY(), var1x.restingY()));

        for (int i = 0; i < LIST_3.size(); i++) {
            HudLayout.Data_af hudlayout$data_af = LIST_3.get(i);
            float f5 = hudlayout$data_af.originalY();

            for (int j = 0; j < i; j++) {
                HudLayout.Data_af hudlayout$data_af1 = LIST_3.get(j);
                if (priv_em(hudlayout$data_af1.bounds(), hudlayout$data_af.bounds())) {
                    float f6 = hudlayout$data_af1.restingHeight();
                    float f7 = hudlayout$data_af.restingY() - (hudlayout$data_af1.restingY() + f6);
                    if (f7 < -0.5F) {
                        f7 = hudlayout$data_af.restingY() - hudlayout$data_af1.smallestBottom();
                        f6 = hudlayout$data_af1.smallestHeight();
                    }

                    boolean flagx = hudlayout$data_af1.bounds()[1] > hudlayout$data_af1.originalY() + 0.5F;
                    if (f7 >= -0.5F && (flagx || hudlayout$data_af1.visualHeight() > f6 + 0.5F)) {
                        float f4 = f7 > 20.0F ? 6.0F : Math.max(0.0F, f7);
                        f5 = Math.max(f5, hudlayout$data_af1.bounds()[1] + hudlayout$data_af1.visualHeight() + f4);
                    }
                }
            }

            hudlayout$data_af.bounds()[1] = Math.max(hudlayout$data_af.originalY(), Math.min(f5, var1 - hudlayout$data_af.visualHeight()));
        }
    }

    private static void priv_gm(float var0, float var1, boolean var2) {
        LIST_4.clear();
        LIST_5.clear();
        LIST_6.clear();

        for (HudLayout.Data_d hudlayout$data_d : LIST_2) {
            if (!hudlayout$data_d.tracked()) {
                LIST_4.add(hudlayout$data_d);
            }
        }

        LIST_4.sort((var1xx, var2x) -> {
            int j = Integer.compare(priv_vm(var1xx), priv_vm(var2x));
            return j != 0 ? j : Float.compare(priv_om(var1xx, var1), priv_om(var2x, var1));
        });

        for (HudLayout.Data_d hudlayout$data_d1 : LIST_4) {
            HudElement hudelement = hudlayout$data_d1.element();
            float[] afloat = hudelement.bounds;
            float f = afloat[0];
            float f1 = afloat[1];
            hudelement.homeX = f;
            hudelement.homeY = f1;
            int i = priv_vm(hudlayout$data_d1);
            boolean flagx = i >= 2;
            boolean flag1 = hudlayout$data_d1.alpha() >= 0.3F && afloat[2] > 2.0F && afloat[3] > 2.0F;
            boolean flag2x = hudelement.justEnabled && afloat[2] > 2.0F && afloat[3] > 2.0F;
            float f2 = f;
            float f3 = f1;
            if (flagx && (flag1 || flag2x)) {
                SnapEdges.Data_w snapedges$data_w = editing
                    ? SnapEdges.Data_w.EVEN
                    : (f1 + afloat[3] / 2.0F > var1 / 2.0F ? SnapEdges.Data_w.UPWARD : SnapEdges.Data_w.DOWNWARD);
                List listx = "watermark".equals(hudelement.id()) ? LIST_5.stream().filter(var0x -> !LIST_6.contains(var0x)).toList() : LIST_5;
                float[] afloat1 = i == 4
                    ? CarDashModule.freeCorner(afloat[2], afloat[3], listx, var0, var1)
                    : SnapEdges.nearestFree(f, f1, afloat[2], afloat[3], listx, 6.0F, var0, var1, snapedges$data_w, hudelement.pushSide);
                f2 = afloat1[0];
                f3 = afloat1[1];
                hudelement.pushSide = SnapEdges.side(f2 - f, f3 - f1);
                if (flag2x || i == 4) {
                    hudelement.pushX.snap((double)(f2 - f));
                    hudelement.pushY.snap((double)(f3 - f1));
                    hudelement.justEnabled = false;
                }
            } else if (flagx) {
                f2 = f + (float)hudelement.pushX.owner();
                f3 = f1 + (float)hudelement.pushY.owner();
            } else {
                hudelement.pushSide = 0;
                hudelement.justEnabled = false;
            }

            hudelement.pushX.setOwner((double)(f2 - f));
            hudelement.pushY.setOwner((double)(f3 - f1));
            if (!var2 || i == 0) {
                hudelement.pushX.snap((double)(f2 - f));
                hudelement.pushY.snap((double)(f3 - f1));
            }

            afloat[0] = f + hudelement.pushX.getFloat();
            afloat[1] = f1 + hudelement.pushY.getFloat();
            if (flag1 || flag2x) {
                float[] afloat2 = new float[]{f2, f3, afloat[2], afloat[3]};
                LIST_5.add(afloat2);
                if (!hudlayout$data_d1.stackable()) {
                    LIST_6.add(afloat2);
                }
            }
        }
    }

    private static void priv_fm(HudContext var0, HudLayout.Data_d var1, boolean var2) {
        HudElement hudelement = var1.element();
        if (var0.preview && editing && PieceStyle.isGlass() && (hudelement == hudElement2 || hudelement == hudElement3)) {
            priv_pm(var0);
        }

        if (hudelement == hudElement2) {
            var0.penalizedPathLength.createNewRootLayer();
        }

        try {
            priv_wm(var0, hudelement, var1.alpha(), var2);
        } catch (RuntimeException var5) {
            var0.resetClips();
            HudModules.fail(hudelement, var5);
        }
    }

    private static void priv_pm(HudContext var0) {
        GaussianBlur.flush();
        GlassBlurRenderer.flush();
        MirageGlassPipeline.flush();
        GameRendererAccessor mbo = (GameRendererAccessor)var0.mc.gameRenderer;
        mbo.zelesta$guiRenderer().render(mbo.zelesta$fogRenderer().getFogBuffer(FogType.NONE));
        SceneSnapshot.markNewFrame();
    }

    private static boolean priv_um(HudElement var0) {
        if (hudElement2 != null && var0 instanceof WatermarkModule watermarkmodule && watermarkmodule.canDock(hudElement2)) {
            return true;
        }

        return false;
    }

    private static int priv_vm(HudLayout.Data_d var0) {
        HudElement hudelement = var0.element();
        if (hudelement == hudElement2 || hudelement == hudElement3) {
            return 0;
        } else if (!var0.stackable() || hudelement == hudElement5 || priv_um(hudelement)) {
            return 1;
        } else if (!editing && hudelement instanceof CarDashModule && !hudelement.isCustomPosition()) {
            return 4;
        } else {
            String s = hudelement.id();
            return !"notifications".equals(s) && !"island".equals(s) ? 3 : 2;
        }
    }

    private static boolean priv_ym(String var0) {
        HudModule hudmodule = HudModules.byId(var0);
        return hudmodule != null && hudmodule.isEnabled();
    }

    private static float priv_om(HudLayout.Data_d var0, float var1) {
        float[] afloat = var0.element().bounds;
        float f = afloat[1] + afloat[3] / 2.0F;
        return f < var1 / 2.0F ? afloat[1] : var1 - afloat[1] - afloat[3];
    }

    private static float[] priv_mm(HudElement var0, float var1, float var2, float var3, float var4, boolean var5) {
        String s = var0.id();
        if (var0 instanceof CarDashModule) {
            return new float[]{Math.max(0.0F, var3 - var1 - 8.0F), Math.max(0.0F, var4 - var2 - 8.0F)};
        } else if ("watermark".equals(s)) {
            return new float[]{8.0F, 8.0F};
        } else if ("coordinates".equals(s)) {
            float f10 = 8.0F + priv_nm("watermark", 40.0F, var5);
            return new float[]{8.0F, f10};
        } else if ("keybinds".equals(s)) {
            float f9 = 8.0F + priv_nm("watermark", 40.0F, var5) + priv_nm("coordinates", 18.0F, var5);
            return new float[]{8.0F, f9};
        } else if ("inventory".equals(s)) {
            float f8 = 8.0F + priv_nm("watermark", 40.0F, var5) + priv_nm("coordinates", 18.0F, var5) + priv_nm("keybinds", 18.0F, var5);
            return new float[]{8.0F, f8};
        } else if ("staff".equals(s)) {
            return new float[]{var3 - 8.0F - var1, 8.0F};
        } else if ("potions".equals(s)) {
            float f7 = 8.0F + priv_nm("staff", 18.0F, var5);
            return new float[]{var3 - 8.0F - var1, f7};
        } else if ("speed".equals(s)) {
            float f6 = 8.0F + priv_nm("staff", 18.0F, var5) + priv_nm("potions", 18.0F, var5);
            return new float[]{var3 - 8.0F - var1, f6};
        } else if ("scoreboard".equals(s)) {
            float f5 = 8.0F + priv_nm("staff", 18.0F, var5) + priv_nm("potions", 18.0F, var5) + priv_nm("speed", 18.0F, var5);
            return new float[]{var3 - 8.0F - var1, f5};
        } else if ("music".equals(s)) {
            float f4 = 54.0F;
            return new float[]{var3 / 2.0F - var1 / 2.0F, f4};
        } else if ("notifications".equals(s)) {
            float f3 = 54.0F + priv_nm("music", 77.0F, var5);
            return new float[]{var3 / 2.0F - var1 / 2.0F, f3};
        } else if ("lyrics".equals(s)) {
            float f2 = priv_ym("notifications") ? 32.0F : 0.0F;
            float f11 = 54.0F + priv_nm("music", 77.0F, var5) + f2;
            return new float[]{var3 / 2.0F - var1 / 2.0F, f11};
        } else if ("target_hud".equals(s)) {
            return new float[]{var3 / 2.0F + 16.0F, var4 / 2.0F + 10.0F};
        } else if (!"hotbar".equals(s) && !"armor".equals(s)) {
            return new float[]{8.0F, 8.0F};
        } else {
            boolean flagx = priv_ym("hotbar");
            float f = 266.0F;
            if ("hotbar".equals(s)) {
                return new float[]{var3 / 2.0F - f / 2.0F, var4 - 8.0F - var2};
            } else {
                float f1 = flagx ? var3 / 2.0F + f / 2.0F + 6.0F : var3 / 2.0F - 60.5F;
                return new float[]{f1, var4 - 8.0F - 34.0F};
            }
        }
    }

    private static float priv_nm(String var0, float var1, boolean var2) {
        if (HudModules.byId(var0) instanceof HudElement hudelement) {
            float f = Math.clamp(hudelement.presence.getFloat(), 0.0F, 1.0F);
            if (f <= 0.004F) {
                return 0.0F;
            } else {
                float f1 = var2 && hudelement.restingContentHeight > 0.0F
                    ? hudelement.restingContentHeight * hudelement.drawnScaleFactor
                    : (hudelement.bounds()[3] > 0.0F ? hudelement.bounds()[3] : (hudelement.contentHeight > 0.0F ? hudelement.contentHeight : var1));
                return (f1 + 6.0F) * f;
            }
        } else {
            return 0.0F;
        }
    }

    private static void priv_wm(HudContext var0, HudElement var1, float var2, boolean var3) {
        float f = var1.innerWidth;
        float f1 = var1.contentHeight;
        float f2 = var1.drawnScaleFactor;
        boolean flagx = hudElement2 != null
            && hudElement2 != var1
            && hudElement4 != var1
            && SnapEdges.overlaps(var1.bounds[0], var1.bounds[1], var1.bounds[2], var1.bounds[3], hudElement2.bounds);
        double d0 = flagx ? 1.0 : 0.0;
        var1.dim.setOwner(d0);
        if (!var3) {
            var1.dim.snap(d0);
        }

        var0.element(var1, var2 * (1.0F - 0.65F * Math.clamp(var1.dim.getFloat(), 0.0F, 1.0F)));
        var0.penalizedPathLength.getMatrices().pushMatrix();

        try {
            var0.penalizedPathLength.getMatrices().translate(var1.bounds[0] + f * f2 / 2.0F, var1.bounds[1] + f1 * f2 / 2.0F);
            float f3 = Math.clamp(var1.lift.getFloat(), 0.0F, 1.0F);
            float f4 = f2 * var1.drawnScale * (PieceStyle.isGlass() ? 1.0F + 0.04F * f3 : 1.0F);
            var0.penalizedPathLength.getMatrices().scale(f4, f4);
            var0.penalizedPathLength.getMatrices().translate(-f / 2.0F, -f1 / 2.0F);
            if (f3 > 0.02F && var1.background() != HudElement.Background.NONE && !PieceStyle.isGlass()) {
                Shapes.shadow(var0.penalizedPathLength, 0.0F, 3.0F * f3, f, f1, 8.0F, 12.0F + 12.0F * f3, (int)(120.0F * f3 * var2) << 24);
            }

            PieceStyle.beginGlintScope(var0);
            if (var1.drawsBackground()) {
                var0.background(0.0F, 0.0F, f, f1, 0.0F);
            }

            if (var1.pieceLayout() != null) {
                var1.pieceLayout().begin();
            }

            var1.render(var0, f, f1);
            if (var1.pieceLayout() != null) {
                var1.pieceLayout().commit();
            }
        } finally {
            PieceStyle.endGlintScope(var0.penalizedPathLength);
            var0.resetClips();
            var0.penalizedPathLength.getMatrices().popMatrix();
        }
    }

    private static void priv_zm() {
        flag = false;

        for (HudElement hudelement : elements()) {
            String s = hudelement.id();
            if ("keybinds".equals(s) || "potions".equals(s) || "cooldowns".equals(s) || "staff".equals(s)) {
                hudelement.pieceLayout().merged.setter(Boolean.valueOf(false));
                hudelement.pieceLayout().rowMerged.setter(Boolean.valueOf(false));
                if (hudelement.pieceLayout().headerJoin != null) {
                    hudelement.pieceLayout().headerJoin.setter(PieceLayout.HeaderJoin.CHIP);
                }
            } else if ("watermark".equals(s)) {
                hudelement.pieceLayout().rowMerged.setter(Boolean.valueOf(true));
            }
        }
    }

    public static boolean editing() {
        return editing;
    }

    public static void requestClientLayout() {
        flag = true;
    }

    public static void commitNow() {
        if (flag2) {
            flag2 = false;
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            float f = (float)minecraftclient.getWindow().getScaledWidth();
            float f1 = (float)minecraftclient.getWindow().getScaledHeight();

            for (HudElement hudelement : elements()) {
                float[] afloat = displacedFrom(hudelement);
                if (afloat != null) {
                    float f2 = hudelement.bounds[0];
                    float f3 = hudelement.bounds[1];
                    priv_aam(hudelement, afloat[0] + (float)hudelement.pushX.owner(), afloat[1] + (float)hudelement.pushY.owner(), afloat[2], afloat[3], f, f1);
                    hudelement.snapPosition(f2, f3);
                    hudelement.clearPush();
                    ConfigStorage.markDirty();
                }
            }
        }
    }

    public static void endDrag() {
        if (hudElement2 != null) {
            hudElement2.lift.setOwner(0.0);
            hudElement2 = null;
        }

        hudElement4 = null;
    }

    public static void setEditing(boolean var0) {
        if (!var0) {
            commitNow();
        }

        editing = var0;
        if (!var0) {
            endDrag();
            hudElement3 = null;
            hudElement5 = null;

            for (HudElement hudelement : elements()) {
                hudelement.lift.setOwner(0.0);
                if (hudelement.pieceLayout() != null) {
                    hudelement.pieceLayout().clearLift();
                }
            }
        }
    }

    public static void placeAt(HudElement var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        priv_aam(var0, var1, var2, var3, var4, var5, var6);
        if (editing) {
            hudElement = var0;
        }
    }

    public static float[] autoPosition(HudElement var0, float var1, float var2, float var3, float var4) {
        return priv_mm(var0, var1, var2, var3, var4, false);
    }

    public static void renderInGame(DrawContext var0, RenderTickCounter var1) {
        if (!editing) {
            if (Panic.isPanicActive()) {
                return;
            }

            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.currentScreen instanceof ClickGuiScreen) {
                return;
            }

            HudSettingsModule hudsettingsmodule = HudModules.hud();
            boolean flagx = minecraftclient.options.hudHidden || hudsettingsmodule.hideWithDebug() && minecraftclient.getDebugHud().shouldShowDebugHud();
            render(var0, var1.getTickProgress(false), false, flagx);
        }
    }

    public static float[] contentSize(HudElement var0) {
        return new float[]{var0.innerWidth, var0.contentHeight};
    }

    public static void commitLater(HudElement var0) {
        hudElement5 = var0;
        flag2 = true;
    }

    public static float[] displacedFrom(HudElement var0) {
        return SnapEdges.side((float)var0.pushX.owner(), (float)var0.pushY.owner()) == 0
            ? null
            : new float[]{var0.homeX, var0.homeY, var0.bounds[2], var0.bounds[3]};
    }

    public static void setResizing(HudElement var0) {
        hudElement3 = var0;
    }

    public static void previewDrag(HudElement var0, float var1, float var2) {
        if (hudElement2 != var0) {
            hudElement2 = var0;
            var0.lift.setOwner(1.0);
        }

        floatValue = var1;
        floatValue2 = var2;
    }

    public static void setDockPull(HudElement var0, HudElement var1) {
        var0.lift.setOwner(var1 != null ? 0.25 : 1.0);
        hudElement4 = var1;
    }

    public static float[] underWatermark(HudElement var0, float var1, float var2, float var3) {
        if (!(var0 instanceof LyricsModule lyricsmodule) || !lyricsmodule.underWatermark.isOn()) {
            return null;
        }

        if (HudModules.byId("watermark") instanceof HudElement hudelement && hudelement.isEnabled() && !(hudelement.bounds()[2] <= 0.0F)) {
            float[] afloat = hudelement.bounds();
            float f = Math.min(afloat[0] + afloat[2] + 6.0F, Math.max(0.0F, var3 - var1));
            return new float[]{f, afloat[1] + (afloat[3] - var2) / 2.0F};
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_af(
        float[] bounds, float originalY, float restingY, float restingHeight, float smallestBottom, float smallestHeight, float visualHeight
    ) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_d(HudElement element, float alpha, float visualHeight, boolean stackable, boolean tracked) {
    }
}
