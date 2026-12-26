package zelesta.topka.features.cosmetic.watch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.util.Util;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.math.MatrixStack.Entry;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import zelesta.topka.features.cosmetic.CosmeticResources;
import zelesta.topka.features.cosmetic.SkinCosmetic;
import zelesta.topka.features.cosmetic.geo.GeoBone;
import zelesta.topka.features.cosmetic.geo.GeoModel;
import zelesta.topka.features.cosmetic.geo.GeoParser;
import zelesta.topka.features.cosmetic.geo.GeoRenderer;
import zelesta.topka.other.theme.GlassTheme;

@Environment(EnvType.CLIENT)
public final class OmnitrixRenderer {
    public static final OmnitrixRenderer INSTANCE = new OmnitrixRenderer();
    private static final Identifier IDENTIFIER = CosmeticResources.id("textures/cosmetic/watch/omnitrix.png");
    private static final Identifier IDENTIFIER_2 = CosmeticResources.id("textures/cosmetic/watch/omnitrix_glow.png");
    private static final Identifier IDENTIFIER_3 = CosmeticResources.id("textures/cosmetic/fx/white.png");
    private static final Identifier IDENTIFIER_4 = CosmeticResources.id("textures/cosmetic/fx/ring.png");
    private static final String TEXT = "cosmetic/watch/omnitrix.geo.json";
    private static final String DIAL = "dial";
    private static final int INT_VALUE = 15728880;
    private static final float FLOAT_VALUE = 0.0625F;
    private static final float FLOAT_VALUE_2 = (float) (Math.PI / 180.0);
    private static final float FLOAT_VALUE_3 = -0.45F;
    private static final float FLOAT_VALUE_4 = 180.0F;
    private static final float FLOAT_VALUE_5 = -0.375F;
    private static final float FLOAT_VALUE_6 = -0.625F;
    private static final float[] FLOAT_VALUES = new float[]{-0.46F, -1.05F, -0.92F};
    private static final float[] FLOAT_VALUES_2 = new float[]{-0.33F, -0.3F, -1.05F};
    private static final float[] FLOAT_VALUES_3 = new float[]{-0.2F, -0.96F, 0.2F};
    private static final float[] FLOAT_VALUES_4 = new float[]{-0.44F, -0.8F, 0.41F};
    private static final float[] FLOAT_VALUES_5 = new float[]{0.62F, 0.1F, 0.78F};
    private static final float[] FLOAT_VALUES_6 = new float[]{0.34F, 0.52F, 0.78F};
    private static final float FLOAT_VALUE_7 = 90.0F;
    private static final float FLOAT_VALUE_8 = 0.5F;
    private static final float FLOAT_VALUE_9 = 0.5F;
    private static final float FLOAT_VALUE_10 = 1.25F;
    private static final float FLOAT_VALUE_11 = 0.05F;
    private static final float FLOAT_VALUE_12 = 0.03F;
    private static final float FLOAT_VALUE_13 = 0.05F;
    private static final float FLOAT_VALUE_14 = 1.15F;
    private static final float FLOAT_VALUE_15 = 0.85F;
    private static final float FLOAT_VALUE_16 = 2.4F;
    private static final float FLOAT_VALUE_17 = 0.72F;
    private static final float FLOAT_VALUE_18 = 2.6F;
    private static final float FLOAT_VALUE_19 = 0.55F;
    private static final float FLOAT_VALUE_20 = 0.17F;
    private static final float FLOAT_VALUE_21 = 0.145F;
    private static final float FLOAT_VALUE_22 = 0.78F;
    private static final float FLOAT_VALUE_23 = 0.045F;
    private static final long LONG_VALUE = 7999L;
    private static final float FLOAT_VALUE_24 = 0.1F;
    private static final float FLOAT_VALUE_25 = 150.0F;
    private static final float FLOAT_VALUE_26 = 0.012F;
    private static final float FLOAT_VALUE_27 = 0.055F;
    private static final float FLOAT_VALUE_28 = 0.2F;
    private static final float FLOAT_VALUE_29 = 0.45F;
    private static final float FLOAT_VALUE_30 = 0.38F;
    private static final float FLOAT_VALUE_31 = 1.35F;
    private static final float FLOAT_VALUE_32 = 0.115F;
    private static final float FLOAT_VALUE_33 = 0.14F;
    private static final float FLOAT_VALUE_34 = 22.0F;
    private static final float FLOAT_VALUE_35 = 0.09F;
    private static final float FLOAT_VALUE_36 = 0.9F;
    private static final float FLOAT_VALUE_37 = 0.65F;
    private static final float FLOAT_VALUE_38 = 1.15F;
    private static final float FLOAT_VALUE_39 = 0.14F;
    private final GeoRenderer geoRenderer = new GeoRenderer();
    private final OmnitrixRenderer.Inner_nt innerNt = new OmnitrixRenderer.Inner_nt();
    private final OmnitrixRenderer.Inner_nt innerNt2 = new OmnitrixRenderer.Inner_nt();
    private final OmnitrixRenderer.Inner_nt innerNt3 = new OmnitrixRenderer.Inner_nt();
    private final OmnitrixRenderer.Inner_nt innerNt4 = new OmnitrixRenderer.Inner_nt();
    private final OmnitrixRenderer.Inner_nt innerNt5 = new OmnitrixRenderer.Inner_nt();
    private final Matrix4f matrix4f = new Matrix4f();
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Vector3f vector3f3 = new Vector3f();
    private final Vector3f vector3f4 = new Vector3f();
    private final Vector3f vector3f5 = new Vector3f();
    private final Vector3f vector3f6 = new Vector3f();
    private final Vector3f vector3f7 = new Vector3f();
    private final Vector3f vector3f8 = new Vector3f();
    private final float[] floatValues = new float[12];
    private final float[] floatValues2 = new float[12];
    private final float[] floatValues3 = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
    private final float[] floatValues4 = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
    private GeoModel geoModel;
    private GeoBone geoBone;
    private boolean flag;

