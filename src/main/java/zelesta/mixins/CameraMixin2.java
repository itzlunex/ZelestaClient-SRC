package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.features.module.impl.render.Animations;
import zelesta.topka.features.module.impl.render.CameraClip;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.features.module.impl.render.SmoothCamera;
import zelesta.topka.features.module.impl.render.cars.CarController;
import zelesta.topka.other.manager.event_impl.CameraPositionEvent;
import zelesta.topka.other.manager.event_impl.RotationEvent;

@Environment(EnvType.CLIENT)
@Mixin({Camera.class})
public abstract class CameraMixin2 {
    @Unique
    private RotationEvent night$rotationEvent;
    @Unique
    private float night$originalYaw;
    @Unique
    private float night$originalPitch;
    @Unique
    private boolean night$inverseView;
    @Shadow
    private Entity focusedEntity;
    @Shadow
    private float lastTickProgress;
    @Shadow
    private Vec3d pos;
    @Shadow
    @Final
    private Mutable blockPos;

    @Inject(
        method = {"update"},
        at = {@At("HEAD")}
    )
    private void onUpdateHead(World world, Entity entity, boolean var3, boolean var4, float partialTicks, CallbackInfo ci) {
        this.night$inverseView = var3 && var4;
        if (entity != null) {
            this.night$originalYaw = entity.getYaw(partialTicks);
            this.night$originalPitch = entity.getPitch(partialTicks);
            this.night$rotationEvent = new RotationEvent(this.night$originalYaw, this.night$originalPitch, partialTicks);
            this.night$rotationEvent.hook();
        } else {
            this.night$rotationEvent = null;
        }
    }

    @ModifyArgs(
        method = {"update"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V"
        )
    )
    private void zelesta$lowerTPAuraView(Args args, World world, Entity player, boolean var4, boolean var5, float var6) {
        if (var4 && player != null && player == MinecraftClient.getInstance().player && Speed.isTPAuraActive()) {
            double y = MathHelper.lerp((double)var6, player.lastY, player.getY());
            double d1 = (Double)args.get(1);
            double d2 = Speed.tpAuraRenderY(player, y) + Math.max(0.25, d1 - y);
            if (d2 < d1) {
                Vec3d vec = new Vec3d((Double)args.get(0), d1, (Double)args.get(2));
                BlockHitResult hit = world.raycast(
                    new RaycastContext(vec, new Vec3d(vec.x, d2, vec.z), ShapeType.COLLIDER, FluidHandling.NONE, player)
                );
                if (hit.getType() != Type.MISS) {
                    d2 = Math.min(d1, hit.getPos().y + 0.12);
                }

                args.set(1, d2);
            }
        }
    }

    @ModifyVariable(
        method = {"clipToSpace"},
        at = @At("HEAD"),
        argsOnly = true
    )
    private float zelesta$clipDistance(float var1) {
        CameraClip cameraClip = CameraClip.get();
        return cameraClip != null && cameraClip.isEnabled() && !cameraClip.noClip.getValue() ? cameraClip.distance.getValue() : var1;
    }

    @Inject(
        method = {"clipToSpace"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onClipToSpace(float var1, CallbackInfoReturnable<Float> cir) {
        CameraClip cameraClip = CameraClip.get();
        if (cameraClip != null && cameraClip.isEnabled() && cameraClip.noClip.getValue()) {
            cir.setReturnValue(cameraClip.distance.getValue());
        } else if (Removals.hides("Camera through blocks")) {
            cir.setReturnValue(var1);
        } else {
            Animations animations = Client.get() != null && Client.get().moduleManager() != null ? Client.get().moduleManager().get(Animations.class) : null;
            if (animations != null
                && animations.isEnabled()
                && animations.perspective.getValue()
                && !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
                float perspective = animations.perspective();
                if (perspective > 0.05F) {
                    cir.setReturnValue(var1 * perspective);
                    return;
                }
            }

            SmoothCamera smoothCamera = SmoothCamera.get();
            if (smoothCamera != null && smoothCamera.isEnabled() && !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
                cir.setReturnValue(smoothCamera.getInterpolatedDistance(MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(true)));
            }
        }
    }

    @Shadow
    public abstract void setRotation(float var1, float pitch);

    @Shadow
    protected abstract void setPos(double var1, double var3, double var5);

    @Unique
    private float zelesta$rideYaw() {
        return this.focusedEntity == MinecraftClient.getInstance().player && CarController.mounted() ? CarController.cameraYawOffset(this.lastTickProgress) : 0.0F;
    }

    @Redirect(
        method = {"update"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"
        )
    )
    private void redirectSetRotation(Camera camera, float var2, float pitch) {
        float f = this.zelesta$rideYaw();
        if (this.night$rotationEvent != null
            && (this.night$rotationEvent.getYaw() != this.night$originalYaw || this.night$rotationEvent.getPitch() != this.night$originalPitch)) {
            if (this.night$inverseView) {
                this.setRotation(this.night$rotationEvent.getYaw() + 180.0F + f, -this.night$rotationEvent.getPitch());
            } else {
                this.setRotation(this.night$rotationEvent.getYaw() + f, this.night$rotationEvent.getPitch());
            }
        } else {
            this.setRotation(var2 + f, pitch);
        }
    }

    @Inject(
        method = {"setPos(Lnet/minecraft/util/math/Vec3d;)V"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void posHook(Vec3d pos, CallbackInfo ci) {
        CameraPositionEvent cameraPositionEvent = new CameraPositionEvent(pos);
        cameraPositionEvent.hook();
        this.pos = pos = cameraPositionEvent.getPos();
        this.blockPos.set(pos.x, pos.y, pos.z);
        ci.cancel();
    }
}
