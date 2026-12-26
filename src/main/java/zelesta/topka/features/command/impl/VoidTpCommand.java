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
    private static final double DOUBLE_VALUE_2 = 9.5;
    private static final int INT_VALUE_4 = 20;
    private static final double DOUBLE_VALUE_3 = 190.0;
    private static final int INT_VALUE_5 = 3;
    private VoidTpCommand.Mode_la idle = VoidTpCommand.Mode_la.IDLE;
    private boolean flag2;
    private boolean flag3;
    private Vec3d entityPos;
    private Vec3d entityPos2;
    private double doubleValue5;
    private int intValue4;
    private int intValue5;

    public VoidTpCommand() {
        super("voidtp", ".voidtp <x> <y> <z>", "Clips under the bedrock and travels to the target coordinates (requires /fly)");
        Client.eventHandler().subscribe(this);
    }

    @Override
    public void execute(String[] texts) {
        if (texts.length < 3) {
            ChatUtil.addChatMessage("§7Usage: §f.voidtp <x> <y> <z>");
        } else if (mc.player != null && mc.world != null) {
            double d0;
            double d1;
            double d2;
            try {
                d0 = Double.parseDouble(texts[0]);
                d1 = Double.parseDouble(texts[1]);
                d2 = Double.parseDouble(texts[2]);
            } catch (NumberFormatException numberFormatException) {
                ChatUtil.addChatMessage("§cError: invalid coordinates");
                return;
            }

            this.startTeleport(d0, d1, d2);
        } else {
            ChatUtil.addChatMessage("§cYou must be in a world");
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (this.flag2) {
            this.flag2 = false;
            ChatUtil.addChatMessage("§cThe server rolled back the teleport");
        }

        if (this.idle != VoidTpCommand.Mode_la.IDLE) {
            if (mc.player == null || mc.world == null) {
                this.idle = VoidTpCommand.Mode_la.IDLE;
                this.intValue5 = 0;
            } else if (this.intValue5 > 0) {
                this.intValue5--;
                mc.player.setPosition(this.entityPos);
                mc.player.setVelocity(Vec3d.ZERO);
                mc.player.fallDistance = 0.0;
            } else {
                switch (this.idle) {
                    case DESCEND:
                        this.sendSteps(new Vec3d(this.entityPos.x, this.doubleValue5, this.entityPos.z), VoidTpCommand.Mode_la.TRAVEL);
                        break;
                    case TRAVEL:
                        this.tickTravel();
                        break;
                    case ASCEND:
                        this.tickAscend();
                }

                mc.player.setPosition(this.entityPos);
                mc.player.setVelocity(Vec3d.ZERO);
                mc.player.fallDistance = 0.0;
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (this.idle != VoidTpCommand.Mode_la.IDLE) {
            if (!packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                this.idle = VoidTpCommand.Mode_la.IDLE;
                this.intValue5 = 0;
                this.flag2 = true;
            } else if (packetEvent.isSend() && !this.flag3 && (packetEvent.getPacket() instanceof PlayerMoveC2SPacket || packetEvent.getPacket() instanceof ClientTickEndC2SPacket)) {
                packetEvent.cancel();
            }
        }
    }

    private void startTeleport(double var1, double var3, double var5) {
        if (!mc.player.getAbilities().allowFlying) {
            ChatUtil.addChatMessage("§cYou need /fly for this teleport");
        } else {
            double d0 = (double)((float)mc.world.getBottomY() - mc.player.getDimensions(EntityPose.STANDING).height()) - 0.05;
            if (!(mc.player.getY() - d0 > 190.0) && !(var3 - d0 > 190.0)) {
                if (!mc.player.getAbilities().flying) {
                    mc.player.getAbilities().flying = true;
                    mc.player.sendAbilitiesUpdate();
                }

                this.entityPos = mc.player.getEntityPos();
                this.entityPos2 = new Vec3d(var1, var3, var5);
                this.doubleValue5 = d0;
                this.flag2 = false;
                this.intValue4 = stepCountFor(this.entityPos.y - this.doubleValue5) + 2;
                this.idle = VoidTpCommand.Mode_la.DESCEND;
            } else {
                ChatUtil.addChatMessage(String.format(Locale.ROOT, "§cToo high: clipping under the bedrock works up to Y=%.0f", d0 + 190.0));
            }
        }
    }

    private void tickAscend() {
        if (this.intValue4 < 0) {
            Double clearHeight = this.findClearHeight();
            if (clearHeight == null) {
                this.idle = VoidTpCommand.Mode_la.IDLE;
                ChatUtil.addChatMessage("§cNo free space above the target, specify a different Y");
                return;
            }

            this.entityPos2 = new Vec3d(this.entityPos2.x, clearHeight, this.entityPos2.z);
            this.intValue4 = stepCountFor(clearHeight - this.doubleValue5) + 2;
        }

        this.sendSteps(this.entityPos2, VoidTpCommand.Mode_la.IDLE);
        if (this.idle == VoidTpCommand.Mode_la.IDLE) {
            ChatUtil.addChatMessage(
                String.format(Locale.ROOT, "§aTeleported to X=%.2f, Y=%.2f, Z=%.2f", this.entityPos2.x, this.entityPos2.y, this.entityPos2.z)
            );
        }
    }

    private void tickTravel() {
        double deltaX = this.entityPos2.x - this.entityPos.x;
        double deltaZ = this.entityPos2.z - this.entityPos.z;
        double length = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        if (length < 0.001) {
            this.idle = VoidTpCommand.Mode_la.ASCEND;
            this.intValue4 = -1;
            this.intValue5 = 3;
        } else {
            double d3 = Math.min(9.5, length) / length;
            Vec3d entityPos = new Vec3d(this.entityPos.x + deltaX * d3, this.doubleValue5, this.entityPos.z + deltaZ * d3);
            if (mc.world.isChunkLoaded(ChunkSectionPos.getSectionCoord(entityPos.x), ChunkSectionPos.getSectionCoord(entityPos.z))) {
                this.sendPosition(entityPos);
                this.entityPos = entityPos;
            }
        }
    }

    private static int stepCountFor(double deltaY) {
        return Math.max(1, (int)Math.ceil(deltaY / 9.5));
    }

    private void sendPosition(Vec3d entityPos) {
        this.flag3 = true;

        try {
            mc.player.networkHandler.sendPacket(new PositionAndOnGround(entityPos.x, entityPos.y, entityPos.z, false, false));
            mc.player.networkHandler.sendPacket(ClientTickEndC2SPacket.INSTANCE);
        } finally {
            this.flag3 = false;
        }
    }

    private Double findClearHeight() {
        for (double y = this.entityPos2.y; y <= this.doubleValue5 + 190.0; y = Math.floor(y) + 1.0) {
            Vec3d vec = new Vec3d(this.entityPos2.x, y, this.entityPos2.z);
            if (mc.world.isSpaceEmpty(mc.player, mc.player.getDimensions(EntityPose.STANDING).getBoxAt(vec))) {
                return y;
            }
        }

        return null;
    }

    private void sendSteps(Vec3d entityPos, VoidTpCommand.Mode_la idle) {
        if (this.intValue4-- <= 0) {
            int i = stepCountFor(Math.abs(entityPos.y - this.entityPos.y));

            for (int j = 1; j < i; j++) {
                this.sendPosition(this.entityPos);
            }

            this.sendPosition(entityPos);
            this.entityPos = entityPos;
            this.idle = idle;
            if (idle != VoidTpCommand.Mode_la.IDLE) {
                this.intValue5 = 3;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.idle = VoidTpCommand.Mode_la.IDLE;
        this.flag2 = false;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_la {
        IDLE,
        DESCEND,
        TRAVEL,
        ASCEND;
    }
}
