package zelesta.topka.features.module.impl.player.basefinder;

import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import zelesta.topka.other.utils.roles.TpaReplies;

@Environment(EnvType.CLIENT)
public final class SetHomeTask {
    private static final Pattern PATTERN = Pattern.compile(
        "(home|location|spot).{0,30}\\b(set|saved|created|updated)\\b|\\bset\\b.{0,20}\\bhome\\b|(has been|was) (set|saved|created)"
    );
    private static final Pattern PATTERN_2 = Pattern.compile(
        "\\b(limit|maximum|max)\\b|too many|no permission|not allowed|cannot|can't|can not|already (have|exists)"
    );
    private static final int INT_VALUE = 120;
    private static final int INT_VALUE_2 = 40;
    private boolean working;
    private SetHomeTask.Home home = SetHomeTask.Home.NONE;
    private String text;
    private int intValue;
    private int intValue2;
    private boolean flag;
    private int intValue3;
    private String text2 = "home";
    private int intValue4;

    public boolean working() {
        return this.working;
    }

    public void begin(String text) {
        this.working = true;
        this.home = SetHomeTask.Home.NONE;
        this.flag = false;
        this.intValue3 = 0;
        this.intValue = 0;
        this.text2 = text;
        this.intValue4 = 0;
        this.text = this.nextHomeName();
    }

    public String id() {
        return this.text;
    }

    public void stop() {
        this.working = false;
    }

    public SetHomeTask.Home home() {
        return this.home;
    }

    public void tick(MinecraftClient client, TpaReplies tpaReplies, String homeCommand) {
        if (this.working) {
            this.intValue++;
            if (this.flag) {
                if (this.intValue - this.intValue2 > 120) {
                    if (++this.intValue3 >= 2) {
                        this.home = SetHomeTask.Home.UNCONFIRMED;
                        this.working = false;
                    } else {
                        this.flag = false;
                    }
                }
            } else if (client.currentScreen == null && tpaReplies.send(client, (homeCommand.startsWith("/") ? homeCommand.substring(1) : homeCommand) + " " + this.text)) {
                this.flag = true;
                this.intValue2 = this.intValue;
            } else if (this.intValue > 120) {
                this.home = SetHomeTask.Home.UNCONFIRMED;
                this.working = false;
            }
        }
    }

    private String nextHomeName() {
        return this.text2 + Long.toString(System.currentTimeMillis() / 1000L, 36) + (this.intValue4 == 0 ? "" : Integer.toString(this.intValue4));
    }

    public boolean heard(String text) {
        if (this.working && this.flag) {
            String s = text.toLowerCase();
            if (PATTERN.matcher(s).find() && !PATTERN_2.matcher(s).find()) {
                this.home = SetHomeTask.Home.SET;
                this.working = false;
                return true;
            } else if (!s.contains("already") || this.intValue4 >= 2 || !s.contains("home") && !s.contains("set")) {
                if (PATTERN_2.matcher(s).find() && (s.contains("home") || s.contains("set"))) {
                    this.home = SetHomeTask.Home.REFUSED;
                    this.working = false;
                    return true;
                } else {
                    return false;
                }
            } else {
                this.intValue4++;
                this.text = this.nextHomeName();
                this.flag = false;
                return true;
            }
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Home {
        NONE,
        SET,
        REFUSED,
        UNCONFIRMED;
    }
}
