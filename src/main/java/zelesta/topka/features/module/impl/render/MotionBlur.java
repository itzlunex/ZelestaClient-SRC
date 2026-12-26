package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.Camera;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.utils.render.MotionBlurPipeline;

@ModuleInfo(
    name = "Motion Blur",
    desc = "Smooths fast camera movement",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class MotionBlur extends Module {
    private static final float FLOAT_VALUE = 0.033333335F;
    private static final float FLOAT_VALUE_2 = 0.08F;
    private static final float FLOAT_VALUE_3 = 0.25F;
    private static final double DOUBLE_VALUE = 8.0;
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Camera", "Frame blend");
    public final NumberSetting strength = new NumberSetting(this, "Strength", 0.5F, 0.1F, 1.0F, 0.05F);
    private final MotionBlurPipeline motionBlurPipeline = new MotionBlurPipeline();
    private final Matrix4f matrix4f = new Matrix4f();
    private Vec3d vec3d;
    private Object field;
    private String text;
    private long longValue;

    public static MotionBlur get() {
        return Modules.get(MotionBlur.class);
    }

    public void renderWorld(Camera var1, Matrix4f var2) {
        if (this.isEnabled() && mc.world != null) {
            long i = System.nanoTime();
            float f = (float)(i - this.longValue) / 1.0E9F;
            Vec3d vec3dx = var1.getCameraPos();
            Matrix4f matrix4fx = new Matrix4f(var2)
                .rotateX((float)Math.toRadians((double)var1.getPitch()))
                .rotateY((float)Math.toRadians((double)(var1.getYaw() + 180.0F)));
            boolean flag = this.vec3d != null
                && this.field == mc.world
                && this.mode.getValue().equals(this.text)
                && f > 0.0F
                && f < 0.25F
                && this.vec3d.squaredDistanceTo(vec3dx) < 64.0;
            if (this.mode.is("Camera")) {
                if (flag) {
                    Vec3d vec3d1 = vec3dx.subtract(this.vec3d);
                    Matrix4f matrix4f1 = new Matrix4f(this.matrix4f)
                        .translate((float)vec3d1.x, (float)vec3d1.y, (float)vec3d1.z)
                        .mul(new Matrix4f(matrix4fx).invert());
                    this.motionBlurPipeline.drawCamera(matrix4f1, this.strength.getValue() * 0.033333335F / f);
                }
            } else {
                float f1 = flag ? (float)Math.exp((double)(-f / (this.strength.getValue() * 0.08F))) : 0.0F;
                this.motionBlurPipeline.drawBlend(f1);
            }

            this.matrix4f.set(matrix4fx);
            this.vec3d = vec3dx;
            this.field = mc.world;
            this.text = this.mode.getValue();
            this.longValue = i;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.motionBlurPipeline.close();
        this.vec3d = null;
        this.field = null;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.vec3d = null;
    }
}
