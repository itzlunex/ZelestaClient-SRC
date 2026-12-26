package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.bar.Bar;
import net.minecraft.client.gui.hud.bar.ExperienceBar;
import net.minecraft.client.gui.hud.bar.LocatorBar;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.AttackIndicator;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.engine.Client;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.HudModules;
import zelesta.topka.features.command.impl.CommandListScreen;
import zelesta.topka.features.module.impl.render.Animations;
import zelesta.topka.features.module.impl.render.CrossHair;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.OverlayDisplayEvent;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;
import zelesta.topka.other.theme.ThemeInfectAnimation;
import zelesta.topka.other.utils.render.Render2D;

@Environment(EnvType.CLIENT)
@Mixin({InGameHud.class})
public abstract class InGameHudMixin {
    @Unique
    private boolean zelesta$shiftedHeldItemTooltip;

    @Inject(
        method = {"render"},
        at = {@At("HEAD")}
    )
    public void zelesta$renderWorldLayer(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        if (this.zelesta$shouldRender()) {
            var1.createNewRootLayer();
            Render2D.beginOverlay();
            var1.getMatrices().pushMatrix();
            new DisplayEvent(var1, var2.getTickProgress(false)).hook();
            Client.get().render2D().flushAll();
            var1.getMatrices().popMatrix();
            Render2D.endOverlay();
            var1.createNewRootLayer();
        }
    }

