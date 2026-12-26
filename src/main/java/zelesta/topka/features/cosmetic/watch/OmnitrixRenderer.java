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

    private static void putDoubleSidedQuad(
        Entry entry,
        VertexConsumer consumer,
        OmnitrixRenderer.Inner_nt inner,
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
        putVertex(entry, consumer, inner, var3, var4, var5, 0.5F, 0.5F, var15, var16, var17);
        putVertex(entry, consumer, inner, var6, var7, var8, 0.5F, 0.5F, var15, var16, var17);
        putVertex(entry, consumer, inner, var9, var10, var11, 0.5F, 0.5F, var15, var16, var17);
        putVertex(entry, consumer, inner, var12, var13, var14, 0.5F, 0.5F, var15, var16, var17);
    }

    private void updateBeamOrigin() {
        this.vector3f4.set(0.0F, 0.15F, 0.40625F);
        this.matrix4f.transformPosition(this.vector3f4);
        this.vector3f4.y += 0.17F;
        this.vector3f4.add(this.vector3f5);
        this.vector3f6.set(0.0F, 0.15F, 0.26875F);
        this.matrix4f.transformPosition(this.vector3f6);
        this.vector3f6.add(this.vector3f5);
    }

    private void applyDial(float dialAngle, float pressProgress) {
        if (this.geoBone != null) {
            this.geoBone.rotX = -dialAngle * (float) (Math.PI / 180.0);
            this.geoBone.offsetX = pressProgress * -0.45F;
        }
    }

    private void updateBeamDirection(float openAmount) {
        this.vector3f
            .set(
                lerp(FLOAT_VALUES_3[0], FLOAT_VALUES_4[0], openAmount),
                lerp(FLOAT_VALUES_3[1], FLOAT_VALUES_4[1], openAmount),
                lerp(FLOAT_VALUES_3[2], FLOAT_VALUES_4[2], openAmount)
            )
            .normalize();
        this.vector3f2
            .set(
                lerp(FLOAT_VALUES_5[0], FLOAT_VALUES_6[0], openAmount),
                lerp(FLOAT_VALUES_5[1], FLOAT_VALUES_6[1], openAmount),
                lerp(FLOAT_VALUES_5[2], FLOAT_VALUES_6[2], openAmount)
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

    private void renderWatch(OmnitrixState omnitrixState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int visualColor, int var5) {
        GeoModel model = this.loadModel();
        if (model != null) {
            brighten(this.floatValues3, visualColor, 0.5F, 0.5F);
            brighten(this.floatValues4, visualColor, 0.0F, 1.25F);
            float dialAngle = omnitrixState.dialAngle();
            float pressProgress = omnitrixState.pressProgress();
            float[] afloat = (float[])this.floatValues3.clone();
            float[] afloat1 = (float[])this.floatValues4.clone();
            matrices.push();
            matrices.translate(0.0F, 0.15F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
            matrices.translate(0.375F, -0.953125F, 0.0F);
            orderedRenderCommandQueue.submitCustom(matrices, RenderLayers.entityTranslucent(IDENTIFIER), (entry, consumer) -> {
                this.applyDial(dialAngle, pressProgress);
                this.geoRenderer.render(model, entry, consumer, var5, afloat[0], afloat[1], afloat[2], afloat[3]);
            });
            matrices.push();
            matrices.translate(-0.0625F, 0.0F, 0.0F);
            orderedRenderCommandQueue.submitCustom(matrices, RenderLayers.entityTranslucentEmissive(IDENTIFIER_2), (entry, consumer) -> {
                this.applyDial(dialAngle, pressProgress);
                this.geoRenderer.render(model, entry, consumer, 15728880, afloat1[0], afloat1[1], afloat1[2], afloat1[3]);
            });
            matrices.pop();
            matrices.pop();
        }
    }

    private static float red(int visualColor) {
        return (float)(visualColor >> 16 & 0xFF) / 255.0F;
    }

    private static void putBox(
        Entry entry, VertexConsumer consumer, OmnitrixRenderer.Inner_nt inner, float var3, float var4, float var5, float var6, float var7, float var8
    ) {
        float f = var3 - var6;
        float f1 = var3 + var6;
        float f2 = var4 - var7;
        float f3 = var4 + var7;
        float f4 = var5 - var8;
        float f5 = var5 + var8;
        putDoubleSidedQuad(entry, consumer, inner, f, f2, f5, f1, f2, f5, f1, f3, f5, f, f3, f5, 0.0F, 0.0F, 1.0F);
        putDoubleSidedQuad(entry, consumer, inner, f1, f2, f4, f, f2, f4, f, f3, f4, f1, f3, f4, 0.0F, 0.0F, -1.0F);
        putDoubleSidedQuad(entry, consumer, inner, f1, f2, f5, f1, f2, f4, f1, f3, f4, f1, f3, f5, 1.0F, 0.0F, 0.0F);
        putDoubleSidedQuad(entry, consumer, inner, f, f2, f4, f, f2, f5, f, f3, f5, f, f3, f4, -1.0F, 0.0F, 0.0F);
        putDoubleSidedQuad(entry, consumer, inner, f, f3, f5, f1, f3, f5, f1, f3, f4, f, f3, f4, 0.0F, 1.0F, 0.0F);
        putDoubleSidedQuad(entry, consumer, inner, f, f2, f4, f1, f2, f4, f1, f2, f5, f, f2, f5, 0.0F, -1.0F, 0.0F);
    }

    private static void submitOnArm(AbstractClientPlayerEntity player, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var3) {
        PlayerEntityRenderer playerRenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getPlayerRenderer(player);
        if (playerRenderer != null) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            matrices.translate(-0.375F, -0.625F, 0.0F);
            playerRenderer.renderLeftArm(matrices, orderedRenderCommandQueue, var3, player.getSkin().body().texturePath(), player.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE));
            matrices.pop();
        }
    }

    private void submitHologram(OmnitrixState omnitrixState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int visualColor, float openAmount, float chargeProgress) {
        float swapProgress = omnitrixState.swapProgress();
        float flashAmount = Math.min(0.78F * openAmount * swapProgress * swapProgress * (1.0F - chargeProgress), 1.0F);
        if (!(flashAmount <= 0.0F)) {
            float f2 = (float)(Util.getMeasuringTimeMs() % 7999L) * 0.045F + (1.0F - swapProgress) * 150.0F * (float)omnitrixState.spinDirection();
            matrices.push();
            matrices.translate(this.vector3f4.x, this.vector3f4.y, this.vector3f4.z);
            matrices.translate(0.0F, (1.0F - swapProgress) * 0.1F, chargeProgress * 0.55F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f2));
            SkinCosmetic selectedSkin = omnitrixState.selectedSkin();
            if (selectedSkin == null) {
                this.submitGlow(matrices, orderedRenderCommandQueue, visualColor, flashAmount);
            } else {
                GeoModel model = selectedSkin.model();
                if (model != null) {
                    float f3 = 0.145F * (1.0F + chargeProgress * 2.6F);
                    matrices.scale(f3, f3, f3);
                    orderedRenderCommandQueue.submitCustom(matrices, RenderLayers.entityTranslucentEmissive(selectedSkin.texture), (entry, consumer) -> {
                        model.resetToBasePose();
                        this.geoRenderer.render(model, entry, consumer, 15728880, 1.0F, 1.0F, 1.0F, flashAmount);
                    });
                }
            }

            matrices.pop();
        }
    }

    private void submitShockwave(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int visualColor, float openAmount) {
        if (!(openAmount <= 0.0F) && !(openAmount >= 1.0F)) {
            float f = lerp(0.05F, 1.15F, openAmount);
            float flashAmount = 0.85F * (float)Math.pow((double)(1.0F - openAmount), 2.4F);
            this.innerNt4
                .override(Math.min(red(visualColor) * 1.25F, 1.0F), Math.min(green(visualColor) * 1.25F, 1.0F), Math.min(blue(visualColor) * 1.25F, 1.0F), flashAmount, 15728880);
            matrices.push();
            matrices.translate(this.vector3f6.x, this.vector3f6.y, this.vector3f6.z);
            orderedRenderCommandQueue.submitCustom(matrices, RenderLayers.entityTranslucentEmissive(IDENTIFIER_4), (entry, consumer) -> putBeam(entry, consumer, this.innerNt4, f, f * 0.72F));
            matrices.pop();
        }
    }

    private static void putBeam(Entry entry, VertexConsumer consumer, OmnitrixRenderer.Inner_nt inner, float var3, float var4) {
        putVertex(entry, consumer, inner, -var3, -var4, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F);
        putVertex(entry, consumer, inner, var3, -var4, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F);
        putVertex(entry, consumer, inner, var3, var4, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F);
        putVertex(entry, consumer, inner, -var3, var4, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F);
    }

    private void submitFlash(OmnitrixState omnitrixState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int visualColor) {
        float flashAmount = omnitrixState.flashAmount();
        if (!(flashAmount <= 0.0F)) {
            this.innerNt5
                .override(
                    MathHelper.lerp(0.65F, red(visualColor), 1.0F),
                    MathHelper.lerp(0.65F, green(visualColor), 1.0F),
                    MathHelper.lerp(0.65F, blue(visualColor), 1.0F),
                    flashAmount,
                    15728880
                );
            matrices.push();
            matrices.translate(0.0F, 0.0F, -0.09F);
            orderedRenderCommandQueue.submitCustom(
                matrices,
                RenderLayers.entityTranslucentEmissive(IDENTIFIER_3),
                (entry, consumer) -> putDoubleSidedQuad(
                        entry, consumer, this.innerNt5, -0.9F, -0.9F, 0.0F, 0.9F, -0.9F, 0.0F, 0.9F, 0.9F, 0.0F, -0.9F, 0.9F, 0.0F, 0.0F, 0.0F, 1.0F
                    )
            );
            matrices.pop();
        }
    }

    private GeoModel loadModel() {
        if (this.geoModel == null && !this.flag) {
            try {
                this.geoModel = GeoParser.parse(CosmeticResources.read("cosmetic/watch/omnitrix.geo.json"));
                this.geoBone = this.geoModel.bone("dial");
            } catch (RuntimeException runtimeException) {
                this.flag = true;
                CosmeticResources.LOGGER.warn("Failed to load watch model", runtimeException);
            }
        }

        return this.geoModel;
    }

    private static void putPrism(Entry entry, VertexConsumer consumer, OmnitrixRenderer.Inner_nt inner, float[] var3, float var4, float var5, float var6) {
        putDoubleSidedQuad(
            entry, consumer, inner, var3[0], var3[1], var3[2], var3[3], var3[4], var3[5], var3[6], var3[7], var3[8], var3[9], var3[10], var3[11], var4, var5, var6
        );
        putDoubleSidedQuad(
            entry, consumer, inner, var3[9], var3[10], var3[11], var3[6], var3[7], var3[8], var3[3], var3[4], var3[5], var3[0], var3[1], var3[2], -var4, -var5, -var6
        );
    }

    private void submitBeam(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int visualColor, float var4) {
        this.vector3f4.sub(this.vector3f6, this.vector3f7);
        this.vector3f7.cross(this.vector3f6, this.vector3f8);
        if (!(this.vector3f8.lengthSquared() <= 0.0F)) {
            this.vector3f8.normalize();
            float f = Math.min(red(visualColor) * 1.35F, 1.0F);
            float f1 = Math.min(green(visualColor) * 1.35F, 1.0F);
            float f2 = Math.min(blue(visualColor) * 1.35F, 1.0F);
            this.innerNt2.override(f, f1, f2, 0.2F * var4, 15728880);
            this.computeQuadCorners(this.floatValues, 0.012F, 0.055F);
            orderedRenderCommandQueue.submitCustom(
                matrices, RenderLayers.entityTranslucentEmissive(IDENTIFIER_3), (entry, consumer) -> putPrism(entry, consumer, this.innerNt2, this.floatValues, 0.0F, 0.0F, 1.0F)
            );
            this.innerNt3.override(f, f1, f2, 0.38F * var4, 15728880);
            this.computeQuadCorners(this.floatValues2, 0.0053999997F, 0.02475F);
            orderedRenderCommandQueue.submitCustom(
                matrices, RenderLayers.entityTranslucentEmissive(IDENTIFIER_3), (entry, consumer) -> putPrism(entry, consumer, this.innerNt3, this.floatValues2, 0.0F, 0.0F, 1.0F)
            );
        }
    }

    private static float green(int visualColor) {
        return (float)(visualColor >> 8 & 0xFF) / 255.0F;
    }

    private static void putStarField(Entry entry, VertexConsumer consumer, OmnitrixRenderer.Inner_nt inner) {
        inner.select(2);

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
                putBox(entry, consumer, inner, f2 * 0.0625F, f3 * 0.0625F, f4 * 0.0625F, f5 * 0.0625F, f6 * 0.0625F, f7 * 0.0625F);
            }
        }
    }

    private void submitGlow(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int visualColor, float flashAmount) {
        this.innerNt.configure(visualColor, flashAmount, 15728880);
        matrices.push();
        matrices.translate(0.0F, 0.14F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0F));
        matrices.scale(0.115F, 0.115F, 0.115F);
        orderedRenderCommandQueue.submitCustom(matrices, RenderLayers.entityTranslucentEmissive(IDENTIFIER_3), (entry, consumer) -> putStarField(entry, consumer, this.innerNt));
        matrices.pop();
    }

    private static void putVertex(
        Entry entry,
        VertexConsumer consumer,
        OmnitrixRenderer.Inner_nt inner,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10
    ) {
        consumer.vertex(entry, var3, var4, var5)
            .color(inner.red(), inner.green(), inner.blue(), inner.alpha())
            .texture(var6, var7)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(inner.light())
            .normal(entry, var8, var9, var10);
    }

    private static float lerp(float var0, float var1, float openAmount) {
        return var0 + (var1 - var0) * openAmount;
    }

    private static void brighten(float[] var0, int visualColor, float var2, float var3) {
        var0[0] = Math.min(var2 + red(visualColor) * var3, 1.0F);
        var0[1] = Math.min(var2 + green(visualColor) * var3, 1.0F);
        var0[2] = Math.min(var2 + blue(visualColor) * var3, 1.0F);
    }

    private void computeQuadCorners(float[] var1, float var2, float var3) {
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

    public boolean render(AbstractClientPlayerEntity player, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var4) {
        OmnitrixState omnitrixState = OmnitrixState.INSTANCE;
        omnitrixState.advance();
        float openAmount = omnitrixState.openAmount();
        if (openAmount <= 0.0F) {
            return false;
        } else {
            int visualColor = GlassTheme.getVisualColor();
            this.updateBeamDirection(openAmount);
            float chargeProgress = omnitrixState.chargeProgress();
            float f2 = omnitrixState.pressProgress() - chargeProgress;
            this.vector3f5
                .set(
                    lerp(FLOAT_VALUES[0], FLOAT_VALUES_2[0], openAmount),
                    lerp(FLOAT_VALUES[1], FLOAT_VALUES_2[1], openAmount) - f2 * 0.03F,
                    lerp(FLOAT_VALUES[2], FLOAT_VALUES_2[2], openAmount) + f2 * 0.05F
                );
            matrices.push();
            matrices.translate(this.vector3f5.x, this.vector3f5.y, this.vector3f5.z);
            matrices.multiplyPositionMatrix(this.matrix4f);
            submitOnArm(player, matrices, orderedRenderCommandQueue, var4);
            this.renderWatch(omnitrixState, matrices, orderedRenderCommandQueue, visualColor, var4);
            matrices.pop();
            this.updateBeamOrigin();
            this.submitBeam(matrices, orderedRenderCommandQueue, visualColor, openAmount * (1.0F - chargeProgress));
            this.submitHologram(omnitrixState, matrices, orderedRenderCommandQueue, visualColor, openAmount, chargeProgress);
            this.submitShockwave(matrices, orderedRenderCommandQueue, visualColor, chargeProgress);
            this.submitFlash(omnitrixState, matrices, orderedRenderCommandQueue, visualColor);
            return true;
        }
    }

    private static float blue(int visualColor) {
        return (float)(visualColor & 0xFF) / 255.0F;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_nt {
        public static final int SHELL = 0;
        public static final int RIM = 1;
        public static final int GLOW = 2;
        private static final float FLOAT_VALUE_40 = 0.055F;
        private static final float FLOAT_VALUE_41 = 0.13F;
        private static final float FLOAT_VALUE_42 = 0.1F;
        private static final float FLOAT_VALUE_43 = 0.62F;
        private static final float FLOAT_VALUE_44 = 0.28F;
        private static final float FLOAT_VALUE_45 = 1.0F;
        private final float[][] floatValues5 = new float[3][4];
        private final int[] intValues = new int[3];
        private final float[] floatValues6 = new float[4];
        private float[] floatValues7 = this.floatValues5[0];
        private int light;

        public int light() {
            return this.light;
        }

        public void override(float var1, float var2, float var3, float flashAmount, int light) {
            setColor(this.floatValues6, var1, var2, var3, flashAmount);
            this.floatValues7 = this.floatValues6;
            this.light = light;
        }

        public float red() {
            return this.floatValues7[0];
        }

        public void configure(int visualColor, float flashAmount, int light) {
            setColor(
                this.floatValues5[0],
                0.055F + OmnitrixRenderer.red(visualColor) * 0.13F,
                0.055F + OmnitrixRenderer.green(visualColor) * 0.13F,
                0.055F + OmnitrixRenderer.blue(visualColor) * 0.13F,
                flashAmount
            );
            setColor(
                this.floatValues5[1],
                0.1F + OmnitrixRenderer.red(visualColor) * 0.62F,
                0.1F + OmnitrixRenderer.green(visualColor) * 0.62F,
                0.1F + OmnitrixRenderer.blue(visualColor) * 0.62F,
                flashAmount
            );
            setColor(
                this.floatValues5[2],
                0.28F + OmnitrixRenderer.red(visualColor) * 1.0F,
                0.28F + OmnitrixRenderer.green(visualColor) * 1.0F,
                0.28F + OmnitrixRenderer.blue(visualColor) * 1.0F,
                flashAmount
            );
            this.intValues[0] = light;
            this.intValues[1] = light;
            this.intValues[2] = 15728880;
            this.floatValues7 = this.floatValues5[0];
            this.light = light;
        }

        public float alpha() {
            return this.floatValues7[3];
        }

        public float green() {
            return this.floatValues7[1];
        }

        public float blue() {
            return this.floatValues7[2];
        }

        public void select(int var1) {
            this.floatValues7 = this.floatValues5[var1];
            this.light = this.intValues[var1];
        }

        private static void setColor(float[] var0, float var1, float var2, float var3, float flashAmount) {
            var0[0] = Math.min(var1, 1.0F);
            var0[1] = Math.min(var2, 1.0F);
            var0[2] = Math.min(var3, 1.0F);
            var0[3] = flashAmount;
        }
    }
}
