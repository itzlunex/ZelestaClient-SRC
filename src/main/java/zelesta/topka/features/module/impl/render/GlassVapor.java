package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.TintSettings;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlassVaporPipeline;
import zelesta.topka.other.utils.render.Unnamed_Ddm;

@ModuleInfo(
    name = "Glass Vapor",
    category = Category.RENDER,
    desc = "Vapor movement trail"
)
@Environment(EnvType.CLIENT)
public class GlassVapor extends Module {
    private static final int INT_VALUE_123 = 240;
    private static final float FLOAT_VALUE_72 = 0.05F;
    private static final float FLOAT_VALUE_73 = 1.85F;
    public final NumberSetting density = new NumberSetting(this, "Density", 5.0F, 1.0F, 12.0F, 1.0F);
    public final NumberSetting spawnRate = new NumberSetting(this, "Drops per second", 14.0F, 4.0F, 30.0F, 1.0F);
    public final BooleanSetting onJumps = new BooleanSetting(this, "On jumps", true);
    public final NumberSetting blobSize = new NumberSetting(this, "Size", 0.3F, 0.15F, 0.55F, 0.01F);
    public final NumberSetting riseHeight = new NumberSetting(this, "Rise height", 1.6F, 0.6F, 3.0F, 0.1F);
    public final NumberSetting lifetime = new NumberSetting(this, "Lifetime", 1600.0F, 900.0F, 3000.0F, 50.0F);
    public final NumberSetting distort = new NumberSetting(this, "Distortion", 1.0F, 0.2F, 3.0F, 0.1F);
    public final NumberSetting ripple = new NumberSetting(this, "Ripple", 1.0F, 0.0F, 3.0F, 0.1F);
    public final NumberSetting rim = new NumberSetting(this, "Rim", 0.7F, 0.0F, 1.5F, 0.05F);
    public final NumberSetting chroma = new NumberSetting(this, "Chroma", 0.35F, 0.0F, 1.0F, 0.05F);
    public final NumberSetting tintStrength = new NumberSetting(this, "Tint strength", 45.0F, 0.0F, 100.0F, 1.0F);
    public final TintSettings tint = new TintSettings(this, "Tint mode", "Tint", -6234881).defaultTo("Custom");
    private final List<GlassVapor.Inner_ic> list21 = new ArrayList<>();
    private final float[] floatValues4 = new float[3856];
    private final Matrix4f matrix4f2 = new Matrix4f();
    private final Vector4f vector4f = new Vector4f();
    private final Vector4f vector4f2 = new Vector4f();
    private final GlassVaporPipeline glassVaporPipeline = new GlassVaporPipeline();
    private Vec3d lerpedPos;
    private Vec3d lerpedPos2;
    private long longValue30;
    private long longValue31;
    private float floatValue26;
    private float floatValue27;
    private float floatValue28;
    private float floatValue29;

    public static GlassVapor get() {
        return Modules.get(GlassVapor.class);
    }

