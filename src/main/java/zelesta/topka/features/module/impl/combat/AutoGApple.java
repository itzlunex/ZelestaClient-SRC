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
    private static final long LONG_VALUE_5 = 1000L;
    private static final long LONG_VALUE_6 = 100L;
    private static final int INT_VALUE_19 = 45;
    private static final Logger LOGGER = LoggerFactory.getLogger(AutoGApple.class);
    private static final Executor EXECUTOR = Executors.newSingleThreadExecutor(action -> {
        Thread thread = new Thread(action, "Auto GApple diagnostics");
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
    private int selectedSlot3 = -1;
    private int gappleSlot = -1;
    private int eatTicks;
    private int count;
    private boolean flag11;
    private boolean flag12;
    private boolean flag13;
    private boolean flag14;
    private boolean flag15;
    private Item item;
    private Hand offHand;
    private final UUID uuid = UUID.randomUUID();
    private int intValue10;
    private int gappleSlot2 = -1;
    private int sequence = -1;
    private Identifier group;
    private long lastTime5;
    private long lastTime6;
    private volatile boolean flag16;

    public static AutoGApple get() {
        return Modules.get(AutoGApple.class);
    }

    public boolean isUsingGapple() {
        return this.isEating()
            && mc.player != null
            && mc.player.isUsingItem()
            && mc.player.getActiveHand() == this.offHand
            && mc.player.getActiveItem().isOf(this.item);
    }

    public boolean isEating() {
        return this.offHand != null;
    }

    private boolean isEatingGapple() {
        return this.isUsingGapple() && mc.player.getItemUseTimeLeft() > 0;
    }

    private int findGappleSlot() {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (this.isGapple(stack)) {
                    return i;
                }
            }

            return -1;
        }
    }

    private boolean isDiagnosticActive() {
        return this.gappleSlot2 != -1
            && this.diagnostics.getValue()
            && !this.flag16
            && (this.lastTime6 == 0L || System.nanoTime() - this.lastTime6 < TimeUnit.SECONDS.toNanos(2L));
    }

    private void log(String text) {
        this.writeLog(text, System.nanoTime());
    }

    private void resetState() {
        this.eatTicks = 0;
        this.offHand = null;
        this.item = null;
        this.gappleSlot = -1;
        this.selectedSlot3 = -1;
        this.flag11 = false;
        this.flag12 = false;
        this.flag13 = false;
        this.flag14 = false;
    }

    private String describeState() {
        int eatTicks = this.eatTicks;
        boolean isUsingItem = mc.player.isUsingItem();
        String s2 = String.valueOf(mc.player.getActiveHand());
        int itemUseTimeLeft = mc.player.getItemUseTimeLeft();
        String s3 = describeStack(mc.player.getOffHandStack());
        float absorptionAmount = mc.player.getAbsorptionAmount();
        boolean hasStatusEffect = mc.player.hasStatusEffect(StatusEffects.REGENERATION);
        return "tick="
            + eatTicks
            + " using="
            + isUsingItem
            + " activeHand="
            + s2
            + " remainingTicks="
            + itemUseTimeLeft
            + " offhand="
            + s3
            + " absorption="
            + absorptionAmount
            + " regeneration="
            + hasStatusEffect;
    }

    public void stopEating() {
        boolean flagx = this.isUsingGapple() && mc.interactionManager != null;
        if (this.isEating() && this.isDiagnosticActive()) {
            this.log("stop release=" + flagx);
        }

        int selectedSlot = this.selectedSlot3;
        int gappleSlot = this.gappleSlot;
        this.resetState();
        if (flagx) {
            mc.interactionManager.stopUsingItem(mc.player);
        }

        if (this.lastTime6 == 0L) {
            this.lastTime6 = System.nanoTime();
        }

        if (this.returnSlot.getValue() && selectedSlot != -1 && mc.player != null && mc.player.getInventory().getSelectedSlot() == gappleSlot) {
            mc.player.getInventory().setSelectedSlot(selectedSlot);
        }

        this.legacyTimer.reset();
    }

    private boolean isGapple(ItemStack offHandStack) {
        if (offHandStack != null && !offHandStack.isEmpty()) {
            return this.onlyEnchanted.getValue()
                ? offHandStack.isOf(Items.ENCHANTED_GOLDEN_APPLE)
                : offHandStack.isOf(Items.GOLDEN_APPLE) || offHandStack.isOf(Items.ENCHANTED_GOLDEN_APPLE);
        } else {
            return false;
        }
    }

    private void tickEating() {
        boolean isUsingGapple = this.isUsingGapple();
        if (!isUsingGapple || mc.player.getItemUseTimeLeft() <= 0) {
            if (!isUsingGapple && !this.flag12) {
                ItemStack stackInHand = mc.player.getStackInHand(this.offHand);
                if (!stackInHand.isOf(this.item) && (!stackInHand.isEmpty() || this.count > 1)) {
                    this.logResult("Apple removed from hand during item use");
                    return;
                }
            }

            if (!this.flag11) {
                this.flag11 = true;
                this.legacyTimer2.reset();
                if (this.isDiagnosticActive()) {
                    String describeState = this.describeState();
                    this.log("awaiting_confirmation " + describeState);
                }
            }

            if ((this.flag13 || this.flag12) && !isUsingGapple) {
                this.flag13 = true;
                this.logResult("Consumption confirmed");
            } else if (this.legacyTimer2.isReached(1000L)) {
                this.logResult(this.flag14 ? "Server reported the original apple count" : "No consumption confirmation");
            }
        }
    }

    private void beginEating(Hand offHand, int gappleSlot) {
        ItemStack stackInHand = mc.player.getStackInHand(offHand);
        this.offHand = offHand;
        this.gappleSlot = gappleSlot;
        this.item = stackInHand.getItem();
        this.count = stackInHand.getCount();
        if (this.diagnostics.getValue() && !this.flag16) {
            this.intValue10++;
            this.gappleSlot2 = gappleSlot;
            this.sequence = -1;
            this.group = mc.player.getItemCooldownManager().getGroup(stackInHand);
            this.lastTime5 = System.nanoTime();
            this.lastTime6 = 0L;
            String s3 = String.valueOf(offHand);
            int maxUseTime = stackInHand.getMaxUseTime(mc.player);
            String describeState = this.describeState();
            this.log("start hand=" + s3 + " slot=" + gappleSlot + " maxUseTicks=" + maxUseTime + " " + describeState);
        }

        ActionResult actionResult = mc.interactionManager.interactItem(mc.player, offHand);
        if (this.isDiagnosticActive()) {
            boolean isAccepted = actionResult.isAccepted();
            String describeState = this.describeState();
            this.log("interaction accepted=" + isAccepted + " " + describeState);
        }

        if (!this.isUsingGapple()) {
            this.logResult("Item use did not start");
        }
    }

    private void swapToOffhand(int gappleSlot) {
        if (mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, gappleSlot + 36, 40, SlotActionType.SWAP, mc.player);
        }
    }

    private void logResult(String text) {
        if (this.isDiagnosticActive()) {
            boolean flag3x = this.flag12;
            boolean flag4x = this.flag13;
            boolean flag5x = this.flag14;
            String describeState = this.describeState();
            this.log("finish result=\"" + text + "\" completionPacket=" + flag3x + " confirmed=" + flag4x + " originalCountReported=" + flag5x + " " + describeState);
        }

        this.flag15 = !this.flag13;
        if (this.diagnostics.getValue()) {
            String s = this.offHand == Hand.OFF_HAND ? "offhand" : "main hand";
            mc.player.sendMessage(Text.literal("Auto GApple · " + s + " · " + text), true);
        }

        this.stopEating();
    }

    private String describeSentPacket(Packet<?> packet) {
        if (packet instanceof PlayerInteractItemC2SPacket playerInteractItemC2SPacket) {
            if (this.sequence == -1 && playerInteractItemC2SPacket.getHand() == this.offHand) {
                this.sequence = playerInteractItemC2SPacket.getSequence();
            }

            String s3 = String.valueOf(playerInteractItemC2SPacket.getHand());
            int sequence = playerInteractItemC2SPacket.getSequence();
            return "use hand=" + s3 + " sequence=" + sequence;
        } else if (packet instanceof PlayerActionC2SPacket playerActionC2SPacket) {
            String s1 = String.valueOf(playerActionC2SPacket.getAction());
            return "action=" + s1;
        } else {
            ClickSlotC2SPacket packet2 = (ClickSlotC2SPacket)packet;
            int l = packet2.syncId();
            int i1 = packet2.revision();
            short short2 = packet2.slot();
            String s2 = String.valueOf(packet2.actionType());
            byte b0 = packet2.button();
            return "offhand_click syncId=" + l + " revision=" + i1 + " slot=" + short2 + " button=" + b0 + " action=" + s2;
        }
    }

    private ItemStack predictedStackAfter(Packet<?> packet, int gappleSlot) {
        int i = gappleSlot == 40 ? 45 : gappleSlot + 36;
        int syncId = mc.player.playerScreenHandler.syncId;
        Objects.requireNonNull(packet);
        Objects.requireNonNull(packet);

        return switch (packet) {
            case SetPlayerInventoryS2CPacket setPlayerInventoryS2CPacket when setPlayerInventoryS2CPacket.slot() == gappleSlot -> setPlayerInventoryS2CPacket.contents();
            case ScreenHandlerSlotUpdateS2CPacket screenHandlerSlotUpdateS2CPacket when screenHandlerSlotUpdateS2CPacket.getSyncId() == syncId
    && screenHandlerSlotUpdateS2CPacket.getSlot() == i -> screenHandlerSlotUpdateS2CPacket.getStack();
            case InventoryS2CPacket inventoryS2CPacket when inventoryS2CPacket.syncId() == syncId && i < inventoryS2CPacket.contents().size() -> (ItemStack)inventoryS2CPacket.contents()
            .get(i);
            default -> null;
        };
    }

    private void writeLog(String text, long now) {
        long i = TimeUnit.NANOSECONDS.toMillis(now - this.lastTime5);
        String s4 = String.valueOf(Instant.now());
        String s5 = String.valueOf(this.uuid);
        int k = this.intValue10;
        String s3 = System.lineSeparator();
        String s = s4 + " session=" + s5 + " attempt=" + k + " elapsedMs=" + i + " " + text + s3;
        EXECUTOR.execute(() -> {
            if (!this.flag16) {
                Path autoGappleLog = ConfigPaths.AUTO_GAPPLE_LOG;

                try {
                    Files.createDirectories(autoGappleLog.getParent());
                    Files.writeString(autoGappleLog, s, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                } catch (IOException ioException) {
                    this.flag16 = true;
                    LOGGER.warn("Could not write Auto GApple diagnostics to {}", autoGappleLog, ioException);
                }
            }
        });
    }

    private void inspectReceivedPacket(Packet<?> packet, boolean isCancelled, long now) {
        if (mc.player != null && mc.world != null) {
            String s;
            if (packet instanceof PlayerActionResponseS2CPacket playerActionResponseS2CPacket) {
                boolean flagx = playerActionResponseS2CPacket.sequence() == this.sequence;
                int i = playerActionResponseS2CPacket.sequence();
                s = "action_ack sequence=" + i + " matchesUse=" + flagx;
            } else {
                label90: {
                    if (packet instanceof CooldownUpdateS2CPacket cooldownUpdateS2CPacket && cooldownUpdateS2CPacket.cooldownGroup().equals(this.group)) {
                        String s6 = String.valueOf(cooldownUpdateS2CPacket.cooldownGroup());
                        int j = cooldownUpdateS2CPacket.cooldown();
                        s = "item_cooldown group=" + s6 + " ticks=" + j;
                        break label90;
                    }

                    if (packet instanceof EntityStatusS2CPacket entityStatusS2CPacket && entityStatusS2CPacket.getEntity(mc.world) == mc.player) {
                        s = "consume_item";
                        break label90;
                    }

                    if (packet instanceof EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket && entityTrackerUpdateS2CPacket.id() == mc.player.getId()) {
                        String s3 = String.valueOf(entityTrackerUpdateS2CPacket.trackedValues().stream().map(serializedEntry -> {
                            String s7;
                            if (serializedEntry.value() instanceof Byte obyte) {
                                int k3 = serializedEntry.id();
                                int j3 = Byte.toUnsignedInt(obyte);
                                s7 = k3 + "=" + j3;
                            } else {
                                s7 = Integer.toString(serializedEntry.id());
                            }

                            return s7;
                        }).toList());
                        s = "local_entity_update fields=" + s3;
                        break label90;
                    }

                    if (packet instanceof EntityStatusEffectS2CPacket entityStatusEffectS2CPacket
                        && entityStatusEffectS2CPacket.getEntityId() == mc.player.getId()
                        && (
                            entityStatusEffectS2CPacket.getEffectId().equals(StatusEffects.ABSORPTION)
                                || entityStatusEffectS2CPacket.getEffectId().equals(StatusEffects.REGENERATION)
                        )) {
                        String s5 = entityStatusEffectS2CPacket.getEffectId().equals(StatusEffects.ABSORPTION) ? "absorption" : "regeneration";
                        int duration = entityStatusEffectS2CPacket.getDuration();
                        int amplifier = entityStatusEffectS2CPacket.getAmplifier();
                        s = "effect name=" + s5 + " amplifier=" + amplifier + " durationTicks=" + duration;
                        break label90;
                    }

                    ItemStack offHandStack = this.predictedStackAfter(packet, this.gappleSlot2);
                    if (offHandStack == null) {
                        return;
                    }

                    Objects.requireNonNull(packet);

                    String s1 = switch (packet) {
                        case SetPlayerInventoryS2CPacket setPlayerInventoryS2CPacket -> "player_slot";
                        case ScreenHandlerSlotUpdateS2CPacket screenHandlerSlotUpdateS2CPacket -> {
                            int syncId = screenHandlerSlotUpdateS2CPacket.getSyncId();
                            int slot = screenHandlerSlotUpdateS2CPacket.getSlot();
                            int revision = screenHandlerSlotUpdateS2CPacket.getRevision();
                            yield "handler_slot syncId=" + syncId + " revision=" + revision + " wireSlot=" + slot;
                        }
                        case InventoryS2CPacket inventoryS2CPacket -> {
                            int i2 = inventoryS2CPacket.revision();
                            int l1 = inventoryS2CPacket.syncId();
                            yield "full_inventory syncId=" + l1 + " revision=" + i2;
                        }
                        default -> packet.getClass().getSimpleName();
                    };
                    int gappleSlot = this.gappleSlot2;
                    String s4 = describeStack(offHandStack);
                    s = "inventory source=" + s1 + " slot=" + gappleSlot + " stack=" + s4;
                }
            }

            boolean flag1 = this.lastTime6 != 0L && now >= this.lastTime6;
            this.writeLog("s2c " + s + " cancelled=" + isCancelled + " afterStop=" + flag1, now);
        }
    }

    private void confirmEating(Packet<?> packet) {
        if (this.isEating() && mc.player != null && mc.world != null) {
            if (packet instanceof EntityStatusS2CPacket entityStatusS2CPacket) {
                if (entityStatusS2CPacket.getEntity(mc.world) == mc.player) {
                    this.flag12 = true;
                }
            } else if (!this.flag13) {
                if (packet instanceof EntityStatusEffectS2CPacket entityStatusEffectS2CPacket) {
                    this.flag13 = this.flag12
                        && entityStatusEffectS2CPacket.getEntityId() == mc.player.getId()
                        && (
                            entityStatusEffectS2CPacket.getEffectId().equals(StatusEffects.ABSORPTION)
                                || entityStatusEffectS2CPacket.getEffectId().equals(StatusEffects.REGENERATION)
                        );
                } else {
                    ItemStack stack = this.predictedStackAfter(packet, this.gappleSlot);
                    if (stack != null) {
                        boolean isOf = stack.isOf(this.item);
                        if (!this.flag12 || !stack.isEmpty() && (!isOf || stack.getCount() >= this.count)) {
                            if (isOf && stack.getCount() == this.count && !this.isEatingGapple()) {
                                this.flag14 = true;
                            }
                        } else {
                            this.flag13 = true;
                        }
                    }
                }
            }
        }
    }

    private static String describeStack(ItemStack offHandStack) {
        if (offHandStack.isEmpty()) {
            return "empty";
        } else if (offHandStack.isOf(Items.GOLDEN_APPLE)) {
            int count = offHandStack.getCount();
            return "golden_apple:" + count;
        } else if (offHandStack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            int count = offHandStack.getCount();
            return "enchanted_golden_apple:" + count;
        } else {
            return "other";
        }
    }

    @Subscribe(
        priority = -500
    )
    public void onPacket(PacketEvent packetEvent) {
        Packet packet = packetEvent.getPacket();
        boolean isCancelled = packetEvent.isCancelled();
        if (packetEvent.isSend()) {
            if (mc.isOnThread() && this.isDiagnosticActive() && isTracedOutgoingPacket(packet)) {
                this.log("c2s event " + this.describeSentPacket(packet) + " cancelled=" + isCancelled);
            }
        } else {
            boolean flag1 = packet instanceof EntityStatusS2CPacket entityStatusS2CPacket && entityStatusS2CPacket.getStatus() == 9
                || packet instanceof EntityStatusEffectS2CPacket
                || packet instanceof SetPlayerInventoryS2CPacket
                || packet instanceof ScreenHandlerSlotUpdateS2CPacket
                || packet instanceof InventoryS2CPacket;
            boolean flag2x = (flag1 || packet instanceof PlayerActionResponseS2CPacket || packet instanceof EntityTrackerUpdateS2CPacket || packet instanceof CooldownUpdateS2CPacket)
                && this.diagnostics.getValue();
            if (flag1 && !isCancelled || flag2x) {
                long now = System.nanoTime();
                mc.execute(() -> {
                    if (flag2x && this.isDiagnosticActive() && now >= this.lastTime5) {
                        this.inspectReceivedPacket(packet, isCancelled, now);
                    }

                    if (flag1 && !isCancelled) {
                        this.confirmEating(packet);
                    }
                });
            }
        }
    }

    public boolean isUsingOffhandGapple() {
        return this.offHand == Hand.OFF_HAND && this.isUsingGapple();
    }

    public static boolean isTracedOutgoingPacket(Packet<?> packet) {
        if (packet instanceof PlayerInteractItemC2SPacket) {
            return true;
        } else {
            boolean var10000;
            if (packet instanceof PlayerActionC2SPacket playerActionC2SPacket) {
                var10000 = playerActionC2SPacket.getAction() == Action.RELEASE_USE_ITEM || playerActionC2SPacket.getAction() == Action.SWAP_ITEM_WITH_OFFHAND;
            } else {
                if (packet instanceof ClickSlotC2SPacket clickSlotC2SPacket
                    && (
                        clickSlotC2SPacket.syncId() == 0 && clickSlotC2SPacket.slot() == 45
                            || clickSlotC2SPacket.actionType() == SlotActionType.SWAP && clickSlotC2SPacket.button() == 40
                    )) {
                    return true;
                }

                var10000 = false;
            }

            return var10000;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        if (this.isDiagnosticActive()) {
            this.log("world_load");
        }

        this.gappleSlot2 = -1;
        this.resetState();
        this.flag15 = false;
        this.legacyTimer.reset();
    }

    public void onNetworkWrite(Packet<?> packet, boolean var2) {
        if (this.isEnabled() && this.diagnostics.getValue()) {
            long now = System.nanoTime();
            mc.execute(() -> {
                if (this.isDiagnosticActive() && now >= this.lastTime5) {
                    String s = this.describeSentPacket(packet);
                    this.writeLog("c2s netty_write " + s + " flush=" + var2, now);
                }
            });
        }
    }

    public boolean holdsMainHand() {
        return this.offHand == Hand.MAIN_HAND && this.isUsingGapple();
    }

    public int getEatTicks() {
        return this.eatTicks;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.isAlive()) {
            if (this.isEating()) {
                this.eatTicks++;
                if ((this.eatTicks == 1 || this.eatTicks % 8 == 0) && this.isDiagnosticActive()) {
                    this.log("sample " + this.describeState());
                }

                this.tickEating();
            } else {
                boolean flagx = mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.SHIELD);
                if ((!mc.player.isUsingItem() || flagx) && !mc.player.isSpectator()) {
                    if (this.eatAtStart.getValue()
                        && mc.player.age == 15
                        && mc.player.getAbsorptionAmount() == 0.0F
                        && !mc.player.hasStatusEffect(StatusEffects.REGENERATION)
                        && !this.isGapple(mc.player.getOffHandStack())) {
                        int gappleSlot = this.findGappleSlot();
                        if (gappleSlot != -1) {
                            this.swapToOffhand(gappleSlot);
                        }
                    }

                    float health = mc.player.getHealth();
                    if (this.countAbsorption.getValue()) {
                        health += mc.player.getAbsorptionAmount();
                    }

                    boolean flag1 = this.predictHeal.getValue() && AttackAura.get().isEnabled() && AttackAura.target != null;
                    boolean flag2x = this.mode.is("Health") && health > this.health.getValue() && !flag1;
                    long delay = this.flag15 ? 100L : (long)(this.useDelay.getValue() * 1000.0F);
                    if (!flag2x && this.legacyTimer.isReached(delay) && (!this.skipWithRegen.getValue() || !mc.player.hasStatusEffect(StatusEffects.REGENERATION))) {
                        ItemStack offHandStack = mc.player.getOffHandStack();
                        ItemCooldownManager itemCooldownManager = mc.player.getItemCooldownManager();
                        if (this.isGapple(offHandStack)) {
                            if (!itemCooldownManager.isCoolingDown(offHandStack)) {
                                if (flagx) {
                                    mc.interactionManager.stopUsingItem(mc.player);
                                }

                                this.beginEating(Hand.OFF_HAND, 40);
                            }
                        } else {
                            int gappleSlot = this.findGappleSlot();
                            if (gappleSlot != -1 && !itemCooldownManager.isCoolingDown(mc.player.getInventory().getStack(gappleSlot))) {
                                if (flagx) {
                                    mc.interactionManager.stopUsingItem(mc.player);
                                }

                                this.selectedSlot3 = mc.player.getInventory().getSelectedSlot();
                                mc.player.getInventory().setSelectedSlot(gappleSlot);
                                this.beginEating(Hand.MAIN_HAND, gappleSlot);
                            }
                        }
                    }
                }
            }
        } else {
            if (this.isEating() && this.isDiagnosticActive()) {
                this.log("abort player_or_world_unavailable");
            }

            this.gappleSlot2 = -1;
            this.resetState();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.stopEating();
    }
}
