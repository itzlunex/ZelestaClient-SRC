package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.combat.HitBoxExpander;
import zelesta.topka.features.module.impl.movement.NoWeb;
import zelesta.topka.features.module.impl.player.NoPush;
import zelesta.topka.features.module.impl.render.Chams;
import zelesta.topka.features.module.impl.render.Hitboxes;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
@Mixin({Entity.class})
public class EntityMixin {
    @ModifyExpressionValue(
        method = {"move"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;isLogicalSideForUpdatingMovement()Z",
            ordinal = 1
        )}
    )
    public boolean fixFalldistanceValue(boolean var1) {
        return (Object)this == MinecraftClient.getInstance().player ? true : var1;
    }

    @Inject(
        method = {"getTargetingMargin"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void client$getTargetingMargin(CallbackInfoReturnable<Float> cir) {
        Entity entity = (Entity)(Object)this;
        Hitboxes hitboxes = Hitboxes.get();
        if (hitboxes != null
            && hitboxes.isEnabled()
            && hitboxes.isHitboxExpanded()
            && entity instanceof LivingEntity target
            && hitboxes.matches(target)) {
            cir.setReturnValue((Float)cir.getReturnValue() + hitboxes.size.getValue());
        }
    }

    @Inject(
        method = {"getBoundingBox"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void client$expandHitBox(CallbackInfoReturnable<Box> cir) {
        if ((Object)this instanceof LivingEntity && (Object)this != MinecraftClient.getInstance().player) {
            HitBoxExpander hitBoxExpander = HitBoxExpander.get();
            if (hitBoxExpander != null && hitBoxExpander.isEnabled()) {
                cir.setReturnValue(hitBoxExpander.expand((LivingEntity)(Object)this, (Box)cir.getReturnValue()));
            }
        }
    }

    @Inject(
        method = {"isGlowing"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$removeGlow(CallbackInfoReturnable<Boolean> cir) {
        if (((Entity)(Object)this).getEntityWorld().isClient() && Removals.hides("Glow")) {
            Chams chams = Chams.getInstance();
            if (chams == null || !chams.isEnabled() || !Chams.isEspTarget((Entity)(Object)this)) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(
        method = {"isGlowing"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void espMarkGlowing(CallbackInfoReturnable<Boolean> cir) {
        if (!(Boolean)cir.getReturnValue()) {
            Entity entity = (Entity)(Object)this;
            Chams chams = Chams.getInstance();
            if (chams != null && chams.isEnabled() && Chams.isEspTarget(entity)) {
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(
        method = {"getTeamColorValue"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 0
    )
    private void espFriendTeamColor(CallbackInfoReturnable<Integer> cir) {
        Entity entity = (Entity)(Object)this;
        Chams chams = Chams.getInstance();
        if (chams != null && chams.isEnabled() && Chams.isEspTarget(entity)) {
            boolean var10000;
            label21: {
                if (entity instanceof PlayerEntity player && Client.get().friendManager().isFriend(player.getName().getString())) {
                    var10000 = true;
                    break label21;
                }

                var10000 = false;
            }

            boolean flag = var10000;
            cir.setReturnValue(flag ? 5635925 : 16777215);
        }
    }

    @Inject(
        method = {"pushAwayFrom"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onPushAwayFrom(Entity entity, CallbackInfo ci) {
        Entity entity2 = (Entity)(Object)this;
        MinecraftClient client = MinecraftClient.getInstance();
        boolean flag = entity2 == client.player;
        boolean flag1 = entity == client.player;
        if (flag || flag1) {
            NoPush noPush = NoPush.get();
            if (noPush != null && noPush.isEnabled()) {
                if (flag && noPush.entity.getValue()) {
                    ci.cancel();
                } else if (flag1 && noPush.entity.getValue()) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(
        method = {"adjustMovementForPiston"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$noPistonPush(Vec3d vec, CallbackInfoReturnable<Vec3d> cir) {
        if ((Object)this == MinecraftClient.getInstance().player) {
            NoPush noPush = NoPush.get();
            if (noPush != null && noPush.isEnabled() && noPush.block.getValue()) {
                cir.setReturnValue(Vec3d.ZERO);
            }
        }
    }

    @Inject(
        method = {"slowMovement"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$onSlowMovement(BlockState state, Vec3d vec, CallbackInfo ci) {
        if ((Object)this == MinecraftClient.getInstance().player) {
            NoPush noPush = NoPush.get();
            if (noPush != null && noPush.isEnabled()) {
                if (state.isOf(Blocks.POWDER_SNOW) && noPush.powderSnow.getValue()) {
                    ci.cancel();
                    return;
                }

                if (state.isOf(Blocks.SWEET_BERRY_BUSH) && noPush.berries.getValue()) {
                    ci.cancel();
                    return;
                }
            }

            NoWeb noWeb = NoWeb.get();
            if (noWeb != null && noWeb.isEnabled() && !noWeb.mode.is("Grim") && state.isOf(Blocks.COBWEB)) {
                ci.cancel();
            }
        }
    }
}
