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
    public void add(Component... components) {
        for (Component component : components) {
            this.put((Class<? extends Component>)component.getClass(), component);
        }
    }

    public <T extends Component> T get(Class<T> type) {
        return this.values().stream().filter(component -> component.getClass() == type).map(type::cast).findFirst().orElse(null);
    }

    public void init() {
        this.add(new RotationComponent(), new FreeLookComponent(), new CommandListScreen(), new NeuroRecorder());
        this.values().forEach(component -> Client.eventHandler().subscribe(component));
    }

    public void unregister(Component... components) {
        for (Component component : components) {
            Client.eventHandler().unsubscribe(component);
            this.remove(component.getClass());
        }
    }
}
