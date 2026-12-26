package zelesta.topka.features.module.impl.combat;

import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.TridentItem;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import org.lwjgl.glfw.GLFW;
import zelesta.engine.PreLaunch;
import zelesta.hud.notify.Notifications;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.movement.Sprint;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.combat.ExplosionUtil;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.other.StopwatchTimer;

@ModuleInfo(
    name = "Auto Totem",
    desc = "Auto offhand totem",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoTotem extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final int INT_VALUE_21 = 40;
    private static final int INT_VALUE_22 = 45;
    private static final float FLOAT_VALUE_7 = 4.0F;
    private static final long LONG_VALUE_7 = 1000L;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final ModeSetting swapMode = new ModeSetting(this, "Swap mode", "Instant", "Hotbar F-Swap");
    private final BooleanSetting alwaysTotem = new BooleanSetting(this, "Always totem", true);
    private final BooleanSetting healthWithElytra = new BooleanSetting(this, "Health with elytra", true);
    private final ModeSetting item = new ModeSetting(this, "Item", "Totem", "Gapple", "Crystal", "Shield");
    private final BooleanSetting gappleOnUse = new BooleanSetting(this, "Gapple on use", true).setVisible(() -> !this.item.is("Totem"));
    private final BooleanSetting crapple = new BooleanSetting(this, "Crapple", true).setVisible(() -> !this.item.is("Totem") && !this.item.is("Crystal"));
    private final NumberSetting shieldHP = new NumberSetting(this, "Shield HP", 8.0F, 1.0F, 20.0F, 0.5F).setVisible(() -> this.item.is("Shield"));
    private final BooleanSetting dynamite = new BooleanSetting(this, "Dynamite", true);
    private final BooleanSetting creeper = new BooleanSetting(this, "Creeper", true);
    private final BooleanSetting anchor = new BooleanSetting(this, "Anchor", true);
    private final BooleanSetting obsidianNearby = new BooleanSetting(this, "Obsidian nearby", false);
    private final NumberSetting distanceToObsidian = new NumberSetting(this, "Distance to obsidian", 4.0F, 1.0F, 8.0F, 1.0F)
        .setVisible(() -> this.obsidianNearby.getValue());
    private final BooleanSetting trident = new BooleanSetting(this, "Trident", false);
    private final NumberSetting distanceToTrident = new NumberSetting(this, "Distance to trident", 10.0F, 1.0F, 20.0F, 0.5F)
        .setVisible(() -> this.trident.getValue());
    private final BooleanSetting fall = new BooleanSetting(this, "Fall", true);
    private final BooleanSetting endCrystal = new BooleanSetting(this, "End Crystal", false);
    private final BooleanSetting lethalCrystal = new BooleanSetting(this, "Lethal crystal", true);
    private final BooleanSetting predictPosition = new BooleanSetting(this, "Predict position", true);
    private final BooleanSetting fallingMace = new BooleanSetting(this, "Falling mace", true);
    private final BooleanSetting bindSwap = new BooleanSetting(this, "Bind swap", false);
    private final BindSetting swapBind = new BindSetting(this, "Swap bind");
    private final BooleanSetting noSwapWhileEating = new BooleanSetting(this, "No swap while eating", true);
    private final NumberSetting health = new NumberSetting(this, "Health", 4.0F, 1.0F, 20.0F, 0.5F);
    private final NumberSetting healthWhileUsingElytra = new NumberSetting(this, "Health while using elytra", 9.0F, 0.0F, 20.0F, 0.5F)
        .setVisible(() -> this.healthWithElytra.getValue());
    private final NumberSetting distanceToCrystal = new NumberSetting(this, "Distance to crystal", 4.0F, 1.0F, 10.0F, 1.0F)
        .setVisible(() -> this.endCrystal.getValue());
    private final NumberSetting distanceToTNT = new NumberSetting(this, "Distance to TNT", 30.0F, 3.0F, 50.0F, 1.0F).setVisible(() -> this.dynamite.getValue());
    private final NumberSetting maceRange = new NumberSetting(this, "Mace range", 6.0F, 1.0F, 16.0F, 0.5F).setVisible(() -> this.fallingMace.getValue());
    private final NumberSetting maceHeight = new NumberSetting(this, "Mace height", 2.0F, 1.0F, 10.0F, 0.5F).setVisible(() -> this.fallingMace.getValue());
    private final BooleanSetting doNotSwapIfOrb = new BooleanSetting(this, "Do not swap if orb", false);
    private final ModeSetting totemPreference = new ModeSetting(this, "Totem preference", "Non-enchanted", "Enchanted", "Any");
    private final BooleanSetting takeFromHotbar = new BooleanSetting(this, "Take from hotbar", true);
    private final BooleanSetting randomTotemSlot = new BooleanSetting(this, "Random totem slot", false);
    private final NumberSetting swapBackDelay = new NumberSetting(this, "Swap back delay", 0.5F, 0.0F, 5.0F, 0.1F);
    private final NumberSetting cooldownAfterPop = new NumberSetting(this, "Cooldown after pop", 0.0F, 0.0F, 5000.0F, 50.0F);
    private final BooleanSetting swapNotifications = new BooleanSetting(this, "Swap notifications", true);
    private final BooleanSetting legitBypass = new BooleanSetting(this, "Legit bypass", false);
    private final ModeSetting bypassMode = new ModeSetting(this, "Bypass mode", "Silent", "Open inv", "Strict inv")
        .setVisible(() -> this.legitBypass.getValue());
    private final NumberSetting legitDelayMin = new NumberSetting(this, "Legit delay min", 0.0F, 0.0F, 1000.0F, 10.0F)
        .setVisible(() -> this.legitBypass.getValue());
    private final NumberSetting legitDelayMax = new NumberSetting(this, "Legit delay max", 60.0F, 0.0F, 1500.0F, 10.0F)
        .setVisible(() -> this.legitBypass.getValue());
    private final BooleanSetting stopSprint = new BooleanSetting(this, "Stop sprint", true)
        .setVisible(() -> this.legitBypass.getValue() && this.bypassMode.is("Silent"));
    private final BooleanSetting moveCursor = new BooleanSetting(this, "Move cursor", true)
        .setVisible(() -> this.legitBypass.getValue() && !this.bypassMode.is("Silent"));
    private final BooleanSetting hotbarTotem = new BooleanSetting(this, "Hotbar totem", false)
        .setVisible(() -> this.legitBypass.getValue() && !this.bypassMode.is("Silent"));
    private final NumberSetting hotbarTotemSlot = new NumberSetting(this, "Hotbar totem slot", 9.0F, 1.0F, 9.0F, 1.0F)
        .setVisible(() -> this.hotbarTotem.getValue() && this.legitBypass.getValue() && !this.bypassMode.is("Silent"));
    private final BooleanSetting instantReTotem = new BooleanSetting(this, "Instant re-totem", true);
    private final BooleanSetting totemGuardBypass = new BooleanSetting(this, "TotemGuard bypass", false);
    private final NumberSetting reactionMin = new NumberSetting(this, "Reaction min", 450.0F, 420.0F, 1500.0F, 10.0F)
        .setVisible(() -> this.totemGuardBypass.getValue() && !this.legitBypass.getValue());
    private final NumberSetting reactionMax = new NumberSetting(this, "Reaction max", 750.0F, 420.0F, 2000.0F, 10.0F)
        .setVisible(() -> this.totemGuardBypass.getValue() && !this.legitBypass.getValue());
    private final NumberSetting clickDelayMin = new NumberSetting(this, "Click delay min", 120.0F, 100.0F, 500.0F, 10.0F)
        .setVisible(() -> this.totemGuardBypass.getValue() && !this.legitBypass.getValue());
    private final NumberSetting clickDelayMax = new NumberSetting(this, "Click delay max", 280.0F, 100.0F, 800.0F, 10.0F)
        .setVisible(() -> this.totemGuardBypass.getValue() && !this.legitBypass.getValue());
    private final MultiModeSetting swapPatterns = new MultiModeSetting(
            this, "Swap patterns", new BooleanSetting("Swap", true), new BooleanSetting("Pickup", true), new BooleanSetting("Number key", true)
        )
        .setVisible(() -> this.legitBypass.getValue() || this.totemGuardBypass.getValue());
    private final BooleanSetting duplicateSlotGuard = new BooleanSetting(this, "Duplicate slot guard", true)
        .setVisible(() -> this.legitBypass.getValue() || this.totemGuardBypass.getValue());
    private final Queue<Packet<?>> queue = new ConcurrentLinkedQueue<>();
    private final Deque<Vec3d> deque = new ArrayDeque<>(4);
    private final List<Vec3d> list = new ArrayList<>();
    private final StopwatchTimer stopwatchTimer = new StopwatchTimer();
    private ItemStack empty = ItemStack.EMPTY;
    private int totem = -1;
    private int intValue11;
    private boolean flag21;
    private int totem2 = -1;
    private int selectedSlot5 = -1;
    private volatile boolean flag22;
    private AutoTotem.Mode_lb modeLb = AutoTotem.Mode_lb.IDLE;
    private AutoTotem.Mode_nb swapMethod;
    private int guardHotbarTotem = -1;
    private int selectedSlot6 = -1;
    private int intValue12 = 40;
    private int intValue13;
    private long lastTime7;
    private long longValue2;
    private boolean flag23;
    private boolean flag24;
    private boolean flag25;
    private boolean isOf;
    private double doubleValue2 = Double.NaN;
    private double doubleValue3 = Double.NaN;

    public static AutoTotem get() {
        return Modules.get(AutoTotem.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.flag24 && mc.player != null) {
            PlayerInput input = moveInputEvent.getInput();
            moveInputEvent.setForward(0.0F);
            moveInputEvent.setStrafe(0.0F);
            moveInputEvent.setInput(new PlayerInput(false, false, false, false, false, input.sneak(), false));
        }
    }

    private boolean canOperate() {
        boolean flagx;
        if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.isAlive() && !mc.player.isSpectator()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void tickTotemLogic() {
        if (this.modeLb == AutoTotem.Mode_lb.IDLE) {
            boolean isHealthLow = this.isHealthLow();
            boolean shouldKeepOrb = this.shouldKeepOrb();
            boolean flag2x;
            if (!isHealthLow && !shouldKeepOrb && (!this.item.is("Totem") || !this.alwaysTotem.getValue())) {
                flag2x = false;
            } else {
                flag2x = true;
            }

            if (!this.isBusyEating(isHealthLow)) {
                if (!flag2x) {
                    if (this.flag21 && !this.empty.isEmpty()) {
                        int i = Math.round(this.swapBackDelay.getValue() * 20.0F);
                        this.intValue11++;
                        if (this.intValue11 >= i) {
                            this.restoreSavedItem();
                        }
                    } else if (!this.item.is("Totem")) {
                        this.swapPreferredItem();
                    }
                } else {
                    this.intValue11 = 0;
                    if (!(this.cooldownAfterPop.getValue() > 0.0F)
                        || this.stopwatchTimer.isReached(this.cooldownAfterPop.getValue().longValue())
                        || mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                        this.onTotemNeeded(isHealthLow);
                        this.refillHotbarTotem();
                    }
                }
            }
        } else {
            this.tickSwap();
        }
    }

    private int guardHotbarTotem() {
        if (this.legitBypass.getValue()
            && !this.bypassMode.is("Silent")
            && this.hotbarTotem.getValue()
            && mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
            && !mc.player.getInventory().getStack(this.hotbarTotemSlot.getValue().intValue() + -1).isOf(Items.TOTEM_OF_UNDYING)) {
            for (int k = 9; k < 36; k++) {
                if (mc.player.getInventory().getStack(k).isOf(Items.TOTEM_OF_UNDYING)) {
                    return k;
                }
            }
        }

        return -1;
    }

    private boolean isBusyEating(boolean isHealthLow) {
        boolean flag1;
        if (this.noSwapWhileEating.getValue() && mc.player.isUsingItem() && !isHealthLow) {
            boolean flagx;
            if (mc.player.getActiveItem().getItem() instanceof ShieldItem) {
                flagx = false;
            } else {
                flagx = true;
            }

            flag1 = flagx;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private void blockSlotPacket(PacketEvent packetEvent) {
        if (this.isDuplicateGuardActive()) {
            Packet packet = packetEvent.getPacket();
            if (packet instanceof UpdateSelectedSlotC2SPacket) {
                int selectedSlot = ((UpdateSelectedSlotC2SPacket)packet).getSelectedSlot();
                if (selectedSlot != this.selectedSlot5) {
                    this.selectedSlot5 = selectedSlot;
                } else {
                    packetEvent.cancel();
                }
            }
        }
    }

    private void processPackets() {
        while (true) {
            Object object = this.queue.poll();
            if (object == null) {
                return;
            }

            if (object instanceof EntityStatusS2CPacket) {
                if (((EntityStatusS2CPacket)object).getStatus() == 35 && ((EntityStatusS2CPacket)object).getEntity(mc.world) == mc.player) {
                    this.stopwatchTimer.reset();
                    this.totem2 = -1;
                    this.intValue11 = 0;
                    if (this.instantReTotem.getValue()) {
                        this.handleTotemPop();
                    }

                    if (this.modeLb != AutoTotem.Mode_lb.WAITING) {
                        int j = this.intValue12;
                        if (j == 40) {
                            continue;
                        }
                    }

                    this.endSwap(false);
                }
            } else if (object instanceof EntitySpawnS2CPacket) {
                if (((EntitySpawnS2CPacket)object).getEntityType() == EntityType.END_CRYSTAL) {
                    this.list.add(new Vec3d(((EntitySpawnS2CPacket)object).getX(), ((EntitySpawnS2CPacket)object).getY(), ((EntitySpawnS2CPacket)object).getZ()));
                }
            } else if (object instanceof BlockUpdateS2CPacket) {
                if (((BlockUpdateS2CPacket)object).getState().isOf(Blocks.RESPAWN_ANCHOR)) {
                    this.intValue11 = 0;
                }
            } else if (object instanceof ExplosionS2CPacket) {
                this.intValue11 = 0;
            }
        }
    }

    private void handleTotemPop() {
        if (!mc.player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING) && mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            mc.player.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
        }
    }

    private void recordPosition() {
        this.deque.addLast(mc.player.getEntityPos());

        while (this.deque.size() > 3) {
            this.deque.removeFirst();
        }
    }

    private Vec3d oldestPosition() {
        Object object;
        if (this.deque.size() >= 3) {
            Object object2 = this.deque.peekFirst();
            if (object2 == null) {
                object = object2;
            } else {
                object = object2;
            }
        } else {
            object = null;
        }

        return (Vec3d)object;
    }

    private boolean isDuplicateGuardActive() {
        boolean flagx;
        if ((this.legitBypass.getValue() || this.totemGuardBypass.getValue()) && this.duplicateSlotGuard.getValue()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void refillHotbarTotem() {
        if (this.modeLb == AutoTotem.Mode_lb.IDLE) {
            int guardHotbarTotem = this.guardHotbarTotem();
            if (guardHotbarTotem != -1) {
                this.startSwap(guardHotbarTotem, this.hotbarTotemSlot.getValue().intValue() - 1);
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (nativeModuleGate && this.flag22) {
            this.flag22 = false;
            if (this.canOperate()) {
                this.processPackets();
                this.tickTotemLogic();
                this.list.clear();
            } else {
                this.resetAll(true);
            }
        }
    }

    public boolean isSwapping() {
        boolean flagx;
        if (this.isEnabled()
            && (
                this.flag24
                    || this.modeLb == AutoTotem.Mode_lb.EXECUTING
                    || this.modeLb == AutoTotem.Mode_lb.OPENING_INV
                    || this.modeLb == AutoTotem.Mode_lb.CLOSING_INV
            )) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private AutoTotem.Mode_nb chooseSwapMethod() {
        int j = this.intValue12;
        AutoTotem.Mode_nb swap;
        if (j == 40) {
            ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
            boolean flagx;
            if (currentScreenHandler != mc.player.playerScreenHandler) {
                flagx = false;
            } else {
                flagx = true;
            }

            ArrayList list = new ArrayList();
            if (this.swapPatterns.getValue("Swap")) {
                list.add(AutoTotem.Mode_nb.SWAP);
            }

            if (this.swapPatterns.getValue("Pickup") && flagx && currentScreenHandler.getCursorStack().isEmpty()) {
                list.add(AutoTotem.Mode_nb.PICKUP);
            }

            if (this.swapPatterns.getValue("Number key") && flagx) {
                int guardHotbarTotem = this.guardHotbarTotem;
                if (guardHotbarTotem >= 9 && mc.player.getMainHandStack().isEmpty()) {
                    list.add(AutoTotem.Mode_nb.NUMBER_KEY);
                }
            }

            if (!list.isEmpty()) {
                Object object = list.get(SECURE_RANDOM.nextInt(list.size()));
                return (AutoTotem.Mode_nb)object;
            }

            swap = AutoTotem.Mode_nb.SWAP;
        } else {
            swap = AutoTotem.Mode_nb.SWAP;
        }

        return swap;
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (nativeModuleGate) {
            if (!packetEvent.isSend()) {
                Packet packet = packetEvent.getPacket();
                if (packet instanceof UpdateSelectedSlotS2CPacket) {
                    this.selectedSlot5 = -1;
                } else if (packet instanceof EntityStatusS2CPacket
                    || packet instanceof EntitySpawnS2CPacket
                    || packet instanceof BlockUpdateS2CPacket
                    || packet instanceof ExplosionS2CPacket
                    || packet instanceof HealthUpdateS2CPacket
                    || packet instanceof ScreenHandlerSlotUpdateS2CPacket
                    || packet instanceof InventoryS2CPacket) {
                    this.queue.add(packet);
                    if (packet instanceof EntityStatusS2CPacket && ((EntityStatusS2CPacket)packet).getStatus() == 35) {
                        this.flag22 = true;
                    } else if (packet instanceof EntitySpawnS2CPacket && ((EntitySpawnS2CPacket)packet).getEntityType() == EntityType.END_CRYSTAL
                        || packet instanceof BlockUpdateS2CPacket && ((BlockUpdateS2CPacket)packet).getState().isOf(Blocks.RESPAWN_ANCHOR)
                        || packet instanceof HealthUpdateS2CPacket
                        || packet instanceof ExplosionS2CPacket
                        || packet instanceof ScreenHandlerSlotUpdateS2CPacket
                        || packet instanceof InventoryS2CPacket) {
                        this.flag22 = true;
                    }
                }
            } else {
                this.blockSlotPacket(packetEvent);
            }
        }
    }

    private boolean isObsidianNearby() {
        if (this.obsidianNearby.getValue()) {
            int distanceToObsidian = this.distanceToObsidian.getValue().intValue();
            BlockPos blockPos = mc.player.getBlockPos();
            Mutable mutable = new Mutable();

            for (int j = 0 - distanceToObsidian; j <= distanceToObsidian; j++) {
                for (int k = 0 - distanceToObsidian; k <= distanceToObsidian; k++) {
                    for (int l = 0 - distanceToObsidian; l <= distanceToObsidian; l++) {
                        mutable.set(blockPos.getX() + j, blockPos.getY() + k, blockPos.getZ() + l);
                        if (mc.world.getBlockState(mutable).isOf(Blocks.OBSIDIAN)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetAll(true);
        this.selectedSlot5 = -1;
    }

    public boolean holdsSprint() {
        boolean flagx;
        if (this.isEnabled() && this.flag24) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (nativeModuleGate) {
            if (this.canOperate()) {
                this.processPackets();
                this.recordPosition();
                this.tickTotemLogic();
                this.list.clear();
                this.flag22 = false;
            } else {
                this.resetAll(true);
            }
        }
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (this.bindSwap.getValue() && this.canOperate() && keyEvent.getKey() == this.swapBind.get() && mc.currentScreen == null) {
            Item item = mc.player.getOffHandStack().getItem();
            Item totemOfUndying;
            if (item != Items.TOTEM_OF_UNDYING) {
                totemOfUndying = Items.TOTEM_OF_UNDYING;
            } else {
                Item totemOfUndying2;
                if (!this.item.is("Crystal")) {
                    Item totemOfUndying3;
                    if (!this.item.is("Gapple") && this.hasItem(Items.SHIELD)) {
                        totemOfUndying3 = Items.SHIELD;
                    } else {
                        totemOfUndying3 = this.fallbackItem();
                    }

                    totemOfUndying2 = totemOfUndying3;
                } else {
                    totemOfUndying2 = Items.END_CRYSTAL;
                }

                totemOfUndying = totemOfUndying2;
            }

            if (item != totemOfUndying) {
                for (int totem = 0; totem < 36; totem++) {
                    if (mc.player.getInventory().getStack(totem).isOf(totemOfUndying)) {
                        if (!this.usesBypass()) {
                            this.quickSwap(totem, false);
                        } else {
                            this.beginSwapFrom(totem);
                        }
                        break;
                    }
                }
            }
        }
    }

    private boolean isAnchorNearby() {
        if (this.anchor.getValue()) {
            BlockPos blockPos = mc.player.getBlockPos();
            if (ExplosionUtil.anchorsExplode(blockPos)) {
                Mutable mutable = new Mutable();

                for (int i = -5; i <= 5; i++) {
                    for (int j = -5; j <= 5; j++) {
                        for (int k = -5; k <= 5; k++) {
                            mutable.set(blockPos.getX() + i, blockPos.getY() + j, blockPos.getZ() + k);
                            BlockState blockState = mc.world.getBlockState(mutable);
                            if (blockState.isOf(Blocks.RESPAWN_ANCHOR) && (Integer)blockState.get(RespawnAnchorBlock.CHARGES) > 0) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    private boolean isCrystalNearby() {
        if (this.endCrystal.getValue() && mc.player != null && mc.world != null) {
            double range = (double)this.distanceToCrystal.getValue().floatValue();
            Box box = mc.player.getBoundingBox().expand(range);
            double rangeSq = range * range;

            for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive)) {
                if (mc.player.squaredDistanceTo(crystal) <= rangeSq) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isTntNearby() {
        if (this.dynamite.getValue()) {
            float distanceToTNT = this.distanceToTNT.getValue();
            float distanceToTNT2 = this.distanceToTNT.getValue();
            Box box = mc.player.getBoundingBox().expand((double)this.distanceToTNT.getValue().floatValue());
            ClientWorld world = mc.world;
            ClientPlayerEntity player = mc.player;

            for (Object otherEntity : world.getOtherEntities(player, box)) {
                if (otherEntity instanceof TntEntity || otherEntity instanceof TntMinecartEntity) {
                    double squaredDistance = mc.player.squaredDistanceTo((Entity)otherEntity);
                    if (!(squaredDistance > (double)(distanceToTNT * distanceToTNT2)) && (squaredDistance == (double)(distanceToTNT * distanceToTNT2) || (double)(distanceToTNT * distanceToTNT2) > squaredDistance)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean isTridentNearby() {
        if (this.trident.getValue() && mc.player != null && mc.world != null) {
            double range = (double)this.distanceToTrident.getValue().floatValue();
            Box box = mc.player.getBoundingBox().expand(range);
            double rangeSq = range * range;

            for (TridentEntity entity : mc.world.getEntitiesByClass(TridentEntity.class, box, Entity::isAlive)) {
                if (entity.getOwner() != mc.player && !entity.isInGround() && mc.player.squaredDistanceTo(entity) <= rangeSq) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isCreeperNearby() {
        if (this.creeper.getValue() && mc.player != null && mc.world != null) {
            Box box = mc.player.getBoundingBox().expand(6.0);

            for (CreeperEntity entity : mc.world.getEntitiesByClass(CreeperEntity.class, box, Entity::isAlive)) {
                if (mc.player.squaredDistanceTo(entity) <= 36.0) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isFallingMaceNearby() {
        if (this.fallingMace.getValue() && mc.player != null && mc.world != null) {
            double range = (double)this.maceRange.getValue().floatValue();
            double height = (double)this.maceHeight.getValue().floatValue();
            Box box = mc.player.getBoundingBox().expand(range, height + 6.0, range);

            for (PlayerEntity player : mc.world.getEntitiesByClass(PlayerEntity.class, box, Entity::isAlive)) {
                if (player != mc.player && player.getMainHandStack().isOf(Items.MACE)) {
                    double deltaX = player.getX() - mc.player.getX();
                    double dz = player.getZ() - mc.player.getZ();
                    double dy = player.getY() - mc.player.getY();
                    if (!player.isOnGround() && player.fallDistance > 1.5 && deltaX * deltaX + dz * dz <= range * range && dy >= -1.0 && dy <= height + 6.0) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean isFallDangerous(float effectiveHealth) {
        if (this.fall.getValue()
            && !mc.player.isTouchingWater()
            && !mc.player.isClimbing()
            && !mc.player.isGliding()
            && !mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            double fallDistance = mc.player.fallDistance;
            if (fallDistance > 3.0 || fallDistance != 3.0 && !(3.0 > fallDistance)) {
                double d1 = Math.ceil(fallDistance - 3.0);
                StatusEffectInstance statusEffect = mc.player.getStatusEffect(StatusEffects.RESISTANCE);
                float f;
                if (statusEffect == null) {
                    f = (float)d1;
                } else {
                    int amplifier = statusEffect.getAmplifier();
                    f = Math.max(0.0F, (float)(25 - (amplifier + 1 + (amplifier + 1) * 4)) * (float)d1 / 25.0F);
                }

                boolean flagx;
                if (!(f > effectiveHealth) && f != effectiveHealth) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                return flagx;
            }
        }

        return false;
    }

    private void clearSavedItem() {
        this.empty = ItemStack.EMPTY;
        this.totem = -1;
        this.intValue11 = 0;
        this.flag21 = false;
        this.totem2 = -1;
    }

    private boolean isElytraFallDangerous() {
        boolean flag1;
        if (this.fall.getValue()
            && !mc.player.isOnGround()
            && !mc.player.isTouchingWater()
            && !mc.player.isClimbing()
            && !mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            boolean flagx;
            label25: {
                if (fallBonus(mc.player.isOnGround(), mc.player.getVelocity().y) > 0.5F) {
                    double y = mc.player.getVelocity().y;
                    if (!(y > -0.85) && y != -0.85 && -0.85 > y && mc.player.fallDistance > 5.0) {
                        flagx = true;
                        break label25;
                    }
                }

                flagx = false;
            }

            flag1 = flagx;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private void resetAll(boolean var1) {
        this.queue.clear();
        this.list.clear();
        this.deque.clear();
        this.flag22 = false;
        this.endSwap(var1);
        this.clearSavedItem();
    }

    private boolean isHealthLow() {
        float effectiveHealth = this.effectiveHealth();
        boolean isFallDangerous;
        if (!(elytraBonus(mc.player.getHealth(), effectiveHealth - mc.player.getHealth(), this.health.getValue()) > 0.5F)
            && (
                !this.healthWithElytra.getValue()
                    || !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                    || !(elytraBonus(mc.player.getHealth(), effectiveHealth - mc.player.getHealth(), this.healthWhileUsingElytra.getValue()) > 0.5F)
            )
            && !this.isCrystalLethal(effectiveHealth)
            && !this.isAnchorLethal(effectiveHealth)
            && !this.isTntLethal(effectiveHealth)
            && !this.isFallingMaceNearby()) {
            isFallDangerous = this.isFallDangerous(effectiveHealth);
        } else {
            isFallDangerous = true;
        }

        return isFallDangerous;
    }

    private boolean shouldKeepOrb() {
        boolean flagx;
        if (this.doNotSwapIfOrb.getValue() && mc.player.getOffHandStack().getItem() instanceof PlayerHeadItem) {
            flagx = true;
        } else {
            flagx = false;
        }

        boolean flag1;
        if (flagx || !this.isCrystalNearby() && !this.isAnchorNearby() && !this.isTntNearby() && !this.isCreeperNearby() && !this.isObsidianNearby()) {
            boolean flag2x;
            if (!this.isTridentNearby() && !this.isElytraFallDangerous()) {
                flag2x = false;
            } else {
                flag2x = true;
            }

            flag1 = flag2x;
        } else {
            flag1 = true;
        }

        return flag1;
    }

    private static float fallBonus(boolean isOnGround, double y) {
        return !isOnGround && y < 0.0 ? 1.0F : 0.0F;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetAll(true);
    }

    private void notifySwap(ItemStack offHandStack) {
        if (this.swapNotifications.getValue() && !offHandStack.isEmpty()) {
            Notifications.send("Totem inserted", Notifications.Mode_nr.MODULE, offHandStack, 1500L);
        }
    }

    private static float elytraBonus(float health, float var1, float healthWhileUsingElytra) {
        return health + var1 <= healthWhileUsingElytra ? 1.0F : 0.0F;
    }

    private boolean isCrystalLethal(float effectiveHealth) {
        if (this.lethalCrystal.getValue()) {
            Box box = mc.player.getBoundingBox().expand(12.0);
            Vec3d oldestPosition;
            if (!this.predictPosition.getValue()) {
                oldestPosition = null;
            } else {
                oldestPosition = this.oldestPosition();
            }

            Iterator iterator = mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive).iterator();

            while (iterator.hasNext()) {
                if (this.isExplosionLethal(((EndCrystalEntity)iterator.next()).getEntityPos(), 6.0F, null, effectiveHealth, oldestPosition)) {
                    return true;
                }
            }

            for (Object entityPos : this.list) {
                double squaredDistance = mc.player.squaredDistanceTo((Vec3d)entityPos);
                if (!(squaredDistance > 144.0) && (squaredDistance == 144.0 || 144.0 > squaredDistance) && this.isExplosionLethal((Vec3d)entityPos, 6.0F, null, effectiveHealth, oldestPosition)) {
                    return true;
                }
            }
        }

        return false;
    }

    private float effectiveHealth() {
        StatusEffectInstance statusEffect = mc.player.getStatusEffect(StatusEffects.ABSORPTION);
        if (statusEffect != null) {
            int duration = statusEffect.getDuration();
            if (duration > 40) {
                float absorptionAmount = mc.player.getAbsorptionAmount();
                return absorptionAmount + mc.player.getHealth();
            }
        }

        float f = 0.0F;
        return f + mc.player.getHealth();
    }

    private boolean isAnchorLethal(float effectiveHealth) {
        if (this.anchor.getValue()) {
            BlockPos blockPos = mc.player.getBlockPos();
            if (ExplosionUtil.anchorsExplode(blockPos)) {
                Vec3d oldestPosition;
                if (!this.predictPosition.getValue()) {
                    oldestPosition = null;
                } else {
                    oldestPosition = this.oldestPosition();
                }

                Mutable mutable = new Mutable();

                for (int k = -6; k <= 6; k++) {
                    for (int l1 = -6; l1 <= 6; l1++) {
                        for (int i3 = -6; i3 <= 6; i3++) {
                            mutable.set(blockPos.getX() + k, blockPos.getY() + l1, blockPos.getZ() + i3);
                            BlockState blockState = mc.world.getBlockState(mutable);
                            if (blockState.isOf(Blocks.RESPAWN_ANCHOR)
                                && (Integer)blockState.get(RespawnAnchorBlock.CHARGES) > 0
                                && this.isExplosionLethal(Vec3d.ofCenter(mutable), 5.0F, mutable.toImmutable(), effectiveHealth, oldestPosition)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    private boolean isTntLethal(float effectiveHealth) {
        if (this.dynamite.getValue()) {
            Box box = mc.player.getBoundingBox().expand(10.0);
            Vec3d oldestPosition;
            if (!this.predictPosition.getValue()) {
                oldestPosition = null;
            } else {
                oldestPosition = this.oldestPosition();
            }

            for (Object otherEntity : mc.world.getOtherEntities(mc.player, box)) {
                if ((otherEntity instanceof TntEntity || otherEntity instanceof TntMinecartEntity)
                    && this.isExplosionLethal(((Entity)otherEntity).getEntityPos(), 4.0F, null, effectiveHealth, oldestPosition)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isExplosionLethal(Vec3d entityPos, float var2, BlockPos pos, float effectiveHealth, Vec3d oldestPosition) {
        float f = ExplosionUtil.damage(entityPos, var2, mc.player, pos);
        if (!(f > effectiveHealth) && f != effectiveHealth) {
            Vec3d entityPos2 = mc.player.getEntityPos();
            double squaredDistance = entityPos2.squaredDistanceTo(entityPos);
            if (oldestPosition != null) {
                double squaredDistance2 = oldestPosition.squaredDistanceTo(entityPos);
                if (!(squaredDistance2 > squaredDistance)
                    && squaredDistance2 != squaredDistance
                    && squaredDistance > squaredDistance2
                    && !(squaredDistance2 > ((double)var2 + (double)var2) * ((double)var2 + (double)var2))
                    && (
                        squaredDistance2 == ((double)var2 + (double)var2) * ((double)var2 + (double)var2)
                            || ((double)var2 + (double)var2) * ((double)var2 + (double)var2) > squaredDistance2
                    )) {
                    if (!(f > 0.0F)) {
                        if (ExplosionUtil.reaches(oldestPosition.add(0.0, (double)mc.player.getStandingEyeHeight(), 0.0), entityPos, pos, mc.player)) {
                            double length = Math.sqrt(squaredDistance2);
                            if ((float)(
                                        (
                                                    (1.0 - length / ((double)var2 + (double)var2)) * (1.0 - length / ((double)var2 + (double)var2))
                                                        + (1.0 - length / ((double)var2 + (double)var2))
                                                )
                                                * 0.5
                                                * 7.0
                                                * ((double)var2 + (double)var2)
                                            + 1.0
                                    )
                                    * 0.5F
                                > effectiveHealth) {
                                return true;
                            }

                            if ((float)(
                                        (
                                                    (1.0 - length / ((double)var2 + (double)var2)) * (1.0 - length / ((double)var2 + (double)var2))
                                                        + (1.0 - length / ((double)var2 + (double)var2))
                                                )
                                                * 0.5
                                                * 7.0
                                                * ((double)var2 + (double)var2)
                                            + 1.0
                                    )
                                    * 0.5F
                                == effectiveHealth) {
                                return true;
                            }
                        }
                    } else {
                        double length = Math.sqrt(squaredDistance);
                        double length2 = Math.sqrt(squaredDistance2);
                        if (!(length / ((double)var2 + (double)var2) > 1.0)
                            && length / ((double)var2 + (double)var2) != 1.0
                            && 1.0 > length / ((double)var2 + (double)var2)
                            && !(length2 / ((double)var2 + (double)var2) > 1.0)
                            && length2 / ((double)var2 + (double)var2) != 1.0
                            && 1.0 > length2 / ((double)var2 + (double)var2)) {
                            double d5 = Math.max(
                                0.01,
                                (1.0 - length / ((double)var2 + (double)var2)) * (1.0 - length / ((double)var2 + (double)var2))
                                    + (1.0 - length / ((double)var2 + (double)var2))
                            );
                            if ((float)(
                                            (
                                                    (1.0 - length2 / ((double)var2 + (double)var2)) * (1.0 - length2 / ((double)var2 + (double)var2))
                                                        + (1.0 - length2 / ((double)var2 + (double)var2))
                                                )
                                                / d5
                                        )
                                        * f
                                    > effectiveHealth
                                || (float)(
                                            (
                                                    (1.0 - length2 / ((double)var2 + (double)var2)) * (1.0 - length2 / ((double)var2 + (double)var2))
                                                        + (1.0 - length2 / ((double)var2 + (double)var2))
                                                )
                                                / d5
                                        )
                                        * f
                                    == effectiveHealth) {
                                return true;
                            }
                        }
                    }
                }
            }

            double squaredDistance2 = entityPos2.add(mc.player.getVelocity()).squaredDistanceTo(entityPos);
            if (!(f > 0.0F)
                || squaredDistance2 > squaredDistance
                || squaredDistance2 == squaredDistance
                || !(squaredDistance > squaredDistance2)
                || squaredDistance2 > ((double)var2 + (double)var2) * ((double)var2 + (double)var2)
                || squaredDistance2 != ((double)var2 + (double)var2) * ((double)var2 + (double)var2) && !(((double)var2 + (double)var2) * ((double)var2 + (double)var2) > squaredDistance2)
                )
             {
                return false;
            }

            double length = Math.sqrt(squaredDistance);
            double length2 = Math.sqrt(squaredDistance2);
            if (length / ((double)var2 + (double)var2) > 1.0
                || length / ((double)var2 + (double)var2) == 1.0
                || !(1.0 > length / ((double)var2 + (double)var2))
                || length2 / ((double)var2 + (double)var2) > 1.0
                || length2 / ((double)var2 + (double)var2) == 1.0
                || !(1.0 > length2 / ((double)var2 + (double)var2))) {
                return false;
            }

            double d9 = Math.max(
                0.01, (1.0 - length / ((double)var2 + (double)var2)) * (1.0 - length / ((double)var2 + (double)var2)) + (1.0 - length / ((double)var2 + (double)var2))
            );
            if (!(
                (float)(
                            (
                                    (1.0 - length2 / ((double)var2 + (double)var2)) * (1.0 - length2 / ((double)var2 + (double)var2))
                                        + (1.0 - length2 / ((double)var2 + (double)var2))
                                )
                                / d9
                        )
                        * f
                    > effectiveHealth
            )) {
                if ((float)(
                            (
                                    (1.0 - length2 / ((double)var2 + (double)var2)) * (1.0 - length2 / ((double)var2 + (double)var2))
                                        + (1.0 - length2 / ((double)var2 + (double)var2))
                                )
                                / d9
                        )
                        * f
                    == effectiveHealth) {
                    return true;
                }

                return false;
            }
        }

        return true;
    }

    private boolean quickSwap(int totem, boolean var2) {
        ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
        if (currentScreenHandler != null) {
            ItemStack offHandStack = mc.player.getOffHandStack();
            if (var2 && !this.flag21 && !offHandStack.isEmpty() && !offHandStack.isOf(Items.TOTEM_OF_UNDYING)) {
                this.empty = offHandStack.copy();
                this.totem = totem;
                this.flag21 = true;
            }

            if (this.swapMode.is("Hotbar F-Swap") && totem < 9 && mc.currentScreen == null) {
                this.swapViaHotbar(totem);
                return true;
            }

            int k = this.toScreenSlot(currentScreenHandler, totem);
            if (k != -1) {
                ClientPlayerInteractionManager interactionManager = mc.interactionManager;
                int syncId = currentScreenHandler.syncId;
                interactionManager.clickSlot(syncId, k, 40, SlotActionType.SWAP, mc.player);
                if (mc.currentScreen == null && currentScreenHandler == mc.player.playerScreenHandler) {
                    mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(currentScreenHandler.syncId));
                }

                return true;
            }
        }

        return false;
    }

    private void swapViaHotbar(int totem) {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        if (totem != selectedSlot) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(totem));
            mc.player.getInventory().setSelectedSlot(totem);
        }

        ItemStack mainHandStack = mc.player.getMainHandStack();
        ItemStack offHandStack = mc.player.getOffHandStack();
        ClientPlayerEntity player = mc.player;
        Hand mainHand = Hand.MAIN_HAND;
        player.setStackInHand(mainHand, offHandStack);
        mc.player.setStackInHand(Hand.OFF_HAND, mainHandStack);
        mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
        if (totem != selectedSlot) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
            mc.player.getInventory().setSelectedSlot(selectedSlot);
        }
    }

    private boolean isSameItem(ItemStack stack, ItemStack empty) {
        boolean flag1;
        if (!stack.isEmpty() && !empty.isEmpty()) {
            boolean flagx;
            if (stack.getItem() == empty.getItem() && stack.hasGlint() == empty.hasGlint()) {
                flagx = true;
            } else {
                flagx = false;
            }

            flag1 = flagx;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private void restoreSavedItem() {
        if (this.flag21 && !this.empty.isEmpty()) {
            ItemStack offHandStack = mc.player.getOffHandStack();
            if (!this.isSameItem(offHandStack, this.empty) && (offHandStack.isEmpty() || offHandStack.isOf(Items.TOTEM_OF_UNDYING))) {
                int savedItemSlot = this.findSavedItemSlot();
                if (savedItemSlot != -1) {
                    if (!this.usesBypass()) {
                        if (this.quickSwap(savedItemSlot, false)) {
                            this.clearSavedItem();
                            return;
                        }
                    } else {
                        this.beginSwapFrom(savedItemSlot);
                    }

                    return;
                }
            }
        }

        this.clearSavedItem();
    }

    private int findSavedItemSlot() {
        if (this.totem >= 0) {
            int totem = this.totem;
            if (totem < 36 && this.isSameItem(mc.player.getInventory().getStack(this.totem), this.empty)) {
                return this.totem;
            }
        }

        for (int l = 0; l < 36; l++) {
            if (ItemStack.areItemsAndComponentsEqual(mc.player.getInventory().getStack(l), this.empty)) {
                return l;
            }
        }

        for (int k1 = 0; k1 < 36; k1++) {
            if (this.isSameItem(mc.player.getInventory().getStack(k1), this.empty)) {
                return k1;
            }
        }

        return -1;
    }

    private void swapPreferredItem() {
        Item preferredItem = this.preferredItem();
        if (preferredItem != null
            && !mc.player.getOffHandStack().isOf(preferredItem)
            && (preferredItem != Items.SHIELD || !mc.player.getItemCooldownManager().isCoolingDown(Items.SHIELD.getDefaultStack()))) {
            for (int totem = 0; totem < 36; totem++) {
                if (mc.player.getInventory().getStack(totem).isOf(preferredItem)) {
                    if (!this.usesBypass()) {
                        this.quickSwap(totem, false);
                    } else {
                        this.beginSwapFrom(totem);
                    }
                    break;
                }
            }
        }
    }

    private Item preferredItem() {
        if (this.gappleOnUse.getValue() && mc.options.useKey.isPressed()) {
            ItemStack mainHandStack = mc.player.getMainHandStack();
            if (mainHandStack.isIn(ItemTags.SWORDS)
                || mainHandStack.getItem() instanceof AxeItem
                || mainHandStack.getItem() instanceof TridentItem) {
                return this.fallbackItem();
            }
        }

        Item fallbackItem;
        if (!this.item.is("Gapple")) {
            if (this.item.is("Crystal")) {
                return Items.END_CRYSTAL;
            }

            if (!this.item.is("Shield")) {
                return Items.TOTEM_OF_UNDYING;
            }

            float effectiveHealth = this.effectiveHealth();
            float shieldHP = this.shieldHP.getValue();
            if (!(effectiveHealth > shieldHP) && (effectiveHealth == shieldHP || shieldHP > effectiveHealth)) {
                return this.fallbackItem();
            }

            boolean flagx;
            if (this.hasItem(Items.SHIELD) && !mc.player.getItemCooldownManager().isCoolingDown(Items.SHIELD.getDefaultStack())) {
                flagx = true;
            } else {
                flagx = false;
            }

            Item shield;
            if (!flagx) {
                shield = this.fallbackItem();
            } else {
                shield = Items.SHIELD;
            }

            fallbackItem = shield;
        } else {
            fallbackItem = this.fallbackItem();
        }

        return fallbackItem;
    }

    private boolean hasItem(Item shield) {
        int i = 0;

        boolean flagx;
        while (true) {
            if (i < 36) {
                if (!mc.player.getInventory().getStack(i).isOf(shield)) {
                    i++;
                    continue;
                }

                flagx = true;
                break;
            }

            flagx = false;
            break;
        }

        return flagx;
    }

    private boolean usesBypass() {
        boolean flagx;
        if (!this.legitBypass.getValue() && !this.totemGuardBypass.getValue()) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private Item fallbackItem() {
        Item goldenApple;
        if (this.crapple.getValue()
            && this.hasItem(Items.GOLDEN_APPLE)
            && (mc.player.hasStatusEffect(StatusEffects.ABSORPTION) || !this.hasItem(Items.ENCHANTED_GOLDEN_APPLE))) {
            goldenApple = Items.GOLDEN_APPLE;
        } else {
            goldenApple = Items.ENCHANTED_GOLDEN_APPLE;
        }

        return goldenApple;
    }

    private void startSwap(int guardHotbarTotem, int var2) {
        if (this.modeLb == AutoTotem.Mode_lb.IDLE) {
            this.isOf = false;
            this.startSwapKeepingState(guardHotbarTotem, var2);
        }
    }

    private void startSwapKeepingState(int guardHotbarTotem, int var2) {
        label27: {
            this.guardHotbarTotem = guardHotbarTotem;
            this.intValue12 = var2;
            this.intValue13 = 0;
            this.flag23 = false;
            this.flag25 = false;
            if (!this.legitBypass.getValue()) {
                this.modeLb = AutoTotem.Mode_lb.WAITING;
                this.lastTime7 = System.currentTimeMillis() + this.randomDelay(this.reactionMin, this.reactionMax);
            } else {
                long i = this.randomDelay(this.legitDelayMin, this.legitDelayMax);
                long lastTime;
                if (!this.bypassMode.is("Strict inv")) {
                    if (!this.bypassMode.is("Open inv")) {
                        this.modeLb = AutoTotem.Mode_lb.WAITING;
                        lastTime = i + System.currentTimeMillis();
                    } else {
                        if (mc.currentScreen != null && !(mc.currentScreen instanceof InventoryScreen)) {
                            break label27;
                        }

                        this.modeLb = AutoTotem.Mode_lb.WAITING;
                        lastTime = i + System.currentTimeMillis();
                    }
                } else {
                    if (!(mc.currentScreen instanceof InventoryScreen)) {
                        break label27;
                    }

                    this.modeLb = AutoTotem.Mode_lb.WAITING;
                    lastTime = i + System.currentTimeMillis();
                }

                this.lastTime7 = lastTime;
            }

            return;
        }

        this.endSwap(false);
    }

    private void beginSwapFrom(int totem) {
        if (this.modeLb == AutoTotem.Mode_lb.IDLE) {
            ItemStack stack = mc.player.getInventory().getStack(totem);
            if (!stack.isEmpty()) {
                ItemStack offHandStack = mc.player.getOffHandStack();
                if (!stack.isOf(Items.TOTEM_OF_UNDYING)
                    || !offHandStack.isOf(Items.TOTEM_OF_UNDYING)
                    || stack.hasGlint() != offHandStack.hasGlint()) {
                    if (stack.isOf(Items.TOTEM_OF_UNDYING)
                        && !this.flag21
                        && !offHandStack.isEmpty()
                        && !offHandStack.isOf(Items.TOTEM_OF_UNDYING)) {
                        this.empty = offHandStack.copy();
                        this.totem = totem;
                        this.flag21 = true;
                    }

                    this.isOf = stack.isOf(Items.TOTEM_OF_UNDYING);
                    this.startSwapKeepingState(totem, 40);
                }
            }
        }
    }

    private void tickSwap() {
        if (this.modeLb != AutoTotem.Mode_lb.IDLE) {
            long now = System.currentTimeMillis();
            if (this.modeLb != AutoTotem.Mode_lb.CLOSING_INV) {
                if (this.guardHotbarTotem >= 0 && this.guardHotbarTotem < 36) {
                    boolean flagx;
                    if (this.modeLb == AutoTotem.Mode_lb.EXECUTING && this.intValue13 != 0) {
                        flagx = false;
                    } else {
                        flagx = true;
                    }

                    if (flagx && mc.player.getInventory().getStack(this.guardHotbarTotem).isEmpty()) {
                        this.abortSwap();
                    } else if (this.modeLb != AutoTotem.Mode_lb.WAITING) {
                        if (this.modeLb != AutoTotem.Mode_lb.OPENING_INV) {
                            long j = this.longValue2;
                            int k;
                            if (now == j) {
                                k = 0;
                            } else {
                                k = now <= j ? -1 : 1;
                            }

                            if (k <= 0) {
                                if (this.legitBypass.getValue() && this.bypassMode.is("Silent") && this.stopSprint.getValue()) {
                                    if (!this.flag25) {
                                        this.flag25 = true;
                                        return;
                                    }
                                } else if (!this.legitBypass.getValue() && mc.player.isSprinting()) {
                                    return;
                                }

                                if (this.legitBypass.getValue() && !this.bypassMode.is("Silent")) {
                                    Screen currentScreen = mc.currentScreen;
                                    boolean flag1;
                                    if (currentScreen == null) {
                                        flag1 = false;
                                    } else {
                                        flag1 = currentScreen instanceof InventoryScreen;
                                    }

                                    if (!flag1) {
                                        this.abortSwap();
                                        return;
                                    }

                                    this.moveCursorToSlot((InventoryScreen)currentScreen, this.guardHotbarTotem);
                                }

                                long lastTime = this.lastTime7;
                                int i1;
                                if (now == lastTime) {
                                    i1 = 0;
                                } else {
                                    i1 = now <= lastTime ? -1 : 1;
                                }

                                if (i1 >= 0) {
                                    this.performSwap(now);
                                }
                            } else {
                                this.abortSwap();
                            }
                        } else {
                            Screen currentScreen = mc.currentScreen;
                            boolean flag2x;
                            if (currentScreen == null) {
                                flag2x = false;
                            } else {
                                flag2x = currentScreen instanceof InventoryScreen;
                            }

                            if (!flag2x) {
                                this.endSwap(false);
                            } else {
                                this.moveCursorToSlot((InventoryScreen)currentScreen, this.guardHotbarTotem);
                                long lastTime = this.lastTime7;
                                int k1;
                                if (now == lastTime) {
                                    k1 = 0;
                                } else {
                                    k1 = now <= lastTime ? -1 : 1;
                                }

                                if (k1 >= 0) {
                                    this.beginExecution(now);
                                }
                            }
                        }
                    } else if (this.isOf && mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) && this.isPreferredTotem(mc.player.getOffHandStack())) {
                        this.endSwap(false);
                    } else {
                        if (this.legitBypass.getValue() && this.bypassMode.is("Strict inv")) {
                            Screen currentScreen = mc.currentScreen;
                            boolean flag3x;
                            if (currentScreen == null) {
                                flag3x = false;
                            } else {
                                flag3x = currentScreen instanceof InventoryScreen;
                            }

                            if (!flag3x) {
                                this.endSwap(false);
                                return;
                            }

                            this.moveCursorToSlot((InventoryScreen)currentScreen, this.guardHotbarTotem);
                        }

                        long lastTime = this.lastTime7;
                        int i2;
                        if (now == lastTime) {
                            i2 = 0;
                        } else {
                            i2 = now <= lastTime ? -1 : 1;
                        }

                        if (i2 >= 0) {
                            if (this.legitBypass.getValue() && this.bypassMode.is("Open inv") && mc.currentScreen == null) {
                                mc.setScreen(new InventoryScreen(mc.player));
                                this.flag23 = true;
                                this.modeLb = AutoTotem.Mode_lb.OPENING_INV;
                                this.lastTime7 = now + Math.max(40L, this.randomDelay(this.legitDelayMin, this.legitDelayMax));
                                this.longValue2 = now + 1000L;
                            } else {
                                this.beginExecution(now);
                            }
                        }
                    }
                } else {
                    this.abortSwap();
                }
            } else {
                long lastTime = this.lastTime7;
                int k2;
                if (now == lastTime) {
                    k2 = 0;
                } else {
                    k2 = now <= lastTime ? -1 : 1;
                }

                if (k2 >= 0) {
                    if (this.flag23) {
                        Screen currentScreen = mc.currentScreen;
                        boolean flag4x;
                        if (currentScreen == null) {
                            flag4x = false;
                        } else {
                            flag4x = currentScreen instanceof InventoryScreen;
                        }

                        if (flag4x) {
                            mc.player.closeHandledScreen();
                        }
                    }

                    this.cancelSwap();
                }
            }
        }
    }

    private void beginExecution(long lastTime) {
        this.swapMethod = this.chooseSwapMethod();
        this.intValue13 = 0;
        this.modeLb = AutoTotem.Mode_lb.EXECUTING;
        this.lastTime7 = lastTime;
        this.longValue2 = lastTime + 1000L;
        boolean flagx;
        if (this.legitBypass.getValue() && (!this.bypassMode.is("Silent") || !this.stopSprint.getValue())) {
            flagx = false;
        } else {
            flagx = true;
        }

        if (!flagx) {
            this.flag25 = true;
        } else {
            this.flag24 = true;
            AttackAura.stoptick = 2;
            Sprint sprint = Sprint.get();
            if (sprint != null) {
                sprint.tick = Math.max(sprint.tick, 2);
            }

            mc.player.setSprinting(false);
            boolean flag1;
            if (mc.player.isSprinting()) {
                flag1 = false;
            } else {
                flag1 = true;
            }

            this.flag25 = flag1;
        }
    }

    private void performSwap(long now) {
        ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
        int i = this.toScreenSlot(currentScreenHandler, this.guardHotbarTotem);
        if (i == -1) {
            this.abortSwap();
        } else {
            label87: {
                int j = this.swapMethod.ordinal();
                if (j == 0) {
                    mc.interactionManager.clickSlot(currentScreenHandler.syncId, i, this.intValue12, SlotActionType.SWAP, mc.player);
                    this.closeScreenSilently(currentScreenHandler);
                    this.finishSwap(this.isOf, now);
                } else {
                    label85: {
                        int i5;
                        int selectedSlot;
                        SlotActionType swap;
                        ClientPlayerEntity player;
                        ClientPlayerInteractionManager interactionManager;
                        int syncId;
                        label71: {
                            boolean isOf;
                            label70: {
                                int j3;
                                int selectedSlot2;
                                SlotActionType pickup;
                                ClientPlayerEntity player2;
                                int syncId2;
                                ClientPlayerInteractionManager interactionManager2;
                                if (j != 1) {
                                    if (j - 1 != 1) {
                                        break label85;
                                    }

                                    if (this.intValue13 != 0) {
                                        if (this.selectedSlot6 < 0) {
                                            break label87;
                                        }

                                        int selectedSlot3 = this.selectedSlot6;
                                        if (selectedSlot3 >= 9 || mc.player.getInventory().getStack(this.selectedSlot6).isEmpty()) {
                                            break label87;
                                        }

                                        int selectedSlot4 = this.selectedSlot6;
                                        ClientPlayerInteractionManager interactionManager3 = mc.interactionManager;
                                        int syncId3 = currentScreenHandler.syncId;
                                        interactionManager3.clickSlot(syncId3, selectedSlot4 + 36, 40, SlotActionType.SWAP, mc.player);
                                        this.closeScreenSilently(currentScreenHandler);
                                        isOf = this.isOf;
                                        break label70;
                                    }

                                    this.selectedSlot6 = mc.player.getInventory().getSelectedSlot();
                                    ClientPlayerInteractionManager interactionManager3 = mc.interactionManager;
                                    int syncId3 = currentScreenHandler.syncId;
                                    int selectedSlot3 = this.selectedSlot6;
                                    SlotActionType swap2 = SlotActionType.SWAP;
                                    ClientPlayerEntity player3 = mc.player;
                                    j3 = i;
                                    selectedSlot2 = selectedSlot3;
                                    pickup = swap2;
                                    player2 = player3;
                                    syncId2 = syncId3;
                                    interactionManager2 = interactionManager3;
                                } else {
                                    int i4 = this.intValue13;
                                    if (i4 == 0) {
                                        if (!currentScreenHandler.getCursorStack().isEmpty()) {
                                            break label87;
                                        }

                                        ClientPlayerInteractionManager interactionManager3 = mc.interactionManager;
                                        int syncId3 = currentScreenHandler.syncId;
                                        SlotActionType pickup2 = SlotActionType.PICKUP;
                                        ClientPlayerEntity player3 = mc.player;
                                        i5 = i;
                                        selectedSlot = 0;
                                        swap = pickup2;
                                        player = player3;
                                        interactionManager = interactionManager3;
                                        syncId = syncId3;
                                        break label71;
                                    }

                                    if (i4 != 1) {
                                        if (!currentScreenHandler.getCursorStack().isEmpty()) {
                                            mc.interactionManager.clickSlot(currentScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                                        }

                                        this.closeScreenSilently(currentScreenHandler);
                                        isOf = this.isOf;
                                        break label70;
                                    }

                                    if (currentScreenHandler.getCursorStack().isEmpty()) {
                                        break label87;
                                    }

                                    ClientPlayerInteractionManager interactionManager3 = mc.interactionManager;
                                    int syncId3 = currentScreenHandler.syncId;
                                    SlotActionType pickup2 = SlotActionType.PICKUP;
                                    ClientPlayerEntity player3 = mc.player;
                                    j3 = 45;
                                    selectedSlot2 = 0;
                                    pickup = pickup2;
                                    player2 = player3;
                                    syncId2 = syncId3;
                                    interactionManager2 = interactionManager3;
                                }

                                i5 = j3;
                                selectedSlot = selectedSlot2;
                                swap = pickup;
                                player = player2;
                                interactionManager = interactionManager2;
                                syncId = syncId2;
                                break label71;
                            }

                            this.finishSwap(isOf, now);
                            break label85;
                        }

                        interactionManager.clickSlot(syncId, i5, selectedSlot, swap, player);
                    }
                }

                if (this.modeLb == AutoTotem.Mode_lb.EXECUTING) {
                    this.intValue13++;
                    this.lastTime7 = now + this.nextDelay();
                    this.longValue2 = now + 1000L;
                }

                return;
            }

            this.abortSwap();
        }
    }

    private void finishSwap(boolean isOf, long now) {
        this.flag24 = false;
        int j = this.intValue12;
        if (j == 40) {
            if (!isOf) {
                this.clearSavedItem();
            } else {
                ItemStack offHandStack = mc.player.getOffHandStack();
                if (offHandStack.isOf(Items.TOTEM_OF_UNDYING)) {
                    this.notifySwap(offHandStack.copy());
                }
            }

            int guardHotbarTotem = this.guardHotbarTotem();
            if (this.flag23 && guardHotbarTotem != -1 && mc.currentScreen instanceof InventoryScreen) {
                this.guardHotbarTotem = guardHotbarTotem;
                this.intValue12 = this.hotbarTotemSlot.getValue().intValue() + -1;
                this.isOf = false;
                this.modeLb = AutoTotem.Mode_lb.OPENING_INV;
                this.lastTime7 = Math.max(40L, this.randomDelay(this.legitDelayMin, this.legitDelayMax)) + now;
                return;
            }
        }

        if (this.flag23 && mc.currentScreen instanceof InventoryScreen) {
            this.modeLb = AutoTotem.Mode_lb.CLOSING_INV;
            this.lastTime7 = now + Math.max(30L, this.randomDelay(this.legitDelayMin, this.legitDelayMax));
        } else {
            this.cancelSwap();
        }
    }

    private void endSwap(boolean var1) {
        if (var1) {
            this.returnCursorStack();
        }

        if (this.flag23 && mc.player != null && mc.currentScreen instanceof InventoryScreen) {
            mc.player.closeHandledScreen();
        }

        this.flag24 = false;
        this.flag23 = false;
        this.flag25 = false;
        this.isOf = false;
        this.modeLb = AutoTotem.Mode_lb.IDLE;
        this.swapMethod = null;
        this.guardHotbarTotem = -1;
        this.selectedSlot6 = -1;
        this.intValue12 = 40;
        this.intValue13 = 0;
        this.doubleValue2 = Double.NaN;
        this.doubleValue3 = Double.NaN;
    }

    private void abortSwap() {
        this.endSwap(true);
    }

    private void cancelSwap() {
        this.endSwap(false);
    }

    private void returnCursorStack() {
        if (mc.player != null && mc.interactionManager != null && this.guardHotbarTotem >= 0) {
            ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
            if (currentScreenHandler != null && !currentScreenHandler.getCursorStack().isEmpty()) {
                int i = this.toScreenSlot(currentScreenHandler, this.guardHotbarTotem);
                if (i != -1) {
                    mc.interactionManager.clickSlot(currentScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                }
            }
        }
    }

    private void closeScreenSilently(ScreenHandler currentScreenHandler) {
        if (mc.currentScreen == null && currentScreenHandler == mc.player.playerScreenHandler) {
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(currentScreenHandler.syncId));
        }
    }

    private long randomDelay(NumberSetting legitDelayMin, NumberSetting legitDelayMax) {
        float legitDelayMin2 = Math.max(0.0F, legitDelayMin.getValue());
        float f1 = Math.max(legitDelayMin2, legitDelayMax.getValue());
        long legitDelayMin3;
        if (f1 > 0.0F || f1 != 0.0F && !(0.0F > f1)) {
            if (!(legitDelayMin2 > f1) && legitDelayMin2 == f1) {
                legitDelayMin3 = (long)legitDelayMin2;
            } else {
                legitDelayMin3 = (long)MathHelper2.randomGaussian((double)legitDelayMin2, (double)f1);
            }
        } else {
            legitDelayMin3 = 0L;
        }

        return legitDelayMin3;
    }

    private void moveCursorToSlot(InventoryScreen currentScreen, int guardHotbarTotem) {
        if (this.moveCursor.getValue() && currentScreen != null && mc.getWindow() != null) {
            ScreenHandler handler = currentScreen.getScreenHandler();
            if (guardHotbarTotem >= 0 && guardHotbarTotem < handler.slots.size()) {
                Slot slot = (Slot)handler.slots.get(guardHotbarTotem);
                double scale = (double)mc.getWindow().getScaleFactor();
                double originX = (double)(currentScreen.width - 176) * 0.5;
                double originY = (double)(currentScreen.height - 166) * 0.5;
                double targetX = (originX + (double)slot.x + 8.0) * scale;
                double targetY = (originY + (double)slot.y + 8.0) * scale;
                GLFW.glfwSetCursorPos(mc.getWindow().getHandle(), targetX, targetY);
            }
        }
    }

    private long nextDelay() {
        NumberSetting legitDelayMin;
        NumberSetting legitDelayMax;
        if (!this.legitBypass.getValue()) {
            NumberSetting clickDelayMin = this.clickDelayMin;
            NumberSetting clickDelayMax = this.clickDelayMax;
            legitDelayMin = clickDelayMin;
            legitDelayMax = clickDelayMax;
        } else {
            NumberSetting legitDelayMin2 = this.legitDelayMin;
            NumberSetting legitDelayMax2 = this.legitDelayMax;
            legitDelayMin = legitDelayMin2;
            legitDelayMax = legitDelayMax2;
        }

        return this.randomDelay(legitDelayMin, legitDelayMax);
    }

    private int toScreenSlot(ScreenHandler currentScreenHandler, int guardHotbarTotem) {
        if (guardHotbarTotem >= 0 && guardHotbarTotem < 36) {
            int guardHotbarTotem2;
            if (currentScreenHandler != mc.player.playerScreenHandler) {
                for (Object slot : currentScreenHandler.slots) {
                    if (((Slot)slot).inventory == mc.player.getInventory() && ((Slot)slot).getIndex() == guardHotbarTotem) {
                        return ((Slot)slot).id;
                    }
                }

                guardHotbarTotem2 = -1;
            } else {
                int guardHotbarTotem3;
                if (guardHotbarTotem >= 9) {
                    guardHotbarTotem3 = guardHotbarTotem;
                } else {
                    guardHotbarTotem3 = guardHotbarTotem + 36;
                }

                guardHotbarTotem2 = guardHotbarTotem3;
            }

            return guardHotbarTotem2;
        } else {
            return -1;
        }
    }

    private int findTotem(boolean isOf) {
        boolean flagx = this.totemPreference.is("Enchanted");
        if (!this.totemPreference.is("Any")) {
            int preferredSlot = this.findPreferredSlot(stack -> stack.hasGlint() == flagx);
            if (preferredSlot != -1) {
                return preferredSlot;
            }
        }

        return isOf ? -1 : this.findPreferredSlot(stack -> true);
    }

    private int findPreferredSlot(Predicate<ItemStack> predicate) {
        int k;
        if (!this.takeFromHotbar.getValue()) {
            k = 9;
        } else {
            k = 0;
        }

        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        ArrayList list;
        if (!this.randomTotemSlot.getValue()) {
            list = null;
        } else {
            list = new ArrayList();
        }

        int k1 = 9;

        int j2;
        while (true) {
            if (k1 >= 36) {
                int k2;
                if (k != 0) {
                    k2 = -1;
                } else {
                    int l2 = 0;
                    int i3 = -1;

                    while (l2 < 9) {
                        int l3;
                        label53: {
                            ItemStack stack = mc.player.getInventory().getStack(l2);
                            if (stack.isOf(Items.TOTEM_OF_UNDYING) && predicate.test(stack)) {
                                if (l2 == selectedSlot) {
                                    l3 = l2;
                                    break label53;
                                }

                                if (!this.randomTotemSlot.getValue()) {
                                    return l2;
                                }

                                list.add(l2);
                            }

                            l3 = i3;
                        }

                        l2++;
                        i3 = l3;
                    }

                    k2 = i3;
                }

                if (list != null && !list.isEmpty()) {
                    j2 = (Integer)list.get(SECURE_RANDOM.nextInt(list.size()));
                } else {
                    j2 = k2;
                }
                break;
            }

            ItemStack stack = mc.player.getInventory().getStack(k1);
            if (stack.isOf(Items.TOTEM_OF_UNDYING) && predicate.test(stack)) {
                if (!this.randomTotemSlot.getValue()) {
                    j2 = k1;
                    break;
                }

                list.add(k1);
            }

            k1++;
        }

        return j2;
    }

    private void saveOffhandItem(int totem) {
        if (totem != this.totem2) {
            this.totem2 = totem;
            ItemStack offHandStack = mc.player.getOffHandStack();
            if (offHandStack.isOf(Items.TOTEM_OF_UNDYING)) {
                this.notifySwap(offHandStack.copy());
            }
        }
    }

    private void onTotemNeeded(boolean isHealthLow) {
        ItemStack offHandStack = mc.player.getOffHandStack();
        boolean isOf = offHandStack.isOf(Items.TOTEM_OF_UNDYING);
        if ((!isOf || !this.isPreferredTotem(offHandStack))
            && (!isOf || !mc.player.isUsingItem() || !this.noSwapWhileEating.getValue())
            && !mc.player.getItemCooldownManager().isCoolingDown(Items.TOTEM_OF_UNDYING.getDefaultStack())) {
            int totem = this.findTotem(isOf);
            if (totem != -1) {
                if (!this.usesBypass()) {
                    if (this.quickSwap(totem, true)) {
                        this.saveOffhandItem(totem);
                    }
                } else {
                    this.beginSwapFrom(totem);
                }
            }
        }
    }

    private boolean isPreferredTotem(ItemStack offHandStack) {
        if (!this.totemPreference.is("Any")) {
            boolean flagx = this.totemPreference.is("Enchanted");
            if (offHandStack.hasGlint() != flagx) {
                boolean flag1;
                if (this.findPreferredSlot(stack -> stack.hasGlint() == flagx) != -1) {
                    flag1 = false;
                } else {
                    flag1 = true;
                }

                return flag1;
            }
        }

        return true;
    }

    static {
        PreLaunch.confirmNativeTrust(AutoTotem.class);
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_lb {
        IDLE,
        WAITING,
        OPENING_INV,
        EXECUTING,
        CLOSING_INV;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_nb {
        SWAP,
        PICKUP,
        NUMBER_KEY;
    }
}