    private OmnitrixRenderer() {
    }

    private static void priv_wce(
        Entry var0,
        VertexConsumer var1,
        OmnitrixRenderer.Inner_nt var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16,
        float var17
    ) {
        priv_mce(var0, var1, var2, var3, var4, var5, 0.5F, 0.5F, var15, var16, var17);
        priv_mce(var0, var1, var2, var6, var7, var8, 0.5F, 0.5F, var15, var16, var17);
        priv_mce(var0, var1, var2, var9, var10, var11, 0.5F, 0.5F, var15, var16, var17);
        priv_mce(var0, var1, var2, var12, var13, var14, 0.5F, 0.5F, var15, var16, var17);
    }

    private void priv_sce() {
        this.vector3f4.set(0.0F, 0.15F, 0.40625F);
        this.matrix4f.transformPosition(this.vector3f4);
        this.vector3f4.y += 0.17F;
        this.vector3f4.add(this.vector3f5);
        this.vector3f6.set(0.0F, 0.15F, 0.26875F);
        this.matrix4f.transformPosition(this.vector3f6);
        this.vector3f6.add(this.vector3f5);
    }

    private void priv_rce(float var1, float var2) {
        if (this.geoBone != null) {
            this.geoBone.rotX = -var1 * (float) (Math.PI / 180.0);
            this.geoBone.offsetX = var2 * -0.45F;
        }
    }

