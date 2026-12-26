package zelesta.topka.features.module.impl.combat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityPosition;
import net.minecraft.network.packet.s2c.play.EntityPositionSyncS2CPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.TrackedPosition;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EnterReconfigurationS2CPacket;
import net.minecraft.client.util.BufferAllocator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.engine.PreLaunch;
import zelesta.mixins.PlayerInteractEntityC2SPacketAccessor;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.BoxPipeline;

@ModuleInfo(
    name = "BackTrack",
    desc = "Delays target positions",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class BackTrack extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final Logger LOGGER_2 = LoggerFactory.getLogger("client/BackTrack");
    private static final float FLOAT_VALUE_8 = 400.0F;
    private static final long LONG_VALUE_8 = 2000L;
    private static final long LONG_VALUE_9 = 200L;
    private static final long LONG_VALUE_10 = 1500L;
    private static final double DOUBLE_VALUE_26 = 0.1;
    private static final double DOUBLE_VALUE_27 = 1.0E-4;
    private static final long LONG_VALUE_11 = 50L;
    private static final float FLOAT_VALUE_9 = 30000.0F;
    public final NumberSetting minRange = new NumberSetting(this, "Min range", 0.0F, 0.0F, 10.0F, 0.1F);
    public final NumberSetting maxRange = new NumberSetting(this, "Max range", 6.0F, 0.0F, 10.0F, 0.1F);
    public final NumberSetting delay = new NumberSetting(this, "Delay", 30000.0F, 0.0F, 30000.0F, 10.0F);
    public final BooleanSetting onlyWhenAhead = new BooleanSetting(this, "Only when ahead", false);
    public final ColorSetting boxColor = new ColorSetting(this, "Box color", -4806145);
    private final ArrayDeque<BackTrack.Data_mb> arrayDeque2 = new ArrayDeque<>();
    private final TrackedPosition trackedPosition2 = new TrackedPosition();
    private final BufferAllocator bufferAllocator2 = new BufferAllocator(16384);
    private volatile int id2 = -1;
    private volatile BackTrack.Data_ji dataJi;
    private volatile long longValue3;
    private volatile long longValue4;
    private volatile long longValue5;
    private volatile boolean flag26;
    private long lastTime8;
    private float floatValue;
    private Vec3d pos;

    public static BackTrack get() {
        return Modules.get(BackTrack.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (nativeModuleGate) {
            if (mc.player != null && mc.world != null) {
                AttackAura attackAura = AttackAura.get();
                if (attackAura != null && attackAura.isEnabled() && AttackAura.target != null) {
                    this.switchTarget(AttackAura.target);
                }

                this.releaseDelayedPackets();
            } else {
                this.clearState();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (nativeModuleGate) {
            ClientPlayerEntity player = mc.player;
            if (player != null && mc.world != null) {
                Packet packet = packetEvent.getPacket();
                if (packetEvent.isSend()) {
                    if (packet instanceof PlayerInteractEntityC2SPacket) {
                        this.switchTarget(mc.world.getEntityById(((PlayerInteractEntityC2SPacketAccessor)packet).getEntityId()));
                    }
                } else if (packet instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)packet).getEntityId() == player.getId()) {
                    packetEvent.cancel();
                } else if (!this.shouldFlushFor(packet, player)) {
                    long i = this.packetDelay(packet);
                    if (i != 0L && i > 0L) {
                        this.longValue4 = System.currentTimeMillis() + i;
                        this.flag26 = false;
                        boolean queued = false;
                        synchronized (this.arrayDeque2) {
                            if (!this.arrayDeque2.isEmpty()) {
                                this.arrayDeque2.addLast(new BackTrack.Data_mb(packet, System.currentTimeMillis()));
                                packetEvent.cancel();
                                queued = true;
                            }
                        }

                        if (queued) {
                            mc.execute(() -> this.releaseUntil(0L));
                        }

                        return;
                    }

                    synchronized (this.arrayDeque2) {
                        if (this.arrayDeque2.isEmpty() && !this.tryDelay(packet)) {
                            return;
                        }

                        Vec3d vec = this.trackedPositionFrom(packet, this.id2);
                        if (vec != null) {
                            this.trackedPosition2.setPos(vec);
                        }

                        this.arrayDeque2.addLast(new BackTrack.Data_mb(packet, System.currentTimeMillis()));
                    }

                    packetEvent.cancel();
                    return;
                }
            } else {
                this.clearState();
            }
        }
    }

    private long packetDelay(Packet<?> packet) {
        long i;
        if (!(packet instanceof PlayerPositionLookS2CPacket)
            && !(packet instanceof DisconnectS2CPacket)
            && !(packet instanceof GameJoinS2CPacket)
            && !(packet instanceof PlayerRespawnS2CPacket)
            && !(packet instanceof EnterReconfigurationS2CPacket)) {
            if (packet instanceof EntitiesDestroyS2CPacket && ((EntitiesDestroyS2CPacket)packet).getEntityIds().contains(this.id2)) {
                i = 200L;
            } else {
                i = 0L;
            }
        } else {
            i = 2000L;
        }

        return i;
    }

    private boolean isTrackable(Entity target) {
        boolean flagx;
        if (target instanceof PlayerEntity && target != mc.player && target.isAlive()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void releaseDelayedPackets() {
        this.updateRenderPosition();
        ArrayList<Packet<?>> toReplay = null;
        boolean flushAll = false;
        synchronized (this.arrayDeque2) {
            if (this.arrayDeque2.isEmpty()) {
                return;
            }

            long now = System.currentTimeMillis();
            boolean infiniteDelay = this.isMaxDelay();
            if (this.isOutOfRangeOrExpired(now) && (infiniteDelay || now - this.arrayDeque2.peekFirst().timestamp() < 1500L)) {
                if (!infiniteDelay) {
                    for (; !this.arrayDeque2.isEmpty(); toReplay.add(this.arrayDeque2.pollFirst().packet())) {
                        long age = now - this.arrayDeque2.peekFirst().timestamp();
                        if (age <= this.longValue5) {
                            break;
                        }

                        if (toReplay == null) {
                            toReplay = new ArrayList<>();
                        }
                    }
                }
            } else {
                this.flag26 = false;
                flushAll = true;
            }
        }

        if (flushAll) {
            this.releaseUntil(50L);
        } else if (toReplay != null) {
            for (Packet<?> packet : toReplay) {
                this.applyPacket(packet);
            }
        }
    }

    private Vec3d trackPosition(Packet<?> packet, BackTrack.Data_ji data) {
        Vec3d pos = this.trackedPosition2.getPos();
        this.trackedPosition2.setPos(data.trackedPosition());
        Vec3d vec = this.trackedPositionFrom(packet, data.id());
        this.trackedPosition2.setPos(pos);
        return vec;
    }

    private Vec3d trackedPositionFrom(Packet<?> packet, int id) {
        if (id != -1) {
            if (packet instanceof BundleS2CPacket) {
                Vec3d pos = this.trackedPosition2.getPos();
                Iterator iterator = ((BundleS2CPacket)packet).getPackets().iterator();
                Vec3d vec = null;

                while (iterator.hasNext()) {
                    Vec3d vec2 = this.trackedPositionFrom((Packet<?>)iterator.next(), id);
                    Vec3d vec3;
                    if (vec2 != null) {
                        this.trackedPosition2.setPos(vec2);
                        vec3 = vec2;
                    } else {
                        vec3 = vec;
                    }

                    vec = vec3;
                }

                this.trackedPosition2.setPos(pos);
                return vec;
            }

            if (packet instanceof EntityPositionS2CPacket && ((EntityPositionS2CPacket)packet).entityId() == id) {
                EntityPosition entityPosition = ((EntityPositionS2CPacket)packet).change();
                return entityPosition.position();
            }

            if (packet instanceof EntityPositionSyncS2CPacket && ((EntityPositionSyncS2CPacket)packet).id() == id) {
                EntityPosition entityPosition = ((EntityPositionSyncS2CPacket)packet).values();
                return entityPosition.position();
            }

            if (packet instanceof EntityS2CPacket && ((EntityS2CPacket)packet).id == id && ((EntityS2CPacket)packet).isPositionChanged()) {
                return this.trackedPosition2
                    .withDelta((long)((EntityS2CPacket)packet).getDeltaX(), (long)((EntityS2CPacket)packet).getDeltaY(), (long)((EntityS2CPacket)packet).getDeltaZ());
            }
        }

        return null;
    }

    private void applyPacket(Packet<?> packet) {
        if (packet != null && mc.getNetworkHandler() != null) {
            try {
                ((Packet)packet).apply(mc.getNetworkHandler());
            } catch (Throwable throwable) {
            }
        }
    }

    private static double squaredDistanceToBox(Vec3d vec, Box box) {
        return new Vec3d(
                MathHelper.clamp(vec.x, box.minX, box.maxX),
                MathHelper.clamp(vec.y, box.minY, box.maxY),
                MathHelper.clamp(vec.z, box.minZ, box.maxZ)
            )
            .squaredDistanceTo(vec);
    }

    private void updateRenderPosition() {
        Entity target;
        if (mc.world == null) {
            target = null;
        } else {
            target = mc.world.getEntityById(this.id2);
        }

        BackTrack.Data_ji data;
        if (!this.isTrackable(target)) {
            data = null;
        } else {
            data = new BackTrack.Data_ji(
                target.getId(), target.getBoundingBox(), target.getEntityPos(), target.getTrackedPosition().getPos(), mc.player.getEyePos()
            );
        }

        this.dataJi = data;
    }

    private boolean isMaxDelay() {
        float delay = this.delay.getValue();
        boolean flagx;
        if (!(delay > 30000.0F) && delay != 30000.0F) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private void clearState() {
        synchronized (this.arrayDeque2) {
            this.arrayDeque2.clear();
            this.id2 = -1;
            this.flag26 = false;
            this.dataJi = null;
            this.pos = null;
        }
    }

    private void releaseUntil(long var1) {
        ArrayList<Packet<?>> drained;
        synchronized (this.arrayDeque2) {
            if (this.arrayDeque2.isEmpty()) {
                drained = null;
            } else {
                drained = new ArrayList<>(this.arrayDeque2.size());

                while (!this.arrayDeque2.isEmpty()) {
                    drained.add(this.arrayDeque2.pollFirst().packet());
                }
            }

            this.longValue3 = (long)((ThreadLocalRandom.current().nextDouble() * 0.5 + 0.75) * (double)var1) + System.currentTimeMillis();
        }

        if (drained != null) {
            for (Packet<?> packet : drained) {
                this.applyPacket(packet);
            }
        }
    }

    private boolean shouldFlushFor(Packet<?> packet, ClientPlayerEntity player) {
        boolean flagx;
        if (!(packet instanceof PlaySoundS2CPacket)
            && !(packet instanceof PlaySoundFromEntityS2CPacket)
            && !(packet instanceof ParticleS2CPacket)
            && !(packet instanceof EntityAnimationS2CPacket)
            && !(packet instanceof GameMessageS2CPacket)
            && !(packet instanceof ChatMessageS2CPacket)
            && !(packet instanceof HealthUpdateS2CPacket)
            && (!(packet instanceof EntityTrackerUpdateS2CPacket) || ((EntityTrackerUpdateS2CPacket)packet).id() == player.getId())
            && (!(packet instanceof KeepAliveS2CPacket) || !this.isMaxDelay())
            && (!(packet instanceof EntityDamageS2CPacket) || ((EntityDamageS2CPacket)packet).entityId() == player.getId())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean isOutOfRangeOrExpired(long now) {
        BackTrack.Data_ji data = this.dataJi;
        if (data != null) {
            long i = this.longValue4;
            if ((now == i || now > i) && !mc.player.isDead()) {
                double d0 = squaredDistanceToBox(
                    data.eye(),
                    data.box().offset(this.trackedPosition2.getPos().subtract(data.entityPosition()))
                );
                if (this.isInRange(d0)) {
                    boolean flagx;
                    if (this.onlyWhenAhead.getValue() && !(d0 > squaredDistanceToBox(data.eye(), data.box()) + 1.0E-4)) {
                        flagx = false;
                    } else {
                        flagx = true;
                    }

                    return flagx;
                }
            }
        }

        return false;
    }

    private boolean hasDelayedPackets() {
        synchronized (this.arrayDeque2) {
            return !this.arrayDeque2.isEmpty();
        }
    }

    private boolean isInRange(double var1) {
        float minRange = this.minRange.getValue();
        float maxRange = this.maxRange.getValue();
        boolean flagx;
        if ((var1 > (double)minRange * (double)minRange || var1 == (double)minRange * (double)minRange)
            && !(var1 > (double)maxRange * (double)maxRange)
            && (var1 == (double)maxRange * (double)maxRange || (double)maxRange * (double)maxRange > var1)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private boolean tryDelay(Packet<?> packet) {
        BackTrack.Data_ji data = this.dataJi;
        long now = System.currentTimeMillis();
        if (this.flag26 && data != null) {
            long j = this.longValue3;
            if (now == j || now > j) {
                long k = this.longValue4;
                if (now == k || now > k) {
                    float delay = this.delay.getValue();
                    if (delay > 0.0F || delay != 0.0F && !(0.0F > delay)) {
                        if (this.onlyWhenAhead.getValue()) {
                            Vec3d vec = this.trackPosition(packet, data);
                            if (vec == null) {
                                return false;
                            }

                            double d0 = squaredDistanceToBox(
                                data.eye(), data.box().offset(vec.subtract(data.entityPosition()))
                            );
                            if (!this.isInRange(d0)) {
                                return false;
                            }

                            double d1 = squaredDistanceToBox(data.eye(), data.box());
                            if (!(d0 > d1 + 1.0E-4) && (d0 == d1 + 1.0E-4 || d1 + 1.0E-4 > d0)) {
                                return false;
                            }
                        }

                        this.trackedPosition2.setPos(data.trackedPosition());
                        float delay2 = this.delay.getValue();
                        double d2 = ThreadLocalRandom.current().nextDouble();
                        this.longValue5 = (long)(((d2 * 2.0 - 1.0) * 0.1 + 1.0) * (double)delay2);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void switchTarget(Entity target) {
        if (this.isTrackable(target) && target.getId() != this.id2) {
            if (this.hasDelayedPackets()) {
                mc.execute(() -> this.releaseUntil(0L));
            }

            this.id2 = target.getId();
            this.flag26 = false;
            this.updateRenderPosition();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.clearState();
        this.floatValue = 0.0F;
    }

    public boolean isHoldingTarget() {
        return this.hasDelayedPackets();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            this.releaseDelayedPackets();
            long now = System.nanoTime();
            float clamped = this.lastTime8 > 0L ? (float)(now - this.lastTime8) / 1.0E9F : 0.016F;
            this.lastTime8 = now;
            clamped = Math.clamp(clamped, 0.001F, 0.05F);
            BackTrack.Data_ji data = this.dataJi;
            boolean flagx = this.hasDelayedPackets() && data != null;
            float f1 = flagx ? 1.0F : 0.0F;
            float f2 = flagx ? 20.0F : 14.0F;
            this.floatValue = this.floatValue + (f1 - this.floatValue) * Math.min(1.0F, clamped * f2);
            if (!(this.floatValue <= 0.002F) && data != null) {
                float clamped2 = MathHelper.clamp(this.floatValue, 0.0F, 1.0F);
                float f4 = clamped2 * clamped2 * (3.0F - 2.0F * clamped2);
                Vec3d pos = this.trackedPosition2.getPos();
                if (this.pos == null) {
                    this.pos = pos;
                } else {
                    this.pos = this.pos.lerp(pos, 1.0 - Math.exp(-32.0 * (double)clamped));
                }

                Box box = data.box().offset(this.pos.subtract(data.entityPosition()));
                if (!(box.squaredMagnitude(mc.player.getEntityPos()) > 400.0)) {
                    float f5 = 0.94F + 0.06F * f4;
                    if (f5 < 0.999F) {
                        Vec3d center = box.getCenter();
                        box = new Box(
                            center.x + (box.minX - center.x) * (double)f5,
                            center.y + (box.minY - center.y) * (double)f5,
                            center.z + (box.minZ - center.z) * (double)f5,
                            center.x + (box.maxX - center.x) * (double)f5,
                            center.y + (box.maxY - center.y) * (double)f5,
                            center.z + (box.maxZ - center.z) * (double)f5
                        );
                    }

                    int alpha = (int)(55.0F * f4);
                    int smokeAlpha = (int)(225.0F * f4);
                    if (alpha > 0 || smokeAlpha > 0) {
                        BoxPipeline.draw(renderEvent, this.bufferAllocator2, box, this.boxColor.getValue(), true, true, true, 0.45F, 1.6F * f4, alpha, smokeAlpha);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (mc.player != null && mc.world != null) {
            this.switchTarget(attackEvent.getTarget());
            if (attackEvent.getTarget().getId() == this.id2) {
                this.flag26 = true;
            }
        }
    }

    @Override
    public void onDisable() {
        this.releaseUntil(0L);
        this.clearState();
        this.floatValue = 0.0F;
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.clearState();
        this.floatValue = 0.0F;
        this.lastTime8 = 0L;
    }

    static {
        PreLaunch.confirmNativeTrust(BackTrack.class);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ji(int id, Box box, Vec3d entityPosition, Vec3d trackedPosition, Vec3d eye) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_mb(Packet<?> packet, long timestamp) {
    }
}
