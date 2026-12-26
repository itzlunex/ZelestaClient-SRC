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
    private void onUpdateHead(World var1, Entity var2, boolean var3, boolean var4, float var5, CallbackInfo var6) {
        this.night$inverseView = var3 && var4;
        if (var2 != null) {
            this.night$originalYaw = var2.getYaw(var5);
            this.night$originalPitch = var2.getPitch(var5);
            this.night$rotationEvent = new RotationEvent(this.night$originalYaw, this.night$originalPitch, var5);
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
    private void zelesta$lowerTPAuraView(Args var1, World var2, Entity var3, boolean var4, boolean var5, float var6) {
        if (var4 && var3 != null && var3 == MinecraftClient.getInstance().player && Speed.isTPAuraActive()) {
            double d0 = MathHelper.lerp((double)var6, var3.lastY, var3.getY());
            double d1 = (Double)var1.get(1);
            double d2 = Speed.tpAuraRenderY(var3, d0) + Math.max(0.25, d1 - d0);
            if (d2 < d1) {
                Vec3d vec3d = new Vec3d((Double)var1.get(0), d1, (Double)var1.get(2));
                BlockHitResult blockhitresult = var2.raycast(
                    new RaycastContext(vec3d, new Vec3d(vec3d.x, d2, vec3d.z), ShapeType.COLLIDER, FluidHandling.NONE, var3)
                );
                if (blockhitresult.getType() != Type.MISS) {
                    d2 = Math.min(d1, blockhitresult.getPos().y + 0.12);
                }

                var1.set(1, d2);
            }
        }
    }

    @ModifyVariable(
        method = {"clipToSpace"},
        at = @At("HEAD"),
        argsOnly = true
    )
    private float zelesta$clipDistance(float var1) {
        CameraClip cameraclip = CameraClip.get();
        return cameraclip != null && cameraclip.isEnabled() && !cameraclip.noClip.getValue() ? cameraclip.distance.getValue() : var1;
    }

    @Inject(
        method = {"clipToSpace"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onClipToSpace(float var1, CallbackInfoReturnable<Float> var2) {
        CameraClip cameraclip = CameraClip.get();
        if (cameraclip != null && cameraclip.isEnabled() && cameraclip.noClip.getValue()) {
            var2.setReturnValue(cameraclip.distance.getValue());
        } else if (Removals.hides("Camera through blocks")) {
            var2.setReturnValue(var1);
        } else {
            Animations animations = Client.get() != null && Client.get().moduleManager() != null ? Client.get().moduleManager().get(Animations.class) : null;
            if (animations != null
                && animations.isEnabled()
                && animations.perspective.getValue()
                && !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
                float f = animations.perspective();
                if (f > 0.05F) {
                    var2.setReturnValue(var1 * f);
                    return;
                }
            }

            SmoothCamera smoothcamera = SmoothCamera.get();
            if (smoothcamera != null && smoothcamera.isEnabled() && !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
                var2.setReturnValue(smoothcamera.getInterpolatedDistance(MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(true)));
            }
        }
    }

    @Shadow
    public abstract void setRotation(float var1, float var2);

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
    private void redirectSetRotation(Camera var1, float var2, float var3) {
        float f = this.zelesta$rideYaw();
        if (this.night$rotationEvent != null
            && (this.night$rotationEvent.getYaw() != this.night$originalYaw || this.night$rotationEvent.getPitch() != this.night$originalPitch)) {
            if (this.night$inverseView) {
                this.setRotation(this.night$rotationEvent.getYaw() + 180.0F + f, -this.night$rotationEvent.getPitch());
            } else {
                this.setRotation(this.night$rotationEvent.getYaw() + f, this.night$rotationEvent.getPitch());
            }
        } else {
            this.setRotation(var2 + f, var3);
        }
    }

    @Inject(
        method = {"setPos(Lnet/minecraft/util/math/Vec3d;)V"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void posHook(Vec3d var1, CallbackInfo var2) {
        CameraPositionEvent camerapositionevent = new CameraPositionEvent(var1);
        camerapositionevent.hook();
        this.pos = var1 = camerapositionevent.getPos();
        this.blockPos.set(var1.x, var1.y, var1.z);
        var2.cancel();
    }
}