    private void priv_hce(float var1) {
        this.vector3f
            .set(
                priv_bbce(FLOAT_VALUES_3[0], FLOAT_VALUES_4[0], var1),
                priv_bbce(FLOAT_VALUES_3[1], FLOAT_VALUES_4[1], var1),
                priv_bbce(FLOAT_VALUES_3[2], FLOAT_VALUES_4[2], var1)
            )
            .normalize();
        this.vector3f2
            .set(
                priv_bbce(FLOAT_VALUES_5[0], FLOAT_VALUES_6[0], var1),
                priv_bbce(FLOAT_VALUES_5[1], FLOAT_VALUES_6[1], var1),
                priv_bbce(FLOAT_VALUES_5[2], FLOAT_VALUES_6[2], var1)
            );
        float f = this.vector3f.dot(this.vector3f2);
        this.vector3f2.sub(this.vector3f.x * f, this.vector3f.y * f, this.vector3f.z * f).normalize();
        this.vector3f.cross(this.vector3f2, this.vector3f3);
        this.matrix4f
            .set(
                this.vector3f3.x,
                this.vector3f3.y,
                this.vector3f3.z,
                0.0F,
                this.vector3f.x,
                this.vector3f.y,
                this.vector3f.z,
                0.0F,
                this.vector3f2.x,
                this.vector3f2.y,
                this.vector3f2.z,
                0.0F,
                0.0F,
                0.0F,
                0.0F,
                1.0F
            );
    }

    private void priv_dce(OmnitrixState var1, MatrixStack var2, OrderedRenderCommandQueue var3, int var4, int var5) {
        GeoModel geomodel = this.priv_qce();
        if (geomodel != null) {
            priv_zce(this.floatValues3, var4, 0.5F, 0.5F);
            priv_zce(this.floatValues4, var4, 0.0F, 1.25F);
            float f = var1.dialAngle();
            float f1 = var1.pressProgress();
            float[] afloat = (float[])this.floatValues3.clone();
            float[] afloat1 = (float[])this.floatValues4.clone();
            var2.push();
            var2.translate(0.0F, 0.15F, 0.0F);
            var2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
            var2.translate(0.375F, -0.953125F, 0.0F);
            var3.submitCustom(var2, RenderLayers.entityTranslucent(IDENTIFIER), (var6x, var7x) -> {
                this.priv_rce(f, f1);
                this.geoRenderer.render(geomodel, var6x, var7x, var5, afloat[0], afloat[1], afloat[2], afloat[3]);
            });
            var2.push();
            var2.translate(-0.0625F, 0.0F, 0.0F);
            var3.submitCustom(var2, RenderLayers.entityTranslucentEmissive(IDENTIFIER_2), (var5x, var6x) -> {
                this.priv_rce(f, f1);
                this.geoRenderer.render(geomodel, var5x, var6x, 15728880, afloat1[0], afloat1[1], afloat1[2], afloat1[3]);
            });
            var2.pop();
            var2.pop();
        }
    }

    private static float priv_nce(int var0) {
        return (float)(var0 >> 16 & 0xFF) / 255.0F;
    }

    private static void priv_fce(
        Entry var0, VertexConsumer var1, OmnitrixRenderer.Inner_nt var2, float var3, float var4, float var5, float var6, float var7, float var8
    ) {
        float f = var3 - var6;
        float f1 = var3 + var6;
        float f2 = var4 - var7;
        float f3 = var4 + var7;
        float f4 = var5 - var8;
        float f5 = var5 + var8;
        priv_wce(var0, var1, var2, f, f2, f5, f1, f2, f5, f1, f3, f5, f, f3, f5, 0.0F, 0.0F, 1.0F);
        priv_wce(var0, var1, var2, f1, f2, f4, f, f2, f4, f, f3, f4, f1, f3, f4, 0.0F, 0.0F, -1.0F);
        priv_wce(var0, var1, var2, f1, f2, f5, f1, f2, f4, f1, f3, f4, f1, f3, f5, 1.0F, 0.0F, 0.0F);
        priv_wce(var0, var1, var2, f, f2, f4, f, f2, f5, f, f3, f5, f, f3, f4, -1.0F, 0.0F, 0.0F);
        priv_wce(var0, var1, var2, f, f3, f5, f1, f3, f5, f1, f3, f4, f, f3, f4, 0.0F, 1.0F, 0.0F);
        priv_wce(var0, var1, var2, f, f2, f4, f1, f2, f4, f1, f2, f5, f, f2, f5, 0.0F, -1.0F, 0.0F);
    }

