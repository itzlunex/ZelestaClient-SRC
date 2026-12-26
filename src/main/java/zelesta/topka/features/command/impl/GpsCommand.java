package zelesta.topka.features.command.impl;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.Perspective;
import org.joml.Vector2f;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public class GpsCommand extends Command implements IMinecraft {
    private static final Identifier ARROW = Identifier.of("client", "textures/arrow.png");
    private static final float FLOAT_VALUE = 20.0F;
    private static final float FLOAT_VALUE_2 = 30.0F;
    private Vector2f vector2f = null;

    public GpsCommand() {
        super("gps", ".gps <set|off> <x> <z>", "On-screen arrow pointing to coordinates");
        Client.eventHandler().subscribe(this);
    }

    @Override
    public void execute(String[] texts) {
        if (texts.length == 0) {
            this.sendUsage();
        } else {
            String s = texts[0].toLowerCase();
            switch (s) {
                case "set":
                    if (texts.length < 3) {
                        ChatUtil.addChatMessage("§7Usage: §f.gps set <x> <z>");
                        return;
                    }

                    try {
                        float f = Float.parseFloat(texts[1]);
                        float f1 = Float.parseFloat(texts[2]);
                        this.vector2f = new Vector2f(f, f1);
                        int k = (int)f;
                        int j = (int)f1;
                        ChatUtil.addChatMessage("§aGPS §7→ §f" + k + "§7, §f" + j);
                    } catch (NumberFormatException numberFormatException) {
                        ChatUtil.addChatMessage("§cError: invalid coordinates");
                    }
                    break;
                case "off":
                    this.vector2f = null;
                    ChatUtil.addChatMessage("§7GPS reset");
                    break;
                default:
                    this.sendUsage();
            }
        }
    }

    @Override
    public List<String> getSuggestions(String text) {
        return List.of("set", "off").stream().filter(text2 -> text2.startsWith(text.toLowerCase())).toList();
    }

    private void sendUsage() {
        ChatUtil.addChatMessage("§7.gps §fset §7<x> <z> §8| §7.gps §foff");
    }

    @Subscribe(
        priority = -500
    )
    public void onDisplay(DisplayEvent displayEvent) {
        if (mc.player != null
            && mc.world != null
            && this.vector2f != null
            && !mc.options.hudHidden
            && mc.options.getPerspective().equals(Perspective.FIRST_PERSON)) {
            double d0 = (double)this.vector2f.x + 0.5 - mc.player.getX();
            double d1 = (double)this.vector2f.y + 0.5 - mc.player.getZ();
            int length = (int)Math.sqrt(d0 * d0 + d1 * d1);
            float f = 2.0F;
            float scaleFactor = (float)mc.getWindow().getScaleFactor();
            float f2 = f / scaleFactor;
            int j = (int)((float)mc.getWindow().getScaledWidth() / f2);
            int k = (int)((float)mc.getWindow().getScaledHeight() / f2);
            float f3 = (float)j / 2.0F;
            float f4 = (float)k / 2.0F - 90.0F;
            float f5 = (float)(-(Math.atan2(d0, d1) * (180.0 / Math.PI)));
            float f6 = f5 - mc.gameRenderer.getCamera().getYaw();
            float f7 = (float)Math.toRadians((double)f6);
            float f8 = f4 - 30.0F;
            float f9 = f8 + 10.0F - f4;
            float centerX = f3 - f9 * (float)Math.sin((double)f7);
            float f11 = f4 + f9 * (float)Math.cos((double)f7);
            int l = ColorUtil.fade(1);
            Client.get()
                .render2D()
                .getTexturePipeline()
                .drawGlowTexture(
                    ARROW,
                    centerX - 10.0F,
                    f11 - 10.0F,
                    20.0F,
                    20.0F,
                    0.0F,
                    0.0F,
                    1.0F,
                    1.0F,
                    new int[]{l, l, l, l},
                    new float[]{0.0F, 0.0F, 0.0F, 0.0F},
                    1.0F,
                    f6
                );
            FontRegistry.sf_regular.drawCentered(length + "m", centerX, f11 + 10.0F + 4.0F, 6.0F, ColorUtil.getColor(255, 0.85F));
        }
    }
}
