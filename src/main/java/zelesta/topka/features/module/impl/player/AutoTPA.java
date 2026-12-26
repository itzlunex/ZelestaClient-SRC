package zelesta.topka.features.module.impl.player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.hud.gui.ModuleToast;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.roles.CommandBudget;
import zelesta.topka.other.utils.roles.PlayerNames;
import zelesta.topka.other.utils.roles.TpaReplies;

@ModuleInfo(
    name = "Auto TPA",
    desc = "Auto TPA requester",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public final class AutoTPA extends Module {
    private static final double DOUBLE_VALUE_98 = 5.0;
    private static final double DOUBLE_VALUE_99 = 32.0;
    private static final int INT_VALUE_78 = 5;
    private static final int INT_VALUE_79 = 40;
    private static final int INT_VALUE_80 = 6000;
    private static final int INT_VALUE_81 = 12000;
    private static final int INT_VALUE_82 = 3600;
    private static final int INT_VALUE_83 = 600;
    private static final int INT_VALUE_84 = 100;
    private static final int INT_VALUE_85 = 8;
    private static final Pattern PATTERN_2 = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private final StringSetting players = new StringSetting(this, "Players", "");
    private final ModeSetting request = new ModeSetting(this, "Request", "TPA", "TPAHere");
    private final BooleanSetting media = new BooleanSetting(this, "Media", false);
    private final BooleanSetting staff = new BooleanSetting(this, "Staff", false);
    private final BooleanSetting fullSpeed = new BooleanSetting(this, "Full Speed", true).setVisible(this::usesRoles);
    private final NumberSetting interval = new NumberSetting(this, "Interval", 3.0F, 1.0F, 60.0F, 0.5F).setVisible(() -> !this.isFastMode());
    private final NumberSetting humanize = new NumberSetting(this, "Humanize", 0.25F, 0.0F, 0.5F, 0.05F).setVisible(() -> !this.isFastMode());
    private final ModeSetting whileMoving = new ModeSetting(this, "While Moving", "Wait", "Pause");
    private final BooleanSetting stopWhenTogether = new BooleanSetting(this, "Stop When Together", true);
    private final BooleanSetting notify = new BooleanSetting(this, "Notify", false);
    private final Random random3 = new Random();
    private final PlayerNames playerNames = new PlayerNames();
    private final TpaReplies tpaReplies2 = new TpaReplies();
    private final Map<String, Integer> map12 = new HashMap<>();
    private final Map<String, Integer> map13 = new HashMap<>();
    private final ArrayDeque<AutoTPA.Data_ha> arrayDeque4 = new ArrayDeque<>();
    private final Map<String, Integer> map14 = new HashMap<>();
    private final Map<String, CommandBudget.Status> map15 = new HashMap<>();
    private final Map<String, Double> map16 = new HashMap<>();
    private final Set<String> set7 = new HashSet<>();
    private final Set<String> set8 = new HashSet<>();
    private int tick2;
    private int intValue93;
    private int intValue94;
    private int intValue95;
    private int intValue96;
    private int intValue97;
    private int intValue98;
    private int intValue99;
    private boolean flag110;
    private boolean flag111;
    private boolean flag112;
    private boolean flag113;

    public AutoTPA() {
        ClientReceiveMessageEvents.GAME.register(this::onChatMessage);
        ClientReceiveMessageEvents.GAME_CANCELED.register(this::onChatMessage);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.flag111) {
            moveInputEvent.setInput(new PlayerInput(false, false, false, false, false, false, false));
            moveInputEvent.setForward(0.0F);
            moveInputEvent.setStrafe(0.0F);
        }
    }

    private String chooseNextPlayer(List<String> list) {
        String name = null;
        int maxValue = Integer.MAX_VALUE;

        for (String configuredName : list) {
            String s2 = CommandBudget.key(configuredName);
            int orDefault = this.map12.getOrDefault(s2, -1);
            if (orDefault < maxValue) {
                Integer integer = this.map13.get(s2);
                if ((integer == null || this.tick2 - integer >= this.intValue98) && !this.isWithinDistance(s2, 32.0)) {
                    name = configuredName;
                    maxValue = orDefault;
                }
            }
        }

        return name;
    }

    private boolean isFastMode() {
        return this.usesRoles() && this.fullSpeed.getValue();
    }

    private boolean isWithinDistance(String text, double var2) {
        Double d0 = this.map16.get(text);
        return d0 != null && d0 <= var2 * var2;
    }

    private void sendRequest(String configuredName) {
        String text = (this.request.is("TPAHere") ? "tpahere " : "tpa ") + configuredName;
        if (this.tpaReplies2.send(mc, text)) {
            String s1 = CommandBudget.key(configuredName);
            Integer integer = this.map12.put(s1, this.intValue94++);
            Integer integer1 = this.map13.put(s1, this.tick2);
            this.arrayDeque4.addLast(new AutoTPA.Data_ha(s1, this.tick2, integer1 == null ? -1 : integer1, integer == null ? -1 : integer));
            this.intValue93 = this.isFastMode() ? 8 : this.nextInterval();
            if (this.notify.getValue()) {
                this.notifyUser("Sent /" + text);
            }
        }
    }

    private AutoTPA.Data_ha takeRequestFor(CommandBudget.Read read) {
        if (read.name() != null) {
            String s = CommandBudget.key(read.name());
            AutoTPA.Data_ha data;
            if (this.arrayDeque4.stream().anyMatch(data2 -> data2.key().equals(s))) {
                while ((data = this.arrayDeque4.pollFirst()) != null) {
                    if (data.key().equals(s)) {
                        return data;
                    }
                }
            }
        }

        return this.arrayDeque4.pollFirst();
    }

    private void onChatMessage(Text text, boolean var2) {
        if (!var2 && !this.arrayDeque4.isEmpty() && this.isEnabled()) {
            CommandBudget.Read read = CommandBudget.read(text.getString());
            if (read != null) {
                AutoTPA.Data_ha data = this.takeRequestFor(read);
                if (data != null) {
                    String s = data.key();
                    this.map15.put(s, read.kind());
                    switch (read.kind()) {
                        case SENT:
                        default:
                            break;
                        case OFF:
                            this.map14.put(s, this.tick2 + 12000);
                            break;
                        case OFFLINE:
                            this.map14.put(s, this.tick2 + 3600);
                            break;
                        case UNSAFE:
                            this.map14.put(s, this.tick2 + 600);
                            break;
                        case COOLDOWN:
                            this.undoRequest(data);
                            this.map15.remove(s);
                            this.map13.put(s, this.tick2);
                            int i = data.previousTick() >= 0 ? data.tick() - data.previousTick() : 1200;
                            this.intValue98 = Math.min(6000, Math.max(this.intValue98, i * 3 / 2 + 100));
                            break;
                        case WAIT:
                            this.undoRequest(data);
                            this.map15.remove(s);
                            this.intValue97 = Math.max(this.intValue97, this.tick2 + (int)Math.ceil(read.seconds() * 20.0) + 2);
                    }
                }
            }
        }
    }

    private List<String> configuredNames() {
        ArrayList list = new ArrayList();

        for (String s : this.players.getValue().split("[,;\\s]+")) {
            if (!s.isBlank()) {
                list.add(s.strip());
            }
        }

        return list;
    }

    private void refreshNames() {
        if (!this.usesRoles()) {
            this.intValue99 = 0;
        } else {
            if (--this.intValue95 <= 0) {
                this.intValue95 = 5;
                this.playerNames.read(mc, this.media.getValue(), this.staff.getValue());
            }

            if (this.intValue96 > 0) {
                this.intValue96--;
            } else {
                int i = (this.media.getValue() ? 1 : 0) | (this.staff.getValue() ? 2 : 0);
                if (i != this.intValue99) {
                    this.intValue99 = i;
                    this.notifyUser(this.statusText(i));
                }
            }
        }
    }

    private void expireRequests() {
        while (!this.arrayDeque4.isEmpty() && this.tick2 - this.arrayDeque4.peekFirst().tick() > 100) {
            this.arrayDeque4.pollFirst();
        }
    }

    private void updateDistances(ClientPlayerEntity player) {
        this.map16.clear();

        for (PlayerEntity player2 : mc.world.getPlayers()) {
            if (player2 != player) {
                double squaredDistance = player2.squaredDistanceTo(player);
                if (squaredDistance <= 1024.0) {
                    this.map16.put(CommandBudget.key(player2.getGameProfile().name()), squaredDistance);
                }
            }
        }
    }

    private void reportProgress(List<String> list) {
        if (!this.flag110 && !this.map15.isEmpty() && this.arrayDeque4.isEmpty()) {
            for (String configuredName : list) {
                String s1 = CommandBudget.key(configuredName);
                if (!this.map15.containsKey(s1) && !this.isWithinDistance(s1, 32.0)) {
                    return;
                }
            }

            this.flag110 = true;
            int i = 0;
            int j = 0;

            for (CommandBudget.Status status : this.map15.values()) {
                if (status == CommandBudget.Status.SENT) {
                    i++;
                } else if (status == CommandBudget.Status.OFF) {
                    j++;
                }
            }

            this.notifyUser("Everyone asked: " + i + " got it, " + j + " have requests off");
        }
    }

    private void undoRequest(AutoTPA.Data_ha data) {
        String s = data.key();
        if (data.previousTurn() < 0) {
            this.map12.remove(s);
        } else {
            this.map12.put(s, data.previousTurn());
        }

        if (data.previousTick() < 0) {
            this.map13.remove(s);
        } else {
            this.map13.put(s, data.previousTick());
        }
    }

    private List<String> collectCandidates(ClientPlayerEntity player) {
        String s = player.getGameProfile().name();
        LinkedHashMap map = new LinkedHashMap();

        for (String configuredName : this.configuredNames()) {
            if (!PATTERN_2.matcher(configuredName).matches()) {
                if (this.set8.add(CommandBudget.key(configuredName))) {
                    this.notifyUser(configuredName + ": use 3-16 letters, digits or _");
                }
            } else if (this.isEligible(configuredName, s)) {
                map.put(CommandBudget.key(configuredName), configuredName);
            }
        }

        if (this.usesRoles()) {
            for (String name : this.playerNames.names()) {
                if (PATTERN_2.matcher(name).matches() && this.isEligible(name, s)) {
                    map.putIfAbsent(CommandBudget.key(name), name);
                }
            }
        }

        return new ArrayList<>(map.values());
    }

    private boolean usesRoles() {
        return this.media.getValue() || this.staff.getValue();
    }

    private void notifyUser(String text) {
        ModuleToast.show(ModuleToast.Kind.INFO, "Auto TPA", text);
    }

    private boolean handleArrivals(List<String> list) {
        boolean flagx = this.request.is("TPAHere");

        for (String configuredName : list) {
            String s1 = CommandBudget.key(configuredName);
            if (this.map12.containsKey(s1) && this.isWithinDistance(s1, flagx ? 32.0 : 5.0)) {
                this.set7.add(s1);
                this.map12.remove(s1);
                if (!flagx) {
                    this.notifyUser("You're with " + configuredName);
                    if (this.stopWhenTogether.getValue()) {
                        this.setEnabled(false);
                        return true;
                    }
                } else {
                    if (this.stopWhenTogether.getValue() && list.size() - this.countAccepted(list) == 0) {
                        this.notifyUser(list.size() == 1 && this.set7.size() == 1 ? "You're with " + configuredName : "Everyone is with you");
                        this.setEnabled(false);
                        return true;
                    }

                    this.notifyUser(configuredName + " is with you");
                }
            }
        }

        return false;
    }

    private int nextInterval() {
        double d0 = 1.0 + (this.random3.nextDouble() * 2.0 - 1.0) * (double)this.humanize.getValue().floatValue();
        return (int)Math.max(1L, Math.round((double)this.interval.getValue().floatValue() * 20.0 * d0));
    }

    private String statusText(int var1) {
        if (this.playerNames.names().isEmpty()) {
            return "Nobody with that role is online yet";
        } else {
            String var10000;
            switch (var1) {
                case 1:
                    int media = this.playerNames.media();
                    var10000 = "Found " + media + " media";
                    break;
                case 2:
                    int staff = this.playerNames.staff();
                    var10000 = "Found " + staff + " staff";
                    break;
                default:
                    int media2 = this.playerNames.media();
                    int staff2 = this.playerNames.staff();
                    var10000 = "Found " + staff2 + " staff and " + media2 + " media";
            }

            return var10000;
        }
    }

    private boolean isEligible(String configuredName, String text) {
        String s = CommandBudget.key(configuredName);
        if (!configuredName.equalsIgnoreCase(text) && !this.set7.contains(s)) {
            Integer integer = this.map14.get(s);
            if (integer == null) {
                return true;
            } else if (this.tick2 < integer) {
                return false;
            } else {
                this.map14.remove(s);
                return true;
            }
        } else {
            return false;
        }
    }

    private int countAccepted(List<String> list) {
        int i = 0;

        for (String configuredName : list) {
            if (this.set7.contains(CommandBudget.key(configuredName))) {
                i++;
            }
        }

        return i;
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        this.tpaReplies2.tick();
        this.tick2++;
        ClientPlayerEntity player = mc.player;
        if (player != null && mc.world != null) {
            this.refreshNames();
            this.expireRequests();
            this.updateDistances(player);
            List list = this.collectCandidates(player);
            if (list.isEmpty()) {
                this.flag111 = false;
            } else if (!this.handleArrivals(list)) {
                this.reportProgress(list);
                if (this.isFastMode() && this.intValue93 > 8) {
                    this.intValue93 = 8;
                }

                if (this.intValue93 > 0) {
                    this.intValue93--;
                } else {
                    String nextPlayer = this.tick2 < this.intValue97 ? null : this.chooseNextPlayer(list);
                    if (nextPlayer == null) {
                        this.flag111 = false;
                    } else {
                        switch (this.tpaReplies2.status(mc)) {
                            case READY:
                                this.sendRequest(nextPlayer);
                                this.flag111 = false;
                                break;
                            case MOVING:
                                if (this.whileMoving.is("Pause")) {
                                    this.flag111 = true;
                                } else if (!this.flag112) {
                                    this.flag112 = true;
                                    this.notifyUser("Sends once you stand still");
                                }
                                break;
                            case CHAT_HIDDEN:
                                if (!this.flag113) {
                                    this.flag113 = true;
                                    this.notifyUser("Can't send while your chat is hidden");
                                }
                                break;
                            default:
                                this.flag111 = false;
                        }
                    }
                }
            }
        } else {
            this.flag111 = false;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (packetEvent.isSend()) {
            this.tpaReplies2.packetSent(packetEvent.getPacket());
        } else {
            this.tpaReplies2.packetReceived(packetEvent.getPacket());
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.flag111 = false;
        this.intValue93 = 0;
        this.playerNames.clear();
        this.intValue95 = 0;
        this.intValue96 = 40;
        this.intValue99 = 0;
        this.arrayDeque4.clear();
        this.map14.clear();
        this.intValue97 = 0;
        this.intValue98 = 0;
        this.tpaReplies2.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag111 = false;
        this.playerNames.clear();
        this.arrayDeque4.clear();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.intValue93 = 0;
        this.intValue94 = 0;
        this.intValue95 = 0;
        this.intValue96 = 0;
        this.intValue97 = 0;
        this.intValue98 = 0;
        this.map12.clear();
        this.map13.clear();
        this.arrayDeque4.clear();
        this.map14.clear();
        this.map15.clear();
        this.set7.clear();
        this.set8.clear();
        this.intValue99 = 0;
        this.flag110 = false;
        this.flag112 = false;
        this.flag113 = false;
        if (this.configuredNames().isEmpty() && !this.usesRoles()) {
            this.notifyUser("Choose players, Media or Staff first");
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ha(String key, int tick, int previousTick, int previousTurn) {
    }
}
