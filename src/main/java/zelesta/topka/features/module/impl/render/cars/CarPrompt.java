package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.block.ShapeContext;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.PieceStyle;
import zelesta.topka.features.module.impl.render.RealisticCars;
import zelesta.topka.other.utils.math.MathUtil;

@Environment(EnvType.CLIENT)
public final class CarPrompt {
    private static final float FLOAT_VALUE = 19.0F;
    private static final float FLOAT_VALUE_2 = 12.0F;
    private static final double DOUBLE_VALUE = 7.0;
    private static float floatValue;
    private static float floatValue2;
    private static long longValue;

    private CarPrompt() {
    }

    public static void reset() {
        floatValue = 0.0F;
        floatValue2 = 0.0F;
        longValue = 0L;
    }

    public static boolean active() {
        return RealisticCars.get() != null && CarController.visible() && (!CarController.mounted() || floatValue > 0.0F);
    }

    public static void render(HudContext var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        long i = System.nanoTime();
        float f = longValue == 0L ? 0.0F : Math.min(0.1F, (float)(i - longValue) / 1.0E9F);
        longValue = i;
        float f1 = priv_xks(minecraftclient) ? 1.0F : 0.0F;
        if (f1 != 0.0F || floatValue != 0.0F) {
            floatValue = floatValue + (f1 - floatValue) * (1.0F - (float)Math.exp((double)(-f * 16.0F)));
            if (floatValue < 0.01F) {
                floatValue = 0.0F;
            } else if (minecraftclient.player != null && minecraftclient.world != null) {
                float f2 = var0.partialTick;
                Vec3d vec3d = CarController.renderPosition(f2);
                Vec3d vec3d1 = minecraftclient.gameRenderer.getCamera().getCameraPos();
                double d0 = Math.toRadians((double)CarController.yaw(f2));
                Vec3d vec3d2 = vec3d1.subtract(vec3d);
                float f3 = Math.cos(d0) * vec3d2.x + Math.sin(d0) * vec3d2.z < 0.0 ? -1.0F : 1.0F;
                NamesHelper.Spec nameshelper$spec = CarController.spec();
                float f4 = nameshelper$spec.height() * (nameshelper$spec.x5() ? 0.55F : 0.62F);
                float f5 = nameshelper$spec.bike() ? 0.36F : nameshelper$spec.halfWidth() * (nameshelper$spec.x5() ? 0.88F : 0.94F);
                Vec3d vec3d3 = CarRenderer.worldPoint(f3 * f5, f4, nameshelper$spec.bike() ? 0.0F : nameshelper$spec.seat().z, f2);
                if (priv_eks(minecraftclient, vec3d1, vec3d3) && priv_eks(minecraftclient, vec3d1, vec3d.add(0.0, 0.7, 0.0))) {
                    Vec3d vec3d4 = MathUtil.worldSpaceToScreenSpace(vec3d3);
                    if (vec3d4.z > 0.0 && vec3d4.z < 1.0 && Double.isFinite(vec3d4.x) && Double.isFinite(vec3d4.y)) {
                        double d1 = minecraftclient.player.getEntityPos().distanceTo(vec3d);
                        float f6 = floatValue * (float)MathHelper.clamp((7.0 - d1) / 1.2, 0.0, 1.0);
                        if (!(f6 <= 0.01F)) {
                            boolean flag = CarController.canEnter();
                            floatValue2 = floatValue2 + ((float)(flag ? 1 : 0) - floatValue2) * (1.0F - (float)Math.exp((double)(-f * 14.0F)));
                            String s = CarController.boardKeyName();
                            String s1 = flag ? "Board" : "Come closer";
                            float f7 = Math.max(15.0F, PieceStyle.measureText(var0, s, 12.0F, true) + 7.0F);
                            float f8 = 4.0F + f7 + 6.0F + PieceStyle.measureText(var0, s1, 12.0F, false) + 8.0F;
                            float f9 = 2.0F / (float)minecraftclient.getWindow().getScaleFactor();
                            float f10 = (float)vec3d4.x * f9;
                            float f11 = (float)vec3d4.y * f9;
                            DrawContext drawcontext = var0.penalizedPathLength;
                            if (!(f10 < 0.0F) && !(f11 < 0.0F) && !(f10 > (float)drawcontext.getScaledWindowWidth()) && !(f11 > (float)drawcontext.getScaledWindowHeight())) {
                                float f12 = Math.clamp(f10 - f8 / 2.0F, 3.0F, Math.max(3.0F, (float)drawcontext.getScaledWindowWidth() - f8 - 3.0F));
                                float f13 = Math.clamp(
                                    f11 - 19.0F - 7.0F + (1.0F - f6) * 4.0F, 3.0F, Math.max(3.0F, (float)drawcontext.getScaledWindowHeight() - 19.0F - 3.0F)
                                );
                                float f14 = var0.getAlpha;

                                try {
                                    var0.getAlpha = f6;
                                    PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
                                    piecestyle$cell.x = f12;
                                    piecestyle$cell.y = f13;
                                    piecestyle$cell.w = f8;
                                    piecestyle$cell.h = 19.0F;
                                    piecestyle$cell.fill = -16777216;
                                    PieceStyle.el(drawcontext, var0, piecestyle$cell);
                                    int j = var0.accent();
                                    int k = j & 16777215 | (int)(36.0F + 42.0F * floatValue2) << 24;
                                    var0.fill(f12 + 3.0F, f13 + 3.0F, f7, 13.0F, 4.0F, k);
                                    PieceStyle.txt(drawcontext, var0, s, f12 + 3.0F + f7 / 2.0F, f13 + 9.5F, 12.0F, flag ? j : -7631975, true, 2);
                                    PieceStyle.txt(drawcontext, var0, s1, f12 + f7 + 10.0F, f13 + 9.5F, 12.0F, -1250062, false, 0);
                                    var0.fill(f10 - 4.0F, f11 - 4.0F, 8.0F, 8.0F, 4.0F, k);
                                    var0.fill(f10 - 1.6F, f11 - 1.6F, 3.2F, 3.2F, 2.0F, j);
                                } finally {
                                    var0.getAlpha = f14;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean priv_eks(MinecraftClient var0, Vec3d var1, Vec3d var2) {
        return var0.world.raycast(new RaycastContext(var1, var2, ShapeType.VISUAL, FluidHandling.NONE, ShapeContext.absent())).getType()
            == Type.MISS;
    }

    private static boolean priv_xks(MinecraftClient var0) {
        RealisticCars realisticcars = RealisticCars.get();
        return realisticcars != null
            && realisticcars.isEnabled()
            && realisticcars.hud()
            && CarController.available(var0)
            && CarController.visible()
            && !CarController.mounted()
            && CarController.boarding(CarRenderer.partialTick()) <= 0.05F
            && realisticcars.boardKey() != -1
            && !var0.options.hudHidden
            && var0.currentScreen == null
            && var0.getOverlay() == null;
    }
}
