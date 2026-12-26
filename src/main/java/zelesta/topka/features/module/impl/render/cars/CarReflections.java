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
    private static final int[] NOISE = createNoise();
    private static final float[][] FACE_DIRECTIONS = createFaceDirections();
    private static final float FLOAT_VALUE = 42.0F;
    private final int[][] intValues = new int[6][1024];
    private final CarReflections.Inner_oe innerOe = new CarReflections.Inner_oe();
    private GpuTexture texture;
    private GpuTextureView view;
    private GpuSampler sampler;
    private ByteBuffer byteBuffer;
    private int intValue;
    private int intValue2;
    private long lastTime;
    private boolean flag;
    private ClientWorld world;
    private double doubleValue = Double.NaN;
    private double doubleValue2;

    private void ensureTexture() {
        if (this.texture == null) {
            GpuDevice device = RenderSystem.getDevice();
            this.texture = device.createTexture(() -> "Realistic Cars reflections", 21, TextureFormat.RGBA8, 32, 32, 6, 6);
            this.view = device.createTextureView(this.texture);
            this.sampler = device.createSampler(
                AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, 1, OptionalDouble.empty()
            );
            this.byteBuffer = MemoryUtil.memAlloc(4096);

            for (int[] aint : this.intValues) {
                Arrays.fill(aint, -8355712);
            }
        }
    }

    private void uploadFaces() {
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

        for (int i = 0; i < 6; i++) {
            int[] aint = this.intValues[i];
            int j = 32;

            for (int k = 0; k < 6; k++) {
                ByteBuffer buffer = this.byteBuffer.clear();

                for (int l = 0; l < j * j; l++) {
                    int i1 = aint[l];
                    buffer.put((byte)(i1 >> 16)).put((byte)(i1 >> 8)).put((byte)i1).put((byte)(i1 >>> 24));
                }

                buffer.flip();
                commandEncoder.writeToTexture(this.texture, buffer, Format.RGBA, k, i, 0, 0, j, j);
                if (k + 1 < 6) {
                    int l2 = j >> 1;
                    int[] aint1 = new int[l2 * l2];

                    for (int j1 = 0; j1 < l2; j1++) {
                        for (int k1 = 0; k1 < l2; k1++) {
                            int l1 = aint[j1 * 2 * j + k1 * 2];
                            int i2 = aint[j1 * 2 * j + k1 * 2 + 1];
                            int j2 = aint[(j1 * 2 + 1) * j + k1 * 2];
                            int k2 = aint[(j1 * 2 + 1) * j + k1 * 2 + 1];
                            aint1[j1 * l2 + k1] = averageChannel(l1, i2, j2, k2, 24) << 24
                                | averageChannel(l1, i2, j2, k2, 16) << 16
                                | averageChannel(l1, i2, j2, k2, 8) << 8
                                | averageChannel(l1, i2, j2, k2, 0);
                        }
                    }

                    aint = aint1;
                    j = l2;
                }
            }
        }
    }

    private static int[] createNoise() {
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

    private static float[][] createFaceDirections() {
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
                    float length = MathHelper.sqrt(afloat1[0] * afloat1[0] + afloat1[1] * afloat1[1] + afloat1[2] * afloat1[2]);
                    afloat[i * 32 * 32 + j * 32 + k] = new float[]{afloat1[0] / length, afloat1[1] / length, afloat1[2] / length};
                }
            }
        }

        return afloat;
    }

    private static int averageChannel(int var0, int var1, int var2, int var3, int var4) {
        return (var0 >>> var4 & 0xFF) + (var1 >>> var4 & 0xFF) + (var2 >>> var4 & 0xFF) + (var3 >>> var4 & 0xFF) + 2 >> 2;
    }

    public void studio() {
        this.ensureTexture();

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 1024; j++) {
                float[] faceDirection = FACE_DIRECTIONS[i * 32 * 32 + j];
                float f = faceDirection[1];
                float clamped = MathHelper.clamp(-f * 3.0F, 0.0F, 1.0F);
                int k = MathHelper.floor(MathHelper.lerp(clamped, 54.0F, 10.0F) + MathHelper.clamp(f, 0.0F, 1.0F) * 40.0F);
                int l = k + 6;
                int i1 = k + 18;
                this.intValues[i][j] = 0xFF000000 | l << 16 | k << 8 | i1;
            }
        }

        this.world = null;
        this.uploadFaces();
    }

    public void update(ClientWorld world, Vec3d vec, float var3, boolean cockpitActive) {
        this.ensureTexture();
        if (world != this.world) {
            this.world = world;

            for (int[] aint : this.intValues) {
                Arrays.fill(aint, -8355712);
            }

            this.intValue2 = 0;
            this.intValue = 0;
        }

        boolean flagx = Double.isNaN(this.doubleValue) || Math.abs(vec.x - this.doubleValue) + Math.abs(vec.z - this.doubleValue2) > 0.4;
        if (flagx) {
            this.doubleValue = vec.x;
            this.doubleValue2 = vec.z;
        }

        int k = this.intValue2 < 6144 ? 1400 : (flagx ? 340 : 60) / (cockpitActive ? 4 : 1);
        double x = vec.x;
        double d0 = vec.y + 1.05;
        double z = vec.z;

        for (int i = 0; i < k; i++) {
            int j = NOISE[this.intValue];
            this.intValue = (this.intValue + 1) % 6144;
            float[] faceDirection = FACE_DIRECTIONS[j];
            this.intValues[j / 1024][j % 1024] = this.innerOe.trace(world, x, d0, z, (double)faceDirection[0], (double)faceDirection[1], (double)faceDirection[2], var3, 42.0, 72);
            this.intValue2++;
        }

        this.flag = true;
        long now = System.nanoTime();
        if (this.flag && now - this.lastTime > 120000000L) {
            this.lastTime = now;
            this.uploadFaces();
            this.flag = false;
        }
    }

    public void close() {
        if (this.view != null) {
            this.view.close();
        }

        if (this.texture != null) {
            this.texture.close();
        }

        if (this.sampler != null) {
            this.sampler.close();
        }

        if (this.byteBuffer != null) {
            MemoryUtil.memFree(this.byteBuffer);
        }

        this.view = null;
        this.texture = null;
        this.sampler = null;
        this.byteBuffer = null;
        this.world = null;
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

        public int trace(ClientWorld world, double x, double var4, double z, double var8, double var10, double var12, float var14, double var15, int var17) {
            int x2 = MathHelper.floor(x);
            int j = MathHelper.floor(var4);
            int z2 = MathHelper.floor(z);
            int l = var8 > 0.0 ? 1 : -1;
            int i1 = var10 > 0.0 ? 1 : -1;
            int j1 = var12 > 0.0 ? 1 : -1;
            double d0 = var8 == 0.0 ? 1.0E30 : Math.abs(1.0 / var8);
            double d1 = var10 == 0.0 ? 1.0E30 : Math.abs(1.0 / var10);
            double d2 = var12 == 0.0 ? 1.0E30 : Math.abs(1.0 / var12);
            double distance = var8 == 0.0 ? 1.0E30 : (var8 > 0.0 ? (double)(x2 + 1) - x : x - (double)x2) * d0;
            double distance2 = var10 == 0.0 ? 1.0E30 : (var10 > 0.0 ? (double)(j + 1) - var4 : var4 - (double)j) * d1;
            double distance3 = var12 == 0.0 ? 1.0E30 : (var12 > 0.0 ? (double)(z2 + 1) - z : z - (double)z2) * d2;
            byte b0 = 1;
            double distance4 = 0.0;
            int bottomY = world.getBottomY();
            int topYInclusive = world.getTopYInclusive();
            this.mutable2.set(x2, j, z2);
            this.distance = 1.0E30;
            int i2 = 0;

            while (i2 < var17) {
                if (distance < distance2 && distance < distance3) {
                    x2 += l;
                    distance4 = distance;
                    distance += d0;
                    b0 = 0;
                } else if (distance2 < distance3) {
                    j += i1;
                    distance4 = distance2;
                    distance2 += d1;
                    b0 = 1;
                } else {
                    z2 += j1;
                    distance4 = distance3;
                    distance3 += d2;
                    b0 = 2;
                }

                if (!(distance4 > var15) && j >= bottomY && j < topYInclusive) {
                    this.mutable.set(x2, j, z2);
                    if (world.isChunkLoaded(this.mutable)) {
                        BlockState blockState = world.getBlockState(this.mutable);
                        if (blockState.isAir() || !blockState.blocksMovement() && blockState.getFluidState().isEmpty()) {
                            this.mutable2.set(x2, j, z2);
                            i2++;
                            continue;
                        }

                        this.distance = distance4;
                        return this.sampleColor(world, blockState, b0, i1, distance4, var14, var15);
                    }
                }
                break;
            }

            return -16777216;
        }

        public double distance() {
            return this.distance;
        }

        private int sampleColor(ClientWorld world, BlockState blockState, int var3, int var4, double distance, float var7, double var8) {
            MapColor mapColor = blockState.getMapColor(world, this.mutable);
            int color = mapColor == MapColor.CLEAR ? 8026746 : mapColor.color;
            if (!blockState.getFluidState().isEmpty()) {
                color = 3824262;
            }

            float f = var3 == 1 ? (var4 < 0 ? 1.0F : 0.55F) : (var3 == 0 ? 0.78F : 0.68F);
            float f1 = (float)world.getLightLevel(LightType.SKY, this.mutable2) / 15.0F;
            float f2 = (float)world.getLightLevel(LightType.BLOCK, this.mutable2) / 15.0F;
            float f3 = (float)blockState.getLuminance() / 15.0F;
            float clamped = Math.max(Math.max(f1 * (0.06F + 0.94F * var7), f2 * 0.92F), f3) + 0.03F;
            clamped = MathHelper.clamp(clamped * f, 0.0F, 1.0F);
            int j = Math.round((float)(color >> 16 & 0xFF) * clamped);
            int k = Math.round((float)(color >> 8 & 0xFF) * clamped);
            int l = Math.round((float)(color & 0xFF) * clamped);
            float clamped2 = MathHelper.clamp((float)((distance - var8 * 0.62) / (var8 * 0.38)), 0.0F, 1.0F);
            int i1 = Math.round(clamped2 * 255.0F);
            return i1 << 24 | j << 16 | k << 8 | l;
        }
    }
}
