package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.combat.AntiTrap;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.features.module.impl.combat.AutoTotem;
import zelesta.topka.features.module.impl.combat.TriggerBot;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.features.module.impl.player.NoPush;
import zelesta.topka.other.manager.event_impl.MotionEvent;
import zelesta.topka.other.manager.event_impl.MoveEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.UseItemEvent;
import zelesta.topka.other.manager.rotation.Rotation;

@Environment(EnvType.CLIENT)
@Mixin({ClientPlayerEntity.class})
public abstract class ClientPlayerEntityMixin extends AbstractClientPlayerEntity {
    @Unique
    private Rotation zelesta$grimSilentRotation;
    @Shadow
    private int ticksToNextAutoJump;
    @Shadow
    public float renderPitch;
    @Shadow
    public float renderYaw;
    @Shadow
    public float lastRenderPitch;
    @Shadow
    public float lastRenderYaw;

    @Inject(
        method = {"tick"},
        at = {@At("HEAD")}
    )
    private void onTickHead(CallbackInfo var1) {
        new UpdateEvent().hook();
    }

    @Inject(
        method = {"canStartSprinting"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void holdSprintForAura(CallbackInfoReturnable<Boolean> var1) {
        if (AttackAura.get().isSprintPaused() || TriggerBot.get().isSprintPaused() || AutoTotem.get().holdsSprint()) {
            var1.setReturnValue(false);
        }
    }

    @ModifyExpressionValue(
        method = {"canStartSprinting", "shouldStopSprinting"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/input/Input;hasForwardMovement()Z"
        )},
        require = 2
    )
    private boolean allowTPAuraSprint(boolean var1) {
        ClientPlayerEntity clientplayerentity = (ClientPlayerEntity)(Object)this;
        return var1
            || (Speed.isTPAuraActive() || Speed.holdsNcpSprint())
                && clientplayerentity.input.playerInput.sprint()
                && clientplayerentity.input.getMovementInput().lengthSquared() > 0.0F;
    }

    @Inject(
        method = {"tickMovement"},
        at = {@At("HEAD")},
        require = 1
    )
    private void clearTPAuraAutoJump(CallbackInfo var1) {
        if (Speed.isTPAuraActive()) {
            this.ticksToNextAutoJump = 0;
        }
    }

    @Shadow
    public abstract boolean isUsingItem();

    public ClientPlayerEntityMixin(ClientWorld var1, GameProfile var2) {
        super(var1, var2);
    }

    @Inject(
        method = {"getActiveItemSpeedMultiplier"},
        at = {@At("RETURN")},
        cancellable = true,
        require = 1
    )
    private void zelesta$itemUseSpeedMultiplier(CallbackInfoReturnable<Float> var1) {
        if (this.isUsingItem() && !this.hasVehicle()) {
            UseItemEvent useitemevent = new UseItemEvent((byte)1);
            useitemevent.hook();
            if (useitemevent.isCancelled() && useitemevent.getSpeedMultiplier() != var1.getReturnValueF()) {
                var1.setReturnValue(useitemevent.getSpeedMultiplier());
            }
        }
    }

    @Inject(
        method = {"tickMovementInput"},
        at = {@At("TAIL")}
    )
    private void fixCameraRenderAngles(CallbackInfo var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player != null && minecraftclient.player == (Object)this) {
            Camera camera = minecraftclient.gameRenderer.getCamera();
            this.renderPitch = this.lastRenderPitch + (camera.getPitch() - this.lastRenderPitch) * 0.5F;
            this.renderYaw = this.lastRenderYaw + (camera.getYaw() - this.lastRenderYaw) * 0.5F;
        }
    }

    @Inject(
        method = {"sendMovementPackets"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void preMotion(CallbackInfo var1) {
        this.zelesta$grimSilentRotation = null;
        AttackAura.get().refreshHvHRotationAfterMovement();
        MotionEvent motionevent = new MotionEvent(
            this.getX(), this.getY(), this.getZ(), (double)this.getYaw(1.0F), (double)this.getPitch(1.0F), this.isOnGround()
        );
        motionevent.hook();
        if (motionevent.isCancelled()) {
            var1.cancel();
        } else {
            this.zelesta$grimSilentRotation = AttackAura.get().grimSilentMovementRotation();
        }
    }

    @ModifyExpressionValue(
        method = {"sendMovementPackets"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F"
        )},
        require = 4
    )
    private float grimSilentYaw(float var1) {
        return this.zelesta$grimSilentRotation == null ? var1 : this.zelesta$grimSilentRotation.yaw;
    }

    @ModifyExpressionValue(
        method = {"sendMovementPackets"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getPitch()F"
        )},
        require = 4
    )
    private float grimSilentPitch(float var1) {
        return this.zelesta$grimSilentRotation == null ? var1 : this.zelesta$grimSilentRotation.pitch;
    }

    @Inject(
        method = {"sendMovementPackets"},
        at = {@At("TAIL")}
    )
    private void postMotion(CallbackInfo var1) {
        this.zelesta$grimSilentRotation = null;
    }

    @Inject(
        method = {"pushOutOfBlocks"},
        at = {@At("HEAD")},
        cancellable = true
    )
    public void pushOutOfBlocks(double var1, double var3, CallbackInfo var5) {
        NoPush nopush = Client.get().moduleManager().get(NoPush.class);
        if (nopush != null && nopush.block.getValue() && nopush.isEnabled()) {
            var5.cancel();
        }
    }

    @Shadow
    protected abstract void autoJump(float var1, float var2);

    @Inject(
        method = {"move"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"
        )},
        cancellable = true
    )
    public void onMoveHook(MovementType var1, Vec3d var2, CallbackInfo var3) {
        MoveEvent moveevent = new MoveEvent(var1, var2);
        moveevent.hook();
        double d0 = this.getX();
        double d1 = this.getZ();
        super.move(var1, moveevent.getMovement());
        if (!Speed.isTPAuraActive()) {
            this.autoJump((float)(this.getX() - d0), (float)(this.getZ() - d1));
        }

        var3.cancel();
    }

    @WrapOperation(
        method = {"getCrosshairTarget(Lnet/minecraft/entity/Entity;DDF)Lnet/minecraft/util/hit/HitResult;"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"
        )}
    )
    private static EntityHitResult wrapCrosshairRaycast(
        Entity var0, Vec3d var1, Vec3d var2, Box var3, Predicate<Entity> var4, double var5, Operation<EntityHitResult> var7
    ) {
        Predicate<Entity> predicate = var1x -> var4.test(var1x) && !AntiTrap.shouldIgnore(var1x);
        return (EntityHitResult)var7.call(new Object[]{var0, var1, var2, var3, predicate, var5});
    }
}
