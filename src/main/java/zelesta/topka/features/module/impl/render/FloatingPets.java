package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Floating Pets",
    desc = "Floating 3D pet",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class FloatingPets extends Module {
    private static final Identifier SPARKLE_2 = Identifier.of("client", "textures/particles/sparkle.png");
    private static final RenderPipeline RENDER_PIPELINE_14 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/floating_pets"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_11 = RenderLayer.of(
        "floating_pets", RenderSetup.builder(RENDER_PIPELINE_14).expectedBufferSize(262144).build()
    );
    public final ModeSetting pet = new ModeSetting(this, "Pet", "Dragon", "Jellyfish", "Rune Orb", "Ghost", "Bee");
    public final ModeSetting position = new ModeSetting(this, "Position", "Shoulder", "Orbit", "Behind");
    public final NumberSetting size = new NumberSetting(this, "Size", 1.15F, 0.5F, 2.4F, 0.05F);
    public final ModeSetting colorMode = new ModeSetting(this, "Color mode", "Theme", "Natural", "Custom");
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -8691201).setVisible(() -> this.colorMode.is("Custom"));
    public final BooleanSetting sparkleTrail = new BooleanSetting(this, "Sparkle trail", true);
    public final BooleanSetting inFirstPerson = new BooleanSetting(this, "In first person", true);
    private final BufferAllocator bufferAllocator19 = new BufferAllocator(524288);
    private final List<FloatingPets.Inner_kj> list20 = new ArrayList<>();
    private final Random random7 = new Random();
    private final Quaternionf quaternionf2 = new Quaternionf();
    private final Vector3f vector3f3 = new Vector3f();
    private Vec3d vec3d5;
    private float bodyYaw;
    private long lastTime33 = System.nanoTime();
    private long lastTime34;

    private void resetState() {
        this.vec3d5 = null;
        this.list20.clear();
        this.lastTime33 = System.nanoTime();
    }

    private int primaryColor() {
        if (this.colorMode.is("Theme")) {
            return ColorUtil.getClientColor1(1);
        } else if (this.colorMode.is("Custom")) {
            return this.customColor.getValue();
        } else {
            String pet = this.pet.getValue();

            return switch (pet) {
                case "Jellyfish" -> -11870498;
                case "Rune Orb" -> -8691201;
                case "Ghost" -> -1313537;
                case "Bee" -> -13784;
                default -> -13950147;
            };
        }
    }

    private int secondaryColor() {
        if (this.colorMode.is("Theme")) {
            return ColorUtil.overCol(ColorUtil.getClientColor1(1), -1, 0.4F);
        } else if (this.colorMode.is("Custom")) {
            return ColorUtil.overCol(this.customColor.getValue(), -1, 0.4F);
        } else {
            String pet = this.pet.getValue();

            return switch (pet) {
                case "Jellyfish" -> -4653057;
                case "Rune Orb" -> -3099649;
                case "Ghost" -> -5313537;
                case "Bee" -> -3418;
                default -> -5745161;
            };
        }
    }

    private void renderRuneOrb(FloatingPets.Inner_mj inner, double var2, int color, int from) {
        double d0 = 1.0 + Math.pow(Math.max(0.0, Math.sin(var2 * 2.8)), 4.0) * 0.14;
        inner.sphere(0.0, 0.0, 0.0, 0.11 * d0, 0.11 * d0, 0.11 * d0, 6, 12, ColorUtil.overCol(from, -1, 0.35F));
        inner.sphere(0.0, 0.0, 0.0, 0.145, 0.145, 0.145, 6, 12, ColorUtil.replAlpha(color, 120));
        inner.eyes(0.048, 0.025, 0.135, 0.016, from);

        for (int i = 0; i < 2; i++) {
            double d1 = var2 * (0.9 + (double)i * 0.5) + (double)i * 1.5;
            double d2 = 0.55 + (double)i * 1.05 + Math.sin(var2 * 0.7 + (double)i) * 0.25;
            inner.ring(0.22 + (double)i * 0.04, 0.012, d1, d2, i == 0 ? from : ColorUtil.replAlpha(color, 220));
        }
    }

    private void renderJellyfish(FloatingPets.Inner_mj inner, double var2, int from, int from2) {
        double d0 = Math.pow(Math.max(0.0, Math.sin(var2 * 2.6)), 2.5);
        double d1 = 0.19 + d0 * 0.03;
        double d2 = 0.14 - d0 * 0.025;
        inner.sphere(0.0, 0.0, 0.0, d1 * 0.48, d2 * 0.55, d1 * 0.48, 6, 10, from2);
        inner.sphere(0.0, 0.01, 0.0, d1, d2, d1, 7, 14, ColorUtil.replAlpha(ColorUtil.overCol(from, -1, 0.25F), 140));
        inner.eyes(0.065, 0.015, d1 * 0.9, 0.018, from2);

        for (int i = 0; i < 8; i++) {
            double d3 = var2 * 0.35 + (double)i * Math.PI / 4.0;
            double x = Math.cos(d3) * d1 * 0.7;
            double y = -d2 * 0.45;
            double d6 = Math.sin(d3) * d1 * 0.7;

            for (int j = 1; j <= 6; j++) {
                double d7 = (double)j / 6.0;
                double x2 = Math.cos(d3) * d1 * (0.7 - d7 * 0.25) + Math.sin(var2 * 2.4 - d7 * 4.0 + (double)i) * 0.06 * d7;
                double y2 = -d2 * 0.45 - d7 * 0.34;
                double d10 = Math.sin(d3) * d1 * (0.7 - d7 * 0.25) + Math.cos(var2 * 2.1 - d7 * 3.5 + (double)i) * 0.05 * d7;
                inner.tube(
                    x, y, d6, x2, y2, d10, 0.012 * (1.0 - d7 * 0.6), 0.01 * (1.0 - d7 * 0.6), ColorUtil.replAlpha(from2, (int)(220.0 * (1.0 - d7 * 0.55)))
                );
                x = x2;
                y = y2;
                d6 = d10;
            }
        }
    }

    private void renderGhost(FloatingPets.Inner_mj inner, double var2, int from, int from2) {
        int from3 = ColorUtil.replAlpha(ColorUtil.overCol(from, -1, 0.3F), 220);
        inner.sphere(0.0, 0.04, 0.0, 0.14, 0.13, 0.14, 7, 12, from3);

        for (int j = 0; j < 8; j++) {
            double d0 = (double)j * Math.PI / 4.0;
            double d1 = Math.sin(var2 * 4.5 + (double)j * 1.4) * 0.03;
            inner.tube(Math.cos(d0) * 0.11, 0.01, Math.sin(d0) * 0.11, Math.cos(d0) * 0.145, -0.15 + d1, Math.sin(d0) * 0.145, 0.048, 0.022, from3);
        }

        inner.eyes(0.048, 0.05, 0.135, 0.019, from2);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            double d2 = Math.sin(var2 * 3.0 + (double)b0) * 0.25;
            inner.tube((double)b0 * 0.13, -0.01, 0.01, (double)b0 * 0.19, -0.06 + d2 * 0.07, 0.04, 0.028, 0.022, from3);
        }
    }

    private void renderBee(FloatingPets.Inner_mj inner, double var2, int from, int from2) {
        inner.box(0.0, 0.0, 0.0, 0.105, 0.09, 0.145, from);
        inner.box(0.0, 0.0, -0.075, 0.107, 0.092, 0.024, -13950440);
        inner.box(0.0, 0.0, 0.0, 0.107, 0.092, 0.024, -13950440);
        inner.box(0.0, 0.0, 0.075, 0.107, 0.092, 0.024, -13950440);
        inner.eyes(0.045, 0.025, 0.148, 0.017, from2);
        double d0 = Math.sin(var2 * 34.0) * 0.06;
        int from3 = ColorUtil.replAlpha(-1378305, 165);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            inner.tri((double)b0 * 0.03, 0.092, 0.02, (double)b0 * 0.21, 0.13 + d0, -0.04, (double)b0 * 0.11, 0.12 + d0, 0.08, from3);
            inner.tube((double)b0 * 0.035, 0.08, 0.12, (double)b0 * 0.06, 0.14, 0.16, 0.005, 0.003, -13950440);
        }
    }

    private void renderDragon(FloatingPets.Inner_mj inner, double var2, int from, int to) {
        int to2 = ColorUtil.overCol(from, -9882, 0.4F);
        int from2 = ColorUtil.overCol(from, -727878, 0.55F);
        double d0 = Math.sin(var2 * 6.5) * 0.55;
        inner.box(0.0, -d0 * 0.02, 0.0, 0.09, 0.085, 0.13, from);
        inner.box(0.0, -0.01, -0.1, 0.07, 0.065, 0.08, from);
        inner.tube(0.0, 0.04, 0.1, 0.0, 0.15, 0.17, 0.05, 0.043, from);
        inner.box(0.0, 0.16, 0.2, 0.075, 0.068, 0.08, from);
        inner.box(0.0, 0.135, 0.27, 0.052, 0.032, 0.08, ColorUtil.overCol(from, to2, 0.25F));
        inner.eyes(0.042, 0.175, 0.282, 0.016, to);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            inner.tube((double)b0 * 0.035, 0.21, 0.18, (double)b0 * 0.068, 0.25, 0.09, 0.016, 0.003, from2);
            double d1 = 0.35 + d0;
            double x = (double)b0 * 0.26 * Math.cos(d1);
            double y = 0.06 + 0.18 * Math.sin(d1);
            inner.tri(
                (double)b0 * 0.06, 0.06, 0.04, x, y, -0.02, (double)b0 * 0.07, 0.0, -0.09, ColorUtil.replAlpha(ColorUtil.overCol(from, to, 0.38F), 205)
            );
            inner.tri((double)b0 * 0.06, 0.06, 0.04, x * 0.65, y + 0.04, 0.06, x, y, -0.02, ColorUtil.replAlpha(ColorUtil.overCol(from, to, 0.2F), 215));
            inner.tube((double)b0 * 0.06, 0.06, 0.04, x, y, -0.02, 0.015, 0.007, to2);
        }

        double x = 0.0;
        double y = -0.01;
        double d4 = -0.14;

        for (int k = 1; k <= 8; k++) {
            double d6 = (double)k / 8.0;
            double x2 = Math.sin(var2 * 2.8 - d6 * 3.0) * 0.08 * d6;
            double y2 = -0.01 - d6 * 0.06 + d6 * d6 * 0.09;
            double d9 = -0.15 - d6 * 0.28;
            inner.tube(x, y, d4, x2, y2, d9, 0.04 * (1.0 - d6 * 0.7), 0.036 * (1.0 - d6 * 0.7), from);
            x = x2;
            y = y2;
            d4 = d9;
        }

        inner.box(x, y, d4, 0.03, 0.02, 0.055, to);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        long now = System.currentTimeMillis();
        this.list20.removeIf(inner -> now - inner.born > 700L);

        for (FloatingPets.Inner_kj inner : this.list20) {
            inner.pos = inner.pos.add(inner.vel);
            inner.vel = inner.vel.multiply(0.92).add(0.0, 0.002, 0.0);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && (!mc.options.getPerspective().isFirstPerson() || this.inFirstPerson.getValue())) {
            long now = System.nanoTime();
            float clamped = MathHelper.clamp((float)(now - this.lastTime33) / 1.0E9F, 0.0F, 0.1F);
            this.lastTime33 = now;
            double d0 = (double)now / 1.0E9;
            float tickDelta = renderEvent.getTickDelta();
            double x = MathHelper.lerp((double)tickDelta, mc.player.lastRenderX, mc.player.getX());
            double y = MathHelper.lerp((double)tickDelta, mc.player.lastRenderY, mc.player.getY());
            double z = MathHelper.lerp((double)tickDelta, mc.player.lastRenderZ, mc.player.getZ());
            float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, mc.player.lastBodyYaw, mc.player.bodyYaw);
            double bodyYaw2 = Math.toRadians((double)bodyYaw);
            double d5 = Math.sin(d0 * 2.5) * 0.1;
            String position = this.position.getValue();

            Vec3d vec = switch (position) {
                case "Orbit" -> new Vec3d(x + Math.cos(d0 * 1.1) * 1.35, y + 1.45 + d5, z + Math.sin(d0 * 1.1) * 1.35);
                case "Behind" -> new Vec3d(x + Math.sin(bodyYaw2) * 1.25, y + 1.65 + d5, z - Math.cos(bodyYaw2) * 1.25);
                default -> new Vec3d(x - Math.cos(bodyYaw2) * 0.68 + Math.sin(bodyYaw2) * 0.15, y + 1.82 + d5, z - Math.sin(bodyYaw2) * 0.68 - Math.cos(bodyYaw2) * 0.15);
            };
            if (this.vec3d5 != null && !(this.vec3d5.squaredDistanceTo(vec) > 64.0)) {
                double d6 = 1.0 - Math.exp((double)(-clamped) * 8.0);
                this.vec3d5 = this.vec3d5.lerp(vec, d6);
                this.bodyYaw = this.bodyYaw + MathHelper.wrapDegrees(bodyYaw - this.bodyYaw) * (float)d6;
            } else {
                this.vec3d5 = vec;
                this.bodyYaw = bodyYaw;
            }

            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            float size = this.size.getValue();
            this.quaternionf2.identity().rotateY((float)Math.toRadians((double)(-this.bodyYaw))).rotateX((float)(Math.sin(d0 * 1.8) * 0.06));
            if (this.position.is("Orbit")) {
                this.quaternionf2.identity().rotateY((float)(-d0 * 1.1)).rotateX((float)(Math.sin(d0 * 1.8) * 0.08));
            }

            int from = this.primaryColor();
            int secondaryColor = this.secondaryColor();
            float deltaX = (float)(this.vec3d5.x - cameraPos.x);
            float deltaY = (float)(this.vec3d5.y - cameraPos.y);
            float deltaZ = (float)(this.vec3d5.z - cameraPos.z);
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator19);
            VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_11);
            FloatingPets.Inner_mj inner = new FloatingPets.Inner_mj(buffer, positionMatrix, deltaX, deltaY, deltaZ, this.quaternionf2, size);
            String pet = this.pet.getValue();
            switch (pet) {
                case "Jellyfish":
                    this.renderJellyfish(inner, d0, from, secondaryColor);
                    break;
                case "Rune Orb":
                    this.renderRuneOrb(inner, d0, from, secondaryColor);
                    break;
                case "Ghost":
                    this.renderGhost(inner, d0, from, secondaryColor);
                    break;
                case "Bee":
                    this.renderBee(inner, d0, from, secondaryColor);
                    break;
                default:
                    this.renderDragon(inner, d0, from, secondaryColor);
            }

            long now2 = System.currentTimeMillis();
            if (this.sparkleTrail.getValue() && now2 - this.lastTime34 > 70L && this.list20.size() < 48) {
                this.lastTime34 = now2;
                this.list20
                    .add(
                        new FloatingPets.Inner_kj(
                            this.vec3d5
                                .add(
                                    (this.random7.nextDouble() - 0.5) * 0.2, (this.random7.nextDouble() - 0.5) * 0.2, (this.random7.nextDouble() - 0.5) * 0.2
                                ),
                            new Vec3d((this.random7.nextDouble() - 0.5) * 0.01, this.random7.nextDouble() * 0.01, (this.random7.nextDouble() - 0.5) * 0.01),
                            now2,
                            secondaryColor
                        )
                    );
            }

            for (FloatingPets.Inner_kj inner2 : this.list20) {
                float f7 = (float)(now2 - inner2.born) / 700.0F;
                if (!(f7 >= 1.0F)) {
                    float f8 = 1.0F - f7;
                    BillboardPipeline.draw(
                        consumers,
                        positionMatrix,
                        SPARKLE_2,
                        mc.gameRenderer.getCamera(),
                        cameraPos,
                        inner2.pos,
                        0.14F * size * f8,
                        f7 * 120.0F,
                        ColorUtil.replAlpha(inner2.color, (int)(200.0F * f8)),
                        true
                    );
                }
            }

            consumers.draw();
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_kj {
        public Vec3d pos;
        public Vec3d vel;
        public final long born;
        public final int color;

        public Inner_kj(Vec3d pos, Vec3d vel, long born, int color) {
            this.pos = pos;
            this.vel = vel;
            this.born = born;
            this.color = color;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_mj {
        private final VertexConsumer buffer;
        private final Matrix4f positionMatrix;
        private final float deltaX;
        private final float deltaY;
        private final float deltaZ;
        private final Quaternionf quaternionf;
        private final float size2;
        private final Vector3f vector3f = new Vector3f();

        public void quad(
            double x,
            double y,
            double z,
            double x2,
            double y2,
            double z2,
            double x3,
            double y3,
            double z3,
            double x4,
            double y4,
            double z4,
            int from
        ) {
            this.putVertex(x, y, z, from);
            this.putVertex(x2, y2, z2, from);
            this.putVertex(x3, y3, z3, from);
            this.putVertex(x4, y4, z4, from);
        }

        public Inner_mj(VertexConsumer buffer, Matrix4f positionMatrix, float deltaX, float deltaY, float deltaZ, Quaternionf quaternionf, float size) {
            this.buffer = buffer;
            this.positionMatrix = positionMatrix;
            this.deltaX = deltaX;
            this.deltaY = deltaY;
            this.deltaZ = deltaZ;
            this.quaternionf = quaternionf;
            this.size2 = size;
        }

        public void box(double x, double y, double var5, double var7, double var9, double var11, int from) {
            double x2 = x - var7;
            double x3 = x + var7;
            double y2 = y - var9;
            double y3 = y + var9;
            double z = var5 - var11;
            double z2 = var5 + var11;
            int from2 = ColorUtil.overCol(from, -1, 0.14F);
            int from3 = ColorUtil.multDark(from, 0.78F);
            this.quad(x2, y2, z2, x3, y2, z2, x3, y3, z2, x2, y3, z2, from);
            this.quad(x3, y2, z, x2, y2, z, x2, y3, z, x3, y3, z, from3);
            this.quad(x2, y2, z, x2, y2, z2, x2, y3, z2, x2, y3, z, from3);
            this.quad(x3, y2, z2, x3, y2, z, x3, y3, z, x3, y3, z2, from);
            this.quad(x2, y3, z2, x3, y3, z2, x3, y3, z, x2, y3, z, from2);
            this.quad(x2, y2, z, x3, y2, z, x3, y2, z2, x2, y2, z2, from3);
        }

        public void tri(double x, double y, double z, double x2, double y2, double z2, double x3, double y3, double z3, int from) {
            this.quad(x, y, z, x2, y2, z2, x3, y3, z3, x3, y3, z3, from);
        }

        public void sphere(double var1, double var3, double var5, double var7, double var9, double var11, int var13, int var14, int from) {
            for (int i = 0; i < var13; i++) {
                double d0 = Math.PI * (double)i / (double)var13;
                double d1 = Math.PI * (double)(i + 1) / (double)var13;

                for (int j = 0; j < var14; j++) {
                    double d2 = (Math.PI * 2) * (double)j / (double)var14;
                    double d3 = (Math.PI * 2) * (double)(j + 1) / (double)var14;
                    this.quad(
                        var1 + var7 * Math.sin(d0) * Math.cos(d2),
                        var3 + var9 * Math.cos(d0),
                        var5 + var11 * Math.sin(d0) * Math.sin(d2),
                        var1 + var7 * Math.sin(d1) * Math.cos(d2),
                        var3 + var9 * Math.cos(d1),
                        var5 + var11 * Math.sin(d1) * Math.sin(d2),
                        var1 + var7 * Math.sin(d1) * Math.cos(d3),
                        var3 + var9 * Math.cos(d1),
                        var5 + var11 * Math.sin(d1) * Math.sin(d3),
                        var1 + var7 * Math.sin(d0) * Math.cos(d3),
                        var3 + var9 * Math.cos(d0),
                        var5 + var11 * Math.sin(d0) * Math.sin(d3),
                        from
                    );
                }
            }
        }

        private void putVertex(double x, double y, double z, int from) {
            this.vector3f.set((float)(x * (double)this.size2), (float)(y * (double)this.size2), (float)(z * (double)this.size2));
            this.quaternionf.transform(this.vector3f);
            this.buffer
                .vertex(this.positionMatrix, this.deltaX + this.vector3f.x, this.deltaY + this.vector3f.y, this.deltaZ + this.vector3f.z)
                .color(from);
        }

        public void tube(double x, double y, double var5, double x2, double y2, double var11, double var13, double var15, int from) {
            double d0 = x2 - x;
            double d1 = y2 - y;
            double d2 = var11 - var5;
            double length = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
            if (!(length < 1.0E-5)) {
                d0 /= length;
                d1 /= length;
                d2 /= length;
                double d4 = Math.abs(d1) < 0.9 ? 0.0 : 1.0;
                double d5 = Math.abs(d1) < 0.9 ? 1.0 : 0.0;
                double d6 = 0.0;
                double d7 = d1 * d6 - d2 * d5;
                double d8 = d2 * d4 - d0 * d6;
                double d9 = d0 * d5 - d1 * d4;
                double length2 = Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
                d7 /= length2;
                d8 /= length2;
                d9 /= length2;
                double d11 = d1 * d9 - d2 * d8;
                double d12 = d2 * d7 - d0 * d9;
                double d13 = d0 * d8 - d1 * d7;
                int b0 = 6;

                for (int i = 0; i < b0; i++) {
                    double d14 = (Math.PI * 2) * (double)i / (double)b0;
                    double d15 = (Math.PI * 2) * (double)(i + 1) / (double)b0;
                    double cos = Math.cos(d14);
                    double sin = Math.sin(d14);
                    double cos2 = Math.cos(d15);
                    double sin2 = Math.sin(d15);
                    this.quad(
                        x + (d7 * cos + d11 * sin) * var13,
                        y + (d8 * cos + d12 * sin) * var13,
                        var5 + (d9 * cos + d13 * sin) * var13,
                        x2 + (d7 * cos + d11 * sin) * var15,
                        y2 + (d8 * cos + d12 * sin) * var15,
                        var11 + (d9 * cos + d13 * sin) * var15,
                        x2 + (d7 * cos2 + d11 * sin2) * var15,
                        y2 + (d8 * cos2 + d12 * sin2) * var15,
                        var11 + (d9 * cos2 + d13 * sin2) * var15,
                        x + (d7 * cos2 + d11 * sin2) * var13,
                        y + (d8 * cos2 + d12 * sin2) * var13,
                        var5 + (d9 * cos2 + d13 * sin2) * var13,
                        from
                    );
                }
            }
        }

        public void eyes(double var1, double var3, double var5, double var7, int from) {
            for (int b0 = -1; b0 <= 1; b0 += 2) {
                this.box((double)b0 * var1, var3, var5, var7, var7 * 0.9, var7 * 0.35, -15461348);
                this.box((double)b0 * var1 - var7 * 0.2, var3 + var7 * 0.2, var5 + var7 * 0.3, var7 * 0.38, var7 * 0.38, var7 * 0.16, from);
            }
        }

        public void ring(double var1, double var3, double var5, double var7, int from) {
            Quaternionf quaternionf = new Quaternionf().rotationY((float)var5).rotateX((float)var7);
            Vector3f vector3f = new Vector3f();
            Vector3f vector3f2 = new Vector3f();
            Vector3f vector3f3 = new Vector3f();
            Vector3f vector3f4 = new Vector3f();
            byte b0 = 24;

            for (int i = 0; i < b0; i++) {
                double d0 = (Math.PI * 2) * (double)i / (double)b0;
                double d1 = (Math.PI * 2) * (double)(i + 1) / (double)b0;
                double d2 = var1 - var3;
                double d3 = var1 + var3;
                vector3f.set((float)(Math.cos(d0) * d2), 0.0F, (float)(Math.sin(d0) * d2));
                vector3f2.set((float)(Math.cos(d0) * d3), 0.0F, (float)(Math.sin(d0) * d3));
                vector3f3.set((float)(Math.cos(d1) * d3), 0.0F, (float)(Math.sin(d1) * d3));
                vector3f4.set((float)(Math.cos(d1) * d2), 0.0F, (float)(Math.sin(d1) * d2));
                quaternionf.transform(vector3f);
                quaternionf.transform(vector3f2);
                quaternionf.transform(vector3f3);
                quaternionf.transform(vector3f4);
                this.quad(
                    (double)vector3f.x,
                    (double)vector3f.y,
                    (double)vector3f.z,
                    (double)vector3f2.x,
                    (double)vector3f2.y,
                    (double)vector3f2.z,
                    (double)vector3f3.x,
                    (double)vector3f3.y,
                    (double)vector3f3.z,
                    (double)vector3f4.x,
                    (double)vector3f4.y,
                    (double)vector3f4.z,
                    from
                );
            }
        }
    }
}