    @Unique
    private boolean zelesta$shouldRender() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.world == null) {
            return false;
        } else {
            Screen screen = minecraftclient.currentScreen;
            return !this.isLoadingScreen(screen);
        }
    }

    @Inject(
        method = {"render"},
        at = {@At("TAIL")}
    )
    public void onRender(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (this.zelesta$shouldRender()) {
            var1.createNewRootLayer();
            Render2D.beginOverlay();
            var1.getMatrices().pushMatrix();
            Client.get().componentManager().get(CommandListScreen.class).post(var1.getMatrices());
            new OverlayDisplayEvent(var1, var2.getTickProgress(false)).hook();
            if (!(minecraftclient.currentScreen instanceof ClickGuiScreen)) {
                ThemeInfectAnimation.render();
            }

            Client.get().render2D().flushAll();
            var1.getMatrices().popMatrix();
            Render2D.endOverlay();
        }
    }

    @Inject(
        method = {"renderStatusEffectOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderStatusEffectOverlay(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        var3.cancel();
    }

    @Inject(
        method = {"renderCrosshair"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void removeVanillaCrosshair(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        if (MinecraftClient.getInstance().currentScreen != null) {
            var3.cancel();
        } else {
            CrossHair crosshair = CrossHair.getInstance();
            if (crosshair != null && crosshair.isEnabled()) {
                crosshair.renderCrosshair(var1, var2.getTickProgress(false));
                var3.cancel();
            }
        }
    }

    @Inject(
        method = {"renderVignetteOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderVignetteOverlay(DrawContext var1, Entity var2, CallbackInfo var3) {
        if (Removals.hides("Vignette")) {
            var3.cancel();
        }
    }

    @Unique
    private boolean isLoadingScreen(Screen var1) {
        if (var1 == null) {
            return false;
        } else {
            String s = var1.getClass().getSimpleName().toLowerCase();
            String s1 = var1.getClass().getName().toLowerCase();
            if (s.contains("loading")) {
                return true;
            } else if (s.contains("progress")) {
                return true;
            } else if (s.contains("connecting")) {
                return true;
            } else if (s.contains("downloading")) {
                return true;
            } else if (s.contains("terrain")) {
                return true;
            } else if (s.contains("generating")) {
                return true;
            } else if (s.contains("saving")) {
                return true;
            } else if (s.contains("reload")) {
                return true;
            } else if (s.contains("resource")) {
                return true;
            } else {
                return s.contains("pack") ? true : s1.contains("mojang");
            }
        }
    }

    @Inject(
        method = {"renderNauseaOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderNauseaOverlay(DrawContext var1, float var2, CallbackInfo var3) {
        if (Removals.hides("Nausea")) {
            var3.cancel();
        }
    }

    @Inject(
        method = {"renderPortalOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderPortalOverlay(DrawContext var1, float var2, CallbackInfo var3) {
        if (Removals.hides("Portal overlay")) {
            var3.cancel();
        }
    }

    @Inject(
        method = {"renderScoreboardSidebar"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderScoreboard(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        if (!Panic.isPanicActive()) {
            if (Removals.hides("Scoreboard")) {
                var3.cancel();
            } else {
                HudModule hudmodule = HudModules.byId("scoreboard");
                if (hudmodule != null && hudmodule.isEnabled()) {
                    var3.cancel();
                }
            }
        }
    }

    @Inject(
        method = {"renderStatusBars"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$cancelVanillaStatusBars(DrawContext var1, CallbackInfo var2) {
        if (zelesta$hasCustomHotbar()) {
            var2.cancel();
        }
    }

    @Inject(
        method = {"shouldShowExperienceBar"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$cancelExperienceBar(CallbackInfoReturnable<Boolean> var1) {
        if (zelesta$hideVanillaExperienceBar()) {
            var1.setReturnValue(false);
        }
    }

    @WrapWithCondition(
        method = {"renderMainHud"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/hud/bar/Bar;renderBar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"
        )},
        require = 1
    )
    private boolean zelesta$skipVanillaExperienceBar(Bar var1, DrawContext var2, RenderTickCounter var3) {
        return !zelesta$hiddenBar(var1);
    }

    @WrapWithCondition(
        method = {"renderMainHud"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/hud/bar/Bar;renderAddons(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"
        )},
        require = 1
    )
    private boolean zelesta$skipVanillaBarAddons(Bar var1, DrawContext var2, RenderTickCounter var3) {
        return !zelesta$hiddenBar(var1);
    }

    @WrapWithCondition(
        method = {"renderMainHud"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/hud/bar/Bar;drawExperienceLevel(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;I)V"
        )},
        require = 1
    )
    private boolean zelesta$skipVanillaExperienceLevel(DrawContext var1, TextRenderer var2, int var3) {
        return !zelesta$hideVanillaExperienceBar();
    }

    @Unique
    private static boolean zelesta$hiddenBar(Bar var0) {
        return var0 instanceof ExperienceBar && zelesta$hideVanillaExperienceBar() || var0 instanceof LocatorBar && zelesta$hasCustomHotbar();
    }

    @Unique
    private static boolean zelesta$hideVanillaExperienceBar() {
        return zelesta$hasCustomHotbar() || Removals.hides("Experience bar");
    }

    @Unique
    private static boolean zelesta$hasCustomHotbar() {
        return Panic.isPanicActive()
            ? false
            : HudModules.hotbar() != null && HudModules.hotbar().isEnabled() || HudModules.glassHotbar() != null && HudModules.glassHotbar().isEnabled();
    }

    @Inject(
        method = {"renderBossBarHud"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderBossBar(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        if (Removals.hides("Bossbar")) {
            var3.cancel();
        }
    }

    @ModifyExpressionValue(
        method = {"renderCrosshair", "renderHotbar"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;",
            ordinal = 0,
            slice = "attackIndicator"
        )},
        slice = {@Slice(
            id = "attackIndicator",
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/option/GameOptions;getAttackIndicator()Lnet/minecraft/client/option/SimpleOption;"
            )
        )},
        require = 2
    )
    private Object zelesta$hideAttackIndicator(Object var1) {
        return var1 instanceof AttackIndicator && Removals.hides("Attack indicator") ? AttackIndicator.OFF : var1;
    }

    @Inject(
        method = {"renderPlayerList"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 0
    )
    private void zelesta$renderPlayerList(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.tab.getValue()) {
            if (!minecraftclient.options.playerListKey.isPressed() && !(animations.tab() > 0.001F)) {
                minecraftclient.inGameHud.getPlayerListHud().setVisible(false);
            } else {
                minecraftclient.inGameHud.getPlayerListHud().setVisible(true);
                var1.createNewRootLayer();
                if (minecraftclient.world != null) {
                    Scoreboard scoreboard = minecraftclient.world.getScoreboard();
                    ScoreboardObjective scoreboardobjective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.LIST);
                    minecraftclient.inGameHud.getPlayerListHud().render(var1, var1.getScaledWindowWidth(), scoreboard, scoreboardobjective);
                }
            }

            var3.cancel();
        }
    }

    @Inject(
        method = {"renderMainHud"},
        at = {@At("HEAD")},
        require = 0
    )
    private void zelesta$hotbarHead(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.hotbar.getValue()) {
            var1.getMatrices().pushMatrix();
            var1.getMatrices().translate(0.0F, -16.0F * animations.chat());
        }
    }

    @Inject(
        method = {"renderMainHud"},
        at = {@At("RETURN")},
        require = 0
    )
    private void zelesta$hotbarReturn(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.hotbar.getValue()) {
            var1.getMatrices().popMatrix();
        }
    }

    @ModifyArg(
        method = {"renderHotbar"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V",
            ordinal = 1
        ),
        index = 2,
        require = 0
    )
    private int zelesta$hotbarSelectionSlot(int var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.slot.getValue() && minecraftclient.player != null) {
            int i = minecraftclient.player.getInventory().getSelectedSlot();
            return Math.round((float)(var1 - i * 20) + animations.slot() * 20.0F);
        } else {
            return var1;
        }
    }

    @Inject(
        method = {"renderHeldItemTooltip"},
        at = {@At("HEAD")},
        require = 0
    )
    private void zelesta$heldItemTooltipHead(DrawContext var1, CallbackInfo var2) {
        this.zelesta$shiftedHeldItemTooltip = zelesta$hasCustomHotbar();
        if (this.zelesta$shiftedHeldItemTooltip) {
            var1.getMatrices().pushMatrix();
            var1.getMatrices().translate(0.0F, -24.0F);
        }
    }

    @Inject(
        method = {"renderHeldItemTooltip"},
        at = {@At("RETURN")},
        require = 0
    )
    private void zelesta$heldItemTooltipReturn(DrawContext var1, CallbackInfo var2) {
        if (this.zelesta$shiftedHeldItemTooltip) {
            var1.getMatrices().popMatrix();
            this.zelesta$shiftedHeldItemTooltip = false;
        }
    }
}
