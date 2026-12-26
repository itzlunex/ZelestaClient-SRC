package zelesta.topka.features.cosmetic;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import zelesta.topka.features.cosmetic.geo.GeoModel;
import zelesta.topka.features.cosmetic.geo.GeoRenderer;
import zelesta.topka.features.cosmetic.hats.HeadFit;
import zelesta.topka.features.cosmetic.wings.WingCosmetic;
import zelesta.topka.features.module.impl.render.Capes;
import zelesta.topka.features.module.impl.render.Emotes;

@Environment(EnvType.CLIENT)
public final class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public static final float BODY_ATTACH_Y = -0.3F;
    private static final float FLOAT_VALUE = 0.078125F;
    private static final float FLOAT_VALUE_2 = 0.1375F;
    private static final float FLOAT_VALUE_3 = 0.03125F;
    private static final float FLOAT_VALUE_4 = 0.5F;
    public static final float SKIN_FEET_Y = -1.375F;
    private static final GeoRenderer GEO_RENDERER = new GeoRenderer();
    private static final SkinPose SKIN_POSE = new SkinPose();
    private static final float FLOAT_VALUE_5 = 0.1F;
    private static final CapeMesh CAPE_MESH = new CapeMesh();
    private static final BufferAllocator BUFFER_ALLOCATOR = new BufferAllocator(8192);
    private static RenderLayer layer;
    private static TextureStrip strip;
    private static boolean flag;
    private static int intValue;

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> featureRendererContext) {
        super(featureRendererContext);
    }

    public static boolean hidesVanillaModel(Object object) {
        if (object instanceof PlayerEntityRenderState playerEntityRenderState
            && cosmeticOwner(playerEntityRenderState) != null
            && CosmeticsManager.equipped(CosmeticSlot.SKINS) != null) {
            return true;
        }

        return false;
    }

    public static AbstractClientPlayerEntity cosmeticOwner(PlayerEntityRenderState playerEntityRenderState) {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world != null
                && client.player != null
                && playerEntityRenderState.id == client.player.getId()
                && !client.player.isInvisible()
                && !Emotes.isPlaying()
            ? client.player
            : null;
    }

    public void render(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var3, PlayerEntityRenderState playerEntityRenderState, float var5, float var6) {
        AbstractClientPlayerEntity player = cosmeticOwner(playerEntityRenderState);
        if (player != null) {
            PlayerEntityModel contextModel = (PlayerEntityModel)this.getContextModel();
            SkinCosmetic skinCosmetic = CosmeticsManager.equipped(CosmeticSlot.SKINS);
            Cosmetic cosmetic = CosmeticsManager.equipped(CosmeticSlot.HATS);
            if (skinCosmetic != null) {
                submitSkin(skinCosmetic, cosmetic, matrices, orderedRenderCommandQueue, var3, contextModel, player);
            }

            WingCosmetic wingCosmetic = CosmeticsManager.equipped(CosmeticSlot.WINGS);
            if (wingCosmetic != null) {
                submitAttached(wingCosmetic.model, contextModel.body, -0.3F, 0.0F, matrices, orderedRenderCommandQueue, var3, player);
            }

            BackpackCosmetic backpackCosmetic = CosmeticsManager.equipped(CosmeticSlot.BACKPACKS);
            if (backpackCosmetic != null) {
                ItemStack equippedStack = player.getEquippedStack(EquipmentSlot.CHEST);
                if (!equippedStack.contains(DataComponentTypes.GLIDER)) {
                    EquippableComponent equippableComponent = (EquippableComponent)equippedStack.get(DataComponentTypes.EQUIPPABLE);
                    float f = equippableComponent != null && equippableComponent.slot() == EquipmentSlot.CHEST ? 0.078125F : 0.0F;
                    if (wingCosmetic != null) {
                        f = Math.max(f, 0.1375F);
                    }

                    submitAttached(backpackCosmetic.model, contextModel.body, -0.3F, f, matrices, orderedRenderCommandQueue, var3, player);
                }
            }

            if (cosmetic != null && skinCosmetic == null) {
                float f1 = player.getEquippedStack(EquipmentSlot.HEAD).isEmpty() ? 0.0F : 0.03125F;
                submitAttached(cosmetic.model, contextModel.head, f1, 0.0F, matrices, orderedRenderCommandQueue, var3, player);
            }
        }
    }

    public static void drawCapeOverOutlines(Matrix4f matrix) {
        RenderLayer layer2 = layer;
        layer = null;
        if (layer2 != null) {
            Immediate consumers = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR);
            Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
            modelViewStack.pushMatrix().mul(matrix);
            emitCape(flag, strip, consumers.getBuffer(layer2), intValue);
            consumers.draw();
            modelViewStack.popMatrix();
        }
    }

    private static void submitHeadModel(CosmeticModel model, float var1, float var2, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var5, AbstractClientPlayerEntity player) {
        matrices.push();
        matrices.translate(model.offsetX, model.offsetY + var1, model.offsetZ + var2);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(model.rotationY));
        matrices.scale(model.scale, model.scale, model.scale);
        orderedRenderCommandQueue.submitCustom(matrices, RenderLayers.entityTranslucent(model.texture), (entry, consumer) -> {
            GeoModel model2 = model.pose(player);
            if (model2 != null) {
                GEO_RENDERER.render(model2, entry, consumer, var5, 1.0F, 1.0F, 1.0F, 1.0F, model.strip.vScale(), model.strip.vOffset());
            }
        });
        matrices.pop();
    }

    private static void submitAttached(CosmeticModel model, ModelPart body, float var2, float var3, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var6, AbstractClientPlayerEntity player) {
        matrices.push();
        applyPartTransform(matrices, body);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        submitHeadModel(model, var2, var3, matrices, orderedRenderCommandQueue, var6, player);
        matrices.pop();
    }

    private static void applyPartTransform(MatrixStack matrices, ModelPart body) {
        matrices.translate(body.originX / 16.0F, body.originY / 16.0F, body.originZ / 16.0F);
        if (body.roll != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(body.roll));
        }

        if (body.yaw != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(body.yaw));
        }

        if (body.pitch != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(body.pitch));
        }
    }

    public static boolean renderCape(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var2, PlayerEntityRenderState playerEntityRenderState, PlayerEntityModel contextModel) {
        AbstractClientPlayerEntity player = cosmeticOwner(playerEntityRenderState);
        if (player == null) {
            return false;
        } else {
            CapeCosmetic capeCosmetic = CosmeticsManager.equipped(CosmeticSlot.CAPES);
            if (capeCosmetic != null) {
                return submitCape(
                    matrices,
                    orderedRenderCommandQueue,
                    var2,
                    playerEntityRenderState,
                    contextModel,
                    player,
                    capeCosmetic.layer(),
                    capeCosmetic.outlineLayer(),
                    capeCosmetic.strip,
                    capeCosmetic.shaderLayer != null
                );
            } else {
                Capes capes = Capes.get();
                Identifier animatedCape = capes == null ? null : capes.animatedCape();
                if (animatedCape == null) {
                    return false;
                } else {
                    RenderLayer outlineLayer = RenderLayers.entityTranslucent(animatedCape);
                    return submitCape(matrices, orderedRenderCommandQueue, var2, playerEntityRenderState, contextModel, player, outlineLayer, outlineLayer, TextureStrip.STATIC, false);
                }
            }
        }
    }

    private static void emitCape(boolean var0, TextureStrip strip, VertexConsumer buffer, int var3) {
        if (var0) {
            CAPE_MESH.emitShape(buffer);
        } else {
            CAPE_MESH.emitTextured(buffer, var3, strip);
        }
    }

    private static void submitSkin(SkinCosmetic skinCosmetic, Cosmetic cosmetic, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var4, PlayerEntityModel contextModel, AbstractClientPlayerEntity player) {
        GeoModel model = skinCosmetic.model();
        if (model != null) {
            skinCosmetic.pose(model, SkinCosmetic.captureLimbs(contextModel), SKIN_POSE, player);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            matrices.translate(0.0F, -1.375F, 0.0F);
            orderedRenderCommandQueue.submitCustom(
                matrices, RenderLayers.entityTranslucent(skinCosmetic.texture), (entry, consumer) -> GEO_RENDERER.render(model, entry, consumer, var4, 1.0F, 1.0F, 1.0F, 1.0F)
            );
            HeadFit headFit = skinCosmetic.headFit();
            if (cosmetic != null && headFit != null) {
                GEO_RENDERER.applyBoneChain(matrices, skinCosmetic.headBone());
                matrices.translate(headFit.centerX(), headFit.topY(), headFit.centerZ());
                matrices.scale(headFit.scale(), headFit.scale(), headFit.scale());
                submitHeadModel(cosmetic.model, -0.5F, 0.0F, matrices, orderedRenderCommandQueue, var4, player);
            }

            matrices.pop();
        }
    }

    private static boolean submitCape(
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int var2,
        PlayerEntityRenderState playerEntityRenderState,
        PlayerEntityModel contextModel,
        AbstractClientPlayerEntity player,
        RenderLayer layer2,
        RenderLayer outlineLayer,
        TextureStrip strip2,
        boolean var9
    ) {
        ItemStack equippedStack = player.getEquippedStack(EquipmentSlot.CHEST);
        if (equippedStack.contains(DataComponentTypes.GLIDER)) {
            return false;
        } else {
            CapeSimulation simulation = CosmeticsManager.capePhysics().simulation();
            float tickProgress = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
            boolean isSubmergedInWater = player.isSubmergedInWater();
            matrices.push();
            contextModel.getRootPart().applyTransform(matrices);
            contextModel.body.applyTransform(matrices);
            if (!equippedStack.isEmpty()) {
                matrices.translate(0.0F, 0.0F, 0.1F);
            }

            int outlineColor = playerEntityRenderState.outlineColor;
            orderedRenderCommandQueue.submitCustom(matrices, layer2, (entry, buffer) -> {
                CAPE_MESH.buildSegments(entry.getPositionMatrix(), simulation, tickProgress, isSubmergedInWater);
                emitCape(var9, strip2, buffer, var2);
                if (outlineColor != 0) {
                    OutlineVertexConsumerProvider outlineVertexConsumers = MinecraftClient.getInstance().getBufferBuilders().getOutlineVertexConsumers();
                    outlineVertexConsumers.setColor(outlineColor);
                    CAPE_MESH.emitTextured(outlineVertexConsumers.getBuffer(outlineLayer), var2, strip2);
                    layer = layer2;
                    strip = strip2;
                    flag = var9;
                    intValue = var2;
                }
            });
            matrices.pop();
            return true;
        }
    }
}
