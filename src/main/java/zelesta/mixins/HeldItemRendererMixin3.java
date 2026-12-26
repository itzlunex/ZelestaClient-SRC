package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.block.Block;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.client.render.entity.EntityRenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.cosmetic.melee.MeleeRenderer;
import zelesta.topka.features.module.impl.render.HoldMyItems;
import zelesta.topka.features.module.impl.render.SwingAnimation;
import zelesta.topka.features.module.impl.render.ViewModel;
import zelesta.topka.other.screen.HudDragManager;
import zelesta.topka.other.utils.render.PoseTransform;
import zelesta.topka.other.utils.render.SwingTransforms;

@Environment(EnvType.CLIENT)
@Mixin({HeldItemRenderer.class})
public abstract class HeldItemRendererMixin3 {
    @Shadow
    private EntityRenderManager entityRenderDispatcher;
    @Unique
    private float hmi$previousSwing;
    @Unique
    private boolean hmi$leftSwing;

    @Shadow
    public abstract void renderItem(LivingEntity player, ItemStack stackInHand, ItemDisplayContext itemDisplayContext, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var6);

    @Inject(
        method = {"renderFirstPersonItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void hmi$renderFirstPersonItem(
        AbstractClientPlayerEntity player,
        float var2,
        float var3,
        Hand preferredHand,
        float var5,
        ItemStack mainHandStack,
        float var7,
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int var10,
        CallbackInfo ci
    ) {
        HoldMyItems holdMyItems = HoldMyItems.get();
        SwingAnimation swingAnimation = SwingAnimation.get();
        if (holdMyItems != null
            && holdMyItems.isEnabled()
            && !mainHandStack.isEmpty()
            && !player.isUsingSpyglass()
            && !MeleeRenderer.handlesFirstPerson()
            && (swingAnimation == null || !swingAnimation.replacesSwing(player, preferredHand, mainHandStack))) {
            UseAction useAction = mainHandStack.getUseAction();
            boolean flag = player.isUsingItem() && player.getActiveHand() == preferredHand && (useAction == UseAction.EAT || useAction == UseAction.DRINK);
            boolean flag1 = player.isUsingItem() && player.getActiveHand() == preferredHand && useAction == UseAction.BLOCK;
            if (!player.isUsingItem() || player.getActiveHand() != preferredHand || flag || flag1) {
                Arm arm = preferredHand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
                int i = arm == Arm.RIGHT ? 1 : -1;
                boolean isEditing = HudDragManager.isEditing();
                if (isEditing) {
                    var5 = 0.0F;
                }

                float smoothness = MathHelper.clamp(holdMyItems.smoothness.getValue(), 0.35F, 2.5F);
                float f1 = (float)Math.pow((double)MathHelper.clamp(var5, 0.0F, 1.0F), (double)smoothness);
                float sin = f1 < 0.6F
                    ? MathHelper.sin((double)(MathHelper.clamp(f1, 0.0F, 0.12506F) * 12.56F))
                    : MathHelper.sin((double)(MathHelper.clamp(f1, 0.62532F, 0.75038F) * 12.56F));
                float f3 = SwingTransforms.easeInOutBack(MathHelper.sin((double)(f1 * 3.14F)));
                if (preferredHand == Hand.MAIN_HAND && var5 > 0.0F && (this.hmi$previousSwing <= 0.0F || var5 < this.hmi$previousSwing - 0.01F)) {
                    this.hmi$leftSwing = !this.hmi$leftSwing;
                    holdMyItems.trackMainHandSwing(var5);
                }

                if (preferredHand == Hand.MAIN_HAND) {
                    this.hmi$previousSwing = var5;
                }

                boolean isIn = mainHandStack.isIn(ItemTags.AXES);
                boolean isIn2 = mainHandStack.isIn(ItemTags.SHOVELS);
                boolean flag5 = mainHandStack.isIn(ItemTags.SWORDS) || mainHandStack.isOf(Items.MACE);
                boolean flag6 = flag5 && holdMyItems.hmiMode.is("Sharp");
                boolean flag7 = holdMyItems.hmiMode.is("Pouch");
                boolean flag8 = flag5 || isIn || isIn2 || mainHandStack.isIn(ItemTags.PICKAXES);
                boolean flag9 = holdMyItems.alternate.getValue() && this.hmi$leftSwing;
                float strength = holdMyItems.strength.getValue();
                matrices.push();
                ViewModel viewModel = ViewModel.get();
                if (viewModel == null || !viewModel.isEnabled()) {
                    HudDragManager.getInstance().capturePoseAxes(arm, matrices);
                }

                holdMyItems.applyPose(matrices, arm);
                if (viewModel != null && viewModel.isEnabled()) {
                    HudDragManager.getInstance().capturePoseAxes(arm, matrices);
                }

                if (viewModel != null) {
                    viewModel.applyHmiPose(matrices, arm);
                }

                int j = preferredHand.ordinal();
                boolean flag10 = useAction == UseAction.BLOCK;
                holdMyItems.motion.update(player, j, var5, flag10, flag1);
                if (!isEditing) {
                    holdMyItems.motion.apply(matrices, i, j, var3, mainHandStack.getItem() instanceof BlockItem);
                }

                if (preferredHand == Hand.MAIN_HAND && !isEditing) {
                    holdMyItems.applyWeaponInspectArm(matrices, i);
                }

                if (flag) {
                    this.hmi$applyEatAnimation(player, mainHandStack, matrices, i, var2);
                } else if (flag7) {
                    SwingTransforms.applyPouchHandSwing(matrices, i, f1, flag8, flag9, strength, var7);
                } else {
                    this.hmi$applyOriginalSwing(matrices, i, sin, f3, flag5, isIn, isIn2, flag6, flag9);
                }

                if (flag10) {
                    float f5 = holdMyItems.poseOffsetX(arm) + (viewModel != null ? viewModel.hmiOffsetX(arm) : 0.0F);
                    this.hmi$applyShieldPose(matrices, i, holdMyItems.motion.shield(j), flag1, f5, var7);
                    matrices.push();
                    this.hmi$applyArmBehindItem(matrices, i);
                    this.hmi$renderSkinArm(player, matrices, orderedRenderCommandQueue, var10, i, arm);
                    matrices.pop();
                    this.hmi$applyItemBase(matrices, i);
                } else {
                    this.hmi$applyArmBase(matrices, i, var7);
                    this.hmi$renderSkinArm(player, matrices, orderedRenderCommandQueue, var10, i, arm);
                    holdMyItems.applyGrip(matrices, arm, mainHandStack, preferredHand);
                    matrices.translate(-0.3F * (float)i, 0.65F, -0.1F);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-65.0F * (float)i));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(10.0F));
                    this.hmi$applyOriginalItemPose(matrices, mainHandStack, i, f3, sin, flag5, flag6, flag7, isIn2);
                }

                if (preferredHand == Hand.MAIN_HAND && !isEditing) {
                    holdMyItems.applyThrust(matrices, mainHandStack, preferredHand, arm, var5);
                    holdMyItems.applyWeaponInspectItem(matrices, mainHandStack, preferredHand, i);
                }

                HudDragManager.getInstance().updateHandBounds(arm, matrices);
                this.renderItem(player, mainHandStack, arm == Arm.RIGHT ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, matrices, orderedRenderCommandQueue, var10);
                matrices.pop();
                ci.cancel();
            }
        }
    }

    @Unique
    private void hmi$applyShieldPose(MatrixStack matrices, int var2, float sin, boolean var4, float var5, float var6) {
        float f = 0.3F * (float)var2;
        matrices.translate(0.2F * (float)var2, -0.12F - 0.6F * var6, -0.16F);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-6.0F * (float)var2));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6.0F));
        matrices.translate(0.2F * (float)var2, 0.0F, 0.1F);
        PoseTransform.rotate(matrices, RotationAxis.POSITIVE_Y, 20.0F * (float)var2, f);
        float f1 = SwingTransforms.easeInOutBack(sin);
        matrices.translate(-var5 * f1 + 0.1F * (float)var2 * f1, 0.0F, 0.0F);
        PoseTransform.rotate(matrices, RotationAxis.POSITIVE_Y, -15.0F * f1 * (float)var2, f);
        PoseTransform.rotate(matrices, RotationAxis.POSITIVE_X, 13.0F * MathHelper.clamp(MathHelper.sin((double)(sin * 4.14F)), 0.0F, 1.0F), f);
        PoseTransform.rotate(matrices, RotationAxis.POSITIVE_X, -15.0F * f1, f);
        if (var4) {
            float sin2 = MathHelper.sin((double)(var6 * var6 * var6));
            matrices.translate(-0.25F * sin2 * (float)var2 * sin, 0.0F, 0.0F);
            PoseTransform.rotate(matrices, RotationAxis.POSITIVE_Z, 10.0F * (float)var2 * sin2 * sin, f);
        }

        matrices.translate(0.0F, -0.35F, 0.2F);
    }

    @Unique
    private void hmi$applyArmBehindItem(MatrixStack matrices, int var2) {
        float f = 0.5F * (float)var2;
        matrices.translate(1.5F * (float)var2, -0.3F, -0.6F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0F), f, 0.5F, 0.5F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(35.0F * (float)var2), f, 0.5F, 0.5F);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-65.0F * (float)var2), f, 0.5F, 0.5F);
        matrices.scale(0.9F, 0.9F, 0.9F);
    }

    @Unique
    private void hmi$applyItemBase(MatrixStack matrices, int var2) {
        matrices.translate(0.5F * (float)var2, -0.15F, -0.85F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0F), 0.5F, 0.5F, 0.5F);
        matrices.scale(0.9F, 0.9F, 0.9F);
    }

    @Unique
    private void hmi$applyEatAnimation(AbstractClientPlayerEntity player, ItemStack stackInHand, MatrixStack matrices, int var4, float var5) {
        float f = (float)player.getItemUseTimeLeft() - var5 + 1.0F;
        float maxUseTime = Math.max(1.0F, (float)stackInHand.getMaxUseTime(player));
        float f2 = f / maxUseTime;
        if (f2 < 0.8F) {
            matrices.translate(0.0F, MathHelper.abs(MathHelper.cos((double)(f / 4.0F * (float) Math.PI)) * 0.1F), 0.0F);
        }

        float f3 = 1.0F - (float)Math.pow((double)f2, 27.0);
        matrices.translate(f3 * 0.6F * (float)var4, f3 * -0.5F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f3 * 90.0F * (float)var4));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f3 * 10.0F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f3 * 30.0F * (float)var4));
    }

    @Unique
    private void hmi$applyArmBase(MatrixStack matrices, int var2, float var3) {
        matrices.translate((float)var2, -var3 * 0.3F, 0.3F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F * (float)var2));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-40.0F * (float)var2));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(30.0F));
        matrices.scale(0.9F, 0.9F, 0.9F);
    }

    @Unique
    private void hmi$renderSkinArm(AbstractClientPlayerEntity player, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var4, int var5, Arm arm) {
        matrices.translate((float)var5 * 0.64000005F, -0.6F, -0.71999997F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var5 * 45.0F));
        matrices.translate((float)var5 * -1.0F, 3.6F, 3.5F);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)var5 * 120.0F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(200.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var5 * -135.0F));
        matrices.translate((float)var5 * 5.6F, 0.0F, 0.0F);
        PlayerEntityRenderer playerRenderer = this.entityRenderDispatcher.getPlayerRenderer(player);
        Identifier id = player.getSkin().body().texturePath();
        if (arm == Arm.RIGHT) {
            playerRenderer.renderRightArm(matrices, orderedRenderCommandQueue, var4, id, player.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE));
        } else {
            playerRenderer.renderLeftArm(matrices, orderedRenderCommandQueue, var4, id, player.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE));
        }
    }

    @Unique
    private void hmi$applyOriginalItemPose(
        MatrixStack matrices, ItemStack stackInHand, int var3, float var4, float sin, boolean var6, boolean var7, boolean var8, boolean isIn
    ) {
        UseAction useAction = stackInHand.getUseAction();
        boolean flag = useAction == UseAction.SPEAR;
        boolean flag1 = useAction == UseAction.BOW;
        boolean flag2 = stackInHand.isIn(ItemTags.SWORDS)
            || stackInHand.isOf(Items.MACE)
            || stackInHand.isIn(ItemTags.AXES)
            || stackInHand.isIn(ItemTags.PICKAXES)
            || stackInHand.isIn(ItemTags.SHOVELS)
            || stackInHand.isIn(ItemTags.HOES)
            || stackInHand.isOf(Items.SHEARS)
            || stackInHand.isOf(Items.FISHING_ROD)
            || stackInHand.isOf(Items.CARROT_ON_A_STICK)
            || stackInHand.isOf(Items.WARPED_FUNGUS_ON_A_STICK)
            || flag
            || flag1
            || useAction == UseAction.SPYGLASS;
        boolean flag3 = stackInHand.getItem() instanceof BlockItem && useAction != UseAction.EAT && useAction != UseAction.DRINK;
        if (flag3) {
            Block blockFromItem = Block.getBlockFromItem(stackInHand.getItem());
            BlockState defaultState = blockFromItem.getDefaultState();
            boolean flag4 = stackInHand.isIn(ItemTags.CANDLES) || blockFromItem instanceof TorchBlock || blockFromItem instanceof WallTorchBlock;
            boolean flag5 = stackInHand.isOf(Items.LANTERN) || stackInHand.isOf(Items.SOUL_LANTERN) || stackInHand.isIn(ItemTags.HANGING_SIGNS);
            boolean flag6 = defaultState.isIn(BlockTags.DOORS)
                || defaultState.isIn(BlockTags.TRAPDOORS)
                || stackInHand.isOf(Items.STRING)
                || stackInHand.isOf(Items.REDSTONE)
                || stackInHand.isOf(Items.LEVER)
                || stackInHand.isOf(Items.TRIPWIRE_HOOK)
                || defaultState.isIn(BlockTags.RAILS)
                || defaultState.isIn(BlockTags.CLIMBABLE);
            if (!flag4 && !flag5 && !flag6) {
                matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(25.0F * (float)var3));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(5.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(75.0F * (float)var3));
                matrices.translate(0.2F * (float)var3, 0.2F, 0.05F);
            } else {
                matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(5.0F * (float)var3));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(75.0F * (float)var3));
                matrices.translate(0.0F, -0.05F, -0.1F);
                matrices.scale(0.7F, 0.7F, 0.7F);
            }
        } else if (!flag2) {
            matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(5.0F * (float)var3));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(75.0F * (float)var3));
            matrices.translate(0.0F, -0.05F, -0.1F);
            matrices.scale(0.7F, 0.7F, 0.7F);
        } else {
            if (flag) {
                matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(75.0F * (float)var3));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0F * (float)var3));
                matrices.translate(-0.3F * (float)var3, 0.0F, 0.0F);
            } else {
                matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(75.0F * (float)var3));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(70.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0F * (float)var3));
            }

            matrices.scale(1.2F, 1.2F, 1.2F);
            if (var8 && var6) {
                matrices.translate(0.04F * (float)var3, -0.025F, -0.035F);
                matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(-7.0F * (float)var3));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(5.0F * (float)var3));
            }

            if ((var6 || stackInHand.isOf(Items.MACE)) && !var7 && !var8) {
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60.0F * var4));
                matrices.translate(0.0F, 0.1F * var4, -0.1F * var4);
            }

            if (isIn && !var8) {
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F * sin));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(30.0F * var4));
            } else if (flag && !var8) {
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-40.0F * sin));
            }

            if (flag1) {
                matrices.translate(-0.1F * (float)var3, -0.2F, 0.0F);
            }
        }
    }

    @Unique
    private void hmi$applyOriginalSwing(MatrixStack matrices, int var2, float sin, float var4, boolean var5, boolean isIn, boolean isIn2, boolean var8, boolean var9) {
        if (isIn2) {
            matrices.translate(0.0F, 0.15F * sin, -0.25F * sin);
            matrices.translate(0.0F, 0.0F, -0.2F * var4);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(15.0F * sin));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-35.0F * sin));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(30.0F * var4));
        } else if (var8) {
            matrices.translate(0.1F * (float)var2 * sin, 0.1F * sin, -0.5F * var4);
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-30.0F * sin));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-20.0F * sin * (float)var2));
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(40.0F * var4));
        } else if (var5 && var9) {
            matrices.translate(0.8F * (float)var2 * sin, 0.3F * sin, -0.5F * var4);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(15.0F * sin * (float)var2));
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-20.0F * sin));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-70.0F * sin * (float)var2));
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(40.0F * var4));
        } else if (var5) {
            matrices.translate(-0.55F * (float)var2 * sin, -0.8F * sin, -0.77F * var4);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(5.0F * sin * (float)var2));
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-30.0F * sin));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(70.0F * sin * (float)var2));
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(50.0F * var4));
        } else if (isIn) {
            matrices.translate(0.8F * (float)var2 * sin, 0.3F * sin, -0.5F * var4);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(15.0F * sin * (float)var2));
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-20.0F * sin));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-70.0F * sin * (float)var2));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(30.0F * var4));
        } else {
            matrices.translate(0.1F * (float)var2 * sin, 0.1F * sin, -0.1F * var4);
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-30.0F * sin));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-10.0F * sin * (float)var2));
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(40.0F * var4));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(10.0F * var4 * (float)var2));
        }
    }
}
