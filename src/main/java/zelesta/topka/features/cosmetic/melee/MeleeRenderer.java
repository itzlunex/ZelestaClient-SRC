package zelesta.topka.features.cosmetic.melee;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.util.Util;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.component.DataComponentTypes;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.mixins.HeldItemRendererAccessor;
import zelesta.topka.features.cosmetic.CosmeticResources;
import zelesta.topka.features.cosmetic.CosmeticSlot;
import zelesta.topka.features.cosmetic.CosmeticsManager;

@Environment(EnvType.CLIENT)
public final class MeleeRenderer {
    private static final float FLOAT_VALUE = -0.6F;
    private static final float FLOAT_VALUE_2 = -0.5F;
    private static final float FLOAT_VALUE_3 = -0.8F;
    private static final float FLOAT_VALUE_4 = 0.1F;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET})
            .withLocation(CosmeticResources.id("pipeline/melee_holy"))
            .withVertexShader(CosmeticResources.id("core/melee_holy"))
            .withFragmentShader(CosmeticResources.id("core/melee_holy"))
            .withSampler("Sampler0")
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, DrawMode.QUADS)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withCull(false)
            .build()
    );
    private static final Function<Identifier, RenderLayer> FUNCTION = Util.memoize(
        var0 -> RenderLayer.of(
                "zelesta_melee_holy", RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", var0).translucent().build()
            )
    );
    private static final MeleeRenderer.Inner_mz INNER_MZ = new MeleeRenderer.Inner_mz();
    private static final MeleeRenderer.Inner_mz INNER_MZ_2 = new MeleeRenderer.Inner_mz();
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Matrix4f MATRIX4F_2 = new Matrix4f();
    private static final Matrix3f MATRIX3F = new Matrix3f();
    private static final Quaternionf QUATERNIONF = new Quaternionf();
    private static final Vector3f VECTOR3F = new Vector3f();
    private static boolean[] flags = new boolean[0];
    private static String text;
    private static boolean flag;
    private static boolean flag2;
    private static boolean flag3;
    private static MeleeModel meleeModel;
    private static ItemStack itemStack;
    private static Hand hand = Hand.OFF_HAND;
    private static float floatValue;

    private MeleeRenderer() {
    }

    public static boolean active() {
        return CosmeticsManager.equipped(CosmeticSlot.MELEE) != null;
    }

    public static boolean handlesFirstPerson() {
        return CosmeticsManager.meleeFirstPerson() && handlesAnyHand();
    }

    public static boolean handlesAnyHand() {
        return active() && (holdsSkinnedItem(Hand.MAIN_HAND) || holdsSkinnedItem(Hand.OFF_HAND));
    }

    public static boolean handlesThirdPerson() {
        return CosmeticsManager.meleeThirdPerson() && handlesAnyHand();
    }

    private static void priv_dbs(MeleeRenderer.Inner_mz var0, MeleeModel var1, MeleeSkin var2, MatrixStack var3, OrderedRenderCommandQueue var4, int var5, boolean var6) {
        priv_qbs(var1, var2);
        priv_rbs(var0, var1, RenderLayers.entityTranslucent(var2.texture), var3, var4, var5, false, var6);
        if (flag) {
            priv_rbs(var0, var1, FUNCTION.apply(var2.texture), var3, var4, var5, true, var6);
        }
    }

    private static boolean priv_aabr(PlayerEntity var0, Hand var1) {
        if (!usesHand(var0, var1)) {
            return false;
        } else {
            UseAction useaction = var0.getStackInHand(var1).getUseAction();
            return useaction == UseAction.EAT || useaction == UseAction.DRINK;
        }
    }

    private static void priv_bbs(MeleeModel var0, MeleeController var1, MatrixStack var2) {
        int i = var0.cameraBone;
        if (i >= 0) {
            float[] afloat = var1.pose();
            int j = i * 9;
            if (j + 9 <= afloat.length) {
                var2.translate(afloat[j + 3] / 16.0F, -afloat[j + 4] / 16.0F, -afloat[j + 5] / 16.0F);
                var2.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-afloat[j + 2]));
                var2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(afloat[j + 1]));
                var2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(afloat[j]));
            }
        }
    }

    private static void priv_jbs(MeleeModel var0, int var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float f = var0.pivotX(var1) / 16.0F;
        float f1 = var0.pivotY(var1) / 16.0F;
        float f2 = var0.pivotZ(var1) / 16.0F;
        MATRIX4F.translate(f, f1, f2);
        MATRIX4F.rotate(QUATERNIONF.rotationZ(var4).rotateY(var3).rotateX(var2));
        MATRIX4F.scale(var5, var6, var7);
        MATRIX4F.translate(-f, -f1, -f2);
    }

    private static void priv_rbs(
        MeleeRenderer.Inner_mz var0, MeleeModel var1, RenderLayer var2, MatrixStack var3, OrderedRenderCommandQueue var4, int var5, boolean var6, boolean var7
    ) {
        boolean[] aboolean = flags;
        var4.submitCustom(var3, var2, (var6xx, var7xx) -> {
            for (int i = 0; i < var1.boneCount(); i++) {
                float[] afloat = var1.mesh(i);
                if (afloat != null && var0.visible[i] && aboolean[i] == var6) {
                    Matrix4f matrix4f = var0.combined[i].set(var6xx.getPositionMatrix()).mul(var0.world[i]);
                    Matrix3f matrix3f = var0.normals[i].set(var6xx.getNormalMatrix()).mul(MATRIX3F.set(var0.world[i]));

                    for (int b0 = 0; b0 < afloat.length; b0 += 32) {
                        for (int j = 0; j < 4; j++) {
                            int k = var7 ? 3 - j : j;
                            priv_zbs(var7xx, matrix4f, matrix3f, afloat, b0 + k * 8, var5);
                        }
                    }
                }
            }
        });
    }

    public static boolean usesHand(PlayerEntity var0, Hand var1) {
        return var0 != null && var0.isUsingItem() && var0.getActiveHand() == var1;
    }

    public static void beginHands() {
        meleeModel = null;
        itemStack = null;
        flag2 = false;
    }

    private static void priv_kbs(MeleeRenderer.Inner_mz var0, MeleeModel var1) {
        if (var1.rightHandBone >= 0) {
            var0.visible[var1.rightHandBone] = false;
        }

        if (var1.leftHandBone >= 0) {
            var0.visible[var1.leftHandBone] = false;
        }
    }

    private static Hand priv_ybr(Hand var0) {
        return var0 == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
    }

    private static void priv_cbs(MeleeRenderer.Inner_mz var0, MeleeModel var1, float[] var2, boolean[] var3) {
        int i = var1.boneCount();
        var0.ensureCapacity(i);
        float f = (float) (Math.PI / 180.0);

        for (int j = 0; j < i; j++) {
            var0.visible[j] = j >= var3.length || !var3[j];
            int k = j * 9;
            MATRIX4F.identity().translate(-var2[k + 3] / 16.0F, var2[k + 4] / 16.0F, var2[k + 5] / 16.0F);
            priv_jbs(
                var1,
                j,
                var1.restRotation(j, 0) - var2[k] * f,
                var1.restRotation(j, 1) - var2[k + 1] * f,
                var1.restRotation(j, 2) + var2[k + 2] * f,
                var2[k + 6],
                var2[k + 7],
                var2[k + 8]
            );
            priv_hbs(var0, var1, j);
        }

        priv_kbs(var0, var1);
    }

    private static void priv_bbbr(AbstractClientPlayerEntity var0, Hand var1, Arm var2, MatrixStack var3) {
        if (priv_aabr(var0, var1)) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            ((HeldItemRendererAccessor)minecraftclient.getEntityRenderDispatcher().getHeldItemRenderer())
                .zelesta$applyEatOrDrinkTransformation(var3, minecraftclient.getRenderTickCounter().getTickProgress(false), var2, var0.getStackInHand(var1), var0);
        }
    }

    private static void priv_hbs(MeleeRenderer.Inner_mz var0, MeleeModel var1, int var2) {
        int i = var1.parentOf(var2);
        if (i < 0) {
            var0.world[var2].set(MATRIX4F);
        } else {
            var0.world[var2].set(var0.world[i]).mul(MATRIX4F);
        }
    }

    private static void priv_qbs(MeleeModel var0, MeleeSkin var1) {
        int i = var0.boneCount();
        if (!var1.key().equals(text) || flags.length != i) {
            text = var1.key();
            flags = new boolean[i];
            flag = var0.markBranches(var1.holyBones, flags);
        }
    }

    private static void priv_zbs(VertexConsumer var0, Matrix4f var1, Matrix3f var2, float[] var3, int var4, int var5) {
        VECTOR3F.set(var3[var4 + 5], var3[var4 + 6], var3[var4 + 7]).mul(var2).normalize();
        var0.vertex(var1, var3[var4], var3[var4 + 1], var3[var4 + 2])
            .color(1.0F, 1.0F, 1.0F, 1.0F)
            .texture(var3[var4 + 3], var3[var4 + 4])
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(var5)
            .normal(VECTOR3F.x, VECTOR3F.y, VECTOR3F.z);
    }

    private static void priv_abs(MeleeModel var0, MeleeController var1, boolean var2, float var3, MatrixStack var4) {
        var4.translate(0.0F, var3 * -0.6F, 0.0F);
        if (var2) {
            var4.scale(-1.0F, 1.0F, 1.0F);
        }

        float f = CosmeticsManager.meleeViewScale();
        if (f != 1.0F) {
            var4.translate(0.0F, -0.5F, -0.8F);
            var4.scale(f, f, f);
            var4.translate(0.0F, 0.5F, 0.8F);
        }

        priv_bbs(var0, var1, var4);
        priv_tbs(var0, var4);
    }

    public static boolean appliesTo(ItemStack var0) {
        return var0 != null && !var0.isEmpty() && var0.isIn(ItemTags.SWORDS);
    }

    private static void priv_tbs(MeleeModel var0, MatrixStack var1) {
        int i = var0.viewAnchorBone;
        if (i >= 0) {
            var1.translate(-var0.pivotX(i) / 16.0F, -var0.pivotY(i) / 16.0F, -var0.pivotZ(i) / 16.0F);
        }
    }

    private static void priv_sbs(MeleeRenderer.Inner_mz var0, int var1, boolean var2, boolean var3, AbstractClientPlayerEntity var4, MatrixStack var5, OrderedRenderCommandQueue var6, int var7) {
        if (var1 >= 0) {
            PlayerEntityRenderer playerentityrenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getPlayerRenderer(var4);
            if (playerentityrenderer != null) {
                Identifier identifier = var4.getSkin().body().texturePath();
                var5.push();
                var5.multiplyPositionMatrix(MATRIX4F_2.set(var0.world[var1]).translate(var2 ? -0.0625F : 0.0625F, 0.5F, 0.0F));
                if (var3) {
                    var5.scale(-1.0F, 1.0F, 1.0F);
                }

                if (var2 != var3) {
                    playerentityrenderer.renderRightArm(var5, var6, var7, identifier, var4.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE));
                } else {
                    playerentityrenderer.renderLeftArm(var5, var6, var7, identifier, var4.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE));
                }

                var5.pop();
            }
        }
    }

    public static boolean renderFirstPerson(AbstractClientPlayerEntity var0, Hand var1, MatrixStack var2, OrderedRenderCommandQueue var3, int var4, float var5) {
        MeleeSkin meleeskin = CosmeticsManager.equipped(CosmeticSlot.MELEE);
        if (meleeskin == null) {
            return false;
        } else {
            Arm arm = var1 == Hand.MAIN_HAND ? var0.getMainArm() : var0.getMainArm().getOpposite();
            boolean flagx = arm == Arm.LEFT;
            boolean flag1 = !flag2;
            MeleeController meleecontroller = flag1 ? MeleeController.MAIN : MeleeController.OFF_HAND;
            MeleeModel meleemodel = meleecontroller.prepare(var0, var1);
            if (meleemodel == null) {
                return false;
            } else {
                MeleeRenderer.Inner_mz meleerenderer$inner_mz = flag1 ? INNER_MZ : INNER_MZ_2;
                boolean flag2x = priv_aabr(var0, priv_ybr(var1));
                var2.push();
                priv_abs(meleemodel, meleecontroller, flagx, var5, var2);
                priv_cbs(meleerenderer$inner_mz, meleemodel, meleecontroller.pose(), meleecontroller.hidden());
                priv_dbs(meleerenderer$inner_mz, meleemodel, meleeskin, var2, var3, var4, flagx);
                if (flag1) {
                    priv_sbs(meleerenderer$inner_mz, meleemodel.rightHandBone, true, flagx, var0, var2, var3, var4);
                    if (!flag2x) {
                        priv_sbs(meleerenderer$inner_mz, meleemodel.leftHandBone, false, flagx, var0, var2, var3, var4);
                    }
                }

                var2.pop();
                if (flag1 && flag2x) {
                    var2.push();
                    priv_bbbr(var0, priv_ybr(var1), arm.getOpposite(), var2);
                    priv_abs(meleemodel, meleecontroller, flagx, var5, var2);
                    priv_sbs(meleerenderer$inner_mz, meleemodel.leftHandBone, false, flagx, var0, var2, var3, var4);
                    var2.pop();
                }

                if (flag1) {
                    flag2 = true;
                    flag3 = flagx;
                    meleeModel = meleemodel;
                }

                return true;
            }
        }
    }

    public static boolean rendersThirdPerson(ItemStack var0) {
        return active() && CosmeticsManager.meleeThirdPerson() && appliesTo(var0);
    }

    public static boolean renderThirdPerson(AbstractClientPlayerEntity var0, PlayerEntityModel var1, PlayerEntityRenderState var2, Arm var3, MatrixStack var4, OrderedRenderCommandQueue var5, int var6) {
        MeleeSkin meleeskin = CosmeticsManager.equipped(CosmeticSlot.MELEE);
        Hand handx = var3 == var0.getMainArm() ? Hand.MAIN_HAND : Hand.OFF_HAND;
        MeleeModel meleemodel = meleeskin == null ? null : MeleeController.MAIN.prepare(var0, handx);
        if (meleeskin != null && meleemodel != null && meleemodel.rightHandBone >= 0) {
            priv_cbs(INNER_MZ_2, meleemodel, MeleeController.MAIN.pose(), MeleeController.MAIN.hidden());
            boolean flagx = var3 == Arm.LEFT;
            ModelTransform modeltransform = var1.rightArm.getDefaultTransform();
            var4.push();
            var1.setArmAngle(var2, var3, var4);
            if (flagx) {
                var4.scale(-1.0F, 1.0F, 1.0F);
            }

            var4.multiplyPositionMatrix(
                MATRIX4F_2.set(INNER_MZ_2.world[meleemodel.rightHandBone])
                    .translate(-0.0625F, 0.5F, 0.0F)
                    .translate(modeltransform.x() / 16.0F, modeltransform.y() / 16.0F, modeltransform.z() / 16.0F)
                    .rotate(QUATERNIONF.rotationZYX(0.1F, modeltransform.yaw(), modeltransform.pitch()))
                    .invert()
            );
            priv_dbs(INNER_MZ_2, meleemodel, meleeskin, var4, var5, var6, flagx);
            var4.pop();
            return true;
        } else {
            return false;
        }
    }

    public static boolean deferHandItem(ItemStack var0, Hand var1, float var2) {
        MeleeSkin meleeskin = CosmeticsManager.equipped(CosmeticSlot.MELEE);
        if (meleeskin != null && MeleeModels.get(meleeskin) != null) {
            itemStack = var0;
            hand = var1;
            floatValue = var2;
            return true;
        } else {
            return false;
        }
    }

    public static boolean hidesEmptyMainHand(AbstractClientPlayerEntity var0, Hand var1, ItemStack var2) {
        return var2 != null && var2.isEmpty() && var0 != null && var1 == Hand.MAIN_HAND && rendersFirstPerson(var0.getOffHandStack());
    }

    public static boolean holdsSkinnedItem(Hand var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return minecraftclient.player != null && appliesTo(minecraftclient.player.getStackInHand(var0));
    }

    public static boolean rendersFirstPerson(ItemStack var0) {
        return active() && CosmeticsManager.meleeFirstPerson() && appliesTo(var0);
    }

    public static void flushHandItem(HeldItemRenderer var0, AbstractClientPlayerEntity var1, MatrixStack var2, OrderedRenderCommandQueue var3, int var4) {
        ItemStack itemstack = itemStack;
        MeleeModel meleemodel = meleeModel;
        itemStack = null;
        if (itemstack != null && meleemodel != null) {
            int i = meleemodel.leftHandBone;
            PlayerEntityRenderer playerentityrenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getPlayerRenderer(var1);
            if (i >= 0 && i < INNER_MZ.world.length && playerentityrenderer != null) {
                PlayerEntityModel playerentitymodel = (PlayerEntityModel)playerentityrenderer.getModel();
                ModelTransform modeltransform = (flag3 ? playerentitymodel.rightArm : playerentitymodel.leftArm).getDefaultTransform();
                Arm arm = hand == Hand.MAIN_HAND ? var1.getMainArm() : var1.getMainArm().getOpposite();
                var2.push();
                priv_bbbr(var1, hand, arm, var2);
                priv_abs(meleemodel, MeleeController.MAIN, flag3, floatValue, var2);
                var2.multiplyPositionMatrix(MATRIX4F_2.set(INNER_MZ.world[i]).translate(0.0625F, 0.5F, 0.0F));
                if (flag3) {
                    var2.scale(-1.0F, 1.0F, 1.0F);
                }

                var2.translate(modeltransform.x() / 16.0F, modeltransform.y() / 16.0F, modeltransform.z() / 16.0F);
                var2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
                var2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                var2.translate((flag3 ? 1.0F : -1.0F) / 16.0F, 0.125F, -0.625F);
                var0.renderItem(var1, itemstack, flag3 ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, var2, var3, var4);
                var2.pop();
            }
        }
    }

    public static boolean attachesHandItem(AbstractClientPlayerEntity var0, Hand var1, ItemStack var2) {
        return var0 != null
                && var2 != null
                && !var2.isEmpty()
                && !var2.contains(DataComponentTypes.MAP_ID)
                && !var2.contains(DataComponentTypes.BLOCKS_ATTACKS)
                && CosmeticsManager.meleeFirstPerson()
                && active()
            ? holdsSkinnedItem(priv_ybr(var1)) && (!usesHand(var0, var1) || priv_aabr(var0, var1))
            : false;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_mz {
        public Matrix4f[] world = new Matrix4f[0];
        public Matrix4f[] combined = new Matrix4f[0];
        public Matrix3f[] normals = new Matrix3f[0];
        public boolean[] visible = new boolean[0];

        public void ensureCapacity(int var1) {
            if (this.world.length < var1) {
                this.world = priv_tbr(this.world, var1);
                this.combined = priv_tbr(this.combined, var1);
                Matrix3f[] amatrix3f = new Matrix3f[var1];
                System.arraycopy(this.normals, 0, amatrix3f, 0, this.normals.length);

                for (int i = this.normals.length; i < var1; i++) {
                    amatrix3f[i] = new Matrix3f();
                }

                this.normals = amatrix3f;
                this.visible = new boolean[var1];
            }
        }

        private static Matrix4f[] priv_tbr(Matrix4f[] var0, int var1) {
            Matrix4f[] amatrix4f = new Matrix4f[var1];
            System.arraycopy(var0, 0, amatrix4f, 0, var0.length);

            for (int i = var0.length; i < var1; i++) {
                amatrix4f[i] = new Matrix4f();
            }

            return amatrix4f;
        }
    }
}
