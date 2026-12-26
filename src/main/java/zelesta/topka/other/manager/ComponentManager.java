package zelesta.topka.other.manager;

import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.topka.features.command.impl.CommandListScreen;
import zelesta.topka.features.module.impl.combat.aura.neuro.NeuroRecorder;
import zelesta.topka.other.manager.rotation.Component;
import zelesta.topka.other.manager.rotation.FreeLookComponent;
import zelesta.topka.other.manager.rotation.RotationComponent;

@Environment(EnvType.CLIENT)
public final class ComponentManager extends HashMap<Class<? extends Component>, Component> {
    public void add(Component... var1) {
        for (Component component : var1) {
            this.put((Class<? extends Component>)component.getClass(), component);
        }
    }

    public <T extends Component> T get(Class<T> var1) {
        return this.values().stream().filter(var1xx -> var1xx.getClass() == var1).map(var1::cast).findFirst().orElse(null);
    }

    public void init() {
        this.add(new RotationComponent(), new FreeLookComponent(), new CommandListScreen(), new NeuroRecorder());
        this.values().forEach(var0 -> Client.eventHandler().subscribe(var0));
    }

    public void unregister(Component... var1) {
        for (Component component : var1) {
            Client.eventHandler().unsubscribe(component);
            this.remove(component.getClass());
        }
    }
}
