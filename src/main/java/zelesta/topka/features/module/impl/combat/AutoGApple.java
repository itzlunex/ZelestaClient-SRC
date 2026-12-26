package zelesta.topka.features.module.impl.combat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.CooldownUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Identifier;
import net.minecraft.network.packet.s2c.play.PlayerActionResponseS2CPacket;
import net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.LegacyTimer;

@ModuleInfo(
    name = "Auto GApple",
    category = Category.COMBAT,
    desc = "Auto golden apple"
)
@Environment(EnvType.CLIENT)
public class AutoGApple extends Module {
    private static final long LONG_VALUE = 1000L;
    private static final long LONG_VALUE_2 = 100L;
    private static final int INT_VALUE = 45;
    private static final Logger LOGGER = LoggerFactory.getLogger(AutoGApple.class);
    private static final Executor EXECUTOR = Executors.newSingleThreadExecutor(var0 -> {
        Thread thread = new Thread(var0, "Auto GApple diagnostics");
        thread.setDaemon(true);
        return thread;
    });
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Health", "Always");
    private final NumberSetting health = new NumberSetting(this, "Health", 10.0F, 2.0F, 20.0F, 0.5F);
    private final BooleanSetting predictHeal = new BooleanSetting(this, "Predict heal", false);
    private final NumberSetting useDelay = new NumberSetting(this, "Use delay", 0.4F, 0.0F, 2.0F, 0.05F);
    private final BooleanSetting onlyEnchanted = new BooleanSetting(this, "Only enchanted", false);
    private final BooleanSetting countAbsorption = new BooleanSetting(this, "Count absorption", true);
    private final BooleanSetting returnSlot = new BooleanSetting(this, "Return slot", true);
    private final BooleanSetting eatAtStart = new BooleanSetting(this, "Eat at start", false);
    private final BooleanSetting skipWithRegen = new BooleanSetting(this, "Skip with regen", false);
    private final BooleanSetting diagnostics = new BooleanSetting(this, "Diagnostics", false);
    private final LegacyTimer legacyTimer = new LegacyTimer();
    private final LegacyTimer legacyTimer2 = new LegacyTimer();
    private int intValue = -1;
    private int intValue2 = -1;
    private int eatTicks;
    private int intValue3;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private boolean flag4;
    private boolean flag5;
    private Item item;
    private Hand hand;
    private final UUID uuid = UUID.randomUUID();
    private int intValue4;
    private int intValue5 = -1;
    private int intValue6 = -1;
    private Identifier identifier;
    private long longValue;
    private long longValue2;
    private volatile boolean flag6;

    public static AutoGApple get() {
        return Modules.get(AutoGApple.class);
    }

    public boolean isUsingGapple() {
        return this.isEating()
            && mc.player != null
            && mc.player.isUsingItem()
            && mc.player.getActiveHand() == this.hand
            && mc.player.getActiveItem().isOf(this.item);
    }

    public boolean isEating() {
        return this.hand != null;
    }

    private boolean priv_gcv() {
        return this.isUsingGapple() && mc.player.getItemUseTimeLeft() > 0;
    }

    private int priv_pcv() {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 9; i++) {
                ItemStack itemstack = mc.player.getInventory().getStack(i);
                if (this.priv_fcv(itemstack)) {
                    return i;
                }
            }

