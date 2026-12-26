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

    public static HitResult pick(Entity var0, float var1, Supplier<HitResult> var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (CarController.driving() && var0 == minecraftclient.player && (minecraftclient.isIntegratedServerRunning() || CarController.spec().car())) {
            CarCamera.Data_ss carcamera$data_ss = THREAD_LOCAL.get();
            THREAD_LOCAL.set(new CarCamera.Data_ss(var0, var1));

            HitResult hitresult;
            try {
                hitresult = var2.get();
            } finally {
                if (carcamera$data_ss == null) {
                    THREAD_LOCAL.remove();
                } else {
                    THREAD_LOCAL.set(carcamera$data_ss);
                }
            }

            return hitresult;
        } else {
            return var2.get();
        }
    }

    public static Vec3d view(Entity var0) {
        float f = THREAD_LOCAL.get().delta;
        return var0.getRotationVector(var0.getPitch(f), var0.getYaw(f) + CarController.cameraYawOffset(f));
    }

    public static Vec3d eye(Entity var0, Vec3d var1) {
        if (!CarRenderer.cockpitActive()) {
            return var1;
        } else {
            float f = THREAD_LOCAL.get().delta;
            Vec3d vec3d = var0.getLerpedPos(f).add(0.0, (double)var0.getStandingEyeHeight(), 0.0);
            return vec3d.lerp(CarRenderer.cockpitPosition(f), (double)CarController.boarding(f));
        }
    }

    public static boolean applies(Entity var0) {
        CarCamera.Data_ss carcamera$data_ss = THREAD_LOCAL.get();
        return carcamera$data_ss != null && carcamera$data_ss.camera == var0;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ss(Entity camera, float delta) {
    }
}
