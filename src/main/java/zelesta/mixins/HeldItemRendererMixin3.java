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
    public abstract void renderItem(LivingEntity var1, ItemStack var2, ItemDisplayContext var3, MatrixStack var4, OrderedRenderCommandQueue var5, int var6);

    @Inject(
        method = {"renderFirstPersonItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void hmi$renderFirstPersonItem(
        AbstractClientPlayerEntity var1,
        float var2,
        float var3,
        Hand var4,
        float var5,
        ItemStack var6,
        float var7,
        MatrixStack var8,
        OrderedRenderCommandQueue var9,
        int var10,
        CallbackInfo var11
    ) {
        HoldMyItems holdmyitems = HoldMyItems.get();
        SwingAnimation swinganimation = SwingAnimation.get();
        if (holdmyitems != null
            && holdmyitems.isEnabled()
            && !var6.isEmpty()
            && !var1.isUsingSpyglass()
            && !MeleeRenderer.handlesFirstPerson()
            && (swinganimation == null || !swinganimation.replacesSwing(var1, var4, var6))) {
            UseAction useaction = var6.getUseAction();
            boolean flag = var1.isUsingItem() && var1.getActiveHand() == var4 && (useaction == UseAction.EAT || useaction == UseAction.DRINK);
            boolean flag1 = var1.isUsingItem() && var1.getActiveHand() == var4 && useaction == UseAction.BLOCK;
            if (!var1.isUsingItem() || var1.getActiveHand() != var4 || flag || flag1) {
                Arm arm = var4 == Hand.MAIN_HAND ? var1.getMainArm() : var1.getMainArm().getOpposite();
                int i = arm == Arm.RIGHT ? 1 : -1;
                boolean flag2 = HudDragManager.isEditing();
                if (flag2) {
                    var5 = 0.0F;
                }

                float f = MathHelper.clamp(holdmyitems.smoothness.getValue(), 0.35F, 2.5F);
                float f1 = (float)Math.pow((double)MathHelper.clamp(var5, 0.0F, 1.0F), (double)f);
                float f2 = f1 < 0.6F
                    ? MathHelper.sin((double)(MathHelper.clamp(f1, 0.0F, 0.12506F) * 12.56F))
                    : MathHelper.sin((double)(MathHelper.clamp(f1, 0.62532F, 0.75038F) * 12.56F));
                float f3 = SwingTransforms.easeInOutBack(MathHelper.sin((double)(f1 * 3.14F)));
                if (var4 == Hand.MAIN_HAND && var5 > 0.0F && (this.hmi$previousSwing <= 0.0F || var5 < this.hmi$previousSwing - 0.01F)) {
                    this.hmi$leftSwing = !this.hmi$leftSwing;
                    holdmyitems.trackMainHandSwing(var5);
                }

                if (var4 == Hand.MAIN_HAND) {
                    this.hmi$previousSwing = var5;
                }

                boolean flag3 = var6.isIn(ItemTags.AXES);
                boolean flag4 = var6.isIn(ItemTags.SHOVELS);
                boolean flag5 = var6.isIn(ItemTags.SWORDS) || var6.isOf(Items.MACE);
                boolean flag6 = flag5 && holdmyitems.hmiMode.is("Sharp");
                boolean flag7 = holdmyitems.hmiMode.is("Pouch");
                boolean flag8 = flag5 || flag3 || flag4 || var6.isIn(ItemTags.PICKAXES);
                boolean flag9 = holdmyitems.alternate.getValue() && this.hmi$leftSwing;
                float f4 = holdmyitems.strength.getValue();
                var8.push();
                ViewModel viewmodel = ViewModel.get();
                if (viewmodel == null || !viewmodel.isEnabled()) {
                    HudDragManager.getInstance().capturePoseAxes(arm, var8);
                }

                holdmyitems.applyPose(var8, arm);
                if (viewmodel != null && viewmodel.isEnabled()) {
                    HudDragManager.getInstance().capturePoseAxes(arm, var8);
                }

                if (viewmodel != null) {
                    viewmodel.applyHmiPose(var8, arm);
                }

                int j = var4.ordinal();
                boolean flag10 = useaction == UseAction.BLOCK;
                holdmyitems.motion.update(var1, j, var5, flag10, flag1);
                if (!flag2) {
                    holdmyitems.motion.apply(var8, i, j, var3, var6.getItem() instanceof BlockItem);
                }

                if (var4 == Hand.MAIN_HAND && !flag2) {
                    holdmyitems.applyWeaponInspectArm(var8, i);
                }

                if (flag) {
                    this.hmi$applyEatAnimation(var1, var6, var8, i, var2);
                } else if (flag7) {
                    SwingTransforms.applyPouchHandSwing(var8, i, f1, flag8, flag9, f4, var7);
                } else {
                    this.hmi$applyOriginalSwing(var8, i, f2, f3, flag5, flag3, flag4, flag6, flag9);
                }

                if (flag10) {
                    float f5 = holdmyitems.poseOffsetX(arm) + (viewmodel != null ? viewmodel.hmiOffsetX(arm) : 0.0F);
                    this.hmi$applyShieldPose(var8, i, holdmyitems.motion.shield(j), flag1, f5, var7);
                    var8.push();
                    this.hmi$applyArmBehindItem(var8, i);
                    this.hmi$renderSkinArm(var1, var8, var9, var10, i, arm);
                    var8.pop();
                    this.hmi$applyItemBase(var8, i);
                } else {
                    this.hmi$applyArmBase(var8, i, var7);
                    this.hmi$renderSkinArm(var1, var8, var9, var10, i, arm);
                    holdmyitems.applyGrip(var8, arm, var6, var4);
                    var8.translate(-0.3F * (float)i, 0.65F, -0.1F);
                    var8.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-65.0F * (float)i));
                    var8.multiply(RotationAxis.POSITIVE_X.rotationDegrees(10.0F));
                    this.hmi$applyOriginalItemPose(var8, var6, i, f3, f2, flag5, flag6, flag7, flag4);
                }

                if (var4 == Hand.MAIN_HAND && !flag2) {
                    holdmyitems.applyThrust(var8, var6, var4, arm, var5);
                    holdmyitems.applyWeaponInspectItem(var8, var6, var4, i);
                }

                HudDragManager.getInstance().updateHandBounds(arm, var8);
                this.renderItem(var1, var6, arm == Arm.RIGHT ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, var8, var9, var10);
                var8.pop();
                var11.cancel();
            }
        }
    }

    @Unique
    private void hmi$applyShieldPose(MatrixStack var1, int var2, float var3, boolean var4, float var5, float var6) {
        float f = 0.3F * (float)var2;
        var1.translate(0.2F * (float)var2, -0.12F - 0.6F * var6, -0.16F);
        var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-6.0F * (float)var2));
        var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6.0F));
        var1.translate(0.2F * (float)var2, 0.0F, 0.1F);
        PoseTransform.rotate(var1, RotationAxis.POSITIVE_Y, 20.0F * (float)var2, f);
        float f1 = SwingTransforms.easeInOutBack(var3);
        var1.translate(-var5 * f1 + 0.1F * (float)var2 * f1, 0.0F, 0.0F);
        PoseTransform.rotate(var1, RotationAxis.POSITIVE_Y, -15.0F * f1 * (float)var2, f);
        PoseTransform.rotate(var1, RotationAxis.POSITIVE_X, 13.0F * MathHelper.clamp(MathHelper.sin((double)(var3 * 4.14F)), 0.0F, 1.0F), f);
        PoseTransform.rotate(var1, RotationAxis.POSITIVE_X, -15.0F * f1, f);
        if (var4) {
            float f2 = MathHelper.sin((double)(var6 * var6 * var6));
            var1.translate(-0.25F * f2 * (float)var2 * var3, 0.0F, 0.0F);
            PoseTransform.rotate(var1, RotationAxis.POSITIVE_Z, 10.0F * (float)var2 * f2 * var3, f);
        }

        var1.translate(0.0F, -0.35F, 0.2F);
    }

    @Unique
    private void hmi$applyArmBehindItem(MatrixStack var1, int var2) {
        float f = 0.5F * (float)var2;
        var1.translate(1.5F * (float)var2, -0.3F, -0.6F);
        var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0F), f, 0.5F, 0.5F);
        var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(35.0F * (float)var2), f, 0.5F, 0.5F);
        var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-65.0F * (float)var2), f, 0.5F, 0.5F);
        var1.scale(0.9F, 0.9F, 0.9F);
    }

    @Unique
    private void hmi$applyItemBase(MatrixStack var1, int var2) {
        var1.translate(0.5F * (float)var2, -0.15F, -0.85F);
        var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0F), 0.5F, 0.5F, 0.5F);
        var1.scale(0.9F, 0.9F, 0.9F);
    }

    @Unique
    private void hmi$applyEatAnimation(AbstractClientPlayerEntity var1, ItemStack var2, MatrixStack var3, int var4, float var5) {
        float f = (float)var1.getItemUseTimeLeft() - var5 + 1.0F;
        float f1 = Math.max(1.0F, (float)var2.getMaxUseTime(var1));
        float f2 = f / f1;
        if (f2 < 0.8F) {
            var3.translate(0.0F, MathHelper.abs(MathHelper.cos((double)(f / 4.0F * (float) Math.PI)) * 0.1F), 0.0F);
        }

        float f3 = 1.0F - (float)Math.pow((double)f2, 27.0);
        var3.translate(f3 * 0.6F * (float)var4, f3 * -0.5F, 0.0F);
        var3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f3 * 90.0F * (float)var4));
        var3.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f3 * 10.0F));
        var3.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f3 * 30.0F * (float)var4));
    }

    @Unique
    private void hmi$applyArmBase(MatrixStack var1, int var2, float var3) {
        var1.translate((float)var2, -var3 * 0.3F, 0.3F);
        var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F * (float)var2));
        var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-40.0F * (float)var2));
        var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(30.0F));
        var1.scale(0.9F, 0.9F, 0.9F);
    }

    @Unique
    private void hmi$renderSkinArm(AbstractClientPlayerEntity var1, MatrixStack var2, OrderedRenderCommandQueue var3, int var4, int var5, Arm var6) {
        var2.translate((float)var5 * 0.64000005F, -0.6F, -0.71999997F);
        var2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var5 * 45.0F));
        var2.translate((float)var5 * -1.0F, 3.6F, 3.5F);
        var2.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)var5 * 120.0F));
        var2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(200.0F));
        var2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var5 * -135.0F));
        var2.translate((float)var5 * 5.6F, 0.0F, 0.0F);
        PlayerEntityRenderer playerentityrenderer = this.entityRenderDispatcher.getPlayerRenderer(var1);
        Identifier identifier = var1.getSkin().body().texturePath();
        if (var6 == Arm.RIGHT) {
            playerentityrenderer.renderRightArm(var2, var3, var4, identifier, var1.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE));
        } else {
            playerentityrenderer.renderLeftArm(var2, var3, var4, identifier, var1.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE));
        }
    }

    @Unique
    private void hmi$applyOriginalItemPose(
        MatrixStack var1, ItemStack var2, int var3, float var4, float var5, boolean var6, boolean var7, boolean var8, boolean var9
    ) {
        UseAction useaction = var2.getUseAction();
        boolean flag = useaction == UseAction.SPEAR;
        boolean flag1 = useaction == UseAction.BOW;
        boolean flag2 = var2.isIn(ItemTags.SWORDS)
            || var2.isOf(Items.MACE)
            || var2.isIn(ItemTags.AXES)
            || var2.isIn(ItemTags.PICKAXES)
            || var2.isIn(ItemTags.SHOVELS)
            || var2.isIn(ItemTags.HOES)
            || var2.isOf(Items.SHEARS)
            || var2.isOf(Items.FISHING_ROD)
            || var2.isOf(Items.CARROT_ON_A_STICK)
            || var2.isOf(Items.WARPED_FUNGUS_ON_A_STICK)
            || flag
            || flag1
            || useaction == UseAction.SPYGLASS;
        boolean flag3 = var2.getItem() instanceof BlockItem && useaction != UseAction.EAT && useaction != UseAction.DRINK;
        if (flag3) {
            Block block = Block.getBlockFromItem(var2.getItem());
            BlockState blockstate = block.getDefaultState();
            boolean flag4 = var2.isIn(ItemTags.CANDLES) || block instanceof TorchBlock || block instanceof WallTorchBlock;
            boolean flag5 = var2.isOf(Items.LANTERN) || var2.isOf(Items.SOUL_LANTERN) || var2.isIn(ItemTags.HANGING_SIGNS);
            boolean flag6 = blockstate.isIn(BlockTags.DOORS)
                || blockstate.isIn(BlockTags.TRAPDOORS)
                || var2.isOf(Items.STRING)
                || var2.isOf(Items.REDSTONE)
                || var2.isOf(Items.LEVER)
                || var2.isOf(Items.TRIPWIRE_HOOK)
                || blockstate.isIn(BlockTags.RAILS)
                || blockstate.isIn(BlockTags.CLIMBABLE);
            if (!flag4 && !flag5 && !flag6) {
                var1.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(25.0F * (float)var3));
                var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(5.0F));
                var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(75.0F * (float)var3));
                var1.translate(0.2F * (float)var3, 0.2F, 0.05F);
            } else {
                var1.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(5.0F * (float)var3));
                var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0F));
                var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(75.0F * (float)var3));
                var1.translate(0.0F, -0.05F, -0.1F);
                var1.scale(0.7F, 0.7F, 0.7F);
            }
        } else if (!flag2) {
            var1.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(5.0F * (float)var3));
            var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0F));
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(75.0F * (float)var3));
            var1.translate(0.0F, -0.05F, -0.1F);
            var1.scale(0.7F, 0.7F, 0.7F);
        } else {
            if (flag) {
                var1.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(75.0F * (float)var3));
                var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0F * (float)var3));
                var1.translate(-0.3F * (float)var3, 0.0F, 0.0F);
            } else {
                var1.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(75.0F * (float)var3));
                var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(70.0F));
                var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0F * (float)var3));
            }

            var1.scale(1.2F, 1.2F, 1.2F);
            if (var8 && var6) {
                var1.translate(0.04F * (float)var3, -0.025F, -0.035F);
                var1.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(-7.0F * (float)var3));
                var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(5.0F * (float)var3));
            }

            if ((var6 || var2.isOf(Items.MACE)) && !var7 && !var8) {
                var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60.0F * var4));
                var1.translate(0.0F, 0.1F * var4, -0.1F * var4);
            }

            if (var9 && !var8) {
                var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F * var5));
                var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(30.0F * var4));
            } else if (flag && !var8) {
                var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-40.0F * var5));
            }

            if (flag1) {
                var1.translate(-0.1F * (float)var3, -0.2F, 0.0F);
            }
        }
    }

    @Unique
    private void hmi$applyOriginalSwing(MatrixStack var1, int var2, float var3, float var4, boolean var5, boolean var6, boolean var7, boolean var8, boolean var9) {
        if (var7) {
            var1.translate(0.0F, 0.15F * var3, -0.25F * var3);
            var1.translate(0.0F, 0.0F, -0.2F * var4);
            var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(15.0F * var3));
            var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-35.0F * var3));
            var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(30.0F * var4));
        } else if (var8) {
            var1.translate(0.1F * (float)var2 * var3, 0.1F * var3, -0.5F * var4);
            var1.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-30.0F * var3));
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-20.0F * var3 * (float)var2));
            var1.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(40.0F * var4));
        } else if (var5 && var9) {
            var1.translate(0.8F * (float)var2 * var3, 0.3F * var3, -0.5F * var4);
            var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(15.0F * var3 * (float)var2));
            var1.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-20.0F * var3));
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-70.0F * var3 * (float)var2));
            var1.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(40.0F * var4));
        } else if (var5) {
            var1.translate(-0.55F * (float)var2 * var3, -0.8F * var3, -0.77F * var4);
            var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(5.0F * var3 * (float)var2));
            var1.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-30.0F * var3));
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(70.0F * var3 * (float)var2));
            var1.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(50.0F * var4));
        } else if (var6) {
            var1.translate(0.8F * (float)var2 * var3, 0.3F * var3, -0.5F * var4);
            var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(15.0F * var3 * (float)var2));
            var1.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-20.0F * var3));
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-70.0F * var3 * (float)var2));
            var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(30.0F * var4));
        } else {
            var1.translate(0.1F * (float)var2 * var3, 0.1F * var3, -0.1F * var4);
            var1.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(-30.0F * var3));
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-10.0F * var3 * (float)var2));
            var1.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(40.0F * var4));
            var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(10.0F * var4 * (float)var2));
        }
    }
}
