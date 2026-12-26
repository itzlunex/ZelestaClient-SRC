package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Atlases;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.math.MathHelper;
import net.minecraft.text.MutableText;
import net.minecraft.text.TextColor;
import net.minecraft.util.math.random.Random;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.DataComponentTypes;
import org.joml.Vector4d;
import zelesta.engine.Client;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.Paint;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.utils.NameProtect;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.PresenceManager;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.screen.GlassUi;
import zelesta.topka.other.screen.clickgui.GuiIcons;
import zelesta.topka.other.utils.combat.EnchantmentTracker;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.other.ServerUtil;
import zelesta.topka.other.utils.player.TeamUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.UiScale;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Name Tag",
    category = Category.RENDER,
    desc = "Detailed entity tags"
)
@Environment(EnvType.CLIENT)
public class NameTag extends Module {
    private static final Random RANDOM = Random.create();
    private static final float FLOAT_VALUE = 0.6F;
    public BooleanSetting player = new BooleanSetting(this, "Display players", true);
    public BooleanSetting zelestaBadges = new BooleanSetting(this, "Zelesta badges", true).setVisible(() -> this.player.getValue());
    public BooleanSetting anonymous = new BooleanSetting(this, "Anonymous", false).setVisible(() -> this.zelestaBadges.getValue());
    public BooleanSetting ignoreNaked = new BooleanSetting(this, "Ignore unarmored players", false).setVisible(() -> this.player.getValue());
    public BooleanSetting handItems = new BooleanSetting(this, "Held items", false).setVisible(() -> this.player.getValue());
    public BooleanSetting showHealth = new BooleanSetting(this, "Health", true).setVisible(() -> this.player.getValue());
    public ModeSetting hpMode = new ModeSetting(this, "HP style", "Number", "Bar", "Both").setVisible(() -> this.showHealth.getValue());
    public BooleanSetting showArmor = new BooleanSetting(this, "Armor", true).setVisible(() -> this.player.getValue());
    public BooleanSetting showEnchants = new BooleanSetting(this, "Enchants", true).setVisible(() -> this.showArmor.getValue() || this.handItems.getValue());
    public BooleanSetting showEffects = new BooleanSetting(this, "Effects", true).setVisible(() -> this.player.getValue());
    public BooleanSetting showDistance = new BooleanSetting(this, "Distance", false).setVisible(() -> this.player.getValue());
    public BooleanSetting showPing = new BooleanSetting(this, "Ping", false).setVisible(() -> this.player.getValue());
    public BooleanSetting selfTag = new BooleanSetting(this, "Self tag", true).setVisible(() -> this.player.getValue());
    public BooleanSetting mobs = new BooleanSetting(this, "Display mobs", true);
    public BooleanSetting items = new BooleanSetting(this, "Display items", true);
    public BooleanSetting shulkerContents = new BooleanSetting(this, "Shulker contents", false).setVisible(() -> this.items.getValue());
    public NumberSetting scale = new NumberSetting(this, "Scale", 1.0F, 0.5F, 2.0F, 0.05F);
    public ColorSetting friendColor = new ColorSetting(this, "Friend color", -13577896);
    public ModeSetting teammates = new ModeSetting(this, "Teammates", "Normal", "Team color", "Hide").setVisible(() -> this.player.getValue());
    public ColorSetting teammateColor = new ColorSetting(this, "Teammate color", -13395457).setVisible(() -> this.teammates.is("Team color"));
    public BooleanSetting fill = new BooleanSetting(this, "Fill", true);
    public BooleanSetting predictHealth = new BooleanSetting(this, "Predict health", true).setVisible(() -> this.showHealth.getValue());
    private final List<Entity> list = new ArrayList<>();
    private final EnchantmentTracker enchantmentTracker = new EnchantmentTracker();
    private final WeakHashMap<PlayerEntity, Float> weakHashMap = new WeakHashMap<>();
    private final WeakHashMap<ItemStack, Optional<Sprite>> weakHashMap2 = new WeakHashMap<>();
    private int intValue;
    private static final int INT_VALUE = 64;
    private final float[] floatValues = new float[256];
    private int intValue2;
    private boolean flag;
    private static final Pattern PATTERN = Pattern.compile("\\d+(?:\\.\\d+)?");
    private static final Pattern PATTERN_2 = Pattern.compile("§#[0-9A-Fa-f]{6}|§.");
    private static final int INT_VALUE_2 = -10742;

