package com.darkages.core.age;

import com.darkages.DarkAges;
import com.darkages.api.age.Age;
import com.darkages.api.age.AgeRegistry;
import net.minecraft.resources.ResourceLocation;

/**
 * The six built-in ages. The framework supports all of them; the content for each one is added
 * phase by phase (see PLAN.md).
 *
 * <p>Orders step by 100 so addons can register extra ages in between.
 */
public final class Ages {
    public static final Age STONE = register("stone", 0);
    public static final Age BRONZE = register("bronze", 100);
    public static final Age IRON = register("iron", 200);
    public static final Age STEAM = register("steam", 300);
    public static final Age ELECTRIC = register("electric", 400);
    public static final Age SPACE = register("space", 500);

    private Ages() {
    }

    private static Age register(String path, int order) {
        return AgeRegistry.register(new ResourceLocation(DarkAges.MOD_ID, path), order);
    }

    /** Loads this class, which registers the built-in ages. Call once during mod initialization. */
    public static void bootstrap() {
        // Intentionally empty: loading the class runs the static initializers above.
    }
}
