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
    private static final Logger LOGGER = LoggerFactory.getLogger("client/AccountManager");
    private static final Executor EXECUTOR = Executors.newSingleThreadExecutor(var0 -> {
        Thread thread = new Thread(var0, "zelesta-accounts");
        thread.setDaemon(true);
        return thread;
    });
    private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private static final int INT_VALUE = -1;
    private static final int INT_VALUE_2 = -1711276033;
    private static final int INT_VALUE_3 = 1728053247;
    private static final int INT_VALUE_4 = -38037;
    private static final float FLOAT_VALUE = 16.0F;
    private static final float FLOAT_VALUE_2 = 44.0F;
    private static final float FLOAT_VALUE_3 = 64.0F;
    private static final float FLOAT_VALUE_4 = 12.0F;
    private static final float FLOAT_VALUE_5 = 8.0F;
    private static final float FLOAT_VALUE_6 = 168.0F;
    private static final float FLOAT_VALUE_7 = 32.0F;
    private static final float FLOAT_VALUE_8 = 36.0F;
    private static final float FLOAT_VALUE_9 = 15.0F;
    private static final float FLOAT_VALUE_10 = 20.0F;
    private static final float FLOAT_VALUE_11 = 24.0F;
    private static final float FLOAT_VALUE_12 = 280.0F;
    private static final long LONG_VALUE = 3000L;
    private static final long LONG_VALUE_2 = 350L;
    private final Screen screen;
    private final Map<UUID, Supplier<SkinTextures>> map = new HashMap<>();
    private final List<AccountManagerScreen.Data_go> list = new ArrayList<>();
    private final AccountManagerScreen.Inner_fy nickname = new AccountManagerScreen.Inner_fy("Nickname", "Steve_123", 16);
    private final List<Account> list2 = new ArrayList<>(AccountStorage.load().accounts());
    private long longValue = System.nanoTime();
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private MainMenuScreen.Box box = new MainMenuScreen.Box(0.0F, 0.0F, 0.0F, 0.0F);
    private int intValue = -1;
    private int intValue2 = -1;
    private long longValue2;
    private long longValue3;
    private AccountManagerScreen.Mode_fz modeFz = AccountManagerScreen.Mode_fz.NONE;
    private AccountManagerScreen.Mode_fz modeFz2 = AccountManagerScreen.Mode_fz.EDITOR;
    private int intValue3 = -1;
    private boolean flag = true;
    private String text = "";
    private AccountManagerScreen.Inner_fi innerFi;
    private String text2 = "";
    private String text3 = "";
    private String text4 = "";
    private String text5 = "";

    private MainMenuScreen.Box priv_son() {
        float f = Math.min((float)this.width - 40.0F, 600.0F);
        float f1 = Math.min((float)this.height - 40.0F, 380.0F);
        return new MainMenuScreen.Box(((float)this.width - f) / 2.0F, ((float)this.height - f1) / 2.0F, f, f1);
    }

    public AccountManagerScreen(Screen var1) {
        super(Text.literal("Accounts"));
        this.screen = var1;
    }

    private MainMenuScreen.Box priv_xon(MainMenuScreen.Box var1) {
        return new MainMenuScreen.Box(var1.x() + 16.0F, var1.y() + 16.0F + 44.0F, var1.w() - 32.0F, var1.h() - 32.0F - 44.0F);
    }

    private MainMenuScreen.Box priv_eon(MainMenuScreen.Box var1) {
        return new MainMenuScreen.Box(var1.x(), var1.y(), var1.w(), var1.h() - 40.0F * this.floatValue7);
    }

    private boolean priv_von() {
        return this.intValue >= 0 && this.intValue < this.getList2().size();
    }

    private MainMenuScreen.Box priv_uon(MainMenuScreen.Box var1, int var2) {
        int i = priv_ion(var1);
        float f = (var1.w() - 8.0F * (float)(i - 1)) / (float)i;
        return new MainMenuScreen.Box(var1.x() + (float)(var2 % i) * (f + 8.0F), var1.y() + (float)(var2 / i) * 72.0F - this.floatValue4, f, 64.0F);
    }

    private static int priv_ion(MainMenuScreen.Box var0) {
        return Math.max(1, (int)((var0.w() + 8.0F) / 176.0F));
    }

    private List<Account> getList2() {
        return this.list2;
    }

    private boolean priv_zon(Account var1) {
        return var1.uuid().equals(this.client.getSession().getUuidOrNull());
    }

    private MainMenuScreen.Box priv_aaon(float var1) {
        return new MainMenuScreen.Box(
            this.box.x() + (this.box.w() - 280.0F) / 2.0F,
            this.box.y() + (this.box.h() - var1) / 2.0F + (1.0F - MainMenuScreen.easeOut(this.floatValue3)) * 12.0F,
            280.0F,
            var1
        );
    }

    private static List<String> priv_too(Font var0, String var1, float var2, float var3, int var4) {
        ArrayList arraylist = new ArrayList();
        StringBuilder stringbuilder = new StringBuilder();

        for (String s : var1.split(" ")) {
            String s3;
            if (stringbuilder.isEmpty()) {
                s3 = s;
            } else {
                String s2 = String.valueOf(stringbuilder);
                s3 = s2 + " " + s;
            }

            if (!stringbuilder.isEmpty() && var0.getWidth(s3, var2) > var3) {
                arraylist.add(stringbuilder.toString());
                stringbuilder.setLength(0);
                stringbuilder.append(s);
            } else {
                stringbuilder.setLength(0);
                stringbuilder.append(s3);
            }
        }

        if (!stringbuilder.isEmpty()) {
            arraylist.add(stringbuilder.toString());
        }

        return (List<String>)(arraylist.size() > var4 ? arraylist.subList(0, var4) : arraylist);
    }

    private void priv_soo(int var1) {
        if (this.client.world == null) {
            Account account = this.getList2().get(var1);
            String s = account.name();
            AccountManagerScreen.Inner_fi accountmanagerscreen$inner_fi = this.priv_qoo("Signing in as " + s);
            accountmanagerscreen$inner_fi.stage(account.microsoft() ? "Checking the Microsoft session…" : "Switching account…");
            EXECUTOR.execute(() -> {
                try {
                    Account account1 = account.microsoft() && !account.accessValid() ? MicrosoftAuth.renew(account) : account;
                    if (accountmanagerscreen$inner_fi.cancelled()) {
                        return;
                    }

                    SessionSwitcher.apply(this.client, account1).whenComplete((var3x, var4xx) -> accountmanagerscreen$inner_fi.onClient(() -> {
                            if (var4xx != null) {
                                LOGGER.warn("Session switch failed", var4xx);
                                String sx = priv_ioo(var4xx);
                                accountmanagerscreen$inner_fi.error("Couldn't switch the session. " + sx);
                            } else {
                                this.priv_zoo(account1);
                                this.priv_eoo(account1);
                                accountmanagerscreen$inner_fi.finish();
                            }
                        }));
                } catch (MicrosoftAuth.Inner_ig var4x) {
                    accountmanagerscreen$inner_fi.error(MicrosoftAuth.describe(var4x.getMessage()));
                } catch (InterruptedException var5) {
                    Thread.currentThread().interrupt();
                } catch (IOException | RuntimeException var6) {
                    LOGGER.warn("Account sign-in failed", var6);
                    accountmanagerscreen$inner_fi.error(MicrosoftAuth.describe("NETWORK"));
                }
            });
        }
    }

    private static String priv_ioo(Throwable var0) {
        Throwable throwable = var0;

        while (throwable.getCause() != null) {
            throwable = throwable.getCause();
        }

        return throwable.getMessage() == null ? throwable.getClass().getSimpleName() : throwable.getMessage();
    }

    private void priv_lon(MainMenuScreen.Box var1, Account var2, int var3, int var4, float var5) {
        boolean flagx = this.client.world == null && !this.priv_zon(var2);
        String s = this.priv_zon(var2) ? "In use" : "Use";
        String s1 = this.longValue3 != 0L ? "Confirm delete" : "Delete";
        boolean flag1 = !var2.microsoft();
        float f = 8.0F + priv_mon(s) + 6.0F + priv_mon(s1) + 6.0F + (flag1 ? priv_mon("Edit") + 6.0F : 0.0F) + 2.0F;
        float f1 = var1.x() + (var1.w() - f) / 2.0F;
        float f2 = var1.y() + var1.h() - 32.0F + (1.0F - var5) * 12.0F;
        Draw.rect(f1, f2, f, 32.0F, MainMenuScreen.fade(973078528, var5), 16.0F);
        Draw.glassOutline(f1, f2, f, 32.0F, 1.0F, 16.0F, 0.6F * var5, 0.4F);
        float f3 = f2 + 6.0F;
        float f4 = f1 + 8.0F;
        this.priv_yon(
            new MainMenuScreen.Box(f4, f3, priv_mon(s), 20.0F),
            s,
            AccountManagerScreen.Mode_ga.PRIMARY,
            flagx,
            var3,
            var4,
            var5,
            () -> this.priv_soo(this.intValue)
        );
        f4 += priv_mon(s) + 6.0F;
        if (flag1) {
            this.priv_yon(
                new MainMenuScreen.Box(f4, f3, priv_mon("Edit"), 20.0F),
                "Edit",
                AccountManagerScreen.Mode_ga.SECONDARY,
                true,
                var3,
                var4,
                var5,
                () -> this.priv_hoo(this.intValue)
            );
            f4 += priv_mon("Edit") + 6.0F;
        }

        this.priv_yon(new MainMenuScreen.Box(f4, f3, priv_mon(s1), 20.0F), s1, AccountManagerScreen.Mode_ga.DANGER, true, var3, var4, var5, this::priv_xoo);
    }

    private void priv_aoo(MainMenuScreen.Box var1, String var2, boolean var3, int var4, int var5, float var6, Runnable var7) {
        boolean flagx = var1.contains((double)var4, (double)var5);
        int i = ColorUtil.client();
        if (var3) {
            Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), MainMenuScreen.fade(ColorUtil.replAlpha(i, 0.32F), var6), var1.h() / 2.0F);
            Draw.outline(var1.x(), var1.y(), var1.w(), var1.h(), 1.0F, MainMenuScreen.fade(ColorUtil.replAlpha(i, 0.7F), var6), var1.h() / 2.0F);
        } else if (flagx) {
            Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), MainMenuScreen.fade(452984831, var6), var1.h() / 2.0F);
        }

        FontRegistry.sf_medium
            .drawCentered(
                var2,
                var1.x() + var1.w() / 2.0F,
                var1.y() + (var1.h() - FontRegistry.sf_medium.getHeight(10.0F)) / 2.0F,
                10.0F,
                MainMenuScreen.fade(var3 ? -1 : -1711276033, var6)
            );
        this.list.add(new AccountManagerScreen.Data_go(var1, var7));
    }

    private void priv_roo() {
        AccountManagerScreen.Inner_fi accountmanagerscreen$inner_fi = this.priv_qoo("Microsoft sign in");
        accountmanagerscreen$inner_fi.stage("Starting sign-in…");
        EXECUTOR.execute(() -> {
            try (MicrosoftAuth.Begin microsoftauth$begin = MicrosoftAuth.begin()) {
                accountmanagerscreen$inner_fi.onClient(() -> {
                    this.text5 = microsoftauth$begin.url();
                    this.text3 = "Your browser opened the Microsoft sign-in page. Sign in there and Zelesta finishes by itself.";
                    Util.getOperatingSystem().open(this.text5);
                });
                Account account = microsoftauth$begin.finish(accountmanagerscreen$inner_fi::cancelled);
                accountmanagerscreen$inner_fi.onClient(() -> {
                    this.priv_zoo(account);
                    this.priv_eoo(null);
                    accountmanagerscreen$inner_fi.finish();
                });
            } catch (MicrosoftAuth.Inner_ig var7) {
                if (!"CANCELLED".equals(var7.getMessage())) {
                    accountmanagerscreen$inner_fi.error(MicrosoftAuth.describe(var7.getMessage()));
                }
            } catch (InterruptedException var8) {
                Thread.currentThread().interrupt();
            } catch (IOException | RuntimeException var9) {
                LOGGER.warn("Microsoft sign-in failed", var9);
                accountmanagerscreen$inner_fi.error(MicrosoftAuth.describe("NETWORK"));
            }
        });
    }

    private void priv_yon(MainMenuScreen.Box var1, String var2, AccountManagerScreen.Mode_ga var3, boolean var4, int var5, int var6, float var7, Runnable var8) {
        boolean flagx = var4 && var1.contains((double)var5, (double)var6);
        float f = var7 * (var4 ? 1.0F : 0.45F);
        boolean flag1 = var3 == AccountManagerScreen.Mode_ga.DANGER;
        int i = flag1 ? -38037 : ColorUtil.client();
        boolean flag2 = var3 == AccountManagerScreen.Mode_ga.PRIMARY || flag1 && this.longValue3 != 0L;
        int j = !flag2 && !flagx ? 352321535 : ColorUtil.replAlpha(i, flagx ? 0.34F : 0.22F);
        int k = !flag2 && !flagx ? 654311423 : ColorUtil.replAlpha(i, 0.6F);
        float f1 = var1.h() / 2.0F;
        Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), MainMenuScreen.fade(j, f), f1);
        Draw.outline(var1.x(), var1.y(), var1.w(), var1.h(), 1.0F, MainMenuScreen.fade(k, f), f1);
        int l = flag1 && (flagx || this.longValue3 != 0L) ? -38037 : -1;
        FontRegistry.sf_medium
            .drawCentered(
                var2, var1.x() + var1.w() / 2.0F, var1.y() + (var1.h() - FontRegistry.sf_medium.getHeight(10.0F)) / 2.0F, 10.0F, MainMenuScreen.fade(l, f)
            );
        if (var4) {
            this.list.add(new AccountManagerScreen.Data_go(var1, var8));
        }
    }

    private static float priv_won(float var0, float var1, String var2, int var3, int var4, float var5) {
        float f = FontRegistry.sf_regular.getWidth(var2, 8.5F) + 12.0F;
        Draw.rect(var0, var1, f, 15.0F, MainMenuScreen.fade(var4, var5), 7.5F);
        FontRegistry.sf_regular.draw(var2, var0 + 6.0F, var1 + (15.0F - FontRegistry.sf_regular.getHeight(8.5F)) / 2.0F, 8.5F, MainMenuScreen.fade(var3, var5));
        return var0 + f;
    }

    private void priv_pon(Account var1, MainMenuScreen.Box var2, boolean var3, boolean var4, float var5, int var6) {
        if (var3) {
            Draw.glow(var2.x(), var2.y(), var2.w(), var2.h(), MainMenuScreen.fade(ColorUtil.replAlpha(var6, 0.35F), var5), 12.0F, 10.0F, 0.8F);
        }

        Draw.rect(var2.x(), var2.y(), var2.w(), var2.h(), MainMenuScreen.fade(var4 ? 452984831 : 234881023, var5), 12.0F);
        float f = var2.x() + 12.0F;
        float f1 = var2.y() + (var2.h() - 36.0F) / 2.0F;
        Identifier identifier = this.priv_non(var1).body().texturePath();
        Draw.texture(identifier, f, f1, 36.0F, 36.0F, 0.125F, 0.125F, 0.25F, 0.25F, MainMenuScreen.fade(-1, var5), 1.0F, 9.0F, FilterMode.NEAREST);
        Draw.texture(identifier, f, f1, 36.0F, 36.0F, 0.625F, 0.125F, 0.75F, 0.25F, MainMenuScreen.fade(-1, var5), 1.0F, 9.0F, FilterMode.NEAREST);
        boolean flagx = this.priv_zon(var1);
        float f2 = f + 36.0F + 10.0F;
        float f3 = var2.x() + var2.w() - 12.0F;
        if (flagx) {
            float f4 = 6.0F;
            Draw.glow(f3 - f4, var2.y() + 12.0F, f4, f4, MainMenuScreen.fade(ColorUtil.replAlpha(var6, 0.5F), var5), f4 / 2.0F, 6.0F, 0.8F);
            Draw.rect(f3 - f4, var2.y() + 12.0F, f4, f4, MainMenuScreen.fade(var6, var5), f4 / 2.0F);
            f3 -= f4 + 8.0F;
        }

        float f8 = FontRegistry.sf_bold.getHeight(11.5F);
        float f5 = var2.y() + (var2.h() - (f8 + 6.0F + 15.0F)) / 2.0F;
        float f6 = f5 + f8 + 6.0F;
        FontRegistry.sf_bold.draw(MainMenuScreen.ellipsize(FontRegistry.sf_bold, var1.name(), 11.5F, f3 - f2), f2, f5, 11.5F, MainMenuScreen.fade(-1, var5));
        boolean flag1 = var1.microsoft();
        float f7 = priv_won(f2, f6, flag1 ? "Microsoft" : "Offline", flag1 ? -1711276033 : 1728053247, 620756991, var5);
        if (flagx) {
            priv_won(f7 + 5.0F, f6, "In use", var6, ColorUtil.replAlpha(var6, 0.2F), var5);
        }

        int i = var3 ? var6 : (var4 ? 1090519039 : 419430399);
        Draw.outline(var2.x(), var2.y(), var2.w(), var2.h(), var3 ? 1.5F : 1.0F, MainMenuScreen.fade(i, var5), 12.0F);
    }

    private boolean priv_uoo() {
        return this.modeFz == AccountManagerScreen.Mode_fz.EDITOR && !this.flag;
    }

    private AccountManagerScreen.Inner_fi priv_qoo(String var1) {
        this.priv_koo();
        this.innerFi = new AccountManagerScreen.Inner_fi();
        this.text2 = var1;
        this.text3 = "";
        this.text4 = "";
        this.text5 = "";
        this.modeFz = AccountManagerScreen.Mode_fz.PROGRESS;
        return this.innerFi;
    }

    private void priv_gon(boolean var1, int var2, int var3) {
        float f = MainMenuScreen.easeOut(this.floatValue2);
        MainMenuScreen.Box mainmenuscreen$box = new MainMenuScreen.Box(this.box.x() + (1.0F - f) * 30.0F, this.box.y(), this.box.w(), this.box.h());
        List listx = this.getList2();
        int i = ColorUtil.client();
        float f1 = mainmenuscreen$box.y() + 16.0F;
        FontRegistry.sf_bold.draw("Accounts", mainmenuscreen$box.x() + 16.0F, f1, 17.0F, MainMenuScreen.fade(-1, f));
        String s = "Signed in as ";
        FontRegistry.sf_regular.draw(s, mainmenuscreen$box.x() + 16.0F, f1 + 21.0F, 9.5F, MainMenuScreen.fade(1728053247, f));
        FontRegistry.sf_medium
            .draw(
                this.client.getSession().getUsername(),
                mainmenuscreen$box.x() + 16.0F + FontRegistry.sf_regular.getWidth(s, 9.5F),
                f1 + 21.0F,
                9.5F,
                MainMenuScreen.fade(i, f)
            );
        if (!var1) {
            float f2 = priv_mon("Back");
            this.priv_yon(
                new MainMenuScreen.Box(mainmenuscreen$box.x() + mainmenuscreen$box.w() - 16.0F - f2, f1 + 2.0F, f2, 20.0F),
                "Back",
                AccountManagerScreen.Mode_ga.SECONDARY,
                true,
                var2,
                var3,
                f,
                this::close
            );
        }

        MainMenuScreen.Box mainmenuscreen$box3 = this.priv_xon(mainmenuscreen$box);
        MainMenuScreen.Box mainmenuscreen$box1 = this.priv_eon(mainmenuscreen$box3);
        int j = priv_ion(mainmenuscreen$box1);
        int k = (listx.size() + j) / j;
        this.floatValue6 = Math.max(0.0F, (float)k * 72.0F - 8.0F - mainmenuscreen$box1.h());
        this.intValue2 = -1;
        RenderStateGuard.enable(mainmenuscreen$box1.x() - 6.0F, mainmenuscreen$box1.y(), mainmenuscreen$box1.w() + 12.0F, mainmenuscreen$box1.h());
        this.priv_fon(this.priv_uon(mainmenuscreen$box1, 0), mainmenuscreen$box1, var2, var3, f, i);

        for (int l = 0; l < listx.size(); l++) {
            MainMenuScreen.Box mainmenuscreen$box2 = this.priv_uon(mainmenuscreen$box1, l + 1);
            if (!(mainmenuscreen$box2.y() + mainmenuscreen$box2.h() < mainmenuscreen$box1.y())
                && !(mainmenuscreen$box2.y() > mainmenuscreen$box1.y() + mainmenuscreen$box1.h())) {
                boolean flagx = mainmenuscreen$box1.contains((double)var2, (double)var3) && mainmenuscreen$box2.contains((double)var2, (double)var3);
                if (flagx) {
                    this.intValue2 = l;
                }

                this.priv_pon((Account)listx.get(l), mainmenuscreen$box2, l == this.intValue, flagx, f, i);
            }
        }

        RenderStateGuard.disable();
        if (listx.isEmpty()) {
            MainMenuScreen.Box mainmenuscreen$box4 = this.priv_uon(mainmenuscreen$box1, 0);
            FontRegistry.sf_regular
                .draw(
                    "Add a Microsoft or offline account to get started",
                    mainmenuscreen$box4.x() + mainmenuscreen$box4.w() + 14.0F,
                    mainmenuscreen$box4.y() + (mainmenuscreen$box4.h() - FontRegistry.sf_regular.getHeight(9.5F)) / 2.0F,
                    9.5F,
                    MainMenuScreen.fade(1728053247, f)
                );
        }

        if (this.floatValue7 > 0.01F && this.priv_von()) {
            this.priv_lon(mainmenuscreen$box3, (Account)listx.get(this.intValue), var2, var3, f * this.floatValue7);
        }
    }

    private void priv_fon(MainMenuScreen.Box var1, MainMenuScreen.Box var2, int var3, int var4, float var5, int var6) {
        boolean flagx = var2.contains((double)var3, (double)var4) && var1.contains((double)var3, (double)var4);
        Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), MainMenuScreen.fade(flagx ? ColorUtil.replAlpha(var6, 0.14F) : 150994943, var5), 12.0F);
        Draw.outline(var1.x(), var1.y(), var1.w(), var1.h(), 1.0F, MainMenuScreen.fade(flagx ? var6 : 721420287, var5), 12.0F);
        float f = var1.x() + var1.w() / 2.0F;
        float f1 = FontRegistry.sf_medium.getHeight(10.5F);
        float f2 = var1.y() + (var1.h() - (20.0F + f1)) / 2.0F + 7.0F;
        int i = flagx ? var6 : -1711276033;
        Draw.rect(f - 7.0F, f2 - 1.0F, 14.0F, 2.0F, MainMenuScreen.fade(i, var5), 1.0F);
        Draw.rect(f - 1.0F, f2 - 7.0F, 2.0F, 14.0F, MainMenuScreen.fade(i, var5), 1.0F);
        FontRegistry.sf_medium.drawCentered("Add account", f, f2 + 13.0F, 10.5F, MainMenuScreen.fade(flagx ? -1 : -1711276033, var5));
        this.list.add(new AccountManagerScreen.Data_go(var1, () -> this.priv_hoo(-1)));
    }

    private void priv_joo(boolean var1) {
        this.flag = var1;
        this.text = "";
    }

    private void priv_koo() {
        if (this.innerFi != null) {
            this.innerFi.cancel();
            this.innerFi = null;
        }

        this.modeFz = AccountManagerScreen.Mode_fz.NONE;
        this.text = "";
    }

    private void priv_doo() {
        if (this.flag) {
            this.priv_roo();
        } else {
            String s = this.nickname.text;
            if (!PATTERN.matcher(s).matches()) {
                this.text = "Nickname must be 3-16 letters, digits or _";
                UiSounds.play(UiSounds.Mode_b.CLOSE, 0.8F);
            } else {
                List listx = this.getList2();

                for (int i = 0; i < listx.size(); i++) {
                    if (i != this.intValue3 && !((Account)listx.get(i)).microsoft() && ((Account)listx.get(i)).name().equalsIgnoreCase(s)) {
                        this.text = s + " is already saved";
                        UiSounds.play(UiSounds.Mode_b.CLOSE, 0.8F);
                        return;
                    }
                }

                Account account = Account.offline(s);
                if (this.intValue3 < 0) {
                    listx.add(account);
                    this.intValue = listx.size() - 1;
                } else {
                    listx.set(this.intValue3, account);
                    this.intValue = this.intValue3;
                }

                this.priv_eoo(null);
                this.priv_koo();
            }
        }
    }

    private void priv_hoo(int var1) {
        this.modeFz = AccountManagerScreen.Mode_fz.EDITOR;
        this.intValue3 = var1;
        this.text = "";
        this.nickname.text = var1 >= 0 ? this.getList2().get(var1).name() : "";
        this.priv_joo(var1 < 0 && this.flag);
    }

    private void priv_zoo(Account var1) {
        List listx = this.getList2();

        for (int i = 0; i < listx.size(); i++) {
            if (((Account)listx.get(i)).sameAs(var1)) {
                listx.set(i, var1);
                this.intValue = i;
                return;
            }
        }

        listx.add(var1);
        this.intValue = listx.size() - 1;
    }

    private void priv_boo(int var1, int var2, long var3) {
        float f = this.floatValue3;
        boolean flagx = !this.text4.isEmpty();
        boolean flag1 = !flagx && !this.text5.isEmpty();
        MainMenuScreen.Box mainmenuscreen$box = this.priv_aaon(flag1 ? 170.0F : 150.0F);
        this.priv_oon(mainmenuscreen$box, f);
        FontRegistry.sf_bold.draw(this.text2, mainmenuscreen$box.x() + 16.0F, mainmenuscreen$box.y() + 14.0F, 13.5F, MainMenuScreen.fade(-1, f));
        float f1 = mainmenuscreen$box.y() + 40.0F;
        if (!flagx) {
            float f2 = (float)var3 / 160.0F;

            for (int i = 0; i < 3; i++) {
                float f3 = 0.35F + 0.65F * (0.5F + 0.5F * MathHelper.sin((double)(f2 - (float)i * 0.9F)));
                Draw.rect(mainmenuscreen$box.x() + 16.0F + (float)i * 10.0F, f1 + 2.0F, 6.0F, 6.0F, MainMenuScreen.fade(-1, f * f3), 3.0F);
            }

            f1 += 16.0F;
        }

        for (String s : priv_too(FontRegistry.sf_regular, flagx ? this.text4 : this.text3, 9.5F, mainmenuscreen$box.w() - 32.0F, 3)) {
            FontRegistry.sf_regular.draw(s, mainmenuscreen$box.x() + 16.0F, f1, 9.5F, MainMenuScreen.fade(flagx ? -38037 : -1711276033, f));
            f1 += 13.0F;
        }

        float f4 = 86.0F;
        float f5 = mainmenuscreen$box.y() + mainmenuscreen$box.h() - 20.0F - 14.0F;
        if (flag1) {
            this.priv_yon(
                new MainMenuScreen.Box(mainmenuscreen$box.x() + mainmenuscreen$box.w() - 16.0F - f4 * 2.0F - 6.0F, f5, f4, 20.0F),
                "Open page",
                AccountManagerScreen.Mode_ga.PRIMARY,
                true,
                var1,
                var2,
                f,
                () -> Util.getOperatingSystem().open(this.text5)
            );
        }

        this.priv_yon(
            new MainMenuScreen.Box(mainmenuscreen$box.x() + mainmenuscreen$box.w() - 16.0F - f4, f5, f4, 20.0F),
            flagx ? "Close" : "Cancel",
            AccountManagerScreen.Mode_ga.SECONDARY,
            true,
            var1,
            var2,
            f,
            this::priv_koo
        );
    }

    private void priv_coo(AccountManagerScreen.Inner_fy var1, MainMenuScreen.Box var2, long var3, float var5) {
        FontRegistry.sf_medium.draw(var1.label.toUpperCase(Locale.ROOT), var2.x() + 2.0F, var2.y() - 13.0F, 8.0F, MainMenuScreen.fade(1728053247, var5));
        Draw.rect(var2.x(), var2.y(), var2.w(), var2.h(), MainMenuScreen.fade(620756991, var5), 8.0F);
        Draw.outline(var2.x(), var2.y(), var2.w(), var2.h(), 1.0F, MainMenuScreen.fade(ColorUtil.replAlpha(ColorUtil.client(), 0.75F), var5), 8.0F);
        float f = var2.y() + (var2.h() - FontRegistry.sf_regular.getHeight(10.5F)) / 2.0F;
        if (var1.text.isEmpty()) {
            FontRegistry.sf_regular.draw(var1.placeholder, var2.x() + 9.0F, f, 10.5F, MainMenuScreen.fade(1157627903, var5));
        } else {
            FontRegistry.sf_regular.draw(var1.text, var2.x() + 9.0F, f, 10.5F, MainMenuScreen.fade(-1, var5));
        }

        if (var3 / 530L % 2L == 0L) {
            float f1 = var2.x() + 9.0F + FontRegistry.sf_regular.getWidth(var1.text, 10.5F) + 1.0F;
            Draw.rect(f1, var2.y() + 6.0F, 1.0F, var2.h() - 12.0F, MainMenuScreen.fade(-1, var5));
        }
    }

    private void priv_bbon(int var1, int var2, long var3) {
        float f = this.floatValue3;
        boolean flagx = this.intValue3 < 0;
        MainMenuScreen.Box mainmenuscreen$box = this.priv_aaon(flagx ? 214.0F : 170.0F);
        this.priv_oon(mainmenuscreen$box, f);
        FontRegistry.sf_bold
            .draw(flagx ? "Add account" : "Edit account", mainmenuscreen$box.x() + 16.0F, mainmenuscreen$box.y() + 14.0F, 13.5F, MainMenuScreen.fade(-1, f));
        float f1 = mainmenuscreen$box.y() + 38.0F;
        if (flagx) {
            float f2 = (mainmenuscreen$box.w() - 36.0F) / 2.0F;
            Draw.rect(mainmenuscreen$box.x() + 14.0F, f1 - 2.0F, mainmenuscreen$box.w() - 28.0F, 24.0F, MainMenuScreen.fade(352321535, f), 12.0F);
            this.priv_aoo(
                new MainMenuScreen.Box(mainmenuscreen$box.x() + 16.0F, f1, f2, 20.0F), "Microsoft", this.flag, var1, var2, f, () -> this.priv_joo(true)
            );
            this.priv_aoo(
                new MainMenuScreen.Box(mainmenuscreen$box.x() + 20.0F + f2, f1, f2, 20.0F), "Offline", !this.flag, var1, var2, f, () -> this.priv_joo(false)
            );
            f1 += 50.0F;
        } else {
            f1 += 18.0F;
        }

        if (this.flag) {
            float f3 = f1 - 6.0F;

            for (String s : priv_too(
                FontRegistry.sf_regular,
                "Sign in opens microsoft.com/link in your browser with a code. Log in there and Zelesta finishes by itself.",
                9.5F,
                mainmenuscreen$box.w() - 32.0F,
                4
            )) {
                FontRegistry.sf_regular.draw(s, mainmenuscreen$box.x() + 16.0F, f3, 9.5F, MainMenuScreen.fade(-1711276033, f));
                f3 += 13.0F;
            }
        } else {
            this.priv_coo(this.nickname, new MainMenuScreen.Box(mainmenuscreen$box.x() + 16.0F, f1, mainmenuscreen$box.w() - 32.0F, 24.0F), var3, f);
            FontRegistry.sf_regular
                .draw(
                    this.text.isEmpty() ? "Works on offline-mode servers only" : this.text,
                    mainmenuscreen$box.x() + 16.0F,
                    f1 + 24.0F + 8.0F,
                    8.0F,
                    MainMenuScreen.fade(this.text.isEmpty() ? 1728053247 : -38037, f)
                );
        }

        float f4 = 86.0F;
        float f5 = mainmenuscreen$box.y() + mainmenuscreen$box.h() - 20.0F - 14.0F;
        this.priv_yon(
            new MainMenuScreen.Box(mainmenuscreen$box.x() + mainmenuscreen$box.w() - 16.0F - f4 * 2.0F - 6.0F, f5, f4, 20.0F),
            "Cancel",
            AccountManagerScreen.Mode_ga.SECONDARY,
            true,
            var1,
            var2,
            f,
            this::priv_koo
        );
        this.priv_yon(
            new MainMenuScreen.Box(mainmenuscreen$box.x() + mainmenuscreen$box.w() - 16.0F - f4, f5, f4, 20.0F),
            this.flag ? "Sign in" : "Save",
            AccountManagerScreen.Mode_ga.PRIMARY,
            this.flag || !this.nickname.text.isEmpty(),
            var1,
            var2,
            f,
            this::priv_doo
        );
    }

    private static float priv_mon(String var0) {
        return FontRegistry.sf_medium.getWidth(var0, 10.0F) + 22.0F;
    }

    private void priv_voo(String var1) {
        if (!var1.isEmpty() && this.nickname.accepts(var1)) {
            this.nickname.text = this.nickname.text + var1;
            this.text = "";
            UiSounds.play(UiSounds.Mode_b.CHARACTER);
        }
    }

    private void priv_eoo(Account var1) {
        Account account = var1;
        if (var1 == null) {
            for (Account account1 : this.getList2()) {
                if (this.priv_zon(account1)) {
                    account = account1;
                }
            }
        }

        AccountStorage.save(List.copyOf(this.getList2()), account);
    }

    private SkinTextures priv_non(Account var1) {
        return this.priv_zon(var1)
            ? this.map.computeIfAbsent(var1.uuid(), var1x -> this.client.getSkinProvider().supplySkinTextures(this.client.getGameProfile(), true)).get()
            : this.map.computeIfAbsent(var1.uuid(), var2 -> this.client.getSkinProvider().supplySkinTextures(new GameProfile(var2, var1.name()), false)).get();
    }

    private void priv_oon(MainMenuScreen.Box var1, float var2) {
        Draw.rect(this.box.x(), this.box.y(), this.box.w(), this.box.h(), MainMenuScreen.fade(1929379840, var2), 16.0F);
        Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), MainMenuScreen.fade(-266986974, var2), 14.0F);
        Draw.glassOutline(var1.x(), var1.y(), var1.w(), var1.h(), 1.0F, 14.0F, 0.6F * var2, 0.0F);
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        long i = Util.getMeasuringTimeMs();
        long j = System.nanoTime();
        this.floatValue = MathHelper.clamp((float)(j - this.longValue) / 1.0E9F, 0.0F, 0.1F);
        this.longValue = j;
        this.floatValue2 = MainMenuScreen.approach(this.floatValue2, 1.0F, this.floatValue, 12.0F);
        this.floatValue3 = MainMenuScreen.approach(this.floatValue3, this.modeFz != AccountManagerScreen.Mode_fz.NONE ? 1.0F : 0.0F, this.floatValue, 14.0F);
        this.floatValue7 = MainMenuScreen.approach(this.floatValue7, this.priv_von() ? 1.0F : 0.0F, this.floatValue, 14.0F);
        this.floatValue5 = MathHelper.clamp(this.floatValue5, 0.0F, this.floatValue6);
        this.floatValue4 = MainMenuScreen.approach(this.floatValue4, this.floatValue5, this.floatValue, 16.0F);
        if (this.longValue3 != 0L && i - this.longValue3 > 3000L) {
            this.longValue3 = 0L;
        }

        if (this.modeFz != AccountManagerScreen.Mode_fz.NONE) {
            this.modeFz2 = this.modeFz;
        }

        MainMenuScreen mainmenuscreen = MainMenuScreen.frameHost();
        boolean flagx = mainmenuscreen != null && VanillaScreenRestyle.menuContext();
        if (flagx) {
            this.box = mainmenuscreen.frameBox(this.width, this.height);
            mainmenuscreen.renderAccountsFrame(var1, var4);
            Render2D.beginGuiOverlay();
        } else {
            boolean flag1 = MainMenuScreen.renderSharedBackground();
            SceneSnapshot.markNewFrame();
            Render2D.beginGuiOverlay();
            Draw.rect(0.0F, 0.0F, (float)this.width, (float)this.height, flag1 ? MainMenuScreen.fade(1426063360, this.floatValue2) : -15855853);
            this.box = this.priv_son();
            Render2D.glass(
                this.box.x(), this.box.y(), this.box.w(), this.box.h(), 16.0F, 32.0F, this.floatValue2, 26.0F, 0.06F, 0.07F, 0.11F, 0.58F * this.floatValue2
            );
            GlassBlurRenderer.flush();
            Draw.glassOutline(this.box.x(), this.box.y(), this.box.w(), this.box.h(), 1.0F, 16.0F, 0.5F * this.floatValue2, 0.0F);
        }

        this.list.clear();
        boolean flag2 = this.modeFz == AccountManagerScreen.Mode_fz.NONE;
        this.priv_gon(flagx, flag2 ? var2 : -1, flag2 ? var3 : -1);
        if (this.floatValue3 > 0.01F) {
            int k = this.list.size();
            if (this.modeFz2 == AccountManagerScreen.Mode_fz.PROGRESS) {
                this.priv_boo(var2, var3, i);
            } else {
                this.priv_bbon(var2, var3, i);
            }

            if (this.modeFz != AccountManagerScreen.Mode_fz.NONE) {
                this.list.subList(0, k).clear();
            } else {
                this.list.subList(k, this.list.size()).clear();
            }
        }

        Render2D.endGuiOverlay();
    }

    private void priv_xoo() {
        if (this.longValue3 == 0L) {
            this.longValue3 = Util.getMeasuringTimeMs();
        } else {
            this.longValue3 = 0L;
            this.getList2().remove(this.intValue);
            this.priv_eoo(null);
            this.intValue = Math.min(this.intValue, this.getList2().size() - 1);
        }
    }

    public boolean keyPressed(KeyInput var1) {
        if (this.modeFz == AccountManagerScreen.Mode_fz.NONE) {
            if (var1.key() == 261 && this.priv_von()) {
                this.priv_xoo();
                return true;
            } else if (var1.isEnter() && this.priv_von() && this.client.world == null) {
                this.priv_soo(this.intValue);
                return true;
            } else {
                return super.keyPressed(var1);
            }
        } else {
            if (var1.isEscape()) {
                this.priv_koo();
            } else if (var1.isEnter() && this.modeFz == AccountManagerScreen.Mode_fz.EDITOR) {
                this.priv_doo();
            } else if (var1.key() == 259 && this.priv_uoo() && !this.nickname.text.isEmpty()) {
                this.nickname.text = var1.hasCtrlOrCmd() ? "" : this.nickname.text.substring(0, this.nickname.text.length() - 1);
                UiSounds.play(UiSounds.Mode_b.CHARACTER_ERASE);
            } else if (var1.isPaste() && this.priv_uoo()) {
                this.priv_voo(this.client.keyboard.getClipboard().strip());
            }

            return true;
        }
    }

    public boolean charTyped(CharInput var1) {
        if (this.priv_uoo() && var1.isValidChar()) {
            this.priv_voo(var1.asString());
            return true;
        } else {
            return super.charTyped(var1);
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (this.modeFz == AccountManagerScreen.Mode_fz.NONE) {
            this.floatValue5 = MathHelper.clamp(this.floatValue5 - (float)var7 * 30.0F, 0.0F, this.floatValue6);
        }

        return true;
    }

    public void renderBackground(DrawContext var1, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click var1, boolean var2) {
        if (var1.button() != 0) {
            return super.mouseClicked(var1, var2);
        } else {
            MainMenuScreen mainmenuscreen = MainMenuScreen.frameHost();
            if (this.modeFz == AccountManagerScreen.Mode_fz.NONE
                && mainmenuscreen != null
                && VanillaScreenRestyle.menuContext()
                && mainmenuscreen.frameClick(var1, var2)) {
                return true;
            } else {
                double d0 = var1.x();
                double d1 = var1.y();

                for (AccountManagerScreen.Data_go accountmanagerscreen$data_go : List.copyOf(this.list)) {
                    if (accountmanagerscreen$data_go.box().contains(d0, d1)) {
                        UiSounds.play(UiSounds.Mode_b.PRESS);
                        accountmanagerscreen$data_go.action().run();
                        return true;
                    }
                }

                if (this.modeFz != AccountManagerScreen.Mode_fz.NONE) {
                    return true;
                } else if (this.intValue2 < 0) {
                    return super.mouseClicked(var1, var2);
                } else {
                    long i = Util.getMeasuringTimeMs();
                    boolean flagx = this.intValue2 == this.intValue && i - this.longValue2 < 350L;
                    this.intValue = this.intValue2;
                    this.longValue3 = 0L;
                    this.longValue2 = i;
                    UiSounds.play(UiSounds.Mode_b.TAB, 1.05F);
                    if (flagx && this.client.world == null && !this.priv_zon(this.getList2().get(this.intValue))) {
                        this.priv_soo(this.intValue);
                    }

                    return true;
                }
            }
        }
    }

    public void close() {
        this.priv_koo();
        this.client.setScreen(this.screen);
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
            AccountManagerScreen.this.modeFz = AccountManagerScreen.Mode_fz.NONE;
            UiSounds.play(UiSounds.Mode_b.OPEN);
        }

        public void error(String var1) {
            this.onClient(() -> {
                AccountManagerScreen.this.text4 = var1;
                UiSounds.play(UiSounds.Mode_b.CLOSE, 0.8F);
            });
        }

        public boolean cancelled() {
            return this.cancelled;
        }

        public void stage(String var1) {
            this.onClient(() -> AccountManagerScreen.this.text3 = var1);
        }

        public void onClient(Runnable var1) {
            AccountManagerScreen.this.client.execute(() -> {
                if (!this.cancelled && AccountManagerScreen.this.innerFi == this) {
                    var1.run();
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

        public Inner_fy(String var1, String var2, int var3) {
            this.label = var1;
            this.placeholder = var2;
            this.maxLength = var3;
        }

        public boolean accepts(String var1) {
            return this.text.length() + var1.length() <= this.maxLength
                && var1.chars().allMatch(var0 -> var0 == 95 || var0 < 128 && Character.isLetterOrDigit(var0));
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
