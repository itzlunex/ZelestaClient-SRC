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
    private RenderPipeline renderPipeline;
    private Identifier identifier;
    private static final Map<String, MeleeDraw.Inner_my> MAP = new ConcurrentHashMap<>();

    private MeleeDraw() {
    }

    public static void clearCache() {
        MAP.clear();
    }

    private MeleeDraw.Inner_my priv_mbk(MeleeSkin var1) {
        this.list.clear();
        this.intValue = 0;
        this.priv_jbl(var1);
        if (this.list.isEmpty()) {
            return null;
        } else {
            float f = 0.0F;
            float f1 = 0.0F;

            for (MeleeDraw.SortedFace meleedraw$sortedface : this.list) {
                for (int i = 0; i < 4; i++) {
                    int j = meleedraw$sortedface.offset() + i * 5;
                    f += this.floatValues2[j] * this.floatValues2[j];
                    f1 += this.floatValues2[j + 2] * this.floatValues2[j + 2];
                }
            }

            if (f1 > f) {
                for (MeleeDraw.SortedFace meleedraw$sortedface1 : this.list) {
                    for (int j1 = 0; j1 < 4; j1++) {
                        int k1 = meleedraw$sortedface1.offset() + j1 * 5;
                        float f2 = this.floatValues2[k1];
                        float f3 = this.floatValues2[k1 + 2];
                        this.floatValues2[k1] = -f3;
                        this.floatValues2[k1 + 2] = f2;
                    }
                }
            }

            float f5 = Float.MAX_VALUE;
            float f6 = -Float.MAX_VALUE;
            float f7 = 0.0F;

            for (MeleeDraw.SortedFace meleedraw$sortedface2 : this.list) {
                for (int l1 = 0; l1 < 4; l1++) {
                    int k = meleedraw$sortedface2.offset() + l1 * 5;
                    f5 = Math.min(f5, this.floatValues2[k + 1]);
                    f6 = Math.max(f6, this.floatValues2[k + 1]);
                    f7 = Math.max(f7, (float)Math.hypot((double)this.floatValues2[k], (double)this.floatValues2[k + 2]));
                }
            }

            float f8 = (f5 + f6) * 0.5F;
            ArrayList<MeleeDraw.SortedFace> arraylist = new ArrayList<>(this.list.size());

            for (MeleeDraw.SortedFace meleedraw$sortedface3 : this.list) {
                float f4 = 0.0F;

                for (int l = 0; l < 4; l++) {
                    int i1 = meleedraw$sortedface3.offset() + l * 5;
                    f4 += this.floatValues2[i1 + 2];
                }

                arraylist.add(
                    new MeleeDraw.SortedFace(
                        meleedraw$sortedface3.offset(),
                        meleedraw$sortedface3.pipeline(),
                        meleedraw$sortedface3.texture(),
                        f4,
                        this.priv_ybk(meleedraw$sortedface3.offset(), 0.0F, 1.0F)
                    )
                );
            }

            arraylist.sort((var0, var1x) -> Float.compare(var1x.depth(), var0.depth()));
            float[] afloat = Arrays.copyOf(this.floatValues2, this.intValue * 5);
            return new MeleeDraw.Inner_my(afloat, arraylist, f5, f6, f8, f7);
        }
    }

    private void priv_nbk(MeleeDraw.Inner_my var1, float var2, float var3, float var4, float var5, float var6) {
        float f = Math.min(var5 * 0.9F / Math.max(var1.maxY - var1.minY, 0.0625F), var4 * 0.9F / Math.max(var1.radius * 2.0F, 0.0625F));
        int i = Math.round(Math.max(0.0F, Math.min(1.0F, var6)) * 255.0F);
        CosmeticPreviewRenderer cosmeticpreviewrenderer = CosmeticPreviewRenderer.INSTANCE;

        for (MeleeDraw.SortedFace meleedraw$sortedface : var1.sortedFaces) {
            int j = Math.round(meleedraw$sortedface.shade() * 255.0F);
            int k = i << 24 | j << 16 | j << 8 | j;

            for (int l = 0; l < 4; l++) {
                int i1 = meleedraw$sortedface.offset() + l * 5;
                this.floatValues[l * 5] = var2 + var1.data[i1] * f;
                this.floatValues[l * 5 + 1] = var3 + (var1.data[i1 + 1] - var1.midY) * f;
                this.floatValues[l * 5 + 2] = -500.0F - var1.data[i1 + 2] * f;
                this.floatValues[l * 5 + 3] = var1.data[i1 + 3];
                this.floatValues[l * 5 + 4] = var1.data[i1 + 4];
            }

            cosmeticpreviewrenderer.quad(meleedraw$sortedface.pipeline(), meleedraw$sortedface.texture(), this.floatValues, k);
        }

        cosmeticpreviewrenderer.submit();
    }

    private void priv_aabk() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        SkinTextures skintextures = minecraftclient.player != null ? minecraftclient.player.getSkin() : DefaultSkinHelper.getSteve();
        Identifier identifierx = skintextures.body().texturePath();
        boolean flag = skintextures.model() == PlayerSkinType.SLIM;
        float f = flag ? 3.0F : 4.0F;
        float f1 = -4.0F - f;
        this.priv_bbbk(identifierx, -4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, 0.0F, 0.0F, 0.0F);
        this.priv_bbbk(identifierx, -4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, 16.0F, 16.0F, 0.0F);
        this.priv_bbbk(identifierx, f1, 0.0F, -2.0F, f, 12.0F, 4.0F, 40.0F, 16.0F, 0.0F);
        this.priv_bbbk(identifierx, 4.0F, 0.0F, -2.0F, f, 12.0F, 4.0F, 32.0F, 48.0F, 0.0F);
        this.priv_bbbk(identifierx, -3.9F, 12.0F, -2.0F, 4.0F, 12.0F, 4.0F, 0.0F, 16.0F, 0.0F);
        this.priv_bbbk(identifierx, -0.1F, 12.0F, -2.0F, 4.0F, 12.0F, 4.0F, 16.0F, 48.0F, 0.0F);
        this.priv_bbbk(identifierx, -4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, 32.0F, 0.0F, 0.5F);
        this.priv_bbbk(identifierx, -4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, 16.0F, 32.0F, 0.25F);
        this.priv_bbbk(identifierx, f1, 0.0F, -2.0F, f, 12.0F, 4.0F, 40.0F, 32.0F, 0.25F);
        this.priv_bbbk(identifierx, 4.0F, 0.0F, -2.0F, f, 12.0F, 4.0F, 48.0F, 48.0F, 0.25F);
        this.priv_bbbk(identifierx, -3.9F, 12.0F, -2.0F, 4.0F, 12.0F, 4.0F, 0.0F, 32.0F, 0.25F);
        this.priv_bbbk(identifierx, -0.1F, 12.0F, -2.0F, 4.0F, 12.0F, 4.0F, 0.0F, 48.0F, 0.25F);
    }

    private void priv_cbl(CosmeticModel var1, float var2) {
        GeoModel geomodel = var1.pose(null);
        if (geomodel != null) {
            this.matrixStack.loadIdentity();
            this.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            this.matrixStack.translate(var1.offsetX, var1.offsetY + var2, var1.offsetZ);
            this.matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var1.rotationY));
            this.matrixStack.scale(var1.scale, var1.scale, var1.scale);
            this.renderPipeline = CosmeticPreviewRenderer.TEXTURED;
            this.identifier = var1.texture;
            this.geoRenderer.render(geomodel, this.matrixStack.peek(), this, 0, 1.0F, 1.0F, 1.0F, 1.0F, var1.strip.vScale(), var1.strip.vOffset());
        }
    }

    private void priv_lbk(float var1, float var2, float var3, float var4, float var5, float var6) {
        float f = Float.MAX_VALUE;
        float f1 = -Float.MAX_VALUE;
        float f2 = 0.0F;

        for (MeleeDraw.SortedFace meleedraw$sortedface : this.list) {
            for (int i = 0; i < 4; i++) {
                int j = meleedraw$sortedface.offset() + i * 5;
                f = Math.min(f, this.floatValues2[j + 1]);
                f1 = Math.max(f1, this.floatValues2[j + 1]);
                f2 = Math.max(f2, (float)Math.hypot((double)this.floatValues2[j], (double)this.floatValues2[j + 2]));
            }
        }

        float f5 = Math.min(var4 * 0.9F / Math.max(f1 - f, 0.0625F), var3 * 0.9F / Math.max(f2 * 2.0F, 0.0625F));
        float f6 = (f + f1) * 0.5F;
        float f7 = (float)Math.sin((double)var5);
        float f8 = (float)Math.cos((double)var5);
        ArrayList<MeleeDraw.SortedFace> arraylist = new ArrayList<>(this.list.size());

        for (MeleeDraw.SortedFace meleedraw$sortedface1 : this.list) {
            float f3 = 0.0F;

            for (int k = 0; k < 4; k++) {
                int l = meleedraw$sortedface1.offset() + k * 5;
                f3 += -this.floatValues2[l] * f7 + this.floatValues2[l + 2] * f8;
            }

            arraylist.add(
                new MeleeDraw.SortedFace(
                    meleedraw$sortedface1.offset(),
                    meleedraw$sortedface1.pipeline(),
                    meleedraw$sortedface1.texture(),
                    f3,
                    this.priv_ybk(meleedraw$sortedface1.offset(), f7, f8)
                )
            );
        }

        arraylist.sort((var0, var1x) -> Float.compare(var1x.depth(), var0.depth()));
        int l1 = Math.round(Math.max(0.0F, Math.min(1.0F, var6)) * 255.0F);
        CosmeticPreviewRenderer cosmeticpreviewrenderer = CosmeticPreviewRenderer.INSTANCE;

        for (MeleeDraw.SortedFace meleedraw$sortedface2 : arraylist) {
            int i2 = Math.round(meleedraw$sortedface2.shade() * 255.0F);
            int i1 = l1 << 24 | i2 << 16 | i2 << 8 | i2;

            for (int j1 = 0; j1 < 4; j1++) {
                int k1 = meleedraw$sortedface2.offset() + j1 * 5;
                float f4 = this.floatValues2[k1] * f8 + this.floatValues2[k1 + 2] * f7;
                this.floatValues[j1 * 5] = var1 + f4 * f5;
                this.floatValues[j1 * 5 + 1] = var2 + (this.floatValues2[k1 + 1] - f6) * f5;
                this.floatValues[j1 * 5 + 2] = -500.0F - (-this.floatValues2[k1] * f7 + this.floatValues2[k1 + 2] * f8) * f5;
                this.floatValues[j1 * 5 + 3] = this.floatValues2[k1 + 3];
                this.floatValues[j1 * 5 + 4] = this.floatValues2[k1 + 4];
            }

            cosmeticpreviewrenderer.quad(meleedraw$sortedface2.pipeline(), meleedraw$sortedface2.texture(), this.floatValues, i1);
        }

        cosmeticpreviewrenderer.submit();
    }

    private void priv_bbl(CapeCosmetic var1) {
        this.renderPipeline = var1.shader == null
            ? CosmeticPreviewRenderer.TEXTURED
            : ("cape_holy".equals(var1.shader) ? CosmeticPreviewRenderer.HOLY : CosmeticPreviewRenderer.STARFIELD);
        this.identifier = var1.shader == null ? var1.texture : null;
        float f = var1.strip.vScale();
        float f1 = var1.strip.vOffset();
        float f2 = -0.3125F;
        float f3 = 0.3125F;
        float f4 = 1.25F;
        float f5 = 0.15F;
        float f6 = 0.18125F;
        float f7 = 0.03125F * f + f1;
        float f8 = 0.53125F * f + f1;
        this.priv_tbl(f3, f6, f2, f6, f4, 0.015625F, 0.171875F, f7, f8);
        this.priv_tbl(f2, f5, f3, f5, f4, 0.1875F, 0.34375F, f7, f8);
        this.priv_tbl(f3, f5, f3, f6, f4, 0.171875F, 0.1875F, f7, f8);
        this.priv_tbl(f2, f6, f2, f5, f4, 0.0F, 0.015625F, f7, f8);
    }

    private void priv_qbl(SkinCosmetic var1) {
        GeoModel geomodel = var1.model();
        if (geomodel != null) {
            var1.pose(geomodel, null, this.skinPose, null);
            this.matrixStack.loadIdentity();
            this.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            this.matrixStack.translate(0.0F, -1.375F, 0.0F);
            this.renderPipeline = CosmeticPreviewRenderer.TEXTURED;
            this.identifier = var1.texture;
            this.geoRenderer.render(geomodel, this.matrixStack.peek(), this, 0, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private void priv_jbl(MeleeSkin var1) {
        GeoModel geomodel = MeleeModels.preview(var1);
        if (geomodel != null) {
            for (GeoBone geobone : geomodel.bones()) {
                geobone.hidden = false;
            }

            priv_hbl(geomodel, LIST);
            priv_hbl(geomodel, var1.variants.getFirst().hiddenBones());
            this.matrixStack.loadIdentity();
            this.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            this.renderPipeline = CosmeticPreviewRenderer.TEXTURED;
            this.identifier = var1.texture;
            this.geoRenderer.render(geomodel, this.matrixStack.peek(), this, 0, 1.0F, 1.0F, 1.0F, 1.0F);
            this.priv_dbl(this.priv_kbl(geomodel));
        }
    }

    private float priv_ybk(int var1, float var2, float var3) {
        float f = this.floatValues2[var1 + 5] - this.floatValues2[var1];
        float f1 = this.floatValues2[var1 + 6] - this.floatValues2[var1 + 1];
        float f2 = this.floatValues2[var1 + 7] - this.floatValues2[var1 + 2];
        float f3 = this.floatValues2[var1 + 15] - this.floatValues2[var1];
        float f4 = this.floatValues2[var1 + 16] - this.floatValues2[var1 + 1];
        float f5 = this.floatValues2[var1 + 17] - this.floatValues2[var1 + 2];
        float f6 = f1 * f5 - f2 * f4;
        float f7 = f2 * f3 - f * f5;
        float f8 = f * f4 - f1 * f3;
        float f9 = (float)Math.sqrt((double)(f6 * f6 + f7 * f7 + f8 * f8));
        if (f9 == 0.0F) {
            return 1.0F;
        } else {
            float f10 = Math.abs(-f6 * var2 + f8 * var3) / f9;
            return 0.6F + 0.39999998F * f10;
        }
    }

    private void priv_abl(
        Identifier var1,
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
        this.renderPipeline = CosmeticPreviewRenderer.TEXTURED;
        this.identifier = var1;
        this.vertex(var2, var3, var4).texture(var16, var15);
        this.vertex(var5, var6, var7).texture(var14, var15);
        this.vertex(var8, var9, var10).texture(var14, var17);
        this.vertex(var11, var12, var13).texture(var16, var17);
    }

    private void priv_bbbk(Identifier var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10) {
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
        this.priv_abl(var1, f3, f1, f5, f, f1, f5, f, f1, f2, f3, f1, f2, f7, f12, f8, f13);
        this.priv_abl(var1, f3, f4, f2, f, f4, f2, f, f4, f5, f3, f4, f5, f8, f13, f9, f12);
        this.priv_abl(var1, f, f1, f2, f, f1, f5, f, f4, f5, f, f4, f2, f6, f13, f7, f14);
        this.priv_abl(var1, f3, f1, f2, f, f1, f2, f, f4, f2, f3, f4, f2, f7, f13, f8, f14);
        this.priv_abl(var1, f3, f1, f5, f3, f1, f2, f3, f4, f2, f3, f4, f5, f8, f13, f10, f14);
        this.priv_abl(var1, f, f1, f5, f3, f1, f5, f3, f4, f5, f, f4, f5, f10, f13, f11, f14);
    }

    private void priv_tbl(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        this.vertex(var1, 0.0F, var2).texture(var6, var8);
        this.vertex(var1, var5, var2).texture(var6, var9);
        this.vertex(var3, var5, var4).texture(var7, var9);
        this.vertex(var3, 0.0F, var4).texture(var7, var8);
    }

    private static void priv_hbl(GeoModel var0, List<String> var1) {
        for (String s : var1) {
            GeoBone geobone = var0.bone(s);
            if (geobone != null) {
                geobone.hidden = true;
            }
        }
    }

    private Vector3f priv_kbl(GeoModel var1) {
        GeoBone geobone = var1.bone("thirdperson_hand");
        if (geobone == null) {
            return null;
        } else {
            this.matrixStack.loadIdentity();
            this.matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            this.geoRenderer.applyBoneChain(this.matrixStack, geobone);
            return this.matrixStack
                .peek()
                .getPositionMatrix()
                .transformPosition(new Vector3f(geobone.pivotX / 16.0F, geobone.pivotY / 16.0F, geobone.pivotZ / 16.0F));
        }
    }

    public VertexConsumer normal(float var1, float var2, float var3) {
        return this;
    }

    public boolean draw(CosmeticItem var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (var1 instanceof MeleeSkin meleeskin && Math.abs(var6) < 0.001F) {
            String s = meleeskin.geometryKey + ":" + meleeskin.texture;
            MeleeDraw.Inner_my meleedraw$inner_my = MAP.get(s);
            if (meleedraw$inner_my != null) {
                this.priv_nbk(meleedraw$inner_my, var2, var3, var4, var5, var7);
                return true;
            }

            meleedraw$inner_my = this.priv_mbk(meleeskin);
            if (meleedraw$inner_my != null) {
                MAP.put(s, meleedraw$inner_my);
                this.priv_nbk(meleedraw$inner_my, var2, var3, var4, var5, var7);
                return true;
            }

            return false;
        }

        this.list.clear();
        this.intValue = 0;
        Objects.requireNonNull(var1);
        switch (var1) {
            case SkinCosmetic skincosmetic:
                this.priv_qbl(skincosmetic);
                break;
            case MeleeSkin meleeskin1:
                this.priv_jbl(meleeskin1);
                break;
            default:
                this.priv_aabk();
        }

        Objects.requireNonNull(var1);
        switch (var1) {
            case CapeCosmetic capecosmetic:
                this.priv_bbl(capecosmetic);
                break;
            case WingCosmetic wingcosmetic:
                this.priv_cbl(wingcosmetic.model, -0.3F);
                break;
            case BackpackCosmetic backpackcosmetic:
                this.priv_cbl(backpackcosmetic.model, -0.3F);
                break;
            case Cosmetic cosmetic:
                this.priv_cbl(cosmetic.model, 0.0F);
                break;
            default:
                break;
        }

        if (this.list.isEmpty()) {
            return false;
        } else {
            this.priv_lbk(var2, var3, var4, var5, var6, var7);
            return true;
        }
    }

    public VertexConsumer vertex(float var1, float var2, float var3) {
        int i = this.intValue & 3;
        if (i == 0) {
            int j = this.list.size() * 20;
            if (j + 20 > this.floatValues2.length) {
                this.floatValues2 = Arrays.copyOf(this.floatValues2, this.floatValues2.length * 2);
            }

            this.list.add(new MeleeDraw.SortedFace(j, this.renderPipeline, this.identifier, 0.0F, 1.0F));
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

    private void priv_dbl(Vector3f var1) {
        Vector3f vector3f = new Vector3f();
        Vector3f vector3f1 = new Vector3f();

        for (MeleeDraw.SortedFace meleedraw$sortedface : this.list) {
            for (int i = 0; i < 4; i++) {
                vector3f.add(
                    this.floatValues2[meleedraw$sortedface.offset() + i * 5],
                    this.floatValues2[meleedraw$sortedface.offset() + i * 5 + 1],
                    this.floatValues2[meleedraw$sortedface.offset() + i * 5 + 2]
                );
            }
        }

        vector3f.div((float)this.list.size() * 4.0F);
        float f3 = 0.0F;
        float f4 = 0.0F;
        float f5 = 0.0F;
        float f = 0.0F;
        float f1 = 0.0F;
        float f2 = 0.0F;

        for (MeleeDraw.SortedFace meleedraw$sortedface1 : this.list) {
            for (int j = 0; j < 4; j++) {
                int k = meleedraw$sortedface1.offset() + j * 5;
                vector3f1.set(this.floatValues2[k], this.floatValues2[k + 1], this.floatValues2[k + 2]).sub(vector3f);
                f3 += vector3f1.x * vector3f1.x;
                f4 += vector3f1.x * vector3f1.y;
                f5 += vector3f1.x * vector3f1.z;
                f += vector3f1.y * vector3f1.y;
                f1 += vector3f1.y * vector3f1.z;
                f2 += vector3f1.z * vector3f1.z;
            }
        }

        Matrix3f matrix3f = new Matrix3f(f3, f4, f5, f4, f, f1, f5, f1, f2);
        Vector3f vector3f2 = new Vector3f(0.3F, 1.0F, 0.2F);

        for (int j1 = 0; j1 < 24; j1++) {
            vector3f2.mul(matrix3f).normalize();
        }

        Vector3f vector3f3 = new Vector3f(vector3f);
        if (var1 != null) {
            vector3f3.sub(var1);
        }

        if (vector3f2.dot(vector3f3) < 0.0F) {
            vector3f2.negate();
        }

        Quaternionf quaternionf = new Quaternionf().rotationTo(vector3f2, new Vector3f(0.0F, -1.0F, 0.0F));

        for (MeleeDraw.SortedFace meleedraw$sortedface2 : this.list) {
            for (int l = 0; l < 4; l++) {
                int i1 = meleedraw$sortedface2.offset() + l * 5;
                quaternionf.transform(vector3f1.set(this.floatValues2[i1], this.floatValues2[i1 + 1], this.floatValues2[i1 + 2]).sub(vector3f));
                this.floatValues2[i1] = vector3f1.x;
                this.floatValues2[i1 + 1] = vector3f1.y;
                this.floatValues2[i1 + 2] = vector3f1.z;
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

        public Inner_my(float[] var1, List<MeleeDraw.SortedFace> var2, float var3, float var4, float var5, float var6) {
            this.data = var1;
            this.sortedFaces = var2;
            this.minY = var3;
            this.maxY = var4;
            this.midY = var5;
            this.radius = var6;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record SortedFace(int offset, RenderPipeline pipeline, Identifier texture, float depth, float shade) {
    }
}
