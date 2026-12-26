package zelesta.topka.features.module.impl.render.cars;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.util.InputUtil;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Vector3f;
import zelesta.hud.gui.ModuleToast;
import zelesta.topka.features.module.impl.render.RealisticCars;
import zelesta.topka.other.utils.other.Keyboard;

@Environment(EnvType.CLIENT)
public final class CarController {
    private static final CarRiders CAR_RIDERS = new CarRiders();
    private static final BikeStunts BIKE_STUNTS = new BikeStunts();
    private static final CarDrive CAR_DRIVE = new CarDrive();
    private static final CarJump CAR_JUMP = new CarJump();
    private static ClientWorld clientWorld;
    private static Vec3d vec3d = Vec3d.ZERO;
    private static Vec3d vec3d2 = Vec3d.ZERO;
    private static Vec3d vec3d3;
    private static Vec3d vec3d4;
    private static String text;
    private static NamesHelper.Spec spec;
    private static Perspective perspective;
    private static int intValue;
    private static float floatValue;
    private static float demand;
    private static float indicatorClock;
    private static boolean wantsHop;
    private static boolean flag;
    private static boolean flag2;
    private static final List<Vector3f> LIST = new ArrayList<>();
    private static float[] devCamera;
    private static String text2 = "";
    private static String text3 = "";
    private static int intValue2;

    public static float steering(float var0) {
        return mounted() ? CAR_DRIVE.steering(var0) : CAR_RIDERS.steering();
    }

    public static float steering() {
        return steering(1.0F);
    }

    private static float priv_clf(NamesHelper.Spec var0, Vector3f var1) {
        Vector3f vector3f = var0.eye();
        Vector3f vector3f1 = var0.seat();
        float f = var1.x >= 0.0F ? 1.0F : -1.0F;
        LIST.clear();
        LIST.add(var1);
        if (var0.kind() != NamesHelper.CarKind.CAR) {
            LIST.add(new Vector3f(f * 0.55F, vector3f.y + 0.16F, vector3f1.z - 0.02F));
            LIST.add(new Vector3f(f * 0.14F, vector3f.y + 0.14F, vector3f1.z + 0.05F));
            LIST.add(new Vector3f(vector3f));
            return 0.85F;
        } else {
            float f1 = var0.halfWidth();
            float f2 = vector3f.z + 0.08F;
            LIST.add(new Vector3f(f * (f1 + 0.14F), vector3f.y + 0.07F, f2));
            LIST.add(new Vector3f(f * (f1 - 0.16F), vector3f.y - 0.05F, f2 - 0.02F));
            if (f > 0.0F) {
                LIST.add(new Vector3f(vector3f));
                return 1.2F;
            } else {
                LIST.add(new Vector3f(-vector3f.x, vector3f.y, vector3f.z));
                LIST.add(new Vector3f(-vector3f.x * 0.4F, vector3f.y - 0.04F, vector3f.z - 0.01F));
                LIST.add(new Vector3f(vector3f));
                return 2.0F;
            }
        }
    }

    private static float priv_jlf(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        return 0.5F
            * (2.0F * var1 + (var2 - var0) * var4 + (2.0F * var0 - 5.0F * var1 + 4.0F * var2 - var3) * var5 + (3.0F * var1 - var0 - 3.0F * var2 + var3) * var6);
    }

