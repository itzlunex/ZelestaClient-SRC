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
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/effects/killspikes.png");
    private static final byte FIELD = 3;
    private static final long LONG_VALUE = 6500L;
    private static final long LONG_VALUE_2 = 750L;
    private static final int INT_VALUE = 900;
    private static final int INT_VALUE_2 = 700;
    private static final int INT_VALUE_3 = 6;
    private static final int INT_VALUE_4 = 14;
    private static final int INT_VALUE_5 = 120;
    private static final double DOUBLE_VALUE = 9216.0;
    private static final double DOUBLE_VALUE_2 = 0.045;
    private static final double DOUBLE_VALUE_3 = 0.985;
    private final List<KillEffect.Data_ln> list = new ArrayList<>();
    private final BloomParticles bloomParticles = new BloomParticles(this);
    private final ShockwavePipeline shockwavePipeline = new ShockwavePipeline();
    private final BufferAllocator bufferAllocator = new BufferAllocator(32768);
    private final BufferAllocator bufferAllocator2 = new BufferAllocator(65536);
    private final List<KillEffect.AddBloodDrop> list2 = new ArrayList<>();
    private final List<KillEffect.Inner_ni> list3 = new ArrayList<>();
    private int intValue;
    private final Queue<EntityStatusS2CPacket> queue = new ConcurrentLinkedQueue<>();
    private LivingEntity livingEntity;
    private KillEffect.Data_mm dataMm;
    private int intValue2 = -1;
    private long longValue;
    private int intValue3 = -1;
    private long longValue2;
    private long longValue3;
    private KillCam killCam;
    private final KillCubes killCubes = new KillCubes(this);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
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
        "kill_effect_fx", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(32768).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/kill_effect_blood"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "kill_effect_blood", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(65536).build()
    );

    public boolean particles() {
        String s = this.effect.getValue();

        return switch (s) {
            case "Ashes", "Soul", "Collapse", "Coins", "Black Hole" -> true;
            default -> false;
        };
    }

    public static KillEffect get() {
        return Modules.get(KillEffect.class);
    }

    @Subscribe
    public void onCameraPosition(CameraPositionEvent var1) {
        if (this.killCam != null) {
            this.killCam.applyCamera(var1);
        }
    }

    public boolean dotted() {
        return this.effect.is("Ashes") || this.effect.is("Black Hole");
    }

    private boolean priv_siv(LivingEntity var1) {
        if (var1 instanceof ArmorStandEntity) {
            return false;
        } else if (var1 == mc.player) {
            return this.showOn.getValue("Self");
        } else {
            return var1 instanceof PlayerEntity ? this.showOn.getValue("Players") : this.showOn.getValue("Mobs");
        }
    }

    private void priv_aaiv(VertexConsumer var1, Matrix4f var2, Vec3d var3, KillEffect.Inner_ni var4, float var5, long var6) {
        if (!(var4.pos.squaredDistanceTo(var3) > 9216.0) && !(var5 >= 1.0F)) {
            float f = 1.0F - (float)Math.pow((double)(1.0F - Math.min(1.0F, (float)var6 / 260.0F)), 3.0);
            float f1 = 1.0F - priv_jiw((var5 - 0.7F) / 0.3F);
            float f2 = priv_jiw(var5 / 0.8F);
            if (!(f1 <= 0.01F)) {
                float f3 = var4.radius * (0.35F + 0.65F * f);
                int i = priv_biw(var4.color, var4.light * (1.0F - 0.45F * f2));
                int j = ColorUtil.reAlphaInt(priv_biw(i, 0.72F), Math.round(235.0F * f1));
                int k = ColorUtil.reAlphaInt(i, Math.round(205.0F * f1));
                int l = ColorUtil.reAlphaInt(i, 0);
                Vec3d vec3d = new Vec3d(var4.pos.x, var4.pos.y + 0.006 + (double)((float)var4.layer * 4.0E-4F), var4.pos.z);
                float[] afloat = new float[14];

                for (int i1 = 0; i1 < 14; i1++) {
                    afloat[i1] = f3 * (0.72F + priv_tiw(var4.seed, i1) * 0.5F);
                }

                for (int k1 = 0; k1 < 14; k1++) {
                    int j1 = (k1 + 1) % 14;
                    double d0 = (double)k1 * Math.PI * 2.0 / 14.0;
                    double d1 = (double)j1 * Math.PI * 2.0 / 14.0;
                    Vec3d vec3d1 = vec3d.add(Math.cos(d0) * (double)afloat[k1], 0.0, Math.sin(d0) * (double)afloat[k1]);
                    Vec3d vec3d2 = vec3d.add(Math.cos(d1) * (double)afloat[j1], 0.0, Math.sin(d1) * (double)afloat[j1]);
                    Vec3d vec3d3 = vec3d.add(Math.cos(d0) * (double)afloat[k1] * 1.18, 0.0, Math.sin(d0) * (double)afloat[k1] * 1.18);
                    Vec3d vec3d4 = vec3d.add(Math.cos(d1) * (double)afloat[j1] * 1.18, 0.0, Math.sin(d1) * (double)afloat[j1] * 1.18);
                    priv_bbiv(var1, var2, var3, vec3d, j);
                    priv_bbiv(var1, var2, var3, vec3d1, k);
                    priv_bbiv(var1, var2, var3, vec3d2, k);
                    priv_bbiv(var1, var2, var3, vec3d2, k);
                    priv_bbiv(var1, var2, var3, vec3d1, k);
                    priv_bbiv(var1, var2, var3, vec3d3, l);
                    priv_bbiv(var1, var2, var3, vec3d4, l);
                    priv_bbiv(var1, var2, var3, vec3d2, k);
                }
            }
        }
    }

    private void priv_uiv(LivingEntity var1, boolean var2) {
        long i = System.currentTimeMillis();
        if (var1.getId() == this.intValue2 && i - this.longValue <= 6500L && (this.intValue3 != var1.getId() || i - this.longValue2 >= 750L)) {
            KillEffect.Data_mm killeffect$data_mm = var2 && this.dataMm != null ? this.dataMm : this.priv_piv(var1);
            this.priv_viv(killeffect$data_mm, var1);
            this.priv_xiv(killeffect$data_mm);
            this.intValue3 = var1.getId();
            this.longValue2 = i;
            this.longValue3 = i;
            this.livingEntity = null;
            this.dataMm = null;
        }
    }

    private void priv_yiv(VertexConsumer var1, Matrix4f var2, Vec3d var3, KillEffect.AddBloodDrop var4, float var5) {
        Vec3d vec3d = new Vec3d(
            MathHelper.lerp((double)var5, var4.prev.x, var4.pos.x),
            MathHelper.lerp((double)var5, var4.prev.y, var4.pos.y),
            MathHelper.lerp((double)var5, var4.prev.z, var4.pos.z)
        );
        if (!(vec3d.squaredDistanceTo(var3) > 9216.0)) {
            double d0 = var4.vel.length();
            Vec3d vec3d1 = d0 > 1.0E-4 ? var4.vel.multiply(1.0 / d0) : new Vec3d(0.0, -1.0, 0.0);
            float f = var4.size * 0.5F;
            float f1 = f * 0.9F;
            float f2 = f * (1.6F + (float)Math.min(d0, 0.9) * 5.5F);
            Vec3d vec3d2 = Math.abs(vec3d1.y) > 0.95 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
            Vec3d vec3d3 = vec3d1.crossProduct(vec3d2).normalize();
            Vec3d vec3d4 = vec3d1.crossProduct(vec3d3).normalize();
            Vec3d vec3d5 = vec3d.add(vec3d1.multiply((double)f1));
            Vec3d vec3d6 = vec3d.subtract(vec3d1.multiply((double)f2));
            Vec3d vec3d7 = vec3d.add(vec3d1.multiply((double)(f1 * 0.15F)));
            Vec3d[] avec3d = new Vec3d[6];
            Vec3d[] avec3d1 = new Vec3d[6];

            for (int i = 0; i < 6; i++) {
                double d1 = (double)i * Math.PI * 2.0 / 6.0;
                Vec3d vec3d9 = vec3d3.multiply(Math.cos(d1)).add(vec3d4.multiply(Math.sin(d1)));
                avec3d1[i] = vec3d9;
                avec3d[i] = vec3d7.add(vec3d9.multiply((double)f));
            }

            for (int l = 0; l < 6; l++) {
                int i1 = (l + 1) % 6;
                Vec3d vec3d8 = avec3d1[l].add(avec3d1[i1]).normalize();
                int j1 = priv_aiw(var4.color, vec3d8.add(vec3d1.multiply(0.6)).normalize(), var4.light, true);
                int j = priv_aiw(var4.color, vec3d8.add(vec3d1.multiply(-0.3)).normalize(), var4.light, false);
                int k = ColorUtil.reAlphaInt(priv_biw(j, 0.8F), 150);
                priv_bbiv(var1, var2, var3, vec3d5, j1);
                priv_bbiv(var1, var2, var3, avec3d[l], j1);
                priv_bbiv(var1, var2, var3, avec3d[i1], j1);
                priv_bbiv(var1, var2, var3, avec3d[i1], j1);
                priv_bbiv(var1, var2, var3, avec3d[l], j);
                priv_bbiv(var1, var2, var3, vec3d6, k);
                priv_bbiv(var1, var2, var3, avec3d[i1], j);
                priv_bbiv(var1, var2, var3, avec3d[i1], j);
            }
        }
    }

    private void priv_niv(RenderEvent var1, long var2) {
        long i = (long)(this.bloodFade.getValue() * 1000.0F);
        if (i > 0L) {
            float f = MathHelper.clamp(var1.getTickDelta(), 0.0F, 1.0F);
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator2);
            VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);

            for (KillEffect.Inner_ni killeffect$inner_ni : this.list3) {
                this.priv_aaiv(
                    vertexconsumer,
                    matrix4f,
                    vec3d,
                    killeffect$inner_ni,
                    (float)(var2 - killeffect$inner_ni.start) / (float)i,
                    var2 - killeffect$inner_ni.start
                );
            }

            for (KillEffect.AddBloodDrop killeffect$addblooddrop : this.list2) {
                this.priv_yiv(vertexconsumer, matrix4f, vec3d, killeffect$addblooddrop, f);
            }

            immediate.draw();
        }
    }

    private void priv_fiv(KillEffect.Data_mm var1) {
        int i = this.getColor();
        int j = i >> 16 & 0xFF;
        int k = i >> 8 & 0xFF;
        int l = i & 0xFF;
        ScanWorldEffect scanworldeffect = ScanWorldEffect.getInstance();
        scanworldeffect.setDuration(1.6F);
        scanworldeffect.setWidth(0.35F);
        scanworldeffect.setMaxRadius(12.0F);
        scanworldeffect.setOuterColor(new Color(j, k, l, 90));
        scanworldeffect.setMidColor(new Color(j, k, l, 90));
        scanworldeffect.setInnerColor(new Color(j, k, l, 180));
        scanworldeffect.setScanlineColor(new Color(j, k, l, 90));
        scanworldeffect.startScan(var1.pos());
    }

    private static void priv_bbiv(VertexConsumer var0, Matrix4f var1, Vec3d var2, Vec3d var3, int var4) {
        var0.vertex(
                var1, (float)(var3.x - var2.x), (float)(var3.y - var2.y), (float)(var3.z - var2.z)
            )
            .color(var4 >> 16 & 0xFF, var4 >> 8 & 0xFF, var4 & 0xFF, var4 >>> 24 & 0xFF);
    }

    private void priv_liv() {
        if (mc.world == null || mc.player == null) {
            this.list2.clear();
            this.list3.clear();
        } else if (!this.list2.isEmpty() || !this.list3.isEmpty()) {
            long i = System.currentTimeMillis();
            long j = (long)(this.bloodFade.getValue() * 1000.0F);
            this.list3.removeIf(var4 -> i - var4.start > j);
            ArrayList<KillEffect.AddBloodDrop> arraylist = null;
            Iterator iterator = this.list2.iterator();

            while (iterator.hasNext()) {
                KillEffect.AddBloodDrop killeffect$addblooddrop = (KillEffect.AddBloodDrop)iterator.next();
                killeffect$addblooddrop.prev = killeffect$addblooddrop.pos;
                killeffect$addblooddrop.age++;
                if (killeffect$addblooddrop.age > 120) {
                    iterator.remove();
                } else {
                    Vec3d vec3d = new Vec3d(
                        killeffect$addblooddrop.vel.x * 0.985,
                        (killeffect$addblooddrop.vel.y - 0.045) * 0.985,
                        killeffect$addblooddrop.vel.z * 0.985
                    );
                    Vec3d vec3d1 = killeffect$addblooddrop.pos.add(vec3d);
                    BlockHitResult blockhitresult = mc.world
                        .raycast(new RaycastContext(killeffect$addblooddrop.pos, vec3d1, ShapeType.COLLIDER, FluidHandling.ANY, mc.player));
                    if (blockhitresult != null && blockhitresult.getType() == Type.BLOCK) {
                        Direction direction = blockhitresult.getSide();
                        Vec3d vec3d2 = blockhitresult.getPos();
                        if (direction != Direction.UP) {
                            if (direction == Direction.DOWN) {
                                vec3d = new Vec3d(vec3d.x * 0.4, -Math.abs(vec3d.y) * 0.1, vec3d.z * 0.4);
                            } else {
                                double d2 = direction.getAxis() == Axis.X ? -vec3d.x * 0.12 : vec3d.x * 0.3;
                                double d3 = direction.getAxis() == Axis.Z ? -vec3d.z * 0.12 : vec3d.z * 0.3;
                                vec3d = new Vec3d(d2, Math.min(vec3d.y, 0.0) * 0.5, d3);
                            }

                            killeffect$addblooddrop.pos = vec3d2.add(
                                new Vec3d((double)direction.getOffsetX(), (double)direction.getOffsetY(), (double)direction.getOffsetZ())
                                    .multiply(0.01)
                            );
                            killeffect$addblooddrop.vel = vec3d;
                        } else {
                            float f = (float)vec3d.length();
                            float f1 = killeffect$addblooddrop.size * (2.2F + Math.min(f, 0.8F) * 4.0F);
                            this.list3
                                .add(
                                    new KillEffect.Inner_ni(
                                        vec3d2,
                                        f1,
                                        killeffect$addblooddrop.color,
                                        i,
                                        ThreadLocalRandom.current().nextLong(),
                                        this.priv_wiv(vec3d2),
                                        this.intValue++ % 40
                                    )
                                );

                            while (this.list3.size() > 700) {
                                this.list3.remove(0);
                            }

                            if (killeffect$addblooddrop.size > 0.055F * killeffect$addblooddrop.scaleRef && f > 0.25F && !killeffect$addblooddrop.child) {
                                if (arraylist == null) {
                                    arraylist = new ArrayList<>();
                                }

                                ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
                                int k = 2 + threadlocalrandom.nextInt(3);

                                for (int l = 0; l < k; l++) {
                                    double d0 = threadlocalrandom.nextDouble() * Math.PI * 2.0;
                                    double d1 = 0.03 + threadlocalrandom.nextDouble() * 0.07;
                                    KillEffect.AddBloodDrop killeffect$addblooddrop1 = new KillEffect.AddBloodDrop(
                                        vec3d2.add(0.0, 0.02, 0.0),
                                        new Vec3d(
                                            Math.cos(d0) * d1 + vec3d.x * 0.25,
                                            0.05 + threadlocalrandom.nextDouble() * 0.08,
                                            Math.sin(d0) * d1 + vec3d.z * 0.25
                                        ),
                                        killeffect$addblooddrop.size * 0.35F,
                                        killeffect$addblooddrop.color
                                    );
                                    killeffect$addblooddrop1.child = true;
                                    arraylist.add(killeffect$addblooddrop1);
                                }
                            }

                            iterator.remove();
                        }
                    } else {
                        killeffect$addblooddrop.pos = vec3d1;
                        killeffect$addblooddrop.vel = vec3d;
                        if ((killeffect$addblooddrop.age & 3) == 0) {
                            killeffect$addblooddrop.light = this.priv_wiv(vec3d1);
                        }
                    }
                }
            }

            if (arraylist != null) {
                for (KillEffect.AddBloodDrop killeffect$addblooddrop2 : arraylist) {
                    this.addBloodDrop(killeffect$addblooddrop2.pos, killeffect$addblooddrop2.vel, killeffect$addblooddrop2.size, killeffect$addblooddrop2.color);
                }
            }
        }
    }

    private void priv_miv(RenderEvent var1, long var2) {
        long i = (long)(this.duration.getValue() * 1000.0F);
        this.list.removeIf(var4x -> var2 - var4x.start() > i);
        if (!this.list.isEmpty() && mc.getFramebuffer() != null) {
            int j = mc.getFramebuffer().textureWidth;
            int k = mc.getFramebuffer().textureHeight;
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f matrix4f = new Matrix4f(var1.getProjectionMatrix()).mul(var1.getMatrixStack().peek().getPositionMatrix());
            ArrayList arraylist = new ArrayList();

            for (KillEffect.Data_ln killeffect$data_ln : this.list) {
                float f = (float)(var2 - killeffect$data_ln.start()) / (float)i;
                Vector4f vector4f = new Vector4f(
                    (float)(killeffect$data_ln.pos().x - vec3d.x),
                    (float)(killeffect$data_ln.pos().y - vec3d.y),
                    (float)(killeffect$data_ln.pos().z - vec3d.z),
                    1.0F
                );
                matrix4f.transform(vector4f);
                if (!(vector4f.w <= 0.05F)) {
                    float f1 = (vector4f.x / vector4f.w * 0.5F + 0.5F) * (float)j;
                    float f2 = (vector4f.y / vector4f.w * 0.5F + 0.5F) * (float)k;
                    float f3 = 1.0F - (1.0F - f) * (1.0F - f);
                    float f4 = (1.0F - f) * (1.0F - f);
                    float f5 = MathHelper.clamp(6.0F / vector4f.w, 0.25F, 1.5F);
                    float f6 = f3 * (float)Math.max(j, k) * 0.45F * f5;
                    float f7 = (40.0F + 60.0F * (1.0F - f)) * f5 * ((float)k / 1080.0F + 0.25F);
                    float f8 = 18.0F * this.power.getValue() * f4;
                    float f9 = this.distortionChroma.getValue() ? 1.6F * f4 : 0.0F;
                    arraylist.add(new ShockwavePipeline.Data_kb(f1, f2, f6, f7, f8, f9));
                }
            }

            if (!arraylist.isEmpty()) {
                this.shockwavePipeline.draw(arraylist);
            }
        }
    }

    private static int priv_aiw(int var0, Vec3d var1, float var2, boolean var3) {
        double d0 = Math.max(0.0, var1.x * 0.35 + var1.y * 0.85 + var1.z * 0.25);
        float f = (float)(0.45 + 0.75 * d0) * var2;
        int i = priv_biw(var0, f);
        if (var3 && d0 > 0.8) {
            i = ColorUtil.interpolateColor(i, i & 0xFF000000 | 16751258, (float)((d0 - 0.8) / 0.2) * 0.45F * var2);
        }

        return i;
    }

    private static float priv_tiw(long var0, int var2) {
        long i = var0 + -7046029254386353131L * (long)(var2 + 1);
        i = (i ^ i >>> 30) * -4658895280553007687L;
        i = (i ^ i >>> 27) * -7723592293110705685L;
        return (float)((i ^ i >>> 31) >>> 40) / 1.6777215E7F;
    }

    private void priv_giv() {
        if (this.killCam != null) {
            this.killCam.close();
            this.killCam = null;
        }
    }

    private void priv_ciw() {
        this.bloomParticles.clear();
        this.list.clear();
        this.list2.clear();
        this.list3.clear();
        this.livingEntity = null;
        this.dataMm = null;
        this.intValue2 = -1;
        this.intValue3 = -1;
        this.longValue3 = 0L;
        this.priv_giv();
        this.killCubes.clear();
    }

    private void priv_eiv() {
        EntityStatusS2CPacket entitystatuss2cpacket;
        while ((entitystatuss2cpacket = this.queue.poll()) != null) {
            Entity var3 = entitystatuss2cpacket.getEntity(mc.world);
            if (var3 instanceof LivingEntity) {
                LivingEntity livingentity = (LivingEntity)var3;
                if (this.trigger.is("All deaths")) {
                    if (this.priv_siv(livingentity)) {
                        this.priv_iiv(livingentity);
                    }
                } else if (livingentity != mc.player) {
                    this.priv_uiv(livingentity, false);
                }
            }
        }
    }

    private void priv_iiv(LivingEntity var1) {
        if ((!this.particles() || !this.killCubes.isCaptured(var1)) && (!this.effect.is("Assassin") || var1.getId() == this.intValue2)) {
            KillEffect.Data_mm killeffect$data_mm = this.priv_piv(var1);
            this.priv_viv(killeffect$data_mm, var1);
            this.priv_xiv(killeffect$data_mm);
            this.longValue3 = System.currentTimeMillis();
        }
    }

    private float priv_wiv(Vec3d var1) {
        int i = mc.world.getBaseLightLevel(BlockPos.ofFloored(var1), mc.world.getAmbientDarkness());
        return 0.3F + 0.7F * ((float)i / 15.0F);
    }

    private void priv_xiv(KillEffect.Data_mm var1) {
        if (!this.killSound.is("None") && mc.player != null && mc.world != null) {
            String s = this.killSound.getValue();

            SoundEvent soundevent = switch (s) {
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
                    mc.player, mc.player.getBlockPos(), soundevent, SoundCategory.MASTER, this.soundVolume.getValue(), this.soundPitch.getValue()
                );
        }
    }

    private KillEffect.Data_mm priv_piv(LivingEntity var1) {
        return new KillEffect.Data_mm(var1.getEntityPos(), var1.getHeight());
    }

    private static int priv_biw(int var0, float var1) {
        int i = Math.min(255, Math.round((float)(var0 >> 16 & 0xFF) * var1));
        int j = Math.min(255, Math.round((float)(var0 >> 8 & 0xFF) * var1));
        int k = Math.min(255, Math.round((float)(var0 & 0xFF) * var1));
        return var0 & 0xFF000000 | i << 16 | j << 8 | k;
    }

    private void priv_viv(KillEffect.Data_mm var1, LivingEntity var2) {
        String s = this.effect.getValue();
        switch (s) {
            case "Lightning":
            case "Sky Beam":
                this.bloomParticles.add(this.effect.is("Sky Beam"), var1.pos(), var1.height());
                break;
            case "Shockwave":
                this.list.add(new KillEffect.Data_ln(var1.pos().add(0.0, (double)var1.height() * 0.5, 0.0), System.currentTimeMillis()));

                while (this.list.size() > 8) {
                    this.list.remove(0);
                }
                break;
            case "Scan":
                this.priv_fiv(var1);
                break;
            case "Assassin":
                this.priv_oiv(var2);
                break;
            default:
                if (var2 != null) {
                    this.killCubes.spawn(var2, 1.0F);
                }
        }
    }

    private void priv_oiv(LivingEntity var1) {
        if (var1 != null && mc.player != null && mc.world != null) {
            this.priv_giv();
            this.killCam = new KillCam(this, var1, this.cinematicCamera.getValue(), this.assassinBlood.getValue());
        }
    }

    public float zoomFactor() {
        if (this.killZoom.getValue() && this.longValue3 != 0L) {
            float f = (float)(System.currentTimeMillis() - this.longValue3) / 650.0F;
            return !(f <= 0.0F) && !(f >= 1.0F)
                ? MathHelper.clamp(1.0F - 15.0F * MathHelper.sin((double)((float) Math.PI * f)) / 70.0F, 0.5F, 1.0F)
                : 1.0F;
        } else {
            return 1.0F;
        }
    }

    public static boolean hidesEntity(Entity var0) {
        KillEffect killeffect = get();
        return killeffect != null && killeffect.isEnabled() && killeffect.killCam != null && killeffect.killCam.hides(var0);
    }

    public float shakeDegrees() {
        if (this.killShake.getValue() && this.longValue3 != 0L) {
            float f = (float)(System.currentTimeMillis() - this.longValue3);
            float f1 = f / 800.0F;
            if (!(f1 <= 0.0F) && !(f1 >= 1.0F)) {
                double d0 = (double)(f / 1000.0F);
                return (float)((Math.sin(26.0 * d0) * 0.65 + Math.sin(16.5 * d0) * 0.35) * Math.pow((double)(1.0F - f1), 2.0));
            } else {
                return 0.0F;
            }
        } else {
            return 0.0F;
        }
    }

    public int particleColor(float var1, int var2) {
        String s = this.typeColor.getValue();

        return switch (s) {
            case "Gradient" -> ColorUtil.interpolateColor(this.tintColor.getValue(), this.tintColor2.getValue(), Math.min(1.0F, var1));
            case "Rainbow" -> Color.HSBtoRGB(
            (var1 * 0.5F + (float)var2 * 0.13F + (float)(System.currentTimeMillis() % 20000L) / 5000.0F * this.rainbowSpeed.getValue()) % 1.0F, 0.7F, 1.0F
        );
            default -> this.getColor();
        };
    }

    private static float priv_jiw(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        this.priv_eiv();
        this.priv_liv();
        if (this.killCam != null) {
            this.killCam.tick();
            if (this.killCam.isFinished()) {
                this.priv_giv();
            }
        }

        if (this.livingEntity != null) {
            if (System.currentTimeMillis() - this.longValue > 6500L) {
                this.livingEntity = null;
                this.dataMm = null;
            } else if (!this.livingEntity.isAlive() || this.livingEntity.isRemoved() || this.livingEntity.getHealth() <= 0.0F) {
                this.priv_uiv(this.livingEntity, true);
            }
        }
    }

    public void burstBlood(Vec3d var1, float var2, float var3, int var4, float var5, float var6, int var7) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();

        for (int i = 0; i < var4; i++) {
            double d0 = threadlocalrandom.nextDouble() * Math.PI * 2.0;
            double d1 = (0.05 + threadlocalrandom.nextDouble() * 0.24) * (double)var5;
            double d2 = (0.06 + threadlocalrandom.nextDouble() * 0.34) * (double)var5;
            Vec3d vec3d = var1.add(
                (threadlocalrandom.nextDouble() - 0.5) * (double)var2 * 0.6,
                (threadlocalrandom.nextDouble() - 0.5) * (double)var3 * 0.5,
                (threadlocalrandom.nextDouble() - 0.5) * (double)var2 * 0.6
            );
            Vec3d vec3d1 = new Vec3d(Math.cos(d0) * d1, d2, Math.sin(d0) * d1);
            float f = (float)(0.025 + Math.pow(threadlocalrandom.nextDouble(), 2.2) * 0.075) * var6;
            this.addBloodDrop(vec3d, vec3d1, f, priv_biw(var7, 0.82F + threadlocalrandom.nextFloat() * 0.3F)).scaleRef = var6;
        }
    }

    public int bloodTint() {
        return (this.bloodEffectColor.getValue() ? this.getColor() : this.bloodColor.getValue()) | 0xFF000000;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (var1.getPacket() instanceof EntityStatusS2CPacket entitystatuss2cpacket && entitystatuss2cpacket.getStatus() == 3) {
            this.queue.add(entitystatuss2cpacket);
        }
    }

    public KillEffect.AddBloodDrop addBloodDrop(Vec3d var1, Vec3d var2, float var3, int var4) {
        KillEffect.AddBloodDrop killeffect$addblooddrop = new KillEffect.AddBloodDrop(var1, var2, var3, var4);
        if (mc.world != null) {
            killeffect$addblooddrop.light = this.priv_wiv(var1);
        }

        this.list2.add(killeffect$addblooddrop);

        while (this.list2.size() > 900) {
            this.list2.remove(0);
        }

        return killeffect$addblooddrop;
    }

    public static boolean holdsCamera() {
        KillEffect killeffect = get();
        return killeffect != null && killeffect.isEnabled() && killeffect.killCam != null && killeffect.killCam.holdsCamera();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_ciw();
    }

    public int getColor() {
        String s = this.typeColor.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom", "Gradient" -> this.tintColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (this.longValue3 != 0L) {
            float f = (float)mc.getWindow().getScaledWidth();
            float f1 = (float)mc.getWindow().getScaledHeight();
            if (this.spikes.getValue()) {
                float f2 = (float)(System.currentTimeMillis() - this.longValue3) / 600.0F;
                if (f2 > 0.0F && f2 < 1.0F) {
                    float f3 = MathHelper.sin((double)((float) Math.PI * f2));
                    float f4 = 1.0F - (float)Math.pow((double)(1.0F - f3), 5.0);
                    int i = this.getColor() & 16777215;
                    int j = (int)(f4 * 255.0F) << 24 | i;
                    Draw.texture(IDENTIFIER, -f * 0.375F, -f1 * 0.375F, f * 1.75F, f1 * 1.75F, j);
                }
            }

            if (this.spikes.getValue()) {
                Draw.flush();
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            this.killCubes.scan(var1.getTickDelta(), this.trigger.is("All deaths") && this.particles() ? this::priv_siv : null);
            this.killCubes.render(var1);
            this.bloomParticles.render(var1);
            if (!this.list.isEmpty()) {
                this.priv_miv(var1, i);
            }

            if (!this.list2.isEmpty() || !this.list3.isEmpty()) {
                this.priv_niv(var1, i);
            }

            if (this.effect.is("Scan")) {
                ScanWorldEffect.getInstance().render(var1.getMatrixStack().peek().getPositionMatrix(), var1.getProjectionMatrix());
            }

            if (this.killCam != null) {
                this.killCam.render(var1, this.getColor());
            }
        }
    }

    @Subscribe
    public void onRotation(RotationEvent var1) {
        if (this.killCam != null) {
            this.killCam.applyRotation(var1);
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        Entity entity = var1.getTarget();
        LivingEntity livingentity;
        if (entity instanceof LivingEntity && (livingentity = (LivingEntity)entity) != mc.player) {
            this.livingEntity = livingentity;
            this.intValue2 = livingentity.getId();
            this.longValue = System.currentTimeMillis();
            this.dataMm = this.priv_piv(livingentity);
        }
    }

    @Override
    public void onDisable() {
        this.priv_ciw();
        this.shockwavePipeline.close();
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

        public AddBloodDrop(Vec3d var1, Vec3d var2, float var3, int var4) {
            this.pos = var1;
            this.prev = var1;
            this.vel = var2;
            this.size = var3;
            this.color = var4 | 0xFF000000;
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

        public Inner_ni(Vec3d var1, float var2, int var3, long var4, long var6, float var8, int var9) {
            this.pos = var1;
            this.radius = var2;
            this.color = var3;
            this.start = var4;
            this.seed = var6;
            this.light = var8;
            this.layer = var9;
        }
    }
}