    public static NameTag get() {
        return Modules.get(NameTag.class);
    }

    private boolean priv_jja(PlayerEntity var1) {
        return mc.player != null && var1 != mc.player && TeamUtil.isTeammate(mc.player, var1);
    }

    private void priv_kja(Entity var1, Vector4d var2, float var3, float var4) {
        float f = 3.0F * var4;
        float f1 = 6.0F * var4;
        float f2 = 16.0F * var4;
        float f3 = 2.0F * var4;
        float f4 = 8.0F * var4;
        float f5 = 6.0F * var4;
        float f6 = 4.5F * var4;
        float f7 = 4.0F * var4;
        float f8 = 4.5F * var4;
        float f9 = 7.0F * var4;
        float f10 = 0.8F * var4;
        float f11 = f6 + 0.5F * var4;
        Font font = FontRegistry.sf_bold;
        Font font1 = FontRegistry.sf_medium;
        boolean flagx = false;
        boolean flag1 = false;
        float f12 = 0.0F;
        float f13 = 0.0F;
        float f14 = 0.0F;
        float f15 = 0.0F;
        float f16 = 0.0F;
        String s1 = null;
        String s2 = null;
        int i = 0;
        String s3 = null;
        int j = 0;
        String s4 = null;
        List<ItemStack> listx = List.of();
        List object = List.of();
        List<StatusEffectInstance> object1 = List.of();
        ItemStack itemstack = ItemStack.EMPTY;
        String s;
        if (var1 instanceof PlayerEntity playerentity) {
            flagx = Client.get().friendManager().isFriend(playerentity.getName().getString());
            s = this.priv_gja(playerentity);
            flag1 = !flagx && this.teammates.is("Team color") && this.priv_jja(playerentity);
            if (flagx || flag1) {
                s = PATTERN_2.matcher(s).replaceAll("");
            }

            if (this.showHealth.getValue()) {
                float[] afloat = this.displayedHealth(playerentity);
                f12 = afloat[0];
                f13 = afloat[1];
                f14 = afloat[2];
            }

            int k1 = this.showPing.getValue() ? this.priv_fja(playerentity) : 0;
            if (k1 > 0) {
                s3 = k1 + "ms";
                j = this.priv_oja(k1);
            }

            if (this.showDistance.getValue() && playerentity != mc.player) {
                s4 = String.format("%.1fm", mc.player.distanceTo(playerentity));
            }

            listx = this.priv_zja(playerentity);
            object = new ArrayList();

            for (ItemStack itemstack1 : listx) {
                object.add(this.priv_sja(itemstack1));
            }

            if (this.showEffects.getValue()) {
                object1 = new ArrayList<>(playerentity.getStatusEffects());
            }
        } else if (var1 instanceof LivingEntity livingentity) {
            s = livingentity.getType().getName().getString();
            if (this.showHealth.getValue()) {
                float[] afloat1 = this.displayedHealth(livingentity);
                f12 = afloat1[0];
                f13 = afloat1[1];
                f14 = afloat1[2];
            }
        } else {
            if (!(var1 instanceof ItemEntity itementity)) {
                return;
            }

            ItemStack itemstack5 = itementity.getStack();
            itemstack = itemstack5;
            s = priv_aaja(itemstack5.getFormattedName()) + "§7 x§f" + itemstack5.getCount();
        }

        if (f14 > 0.0F) {
            float f48 = Math.max(f14, f12 + f13);
            f15 = MathHelper.clamp(f12 / f48, 0.0F, 1.0F);
            f16 = MathHelper.clamp(f13 / f48, 0.0F, 1.0F - f15);
            s1 = priv_nja(f12);
            i = priv_wja(f12 / f14);
            if (f13 > 0.05F) {
                s2 = "+" + priv_nja(f13);
            }
        }

        boolean flag4 = s1 != null && !this.hpMode.getValue().equals("Bar");
        boolean flag5 = s1 != null && !this.hpMode.getValue().equals("Number");
        float f49 = 3.0F * var4;
        float f50 = flag4 ? font.getWidth(s1, f5) : 0.0F;
        float f51 = flag4 && s2 != null ? font.getWidth(s2, f5) : 0.0F;
        float f17 = flag4 ? f50 + f49 * 2.0F + (s2 != null ? f51 + 2.0F * var4 : 0.0F) : 0.0F;
        float f18 = 0.0F;
        if (flag4) {
            f18 += f17 + f;
        }

        if (s3 != null) {
            f18 += font1.getWidth(s3, f5) + f;
        }

        if (s4 != null) {
            f18 += font1.getWidth(s4, f5) + f;
        }

        if (f18 > 0.0F) {
            f18 -= f;
        }

        int k = 0;
        boolean flag2 = false;

        for (int l = 0; l < listx.size(); l++) {
            ItemStack itemstack2 = listx.get(l);
            if (!itemstack2.isEmpty()) {
                flag2 = true;
            }

            k = Math.max(k, ((List)object.get(l)).size());
        }

        boolean flag6 = false;

        for (ItemStack itemstack3 : listx) {
            if (itemstack3.isDamageable() && itemstack3.isDamaged()) {
                flag6 = true;
            }
        }

        boolean var10000;
        label319: {
            if (this.zelestaBadges.getValue()
                && var1 instanceof PlayerEntity playerentity1
                && (playerentity1 == mc.player ? !this.anonymous.getValue() : PresenceManager.isOnline(playerentity1.getUuid()))) {
                var10000 = true;
                break label319;
            }

            var10000 = false;
        }

        boolean flag7 = var10000;
        float f52 = 2.0F * UiScale.get();
        int i1 = Math.max(1, Math.round(11.0F * var4 * f52));
        float f19 = (float)i1 / f52;
        float f20 = flag7 ? f19 + f : 0.0F;
        float f21 = font.getWidth(s, f4);
        float f22 = f20 + f21 + (f18 > 0.0F ? f * 2.0F + f10 + f18 : 0.0F);
        float f23 = f4 + f8 * 2.0F + (flag5 ? f3 + 1.5F * var4 : 0.0F);
        float f24 = f22 + f9 * 2.0F;
        float f25 = (float)MathUtil.centerX(var2);
        float f26 = (float)var2.y - 2.0F * var4 - this.priv_dja(var1, var2);
        float f27 = f25 - f24 / 2.0F;
        float f28 = f26 - f23;
        float f29 = flag2 && k > 0 ? (float)k * f11 + f : 0.0F;
        float f30 = flag2 ? f29 + f2 + (flag6 ? f3 + 0.3F * var4 : 0.0F) : 0.0F;
        float f31 = f28 - f - f30;
        float f32 = f25 - ((f2 + f) * (float)listx.size() - f) / 2.0F;
        float f33 = f31 + f29;
        float f34 = flag2 ? f31 - f : f28 - f;
        float f35 = f34 - f7 - 0.5F * var4 - f2;
        float f36 = f25 - ((f2 + f) * (float)object1.size() - f) / 2.0F;
        boolean flag3 = this.shulkerContents.getValue() && itemstack.contains(DataComponentTypes.CONTAINER);
        float f37 = (f2 + f) * (float)Math.max(listx.size(), object1.size());
        float f38 = Math.max(f24, f37) / 2.0F + f2;
        this.priv_hja(f25 - f38, Math.min(f28, Math.min(f31, f35)) - 2.0F * var4, f25 + f38, f28 + f23 + 2.0F * var4, flag3);

        for (int j1 = 0; j1 < listx.size(); j1++) {
            ItemStack itemstack4 = listx.get(j1);
            float f39 = f32 + (float)j1 * (f2 + f);
            if (!itemstack4.isEmpty()) {
                Sprite sprite = this.priv_rja(itemstack4);
                if (sprite != null) {
                    Render2D.drawSprite(sprite, f39, f33, f2, f2, ColorUtil.getColor(255), true);
                }

                if (itemstack4.isDamageable() && itemstack4.isDamaged()) {
                    float f40 = 1.0F - (float)itemstack4.getDamage() / (float)itemstack4.getMaxDamage();
                    float f41 = f33 + f2 + 0.3F * var4;
                    float f42 = f39 + 2.0F * var4;
                    float f43 = f2 - 4.0F * var4;
                    Unnamed_Ddm.Inner_fn.rect(f42, f41, f43, f3, priv_lja(), f3 / 2.0F);
                    Unnamed_Ddm.Inner_fn.rect(f42, f41, Math.max(f3, f43 * f40), f3, priv_wja(f40), f3 / 2.0F);
                }
            }
        }

        SpriteAtlasTexture spriteatlastexture = mc.getAtlasManager() != null ? mc.getAtlasManager().getAtlasTexture(Atlases.GUI) : null;

        for (StatusEffectInstance statuseffectinstance : object1) {
            Identifier identifier = InGameHud.getEffectTexture(statuseffectinstance.getEffectType());
            if (spriteatlastexture != null) {
                Sprite sprite1 = spriteatlastexture.getSprite(identifier);
                if (sprite1 != null) {
                    Render2D.drawSprite(sprite1, f36, f35, f2, f2, ColorUtil.getColor(255), true);
                }
            }

            f36 += f2 + f;
        }

        boolean flag8 = GlassUi.isGlass();
        if (this.fill.getValue()) {
            priv_yja(f27, f28, f24, f23, f1, var4);
        }

        float f53 = f28 + f8;
        if (flag7) {
            float f54 = (float)Math.round((f27 + f9) * f52) / f52;
            float f56 = (float)Math.round((f53 + (f4 - f19) / 2.0F) * f52) / f52;
            Draw.texture(GuiIcons.nametagLogo(i1), f54, f56, f19, f19, 1.0F, 0.0F, -1, true);
        }

        float f55 = f27 + f9 + f20;
        int l1 = flagx ? this.friendColor.getValue() : (flag1 ? this.teammateColor.getValue() : GlassUi.textBright(1.0F, flag8));
        font.draw(s, f55, f53, f4, l1);
        if (flag5) {
            float f57 = f27 + f9;
            float f60 = f24 - f9 * 2.0F;
            float f62 = f28 + f23 - f8 * 0.75F - f3;
            Unnamed_Ddm.Inner_fn.rect(f57, f62, f60, f3, priv_mja(), f3 / 2.0F);
            if (f15 > 0.0F) {
                Unnamed_Ddm.Inner_fn.rect(f57, f62, Math.max(f3, f60 * f15), f3, i, f3 / 2.0F);
            }

            if (f16 > 0.0F) {
                Unnamed_Ddm.Inner_fn.rect(f57 + f60 * f15, f62, Math.max(f3, f60 * f16), f3, -10742, f3 / 2.0F);
            }
        }

        if (f18 > 0.0F) {
            float f58 = f55 + f21 + f;
            Unnamed_Ddm.Inner_fn.rect(f58, f53 + var4, f10, f4 - 2.0F * var4, GlassUi.textSecondary(0.35F, flag8), f10 / 2.0F);
            f58 += f10 + f;
            float f61 = f53 + (f4 - f5) / 2.0F;
            if (flag4) {
                float f63 = f5 + 2.4F * var4;
                float f44 = f53 + (f4 - f63) / 2.0F;
                Unnamed_Ddm.Inner_fn.rect(f58, f44, f17, f63, ColorUtil.replAlpha(i, 0.16F), f63 / 2.0F);
                font.draw(s1, f58 + f49, f61, f5, i);
                if (s2 != null) {
                    font.draw(s2, f58 + f49 + f50 + 2.0F * var4, f61, f5, -10742);
                }

                f58 += f17 + f;
            }

            if (s3 != null) {
                font1.draw(s3, f58, f61, f5, j);
                f58 += font1.getWidth(s3, f5) + f;
            }

            if (s4 != null) {
                font1.draw(s4, f58, f61, f5, GlassUi.textSecondary(1.0F, flag8));
            }
        }

        if (flag2 && k > 0) {
            for (int i2 = 0; i2 < listx.size(); i2++) {
                List<NameTag.Data_iu> list1 = (List<NameTag.Data_iu>)object.get(i2);
                if (!list1.isEmpty()) {
                    float f64 = f32 + (float)i2 * (f2 + f);
                    float f65 = f31 + (float)(k - list1.size()) * f11;

                    for (NameTag.Data_iu nametag$data_iu : list1) {
                        float f45 = font1.getWidth(nametag$data_iu.text(), f6);
                        float f46 = f64 + f2 / 2.0F - f45 / 2.0F;
                        float f47 = f6 + 0.6F * var4;
                        Unnamed_Ddm.Inner_fn.rect(f46 - 1.5F * var4, f65 - 0.3F * var4, f45 + 3.0F * var4, f47, priv_lja(), f47 / 2.0F);
                        font1.draw(nametag$data_iu.text(), f46, f65, f6, nametag$data_iu.color());
                        f65 += f11;
                    }
                }
            }
        }

        for (int j2 = 0; j2 < listx.size(); j2++) {
            ItemStack itemstack6 = listx.get(j2);
            if (!itemstack6.isEmpty() && itemstack6.getCount() > 1) {
                String s5 = String.valueOf(itemstack6.getCount());
                float f66 = font1.getWidth(s5, f6 * 0.9F);
                font1.draw(s5, f32 + (float)j2 * (f2 + f) + f2 - f66, f33 + f2 - f6 * 0.9F, f6 * 0.9F, ColorUtil.getColor(255));
            }
        }

        float f59 = f25 - ((f2 + f) * (float)object1.size() - f) / 2.0F;

        for (StatusEffectInstance statuseffectinstance1 : object1) {
            int k2 = statuseffectinstance1.getAmplifier();
            String s6 = k2 > 0 ? this.priv_uja(k2 + 1) : "";
            if (!s6.isEmpty()) {
                font.draw(s6, f59 + 0.5F * var4, f35 + 0.5F * var4, f7 + var4, ColorUtil.getColor(255));
            }

            String s7 = this.priv_vja(statuseffectinstance1);
            float f67 = font1.getWidth(s7, f7);
            font1.draw(s7, f59 + f2 / 2.0F - f67 / 2.0F, f35 + f2 + 0.5F * var4, f7, ColorUtil.getColor(235, 0.85F));
            f59 += f2 + f;
        }

        if (flag3) {
            this.priv_qja(itemstack, f25, f28 + f23, var4);
            Client.get().render2D().flushAll();
            this.intValue2 = 0;
        }
    }

