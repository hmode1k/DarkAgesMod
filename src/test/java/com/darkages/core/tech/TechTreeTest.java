package com.darkages.core.tech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.darkages.api.age.Age;
import com.darkages.api.tech.Tech;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

class TechTreeTest {
    private static final Age EARLY = new Age(new ResourceLocation("test", "early"), 0);
    private static final Age LATE = new Age(new ResourceLocation("test", "late"), 100);

    private static ResourceLocation id(String path) {
        return new ResourceLocation("test", path);
    }

    private static Tech tech(String path, Age age, String... prerequisites) {
        List<ResourceLocation> ids = new ArrayList<>();
        for (String prerequisite : prerequisites) {
            ids.add(id(prerequisite));
        }
        return new Tech(id(path), age, ids, Optional.empty());
    }

    @Test
    void validChainIsKept() {
        TechTree.Result result = TechTree.build(List.of(
                tech("a", EARLY),
                tech("b", EARLY, "a"),
                tech("c", LATE, "a", "b")));

        assertEquals(3, result.techs().size());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void missingPrerequisiteDropsTheTechAndEverythingThatDependsOnIt() {
        TechTree.Result result = TechTree.build(List.of(
                tech("a", EARLY),
                tech("b", EARLY, "missing"),
                tech("c", EARLY, "b"),
                tech("d", EARLY, "a")));

        assertTrue(result.techs().containsKey(id("a")));
        assertTrue(result.techs().containsKey(id("d")));
        assertFalse(result.techs().containsKey(id("b")));
        assertFalse(result.techs().containsKey(id("c")));
        assertEquals(2, result.errors().size());
    }

    @Test
    void prerequisiteFromALaterAgeIsRejected() {
        TechTree.Result result = TechTree.build(List.of(
                tech("late_tech", LATE),
                tech("early_tech", EARLY, "late_tech")));

        assertTrue(result.techs().containsKey(id("late_tech")));
        assertFalse(result.techs().containsKey(id("early_tech")));
        assertEquals(1, result.errors().size());
    }

    @Test
    void cycleAndItsDependentsAreDropped() {
        TechTree.Result result = TechTree.build(List.of(
                tech("a", EARLY, "b"),
                tech("b", EARLY, "a"),
                tech("c", EARLY, "a"),
                tech("ok", EARLY)));

        assertEquals(1, result.techs().size());
        assertTrue(result.techs().containsKey(id("ok")));
        assertEquals(3, result.errors().size());
    }

    @Test
    void techThatRequiresItselfIsDropped() {
        TechTree.Result result = TechTree.build(List.of(tech("self", EARLY, "self")));

        assertTrue(result.techs().isEmpty());
        assertEquals(1, result.errors().size());
    }

    @Test
    void duplicatePrerequisitesAreRemoved() {
        Tech tech = tech("b", EARLY, "a", "a", "a");

        assertEquals(1, tech.prerequisites().size());
    }

    @Test
    void sameIdTwiceKeepsTheFirstAndReportsAnError() {
        TechTree.Result result = TechTree.build(List.of(tech("a", EARLY), tech("a", LATE)));

        assertEquals(1, result.techs().size());
        assertEquals(EARLY, result.techs().get(id("a")).age());
        assertEquals(1, result.errors().size());
    }
}
