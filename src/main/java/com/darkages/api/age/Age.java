package com.darkages.api.age;

import net.minecraft.resources.ResourceLocation;

/**
 * One age of civilization, for example the Stone Age.
 *
 * @param id    unique id, for example {@code darkages:stone}
 * @param order position in the progression. A higher order is a later age. Built-in ages use steps of
 *              100 (0, 100, 200, ...) so addons can add ages in between
 */
public record Age(ResourceLocation id, int order) {

    /** Language key of the display name, for example {@code age.darkages.stone}. */
    public String translationKey() {
        return "age." + id.getNamespace() + "." + id.getPath();
    }

    /** Returns true if this age is the same as, or later than, {@code other}. */
    public boolean isAtLeast(Age other) {
        return order >= other.order;
    }
}
