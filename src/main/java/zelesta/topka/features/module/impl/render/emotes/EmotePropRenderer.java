package zelesta.topka.features.module.impl.render.emotes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.math.MatrixStack.Entry;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class EmotePropRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier IDENTIFIER = Identifier.ofVanilla("textures/block/dark_oak_log.png");
    private static final Identifier IDENTIFIER_2 = Identifier.ofVanilla("textures/block/hay_block_side.png");
    private static final Identifier IDENTIFIER_3 = Identifier.ofVanilla("textures/block/purple_wool.png");
    private static final Identifier IDENTIFIER_4 = Identifier.ofVanilla("textures/block/amethyst_block.png");
    private static final Identifier IDENTIFIER_5 = Identifier.ofVanilla("textures/block/pink_wool.png");
    private static final Identifier IDENTIFIER_6 = Identifier.ofVanilla("textures/entity/horse/horse_white.png");
    private static final Identifier IDENTIFIER_7 = Identifier.ofVanilla("textures/entity/bear/polarbear.png");
    private static final Identifier IDENTIFIER_8 = Identifier.ofVanilla("textures/entity/pig/temperate_pig.png");
    private static final Identifier IDENTIFIER_9 = Identifier.ofVanilla("textures/block/tnt_side.png");
    private static final Identifier IDENTIFIER_10 = Identifier.ofVanilla("textures/block/tnt_top.png");
    private static final Identifier IDENTIFIER_11 = Identifier.ofVanilla("textures/block/tnt_bottom.png");
    private static final Identifier IDENTIFIER_12 = Identifier.ofVanilla("textures/block/white_wool.png");
    private static final Identifier IDENTIFIER_13 = Identifier.ofVanilla("textures/block/magenta_wool.png");
    private static final Identifier IDENTIFIER_14 = Identifier.ofVanilla("textures/block/gold_block.png");
    private static final Identifier IDENTIFIER_15 = Identifier.ofVanilla("textures/block/yellow_wool.png");
    private static final Identifier IDENTIFIER_16 = Identifier.ofVanilla("textures/block/spruce_planks.png");
    private static final Identifier IDENTIFIER_17 = Identifier.ofVanilla("textures/block/black_wool.png");
    private static final Identifier IDENTIFIER_18 = Identifier.ofVanilla("textures/block/iron_block.png");
    private static final Identifier IDENTIFIER_19 = Identifier.ofVanilla("textures/block/orange_wool.png");
    private static final Identifier IDENTIFIER_20 = Identifier.ofVanilla("textures/block/green_wool.png");
    private static final Identifier IDENTIFIER_21 = Identifier.of("client", "textures/particles/cash.png");
    private static final Identifier IDENTIFIER_22 = Identifier.ofVanilla("textures/block/acacia_planks.png");
    private static final Identifier IDENTIFIER_23 = Identifier.ofVanilla("textures/block/netherite_block.png");
    private static final Identifier IDENTIFIER_24 = Identifier.ofVanilla("textures/block/black_concrete.png");
    private static final Identifier IDENTIFIER_25 = Identifier.ofVanilla("textures/block/tinted_glass.png");
    private static final Identifier IDENTIFIER_26 = Identifier.ofVanilla("textures/block/gold_block.png");
    private static final Identifier IDENTIFIER_27 = Identifier.ofVanilla("textures/block/sea_lantern.png");
    private static final Identifier IDENTIFIER_28 = Identifier.ofVanilla("textures/block/redstone_block.png");
    private static final float FLOAT_VALUE = 5.0F;
    private static final int INT_VALUE = 8;
    private static final float FLOAT_VALUE_2 = 8.0F;
    private static final float FLOAT_VALUE_3 = 12.0F;
    private static final float FLOAT_VALUE_4 = 0.7F;
    private static final float FLOAT_VALUE_5 = -0.55F;
    private static final float FLOAT_VALUE_6 = 0.0625F;
    private static final int INT_VALUE_2 = -1;
    private static final int INT_VALUE_3 = 1889947135;
    private static final float FLOAT_VALUE_7 = 0.55F;
    private static final float FLOAT_VALUE_8 = (float) (Math.PI / 6);
    private static final float FLOAT_VALUE_9 = -0.7F;
    private static final float FLOAT_VALUE_10 = 12.4F;
    private static final float FLOAT_VALUE_11 = 24.0F;
    private static final float[] FLOAT_VALUES = new float[]{0.0F, 1.0F, 1.0F, 0.0F};
    private static final float[] FLOAT_VALUES_2 = new float[]{0.0F, 0.0F, 1.0F, 1.0F};
    private static final int[][] INT_VALUES = new int[][]{{0, 4, 6, 2}, {1, 3, 7, 5}, {0, 1, 5, 4}, {2, 6, 7, 3}, {0, 2, 3, 1}, {4, 5, 7, 6}};
    private static final float[][] FLOAT_VALUES_3 = new float[][]{
        {-1.0F, 0.0F, 0.0F}, {1.0F, 0.0F, 0.0F}, {0.0F, -1.0F, 0.0F}, {0.0F, 1.0F, 0.0F}, {0.0F, 0.0F, -1.0F}, {0.0F, 0.0F, 1.0F}
    };
    private static LoadedEntityModels loadedEntityModels;
    private static ModelPart modelPart;
    private static ModelPart modelPart2;
    private static ModelPart modelPart3;
    private static ModelPart modelPart4;
    private static ModelPart modelPart5;
    private static ModelPart modelPart6;
    private static ModelPart modelPart7;
    private static ModelPart modelPart8;
    private static ModelPart modelPart9;
    private static ModelPart modelPart10;
    private static ModelPart modelPart11;
    private static ModelPart modelPart12;
    private static ModelPart modelPart13;

    private EmotePropRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> var1) {
        super(var1);
    }

    public static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((LivingEntityFeatureRendererRegistrationCallback)(var0, var1, var2, var3) -> {
            if (var1 instanceof PlayerEntityRenderer playerentityrenderer) {
                var2.register(new EmotePropRenderer(playerentityrenderer));
            }
        });
    }

    public void render(MatrixStack var1, OrderedRenderCommandQueue var2, int var3, PlayerEntityRenderState var4, float var5, float var6) {
        if (var4 instanceof EmoteState emotestate && emotestate.getStampedEmote() != null) {
            EmoteProp emoteprop = emotestate.getStampedEmote().getProp();
            if (emoteprop != EmoteProp.NONE) {
                float f = emotestate.getStampedTime();
                float f1 = emotestate.getStampedWeight();
                var1.push();
                ((PlayerEntityModel)this.getContextModel()).getRootPart().applyTransform(var1);
                switch (emoteprop) {
                    case BROOM:
                        priv_oli(var1, var2, var3, f, f1);
                        break;
                    case HOBBY_HORSE:
                        priv_gli(var1, var2, var3, f, f1);
                        break;
                    case BEAR:
                        priv_fli(var1, var2, var3, f, f1);
                        break;
                    case TNT:
                        priv_wli(var1, var2, var3, f, f1);
                        break;
                    case CARPET:
                        priv_lli(var1, var2, var3, f, f1);
                        break;
                    case GUITAR:
                        priv_nli(var1, var2, var3, f, f1);
                        break;
                    case PIG:
                        priv_yli(var1, var2, var3, f, f1);
                        break;
                    case CASH:
                        priv_ili(var1, var2, var3, f, f1);
                        break;
                    case AK47:
                        priv_uli(var1, var2, var3, f, f1);
                        break;
                    case MAYBACH:
                        priv_vli(var1, var2, var3, f, f1);
                    case NONE:
                }

                var1.pop();
            }
        }
    }

    private static void priv_oli(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        float f = -22.0F;
        var0.push();
        var0.translate(0.0F, 0.71875F, 0.0F);
        var0.scale(var4, var4, var4);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER), -0.8F, -0.8F, f, 0.8F, 0.8F, 13.0F, -1, var2);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_3), -1.6F, -1.6F, 11.0F, 1.6F, 1.6F, 13.5F, -1, var2);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_2), -2.6F, -2.6F, 13.5F, 2.6F, 2.6F, 24.0F, -1, var2);
        var0.translate(0.0F, 0.0F, (f - 1.2F) * 0.0625F);
        var0.multiply(RotationAxis.POSITIVE_Z.rotation(var3 * 3.0F));
        var0.multiply(RotationAxis.POSITIVE_X.rotation(var3 * 2.0F));
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_4), -1.2F, -1.2F, -1.2F, 1.2F, 1.2F, 1.2F, -1, 15728880);
        float f1 = 2.2F + MathHelper.sin((double)(var3 * 6.0F)) * 0.4F;
        priv_aali(var1, var0, RenderLayers.entityTranslucent(IDENTIFIER_4), -f1, -f1, -f1, f1, f1, f1, 1889947135, 15728880);
        var0.pop();
    }

    private static void priv_gli(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        priv_pli();
        var0.push();
        var0.scale(var4, var4, var4);
        var0.push();
        var0.translate(0.0F, 0.8125F, -0.15625F);
        var0.multiply(RotationAxis.POSITIVE_X.rotation(-0.7F));
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER), -0.7F, -0.7F, -12.4F, 0.7F, 0.7F, 12.4F, -1, var2);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_5), -1.2F, -1.2F, -12.4F, 1.2F, 1.2F, -10.599999F, -1, var2);
        var0.pop();
        var0.translate(0.0F, 0.125F, -0.75F);
        var0.scale(0.55F, 0.55F, 0.55F);
        modelPart.pitch = (float) (Math.PI / 6) + EmoteTiming.horseNod(var3);
        var1.submitModelPart(modelPart, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_6), var2, OverlayTexture.DEFAULT_UV, null);
        var0.pop();
    }

    private static void priv_fli(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        priv_pli();
        float f = MathHelper.sin((double)EmoteTiming.bearStride(var3)) * 0.55F * EmoteTiming.bearWalking(var3);
        float f1 = EmoteTiming.bearRear(var3);
        modelPart4.pitch = f;
        modelPart5.pitch = -f;
        modelPart6.pitch = -f - 0.9F * f1;
        modelPart7.pitch = f - 0.9F * f1;
        modelPart3.pitch = -0.4F * f1;
        modelPart3.yaw = MathHelper.sin((double)(var3 * 1.3F)) * 0.25F * (1.0F - f1);
        var0.push();
        var0.translate(0.0F, 1.9375F, 0.0F);
        var0.scale(var4, var4, var4);
        var0.translate(0.0F, -1.5F, 0.0F);
        var1.submitModelPart(modelPart2, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_7), var2, OverlayTexture.DEFAULT_UV, null);
        var0.pop();
    }

    private static void priv_wli(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        if (EmoteTiming.tntVisible(var3)) {
            float f = 5.0F;
            float f1 = f + 0.02F;
            var0.push();
            var0.translate(0.0F, 1.125F, 0.0F);
            var0.scale(var4, var4, var4);
            priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_9), -f, -f, -f, f, f, f, -1, var2);
            priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_10), -f1, -f1, -f1, f1, 0.04F - f1, f1, -1, var2);
            priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_11), -f1, f1 - 0.04F, -f1, f1, f1, f1, -1, var2);
            float f2 = EmoteTiming.tntFlash(var3);
            if (f2 > 0.0F) {
                float f3 = f + 0.1F;
                priv_aali(var1, var0, RenderLayers.entityTranslucent(IDENTIFIER_12), -f3, -f3, -f3, f3, f3, f3, ColorUtil.replAlpha(-1, f2), 15728880);
            }

            var0.pop();
        }
    }

    private static void priv_nli(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        var0.push();
        var0.translate(0.0F, 0.6875F, -0.2625F);
        var0.multiply(RotationAxis.POSITIVE_Z.rotation(-0.55F - EmoteTiming.guitarLift(var3)));
        var0.scale(var4, var4, var4);
        RenderLayer renderlayer = RenderLayers.entityCutoutNoCull(IDENTIFIER_16);
        RenderLayer renderlayer1 = RenderLayers.entityCutoutNoCull(IDENTIFIER_17);
        RenderLayer renderlayer2 = RenderLayers.entityCutoutNoCull(IDENTIFIER_18);
        priv_aali(var1, var0, renderlayer, -4.5F, -3.5F, -1.2F, 3.5F, 3.5F, 1.2F, -1, var2);
        priv_aali(var1, var0, renderlayer, -6.5F, -2.5F, -1.1F, -4.5F, 2.5F, 1.1F, -1, var2);
        priv_aali(var1, var0, renderlayer1, 0.2F, -1.0F, -1.35F, 2.2F, 1.0F, -1.2F, -1, var2);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER), 3.5F, -0.8F, -0.6F, 15.0F, 0.8F, 0.6F, -1, var2);
        priv_aali(var1, var0, renderlayer1, 15.0F, -1.3F, -0.7F, 18.0F, 1.3F, 0.7F, -1, var2);
        priv_aali(var1, var0, renderlayer2, -3.0F, -0.45F, -1.4F, 3.5F, 0.45F, -1.25F, -1, var2);
        priv_aali(var1, var0, renderlayer2, 3.5F, -0.45F, -0.75F, 15.0F, 0.45F, -0.62F, -1, var2);
        var0.pop();
    }

    private static float priv_mli(float var0, int var1) {
        return MathHelper.sin((double)(var0 * 5.0F - (float)var1 * 0.9F)) * 0.9F;
    }

    private static void priv_bbli(Entry var0, VertexConsumer var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9) {
        for (int i = 0; i < INT_VALUES.length; i++) {
            int[] aint = INT_VALUES[i];
            float[] afloat = FLOAT_VALUES_3[i];

            for (int j = 0; j < aint.length; j++) {
                int k = aint[j];
                var1.vertex(var0, (k & 1) == 0 ? var2 : var5, (k & 2) == 0 ? var3 : var6, (k & 4) == 0 ? var4 : var7)
                    .color(var8)
                    .texture(FLOAT_VALUES[j], FLOAT_VALUES_2[j])
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(var9)
                    .normal(var0, afloat[0], afloat[1], afloat[2]);
            }
        }
    }

    private static void priv_aali(
        OrderedRenderCommandQueue var0, MatrixStack var1, RenderLayer var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10
    ) {
        var0.submitCustom(
            var1,
            var2,
            (var8xx, var9xx) -> priv_bbli(
                    var8xx, var9xx, var3 * 0.0625F, var4 * 0.0625F, var5 * 0.0625F, var6 * 0.0625F, var7 * 0.0625F, var8 * 0.0625F, var9, var10
                )
        );
    }

    private static void priv_lli(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        float f = 3.0F;
        float f1 = priv_mli(var3, 0);
        float f2 = priv_mli(var3, 7);
        var0.push();
        var0.translate(0.0F, 0.84375F, 0.0F);
        var0.scale(var4, var4, var4);
        var1.submitCustom(var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_13), (var3xx, var4x) -> {
            for (int i = 0; i < 8; i++) {
                float f3 = priv_mli(var3, i);
                float f4 = -12.0F + (float)i * f;
                priv_bbli(var3xx, var4x, -0.5F, f3 * 0.0625F, (f4 - 0.15F) * 0.0625F, 0.5F, (f3 + 0.7F) * 0.0625F, (f4 + f + 0.15F) * 0.0625F, -1, var2);
            }
        });
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_14), -8.0F, f1 - 0.05F, -12.6F, 8.0F, f1 + 0.7F + 0.05F, -12.0F, -1, var2);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_14), -8.0F, f2 - 0.05F, 12.0F, 8.0F, f2 + 0.7F + 0.05F, 12.6F, -1, var2);
        var1.submitCustom(
            var0,
            RenderLayers.entityCutoutNoCull(IDENTIFIER_15),
            (var4x, var5x) -> {
                for (int i = 0; i < 4; i++) {
                    float f3 = (i & 1) == 0 ? -7.5F : 7.5F;
                    boolean flag = (i & 2) == 0;
                    float f4 = flag ? -12.3F : 12.3F;
                    float f5 = (flag ? f1 : f2) + 0.7F;
                    float f6 = MathHelper.sin((double)(var3 * 7.0F + (float)i)) * 0.4F;
                    priv_bbli(
                        var4x,
                        var5x,
                        (f3 - 0.4F) * 0.0625F,
                        f5 * 0.0625F,
                        (f4 - 0.4F + f6) * 0.0625F,
                        (f3 + 0.4F) * 0.0625F,
                        (f5 + 1.6F) * 0.0625F,
                        (f4 + 0.4F + f6) * 0.0625F,
                        -1,
                        var2
                    );
                }
            }
        );
        var0.pop();
    }

    private static void priv_ili(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        RenderLayer renderlayer = RenderLayers.entityCutoutNoCull(IDENTIFIER_21);
        float f = MathHelper.sin((double)(var3 * 9.5F));
        var0.push();
        var0.scale(var4, var4, var4);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            var0.push();
            var0.translate((float)b0 * 5.2F * 0.0625F, 0.45F, -0.53125F);
            var0.multiply(RotationAxis.POSITIVE_Y.rotation((float)b0 * 0.45F + f * 0.25F));

            for (int j = -2; j <= 2; j++) {
                var0.push();
                var0.multiply(RotationAxis.POSITIVE_Z.rotation((float)j * 0.24F));
                priv_aali(var1, var0, renderlayer, -2.6F, -1.2F, -0.15F, 2.6F, 1.2F, 0.15F, -1, Math.max(var2, 7864440));
                var0.pop();
            }

            var0.pop();
        }

        var0.pop();
    }

    private static void priv_yli(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        priv_pli();
        float f = EmoteTiming.pigStride(var3);
        float f1 = MathHelper.sin((double)f) * 0.8F * Math.max(0.25F, EmoteTiming.pigRunning(var3));
        modelPart10.pitch = f1;
        modelPart11.pitch = -f1;
        modelPart12.pitch = -f1;
        modelPart13.pitch = f1;
        modelPart9.pitch = MathHelper.sin((double)(f * 2.0F)) * 0.08F;
        var0.push();
        var0.translate(0.0F, 1.65625F, 0.0F);
        var0.scale(var4, var4, var4);
        var0.translate(0.0F, -1.5F, 0.0F);
        var1.submitModelPart(modelPart8, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_8), var2, OverlayTexture.DEFAULT_UV, null);
        var0.pop();
        var0.push();
        var0.scale(var4, var4, var4);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER), -5.6F, 1.6F, -22.0F, -4.4F, 2.6F, -9.5F, -1, var2);
        var0.translate(-0.3125F, 0.1625F, -1.35F);
        var0.multiply(RotationAxis.POSITIVE_X.rotation(MathHelper.sin((double)(var3 * 8.0F)) * 0.3F));
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_12), -0.1F, 0.0F, -0.1F, 0.1F, 4.0F, 0.1F, -1, var2);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_20), -0.6F, 4.0F, -0.6F, 0.6F, 5.0F, 0.6F, -1, var2);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_19), -0.9F, 5.0F, -0.9F, 0.9F, 8.0F, 0.9F, -1, var2);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_19), -0.5F, 8.0F, -0.5F, 0.5F, 9.5F, 0.5F, -1, var2);
        var0.pop();
    }

    private static void priv_uli(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        float f = Math.max(0.0F, MathHelper.sin((double)(var3 * 32.0F)));
        float f1 = MathHelper.sin((double)(var3 * 2.6F)) * 0.35F;
        RenderLayer renderlayer = RenderLayers.entityCutoutNoCull(IDENTIFIER_22);
        RenderLayer renderlayer1 = RenderLayers.entityCutoutNoCull(IDENTIFIER_23);
        var0.push();
        var0.scale(var4, var4, var4);
        var0.translate(-0.325F, 0.3875F, (-7.0F + f * 1.4F) * 0.0625F);
        var0.multiply(RotationAxis.POSITIVE_Y.rotation(f1));
        var0.multiply(RotationAxis.POSITIVE_X.rotation(f * 0.08F));
        priv_aali(var1, var0, renderlayer1, -0.9F, -1.4F, -6.5F, 0.9F, 1.0F, 3.0F, -1, var2);
        priv_aali(var1, var0, renderlayer1, -0.45F, -0.55F, -15.0F, 0.45F, 0.35F, -6.5F, -1, var2);
        priv_aali(var1, var0, renderlayer, -0.65F, -0.25F, -11.0F, 0.65F, 0.75F, -6.5F, -1, var2);
        priv_aali(var1, var0, renderlayer, -0.7F, -1.3F, 3.0F, 0.7F, 0.8F, 9.5F, -1, var2);
        priv_aali(var1, var0, renderlayer, -0.55F, 0.8F, -0.8F, 0.55F, 3.8F, 1.2F, -1, var2);
        var0.push();
        var0.translate(0.0F, 0.075F, -0.28125F);
        var0.multiply(RotationAxis.POSITIVE_X.rotation(-0.32F));
        priv_aali(var1, var0, renderlayer1, -0.55F, 0.0F, -1.2F, 0.55F, 5.2F, 1.1F, -1, var2);
        var0.pop();
        if (f > 0.6F) {
            priv_aali(var1, var0, RenderLayers.entityTranslucent(IDENTIFIER_26), -1.6F, -1.6F, -18.5F, 1.6F, 1.2F, -14.8F, -855659998, 15728880);
        }

        var0.pop();
    }

    private static void priv_vli(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, float var3, float var4) {
        float f = Math.abs(MathHelper.sin((double)(var3 * 6.0F))) * 1.1F;
        RenderLayer renderlayer = RenderLayers.entityCutoutNoCull(IDENTIFIER_24);
        RenderLayer renderlayer1 = RenderLayers.entityTranslucent(IDENTIFIER_25);
        RenderLayer renderlayer2 = RenderLayers.entityCutoutNoCull(IDENTIFIER_26);
        var0.push();
        var0.scale(var4, var4, var4);
        var0.translate(0.0F, (19.0F - f * 0.5F) * 0.0625F, 0.0F);
        priv_aali(var1, var0, renderlayer, -11.5F, -3.5F, -22.0F, 11.5F, 3.2F, 22.0F, -1, var2);
        priv_aali(var1, var0, renderlayer2, -11.7F, -0.8F, -22.2F, 11.7F, 0.0F, 22.2F, -1, var2);
        priv_aali(var1, var0, renderlayer1, -9.8F, -8.5F, -9.0F, 9.8F, -3.5F, 12.0F, -1191182337, var2);
        priv_aali(var1, var0, renderlayer2, -5.5F, -2.0F, -22.5F, 5.5F, 2.2F, -21.8F, -1, var2);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_27), -10.5F, -2.2F, -22.6F, -6.5F, -0.5F, -21.8F, -1, 15728880);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_27), 6.5F, -2.2F, -22.6F, 10.5F, -0.5F, -21.8F, -1, 15728880);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_28), -10.5F, -2.2F, 21.8F, -6.0F, -0.6F, 22.5F, -1, 15728880);
        priv_aali(var1, var0, RenderLayers.entityCutoutNoCull(IDENTIFIER_28), 6.0F, -2.2F, 21.8F, 10.5F, -0.6F, 22.5F, -1, 15728880);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            for (int b1 = -1; b1 <= 1; b1 += 2) {
                float f1 = (float)b0 * 11.4F;
                float f2 = (float)b1 * 13.5F;
                priv_aali(var1, var0, renderlayer, f1 - 1.4F, 0.5F, f2 - 3.6F, f1 + 1.4F, 6.2F, f2 + 3.6F, -1, var2);
                priv_aali(var1, var0, renderlayer2, f1 - 1.6F, 1.9F, f2 - 2.1F, f1 + 1.6F, 4.8F, f2 + 2.1F, -1, var2);
            }
        }

        var0.pop();
    }

    private static void priv_pli() {
        LoadedEntityModels loadedentitymodels = MinecraftClient.getInstance().getLoadedEntityModels();
        if (loadedentitymodels != loadedEntityModels) {
            loadedEntityModels = loadedentitymodels;
            modelPart = loadedentitymodels.getModelPart(EntityModelLayers.HORSE).getChild("head_parts");
            modelPart.originX = 0.0F;
            modelPart.originY = 0.0F;
            modelPart.originZ = 0.0F;
            modelPart2 = loadedentitymodels.getModelPart(EntityModelLayers.POLAR_BEAR);
            modelPart3 = modelPart2.getChild("head");
            modelPart4 = modelPart2.getChild("right_hind_leg");
            modelPart5 = modelPart2.getChild("left_hind_leg");
            modelPart6 = modelPart2.getChild("right_front_leg");
            modelPart7 = modelPart2.getChild("left_front_leg");
            modelPart8 = loadedentitymodels.getModelPart(EntityModelLayers.PIG);
            modelPart9 = modelPart8.getChild("head");
            modelPart10 = modelPart8.getChild("right_hind_leg");
            modelPart11 = modelPart8.getChild("left_hind_leg");
            modelPart12 = modelPart8.getChild("right_front_leg");
            modelPart13 = modelPart8.getChild("left_front_leg");
        }
    }
}
