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
    private static final float FLOAT_VALUE_92 = 0.033333335F;
    private static final float FLOAT_VALUE_93 = 0.08F;
    private static final float FLOAT_VALUE_94 = 0.25F;
    private static final double DOUBLE_VALUE_116 = 8.0;
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Camera", "Frame blend");
    public final NumberSetting strength = new NumberSetting(this, "Strength", 0.5F, 0.1F, 1.0F, 0.05F);
    private final MotionBlurPipeline motionBlurPipeline = new MotionBlurPipeline();
    private final Matrix4f matrix4f5 = new Matrix4f();
    private Vec3d cameraPos;
    private Object world;
    private String text;
    private long lastTime42;

    public static MotionBlur get() {
        return Modules.get(MotionBlur.class);
    }

    public void renderWorld(Camera camera, Matrix4f lastProjMat) {
        if (this.isEnabled() && mc.world != null) {
            long now = System.nanoTime();
            float f = (float)(now - this.lastTime42) / 1.0E9F;
            Vec3d cameraPos = camera.getCameraPos();
            Matrix4f matrix = new Matrix4f(lastProjMat)
                .rotateX((float)Math.toRadians((double)camera.getPitch()))
                .rotateY((float)Math.toRadians((double)(camera.getYaw() + 180.0F)));
            boolean flag = this.cameraPos != null
                && this.world == mc.world
                && this.mode.getValue().equals(this.text)
                && f > 0.0F
                && f < 0.25F
                && this.cameraPos.squaredDistanceTo(cameraPos) < 64.0;
            if (this.mode.is("Camera")) {
                if (flag) {
                    Vec3d vec = cameraPos.subtract(this.cameraPos);
                    Matrix4f matrix2 = new Matrix4f(this.matrix4f5)
                        .translate((float)vec.x, (float)vec.y, (float)vec.z)
                        .mul(new Matrix4f(matrix).invert());
                    this.motionBlurPipeline.drawCamera(matrix2, this.strength.getValue() * 0.033333335F / f);
                }
            } else {
                float f1 = flag ? (float)Math.exp((double)(-f / (this.strength.getValue() * 0.08F))) : 0.0F;
                this.motionBlurPipeline.drawBlend(f1);
            }

            this.matrix4f5.set(matrix);
            this.cameraPos = cameraPos;
            this.world = mc.world;
            this.text = this.mode.getValue();
            this.lastTime42 = now;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.motionBlurPipeline.close();
        this.cameraPos = null;
        this.world = null;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.cameraPos = null;
    }
}
