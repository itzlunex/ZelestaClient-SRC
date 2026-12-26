package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.item.ItemStack;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.GlassHandsRenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlassScene;
import zelesta.topka.other.utils.render.HandEffectsPipeline;

@ModuleInfo(
    name = "Item Chams",
    desc = "Shader hand chams",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ItemChams extends Module {
    public static final String GLASS = "Glass";
    public final ModeSetting style = new ModeSetting(this, "Style", "Solid", "Honeycomb", "Flame", "Crystal", "Galaxy", "Energy", "Glass");
    public final NumberSetting fireSpeed = new NumberSetting(this, "Fire speed", 1.0F, 0.2F, 3.0F, 0.05F).setVisible(this::isFlame);
    public final ColorSetting fireColor = new ColorSetting(this, "Fire color", -38374).setVisible(this::isFlame);
    public final ModeSetting colorMode = new ModeSetting(this, "Color Mode", "Theme", "Item", "Rainbow", "Custom").setVisible(() -> !this.isFlame());
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .setVisible(() -> !this.isFlame() && this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Color", -10048769).setVisible(() -> !this.isFlame() && this.colorMode.is("Custom"));
    public final NumberSetting fillAlpha = new NumberSetting(this, "Fill alpha", 0.85F, 0.05F, 1.0F, 0.05F).setVisible(() -> !this.isGlassStyle());
    public final NumberSetting glassBlur = new NumberSetting(this, "Blur strength", 2.5F, 0.0F, 5.0F, 0.1F).setVisible(this::isGlassStyle);
    public final NumberSetting glassQuality = new NumberSetting(this, "Quality", 3.0F, 1.0F, 5.0F, 1.0F)
        .setVisible(() -> this.isGlassStyle() && this.glassBlur.getValue() > 0.0F);
    public final NumberSetting glassTint = new NumberSetting(this, "Tint strength", 0.2F, 0.0F, 1.0F, 0.01F).setVisible(this::isGlassStyle);
    public final NumberSetting glassDistortion = new NumberSetting(this, "Distortion", 0.0F, 0.0F, 2.0F, 0.05F).setVisible(this::isGlassStyle);
    public final NumberSetting glassFire = new NumberSetting(this, "Fire", 0.0F, 0.0F, 2.0F, 0.02F).setVisible(this::isGlassStyle);
    public final BooleanSetting glowOutline = new BooleanSetting(this, "Glow outline", true);
    public final NumberSetting outlineWidth = new NumberSetting(this, "Glow width", 2.0F, 1.0F, 8.0F, 0.5F)
        .setVisible(() -> this.glowOutline.getValue() && !this.isGlassStyle());
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.15F, 0.2F, 3.0F, 0.05F).setVisible(this.glowOutline::getValue);
    public final BooleanSetting glassShimmer = new BooleanSetting(this, "Shimmer", true).setVisible(() -> this.isGlassStyle() && this.glowOutline.getValue());
    public final BooleanSetting hideHandTexture = new BooleanSetting(this, "Hide Hand Texture", false).setVisible(() -> !this.isGlassStyle());
    public final BooleanSetting thirdPerson = new BooleanSetting(this, "Third person", true).setVisible(() -> !this.isGlassStyle());

    public static ItemChams get() {
        return Modules.get(ItemChams.class);
    }

    public boolean isGlassStyle() {
        return this.style.is("Glass");
    }

    public boolean isGlassActive() {
        return this.isEnabled() && this.isGlassStyle();
    }

    @Subscribe
    public void onGlassHandsRender(GlassHandsRenderEvent var1) {
        if (this.isGlassStyle()) {
            GlassScene glassscene = GlassScene.getInstance();
            glassscene.setEnabled(true);
            this.applyGlassSettings(glassscene);
            if (var1.getPhase() == GlassHandsRenderEvent.Phase.PRE) {
                glassscene.captureSceneBeforeHands();
            } else if (var1.getPhase() == GlassHandsRenderEvent.Phase.POST) {
                glassscene.captureSceneAfterHands();
                glassscene.renderGlassEffect();
            }
        }
    }

    public int resolveColor() {
        if (this.isFlame()) {
            return this.fireColor.getValue();
        } else {
            String s = this.colorMode.getValue();

            return switch (s) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Item" -> this.priv_aiq();
                case "Custom" -> this.customColor.getValue();
                default -> GlassTheme.getVisualColor();
            };
        }
    }

    public void drawPostEffect() {
        HandEffectsPipeline.draw(
            this.resolveColor(), this.fillAlpha.getValue(), this.glowOutline.getValue(), this.outlineWidth.getValue(), this.glowStrength.getValue()
        );
    }

    public void applyGlassSettings(GlassScene var1) {
        int i = this.resolveColor();
        float f = this.glassBlur.getValue();
        var1.setBlurEnabled(f > 0.0F);
        var1.setBlurRadius(Math.max(1.0F, f));
        var1.setBlurIterations(this.glassQuality.getValue().intValue());
        var1.setSaturation(0.0F);
        var1.setEdgeSoftness(0.0F);
        var1.setTintColor(i);
        var1.setTintIntensity(this.glassTint.getValue());
        float f1 = this.glassDistortion.getValue();
        var1.setReflect(f1 > 0.0F);
        var1.setIceIntensity(f1);
        var1.setFrostScale(f1 > 0.0F ? 25.0F : 0.0F);
        var1.setCrackIntensity(f1 > 0.0F ? 0.5F : 0.0F);
        var1.setSmokeAmount(0.0F);
        float f2 = this.glassFire.getValue();
        var1.setFireEnabled(f2 > 0.0F);
        if (f2 > 0.0F) {
            var1.setFireStrength(f2);
            var1.setFireRadius(15.0F);
            var1.setFireSpeed(1.1F);
            var1.setFireHeight(28.0F);
            var1.setFireTrailStrength(1.16F);
            var1.setFireFillMode(false);
            var1.setFireColor(i & 16777215);
            var1.setFireColorMix(this.colorMode.is("Item") ? 0.0F : 1.0F);
        }

        var1.setOutlineEnabled(this.glowOutline.getValue());
        if (this.glowOutline.getValue()) {
            var1.setOutlineGlowStrength(this.glowStrength.getValue() * 3.5F);
            var1.setOutlineUseItemColor(false);
            var1.setOutlineColor(0xFF000000 | i & 16777215);
            var1.setShimmerEnabled(this.glassShimmer.getValue());
            var1.setShimmerWidth(0.04F);
            var1.setShimmerPeriodSec(5.0F);
        }
    }

    public boolean isThirdPersonTarget(Object var1) {
        if (this.usesPatternPipeline()
            && this.thirdPerson.getValue()
            && mc.player != null
            && !mc.options.getPerspective().isFirstPerson()
            && var1 instanceof PlayerEntityRenderState playerentityrenderstate
            && playerentityrenderstate.id == mc.player.getId()) {
            return true;
        }

        return false;
    }

    public boolean usesPatternPipeline() {
        return this.isEnabled() && !this.isGlassStyle();
    }

    public boolean shouldHideHandsTexture() {
        return this.usesPatternPipeline() && this.hideHandTexture.getValue();
    }

    public boolean isFlame() {
        return this.style.is("Flame");
    }

    private int priv_aiq() {
        if (mc.player == null) {
            return GlassTheme.getVisualColor();
        } else {
            ItemStack itemstack = mc.player.getMainHandStack();
            if (itemstack.isEmpty()) {
                return GlassTheme.getVisualColor();
            } else {
                int i = itemstack.getItem().getName().getString().hashCode();
                int j = (i & 0xFF0000) >> 16;
                int k = (i & 0xFF00) >> 8;
                int l = i & 0xFF;
                return 0xFF000000 | Math.max(80, j) << 16 | Math.max(80, k) << 8 | Math.max(80, l);
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        GlassScene.getInstance().invalidate();
    }

    public int patternCode() {
        int i = Chams.styleId(this.style.getValue());
        int j = !this.isFlame() && this.colorMode.is("Rainbow") ? 32 : 0;
        return i | j | Chams.speedCode(this.isFlame(), this.fireSpeed.getValue()) << 16;
    }

    public int patternColor(boolean var1) {
        int i = var1 ? 255 : Math.round(this.fillAlpha.getValue() * 255.0F);
        return i << 24 | this.resolveColor() & 16777215;
    }

    @Override
    public void onDisable() {
        GlassScene.getInstance().setEnabled(false);
    }

    @Override
    public void onEnable() {
        GlassScene glassscene = GlassScene.getInstance();
        glassscene.invalidate();
        glassscene.setEnabled(this.isGlassStyle());
    }
}
