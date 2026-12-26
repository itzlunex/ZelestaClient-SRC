package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.component.DataComponentTypes;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;

@ModuleInfo(
    name = "Aim Assist",
    desc = "Smooth aim assist",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AimAssist extends Module {
    private final MultiModeSetting targets = new MultiModeSetting(
        this,
        "Targets",
        new BooleanSetting("Players", true),
        new BooleanSetting("Animals", false),
        new BooleanSetting("Mobs", false),
        new BooleanSetting("Friends", false),
        new BooleanSetting("Invisible", true)
    );
    private final NumberSetting range = new NumberSetting(this, "Range", 4.5F, 2.0F, 8.0F, 0.1F);
    private final NumberSetting fov = new NumberSetting(this, "FOV", 60.0F, 5.0F, 180.0F, 5.0F);
    private final NumberSetting speed = new NumberSetting(this, "Speed", 6.0F, 1.0F, 20.0F, 0.5F);
    private final BooleanSetting vertical = new BooleanSetting(this, "Vertical", true);
    private final BooleanSetting throughWalls = new BooleanSetting(this, "Through walls", false);
    private final BooleanSetting onlyWithWeapon = new BooleanSetting(this, "Only with weapon", true);
    private final BooleanSetting onlyWhileClicking = new BooleanSetting(this, "Only while clicking", false);
    private long lastTime;

    private boolean isHoldingWeapon() {
        return mc.player.getMainHandStack().contains(DataComponentTypes.WEAPON) || mc.player.getMainHandStack().getItem() instanceof AxeItem;
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (entity == mc.player || !entity.isAlive() || entity.isSpectator() || entity instanceof ArmorStandEntity) {
            return false;
        } else if (entity.isInvisible() && !this.targets.getValue("Invisible")) {
            return false;
        } else if (entity instanceof PlayerEntity player) {
            if (player.isCreative()) {
                return false;
            } else {
                return Client.get().friendManager().isFriend(player.getName().getString())
                    ? this.targets.getValue("Friends")
                    : this.targets.getValue("Players");
            }
        } else if (entity instanceof AnimalEntity) {
            return this.targets.getValue("Animals");
        } else {
            return entity instanceof MobEntity ? this.targets.getValue("Mobs") : false;
        }
    }

    private static Vec3d closestPoint(Box box, Vec3d vec) {
        return new Vec3d(
            MathHelper.clamp(vec.x, box.minX, box.maxX),
            MathHelper.clamp(vec.y, box.minY, box.maxY),
            MathHelper.clamp(vec.z, box.minZ, box.maxZ)
        );
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        long now = System.nanoTime();
        float f = this.lastTime == 0L ? 0.0F : Math.min(0.5F, (float)(now - this.lastTime) / 1.0E9F);
        this.lastTime = now;
        if (mc.player != null
            && mc.world != null
            && mc.currentScreen == null
            && !(f <= 0.0F)
            && (!this.onlyWhileClicking.getValue() || mc.options.attackKey.isPressed())
            && (!this.onlyWithWeapon.getValue() || this.isHoldingWeapon())) {
            Vec3d cameraPosVec = mc.player.getCameraPosVec(renderEvent.getTickDelta());
            Vec3d rotationVec = mc.player.getRotationVec(renderEvent.getTickDelta());
            Vec3d vec = null;
            double halfFov = (double)this.fov.getValue().floatValue() / 2.0;

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity) {
                    LivingEntity entity2 = (LivingEntity)entity;
                    if (this.isValidTarget(entity2)) {
                        Box box = entity2.getBoundingBox();
                        double distance = cameraPosVec.distanceTo(box.getCenter());
                        if (!(distance > (double)this.range.getValue().floatValue() + 1.5)) {
                            Vec3d vec2 = closestPoint(box, cameraPosVec.add(rotationVec.multiply(distance)));
                            if (!(cameraPosVec.distanceTo(vec2) > (double)this.range.getValue().floatValue())
                                && (this.throughWalls.getValue() || mc.player.canSee(entity2))) {
                                double angle = Math.toDegrees(
                                    Math.acos(MathHelper.clamp(rotationVec.dotProduct(vec2.subtract(cameraPosVec).normalize()), -1.0, 1.0))
                                );
                                if (angle < halfFov) {
                                    halfFov = angle;
                                    vec = vec2;
                                }
                            }
                        }
                    }
                }
            }

            if (vec != null) {
                Vec3d vec2 = vec.subtract(cameraPosVec);
                float f2 = (float)Math.toDegrees(Math.atan2(vec2.z, vec2.x)) - 90.0F;
                float f3 = (float)(-Math.toDegrees(Math.atan2(vec2.y, Math.hypot(vec2.x, vec2.z))));
                float f4 = 1.0F - (float)Math.exp((double)(-this.speed.getValue() * f));
                float yaw = mc.player.getYaw();
                mc.player.setYaw(yaw + MathHelper.wrapDegrees(f2 - yaw) * f4);
                if (this.vertical.getValue()) {
                    float pitch = mc.player.getPitch();
                    mc.player.setPitch(MathHelper.clamp(pitch + (f3 - pitch) * f4, -90.0F, 90.0F));
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.lastTime = 0L;
    }
}
