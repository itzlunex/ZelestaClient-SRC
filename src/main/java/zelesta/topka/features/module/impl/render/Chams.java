package zelesta.topka.features.module.impl.render;

import com.google.common.collect.ObjectArrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.FboRenderer;
import zelesta.topka.other.utils.render.ShaderEspArmorRenderer;
import zelesta.topka.other.utils.render.ShaderEspOutlinePipeline;

@ModuleInfo(
    name = "Chams",
    category = Category.RENDER,
    desc = "Glowing shader chams"
)
@Environment(EnvType.CLIENT)
public class Chams extends Module {
    private static Chams instance;
    public BooleanSetting localPlayer = new BooleanSetting(this, "Local player", true);
    public BooleanSetting players = new BooleanSetting(this, "Players", true);
    public BooleanSetting ignoreNaked = new BooleanSetting(this, "Ignore unarmored players", false).setVisible(() -> this.players.getValue());
    public BooleanSetting hostiles = new BooleanSetting(this, "Hostiles", true);
    public BooleanSetting creatures = new BooleanSetting(this, "Creatures", true);
    public BooleanSetting droppedItems = new BooleanSetting(this, "Dropped items", false);
    public BooleanSetting ignoreFriends = new BooleanSetting(this, "Ignore friends", false);
    public BooleanSetting throughWalls = new BooleanSetting(this, "Through walls", true);
    public NumberSetting range = new NumberSetting(this, "Range", 128.0F, 8.0F, 256.0F, 1.0F);
    public static final String SOLID = "Solid";
    public static final String[] PATTERN_STYLES = new String[]{"Honeycomb", "Glyph", "Flame", "Crystal", "Galaxy", "Hologram", "Energy", "Circuit", "Liquid"};
    public ModeSetting style = new ModeSetting(this, "Style", (String[])ObjectArrays.concat((String[])ObjectArrays.concat("Solid", PATTERN_STYLES), "Outline"));
    public ModeSetting typeColor = new ModeSetting(this, "Color Mode", "Theme", "Rainbow", "Custom").setVisible(() -> !this.isFlame());
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(() -> !this.isFlame() && this.typeColor.is("Rainbow"));
    public ColorSetting tintColor = new ColorSetting(this, "Color", -52395).setVisible(() -> !this.isFlame() && this.typeColor.is("Custom"));
    public NumberSetting fireSpeed = new NumberSetting(this, "Fire speed", 1.0F, 0.2F, 3.0F, 0.05F).setVisible(this::isFlame);
    public ColorSetting fireColor = new ColorSetting(this, "Fire color", -38374).setVisible(this::isFlame);
    public BooleanSetting onArmor = new BooleanSetting(this, "On armor", true).setVisible(() -> this.isPatternStyle());
    public NumberSetting saturation = new NumberSetting(this, "Saturation", 1.15F, 0.0F, 2.0F, 0.05F);
    public NumberSetting opacity = new NumberSetting(this, "Opacity", 1.0F, 0.05F, 1.0F, 0.01F);
    public BooleanSetting friendColor = new BooleanSetting(this, "Friend color", true);
    public ColorSetting friendTint = new ColorSetting(this, "Friend color", -11141291).setVisible(() -> this.friendColor.getValue());
    public BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    public NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.55F, 0.0F, 1.0F, 0.01F).setVisible(() -> this.glow.getValue());
    public NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.6F, 0.0F, 4.0F, 0.05F).setVisible(() -> this.glow.getValue());
    public NumberSetting glowFalloff = new NumberSetting(this, "Glow decay", 1.1F, 0.2F, 4.0F, 0.05F).setVisible(() -> this.glow.getValue());
    public BooleanSetting fill = new BooleanSetting(this, "Fill", true);
    public NumberSetting fillOpacity = new NumberSetting(this, "Fill density", 0.45F, 0.0F, 1.5F, 0.01F).setVisible(() -> this.fill.getValue());
    public NumberSetting innerGlow = new NumberSetting(this, "Inner glow", 0.6F, 0.0F, 2.0F, 0.05F).setVisible(() -> this.fill.getValue());
    public BooleanSetting outline = new BooleanSetting(this, "Outline", true);
    public ModeSetting outlineMode = new ModeSetting(this, "Outline type", "Outside", "Inside", "Both").setVisible(this::isOutlineActive);
    public NumberSetting outlineWidth = new NumberSetting(this, "Outline width", 2.0F, 1.0F, 5.0F, 1.0F).setVisible(this::isOutlineActive);
    public NumberSetting outlineStrength = new NumberSetting(this, "Outline brightness", 1.8F, 0.0F, 3.0F, 0.05F).setVisible(this::isOutlineActive);
    public NumberSetting outlineWhite = new NumberSetting(this, "Outline whiteness", 0.45F, 0.0F, 1.0F, 0.01F).setVisible(this::isOutlineActive);
    public BooleanSetting pulse = new BooleanSetting(this, "Pulse", false);
    public NumberSetting pulseSpeed = new NumberSetting(this, "Pulse speed", 1.0F, 0.1F, 5.0F, 0.1F).setVisible(() -> this.pulse.getValue());
    public NumberSetting pulseAmount = new NumberSetting(this, "Pulse strength", 0.3F, 0.0F, 1.0F, 0.05F).setVisible(() -> this.pulse.getValue());
    public BooleanSetting shimmer = new BooleanSetting(this, "Shimmer", false);
    public NumberSetting shimmerWidth = new NumberSetting(this, "Shimmer Width", 0.04F, 0.01F, 0.15F, 0.01F).setVisible(() -> this.shimmer.getValue());
    public NumberSetting shimmerPeriod = new NumberSetting(this, "Shimmer Period", 5.0F, 1.0F, 15.0F, 0.5F).setVisible(() -> this.shimmer.getValue());
    public NumberSetting shimmerBrightness = new NumberSetting(this, "Shimmer brightness", 0.8F, 0.0F, 2.0F, 0.05F).setVisible(() -> this.shimmer.getValue());
    private static volatile Set<Entity> allTargets = Set.of();
    public Framebuffer customFboReference;

    public static int speedCode(boolean isFlame, float fireSpeed) {
        return isFlame ? Math.round(fireSpeed * 100.0F) : 100;
    }

    public static int styleId(String style) {
        return switch (style) {
            case "Honeycomb" -> 1;
            case "Flame" -> 3;
            case "Crystal" -> 5;
            case "Galaxy" -> 6;
            case "Hologram" -> 7;
            case "Solid" -> 10;
            case "Energy" -> 13;
            case "Circuit" -> 14;
            case "Glyph" -> 2;
            case "Liquid" -> 17;
            default -> 0;
        };
    }

    public Chams() {
        instance = this;
    }

    public static Chams getInstance() {
        return instance;
    }

    public boolean isPatternStyle() {
        return !this.style.is("Solid") && this.currentStyleId() != 0;
    }

    public boolean usesRainbowPattern() {
        return !this.isFlame() && this.typeColor.is("Rainbow");
    }

    public static Set<Entity> getAllTargets() {
        return allTargets;
    }

    public boolean isOutlineActive() {
        return this.outline.getValue() || this.style.is("Outline");
    }

    public static boolean drawsOutlines() {
        return instance != null && instance.isEnabled() && !allTargets.isEmpty();
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.world != null && mc.player != null) {
            Set allTargets2 = Collections.newSetFromMap(new IdentityHashMap());

            for (Entity entity : mc.world.getEntities()) {
                if (this.isValidTarget(entity)) {
                    allTargets2.add(entity);
                }
            }

            allTargets = allTargets2;
        } else {
            allTargets = Set.of();
        }
    }

    public boolean isFlame() {
        return this.style.is("Flame");
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        allTargets = Set.of();
        if (this.isEnabled()) {
            FboRenderer.getInstance().invalidate();
        }
    }

    public int getColor() {
        if (this.isFlame()) {
            return this.fireColor.getValue();
        } else {
            String typeColor = this.typeColor.getValue();

            return switch (typeColor) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Custom" -> this.tintColor.getValue();
                default -> ColorUtil.getClientColor1(1);
            };
        }
    }

    public void onRender3D() {
        if (mc.world != null && mc.player != null && !allTargets.isEmpty()) {
            Framebuffer framebuffer = mc.getFramebuffer();
            if (framebuffer != null) {
                Framebuffer customFboReference = this.customFboReference;
                if (customFboReference != null && customFboReference.getColorAttachmentView() != null) {
                    FboRenderer fboRenderer = FboRenderer.getInstance();
                    this.fillParams(fboRenderer.params);
                    fboRenderer.params.softenMask = true;
                    fboRenderer.renderFromFbo(customFboReference, framebuffer.textureWidth, framebuffer.textureHeight);
                }
            }
        }
    }

    public int patternCode(boolean usesRainbowPattern) {
        return this.currentStyleId() | (usesRainbowPattern && !this.isFlame() ? 32 : 0) | speedCode(this.isFlame(), this.fireSpeed.getValue()) << 16;
    }

    @Override
    public void onDisable() {
        allTargets = Set.of();
    }

    @Override
    public void onEnable() {
        FboRenderer.getInstance().invalidate();
    }

    public static boolean isEspTarget(Entity entity) {
        return allTargets.contains(entity);
    }

    private static boolean hasArmor(PlayerEntity player) {
        return !player.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
            || !player.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
            || !player.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
            || !player.getEquippedStack(EquipmentSlot.FEET).isEmpty();
    }

    private int currentStyleId() {
        return styleId(this.style.getValue());
    }

    private boolean isVisible(LivingEntity living) {
        Vec3d eyePos = mc.player.getEyePos();
        Box box = living.getBoundingBox();
        Vec3d center = box.getCenter();
        Vec3d[] vecs = new Vec3d[]{
            center, living.getEyePos(), new Vec3d(center.x, box.minY + (box.maxY - box.minY) * 0.15, center.z)
        };

        for (Vec3d vec : vecs) {
            BlockHitResult hit = mc.world.raycast(new RaycastContext(eyePos, vec, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
            if (hit.getType() == Type.MISS) {
                return false;
            }
        }

        return true;
    }

    private void fillParams(ShaderEspOutlinePipeline.Params params) {
        params.color = this.getColor();
        params.friendEnabled = this.friendColor.getValue();
        params.friendColor = this.friendTint.getValue();
        params.opacity = this.opacity.getValue();
        params.saturation = this.saturation.getValue();
        params.glowEnabled = this.glow.getValue();
        params.glowRadius = this.glowRadius.getValue();
        params.glowStrength = this.glowStrength.getValue();
        params.glowFalloff = this.glowFalloff.getValue();
        params.fillEnabled = this.fill.getValue();
        params.fillOpacity = this.fillOpacity.getValue();
        params.innerGlow = this.innerGlow.getValue();
        params.outlineEnabled = this.outline.getValue();
        params.outlineMode = this.outlineMode.getIndex();
        params.outlineWidth = this.outlineWidth.getValue().intValue();
        params.outlineStrength = this.outlineStrength.getValue();
        params.outlineWhite = this.outlineWhite.getValue();
        params.pulseEnabled = this.pulse.getValue();
        params.pulseSpeed = this.pulseSpeed.getValue();
        params.pulseAmount = this.pulseAmount.getValue();
        if (this.style.is("Outline")) {
            params.fillEnabled = false;
            params.outlineEnabled = true;
        }

        if (this.isPatternStyle()) {
            params.patternView = ShaderEspArmorRenderer.view();
            params.fillEnabled = true;
        }

        params.shimmerEnabled = this.shimmer.getValue();
        params.shimmerWidth = this.shimmerWidth.getValue();
        params.shimmerPeriodSec = this.shimmerPeriod.getValue();
        params.shimmerBrightness = this.shimmerBrightness.getValue();
    }

    private boolean isValidTarget(Entity entity) {
        if (entity == mc.player) {
            return this.localPlayer.getValue() && !mc.options.getPerspective().isFirstPerson();
        } else if (entity.squaredDistanceTo(mc.player) > (double)(this.range.getValue() * this.range.getValue())) {
            return false;
        } else if (entity instanceof ItemEntity) {
            return this.droppedItems.getValue();
        } else {
            if (entity instanceof LivingEntity living && living.isAlive() && !living.isInvisible()) {
                if (living instanceof PlayerEntity player) {
                    if (player.getCustomName() != null && player.getCustomName().getString().startsWith("Ghost_")) {
                        return false;
                    }

                    if (!this.players.getValue()) {
                        return false;
                    }

                    if (this.ignoreNaked.getValue() && !hasArmor(player)) {
                        return false;
                    }

                    if (this.ignoreFriends.getValue() && Client.get().friendManager().isFriend(player.getName().getString())) {
                        return false;
                    }
                } else if (living instanceof Monster) {
                    if (!this.hostiles.getValue()) {
                        return false;
                    }
                } else if (!this.creatures.getValue()) {
                    return false;
                }

                return this.throughWalls.getValue() || !this.isVisible(living);
            }

            return false;
        }
    }
}