    private static Vec3d priv_hlf(MinecraftClient var0, NamesHelper.Spec var1, float var2, double[] var3, double var4) {
        double d0 = Math.toRadians((double)var2);

        for (double d1 : var3) {
            double d2 = d0 + Math.toRadians(d1);
            double d3 = var0.player.getX() - Math.sin(d2) * var4;
            double d4 = var0.player.getZ() + Math.cos(d2) * var4;
            BlockPos blockpos = BlockPos.ofFloored(d3, var0.player.getY(), d4);
            if (var0.world.isChunkLoaded(blockpos)) {
                Vec3d vec3dx = new Vec3d(d3, var0.player.getY() + 1.5, d4);
                BlockHitResult blockhitresult = var0.world
                    .raycast(new RaycastContext(vec3dx, vec3dx.add(0.0, -4.5, 0.0), ShapeType.COLLIDER, FluidHandling.ANY, var0.player));
                if (blockhitresult.getType() == Type.BLOCK
                    && blockhitresult.getSide() == Direction.UP
                    && var0.world.getFluidState(blockhitresult.getBlockPos()).isEmpty()) {
                    Vec3d vec3d1 = blockhitresult.getPos();
                    double d5 = (double)(var1.halfWidth() * scale(var1));
                    double d6 = (double)(var1.halfLength() * scale(var1));
                    double d7 = (double)(var1.height() * scale(var1));
                    double d8 = d0 + Math.toRadians(160.0);
                    double d9 = Math.abs(Math.cos(d8)) * d5 + Math.abs(Math.sin(d8)) * d6;
                    double d10 = Math.abs(Math.sin(d8)) * d5 + Math.abs(Math.cos(d8)) * d6;
                    Box box = new Box(
                        vec3d1.x - d9,
                        vec3d1.y + 0.05,
                        vec3d1.z - d10,
                        vec3d1.x + d9,
                        vec3d1.y + d7,
                        vec3d1.z + d10
                    );
                    if (var0.world.isSpaceEmpty(var0.player, box)) {
                        boolean flagx = true;

                        for (int i = 0; i < 4; i++) {
                            double d11 = (i % 2 == 0 ? -0.72 : 0.72) * d5;
                            double d12 = (i < 2 ? -0.72 : 0.72) * d6;
                            Vec3d vec3d2x = vec3d1.add(d11 * Math.cos(d8) - d12 * Math.sin(d8), 0.25, d11 * Math.sin(d8) + d12 * Math.cos(d8));
                            BlockHitResult blockhitresult1 = var0.world
                                .raycast(
                                    new RaycastContext(vec3d2x, vec3d2x.add(0.0, -0.7, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, var0.player)
                                );
                            if (blockhitresult1.getType() != Type.BLOCK) {
                                flagx = false;
                                break;
                            }
                        }

                        if (flagx) {
                            return vec3d1;
                        }
                    }
                }
            }
        }

        return null;
    }

    private static boolean priv_zlf(MinecraftClient var0, NamesHelper.Spec var1, float var2) {
        double d0 = Math.toRadians((double)yaw(1.0F));
        double d1 = -Math.sin(d0) * (double)var2;
        double d2 = Math.cos(d0) * (double)var2;
        Vec3d vec3dx = var0.player.getEntityPos();
        Box box = var0.player.getBoundingBox();

        for (double d3 : new double[]{0.45, 0.85}) {
            Box box1 = box.offset(d1 * d3, 0.07, d2 * d3);
            if (!var0.world.isSpaceEmpty(var0.player, box1)) {
                Box box2 = box.offset(d1 * d3, 1.15, d2 * d3);
                return var0.world.isSpaceEmpty(var0.player, box2) && var0.world.isSpaceEmpty(var0.player, box.offset(0.0, 1.25, 0.0));
            }
        }

        return false;
    }

    private static Vec2f priv_slf(MinecraftClient var0) {
        Vec3d vec3dx = vec3d.subtract(var0.player.getEntityPos());
        double d0 = vec3dx.horizontalLength();
        if (d0 < 0.12) {
            return Vec2f.ZERO;
        } else {
            float f = (float)Math.min(1.0, d0 / 0.45);
            double d1 = Math.toRadians(
                (double)CarRiders.wrap((float)Math.toDegrees(Math.atan2(-vec3dx.x, vec3dx.z)) - var0.player.getYaw())
            );
            return new Vec2f((float)(-Math.sin(d1)) * f, (float)Math.cos(d1) * f);
        }
    }

    private static void priv_dlf(MinecraftClient var0, double var1, NamesHelper.Spec var3) {
        if (RealisticCars.get().particles() && var3.hasEngine()) {
            if (!var3.bike() && Math.abs(CAR_DRIVE.steering(1.0F)) > 0.75F && CAR_RIDERS.speed() > 4.6F && intValue % 2 == 0) {
                for (int i = 2; i < 4; i++) {
                    NamesHelper.Wheel nameshelper$wheel = var3.wheels()[i];
                    if (nameshelper$wheel != null) {
                        Vec3d vec3dx = priv_rlf(nameshelper$wheel.center().x, 0.05F, nameshelper$wheel.center().z);
                        var0.world.addParticleClient(ParticleTypes.CLOUD, vec3dx.x, vec3dx.y, vec3dx.z, 0.0, 0.01, 0.0);
                    }
                }
            }

            int j = !(BIKE_STUNTS.throttle(1.0F) > 0.45F) && !(BIKE_STUNTS.stunt(1.0F) > 0.2F) ? 7 : 2;
            if (intValue % j == 0) {
                double d1 = Math.toRadians((double)yaw(1.0F));

                for (Vector3f vector3f : var3.exhausts()) {
                    Vec3d vec3d1 = priv_rlf(vector3f.x, vector3f.y, vector3f.z);
                    double d0 = 0.028 + (double)BIKE_STUNTS.throttle(1.0F) * 0.055 + (double)BIKE_STUNTS.stunt(1.0F) * 0.025;
                    var0.world
                        .addParticleClient(
                            ParticleTypes.SMOKE, vec3d1.x, vec3d1.y, vec3d1.z, Math.sin(d1) * d0, 0.012, -Math.cos(d1) * d0
                        );
                }
            }
        }
    }

    private static Vector3f priv_tlf(Vec3d var0) {
        Vec3d vec3dx = var0.subtract(renderPosition(1.0F));
        double d0 = Math.toRadians((double)CAR_RIDERS.yaw(1.0F));
        double d1 = Math.cos(d0);
        double d2 = Math.sin(d0);
        return new Vector3f(
            (float)(vec3dx.x * d1 + vec3dx.z * d2), (float)vec3dx.y, (float)(-vec3dx.x * d2 + vec3dx.z * d1)
        );
    }

    private static void priv_xlf(SoundEvent var0, float var1, float var2) {
        RealisticCars realisticcars = RealisticCars.get();
        if (realisticcars.sounds() && realisticcars.volume() > 0.0F) {
            MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.ui(var0, var1, var2 * realisticcars.volume()));
        }
    }

