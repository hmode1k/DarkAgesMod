package com.darkages.core.age;

import com.darkages.DarkAges;
import com.darkages.api.age.Age;
import com.darkages.api.age.AgeRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The current age of every player, saved with the world.
 *
 * <p>It is stored by player UUID, so it survives death, relogging and server restarts.
 * If a stored age is no longer registered (for example an addon was removed), the player is shown
 * as being in the first age, but the stored value is kept in case the addon comes back.
 */
public class PlayerAgeData extends SavedData {
    private static final String DATA_NAME = DarkAges.MOD_ID + "_player_ages";

    private final Map<UUID, ResourceLocation> ages = new HashMap<>();

    /** Gets the data of this world. Ages are global per world, so it is stored in the overworld. */
    public static PlayerAgeData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayerAgeData::load, PlayerAgeData::new, DATA_NAME);
    }

    public static PlayerAgeData load(CompoundTag tag) {
        PlayerAgeData data = new PlayerAgeData();
        for (String key : tag.getAllKeys()) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                DarkAges.LOGGER.warn("Ignoring invalid player id in saved ages: {}", key);
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(tag.getString(key));
            if (id == null) {
                DarkAges.LOGGER.warn("Ignoring invalid age id in saved ages for player {}", key);
                continue;
            }
            data.ages.put(uuid, id);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ages.forEach((uuid, id) -> tag.putString(uuid.toString(), id.toString()));
        return tag;
    }

    /** The player's age. A player with no saved age is in the first age. */
    public Age getAge(UUID player) {
        ResourceLocation id = ages.get(player);
        if (id != null) {
            Optional<Age> found = AgeRegistry.get(id);
            if (found.isPresent()) {
                return found.get();
            }
        }
        return AgeRegistry.first();
    }

    public void setAge(UUID player, Age age) {
        ages.put(player, age.id());
        setDirty();
    }
}
