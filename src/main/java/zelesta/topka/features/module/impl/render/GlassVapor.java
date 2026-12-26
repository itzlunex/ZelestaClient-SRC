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
    private static final int INT_VALUE = 240;
    private static final float FLOAT_VALUE = 0.05F;
    private static final float FLOAT_VALUE_2 = 1.85F;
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
    private final List<GlassVapor.Inner_ic> list = new ArrayList<>();
    private final float[] floatValues = new float[3856];
    private final Matrix4f matrix4f = new Matrix4f();
    private final Vector4f vector4f = new Vector4f();
    private final Vector4f vector4f2 = new Vector4f();
    private final GlassVaporPipeline glassVaporPipeline = new GlassVaporPipeline();
    private Vec3d vec3d;
    private Vec3d vec3d2;
    private long longValue;
    private long longValue2;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;

    public static GlassVapor get() {
        return Modules.get(GlassVapor.class);
    }

    private static float priv_fij(float var0, float var1, float var2) {
        float f = var0 * 2.0F - 1.0F;
        return 2.0F * var1 * var2 / (var2 + var1 - f * (var2 - var1));
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
        this.vec3d = null;
        this.vec3d2 = null;
        this.longValue = 0L;
        this.longValue2 = 0L;
        this.glassVaporPipeline.reset();
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            float f = var1.getTickDelta();
            Vec3d vec3dx = mc.player.getLerpedPos(f);
            Vec3d vec3d1 = this.vec3d;
            boolean flag = false;
            if (vec3d1 != null) {
                double d0 = vec3dx.x - vec3d1.x;
                double d1 = vec3dx.y - vec3d1.y;
                double d2 = vec3dx.z - vec3d1.z;
                double d3 = d0 * d0 + d2 * d2;
                boolean flag1 = mc.player.isOnGround() && d3 > 1.0E-6;
                boolean flag2 = this.onJumps.getValue() && !mc.player.isOnGround() && (d3 > 1.0E-6 || Math.abs(d1) > 1.0E-4);
                flag = flag1 || flag2;
            }

            this.priv_sij(vec3dx, flag, i);
            this.vec3d = vec3dx;
            this.list.removeIf(var2x -> (float)(i - var2x.spawnMs) >= var2x.delayMs + var2x.burstMs + var2x.riseMs);
            this.priv_xij(var1, i);
        } else {
            this.list.clear();
            this.vec3d = null;
            this.vec3d2 = null;
        }
    }

    @Override
    public void onDisable() {
        this.list.clear();
        this.vec3d = null;
        this.vec3d2 = null;
        this.glassVaporPipeline.close();
    }

    @Override
    public void onEnable() {
        this.list.clear();
        this.vec3d = mc.player == null ? null : new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        this.vec3d2 = null;
        this.longValue = 0L;
        this.longValue2 = 0L;
        this.glassVaporPipeline.reset();
    }

    private void priv_xij(RenderEvent var1, long var2) {
        if (!this.list.isEmpty() && mc.getFramebuffer() != null) {
            Framebuffer framebuffer = mc.getFramebuffer();
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d vec3dx = camera.getCameraPos();
            float f = Math.max(192.0F, (float)((Integer)mc.options.getViewDistance().getValue() + 1) * 16.0F);
            float f1 = this.riseHeight.getValue();
            Arrays.fill(this.floatValues, 0.0F);
            this.matrix4f.set(Unnamed_Ddm.Inner_fo.lastProjMat).mul(var1.getMatrixStack().peek().getPositionMatrix());
            int i = 0;

            for (int j = this.list.size() - 1; j >= 0 && i < 240; j--) {
                GlassVapor.Inner_ic glassvapor$inner_ic = this.list.get(j);
                float f2 = (float)(var2 - glassvapor$inner_ic.spawnMs);
                if (!(f2 < glassvapor$inner_ic.delayMs)) {
                    float f3;
                    float f4;
                    float f5;
                    float f6;
                    float f7;
                    if (f2 < glassvapor$inner_ic.delayMs + glassvapor$inner_ic.burstMs) {
                        float f8 = priv_pij((f2 - glassvapor$inner_ic.delayMs) / glassvapor$inner_ic.burstMs);
                        f3 = glassvapor$inner_ic.dropR * f8;
                        f4 = f3 * (0.55F + 0.3F * f8);
                        f5 = f4 * 0.55F;
                        f6 = priv_pij(Math.min(f8 * 2.0F, 1.0F));
                        f7 = 0.15F * f8;
                    } else {
                        float f13 = (f2 - glassvapor$inner_ic.delayMs - glassvapor$inner_ic.burstMs) / glassvapor$inner_ic.riseMs;
                        f3 = glassvapor$inner_ic.dropR * (1.0F - 0.45F * f13);
                        float f9 = (float)Math.sin(Math.PI * (double)priv_pij(Math.min(f13 * 1.2F, 1.0F)));
                        f4 = f3 * (0.85F + 1.15F * f9);
                        f5 = glassvapor$inner_ic.dropR * 0.85F * 0.55F + f1 * glassvapor$inner_ic.riseMul * (float)Math.pow((double)f13, 1.3);
                        f6 = 1.0F - priv_pij(MathHelper.clamp((f13 - 0.72F) / 0.28F, 0.0F, 1.0F));
                        f7 = 0.15F + 0.85F * f13;
                    }

                    if (!(f6 <= 0.01F) && !(f3 <= 0.01F)) {
                        float f14 = (float)var2 * 0.001F;
                        float f15 = (float)(
                            Math.sin((double)(f14 * glassvapor$inner_ic.wobSpeed + glassvapor$inner_ic.phase))
                                * (double)glassvapor$inner_ic.wobAmp
                                * (double)f7
                        );
                        float f10 = (float)(
                            Math.cos((double)(f14 * glassvapor$inner_ic.wobSpeed * 0.83F + glassvapor$inner_ic.phase * 1.7F))
                                * (double)glassvapor$inner_ic.wobAmp
                                * (double)f7
                        );
                        float f11 = f3 * 1.85F;
                        float f12 = f4 * 1.85F;
                        i = this.priv_eij(
                            i,
                            vec3dx,
                            glassvapor$inner_ic.x + (double)f15,
                            glassvapor$inner_ic.y + (double)f5,
                            glassvapor$inner_ic.z + (double)f10,
                            f11,
                            f12,
                            f11,
                            f6,
                            Math.max(f11, f12) * 0.55F,
                            glassvapor$inner_ic.colorIndex,
                            glassvapor$inner_ic.phase,
                            0.1F,
                            1.0F,
                            f
                        );
                    }
                }
            }

            if (i != 0) {
                this.floatValues[0] = (float)i;
                this.floatValues[1] = (float)framebuffer.textureWidth / (float)Math.max(1, framebuffer.textureHeight);
                this.floatValues[2] = (float)(var2 % 100000L) / 1000.0F;
                this.floatValues[3] = 0.016F * this.distort.getValue();
                this.floatValues[4] = this.rim.getValue();
                this.floatValues[5] = MathHelper.clamp(this.tintStrength.getValue() / 100.0F, 0.0F, 1.0F);
                this.floatValues[6] = 0.008F * this.ripple.getValue();
                this.floatValues[7] = 1.0F;
                this.floatValues[8] = 0.05F;
                this.floatValues[9] = f;
                this.floatValues[10] = this.chroma.getValue() * 0.6F;
                this.floatValues[11] = 0.0F;
                this.glassVaporPipeline.apply(framebuffer, this.floatValues);
            }
        }
    }

    private void priv_sij(Vec3d var1, boolean var2, long var3) {
        if (var2) {
            float f = MathHelper.clamp(1.5F / Math.max(1.0F, this.density.getValue()), 0.1F, 1.5F);
            if (this.vec3d2 == null || !(this.vec3d2.squaredDistanceTo(var1) < (double)(f * f))) {
                this.vec3d2 = var1;
                long i = this.longValue2++;
                long j = (long)(1000.0F / Math.max(1.0F, this.spawnRate.getValue()));
                if (var3 >= this.longValue) {
                    this.longValue = var3 + (long)((float)j * (0.8F + 0.4F * priv_wij(i + 11L)));
                    GlassVapor.Inner_ic glassvapor$inner_ic = new GlassVapor.Inner_ic();
                    glassvapor$inner_ic.x = var1.x + (double)((priv_wij(i) - 0.5F) * 0.35F);
                    glassvapor$inner_ic.y = var1.y + 0.02;
                    glassvapor$inner_ic.z = var1.z + (double)((priv_wij(i + 1L) - 0.5F) * 0.35F);
                    glassvapor$inner_ic.spawnMs = var3;
                    glassvapor$inner_ic.delayMs = 0.0F;
                    glassvapor$inner_ic.burstMs = 120.0F * (0.8F + 0.4F * priv_wij(i + 3L));
                    glassvapor$inner_ic.riseMs = this.lifetime.getValue() * (0.85F + 0.3F * priv_wij(i + 4L));
                    glassvapor$inner_ic.dropR = this.blobSize.getValue() * (0.75F + 0.5F * priv_wij(i + 6L));
                    glassvapor$inner_ic.colorIndex = (int)(i * 30L % 360L);
                    glassvapor$inner_ic.riseMul = 0.85F + priv_wij(i + 7L) * 0.35F;
                    glassvapor$inner_ic.wobAmp = 0.1F + priv_wij(i + 8L) * 0.12F;
                    glassvapor$inner_ic.wobSpeed = 1.6F + priv_wij(i + 9L) * 1.8F;
                    glassvapor$inner_ic.phase = priv_wij(i + 10L) * (float) (Math.PI * 2);
                    this.list.add(glassvapor$inner_ic);

                    while (this.list.size() > 240) {
                        this.list.remove(0);
                    }
                }
            }
        }
    }

    private static float priv_gij(float var0, float var1) {
        float f = Math.max(var0, var1);
        return 1.0F - priv_pij(MathHelper.clamp((f - 0.5F) / 0.35F, 0.0F, 1.0F));
    }

    private static float priv_oij(float var0, float var1, float var2, float var3) {
        float f = (float)Math.sqrt((double)(var0 * var0 + var1 * var1 + var2 * var2)) - var3;
        return priv_pij(MathHelper.clamp((f - 0.6F) / 0.75F, 0.0F, 1.0F));
    }

    private static float priv_pij(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private boolean priv_iij(float var1, float var2, float var3, float var4) {
        this.vector4f.set(var1, var2, var3, 1.0F);
        this.matrix4f.transform(this.vector4f);
        if (this.vector4f.w <= 0.05F) {
            return false;
        } else {
            float f = 1.0F / this.vector4f.w;
            this.floatValue = this.vector4f.x * f * 0.5F + 0.5F;
            this.floatValue2 = this.vector4f.y * f * 0.5F + 0.5F;
            this.floatValue3 = priv_fij(this.vector4f.z * f * 0.5F + 0.5F, 0.05F, var4);
            return true;
        }
    }

    private static boolean priv_vij(float var0, float var1, float var2, float var3) {
        float f = (var2 + var3) * 1.5F + 0.05F;
        return var0 >= -f && var0 <= 1.0F + f && var1 >= -f && var1 <= 1.0F + f;
    }

    private static float priv_wij(long var0) {
        long i = (var0 ^ var0 >>> 33) * -336448155523654707L;
        i ^= i >>> 33;
        return (float)(i >>> 8 & 16777215L) / 1.6777216E7F;
    }

    private int priv_eij(
        int var1,
        Vec3d var2,
        double var3,
        double var5,
        double var7,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        int var14,
        float var15,
        float var16,
        float var17,
        float var18
    ) {
        float f = (float)(var3 - var2.x);
        float f1 = (float)(var5 - var2.y);
        float f2 = (float)(var7 - var2.z);
        float f3 = var12 * priv_oij(f, f1, f2, var13);
        if (!(f3 <= 0.01F) && this.priv_iij(f, f1, f2, var18)) {
            float f4 = this.floatValue;
            float f5 = this.floatValue2;
            float f6 = this.floatValue3;
            float f7 = this.priv_uij(var9, 0.0F, 0.0F);
            float f8 = this.floatValue4;
            float f9 = this.priv_uij(0.0F, var10, 0.0F);
            float f10 = this.floatValue4;
            float f11 = this.priv_uij(0.0F, 0.0F, var11);
            float f12 = this.floatValue4;
            float f13 = f7 * f7 + f9 * f9 + f11 * f11;
            float f14 = f7 * f8 + f9 * f10 + f11 * f12;
            float f15 = f8 * f8 + f10 * f10 + f12 * f12;
            float f16 = 0.5F * (f13 + f15);
            float f17 = (float)Math.sqrt((double)(0.25F * (f13 - f15) * (f13 - f15) + f14 * f14));
            float f18 = f16 + f17;
            float f19 = Math.max(f16 - f17, 1.0E-12F);
            float f20 = (float)Math.sqrt((double)f18);
            float f21 = (float)Math.sqrt((double)f19);
            if (!(f20 < 1.0E-5F) && !(f21 < 1.0E-5F)) {
                f3 *= priv_gij(f20, f21);
                if (!(f3 <= 0.01F) && priv_vij(f4, f5, f20, f21)) {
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

                    float f24 = (float)Math.sqrt((double)(f22 * f22 + f23 * f23));
                    if (f24 < 1.0E-12F) {
                        f22 = 1.0F;
                        f23 = 0.0F;
                        f24 = 1.0F;
                    }

                    f22 /= f24;
                    f23 /= f24;
                    int i = 16 + var1 * 16;
                    this.floatValues[i] = f4;
                    this.floatValues[i + 1] = f5;
                    this.floatValues[i + 2] = f6;
                    this.floatValues[i + 3] = f3;
                    this.floatValues[i + 4] = f22 * f20;
                    this.floatValues[i + 5] = f23 * f20;
                    this.floatValues[i + 6] = -f23 * f21;
                    this.floatValues[i + 7] = f22 * f21;
                    this.floatValues[i + 8] = 0.0F;
                    this.floatValues[i + 9] = var15;
                    this.floatValues[i + 10] = var16;
                    this.floatValues[i + 11] = var17;
                    int j = ColorUtil.getClientColor1(var14);
                    int k = ColorUtil.interpolateColor(j, this.tint.get(), 0.35F);
                    this.floatValues[i + 12] = (float)(k >> 16 & 0xFF) / 255.0F;
                    this.floatValues[i + 13] = (float)(k >> 8 & 0xFF) / 255.0F;
                    this.floatValues[i + 14] = (float)(k & 0xFF) / 255.0F;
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

    private float priv_uij(float var1, float var2, float var3) {
        this.vector4f2.set(var1, var2, var3, 0.0F);
        this.matrix4f.transform(this.vector4f2);
        float f = 1.0F / (this.vector4f.w * this.vector4f.w);
        float f1 = 0.5F * (this.vector4f2.x * this.vector4f.w - this.vector4f.x * this.vector4f2.w) * f;
        this.floatValue4 = 0.5F * (this.vector4f2.y * this.vector4f.w - this.vector4f.y * this.vector4f2.w) * f;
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
