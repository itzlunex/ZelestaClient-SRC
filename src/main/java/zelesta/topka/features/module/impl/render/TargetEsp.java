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
        .setVisible(() -> this.priv_aajv() && !this.ghostType.is("Weave"));
    public NumberSetting ghostTrail = new NumberSetting(this, "Ghost trail", 1.0F, 0.3F, 2.5F, 0.05F).setVisible(this::priv_aajv);
    public NumberSetting fireflyCount = new NumberSetting(this, "Fireflies", 12.0F, 3.0F, 40.0F, 1.0F).setVisible(this::priv_yjv);
    public NumberSetting fireflyRadius = new NumberSetting(this, "Firefly radius", 0.8F, 0.2F, 2.5F, 0.05F).setVisible(this::priv_yjv);
    public NumberSetting fireflySize = new NumberSetting(this, "Firefly size", 0.08F, 0.02F, 0.3F, 0.01F).setVisible(this::priv_yjv);
    public NumberSetting fireflyTrail = new NumberSetting(this, "Firefly trail", 18.0F, 0.0F, 40.0F, 1.0F).setVisible(this::priv_yjv);
    public NumberSetting fireflySpeed = new NumberSetting(this, "Firefly speed", 1.0F, 0.1F, 3.0F, 0.1F).setVisible(this::priv_yjv);
    public ModeSetting typeImages = new ModeSetting(this, "Emblem type", "Crosshair", "Brackets", "Corners").setVisible(() -> this.type.is("Emblem"));
    public NumberSetting sizeGlow = new NumberSetting(this, "Ghost glow", 1.0F, 0.0F, 2.0F, 0.05F).setVisible(this::priv_aajv);
    public NumberSetting sizeGlowOFF = new NumberSetting(this, "Ghost size", 1.0F, 0.4F, 2.5F, 0.05F).setVisible(this::priv_aajv);
    public BooleanSetting glowThroughWalls = new BooleanSetting(this, "Glow through walls", false)
        .setVisible(() -> this.priv_aajv() || this.type.is("Orbit Ring") || this.type.is("Ghost Ring"));
    public BooleanSetting trackAttacked = new BooleanSetting(this, "Track attacked", true);
    private float floatValue;
    private long longValue;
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
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/visuals/particles_1.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/visuals/particles_2.png");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "textures/visuals/target.png");
    private static final Identifier IDENTIFIER_4 = Identifier.of("client", "textures/visuals/marker.png");
    private static final Identifier IDENTIFIER_5 = Identifier.of("client", "textures/visuals/targets.png");
    private static final Identifier IDENTIFIER_6 = Identifier.of("client", "textures/visuals/target1.png");
    private static final Identifier IDENTIFIER_7 = Identifier.of("client", "textures/visuals/sword.png");
    private static final Identifier IDENTIFIER_8 = Identifier.of("client", "textures/visuals/sword_glow.png");
    private static final Identifier IDENTIFIER_9 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier IDENTIFIER_10 = Identifier.of("client", "textures/visuals/masks/chain.png");
    private static final Identifier IDENTIFIER_11 = Identifier.of("client", "textures/visuals/jumpcircle/bubble.png");
    private static final Identifier IDENTIFIER_12 = Identifier.of("client", "textures/visuals/jumpcircle/bubble2.png");
    private static final Identifier IDENTIFIER_13 = Identifier.of("client", "textures/visuals/masks/freetargetesp/sword.png");
    private static final Identifier IDENTIFIER_14 = Identifier.of("client", "textures/visuals/masks/freetargetesp/shieldright.png");
    private static final Identifier IDENTIFIER_15 = Identifier.of("client", "textures/visuals/masks/freetargetesp/shielddown.png");
    private static final Identifier IDENTIFIER_16 = Identifier.of("client", "textures/visuals/masks/freetargetesp/shieldleft.png");
    private static final Identifier IDENTIFIER_17 = Identifier.of("client", "textures/visuals/pentagram_circle1.png");
    private static final Identifier IDENTIFIER_18 = Identifier.of("client", "textures/visuals/pentagram_circle2.png");
    private static final Identifier IDENTIFIER_19 = Identifier.of("client", "textures/visuals/targetesps/targetesp1.jpg");
    private static final Identifier IDENTIFIER_20 = Identifier.of("client", "textures/visuals/targetesps/targetesp2.jpg");
    private static final Identifier IDENTIFIER_21 = Identifier.of("client", "textures/visuals/targetesps/targetesp3.png");
    private static final Identifier IDENTIFIER_22 = Identifier.of("client", "textures/visuals/targetesps/davidstar.png");
    private static final Identifier IDENTIFIER_23 = Identifier.of("client", "textures/visuals/targetesps/israel.png");
    private static final float[] FLOAT_VALUES = new float[361];
    private static final float[] FLOAT_VALUES_2 = new float[361];
    private final BufferAllocator bufferAllocator = new BufferAllocator(262144);
    private final Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
    private static final long LONG_VALUE;
    private static final long LONG_VALUE_2 = 1200L;
    private static final long LONG_VALUE_3 = 160L;
    private static final long LONG_VALUE_4 = 350L;
    private static final long LONG_VALUE_5 = 600L;
    private static final int INT_VALUE = 40;
    private static final int INT_VALUE_2 = 40;
    private static final int INT_VALUE_3 = 4;
    private static final int INT_VALUE_4 = 3;
    private static final int INT_VALUE_5 = 4;
    private static final float FLOAT_VALUE = 6.0F;
    private static final int INT_VALUE_6 = -7713281;
    private float floatValue2;
    private float floatValue3;
    private LivingEntity livingEntity = null;
    private long longValue2 = 0L;
    private final TargetEsp.Inner_jo[] innerJos = new TargetEsp.Inner_jo[40];
    private Vec3d vec3d;
    private Vec3d vec3d2;
    private float floatValue4;
    private float floatValue5;
    private long longValue3;
    private static final int INT_VALUE_7 = 8;
    private static final int INT_VALUE_8 = 3;
    private static final int INT_VALUE_9 = 8;
    private final Matrix4f matrix4f = new Matrix4f();
    private final Matrix4f matrix4f2 = new Matrix4f();
    private static final int INT_VALUE_10 = 64;
    private static final float FLOAT_VALUE_2 = 0.16F;
    private static final float FLOAT_VALUE_3 = 4.6F;
    private static final float FLOAT_VALUE_4 = 0.39F;
    private static final float FLOAT_VALUE_5 = 0.61F;
    private final Quaternionf quaternionf = new Quaternionf();
    private final Vector3f vector3f = new Vector3f();
    private final TargetEsp.Inner_mn[] innerMns = new TargetEsp.Inner_mn[8];
    private LivingEntity livingEntity2 = null;
    private int intValue = 0;
    private long longValue4 = 0L;
    private final TargetEsp.Inner_nj innerNj;
    private float floatValue6;
    private long longValue5;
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
    private float floatValue7;
    private LivingEntity livingEntity3;
    private boolean flag;
    private TridentEntity tridentEntity;
    private LivingEntity livingEntity4;
    private long longValue6;
    private float floatValue8;
    private float floatValue9;
    private final WarheadsRenderer warheadsRenderer;
    private final OrbitRingRenderer orbitRingRenderer;
    private final GhostsRenderer ghostsRenderer;
    private final GhostsRenderer ghostsRenderer2;
    private final GlowTargetRenderer glowTargetRenderer;
    public LivingEntity target;
    public EasedAnimation alpha;
    public EasedAnimation alpha_2;
    private final EasedAnimation easedAnimation;
    private final long longValue7;
    private final Quaternionf quaternionf2;
    private final Vector3f vector3f2;
    private float[] floatValues;
    private float[] floatValues2;
    private float[] floatValues3;
    private static final Vector3f VECTOR3F;
    private static final RenderPipeline RENDER_PIPELINE;
    private static final RenderPipeline RENDER_PIPELINE_2;
    private static final RenderLayer RENDER_LAYER;
    private static final RenderLayer RENDER_LAYER_2;
    public static final RenderPipeline ROMB_ESP_PIPELINE;
    public static final Function<Identifier, RenderLayer> ROMB_ESP;
    private static final RenderPipeline RENDER_PIPELINE_3;
    private static final RenderPipeline RENDER_PIPELINE_4;
    private static final Function<Identifier, RenderLayer> FUNCTION;
    private static final Function<Identifier, RenderLayer> FUNCTION_2;
    private static final RenderPipeline RENDER_PIPELINE_5;
    private static final RenderPipeline RENDER_PIPELINE_6;
    private static final Function<Identifier, RenderLayer> FUNCTION_3;
    private static final Function<Identifier, RenderLayer> FUNCTION_4;
    private static final RenderPipeline RENDER_PIPELINE_7;
    private static final RenderPipeline RENDER_PIPELINE_8;
    private static final RenderLayer RENDER_LAYER_3;
    private static final RenderLayer RENDER_LAYER_4;

    public TargetEsp() {
        this.innerNj = new TargetEsp.Inner_nj(350, DOUBLE_UNARY_OPERATOR_4);
        this.floatValue6 = 0.0F;
        this.longValue5 = 0L;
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
        this.floatValue7 = 0.0F;
        this.livingEntity3 = null;
        this.flag = false;
        this.tridentEntity = null;
        this.livingEntity4 = null;
        this.longValue6 = 0L;
        this.floatValue8 = 0.0F;
        this.floatValue9 = 0.0F;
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
        this.longValue7 = Util.getMeasuringTimeMs();
        this.quaternionf2 = new Quaternionf();
        this.vector3f2 = new Vector3f();
        this.floatValues = new float[30];
        this.floatValues2 = new float[30];
        this.floatValues3 = new float[30];
    }

    private boolean priv_aajv() {
        return this.type.is("Ghosts") && (this.ghostType.is("Orbit") || this.ghostType.is("Spiral") || this.ghostType.is("Weave"));
    }

    private boolean priv_yjv() {
        return this.type.is("Ghosts") && this.ghostType.is("Fireflies");
    }

    private int priv_rjv() {
        return this.priv_sjv(0);
    }

    private int priv_xjv(int var1) {
        return this.floatValue2 > 0.0F ? ColorUtil.replAlpha(ColorUtil.overCol(var1, this.hitColor.getValue(), this.floatValue2), ColorUtil.alpha(var1)) : var1;
    }

    private int priv_ejv(int var1) {
        return ColorUtil.replAlpha(this.hitColor.getValue(), var1);
    }

    private float priv_ijv(LivingEntity var1) {
        return this.colorOnHit.getValue() ? Math.max(0.0F, (float)var1.hurtTime - this.floatValue3) : 0.0F;
    }

    private boolean priv_ujv() {
        if (!this.isNewMode()) {
            String s = this.type.getValue();
            switch (s) {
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

    private float priv_vjv(LivingEntity var1) {
        return var1 != null && !this.priv_ujv() ? (float)Math.sin((double)this.priv_ijv(var1) * (Math.PI / 10)) : 0.0F;
    }

    private int priv_sjv(int var1) {
        return this.priv_xjv(this.priv_zjv(var1));
    }

    private int priv_zjv(int var1) {
        String s = this.typeColor.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue(), (long)var1 * 4L);
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.fade(var1);
        };
    }

    private void priv_fjv() {
        this.target = null;
        this.livingEntity3 = null;
        this.flag = false;
        this.vec3d = null;
        this.vec3d2 = null;
        this.alpha.set(0.0);
        this.innerNj6.reset();
        this.innerNj7.reset();
        this.innerNj2.reset();
        this.innerNj3.reset();
        this.innerNj4.reset();
        this.innerNj5.reset();
        this.priv_pjv();
        this.warheadsRenderer.clear();
        this.glowTargetRenderer.clear();
    }

    private void priv_fjx(Identifier var1, float var2, float var3, float var4, float var5, int var6) {
        double d0 = Math.toRadians((double)var5);
        double d1 = Math.cos(d0);
        double d2 = Math.sin(d0);
        float f = this.espSize.getValue();
        double d3 = ((double)var2 + (double)var4 / 2.0) * (double)f;
        double d4 = ((double)var3 + (double)var4 / 2.0) * (double)f;
        var4 *= f;
        float f1 = this.floatValue8 + (float)(d3 * d1 - d4 * d2);
        float f2 = this.floatValue9 + (float)(d3 * d2 + d4 * d1);
        Client.get()
            .render2D()
            .getTexturePipeline()
            .drawTexture(
                var1,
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

    private void priv_ojv() {
        this.livingEntity2 = null;
        this.intValue = 0;
        this.longValue4 = 0L;

        for (TargetEsp.Inner_mn targetesp$inner_mn : this.innerMns) {
            targetesp$inner_mn.initialized = false;
            targetesp$inner_mn.vx = targetesp$inner_mn.vy = targetesp$inner_mn.vz = 0.0;
            targetesp$inner_mn.roll = 0.0F;
            targetesp$inner_mn.pitch = 0.0F;
        }
    }

    private boolean priv_gjx(LivingEntity var1) {
        long i = System.currentTimeMillis();
        return AttackAura.lastShieldBreakTarget == var1 && i - AttackAura.lastShieldBreakTime <= 600L
            || TriggerBot.lastShieldBreakTarget == var1 && i - TriggerBot.lastShieldBreakTime <= 600L;
    }

    private LivingEntity priv_gjv() {
        if (AttackAura.target != null && AttackAura.target.isAlive() && !AttackAura.target.isRemoved()) {
            return AttackAura.target;
        } else if (this.trackAttacked.getValue()
            && this.livingEntity != null
            && this.livingEntity.isAlive()
            && !this.livingEntity.isRemoved()
            && System.currentTimeMillis() - this.longValue2 < 1200L) {
            return this.livingEntity;
        } else {
            return this.attachToProjectiles.getValue()
                    && this.livingEntity4 != null
                    && this.livingEntity4.isAlive()
                    && !this.livingEntity4.isRemoved()
                    && System.currentTimeMillis() - this.longValue6 < 1500L
                ? this.livingEntity4
                : null;
        }
    }

    private boolean priv_wjw(LivingEntity var1) {
        if (mc.crosshairTarget instanceof EntityHitResult entityhitresult && entityhitresult.getEntity() == var1) {
            return true;
        }

        return false;
    }

    private void priv_pjv() {
        this.longValue = 0L;
        this.floatValue2 = 0.0F;
        this.alpha_2.set(0.0);
        this.easedAnimation.set(0.0);
        this.innerNj14.reset();
        this.innerNj11.reset();
        this.innerNj9.reset();
        this.innerNj10.reset();
        this.innerNj8.reset();
        this.priv_ojv();
        this.ghostsRenderer.reset();
        this.ghostsRenderer2.reset();

        for (TargetEsp.Inner_jo targetesp$inner_jo : this.innerJos) {
            targetesp$inner_jo.trailCount = 0;
        }
    }

    private boolean priv_ejw(LivingEntity var1) {
        if (var1.isTouchingWater()) {
            return true;
        } else {
            Camera camera = mc.gameRenderer.getCamera();
            return mc.world
                    .raycast(new RaycastContext(camera.getCameraPos(), var1.getEyePos(), ShapeType.COLLIDER, FluidHandling.NONE, mc.player))
                    .getType()
                != Type.MISS;
        }
    }

    private static void priv_ujw(
        Matrix4f var0,
        BufferBuilder var1,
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
        float var16
    ) {
        float f = var8 * var15 * var16;
        float f1 = Math.min(1.0F, var15 * var9) * var11;
        priv_vjw(var0, var1, var2, var3, var4, var5, var6, var7, 4, f, var10, f1, f1, var12, 0, var13, var14);
    }

    private static boolean priv_ajw(int var0) {
        int i = var0 >> 16 & 0xFF;
        int j = var0 >> 8 & 0xFF;
        int k = var0 & 0xFF;
        int l = Math.max(i, Math.max(j, k));
        return (float)(l - Math.min(i, Math.min(j, k))) <= (float)l * 0.12F;
    }

    private static void priv_zjw(VertexConsumer var0, Matrix4f var1, float var2, int var3, int var4) {
        if (var4 > 0) {
            byte b0 = 48;

            for (int i = 0; i < b0; i++) {
                int j = (int)((float)i / (float)b0 * 360.0F) % 360;
                int k = (int)((float)(i + 1) / (float)b0 * 360.0F) % 360;
                var0.vertex(var1, 0.0F, 0.0F, 0.0F).color(ColorUtil.replAlpha(var3, var4));
                var0.vertex(var1, FLOAT_VALUES[j] * var2, 0.0F, FLOAT_VALUES_2[j] * var2).color(ColorUtil.replAlpha(var3, 0));
                var0.vertex(var1, FLOAT_VALUES[k] * var2, 0.0F, FLOAT_VALUES_2[k] * var2).color(ColorUtil.replAlpha(var3, 0));
                var0.vertex(var1, 0.0F, 0.0F, 0.0F).color(ColorUtil.replAlpha(var3, var4));
            }
        }
    }

    private Function<Identifier, RenderLayer> priv_jjx() {
        return this.classicThroughWalls.getValue() ? ROMB_ESP : FUNCTION_3;
    }

    private void priv_cjw(TargetEsp.Inner_jo var1, double var2, double var4, double var6, long var8, int var10) {
        if (var10 <= 1) {
            var1.trailCount = 0;
        } else if (var1.trailCount > 0 && var8 - var1.lastSample < 14L) {
            int j = var1.trailCount - 1;
            var1.trailX[j] = var2;
            var1.trailY[j] = var4;
            var1.trailZ[j] = var6;
        } else {
            var1.lastSample = var8;
            if (var1.trailCount < var10) {
                var1.trailX[var1.trailCount] = var2;
                var1.trailY[var1.trailCount] = var4;
                var1.trailZ[var1.trailCount] = var6;
                var1.trailCount++;
            } else {
                int i = var1.trailCount - 1;
                System.arraycopy(var1.trailX, 1, var1.trailX, 0, i);
                System.arraycopy(var1.trailY, 1, var1.trailY, 0, i);
                System.arraycopy(var1.trailZ, 1, var1.trailZ, 0, i);
                var1.trailX[i] = var2;
                var1.trailY[i] = var4;
                var1.trailZ[i] = var6;
            }
        }
    }

    private float priv_wjv(long var1, float var3) {
        if (this.target == null) {
            return 1.0F;
        } else {
            float f = (float)mc.player.getLerpedPos(var3).distanceTo(this.target.getLerpedPos(var3));
            if (this.longValue == 0L) {
                this.floatValue = f;
            }

            float f1 = Math.clamp((float)(var1 - this.longValue) / 1000.0F, 0.0F, 0.1F);
            this.longValue = var1;
            this.floatValue = this.floatValue + (f - this.floatValue) * (1.0F - (float)Math.exp((double)(-5.0F * f1)));
            return 1.0F + Math.clamp((f - this.floatValue) * 0.08F, -0.25F, 0.25F);
        }
    }

    private int priv_bbjv(int var1) {
        int i = this.priv_zjv(var1);
        if (this.typeColor.is("Theme") && priv_ajw(i)) {
            i = -7713281;
        }

        float f = (float)Math.sin((double)this.priv_ijv(this.target) * (Math.PI / 10));
        return f > 0.0F ? ColorUtil.overCol(i, this.hitColor.getValue(), f) : i;
    }

    private void priv_bjw(RenderEvent var1, Immediate var2, float var3, String var4) {
        GhostsRenderer.Mode_sn ghostsrenderer$mode_sn = switch (var4) {
            case "Spiral" -> GhostsRenderer.Mode_sn.SPIRAL;
            case "Weave" -> GhostsRenderer.Mode_sn.WEAVE;
            default -> GhostsRenderer.Mode_sn.LOOP;
        };
        this.ghostsRenderer2
            .render(
                var1.getMatrixStack(),
                var2,
                this.target,
                false,
                ghostsrenderer$mode_sn,
                Math.round(this.ghostCount.getValue()),
                1.0F,
                this.orbitSpeed.getValue(),
                this.ghostTrail.getValue(),
                this.sizeGlowOFF.getValue(),
                this.sizeGlow.getValue(),
                this.priv_bbjv(0),
                this.priv_bbjv(180),
                var3,
                var1.getTickDelta(),
                this.glowThroughWalls.getValue()
            );
    }

    private void priv_ljw(
        RenderEvent var1,
        Immediate var2,
        MatrixStack var3,
        Vec3d var4,
        Vec3d var5,
        int var6,
        float var7,
        float var8,
        float var9,
        float var10,
        long var11
    ) {
        var3.push();
        var3.translate(var4.x - var5.x, var4.y - var5.y, var4.z - var5.z);
        Matrix4f matrix4fx = var3.peek().getPositionMatrix();
        float f = var8 + 1.6F;
        float f1 = var7 * 0.85F + 0.3F;
        float f2 = 0.85F + 0.15F * MathHelper.sin((double)((float)var11 / 700.0F * var10));
        VertexConsumer vertexconsumer = var2.getBuffer(RENDER_LAYER);
        int i = (int)(70.0F * var9 * f2);
        byte b0 = 48;

        for (int j = 0; j < b0; j++) {
            float f3 = (float)j / (float)b0 * 360.0F;
            float f4 = (float)(j + 1) / (float)b0 * 360.0F;
            int k = (int)f3 % 360;
            int l = (int)f4 % 360;
            int i1 = ColorUtil.replAlpha(var6, i);
            vertexconsumer.vertex(matrix4fx, 0.0F, f, 0.0F).color(i1);
            vertexconsumer.vertex(matrix4fx, FLOAT_VALUES[k] * f1, 0.0F, FLOAT_VALUES_2[k] * f1).color(ColorUtil.replAlpha(var6, 0));
            vertexconsumer.vertex(matrix4fx, FLOAT_VALUES[l] * f1, 0.0F, FLOAT_VALUES_2[l] * f1).color(ColorUtil.replAlpha(var6, 0));
            vertexconsumer.vertex(matrix4fx, 0.0F, f, 0.0F).color(i1);
        }

        priv_zjw(vertexconsumer, matrix4fx, f1, var6, (int)(60.0F * var9 * f2));
        var3.pop();
    }

    private static void priv_ljx(VertexConsumer var0, Matrix4f var1, float var2, int var3) {
        var0.vertex(var1, -var2, -var2, -var2).color(var3);
        var0.vertex(var1, var2, -var2, -var2).color(var3);
        var0.vertex(var1, var2, -var2, -var2).color(var3);
        var0.vertex(var1, var2, -var2, var2).color(var3);
        var0.vertex(var1, var2, -var2, var2).color(var3);
        var0.vertex(var1, -var2, -var2, var2).color(var3);
        var0.vertex(var1, -var2, -var2, var2).color(var3);
        var0.vertex(var1, -var2, -var2, -var2).color(var3);
        var0.vertex(var1, -var2, var2, -var2).color(var3);
        var0.vertex(var1, var2, var2, -var2).color(var3);
        var0.vertex(var1, var2, var2, -var2).color(var3);
        var0.vertex(var1, var2, var2, var2).color(var3);
        var0.vertex(var1, var2, var2, var2).color(var3);
        var0.vertex(var1, -var2, var2, var2).color(var3);
        var0.vertex(var1, -var2, var2, var2).color(var3);
        var0.vertex(var1, -var2, var2, -var2).color(var3);
        var0.vertex(var1, -var2, -var2, -var2).color(var3);
        var0.vertex(var1, -var2, var2, -var2).color(var3);
        var0.vertex(var1, var2, -var2, -var2).color(var3);
        var0.vertex(var1, var2, var2, -var2).color(var3);
        var0.vertex(var1, var2, -var2, var2).color(var3);
        var0.vertex(var1, var2, var2, var2).color(var3);
        var0.vertex(var1, -var2, -var2, var2).color(var3);
        var0.vertex(var1, -var2, var2, var2).color(var3);
    }

    private void priv_ajx(MatrixStack var1, Immediate var2, RenderLayer var3, double var4, double var6, double var8, float var10, float var11, float var12) {
        if (!(var12 <= 0.01F) && !(var11 <= 0.01F)) {
            var1.push();
            var1.translate(var4, var6, var8);
            var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var10));
            VertexConsumer vertexconsumer = var2.getBuffer(var3);
            Matrix4f matrix4fx = var1.peek().getPositionMatrix();
            byte b0 = 70;
            float f = var11 * 0.1F;
            float f1 = var11 * 0.28F;

            for (int i = 0; i < b0; i++) {
                float f2 = (float)i / (float)b0;
                float f3 = var12 * (1.0F - f2) * (1.0F - f2) * 0.14F;
                if (!(f3 <= 0.01F)) {
                    float f4 = var11 + f1 * f2;
                    float f5 = f4 / 2.0F;
                    float f6 = -f * f2;
                    int j = (int)(f2 * 180.0F);
                    this.priv_bjx(vertexconsumer, matrix4fx, -f5, f5, f6, 0.0F, 1.0F, this.priv_tjx(270 + j, f3));
                    this.priv_bjx(vertexconsumer, matrix4fx, f5, f5, f6, 1.0F, 1.0F, this.priv_tjx(j, f3));
                    this.priv_bjx(vertexconsumer, matrix4fx, f5, -f5, f6, 1.0F, 0.0F, this.priv_tjx(180 + j, f3));
                    this.priv_bjx(vertexconsumer, matrix4fx, -f5, -f5, f6, 0.0F, 0.0F, this.priv_tjx(90 + j, f3));
                }
            }

            var1.pop();
        }
    }

    private void priv_ljv(MatrixStack var1, Immediate var2, Vec3d var3, long var4) {
        if (this.vec3d2 != null) {
            float f = (float)(var4 - this.longValue3) / 160.0F;
            if (!(f >= 1.0F) && !this.onlyOnAim.getValue()) {
                Vec3d vec3dx = this.vec3d2.subtract(var3);
                float f1 = this.floatValue4 * (1.0F + 0.15F * f);
                float f2 = f1 * 0.92F;
                float f3 = 1.0F - f;
                int i = ColorUtil.multAlpha(this.priv_zjv(0), 0.55F * this.floatValue5 * f3 * f3);
                VertexConsumer vertexconsumer = var2.getBuffer(RENDER_LAYER_3);
                Matrix4f matrix4fx = var1.peek().getPositionMatrix();

                for (int b0 = 0; b0 < 360; b0 += 10) {
                    int j = b0 + 10;
                    vertexconsumer.vertex(
                            matrix4fx,
                            (float)vec3dx.x + FLOAT_VALUES[b0] * f2,
                            (float)vec3dx.y,
                            (float)vec3dx.z + FLOAT_VALUES_2[b0] * f2
                        )
                        .color(i);
                    vertexconsumer.vertex(
                            matrix4fx,
                            (float)vec3dx.x + FLOAT_VALUES[b0] * f1,
                            (float)vec3dx.y,
                            (float)vec3dx.z + FLOAT_VALUES_2[b0] * f1
                        )
                        .color(i);
                    vertexconsumer.vertex(
                            matrix4fx,
                            (float)vec3dx.x + FLOAT_VALUES[j] * f1,
                            (float)vec3dx.y,
                            (float)vec3dx.z + FLOAT_VALUES_2[j] * f1
                        )
                        .color(i);
                    vertexconsumer.vertex(
                            matrix4fx,
                            (float)vec3dx.x + FLOAT_VALUES[j] * f2,
                            (float)vec3dx.y,
                            (float)vec3dx.z + FLOAT_VALUES_2[j] * f2
                        )
                        .color(i);
                }
            } else {
                this.vec3d2 = null;
            }
        }
    }

    private void priv_xjw(RenderEvent var1, LivingEntity var2, float var3, float var4, float var5, boolean var6) {
        BufferBuilder bufferbuilder = LineRenderer.beginLines();
        this.priv_ijw(var1, bufferbuilder, var2, var3, var4, var5);
        BuiltBuffer builtbuffer = bufferbuilder.endNullable();
        if (builtbuffer != null) {
            if (var6) {
                LineRenderer.drawXrayLines(builtbuffer);
            } else {
                LineRenderer.drawLines(builtbuffer);
            }
        }
    }

    private void priv_kjw(RenderEvent var1, Immediate var2, float var3) {
        Vec3d vec3dx = this.target.getLerpedPos(var1.getTickDelta());
        Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
        float f = this.target.getHeight();
        long i = System.currentTimeMillis();
        float f1 = (float)Math.sin((double)this.priv_ijv(this.target) * (Math.PI / 10));
        int j = this.priv_ejv((int)(255.0F * var3));
        double d0 = Math.toRadians((double)this.target.getBodyYaw());
        double d1 = Math.sin((double)(i - LONG_VALUE) / 1000.0 * (double)this.orbitSpeed.getValue().floatValue() * 3.0);
        Camera camera = mc.gameRenderer.getCamera();
        Quaternionf quaternionfx = RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw());
        Quaternionf quaternionf1 = RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch());
        VertexConsumer vertexconsumer = var2.getBuffer(ROMB_ESP.apply(IDENTIFIER));
        MatrixStack matrixstack = var1.getMatrixStack();
        byte b0 = 8;

        for (int b1 = -1; b1 <= 1; b1 += 2) {
            for (int k = 0; k < b0; k++) {
                float f2 = 0.3F + (float)k * 0.15F;
                double d2 = d0 + (double)((float)b1 * (0.45F + (float)k * 0.2F));
                double d3 = vec3dx.x - vec3d1.x + Math.sin(d2) * (double)f2;
                double d4 = vec3dx.z - vec3d1.z - Math.cos(d2) * (double)f2;
                double d5 = vec3dx.y
                    - vec3d1.y
                    + (double)(f * 0.8F)
                    + (double)((float)k * 0.035F)
                    + d1 * 0.1F * (double)((float)k / (float)b0)
                    - (double)((float)(k * k) * 0.004F);
                float f3 = 0.09F * (1.0F - (float)k / 10.0F);
                int l = this.priv_sjv(b1 > 0 ? k * 24 : 180 + k * 24);
                int i1 = ColorUtil.overCol(ColorUtil.multAlpha(l, var3 * (1.0F - (float)k / 11.0F)), j, f1);
                matrixstack.push();
                matrixstack.translate(d3, d5, d4);
                matrixstack.multiply(quaternionfx);
                matrixstack.multiply(quaternionf1);
                matrixstack.scale(f3, f3, f3);
                priv_pjx(vertexconsumer, matrixstack.peek().getPositionMatrix(), i1, i1, i1, i1, i1 >>> 24 & 0xFF);
                matrixstack.pop();
            }
        }
    }

    private void priv_qjw(RenderEvent var1, Immediate var2, float var3) {
        float f = this.priv_ijv(this.target);
        float f1 = (float)Math.sin((double)f * (Math.PI / 10));
        int i = this.priv_ejv((int)(255.0F * var3));
        double d0 = this.ringSpeed.getValue().doubleValue();
        double d1 = (double)System.currentTimeMillis() % d0;
        boolean flagx = d1 > d0 / 2.0;
        double d2 = d1 / (d0 / 2.0);
        d2 = flagx ? d2 - 1.0 : 1.0 - d2;
        double d3 = d2 < 0.5 ? 2.0 * d2 * d2 : 1.0 - Math.pow(-2.0 * d2 + 2.0, 2.0) / 2.0;
        float f2 = this.target.getHeight();
        double d4 = (double)f2 / 1.7 * (d3 > 0.5 ? 1.0 - d3 : d3) * (double)(flagx ? -1 : 1) / 0.7;
        MatrixStack matrixstack = var1.getMatrixStack();
        Vec3d vec3dx = this.target.getLerpedPos(var1.getTickDelta());
        Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
        matrixstack.push();
        matrixstack.translate(vec3dx.x - vec3d1.x, vec3dx.y - vec3d1.y, vec3dx.z - vec3d1.z);
        Matrix4f matrix4fx = matrixstack.peek().getPositionMatrix();
        float f3 = this.target.getWidth() - 0.1F + 0.35F - 0.35F * var3;
        float f4 = (float)((double)f2 * d3);
        float f5 = (float)((double)f2 * d3 + d4);
        VertexConsumer vertexconsumer = var2.getBuffer(RENDER_LAYER);
        int j = (int)(120.0F * var3);

        for (int k = 0; k < 360; k++) {
            int l = ColorUtil.overCol(ColorUtil.multAlpha(this.priv_sjv(k), var3), i, f1);
            float f6 = FLOAT_VALUES[k] * f3;
            float f7 = FLOAT_VALUES_2[k] * f3;
            float f8 = FLOAT_VALUES[k + 1] * f3;
            float f9 = FLOAT_VALUES_2[k + 1] * f3;
            int i1 = ColorUtil.replAlpha(l, j);
            int j1 = ColorUtil.replAlpha(l, j);
            vertexconsumer.vertex(matrix4fx, f6, f4, f7).color(i1);
            vertexconsumer.vertex(matrix4fx, f8, f4, f9).color(j1);
            vertexconsumer.vertex(matrix4fx, f8, f5, f9).color(ColorUtil.replAlpha(l, 0));
            vertexconsumer.vertex(matrix4fx, f6, f5, f7).color(ColorUtil.replAlpha(l, 0));
        }

        VertexConsumer vertexconsumer1 = var2.getBuffer(RENDER_LAYER_2);
        int k1 = ColorUtil.replAlpha(ColorUtil.overCol(ColorUtil.multBright(this.priv_rjv(), 0.7F), i, f1), (int)(150.0F * var3));

        for (int l1 = 0; l1 < 360; l1++) {
            float f10 = FLOAT_VALUES[l1] * f3;
            float f11 = FLOAT_VALUES_2[l1] * f3;
            float f12 = FLOAT_VALUES[l1 + 1] * f3;
            float f13 = FLOAT_VALUES_2[l1 + 1] * f3;
            vertexconsumer1.vertex(matrix4fx, f10, f4, f11).color(k1);
            vertexconsumer1.vertex(matrix4fx, f12, f4, f13).color(k1);
        }

        matrixstack.pop();
    }

    private void priv_njv(RenderEvent var1, Immediate var2, float var3) {
        String s = this.ghostType.getValue();
        switch (s) {
            case "Fireflies":
                this.priv_tjw(var1, var2, var3);
                break;
            case "Scanner":
                this.priv_hjw(var1, var2, var3);
                break;
            case "Wings":
                this.priv_kjw(var1, var2, var3);
                break;
            default:
                this.priv_bjw(var1, var2, var3, this.ghostType.getValue());
        }
    }

    private void priv_rjw(RenderEvent var1, Immediate var2, float var3) {
        float f = this.priv_ijv(this.target);
        float f1 = (float)Math.sin((double)f * (Math.PI / 10));
        this.alpha_2.update();
        this.alpha_2.run((double)f1, 0.1F, Easings.SINE_OUT);
        int i = this.priv_ejv((int)(255.0F * var3));
        int j = ColorUtil.overCol(ColorUtil.multAlpha(this.priv_rjv(), var3), i, this.alpha_2.get());
        MatrixStack matrixstack = var1.getMatrixStack();
        Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
        Vec3d vec3d1 = this.target.getLerpedPos(var1.getTickDelta());
        float f2 = (float)Math.cos((double)System.currentTimeMillis() / 2000.0) * 360.0F + this.alpha_2.get() * 20.0F;
        byte b0 = 12;
        float f3 = this.target.getWidth() * 1.5F;
        float f4 = (1.0F - 0.3F * this.alpha_2.get()) * var3;
        int k = 360 / b0;
        if (this.floatValues.length < k) {
            this.floatValues = new float[k];
            this.floatValues2 = new float[k];
            this.floatValues3 = new float[k];
        }

        float f5 = 0.70000005F;

        for (int l = 0; l < k; l++) {
            int i1 = l * b0;
            float f6 = (float)(Math.sin((double)((float)Math.toRadians((double)((float)i1 + f2)))) * (double)f3 * (double)f5);
            float f7 = (float)(Math.cos((double)((float)Math.toRadians((double)((float)i1 + f2)))) * (double)f3 * (double)f5);
            this.floatValues[l] = (float)(vec3d1.x + (double)f6);
            this.floatValues2[l] = (float)(vec3d1.y + (double)this.target.getHeight() * Math.abs(MathHelper2.sin((double)i1)));
            this.floatValues3[l] = (float)(vec3d1.z + (double)f7);
        }

        Camera camera = mc.gameRenderer.getCamera();
        Quaternionf quaternionfx = camera.getRotation();
        int i2 = ColorUtil.multAlpha(j, 0.3F);
        int j2 = (int)(var3 * 0.35F * 255.0F);
        VertexConsumer vertexconsumer = var2.getBuffer(ROMB_ESP.apply(IDENTIFIER));

        for (int j1 = 0; j1 < k; j1++) {
            matrixstack.push();
            matrixstack.translate(
                (double)this.floatValues[j1] - vec3dx.x,
                (double)this.floatValues2[j1] - vec3dx.y,
                (double)this.floatValues3[j1] - vec3dx.z
            );
            matrixstack.multiply(quaternionfx);
            float f8 = 0.6F * f4;
            matrixstack.scale(f8, f8, f8);
            priv_pjx(vertexconsumer, matrixstack.peek().getPositionMatrix(), i2, i2, i2, i2, j2);
            matrixstack.pop();
        }

        int k2 = ColorUtil.replAlpha(j, (int)(var3 * 0.2F * 255.0F));
        float f9 = 0.06F * f4;
        VertexConsumer vertexconsumer1 = var2.getBuffer(RENDER_LAYER);

        for (int k1 = 0; k1 < k; k1++) {
            this.vector3f2
                .set(
                    (float)(vec3d1.x - (double)this.floatValues[k1]),
                    (float)(vec3d1.y - (double)this.floatValues2[k1]),
                    (float)(vec3d1.z - (double)this.floatValues3[k1])
                )
                .normalize();
            matrixstack.push();
            matrixstack.translate(
                (double)this.floatValues[k1] - vec3dx.x,
                (double)this.floatValues2[k1] - vec3dx.y,
                (double)this.floatValues3[k1] - vec3dx.z
            );
            matrixstack.multiply(this.quaternionf2.rotationTo(VECTOR3F, this.vector3f2));
            priv_wjx(vertexconsumer1, matrixstack.peek().getPositionMatrix(), f9, k2);
            matrixstack.pop();
        }

        int l2 = ColorUtil.replAlpha(j, (int)(var3 * 255.0F));
        VertexConsumer vertexconsumer2 = var2.getBuffer(RENDER_LAYER_2);

        for (int l1 = 0; l1 < k; l1++) {
            this.vector3f2
                .set(
                    (float)(vec3d1.x - (double)this.floatValues[l1]),
                    (float)(vec3d1.y - (double)this.floatValues2[l1]),
                    (float)(vec3d1.z - (double)this.floatValues3[l1])
                )
                .normalize();
            matrixstack.push();
            matrixstack.translate(
                (double)this.floatValues[l1] - vec3dx.x,
                (double)this.floatValues2[l1] - vec3dx.y,
                (double)this.floatValues3[l1] - vec3dx.z
            );
            matrixstack.multiply(this.quaternionf2.rotationTo(VECTOR3F, this.vector3f2));
            priv_ljx(vertexconsumer2, matrixstack.peek().getPositionMatrix(), f9, l2);
            matrixstack.pop();
        }
    }

    private void priv_bbjw(MatrixStack var1, Immediate var2, RenderLayer var3, double var4, double var6, double var8, float var10, float var11, float var12) {
        if (!(var11 <= 0.01F) && !(var12 <= 0.01F)) {
            var1.push();
            var1.translate(var4, var6, var8);
            var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var10));
            var1.scale(var11, var11, var11);
            VertexConsumer vertexconsumer = var2.getBuffer(var3);
            Matrix4f matrix4fx = var1.peek().getPositionMatrix();
            this.priv_bjx(vertexconsumer, matrix4fx, -1.0F, 1.0F, 0.0F, 0.0F, 1.0F, this.priv_tjx(270, var12));
            this.priv_bjx(vertexconsumer, matrix4fx, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, this.priv_tjx(0, var12));
            this.priv_bjx(vertexconsumer, matrix4fx, 1.0F, -1.0F, 0.0F, 1.0F, 0.0F, this.priv_tjx(180, var12));
            this.priv_bjx(vertexconsumer, matrix4fx, -1.0F, -1.0F, 0.0F, 0.0F, 0.0F, this.priv_tjx(90, var12));
            var1.pop();
        }
    }

    private static float priv_fjw(int var0, int var1, int var2, float var3) {
        float f = lightningNoise(var0, var1, var2 * 4);
        float f1 = lightningNoise(var0, var1, (var2 + 1) * 4);
        float f2 = var3 * var3 * (3.0F - 2.0F * var3);
        return f + (f1 - f) * f2;
    }

    private void priv_qjx(RenderEvent var1, Immediate var2, Matrix4f var3, Vec3d var4) {
        Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
        Vec3d vec3d1 = mc.player.getLerpedPos(var1.getTickDelta());
        Vec3d vec3d2x = vec3d1.subtract(vec3dx);
        Vec3d vec3d3 = var4.subtract(vec3dx);
        Vec3d vec3d4 = vec3d3.subtract(vec3d2x);
        double d0 = vec3d1.distanceTo(var4);
        Vec3d vec3d5 = vec3d4.lengthSquared() < 1.0E-6 ? Vec3d.ZERO : new Vec3d(-vec3d4.z, 0.0, vec3d4.x).normalize();
        int i = this.priv_rjv();
        int j = i >> 16 & 0xFF;
        int k = i >> 8 & 0xFF;
        int l = i & 0xFF;
        VertexConsumer vertexconsumer = var2.getBuffer(FUNCTION_3.apply(IDENTIFIER_10));

        for (int i1 = 0; i1 < 2; i1++) {
            vertexconsumer.vertex(
                    var3, (float)(vec3d3.x - vec3d5.x), (float)vec3d3.y, (float)(vec3d3.z - vec3d5.z)
                )
                .color(j, k, l, 255)
                .texture(0.0F, 0.99F);
            vertexconsumer.vertex(
                    var3, (float)(vec3d2x.x - vec3d5.x), (float)vec3d2x.y, (float)(vec3d2x.z - vec3d5.z)
                )
                .color(j, k, l, 255)
                .texture((float)(d0 / 2.0), 0.99F);
            vertexconsumer.vertex(
                    var3, (float)(vec3d2x.x + vec3d5.x), (float)vec3d2x.y, (float)(vec3d2x.z + vec3d5.z)
                )
                .color(j, k, l, 255)
                .texture((float)(d0 / 2.0), 0.0F);
            vertexconsumer.vertex(
                    var3, (float)(vec3d3.x + vec3d5.x), (float)vec3d3.y, (float)(vec3d3.z + vec3d5.z)
                )
                .color(j, k, l, 255)
                .texture(0.0F, 0.0F);
        }
    }

    private int priv_ojx(double var1, float var3, double var4, float var6) {
        double d0 = 0.55 + 0.45 * (double)var3 * (0.5 + 0.5 * Math.sin(var1 * 3.0 + var4 * 4.0));
        int i = (int)(255.0F * var6 * (float)(0.35 * d0));
        return ColorUtil.replAlpha(ColorUtil.overCol(-1, this.priv_sjv((int)Math.toDegrees(var1)), 0.55F), i);
    }

    private float priv_vjx(double var1, float var3, float var4, double var5) {
        return (float)((double)var3 * Math.sin(var1) + Math.sin(var1 * 2.0 + var5 * 2.0) * 0.02 * (double)var4);
    }

    private void priv_hjw(RenderEvent var1, Immediate var2, float var3) {
        Vec3d vec3dx = this.target.getLerpedPos(var1.getTickDelta());
        Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
        float f = this.target.getHeight();
        float f1 = this.target.getWidth() * 0.95F + 0.55F;
        long i = System.currentTimeMillis();
        float f2 = (float)Math.sin((double)this.priv_ijv(this.target) * (Math.PI / 10));
        int j = this.priv_ejv((int)(255.0F * var3));
        int k = this.priv_rjv();
        float f3 = this.orbitSpeed.getValue();
        MatrixStack matrixstack = var1.getMatrixStack();
        matrixstack.push();
        matrixstack.translate(vec3dx.x - vec3d1.x, vec3dx.y - vec3d1.y, vec3dx.z - vec3d1.z);
        Matrix4f matrix4fx = matrixstack.peek().getPositionMatrix();
        VertexConsumer vertexconsumer = var2.getBuffer(RENDER_LAYER);
        byte b0 = 64;
        double d0 = (double)(i - LONG_VALUE) / 1000.0 * (double)f3 * 2.5;

        for (int l = 0; l < b0; l++) {
            double d1 = (Math.PI * 2) * (double)l / (double)b0;
            double d2 = (Math.PI * 2) * (double)(l + 1) / (double)b0;
            float f4 = (float)(Math.cos(d1) * (double)f1);
            float f5 = (float)(Math.sin(d1) * (double)f1);
            float f6 = (float)(Math.cos(d2) * (double)f1);
            float f7 = (float)(Math.sin(d2) * (double)f1);
            double d3 = Math.max(0.0, Math.cos(d1 - d0));
            float f9 = (0.2F + 0.8F * (float)(d3 * d3 * d3)) * var3;
            int j1 = ColorUtil.overCol(ColorUtil.multAlpha(ColorUtil.multBright(k, 1.0F + (float)d3 * 1.5F), f9), j, f2);
            vertexconsumer.vertex(matrix4fx, f4, 0.02F, f5).color(j1);
            vertexconsumer.vertex(matrix4fx, f6, 0.02F, f7).color(j1);
            vertexconsumer.vertex(matrix4fx, f6, 0.075F, f7).color(ColorUtil.replAlpha(j1, 0.35F));
            vertexconsumer.vertex(matrix4fx, f4, 0.075F, f5).color(ColorUtil.replAlpha(j1, 0.35F));
        }

        byte b1 = 48;
        double d4 = (Math.sin((double)(i - LONG_VALUE) / 1000.0 * (double)f3 * 1.6) * 0.5 + 0.5) * (double)f;
        float f10 = f1 * 0.85F;

        for (int i1 = 0; i1 < b1; i1++) {
            double d5 = (Math.PI * 2) * (double)i1 / (double)b1;
            double d6 = (Math.PI * 2) * (double)(i1 + 1) / (double)b1;
            float f11 = (float)(Math.cos(d5) * (double)f10);
            float f8 = (float)(Math.sin(d5) * (double)f10);
            float f12 = (float)(Math.cos(d6) * (double)f10);
            float f13 = (float)(Math.sin(d6) * (double)f10);
            int k1 = ColorUtil.overCol(ColorUtil.multAlpha(ColorUtil.multBright(k, 0.8F), (float)((int)(112.0F * var3))), j, f2);
            vertexconsumer.vertex(matrix4fx, f11, (float)d4, f8).color(k1);
            vertexconsumer.vertex(matrix4fx, f12, (float)d4, f13).color(k1);
            vertexconsumer.vertex(matrix4fx, f12, (float)d4 + 0.045F, f13).color(ColorUtil.replAlpha(k1, 0.3F));
            vertexconsumer.vertex(matrix4fx, f11, (float)d4 + 0.045F, f8).color(ColorUtil.replAlpha(k1, 0.3F));
        }

        matrixstack.pop();
    }

    private void priv_njw(VertexConsumer var1, MatrixStack var2, Camera var3, Vec3d var4, TargetEsp.Inner_mn var5, float var6, float var7, int var8) {
        this.matrix4f
            .translation((float)(var5.x - var4.x), (float)(var5.y - var4.y), (float)(var5.z - var4.z))
            .rotateY(-var3.getYaw() * (float) (Math.PI / 180.0))
            .rotateX(var3.getPitch() * (float) (Math.PI / 180.0))
            .rotateZ(var5.roll * (float) (Math.PI / 180.0))
            .rotateX(var5.pitch * (float) (Math.PI / 180.0));
        Matrix4f matrix4fx = this.matrix4f2.set(var2.peek().getPositionMatrix()).mul(this.matrix4f);

        for (int i = 0; i < 3; i++) {
            float f = (float)i / 3.0F;
            float f1 = (float)(i + 1) / 3.0F;

            for (int j = 0; j < 8; j++) {
                float f2 = (float)j / 8.0F;
                float f3 = (float)(j + 1) / 8.0F;
                this.priv_yjw(var1, matrix4fx, var6, var7, f, f3, var8);
                this.priv_yjw(var1, matrix4fx, var6, var7, f1, f3, var8);
                this.priv_yjw(var1, matrix4fx, var6, var7, f1, f2, var8);
                this.priv_yjw(var1, matrix4fx, var6, var7, f, f2, var8);
            }
        }
    }

    private static int priv_gjw(int var0, float var1) {
        int i = Math.round(MathHelper.clamp(var1, 0.0F, 255.0F));
        return i << 24 | var0 & 16777215;
    }

    private void priv_rjx(RenderEvent var1, Immediate var2) {
        LivingEntity livingentity = this.livingEntity3;
        if (livingentity != null) {
            this.innerNj4.setForward(this.flag);
            if (!this.innerNj4.finished(false)) {
                MatrixStack matrixstack = var1.getMatrixStack();
                Vec3d vec3dx = livingentity.getLerpedPos(var1.getTickDelta());
                Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
                float f = this.innerNj4.get();
                Identifier identifier = this.classicDisc.is("Bubble 2") ? IDENTIFIER_12 : IDENTIFIER_11;
                VertexConsumer vertexconsumer = var2.getBuffer(this.priv_jjx().apply(identifier));
                int i = this.priv_sjv(90);
                int j = this.priv_sjv(180);
                int k = this.priv_sjv(240);
                int l = this.priv_sjv(360);
                int i1 = (int)(255.0F * f);
                int j1 = ColorUtil.replAlpha(this.priv_rjv(), f);

                for (int k1 = 0; k1 < 2; k1++) {
                    matrixstack.push();
                    this.priv_zjx(matrixstack, livingentity, vec3dx, vec3d1, k1, this.floatValue7 * 2.0F);
                    matrixstack.scale(1.5F, 1.5F, 1.5F);

                    for (int l1 = 0; l1 < 4; l1++) {
                        priv_pjx(vertexconsumer, matrixstack.peek().getPositionMatrix(), i, j, k, l, i1);
                    }

                    matrixstack.pop();
                }

                if (this.classicDiscGlow.getValue()) {
                    VertexConsumer vertexconsumer1 = var2.getBuffer(this.priv_jjx().apply(IDENTIFIER_9));

                    for (int i2 = 0; i2 < 2; i2++) {
                        matrixstack.push();
                        this.priv_zjx(matrixstack, livingentity, vec3dx, vec3d1, i2, this.floatValue7 * 2.0F);
                        matrixstack.scale(0.9F, 0.9F, 0.9F);
                        priv_pjx(vertexconsumer1, matrixstack.peek().getPositionMatrix(), j1, j1, j1, j1, i1);
                        matrixstack.pop();
                    }
                }
            }
        }
    }

    private void priv_sjx(RenderEvent var1, Immediate var2) {
        LivingEntity livingentity = this.livingEntity3;
        if (livingentity != null) {
            this.innerNj5.setForward(this.flag);
            if (!this.innerNj5.finished(false)) {
                MatrixStack matrixstack = var1.getMatrixStack();
                Vec3d vec3dx = livingentity.getLerpedPos(var1.getTickDelta());
                Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
                float f = this.innerNj5.get();
                float f1 = livingentity.getWidth();
                float f2 = Math.max(0.0F, 0.1F * f);
                float f3 = this.waterNoise.getValue();
                float f4 = this.waterReflect.getValue() / 100.0F;
                double d0 = (double)(System.currentTimeMillis() - LONG_VALUE) / 1000.0;
                int i = 2 + (int)f3;
                RenderLayer renderlayer = this.classicThroughWalls.getValue() ? RENDER_LAYER_4 : RENDER_LAYER_3;
                VertexConsumer vertexconsumer = var2.getBuffer(renderlayer);
                matrixstack.push();
                double d1 = vec3dx.y
                    - vec3d1.y
                    + (double)(livingentity.getHeight() / 2.0F)
                    + (double)(livingentity.getHeight() / 2.0F) * Math.sin(Math.toRadians((double)this.floatValue7));
                matrixstack.translate(vec3dx.x - vec3d1.x, d1, vec3dx.z - vec3d1.z);
                Matrix4f matrix4fx = matrixstack.peek().getPositionMatrix();
                byte b0 = 30;

                for (int j = 0; j < b0; j++) {
                    double d2 = (Math.PI * 2) * (double)j / (double)b0;
                    double d3 = (Math.PI * 2) * (double)(j + 1) / (double)b0;

                    for (int k = 0; k < b0; k++) {
                        double d4 = (Math.PI * 2) * (double)k / (double)b0;
                        double d5 = (Math.PI * 2) * (double)(k + 1) / (double)b0;
                        this.priv_xjx(vertexconsumer, matrix4fx, d2, d3, d4, d5, f1, f2, f3, f4, i, d0, f);
                    }
                }

                matrixstack.pop();
            }
        }
    }

    private static void priv_vjw(
        Matrix4f var0,
        BufferBuilder var1,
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
        float f3 = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
        if (var8 > 0 && !(f3 < 1.0E-4F)) {
            float f4 = f / f3;
            float f5 = f1 / f3;
            float f6 = f2 / f3;
            boolean flagx = Math.abs(f5) >= 0.9F;
            float f7 = flagx ? 1.0F : 0.0F;
            float f8 = flagx ? 0.0F : 1.0F;
            float f9 = -f6 * f8;
            float f10 = f6 * f7;
            float f11 = f4 * f8 - f5 * f7;
            float f12 = (float)Math.sqrt((double)(f9 * f9 + f10 * f10 + f11 * f11));
            if (f12 < 1.0E-5F) {
                f12 = 1.0F;
            }

            f9 /= f12;
            f10 /= f12;
            f11 /= f12;
            float f13 = f5 * f11 - f6 * f10;
            float f14 = f6 * f9 - f4 * f11;
            float f15 = f4 * f10 - f5 * f9;
            float f16 = priv_fjw(var13, 0, var15, var16);
            float f17 = priv_fjw(var13, 1, var15, var16);
            float f18 = f3 * 0.3F;
            float f19 = (var2 + var5) * 0.5F + (f9 * f16 + f13 * f17) * f18;
            float f20 = (var3 + var6) * 0.5F + (f10 * f16 + f14 * f17) * f18;
            float f21 = (var4 + var7) * 0.5F + (f11 * f16 + f15 * f17) * f18;
            float f22 = (var11 + var12) * 0.5F;
            priv_vjw(var0, var1, var2, var3, var4, f19, f20, f21, var8 - 1, var9, var10, var11, f22, var13 * 2 + 7, var14, var15, var16);
            priv_vjw(var0, var1, f19, f20, f21, var5, var6, var7, var8 - 1, var9, var10, f22, var12, var13 * 2 + 9, var14, var15, var16);
            if (var14 < 2 && var8 >= 2 && priv_fjw(var13, 2, var15, var16) > 0.45F) {
                float f23 = priv_fjw(var13, 3, var15, var16);
                float f24 = priv_fjw(var13, 4, var15, var16);
                float f25 = f4 * 0.4F + f9 * f23 + f13 * f24;
                float f26 = f5 * 0.4F + f10 * f23 + f14 * f24;
                float f27 = f6 * 0.4F + f11 * f23 + f15 * f24;
                float f28 = (float)Math.sqrt((double)(f25 * f25 + f26 * f26 + f27 * f27));
                if (f28 < 1.0E-5F) {
                    f28 = 1.0F;
                }

                float f29 = f3 * 0.75F;
                float f30 = f19 + f25 / f28 * f29;
                float f31 = f20 + f26 / f28 * f29;
                float f32 = f21 + f27 / f28 * f29;
                priv_vjw(
                    var0,
                    var1,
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
            priv_ojw(var0, var1, var2, var3, var4, var5, var6, var7, var9, var10, var11, var12);
        }
    }

    private void priv_djx(RenderEvent var1, Immediate var2, Matrix4f var3) {
        if (this.tridentEntity != null && (this.tridentEntity.isRemoved() || this.tridentEntity.isInGround())) {
            this.tridentEntity = null;
        }

        if (this.tridentEntity == null) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof TridentEntity tridententity && mc.player.distanceTo(tridententity) <= 2.0F) {
                    this.tridentEntity = tridententity;
                    break;
                }
            }
        }

        if (this.livingEntity4 != null) {
            this.priv_qjx(
                var1, var2, var3, this.livingEntity4.getLerpedPos(var1.getTickDelta()).add(0.0, (double)this.livingEntity4.getHeight() / 2.0, 0.0)
            );
            if (System.currentTimeMillis() - this.longValue6 > 1000L) {
                this.livingEntity4 = null;
            }
        }

        if (this.tridentEntity != null) {
            this.priv_qjx(var1, var2, var3, this.tridentEntity.getLerpedPos(var1.getTickDelta()));
        }
    }

    private void priv_ejx(VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, int var6) {
        var1.vertex(var2, var3, var4, var5).color(var6);
    }

    private static void priv_wjx(VertexConsumer var0, Matrix4f var1, float var2, int var3) {
        var0.vertex(var1, -var2, var2, -var2).color(var3);
        var0.vertex(var1, var2, var2, -var2).color(var3);
        var0.vertex(var1, var2, var2, var2).color(var3);
        var0.vertex(var1, -var2, var2, var2).color(var3);
        var0.vertex(var1, -var2, -var2, var2).color(var3);
        var0.vertex(var1, var2, -var2, var2).color(var3);
        var0.vertex(var1, var2, -var2, -var2).color(var3);
        var0.vertex(var1, -var2, -var2, -var2).color(var3);
        var0.vertex(var1, -var2, -var2, var2).color(var3);
        var0.vertex(var1, var2, -var2, var2).color(var3);
        var0.vertex(var1, var2, var2, var2).color(var3);
        var0.vertex(var1, var2, var2, -var2).color(var3);
        var0.vertex(var1, -var2, -var2, var2).color(var3);
        var0.vertex(var1, -var2, -var2, -var2).color(var3);
        var0.vertex(var1, -var2, var2, -var2).color(var3);
        var0.vertex(var1, -var2, var2, var2).color(var3);
        var0.vertex(var1, -var2, -var2, var2).color(var3);
        var0.vertex(var1, var2, -var2, var2).color(var3);
        var0.vertex(var1, var2, var2, var2).color(var3);
        var0.vertex(var1, -var2, var2, var2).color(var3);
        var0.vertex(var1, var2, -var2, -var2).color(var3);
        var0.vertex(var1, -var2, -var2, -var2).color(var3);
        var0.vertex(var1, -var2, var2, -var2).color(var3);
        var0.vertex(var1, var2, var2, -var2).color(var3);
    }

    private int priv_tjx(int var1, float var2) {
        String s = this.typeColor.getValue();

        int i = this.priv_xjv(switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.fade(var1);
        });
        return ColorUtil.replAlpha(i, (int)(MathHelper.clamp(var2, 0.0F, 1.0F) * 255.0F));
    }

    private void priv_bjx(VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, int var8) {
        var1.vertex(var2, var3, var4, var5).color(var8).texture(var6, var7);
    }

    private void priv_aajw(RenderEvent var1, Immediate var2, LivingEntity var3, float var4) {
        Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
        Vec3d vec3d1 = var3.getLerpedPos(var1.getTickDelta());
        double d0 = vec3d1.x - vec3dx.x;
        double d1 = vec3d1.y - vec3dx.y + 0.01;
        double d2 = vec3d1.z - vec3dx.z;
        float f = Math.max(0.1F, this.pentagramSpeed.getValue());
        float f1 = mc.player != null ? (float)mc.player.age + var1.getTickDelta() : var1.getTickDelta();
        float f2 = f1 * 18.0F * f;
        float f3 = -f1 * 18.0F * f;
        float f4 = 1.0F + 0.06F * MathHelper.sin((double)(f1 * 0.12F));
        float f5 = (0.82F + var3.getWidth() * 0.55F) * var4 * f4;
        Identifier identifier = IDENTIFIER_17;
        Identifier identifier1 = IDENTIFIER_18;
        Function function = this.pentagramThroughWalls.getValue() ? FUNCTION_4 : FUNCTION_3;
        MatrixStack matrixstack = var1.getMatrixStack();
        this.priv_ajx(matrixstack, var2, (RenderLayer)function.apply(identifier), d0, d1, d2, f2, f5 * 1.6F, var4 * 1.05F);
        this.priv_ajx(matrixstack, var2, (RenderLayer)function.apply(identifier1), d0, d1, d2, f3, f5 * 1.98F, var4 * 0.95F);
        this.priv_bbjw(matrixstack, var2, (RenderLayer)function.apply(identifier), d0, d1, d2, f2, f5 * 0.8F, var4);
        this.priv_bbjw(matrixstack, var2, (RenderLayer)function.apply(identifier1), d0, d1, d2, f3, f5 * 0.99F, var4);
    }

    private void priv_jjw(MatrixStack var1, VertexConsumer var2, Quaternionf var3, Quaternionf var4, double var5, double var7, double var9, float var11, int var12) {
        var1.push();
        var1.translate(var5, var7, var9);
        var1.multiply(var3);
        var1.multiply(var4);
        var1.scale(var11, var11, var11);
        int i = var12 >>> 24 & 0xFF;
        priv_pjx(var2, var1.peek().getPositionMatrix(), var12, var12, var12, var12, i);
        var1.pop();
    }

    private void priv_hjx(RenderEvent var1, Immediate var2) {
        LivingEntity livingentity = this.livingEntity3;
        if (livingentity != null) {
            this.innerNj2.setForward(this.flag);
            this.innerNj3.setForward(this.innerNj2.get() >= 0.6F);
            if (!this.innerNj2.finished(false)) {
                Vec3d vec3dx = livingentity.getLerpedPos(var1.getTickDelta());
                Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
                float f = (float)(vec3dx.x - vec3d1.x);
                float f1 = (float)(vec3dx.y - vec3d1.y + (double)(livingentity.getHeight() * 0.5F));
                float f2 = (float)(vec3dx.z - vec3d1.z);
                float f3 = Math.max(0.55F, livingentity.getWidth() * 1.1F);
                float f4 = (float)Math.sin(Math.toRadians((double)(this.floatValue7 * 0.7F))) * 8.0F;
                VertexConsumer vertexconsumer = var2.getBuffer(this.priv_jjx().apply(IDENTIFIER_10));
                Matrix4f matrix4fx = var1.getMatrixStack().peek().getPositionMatrix();

                for (int i = 0; i < 2; i++) {
                    float f5 = i == 0 ? this.innerNj2.get() : this.innerNj3.get();
                    if (!(f5 <= 0.004F)) {
                        float f6 = f3 * (1.35F - 0.35F * f5);
                        float f7 = (i == 0 ? 26.0F : -26.0F) + f4;
                        this.quaternionf
                            .rotationY((float)Math.toRadians((double)(this.floatValue7 * 0.5F + (float)i * 90.0F)))
                            .rotateX((float)Math.toRadians((double)f7));
                        int j = Math.max(4, Math.round((float) (Math.PI * 2) * f6 / 0.73599994F));
                        float f8 = this.floatValue7 * 0.004F * (i == 0 ? 1.0F : -1.0F);

                        for (int k = 0; k < 64; k++) {
                            float f9 = (float)k / 64.0F;
                            float f10 = (float)(k + 1) / 64.0F;
                            int l = ColorUtil.multAlpha(this.priv_sjv(k * 360 / 64), f5);
                            float f11 = f9 * (float)j + f8;
                            float f12 = f10 * (float)j + f8;
                            this.priv_kjx(vertexconsumer, matrix4fx, f, f1, f2, f6, f9, -0.08F, f11, 0.61F, l);
                            this.priv_kjx(vertexconsumer, matrix4fx, f, f1, f2, f6, f10, -0.08F, f12, 0.61F, l);
                            this.priv_kjx(vertexconsumer, matrix4fx, f, f1, f2, f6, f10, 0.08F, f12, 0.39F, l);
                            this.priv_kjx(vertexconsumer, matrix4fx, f, f1, f2, f6, f9, 0.08F, f11, 0.39F, l);
                        }
                    }
                }

                if (this.chainsTrident.getValue()) {
                    this.priv_djx(var1, var2, matrix4fx);
                }
            }
        }
    }

    private void priv_pjw(RenderEvent var1, Immediate var2, LivingEntity var3, float var4) {
        long i = System.currentTimeMillis();
        float f = this.newSpeed.getValue();
        float f1 = (float)Math.sin((double)this.priv_ijv(var3) * (Math.PI / 10));
        int j = ColorUtil.multAlpha(this.priv_rjv(), var4);
        int k = this.priv_ejv((int)(255.0F * var4));
        int l = ColorUtil.overCol(j, k, f1);
        MatrixStack matrixstack = var1.getMatrixStack();
        Vec3d vec3dx = var3.getLerpedPos(var1.getTickDelta());
        Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
        float f2 = var3.getWidth();
        float f3 = var3.getHeight();
        this.priv_ljw(var1, var2, matrixstack, vec3dx, vec3d1, l, f2, f3, var4, f, i);
    }

    private void priv_xjx(
        VertexConsumer var1,
        Matrix4f var2,
        double var3,
        double var5,
        double var7,
        double var9,
        float var11,
        float var12,
        float var13,
        float var14,
        int var15,
        double var16,
        float var18
    ) {
        int i = this.priv_ojx(var3, var14, var16, var18);
        int j = this.priv_ojx(var5, var14, var16, var18);
        this.priv_ejx(
            var1,
            var2,
            this.priv_ijx(var3, var7, var11, var12, var13, var15, var16),
            this.priv_vjx(var7, var12, var13, var16),
            this.priv_ujx(var3, var7, var11, var12, var13, var15, var16),
            i
        );
        this.priv_ejx(
            var1,
            var2,
            this.priv_ijx(var3, var9, var11, var12, var13, var15, var16),
            this.priv_vjx(var9, var12, var13, var16),
            this.priv_ujx(var3, var9, var11, var12, var13, var15, var16),
            i
        );
        this.priv_ejx(
            var1,
            var2,
            this.priv_ijx(var5, var9, var11, var12, var13, var15, var16),
            this.priv_vjx(var9, var12, var13, var16),
            this.priv_ujx(var5, var9, var11, var12, var13, var15, var16),
            j
        );
        this.priv_ejx(
            var1,
            var2,
            this.priv_ijx(var5, var7, var11, var12, var13, var15, var16),
            this.priv_vjx(var7, var12, var13, var16),
            this.priv_ujx(var5, var7, var11, var12, var13, var15, var16),
            j
        );
    }

    private static void priv_ojw(
        Matrix4f var0, BufferBuilder var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, float var10, float var11
    ) {
        float f = var5 - var2;
        float f1 = var6 - var3;
        float f2 = var7 - var4;
        float f3 = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
        if (!(f3 < 1.0E-5F)) {
            float f4 = f / f3;
            float f5 = f1 / f3;
            float f6 = f2 / f3;
            var1.vertex(var0, var2, var3, var4).color(priv_gjw(var9, var10)).normal(f4, f5, f6).lineWidth(var8);
            var1.vertex(var0, var5, var6, var7).color(priv_gjw(var9, var11)).normal(f4, f5, f6).lineWidth(var8);
        }
    }

    private static void priv_pjx(VertexConsumer var0, Matrix4f var1, int var2, int var3, int var4, int var5, int var6) {
        var0.vertex(var1, -0.5F, -0.5F, 0.0F)
            .color(ColorUtil.replAlpha(var2, var6))
            .texture(0.0F, 1.0F)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
        var0.vertex(var1, 0.5F, -0.5F, 0.0F)
            .color(ColorUtil.replAlpha(var3, var6))
            .texture(1.0F, 1.0F)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
        var0.vertex(var1, 0.5F, 0.5F, 0.0F)
            .color(ColorUtil.replAlpha(var4, var6))
            .texture(1.0F, 0.0F)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
        var0.vertex(var1, -0.5F, 0.5F, 0.0F)
            .color(ColorUtil.replAlpha(var5, var6))
            .texture(0.0F, 0.0F)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
    }

    private void priv_ijw(RenderEvent var1, BufferBuilder var2, LivingEntity var3, float var4, float var5, float var6) {
        int i = this.priv_rjv();
        float f = (float)(i >>> 24 & 0xFF);
        int j = ColorUtil.overCol(i, this.hitColor.getValue(), var5) & 16777215;
        float f1 = f * var4 * var6;
        float f2 = var3.getWidth() * 0.75F + 0.16F;
        float f3 = var3.getHeight();
        Vec3d vec3dx = var3.getLerpedPos(var1.getTickDelta()).subtract(mc.gameRenderer.getCamera().getCameraPos());
        MatrixStack matrixstack = var1.getMatrixStack();
        matrixstack.push();
        matrixstack.translate(vec3dx.x, vec3dx.y, vec3dx.z);
        Matrix4f matrix4fx = matrixstack.peek().getPositionMatrix();
        float f4 = this.floatValue6;
        int k = (int)(f4 * 6.0F);
        float f5 = f4 * 6.0F - (float)k;

        for (int l = 0; l < 3; l++) {
            float f6 = f4 * 1.3F + (float)l / 3.0F;
            int i1 = (int)Math.floor((double)f6);
            float f7 = f6 - (float)i1;
            float f8 = MathHelper.clamp(f7 / 0.08F, 0.0F, 1.0F);
            float f9 = 1.0F - MathHelper.clamp((f7 - 0.42F) / 0.3F, 0.0F, 1.0F);
            float f10 = f8 * f9 * MathHelper.clamp(0.55F + 0.45F * lightningNoise(l, 900, k * 4), 0.0F, 1.0F);
            if (!(f10 <= 0.01F)) {
                float f11 = f3 * 0.16F * (float)Math.sin((double)(f4 * 1.7F + (float)l * 2.1F));
                float f12 = lightningNoise(l, 11, i1) * (float) Math.PI;
                float f13 = 0.6F + 0.5F * Math.abs(lightningNoise(l, 12, i1));
                float f14 = lightningNoise(l, 13, i1) >= 0.0F ? 1.0F : -1.0F;
                float f15 = f3 * (0.85F + 0.05F * lightningNoise(l, 14, i1));
                float f16 = f3 * 0.67F;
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
                        priv_ujw(matrix4fx, var2, f19, f20, f21, f24, f26, f25, 22.0F, 0.4F, j, f1, k1, k, f5, f10, var4);
                        priv_ujw(matrix4fx, var2, f19, f20, f21, f24, f26, f25, 10.0F, 1.0F, j, f1, k1, k, f5, f10, var4);
                        priv_ujw(matrix4fx, var2, f19, f20, f21, f24, f26, f25, 9.0F, 1.0F, j, f1, k1, k, f5, f10, var4);
                    }

                    f19 = f24;
                    f20 = f26;
                    f21 = f25;
                }
            }
        }

        matrixstack.pop();
    }

    private void priv_yjw(VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, float var6, int var7) {
        float f = (var5 * 2.0F - 1.0F) * var3;
        float f1 = (1.0F - var6 * 2.0F) * var4;
        var1.vertex(var2, f, f1, 0.0F).color(var7).texture(var5, var6);
    }

    private float priv_ijx(double var1, double var3, float var5, float var6, float var7, int var8, double var9) {
        double d0 = (double)var5 + (double)var6 * Math.cos(var3) + Math.sin(var1 * (double)var8 + var9 * 3.0) * 0.03 * (double)var7;
        return (float)(Math.cos(var1) * d0);
    }

    private float priv_ujx(double var1, double var3, float var5, float var6, float var7, int var8, double var9) {
        double d0 = (double)var5 + (double)var6 * Math.cos(var3) + Math.sin(var1 * (double)var8 + var9 * 3.0) * 0.03 * (double)var7;
        return (float)(Math.sin(var1) * d0);
    }

    private void priv_zjx(MatrixStack var1, LivingEntity var2, Vec3d var3, Vec3d var4, int var5, float var6) {
        var1.translate(
            var3.x - var4.x, var3.y - var4.y + (double)(var2.getHeight() / 2.0F), var3.z - var4.z
        );
        var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
        var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
        var1.translate(0.0F, 0.0F, -var2.getWidth());
        var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var6 + 180.0F * (float)var5));
    }

    private void priv_kjx(
        VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, int var11
    ) {
        float f = var7 * (float) (Math.PI * 2);
        this.quaternionf.transform(MathHelper.cos((double)f) * var6, var8, MathHelper.sin((double)f) * var6, this.vector3f);
        float f1 = var3 + this.vector3f.x;
        float f2 = var4 + this.vector3f.y;
        float f3 = var5 + this.vector3f.z;
        var1.vertex(var2, f1, f2, f3).color(var11).texture(var9, var10);
    }

    private void priv_mjw(RenderEvent var1, Immediate var2, LivingEntity var3, float var4) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d vec3dx = camera.getCameraPos();
        Vec3d vec3d1 = var3.getLerpedPos(var1.getTickDelta());
        double d0 = vec3d1.y + (double)var3.getHeight() * 0.45;
        double d1 = ((double)var3.getWidth() + 0.35) * (double)this.swordRadius.getValue().floatValue();
        long i = System.currentTimeMillis();
        if (this.longValue4 == 0L) {
            this.longValue4 = i;
        }

        float f = (float)(i - this.longValue4) / 1000.0F;
        this.longValue4 = i;
        if (f > 0.1F) {
            f = 0.1F;
        }

        float f1 = Math.min(2.0F, Math.max(0.2F, f * 60.0F));
        long j = Math.max(200L, this.swordSpeed.getValue().longValue());
        if (this.livingEntity2 != var3) {
            this.livingEntity2 = var3;
            this.intValue = var3.hurtTime;
            double d2 = (double)(i % j) / (double)j * (float) (Math.PI * 2);

            for (int k = 0; k < 8; k++) {
                TargetEsp.Inner_mn targetesp$inner_mn = this.innerMns[k];
                double d3 = d2 + (double)((float)k * (float) (Math.PI / 4));
                targetesp$inner_mn.x = vec3d1.x + Math.cos(d3) * d1;
                targetesp$inner_mn.y = d0;
                targetesp$inner_mn.z = vec3d1.z + Math.sin(d3) * d1;
                targetesp$inner_mn.vx = targetesp$inner_mn.vy = targetesp$inner_mn.vz = 0.0;
                targetesp$inner_mn.roll = 0.0F;
                targetesp$inner_mn.pitch = 0.0F;
                targetesp$inner_mn.initialized = true;
            }
        }

        double d14 = (double)(i % j) / (double)j * (float) (Math.PI * 2);
        int i1 = var3.hurtTime;
        boolean flag1 = i1 > this.intValue && i1 >= 9;
        this.intValue = i1;
        float f6 = (float)Math.sin((double)this.priv_ijv(var3) * (Math.PI / 10));
        float f2 = this.swordBobbing.getValue();
        boolean flagx = this.swordPhysics.getValue();

        for (int l = 0; l < 8; l++) {
            TargetEsp.Inner_mn targetesp$inner_mn1 = this.innerMns[l];
            double d4 = d14 + (double)((float)l * (float) (Math.PI / 4));
            double d5 = Math.sin((double)i * 0.0035 + (double)l * (Math.PI / 4)) * (double)f2;
            double d6 = vec3d1.x + Math.cos(d4) * d1;
            double d7 = d0 + d5;
            double d8 = vec3d1.z + Math.sin(d4) * d1;
            if (flag1) {
                double d9 = targetesp$inner_mn1.x - vec3d1.x;
                double d10 = targetesp$inner_mn1.z - vec3d1.z;
                double d11 = Math.hypot(d9, d10);
                if (d11 > 0.001) {
                    double d13 = 0.16 + Math.random() * 0.06;
                    targetesp$inner_mn1.vx += d9 / d11 * d13;
                    targetesp$inner_mn1.vz += d10 / d11 * d13;
                    targetesp$inner_mn1.vy += 0.07;
                }

                targetesp$inner_mn1.roll = targetesp$inner_mn1.roll + (float)((Math.random() - 0.5) * 28.0);
            }

            if (flagx) {
                double d15 = 0.22 * (double)f1;
                double d16 = Math.pow(0.78, (double)f1);
                targetesp$inner_mn1.vx = (targetesp$inner_mn1.vx + (d6 - targetesp$inner_mn1.x) * d15) * d16;
                targetesp$inner_mn1.vy = (targetesp$inner_mn1.vy + (d7 - targetesp$inner_mn1.y) * d15) * d16;
                targetesp$inner_mn1.vz = (targetesp$inner_mn1.vz + (d8 - targetesp$inner_mn1.z) * d15) * d16;
                targetesp$inner_mn1.x = targetesp$inner_mn1.x + targetesp$inner_mn1.vx * (double)f1;
                targetesp$inner_mn1.y = targetesp$inner_mn1.y + targetesp$inner_mn1.vy * (double)f1;
                targetesp$inner_mn1.z = targetesp$inner_mn1.z + targetesp$inner_mn1.vz * (double)f1;
                float f8 = (float)Math.toRadians((double)camera.getYaw());
                double d12 = -targetesp$inner_mn1.vx * Math.cos((double)f8) - targetesp$inner_mn1.vz * Math.sin((double)f8);
                float f4 = (float)MathHelper.clamp(d12 * 130.0, -42.0, 42.0);
                float f5 = (float)MathHelper.clamp(-targetesp$inner_mn1.vy * 85.0, -32.0, 32.0);
                targetesp$inner_mn1.roll = MathHelper.lerp(0.25F * f1, targetesp$inner_mn1.roll, f4);
                targetesp$inner_mn1.pitch = MathHelper.lerp(0.25F * f1, targetesp$inner_mn1.pitch, f5);
            } else {
                targetesp$inner_mn1.x = d6;
                targetesp$inner_mn1.y = d7;
                targetesp$inner_mn1.z = d8;
                targetesp$inner_mn1.vx = targetesp$inner_mn1.vy = targetesp$inner_mn1.vz = 0.0;
                targetesp$inner_mn1.roll = 0.0F;
                targetesp$inner_mn1.pitch = 0.0F;
            }
        }

        MatrixStack matrixstack = var1.getMatrixStack();
        int j1 = this.priv_ejv(255);
        float f7 = 0.2F * this.swordSize.getValue();
        float f3 = 0.4F * this.swordSize.getValue();
        int k1 = ColorUtil.overCol(ColorUtil.multAlpha(this.priv_rjv(), var4), j1, f6);
        if (this.swordGlow.getValue()) {
            VertexConsumer vertexconsumer = var2.getBuffer(FUNCTION_2.apply(IDENTIFIER_8));
            int l1 = ColorUtil.replAlpha(k1, (int)(115.0F * var4 * (1.0F + f6 * 0.65F)));

            for (TargetEsp.Inner_mn targetesp$inner_mn2 : this.innerMns) {
                this.priv_njw(vertexconsumer, matrixstack, camera, vec3dx, targetesp$inner_mn2, f7 * 1.35F, f3 * 1.35F, l1);
            }

            var2.draw(FUNCTION_2.apply(IDENTIFIER_8));
        }

        VertexConsumer vertexconsumer1 = var2.getBuffer(FUNCTION.apply(IDENTIFIER_7));
        int i2 = ColorUtil.replAlpha(k1, (int)(255.0F * var4));

        for (TargetEsp.Inner_mn targetesp$inner_mn3 : this.innerMns) {
            this.priv_njw(vertexconsumer1, matrixstack, camera, vec3dx, targetesp$inner_mn3, f7, f3, i2);
        }

        var2.draw(FUNCTION.apply(IDENTIFIER_7));
    }

    private void priv_mjv(RenderEvent var1, Immediate var2, float var3, float var4, Vec3d var5) {
        if (this.isClassicMode()) {
            this.priv_cjx(var1, var2, var4, var5);
        } else if (var3 > 0.001F && this.target != null) {
            Vec3d vec3dx = this.target.getLerpedPos(var1.getTickDelta());
            double d0 = vec3dx.x - var5.x;
            double d1 = vec3dx.y - var5.y + (double)this.target.getHeight() / 2.0;
            double d2 = vec3dx.z - var5.z;
            MatrixStack matrixstack = var1.getMatrixStack();
            matrixstack.push();
            matrixstack.translate(d0, d1, d2);
            matrixstack.scale(var4, var4, var4);
            matrixstack.translate(-d0, -d1, -d2);
            String s = this.type.getValue();
            switch (s) {
                case "Ghosts":
                    this.priv_njv(var1, var2, var3);
                    break;
                case "Emblem":
                    this.priv_djw(var1, var2, var3);
                    break;
                case "Halo":
                    this.priv_qjw(var1, var2, var3);
                    break;
                case "Cubes":
                    this.priv_rjw(var1, var2, var3);
                    break;
                case "Swords":
                    this.priv_mjw(var1, var2, this.target, var3);
                    break;
                case "Pentagram":
                    this.priv_aajw(var1, var2, this.target, var3);
                    break;
                case "Lightning":
                    this.priv_sjw(var1, this.target, var3);
                    break;
                case "Missiles":
                    this.warheadsRenderer
                        .render(
                            matrixstack,
                            var2,
                            this.target,
                            this.warheadCount.getValue(),
                            this.warheadDistance.getValue(),
                            this.warheadSize.getValue(),
                            this.warheadSpin.getValue(),
                            this.warheadSpeed.getValue(),
                            this.warheadShards.getValue(),
                            this.warheadTint.getValue(),
                            this.priv_rjv(),
                            this.priv_sjv(180),
                            var3,
                            var1.getTickDelta()
                        );
                    break;
                case "Orbit Ring":
                    this.orbitRingRenderer
                        .renderOrbitRing(
                            matrixstack,
                            var2,
                            this.target,
                            this.donutRadius.getValue(),
                            this.donutSpeed.getValue(),
                            this.donutThickness.getValue(),
                            this.donutTilt.getValue(),
                            this.priv_rjv(),
                            this.priv_sjv(180),
                            var3,
                            var1.getTickDelta(),
                            this.glowThroughWalls.getValue()
                        );
                    break;
                case "Ghost Ring":
                    this.ghostsRenderer
                        .render(
                            matrixstack,
                            var2,
                            this.target,
                            true,
                            GhostsRenderer.Mode_sn.LOOP,
                            Math.round(this.ghostRingCount.getValue()),
                            this.ghostRingRadius.getValue(),
                            this.ghostRingSpeed.getValue(),
                            1.0F,
                            this.ghostRingThickness.getValue(),
                            this.ghostRingGlow.getValue(),
                            this.priv_bbjv(0),
                            this.priv_bbjv(180),
                            var3,
                            var1.getTickDelta(),
                            this.glowThroughWalls.getValue()
                        );
                    break;
                case "Crystals":
                    this.glowTargetRenderer
                        .render(
                            matrixstack,
                            var2,
                            this.target,
                            Math.round(this.crystalCount.getValue()),
                            this.crystalSize.getValue(),
                            this.crystalSpeed.getValue(),
                            this.crystalSpread.getValue(),
                            this.crystalThroughWalls.getValue(),
                            this.priv_rjv(),
                            this.priv_sjv(180),
                            var3,
                            var1.getTickDelta()
                        );
                    break;
                case "Spotlight":
                    this.priv_pjw(var1, var2, this.target, var3);
            }

            matrixstack.pop();
        }
    }

    private void priv_sjw(RenderEvent var1, LivingEntity var2, float var3) {
        long i = System.nanoTime();
        float f = this.longValue5 == 0L ? 0.016666668F : Math.min((float)(i - this.longValue5) / 1.0E9F, 0.05F);
        this.longValue5 = i;
        this.floatValue6 += f;
        this.innerNj.setForward(this.priv_ejw(var2));
        float f1 = this.lightningThroughWalls.getValue() ? this.innerNj.get() : 0.0F;
        float f2 = this.priv_ijv(var2);
        float f3 = (float)Math.sin((double)(f2 * (float) (Math.PI / 10)));
        this.priv_xjw(var1, var2, var3, f3, 1.0F, false);
        if (f1 > 0.01F) {
            this.priv_xjw(var1, var2, var3, f3, f1, true);
        }
    }

    private void priv_djw(RenderEvent var1, Immediate var2, float var3) {
        float f = this.priv_ijv(this.target);
        float f1 = (float)Math.sin((double)f * (Math.PI / 10));
        this.easedAnimation.update();
        if ((double)f1 != this.easedAnimation.getToValue()) {
            this.easedAnimation.run((double)f1, 0.09F, Easings.SINE_OUT);
        }

        float f2 = this.easedAnimation.get();
        int i = this.priv_ejv((int)(255.0F * var3));
        int j = ColorUtil.overCol(ColorUtil.multAlpha(this.priv_sjv(0), var3), i, f2);
        int k = ColorUtil.overCol(ColorUtil.multAlpha(this.priv_sjv(90), var3), i, f2);
        int l = ColorUtil.overCol(ColorUtil.multAlpha(this.priv_sjv(180), var3), i, f2);
        int i1 = ColorUtil.overCol(ColorUtil.multAlpha(this.priv_sjv(360), var3), i, f2);
        MatrixStack matrixstack = var1.getMatrixStack();
        String s = this.typeImages.getValue();

        Identifier identifier = switch (s) {
            case "Brackets" -> IDENTIFIER_4;
            case "Rings" -> IDENTIFIER_5;
            case "Corners" -> IDENTIFIER_6;
            case "Ring Arrows" -> IDENTIFIER_19;
            case "Frame" -> IDENTIFIER_20;
            case "Chevron Ring" -> IDENTIFIER_21;
            case "Star" -> IDENTIFIER_22;
            case "Flag" -> IDENTIFIER_23;
            default -> IDENTIFIER_3;
        };
        VertexConsumer vertexconsumer = var2.getBuffer(ROMB_ESP.apply(identifier));
        Vec3d vec3d1 = this.target.getLerpedPos(var1.getTickDelta());
        double d0 = vec3d1.x;
        double d1 = vec3d1.y;
        double d2 = vec3d1.z;
        Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
        matrixstack.push();
        matrixstack.translate(d0 - vec3dx.x, d1 - vec3dx.y + (double)(this.target.getHeight() / 1.75F), d2 - vec3dx.z);
        matrixstack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
        matrixstack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
        if (this.emblemMotion.is("Spin")) {
            float f3 = (float)((double)(Util.getMeasuringTimeMs() - this.longValue7) / this.speed_2.getValue().doubleValue() * 180.0 % 360.0);
            matrixstack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f3));
        }

        float f4 = this.size_2.getValue() * (0.92F + 0.08F * var3 + 0.12F * f2);
        matrixstack.scale(f4, f4, 1.0F);
        Matrix4f matrix4fx = matrixstack.peek().getPositionMatrix();
        priv_pjx(vertexconsumer, matrix4fx, j, k, l, i1, (int)(255.0F * var3));
        matrixstack.pop();
    }

    private void priv_tjw(RenderEvent var1, Immediate var2, float var3) {
        int i = this.fireflyCount.getValue().intValue();
        if (i > 0) {
            double d0 = (double)(System.currentTimeMillis() - LONG_VALUE) / 1000.0 * (double)this.fireflySpeed.getValue().floatValue();
            Vec3d vec3dx = this.target.getLerpedPos(var1.getTickDelta());
            Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
            float f = this.target.getHeight();
            double d1 = vec3dx.y + (double)f * 0.5;
            double d2 = (double)this.fireflyRadius.getValue().floatValue() + (double)this.target.getWidth() * 0.5;
            float f1 = this.fireflySize.getValue();
            int j = this.fireflyTrail.getValue().intValue();
            long k = System.currentTimeMillis();
            Camera camera = mc.gameRenderer.getCamera();
            Quaternionf quaternionfx = RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw());
            Quaternionf quaternionf1 = RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch());
            VertexConsumer vertexconsumer = var2.getBuffer(ROMB_ESP.apply(IDENTIFIER_2));
            MatrixStack matrixstack = var1.getMatrixStack();
            float f2 = (float)Math.sin((double)this.priv_ijv(this.target) * (Math.PI / 10));
            int l = this.priv_ejv((int)(255.0F * var3));

            for (int i1 = 0; i1 < i; i1++) {
                TargetEsp.Inner_jo targetesp$inner_jo = this.innerJos[i1];
                double d3 = d0 * targetesp$inner_jo.speedMultiplier + targetesp$inner_jo.phase;
                double d4 = d2 * (0.7 + 0.3 * Math.sin(d3 * 0.55 + targetesp$inner_jo.radiusPhase));
                double d5 = vec3dx.x + Math.cos(d3) * d4;
                double d6 = vec3dx.z + Math.sin(d3) * d4;
                double d7 = d1 + Math.sin(d3 * 0.8 + targetesp$inner_jo.heightPhase) * (double)f * 0.45 + Math.cos(d3) * d4 * targetesp$inner_jo.tilt;
                this.priv_cjw(targetesp$inner_jo, d5, d7, d6, k, j);
                float f3 = 0.7F + 0.3F * (float)Math.sin(d0 * 5.0 + targetesp$inner_jo.phase * 4.0);
                int j1 = this.priv_sjv(i1 * 360 / i);
                int k1 = ColorUtil.overCol(ColorUtil.multAlpha(j1, var3), l, f2);
                if (j > 1 && targetesp$inner_jo.trailCount > 1) {
                    for (int l1 = 0; l1 < targetesp$inner_jo.trailCount; l1++) {
                        float f4 = (float)(l1 + 1) / (float)targetesp$inner_jo.trailCount;
                        int i2 = ColorUtil.replAlpha(k1, (int)(140.0F * f4 * f4 * var3));
                        this.priv_jjw(
                            matrixstack,
                            vertexconsumer,
                            quaternionfx,
                            quaternionf1,
                            targetesp$inner_jo.trailX[l1] - vec3d1.x,
                            targetesp$inner_jo.trailY[l1] - vec3d1.y,
                            targetesp$inner_jo.trailZ[l1] - vec3d1.z,
                            f1 * 1.6F * (0.35F + 0.65F * f4),
                            i2
                        );
                    }
                }

                this.priv_jjw(
                    matrixstack,
                    vertexconsumer,
                    quaternionfx,
                    quaternionf1,
                    d5 - vec3d1.x,
                    d7 - vec3d1.y,
                    d6 - vec3d1.z,
                    f1 * 2.2F,
                    ColorUtil.replAlpha(k1, (int)(255.0F * var3 * f3))
                );
            }
        }
    }

    public boolean isClassicMode() {
        String s = this.type.getValue();

        return switch (s) {
            case "Chains", "Discs", "Water Ring", "Crossed Blades" -> true;
            default -> false;
        };
    }

    public boolean isClassic3DMode() {
        return this.isClassicMode() && !this.type.is("Crossed Blades");
    }

    @Subscribe
    public void onTridentHit(TridentHitEvent var1) {
        if (this.attachToProjectiles.getValue()) {
            LivingEntity livingentity = var1.getTarget();
            if (livingentity instanceof LivingEntity) {
                this.livingEntity4 = livingentity;
                this.longValue6 = System.currentTimeMillis();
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
    public void onWorldLoad(WorldLoadEvent var1) {
        this.bufferAllocator.clear();
        this.priv_fjv();
        this.livingEntity = null;
        this.tridentEntity = null;
        this.livingEntity4 = null;
        this.longValue6 = 0L;
        this.innerNj.setForward(false);
        this.longValue5 = 0L;
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.world != null && mc.player != null) {
            this.alpha.update();
            LivingEntity livingentity = this.priv_gjv();
            if (livingentity != null && this.onlyOnAim.getValue() && !this.priv_wjw(livingentity)) {
                livingentity = null;
            }

            long i = Util.getMeasuringTimeMs();
            float f = var1.getTickDelta();
            Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
            List<String> list = this.type.pickedValues();
            if (livingentity != null) {
                if (livingentity != this.target) {
                    if (this.target != null
                        && this.vec3d != null
                        && this.alpha.get() > 0.01F
                        && !this.onlyOnAim.getValue()
                        && (list.size() != 1 || !this.type.is("Crossed Blades"))) {
                        this.vec3d2 = this.vec3d;
                        this.floatValue4 = (this.target.getWidth() * 0.5F + 0.2F) * this.espSize.getValue();
                        this.floatValue5 = this.alpha.get();
                        this.longValue3 = i;
                    }

                    this.alpha.set((double)Math.min(this.alpha.get(), 0.45F));
                    this.priv_pjv();
                    this.target = livingentity;
                }

                this.vec3d = this.target.getLerpedPos(f).add(0.0, (double)this.target.getHeight() * 0.5, 0.0);
            }

            this.flag = livingentity != null;
            if (livingentity != null) {
                this.livingEntity3 = livingentity;
            }

            int j = this.flag ? 1 : 0;
            if (this.alpha.getToValue() != (double)j) {
                this.alpha.run((double)j, 0.15F, Easings.SINE_OUT);
            }

            float f1 = this.alpha.get();
            if (j == 0 && f1 <= 0.001F && this.target != null) {
                this.target = null;
                this.vec3d = null;
                this.priv_pjv();
                this.warheadsRenderer.clear();
            }

            GlowScene glowscene = null;
            if (this.shaderGlow.getValue() && f1 > 0.001F && this.target != null) {
                glowscene = GlowScene.getInstance();
                glowscene.captureBefore();
            }

            this.floatValue3 = f;
            Immediate immediatex = this.immediate;
            float f2 = this.priv_wjv(i, f) * this.espSize.getValue();
            if (!list.contains("Ghosts") && !list.contains("Ghost Ring")) {
                this.priv_ljv(var1.getMatrixStack(), immediatex, vec3dx, i);
            } else {
                this.vec3d2 = null;
            }

            try {
                for (String s : list) {
                    if (list.size() > 1) {
                        this.type.pretend(s);
                    }

                    this.floatValue2 = this.priv_vjv(this.target);
                    this.priv_mjv(var1, immediatex, f1, f2, vec3dx);
                }
            } finally {
                this.floatValue2 = 0.0F;
                this.type.pretend(null);
            }

            immediatex.draw();
            if (glowscene != null) {
                glowscene.finish(this.priv_rjv(), this.glowRadius.getValue(), this.glowStrength.getValue(), 1.2F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (this.type.is("Crossed Blades")) {
            LivingEntity livingentity = this.livingEntity3;
            if (livingentity != null && mc.world != null && mc.player != null) {
                Vec3d vec3dx = livingentity.getLerpedPos(var1.getPartialTicks()).add(0.0, (double)livingentity.getHeight() / 2.0 + 0.2, 0.0);
                boolean flagx = this.priv_gjx(livingentity);
                this.innerNj6.setForward(this.flag);
                if (!this.innerNj6.finished(false)) {
                    this.innerNj7.setForward(this.innerNj6.finished() && this.innerNj6.isForward() && this.flag);
                    if (this.innerNj12.finished()) {
                        this.innerNj12.setForward(!this.innerNj12.isForward());
                    }

                    this.innerNj13.setForward(this.innerNj12.isForward());
                    this.innerNj14.setForward(this.flag && livingentity.hurtTime >= 5);
                    this.innerNj11.setForward(this.flag && flagx);
                    this.innerNj9.setForward(this.innerNj11.finished() && this.innerNj11.isForward());
                    this.innerNj10.setForward(this.innerNj9.finished() && this.innerNj9.isForward());
                    this.innerNj8.setForward(this.innerNj10.finished() && this.innerNj10.isForward() || this.flag && !flagx);
                    if (MathUtil.isInFrontOfCamera(vec3dx)) {
                        Vec3d vec3d1 = MathUtil.worldSpaceToScreenSpace(vec3dx);
                        if (vec3d1.z > 0.0 && vec3d1.z < 1.0 && Double.isFinite(vec3d1.x) && Double.isFinite(vec3d1.y)) {
                            this.floatValue8 = (float)vec3d1.x;
                            this.floatValue9 = (float)vec3d1.y;
                            float f = this.innerNj6.get();
                            float f1 = this.innerNj7.get();
                            float f2 = this.innerNj14.get();
                            float f3 = this.innerNj11.get();
                            float f4 = this.innerNj10.get();
                            float f5 = this.innerNj12.get();
                            float f6 = this.innerNj8.get();
                            float f7 = (float)Math.sin((double)this.priv_ijv(livingentity) * (Math.PI / 10));
                            int i = ColorUtil.overCol(this.priv_zjv(0), this.hitColor.getValue(), f7);
                            int j = ColorUtil.overCol(this.priv_zjv(180), this.hitColor.getValue(), f7);
                            int k = ColorUtil.replAlpha(i, f);
                            int l = ColorUtil.replAlpha(j, f);
                            float f8 = 50.0F;
                            float f9 = -45.0F + 45.0F * f1 - 2.5F + 5.0F * f5 + 15.0F * f2 - 25.0F * f3;
                            float f10 = -f8 + f8 / 2.0F * f1 + 5.0F * f2 - 35.0F * f3 + 35.0F * f4;
                            this.priv_fjx(IDENTIFIER_13, f10, f10, f8, f9, k);
                            float f11 = 315.0F - 45.0F * f1 + 2.5F - 5.0F * f5 - 15.0F * f2 + 25.0F * f3;
                            float f12 = -f8 / 2.0F * f1 - 5.0F * f2 + 35.0F * f3 - 35.0F * f4;
                            this.priv_fjx(IDENTIFIER_13, f12, f12, f8, f11, l);
                            if (this.innerNj11.isForward()) {
                                int i1 = ColorUtil.replAlpha(j, f * (1.0F - f6));
                                float f13 = -f8 / 2.0F + f8 / 2.0F * f6;
                                this.priv_fjx(IDENTIFIER_14, f13, -f8 / 2.0F, f8, 0.0F, i1);
                                float f14 = -f8 / 2.0F + f8 / 2.0F * f6;
                                this.priv_fjx(IDENTIFIER_15, -f8 / 2.0F, f14, f8, 0.0F, i1);
                                float f15 = -f8 / 2.0F - f8 / 2.0F * f6;
                                this.priv_fjx(IDENTIFIER_16, f15, -f8 / 2.0F, f8, 0.0F, i1);
                            }

                            int j1 = ColorUtil.replAlpha(i, f1 * f * 0.5F);
                            this.priv_fjx(IDENTIFIER_9, -f8 * 1.5F, -f8 * 1.5F, f8 * 3.0F, 0.0F, j1);
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (var1.getTarget() instanceof LivingEntity livingentity) {
            if (this.trackAttacked.getValue()) {
                this.livingEntity = livingentity;
                this.longValue2 = System.currentTimeMillis();
            }

            if (this.type.is("Missiles")) {
                this.warheadsRenderer.requestLaunch(livingentity);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        GlowScene.getInstance().invalidate();
        this.priv_fjv();
        this.livingEntity = null;
        this.tridentEntity = null;
        this.livingEntity4 = null;
        this.innerNj.setForward(false);
        this.longValue5 = 0L;
    }

    private void priv_cjx(RenderEvent var1, Immediate var2, float var3, Vec3d var4) {
        float f = this.classicSpeed.getValue();
        this.floatValue7 = (float)((double)(System.currentTimeMillis() - LONG_VALUE) / 1000.0 * 80.0 * (double)(f / 10.0F));
        LivingEntity livingentity = this.livingEntity3;
        MatrixStack matrixstack = var1.getMatrixStack();
        matrixstack.push();
        if (livingentity != null) {
            Vec3d vec3dx = livingentity.getLerpedPos(var1.getTickDelta());
            double d0 = vec3dx.x - var4.x;
            double d1 = vec3dx.y - var4.y + (double)livingentity.getHeight() / 2.0;
            double d2 = vec3dx.z - var4.z;
            matrixstack.translate(d0, d1, d2);
            matrixstack.scale(var3, var3, var3);
            matrixstack.translate(-d0, -d1, -d2);
        }

        String s = this.type.getValue();
        switch (s) {
            case "Chains":
                this.priv_hjx(var1, var2);
                break;
            case "Discs":
                this.priv_rjx(var1, var2);
                break;
            case "Water Ring":
                this.priv_sjx(var1, var2);
        }

        matrixstack.pop();
    }

    static {
        for (int i = 0; i <= 360; i++) {
            double d0 = Math.toRadians((double)i);
            FLOAT_VALUES[i] = (float)Math.cos(d0);
            FLOAT_VALUES_2[i] = (float)Math.sin(d0);
        }

        LONG_VALUE = System.currentTimeMillis();
        DOUBLE_UNARY_OPERATOR = var0x -> 1.0 + 3.70158 * Math.pow(var0x - 1.0, 3.0) + 2.70158 * Math.pow(var0x - 1.0, 2.0);
        DOUBLE_UNARY_OPERATOR_2 = var0x -> 1.0 + 2.70158 * Math.pow(var0x - 1.0, 3.0) + 1.70158 * Math.pow(var0x - 1.0, 2.0);
        DOUBLE_UNARY_OPERATOR_3 = var0x -> -(Math.cos(Math.PI * var0x) - 1.0) / 2.0;
        DOUBLE_UNARY_OPERATOR_4 = var0x -> var0x < 0.5 ? 4.0 * var0x * var0x * var0x : 1.0 - Math.pow(-2.0 * var0x + 2.0, 3.0) / 2.0;
        VECTOR3F = new Vector3f(0.0F, 1.0F, 0.0F);
        RENDER_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "ring_esp_fill"))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(BlendFunction.LIGHTNING)
                .build()
        );
        RENDER_PIPELINE_2 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "ring_esp_line"))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(BlendFunction.LIGHTNING)
                .build()
        );
        RENDER_LAYER = RenderLayer.of("ring_esp_fill", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(65536).build());
        RENDER_LAYER_2 = RenderLayer.of("ring_esp_line", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(16384).build());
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
            var0x -> {
                RenderSetup rendersetup = RenderSetup.builder(ROMB_ESP_PIPELINE)
                    .texture("Sampler0", var0x)
                    .translucent()
                    .expectedBufferSize(1536)
                    .build();
                return RenderLayer.of("wtex", rendersetup);
            }
        );
        RENDER_PIPELINE_3 = RenderPipelines.register(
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
        RENDER_PIPELINE_4 = RenderPipelines.register(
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
        FUNCTION = Util.memoize(
            var0x -> RenderLayer.of(
                    "sword_esp_translucent",
                    RenderSetup.builder(RENDER_PIPELINE_3).texture("Sampler0", var0x).translucent().expectedBufferSize(2048).build()
                )
        );
        FUNCTION_2 = Util.memoize(
            var0x -> RenderLayer.of(
                    "sword_esp_glow",
                    RenderSetup.builder(RENDER_PIPELINE_4).texture("Sampler0", var0x).translucent().expectedBufferSize(2048).build()
                )
        );
        RENDER_PIPELINE_5 = RenderPipelines.register(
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
        RENDER_PIPELINE_6 = RenderPipelines.register(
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
        FUNCTION_3 = Util.memoize(
            var0x -> RenderLayer.of(
                    "pentagram_esp", RenderSetup.builder(RENDER_PIPELINE_5).texture("Sampler0", var0x).expectedBufferSize(32768).build()
                )
        );
        FUNCTION_4 = Util.memoize(
            var0x -> RenderLayer.of(
                    "pentagram_esp_through", RenderSetup.builder(RENDER_PIPELINE_6).texture("Sampler0", var0x).expectedBufferSize(32768).build()
                )
        );
        RENDER_PIPELINE_7 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "classic_torus_occluded"))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(BlendFunction.TRANSLUCENT)
                .build()
        );
        RENDER_PIPELINE_8 = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", "classic_torus_through"))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withCull(false)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withBlend(BlendFunction.TRANSLUCENT)
                .build()
        );
        RENDER_LAYER_3 = RenderLayer.of("classic_torus_occluded", RenderSetup.builder(RENDER_PIPELINE_7).expectedBufferSize(65536).build());
        RENDER_LAYER_4 = RenderLayer.of("classic_torus_through", RenderSetup.builder(RENDER_PIPELINE_8).expectedBufferSize(65536).build());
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

        public Inner_nj(int var1, DoubleUnaryOperator var2) {
            this.intValue = var1;
            this.doubleUnaryOperator = var2;
            this.reset();
        }

        public void reset() {
            this.forward = false;
            this.longValue = System.currentTimeMillis() - (long)this.intValue;
        }

        public float get() {
            long i = System.currentTimeMillis() - this.longValue;
            double d0 = Math.min(1.0, Math.max(0.0, (double)i / (double)this.intValue));
            double d1 = this.doubleUnaryOperator.applyAsDouble(d0);
            return (float)(this.forward ? d1 : 1.0 - d1);
        }

        public boolean finished() {
            return this.finished(this.forward);
        }

        public boolean finished(boolean var1) {
            return System.currentTimeMillis() - this.longValue >= (long)this.intValue && this.forward == var1;
        }

        public boolean isForward() {
            return this.forward;
        }

        public void setForward(boolean var1) {
            if (var1 != this.forward) {
                long i = System.currentTimeMillis();
                long j = i - this.longValue;
                this.longValue = i - ((long)this.intValue - Math.min((long)this.intValue, j));
                this.forward = var1;
            }
        }
    }
}