    private static float linearizeDepth(float var0, float var1, float var2) {
        float f = var0 * 2.0F - 1.0F;
        return 2.0F * var1 * var2 / (var2 + var1 - f * (var2 - var1));
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list21.clear();
        this.lerpedPos = null;
        this.lerpedPos2 = null;
        this.longValue30 = 0L;
        this.longValue31 = 0L;
        this.glassVaporPipeline.reset();
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            float tickDelta = renderEvent.getTickDelta();
            Vec3d lerpedPos = mc.player.getLerpedPos(tickDelta);
            Vec3d lerpedPos2 = this.lerpedPos;
            boolean flag = false;
            if (lerpedPos2 != null) {
                double deltaX = lerpedPos.x - lerpedPos2.x;
                double deltaY = lerpedPos.y - lerpedPos2.y;
                double deltaZ = lerpedPos.z - lerpedPos2.z;
                double d3 = deltaX * deltaX + deltaZ * deltaZ;
                boolean flag1 = mc.player.isOnGround() && d3 > 1.0E-6;
                boolean flag2 = this.onJumps.getValue() && !mc.player.isOnGround() && (d3 > 1.0E-6 || Math.abs(deltaY) > 1.0E-4);
                flag = flag1 || flag2;
            }

            this.updatePuffs(lerpedPos, flag, now);
            this.lerpedPos = lerpedPos;
            this.list21.removeIf(inner -> (float)(now - inner.spawnMs) >= inner.delayMs + inner.burstMs + inner.riseMs);
            this.renderVapor(renderEvent, now);
        } else {
            this.list21.clear();
            this.lerpedPos = null;
            this.lerpedPos2 = null;
        }
    }

    @Override
    public void onDisable() {
        this.list21.clear();
        this.lerpedPos = null;
        this.lerpedPos2 = null;
        this.glassVaporPipeline.close();
    }

    @Override
    public void onEnable() {
        this.list21.clear();
        this.lerpedPos = mc.player == null ? null : new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        this.lerpedPos2 = null;
        this.longValue30 = 0L;
        this.longValue31 = 0L;
        this.glassVaporPipeline.reset();
    }

    private void renderVapor(RenderEvent renderEvent, long now) {
        if (!this.list21.isEmpty() && mc.getFramebuffer() != null) {
            Framebuffer framebuffer = mc.getFramebuffer();
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            float f = Math.max(192.0F, (float)((Integer)mc.options.getViewDistance().getValue() + 1) * 16.0F);
            float riseHeight = this.riseHeight.getValue();
            Arrays.fill(this.floatValues4, 0.0F);
            this.matrix4f2.set(Unnamed_Ddm.Inner_fo.lastProjMat).mul(renderEvent.getMatrixStack().peek().getPositionMatrix());
            int i = 0;

            for (int j = this.list21.size() - 1; j >= 0 && i < 240; j--) {
                GlassVapor.Inner_ic inner = this.list21.get(j);
                float elapsed = (float)(now - inner.spawnMs);
                if (!(elapsed < inner.delayMs)) {
                    float f3;
                    float f4;
                    float f5;
                    float f6;
                    float f7;
                    if (elapsed < inner.delayMs + inner.burstMs) {
                        float f8 = smoothStep((elapsed - inner.delayMs) / inner.burstMs);
                        f3 = inner.dropR * f8;
                        f4 = f3 * (0.55F + 0.3F * f8);
                        f5 = f4 * 0.55F;
                        f6 = smoothStep(Math.min(f8 * 2.0F, 1.0F));
                        f7 = 0.15F * f8;
                    } else {
                        float f13 = (elapsed - inner.delayMs - inner.burstMs) / inner.riseMs;
                        f3 = inner.dropR * (1.0F - 0.45F * f13);
                        float sin = (float)Math.sin(Math.PI * (double)smoothStep(Math.min(f13 * 1.2F, 1.0F)));
                        f4 = f3 * (0.85F + 1.15F * sin);
                        f5 = inner.dropR * 0.85F * 0.55F + riseHeight * inner.riseMul * (float)Math.pow((double)f13, 1.3);
                        f6 = 1.0F - smoothStep(MathHelper.clamp((f13 - 0.72F) / 0.28F, 0.0F, 1.0F));
                        f7 = 0.15F + 0.85F * f13;
                    }

                    if (!(f6 <= 0.01F) && !(f3 <= 0.01F)) {
                        float f14 = (float)now * 0.001F;
                        float f15 = (float)(
                            Math.sin((double)(f14 * inner.wobSpeed + inner.phase))
                                * (double)inner.wobAmp
                                * (double)f7
                        );
                        float f10 = (float)(
                            Math.cos((double)(f14 * inner.wobSpeed * 0.83F + inner.phase * 1.7F))
                                * (double)inner.wobAmp
                                * (double)f7
                        );
                        float f11 = f3 * 1.85F;
                        float f12 = f4 * 1.85F;
                        i = this.writePuff(
                            i,
                            cameraPos,
                            inner.x + (double)f15,
                            inner.y + (double)f5,
                            inner.z + (double)f10,
                            f11,
                            f12,
                            f11,
                            f6,
                            Math.max(f11, f12) * 0.55F,
                            inner.colorIndex,
                            inner.phase,
                            0.1F,
                            1.0F,
                            f
                        );
                    }
                }
            }

            if (i != 0) {
                this.floatValues4[0] = (float)i;
                this.floatValues4[1] = (float)framebuffer.textureWidth / (float)Math.max(1, framebuffer.textureHeight);
                this.floatValues4[2] = (float)(now % 100000L) / 1000.0F;
                this.floatValues4[3] = 0.016F * this.distort.getValue();
                this.floatValues4[4] = this.rim.getValue();
                this.floatValues4[5] = MathHelper.clamp(this.tintStrength.getValue() / 100.0F, 0.0F, 1.0F);
                this.floatValues4[6] = 0.008F * this.ripple.getValue();
                this.floatValues4[7] = 1.0F;
                this.floatValues4[8] = 0.05F;
                this.floatValues4[9] = f;
                this.floatValues4[10] = this.chroma.getValue() * 0.6F;
                this.floatValues4[11] = 0.0F;
                this.glassVaporPipeline.apply(framebuffer, this.floatValues4);
            }
        }
    }

    private void updatePuffs(Vec3d lerpedPos, boolean var2, long spawnMs) {
        if (var2) {
            float clamped = MathHelper.clamp(1.5F / Math.max(1.0F, this.density.getValue()), 0.1F, 1.5F);
            if (this.lerpedPos2 == null || !(this.lerpedPos2.squaredDistanceTo(lerpedPos) < (double)(clamped * clamped))) {
                this.lerpedPos2 = lerpedPos;
                long i = this.longValue31++;
                long j = (long)(1000.0F / Math.max(1.0F, this.spawnRate.getValue()));
                if (spawnMs >= this.longValue30) {
                    this.longValue30 = spawnMs + (long)((float)j * (0.8F + 0.4F * hashToUnit(i + 11L)));
                    GlassVapor.Inner_ic inner = new GlassVapor.Inner_ic();
                    inner.x = lerpedPos.x + (double)((hashToUnit(i) - 0.5F) * 0.35F);
                    inner.y = lerpedPos.y + 0.02;
                    inner.z = lerpedPos.z + (double)((hashToUnit(i + 1L) - 0.5F) * 0.35F);
                    inner.spawnMs = spawnMs;
                    inner.delayMs = 0.0F;
                    inner.burstMs = 120.0F * (0.8F + 0.4F * hashToUnit(i + 3L));
                    inner.riseMs = this.lifetime.getValue() * (0.85F + 0.3F * hashToUnit(i + 4L));
                    inner.dropR = this.blobSize.getValue() * (0.75F + 0.5F * hashToUnit(i + 6L));
                    inner.colorIndex = (int)(i * 30L % 360L);
                    inner.riseMul = 0.85F + hashToUnit(i + 7L) * 0.35F;
                    inner.wobAmp = 0.1F + hashToUnit(i + 8L) * 0.12F;
                    inner.wobSpeed = 1.6F + hashToUnit(i + 9L) * 1.8F;
                    inner.phase = hashToUnit(i + 10L) * (float) (Math.PI * 2);
                    this.list21.add(inner);

                    while (this.list21.size() > 240) {
                        this.list21.remove(0);
                    }
                }
            }
        }
    }

    private static float edgeFade(float length, float length2) {
        float length3 = Math.max(length, length2);
        return 1.0F - smoothStep(MathHelper.clamp((length3 - 0.5F) / 0.35F, 0.0F, 1.0F));
    }

    private static float cameraFade(float var0, float var1, float var2, float var3) {
        float f = (float)Math.sqrt((double)(var0 * var0 + var1 * var1 + var2 * var2)) - var3;
        return smoothStep(MathHelper.clamp((f - 0.6F) / 0.75F, 0.0F, 1.0F));
    }

    private static float smoothStep(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private boolean projectToScreen(float var1, float var2, float var3, float var4) {
        this.vector4f.set(var1, var2, var3, 1.0F);
        this.matrix4f2.transform(this.vector4f);
        if (this.vector4f.w <= 0.05F) {
            return false;
        } else {
            float f = 1.0F / this.vector4f.w;
            this.floatValue26 = this.vector4f.x * f * 0.5F + 0.5F;
            this.floatValue27 = this.vector4f.y * f * 0.5F + 0.5F;
            this.floatValue28 = linearizeDepth(this.vector4f.z * f * 0.5F + 0.5F, 0.05F, var4);
            return true;
        }
    }

    private static boolean isOnScreen(float var0, float var1, float length, float length2) {
        float f = (length + length2) * 1.5F + 0.05F;
        return var0 >= -f && var0 <= 1.0F + f && var1 >= -f && var1 <= 1.0F + f;
    }

    private static float hashToUnit(long var0) {
        long i = (var0 ^ var0 >>> 33) * -336448155523654707L;
        i ^= i >>> 33;
        return (float)(i >>> 8 & 16777215L) / 1.6777216E7F;
    }

    private int writePuff(
        int var1,
        Vec3d cameraPos,
        double var3,
        double var5,
        double var7,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        int colorIndex,
        float phase,
        float var16,
        float var17,
        float var18
    ) {
        float f = (float)(var3 - cameraPos.x);
        float f1 = (float)(var5 - cameraPos.y);
        float f2 = (float)(var7 - cameraPos.z);
        float f3 = var12 * cameraFade(f, f1, f2, var13);
        if (!(f3 <= 0.01F) && this.projectToScreen(f, f1, f2, var18)) {
            float f4 = this.floatValue26;
            float f5 = this.floatValue27;
            float f6 = this.floatValue28;
            float f7 = this.viewDepth(var9, 0.0F, 0.0F);
            float f8 = this.floatValue29;
            float f9 = this.viewDepth(0.0F, var10, 0.0F);
            float f10 = this.floatValue29;
            float f11 = this.viewDepth(0.0F, 0.0F, var11);
            float f12 = this.floatValue29;
            float f13 = f7 * f7 + f9 * f9 + f11 * f11;
            float f14 = f7 * f8 + f9 * f10 + f11 * f12;
            float f15 = f8 * f8 + f10 * f10 + f12 * f12;
            float f16 = 0.5F * (f13 + f15);
            float length = (float)Math.sqrt((double)(0.25F * (f13 - f15) * (f13 - f15) + f14 * f14));
            float f18 = f16 + length;
            float f19 = Math.max(f16 - length, 1.0E-12F);
            float length2 = (float)Math.sqrt((double)f18);
            float length3 = (float)Math.sqrt((double)f19);
            if (!(length2 < 1.0E-5F) && !(length3 < 1.0E-5F)) {
                f3 *= edgeFade(length2, length3);
                if (!(f3 <= 0.01F) && isOnScreen(f4, f5, length2, length3)) {
                    float f22;
                    float f23;
                    if (Math.abs(f14) > 1.0E-10F) {
                        f22 = f14;
                        f23 = f18 - f13;
                    } else if (f13 >= f15) {
                        f22 = 1.0F;
                        f23 = 0.0F;
                    } else {
                        f22 = 0.0F;
                        f23 = 1.0F;
                    }

                    float length4 = (float)Math.sqrt((double)(f22 * f22 + f23 * f23));
                    if (length4 < 1.0E-12F) {
                        f22 = 1.0F;
                        f23 = 0.0F;
                        length4 = 1.0F;
                    }

                    f22 /= length4;
                    f23 /= length4;
                    int i = 16 + var1 * 16;
                    this.floatValues4[i] = f4;
                    this.floatValues4[i + 1] = f5;
                    this.floatValues4[i + 2] = f6;
                    this.floatValues4[i + 3] = f3;
                    this.floatValues4[i + 4] = f22 * length2;
                    this.floatValues4[i + 5] = f23 * length2;
                    this.floatValues4[i + 6] = -f23 * length3;
                    this.floatValues4[i + 7] = f22 * length3;
                    this.floatValues4[i + 8] = 0.0F;
                    this.floatValues4[i + 9] = phase;
                    this.floatValues4[i + 10] = var16;
                    this.floatValues4[i + 11] = var17;
                    int clientColor1 = ColorUtil.getClientColor1(colorIndex);
                    int k = ColorUtil.interpolateColor(clientColor1, this.tint.get(), 0.35F);
                    this.floatValues4[i + 12] = (float)(k >> 16 & 0xFF) / 255.0F;
                    this.floatValues4[i + 13] = (float)(k >> 8 & 0xFF) / 255.0F;
                    this.floatValues4[i + 14] = (float)(k & 0xFF) / 255.0F;
                    return var1 + 1;
                } else {
                    return var1;
                }
            } else {
                return var1;
            }
        } else {
            return var1;
        }
    }

    private float viewDepth(float var1, float var2, float var3) {
        this.vector4f2.set(var1, var2, var3, 0.0F);
        this.matrix4f2.transform(this.vector4f2);
        float f = 1.0F / (this.vector4f.w * this.vector4f.w);
        float f1 = 0.5F * (this.vector4f2.x * this.vector4f.w - this.vector4f.x * this.vector4f2.w) * f;
        this.floatValue29 = 0.5F * (this.vector4f2.y * this.vector4f.w - this.vector4f.y * this.vector4f2.w) * f;
        return f1;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ic {
        public double x;
        public double y;
        public double z;
        public long spawnMs;
        public float delayMs;
        public float burstMs;
        public float riseMs;
        public float dropR;
        public int colorIndex;
        public float riseMul;
        public float wobAmp;
        public float wobSpeed;
        public float phase;
    }
}
