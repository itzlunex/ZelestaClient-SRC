package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.registry.RegistryKey;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.ItemRenderer2D;

@Environment(EnvType.CLIENT)
public final class SkinnedFigure implements IMinecraft {
    public static final float PX = 0.0625F;
    public static final int RIGHT_ARM = 0;
    public static final int LEFT_ARM = 1;
    public static final int RIGHT_LEG = 2;
    public static final int LEFT_LEG = 3;
    public static final int LIFT = 0;
    public static final int LEAN = 1;
    public static final int TWIST = 2;
    public static final int HEAD_PITCH = 3;
    public static final int HEAD_YAW = 4;
    public static final int POSE_SIZE = 17;
    private static final float FLOAT_VALUE = 64.0F;
    private static final float FLOAT_VALUE_2 = 32.0F;
    private static final int INT_VALUE = -7465964;
    private static final int INT_VALUE_2 = -10876406;
    private static final int INT_VALUE_3 = -1450037;

    private SkinnedFigure() {
    }

    public static int multiply(int var0, int var1) {
        int i = (var0 >>> 24) * (var1 >>> 24) / 255;
        int j = (var0 >> 16 & 0xFF) * (var1 >> 16 & 0xFF) / 255;
        int k = (var0 >> 8 & 0xFF) * (var1 >> 8 & 0xFF) / 255;
        int l = (var0 & 0xFF) * (var1 & 0xFF) / 255;
        return i << 24 | j << 16 | k << 8 | l;
    }

