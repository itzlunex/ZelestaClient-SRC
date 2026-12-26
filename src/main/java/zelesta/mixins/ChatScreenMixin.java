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

    protected ChatScreenMixin(Text text) {
        super(text);
    }

    @Inject(
        method = {"sendMessage"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void interceptMessage(String text, boolean var2, CallbackInfo ci) {
        if (!text.isEmpty()) {
            char prefix = Client.get().commandManager().getPrefix();
            if (text.charAt(0) == prefix) {
                ci.cancel();
                Client.get().commandManager().handleMessage(text);
            }
        }
    }

    @Inject(
        method = {"init"},
        at = {@At("TAIL")}
    )
    private void zelesta$attachHud(CallbackInfo ci) {
        HudEditorScreen.attachChat(this.width, this.height);
    }

    @Inject(
        method = {"removed"},
        at = {@At("TAIL")}
    )
    private void zelesta$detachHud(CallbackInfo ci) {
        HudDragManager.getInstance().finishDrag();
        HudEditorScreen.detachChat();
    }

    @Inject(
        method = {"render"},
        at = {@At("TAIL")}
    )
    private void zelesta$renderHud(DrawContext context, int width, int width2, float tickProgress, CallbackInfo ci) {
        HudEditorScreen chat = HudEditorScreen.chat();
        if (chat != null) {
            chat.render(context, width, width2, tickProgress);
        }
    }

    @Inject(
        method = {"mouseScrolled"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$hudScrolled(double width, double width2, double var5, double var7, CallbackInfoReturnable<Boolean> cir) {
        HudEditorScreen chat = HudEditorScreen.chat();
        if (chat != null && chat.mouseScrolled(width, width2, var5, var7)) {
            cir.setReturnValue(true);
        }
    }

    public boolean mouseDragged(Click click, double var2, double var4) {
        HudEditorScreen chat = HudEditorScreen.chat();
        return chat != null && chat.mouseDragged(click, var2, var4) ? true : super.mouseDragged(click, var2, var4);
    }

    public boolean mouseReleased(Click click) {
        HudEditorScreen chat = HudEditorScreen.chat();
        return chat != null && chat.mouseReleased(click) ? true : super.mouseReleased(click);
    }

    public boolean charTyped(CharInput charInput) {
        HudEditorScreen chat = HudEditorScreen.chat();
        return chat != null && chat.charTyped(charInput) ? true : super.charTyped(charInput);
    }

    @Inject(
        method = {"render"},
        at = {@At("TAIL")}
    )
    private void zelesta$renderSuggestions(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        this.zelesta$boxCount = 0;
        String text = this.chatField.getText();
        char prefix = Client.get().commandManager().getPrefix();
        if (!text.isEmpty() && text.charAt(0) == prefix) {
            this.zelesta$suggestions = Client.get().commandManager().getSuggestions(text);
            if (!this.zelesta$suggestions.isEmpty()) {
                if (this.zelesta$selected >= this.zelesta$suggestions.size()) {
                    this.zelesta$selected = 0;
                }

                TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
                int i = Math.min(this.zelesta$suggestions.size(), 10);
                int j = 0;

                for (int k = 0; k < i; k++) {
                    j = Math.max(j, textRenderer.getWidth(this.zelesta$suggestions.get(k)));
                }

                j += 6;
                int l1 = i * 12;
                int l = this.chatField.getX() - 2;
                int i1 = this.chatField.getY() - l1 - 1;
                this.zelesta$boxX = l;
                this.zelesta$boxY = i1;
                this.zelesta$boxW = j;
                this.zelesta$boxCount = i;
                context.fill(l, i1, l + j, i1 + l1, -436207616);
                context.fill(l, i1, l + j, i1 + 1, 1090519039);

                for (int j1 = 0; j1 < i; j1++) {
                    int k1 = i1 + j1 * 12;
                    boolean flag = j1 == this.zelesta$selected;
                    if (flag) {
                        context.fill(l, k1, l + j, k1 + 12, 1442840575);
                    }

                    context.drawText(textRenderer, this.zelesta$suggestions.get(j1), l + 3, k1 + 2, flag ? -171 : -4473925, false);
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
    private void zelesta$keyPressed(KeyInput keyInput, CallbackInfoReturnable<Boolean> cir) {
        if (InputOverlay.isActive()) {
            if (keyInput.getKeycode() == 256) {
                InputOverlay.onEsc();
            }

            cir.setReturnValue(true);
        } else {
            HudEditorScreen chat = HudEditorScreen.chat();
            if (chat != null && chat.keyPressed(keyInput)) {
                cir.setReturnValue(true);
            } else if (!this.zelesta$suggestions.isEmpty()) {
                int i = this.zelesta$suggestions.size();
                switch (keyInput.getKeycode()) {
                    case 258:
                        this.zelesta$apply(this.zelesta$suggestions.get(Math.min(this.zelesta$selected, i - 1)));
                        cir.setReturnValue(true);
                        break;
                    case 264:
                        this.zelesta$selected = (this.zelesta$selected + 1) % i;
                        cir.setReturnValue(true);
                        break;
                    case 265:
                        this.zelesta$selected = (this.zelesta$selected - 1 + i) % i;
                        cir.setReturnValue(true);
                }
            }
        }
    }

    @Inject(
        method = {"mouseClicked"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$mouseClicked(Click click, boolean var2, CallbackInfoReturnable<Boolean> cir) {
        int i = click.button();
        double width = click.x();
        double width2 = click.y();
        if (MusicModule.handleClick(width, width2, i)) {
            cir.setReturnValue(true);
        } else {
            if (!this.zelesta$suggestions.isEmpty()
                && this.zelesta$boxCount > 0
                && i == 0
                && width >= (double)this.zelesta$boxX
                && width <= (double)(this.zelesta$boxX + this.zelesta$boxW)
                && width2 >= (double)this.zelesta$boxY
                && width2 <= (double)(this.zelesta$boxY + this.zelesta$boxCount * 12)) {
                int j = (int)((width2 - (double)this.zelesta$boxY) / 12.0);
                if (j >= 0 && j < this.zelesta$boxCount && j < this.zelesta$suggestions.size()) {
                    this.zelesta$apply(this.zelesta$suggestions.get(j));
                    cir.setReturnValue(true);
                    return;
                }
            }

            HudEditorScreen chat = HudEditorScreen.chat();
            if (chat != null && (i == 1 || chat.captures(width, width2)) && chat.mouseClicked(click, var2)) {
                cir.setReturnValue(true);
            }
        }
    }

    @Unique
    private void zelesta$apply(String text) {
        this.chatField.setText(text);
        this.chatField.setCursorToEnd(false);
        this.zelesta$selected = 0;
    }
}
