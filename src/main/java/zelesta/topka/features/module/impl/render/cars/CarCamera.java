package zelesta.topka.features.module.impl.render.cars;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class CarCamera {
    private static final ThreadLocal<CarCamera.Data_ss> THREAD_LOCAL = new ThreadLocal<>();

    private CarCamera() {
    }

    public static HitResult pick(Entity camera, float delta, Supplier<HitResult> supplier) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (CarController.driving() && camera == client.player && (client.isIntegratedServerRunning() || CarController.spec().car())) {
            CarCamera.Data_ss data = THREAD_LOCAL.get();
            THREAD_LOCAL.set(new CarCamera.Data_ss(camera, delta));

            HitResult hitResult;
            try {
                hitResult = supplier.get();
            } finally {
                if (data == null) {
                    THREAD_LOCAL.remove();
                } else {
                    THREAD_LOCAL.set(data);
                }
            }

            return hitResult;
        } else {
            return supplier.get();
        }
    }

    public static Vec3d view(Entity entity) {
        float delta = THREAD_LOCAL.get().delta;
        return entity.getRotationVector(entity.getPitch(delta), entity.getYaw(delta) + CarController.cameraYawOffset(delta));
    }

    public static Vec3d eye(Entity entity, Vec3d returnValue) {
        if (!CarRenderer.cockpitActive()) {
            return returnValue;
        } else {
            float delta = THREAD_LOCAL.get().delta;
            Vec3d vec = entity.getLerpedPos(delta).add(0.0, (double)entity.getStandingEyeHeight(), 0.0);
            return vec.lerp(CarRenderer.cockpitPosition(delta), (double)CarController.boarding(delta));
        }
    }

    public static boolean applies(Entity entity) {
        CarCamera.Data_ss data = THREAD_LOCAL.get();
        return data != null && data.camera == entity;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ss(Entity camera, float delta) {
    }
}
