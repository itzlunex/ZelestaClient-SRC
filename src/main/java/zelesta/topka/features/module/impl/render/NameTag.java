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
    private static final float FLOAT_VALUE_95 = 0.6F;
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
    private final List<Entity> list35 = new ArrayList<>();
    private final EnchantmentTracker enchantmentTracker = new EnchantmentTracker();
    private final WeakHashMap<PlayerEntity, Float> weakHashMap2 = new WeakHashMap<>();
    private final WeakHashMap<ItemStack, Optional<Sprite>> weakHashMap3 = new WeakHashMap<>();
    private int intValue116;
    private static final int INT_VALUE_139 = 64;
    private final float[] floatValues8 = new float[256];
    private int intValue117;
    private boolean flag133;
    private static final Pattern PATTERN_3 = Pattern.compile("\\d+(?:\\.\\d+)?");
    private static final Pattern PATTERN_4 = Pattern.compile("§#[0-9A-Fa-f]{6}|§.");
    private static final int INT_VALUE_140 = -10742;

    public static NameTag get() {
        return Modules.get(NameTag.class);
    }

    private boolean isTeammate(PlayerEntity target) {
        return mc.player != null && target != mc.player && TeamUtil.isTeammate(mc.player, target);
    }

    private void drawTag(Entity player, Vector4d vector4D, float distance, float scale) {
        float f = 3.0F * scale;
        float radius = 6.0F * scale;
        float width = 16.0F * scale;
        float height = 2.0F * scale;
        float size = 8.0F * scale;
        float size2 = 6.0F * scale;
        float size3 = 4.5F * scale;
        float size4 = 4.0F * scale;
        float f8 = 4.5F * scale;
        float f9 = 7.0F * scale;
        float w = 0.8F * scale;
        float f11 = size3 + 0.5F * scale;
        Font font = FontRegistry.sf_bold;
        Font font2 = FontRegistry.sf_medium;
        boolean isFriend = false;
        boolean flag1 = false;
        float f12 = 0.0F;
        float f13 = 0.0F;
        float f14 = 0.0F;
        float clamped = 0.0F;
        float clamped2 = 0.0F;
        String text = null;
        String text2 = null;
        int color = 0;
        String text3 = null;
        int color2 = 0;
        String text4 = null;
        List<ItemStack> list = List.of();
        List object = List.of();
        List<StatusEffectInstance> object1 = List.of();
        ItemStack empty = ItemStack.EMPTY;
        String text5;
        if (player instanceof PlayerEntity player2) {
            isFriend = Client.get().friendManager().isFriend(player2.getName().getString());
            text5 = this.displayName(player2);
            flag1 = !isFriend && this.teammates.is("Team color") && this.isTeammate(player2);
            if (isFriend || flag1) {
                text5 = PATTERN_4.matcher(text5).replaceAll("");
            }

            if (this.showHealth.getValue()) {
                float[] afloat = this.displayedHealth(player2);
                f12 = afloat[0];
                f13 = afloat[1];
                f14 = afloat[2];
            }

            int k1 = this.showPing.getValue() ? this.latency(player2) : 0;
            if (k1 > 0) {
                text3 = k1 + "ms";
                color2 = this.latencyColor(k1);
            }

            if (this.showDistance.getValue() && player2 != mc.player) {
                text4 = String.format("%.1fm", mc.player.distanceTo(player2));
            }

            list = this.equipmentItems(player2);
            object = new ArrayList();

            for (ItemStack stack : list) {
                object.add(this.visibleEnchantments(stack));
            }

            if (this.showEffects.getValue()) {
                object1 = new ArrayList<>(player2.getStatusEffects());
            }
        } else if (player instanceof LivingEntity player3) {
            text5 = player3.getType().getName().getString();
            if (this.showHealth.getValue()) {
                float[] afloat1 = this.displayedHealth(player3);
                f12 = afloat1[0];
                f13 = afloat1[1];
                f14 = afloat1[2];
            }
        } else {
            if (!(player instanceof ItemEntity itemEntity)) {
                return;
            }

            ItemStack stack = itemEntity.getStack();
            empty = stack;
            text5 = toColoredString(stack.getFormattedName()) + "§7 x§f" + stack.getCount();
        }

        if (f14 > 0.0F) {
            float f48 = Math.max(f14, f12 + f13);
            clamped = MathHelper.clamp(f12 / f48, 0.0F, 1.0F);
            clamped2 = MathHelper.clamp(f13 / f48, 0.0F, 1.0F - clamped);
            text = formatHealth(f12);
            color = healthColor(f12 / f14);
            if (f13 > 0.05F) {
                text2 = "+" + formatHealth(f13);
            }
        }

        boolean flag4 = text != null && !this.hpMode.getValue().equals("Bar");
        boolean flag5 = text != null && !this.hpMode.getValue().equals("Number");
        float f49 = 3.0F * scale;
        float width2 = flag4 ? font.getWidth(text, size2) : 0.0F;
        float width3 = flag4 && text2 != null ? font.getWidth(text2, size2) : 0.0F;
        float w2 = flag4 ? width2 + f49 * 2.0F + (text2 != null ? width3 + 2.0F * scale : 0.0F) : 0.0F;
        float f18 = 0.0F;
        if (flag4) {
            f18 += w2 + f;
        }

        if (text3 != null) {
            f18 += font2.getWidth(text3, size2) + f;
        }

        if (text4 != null) {
            f18 += font2.getWidth(text4, size2) + f;
        }

        if (f18 > 0.0F) {
            f18 -= f;
        }

        int k = 0;
        boolean flag2 = false;

        for (int l = 0; l < list.size(); l++) {
            ItemStack stack = list.get(l);
            if (!stack.isEmpty()) {
                flag2 = true;
            }

            k = Math.max(k, ((List)object.get(l)).size());
        }

        boolean flag6 = false;

        for (ItemStack stack : list) {
            if (stack.isDamageable() && stack.isDamaged()) {
                flag6 = true;
            }
        }

        boolean var10000;
        label319: {
            if (this.zelestaBadges.getValue()
                && player instanceof PlayerEntity player4
                && (player4 == mc.player ? !this.anonymous.getValue() : PresenceManager.isOnline(player4.getUuid()))) {
                var10000 = true;
                break label319;
            }

            var10000 = false;
        }

        boolean flag7 = var10000;
        float f52 = 2.0F * UiScale.get();
        int i1 = Math.max(1, Math.round(11.0F * scale * f52));
        float width4 = (float)i1 / f52;
        float f20 = flag7 ? width4 + f : 0.0F;
        float width5 = font.getWidth(text5, size);
        float f22 = f20 + width5 + (f18 > 0.0F ? f * 2.0F + w + f18 : 0.0F);
        float height2 = size + f8 * 2.0F + (flag5 ? height + 1.5F * scale : 0.0F);
        float width6 = f22 + f9 * 2.0F;
        float f25 = (float)MathUtil.centerX(vector4D);
        float f26 = (float)vector4D.y - 2.0F * scale - this.hatHeight(player, vector4D);
        float x = f25 - width6 / 2.0F;
        float y = f26 - height2;
        float f29 = flag2 && k > 0 ? (float)k * f11 + f : 0.0F;
        float f30 = flag2 ? f29 + width + (flag6 ? height + 0.3F * scale : 0.0F) : 0.0F;
        float f31 = y - f - f30;
        float f32 = f25 - ((width + f) * (float)list.size() - f) / 2.0F;
        float y2 = f31 + f29;
        float f34 = flag2 ? f31 - f : y - f;
        float y3 = f34 - size4 - 0.5F * scale - width;
        float x2 = f25 - ((width + f) * (float)object1.size() - f) / 2.0F;
        boolean flag3 = this.shulkerContents.getValue() && empty.contains(DataComponentTypes.CONTAINER);
        float f37 = (width + f) * (float)Math.max(list.size(), object1.size());
        float f38 = Math.max(width6, f37) / 2.0F + width;
        this.renderBlurredPanels(f25 - f38, Math.min(y, Math.min(f31, y3)) - 2.0F * scale, f25 + f38, y + height2 + 2.0F * scale, flag3);

        for (int j1 = 0; j1 < list.size(); j1++) {
            ItemStack stack = list.get(j1);
            float x3 = f32 + (float)j1 * (width + f);
            if (!stack.isEmpty()) {
                Sprite spriteForStack = this.itemSprite(stack);
                if (spriteForStack != null) {
                    Render2D.drawSprite(spriteForStack, x3, y2, width, width, ColorUtil.getColor(255), true);
                }

                if (stack.isDamageable() && stack.isDamaged()) {
                    float f40 = 1.0F - (float)stack.getDamage() / (float)stack.getMaxDamage();
                    float y4 = y2 + width + 0.3F * scale;
                    float x4 = x3 + 2.0F * scale;
                    float w3 = width - 4.0F * scale;
                    Unnamed_Ddm.Inner_fn.rect(x4, y4, w3, height, backgroundColor(), height / 2.0F);
                    Unnamed_Ddm.Inner_fn.rect(x4, y4, Math.max(height, w3 * f40), height, healthColor(f40), height / 2.0F);
                }
            }
        }

        SpriteAtlasTexture atlasTexture = mc.getAtlasManager() != null ? mc.getAtlasManager().getAtlasTexture(Atlases.GUI) : null;

        for (StatusEffectInstance statusEffectInstance : object1) {
            Identifier effectTexture = InGameHud.getEffectTexture(statusEffectInstance.getEffectType());
            if (atlasTexture != null) {
                Sprite sprite = atlasTexture.getSprite(effectTexture);
                if (sprite != null) {
                    Render2D.drawSprite(sprite, x2, y3, width, width, ColorUtil.getColor(255), true);
                }
            }

            x2 += width + f;
        }

        boolean isGlass = GlassUi.isGlass();
        if (this.fill.getValue()) {
            drawPanel(x, y, width6, height2, radius, scale);
        }

        float y4 = y + f8;
        if (flag7) {
            float x3 = (float)Math.round((x + f9) * f52) / f52;
            float y5 = (float)Math.round((y4 + (size - width4) / 2.0F) * f52) / f52;
            Draw.texture(GuiIcons.nametagLogo(i1), x3, y5, width4, width4, 1.0F, 0.0F, -1, true);
        }

        float x3 = x + f9 + f20;
        int color3 = isFriend ? this.friendColor.getValue() : (flag1 ? this.teammateColor.getValue() : GlassUi.textBright(1.0F, isGlass));
        font.draw(text5, x3, y4, size, color3);
        if (flag5) {
            float x4 = x + f9;
            float w3 = width6 - f9 * 2.0F;
            float y5 = y + height2 - f8 * 0.75F - height;
            Unnamed_Ddm.Inner_fn.rect(x4, y5, w3, height, highlightColor(), height / 2.0F);
            if (clamped > 0.0F) {
                Unnamed_Ddm.Inner_fn.rect(x4, y5, Math.max(height, w3 * clamped), height, color, height / 2.0F);
            }

            if (clamped2 > 0.0F) {
                Unnamed_Ddm.Inner_fn.rect(x4 + w3 * clamped, y5, Math.max(height, w3 * clamped2), height, -10742, height / 2.0F);
            }
        }

        if (f18 > 0.0F) {
            float x4 = x3 + width5 + f;
            Unnamed_Ddm.Inner_fn.rect(x4, y4 + scale, w, size - 2.0F * scale, GlassUi.textSecondary(0.35F, isGlass), w / 2.0F);
            x4 += w + f;
            float y5 = y4 + (size - size2) / 2.0F;
            if (flag4) {
                float height3 = size2 + 2.4F * scale;
                float y6 = y4 + (size - height3) / 2.0F;
                Unnamed_Ddm.Inner_fn.rect(x4, y6, w2, height3, ColorUtil.replAlpha(color, 0.16F), height3 / 2.0F);
                font.draw(text, x4 + f49, y5, size2, color);
                if (text2 != null) {
                    font.draw(text2, x4 + f49 + width2 + 2.0F * scale, y5, size2, -10742);
                }

                x4 += w2 + f;
            }

            if (text3 != null) {
                font2.draw(text3, x4, y5, size2, color2);
                x4 += font2.getWidth(text3, size2) + f;
            }

            if (text4 != null) {
                font2.draw(text4, x4, y5, size2, GlassUi.textSecondary(1.0F, isGlass));
            }
        }

        if (flag2 && k > 0) {
            for (int i2 = 0; i2 < list.size(); i2++) {
                List<NameTag.Data_iu> list2 = (List<NameTag.Data_iu>)object.get(i2);
                if (!list2.isEmpty()) {
                    float f64 = f32 + (float)i2 * (width + f);
                    float y5 = f31 + (float)(k - list2.size()) * f11;

                    for (NameTag.Data_iu data : list2) {
                        float width7 = font2.getWidth(data.text(), size3);
                        float x4 = f64 + width / 2.0F - width7 / 2.0F;
                        float height3 = size3 + 0.6F * scale;
                        Unnamed_Ddm.Inner_fn.rect(x4 - 1.5F * scale, y5 - 0.3F * scale, width7 + 3.0F * scale, height3, backgroundColor(), height3 / 2.0F);
                        font2.draw(data.text(), x4, y5, size3, data.color());
                        y5 += f11;
                    }
                }
            }
        }

        for (int j2 = 0; j2 < list.size(); j2++) {
            ItemStack stack = list.get(j2);
            if (!stack.isEmpty() && stack.getCount() > 1) {
                String text6 = String.valueOf(stack.getCount());
                float width7 = font2.getWidth(text6, size3 * 0.9F);
                font2.draw(text6, f32 + (float)j2 * (width + f) + width - width7, y2 + width - size3 * 0.9F, size3 * 0.9F, ColorUtil.getColor(255));
            }
        }

        float f59 = f25 - ((width + f) * (float)object1.size() - f) / 2.0F;

        for (StatusEffectInstance statusEffectInstance : object1) {
            int amplifier = statusEffectInstance.getAmplifier();
            String text6 = amplifier > 0 ? this.levelNumeral(amplifier + 1) : "";
            if (!text6.isEmpty()) {
                font.draw(text6, f59 + 0.5F * scale, y3 + 0.5F * scale, size4 + scale, ColorUtil.getColor(255));
            }

            String text7 = this.formatDuration(statusEffectInstance);
            float width7 = font2.getWidth(text7, size4);
            font2.draw(text7, f59 + width / 2.0F - width7 / 2.0F, y3 + width + 0.5F * scale, size4, ColorUtil.getColor(235, 0.85F));
            f59 += width + f;
        }

        if (flag3) {
            this.drawContainerContents(empty, f25, y + height2, scale);
            Client.get().render2D().flushAll();
            this.intValue117 = 0;
        }
    }

    private void renderBlurredPanels(float var1, float var2, float var3, float var4, boolean var5) {
        boolean flagx = var5 || !this.flag133 || this.intValue117 == 64;

        for (int i = 0; i < this.intValue117 && !flagx; i++) {
            int j = i * 4;
            flagx = var1 < this.floatValues8[j + 2] && this.floatValues8[j] < var3 && var2 < this.floatValues8[j + 3] && this.floatValues8[j + 1] < var4;
        }

        if (flagx) {
            Client.get().render2D().separateLayers();
            this.intValue117 = 0;
        }

        this.flag133 = true;
        int k = this.intValue117++ * 4;
        this.floatValues8[k] = var1;
        this.floatValues8[k + 1] = var2;
        this.floatValues8[k + 2] = var3;
        this.floatValues8[k + 3] = var4;
    }

    private String displayName(PlayerEntity target) {
        NameProtect nameProtect = Client.get().moduleManager().get(NameProtect.class);
        boolean flagx = nameProtect.isEnabled() && nameProtect.friends.getValue() && Client.get().friendManager().isFriend(target.getNameForScoreboard());
        String text = flagx ? "Friend" : toColoredString(target.getDisplayName()).replace("⚡", "");
        return NameProtect.apply(text);
    }

    private int latency(PlayerEntity target) {
        if (mc.getNetworkHandler() == null) {
            return 0;
        } else {
            PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(target.getUuid());
            return playerListEntry == null ? 0 : playerListEntry.getLatency();
        }
    }

    private int latencyColor(int var1) {
        return var1 < 80 ? Paint.positive : (var1 < 150 ? Paint.warning : Paint.danger);
    }

    private String formatDuration(StatusEffectInstance statusEffectInstance) {
        if (statusEffectInstance.isInfinite()) {
            return "**:**";
        } else {
            int i = statusEffectInstance.getDuration() / 20;
            return String.format("%d:%02d", i / 60, i % 60);
        }
    }

    private Sprite itemSprite(ItemStack stack) {
        return stack != null && !stack.isEmpty() && mc.world != null ? this.weakHashMap3.computeIfAbsent(stack, stack2 -> {
            try {
                ItemRenderState itemRenderState = new ItemRenderState();
                mc.getItemModelManager().clearAndUpdate(itemRenderState, stack2, ItemDisplayContext.GUI, mc.world, null, 0);
                return Optional.ofNullable(itemRenderState.getParticleSprite(RANDOM));
            } catch (Exception exception) {
                return Optional.empty();
            }
        }).orElse(null) : null;
    }

    private String enchantmentId(RegistryEntry<Enchantment> enchantment) {
        String idAsString = enchantment.getIdAsString();
        int index = idAsString.indexOf(58);
        return index >= 0 ? idAsString.substring(index + 1) : idAsString;
    }

    private List<NameTag.Data_iu> visibleEnchantments(ItemStack stack) {
        if (this.showEnchants.getValue() && stack != null && !stack.isEmpty()) {
            ItemEnchantmentsComponent enchantments = stack.getEnchantments();
            if (enchantments.isEmpty()) {
                return List.of();
            } else {
                ArrayList list = new ArrayList();

                for (RegistryEntry enchantment : enchantments.getEnchantments()) {
                    if (list.size() >= 3) {
                        break;
                    }

                    int level = enchantments.getLevel(enchantment);
                    String s = this.enchantmentId(enchantment);
                    String s1 = this.shortEnchantmentName(s);
                    String text = level > 1 ? s1 + " " + this.levelNumeral(level) : s1;
                    int color = s.contains("curse")
                        ? ColorUtil.getColor(255, 70, 70)
                        : (this.isSingleLevelEnchantment(s) ? ColorUtil.getColor(255, 215, 0) : ColorUtil.getColor(255));
                    list.add(new NameTag.Data_iu(text, color));
                }

                return list;
            }
        } else {
            return List.of();
        }
    }

    private static String formatHealth(float var0) {
        float f = (float)Math.round(var0 * 2.0F) / 2.0F;
        return f == (float)((int)f) ? String.valueOf((int)f) : String.format("%.1f", f);
    }

    private static int healthColor(float var0) {
        var0 = MathHelper.clamp(var0, 0.0F, 1.0F);
        return var0 < 0.5F ? HudColors.lerp(Paint.danger, Paint.warning, var0 * 2.0F) : HudColors.lerp(Paint.warning, Paint.positive, (var0 - 0.5F) * 2.0F);
    }

    private static void drawPanel(float x, float y, float width, float height, float radius, float scale) {
        int color = ColorUtil.client();
        int color2;
        int color3;
        if (GlassUi.isBlack()) {
            color2 = ColorUtil.getColor(0, 0, 0, 0.86F);
            color3 = ColorUtil.getColor(28, 28, 32, 1.0F);
        } else if (GlassUi.isMirageGlass()) {
            color2 = ColorUtil.getColor(10, 12, 18, 0.5F);
            color3 = ColorUtil.replAlpha(color, 0.38F);
        } else if (GlassUi.isTintGlass()) {
            color2 = ColorUtil.overCol(ColorUtil.getColor(8, 8, 10, 0.62F), ColorUtil.replAlpha(color, 0.62F), 0.22F);
            color3 = ColorUtil.replAlpha(color, 0.55F);
        } else {
            color2 = ColorUtil.getColor(16, 16, 19, 0.7F);
            color3 = ColorUtil.getColor(255, 0.09F);
        }

        Draw.rect(x, y, width, height, color2, radius);
        if (GlassUi.isGlass()) {
            int color4 = ColorUtil.getColor(255, 0.05F);
            int color5 = ColorUtil.getColor(0, 0.0F);
            Draw.gradientRect(x, y, width, height, new int[]{color4, color4, color5, color5}, radius);
        }

        if (!GlassUi.isGlass() || GlassUi.hasGlassOutline()) {
            Draw.outline(x, y, width, height, 0.6F * scale, color3, radius);
        }
    }

    private static String toColoredString(Text formattedName) {
        StringBuilder builder = new StringBuilder();
        formattedName.visit((style, text) -> {
            TextColor color = style.getColor();
            if (color != null) {
                builder.append("§#").append(String.format("%06X", color.getRgb()));
            }

            builder.append(text);
            return Optional.empty();
        }, Style.EMPTY);
        return builder.toString();
    }

    private static int backgroundColor() {
        return ColorUtil.getColor(8, 8, 10, 0.55F);
    }

    private String levelNumeral(int level) {
        return switch (level) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            default -> String.valueOf(level);
        };
    }

    private String shortEnchantmentName(String text) {
        return switch (text) {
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
            default -> text.length() > 6 ? text.substring(0, 6) : text;
        };
    }

    private static int highlightColor() {
        return 452984831;
    }

    private boolean isSingleLevelEnchantment(String text) {
        return text.equals("mending")
            || text.equals("silk_touch")
            || text.equals("infinity")
            || text.equals("flame")
            || text.equals("channeling")
            || text.equals("multishot");
    }

    private float hatHeight(Entity player, Vector4d vector4D) {
        Hats hats = Hats.get();
        if (player instanceof PlayerEntity player2 && hats.appliesTo(player2)) {
            float f = (float)(vector4D.w - vector4D.y) / player.getHeight();
            return hats.topExtension() * f;
        }

        return 0.0F;
    }

    private List<ItemStack> equipmentItems(PlayerEntity target) {
        ArrayList list = new ArrayList();
        if (this.showArmor.getValue()) {
            list.add(target.getEquippedStack(EquipmentSlot.HEAD));
            list.add(target.getEquippedStack(EquipmentSlot.CHEST));
            list.add(target.getEquippedStack(EquipmentSlot.LEGS));
            list.add(target.getEquippedStack(EquipmentSlot.FEET));
        }

        if (this.handItems.getValue()) {
            list.add(target.getMainHandStack());
            list.add(target.getOffHandStack());
        }

        return list;
    }

    private Float scoreboardHealth(PlayerEntity player) {
        ScoreboardObjective objectiveForSlot = mc.world == null ? null : mc.world.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
        if (objectiveForSlot == null) {
            return null;
        } else {
            ReadableScoreboardScore score = mc.world.getScoreboard().getScore(player, objectiveForSlot);
            if (score == null) {
                return null;
            } else {
                MutableText formattedScore = ReadableScoreboardScore.getFormattedScore(score, objectiveForSlot.getNumberFormatOr(StyledNumberFormat.EMPTY));
                Matcher matcher = PATTERN_3.matcher(formattedScore.getString());
                return matcher.find() ? Float.parseFloat(matcher.group()) : null;
            }
        }
    }

    public static boolean hasArmor(PlayerEntity entity) {
        return !entity.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
            || !entity.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
            || !entity.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
            || !entity.getEquippedStack(EquipmentSlot.FEET).isEmpty();
    }

    public float[] displayedHealth(LivingEntity target) {
        float maxHealth = Math.max(1.0F, target.getMaxHealth());
        if (ServerUtil.isCopyTime()) {
            return new float[]{target.getHealth(), 0.0F, maxHealth};
        } else {
            if (target instanceof PlayerEntity player && player != mc.player) {
                Float f1 = this.scoreboardHealth(player);
                if (f1 != null) {
                    float f2 = this.weakHashMap2.merge(player, Float.valueOf(Math.max(f1, maxHealth)), Math::max);
                    return new float[]{Math.max(f1, 0.0F), target.getAbsorptionAmount(), f2};
                }

                float[] afloat = this.predictHealth.getValue() ? this.enchantmentTracker.get(player) : null;
                if (afloat != null) {
                    return new float[]{afloat[0], afloat[1], maxHealth};
                }
            }

            return new float[]{MathHelper.clamp(target.getHealth(), 0.0F, maxHealth), target.getAbsorptionAmount(), maxHealth};
        }
    }

    private void drawContainerContents(ItemStack empty, float var2, float var3, float scale) {
        ContainerComponent containerComponent = (ContainerComponent)empty.get(DataComponentTypes.CONTAINER);
        if (containerComponent != null) {
            List<ItemStack> list = containerComponent.stream().toList();
            boolean flagx = false;

            for (ItemStack stack : list) {
                if (!stack.isEmpty()) {
                    flagx = true;
                    break;
                }
            }

            if (flagx) {
                float f4 = 2.0F * scale;
                float width = 11.0F * scale;
                byte b0 = 9;
                int i = (list.size() + b0 - 1) / b0;
                float width2 = (float)b0 * width + (float)(b0 - 1) * f4 + 6.0F * scale;
                float height = (float)i * width + (float)(i - 1) * f4 + 6.0F * scale;
                float x = var2 - width2 / 2.0F;
                float y = var3 + 3.0F * scale;
                if (this.fill.getValue()) {
                    drawPanel(x, y, width2, height, 6.0F * scale, scale);
                }

                for (int j = 0; j < list.size(); j++) {
                    ItemStack stack = list.get(j);
                    if (!stack.isEmpty()) {
                        Sprite spriteForStack = this.itemSprite(stack);
                        if (spriteForStack != null) {
                            int k = j % b0;
                            int l = j / b0;
                            Render2D.drawSprite(
                                spriteForStack, x + 3.0F * scale + (float)k * (width + f4), y + 3.0F * scale + (float)l * (width + f4), width, width, ColorUtil.getColor(255), true
                            );
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        this.list35.clear();
        if (mc.world != null) {
            this.enchantmentTracker.tick(mc.world.getPlayers());
            if (++this.intValue116 >= 100) {
                this.intValue116 = 0;
                this.weakHashMap3.clear();
            }

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof PlayerEntity) {
                    PlayerEntity entity2 = (PlayerEntity)entity;
                    if (this.player.getValue()
                        && (entity2.getCustomName() == null || !entity2.getCustomName().getString().startsWith("Ghost_"))
                        && (!this.ignoreNaked.getValue() || hasArmor(entity2))
                        && (entity2 != mc.player || this.selfTag.getValue())
                        && (!this.teammates.is("Hide") || !this.isTeammate(entity2))) {
                        this.list35.add(entity);
                    }
                } else if (entity instanceof LivingEntity) {
                    if (this.mobs.getValue()) {
                        this.list35.add(entity);
                    }
                } else if (entity instanceof ItemEntity && this.items.getValue()) {
                    this.list35.add(entity);
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend()) {
            this.enchantmentTracker.onPacket(packetEvent.getPacket());
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list35.clear();
        this.enchantmentTracker.clear();
    }

    @Subscribe(
        priority = 500
    )
    public void onRender(DisplayEvent displayEvent) {
        float partialTicks = displayEvent.getPartialTicks();
        if (mc.world != null && mc.player != null && !this.list35.isEmpty()) {
            float scale = this.scale.getValue();
            this.flag133 = false;
            this.intValue117 = 0;
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            this.list35.sort(Comparator.comparingDouble(entity -> -entity.squaredDistanceTo(cameraPos)));

            for (Entity player : this.list35) {
                Vector4d vector4D = MathUtil.getVector4D(player, partialTicks);
                float distance = (float)mc.gameRenderer.getCamera().getCameraPos().distanceTo(player.getBoundingBox().getCenter());
                if (!MathUtil.cantSee(vector4D) && !(distance < 1.0F)) {
                    this.drawTag(player, vector4D, distance, scale);
                }
            }

            if (this.flag133) {
                Client.get().render2D().flushAll();
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (attackEvent.getTarget() instanceof LivingEntity living) {
            this.enchantmentTracker.onOwnAttack(living);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_iu(String text, int color) {
    }
}
