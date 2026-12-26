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
    private static final Identifier GLOW = Identifier.of("client", "textures/visuals/targetesps/glow.png");
    private static final float FLOAT_VALUE = (float) (Math.PI * 2);
    private static final int INT_VALUE = 8;
    private static final int INT_VALUE_2 = 120;
    private static final long LONG_VALUE = 300L;
    private final Random random = new Random();
    private final List<WarheadsRenderer.Inner_sv> list = new ArrayList<>();
    private final List<WarheadsRenderer.Inner_sq> list2 = new ArrayList<>();
    private float floatValue;
    private LivingEntity target;
    private LivingEntity livingEntity2;
    private int intValue;
    private long lastTime;
    private long lastTime2;

    public void clear() {
        this.clearWarheads();
        this.target = null;
        this.livingEntity2 = null;
        this.intValue = 0;
    }

    public void render(
        MatrixStack matrixStack,
        Immediate consumers,
        LivingEntity target,
        float warheadCount,
        float warheadDistance,
        float warheadSize,
        float warheadSpin,
        float warheadSpeed,
        float warheadShards,
        float warheadTint,
        int from,
        int to,
        float alpha,
        float tickDelta
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.world != null && target != null && !(alpha <= 0.001F)) {
            if (target != this.target) {
                this.clearWarheads();
                this.target = target;
            }

            long now = Util.getMeasuringTimeMs();
            if (now - this.lastTime > 300L) {
                this.livingEntity2 = null;
                this.intValue = 0;
            }

            float clamped = this.lastTime2 == 0L ? 0.016F : (float)(now - this.lastTime2) / 1000.0F;
            this.lastTime2 = now;
            clamped = MathHelper.clamp(clamped, 0.001F, 0.05F);
            int warheadCount2 = Math.round(warheadCount);
            this.syncCount(warheadCount2);
            this.floatValue += clamped * warheadSpin * (float) (Math.PI * 2);
            if (this.floatValue > (float) (Math.PI * 2)) {
                this.floatValue -= (float) (Math.PI * 2);
            }

            Vec3d lerpedPos = target.getLerpedPos(tickDelta);
            float width = target.getWidth();
            float height = target.getHeight();
            double x = lerpedPos.x;
            double y = lerpedPos.y + (double)height * 0.5;
            double z = lerpedPos.z;
            float f3 = width * 0.5F + warheadDistance;
            if (this.livingEntity2 == target && this.intValue > 0) {
                for (WarheadsRenderer.Inner_sv inner : this.list) {
                    if (inner.state == WarheadsRenderer.Mode_tc.ORBITING) {
                        inner.state = WarheadsRenderer.Mode_tc.LAUNCHED;
                        inner.launchTime = 0.0F;
                        this.intValue--;
                        if (this.intValue <= 0) {
                            break;
                        }
                    }
                }
            }

            this.updateWarheads(clamped, x, y, z, f3, height, warheadSpeed, warheadShards);
            this.updateShards(clamped);
            Camera camera = client.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            VertexConsumer buffer = consumers.getBuffer(TargetEsp.ROMB_ESP.apply(GLOW));
            Entry entry = matrixStack.peek();
            Matrix4f positionMatrix = entry.getPositionMatrix();
            float yaw = camera.getYaw();
            float pitch = camera.getPitch();
            float yaw2 = (float)Math.toRadians((double)yaw);
            float pitch2 = (float)Math.toRadians((double)pitch);
            float cos = (float)Math.cos((double)yaw2);
            float sin = (float)Math.sin((double)yaw2);
            float f10 = -sin * (float)Math.sin((double)pitch2);
            float cos2 = (float)Math.cos((double)pitch2);
            float f12 = cos * (float)Math.sin((double)pitch2);
            int k = this.list.size();

            for (int l = 0; l < k; l++) {
                WarheadsRenderer.Inner_sv inner = this.list.get(l);
                if (!(inner.scale <= 0.01F)) {
                    float progress = (float)l / (float)Math.max(1, k);
                    int color = ColorUtil.interpolateColor(from, to, progress);
                    int j1 = ColorUtil.replAlpha(color, alpha * inner.scale * warheadTint);
                    this.renderWarhead(buffer, positionMatrix, inner, cameraPos, warheadSize * inner.scale * 0.4F, j1);
                    float f14 = warheadSize * inner.scale * 0.25F;
                    float deltaX = (float)(inner.x - cameraPos.x);
                    float deltaY = (float)(inner.y - cameraPos.y);
                    float deltaZ = (float)(inner.z - cameraPos.z);
                    int k1 = ColorUtil.replAlpha(color, alpha * inner.scale);
                    buffer.vertex(positionMatrix, deltaX - cos * f14 - f10 * f14, deltaY - cos2 * f14, deltaZ - sin * f14 - f12 * f14)
                        .texture(0.0F, 0.0F)
                        .color(k1);
                    buffer.vertex(positionMatrix, deltaX - cos * f14 + f10 * f14, deltaY + cos2 * f14, deltaZ - sin * f14 + f12 * f14)
                        .texture(0.0F, 1.0F)
                        .color(k1);
                    buffer.vertex(positionMatrix, deltaX + cos * f14 + f10 * f14, deltaY + cos2 * f14, deltaZ + sin * f14 + f12 * f14)
                        .texture(1.0F, 1.0F)
                        .color(k1);
                    buffer.vertex(positionMatrix, deltaX + cos * f14 - f10 * f14, deltaY - cos2 * f14, deltaZ + sin * f14 - f12 * f14)
                        .texture(1.0F, 0.0F)
                        .color(k1);
                }
            }

            for (WarheadsRenderer.Inner_sq inner : this.list2) {
                float alpha2 = inner.life / inner.maxLife * alpha;
                int l1 = ColorUtil.replAlpha(inner.color, alpha2);
                float size = inner.size;
                float f23 = cos * size;
                float f24 = sin * size;
                float f25 = f10 * size;
                float f26 = cos2 * size;
                float f27 = f12 * size;
                float deltaX = (float)(inner.x - cameraPos.x);
                float deltaY = (float)(inner.y - cameraPos.y);
                float deltaZ = (float)(inner.z - cameraPos.z);
                buffer.vertex(positionMatrix, deltaX - f23 - f25, deltaY - f26, deltaZ - f24 - f27).texture(0.0F, 0.0F).color(l1);
                buffer.vertex(positionMatrix, deltaX - f23 + f25, deltaY + f26, deltaZ - f24 + f27).texture(0.0F, 1.0F).color(l1);
                buffer.vertex(positionMatrix, deltaX + f23 + f25, deltaY + f26, deltaZ + f24 + f27).texture(1.0F, 1.0F).color(l1);
                buffer.vertex(positionMatrix, deltaX + f23 - f25, deltaY - f26, deltaZ + f24 - f27).texture(1.0F, 0.0F).color(l1);
            }
        }
    }

    public void requestLaunch(LivingEntity living) {
        long now = Util.getMeasuringTimeMs();
        if (this.livingEntity2 != living || now - this.lastTime > 300L) {
            this.intValue = 0;
        }

        this.livingEntity2 = living;
        this.lastTime = now;
        this.intValue = Math.min(this.intValue + 1, 3);
    }

    private void clearWarheads() {
        this.list.clear();
        this.list2.clear();
        this.floatValue = 0.0F;
        this.lastTime2 = 0L;
    }

    private void updateWarheads(float var1, double x, double y, double z, float var8, float height, float warheadSpeed, float warheadShards) {
        int i = this.list.size();

        for (int j = 0; j < i; j++) {
            WarheadsRenderer.Inner_sv inner = this.list.get(j);
            if (inner.state == WarheadsRenderer.Mode_tc.ORBITING) {
                if (inner.scale < 1.0F) {
                    inner.scale = Math.min(1.0F, inner.scale + var1 * 2.5F);
                }

                float f = this.floatValue + (float) (Math.PI * 2) * (float)j / (float)Math.max(1, i);
                float f1 = (float)Math.sin((double)(this.floatValue * 1.5F + (float)j * 1.2F)) * height * 0.25F;
                inner.targetX = x + Math.cos((double)f) * (double)var8;
                inner.targetY = y + (double)f1;
                inner.targetZ = z + Math.sin((double)f) * (double)var8;
                if (!inner.placed) {
                    inner.x = inner.targetX;
                    inner.y = inner.targetY;
                    inner.z = inner.targetZ;
                    inner.placed = true;
                }

                inner.x = inner.x
                    + (inner.targetX - inner.x) * Math.min(1.0, (double)var1 * 10.0);
                inner.y = inner.y
                    + (inner.targetY - inner.y) * Math.min(1.0, (double)var1 * 10.0);
                inner.z = inner.z
                    + (inner.targetZ - inner.z) * Math.min(1.0, (double)var1 * 10.0);
                inner.dirX = -Math.sin((double)f);
                inner.dirY = 0.0;
                inner.dirZ = Math.cos((double)f);
            } else if (inner.state == WarheadsRenderer.Mode_tc.LAUNCHED) {
                inner.launchTime += var1;
                double deltaX = x - inner.x;
                double deltaY = y - inner.y;
                double deltaZ = z - inner.z;
                double length = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
                if (!(length < 0.35) && !(inner.launchTime > 1.2F)) {
                    double dirX = deltaX / length;
                    double dirY = deltaY / length;
                    double dirZ = deltaZ / length;
                    inner.dirX = dirX;
                    inner.dirY = dirY;
                    inner.dirZ = dirZ;
                    double d6 = 6.0 * (double)warheadSpeed * (double)var1;
                    inner.x += dirX * d6;
                    inner.y += dirY * d6;
                    inner.z += dirZ * d6;
                } else {
                    this.spawnShards(inner.x, inner.y, inner.z, Math.round(warheadShards));
                    inner.state = WarheadsRenderer.Mode_tc.COOLDOWN;
                    inner.cooldown = 0.5F;
                    inner.scale = 0.0F;
                }
            } else if (inner.state == WarheadsRenderer.Mode_tc.COOLDOWN) {
                inner.cooldown -= var1;
                if (inner.cooldown <= 0.0F) {
                    inner.state = WarheadsRenderer.Mode_tc.ORBITING;
                    inner.scale = 0.0F;
                    float f2 = this.floatValue + (float) (Math.PI * 2) * (float)j / (float)Math.max(1, i);
                    inner.x = x + Math.cos((double)f2) * (double)var8;
                    inner.y = y;
                    inner.z = z + Math.sin((double)f2) * (double)var8;
                }
            }
        }
    }

    private void updateShards(float var1) {
        Iterator iterator = this.list2.iterator();

        while (iterator.hasNext()) {
            WarheadsRenderer.Inner_sq inner = (WarheadsRenderer.Inner_sq)iterator.next();
            inner.life -= var1;
            if (inner.life <= 0.0F) {
                iterator.remove();
            } else {
                inner.x = inner.x + inner.vx * (double)var1;
                inner.y = inner.y + inner.vy * (double)var1;
                inner.z = inner.z + inner.vz * (double)var1;
                inner.vy -= 6.0 * (double)var1;
                inner.vx = inner.vx * Math.pow(0.5, (double)var1);
                inner.vz = inner.vz * Math.pow(0.5, (double)var1);
            }
        }
    }

    private void renderWarhead(VertexConsumer buffer, Matrix4f positionMatrix, WarheadsRenderer.Inner_sv inner, Vec3d cameraPos, float var5, int var6) {
        float deltaX = (float)(inner.x - cameraPos.x);
        float deltaY = (float)(inner.y - cameraPos.y);
        float deltaZ = (float)(inner.z - cameraPos.z);
        double length = Math.sqrt(inner.dirX * inner.dirX + inner.dirY * inner.dirY + inner.dirZ * inner.dirZ);
        if (!(length < 1.0E-5)) {
            float f3 = (float)(inner.dirX / length);
            float f4 = (float)(inner.dirY / length);
            float f5 = (float)(inner.dirZ / length);
            float f6 = deltaX - f3 * var5;
            float f7 = deltaY - f4 * var5;
            float f8 = deltaZ - f5 * var5;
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
            float length2 = (float)Math.sqrt((double)(f12 * f12 + f13 * f13 + f14 * f14));
            f12 /= length2;
            f13 /= length2;
            f14 /= length2;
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
                buffer.vertex(positionMatrix, deltaX, deltaY, deltaZ).texture(0.5F, 0.5F).color(var6);
                buffer.vertex(positionMatrix, f27, f28, f29).texture(0.5F, 0.5F).color(var6);
                buffer.vertex(positionMatrix, f30, f31, f32).texture(0.5F, 0.5F).color(var6);
                buffer.vertex(positionMatrix, deltaX, deltaY, deltaZ).texture(0.5F, 0.5F).color(var6);
            }
        }
    }

    private void syncCount(int warheadCount) {
        while (this.list.size() < warheadCount) {
            WarheadsRenderer.Inner_sv inner = new WarheadsRenderer.Inner_sv(this.list.size());
            this.list.add(inner);
        }

        while (this.list.size() > warheadCount) {
            this.list.remove(this.list.size() - 1);
        }
    }

    private void spawnShards(double x, double y, double z, int warheadShards) {
        int i = Math.min(warheadShards, 120 - this.list2.size());

        for (int j = 0; j < i; j++) {
            WarheadsRenderer.Inner_sq inner = new WarheadsRenderer.Inner_sq();
            inner.x = x;
            inner.y = y;
            inner.z = z;
            inner.vx = (this.random.nextDouble() - 0.5) * 4.0;
            inner.vy = this.random.nextDouble() * 3.0 + 1.0;
            inner.vz = (this.random.nextDouble() - 0.5) * 4.0;
            inner.life = 0.5F + this.random.nextFloat() * 0.4F;
            inner.maxLife = inner.life;
            inner.size = 0.04F + this.random.nextFloat() * 0.04F;
            inner.color = 16777215;
            this.list2.add(inner);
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

        public Inner_sv(int index) {
            this.index = index;
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_tc {
        ORBITING,
        LAUNCHED,
        COOLDOWN;
    }
}
