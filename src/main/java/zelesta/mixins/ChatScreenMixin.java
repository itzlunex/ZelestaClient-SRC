package zelesta.mixins;

import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.engine.Client;
import zelesta.hud.gui.HudEditorScreen;
import zelesta.hud.module.impl.hud.MusicModule;
import zelesta.topka.other.screen.HudDragManager;
import zelesta.topka.other.screen.InputOverlay;

@Environment(EnvType.CLIENT)
@Mixin({ChatScreen.class})
public abstract class ChatScreenMixin extends Screen {
    @Shadow
    protected TextFieldWidget chatField;
    @Unique
    private List<String> zelesta$suggestions = Collections.emptyList();
    @Unique
    private int zelesta$selected = 0;
    @Unique
    private int zelesta$boxX;
    @Unique
    private int zelesta$boxY;
    @Unique
    private int zelesta$boxW;
    @Unique
    private int zelesta$boxCount;
    @Unique
    private static final int ZELESTA_LINE_H = 12;

    protected ChatScreenMixin(Text var1) {
        super(var1);
    }

    @Inject(
        method = {"sendMessage"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void interceptMessage(String var1, boolean var2, CallbackInfo var3) {
        if (!var1.isEmpty()) {
            char c0 = Client.get().commandManager().getPrefix();
            if (var1.charAt(0) == c0) {
                var3.cancel();
                Client.get().commandManager().handleMessage(var1);
            }
        }
    }

    @Inject(
        method = {"init"},
        at = {@At("TAIL")}
    )
    private void zelesta$attachHud(CallbackInfo var1) {
        HudEditorScreen.attachChat(this.width, this.height);
    }

    @Inject(
        method = {"removed"},
        at = {@At("TAIL")}
    )
    private void zelesta$detachHud(CallbackInfo var1) {
        HudDragManager.getInstance().finishDrag();
        HudEditorScreen.detachChat();
    }

    @Inject(
        method = {"render"},
        at = {@At("TAIL")}
    )
    private void zelesta$renderHud(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        HudEditorScreen hudeditorscreen = HudEditorScreen.chat();
        if (hudeditorscreen != null) {
            hudeditorscreen.render(var1, var2, var3, var4);
        }
    }

    @Inject(
        method = {"mouseScrolled"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$hudScrolled(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
        HudEditorScreen hudeditorscreen = HudEditorScreen.chat();
        if (hudeditorscreen != null && hudeditorscreen.mouseScrolled(var1, var3, var5, var7)) {
            var9.setReturnValue(true);
        }
    }

    public boolean mouseDragged(Click var1, double var2, double var4) {
        HudEditorScreen hudeditorscreen = HudEditorScreen.chat();
        return hudeditorscreen != null && hudeditorscreen.mouseDragged(var1, var2, var4) ? true : super.mouseDragged(var1, var2, var4);
    }

    public boolean mouseReleased(Click var1) {
        HudEditorScreen hudeditorscreen = HudEditorScreen.chat();
        return hudeditorscreen != null && hudeditorscreen.mouseReleased(var1) ? true : super.mouseReleased(var1);
    }

    public boolean charTyped(CharInput var1) {
        HudEditorScreen hudeditorscreen = HudEditorScreen.chat();
        return hudeditorscreen != null && hudeditorscreen.charTyped(var1) ? true : super.charTyped(var1);
    }

    @Inject(
        method = {"render"},
        at = {@At("TAIL")}
    )
    private void zelesta$renderSuggestions(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        this.zelesta$boxCount = 0;
        String s = this.chatField.getText();
        char c0 = Client.get().commandManager().getPrefix();
        if (!s.isEmpty() && s.charAt(0) == c0) {
            this.zelesta$suggestions = Client.get().commandManager().getSuggestions(s);
            if (!this.zelesta$suggestions.isEmpty()) {
                if (this.zelesta$selected >= this.zelesta$suggestions.size()) {
                    this.zelesta$selected = 0;
                }

                TextRenderer textrenderer = MinecraftClient.getInstance().textRenderer;
                int i = Math.min(this.zelesta$suggestions.size(), 10);
                int j = 0;

                for (int k = 0; k < i; k++) {
                    j = Math.max(j, textrenderer.getWidth(this.zelesta$suggestions.get(k)));
                }

                j += 6;
                int l1 = i * 12;
                int l = this.chatField.getX() - 2;
                int i1 = this.chatField.getY() - l1 - 1;
                this.zelesta$boxX = l;
                this.zelesta$boxY = i1;
                this.zelesta$boxW = j;
                this.zelesta$boxCount = i;
                var1.fill(l, i1, l + j, i1 + l1, -436207616);
                var1.fill(l, i1, l + j, i1 + 1, 1090519039);

                for (int j1 = 0; j1 < i; j1++) {
                    int k1 = i1 + j1 * 12;
                    boolean flag = j1 == this.zelesta$selected;
                    if (flag) {
                        var1.fill(l, k1, l + j, k1 + 12, 1442840575);
                    }

                    var1.drawText(textrenderer, this.zelesta$suggestions.get(j1), l + 3, k1 + 2, flag ? -171 : -4473925, false);
                }
            }
        } else {
            this.zelesta$suggestions = Collections.emptyList();
        }
    }

    @Inject(
        method = {"keyPressed"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$keyPressed(KeyInput var1, CallbackInfoReturnable<Boolean> var2) {
        if (InputOverlay.isActive()) {
            if (var1.getKeycode() == 256) {
                InputOverlay.onEsc();
            }

            var2.setReturnValue(true);
        } else {
            HudEditorScreen hudeditorscreen = HudEditorScreen.chat();
            if (hudeditorscreen != null && hudeditorscreen.keyPressed(var1)) {
                var2.setReturnValue(true);
            } else if (!this.zelesta$suggestions.isEmpty()) {
                int i = this.zelesta$suggestions.size();
                switch (var1.getKeycode()) {
                    case 258:
                        this.zelesta$apply(this.zelesta$suggestions.get(Math.min(this.zelesta$selected, i - 1)));
                        var2.setReturnValue(true);
                        break;
                    case 264:
                        this.zelesta$selected = (this.zelesta$selected + 1) % i;
                        var2.setReturnValue(true);
                        break;
                    case 265:
                        this.zelesta$selected = (this.zelesta$selected - 1 + i) % i;
                        var2.setReturnValue(true);
                }
            }
        }
    }

    @Inject(
        method = {"mouseClicked"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$mouseClicked(Click var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
        int i = var1.button();
        double d0 = var1.x();
        double d1 = var1.y();
        if (MusicModule.handleClick(d0, d1, i)) {
            var3.setReturnValue(true);
        } else {
            if (!this.zelesta$suggestions.isEmpty()
                && this.zelesta$boxCount > 0
                && i == 0
                && d0 >= (double)this.zelesta$boxX
                && d0 <= (double)(this.zelesta$boxX + this.zelesta$boxW)
                && d1 >= (double)this.zelesta$boxY
                && d1 <= (double)(this.zelesta$boxY + this.zelesta$boxCount * 12)) {
                int j = (int)((d1 - (double)this.zelesta$boxY) / 12.0);
                if (j >= 0 && j < this.zelesta$boxCount && j < this.zelesta$suggestions.size()) {
                    this.zelesta$apply(this.zelesta$suggestions.get(j));
                    var3.setReturnValue(true);
                    return;
                }
            }

            HudEditorScreen hudeditorscreen = HudEditorScreen.chat();
            if (hudeditorscreen != null && (i == 1 || hudeditorscreen.captures(d0, d1)) && hudeditorscreen.mouseClicked(var1, var2)) {
                var3.setReturnValue(true);
            }
        }
    }

    @Unique
    private void zelesta$apply(String var1) {
        this.chatField.setText(var1);
        this.chatField.setCursorToEnd(false);
        this.zelesta$selected = 0;
    }
}
