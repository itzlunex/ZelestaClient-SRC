package zelesta.topka.features.cosmetic.melee;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.features.cosmetic.BackpackCosmetic;
import zelesta.topka.features.cosmetic.CapeCosmetic;
import zelesta.topka.features.cosmetic.Cosmetic;
import zelesta.topka.features.cosmetic.CosmeticItem;
import zelesta.topka.features.cosmetic.CosmeticModel;
import zelesta.topka.features.cosmetic.CosmeticPreviewRenderer;
import zelesta.topka.features.cosmetic.SkinCosmetic;
import zelesta.topka.features.cosmetic.SkinPose;
import zelesta.topka.features.cosmetic.geo.GeoBone;
import zelesta.topka.features.cosmetic.geo.GeoModel;
import zelesta.topka.features.cosmetic.geo.GeoRenderer;
import zelesta.topka.features.cosmetic.wings.WingCosmetic;

@Environment(EnvType.CLIENT)
public final class MeleeDraw implements VertexConsumer {
    public static final MeleeDraw INSTANCE = new MeleeDraw();
    private static final int INT_VALUE = 20;
    private static final float FLOAT_VALUE = 0.0625F;
    private static final float FLOAT_VALUE_2 = -500.0F;
    private static final float FLOAT_VALUE_3 = 64.0F;
    private static final float FLOAT_VALUE_4 = 0.25F;
    private static final float FLOAT_VALUE_5 = 0.5F;
    private static final float FLOAT_VALUE_6 = 0.9F;
    private static final float FLOAT_VALUE_7 = 0.6F;
    private static final float FLOAT_VALUE_8 = 5.0F;
    private static final float FLOAT_VALUE_9 = 20.0F;
    private static final float FLOAT_VALUE_10 = 2.4F;
    private static final float FLOAT_VALUE_11 = 0.5F;
    private static final String THIRDPERSON_HAND = "thirdperson_hand";
    private static final List<String> LIST = List.of("righthand_pos", "lefthand_pos");
    private static final int INT_VALUE_2 = 24;
    private final GeoRenderer geoRenderer = new GeoRenderer();
    private final SkinPose skinPose = new SkinPose();
    private final MatrixStack matrixStack = new MatrixStack();
    private final List<MeleeDraw.SortedFace> list = new ArrayList<>();
    private final float[] floatValues = new float[20];
    private float[] floatValues2 = new float[10240];
    private int intValue;
    private RenderPipeline textured;
    private Identifier texture2;
    private static final Map<String, MeleeDraw.Inner_my> MAP = new ConcurrentHashMap<>();

    private MeleeDraw() {
    }

    public static void clearCache() {
        MAP.clear();
    }

    private MeleeDraw.Inner_my buildMeleeMesh(MeleeSkin meleeSkin) {
        this.list.clear();
        this.intValue = 0;
        this.addMeleeModel(meleeSkin);
        if (this.list.isEmpty()) {
            return null;
        } else {
            float f = 0.0F;
            float f1 = 0.0F;

            for (MeleeDraw.SortedFace sortedFace : this.list) {
                for (int i = 0; i < 4; i++) {
                    int j = sortedFace.offset() + i * 5;
                    f += this.floatValues2[j] * this.floatValues2[j];
                    f1 += this.floatValues2[j + 2] * this.floatValues2[j + 2];
                }
            }

            if (f1 > f) {
                for (MeleeDraw.SortedFace sortedFace : this.list) {
                    for (int j1 = 0; j1 < 4; j1++) {
                        int k1 = sortedFace.offset() + j1 * 5;
                        float f2 = this.floatValues2[k1];
                        float f3 = this.floatValues2[k1 + 2];
                        this.floatValues2[k1] = -f3;
                        this.floatValues2[k1 + 2] = f2;
                    }
                }
            }

            float maxValue = Float.MAX_VALUE;
            float maxY = -Float.MAX_VALUE;
            float radius = 0.0F;

            for (MeleeDraw.SortedFace sortedFace : this.list) {
                for (int l1 = 0; l1 < 4; l1++) {
                    int k = sortedFace.offset() + l1 * 5;
                    maxValue = Math.min(maxValue, this.floatValues2[k + 1]);
                    maxY = Math.max(maxY, this.floatValues2[k + 1]);
                    radius = Math.max(radius, (float)Math.hypot((double)this.floatValues2[k], (double)this.floatValues2[k + 2]));
                }
            }

            float midY = (maxValue + maxY) * 0.5F;
            ArrayList<MeleeDraw.SortedFace> sortedFaces = new ArrayList<>(this.list.size());

            for (MeleeDraw.SortedFace sortedFace : this.list) {
                float depth = 0.0F;

                for (int l = 0; l < 4; l++) {
                    int i1 = sortedFace.offset() + l * 5;
                    depth += this.floatValues2[i1 + 2];
                }

                sortedFaces.add(
                    new MeleeDraw.SortedFace(
                        sortedFace.offset(),
                        sortedFace.pipeline(),
                        sortedFace.texture(),
                        depth,
                        this.faceShade(sortedFace.offset(), 0.0F, 1.0F)
                    )
                );
            }

            sortedFaces.sort((sortedFace, sortedFace2) -> Float.compare(sortedFace2.depth(), sortedFace.depth()));
            float[] data = Arrays.copyOf(this.floatValues2, this.intValue * 5);
            return new MeleeDraw.Inner_my(data, sortedFaces, maxValue, maxY, midY, radius);
        }
    }

