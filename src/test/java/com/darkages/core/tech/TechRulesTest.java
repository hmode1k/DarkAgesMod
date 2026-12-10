package com.darkages.core.tech;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.darkages.api.age.Age;
import com.darkages.api.tech.Tech;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

class TechRulesTest {
    private static final Age EARLY = new Age(new ResourceLocation("test", "early"), 0);
    private static final Age LATE = new Age(new ResourceLocation("test", "late"), 100);

    private static final ResourceLocation BASE = new ResourceLocation("test", "base");
    private static final ResourceLocation OTHER = new ResourceLocation("test", "other");
    private static final Tech BASIC = new Tech(BASE, EARLY, List.of(), Optional.empty());
    private static final Tech ADVANCED = new Tech(new ResourceLocation("test", "advanced"), LATE,
            List.of(BASE, OTHER), Optional.empty());

    @Test
    void techWithNoRequirementsCanBeLearned() {
        assertEquals(UnlockCheck.OK, TechRules.check(BASIC, EARLY, Set.of()));
    }

    @Test
    void alreadyUnlockedTechIsReported() {
        assertEquals(UnlockCheck.ALREADY_UNLOCKED, TechRules.check(BASIC, EARLY, Set.of(BASE)));
    }

    @Test
    void techFromALaterAgeCannotBeLearnedEarly() {
        assertEquals(UnlockCheck.AGE_TOO_EARLY, TechRules.check(ADVANCED, EARLY, Set.of(BASE, OTHER)));
    }

    @Test
    void missingPrerequisitesBlockTheTech() {
        assertEquals(UnlockCheck.MISSING_PREREQUISITES, TechRules.check(ADVANCED, LATE, Set.of(BASE)));
        assertEquals(List.of(OTHER), TechRules.missingPrerequisites(ADVANCED, Set.of(BASE)));
    }

    @Test
    void techCanBeLearnedWhenAgeAndPrerequisitesAreMet() {
        assertEquals(UnlockCheck.OK, TechRules.check(ADVANCED, LATE, Set.of(BASE, OTHER)));
    }

    @Test
    void ageIsCheckedBeforePrerequisites() {
        assertEquals(UnlockCheck.AGE_TOO_EARLY, TechRules.check(ADVANCED, EARLY, Set.of()));
    }

    @Test
    void ageEqualToTheTechAgeIsEnough() {
        Tech sameAge = new Tech(new ResourceLocation("test", "same"), LATE, List.of(), Optional.empty());

        assertEquals(UnlockCheck.OK, TechRules.check(sameAge, LATE, Set.of()));
    }
}
