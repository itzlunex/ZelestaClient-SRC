package zelesta.topka.features.module.impl.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.text.Text;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.client.util.InputUtil.Key;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.rotation.FreeLookComponent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.other.Keyboard;
import zelesta.topka.other.utils.other.SimpleTimer;
import zelesta.topka.other.utils.player.InventoryUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Click Helper",
    desc = "Item & macro keybinds",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class ClickHelper extends Module {
    public BindSetting friend = new BindSetting(this, "Add friend bind", -1);
    public BindSetting perka = new BindSetting(this, "Ender pearl bind", -1);
    public final BindSetting chorusKey = new BindSetting(this, "Chorus bind", -1);
    public final BindSetting expKey = new BindSetting(this, "XP bind", -1);
    public ModeSetting type = new ModeSetting(this, "Mode", "FunTime", "HolyWorld");
    public final BindSetting eyeKey = new BindSetting(this, "Disorientation bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting sugarKey = new BindSetting(this, "Obvious Dust bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting snowKey = new BindSetting(this, "Snowball bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting plastKey = new BindSetting(this, "Plast bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting trapKey = new BindSetting(this, "Trap bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting windKey = new BindSetting(this, "Wind Charge bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting bojAurakey = new BindSetting(this, "God Aura bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting keySerka = new BindSetting(this, "Radeyka bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting keyHilka = new BindSetting(this, "God Water bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting palladinKey = new BindSetting(this, "Paladin bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting assassinKey = new BindSetting(this, "Assassin bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting sleepKey = new BindSetting(this, "Sleeping Potion bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting angerKey = new BindSetting(this, "Wrath bind", -1).setVisible(() -> this.type.is("FunTime"));
    public final BindSetting holyStunKey = new BindSetting(this, "Stun bind", -1).setVisible(() -> this.type.is("HolyWorld"));
    public final BindSetting holyTrapKey = new BindSetting(this, "Trap bind", -1).setVisible(() -> this.type.is("HolyWorld"));
    public final BindSetting holyExplosiveTrapKey = new BindSetting(this, "Explosive Trap bind", -1).setVisible(() -> this.type.is("HolyWorld"));
    public final BindSetting holyExplosiveKey = new BindSetting(this, "Explosive Item bind", -1).setVisible(() -> this.type.is("HolyWorld"));
    public final BindSetting holySnowKey = new BindSetting(this, "Snow Clump bind", -1).setVisible(() -> this.type.is("HolyWorld"));
    private boolean isKeyDown = false;
    private int intValue100 = -1;
    private int selectedSlot17 = -1;
    private int intValue101 = 0;
    private final SimpleTimer simpleTimer3 = new SimpleTimer();
    private int selectedSlot18 = -1;
    private int intValue102 = 0;
    private final SimpleTimer simpleTimer4 = new SimpleTimer();
    private boolean isKeyDown2 = false;
    private int intValue103 = -1;
    private int selectedSlot19 = -1;
    private int intValue104 = 0;
    private final SimpleTimer simpleTimer5 = new SimpleTimer();
    private int intValue105 = -1;
    private Item item2 = null;
    private String text = null;
    private final Map<Item, long[]> map17 = new ConcurrentHashMap<>();
    private static final int INT_VALUE_86 = 20;
    private static final int INT_VALUE_87 = 24;
    private static final int INT_VALUE_88 = 24;
    private static final int INT_VALUE_89 = 1;
    private static final float FLOAT_VALUE_33 = 4.0F;
    private static final float FLOAT_VALUE_34 = 3.0F;
    private static final float FLOAT_VALUE_35 = 5.0F;
    private final Map<Item, EasedAnimation> map18 = new HashMap<>();
    private static final Item[] ITEMS = new Item[]{
        Items.ENDER_EYE,
        Items.SUGAR,
        Items.SNOWBALL,
        Items.DRIED_KELP,
        Items.NETHERITE_SCRAP,
        Items.WIND_CHARGE,
        Items.PHANTOM_MEMBRANE,
        Items.NETHER_STAR,
        Items.POPPED_CHORUS_FRUIT,
        Items.PRISMARINE_SHARD,
        Items.FIRE_CHARGE
    };

    public static ClickHelper getInstance() {
        return Modules.get(ClickHelper.class);
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            this.handleKey(keyEvent.getKey());
        }
    }

    private void handleKey(int var1) {
        if (var1 == this.friend.get() && var1 != -1) {
            this.toggleFriend();
        }

        if (var1 != -1 && this.intValue102 == 0 && this.intValue103 == -1) {
            Item item = null;
            if (var1 == this.perka.get()) {
                item = Items.ENDER_PEARL;
            }

            if (this.type.is("FunTime")) {
                if (var1 == this.sugarKey.get()) {
                    item = Items.SUGAR;
                } else if (var1 == this.eyeKey.get()) {
                    item = Items.ENDER_EYE;
                } else if (var1 == this.snowKey.get()) {
                    item = Items.SNOWBALL;
                } else if (var1 == this.plastKey.get()) {
                    item = Items.DRIED_KELP;
                } else if (var1 == this.trapKey.get()) {
                    item = Items.NETHERITE_SCRAP;
                } else if (var1 == this.windKey.get()) {
                    item = Items.WIND_CHARGE;
                } else if (var1 == this.bojAurakey.get()) {
                    item = Items.PHANTOM_MEMBRANE;
                }

                if (var1 == this.keyHilka.get()) {
                    RotationComponent.update(
                        new Rotation(mc.player.getYaw() + MathHelper2.randomValue(-3.0F, 3.0F), 80.0F + MathHelper2.randomValue(2.0F, 8.0F)),
                        360.0F,
                        360.0F,
                        2,
                        200
                    );
                    this.useItemByName("Holy Water");
                    return;
                }

                if (var1 == this.keySerka.get()) {
                    this.useItemByName("Radiation Potion");
                    return;
                }

                if (var1 == this.palladinKey.get()) {
                    RotationComponent.update(
                        new Rotation(mc.player.getYaw() + MathHelper2.randomValue(-3.0F, 3.0F), 80.0F + MathHelper2.randomValue(2.0F, 8.0F)),
                        360.0F,
                        360.0F,
                        2,
                        200
                    );
                    this.useItemByName("Paladin Potion");
                    return;
                }

                if (var1 == this.assassinKey.get()) {
                    RotationComponent.update(
                        new Rotation(mc.player.getYaw() + MathHelper2.randomValue(-3.0F, 3.0F), 80.0F + MathHelper2.randomValue(2.0F, 8.0F)),
                        360.0F,
                        360.0F,
                        2,
                        200
                    );
                    this.useItemByName("Assassin Potion");
                    return;
                }

                if (var1 == this.sleepKey.get()) {
                    this.useItemByName("Sedative");
                    return;
                }

                if (var1 == this.angerKey.get()) {
                    RotationComponent.update(
                        new Rotation(mc.player.getYaw() + MathHelper2.randomValue(-3.0F, 3.0F), 80.0F + MathHelper2.randomValue(2.0F, 8.0F)),
                        360.0F,
                        360.0F,
                        2,
                        200
                    );
                    this.useItemByName("Rage Potion");
                    return;
                }

                if (item != null) {
                    this.useItem(item);
                }
            } else if (this.type.is("HolyWorld")) {
                if (var1 == this.holyStunKey.get()) {
                    item = Items.NETHER_STAR;
                } else if (var1 == this.holyTrapKey.get()) {
                    item = Items.POPPED_CHORUS_FRUIT;
                } else if (var1 == this.holyExplosiveTrapKey.get()) {
                    item = Items.PRISMARINE_SHARD;
                } else if (var1 == this.holyExplosiveKey.get()) {
                    item = Items.FIRE_CHARGE;
                } else if (var1 == this.holySnowKey.get()) {
                    item = Items.SNOWBALL;
                }

                if (item != null) {
                    this.useItem(item);
                }
            }
        }
    }

    private void setMovementKeysPressed(boolean movementKeysPressed) {
        KeyBinding[] keyBindings = new KeyBinding[]{
            mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey
        };

        for (KeyBinding keyBinding : keyBindings) {
            boolean isKeyPressed = false;
            if (movementKeysPressed) {
                Key key = InputUtil.fromTranslationKey(keyBinding.getBoundKeyTranslationKey());
                if (key.getCategory() == InputUtil.Type.MOUSE) {
                    isKeyPressed = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), key.getCode()) == 1;
                } else if (key.getCode() > 0) {
                    isKeyPressed = InputUtil.isKeyPressed(mc.getWindow(), key.getCode());
                }
            }

            keyBinding.setPressed(isKeyPressed);
        }
    }

    private void openExperienceItem() {
        if (mc.player != null && mc.interactionManager != null && mc.currentScreen == null) {
            int expKey = this.expKey.get();
            if (expKey == -1) {
                if (this.intValue101 != 0) {
                    this.restoreItemSlot();
                }

                this.isKeyDown = false;
            } else {
                boolean isKeyDown = isKeyDown(expKey);
                if (!this.isKeyDown && isKeyDown && this.intValue102 == 0 && this.intValue101 == 0) {
                    int j = -1;

                    for (int k = 0; k < 36; k++) {
                        if (mc.player.getInventory().getStack(k).getItem() == Items.EXPERIENCE_BOTTLE) {
                            j = k;
                            break;
                        }
                    }

                    if (j == -1) {
                        mc.player.sendMessage(Text.literal("XP not found!").formatted(Formatting.RED), true);
                    } else {
                        this.intValue100 = j;
                        this.selectedSlot17 = mc.player.getInventory().getSelectedSlot();
                        this.intValue101 = 1;
                        this.simpleTimer3.reset();
                    }
                }

                this.isKeyDown = isKeyDown;
                if (this.intValue101 == 2 && !isKeyDown) {
                    this.intValue101 = 3;
                    this.simpleTimer3.reset();
                }

                switch (this.intValue101) {
                    case 1:
                        if (this.intValue100 >= 9) {
                            this.setMovementKeysPressed(false);
                        }

                        if (this.simpleTimer3.hasTimePassed(50L)) {
                            if (this.intValue100 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.intValue100);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                this.setMovementKeysPressed(true);
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue100, this.selectedSlot17, SlotActionType.SWAP, mc.player);
                            }

                            this.intValue101 = 2;
                        }
                        break;
                    case 2:
                        mc.options.useKey.setPressed(true);
                        RotationComponent.update(new Rotation(FreeLookComponent.freeYaw, 90.0F), 90.0F, 90.0F, 2, 25);
                        break;
                    case 3:
                        mc.options.useKey.setPressed(false);
                        if (this.intValue100 >= 9) {
                            this.setMovementKeysPressed(false);
                        }

                        if (this.simpleTimer3.hasTimePassed(50L)) {
                            if (this.intValue100 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.selectedSlot17);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue100, this.selectedSlot17, SlotActionType.SWAP, mc.player);
                                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                                mc.player.closeHandledScreen();
                                this.setMovementKeysPressed(true);
                            }

                            this.intValue100 = -1;
                            this.intValue101 = 0;
                        }
                }
            }
        }
    }

    private void toggleFriend() {
        if (AttackAura.target == null) {
            HitResult crosshairTarget = mc.crosshairTarget;
            if (crosshairTarget != null
                && crosshairTarget.getType() == Type.ENTITY
                && ((EntityHitResult)crosshairTarget).getEntity() instanceof PlayerEntity player) {
                String nameForScoreboard = player.getName().getString();
                if (!Client.get().friendManager().isFriend(nameForScoreboard)) {
                    Client.get().friendManager().add(nameForScoreboard);
                } else {
                    Client.get().friendManager().remove(nameForScoreboard);
                }
            }
        }
    }

    private void restoreItemSlot() {
        if (mc.player != null && this.intValue100 != -1) {
            if (this.intValue100 < 9) {
                mc.player.getInventory().setSelectedSlot(this.selectedSlot17);
                mc.interactionManager.syncSelectedSlot();
            } else {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.intValue100, this.selectedSlot17, SlotActionType.SWAP, mc.player);
                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                mc.player.closeHandledScreen();
            }

            this.setMovementKeysPressed(true);
        }

        this.intValue100 = -1;
        this.intValue101 = 0;
    }

    private static boolean isKeyDown(int expKey) {
        if (expKey >= 0 && mc.getWindow() != null) {
            return expKey <= 7 ? GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), expKey) == 1 : InputUtil.isKeyPressed(mc.getWindow(), expKey);
        } else {
            return false;
        }
    }

    private void useItemByName(String text) {
        if (mc.player != null) {
            this.item2 = null;
            this.text = text.toLowerCase();
            this.beginItemUse();
        }
    }

    private void restoreNamedSlot() {
        if (mc.player != null && this.intValue103 != -1) {
            if (this.intValue103 < 9) {
                mc.player.getInventory().setSelectedSlot(this.selectedSlot19);
                mc.interactionManager.syncSelectedSlot();
            } else {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.intValue103, this.selectedSlot19, SlotActionType.SWAP, mc.player);
                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                mc.player.closeHandledScreen();
            }

            this.setMovementKeysPressed(true);
        }

        this.intValue103 = -1;
        this.intValue104 = 0;
    }

    private void useItem(Item item) {
        if (mc.player != null) {
            this.text = null;
            this.item2 = item;
            this.beginItemUse();
        }
    }

    private void beginItemUse() {
        this.intValue105 = -1;

        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                if (this.text != null) {
                    String s = stack.getName().getString().toLowerCase();
                    if (s.contains(this.text)) {
                        this.intValue105 = i;
                        break;
                    }
                } else if (this.item2 != null && stack.getItem() == this.item2) {
                    this.intValue105 = i;
                    break;
                }
            }
        }

        if (this.intValue105 == -1) {
            String s1 = this.text != null ? this.text : this.item2.getName().getString();
            mc.player.sendMessage(Text.literal("Item [" + s1 + "] not found!").formatted(Formatting.RED), true);
        } else {
            this.selectedSlot18 = mc.player.getInventory().getSelectedSlot();
            this.simpleTimer4.reset();
            this.intValue102 = 1;
        }
    }

    private List<Integer> boundIndices(BindSetting[] currentBinds) {
        ArrayList list = new ArrayList();

        for (int i = 0; i < currentBinds.length; i++) {
            if (currentBinds[i].get() != -1) {
                list.add(i);
            }
        }

        return list;
    }

    private BindSetting[] currentBinds() {
        return this.type.is("HolyWorld")
            ? new BindSetting[]{
                this.perka, this.holyStunKey, this.holyTrapKey, this.holyExplosiveTrapKey, this.holyExplosiveKey, this.holySnowKey, this.chorusKey
            }
            : new BindSetting[]{
                this.perka, this.eyeKey, this.sugarKey, this.snowKey, this.plastKey, this.trapKey, this.windKey, this.bojAurakey, this.chorusKey
            };
    }

    private void swapToChorus() {
        if (mc.player != null && mc.interactionManager != null && mc.currentScreen == null) {
            int chorusKey = this.chorusKey.get();
            if (chorusKey == -1) {
                if (this.intValue104 != 0) {
                    this.restoreNamedSlot();
                }

                this.isKeyDown2 = false;
            } else {
                boolean isKeyDown = isKeyDown(chorusKey);
                if (!this.isKeyDown2 && isKeyDown && this.intValue102 == 0 && this.intValue104 == 0) {
                    int j = -1;

                    for (int k = 0; k < 36; k++) {
                        if (mc.player.getInventory().getStack(k).getItem() == Items.CHORUS_FRUIT) {
                            j = k;
                            break;
                        }
                    }

                    if (j == -1) {
                        mc.player.sendMessage(Text.literal("Chorus not found!").formatted(Formatting.RED), true);
                    } else {
                        this.intValue103 = j;
                        this.selectedSlot19 = mc.player.getInventory().getSelectedSlot();
                        this.intValue104 = 1;
                        this.simpleTimer5.reset();
                    }
                }

                this.isKeyDown2 = isKeyDown;
                if (this.intValue104 == 2 && !isKeyDown) {
                    this.intValue104 = 3;
                    this.simpleTimer5.reset();
                }

                switch (this.intValue104) {
                    case 1:
                        if (this.intValue103 >= 9) {
                            this.setMovementKeysPressed(false);
                        }

                        if (this.simpleTimer5.hasTimePassed(50L)) {
                            if (this.intValue103 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.intValue103);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                this.setMovementKeysPressed(true);
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue103, this.selectedSlot19, SlotActionType.SWAP, mc.player);
                            }

                            this.intValue104 = 2;
                        }
                        break;
                    case 2:
                        mc.options.useKey.setPressed(true);
                        break;
                    case 3:
                        mc.options.useKey.setPressed(false);
                        if (this.intValue103 >= 9) {
                            this.setMovementKeysPressed(false);
                        }

                        if (this.simpleTimer5.hasTimePassed(50L)) {
                            if (this.intValue103 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.selectedSlot19);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue103, this.selectedSlot19, SlotActionType.SWAP, mc.player);
                                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                                mc.player.closeHandledScreen();
                                this.setMovementKeysPressed(true);
                            }

                            this.intValue103 = -1;
                            this.intValue104 = 0;
                        }
                }
            }
        }
    }

    private int itemCount(Item currentItem) {
        if (mc.player == null) {
            return 0;
        } else {
            int i = 0;

            for (int j = 0; j < 36; j++) {
                ItemStack stack = mc.player.getInventory().getStack(j);
                if (stack.getItem() == currentItem) {
                    i += stack.getCount();
                }
            }

            return i;
        }
    }

    private float keyLabelWidth(int currentBind) {
        return FontRegistry.sf_regular.getWidth(Keyboard.keyName(currentBind), 5.0F) + 8.0F;
    }

    private Item[] currentItems() {
        return this.type.is("HolyWorld")
            ? new Item[]{
                Items.ENDER_PEARL,
                Items.NETHER_STAR,
                Items.POPPED_CHORUS_FRUIT,
                Items.PRISMARINE_SHARD,
                Items.FIRE_CHARGE,
                Items.SNOWBALL,
                Items.CHORUS_FRUIT
            }
            : new Item[]{
                Items.ENDER_PEARL,
                Items.ENDER_EYE,
                Items.SUGAR,
                Items.SNOWBALL,
                Items.DRIED_KELP,
                Items.NETHERITE_SCRAP,
                Items.WIND_CHARGE,
                Items.PHANTOM_MEMBRANE,
                Items.CHORUS_FRUIT
            };
    }

    public Vector2f getHudSize() {
        BindSetting[] currentBinds = this.currentBinds();
        List<Integer> list = this.boundIndices(currentBinds);
        if (list.isEmpty()) {
            return new Vector2f(0.0F, 0.0F);
        } else {
            float f = 1.0F;
            float[] afloat = this.layoutRows(list, currentBinds);
            float f1 = 24.0F * f;
            float f2 = 24.0F * f;
            float f3 = 1.0F * f;
            float f4 = 0.0F;

            for (int i = 0; i < list.size(); i++) {
                float f5 = this.keyLabelWidth(currentBinds[list.get(i)].get()) * f;
                float f6 = afloat[i] * f;
                f4 = Math.max(f4, f6 + Math.max(f1, f1 / 2.0F + f5 / 2.0F));
            }

            int j = (list.size() + 20 - 1) / 20;
            return new Vector2f(f4, (float)j * f2 + (float)(j - 1) * f3);
        }
    }

    @Subscribe
    public void onUpdate2(UpdateEvent updateEvent) {
        if (mc.player != null && mc.interactionManager != null) {
            this.swapToChorus();
            this.openExperienceItem();
            if (this.intValue102 != 0) {
                this.setMovementKeysPressed(false);
                AttackAura.stoptick = 3;
                if (this.simpleTimer4.hasTimePassed(50L)) {
                    this.simpleTimer4.reset();
                    switch (this.intValue102) {
                        case 1:
                            RotationComponent.update(
                                new Rotation(mc.gameRenderer.getCamera().getYaw(), mc.gameRenderer.getCamera().getPitch()),
                                MathHelper2.randomLerp(400.0F, 900.0F),
                                MathHelper2.randomLerp(400.0F, 900.0F),
                                (int)MathHelper2.randomLerp(4.0F, 7.0F),
                                100
                            );
                            if (this.intValue105 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.intValue105);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue105, this.selectedSlot18, SlotActionType.SWAP, mc.player);
                            }

                            this.intValue102 = 2;
                            break;
                        case 2:
                            InventoryUtil.interactItem(Hand.MAIN_HAND);
                            this.intValue102 = 3;
                            break;
                        case 3:
                            if (this.intValue105 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.selectedSlot18);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue105, this.selectedSlot18, SlotActionType.SWAP, mc.player);
                            }

                            this.intValue102 = 4;
                            break;
                        case 4:
                            if (this.intValue105 >= 9) {
                                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                                mc.player.closeHandledScreen();
                            }

                            this.setMovementKeysPressed(true);
                            this.intValue102 = 0;
                            this.item2 = null;
                            this.text = null;
                    }
                }
            }
        }
    }

    private float[] layoutRows(List<Integer> list, BindSetting[] currentBinds) {
        float[] afloat = new float[list.size()];
        float f = 0.0F;

        for (int i = 0; i < list.size(); i++) {
            if (i % 20 == 0) {
                f = 0.0F;
            } else {
                float f1 = this.keyLabelWidth(currentBinds[list.get(i - 1)].get());
                float f2 = this.keyLabelWidth(currentBinds[list.get(i)].get());
                f += Math.max(24.0F, (f1 + f2) / 2.0F) + 1.0F;
            }

            afloat[i] = f;
        }

        return afloat;
    }

    public void renderHud(DrawContext context, float var2, float var3) {
        if (mc.player != null && mc.world != null) {
            BindSetting[] currentBinds = this.currentBinds();
            Item[] currentItems = this.currentItems();
            List list = this.boundIndices(currentBinds);
            if (!list.isEmpty()) {
                float f = 1.0F;
                float w = 20.0F * f;
                float contentHeight = 20.0F * f;
                float height = 0.0F * f;
                float f4 = 1.0F * f;
                float[] afloat = this.layoutRows(list, currentBinds);

                for (int i = 0; i < list.size(); i++) {
                    int j = (Integer)list.get(i);
                    int currentBind = currentBinds[j].get();
                    Item currentItem = currentItems[j];
                    int l = i / 20;
                    float x = var2 + afloat[i] * f;
                    float y = var3 + (float)l * (contentHeight + height + f4);
                    Unnamed_Ddm.Inner_fn.glow(x, y, w, contentHeight - 0.5F * f, ColorUtil.getColor(0, 0.1F), 5.0F * f, 12.0F * f, 1.0F);
                    Unnamed_Ddm.Inner_eb.blur(x, y, w, contentHeight, 1.0F, 5.0F * f, ColorUtil.replAlpha(ColorUtil.background(), 0.6F));
                    EasedAnimation ifAbsent = this.map18.computeIfAbsent(currentItem, item -> new EasedAnimation());
                    ifAbsent.update();
                    ifAbsent.run((double)mc.player.getItemCooldownManager().getCooldownProgress(currentItem.getDefaultStack(), 0.0F), 0.12F, Easings.LINEAR);
                    float ifAbsent2 = MathHelper2.clamp(ifAbsent.get(), 0.0F, 1.0F);
                    if (ifAbsent2 > 0.001F) {
                        float height2 = contentHeight * ifAbsent2;
                        float radiusTopRight = 5.0F * f * MathHelper2.clamp((ifAbsent2 - 0.85F) / 0.15F, 0.0F, 1.0F);
                        Unnamed_Ddm.Inner_fn.rect(x, y + contentHeight - height2, w, height2, ColorUtil.getColor(80, 10, 10, 0.7F), radiusTopRight, radiusTopRight, 5.0F * f, 5.0F * f);
                    }

                    float f22 = 2.0F;
                    float scaleFactor = (float)mc.getWindow().getScaleFactor();
                    float f10 = f22 / scaleFactor;
                    context.getMatrices().pushMatrix();
                    context.getMatrices().translate((x + w / 2.0F) * f10, (y + contentHeight / 2.0F - 1.0F * f) * f10);
                    context.getMatrices().scale(f10 * 0.5F * f, f10 * 0.5F * f);
                    context.drawItem(new ItemStack(currentItem), -8, -9);
                    context.getMatrices().popMatrix();
                    String text = "x" + this.itemCount(currentItem);
                    float size = 5.0F * f;
                    float width = FontRegistry.sf_regular.getWidth(text, size);
                    FontRegistry.sf_regular.draw(text, x + w - width - 3.0F * f, y + contentHeight - 8.0F * f, size, GlassTheme.getTextColor());
                    float y2 = y + contentHeight + f4;
                    Unnamed_Ddm.Inner_fn.rect(x, y2, w, height, -870835936, 2.0F * f);
                    boolean isCoolingDown = mc.player.getItemCooldownManager().isCoolingDown(currentItem.getDefaultStack());
                    float f14 = 0.0F;
                    float f15 = 0.0F;
                    if (isCoolingDown) {
                        long[] along = this.map17.get(currentItem);
                        if (along != null && along[1] > 0L) {
                            float cooldownProgress = mc.player.getItemCooldownManager().getCooldownProgress(currentItem.getDefaultStack(), 0.0F);
                            f15 = (float)along[1] / 20.0F;
                            f14 = cooldownProgress * f15;
                        }
                    }

                    String text2 = Keyboard.keyName(currentBind);
                    float size2 = 5.0F * f;
                    float height2 = FontRegistry.sf_regular.getHeight(size2);
                    float w2 = this.keyLabelWidth(currentBind) * f;
                    float contentHeight2 = height2 + 6.0F * f;
                    float x2 = x - w2 / 2.0F + w / 2.0F;
                    float y3 = y - contentHeight2 / 2.0F - 9.0F * f;
                    Unnamed_Ddm.Inner_fn.glow(x2, y3, w2, contentHeight2 - 0.5F * f, ColorUtil.getColor(0, 0.1F), 4.0F * f, 7.0F * f, 1.0F);
                    Unnamed_Ddm.Inner_eb.blur(x2, y3, w2, contentHeight2, 1.0F, 4.0F * f, ColorUtil.replAlpha(ColorUtil.background(), 0.6F));
                    FontRegistry.sf_regular.drawCentered(text2, x + w / 2.0F, y - height2 / 2.0F - 9.0F * f, size2, GlassTheme.getTextColor());
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.intValue102 = 0;
        if (this.intValue101 != 0) {
            this.restoreItemSlot();
        }

        this.isKeyDown = false;
        if (this.intValue104 != 0) {
            this.restoreNamedSlot();
        }

        this.isKeyDown2 = false;
        super.onDisable();
    }

    @Subscribe
    public void onCooldownTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            for (Item item : ITEMS) {
                boolean isCoolingDown = mc.player.getItemCooldownManager().isCoolingDown(item.getDefaultStack());
                long[] along = this.map17.get(item);
                if (isCoolingDown) {
                    if (along == null) {
                        this.map17.put(item, new long[]{mc.world.getTime(), -1L});
                    } else if (along[1] < 0L) {
                        float cooldownProgress = mc.player.getItemCooldownManager().getCooldownProgress(item.getDefaultStack(), 0.0F);
                        long i = mc.world.getTime() - along[0];
                        if (i > 0L && cooldownProgress > 0.0F && cooldownProgress < 1.0F) {
                            long j = (long)Math.round((float)i / (1.0F - cooldownProgress));
                            if (j > 0L) {
                                along[1] = j;
                            }
                        }
                    }
                } else if (along != null) {
                    this.map17.remove(item);
                }
            }
        }
    }
}
