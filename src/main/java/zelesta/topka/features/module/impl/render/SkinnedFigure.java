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

    public static void drawHeldItem(MatrixStack matrixStack, Immediate consumers, ItemStack stack, float var3, int lightmapCoordinates, int var5) {
        if (!stack.isEmpty()) {
            Sprite spriteForStack = ItemRenderer2D.getSpriteForStack(stack);
            if (spriteForStack != null) {
                matrixStack.push();
                matrixStack.translate(0.0F, var3 - 1.0F, 1.0F);
                matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0F));
                Entry entry = matrixStack.peek();
                VertexConsumer buffer = consumers.getBuffer(RenderLayers.entityTranslucent(spriteForStack.getAtlasId()));
                float f = -3.0F;
                float f1 = 11.0F;
                putVertex(buffer, entry, 0.0F, f, f, spriteForStack.getMinU(), spriteForStack.getMaxV(), var5, lightmapCoordinates, 1.0F, 0.0F, 0.0F);
                putVertex(buffer, entry, 0.0F, f, f1, spriteForStack.getMaxU(), spriteForStack.getMaxV(), var5, lightmapCoordinates, 1.0F, 0.0F, 0.0F);
                putVertex(buffer, entry, 0.0F, f1, f1, spriteForStack.getMaxU(), spriteForStack.getMinV(), var5, lightmapCoordinates, 1.0F, 0.0F, 0.0F);
                putVertex(buffer, entry, 0.0F, f1, f, spriteForStack.getMinU(), spriteForStack.getMinV(), var5, lightmapCoordinates, 1.0F, 0.0F, 0.0F);
                matrixStack.pop();
            }
        }
    }

    public static void applyLimbTransform(MatrixStack matrixStack, float[] var1, SkinnedFigure.Limb rightArm, boolean var3) {
        matrixStack.translate(0.0F, 12.0F + var1[0], 0.0F);
        if (rightArm.isLeg()) {
            matrixStack.translate(rightArm.isLeft() ? 2.0F : -2.0F, 0.0F, 0.0F);
            applyLimbRotation(matrixStack, var1, rightArm.limbIndex());
            matrixStack.translate(0.0F, -6.0F, 0.0F);
        } else {
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var1[2]));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var1[1]));
            switch (rightArm) {
                case HEAD:
                    matrixStack.translate(0.0F, 12.0F, 0.0F);
                    matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var1[4]));
                    matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var1[3]));
                    matrixStack.translate(0.0F, 4.0F, 0.0F);
                    break;
                case BODY:
                    matrixStack.translate(0.0F, 6.0F, 0.0F);
                    break;
                default:
                    float f = rightArm.isLeft() ? 1.0F : -1.0F;
                    matrixStack.translate(f * 5.0F, 10.0F, 0.0F);
                    applyLimbRotation(matrixStack, var1, rightArm.limbIndex());
                    matrixStack.translate(f * (var3 ? 0.5F : 1.0F), -4.0F, 0.0F);
            }
        }
    }

    public static void drawFragment(
        MatrixStack matrixStack, Immediate consumers, SkinnedFigure.Data_kr data, SkinnedFigure.Limb rightArm, float from, float to, int lightmapCoordinates, int var7
    ) {
        Entry entry = matrixStack.peek();
        int width = rightArm.width(data.slim());
        VertexConsumer buffer = consumers.getBuffer(renderLayer(data.skin()));
        drawArmorBox(buffer, entry, width, rightArm.height, rightArm.depth, 0.0F, rightArm.skinU, rightArm.skinV, 64.0F, 64.0F, from, to, var7, lightmapCoordinates);
        drawArmorBox(buffer, entry, width, rightArm.height, rightArm.depth, rightArm.overlayInflate, rightArm.overlayU, rightArm.overlayV, 64.0F, 64.0F, from, to, var7, lightmapCoordinates);

        for (SkinnedFigure.Armor armor : data.armor().getOrDefault(rightArm, List.of())) {
            VertexConsumer buffer2 = consumers.getBuffer(renderLayer(armor.texture()));
            int j = multiply(armor.color(), var7);
            if (rightArm.isLeft()) {
                matrixStack.push();
                matrixStack.scale(-1.0F, 1.0F, 1.0F);
                drawArmorBox(
                    buffer2,
                    matrixStack.peek(),
                    rightArm.width,
                    rightArm.height,
                    rightArm.depth,
                    armor.inflate(),
                    rightArm.armorU,
                    rightArm.armorV,
                    64.0F,
                    32.0F,
                    from,
                    to,
                    j,
                    lightmapCoordinates
                );
                matrixStack.pop();
            } else {
                drawArmorBox(
                    buffer2,
                    entry,
                    rightArm.width,
                    rightArm.height,
                    rightArm.depth,
                    armor.inflate(),
                    rightArm.armorU,
                    rightArm.armorV,
                    64.0F,
                    32.0F,
                    from,
                    to,
                    j,
                    lightmapCoordinates
                );
            }
        }
    }

    public static void drawCutCaps(VertexConsumer buffer, Matrix4f positionMatrix, SkinnedFigure.Limb rightArm, boolean var3, float from, float to, int alpha) {
        float f = (to - from) * (float)rightArm.height * 0.5F;
        if (from > 0.0F) {
            drawLimbGlow(buffer, positionMatrix, rightArm, var3, -f - 0.01F, alpha);
        }

        if (to < 1.0F) {
            drawLimbGlow(buffer, positionMatrix, rightArm, var3, f + 0.01F, alpha);
        }
    }

    public static float verticalHalfExtent(SkinnedFigure.Limb rightArm, boolean var1, float from, float to, Matrix4f matrix) {
        float f = ((float)rightArm.width(var1) * 0.5F + 1.0F) * 0.0625F;
        float f1 = (to - from) * (float)rightArm.height * 0.5F * 0.0625F;
        float f2 = ((float)rightArm.depth * 0.5F + 1.0F) * 0.0625F;
        return f * Math.abs(matrix.m01()) + f1 * Math.abs(matrix.m11()) + f2 * Math.abs(matrix.m21());
    }

    private static void drawArmorBox(
        VertexConsumer buffer,
        Entry entry,
        int width,
        int height,
        int depth,
        float overlayInflate,
        int armorU,
        int armorV,
        float var8,
        float var9,
        float from,
        float to,
        int var12,
        int lightmapCoordinates
    ) {
        float f = (float)width * 0.5F + overlayInflate;
        float f1 = (float)depth * 0.5F + overlayInflate;
        float f2 = (to - from) * (float)height * 0.5F;
        float f3 = f2 + (to >= 1.0F ? overlayInflate : 0.0F);
        float f4 = -f2 - (from <= 0.0F ? overlayInflate : 0.0F);
        float f5 = 1.0F / var8;
        float f6 = 1.0F / var9;
        float minV = ((float)(armorV + depth) + (1.0F - to) * (float)height) * f6;
        float minV2 = ((float)(armorV + depth) + (1.0F - from) * (float)height) * f6;
        float minU = (float)armorU * f5;
        float minU2 = (float)(armorU + depth) * f5;
        float minU3 = (float)(armorU + depth + width) * f5;
        float minU4 = (float)(armorU + depth * 2 + width) * f5;
        float minU5 = (float)(armorU + depth * 2 + width * 2) * f5;
        drawArmorQuad(buffer, entry, -f, f3, f1, f, f3, f1, f, f4, f1, -f, f4, f1, minU2, minV, minU3, minV2, var12, lightmapCoordinates, 0.0F, 0.0F, 1.0F);
        drawArmorQuad(buffer, entry, -f, f3, -f1, -f, f3, f1, -f, f4, f1, -f, f4, -f1, minU, minV, minU2, minV2, var12, lightmapCoordinates, -1.0F, 0.0F, 0.0F);
        drawArmorQuad(buffer, entry, f, f3, f1, f, f3, -f1, f, f4, -f1, f, f4, f1, minU3, minV, minU4, minV2, var12, lightmapCoordinates, 1.0F, 0.0F, 0.0F);
        drawArmorQuad(buffer, entry, f, f3, -f1, -f, f3, -f1, -f, f4, -f1, f, f4, -f1, minU4, minV, minU5, minV2, var12, lightmapCoordinates, 0.0F, 0.0F, -1.0F);
        float minV3 = (float)armorV * f6;
        float minV4 = (float)(armorV + depth) * f6;
        if (to >= 1.0F) {
            drawArmorQuad(buffer, entry, -f, f3, -f1, f, f3, -f1, f, f3, f1, -f, f3, f1, minU2, minV3, minU3, minV4, var12, lightmapCoordinates, 0.0F, 1.0F, 0.0F);
        }

        if (from <= 0.0F) {
            drawArmorQuad(
                buffer,
                entry,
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
                minU3,
                minV3,
                (float)(armorU + depth + width * 2) * f5,
                minV4,
                var12,
                lightmapCoordinates,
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

    private static void drawQuad(VertexConsumer buffer, Matrix4f positionMatrix, float var2, float var3, float var4, float var5, float halfDepth, int var7) {
        buffer.vertex(positionMatrix, var2, var3, var4).color(var7);
        buffer.vertex(positionMatrix, var5, var3, var4).color(var7);
        buffer.vertex(positionMatrix, var5, var3, halfDepth).color(var7);
        buffer.vertex(positionMatrix, var2, var3, halfDepth).color(var7);
    }

    private static void drawArmorQuad(
        VertexConsumer buffer,
        Entry entry,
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
        float minU,
        float minV,
        float minU2,
        float minV2,
        int var18,
        int lightmapCoordinates,
        float var20,
        float var21,
        float var22
    ) {
        putVertex(buffer, entry, var2, var3, var4, minU, minV, var18, lightmapCoordinates, var20, var21, var22);
        putVertex(buffer, entry, var5, var6, var7, minU2, minV, var18, lightmapCoordinates, var20, var21, var22);
        putVertex(buffer, entry, var8, var9, var10, minU2, minV2, var18, lightmapCoordinates, var20, var21, var22);
        putVertex(buffer, entry, var11, var12, var13, minU, minV2, var18, lightmapCoordinates, var20, var21, var22);
    }

    private static RenderLayer renderLayer(Identifier id) {
        return RenderLayers.entityTranslucent(id);
    }

    private static void drawLimbGlow(VertexConsumer buffer, Matrix4f positionMatrix, SkinnedFigure.Limb rightArm, boolean var3, float var4, int alpha) {
        float f = (float)rightArm.width(var3) * 0.5F;
        float halfDepth = (float)rightArm.depth * 0.5F;
        drawQuad(buffer, positionMatrix, -f, var4, -halfDepth, f, halfDepth, withAlpha(-10876406, alpha));
        drawQuad(buffer, positionMatrix, -f * 0.8F, var4 + Math.signum(var4) * 0.02F, -halfDepth * 0.8F, f * 0.8F, halfDepth * 0.8F, withAlpha(-7465964, alpha));
        float f2 = rightArm == SkinnedFigure.Limb.BODY ? 0.9F : 0.75F;
        float f3 = rightArm == SkinnedFigure.Limb.BODY ? -halfDepth * 0.55F : 0.0F;
        drawQuad(buffer, positionMatrix, -f2, var4 + Math.signum(var4) * 0.04F, f3 - f2, f2, f3 + f2, withAlpha(-1450037, alpha));
    }

    private static void applyLimbRotation(MatrixStack matrixStack, float[] var1, int limbIndex) {
        int i = 5 + limbIndex * 3;
        matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var1[i + 2]));
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var1[i + 1]));
        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var1[i]));
    }

    private static void putVertex(
        VertexConsumer buffer, Entry entry, float var2, float var3, float var4, float minU, float minV, int var7, int lightmapCoordinates, float var9, float var10, float var11
    ) {
        buffer.vertex(entry, var2, var3, var4)
            .color(var7)
            .texture(minU, minV)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(lightmapCoordinates)
            .normal(entry, var9, var10, var11);
    }

    public static int withAlpha(int color, int alpha) {
        return color & 16777215 | Math.max(0, Math.min(255, alpha)) << 24;
    }

    @Environment(EnvType.CLIENT)
    public static record Armor(Identifier texture, int color, float inflate) {
    }

    @Environment(EnvType.CLIENT)
    public static record Data_kr(
        Identifier skin, boolean slim, Map<SkinnedFigure.Limb, List<SkinnedFigure.Armor>> armor, ItemStack mainHand, ItemStack offHand
    ) {
        public static SkinnedFigure.Data_kr of(LivingEntity player, boolean var1) {
            SkinTextures skinTextures = player instanceof AbstractClientPlayerEntity player2
                ? player2.getSkin()
                : DefaultSkinHelper.getSteve();
            EnumMap armor = new EnumMap<>(SkinnedFigure.Limb.class);
            addArmor(
                armor,
                player.getEquippedStack(EquipmentSlot.LEGS),
                "humanoid_leggings",
                0.5F,
                SkinnedFigure.Limb.BODY,
                SkinnedFigure.Limb.RIGHT_LEG,
                SkinnedFigure.Limb.LEFT_LEG
            );
            addArmor(armor, player.getEquippedStack(EquipmentSlot.FEET), "humanoid", 1.0F, SkinnedFigure.Limb.RIGHT_LEG, SkinnedFigure.Limb.LEFT_LEG);
            addArmor(
                armor,
                player.getEquippedStack(EquipmentSlot.CHEST),
                "humanoid",
                1.0F,
                SkinnedFigure.Limb.BODY,
                SkinnedFigure.Limb.RIGHT_ARM,
                SkinnedFigure.Limb.LEFT_ARM
            );
            addArmor(armor, player.getEquippedStack(EquipmentSlot.HEAD), "humanoid", 1.0F, SkinnedFigure.Limb.HEAD);
            return new SkinnedFigure.Data_kr(
                skinTextures.body().texturePath(),
                skinTextures.model() == PlayerSkinType.SLIM,
                armor,
                var1 ? player.getMainHandStack().copy() : ItemStack.EMPTY,
                player.getOffHandStack().copy()
            );
        }

        private static void addArmor(
            Map<SkinnedFigure.Limb, List<SkinnedFigure.Armor>> armor, ItemStack equippedStack, String text, float inflate, SkinnedFigure.Limb... limbs
        ) {
            EquippableComponent equippableComponent = (EquippableComponent)equippedStack.get(DataComponentTypes.EQUIPPABLE);
            if (equippableComponent != null && !equippableComponent.assetId().isEmpty()) {
                Identifier id = ((RegistryKey)equippableComponent.assetId().get()).getValue();
                Identifier texture = Identifier.of(
                    id.getNamespace(), "textures/entity/equipment/" + text + "/" + id.getPath() + ".png"
                );
                if (!IMinecraft.mc.getResourceManager().getResource(texture).isEmpty()) {
                    int color = id.getPath().equals("leather") ? DyedColorComponent.getColor(equippedStack, -6265536) | 0xFF000000 : -1;

                    for (SkinnedFigure.Limb limb : limbs) {
                        armor.computeIfAbsent(limb, limb2 -> new ArrayList<>()).add(new SkinnedFigure.Armor(texture, color, inflate));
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

        private Limb(int width, int height, int depth, int skinU, int skinV, int overlayU, int overlayV, float overlayInflate, int armorU, int armorV) {
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.skinU = skinU;
            this.skinV = skinV;
            this.overlayU = overlayU;
            this.overlayV = overlayV;
            this.overlayInflate = overlayInflate;
            this.armorU = armorU;
            this.armorV = armorV;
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
