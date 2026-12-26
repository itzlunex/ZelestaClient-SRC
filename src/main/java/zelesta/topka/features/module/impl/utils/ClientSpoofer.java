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

    private ClientSpoofer.Data_js priv_omq() {
        String s = this.client.getValue();

        return switch (s) {
            case "Lunar" -> new ClientSpoofer.Data_js(
            "lunarclient:v2.21.5-2540,fabric", Identifier.of("lunar", "apollo"), ClientSpoofer.Mods.FABRIC_API
        );
            case "Feather / Dawn" -> new ClientSpoofer.Data_js("Feather Fabric", Identifier.of("feather", "client"), ClientSpoofer.Mods.FABRIC_API);
            case "LabyMod" -> new ClientSpoofer.Data_js("labymod", Identifier.of("labymod", "neo"), ClientSpoofer.Mods.NONE);
            case "Fabric" -> new ClientSpoofer.Data_js("fabric", null, ClientSpoofer.Mods.ALL);
            default -> new ClientSpoofer.Data_js(this.name.getValue().isBlank() ? VANILLA.brand() : this.name.getValue(), null, ClientSpoofer.Mods.NONE);
        };
    }

    public static CustomPayloadC2SPacket show(CustomPayloadC2SPacket var0) {
        ClientSpoofer clientspoofer = get();
        ClientSpoofer.Data_js clientspoofer$data_js = clientspoofer != null && clientspoofer.isEnabled() ? clientspoofer.priv_omq() : VANILLA;
        CustomPayload custompayload = var0.payload();
        if (custompayload instanceof BrandCustomPayload) {
            return new CustomPayloadC2SPacket(new BrandCustomPayload(clientspoofer$data_js.brand()));
        } else if (custompayload instanceof RegistrationPayload registrationpayload) {
            boolean flag = registrationpayload.id().equals(RegistrationPayload.REGISTER);
            Set set = clientspoofer$data_js.channels(registrationpayload.channels(), flag);
            return set.isEmpty() ? null : new CustomPayloadC2SPacket(new RegistrationPayload(registrationpayload.id(), List.copyOf(set)));
        } else if (!clientspoofer$data_js.has(custompayload.getId().id())) {
            return null;
        } else {
            return custompayload instanceof CommonRegisterPayload commonregisterpayload
                ? new CustomPayloadC2SPacket(
                    new CommonRegisterPayload(
                        commonregisterpayload.version(), commonregisterpayload.phase(), clientspoofer$data_js.channels(commonregisterpayload.channels(), true)
                    )
                )
                : var0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_js(String brand, Identifier channel, ClientSpoofer.Mods mods) {
        public boolean has(Identifier var1) {
            return switch (this.mods) {
                case NONE -> false;
                case FABRIC_API -> var1.getNamespace().equals("c") || var1.getNamespace().startsWith("fabric");
                case ALL -> true;
            };
        }

        public Set<Identifier> channels(Collection<Identifier> var1, boolean var2) {
            LinkedHashSet linkedhashset = new LinkedHashSet();
            if (var2 && this.channel != null) {
                linkedhashset.add(this.channel);
            }

            for (Identifier identifier : var1) {
                if (this.has(identifier)) {
                    linkedhashset.add(identifier);
                }
            }

            return linkedhashset;
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mods {
        NONE,
        FABRIC_API,
        ALL;
    }
}
