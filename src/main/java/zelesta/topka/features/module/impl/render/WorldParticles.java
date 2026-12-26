package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Util;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "World Particles",
    desc = "Ambient world particles",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class WorldParticles extends Module {
    public final ModeSetting mode = new ModeSetting(
        this,
        "Type",
        "Star",
        "3D Cubes",
        "Crown",
        "Cube",
        "Heart",
        "Lightning",
        "Line",
        "Rhombus",
        "Snowflake",
        "Star 2",
        "Triangle",
        "Glow",
        "Dollar",
        "Random"
    );
    public final NumberSetting cubeCount = new NumberSetting(this, "Count", 100.0F, 10.0F, 500.0F, 1.0F);
    public final NumberSetting lifeTime = new NumberSetting(this, "Lifetime", 10.0F, 2.0F, 60.0F, 0.5F);
    public final NumberSetting size = new NumberSetting(this, "Size", 1.5F, 0.1F, 1.5F, 0.05F).withManualMax(2.0F);
    public final NumberSetting glowSize = new NumberSetting(this, "Glow", 3.0F, 0.1F, 5.0F, 0.1F);
    public final MultiModeSetting physics = new MultiModeSetting(
        this, "Physics", new BooleanSetting("Fly", true), new BooleanSetting("Fall", false), new BooleanSetting("Emerge", false)
    );
    public final BooleanSetting links = new BooleanSetting(this, "Links", false);
    public final NumberSetting linkDistance = new NumberSetting(this, "Link distance", 3.0F, 1.0F, 8.0F, 0.1F).setVisible(() -> this.links.getValue());
    public final BooleanSetting randomColor = new BooleanSetting(this, "Random color", false);
    public final BooleanSetting whiteOnSpawn = new BooleanSetting(this, "White on spawn", true);
    public final BooleanSetting whiteCenter = new BooleanSetting(this, "White center", false).setVisible(() -> !this.mode.is("3D Cubes"));
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(() -> this.colorMode.is("Rainbow") && !this.randomColor.getValue());
    public final ColorSetting cubeColor = new ColorSetting(this, "Color", -7773880)
        .setVisible(() -> this.colorMode.is("Custom") && !this.randomColor.getValue());
    private static final double DOUBLE_VALUE = 2.0;
    private static final double DOUBLE_VALUE_2 = 28.0;
    private static final double DOUBLE_VALUE_3 = 14.0;
    private static final double DOUBLE_VALUE_4 = -2.5;
    private static final double DOUBLE_VALUE_5 = 11.0;
    private static final double DOUBLE_VALUE_6 = 14.0;
    private static final double DOUBLE_VALUE_7 = 18.0;
    private static final double DOUBLE_VALUE_8 = 4096.0;
    private static final double DOUBLE_VALUE_9 = 10.0;
    private static final float FLOAT_VALUE = 420.0F;
    private static final float FLOAT_VALUE_2 = 380.0F;
    private static final long LONG_VALUE = 600L;
    private static final int INT_VALUE = 96;
    private static final int INT_VALUE_2 = 8;
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/worldparticles/crown.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/worldparticles/cubeblast1.png");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "textures/worldparticles/dollar.png");
    private static final Identifier IDENTIFIER_4 = Identifier.of("client", "textures/worldparticles/heart.png");
    private static final Identifier IDENTIFIER_5 = Identifier.of("client", "textures/worldparticles/lightning.png");
    private static final Identifier IDENTIFIER_6 = Identifier.of("client", "textures/worldparticles/line.png");
    private static final Identifier IDENTIFIER_7 = Identifier.of("client", "textures/worldparticles/rhombus.png");
    private static final Identifier IDENTIFIER_8 = Identifier.of("client", "textures/worldparticles/snowflake.png");
    private static final Identifier IDENTIFIER_9 = Identifier.of("client", "textures/worldparticles/star.png");
    private static final Identifier IDENTIFIER_10 = Identifier.of("client", "textures/worldparticles/star1.png");
    private static final Identifier IDENTIFIER_11 = Identifier.of("client", "textures/worldparticles/triangle.png");
    private static final Identifier IDENTIFIER_12 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier IDENTIFIER_13 = Identifier.of("client", "textures/worldparticles/dashbloomsample.png");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world_particles_texture"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(
        SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world_particles_glow"))
            .withFragmentShader(Identifier.of("client", "core/world_particles_glow"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BLEND_FUNCTION)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world_particles_quads"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_4 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world_particles_lines"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "world_particles_quads", RenderSetup.builder(RENDER_PIPELINE_3).expectedBufferSize(65536).build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "world_particles_lines", RenderSetup.builder(RENDER_PIPELINE_4).expectedBufferSize(65536).build()
    );
    private static final Function<Identifier, RenderLayer> FUNCTION = Util.memoize(
        var0 -> RenderLayer.of(
                "world_particles_texture",
                RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", var0).translucent().expectedBufferSize(65536).build()
            )
    );
    private static final Function<Identifier, RenderLayer> FUNCTION_2 = Util.memoize(
        var0 -> RenderLayer.of(
                "world_particles_glow", RenderSetup.builder(RENDER_PIPELINE_2).texture("Sampler0", var0).expectedBufferSize(65536).build()
            )
    );
    private final List<WorldParticles.Inner_pb> list = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(1048576);
    private final Mutable mutable = new Mutable();
    private Vec3d vec3d = Vec3d.ZERO;
    private boolean flag;
    private Vec3d vec3d2 = Vec3d.ZERO;
    private double doubleValue;
    private double doubleValue2 = 28.0;
    private final Matrix4f matrix4f = new Matrix4f();
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Vector3f vector3f3 = new Vector3f();
    private final Vector3f vector3f4 = new Vector3f();
    private final Vector3f vector3f5 = new Vector3f();
    private final Vector3f vector3f6 = new Vector3f();
    private final List<WorldParticles.Inner_pb> list2 = new ArrayList<>();
    private final List<WorldParticles.Inner_pb> list3 = new ArrayList<>();
    private final Map<Identifier, List<WorldParticles.Inner_pb>> map = new HashMap<>();
    private long longValue;
    private float[] floatValues = new float[0];
    private int intValue;
    private static final Identifier[] IDENTIFIERS = new Identifier[]{
        IDENTIFIER,
        IDENTIFIER_2,
        IDENTIFIER_4,
        IDENTIFIER_5,
        IDENTIFIER_6,
        IDENTIFIER_7,
        IDENTIFIER_8,
        IDENTIFIER_9,
        IDENTIFIER_10,
        IDENTIFIER_11,
        IDENTIFIER_12,
        IDENTIFIER_3
    };
    private static final int[] INT_VALUES = new int[]{-65536, -33024, -256, -16711936, -16711681, -16776961, -7667457, -65281, -60269, -1, -16711809, -40121};

    public static WorldParticles get() {
        return Modules.get(WorldParticles.class);
    }

    private Identifier priv_qkr() {
        Identifier identifier = IDENTIFIERS[this.intValue % IDENTIFIERS.length];
        this.intValue = (this.intValue + 1) % IDENTIFIERS.length;
        return identifier;
    }

    private static float priv_skr(float var0) {
        return var0 < 0.5F ? 2.0F * var0 * var0 : 1.0F - (float)Math.pow(-2.0 * (double)var0 + 2.0, 2.0) / 2.0F;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_rkr();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (!this.list.isEmpty() && mc.world != null) {
            MatrixStack matrixstack = var1.getMatrixStack();
            Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
            float f = mc.gameRenderer.getCamera().getYaw();
            float f1 = mc.gameRenderer.getCamera().getPitch();
            float f2 = var1.getTickDelta();
            long i = System.currentTimeMillis();
            float f3 = (float)(i % 9000L) / 9000.0F * 360.0F;
            String s = this.colorMode.getValue();

            int j = switch (s) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.cubeColor.getValue();
                default -> ColorUtil.getClientColor1(1);
            };
            float f15 = this.glowSize.getValue();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            Matrix4f matrix4fx = matrixstack.peek().getPositionMatrix();
            Matrix4f matrix4f1 = this.matrix4f.set(matrix4fx).rotateY((float)Math.toRadians((double)(-f))).rotateX((float)Math.toRadians((double)f1));
            matrix4f1.transformDirection(1.0F, 0.0F, 0.0F, this.vector3f);
            matrix4f1.transformDirection(0.0F, 1.0F, 0.0F, this.vector3f2);
            matrix4f1.rotateZ((float)Math.toRadians((double)f3));
            matrix4f1.transformDirection(1.0F, 0.0F, 0.0F, this.vector3f3);
            matrix4f1.transformDirection(0.0F, 1.0F, 0.0F, this.vector3f4);
            matrix4f1.transformDirection(0.0F, 0.0F, 1.0F, this.vector3f5);
            this.longValue = i;
            this.list2.clear();

            for (List listx : this.map.values()) {
                listx.clear();
            }

            this.list3.clear();
            double d4 = this.doubleValue2 + 4.0;
            double d0 = Math.max(6.0, 12.0);
            double d1 = (this.doubleValue2 + 14.0 + 18.0) * (this.doubleValue2 + 14.0 + 18.0);

            for (WorldParticles.Inner_pb worldparticles$inner_pb : this.list) {
                double d2 = worldparticles$inner_pb.priv_fko(vec3dx);
                if (!(d2 >= d1)) {
                    double d3 = Math.sqrt(d2);
                    float f4 = d3 <= d4 ? 1.0F : 1.0F - MathHelper.clamp((float)((d3 - d4) / d0), 0.0F, 1.0F);
                    worldparticles$inner_pb.floatValue3 = worldparticles$inner_pb.floatValue2 * f4;
                    if (!(worldparticles$inner_pb.floatValue3 <= 0.004F)) {
                        worldparticles$inner_pb.floatValue4 = 1.0F + (float)Math.min(d3 / 26.0, 1.0) * 0.9F;
                        this.list2.add(worldparticles$inner_pb);
                        if (worldparticles$inner_pb.flag) {
                            List<WorldParticles.Inner_pb> object = this.map.get(worldparticles$inner_pb.identifier);
                            if (object == null) {
                                object = new ArrayList<>();
                                this.map.put(worldparticles$inner_pb.identifier, object);
                            }

                            object.add(worldparticles$inner_pb);
                        } else {
                            this.list3.add(worldparticles$inner_pb);
                        }
                    }
                }
            }

            for (Entry entry : this.map.entrySet()) {
                if (!((List)entry.getValue()).isEmpty()) {
                    boolean flagx = ((Identifier)entry.getKey()).equals(IDENTIFIER_12);
                    VertexConsumer vertexconsumer = immediate.getBuffer(
                        flagx ? FUNCTION_2.apply((Identifier)entry.getKey()) : FUNCTION.apply((Identifier)entry.getKey())
                    );

                    for (WorldParticles.Inner_pb worldparticles$inner_pb1 : (List<WorldParticles.Inner_pb>)entry.getValue()) {
                        worldparticles$inner_pb1.priv_wko(vertexconsumer, matrix4fx, vec3dx, f2, j);
                    }
                }
            }

            if (!this.list3.isEmpty()) {
                VertexConsumer vertexconsumer1 = immediate.getBuffer(RENDER_LAYER);

                for (WorldParticles.Inner_pb worldparticles$inner_pb4 : this.list3) {
                    worldparticles$inner_pb4.priv_nko(vertexconsumer1, matrix4fx, vec3dx, f2, j, f3);
                }

                VertexConsumer vertexconsumer3 = immediate.getBuffer(RENDER_LAYER_2);

                for (WorldParticles.Inner_pb worldparticles$inner_pb6 : this.list3) {
                    worldparticles$inner_pb6.priv_yko(vertexconsumer3, matrix4fx, vec3dx, f2, j, f3);
                }
            }

            if (!this.list2.isEmpty()) {
                VertexConsumer vertexconsumer2 = immediate.getBuffer(FUNCTION_2.apply(IDENTIFIER_12));

                for (WorldParticles.Inner_pb worldparticles$inner_pb5 : this.list2) {
                    worldparticles$inner_pb5.priv_aako(vertexconsumer2, matrix4fx, vec3dx, f2, j, f15, false);
                }

                VertexConsumer vertexconsumer4 = immediate.getBuffer(FUNCTION_2.apply(IDENTIFIER_13));

                for (WorldParticles.Inner_pb worldparticles$inner_pb7 : this.list2) {
                    worldparticles$inner_pb7.priv_aako(vertexconsumer4, matrix4fx, vec3dx, f2, j, f15, true);
                }
            }

            if (this.links.getValue() && this.list2.size() > 1) {
                float f16 = this.linkDistance.getValue();
                float f17 = f16 * f16;
                int j1 = j >> 16 & 0xFF;
                int k1 = j >> 8 & 0xFF;
                int l1 = j & 0xFF;
                VertexConsumer vertexconsumer5 = immediate.getBuffer(RENDER_LAYER_2);
                int i2 = this.list2.size();
                if (this.floatValues.length < i2 * 3) {
                    this.floatValues = new float[i2 * 3];
                }

                float[] afloat = this.floatValues;

                for (int k = 0; k < i2; k++) {
                    WorldParticles.Inner_pb worldparticles$inner_pb2 = this.list2.get(k);
                    afloat[k * 3] = (float)(
                        MathHelper.lerp((double)f2, worldparticles$inner_pb2.doubleValue4, worldparticles$inner_pb2.doubleValue) - vec3dx.x
                    );
                    afloat[k * 3 + 1] = (float)(
                        MathHelper.lerp((double)f2, worldparticles$inner_pb2.doubleValue5, worldparticles$inner_pb2.doubleValue2) - vec3dx.y
                    );
                    afloat[k * 3 + 2] = (float)(
                        MathHelper.lerp((double)f2, worldparticles$inner_pb2.doubleValue6, worldparticles$inner_pb2.doubleValue3) - vec3dx.z
                    );
                }

                for (int j2 = 0; j2 < i2; j2++) {
                    WorldParticles.Inner_pb worldparticles$inner_pb8 = this.list2.get(j2);
                    float f5 = afloat[j2 * 3];
                    float f6 = afloat[j2 * 3 + 1];
                    float f7 = afloat[j2 * 3 + 2];

                    for (int l = j2 + 1; l < i2; l++) {
                        float f8 = afloat[l * 3];
                        float f9 = afloat[l * 3 + 1];
                        float f10 = afloat[l * 3 + 2];
                        float f11 = f5 - f8;
                        float f12 = f6 - f9;
                        float f13 = f7 - f10;
                        float f14 = f11 * f11 + f12 * f12 + f13 * f13;
                        if (!(f14 > f17)) {
                            WorldParticles.Inner_pb worldparticles$inner_pb3 = this.list2.get(l);
                            int i1 = (int)(90.0F * worldparticles$inner_pb8.floatValue3 * worldparticles$inner_pb3.floatValue3 * (1.0F - f14 / f17));
                            if (i1 > 2) {
                                vertexconsumer5.vertex(matrix4fx, f5, f6, f7).color(j1, k1, l1, i1);
                                vertexconsumer5.vertex(matrix4fx, f8, f9, f10).color(j1, k1, l1, i1);
                            }
                        }
                    }
                }
            }

            immediate.draw();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            Vec3d vec3dx = mc.player.getEntityPos();
            if (this.flag) {
                Vec3d vec3d1 = vec3dx.subtract(this.vec3d);
                if (vec3d1.lengthSquared() > 4096.0) {
                    this.list.clear();
                    this.vec3d2 = Vec3d.ZERO;
                    this.doubleValue = 0.0;
                } else {
                    this.vec3d2 = this.vec3d2.multiply(0.5).add(vec3d1.multiply(0.5));
                    this.doubleValue = this.vec3d2.length();
                }
            } else {
                this.flag = true;
                this.vec3d2 = Vec3d.ZERO;
                this.doubleValue = 0.0;
            }

            this.vec3d = vec3dx;
            double d5 = 28.0 + Math.min(this.doubleValue * 8.0, 14.0);
            this.doubleValue2 = this.doubleValue2 + (d5 - this.doubleValue2) * 0.15;
            double d0 = this.doubleValue2 + 14.0;
            double d1 = d0 * d0;
            double d2 = d0 + 18.0;
            double d3 = d2 * d2;
            long i = System.currentTimeMillis();
            Iterator iterator = this.list.iterator();

            while (iterator.hasNext()) {
                WorldParticles.Inner_pb worldparticles$inner_pb = (WorldParticles.Inner_pb)iterator.next();
                double d4 = worldparticles$inner_pb.priv_fko(vec3dx);
                if (d4 > d3) {
                    iterator.remove();
                } else {
                    if (!worldparticles$inner_pb.flag2 && d4 > d1) {
                        worldparticles$inner_pb.priv_uko(i);
                    }

                    worldparticles$inner_pb.priv_vko(i);
                    if (worldparticles$inner_pb.priv_gko()) {
                        iterator.remove();
                    }
                }
            }

            int k1 = this.cubeCount.getValue().intValue();
            int l1 = k1 - this.list.size();
            if (l1 > 0) {
                long j = (long)(this.lifeTime.getValue() * 1000.0F);
                Identifier identifier = this.mode.is("Random") ? null : this.priv_zkr(this.mode.getValue());
                int k = Math.min(l1, 96);
                int l = 0;
                int i1 = 0;
                int j1 = k * 8;

                while (l < k && i1 < j1) {
                    i1++;
                    WorldParticles.Inner_pb worldparticles$inner_pb1 = this.priv_dkr(vec3dx, j, identifier);
                    if (worldparticles$inner_pb1 != null) {
                        this.list.add(worldparticles$inner_pb1);
                        l++;
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_rkr();
    }

    private String priv_kkr() {
        boolean flagx = this.physics.getValue("Fly");
        boolean flag1 = this.physics.getValue("Fall");
        boolean flag2 = this.physics.getValue("Emerge");
        int i = (flagx ? 1 : 0) + (flag1 ? 1 : 0) + (flag2 ? 1 : 0);
        if (i == 0) {
            return "Fly";
        } else {
            int j = i == 1 ? 0 : ThreadLocalRandom.current().nextInt(i);
            if (flagx) {
                if (j == 0) {
                    return "Fly";
                }

                j--;
            }

            return flag1 && j == 0 ? "Fall" : "Emerge";
        }
    }

    private void priv_rkr() {
        this.list.clear();
        this.vec3d = Vec3d.ZERO;
        this.flag = false;
        this.vec3d2 = Vec3d.ZERO;
        this.doubleValue = 0.0;
        this.doubleValue2 = 28.0;
    }

    private WorldParticles.Inner_pb priv_dkr(Vec3d var1, long var2, Identifier var4) {
        double d0 = this.doubleValue2;
        double d1 = 2.0 + Math.sqrt(Math.random()) * Math.max(1.0, d0 - 2.0);
        double d2 = Math.random() * Math.PI * 2.0;
        double d3 = var1.x;
        double d4 = var1.y;
        double d5 = var1.z;
        double d6 = -2.5;
        double d7 = 11.0;
        if (this.doubleValue > 0.12 && Math.random() < 0.72) {
            double d8 = d0 * 0.75;
            double d9 = this.doubleValue * 10.0;
            double d10 = d9 > d8 ? d8 / d9 : 1.0;
            d3 += this.vec3d2.x * 10.0 * d10;
            d4 += this.vec3d2.y * 10.0 * d10;
            d5 += this.vec3d2.z * 10.0 * d10;
            if (this.doubleValue > 0.28) {
                d6 = Math.min(-2.5, -d0 * 0.35);
                d7 = Math.max(11.0, d0 * 0.4);
            }
        }

        double d14 = d3 + Math.cos(d2) * d1;
        double d15 = d5 + Math.sin(d2) * d1;
        double d16 = d4 + d6 + Math.random() * (d7 - d6);
        this.mutable.set(d14, d16, d15);
        if (mc.world.isChunkLoaded(this.mutable.getX() >> 4, this.mutable.getZ() >> 4)
            && !mc.world.getBlockState(this.mutable).isFullCube(mc.world, this.mutable)) {
            String s = this.priv_kkr();
            double d11;
            double d12;
            double d13;
            if ("Fall".equals(s)) {
                d11 = (Math.random() - 0.5) * 0.04;
                d12 = -0.04 - Math.random() * 0.06;
                d13 = (Math.random() - 0.5) * 0.04;
            } else if ("Emerge".equals(s)) {
                d11 = (Math.random() - 0.5) * 0.05;
                d12 = 0.04 + Math.random() * 0.08;
                d13 = (Math.random() - 0.5) * 0.05;
            } else {
                d11 = (Math.random() - 0.5) * 0.08;
                d12 = (Math.random() - 0.5) * 0.02;
                d13 = (Math.random() - 0.5) * 0.08;
            }

            return new WorldParticles.Inner_pb(d14, d16, d15, d11, d12, d13, var2, var4, s);
        } else {
            return null;
        }
    }

    private Identifier priv_zkr(String var1) {
        return switch (var1) {
            case "Crown" -> IDENTIFIER;
            case "Cube" -> IDENTIFIER_2;
            case "Heart" -> IDENTIFIER_4;
            case "Lightning" -> IDENTIFIER_5;
            case "Line" -> IDENTIFIER_6;
            case "Rhombus" -> IDENTIFIER_7;
            case "Snowflake" -> IDENTIFIER_8;
            case "Star" -> IDENTIFIER_9;
            case "Star 2" -> IDENTIFIER_10;
            case "Triangle" -> IDENTIFIER_11;
            case "Glow" -> IDENTIFIER_12;
            case "Dollar" -> IDENTIFIER_3;
            default -> null;
        };
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_pb {
        private double doubleValue;
        private double doubleValue2;
        private double doubleValue3;
        private double doubleValue4;
        private double doubleValue5;
        private double doubleValue6;
        private double doubleValue7;
        private double doubleValue8;
        private double doubleValue9;
        private final long longValue;
        private final long longValue2;
        private final float floatValue = (float)(Math.random() * 100.0);
        private final int intValue = WorldParticles.INT_VALUES[ThreadLocalRandom.current().nextInt(WorldParticles.INT_VALUES.length)];
        private final long longValue3 = System.currentTimeMillis();
        private final Identifier identifier;
        private final boolean flag;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4 = 1.0F;
        private long longValue4;
        private boolean flag2;
        private final String text;

        private Inner_pb(double var2, double var4, double var6, double var8, double var10, double var12, long var14, Identifier var16, String var17) {
            this.doubleValue = var2;
            this.doubleValue2 = var4;
            this.doubleValue3 = var6;
            this.doubleValue4 = var2;
            this.doubleValue5 = var4;
            this.doubleValue6 = var6;
            this.doubleValue7 = var8;
            this.doubleValue8 = var10;
            this.doubleValue9 = var12;
            this.longValue = System.currentTimeMillis();
            this.longValue2 = var14;
            this.flag = !WorldParticles.this.mode.is("3D Cubes");
            this.identifier = this.flag ? (var16 != null ? var16 : WorldParticles.this.priv_qkr()) : null;
            this.floatValue2 = 0.0F;
            this.text = var17;
        }

        private void priv_uko(long var1) {
            if (!this.flag2) {
                this.flag2 = true;
                this.longValue4 = var1;
            }
        }

        private void priv_vko(long var1) {
            this.doubleValue4 = this.doubleValue;
            this.doubleValue5 = this.doubleValue2;
            this.doubleValue6 = this.doubleValue3;
            double d0 = this.doubleValue7 * this.doubleValue7 + this.doubleValue8 * this.doubleValue8 + this.doubleValue9 * this.doubleValue9;
            if (d0 > 1.0E-4) {
                if (this.priv_oko(this.doubleValue + this.doubleValue7, this.doubleValue2, this.doubleValue3)) {
                    this.doubleValue7 *= -0.8;
                } else {
                    this.doubleValue = this.doubleValue + this.doubleValue7;
                }

                if (this.priv_oko(this.doubleValue, this.doubleValue2 + this.doubleValue8, this.doubleValue3)) {
                    this.doubleValue8 *= -0.8;
                } else {
                    this.doubleValue2 = this.doubleValue2 + this.doubleValue8;
                }

                if (this.priv_oko(this.doubleValue, this.doubleValue2, this.doubleValue3 + this.doubleValue9)) {
                    this.doubleValue9 *= -0.8;
                } else {
                    this.doubleValue3 = this.doubleValue3 + this.doubleValue9;
                }
            } else {
                this.doubleValue = this.doubleValue + this.doubleValue7;
                this.doubleValue2 = this.doubleValue2 + this.doubleValue8;
                this.doubleValue3 = this.doubleValue3 + this.doubleValue9;
            }

            if ("Fall".equals(this.text)) {
                this.doubleValue7 *= 0.98;
                this.doubleValue9 *= 0.98;
                this.doubleValue8 -= 0.0015;
            } else if ("Emerge".equals(this.text)) {
                this.doubleValue7 *= 0.96;
                this.doubleValue9 *= 0.96;
                this.doubleValue8 *= 0.93;
            } else {
                this.doubleValue7 *= 0.99;
                this.doubleValue8 *= 0.99;
                this.doubleValue9 *= 0.99;
            }

            if (!this.flag2 && var1 - this.longValue > this.longValue2) {
                this.priv_uko(var1);
            }

            if (this.flag2) {
                float f = MathHelper.clamp((float)(var1 - this.longValue4) / 380.0F, 0.0F, 1.0F);
                this.floatValue2 = 1.0F - WorldParticles.priv_skr(f);
            } else {
                this.floatValue2 = WorldParticles.priv_skr(MathHelper.clamp((float)(var1 - this.longValue) / 420.0F, 0.0F, 1.0F));
            }
        }

        private boolean priv_oko(double var1, double var3, double var5) {
            if (IMinecraft.mc.world == null) {
                return false;
            } else {
                WorldParticles.this.mutable.set(var1, var3, var5);
                return IMinecraft.mc.world.getBlockState(WorldParticles.this.mutable).isFullCube(IMinecraft.mc.world, WorldParticles.this.mutable);
            }
        }

        private static int priv_akp(int var0, int var1, int var2, float var3) {
            return MathHelper.clamp((int)((float)var0 * var3), 0, 255) << 16
                | MathHelper.clamp((int)((float)var1 * var3), 0, 255) << 8
                | MathHelper.clamp((int)((float)var2 * var3), 0, 255);
        }

        private void priv_tkp(
            VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10, int var11, int var12
        ) {
            var1.vertex(var2, var3, var4, var5).color(var9, var10, var11, var12);
            var1.vertex(var2, var6, var7, var8).color(var9, var10, var11, var12);
        }

        private void priv_yko(VertexConsumer var1, Matrix4f var2, Vec3d var3, float var4, int var5, float var6) {
            float f = this.floatValue3;
            if (!(f <= 0.0F)) {
                int i = this.priv_pko(var5);
                int j = i >> 16 & 0xFF;
                int k = i >> 8 & 0xFF;
                int l = i & 0xFF;
                int i1 = i >> 24 & 0xFF;
                int j1 = (int)((float)i1 * f * 0.28F);
                int k1 = ColorUtil.overCol((i1 & 0xFF) << 24 | j << 16 | k << 8 | l, -1, 0.35F) & 16777215;
                int l1 = k1 >> 16 & 0xFF;
                int i2 = k1 >> 8 & 0xFF;
                int j2 = k1 & 0xFF;
                float f1 = (float)(MathHelper.lerp((double)var4, this.doubleValue4, this.doubleValue) - var3.x);
                float f2 = (float)(MathHelper.lerp((double)var4, this.doubleValue5, this.doubleValue2) - var3.y);
                float f3 = (float)(MathHelper.lerp((double)var4, this.doubleValue6, this.doubleValue3) - var3.z);
                Matrix4f matrix4f = WorldParticles.this.matrix4f
                    .set(var2)
                    .translate(f1, f2, f3)
                    .rotateY((float)Math.toRadians((double)(var6 + this.floatValue)))
                    .rotateX((float)Math.toRadians((double)(var6 * 0.5F)));
                float f4 = WorldParticles.this.size.getValue() * 0.5F * this.floatValue4;
                this.priv_bkp(var1, matrix4f, l1, i2, j2, j1, f4);
            }
        }

        private void priv_aako(VertexConsumer var1, Matrix4f var2, Vec3d var3, float var4, int var5, float var6, boolean var7) {
            float f = this.floatValue3;
            if (!(f <= 0.0F)) {
                int i = (int)((var7 ? 170.0F : 105.0F) * f);
                if (i > 0) {
                    int j = this.priv_pko(var5);
                    int k = j >> 16 & 0xFF;
                    int l = j >> 8 & 0xFF;
                    int i1 = j & 0xFF;
                    float f1 = WorldParticles.this.size.getValue() * 0.5F * this.floatValue4;
                    float f2 = this.flag ? f1 * var6 * (var7 ? 0.2F : 0.5F) : f1 * var6 / (var7 ? 3.0F : 1.0F);
                    Vector3f vector3f = this.priv_lko(var2, var3, var4);
                    this.priv_mko(var1, vector3f.x, vector3f.y, vector3f.z, WorldParticles.this.vector3f, WorldParticles.this.vector3f2, f2 / 2.0F, k, l, i1, i);
                }
            }
        }

        private boolean priv_gko() {
            return this.flag2 && this.floatValue2 <= 0.0F;
        }

        private double priv_fko(Vec3d var1) {
            double d0 = this.doubleValue - var1.x;
            double d1 = this.doubleValue2 - var1.y;
            double d2 = this.doubleValue3 - var1.z;
            return d0 * d0 + d1 * d1 + d2 * d2;
        }

        private void priv_bkp(VertexConsumer var1, Matrix4f var2, int var3, int var4, int var5, int var6, float var7) {
            if (var6 > 0) {
                float f = var7 / 2.0F;
                this.priv_tkp(var1, var2, -f, -f, -f, f, -f, -f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, f, -f, -f, f, -f, f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, f, -f, f, -f, -f, f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, -f, -f, f, -f, -f, -f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, -f, f, -f, f, f, -f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, f, f, -f, f, f, f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, f, f, f, -f, f, f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, -f, f, f, -f, f, -f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, -f, -f, -f, -f, f, -f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, f, -f, -f, f, f, -f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, f, -f, f, f, f, f, var3, var4, var5, var6);
                this.priv_tkp(var1, var2, -f, -f, f, -f, f, f, var3, var4, var5, var6);
            }
        }

        private Vector3f priv_lko(Matrix4f var1, Vec3d var2, float var3) {
            return var1.transformPosition(
                (float)(MathHelper.lerp((double)var3, this.doubleValue4, this.doubleValue) - var2.x),
                (float)(MathHelper.lerp((double)var3, this.doubleValue5, this.doubleValue2) - var2.y),
                (float)(MathHelper.lerp((double)var3, this.doubleValue6, this.doubleValue3) - var2.z),
                WorldParticles.this.vector3f6
            );
        }

        private void priv_mko(
            VertexConsumer var1, float var2, float var3, float var4, Vector3f var5, Vector3f var6, float var7, int var8, int var9, int var10, int var11
        ) {
            float f = var5.x * var7;
            float f1 = var5.y * var7;
            float f2 = var5.z * var7;
            float f3 = var6.x * var7;
            float f4 = var6.y * var7;
            float f5 = var6.z * var7;
            var1.vertex(var2 - f - f3, var3 - f1 - f4, var4 - f2 - f5).texture(0.0F, 0.0F).color(var8, var9, var10, var11);
            var1.vertex(var2 - f + f3, var3 - f1 + f4, var4 - f2 + f5).texture(0.0F, 1.0F).color(var8, var9, var10, var11);
            var1.vertex(var2 + f + f3, var3 + f1 + f4, var4 + f2 + f5).texture(1.0F, 1.0F).color(var8, var9, var10, var11);
            var1.vertex(var2 + f - f3, var3 + f1 - f4, var4 + f2 - f5).texture(1.0F, 0.0F).color(var8, var9, var10, var11);
        }

        private void priv_wko(VertexConsumer var1, Matrix4f var2, Vec3d var3, float var4, int var5) {
            float f = this.floatValue3;
            if (!(f <= 0.0F)) {
                int i = this.priv_pko(var5);
                int j = i >> 24 & 0xFF;
                int k = i >> 16 & 0xFF;
                int l = i >> 8 & 0xFF;
                int i1 = i & 0xFF;
                Vector3f vector3f = this.priv_lko(var2, var3, var4);
                float f1 = WorldParticles.this.size.getValue() * 0.5F / 2.0F * this.floatValue4;
                this.priv_mko(var1, vector3f.x, vector3f.y, vector3f.z, WorldParticles.this.vector3f3, WorldParticles.this.vector3f4, f1, k, l, i1, j);
                if (WorldParticles.this.whiteCenter.getValue()) {
                    this.priv_mko(
                        var1,
                        vector3f.x + WorldParticles.this.vector3f5.x * 0.001F,
                        vector3f.y + WorldParticles.this.vector3f5.y * 0.001F,
                        vector3f.z + WorldParticles.this.vector3f5.z * 0.001F,
                        WorldParticles.this.vector3f3,
                        WorldParticles.this.vector3f4,
                        f1 * 0.5F,
                        255,
                        255,
                        255,
                        (int)(200.0F * f)
                    );
                }
            }
        }

        private void priv_bbko(VertexConsumer var1, Matrix4f var2, int var3, int var4, int var5, int var6, float var7) {
            float f = var7 / 2.0F;
            int i = priv_akp(var3, var4, var5, 1.0F);
            int j = priv_akp(var3, var4, var5, 0.55F);
            int k = priv_akp(var3, var4, var5, 0.82F);
            int l = priv_akp(var3, var4, var5, 0.68F);
            int i1 = i >> 16 & 0xFF;
            int j1 = i >> 8 & 0xFF;
            int k1 = i & 0xFF;
            int l1 = j >> 16 & 0xFF;
            int i2 = j >> 8 & 0xFF;
            int j2 = j & 0xFF;
            int k2 = k >> 16 & 0xFF;
            int l2 = k >> 8 & 0xFF;
            int i3 = k & 0xFF;
            int j3 = l >> 16 & 0xFF;
            int k3 = l >> 8 & 0xFF;
            int l3 = l & 0xFF;
            var1.vertex(var2, -f, f, -f).color(i1, j1, k1, var6);
            var1.vertex(var2, -f, f, f).color(i1, j1, k1, var6);
            var1.vertex(var2, f, f, f).color(i1, j1, k1, var6);
            var1.vertex(var2, f, f, -f).color(i1, j1, k1, var6);
            var1.vertex(var2, -f, -f, -f).color(l1, i2, j2, var6);
            var1.vertex(var2, f, -f, -f).color(l1, i2, j2, var6);
            var1.vertex(var2, f, -f, f).color(l1, i2, j2, var6);
            var1.vertex(var2, -f, -f, f).color(l1, i2, j2, var6);
            var1.vertex(var2, -f, f, f).color(k2, l2, i3, var6);
            var1.vertex(var2, -f, -f, f).color(k2, l2, i3, var6);
            var1.vertex(var2, f, -f, f).color(k2, l2, i3, var6);
            var1.vertex(var2, f, f, f).color(k2, l2, i3, var6);
            var1.vertex(var2, -f, f, -f).color(k2, l2, i3, var6);
            var1.vertex(var2, f, f, -f).color(k2, l2, i3, var6);
            var1.vertex(var2, f, -f, -f).color(k2, l2, i3, var6);
            var1.vertex(var2, -f, -f, -f).color(k2, l2, i3, var6);
            var1.vertex(var2, -f, f, -f).color(j3, k3, l3, var6);
            var1.vertex(var2, -f, -f, -f).color(j3, k3, l3, var6);
            var1.vertex(var2, -f, -f, f).color(j3, k3, l3, var6);
            var1.vertex(var2, -f, f, f).color(j3, k3, l3, var6);
            var1.vertex(var2, f, f, -f).color(j3, k3, l3, var6);
            var1.vertex(var2, f, f, f).color(j3, k3, l3, var6);
            var1.vertex(var2, f, -f, f).color(j3, k3, l3, var6);
            var1.vertex(var2, f, -f, -f).color(j3, k3, l3, var6);
        }

        private void priv_nko(VertexConsumer var1, Matrix4f var2, Vec3d var3, float var4, int var5, float var6) {
            float f = this.floatValue3;
            if (!(f <= 0.0F)) {
                int i = this.priv_pko(var5);
                int j = i >> 16 & 0xFF;
                int k = i >> 8 & 0xFF;
                int l = i & 0xFF;
                int i1 = i >> 24 & 0xFF;
                int j1 = (int)((float)i1 * f * 0.2F);
                float f1 = (float)(MathHelper.lerp((double)var4, this.doubleValue4, this.doubleValue) - var3.x);
                float f2 = (float)(MathHelper.lerp((double)var4, this.doubleValue5, this.doubleValue2) - var3.y);
                float f3 = (float)(MathHelper.lerp((double)var4, this.doubleValue6, this.doubleValue3) - var3.z);
                Matrix4f matrix4f = WorldParticles.this.matrix4f
                    .set(var2)
                    .translate(f1, f2, f3)
                    .rotateY((float)Math.toRadians((double)(var6 + this.floatValue)))
                    .rotateX((float)Math.toRadians((double)(var6 * 0.5F)));
                float f4 = WorldParticles.this.size.getValue() * 0.5F * this.floatValue4;
                this.priv_bbko(var1, matrix4f, j, k, l, j1, f4);
            }
        }

        private int priv_pko(int var1) {
            int i = WorldParticles.this.randomColor.getValue() ? this.intValue : var1;
            if (WorldParticles.this.whiteOnSpawn.getValue() && !this.flag2) {
                long j = WorldParticles.this.longValue - this.longValue3;
                if (j < 600L) {
                    float f = (float)j / 600.0F;
                    int k = i >> 16 & 0xFF;
                    int l = i >> 8 & 0xFF;
                    int i1 = i & 0xFF;
                    int j1 = (int)(255.0F + (float)(k - 255) * f);
                    int k1 = (int)(255.0F + (float)(l - 255) * f);
                    int l1 = (int)(255.0F + (float)(i1 - 255) * f);
                    i = j1 << 16 | k1 << 8 | l1;
                }
            }

            return i & 16777215 | MathHelper.clamp((int)(this.floatValue3 * 255.0F), 0, 255) << 24;
        }
    }
}