    private void priv_hja(float var1, float var2, float var3, float var4, boolean var5) {
        boolean flagx = var5 || !this.flag || this.intValue2 == 64;

        for (int i = 0; i < this.intValue2 && !flagx; i++) {
            int j = i * 4;
            flagx = var1 < this.floatValues[j + 2] && this.floatValues[j] < var3 && var2 < this.floatValues[j + 3] && this.floatValues[j + 1] < var4;
        }

        if (flagx) {
            Client.get().render2D().separateLayers();
            this.intValue2 = 0;
        }

        this.flag = true;
        int k = this.intValue2++ * 4;
        this.floatValues[k] = var1;
        this.floatValues[k + 1] = var2;
        this.floatValues[k + 2] = var3;
        this.floatValues[k + 3] = var4;
    }

    private String priv_gja(PlayerEntity var1) {
        NameProtect nameprotect = Client.get().moduleManager().get(NameProtect.class);
        boolean flagx = nameprotect.isEnabled() && nameprotect.friends.getValue() && Client.get().friendManager().isFriend(var1.getNameForScoreboard());
        String s = flagx ? "Friend" : priv_aaja(var1.getDisplayName()).replace("⚡", "");
        return NameProtect.apply(s);
    }

    private int priv_fja(PlayerEntity var1) {
        if (mc.getNetworkHandler() == null) {
            return 0;
        } else {
            PlayerListEntry playerlistentry = mc.getNetworkHandler().getPlayerListEntry(var1.getUuid());
            return playerlistentry == null ? 0 : playerlistentry.getLatency();
        }
    }

