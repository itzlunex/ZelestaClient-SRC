package zelesta.topka.features.module.impl.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.GameMode;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.scoreboard.Team;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.BufferAllocator;
import zelesta.hud.gui.ModuleToast;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.render.BoxPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "AntiVanish",
    desc = "Detects vanished players",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AntiVanish extends Module {
    private static final Pattern PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,16}$");
    private static final long LONG_VALUE = 12000L;
    private static final long LONG_VALUE_2 = 3000L;
    private static final long LONG_VALUE_3 = 450L;
    private static final long LONG_VALUE_4 = 1200L;
    private static final long LONG_VALUE_5 = 20000L;
    public final BooleanSetting detectScoreboard = new BooleanSetting(this, "Scoreboard Desync", true);
    public final BooleanSetting watchSpectators = new BooleanSetting(this, "Spectator Watch", true);
    public final ModeSetting spectatorFilter = new ModeSetting(this, "Spectator Filter", "Everyone", "Staff list").setVisible(this.watchSpectators::getValue);
    public final StringSetting staffNames = new StringSetting(this, "Staff Names", "")
        .setVisible(() -> this.watchSpectators.getValue() && this.spectatorFilter.is("Staff list"));
    public final BooleanSetting spectatorLeaveAlert = new BooleanSetting(this, "Spectator Leave Alert", true).setVisible(this.watchSpectators::getValue);
    public final BooleanSetting detectSounds = new BooleanSetting(this, "Ghost Sounds", true);
    public final NumberSetting soundMaxDistance = new NumberSetting(this, "Sound Range", 48.0F, 10.0F, 96.0F, 2.0F);
    public final BooleanSetting soundAlert = new BooleanSetting(this, "Sound Alert", true);
    public final BooleanSetting chatAlert = new BooleanSetting(this, "Chat Alert", true);
    public final BooleanSetting renderGhostEsp = new BooleanSetting(this, "Ghost ESP", true);
    public final ModeSetting colorMode = new ModeSetting(this, "Color mode", "Red", "Theme", "Custom");
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -56764).setVisible(() -> this.colorMode.is("Custom"));
    public final ButtonSetting clearList = new ButtonSetting(this, "Clear List", this::priv_lmj);
    public final ButtonSetting showList = new ButtonSetting(this, "Show List", this::priv_mmj);
    private final Set<String> set = ConcurrentHashMap.newKeySet();
    private final List<AntiVanish.Data_nn> list = new CopyOnWriteArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(32768);
    private final Map<UUID, AntiVanish.Inner_mp> map = new HashMap<>();
    private final Map<UUID, Long> map2 = new HashMap<>();
    private final Set<UUID> set2 = new HashSet<>();
    private final Set<UUID> set3 = new HashSet<>();
    private final List<String> list2 = new ArrayList<>();
    private String text = "Switched to spectator";
    private String text2 = "";
    private Set<String> set4 = Set.of();
    private long longValue = 0L;
    private long longValue2 = 0L;
    private long longValue3 = 0L;
    private long longValue4 = 0L;
    private long longValue5 = 0L;

    public static AntiVanish get() {
        return Modules.get(AntiVanish.class);
    }

    private boolean priv_cmk(String var1) {
        for (AbstractClientPlayerEntity abstractclientplayerentity : mc.world.getPlayers()) {
            if (var1.equalsIgnoreCase(abstractclientplayerentity.getGameProfile().name())) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_ymj(String var1) {
        return this.spectatorFilter.is("Everyone") || this.priv_nmj().contains(var1.toLowerCase(Locale.ROOT));
    }

    private void priv_aamj() {
        long i = System.currentTimeMillis();
        if (i - this.longValue4 >= 200L && mc.getNetworkHandler() != null) {
            this.longValue4 = i;
            UUID uuid = mc.player.getUuid();
            this.set3.clear();

            for (PlayerListEntry playerlistentry : mc.getNetworkHandler().getPlayerList()) {
                if (playerlistentry.getProfile() != null) {
                    UUID uuid1 = playerlistentry.getProfile().id();
                    String s = playerlistentry.getProfile().name();
                    if (uuid1 != null && s != null && !uuid1.equals(uuid) && PATTERN.matcher(s).matches()) {
                        this.set3.add(uuid1);
                        boolean flag = playerlistentry.getGameMode() == GameMode.SPECTATOR;
                        AntiVanish.Inner_mp antivanish$inner_mp = this.map.get(uuid1);
                        if (antivanish$inner_mp == null) {
                            this.map.put(uuid1, new AntiVanish.Inner_mp(s, flag));
                            if (flag) {
                                this.priv_bbmj(uuid1, s, i < this.longValue ? "Already in spectator" : "Joined in spectator", i);
                            }
                        } else if (antivanish$inner_mp.spectator != flag) {
                            antivanish$inner_mp.spectator = flag;
                            if (flag) {
                                this.priv_bbmj(uuid1, s, "Switched to spectator", i);
                            } else {
                                this.priv_amk(uuid1, s, false);
                            }
                        }
                    }
                }
            }

            Iterator iterator = this.map.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                if (!this.set3.contains(entry.getKey())) {
                    if (((AntiVanish.Inner_mp)entry.getValue()).spectator) {
                        this.priv_amk((UUID)entry.getKey(), ((AntiVanish.Inner_mp)entry.getValue()).name, true);
                    }

                    iterator.remove();
                }
            }

            if (!this.list2.isEmpty() && (i - this.longValue3 >= 450L || i - this.longValue2 >= 1200L)) {
                this.priv_bmk();
            }
        }
    }

    private void priv_bbmj(UUID var1, String var2, String var3, long var4) {
        if (this.priv_ymj(var2)) {
            this.set2.add(var1);
            Long olong = this.map2.get(var1);
            if (olong == null || var4 - olong >= 20000L) {
                this.map2.put(var1, var4);
                if (this.list2.isEmpty()) {
                    this.longValue2 = var4;
                    this.text = var3;
                } else if (var3.equals("Switched to spectator") || var3.equals("Joined in spectator") && this.text.equals("Already in spectator")) {
                    this.text = var3;
                }

                this.longValue3 = var4;
                if (!this.list2.contains(var2)) {
                    this.list2.add(var2);
                }
            }
        }
    }

    private void priv_tmk() {
        if (System.currentTimeMillis() - this.longValue5 >= 1500L) {
            this.longValue5 = System.currentTimeMillis();
            if (mc.getNetworkHandler() != null) {
                Collection<PlayerListEntry> collection = mc.getNetworkHandler().getPlayerList();
                Collection<Team> collection1 = mc.world.getScoreboard().getTeams();

                for (Team team : collection1) {
                    for (String s : team.getPlayerList()) {
                        if (PATTERN.matcher(s).matches()) {
                            boolean flag = false;

                            for (PlayerListEntry playerlistentry : collection) {
                                if (playerlistentry.getProfile() != null && s.equalsIgnoreCase(playerlistentry.getProfile().name())) {
                                    flag = true;
                                    break;
                                }
                            }

                            if (!flag && !this.set.contains(s) && !this.priv_cmk(s)) {
                                this.set.add(s);
                                if (this.chatAlert.getValue()) {
                                    String s1 = team.getName();
                                    ChatUtil.addChatMessage("§c[AntiVanish] §ePlayer §f" + s + " §e(Team: " + s1 + ") is in §cVanish§e!");
                                }

                                if (this.soundAlert.getValue()) {
                                    mc.player.playSound(SoundEvents.ENTITY_ENDER_EYE_DEATH, 1.0F, 1.0F);
                                }
                            }
                        }
                    }
                }

                Iterator iterator = this.set.iterator();

                while (iterator.hasNext()) {
                    String s2 = (String)iterator.next();
                    boolean flag1 = false;

                    for (PlayerListEntry playerlistentry1 : collection) {
                        if (playerlistentry1.getProfile() != null && s2.equalsIgnoreCase(playerlistentry1.getProfile().name())) {
                            flag1 = true;
                            break;
                        }
                    }

                    boolean flag2 = false;

                    for (Team team1 : collection1) {
                        if (team1.getPlayerList().contains(s2)) {
                            flag2 = true;
                            break;
                        }
                    }

                    if (flag1 || !flag2 && !this.priv_jmk(s2, collection1)) {
                        iterator.remove();
                        if (this.chatAlert.getValue() && flag1) {
                            ChatUtil.addChatMessage("§c[AntiVanish] §ePlayer §f" + s2 + " §ereturned to tab.");
                        }
                    }
                }
            }
        }
    }

    private void priv_mmj() {
        if (this.set.isEmpty()) {
            ChatUtil.addChatMessage("§c[AntiVanish] §7List is empty.");
        } else {
            int j = this.set.size();
            String s = String.join("§7, §f", this.set);
            ChatUtil.addChatMessage("§c[AntiVanish] §e" + j + " vanished: §f" + s);
        }
    }

    private boolean priv_jmk(String var1, Collection<Team> var2) {
        for (Team team : var2) {
            for (String s : team.getPlayerList()) {
                if (s.equalsIgnoreCase(var1)) {
                    return true;
                }
            }
        }

        return false;
    }

    private void priv_bmk() {
        String s3 = this.text;
        String s2 = String.join(", ", this.list2);
        String s = s3 + ": " + s2;
        this.list2.clear();
        if (this.chatAlert.getValue()) {
            ChatUtil.addChatMessage("§c[AntiVanish] §e" + s);
        }

        ModuleToast.show(ModuleToast.Kind.INFO, "AntiVanish", s);
        if (this.soundAlert.getValue()) {
            mc.player.playSound(SoundEvents.ENTITY_ENDER_EYE_DEATH, 1.0F, 1.0F);
        }
    }

    private void priv_wmj() {
        this.set.clear();
        this.list.clear();
        this.map.clear();
        this.map2.clear();
        this.set2.clear();
        this.list2.clear();
        this.longValue = System.currentTimeMillis() + 3000L;
    }

    private Set<String> priv_nmj() {
        String s = this.staffNames.getValue();
        if (!s.equals(this.text2)) {
            HashSet hashset = new HashSet();

            for (String s1 : s.split("[,;\\s]+")) {
                if (!s1.isBlank()) {
                    hashset.add(s1.strip().toLowerCase(Locale.ROOT));
                }
            }

            this.text2 = s;
            this.set4 = hashset;
        }

        return this.set4;
    }

    private void priv_amk(UUID var1, String var2, boolean var3) {
        boolean flag = this.set2.remove(var1);
        this.list2.remove(var2);
        if (flag && this.spectatorLeaveAlert.getValue()) {
            String s = var2 + (var3 ? " left the server" : " left spectator");
            ChatUtil.addChatMessage("§c[AntiVanish] §7" + s);
            ModuleToast.show(ModuleToast.Kind.NEUTRAL, "AntiVanish", s);
        }
    }

    private static boolean priv_hmk(String var0) {
        return var0.startsWith("entity.player.") && !var0.contains("hurt") && !var0.contains("death")
            || var0.startsWith("block.chest.")
            || var0.startsWith("block.barrel.")
            || var0.startsWith("block.shulker_box.")
            || var0.startsWith("block.ender_chest.")
            || var0.startsWith("item.armor.equip");
    }

    private void priv_kmk(Vec3d var1, String var2) {
        if (this.isEnabled() && mc.player != null && mc.world != null) {
            double d0 = mc.player.getEyePos().distanceTo(var1);
            if (!(d0 > (double)this.soundMaxDistance.getValue().floatValue()) && !(d0 < 3.2)) {
                for (AbstractClientPlayerEntity abstractclientplayerentity : mc.world.getPlayers()) {
                    if (abstractclientplayerentity != mc.player && abstractclientplayerentity.squaredDistanceTo(var1) < 25.0) {
                        return;
                    }
                }

                long l = System.currentTimeMillis();

                for (AntiVanish.Data_nn antivanish$data_nn : this.list) {
                    if (l - antivanish$data_nn.timestamp < 4000L && antivanish$data_nn.pos.squaredDistanceTo(var1) < 16.0) {
                        return;
                    }
                }

                this.list.add(new AntiVanish.Data_nn(var1, var2, l));
                BlockPos blockpos = BlockPos.ofFloored(var1);
                if (this.chatAlert.getValue()) {
                    int i1 = blockpos.getX();
                    int k = blockpos.getZ();
                    int j = blockpos.getY();
                    ChatUtil.addChatMessage("§c[AntiVanish] §eGhost activity at §f" + i1 + ", " + j + ", " + k + " §7(" + var2 + ")");
                }

                if (this.soundAlert.getValue()) {
                    mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 1.0F, 0.5F);
                }
            }
        }
    }

    private void priv_lmj() {
        this.priv_wmj();
        ChatUtil.addChatMessage("AntiVanish list cleared.");
    }

    private int priv_dmk() {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Theme" -> GlassTheme.getVisualColor();
            case "Custom" -> this.customColor.getValue();
            default -> -56764;
        };
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (this.detectSounds.getValue() && !var1.isSend() && var1.getPacket() instanceof PlaySoundS2CPacket playsounds2cpacket) {
            String s = ((SoundEvent)playsounds2cpacket.getSound().value()).id().getPath().toLowerCase();
            if (priv_hmk(s)) {
                Vec3d vec3d = new Vec3d(playsounds2cpacket.getX(), playsounds2cpacket.getY(), playsounds2cpacket.getZ());
                mc.execute(() -> this.priv_kmk(vec3d, s));
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_wmj();
        this.longValue5 = 0L;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.watchSpectators.getValue()) {
                this.priv_aamj();
            }

            if (this.detectScoreboard.getValue()) {
                this.priv_tmk();
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (this.renderGhostEsp.getValue() && mc.player != null && !this.list.isEmpty()) {
            int i = this.priv_dmk();
            long j = System.currentTimeMillis();

            for (AntiVanish.Data_nn antivanish$data_nn : this.list) {
                long k = j - antivanish$data_nn.timestamp;
                if (k > 12000L) {
                    this.list.remove(antivanish$data_nn);
                } else {
                    float f = 1.0F - (float)k / 12000.0F;
                    int l = ColorUtil.replAlpha(i, f);
                    Box box = new Box(
                        antivanish$data_nn.pos.x - 0.4,
                        antivanish$data_nn.pos.y,
                        antivanish$data_nn.pos.z - 0.4,
                        antivanish$data_nn.pos.x + 0.4,
                        antivanish$data_nn.pos.y + 1.8,
                        antivanish$data_nn.pos.z + 0.4
                    );
                    BoxPipeline.draw(var1, this.bufferAllocator, box, l, true, true, true, 0.35F, 1.2F, 40, 220);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_wmj();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_wmj();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_nn(Vec3d pos, String sound, long timestamp) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_mp {
        public final String name;
        public boolean spectator;

        public Inner_mp(String var1, boolean var2) {
            this.name = var1;
            this.spectator = var2;
        }
    }
}