    private static void priv_kce(AbstractClientPlayerEntity var0, MatrixStack var1, OrderedRenderCommandQueue var2, int var3) {
        PlayerEntityRenderer playerentityrenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getPlayerRenderer(var0);
        if (playerentityrenderer != null) {
            var1.push();
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            var1.translate(-0.375F, -0.625F, 0.0F);
            playerentityrenderer.renderLeftArm(var1, var2, var3, var0.getSkin().body().texturePath(), var0.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE));
            var1.pop();
        }
    }

    private void priv_uce(OmnitrixState var1, MatrixStack var2, OrderedRenderCommandQueue var3, int var4, float var5, float var6) {
        float f = var1.swapProgress();
        float f1 = Math.min(0.78F * var5 * f * f * (1.0F - var6), 1.0F);
        if (!(f1 <= 0.0F)) {
            float f2 = (float)(Util.getMeasuringTimeMs() % 7999L) * 0.045F + (1.0F - f) * 150.0F * (float)var1.spinDirection();
            var2.push();
            var2.translate(this.vector3f4.x, this.vector3f4.y, this.vector3f4.z);
            var2.translate(0.0F, (1.0F - f) * 0.1F, var6 * 0.55F);
            var2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f2));
            SkinCosmetic skincosmetic = var1.selectedSkin();
            if (skincosmetic == null) {
                this.priv_vce(var2, var3, var4, f1);
            } else {
                GeoModel geomodel = skincosmetic.model();
                if (geomodel != null) {
                    float f3 = 0.145F * (1.0F + var6 * 2.6F);
                    var2.scale(f3, f3, f3);
                    var3.submitCustom(var2, RenderLayers.entityTranslucentEmissive(skincosmetic.texture), (var3x, var4x) -> {
                        geomodel.resetToBasePose();
                        this.geoRenderer.render(geomodel, var3x, var4x, 15728880, 1.0F, 1.0F, 1.0F, f1);
                    });
                }
            }

            var2.pop();
        }
    }

    private void priv_ice(MatrixStack var1, OrderedRenderCommandQueue var2, int var3, float var4) {
        if (!(var4 <= 0.0F) && !(var4 >= 1.0F)) {
            float f = priv_bbce(0.05F, 1.15F, var4);
            float f1 = 0.85F * (float)Math.pow((double)(1.0F - var4), 2.4F);
            this.innerNt4
                .override(Math.min(priv_nce(var3) * 1.25F, 1.0F), Math.min(priv_yce(var3) * 1.25F, 1.0F), Math.min(priv_aace(var3) * 1.25F, 1.0F), f1, 15728880);
            var1.push();
            var1.translate(this.vector3f6.x, this.vector3f6.y, this.vector3f6.z);
            var2.submitCustom(var1, RenderLayers.entityTranslucentEmissive(IDENTIFIER_4), (var2x, var3x) -> priv_lce(var2x, var3x, this.innerNt4, f, f * 0.72F));
            var1.pop();
        }
    }

    private static void priv_lce(Entry var0, VertexConsumer var1, OmnitrixRenderer.Inner_nt var2, float var3, float var4) {
        priv_mce(var0, var1, var2, -var3, -var4, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F);
        priv_mce(var0, var1, var2, var3, -var4, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F);
        priv_mce(var0, var1, var2, var3, var4, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F);
        priv_mce(var0, var1, var2, -var3, var4, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F);
    }

    private void priv_oce(OmnitrixState var1, MatrixStack var2, OrderedRenderCommandQueue var3, int var4) {
        float f = var1.flashAmount();
        if (!(f <= 0.0F)) {
            this.innerNt5
                .override(
                    MathHelper.lerp(0.65F, priv_nce(var4), 1.0F),
                    MathHelper.lerp(0.65F, priv_yce(var4), 1.0F),
                    MathHelper.lerp(0.65F, priv_aace(var4), 1.0F),
                    f,
                    15728880
                );
            var2.push();
            var2.translate(0.0F, 0.0F, -0.09F);
            var3.submitCustom(
                var2,
                RenderLayers.entityTranslucentEmissive(IDENTIFIER_3),
                (var1x, var2x) -> priv_wce(
                        var1x, var2x, this.innerNt5, -0.9F, -0.9F, 0.0F, 0.9F, -0.9F, 0.0F, 0.9F, 0.9F, 0.0F, -0.9F, 0.9F, 0.0F, 0.0F, 0.0F, 1.0F
                    )
            );
            var2.pop();
        }
    }

    private GeoModel priv_qce() {
        if (this.geoModel == null && !this.flag) {
            try {
                this.geoModel = GeoParser.parse(CosmeticResources.read("cosmetic/watch/omnitrix.geo.json"));
                this.geoBone = this.geoModel.bone("dial");
            } catch (RuntimeException var2) {
                this.flag = true;
                CosmeticResources.LOGGER.warn("Failed to load watch model", var2);
            }
        }

        return this.geoModel;
    }

    private static void priv_pce(Entry var0, VertexConsumer var1, OmnitrixRenderer.Inner_nt var2, float[] var3, float var4, float var5, float var6) {
        priv_wce(
            var0, var1, var2, var3[0], var3[1], var3[2], var3[3], var3[4], var3[5], var3[6], var3[7], var3[8], var3[9], var3[10], var3[11], var4, var5, var6
        );
        priv_wce(
            var0, var1, var2, var3[9], var3[10], var3[11], var3[6], var3[7], var3[8], var3[3], var3[4], var3[5], var3[0], var3[1], var3[2], -var4, -var5, -var6
        );
    }

    private void priv_xce(MatrixStack var1, OrderedRenderCommandQueue var2, int var3, float var4) {
        this.vector3f4.sub(this.vector3f6, this.vector3f7);
        this.vector3f7.cross(this.vector3f6, this.vector3f8);
        if (!(this.vector3f8.lengthSquared() <= 0.0F)) {
            this.vector3f8.normalize();
            float f = Math.min(priv_nce(var3) * 1.35F, 1.0F);
            float f1 = Math.min(priv_yce(var3) * 1.35F, 1.0F);
            float f2 = Math.min(priv_aace(var3) * 1.35F, 1.0F);
            this.innerNt2.override(f, f1, f2, 0.2F * var4, 15728880);
            this.priv_ece(this.floatValues, 0.012F, 0.055F);
            var2.submitCustom(
                var1, RenderLayers.entityTranslucentEmissive(IDENTIFIER_3), (var1x, var2x) -> priv_pce(var1x, var2x, this.innerNt2, this.floatValues, 0.0F, 0.0F, 1.0F)
            );
            this.innerNt3.override(f, f1, f2, 0.38F * var4, 15728880);
            this.priv_ece(this.floatValues2, 0.0053999997F, 0.02475F);
            var2.submitCustom(
                var1, RenderLayers.entityTranslucentEmissive(IDENTIFIER_3), (var1x, var2x) -> priv_pce(var1x, var2x, this.innerNt3, this.floatValues2, 0.0F, 0.0F, 1.0F)
            );
        }
    }

    private static float priv_yce(int var0) {
        return (float)(var0 >> 8 & 0xFF) / 255.0F;
    }

    private static void priv_gce(Entry var0, VertexConsumer var1, OmnitrixRenderer.Inner_nt var2) {
        var2.select(2);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 4; j++) {
                float f = (j & 1) == 0 ? -1.15F : 1.15F;
                float f1 = (j & 2) == 0 ? -1.15F : 1.15F;
                float f2 = i == 0 ? 0.0F : f;
                float f3 = i == 1 ? 0.0F : (i == 0 ? f : f1);
                float f4 = i == 2 ? 0.0F : f1;
                float f5 = i == 0 ? 1.15F : 0.14F;
                float f6 = i == 1 ? 1.15F : 0.14F;
                float f7 = i == 2 ? 1.15F : 0.14F;
                priv_fce(var0, var1, var2, f2 * 0.0625F, f3 * 0.0625F, f4 * 0.0625F, f5 * 0.0625F, f6 * 0.0625F, f7 * 0.0625F);
            }
        }
    }

    private void priv_vce(MatrixStack var1, OrderedRenderCommandQueue var2, int var3, float var4) {
        this.innerNt.configure(var3, var4, 15728880);
        var1.push();
        var1.translate(0.0F, 0.14F, 0.0F);
        var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0F));
        var1.scale(0.115F, 0.115F, 0.115F);
        var2.submitCustom(var1, RenderLayers.entityTranslucentEmissive(IDENTIFIER_3), (var1x, var2x) -> priv_gce(var1x, var2x, this.innerNt));
        var1.pop();
    }

    private static void priv_mce(
        Entry var0,
        VertexConsumer var1,
        OmnitrixRenderer.Inner_nt var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10
    ) {
        var1.vertex(var0, var3, var4, var5)
            .color(var2.red(), var2.green(), var2.blue(), var2.alpha())
            .texture(var6, var7)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(var2.light())
            .normal(var0, var8, var9, var10);
    }

    private static float priv_bbce(float var0, float var1, float var2) {
        return var0 + (var1 - var0) * var2;
    }

    private static void priv_zce(float[] var0, int var1, float var2, float var3) {
        var0[0] = Math.min(var2 + priv_nce(var1) * var3, 1.0F);
        var0[1] = Math.min(var2 + priv_yce(var1) * var3, 1.0F);
        var0[2] = Math.min(var2 + priv_aace(var1) * var3, 1.0F);
    }

    private void priv_ece(float[] var1, float var2, float var3) {
        var1[0] = this.vector3f6.x - this.vector3f8.x * var2;
        var1[1] = this.vector3f6.y - this.vector3f8.y * var2;
        var1[2] = this.vector3f6.z - this.vector3f8.z * var2;
        var1[3] = this.vector3f6.x + this.vector3f8.x * var2;
        var1[4] = this.vector3f6.y + this.vector3f8.y * var2;
        var1[5] = this.vector3f6.z + this.vector3f8.z * var2;
        var1[6] = this.vector3f4.x + this.vector3f8.x * var3;
        var1[7] = this.vector3f4.y + this.vector3f8.y * var3;
        var1[8] = this.vector3f4.z + this.vector3f8.z * var3;
        var1[9] = this.vector3f4.x - this.vector3f8.x * var3;
        var1[10] = this.vector3f4.y - this.vector3f8.y * var3;
        var1[11] = this.vector3f4.z - this.vector3f8.z * var3;
    }

    public boolean render(AbstractClientPlayerEntity var1, MatrixStack var2, OrderedRenderCommandQueue var3, int var4) {
        OmnitrixState omnitrixstate = OmnitrixState.INSTANCE;
        omnitrixstate.advance();
        float f = omnitrixstate.openAmount();
        if (f <= 0.0F) {
            return false;
        } else {
            int i = GlassTheme.getVisualColor();
            this.priv_hce(f);
            float f1 = omnitrixstate.chargeProgress();
            float f2 = omnitrixstate.pressProgress() - f1;
            this.vector3f5
                .set(
                    priv_bbce(FLOAT_VALUES[0], FLOAT_VALUES_2[0], f),
                    priv_bbce(FLOAT_VALUES[1], FLOAT_VALUES_2[1], f) - f2 * 0.03F,
                    priv_bbce(FLOAT_VALUES[2], FLOAT_VALUES_2[2], f) + f2 * 0.05F
                );
            var2.push();
            var2.translate(this.vector3f5.x, this.vector3f5.y, this.vector3f5.z);
            var2.multiplyPositionMatrix(this.matrix4f);
            priv_kce(var1, var2, var3, var4);
            this.priv_dce(omnitrixstate, var2, var3, i, var4);
            var2.pop();
            this.priv_sce();
            this.priv_xce(var2, var3, i, f * (1.0F - f1));
            this.priv_uce(omnitrixstate, var2, var3, i, f, f1);
            this.priv_ice(var2, var3, i, f1);
            this.priv_oce(omnitrixstate, var2, var3, i);
            return true;
        }
    }

    private static float priv_aace(int var0) {
        return (float)(var0 & 0xFF) / 255.0F;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_nt {
        public static final int SHELL = 0;
        public static final int RIM = 1;
        public static final int GLOW = 2;
        private static final float FLOAT_VALUE = 0.055F;
        private static final float FLOAT_VALUE_2 = 0.13F;
        private static final float FLOAT_VALUE_3 = 0.1F;
        private static final float FLOAT_VALUE_4 = 0.62F;
        private static final float FLOAT_VALUE_5 = 0.28F;
        private static final float FLOAT_VALUE_6 = 1.0F;
        private final float[][] floatValues = new float[3][4];
        private final int[] intValues = new int[3];
        private final float[] floatValues2 = new float[4];
        private float[] floatValues3 = this.floatValues[0];
        private int light;

        public int light() {
            return this.light;
        }

        public void override(float var1, float var2, float var3, float var4, int var5) {
            priv_ecb(this.floatValues2, var1, var2, var3, var4);
            this.floatValues3 = this.floatValues2;
            this.light = var5;
        }

        public float red() {
            return this.floatValues3[0];
        }

        public void configure(int var1, float var2, int var3) {
            priv_ecb(
                this.floatValues[0],
                0.055F + OmnitrixRenderer.priv_nce(var1) * 0.13F,
                0.055F + OmnitrixRenderer.priv_yce(var1) * 0.13F,
                0.055F + OmnitrixRenderer.priv_aace(var1) * 0.13F,
                var2
            );
            priv_ecb(
                this.floatValues[1],
                0.1F + OmnitrixRenderer.priv_nce(var1) * 0.62F,
                0.1F + OmnitrixRenderer.priv_yce(var1) * 0.62F,
                0.1F + OmnitrixRenderer.priv_aace(var1) * 0.62F,
                var2
            );
            priv_ecb(
                this.floatValues[2],
                0.28F + OmnitrixRenderer.priv_nce(var1) * 1.0F,
                0.28F + OmnitrixRenderer.priv_yce(var1) * 1.0F,
                0.28F + OmnitrixRenderer.priv_aace(var1) * 1.0F,
                var2
            );
            this.intValues[0] = var3;
            this.intValues[1] = var3;
            this.intValues[2] = 15728880;
            this.floatValues3 = this.floatValues[0];
            this.light = var3;
        }

        public float alpha() {
            return this.floatValues3[3];
        }

        public float green() {
            return this.floatValues3[1];
        }

        public float blue() {
            return this.floatValues3[2];
        }

        public void select(int var1) {
            this.floatValues3 = this.floatValues[var1];
            this.light = this.intValues[var1];
        }

        private static void priv_ecb(float[] var0, float var1, float var2, float var3, float var4) {
            var0[0] = Math.min(var1, 1.0F);
            var0[1] = Math.min(var2, 1.0F);
            var0[2] = Math.min(var3, 1.0F);
            var0[3] = var4;
        }
    }
}
