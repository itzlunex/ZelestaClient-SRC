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
    public void onGlassHandsRender(GlassHandsRenderEvent glassHandsRenderEvent) {
        if (this.isGlassStyle()) {
            GlassScene glassScene = GlassScene.getInstance();
            glassScene.setEnabled(true);
            this.applyGlassSettings(glassScene);
            if (glassHandsRenderEvent.getPhase() == GlassHandsRenderEvent.Phase.PRE) {
                glassScene.captureSceneBeforeHands();
            } else if (glassHandsRenderEvent.getPhase() == GlassHandsRenderEvent.Phase.POST) {
                glassScene.captureSceneAfterHands();
                glassScene.renderGlassEffect();
            }
        }
    }

    public int resolveColor() {
        if (this.isFlame()) {
            return this.fireColor.getValue();
        } else {
            String colorMode = this.colorMode.getValue();

            return switch (colorMode) {
                case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
                case "Item" -> this.itemColor();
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

    public void applyGlassSettings(GlassScene glassScene) {
        int color = this.resolveColor();
        float glassBlur = this.glassBlur.getValue();
        glassScene.setBlurEnabled(glassBlur > 0.0F);
        glassScene.setBlurRadius(Math.max(1.0F, glassBlur));
        glassScene.setBlurIterations(this.glassQuality.getValue().intValue());
        glassScene.setSaturation(0.0F);
        glassScene.setEdgeSoftness(0.0F);
        glassScene.setTintColor(color);
        glassScene.setTintIntensity(this.glassTint.getValue());
        float glassDistortion = this.glassDistortion.getValue();
        glassScene.setReflect(glassDistortion > 0.0F);
        glassScene.setIceIntensity(glassDistortion);
        glassScene.setFrostScale(glassDistortion > 0.0F ? 25.0F : 0.0F);
        glassScene.setCrackIntensity(glassDistortion > 0.0F ? 0.5F : 0.0F);
        glassScene.setSmokeAmount(0.0F);
        float glassFire = this.glassFire.getValue();
        glassScene.setFireEnabled(glassFire > 0.0F);
        if (glassFire > 0.0F) {
            glassScene.setFireStrength(glassFire);
            glassScene.setFireRadius(15.0F);
            glassScene.setFireSpeed(1.1F);
            glassScene.setFireHeight(28.0F);
            glassScene.setFireTrailStrength(1.16F);
            glassScene.setFireFillMode(false);
            glassScene.setFireColor(color & 16777215);
            glassScene.setFireColorMix(this.colorMode.is("Item") ? 0.0F : 1.0F);
        }

        glassScene.setOutlineEnabled(this.glowOutline.getValue());
        if (this.glowOutline.getValue()) {
            glassScene.setOutlineGlowStrength(this.glowStrength.getValue() * 3.5F);
            glassScene.setOutlineUseItemColor(false);
            glassScene.setOutlineColor(0xFF000000 | color & 16777215);
            glassScene.setShimmerEnabled(this.glassShimmer.getValue());
            glassScene.setShimmerWidth(0.04F);
            glassScene.setShimmerPeriodSec(5.0F);
        }
    }

    public boolean isThirdPersonTarget(Object object) {
        if (this.usesPatternPipeline()
            && this.thirdPerson.getValue()
            && mc.player != null
            && !mc.options.getPerspective().isFirstPerson()
            && object instanceof PlayerEntityRenderState playerEntityRenderState
            && playerEntityRenderState.id == mc.player.getId()) {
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

    private int itemColor() {
        if (mc.player == null) {
            return GlassTheme.getVisualColor();
        } else {
            ItemStack mainHandStack = mc.player.getMainHandStack();
            if (mainHandStack.isEmpty()) {
                return GlassTheme.getVisualColor();
            } else {
                int i = mainHandStack.getItem().getName().getString().hashCode();
                int j = (i & 0xFF0000) >> 16;
                int k = (i & 0xFF00) >> 8;
                int l = i & 0xFF;
                return 0xFF000000 | Math.max(80, j) << 16 | Math.max(80, k) << 8 | Math.max(80, l);
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        GlassScene.getInstance().invalidate();
    }

    public int patternCode() {
        int i = Chams.styleId(this.style.getValue());
        int j = !this.isFlame() && this.colorMode.is("Rainbow") ? 32 : 0;
        return i | j | Chams.speedCode(this.isFlame(), this.fireSpeed.getValue()) << 16;
    }

    public int patternColor(boolean isRenderingMask) {
        int i = isRenderingMask ? 255 : Math.round(this.fillAlpha.getValue() * 255.0F);
        return i << 24 | this.resolveColor() & 16777215;
    }

    @Override
    public void onDisable() {
        GlassScene.getInstance().setEnabled(false);
    }

    @Override
    public void onEnable() {
        GlassScene glassScene = GlassScene.getInstance();
        glassScene.invalidate();
        glassScene.setEnabled(this.isGlassStyle());
    }
}
