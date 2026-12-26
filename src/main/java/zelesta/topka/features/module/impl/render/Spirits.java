package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.targetesp.SpiritsRenderer;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlowScene;

@ModuleInfo(
    name = "Spirits",
    desc = "Orbiting spirit FX",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Spirits extends Module {
    private static final int INT_VALUE = 35;
    public final NumberSetting count = new NumberSetting(this, "Count", 8.0F, 3.0F, 16.0F, 1.0F);
    public final ModeSetting palette = new ModeSetting(this, "Palette", "Theme", "Rainbow", "Flame", "Phantom", "Abyss", "Custom");
    public final ColorSetting color1 = new ColorSetting(this, "Color 1", -6862849).setVisible(() -> this.palette.is("Custom"));
    public final ColorSetting color2 = new ColorSetting(this, "Color 2", -13260801).setVisible(() -> this.palette.is("Custom"));
    public final ColorSetting hitColor = new ColorSetting(this, "Hit color", -50373);
    public final NumberSetting size = new NumberSetting(this, "Size", 1.0F, 0.4F, 2.0F, 0.05F);
    public final NumberSetting speed = new NumberSetting(this, "Speed", 1.0F, 0.3F, 3.0F, 0.05F);
    public final NumberSetting radius = new NumberSetting(this, "Radius", 1.15F, 0.6F, 2.5F, 0.05F);
    public final NumberSetting trailLength = new NumberSetting(this, "Trail length", 0.55F, 0.0F, 1.5F, 0.05F);
    public final NumberSetting trailWidth = new NumberSetting(this, "Trail width", 1.0F, 0.2F, 2.0F, 0.05F)
        .setVisible(() -> this.trailLength.getValue() > 0.0F);
    public final NumberSetting brightness = new NumberSetting(this, "Brightness", 1.0F, 0.2F, 2.0F, 0.05F);
    public final NumberSetting sparkDensity = new NumberSetting(this, "Sparks density", 1.0F, 0.1F, 3.0F, 0.1F);
    public final BooleanSetting shaderGlow = new BooleanSetting(this, "Shader glow", false);
    public final NumberSetting glowRadius = new NumberSetting(this, "Glow radius", 0.5F, 0.05F, 1.0F, 0.05F).setVisible(() -> this.shaderGlow.getValue());
    public final NumberSetting glowStrength = new NumberSetting(this, "Glow strength", 1.8F, 0.0F, 4.0F, 0.05F).setVisible(() -> this.shaderGlow.getValue());
    private final SpiritsRenderer spiritsRenderer = new SpiritsRenderer();
    private final Immediate immediate = VertexConsumerProvider.immediate(new BufferAllocator(262144));

    @Subscribe
    public void onTick(TickEvent var1) {
        this.spiritsRenderer.onTick();
    }

    private void priv_sjo() {
        SpiritsRenderer.Config spiritsrenderer$config = this.spiritsRenderer.config;
        boolean flag = this.palette.is("Theme");
        spiritsrenderer$config.count = Math.round(this.count.getValue());
        spiritsrenderer$config.palette = this.palette.getValue();
        spiritsrenderer$config.color1 = flag ? ColorUtil.getClientColor1(1) : this.color1.getValue();
        spiritsrenderer$config.color2 = flag ? ColorUtil.fade(180) : this.color2.getValue();
        spiritsrenderer$config.size = this.size.getValue();
        spiritsrenderer$config.speed = this.speed.getValue();
        spiritsrenderer$config.radius = this.radius.getValue();
        spiritsrenderer$config.trailLength = this.trailLength.getValue();
        spiritsrenderer$config.trailWidth = this.trailWidth.getValue();
        spiritsrenderer$config.brightness = this.brightness.getValue();
        spiritsrenderer$config.sparkDensity = this.sparkDensity.getValue();
        spiritsrenderer$config.hitColor = this.hitColor.getValue();
        spiritsrenderer$config.hitFlash = 0.0F;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (var1.getPacket() instanceof EntityStatusS2CPacket entitystatuss2cpacket && entitystatuss2cpacket.getStatus() == 35) {
            mc.execute(() -> {
                Entity entity = mc.world == null ? null : entitystatuss2cpacket.getEntity(mc.world);
                if (entity != null) {
                    this.spiritsRenderer.onTotemPop(entity);
                }
            });
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.spiritsRenderer.reset();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.priv_sjo();
            GlowScene glowscene = null;
            if (this.shaderGlow.getValue()) {
                glowscene = GlowScene.getInstance();
                glowscene.captureBefore();
            }

            this.spiritsRenderer.render(var1.getMatrixStack(), this.immediate, mc.player, 1.0F, var1.getTickDelta());
            this.immediate.draw();
            if (glowscene != null) {
                glowscene.finish(this.spiritsRenderer.config.color1, this.glowRadius.getValue(), this.glowStrength.getValue(), 1.2F, 1.0F);
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        this.spiritsRenderer.onAttack(var1.getTarget());
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.spiritsRenderer.reset();
    }
}
