package zelesta.topka.other.event;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class NoLambdaFactoryException extends RuntimeException {
    public NoLambdaFactoryException(Class<?> superclass) {
        super("No registered lambda listener for '" + superclass.getName() + "'.");
    }
}