    private int priv_oja(int var1) {
        return var1 < 80 ? Paint.positive : (var1 < 150 ? Paint.warning : Paint.danger);
    }

    private String priv_vja(StatusEffectInstance var1) {
        if (var1.isInfinite()) {
            return "**:**";
        } else {
            int i = var1.getDuration() / 20;
            return String.format("%d:%02d", i / 60, i % 60);
        }
    }

    private Sprite priv_rja(ItemStack var1) {
        return var1 != null && !var1.isEmpty() && mc.world != null ? this.weakHashMap2.computeIfAbsent(var1, var0 -> {
            try {
                ItemRenderState itemrenderstate = new ItemRenderState();
                mc.getItemModelManager().clearAndUpdate(itemrenderstate, var0, ItemDisplayContext.GUI, mc.world, null, 0);
                return Optional.ofNullable(itemrenderstate.getParticleSprite(RANDOM));
            } catch (Exception var2) {
                return Optional.empty();
            }
        }).orElse(null) : null;
    }

    private String priv_xja(RegistryEntry<Enchantment> var1) {
        String s = var1.getIdAsString();
        int i = s.indexOf(58);
        return i >= 0 ? s.substring(i + 1) : s;
    }

    private List<NameTag.Data_iu> priv_sja(ItemStack var1) {
        if (this.showEnchants.getValue() && var1 != null && !var1.isEmpty()) {
            ItemEnchantmentsComponent itemenchantmentscomponent = var1.getEnchantments();
            if (itemenchantmentscomponent.isEmpty()) {
                return List.of();
            } else {
                ArrayList arraylist = new ArrayList();

                for (RegistryEntry registryentry : itemenchantmentscomponent.getEnchantments()) {
                    if (arraylist.size() >= 3) {
                        break;
                    }

                    int i = itemenchantmentscomponent.getLevel(registryentry);
                    String s = this.priv_xja(registryentry);
                    String s1 = this.priv_ija(s);
                    String s2 = i > 1 ? s1 + " " + this.priv_uja(i) : s1;
                    int j = s.contains("curse")
                        ? ColorUtil.getColor(255, 70, 70)
                        : (this.priv_eja(s) ? ColorUtil.getColor(255, 215, 0) : ColorUtil.getColor(255));
                    arraylist.add(new NameTag.Data_iu(s2, j));
                }

                return arraylist;
            }
        } else {
            return List.of();
        }
    }

