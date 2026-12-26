package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.List;
import java.util.Random;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Util;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.features.module.impl.combat.TriggerBot;
import zelesta.topka.features.module.impl.render.targetesp.GhostsRenderer;
import zelesta.topka.features.module.impl.render.targetesp.GlowTargetRenderer;
import zelesta.topka.features.module.impl.render.targetesp.OrbitRingRenderer;
import zelesta.topka.features.module.impl.render.targetesp.WarheadsRenderer;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TridentHitEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.GlowScene;
import zelesta.topka.other.utils.render.LineRenderer;

@ModuleInfo(
    name = "Target Esp",
    desc = "Combat target marker",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class TargetEsp extends Module {
    public ModeSetting type = new ModeSetting(
            this,
            "Mode",
            "Ghosts",
            "Ghost Ring",
            "Emblem",
            "Halo",
            "Cubes",
            "Swords",
            "Pentagram",
            "Spotlight",
            "Chains",
            "Crossed Blades",
            "Lightning",
            "Missiles",
            "Orbit Ring",
            "Crystals"
        )
        .alias("Soul Ring", "Ghost Ring")
        .multiPick(() -> this.multiCtrlPick.getValue());
    public BooleanSetting multiCtrlPick = new BooleanSetting(this, "Multiple ctrl pick", false);
    public ModeSetting typeColor = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.typeColor.is("Rainbow"));
    public ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.typeColor.is("Custom"));
    public BooleanSetting colorOnHit = new BooleanSetting(this, "Color on hit", true);
    public ColorSetting hitColor = new ColorSetting(this, "Hit color", -50373).setVisible(() -> this.colorOnHit.getValue());
    public NumberSetting espSize = new NumberSetting(this, "Size", 1.0F, 0.3F, 3.0F, 0.05F);
    public ModeSetting ghostType = new ModeSetting(this, "Ghost style", "Orbit", "Spiral", "Weave", "Fireflies", "Scanner", "Wings")
        .setVisible(() -> this.type.is("Ghosts"));
    public NumberSetting orbitSpeed = new NumberSetting(this, "Ghost speed", 1.0F, 0.2F, 3.0F, 0.1F).setVisible(() -> this.type.is("Ghosts"));
    public NumberSetting ghostCount = new NumberSetting(this, "Ghost count", 3.0F, 2.0F, 6.0F, 1.0F)
        .setVisible(() -> this.isOrbitGhostType() && !this.ghostType.is("Weave"));
    public NumberSetting ghostTrail = new NumberSetting(this, "Ghost trail", 1.0F, 0.3F, 2.5F, 0.05F).setVisible(this::isOrbitGhostType);
    public NumberSetting fireflyCount = new NumberSetting(this, "Fireflies", 12.0F, 3.0F, 40.0F, 1.0F).setVisible(this::isFireflies);
    public NumberSetting fireflyRadius = new NumberSetting(this, "Firefly radius", 0.8F, 0.2F, 2.5F, 0.05F).setVisible(this::isFireflies);
    public NumberSetting fireflySize = new NumberSetting(this, "Firefly size", 0.08F, 0.02F, 0.3F, 0.01F).setVisible(this::isFireflies);
    public NumberSetting fireflyTrail = new NumberSetting(this, "Firefly trail", 18.0F, 0.0F, 40.0F, 1.0F).setVisible(this::isFireflies);
    public NumberSetting fireflySpeed = new NumberSetting(this, "Firefly speed", 1.0F, 0.1F, 3.0F, 0.1F).setVisible(this::isFireflies);
    public ModeSetting typeImages = new ModeSetting(this, "Emblem type", "Crosshair", "Brackets", "Corners").setVisible(() -> this.type.is("Emblem"));
    public NumberSetting sizeGlow = new NumberSetting(this, "Ghost glow", 1.0F, 0.0F, 2.0F, 0.05F).setVisible(this::isOrbitGhostType);
    public NumberSetting sizeGlowOFF = new NumberSetting(this, "Ghost size", 1.0F, 0.4F, 2.5F, 0.05F).setVisible(this::isOrbitGhostType);
    public BooleanSetting glowThroughWalls = new BooleanSetting(this, "Glow through walls", false)
        .setVisible(() -> this.isOrbitGhostType() || this.type.is("Orbit Ring") || this.type.is("Ghost Ring"));
    public BooleanSetting trackAttacked = new BooleanSetting(this, "Track attacked", true);
    private float distance;
    private long lastTime48;
    public ModeSetting emblemMotion = new ModeSetting(this, "Emblem motion", "Steady", "Spin").setVisible(() -> this.type.is("Emblem"));
    public NumberSetting speed_2 = new NumberSetting(this, "Emblem speed", 1000.0F, 500.0F, 3000.0F, 100.0F)
        .setVisible(() -> this.type.is("Emblem") && this.emblemMotion.is("Spin"));
    public NumberSetting size_2 = new NumberSetting(this, "Emblem size", 1.0F, 0.25F, 3.0F, 0.05F).setVisible(() -> this.type.is("Emblem"));
    public NumberSetting ringSpeed = new NumberSetting(this, "Halo speed", 1800.0F, 600.0F, 4000.0F, 100.0F).setVisible(() -> this.type.is("Halo"));
    public NumberSetting swordSpeed = new NumberSetting(this, "Sword speed", 2600.0F, 1000.0F, 6000.0F, 100.0F).setVisible(() -> this.type.is("Swords"));
    public NumberSetting swordRadius = new NumberSetting(this, "Sword radius", 1.0F, 0.5F, 2.0F, 0.05F).setVisible(() -> this.type.is("Swords"));
    public NumberSetting swordSize = new NumberSetting(this, "Sword size", 1.0F, 0.4F, 2.0F, 0.05F).setVisible(() -> this.type.is("Swords"));
    public NumberSetting swordBobbing = new NumberSetting(this, "Sword bobbing", 0.12F, 0.0F, 0.4F, 0.01F).setVisible(() -> this.type.is("Swords"));
    public BooleanSetting swordGlow = new BooleanSetting(this, "Sword glow", true).setVisible(() -> this.type.is("Swords"));
    public BooleanSetting swordPhysics = new BooleanSetting(this, "Sword physics", true).setVisible(() -> this.type.is("Swords"));
    public NumberSetting pentagramSpeed = new NumberSetting(this, "Pentagram speed", 1.0F, 0.1F, 5.0F, 0.1F).setVisible(() -> this.type.is("Pentagram"));
    public BooleanSetting pentagramThroughWalls = new BooleanSetting(this, "Through walls", false).setVisible(() -> this.type.is("Pentagram"));
    public BooleanSetting lightningThroughWalls = new BooleanSetting(this, "Lightning through walls", true).setVisible(() -> this.type.is("Lightning"));
    public NumberSetting newSpeed = new NumberSetting(this, "Speed", 1.0F, 0.2F, 4.0F, 0.1F).setVisible(this::isNewMode);
    public BooleanSetting attachToProjectiles = new BooleanSetting(this, "Attach to projectiles", true);
    public BooleanSetting chainsTrident = this.attachToProjectiles;
    public NumberSetting waterNoise = new NumberSetting(this, "Noise", 5.0F, 1.0F, 10.0F, 1.0F).setVisible(() -> this.type.is("Water Ring"));
    public NumberSetting waterReflect = new NumberSetting(this, "Reflect", 100.0F, 50.0F, 100.0F, 5.0F).setVisible(() -> this.type.is("Water Ring"));
    public NumberSetting classicSpeed = new NumberSetting(this, "Spin speed", 10.0F, 1.0F, 20.0F, 1.0F).setVisible(this::isClassicMode);
    public BooleanSetting classicThroughWalls = new BooleanSetting(this, "Render through walls", false).setVisible(this::isClassic3DMode);
    public ModeSetting classicDisc = new ModeSetting(this, "Disc texture", "Bubble", "Bubble 2").setVisible(() -> this.type.is("Discs"));
    public BooleanSetting classicDiscGlow = new BooleanSetting(this, "Center glow", true).setVisible(() -> this.type.is("Discs"));
    public NumberSetting warheadCount = new NumberSetting(this, "Missile count", 4.0F, 1.0F, 8.0F, 1.0F).setVisible(() -> this.type.is("Missiles"));
    public NumberSetting warheadDistance = new NumberSetting(this, "Missile distance", 1.3F, 0.5F, 3.0F, 0.05F).setVisible(() -> this.type.is("Missiles"));
    public NumberSetting warheadSize = new NumberSetting(this, "Missile size", 1.0F, 0.4F, 2.5F, 0.05F).setVisible(() -> this.type.is("Missiles"));
    public NumberSetting warheadSpin = new NumberSetting(this, "Missile spin", 1.0F, 0.2F, 4.0F, 0.1F).setVisible(() -> this.type.is("Missiles"));
    public NumberSetting warheadSpeed = new NumberSetting(this, "Missile speed", 1.0F, 0.2F, 3.0F, 0.1F).setVisible(() -> this.type.is("Missiles"));
    public NumberSetting warheadShards = new NumberSetting(this, "Missile shards", 18.0F, 4.0F, 40.0F, 1.0F).setVisible(() -> this.type.is("Missiles"));
    public NumberSetting warheadTint = new NumberSetting(this, "Missile tint", 0.85F, 0.1F, 1.0F, 0.05F).setVisible(() -> this.type.is("Missiles"));
    public NumberSetting crystalCount = new NumberSetting(this, "Crystal count", 18.0F, 6.0F, 40.0F, 1.0F).setVisible(() -> this.type.is("Crystals"));
    public NumberSetting crystalSize = new NumberSetting(this, "Crystal size", 1.0F, 0.4F, 2.5F, 0.05F).setVisible(() -> this.type.is("Crystals"));
    public NumberSetting crystalSpeed = new NumberSetting(this, "Crystal speed", 1.0F, 0.1F, 3.0F, 0.1F).setVisible(() -> this.type.is("Crystals"));
    public NumberSetting crystalSpread = new NumberSetting(this, "Crystal spread", 1.0F, 0.3F, 2.5F, 0.05F).setVisible(() -> this.type.is("Crystals"));
    public BooleanSetting crystalThroughWalls = new BooleanSetting(this, "Crystals through walls", false).setVisible(() -> this.type.is("Crystals"));
    public NumberSetting donutRadius = new NumberSetting(this, "Orbit radius", 1.0F, 0.4F, 2.5F, 0.05F).setVisible(() -> this.type.is("Orbit Ring"));
    public NumberSetting donutSpeed = new NumberSetting(this, "Orbit speed", 1.0F, 0.2F, 4.0F, 0.1F).setVisible(() -> this.type.is("Orbit Ring"));
    public NumberSetting donutThickness = new NumberSetting(this, "Orbit thickness", 1.0F, 0.3F, 3.0F, 0.05F).setVisible(() -> this.type.is("Orbit Ring"));
    public NumberSetting donutTilt = new NumberSetting(this, "Orbit tilt", 18.0F, 0.0F, 40.0F, 1.0F).setVisible(() -> this.type.is("Orbit Ring"));
    public NumberSetting ghostRingCount = new NumberSetting(this, "Ring ghosts", 3.0F, 1.0F, 6.0F, 1.0F).setVisible(() -> this.type.is("Ghost Ring"));
    public NumberSetting ghostRingRadius = new NumberSetting(this, "Ghost ring radius", 1.0F, 0.5F, 2.0F, 0.05F).setVisible(() -> this.type.is("Ghost Ring"));
    public NumberSetting ghostRingSpeed = new NumberSetting(this, "Ghost ring speed", 1.0F, 0.2F, 3.0F, 0.1F).setVisible(() -> this.type.is("Ghost Ring"));
    public NumberSetting ghostRingThickness = new NumberSetting(this, "Ghost ring thickness", 1.0F, 0.4F, 2.0F, 0.05F)
        .setVisible(() -> this.type.is("Ghost Ring"));
    public NumberSetting ghostRingGlow = new NumberSetting(this, "Ghost ring glow", 1.0F, 0.0F, 2.0F, 0.05F).setVisible(() -> this.type.is("Ghost Ring"));
    public BooleanSetting onlyOnAim = new BooleanSetting(this, "Show on aim", false);
    public BooleanSetting shaderGlow = new BooleanSetting(this, "Shader glow", false);
    public NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.5F, 0.05F, 1.0F, 0.05F).setVisible(() -> this.shaderGlow.getValue());
    public NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.8F, 0.0F, 4.0F, 0.05F).setVisible(() -> this.shaderGlow.getValue());
    private static final Identifier PARTICLES1 = Identifier.of("client", "textures/visuals/particles_1.png");
    private static final Identifier PARTICLES2 = Identifier.of("client", "textures/visuals/particles_2.png");
    private static final Identifier TARGET = Identifier.of("client", "textures/visuals/target.png");
    private static final Identifier MARKER = Identifier.of("client", "textures/visuals/marker.png");
    private static final Identifier TARGETS = Identifier.of("client", "textures/visuals/targets.png");
    private static final Identifier TARGET1 = Identifier.of("client", "textures/visuals/target1.png");
    private static final Identifier SWORD = Identifier.of("client", "textures/visuals/sword.png");
    private static final Identifier SWORD_GLOW = Identifier.of("client", "textures/visuals/sword_glow.png");
    private static final Identifier GLOW_6 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier CHAIN = Identifier.of("client", "textures/visuals/masks/chain.png");
    private static final Identifier BUBBLE_3 = Identifier.of("client", "textures/visuals/jumpcircle/bubble.png");
    private static final Identifier BUBBLE_4 = Identifier.of("client", "textures/visuals/jumpcircle/bubble2.png");
    private static final Identifier SWORD_2 = Identifier.of("client", "textures/visuals/masks/freetargetesp/sword.png");
    private static final Identifier SHIELDRIGHT = Identifier.of("client", "textures/visuals/masks/freetargetesp/shieldright.png");
    private static final Identifier SHIELDDOWN = Identifier.of("client", "textures/visuals/masks/freetargetesp/shielddown.png");
    private static final Identifier SHIELDLEFT = Identifier.of("client", "textures/visuals/masks/freetargetesp/shieldleft.png");
    private static final Identifier PENTAGRAM_CIRCLE1 = Identifier.of("client", "textures/visuals/pentagram_circle1.png");
    private static final Identifier PENTAGRAM_CIRCLE2 = Identifier.of("client", "textures/visuals/pentagram_circle2.png");
    private static final Identifier TARGETESP1 = Identifier.of("client", "textures/visuals/targetesps/targetesp1.jpg");
    private static final Identifier TARGETESP2 = Identifier.of("client", "textures/visuals/targetesps/targetesp2.jpg");
    private static final Identifier TARGETESP3 = Identifier.of("client", "textures/visuals/targetesps/targetesp3.png");
    private static final Identifier DAVIDSTAR = Identifier.of("client", "textures/visuals/targetesps/davidstar.png");
    private static final Identifier ISRAEL = Identifier.of("client", "textures/visuals/targetesps/israel.png");
    private static final float[] FLOAT_VALUES_10 = new float[361];
    private static final float[] FLOAT_VALUES_11 = new float[361];
    private final BufferAllocator bufferAllocator42 = new BufferAllocator(262144);
    private final Immediate immediate4 = VertexConsumerProvider.immediate(this.bufferAllocator42);
    private static final long LAST_TIME_3;
    private static final long LONG_VALUE_49 = 1200L;
    private static final long LONG_VALUE_50 = 160L;
    private static final long LONG_VALUE_51 = 350L;
    private static final long LONG_VALUE_52 = 600L;
    private static final int INT_VALUE_167 = 40;
    private static final int INT_VALUE_168 = 40;
    private static final int INT_VALUE_169 = 4;
    private static final int INT_VALUE_170 = 3;
    private static final int INT_VALUE_171 = 4;
    private static final float FLOAT_VALUE_126 = 6.0F;
    private static final int INT_VALUE_172 = -7713281;
    private float progress2;
    private float tickDelta;
    private LivingEntity livingEntity = null;
    private long lastTime49 = 0L;
    private final TargetEsp.Inner_jo[] innerJos = new TargetEsp.Inner_jo[40];
    private Vec3d vec3d6;
    private Vec3d vec3d7;
    private float floatValue44;
    private float alpha2;
    private long lastTime50;
    private static final int INT_VALUE_173 = 8;
    private static final int INT_VALUE_174 = 3;
    private static final int INT_VALUE_175 = 8;
    private final Matrix4f matrix4f6 = new Matrix4f();
    private final Matrix4f matrix4f7 = new Matrix4f();
    private static final int INT_VALUE_176 = 64;
    private static final float FLOAT_VALUE_127 = 0.16F;
    private static final float FLOAT_VALUE_128 = 4.6F;
    private static final float FLOAT_VALUE_129 = 0.39F;
    private static final float FLOAT_VALUE_130 = 0.61F;
    private final Quaternionf quaternionf3 = new Quaternionf();
    private final Vector3f vector3f6 = new Vector3f();
    private final TargetEsp.Inner_mn[] innerMns = new TargetEsp.Inner_mn[8];
    private LivingEntity target7 = null;
    private int hurtTime2 = 0;
    private long lastTime51 = 0L;
    private final TargetEsp.Inner_nj innerNj;
    private float floatValue45;
    private long lastTime52;
    private static final DoubleUnaryOperator DOUBLE_UNARY_OPERATOR;
    private static final DoubleUnaryOperator DOUBLE_UNARY_OPERATOR_2;
    private static final DoubleUnaryOperator DOUBLE_UNARY_OPERATOR_3;
    private static final DoubleUnaryOperator DOUBLE_UNARY_OPERATOR_4;
    private final TargetEsp.Inner_nj innerNj2;
    private final TargetEsp.Inner_nj innerNj3;
    private final TargetEsp.Inner_nj innerNj4;
    private final TargetEsp.Inner_nj innerNj5;
    private final TargetEsp.Inner_nj innerNj6;
    private final TargetEsp.Inner_nj innerNj7;
    private final TargetEsp.Inner_nj innerNj8;
    private final TargetEsp.Inner_nj innerNj9;
    private final TargetEsp.Inner_nj innerNj10;
    private final TargetEsp.Inner_nj innerNj11;
    private final TargetEsp.Inner_nj innerNj12;
    private final TargetEsp.Inner_nj innerNj13;
    private final TargetEsp.Inner_nj innerNj14;
    private float floatValue46;
    private LivingEntity target8;
    private boolean forward2;
    private TridentEntity tridentEntity;
    private LivingEntity target9;
    private long lastTime53;
    private float floatValue47;
    private float floatValue48;
    private final WarheadsRenderer warheadsRenderer;
    private final OrbitRingRenderer orbitRingRenderer;
    private final GhostsRenderer ghostsRenderer;
    private final GhostsRenderer ghostsRenderer2;
    private final GlowTargetRenderer glowTargetRenderer;
    public LivingEntity target;
    public EasedAnimation alpha;
    public EasedAnimation alpha_2;
    private final EasedAnimation easedAnimation;
    private final long lastTime54;
    private final Quaternionf quaternionf4;
    private final Vector3f vector3f7;
    private float[] floatValues25;
    private float[] floatValues26;
    private float[] floatValues27;
    private static final Vector3f VECTOR3F;
    private static final RenderPipeline RENDER_PIPELINE_29;
    private static final RenderPipeline RENDER_PIPELINE_30;
    private static final RenderLayer RENDER_LAYER_25;
    private static final RenderLayer RENDER_LAYER_26;
    public static final RenderPipeline ROMB_ESP_PIPELINE;
    public static final Function<Identifier, RenderLayer> ROMB_ESP;
    private static final RenderPipeline RENDER_PIPELINE_31;
    private static final RenderPipeline RENDER_PIPELINE_32;
    private static final Function<Identifier, RenderLayer> FUNCTION_3;
    private static final Function<Identifier, RenderLayer> FUNCTION_4;
    private static final RenderPipeline RENDER_PIPELINE_33;
    private static final RenderPipeline RENDER_PIPELINE_34;
    private static final Function<Identifier, RenderLayer> FUNCTION_5;
    private static final Function<Identifier, RenderLayer> FUNCTION_6;
    private static final RenderPipeline RENDER_PIPELINE_35;
    private static final RenderPipeline RENDER_PIPELINE_36;
    private static final RenderLayer RENDER_LAYER_27;
    private static final RenderLayer RENDER_LAYER_28;

    public TargetEsp() {
        this.innerNj = new TargetEsp.Inner_nj(350, DOUBLE_UNARY_OPERATOR_4);
        this.floatValue45 = 0.0F;
        this.lastTime52 = 0L;
        this.innerNj2 = new TargetEsp.Inner_nj(400, DOUBLE_UNARY_OPERATOR);
        this.innerNj3 = new TargetEsp.Inner_nj(400, DOUBLE_UNARY_OPERATOR);
        this.innerNj4 = new TargetEsp.Inner_nj(300, DOUBLE_UNARY_OPERATOR);
        this.innerNj5 = new TargetEsp.Inner_nj(300, DOUBLE_UNARY_OPERATOR);
        this.innerNj6 = new TargetEsp.Inner_nj(150, DOUBLE_UNARY_OPERATOR_4);
        this.innerNj7 = new TargetEsp.Inner_nj(150, DOUBLE_UNARY_OPERATOR_4);
        this.innerNj8 = new TargetEsp.Inner_nj(250, DOUBLE_UNARY_OPERATOR_4);
        this.innerNj9 = new TargetEsp.Inner_nj(250, DOUBLE_UNARY_OPERATOR_4);
        this.innerNj10 = new TargetEsp.Inner_nj(250, DOUBLE_UNARY_OPERATOR_4);
        this.innerNj11 = new TargetEsp.Inner_nj(250, DOUBLE_UNARY_OPERATOR_4);
        this.innerNj12 = new TargetEsp.Inner_nj(350, DOUBLE_UNARY_OPERATOR_4);
        this.innerNj13 = new TargetEsp.Inner_nj(350, DOUBLE_UNARY_OPERATOR_4);
        this.innerNj14 = new TargetEsp.Inner_nj(250, DOUBLE_UNARY_OPERATOR_2);
        this.floatValue46 = 0.0F;
        this.target8 = null;
        this.forward2 = false;
        this.tridentEntity = null;
        this.target9 = null;
        this.lastTime53 = 0L;
        this.floatValue47 = 0.0F;
        this.floatValue48 = 0.0F;
        this.warheadsRenderer = new WarheadsRenderer();
        this.orbitRingRenderer = new OrbitRingRenderer();
        this.ghostsRenderer = new GhostsRenderer();
        this.ghostsRenderer2 = new GhostsRenderer();
        this.glowTargetRenderer = new GlowTargetRenderer();

        for (int i = 0; i < 8; i++) {
            this.innerMns[i] = new TargetEsp.Inner_mn();
        }

        for (int j = 0; j < 40; j++) {
            this.innerJos[j] = new TargetEsp.Inner_jo(j);
        }

        this.target = null;
        this.alpha = new EasedAnimation();
        this.alpha_2 = new EasedAnimation();
        this.easedAnimation = new EasedAnimation();
        this.lastTime54 = Util.getMeasuringTimeMs();
        this.quaternionf4 = new Quaternionf();
        this.vector3f7 = new Vector3f();
        this.floatValues25 = new float[30];
        this.floatValues26 = new float[30];
        this.floatValues27 = new float[30];
    }

    private boolean isOrbitGhostType() {
        return this.type.is("Ghosts") && (this.ghostType.is("Orbit") || this.ghostType.is("Spiral") || this.ghostType.is("Weave"));
    }

    private boolean isFireflies() {
        return this.type.is("Ghosts") && this.ghostType.is("Fireflies");
    }

    private int primaryColor() {
        return this.resolveColor(0);
    }

    private int applyHitColor(int from) {
        return this.progress2 > 0.0F ? ColorUtil.replAlpha(ColorUtil.overCol(from, this.hitColor.getValue(), this.progress2), ColorUtil.alpha(from)) : from;
    }

    private int hitColorWithAlpha(int alpha) {
        return ColorUtil.replAlpha(this.hitColor.getValue(), alpha);
    }

    private float hurtTime(LivingEntity target) {
        return this.colorOnHit.getValue() ? Math.max(0.0F, (float)target.hurtTime - this.tickDelta) : 0.0F;
    }

    private boolean usesOwnHitAnimation() {
        if (!this.isNewMode()) {
            String type = this.type.getValue();
            switch (type) {
                case "Ghosts":
                case "Emblem":
                case "Halo":
                case "Cubes":
                case "Swords":
                case "Lightning":
                    break;
                default:
                    return false;
            }
        }

        return true;
    }

    private float hurtPulse(LivingEntity target) {
        return target != null && !this.usesOwnHitAnimation() ? (float)Math.sin((double)this.hurtTime(target) * (Math.PI / 10)) : 0.0F;
    }

    private int resolveColor(int colorIndex) {
        return this.applyHitColor(this.baseColor(colorIndex));
    }

    private int baseColor(int colorIndex) {
        String typeColor = this.typeColor.getValue();

        return switch (typeColor) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue(), (long)colorIndex * 4L);
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.fade(colorIndex);
        };
    }

    private void resetTarget() {
        this.target = null;
        this.target8 = null;
        this.forward2 = false;
        this.vec3d6 = null;
        this.vec3d7 = null;
        this.alpha.set(0.0);
        this.innerNj6.reset();
        this.innerNj7.reset();
        this.innerNj2.reset();
        this.innerNj3.reset();
        this.innerNj4.reset();
        this.innerNj5.reset();
        this.resetAnimations();
        this.warheadsRenderer.clear();
        this.glowTargetRenderer.clear();
    }

    private void drawRotatedSprite(Identifier id, float var2, float var3, float var4, float var5, int var6) {
        double d0 = Math.toRadians((double)var5);
        double cos = Math.cos(d0);
        double sin = Math.sin(d0);
        float espSize = this.espSize.getValue();
        double d3 = ((double)var2 + (double)var4 / 2.0) * (double)espSize;
        double d4 = ((double)var3 + (double)var4 / 2.0) * (double)espSize;
        var4 *= espSize;
        float f1 = this.floatValue47 + (float)(d3 * cos - d4 * sin);
        float f2 = this.floatValue48 + (float)(d3 * sin + d4 * cos);
        Client.get()
            .render2D()
            .getTexturePipeline()
            .drawTexture(
                id,
                f1 - var4 / 2.0F,
                f2 - var4 / 2.0F,
                var4,
                var4,
                0.0F,
                0.0F,
                1.0F,
                1.0F,
                new int[]{var6, var6, var6, var6},
                new float[]{0.0F, 0.0F, 0.0F, 0.0F},
                1.0F,
                var5
            );
    }

    public boolean isNewMode() {
        return this.type.is("Spotlight");
    }

    private void resetParticles() {
        this.target7 = null;
        this.hurtTime2 = 0;
        this.lastTime51 = 0L;

        for (TargetEsp.Inner_mn innerMn : this.innerMns) {
            innerMn.initialized = false;
            innerMn.vx = innerMn.vy = innerMn.vz = 0.0;
            innerMn.roll = 0.0F;
            innerMn.pitch = 0.0F;
        }
    }

    private boolean recentlyBrokeShield(LivingEntity target) {
        long now = System.currentTimeMillis();
        return AttackAura.lastShieldBreakTarget == target && now - AttackAura.lastShieldBreakTime <= 600L
            || TriggerBot.lastShieldBreakTarget == target && now - TriggerBot.lastShieldBreakTime <= 600L;
    }

    private LivingEntity findTarget() {
        if (AttackAura.target != null && AttackAura.target.isAlive() && !AttackAura.target.isRemoved()) {
            return AttackAura.target;
        } else if (this.trackAttacked.getValue()
            && this.livingEntity != null
            && this.livingEntity.isAlive()
            && !this.livingEntity.isRemoved()
            && System.currentTimeMillis() - this.lastTime49 < 1200L) {
            return this.livingEntity;
        } else {
            return this.attachToProjectiles.getValue()
                    && this.target9 != null
                    && this.target9.isAlive()
                    && !this.target9.isRemoved()
                    && System.currentTimeMillis() - this.lastTime53 < 1500L
                ? this.target9
                : null;
        }
    }

    private boolean isUnderCrosshair(LivingEntity target) {
        if (mc.crosshairTarget instanceof EntityHitResult entityHit && entityHit.getEntity() == target) {
            return true;
        }

        return false;
    }

    private void resetAnimations() {
        this.lastTime48 = 0L;
        this.progress2 = 0.0F;
        this.alpha_2.set(0.0);
        this.easedAnimation.set(0.0);
        this.innerNj14.reset();
        this.innerNj11.reset();
        this.innerNj9.reset();
        this.innerNj10.reset();
        this.innerNj8.reset();
        this.resetParticles();
        this.ghostsRenderer.reset();
        this.ghostsRenderer2.reset();

        for (TargetEsp.Inner_jo innerJo : this.innerJos) {
            innerJo.trailCount = 0;
        }
    }

    private boolean isTargetVisible(LivingEntity target) {
        if (target.isTouchingWater()) {
            return true;
        } else {
            Camera camera = mc.gameRenderer.getCamera();
            return mc.world
                    .raycast(new RaycastContext(camera.getCameraPos(), target.getEyePos(), ShapeType.COLLIDER, FluidHandling.NONE, mc.player))
                    .getType()
                != Type.MISS;
        }
    }

    private static void drawJitteredBolt(
        Matrix4f positionMatrix,
        BufferBuilder beginLines,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        int var10,
        float var11,
        int var12,
        int var13,
        float var14,
        float var15,
        float factor
    ) {
        float f = var8 * var15 * factor;
        float f1 = Math.min(1.0F, var15 * var9) * var11;
        subdivideBolt(positionMatrix, beginLines, var2, var3, var4, var5, var6, var7, 4, f, var10, f1, f1, var12, 0, var13, var14);
    }

    private static boolean isNearlyGray(int from) {
        int i = from >> 16 & 0xFF;
        int j = from >> 8 & 0xFF;
        int k = from & 0xFF;
        int l = Math.max(i, Math.max(j, k));
        return (float)(l - Math.min(i, Math.min(j, k))) <= (float)l * 0.12F;
    }

    private static void drawColorRing(VertexConsumer buffer, Matrix4f positionMatrix, float var2, int color, int alpha) {
        if (alpha > 0) {
            byte b0 = 48;

            for (int i = 0; i < b0; i++) {
                int j = (int)((float)i / (float)b0 * 360.0F) % 360;
                int k = (int)((float)(i + 1) / (float)b0 * 360.0F) % 360;
                buffer.vertex(positionMatrix, 0.0F, 0.0F, 0.0F).color(ColorUtil.replAlpha(color, alpha));
                buffer.vertex(positionMatrix, FLOAT_VALUES_10[j] * var2, 0.0F, FLOAT_VALUES_11[j] * var2).color(ColorUtil.replAlpha(color, 0));
                buffer.vertex(positionMatrix, FLOAT_VALUES_10[k] * var2, 0.0F, FLOAT_VALUES_11[k] * var2).color(ColorUtil.replAlpha(color, 0));
                buffer.vertex(positionMatrix, 0.0F, 0.0F, 0.0F).color(ColorUtil.replAlpha(color, alpha));
            }
        }
    }

    private Function<Identifier, RenderLayer> classicRenderLayer() {
        return this.classicThroughWalls.getValue() ? ROMB_ESP : FUNCTION_5;
    }

    private void recordTrail(TargetEsp.Inner_jo innerJo, double var2, double var4, double var6, long lastSample, int fireflyTrail) {
        if (fireflyTrail <= 1) {
            innerJo.trailCount = 0;
        } else if (innerJo.trailCount > 0 && lastSample - innerJo.lastSample < 14L) {
            int j = innerJo.trailCount - 1;
            innerJo.trailX[j] = var2;
            innerJo.trailY[j] = var4;
            innerJo.trailZ[j] = var6;
        } else {
            innerJo.lastSample = lastSample;
            if (innerJo.trailCount < fireflyTrail) {
                innerJo.trailX[innerJo.trailCount] = var2;
                innerJo.trailY[innerJo.trailCount] = var4;
                innerJo.trailZ[innerJo.trailCount] = var6;
                innerJo.trailCount++;
            } else {
                int i = innerJo.trailCount - 1;
                System.arraycopy(innerJo.trailX, 1, innerJo.trailX, 0, i);
                System.arraycopy(innerJo.trailY, 1, innerJo.trailY, 0, i);
                System.arraycopy(innerJo.trailZ, 1, innerJo.trailZ, 0, i);
                innerJo.trailX[i] = var2;
                innerJo.trailY[i] = var4;
                innerJo.trailZ[i] = var6;
            }
        }
    }

    private float distanceScale(long lastTime, float tickDelta) {
        if (this.target == null) {
            return 1.0F;
        } else {
            float distance = (float)mc.player.getLerpedPos(tickDelta).distanceTo(this.target.getLerpedPos(tickDelta));
            if (this.lastTime48 == 0L) {
                this.distance = distance;
            }

            float clamped = Math.clamp((float)(lastTime - this.lastTime48) / 1000.0F, 0.0F, 0.1F);
            this.lastTime48 = lastTime;
            this.distance = this.distance + (distance - this.distance) * (1.0F - (float)Math.exp((double)(-5.0F * clamped)));
            return 1.0F + Math.clamp((distance - this.distance) * 0.08F, -0.25F, 0.25F);
        }
    }

    private int lightningColor(int colorIndex) {
        int from = this.baseColor(colorIndex);
        if (this.typeColor.is("Theme") && isNearlyGray(from)) {
            from = -7713281;
        }

        float sin = (float)Math.sin((double)this.hurtTime(this.target) * (Math.PI / 10));
        return sin > 0.0F ? ColorUtil.overCol(from, this.hitColor.getValue(), sin) : from;
    }

    private void renderGhosts(RenderEvent renderEvent, Immediate consumers, float factor, String ghostType) {
        GhostsRenderer.Mode_sn loop = switch (ghostType) {
            case "Spiral" -> GhostsRenderer.Mode_sn.SPIRAL;
            case "Weave" -> GhostsRenderer.Mode_sn.WEAVE;
            default -> GhostsRenderer.Mode_sn.LOOP;
        };
        this.ghostsRenderer2
            .render(
                renderEvent.getMatrixStack(),
                consumers,
                this.target,
                false,
                loop,
                Math.round(this.ghostCount.getValue()),
                1.0F,
                this.orbitSpeed.getValue(),
                this.ghostTrail.getValue(),
                this.sizeGlowOFF.getValue(),
                this.sizeGlow.getValue(),
                this.lightningColor(0),
                this.lightningColor(180),
                factor,
                renderEvent.getTickDelta(),
                this.glowThroughWalls.getValue()
            );
    }

    private void renderSpotlightBeam(
        RenderEvent renderEvent,
        Immediate consumers,
        MatrixStack matrixStack,
        Vec3d lerpedPos,
        Vec3d cameraPos,
        int color,
        float width,
        float height,
        float factor,
        float newSpeed,
        long now
    ) {
        matrixStack.push();
        matrixStack.translate(lerpedPos.x - cameraPos.x, lerpedPos.y - cameraPos.y, lerpedPos.z - cameraPos.z);
        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
        float f = height + 1.6F;
        float f1 = width * 0.85F + 0.3F;
        float f2 = 0.85F + 0.15F * MathHelper.sin((double)((float)now / 700.0F * newSpeed));
        VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_25);
        int alpha = (int)(70.0F * factor * f2);
        byte b0 = 48;

        for (int j = 0; j < b0; j++) {
            float f3 = (float)j / (float)b0 * 360.0F;
            float f4 = (float)(j + 1) / (float)b0 * 360.0F;
            int k = (int)f3 % 360;
            int l = (int)f4 % 360;
            int i1 = ColorUtil.replAlpha(color, alpha);
            buffer.vertex(positionMatrix, 0.0F, f, 0.0F).color(i1);
            buffer.vertex(positionMatrix, FLOAT_VALUES_10[k] * f1, 0.0F, FLOAT_VALUES_11[k] * f1).color(ColorUtil.replAlpha(color, 0));
            buffer.vertex(positionMatrix, FLOAT_VALUES_10[l] * f1, 0.0F, FLOAT_VALUES_11[l] * f1).color(ColorUtil.replAlpha(color, 0));
            buffer.vertex(positionMatrix, 0.0F, f, 0.0F).color(i1);
        }

        drawColorRing(buffer, positionMatrix, f1, color, (int)(60.0F * factor * f2));
        matrixStack.pop();
    }

    private static void drawCubeEdges(VertexConsumer buffer, Matrix4f positionMatrix, float var2, int var3) {
        buffer.vertex(positionMatrix, -var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, var2).color(var3);
    }

    private void renderPentagramGlow(MatrixStack matrixStack, Immediate consumers, RenderLayer renderLayer, double deltaX, double var6, double deltaZ, float var10, float var11, float var12) {
        if (!(var12 <= 0.01F) && !(var11 <= 0.01F)) {
            matrixStack.push();
            matrixStack.translate(deltaX, var6, deltaZ);
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var10));
            VertexConsumer buffer = consumers.getBuffer(renderLayer);
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            byte b0 = 70;
            float f = var11 * 0.1F;
            float f1 = var11 * 0.28F;

            for (int i = 0; i < b0; i++) {
                float f2 = (float)i / (float)b0;
                float factor = var12 * (1.0F - f2) * (1.0F - f2) * 0.14F;
                if (!(factor <= 0.01F)) {
                    float f4 = var11 + f1 * f2;
                    float f5 = f4 / 2.0F;
                    float f6 = -f * f2;
                    int colorIndex = (int)(f2 * 180.0F);
                    this.putTexturedVertex(buffer, positionMatrix, -f5, f5, f6, 0.0F, 1.0F, this.colorWithAlpha(270 + colorIndex, factor));
                    this.putTexturedVertex(buffer, positionMatrix, f5, f5, f6, 1.0F, 1.0F, this.colorWithAlpha(colorIndex, factor));
                    this.putTexturedVertex(buffer, positionMatrix, f5, -f5, f6, 1.0F, 0.0F, this.colorWithAlpha(180 + colorIndex, factor));
                    this.putTexturedVertex(buffer, positionMatrix, -f5, -f5, f6, 0.0F, 0.0F, this.colorWithAlpha(90 + colorIndex, factor));
                }
            }

            matrixStack.pop();
        }
    }

    private void renderFadingRing(MatrixStack matrixStack, Immediate consumers, Vec3d cameraPos, long now) {
        if (this.vec3d7 != null) {
            float f = (float)(now - this.lastTime50) / 160.0F;
            if (!(f >= 1.0F) && !this.onlyOnAim.getValue()) {
                Vec3d vec = this.vec3d7.subtract(cameraPos);
                float f1 = this.floatValue44 * (1.0F + 0.15F * f);
                float f2 = f1 * 0.92F;
                float f3 = 1.0F - f;
                int i = ColorUtil.multAlpha(this.baseColor(0), 0.55F * this.alpha2 * f3 * f3);
                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_27);
                Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();

                for (int b0 = 0; b0 < 360; b0 += 10) {
                    int j = b0 + 10;
                    buffer.vertex(
                            positionMatrix,
                            (float)vec.x + FLOAT_VALUES_10[b0] * f2,
                            (float)vec.y,
                            (float)vec.z + FLOAT_VALUES_11[b0] * f2
                        )
                        .color(i);
                    buffer.vertex(
                            positionMatrix,
                            (float)vec.x + FLOAT_VALUES_10[b0] * f1,
                            (float)vec.y,
                            (float)vec.z + FLOAT_VALUES_11[b0] * f1
                        )
                        .color(i);
                    buffer.vertex(
                            positionMatrix,
                            (float)vec.x + FLOAT_VALUES_10[j] * f1,
                            (float)vec.y,
                            (float)vec.z + FLOAT_VALUES_11[j] * f1
                        )
                        .color(i);
                    buffer.vertex(
                            positionMatrix,
                            (float)vec.x + FLOAT_VALUES_10[j] * f2,
                            (float)vec.y,
                            (float)vec.z + FLOAT_VALUES_11[j] * f2
                        )
                        .color(i);
                }
            } else {
                this.vec3d7 = null;
            }
        }
    }

    private void drawLightningPass(RenderEvent renderEvent, LivingEntity target, float factor, float sin, float var5, boolean var6) {
        BufferBuilder beginLines = LineRenderer.beginLines();
        this.drawLightningArcs(renderEvent, beginLines, target, factor, sin, var5);
        BuiltBuffer builtBuffer = beginLines.endNullable();
        if (builtBuffer != null) {
            if (var6) {
                LineRenderer.drawXrayLines(builtBuffer);
            } else {
                LineRenderer.drawLines(builtBuffer);
            }
        }
    }

    private void renderWings(RenderEvent renderEvent, Immediate consumers, float factor) {
        Vec3d lerpedPos = this.target.getLerpedPos(renderEvent.getTickDelta());
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        float height = this.target.getHeight();
        long now = System.currentTimeMillis();
        float sin = (float)Math.sin((double)this.hurtTime(this.target) * (Math.PI / 10));
        int to = this.hitColorWithAlpha((int)(255.0F * factor));
        double bodyYaw = Math.toRadians((double)this.target.getBodyYaw());
        double sin2 = Math.sin((double)(now - LAST_TIME_3) / 1000.0 * (double)this.orbitSpeed.getValue().floatValue() * 3.0);
        Camera camera = mc.gameRenderer.getCamera();
        Quaternionf quaternionf = RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw());
        Quaternionf quaternionf2 = RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch());
        VertexConsumer buffer = consumers.getBuffer(ROMB_ESP.apply(PARTICLES1));
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        byte b0 = 8;

        for (int b1 = -1; b1 <= 1; b1 += 2) {
            for (int k = 0; k < b0; k++) {
                float f2 = 0.3F + (float)k * 0.15F;
                double d2 = bodyYaw + (double)((float)b1 * (0.45F + (float)k * 0.2F));
                double d3 = lerpedPos.x - cameraPos.x + Math.sin(d2) * (double)f2;
                double d4 = lerpedPos.z - cameraPos.z - Math.cos(d2) * (double)f2;
                double d5 = lerpedPos.y
                    - cameraPos.y
                    + (double)(height * 0.8F)
                    + (double)((float)k * 0.035F)
                    + sin2 * 0.1F * (double)((float)k / (float)b0)
                    - (double)((float)(k * k) * 0.004F);
                float f3 = 0.09F * (1.0F - (float)k / 10.0F);
                int color = this.resolveColor(b1 > 0 ? k * 24 : 180 + k * 24);
                int color2 = ColorUtil.overCol(ColorUtil.multAlpha(color, factor * (1.0F - (float)k / 11.0F)), to, sin);
                matrixStack.push();
                matrixStack.translate(d3, d5, d4);
                matrixStack.multiply(quaternionf);
                matrixStack.multiply(quaternionf2);
                matrixStack.scale(f3, f3, f3);
                drawColoredQuad(buffer, matrixStack.peek().getPositionMatrix(), color2, color2, color2, color2, color2 >>> 24 & 0xFF);
                matrixStack.pop();
            }
        }
    }

    private void renderHalo(RenderEvent renderEvent, Immediate consumers, float factor) {
        float f = this.hurtTime(this.target);
        float sin = (float)Math.sin((double)f * (Math.PI / 10));
        int to = this.hitColorWithAlpha((int)(255.0F * factor));
        double ringSpeed = this.ringSpeed.getValue().doubleValue();
        double d1 = (double)System.currentTimeMillis() % ringSpeed;
        boolean flagx = d1 > ringSpeed / 2.0;
        double d2 = d1 / (ringSpeed / 2.0);
        d2 = flagx ? d2 - 1.0 : 1.0 - d2;
        double d3 = d2 < 0.5 ? 2.0 * d2 * d2 : 1.0 - Math.pow(-2.0 * d2 + 2.0, 2.0) / 2.0;
        float height = this.target.getHeight();
        double d4 = (double)height / 1.7 * (d3 > 0.5 ? 1.0 - d3 : d3) * (double)(flagx ? -1 : 1) / 0.7;
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        Vec3d lerpedPos = this.target.getLerpedPos(renderEvent.getTickDelta());
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        matrixStack.push();
        matrixStack.translate(lerpedPos.x - cameraPos.x, lerpedPos.y - cameraPos.y, lerpedPos.z - cameraPos.z);
        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
        float f3 = this.target.getWidth() - 0.1F + 0.35F - 0.35F * factor;
        float f4 = (float)((double)height * d3);
        float f5 = (float)((double)height * d3 + d4);
        VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_25);
        int alpha = (int)(120.0F * factor);

        for (int colorIndex = 0; colorIndex < 360; colorIndex++) {
            int color = ColorUtil.overCol(ColorUtil.multAlpha(this.resolveColor(colorIndex), factor), to, sin);
            float f6 = FLOAT_VALUES_10[colorIndex] * f3;
            float f7 = FLOAT_VALUES_11[colorIndex] * f3;
            float f8 = FLOAT_VALUES_10[colorIndex + 1] * f3;
            float f9 = FLOAT_VALUES_11[colorIndex + 1] * f3;
            int i1 = ColorUtil.replAlpha(color, alpha);
            int j1 = ColorUtil.replAlpha(color, alpha);
            buffer.vertex(positionMatrix, f6, f4, f7).color(i1);
            buffer.vertex(positionMatrix, f8, f4, f9).color(j1);
            buffer.vertex(positionMatrix, f8, f5, f9).color(ColorUtil.replAlpha(color, 0));
            buffer.vertex(positionMatrix, f6, f5, f7).color(ColorUtil.replAlpha(color, 0));
        }

        VertexConsumer buffer2 = consumers.getBuffer(RENDER_LAYER_26);
        int k1 = ColorUtil.replAlpha(ColorUtil.overCol(ColorUtil.multBright(this.primaryColor(), 0.7F), to, sin), (int)(150.0F * factor));

        for (int l1 = 0; l1 < 360; l1++) {
            float f10 = FLOAT_VALUES_10[l1] * f3;
            float f11 = FLOAT_VALUES_11[l1] * f3;
            float f12 = FLOAT_VALUES_10[l1 + 1] * f3;
            float f13 = FLOAT_VALUES_11[l1 + 1] * f3;
            buffer2.vertex(positionMatrix, f10, f4, f11).color(k1);
            buffer2.vertex(positionMatrix, f12, f4, f13).color(k1);
        }

        matrixStack.pop();
    }

    private void renderGhostType(RenderEvent renderEvent, Immediate consumers, float factor) {
        String ghostType = this.ghostType.getValue();
        switch (ghostType) {
            case "Fireflies":
                this.renderFireflies(renderEvent, consumers, factor);
                break;
            case "Scanner":
                this.renderScanner(renderEvent, consumers, factor);
                break;
            case "Wings":
                this.renderWings(renderEvent, consumers, factor);
                break;
            default:
                this.renderGhosts(renderEvent, consumers, factor, this.ghostType.getValue());
        }
    }

    private void renderCubes(RenderEvent renderEvent, Immediate consumers, float factor) {
        float f = this.hurtTime(this.target);
        float sin = (float)Math.sin((double)f * (Math.PI / 10));
        this.alpha_2.update();
        this.alpha_2.run((double)sin, 0.1F, Easings.SINE_OUT);
        int to = this.hitColorWithAlpha((int)(255.0F * factor));
        int color = ColorUtil.overCol(ColorUtil.multAlpha(this.primaryColor(), factor), to, this.alpha_2.get());
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        Vec3d lerpedPos = this.target.getLerpedPos(renderEvent.getTickDelta());
        float f2 = (float)Math.cos((double)System.currentTimeMillis() / 2000.0) * 360.0F + this.alpha_2.get() * 20.0F;
        byte b0 = 12;
        float f3 = this.target.getWidth() * 1.5F;
        float f4 = (1.0F - 0.3F * this.alpha_2.get()) * factor;
        int k = 360 / b0;
        if (this.floatValues25.length < k) {
            this.floatValues25 = new float[k];
            this.floatValues26 = new float[k];
            this.floatValues27 = new float[k];
        }

        float f5 = 0.70000005F;

        for (int l = 0; l < k; l++) {
            int i1 = l * b0;
            float f6 = (float)(Math.sin((double)((float)Math.toRadians((double)((float)i1 + f2)))) * (double)f3 * (double)f5);
            float f7 = (float)(Math.cos((double)((float)Math.toRadians((double)((float)i1 + f2)))) * (double)f3 * (double)f5);
            this.floatValues25[l] = (float)(lerpedPos.x + (double)f6);
            this.floatValues26[l] = (float)(lerpedPos.y + (double)this.target.getHeight() * Math.abs(MathHelper2.sin((double)i1)));
            this.floatValues27[l] = (float)(lerpedPos.z + (double)f7);
        }

        Camera camera = mc.gameRenderer.getCamera();
        Quaternionf rotation = camera.getRotation();
        int color2 = ColorUtil.multAlpha(color, 0.3F);
        int alpha = (int)(factor * 0.35F * 255.0F);
        VertexConsumer buffer = consumers.getBuffer(ROMB_ESP.apply(PARTICLES1));

        for (int j1 = 0; j1 < k; j1++) {
            matrixStack.push();
            matrixStack.translate(
                (double)this.floatValues25[j1] - cameraPos.x,
                (double)this.floatValues26[j1] - cameraPos.y,
                (double)this.floatValues27[j1] - cameraPos.z
            );
            matrixStack.multiply(rotation);
            float f8 = 0.6F * f4;
            matrixStack.scale(f8, f8, f8);
            drawColoredQuad(buffer, matrixStack.peek().getPositionMatrix(), color2, color2, color2, color2, alpha);
            matrixStack.pop();
        }

        int k2 = ColorUtil.replAlpha(color, (int)(factor * 0.2F * 255.0F));
        float f9 = 0.06F * f4;
        VertexConsumer buffer2 = consumers.getBuffer(RENDER_LAYER_25);

        for (int k1 = 0; k1 < k; k1++) {
            this.vector3f7
                .set(
                    (float)(lerpedPos.x - (double)this.floatValues25[k1]),
                    (float)(lerpedPos.y - (double)this.floatValues26[k1]),
                    (float)(lerpedPos.z - (double)this.floatValues27[k1])
                )
                .normalize();
            matrixStack.push();
            matrixStack.translate(
                (double)this.floatValues25[k1] - cameraPos.x,
                (double)this.floatValues26[k1] - cameraPos.y,
                (double)this.floatValues27[k1] - cameraPos.z
            );
            matrixStack.multiply(this.quaternionf4.rotationTo(VECTOR3F, this.vector3f7));
            drawCubeFaces(buffer2, matrixStack.peek().getPositionMatrix(), f9, k2);
            matrixStack.pop();
        }

        int l2 = ColorUtil.replAlpha(color, (int)(factor * 255.0F));
        VertexConsumer buffer3 = consumers.getBuffer(RENDER_LAYER_26);

        for (int l1 = 0; l1 < k; l1++) {
            this.vector3f7
                .set(
                    (float)(lerpedPos.x - (double)this.floatValues25[l1]),
                    (float)(lerpedPos.y - (double)this.floatValues26[l1]),
                    (float)(lerpedPos.z - (double)this.floatValues27[l1])
                )
                .normalize();
            matrixStack.push();
            matrixStack.translate(
                (double)this.floatValues25[l1] - cameraPos.x,
                (double)this.floatValues26[l1] - cameraPos.y,
                (double)this.floatValues27[l1] - cameraPos.z
            );
            matrixStack.multiply(this.quaternionf4.rotationTo(VECTOR3F, this.vector3f7));
            drawCubeEdges(buffer3, matrixStack.peek().getPositionMatrix(), f9, l2);
            matrixStack.pop();
        }
    }

    private void renderPentagramLayer(MatrixStack matrixStack, Immediate consumers, RenderLayer renderLayer, double deltaX, double var6, double deltaZ, float var10, float var11, float factor) {
        if (!(var11 <= 0.01F) && !(factor <= 0.01F)) {
            matrixStack.push();
            matrixStack.translate(deltaX, var6, deltaZ);
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var10));
            matrixStack.scale(var11, var11, var11);
            VertexConsumer buffer = consumers.getBuffer(renderLayer);
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            this.putTexturedVertex(buffer, positionMatrix, -1.0F, 1.0F, 0.0F, 0.0F, 1.0F, this.colorWithAlpha(270, factor));
            this.putTexturedVertex(buffer, positionMatrix, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, this.colorWithAlpha(0, factor));
            this.putTexturedVertex(buffer, positionMatrix, 1.0F, -1.0F, 0.0F, 1.0F, 0.0F, this.colorWithAlpha(180, factor));
            this.putTexturedVertex(buffer, positionMatrix, -1.0F, -1.0F, 0.0F, 0.0F, 0.0F, this.colorWithAlpha(90, factor));
            matrixStack.pop();
        }
    }

    private static float smoothNoise(int var0, int var1, int var2, float var3) {
        float f = lightningNoise(var0, var1, var2 * 4);
        float f1 = lightningNoise(var0, var1, (var2 + 1) * 4);
        float f2 = var3 * var3 * (3.0F - 2.0F * var3);
        return f + (f1 - f) * f2;
    }

    private void renderChain(RenderEvent renderEvent, Immediate consumers, Matrix4f positionMatrix, Vec3d lerpedPos) {
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        Vec3d lerpedPos2 = mc.player.getLerpedPos(renderEvent.getTickDelta());
        Vec3d vec = lerpedPos2.subtract(cameraPos);
        Vec3d vec2 = lerpedPos.subtract(cameraPos);
        Vec3d vec3 = vec2.subtract(vec);
        double distance = lerpedPos2.distanceTo(lerpedPos);
        Vec3d vec4 = vec3.lengthSquared() < 1.0E-6 ? Vec3d.ZERO : new Vec3d(-vec3.z, 0.0, vec3.x).normalize();
        int primaryColor = this.primaryColor();
        int j = primaryColor >> 16 & 0xFF;
        int k = primaryColor >> 8 & 0xFF;
        int l = primaryColor & 0xFF;
        VertexConsumer buffer = consumers.getBuffer(FUNCTION_5.apply(CHAIN));

        for (int i1 = 0; i1 < 2; i1++) {
            buffer.vertex(
                    positionMatrix, (float)(vec2.x - vec4.x), (float)vec2.y, (float)(vec2.z - vec4.z)
                )
                .color(j, k, l, 255)
                .texture(0.0F, 0.99F);
            buffer.vertex(
                    positionMatrix, (float)(vec.x - vec4.x), (float)vec.y, (float)(vec.z - vec4.z)
                )
                .color(j, k, l, 255)
                .texture((float)(distance / 2.0), 0.99F);
            buffer.vertex(
                    positionMatrix, (float)(vec.x + vec4.x), (float)vec.y, (float)(vec.z + vec4.z)
                )
                .color(j, k, l, 255)
                .texture((float)(distance / 2.0), 0.0F);
            buffer.vertex(
                    positionMatrix, (float)(vec2.x + vec4.x), (float)vec2.y, (float)(vec2.z + vec4.z)
                )
                .color(j, k, l, 255)
                .texture(0.0F, 0.0F);
        }
    }

    private int waterColor(double var1, float var3, double var4, float var6) {
        double d0 = 0.55 + 0.45 * (double)var3 * (0.5 + 0.5 * Math.sin(var1 * 3.0 + var4 * 4.0));
        int alpha = (int)(255.0F * var6 * (float)(0.35 * d0));
        return ColorUtil.replAlpha(ColorUtil.overCol(-1, this.resolveColor((int)Math.toDegrees(var1)), 0.55F), alpha);
    }

    private float waterHeight(double var1, float var3, float waterNoise, double var5) {
        return (float)((double)var3 * Math.sin(var1) + Math.sin(var1 * 2.0 + var5 * 2.0) * 0.02 * (double)waterNoise);
    }

    private void renderScanner(RenderEvent renderEvent, Immediate consumers, float factor) {
        Vec3d lerpedPos = this.target.getLerpedPos(renderEvent.getTickDelta());
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        float height = this.target.getHeight();
        float f1 = this.target.getWidth() * 0.95F + 0.55F;
        long now = System.currentTimeMillis();
        float sin = (float)Math.sin((double)this.hurtTime(this.target) * (Math.PI / 10));
        int to = this.hitColorWithAlpha((int)(255.0F * factor));
        int primaryColor = this.primaryColor();
        float orbitSpeed = this.orbitSpeed.getValue();
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        matrixStack.push();
        matrixStack.translate(lerpedPos.x - cameraPos.x, lerpedPos.y - cameraPos.y, lerpedPos.z - cameraPos.z);
        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
        VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_25);
        byte b0 = 64;
        double d0 = (double)(now - LAST_TIME_3) / 1000.0 * (double)orbitSpeed * 2.5;

        for (int l = 0; l < b0; l++) {
            double d1 = (Math.PI * 2) * (double)l / (double)b0;
            double d2 = (Math.PI * 2) * (double)(l + 1) / (double)b0;
            float f4 = (float)(Math.cos(d1) * (double)f1);
            float f5 = (float)(Math.sin(d1) * (double)f1);
            float f6 = (float)(Math.cos(d2) * (double)f1);
            float f7 = (float)(Math.sin(d2) * (double)f1);
            double cos = Math.max(0.0, Math.cos(d1 - d0));
            float factor2 = (0.2F + 0.8F * (float)(cos * cos * cos)) * factor;
            int color = ColorUtil.overCol(ColorUtil.multAlpha(ColorUtil.multBright(primaryColor, 1.0F + (float)cos * 1.5F), factor2), to, sin);
            buffer.vertex(positionMatrix, f4, 0.02F, f5).color(color);
            buffer.vertex(positionMatrix, f6, 0.02F, f7).color(color);
            buffer.vertex(positionMatrix, f6, 0.075F, f7).color(ColorUtil.replAlpha(color, 0.35F));
            buffer.vertex(positionMatrix, f4, 0.075F, f5).color(ColorUtil.replAlpha(color, 0.35F));
        }

        byte b1 = 48;
        double d4 = (Math.sin((double)(now - LAST_TIME_3) / 1000.0 * (double)orbitSpeed * 1.6) * 0.5 + 0.5) * (double)height;
        float f10 = f1 * 0.85F;

        for (int i1 = 0; i1 < b1; i1++) {
            double d5 = (Math.PI * 2) * (double)i1 / (double)b1;
            double d6 = (Math.PI * 2) * (double)(i1 + 1) / (double)b1;
            float f11 = (float)(Math.cos(d5) * (double)f10);
            float f8 = (float)(Math.sin(d5) * (double)f10);
            float f12 = (float)(Math.cos(d6) * (double)f10);
            float f13 = (float)(Math.sin(d6) * (double)f10);
            int color = ColorUtil.overCol(ColorUtil.multAlpha(ColorUtil.multBright(primaryColor, 0.8F), (float)((int)(112.0F * factor))), to, sin);
            buffer.vertex(positionMatrix, f11, (float)d4, f8).color(color);
            buffer.vertex(positionMatrix, f12, (float)d4, f13).color(color);
            buffer.vertex(positionMatrix, f12, (float)d4 + 0.045F, f13).color(ColorUtil.replAlpha(color, 0.3F));
            buffer.vertex(positionMatrix, f11, (float)d4 + 0.045F, f8).color(ColorUtil.replAlpha(color, 0.3F));
        }

        matrixStack.pop();
    }

    private void drawParticle(VertexConsumer buffer, MatrixStack matrixStack, Camera camera, Vec3d cameraPos, TargetEsp.Inner_mn innerMn, float var6, float var7, int var8) {
        this.matrix4f6
            .translation((float)(innerMn.x - cameraPos.x), (float)(innerMn.y - cameraPos.y), (float)(innerMn.z - cameraPos.z))
            .rotateY(-camera.getYaw() * (float) (Math.PI / 180.0))
            .rotateX(camera.getPitch() * (float) (Math.PI / 180.0))
            .rotateZ(innerMn.roll * (float) (Math.PI / 180.0))
            .rotateX(innerMn.pitch * (float) (Math.PI / 180.0));
        Matrix4f matrix = this.matrix4f7.set(matrixStack.peek().getPositionMatrix()).mul(this.matrix4f6);

        for (int i = 0; i < 3; i++) {
            float f = (float)i / 3.0F;
            float f1 = (float)(i + 1) / 3.0F;

            for (int j = 0; j < 8; j++) {
                float f2 = (float)j / 8.0F;
                float f3 = (float)(j + 1) / 8.0F;
                this.putSpriteVertex(buffer, matrix, var6, var7, f, f3, var8);
                this.putSpriteVertex(buffer, matrix, var6, var7, f1, f3, var8);
                this.putSpriteVertex(buffer, matrix, var6, var7, f1, f2, var8);
                this.putSpriteVertex(buffer, matrix, var6, var7, f, f2, var8);
            }
        }
    }

    private static int withAlpha(int var0, float var1) {
        int clamped = Math.round(MathHelper.clamp(var1, 0.0F, 255.0F));
        return clamped << 24 | var0 & 16777215;
    }

    private void renderDiscs(RenderEvent renderEvent, Immediate consumers) {
        LivingEntity target = this.target8;
        if (target != null) {
            this.innerNj4.setForward(this.forward2);
            if (!this.innerNj4.finished(false)) {
                MatrixStack matrixStack = renderEvent.getMatrixStack();
                Vec3d lerpedPos = target.getLerpedPos(renderEvent.getTickDelta());
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                float alpha = this.innerNj4.get();
                Identifier id = this.classicDisc.is("Bubble 2") ? BUBBLE_4 : BUBBLE_3;
                VertexConsumer buffer = consumers.getBuffer(this.classicRenderLayer().apply(id));
                int color = this.resolveColor(90);
                int color2 = this.resolveColor(180);
                int color3 = this.resolveColor(240);
                int color4 = this.resolveColor(360);
                int alpha2 = (int)(255.0F * alpha);
                int color5 = ColorUtil.replAlpha(this.primaryColor(), alpha);

                for (int k1 = 0; k1 < 2; k1++) {
                    matrixStack.push();
                    this.translateToTarget(matrixStack, target, lerpedPos, cameraPos, k1, this.floatValue46 * 2.0F);
                    matrixStack.scale(1.5F, 1.5F, 1.5F);

                    for (int l1 = 0; l1 < 4; l1++) {
                        drawColoredQuad(buffer, matrixStack.peek().getPositionMatrix(), color, color2, color3, color4, alpha2);
                    }

                    matrixStack.pop();
                }

                if (this.classicDiscGlow.getValue()) {
                    VertexConsumer buffer2 = consumers.getBuffer(this.classicRenderLayer().apply(GLOW_6));

                    for (int i2 = 0; i2 < 2; i2++) {
                        matrixStack.push();
                        this.translateToTarget(matrixStack, target, lerpedPos, cameraPos, i2, this.floatValue46 * 2.0F);
                        matrixStack.scale(0.9F, 0.9F, 0.9F);
                        drawColoredQuad(buffer2, matrixStack.peek().getPositionMatrix(), color5, color5, color5, color5, alpha2);
                        matrixStack.pop();
                    }
                }
            }
        }
    }

    private void renderWaterRing(RenderEvent renderEvent, Immediate consumers) {
        LivingEntity target = this.target8;
        if (target != null) {
            this.innerNj5.setForward(this.forward2);
            if (!this.innerNj5.finished(false)) {
                MatrixStack matrixStack = renderEvent.getMatrixStack();
                Vec3d lerpedPos = target.getLerpedPos(renderEvent.getTickDelta());
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                float f = this.innerNj5.get();
                float width = target.getWidth();
                float f2 = Math.max(0.0F, 0.1F * f);
                float waterNoise = this.waterNoise.getValue();
                float f4 = this.waterReflect.getValue() / 100.0F;
                double d0 = (double)(System.currentTimeMillis() - LAST_TIME_3) / 1000.0;
                int i = 2 + (int)waterNoise;
                RenderLayer renderLayer = this.classicThroughWalls.getValue() ? RENDER_LAYER_28 : RENDER_LAYER_27;
                VertexConsumer buffer = consumers.getBuffer(renderLayer);
                matrixStack.push();
                double d1 = lerpedPos.y
                    - cameraPos.y
                    + (double)(target.getHeight() / 2.0F)
                    + (double)(target.getHeight() / 2.0F) * Math.sin(Math.toRadians((double)this.floatValue46));
                matrixStack.translate(lerpedPos.x - cameraPos.x, d1, lerpedPos.z - cameraPos.z);
                Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
                byte b0 = 30;

                for (int j = 0; j < b0; j++) {
                    double d2 = (Math.PI * 2) * (double)j / (double)b0;
                    double d3 = (Math.PI * 2) * (double)(j + 1) / (double)b0;

                    for (int k = 0; k < b0; k++) {
                        double d4 = (Math.PI * 2) * (double)k / (double)b0;
                        double d5 = (Math.PI * 2) * (double)(k + 1) / (double)b0;
                        this.drawWaterSegment(buffer, positionMatrix, d2, d3, d4, d5, width, f2, waterNoise, f4, i, d0, f);
                    }
                }

                matrixStack.pop();
            }
        }
    }

    private static void subdivideBolt(
        Matrix4f positionMatrix,
        BufferBuilder beginLines,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        int var8,
        float var9,
        int var10,
        float var11,
        float var12,
        int var13,
        int var14,
        int var15,
        float var16
    ) {
        float f = var5 - var2;
        float f1 = var6 - var3;
        float f2 = var7 - var4;
        float length = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
        if (var8 > 0 && !(length < 1.0E-4F)) {
            float f4 = f / length;
            float f5 = f1 / length;
            float f6 = f2 / length;
            boolean flagx = Math.abs(f5) >= 0.9F;
            float f7 = flagx ? 1.0F : 0.0F;
            float f8 = flagx ? 0.0F : 1.0F;
            float f9 = -f6 * f8;
            float f10 = f6 * f7;
            float f11 = f4 * f8 - f5 * f7;
            float length2 = (float)Math.sqrt((double)(f9 * f9 + f10 * f10 + f11 * f11));
            if (length2 < 1.0E-5F) {
                length2 = 1.0F;
            }

            f9 /= length2;
            f10 /= length2;
            f11 /= length2;
            float f13 = f5 * f11 - f6 * f10;
            float f14 = f6 * f9 - f4 * f11;
            float f15 = f4 * f10 - f5 * f9;
            float f16 = smoothNoise(var13, 0, var15, var16);
            float f17 = smoothNoise(var13, 1, var15, var16);
            float f18 = length * 0.3F;
            float f19 = (var2 + var5) * 0.5F + (f9 * f16 + f13 * f17) * f18;
            float f20 = (var3 + var6) * 0.5F + (f10 * f16 + f14 * f17) * f18;
            float f21 = (var4 + var7) * 0.5F + (f11 * f16 + f15 * f17) * f18;
            float f22 = (var11 + var12) * 0.5F;
            subdivideBolt(positionMatrix, beginLines, var2, var3, var4, f19, f20, f21, var8 - 1, var9, var10, var11, f22, var13 * 2 + 7, var14, var15, var16);
            subdivideBolt(positionMatrix, beginLines, f19, f20, f21, var5, var6, var7, var8 - 1, var9, var10, f22, var12, var13 * 2 + 9, var14, var15, var16);
            if (var14 < 2 && var8 >= 2 && smoothNoise(var13, 2, var15, var16) > 0.45F) {
                float f23 = smoothNoise(var13, 3, var15, var16);
                float f24 = smoothNoise(var13, 4, var15, var16);
                float f25 = f4 * 0.4F + f9 * f23 + f13 * f24;
                float f26 = f5 * 0.4F + f10 * f23 + f14 * f24;
                float f27 = f6 * 0.4F + f11 * f23 + f15 * f24;
                float length3 = (float)Math.sqrt((double)(f25 * f25 + f26 * f26 + f27 * f27));
                if (length3 < 1.0E-5F) {
                    length3 = 1.0F;
                }

                float f29 = length * 0.75F;
                float f30 = f19 + f25 / length3 * f29;
                float f31 = f20 + f26 / length3 * f29;
                float f32 = f21 + f27 / length3 * f29;
                subdivideBolt(
                    positionMatrix,
                    beginLines,
                    f19,
                    f20,
                    f21,
                    f30,
                    f31,
                    f32,
                    Math.min(var8 - 1, 3),
                    var9 * 0.55F,
                    var10,
                    f22 * 0.7F,
                    0.0F,
                    var13 * 3 + 13,
                    var14 + 1,
                    var15,
                    var16
                );
            }
        } else {
            drawBoltSegment(positionMatrix, beginLines, var2, var3, var4, var5, var6, var7, var9, var10, var11, var12);
        }
    }

    private void renderTridentChains(RenderEvent renderEvent, Immediate consumers, Matrix4f positionMatrix) {
        if (this.tridentEntity != null && (this.tridentEntity.isRemoved() || this.tridentEntity.isInGround())) {
            this.tridentEntity = null;
        }

        if (this.tridentEntity == null) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof TridentEntity tridentEntity && mc.player.distanceTo(tridentEntity) <= 2.0F) {
                    this.tridentEntity = tridentEntity;
                    break;
                }
            }
        }

        if (this.target9 != null) {
            this.renderChain(
                renderEvent, consumers, positionMatrix, this.target9.getLerpedPos(renderEvent.getTickDelta()).add(0.0, (double)this.target9.getHeight() / 2.0, 0.0)
            );
            if (System.currentTimeMillis() - this.lastTime53 > 1000L) {
                this.target9 = null;
            }
        }

        if (this.tridentEntity != null) {
            this.renderChain(renderEvent, consumers, positionMatrix, this.tridentEntity.getLerpedPos(renderEvent.getTickDelta()));
        }
    }

    private void putVertex(VertexConsumer buffer, Matrix4f positionMatrix, float var3, float var4, float var5, int var6) {
        buffer.vertex(positionMatrix, var3, var4, var5).color(var6);
    }

    private static void drawCubeFaces(VertexConsumer buffer, Matrix4f positionMatrix, float var2, int var3) {
        buffer.vertex(positionMatrix, -var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, var2).color(var3);
        buffer.vertex(positionMatrix, var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, -var2, -var2).color(var3);
        buffer.vertex(positionMatrix, -var2, var2, -var2).color(var3);
        buffer.vertex(positionMatrix, var2, var2, -var2).color(var3);
    }

    private int colorWithAlpha(int colorIndex, float alpha) {
        String typeColor = this.typeColor.getValue();

        int color = this.applyHitColor(switch (typeColor) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.fade(colorIndex);
        });
        return ColorUtil.replAlpha(color, (int)(MathHelper.clamp(alpha, 0.0F, 1.0F) * 255.0F));
    }

    private void putTexturedVertex(VertexConsumer buffer, Matrix4f positionMatrix, float var3, float var4, float var5, float var6, float var7, int var8) {
        buffer.vertex(positionMatrix, var3, var4, var5).color(var8).texture(var6, var7);
    }

    private void renderPentagram(RenderEvent renderEvent, Immediate consumers, LivingEntity target, float alpha) {
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        Vec3d lerpedPos = target.getLerpedPos(renderEvent.getTickDelta());
        double deltaX = lerpedPos.x - cameraPos.x;
        double d1 = lerpedPos.y - cameraPos.y + 0.01;
        double deltaZ = lerpedPos.z - cameraPos.z;
        float pentagramSpeed = Math.max(0.1F, this.pentagramSpeed.getValue());
        float f1 = mc.player != null ? (float)mc.player.age + renderEvent.getTickDelta() : renderEvent.getTickDelta();
        float f2 = f1 * 18.0F * pentagramSpeed;
        float f3 = -f1 * 18.0F * pentagramSpeed;
        float f4 = 1.0F + 0.06F * MathHelper.sin((double)(f1 * 0.12F));
        float f5 = (0.82F + target.getWidth() * 0.55F) * alpha * f4;
        Identifier pentagramCircle1 = PENTAGRAM_CIRCLE1;
        Identifier pentagramCircle2 = PENTAGRAM_CIRCLE2;
        Function function = this.pentagramThroughWalls.getValue() ? FUNCTION_6 : FUNCTION_5;
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        this.renderPentagramGlow(matrixStack, consumers, (RenderLayer)function.apply(pentagramCircle1), deltaX, d1, deltaZ, f2, f5 * 1.6F, alpha * 1.05F);
        this.renderPentagramGlow(matrixStack, consumers, (RenderLayer)function.apply(pentagramCircle2), deltaX, d1, deltaZ, f3, f5 * 1.98F, alpha * 0.95F);
        this.renderPentagramLayer(matrixStack, consumers, (RenderLayer)function.apply(pentagramCircle1), deltaX, d1, deltaZ, f2, f5 * 0.8F, alpha);
        this.renderPentagramLayer(matrixStack, consumers, (RenderLayer)function.apply(pentagramCircle2), deltaX, d1, deltaZ, f3, f5 * 0.99F, alpha);
    }

    private void drawBillboard(MatrixStack matrixStack, VertexConsumer buffer, Quaternionf quaternionf, Quaternionf quaternionf2, double var5, double var7, double var9, float var11, int color) {
        matrixStack.push();
        matrixStack.translate(var5, var7, var9);
        matrixStack.multiply(quaternionf);
        matrixStack.multiply(quaternionf2);
        matrixStack.scale(var11, var11, var11);
        int alpha = color >>> 24 & 0xFF;
        drawColoredQuad(buffer, matrixStack.peek().getPositionMatrix(), color, color, color, color, alpha);
        matrixStack.pop();
    }

    private void renderChains(RenderEvent renderEvent, Immediate consumers) {
        LivingEntity target = this.target8;
        if (target != null) {
            this.innerNj2.setForward(this.forward2);
            this.innerNj3.setForward(this.innerNj2.get() >= 0.6F);
            if (!this.innerNj2.finished(false)) {
                Vec3d lerpedPos = target.getLerpedPos(renderEvent.getTickDelta());
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                float deltaX = (float)(lerpedPos.x - cameraPos.x);
                float f1 = (float)(lerpedPos.y - cameraPos.y + (double)(target.getHeight() * 0.5F));
                float deltaZ = (float)(lerpedPos.z - cameraPos.z);
                float f3 = Math.max(0.55F, target.getWidth() * 1.1F);
                float f4 = (float)Math.sin(Math.toRadians((double)(this.floatValue46 * 0.7F))) * 8.0F;
                VertexConsumer buffer = consumers.getBuffer(this.classicRenderLayer().apply(CHAIN));
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();

                for (int i = 0; i < 2; i++) {
                    float factor = i == 0 ? this.innerNj2.get() : this.innerNj3.get();
                    if (!(factor <= 0.004F)) {
                        float f6 = f3 * (1.35F - 0.35F * factor);
                        float f7 = (i == 0 ? 26.0F : -26.0F) + f4;
                        this.quaternionf3
                            .rotationY((float)Math.toRadians((double)(this.floatValue46 * 0.5F + (float)i * 90.0F)))
                            .rotateX((float)Math.toRadians((double)f7));
                        int j = Math.max(4, Math.round((float) (Math.PI * 2) * f6 / 0.73599994F));
                        float f8 = this.floatValue46 * 0.004F * (i == 0 ? 1.0F : -1.0F);

                        for (int k = 0; k < 64; k++) {
                            float f9 = (float)k / 64.0F;
                            float f10 = (float)(k + 1) / 64.0F;
                            int l = ColorUtil.multAlpha(this.resolveColor(k * 360 / 64), factor);
                            float f11 = f9 * (float)j + f8;
                            float f12 = f10 * (float)j + f8;
                            this.putChainVertex(buffer, positionMatrix, deltaX, f1, deltaZ, f6, f9, -0.08F, f11, 0.61F, l);
                            this.putChainVertex(buffer, positionMatrix, deltaX, f1, deltaZ, f6, f10, -0.08F, f12, 0.61F, l);
                            this.putChainVertex(buffer, positionMatrix, deltaX, f1, deltaZ, f6, f10, 0.08F, f12, 0.39F, l);
                            this.putChainVertex(buffer, positionMatrix, deltaX, f1, deltaZ, f6, f9, 0.08F, f11, 0.39F, l);
                        }
                    }
                }

                if (this.chainsTrident.getValue()) {
                    this.renderTridentChains(renderEvent, consumers, positionMatrix);
                }
            }
        }
    }

    private void renderSpotlight(RenderEvent renderEvent, Immediate consumers, LivingEntity target, float factor) {
        long now = System.currentTimeMillis();
        float newSpeed = this.newSpeed.getValue();
        float sin = (float)Math.sin((double)this.hurtTime(target) * (Math.PI / 10));
        int from = ColorUtil.multAlpha(this.primaryColor(), factor);
        int to = this.hitColorWithAlpha((int)(255.0F * factor));
        int color = ColorUtil.overCol(from, to, sin);
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        Vec3d lerpedPos = target.getLerpedPos(renderEvent.getTickDelta());
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        float width = target.getWidth();
        float height = target.getHeight();
        this.renderSpotlightBeam(renderEvent, consumers, matrixStack, lerpedPos, cameraPos, color, width, height, factor, newSpeed, now);
    }

    private void drawWaterSegment(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        double var3,
        double var5,
        double var7,
        double var9,
        float width,
        float var12,
        float waterNoise,
        float var14,
        int var15,
        double var16,
        float var18
    ) {
        int i = this.waterColor(var3, var14, var16, var18);
        int j = this.waterColor(var5, var14, var16, var18);
        this.putVertex(
            buffer,
            positionMatrix,
            this.waterX(var3, var7, width, var12, waterNoise, var15, var16),
            this.waterHeight(var7, var12, waterNoise, var16),
            this.waterZ(var3, var7, width, var12, waterNoise, var15, var16),
            i
        );
        this.putVertex(
            buffer,
            positionMatrix,
            this.waterX(var3, var9, width, var12, waterNoise, var15, var16),
            this.waterHeight(var9, var12, waterNoise, var16),
            this.waterZ(var3, var9, width, var12, waterNoise, var15, var16),
            i
        );
        this.putVertex(
            buffer,
            positionMatrix,
            this.waterX(var5, var9, width, var12, waterNoise, var15, var16),
            this.waterHeight(var9, var12, waterNoise, var16),
            this.waterZ(var5, var9, width, var12, waterNoise, var15, var16),
            j
        );
        this.putVertex(
            buffer,
            positionMatrix,
            this.waterX(var5, var7, width, var12, waterNoise, var15, var16),
            this.waterHeight(var7, var12, waterNoise, var16),
            this.waterZ(var5, var7, width, var12, waterNoise, var15, var16),
            j
        );
    }

    private static void drawBoltSegment(
        Matrix4f positionMatrix, BufferBuilder beginLines, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, float var10, float var11
    ) {
        float f = var5 - var2;
        float f1 = var6 - var3;
        float f2 = var7 - var4;
        float length = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
        if (!(length < 1.0E-5F)) {
            float f4 = f / length;
            float f5 = f1 / length;
            float f6 = f2 / length;
            beginLines.vertex(positionMatrix, var2, var3, var4).color(withAlpha(var9, var10)).normal(f4, f5, f6).lineWidth(var8);
            beginLines.vertex(positionMatrix, var5, var6, var7).color(withAlpha(var9, var11)).normal(f4, f5, f6).lineWidth(var8);
        }
    }

    private static void drawColoredQuad(VertexConsumer buffer, Matrix4f positionMatrix, int color, int color2, int color3, int color4, int alpha) {
        buffer.vertex(positionMatrix, -0.5F, -0.5F, 0.0F)
            .color(ColorUtil.replAlpha(color, alpha))
            .texture(0.0F, 1.0F)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
        buffer.vertex(positionMatrix, 0.5F, -0.5F, 0.0F)
            .color(ColorUtil.replAlpha(color2, alpha))
            .texture(1.0F, 1.0F)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
        buffer.vertex(positionMatrix, 0.5F, 0.5F, 0.0F)
            .color(ColorUtil.replAlpha(color3, alpha))
            .texture(1.0F, 0.0F)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
        buffer.vertex(positionMatrix, -0.5F, 0.5F, 0.0F)
            .color(ColorUtil.replAlpha(color4, alpha))
            .texture(0.0F, 0.0F)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
    }

    private void drawLightningArcs(RenderEvent renderEvent, BufferBuilder beginLines, LivingEntity target, float alpha, float progress, float var6) {
        int primaryColor = this.primaryColor();
        float f = (float)(primaryColor >>> 24 & 0xFF);
        int j = ColorUtil.overCol(primaryColor, this.hitColor.getValue(), progress) & 16777215;
        float f1 = f * alpha * var6;
        float f2 = target.getWidth() * 0.75F + 0.16F;
        float height = target.getHeight();
        Vec3d vec = target.getLerpedPos(renderEvent.getTickDelta()).subtract(mc.gameRenderer.getCamera().getCameraPos());
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        matrixStack.push();
        matrixStack.translate(vec.x, vec.y, vec.z);
        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
        float f4 = this.floatValue45;
        int k = (int)(f4 * 6.0F);
        float f5 = f4 * 6.0F - (float)k;

        for (int l = 0; l < 3; l++) {
            float f6 = f4 * 1.3F + (float)l / 3.0F;
            int i1 = (int)Math.floor((double)f6);
            float f7 = f6 - (float)i1;
            float clamped = MathHelper.clamp(f7 / 0.08F, 0.0F, 1.0F);
            float inverseClamped = 1.0F - MathHelper.clamp((f7 - 0.42F) / 0.3F, 0.0F, 1.0F);
            float f10 = clamped * inverseClamped * MathHelper.clamp(0.55F + 0.45F * lightningNoise(l, 900, k * 4), 0.0F, 1.0F);
            if (!(f10 <= 0.01F)) {
                float f11 = height * 0.16F * (float)Math.sin((double)(f4 * 1.7F + (float)l * 2.1F));
                float f12 = lightningNoise(l, 11, i1) * (float) Math.PI;
                float f13 = 0.6F + 0.5F * Math.abs(lightningNoise(l, 12, i1));
                float f14 = lightningNoise(l, 13, i1) >= 0.0F ? 1.0F : -1.0F;
                float f15 = height * (0.85F + 0.05F * lightningNoise(l, 14, i1));
                float f16 = height * 0.67F;
                float f17 = f2 * (1.0F + 0.12F * lightningNoise(l, 15, i1));
                float f18 = f4 * 0.9F;
                float f19 = 0.0F;
                float f20 = 0.0F;
                float f21 = 0.0F;

                for (int j1 = 0; j1 < 4; j1++) {
                    float f22 = (float)j1 / 3.0F;
                    float f23 = f12 + f18 + f14 * f13 * (float) (Math.PI * 2) * f22;
                    float f24 = (float)(Math.cos((double)f23) * (double)f17);
                    float f25 = (float)(Math.sin((double)f23) * (double)f17);
                    float f26 = f15 - f16 * f22 + f11;
                    if (j1 > 0) {
                        int k1 = (l * 131 + j1) * 17 + i1 * 101 | 1;
                        drawJitteredBolt(positionMatrix, beginLines, f19, f20, f21, f24, f26, f25, 22.0F, 0.4F, j, f1, k1, k, f5, f10, alpha);
                        drawJitteredBolt(positionMatrix, beginLines, f19, f20, f21, f24, f26, f25, 10.0F, 1.0F, j, f1, k1, k, f5, f10, alpha);
                        drawJitteredBolt(positionMatrix, beginLines, f19, f20, f21, f24, f26, f25, 9.0F, 1.0F, j, f1, k1, k, f5, f10, alpha);
                    }

                    f19 = f24;
                    f20 = f26;
                    f21 = f25;
                }
            }
        }

        matrixStack.pop();
    }

    private void putSpriteVertex(VertexConsumer buffer, Matrix4f matrix, float var3, float var4, float var5, float var6, int var7) {
        float f = (var5 * 2.0F - 1.0F) * var3;
        float f1 = (1.0F - var6 * 2.0F) * var4;
        buffer.vertex(matrix, f, f1, 0.0F).color(var7).texture(var5, var6);
    }

    private float waterX(double var1, double var3, float width, float var6, float waterNoise, int var8, double var9) {
        double d0 = (double)width + (double)var6 * Math.cos(var3) + Math.sin(var1 * (double)var8 + var9 * 3.0) * 0.03 * (double)waterNoise;
        return (float)(Math.cos(var1) * d0);
    }

    private float waterZ(double var1, double var3, float width, float var6, float waterNoise, int var8, double var9) {
        double d0 = (double)width + (double)var6 * Math.cos(var3) + Math.sin(var1 * (double)var8 + var9 * 3.0) * 0.03 * (double)waterNoise;
        return (float)(Math.sin(var1) * d0);
    }

    private void translateToTarget(MatrixStack matrixStack, LivingEntity target, Vec3d lerpedPos, Vec3d cameraPos, int var5, float var6) {
        matrixStack.translate(
            lerpedPos.x - cameraPos.x, lerpedPos.y - cameraPos.y + (double)(target.getHeight() / 2.0F), lerpedPos.z - cameraPos.z
        );
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
        matrixStack.translate(0.0F, 0.0F, -target.getWidth());
        matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var6 + 180.0F * (float)var5));
    }

    private void putChainVertex(
        VertexConsumer buffer, Matrix4f positionMatrix, float deltaX, float var4, float deltaZ, float var6, float var7, float var8, float var9, float var10, int var11
    ) {
        float f = var7 * (float) (Math.PI * 2);
        this.quaternionf3.transform(MathHelper.cos((double)f) * var6, var8, MathHelper.sin((double)f) * var6, this.vector3f6);
        float f1 = deltaX + this.vector3f6.x;
        float f2 = var4 + this.vector3f6.y;
        float f3 = deltaZ + this.vector3f6.z;
        buffer.vertex(positionMatrix, f1, f2, f3).color(var11).texture(var9, var10);
    }

    private void renderSwords(RenderEvent renderEvent, Immediate consumers, LivingEntity target, float factor) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getCameraPos();
        Vec3d lerpedPos = target.getLerpedPos(renderEvent.getTickDelta());
        double y = lerpedPos.y + (double)target.getHeight() * 0.45;
        double d1 = ((double)target.getWidth() + 0.35) * (double)this.swordRadius.getValue().floatValue();
        long lastTime = System.currentTimeMillis();
        if (this.lastTime51 == 0L) {
            this.lastTime51 = lastTime;
        }

        float f = (float)(lastTime - this.lastTime51) / 1000.0F;
        this.lastTime51 = lastTime;
        if (f > 0.1F) {
            f = 0.1F;
        }

        float f1 = Math.min(2.0F, Math.max(0.2F, f * 60.0F));
        long swordSpeed = Math.max(200L, this.swordSpeed.getValue().longValue());
        if (this.target7 != target) {
            this.target7 = target;
            this.hurtTime2 = target.hurtTime;
            double d2 = (double)(lastTime % swordSpeed) / (double)swordSpeed * (float) (Math.PI * 2);

            for (int k = 0; k < 8; k++) {
                TargetEsp.Inner_mn innerMn = this.innerMns[k];
                double d3 = d2 + (double)((float)k * (float) (Math.PI / 4));
                innerMn.x = lerpedPos.x + Math.cos(d3) * d1;
                innerMn.y = y;
                innerMn.z = lerpedPos.z + Math.sin(d3) * d1;
                innerMn.vx = innerMn.vy = innerMn.vz = 0.0;
                innerMn.roll = 0.0F;
                innerMn.pitch = 0.0F;
                innerMn.initialized = true;
            }
        }

        double d14 = (double)(lastTime % swordSpeed) / (double)swordSpeed * (float) (Math.PI * 2);
        int hurtTime = target.hurtTime;
        boolean flag1 = hurtTime > this.hurtTime2 && hurtTime >= 9;
        this.hurtTime2 = hurtTime;
        float sin = (float)Math.sin((double)this.hurtTime(target) * (Math.PI / 10));
        float swordBobbing = this.swordBobbing.getValue();
        boolean swordPhysics = this.swordPhysics.getValue();

        for (int l = 0; l < 8; l++) {
            TargetEsp.Inner_mn innerMn = this.innerMns[l];
            double d4 = d14 + (double)((float)l * (float) (Math.PI / 4));
            double d5 = Math.sin((double)lastTime * 0.0035 + (double)l * (Math.PI / 4)) * (double)swordBobbing;
            double x = lerpedPos.x + Math.cos(d4) * d1;
            double y2 = y + d5;
            double z = lerpedPos.z + Math.sin(d4) * d1;
            if (flag1) {
                double deltaX = innerMn.x - lerpedPos.x;
                double deltaZ = innerMn.z - lerpedPos.z;
                double length = Math.hypot(deltaX, deltaZ);
                if (length > 0.001) {
                    double d13 = 0.16 + Math.random() * 0.06;
                    innerMn.vx += deltaX / length * d13;
                    innerMn.vz += deltaZ / length * d13;
                    innerMn.vy += 0.07;
                }

                innerMn.roll = innerMn.roll + (float)((Math.random() - 0.5) * 28.0);
            }

            if (swordPhysics) {
                double d15 = 0.22 * (double)f1;
                double d16 = Math.pow(0.78, (double)f1);
                innerMn.vx = (innerMn.vx + (x - innerMn.x) * d15) * d16;
                innerMn.vy = (innerMn.vy + (y2 - innerMn.y) * d15) * d16;
                innerMn.vz = (innerMn.vz + (z - innerMn.z) * d15) * d16;
                innerMn.x = innerMn.x + innerMn.vx * (double)f1;
                innerMn.y = innerMn.y + innerMn.vy * (double)f1;
                innerMn.z = innerMn.z + innerMn.vz * (double)f1;
                float yaw = (float)Math.toRadians((double)camera.getYaw());
                double d12 = -innerMn.vx * Math.cos((double)yaw) - innerMn.vz * Math.sin((double)yaw);
                float clamped = (float)MathHelper.clamp(d12 * 130.0, -42.0, 42.0);
                float clamped2 = (float)MathHelper.clamp(-innerMn.vy * 85.0, -32.0, 32.0);
                innerMn.roll = MathHelper.lerp(0.25F * f1, innerMn.roll, clamped);
                innerMn.pitch = MathHelper.lerp(0.25F * f1, innerMn.pitch, clamped2);
            } else {
                innerMn.x = x;
                innerMn.y = y2;
                innerMn.z = z;
                innerMn.vx = innerMn.vy = innerMn.vz = 0.0;
                innerMn.roll = 0.0F;
                innerMn.pitch = 0.0F;
            }
        }

        MatrixStack matrixStack = renderEvent.getMatrixStack();
        int to = this.hitColorWithAlpha(255);
        float f7 = 0.2F * this.swordSize.getValue();
        float f3 = 0.4F * this.swordSize.getValue();
        int color = ColorUtil.overCol(ColorUtil.multAlpha(this.primaryColor(), factor), to, sin);
        if (this.swordGlow.getValue()) {
            VertexConsumer buffer = consumers.getBuffer(FUNCTION_4.apply(SWORD_GLOW));
            int l1 = ColorUtil.replAlpha(color, (int)(115.0F * factor * (1.0F + sin * 0.65F)));

            for (TargetEsp.Inner_mn innerMn : this.innerMns) {
                this.drawParticle(buffer, matrixStack, camera, cameraPos, innerMn, f7 * 1.35F, f3 * 1.35F, l1);
            }

            consumers.draw(FUNCTION_4.apply(SWORD_GLOW));
        }

        VertexConsumer buffer = consumers.getBuffer(FUNCTION_3.apply(SWORD));
        int i2 = ColorUtil.replAlpha(color, (int)(255.0F * factor));

        for (TargetEsp.Inner_mn innerMn : this.innerMns) {
            this.drawParticle(buffer, matrixStack, camera, cameraPos, innerMn, f7, f3, i2);
        }

        consumers.draw(FUNCTION_3.apply(SWORD));
    }

    private void renderType(RenderEvent renderEvent, Immediate consumers, float factor, float var4, Vec3d cameraPos) {
        if (this.isClassicMode()) {
            this.renderClassic(renderEvent, consumers, var4, cameraPos);
        } else if (factor > 0.001F && this.target != null) {
            Vec3d lerpedPos = this.target.getLerpedPos(renderEvent.getTickDelta());
            double deltaX = lerpedPos.x - cameraPos.x;
            double d1 = lerpedPos.y - cameraPos.y + (double)this.target.getHeight() / 2.0;
            double deltaZ = lerpedPos.z - cameraPos.z;
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            matrixStack.push();
            matrixStack.translate(deltaX, d1, deltaZ);
            matrixStack.scale(var4, var4, var4);
            matrixStack.translate(-deltaX, -d1, -deltaZ);
            String type = this.type.getValue();
            switch (type) {
                case "Ghosts":
                    this.renderGhostType(renderEvent, consumers, factor);
                    break;
                case "Emblem":
                    this.renderEmblem(renderEvent, consumers, factor);
                    break;
                case "Halo":
                    this.renderHalo(renderEvent, consumers, factor);
                    break;
                case "Cubes":
                    this.renderCubes(renderEvent, consumers, factor);
                    break;
                case "Swords":
                    this.renderSwords(renderEvent, consumers, this.target, factor);
                    break;
                case "Pentagram":
                    this.renderPentagram(renderEvent, consumers, this.target, factor);
                    break;
                case "Lightning":
                    this.renderLightning(renderEvent, this.target, factor);
                    break;
                case "Missiles":
                    this.warheadsRenderer
                        .render(
                            matrixStack,
                            consumers,
                            this.target,
                            this.warheadCount.getValue(),
                            this.warheadDistance.getValue(),
                            this.warheadSize.getValue(),
                            this.warheadSpin.getValue(),
                            this.warheadSpeed.getValue(),
                            this.warheadShards.getValue(),
                            this.warheadTint.getValue(),
                            this.primaryColor(),
                            this.resolveColor(180),
                            factor,
                            renderEvent.getTickDelta()
                        );
                    break;
                case "Orbit Ring":
                    this.orbitRingRenderer
                        .renderOrbitRing(
                            matrixStack,
                            consumers,
                            this.target,
                            this.donutRadius.getValue(),
                            this.donutSpeed.getValue(),
                            this.donutThickness.getValue(),
                            this.donutTilt.getValue(),
                            this.primaryColor(),
                            this.resolveColor(180),
                            factor,
                            renderEvent.getTickDelta(),
                            this.glowThroughWalls.getValue()
                        );
                    break;
                case "Ghost Ring":
                    this.ghostsRenderer
                        .render(
                            matrixStack,
                            consumers,
                            this.target,
                            true,
                            GhostsRenderer.Mode_sn.LOOP,
                            Math.round(this.ghostRingCount.getValue()),
                            this.ghostRingRadius.getValue(),
                            this.ghostRingSpeed.getValue(),
                            1.0F,
                            this.ghostRingThickness.getValue(),
                            this.ghostRingGlow.getValue(),
                            this.lightningColor(0),
                            this.lightningColor(180),
                            factor,
                            renderEvent.getTickDelta(),
                            this.glowThroughWalls.getValue()
                        );
                    break;
                case "Crystals":
                    this.glowTargetRenderer
                        .render(
                            matrixStack,
                            consumers,
                            this.target,
                            Math.round(this.crystalCount.getValue()),
                            this.crystalSize.getValue(),
                            this.crystalSpeed.getValue(),
                            this.crystalSpread.getValue(),
                            this.crystalThroughWalls.getValue(),
                            this.primaryColor(),
                            this.resolveColor(180),
                            factor,
                            renderEvent.getTickDelta()
                        );
                    break;
                case "Spotlight":
                    this.renderSpotlight(renderEvent, consumers, this.target, factor);
            }

            matrixStack.pop();
        }
    }

    private void renderLightning(RenderEvent renderEvent, LivingEntity target, float alpha) {
        long now = System.nanoTime();
        float f = this.lastTime52 == 0L ? 0.016666668F : Math.min((float)(now - this.lastTime52) / 1.0E9F, 0.05F);
        this.lastTime52 = now;
        this.floatValue45 += f;
        this.innerNj.setForward(this.isTargetVisible(target));
        float f1 = this.lightningThroughWalls.getValue() ? this.innerNj.get() : 0.0F;
        float f2 = this.hurtTime(target);
        float sin = (float)Math.sin((double)(f2 * (float) (Math.PI / 10)));
        this.drawLightningPass(renderEvent, target, alpha, sin, 1.0F, false);
        if (f1 > 0.01F) {
            this.drawLightningPass(renderEvent, target, alpha, sin, f1, true);
        }
    }

    private void renderEmblem(RenderEvent renderEvent, Immediate consumers, float factor) {
        float f = this.hurtTime(this.target);
        float sin = (float)Math.sin((double)f * (Math.PI / 10));
        this.easedAnimation.update();
        if ((double)sin != this.easedAnimation.getToValue()) {
            this.easedAnimation.run((double)sin, 0.09F, Easings.SINE_OUT);
        }

        float progress = this.easedAnimation.get();
        int to = this.hitColorWithAlpha((int)(255.0F * factor));
        int color = ColorUtil.overCol(ColorUtil.multAlpha(this.resolveColor(0), factor), to, progress);
        int color2 = ColorUtil.overCol(ColorUtil.multAlpha(this.resolveColor(90), factor), to, progress);
        int color3 = ColorUtil.overCol(ColorUtil.multAlpha(this.resolveColor(180), factor), to, progress);
        int color4 = ColorUtil.overCol(ColorUtil.multAlpha(this.resolveColor(360), factor), to, progress);
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        String typeImages = this.typeImages.getValue();

        Identifier id = switch (typeImages) {
            case "Brackets" -> MARKER;
            case "Rings" -> TARGETS;
            case "Corners" -> TARGET1;
            case "Ring Arrows" -> TARGETESP1;
            case "Frame" -> TARGETESP2;
            case "Chevron Ring" -> TARGETESP3;
            case "Star" -> DAVIDSTAR;
            case "Flag" -> ISRAEL;
            default -> TARGET;
        };
        VertexConsumer buffer = consumers.getBuffer(ROMB_ESP.apply(id));
        Vec3d lerpedPos = this.target.getLerpedPos(renderEvent.getTickDelta());
        double x = lerpedPos.x;
        double y = lerpedPos.y;
        double z = lerpedPos.z;
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        matrixStack.push();
        matrixStack.translate(x - cameraPos.x, y - cameraPos.y + (double)(this.target.getHeight() / 1.75F), z - cameraPos.z);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
        if (this.emblemMotion.is("Spin")) {
            float f3 = (float)((double)(Util.getMeasuringTimeMs() - this.lastTime54) / this.speed_2.getValue().doubleValue() * 180.0 % 360.0);
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f3));
        }

        float f4 = this.size_2.getValue() * (0.92F + 0.08F * factor + 0.12F * progress);
        matrixStack.scale(f4, f4, 1.0F);
        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
        drawColoredQuad(buffer, positionMatrix, color, color2, color3, color4, (int)(255.0F * factor));
        matrixStack.pop();
    }

    private void renderFireflies(RenderEvent renderEvent, Immediate consumers, float factor) {
        int fireflyCount = this.fireflyCount.getValue().intValue();
        if (fireflyCount > 0) {
            double d0 = (double)(System.currentTimeMillis() - LAST_TIME_3) / 1000.0 * (double)this.fireflySpeed.getValue().floatValue();
            Vec3d lerpedPos = this.target.getLerpedPos(renderEvent.getTickDelta());
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            float height = this.target.getHeight();
            double d1 = lerpedPos.y + (double)height * 0.5;
            double d2 = (double)this.fireflyRadius.getValue().floatValue() + (double)this.target.getWidth() * 0.5;
            float fireflySize = this.fireflySize.getValue();
            int fireflyTrail = this.fireflyTrail.getValue().intValue();
            long now = System.currentTimeMillis();
            Camera camera = mc.gameRenderer.getCamera();
            Quaternionf quaternionf = RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw());
            Quaternionf quaternionf2 = RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch());
            VertexConsumer buffer = consumers.getBuffer(ROMB_ESP.apply(PARTICLES2));
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            float sin = (float)Math.sin((double)this.hurtTime(this.target) * (Math.PI / 10));
            int to = this.hitColorWithAlpha((int)(255.0F * factor));

            for (int i1 = 0; i1 < fireflyCount; i1++) {
                TargetEsp.Inner_jo innerJo = this.innerJos[i1];
                double d3 = d0 * innerJo.speedMultiplier + innerJo.phase;
                double d4 = d2 * (0.7 + 0.3 * Math.sin(d3 * 0.55 + innerJo.radiusPhase));
                double d5 = lerpedPos.x + Math.cos(d3) * d4;
                double d6 = lerpedPos.z + Math.sin(d3) * d4;
                double d7 = d1 + Math.sin(d3 * 0.8 + innerJo.heightPhase) * (double)height * 0.45 + Math.cos(d3) * d4 * innerJo.tilt;
                this.recordTrail(innerJo, d5, d7, d6, now, fireflyTrail);
                float f3 = 0.7F + 0.3F * (float)Math.sin(d0 * 5.0 + innerJo.phase * 4.0);
                int color = this.resolveColor(i1 * 360 / fireflyCount);
                int color2 = ColorUtil.overCol(ColorUtil.multAlpha(color, factor), to, sin);
                if (fireflyTrail > 1 && innerJo.trailCount > 1) {
                    for (int l1 = 0; l1 < innerJo.trailCount; l1++) {
                        float f4 = (float)(l1 + 1) / (float)innerJo.trailCount;
                        int color3 = ColorUtil.replAlpha(color2, (int)(140.0F * f4 * f4 * factor));
                        this.drawBillboard(
                            matrixStack,
                            buffer,
                            quaternionf,
                            quaternionf2,
                            innerJo.trailX[l1] - cameraPos.x,
                            innerJo.trailY[l1] - cameraPos.y,
                            innerJo.trailZ[l1] - cameraPos.z,
                            fireflySize * 1.6F * (0.35F + 0.65F * f4),
                            color3
                        );
                    }
                }

                this.drawBillboard(
                    matrixStack,
                    buffer,
                    quaternionf,
                    quaternionf2,
                    d5 - cameraPos.x,
                    d7 - cameraPos.y,
                    d6 - cameraPos.z,
                    fireflySize * 2.2F,
                    ColorUtil.replAlpha(color2, (int)(255.0F * factor * f3))
                );
            }
        }
    }

    public boolean isClassicMode() {
        String type = this.type.getValue();

        return switch (type) {
            case "Chains", "Discs", "Water Ring", "Crossed Blades" -> true;
            default -> false;
        };
    }

    public boolean isClassic3DMode() {
        return this.isClassicMode() && !this.type.is("Crossed Blades");
    }

    @Subscribe
    public void onTridentHit(TridentHitEvent tridentHitEvent) {
        if (this.attachToProjectiles.getValue()) {
            LivingEntity target = tridentHitEvent.getTarget();
            if (target instanceof LivingEntity) {
                this.target9 = target;
                this.lastTime53 = System.currentTimeMillis();
                this.tridentEntity = null;
            }
        }
    }

    public static float lightningNoise(int var0, int var1, int var2) {
        int i = var0 * 374761393 + var1 * 668265263 + var2 * 1274126177;
        i = (i ^ i >>> 13) * 1274126177;
        i ^= i >>> 16;
        return (float)(i & 65535) / 32768.0F - 1.0F;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.bufferAllocator42.clear();
        this.resetTarget();
        this.livingEntity = null;
        this.tridentEntity = null;
        this.target9 = null;
        this.lastTime53 = 0L;
        this.innerNj.setForward(false);
        this.lastTime52 = 0L;
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.world != null && mc.player != null) {
            this.alpha.update();
            LivingEntity target = this.findTarget();
            if (target != null && this.onlyOnAim.getValue() && !this.isUnderCrosshair(target)) {
                target = null;
            }

            long now = Util.getMeasuringTimeMs();
            float tickDelta = renderEvent.getTickDelta();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            List<String> pickedValues = this.type.pickedValues();
            if (target != null) {
                if (target != this.target) {
                    if (this.target != null
                        && this.vec3d6 != null
                        && this.alpha.get() > 0.01F
                        && !this.onlyOnAim.getValue()
                        && (pickedValues.size() != 1 || !this.type.is("Crossed Blades"))) {
                        this.vec3d7 = this.vec3d6;
                        this.floatValue44 = (this.target.getWidth() * 0.5F + 0.2F) * this.espSize.getValue();
                        this.alpha2 = this.alpha.get();
                        this.lastTime50 = now;
                    }

                    this.alpha.set((double)Math.min(this.alpha.get(), 0.45F));
                    this.resetAnimations();
                    this.target = target;
                }

                this.vec3d6 = this.target.getLerpedPos(tickDelta).add(0.0, (double)this.target.getHeight() * 0.5, 0.0);
            }

            this.forward2 = target != null;
            if (target != null) {
                this.target8 = target;
            }

            int target2 = this.forward2 ? 1 : 0;
            if (this.alpha.getToValue() != (double)target2) {
                this.alpha.run((double)target2, 0.15F, Easings.SINE_OUT);
            }

            float alpha = this.alpha.get();
            if (target2 == 0 && alpha <= 0.001F && this.target != null) {
                this.target = null;
                this.vec3d6 = null;
                this.resetAnimations();
                this.warheadsRenderer.clear();
            }

            GlowScene glowScene = null;
            if (this.shaderGlow.getValue() && alpha > 0.001F && this.target != null) {
                glowScene = GlowScene.getInstance();
                glowScene.captureBefore();
            }

            this.tickDelta = tickDelta;
            Immediate consumers = this.immediate4;
            float f2 = this.distanceScale(now, tickDelta) * this.espSize.getValue();
            if (!pickedValues.contains("Ghosts") && !pickedValues.contains("Ghost Ring")) {
                this.renderFadingRing(renderEvent.getMatrixStack(), consumers, cameraPos, now);
            } else {
                this.vec3d7 = null;
            }

            try {
                for (String pickedValue : pickedValues) {
                    if (pickedValues.size() > 1) {
                        this.type.pretend(pickedValue);
                    }

                    this.progress2 = this.hurtPulse(this.target);
                    this.renderType(renderEvent, consumers, alpha, f2, cameraPos);
                }
            } finally {
                this.progress2 = 0.0F;
                this.type.pretend(null);
            }

            consumers.draw();
            if (glowScene != null) {
                glowScene.finish(this.primaryColor(), this.glowRadius.getValue(), this.glowStrength.getValue(), 1.2F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (this.type.is("Crossed Blades")) {
            LivingEntity target = this.target8;
            if (target != null && mc.world != null && mc.player != null) {
                Vec3d pos = target.getLerpedPos(displayEvent.getPartialTicks()).add(0.0, (double)target.getHeight() / 2.0 + 0.2, 0.0);
                boolean flagx = this.recentlyBrokeShield(target);
                this.innerNj6.setForward(this.forward2);
                if (!this.innerNj6.finished(false)) {
                    this.innerNj7.setForward(this.innerNj6.finished() && this.innerNj6.isForward() && this.forward2);
                    if (this.innerNj12.finished()) {
                        this.innerNj12.setForward(!this.innerNj12.isForward());
                    }

                    this.innerNj13.setForward(this.innerNj12.isForward());
                    this.innerNj14.setForward(this.forward2 && target.hurtTime >= 5);
                    this.innerNj11.setForward(this.forward2 && flagx);
                    this.innerNj9.setForward(this.innerNj11.finished() && this.innerNj11.isForward());
                    this.innerNj10.setForward(this.innerNj9.finished() && this.innerNj9.isForward());
                    this.innerNj8.setForward(this.innerNj10.finished() && this.innerNj10.isForward() || this.forward2 && !flagx);
                    if (MathUtil.isInFrontOfCamera(pos)) {
                        Vec3d vec = MathUtil.worldSpaceToScreenSpace(pos);
                        if (vec.z > 0.0 && vec.z < 1.0 && Double.isFinite(vec.x) && Double.isFinite(vec.y)) {
                            this.floatValue47 = (float)vec.x;
                            this.floatValue48 = (float)vec.y;
                            float alpha = this.innerNj6.get();
                            float f1 = this.innerNj7.get();
                            float f2 = this.innerNj14.get();
                            float f3 = this.innerNj11.get();
                            float f4 = this.innerNj10.get();
                            float f5 = this.innerNj12.get();
                            float f6 = this.innerNj8.get();
                            float sin = (float)Math.sin((double)this.hurtTime(target) * (Math.PI / 10));
                            int color = ColorUtil.overCol(this.baseColor(0), this.hitColor.getValue(), sin);
                            int color2 = ColorUtil.overCol(this.baseColor(180), this.hitColor.getValue(), sin);
                            int k = ColorUtil.replAlpha(color, alpha);
                            int l = ColorUtil.replAlpha(color2, alpha);
                            float f8 = 50.0F;
                            float f9 = -45.0F + 45.0F * f1 - 2.5F + 5.0F * f5 + 15.0F * f2 - 25.0F * f3;
                            float f10 = -f8 + f8 / 2.0F * f1 + 5.0F * f2 - 35.0F * f3 + 35.0F * f4;
                            this.drawRotatedSprite(SWORD_2, f10, f10, f8, f9, k);
                            float f11 = 315.0F - 45.0F * f1 + 2.5F - 5.0F * f5 - 15.0F * f2 + 25.0F * f3;
                            float f12 = -f8 / 2.0F * f1 - 5.0F * f2 + 35.0F * f3 - 35.0F * f4;
                            this.drawRotatedSprite(SWORD_2, f12, f12, f8, f11, l);
                            if (this.innerNj11.isForward()) {
                                int i1 = ColorUtil.replAlpha(color2, alpha * (1.0F - f6));
                                float f13 = -f8 / 2.0F + f8 / 2.0F * f6;
                                this.drawRotatedSprite(SHIELDRIGHT, f13, -f8 / 2.0F, f8, 0.0F, i1);
                                float f14 = -f8 / 2.0F + f8 / 2.0F * f6;
                                this.drawRotatedSprite(SHIELDDOWN, -f8 / 2.0F, f14, f8, 0.0F, i1);
                                float f15 = -f8 / 2.0F - f8 / 2.0F * f6;
                                this.drawRotatedSprite(SHIELDLEFT, f15, -f8 / 2.0F, f8, 0.0F, i1);
                            }

                            int j1 = ColorUtil.replAlpha(color, f1 * alpha * 0.5F);
                            this.drawRotatedSprite(GLOW_6, -f8 * 1.5F, -f8 * 1.5F, f8 * 3.0F, 0.0F, j1);
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (attackEvent.getTarget() instanceof LivingEntity living) {
            if (this.trackAttacked.getValue()) {
                this.livingEntity = living;
                this.lastTime49 = System.currentTimeMillis();
            }

            if (this.type.is("Missiles")) {
                this.warheadsRenderer.requestLaunch(living);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        GlowScene.getInstance().invalidate();
        this.resetTarget();
        this.livingEntity = null;
        this.tridentEntity = null;
        this.target9 = null;
        this.innerNj.setForward(false);
        this.lastTime52 = 0L;
    }

    private void renderClassic(RenderEvent renderEvent, Immediate consumers, float var3, Vec3d cameraPos) {
        float classicSpeed = this.classicSpeed.getValue();
        this.floatValue46 = (float)((double)(System.currentTimeMillis() - LAST_TIME_3) / 1000.0 * 80.0 * (double)(classicSpeed / 10.0F));
        LivingEntity target = this.target8;
        MatrixStack matrixStack = renderEvent.getMatrixStack();
        matrixStack.push();
        if (target != null) {
            Vec3d lerpedPos = target.getLerpedPos(renderEvent.getTickDelta());
            double deltaX = lerpedPos.x - cameraPos.x;
            double d1 = lerpedPos.y - cameraPos.y + (double)target.getHeight() / 2.0;
            double deltaZ = lerpedPos.z - cameraPos.z;
            matrixStack.translate(deltaX, d1, deltaZ);
            matrixStack.scale(var3, var3, var3);
            matrixStack.translate(-deltaX, -d1, -deltaZ);
        }

        String type = this.type.getValue();
        switch (type) {
            case "Chains":
                this.renderChains(renderEvent, consumers);
                break;
            case "Discs":
                this.renderDiscs(renderEvent, consumers);
                break;
            case "Water Ring":
                this.renderWaterRing(renderEvent, consumers);
        }

        matrixStack.pop();
    }

    static {
        for (int i = 0; i <= 360; i++) {
            double d0 = Math.toRadians((double)i);
            FLOAT_VALUES_10[i] = (float)Math.cos(d0);
            FLOAT_VALUES_11[i] = (float)Math.sin(d0);
        }

        LAST_TIME_3 = System.currentTimeMillis();
        DOUBLE_UNARY_OPERATOR = var0x -> 1.0 + 3.70158 * Math.pow(var0x - 1.0, 3.0) + 2.70158 * Math.pow(var0x - 1.0, 2.0);
        DOUBLE_UNARY_OPERATOR_2 = var0x -> 1.0 + 2.70158 * Math.pow(var0x - 1.0, 3.0) + 1.70158 * Math.pow(var0x - 1.0, 2.0);
        DOUBLE_UNARY_OPERATOR_3 = var0x -> -(Math.cos(Math.PI * var0x) - 1.0) / 2.0;
        DOUBLE_UNARY_OPERATOR_4 = var0x -> var0x < 0.5 ? 4.0 * var0x * var0x * var0x : 1.0 - Math.pow(-2.0 * var0x + 2.0, 3.0) / 2.0;
        VECTOR3F = new Vector3f(0.0F, 1.0F, 0.0F);
        RENDER_PIPELINE_29 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "ring_esp_fill"))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(BlendFunction.LIGHTNING)
                .build()
        );
        RENDER_PIPELINE_30 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "ring_esp_line"))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(BlendFunction.LIGHTNING)
                .build()
        );
        RENDER_LAYER_25 = RenderLayer.of("ring_esp_fill", RenderSetup.builder(RENDER_PIPELINE_29).expectedBufferSize(65536).build());
        RENDER_LAYER_26 = RenderLayer.of("ring_esp_line", RenderSetup.builder(RENDER_PIPELINE_30).expectedBufferSize(16384).build());
        ROMB_ESP_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
                .withLocation("pipeline/wtex")
                .withVertexShader("core/position_tex_color")
                .withFragmentShader("core/position_tex_color")
                .withSampler("Sampler0")
                .withBlend(BlendFunction.LIGHTNING)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withCull(false)
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .build()
        );
        ROMB_ESP = Util.memoize(
            id -> {
                RenderSetup renderSetup = RenderSetup.builder(ROMB_ESP_PIPELINE)
                    .texture("Sampler0", id)
                    .translucent()
                    .expectedBufferSize(1536)
                    .build();
                return RenderLayer.of("wtex", renderSetup);
            }
        );
        RENDER_PIPELINE_31 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
                .withLocation("pipeline/sword_esp")
                .withVertexShader("core/position_tex_color")
                .withFragmentShader("core/position_tex_color")
                .withSampler("Sampler0")
                .withBlend(BlendFunction.TRANSLUCENT)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .build()
        );
        RENDER_PIPELINE_32 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
                .withLocation("pipeline/sword_esp_glow")
                .withVertexShader("core/position_tex_color")
                .withFragmentShader("core/position_tex_color")
                .withSampler("Sampler0")
                .withBlend(BlendFunction.LIGHTNING)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .build()
        );
        FUNCTION_3 = Util.memoize(
            id -> RenderLayer.of(
                    "sword_esp_translucent",
                    RenderSetup.builder(RENDER_PIPELINE_31).texture("Sampler0", id).translucent().expectedBufferSize(2048).build()
                )
        );
        FUNCTION_4 = Util.memoize(
            id -> RenderLayer.of(
                    "sword_esp_glow",
                    RenderSetup.builder(RENDER_PIPELINE_32).texture("Sampler0", id).translucent().expectedBufferSize(2048).build()
                )
        );
        RENDER_PIPELINE_33 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
                .withLocation("pipeline/pentagram_esp")
                .withVertexShader("core/position_tex_color")
                .withFragmentShader("core/position_tex_color")
                .withSampler("Sampler0")
                .withBlend(BlendFunction.LIGHTNING)
                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .build()
        );
        RENDER_PIPELINE_34 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
                .withLocation("pipeline/pentagram_esp_through")
                .withVertexShader("core/position_tex_color")
                .withFragmentShader("core/position_tex_color")
                .withSampler("Sampler0")
                .withBlend(BlendFunction.LIGHTNING)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                .build()
        );
        FUNCTION_5 = Util.memoize(
            id -> RenderLayer.of(
                    "pentagram_esp", RenderSetup.builder(RENDER_PIPELINE_33).texture("Sampler0", id).expectedBufferSize(32768).build()
                )
        );
        FUNCTION_6 = Util.memoize(
            id -> RenderLayer.of(
                    "pentagram_esp_through", RenderSetup.builder(RENDER_PIPELINE_34).texture("Sampler0", id).expectedBufferSize(32768).build()
                )
        );
        RENDER_PIPELINE_35 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "classic_torus_occluded"))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(BlendFunction.TRANSLUCENT)
                .build()
        );
        RENDER_PIPELINE_36 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "classic_torus_through"))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(BlendFunction.TRANSLUCENT)
                .build()
        );
        RENDER_LAYER_27 = RenderLayer.of("classic_torus_occluded", RenderSetup.builder(RENDER_PIPELINE_35).expectedBufferSize(65536).build());
        RENDER_LAYER_28 = RenderLayer.of("classic_torus_through", RenderSetup.builder(RENDER_PIPELINE_36).expectedBufferSize(65536).build());
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_jo {
        public final double phase;
        public final double radiusPhase;
        public final double heightPhase;
        public final double speedMultiplier;
        public final double tilt;
        public final double[] trailX = new double[40];
        public final double[] trailY = new double[40];
        public final double[] trailZ = new double[40];
        public int trailCount;
        public long lastSample;

        public Inner_jo(int var1) {
            Random random = new Random((long)var1 * 7919L + 17L);
            this.phase = random.nextDouble() * Math.PI * 2.0;
            this.radiusPhase = random.nextDouble() * Math.PI * 2.0;
            this.heightPhase = random.nextDouble() * Math.PI * 2.0;
            double d0 = random.nextBoolean() ? 1.0 : -1.0;
            this.speedMultiplier = d0 * (0.75 + random.nextDouble() * 0.5);
            this.tilt = (random.nextDouble() - 0.5) * 0.7;
        }
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_mn {
        public double x;
        public double y;
        public double z;
        public double vx;
        public double vy;
        public double vz;
        public float roll;
        public float pitch;
        public boolean initialized;
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_nj {
        private final int intValue;
        private final DoubleUnaryOperator doubleUnaryOperator;
        private boolean forward;
        private long longValue;

        public Inner_nj(int var1, DoubleUnaryOperator doubleUnaryOperator) {
            this.intValue = var1;
            this.doubleUnaryOperator = doubleUnaryOperator;
            this.reset();
        }

        public void reset() {
            this.forward = false;
            this.longValue = System.currentTimeMillis() - (long)this.intValue;
        }

        public float get() {
            long elapsed = System.currentTimeMillis() - this.longValue;
            double d0 = Math.min(1.0, Math.max(0.0, (double)elapsed / (double)this.intValue));
            double d1 = this.doubleUnaryOperator.applyAsDouble(d0);
            return (float)(this.forward ? d1 : 1.0 - d1);
        }

        public boolean finished() {
            return this.finished(this.forward);
        }

        public boolean finished(boolean forward) {
            return System.currentTimeMillis() - this.longValue >= (long)this.intValue && this.forward == forward;
        }

        public boolean isForward() {
            return this.forward;
        }

        public void setForward(boolean forward) {
            if (forward != this.forward) {
                long now = System.currentTimeMillis();
                long elapsed = now - this.longValue;
                this.longValue = now - ((long)this.intValue - Math.min((long)this.intValue, elapsed));
                this.forward = forward;
            }
        }
    }
}
