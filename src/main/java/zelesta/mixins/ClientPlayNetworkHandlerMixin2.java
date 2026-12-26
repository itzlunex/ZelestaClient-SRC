package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.PlayerRotationS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zelesta.topka.features.module.impl.combat.NoServerDesync;

@Environment(EnvType.CLIENT)
@Mixin({ClientPlayNetworkHandler.class})
public class ClientPlayNetworkHandlerMixin2 {
    @WrapMethod(
        method = {"onPlayerPositionLook"}
    )
    private void keepCameraOnTeleport(PlayerPositionLookS2CPacket var1, Operation<Void> var2) {
        keepCamera(() -> var2.call(new Object[]{var1}));
    }

    @WrapMethod(
        method = {"onPlayerRotation"}
    )
    private void keepCameraOnRotation(PlayerRotationS2CPacket var1, Operation<Void> var2) {
        keepCamera(() -> var2.call(new Object[]{var1}));
    }

    @Unique
    private static void keepCamera(Runnable var0) {
        ClientPlayerEntity clientplayerentity = MinecraftClient.getInstance().player;
        if (clientplayerentity != null && NoServerDesync.get().isEnabled()) {
            float f = clientplayerentity.getYaw();
            float f1 = clientplayerentity.getPitch();
            float f2 = clientplayerentity.lastYaw;
            float f3 = clientplayerentity.lastPitch;
            var0.run();
            clientplayerentity.setYaw(f);
            clientplayerentity.setPitch(f1);
            clientplayerentity.lastYaw = f2;
            clientplayerentity.lastPitch = f3;
        } else {
            var0.run();
        }
    }
}
