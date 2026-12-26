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
    private static long lastTime;

    private CarPrompt() {
    }

    public static void reset() {
        floatValue = 0.0F;
        floatValue2 = 0.0F;
        lastTime = 0L;
    }

    public static boolean active() {
        return RealisticCars.get() != null && CarController.visible() && (!CarController.mounted() || floatValue > 0.0F);
    }

    public static void render(HudContext hud) {
        MinecraftClient client = MinecraftClient.getInstance();
        long now = System.nanoTime();
        float f = lastTime == 0L ? 0.0F : Math.min(0.1F, (float)(now - lastTime) / 1.0E9F);
        lastTime = now;
        float f1 = canShowPrompt(client) ? 1.0F : 0.0F;
        if (f1 != 0.0F || floatValue != 0.0F) {
            floatValue = floatValue + (f1 - floatValue) * (1.0F - (float)Math.exp((double)(-f * 16.0F)));
            if (floatValue < 0.01F) {
                floatValue = 0.0F;
            } else if (client.player != null && client.world != null) {
                float partialTick = hud.partialTick;
                Vec3d vec = CarController.renderPosition(partialTick);
                Vec3d cameraPos = client.gameRenderer.getCamera().getCameraPos();
                double d0 = Math.toRadians((double)CarController.yaw(partialTick));
                Vec3d vec2 = cameraPos.subtract(vec);
                float f3 = Math.cos(d0) * vec2.x + Math.sin(d0) * vec2.z < 0.0 ? -1.0F : 1.0F;
                NamesHelper.Spec spec = CarController.spec();
                float y = spec.height() * (spec.x5() ? 0.55F : 0.62F);
                float f5 = spec.bike() ? 0.36F : spec.halfWidth() * (spec.x5() ? 0.88F : 0.94F);
                Vec3d pos = CarRenderer.worldPoint(f3 * f5, y, spec.bike() ? 0.0F : spec.seat().z, partialTick);
                if (hasLineOfSight(client, cameraPos, pos) && hasLineOfSight(client, cameraPos, vec.add(0.0, 0.7, 0.0))) {
                    Vec3d vec3 = MathUtil.worldSpaceToScreenSpace(pos);
                    if (vec3.z > 0.0 && vec3.z < 1.0 && Double.isFinite(vec3.x) && Double.isFinite(vec3.y)) {
                        double distance = client.player.getEntityPos().distanceTo(vec);
                        float getAlpha = floatValue * (float)MathHelper.clamp((7.0 - distance) / 1.2, 0.0, 1.0);
                        if (!(getAlpha <= 0.01F)) {
                            boolean canEnter = CarController.canEnter();
                            floatValue2 = floatValue2 + ((float)(canEnter ? 1 : 0) - floatValue2) * (1.0F - (float)Math.exp((double)(-f * 14.0F)));
                            String boardKeyName = CarController.boardKeyName();
                            String text = canEnter ? "Board" : "Come closer";
                            float width = Math.max(15.0F, PieceStyle.measureText(hud, boardKeyName, 12.0F, true) + 7.0F);
                            float w = 4.0F + width + 6.0F + PieceStyle.measureText(hud, text, 12.0F, false) + 8.0F;
                            float f9 = 2.0F / (float)client.getWindow().getScaleFactor();
                            float f10 = (float)vec3.x * f9;
                            float f11 = (float)vec3.y * f9;
                            DrawContext penalizedPathLength = hud.penalizedPathLength;
                            if (!(f10 < 0.0F) && !(f11 < 0.0F) && !(f10 > (float)penalizedPathLength.getScaledWindowWidth()) && !(f11 > (float)penalizedPathLength.getScaledWindowHeight())) {
                                float clamped = Math.clamp(f10 - w / 2.0F, 3.0F, Math.max(3.0F, (float)penalizedPathLength.getScaledWindowWidth() - w - 3.0F));
                                float clamped2 = Math.clamp(
                                    f11 - 19.0F - 7.0F + (1.0F - getAlpha) * 4.0F, 3.0F, Math.max(3.0F, (float)penalizedPathLength.getScaledWindowHeight() - 19.0F - 3.0F)
                                );
                                float getAlpha2 = hud.getAlpha;

                                try {
                                    hud.getAlpha = getAlpha;
                                    PieceStyle.Cell cell = new PieceStyle.Cell();
                                    cell.x = clamped;
                                    cell.y = clamped2;
                                    cell.w = w;
                                    cell.h = 19.0F;
                                    cell.fill = -16777216;
                                    PieceStyle.el(penalizedPathLength, hud, cell);
                                    int accent = hud.accent();
                                    int color = accent & 16777215 | (int)(36.0F + 42.0F * floatValue2) << 24;
                                    hud.fill(clamped + 3.0F, clamped2 + 3.0F, width, 13.0F, 4.0F, color);
                                    PieceStyle.txt(penalizedPathLength, hud, boardKeyName, clamped + 3.0F + width / 2.0F, clamped2 + 9.5F, 12.0F, canEnter ? accent : -7631975, true, 2);
                                    PieceStyle.txt(penalizedPathLength, hud, text, clamped + width + 10.0F, clamped2 + 9.5F, 12.0F, -1250062, false, 0);
                                    hud.fill(f10 - 4.0F, f11 - 4.0F, 8.0F, 8.0F, 4.0F, color);
                                    hud.fill(f10 - 1.6F, f11 - 1.6F, 3.2F, 3.2F, 2.0F, accent);
                                } finally {
                                    hud.getAlpha = getAlpha2;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean hasLineOfSight(MinecraftClient client, Vec3d cameraPos, Vec3d pos) {
        return client.world.raycast(new RaycastContext(cameraPos, pos, ShapeType.VISUAL, FluidHandling.NONE, ShapeContext.absent())).getType()
            == Type.MISS;
    }

    private static boolean canShowPrompt(MinecraftClient client) {
        RealisticCars realisticCars = RealisticCars.get();
        return realisticCars != null
            && realisticCars.isEnabled()
            && realisticCars.hud()
            && CarController.available(client)
            && CarController.visible()
            && !CarController.mounted()
            && CarController.boarding(CarRenderer.partialTick()) <= 0.05F
            && realisticCars.boardKey() != -1
            && !client.options.hudHidden
            && client.currentScreen == null
            && client.getOverlay() == null;
    }
}
