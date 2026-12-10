package com.darkages.api.tech;

import com.darkages.api.age.Age;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * One unlockable piece of technology, for example "Flint Tools".
 *
 * <p>Techs are defined as JSON data pack files (see docs/DATAPACKS.md), not in Java.
 *
 * @param id            unique id, taken from the file name, for example {@code darkages:flint_tools}
 * @param age           the age the tech belongs to. A player cannot learn it before reaching this age
 * @param prerequisites techs that must be unlocked first. Duplicates are removed
 * @param icon          optional item id shown as the tech's icon
 */
public record Tech(ResourceLocation id, Age age, List<ResourceLocation> prerequisites,
                   Optional<ResourceLocation> icon) {

    public Tech {
        prerequisites = List.copyOf(new LinkedHashSet<>(prerequisites));
    }

    /** Language key of the display name, for example {@code tech.darkages.flint_tools}. */
    public String translationKey() {
        return "tech." + id.getNamespace() + "." + id.getPath();
    }

    /** Language key of the short description. */
    public String descriptionTranslationKey() {
        return translationKey() + ".desc";
    }
}
