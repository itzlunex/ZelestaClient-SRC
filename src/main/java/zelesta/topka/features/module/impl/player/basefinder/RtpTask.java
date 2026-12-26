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
    private Vec3d entityPos;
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

    public boolean tick(MinecraftClient client, ClientPlayerEntity player) {
        this.intValue++;
        Vec3d entityPos = player.getEntityPos();
        boolean flag = this.entityPos != null && (client.world != this.world || entityPos.squaredDistanceTo(this.entityPos) > 3600.0);
        this.entityPos = entityPos;
        this.world = client.world;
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

    public void send(MinecraftClient client, TpaReplies tpaReplies, String command, String region) {
        if (this.state == RtpTask.Mode_pn.DUE && this.intValue >= this.intValue3 && client.currentScreen == null && client.player != null) {
            if (tpaReplies.status(client) == TpaReplies.Answer.CHAT_HIDDEN) {
                this.state = RtpTask.Mode_pn.FAILED;
                this.why = "your chat is hidden";
            } else {
                String text = command.strip();
                if (text.startsWith("/")) {
                    text = text.substring(1);
                }

                if (text.isEmpty()) {
                    this.state = RtpTask.Mode_pn.FAILED;
                    this.why = "no command to go somewhere new";
                } else {
                    if (!region.isBlank()) {
                        String region2 = region.strip();
                        text = text + " " + region2;
                    }

                    if (tpaReplies.send(client, text)) {
                        this.text = text;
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

    public void heard(String text) {
        if (this.state == RtpTask.Mode_pn.WAITING) {
            if (text.startsWith("unknown command") || text.startsWith("unknown or incomplete command")) {
                this.state = RtpTask.Mode_pn.FAILED;
                String s = this.text.split(" ")[0];
                this.why = "this server has no /" + s;
            } else if (NOT_NOW.matcher(text).find()) {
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
