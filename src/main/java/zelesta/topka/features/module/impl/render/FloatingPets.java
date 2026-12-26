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
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/particles/sparkle.png");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/floating_pets"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "floating_pets", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(262144).build()
    );
    public final ModeSetting pet = new ModeSetting(this, "Pet", "Dragon", "Jellyfish", "Rune Orb", "Ghost", "Bee");
    public final ModeSetting position = new ModeSetting(this, "Position", "Shoulder", "Orbit", "Behind");
    public final NumberSetting size = new NumberSetting(this, "Size", 1.15F, 0.5F, 2.4F, 0.05F);
    public final ModeSetting colorMode = new ModeSetting(this, "Color mode", "Theme", "Natural", "Custom");
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -8691201).setVisible(() -> this.colorMode.is("Custom"));
    public final BooleanSetting sparkleTrail = new BooleanSetting(this, "Sparkle trail", true);
    public final BooleanSetting inFirstPerson = new BooleanSetting(this, "In first person", true);
    private final BufferAllocator bufferAllocator = new BufferAllocator(524288);
    private final List<FloatingPets.Inner_kj> list = new ArrayList<>();
    private final Random random = new Random();
    private final Quaternionf quaternionf = new Quaternionf();
    private final Vector3f vector3f = new Vector3f();
    private Vec3d vec3d;
    private float floatValue;
    private long longValue = System.nanoTime();
    private long longValue2;

    private void priv_dig() {
        this.vec3d = null;
        this.list.clear();
        this.longValue = System.nanoTime();
    }

    private int priv_qig() {
        if (this.colorMode.is("Theme")) {
            return ColorUtil.getClientColor1(1);
        } else if (this.colorMode.is("Custom")) {
            return this.customColor.getValue();
        } else {
            String s = this.pet.getValue();

            return switch (s) {
                case "Jellyfish" -> -11870498;
                case "Rune Orb" -> -8691201;
                case "Ghost" -> -1313537;
                case "Bee" -> -13784;
                default -> -13950147;
            };
        }
    }

    private int priv_rig() {
        if (this.colorMode.is("Theme")) {
            return ColorUtil.overCol(ColorUtil.getClientColor1(1), -1, 0.4F);
        } else if (this.colorMode.is("Custom")) {
            return ColorUtil.overCol(this.customColor.getValue(), -1, 0.4F);
        } else {
            String s = this.pet.getValue();

            return switch (s) {
                case "Jellyfish" -> -4653057;
                case "Rune Orb" -> -3099649;
                case "Ghost" -> -5313537;
                case "Bee" -> -3418;
                default -> -5745161;
            };
        }
    }

    private void priv_xig(FloatingPets.Inner_mj var1, double var2, int var4, int var5) {
        double d0 = 1.0 + Math.pow(Math.max(0.0, Math.sin(var2 * 2.8)), 4.0) * 0.14;
        var1.sphere(0.0, 0.0, 0.0, 0.11 * d0, 0.11 * d0, 0.11 * d0, 6, 12, ColorUtil.overCol(var5, -1, 0.35F));
        var1.sphere(0.0, 0.0, 0.0, 0.145, 0.145, 0.145, 6, 12, ColorUtil.replAlpha(var4, 120));
        var1.eyes(0.048, 0.025, 0.135, 0.016, var5);

        for (int i = 0; i < 2; i++) {
            double d1 = var2 * (0.9 + (double)i * 0.5) + (double)i * 1.5;
            double d2 = 0.55 + (double)i * 1.05 + Math.sin(var2 * 0.7 + (double)i) * 0.25;
            var1.ring(0.22 + (double)i * 0.04, 0.012, d1, d2, i == 0 ? var5 : ColorUtil.replAlpha(var4, 220));
        }
    }

    private void priv_sig(FloatingPets.Inner_mj var1, double var2, int var4, int var5) {
        double d0 = Math.pow(Math.max(0.0, Math.sin(var2 * 2.6)), 2.5);
        double d1 = 0.19 + d0 * 0.03;
        double d2 = 0.14 - d0 * 0.025;
        var1.sphere(0.0, 0.0, 0.0, d1 * 0.48, d2 * 0.55, d1 * 0.48, 6, 10, var5);
        var1.sphere(0.0, 0.01, 0.0, d1, d2, d1, 7, 14, ColorUtil.replAlpha(ColorUtil.overCol(var4, -1, 0.25F), 140));
        var1.eyes(0.065, 0.015, d1 * 0.9, 0.018, var5);

        for (int i = 0; i < 8; i++) {
            double d3 = var2 * 0.35 + (double)i * Math.PI / 4.0;
            double d4 = Math.cos(d3) * d1 * 0.7;
            double d5 = -d2 * 0.45;
            double d6 = Math.sin(d3) * d1 * 0.7;

            for (int j = 1; j <= 6; j++) {
                double d7 = (double)j / 6.0;
                double d8 = Math.cos(d3) * d1 * (0.7 - d7 * 0.25) + Math.sin(var2 * 2.4 - d7 * 4.0 + (double)i) * 0.06 * d7;
                double d9 = -d2 * 0.45 - d7 * 0.34;
                double d10 = Math.sin(d3) * d1 * (0.7 - d7 * 0.25) + Math.cos(var2 * 2.1 - d7 * 3.5 + (double)i) * 0.05 * d7;
                var1.tube(
                    d4, d5, d6, d8, d9, d10, 0.012 * (1.0 - d7 * 0.6), 0.01 * (1.0 - d7 * 0.6), ColorUtil.replAlpha(var5, (int)(220.0 * (1.0 - d7 * 0.55)))
                );
                d4 = d8;
                d5 = d9;
                d6 = d10;
            }
        }
    }

    private void priv_eig(FloatingPets.Inner_mj var1, double var2, int var4, int var5) {
        int i = ColorUtil.replAlpha(ColorUtil.overCol(var4, -1, 0.3F), 220);
        var1.sphere(0.0, 0.04, 0.0, 0.14, 0.13, 0.14, 7, 12, i);

        for (int j = 0; j < 8; j++) {
            double d0 = (double)j * Math.PI / 4.0;
            double d1 = Math.sin(var2 * 4.5 + (double)j * 1.4) * 0.03;
            var1.tube(Math.cos(d0) * 0.11, 0.01, Math.sin(d0) * 0.11, Math.cos(d0) * 0.145, -0.15 + d1, Math.sin(d0) * 0.145, 0.048, 0.022, i);
        }

        var1.eyes(0.048, 0.05, 0.135, 0.019, var5);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            double d2 = Math.sin(var2 * 3.0 + (double)b0) * 0.25;
            var1.tube((double)b0 * 0.13, -0.01, 0.01, (double)b0 * 0.19, -0.06 + d2 * 0.07, 0.04, 0.028, 0.022, i);
        }
    }

    private void priv_iig(FloatingPets.Inner_mj var1, double var2, int var4, int var5) {
        var1.box(0.0, 0.0, 0.0, 0.105, 0.09, 0.145, var4);
        var1.box(0.0, 0.0, -0.075, 0.107, 0.092, 0.024, -13950440);
        var1.box(0.0, 0.0, 0.0, 0.107, 0.092, 0.024, -13950440);
        var1.box(0.0, 0.0, 0.075, 0.107, 0.092, 0.024, -13950440);
        var1.eyes(0.045, 0.025, 0.148, 0.017, var5);
        double d0 = Math.sin(var2 * 34.0) * 0.06;
        int j = ColorUtil.replAlpha(-1378305, 165);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            var1.tri((double)b0 * 0.03, 0.092, 0.02, (double)b0 * 0.21, 0.13 + d0, -0.04, (double)b0 * 0.11, 0.12 + d0, 0.08, j);
            var1.tube((double)b0 * 0.035, 0.08, 0.12, (double)b0 * 0.06, 0.14, 0.16, 0.005, 0.003, -13950440);
        }
    }

    private void priv_zig(FloatingPets.Inner_mj var1, double var2, int var4, int var5) {
        int i = ColorUtil.overCol(var4, -9882, 0.4F);
        int j = ColorUtil.overCol(var4, -727878, 0.55F);
        double d0 = Math.sin(var2 * 6.5) * 0.55;
        var1.box(0.0, -d0 * 0.02, 0.0, 0.09, 0.085, 0.13, var4);
        var1.box(0.0, -0.01, -0.1, 0.07, 0.065, 0.08, var4);
        var1.tube(0.0, 0.04, 0.1, 0.0, 0.15, 0.17, 0.05, 0.043, var4);
        var1.box(0.0, 0.16, 0.2, 0.075, 0.068, 0.08, var4);
        var1.box(0.0, 0.135, 0.27, 0.052, 0.032, 0.08, ColorUtil.overCol(var4, i, 0.25F));
        var1.eyes(0.042, 0.175, 0.282, 0.016, var5);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            var1.tube((double)b0 * 0.035, 0.21, 0.18, (double)b0 * 0.068, 0.25, 0.09, 0.016, 0.003, j);
            double d1 = 0.35 + d0;
            double d3 = (double)b0 * 0.26 * Math.cos(d1);
            double d5 = 0.06 + 0.18 * Math.sin(d1);
            var1.tri(
                (double)b0 * 0.06, 0.06, 0.04, d3, d5, -0.02, (double)b0 * 0.07, 0.0, -0.09, ColorUtil.replAlpha(ColorUtil.overCol(var4, var5, 0.38F), 205)
            );
            var1.tri((double)b0 * 0.06, 0.06, 0.04, d3 * 0.65, d5 + 0.04, 0.06, d3, d5, -0.02, ColorUtil.replAlpha(ColorUtil.overCol(var4, var5, 0.2F), 215));
            var1.tube((double)b0 * 0.06, 0.06, 0.04, d3, d5, -0.02, 0.015, 0.007, i);
        }

        double d10 = 0.0;
        double d2 = -0.01;
        double d4 = -0.14;

        for (int k = 1; k <= 8; k++) {
            double d6 = (double)k / 8.0;
            double d7 = Math.sin(var2 * 2.8 - d6 * 3.0) * 0.08 * d6;
            double d8 = -0.01 - d6 * 0.06 + d6 * d6 * 0.09;
            double d9 = -0.15 - d6 * 0.28;
            var1.tube(d10, d2, d4, d7, d8, d9, 0.04 * (1.0 - d6 * 0.7), 0.036 * (1.0 - d6 * 0.7), var4);
            d10 = d7;
            d2 = d8;
            d4 = d9;
        }

        var1.box(d10, d2, d4, 0.03, 0.02, 0.055, var5);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        long i = System.currentTimeMillis();
        this.list.removeIf(var2x -> i - var2x.born > 700L);

        for (FloatingPets.Inner_kj floatingpets$inner_kj : this.list) {
            floatingpets$inner_kj.pos = floatingpets$inner_kj.pos.add(floatingpets$inner_kj.vel);
            floatingpets$inner_kj.vel = floatingpets$inner_kj.vel.multiply(0.92).add(0.0, 0.002, 0.0);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_dig();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null && (!mc.options.getPerspective().isFirstPerson() || this.inFirstPerson.getValue())) {
            long i = System.nanoTime();
            float f = MathHelper.clamp((float)(i - this.longValue) / 1.0E9F, 0.0F, 0.1F);
            this.longValue = i;
            double d0 = (double)i / 1.0E9;
            float f1 = var1.getTickDelta();
            double d1 = MathHelper.lerp((double)f1, mc.player.lastRenderX, mc.player.getX());
            double d2 = MathHelper.lerp((double)f1, mc.player.lastRenderY, mc.player.getY());
            double d3 = MathHelper.lerp((double)f1, mc.player.lastRenderZ, mc.player.getZ());
            float f2 = MathHelper.lerpAngleDegrees(f1, mc.player.lastBodyYaw, mc.player.bodyYaw);
            double d4 = Math.toRadians((double)f2);
            double d5 = Math.sin(d0 * 2.5) * 0.1;
            String s = this.position.getValue();

            Vec3d vec3dx = switch (s) {
                case "Orbit" -> new Vec3d(d1 + Math.cos(d0 * 1.1) * 1.35, d2 + 1.45 + d5, d3 + Math.sin(d0 * 1.1) * 1.35);
                case "Behind" -> new Vec3d(d1 + Math.sin(d4) * 1.25, d2 + 1.65 + d5, d3 - Math.cos(d4) * 1.25);
                default -> new Vec3d(d1 - Math.cos(d4) * 0.68 + Math.sin(d4) * 0.15, d2 + 1.82 + d5, d3 - Math.sin(d4) * 0.68 - Math.cos(d4) * 0.15);
            };
            if (this.vec3d != null && !(this.vec3d.squaredDistanceTo(vec3dx) > 64.0)) {
                double d6 = 1.0 - Math.exp((double)(-f) * 8.0);
                this.vec3d = this.vec3d.lerp(vec3dx, d6);
                this.floatValue = this.floatValue + MathHelper.wrapDegrees(f2 - this.floatValue) * (float)d6;
            } else {
                this.vec3d = vec3dx;
                this.floatValue = f2;
            }

            Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            float f3 = this.size.getValue();
            this.quaternionf.identity().rotateY((float)Math.toRadians((double)(-this.floatValue))).rotateX((float)(Math.sin(d0 * 1.8) * 0.06));
            if (this.position.is("Orbit")) {
                this.quaternionf.identity().rotateY((float)(-d0 * 1.1)).rotateX((float)(Math.sin(d0 * 1.8) * 0.08));
            }

            int j = this.priv_qig();
            int k = this.priv_rig();
            float f4 = (float)(this.vec3d.x - vec3d1.x);
            float f5 = (float)(this.vec3d.y - vec3d1.y);
            float f6 = (float)(this.vec3d.z - vec3d1.z);
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);
            FloatingPets.Inner_mj floatingpets$inner_mj = new FloatingPets.Inner_mj(vertexconsumer, matrix4f, f4, f5, f6, this.quaternionf, f3);
            String s1 = this.pet.getValue();
            switch (s1) {
                case "Jellyfish":
                    this.priv_sig(floatingpets$inner_mj, d0, j, k);
                    break;
                case "Rune Orb":
                    this.priv_xig(floatingpets$inner_mj, d0, j, k);
                    break;
                case "Ghost":
                    this.priv_eig(floatingpets$inner_mj, d0, j, k);
                    break;
                case "Bee":
                    this.priv_iig(floatingpets$inner_mj, d0, j, k);
                    break;
                default:
                    this.priv_zig(floatingpets$inner_mj, d0, j, k);
            }

            long l = System.currentTimeMillis();
            if (this.sparkleTrail.getValue() && l - this.longValue2 > 70L && this.list.size() < 48) {
                this.longValue2 = l;
                this.list
                    .add(
                        new FloatingPets.Inner_kj(
                            this.vec3d
                                .add(
                                    (this.random.nextDouble() - 0.5) * 0.2, (this.random.nextDouble() - 0.5) * 0.2, (this.random.nextDouble() - 0.5) * 0.2
                                ),
                            new Vec3d((this.random.nextDouble() - 0.5) * 0.01, this.random.nextDouble() * 0.01, (this.random.nextDouble() - 0.5) * 0.01),
                            l,
                            k
                        )
                    );
            }

            for (FloatingPets.Inner_kj floatingpets$inner_kj : this.list) {
                float f7 = (float)(l - floatingpets$inner_kj.born) / 700.0F;
                if (!(f7 >= 1.0F)) {
                    float f8 = 1.0F - f7;
                    BillboardPipeline.draw(
                        immediate,
                        matrix4f,
                        IDENTIFIER,
                        mc.gameRenderer.getCamera(),
                        vec3d1,
                        floatingpets$inner_kj.pos,
                        0.14F * f3 * f8,
                        f7 * 120.0F,
                        ColorUtil.replAlpha(floatingpets$inner_kj.color, (int)(200.0F * f8)),
                        true
                    );
                }
            }

            immediate.draw();
        }
    }

    @Override
    public void onDisable() {
        this.priv_dig();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_kj {
        public Vec3d pos;
        public Vec3d vel;
        public final long born;
        public final int color;

        public Inner_kj(Vec3d var1, Vec3d var2, long var3, int var5) {
            this.pos = var1;
            this.vel = var2;
            this.born = var3;
            this.color = var5;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_mj {
        private final VertexConsumer vertexConsumer;
        private final Matrix4f matrix4f;
        private final float floatValue;
        private final float floatValue2;
        private final float floatValue3;
        private final Quaternionf quaternionf;
        private final float floatValue4;
        private final Vector3f vector3f = new Vector3f();

        public void quad(
            double var1,
            double var3,
            double var5,
            double var7,
            double var9,
            double var11,
            double var13,
            double var15,
            double var17,
            double var19,
            double var21,
            double var23,
            int var25
        ) {
            this.priv_lif(var1, var3, var5, var25);
            this.priv_lif(var7, var9, var11, var25);
            this.priv_lif(var13, var15, var17, var25);
            this.priv_lif(var19, var21, var23, var25);
        }

        public Inner_mj(VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, Quaternionf var6, float var7) {
            this.vertexConsumer = var1;
            this.matrix4f = var2;
            this.floatValue = var3;
            this.floatValue2 = var4;
            this.floatValue3 = var5;
            this.quaternionf = var6;
            this.floatValue4 = var7;
        }

        public void box(double var1, double var3, double var5, double var7, double var9, double var11, int var13) {
            double d0 = var1 - var7;
            double d1 = var1 + var7;
            double d2 = var3 - var9;
            double d3 = var3 + var9;
            double d4 = var5 - var11;
            double d5 = var5 + var11;
            int i = ColorUtil.overCol(var13, -1, 0.14F);
            int j = ColorUtil.multDark(var13, 0.78F);
            this.quad(d0, d2, d5, d1, d2, d5, d1, d3, d5, d0, d3, d5, var13);
            this.quad(d1, d2, d4, d0, d2, d4, d0, d3, d4, d1, d3, d4, j);
            this.quad(d0, d2, d4, d0, d2, d5, d0, d3, d5, d0, d3, d4, j);
            this.quad(d1, d2, d5, d1, d2, d4, d1, d3, d4, d1, d3, d5, var13);
            this.quad(d0, d3, d5, d1, d3, d5, d1, d3, d4, d0, d3, d4, i);
            this.quad(d0, d2, d4, d1, d2, d4, d1, d2, d5, d0, d2, d5, j);
        }

        public void tri(double var1, double var3, double var5, double var7, double var9, double var11, double var13, double var15, double var17, int var19) {
            this.quad(var1, var3, var5, var7, var9, var11, var13, var15, var17, var13, var15, var17, var19);
        }

        public void sphere(double var1, double var3, double var5, double var7, double var9, double var11, int var13, int var14, int var15) {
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
                        var15
                    );
                }
            }
        }

        private void priv_lif(double var1, double var3, double var5, int var7) {
            this.vector3f.set((float)(var1 * (double)this.floatValue4), (float)(var3 * (double)this.floatValue4), (float)(var5 * (double)this.floatValue4));
            this.quaternionf.transform(this.vector3f);
            this.vertexConsumer
                .vertex(this.matrix4f, this.floatValue + this.vector3f.x, this.floatValue2 + this.vector3f.y, this.floatValue3 + this.vector3f.z)
                .color(var7);
        }

        public void tube(double var1, double var3, double var5, double var7, double var9, double var11, double var13, double var15, int var17) {
            double d0 = var7 - var1;
            double d1 = var9 - var3;
            double d2 = var11 - var5;
            double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
            if (!(d3 < 1.0E-5)) {
                d0 /= d3;
                d1 /= d3;
                d2 /= d3;
                double d4 = Math.abs(d1) < 0.9 ? 0.0 : 1.0;
                double d5 = Math.abs(d1) < 0.9 ? 1.0 : 0.0;
                double d6 = 0.0;
                double d7 = d1 * d6 - d2 * d5;
                double d8 = d2 * d4 - d0 * d6;
                double d9 = d0 * d5 - d1 * d4;
                double d10 = Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
                d7 /= d10;
                d8 /= d10;
                d9 /= d10;
                double d11 = d1 * d9 - d2 * d8;
                double d12 = d2 * d7 - d0 * d9;
                double d13 = d0 * d8 - d1 * d7;
                int b0 = 6;

                for (int i = 0; i < b0; i++) {
                    double d14 = (Math.PI * 2) * (double)i / (double)b0;
                    double d15 = (Math.PI * 2) * (double)(i + 1) / (double)b0;
                    double d16 = Math.cos(d14);
                    double d17 = Math.sin(d14);
                    double d18 = Math.cos(d15);
                    double d19 = Math.sin(d15);
                    this.quad(
                        var1 + (d7 * d16 + d11 * d17) * var13,
                        var3 + (d8 * d16 + d12 * d17) * var13,
                        var5 + (d9 * d16 + d13 * d17) * var13,
                        var7 + (d7 * d16 + d11 * d17) * var15,
                        var9 + (d8 * d16 + d12 * d17) * var15,
                        var11 + (d9 * d16 + d13 * d17) * var15,
                        var7 + (d7 * d18 + d11 * d19) * var15,
                        var9 + (d8 * d18 + d12 * d19) * var15,
                        var11 + (d9 * d18 + d13 * d19) * var15,
                        var1 + (d7 * d18 + d11 * d19) * var13,
                        var3 + (d8 * d18 + d12 * d19) * var13,
                        var5 + (d9 * d18 + d13 * d19) * var13,
                        var17
                    );
                }
            }
        }

        public void eyes(double var1, double var3, double var5, double var7, int var9) {
            for (int b0 = -1; b0 <= 1; b0 += 2) {
                this.box((double)b0 * var1, var3, var5, var7, var7 * 0.9, var7 * 0.35, -15461348);
                this.box((double)b0 * var1 - var7 * 0.2, var3 + var7 * 0.2, var5 + var7 * 0.3, var7 * 0.38, var7 * 0.38, var7 * 0.16, var9);
            }
        }

        public void ring(double var1, double var3, double var5, double var7, int var9) {
            Quaternionf quaternionfx = new Quaternionf().rotationY((float)var5).rotateX((float)var7);
            Vector3f vector3fx = new Vector3f();
            Vector3f vector3f1 = new Vector3f();
            Vector3f vector3f2 = new Vector3f();
            Vector3f vector3f3 = new Vector3f();
            byte b0 = 24;

            for (int i = 0; i < b0; i++) {
                double d0 = (Math.PI * 2) * (double)i / (double)b0;
                double d1 = (Math.PI * 2) * (double)(i + 1) / (double)b0;
                double d2 = var1 - var3;
                double d3 = var1 + var3;
                vector3fx.set((float)(Math.cos(d0) * d2), 0.0F, (float)(Math.sin(d0) * d2));
                vector3f1.set((float)(Math.cos(d0) * d3), 0.0F, (float)(Math.sin(d0) * d3));
                vector3f2.set((float)(Math.cos(d1) * d3), 0.0F, (float)(Math.sin(d1) * d3));
                vector3f3.set((float)(Math.cos(d1) * d2), 0.0F, (float)(Math.sin(d1) * d2));
                quaternionfx.transform(vector3fx);
                quaternionfx.transform(vector3f1);
                quaternionfx.transform(vector3f2);
                quaternionfx.transform(vector3f3);
                this.quad(
                    (double)vector3fx.x,
                    (double)vector3fx.y,
                    (double)vector3fx.z,
                    (double)vector3f1.x,
                    (double)vector3f1.y,
                    (double)vector3f1.z,
                    (double)vector3f2.x,
                    (double)vector3f2.y,
                    (double)vector3f2.z,
                    (double)vector3f3.x,
                    (double)vector3f3.y,
                    (double)vector3f3.z,
                    var9
                );
            }
        }
    }
}
