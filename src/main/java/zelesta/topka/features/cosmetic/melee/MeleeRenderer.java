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
        id -> RenderLayer.of(
                "zelesta_melee_holy", RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", id).translucent().build()
            )
    );
    private static final MeleeRenderer.Inner_mz INNER_MZ = new MeleeRenderer.Inner_mz();
    private static final MeleeRenderer.Inner_mz INNER_MZ_2 = new MeleeRenderer.Inner_mz();
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Matrix4f MATRIX4F_2 = new Matrix4f();
    private static final Matrix3f MATRIX3F = new Matrix3f();
    private static final Quaternionf QUATERNIONF = new Quaternionf();
    private static final Vector3f VECTOR3F = new Vector3f();
    private static boolean[] hidden = new boolean[0];
    private static String text;
    private static boolean flag;
    private static boolean flag2;
    private static boolean flag3;
    private static MeleeModel meleeModel;
    private static ItemStack stackInHand;
    private static Hand offHand = Hand.OFF_HAND;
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

    private static void submitModel(MeleeRenderer.Inner_mz inner, MeleeModel meleeModel, MeleeSkin meleeSkin, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var5, boolean var6) {
        updateHiddenBones(meleeModel, meleeSkin);
        submitMesh(inner, meleeModel, RenderLayers.entityTranslucent(meleeSkin.texture), matrices, orderedRenderCommandQueue, var5, false, var6);
        if (flag) {
            submitMesh(inner, meleeModel, FUNCTION.apply(meleeSkin.texture), matrices, orderedRenderCommandQueue, var5, true, var6);
        }
    }

    private static boolean isConsuming(PlayerEntity player, Hand offHand) {
        if (!usesHand(player, offHand)) {
            return false;
        } else {
            UseAction useAction = player.getStackInHand(offHand).getUseAction();
            return useAction == UseAction.EAT || useAction == UseAction.DRINK;
        }
    }

    private static void applyCameraBone(MeleeModel meleeModel, MeleeController main, MatrixStack matrices) {
        int cameraBone = meleeModel.cameraBone;
        if (cameraBone >= 0) {
            float[] pose = main.pose();
            int j = cameraBone * 9;
            if (j + 9 <= pose.length) {
                matrices.translate(pose[j + 3] / 16.0F, -pose[j + 4] / 16.0F, -pose[j + 5] / 16.0F);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-pose[j + 2]));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(pose[j + 1]));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pose[j]));
            }
        }
    }

    private static void rotateAroundPivot(MeleeModel meleeModel, int viewAnchorBone, float var2, float var3, float var4, float var5, float var6, float var7) {
        float f = meleeModel.pivotX(viewAnchorBone) / 16.0F;
        float f1 = meleeModel.pivotY(viewAnchorBone) / 16.0F;
        float f2 = meleeModel.pivotZ(viewAnchorBone) / 16.0F;
        MATRIX4F.translate(f, f1, f2);
        MATRIX4F.rotate(QUATERNIONF.rotationZ(var4).rotateY(var3).rotateX(var2));
        MATRIX4F.scale(var5, var6, var7);
        MATRIX4F.translate(-f, -f1, -f2);
    }

    private static void submitMesh(
        MeleeRenderer.Inner_mz inner, MeleeModel meleeModel, RenderLayer renderLayer, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var5, boolean var6, boolean var7
    ) {
        boolean[] hidden2 = hidden;
        orderedRenderCommandQueue.submitCustom(matrices, renderLayer, (entry, consumer) -> {
            for (int i = 0; i < meleeModel.boneCount(); i++) {
                float[] afloat = meleeModel.mesh(i);
                if (afloat != null && inner.visible[i] && hidden2[i] == var6) {
                    Matrix4f matrix = inner.combined[i].set(entry.getPositionMatrix()).mul(inner.world[i]);
                    Matrix3f matrix3f = inner.normals[i].set(entry.getNormalMatrix()).mul(MATRIX3F.set(inner.world[i]));

                    for (int b0 = 0; b0 < afloat.length; b0 += 32) {
                        for (int j = 0; j < 4; j++) {
                            int k = var7 ? 3 - j : j;
                            putVertex(consumer, matrix, matrix3f, afloat, b0 + k * 8, var5);
                        }
                    }
                }
            }
        });
    }

    public static boolean usesHand(PlayerEntity player, Hand offHand) {
        return player != null && player.isUsingItem() && player.getActiveHand() == offHand;
    }

    public static void beginHands() {
        meleeModel = null;
        stackInHand = null;
        flag2 = false;
    }

    private static void hideArms(MeleeRenderer.Inner_mz inner, MeleeModel meleeModel) {
        if (meleeModel.rightHandBone >= 0) {
            inner.visible[meleeModel.rightHandBone] = false;
        }

        if (meleeModel.leftHandBone >= 0) {
            inner.visible[meleeModel.leftHandBone] = false;
        }
    }

    private static Hand oppositeHand(Hand offHand) {
        return offHand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
    }

    private static void computeWorldMatrices(MeleeRenderer.Inner_mz inner, MeleeModel meleeModel, float[] pose, boolean[] hidden) {
        int boneCount = meleeModel.boneCount();
        inner.ensureCapacity(boneCount);
        float f = (float) (Math.PI / 180.0);

        for (int viewAnchorBone = 0; viewAnchorBone < boneCount; viewAnchorBone++) {
            inner.visible[viewAnchorBone] = viewAnchorBone >= hidden.length || !hidden[viewAnchorBone];
            int k = viewAnchorBone * 9;
            MATRIX4F.identity().translate(-pose[k + 3] / 16.0F, pose[k + 4] / 16.0F, pose[k + 5] / 16.0F);
            rotateAroundPivot(
                meleeModel,
                viewAnchorBone,
                meleeModel.restRotation(viewAnchorBone, 0) - pose[k] * f,
                meleeModel.restRotation(viewAnchorBone, 1) - pose[k + 1] * f,
                meleeModel.restRotation(viewAnchorBone, 2) + pose[k + 2] * f,
                pose[k + 6],
                pose[k + 7],
                pose[k + 8]
            );
            attachToParent(inner, meleeModel, viewAnchorBone);
        }

        hideArms(inner, meleeModel);
    }

    private static void applyConsumeTransform(AbstractClientPlayerEntity player, Hand offHand, Arm opposite, MatrixStack matrices) {
        if (isConsuming(player, offHand)) {
            MinecraftClient client = MinecraftClient.getInstance();
            ((HeldItemRendererAccessor)client.getEntityRenderDispatcher().getHeldItemRenderer())
                .zelesta$applyEatOrDrinkTransformation(matrices, client.getRenderTickCounter().getTickProgress(false), opposite, player.getStackInHand(offHand), player);
        }
    }

    private static void attachToParent(MeleeRenderer.Inner_mz inner, MeleeModel meleeModel, int viewAnchorBone) {
        int i = meleeModel.parentOf(viewAnchorBone);
        if (i < 0) {
            inner.world[viewAnchorBone].set(MATRIX4F);
        } else {
            inner.world[viewAnchorBone].set(inner.world[i]).mul(MATRIX4F);
        }
    }

    private static void updateHiddenBones(MeleeModel meleeModel, MeleeSkin meleeSkin) {
        int boneCount = meleeModel.boneCount();
        if (!meleeSkin.key().equals(text) || hidden.length != boneCount) {
            text = meleeSkin.key();
            hidden = new boolean[boneCount];
            flag = meleeModel.markBranches(meleeSkin.holyBones, hidden);
        }
    }

    private static void putVertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f matrix3f, float[] var3, int var4, int var5) {
        VECTOR3F.set(var3[var4 + 5], var3[var4 + 6], var3[var4 + 7]).mul(matrix3f).normalize();
        consumer.vertex(matrix, var3[var4], var3[var4 + 1], var3[var4 + 2])
            .color(1.0F, 1.0F, 1.0F, 1.0F)
            .texture(var3[var4 + 3], var3[var4 + 4])
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(var5)
            .normal(VECTOR3F.x, VECTOR3F.y, VECTOR3F.z);
    }

    private static void applyViewTransform(MeleeModel meleeModel, MeleeController main, boolean var2, float var3, MatrixStack matrices) {
        matrices.translate(0.0F, var3 * -0.6F, 0.0F);
        if (var2) {
            matrices.scale(-1.0F, 1.0F, 1.0F);
        }

        float meleeViewScale = CosmeticsManager.meleeViewScale();
        if (meleeViewScale != 1.0F) {
            matrices.translate(0.0F, -0.5F, -0.8F);
            matrices.scale(meleeViewScale, meleeViewScale, meleeViewScale);
            matrices.translate(0.0F, 0.5F, 0.8F);
        }

        applyCameraBone(meleeModel, main, matrices);
        moveToViewAnchor(meleeModel, matrices);
    }

    public static boolean appliesTo(ItemStack stackInHand) {
        return stackInHand != null && !stackInHand.isEmpty() && stackInHand.isIn(ItemTags.SWORDS);
    }

    private static void moveToViewAnchor(MeleeModel meleeModel, MatrixStack matrices) {
        int viewAnchorBone = meleeModel.viewAnchorBone;
        if (viewAnchorBone >= 0) {
            matrices.translate(-meleeModel.pivotX(viewAnchorBone) / 16.0F, -meleeModel.pivotY(viewAnchorBone) / 16.0F, -meleeModel.pivotZ(viewAnchorBone) / 16.0F);
        }
    }

    private static void submitArm(MeleeRenderer.Inner_mz inner, int leftHandBone, boolean var2, boolean var3, AbstractClientPlayerEntity player, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var7) {
        if (leftHandBone >= 0) {
            PlayerEntityRenderer playerRenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getPlayerRenderer(player);
            if (playerRenderer != null) {
                Identifier id = player.getSkin().body().texturePath();
                matrices.push();
                matrices.multiplyPositionMatrix(MATRIX4F_2.set(inner.world[leftHandBone]).translate(var2 ? -0.0625F : 0.0625F, 0.5F, 0.0F));
                if (var3) {
                    matrices.scale(-1.0F, 1.0F, 1.0F);
                }

                if (var2 != var3) {
                    playerRenderer.renderRightArm(matrices, orderedRenderCommandQueue, var7, id, player.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE));
                } else {
                    playerRenderer.renderLeftArm(matrices, orderedRenderCommandQueue, var7, id, player.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE));
                }

                matrices.pop();
            }
        }
    }

    public static boolean renderFirstPerson(AbstractClientPlayerEntity player, Hand offHand, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var4, float var5) {
        MeleeSkin meleeSkin = CosmeticsManager.equipped(CosmeticSlot.MELEE);
        if (meleeSkin == null) {
            return false;
        } else {
            Arm arm = offHand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
            boolean flagx = arm == Arm.LEFT;
            boolean flag1 = !flag2;
            MeleeController main = flag1 ? MeleeController.MAIN : MeleeController.OFF_HAND;
            MeleeModel meleeModel2 = main.prepare(player, offHand);
            if (meleeModel2 == null) {
                return false;
            } else {
                MeleeRenderer.Inner_mz inner = flag1 ? INNER_MZ : INNER_MZ_2;
                boolean isConsuming = isConsuming(player, oppositeHand(offHand));
                matrices.push();
                applyViewTransform(meleeModel2, main, flagx, var5, matrices);
                computeWorldMatrices(inner, meleeModel2, main.pose(), main.hidden());
                submitModel(inner, meleeModel2, meleeSkin, matrices, orderedRenderCommandQueue, var4, flagx);
                if (flag1) {
                    submitArm(inner, meleeModel2.rightHandBone, true, flagx, player, matrices, orderedRenderCommandQueue, var4);
                    if (!isConsuming) {
                        submitArm(inner, meleeModel2.leftHandBone, false, flagx, player, matrices, orderedRenderCommandQueue, var4);
                    }
                }

                matrices.pop();
                if (flag1 && isConsuming) {
                    matrices.push();
                    applyConsumeTransform(player, oppositeHand(offHand), arm.getOpposite(), matrices);
                    applyViewTransform(meleeModel2, main, flagx, var5, matrices);
                    submitArm(inner, meleeModel2.leftHandBone, false, flagx, player, matrices, orderedRenderCommandQueue, var4);
                    matrices.pop();
                }

                if (flag1) {
                    flag2 = true;
                    flag3 = flagx;
                    meleeModel = meleeModel2;
                }

                return true;
            }
        }
    }

    public static boolean rendersThirdPerson(ItemStack stackInHand) {
        return active() && CosmeticsManager.meleeThirdPerson() && appliesTo(stackInHand);
    }

    public static boolean renderThirdPerson(AbstractClientPlayerEntity player, PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState, Arm arm, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var6) {
        MeleeSkin meleeSkin = CosmeticsManager.equipped(CosmeticSlot.MELEE);
        Hand offHand = arm == player.getMainArm() ? Hand.MAIN_HAND : Hand.OFF_HAND;
        MeleeModel meleeModel = meleeSkin == null ? null : MeleeController.MAIN.prepare(player, offHand);
        if (meleeSkin != null && meleeModel != null && meleeModel.rightHandBone >= 0) {
            computeWorldMatrices(INNER_MZ_2, meleeModel, MeleeController.MAIN.pose(), MeleeController.MAIN.hidden());
            boolean flagx = arm == Arm.LEFT;
            ModelTransform defaultTransform = playerEntityModel.rightArm.getDefaultTransform();
            matrices.push();
            playerEntityModel.setArmAngle(playerEntityRenderState, arm, matrices);
            if (flagx) {
                matrices.scale(-1.0F, 1.0F, 1.0F);
            }

            matrices.multiplyPositionMatrix(
                MATRIX4F_2.set(INNER_MZ_2.world[meleeModel.rightHandBone])
                    .translate(-0.0625F, 0.5F, 0.0F)
                    .translate(defaultTransform.x() / 16.0F, defaultTransform.y() / 16.0F, defaultTransform.z() / 16.0F)
                    .rotate(QUATERNIONF.rotationZYX(0.1F, defaultTransform.yaw(), defaultTransform.pitch()))
                    .invert()
            );
            submitModel(INNER_MZ_2, meleeModel, meleeSkin, matrices, orderedRenderCommandQueue, var6, flagx);
            matrices.pop();
            return true;
        } else {
            return false;
        }
    }

    public static boolean deferHandItem(ItemStack offHandStack, Hand offHand2, float var2) {
        MeleeSkin meleeSkin = CosmeticsManager.equipped(CosmeticSlot.MELEE);
        if (meleeSkin != null && MeleeModels.get(meleeSkin) != null) {
            stackInHand = offHandStack;
            offHand = offHand2;
            floatValue = var2;
            return true;
        } else {
            return false;
        }
    }

    public static boolean hidesEmptyMainHand(AbstractClientPlayerEntity player, Hand offHand, ItemStack offHandStack) {
        return offHandStack != null && offHandStack.isEmpty() && player != null && offHand == Hand.MAIN_HAND && rendersFirstPerson(player.getOffHandStack());
    }

    public static boolean holdsSkinnedItem(Hand offHand) {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null && appliesTo(client.player.getStackInHand(offHand));
    }

    public static boolean rendersFirstPerson(ItemStack offHandStack) {
        return active() && CosmeticsManager.meleeFirstPerson() && appliesTo(offHandStack);
    }

    public static void flushHandItem(HeldItemRenderer heldItemRenderer, AbstractClientPlayerEntity player, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var4) {
        ItemStack offHandStack = stackInHand;
        MeleeModel meleeModel2 = meleeModel;
        stackInHand = null;
        if (offHandStack != null && meleeModel2 != null) {
            int leftHandBone = meleeModel2.leftHandBone;
            PlayerEntityRenderer playerRenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getPlayerRenderer(player);
            if (leftHandBone >= 0 && leftHandBone < INNER_MZ.world.length && playerRenderer != null) {
                PlayerEntityModel model = (PlayerEntityModel)playerRenderer.getModel();
                ModelTransform defaultTransform = (flag3 ? model.rightArm : model.leftArm).getDefaultTransform();
                Arm opposite = offHand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
                matrices.push();
                applyConsumeTransform(player, offHand, opposite, matrices);
                applyViewTransform(meleeModel2, MeleeController.MAIN, flag3, floatValue, matrices);
                matrices.multiplyPositionMatrix(MATRIX4F_2.set(INNER_MZ.world[leftHandBone]).translate(0.0625F, 0.5F, 0.0F));
                if (flag3) {
                    matrices.scale(-1.0F, 1.0F, 1.0F);
                }

                matrices.translate(defaultTransform.x() / 16.0F, defaultTransform.y() / 16.0F, defaultTransform.z() / 16.0F);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                matrices.translate((flag3 ? 1.0F : -1.0F) / 16.0F, 0.125F, -0.625F);
                heldItemRenderer.renderItem(player, offHandStack, flag3 ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, matrices, orderedRenderCommandQueue, var4);
                matrices.pop();
            }
        }
    }

    public static boolean attachesHandItem(AbstractClientPlayerEntity player, Hand offHand, ItemStack offHandStack) {
        return player != null
                && offHandStack != null
                && !offHandStack.isEmpty()
                && !offHandStack.contains(DataComponentTypes.MAP_ID)
                && !offHandStack.contains(DataComponentTypes.BLOCKS_ATTACKS)
                && CosmeticsManager.meleeFirstPerson()
                && active()
            ? holdsSkinnedItem(oppositeHand(offHand)) && (!usesHand(player, offHand) || isConsuming(player, offHand))
            : false;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_mz {
        public Matrix4f[] world = new Matrix4f[0];
        public Matrix4f[] combined = new Matrix4f[0];
        public Matrix3f[] normals = new Matrix3f[0];
        public boolean[] visible = new boolean[0];

        public void ensureCapacity(int boneCount) {
            if (this.world.length < boneCount) {
                this.world = growMatrices(this.world, boneCount);
                this.combined = growMatrices(this.combined, boneCount);
                Matrix3f[] normals = new Matrix3f[boneCount];
                System.arraycopy(this.normals, 0, normals, 0, this.normals.length);

                for (int normalCount = this.normals.length; normalCount < boneCount; normalCount++) {
                    normals[normalCount] = new Matrix3f();
                }

                this.normals = normals;
                this.visible = new boolean[boneCount];
            }
        }

        private static Matrix4f[] growMatrices(Matrix4f[] world, int boneCount) {
            Matrix4f[] matrixs = new Matrix4f[boneCount];
            System.arraycopy(world, 0, matrixs, 0, world.length);

            for (int worldLength = world.length; worldLength < boneCount; worldLength++) {
                matrixs[worldLength] = new Matrix4f();
            }

            return matrixs;
        }
    }
}
