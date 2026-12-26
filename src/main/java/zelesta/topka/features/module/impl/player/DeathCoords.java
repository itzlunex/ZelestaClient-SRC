package zelesta.topka.features.module.impl.player;

import java.util.ArrayDeque;
import java.util.Locale;
import java.util.Queue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.network.PlayerListEntry;
import zelesta.engine.Client;
import zelesta.topka.features.command.CommandManager;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.ChatUtil;

@ModuleInfo(
    name = "Death Coords",
    category = Category.PLAYER,
    desc = "Saves and shares death coords"
)
@Environment(EnvType.CLIENT)
public class DeathCoords extends Module {
    private final BooleanSetting selfChat = new BooleanSetting(this, "Self chat", true);
    private final BooleanSetting autoGPS = new BooleanSetting(this, "Auto GPS", false);
    private final BooleanSetting sendFriends = new BooleanSetting(this, "Send friends", false);
    private final NumberSetting friendDelay = new NumberSetting(this, "Friend delay", 7.0F, 3.0F, 15.0F, 1.0F).setVisible(this.sendFriends::getValue);
    private final Queue<String> queue = new ArrayDeque<>();
    private String text = "";
    private String text2 = "";
    private boolean flag;
    private long longValue;

    public static DeathCoords get() {
        return Modules.get(DeathCoords.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (mc.player.isAlive()) {
                this.flag = false;
            } else if (!this.flag) {
                this.flag = true;
                this.priv_zgm(mc.player.getBlockPos());
            }

            this.priv_sgm();
        } else {
            this.priv_rgm();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_rgm();
    }

    private void priv_rgm() {
        this.queue.clear();
        this.text = "";
        this.text2 = "";
        this.flag = false;
        this.longValue = 0L;
    }

    private void priv_sgm() {
        if (this.sendFriends.getValue() && !this.queue.isEmpty() && !this.text2.isBlank() && mc.player != null && mc.player.networkHandler != null) {
            long i = System.currentTimeMillis();
            if (i >= this.longValue) {
                while (!this.queue.isEmpty()) {
                    String s = this.queue.poll();
                    if (this.priv_xgm(s)) {
                        String s1 = this.text2;
                        mc.player.networkHandler.sendChatCommand("msg " + s + " " + s1);
                        this.longValue = i + (long)(this.friendDelay.getValue() * 1000.0F);
                        break;
                    }
                }
            }
        }
    }

    private void priv_zgm(BlockPos var1) {
        int i2 = var1.getX();
        int k = var1.getZ();
        int j = var1.getY();
        String s = "X: §a" + i2 + " §fY: §a" + j + " §fZ: §a" + k;
        this.text = "Died at §f" + s;
        int j2 = var1.getX();
        int j1 = var1.getZ();
        int i1 = var1.getY();
        this.text2 = "Died at X: " + j2 + " Y: " + i1 + " Z: " + j1;
        if (this.selfChat.getValue()) {
            ChatUtil.addChatMessage(this.text);
        }

        if (this.autoGPS.getValue() && Client.get().commandManager() != null) {
            CommandManager commandmanager = Client.get().commandManager();
            int l1 = var1.getZ();
            int k1 = var1.getX();
            commandmanager.handleMessage(".gps set " + k1 + " " + l1);
        }

        this.queue.clear();
        if (this.sendFriends.getValue()) {
            for (String s1 : Client.get().friendManager().getFriends()) {
                if (this.priv_xgm(s1)) {
                    this.queue.offer(s1);
                }
            }

            this.longValue = System.currentTimeMillis() + (long)(this.friendDelay.getValue() * 1000.0F);
        }
    }

    private boolean priv_xgm(String var1) {
        if (var1 != null && !var1.isBlank() && mc.player != null) {
            String s = var1.toLowerCase(Locale.ROOT);

            for (PlayerListEntry playerlistentry : mc.player.networkHandler.getPlayerList()) {
                if (playerlistentry.getProfile().name().toLowerCase(Locale.ROOT).equals(s)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_rgm();
    }
}
