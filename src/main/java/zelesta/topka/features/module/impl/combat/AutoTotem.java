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
    private static final int INT_VALUE = 40;
    private static final int INT_VALUE_2 = 45;
    private static final float FLOAT_VALUE = 4.0F;
    private static final long LONG_VALUE = 1000L;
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
    private ItemStack itemStack = ItemStack.EMPTY;
    private int intValue = -1;
    private int intValue2;
    private boolean flag;
    private int intValue3 = -1;
    private int intValue4 = -1;
    private volatile boolean flag2;
    private AutoTotem.Mode_lb modeLb = AutoTotem.Mode_lb.IDLE;
    private AutoTotem.Mode_nb modeNb;
    private int intValue5 = -1;
    private int intValue6 = -1;
    private int intValue7 = 40;
    private int intValue8;
    private long longValue;
    private long longValue2;
    private boolean flag3;
    private boolean flag4;
    private boolean flag5;
    private boolean flag6;
    private double doubleValue = Double.NaN;
    private double doubleValue2 = Double.NaN;

    public static AutoTotem get() {
        return Modules.get(AutoTotem.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (this.flag4 && mc.player != null) {
            PlayerInput playerinput = var1.getInput();
            var1.setForward(0.0F);
            var1.setStrafe(0.0F);
            var1.setInput(new PlayerInput(false, false, false, false, false, playerinput.sneak(), false));
        }
    }

    private boolean priv_mda() {
        boolean flagx;
        if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.isAlive() && !mc.player.isSpectator()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void priv_adb() {
        if (this.modeLb == AutoTotem.Mode_lb.IDLE) {
            boolean flagx = this.priv_sdc();
            boolean flag1 = this.priv_xdc();
            boolean flag2x;
            if (!flagx && !flag1 && (!this.item.is("Totem") || !this.alwaysTotem.getValue())) {
                flag2x = false;
            } else {
                flag2x = true;
            }

            if (!this.priv_cdb(flagx)) {
                if (!flag2x) {
                    if (this.flag && !this.itemStack.isEmpty()) {
                        int i = Math.round(this.swapBackDelay.getValue() * 20.0F);
                        this.intValue2++;
                        if (this.intValue2 >= i) {
                            this.priv_qdb();
                        }
                    } else if (!this.item.is("Totem")) {
                        this.priv_sdb();
                    }
                } else {
                    this.intValue2 = 0;
                    if (!(this.cooldownAfterPop.getValue() > 0.0F)
                        || this.stopwatchTimer.isReached(this.cooldownAfterPop.getValue().longValue())
                        || mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                        this.priv_jdb(flagx);
                        this.priv_bdb();
                    }
                }
            }
        } else {
            this.priv_fdb();
        }
    }

    private int priv_tdb() {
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

    private boolean priv_cdb(boolean var1) {
        boolean flag1;
        if (this.noSwapWhileEating.getValue() && mc.player.isUsingItem() && !var1) {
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

    private void priv_wda(PacketEvent var1) {
        if (this.priv_lda()) {
            Packet packet = var1.getPacket();
            if (packet instanceof UpdateSelectedSlotC2SPacket) {
                int i = ((UpdateSelectedSlotC2SPacket)packet).getSelectedSlot();
                if (i != this.intValue4) {
                    this.intValue4 = i;
                } else {
                    var1.cancel();
                }
            }
        }
    }

    private void priv_nda() {
        while (true) {
            Object object = this.queue.poll();
            if (object == null) {
                return;
            }

            if (object instanceof EntityStatusS2CPacket) {
                if (((EntityStatusS2CPacket)object).getStatus() == 35 && ((EntityStatusS2CPacket)object).getEntity(mc.world) == mc.player) {
                    this.stopwatchTimer.reset();
                    this.intValue3 = -1;
                    this.intValue2 = 0;
                    if (this.instantReTotem.getValue()) {
                        this.priv_yda();
                    }

                    if (this.modeLb != AutoTotem.Mode_lb.WAITING) {
                        int j = this.intValue7;
                        if (j == 40) {
                            continue;
                        }
                    }

                    this.priv_aadb(false);
                }
            } else if (object instanceof EntitySpawnS2CPacket) {
                if (((EntitySpawnS2CPacket)object).getEntityType() == EntityType.END_CRYSTAL) {
                    this.list.add(new Vec3d(((EntitySpawnS2CPacket)object).getX(), ((EntitySpawnS2CPacket)object).getY(), ((EntitySpawnS2CPacket)object).getZ()));
                }
            } else if (object instanceof BlockUpdateS2CPacket) {
                if (((BlockUpdateS2CPacket)object).getState().isOf(Blocks.RESPAWN_ANCHOR)) {
                    this.intValue2 = 0;
                }
            } else if (object instanceof ExplosionS2CPacket) {
                this.intValue2 = 0;
            }
        }
    }

    private void priv_yda() {
        if (!mc.player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING) && mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            mc.player.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
        }
    }

    private void priv_aada() {
        this.deque.addLast(mc.player.getEntityPos());

        while (this.deque.size() > 3) {
            this.deque.removeFirst();
        }
    }

    private Vec3d priv_bbda() {
        Object object1;
        if (this.deque.size() >= 3) {
            Object object = this.deque.peekFirst();
            if (object == null) {
                object1 = object;
            } else {
                object1 = object;
            }
        } else {
            object1 = null;
        }

        return (Vec3d)object1;
    }

    private boolean priv_lda() {
        boolean flagx;
        if ((this.legitBypass.getValue() || this.totemGuardBypass.getValue()) && this.duplicateSlotGuard.getValue()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void priv_bdb() {
        if (this.modeLb == AutoTotem.Mode_lb.IDLE) {
            int i = this.priv_tdb();
            if (i != -1) {
                this.priv_odb(i, this.hotbarTotemSlot.getValue().intValue() - 1);
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (nativeModuleGate && this.flag2) {
            this.flag2 = false;
            if (this.priv_mda()) {
                this.priv_nda();
                this.priv_adb();
                this.list.clear();
            } else {
                this.priv_add(true);
            }
        }
    }

    public boolean isSwapping() {
        boolean flagx;
        if (this.isEnabled()
            && (
                this.flag4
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

    private AutoTotem.Mode_nb priv_wdb() {
        int j = this.intValue7;
        AutoTotem.Mode_nb autototem$mode_nb;
        if (j == 40) {
            ScreenHandler screenhandler = mc.player.currentScreenHandler;
            boolean flagx;
            if (screenhandler != mc.player.playerScreenHandler) {
                flagx = false;
            } else {
                flagx = true;
            }

            ArrayList arraylist = new ArrayList();
            if (this.swapPatterns.getValue("Swap")) {
                arraylist.add(AutoTotem.Mode_nb.SWAP);
            }

            if (this.swapPatterns.getValue("Pickup") && flagx && screenhandler.getCursorStack().isEmpty()) {
                arraylist.add(AutoTotem.Mode_nb.PICKUP);
            }

            if (this.swapPatterns.getValue("Number key") && flagx) {
                int l = this.intValue5;
                if (l >= 9 && mc.player.getMainHandStack().isEmpty()) {
                    arraylist.add(AutoTotem.Mode_nb.NUMBER_KEY);
                }
            }

            if (!arraylist.isEmpty()) {
                Object object = arraylist.get(SECURE_RANDOM.nextInt(arraylist.size()));
                return (AutoTotem.Mode_nb)object;
            }

            autototem$mode_nb = AutoTotem.Mode_nb.SWAP;
        } else {
            autototem$mode_nb = AutoTotem.Mode_nb.SWAP;
        }

        return autototem$mode_nb;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (nativeModuleGate) {
            if (!var1.isSend()) {
                Packet packet = var1.getPacket();
                if (packet instanceof UpdateSelectedSlotS2CPacket) {
                    this.intValue4 = -1;
                } else if (packet instanceof EntityStatusS2CPacket
                    || packet instanceof EntitySpawnS2CPacket
                    || packet instanceof BlockUpdateS2CPacket
                    || packet instanceof ExplosionS2CPacket
                    || packet instanceof HealthUpdateS2CPacket
                    || packet instanceof ScreenHandlerSlotUpdateS2CPacket
                    || packet instanceof InventoryS2CPacket) {
                    this.queue.add(packet);
                    if (packet instanceof EntityStatusS2CPacket && ((EntityStatusS2CPacket)packet).getStatus() == 35) {
                        this.flag2 = true;
                    } else if (packet instanceof EntitySpawnS2CPacket && ((EntitySpawnS2CPacket)packet).getEntityType() == EntityType.END_CRYSTAL
                        || packet instanceof BlockUpdateS2CPacket && ((BlockUpdateS2CPacket)packet).getState().isOf(Blocks.RESPAWN_ANCHOR)
                        || packet instanceof HealthUpdateS2CPacket
                        || packet instanceof ExplosionS2CPacket
                        || packet instanceof ScreenHandlerSlotUpdateS2CPacket
                        || packet instanceof InventoryS2CPacket) {
                        this.flag2 = true;
                    }
                }
            } else {
                this.priv_wda(var1);
            }
        }
    }

    private boolean priv_ldc() {
        if (this.obsidianNearby.getValue()) {
            int i = this.distanceToObsidian.getValue().intValue();
            BlockPos blockpos = mc.player.getBlockPos();
            Mutable mutable = new Mutable();

            for (int j = 0 - i; j <= i; j++) {
                for (int k = 0 - i; k <= i; k++) {
                    for (int l = 0 - i; l <= i; l++) {
                        mutable.set(blockpos.getX() + j, blockpos.getY() + k, blockpos.getZ() + l);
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
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_add(true);
        this.intValue4 = -1;
    }

    public boolean holdsSprint() {
        boolean flagx;
        if (this.isEnabled() && this.flag4) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (nativeModuleGate) {
            if (this.priv_mda()) {
                this.priv_nda();
                this.priv_aada();
                this.priv_adb();
                this.list.clear();
                this.flag2 = false;
            } else {
                this.priv_add(true);
            }
        }
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (this.bindSwap.getValue() && this.priv_mda() && var1.getKey() == this.swapBind.get() && mc.currentScreen == null) {
            Item itemx = mc.player.getOffHandStack().getItem();
            Item item1;
            if (itemx != Items.TOTEM_OF_UNDYING) {
                item1 = Items.TOTEM_OF_UNDYING;
            } else {
                Item item3;
                if (!this.item.is("Crystal")) {
                    Item item2;
                    if (!this.item.is("Gapple") && this.priv_idb(Items.SHIELD)) {
                        item2 = Items.SHIELD;
                    } else {
                        item2 = this.priv_edb();
                    }

                    item3 = item2;
                } else {
                    item3 = Items.END_CRYSTAL;
                }

                item1 = item3;
            }

            if (itemx != item1) {
                for (int i = 0; i < 36; i++) {
                    if (mc.player.getInventory().getStack(i).isOf(item1)) {
                        if (!this.priv_udb()) {
                            this.priv_kdb(i, false);
                        } else {
                            this.priv_vdb(i);
                        }
                        break;
                    }
                }
            }
        }
    }

    private boolean priv_fdc() {
        if (this.anchor.getValue()) {
            BlockPos blockpos = mc.player.getBlockPos();
            if (ExplosionUtil.anchorsExplode(blockpos)) {
                Mutable mutable = new Mutable();

                for (int i = -5; i <= 5; i++) {
                    for (int j = -5; j <= 5; j++) {
                        for (int k = -5; k <= 5; k++) {
                            mutable.set(blockpos.getX() + i, blockpos.getY() + j, blockpos.getZ() + k);
                            BlockState blockstate = mc.world.getBlockState(mutable);
                            if (blockstate.isOf(Blocks.RESPAWN_ANCHOR) && (Integer)blockstate.get(RespawnAnchorBlock.CHARGES) > 0) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    private boolean priv_gdc() {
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

    private boolean priv_pdc() {
        if (this.dynamite.getValue()) {
            float f = this.distanceToTNT.getValue();
            float f1 = this.distanceToTNT.getValue();
            Box box = mc.player.getBoundingBox().expand((double)this.distanceToTNT.getValue().floatValue());
            ClientWorld clientworld = mc.world;
            ClientPlayerEntity clientplayerentity = mc.player;

            for (Object object : clientworld.getOtherEntities(clientplayerentity, box)) {
                if (object instanceof TntEntity || object instanceof TntMinecartEntity) {
                    double d0 = mc.player.squaredDistanceTo((Entity)object);
                    if (!(d0 > (double)(f * f1)) && (d0 == (double)(f * f1) || (double)(f * f1) > d0)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean priv_ndc() {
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

    private boolean priv_wdc() {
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

    private boolean priv_mdc() {
        if (this.fallingMace.getValue() && mc.player != null && mc.world != null) {
            double range = (double)this.maceRange.getValue().floatValue();
            double height = (double)this.maceHeight.getValue().floatValue();
            Box box = mc.player.getBoundingBox().expand(range, height + 6.0, range);

            for (PlayerEntity player : mc.world.getEntitiesByClass(PlayerEntity.class, box, Entity::isAlive)) {
                if (player != mc.player && player.getMainHandStack().isOf(Items.MACE)) {
                    double dx = player.getX() - mc.player.getX();
                    double dz = player.getZ() - mc.player.getZ();
                    double dy = player.getY() - mc.player.getY();
                    if (!player.isOnGround() && player.fallDistance > 1.5 && dx * dx + dz * dz <= range * range && dy >= -1.0 && dy <= height + 6.0) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean priv_ydc(float var1) {
        if (this.fall.getValue()
            && !mc.player.isTouchingWater()
            && !mc.player.isClimbing()
            && !mc.player.isGliding()
            && !mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            double d0 = mc.player.fallDistance;
            if (d0 > 3.0 || d0 != 3.0 && !(3.0 > d0)) {
                double d1 = Math.ceil(d0 - 3.0);
                StatusEffectInstance statuseffectinstance = mc.player.getStatusEffect(StatusEffects.RESISTANCE);
                float f;
                if (statuseffectinstance == null) {
                    f = (float)d1;
                } else {
                    int i = statuseffectinstance.getAmplifier();
                    f = Math.max(0.0F, (float)(25 - (i + 1 + (i + 1) * 4)) * (float)d1 / 25.0F);
                }

                boolean flagx;
                if (!(f > var1) && f != var1) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                return flagx;
            }
        }

        return false;
    }

    private void priv_bbdc() {
        this.itemStack = ItemStack.EMPTY;
        this.intValue = -1;
        this.intValue2 = 0;
        this.flag = false;
        this.intValue3 = -1;
    }

    private boolean priv_aadc() {
        boolean flag1;
        if (this.fall.getValue()
            && !mc.player.isOnGround()
            && !mc.player.isTouchingWater()
            && !mc.player.isClimbing()
            && !mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
            boolean flagx;
            label25: {
                if (priv_zdc(mc.player.isOnGround(), mc.player.getVelocity().y) > 0.5F) {
                    double d0 = mc.player.getVelocity().y;
                    if (!(d0 > -0.85) && d0 != -0.85 && -0.85 > d0 && mc.player.fallDistance > 5.0) {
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

    private void priv_add(boolean var1) {
        this.queue.clear();
        this.list.clear();
        this.deque.clear();
        this.flag2 = false;
        this.priv_aadb(var1);
        this.priv_bbdc();
    }

    private boolean priv_sdc() {
        float f = this.priv_edc();
        boolean flagx;
        if (!(priv_rdc(mc.player.getHealth(), f - mc.player.getHealth(), this.health.getValue()) > 0.5F)
            && (
                !this.healthWithElytra.getValue()
                    || !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                    || !(priv_rdc(mc.player.getHealth(), f - mc.player.getHealth(), this.healthWhileUsingElytra.getValue()) > 0.5F)
            )
            && !this.priv_idc(f)
            && !this.priv_udc(f)
            && !this.priv_vdc(f)
            && !this.priv_mdc()) {
            flagx = this.priv_ydc(f);
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean priv_xdc() {
        boolean flagx;
        if (this.doNotSwapIfOrb.getValue() && mc.player.getOffHandStack().getItem() instanceof PlayerHeadItem) {
            flagx = true;
        } else {
            flagx = false;
        }

        boolean flag1;
        if (flagx || !this.priv_gdc() && !this.priv_fdc() && !this.priv_pdc() && !this.priv_wdc() && !this.priv_ldc()) {
            boolean flag2x;
            if (!this.priv_ndc() && !this.priv_aadc()) {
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

    private static float priv_zdc(boolean var0, double var1) {
        return !var0 && var1 < 0.0 ? 1.0F : 0.0F;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_add(true);
    }

    private void priv_qdc(ItemStack var1) {
        if (this.swapNotifications.getValue() && !var1.isEmpty()) {
            Notifications.send("Totem inserted", Notifications.Mode_nr.MODULE, var1, 1500L);
        }
    }

    private static float priv_rdc(float var0, float var1, float var2) {
        return var0 + var1 <= var2 ? 1.0F : 0.0F;
    }

    private boolean priv_idc(float var1) {
        if (this.lethalCrystal.getValue()) {
            Box box = mc.player.getBoundingBox().expand(12.0);
            Vec3d vec3d;
            if (!this.predictPosition.getValue()) {
                vec3d = null;
            } else {
                vec3d = this.priv_bbda();
            }

            Iterator iterator = mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive).iterator();

            while (iterator.hasNext()) {
                if (this.priv_odc(((EndCrystalEntity)iterator.next()).getEntityPos(), 6.0F, null, var1, vec3d)) {
                    return true;
                }
            }

            for (Object object : this.list) {
                double d0 = mc.player.squaredDistanceTo((Vec3d)object);
                if (!(d0 > 144.0) && (d0 == 144.0 || 144.0 > d0) && this.priv_odc((Vec3d)object, 6.0F, null, var1, vec3d)) {
                    return true;
                }
            }
        }

        return false;
    }

    private float priv_edc() {
        StatusEffectInstance statuseffectinstance = mc.player.getStatusEffect(StatusEffects.ABSORPTION);
        if (statuseffectinstance != null) {
            int j = statuseffectinstance.getDuration();
            if (j > 40) {
                float f1 = mc.player.getAbsorptionAmount();
                return f1 + mc.player.getHealth();
            }
        }

        float f = 0.0F;
        return f + mc.player.getHealth();
    }

    private boolean priv_udc(float var1) {
        if (this.anchor.getValue()) {
            BlockPos blockpos = mc.player.getBlockPos();
            if (ExplosionUtil.anchorsExplode(blockpos)) {
                Vec3d vec3d;
                if (!this.predictPosition.getValue()) {
                    vec3d = null;
                } else {
                    vec3d = this.priv_bbda();
                }

                Mutable mutable = new Mutable();

                for (int k = -6; k <= 6; k++) {
                    for (int l1 = -6; l1 <= 6; l1++) {
                        for (int i3 = -6; i3 <= 6; i3++) {
                            mutable.set(blockpos.getX() + k, blockpos.getY() + l1, blockpos.getZ() + i3);
                            BlockState blockstate = mc.world.getBlockState(mutable);
                            if (blockstate.isOf(Blocks.RESPAWN_ANCHOR)
                                && (Integer)blockstate.get(RespawnAnchorBlock.CHARGES) > 0
                                && this.priv_odc(Vec3d.ofCenter(mutable), 5.0F, mutable.toImmutable(), var1, vec3d)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    private boolean priv_vdc(float var1) {
        if (this.dynamite.getValue()) {
            Box box = mc.player.getBoundingBox().expand(10.0);
            Vec3d vec3d;
            if (!this.predictPosition.getValue()) {
                vec3d = null;
            } else {
                vec3d = this.priv_bbda();
            }

            for (Object object : mc.world.getOtherEntities(mc.player, box)) {
                if ((object instanceof TntEntity || object instanceof TntMinecartEntity)
                    && this.priv_odc(((Entity)object).getEntityPos(), 4.0F, null, var1, vec3d)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean priv_odc(Vec3d var1, float var2, BlockPos var3, float var4, Vec3d var5) {
        float f = ExplosionUtil.damage(var1, var2, mc.player, var3);
        if (!(f > var4) && f != var4) {
            Vec3d vec3d = mc.player.getEntityPos();
            double d0 = vec3d.squaredDistanceTo(var1);
            if (var5 != null) {
                double d1 = var5.squaredDistanceTo(var1);
                if (!(d1 > d0)
                    && d1 != d0
                    && d0 > d1
                    && !(d1 > ((double)var2 + (double)var2) * ((double)var2 + (double)var2))
                    && (
                        d1 == ((double)var2 + (double)var2) * ((double)var2 + (double)var2)
                            || ((double)var2 + (double)var2) * ((double)var2 + (double)var2) > d1
                    )) {
                    if (!(f > 0.0F)) {
                        if (ExplosionUtil.reaches(var5.add(0.0, (double)mc.player.getStandingEyeHeight(), 0.0), var1, var3, mc.player)) {
                            double d2 = Math.sqrt(d1);
                            if ((float)(
                                        (
                                                    (1.0 - d2 / ((double)var2 + (double)var2)) * (1.0 - d2 / ((double)var2 + (double)var2))
                                                        + (1.0 - d2 / ((double)var2 + (double)var2))
                                                )
                                                * 0.5
                                                * 7.0
                                                * ((double)var2 + (double)var2)
                                            + 1.0
                                    )
                                    * 0.5F
                                > var4) {
                                return true;
                            }

                            if ((float)(
                                        (
                                                    (1.0 - d2 / ((double)var2 + (double)var2)) * (1.0 - d2 / ((double)var2 + (double)var2))
                                                        + (1.0 - d2 / ((double)var2 + (double)var2))
                                                )
                                                * 0.5
                                                * 7.0
                                                * ((double)var2 + (double)var2)
                                            + 1.0
                                    )
                                    * 0.5F
                                == var4) {
                                return true;
                            }
                        }
                    } else {
                        double d3 = Math.sqrt(d0);
                        double d4 = Math.sqrt(d1);
                        if (!(d3 / ((double)var2 + (double)var2) > 1.0)
                            && d3 / ((double)var2 + (double)var2) != 1.0
                            && 1.0 > d3 / ((double)var2 + (double)var2)
                            && !(d4 / ((double)var2 + (double)var2) > 1.0)
                            && d4 / ((double)var2 + (double)var2) != 1.0
                            && 1.0 > d4 / ((double)var2 + (double)var2)) {
                            double d5 = Math.max(
                                0.01,
                                (1.0 - d3 / ((double)var2 + (double)var2)) * (1.0 - d3 / ((double)var2 + (double)var2))
                                    + (1.0 - d3 / ((double)var2 + (double)var2))
                            );
                            if ((float)(
                                            (
                                                    (1.0 - d4 / ((double)var2 + (double)var2)) * (1.0 - d4 / ((double)var2 + (double)var2))
                                                        + (1.0 - d4 / ((double)var2 + (double)var2))
                                                )
                                                / d5
                                        )
                                        * f
                                    > var4
                                || (float)(
                                            (
                                                    (1.0 - d4 / ((double)var2 + (double)var2)) * (1.0 - d4 / ((double)var2 + (double)var2))
                                                        + (1.0 - d4 / ((double)var2 + (double)var2))
                                                )
                                                / d5
                                        )
                                        * f
                                    == var4) {
                                return true;
                            }
                        }
                    }
                }
            }

            double d6 = vec3d.add(mc.player.getVelocity()).squaredDistanceTo(var1);
            if (!(f > 0.0F)
                || d6 > d0
                || d6 == d0
                || !(d0 > d6)
                || d6 > ((double)var2 + (double)var2) * ((double)var2 + (double)var2)
                || d6 != ((double)var2 + (double)var2) * ((double)var2 + (double)var2) && !(((double)var2 + (double)var2) * ((double)var2 + (double)var2) > d6)
                )
             {
                return false;
            }

            double d7 = Math.sqrt(d0);
            double d8 = Math.sqrt(d6);
            if (d7 / ((double)var2 + (double)var2) > 1.0
                || d7 / ((double)var2 + (double)var2) == 1.0
                || !(1.0 > d7 / ((double)var2 + (double)var2))
                || d8 / ((double)var2 + (double)var2) > 1.0
                || d8 / ((double)var2 + (double)var2) == 1.0
                || !(1.0 > d8 / ((double)var2 + (double)var2))) {
                return false;
            }

            double d9 = Math.max(
                0.01, (1.0 - d7 / ((double)var2 + (double)var2)) * (1.0 - d7 / ((double)var2 + (double)var2)) + (1.0 - d7 / ((double)var2 + (double)var2))
            );
            if (!(
                (float)(
                            (
                                    (1.0 - d8 / ((double)var2 + (double)var2)) * (1.0 - d8 / ((double)var2 + (double)var2))
                                        + (1.0 - d8 / ((double)var2 + (double)var2))
                                )
                                / d9
                        )
                        * f
                    > var4
            )) {
                if ((float)(
                            (
                                    (1.0 - d8 / ((double)var2 + (double)var2)) * (1.0 - d8 / ((double)var2 + (double)var2))
                                        + (1.0 - d8 / ((double)var2 + (double)var2))
                                )
                                / d9
                        )
                        * f
                    == var4) {
                    return true;
                }

                return false;
            }
        }

        return true;
    }

    private boolean priv_kdb(int var1, boolean var2) {
        ScreenHandler screenhandler = mc.player.currentScreenHandler;
        if (screenhandler != null) {
            ItemStack itemstack = mc.player.getOffHandStack();
            if (var2 && !this.flag && !itemstack.isEmpty() && !itemstack.isOf(Items.TOTEM_OF_UNDYING)) {
                this.itemStack = itemstack.copy();
                this.intValue = var1;
                this.flag = true;
            }

            if (this.swapMode.is("Hotbar F-Swap") && var1 < 9 && mc.currentScreen == null) {
                this.priv_ddb(var1);
                return true;
            }

            int k = this.priv_jdc(screenhandler, var1);
            if (k != -1) {
                ClientPlayerInteractionManager clientplayerinteractionmanager = mc.interactionManager;
                int i1 = screenhandler.syncId;
                clientplayerinteractionmanager.clickSlot(i1, k, 40, SlotActionType.SWAP, mc.player);
                if (mc.currentScreen == null && screenhandler == mc.player.playerScreenHandler) {
                    mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(screenhandler.syncId));
                }

                return true;
            }
        }

        return false;
    }

    private void priv_ddb(int var1) {
        int i = mc.player.getInventory().getSelectedSlot();
        if (var1 != i) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var1));
            mc.player.getInventory().setSelectedSlot(var1);
        }

        ItemStack itemstack1 = mc.player.getMainHandStack();
        ItemStack itemstack = mc.player.getOffHandStack();
        ClientPlayerEntity clientplayerentity = mc.player;
        Hand hand = Hand.MAIN_HAND;
        clientplayerentity.setStackInHand(hand, itemstack);
        mc.player.setStackInHand(Hand.OFF_HAND, itemstack1);
        mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
        if (var1 != i) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
            mc.player.getInventory().setSelectedSlot(i);
        }
    }

    private boolean priv_zdb(ItemStack var1, ItemStack var2) {
        boolean flag1;
        if (!var1.isEmpty() && !var2.isEmpty()) {
            boolean flagx;
            if (var1.getItem() == var2.getItem() && var1.hasGlint() == var2.hasGlint()) {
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

    private void priv_qdb() {
        if (this.flag && !this.itemStack.isEmpty()) {
            ItemStack itemstack = mc.player.getOffHandStack();
            if (!this.priv_zdb(itemstack, this.itemStack) && (itemstack.isEmpty() || itemstack.isOf(Items.TOTEM_OF_UNDYING))) {
                int i = this.priv_rdb();
                if (i != -1) {
                    if (!this.priv_udb()) {
                        if (this.priv_kdb(i, false)) {
                            this.priv_bbdc();
                            return;
                        }
                    } else {
                        this.priv_vdb(i);
                    }

                    return;
                }
            }
        }

        this.priv_bbdc();
    }

    private int priv_rdb() {
        if (this.intValue >= 0) {
            int j = this.intValue;
            if (j < 36 && this.priv_zdb(mc.player.getInventory().getStack(this.intValue), this.itemStack)) {
                return this.intValue;
            }
        }

        for (int l = 0; l < 36; l++) {
            if (ItemStack.areItemsAndComponentsEqual(mc.player.getInventory().getStack(l), this.itemStack)) {
                return l;
            }
        }

        for (int k1 = 0; k1 < 36; k1++) {
            if (this.priv_zdb(mc.player.getInventory().getStack(k1), this.itemStack)) {
                return k1;
            }
        }

        return -1;
    }

    private void priv_sdb() {
        Item itemx = this.priv_xdb();
        if (itemx != null
            && !mc.player.getOffHandStack().isOf(itemx)
            && (itemx != Items.SHIELD || !mc.player.getItemCooldownManager().isCoolingDown(Items.SHIELD.getDefaultStack()))) {
            for (int i = 0; i < 36; i++) {
                if (mc.player.getInventory().getStack(i).isOf(itemx)) {
                    if (!this.priv_udb()) {
                        this.priv_kdb(i, false);
                    } else {
                        this.priv_vdb(i);
                    }
                    break;
                }
            }
        }
    }

    private Item priv_xdb() {
        if (this.gappleOnUse.getValue() && mc.options.useKey.isPressed()) {
            ItemStack itemstack = mc.player.getMainHandStack();
            if (itemstack.isIn(ItemTags.SWORDS)
                || itemstack.getItem() instanceof AxeItem
                || itemstack.getItem() instanceof TridentItem) {
                return this.priv_edb();
            }
        }

        Item item1;
        if (!this.item.is("Gapple")) {
            if (this.item.is("Crystal")) {
                return Items.END_CRYSTAL;
            }

            if (!this.item.is("Shield")) {
                return Items.TOTEM_OF_UNDYING;
            }

            float f = this.priv_edc();
            float f1 = this.shieldHP.getValue();
            if (!(f > f1) && (f == f1 || f1 > f)) {
                return this.priv_edb();
            }

            boolean flagx;
            if (this.priv_idb(Items.SHIELD) && !mc.player.getItemCooldownManager().isCoolingDown(Items.SHIELD.getDefaultStack())) {
                flagx = true;
            } else {
                flagx = false;
            }

            Item itemx;
            if (!flagx) {
                itemx = this.priv_edb();
            } else {
                itemx = Items.SHIELD;
            }

            item1 = itemx;
        } else {
            item1 = this.priv_edb();
        }

        return item1;
    }

    private boolean priv_idb(Item var1) {
        int i = 0;

        boolean flagx;
        while (true) {
            if (i < 36) {
                if (!mc.player.getInventory().getStack(i).isOf(var1)) {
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

    private boolean priv_udb() {
        boolean flagx;
        if (!this.legitBypass.getValue() && !this.totemGuardBypass.getValue()) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private Item priv_edb() {
        Item itemx;
        if (this.crapple.getValue()
            && this.priv_idb(Items.GOLDEN_APPLE)
            && (mc.player.hasStatusEffect(StatusEffects.ABSORPTION) || !this.priv_idb(Items.ENCHANTED_GOLDEN_APPLE))) {
            itemx = Items.GOLDEN_APPLE;
        } else {
            itemx = Items.ENCHANTED_GOLDEN_APPLE;
        }

        return itemx;
    }

    private void priv_odb(int var1, int var2) {
        if (this.modeLb == AutoTotem.Mode_lb.IDLE) {
            this.flag6 = false;
            this.priv_gdb(var1, var2);
        }
    }

    private void priv_gdb(int var1, int var2) {
        label27: {
            this.intValue5 = var1;
            this.intValue7 = var2;
            this.intValue8 = 0;
            this.flag3 = false;
            this.flag5 = false;
            if (!this.legitBypass.getValue()) {
                this.modeLb = AutoTotem.Mode_lb.WAITING;
                this.longValue = System.currentTimeMillis() + this.priv_cdc(this.reactionMin, this.reactionMax);
            } else {
                long i = this.priv_cdc(this.legitDelayMin, this.legitDelayMax);
                long j;
                if (!this.bypassMode.is("Strict inv")) {
                    if (!this.bypassMode.is("Open inv")) {
                        this.modeLb = AutoTotem.Mode_lb.WAITING;
                        j = i + System.currentTimeMillis();
                    } else {
                        if (mc.currentScreen != null && !(mc.currentScreen instanceof InventoryScreen)) {
                            break label27;
                        }

                        this.modeLb = AutoTotem.Mode_lb.WAITING;
                        j = i + System.currentTimeMillis();
                    }
                } else {
                    if (!(mc.currentScreen instanceof InventoryScreen)) {
                        break label27;
                    }

                    this.modeLb = AutoTotem.Mode_lb.WAITING;
                    j = i + System.currentTimeMillis();
                }

                this.longValue = j;
            }

            return;
        }

        this.priv_aadb(false);
    }

    private void priv_vdb(int var1) {
        if (this.modeLb == AutoTotem.Mode_lb.IDLE) {
            ItemStack itemstack = mc.player.getInventory().getStack(var1);
            if (!itemstack.isEmpty()) {
                ItemStack itemstack1 = mc.player.getOffHandStack();
                if (!itemstack.isOf(Items.TOTEM_OF_UNDYING)
                    || !itemstack1.isOf(Items.TOTEM_OF_UNDYING)
                    || itemstack.hasGlint() != itemstack1.hasGlint()) {
                    if (itemstack.isOf(Items.TOTEM_OF_UNDYING)
                        && !this.flag
                        && !itemstack1.isEmpty()
                        && !itemstack1.isOf(Items.TOTEM_OF_UNDYING)) {
                        this.itemStack = itemstack1.copy();
                        this.intValue = var1;
                        this.flag = true;
                    }

                    this.flag6 = itemstack.isOf(Items.TOTEM_OF_UNDYING);
                    this.priv_gdb(var1, 40);
                }
            }
        }
    }

    private void priv_fdb() {
        if (this.modeLb != AutoTotem.Mode_lb.IDLE) {
            long i = System.currentTimeMillis();
            if (this.modeLb != AutoTotem.Mode_lb.CLOSING_INV) {
                if (this.intValue5 >= 0 && this.intValue5 < 36) {
                    boolean flagx;
                    if (this.modeLb == AutoTotem.Mode_lb.EXECUTING && this.intValue8 != 0) {
                        flagx = false;
                    } else {
                        flagx = true;
                    }

                    if (flagx && mc.player.getInventory().getStack(this.intValue5).isEmpty()) {
                        this.priv_ydb();
                    } else if (this.modeLb != AutoTotem.Mode_lb.WAITING) {
                        if (this.modeLb != AutoTotem.Mode_lb.OPENING_INV) {
                            long j = this.longValue2;
                            int k;
                            if (i == j) {
                                k = 0;
                            } else {
                                k = i <= j ? -1 : 1;
                            }

                            if (k <= 0) {
                                if (this.legitBypass.getValue() && this.bypassMode.is("Silent") && this.stopSprint.getValue()) {
                                    if (!this.flag5) {
                                        this.flag5 = true;
                                        return;
                                    }
                                } else if (!this.legitBypass.getValue() && mc.player.isSprinting()) {
                                    return;
                                }

                                if (this.legitBypass.getValue() && !this.bypassMode.is("Silent")) {
                                    Screen screen = mc.currentScreen;
                                    boolean flag1;
                                    if (screen == null) {
                                        flag1 = false;
                                    } else {
                                        flag1 = screen instanceof InventoryScreen;
                                    }

                                    if (!flag1) {
                                        this.priv_ydb();
                                        return;
                                    }

                                    this.priv_bdc((InventoryScreen)screen, this.intValue5);
                                }

                                long l = this.longValue;
                                int i1;
                                if (i == l) {
                                    i1 = 0;
                                } else {
                                    i1 = i <= l ? -1 : 1;
                                }

                                if (i1 >= 0) {
                                    this.priv_ldb(i);
                                }
                            } else {
                                this.priv_ydb();
                            }
                        } else {
                            Screen screen1 = mc.currentScreen;
                            boolean flag2x;
                            if (screen1 == null) {
                                flag2x = false;
                            } else {
                                flag2x = screen1 instanceof InventoryScreen;
                            }

                            if (!flag2x) {
                                this.priv_aadb(false);
                            } else {
                                this.priv_bdc((InventoryScreen)screen1, this.intValue5);
                                long j1 = this.longValue;
                                int k1;
                                if (i == j1) {
                                    k1 = 0;
                                } else {
                                    k1 = i <= j1 ? -1 : 1;
                                }

                                if (k1 >= 0) {
                                    this.priv_pdb(i);
                                }
                            }
                        }
                    } else if (this.flag6 && mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) && this.priv_hdb(mc.player.getOffHandStack())) {
                        this.priv_aadb(false);
                    } else {
                        if (this.legitBypass.getValue() && this.bypassMode.is("Strict inv")) {
                            Screen screen2 = mc.currentScreen;
                            boolean flag3x;
                            if (screen2 == null) {
                                flag3x = false;
                            } else {
                                flag3x = screen2 instanceof InventoryScreen;
                            }

                            if (!flag3x) {
                                this.priv_aadb(false);
                                return;
                            }

                            this.priv_bdc((InventoryScreen)screen2, this.intValue5);
                        }

                        long l1 = this.longValue;
                        int i2;
                        if (i == l1) {
                            i2 = 0;
                        } else {
                            i2 = i <= l1 ? -1 : 1;
                        }

                        if (i2 >= 0) {
                            if (this.legitBypass.getValue() && this.bypassMode.is("Open inv") && mc.currentScreen == null) {
                                mc.setScreen(new InventoryScreen(mc.player));
                                this.flag3 = true;
                                this.modeLb = AutoTotem.Mode_lb.OPENING_INV;
                                this.longValue = i + Math.max(40L, this.priv_cdc(this.legitDelayMin, this.legitDelayMax));
                                this.longValue2 = i + 1000L;
                            } else {
                                this.priv_pdb(i);
                            }
                        }
                    }
                } else {
                    this.priv_ydb();
                }
            } else {
                long j2 = this.longValue;
                int k2;
                if (i == j2) {
                    k2 = 0;
                } else {
                    k2 = i <= j2 ? -1 : 1;
                }

                if (k2 >= 0) {
                    if (this.flag3) {
                        Screen screen3 = mc.currentScreen;
                        boolean flag4x;
                        if (screen3 == null) {
                            flag4x = false;
                        } else {
                            flag4x = screen3 instanceof InventoryScreen;
                        }

                        if (flag4x) {
                            mc.player.closeHandledScreen();
                        }
                    }

                    this.priv_ndb();
                }
            }
        }
    }

    private void priv_pdb(long var1) {
        this.modeNb = this.priv_wdb();
        this.intValue8 = 0;
        this.modeLb = AutoTotem.Mode_lb.EXECUTING;
        this.longValue = var1;
        this.longValue2 = var1 + 1000L;
        boolean flagx;
        if (this.legitBypass.getValue() && (!this.bypassMode.is("Silent") || !this.stopSprint.getValue())) {
            flagx = false;
        } else {
            flagx = true;
        }

        if (!flagx) {
            this.flag5 = true;
        } else {
            this.flag4 = true;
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

            this.flag5 = flag1;
        }
    }

    private void priv_ldb(long var1) {
        ScreenHandler screenhandler = mc.player.currentScreenHandler;
        int i = this.priv_jdc(screenhandler, this.intValue5);
        if (i == -1) {
            this.priv_ydb();
        } else {
            label87: {
                int j = this.modeNb.ordinal();
                if (j == 0) {
                    mc.interactionManager.clickSlot(screenhandler.syncId, i, this.intValue7, SlotActionType.SWAP, mc.player);
                    this.priv_adc(screenhandler);
                    this.priv_mdb(this.flag6, var1);
                } else {
                    label85: {
                        int i5;
                        int j5;
                        SlotActionType slotactiontype3;
                        ClientPlayerEntity clientplayerentity3;
                        ClientPlayerInteractionManager clientplayerinteractionmanager4;
                        int k5;
                        label71: {
                            boolean flagx;
                            label70: {
                                int j3;
                                int k3;
                                SlotActionType slotactiontype1;
                                ClientPlayerEntity clientplayerentity1;
                                int l3;
                                ClientPlayerInteractionManager clientplayerinteractionmanager2;
                                if (j != 1) {
                                    if (j - 1 != 1) {
                                        break label85;
                                    }

                                    if (this.intValue8 != 0) {
                                        if (this.intValue6 < 0) {
                                            break label87;
                                        }

                                        int k = this.intValue6;
                                        if (k >= 9 || mc.player.getInventory().getStack(this.intValue6).isEmpty()) {
                                            break label87;
                                        }

                                        int i2 = this.intValue6;
                                        ClientPlayerInteractionManager clientplayerinteractionmanager = mc.interactionManager;
                                        int j2 = screenhandler.syncId;
                                        clientplayerinteractionmanager.clickSlot(j2, i2 + 36, 40, SlotActionType.SWAP, mc.player);
                                        this.priv_adc(screenhandler);
                                        flagx = this.flag6;
                                        break label70;
                                    }

                                    this.intValue6 = mc.player.getInventory().getSelectedSlot();
                                    ClientPlayerInteractionManager clientplayerinteractionmanager1 = mc.interactionManager;
                                    int l2 = screenhandler.syncId;
                                    int i3 = this.intValue6;
                                    SlotActionType slotactiontype = SlotActionType.SWAP;
                                    ClientPlayerEntity clientplayerentity = mc.player;
                                    j3 = i;
                                    k3 = i3;
                                    slotactiontype1 = slotactiontype;
                                    clientplayerentity1 = clientplayerentity;
                                    l3 = l2;
                                    clientplayerinteractionmanager2 = clientplayerinteractionmanager1;
                                } else {
                                    int i4 = this.intValue8;
                                    if (i4 == 0) {
                                        if (!screenhandler.getCursorStack().isEmpty()) {
                                            break label87;
                                        }

                                        ClientPlayerInteractionManager clientplayerinteractionmanager5 = mc.interactionManager;
                                        int l5 = screenhandler.syncId;
                                        SlotActionType slotactiontype4 = SlotActionType.PICKUP;
                                        ClientPlayerEntity clientplayerentity4 = mc.player;
                                        i5 = i;
                                        j5 = 0;
                                        slotactiontype3 = slotactiontype4;
                                        clientplayerentity3 = clientplayerentity4;
                                        clientplayerinteractionmanager4 = clientplayerinteractionmanager5;
                                        k5 = l5;
                                        break label71;
                                    }

                                    if (i4 != 1) {
                                        if (!screenhandler.getCursorStack().isEmpty()) {
                                            mc.interactionManager.clickSlot(screenhandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                                        }

                                        this.priv_adc(screenhandler);
                                        flagx = this.flag6;
                                        break label70;
                                    }

                                    if (screenhandler.getCursorStack().isEmpty()) {
                                        break label87;
                                    }

                                    ClientPlayerInteractionManager clientplayerinteractionmanager3 = mc.interactionManager;
                                    int j4 = screenhandler.syncId;
                                    SlotActionType slotactiontype2 = SlotActionType.PICKUP;
                                    ClientPlayerEntity clientplayerentity2 = mc.player;
                                    j3 = 45;
                                    k3 = 0;
                                    slotactiontype1 = slotactiontype2;
                                    clientplayerentity1 = clientplayerentity2;
                                    l3 = j4;
                                    clientplayerinteractionmanager2 = clientplayerinteractionmanager3;
                                }

                                i5 = j3;
                                j5 = k3;
                                slotactiontype3 = slotactiontype1;
                                clientplayerentity3 = clientplayerentity1;
                                clientplayerinteractionmanager4 = clientplayerinteractionmanager2;
                                k5 = l3;
                                break label71;
                            }

                            this.priv_mdb(flagx, var1);
                            break label85;
                        }

                        clientplayerinteractionmanager4.clickSlot(k5, i5, j5, slotactiontype3, clientplayerentity3);
                    }
                }

                if (this.modeLb == AutoTotem.Mode_lb.EXECUTING) {
                    this.intValue8++;
                    this.longValue = var1 + this.priv_tdc();
                    this.longValue2 = var1 + 1000L;
                }

                return;
            }

            this.priv_ydb();
        }
    }

    private void priv_mdb(boolean var1, long var2) {
        this.flag4 = false;
        int j = this.intValue7;
        if (j == 40) {
            if (!var1) {
                this.priv_bbdc();
            } else {
                ItemStack itemstack = mc.player.getOffHandStack();
                if (itemstack.isOf(Items.TOTEM_OF_UNDYING)) {
                    this.priv_qdc(itemstack.copy());
                }
            }

            int l = this.priv_tdb();
            if (this.flag3 && l != -1 && mc.currentScreen instanceof InventoryScreen) {
                this.intValue5 = l;
                this.intValue7 = this.hotbarTotemSlot.getValue().intValue() + -1;
                this.flag6 = false;
                this.modeLb = AutoTotem.Mode_lb.OPENING_INV;
                this.longValue = Math.max(40L, this.priv_cdc(this.legitDelayMin, this.legitDelayMax)) + var2;
                return;
            }
        }

        if (this.flag3 && mc.currentScreen instanceof InventoryScreen) {
            this.modeLb = AutoTotem.Mode_lb.CLOSING_INV;
            this.longValue = var2 + Math.max(30L, this.priv_cdc(this.legitDelayMin, this.legitDelayMax));
        } else {
            this.priv_ndb();
        }
    }

    private void priv_aadb(boolean var1) {
        if (var1) {
            this.priv_bbdb();
        }

        if (this.flag3 && mc.player != null && mc.currentScreen instanceof InventoryScreen) {
            mc.player.closeHandledScreen();
        }

        this.flag4 = false;
        this.flag3 = false;
        this.flag5 = false;
        this.flag6 = false;
        this.modeLb = AutoTotem.Mode_lb.IDLE;
        this.modeNb = null;
        this.intValue5 = -1;
        this.intValue6 = -1;
        this.intValue7 = 40;
        this.intValue8 = 0;
        this.doubleValue = Double.NaN;
        this.doubleValue2 = Double.NaN;
    }

    private void priv_ydb() {
        this.priv_aadb(true);
    }

    private void priv_ndb() {
        this.priv_aadb(false);
    }

    private void priv_bbdb() {
        if (mc.player != null && mc.interactionManager != null && this.intValue5 >= 0) {
            ScreenHandler screenhandler = mc.player.currentScreenHandler;
            if (screenhandler != null && !screenhandler.getCursorStack().isEmpty()) {
                int i = this.priv_jdc(screenhandler, this.intValue5);
                if (i != -1) {
                    mc.interactionManager.clickSlot(screenhandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                }
            }
        }
    }

    private void priv_adc(ScreenHandler var1) {
        if (mc.currentScreen == null && var1 == mc.player.playerScreenHandler) {
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(var1.syncId));
        }
    }

    private long priv_cdc(NumberSetting var1, NumberSetting var2) {
        float f = Math.max(0.0F, var1.getValue());
        float f1 = Math.max(f, var2.getValue());
        long i;
        if (f1 > 0.0F || f1 != 0.0F && !(0.0F > f1)) {
            if (!(f > f1) && f == f1) {
                i = (long)f;
            } else {
                i = (long)MathHelper2.randomGaussian((double)f, (double)f1);
            }
        } else {
            i = 0L;
        }

        return i;
    }

    private void priv_bdc(InventoryScreen var1, int var2) {
        if (this.moveCursor.getValue() && var1 != null && mc.getWindow() != null) {
            ScreenHandler handler = var1.getScreenHandler();
            if (var2 >= 0 && var2 < handler.slots.size()) {
                Slot slot = (Slot)handler.slots.get(var2);
                double scale = (double)mc.getWindow().getScaleFactor();
                double originX = (double)(var1.width - 176) * 0.5;
                double originY = (double)(var1.height - 166) * 0.5;
                double targetX = (originX + (double)slot.x + 8.0) * scale;
                double targetY = (originY + (double)slot.y + 8.0) * scale;
                GLFW.glfwSetCursorPos(mc.getWindow().getHandle(), targetX, targetY);
            }
        }
    }

    private long priv_tdc() {
        NumberSetting numbersetting2;
        NumberSetting numbersetting3;
        if (!this.legitBypass.getValue()) {
            NumberSetting numbersetting = this.clickDelayMin;
            NumberSetting numbersetting1 = this.clickDelayMax;
            numbersetting2 = numbersetting;
            numbersetting3 = numbersetting1;
        } else {
            NumberSetting numbersetting4 = this.legitDelayMin;
            NumberSetting numbersetting5 = this.legitDelayMax;
            numbersetting2 = numbersetting4;
            numbersetting3 = numbersetting5;
        }

        return this.priv_cdc(numbersetting2, numbersetting3);
    }

    private int priv_jdc(ScreenHandler var1, int var2) {
        if (var2 >= 0 && var2 < 36) {
            int k;
            if (var1 != mc.player.playerScreenHandler) {
                for (Object object : var1.slots) {
                    if (((Slot)object).inventory == mc.player.getInventory() && ((Slot)object).getIndex() == var2) {
                        return ((Slot)object).id;
                    }
                }

                k = -1;
            } else {
                int j1;
                if (var2 >= 9) {
                    j1 = var2;
                } else {
                    j1 = var2 + 36;
                }

                k = j1;
            }

            return k;
        } else {
            return -1;
        }
    }

    private int priv_hdc(boolean var1) {
        boolean flagx = this.totemPreference.is("Enchanted");
        if (!this.totemPreference.is("Any")) {
            int i = this.priv_kdc(var1x -> var1x.hasGlint() == flagx);
            if (i != -1) {
                return i;
            }
        }

        return var1 ? -1 : this.priv_kdc(var0 -> true);
    }

    private int priv_kdc(Predicate<ItemStack> var1) {
        int k;
        if (!this.takeFromHotbar.getValue()) {
            k = 9;
        } else {
            k = 0;
        }

        int l = mc.player.getInventory().getSelectedSlot();
        ArrayList arraylist;
        if (!this.randomTotemSlot.getValue()) {
            arraylist = null;
        } else {
            arraylist = new ArrayList();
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
                            ItemStack itemstack1 = mc.player.getInventory().getStack(l2);
                            if (itemstack1.isOf(Items.TOTEM_OF_UNDYING) && var1.test(itemstack1)) {
                                if (l2 == l) {
                                    l3 = l2;
                                    break label53;
                                }

                                if (!this.randomTotemSlot.getValue()) {
                                    return l2;
                                }

                                arraylist.add(l2);
                            }

                            l3 = i3;
                        }

                        l2++;
                        i3 = l3;
                    }

                    k2 = i3;
                }

                if (arraylist != null && !arraylist.isEmpty()) {
                    j2 = (Integer)arraylist.get(SECURE_RANDOM.nextInt(arraylist.size()));
                } else {
                    j2 = k2;
                }
                break;
            }

            ItemStack itemstack = mc.player.getInventory().getStack(k1);
            if (itemstack.isOf(Items.TOTEM_OF_UNDYING) && var1.test(itemstack)) {
                if (!this.randomTotemSlot.getValue()) {
                    j2 = k1;
                    break;
                }

                arraylist.add(k1);
            }

            k1++;
        }

        return j2;
    }

    private void priv_ddc(int var1) {
        if (var1 != this.intValue3) {
            this.intValue3 = var1;
            ItemStack itemstack = mc.player.getOffHandStack();
            if (itemstack.isOf(Items.TOTEM_OF_UNDYING)) {
                this.priv_qdc(itemstack.copy());
            }
        }
    }

    private void priv_jdb(boolean var1) {
        ItemStack itemstack = mc.player.getOffHandStack();
        boolean flagx = itemstack.isOf(Items.TOTEM_OF_UNDYING);
        if ((!flagx || !this.priv_hdb(itemstack))
            && (!flagx || !mc.player.isUsingItem() || !this.noSwapWhileEating.getValue())
            && !mc.player.getItemCooldownManager().isCoolingDown(Items.TOTEM_OF_UNDYING.getDefaultStack())) {
            int i = this.priv_hdc(flagx);
            if (i != -1) {
                if (!this.priv_udb()) {
                    if (this.priv_kdb(i, true)) {
                        this.priv_ddc(i);
                    }
                } else {
                    this.priv_vdb(i);
                }
            }
        }
    }

    private boolean priv_hdb(ItemStack var1) {
        if (!this.totemPreference.is("Any")) {
            boolean flagx = this.totemPreference.is("Enchanted");
            if (var1.hasGlint() != flagx) {
                boolean flag1;
                if (this.priv_kdc(var1x -> var1x.hasGlint() == flagx) != -1) {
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
