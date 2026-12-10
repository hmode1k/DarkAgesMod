package com.darkages.api.tech;

import com.darkages.api.age.Age;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * All techs that are currently loaded.
 *
 * <p>Techs come from data packs ({@code data/<namespace>/darkages/techs/<name>.json}), so addons
 * add techs by shipping JSON files, not by calling this class. The list is replaced every time
 * data packs are (re)loaded, so do not keep a {@link Tech} object for a long time: keep its id.
 */
public final class TechRegistry {
    private static volatile Snapshot snapshot = new Snapshot(Map.of(), List.of());

    private TechRegistry() {
    }

    public static Optional<Tech> get(ResourceLocation id) {
        return Optional.ofNullable(snapshot.byId().get(id));
    }

    /** All techs, sorted by age (earliest first) and then by id. The list cannot be modified. */
    public static List<Tech> getAll() {
        return snapshot.sorted();
    }

    /** Techs that belong to the given age. */
    public static List<Tech> getForAge(Age age) {
        return snapshot.sorted().stream().filter(tech -> tech.age().equals(age)).toList();
    }

    /**
     * Internal: replaces every tech. Dark Ages calls this when data packs load.
     * Addons must not call it.
     */
    public static void replaceAll(Collection<Tech> techs) {
        Map<ResourceLocation, Tech> byId = new HashMap<>();
        for (Tech tech : techs) {
            byId.put(tech.id(), tech);
        }
        List<Tech> sorted = byId.values().stream()
                .sorted(Comparator.<Tech>comparingInt(tech -> tech.age().order())
                        .thenComparing(tech -> tech.id().toString()))
                .toList();
        snapshot = new Snapshot(Map.copyOf(byId), sorted);
    }

    private record Snapshot(Map<ResourceLocation, Tech> byId, List<Tech> sorted) {
    }
}
