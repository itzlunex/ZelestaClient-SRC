package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import zelesta.engine.Client;
import zelesta.hud.module.impl.hud.NotificationsHudModule;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.features.module.impl.combat.AutoGApple;
import zelesta.topka.features.module.impl.combat.AutoSoup;
import zelesta.topka.features.module.impl.combat.AutoTotem;
import zelesta.topka.features.module.impl.combat.NoServerDesync;
import zelesta.topka.features.module.impl.combat.NoServerPack;
import zelesta.topka.features.module.impl.combat.NoSlotChange;
import zelesta.topka.features.module.impl.player.ClickHelper;
import zelesta.topka.features.module.impl.player.GhostHand;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Component;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class NeuroRecorder extends Component {
    private static final double DOUBLE_VALUE = 8.0;
    private static final double DOUBLE_VALUE_2 = 10.0;
    private static final double DOUBLE_VALUE_3 = 6.0;
    private static final double DOUBLE_VALUE_4 = 14.0;
    private static final float FLOAT_VALUE = 60.0F;
    private static final float FLOAT_VALUE_2 = 100.0F;
    private static final double DOUBLE_VALUE_5 = 4.5;
    private static final float FLOAT_VALUE_3 = 25.0F;
    private static final int INT_VALUE = 100;
    private static final int INT_VALUE_2 = 10;
    private static final String NEURO_RECORDING = "Neuro recording";
    private static final int INT_VALUE_3 = 600;
    public static final int MIN_PART_FRAMES = 40;
    public static final int MIN_SESSION_FRAMES = 600;
    private static final Set<Class<? extends Module>> SET = Set.of(
        AutoTotem.class, AutoGApple.class, AutoSoup.class, NoServerPack.class, NoSlotChange.class, NoServerDesync.class
    );
    private static final Set<Class<? extends Module>> SET_2 = Set.of(GhostHand.class, ClickHelper.class);
    private static final List<NeuroFrame> LIST = new ArrayList<>();
    private static final List<Module> LIST_2 = new ArrayList<>();
    private static boolean recording;
    private static boolean flag;
    private static int intValue;
    private static boolean flag2;
    private static int intValue2 = -1073741824;
    private static int attackCount;
    private static int fightCount;
    private static LivingEntity livingEntity;
    private static NeuroDummy neuroDummy;

    public NeuroRecorder() {
        ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var1, var2) -> this.priv_ien());
    }

    public static int start() {
        return start(null);
    }

    public static int start(NeuroDummy var0) {
        LIST.clear();
        intValue = 0;
        flag = false;
        attackCount = 0;
        fightCount = 0;
        livingEntity = null;
        flag2 = false;
        intValue2 = -1073741824;
        recording = true;
        neuroDummy = var0;
        AttackAura.target = null;

        for (Module module : Client.get().moduleManager().values()) {
            boolean flagx = module.getCategory() == Category.COMBAT && !SET.contains(module.getClass());
            if ((flagx || SET_2.contains(module.getClass())) && !module.isSuppressed()) {
                module.setSuppressed(true);
                LIST_2.add(module);
            }
        }

        return LIST_2.size();
    }

    public static int stop() throws IOException {
        recording = false;
        neuroDummy = null;
        livingEntity = null;
        flag2 = false;

        for (Module module : LIST_2) {
            module.setSuppressed(false);
        }

        LIST_2.clear();
        if (!NeuroManager.isTraining()) {
            NotificationsHudModule.setProgress(null);
        }

        try {
            boolean flagx = intValue + LIST.size() >= 600;
            if (flagx && LIST.size() >= 40) {
                priv_xen();
            }
        } finally {
            LIST.clear();
        }

        return intValue;
    }

    public static int pendingFrames() {
        return LIST.size();
    }

    public static boolean isPracticing() {
        return neuroDummy != null;
    }

    public static boolean isRecording() {
        return recording;
    }

    public static int attackCount() {
        return attackCount;
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (recording && mc.player != null && mc.world != null) {
            if (neuroDummy != null && neuroDummy != NeuroDummy.get()) {
                this.priv_ien();
            } else {
                LivingEntity livingentity = mc.currentScreen == null && mc.player.isAlive() && !RotationComponent.isRotating() ? priv_uen() : null;
                if (livingentity == null) {
                    livingEntity = null;
                    if (mc.player.age - intValue2 > 5) {
                        flag2 = false;
                    }

                    if (mc.player.age % 10 == 0 && !NeuroManager.isTraining()) {
                        priv_oen();
                    }
                } else {
                    boolean flagx = flag2;
                    flag2 = false;
                    if (livingentity != livingEntity) {
                        livingEntity = livingentity;
                        fightCount++;
                    }

                    LIST.add(NeuroCalibration.frame(livingentity, flagx));
                    if (flagx) {
                        attackCount++;
                    }

                    if (LIST.size() >= 600 && !flag) {
                        priv_een();
                    }

                    if (mc.player.age % 10 == 0 && !NeuroManager.isTraining()) {
                        priv_oen();
                    }
                }
            }
        }
    }

    public static int fightCount() {
        return fightCount;
    }

    public static int frameCount() {
        return intValue + LIST.size();
    }

    private static void priv_xen() throws IOException {
        NeuroManager.saveRecord(LIST);
        intValue = intValue + LIST.size();
        LIST.clear();
    }

    private static float priv_ven(LivingEntity var0) {
        Rotation rotation = Rotation.between(mc.player.getEyePos(), var0.getBoundingBox().getCenter());
        return (float)Math.hypot(
            (double)MathHelper.wrapDegrees(rotation.yaw - mc.player.getYaw()), (double)(rotation.pitch - mc.player.getPitch())
        );
    }

    private static void priv_oen() {
        int i = frameCount() / 20;
        String s = String.format(Locale.ROOT, "%d:%02d", i / 60, i % 60);
        String s1 = frameCount() < 600 ? s + " / min 0:30" : s;
        NotificationsHudModule.setProgress(
            new NotificationsHudModule.Progress("Neuro recording", s1, -1.0F, String.format(Locale.ROOT, "%d hits | %d fights", attackCount, fightCount))
        );
    }

    private static LivingEntity priv_uen() {
        if (neuroDummy != null) {
            double d0 = (double)mc.player.distanceTo(neuroDummy);
            if (livingEntity == neuroDummy) {
                return d0 <= 14.0 ? neuroDummy : null;
            } else {
                return d0 <= 6.0 && priv_ven(neuroDummy) <= 60.0F && mc.player.canSee(neuroDummy) ? neuroDummy : null;
            }
        } else {
            boolean flagx = mc.player.age - intValue2 <= 100 || mc.player.hurtTime > 0;
            if (livingEntity == null
                || !livingEntity.isAlive()
                || livingEntity.isRemoved()
                || !((double)mc.player.distanceTo(livingEntity) <= 10.0)
                || !flagx && (!((double)mc.player.distanceTo(livingEntity) <= 8.0) || !(priv_ven(livingEntity) <= 100.0F))) {
                PlayerEntity playerentity = null;
                float f = 60.0F;

                for (PlayerEntity playerentity1 : mc.world.getPlayers()) {
                    if (playerentity1 != mc.player
                        && !(playerentity1 instanceof NeuroDummy)
                        && playerentity1.isAlive()
                        && !((double)mc.player.distanceTo(playerentity1) > 8.0)) {
                        float f1 = priv_ven(playerentity1);
                        boolean flag1 = flagx || (double)mc.player.distanceTo(playerentity1) <= 4.5 && f1 <= 25.0F;
                        if (flag1 && f1 < f) {
                            f = f1;
                            playerentity = playerentity1;
                        }
                    }
                }

                return playerentity;
            } else {
                return livingEntity;
            }
        }
    }

    public static void onDummyHit(NeuroDummy var0) {
        if (neuroDummy == var0 && mc.player != null) {
            intValue2 = mc.player.age;
            flag2 = true;
            livingEntity = var0;
        }
    }

    private void priv_ien() {
        NeuroDummy.remove();
        if (neuroDummy != null) {
            try {
                stop();
            } catch (IOException var2) {
                ChatUtil.addChatMessage("§cNeuro: could not save dummy practice: " + var2.getMessage());
            }
        }

        intValue2 = -1073741824;
        flag2 = false;
        livingEntity = null;
    }

    private static void priv_een() {
        try {
            priv_xen();
        } catch (IOException var1) {
            flag = true;
            ChatUtil.addChatMessage("§cNeuro: autosave failed, the rest is kept in memory until §f.neuro stop§c: " + var1.getMessage());
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_ien();
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (recording && neuroDummy == null && mc.player != null) {
            intValue2 = mc.player.age;
            flag2 = true;
            if (var1.getTarget() instanceof PlayerEntity playerentity && playerentity != mc.player) {
                livingEntity = playerentity;
            }
        }
    }
}
