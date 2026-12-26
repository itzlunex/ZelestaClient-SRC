package zelesta.topka.features.module.impl.combat;

import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.BabyMod;
import zelesta.topka.features.module.impl.render.Ghosted;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.BoxPipeline;
import zelesta.topka.other.utils.render.GlowScene;

@ModuleInfo(
    name = "FakeLag",
    desc = "Delays outgoing packets",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class FakeLag extends Module {
    private static final long LONG_VALUE_12 = 2000L;
    private static final long LONG_VALUE_13 = 500L;
    private static final long LONG_VALUE_14 = 60L;
    private static final double DOUBLE_VALUE_34 = 10.0;
    private static final double DOUBLE_VALUE_35 = 6.0;
    private static final int INT_VALUE_30 = 12;
    private static final long LONG_VALUE_15 = 60L;
    private static final float FLOAT_VALUE_10 = 0.45F;
    private static final float FLOAT_VALUE_11 = 1.8F;
    public final NumberSetting minDelay = new NumberSetting(this, "Min delay", 200.0F, 0.0F, 1000.0F, 10.0F);
    public final NumberSetting maxDelay = new NumberSetting(this, "Max delay", 400.0F, 0.0F, 1000.0F, 10.0F);
    public final NumberSetting damageHold = new NumberSetting(this, "Damage hold", 120.0F, 0.0F, 1000.0F, 10.0F);
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Smart", "Classic");
    public final ModeSetting activeWhen = new ModeSetting(this, "Active when", "Near player", "Always", "Dynamic").setVisible(() -> this.mode.is("Smart"));
    public final ModeSetting renderMode = new ModeSetting(this, "Render", "Ghost", "Box");
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    public final ColorSetting color = new ColorSetting(this, "Color", -4806145);
    private final Queue<Packet<?>> queue3 = new ConcurrentLinkedQueue<>();
    private final BufferAllocator bufferAllocator4 = new BufferAllocator(16384);
    private volatile long longValue6;
    private volatile long longValue7;
    private long longValue8;
    private long lastTime9;
    private long randomDelay;
    private boolean flag30;
    private long longValue9;
    private int intValue18;
    private Vec3d zero2 = Vec3d.ZERO;
    private float[] floatValues;
    private long lastTime10;
    private float floatValue2;
    private Vec3d zero3;

    private boolean hasQueuedPackets() {
        boolean flagx;
        if (this.queue3.isEmpty()) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    public static FakeLag get() {
        return Modules.get(FakeLag.class);
    }

    private boolean isInCooldown() {
        long now = System.currentTimeMillis();
        long j = this.longValue7;
        boolean flagx;
        if (now != j && now <= j) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private long holdTimeFor(Packet<?> packet) {
        long damageHold = this.damageHold.getValue().longValue();
        long damageHold2;
        if (packet instanceof PlayerPositionLookS2CPacket || packet instanceof GameJoinS2CPacket || packet instanceof PlayerRespawnS2CPacket) {
            damageHold2 = 2000L;
        } else if (!(packet instanceof ExplosionS2CPacket) && !(packet instanceof HealthUpdateS2CPacket)) {
            if (mc.player != null) {
                if (packet instanceof EntityDamageS2CPacket && ((EntityDamageS2CPacket)packet).entityId() == mc.player.getId()) {
                    return damageHold;
                }

                if (packet instanceof EntityVelocityUpdateS2CPacket
                    && ((EntityVelocityUpdateS2CPacket)packet).getEntityId() == mc.player.getId()
                    && !((EntityVelocityUpdateS2CPacket)packet).getVelocity().equals(Vec3d.ZERO)) {
                    return damageHold;
                }
            }

            damageHold2 = 0L;
        } else {
            damageHold2 = damageHold;
        }

        return damageHold2;
    }

    private boolean isHoldExpired() {
        long randomDelay = this.randomDelay;
        if (randomDelay != 0L && randomDelay > 0L) {
            long now = System.currentTimeMillis();
            long k = this.longValue8;
            if ((now == k || now > k) && !this.canLag()) {
                return true;
            }
        }

        return false;
    }

    private boolean canLag() {
        if (!mc.player.isUsingItem() && !mc.player.isDead()) {
            long now = System.currentTimeMillis();
            long j = this.longValue6;
            if ((now == j || now > j)
                && (!mc.player.isGliding() && !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA) || this.isInCooldown())
                && this.isActive()) {
                return false;
            }
        }

        return true;
    }

    private boolean isEnemyInRange() {
        PlayerEntity player = this.nearestEnemy(6.0);
        boolean flag1;
        if (player != null) {
            Vec3d entityPos = player.getEntityPos();
            Box box = mc.player.getDimensions(mc.player.getPose()).getBoxAt(this.zero2);
            double distance = entityPos.distanceTo(this.zero2);
            double distance2 = entityPos.distanceTo(mc.player.getEntityPos());
            boolean flagx;
            if ((distance > distance2 || distance == distance2) && !player.getBoundingBox().intersects(box)) {
                flagx = true;
            } else {
                flagx = false;
            }

            flag1 = flagx;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private boolean isEnemyNearby() {
        boolean flagx;
        if (this.nearestEnemy(10.0) == null) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private void releasePackets() {
        if (mc.player != null) {
            boolean flagx;
            if (this.queue3.isEmpty()) {
                flagx = false;
            } else {
                flagx = true;
            }

            this.flushQueue();
            this.randomDelay = this.randomDelay();
            if (flagx) {
                this.longValue8 = System.currentTimeMillis() + (long)((ThreadLocalRandom.current().nextDouble() + 0.5) * 60.0);
            }
        } else {
            this.queue3.clear();
        }
    }

    private PlayerEntity nearestEnemy(double var1) {
        Iterator iterator = mc.world.getPlayers().iterator();
        double d0 = var1 * var1;
        Object object = null;

        while (iterator.hasNext()) {
            Object object2 = iterator.next();
            double d1;
            Object object3;
            if (object2 == mc.player) {
                d1 = d0;
                object3 = object;
            } else if (!((PlayerEntity)object2).isAlive()) {
                d1 = d0;
                object3 = object;
            } else if (Client.get().friendManager().isFriend(((PlayerEntity)object2).getName().getString())) {
                d1 = d0;
                object3 = object;
            } else {
                double x = ((PlayerEntity)object2).getX();
                double x2 = mc.player.getX();
                double z = ((PlayerEntity)object2).getZ();
                double z2 = mc.player.getZ();
                double d6;
                Object object4;
                if (!((x - x2) * (x - x2) + (z - z2) * (z - z2) > d0)) {
                    if ((x - x2) * (x - x2) + (z - z2) * (z - z2) != d0 && !(d0 > (x - x2) * (x - x2) + (z - z2) * (z - z2))) {
                        d6 = d0;
                        object4 = object;
                    } else {
                        d6 = (x - x2) * (x - x2) + (z - z2) * (z - z2);
                        object4 = object2;
                    }
                } else {
                    d6 = d0;
                    object4 = object;
                }

                d1 = d6;
                object3 = object4;
            }

            d0 = d1;
            object = object3;
        }

        return (PlayerEntity)object;
    }

    private boolean isInteractionPacket(Packet<?> packet) {
        boolean flagx;
        if (!(packet instanceof PlayerInteractBlockC2SPacket)
            && !(packet instanceof PlayerInteractItemC2SPacket)
            && !(packet instanceof PlayerActionC2SPacket)
            && !(packet instanceof ClickSlotC2SPacket)
            && !(packet instanceof ClientStatusC2SPacket)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private long randomDelay() {
        float minDelay = this.minDelay.getValue();
        return (long)((double)(Math.max(minDelay, this.maxDelay.getValue()) - minDelay) * ThreadLocalRandom.current().nextDouble() + (double)minDelay);
    }

    private boolean isActive() {
        String activeWhen = this.activeWhen.getValue();
        int i = activeWhen.hashCode();
        int j;
        if (i != -505546721) {
            if (i == 1964277295 && activeWhen.equals("Always")) {
                j = 0;
            } else {
                j = -1;
            }
        } else {
            j = !activeWhen.equals("Dynamic") ? -1 : 1;
        }

        boolean isEnemyNearby;
        if (j != 0) {
            boolean isEnemyNearby2;
            if (j != 1) {
                isEnemyNearby2 = this.isEnemyNearby();
            } else {
                isEnemyNearby2 = this.isEnemyInRange();
            }

            isEnemyNearby = isEnemyNearby2;
        } else {
            isEnemyNearby = true;
        }

        return isEnemyNearby;
    }

    private void flushQueue() {
        this.flag30 = true;

        while (true) {
            Object packet = this.queue3.poll();
            if (packet == null) {
                this.flag30 = false;
                this.floatValues = null;
                this.intValue18 = 0;
                return;
            }

            mc.player.networkHandler.sendPacket((Packet)packet);
            this.trackServerPosition((Packet<?>)packet);
        }
    }

    private void trackServerPosition(Packet<?> packet) {
        if (packet instanceof PlayerMoveC2SPacket && ((PlayerMoveC2SPacket)packet).changesPosition()) {
            this.zero2 = new Vec3d(
                ((PlayerMoveC2SPacket)packet).getX(this.zero2.x),
                ((PlayerMoveC2SPacket)packet).getY(this.zero2.y),
                ((PlayerMoveC2SPacket)packet).getZ(this.zero2.z)
            );
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player == null || mc.world == null) {
            this.queue3.clear();
        } else if (!this.queue3.isEmpty()) {
            if (!this.mode.is("Classic")) {
                if (!this.canLag()) {
                    if (this.isInCooldown()) {
                        return;
                    }

                    long now = System.currentTimeMillis();
                    long lastTime = this.lastTime9;
                    long randomDelay = this.randomDelay;
                    if (now - lastTime != randomDelay && now - lastTime <= randomDelay) {
                        return;
                    }
                }

                this.releasePackets();
            } else {
                if (!mc.player.isDead()) {
                    long now = System.currentTimeMillis();
                    long lastTime = this.lastTime9;
                    long randomDelay = this.randomDelay;
                    if (now - lastTime != randomDelay && now - lastTime <= randomDelay) {
                        return;
                    }
                }

                this.releasePackets();
            }
        }
    }

    private void onReceivedPacket(Packet<?> packet) {
        if (!(packet instanceof PlayerPositionLookS2CPacket) && !(packet instanceof PlayerRespawnS2CPacket)) {
            if (packet instanceof ExplosionS2CPacket
                || mc.player != null && packet instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)packet).getEntityId() == mc.player.getId()) {
                mc.execute(this::releasePackets);
            }
        } else {
            this.longValue6 = System.currentTimeMillis() + 500L;
            mc.execute(() -> {
                this.queue3.removeIf(packet2 -> !(packet2 instanceof KeepAliveC2SPacket) && !(packet2 instanceof CommonPongC2SPacket));
                this.releasePackets();
            });
        }
    }

    private void startHold(Packet<?> packet) {
        if (!this.mode.is("Classic")) {
            long i = this.holdTimeFor(packet);
            if (i != 0L && i > 0L) {
                this.longValue6 = i + System.currentTimeMillis();
                mc.execute(this::releasePackets);
            }
        } else {
            this.onReceivedPacket(packet);
        }
    }

    private void queuePacket(PacketEvent packetEvent, Packet<?> packet) {
        if (!(packet instanceof TeleportConfirmC2SPacket) && !isFlushTrigger(packet)) {
            long now = System.currentTimeMillis();
            long j = this.longValue6;
            if ((now == j || now > j) && !mc.player.isDead()) {
                packetEvent.cancel();
                if (this.queue3.isEmpty()) {
                    this.lastTime9 = System.currentTimeMillis();
                    this.floatValues = Ghosted.poseOrNeutral(mc.player);
                }

                this.queue3.add(packet);
                return;
            }
        } else {
            this.releasePackets();
        }

        this.trackServerPosition(packet);
    }

    private static boolean isFlushTrigger(Packet<?> packet) {
        boolean flagx;
        if (!(packet instanceof PlayerInteractEntityC2SPacket)
            && !(packet instanceof UpdateSelectedSlotC2SPacket)
            && !(packet instanceof HandSwingC2SPacket)
            && !(packet instanceof PlayerInteractBlockC2SPacket)
            && !(packet instanceof PlayerInteractItemC2SPacket)
            && !(packet instanceof ClickSlotC2SPacket)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!this.flag30) {
            Packet packet = packetEvent.getPacket();
            if (packetEvent.isSend()) {
                if (mc.player != null && mc.world != null) {
                    if (mc.isOnThread()) {
                        if (!this.mode.is("Classic")) {
                            if (!this.shouldFlushFor(packet)) {
                                this.trackServerPosition(packet);
                            } else {
                                packetEvent.cancel();
                                if (this.queue3.isEmpty()) {
                                    this.lastTime9 = System.currentTimeMillis();
                                    this.floatValues = Ghosted.poseOrNeutral(mc.player);
                                }

                                if (packet instanceof PlayerMoveC2SPacket) {
                                    this.intValue18++;
                                }

                                this.queue3.add(packet);
                            }
                        } else {
                            this.queuePacket(packetEvent, packet);
                        }
                    } else if (!this.queue3.isEmpty()) {
                        packetEvent.cancel();
                        this.queue3.add(packet);
                    }
                }
            } else {
                this.startHold(packet);
            }
        }
    }

    public void requestPeekHold(long var1) {
        this.longValue7 = System.currentTimeMillis() + var1;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.queue3.clear();
        this.floatValue2 = 0.0F;
        this.zero3 = null;
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null) {
            long now = System.nanoTime();
            float clamped = this.lastTime10 > 0L ? (float)(now - this.lastTime10) / 1.0E9F : 0.016F;
            this.lastTime10 = now;
            clamped = Math.clamp(clamped, 0.001F, 0.05F);
            boolean flagx = this.hasQueuedPackets() && this.zero2 != null && this.zero2 != Vec3d.ZERO;
            float f1 = flagx ? 1.0F : 0.0F;
            float f2 = flagx ? 20.0F : 14.0F;
            this.floatValue2 = this.floatValue2 + (f1 - this.floatValue2) * Math.min(1.0F, clamped * f2);
            if (!(this.floatValue2 <= 0.002F)) {
                float clamped2 = Math.clamp(this.floatValue2, 0.0F, 1.0F);
                float f4 = clamped2 * clamped2 * (3.0F - 2.0F * clamped2);
                if (this.zero3 != null && this.zero3 != Vec3d.ZERO) {
                    if (this.zero2 != null && this.zero2 != Vec3d.ZERO) {
                        double d0 = 1.0 - Math.exp(-32.0 * (double)clamped);
                        this.zero3 = this.zero3.lerp(this.zero2, d0);
                    }
                } else {
                    this.zero3 = this.zero2 != null && this.zero2 != Vec3d.ZERO ? this.zero2 : mc.player.getEntityPos();
                }

                boolean flag2 = this.renderMode.is("Ghost");
                boolean flag1 = this.renderMode.is("Box");
                int color = this.color.getValue();
                if (flag2) {
                    Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                    MatrixStack matrixStack = renderEvent.getMatrixStack();
                    Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator4);
                    GlowScene glowScene = null;
                    if (this.glow.getValue()) {
                        glowScene = GlowScene.getInstance();
                        glowScene.captureBefore();
                    }

                    int alpha = (int)(180.0F * f4);
                    if (alpha > 0) {
                        float[] afloat = this.floatValues != null ? this.floatValues : Ghosted.poseOrNeutral(mc.player);
                        Ghosted.drawPose(matrixStack, consumers, cameraPos, this.zero3, afloat, BabyMod.scaleFor(true), color, alpha, true, true);
                        consumers.draw();
                        if (glowScene != null) {
                            glowScene.finishSolid(color, 0.45F, 1.8F * f4, 1.2F, 1.0F);
                        }
                    }
                }

                if (flag1) {
                    float f5 = 0.94F + 0.06F * f4;
                    float f6 = mc.player.getWidth() * 0.5F * f5;
                    float f7 = mc.player.getHeight() * f5;
                    Box box = new Box(
                        this.zero3.x - (double)f6,
                        this.zero3.y,
                        this.zero3.z - (double)f6,
                        this.zero3.x + (double)f6,
                        this.zero3.y + (double)f7,
                        this.zero3.z + (double)f6
                    );
                    int alpha = (int)(60.0F * f4);
                    int smokeAlpha = (int)(210.0F * f4);
                    if (alpha > 0 || smokeAlpha > 0) {
                        BoxPipeline.draw(renderEvent, this.bufferAllocator4, box, color, true, true, this.glow.getValue(), 0.45F, 1.8F * f4, alpha, smokeAlpha);
                    }
                }
            }
        }
    }

    private boolean shouldFlushFor(Packet<?> packet) {
        if (!this.isInCooldown()) {
            long now = System.currentTimeMillis();
            if (packet instanceof PlayerInteractEntityC2SPacket) {
                this.flushQueue();
                this.longValue9 = now + 60L;
                return false;
            }

            long j = this.longValue9;
            if (now != j && now <= j) {
                return false;
            }
        }

        if (!(packet instanceof TeleportConfirmC2SPacket) && !this.isInteractionPacket(packet) && !this.canLag()) {
            int k = this.intValue18;
            if (k < 12) {
                boolean flagx;
                if (this.queue3.isEmpty() && !this.isHoldExpired()) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                return flagx;
            }
        }

        this.releasePackets();
        return false;
    }

    @Override
    public void onDisable() {
        this.releasePackets();
        this.floatValue2 = 0.0F;
        this.zero3 = null;
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.queue3.clear();
        this.intValue18 = 0;
        this.randomDelay = this.randomDelay();
        this.floatValue2 = 0.0F;
        this.lastTime10 = 0L;
        if (mc.player != null) {
            this.zero2 = mc.player.getEntityPos();
            this.zero3 = this.zero2;
        }
    }
}
