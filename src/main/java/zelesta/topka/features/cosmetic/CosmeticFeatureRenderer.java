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
    private static RenderLayer renderLayer;
    private static TextureStrip textureStrip;
    private static boolean flag;
    private static int intValue;

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> var1) {
        super(var1);
    }

    public static boolean hidesVanillaModel(Object var0) {
        if (var0 instanceof PlayerEntityRenderState playerentityrenderstate
            && cosmeticOwner(playerentityrenderstate) != null
            && CosmeticsManager.equipped(CosmeticSlot.SKINS) != null) {
            return true;
        }

        return false;
    }

    public static AbstractClientPlayerEntity cosmeticOwner(PlayerEntityRenderState var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return minecraftclient.world != null
                && minecraftclient.player != null
                && var0.id == minecraftclient.player.getId()
                && !minecraftclient.player.isInvisible()
                && !Emotes.isPlaying()
            ? minecraftclient.player
            : null;
    }

    public void render(MatrixStack var1, OrderedRenderCommandQueue var2, int var3, PlayerEntityRenderState var4, float var5, float var6) {
        AbstractClientPlayerEntity abstractclientplayerentity = cosmeticOwner(var4);
        if (abstractclientplayerentity != null) {
            PlayerEntityModel playerentitymodel = (PlayerEntityModel)this.getContextModel();
            SkinCosmetic skincosmetic = CosmeticsManager.equipped(CosmeticSlot.SKINS);
            Cosmetic cosmetic = CosmeticsManager.equipped(CosmeticSlot.HATS);
            if (skincosmetic != null) {
                priv_abj(skincosmetic, cosmetic, var1, var2, var3, playerentitymodel, abstractclientplayerentity);
            }

            WingCosmetic wingcosmetic = CosmeticsManager.equipped(CosmeticSlot.WINGS);
            if (wingcosmetic != null) {
                priv_cbj(wingcosmetic.model, playerentitymodel.body, -0.3F, 0.0F, var1, var2, var3, abstractclientplayerentity);
            }

            BackpackCosmetic backpackcosmetic = CosmeticsManager.equipped(CosmeticSlot.BACKPACKS);
            if (backpackcosmetic != null) {
                ItemStack itemstack = abstractclientplayerentity.getEquippedStack(EquipmentSlot.CHEST);
                if (!itemstack.contains(DataComponentTypes.GLIDER)) {
                    EquippableComponent equippablecomponent = (EquippableComponent)itemstack.get(DataComponentTypes.EQUIPPABLE);
                    float f = equippablecomponent != null && equippablecomponent.slot() == EquipmentSlot.CHEST ? 0.078125F : 0.0F;
                    if (wingcosmetic != null) {
                        f = Math.max(f, 0.1375F);
                    }

                    priv_cbj(backpackcosmetic.model, playerentitymodel.body, -0.3F, f, var1, var2, var3, abstractclientplayerentity);
                }
            }

            if (cosmetic != null && skincosmetic == null) {
                float f1 = abstractclientplayerentity.getEquippedStack(EquipmentSlot.HEAD).isEmpty() ? 0.0F : 0.03125F;
                priv_cbj(cosmetic.model, playerentitymodel.head, f1, 0.0F, var1, var2, var3, abstractclientplayerentity);
            }
        }
    }

    public static void drawCapeOverOutlines(Matrix4f var0) {
        RenderLayer renderlayer = renderLayer;
        renderLayer = null;
        if (renderlayer != null) {
            Immediate immediate = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR);
            Matrix4fStack matrix4fstack = RenderSystem.getModelViewStack();
            matrix4fstack.pushMatrix().mul(var0);
            priv_tbj(flag, textureStrip, immediate.getBuffer(renderlayer), intValue);
            immediate.draw();
            matrix4fstack.popMatrix();
        }
    }

    private static void priv_jbj(CosmeticModel var0, float var1, float var2, MatrixStack var3, OrderedRenderCommandQueue var4, int var5, AbstractClientPlayerEntity var6) {
        var3.push();
        var3.translate(var0.offsetX, var0.offsetY + var1, var0.offsetZ + var2);
        var3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var0.rotationY));
        var3.scale(var0.scale, var0.scale, var0.scale);
        var4.submitCustom(var3, RenderLayers.entityTranslucent(var0.texture), (var3x, var4x) -> {
            GeoModel geomodel = var0.pose(var6);
            if (geomodel != null) {
                GEO_RENDERER.render(geomodel, var3x, var4x, var5, 1.0F, 1.0F, 1.0F, 1.0F, var0.strip.vScale(), var0.strip.vOffset());
            }
        });
        var3.pop();
    }

    private static void priv_cbj(CosmeticModel var0, ModelPart var1, float var2, float var3, MatrixStack var4, OrderedRenderCommandQueue var5, int var6, AbstractClientPlayerEntity var7) {
        var4.push();
        priv_hbj(var4, var1);
        var4.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        priv_jbj(var0, var2, var3, var4, var5, var6, var7);
        var4.pop();
    }

    private static void priv_hbj(MatrixStack var0, ModelPart var1) {
        var0.translate(var1.originX / 16.0F, var1.originY / 16.0F, var1.originZ / 16.0F);
        if (var1.roll != 0.0F) {
            var0.multiply(RotationAxis.POSITIVE_Z.rotation(var1.roll));
        }

        if (var1.yaw != 0.0F) {
            var0.multiply(RotationAxis.POSITIVE_Y.rotation(var1.yaw));
        }

        if (var1.pitch != 0.0F) {
            var0.multiply(RotationAxis.POSITIVE_X.rotation(var1.pitch));
        }
    }

    public static boolean renderCape(MatrixStack var0, OrderedRenderCommandQueue var1, int var2, PlayerEntityRenderState var3, PlayerEntityModel var4) {
        AbstractClientPlayerEntity abstractclientplayerentity = cosmeticOwner(var3);
        if (abstractclientplayerentity == null) {
            return false;
        } else {
            CapeCosmetic capecosmetic = CosmeticsManager.equipped(CosmeticSlot.CAPES);
            if (capecosmetic != null) {
                return priv_bbj(
                    var0,
                    var1,
                    var2,
                    var3,
                    var4,
                    abstractclientplayerentity,
                    capecosmetic.layer(),
                    capecosmetic.outlineLayer(),
                    capecosmetic.strip,
                    capecosmetic.shaderLayer != null
                );
            } else {
                Capes capes = Capes.get();
                Identifier identifier = capes == null ? null : capes.animatedCape();
                if (identifier == null) {
                    return false;
                } else {
                    RenderLayer renderlayer = RenderLayers.entityTranslucent(identifier);
                    return priv_bbj(var0, var1, var2, var3, var4, abstractclientplayerentity, renderlayer, renderlayer, TextureStrip.STATIC, false);
                }
            }
        }
    }

    private static void priv_tbj(boolean var0, TextureStrip var1, VertexConsumer var2, int var3) {
        if (var0) {
            CAPE_MESH.emitShape(var2);
        } else {
            CAPE_MESH.emitTextured(var2, var3, var1);
        }
    }

    private static void priv_abj(SkinCosmetic var0, Cosmetic var1, MatrixStack var2, OrderedRenderCommandQueue var3, int var4, PlayerEntityModel var5, AbstractClientPlayerEntity var6) {
        GeoModel geomodel = var0.model();
        if (geomodel != null) {
            var0.pose(geomodel, SkinCosmetic.captureLimbs(var5), SKIN_POSE, var6);
            var2.push();
            var2.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            var2.translate(0.0F, -1.375F, 0.0F);
            var3.submitCustom(
                var2, RenderLayers.entityTranslucent(var0.texture), (var2x, var3x) -> GEO_RENDERER.render(geomodel, var2x, var3x, var4, 1.0F, 1.0F, 1.0F, 1.0F)
            );
            HeadFit headfit = var0.headFit();
            if (var1 != null && headfit != null) {
                GEO_RENDERER.applyBoneChain(var2, var0.headBone());
                var2.translate(headfit.centerX(), headfit.topY(), headfit.centerZ());
                var2.scale(headfit.scale(), headfit.scale(), headfit.scale());
                priv_jbj(var1.model, -0.5F, 0.0F, var2, var3, var4, var6);
            }

            var2.pop();
        }
    }

    private static boolean priv_bbj(
        MatrixStack var0,
        OrderedRenderCommandQueue var1,
        int var2,
        PlayerEntityRenderState var3,
        PlayerEntityModel var4,
        AbstractClientPlayerEntity var5,
        RenderLayer var6,
        RenderLayer var7,
        TextureStrip var8,
        boolean var9
    ) {
        ItemStack itemstack = var5.getEquippedStack(EquipmentSlot.CHEST);
        if (itemstack.contains(DataComponentTypes.GLIDER)) {
            return false;
        } else {
            CapeSimulation capesimulation = CosmeticsManager.capePhysics().simulation();
            float f = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
            boolean flagx = var5.isSubmergedInWater();
            var0.push();
            var4.getRootPart().applyTransform(var0);
            var4.body.applyTransform(var0);
            if (!itemstack.isEmpty()) {
                var0.translate(0.0F, 0.0F, 0.1F);
            }

            int i = var3.outlineColor;
            var1.submitCustom(var0, var6, (var9xx, var10x) -> {
                CAPE_MESH.buildSegments(var9xx.getPositionMatrix(), capesimulation, f, flagx);
                priv_tbj(var9, var8, var10x, var2);
                if (i != 0) {
                    OutlineVertexConsumerProvider outlinevertexconsumerprovider = MinecraftClient.getInstance().getBufferBuilders().getOutlineVertexConsumers();
                    outlinevertexconsumerprovider.setColor(i);
                    CAPE_MESH.emitTextured(outlinevertexconsumerprovider.getBuffer(var7), var2, var8);
                    renderLayer = var6;
                    textureStrip = var8;
                    flag = var9;
                    intValue = var2;
                }
            });
            var0.pop();
            return true;
        }
    }
}
