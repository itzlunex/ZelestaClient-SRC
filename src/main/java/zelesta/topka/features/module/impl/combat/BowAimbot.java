package zelesta.topka.features.module.impl.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.Item;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.TridentItem;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.math.GcdUtil;

@ModuleInfo(
    name = "Bow Aimbot",
    desc = "Aims bows & tridents",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class BowAimbot extends Module {
    public BooleanSetting onlyWhenUsing = new BooleanSetting(this, "Only while charging", true);
    public BooleanSetting playersSet = new BooleanSetting(this, "Attack players", true);
    public BooleanSetting mobsSet = new BooleanSetting(this, "Attack mobs", false);
    public BooleanSetting friendsSet = new BooleanSetting(this, "Attack friends", false);
    public NumberSetting range = new NumberSetting(this, "Range", 30.0F, 5.0F, 80.0F, 1.0F);
    public NumberSetting smoothH = new NumberSetting(this, "Horizontal smoothness", 0.15F, 0.01F, 1.0F, 0.01F);
    public NumberSetting smoothV = new NumberSetting(this, "Vertical smoothness", 0.15F, 0.01F, 1.0F, 0.01F);
    public NumberSetting predictMult = new NumberSetting(this, "Prediction strength", 1.0F, 0.0F, 2.0F, 0.05F);
    public BooleanSetting wallCheck = new BooleanSetting(this, "Wall check", true);
    private final Map<UUID, Vec3d[]> map8 = new HashMap<>();
    private LivingEntity entity;

    private boolean isValidTarget(LivingEntity entity) {
        if (entity instanceof ClientPlayerEntity) {
            return false;
        } else if (!entity.isAlive() || entity.isInvulnerable()) {
            return false;
        } else if (entity instanceof ArmorStandEntity) {
            return false;
        } else if (entity.squaredDistanceTo(mc.player) > (double)(this.range.getValue() * this.range.getValue())) {
            return false;
        } else if (this.wallCheck.getValue() && !mc.player.canSee(entity)) {
            return false;
        } else {
            if (entity instanceof PlayerEntity player) {
                if (!this.playersSet.getValue()) {
                    return false;
                }

                if (player.isCreative() || player.isSpectator()) {
                    return false;
                }

                if (!this.friendsSet.getValue() && Client.get().friendManager().isFriend(player.getName().getString())) {
                    return false;
                }
            } else {
                if (!(entity instanceof Monster) && !(entity instanceof SlimeEntity) && !(entity instanceof AnimalEntity)) {
                    return false;
                }

                if (!this.mobsSet.getValue()) {
                    return false;
                }
            }

            return true;
        }
    }

    private boolean isHoldingBow() {
        if (mc.player == null) {
            return false;
        } else {
            Item item = mc.player.getMainHandStack().getItem();
            if (item instanceof SnowballItem || item instanceof EggItem) {
                return true;
            } else if (!mc.player.isUsingItem()) {
                return false;
            } else {
                Item item2 = mc.player.getActiveItem().getItem();
                return item2 instanceof BowItem || item2 instanceof CrossbowItem || item2 instanceof TridentItem;
            }
        }
    }

    private float projectileSpeed() {
        if (mc.player == null) {
            return 0.0F;
        } else {
            Item item = mc.player.isUsingItem() ? mc.player.getActiveItem().getItem() : mc.player.getMainHandStack().getItem();
            int itemUseTime = mc.player.getItemUseTime();
            if (item instanceof BowItem) {
                float f = (float)itemUseTime / 20.0F;
                f = (f * f + f * 2.0F) / 3.0F;
                f = Math.min(f, 1.0F);
                return Math.max(f, 0.2F) * 3.0F;
            } else if (item instanceof CrossbowItem) {
                return 3.15F;
            } else if (item instanceof TridentItem) {
                return 2.5F;
            } else {
                return !(item instanceof SnowballItem) && !(item instanceof EggItem) ? 0.0F : 1.5F;
            }
        }
    }

    private void updateTarget() {
        LivingEntity entity = null;
        double maxValue = Double.MAX_VALUE;
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d rotationVec = mc.player.getRotationVec(1.0F).normalize();

        for (Entity entity2 : mc.world.getEntities()) {
            if (entity2 instanceof LivingEntity) {
                LivingEntity entity3 = (LivingEntity)entity2;
                if (this.isValidTarget(entity3)) {
                    Vec3d vec = entity3.getEntityPos().add(0.0, (double)entity3.getHeight() * 0.2, 0.0);
                    double angle = Math.acos(MathHelper.clamp(rotationVec.dotProduct(vec.subtract(eyePos).normalize()), -1.0, 1.0));
                    if (angle < maxValue) {
                        maxValue = angle;
                        entity = entity3;
                    }
                }
            }
        }

        this.entity = entity;
    }

    private int ticksToTravel(double var1, double var3, float projectileSpeed, double var6, double length) {
        double cos = Math.cos(var6);
        double sin = Math.sin(var6);
        double d2 = var1 * cos * (double)projectileSpeed;
        double d3 = sin * (double)projectileSpeed;
        double d4 = var3 * cos * (double)projectileSpeed;
        double d5 = 0.0;
        double d6 = 0.0;

        for (int i = 1; i <= 120; i++) {
            d5 += d2;
            d6 += d4;
            d3 -= 0.05;
            d2 *= 0.99;
            d3 *= 0.99;
            d4 *= 0.99;
            if (Math.sqrt(d5 * d5 + d6 * d6) >= length) {
                return i;
            }
        }

        return 40;
    }

    private Vec3d observedVelocity(LivingEntity entity) {
        Vec3d[] vecs = this.map8.get(entity.getUuid());
        return vecs == null ? entity.getVelocity() : vecs[0].subtract(vecs[2]).multiply(0.5);
    }

    private double heightError(double y, double var3, double var5, float projectileSpeed, double var8, double length) {
        double cos = Math.cos(var8);
        double sin = Math.sin(var8);
        double d2 = var3 * cos * (double)projectileSpeed;
        double d3 = sin * (double)projectileSpeed;
        double d4 = var5 * cos * (double)projectileSpeed;
        double d5 = 0.0;
        double y2 = y;
        double d7 = 0.0;
        double length2 = 0.0;

        for (int i = 0; i < 120; i++) {
            double d9 = d5 + d2;
            double y3 = y2 + d3;
            double d11 = d7 + d4;
            d3 -= 0.05;
            d2 *= 0.99;
            d3 *= 0.99;
            d4 *= 0.99;
            double length3 = Math.sqrt(d9 * d9 + d11 * d11);
            if (length3 >= length) {
                double d13 = length2 < length3 ? (length - length2) / (length3 - length2) : 1.0;
                return y2 + (y3 - y2) * d13;
            }

            d5 = d9;
            y2 = y3;
            d7 = d11;
            length2 = length3;
            if (d3 < -3.0 && length3 < length3 + 0.01) {
                break;
            }
        }

        return Double.MIN_VALUE;
    }

    private Vec3d compensateOwnMotion(Vec3d eyePos, Vec3d vec, float projectileSpeed) {
        BowAimbot.Inner_qc inner = this.solveTrajectory(eyePos, vec, projectileSpeed);
        if (inner == null) {
            return vec;
        } else {
            int ticks = inner.ticks;
            double d0 = ticks > 0 ? (1.0 - Math.pow(0.99, (double)ticks)) / 0.01 : 0.0;
            Vec3d velocity = mc.player.getVelocity();
            double d1 = velocity.x * d0;
            double d2 = mc.player.isOnGround() ? 0.0 : velocity.y * d0;
            double d3 = velocity.z * d0;
            return vec.subtract(d1, d2, d3);
        }
    }

    private float yawTo(Vec3d eyePos, Vec3d vec) {
        return (float)Math.toDegrees(Math.atan2(-(vec.x - eyePos.x), vec.z - eyePos.z));
    }

    private Vec3d predictTarget(Vec3d eyePos, Vec3d vec, Vec3d vec2, float projectileSpeed) {
        Vec3d vec3 = vec;
        float predictMult = this.predictMult.getValue();

        for (int i = 0; i < 10; i++) {
            BowAimbot.Inner_qc inner = this.solveTrajectory(eyePos, vec3, projectileSpeed);
            if (inner == null) {
                break;
            }

            Vec3d vec4 = vec.add(vec2.multiply((double)((float)inner.ticks * predictMult)));
            if (vec4.squaredDistanceTo(vec3) < 0.001) {
                break;
            }

            vec3 = vec4;
        }

        return vec3;
    }

    private BowAimbot.Inner_qc solveTrajectory(Vec3d eyePos, Vec3d vec, float projectileSpeed) {
        double deltaX = vec.x - eyePos.x;
        double deltaY = vec.y - eyePos.y;
        double deltaZ = vec.z - eyePos.z;
        double length = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        double d4 = length > 0.001 ? deltaX / length : 0.0;
        double d5 = length > 0.001 ? deltaZ / length : 1.0;
        if (length < 0.3) {
            float pitch = deltaY > 0.0 ? -89.0F : 89.0F;
            return new BowAimbot.Inner_qc(pitch, 5);
        } else {
            double d6 = -1.5607963267948965;
            double d7 = 1.5607963267948965;
            if (this.heightError(eyePos.y, d4, d5, projectileSpeed, Math.toRadians(75.0), length) == Double.MIN_VALUE) {
                return null;
            } else {
                for (int i = 0; i < 40; i++) {
                    double d8 = (d6 + d7) * 0.5;
                    double d10 = this.heightError(eyePos.y, d4, d5, projectileSpeed, d8, length);
                    if (d10 == Double.MIN_VALUE) {
                        d6 = d8;
                    } else if (d10 < vec.y) {
                        d6 = d8;
                    } else {
                        d7 = d8;
                    }
                }

                double d11 = (d6 + d7) * 0.5;
                double d9 = this.heightError(eyePos.y, d4, d5, projectileSpeed, d11, length);
                if (d9 != Double.MIN_VALUE && !(Math.abs(d9 - vec.y) > 2.0)) {
                    float clamped = MathHelper.clamp((float)(-Math.toDegrees(d11)), -90.0F, 90.0F);
                    int ticks = this.ticksToTravel(d4, d5, projectileSpeed, d11, length);
                    return new BowAimbot.Inner_qc(clamped, ticks);
                } else {
                    return null;
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            if (mc.player.age % 200 == 0) {
                this.map8.keySet().removeIf(uuid -> mc.world.getEntity(uuid) == null);
            }

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity && !(entity instanceof ClientPlayerEntity)) {
                    UUID uuid = entity.getUuid();
                    Vec3d entityPos = entity.getEntityPos();
                    Vec3d[] ifAbsent = this.map8.computeIfAbsent(uuid, uuid2 -> new Vec3d[]{entityPos, entityPos, entityPos});
                    ifAbsent[2] = ifAbsent[1];
                    ifAbsent[1] = ifAbsent[0];
                    ifAbsent[0] = entityPos;
                }
            }

            if (this.onlyWhenUsing.getValue() && !this.isHoldingBow()) {
                this.entity = null;
            } else if (this.entity == null || !this.isValidTarget(this.entity)) {
                this.updateTarget();
            }
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (mc.player != null && mc.world != null && this.entity != null && (!this.onlyWhenUsing.getValue() || this.isHoldingBow())) {
            if (!this.isValidTarget(this.entity)) {
                this.entity = null;
            } else {
                float projectileSpeed = this.projectileSpeed();
                if (!(projectileSpeed <= 0.0F)) {
                    Vec3d eyePos = mc.player.getEyePos();
                    Vec3d entityPos = this.entity.getEntityPos();
                    Vec3d vec = entityPos.add(0.0, (double)this.entity.getHeight() * 0.2, 0.0);
                    Vec3d vec2 = this.observedVelocity(this.entity);
                    Vec3d vec3 = this.predictTarget(eyePos, vec, vec2, projectileSpeed);
                    vec3 = this.compensateOwnMotion(eyePos, vec3, projectileSpeed);
                    float f1 = this.yawTo(eyePos, vec3);
                    BowAimbot.Inner_qc inner = this.solveTrajectory(eyePos, vec3, projectileSpeed);
                    if (inner != null) {
                        float yaw = mc.player.getYaw();
                        float pitch = mc.player.getPitch();
                        float f4 = MathHelper.wrapDegrees(f1 - yaw);
                        float deltaPitch = inner.pitch - pitch;
                        Rotation rotation = new Rotation(
                            GcdUtil.applyGCD(yaw + f4 * this.smoothH.getValue(), yaw), GcdUtil.applyGCD(pitch + deltaPitch * this.smoothV.getValue(), pitch)
                        );
                        RotationComponent.update(rotation, 500.0F, 500.0F, 0, 20);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.entity = null;
        this.map8.clear();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_qc {
        public final float pitch;
        public final int ticks;

        public Inner_qc(float pitch, int ticks) {
            this.pitch = pitch;
            this.ticks = ticks;
        }
    }
}
