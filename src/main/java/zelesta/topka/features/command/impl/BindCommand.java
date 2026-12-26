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
    public void execute(String[] texts) {
        if (texts.length == 0) {
            this.sendUsage();
        } else if (texts[0].equalsIgnoreCase("list")) {
            List<Module> list = Client.get().moduleManager().values().stream().filter(module -> module.getKey() > 0).collect(Collectors.toList());
            if (list.isEmpty()) {
                ChatUtil.addChatMessage("§7No modules are bound");
            } else {
                String s9 = list.stream().map(module -> {
                    String s12 = keyLabel(module.getKey());
                    String name = module.getName();
                    return "§a" + name + "§7[" + s12 + "§7]";
                }).collect(Collectors.joining("§7, "));
                int j = list.size();
                ChatUtil.addChatMessage("§7Binds §8[" + j + "§8]§r: " + s9);
            }
        } else {
            Module module = Client.get().moduleManager().getModule(texts[0]);
            if (module == null) {
                String s1 = texts[0];
                ChatUtil.addChatMessage("§cModule §f" + s1 + "§c not found");
            } else if (texts.length < 2) {
                if (module.getKey() > 0) {
                    String s3 = keyLabel(module.getKey());
                    String name = module.getName();
                    ChatUtil.addChatMessage("§7" + name + " bound to §a" + s3);
                } else {
                    String name = module.getName();
                    ChatUtil.addChatMessage("§7" + name + " is not bound");
                }
            } else {
                String orDefault = texts[1].toLowerCase();
                if (!orDefault.equals("none") && !orDefault.equals("reset") && !orDefault.equals("-")) {
                    int boardKey = parseKey(orDefault);
                    if (boardKey <= 0) {
                        String s6 = texts[1];
                        ChatUtil.addChatMessage("§cUnknown key: §f" + s6);
                    } else {
                        module.setKey(boardKey);
                        String name = module.getName();
                        String s8 = keyLabel(boardKey);
                        ChatUtil.addChatMessage("§a" + name + "§r bound to §a" + s8);
                    }
                } else {
                    module.setKey(-1);
                    String name = module.getName();
                    ChatUtil.addChatMessage("§7Bind §f" + name + " §7reset");
                }
            }
        }
    }

    @Override
    public List<String> getSuggestions(String text) {
        String[] astring = text.split(" ", 2);
        if (astring.length <= 1) {
            String s2 = astring[0].toLowerCase();
            ArrayList list = new ArrayList();
            if ("list".startsWith(s2)) {
                list.add("list");
            }

            Client.get().moduleManager().values().stream().map(Module::getName).filter(text2 -> text2.toLowerCase().startsWith(s2)).forEach(list::add);
            return list;
        } else {
            String s = astring[0];
            String s1 = astring[1].toLowerCase();
            return LIST.stream().filter(text2 -> text2.startsWith(s1)).map(text2 -> s + " " + text2).collect(Collectors.toList());
        }
    }

    private void sendUsage() {
        ChatUtil.addChatMessage("§7.bind §f<module> <key>§8 | §7.bind §f<module> none§8 | §7.bind list");
    }

    private static String keyLabel(int boardKey) {
        String s = Keyboard.keyName(boardKey);
        if (s != null && !s.equalsIgnoreCase("NONE")) {
            return s;
        } else {
            try {
                return Type.KEYSYM.createFromCode(boardKey).getLocalizedText().getString();
            } catch (Exception exception) {
                return "?";
            }
        }
    }

    private static int parseKey(String orDefault) {
        int i = Keyboard.keyCode(orDefault);
        if (i != -1) {
            return i;
        } else {
            try {
                Key key = InputUtil.fromTranslationKey("key.keyboard." + orDefault);
                return key.getCode();
            } catch (Exception exception) {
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
