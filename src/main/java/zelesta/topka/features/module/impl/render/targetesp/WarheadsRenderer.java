package zelesta.topka.features.module.impl.render.targetesp;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.impl.render.TargetEsp;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class WarheadsRenderer {
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/visuals/targetesps/glow.png");
    private static final float FLOAT_VALUE = (float) (Math.PI * 2);
    private static final int INT_VALUE = 8;
    private static final int INT_VALUE_2 = 120;
    private static final long LONG_VALUE = 300L;
    private final Random random = new Random();
    private final List<WarheadsRenderer.Inner_sv> list = new ArrayList<>();
    private final List<WarheadsRenderer.Inner_sq> list2 = new ArrayList<>();
    private float floatValue;
    private LivingEntity livingEntity;
    private LivingEntity livingEntity2;
    private int intValue;
    private long longValue;
    private long longValue2;

    public void clear() {
        this.priv_dmi();
        this.livingEntity = null;
        this.livingEntity2 = null;
        this.intValue = 0;
    }

    public void render(
        MatrixStack var1,
        Immediate var2,
        LivingEntity var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        int var11,
        int var12,
        float var13,
        float var14
    ) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player != null && minecraftclient.world != null && var3 != null && !(var13 <= 0.001F)) {
            if (var3 != this.livingEntity) {
                this.priv_dmi();
                this.livingEntity = var3;
            }

            long i = Util.getMeasuringTimeMs();
            if (i - this.longValue > 300L) {
                this.livingEntity2 = null;
                this.intValue = 0;
            }

            float f = this.longValue2 == 0L ? 0.016F : (float)(i - this.longValue2) / 1000.0F;
            this.longValue2 = i;
            f = MathHelper.clamp(f, 0.001F, 0.05F);
            int j = Math.round(var4);
            this.priv_qmi(j);
            this.floatValue += f * var7 * (float) (Math.PI * 2);
            if (this.floatValue > (float) (Math.PI * 2)) {
                this.floatValue -= (float) (Math.PI * 2);
            }

            Vec3d vec3d = var3.getLerpedPos(var14);
            float f1 = var3.getWidth();
            float f2 = var3.getHeight();
            double d0 = vec3d.x;
            double d1 = vec3d.y + (double)f2 * 0.5;
            double d2 = vec3d.z;
            float f3 = f1 * 0.5F + var5;
            if (this.livingEntity2 == var3 && this.intValue > 0) {
                for (WarheadsRenderer.Inner_sv warheadsrenderer$inner_sv : this.list) {
                    if (warheadsrenderer$inner_sv.state == WarheadsRenderer.Mode_tc.ORBITING) {
                        warheadsrenderer$inner_sv.state = WarheadsRenderer.Mode_tc.LAUNCHED;
                        warheadsrenderer$inner_sv.launchTime = 0.0F;
                        this.intValue--;
                        if (this.intValue <= 0) {
                            break;
                        }
                    }
                }
            }

            this.priv_rmi(f, d0, d1, d2, f3, f2, var8, var9);
            this.priv_smi(f);
            Camera camera = minecraftclient.gameRenderer.getCamera();
            Vec3d vec3d1 = camera.getCameraPos();
            VertexConsumer vertexconsumer = var2.getBuffer(TargetEsp.ROMB_ESP.apply(IDENTIFIER));
            Entry entry = var1.peek();
            Matrix4f matrix4f = entry.getPositionMatrix();
            float f4 = camera.getYaw();
            float f5 = camera.getPitch();
            float f6 = (float)Math.toRadians((double)f4);
            float f7 = (float)Math.toRadians((double)f5);
            float f8 = (float)Math.cos((double)f6);
            float f9 = (float)Math.sin((double)f6);
            float f10 = -f9 * (float)Math.sin((double)f7);
            float f11 = (float)Math.cos((double)f7);
            float f12 = f8 * (float)Math.sin((double)f7);
            int k = this.list.size();

            for (int l = 0; l < k; l++) {
                WarheadsRenderer.Inner_sv warheadsrenderer$inner_sv1 = this.list.get(l);
                if (!(warheadsrenderer$inner_sv1.scale <= 0.01F)) {
                    float f13 = (float)l / (float)Math.max(1, k);
                    int i1 = ColorUtil.interpolateColor(var11, var12, f13);
                    int j1 = ColorUtil.replAlpha(i1, var13 * warheadsrenderer$inner_sv1.scale * var10);
                    this.priv_xmi(vertexconsumer, matrix4f, warheadsrenderer$inner_sv1, vec3d1, var6 * warheadsrenderer$inner_sv1.scale * 0.4F, j1);
                    float f14 = var6 * warheadsrenderer$inner_sv1.scale * 0.25F;
                    float f15 = (float)(warheadsrenderer$inner_sv1.x - vec3d1.x);
                    float f16 = (float)(warheadsrenderer$inner_sv1.y - vec3d1.y);
                    float f17 = (float)(warheadsrenderer$inner_sv1.z - vec3d1.z);
                    int k1 = ColorUtil.replAlpha(i1, var13 * warheadsrenderer$inner_sv1.scale);
                    vertexconsumer.vertex(matrix4f, f15 - f8 * f14 - f10 * f14, f16 - f11 * f14, f17 - f9 * f14 - f12 * f14)
                        .texture(0.0F, 0.0F)
                        .color(k1);
                    vertexconsumer.vertex(matrix4f, f15 - f8 * f14 + f10 * f14, f16 + f11 * f14, f17 - f9 * f14 + f12 * f14)
                        .texture(0.0F, 1.0F)
                        .color(k1);
                    vertexconsumer.vertex(matrix4f, f15 + f8 * f14 + f10 * f14, f16 + f11 * f14, f17 + f9 * f14 + f12 * f14)
                        .texture(1.0F, 1.0F)
                        .color(k1);
                    vertexconsumer.vertex(matrix4f, f15 + f8 * f14 - f10 * f14, f16 - f11 * f14, f17 + f9 * f14 - f12 * f14)
                        .texture(1.0F, 0.0F)
                        .color(k1);
                }
            }

            for (WarheadsRenderer.Inner_sq warheadsrenderer$inner_sq : this.list2) {
                float f21 = warheadsrenderer$inner_sq.life / warheadsrenderer$inner_sq.maxLife * var13;
                int l1 = ColorUtil.replAlpha(warheadsrenderer$inner_sq.color, f21);
                float f22 = warheadsrenderer$inner_sq.size;
                float f23 = f8 * f22;
                float f24 = f9 * f22;
                float f25 = f10 * f22;
                float f26 = f11 * f22;
                float f27 = f12 * f22;
                float f18 = (float)(warheadsrenderer$inner_sq.x - vec3d1.x);
                float f19 = (float)(warheadsrenderer$inner_sq.y - vec3d1.y);
                float f20 = (float)(warheadsrenderer$inner_sq.z - vec3d1.z);
                vertexconsumer.vertex(matrix4f, f18 - f23 - f25, f19 - f26, f20 - f24 - f27).texture(0.0F, 0.0F).color(l1);
                vertexconsumer.vertex(matrix4f, f18 - f23 + f25, f19 + f26, f20 - f24 + f27).texture(0.0F, 1.0F).color(l1);
                vertexconsumer.vertex(matrix4f, f18 + f23 + f25, f19 + f26, f20 + f24 + f27).texture(1.0F, 1.0F).color(l1);
                vertexconsumer.vertex(matrix4f, f18 + f23 - f25, f19 - f26, f20 + f24 - f27).texture(1.0F, 0.0F).color(l1);
            }
        }
    }

    public void requestLaunch(LivingEntity var1) {
        long i = Util.getMeasuringTimeMs();
        if (this.livingEntity2 != var1 || i - this.longValue > 300L) {
            this.intValue = 0;
        }

        this.livingEntity2 = var1;
        this.longValue = i;
        this.intValue = Math.min(this.intValue + 1, 3);
    }

    private void priv_dmi() {
        this.list.clear();
        this.list2.clear();
        this.floatValue = 0.0F;
        this.longValue2 = 0L;
    }

    private void priv_rmi(float var1, double var2, double var4, double var6, float var8, float var9, float var10, float var11) {
        int i = this.list.size();

        for (int j = 0; j < i; j++) {
            WarheadsRenderer.Inner_sv warheadsrenderer$inner_sv = this.list.get(j);
            if (warheadsrenderer$inner_sv.state == WarheadsRenderer.Mode_tc.ORBITING) {
                if (warheadsrenderer$inner_sv.scale < 1.0F) {
                    warheadsrenderer$inner_sv.scale = Math.min(1.0F, warheadsrenderer$inner_sv.scale + var1 * 2.5F);
                }

                float f = this.floatValue + (float) (Math.PI * 2) * (float)j / (float)Math.max(1, i);
                float f1 = (float)Math.sin((double)(this.floatValue * 1.5F + (float)j * 1.2F)) * var9 * 0.25F;
                warheadsrenderer$inner_sv.targetX = var2 + Math.cos((double)f) * (double)var8;
                warheadsrenderer$inner_sv.targetY = var4 + (double)f1;
                warheadsrenderer$inner_sv.targetZ = var6 + Math.sin((double)f) * (double)var8;
                if (!warheadsrenderer$inner_sv.placed) {
                    warheadsrenderer$inner_sv.x = warheadsrenderer$inner_sv.targetX;
                    warheadsrenderer$inner_sv.y = warheadsrenderer$inner_sv.targetY;
                    warheadsrenderer$inner_sv.z = warheadsrenderer$inner_sv.targetZ;
                    warheadsrenderer$inner_sv.placed = true;
                }

                warheadsrenderer$inner_sv.x = warheadsrenderer$inner_sv.x
                    + (warheadsrenderer$inner_sv.targetX - warheadsrenderer$inner_sv.x) * Math.min(1.0, (double)var1 * 10.0);
                warheadsrenderer$inner_sv.y = warheadsrenderer$inner_sv.y
                    + (warheadsrenderer$inner_sv.targetY - warheadsrenderer$inner_sv.y) * Math.min(1.0, (double)var1 * 10.0);
                warheadsrenderer$inner_sv.z = warheadsrenderer$inner_sv.z
                    + (warheadsrenderer$inner_sv.targetZ - warheadsrenderer$inner_sv.z) * Math.min(1.0, (double)var1 * 10.0);
                warheadsrenderer$inner_sv.dirX = -Math.sin((double)f);
                warheadsrenderer$inner_sv.dirY = 0.0;
                warheadsrenderer$inner_sv.dirZ = Math.cos((double)f);
            } else if (warheadsrenderer$inner_sv.state == WarheadsRenderer.Mode_tc.LAUNCHED) {
                warheadsrenderer$inner_sv.launchTime += var1;
                double d7 = var2 - warheadsrenderer$inner_sv.x;
                double d0 = var4 - warheadsrenderer$inner_sv.y;
                double d1 = var6 - warheadsrenderer$inner_sv.z;
                double d2 = Math.sqrt(d7 * d7 + d0 * d0 + d1 * d1);
                if (!(d2 < 0.35) && !(warheadsrenderer$inner_sv.launchTime > 1.2F)) {
                    double d3 = d7 / d2;
                    double d4 = d0 / d2;
                    double d5 = d1 / d2;
                    warheadsrenderer$inner_sv.dirX = d3;
                    warheadsrenderer$inner_sv.dirY = d4;
                    warheadsrenderer$inner_sv.dirZ = d5;
                    double d6 = 6.0 * (double)var10 * (double)var1;
                    warheadsrenderer$inner_sv.x += d3 * d6;
                    warheadsrenderer$inner_sv.y += d4 * d6;
                    warheadsrenderer$inner_sv.z += d5 * d6;
                } else {
                    this.priv_zmi(warheadsrenderer$inner_sv.x, warheadsrenderer$inner_sv.y, warheadsrenderer$inner_sv.z, Math.round(var11));
                    warheadsrenderer$inner_sv.state = WarheadsRenderer.Mode_tc.COOLDOWN;
                    warheadsrenderer$inner_sv.cooldown = 0.5F;
                    warheadsrenderer$inner_sv.scale = 0.0F;
                }
            } else if (warheadsrenderer$inner_sv.state == WarheadsRenderer.Mode_tc.COOLDOWN) {
                warheadsrenderer$inner_sv.cooldown -= var1;
                if (warheadsrenderer$inner_sv.cooldown <= 0.0F) {
                    warheadsrenderer$inner_sv.state = WarheadsRenderer.Mode_tc.ORBITING;
                    warheadsrenderer$inner_sv.scale = 0.0F;
                    float f2 = this.floatValue + (float) (Math.PI * 2) * (float)j / (float)Math.max(1, i);
                    warheadsrenderer$inner_sv.x = var2 + Math.cos((double)f2) * (double)var8;
                    warheadsrenderer$inner_sv.y = var4;
                    warheadsrenderer$inner_sv.z = var6 + Math.sin((double)f2) * (double)var8;
                }
            }
        }
    }

    private void priv_smi(float var1) {
        Iterator iterator = this.list2.iterator();

        while (iterator.hasNext()) {
            WarheadsRenderer.Inner_sq warheadsrenderer$inner_sq = (WarheadsRenderer.Inner_sq)iterator.next();
            warheadsrenderer$inner_sq.life -= var1;
            if (warheadsrenderer$inner_sq.life <= 0.0F) {
                iterator.remove();
            } else {
                warheadsrenderer$inner_sq.x = warheadsrenderer$inner_sq.x + warheadsrenderer$inner_sq.vx * (double)var1;
                warheadsrenderer$inner_sq.y = warheadsrenderer$inner_sq.y + warheadsrenderer$inner_sq.vy * (double)var1;
                warheadsrenderer$inner_sq.z = warheadsrenderer$inner_sq.z + warheadsrenderer$inner_sq.vz * (double)var1;
                warheadsrenderer$inner_sq.vy -= 6.0 * (double)var1;
                warheadsrenderer$inner_sq.vx = warheadsrenderer$inner_sq.vx * Math.pow(0.5, (double)var1);
                warheadsrenderer$inner_sq.vz = warheadsrenderer$inner_sq.vz * Math.pow(0.5, (double)var1);
            }
        }
    }

    private void priv_xmi(VertexConsumer var1, Matrix4f var2, WarheadsRenderer.Inner_sv var3, Vec3d var4, float var5, int var6) {
        float f = (float)(var3.x - var4.x);
        float f1 = (float)(var3.y - var4.y);
        float f2 = (float)(var3.z - var4.z);
        double d0 = Math.sqrt(var3.dirX * var3.dirX + var3.dirY * var3.dirY + var3.dirZ * var3.dirZ);
        if (!(d0 < 1.0E-5)) {
            float f3 = (float)(var3.dirX / d0);
            float f4 = (float)(var3.dirY / d0);
            float f5 = (float)(var3.dirZ / d0);
            float f6 = f - f3 * var5;
            float f7 = f1 - f4 * var5;
            float f8 = f2 - f5 * var5;
            float f9 = 0.0F;
            float f10 = 1.0F;
            float f11 = 0.0F;
            if (Math.abs(f4) > 0.9F) {
                f9 = 1.0F;
                f10 = 0.0F;
            }

            float f12 = f4 * f11 - f5 * f10;
            float f13 = f5 * f9 - f3 * f11;
            float f14 = f3 * f10 - f4 * f9;
            float f15 = (float)Math.sqrt((double)(f12 * f12 + f13 * f13 + f14 * f14));
            f12 /= f15;
            f13 /= f15;
            f14 /= f15;
            float f16 = f13 * f5 - f14 * f4;
            float f17 = f14 * f3 - f12 * f5;
            float f18 = f12 * f4 - f13 * f3;
            float f19 = var5 * 0.35F;
            float f20 = (float) (Math.PI / 4);

            for (int i = 0; i < 8; i++) {
                float f21 = (float)i * f20;
                float f22 = (float)(i + 1) * f20;
                float f23 = (float)Math.cos((double)f21) * f19;
                float f24 = (float)Math.sin((double)f21) * f19;
                float f25 = (float)Math.cos((double)f22) * f19;
                float f26 = (float)Math.sin((double)f22) * f19;
                float f27 = f6 + f12 * f23 + f16 * f24;
                float f28 = f7 + f13 * f23 + f17 * f24;
                float f29 = f8 + f14 * f23 + f18 * f24;
                float f30 = f6 + f12 * f25 + f16 * f26;
                float f31 = f7 + f13 * f25 + f17 * f26;
                float f32 = f8 + f14 * f25 + f18 * f26;
                var1.vertex(var2, f, f1, f2).texture(0.5F, 0.5F).color(var6);
                var1.vertex(var2, f27, f28, f29).texture(0.5F, 0.5F).color(var6);
                var1.vertex(var2, f30, f31, f32).texture(0.5F, 0.5F).color(var6);
                var1.vertex(var2, f, f1, f2).texture(0.5F, 0.5F).color(var6);
            }
        }
    }

    private void priv_qmi(int var1) {
        while (this.list.size() < var1) {
            WarheadsRenderer.Inner_sv warheadsrenderer$inner_sv = new WarheadsRenderer.Inner_sv(this.list.size());
            this.list.add(warheadsrenderer$inner_sv);
        }

        while (this.list.size() > var1) {
            this.list.remove(this.list.size() - 1);
        }
    }

    private void priv_zmi(double var1, double var3, double var5, int var7) {
        int i = Math.min(var7, 120 - this.list2.size());

        for (int j = 0; j < i; j++) {
            WarheadsRenderer.Inner_sq warheadsrenderer$inner_sq = new WarheadsRenderer.Inner_sq();
            warheadsrenderer$inner_sq.x = var1;
            warheadsrenderer$inner_sq.y = var3;
            warheadsrenderer$inner_sq.z = var5;
            warheadsrenderer$inner_sq.vx = (this.random.nextDouble() - 0.5) * 4.0;
            warheadsrenderer$inner_sq.vy = this.random.nextDouble() * 3.0 + 1.0;
            warheadsrenderer$inner_sq.vz = (this.random.nextDouble() - 0.5) * 4.0;
            warheadsrenderer$inner_sq.life = 0.5F + this.random.nextFloat() * 0.4F;
            warheadsrenderer$inner_sq.maxLife = warheadsrenderer$inner_sq.life;
            warheadsrenderer$inner_sq.size = 0.04F + this.random.nextFloat() * 0.04F;
            warheadsrenderer$inner_sq.color = 16777215;
            this.list2.add(warheadsrenderer$inner_sq);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_sq {
        public double x;
        public double y;
        public double z;
        public double vx;
        public double vy;
        public double vz;
        public float life;
        public float maxLife;
        public float size;
        public int color;
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_sv {
        public final int index;
        public WarheadsRenderer.Mode_tc state = WarheadsRenderer.Mode_tc.ORBITING;
        public double x;
        public double y;
        public double z;
        public double targetX;
        public double targetY;
        public double targetZ;
        public double dirX;
        public double dirY;
        public double dirZ;
        public float scale = 1.0F;
        public boolean placed;
        public float launchTime;
        public float cooldown;

        public Inner_sv(int var1) {
            this.index = var1;
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_tc {
        ORBITING,
        LAUNCHED,
        COOLDOWN;
    }
}
