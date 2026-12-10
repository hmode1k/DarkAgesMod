package com.darkages.core.tech;

import com.darkages.api.age.Age;
import com.darkages.api.tech.Tech;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** The rules for learning techs. Pure logic, so it can be unit tested without the game. */
public final class TechRules {

    private TechRules() {
    }

    /**
     * Checks whether a player may learn a tech. The checks run in this order: already unlocked,
     * age, prerequisites.
     *
     * @param playerAge the player's current age
     * @param unlocked  the ids of the techs the player already has
     */
    public static UnlockCheck check(Tech tech, Age playerAge, Set<ResourceLocation> unlocked) {
        if (unlocked.contains(tech.id())) {
            return UnlockCheck.ALREADY_UNLOCKED;
        }
        if (!playerAge.isAtLeast(tech.age())) {
            return UnlockCheck.AGE_TOO_EARLY;
        }
        if (!missingPrerequisites(tech, unlocked).isEmpty()) {
            return UnlockCheck.MISSING_PREREQUISITES;
        }
        return UnlockCheck.OK;
    }

    /** The prerequisites of the tech that the player does not have yet. */
    public static List<ResourceLocation> missingPrerequisites(Tech tech, Set<ResourceLocation> unlocked) {
        return tech.prerequisites().stream().filter(id -> !unlocked.contains(id)).toList();
    }
}
