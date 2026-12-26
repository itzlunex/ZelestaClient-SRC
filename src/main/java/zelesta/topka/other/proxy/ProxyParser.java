package zelesta.topka.other.proxy;

import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ProxyParser {
    private static final Pattern PATTERN = Pattern.compile("^([a-zA-Z][a-zA-Z0-9+.\\-]*)://");
    private static final Pattern PATTERN_2 = Pattern.compile("^\\d+$");
    private static final Pattern PATTERN_3 = Pattern.compile("^[a-zA-Z0-9._\\-]+$");

    private ProxyParser() {
    }

    public static Proxy parse(String text) {
        if (text == null) {
            return null;
        } else {
            String s = text.trim();
            if (!s.isEmpty() && !s.startsWith("#")) {
                String user = "";
                String pass = "";
                Matcher matcher = PATTERN.matcher(s);
                String s3 = "";
                if (matcher.find()) {
                    s3 = matcher.group(1).toLowerCase(Locale.ROOT);
                    s = s.substring(matcher.end());
                }

                int index = s.lastIndexOf(64);
                if (index >= 0) {
                    String user2 = s.substring(0, index);
                    s = s.substring(index + 1);
                    int index2 = user2.indexOf(58);
                    if (index2 >= 0) {
                        user = user2.substring(0, index2);
                        pass = user2.substring(index2 + 1);
                    } else {
                        user = user2;
                    }
                }

                int index2 = s.indexOf(47);
                if (index2 >= 0) {
                    s = s.substring(0, index2);
                }

                int index3 = s.indexOf(63);
                if (index3 >= 0) {
                    s = s.substring(0, index3);
                }

                s = s.trim();
                ArrayList list = new ArrayList();

                for (String s5 : s.split(":")) {
                    String s6 = s5.trim();
                    if (!s6.isEmpty()) {
                        list.add(s6);
                    }
                }

                if (list.size() < 2) {
                    return null;
                } else {
                    String host = (String)list.get(0);
                    String s8 = (String)list.get(1);
                    if (!host.isEmpty() && PATTERN_2.matcher(s8).matches() && PATTERN_3.matcher(host).matches()) {
                        int port;
                        try {
                            port = Integer.parseInt(s8);
                        } catch (NumberFormatException numberFormatException) {
                            return null;
                        }

                        if (port >= 1 && port <= 65535) {
                            if (list.size() >= 4 && user.isEmpty()) {
                                user = (String)list.get(2);
                                pass = String.join(":", list.subList(3, list.size()));
                            }

                            return new Proxy(typeFor(s3), host, port, user, pass);
                        } else {
                            return null;
                        }
                    } else {
                        return null;
                    }
                }
            } else {
                return null;
            }
        }
    }

    private static Proxy.Type typeFor(String text) {
        return switch (text) {
            case "socks4" -> Proxy.Type.SOCKS4;
            case "http", "https" -> Proxy.Type.HTTP;
            default -> Proxy.Type.SOCKS5;
        };
    }
}
