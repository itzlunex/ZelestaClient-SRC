package zelesta.topka.features.module.impl.combat.aura.rotation;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.impl.combat.aura.neuro.NeuroController;

@Environment(EnvType.CLIENT)
public enum RotationMode {
    HVH("HvH", new AimRotation()),
    FUNTIME("FunTime", new JerkRotation()),
    SPOOKYTIME("SpookyTime", new SpookyTimeRotation()),
    GRIM("Grim", new PredictRotation()),
    SNAP("Snap", new SnapRotation()),
    REALLYWORLD("ReallyWorld", new HumanizedRotation()),
    SMOOTH("Smooth", new SmoothStepRotation()),
    POLAR("Polar", new PolarRotation()),
    GRIM_SILENT("Grim Silent", new SilentRotation()),
    SHARD("Shard", new FrameRotation()),
    NEURO("Neuro", new NeuroController());

    private final String name;
    private final AuraRotation rotation;

    public String getName() {
        return this.name;
    }

    private RotationMode(String name, AuraRotation rotation) {
        this.name = name;
        this.rotation = rotation;
    }

    public static String[] names() {
        return Arrays.stream(values()).map(RotationMode::getName).toArray(String[]::new);
    }

    public AuraRotation getRotation() {
        return this.rotation;
    }
}
