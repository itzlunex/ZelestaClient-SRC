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

    public static void render(WorldRenderContext var0, NamesHelper.Spec var1, CarBodyPose var2, float var3, Matrix4f var4) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player != null && minecraftclient.world != null && !minecraftclient.player.isInvisible()) {
            float f = Math.clamp((CarController.boarding(var3) - 0.66F) / 0.34F, 0.0F, 1.0F);
            if (!(f <= 0.0F)) {
                f = f * f * (3.0F - 2.0F * f);
                SkinTextures skintextures = minecraftclient.player.getSkin();
                AbstractTexture abstracttexture = minecraftclient.getTextureManager().getTexture(skintextures.body().texturePath());
                GpuTextureView gputextureview = abstracttexture == null ? null : abstracttexture.getGlTextureView();
                if (gputextureview != null && !gputextureview.isClosed()) {
                    boolean flag = gputextureview.getHeight(0) * 2 == gputextureview.getWidth(0);
                    floatValue = flag ? 32.0F : 64.0F;
                    boolean flag1 = skintextures.model() == PlayerSkinType.SLIM;
                    Arrays.fill(INT_VALUES, 0);
                    priv_aakr(minecraftclient, var1, var2, 1, f, flag, flag1);
                    priv_aakr(minecraftclient, var1, var2, -1, f, flag, flag1);
                    float f1 = priv_hks(minecraftclient, var3);
                    GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);

                    for (int i = 0; i < 3; i++) {
                        if (INT_VALUES[i] != 0) {
                            CarSurfacePipeline.drawTriangles(
                                var0,
                                gputextureview,
                                gpusampler,
                                var4,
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

    private static void priv_bks(Vector3f var0, Vector3f var1, float var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        Vector3f vector3f = new Vector3f(var1).sub(var0).normalize();
        Vector3f vector3f1 = new Vector3f(vector3f).cross(0.0F, 1.0F, 0.0F);
        if (vector3f1.lengthSquared() < 1.0E-6F) {
            vector3f1.set(1.0F, 0.0F, 0.0F);
        }

        vector3f1.normalize();
        Vector3f vector3f2 = new Vector3f(vector3f1).cross(vector3f).normalize();
        Vector3f vector3f3 = priv_tks(var0, vector3f1, vector3f2, -var2, var2);
        Vector3f vector3f4 = priv_tks(var0, vector3f1, vector3f2, var2, var2);
        Vector3f vector3f5 = priv_tks(var0, vector3f1, vector3f2, var2, -var2);
        Vector3f vector3f6 = priv_tks(var0, vector3f1, vector3f2, -var2, -var2);
        Vector3f vector3f7 = priv_tks(var1, vector3f1, vector3f2, -var2, var2);
        Vector3f vector3f8 = priv_tks(var1, vector3f1, vector3f2, var2, var2);
        Vector3f vector3f9 = priv_tks(var1, vector3f1, vector3f2, var2, -var2);
        Vector3f vector3f10 = priv_tks(var1, vector3f1, vector3f2, -var2, -var2);
        float f = (float)(var4 + 4 + var6);
        float f1 = (float)(var4 + 4 + var7);
        float f2 = (float)var3;
        float f3 = (float)(var3 + 4);
        float f4 = (float)(var3 + 4 + var5);
        float f5 = (float)(var3 + 8 + var5);
        priv_cks(0, vector3f3, vector3f4, vector3f8, vector3f7, f5, f, f5 + (float)var5, f1);
        priv_cks(2, vector3f6, vector3f5, vector3f9, vector3f10, f3, f, f3 + (float)var5, f1);
        priv_cks(1, vector3f4, vector3f5, vector3f9, vector3f8, var8 > 0 ? f4 : f2, f, (var8 > 0 ? f4 : f2) + 4.0F, f1);
        priv_cks(1, vector3f3, vector3f6, vector3f10, vector3f7, var8 > 0 ? f2 : f4, f, (var8 > 0 ? f2 : f4) + 4.0F, f1);
        priv_cks(1, vector3f3, vector3f4, vector3f5, vector3f6, (float)(var3 + 4), (float)var4, (float)(var3 + 4 + var5), (float)(var4 + 4));
        priv_cks(1, vector3f7, vector3f8, vector3f9, vector3f10, (float)(var3 + 4 + var5), (float)var4, (float)(var3 + 4 + 2 * var5), (float)(var4 + 4));
    }

    private static float priv_hks(MinecraftClient var0, float var1) {
        BlockPos blockpos = BlockPos.ofFloored(CarController.renderPosition(var1).add(0.0, 1.0, 0.0));
        float f = (float)var0.world.getLightLevel(LightType.SKY, blockpos) / 15.0F;
        float f1 = (float)var0.world.getLightLevel(LightType.BLOCK, blockpos) / 15.0F;
        float f2 = (Float)var0.gameRenderer.getCamera().getEnvironmentAttributeInterpolator().get(EnvironmentAttributes.SUN_ANGLE_VISUAL, var1) * (float) (Math.PI / 180.0);
        float f3 = var0.world.getDimension().hasSkyLight() ? Math.clamp(MathHelper.cos((double)f2) * 3.0F + 0.25F, 0.0F, 1.0F) : 0.0F;
        return Math.clamp(0.3F + f * (0.13F + 0.58F * f3) + f1 * 0.65F, 0.3F, 1.0F);
    }

    private static void priv_aakr(MinecraftClient var0, NamesHelper.Spec var1, CarBodyPose var2, int var3, float var4, boolean var5, boolean var6) {
        Vector3f vector3f = var1.kind() == NamesHelper.CarKind.CAR ? priv_bbkr(var1, var2, var3) : priv_aks(var1, var2, var3);
        if (vector3f != null) {
            boolean flag = var1.kind() == NamesHelper.CarKind.CAR;
            Vector3f vector3f1 = var1.eye();
            Vector3f vector3f2 = new Vector3f(
                vector3f1.x + (float)var3 * (flag ? 0.2F : 0.24F), vector3f1.y - (flag ? 0.36F : 0.3F), vector3f1.z + (flag ? -0.02F : 0.02F)
            );
            Vector3f vector3f3 = new Vector3f(vector3f2).lerp(vector3f, var4);
            Vector3f vector3f4 = new Vector3f(vector3f2).lerp(vector3f3, 0.5F).add((float)var3 * 0.05F, flag ? -0.13F : -0.1F, 0.0F);
            Vector3f vector3f5 = new Vector3f(vector3f3).sub(vector3f4).normalize();
            Vector3f vector3f6 = new Vector3f(vector3f3).sub(new Vector3f(vector3f5).mul(0.055F));
            Vector3f vector3f7 = new Vector3f(vector3f3).add(new Vector3f(vector3f5).mul(0.03F));
            int i = var6 ? 3 : 4;
            int j = var3 > 0 && !var5 ? 32 : 40;
            int k = var3 > 0 && !var5 ? 48 : 16;
            float f = 0.03F;
            priv_bks(vector3f2, vector3f4, f * 1.15F, j, k, i, 0, 5, var3);
            priv_bks(vector3f4, vector3f6, f, j, k, i, 5, 10, var3);
            priv_bks(vector3f6, vector3f7, f * 1.3F, j, k, i, 10, 12, var3);
            if (!var5 && var0.player.isModelPartVisible(var3 > 0 ? PlayerModelPart.LEFT_SLEEVE : PlayerModelPart.RIGHT_SLEEVE)) {
                int l = var3 > 0 ? 48 : 40;
                int i1 = var3 > 0 ? 48 : 32;
                priv_bks(vector3f2, vector3f4, f * 1.15F + 0.004F, l, i1, i, 0, 5, var3);
                priv_bks(vector3f4, vector3f6, f + 0.004F, l, i1, i, 5, 10, var3);
            }
        }
    }

    private static Vector3f priv_bbkr(NamesHelper.Spec var0, CarBodyPose var1, int var2) {
        NamesHelper.Crank nameshelper$crank = var0.steer();
        if (nameshelper$crank == null) {
            return null;
        } else {
            Vector3f vector3f = new Vector3f(nameshelper$crank.axis()).normalize();
            Vector3f vector3f1 = new Vector3f(0.0F, 1.0F, 0.0F).sub(new Vector3f(vector3f).mul(vector3f.y)).normalize();
            Vector3f vector3f2 = new Vector3f(vector3f).cross(vector3f1);
            float f = (float)var2 * 1.42F + Math.clamp(var1.steer * nameshelper$crank.ratio(), -0.9F, 0.9F);
            float f1 = MathHelper.cos((double)f) * var0.rimRadius();
            float f2 = MathHelper.sin((double)f) * var0.rimRadius();
            return new Vector3f(nameshelper$crank.pivot())
                .add(vector3f1.x * f1 + vector3f2.x * f2, vector3f1.y * f1 + vector3f2.y * f2, vector3f1.z * f1 + vector3f2.z * f2);
        }
    }

    private static Vector3f priv_aks(NamesHelper.Spec var0, CarBodyPose var1, int var2) {
        Vector3f vector3f = var2 > 0 ? var0.gripLeft() : var0.gripRight();
        if (vector3f == null) {
            return null;
        } else {
            NamesHelper.Crank nameshelper$crank = var0.steer();
            if (nameshelper$crank == null) {
                return new Vector3f(vector3f);
            } else {
                float f = (var0.bike() ? var1.wheelAngle : var1.steer) * nameshelper$crank.ratio();
                Vector3f vector3f1 = nameshelper$crank.pivot();
                Vector3f vector3f2 = nameshelper$crank.axis();
                return new Matrix4f()
                    .translate(vector3f1)
                    .rotate(f, vector3f2.x, vector3f2.y, vector3f2.z)
                    .translate(-vector3f1.x, -vector3f1.y, -vector3f1.z)
                    .transformPosition(new Vector3f(vector3f));
            }
        }
    }

    private static Vector3f priv_tks(Vector3f var0, Vector3f var1, Vector3f var2, float var3, float var4) {
        return new Vector3f(var0.x + var1.x * var3 + var2.x * var4, var0.y + var1.y * var3 + var2.y * var4, var0.z + var1.z * var3 + var2.z * var4);
    }

    private static void priv_cks(int var0, Vector3f var1, Vector3f var2, Vector3f var3, Vector3f var4, float var5, float var6, float var7, float var8) {
        priv_jks(var0, var1, var5, var6);
        priv_jks(var0, var2, var7, var6);
        priv_jks(var0, var3, var7, var8);
        priv_jks(var0, var1, var5, var6);
        priv_jks(var0, var3, var7, var8);
        priv_jks(var0, var4, var5, var8);
    }

    private static void priv_jks(int var0, Vector3f var1, float var2, float var3) {
        int i = INT_VALUES[var0];
        if (i < 360) {
            FLOAT_VALUES_2[var0][i * 3] = var1.x;
            FLOAT_VALUES_2[var0][i * 3 + 1] = var1.y;
            FLOAT_VALUES_2[var0][i * 3 + 2] = var1.z;
            FLOAT_VALUES_3[var0][i * 2] = var2 / 64.0F;
            FLOAT_VALUES_3[var0][i * 2 + 1] = var3 / floatValue;
            INT_VALUES[var0] = i + 1;
        }
    }
}
