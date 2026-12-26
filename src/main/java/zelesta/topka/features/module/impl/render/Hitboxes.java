package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.DolphinEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.TurtleEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.passive.AxolotlEntity;
import net.minecraft.entity.passive.GlowSquidEntity;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.aura.RayTraceUtil;
import zelesta.topka.other.utils.aura.ShieldBreaker;
import zelesta.topka.other.utils.math.GcdUtil;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.math.RotationMathUtil;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Hitboxes",
    desc = "Draws & snaps hitboxes",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Hitboxes extends Module {
    private static final float FLOAT_VALUE_77 = 64.0F;
    private static final float FLOAT_VALUE_78 = 3.0F;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Classic", "Fake", "Snap5msCrazy");
    public final NumberSetting size = new NumberSetting(this, "Size", 0.3F, 0.0F, 1.0F, 0.1F).setVisible(() -> !this.mode.is("Classic"));
    public final BooleanSetting self = new BooleanSetting("Self", true);
    public final BooleanSetting players = new BooleanSetting("Players", true);
    public final BooleanSetting animals = new BooleanSetting("Animals", true);
    public final BooleanSetting mobs = new BooleanSetting("Mobs", true);
    public final BooleanSetting invisibles = new BooleanSetting("Invisibles", true);
    public final BooleanSetting nakedPlayers = new BooleanSetting("Naked players", true);
    public final BooleanSetting friends = new BooleanSetting("Friends", false);
    public final MultiModeSetting targets = new MultiModeSetting(
        this, "Targets", this.self, this.players, this.animals, this.mobs, this.invisibles, this.nakedPlayers, this.friends
    );
    public final ModeSetting drawMode = new ModeSetting(this, "Draw", "Outline", "Fill", "Both");
    public final BooleanSetting eyesLine = new BooleanSetting(this, "Eyes line", false);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -16711681).setVisible(() -> this.colorMode.is("Custom"));
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final NumberSetting opacity = new NumberSetting(this, "Opacity", 100.0F, 0.0F, 100.0F, 1.0F);
    public final NumberSetting snapYawSpeed = new NumberSetting(this, "Snap yaw speed", 90.0F, 5.0F, 180.0F, 5.0F)
        .setVisible(() -> this.mode.is("Snap5msCrazy"));
    public final NumberSetting snapPitchSpeed = new NumberSetting(this, "Snap pitch speed", 60.0F, 5.0F, 180.0F, 5.0F)
        .setVisible(() -> this.mode.is("Snap5msCrazy"));
    private final BufferAllocator bufferAllocator22 = new BufferAllocator(32768);
    private final BufferAllocator bufferAllocator23 = new BufferAllocator(32768);
    private LivingEntity target5;

    public boolean matches(LivingEntity target) {
        if (target == null || target.isDead()) {
            return false;
        } else if (target == mc.player) {
            return this.self.getValue();
        } else if (target instanceof PlayerEntity player) {
            if (Client.get().friendManager().isFriend(player.getName().getString())) {
                return this.friends.getValue();
            } else if (target.isInvisible()) {
                return this.invisibles.getValue();
            } else {
                return !this.isNaked(player) ? this.players.getValue() : this.nakedPlayers.getValue() || this.players.getValue();
            }
        } else if (target.isInvisible()) {
            return this.invisibles.getValue();
        } else if (!(target instanceof Monster) && !(target instanceof SlimeEntity) && !(target instanceof VillagerEntity)) {
            return this.isPassiveMob(target) ? this.animals.getValue() : false;
        } else {
            return this.mobs.getValue();
        }
    }

    public static Hitboxes get() {
        return Modules.get(Hitboxes.class);
    }

    private boolean canSeeTarget(LivingEntity target) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d vec = eyePos.add(RayTraceUtil.getVectorForRotation(mc.player.getPitch(), mc.player.getYaw()).multiply(3.0));
        return target.getBoundingBox().raycast(eyePos, vec).isPresent();
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private boolean isUnderCrosshair(LivingEntity target) {
        if (mc.crosshairTarget instanceof EntityHitResult entityHit && entityHit.getEntity() == target) {
            return true;
        }

        return false;
    }

    private boolean isAuraActive() {
        AttackAura attackAura = AttackAura.get();
        return attackAura != null && attackAura.isEnabled() && AttackAura.target != null;
    }

    private void attackTarget(LivingEntity target) {
        float[] afloat = new float[]{3.0F, 0.0F, 3.0F};
        if (ShieldBreaker.shouldAttack(target, true, true, true, 0L, afloat)) {
            Runnable[] actions = ShieldBreaker.hitShieldBreakTaskForUse(target, true);
            Runnable[] actions2 = ShieldBreaker.skipSilentSprintingTaskForUse(true);
            Runnable action = () -> {
                actions2[0].run();
                actions[0].run();
            };
            Runnable action2 = () -> {
                actions[1].run();
                actions2[1].run();
            };
            ShieldBreaker.useEntity(target, action, action2, Hand.MAIN_HAND, false);
            this.target5 = null;
        }
    }

    private boolean isNaked(PlayerEntity player) {
        for (EquipmentSlot equipmentSlot : EQUIPMENT_SLOTS) {
            if (!player.getEquippedStack(equipmentSlot).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private void rotateTowards(float angle, float var2) {
        float snapYawSpeed = this.snapYawSpeed.getValue();
        float snapPitchSpeed = this.snapPitchSpeed.getValue();
        float f2 = MathHelper.wrapDegrees(angle - mc.player.getYaw());
        float f3 = var2 - mc.player.getPitch();
        float clamped = MathHelper.clamp(Math.abs(f2), 0.4F, snapYawSpeed);
        float clamped2 = MathHelper.clamp(Math.abs(f3), 0.4F, snapPitchSpeed);
        float yaw = mc.player.getYaw() + MathHelper.clamp(f2, -clamped, clamped);
        float clamped3 = MathHelper.clamp(mc.player.getPitch() + MathHelper.clamp(f3, -clamped2, clamped2), -90.0F, 90.0F);
        float gcdValue = GcdUtil.getGCDValue();
        yaw -= (yaw - mc.player.getYaw()) % gcdValue;
        clamped3 -= (clamped3 - mc.player.getPitch()) % gcdValue;
        RotationComponent.update(
            new Rotation(yaw, clamped3), snapYawSpeed, Math.max(snapPitchSpeed, clamped2), (float)MathHelper2.randomInt(90, 180), (float)MathHelper2.randomInt(90, 180), 2, 15, false
        );
    }

    private boolean isAttackable(LivingEntity target) {
        return target != mc.player && target.isAlive() && !target.isRemoved() && this.matches(target) && RotationMathUtil.getStrictDistance(target) <= 3.0;
    }

    private boolean isPassiveMob(Entity target) {
        return target instanceof AnimalEntity
            || target instanceof FishEntity
            || target instanceof SquidEntity
            || target instanceof GlowSquidEntity
            || target instanceof DolphinEntity
            || target instanceof TurtleEntity
            || target instanceof AxolotlEntity;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.target5 = null;
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            float size = this.isHitboxExpanded() ? this.size.getValue() : 0.0F;
            float tickDelta = renderEvent.getTickDelta();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Matrix4f matrix = matrixStack.peek().getPositionMatrix();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator22);
            Immediate consumers2 = VertexConsumerProvider.immediate(this.bufferAllocator23);
            int currentColor = this.currentColor();
            int alpha = (int)(this.opacity.getValue() * 2.55F);
            boolean flag = false;
            ArrayList<Entity> list = new ArrayList<>();

            for (Entity entity : mc.world.getEntities()) {
                list.add(entity);
            }

            if (this.self.getValue() && mc.player != null && !list.contains(mc.player)) {
                list.add(mc.player);
            }

            for (Entity target : list) {
                if (target instanceof LivingEntity) {
                    LivingEntity target2 = (LivingEntity)target;
                    if (this.matches(target2)) {
                        float distance = mc.player.distanceTo(target);
                        if (!(distance > 64.0F)) {
                            Vec3d vec = new Vec3d(
                                MathHelper.lerp((double)tickDelta, target.lastRenderX, target.getX()) - target.getX(),
                                MathHelper.lerp((double)tickDelta, target.lastRenderY, target.getY()) - target.getY(),
                                MathHelper.lerp((double)tickDelta, target.lastRenderZ, target.getZ()) - target.getZ()
                            );
                            Box box = target.getBoundingBox().offset(vec).expand((double)size);
                            boolean flag1 = this.drawMode.is("Fill") || this.drawMode.is("Both");
                            boolean flag2 = this.drawMode.is("Outline") || this.drawMode.is("Both");
                            if (flag1) {
                                EntityEsp.drawBoxFill(
                                    consumers.getBuffer(EntityEsp.BOX_FILL_LAYER),
                                    matrix,
                                    box.minX - cameraPos.x,
                                    box.minY - cameraPos.y,
                                    box.minZ - cameraPos.z,
                                    box.maxX - cameraPos.x,
                                    box.maxY - cameraPos.y,
                                    box.maxZ - cameraPos.z,
                                    new int[]{currentColor, currentColor, currentColor, currentColor},
                                    alpha / 3
                                );
                            }

                            if (flag2) {
                                EntityEsp.drawBoxOutline(
                                    consumers2.getBuffer(EntityEsp.BOX_LINE_LAYER),
                                    matrix,
                                    box.minX - cameraPos.x,
                                    box.minY - cameraPos.y,
                                    box.minZ - cameraPos.z,
                                    box.maxX - cameraPos.x,
                                    box.maxY - cameraPos.y,
                                    box.maxZ - cameraPos.z,
                                    new int[]{currentColor, currentColor, currentColor, currentColor},
                                    alpha,
                                    1000000.0,
                                    0.0
                                );
                            }

                            if (this.eyesLine.getValue()) {
                                float y2 = (float)(
                                    box.minY - cameraPos.y + (double)(target2.getStandingEyeHeight() * (target2.isBaby() ? 0.5F : 1.0F))
                                );
                                VertexConsumer buffer = consumers2.getBuffer(EntityEsp.BOX_LINE_LAYER);
                                int startColor = ColorUtil.replAlpha(currentColor, alpha);
                                EntityEsp.drawDashedLineSegment(
                                    buffer,
                                    matrix,
                                    box.minX - cameraPos.x,
                                    (double)y2,
                                    box.minZ - cameraPos.z,
                                    box.maxX - cameraPos.x,
                                    (double)y2,
                                    box.minZ - cameraPos.z,
                                    startColor,
                                    startColor,
                                    1000000.0,
                                    0.0
                                );
                                EntityEsp.drawDashedLineSegment(
                                    buffer,
                                    matrix,
                                    box.minX - cameraPos.x,
                                    (double)y2,
                                    box.maxZ - cameraPos.z,
                                    box.maxX - cameraPos.x,
                                    (double)y2,
                                    box.maxZ - cameraPos.z,
                                    startColor,
                                    startColor,
                                    1000000.0,
                                    0.0
                                );
                            }

                            flag = true;
                        }
                    }
                }
            }

            if (flag) {
                consumers.draw();
                consumers2.draw();
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            LivingEntity target = this.target5;
            if (target != null) {
                if (this.mode.is("Snap5msCrazy") && this.isAttackable(target)) {
                    Vec3d eyePos = mc.player.getEyePos();
                    Vec3d aimPoint = RotationMathUtil.findAimPoint(target, 3.0, false);
                    Vec3d vec = aimPoint == Vec3d.ZERO
                        ? eyePos.add(RotationMathUtil.getVector3(target))
                        : eyePos.add(aimPoint);
                    Vec3d vec2 = vec.subtract(eyePos);
                    float angle = (float)Math.toDegrees(Math.atan2(-vec2.x, vec2.z));
                    float clamped = (float)MathHelper.clamp(
                        -Math.toDegrees(Math.atan2(vec2.y, Math.hypot(vec2.x, vec2.z))), -90.0, 90.0
                    );
                    this.rotateTowards(angle, clamped);
                    this.attackTarget(target);
                } else {
                    this.target5 = null;
                }
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (this.mode.is("Snap5msCrazy")
            && mc.player != null
            && mc.world != null
            && attackEvent.getTarget() instanceof LivingEntity target
            && target != mc.player
            && this.isUnderCrosshair(target)
            && this.matches(target)
            && !this.canSeeTarget(target)) {
            attackEvent.cancel();
            if (!this.isAuraActive() && RotationMathUtil.getStrictDistance(target) <= 3.0) {
                this.target5 = target;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.target5 = null;
    }

    public boolean isHitboxExpanded() {
        return !this.mode.is("Classic");
    }
}
