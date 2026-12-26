package zelesta.topka.features.module.impl.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlowScene;
import zelesta.topka.other.utils.render.JumpWavesRenderer;
import zelesta.topka.other.utils.render.shader.ScanWorldEffect;

@ModuleInfo(
    name = "Hit Effect",
    desc = "Custom hit visual FX",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class HitEffect extends Module {
    private static final int INT_VALUE_128 = 8;
    private static final int INT_VALUE_129 = 15267071;
    private static final float FLOAT_VALUE_79 = 0.12F;
    private static final float FLOAT_VALUE_80 = 10.0F;
    private static final float FLOAT_VALUE_81 = 0.25F;
    private static final Identifier BUBBLE1 = Identifier.of("client", "textures/effects/bubble_1.png");
    private static final Identifier BUBBLE2 = Identifier.of("client", "textures/effects/bubble_2.png");
    private static final Identifier HIT_MARKER_X = Identifier.of("client", "textures/effects/hit_marker_x.png");
    private static final Identifier BUBBLE = Identifier.of("client", "textures/visuals/jumpcircle/bubble.png");
    private static final Identifier BUBBLE_2 = Identifier.of("client", "textures/visuals/jumpcircle/bubble2.png");
    private static final Identifier BUBBL2E = Identifier.of("client", "textures/visuals/jumpcircle/bubbl2e.png");
    private static final Identifier TYPE1 = Identifier.of("client", "textures/visuals/jumpcircle/type1.jpg");
    private static final Identifier TYPE2 = Identifier.of("client", "textures/visuals/jumpcircle/type2.jpg");
    private static final Identifier TYPE3 = Identifier.of("client", "textures/visuals/jumpcircle/type3.jpg");
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Bubble", "Scan", "Both", "Sprite", "X Marker");
    public final ModeSetting spriteType = new ModeSetting(this, "Sprite type", "Default", "Bubble", "Orb", "Donut", "Type 1", "Type 2", "Type 3")
        .setVisible(() -> this.mode.is("Sprite"));
    public final NumberSetting spriteSize = new NumberSetting(this, "Sprite size", 0.35F, 0.1F, 2.0F, 0.05F).setVisible(this::hasSprites);
    public final NumberSetting spriteTime = new NumberSetting(this, "Sprite time", 600.0F, 200.0F, 2000.0F, 50.0F).setVisible(this::hasSprites);
    public final NumberSetting spinSpeed = new NumberSetting(this, "Spin speed", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::hasSprites);
    public final BooleanSetting shaderGlow = new BooleanSetting(this, "Shader glow", false).setVisible(this::hasSprites);
    public final NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.45F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> this.hasSprites() && this.shaderGlow.getValue());
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.8F, 0.0F, 4.0F, 0.05F)
        .setVisible(() -> this.hasSprites() && this.shaderGlow.getValue());
    public final ModeSetting bubbleAnimation = new ModeSetting(this, "Bubble animation", "Smooth", "Elastic", "Pulse", "Double").setVisible(this::hasBubbles);
    public final ModeSetting surface = new ModeSetting(this, "Surface", "Ripples", "Clean", "Hex").setVisible(this::hasBubbles);
    public final NumberSetting bubbleRadius = new NumberSetting(this, "Bubble radius", 7.0F, 2.0F, 24.0F, 0.5F).setVisible(this::hasBubbles);
    public final NumberSetting bubbleDuration = new NumberSetting(this, "Bubble duration", 1.8F, 0.5F, 5.0F, 0.1F).setVisible(this::hasBubbles);
    public final NumberSetting refraction = new NumberSetting(this, "Refraction", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::hasBubbles);
    public final NumberSetting frost = new NumberSetting(this, "Frost", 0.6F, 0.0F, 3.0F, 0.1F).setVisible(this::hasBubbles);
    public final NumberSetting wallShift = new NumberSetting(this, "Wall shift", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::hasBubbles);
    public final NumberSetting shiftWidth = new NumberSetting(this, "Shift width", 1.6F, 0.3F, 5.0F, 0.1F)
        .setVisible(() -> this.hasBubbles() && this.wallShift.getValue() > 0.0F);
    public final NumberSetting chromatic = new NumberSetting(this, "Chromatic", 0.6F, 0.0F, 2.0F, 0.05F).setVisible(this::hasBubbles);
    public final NumberSetting rimGlow = new NumberSetting(this, "Rim glow", 0.7F, 0.0F, 2.0F, 0.05F).setVisible(this::hasBubbles);
    public final ModeSetting tint = new ModeSetting(this, "Tint", "Normal", "Colored").setVisible(this::hasBubbles);
    public final NumberSetting tintAmount = new NumberSetting(this, "Tint amount", 0.35F, 0.05F, 1.0F, 0.05F).setVisible(() -> this.tint.is("Colored"));
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom")
        .setVisible(() -> this.hasScan() || this.hasSprites() || this.hasBubbles() && this.tint.is("Colored"));
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.colorMode.is("Custom"));
    public final NumberSetting scanDuration = new NumberSetting(this, "Scan duration", 2.5F, 0.5F, 8.0F, 0.1F).setVisible(this::hasScan);
    public final NumberSetting scanWidth = new NumberSetting(this, "Scan width", 10.0F, 1.0F, 32.0F, 1.0F).setVisible(this::hasScan);
    public final NumberSetting scanRadius = new NumberSetting(this, "Scan radius", 80.0F, 10.0F, 256.0F, 2.0F).setVisible(this::hasScan);
    private final List<HitEffect.Data_iq> list22 = new ArrayList<>();
    private final List<HitEffect.Data_ir> list23 = new ArrayList<>();
    private final BufferAllocator bufferAllocator24 = new BufferAllocator(8192);
    private int intValue112;

    public static HitEffect get() {
        return Modules.get(HitEffect.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list22.clear();
        this.list23.clear();
        ScanWorldEffect.getInstance().stopScan();
    }

    public int getColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            if (this.hasBubbles()) {
                this.renderBubbles(renderEvent);
            }

            if (this.hasSprites()) {
                this.renderSprites(renderEvent);
            }

            if (this.hasScan()) {
                this.renderScan(renderEvent);
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (attackEvent.getTarget() != null && mc.world != null) {
            if (this.hasBubbles()) {
                if (this.list22.size() >= 8) {
                    this.list22.remove(0);
                }

                this.list22.add(new HitEffect.Data_iq(attackEvent.getTarget().getBoundingBox().getCenter(), System.currentTimeMillis()));
            }

            if (this.hasSprites()) {
                this.list23.add(new HitEffect.Data_ir(this.hitPosition(attackEvent.getTarget()), this.spriteTexture(), System.currentTimeMillis()));
            }

            if (this.hasScan()) {
                ScanWorldEffect.getInstance().startScan(attackEvent.getTarget().getEntityPos());
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list22.clear();
        this.list23.clear();
        GlowScene.getInstance().invalidate();
        ScanWorldEffect.getInstance().stopScan();
    }

    private boolean hasSprites() {
        return this.mode.is("Sprite") || this.mode.is("X Marker");
    }

    private boolean hasBubbles() {
        return this.mode.is("Bubble") || this.mode.is("Both");
    }

    private Vec3d hitPosition(Entity target) {
        if (mc.crosshairTarget instanceof EntityHitResult entityHit && entityHit.getEntity() == target) {
            return entityHit.getPos();
        }

        return target.getBoundingBox().getCenter();
    }

    private static float easeOutElastic(float var0) {
        if (var0 <= 0.0F) {
            return 0.0F;
        } else {
            return var0 >= 1.0F ? 1.0F : (float)(Math.pow(2.0, -10.0 * (double)var0) * Math.sin(((double)var0 * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) + 1.0);
        }
    }

    private void renderBubbles(RenderEvent renderEvent) {
        long now = System.currentTimeMillis();
        long j = (long)(this.bubbleDuration.getValue() * 1000.0F);
        this.list22.removeIf(data -> now - data.startMs() > j);
        if (!this.list22.isEmpty()) {
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            float bubbleRadius = this.bubbleRadius.getValue();
            ArrayList list = new ArrayList(this.list22.size() * 2);

            for (HitEffect.Data_iq data : this.list22) {
                float ageSeconds = (float)(now - data.startMs()) / 1000.0F;
                float f2 = (float)(now - data.startMs()) / (float)j;
                list.add(this.createBubble(data.center(), cameraPos, bubbleRadius, f2, ageSeconds));
                if (this.bubbleAnimation.is("Double") && f2 > 0.25F) {
                    float f3 = (f2 - 0.25F) / 0.75F;
                    list.add(this.createBubble(data.center(), cameraPos, bubbleRadius * 0.7F, f3, ageSeconds));
                }
            }

            boolean flag = this.tint.is("Colored");
            JumpWavesRenderer.Data_ns data = new JumpWavesRenderer.Data_ns(
                this.surface.getIndex(),
                this.refraction.getValue(),
                this.frost.getValue() * 10.0F,
                flag ? this.getColor() : 15267071,
                flag ? this.tintAmount.getValue() : 0.12F,
                this.wallShift.getValue(),
                this.chromatic.getValue(),
                this.rimGlow.getValue()
            );
            JumpWavesRenderer.renderBubbles(
                list, data, renderEvent.getMatrixStack().peek().getPositionMatrix(), renderEvent.getProjectionMatrix()
            );
        }
    }

    private boolean hasScan() {
        return this.mode.is("Scan") || this.mode.is("Both");
    }

    private JumpWavesRenderer.Bubble createBubble(Vec3d vec, Vec3d cameraPos, float maxRadius, float var4, float ageSeconds) {
        float f = 1.0F - var4;
        String bubbleAnimation = this.bubbleAnimation.getValue();

        float f1 = switch (bubbleAnimation) {
            case "Elastic" -> easeOutElastic(var4);
            case "Pulse" -> (float)Math.pow((double)MathHelper.sin((double)((float) Math.PI * var4)), 0.7);
            default -> 1.0F - f * f * f;
        };
        float f2 = Math.min(1.0F, var4 * 10.0F);
        float f3 = 1.0F - smoothStep(0.55F, 1.0F, var4);
        return JumpWavesRenderer.bubble(vec, cameraPos, maxRadius, maxRadius * f1, f2 * f3, ageSeconds, this.shiftWidth.getValue());
    }

    private void renderScan(RenderEvent renderEvent) {
        int color = this.getColor();
        int j = color >> 16 & 0xFF;
        int k = color >> 8 & 0xFF;
        int l = color & 0xFF;
        ScanWorldEffect scanWorldEffect = ScanWorldEffect.getInstance();
        scanWorldEffect.setDuration(this.scanDuration.getValue());
        scanWorldEffect.setWidth(this.scanWidth.getValue());
        scanWorldEffect.setMaxRadius(this.scanRadius.getValue());
        scanWorldEffect.setOuterColor(new Color(j, k, l, 90));
        scanWorldEffect.setMidColor(new Color(j, k, l, 90));
        scanWorldEffect.setInnerColor(new Color(j, k, l, 180));
        scanWorldEffect.setScanlineColor(new Color(j, k, l, 90));
        scanWorldEffect.render(renderEvent.getMatrixStack().peek().getPositionMatrix(), renderEvent.getProjectionMatrix());
    }

    private static float smoothStep(float var0, float var1, float var2) {
        float clamped = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private void renderSprites(RenderEvent renderEvent) {
        long now = System.currentTimeMillis();
        boolean flag = this.mode.is("X Marker");
        float spriteTime = (float)this.spriteTime.getValue().longValue();
        this.list23.removeIf(data -> (float)(now - data.born()) >= spriteTime);
        if (!this.list23.isEmpty()) {
            int color = this.getColor();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator24);
            GlowScene glowScene = null;
            if (this.shaderGlow.getValue()) {
                glowScene = GlowScene.getInstance();
                glowScene.captureBefore();
            }

            for (HitEffect.Data_ir data : this.list23) {
                float f1 = (float)(now - data.born()) / spriteTime;
                float clamped;
                float f3;
                float angleDegrees;
                if (flag) {
                    if (f1 < 0.15F) {
                        clamped = f1 / 0.15F;
                    } else if (f1 < 0.55F) {
                        clamped = 1.0F;
                    } else {
                        clamped = 1.0F - (f1 - 0.55F) / 0.45F;
                    }

                    f3 = 0.65F + Math.min(f1 / 0.2F, 1.0F) * 0.35F;
                    angleDegrees = f1 * 30.0F;
                } else {
                    clamped = f1 < 0.15F ? f1 / 0.15F : (1.0F - f1) / 0.3F;
                    f3 = f1 < 0.2F ? 0.4F + f1 * 4.0F : 1.0F;
                    angleDegrees = f1 * 90.0F * this.spinSpeed.getValue();
                }

                clamped = MathHelper.clamp(clamped, 0.0F, 1.0F);
                if (!(clamped <= 0.02F)) {
                    int color2 = color & 16777215 | (int)(clamped * 255.0F) << 24;
                    BillboardPipeline.draw(
                        consumers,
                        positionMatrix,
                        data.texture(),
                        mc.gameRenderer.getCamera(),
                        cameraPos,
                        data.position(),
                        this.spriteSize.getValue() * f3,
                        angleDegrees,
                        color2
                    );
                }
            }

            consumers.draw();
            if (glowScene != null) {
                glowScene.finishSolid(color, this.glowRadius.getValue(), this.glowStrength.getValue(), 1.2F, 1.0F);
            }
        }
    }

    private Identifier spriteTexture() {
        if (this.mode.is("X Marker")) {
            return HIT_MARKER_X;
        } else {
            String spriteType = this.spriteType.getValue();

            return switch (spriteType) {
                case "Bubble" -> BUBBLE;
                case "Orb" -> BUBBLE_2;
                case "Donut" -> BUBBL2E;
                case "Type 1" -> TYPE1;
                case "Type 2" -> TYPE2;
                case "Type 3" -> TYPE3;
                default -> (this.intValue112++ & 1) == 0 ? BUBBLE1 : BUBBLE2;
            };
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_iq(Vec3d center, long startMs) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ir(Vec3d position, Identifier texture, long born) {
    }
}
