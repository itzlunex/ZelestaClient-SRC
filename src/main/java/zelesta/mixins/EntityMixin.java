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
    private void client$getTargetingMargin(CallbackInfoReturnable<Float> var1) {
        Entity entity = (Entity)(Object)this;
        Hitboxes hitboxes = Hitboxes.get();
        if (hitboxes != null
            && hitboxes.isEnabled()
            && hitboxes.isHitboxExpanded()
            && entity instanceof LivingEntity livingentity
            && hitboxes.matches(livingentity)) {
            var1.setReturnValue((Float)var1.getReturnValue() + hitboxes.size.getValue());
        }
    }

    @Inject(
        method = {"getBoundingBox"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void client$expandHitBox(CallbackInfoReturnable<Box> var1) {
        if ((Object)this instanceof LivingEntity && (Object)this != MinecraftClient.getInstance().player) {
            HitBoxExpander hitboxexpander = HitBoxExpander.get();
            if (hitboxexpander != null && hitboxexpander.isEnabled()) {
                var1.setReturnValue(hitboxexpander.expand((LivingEntity)(Object)this, (Box)var1.getReturnValue()));
            }
        }
    }

    @Inject(
        method = {"isGlowing"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$removeGlow(CallbackInfoReturnable<Boolean> var1) {
        if (((Entity)(Object)this).getEntityWorld().isClient() && Removals.hides("Glow")) {
            Chams chams = Chams.getInstance();
            if (chams == null || !chams.isEnabled() || !Chams.isEspTarget((Entity)(Object)this)) {
                var1.setReturnValue(false);
            }
        }
    }

    @Inject(
        method = {"isGlowing"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void espMarkGlowing(CallbackInfoReturnable<Boolean> var1) {
        if (!(Boolean)var1.getReturnValue()) {
            Entity entity = (Entity)(Object)this;
            Chams chams = Chams.getInstance();
            if (chams != null && chams.isEnabled() && Chams.isEspTarget(entity)) {
                var1.setReturnValue(true);
            }
        }
    }

    @Inject(
        method = {"getTeamColorValue"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 0
    )
    private void espFriendTeamColor(CallbackInfoReturnable<Integer> var1) {
        Entity entity = (Entity)(Object)this;
        Chams chams = Chams.getInstance();
        if (chams != null && chams.isEnabled() && Chams.isEspTarget(entity)) {
            boolean var10000;
            label21: {
                if (entity instanceof PlayerEntity playerentity && Client.get().friendManager().isFriend(playerentity.getName().getString())) {
                    var10000 = true;
                    break label21;
                }

                var10000 = false;
            }

            boolean flag = var10000;
            var1.setReturnValue(flag ? 5635925 : 16777215);
        }
    }

    @Inject(
        method = {"pushAwayFrom"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onPushAwayFrom(Entity var1, CallbackInfo var2) {
        Entity entity = (Entity)(Object)this;
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        boolean flag = entity == minecraftclient.player;
        boolean flag1 = var1 == minecraftclient.player;
        if (flag || flag1) {
            NoPush nopush = NoPush.get();
            if (nopush != null && nopush.isEnabled()) {
                if (flag && nopush.entity.getValue()) {
                    var2.cancel();
                } else if (flag1 && nopush.entity.getValue()) {
                    var2.cancel();
                }
            }
        }
    }

    @Inject(
        method = {"adjustMovementForPiston"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$noPistonPush(Vec3d var1, CallbackInfoReturnable<Vec3d> var2) {
        if ((Object)this == MinecraftClient.getInstance().player) {
            NoPush nopush = NoPush.get();
            if (nopush != null && nopush.isEnabled() && nopush.block.getValue()) {
                var2.setReturnValue(Vec3d.ZERO);
            }
        }
    }

    @Inject(
        method = {"slowMovement"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$onSlowMovement(BlockState var1, Vec3d var2, CallbackInfo var3) {
        if ((Object)this == MinecraftClient.getInstance().player) {
            NoPush nopush = NoPush.get();
            if (nopush != null && nopush.isEnabled()) {
                if (var1.isOf(Blocks.POWDER_SNOW) && nopush.powderSnow.getValue()) {
                    var3.cancel();
                    return;
                }

                if (var1.isOf(Blocks.SWEET_BERRY_BUSH) && nopush.berries.getValue()) {
                    var3.cancel();
                    return;
                }
            }

            NoWeb noweb = NoWeb.get();
            if (noweb != null && noweb.isEnabled() && !noweb.mode.is("Grim") && var1.isOf(Blocks.COBWEB)) {
                var3.cancel();
            }
        }
    }
}
