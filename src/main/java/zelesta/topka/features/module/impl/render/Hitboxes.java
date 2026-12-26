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
    private static final float FLOAT_VALUE = 64.0F;
    private static final float FLOAT_VALUE_2 = 3.0F;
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
    private final BufferAllocator bufferAllocator = new BufferAllocator(32768);
    private final BufferAllocator bufferAllocator2 = new BufferAllocator(32768);
    private LivingEntity livingEntity;

    public boolean matches(LivingEntity var1) {
        if (var1 == null || var1.isDead()) {
            return false;
        } else if (var1 == mc.player) {
            return this.self.getValue();
        } else if (var1 instanceof PlayerEntity playerentity) {
            if (Client.get().friendManager().isFriend(playerentity.getName().getString())) {
                return this.friends.getValue();
            } else if (var1.isInvisible()) {
                return this.invisibles.getValue();
            } else {
                return !this.priv_kdp(playerentity) ? this.players.getValue() : this.nakedPlayers.getValue() || this.players.getValue();
            }
        } else if (var1.isInvisible()) {
            return this.invisibles.getValue();
        } else if (!(var1 instanceof Monster) && !(var1 instanceof SlimeEntity) && !(var1 instanceof VillagerEntity)) {
            return this.priv_hdp(var1) ? this.animals.getValue() : false;
        } else {
            return this.mobs.getValue();
        }
    }

    public static Hitboxes get() {
        return Modules.get(Hitboxes.class);
    }

    private boolean priv_rdp(LivingEntity var1) {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = vec3d.add(RayTraceUtil.getVectorForRotation(mc.player.getPitch(), mc.player.getYaw()).multiply(3.0));
        return var1.getBoundingBox().raycast(vec3d, vec3d1).isPresent();
    }

    private int priv_ddp() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    private boolean priv_qdp(LivingEntity var1) {
        if (mc.crosshairTarget instanceof EntityHitResult entityhitresult && entityhitresult.getEntity() == var1) {
            return true;
        }

        return false;
    }

    private boolean priv_sdp() {
        AttackAura attackaura = AttackAura.get();
        return attackaura != null && attackaura.isEnabled() && AttackAura.target != null;
    }

    private void priv_edp(LivingEntity var1) {
        float[] afloat = new float[]{3.0F, 0.0F, 3.0F};
        if (ShieldBreaker.shouldAttack(var1, true, true, true, 0L, afloat)) {
            Runnable[] arunnable = ShieldBreaker.hitShieldBreakTaskForUse(var1, true);
            Runnable[] arunnable1 = ShieldBreaker.skipSilentSprintingTaskForUse(true);
            Runnable runnable = () -> {
                arunnable1[0].run();
                arunnable[0].run();
            };
            Runnable runnable1 = () -> {
                arunnable[1].run();
                arunnable1[1].run();
            };
            ShieldBreaker.useEntity(var1, runnable, runnable1, Hand.MAIN_HAND, false);
            this.livingEntity = null;
        }
    }

    private boolean priv_kdp(PlayerEntity var1) {
        for (EquipmentSlot equipmentslot : EQUIPMENT_SLOTS) {
            if (!var1.getEquippedStack(equipmentslot).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private void priv_xdp(float var1, float var2) {
        float f = this.snapYawSpeed.getValue();
        float f1 = this.snapPitchSpeed.getValue();
        float f2 = MathHelper.wrapDegrees(var1 - mc.player.getYaw());
        float f3 = var2 - mc.player.getPitch();
        float f4 = MathHelper.clamp(Math.abs(f2), 0.4F, f);
        float f5 = MathHelper.clamp(Math.abs(f3), 0.4F, f1);
        float f6 = mc.player.getYaw() + MathHelper.clamp(f2, -f4, f4);
        float f7 = MathHelper.clamp(mc.player.getPitch() + MathHelper.clamp(f3, -f5, f5), -90.0F, 90.0F);
        float f8 = GcdUtil.getGCDValue();
        f6 -= (f6 - mc.player.getYaw()) % f8;
        f7 -= (f7 - mc.player.getPitch()) % f8;
        RotationComponent.update(
            new Rotation(f6, f7), f, Math.max(f1, f5), (float)MathHelper2.randomInt(90, 180), (float)MathHelper2.randomInt(90, 180), 2, 15, false
        );
    }

    private boolean priv_zdp(LivingEntity var1) {
        return var1 != mc.player && var1.isAlive() && !var1.isRemoved() && this.matches(var1) && RotationMathUtil.getStrictDistance(var1) <= 3.0;
    }

    private boolean priv_hdp(Entity var1) {
        return var1 instanceof AnimalEntity
            || var1 instanceof FishEntity
            || var1 instanceof SquidEntity
            || var1 instanceof GlowSquidEntity
            || var1 instanceof DolphinEntity
            || var1 instanceof TurtleEntity
            || var1 instanceof AxolotlEntity;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.livingEntity = null;
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            float f = this.isHitboxExpanded() ? this.size.getValue() : 0.0F;
            float f1 = var1.getTickDelta();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            MatrixStack matrixstack = var1.getMatrixStack();
            Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            Immediate immediate1 = VertexConsumerProvider.immediate(this.bufferAllocator2);
            int i = this.priv_ddp();
            int j = (int)(this.opacity.getValue() * 2.55F);
            boolean flag = false;
            ArrayList<Entity> arraylist = new ArrayList<>();

            for (Entity entity : mc.world.getEntities()) {
                arraylist.add(entity);
            }

            if (this.self.getValue() && mc.player != null && !arraylist.contains(mc.player)) {
                arraylist.add(mc.player);
            }

            for (Entity entity1 : arraylist) {
                if (entity1 instanceof LivingEntity) {
                    LivingEntity livingentity = (LivingEntity)entity1;
                    if (this.matches(livingentity)) {
                        float f2 = mc.player.distanceTo(entity1);
                        if (!(f2 > 64.0F)) {
                            Vec3d vec3d1 = new Vec3d(
                                MathHelper.lerp((double)f1, entity1.lastRenderX, entity1.getX()) - entity1.getX(),
                                MathHelper.lerp((double)f1, entity1.lastRenderY, entity1.getY()) - entity1.getY(),
                                MathHelper.lerp((double)f1, entity1.lastRenderZ, entity1.getZ()) - entity1.getZ()
                            );
                            Box box = entity1.getBoundingBox().offset(vec3d1).expand((double)f);
                            boolean flag1 = this.drawMode.is("Fill") || this.drawMode.is("Both");
                            boolean flag2 = this.drawMode.is("Outline") || this.drawMode.is("Both");
                            if (flag1) {
                                EntityEsp.drawBoxFill(
                                    immediate.getBuffer(EntityEsp.BOX_FILL_LAYER),
                                    matrix4f,
                                    box.minX - vec3d.x,
                                    box.minY - vec3d.y,
                                    box.minZ - vec3d.z,
                                    box.maxX - vec3d.x,
                                    box.maxY - vec3d.y,
                                    box.maxZ - vec3d.z,
                                    new int[]{i, i, i, i},
                                    j / 3
                                );
                            }

                            if (flag2) {
                                EntityEsp.drawBoxOutline(
                                    immediate1.getBuffer(EntityEsp.BOX_LINE_LAYER),
                                    matrix4f,
                                    box.minX - vec3d.x,
                                    box.minY - vec3d.y,
                                    box.minZ - vec3d.z,
                                    box.maxX - vec3d.x,
                                    box.maxY - vec3d.y,
                                    box.maxZ - vec3d.z,
                                    new int[]{i, i, i, i},
                                    j,
                                    1000000.0,
                                    0.0
                                );
                            }

                            if (this.eyesLine.getValue()) {
                                float f3 = (float)(
                                    box.minY - vec3d.y + (double)(livingentity.getStandingEyeHeight() * (livingentity.isBaby() ? 0.5F : 1.0F))
                                );
                                VertexConsumer vertexconsumer = immediate1.getBuffer(EntityEsp.BOX_LINE_LAYER);
                                int k = ColorUtil.replAlpha(i, j);
                                EntityEsp.drawDashedLineSegment(
                                    vertexconsumer,
                                    matrix4f,
                                    box.minX - vec3d.x,
                                    (double)f3,
                                    box.minZ - vec3d.z,
                                    box.maxX - vec3d.x,
                                    (double)f3,
                                    box.minZ - vec3d.z,
                                    k,
                                    k,
                                    1000000.0,
                                    0.0
                                );
                                EntityEsp.drawDashedLineSegment(
                                    vertexconsumer,
                                    matrix4f,
                                    box.minX - vec3d.x,
                                    (double)f3,
                                    box.maxZ - vec3d.z,
                                    box.maxX - vec3d.x,
                                    (double)f3,
                                    box.maxZ - vec3d.z,
                                    k,
                                    k,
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
                immediate.draw();
                immediate1.draw();
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            LivingEntity livingentity = this.livingEntity;
            if (livingentity != null) {
                if (this.mode.is("Snap5msCrazy") && this.priv_zdp(livingentity)) {
                    Vec3d vec3d = mc.player.getEyePos();
                    Vec3d vec3d1 = RotationMathUtil.findAimPoint(livingentity, 3.0, false);
                    Vec3d vec3d2 = vec3d1 == Vec3d.ZERO
                        ? vec3d.add(RotationMathUtil.getVector3(livingentity))
                        : vec3d.add(vec3d1);
                    Vec3d vec3d3 = vec3d2.subtract(vec3d);
                    float f = (float)Math.toDegrees(Math.atan2(-vec3d3.x, vec3d3.z));
                    float f1 = (float)MathHelper.clamp(
                        -Math.toDegrees(Math.atan2(vec3d3.y, Math.hypot(vec3d3.x, vec3d3.z))), -90.0, 90.0
                    );
                    this.priv_xdp(f, f1);
                    this.priv_edp(livingentity);
                } else {
                    this.livingEntity = null;
                }
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (this.mode.is("Snap5msCrazy")
            && mc.player != null
            && mc.world != null
            && var1.getTarget() instanceof LivingEntity livingentity
            && livingentity != mc.player
            && this.priv_qdp(livingentity)
            && this.matches(livingentity)
            && !this.priv_rdp(livingentity)) {
            var1.cancel();
            if (!this.priv_sdp() && RotationMathUtil.getStrictDistance(livingentity) <= 3.0) {
                this.livingEntity = livingentity;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.livingEntity = null;
    }

    public boolean isHitboxExpanded() {
        return !this.mode.is("Classic");
    }
}
