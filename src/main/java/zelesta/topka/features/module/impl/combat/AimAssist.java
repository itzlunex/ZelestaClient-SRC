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
    private long longValue;

    private boolean priv_kci() {
        return mc.player.getMainHandStack().contains(DataComponentTypes.WEAPON) || mc.player.getMainHandStack().getItem() instanceof AxeItem;
    }

    private boolean priv_hci(LivingEntity var1) {
        if (var1 == mc.player || !var1.isAlive() || var1.isSpectator() || var1 instanceof ArmorStandEntity) {
            return false;
        } else if (var1.isInvisible() && !this.targets.getValue("Invisible")) {
            return false;
        } else if (var1 instanceof PlayerEntity playerentity) {
            if (playerentity.isCreative()) {
                return false;
            } else {
                return Client.get().friendManager().isFriend(playerentity.getName().getString())
                    ? this.targets.getValue("Friends")
                    : this.targets.getValue("Players");
            }
        } else if (var1 instanceof AnimalEntity) {
            return this.targets.getValue("Animals");
        } else {
            return var1 instanceof MobEntity ? this.targets.getValue("Mobs") : false;
        }
    }

    private static Vec3d priv_jci(Box var0, Vec3d var1) {
        return new Vec3d(
            MathHelper.clamp(var1.x, var0.minX, var0.maxX),
            MathHelper.clamp(var1.y, var0.minY, var0.maxY),
            MathHelper.clamp(var1.z, var0.minZ, var0.maxZ)
        );
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        long i = System.nanoTime();
        float f = this.longValue == 0L ? 0.0F : Math.min(0.5F, (float)(i - this.longValue) / 1.0E9F);
        this.longValue = i;
        if (mc.player != null
            && mc.world != null
            && mc.currentScreen == null
            && !(f <= 0.0F)
            && (!this.onlyWhileClicking.getValue() || mc.options.attackKey.isPressed())
            && (!this.onlyWithWeapon.getValue() || this.priv_kci())) {
            Vec3d vec3d = mc.player.getCameraPosVec(var1.getTickDelta());
            Vec3d vec3d1 = mc.player.getRotationVec(var1.getTickDelta());
            Vec3d vec3d2 = null;
            double d0 = (double)this.fov.getValue().floatValue() / 2.0;

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity) {
                    LivingEntity livingentity = (LivingEntity)entity;
                    if (this.priv_hci(livingentity)) {
                        Box box = livingentity.getBoundingBox();
                        double d1 = vec3d.distanceTo(box.getCenter());
                        if (!(d1 > (double)this.range.getValue().floatValue() + 1.5)) {
                            Vec3d vec3d3 = priv_jci(box, vec3d.add(vec3d1.multiply(d1)));
                            if (!(vec3d.distanceTo(vec3d3) > (double)this.range.getValue().floatValue())
                                && (this.throughWalls.getValue() || mc.player.canSee(livingentity))) {
                                double d2 = Math.toDegrees(
                                    Math.acos(MathHelper.clamp(vec3d1.dotProduct(vec3d3.subtract(vec3d).normalize()), -1.0, 1.0))
                                );
                                if (d2 < d0) {
                                    d0 = d2;
                                    vec3d2 = vec3d3;
                                }
                            }
                        }
                    }
                }
            }

            if (vec3d2 != null) {
                Vec3d vec3d4 = vec3d2.subtract(vec3d);
                float f2 = (float)Math.toDegrees(Math.atan2(vec3d4.z, vec3d4.x)) - 90.0F;
                float f3 = (float)(-Math.toDegrees(Math.atan2(vec3d4.y, Math.hypot(vec3d4.x, vec3d4.z))));
                float f4 = 1.0F - (float)Math.exp((double)(-this.speed.getValue() * f));
                float f5 = mc.player.getYaw();
                mc.player.setYaw(f5 + MathHelper.wrapDegrees(f2 - f5) * f4);
                if (this.vertical.getValue()) {
                    float f1 = mc.player.getPitch();
                    mc.player.setPitch(MathHelper.clamp(f1 + (f3 - f1) * f4, -90.0F, 90.0F));
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.longValue = 0L;
    }
}
