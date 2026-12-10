package com.darkages.core.tech;

import com.darkages.api.tech.Tech;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/**
 * Checks a set of techs and keeps only the valid ones.
 *
 * <p>A tech is dropped (and an error message is reported) when:
 * <ul>
 *   <li>its id is defined twice,</li>
 *   <li>a prerequisite does not exist (or was itself dropped),</li>
 *   <li>a prerequisite belongs to a later age than the tech, or</li>
 *   <li>it is part of, or depends on, a prerequisite cycle.</li>
 * </ul>
 * This class contains only logic, so it can be unit tested without starting the game.
 */
public final class TechTree {

    private TechTree() {
    }

    /**
     * @param techs  the valid techs, in the order they were given
     * @param errors one readable message for every tech that was dropped
     */
    public record Result(Map<ResourceLocation, Tech> techs, List<String> errors) {
    }

    public static Result build(Collection<Tech> input) {
        List<String> errors = new ArrayList<>();
        Map<ResourceLocation, Tech> techs = new LinkedHashMap<>();
        for (Tech tech : input) {
            if (techs.putIfAbsent(tech.id(), tech) != null) {
                errors.add(tech.id() + ": defined more than once");
            }
        }

        // Removing one tech can make others invalid, so repeat until nothing changes.
        boolean changed = true;
        while (changed) {
            changed = false;
            Iterator<Tech> iterator = techs.values().iterator();
            while (iterator.hasNext()) {
                Tech tech = iterator.next();
                String problem = findProblem(tech, techs);
                if (problem != null) {
                    errors.add(tech.id() + ": " + problem);
                    iterator.remove();
                    changed = true;
                }
            }
        }

        removeCycles(techs, errors);
        return new Result(Collections.unmodifiableMap(techs), List.copyOf(errors));
    }

    private static String findProblem(Tech tech, Map<ResourceLocation, Tech> techs) {
        for (ResourceLocation prerequisiteId : tech.prerequisites()) {
            Tech prerequisite = techs.get(prerequisiteId);
            if (prerequisite == null) {
                return "requires " + prerequisiteId + ", which does not exist or is invalid";
            }
            if (prerequisite.age().order() > tech.age().order()) {
                return "requires " + prerequisiteId + ", which belongs to a later age";
            }
        }
        return null;
    }

    /** Topological sort: whatever cannot be ordered is part of a cycle or depends on one. */
    private static void removeCycles(Map<ResourceLocation, Tech> techs, List<String> errors) {
        Map<ResourceLocation, Integer> waitingFor = new HashMap<>();
        Map<ResourceLocation, List<ResourceLocation>> dependents = new HashMap<>();
        Deque<ResourceLocation> ready = new ArrayDeque<>();

        for (Tech tech : techs.values()) {
            waitingFor.put(tech.id(), tech.prerequisites().size());
            for (ResourceLocation prerequisite : tech.prerequisites()) {
                dependents.computeIfAbsent(prerequisite, key -> new ArrayList<>()).add(tech.id());
            }
            if (tech.prerequisites().isEmpty()) {
                ready.add(tech.id());
            }
        }

        Set<ResourceLocation> ordered = new HashSet<>();
        while (!ready.isEmpty()) {
            ResourceLocation id = ready.poll();
            ordered.add(id);
            for (ResourceLocation dependent : dependents.getOrDefault(id, List.of())) {
                if (waitingFor.merge(dependent, -1, Integer::sum) == 0) {
                    ready.add(dependent);
                }
            }
        }

        techs.keySet().removeIf(id -> {
            if (ordered.contains(id)) {
                return false;
            }
            errors.add(id + ": is part of, or depends on, a prerequisite cycle");
            return true;
        });
    }
}
