package zelesta.topka.features.module.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
@Environment(EnvType.CLIENT)
public @interface ModuleInfo {
    String name();

    int key() default -1;

    String desc() default "No description available for this module";

    Category category();

    boolean hidden() default false;

    boolean allowDisable() default true;

    boolean autoEnabled() default false;
}
