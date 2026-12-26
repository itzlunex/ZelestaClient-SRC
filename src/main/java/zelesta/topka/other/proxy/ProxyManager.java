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

    public void remove(Proxy proxy) {
        if (this.proxies.remove(proxy)) {
            if (proxy.key().equals(this.text)) {
                this.text = "";
            }

            this.save();
        }
    }

    public void test(Proxy proxy) {
        if (proxy.getStatus() != Proxy.Status.CHECKING) {
            this.executorService.execute(() -> {
                this.testProxy(proxy);
                this.save();
            });
        }
    }

    public boolean clear() {
        if (this.proxies.isEmpty()) {
            return false;
        } else {
            this.proxies.clear();
            this.text = "";
            this.save();
            return true;
        }
    }

    public boolean add(Proxy proxy) {
        if (proxy != null && !this.containsEndpoint(proxy)) {
            this.proxies.add(0, proxy);
            this.sortProxies();
            this.save();
            return true;
        } else {
            return false;
        }
    }

    public int[] addAll(List<Proxy> list) {
        int i = 0;
        int j = 0;

        for (Proxy proxy : list) {
            if (this.containsEndpoint(proxy)) {
                j++;
            } else {
                this.proxies.add(0, proxy);
                i++;
            }
        }

        if (i > 0) {
            this.sortProxies();
            this.save();
        }

        return new int[]{i, j};
    }

    public void init() {
        this.load();
    }

    public List<Proxy> proxies() {
        return this.proxies;
    }

    public boolean isTesting() {
        return this.atomicInteger.get() > 0;
    }

    public void testAll() {
        if (this.atomicInteger.get() <= 0) {
            ArrayList<Proxy> list = new ArrayList<>(this.proxies);
            if (!list.isEmpty()) {
                this.atomicInteger.set(list.size());

                for (Proxy proxy : list) {
                    if (proxy.getStatus() == Proxy.Status.CHECKING) {
                        this.atomicInteger.decrementAndGet();
                    } else {
                        this.executorService.execute(() -> {
                            try {
                                this.testProxy(proxy);
                            } finally {
                                if (this.atomicInteger.decrementAndGet() == 0) {
                                    this.save();
                                }
                            }
                        });
                    }
                }
            }
        }
    }

    private void sortProxies() {
        this.proxies.sort((proxy, proxy2) -> Boolean.compare(proxy2.isFavorite(), proxy.isFavorite()));
    }

    private Proxy parseProxy(JsonElement proxy) {
        if (proxy != null && proxy.isJsonObject()) {
            JsonObject proxy2 = proxy.getAsJsonObject();
            String host = stringOrEmpty(proxy2, "host");
            int port = intOrZero(proxy2, "port");
            if (!host.isEmpty() && port >= 1 && port <= 65535) {
                Proxy proxy3 = new Proxy(parseType(stringOrEmpty(proxy2, "type")), host, port, stringOrEmpty(proxy2, "user"), stringOrEmpty(proxy2, "pass"));
                proxy3.setFavorite(booleanOrFalse(proxy2, "favorite"));
                proxy3.setStatus(parseStatus(stringOrEmpty(proxy2, "status")));
                proxy3.setPing(intOrZero(proxy2, "ping"));
                return proxy3;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private synchronized void save() {
        JsonObject json = new JsonObject();
        json.addProperty("active", this.text);
        JsonArray proxies = new JsonArray();

        for (Proxy proxy : this.proxies) {
            JsonObject json2 = new JsonObject();
            json2.addProperty("type", proxy.getType().name());
            json2.addProperty("host", proxy.getHost());
            json2.addProperty("port", proxy.getPort());
            json2.addProperty("user", proxy.getUser());
            json2.addProperty("pass", proxy.getPass());
            json2.addProperty("favorite", proxy.isFavorite());
            json2.addProperty("status", proxy.getStatus().name());
            json2.addProperty("ping", proxy.getPing());
            proxies.add(json2);
        }

        json.add("proxies", proxies);

        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }

    private static int intOrZero(JsonObject proxy, String text) {
        return proxy.has(text) && proxy.get(text).isJsonPrimitive() ? proxy.get(text).getAsInt() : 0;
    }

    private static boolean booleanOrFalse(JsonObject proxy, String text) {
        return proxy.has(text) && proxy.get(text).isJsonPrimitive() && proxy.get(text).getAsBoolean();
    }

    private static String stringOrEmpty(JsonObject proxy, String text) {
        return proxy.has(text) && proxy.get(text).isJsonPrimitive() ? proxy.get(text).getAsString() : "";
    }

    private static boolean testHandshake(Socket socket) throws IOException {
        socket.setSoTimeout(6000);
        OutputStream outputStream = socket.getOutputStream();
        InputStream inputStream = socket.getInputStream();
        outputStream.write(new byte[]{5, 2, 0, 2});
        outputStream.flush();
        int i = inputStream.read();
        int j = inputStream.read();
        return i == 5 && (j == 0 || j == 2);
    }

    private static Proxy.Type parseType(String name) {
        try {
            return Proxy.Type.valueOf(name);
        } catch (IllegalArgumentException illegalArgumentException) {
            return Proxy.Type.SOCKS5;
        }
    }

    private boolean containsEndpoint(Proxy proxy) {
        return this.proxies.stream().anyMatch(proxy2 -> proxy2.sameEndpoint(proxy));
    }

    private synchronized void load() {
        if (Files.exists(PATH)) {
            try {
                String s = Files.readString(PATH, StandardCharsets.UTF_8);
                if (s.isBlank()) {
                    return;
                }

                JsonObject json = JsonParser.parseString(s).getAsJsonObject();
                this.text = json.has("active") && !json.get("active").isJsonNull() ? json.get("active").getAsString() : "";
                ArrayList list = new ArrayList();
                if (json.has("proxies") && json.get("proxies").isJsonArray()) {
                    for (JsonElement proxy : json.getAsJsonArray("proxies")) {
                        Proxy proxy2 = this.parseProxy(proxy);
                        if (proxy2 != null) {
                            list.add(proxy2);
                        }
                    }
                }

                this.proxies.clear();
                this.proxies.addAll(list);
            } catch (IOException | RuntimeException exception) {
                exception.printStackTrace();
            }
        }
    }

    private void testProxy(Proxy proxy) {
        proxy.setStatus(Proxy.Status.CHECKING);
        long now = System.currentTimeMillis();

        boolean flag;
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(proxy.getHost(), proxy.getPort()), 6000);
            flag = proxy.getType() != Proxy.Type.SOCKS5 || testHandshake(socket);
        } catch (IOException ioException) {
            flag = false;
        }

        proxy.setPing((int)(System.currentTimeMillis() - now));
        proxy.setStatus(flag ? Proxy.Status.OK : Proxy.Status.FAIL);
    }

    private static Proxy.Status parseStatus(String name) {
        try {
            return Proxy.Status.valueOf(name);
        } catch (IllegalArgumentException illegalArgumentException) {
            return Proxy.Status.UNKNOWN;
        }
    }

    public int countOnline() {
        return (int)this.proxies.stream().filter(proxy -> proxy.getStatus() == Proxy.Status.OK).count();
    }

    public void toggleFavorite(Proxy proxy) {
        proxy.setFavorite(!proxy.isFavorite());
        this.sortProxies();
        this.save();
    }

    public void toggleActive(Proxy proxy) {
        this.text = proxy.key().equals(this.text) ? "" : proxy.key();
        this.save();
    }

    public int removeFailed() {
        int proxyCount = this.proxies.size();
        this.proxies.removeIf(proxy -> !proxy.isFavorite() && proxy.getStatus() == Proxy.Status.FAIL);
        int deltaProxyCount = proxyCount - this.proxies.size();
        if (deltaProxyCount > 0) {
            if (this.getActive() == null) {
                this.text = "";
            }

            this.save();
        }

        return deltaProxyCount;
    }

    public Proxy getActive() {
        return this.proxies.stream().filter(proxy -> proxy.key().equals(this.text)).findFirst().orElse(null);
    }
}
