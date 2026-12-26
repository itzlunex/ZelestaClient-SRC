package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.world.LightType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import zelesta.topka.features.module.impl.render.cars.CarBodyPose;
import zelesta.topka.features.module.impl.render.cars.CarController;
import zelesta.topka.features.module.impl.render.cars.CarSurfacePipeline;
import zelesta.topka.features.module.impl.render.cars.NamesHelper;

@Environment(EnvType.CLIENT)
public final class Unnamed_Daj {
    private static final float[] FLOAT_VALUES = new float[]{1.0F, 0.8F, 0.6F};
    private static final int INT_VALUE = 360;
    private static final float[][] FLOAT_VALUES_2 = new float[3][1080];
    private static final float[][] FLOAT_VALUES_3 = new float[3][720];
    private static final int[] INT_VALUES = new int[3];
    private static float floatValue = 64.0F;

    private Unnamed_Daj() {
    }

    public static void render(WorldRenderContext worldRenderContext, NamesHelper.Spec spec, CarBodyPose carBodyPose, float partialTick, Matrix4f body) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.world != null && !client.player.isInvisible()) {
            float clamped = Math.clamp((CarController.boarding(partialTick) - 0.66F) / 0.34F, 0.0F, 1.0F);
            if (!(clamped <= 0.0F)) {
                clamped = clamped * clamped * (3.0F - 2.0F * clamped);
                SkinTextures skin = client.player.getSkin();
                AbstractTexture texture = client.getTextureManager().getTexture(skin.body().texturePath());
                GpuTextureView glTextureView = texture == null ? null : texture.getGlTextureView();
                if (glTextureView != null && !glTextureView.isClosed()) {
                    boolean flag = glTextureView.getHeight(0) * 2 == glTextureView.getWidth(0);
                    floatValue = flag ? 32.0F : 64.0F;
                    boolean flag1 = skin.model() == PlayerSkinType.SLIM;
                    Arrays.fill(INT_VALUES, 0);
                    addArm(client, spec, carBodyPose, 1, clamped, flag, flag1);
                    addArm(client, spec, carBodyPose, -1, clamped, flag, flag1);
                    float f1 = lightLevel(client, partialTick);
                    GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);

                    for (int i = 0; i < 3; i++) {
                        if (INT_VALUES[i] != 0) {
                            CarSurfacePipeline.drawTriangles(
                                worldRenderContext,
                                glTextureView,
                                gpuSampler,
                                body,
                                Arrays.copyOf(FLOAT_VALUES_2[i], INT_VALUES[i] * 3),
                                Arrays.copyOf(FLOAT_VALUES_3[i], INT_VALUES[i] * 2),
                                f1 * FLOAT_VALUES[i]
                            );
                        }
                    }
                }
            }
        }
    }

    private static void addCylinder(Vector3f vector3f, Vector3f vector3f2, float var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        Vector3f vector3f3 = new Vector3f(vector3f2).sub(vector3f).normalize();
        Vector3f vector3f4 = new Vector3f(vector3f3).cross(0.0F, 1.0F, 0.0F);
        if (vector3f4.lengthSquared() < 1.0E-6F) {
            vector3f4.set(1.0F, 0.0F, 0.0F);
        }

        vector3f4.normalize();
        Vector3f vector3f5 = new Vector3f(vector3f4).cross(vector3f3).normalize();
        Vector3f vector3f6 = offsetPoint(vector3f, vector3f4, vector3f5, -var2, var2);
        Vector3f vector3f7 = offsetPoint(vector3f, vector3f4, vector3f5, var2, var2);
        Vector3f vector3f8 = offsetPoint(vector3f, vector3f4, vector3f5, var2, -var2);
        Vector3f vector3f9 = offsetPoint(vector3f, vector3f4, vector3f5, -var2, -var2);
        Vector3f vector3f10 = offsetPoint(vector3f2, vector3f4, vector3f5, -var2, var2);
        Vector3f vector3f11 = offsetPoint(vector3f2, vector3f4, vector3f5, var2, var2);
        Vector3f vector3f12 = offsetPoint(vector3f2, vector3f4, vector3f5, var2, -var2);
        Vector3f vector3f13 = offsetPoint(vector3f2, vector3f4, vector3f5, -var2, -var2);
        float f = (float)(var4 + 4 + var6);
        float f1 = (float)(var4 + 4 + var7);
        float f2 = (float)var3;
        float f3 = (float)(var3 + 4);
        float f4 = (float)(var3 + 4 + var5);
        float f5 = (float)(var3 + 8 + var5);
        addQuad(0, vector3f6, vector3f7, vector3f11, vector3f10, f5, f, f5 + (float)var5, f1);
        addQuad(2, vector3f9, vector3f8, vector3f12, vector3f13, f3, f, f3 + (float)var5, f1);
        addQuad(1, vector3f7, vector3f8, vector3f12, vector3f11, var8 > 0 ? f4 : f2, f, (var8 > 0 ? f4 : f2) + 4.0F, f1);
        addQuad(1, vector3f6, vector3f9, vector3f13, vector3f10, var8 > 0 ? f2 : f4, f, (var8 > 0 ? f2 : f4) + 4.0F, f1);
        addQuad(1, vector3f6, vector3f7, vector3f8, vector3f9, (float)(var3 + 4), (float)var4, (float)(var3 + 4 + var5), (float)(var4 + 4));
        addQuad(1, vector3f10, vector3f11, vector3f12, vector3f13, (float)(var3 + 4 + var5), (float)var4, (float)(var3 + 4 + 2 * var5), (float)(var4 + 4));
    }

    private static float lightLevel(MinecraftClient client, float partialTick) {
        BlockPos pos = BlockPos.ofFloored(CarController.renderPosition(partialTick).add(0.0, 1.0, 0.0));
        float f = (float)client.world.getLightLevel(LightType.SKY, pos) / 15.0F;
        float f1 = (float)client.world.getLightLevel(LightType.BLOCK, pos) / 15.0F;
        float f2 = (Float)client.gameRenderer.getCamera().getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SUN_ANGLE_VISUAL, partialTick) * (float) (Math.PI / 180.0);
        float clamped = client.world.getDimension().hasSkyLight() ? Math.clamp(MathHelper.cos((double)f2) * 3.0F + 0.25F, 0.0F, 1.0F) : 0.0F;
        return Math.clamp(0.3F + f * (0.13F + 0.58F * clamped) + f1 * 0.65F, 0.3F, 1.0F);
    }

    private static void addArm(MinecraftClient client, NamesHelper.Spec spec, CarBodyPose carBodyPose, int var3, float var4, boolean var5, boolean var6) {
        Vector3f vector3f = spec.kind() == NamesHelper.CarKind.CAR ? steeringGripPoint(spec, carBodyPose, var3) : handlebarGripPoint(spec, carBodyPose, var3);
        if (vector3f != null) {
            boolean flag = spec.kind() == NamesHelper.CarKind.CAR;
            Vector3f vector3f2 = spec.eye();
            Vector3f vector3f3 = new Vector3f(
                vector3f2.x + (float)var3 * (flag ? 0.2F : 0.24F), vector3f2.y - (flag ? 0.36F : 0.3F), vector3f2.z + (flag ? -0.02F : 0.02F)
            );
            Vector3f vector3f4 = new Vector3f(vector3f3).lerp(vector3f, var4);
            Vector3f vector3f5 = new Vector3f(vector3f3).lerp(vector3f4, 0.5F).add((float)var3 * 0.05F, flag ? -0.13F : -0.1F, 0.0F);
            Vector3f vector3f6 = new Vector3f(vector3f4).sub(vector3f5).normalize();
            Vector3f vector3f7 = new Vector3f(vector3f4).sub(new Vector3f(vector3f6).mul(0.055F));
            Vector3f vector3f8 = new Vector3f(vector3f4).add(new Vector3f(vector3f6).mul(0.03F));
            int i = var6 ? 3 : 4;
            int j = var3 > 0 && !var5 ? 32 : 40;
            int k = var3 > 0 && !var5 ? 48 : 16;
            float f = 0.03F;
            addCylinder(vector3f3, vector3f5, f * 1.15F, j, k, i, 0, 5, var3);
            addCylinder(vector3f5, vector3f7, f, j, k, i, 5, 10, var3);
            addCylinder(vector3f7, vector3f8, f * 1.3F, j, k, i, 10, 12, var3);
            if (!var5 && client.player.isModelPartVisible(var3 > 0 ? PlayerModelPart.LEFT_SLEEVE : PlayerModelPart.RIGHT_SLEEVE)) {
                int l = var3 > 0 ? 48 : 40;
                int i1 = var3 > 0 ? 48 : 32;
                addCylinder(vector3f3, vector3f5, f * 1.15F + 0.004F, l, i1, i, 0, 5, var3);
                addCylinder(vector3f5, vector3f7, f + 0.004F, l, i1, i, 5, 10, var3);
            }
        }
    }

    private static Vector3f steeringGripPoint(NamesHelper.Spec spec, CarBodyPose carBodyPose, int var2) {
        NamesHelper.Crank crank = spec.steer();
        if (crank == null) {
            return null;
        } else {
            Vector3f vector3f = new Vector3f(crank.axis()).normalize();
            Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).sub(new Vector3f(vector3f).mul(vector3f.y)).normalize();
            Vector3f vector3f3 = new Vector3f(vector3f).cross(vector3f2);
            float f = (float)var2 * 1.42F + Math.clamp(carBodyPose.steer * crank.ratio(), -0.9F, 0.9F);
            float f1 = MathHelper.cos((double)f) * spec.rimRadius();
            float f2 = MathHelper.sin((double)f) * spec.rimRadius();
            return new Vector3f(crank.pivot())
                .add(vector3f2.x * f1 + vector3f3.x * f2, vector3f2.y * f1 + vector3f3.y * f2, vector3f2.z * f1 + vector3f3.z * f2);
        }
    }

    private static Vector3f handlebarGripPoint(NamesHelper.Spec spec, CarBodyPose carBodyPose, int var2) {
        Vector3f vector3f = var2 > 0 ? spec.gripLeft() : spec.gripRight();
        if (vector3f == null) {
            return null;
        } else {
            NamesHelper.Crank crank = spec.steer();
            if (crank == null) {
                return new Vector3f(vector3f);
            } else {
                float f = (spec.bike() ? carBodyPose.wheelAngle : carBodyPose.steer) * crank.ratio();
                Vector3f vector3f2 = crank.pivot();
                Vector3f vector3f3 = crank.axis();
                return new Matrix4f()
                    .translate(vector3f2)
                    .rotate(f, vector3f3.x, vector3f3.y, vector3f3.z)
                    .translate(-vector3f2.x, -vector3f2.y, -vector3f2.z)
                    .transformPosition(new Vector3f(vector3f));
            }
        }
    }

    private static Vector3f offsetPoint(Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, float var3, float var4) {
        return new Vector3f(vector3f.x + vector3f2.x * var3 + vector3f3.x * var4, vector3f.y + vector3f2.y * var3 + vector3f3.y * var4, vector3f.z + vector3f2.z * var3 + vector3f3.z * var4);
    }

    private static void addQuad(int var0, Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, Vector3f vector3f4, float var5, float var6, float var7, float var8) {
        addVertex(var0, vector3f, var5, var6);
        addVertex(var0, vector3f2, var7, var6);
        addVertex(var0, vector3f3, var7, var8);
        addVertex(var0, vector3f, var5, var6);
        addVertex(var0, vector3f3, var7, var8);
        addVertex(var0, vector3f4, var5, var8);
    }

    private static void addVertex(int var0, Vector3f vector3f, float var2, float var3) {
        int i = INT_VALUES[var0];
        if (i < 360) {
            FLOAT_VALUES_2[var0][i * 3] = vector3f.x;
            FLOAT_VALUES_2[var0][i * 3 + 1] = vector3f.y;
            FLOAT_VALUES_2[var0][i * 3 + 2] = vector3f.z;
            FLOAT_VALUES_3[var0][i * 2] = var2 / 64.0F;
            FLOAT_VALUES_3[var0][i * 2 + 1] = var3 / floatValue;
            INT_VALUES[var0] = i + 1;
        }
    }
}
