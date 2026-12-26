package zelesta.topka.other.screen.clickgui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.engine.Client;
import zelesta.topka.other.manager.FriendManager;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class FriendsPage extends FramePage {
    private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final float FLOAT_VALUE = 18.0F;
    private static final float FLOAT_VALUE_2 = 21.0F;
    private static final float FLOAT_VALUE_3 = 108.0F;
    private final FramePage.Inner_ez innerEz = new FramePage.Inner_ez(16);
    private List<FriendsPage.Data_gq> list = List.of();
    private List<FriendsPage.Data_gq> list2 = List.of();
    private List<FriendsPage.Data_gq> list3 = List.of();
    private List<FriendsPage.Data_gq> list4 = List.of();
    private String text = "";
    private long longValue;
    private long longValue2;
    private String text2;
    private boolean flag;
    private boolean flag2;

    @Override
    public String icon() {
        return "F";
    }

    @Override
    public String title() {
        return "Friends";
    }

    @Override
    public void opened() {
        super.opened();
        this.innerEz.set("");
        this.text = "";
        this.priv_fqj();
        if (!this.flag) {
            this.flag2 = this.list.isEmpty() && !this.list2.isEmpty();
        }
    }

    private static String priv_jqk() {
        ServerInfo serverinfo = MinecraftClient.getInstance().getCurrentServerEntry();
        return serverinfo == null ? "This world" : serverinfo.address;
    }

    @Override
    public void draw() {
        if (System.currentTimeMillis() >= this.longValue || this.list.size() != this.priv_gqj().getFriends().size()) {
            this.priv_fqj();
        }

        String s = this.innerEz.text.strip().toLowerCase(Locale.ROOT);
        if (!s.equals(this.text)) {
            this.text = s;
            this.priv_wqj();
            this.toTop();
        }

        this.priv_aqk();
        ScrollBar.panel(this.main, 0.0F, 0.0F, this.s, this.a);
        float f = 4.0F * this.s;
        WindowFrame windowframe = new WindowFrame(this.main.x() + f, this.main.y() + f, this.main.w() - f * 2.0F, 18.0F * this.s);
        this.segmented("people", windowframe, List.of("Friends  " + this.list3.size(), "On this server  " + this.list4.size()), this.flag2 ? 1 : 0, var1x -> {
            this.flag2 = var1x == 1;
            this.flag = true;
            this.longValue2 = System.nanoTime();
            this.toTop();
        });
        float f1 = windowframe.bottom() + f;
        this.priv_yqj(new WindowFrame(windowframe.x(), f1, windowframe.w(), this.main.bottom() - f - f1), this.flag2 ? this.list4 : this.list3);
        this.priv_bqk();
    }

    private static String priv_mqj(String var0) {
        return priv_nqj(new FriendsPage.Data_gq(var0, SkinPreview.online(var0)));
    }

    private void priv_qqk(String var1) {
        if (!this.priv_gqj().add(var1)) {
            this.setStatus("Already a friend.", true);
        } else {
            if (var1.equalsIgnoreCase(this.innerEz.text.strip())) {
                this.innerEz.set("");
            }

            this.text2 = var1;
            this.priv_fqj();
            this.setStatus("Friend added.", false);
        }
    }

    private static String priv_nqj(FriendsPage.Data_gq var0) {
        return var0.entry() == null ? var0.name() : var0.entry().getProfile().name();
    }

    private List<FriendsPage.Data_gq> priv_pqj() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ClientPlayNetworkHandler clientplaynetworkhandler = minecraftclient.getNetworkHandler();
        if (clientplaynetworkhandler == null) {
            return List.of();
        } else {
            String s = minecraftclient.getSession().getUsername();
            ArrayList arraylist = new ArrayList();

            for (PlayerListEntry playerlistentry : clientplaynetworkhandler.getPlayerList()) {
                String s1 = playerlistentry.getProfile().name();
                if (s1 != null && !s1.equalsIgnoreCase(s) && PATTERN.matcher(s1).matches() && !this.priv_gqj().isFriend(s1)) {
                    arraylist.add(new FriendsPage.Data_gq(s1, playerlistentry));
                }
            }

            arraylist.sort(Comparator.comparing(FriendsPage.Data_gq::name, String.CASE_INSENSITIVE_ORDER));
            return arraylist;
        }
    }

    private void priv_rqk(String var1) {
        boolean flagx = this.priv_gqj().remove(var1);
        this.priv_fqj();
        this.setStatus(flagx ? "Friend removed." : "Already removed.", false);
    }

    private FriendManager priv_gqj() {
        return Client.get().friendManager();
    }

    private void priv_bqk() {
        if (this.text2 == null) {
            Unnamed_Dcx.draw("F", this.side.cx(), this.side.cy() - 9.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.center(
                FontRegistry.sf_medium, "Pick a player", this.side.cx(), this.side.cy() + 7.0F * this.s, 8.4F * this.s, ScrollBar.tint(-1962934273, this.a)
            );
        } else {
            String s = this.text2;
            boolean flagx = this.priv_gqj().isFriend(s);
            PlayerListEntry playerlistentry = SkinPreview.online(s);
            float f = 46.0F * this.s;
            float f1 = this.side.y() + 20.0F * this.s;
            ScrollBar.card(
                new WindowFrame(this.side.cx() - f / 2.0F - 3.0F * this.s, f1 - 3.0F * this.s, f + 6.0F * this.s, f + 6.0F * this.s),
                1241513984,
                352321535,
                this.s,
                this.a
            );
            SkinPreview.draw(s, this.side.cx() - f / 2.0F, f1, f, 4.5F * this.s, this.a);
            float f2 = this.side.w() - 20.0F * this.s;
            ScrollBar.center(
                FontRegistry.sf_bold,
                FontRegistry.sf_bold.fit(priv_mqj(s), 9.0F * this.s, f2),
                this.side.cx(),
                f1 + f + 15.0F * this.s,
                9.0F * this.s,
                ScrollBar.tint(-1, this.a)
            );
            String s1 = flagx ? "Friend" : "Not a friend";
            float f3 = f1 + f + 27.0F * this.s;
            float f4 = FontRegistry.sf_regular.getWidth(s1, 7.8F * this.s);
            if (playerlistentry != null) {
                Draw.circle(this.side.cx() - f4 / 2.0F - 5.0F * this.s, f3, 2.0F * this.s, ScrollBar.tint(-10826874, this.a));
            }

            ScrollBar.center(
                FontRegistry.sf_regular,
                s1,
                this.side.cx() + (playerlistentry != null ? 2.0F * this.s : 0.0F),
                f3,
                7.8F * this.s,
                ScrollBar.tint(-1962934273, this.a)
            );
            float f5 = this.side.x() + 10.0F * this.s;
            float f6 = f3 + 13.0F * this.s;
            this.sectionLabel("DETAILS", f5, f6, f2);
            f6 += 6.0F * this.s;
            this.infoRow("Status", playerlistentry == null ? "Offline" : "Online", new WindowFrame(f5, f6, f2, 17.0F * this.s));
            String s2;
            if (playerlistentry == null) {
                s2 = "-";
            } else {
                int i = playerlistentry.getLatency();
                s2 = i + " ms";
            }

            this.infoRow("Ping", s2, new WindowFrame(f5, f6 + 17.0F * this.s, f2, 17.0F * this.s));
            this.infoRow(
                "Game mode",
                playerlistentry != null && playerlistentry.getGameMode() != null ? playerlistentry.getGameMode().getSimpleTranslatableName().getString() : "-",
                new WindowFrame(f5, f6 + 34.0F * this.s, f2, 17.0F * this.s)
            );
            this.infoRow("Distance", playerlistentry == null ? "-" : priv_cqk(s), new WindowFrame(f5, f6 + 51.0F * this.s, f2, 17.0F * this.s));
            this.infoRow("Server", playerlistentry == null ? "-" : priv_jqk(), new WindowFrame(f5, f6 + 68.0F * this.s, f2, 17.0F * this.s));
            WindowFrame windowframe = new WindowFrame(f5, f6 + 92.0F * this.s, f2, 30.0F * this.s);
            ScrollBar.card(windowframe, 1241513984, 352321535, this.s, this.a);
            Unnamed_Dcx.draw("#18", windowframe.x() + 9.0F * this.s, windowframe.cy(), 8.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.label(
                FontRegistry.sf_regular,
                "Combat modules skip",
                windowframe.x() + 18.0F * this.s,
                windowframe.cy() - 4.0F * this.s,
                7.8F * this.s,
                windowframe.w() - 22.0F * this.s,
                ScrollBar.tint(-1107296257, this.a)
            );
            ScrollBar.label(
                FontRegistry.sf_regular,
                "friends on purpose.",
                windowframe.x() + 18.0F * this.s,
                windowframe.cy() + 4.5F * this.s,
                7.8F * this.s,
                windowframe.w() - 22.0F * this.s,
                ScrollBar.tint(-1107296257, this.a)
            );
            this.footerLine();
            WindowFrame windowframe1 = this.footer(1, 2);
            if (flagx) {
                this.button("remove", this.footer(0, 2), "#34", "Remove", FramePage.Mode_er.DANGER, () -> this.priv_rqk(s));
            } else {
                this.button("befriend", this.footer(0, 2), "#31", "Add friend", FramePage.Mode_er.PRIMARY, () -> this.priv_qqk(s));
            }

            this.button("copy name", windowframe1, "#1", "Copy name", FramePage.Mode_er.NORMAL, () -> {
                MinecraftClient.getInstance().keyboard.setClipboard(priv_mqj(s));
                this.setStatus("Name copied.", false);
            });
        }
    }

    private void priv_kqk() {
        List<FriendsPage.Data_gq> listx = this.flag2 ? this.list4 : this.list3;
        boolean flagx = listx.stream().anyMatch(var1x -> var1x.name().equalsIgnoreCase(this.text));
        if (!flagx && !listx.isEmpty()) {
            this.priv_hqk(listx.getFirst().name());
        } else {
            this.priv_dqk();
        }
    }

    private void priv_hqk(String var1) {
        if (!var1.equals(this.text2)) {
            this.text2 = var1;
            UiSoundPlayer.button();
        }
    }

    private static int priv_tqk(int var0) {
        if (var0 < 80) {
            return -10826874;
        } else {
            return var0 < 180 ? -1522342 : -38045;
        }
    }

    private void priv_aqk() {
        float f = 15.0F * this.s;
        WindowFrame windowframe = new WindowFrame(this.head.right() - f, this.head.cy() - f / 2.0F, f, f);
        WindowFrame windowframe1 = new WindowFrame(windowframe.x() - 4.0F * this.s - 128.0F * this.s, windowframe.y(), 128.0F * this.s, f);
        this.field(windowframe1, this.innerEz, "Find or add a player", "I", this::priv_kqk);
        this.iconButton("add field", windowframe, "#31", this::priv_dqk);
        this.showStatus(new WindowFrame(this.side.x() + 10.0F * this.s, this.side.bottom() - 49.0F * this.s, this.side.w() - 20.0F * this.s, 12.0F * this.s));
    }

    private void priv_aaqj(FriendsPage.Data_gq var1, WindowFrame var2) {
        String s = var1.name();
        boolean flagx = s.equalsIgnoreCase(this.text2);
        this.rowFill(s, var2, flagx);
        float f = this.hover(s, var2);
        float f1 = 13.0F * this.s;
        float f2 = var2.x() + 5.0F * this.s;
        SkinPreview.draw(s, var1.entry(), f2, var2.cy() - f1 / 2.0F, f1, 2.5F * this.s, this.a * (var1.entry() == null ? 0.45F : 1.0F));
        float f3 = f2 + f1 + 6.0F * this.s;
        float f4 = var2.right() - 6.0F * this.s;
        this.action(var2, () -> this.priv_hqk(s));
        if (this.flag2) {
            float f5 = Math.max(f, flagx ? 1.0F : 0.0F);
            WindowFrame windowframe = new WindowFrame(var2.right() - 18.0F * this.s, var2.y(), 18.0F * this.s, var2.h());
            if (f5 > 0.02F) {
                Unnamed_Dcx.draw(
                    "#31",
                    windowframe.cx(),
                    windowframe.cy(),
                    9.0F * this.s,
                    ScrollBar.tint(ScrollBar.mix(-1962934273, -1, this.hovered(windowframe) ? 1.0F : 0.0F), this.a * f5)
                );
                f4 -= 13.0F * this.s * f5;
            }

            this.action(windowframe, () -> this.priv_qqk(s));
        } else {
            String s2;
            if (var1.entry() == null) {
                s2 = "Offline";
            } else {
                int i = var1.entry().getLatency();
                s2 = i + " ms";
            }

            ScrollBar.right(
                FontRegistry.sf_regular,
                s2,
                f4,
                var2.cy(),
                7.8F * this.s,
                ScrollBar.tint(var1.entry() == null ? 1728053247 : priv_tqk(var1.entry().getLatency()), this.a)
            );
            f4 -= FontRegistry.sf_regular.getWidth(s2, 7.8F * this.s) + 4.0F * this.s;
        }

        int j = var1.entry() == null ? -1962934273 : (flagx ? -1 : ScrollBar.mix(-1107296257, -1, f));
        ScrollBar.label(FontRegistry.sf_medium, priv_nqj(var1), f3, var2.cy(), 8.6F * this.s, f4 - f3, ScrollBar.tint(j, this.a));
    }

    private void priv_fqj() {
        this.longValue = System.currentTimeMillis() + 1000L;
        this.list = this.priv_gqj()
            .getFriends()
            .stream()
            .map(var0 -> new FriendsPage.Data_gq(var0, SkinPreview.online(var0)))
            .sorted(
                Comparator.<FriendsPage.Data_gq>comparingInt(var0 -> var0.entry() == null ? 1 : 0)
                    .thenComparing(FriendsPage.Data_gq::name, String.CASE_INSENSITIVE_ORDER)
            )
            .toList();
        this.list2 = this.priv_pqj();
        this.priv_wqj();
        if (this.text2 == null) {
            this.text2 = !this.list.isEmpty() ? this.list.getFirst().name() : (this.list2.isEmpty() ? null : this.list2.getFirst().name());
        }
    }

    private void priv_bbqj(WindowFrame var1) {
        float f = var1.y() + var1.h() * 0.4F;
        boolean flagx = MinecraftClient.getInstance().getNetworkHandler() != null;
        String s3;
        if (!this.text.isEmpty()) {
            String s2 = this.innerEz.text.strip();
            s3 = "No match for \"" + s2 + "\"";
        } else {
            s3 = !this.flag2 ? "No friends yet" : (flagx ? "Nobody else here" : "Not connected");
        }

        String s1 = !this.text.isEmpty()
            ? "Press Enter to add this name as a friend."
            : (!this.flag2 ? "Pick someone on this server or type a name." : (flagx ? "Other players show up here." : "Join a world to see players."));
        Unnamed_Dcx.draw(this.flag2 ? "M" : "F", var1.cx(), f - 16.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
        ScrollBar.center(FontRegistry.sf_medium, s3, var1.cx(), f, 8.4F * this.s, ScrollBar.tint(-1107296257, this.a));
        ScrollBar.center(FontRegistry.sf_regular, s1, var1.cx(), f + 12.0F * this.s, 7.8F * this.s, ScrollBar.tint(-1962934273, this.a));
    }

    private static String priv_cqk(String var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.world != null && minecraftclient.player != null) {
            for (AbstractClientPlayerEntity abstractclientplayerentity : minecraftclient.world.getPlayers()) {
                if (var0.equalsIgnoreCase(abstractclientplayerentity.getGameProfile().name())) {
                    int i = Math.round(minecraftclient.player.distanceTo(abstractclientplayerentity));
                    return i + " blocks";
                }
            }

            return "Out of range";
        } else {
            return "-";
        }
    }

    private void priv_wqj() {
        this.list3 = this.priv_lqj(this.list);
        this.list4 = this.priv_lqj(this.list2);
    }

    private void priv_yqj(WindowFrame var1, List<FriendsPage.Data_gq> var2) {
        int i = Math.max(1, (int)(var1.w() / (108.0F * this.s)));
        float f = 2.0F * this.s;
        float f1 = (var1.w() - f * (float)(i - 1)) / (float)i;
        float f2 = 21.0F * this.s;
        float f3 = this.listOffset(new WindowFrame(var1.x(), var1.y(), var1.w() - 0.6F * this.s, var1.h()), (float)((var2.size() + i - 1) / i) * f2);
        float f4 = Math.clamp((float)(System.nanoTime() - this.longValue2) / 2.2E8F, 0.0F, 1.0F);
        float f5 = 1.0F - (1.0F - f4) * (1.0F - f4) * (1.0F - f4);
        float f6 = (1.0F - f5) * (this.flag2 ? 14.0F : -14.0F) * this.s;
        float f7 = this.a;
        this.a *= f5;
        this.beginClip(var1);
        if (var2.isEmpty()) {
            this.priv_bbqj(new WindowFrame(var1.x() + f6, var1.y(), var1.w(), var1.h()));
        }

        int j = (int)(f3 / f2) * i;
        int k = Math.min(var2.size(), ((int)((f3 + var1.h()) / f2) + 1) * i);

        for (int l = j; l < k; l++) {
            this.priv_aaqj(var2.get(l), new WindowFrame(var1.x() + (float)(l % i) * (f1 + f) + f6, var1.y() + (float)(l / i) * f2 - f3, f1, f2));
        }

        this.endClip();
        this.a = f7;
    }

    private List<FriendsPage.Data_gq> priv_lqj(List<FriendsPage.Data_gq> var1) {
        return this.text.isEmpty()
            ? var1
            : var1.stream()
                .filter(var1x -> var1x.name().toLowerCase(Locale.ROOT).contains(this.text))
                .sorted(Comparator.comparingInt(var1x -> var1x.name().toLowerCase(Locale.ROOT).startsWith(this.text) ? 0 : 1))
                .toList();
    }

    private void priv_dqk() {
        String s = this.innerEz.text.strip();
        if (!PATTERN.matcher(s).matches()) {
            this.setStatus("Not a valid name.", true);
        } else {
            this.priv_qqk(s);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gq(String name, PlayerListEntry entry) {
    }
}
