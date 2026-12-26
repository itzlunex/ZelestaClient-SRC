package zelesta.hudmixins;

import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.gui.hud.ClientBossBar;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.GlassBossbarModule;

@Environment(EnvType.CLIENT)
@Mixin({BossBarHud.class})
public abstract class BossBarHudMixin {
    @Shadow
    @Final
    Map<UUID, ClientBossBar> bossBars;
    @Unique
    private float minee$shift;

    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void minee$glassBossbar(DrawContext var1, CallbackInfo var2) {
        GlassBossbarModule glassbossbarmodule = HudModules.glassBossbar();
        if (glassbossbarmodule != null && glassbossbarmodule.isEnabled()) {
            glassbossbarmodule.render(var1, this.bossBars.values());
            var2.cancel();
        } else {
            this.minee$shift = HudModules.island() != null && !this.bossBars.isEmpty()
                ? Math.max(0.0F, HudModules.island().reservedTop((float)var1.getScaledWindowWidth()) - 7.0F)
                : 0.0F;
            if (this.minee$shift > 0.0F) {
                var1.getMatrices().pushMatrix();
                var1.getMatrices().translate(0.0F, this.minee$shift);
            }
        }
    }

    @Inject(
        method = {"render"},
        at = {@At("RETURN")}
    )
    private void minee$restoreBossbar(DrawContext var1, CallbackInfo var2) {
        if (this.minee$shift > 0.0F) {
            var1.getMatrices().popMatrix();
            this.minee$shift = 0.0F;
        }
    }
}