    public static void drawHeldItem(MatrixStack var0, Immediate var1, ItemStack var2, float var3, int var4, int var5) {
        if (!var2.isEmpty()) {
            Sprite sprite = ItemRenderer2D.getSpriteForStack(var2);
            if (sprite != null) {
                var0.push();
                var0.translate(0.0F, var3 - 1.0F, 1.0F);
                var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0F));
                Entry entry = var0.peek();
                VertexConsumer vertexconsumer = var1.getBuffer(RenderLayers.entityTranslucent(sprite.getAtlasId()));
                float f = -3.0F;
                float f1 = 11.0F;
                priv_fjm(vertexconsumer, entry, 0.0F, f, f, sprite.getMinU(), sprite.getMaxV(), var5, var4, 1.0F, 0.0F, 0.0F);
                priv_fjm(vertexconsumer, entry, 0.0F, f, f1, sprite.getMaxU(), sprite.getMaxV(), var5, var4, 1.0F, 0.0F, 0.0F);
                priv_fjm(vertexconsumer, entry, 0.0F, f1, f1, sprite.getMaxU(), sprite.getMinV(), var5, var4, 1.0F, 0.0F, 0.0F);
                priv_fjm(vertexconsumer, entry, 0.0F, f1, f, sprite.getMinU(), sprite.getMinV(), var5, var4, 1.0F, 0.0F, 0.0F);
                var0.pop();
            }
        }
    }

    public static void applyLimbTransform(MatrixStack var0, float[] var1, SkinnedFigure.Limb var2, boolean var3) {
        var0.translate(0.0F, 12.0F + var1[0], 0.0F);
        if (var2.isLeg()) {
            var0.translate(var2.isLeft() ? 2.0F : -2.0F, 0.0F, 0.0F);
            priv_ejm(var0, var1, var2.limbIndex());
            var0.translate(0.0F, -6.0F, 0.0F);
        } else {
            var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var1[2]));
            var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var1[1]));
            switch (var2) {
                case HEAD:
                    var0.translate(0.0F, 12.0F, 0.0F);
                    var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var1[4]));
                    var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var1[3]));
                    var0.translate(0.0F, 4.0F, 0.0F);
                    break;
                case BODY:
                    var0.translate(0.0F, 6.0F, 0.0F);
                    break;
                default:
                    float f = var2.isLeft() ? 1.0F : -1.0F;
                    var0.translate(f * 5.0F, 10.0F, 0.0F);
                    priv_ejm(var0, var1, var2.limbIndex());
                    var0.translate(f * (var3 ? 0.5F : 1.0F), -4.0F, 0.0F);
            }
        }
    }

    public static void drawFragment(
        MatrixStack var0, Immediate var1, SkinnedFigure.Data_kr var2, SkinnedFigure.Limb var3, float var4, float var5, int var6, int var7
    ) {
        Entry entry = var0.peek();
        int i = var3.width(var2.slim());
        VertexConsumer vertexconsumer = var1.getBuffer(priv_vjm(var2.skin()));
        priv_ojm(vertexconsumer, entry, i, var3.height, var3.depth, 0.0F, var3.skinU, var3.skinV, 64.0F, 64.0F, var4, var5, var7, var6);
        priv_ojm(vertexconsumer, entry, i, var3.height, var3.depth, var3.overlayInflate, var3.overlayU, var3.overlayV, 64.0F, 64.0F, var4, var5, var7, var6);

        for (SkinnedFigure.Armor skinnedfigure$armor : var2.armor().getOrDefault(var3, List.of())) {
            VertexConsumer vertexconsumer1 = var1.getBuffer(priv_vjm(skinnedfigure$armor.texture()));
            int j = multiply(skinnedfigure$armor.color(), var7);
            if (var3.isLeft()) {
                var0.push();
                var0.scale(-1.0F, 1.0F, 1.0F);
                priv_ojm(
                    vertexconsumer1,
                    var0.peek(),
                    var3.width,
                    var3.height,
                    var3.depth,
                    skinnedfigure$armor.inflate(),
                    var3.armorU,
                    var3.armorV,
                    64.0F,
                    32.0F,
                    var4,
                    var5,
                    j,
                    var6
                );
                var0.pop();
            } else {
                priv_ojm(
                    vertexconsumer1,
                    entry,
                    var3.width,
                    var3.height,
                    var3.depth,
                    skinnedfigure$armor.inflate(),
                    var3.armorU,
                    var3.armorV,
                    64.0F,
                    32.0F,
                    var4,
                    var5,
                    j,
                    var6
                );
            }
        }
    }

    public static void drawCutCaps(VertexConsumer var0, Matrix4f var1, SkinnedFigure.Limb var2, boolean var3, float var4, float var5, int var6) {
        float f = (var5 - var4) * (float)var2.height * 0.5F;
        if (var4 > 0.0F) {
            priv_ijm(var0, var1, var2, var3, -f - 0.01F, var6);
        }

        if (var5 < 1.0F) {
            priv_ijm(var0, var1, var2, var3, f + 0.01F, var6);
        }
    }

    public static float verticalHalfExtent(SkinnedFigure.Limb var0, boolean var1, float var2, float var3, Matrix4f var4) {
        float f = ((float)var0.width(var1) * 0.5F + 1.0F) * 0.0625F;
        float f1 = (var3 - var2) * (float)var0.height * 0.5F * 0.0625F;
        float f2 = ((float)var0.depth * 0.5F + 1.0F) * 0.0625F;
        return f * Math.abs(var4.m01()) + f1 * Math.abs(var4.m11()) + f2 * Math.abs(var4.m21());
    }

    private static void priv_ojm(
        VertexConsumer var0,
        Entry var1,
        int var2,
        int var3,
        int var4,
        float var5,
        int var6,
        int var7,
        float var8,
        float var9,
        float var10,
        float var11,
        int var12,
        int var13
    ) {
        float f = (float)var2 * 0.5F + var5;
        float f1 = (float)var4 * 0.5F + var5;
        float f2 = (var11 - var10) * (float)var3 * 0.5F;
        float f3 = f2 + (var11 >= 1.0F ? var5 : 0.0F);
        float f4 = -f2 - (var10 <= 0.0F ? var5 : 0.0F);
        float f5 = 1.0F / var8;
        float f6 = 1.0F / var9;
        float f7 = ((float)(var7 + var4) + (1.0F - var11) * (float)var3) * f6;
        float f8 = ((float)(var7 + var4) + (1.0F - var10) * (float)var3) * f6;
        float f9 = (float)var6 * f5;
        float f10 = (float)(var6 + var4) * f5;
        float f11 = (float)(var6 + var4 + var2) * f5;
        float f12 = (float)(var6 + var4 * 2 + var2) * f5;
        float f13 = (float)(var6 + var4 * 2 + var2 * 2) * f5;
        priv_gjm(var0, var1, -f, f3, f1, f, f3, f1, f, f4, f1, -f, f4, f1, f10, f7, f11, f8, var12, var13, 0.0F, 0.0F, 1.0F);
        priv_gjm(var0, var1, -f, f3, -f1, -f, f3, f1, -f, f4, f1, -f, f4, -f1, f9, f7, f10, f8, var12, var13, -1.0F, 0.0F, 0.0F);
        priv_gjm(var0, var1, f, f3, f1, f, f3, -f1, f, f4, -f1, f, f4, f1, f11, f7, f12, f8, var12, var13, 1.0F, 0.0F, 0.0F);
        priv_gjm(var0, var1, f, f3, -f1, -f, f3, -f1, -f, f4, -f1, f, f4, -f1, f12, f7, f13, f8, var12, var13, 0.0F, 0.0F, -1.0F);
        float f14 = (float)var7 * f6;
        float f15 = (float)(var7 + var4) * f6;
        if (var11 >= 1.0F) {
            priv_gjm(var0, var1, -f, f3, -f1, f, f3, -f1, f, f3, f1, -f, f3, f1, f10, f14, f11, f15, var12, var13, 0.0F, 1.0F, 0.0F);
        }

        if (var10 <= 0.0F) {
            priv_gjm(
                var0,
                var1,
                -f,
                f4,
                -f1,
                f,
                f4,
                -f1,
                f,
                f4,
                f1,
                -f,
                f4,
                f1,
                f11,
                f14,
                (float)(var6 + var4 + var2 * 2) * f5,
                f15,
                var12,
                var13,
                0.0F,
                -1.0F,
                0.0F
            );
        }
    }

    public static float[] lerpPose(float[] var0, float[] var1, float var2) {
        float[] afloat = new float[17];

        for (int i = 0; i < 17; i++) {
            afloat[i] = var0[i] + (var1[i] - var0[i]) * var2;
        }

        return afloat;
    }

    private static void priv_ujm(VertexConsumer var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, int var7) {
        var0.vertex(var1, var2, var3, var4).color(var7);
        var0.vertex(var1, var5, var3, var4).color(var7);
        var0.vertex(var1, var5, var3, var6).color(var7);
        var0.vertex(var1, var2, var3, var6).color(var7);
    }

    private static void priv_gjm(
        VertexConsumer var0,
        Entry var1,
        float var2,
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
        float var17,
        int var18,
        int var19,
        float var20,
        float var21,
        float var22
    ) {
        priv_fjm(var0, var1, var2, var3, var4, var14, var15, var18, var19, var20, var21, var22);
        priv_fjm(var0, var1, var5, var6, var7, var16, var15, var18, var19, var20, var21, var22);
        priv_fjm(var0, var1, var8, var9, var10, var16, var17, var18, var19, var20, var21, var22);
        priv_fjm(var0, var1, var11, var12, var13, var14, var17, var18, var19, var20, var21, var22);
    }

    private static RenderLayer priv_vjm(Identifier var0) {
        return RenderLayers.entityTranslucent(var0);
    }

    private static void priv_ijm(VertexConsumer var0, Matrix4f var1, SkinnedFigure.Limb var2, boolean var3, float var4, int var5) {
        float f = (float)var2.width(var3) * 0.5F;
        float f1 = (float)var2.depth * 0.5F;
        priv_ujm(var0, var1, -f, var4, -f1, f, f1, withAlpha(-10876406, var5));
        priv_ujm(var0, var1, -f * 0.8F, var4 + Math.signum(var4) * 0.02F, -f1 * 0.8F, f * 0.8F, f1 * 0.8F, withAlpha(-7465964, var5));
        float f2 = var2 == SkinnedFigure.Limb.BODY ? 0.9F : 0.75F;
        float f3 = var2 == SkinnedFigure.Limb.BODY ? -f1 * 0.55F : 0.0F;
        priv_ujm(var0, var1, -f2, var4 + Math.signum(var4) * 0.04F, f3 - f2, f2, f3 + f2, withAlpha(-1450037, var5));
    }

    private static void priv_ejm(MatrixStack var0, float[] var1, int var2) {
        int i = 5 + var2 * 3;
        var0.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var1[i + 2]));
        var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var1[i + 1]));
        var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var1[i]));
    }

    private static void priv_fjm(
        VertexConsumer var0, Entry var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8, float var9, float var10, float var11
    ) {
        var0.vertex(var1, var2, var3, var4)
            .color(var7)
            .texture(var5, var6)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(var8)
            .normal(var1, var9, var10, var11);
    }

    public static int withAlpha(int var0, int var1) {
        return var0 & 16777215 | Math.max(0, Math.min(255, var1)) << 24;
    }

    @Environment(EnvType.CLIENT)
    public static record Armor(Identifier texture, int color, float inflate) {
    }

    @Environment(EnvType.CLIENT)
    public static record Data_kr(
        Identifier skin, boolean slim, Map<SkinnedFigure.Limb, List<SkinnedFigure.Armor>> armor, ItemStack mainHand, ItemStack offHand
    ) {
        public static SkinnedFigure.Data_kr of(LivingEntity var0, boolean var1) {
            SkinTextures skintextures = var0 instanceof AbstractClientPlayerEntity abstractclientplayerentity
                ? abstractclientplayerentity.getSkin()
                : DefaultSkinHelper.getSteve();
            EnumMap enummap = new EnumMap<>(SkinnedFigure.Limb.class);
            priv_djm(
                enummap,
                var0.getEquippedStack(EquipmentSlot.LEGS),
                "humanoid_leggings",
                0.5F,
                SkinnedFigure.Limb.BODY,
                SkinnedFigure.Limb.RIGHT_LEG,
                SkinnedFigure.Limb.LEFT_LEG
            );
            priv_djm(enummap, var0.getEquippedStack(EquipmentSlot.FEET), "humanoid", 1.0F, SkinnedFigure.Limb.RIGHT_LEG, SkinnedFigure.Limb.LEFT_LEG);
            priv_djm(
                enummap,
                var0.getEquippedStack(EquipmentSlot.CHEST),
                "humanoid",
                1.0F,
                SkinnedFigure.Limb.BODY,
                SkinnedFigure.Limb.RIGHT_ARM,
                SkinnedFigure.Limb.LEFT_ARM
            );
            priv_djm(enummap, var0.getEquippedStack(EquipmentSlot.HEAD), "humanoid", 1.0F, SkinnedFigure.Limb.HEAD);
            return new SkinnedFigure.Data_kr(
                skintextures.body().texturePath(),
                skintextures.model() == PlayerSkinType.SLIM,
                enummap,
                var1 ? var0.getMainHandStack().copy() : ItemStack.EMPTY,
                var0.getOffHandStack().copy()
            );
        }

        private static void priv_djm(
            Map<SkinnedFigure.Limb, List<SkinnedFigure.Armor>> var0, ItemStack var1, String var2, float var3, SkinnedFigure.Limb... var4
        ) {
            EquippableComponent equippablecomponent = (EquippableComponent)var1.get(DataComponentTypes.EQUIPPABLE);
            if (equippablecomponent != null && !equippablecomponent.assetId().isEmpty()) {
                Identifier identifier = ((RegistryKey)equippablecomponent.assetId().get()).getValue();
                Identifier identifier1 = Identifier.of(
                    identifier.getNamespace(), "textures/entity/equipment/" + var2 + "/" + identifier.getPath() + ".png"
                );
                if (!IMinecraft.mc.getResourceManager().getResource(identifier1).isEmpty()) {
                    int i = identifier.getPath().equals("leather") ? DyedColorComponent.getColor(var1, -6265536) | 0xFF000000 : -1;

                    for (SkinnedFigure.Limb skinnedfigure$limb : var4) {
                        var0.computeIfAbsent(skinnedfigure$limb, var0x -> new ArrayList<>()).add(new SkinnedFigure.Armor(identifier1, i, var3));
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Limb {
        HEAD(8, 8, 8, 0, 0, 32, 0, 0.5F, 0, 0),
        BODY(8, 12, 4, 16, 16, 16, 32, 0.25F, 16, 16),
        RIGHT_ARM(4, 12, 4, 40, 16, 40, 32, 0.25F, 40, 16),
        LEFT_ARM(4, 12, 4, 32, 48, 48, 48, 0.25F, 40, 16),
        RIGHT_LEG(4, 12, 4, 0, 16, 0, 32, 0.25F, 0, 16),
        LEFT_LEG(4, 12, 4, 16, 48, 0, 48, 0.25F, 0, 16);

        public final int width;
        public final int height;
        public final int depth;
        public final int skinU;
        public final int skinV;
        public final int overlayU;
        public final int overlayV;
        public final float overlayInflate;
        public final int armorU;
        public final int armorV;

        private Limb(int var3, int var4, int var5, int var6, int var7, int var8, int var9, float var10, int var11, int var12) {
            this.width = var3;
            this.height = var4;
            this.depth = var5;
            this.skinU = var6;
            this.skinV = var7;
            this.overlayU = var8;
            this.overlayV = var9;
            this.overlayInflate = var10;
            this.armorU = var11;
            this.armorV = var12;
        }

        public int width(boolean var1) {
            return var1 && this.isArm() ? 3 : this.width;
        }

        public boolean isArm() {
            return this == RIGHT_ARM || this == LEFT_ARM;
        }

        public int limbIndex() {
            return switch (this) {
                case RIGHT_ARM -> 0;
                case LEFT_ARM -> 1;
                case RIGHT_LEG -> 2;
                default -> 3;
            };
        }

        public boolean isLeft() {
            return this == LEFT_ARM || this == LEFT_LEG;
        }

        public boolean isLeg() {
            return this == RIGHT_LEG || this == LEFT_LEG;
        }
    }
}
