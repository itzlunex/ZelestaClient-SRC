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

    public Proxy(Proxy.Type var1, String var2, int var3, String var4, String var5) {
        this.type = var1;
        this.host = var2;
        this.port = var3;
        this.user = var4;
        this.pass = var5;
    }

    public String key() {
        String s3 = this.type.name();
        int i = this.port;
        String s2 = this.host;
        String s1 = this.user;
        return s3 + "|" + s1 + "|" + s2 + ":" + i;
    }

    public String label() {
        int i = this.port;
        String s = this.host;
        return s + ":" + i;
    }

    public boolean sameEndpoint(Proxy var1) {
        return var1 != null && this.type == var1.type && this.port == var1.port && this.host.equalsIgnoreCase(var1.host) && this.user.equals(var1.user);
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

    public void setType(Proxy.Type var1) {
        this.type = var1;
    }

    public void setHost(String var1) {
        this.host = var1;
    }

    public void setPort(int var1) {
        this.port = var1;
    }

    public void setUser(String var1) {
        this.user = var1;
    }

    public void setPass(String var1) {
        this.pass = var1;
    }

    public void setStatus(Proxy.Status var1) {
        this.status = var1;
    }

    public void setPing(int var1) {
        this.ping = var1;
    }

    public void setFavorite(boolean var1) {
        this.favorite = var1;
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
