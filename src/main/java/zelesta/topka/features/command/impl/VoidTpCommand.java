package zelesta.topka.features.command.impl;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.network.packet.c2s.play.ClientTickEndC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class VoidTpCommand extends Command implements IMinecraft {
    private static final double DOUBLE_VALUE = 9.5;
    private static final int INT_VALUE = 20;
    private static final double DOUBLE_VALUE_2 = 190.0;
    private static final int INT_VALUE_2 = 3;
    private VoidTpCommand.Mode_la modeLa = VoidTpCommand.Mode_la.IDLE;
    private boolean flag;
    private boolean flag2;
    private Vec3d vec3d;
    private Vec3d vec3d2;
    private double doubleValue;
    private int intValue;
    private int intValue2;

    public VoidTpCommand() {
        super("voidtp", ".voidtp <x> <y> <z>", "Clips under the bedrock and travels to the target coordinates (requires /fly)");
        Client.eventHandler().subscribe(this);
    }

    @Override
    public void execute(String[] var1) {
        if (var1.length < 3) {
            ChatUtil.addChatMessage("§7Usage: §f.voidtp <x> <y> <z>");
        } else if (mc.player != null && mc.world != null) {
            double d0;
            double d1;
            double d2;
            try {
                d0 = Double.parseDouble(var1[0]);
                d1 = Double.parseDouble(var1[1]);
                d2 = Double.parseDouble(var1[2]);
            } catch (NumberFormatException var9) {
                ChatUtil.addChatMessage("§cError: invalid coordinates");
                return;
            }

            this.priv_ybh(d0, d1, d2);
        } else {
            ChatUtil.addChatMessage("§cYou must be in a world");
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (this.flag) {
            this.flag = false;
            ChatUtil.addChatMessage("§cThe server rolled back the teleport");
        }

        if (this.modeLa != VoidTpCommand.Mode_la.IDLE) {
            if (mc.player == null || mc.world == null) {
                this.modeLa = VoidTpCommand.Mode_la.IDLE;
                this.intValue2 = 0;
            } else if (this.intValue2 > 0) {
                this.intValue2--;
                mc.player.setPosition(this.vec3d);
                mc.player.setVelocity(Vec3d.ZERO);
                mc.player.fallDistance = 0.0;
            } else {
                switch (this.modeLa) {
                    case DESCEND:
                        this.priv_abi(new Vec3d(this.vec3d.x, this.doubleValue, this.vec3d.z), VoidTpCommand.Mode_la.TRAVEL);
                        break;
                    case TRAVEL:
                        this.priv_aabh();
                        break;
                    case ASCEND:
                        this.priv_bbbh();
                }

                mc.player.setPosition(this.vec3d);
                mc.player.setVelocity(Vec3d.ZERO);
                mc.player.fallDistance = 0.0;
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (this.modeLa != VoidTpCommand.Mode_la.IDLE) {
            if (!var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                this.modeLa = VoidTpCommand.Mode_la.IDLE;
                this.intValue2 = 0;
                this.flag = true;
            } else if (var1.isSend() && !this.flag2 && (var1.getPacket() instanceof PlayerMoveC2SPacket || var1.getPacket() instanceof ClientTickEndC2SPacket)) {
                var1.cancel();
            }
        }
    }

    private void priv_ybh(double var1, double var3, double var5) {
        if (!mc.player.getAbilities().allowFlying) {
            ChatUtil.addChatMessage("§cYou need /fly for this teleport");
        } else {
            double d0 = (double)((float)mc.world.getBottomY() - mc.player.getDimensions(EntityPose.STANDING).height()) - 0.05;
            if (!(mc.player.getY() - d0 > 190.0) && !(var3 - d0 > 190.0)) {
                if (!mc.player.getAbilities().flying) {
                    mc.player.getAbilities().flying = true;
                    mc.player.sendAbilitiesUpdate();
                }

                this.vec3d = mc.player.getEntityPos();
                this.vec3d2 = new Vec3d(var1, var3, var5);
                this.doubleValue = d0;
                this.flag = false;
                this.intValue = priv_tbi(this.vec3d.y - this.doubleValue) + 2;
                this.modeLa = VoidTpCommand.Mode_la.DESCEND;
            } else {
                ChatUtil.addChatMessage(String.format(Locale.ROOT, "§cToo high: clipping under the bedrock works up to Y=%.0f", d0 + 190.0));
            }
        }
    }

    private void priv_bbbh() {
        if (this.intValue < 0) {
            Double d0 = this.priv_bbi();
            if (d0 == null) {
                this.modeLa = VoidTpCommand.Mode_la.IDLE;
                ChatUtil.addChatMessage("§cNo free space above the target, specify a different Y");
                return;
            }

            this.vec3d2 = new Vec3d(this.vec3d2.x, d0, this.vec3d2.z);
            this.intValue = priv_tbi(d0 - this.doubleValue) + 2;
        }

        this.priv_abi(this.vec3d2, VoidTpCommand.Mode_la.IDLE);
        if (this.modeLa == VoidTpCommand.Mode_la.IDLE) {
            ChatUtil.addChatMessage(
                String.format(Locale.ROOT, "§aTeleported to X=%.2f, Y=%.2f, Z=%.2f", this.vec3d2.x, this.vec3d2.y, this.vec3d2.z)
            );
        }
    }

    private void priv_aabh() {
        double d0 = this.vec3d2.x - this.vec3d.x;
        double d1 = this.vec3d2.z - this.vec3d.z;
        double d2 = Math.sqrt(d0 * d0 + d1 * d1);
        if (d2 < 0.001) {
            this.modeLa = VoidTpCommand.Mode_la.ASCEND;
            this.intValue = -1;
            this.intValue2 = 3;
        } else {
            double d3 = Math.min(9.5, d2) / d2;
            Vec3d vec3dx = new Vec3d(this.vec3d.x + d0 * d3, this.doubleValue, this.vec3d.z + d1 * d3);
            if (mc.world.isChunkLoaded(ChunkSectionPos.getSectionCoord(vec3dx.x), ChunkSectionPos.getSectionCoord(vec3dx.z))) {
                this.priv_cbi(vec3dx);
                this.vec3d = vec3dx;
            }
        }
    }

    private static int priv_tbi(double var0) {
        return Math.max(1, (int)Math.ceil(var0 / 9.5));
    }

    private void priv_cbi(Vec3d var1) {
        this.flag2 = true;

        try {
            mc.player.networkHandler.sendPacket(new PositionAndOnGround(var1.x, var1.y, var1.z, false, false));
            mc.player.networkHandler.sendPacket(ClientTickEndC2SPacket.INSTANCE);
        } finally {
            this.flag2 = false;
        }
    }

    private Double priv_bbi() {
        for (double d0 = this.vec3d2.y; d0 <= this.doubleValue + 190.0; d0 = Math.floor(d0) + 1.0) {
            Vec3d vec3dx = new Vec3d(this.vec3d2.x, d0, this.vec3d2.z);
            if (mc.world.isSpaceEmpty(mc.player, mc.player.getDimensions(EntityPose.STANDING).getBoxAt(vec3dx))) {
                return d0;
            }
        }

        return null;
    }

    private void priv_abi(Vec3d var1, VoidTpCommand.Mode_la var2) {
        if (this.intValue-- <= 0) {
            int i = priv_tbi(Math.abs(var1.y - this.vec3d.y));

            for (int j = 1; j < i; j++) {
                this.priv_cbi(this.vec3d);
            }

            this.priv_cbi(var1);
            this.vec3d = var1;
            this.modeLa = var2;
            if (var2 != VoidTpCommand.Mode_la.IDLE) {
                this.intValue2 = 3;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.modeLa = VoidTpCommand.Mode_la.IDLE;
        this.flag = false;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_la {
        IDLE,
        DESCEND,
        TRAVEL,
        ASCEND;
    }
}