    private void drawMeleeMesh(MeleeDraw.Inner_my meleeMesh, float var2, float var3, float var4, float var5, float a) {
        float f = Math.min(var5 * 0.9F / Math.max(meleeMesh.maxY - meleeMesh.minY, 0.0625F), var4 * 0.9F / Math.max(meleeMesh.radius * 2.0F, 0.0625F));
        int i = Math.round(Math.max(0.0F, Math.min(1.0F, a)) * 255.0F);
        CosmeticPreviewRenderer cosmeticPreviewRenderer = CosmeticPreviewRenderer.INSTANCE;

        for (MeleeDraw.SortedFace sortedFace : meleeMesh.sortedFaces) {
            int j = Math.round(sortedFace.shade() * 255.0F);
            int k = i << 24 | j << 16 | j << 8 | j;

            for (int l = 0; l < 4; l++) {
                int i1 = sortedFace.offset() + l * 5;
                this.floatValues[l * 5] = var2 + meleeMesh.data[i1] * f;
                this.floatValues[l * 5 + 1] = var3 + (meleeMesh.data[i1 + 1] - meleeMesh.midY) * f;
                this.floatValues[l * 5 + 2] = -500.0F - meleeMesh.data[i1 + 2] * f;
                this.floatValues[l * 5 + 3] = meleeMesh.data[i1 + 3];
                this.floatValues[l * 5 + 4] = meleeMesh.data[i1 + 4];
            }

            cosmeticPreviewRenderer.quad(sortedFace.pipeline(), sortedFace.texture(), this.floatValues, k);
        }

        cosmeticPreviewRenderer.submit();
    }

    private void drawSkinPreview() {
        MinecraftClient client = MinecraftClient.getInstance();
        SkinTextures skinTextures = client.player != null ? client.player.getSkin() : DefaultSkinHelper.getSteve();
        Identifier texture = skinTextures.body().texturePath();
        boolean flag = skinTextures.model() == PlayerSkinType.SLIM;
        float f = flag ? 3.0F : 4.0F;
        float f1 = -4.0F - f;
        this.putBox(texture, -4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, 0.0F, 0.0F, 0.0F);
        this.putBox(texture, -4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, 16.0F, 16.0F, 0.0F);
        this.putBox(texture, f1, 0.0F, -2.0F, f, 12.0F, 4.0F, 40.0F, 16.0F, 0.0F);
        this.putBox(texture, 4.0F, 0.0F, -2.0F, f, 12.0F, 4.0F, 32.0F, 48.0F, 0.0F);
        this.putBox(texture, -3.9F, 12.0F, -2.0F, 4.0F, 12.0F, 4.0F, 0.0F, 16.0F, 0.0F);
        this.putBox(texture, -0.1F, 12.0F, -2.0F, 4.0F, 12.0F, 4.0F, 16.0F, 48.0F, 0.0F);
        this.putBox(texture, -4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, 32.0F, 0.0F, 0.5F);
        this.putBox(texture, -4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, 16.0F, 32.0F, 0.25F);
        this.putBox(texture, f1, 0.0F, -2.0F, f, 12.0F, 4.0F, 40.0F, 32.0F, 0.25F);
        this.putBox(texture, 4.0F, 0.0F, -2.0F, f, 12.0F, 4.0F, 48.0F, 48.0F, 0.25F);
        this.putBox(texture, -3.9F, 12.0F, -2.0F, 4.0F, 12.0F, 4.0F, 0.0F, 32.0F, 0.25F);
        this.putBox(texture, -0.1F, 12.0F, -2.0F, 4.0F, 12.0F, 4.0F, 0.0F, 48.0F, 0.25F);
    }

