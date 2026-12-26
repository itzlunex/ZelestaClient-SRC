package zelesta.topka.features.command.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.client.util.InputUtil.Type;
import zelesta.engine.Client;
import zelesta.topka.features.command.Command;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.other.Keyboard;

@Environment(EnvType.CLIENT)
public class BindCommand extends Command {
    private static final List<String> LIST = new ArrayList<>();

    public BindCommand() {
        super("bind", ".bind <module> <key|none>", "Bind a module to a key");
    }

    @Override
    public void execute(String[] var1) {
        if (var1.length == 0) {
            this.priv_pbf();
        } else if (var1[0].equalsIgnoreCase("list")) {
            List<Module> list = Client.get().moduleManager().values().stream().filter(var0 -> var0.getKey() > 0).collect(Collectors.toList());
            if (list.isEmpty()) {
                ChatUtil.addChatMessage("§7No modules are bound");
            } else {
                String s9 = list.stream().map(var0 -> {
                    String s12 = priv_fbf(var0.getKey());
                    String s11 = var0.getName();
                    return "§a" + s11 + "§7[" + s12 + "§7]";
                }).collect(Collectors.joining("§7, "));
                int j = list.size();
                ChatUtil.addChatMessage("§7Binds §8[" + j + "§8]§r: " + s9);
            }
        } else {
            Module module = Client.get().moduleManager().getModule(var1[0]);
            if (module == null) {
                String s1 = var1[0];
                ChatUtil.addChatMessage("§cModule §f" + s1 + "§c not found");
            } else if (var1.length < 2) {
                if (module.getKey() > 0) {
                    String s3 = priv_fbf(module.getKey());
                    String s2 = module.getName();
                    ChatUtil.addChatMessage("§7" + s2 + " bound to §a" + s3);
                } else {
                    String s4 = module.getName();
                    ChatUtil.addChatMessage("§7" + s4 + " is not bound");
                }
            } else {
                String s = var1[1].toLowerCase();
                if (!s.equals("none") && !s.equals("reset") && !s.equals("-")) {
                    int i = priv_gbf(s);
                    if (i <= 0) {
                        String s6 = var1[1];
                        ChatUtil.addChatMessage("§cUnknown key: §f" + s6);
                    } else {
                        module.setKey(i);
                        String s10 = module.getName();
                        String s8 = priv_fbf(i);
                        ChatUtil.addChatMessage("§a" + s10 + "§r bound to §a" + s8);
                    }
                } else {
                    module.setKey(-1);
                    String s5 = module.getName();
                    ChatUtil.addChatMessage("§7Bind §f" + s5 + " §7reset");
                }
            }
        }
    }

    @Override
    public List<String> getSuggestions(String var1) {
        String[] astring = var1.split(" ", 2);
        if (astring.length <= 1) {
            String s2 = astring[0].toLowerCase();
            ArrayList arraylist = new ArrayList();
            if ("list".startsWith(s2)) {
                arraylist.add("list");
            }

            Client.get().moduleManager().values().stream().map(Module::getName).filter(var1x -> var1x.toLowerCase().startsWith(s2)).forEach(arraylist::add);
            return arraylist;
        } else {
            String s = astring[0];
            String s1 = astring[1].toLowerCase();
            return LIST.stream().filter(var1x -> var1x.startsWith(s1)).map(var1x -> s + " " + var1x).collect(Collectors.toList());
        }
    }

    private void priv_pbf() {
        ChatUtil.addChatMessage("§7.bind §f<module> <key>§8 | §7.bind §f<module> none§8 | §7.bind list");
    }

    private static String priv_fbf(int var0) {
        String s = Keyboard.keyName(var0);
        if (s != null && !s.equalsIgnoreCase("NONE")) {
            return s;
        } else {
            try {
                return Type.KEYSYM.createFromCode(var0).getLocalizedText().getString();
            } catch (Exception var3) {
                return "?";
            }
        }
    }

    private static int priv_gbf(String var0) {
        int i = Keyboard.keyCode(var0);
        if (i != -1) {
            return i;
        } else {
            try {
                Key key = InputUtil.fromTranslationKey("key.keyboard." + var0);
                return key.getCode();
            } catch (Exception var3) {
                return -1;
            }
        }
    }

    static {
        LIST.add("none");
        LIST.add("mouse3");
        LIST.add("mouse4");
        LIST.add("mouse5");
        LIST.add("button4");
        LIST.add("button5");

        for (char c0 = 'a'; c0 <= 'z'; c0++) {
            LIST.add(String.valueOf(c0));
        }

        for (char c1 = '0'; c1 <= '9'; c1++) {
            LIST.add(String.valueOf(c1));
        }

        LIST.add("space");
        LIST.add("left.shift");
        LIST.add("right.shift");
        LIST.add("left.control");
        LIST.add("left.alt");

        for (int i = 1; i <= 12; i++) {
            LIST.add("f" + i);
        }
    }
}
