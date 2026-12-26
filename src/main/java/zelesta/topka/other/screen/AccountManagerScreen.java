package zelesta.topka.other.screen;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.util.Util;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.SkinTextures;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.hud.gui.UiSounds;
import zelesta.topka.other.account.Account;
import zelesta.topka.other.account.AccountStorage;
import zelesta.topka.other.account.MicrosoftAuth;
import zelesta.topka.other.account.SessionSwitcher;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.GlassBlurRenderer;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.SceneSnapshot;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public class AccountManagerScreen extends Screen {
    private static final Logger LOGGER_2 = LoggerFactory.getLogger("client/AccountManager");
    private static final Executor EXECUTOR = Executors.newSingleThreadExecutor(action -> {
        Thread thread = new Thread(action, "zelesta-accounts");
        thread.setDaemon(true);
        return thread;
    });
    private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private static final int INT_VALUE_18 = -1;
    private static final int INT_VALUE_19 = -1711276033;
    private static final int INT_VALUE_20 = 1728053247;
    private static final int INT_VALUE_21 = -38037;
    private static final float FLOAT_VALUE_65 = 16.0F;
    private static final float FLOAT_VALUE_66 = 44.0F;
    private static final float FLOAT_VALUE_67 = 64.0F;
    private static final float FLOAT_VALUE_68 = 12.0F;
    private static final float FLOAT_VALUE_69 = 8.0F;
    private static final float FLOAT_VALUE_70 = 168.0F;
    private static final float FLOAT_VALUE_71 = 32.0F;
    private static final float FLOAT_VALUE_72 = 36.0F;
    private static final float FLOAT_VALUE_73 = 15.0F;
    private static final float FLOAT_VALUE_74 = 20.0F;
    private static final float FLOAT_VALUE_75 = 24.0F;
    private static final float FLOAT_VALUE_76 = 280.0F;
    private static final long LONG_VALUE_2 = 3000L;
    private static final long LONG_VALUE_3 = 350L;
    private final Screen screen4;
    private final Map<UUID, Supplier<SkinTextures>> map8 = new HashMap<>();
    private final List<AccountManagerScreen.Data_go> list4 = new ArrayList<>();
    private final AccountManagerScreen.Inner_fy nickname = new AccountManagerScreen.Inner_fy("Nickname", "Steve_123", 16);
    private final List<Account> list5 = new ArrayList<>(AccountStorage.load().accounts());
    private long lastTime8 = System.nanoTime();
    private float delta;
    private float alpha3;
    private float alpha4;
    private float current;
    private float target;
    private float floatValue65;
    private float current2;
    private MainMenuScreen.Box box = new MainMenuScreen.Box(0.0F, 0.0F, 0.0F, 0.0F);
    private int intValue5 = -1;
    private int intValue6 = -1;
    private long lastTime9;
    private long lastTime10;
    private AccountManagerScreen.Mode_fz none = AccountManagerScreen.Mode_fz.NONE;
    private AccountManagerScreen.Mode_fz editor = AccountManagerScreen.Mode_fz.EDITOR;
    private int intValue7 = -1;
    private boolean editorMicrosoft = true;
    private String text = "";
    private AccountManagerScreen.Inner_fi innerFi;
    private String text7 = "";
    private String text8 = "";
    private String text9 = "";
    private String url = "";

    private MainMenuScreen.Box panelBox() {
        float w = Math.min((float)this.width - 40.0F, 600.0F);
        float h = Math.min((float)this.height - 40.0F, 380.0F);
        return new MainMenuScreen.Box(((float)this.width - w) / 2.0F, ((float)this.height - h) / 2.0F, w, h);
    }

    public AccountManagerScreen(Screen screen) {
        super(Text.literal("Accounts"));
        this.screen4 = screen;
    }

    private MainMenuScreen.Box contentBox(MainMenuScreen.Box box) {
        return new MainMenuScreen.Box(box.x() + 16.0F, box.y() + 16.0F + 44.0F, box.w() - 32.0F, box.h() - 32.0F - 44.0F);
    }

    private MainMenuScreen.Box listBox(MainMenuScreen.Box box) {
        return new MainMenuScreen.Box(box.x(), box.y(), box.w(), box.h() - 40.0F * this.current2);
    }

    private boolean hasSelection() {
        return this.intValue5 >= 0 && this.intValue5 < this.getList2().size();
    }

    private MainMenuScreen.Box cardBox(MainMenuScreen.Box box, int var2) {
        int i = columnCount(box);
        float w = (box.w() - 8.0F * (float)(i - 1)) / (float)i;
        return new MainMenuScreen.Box(box.x() + (float)(var2 % i) * (w + 8.0F), box.y() + (float)(var2 / i) * 72.0F - this.current, w, 64.0F);
    }

    private static int columnCount(MainMenuScreen.Box box) {
        return Math.max(1, (int)((box.w() + 8.0F) / 176.0F));
    }

    private List<Account> getList2() {
        return this.list5;
    }

    private boolean isCurrentAccount(Account account) {
        return account.uuid().equals(this.client.getSession().getUuidOrNull());
    }

    private MainMenuScreen.Box dialogBox(float h) {
        return new MainMenuScreen.Box(
            this.box.x() + (this.box.w() - 280.0F) / 2.0F,
            this.box.y() + (this.box.h() - h) / 2.0F + (1.0F - MainMenuScreen.easeOut(this.alpha4)) * 12.0F,
            280.0F,
            h
        );
    }

    private static List<String> wrapText(Font font, String text, float size, float var3, int var4) {
        ArrayList list = new ArrayList();
        StringBuilder builder = new StringBuilder();

        for (String text2 : text.split(" ")) {
            String text3;
            if (builder.isEmpty()) {
                text3 = text2;
            } else {
                String s2 = String.valueOf(builder);
                text3 = s2 + " " + text2;
            }

            if (!builder.isEmpty() && font.getWidth(text3, size) > var3) {
                list.add(builder.toString());
                builder.setLength(0);
                builder.append(text2);
            } else {
                builder.setLength(0);
                builder.append(text3);
            }
        }

        if (!builder.isEmpty()) {
            list.add(builder.toString());
        }

        return (List<String>)(list.size() > var4 ? list.subList(0, var4) : list);
    }

    private void switchAccount(int var1) {
        if (this.client.world == null) {
            Account account = this.getList2().get(var1);
            String s = account.name();
            AccountManagerScreen.Inner_fi inner = this.beginProgress("Signing in as " + s);
            inner.stage(account.microsoft() ? "Checking the Microsoft session…" : "Switching account…");
            EXECUTOR.execute(() -> {
                try {
                    Account account2 = account.microsoft() && !account.accessValid() ? MicrosoftAuth.renew(account) : account;
                    if (inner.cancelled()) {
                        return;
                    }

                    SessionSwitcher.apply(this.client, account2).whenComplete((voidValue, cause) -> inner.onClient(() -> {
                            if (cause != null) {
                                LOGGER_2.warn("Session switch failed", cause);
                                String sx = errorMessage(cause);
                                inner.error("Couldn't switch the session. " + sx);
                            } else {
                                this.replaceAccount(account2);
                                this.rememberCurrentAccount(account2);
                                inner.finish();
                            }
                        }));
                } catch (MicrosoftAuth.Inner_ig inner2) {
                    inner.error(MicrosoftAuth.describe(inner2.getMessage()));
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                } catch (IOException | RuntimeException exception) {
                    LOGGER_2.warn("Account sign-in failed", exception);
                    inner.error(MicrosoftAuth.describe("NETWORK"));
                }
            });
        }
    }

    private static String errorMessage(Throwable cause) {
        Throwable cause2 = cause;

        while (cause2.getCause() != null) {
            cause2 = cause2.getCause();
        }

        return cause2.getMessage() == null ? cause2.getClass().getSimpleName() : cause2.getMessage();
    }

    private void drawActionBar(MainMenuScreen.Box box, Account account, int var3, int var4, float alpha) {
        boolean flagx = this.client.world == null && !this.isCurrentAccount(account);
        String text = this.isCurrentAccount(account) ? "In use" : "Use";
        String text2 = this.lastTime10 != 0L ? "Confirm delete" : "Delete";
        boolean flag1 = !account.microsoft();
        float width = 8.0F + buttonWidth(text) + 6.0F + buttonWidth(text2) + 6.0F + (flag1 ? buttonWidth("Edit") + 6.0F : 0.0F) + 2.0F;
        float x = box.x() + (box.w() - width) / 2.0F;
        float y = box.y() + box.h() - 32.0F + (1.0F - alpha) * 12.0F;
        Draw.rect(x, y, width, 32.0F, MainMenuScreen.fade(973078528, alpha), 16.0F);
        Draw.glassOutline(x, y, width, 32.0F, 1.0F, 16.0F, 0.6F * alpha, 0.4F);
        float y2 = y + 6.0F;
        float x2 = x + 8.0F;
        this.drawButton(
            new MainMenuScreen.Box(x2, y2, buttonWidth(text), 20.0F),
            text,
            AccountManagerScreen.Mode_ga.PRIMARY,
            flagx,
            var3,
            var4,
            alpha,
            () -> this.switchAccount(this.intValue5)
        );
        x2 += buttonWidth(text) + 6.0F;
        if (flag1) {
            this.drawButton(
                new MainMenuScreen.Box(x2, y2, buttonWidth("Edit"), 20.0F),
                "Edit",
                AccountManagerScreen.Mode_ga.SECONDARY,
                true,
                var3,
                var4,
                alpha,
                () -> this.openEditor(this.intValue5)
            );
            x2 += buttonWidth("Edit") + 6.0F;
        }

        this.drawButton(new MainMenuScreen.Box(x2, y2, buttonWidth(text2), 20.0F), text2, AccountManagerScreen.Mode_ga.DANGER, true, var3, var4, alpha, this::confirmDelete);
    }

    private void drawTypeToggle(MainMenuScreen.Box box, String text, boolean editorMicrosoft, int var4, int var5, float alpha, Runnable action) {
        boolean flagx = box.contains((double)var4, (double)var5);
        int client = ColorUtil.client();
        if (editorMicrosoft) {
            Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(ColorUtil.replAlpha(client, 0.32F), alpha), box.h() / 2.0F);
            Draw.outline(box.x(), box.y(), box.w(), box.h(), 1.0F, MainMenuScreen.fade(ColorUtil.replAlpha(client, 0.7F), alpha), box.h() / 2.0F);
        } else if (flagx) {
            Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(452984831, alpha), box.h() / 2.0F);
        }

        FontRegistry.sf_medium
            .drawCentered(
                text,
                box.x() + box.w() / 2.0F,
                box.y() + (box.h() - FontRegistry.sf_medium.getHeight(10.0F)) / 2.0F,
                10.0F,
                MainMenuScreen.fade(editorMicrosoft ? -1 : -1711276033, alpha)
            );
        this.list4.add(new AccountManagerScreen.Data_go(box, action));
    }

    private void startMicrosoftSignIn() {
        AccountManagerScreen.Inner_fi inner = this.beginProgress("Microsoft sign in");
        inner.stage("Starting sign-in…");
        EXECUTOR.execute(() -> {
            try (MicrosoftAuth.Begin begin = MicrosoftAuth.begin()) {
                inner.onClient(() -> {
                    this.url = begin.url();
                    this.text8 = "Your browser opened the Microsoft sign-in page. Sign in there and Zelesta finishes by itself.";
                    Util.getOperatingSystem().open(this.url);
                });
                Account account = begin.finish(inner::cancelled);
                inner.onClient(() -> {
                    this.replaceAccount(account);
                    this.rememberCurrentAccount(null);
                    inner.finish();
                });
            } catch (MicrosoftAuth.Inner_ig inner2) {
                if (!"CANCELLED".equals(inner2.getMessage())) {
                    inner.error(MicrosoftAuth.describe(inner2.getMessage()));
                }
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            } catch (IOException | RuntimeException exception) {
                LOGGER_2.warn("Microsoft sign-in failed", exception);
                inner.error(MicrosoftAuth.describe("NETWORK"));
            }
        });
    }

    private void drawButton(MainMenuScreen.Box box, String text, AccountManagerScreen.Mode_ga secondary, boolean var4, int var5, int var6, float alpha, Runnable action) {
        boolean flagx = var4 && box.contains((double)var5, (double)var6);
        float alpha2 = alpha * (var4 ? 1.0F : 0.45F);
        boolean flag1 = secondary == AccountManagerScreen.Mode_ga.DANGER;
        int client = flag1 ? -38037 : ColorUtil.client();
        boolean flag2 = secondary == AccountManagerScreen.Mode_ga.PRIMARY || flag1 && this.lastTime10 != 0L;
        int color = !flag2 && !flagx ? 352321535 : ColorUtil.replAlpha(client, flagx ? 0.34F : 0.22F);
        int color2 = !flag2 && !flagx ? 654311423 : ColorUtil.replAlpha(client, 0.6F);
        float radius = box.h() / 2.0F;
        Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(color, alpha2), radius);
        Draw.outline(box.x(), box.y(), box.w(), box.h(), 1.0F, MainMenuScreen.fade(color2, alpha2), radius);
        int color3 = flag1 && (flagx || this.lastTime10 != 0L) ? -38037 : -1;
        FontRegistry.sf_medium
            .drawCentered(
                text, box.x() + box.w() / 2.0F, box.y() + (box.h() - FontRegistry.sf_medium.getHeight(10.0F)) / 2.0F, 10.0F, MainMenuScreen.fade(color3, alpha2)
            );
        if (var4) {
            this.list4.add(new AccountManagerScreen.Data_go(box, action));
        }
    }

    private static float drawBadge(float x, float y, String text, int color, int color2, float alpha) {
        float width = FontRegistry.sf_regular.getWidth(text, 8.5F) + 12.0F;
        Draw.rect(x, y, width, 15.0F, MainMenuScreen.fade(color2, alpha), 7.5F);
        FontRegistry.sf_regular.draw(text, x + 6.0F, y + (15.0F - FontRegistry.sf_regular.getHeight(8.5F)) / 2.0F, 8.5F, MainMenuScreen.fade(color, alpha));
        return x + width;
    }

    private void drawAccountCard(Account account, MainMenuScreen.Box box, boolean var3, boolean var4, float alpha, int color) {
        if (var3) {
            Draw.glow(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(ColorUtil.replAlpha(color, 0.35F), alpha), 12.0F, 10.0F, 0.8F);
        }

        Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(var4 ? 452984831 : 234881023, alpha), 12.0F);
        float x = box.x() + 12.0F;
        float y = box.y() + (box.h() - 36.0F) / 2.0F;
        Identifier playerSkin = this.skinFor(account).body().texturePath();
        Draw.texture(playerSkin, x, y, 36.0F, 36.0F, 0.125F, 0.125F, 0.25F, 0.25F, MainMenuScreen.fade(-1, alpha), 1.0F, 9.0F, FilterMode.NEAREST);
        Draw.texture(playerSkin, x, y, 36.0F, 36.0F, 0.625F, 0.125F, 0.75F, 0.25F, MainMenuScreen.fade(-1, alpha), 1.0F, 9.0F, FilterMode.NEAREST);
        boolean isCurrentAccount = this.isCurrentAccount(account);
        float x2 = x + 36.0F + 10.0F;
        float f3 = box.x() + box.w() - 12.0F;
        if (isCurrentAccount) {
            float width = 6.0F;
            Draw.glow(f3 - width, box.y() + 12.0F, width, width, MainMenuScreen.fade(ColorUtil.replAlpha(color, 0.5F), alpha), width / 2.0F, 6.0F, 0.8F);
            Draw.rect(f3 - width, box.y() + 12.0F, width, width, MainMenuScreen.fade(color, alpha), width / 2.0F);
            f3 -= width + 8.0F;
        }

        float height = FontRegistry.sf_bold.getHeight(11.5F);
        float y2 = box.y() + (box.h() - (height + 6.0F + 15.0F)) / 2.0F;
        float y3 = y2 + height + 6.0F;
        FontRegistry.sf_bold.draw(MainMenuScreen.ellipsize(FontRegistry.sf_bold, account.name(), 11.5F, f3 - x2), x2, y2, 11.5F, MainMenuScreen.fade(-1, alpha));
        boolean flag1 = account.microsoft();
        float f7 = drawBadge(x2, y3, flag1 ? "Microsoft" : "Offline", flag1 ? -1711276033 : 1728053247, 620756991, alpha);
        if (isCurrentAccount) {
            drawBadge(f7 + 5.0F, y3, "In use", color, ColorUtil.replAlpha(color, 0.2F), alpha);
        }

        int color2 = var3 ? color : (var4 ? 1090519039 : 419430399);
        Draw.outline(box.x(), box.y(), box.w(), box.h(), var3 ? 1.5F : 1.0F, MainMenuScreen.fade(color2, alpha), 12.0F);
    }

    private boolean isEditingNickname() {
        return this.none == AccountManagerScreen.Mode_fz.EDITOR && !this.editorMicrosoft;
    }

    private AccountManagerScreen.Inner_fi beginProgress(String text) {
        this.closeDialog();
        this.innerFi = new AccountManagerScreen.Inner_fi();
        this.text7 = text;
        this.text8 = "";
        this.text9 = "";
        this.url = "";
        this.none = AccountManagerScreen.Mode_fz.PROGRESS;
        return this.innerFi;
    }

    private void drawMainPanel(boolean var1, int var2, int var3) {
        float alpha = MainMenuScreen.easeOut(this.alpha3);
        MainMenuScreen.Box box = new MainMenuScreen.Box(this.box.x() + (1.0F - alpha) * 30.0F, this.box.y(), this.box.w(), this.box.h());
        List list2 = this.getList2();
        int color = ColorUtil.client();
        float y = box.y() + 16.0F;
        FontRegistry.sf_bold.draw("Accounts", box.x() + 16.0F, y, 17.0F, MainMenuScreen.fade(-1, alpha));
        String text = "Signed in as ";
        FontRegistry.sf_regular.draw(text, box.x() + 16.0F, y + 21.0F, 9.5F, MainMenuScreen.fade(1728053247, alpha));
        FontRegistry.sf_medium
            .draw(
                this.client.getSession().getUsername(),
                box.x() + 16.0F + FontRegistry.sf_regular.getWidth(text, 9.5F),
                y + 21.0F,
                9.5F,
                MainMenuScreen.fade(color, alpha)
            );
        if (!var1) {
            float w = buttonWidth("Back");
            this.drawButton(
                new MainMenuScreen.Box(box.x() + box.w() - 16.0F - w, y + 2.0F, w, 20.0F),
                "Back",
                AccountManagerScreen.Mode_ga.SECONDARY,
                true,
                var2,
                var3,
                alpha,
                this::close
            );
        }

        MainMenuScreen.Box box2 = this.contentBox(box);
        MainMenuScreen.Box box3 = this.listBox(box2);
        int j = columnCount(box3);
        int k = (list2.size() + j) / j;
        this.floatValue65 = Math.max(0.0F, (float)k * 72.0F - 8.0F - box3.h());
        this.intValue6 = -1;
        RenderStateGuard.enable(box3.x() - 6.0F, box3.y(), box3.w() + 12.0F, box3.h());
        this.drawAddCard(this.cardBox(box3, 0), box3, var2, var3, alpha, color);

        for (int l = 0; l < list2.size(); l++) {
            MainMenuScreen.Box box4 = this.cardBox(box3, l + 1);
            if (!(box4.y() + box4.h() < box3.y())
                && !(box4.y() > box3.y() + box3.h())) {
                boolean flagx = box3.contains((double)var2, (double)var3) && box4.contains((double)var2, (double)var3);
                if (flagx) {
                    this.intValue6 = l;
                }

                this.drawAccountCard((Account)list2.get(l), box4, l == this.intValue5, flagx, alpha, color);
            }
        }

        RenderStateGuard.disable();
        if (list2.isEmpty()) {
            MainMenuScreen.Box box4 = this.cardBox(box3, 0);
            FontRegistry.sf_regular
                .draw(
                    "Add a Microsoft or offline account to get started",
                    box4.x() + box4.w() + 14.0F,
                    box4.y() + (box4.h() - FontRegistry.sf_regular.getHeight(9.5F)) / 2.0F,
                    9.5F,
                    MainMenuScreen.fade(1728053247, alpha)
                );
        }

        if (this.current2 > 0.01F && this.hasSelection()) {
            this.drawActionBar(box2, (Account)list2.get(this.intValue5), var2, var3, alpha * this.current2);
        }
    }

    private void drawAddCard(MainMenuScreen.Box box, MainMenuScreen.Box box2, int var3, int var4, float alpha, int color) {
        boolean flagx = box2.contains((double)var3, (double)var4) && box.contains((double)var3, (double)var4);
        Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(flagx ? ColorUtil.replAlpha(color, 0.14F) : 150994943, alpha), 12.0F);
        Draw.outline(box.x(), box.y(), box.w(), box.h(), 1.0F, MainMenuScreen.fade(flagx ? color : 721420287, alpha), 12.0F);
        float centerX = box.x() + box.w() / 2.0F;
        float height = FontRegistry.sf_medium.getHeight(10.5F);
        float f2 = box.y() + (box.h() - (20.0F + height)) / 2.0F + 7.0F;
        int color2 = flagx ? color : -1711276033;
        Draw.rect(centerX - 7.0F, f2 - 1.0F, 14.0F, 2.0F, MainMenuScreen.fade(color2, alpha), 1.0F);
        Draw.rect(centerX - 1.0F, f2 - 7.0F, 2.0F, 14.0F, MainMenuScreen.fade(color2, alpha), 1.0F);
        FontRegistry.sf_medium.drawCentered("Add account", centerX, f2 + 13.0F, 10.5F, MainMenuScreen.fade(flagx ? -1 : -1711276033, alpha));
        this.list4.add(new AccountManagerScreen.Data_go(box, () -> this.openEditor(-1)));
    }

    private void setEditorMicrosoft(boolean editorMicrosoft) {
        this.editorMicrosoft = editorMicrosoft;
        this.text = "";
    }

    private void closeDialog() {
        if (this.innerFi != null) {
            this.innerFi.cancel();
            this.innerFi = null;
        }

        this.none = AccountManagerScreen.Mode_fz.NONE;
        this.text = "";
    }

    private void submitEditor() {
        if (this.editorMicrosoft) {
            this.startMicrosoftSignIn();
        } else {
            String text = this.nickname.text;
            if (!PATTERN.matcher(text).matches()) {
                this.text = "Nickname must be 3-16 letters, digits or _";
                UiSounds.play(UiSounds.Mode_b.CLOSE, 0.8F);
            } else {
                List list2 = this.getList2();

                for (int i = 0; i < list2.size(); i++) {
                    if (i != this.intValue7 && !((Account)list2.get(i)).microsoft() && ((Account)list2.get(i)).name().equalsIgnoreCase(text)) {
                        this.text = text + " is already saved";
                        UiSounds.play(UiSounds.Mode_b.CLOSE, 0.8F);
                        return;
                    }
                }

                Account account = Account.offline(text);
                if (this.intValue7 < 0) {
                    list2.add(account);
                    this.intValue5 = list2.size() - 1;
                } else {
                    list2.set(this.intValue7, account);
                    this.intValue5 = this.intValue7;
                }

                this.rememberCurrentAccount(null);
                this.closeDialog();
            }
        }
    }

    private void openEditor(int var1) {
        this.none = AccountManagerScreen.Mode_fz.EDITOR;
        this.intValue7 = var1;
        this.text = "";
        this.nickname.text = var1 >= 0 ? this.getList2().get(var1).name() : "";
        this.setEditorMicrosoft(var1 < 0 && this.editorMicrosoft);
    }

    private void replaceAccount(Account account) {
        List list2 = this.getList2();

        for (int i = 0; i < list2.size(); i++) {
            if (((Account)list2.get(i)).sameAs(account)) {
                list2.set(i, account);
                this.intValue5 = i;
                return;
            }
        }

        list2.add(account);
        this.intValue5 = list2.size() - 1;
    }

    private void drawProgressDialog(int var1, int var2, long now) {
        float alpha = this.alpha4;
        boolean flagx = !this.text9.isEmpty();
        boolean flag1 = !flagx && !this.url.isEmpty();
        MainMenuScreen.Box box = this.dialogBox(flag1 ? 170.0F : 150.0F);
        this.drawDialogBackground(box, alpha);
        FontRegistry.sf_bold.draw(this.text7, box.x() + 16.0F, box.y() + 14.0F, 13.5F, MainMenuScreen.fade(-1, alpha));
        float y = box.y() + 40.0F;
        if (!flagx) {
            float f2 = (float)now / 160.0F;

            for (int i = 0; i < 3; i++) {
                float f3 = 0.35F + 0.65F * (0.5F + 0.5F * MathHelper.sin((double)(f2 - (float)i * 0.9F)));
                Draw.rect(box.x() + 16.0F + (float)i * 10.0F, y + 2.0F, 6.0F, 6.0F, MainMenuScreen.fade(-1, alpha * f3), 3.0F);
            }

            y += 16.0F;
        }

        for (String text : wrapText(FontRegistry.sf_regular, flagx ? this.text9 : this.text8, 9.5F, box.w() - 32.0F, 3)) {
            FontRegistry.sf_regular.draw(text, box.x() + 16.0F, y, 9.5F, MainMenuScreen.fade(flagx ? -38037 : -1711276033, alpha));
            y += 13.0F;
        }

        float w = 86.0F;
        float y2 = box.y() + box.h() - 20.0F - 14.0F;
        if (flag1) {
            this.drawButton(
                new MainMenuScreen.Box(box.x() + box.w() - 16.0F - w * 2.0F - 6.0F, y2, w, 20.0F),
                "Open page",
                AccountManagerScreen.Mode_ga.PRIMARY,
                true,
                var1,
                var2,
                alpha,
                () -> Util.getOperatingSystem().open(this.url)
            );
        }

        this.drawButton(
            new MainMenuScreen.Box(box.x() + box.w() - 16.0F - w, y2, w, 20.0F),
            flagx ? "Close" : "Cancel",
            AccountManagerScreen.Mode_ga.SECONDARY,
            true,
            var1,
            var2,
            alpha,
            this::closeDialog
        );
    }

    private void drawTextField(AccountManagerScreen.Inner_fy nickname, MainMenuScreen.Box box, long now, float alpha) {
        FontRegistry.sf_medium.draw(nickname.label.toUpperCase(Locale.ROOT), box.x() + 2.0F, box.y() - 13.0F, 8.0F, MainMenuScreen.fade(1728053247, alpha));
        Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(620756991, alpha), 8.0F);
        Draw.outline(box.x(), box.y(), box.w(), box.h(), 1.0F, MainMenuScreen.fade(ColorUtil.replAlpha(ColorUtil.client(), 0.75F), alpha), 8.0F);
        float y = box.y() + (box.h() - FontRegistry.sf_regular.getHeight(10.5F)) / 2.0F;
        if (nickname.text.isEmpty()) {
            FontRegistry.sf_regular.draw(nickname.placeholder, box.x() + 9.0F, y, 10.5F, MainMenuScreen.fade(1157627903, alpha));
        } else {
            FontRegistry.sf_regular.draw(nickname.text, box.x() + 9.0F, y, 10.5F, MainMenuScreen.fade(-1, alpha));
        }

        if (now / 530L % 2L == 0L) {
            float x = box.x() + 9.0F + FontRegistry.sf_regular.getWidth(nickname.text, 10.5F) + 1.0F;
            Draw.rect(x, box.y() + 6.0F, 1.0F, box.h() - 12.0F, MainMenuScreen.fade(-1, alpha));
        }
    }

    private void drawEditorDialog(int var1, int var2, long now) {
        float alpha = this.alpha4;
        boolean flagx = this.intValue7 < 0;
        MainMenuScreen.Box box = this.dialogBox(flagx ? 214.0F : 170.0F);
        this.drawDialogBackground(box, alpha);
        FontRegistry.sf_bold
            .draw(flagx ? "Add account" : "Edit account", box.x() + 16.0F, box.y() + 14.0F, 13.5F, MainMenuScreen.fade(-1, alpha));
        float y = box.y() + 38.0F;
        if (flagx) {
            float w = (box.w() - 36.0F) / 2.0F;
            Draw.rect(box.x() + 14.0F, y - 2.0F, box.w() - 28.0F, 24.0F, MainMenuScreen.fade(352321535, alpha), 12.0F);
            this.drawTypeToggle(
                new MainMenuScreen.Box(box.x() + 16.0F, y, w, 20.0F), "Microsoft", this.editorMicrosoft, var1, var2, alpha, () -> this.setEditorMicrosoft(true)
            );
            this.drawTypeToggle(
                new MainMenuScreen.Box(box.x() + 20.0F + w, y, w, 20.0F), "Offline", !this.editorMicrosoft, var1, var2, alpha, () -> this.setEditorMicrosoft(false)
            );
            y += 50.0F;
        } else {
            y += 18.0F;
        }

        if (this.editorMicrosoft) {
            float y2 = y - 6.0F;

            for (String text : wrapText(
                FontRegistry.sf_regular,
                "Sign in opens microsoft.com/link in your browser with a code. Log in there and Zelesta finishes by itself.",
                9.5F,
                box.w() - 32.0F,
                4
            )) {
                FontRegistry.sf_regular.draw(text, box.x() + 16.0F, y2, 9.5F, MainMenuScreen.fade(-1711276033, alpha));
                y2 += 13.0F;
            }
        } else {
            this.drawTextField(this.nickname, new MainMenuScreen.Box(box.x() + 16.0F, y, box.w() - 32.0F, 24.0F), now, alpha);
            FontRegistry.sf_regular
                .draw(
                    this.text.isEmpty() ? "Works on offline-mode servers only" : this.text,
                    box.x() + 16.0F,
                    y + 24.0F + 8.0F,
                    8.0F,
                    MainMenuScreen.fade(this.text.isEmpty() ? 1728053247 : -38037, alpha)
                );
        }

        float w = 86.0F;
        float y2 = box.y() + box.h() - 20.0F - 14.0F;
        this.drawButton(
            new MainMenuScreen.Box(box.x() + box.w() - 16.0F - w * 2.0F - 6.0F, y2, w, 20.0F),
            "Cancel",
            AccountManagerScreen.Mode_ga.SECONDARY,
            true,
            var1,
            var2,
            alpha,
            this::closeDialog
        );
        this.drawButton(
            new MainMenuScreen.Box(box.x() + box.w() - 16.0F - w, y2, w, 20.0F),
            this.editorMicrosoft ? "Sign in" : "Save",
            AccountManagerScreen.Mode_ga.PRIMARY,
            this.editorMicrosoft || !this.nickname.text.isEmpty(),
            var1,
            var2,
            alpha,
            this::submitEditor
        );
    }

    private static float buttonWidth(String text) {
        return FontRegistry.sf_medium.getWidth(text, 10.0F) + 22.0F;
    }

    private void pasteText(String clipboard) {
        if (!clipboard.isEmpty() && this.nickname.accepts(clipboard)) {
            this.nickname.text = this.nickname.text + clipboard;
            this.text = "";
            UiSounds.play(UiSounds.Mode_b.CHARACTER);
        }
    }

    private void rememberCurrentAccount(Account account) {
        Account account2 = account;
        if (account == null) {
            for (Account account3 : this.getList2()) {
                if (this.isCurrentAccount(account3)) {
                    account2 = account3;
                }
            }
        }

        AccountStorage.save(List.copyOf(this.getList2()), account2);
    }

    private SkinTextures skinFor(Account account) {
        return this.isCurrentAccount(account)
            ? this.map8.computeIfAbsent(account.uuid(), uuid -> this.client.getSkinProvider().supplySkinTextures(this.client.getGameProfile(), true)).get()
            : this.map8.computeIfAbsent(account.uuid(), uuid -> this.client.getSkinProvider().supplySkinTextures(new GameProfile(uuid, account.name()), false)).get();
    }

    private void drawDialogBackground(MainMenuScreen.Box box, float alpha) {
        Draw.rect(this.box.x(), this.box.y(), this.box.w(), this.box.h(), MainMenuScreen.fade(1929379840, alpha), 16.0F);
        Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(-266986974, alpha), 14.0F);
        Draw.glassOutline(box.x(), box.y(), box.w(), box.h(), 1.0F, 14.0F, 0.6F * alpha, 0.0F);
    }

    public void render(DrawContext context, int var2, int var3, float var4) {
        long now = Util.getMeasuringTimeMs();
        long now2 = System.nanoTime();
        this.delta = MathHelper.clamp((float)(now2 - this.lastTime8) / 1.0E9F, 0.0F, 0.1F);
        this.lastTime8 = now2;
        this.alpha3 = MainMenuScreen.approach(this.alpha3, 1.0F, this.delta, 12.0F);
        this.alpha4 = MainMenuScreen.approach(this.alpha4, this.none != AccountManagerScreen.Mode_fz.NONE ? 1.0F : 0.0F, this.delta, 14.0F);
        this.current2 = MainMenuScreen.approach(this.current2, this.hasSelection() ? 1.0F : 0.0F, this.delta, 14.0F);
        this.target = MathHelper.clamp(this.target, 0.0F, this.floatValue65);
        this.current = MainMenuScreen.approach(this.current, this.target, this.delta, 16.0F);
        if (this.lastTime10 != 0L && now - this.lastTime10 > 3000L) {
            this.lastTime10 = 0L;
        }

        if (this.none != AccountManagerScreen.Mode_fz.NONE) {
            this.editor = this.none;
        }

        MainMenuScreen frameHost = MainMenuScreen.frameHost();
        boolean flagx = frameHost != null && VanillaScreenRestyle.menuContext();
        if (flagx) {
            this.box = frameHost.frameBox(this.width, this.height);
            frameHost.renderAccountsFrame(context, var4);
            Render2D.beginGuiOverlay();
        } else {
            boolean renderSharedBackground = MainMenuScreen.renderSharedBackground();
            SceneSnapshot.markNewFrame();
            Render2D.beginGuiOverlay();
            Draw.rect(0.0F, 0.0F, (float)this.width, (float)this.height, renderSharedBackground ? MainMenuScreen.fade(1426063360, this.alpha3) : -15855853);
            this.box = this.panelBox();
            Render2D.glass(
                this.box.x(), this.box.y(), this.box.w(), this.box.h(), 16.0F, 32.0F, this.alpha3, 26.0F, 0.06F, 0.07F, 0.11F, 0.58F * this.alpha3
            );
            GlassBlurRenderer.flush();
            Draw.glassOutline(this.box.x(), this.box.y(), this.box.w(), this.box.h(), 1.0F, 16.0F, 0.5F * this.alpha3, 0.0F);
        }

        this.list4.clear();
        boolean flag2 = this.none == AccountManagerScreen.Mode_fz.NONE;
        this.drawMainPanel(flagx, flag2 ? var2 : -1, flag2 ? var3 : -1);
        if (this.alpha4 > 0.01F) {
            int k = this.list4.size();
            if (this.editor == AccountManagerScreen.Mode_fz.PROGRESS) {
                this.drawProgressDialog(var2, var3, now);
            } else {
                this.drawEditorDialog(var2, var3, now);
            }

            if (this.none != AccountManagerScreen.Mode_fz.NONE) {
                this.list4.subList(0, k).clear();
            } else {
                this.list4.subList(k, this.list4.size()).clear();
            }
        }

        Render2D.endGuiOverlay();
    }

    private void confirmDelete() {
        if (this.lastTime10 == 0L) {
            this.lastTime10 = Util.getMeasuringTimeMs();
        } else {
            this.lastTime10 = 0L;
            this.getList2().remove(this.intValue5);
            this.rememberCurrentAccount(null);
            this.intValue5 = Math.min(this.intValue5, this.getList2().size() - 1);
        }
    }

    public boolean keyPressed(KeyInput keyInput) {
        if (this.none == AccountManagerScreen.Mode_fz.NONE) {
            if (keyInput.key() == 261 && this.hasSelection()) {
                this.confirmDelete();
                return true;
            } else if (keyInput.isEnter() && this.hasSelection() && this.client.world == null) {
                this.switchAccount(this.intValue5);
                return true;
            } else {
                return super.keyPressed(keyInput);
            }
        } else {
            if (keyInput.isEscape()) {
                this.closeDialog();
            } else if (keyInput.isEnter() && this.none == AccountManagerScreen.Mode_fz.EDITOR) {
                this.submitEditor();
            } else if (keyInput.key() == 259 && this.isEditingNickname() && !this.nickname.text.isEmpty()) {
                this.nickname.text = keyInput.hasCtrlOrCmd() ? "" : this.nickname.text.substring(0, this.nickname.text.length() - 1);
                UiSounds.play(UiSounds.Mode_b.CHARACTER_ERASE);
            } else if (keyInput.isPaste() && this.isEditingNickname()) {
                this.pasteText(this.client.keyboard.getClipboard().strip());
            }

            return true;
        }
    }

    public boolean charTyped(CharInput charInput) {
        if (this.isEditingNickname() && charInput.isValidChar()) {
            this.pasteText(charInput.asString());
            return true;
        } else {
            return super.charTyped(charInput);
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (this.none == AccountManagerScreen.Mode_fz.NONE) {
            this.target = MathHelper.clamp(this.target - (float)var7 * 30.0F, 0.0F, this.floatValue65);
        }

        return true;
    }

    public void renderBackground(DrawContext context, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click click, boolean var2) {
        if (click.button() != 0) {
            return super.mouseClicked(click, var2);
        } else {
            MainMenuScreen frameHost = MainMenuScreen.frameHost();
            if (this.none == AccountManagerScreen.Mode_fz.NONE
                && frameHost != null
                && VanillaScreenRestyle.menuContext()
                && frameHost.frameClick(click, var2)) {
                return true;
            } else {
                double d0 = click.x();
                double d1 = click.y();

                for (AccountManagerScreen.Data_go data : List.copyOf(this.list4)) {
                    if (data.box().contains(d0, d1)) {
                        UiSounds.play(UiSounds.Mode_b.PRESS);
                        data.action().run();
                        return true;
                    }
                }

                if (this.none != AccountManagerScreen.Mode_fz.NONE) {
                    return true;
                } else if (this.intValue6 < 0) {
                    return super.mouseClicked(click, var2);
                } else {
                    long now = Util.getMeasuringTimeMs();
                    boolean flagx = this.intValue6 == this.intValue5 && now - this.lastTime9 < 350L;
                    this.intValue5 = this.intValue6;
                    this.lastTime10 = 0L;
                    this.lastTime9 = now;
                    UiSounds.play(UiSounds.Mode_b.TAB, 1.05F);
                    if (flagx && this.client.world == null && !this.isCurrentAccount(this.getList2().get(this.intValue5))) {
                        this.switchAccount(this.intValue5);
                    }

                    return true;
                }
            }
        }
    }

    public void close() {
        this.closeDialog();
        this.client.setScreen(this.screen4);
    }

    public boolean shouldPause() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_go(MainMenuScreen.Box box, Runnable action) {
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_fi {
        private volatile boolean cancelled;

        public void cancel() {
            this.cancelled = true;
        }

        public void finish() {
            AccountManagerScreen.this.innerFi = null;
            AccountManagerScreen.this.none = AccountManagerScreen.Mode_fz.NONE;
            UiSounds.play(UiSounds.Mode_b.OPEN);
        }

        public void error(String text) {
            this.onClient(() -> {
                AccountManagerScreen.this.text9 = text;
                UiSounds.play(UiSounds.Mode_b.CLOSE, 0.8F);
            });
        }

        public boolean cancelled() {
            return this.cancelled;
        }

        public void stage(String text) {
            this.onClient(() -> AccountManagerScreen.this.text8 = text);
        }

        public void onClient(Runnable action) {
            AccountManagerScreen.this.client.execute(() -> {
                if (!this.cancelled && AccountManagerScreen.this.innerFi == this) {
                    action.run();
                }
            });
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_fy {
        public final String label;
        public final String placeholder;
        public final int maxLength;
        public String text = "";

        public Inner_fy(String label, String placeholder, int maxLength) {
            this.label = label;
            this.placeholder = placeholder;
            this.maxLength = maxLength;
        }

        public boolean accepts(String clipboard) {
            return this.text.length() + clipboard.length() <= this.maxLength
                && clipboard.chars().allMatch(var0 -> var0 == 95 || var0 < 128 && Character.isLetterOrDigit(var0));
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_fz {
        NONE,
        EDITOR,
        PROGRESS;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_ga {
        PRIMARY,
        SECONDARY,
        DANGER;
    }
}
