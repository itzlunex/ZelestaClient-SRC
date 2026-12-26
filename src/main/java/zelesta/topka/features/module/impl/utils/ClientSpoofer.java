package zelesta.topka.features.module.impl.utils;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.impl.networking.CommonRegisterPayload;
import net.fabricmc.fabric.impl.networking.RegistrationPayload;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.util.Identifier;
import net.minecraft.network.packet.BrandCustomPayload;
import net.minecraft.network.packet.CustomPayload;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;

@ModuleInfo(
    name = "Client Spoofer",
    desc = "Servers see another client, rejoin to apply",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class ClientSpoofer extends Module {
    private static final ClientSpoofer.Data_js VANILLA = new ClientSpoofer.Data_js("vanilla", null, ClientSpoofer.Mods.NONE);
    public final ModeSetting client = new ModeSetting(this, "Client", "Lunar", "Feather / Dawn", "LabyMod", "Fabric", "Custom");
    public final StringSetting name = new StringSetting(this, "Name", "vanilla").setVisible(() -> this.client.is("Custom"));

    public static ClientSpoofer get() {
        return Client.get() != null && Client.get().moduleManager() != null ? Modules.get(ClientSpoofer.class) : null;
    }

    private ClientSpoofer.Data_js spoofData() {
        String client = this.client.getValue();

        return switch (client) {
            case "Lunar" -> new ClientSpoofer.Data_js(
            "lunarclient:v2.21.5-2540,fabric", Identifier.of("lunar", "apollo"), ClientSpoofer.Mods.FABRIC_API
        );
            case "Feather / Dawn" -> new ClientSpoofer.Data_js("Feather Fabric", Identifier.of("feather", "client"), ClientSpoofer.Mods.FABRIC_API);
            case "LabyMod" -> new ClientSpoofer.Data_js("labymod", Identifier.of("labymod", "neo"), ClientSpoofer.Mods.NONE);
            case "Fabric" -> new ClientSpoofer.Data_js("fabric", null, ClientSpoofer.Mods.ALL);
            default -> new ClientSpoofer.Data_js(this.name.getValue().isBlank() ? VANILLA.brand() : this.name.getValue(), null, ClientSpoofer.Mods.NONE);
        };
    }

    public static CustomPayloadC2SPacket show(CustomPayloadC2SPacket customPayloadC2SPacket) {
        ClientSpoofer clientSpoofer = get();
        ClientSpoofer.Data_js data = clientSpoofer != null && clientSpoofer.isEnabled() ? clientSpoofer.spoofData() : VANILLA;
        CustomPayload customPayload = customPayloadC2SPacket.payload();
        if (customPayload instanceof BrandCustomPayload) {
            return new CustomPayloadC2SPacket(new BrandCustomPayload(data.brand()));
        } else if (customPayload instanceof RegistrationPayload registrationPayload) {
            boolean flag = registrationPayload.id().equals(RegistrationPayload.REGISTER);
            Set set = data.channels(registrationPayload.channels(), flag);
            return set.isEmpty() ? null : new CustomPayloadC2SPacket(new RegistrationPayload(registrationPayload.id(), List.copyOf(set)));
        } else if (!data.has(customPayload.getId().id())) {
            return null;
        } else {
            return customPayload instanceof CommonRegisterPayload commonRegisterPayload
                ? new CustomPayloadC2SPacket(
                    new CommonRegisterPayload(
                        commonRegisterPayload.version(), commonRegisterPayload.phase(), data.channels(commonRegisterPayload.channels(), true)
                    )
                )
                : customPayloadC2SPacket;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_js(String brand, Identifier channel, ClientSpoofer.Mods mods) {
        public boolean has(Identifier id) {
            return switch (this.mods) {
                case NONE -> false;
                case FABRIC_API -> id.getNamespace().equals("c") || id.getNamespace().startsWith("fabric");
                case ALL -> true;
            };
        }

        public Set<Identifier> channels(Collection<Identifier> collection, boolean var2) {
            LinkedHashSet linkedHashSet = new LinkedHashSet();
            if (var2 && this.channel != null) {
                linkedHashSet.add(this.channel);
            }

            for (Identifier id : collection) {
                if (this.has(id)) {
                    linkedHashSet.add(id);
                }
            }

            return linkedHashSet;
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mods {
        NONE,
        FABRIC_API,
        ALL;
    }
}
