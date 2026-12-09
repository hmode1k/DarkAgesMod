package com.darkages.api.age;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * Registry of all ages. Addons register their own ages here while their mod initializes.
 *
 * <p>Ages are ordered by {@link Age#order()}. Two ages cannot share an id or an order.
 */
public final class AgeRegistry {
    private static final Map<ResourceLocation, Age> BY_ID = new HashMap<>();
    private static List<Age> sorted = List.of();

    private AgeRegistry() {
    }

    /**
     * Registers a new age.
     *
     * @throws IllegalArgumentException if the id or the order is already used
     */
    public static synchronized Age register(ResourceLocation id, int order) {
        Objects.requireNonNull(id, "id");
        if (BY_ID.containsKey(id)) {
            throw new IllegalArgumentException("Age already registered: " + id);
        }
        for (Age existing : BY_ID.values()) {
            if (existing.order() == order) {
                throw new IllegalArgumentException(
                        "Age order " + order + " is already used by " + existing.id() + ", cannot register " + id);
            }
        }
        Age age = new Age(id, order);
        BY_ID.put(id, age);
        sorted = BY_ID.values().stream().sorted(Comparator.comparingInt(Age::order)).toList();
        return age;
    }

    /** Finds an age by id. */
    public static synchronized Optional<Age> get(ResourceLocation id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    /** All ages from the earliest to the latest. The list cannot be modified. */
    public static synchronized List<Age> getAll() {
        return sorted;
    }

    /**
     * The earliest age, where every new player starts.
     *
     * @throws IllegalStateException if no age is registered yet
     */
    public static synchronized Age first() {
        if (sorted.isEmpty()) {
            throw new IllegalStateException("No ages are registered yet");
        }
        return sorted.get(0);
    }

    /** The age that comes right after {@code age}, or empty if it is the last one. */
    public static synchronized Optional<Age> next(Age age) {
        for (int i = 0; i < sorted.size() - 1; i++) {
            if (sorted.get(i).id().equals(age.id())) {
                return Optional.of(sorted.get(i + 1));
            }
        }
        return Optional.empty();
    }
}
