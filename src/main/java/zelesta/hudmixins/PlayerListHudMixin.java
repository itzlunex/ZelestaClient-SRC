package zelesta.hudmixins;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.GlassTabModule;

@Environment(EnvType.CLIENT)
@Mixin({PlayerListHud.class})
public abstract class PlayerListHudMixin {
    @Shadow
    @Nullable
    private Text header;
    @Shadow
    @Nullable
    private Text footer;
    @Unique
    private int minee$panel;

    @Inject(
        method = {"render"},
        at = {@At("HEAD")}
    )
    private void minee$startPanels(DrawContext context, int var2, Scoreboard scoreboard, @Nullable ScoreboardObjective scoreboardObjective, CallbackInfo ci) {
        this.minee$panel = 0;
    }

    @WrapWithCondition(
        method = {"render"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
        )}
    )
    private boolean minee$glassPanels(DrawContext context, int var2, int var3, int var4, int var5, int var6) {
        GlassTabModule glassTab = HudModules.glassTab();
        if (glassTab != null && glassTab.isEnabled()) {
            if (var6 == Integer.MIN_VALUE) {
                boolean flag = this.header != null;
                boolean flag1 = this.footer != null;
                int i = (flag ? 0 : 1) + this.minee$panel++;
                boolean flag2 = i == 0 || i == 1 && !flag;
                boolean flag3 = i == 2 || i == 1 && !flag1;
                glassTab.drawPanel(context, (float)var2, (float)var3, (float)var4, (float)var5, flag2, flag3);
            }

            return false;
        } else {
            return true;
        }
    }
}
