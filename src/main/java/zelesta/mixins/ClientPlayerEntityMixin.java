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
    private void onTickHead(CallbackInfo ci) {
        new UpdateEvent().hook();
    }

    @Inject(
        method = {"canStartSprinting"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void holdSprintForAura(CallbackInfoReturnable<Boolean> cir) {
        if (AttackAura.get().isSprintPaused() || TriggerBot.get().isSprintPaused() || AutoTotem.get().holdsSprint()) {
            cir.setReturnValue(false);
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
        ClientPlayerEntity player = (ClientPlayerEntity)(Object)this;
        return var1
            || (Speed.isTPAuraActive() || Speed.holdsNcpSprint())
                && player.input.playerInput.sprint()
                && player.input.getMovementInput().lengthSquared() > 0.0F;
    }

    @Inject(
        method = {"tickMovement"},
        at = {@At("HEAD")},
        require = 1
    )
    private void clearTPAuraAutoJump(CallbackInfo ci) {
        if (Speed.isTPAuraActive()) {
            this.ticksToNextAutoJump = 0;
        }
    }

    @Shadow
    public abstract boolean isUsingItem();

    public ClientPlayerEntityMixin(ClientWorld world, GameProfile gameProfile) {
        super(world, gameProfile);
    }

    @Inject(
        method = {"getActiveItemSpeedMultiplier"},
        at = {@At("RETURN")},
        cancellable = true,
        require = 1
    )
    private void zelesta$itemUseSpeedMultiplier(CallbackInfoReturnable<Float> cir) {
        if (this.isUsingItem() && !this.hasVehicle()) {
            UseItemEvent useItemEvent = new UseItemEvent((byte)1);
            useItemEvent.hook();
            if (useItemEvent.isCancelled() && useItemEvent.getSpeedMultiplier() != cir.getReturnValueF()) {
                cir.setReturnValue(useItemEvent.getSpeedMultiplier());
            }
        }
    }

    @Inject(
        method = {"tickMovementInput"},
        at = {@At("TAIL")}
    )
    private void fixCameraRenderAngles(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player == (Object)this) {
            Camera camera = client.gameRenderer.getCamera();
            this.renderPitch = this.lastRenderPitch + (camera.getPitch() - this.lastRenderPitch) * 0.5F;
            this.renderYaw = this.lastRenderYaw + (camera.getYaw() - this.lastRenderYaw) * 0.5F;
        }
    }

    @Inject(
        method = {"sendMovementPackets"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void preMotion(CallbackInfo ci) {
        this.zelesta$grimSilentRotation = null;
        AttackAura.get().refreshHvHRotationAfterMovement();
        MotionEvent motionEvent = new MotionEvent(
            this.getX(), this.getY(), this.getZ(), (double)this.getYaw(1.0F), (double)this.getPitch(1.0F), this.isOnGround()
        );
        motionEvent.hook();
        if (motionEvent.isCancelled()) {
            ci.cancel();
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
    private void postMotion(CallbackInfo ci) {
        this.zelesta$grimSilentRotation = null;
    }

    @Inject(
        method = {"pushOutOfBlocks"},
        at = {@At("HEAD")},
        cancellable = true
    )
    public void pushOutOfBlocks(double var1, double var3, CallbackInfo ci) {
        NoPush noPush = Client.get().moduleManager().get(NoPush.class);
        if (noPush != null && noPush.block.getValue() && noPush.isEnabled()) {
            ci.cancel();
        }
    }

    @Shadow
    protected abstract void autoJump(float deltaX, float deltaZ);

    @Inject(
        method = {"move"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"
        )},
        cancellable = true
    )
    public void onMoveHook(MovementType movementType, Vec3d movement, CallbackInfo ci) {
        MoveEvent moveEvent = new MoveEvent(movementType, movement);
        moveEvent.hook();
        double x = this.getX();
        double z = this.getZ();
        super.move(movementType, moveEvent.getMovement());
        if (!Speed.isTPAuraActive()) {
            this.autoJump((float)(this.getX() - x), (float)(this.getZ() - z));
        }

        ci.cancel();
    }

    @WrapOperation(
        method = {"getCrosshairTarget(Lnet/minecraft/entity/Entity;DDF)Lnet/minecraft/util/hit/HitResult;"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"
        )}
    )
    private static EntityHitResult wrapCrosshairRaycast(
        Entity entity, Vec3d vec, Vec3d vec2, Box box, Predicate<Entity> predicate, double var5, Operation<EntityHitResult> operation
    ) {
        Predicate<Entity> predicate2 = target -> predicate.test(target) && !AntiTrap.shouldIgnore(target);
        return (EntityHitResult)operation.call(new Object[]{entity, vec, vec2, box, predicate2, var5});
    }
}
