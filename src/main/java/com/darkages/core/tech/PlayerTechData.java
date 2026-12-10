package com.darkages.core.tech;

import com.darkages.DarkAges;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The techs every player has unlocked, saved with the world and stored by player UUID.
 *
 * <p>Unlocked tech ids are kept even if the tech is not loaded right now (for example a data pack
 * was removed), so unlocks come back when the tech comes back.
 */
public class PlayerTechData extends SavedData {
    private static final String DATA_NAME = DarkAges.MOD_ID + "_player_techs";

    private final Map<UUID, Set<ResourceLocation>> unlocked = new HashMap<>();

    /** Gets the data of this world. It is stored in the overworld. */
    public static PlayerTechData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayerTechData::load, PlayerTechData::new, DATA_NAME);
    }

    public static PlayerTechData load(CompoundTag tag) {
        PlayerTechData data = new PlayerTechData();
        for (String key : tag.getAllKeys()) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                DarkAges.LOGGER.warn("Ignoring invalid player id in saved techs: {}", key);
                continue;
            }
            ListTag list = tag.getList(key, Tag.TAG_STRING);
            Set<ResourceLocation> ids = new LinkedHashSet<>();
            for (int i = 0; i < list.size(); i++) {
                ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
                if (id == null) {
                    DarkAges.LOGGER.warn("Ignoring invalid tech id in saved techs for player {}", key);
                } else {
                    ids.add(id);
                }
            }
            data.unlocked.put(uuid, ids);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        unlocked.forEach((uuid, ids) -> {
            ListTag list = new ListTag();
            for (ResourceLocation id : ids) {
                list.add(StringTag.valueOf(id.toString()));
            }
            tag.put(uuid.toString(), list);
        });
        return tag;
    }

    /** A copy of the ids the player has unlocked. */
    public Set<ResourceLocation> getUnlocked(UUID player) {
        Set<ResourceLocation> ids = unlocked.get(player);
        return ids == null ? Set.of() : Set.copyOf(ids);
    }

    /** @return true if the tech was newly unlocked, false if the player already had it */
    public boolean unlock(UUID player, ResourceLocation tech) {
        boolean added = unlocked.computeIfAbsent(player, key -> new LinkedHashSet<>()).add(tech);
        if (added) {
            setDirty();
        }
        return added;
    }

    /** @return true if the tech was removed, false if the player did not have it */
    public boolean lock(UUID player, ResourceLocation tech) {
        Set<ResourceLocation> ids = unlocked.get(player);
        boolean removed = ids != null && ids.remove(tech);
        if (removed) {
            setDirty();
        }
        return removed;
    }
}