    private void addModelFaces(CosmeticModel model, float var2) {
        GeoModel model2 = model.pose(null);
        if (model2 != null) {
            this.matrixStack.loadIdentity();
            this.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            this.matrixStack.translate(model.offsetX, model.offsetY + var2, model.offsetZ);
            this.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(model.rotationY));
            this.matrixStack.scale(model.scale, model.scale, model.scale);
            this.textured = CosmeticPreviewRenderer.TEXTURED;
            this.texture2 = model.texture;
            this.geoRenderer.render(model2, this.matrixStack.peek(), this, 0, 1.0F, 1.0F, 1.0F, 1.0F, model.strip.vScale(), model.strip.vOffset());
        }
    }

    private void drawSorted(float var1, float var2, float var3, float var4, float var5, float a) {
        float maxValue = Float.MAX_VALUE;
        float f1 = -Float.MAX_VALUE;
        float f2 = 0.0F;

        for (MeleeDraw.SortedFace sortedFace : this.list) {
            for (int i = 0; i < 4; i++) {
                int j = sortedFace.offset() + i * 5;
                maxValue = Math.min(maxValue, this.floatValues2[j + 1]);
                f1 = Math.max(f1, this.floatValues2[j + 1]);
                f2 = Math.max(f2, (float)Math.hypot((double)this.floatValues2[j], (double)this.floatValues2[j + 2]));
            }
        }

        float f5 = Math.min(var4 * 0.9F / Math.max(f1 - maxValue, 0.0625F), var3 * 0.9F / Math.max(f2 * 2.0F, 0.0625F));
        float f6 = (maxValue + f1) * 0.5F;
        float sin = (float)Math.sin((double)var5);
        float cos = (float)Math.cos((double)var5);
        ArrayList<MeleeDraw.SortedFace> list = new ArrayList<>(this.list.size());

        for (MeleeDraw.SortedFace sortedFace : this.list) {
            float depth = 0.0F;

            for (int k = 0; k < 4; k++) {
                int l = sortedFace.offset() + k * 5;
                depth += -this.floatValues2[l] * sin + this.floatValues2[l + 2] * cos;
            }

            list.add(
                new MeleeDraw.SortedFace(
                    sortedFace.offset(),
                    sortedFace.pipeline(),
                    sortedFace.texture(),
                    depth,
                    this.faceShade(sortedFace.offset(), sin, cos)
                )
            );
        }

        list.sort((sortedFace, sortedFace2) -> Float.compare(sortedFace2.depth(), sortedFace.depth()));
        int l1 = Math.round(Math.max(0.0F, Math.min(1.0F, a)) * 255.0F);
        CosmeticPreviewRenderer cosmeticPreviewRenderer = CosmeticPreviewRenderer.INSTANCE;

        for (MeleeDraw.SortedFace sortedFace : list) {
            int i2 = Math.round(sortedFace.shade() * 255.0F);
            int i1 = l1 << 24 | i2 << 16 | i2 << 8 | i2;

            for (int j1 = 0; j1 < 4; j1++) {
                int k1 = sortedFace.offset() + j1 * 5;
                float f4 = this.floatValues2[k1] * cos + this.floatValues2[k1 + 2] * sin;
                this.floatValues[j1 * 5] = var1 + f4 * f5;
                this.floatValues[j1 * 5 + 1] = var2 + (this.floatValues2[k1 + 1] - f6) * f5;
                this.floatValues[j1 * 5 + 2] = -500.0F - (-this.floatValues2[k1] * sin + this.floatValues2[k1 + 2] * cos) * f5;
                this.floatValues[j1 * 5 + 3] = this.floatValues2[k1 + 3];
                this.floatValues[j1 * 5 + 4] = this.floatValues2[k1 + 4];
            }

            cosmeticPreviewRenderer.quad(sortedFace.pipeline(), sortedFace.texture(), this.floatValues, i1);
        }

        cosmeticPreviewRenderer.submit();
    }

    private void addCape(CapeCosmetic capeCosmetic) {
        this.textured = capeCosmetic.shader == null
            ? CosmeticPreviewRenderer.TEXTURED
            : ("cape_holy".equals(capeCosmetic.shader) ? CosmeticPreviewRenderer.HOLY : CosmeticPreviewRenderer.STARFIELD);
        this.texture2 = capeCosmetic.shader == null ? capeCosmetic.texture : null;
        float vScale = capeCosmetic.strip.vScale();
        float vOffset = capeCosmetic.strip.vOffset();
        float f2 = -0.3125F;
        float f3 = 0.3125F;
        float f4 = 1.25F;
        float f5 = 0.15F;
        float f6 = 0.18125F;
        float f7 = 0.03125F * vScale + vOffset;
        float f8 = 0.53125F * vScale + vOffset;
        this.putWall(f3, f6, f2, f6, f4, 0.015625F, 0.171875F, f7, f8);
        this.putWall(f2, f5, f3, f5, f4, 0.1875F, 0.34375F, f7, f8);
        this.putWall(f3, f5, f3, f6, f4, 0.171875F, 0.1875F, f7, f8);
        this.putWall(f2, f6, f2, f5, f4, 0.0F, 0.015625F, f7, f8);
    }

    private void addSkin(SkinCosmetic skinCosmetic) {
        GeoModel model = skinCosmetic.model();
        if (model != null) {
            skinCosmetic.pose(model, null, this.skinPose, null);
            this.matrixStack.loadIdentity();
            this.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            this.matrixStack.translate(0.0F, -1.375F, 0.0F);
            this.textured = CosmeticPreviewRenderer.TEXTURED;
            this.texture2 = skinCosmetic.texture;
            this.geoRenderer.render(model, this.matrixStack.peek(), this, 0, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private void addMeleeModel(MeleeSkin meleeSkin) {
        GeoModel model = MeleeModels.preview(meleeSkin);
        if (model != null) {
            for (GeoBone bone : model.bones()) {
                bone.hidden = false;
            }

            hideBones(model, LIST);
            hideBones(model, meleeSkin.variants.getFirst().hiddenBones());
            this.matrixStack.loadIdentity();
            this.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            this.textured = CosmeticPreviewRenderer.TEXTURED;
            this.texture2 = meleeSkin.texture;
            this.geoRenderer.render(model, this.matrixStack.peek(), this, 0, 1.0F, 1.0F, 1.0F, 1.0F);
            this.alignToHand(this.handPosition(model));
        }
    }

    private float faceShade(int var1, float sin, float cos) {
        float f = this.floatValues2[var1 + 5] - this.floatValues2[var1];
        float f1 = this.floatValues2[var1 + 6] - this.floatValues2[var1 + 1];
        float f2 = this.floatValues2[var1 + 7] - this.floatValues2[var1 + 2];
        float f3 = this.floatValues2[var1 + 15] - this.floatValues2[var1];
        float f4 = this.floatValues2[var1 + 16] - this.floatValues2[var1 + 1];
        float f5 = this.floatValues2[var1 + 17] - this.floatValues2[var1 + 2];
        float f6 = f1 * f5 - f2 * f4;
        float f7 = f2 * f3 - f * f5;
        float f8 = f * f4 - f1 * f3;
        float length = (float)Math.sqrt((double)(f6 * f6 + f7 * f7 + f8 * f8));
        if (length == 0.0F) {
            return 1.0F;
        } else {
            float f10 = Math.abs(-f6 * sin + f8 * cos) / length;
            return 0.6F + 0.39999998F * f10;
        }
    }

    private void putQuad(
        Identifier texture,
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
        float var17
    ) {
        this.textured = CosmeticPreviewRenderer.TEXTURED;
        this.texture2 = texture;
        this.vertex(var2, var3, var4).texture(var16, var15);
        this.vertex(var5, var6, var7).texture(var14, var15);
        this.vertex(var8, var9, var10).texture(var14, var17);
        this.vertex(var11, var12, var13).texture(var16, var17);
    }

    private void putBox(Identifier texture, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10) {
        float f = (var2 - var10) * 0.0625F;
        float f1 = (var3 - var10) * 0.0625F;
        float f2 = (var4 - var10) * 0.0625F;
        float f3 = (var2 + var5 + var10) * 0.0625F;
        float f4 = (var3 + var6 + var10) * 0.0625F;
        float f5 = (var4 + var7 + var10) * 0.0625F;
        float f6 = var8 / 64.0F;
        float f7 = (var8 + var7) / 64.0F;
        float f8 = (var8 + var7 + var5) / 64.0F;
        float f9 = (var8 + var7 + var5 + var5) / 64.0F;
        float f10 = (var8 + var7 + var5 + var7) / 64.0F;
        float f11 = (var8 + var7 + var5 + var7 + var5) / 64.0F;
        float f12 = var9 / 64.0F;
        float f13 = (var9 + var7) / 64.0F;
        float f14 = (var9 + var7 + var6) / 64.0F;
        this.putQuad(texture, f3, f1, f5, f, f1, f5, f, f1, f2, f3, f1, f2, f7, f12, f8, f13);
        this.putQuad(texture, f3, f4, f2, f, f4, f2, f, f4, f5, f3, f4, f5, f8, f13, f9, f12);
        this.putQuad(texture, f, f1, f2, f, f1, f5, f, f4, f5, f, f4, f2, f6, f13, f7, f14);
        this.putQuad(texture, f3, f1, f2, f, f1, f2, f, f4, f2, f3, f4, f2, f7, f13, f8, f14);
        this.putQuad(texture, f3, f1, f5, f3, f1, f2, f3, f4, f2, f3, f4, f5, f8, f13, f10, f14);
        this.putQuad(texture, f, f1, f5, f3, f1, f5, f3, f4, f5, f, f4, f5, f10, f13, f11, f14);
    }

    private void putWall(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        this.vertex(var1, 0.0F, var2).texture(var6, var8);
        this.vertex(var1, var5, var2).texture(var6, var9);
        this.vertex(var3, var5, var4).texture(var7, var9);
        this.vertex(var3, 0.0F, var4).texture(var7, var8);
    }

    private static void hideBones(GeoModel model, List<String> list) {
        for (String text : list) {
            GeoBone geoBone = model.bone(text);
            if (geoBone != null) {
                geoBone.hidden = true;
            }
        }
    }

    private Vector3f handPosition(GeoModel model) {
        GeoBone parent = model.bone("thirdperson_hand");
        if (parent == null) {
            return null;
        } else {
            this.matrixStack.loadIdentity();
            this.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            this.geoRenderer.applyBoneChain(this.matrixStack, parent);
            return this.matrixStack
                .peek()
                .getPositionMatrix()
                .transformPosition(new Vector3f(parent.pivotX / 16.0F, parent.pivotY / 16.0F, parent.pivotZ / 16.0F));
        }
    }

    public VertexConsumer normal(float var1, float var2, float var3) {
        return this;
    }

    public boolean draw(CosmeticItem cosmeticItem, float var2, float var3, float var4, float var5, float var6, float a) {
        if (cosmeticItem instanceof MeleeSkin meleeSkin && Math.abs(var6) < 0.001F) {
            String s = meleeSkin.geometryKey + ":" + meleeSkin.texture;
            MeleeDraw.Inner_my meleeMesh = MAP.get(s);
            if (meleeMesh != null) {
                this.drawMeleeMesh(meleeMesh, var2, var3, var4, var5, a);
                return true;
            }

            meleeMesh = this.buildMeleeMesh(meleeSkin);
            if (meleeMesh != null) {
                MAP.put(s, meleeMesh);
                this.drawMeleeMesh(meleeMesh, var2, var3, var4, var5, a);
                return true;
            }

            return false;
        }

        this.list.clear();
        this.intValue = 0;
        Objects.requireNonNull(cosmeticItem);
        switch (cosmeticItem) {
            case SkinCosmetic skinCosmetic:
                this.addSkin(skinCosmetic);
                break;
            case MeleeSkin meleeSkin2:
                this.addMeleeModel(meleeSkin2);
                break;
            default:
                this.drawSkinPreview();
        }

        Objects.requireNonNull(cosmeticItem);
        switch (cosmeticItem) {
            case CapeCosmetic capeCosmetic:
                this.addCape(capeCosmetic);
                break;
            case WingCosmetic wingCosmetic:
                this.addModelFaces(wingCosmetic.model, -0.3F);
                break;
            case BackpackCosmetic backpackCosmetic:
                this.addModelFaces(backpackCosmetic.model, -0.3F);
                break;
            case Cosmetic cosmetic:
                this.addModelFaces(cosmetic.model, 0.0F);
                break;
            default:
                break;
        }

        if (this.list.isEmpty()) {
            return false;
        } else {
            this.drawSorted(var2, var3, var4, var5, var6, a);
            return true;
        }
    }

    public VertexConsumer vertex(float var1, float var2, float var3) {
        int i = this.intValue & 3;
        if (i == 0) {
            int offset = this.list.size() * 20;
            if (offset + 20 > this.floatValues2.length) {
                this.floatValues2 = Arrays.copyOf(this.floatValues2, this.floatValues2.length * 2);
            }

            this.list.add(new MeleeDraw.SortedFace(offset, this.textured, this.texture2, 0.0F, 1.0F));
        }

        int k = this.list.getLast().offset() + i * 5;
        this.floatValues2[k] = var1;
        this.floatValues2[k + 1] = var2;
        this.floatValues2[k + 2] = var3;
        this.intValue++;
        return this;
    }

    public VertexConsumer overlay(int var1, int var2) {
        return this;
    }

    public VertexConsumer lineWidth(float var1) {
        return this;
    }

    public VertexConsumer light(int var1, int var2) {
        return this;
    }

    public VertexConsumer color(int var1, int var2, int var3, int var4) {
        return this;
    }

    private void alignToHand(Vector3f vector3f) {
        Vector3f vector3f2 = new Vector3f();
        Vector3f vector3f3 = new Vector3f();

        for (MeleeDraw.SortedFace sortedFace : this.list) {
            for (int i = 0; i < 4; i++) {
                vector3f2.add(
                    this.floatValues2[sortedFace.offset() + i * 5],
                    this.floatValues2[sortedFace.offset() + i * 5 + 1],
                    this.floatValues2[sortedFace.offset() + i * 5 + 2]
                );
            }
        }

        vector3f2.div((float)this.list.size() * 4.0F);
        float f3 = 0.0F;
        float f4 = 0.0F;
        float f5 = 0.0F;
        float f = 0.0F;
        float f1 = 0.0F;
        float f2 = 0.0F;

        for (MeleeDraw.SortedFace sortedFace : this.list) {
            for (int j = 0; j < 4; j++) {
                int k = sortedFace.offset() + j * 5;
                vector3f3.set(this.floatValues2[k], this.floatValues2[k + 1], this.floatValues2[k + 2]).sub(vector3f2);
                f3 += vector3f3.x * vector3f3.x;
                f4 += vector3f3.x * vector3f3.y;
                f5 += vector3f3.x * vector3f3.z;
                f += vector3f3.y * vector3f3.y;
                f1 += vector3f3.y * vector3f3.z;
                f2 += vector3f3.z * vector3f3.z;
            }
        }

        Matrix3f matrix3f = new Matrix3f(f3, f4, f5, f4, f, f1, f5, f1, f2);
        Vector3f vector3f4 = new Vector3f(0.3F, 1.0F, 0.2F);

        for (int j1 = 0; j1 < 24; j1++) {
            vector3f4.mul(matrix3f).normalize();
        }

        Vector3f vector3f5 = new Vector3f(vector3f2);
        if (vector3f != null) {
            vector3f5.sub(vector3f);
        }

        if (vector3f4.dot(vector3f5) < 0.0F) {
            vector3f4.negate();
        }

        Quaternionf quaternionf = new Quaternionf().rotationTo(vector3f4, new Vector3f(0.0F, -1.0F, 0.0F));

        for (MeleeDraw.SortedFace sortedFace : this.list) {
            for (int l = 0; l < 4; l++) {
                int i1 = sortedFace.offset() + l * 5;
                quaternionf.transform(vector3f3.set(this.floatValues2[i1], this.floatValues2[i1 + 1], this.floatValues2[i1 + 2]).sub(vector3f2));
                this.floatValues2[i1] = vector3f3.x;
                this.floatValues2[i1 + 1] = vector3f3.y;
                this.floatValues2[i1 + 2] = vector3f3.z;
            }
        }
    }

    public VertexConsumer texture(float var1, float var2) {
        int i = this.list.getLast().offset() + (this.intValue - 1 & 3) * 5;
        this.floatValues2[i + 3] = var1;
        this.floatValues2[i + 4] = var2;
        return this;
    }

    public VertexConsumer color(int var1) {
        return this;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_my {
        public final float[] data;
        public final List<MeleeDraw.SortedFace> sortedFaces;
        public final float minY;
        public final float maxY;
        public final float midY;
        public final float radius;

        public Inner_my(float[] data, List<MeleeDraw.SortedFace> sortedFaces, float minY, float maxY, float midY, float radius) {
            this.data = data;
            this.sortedFaces = sortedFaces;
            this.minY = minY;
            this.maxY = maxY;
            this.midY = midY;
            this.radius = radius;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record SortedFace(int offset, RenderPipeline pipeline, Identifier texture, float depth, float shade) {
    }
}
