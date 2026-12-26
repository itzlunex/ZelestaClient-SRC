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
    private static final Pattern PATTERN_5 = Pattern.compile("^[a-zA-Z0-9_]{3,16}$");
    private static final long LONG_VALUE_60 = 12000L;
    private static final long LONG_VALUE_61 = 3000L;
    private static final long LONG_VALUE_62 = 450L;
    private static final long LONG_VALUE_63 = 1200L;
    private static final long LONG_VALUE_64 = 20000L;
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
    public final ButtonSetting clearList = new ButtonSetting(this, "Clear List", this::clearList);
    public final ButtonSetting showList = new ButtonSetting(this, "Show List", this::printList);
    private final Set<String> set14 = ConcurrentHashMap.newKeySet();
    private final List<AntiVanish.Data_nn> list55 = new CopyOnWriteArrayList<>();
    private final BufferAllocator bufferAllocator51 = new BufferAllocator(32768);
    private final Map<UUID, AntiVanish.Inner_mp> map42 = new HashMap<>();
    private final Map<UUID, Long> map43 = new HashMap<>();
    private final Set<UUID> set15 = new HashSet<>();
    private final Set<UUID> set16 = new HashSet<>();
    private final List<String> list56 = new ArrayList<>();
    private String text = "Switched to spectator";
    private String staffNames2 = "";
    private Set<String> set17 = Set.of();
    private long longValue34 = 0L;
    private long lastTime64 = 0L;
    private long lastTime65 = 0L;
    private long lastTime66 = 0L;
    private long lastTime67 = 0L;

    public static AntiVanish get() {
        return Modules.get(AntiVanish.class);
    }

    private boolean isPlayerVisible(String text) {
        for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
            if (text.equalsIgnoreCase(player.getGameProfile().name())) {
                return true;
            }
        }

        return false;
    }

    private boolean passesSpectatorFilter(String name) {
        return this.spectatorFilter.is("Everyone") || this.staffNameSet().contains(name.toLowerCase(Locale.ROOT));
    }

    private void pollPlayerList() {
        long lastTime = System.currentTimeMillis();
        if (lastTime - this.lastTime66 >= 200L && mc.getNetworkHandler() != null) {
            this.lastTime66 = lastTime;
            UUID uuid = mc.player.getUuid();
            this.set16.clear();

            for (PlayerListEntry playerListEntry : mc.getNetworkHandler().getPlayerList()) {
                if (playerListEntry.getProfile() != null) {
                    UUID uuid2 = playerListEntry.getProfile().id();
                    String name = playerListEntry.getProfile().name();
                    if (uuid2 != null && name != null && !uuid2.equals(uuid) && PATTERN_5.matcher(name).matches()) {
                        this.set16.add(uuid2);
                        boolean spectator = playerListEntry.getGameMode() == GameMode.SPECTATOR;
                        AntiVanish.Inner_mp inner = this.map42.get(uuid2);
                        if (inner == null) {
                            this.map42.put(uuid2, new AntiVanish.Inner_mp(name, spectator));
                            if (spectator) {
                                this.reportSpectator(uuid2, name, lastTime < this.longValue34 ? "Already in spectator" : "Joined in spectator", lastTime);
                            }
                        } else if (inner.spectator != spectator) {
                            inner.spectator = spectator;
                            if (spectator) {
                                this.reportSpectator(uuid2, name, "Switched to spectator", lastTime);
                            } else {
                                this.handlePlayerLeft(uuid2, name, false);
                            }
                        }
                    }
                }
            }

            Iterator iterator = this.map42.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                if (!this.set16.contains(entry.getKey())) {
                    if (((AntiVanish.Inner_mp)entry.getValue()).spectator) {
                        this.handlePlayerLeft((UUID)entry.getKey(), ((AntiVanish.Inner_mp)entry.getValue()).name, true);
                    }

                    iterator.remove();
                }
            }

            if (!this.list56.isEmpty() && (lastTime - this.lastTime65 >= 450L || lastTime - this.lastTime64 >= 1200L)) {
                this.flushNotifications();
            }
        }
    }

    private void reportSpectator(UUID uuid, String name, String text, long lastTime) {
        if (this.passesSpectatorFilter(name)) {
            this.set15.add(uuid);
            Long olong = this.map43.get(uuid);
            if (olong == null || lastTime - olong >= 20000L) {
                this.map43.put(uuid, lastTime);
                if (this.list56.isEmpty()) {
                    this.lastTime64 = lastTime;
                    this.text = text;
                } else if (text.equals("Switched to spectator") || text.equals("Joined in spectator") && this.text.equals("Already in spectator")) {
                    this.text = text;
                }

                this.lastTime65 = lastTime;
                if (!this.list56.contains(name)) {
                    this.list56.add(name);
                }
            }
        }
    }

    private void pollTeams() {
        if (System.currentTimeMillis() - this.lastTime67 >= 1500L) {
            this.lastTime67 = System.currentTimeMillis();
            if (mc.getNetworkHandler() != null) {
                Collection<PlayerListEntry> playerList = mc.getNetworkHandler().getPlayerList();
                Collection<Team> teams = mc.world.getScoreboard().getTeams();

                for (Team team : teams) {
                    for (String s : team.getPlayerList()) {
                        if (PATTERN_5.matcher(s).matches()) {
                            boolean flag = false;

                            for (PlayerListEntry playerListEntry : playerList) {
                                if (playerListEntry.getProfile() != null && s.equalsIgnoreCase(playerListEntry.getProfile().name())) {
                                    flag = true;
                                    break;
                                }
                            }

                            if (!flag && !this.set14.contains(s) && !this.isPlayerVisible(s)) {
                                this.set14.add(s);
                                if (this.chatAlert.getValue()) {
                                    String name = team.getName();
                                    ChatUtil.addChatMessage("§c[AntiVanish] §ePlayer §f" + s + " §e(Team: " + name + ") is in §cVanish§e!");
                                }

                                if (this.soundAlert.getValue()) {
                                    mc.player.playSound(SoundEvents.ENTITY_ENDER_EYE_DEATH, 1.0F, 1.0F);
                                }
                            }
                        }
                    }
                }

                Iterator iterator = this.set14.iterator();

                while (iterator.hasNext()) {
                    String s2 = (String)iterator.next();
                    boolean flag1 = false;

                    for (PlayerListEntry playerListEntry : playerList) {
                        if (playerListEntry.getProfile() != null && s2.equalsIgnoreCase(playerListEntry.getProfile().name())) {
                            flag1 = true;
                            break;
                        }
                    }

                    boolean flag2 = false;

                    for (Team team : teams) {
                        if (team.getPlayerList().contains(s2)) {
                            flag2 = true;
                            break;
                        }
                    }

                    if (flag1 || !flag2 && !this.isInTeam(s2, teams)) {
                        iterator.remove();
                        if (this.chatAlert.getValue() && flag1) {
                            ChatUtil.addChatMessage("§c[AntiVanish] §ePlayer §f" + s2 + " §ereturned to tab.");
                        }
                    }
                }
            }
        }
    }

    private void printList() {
        if (this.set14.isEmpty()) {
            ChatUtil.addChatMessage("§c[AntiVanish] §7List is empty.");
        } else {
            int j = this.set14.size();
            String s = String.join("§7, §f", this.set14);
            ChatUtil.addChatMessage("§c[AntiVanish] §e" + j + " vanished: §f" + s);
        }
    }

    private boolean isInTeam(String text, Collection<Team> teams) {
        for (Team team : teams) {
            for (String s : team.getPlayerList()) {
                if (s.equalsIgnoreCase(text)) {
                    return true;
                }
            }
        }

        return false;
    }

    private void flushNotifications() {
        String text = this.text;
        String s2 = String.join(", ", this.list56);
        String text2 = text + ": " + s2;
        this.list56.clear();
        if (this.chatAlert.getValue()) {
            ChatUtil.addChatMessage("§c[AntiVanish] §e" + text2);
        }

        ModuleToast.show(ModuleToast.Kind.INFO, "AntiVanish", text2);
        if (this.soundAlert.getValue()) {
            mc.player.playSound(SoundEvents.ENTITY_ENDER_EYE_DEATH, 1.0F, 1.0F);
        }
    }

    private void resetState() {
        this.set14.clear();
        this.list55.clear();
        this.map42.clear();
        this.map43.clear();
        this.set15.clear();
        this.list56.clear();
        this.longValue34 = System.currentTimeMillis() + 3000L;
    }

    private Set<String> staffNameSet() {
        String staffNames = this.staffNames.getValue();
        if (!staffNames.equals(this.staffNames2)) {
            HashSet set = new HashSet();

            for (String s1 : staffNames.split("[,;\\s]+")) {
                if (!s1.isBlank()) {
                    set.add(s1.strip().toLowerCase(Locale.ROOT));
                }
            }

            this.staffNames2 = staffNames;
            this.set17 = set;
        }

        return this.set17;
    }

    private void handlePlayerLeft(UUID uuid, String name, boolean var3) {
        boolean flag = this.set15.remove(uuid);
        this.list56.remove(name);
        if (flag && this.spectatorLeaveAlert.getValue()) {
            String text = name + (var3 ? " left the server" : " left spectator");
            ChatUtil.addChatMessage("§c[AntiVanish] §7" + text);
            ModuleToast.show(ModuleToast.Kind.NEUTRAL, "AntiVanish", text);
        }
    }

    private static boolean isMovementSound(String path) {
        return path.startsWith("entity.player.") && !path.contains("hurt") && !path.contains("death")
            || path.startsWith("block.chest.")
            || path.startsWith("block.barrel.")
            || path.startsWith("block.shulker_box.")
            || path.startsWith("block.ender_chest.")
            || path.startsWith("item.armor.equip");
    }

    private void handleSound(Vec3d pos, String sound) {
        if (this.isEnabled() && mc.player != null && mc.world != null) {
            double distance = mc.player.getEyePos().distanceTo(pos);
            if (!(distance > (double)this.soundMaxDistance.getValue().floatValue()) && !(distance < 3.2)) {
                for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
                    if (player != mc.player && player.squaredDistanceTo(pos) < 25.0) {
                        return;
                    }
                }

                long now = System.currentTimeMillis();

                for (AntiVanish.Data_nn data : this.list55) {
                    if (now - data.timestamp < 4000L && data.pos.squaredDistanceTo(pos) < 16.0) {
                        return;
                    }
                }

                this.list55.add(new AntiVanish.Data_nn(pos, sound, now));
                BlockPos pos2 = BlockPos.ofFloored(pos);
                if (this.chatAlert.getValue()) {
                    int x = pos2.getX();
                    int z = pos2.getZ();
                    int y = pos2.getY();
                    ChatUtil.addChatMessage("§c[AntiVanish] §eGhost activity at §f" + x + ", " + y + ", " + z + " §7(" + sound + ")");
                }

                if (this.soundAlert.getValue()) {
                    mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 1.0F, 0.5F);
                }
            }
        }
    }

    private void clearList() {
        this.resetState();
        ChatUtil.addChatMessage("AntiVanish list cleared.");
    }

    private int alertColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Theme" -> GlassTheme.getVisualColor();
            case "Custom" -> this.customColor.getValue();
            default -> -56764;
        };
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (this.detectSounds.getValue() && !packetEvent.isSend() && packetEvent.getPacket() instanceof PlaySoundS2CPacket playSoundS2CPacket) {
            String path = ((SoundEvent)playSoundS2CPacket.getSound().value()).id().getPath().toLowerCase();
            if (isMovementSound(path)) {
                Vec3d pos = new Vec3d(playSoundS2CPacket.getX(), playSoundS2CPacket.getY(), playSoundS2CPacket.getZ());
                mc.execute(() -> this.handleSound(pos, path));
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
        this.lastTime67 = 0L;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            if (this.watchSpectators.getValue()) {
                this.pollPlayerList();
            }

            if (this.detectScoreboard.getValue()) {
                this.pollTeams();
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (this.renderGhostEsp.getValue() && mc.player != null && !this.list55.isEmpty()) {
            int alertColor = this.alertColor();
            long now = System.currentTimeMillis();

            for (AntiVanish.Data_nn data : this.list55) {
                long elapsed = now - data.timestamp;
                if (elapsed > 12000L) {
                    this.list55.remove(data);
                } else {
                    float alpha = 1.0F - (float)elapsed / 12000.0F;
                    int currentColor = ColorUtil.replAlpha(alertColor, alpha);
                    Box box = new Box(
                        data.pos.x - 0.4,
                        data.pos.y,
                        data.pos.z - 0.4,
                        data.pos.x + 0.4,
                        data.pos.y + 1.8,
                        data.pos.z + 0.4
                    );
                    BoxPipeline.draw(renderEvent, this.bufferAllocator51, box, currentColor, true, true, true, 0.35F, 1.2F, 40, 220);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_nn(Vec3d pos, String sound, long timestamp) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_mp {
        public final String name;
        public boolean spectator;

        public Inner_mp(String name, boolean spectator) {
            this.name = name;
            this.spectator = spectator;
        }
    }
}
