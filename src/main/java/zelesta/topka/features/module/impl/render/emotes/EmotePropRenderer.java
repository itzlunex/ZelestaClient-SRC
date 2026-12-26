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
    private static final Identifier DARK_OAK_LOG = Identifier.ofVanilla("textures/block/dark_oak_log.png");
    private static final Identifier HAY_BLOCK_SIDE = Identifier.ofVanilla("textures/block/hay_block_side.png");
    private static final Identifier PURPLE_WOOL = Identifier.ofVanilla("textures/block/purple_wool.png");
    private static final Identifier AMETHYST_BLOCK = Identifier.ofVanilla("textures/block/amethyst_block.png");
    private static final Identifier PINK_WOOL = Identifier.ofVanilla("textures/block/pink_wool.png");
    private static final Identifier HORSE_WHITE = Identifier.ofVanilla("textures/entity/horse/horse_white.png");
    private static final Identifier POLARBEAR = Identifier.ofVanilla("textures/entity/bear/polarbear.png");
    private static final Identifier TEMPERATE_PIG = Identifier.ofVanilla("textures/entity/pig/temperate_pig.png");
    private static final Identifier TNT_SIDE = Identifier.ofVanilla("textures/block/tnt_side.png");
    private static final Identifier TNT_TOP = Identifier.ofVanilla("textures/block/tnt_top.png");
    private static final Identifier TNT_BOTTOM = Identifier.ofVanilla("textures/block/tnt_bottom.png");
    private static final Identifier WHITE_WOOL = Identifier.ofVanilla("textures/block/white_wool.png");
    private static final Identifier MAGENTA_WOOL = Identifier.ofVanilla("textures/block/magenta_wool.png");
    private static final Identifier GOLD_BLOCK = Identifier.ofVanilla("textures/block/gold_block.png");
    private static final Identifier YELLOW_WOOL = Identifier.ofVanilla("textures/block/yellow_wool.png");
    private static final Identifier SPRUCE_PLANKS = Identifier.ofVanilla("textures/block/spruce_planks.png");
    private static final Identifier BLACK_WOOL = Identifier.ofVanilla("textures/block/black_wool.png");
    private static final Identifier IRON_BLOCK = Identifier.ofVanilla("textures/block/iron_block.png");
    private static final Identifier ORANGE_WOOL = Identifier.ofVanilla("textures/block/orange_wool.png");
    private static final Identifier GREEN_WOOL = Identifier.ofVanilla("textures/block/green_wool.png");
    private static final Identifier CASH = Identifier.of("client", "textures/particles/cash.png");
    private static final Identifier ACACIA_PLANKS = Identifier.ofVanilla("textures/block/acacia_planks.png");
    private static final Identifier NETHERITE_BLOCK = Identifier.ofVanilla("textures/block/netherite_block.png");
    private static final Identifier BLACK_CONCRETE = Identifier.ofVanilla("textures/block/black_concrete.png");
    private static final Identifier TINTED_GLASS = Identifier.ofVanilla("textures/block/tinted_glass.png");
    private static final Identifier GOLD_BLOCK_2 = Identifier.ofVanilla("textures/block/gold_block.png");
    private static final Identifier SEA_LANTERN = Identifier.ofVanilla("textures/block/sea_lantern.png");
    private static final Identifier REDSTONE_BLOCK = Identifier.ofVanilla("textures/block/redstone_block.png");
    private static final float FLOAT_VALUE_6 = 5.0F;
    private static final int INT_VALUE = 8;
    private static final float FLOAT_VALUE_7 = 8.0F;
    private static final float FLOAT_VALUE_8 = 12.0F;
    private static final float FLOAT_VALUE_9 = 0.7F;
    private static final float FLOAT_VALUE_10 = -0.55F;
    private static final float FLOAT_VALUE_11 = 0.0625F;
    private static final int INT_VALUE_2 = -1;
    private static final int INT_VALUE_3 = 1889947135;
    private static final float FLOAT_VALUE_12 = 0.55F;
    private static final float FLOAT_VALUE_13 = (float) (Math.PI / 6);
    private static final float FLOAT_VALUE_14 = -0.7F;
    private static final float FLOAT_VALUE_15 = 12.4F;
    private static final float FLOAT_VALUE_16 = 24.0F;
    private static final float[] FLOAT_VALUES = new float[]{0.0F, 1.0F, 1.0F, 0.0F};
    private static final float[] FLOAT_VALUES_2 = new float[]{0.0F, 0.0F, 1.0F, 1.0F};
    private static final int[][] INT_VALUES = new int[][]{{0, 4, 6, 2}, {1, 3, 7, 5}, {0, 1, 5, 4}, {2, 6, 7, 3}, {0, 2, 3, 1}, {4, 5, 7, 6}};
    private static final float[][] FLOAT_VALUES_3 = new float[][]{
        {-1.0F, 0.0F, 0.0F}, {1.0F, 0.0F, 0.0F}, {0.0F, -1.0F, 0.0F}, {0.0F, 1.0F, 0.0F}, {0.0F, 0.0F, -1.0F}, {0.0F, 0.0F, 1.0F}
    };
    private static LoadedEntityModels loadedEntityModels;
    private static ModelPart child;
    private static ModelPart modelPart;
    private static ModelPart child2;
    private static ModelPart child3;
    private static ModelPart child4;
    private static ModelPart child5;
    private static ModelPart child6;
    private static ModelPart modelPart2;
    private static ModelPart child7;
    private static ModelPart child8;
    private static ModelPart child9;
    private static ModelPart child10;
    private static ModelPart child11;

    private EmotePropRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> featureRendererContext) {
        super(featureRendererContext);
    }

    public static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((LivingEntityFeatureRendererRegistrationCallback)(entityType, livingEntityRenderer, registrationHelper, context) -> {
            if (livingEntityRenderer instanceof PlayerEntityRenderer playerEntityRenderer) {
                registrationHelper.register(new EmotePropRenderer(playerEntityRenderer));
            }
        });
    }

    public void render(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var3, PlayerEntityRenderState playerEntityRenderState, float var5, float var6) {
        if (playerEntityRenderState instanceof EmoteState emoteState && emoteState.getStampedEmote() != null) {
            EmoteProp prop = emoteState.getStampedEmote().getProp();
            if (prop != EmoteProp.NONE) {
                float stampedTime = emoteState.getStampedTime();
                float stampedWeight = emoteState.getStampedWeight();
                matrices.push();
                ((PlayerEntityModel)this.getContextModel()).getRootPart().applyTransform(matrices);
                switch (prop) {
                    case BROOM:
                        renderBroom(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                        break;
                    case HOBBY_HORSE:
                        renderHobbyHorse(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                        break;
                    case BEAR:
                        renderBear(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                        break;
                    case TNT:
                        renderTnt(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                        break;
                    case CARPET:
                        renderCarpet(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                        break;
                    case GUITAR:
                        renderGuitar(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                        break;
                    case PIG:
                        renderPig(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                        break;
                    case CASH:
                        renderCash(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                        break;
                    case AK47:
                        renderAk47(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                        break;
                    case MAYBACH:
                        renderMaybach(matrices, orderedRenderCommandQueue, var3, stampedTime, stampedWeight);
                    case NONE:
                }

                matrices.pop();
            }
        }
    }

    private static void renderBroom(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        float f = -22.0F;
        matrices.push();
        matrices.translate(0.0F, 0.71875F, 0.0F);
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(DARK_OAK_LOG), -0.8F, -0.8F, f, 0.8F, 0.8F, 13.0F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(PURPLE_WOOL), -1.6F, -1.6F, 11.0F, 1.6F, 1.6F, 13.5F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(HAY_BLOCK_SIDE), -2.6F, -2.6F, 13.5F, 2.6F, 2.6F, 24.0F, -1, var2);
        matrices.translate(0.0F, 0.0F, (f - 1.2F) * 0.0625F);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(stampedTime * 3.0F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(stampedTime * 2.0F));
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(AMETHYST_BLOCK), -1.2F, -1.2F, -1.2F, 1.2F, 1.2F, 1.2F, -1, 15728880);
        float f1 = 2.2F + MathHelper.sin((double)(stampedTime * 6.0F)) * 0.4F;
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityTranslucent(AMETHYST_BLOCK), -f1, -f1, -f1, f1, f1, f1, 1889947135, 15728880);
        matrices.pop();
    }

    private static void renderHobbyHorse(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        ensureModels();
        matrices.push();
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);
        matrices.push();
        matrices.translate(0.0F, 0.8125F, -0.15625F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(-0.7F));
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(DARK_OAK_LOG), -0.7F, -0.7F, -12.4F, 0.7F, 0.7F, 12.4F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(PINK_WOOL), -1.2F, -1.2F, -12.4F, 1.2F, 1.2F, -10.599999F, -1, var2);
        matrices.pop();
        matrices.translate(0.0F, 0.125F, -0.75F);
        matrices.scale(0.55F, 0.55F, 0.55F);
        child.pitch = (float) (Math.PI / 6) + EmoteTiming.horseNod(stampedTime);
        orderedRenderCommandQueue.submitModelPart(child, matrices, RenderLayers.entityCutoutNoCull(HORSE_WHITE), var2, OverlayTexture.DEFAULT_UV, null);
        matrices.pop();
    }

    private static void renderBear(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        ensureModels();
        float pitch = MathHelper.sin((double)EmoteTiming.bearStride(stampedTime)) * 0.55F * EmoteTiming.bearWalking(stampedTime);
        float f1 = EmoteTiming.bearRear(stampedTime);
        child3.pitch = pitch;
        child4.pitch = -pitch;
        child5.pitch = -pitch - 0.9F * f1;
        child6.pitch = pitch - 0.9F * f1;
        child2.pitch = -0.4F * f1;
        child2.yaw = MathHelper.sin((double)(stampedTime * 1.3F)) * 0.25F * (1.0F - f1);
        matrices.push();
        matrices.translate(0.0F, 1.9375F, 0.0F);
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);
        matrices.translate(0.0F, -1.5F, 0.0F);
        orderedRenderCommandQueue.submitModelPart(modelPart, matrices, RenderLayers.entityCutoutNoCull(POLARBEAR), var2, OverlayTexture.DEFAULT_UV, null);
        matrices.pop();
    }

    private static void renderTnt(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        if (EmoteTiming.tntVisible(stampedTime)) {
            float f = 5.0F;
            float f1 = f + 0.02F;
            matrices.push();
            matrices.translate(0.0F, 1.125F, 0.0F);
            matrices.scale(stampedWeight, stampedWeight, stampedWeight);
            submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(TNT_SIDE), -f, -f, -f, f, f, f, -1, var2);
            submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(TNT_TOP), -f1, -f1, -f1, f1, 0.04F - f1, f1, -1, var2);
            submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(TNT_BOTTOM), -f1, f1 - 0.04F, -f1, f1, f1, f1, -1, var2);
            float alpha = EmoteTiming.tntFlash(stampedTime);
            if (alpha > 0.0F) {
                float f3 = f + 0.1F;
                submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityTranslucent(WHITE_WOOL), -f3, -f3, -f3, f3, f3, f3, ColorUtil.replAlpha(-1, alpha), 15728880);
            }

            matrices.pop();
        }
    }

    private static void renderGuitar(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        matrices.push();
        matrices.translate(0.0F, 0.6875F, -0.2625F);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(-0.55F - EmoteTiming.guitarLift(stampedTime)));
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);
        RenderLayer renderLayer = RenderLayers.entityCutoutNoCull(SPRUCE_PLANKS);
        RenderLayer renderLayer2 = RenderLayers.entityCutoutNoCull(BLACK_WOOL);
        RenderLayer renderLayer3 = RenderLayers.entityCutoutNoCull(IRON_BLOCK);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer, -4.5F, -3.5F, -1.2F, 3.5F, 3.5F, 1.2F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer, -6.5F, -2.5F, -1.1F, -4.5F, 2.5F, 1.1F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer2, 0.2F, -1.0F, -1.35F, 2.2F, 1.0F, -1.2F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(DARK_OAK_LOG), 3.5F, -0.8F, -0.6F, 15.0F, 0.8F, 0.6F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer2, 15.0F, -1.3F, -0.7F, 18.0F, 1.3F, 0.7F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer3, -3.0F, -0.45F, -1.4F, 3.5F, 0.45F, -1.25F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer3, 3.5F, -0.45F, -0.75F, 15.0F, 0.45F, -0.62F, -1, var2);
        matrices.pop();
    }

    private static float waveAngle(float stampedTime, int var1) {
        return MathHelper.sin((double)(stampedTime * 5.0F - (float)var1 * 0.9F)) * 0.9F;
    }

    private static void putCuboid(Entry entry, VertexConsumer consumer, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9) {
        for (int i = 0; i < INT_VALUES.length; i++) {
            int[] aint = INT_VALUES[i];
            float[] afloat = FLOAT_VALUES_3[i];

            for (int j = 0; j < aint.length; j++) {
                int k = aint[j];
                consumer.vertex(entry, (k & 1) == 0 ? var2 : var5, (k & 2) == 0 ? var3 : var6, (k & 4) == 0 ? var4 : var7)
                    .color(var8)
                    .texture(FLOAT_VALUES[j], FLOAT_VALUES_2[j])
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(var9)
                    .normal(entry, afloat[0], afloat[1], afloat[2]);
            }
        }
    }

    private static void submitCuboid(
        OrderedRenderCommandQueue orderedRenderCommandQueue, MatrixStack matrices, RenderLayer renderLayer, float var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10
    ) {
        orderedRenderCommandQueue.submitCustom(
            matrices,
            renderLayer,
            (entry, consumer) -> putCuboid(
                    entry, consumer, var3 * 0.0625F, var4 * 0.0625F, var5 * 0.0625F, var6 * 0.0625F, var7 * 0.0625F, var8 * 0.0625F, var9, var10
                )
        );
    }

    private static void renderCarpet(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        float f = 3.0F;
        float f1 = waveAngle(stampedTime, 0);
        float f2 = waveAngle(stampedTime, 7);
        matrices.push();
        matrices.translate(0.0F, 0.84375F, 0.0F);
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);
        orderedRenderCommandQueue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(MAGENTA_WOOL), (entry, consumer) -> {
            for (int i = 0; i < 8; i++) {
                float f3 = waveAngle(stampedTime, i);
                float f4 = -12.0F + (float)i * f;
                putCuboid(entry, consumer, -0.5F, f3 * 0.0625F, (f4 - 0.15F) * 0.0625F, 0.5F, (f3 + 0.7F) * 0.0625F, (f4 + f + 0.15F) * 0.0625F, -1, var2);
            }
        });
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(GOLD_BLOCK), -8.0F, f1 - 0.05F, -12.6F, 8.0F, f1 + 0.7F + 0.05F, -12.0F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(GOLD_BLOCK), -8.0F, f2 - 0.05F, 12.0F, 8.0F, f2 + 0.7F + 0.05F, 12.6F, -1, var2);
        orderedRenderCommandQueue.submitCustom(
            matrices,
            RenderLayers.entityCutoutNoCull(YELLOW_WOOL),
            (entry, consumer) -> {
                for (int i = 0; i < 4; i++) {
                    float f3 = (i & 1) == 0 ? -7.5F : 7.5F;
                    boolean flag = (i & 2) == 0;
                    float f4 = flag ? -12.3F : 12.3F;
                    float f5 = (flag ? f1 : f2) + 0.7F;
                    float f6 = MathHelper.sin((double)(stampedTime * 7.0F + (float)i)) * 0.4F;
                    putCuboid(
                        entry,
                        consumer,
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
        matrices.pop();
    }

    private static void renderCash(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        RenderLayer renderLayer = RenderLayers.entityCutoutNoCull(CASH);
        float sin = MathHelper.sin((double)(stampedTime * 9.5F));
        matrices.push();
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            matrices.push();
            matrices.translate((float)b0 * 5.2F * 0.0625F, 0.45F, -0.53125F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float)b0 * 0.45F + sin * 0.25F));

            for (int j = -2; j <= 2; j++) {
                matrices.push();
                matrices.multiply(RotationAxis.POSITIVE_Z.rotation((float)j * 0.24F));
                submitCuboid(orderedRenderCommandQueue, matrices, renderLayer, -2.6F, -1.2F, -0.15F, 2.6F, 1.2F, 0.15F, -1, Math.max(var2, 7864440));
                matrices.pop();
            }

            matrices.pop();
        }

        matrices.pop();
    }

    private static void renderPig(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        ensureModels();
        float f = EmoteTiming.pigStride(stampedTime);
        float pitch = MathHelper.sin((double)f) * 0.8F * Math.max(0.25F, EmoteTiming.pigRunning(stampedTime));
        child8.pitch = pitch;
        child9.pitch = -pitch;
        child10.pitch = -pitch;
        child11.pitch = pitch;
        child7.pitch = MathHelper.sin((double)(f * 2.0F)) * 0.08F;
        matrices.push();
        matrices.translate(0.0F, 1.65625F, 0.0F);
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);
        matrices.translate(0.0F, -1.5F, 0.0F);
        orderedRenderCommandQueue.submitModelPart(modelPart2, matrices, RenderLayers.entityCutoutNoCull(TEMPERATE_PIG), var2, OverlayTexture.DEFAULT_UV, null);
        matrices.pop();
        matrices.push();
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(DARK_OAK_LOG), -5.6F, 1.6F, -22.0F, -4.4F, 2.6F, -9.5F, -1, var2);
        matrices.translate(-0.3125F, 0.1625F, -1.35F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(MathHelper.sin((double)(stampedTime * 8.0F)) * 0.3F));
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(WHITE_WOOL), -0.1F, 0.0F, -0.1F, 0.1F, 4.0F, 0.1F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(GREEN_WOOL), -0.6F, 4.0F, -0.6F, 0.6F, 5.0F, 0.6F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(ORANGE_WOOL), -0.9F, 5.0F, -0.9F, 0.9F, 8.0F, 0.9F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(ORANGE_WOOL), -0.5F, 8.0F, -0.5F, 0.5F, 9.5F, 0.5F, -1, var2);
        matrices.pop();
    }

    private static void renderAk47(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        float sin = Math.max(0.0F, MathHelper.sin((double)(stampedTime * 32.0F)));
        float f1 = MathHelper.sin((double)(stampedTime * 2.6F)) * 0.35F;
        RenderLayer renderLayer = RenderLayers.entityCutoutNoCull(ACACIA_PLANKS);
        RenderLayer renderLayer2 = RenderLayers.entityCutoutNoCull(NETHERITE_BLOCK);
        matrices.push();
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);
        matrices.translate(-0.325F, 0.3875F, (-7.0F + sin * 1.4F) * 0.0625F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(f1));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(sin * 0.08F));
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer2, -0.9F, -1.4F, -6.5F, 0.9F, 1.0F, 3.0F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer2, -0.45F, -0.55F, -15.0F, 0.45F, 0.35F, -6.5F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer, -0.65F, -0.25F, -11.0F, 0.65F, 0.75F, -6.5F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer, -0.7F, -1.3F, 3.0F, 0.7F, 0.8F, 9.5F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer, -0.55F, 0.8F, -0.8F, 0.55F, 3.8F, 1.2F, -1, var2);
        matrices.push();
        matrices.translate(0.0F, 0.075F, -0.28125F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(-0.32F));
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer2, -0.55F, 0.0F, -1.2F, 0.55F, 5.2F, 1.1F, -1, var2);
        matrices.pop();
        if (sin > 0.6F) {
            submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityTranslucent(GOLD_BLOCK_2), -1.6F, -1.6F, -18.5F, 1.6F, 1.2F, -14.8F, -855659998, 15728880);
        }

        matrices.pop();
    }

    private static void renderMaybach(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, float stampedTime, float stampedWeight) {
        float f = Math.abs(MathHelper.sin((double)(stampedTime * 6.0F))) * 1.1F;
        RenderLayer renderLayer = RenderLayers.entityCutoutNoCull(BLACK_CONCRETE);
        RenderLayer renderLayer2 = RenderLayers.entityTranslucent(TINTED_GLASS);
        RenderLayer renderLayer3 = RenderLayers.entityCutoutNoCull(GOLD_BLOCK_2);
        matrices.push();
        matrices.scale(stampedWeight, stampedWeight, stampedWeight);
        matrices.translate(0.0F, (19.0F - f * 0.5F) * 0.0625F, 0.0F);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer, -11.5F, -3.5F, -22.0F, 11.5F, 3.2F, 22.0F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer3, -11.7F, -0.8F, -22.2F, 11.7F, 0.0F, 22.2F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer2, -9.8F, -8.5F, -9.0F, 9.8F, -3.5F, 12.0F, -1191182337, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, renderLayer3, -5.5F, -2.0F, -22.5F, 5.5F, 2.2F, -21.8F, -1, var2);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(SEA_LANTERN), -10.5F, -2.2F, -22.6F, -6.5F, -0.5F, -21.8F, -1, 15728880);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(SEA_LANTERN), 6.5F, -2.2F, -22.6F, 10.5F, -0.5F, -21.8F, -1, 15728880);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(REDSTONE_BLOCK), -10.5F, -2.2F, 21.8F, -6.0F, -0.6F, 22.5F, -1, 15728880);
        submitCuboid(orderedRenderCommandQueue, matrices, RenderLayers.entityCutoutNoCull(REDSTONE_BLOCK), 6.0F, -2.2F, 21.8F, 10.5F, -0.6F, 22.5F, -1, 15728880);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            for (int b1 = -1; b1 <= 1; b1 += 2) {
                float f1 = (float)b0 * 11.4F;
                float f2 = (float)b1 * 13.5F;
                submitCuboid(orderedRenderCommandQueue, matrices, renderLayer, f1 - 1.4F, 0.5F, f2 - 3.6F, f1 + 1.4F, 6.2F, f2 + 3.6F, -1, var2);
                submitCuboid(orderedRenderCommandQueue, matrices, renderLayer3, f1 - 1.6F, 1.9F, f2 - 2.1F, f1 + 1.6F, 4.8F, f2 + 2.1F, -1, var2);
            }
        }

        matrices.pop();
    }

    private static void ensureModels() {
        LoadedEntityModels loadedEntityModels2 = MinecraftClient.getInstance().getLoadedEntityModels();
        if (loadedEntityModels2 != loadedEntityModels) {
            loadedEntityModels = loadedEntityModels2;
            child = loadedEntityModels2.getModelPart(EntityModelLayers.HORSE).getChild("head_parts");
            child.originX = 0.0F;
            child.originY = 0.0F;
            child.originZ = 0.0F;
            modelPart = loadedEntityModels2.getModelPart(EntityModelLayers.POLAR_BEAR);
            child2 = modelPart.getChild("head");
            child3 = modelPart.getChild("right_hind_leg");
            child4 = modelPart.getChild("left_hind_leg");
            child5 = modelPart.getChild("right_front_leg");
            child6 = modelPart.getChild("left_front_leg");
            modelPart2 = loadedEntityModels2.getModelPart(EntityModelLayers.PIG);
            child7 = modelPart2.getChild("head");
            child8 = modelPart2.getChild("right_hind_leg");
            child9 = modelPart2.getChild("left_hind_leg");
            child10 = modelPart2.getChild("right_front_leg");
            child11 = modelPart2.getChild("left_front_leg");
        }
    }
}