            return -1;
        }
    }

    private boolean priv_aacv() {
        return this.intValue5 != -1
            && this.diagnostics.getValue()
            && !this.flag6
            && (this.longValue2 == 0L || System.nanoTime() - this.longValue2 < TimeUnit.SECONDS.toNanos(2L));
    }

    private void priv_bbcv(String var1) {
        this.priv_acw(var1, System.nanoTime());
    }

    private void priv_wcv() {
        this.eatTicks = 0;
        this.hand = null;
        this.item = null;
        this.intValue2 = -1;
        this.intValue = -1;
        this.flag = false;
        this.flag2 = false;
        this.flag3 = false;
        this.flag4 = false;
    }

    private String priv_bcw() {
        int k = this.eatTicks;
        boolean flag2x = mc.player.isUsingItem();
        String s2 = String.valueOf(mc.player.getActiveHand());
        int l = mc.player.getItemUseTimeLeft();
        String s3 = priv_tcw(mc.player.getOffHandStack());
        float f1 = mc.player.getAbsorptionAmount();
        boolean flag1 = mc.player.hasStatusEffect(StatusEffects.REGENERATION);
        return "tick="
            + k
            + " using="
            + flag2x
            + " activeHand="
            + s2
            + " remainingTicks="
            + l
            + " offhand="
            + s3
            + " absorption="
            + f1
            + " regeneration="
            + flag1;
    }

    public void stopEating() {
        boolean flagx = this.isUsingGapple() && mc.interactionManager != null;
        if (this.isEating() && this.priv_aacv()) {
            this.priv_bbcv("stop release=" + flagx);
        }

        int i = this.intValue;
        int j = this.intValue2;
        this.priv_wcv();
        if (flagx) {
            mc.interactionManager.stopUsingItem(mc.player);
        }

        if (this.longValue2 == 0L) {
            this.longValue2 = System.nanoTime();
        }

        if (this.returnSlot.getValue() && i != -1 && mc.player != null && mc.player.getInventory().getSelectedSlot() == j) {
            mc.player.getInventory().setSelectedSlot(i);
        }

        this.legacyTimer.reset();
    }

    private boolean priv_fcv(ItemStack var1) {
        if (var1 != null && !var1.isEmpty()) {
            return this.onlyEnchanted.getValue()
                ? var1.isOf(Items.ENCHANTED_GOLDEN_APPLE)
                : var1.isOf(Items.GOLDEN_APPLE) || var1.isOf(Items.ENCHANTED_GOLDEN_APPLE);
        } else {
            return false;
        }
    }

    private void priv_ncv() {
        boolean flagx = this.isUsingGapple();
        if (!flagx || mc.player.getItemUseTimeLeft() <= 0) {
            if (!flagx && !this.flag2) {
                ItemStack itemstack = mc.player.getStackInHand(this.hand);
                if (!itemstack.isOf(this.item) && (!itemstack.isEmpty() || this.intValue3 > 1)) {
                    this.priv_ycv("Apple removed from hand during item use");
                    return;
                }
            }

            if (!this.flag) {
                this.flag = true;
                this.legacyTimer2.reset();
                if (this.priv_aacv()) {
                    String s = this.priv_bcw();
                    this.priv_bbcv("awaiting_confirmation " + s);
                }
            }

            if ((this.flag3 || this.flag2) && !flagx) {
                this.flag3 = true;
                this.priv_ycv("Consumption confirmed");
            } else if (this.legacyTimer2.isReached(1000L)) {
                this.priv_ycv(this.flag4 ? "Server reported the original apple count" : "No consumption confirmation");
            }
        }
    }

    private void priv_mcv(Hand var1, int var2) {
        ItemStack itemstack = mc.player.getStackInHand(var1);
        this.hand = var1;
        this.intValue2 = var2;
        this.item = itemstack.getItem();
        this.intValue3 = itemstack.getCount();
        if (this.diagnostics.getValue() && !this.flag6) {
            this.intValue4++;
            this.intValue5 = var2;
            this.intValue6 = -1;
            this.identifier = mc.player.getItemCooldownManager().getGroup(itemstack);
            this.longValue = System.nanoTime();
            this.longValue2 = 0L;
            String s3 = String.valueOf(var1);
            int j = itemstack.getMaxUseTime(mc.player);
            String s1 = this.priv_bcw();
            this.priv_bbcv("start hand=" + s3 + " slot=" + var2 + " maxUseTicks=" + j + " " + s1);
        }

        ActionResult actionresult = mc.interactionManager.interactItem(mc.player, var1);
        if (this.priv_aacv()) {
            boolean flag1 = actionresult.isAccepted();
            String s2 = this.priv_bcw();
            this.priv_bbcv("interaction accepted=" + flag1 + " " + s2);
        }

        if (!this.isUsingGapple()) {
            this.priv_ycv("Item use did not start");
        }
    }

    private void priv_lcv(int var1) {
        if (mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, var1 + 36, 40, SlotActionType.SWAP, mc.player);
        }
    }

    private void priv_ycv(String var1) {
        if (this.priv_aacv()) {
            boolean flag3x = this.flag2;
            boolean flag4x = this.flag3;
            boolean flag5x = this.flag4;
            String s1 = this.priv_bcw();
            this.priv_bbcv("finish result=\"" + var1 + "\" completionPacket=" + flag3x + " confirmed=" + flag4x + " originalCountReported=" + flag5x + " " + s1);
        }

        this.flag5 = !this.flag3;
        if (this.diagnostics.getValue()) {
            String s = this.hand == Hand.OFF_HAND ? "offhand" : "main hand";
            mc.player.sendMessage(Text.literal("Auto GApple · " + s + " · " + var1), true);
        }

        this.stopEating();
    }

    private String priv_ccw(Packet<?> var1) {
        if (var1 instanceof PlayerInteractItemC2SPacket playerinteractitemc2spacket) {
            if (this.intValue6 == -1 && playerinteractitemc2spacket.getHand() == this.hand) {
                this.intValue6 = playerinteractitemc2spacket.getSequence();
            }

            String s3 = String.valueOf(playerinteractitemc2spacket.getHand());
            int i = playerinteractitemc2spacket.getSequence();
            return "use hand=" + s3 + " sequence=" + i;
        } else if (var1 instanceof PlayerActionC2SPacket playeractionc2spacket) {
            String s1 = String.valueOf(playeractionc2spacket.getAction());
            return "action=" + s1;
        } else {
            ClickSlotC2SPacket clickslotc2spacket = (ClickSlotC2SPacket)var1;
            int l = clickslotc2spacket.syncId();
            int i1 = clickslotc2spacket.revision();
            short short2 = clickslotc2spacket.slot();
            String s2 = String.valueOf(clickslotc2spacket.actionType());
            byte b0 = clickslotc2spacket.button();
            return "offhand_click syncId=" + l + " revision=" + i1 + " slot=" + short2 + " button=" + b0 + " action=" + s2;
        }
    }

    private ItemStack priv_kcw(Packet<?> var1, int var2) {
        int i = var2 == 40 ? 45 : var2 + 36;
        int j = mc.player.playerScreenHandler.syncId;
        Objects.requireNonNull(var1);
        Objects.requireNonNull(var1);

        return switch (var1) {
            case SetPlayerInventoryS2CPacket setplayerinventorys2cpacket when setplayerinventorys2cpacket.slot() == var2 -> setplayerinventorys2cpacket.contents();
            case ScreenHandlerSlotUpdateS2CPacket screenhandlerslotupdates2cpacket when screenhandlerslotupdates2cpacket.getSyncId() == j
    && screenhandlerslotupdates2cpacket.getSlot() == i -> screenhandlerslotupdates2cpacket.getStack();
            case InventoryS2CPacket inventorys2cpacket when inventorys2cpacket.syncId() == j && i < inventorys2cpacket.contents().size() -> (ItemStack)inventorys2cpacket.contents()
            .get(i);
            default -> null;
        };
    }

    private void priv_acw(String var1, long var2) {
        long i = TimeUnit.NANOSECONDS.toMillis(var2 - this.longValue);
        String s4 = String.valueOf(Instant.now());
        String s5 = String.valueOf(this.uuid);
        int k = this.intValue4;
        String s3 = System.lineSeparator();
        String s = s4 + " session=" + s5 + " attempt=" + k + " elapsedMs=" + i + " " + var1 + s3;
        EXECUTOR.execute(() -> {
            if (!this.flag6) {
                Path path = ConfigPaths.AUTO_GAPPLE_LOG;

                try {
                    Files.createDirectories(path.getParent());
                    Files.writeString(path, s, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                } catch (IOException var4x) {
                    this.flag6 = true;
                    LOGGER.warn("Could not write Auto GApple diagnostics to {}", path, var4x);
                }
            }
        });
    }

    private void priv_jcw(Packet<?> var1, boolean var2, long var3) {
        if (mc.player != null && mc.world != null) {
            String s;
            if (var1 instanceof PlayerActionResponseS2CPacket playeractionresponses2cpacket) {
                boolean flagx = playeractionresponses2cpacket.sequence() == this.intValue6;
                int i = playeractionresponses2cpacket.sequence();
                s = "action_ack sequence=" + i + " matchesUse=" + flagx;
            } else {
                label90: {
                    if (var1 instanceof CooldownUpdateS2CPacket cooldownupdates2cpacket && cooldownupdates2cpacket.cooldownGroup().equals(this.identifier)) {
                        String s6 = String.valueOf(cooldownupdates2cpacket.cooldownGroup());
                        int j = cooldownupdates2cpacket.cooldown();
                        s = "item_cooldown group=" + s6 + " ticks=" + j;
                        break label90;
                    }

                    if (var1 instanceof EntityStatusS2CPacket entitystatuss2cpacket && entitystatuss2cpacket.getEntity(mc.world) == mc.player) {
                        s = "consume_item";
                        break label90;
                    }

                    if (var1 instanceof EntityTrackerUpdateS2CPacket entitytrackerupdates2cpacket && entitytrackerupdates2cpacket.id() == mc.player.getId()) {
                        String s3 = String.valueOf(entitytrackerupdates2cpacket.trackedValues().stream().map(var0 -> {
                            String s7;
                            if (var0.value() instanceof Byte obyte) {
                                int k3 = var0.id();
                                int j3 = Byte.toUnsignedInt(obyte);
                                s7 = k3 + "=" + j3;
                            } else {
                                s7 = Integer.toString(var0.id());
                            }

                            return s7;
                        }).toList());
                        s = "local_entity_update fields=" + s3;
                        break label90;
                    }

                    if (var1 instanceof EntityStatusEffectS2CPacket entitystatuseffects2cpacket
                        && entitystatuseffects2cpacket.getEntityId() == mc.player.getId()
                        && (
                            entitystatuseffects2cpacket.getEffectId().equals(StatusEffects.ABSORPTION)
                                || entitystatuseffects2cpacket.getEffectId().equals(StatusEffects.REGENERATION)
                        )) {
                        String s5 = entitystatuseffects2cpacket.getEffectId().equals(StatusEffects.ABSORPTION) ? "absorption" : "regeneration";
                        int l = entitystatuseffects2cpacket.getDuration();
                        int k = entitystatuseffects2cpacket.getAmplifier();
                        s = "effect name=" + s5 + " amplifier=" + k + " durationTicks=" + l;
                        break label90;
                    }

                    ItemStack itemstack = this.priv_kcw(var1, this.intValue5);
                    if (itemstack == null) {
                        return;
                    }

                    Objects.requireNonNull(var1);

                    String s1 = switch (var1) {
                        case SetPlayerInventoryS2CPacket setplayerinventorys2cpacket -> "player_slot";
                        case ScreenHandlerSlotUpdateS2CPacket screenhandlerslotupdates2cpacket -> {
                            int k2 = screenhandlerslotupdates2cpacket.getSyncId();
                            int k1 = screenhandlerslotupdates2cpacket.getSlot();
                            int j1 = screenhandlerslotupdates2cpacket.getRevision();
                            yield "handler_slot syncId=" + k2 + " revision=" + j1 + " wireSlot=" + k1;
                        }
                        case InventoryS2CPacket inventorys2cpacket -> {
                            int i2 = inventorys2cpacket.revision();
                            int l1 = inventorys2cpacket.syncId();
                            yield "full_inventory syncId=" + l1 + " revision=" + i2;
                        }
                        default -> var1.getClass().getSimpleName();
                    };
                    int l2 = this.intValue5;
                    String s4 = priv_tcw(itemstack);
                    s = "inventory source=" + s1 + " slot=" + l2 + " stack=" + s4;
                }
            }

            boolean flag1 = this.longValue2 != 0L && var3 >= this.longValue2;
            this.priv_acw("s2c " + s + " cancelled=" + var2 + " afterStop=" + flag1, var3);
        }
    }

    private void priv_hcw(Packet<?> var1) {
        if (this.isEating() && mc.player != null && mc.world != null) {
            if (var1 instanceof EntityStatusS2CPacket entitystatuss2cpacket) {
                if (entitystatuss2cpacket.getEntity(mc.world) == mc.player) {
                    this.flag2 = true;
                }
            } else if (!this.flag3) {
                if (var1 instanceof EntityStatusEffectS2CPacket entitystatuseffects2cpacket) {
                    this.flag3 = this.flag2
                        && entitystatuseffects2cpacket.getEntityId() == mc.player.getId()
                        && (
                            entitystatuseffects2cpacket.getEffectId().equals(StatusEffects.ABSORPTION)
                                || entitystatuseffects2cpacket.getEffectId().equals(StatusEffects.REGENERATION)
                        );
                } else {
                    ItemStack itemstack = this.priv_kcw(var1, this.intValue2);
                    if (itemstack != null) {
                        boolean flagx = itemstack.isOf(this.item);
                        if (!this.flag2 || !itemstack.isEmpty() && (!flagx || itemstack.getCount() >= this.intValue3)) {
                            if (flagx && itemstack.getCount() == this.intValue3 && !this.priv_gcv()) {
                                this.flag4 = true;
                            }
                        } else {
                            this.flag3 = true;
                        }
                    }
                }
            }
        }
    }

    private static String priv_tcw(ItemStack var0) {
        if (var0.isEmpty()) {
            return "empty";
        } else if (var0.isOf(Items.GOLDEN_APPLE)) {
            int i = var0.getCount();
            return "golden_apple:" + i;
        } else if (var0.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            int j = var0.getCount();
            return "enchanted_golden_apple:" + j;
        } else {
            return "other";
        }
    }

    @Subscribe(
        priority = -500
    )
    public void onPacket(PacketEvent var1) {
        Packet packet = var1.getPacket();
        boolean flagx = var1.isCancelled();
        if (var1.isSend()) {
            if (mc.isOnThread() && this.priv_aacv() && isTracedOutgoingPacket(packet)) {
                this.priv_bbcv("c2s event " + this.priv_ccw(packet) + " cancelled=" + flagx);
            }
        } else {
            boolean flag1 = packet instanceof EntityStatusS2CPacket entitystatuss2cpacket && entitystatuss2cpacket.getStatus() == 9
                || packet instanceof EntityStatusEffectS2CPacket
                || packet instanceof SetPlayerInventoryS2CPacket
                || packet instanceof ScreenHandlerSlotUpdateS2CPacket
                || packet instanceof InventoryS2CPacket;
            boolean flag2x = (flag1 || packet instanceof PlayerActionResponseS2CPacket || packet instanceof EntityTrackerUpdateS2CPacket || packet instanceof CooldownUpdateS2CPacket)
                && this.diagnostics.getValue();
            if (flag1 && !flagx || flag2x) {
                long i = System.nanoTime();
                mc.execute(() -> {
                    if (flag2x && this.priv_aacv() && i >= this.longValue) {
                        this.priv_jcw(packet, flagx, i);
                    }

                    if (flag1 && !flagx) {
                        this.priv_hcw(packet);
                    }
                });
            }
        }
    }

    public boolean isUsingOffhandGapple() {
        return this.hand == Hand.OFF_HAND && this.isUsingGapple();
    }

    public static boolean isTracedOutgoingPacket(Packet<?> var0) {
        if (var0 instanceof PlayerInteractItemC2SPacket) {
            return true;
        } else {
            boolean var10000;
            if (var0 instanceof PlayerActionC2SPacket playeractionc2spacket) {
                var10000 = playeractionc2spacket.getAction() == Action.RELEASE_USE_ITEM || playeractionc2spacket.getAction() == Action.SWAP_ITEM_WITH_OFFHAND;
            } else {
                if (var0 instanceof ClickSlotC2SPacket clickslotc2spacket
                    && (
                        clickslotc2spacket.syncId() == 0 && clickslotc2spacket.slot() == 45
                            || clickslotc2spacket.actionType() == SlotActionType.SWAP && clickslotc2spacket.button() == 40
                    )) {
                    return true;
                }

                var10000 = false;
            }

            return var10000;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        if (this.priv_aacv()) {
            this.priv_bbcv("world_load");
        }

        this.intValue5 = -1;
        this.priv_wcv();
        this.flag5 = false;
        this.legacyTimer.reset();
    }

    public void onNetworkWrite(Packet<?> var1, boolean var2) {
        if (this.isEnabled() && this.diagnostics.getValue()) {
            long i = System.nanoTime();
            mc.execute(() -> {
                if (this.priv_aacv() && i >= this.longValue) {
                    String s = this.priv_ccw(var1);
                    this.priv_acw("c2s netty_write " + s + " flush=" + var2, i);
                }
            });
        }
    }

    public boolean holdsMainHand() {
        return this.hand == Hand.MAIN_HAND && this.isUsingGapple();
    }

    public int getEatTicks() {
        return this.eatTicks;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.isAlive()) {
            if (this.isEating()) {
                this.eatTicks++;
                if ((this.eatTicks == 1 || this.eatTicks % 8 == 0) && this.priv_aacv()) {
                    this.priv_bbcv("sample " + this.priv_bcw());
                }

                this.priv_ncv();
            } else {
                boolean flagx = mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.SHIELD);
                if ((!mc.player.isUsingItem() || flagx) && !mc.player.isSpectator()) {
                    if (this.eatAtStart.getValue()
                        && mc.player.age == 15
                        && mc.player.getAbsorptionAmount() == 0.0F
                        && !mc.player.hasStatusEffect(StatusEffects.REGENERATION)
                        && !this.priv_fcv(mc.player.getOffHandStack())) {
                        int i = this.priv_pcv();
                        if (i != -1) {
                            this.priv_lcv(i);
                        }
                    }

                    float f = mc.player.getHealth();
                    if (this.countAbsorption.getValue()) {
                        f += mc.player.getAbsorptionAmount();
                    }

                    boolean flag1 = this.predictHeal.getValue() && AttackAura.get().isEnabled() && AttackAura.target != null;
                    boolean flag2x = this.mode.is("Health") && f > this.health.getValue() && !flag1;
                    long j = this.flag5 ? 100L : (long)(this.useDelay.getValue() * 1000.0F);
                    if (!flag2x && this.legacyTimer.isReached(j) && (!this.skipWithRegen.getValue() || !mc.player.hasStatusEffect(StatusEffects.REGENERATION))) {
                        ItemStack itemstack = mc.player.getOffHandStack();
                        ItemCooldownManager itemcooldownmanager = mc.player.getItemCooldownManager();
                        if (this.priv_fcv(itemstack)) {
                            if (!itemcooldownmanager.isCoolingDown(itemstack)) {
                                if (flagx) {
                                    mc.interactionManager.stopUsingItem(mc.player);
                                }

                                this.priv_mcv(Hand.OFF_HAND, 40);
                            }
                        } else {
                            int k = this.priv_pcv();
                            if (k != -1 && !itemcooldownmanager.isCoolingDown(mc.player.getInventory().getStack(k))) {
                                if (flagx) {
                                    mc.interactionManager.stopUsingItem(mc.player);
                                }

                                this.intValue = mc.player.getInventory().getSelectedSlot();
                                mc.player.getInventory().setSelectedSlot(k);
                                this.priv_mcv(Hand.MAIN_HAND, k);
                            }
                        }
                    }
                }
            }
        } else {
            if (this.isEating() && this.priv_aacv()) {
                this.priv_bbcv("abort player_or_world_unavailable");
            }

            this.intValue5 = -1;
            this.priv_wcv();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.stopEating();
    }
}
