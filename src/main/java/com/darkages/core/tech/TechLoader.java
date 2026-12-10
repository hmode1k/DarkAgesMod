package com.darkages.core.tech;

import com.darkages.DarkAges;
import com.darkages.api.age.Age;
import com.darkages.api.age.AgeRegistry;
import com.darkages.api.tech.Tech;
import com.darkages.api.tech.TechRegistry;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Loads techs from data packs: {@code data/<namespace>/darkages/techs/<name>.json}.
 * Runs when a world loads and on {@code /reload}. Invalid files are skipped and logged,
 * they never crash the game.
 */
public class TechLoader extends SimpleJsonResourceReloadListener implements IdentifiableResourceReloadListener {
    private static final Gson GSON = new Gson();
    private static final String DIRECTORY = "darkages/techs";

    public TechLoader() {
        super(GSON, DIRECTORY);
    }

    @Override
    public ResourceLocation getFabricId() {
        return new ResourceLocation(DarkAges.MOD_ID, "techs");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager,
                         ProfilerFiller profiler) {
        List<Tech> parsed = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            try {
                parsed.add(parse(entry.getKey(), entry.getValue()));
            } catch (JsonParseException | IllegalArgumentException e) {
                DarkAges.LOGGER.error("Skipping tech file {}: {}", entry.getKey(), e.getMessage());
            }
        }

        TechTree.Result result = TechTree.build(parsed);
        for (String error : result.errors()) {
            DarkAges.LOGGER.error("Invalid tech {}", error);
        }
        TechRegistry.replaceAll(result.techs().values());
        DarkAges.LOGGER.info("Loaded {} techs ({} invalid or skipped)",
                result.techs().size(), files.size() - result.techs().size());
    }

    private static Tech parse(ResourceLocation id, JsonElement element) {
        JsonObject json = GsonHelper.convertToJsonObject(element, "tech");

        ResourceLocation ageId = readId(GsonHelper.getAsString(json, "age"), "age");
        Age age = AgeRegistry.get(ageId)
                .orElseThrow(() -> new JsonSyntaxException("Unknown age: " + ageId));

        List<ResourceLocation> prerequisites = new ArrayList<>();
        for (JsonElement entry : GsonHelper.getAsJsonArray(json, "prerequisites", new JsonArray())) {
            prerequisites.add(readId(GsonHelper.convertToString(entry, "prerequisite"), "prerequisite"));
        }

        Optional<ResourceLocation> icon = Optional.empty();
        if (json.has("icon")) {
            icon = Optional.of(readId(GsonHelper.getAsString(json, "icon"), "icon"));
        }

        return new Tech(id, age, prerequisites, icon);
    }

    private static ResourceLocation readId(String text, String field) {
        ResourceLocation id = ResourceLocation.tryParse(text);
        if (id == null) {
            throw new JsonSyntaxException("Invalid id in '" + field + "': " + text);
        }
        return id;
    }
}
