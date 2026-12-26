package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.joml.Matrix3x2fStack;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.Direction;
import zelesta.topka.other.utils.player.TeamUtil;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Arrows",
    desc = "Directional player arrows",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Arrows extends Module {
    private static final Identifier ARROW = Identifier.of("client", "textures/arrow.png");
    private static final Identifier GLOW = Identifier.of("client", "textures/particles/glow.png");
    private static final int INT_VALUE_101 = 64;
    private static final float FLOAT_VALUE_46 = 96.0F;
    public final NumberSetting arrowsDistance = new NumberSetting(this, "Distance", 25.0F, 1.0F, 60.0F, 1.0F);
    public final NumberSetting arrowSize = new NumberSetting(this, "Size", 16.0F, 8.0F, 32.0F, 1.0F);
    public final ModeSetting colorMode = new ModeSetting(this, "Color mode", "Theme", "Rainbow", "Custom");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting arrowColor = new ColorSetting(this, "Color", -4057030).setVisible(() -> this.colorMode.is("Custom"));
    public final ColorSetting friendColor = new ColorSetting(this, "Friend color", -11141291);
    public final ModeSetting teammates = new ModeSetting(this, "Teammates", "Normal", "Team color", "Hide");
    public final ColorSetting teammateColor = new ColorSetting(this, "Teammate color", -13395457).setVisible(() -> this.teammates.is("Team color"));
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    public final BooleanSetting shadow = new BooleanSetting(this, "Shadow", true);
    public final BooleanSetting distanceFade = new BooleanSetting(this, "Distance fade", true);
    public final BooleanSetting showOnF5 = new BooleanSetting(this, "Show on F5", false);
    private final List<Arrows.Inner_gl> list9 = new ArrayList<>();
    private float floatValue12 = -1.0F;
    private long lastTime25 = 0L;

    public static Arrows get() {
        return Modules.get(Arrows.class);
    }

    private boolean isMoving() {
        return mc.player.input.getMovementInput().y != 0.0F || mc.player.input.getMovementInput().x != 0.0F;
    }

    private static float approach(float var0, float var1, float var2, float var3) {
        return var0 + (var1 - var0) * Math.min(1.0F, var3 * var2);
    }

    private void updateArrows() {
        HashSet set = new HashSet();

        for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
            if (this.isValidTarget(player)) {
                set.add(player);
                Arrows.Inner_gl inner = this.arrowFor(player);
                if (inner == null) {
                    this.list9.add(new Arrows.Inner_gl(player, new DecelerateAnimation(220, 1.0, Direction.FORWARDS)));
                } else {
                    inner.fadeAnimation.setDirection(Direction.FORWARDS);
                }
            }
        }

        this.list9.removeIf(inner -> {
            if (set.contains(inner.player)) {
                return false;
            } else {
                inner.fadeAnimation.setDirection(Direction.BACKWARDS);
                return inner.fadeAnimation.isDone();
            }
        });
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.arrowColor.getValue();
            default -> GlassTheme.getVisualColor();
        };
    }

    private boolean isValidTarget(PlayerEntity target) {
        return target != mc.player && !target.isRemoved() && target.isAlive() && (!this.teammates.is("Hide") || !TeamUtil.isTeammate(mc.player, target));
    }

    private static int withAlpha(int from, float var1) {
        int clamped = MathHelper.clamp((int)(var1 * 255.0F), 0, 255);
        return clamped << 24 | from & 16777215;
    }

    private void drawArrowTexture(DrawContext drawContext, Identifier arrow, float var3, int var4) {
        if (var4 >>> 24 != 0) {
            Matrix3x2fStack matrices = drawContext.getMatrices();
            float f = var3 / 64.0F;
            byte b0 = 32;
            matrices.pushMatrix();
            matrices.scale(f, f);
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, arrow, -b0, -b0, 0.0F, 0.0F, 64, 64, 64, 64, var4);
            matrices.popMatrix();
        }
    }

    private void drawArrow(DrawContext drawContext, float var2, float var3, float angle, float var5, int from, float var7) {
        Matrix3x2fStack matrices = drawContext.getMatrices();
        matrices.pushMatrix();
        matrices.translate(var2, var3);
        matrices.rotate((angle + 90.0F) * (float) (Math.PI / 180.0));
        if (this.glow.getValue()) {
            this.drawArrowTexture(drawContext, GLOW, var5 * 2.4F, withAlpha(from, var7 * 0.55F));
        }

        if (this.shadow.getValue()) {
            this.drawArrowTexture(drawContext, ARROW, var5 * 1.18F, withAlpha(0, var7 * 0.45F));
        }

        this.drawArrowTexture(drawContext, ARROW, var5, withAlpha(from, var7));
        this.drawArrowTexture(drawContext, ARROW, var5 * 0.55F, withAlpha(ColorUtil.interpolateColor(from, -1, 0.55F), var7 * 0.35F));
        matrices.popMatrix();
    }

    private Arrows.Inner_gl arrowFor(PlayerEntity player) {
        for (Arrows.Inner_gl inner : this.list9) {
            if (inner.player == player) {
                return inner;
            }
        }

        return null;
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (mc.player != null && mc.world != null && (mc.options.getPerspective() == Perspective.FIRST_PERSON || this.showOnF5.getValue())) {
            DrawContext drawContext = displayEvent.getDrawContext();
            float partialTicks = displayEvent.getPartialTicks();
            long now = System.nanoTime();
            float f1 = this.lastTime25 == 0L ? 0.0F : Math.min((float)(now - this.lastTime25) / 1.0E9F, 0.1F);
            this.lastTime25 = now;
            float f2 = 45.0F + this.arrowsDistance.getValue();
            if (mc.currentScreen instanceof InventoryScreen) {
                f2 += 80.0F;
            }

            if (mc.player.isSneaking()) {
                f2 -= 20.0F;
            }

            if (this.isMoving()) {
                f2 += 10.0F;
            }

            this.floatValue12 = this.floatValue12 < 0.0F ? f2 : approach(this.floatValue12, f2, 12.0F, f1);
            this.updateArrows();
            float halfScaledWidth = (float)mc.getWindow().getScaledWidth() / 2.0F;
            float halfScaledHeight = (float)mc.getWindow().getScaledHeight() / 2.0F;
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            float yaw = mc.gameRenderer.getCamera().getYaw();
            float f6 = yaw * (float) (Math.PI / 180.0);
            float cos = MathHelper.cos((double)f6);
            float sin = MathHelper.sin((double)f6);
            int currentColor = this.currentColor();

            for (Arrows.Inner_gl inner : this.list9) {
                float output = inner.fadeAnimation.getOutput();
                if (!(output <= 0.001F)) {
                    PlayerEntity player = inner.player;
                    double deltaX = MathHelper.lerp((double)partialTicks, player.lastRenderX, player.getX()) - cameraPos.x;
                    double deltaY = MathHelper.lerp((double)partialTicks, player.lastRenderY, player.getY()) - cameraPos.y;
                    double deltaZ = MathHelper.lerp((double)partialTicks, player.lastRenderZ, player.getZ()) - cameraPos.z;
                    double d3 = -(deltaZ * (double)cos - deltaX * (double)sin);
                    double d4 = -(deltaX * (double)cos + deltaZ * (double)sin);
                    float angle = (float)Math.toDegrees(Math.atan2(d3, d4));
                    if (Float.isNaN(inner.angle)) {
                        inner.angle = angle;
                    } else {
                        float deltaAngle = MathHelper.wrapDegrees(angle - inner.angle);
                        inner.angle = inner.angle + deltaAngle * Math.min(1.0F, f1 * 18.0F);
                    }

                    float length = (float)Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
                    float inverseClamped = this.distanceFade.getValue() ? 1.0F - MathHelper.clamp(length / 96.0F, 0.0F, 1.0F) : 1.0F;
                    float f13 = output * (0.45F + 0.55F * inverseClamped);
                    float f14 = (0.7F + 0.3F * output) * (0.85F + 0.15F * inverseClamped);
                    float f15 = this.floatValue12 * (0.75F + 0.25F * output);
                    float f16 = inner.angle * (float) (Math.PI / 180.0);
                    float f17 = halfScaledWidth + f15 * MathHelper.cos((double)f16);
                    float f18 = halfScaledHeight + f15 * MathHelper.sin((double)f16);
                    boolean isFriend = Client.get().friendManager().isFriend(player.getName().getString());
                    int from = isFriend
                        ? this.friendColor.getValue()
                        : (this.teammates.is("Team color") && TeamUtil.isTeammate(mc.player, player) ? this.teammateColor.getValue() : currentColor);
                    this.drawArrow(drawContext, f17, f18, inner.angle, this.arrowSize.getValue() * f14, from, f13);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list9.clear();
        this.floatValue12 = -1.0F;
        this.lastTime25 = 0L;
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_gl {
        public final PlayerEntity player;
        public final Animation fadeAnimation;
        public float angle = Float.NaN;

        public Inner_gl(PlayerEntity player, Animation fadeAnimation) {
            this.player = player;
            this.fadeAnimation = fadeAnimation;
        }
    }
}
