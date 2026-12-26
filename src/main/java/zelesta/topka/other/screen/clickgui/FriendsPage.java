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
    private static final Pattern PATTERN_2 = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final float FLOAT_VALUE_9 = 18.0F;
    private static final float FLOAT_VALUE_10 = 21.0F;
    private static final float FLOAT_VALUE_11 = 108.0F;
    private final FramePage.Inner_ez innerEz3 = new FramePage.Inner_ez(16);
    private List<FriendsPage.Data_gq> onlinePlayers = List.of();
    private List<FriendsPage.Data_gq> onlinePlayers2 = List.of();
    private List<FriendsPage.Data_gq> list3 = List.of();
    private List<FriendsPage.Data_gq> list4 = List.of();
    private String text = "";
    private long longValue3;
    private long lastTime7;
    private String name2;
    private boolean flag3;
    private boolean flag4;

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
        this.innerEz3.set("");
        this.text = "";
        this.refresh();
        if (!this.flag3) {
            this.flag4 = this.onlinePlayers.isEmpty() && !this.onlinePlayers2.isEmpty();
        }
    }

    private static String serverName() {
        ServerInfo currentServerEntry = MinecraftClient.getInstance().getCurrentServerEntry();
        return currentServerEntry == null ? "This world" : currentServerEntry.address;
    }

    @Override
    public void draw() {
        if (System.currentTimeMillis() >= this.longValue3 || this.onlinePlayers.size() != this.manager().getFriends().size()) {
            this.refresh();
        }

        String text = this.innerEz3.text.strip().toLowerCase(Locale.ROOT);
        if (!text.equals(this.text)) {
            this.text = text;
            this.applyFilter();
            this.toTop();
        }

        this.drawSearchField();
        ScrollBar.panel(this.main, 0.0F, 0.0F, this.s, this.a);
        float f = 4.0F * this.s;
        WindowFrame frame = new WindowFrame(this.main.x() + f, this.main.y() + f, this.main.w() - f * 2.0F, 18.0F * this.s);
        this.segmented("people", frame, List.of("Friends  " + this.list3.size(), "On this server  " + this.list4.size()), this.flag4 ? 1 : 0, var1x -> {
            this.flag4 = var1x == 1;
            this.flag3 = true;
            this.lastTime7 = System.nanoTime();
            this.toTop();
        });
        float y = frame.bottom() + f;
        this.drawGrid(new WindowFrame(frame.x(), y, frame.w(), this.main.bottom() - f - y), this.flag4 ? this.list4 : this.list3);
        this.drawDetails();
    }

    private static String displayName(String name) {
        return displayName(new FriendsPage.Data_gq(name, SkinPreview.online(name)));
    }

    private void addFriend(String name) {
        if (!this.manager().add(name)) {
            this.setStatus("Already a friend.", true);
        } else {
            if (name.equalsIgnoreCase(this.innerEz3.text.strip())) {
                this.innerEz3.set("");
            }

            this.name2 = name;
            this.refresh();
            this.setStatus("Friend added.", false);
        }
    }

    private static String displayName(FriendsPage.Data_gq data) {
        return data.entry() == null ? data.name() : data.entry().getProfile().name();
    }

    private List<FriendsPage.Data_gq> onlinePlayers() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayNetworkHandler networkHandler = client.getNetworkHandler();
        if (networkHandler == null) {
            return List.of();
        } else {
            String username = client.getSession().getUsername();
            ArrayList list = new ArrayList();

            for (PlayerListEntry playerListEntry : networkHandler.getPlayerList()) {
                String nameForScoreboard = playerListEntry.getProfile().name();
                if (nameForScoreboard != null && !nameForScoreboard.equalsIgnoreCase(username) && PATTERN_2.matcher(nameForScoreboard).matches() && !this.manager().isFriend(nameForScoreboard)) {
                    list.add(new FriendsPage.Data_gq(nameForScoreboard, playerListEntry));
                }
            }

            list.sort(Comparator.comparing(FriendsPage.Data_gq::name, String.CASE_INSENSITIVE_ORDER));
            return list;
        }
    }

    private void removeFriend(String nameForScoreboard) {
        boolean flagx = this.manager().remove(nameForScoreboard);
        this.refresh();
        this.setStatus(flagx ? "Friend removed." : "Already removed.", false);
    }

    private FriendManager manager() {
        return Client.get().friendManager();
    }

    private void drawDetails() {
        if (this.name2 == null) {
            Unnamed_Dcx.draw("F", this.side.cx(), this.side.cy() - 9.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.center(
                FontRegistry.sf_medium, "Pick a player", this.side.cx(), this.side.cy() + 7.0F * this.s, 8.4F * this.s, ScrollBar.tint(-1962934273, this.a)
            );
        } else {
            String name = this.name2;
            boolean isFriend = this.manager().isFriend(name);
            PlayerListEntry playerListEntry = SkinPreview.online(name);
            float width = 46.0F * this.s;
            float y = this.side.y() + 20.0F * this.s;
            ScrollBar.card(
                new WindowFrame(this.side.cx() - width / 2.0F - 3.0F * this.s, y - 3.0F * this.s, width + 6.0F * this.s, width + 6.0F * this.s),
                1241513984,
                352321535,
                this.s,
                this.a
            );
            SkinPreview.draw(name, this.side.cx() - width / 2.0F, y, width, 4.5F * this.s, this.a);
            float w = this.side.w() - 20.0F * this.s;
            ScrollBar.center(
                FontRegistry.sf_bold,
                FontRegistry.sf_bold.fit(displayName(name), 9.0F * this.s, w),
                this.side.cx(),
                y + width + 15.0F * this.s,
                9.0F * this.s,
                ScrollBar.tint(-1, this.a)
            );
            String text = isFriend ? "Friend" : "Not a friend";
            float centerY = y + width + 27.0F * this.s;
            float width2 = FontRegistry.sf_regular.getWidth(text, 7.8F * this.s);
            if (playerListEntry != null) {
                Draw.circle(this.side.cx() - width2 / 2.0F - 5.0F * this.s, centerY, 2.0F * this.s, ScrollBar.tint(-10826874, this.a));
            }

            ScrollBar.center(
                FontRegistry.sf_regular,
                text,
                this.side.cx() + (playerListEntry != null ? 2.0F * this.s : 0.0F),
                centerY,
                7.8F * this.s,
                ScrollBar.tint(-1962934273, this.a)
            );
            float x = this.side.x() + 10.0F * this.s;
            float y2 = centerY + 13.0F * this.s;
            this.sectionLabel("DETAILS", x, y2, w);
            y2 += 6.0F * this.s;
            this.infoRow("Status", playerListEntry == null ? "Offline" : "Online", new WindowFrame(x, y2, w, 17.0F * this.s));
            String text2;
            if (playerListEntry == null) {
                text2 = "-";
            } else {
                int latency = playerListEntry.getLatency();
                text2 = latency + " ms";
            }

            this.infoRow("Ping", text2, new WindowFrame(x, y2 + 17.0F * this.s, w, 17.0F * this.s));
            this.infoRow(
                "Game mode",
                playerListEntry != null && playerListEntry.getGameMode() != null ? playerListEntry.getGameMode().getSimpleTranslatableName().getString() : "-",
                new WindowFrame(x, y2 + 34.0F * this.s, w, 17.0F * this.s)
            );
            this.infoRow("Distance", playerListEntry == null ? "-" : distanceText(name), new WindowFrame(x, y2 + 51.0F * this.s, w, 17.0F * this.s));
            this.infoRow("Server", playerListEntry == null ? "-" : serverName(), new WindowFrame(x, y2 + 68.0F * this.s, w, 17.0F * this.s));
            WindowFrame frame = new WindowFrame(x, y2 + 92.0F * this.s, w, 30.0F * this.s);
            ScrollBar.card(frame, 1241513984, 352321535, this.s, this.a);
            Unnamed_Dcx.draw("#18", frame.x() + 9.0F * this.s, frame.cy(), 8.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.label(
                FontRegistry.sf_regular,
                "Combat modules skip",
                frame.x() + 18.0F * this.s,
                frame.cy() - 4.0F * this.s,
                7.8F * this.s,
                frame.w() - 22.0F * this.s,
                ScrollBar.tint(-1107296257, this.a)
            );
            ScrollBar.label(
                FontRegistry.sf_regular,
                "friends on purpose.",
                frame.x() + 18.0F * this.s,
                frame.cy() + 4.5F * this.s,
                7.8F * this.s,
                frame.w() - 22.0F * this.s,
                ScrollBar.tint(-1107296257, this.a)
            );
            this.footerLine();
            WindowFrame frame2 = this.footer(1, 2);
            if (isFriend) {
                this.button("remove", this.footer(0, 2), "#34", "Remove", FramePage.Mode_er.DANGER, () -> this.removeFriend(name));
            } else {
                this.button("befriend", this.footer(0, 2), "#31", "Add friend", FramePage.Mode_er.PRIMARY, () -> this.addFriend(name));
            }

            this.button("copy name", frame2, "#1", "Copy name", FramePage.Mode_er.NORMAL, () -> {
                MinecraftClient.getInstance().keyboard.setClipboard(displayName(name));
                this.setStatus("Name copied.", false);
            });
        }
    }

    private void ensureSelection() {
        List<FriendsPage.Data_gq> list = this.flag4 ? this.list4 : this.list3;
        boolean flagx = list.stream().anyMatch(data -> data.name().equalsIgnoreCase(this.text));
        if (!flagx && !list.isEmpty()) {
            this.selectPlayer(list.getFirst().name());
        } else {
            this.submitName();
        }
    }

    private void selectPlayer(String name) {
        if (!name.equals(this.name2)) {
            this.name2 = name;
            UiSoundPlayer.button();
        }
    }

    private static int latencyColor(int latency) {
        if (latency < 80) {
            return -10826874;
        } else {
            return latency < 180 ? -1522342 : -38045;
        }
    }

    private void drawSearchField() {
        float h = 15.0F * this.s;
        WindowFrame frame = new WindowFrame(this.head.right() - h, this.head.cy() - h / 2.0F, h, h);
        WindowFrame frame2 = new WindowFrame(frame.x() - 4.0F * this.s - 128.0F * this.s, frame.y(), 128.0F * this.s, h);
        this.field(frame2, this.innerEz3, "Find or add a player", "I", this::ensureSelection);
        this.iconButton("add field", frame, "#31", this::submitName);
        this.showStatus(new WindowFrame(this.side.x() + 10.0F * this.s, this.side.bottom() - 49.0F * this.s, this.side.w() - 20.0F * this.s, 12.0F * this.s));
    }

    private void drawRow(FriendsPage.Data_gq data, WindowFrame frame) {
        String text = data.name();
        boolean listening = text.equalsIgnoreCase(this.name2);
        this.rowFill(text, frame, listening);
        float progress = this.hover(text, frame);
        float width = 13.0F * this.s;
        float x = frame.x() + 5.0F * this.s;
        SkinPreview.draw(text, data.entry(), x, frame.cy() - width / 2.0F, width, 2.5F * this.s, this.a * (data.entry() == null ? 0.45F : 1.0F));
        float x2 = x + width + 6.0F * this.s;
        float right = frame.right() - 6.0F * this.s;
        this.action(frame, () -> this.selectPlayer(text));
        if (this.flag4) {
            float f5 = Math.max(progress, listening ? 1.0F : 0.0F);
            WindowFrame frame2 = new WindowFrame(frame.right() - 18.0F * this.s, frame.y(), 18.0F * this.s, frame.h());
            if (f5 > 0.02F) {
                Unnamed_Dcx.draw(
                    "#31",
                    frame2.cx(),
                    frame2.cy(),
                    9.0F * this.s,
                    ScrollBar.tint(ScrollBar.mix(-1962934273, -1, this.hovered(frame2) ? 1.0F : 0.0F), this.a * f5)
                );
                right -= 13.0F * this.s * f5;
            }

            this.action(frame2, () -> this.addFriend(text));
        } else {
            String text2;
            if (data.entry() == null) {
                text2 = "Offline";
            } else {
                int latency = data.entry().getLatency();
                text2 = latency + " ms";
            }

            ScrollBar.right(
                FontRegistry.sf_regular,
                text2,
                right,
                frame.cy(),
                7.8F * this.s,
                ScrollBar.tint(data.entry() == null ? 1728053247 : latencyColor(data.entry().getLatency()), this.a)
            );
            right -= FontRegistry.sf_regular.getWidth(text2, 7.8F * this.s) + 4.0F * this.s;
        }

        int color = data.entry() == null ? -1962934273 : (listening ? -1 : ScrollBar.mix(-1107296257, -1, progress));
        ScrollBar.label(FontRegistry.sf_medium, displayName(data), x2, frame.cy(), 8.6F * this.s, right - x2, ScrollBar.tint(color, this.a));
    }

    private void refresh() {
        this.longValue3 = System.currentTimeMillis() + 1000L;
        this.onlinePlayers = this.manager()
            .getFriends()
            .stream()
            .map(name -> new FriendsPage.Data_gq(name, SkinPreview.online(name)))
            .sorted(
                Comparator.<FriendsPage.Data_gq>comparingInt(data -> data.entry() == null ? 1 : 0)
                    .thenComparing(FriendsPage.Data_gq::name, String.CASE_INSENSITIVE_ORDER)
            )
            .toList();
        this.onlinePlayers2 = this.onlinePlayers();
        this.applyFilter();
        if (this.name2 == null) {
            this.name2 = !this.onlinePlayers.isEmpty() ? this.onlinePlayers.getFirst().name() : (this.onlinePlayers2.isEmpty() ? null : this.onlinePlayers2.getFirst().name());
        }
    }

    private void drawEmptyState(WindowFrame windowFrame) {
        float centerY = windowFrame.y() + windowFrame.h() * 0.4F;
        boolean flagx = MinecraftClient.getInstance().getNetworkHandler() != null;
        String text;
        if (!this.text.isEmpty()) {
            String text2 = this.innerEz3.text.strip();
            text = "No match for \"" + text2 + "\"";
        } else {
            text = !this.flag4 ? "No friends yet" : (flagx ? "Nobody else here" : "Not connected");
        }

        String text2 = !this.text.isEmpty()
            ? "Press Enter to add this name as a friend."
            : (!this.flag4 ? "Pick someone on this server or type a name." : (flagx ? "Other players show up here." : "Join a world to see players."));
        Unnamed_Dcx.draw(this.flag4 ? "M" : "F", windowFrame.cx(), centerY - 16.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
        ScrollBar.center(FontRegistry.sf_medium, text, windowFrame.cx(), centerY, 8.4F * this.s, ScrollBar.tint(-1107296257, this.a));
        ScrollBar.center(FontRegistry.sf_regular, text2, windowFrame.cx(), centerY + 12.0F * this.s, 7.8F * this.s, ScrollBar.tint(-1962934273, this.a));
    }

    private static String distanceText(String name) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null && client.player != null) {
            for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
                if (name.equalsIgnoreCase(player.getGameProfile().name())) {
                    int distance = Math.round(client.player.distanceTo(player));
                    return distance + " blocks";
                }
            }

            return "Out of range";
        } else {
            return "-";
        }
    }

    private void applyFilter() {
        this.list3 = this.filter(this.onlinePlayers);
        this.list4 = this.filter(this.onlinePlayers2);
    }

    private void drawGrid(WindowFrame window, List<FriendsPage.Data_gq> list) {
        int i = Math.max(1, (int)(window.w() / (108.0F * this.s)));
        float f = 2.0F * this.s;
        float w = (window.w() - f * (float)(i - 1)) / (float)i;
        float h = 21.0F * this.s;
        float f3 = this.listOffset(new WindowFrame(window.x(), window.y(), window.w() - 0.6F * this.s, window.h()), (float)((list.size() + i - 1) / i) * h);
        float clamped = Math.clamp((float)(System.nanoTime() - this.lastTime7) / 2.2E8F, 0.0F, 1.0F);
        float f5 = 1.0F - (1.0F - clamped) * (1.0F - clamped) * (1.0F - clamped);
        float f6 = (1.0F - f5) * (this.flag4 ? 14.0F : -14.0F) * this.s;
        float a = this.a;
        this.a *= f5;
        this.beginClip(window);
        if (list.isEmpty()) {
            this.drawEmptyState(new WindowFrame(window.x() + f6, window.y(), window.w(), window.h()));
        }

        int j = (int)(f3 / h) * i;
        int k = Math.min(list.size(), ((int)((f3 + window.h()) / h) + 1) * i);

        for (int l = j; l < k; l++) {
            this.drawRow(list.get(l), new WindowFrame(window.x() + (float)(l % i) * (w + f) + f6, window.y() + (float)(l / i) * h - f3, w, h));
        }

        this.endClip();
        this.a = a;
    }

    private List<FriendsPage.Data_gq> filter(List<FriendsPage.Data_gq> onlinePlayers) {
        return this.text.isEmpty()
            ? onlinePlayers
            : onlinePlayers.stream()
                .filter(data -> data.name().toLowerCase(Locale.ROOT).contains(this.text))
                .sorted(Comparator.comparingInt(data -> data.name().toLowerCase(Locale.ROOT).startsWith(this.text) ? 0 : 1))
                .toList();
    }

    private void submitName() {
        String text = this.innerEz3.text.strip();
        if (!PATTERN_2.matcher(text).matches()) {
            this.setStatus("Not a valid name.", true);
        } else {
            this.addFriend(text);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gq(String name, PlayerListEntry entry) {
    }
}
