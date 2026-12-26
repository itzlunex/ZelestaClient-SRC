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
    private boolean flag = false;
    private int intValue = -1;
    private int intValue2 = -1;
    private int intValue3 = 0;
    private final SimpleTimer simpleTimer = new SimpleTimer();
    private int intValue4 = -1;
    private int intValue5 = 0;
    private final SimpleTimer simpleTimer2 = new SimpleTimer();
    private boolean flag2 = false;
    private int intValue6 = -1;
    private int intValue7 = -1;
    private int intValue8 = 0;
    private final SimpleTimer simpleTimer3 = new SimpleTimer();
    private int intValue9 = -1;
    private Item item = null;
    private String text = null;
    private final Map<Item, long[]> map = new ConcurrentHashMap<>();
    private static final int INT_VALUE = 20;
    private static final int INT_VALUE_2 = 24;
    private static final int INT_VALUE_3 = 24;
    private static final int INT_VALUE_4 = 1;
    private static final float FLOAT_VALUE = 4.0F;
    private static final float FLOAT_VALUE_2 = 3.0F;
    private static final float FLOAT_VALUE_3 = 5.0F;
    private final Map<Item, EasedAnimation> map2 = new HashMap<>();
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
    public void onKey(KeyEvent var1) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            this.priv_igl(var1.getKey());
        }
    }

    private void priv_igl(int var1) {
        if (var1 == this.friend.get() && var1 != -1) {
            this.priv_egl();
        }

        if (var1 != -1 && this.intValue5 == 0 && this.intValue6 == -1) {
            Item itemx = null;
            if (var1 == this.perka.get()) {
                itemx = Items.ENDER_PEARL;
            }

            if (this.type.is("FunTime")) {
                if (var1 == this.sugarKey.get()) {
                    itemx = Items.SUGAR;
                } else if (var1 == this.eyeKey.get()) {
                    itemx = Items.ENDER_EYE;
                } else if (var1 == this.snowKey.get()) {
                    itemx = Items.SNOWBALL;
                } else if (var1 == this.plastKey.get()) {
                    itemx = Items.DRIED_KELP;
                } else if (var1 == this.trapKey.get()) {
                    itemx = Items.NETHERITE_SCRAP;
                } else if (var1 == this.windKey.get()) {
                    itemx = Items.WIND_CHARGE;
                } else if (var1 == this.bojAurakey.get()) {
                    itemx = Items.PHANTOM_MEMBRANE;
                }

                if (var1 == this.keyHilka.get()) {
                    RotationComponent.update(
                        new Rotation(mc.player.getYaw() + MathHelper2.randomValue(-3.0F, 3.0F), 80.0F + MathHelper2.randomValue(2.0F, 8.0F)),
                        360.0F,
                        360.0F,
                        2,
                        200
                    );
                    this.priv_ggl("Holy Water");
                    return;
                }

                if (var1 == this.keySerka.get()) {
                    this.priv_ggl("Radiation Potion");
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
                    this.priv_ggl("Paladin Potion");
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
                    this.priv_ggl("Assassin Potion");
                    return;
                }

                if (var1 == this.sleepKey.get()) {
                    this.priv_ggl("Sedative");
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
                    this.priv_ggl("Rage Potion");
                    return;
                }

                if (itemx != null) {
                    this.priv_ogl(itemx);
                }
            } else if (this.type.is("HolyWorld")) {
                if (var1 == this.holyStunKey.get()) {
                    itemx = Items.NETHER_STAR;
                } else if (var1 == this.holyTrapKey.get()) {
                    itemx = Items.POPPED_CHORUS_FRUIT;
                } else if (var1 == this.holyExplosiveTrapKey.get()) {
                    itemx = Items.PRISMARINE_SHARD;
                } else if (var1 == this.holyExplosiveKey.get()) {
                    itemx = Items.FIRE_CHARGE;
                } else if (var1 == this.holySnowKey.get()) {
                    itemx = Items.SNOWBALL;
                }

                if (itemx != null) {
                    this.priv_ogl(itemx);
                }
            }
        }
    }

    private void priv_sgl(boolean var1) {
        KeyBinding[] akeybinding = new KeyBinding[]{
            mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey
        };

        for (KeyBinding keybinding : akeybinding) {
            boolean flagx = false;
            if (var1) {
                Key key = InputUtil.fromTranslationKey(keybinding.getBoundKeyTranslationKey());
                if (key.getCategory() == InputUtil.Type.MOUSE) {
                    flagx = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), key.getCode()) == 1;
                } else if (key.getCode() > 0) {
                    flagx = InputUtil.isKeyPressed(mc.getWindow(), key.getCode());
                }
            }

            keybinding.setPressed(flagx);
        }
    }

    private void priv_ugl() {
        if (mc.player != null && mc.interactionManager != null && mc.currentScreen == null) {
            int i = this.expKey.get();
            if (i == -1) {
                if (this.intValue3 != 0) {
                    this.priv_vgl();
                }

                this.flag = false;
            } else {
                boolean flagx = priv_xgl(i);
                if (!this.flag && flagx && this.intValue5 == 0 && this.intValue3 == 0) {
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
                        this.intValue = j;
                        this.intValue2 = mc.player.getInventory().getSelectedSlot();
                        this.intValue3 = 1;
                        this.simpleTimer.reset();
                    }
                }

                this.flag = flagx;
                if (this.intValue3 == 2 && !flagx) {
                    this.intValue3 = 3;
                    this.simpleTimer.reset();
                }

                switch (this.intValue3) {
                    case 1:
                        if (this.intValue >= 9) {
                            this.priv_sgl(false);
                        }

                        if (this.simpleTimer.hasTimePassed(50L)) {
                            if (this.intValue < 9) {
                                mc.player.getInventory().setSelectedSlot(this.intValue);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                this.priv_sgl(true);
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue, this.intValue2, SlotActionType.SWAP, mc.player);
                            }

                            this.intValue3 = 2;
                        }
                        break;
                    case 2:
                        mc.options.useKey.setPressed(true);
                        RotationComponent.update(new Rotation(FreeLookComponent.freeYaw, 90.0F), 90.0F, 90.0F, 2, 25);
                        break;
                    case 3:
                        mc.options.useKey.setPressed(false);
                        if (this.intValue >= 9) {
                            this.priv_sgl(false);
                        }

                        if (this.simpleTimer.hasTimePassed(50L)) {
                            if (this.intValue < 9) {
                                mc.player.getInventory().setSelectedSlot(this.intValue2);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue, this.intValue2, SlotActionType.SWAP, mc.player);
                                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                                mc.player.closeHandledScreen();
                                this.priv_sgl(true);
                            }

                            this.intValue = -1;
                            this.intValue3 = 0;
                        }
                }
            }
        }
    }

    private void priv_egl() {
        if (AttackAura.target == null) {
            HitResult hitresult = mc.crosshairTarget;
            if (hitresult != null
                && hitresult.getType() == Type.ENTITY
                && ((EntityHitResult)hitresult).getEntity() instanceof PlayerEntity playerentity) {
                String s = playerentity.getName().getString();
                if (!Client.get().friendManager().isFriend(s)) {
                    Client.get().friendManager().add(s);
                } else {
                    Client.get().friendManager().remove(s);
                }
            }
        }
    }

    private void priv_vgl() {
        if (mc.player != null && this.intValue != -1) {
            if (this.intValue < 9) {
                mc.player.getInventory().setSelectedSlot(this.intValue2);
                mc.interactionManager.syncSelectedSlot();
            } else {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.intValue, this.intValue2, SlotActionType.SWAP, mc.player);
                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                mc.player.closeHandledScreen();
            }

            this.priv_sgl(true);
        }

        this.intValue = -1;
        this.intValue3 = 0;
    }

    private static boolean priv_xgl(int var0) {
        if (var0 >= 0 && mc.getWindow() != null) {
            return var0 <= 7 ? GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), var0) == 1 : InputUtil.isKeyPressed(mc.getWindow(), var0);
        } else {
            return false;
        }
    }

    private void priv_ggl(String var1) {
        if (mc.player != null) {
            this.item = null;
            this.text = var1.toLowerCase();
            this.priv_fgl();
        }
    }

    private void priv_bbgl() {
        if (mc.player != null && this.intValue6 != -1) {
            if (this.intValue6 < 9) {
                mc.player.getInventory().setSelectedSlot(this.intValue7);
                mc.interactionManager.syncSelectedSlot();
            } else {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.intValue6, this.intValue7, SlotActionType.SWAP, mc.player);
                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                mc.player.closeHandledScreen();
            }

            this.priv_sgl(true);
        }

        this.intValue6 = -1;
        this.intValue8 = 0;
    }

    private void priv_ogl(Item var1) {
        if (mc.player != null) {
            this.text = null;
            this.item = var1;
            this.priv_fgl();
        }
    }

    private void priv_fgl() {
        this.intValue9 = -1;

        for (int i = 0; i < 36; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (!itemstack.isEmpty()) {
                if (this.text != null) {
                    String s = itemstack.getName().getString().toLowerCase();
                    if (s.contains(this.text)) {
                        this.intValue9 = i;
                        break;
                    }
                } else if (this.item != null && itemstack.getItem() == this.item) {
                    this.intValue9 = i;
                    break;
                }
            }
        }

        if (this.intValue9 == -1) {
            String s1 = this.text != null ? this.text : this.item.getName().getString();
            mc.player.sendMessage(Text.literal("Item [" + s1 + "] not found!").formatted(Formatting.RED), true);
        } else {
            this.intValue4 = mc.player.getInventory().getSelectedSlot();
            this.simpleTimer2.reset();
            this.intValue5 = 1;
        }
    }

    private List<Integer> priv_lgl(BindSetting[] var1) {
        ArrayList arraylist = new ArrayList();

        for (int i = 0; i < var1.length; i++) {
            if (var1[i].get() != -1) {
                arraylist.add(i);
            }
        }

        return arraylist;
    }

    private BindSetting[] priv_pgl() {
        return this.type.is("HolyWorld")
            ? new BindSetting[]{
                this.perka, this.holyStunKey, this.holyTrapKey, this.holyExplosiveTrapKey, this.holyExplosiveKey, this.holySnowKey, this.chorusKey
            }
            : new BindSetting[]{
                this.perka, this.eyeKey, this.sugarKey, this.snowKey, this.plastKey, this.trapKey, this.windKey, this.bojAurakey, this.chorusKey
            };
    }

    private void priv_aagl() {
        if (mc.player != null && mc.interactionManager != null && mc.currentScreen == null) {
            int i = this.chorusKey.get();
            if (i == -1) {
                if (this.intValue8 != 0) {
                    this.priv_bbgl();
                }

                this.flag2 = false;
            } else {
                boolean flagx = priv_xgl(i);
                if (!this.flag2 && flagx && this.intValue5 == 0 && this.intValue8 == 0) {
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
                        this.intValue6 = j;
                        this.intValue7 = mc.player.getInventory().getSelectedSlot();
                        this.intValue8 = 1;
                        this.simpleTimer3.reset();
                    }
                }

                this.flag2 = flagx;
                if (this.intValue8 == 2 && !flagx) {
                    this.intValue8 = 3;
                    this.simpleTimer3.reset();
                }

                switch (this.intValue8) {
                    case 1:
                        if (this.intValue6 >= 9) {
                            this.priv_sgl(false);
                        }

                        if (this.simpleTimer3.hasTimePassed(50L)) {
                            if (this.intValue6 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.intValue6);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                this.priv_sgl(true);
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue6, this.intValue7, SlotActionType.SWAP, mc.player);
                            }

                            this.intValue8 = 2;
                        }
                        break;
                    case 2:
                        mc.options.useKey.setPressed(true);
                        break;
                    case 3:
                        mc.options.useKey.setPressed(false);
                        if (this.intValue6 >= 9) {
                            this.priv_sgl(false);
                        }

                        if (this.simpleTimer3.hasTimePassed(50L)) {
                            if (this.intValue6 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.intValue7);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue6, this.intValue7, SlotActionType.SWAP, mc.player);
                                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                                mc.player.closeHandledScreen();
                                this.priv_sgl(true);
                            }

                            this.intValue6 = -1;
                            this.intValue8 = 0;
                        }
                }
            }
        }
    }

    private int priv_ygl(Item var1) {
        if (mc.player == null) {
            return 0;
        } else {
            int i = 0;

            for (int j = 0; j < 36; j++) {
                ItemStack itemstack = mc.player.getInventory().getStack(j);
                if (itemstack.getItem() == var1) {
                    i += itemstack.getCount();
                }
            }

            return i;
        }
    }

    private float priv_mgl(int var1) {
        return FontRegistry.sf_regular.getWidth(Keyboard.keyName(var1), 5.0F) + 8.0F;
    }

    private Item[] priv_wgl() {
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
        BindSetting[] abindsetting = this.priv_pgl();
        List<Integer> list = this.priv_lgl(abindsetting);
        if (list.isEmpty()) {
            return new Vector2f(0.0F, 0.0F);
        } else {
            float f = 1.0F;
            float[] afloat = this.priv_ngl(list, abindsetting);
            float f1 = 24.0F * f;
            float f2 = 24.0F * f;
            float f3 = 1.0F * f;
            float f4 = 0.0F;

            for (int i = 0; i < list.size(); i++) {
                float f5 = this.priv_mgl(abindsetting[list.get(i)].get()) * f;
                float f6 = afloat[i] * f;
                f4 = Math.max(f4, f6 + Math.max(f1, f1 / 2.0F + f5 / 2.0F));
            }

            int j = (list.size() + 20 - 1) / 20;
            return new Vector2f(f4, (float)j * f2 + (float)(j - 1) * f3);
        }
    }

    @Subscribe
    public void onUpdate2(UpdateEvent var1) {
        if (mc.player != null && mc.interactionManager != null) {
            this.priv_aagl();
            this.priv_ugl();
            if (this.intValue5 != 0) {
                this.priv_sgl(false);
                AttackAura.stoptick = 3;
                if (this.simpleTimer2.hasTimePassed(50L)) {
                    this.simpleTimer2.reset();
                    switch (this.intValue5) {
                        case 1:
                            RotationComponent.update(
                                new Rotation(mc.gameRenderer.getCamera().getYaw(), mc.gameRenderer.getCamera().getPitch()),
                                MathHelper2.randomLerp(400.0F, 900.0F),
                                MathHelper2.randomLerp(400.0F, 900.0F),
                                (int)MathHelper2.randomLerp(4.0F, 7.0F),
                                100
                            );
                            if (this.intValue9 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.intValue9);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue9, this.intValue4, SlotActionType.SWAP, mc.player);
                            }

                            this.intValue5 = 2;
                            break;
                        case 2:
                            InventoryUtil.interactItem(Hand.MAIN_HAND);
                            this.intValue5 = 3;
                            break;
                        case 3:
                            if (this.intValue9 < 9) {
                                mc.player.getInventory().setSelectedSlot(this.intValue4);
                                mc.interactionManager.syncSelectedSlot();
                            } else {
                                mc.interactionManager
                                    .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue9, this.intValue4, SlotActionType.SWAP, mc.player);
                            }

                            this.intValue5 = 4;
                            break;
                        case 4:
                            if (this.intValue9 >= 9) {
                                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                                mc.player.closeHandledScreen();
                            }

                            this.priv_sgl(true);
                            this.intValue5 = 0;
                            this.item = null;
                            this.text = null;
                    }
                }
            }
        }
    }

    private float[] priv_ngl(List<Integer> var1, BindSetting[] var2) {
        float[] afloat = new float[var1.size()];
        float f = 0.0F;

        for (int i = 0; i < var1.size(); i++) {
            if (i % 20 == 0) {
                f = 0.0F;
            } else {
                float f1 = this.priv_mgl(var2[var1.get(i - 1)].get());
                float f2 = this.priv_mgl(var2[var1.get(i)].get());
                f += Math.max(24.0F, (f1 + f2) / 2.0F) + 1.0F;
            }

            afloat[i] = f;
        }

        return afloat;
    }

    public void renderHud(DrawContext var1, float var2, float var3) {
        if (mc.player != null && mc.world != null) {
            BindSetting[] abindsetting = this.priv_pgl();
            Item[] aitem = this.priv_wgl();
            List list = this.priv_lgl(abindsetting);
            if (!list.isEmpty()) {
                float f = 1.0F;
                float f1 = 20.0F * f;
                float f2 = 20.0F * f;
                float f3 = 0.0F * f;
                float f4 = 1.0F * f;
                float[] afloat = this.priv_ngl(list, abindsetting);

                for (int i = 0; i < list.size(); i++) {
                    int j = (Integer)list.get(i);
                    int k = abindsetting[j].get();
                    Item itemx = aitem[j];
                    int l = i / 20;
                    float f5 = var2 + afloat[i] * f;
                    float f6 = var3 + (float)l * (f2 + f3 + f4);
                    Unnamed_Ddm.Inner_fn.glow(f5, f6, f1, f2 - 0.5F * f, ColorUtil.getColor(0, 0.1F), 5.0F * f, 12.0F * f, 1.0F);
                    Unnamed_Ddm.Inner_eb.blur(f5, f6, f1, f2, 1.0F, 5.0F * f, ColorUtil.replAlpha(ColorUtil.background(), 0.6F));
                    EasedAnimation easedanimation = this.map2.computeIfAbsent(itemx, var0 -> new EasedAnimation());
                    easedanimation.update();
                    easedanimation.run((double)mc.player.getItemCooldownManager().getCooldownProgress(itemx.getDefaultStack(), 0.0F), 0.12F, Easings.LINEAR);
                    float f7 = MathHelper2.clamp(easedanimation.get(), 0.0F, 1.0F);
                    if (f7 > 0.001F) {
                        float f8 = f2 * f7;
                        float f9 = 5.0F * f * MathHelper2.clamp((f7 - 0.85F) / 0.15F, 0.0F, 1.0F);
                        Unnamed_Ddm.Inner_fn.rect(f5, f6 + f2 - f8, f1, f8, ColorUtil.getColor(80, 10, 10, 0.7F), f9, f9, 5.0F * f, 5.0F * f);
                    }

                    float f22 = 2.0F;
                    float f23 = (float)mc.getWindow().getScaleFactor();
                    float f10 = f22 / f23;
                    var1.getMatrices().pushMatrix();
                    var1.getMatrices().translate((f5 + f1 / 2.0F) * f10, (f6 + f2 / 2.0F - 1.0F * f) * f10);
                    var1.getMatrices().scale(f10 * 0.5F * f, f10 * 0.5F * f);
                    var1.drawItem(new ItemStack(itemx), -8, -9);
                    var1.getMatrices().popMatrix();
                    String s = "x" + this.priv_ygl(itemx);
                    float f11 = 5.0F * f;
                    float f12 = FontRegistry.sf_regular.getWidth(s, f11);
                    FontRegistry.sf_regular.draw(s, f5 + f1 - f12 - 3.0F * f, f6 + f2 - 8.0F * f, f11, GlassTheme.getTextColor());
                    float f13 = f6 + f2 + f4;
                    Unnamed_Ddm.Inner_fn.rect(f5, f13, f1, f3, -870835936, 2.0F * f);
                    boolean flagx = mc.player.getItemCooldownManager().isCoolingDown(itemx.getDefaultStack());
                    float f14 = 0.0F;
                    float f15 = 0.0F;
                    if (flagx) {
                        long[] along = this.map.get(itemx);
                        if (along != null && along[1] > 0L) {
                            float f16 = mc.player.getItemCooldownManager().getCooldownProgress(itemx.getDefaultStack(), 0.0F);
                            f15 = (float)along[1] / 20.0F;
                            f14 = f16 * f15;
                        }
                    }

                    String s1 = Keyboard.keyName(k);
                    float f24 = 5.0F * f;
                    float f17 = FontRegistry.sf_regular.getHeight(f24);
                    float f18 = this.priv_mgl(k) * f;
                    float f19 = f17 + 6.0F * f;
                    float f20 = f5 - f18 / 2.0F + f1 / 2.0F;
                    float f21 = f6 - f19 / 2.0F - 9.0F * f;
                    Unnamed_Ddm.Inner_fn.glow(f20, f21, f18, f19 - 0.5F * f, ColorUtil.getColor(0, 0.1F), 4.0F * f, 7.0F * f, 1.0F);
                    Unnamed_Ddm.Inner_eb.blur(f20, f21, f18, f19, 1.0F, 4.0F * f, ColorUtil.replAlpha(ColorUtil.background(), 0.6F));
                    FontRegistry.sf_regular.drawCentered(s1, f5 + f1 / 2.0F, f6 - f17 / 2.0F - 9.0F * f, f24, GlassTheme.getTextColor());
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.intValue5 = 0;
        if (this.intValue3 != 0) {
            this.priv_vgl();
        }

        this.flag = false;
        if (this.intValue8 != 0) {
            this.priv_bbgl();
        }

        this.flag2 = false;
        super.onDisable();
    }

    @Subscribe
    public void onCooldownTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            for (Item itemx : ITEMS) {
                boolean flagx = mc.player.getItemCooldownManager().isCoolingDown(itemx.getDefaultStack());
                long[] along = this.map.get(itemx);
                if (flagx) {
                    if (along == null) {
                        this.map.put(itemx, new long[]{mc.world.getTime(), -1L});
                    } else if (along[1] < 0L) {
                        float f = mc.player.getItemCooldownManager().getCooldownProgress(itemx.getDefaultStack(), 0.0F);
                        long i = mc.world.getTime() - along[0];
                        if (i > 0L && f > 0.0F && f < 1.0F) {
                            long j = (long)Math.round((float)i / (1.0F - f));
                            if (j > 0L) {
                                along[1] = j;
                            }
                        }
                    }
                } else if (along != null) {
                    this.map.remove(itemx);
                }
            }
        }
    }
}
