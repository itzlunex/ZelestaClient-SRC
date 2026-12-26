package zelesta.topka.other.proxy;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Proxy {
    private Proxy.Type type = Proxy.Type.SOCKS5;
    private String host = "";
    private int port;
    private String user = "";
    private String pass = "";
    private volatile Proxy.Status status = Proxy.Status.UNKNOWN;
    private volatile int ping = -1;
    private volatile boolean favorite;

    public Proxy() {
    }

    public Proxy(Proxy.Type type, String host, int port, String user, String pass) {
        this.type = type;
        this.host = host;
        this.port = port;
        this.user = user;
        this.pass = pass;
    }

    public String key() {
        String s3 = this.type.name();
        int port = this.port;
        String host = this.host;
        String user = this.user;
        return s3 + "|" + user + "|" + host + ":" + port;
    }

    public String label() {
        int port = this.port;
        String host = this.host;
        return host + ":" + port;
    }

    public boolean sameEndpoint(Proxy proxy) {
        return proxy != null && this.type == proxy.type && this.port == proxy.port && this.host.equalsIgnoreCase(proxy.host) && this.user.equals(proxy.user);
    }

    public Proxy.Type getType() {
        return this.type;
    }

    public String getHost() {
        return this.host;
    }

    public int getPort() {
        return this.port;
    }

    public String getUser() {
        return this.user;
    }

    public String getPass() {
        return this.pass;
    }

    public Proxy.Status getStatus() {
        return this.status;
    }

    public int getPing() {
        return this.ping;
    }

    public boolean isFavorite() {
        return this.favorite;
    }

    public void setType(Proxy.Type type) {
        this.type = type;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public void setStatus(Proxy.Status status) {
        this.status = status;
    }

    public void setPing(int ping) {
        this.ping = ping;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    @Environment(EnvType.CLIENT)
    public static enum Status {
        UNKNOWN,
        CHECKING,
        OK,
        FAIL;
    }

    @Environment(EnvType.CLIENT)
    public static enum Type {
        SOCKS4,
        SOCKS5,
        HTTP;
    }
}