    private static String priv_nja(float var0) {
        float f = (float)Math.round(var0 * 2.0F) / 2.0F;
        return f == (float)((int)f) ? String.valueOf((int)f) : String.format("%.1f", f);
    }

    private static int priv_wja(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        return var0 < 0.5F ? HudColors.lerp(Paint.danger, Paint.warning, var0 * 2.0F) : HudColors.lerp(Paint.warning, Paint.positive, (var0 - 0.5F) * 2.0F);
    }

    private static void priv_yja(float var0, float var1, float var2, float var3, float var4, float var5) {
        int i = ColorUtil.client();
        int j;
        int k;
        if (GlassUi.isBlack()) {
            j = ColorUtil.getColor(0, 0, 0, 0.86F);
            k = ColorUtil.getColor(28, 28, 32, 1.0F);
        } else if (GlassUi.isMirageGlass()) {
            j = ColorUtil.getColor(10, 12, 18, 0.5F);
            k = ColorUtil.replAlpha(i, 0.38F);
        } else if (GlassUi.isTintGlass()) {
            j = ColorUtil.overCol(ColorUtil.getColor(8, 8, 10, 0.62F), ColorUtil.replAlpha(i, 0.62F), 0.22F);
            k = ColorUtil.replAlpha(i, 0.55F);
        } else {
            j = ColorUtil.getColor(16, 16, 19, 0.7F);
            k = ColorUtil.getColor(255, 0.09F);
        }

        Draw.rect(var0, var1, var2, var3, j, var4);
        if (GlassUi.isGlass()) {
            int l = ColorUtil.getColor(255, 0.05F);
            int i1 = ColorUtil.getColor(0, 0.0F);
            Draw.gradientRect(var0, var1, var2, var3, new int[]{l, l, i1, i1}, var4);
        }

        if (!GlassUi.isGlass() || GlassUi.hasGlassOutline()) {
            Draw.outline(var0, var1, var2, var3, 0.6F * var5, k, var4);
        }
    }

