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
    private static final double DOUBLE_VALUE_142 = 2.0;
    private static final double DOUBLE_VALUE_143 = 28.0;
    private static final double DOUBLE_VALUE_144 = 14.0;
    private static final double DOUBLE_VALUE_145 = -2.5;
    private static final double DOUBLE_VALUE_146 = 11.0;
    private static final double DOUBLE_VALUE_147 = 14.0;
    private static final double DOUBLE_VALUE_148 = 18.0;
    private static final double DOUBLE_VALUE_149 = 4096.0;
    private static final double DOUBLE_VALUE_150 = 10.0;
    private static final float FLOAT_VALUE_162 = 420.0F;
    private static final float FLOAT_VALUE_163 = 380.0F;
    private static final long LONG_VALUE_59 = 600L;
    private static final int INT_VALUE_199 = 96;
    private static final int INT_VALUE_200 = 8;
    private static final Identifier CROWN = Identifier.of("client", "textures/worldparticles/crown.png");
    private static final Identifier CUBEBLAST1 = Identifier.of("client", "textures/worldparticles/cubeblast1.png");
    private static final Identifier DOLLAR_3 = Identifier.of("client", "textures/worldparticles/dollar.png");
    private static final Identifier HEART_4 = Identifier.of("client", "textures/worldparticles/heart.png");
    private static final Identifier LIGHTNING = Identifier.of("client", "textures/worldparticles/lightning.png");
    private static final Identifier LINE = Identifier.of("client", "textures/worldparticles/line.png");
    private static final Identifier RHOMBUS = Identifier.of("client", "textures/worldparticles/rhombus.png");
    private static final Identifier SNOWFLAKE_4 = Identifier.of("client", "textures/worldparticles/snowflake.png");
    private static final Identifier STAR_4 = Identifier.of("client", "textures/worldparticles/star.png");
    private static final Identifier STAR1 = Identifier.of("client", "textures/worldparticles/star1.png");
    private static final Identifier TRIANGLE = Identifier.of("client", "textures/worldparticles/triangle.png");
    private static final Identifier GLOW_9 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier DASHBLOOMSAMPLE = Identifier.of("client", "textures/worldparticles/dashbloomsample.png");
    private static final RenderPipeline RENDER_PIPELINE_52 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world_particles_texture"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final BlendFunction BLEND_FUNCTION_3 = new BlendFunction(
        SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE
    );
    private static final RenderPipeline RENDER_PIPELINE_53 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world_particles_glow"))
            .withFragmentShader(Identifier.of("client", "core/world_particles_glow"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BLEND_FUNCTION_3)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_54 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world_particles_quads"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_55 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world_particles_lines"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_46 = RenderLayer.of(
        "world_particles_quads", RenderSetup.builder(RENDER_PIPELINE_54).expectedBufferSize(65536).build()
    );
    private static final RenderLayer RENDER_LAYER_47 = RenderLayer.of(
        "world_particles_lines", RenderSetup.builder(RENDER_PIPELINE_55).expectedBufferSize(65536).build()
    );
    private static final Function<Identifier, RenderLayer> FUNCTION_7 = Util.memoize(
        id -> RenderLayer.of(
                "world_particles_texture",
                RenderSetup.builder(RENDER_PIPELINE_52).texture("Sampler0", id).translucent().expectedBufferSize(65536).build()
            )
    );
    private static final Function<Identifier, RenderLayer> FUNCTION_8 = Util.memoize(
        id -> RenderLayer.of(
                "world_particles_glow", RenderSetup.builder(RENDER_PIPELINE_53).texture("Sampler0", id).expectedBufferSize(65536).build()
            )
    );
    private final List<WorldParticles.Inner_pb> list50 = new ArrayList<>();
    private final BufferAllocator bufferAllocator50 = new BufferAllocator(1048576);
    private final Mutable mutable3 = new Mutable();
    private Vec3d zero10 = Vec3d.ZERO;
    private boolean flag144;
    private Vec3d zero11 = Vec3d.ZERO;
    private double zeroLength;
    private double doubleValue38 = 28.0;
    private final Matrix4f matrix4f8 = new Matrix4f();
    private final Vector3f vector3f17 = new Vector3f();
    private final Vector3f vector3f18 = new Vector3f();
    private final Vector3f vector3f19 = new Vector3f();
    private final Vector3f vector3f20 = new Vector3f();
    private final Vector3f vector3f21 = new Vector3f();
    private final Vector3f vector3f22 = new Vector3f();
    private final List<WorldParticles.Inner_pb> list51 = new ArrayList<>();
    private final List<WorldParticles.Inner_pb> list52 = new ArrayList<>();
    private final Map<Identifier, List<WorldParticles.Inner_pb>> map40 = new HashMap<>();
    private long lastTime62;
    private float[] floatValues28 = new float[0];
    private int intValue121;
    private static final Identifier[] IDENTIFIERS = new Identifier[]{
        CROWN,
        CUBEBLAST1,
        HEART_4,
        LIGHTNING,
        LINE,
        RHOMBUS,
        SNOWFLAKE_4,
        STAR_4,
        STAR1,
        TRIANGLE,
        GLOW_9,
        DOLLAR_3
    };
    private static final int[] INT_VALUES_8 = new int[]{-65536, -33024, -256, -16711936, -16711681, -16776961, -7667457, -65281, -60269, -1, -16711809, -40121};

    public static WorldParticles get() {
        return Modules.get(WorldParticles.class);
    }

    private Identifier nextTexture() {
        Identifier identifier = IDENTIFIERS[this.intValue121 % IDENTIFIERS.length];
        this.intValue121 = (this.intValue121 + 1) % IDENTIFIERS.length;
        return identifier;
    }

    private static float easeInOutQuad(float var0) {
        return var0 < 0.5F ? 2.0F * var0 * var0 : 1.0F - (float)Math.pow(-2.0 * (double)var0 + 2.0, 2.0) / 2.0F;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (!this.list50.isEmpty() && mc.world != null) {
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            float yaw = mc.gameRenderer.getCamera().getYaw();
            float pitch = mc.gameRenderer.getCamera().getPitch();
            float tickDelta = renderEvent.getTickDelta();
            long now = System.currentTimeMillis();
            float f3 = (float)(now % 9000L) / 9000.0F * 360.0F;
            String colorMode = this.colorMode.getValue();

            int j = switch (colorMode) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.cubeColor.getValue();
                default -> ColorUtil.getClientColor1(1);
            };
            float glowSize = this.glowSize.getValue();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator50);
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            Matrix4f matrix = this.matrix4f8.set(positionMatrix).rotateY((float)Math.toRadians((double)(-yaw))).rotateX((float)Math.toRadians((double)pitch));
            matrix.transformDirection(1.0F, 0.0F, 0.0F, this.vector3f17);
            matrix.transformDirection(0.0F, 1.0F, 0.0F, this.vector3f18);
            matrix.rotateZ((float)Math.toRadians((double)f3));
            matrix.transformDirection(1.0F, 0.0F, 0.0F, this.vector3f19);
            matrix.transformDirection(0.0F, 1.0F, 0.0F, this.vector3f20);
            matrix.transformDirection(0.0F, 0.0F, 1.0F, this.vector3f21);
            this.lastTime62 = now;
            this.list51.clear();

            for (List list : this.map40.values()) {
                list.clear();
            }

            this.list52.clear();
            double d4 = this.doubleValue38 + 4.0;
            double d0 = Math.max(6.0, 12.0);
            double d1 = (this.doubleValue38 + 14.0 + 18.0) * (this.doubleValue38 + 14.0 + 18.0);

            for (WorldParticles.Inner_pb inner : this.list50) {
                double d2 = inner.distanceSquared(cameraPos);
                if (!(d2 >= d1)) {
                    double length = Math.sqrt(d2);
                    float inverseClamped = length <= d4 ? 1.0F : 1.0F - MathHelper.clamp((float)((length - d4) / d0), 0.0F, 1.0F);
                    inner.floatValue3 = inner.floatValue2 * inverseClamped;
                    if (!(inner.floatValue3 <= 0.004F)) {
                        inner.floatValue4 = 1.0F + (float)Math.min(length / 26.0, 1.0) * 0.9F;
                        this.list51.add(inner);
                        if (inner.flag) {
                            List<WorldParticles.Inner_pb> object = this.map40.get(inner.identifier);
                            if (object == null) {
                                object = new ArrayList<>();
                                this.map40.put(inner.identifier, object);
                            }

                            object.add(inner);
                        } else {
                            this.list52.add(inner);
                        }
                    }
                }
            }

            for (Entry entry : this.map40.entrySet()) {
                if (!((List)entry.getValue()).isEmpty()) {
                    boolean flagx = ((Identifier)entry.getKey()).equals(GLOW_9);
                    VertexConsumer buffer = consumers.getBuffer(
                        flagx ? FUNCTION_8.apply((Identifier)entry.getKey()) : FUNCTION_7.apply((Identifier)entry.getKey())
                    );

                    for (WorldParticles.Inner_pb inner : (List<WorldParticles.Inner_pb>)entry.getValue()) {
                        inner.renderTexture(buffer, positionMatrix, cameraPos, tickDelta, j);
                    }
                }
            }

            if (!this.list52.isEmpty()) {
                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_46);

                for (WorldParticles.Inner_pb inner : this.list52) {
                    inner.renderOutlinedCube(buffer, positionMatrix, cameraPos, tickDelta, j, f3);
                }

                VertexConsumer buffer2 = consumers.getBuffer(RENDER_LAYER_47);

                for (WorldParticles.Inner_pb inner : this.list52) {
                    inner.renderCube(buffer2, positionMatrix, cameraPos, tickDelta, j, f3);
                }
            }

            if (!this.list51.isEmpty()) {
                VertexConsumer buffer = consumers.getBuffer(FUNCTION_8.apply(GLOW_9));

                for (WorldParticles.Inner_pb inner : this.list51) {
                    inner.renderGlow(buffer, positionMatrix, cameraPos, tickDelta, j, glowSize, false);
                }

                VertexConsumer buffer2 = consumers.getBuffer(FUNCTION_8.apply(DASHBLOOMSAMPLE));

                for (WorldParticles.Inner_pb inner : this.list51) {
                    inner.renderGlow(buffer2, positionMatrix, cameraPos, tickDelta, j, glowSize, true);
                }
            }

            if (this.links.getValue() && this.list51.size() > 1) {
                float linkDistance = this.linkDistance.getValue();
                float f17 = linkDistance * linkDistance;
                int j1 = j >> 16 & 0xFF;
                int k1 = j >> 8 & 0xFF;
                int l1 = j & 0xFF;
                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_47);
                int i2 = this.list51.size();
                if (this.floatValues28.length < i2 * 3) {
                    this.floatValues28 = new float[i2 * 3];
                }

                float[] afloat = this.floatValues28;

                for (int k = 0; k < i2; k++) {
                    WorldParticles.Inner_pb inner = this.list51.get(k);
                    afloat[k * 3] = (float)(
                        MathHelper.lerp((double)tickDelta, inner.doubleValue4, inner.doubleValue) - cameraPos.x
                    );
                    afloat[k * 3 + 1] = (float)(
                        MathHelper.lerp((double)tickDelta, inner.doubleValue5, inner.doubleValue2) - cameraPos.y
                    );
                    afloat[k * 3 + 2] = (float)(
                        MathHelper.lerp((double)tickDelta, inner.doubleValue6, inner.doubleValue3) - cameraPos.z
                    );
                }

                for (int j2 = 0; j2 < i2; j2++) {
                    WorldParticles.Inner_pb inner = this.list51.get(j2);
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
                            WorldParticles.Inner_pb inner2 = this.list51.get(l);
                            int i1 = (int)(90.0F * inner.floatValue3 * inner2.floatValue3 * (1.0F - f14 / f17));
                            if (i1 > 2) {
                                buffer.vertex(positionMatrix, f5, f6, f7).color(j1, k1, l1, i1);
                                buffer.vertex(positionMatrix, f8, f9, f10).color(j1, k1, l1, i1);
                            }
                        }
                    }
                }
            }

            consumers.draw();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            Vec3d entityPos = mc.player.getEntityPos();
            if (this.flag144) {
                Vec3d vec = entityPos.subtract(this.zero10);
                if (vec.lengthSquared() > 4096.0) {
                    this.list50.clear();
                    this.zero11 = Vec3d.ZERO;
                    this.zeroLength = 0.0;
                } else {
                    this.zero11 = this.zero11.multiply(0.5).add(vec.multiply(0.5));
                    this.zeroLength = this.zero11.length();
                }
            } else {
                this.flag144 = true;
                this.zero11 = Vec3d.ZERO;
                this.zeroLength = 0.0;
            }

            this.zero10 = entityPos;
            double d5 = 28.0 + Math.min(this.zeroLength * 8.0, 14.0);
            this.doubleValue38 = this.doubleValue38 + (d5 - this.doubleValue38) * 0.15;
            double d0 = this.doubleValue38 + 14.0;
            double d1 = d0 * d0;
            double d2 = d0 + 18.0;
            double d3 = d2 * d2;
            long now = System.currentTimeMillis();
            Iterator iterator = this.list50.iterator();

            while (iterator.hasNext()) {
                WorldParticles.Inner_pb inner = (WorldParticles.Inner_pb)iterator.next();
                double d4 = inner.distanceSquared(entityPos);
                if (d4 > d3) {
                    iterator.remove();
                } else {
                    if (!inner.flag2 && d4 > d1) {
                        inner.startFading(now);
                    }

                    inner.tick(now);
                    if (inner.isDead()) {
                        iterator.remove();
                    }
                }
            }

            int cubeCount = this.cubeCount.getValue().intValue();
            int l1 = cubeCount - this.list50.size();
            if (l1 > 0) {
                long j = (long)(this.lifeTime.getValue() * 1000.0F);
                Identifier id = this.mode.is("Random") ? null : this.textureFor(this.mode.getValue());
                int k = Math.min(l1, 96);
                int l = 0;
                int i1 = 0;
                int j1 = k * 8;

                while (l < k && i1 < j1) {
                    i1++;
                    WorldParticles.Inner_pb particle = this.createParticle(entityPos, j, id);
                    if (particle != null) {
                        this.list50.add(particle);
                        l++;
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }

    private String randomPhysics() {
        boolean fly = this.physics.getValue("Fly");
        boolean fall = this.physics.getValue("Fall");
        boolean emerge = this.physics.getValue("Emerge");
        int i = (fly ? 1 : 0) + (fall ? 1 : 0) + (emerge ? 1 : 0);
        if (i == 0) {
            return "Fly";
        } else {
            int j = i == 1 ? 0 : ThreadLocalRandom.current().nextInt(i);
            if (fly) {
                if (j == 0) {
                    return "Fly";
                }

                j--;
            }

            return fall && j == 0 ? "Fall" : "Emerge";
        }
    }

    private void resetState() {
        this.list50.clear();
        this.zero10 = Vec3d.ZERO;
        this.flag144 = false;
        this.zero11 = Vec3d.ZERO;
        this.zeroLength = 0.0;
        this.doubleValue38 = 28.0;
    }

    private WorldParticles.Inner_pb createParticle(Vec3d entityPos, long var2, Identifier id) {
        double d0 = this.doubleValue38;
        double d1 = 2.0 + Math.sqrt(Math.random()) * Math.max(1.0, d0 - 2.0);
        double d2 = Math.random() * Math.PI * 2.0;
        double x = entityPos.x;
        double y = entityPos.y;
        double z = entityPos.z;
        double d6 = -2.5;
        double d7 = 11.0;
        if (this.zeroLength > 0.12 && Math.random() < 0.72) {
            double d8 = d0 * 0.75;
            double d9 = this.zeroLength * 10.0;
            double d10 = d9 > d8 ? d8 / d9 : 1.0;
            x += this.zero11.x * 10.0 * d10;
            y += this.zero11.y * 10.0 * d10;
            z += this.zero11.z * 10.0 * d10;
            if (this.zeroLength > 0.28) {
                d6 = Math.min(-2.5, -d0 * 0.35);
                d7 = Math.max(11.0, d0 * 0.4);
            }
        }

        double d14 = x + Math.cos(d2) * d1;
        double d15 = z + Math.sin(d2) * d1;
        double d16 = y + d6 + Math.random() * (d7 - d6);
        this.mutable3.set(d14, d16, d15);
        if (mc.world.isChunkLoaded(this.mutable3.getX() >> 4, this.mutable3.getZ() >> 4)
            && !mc.world.getBlockState(this.mutable3).isFullCube(mc.world, this.mutable3)) {
            String randomPhysics = this.randomPhysics();
            double d11;
            double d12;
            double d13;
            if ("Fall".equals(randomPhysics)) {
                d11 = (Math.random() - 0.5) * 0.04;
                d12 = -0.04 - Math.random() * 0.06;
                d13 = (Math.random() - 0.5) * 0.04;
            } else if ("Emerge".equals(randomPhysics)) {
                d11 = (Math.random() - 0.5) * 0.05;
                d12 = 0.04 + Math.random() * 0.08;
                d13 = (Math.random() - 0.5) * 0.05;
            } else {
                d11 = (Math.random() - 0.5) * 0.08;
                d12 = (Math.random() - 0.5) * 0.02;
                d13 = (Math.random() - 0.5) * 0.08;
            }

            return new WorldParticles.Inner_pb(d14, d16, d15, d11, d12, d13, var2, id, randomPhysics);
        } else {
            return null;
        }
    }

    private Identifier textureFor(String mode) {
        return switch (mode) {
            case "Crown" -> CROWN;
            case "Cube" -> CUBEBLAST1;
            case "Heart" -> HEART_4;
            case "Lightning" -> LIGHTNING;
            case "Line" -> LINE;
            case "Rhombus" -> RHOMBUS;
            case "Snowflake" -> SNOWFLAKE_4;
            case "Star" -> STAR_4;
            case "Star 2" -> STAR1;
            case "Triangle" -> TRIANGLE;
            case "Glow" -> GLOW_9;
            case "Dollar" -> DOLLAR_3;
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
        private final long lastTime;
        private final long longValue2;
        private final float floatValue = (float)(Math.random() * 100.0);
        private final int intValue = WorldParticles.INT_VALUES_8[ThreadLocalRandom.current().nextInt(WorldParticles.INT_VALUES_8.length)];
        private final long lastTime2 = System.currentTimeMillis();
        private final Identifier identifier;
        private final boolean flag;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4 = 1.0F;
        private long lastTime3;
        private boolean flag2;
        private final String text;

        private Inner_pb(double var2, double var4, double var6, double var8, double var10, double var12, long var14, Identifier id, String text) {
            this.doubleValue = var2;
            this.doubleValue2 = var4;
            this.doubleValue3 = var6;
            this.doubleValue4 = var2;
            this.doubleValue5 = var4;
            this.doubleValue6 = var6;
            this.doubleValue7 = var8;
            this.doubleValue8 = var10;
            this.doubleValue9 = var12;
            this.lastTime = System.currentTimeMillis();
            this.longValue2 = var14;
            this.flag = !WorldParticles.this.mode.is("3D Cubes");
            this.identifier = this.flag ? (id != null ? id : WorldParticles.this.nextTexture()) : null;
            this.floatValue2 = 0.0F;
            this.text = text;
        }

        private void startFading(long lastTime) {
            if (!this.flag2) {
                this.flag2 = true;
                this.lastTime3 = lastTime;
            }
        }

        private void tick(long lastTime) {
            this.doubleValue4 = this.doubleValue;
            this.doubleValue5 = this.doubleValue2;
            this.doubleValue6 = this.doubleValue3;
            double d0 = this.doubleValue7 * this.doubleValue7 + this.doubleValue8 * this.doubleValue8 + this.doubleValue9 * this.doubleValue9;
            if (d0 > 1.0E-4) {
                if (this.isSolid(this.doubleValue + this.doubleValue7, this.doubleValue2, this.doubleValue3)) {
                    this.doubleValue7 *= -0.8;
                } else {
                    this.doubleValue = this.doubleValue + this.doubleValue7;
                }

                if (this.isSolid(this.doubleValue, this.doubleValue2 + this.doubleValue8, this.doubleValue3)) {
                    this.doubleValue8 *= -0.8;
                } else {
                    this.doubleValue2 = this.doubleValue2 + this.doubleValue8;
                }

                if (this.isSolid(this.doubleValue, this.doubleValue2, this.doubleValue3 + this.doubleValue9)) {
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

            if (!this.flag2 && lastTime - this.lastTime > this.longValue2) {
                this.startFading(lastTime);
            }

            if (this.flag2) {
                float clamped = MathHelper.clamp((float)(lastTime - this.lastTime3) / 380.0F, 0.0F, 1.0F);
                this.floatValue2 = 1.0F - WorldParticles.easeInOutQuad(clamped);
            } else {
                this.floatValue2 = WorldParticles.easeInOutQuad(MathHelper.clamp((float)(lastTime - this.lastTime) / 420.0F, 0.0F, 1.0F));
            }
        }

        private boolean isSolid(double var1, double var3, double var5) {
            if (IMinecraft.mc.world == null) {
                return false;
            } else {
                WorldParticles.this.mutable3.set(var1, var3, var5);
                return IMinecraft.mc.world.getBlockState(WorldParticles.this.mutable3).isFullCube(IMinecraft.mc.world, WorldParticles.this.mutable3);
            }
        }

        private static int scaleColor(int var0, int var1, int var2, float var3) {
            return MathHelper.clamp((int)((float)var0 * var3), 0, 255) << 16
                | MathHelper.clamp((int)((float)var1 * var3), 0, 255) << 8
                | MathHelper.clamp((int)((float)var2 * var3), 0, 255);
        }

        private void putQuad(
            VertexConsumer buffer, Matrix4f matrix, float var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10, int var11, int var12
        ) {
            buffer.vertex(matrix, var3, var4, var5).color(var9, var10, var11, var12);
            buffer.vertex(matrix, var6, var7, var8).color(var9, var10, var11, var12);
        }

        private void renderCube(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, float tickDelta, int var5, float var6) {
            float f = this.floatValue3;
            if (!(f <= 0.0F)) {
                int i = this.particleColor(var5);
                int j = i >> 16 & 0xFF;
                int k = i >> 8 & 0xFF;
                int l = i & 0xFF;
                int i1 = i >> 24 & 0xFF;
                int j1 = (int)((float)i1 * f * 0.28F);
                int k1 = ColorUtil.overCol((i1 & 0xFF) << 24 | j << 16 | k << 8 | l, -1, 0.35F) & 16777215;
                int l1 = k1 >> 16 & 0xFF;
                int i2 = k1 >> 8 & 0xFF;
                int j2 = k1 & 0xFF;
                float f1 = (float)(MathHelper.lerp((double)tickDelta, this.doubleValue4, this.doubleValue) - cameraPos.x);
                float f2 = (float)(MathHelper.lerp((double)tickDelta, this.doubleValue5, this.doubleValue2) - cameraPos.y);
                float f3 = (float)(MathHelper.lerp((double)tickDelta, this.doubleValue6, this.doubleValue3) - cameraPos.z);
                Matrix4f matrix = WorldParticles.this.matrix4f8
                    .set(positionMatrix)
                    .translate(f1, f2, f3)
                    .rotateY((float)Math.toRadians((double)(var6 + this.floatValue)))
                    .rotateX((float)Math.toRadians((double)(var6 * 0.5F)));
                float f4 = WorldParticles.this.size.getValue() * 0.5F * this.floatValue4;
                this.drawCubeEdges(buffer, matrix, l1, i2, j2, j1, f4);
            }
        }

        private void renderGlow(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, float tickDelta, int var5, float glowSize, boolean var7) {
            float f = this.floatValue3;
            if (!(f <= 0.0F)) {
                int i = (int)((var7 ? 170.0F : 105.0F) * f);
                if (i > 0) {
                    int j = this.particleColor(var5);
                    int k = j >> 16 & 0xFF;
                    int l = j >> 8 & 0xFF;
                    int i1 = j & 0xFF;
                    float f1 = WorldParticles.this.size.getValue() * 0.5F * this.floatValue4;
                    float f2 = this.flag ? f1 * glowSize * (var7 ? 0.2F : 0.5F) : f1 * glowSize / (var7 ? 3.0F : 1.0F);
                    Vector3f vector3f = this.cameraRelativePosition(positionMatrix, cameraPos, tickDelta);
                    this.putBillboard(buffer, vector3f.x, vector3f.y, vector3f.z, WorldParticles.this.vector3f17, WorldParticles.this.vector3f18, f2 / 2.0F, k, l, i1, i);
                }
            }
        }

        private boolean isDead() {
            return this.flag2 && this.floatValue2 <= 0.0F;
        }

        private double distanceSquared(Vec3d entityPos) {
            double d0 = this.doubleValue - entityPos.x;
            double d1 = this.doubleValue2 - entityPos.y;
            double d2 = this.doubleValue3 - entityPos.z;
            return d0 * d0 + d1 * d1 + d2 * d2;
        }

        private void drawCubeEdges(VertexConsumer buffer, Matrix4f matrix, int var3, int var4, int var5, int var6, float var7) {
            if (var6 > 0) {
                float f = var7 / 2.0F;
                this.putQuad(buffer, matrix, -f, -f, -f, f, -f, -f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, f, -f, -f, f, -f, f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, f, -f, f, -f, -f, f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, -f, -f, f, -f, -f, -f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, -f, f, -f, f, f, -f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, f, f, -f, f, f, f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, f, f, f, -f, f, f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, -f, f, f, -f, f, -f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, -f, -f, -f, -f, f, -f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, f, -f, -f, f, f, -f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, f, -f, f, f, f, f, var3, var4, var5, var6);
                this.putQuad(buffer, matrix, -f, -f, f, -f, f, f, var3, var4, var5, var6);
            }
        }

        private Vector3f cameraRelativePosition(Matrix4f positionMatrix, Vec3d cameraPos, float tickDelta) {
            return positionMatrix.transformPosition(
                (float)(MathHelper.lerp((double)tickDelta, this.doubleValue4, this.doubleValue) - cameraPos.x),
                (float)(MathHelper.lerp((double)tickDelta, this.doubleValue5, this.doubleValue2) - cameraPos.y),
                (float)(MathHelper.lerp((double)tickDelta, this.doubleValue6, this.doubleValue3) - cameraPos.z),
                WorldParticles.this.vector3f22
            );
        }

        private void putBillboard(
            VertexConsumer buffer, float x, float y, float z, Vector3f vector3f, Vector3f vector3f2, float var7, int var8, int var9, int var10, int var11
        ) {
            float f = vector3f.x * var7;
            float f1 = vector3f.y * var7;
            float f2 = vector3f.z * var7;
            float f3 = vector3f2.x * var7;
            float f4 = vector3f2.y * var7;
            float f5 = vector3f2.z * var7;
            buffer.vertex(x - f - f3, y - f1 - f4, z - f2 - f5).texture(0.0F, 0.0F).color(var8, var9, var10, var11);
            buffer.vertex(x - f + f3, y - f1 + f4, z - f2 + f5).texture(0.0F, 1.0F).color(var8, var9, var10, var11);
            buffer.vertex(x + f + f3, y + f1 + f4, z + f2 + f5).texture(1.0F, 1.0F).color(var8, var9, var10, var11);
            buffer.vertex(x + f - f3, y + f1 - f4, z + f2 - f5).texture(1.0F, 0.0F).color(var8, var9, var10, var11);
        }

        private void renderTexture(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, float tickDelta, int var5) {
            float f = this.floatValue3;
            if (!(f <= 0.0F)) {
                int i = this.particleColor(var5);
                int j = i >> 24 & 0xFF;
                int k = i >> 16 & 0xFF;
                int l = i >> 8 & 0xFF;
                int i1 = i & 0xFF;
                Vector3f vector3f = this.cameraRelativePosition(positionMatrix, cameraPos, tickDelta);
                float f1 = WorldParticles.this.size.getValue() * 0.5F / 2.0F * this.floatValue4;
                this.putBillboard(buffer, vector3f.x, vector3f.y, vector3f.z, WorldParticles.this.vector3f19, WorldParticles.this.vector3f20, f1, k, l, i1, j);
                if (WorldParticles.this.whiteCenter.getValue()) {
                    this.putBillboard(
                        buffer,
                        vector3f.x + WorldParticles.this.vector3f21.x * 0.001F,
                        vector3f.y + WorldParticles.this.vector3f21.y * 0.001F,
                        vector3f.z + WorldParticles.this.vector3f21.z * 0.001F,
                        WorldParticles.this.vector3f19,
                        WorldParticles.this.vector3f20,
                        f1 * 0.5F,
                        255,
                        255,
                        255,
                        (int)(200.0F * f)
                    );
                }
            }
        }

        private void drawCubeFaces(VertexConsumer buffer, Matrix4f matrix, int var3, int var4, int var5, int var6, float var7) {
            float f = var7 / 2.0F;
            int i = scaleColor(var3, var4, var5, 1.0F);
            int j = scaleColor(var3, var4, var5, 0.55F);
            int k = scaleColor(var3, var4, var5, 0.82F);
            int l = scaleColor(var3, var4, var5, 0.68F);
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
            buffer.vertex(matrix, -f, f, -f).color(i1, j1, k1, var6);
            buffer.vertex(matrix, -f, f, f).color(i1, j1, k1, var6);
            buffer.vertex(matrix, f, f, f).color(i1, j1, k1, var6);
            buffer.vertex(matrix, f, f, -f).color(i1, j1, k1, var6);
            buffer.vertex(matrix, -f, -f, -f).color(l1, i2, j2, var6);
            buffer.vertex(matrix, f, -f, -f).color(l1, i2, j2, var6);
            buffer.vertex(matrix, f, -f, f).color(l1, i2, j2, var6);
            buffer.vertex(matrix, -f, -f, f).color(l1, i2, j2, var6);
            buffer.vertex(matrix, -f, f, f).color(k2, l2, i3, var6);
            buffer.vertex(matrix, -f, -f, f).color(k2, l2, i3, var6);
            buffer.vertex(matrix, f, -f, f).color(k2, l2, i3, var6);
            buffer.vertex(matrix, f, f, f).color(k2, l2, i3, var6);
            buffer.vertex(matrix, -f, f, -f).color(k2, l2, i3, var6);
            buffer.vertex(matrix, f, f, -f).color(k2, l2, i3, var6);
            buffer.vertex(matrix, f, -f, -f).color(k2, l2, i3, var6);
            buffer.vertex(matrix, -f, -f, -f).color(k2, l2, i3, var6);
            buffer.vertex(matrix, -f, f, -f).color(j3, k3, l3, var6);
            buffer.vertex(matrix, -f, -f, -f).color(j3, k3, l3, var6);
            buffer.vertex(matrix, -f, -f, f).color(j3, k3, l3, var6);
            buffer.vertex(matrix, -f, f, f).color(j3, k3, l3, var6);
            buffer.vertex(matrix, f, f, -f).color(j3, k3, l3, var6);
            buffer.vertex(matrix, f, f, f).color(j3, k3, l3, var6);
            buffer.vertex(matrix, f, -f, f).color(j3, k3, l3, var6);
            buffer.vertex(matrix, f, -f, -f).color(j3, k3, l3, var6);
        }

        private void renderOutlinedCube(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, float tickDelta, int var5, float var6) {
            float f = this.floatValue3;
            if (!(f <= 0.0F)) {
                int i = this.particleColor(var5);
                int j = i >> 16 & 0xFF;
                int k = i >> 8 & 0xFF;
                int l = i & 0xFF;
                int i1 = i >> 24 & 0xFF;
                int j1 = (int)((float)i1 * f * 0.2F);
                float f1 = (float)(MathHelper.lerp((double)tickDelta, this.doubleValue4, this.doubleValue) - cameraPos.x);
                float f2 = (float)(MathHelper.lerp((double)tickDelta, this.doubleValue5, this.doubleValue2) - cameraPos.y);
                float f3 = (float)(MathHelper.lerp((double)tickDelta, this.doubleValue6, this.doubleValue3) - cameraPos.z);
                Matrix4f matrix = WorldParticles.this.matrix4f8
                    .set(positionMatrix)
                    .translate(f1, f2, f3)
                    .rotateY((float)Math.toRadians((double)(var6 + this.floatValue)))
                    .rotateX((float)Math.toRadians((double)(var6 * 0.5F)));
                float f4 = WorldParticles.this.size.getValue() * 0.5F * this.floatValue4;
                this.drawCubeFaces(buffer, matrix, j, k, l, j1, f4);
            }
        }

        private int particleColor(int var1) {
            int i = WorldParticles.this.randomColor.getValue() ? this.intValue : var1;
            if (WorldParticles.this.whiteOnSpawn.getValue() && !this.flag2) {
                long deltaLastTime = WorldParticles.this.lastTime62 - this.lastTime2;
                if (deltaLastTime < 600L) {
                    float f = (float)deltaLastTime / 600.0F;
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
