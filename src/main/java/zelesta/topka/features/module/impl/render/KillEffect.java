package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Vector4f;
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
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.CameraPositionEvent;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.RotationEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.ShockwavePipeline;
import zelesta.topka.other.utils.render.shader.ScanWorldEffect;

@ModuleInfo(
    name = "Kill Effect",
    desc = "Custom kill effects",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class KillEffect extends Module {
    public ModeSetting trigger = new ModeSetting(this, "Trigger", "My kills", "All deaths");
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", true);
    private final BooleanSetting self = new BooleanSetting("Self", false);
    public MultiModeSetting showOn = new MultiModeSetting(this, "Show on", this.players, this.mobs, this.self).setVisible(() -> this.trigger.is("All deaths"));
    public ModeSetting effect = new ModeSetting(
            this, "Effect", "Ashes", "Soul", "Collapse", "Coins", "Black Hole", "Lightning", "Sky Beam", "Shockwave", "Scan", "Assassin"
        )
        .alias("Disintegrate", "Ashes")
        .alias("Soul Burst", "Soul")
        .alias("Ghost", "Soul")
        .alias("Singularity", "Black Hole")
        .alias("Execution", "Sky Beam")
        .alias("Distortion", "Shockwave")
        .alias("Frag", "Shockwave");
    public ModeSetting typeColor = new ModeSetting(this, "Color mode", "Theme", "Rainbow", "Custom", "Gradient");
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.typeColor.is("Rainbow"));
    public ColorSetting tintColor = new ColorSetting(this, "Color", -16711681).setVisible(() -> this.typeColor.is("Custom") || this.typeColor.is("Gradient"));
    public ColorSetting tintColor2 = new ColorSetting(this, "Color 2", -8758017).setVisible(() -> this.typeColor.is("Gradient"));
    public NumberSetting duration = new NumberSetting(this, "Duration", 2.2F, 0.5F, 6.0F, 0.1F)
        .setVisible(() -> this.particles() && !this.effect.is("Coins") || this.effect.is("Sky Beam") || this.effect.is("Shockwave"));
    public NumberSetting density = new NumberSetting(this, "Density", 1.0F, 0.3F, 3.0F, 0.05F).setVisible(() -> this.dotted() || this.effect.is("Coins"));
    public NumberSetting power = new NumberSetting(this, "Power", 1.0F, 0.2F, 3.0F, 0.05F)
        .setVisible(() -> this.particles() || this.effect.is("Sky Beam") || this.effect.is("Shockwave"));
    public NumberSetting particleSize = new NumberSetting(this, "Particle size", 1.0F, 0.4F, 3.0F, 0.05F).setVisible(this::dotted);
    public NumberSetting hold = new NumberSetting(this, "Silhouette hold", 0.15F, 0.0F, 0.6F, 0.01F).setVisible(this::dotted);
    public ModeSetting collapseWave = new ModeSetting(this, "Collapse wave", "Bottom up", "Top down", "All at once")
        .setVisible(() -> this.effect.is("Collapse"));
    public NumberSetting cubeSize = new NumberSetting(this, "Cube size", 1.0F, 0.5F, 2.0F, 0.05F).setVisible(() -> this.effect.is("Collapse"));
    public BooleanSetting distortionChroma = new BooleanSetting(this, "Chromatic edge", true).setVisible(() -> this.effect.is("Shockwave"));
    public BooleanSetting glow = new BooleanSetting(this, "Glow", true).setVisible(() -> this.dotted() || this.effect.is("Soul"));
    public BooleanSetting hideBody = new BooleanSetting(this, "Hide body", true).setVisible(this::particles);
    public BooleanSetting throughWalls = new BooleanSetting(this, "Through walls", false)
        .setVisible(() -> this.dotted() || this.effect.is("Soul") || this.effect.is("Lightning") || this.effect.is("Sky Beam"));
    public BooleanSetting cinematicCamera = new BooleanSetting(this, "Cinematic camera", true).setVisible(() -> this.effect.is("Assassin"));
    public BooleanSetting assassinBlood = new BooleanSetting(this, "Show blood", true).setVisible(() -> this.effect.is("Assassin"));
    public NumberSetting boltSize = new NumberSetting(this, "Bolt size", 1.0F, 0.5F, 2.5F, 0.1F).setVisible(() -> this.effect.is("Lightning"));
    public ColorSetting bloodColor = new ColorSetting(this, "Blood color", -7732477).setVisible(() -> this.effect.is("Assassin"));
    public BooleanSetting bloodEffectColor = new BooleanSetting(this, "Use effect color", false).setVisible(() -> this.effect.is("Assassin"));
    public NumberSetting bloodFade = new NumberSetting(this, "Blood fade", 6.0F, 1.0F, 30.0F, 0.5F).setVisible(() -> this.effect.is("Assassin"));
    public ModeSetting killSound = new ModeSetting(
        this,
        "Kill sound",
        "None",
        "Explosion",
        "Crit",
        "Totem",
        "Level Up",
        "Pling",
        "Amethyst",
        "Wool",
        "Challenge",
        "Beacon",
        "Bell",
        "Sculk",
        "Lightning",
        "Toast"
    );
    public NumberSetting soundVolume = new NumberSetting(this, "Sound volume", 1.0F, 0.1F, 2.0F, 0.05F).setVisible(() -> !this.killSound.is("None"));
    public NumberSetting soundPitch = new NumberSetting(this, "Sound pitch", 1.0F, 0.5F, 2.0F, 0.05F).setVisible(() -> !this.killSound.is("None"));
    public BooleanSetting spikes = new BooleanSetting(this, "Spikes", false);
    public BooleanSetting killZoom = new BooleanSetting(this, "Zoom", false);
    public BooleanSetting killShake = new BooleanSetting(this, "Camera shake", false);
    private static final Identifier KILLSPIKES = Identifier.of("client", "textures/effects/killspikes.png");
    private static final byte FIELD = 3;
    private static final long LONG_VALUE_36 = 6500L;
    private static final long LONG_VALUE_37 = 750L;
    private static final int INT_VALUE_134 = 900;
    private static final int INT_VALUE_135 = 700;
    private static final int INT_VALUE_136 = 6;
    private static final int INT_VALUE_137 = 14;
    private static final int INT_VALUE_138 = 120;
    private static final double DOUBLE_VALUE_112 = 9216.0;
    private static final double DOUBLE_VALUE_113 = 0.045;
    private static final double DOUBLE_VALUE_114 = 0.985;
    private final List<KillEffect.Data_ln> list29 = new ArrayList<>();
    private final BloomParticles bloomParticles = new BloomParticles(this);
    private final ShockwavePipeline shockwavePipeline2 = new ShockwavePipeline();
    private final BufferAllocator bufferAllocator29 = new BufferAllocator(32768);
    private final BufferAllocator bufferAllocator30 = new BufferAllocator(65536);
    private final List<KillEffect.AddBloodDrop> list30 = new ArrayList<>();
    private final List<KillEffect.Inner_ni> list31 = new ArrayList<>();
    private int intValue115;
    private final Queue<EntityStatusS2CPacket> queue10 = new ConcurrentLinkedQueue<>();
    private LivingEntity target6;
    private KillEffect.Data_mm dataMm;
    private int id = -1;
    private long lastTime38;
    private int id3 = -1;
    private long lastTime39;
    private long lastTime40;
    private KillCam killCam;
    private final KillCubes killCubes = new KillCubes(this);
    private static final RenderPipeline RENDER_PIPELINE_20 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/kill_effect_fx"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    public static final RenderLayer FX_LAYER = RenderLayer.of(
        "kill_effect_fx", RenderSetup.builder(RENDER_PIPELINE_20).expectedBufferSize(32768).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_21 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/kill_effect_blood"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_15 = RenderLayer.of(
        "kill_effect_blood", RenderSetup.builder(RENDER_PIPELINE_21).expectedBufferSize(65536).build()
    );

    public boolean particles() {
        String effect = this.effect.getValue();

        return switch (effect) {
            case "Ashes", "Soul", "Collapse", "Coins", "Black Hole" -> true;
            default -> false;
        };
    }

    public static KillEffect get() {
        return Modules.get(KillEffect.class);
    }

    @Subscribe
    public void onCameraPosition(CameraPositionEvent cameraPositionEvent) {
        if (this.killCam != null) {
            this.killCam.applyCamera(cameraPositionEvent);
        }
    }

    public boolean dotted() {
        return this.effect.is("Ashes") || this.effect.is("Black Hole");
    }

    private boolean isValidVictim(LivingEntity entity) {
        if (entity instanceof ArmorStandEntity) {
            return false;
        } else if (entity == mc.player) {
            return this.showOn.getValue("Self");
        } else {
            return entity instanceof PlayerEntity ? this.showOn.getValue("Players") : this.showOn.getValue("Mobs");
        }
    }

    private void renderExplosion(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, KillEffect.Inner_ni inner, float var5, long elapsed) {
        if (!(inner.pos.squaredDistanceTo(cameraPos) > 9216.0) && !(var5 >= 1.0F)) {
            float f = 1.0F - (float)Math.pow((double)(1.0F - Math.min(1.0F, (float)elapsed / 260.0F)), 3.0);
            float f1 = 1.0F - smoothStep((var5 - 0.7F) / 0.3F);
            float f2 = smoothStep(var5 / 0.8F);
            if (!(f1 <= 0.01F)) {
                float f3 = inner.radius * (0.35F + 0.65F * f);
                int color = scaleColor(inner.color, inner.light * (1.0F - 0.45F * f2));
                int color2 = ColorUtil.reAlphaInt(scaleColor(color, 0.72F), Math.round(235.0F * f1));
                int color3 = ColorUtil.reAlphaInt(color, Math.round(205.0F * f1));
                int color4 = ColorUtil.reAlphaInt(color, 0);
                Vec3d vec = new Vec3d(inner.pos.x, inner.pos.y + 0.006 + (double)((float)inner.layer * 4.0E-4F), inner.pos.z);
                float[] afloat = new float[14];

                for (int i1 = 0; i1 < 14; i1++) {
                    afloat[i1] = f3 * (0.72F + randomFromSeed(inner.seed, i1) * 0.5F);
                }

                for (int k1 = 0; k1 < 14; k1++) {
                    int j1 = (k1 + 1) % 14;
                    double d0 = (double)k1 * Math.PI * 2.0 / 14.0;
                    double d1 = (double)j1 * Math.PI * 2.0 / 14.0;
                    Vec3d vec2 = vec.add(Math.cos(d0) * (double)afloat[k1], 0.0, Math.sin(d0) * (double)afloat[k1]);
                    Vec3d vec3 = vec.add(Math.cos(d1) * (double)afloat[j1], 0.0, Math.sin(d1) * (double)afloat[j1]);
                    Vec3d vec4 = vec.add(Math.cos(d0) * (double)afloat[k1] * 1.18, 0.0, Math.sin(d0) * (double)afloat[k1] * 1.18);
                    Vec3d vec5 = vec.add(Math.cos(d1) * (double)afloat[j1] * 1.18, 0.0, Math.sin(d1) * (double)afloat[j1] * 1.18);
                    putVertex(buffer, positionMatrix, cameraPos, vec, color2);
                    putVertex(buffer, positionMatrix, cameraPos, vec2, color3);
                    putVertex(buffer, positionMatrix, cameraPos, vec3, color3);
                    putVertex(buffer, positionMatrix, cameraPos, vec3, color3);
                    putVertex(buffer, positionMatrix, cameraPos, vec2, color3);
                    putVertex(buffer, positionMatrix, cameraPos, vec4, color4);
                    putVertex(buffer, positionMatrix, cameraPos, vec5, color4);
                    putVertex(buffer, positionMatrix, cameraPos, vec3, color3);
                }
            }
        }
    }

    private void triggerEffect(LivingEntity entity, boolean var2) {
        long lastTime = System.currentTimeMillis();
        if (entity.getId() == this.id && lastTime - this.lastTime38 <= 6500L && (this.id3 != entity.getId() || lastTime - this.lastTime39 >= 750L)) {
            KillEffect.Data_mm data = var2 && this.dataMm != null ? this.dataMm : this.captureTarget(entity);
            this.startEffect(data, entity);
            this.playKillSound(data);
            this.id3 = entity.getId();
            this.lastTime39 = lastTime;
            this.lastTime40 = lastTime;
            this.target6 = null;
            this.dataMm = null;
        }
    }

    private void drawBloodDrop(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, KillEffect.AddBloodDrop addBloodDrop, float tickDelta) {
        Vec3d vec = new Vec3d(
            MathHelper.lerp((double)tickDelta, addBloodDrop.prev.x, addBloodDrop.pos.x),
            MathHelper.lerp((double)tickDelta, addBloodDrop.prev.y, addBloodDrop.pos.y),
            MathHelper.lerp((double)tickDelta, addBloodDrop.prev.z, addBloodDrop.pos.z)
        );
        if (!(vec.squaredDistanceTo(cameraPos) > 9216.0)) {
            double velLength = addBloodDrop.vel.length();
            Vec3d vec2 = velLength > 1.0E-4 ? addBloodDrop.vel.multiply(1.0 / velLength) : new Vec3d(0.0, -1.0, 0.0);
            float halfSize = addBloodDrop.size * 0.5F;
            float f1 = halfSize * 0.9F;
            float f2 = halfSize * (1.6F + (float)Math.min(velLength, 0.9) * 5.5F);
            Vec3d vec3 = Math.abs(vec2.y) > 0.95 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
            Vec3d cross = vec2.crossProduct(vec3).normalize();
            Vec3d cross2 = vec2.crossProduct(cross).normalize();
            Vec3d vec4 = vec.add(vec2.multiply((double)f1));
            Vec3d vec5 = vec.subtract(vec2.multiply((double)f2));
            Vec3d vec6 = vec.add(vec2.multiply((double)(f1 * 0.15F)));
            Vec3d[] vecs = new Vec3d[6];
            Vec3d[] vecs2 = new Vec3d[6];

            for (int i = 0; i < 6; i++) {
                double d1 = (double)i * Math.PI * 2.0 / 6.0;
                Vec3d vec7 = cross.multiply(Math.cos(d1)).add(cross2.multiply(Math.sin(d1)));
                vecs2[i] = vec7;
                vecs[i] = vec6.add(vec7.multiply((double)halfSize));
            }

            for (int l = 0; l < 6; l++) {
                int i1 = (l + 1) % 6;
                Vec3d vec7 = vecs2[l].add(vecs2[i1]).normalize();
                int color = shadeColor(addBloodDrop.color, vec7.add(vec2.multiply(0.6)).normalize(), addBloodDrop.light, true);
                int color2 = shadeColor(addBloodDrop.color, vec7.add(vec2.multiply(-0.3)).normalize(), addBloodDrop.light, false);
                int color3 = ColorUtil.reAlphaInt(scaleColor(color2, 0.8F), 150);
                putVertex(buffer, positionMatrix, cameraPos, vec4, color);
                putVertex(buffer, positionMatrix, cameraPos, vecs[l], color);
                putVertex(buffer, positionMatrix, cameraPos, vecs[i1], color);
                putVertex(buffer, positionMatrix, cameraPos, vecs[i1], color);
                putVertex(buffer, positionMatrix, cameraPos, vecs[l], color2);
                putVertex(buffer, positionMatrix, cameraPos, vec5, color3);
                putVertex(buffer, positionMatrix, cameraPos, vecs[i1], color2);
                putVertex(buffer, positionMatrix, cameraPos, vecs[i1], color2);
            }
        }
    }

    private void renderBlood(RenderEvent renderEvent, long now) {
        long i = (long)(this.bloodFade.getValue() * 1000.0F);
        if (i > 0L) {
            float tickDelta = MathHelper.clamp(renderEvent.getTickDelta(), 0.0F, 1.0F);
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator30);
            VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_15);

            for (KillEffect.Inner_ni inner : this.list31) {
                this.renderExplosion(
                    buffer,
                    positionMatrix,
                    cameraPos,
                    inner,
                    (float)(now - inner.start) / (float)i,
                    now - inner.start
                );
            }

            for (KillEffect.AddBloodDrop addBloodDrop : this.list30) {
                this.drawBloodDrop(buffer, positionMatrix, cameraPos, addBloodDrop, tickDelta);
            }

            consumers.draw();
        }
    }

    private void startScan(KillEffect.Data_mm data) {
        int color = this.getColor();
        int j = color >> 16 & 0xFF;
        int k = color >> 8 & 0xFF;
        int l = color & 0xFF;
        ScanWorldEffect scanWorldEffect = ScanWorldEffect.getInstance();
        scanWorldEffect.setDuration(1.6F);
        scanWorldEffect.setWidth(0.35F);
        scanWorldEffect.setMaxRadius(12.0F);
        scanWorldEffect.setOuterColor(new Color(j, k, l, 90));
        scanWorldEffect.setMidColor(new Color(j, k, l, 90));
        scanWorldEffect.setInnerColor(new Color(j, k, l, 180));
        scanWorldEffect.setScanlineColor(new Color(j, k, l, 90));
        scanWorldEffect.startScan(data.pos());
    }

    private static void putVertex(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, Vec3d vec, int color) {
        buffer.vertex(
                positionMatrix, (float)(vec.x - cameraPos.x), (float)(vec.y - cameraPos.y), (float)(vec.z - cameraPos.z)
            )
            .color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >>> 24 & 0xFF);
    }

    private void tickBlood() {
        if (mc.world == null || mc.player == null) {
            this.list30.clear();
            this.list31.clear();
        } else if (!this.list30.isEmpty() || !this.list31.isEmpty()) {
            long now = System.currentTimeMillis();
            long j = (long)(this.bloodFade.getValue() * 1000.0F);
            this.list31.removeIf(inner -> now - inner.start > j);
            ArrayList<KillEffect.AddBloodDrop> list = null;
            Iterator iterator = this.list30.iterator();

            while (iterator.hasNext()) {
                KillEffect.AddBloodDrop addBloodDrop = (KillEffect.AddBloodDrop)iterator.next();
                addBloodDrop.prev = addBloodDrop.pos;
                addBloodDrop.age++;
                if (addBloodDrop.age > 120) {
                    iterator.remove();
                } else {
                    Vec3d vel = new Vec3d(
                        addBloodDrop.vel.x * 0.985,
                        (addBloodDrop.vel.y - 0.045) * 0.985,
                        addBloodDrop.vel.z * 0.985
                    );
                    Vec3d pos = addBloodDrop.pos.add(vel);
                    BlockHitResult hit = mc.world
                        .raycast(new RaycastContext(addBloodDrop.pos, pos, ShapeType.COLLIDER, FluidHandling.ANY, mc.player));
                    if (hit != null && hit.getType() == Type.BLOCK) {
                        Direction side = hit.getSide();
                        Vec3d pos2 = hit.getPos();
                        if (side != Direction.UP) {
                            if (side == Direction.DOWN) {
                                vel = new Vec3d(vel.x * 0.4, -Math.abs(vel.y) * 0.1, vel.z * 0.4);
                            } else {
                                double d2 = side.getAxis() == Axis.X ? -vel.x * 0.12 : vel.x * 0.3;
                                double d3 = side.getAxis() == Axis.Z ? -vel.z * 0.12 : vel.z * 0.3;
                                vel = new Vec3d(d2, Math.min(vel.y, 0.0) * 0.5, d3);
                            }

                            addBloodDrop.pos = pos2.add(
                                new Vec3d((double)side.getOffsetX(), (double)side.getOffsetY(), (double)side.getOffsetZ())
                                    .multiply(0.01)
                            );
                            addBloodDrop.vel = vel;
                        } else {
                            float velLength = (float)vel.length();
                            float radius = addBloodDrop.size * (2.2F + Math.min(velLength, 0.8F) * 4.0F);
                            this.list31
                                .add(
                                    new KillEffect.Inner_ni(
                                        pos2,
                                        radius,
                                        addBloodDrop.color,
                                        now,
                                        ThreadLocalRandom.current().nextLong(),
                                        this.lightFactor(pos2),
                                        this.intValue115++ % 40
                                    )
                                );

                            while (this.list31.size() > 700) {
                                this.list31.remove(0);
                            }

                            if (addBloodDrop.size > 0.055F * addBloodDrop.scaleRef && velLength > 0.25F && !addBloodDrop.child) {
                                if (list == null) {
                                    list = new ArrayList<>();
                                }

                                ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
                                int k = 2 + threadLocalRandom.nextInt(3);

                                for (int l = 0; l < k; l++) {
                                    double d0 = threadLocalRandom.nextDouble() * Math.PI * 2.0;
                                    double d1 = 0.03 + threadLocalRandom.nextDouble() * 0.07;
                                    KillEffect.AddBloodDrop addBloodDrop2 = new KillEffect.AddBloodDrop(
                                        pos2.add(0.0, 0.02, 0.0),
                                        new Vec3d(
                                            Math.cos(d0) * d1 + vel.x * 0.25,
                                            0.05 + threadLocalRandom.nextDouble() * 0.08,
                                            Math.sin(d0) * d1 + vel.z * 0.25
                                        ),
                                        addBloodDrop.size * 0.35F,
                                        addBloodDrop.color
                                    );
                                    addBloodDrop2.child = true;
                                    list.add(addBloodDrop2);
                                }
                            }

                            iterator.remove();
                        }
                    } else {
                        addBloodDrop.pos = pos;
                        addBloodDrop.vel = vel;
                        if ((addBloodDrop.age & 3) == 0) {
                            addBloodDrop.light = this.lightFactor(pos);
                        }
                    }
                }
            }

            if (list != null) {
                for (KillEffect.AddBloodDrop addBloodDrop : list) {
                    this.addBloodDrop(addBloodDrop.pos, addBloodDrop.vel, addBloodDrop.size, addBloodDrop.color);
                }
            }
        }
    }

    private void renderShaderEffects(RenderEvent renderEvent, long now) {
        long i = (long)(this.duration.getValue() * 1000.0F);
        this.list29.removeIf(data -> now - data.start() > i);
        if (!this.list29.isEmpty() && mc.getFramebuffer() != null) {
            int textureWidth = mc.getFramebuffer().textureWidth;
            int textureHeight = mc.getFramebuffer().textureHeight;
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f matrix = new Matrix4f(renderEvent.getProjectionMatrix()).mul(renderEvent.getMatrixStack().peek().getPositionMatrix());
            ArrayList list = new ArrayList();

            for (KillEffect.Data_ln data : this.list29) {
                float f = (float)(now - data.start()) / (float)i;
                Vector4f vector4f = new Vector4f(
                    (float)(data.pos().x - cameraPos.x),
                    (float)(data.pos().y - cameraPos.y),
                    (float)(data.pos().z - cameraPos.z),
                    1.0F
                );
                matrix.transform(vector4f);
                if (!(vector4f.w <= 0.05F)) {
                    float originX = (vector4f.x / vector4f.w * 0.5F + 0.5F) * (float)textureWidth;
                    float originY = (vector4f.y / vector4f.w * 0.5F + 0.5F) * (float)textureHeight;
                    float f3 = 1.0F - (1.0F - f) * (1.0F - f);
                    float f4 = (1.0F - f) * (1.0F - f);
                    float clamped = MathHelper.clamp(6.0F / vector4f.w, 0.25F, 1.5F);
                    float radius = f3 * (float)Math.max(textureWidth, textureHeight) * 0.45F * clamped;
                    float thickness = (40.0F + 60.0F * (1.0F - f)) * clamped * ((float)textureHeight / 1080.0F + 0.25F);
                    float strength = 18.0F * this.power.getValue() * f4;
                    float chroma = this.distortionChroma.getValue() ? 1.6F * f4 : 0.0F;
                    list.add(new ShockwavePipeline.Data_kb(originX, originY, radius, thickness, strength, chroma));
                }
            }

            if (!list.isEmpty()) {
                this.shockwavePipeline2.draw(list);
            }
        }
    }

    private static int shadeColor(int color, Vec3d vec, float light, boolean var3) {
        double d0 = Math.max(0.0, vec.x * 0.35 + vec.y * 0.85 + vec.z * 0.25);
        float f = (float)(0.45 + 0.75 * d0) * light;
        int from = scaleColor(color, f);
        if (var3 && d0 > 0.8) {
            from = ColorUtil.interpolateColor(from, from & 0xFF000000 | 16751258, (float)((d0 - 0.8) / 0.2) * 0.45F * light);
        }

        return from;
    }

    private static float randomFromSeed(long seed, int var2) {
        long i = seed + -7046029254386353131L * (long)(var2 + 1);
        i = (i ^ i >>> 30) * -4658895280553007687L;
        i = (i ^ i >>> 27) * -7723592293110705685L;
        return (float)((i ^ i >>> 31) >>> 40) / 1.6777215E7F;
    }

    private void closeKillCam() {
        if (this.killCam != null) {
            this.killCam.close();
            this.killCam = null;
        }
    }

    private void resetState() {
        this.bloomParticles.clear();
        this.list29.clear();
        this.list30.clear();
        this.list31.clear();
        this.target6 = null;
        this.dataMm = null;
        this.id = -1;
        this.id3 = -1;
        this.lastTime40 = 0L;
        this.closeKillCam();
        this.killCubes.clear();
    }

    private void processDeathPackets() {
        EntityStatusS2CPacket entityStatusS2CPacket;
        while ((entityStatusS2CPacket = this.queue10.poll()) != null) {
            Entity entity = entityStatusS2CPacket.getEntity(mc.world);
            if (entity instanceof LivingEntity) {
                LivingEntity entity2 = (LivingEntity)entity;
                if (this.trigger.is("All deaths")) {
                    if (this.isValidVictim(entity2)) {
                        this.playDeathEffect(entity2);
                    }
                } else if (entity2 != mc.player) {
                    this.triggerEffect(entity2, false);
                }
            }
        }
    }

    private void playDeathEffect(LivingEntity entity) {
        if ((!this.particles() || !this.killCubes.isCaptured(entity)) && (!this.effect.is("Assassin") || entity.getId() == this.id)) {
            KillEffect.Data_mm data = this.captureTarget(entity);
            this.startEffect(data, entity);
            this.playKillSound(data);
            this.lastTime40 = System.currentTimeMillis();
        }
    }

    private float lightFactor(Vec3d pos) {
        int baseLightLevel = mc.world.getBaseLightLevel(BlockPos.ofFloored(pos), mc.world.getAmbientDarkness());
        return 0.3F + 0.7F * ((float)baseLightLevel / 15.0F);
    }

    private void playKillSound(KillEffect.Data_mm data) {
        if (!this.killSound.is("None") && mc.player != null && mc.world != null) {
            String killSound = this.killSound.getValue();

            SoundEvent soundEvent = switch (killSound) {
                case "Explosion", "Deep" -> (SoundEvent)SoundEvents.ENTITY_GENERIC_EXPLODE.value();
                case "Crit" -> SoundEvents.ENTITY_PLAYER_ATTACK_CRIT;
                case "Totem", "Magic" -> SoundEvents.ITEM_TOTEM_USE;
                case "Level Up", "Levelup" -> SoundEvents.ENTITY_PLAYER_LEVELUP;
                case "Pling", "Pulse" -> (SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.value();
                case "Amethyst", "Crystal" -> SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK;
                case "Wool", "Soft" -> SoundEvents.BLOCK_WOOL_FALL;
                case "Challenge", "Fanfare" -> SoundEvents.UI_TOAST_CHALLENGE_COMPLETE;
                case "Beacon", "Zap" -> SoundEvents.BLOCK_BEACON_POWER_SELECT;
                case "Bell", "Gong" -> SoundEvents.BLOCK_BELL_USE;
                case "Sculk", "Echo" -> SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK;
                case "Lightning", "Boom" -> SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT;
                case "Toast", "Arcade" -> SoundEvents.UI_TOAST_IN;
                default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            };
            mc.world
                .playSound(
                    mc.player, mc.player.getBlockPos(), soundEvent, SoundCategory.MASTER, this.soundVolume.getValue(), this.soundPitch.getValue()
                );
        }
    }

    private KillEffect.Data_mm captureTarget(LivingEntity target) {
        return new KillEffect.Data_mm(target.getEntityPos(), target.getHeight());
    }

    private static int scaleColor(int color, float var1) {
        int i = Math.min(255, Math.round((float)(color >> 16 & 0xFF) * var1));
        int j = Math.min(255, Math.round((float)(color >> 8 & 0xFF) * var1));
        int k = Math.min(255, Math.round((float)(color & 0xFF) * var1));
        return color & 0xFF000000 | i << 16 | j << 8 | k;
    }

    private void startEffect(KillEffect.Data_mm data, LivingEntity target) {
        String effect = this.effect.getValue();
        switch (effect) {
            case "Lightning":
            case "Sky Beam":
                this.bloomParticles.add(this.effect.is("Sky Beam"), data.pos(), data.height());
                break;
            case "Shockwave":
                this.list29.add(new KillEffect.Data_ln(data.pos().add(0.0, (double)data.height() * 0.5, 0.0), System.currentTimeMillis()));

                while (this.list29.size() > 8) {
                    this.list29.remove(0);
                }
                break;
            case "Scan":
                this.startScan(data);
                break;
            case "Assassin":
                this.startKillCam(target);
                break;
            default:
                if (target != null) {
                    this.killCubes.spawn(target, 1.0F);
                }
        }
    }

    private void startKillCam(LivingEntity player) {
        if (player != null && mc.player != null && mc.world != null) {
            this.closeKillCam();
            this.killCam = new KillCam(this, player, this.cinematicCamera.getValue(), this.assassinBlood.getValue());
        }
    }

    public float zoomFactor() {
        if (this.killZoom.getValue() && this.lastTime40 != 0L) {
            float f = (float)(System.currentTimeMillis() - this.lastTime40) / 650.0F;
            return !(f <= 0.0F) && !(f >= 1.0F)
                ? MathHelper.clamp(1.0F - 15.0F * MathHelper.sin((double)((float) Math.PI * f)) / 70.0F, 0.5F, 1.0F)
                : 1.0F;
        } else {
            return 1.0F;
        }
    }

    public static boolean hidesEntity(Entity entity) {
        KillEffect killEffect = get();
        return killEffect != null && killEffect.isEnabled() && killEffect.killCam != null && killEffect.killCam.hides(entity);
    }

    public float shakeDegrees() {
        if (this.killShake.getValue() && this.lastTime40 != 0L) {
            float elapsed = (float)(System.currentTimeMillis() - this.lastTime40);
            float f1 = elapsed / 800.0F;
            if (!(f1 <= 0.0F) && !(f1 >= 1.0F)) {
                double d0 = (double)(elapsed / 1000.0F);
                return (float)((Math.sin(26.0 * d0) * 0.65 + Math.sin(16.5 * d0) * 0.35) * Math.pow((double)(1.0F - f1), 2.0));
            } else {
                return 0.0F;
            }
        } else {
            return 0.0F;
        }
    }

    public int particleColor(float var1, int var2) {
        String typeColor = this.typeColor.getValue();

        return switch (typeColor) {
            case "Gradient" -> ColorUtil.interpolateColor(this.tintColor.getValue(), this.tintColor2.getValue(), Math.min(1.0F, var1));
            case "Rainbow" -> Color.HSBtoRGB(
            (var1 * 0.5F + (float)var2 * 0.13F + (float)(System.currentTimeMillis() % 20000L) / 5000.0F * this.rainbowSpeed.getValue()) % 1.0F, 0.7F, 1.0F
        );
            default -> this.getColor();
        };
    }

    private static float smoothStep(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        this.processDeathPackets();
        this.tickBlood();
        if (this.killCam != null) {
            this.killCam.tick();
            if (this.killCam.isFinished()) {
                this.closeKillCam();
            }
        }

        if (this.target6 != null) {
            if (System.currentTimeMillis() - this.lastTime38 > 6500L) {
                this.target6 = null;
                this.dataMm = null;
            } else if (!this.target6.isAlive() || this.target6.isRemoved() || this.target6.getHealth() <= 0.0F) {
                this.triggerEffect(this.target6, true);
            }
        }
    }

    public void burstBlood(Vec3d vec, float var2, float var3, int var4, float var5, float scaleRef, int color) {
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();

        for (int i = 0; i < var4; i++) {
            double d0 = threadLocalRandom.nextDouble() * Math.PI * 2.0;
            double d1 = (0.05 + threadLocalRandom.nextDouble() * 0.24) * (double)var5;
            double d2 = (0.06 + threadLocalRandom.nextDouble() * 0.34) * (double)var5;
            Vec3d prev = vec.add(
                (threadLocalRandom.nextDouble() - 0.5) * (double)var2 * 0.6,
                (threadLocalRandom.nextDouble() - 0.5) * (double)var3 * 0.5,
                (threadLocalRandom.nextDouble() - 0.5) * (double)var2 * 0.6
            );
            Vec3d vel = new Vec3d(Math.cos(d0) * d1, d2, Math.sin(d0) * d1);
            float size = (float)(0.025 + Math.pow(threadLocalRandom.nextDouble(), 2.2) * 0.075) * scaleRef;
            this.addBloodDrop(prev, vel, size, scaleColor(color, 0.82F + threadLocalRandom.nextFloat() * 0.3F)).scaleRef = scaleRef;
        }
    }

    public int bloodTint() {
        return (this.bloodEffectColor.getValue() ? this.getColor() : this.bloodColor.getValue()) | 0xFF000000;
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (packetEvent.getPacket() instanceof EntityStatusS2CPacket entityStatusS2CPacket && entityStatusS2CPacket.getStatus() == 3) {
            this.queue10.add(entityStatusS2CPacket);
        }
    }

    public KillEffect.AddBloodDrop addBloodDrop(Vec3d pos, Vec3d vel, float size, int color) {
        KillEffect.AddBloodDrop addBloodDrop = new KillEffect.AddBloodDrop(pos, vel, size, color);
        if (mc.world != null) {
            addBloodDrop.light = this.lightFactor(pos);
        }

        this.list30.add(addBloodDrop);

        while (this.list30.size() > 900) {
            this.list30.remove(0);
        }

        return addBloodDrop;
    }

    public static boolean holdsCamera() {
        KillEffect killEffect = get();
        return killEffect != null && killEffect.isEnabled() && killEffect.killCam != null && killEffect.killCam.holdsCamera();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    public int getColor() {
        String typeColor = this.typeColor.getValue();

        return switch (typeColor) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom", "Gradient" -> this.tintColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (this.lastTime40 != 0L) {
            float scaledWidth = (float)mc.getWindow().getScaledWidth();
            float scaledHeight = (float)mc.getWindow().getScaledHeight();
            if (this.spikes.getValue()) {
                float f2 = (float)(System.currentTimeMillis() - this.lastTime40) / 600.0F;
                if (f2 > 0.0F && f2 < 1.0F) {
                    float sin = MathHelper.sin((double)((float) Math.PI * f2));
                    float f4 = 1.0F - (float)Math.pow((double)(1.0F - sin), 5.0);
                    int i = this.getColor() & 16777215;
                    int color = (int)(f4 * 255.0F) << 24 | i;
                    Draw.texture(KILLSPIKES, -scaledWidth * 0.375F, -scaledHeight * 0.375F, scaledWidth * 1.75F, scaledHeight * 1.75F, color);
                }
            }

            if (this.spikes.getValue()) {
                Draw.flush();
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            this.killCubes.scan(renderEvent.getTickDelta(), this.trigger.is("All deaths") && this.particles() ? this::isValidVictim : null);
            this.killCubes.render(renderEvent);
            this.bloomParticles.render(renderEvent);
            if (!this.list29.isEmpty()) {
                this.renderShaderEffects(renderEvent, now);
            }

            if (!this.list30.isEmpty() || !this.list31.isEmpty()) {
                this.renderBlood(renderEvent, now);
            }

            if (this.effect.is("Scan")) {
                ScanWorldEffect.getInstance().render(renderEvent.getMatrixStack().peek().getPositionMatrix(), renderEvent.getProjectionMatrix());
            }

            if (this.killCam != null) {
                this.killCam.render(renderEvent, this.getColor());
            }
        }
    }

    @Subscribe
    public void onRotation(RotationEvent rotationEvent) {
        if (this.killCam != null) {
            this.killCam.applyRotation(rotationEvent);
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        Entity target = attackEvent.getTarget();
        LivingEntity target2;
        if (target instanceof LivingEntity && (target2 = (LivingEntity)target) != mc.player) {
            this.target6 = target2;
            this.id = target2.getId();
            this.lastTime38 = System.currentTimeMillis();
            this.dataMm = this.captureTarget(target2);
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
        this.shockwavePipeline2.close();
    }

    @Environment(EnvType.CLIENT)
    private static class AddBloodDrop {
        public Vec3d pos;
        public Vec3d prev;
        public Vec3d vel;
        public final float size;
        public final int color;
        public float light = 1.0F;
        public int age;
        public boolean child;
        public float scaleRef = 1.0F;

        public AddBloodDrop(Vec3d prev, Vec3d vel, float size, int color) {
            this.pos = prev;
            this.prev = prev;
            this.vel = vel;
            this.size = size;
            this.color = color | 0xFF000000;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ln(Vec3d pos, long start) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_mm(Vec3d pos, float height) {
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_ni {
        public final Vec3d pos;
        public final float radius;
        public final int color;
        public final long start;
        public final long seed;
        public final float light;
        public final int layer;

        public Inner_ni(Vec3d pos, float radius, int color, long start, long seed, float light, int layer) {
            this.pos = pos;
            this.radius = radius;
            this.color = color;
            this.start = start;
            this.seed = seed;
            this.light = light;
            this.layer = layer;
        }
    }
}
