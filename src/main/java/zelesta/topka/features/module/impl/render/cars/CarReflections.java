package zelesta.topka.features.module.impl.render.cars;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.OptionalDouble;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.world.LightType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.block.MapColor;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.texture.NativeImage.Format;
import net.minecraft.util.math.BlockPos.Mutable;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class CarReflections {
    private static final int INT_VALUE = 32;
    private static final int INT_VALUE_2 = 6;
    private static final int INT_VALUE_3 = 6144;
    private static final int[] INT_VALUES = priv_sla();
    private static final float[][] FLOAT_VALUES = priv_xla();
    private static final float FLOAT_VALUE = 42.0F;
    private final int[][] intValues = new int[6][1024];
    private final CarReflections.Inner_oe innerOe = new CarReflections.Inner_oe();
    private GpuTexture gpuTexture;
    private GpuTextureView view;
    private GpuSampler sampler;
    private ByteBuffer byteBuffer;
    private int intValue;
    private int intValue2;
    private long longValue;
    private boolean flag;
    private ClientWorld clientWorld;
    private double doubleValue = Double.NaN;
    private double doubleValue2;

    private void priv_qla() {
        if (this.gpuTexture == null) {
            GpuDevice gpudevice = RenderSystem.getDevice();
            this.gpuTexture = gpudevice.createTexture(() -> "Realistic Cars reflections", 21, TextureFormat.RGBA8, 32, 32, 6, 6);
            this.view = gpudevice.createTextureView(this.gpuTexture);
            this.sampler = gpudevice.createSampler(
                AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, 1, OptionalDouble.empty()
            );
            this.byteBuffer = MemoryUtil.memAlloc(4096);

            for (int[] aint : this.intValues) {
                Arrays.fill(aint, -8355712);
            }
        }
    }

    private void priv_rla() {
        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();

        for (int i = 0; i < 6; i++) {
            int[] aint = this.intValues[i];
            int j = 32;

            for (int k = 0; k < 6; k++) {
                ByteBuffer bytebuffer = this.byteBuffer.clear();

                for (int l = 0; l < j * j; l++) {
                    int i1 = aint[l];
                    bytebuffer.put((byte)(i1 >> 16)).put((byte)(i1 >> 8)).put((byte)i1).put((byte)(i1 >>> 24));
                }

                bytebuffer.flip();
                commandencoder.writeToTexture(this.gpuTexture, bytebuffer, Format.RGBA, k, i, 0, 0, j, j);
                if (k + 1 < 6) {
                    int l2 = j >> 1;
                    int[] aint1 = new int[l2 * l2];

                    for (int j1 = 0; j1 < l2; j1++) {
                        for (int k1 = 0; k1 < l2; k1++) {
                            int l1 = aint[j1 * 2 * j + k1 * 2];
                            int i2 = aint[j1 * 2 * j + k1 * 2 + 1];
                            int j2 = aint[(j1 * 2 + 1) * j + k1 * 2];
                            int k2 = aint[(j1 * 2 + 1) * j + k1 * 2 + 1];
                            aint1[j1 * l2 + k1] = priv_zla(l1, i2, j2, k2, 24) << 24
                                | priv_zla(l1, i2, j2, k2, 16) << 16
                                | priv_zla(l1, i2, j2, k2, 8) << 8
                                | priv_zla(l1, i2, j2, k2, 0);
                        }
                    }

                    aint = aint1;
                    j = l2;
                }
            }
        }
    }

    private static int[] priv_sla() {
        int[] aint = new int[6144];
        int i = 0;

        while (i < 6144) {
            aint[i] = i++;
        }

        Random random = new Random(2636928640L);

        for (int j = 6143; j > 0; j--) {
            int k = random.nextInt(j + 1);
            int l = aint[j];
            aint[j] = aint[k];
            aint[k] = l;
        }

        return aint;
    }

    private static float[][] priv_xla() {
        float[][] afloat = new float[6144][];

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 32; j++) {
                for (int k = 0; k < 32; k++) {
                    float f = ((float)k + 0.5F) / 32.0F * 2.0F - 1.0F;
                    float f1 = ((float)j + 0.5F) / 32.0F * 2.0F - 1.0F;

                    float[] afloat1 = switch (i) {
                        case 0 -> new float[]{1.0F, -f1, -f};
                        case 1 -> new float[]{-1.0F, -f1, f};
                        case 2 -> new float[]{f, 1.0F, f1};
                        case 3 -> new float[]{f, -1.0F, -f1};
                        case 4 -> new float[]{f, -f1, 1.0F};
                        default -> new float[]{-f, -f1, -1.0F};
                    };
                    float f2 = MathHelper.sqrt(afloat1[0] * afloat1[0] + afloat1[1] * afloat1[1] + afloat1[2] * afloat1[2]);
                    afloat[i * 32 * 32 + j * 32 + k] = new float[]{afloat1[0] / f2, afloat1[1] / f2, afloat1[2] / f2};
                }
            }
        }

        return afloat;
    }

    private static int priv_zla(int var0, int var1, int var2, int var3, int var4) {
        return (var0 >>> var4 & 0xFF) + (var1 >>> var4 & 0xFF) + (var2 >>> var4 & 0xFF) + (var3 >>> var4 & 0xFF) + 2 >> 2;
    }

    public void studio() {
        this.priv_qla();

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 1024; j++) {
                float[] afloat = FLOAT_VALUES[i * 32 * 32 + j];
                float f = afloat[1];
                float f1 = MathHelper.clamp(-f * 3.0F, 0.0F, 1.0F);
                int k = MathHelper.floor(MathHelper.lerp(f1, 54.0F, 10.0F) + MathHelper.clamp(f, 0.0F, 1.0F) * 40.0F);
                int l = k + 6;
                int i1 = k + 18;
                this.intValues[i][j] = 0xFF000000 | l << 16 | k << 8 | i1;
            }
        }

        this.clientWorld = null;
        this.priv_rla();
    }

    public void update(ClientWorld var1, Vec3d var2, float var3, boolean var4) {
        this.priv_qla();
        if (var1 != this.clientWorld) {
            this.clientWorld = var1;

            for (int[] aint : this.intValues) {
                Arrays.fill(aint, -8355712);
            }

            this.intValue2 = 0;
            this.intValue = 0;
        }

        boolean flagx = Double.isNaN(this.doubleValue) || Math.abs(var2.x - this.doubleValue) + Math.abs(var2.z - this.doubleValue2) > 0.4;
        if (flagx) {
            this.doubleValue = var2.x;
            this.doubleValue2 = var2.z;
        }

        int k = this.intValue2 < 6144 ? 1400 : (flagx ? 340 : 60) / (var4 ? 4 : 1);
        double d2 = var2.x;
        double d0 = var2.y + 1.05;
        double d1 = var2.z;

        for (int i = 0; i < k; i++) {
            int j = INT_VALUES[this.intValue];
            this.intValue = (this.intValue + 1) % 6144;
            float[] afloat = FLOAT_VALUES[j];
            this.intValues[j / 1024][j % 1024] = this.innerOe.trace(var1, d2, d0, d1, (double)afloat[0], (double)afloat[1], (double)afloat[2], var3, 42.0, 72);
            this.intValue2++;
        }

        this.flag = true;
        long l = System.nanoTime();
        if (this.flag && l - this.longValue > 120000000L) {
            this.longValue = l;
            this.priv_rla();
            this.flag = false;
        }
    }

    public void close() {
        if (this.view != null) {
            this.view.close();
        }

        if (this.gpuTexture != null) {
            this.gpuTexture.close();
        }

        if (this.sampler != null) {
            this.sampler.close();
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
        }

        this.view = null;
        this.gpuTexture = null;
        this.sampler = null;
        this.byteBuffer = null;
        this.clientWorld = null;
        this.intValue2 = 0;
        this.intValue = 0;
        this.doubleValue = Double.NaN;
    }

    public GpuTextureView view() {
        return this.view;
    }

    public GpuSampler sampler() {
        return this.sampler;
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_oe {
        private final Mutable mutable = new Mutable();
        private final Mutable mutable2 = new Mutable();
        private double distance;

        public int trace(ClientWorld var1, double var2, double var4, double var6, double var8, double var10, double var12, float var14, double var15, int var17) {
            int i = MathHelper.floor(var2);
            int j = MathHelper.floor(var4);
            int k = MathHelper.floor(var6);
            int l = var8 > 0.0 ? 1 : -1;
            int i1 = var10 > 0.0 ? 1 : -1;
            int j1 = var12 > 0.0 ? 1 : -1;
            double d0 = var8 == 0.0 ? 1.0E30 : Math.abs(1.0 / var8);
            double d1 = var10 == 0.0 ? 1.0E30 : Math.abs(1.0 / var10);
            double d2 = var12 == 0.0 ? 1.0E30 : Math.abs(1.0 / var12);
            double d3 = var8 == 0.0 ? 1.0E30 : (var8 > 0.0 ? (double)(i + 1) - var2 : var2 - (double)i) * d0;
            double d4 = var10 == 0.0 ? 1.0E30 : (var10 > 0.0 ? (double)(j + 1) - var4 : var4 - (double)j) * d1;
            double d5 = var12 == 0.0 ? 1.0E30 : (var12 > 0.0 ? (double)(k + 1) - var6 : var6 - (double)k) * d2;
            byte b0 = 1;
            double d6 = 0.0;
            int k1 = var1.getBottomY();
            int l1 = var1.getTopYInclusive();
            this.mutable2.set(i, j, k);
            this.distance = 1.0E30;
            int i2 = 0;

            while (i2 < var17) {
                if (d3 < d4 && d3 < d5) {
                    i += l;
                    d6 = d3;
                    d3 += d0;
                    b0 = 0;
                } else if (d4 < d5) {
                    j += i1;
                    d6 = d4;
                    d4 += d1;
                    b0 = 1;
                } else {
                    k += j1;
                    d6 = d5;
                    d5 += d2;
                    b0 = 2;
                }

                if (!(d6 > var15) && j >= k1 && j < l1) {
                    this.mutable.set(i, j, k);
                    if (var1.isChunkLoaded(this.mutable)) {
                        BlockState blockstate = var1.getBlockState(this.mutable);
                        if (blockstate.isAir() || !blockstate.blocksMovement() && blockstate.getFluidState().isEmpty()) {
                            this.mutable2.set(i, j, k);
                            i2++;
                            continue;
                        }

                        this.distance = d6;
                        return this.priv_vkz(var1, blockstate, b0, i1, d6, var14, var15);
                    }
                }
                break;
            }

            return -16777216;
        }

        public double distance() {
            return this.distance;
        }

        private int priv_vkz(ClientWorld var1, BlockState var2, int var3, int var4, double var5, float var7, double var8) {
            MapColor mapcolor = var2.getMapColor(var1, this.mutable);
            int i = mapcolor == MapColor.CLEAR ? 8026746 : mapcolor.color;
            if (!var2.getFluidState().isEmpty()) {
                i = 3824262;
            }

            float f = var3 == 1 ? (var4 < 0 ? 1.0F : 0.55F) : (var3 == 0 ? 0.78F : 0.68F);
            float f1 = (float)var1.getLightLevel(LightType.SKY, this.mutable2) / 15.0F;
            float f2 = (float)var1.getLightLevel(LightType.BLOCK, this.mutable2) / 15.0F;
            float f3 = (float)var2.getLuminance() / 15.0F;
            float f4 = Math.max(Math.max(f1 * (0.06F + 0.94F * var7), f2 * 0.92F), f3) + 0.03F;
            f4 = MathHelper.clamp(f4 * f, 0.0F, 1.0F);
            int j = Math.round((float)(i >> 16 & 0xFF) * f4);
            int k = Math.round((float)(i >> 8 & 0xFF) * f4);
            int l = Math.round((float)(i & 0xFF) * f4);
            float f5 = MathHelper.clamp((float)((var5 - var8 * 0.62) / (var8 * 0.38)), 0.0F, 1.0F);
            int i1 = Math.round(f5 * 255.0F);
            return i1 << 24 | j << 16 | k << 8 | l;
        }
    }
}
