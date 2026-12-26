package zelesta.topka.other.proxy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.config.ConfigPaths;

@Environment(EnvType.CLIENT)
public class ProxyManager {
    private static final Path PATH = ConfigPaths.ROOT.resolve("proxy.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int INT_VALUE = 6000;
    private static final int INT_VALUE_2 = 8;
    private final List<Proxy> proxies = new CopyOnWriteArrayList<>();
    private final ExecutorService executorService = Executors.newFixedThreadPool(8, Thread.ofVirtual().name("zelesta-ProxyTest-", 0L).factory());
    private final AtomicInteger atomicInteger = new AtomicInteger();
    private String text = "";

    public void remove(Proxy var1) {
        if (this.proxies.remove(var1)) {
            if (var1.key().equals(this.text)) {
                this.text = "";
            }

            this.priv_bol();
        }
    }

    public void test(Proxy var1) {
        if (var1.getStatus() != Proxy.Status.CHECKING) {
            this.executorService.execute(() -> {
                this.priv_yok(var1);
                this.priv_bol();
            });
        }
    }

    public boolean clear() {
        if (this.proxies.isEmpty()) {
            return false;
        } else {
            this.proxies.clear();
            this.text = "";
            this.priv_bol();
            return true;
        }
    }

    public boolean add(Proxy var1) {
        if (var1 != null && !this.priv_bbok(var1)) {
            this.proxies.add(0, var1);
            this.priv_aol();
            this.priv_bol();
            return true;
        } else {
            return false;
        }
    }

    public int[] addAll(List<Proxy> var1) {
        int i = 0;
        int j = 0;

        for (Proxy proxy : var1) {
            if (this.priv_bbok(proxy)) {
                j++;
            } else {
                this.proxies.add(0, proxy);
                i++;
            }
        }

        if (i > 0) {
            this.priv_aol();
            this.priv_bol();
        }

        return new int[]{i, j};
    }

    public void init() {
        this.priv_tol();
    }

    public List<Proxy> proxies() {
        return this.proxies;
    }

    public boolean isTesting() {
        return this.atomicInteger.get() > 0;
    }

    public void testAll() {
        if (this.atomicInteger.get() <= 0) {
            ArrayList<Proxy> arraylist = new ArrayList<>(this.proxies);
            if (!arraylist.isEmpty()) {
                this.atomicInteger.set(arraylist.size());

                for (Proxy proxy : arraylist) {
                    if (proxy.getStatus() == Proxy.Status.CHECKING) {
                        this.atomicInteger.decrementAndGet();
                    } else {
                        this.executorService.execute(() -> {
                            try {
                                this.priv_yok(proxy);
                            } finally {
                                if (this.atomicInteger.decrementAndGet() == 0) {
                                    this.priv_bol();
                                }
                            }
                        });
                    }
                }
            }
        }
    }

    private void priv_aol() {
        this.proxies.sort((var0, var1) -> Boolean.compare(var1.isFavorite(), var0.isFavorite()));
    }

    private Proxy priv_col(JsonElement var1) {
        if (var1 != null && var1.isJsonObject()) {
            JsonObject jsonobject = var1.getAsJsonObject();
            String s = priv_jol(jsonobject, "host");
            int i = priv_hol(jsonobject, "port");
            if (!s.isEmpty() && i >= 1 && i <= 65535) {
                Proxy proxy = new Proxy(priv_dol(priv_jol(jsonobject, "type")), s, i, priv_jol(jsonobject, "user"), priv_jol(jsonobject, "pass"));
                proxy.setFavorite(priv_kol(jsonobject, "favorite"));
                proxy.setStatus(priv_qol(priv_jol(jsonobject, "status")));
                proxy.setPing(priv_hol(jsonobject, "ping"));
                return proxy;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private synchronized void priv_bol() {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("active", this.text);
        JsonArray jsonarray = new JsonArray();

        for (Proxy proxy : this.proxies) {
            JsonObject jsonobject1 = new JsonObject();
            jsonobject1.addProperty("type", proxy.getType().name());
            jsonobject1.addProperty("host", proxy.getHost());
            jsonobject1.addProperty("port", proxy.getPort());
            jsonobject1.addProperty("user", proxy.getUser());
            jsonobject1.addProperty("pass", proxy.getPass());
            jsonobject1.addProperty("favorite", proxy.isFavorite());
            jsonobject1.addProperty("status", proxy.getStatus().name());
            jsonobject1.addProperty("ping", proxy.getPing());
            jsonarray.add(jsonobject1);
        }

        jsonobject.add("proxies", jsonarray);

        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(jsonobject), StandardCharsets.UTF_8);
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    private static int priv_hol(JsonObject var0, String var1) {
        return var0.has(var1) && var0.get(var1).isJsonPrimitive() ? var0.get(var1).getAsInt() : 0;
    }

    private static boolean priv_kol(JsonObject var0, String var1) {
        return var0.has(var1) && var0.get(var1).isJsonPrimitive() && var0.get(var1).getAsBoolean();
    }

    private static String priv_jol(JsonObject var0, String var1) {
        return var0.has(var1) && var0.get(var1).isJsonPrimitive() ? var0.get(var1).getAsString() : "";
    }

    private static boolean priv_aaok(Socket var0) throws IOException {
        var0.setSoTimeout(6000);
        OutputStream outputstream = var0.getOutputStream();
        InputStream inputstream = var0.getInputStream();
        outputstream.write(new byte[]{5, 2, 0, 2});
        outputstream.flush();
        int i = inputstream.read();
        int j = inputstream.read();
        return i == 5 && (j == 0 || j == 2);
    }

    private static Proxy.Type priv_dol(String var0) {
        try {
            return Proxy.Type.valueOf(var0);
        } catch (IllegalArgumentException var2) {
            return Proxy.Type.SOCKS5;
        }
    }

    private boolean priv_bbok(Proxy var1) {
        return this.proxies.stream().anyMatch(var1xx -> var1xx.sameEndpoint(var1));
    }

    private synchronized void priv_tol() {
        if (Files.exists(PATH)) {
            try {
                String s = Files.readString(PATH, StandardCharsets.UTF_8);
                if (s.isBlank()) {
                    return;
                }

                JsonObject jsonobject = JsonParser.parseString(s).getAsJsonObject();
                this.text = jsonobject.has("active") && !jsonobject.get("active").isJsonNull() ? jsonobject.get("active").getAsString() : "";
                ArrayList arraylist = new ArrayList();
                if (jsonobject.has("proxies") && jsonobject.get("proxies").isJsonArray()) {
                    for (JsonElement jsonelement : jsonobject.getAsJsonArray("proxies")) {
                        Proxy proxy = this.priv_col(jsonelement);
                        if (proxy != null) {
                            arraylist.add(proxy);
                        }
                    }
                }

                this.proxies.clear();
                this.proxies.addAll(arraylist);
            } catch (IOException | RuntimeException var7) {
                var7.printStackTrace();
            }
        }
    }

    private void priv_yok(Proxy var1) {
        var1.setStatus(Proxy.Status.CHECKING);
        long i = System.currentTimeMillis();

        boolean flag;
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(var1.getHost(), var1.getPort()), 6000);
            flag = var1.getType() != Proxy.Type.SOCKS5 || priv_aaok(socket);
        } catch (IOException var10) {
            flag = false;
        }

        var1.setPing((int)(System.currentTimeMillis() - i));
        var1.setStatus(flag ? Proxy.Status.OK : Proxy.Status.FAIL);
    }

    private static Proxy.Status priv_qol(String var0) {
        try {
            return Proxy.Status.valueOf(var0);
        } catch (IllegalArgumentException var2) {
            return Proxy.Status.UNKNOWN;
        }
    }

    public int countOnline() {
        return (int)this.proxies.stream().filter(var0 -> var0.getStatus() == Proxy.Status.OK).count();
    }

    public void toggleFavorite(Proxy var1) {
        var1.setFavorite(!var1.isFavorite());
        this.priv_aol();
        this.priv_bol();
    }

    public void toggleActive(Proxy var1) {
        this.text = var1.key().equals(this.text) ? "" : var1.key();
        this.priv_bol();
    }

    public int removeFailed() {
        int i = this.proxies.size();
        this.proxies.removeIf(var0 -> !var0.isFavorite() && var0.getStatus() == Proxy.Status.FAIL);
        int j = i - this.proxies.size();
        if (j > 0) {
            if (this.getActive() == null) {
                this.text = "";
            }

            this.priv_bol();
        }

        return j;
    }

    public Proxy getActive() {
        return this.proxies.stream().filter(var1 -> var1.key().equals(this.text)).findFirst().orElse(null);
    }
}