    private static void priv_ilf(String var0) {
        priv_elf(var0);
        ModuleToast.show(ModuleToast.Kind.INFO, "Realistic Cars", var0);
    }

    public static void interact() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (available(minecraftclient)) {
            if (!CAR_RIDERS.visible()) {
                summon();
            } else if (CAR_RIDERS.riding()) {
                dismount();
            } else if (minecraftclient.player.getAbilities().flying) {
                priv_ilf("Land before entering your ride");
            } else {
                NamesHelper.Spec nameshelper$spec = spec();
                float f = priv_clf(nameshelper$spec, priv_tlf(minecraftclient.player.getEyePos()).div(scale(nameshelper$spec)));
                if (!nameshelper$spec.car() && !minecraftclient.isIntegratedServerRunning()) {
                    f = 0.35F;
                }

                if (!CAR_RIDERS.enter(canEnter(), f)) {
                    priv_ilf("Come closer to your ride");
                } else {
                    BIKE_STUNTS.enter(nameshelper$spec);
                    CAR_DRIVE.heading(CAR_RIDERS.yaw(1.0F));
                    if (minecraftclient.isIntegratedServerRunning()) {
                        minecraftclient.player.setSprinting(false);
                    }

                    floatValue = CAR_DRIVE.yaw(1.0F) - CarRiders.wrap(CAR_DRIVE.yaw(1.0F) - minecraftclient.player.getYaw());
                    demand = 0.0F;
                    flag2 = false;
                    flag = false;
                    if (RealisticCars.get().autoCamera()) {
                        perspective = minecraftclient.options.getPerspective();
                        minecraftclient.options.setPerspective(Perspective.FIRST_PERSON);
                    }

                    vec3d4 = null;
                    vec3d3 = minecraftclient.player.getEntityPos();
                    intValue2 = 0;
                }
            }
        }
    }

    public static void keyAction() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (available(minecraftclient)
            && minecraftclient.currentScreen == null
            && minecraftclient.getOverlay() == null
            && minecraftclient.isWindowFocused()
            && minecraftclient.mouse.isCursorLocked()) {
            boolean flagx = InputUtil.isKeyPressed(minecraftclient.getWindow(), 342) || InputUtil.isKeyPressed(minecraftclient.getWindow(), 346);
            if (flagx) {
                cycle();
            } else {
                summon();
            }
        }
    }

    private static void priv_klf() {
        if (perspective != null) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.options.getPerspective() == Perspective.FIRST_PERSON) {
                minecraftclient.options.setPerspective(perspective);
            }

            perspective = null;
        }
    }

    public static void dismount() {
        if (CAR_RIDERS.riding()) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            NamesHelper.Spec nameshelper$spec = spec();
            CAR_RIDERS.leave();
            BIKE_STUNTS.leave();
            demand = 0.0F;
            CarStunts.stop();
            vec3d4 = priv_hlf(
                minecraftclient,
                nameshelper$spec,
                CAR_RIDERS.yaw(1.0F) - 160.0F,
                new double[]{160.0, 0.0, -20.0, 20.0, 90.0, -90.0},
                (double)(nameshelper$spec.halfLength() * scale(nameshelper$spec)) + 1.1
            );
            priv_klf();
            intValue2 = 0;
        }
    }

    public static float[] devCamera() {
        return devCamera;
    }

    public static void devCamera(float[] var0) {
        devCamera = var0;
    }

    private static void priv_elf(String var0) {
        text3 = var0;
        intValue2 = 90;
    }

    private static Vec3d priv_rlf(float var0, float var1, float var2) {
        return CarRenderer.worldPoint(var0, var1, var2, 1.0F);
    }

    public static float demand() {
        return demand;
    }

    public static boolean wantsHop() {
        return wantsHop;
    }

    public static String notice() {
        return intValue2 > 0 ? text3 : "";
    }

    private static void priv_qlf(MinecraftClient var0) {
        NamesHelper.Spec nameshelper$spec = spec();
        if (RealisticCars.get().particles() && !(BIKE_STUNTS.rpm(1.0F) < 0.5F)) {
            for (Vector3f vector3f : nameshelper$spec.exhausts()) {
                Vec3d vec3dx = priv_rlf(vector3f.x, vector3f.y, vector3f.z - 0.05F);
                var0.world.addParticleClient(ParticleTypes.SMALL_FLAME, vec3dx.x, vec3dx.y, vec3dx.z, 0.0, 0.003, 0.0);
            }
        }
    }

    public static float crank(float var0) {
        return CAR_DRIVE.crank(var0);
    }

    public static float speedKmh(float var0) {
        return driving() ? CAR_DRIVE.speedKmh(var0) : 0.0F;
    }

    public static boolean driving() {
        return mounted() && available(MinecraftClient.getInstance());
    }

    public static void summon() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (available(minecraftclient)) {
            NamesHelper.Spec nameshelper$spec = spec();
            Vec3d vec3dx = priv_hlf(
                minecraftclient,
                nameshelper$spec,
                minecraftclient.player.getYaw(),
                new double[]{0.0, 45.0, -45.0, 90.0, -90.0, 180.0},
                Math.max(3.2, (double)(nameshelper$spec.halfLength() * scale(nameshelper$spec)) * 0.5 + 1.9)
            );
            if (vec3dx == null) {
                priv_ilf("Find a flat, open space to summon your ride");
            } else {
                priv_klf();
                CarStunts.stop();
                BIKE_STUNTS.reset();
                CAR_JUMP.reset();
                demand = 0.0F;
                vec3d2 = vec3dx;
                vec3d = vec3dx;
                CarPrompt.reset();
                vec3d4 = null;
                float f = minecraftclient.player.getYaw() + 160.0F;
                CAR_RIDERS.summon(f);
                CAR_DRIVE.reset(f);
                vec3d3 = minecraftclient.player.getEntityPos();
                priv_xlf(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.85F, 0.7F);
                if (RealisticCars.get().particles()) {
                    for (int i = 0; i < 28; i++) {
                        double d0 = (double)i * Math.PI * 2.0 / 28.0;
                        minecraftclient.world
                            .addParticleClient(
                                ParticleTypes.END_ROD,
                                vec3dx.x + Math.cos(d0) * 1.4,
                                vec3dx.y + 0.12,
                                vec3dx.z + Math.sin(d0) * 1.4,
                                0.0,
                                0.022,
                                0.0
                            );
                    }
                }

                intValue2 = 0;
            }
        }
    }

    private CarController() {
    }

    public static boolean mounted() {
        return visible() && CAR_RIDERS.riding();
    }

    public static void clear() {
        CAR_RIDERS.clear();
        BIKE_STUNTS.reset();
        CAR_JUMP.reset();
        CAR_DRIVE.reset(0.0F);
        demand = 0.0F;
        floatValue = 0.0F;
        CarStunts.stop();
        priv_klf();
        vec3d3 = null;
        vec3d4 = null;
        intValue2 = 0;
        CarPrompt.reset();
    }

    public static float scale(NamesHelper.Spec var0) {
        if (!var0.car()) {
            return 1.0F;
        } else {
            ClientPlayerEntity clientplayerentity = MinecraftClient.getInstance().player;
            float f = clientplayerentity == null ? 1.0F : Math.clamp(clientplayerentity.getScale(), 0.5F, 2.0F);
            return f * RealisticCars.get().carScale();
        }
    }

    public static void action() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (mounted() && controlsAvailable(minecraftclient)) {
            NamesHelper.Spec nameshelper$spec = spec();
            if (nameshelper$spec.kind() == NamesHelper.CarKind.BICYCLE) {
                CarStunts.horn();
            } else if (BIKE_STUNTS.action()) {
                CarStunts.stunt(nameshelper$spec);
                priv_elf(actionLabel());
            }
        }
    }

    public static float time(float var0) {
        return CAR_RIDERS.time(var0);
    }

    public static void shift(int var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (mounted() && controlsAvailable(minecraftclient) && BIKE_STUNTS.shift(var0)) {
            boolean flagx = !RealisticCars.get().manualGearbox();
            RealisticCars.get().manualGearbox(true);
            CarStunts.shift();
            priv_qlf(minecraftclient);
            if (flagx) {
                priv_ilf("Manual · Gear " + BIKE_STUNTS.gear());
            } else {
                priv_elf("Manual · Gear " + BIKE_STUNTS.gear());
            }
        }
    }

    public static boolean available(MinecraftClient var0) {
        return RealisticCars.get().isEnabled()
            && var0.world != null
            && var0.player != null
            && var0.player.isAlive()
            && !var0.player.isSpectator()
            && !var0.player.hasVehicle()
            && !var0.player.isSleeping()
            && !var0.player.isGliding()
            && !var0.player.isSwimming()
            && !var0.player.isSubmergedInWater();
    }

    public static NamesHelper.Spec spec() {
        String s = RealisticCars.get().style();
        if (spec == null || !s.equals(text)) {
            text = s;
            spec = NamesHelper.get(s);
        }

        return spec;
    }

    public static void frame(float var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (entering() && minecraftclient.player != null && minecraftclient.options.getPerspective().isFirstPerson()) {
            float f = minecraftclient.player.getPitch();
            minecraftclient.player.setPitch(f + (8.0F - f) * (1.0F - (float)Math.exp((double)(-var0 * 5.0F))));
        }
    }

    public static boolean visible() {
        return RealisticCars.get().isEnabled() && CAR_RIDERS.visible();
    }

    public static String style() {
        return spec().name();
    }

    public static void tick(MinecraftClient var0) {
        if (clientWorld != var0.world) {
            clear();
            clientWorld = var0.world;
        }

        if (!RealisticCars.get().isEnabled() || var0.world == null || var0.player == null || !var0.player.isAlive()) {
            clear();
        } else if (!available(var0)) {
            if (CAR_RIDERS.riding()) {
                dismount();
            }

            vec3d3 = var0.player.getEntityPos();
            CarStunts.stop();
        } else if (var0.isPaused()) {
            CarStunts.stop();
        } else {
            intValue++;
            if (intValue2 > 0) {
                intValue2--;
            }

            String s = RealisticCars.get().style();
            if (!s.equals(text)) {
                boolean flagx = CAR_RIDERS.visible();
                spec();
                if (flagx) {
                    clear();
                    summon();
                }
            }

            NamesHelper.Spec nameshelper$spec = spec();
            if (!s.equals(text2) && CarPipelines.acquire(nameshelper$spec.id()) != null) {
                text2 = s;
            }

            CarRenderer.warmUp();
            if (!CAR_RIDERS.visible()) {
                vec3d3 = var0.player.getEntityPos();
                CarStunts.stop();
            } else {
                Vec3d vec3dx = var0.player.getEntityPos();
                Vec3d vec3d1 = vec3d3 == null ? Vec3d.ZERO : vec3dx.subtract(vec3d3);
                double d0 = vec3d1.horizontalLength();
                if (vec3d3 != null && vec3dx.squaredDistanceTo(vec3d3) > 64.0) {
                    if (CAR_RIDERS.riding()) {
                        vec3d = vec3dx;
                        vec3d2 = vec3dx;
                        CAR_JUMP.reset();
                        CAR_DRIVE.reset(var0.player.getYaw());
                    }

                    vec3d3 = vec3dx;
                } else {
                    vec3d3 = vec3dx;
                    boolean flag1 = controlsAvailable(var0);
                    if (CAR_RIDERS.riding() && flag1 && var0.options.sneakKey.isPressed()) {
                        dismount();
                    }

                    boolean flag2x = entering();
                    if (flag2x
                        && !flag2
                        && nameshelper$spec.kind() == NamesHelper.CarKind.CAR
                        && CAR_RIDERS.boarding(1.0F) > (nameshelper$spec.x5() ? 0.9F : 0.62F)) {
                        flag2 = true;
                        priv_xlf(SoundEvents.BLOCK_IRON_DOOR_CLOSE, 0.72F, 0.55F);
                    }

                    if (CAR_RIDERS.riding() && !flag2x && !flag) {
                        flag = true;
                        CarStunts.start(nameshelper$spec);
                    }

                    if (CAR_RIDERS.riding() && var0.player.getAbilities().flying) {
                        dismount();
                    }

                    vec3d2 = vec3d;
                    boolean flag3 = var0.player.isOnGround() || !CAR_JUMP.airborne();
                    if (CAR_RIDERS.riding()) {
                        if (!nameshelper$spec.car() && !var0.isIntegratedServerRunning()) {
                            CAR_DRIVE.heading(var0.player.getYaw());
                        }

                        float f = flag1 && !flag2x && (nameshelper$spec.car() || var0.isIntegratedServerRunning())
                            ? (float)((var0.options.leftKey.isPressed() ? 1 : 0) - (var0.options.rightKey.isPressed() ? 1 : 0))
                            : 0.0F;
                        CAR_DRIVE.tick(0.05F, flag2x ? 0.0 : vec3d1.x, flag2x ? 0.0 : vec3d1.z, f, flag3, flag1 && !flag2x, nameshelper$spec);
                        CAR_RIDERS.tickDriving(0.05F, flag2x ? 0.0F : (float)(d0 * 20.0), CAR_DRIVE.yaw(1.0F), CAR_DRIVE.steering(1.0F), false);
                    } else {
                        CAR_RIDERS.tick(0.05F, 0.0F, CAR_RIDERS.yaw(1.0F), false);
                    }

                    float f2 = CAR_RIDERS.riding() && flag1 && !flag2x
                        ? (float)((var0.options.forwardKey.isPressed() ? 1 : 0) - (var0.options.backKey.isPressed() ? 1 : 0))
                        : 0.0F;
                    demand = f2;
                    int i = BIKE_STUNTS.gear();
                    BIKE_STUNTS.tick(
                        0.05F,
                        CAR_RIDERS.riding() && !flag2x,
                        nameshelper$spec,
                        f2,
                        CAR_RIDERS.riding() && !flag2x ? CAR_DRIVE.speed() : 0.0F,
                        CAR_DRIVE.signedDistance() * 20.0F,
                        -CAR_DRIVE.steering(1.0F),
                        RealisticCars.get().acceleration(),
                        RealisticCars.get().manualGearbox(),
                        CAR_JUMP.landing(1.0F)
                    );
                    if (BIKE_STUNTS.gear() != i && flag1) {
                        CarStunts.shift();
                        priv_qlf(var0);
                    }

                    indicatorClock += 0.05F;
                    wantsHop = var0.isIntegratedServerRunning()
                        && CAR_RIDERS.riding()
                        && !flag2x
                        && flag1
                        && var0.player.isOnGround()
                        && f2 != 0.0F
                        && priv_zlf(var0, nameshelper$spec, f2);
                    if (!CAR_RIDERS.riding()) {
                        if (vec3d4 != null) {
                            vec3d = vec3d.lerp(vec3d4, 0.22);
                            if (vec3d.squaredDistanceTo(vec3d4) < 4.0E-4) {
                                vec3d = vec3d4;
                                vec3d4 = null;
                            }
                        }

                        Vec3d vec3d2x = vec3d.subtract(vec3d2);
                        CAR_DRIVE.tick(0.05F, vec3d2x.x, vec3d2x.z, 0.0F, false, false, nameshelper$spec);
                        if (vec3dx.squaredDistanceTo(vec3d) > 16384.0) {
                            clear();
                        }
                    } else {
                        float f1 = CAR_RIDERS.boarding(1.0F);
                        if (f1 >= 0.999F) {
                            vec3d = vec3dx;
                        } else if (f1 > 0.8F || vec3dx.squaredDistanceTo(vec3d) < 0.09) {
                            vec3d = vec3d.lerp(vec3dx, 0.36);
                        }

                        if (flag1 && !flag2x) {
                            priv_dlf(var0, d0, nameshelper$spec);
                        }
                    }

                    if (CAR_RIDERS.visible()) {
                        CAR_JUMP.tick(
                            var0,
                            nameshelper$spec,
                            vec3d,
                            yaw(1.0F),
                            CAR_RIDERS.riding() ? vec3dx.y : (CAR_JUMP.ready() ? (double)CAR_JUMP.y(1.0F) : vec3d.y),
                            CAR_RIDERS.riding()
                        );
                        CarStunts.tick(
                            var0,
                            CAR_RIDERS.riding() && flag1 && !flag2x,
                            nameshelper$spec,
                            BIKE_STUNTS.rpm(1.0F),
                            BIKE_STUNTS.throttle(1.0F),
                            BIKE_STUNTS.startup(1.0F),
                            BIKE_STUNTS.gear(),
                            CAR_RIDERS.speed(),
                            BIKE_STUNTS.stunt(1.0F),
                            CAR_DRIVE.steering(1.0F)
                        );
                    }
                }
            }
        }
    }

    public static boolean entering() {
        return CAR_RIDERS.riding() && CAR_RIDERS.boarding(1.0F) < 1.0F;
    }

    public static float startup(float var0) {
        return BIKE_STUNTS.startup(var0);
    }

    public static Vec2f drivingInput(Vec2f var0) {
        if (!driving()) {
            return var0;
        } else {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (!minecraftclient.isIntegratedServerRunning() && !spec().car()) {
                return var0;
            } else if (!controlsAvailable(minecraftclient)) {
                return Vec2f.ZERO;
            } else if (entering()) {
                return priv_slf(minecraftclient);
            } else {
                CarDrive.Input cardrive$input = CAR_DRIVE.input(var0.y, minecraftclient.player.getYaw());
                return new Vec2f(cardrive$input.sideways(), cardrive$input.forward());
            }
        }
    }

    public static void boardAction() {
        if (controlsAvailable(MinecraftClient.getInstance()) && CAR_RIDERS.visible()) {
            interact();
        }
    }

    public static boolean controlsAvailable(MinecraftClient var0) {
        return available(var0)
            && var0.currentScreen == null
            && var0.getOverlay() == null
            && !var0.isPaused()
            && var0.isWindowFocused()
            && var0.mouse.isCursorLocked();
    }

    public static float actionCooldown() {
        return BIKE_STUNTS.cooldown();
    }

    public static String actionLabel() {
        return switch (spec().kind()) {
            case MOTORBIKE -> "Wheelie";
            case BICYCLE -> "Bell";
            default -> "Rev engine";
        };
    }

    public static void cycle() {
        clear();
        RealisticCars.get().nextStyle();
        spec();
        summon();
    }

    public static void pose(CarBodyPose var0, float var1) {
        NamesHelper.Spec nameshelper$spec = spec();
        var0.yaw = yaw(var1);
        var0.groundPitch = CAR_JUMP.pitch(var1);
        var0.groundRoll = CAR_JUMP.roll(var1);
        var0.bodyPitch = Math.clamp(BIKE_STUNTS.pitch(var1), -0.06F, 0.06F);
        var0.bodyRoll = BIKE_STUNTS.bank(var1);
        float f = (float)Math.sin((double)startup(var1) * Math.PI) * (float)Math.sin((double)(time(var1) * 32.0F)) * 0.006F;
        float f1 = nameshelper$spec.hasEngine() && mounted()
            ? (float)Math.sin((double)(time(var1) * 44.0F)) * 0.0014F * (1.0F - Math.min(1.0F, speed() / 3.0F))
            : 0.0F;
        var0.heave = BIKE_STUNTS.heave(var1)
            + f
            + f1
            + (nameshelper$spec.bike() ? 0.0F : (float)Math.sin((double)(time(var1) * 11.0F)) * 0.004F * Math.min(1.0F, speed() / 5.6F));
        float f2 = nameshelper$spec.kind() == NamesHelper.CarKind.MOTORBIKE ? 0.15F : (nameshelper$spec.kind() == NamesHelper.CarKind.BICYCLE ? -0.075F : 0.0F);
        var0.lean = -BIKE_STUNTS.lean(var1) + f2 * (1.0F - boarding(var1));
        var0.wheelie = nameshelper$spec.kind() == NamesHelper.CarKind.MOTORBIKE ? BIKE_STUNTS.stunt(var1) * 0.62F : 0.0F;
        var0.steer = CAR_DRIVE.steering(var1);
        float f3 = Math.clamp(boarding(var1), 0.0F, 1.0F);
        var0.door = (float)Math.sin(Math.PI * (double)f3) * (float)(!LIST.isEmpty() && !(LIST.getFirst().x >= 0.0F) ? -1 : 1);
        var0.wheelAngle = CAR_DRIVE.angleRadians(nameshelper$spec, var1);
        var0.crank = CAR_DRIVE.crank(var1);
        var0.swing = 0.0F;

        for (int i = 0; i < 4; i++) {
            var0.spin[i] = CAR_DRIVE.spin(i, var1);
            var0.travel[i] = CAR_JUMP.travel(i, var1);
        }

        var0.needleSpeed = speedKmh(var1);
        var0.needleRpm = rpm(var1);
    }

    public static float speed() {
        return CAR_RIDERS.speed();
    }

    public static float cameraYawOffset(float var0) {
        if (driving() && (spec().car() || MinecraftClient.getInstance().isIntegratedServerRunning())) {
            float f = CAR_DRIVE.yaw(var0) - floatValue;
            if (!entering()) {
                return f;
            } else {
                float f1 = Math.clamp((boarding(var0) - 0.08F) / 0.8F, 0.0F, 1.0F);
                return f * f1 * f1 * (3.0F - 2.0F * f1);
            }
        } else {
            return 0.0F;
        }
    }

    public static String boardKeyName() {
        return Keyboard.keyName(RealisticCars.get().boardKey());
    }

    public static float indicatorClock() {
        return indicatorClock;
    }

    public static int dashboardGear() {
        if (driving() && !(startup(1.0F) < 0.1F)) {
            if (CAR_DRIVE.signedDistance() >= -0.002F && (demand >= 0.0F || CAR_DRIVE.speedKmh(1.0F) >= 0.4F)) {
                return demand == 0.0F && CAR_DRIVE.speedKmh(1.0F) < 0.2F ? 0 : gear();
            } else {
                return -1;
            }
        } else {
            return 0;
        }
    }

    public static Vec3d renderPosition(float var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        Vec3d vec3dx = mounted() && CAR_RIDERS.boarding(1.0F) >= 0.999F && minecraftclient.player != null
            ? minecraftclient.player.getLerpedPos(var0)
            : vec3d2.lerp(vec3d, (double)Math.clamp(var0, 0.0F, 1.0F));
        return CAR_JUMP.ready() ? new Vec3d(vec3dx.x, (double)CAR_JUMP.y(var0), vec3dx.z) : vec3dx;
    }

    public static float stunt(float var0) {
        return BIKE_STUNTS.stunt(var0);
    }

    public static int gear() {
        return BIKE_STUNTS.gear();
    }

    public static float brake(float var0) {
        return BIKE_STUNTS.brake(var0);
    }

    public static float throttle(float var0) {
        return BIKE_STUNTS.throttle(var0);
    }

    public static float pedal(float var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (!mounted() || !controlsAvailable(minecraftclient)) {
            return 0.0F;
        } else if (RealisticCars.get().smoothThrottle() && minecraftclient.player.isOnGround() && !minecraftclient.player.getAbilities().flying) {
            boolean flagx = RealisticCars.get().manualGearbox();
            if (spec().car()) {
                return BIKE_STUNTS.pedal(var0, flagx);
            } else {
                return minecraftclient.isIntegratedServerRunning() ? var0 * BIKE_STUNTS.inputScale(flagx) : var0;
            }
        } else {
            return var0;
        }
    }

    public static float rpm(float var0) {
        return BIKE_STUNTS.rpm(var0);
    }

    public static Vector3f entryEye(float var0, Vector3f var1) {
        if (LIST.size() < 2) {
            return var1.set(spec().eye());
        } else {
            float f = Math.clamp(CAR_RIDERS.boarding(var0), 0.0F, 1.0F);
            int i = LIST.size() - 1;
            float f1 = f * f * (3.0F - 2.0F * f) * (float)i;
            int j = Math.min(i - 1, (int)f1);
            float f2 = f1 - (float)j;
            float f3 = f2 * f2;
            float f4 = f3 * f2;
            Vector3f vector3f = LIST.get(Math.max(0, j - 1));
            Vector3f vector3f1 = LIST.get(j);
            Vector3f vector3f2 = LIST.get(j + 1);
            Vector3f vector3f3 = LIST.get(Math.min(i, j + 2));
            return var1.set(
                priv_jlf(vector3f.x, vector3f1.x, vector3f2.x, vector3f3.x, f2, f3, f4),
                priv_jlf(vector3f.y, vector3f1.y, vector3f2.y, vector3f3.y, f2, f3, f4),
                priv_jlf(vector3f.z, vector3f1.z, vector3f2.z, vector3f3.z, f2, f3, f4)
            );
        }
    }

    public static float lean(float var0) {
        return BIKE_STUNTS.lean(var0);
    }

    public static void horn() {
        if (mounted() && controlsAvailable(MinecraftClient.getInstance())) {
            CarStunts.horn();
        }
    }

    public static float boarding(float var0) {
        float f = CAR_RIDERS.boarding(var0);
        return !(f <= 0.0F) && !(f >= 1.0F) && spec().car() ? f * f * (3.0F - 2.0F * f) : f;
    }

    public static boolean bike() {
        return spec().bike();
    }

    public static boolean canEnter() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        NamesHelper.Spec nameshelper$spec = spec();
        double d0 = Math.max(3.4, (double)(nameshelper$spec.halfLength() * scale(nameshelper$spec)) + 0.9);
        if (CAR_RIDERS.visible() && !CAR_RIDERS.riding() && available(minecraftclient) && !(minecraftclient.player.squaredDistanceTo(vec3d) > d0 * d0)) {
            Vec3d vec3dx = vec3d.add(0.0, 0.7, 0.0);
            BlockHitResult blockhitresult = minecraftclient.world
                .raycast(
                    new RaycastContext(minecraftclient.player.getEyePos(), vec3dx, ShapeType.COLLIDER, FluidHandling.NONE, minecraftclient.player)
                );
            return blockhitresult.getType() == Type.MISS || blockhitresult.getPos().squaredDistanceTo(vec3dx) < 0.25;
        } else {
            return false;
        }
    }

    public static float yaw(float var0) {
        return CAR_RIDERS.yaw(var0);
    }
}