    private static String priv_aaja(Text var0) {
        StringBuilder stringbuilder = new StringBuilder();
        var0.visit((var1x, var2) -> {
            TextColor textcolor = var1x.getColor();
            if (textcolor != null) {
                stringbuilder.append("§#").append(String.format("%06X", textcolor.getRgb()));
            }

            stringbuilder.append(var2);
            return Optional.empty();
        }, Style.EMPTY);
        return stringbuilder.toString();
    }

    private static int priv_lja() {
        return ColorUtil.getColor(8, 8, 10, 0.55F);
    }

    private String priv_uja(int var1) {
        return switch (var1) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            default -> String.valueOf(var1);
        };
    }

    private String priv_ija(String var1) {
        return switch (var1) {
            case "sharpness" -> "Sharp";
            case "smite" -> "Smite";
            case "bane_of_arthropods" -> "BoA";
            case "knockback" -> "KB";
            case "fire_aspect" -> "FA";
            case "looting" -> "Loot";
            case "sweeping_edge", "sweeping" -> "Sweep";
            case "efficiency" -> "Eff";
            case "silk_touch" -> "Silk";
            case "fortune" -> "Fort";
            case "power" -> "Pow";
            case "punch" -> "Punch";
            case "flame" -> "Flame";
            case "infinity" -> "Inf";
            case "protection" -> "Prot";
            case "fire_protection" -> "FProt";
            case "blast_protection" -> "BProt";
            case "projectile_protection" -> "PProt";
            case "feather_falling" -> "FF";
            case "thorns" -> "Thorns";
            case "depth_strider" -> "DS";
            case "frost_walker" -> "FW";
            case "respiration" -> "Resp";
            case "aqua_affinity" -> "AA";
            case "mending" -> "Mend";
            case "unbreaking" -> "Unbr";
            case "curse_of_binding" -> "CoB";
            case "curse_of_vanishing" -> "CoV";
            case "channeling" -> "Chan";
            case "impaling" -> "Imp";
            case "loyalty" -> "Loyal";
            case "riptide" -> "Rip";
            case "multishot" -> "Multi";
            case "piercing" -> "Pierce";
            case "quick_charge" -> "QC";
            case "soul_speed" -> "SS";
            case "swift_sneak" -> "Sneak";
            default -> var1.length() > 6 ? var1.substring(0, 6) : var1;
        };
    }

    private static int priv_mja() {
        return 452984831;
    }

    private boolean priv_eja(String var1) {
        return var1.equals("mending")
            || var1.equals("silk_touch")
            || var1.equals("infinity")
            || var1.equals("flame")
            || var1.equals("channeling")
            || var1.equals("multishot");
    }

    private float priv_dja(Entity var1, Vector4d var2) {
        Hats hats = Hats.get();
        if (var1 instanceof PlayerEntity playerentity && hats.appliesTo(playerentity)) {
            float f = (float)(var2.w - var2.y) / var1.getHeight();
            return hats.topExtension() * f;
        }

        return 0.0F;
    }

    private List<ItemStack> priv_zja(PlayerEntity var1) {
        ArrayList arraylist = new ArrayList();
        if (this.showArmor.getValue()) {
            arraylist.add(var1.getEquippedStack(EquipmentSlot.HEAD));
            arraylist.add(var1.getEquippedStack(EquipmentSlot.CHEST));
            arraylist.add(var1.getEquippedStack(EquipmentSlot.LEGS));
            arraylist.add(var1.getEquippedStack(EquipmentSlot.FEET));
        }

        if (this.handItems.getValue()) {
            arraylist.add(var1.getMainHandStack());
            arraylist.add(var1.getOffHandStack());
        }

        return arraylist;
    }

    private Float priv_pja(PlayerEntity var1) {
        ScoreboardObjective scoreboardobjective = mc.world == null ? null : mc.world.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
        if (scoreboardobjective == null) {
            return null;
        } else {
            ReadableScoreboardScore readablescoreboardscore = mc.world.getScoreboard().getScore(var1, scoreboardobjective);
            if (readablescoreboardscore == null) {
                return null;
            } else {
                MutableText mutabletext = ReadableScoreboardScore.getFormattedScore(readablescoreboardscore, scoreboardobjective.getNumberFormatOr(StyledNumberFormat.EMPTY));
                Matcher matcher = PATTERN.matcher(mutabletext.getString());
                return matcher.find() ? Float.parseFloat(matcher.group()) : null;
            }
        }
    }

    public static boolean hasArmor(PlayerEntity var0) {
        return !var0.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
            || !var0.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
            || !var0.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
            || !var0.getEquippedStack(EquipmentSlot.FEET).isEmpty();
    }

    public float[] displayedHealth(LivingEntity var1) {
        float f = Math.max(1.0F, var1.getMaxHealth());
        if (ServerUtil.isCopyTime()) {
            return new float[]{var1.getHealth(), 0.0F, f};
        } else {
            if (var1 instanceof PlayerEntity playerentity && playerentity != mc.player) {
                Float f1 = this.priv_pja(playerentity);
                if (f1 != null) {
                    float f2 = this.weakHashMap.merge(playerentity, Float.valueOf(Math.max(f1, f)), Math::max);
                    return new float[]{Math.max(f1, 0.0F), var1.getAbsorptionAmount(), f2};
                }

                float[] afloat = this.predictHealth.getValue() ? this.enchantmentTracker.get(playerentity) : null;
                if (afloat != null) {
                    return new float[]{afloat[0], afloat[1], f};
                }
            }

            return new float[]{MathHelper.clamp(var1.getHealth(), 0.0F, f), var1.getAbsorptionAmount(), f};
        }
    }

    private void priv_qja(ItemStack var1, float var2, float var3, float var4) {
        ContainerComponent containercomponent = (ContainerComponent)var1.get(DataComponentTypes.CONTAINER);
        if (containercomponent != null) {
            List<ItemStack> listx = containercomponent.stream().toList();
            boolean flagx = false;

            for (ItemStack itemstack : listx) {
                if (!itemstack.isEmpty()) {
                    flagx = true;
                    break;
                }
            }

            if (flagx) {
                float f4 = 2.0F * var4;
                float f5 = 11.0F * var4;
                byte b0 = 9;
                int i = (listx.size() + b0 - 1) / b0;
                float f = (float)b0 * f5 + (float)(b0 - 1) * f4 + 6.0F * var4;
                float f1 = (float)i * f5 + (float)(i - 1) * f4 + 6.0F * var4;
                float f2 = var2 - f / 2.0F;
                float f3 = var3 + 3.0F * var4;
                if (this.fill.getValue()) {
                    priv_yja(f2, f3, f, f1, 6.0F * var4, var4);
                }

                for (int j = 0; j < listx.size(); j++) {
                    ItemStack itemstack1 = listx.get(j);
                    if (!itemstack1.isEmpty()) {
                        Sprite sprite = this.priv_rja(itemstack1);
                        if (sprite != null) {
                            int k = j % b0;
                            int l = j / b0;
                            Render2D.drawSprite(
                                sprite, f2 + 3.0F * var4 + (float)k * (f5 + f4), f3 + 3.0F * var4 + (float)l * (f5 + f4), f5, f5, ColorUtil.getColor(255), true
                            );
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        this.list.clear();
        if (mc.world != null) {
            this.enchantmentTracker.tick(mc.world.getPlayers());
            if (++this.intValue >= 100) {
                this.intValue = 0;
                this.weakHashMap2.clear();
            }

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof PlayerEntity) {
                    PlayerEntity playerentity = (PlayerEntity)entity;
                    if (this.player.getValue()
                        && (playerentity.getCustomName() == null || !playerentity.getCustomName().getString().startsWith("Ghost_"))
                        && (!this.ignoreNaked.getValue() || hasArmor(playerentity))
                        && (playerentity != mc.player || this.selfTag.getValue())
                        && (!this.teammates.is("Hide") || !this.priv_jja(playerentity))) {
                        this.list.add(entity);
                    }
                } else if (entity instanceof LivingEntity) {
                    if (this.mobs.getValue()) {
                        this.list.add(entity);
                    }
                } else if (entity instanceof ItemEntity && this.items.getValue()) {
                    this.list.add(entity);
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend()) {
            this.enchantmentTracker.onPacket(var1.getPacket());
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
        this.enchantmentTracker.clear();
    }

    @Subscribe(
        priority = 500
    )
    public void onRender(DisplayEvent var1) {
        float f = var1.getPartialTicks();
        if (mc.world != null && mc.player != null && !this.list.isEmpty()) {
            float f1 = this.scale.getValue();
            this.flag = false;
            this.intValue2 = 0;
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            this.list.sort(Comparator.comparingDouble(var1x -> -var1x.squaredDistanceTo(vec3d)));

            for (Entity entity : this.list) {
                Vector4d vector4d = MathUtil.getVector4D(entity, f);
                float f2 = (float)mc.gameRenderer.getCamera().getCameraPos().distanceTo(entity.getBoundingBox().getCenter());
                if (!MathUtil.cantSee(vector4d) && !(f2 < 1.0F)) {
                    this.priv_kja(entity, vector4d, f2, f1);
                }
            }

            if (this.flag) {
                Client.get().render2D().flushAll();
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (var1.getTarget() instanceof LivingEntity livingentity) {
            this.enchantmentTracker.onOwnAttack(livingentity);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_iu(String text, int color) {
    }
}
