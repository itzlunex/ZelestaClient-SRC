package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.other.ServerUtil;
import zelesta.topka.other.utils.other.SimpleTimer;

@ModuleInfo(
    name = "Auto Leave",
    desc = "Leaves on danger",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoLeave extends Module {
    public final ModeSetting leaveMode = new ModeSetting(this, "Command", "/hub", "/spawn", "/darena", "Custom", "Disconnect");
    public final StringSetting customCommand = new StringSetting(this, "Custom command", "/warp pvp").setVisible(() -> this.leaveMode.is("Custom"));
    public final BooleanSetting ignoreFriends = new BooleanSetting(this, "Ignore friends", true);
    public final BooleanSetting onLowHealth = new BooleanSetting(this, "Low health", false);
    public final NumberSetting healthThreshold = new NumberSetting(this, "Health threshold", 6.0F, 1.0F, 20.0F, 0.5F).setVisible(this.onLowHealth::getValue);
    public final BooleanSetting onPlayerNearby = new BooleanSetting(this, "Nearby player", true);
    public final NumberSetting playerRange = new NumberSetting(this, "Player distance", 20.0F, 10.0F, 50.0F, 1.0F);
    public final BooleanSetting onPvpEnd = new BooleanSetting(this, "PvP ended", false);
    public final BooleanSetting onCrystal = new BooleanSetting(this, "End crystal nearby", false);
    public final NumberSetting crystalDistance = new NumberSetting(this, "Crystal distance", 4.0F, 1.0F, 16.0F, 0.5F).setVisible(this.onCrystal::getValue);
    public final BooleanSetting onTnt = new BooleanSetting(this, "TNT nearby", false);
    public final NumberSetting tntDistance = new NumberSetting(this, "TNT distance", 6.0F, 1.0F, 16.0F, 0.5F).setVisible(this.onTnt::getValue);
    public final NumberSetting tntFuse = new NumberSetting(this, "Max TNT fuse", 40.0F, 0.0F, 80.0F, 5.0F).setVisible(this.onTnt::getValue);
    private final SimpleTimer simpleTimer = new SimpleTimer();
    private boolean flag105 = false;
    private boolean flag106 = false;
    private int intValue91 = 0;
    private boolean isPvp = false;
    private static final long LONG_VALUE_28 = 5000L;
    private static final long LONG_VALUE_29 = 10000L;
    private long lastTime20 = 0L;

    public static AutoLeave get() {
        return Modules.get(AutoLeave.class);
    }

    private void leave(String text) {
        this.simpleTimer.reset();
        this.lastTime20 = System.currentTimeMillis();
        String leaveMode = this.leaveMode.getValue();
        ChatUtil.addChatMessage("§e[AutoLeave] §c" + text + " §7→ §a" + leaveMode);
        switch (leaveMode) {
            case "/hub":
                mc.player.networkHandler.sendChatCommand("hub");
                this.flag106 = true;
                break;
            case "/spawn":
                mc.player.networkHandler.sendChatCommand("spawn");
                this.flag106 = true;
                break;
            case "/darena":
                mc.player.networkHandler.sendChatCommand("darena");
                this.flag105 = true;
                this.intValue91 = 0;
                break;
            case "Custom":
                String customCommand = this.customCommand.getValue().trim();
                if (customCommand.startsWith("/")) {
                    mc.player.networkHandler.sendChatCommand(customCommand.substring(1));
                } else if (!customCommand.isEmpty()) {
                    mc.player.networkHandler.sendChatMessage(customCommand);
                }

                this.flag106 = true;
                break;
            case "Disconnect":
                mc.world.disconnect(Text.literal("AutoLeave"));
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            if (this.flag106 && !this.leaveMode.is("/darena")) {
                double x = Math.abs(mc.player.getX());
                double z = Math.abs(mc.player.getZ());
                if (x <= 5.0 && z <= 5.0) {
                    ChatUtil.addChatMessage("§e[AutoLeave] §aTeleport successful, disabling.");
                    this.flag106 = false;
                    this.setEnabled(false);
                    return;
                }
            }

            if (this.flag105) {
                this.intValue91++;
                if (mc.currentScreen instanceof GenericContainerScreen genericContainerScreen) {
                    GenericContainerScreenHandler screenHandler = (GenericContainerScreenHandler)genericContainerScreen.getScreenHandler();
                    int i = screenHandler.getRows() * 9;

                    for (int j = 0; j < i; j++) {
                        Slot slot = screenHandler.getSlot(j);
                        if (slot.hasStack() && slot.getStack().getItem() == Items.PUFFERFISH) {
                            mc.interactionManager.clickSlot(screenHandler.syncId, j, 0, SlotActionType.PICKUP, mc.player);
                            this.flag105 = false;
                            this.intValue91 = 0;
                            return;
                        }
                    }

                    if (this.intValue91 > 40) {
                        this.flag105 = false;
                        this.intValue91 = 0;
                    }
                } else if (this.intValue91 > 60) {
                    this.flag105 = false;
                    this.intValue91 = 0;
                }
            } else if (System.currentTimeMillis() - this.lastTime20 >= 10000L && this.simpleTimer.hasTimePassed(5000L)) {
                boolean flagx = false;
                String s = "";
                if (this.onLowHealth.getValue() && mc.player.getHealth() + mc.player.getAbsorptionAmount() <= this.healthThreshold.getValue()) {
                    flagx = true;
                    s = "Low health";
                }

                if (this.onPlayerNearby.getValue()) {
                    float playerRange = this.playerRange.getValue();

                    for (PlayerEntity player : mc.world.getPlayers()) {
                        if (player != mc.player
                            && player.isAlive()
                            && (!this.ignoreFriends.getValue() || !Client.get().friendManager().isFriend(player.getName().getString()))) {
                            double distance = (double)mc.player.distanceTo(player);
                            if (distance <= (double)playerRange) {
                                flagx = true;
                                s = "Player " + player.getName().getString() + " nearby (" + (int)distance + "m)";
                                break;
                            }
                        }
                    }
                }

                boolean isPvp = ServerUtil.isPvp();
                boolean flag2x = this.isPvp && !isPvp;
                this.isPvp = isPvp;
                if (!flagx && this.onPvpEnd.getValue() && flag2x) {
                    flagx = true;
                    s = "PvP ended";
                }

                if (!flagx && this.onCrystal.getValue()) {
                    double crystalDistance = (double)this.crystalDistance.getValue().floatValue();

                    for (EndCrystalEntity endCrystalEntity : mc.world.getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand(crystalDistance), endCrystalEntity2 -> true)) {
                        if ((double)mc.player.distanceTo(endCrystalEntity) <= crystalDistance) {
                            flagx = true;
                            s = "End crystal nearby";
                            break;
                        }
                    }
                }

                if (!flagx && this.onTnt.getValue()) {
                    double tntDistance = (double)this.tntDistance.getValue().floatValue();

                    for (TntEntity tntEntity : mc.world
                        .getEntitiesByClass(TntEntity.class, mc.player.getBoundingBox().expand(tntDistance), tntEntity2 -> tntEntity2.getFuse() >= 0)) {
                        if ((double)mc.player.distanceTo(tntEntity) <= tntDistance && tntEntity.getFuse() <= this.tntFuse.getValue().intValue()) {
                            flagx = true;
                            s = "TNT nearby";
                            break;
                        }
                    }
                }

                if (flagx) {
                    this.leave(s);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        if (this.flag106) {
            this.flag106 = false;
            this.setEnabled(false);
        }

        this.flag105 = false;
        this.intValue91 = 0;
        this.isPvp = false;
    }

    @Override
    public void onDisable() {
        this.flag105 = false;
        this.intValue91 = 0;
        this.flag106 = false;
        this.isPvp = false;
        super.onDisable();
    }
}
