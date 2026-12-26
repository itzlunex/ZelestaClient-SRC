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
    private static HudElement watermark;
    private static HudElement watermark2;
    private static float bound;
    private static float bound2;
    private static HudElement resizing;
    private static HudElement hudElement4;
    private static HudElement watermark3;
    private static boolean flag2;
    private static final List<HudElement> LIST = new ArrayList<>(32);
    private static final List<HudLayout.Data_d> LIST_2 = new ArrayList<>(32);
    private static final List<HudLayout.Data_af> LIST_3 = new ArrayList<>(32);
    private static final List<HudLayout.Data_d> LIST_4 = new ArrayList<>(32);
    private static final List<float[]> LIST_5 = new ArrayList<>(32);
    private static final List<float[]> LIST_6 = new ArrayList<>(4);
    private static final float FLOAT_VALUE = 0.3F;
    private static final float FLOAT_VALUE_2 = 0.04F;

    private static void clampToScreen(float width, float scaledWindowHeight) {
        float[] bounds = watermark.bounds;
        float bound = bounds[2];
        float bound2 = bounds[3];
        float[] afloat1 = position(watermark, bound, bound2, width, scaledWindowHeight);
        float[] afloat2 = new float[]{afloat1[0], afloat1[1], bound, bound2};

        for (HudLayout.Data_d data : LIST_2) {
            HudElement hudElement = data.element();
            float[] bounds2 = hudElement.bounds;
            boolean flagx = bounds2[1] < afloat2[1] && overlapsHorizontally(bounds2, afloat2) && afloat2[1] - bounds2[1] - data.visualHeight() <= 20.0F;
            if (data.stackable() && (hudElement == watermark || flagx)) {
                float smallestContentHeight = Math.max(data.visualHeight() / hudElement.drawnScaleFactor, hudElement.minimumStackHeight());
                hudElement.restingContentHeight = smallestContentHeight;
                hudElement.smallestContentHeight = smallestContentHeight;
            }
        }
    }

    private HudLayout() {
    }

    public static HudContext context() {
        return CONTEXT;
    }

    public static float[] position(HudElement watermark, float bound, float bound2, float width, float scaledWindowHeight) {
        float[] afloat = underWatermark(watermark, bound, bound2, width);
        return afloat != null ? afloat : resolvePosition(watermark, bound, bound2, width, scaledWindowHeight, false);
    }

    public static List<HudElement> elements() {
        if (list == null) {
            ArrayList list2 = new ArrayList();

            for (HudModule hudModule : HudModules.all()) {
                if (hudModule instanceof HudElement hudElement) {
                    list2.add(hudElement);
                }
            }

            list = List.copyOf(list2);
        }

        return list;
    }

    public static void render(DrawContext penalizedPathLength, float tickProgress, boolean preview, boolean var3) {
        if (!var3) {
            if (flag) {
                migrateLayoutDefaults();
            }

            HudContext context = CONTEXT;
            if (context.beginPhase(penalizedPathLength, tickProgress, preview)) {
                boolean animations = HudModules.hud().animations();
                float width = (float)penalizedPathLength.getScaledWindowWidth();
                float scaledWindowHeight = (float)penalizedPathLength.getScaledWindowHeight();
                LIST.clear();

                for (HudElement hudElement : elements()) {
                    boolean flag1 = hudElement.isEnabled() && !var3 && (preview || hudElement.hasEnoughInfo(context));
                    hudElement.presence.setOwner(flag1 ? 1.0 : 0.0);
                    if (!animations) {
                        hudElement.presence.snap(flag1 ? 1.0 : 0.0);
                    }

                    float presence = hudElement.presence.getFloat();
                    if (!(presence > 0.004F) && !flag1) {
                        if (hudElement.measured || hudElement.placed) {
                            context.forget(hudElement);
                        }

                        hudElement.bounds[2] = 0.0F;
                        hudElement.bounds[3] = 0.0F;
                        hudElement.measured = false;
                        hudElement.placed = false;
                        hudElement.justEnabled = false;
                        hudElement.clearPush();
                    } else {
                        LIST.add(hudElement);
                        hudElement.rollMotion();
                    }
                }

                HudElement hudElement = watermark2 != null ? watermark2 : resizing;
                if (hudElement != null && LIST.remove(hudElement)) {
                    LIST.add(hudElement);
                }

                LIST_2.clear();

                for (HudElement watermark : LIST) {
                    context.element(watermark, 1.0F);

                    try {
                        HudLayout.Data_d data = prepareElement(context, watermark, watermark.presence.getFloat(), width, scaledWindowHeight, animations);
                        if (data != null) {
                            LIST_2.add(data);
                        }
                    } catch (RuntimeException runtimeException) {
                        context.resetClips();
                        HudModules.fail(watermark, runtimeException);
                    }
                }

                if (watermark != null && context.mc.player != null) {
                    clampToScreen(width, scaledWindowHeight);
                    watermark = null;
                }

                if (!preview) {
                    resolveStacking(width, scaledWindowHeight);
                }

                resolveCollisions(width, scaledWindowHeight, animations);
                if (flag2 && editing && watermark2 == null && resizing == null && (watermark3 == null || !watermark3.reshaping())) {
                    commitNow();
                }

                if (!preview && !LIST_2.isEmpty()) {
                    penalizedPathLength.createNewRootLayer();
                }

                if (!preview && CarPrompt.active() && HudModules.byId("car_dash") instanceof CarDashModule carDashModule) {
                    context.element(carDashModule, 1.0F);
                    CarPrompt.render(context);
                }

                boolean flag2x = false;

                for (HudLayout.Data_d data : LIST_2) {
                    if (data.tracked()) {
                        renderElement(context, data, animations);
                        flag2x = true;
                    }
                }

                if (flag2x) {
                    penalizedPathLength.createNewRootLayer();
                }

                for (HudLayout.Data_d data : LIST_2) {
                    if (!data.tracked()) {
                        renderElement(context, data, animations);
                    }
                }

                GaussianBlur.flush();
                GlassBlurRenderer.flush();
                MirageGlassPipeline.flush();
            }
        }
    }

    private static void placeFromTopLeft(HudElement watermark, float var1, float var2, float bound, float bound2, float width, float scaledHeight) {
        HudAnchor hudAnchor = HudAnchor.nearest(var1 + bound / 2.0F, var2 + bound2 / 2.0F, width, scaledHeight);
        float f = var1 + hudAnchor.fx() * bound - hudAnchor.fx() * width;
        float f1 = var2 + hudAnchor.fy() * bound2 - hudAnchor.fy() * scaledHeight;
        watermark.place(hudAnchor, (float)Math.round(f * 2.0F) / 2.0F, (float)Math.round(f1 * 2.0F) / 2.0F);
    }

    private static boolean overlapsHorizontally(float[] bounds, float[] var1) {
        return bounds[0] + bounds[2] > var1[0] && var1[0] + var1[2] > bounds[0];
    }

    private static float[] resolvePosition(HudElement watermark, float bound, float bound2, float width, float scaledWindowHeight, boolean var5) {
        if (watermark.isCustomPosition()) {
            HudAnchor anchor = watermark.anchor();
            float clamped = anchor.fx() * width + watermark.x() - anchor.fx() * bound;
            float clamped2 = anchor.fy() * scaledWindowHeight + watermark.y() - anchor.fy() * bound2;
            clamped = Math.clamp(clamped, 0.0F, Math.max(0.0F, width - bound));
            clamped2 = Math.clamp(clamped2, 0.0F, Math.max(0.0F, scaledWindowHeight - bound2));
            return new float[]{clamped, clamped2};
        } else {
            return defaultPosition(watermark, bound, bound2, width, scaledWindowHeight, var5);
        }
    }

    private static HudLayout.Data_d prepareElement(HudContext context, HudElement watermark, float presence, float width, float scaledWindowHeight, boolean animations) {
        if (!context.preview && !watermark.hasEnoughInfo(context) && presence <= 0.005F) {
            return null;
        } else {
            Measure measure = watermark.measure(context);
            if (measure != null && (context.preview || !(measure.getWidth() <= 0.0F) || !(measure.getHeight() <= 0.0F))) {
                if (!watermark.measured || !animations) {
                    watermark.animatedWidth.snap((double)measure.getWidth());
                    watermark.animatedHeight.snap((double)measure.getHeight());
                    watermark.measured = true;
                }

                float innerWidth = Math.max(1.0F, watermark.animatedWidth.setOwner((double)measure.getWidth()).getFloat());
                float contentHeight = Math.max(1.0F, watermark.animatedHeight.setOwner((double)measure.getHeight()).getFloat());
                watermark.innerWidth = innerWidth;
                watermark.contentHeight = contentHeight;
                float height = Math.max(1.0F, measure.getHeight());
                if (!context.preview || context.mc.player != null) {
                    float smallestContentHeight = Math.max(height, watermark.minimumStackHeight());
                    if (watermark.restingContentHeight <= 0.0F) {
                        watermark.restingContentHeight = smallestContentHeight;
                        watermark.smallestContentHeight = smallestContentHeight;
                    } else if (!context.preview) {
                        watermark.smallestContentHeight = Math.min(watermark.smallestContentHeight, smallestContentHeight);
                    }
                }

                float scaleFactor = watermark.scaleFactor();
                boolean flagx = watermark == resizing;
                if (!watermark.placed || !animations || flagx) {
                    watermark.animatedScale.snap((double)scaleFactor);
                }

                float drawnScaleFactor = Math.max(0.1F, watermark.animatedScale.setOwner((double)scaleFactor).getFloat());
                watermark.drawnScaleFactor = drawnScaleFactor;
                boolean flag1 = watermark == watermark2;
                float bound3 = innerWidth * drawnScaleFactor;
                float smallestHeight = contentHeight * drawnScaleFactor;
                float[] afloat = context.preview ? null : watermark.trackedPosition(context, bound3, smallestHeight, width, scaledWindowHeight);
                float[] afloat1 = underWatermark(watermark, bound3, smallestHeight, width);
                float[] afloat2 = flag1
                    ? new float[]{Math.clamp(bound, 0.0F, Math.max(0.0F, width - bound3)), Math.clamp(bound2, 0.0F, Math.max(0.0F, scaledWindowHeight - smallestHeight))}
                    : (afloat != null ? afloat : (afloat1 != null ? afloat1 : resolvePosition(watermark, bound3, smallestHeight, width, scaledWindowHeight, false)));
                if (!watermark.placed || !animations || afloat != null || flagx || flag1) {
                    if (!watermark.placed) {
                        watermark.justEnabled = true;
                    }

                    watermark.animatedX.snap((double)afloat2[0]);
                    watermark.animatedY.snap((double)afloat2[1]);
                    watermark.placed = true;
                }

                float f7 = afloat != null ? afloat2[0] : watermark.animatedX.setOwner((double)afloat2[0]).getFloat();
                float f8 = afloat != null ? afloat2[1] : watermark.animatedY.setOwner((double)afloat2[1]).getFloat();
                float presence2 = Math.clamp(presence, 0.0F, 1.0F);
                float alpha = presence2 * presence2 * (3.0F - 2.0F * presence2);
                if (watermark.popsIn() && afloat == null && !flag1 && !flagx) {
                    f8 += (1.0F - alpha) * 6.0F;
                }

                watermark.bounds[0] = f7;
                watermark.bounds[1] = f8;
                watermark.bounds[2] = bound3;
                watermark.bounds[3] = smallestHeight;
                watermark.drawnScale = watermark.displayScale(alpha);
                return new HudLayout.Data_d(watermark, alpha, Math.max(height, contentHeight) * drawnScaleFactor, afloat == null && afloat1 == null, afloat != null);
            } else {
                return null;
            }
        }
    }

    private static void resolveStacking(float width, float scaledWindowHeight) {
        LIST_3.clear();

        for (HudLayout.Data_d data : LIST_2) {
            HudElement watermark = data.element();
            if (data.stackable() && (!(watermark instanceof CarDashModule) || watermark.isCustomPosition())) {
                float[] bounds = watermark.bounds;
                float smallestHeight = watermark.restingContentHeight * watermark.drawnScaleFactor;
                float smallestHeight2 = watermark.smallestContentHeight * watermark.drawnScaleFactor;
                float restingY = resolvePosition(watermark, bounds[2], smallestHeight, width, scaledWindowHeight, true)[1];
                float f3 = resolvePosition(watermark, bounds[2], smallestHeight2, width, scaledWindowHeight, true)[1];
                LIST_3.add(new HudLayout.Data_af(bounds, bounds[1], restingY, smallestHeight, f3 + smallestHeight2, smallestHeight2, data.visualHeight()));
            }
        }

        LIST_3.sort((data, data2) -> Float.compare(data.restingY(), data2.restingY()));

        for (int i = 0; i < LIST_3.size(); i++) {
            HudLayout.Data_af data = LIST_3.get(i);
            float f5 = data.originalY();

            for (int j = 0; j < i; j++) {
                HudLayout.Data_af data2 = LIST_3.get(j);
                if (overlapsHorizontally(data2.bounds(), data.bounds())) {
                    float f6 = data2.restingHeight();
                    float f7 = data.restingY() - (data2.restingY() + f6);
                    if (f7 < -0.5F) {
                        f7 = data.restingY() - data2.smallestBottom();
                        f6 = data2.smallestHeight();
                    }

                    boolean flagx = data2.bounds()[1] > data2.originalY() + 0.5F;
                    if (f7 >= -0.5F && (flagx || data2.visualHeight() > f6 + 0.5F)) {
                        float f4 = f7 > 20.0F ? 6.0F : Math.max(0.0F, f7);
                        f5 = Math.max(f5, data2.bounds()[1] + data2.visualHeight() + f4);
                    }
                }
            }

            data.bounds()[1] = Math.max(data.originalY(), Math.min(f5, scaledWindowHeight - data.visualHeight()));
        }
    }

    private static void resolveCollisions(float width, float height, boolean animations) {
        LIST_4.clear();
        LIST_5.clear();
        LIST_6.clear();

        for (HudLayout.Data_d data : LIST_2) {
            if (!data.tracked()) {
                LIST_4.add(data);
            }
        }

        LIST_4.sort((data, data2) -> {
            int j = Integer.compare(stackPriority(data), stackPriority(data2));
            return j != 0 ? j : Float.compare(distanceToNearestEdge(data, height), distanceToNearestEdge(data2, height));
        });

        for (HudLayout.Data_d data : LIST_4) {
            HudElement hudElement = data.element();
            float[] bounds = hudElement.bounds;
            float homeX = bounds[0];
            float homeY = bounds[1];
            hudElement.homeX = homeX;
            hudElement.homeY = homeY;
            int i = stackPriority(data);
            boolean flagx = i >= 2;
            boolean flag1 = data.alpha() >= 0.3F && bounds[2] > 2.0F && bounds[3] > 2.0F;
            boolean flag2x = hudElement.justEnabled && bounds[2] > 2.0F && bounds[3] > 2.0F;
            float bound = homeX;
            float bound2 = homeY;
            if (flagx && (flag1 || flag2x)) {
                SnapEdges.Data_w upward = editing
                    ? SnapEdges.Data_w.EVEN
                    : (homeY + bounds[3] / 2.0F > height / 2.0F ? SnapEdges.Data_w.UPWARD : SnapEdges.Data_w.DOWNWARD);
                List list = "watermark".equals(hudElement.id()) ? LIST_5.stream().filter(var0x -> !LIST_6.contains(var0x)).toList() : LIST_5;
                float[] afloat1 = i == 4
                    ? CarDashModule.freeCorner(bounds[2], bounds[3], list, width, height)
                    : SnapEdges.nearestFree(homeX, homeY, bounds[2], bounds[3], list, 6.0F, width, height, upward, hudElement.pushSide);
                bound = afloat1[0];
                bound2 = afloat1[1];
                hudElement.pushSide = SnapEdges.side(bound - homeX, bound2 - homeY);
                if (flag2x || i == 4) {
                    hudElement.pushX.snap((double)(bound - homeX));
                    hudElement.pushY.snap((double)(bound2 - homeY));
                    hudElement.justEnabled = false;
                }
            } else if (flagx) {
                bound = homeX + (float)hudElement.pushX.owner();
                bound2 = homeY + (float)hudElement.pushY.owner();
            } else {
                hudElement.pushSide = 0;
                hudElement.justEnabled = false;
            }

            hudElement.pushX.setOwner((double)(bound - homeX));
            hudElement.pushY.setOwner((double)(bound2 - homeY));
            if (!animations || i == 0) {
                hudElement.pushX.snap((double)(bound - homeX));
                hudElement.pushY.snap((double)(bound2 - homeY));
            }

            bounds[0] = homeX + hudElement.pushX.getFloat();
            bounds[1] = homeY + hudElement.pushY.getFloat();
            if (flag1 || flag2x) {
                float[] afloat2 = new float[]{bound, bound2, bounds[2], bounds[3]};
                LIST_5.add(afloat2);
                if (!data.stackable()) {
                    LIST_6.add(afloat2);
                }
            }
        }
    }

    private static void renderElement(HudContext context, HudLayout.Data_d data, boolean animations) {
        HudElement hudElement = data.element();
        if (context.preview && editing && PieceStyle.isGlass() && (hudElement == watermark2 || hudElement == resizing)) {
            flushRenderers(context);
        }

        if (hudElement == watermark2) {
            context.penalizedPathLength.createNewRootLayer();
        }

        try {
            updatePresence(context, hudElement, data.alpha(), animations);
        } catch (RuntimeException runtimeException) {
            context.resetClips();
            HudModules.fail(hudElement, runtimeException);
        }
    }

    private static void flushRenderers(HudContext context) {
        GaussianBlur.flush();
        GlassBlurRenderer.flush();
        MirageGlassPipeline.flush();
        GameRendererAccessor mbo = (GameRendererAccessor)context.mc.gameRenderer;
        mbo.zelesta$guiRenderer().render(mbo.zelesta$fogRenderer().getFogBuffer(FogType.NONE));
        SceneSnapshot.markNewFrame();
    }

    private static boolean canDockToWatermark(HudElement hudElement) {
        if (watermark2 != null && hudElement instanceof WatermarkModule watermarkModule && watermarkModule.canDock(watermark2)) {
            return true;
        }

        return false;
    }

    private static int stackPriority(HudLayout.Data_d data) {
        HudElement hudElement = data.element();
        if (hudElement == watermark2 || hudElement == resizing) {
            return 0;
        } else if (!data.stackable() || hudElement == watermark3 || canDockToWatermark(hudElement)) {
            return 1;
        } else if (!editing && hudElement instanceof CarDashModule && !hudElement.isCustomPosition()) {
            return 4;
        } else {
            String s = hudElement.id();
            return !"notifications".equals(s) && !"island".equals(s) ? 3 : 2;
        }
    }

    private static boolean isModuleEnabled(String text) {
        HudModule hudModule = HudModules.byId(text);
        return hudModule != null && hudModule.isEnabled();
    }

    private static float distanceToNearestEdge(HudLayout.Data_d data, float height) {
        float[] bounds = data.element().bounds;
        float f = bounds[1] + bounds[3] / 2.0F;
        return f < height / 2.0F ? bounds[1] : height - bounds[1] - bounds[3];
    }

    private static float[] defaultPosition(HudElement watermark, float bound, float smallestHeight, float width, float scaledWindowHeight, boolean var5) {
        String s = watermark.id();
        if (watermark instanceof CarDashModule) {
            return new float[]{Math.max(0.0F, width - bound - 8.0F), Math.max(0.0F, scaledWindowHeight - smallestHeight - 8.0F)};
        } else if ("watermark".equals(s)) {
            return new float[]{8.0F, 8.0F};
        } else if ("coordinates".equals(s)) {
            float f10 = 8.0F + edgeInsetOf("watermark", 40.0F, var5);
            return new float[]{8.0F, f10};
        } else if ("keybinds".equals(s)) {
            float f9 = 8.0F + edgeInsetOf("watermark", 40.0F, var5) + edgeInsetOf("coordinates", 18.0F, var5);
            return new float[]{8.0F, f9};
        } else if ("inventory".equals(s)) {
            float f8 = 8.0F + edgeInsetOf("watermark", 40.0F, var5) + edgeInsetOf("coordinates", 18.0F, var5) + edgeInsetOf("keybinds", 18.0F, var5);
            return new float[]{8.0F, f8};
        } else if ("staff".equals(s)) {
            return new float[]{width - 8.0F - bound, 8.0F};
        } else if ("potions".equals(s)) {
            float f7 = 8.0F + edgeInsetOf("staff", 18.0F, var5);
            return new float[]{width - 8.0F - bound, f7};
        } else if ("speed".equals(s)) {
            float f6 = 8.0F + edgeInsetOf("staff", 18.0F, var5) + edgeInsetOf("potions", 18.0F, var5);
            return new float[]{width - 8.0F - bound, f6};
        } else if ("scoreboard".equals(s)) {
            float f5 = 8.0F + edgeInsetOf("staff", 18.0F, var5) + edgeInsetOf("potions", 18.0F, var5) + edgeInsetOf("speed", 18.0F, var5);
            return new float[]{width - 8.0F - bound, f5};
        } else if ("music".equals(s)) {
            float f4 = 54.0F;
            return new float[]{width / 2.0F - bound / 2.0F, f4};
        } else if ("notifications".equals(s)) {
            float f3 = 54.0F + edgeInsetOf("music", 77.0F, var5);
            return new float[]{width / 2.0F - bound / 2.0F, f3};
        } else if ("lyrics".equals(s)) {
            float f2 = isModuleEnabled("notifications") ? 32.0F : 0.0F;
            float f11 = 54.0F + edgeInsetOf("music", 77.0F, var5) + f2;
            return new float[]{width / 2.0F - bound / 2.0F, f11};
        } else if ("target_hud".equals(s)) {
            return new float[]{width / 2.0F + 16.0F, scaledWindowHeight / 2.0F + 10.0F};
        } else if (!"hotbar".equals(s) && !"armor".equals(s)) {
            return new float[]{8.0F, 8.0F};
        } else {
            boolean isModuleEnabled = isModuleEnabled("hotbar");
            float f = 266.0F;
            if ("hotbar".equals(s)) {
                return new float[]{width / 2.0F - f / 2.0F, scaledWindowHeight - 8.0F - smallestHeight};
            } else {
                float f1 = isModuleEnabled ? width / 2.0F + f / 2.0F + 6.0F : width / 2.0F - 60.5F;
                return new float[]{f1, scaledWindowHeight - 8.0F - 34.0F};
            }
        }
    }

    private static float edgeInsetOf(String text, float var1, boolean var2) {
        if (HudModules.byId(text) instanceof HudElement hudElement) {
            float presence = Math.clamp(hudElement.presence.getFloat(), 0.0F, 1.0F);
            if (presence <= 0.004F) {
                return 0.0F;
            } else {
                float f1 = var2 && hudElement.restingContentHeight > 0.0F
                    ? hudElement.restingContentHeight * hudElement.drawnScaleFactor
                    : (hudElement.bounds()[3] > 0.0F ? hudElement.bounds()[3] : (hudElement.contentHeight > 0.0F ? hudElement.contentHeight : var1));
                return (f1 + 6.0F) * presence;
            }
        } else {
            return 0.0F;
        }
    }

    private static void updatePresence(HudContext context, HudElement hudElement, float var2, boolean animations) {
        float innerWidth = hudElement.innerWidth;
        float contentHeight = hudElement.contentHeight;
        float drawnScaleFactor = hudElement.drawnScaleFactor;
        boolean flagx = watermark2 != null
            && watermark2 != hudElement
            && hudElement4 != hudElement
            && SnapEdges.overlaps(hudElement.bounds[0], hudElement.bounds[1], hudElement.bounds[2], hudElement.bounds[3], watermark2.bounds);
        double owner = flagx ? 1.0 : 0.0;
        hudElement.dim.setOwner(owner);
        if (!animations) {
            hudElement.dim.snap(owner);
        }

        context.element(hudElement, var2 * (1.0F - 0.65F * Math.clamp(hudElement.dim.getFloat(), 0.0F, 1.0F)));
        context.penalizedPathLength.getMatrices().pushMatrix();

        try {
            context.penalizedPathLength.getMatrices().translate(hudElement.bounds[0] + innerWidth * drawnScaleFactor / 2.0F, hudElement.bounds[1] + contentHeight * drawnScaleFactor / 2.0F);
            float lift = Math.clamp(hudElement.lift.getFloat(), 0.0F, 1.0F);
            float f4 = drawnScaleFactor * hudElement.drawnScale * (PieceStyle.isGlass() ? 1.0F + 0.04F * lift : 1.0F);
            context.penalizedPathLength.getMatrices().scale(f4, f4);
            context.penalizedPathLength.getMatrices().translate(-innerWidth / 2.0F, -contentHeight / 2.0F);
            if (lift > 0.02F && hudElement.background() != HudElement.Background.NONE && !PieceStyle.isGlass()) {
                Shapes.shadow(context.penalizedPathLength, 0.0F, 3.0F * lift, innerWidth, contentHeight, 8.0F, 12.0F + 12.0F * lift, (int)(120.0F * lift * var2) << 24);
            }

            PieceStyle.beginGlintScope(context);
            if (hudElement.drawsBackground()) {
                context.background(0.0F, 0.0F, innerWidth, contentHeight, 0.0F);
            }

            if (hudElement.pieceLayout() != null) {
                hudElement.pieceLayout().begin();
            }

            hudElement.render(context, innerWidth, contentHeight);
            if (hudElement.pieceLayout() != null) {
                hudElement.pieceLayout().commit();
            }
        } finally {
            PieceStyle.endGlintScope(context.penalizedPathLength);
            context.resetClips();
            context.penalizedPathLength.getMatrices().popMatrix();
        }
    }

    private static void migrateLayoutDefaults() {
        flag = false;

        for (HudElement hudElement : elements()) {
            String s = hudElement.id();
            if ("keybinds".equals(s) || "potions".equals(s) || "cooldowns".equals(s) || "staff".equals(s)) {
                hudElement.pieceLayout().merged.setter(Boolean.valueOf(false));
                hudElement.pieceLayout().rowMerged.setter(Boolean.valueOf(false));
                if (hudElement.pieceLayout().headerJoin != null) {
                    hudElement.pieceLayout().headerJoin.setter(PieceLayout.HeaderJoin.CHIP);
                }
            } else if ("watermark".equals(s)) {
                hudElement.pieceLayout().rowMerged.setter(Boolean.valueOf(true));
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
            MinecraftClient client = MinecraftClient.getInstance();
            float scaledWidth = (float)client.getWindow().getScaledWidth();
            float scaledHeight = (float)client.getWindow().getScaledHeight();

            for (HudElement watermark : elements()) {
                float[] afloat = displacedFrom(watermark);
                if (afloat != null) {
                    float bound = watermark.bounds[0];
                    float bound2 = watermark.bounds[1];
                    placeFromTopLeft(watermark, afloat[0] + (float)watermark.pushX.owner(), afloat[1] + (float)watermark.pushY.owner(), afloat[2], afloat[3], scaledWidth, scaledHeight);
                    watermark.snapPosition(bound, bound2);
                    watermark.clearPush();
                    ConfigStorage.markDirty();
                }
            }
        }
    }

    public static void endDrag() {
        if (watermark2 != null) {
            watermark2.lift.setOwner(0.0);
            watermark2 = null;
        }

        hudElement4 = null;
    }

    public static void setEditing(boolean editing2) {
        if (!editing2) {
            commitNow();
        }

        editing = editing2;
        if (!editing2) {
            endDrag();
            resizing = null;
            watermark3 = null;

            for (HudElement hudElement : elements()) {
                hudElement.lift.setOwner(0.0);
                if (hudElement.pieceLayout() != null) {
                    hudElement.pieceLayout().clearLift();
                }
            }
        }
    }

    public static void placeAt(HudElement watermark2, float var1, float var2, float bound, float bound2, float width, float height) {
        placeFromTopLeft(watermark2, var1, var2, bound, bound2, width, height);
        if (editing) {
            watermark = watermark2;
        }
    }

    public static float[] autoPosition(HudElement hudElement, float bound, float bound2, float width, float scaledWindowHeight) {
        return defaultPosition(hudElement, bound, bound2, width, scaledWindowHeight, false);
    }

    public static void renderInGame(DrawContext penalizedPathLength, RenderTickCounter renderTickCounter) {
        if (!editing) {
            if (Panic.isPanicActive()) {
                return;
            }

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.currentScreen instanceof ClickGuiScreen) {
                return;
            }

            HudSettingsModule hud = HudModules.hud();
            boolean flagx = client.options.hudHidden || hud.hideWithDebug() && client.getDebugHud().shouldShowDebugHud();
            render(penalizedPathLength, renderTickCounter.getTickProgress(false), false, flagx);
        }
    }

    public static float[] contentSize(HudElement hudElement) {
        return new float[]{hudElement.innerWidth, hudElement.contentHeight};
    }

    public static void commitLater(HudElement watermark) {
        watermark3 = watermark;
        flag2 = true;
    }

    public static float[] displacedFrom(HudElement watermark) {
        return SnapEdges.side((float)watermark.pushX.owner(), (float)watermark.pushY.owner()) == 0
            ? null
            : new float[]{watermark.homeX, watermark.homeY, watermark.bounds[2], watermark.bounds[3]};
    }

    public static void setResizing(HudElement resizing2) {
        resizing = resizing2;
    }

    public static void previewDrag(HudElement watermark, float bound3, float bound4) {
        if (watermark2 != watermark) {
            watermark2 = watermark;
            watermark.lift.setOwner(1.0);
        }

        bound = bound3;
        bound2 = bound4;
    }

    public static void setDockPull(HudElement watermark, HudElement hudElement) {
        watermark.lift.setOwner(hudElement != null ? 0.25 : 1.0);
        hudElement4 = hudElement;
    }

    public static float[] underWatermark(HudElement watermark, float bound, float bound2, float width) {
        if (!(watermark instanceof LyricsModule lyricsModule) || !lyricsModule.underWatermark.isOn()) {
            return null;
        }

        if (HudModules.byId("watermark") instanceof HudElement hudElement && hudElement.isEnabled() && !(hudElement.bounds()[2] <= 0.0F)) {
            float[] bounds = hudElement.bounds();
            float f = Math.min(bounds[0] + bounds[2] + 6.0F, Math.max(0.0F, width - bound));
            return new float[]{f, bounds[1] + (bounds[3] - bound2) / 2.0F};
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
