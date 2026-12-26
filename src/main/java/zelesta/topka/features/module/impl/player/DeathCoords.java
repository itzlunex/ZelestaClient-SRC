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
    private final Queue<String> queue9 = new ArrayDeque<>();
    private String text = "";
    private String text2 = "";
    private boolean flag114;
    private long longValue15;

    public static DeathCoords get() {
        return Modules.get(DeathCoords.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            if (mc.player.isAlive()) {
                this.flag114 = false;
            } else if (!this.flag114) {
                this.flag114 = true;
                this.announceDeath(mc.player.getBlockPos());
            }

            this.sendNextMessage();
        } else {
            this.resetState();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    private void resetState() {
        this.queue9.clear();
        this.text = "";
        this.text2 = "";
        this.flag114 = false;
        this.longValue15 = 0L;
    }

    private void sendNextMessage() {
        if (this.sendFriends.getValue() && !this.queue9.isEmpty() && !this.text2.isBlank() && mc.player != null && mc.player.networkHandler != null) {
            long now = System.currentTimeMillis();
            if (now >= this.longValue15) {
                while (!this.queue9.isEmpty()) {
                    String friend = this.queue9.poll();
                    if (this.isPlayerOnline(friend)) {
                        String s1 = this.text2;
                        mc.player.networkHandler.sendChatCommand("msg " + friend + " " + s1);
                        this.longValue15 = now + (long)(this.friendDelay.getValue() * 1000.0F);
                        break;
                    }
                }
            }
        }
    }

    private void announceDeath(BlockPos blockPos) {
        int x = blockPos.getX();
        int z = blockPos.getZ();
        int y = blockPos.getY();
        String s = "X: §a" + x + " §fY: §a" + y + " §fZ: §a" + z;
        this.text = "Died at §f" + s;
        int x2 = blockPos.getX();
        int z2 = blockPos.getZ();
        int y2 = blockPos.getY();
        this.text2 = "Died at X: " + x2 + " Y: " + y2 + " Z: " + z2;
        if (this.selfChat.getValue()) {
            ChatUtil.addChatMessage(this.text);
        }

        if (this.autoGPS.getValue() && Client.get().commandManager() != null) {
            CommandManager commandManager = Client.get().commandManager();
            int z3 = blockPos.getZ();
            int x3 = blockPos.getX();
            commandManager.handleMessage(".gps set " + x3 + " " + z3);
        }

        this.queue9.clear();
        if (this.sendFriends.getValue()) {
            for (String friend : Client.get().friendManager().getFriends()) {
                if (this.isPlayerOnline(friend)) {
                    this.queue9.offer(friend);
                }
            }

            this.longValue15 = System.currentTimeMillis() + (long)(this.friendDelay.getValue() * 1000.0F);
        }
    }

    private boolean isPlayerOnline(String friend) {
        if (friend != null && !friend.isBlank() && mc.player != null) {
            String friend2 = friend.toLowerCase(Locale.ROOT);

            for (PlayerListEntry playerListEntry : mc.player.networkHandler.getPlayerList()) {
                if (playerListEntry.getProfile().name().toLowerCase(Locale.ROOT).equals(friend2)) {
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
        this.resetState();
    }
}
