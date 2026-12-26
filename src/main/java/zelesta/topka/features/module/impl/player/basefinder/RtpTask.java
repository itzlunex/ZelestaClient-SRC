package zelesta.topka.features.module.impl.player.basefinder;

import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.topka.other.utils.roles.TpaReplies;

@Environment(EnvType.CLIENT)
public final class RtpTask {
    private static final int INT_VALUE = 280;
    private static final int INT_VALUE_2 = 8;
    private static final int INT_VALUE_3 = 70;
    private static final int INT_VALUE_4 = 85;
    private static final double DOUBLE_VALUE = 60.0;
    public static final Pattern NOT_NOW = Pattern.compile(
        "^\\W*(you (cannot|can't|can not) (do this|teleport|use|/?rtp)|you (need|have) to wait|you must wait|please wait|you moved|you are (still )?(in combat|on cooldown)|(your )?teleport(ation)? (has been |was |is )?cancell?ed|cancell?ed)"
    );
    private RtpTask.Mode_pn state = RtpTask.Mode_pn.IDLE;
    private String why = "";
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private int intValue5;
    private boolean refused;
    private String text = "";
    private Vec3d vec3d;
    private World world;
    public int jumps;

    public boolean working() {
        return this.state == RtpTask.Mode_pn.DUE || this.state == RtpTask.Mode_pn.WAITING;
    }

    public void begin() {
        this.state = RtpTask.Mode_pn.DUE;
        this.why = "";
        this.intValue4 = this.intValue5 = 0;
        this.refused = false;
        this.intValue3 = this.intValue;
    }

    public void stop() {
        this.state = RtpTask.Mode_pn.IDLE;
    }

    public RtpTask.Mode_pn state() {
        return this.state;
    }

    public boolean tick(MinecraftClient var1, ClientPlayerEntity var2) {
        this.intValue++;
        Vec3d vec3dx = var2.getEntityPos();
        boolean flag = this.vec3d != null && (var1.world != this.world || vec3dx.squaredDistanceTo(this.vec3d) > 3600.0);
        this.vec3d = vec3dx;
        this.world = var1.world;
        if (flag && this.working()) {
            this.state = RtpTask.Mode_pn.LANDED;
            this.jumps++;
        } else if (this.state == RtpTask.Mode_pn.WAITING && this.intValue - this.intValue2 > 280) {
            if (++this.intValue4 >= 8) {
                this.state = RtpTask.Mode_pn.FAILED;
                this.why = "/rtp is not answering";
            } else {
                this.state = RtpTask.Mode_pn.DUE;
            }
        }

        return flag;
    }

    public String why() {
        return this.why;
    }

    public void send(MinecraftClient var1, TpaReplies var2, String var3, String var4) {
        if (this.state == RtpTask.Mode_pn.DUE && this.intValue >= this.intValue3 && var1.currentScreen == null && var1.player != null) {
            if (var2.status(var1) == TpaReplies.Answer.CHAT_HIDDEN) {
                this.state = RtpTask.Mode_pn.FAILED;
                this.why = "your chat is hidden";
            } else {
                String s = var3.strip();
                if (s.startsWith("/")) {
                    s = s.substring(1);
                }

                if (s.isEmpty()) {
                    this.state = RtpTask.Mode_pn.FAILED;
                    this.why = "no command to go somewhere new";
                } else {
                    if (!var4.isBlank()) {
                        String s1 = var4.strip();
                        s = s + " " + s1;
                    }

                    if (var2.send(var1, s)) {
                        this.text = s;
                        this.state = RtpTask.Mode_pn.WAITING;
                        this.intValue2 = this.intValue;
                    }
                }
            }
        }
    }

    public boolean due() {
        return this.state == RtpTask.Mode_pn.DUE && this.intValue >= this.intValue3;
    }

    public void notYet() {
        if (this.due()) {
            this.intValue3 = this.intValue + 1;
        }
    }

    public void heard(String var1) {
        if (this.state == RtpTask.Mode_pn.WAITING) {
            if (var1.startsWith("unknown command") || var1.startsWith("unknown or incomplete command")) {
                this.state = RtpTask.Mode_pn.FAILED;
                String s = this.text.split(" ")[0];
                this.why = "this server has no /" + s;
            } else if (NOT_NOW.matcher(var1).find()) {
                this.refused = true;
                if (++this.intValue5 >= 85) {
                    this.state = RtpTask.Mode_pn.FAILED;
                    this.why = "the server does not let you /rtp";
                    return;
                }

                this.state = RtpTask.Mode_pn.DUE;
                this.intValue3 = this.intValue + 70;
            }
        }
    }

    public boolean refused() {
        return this.refused;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_pn {
        IDLE,
        DUE,
        WAITING,
        LANDED,
        FAILED;
    }
}
