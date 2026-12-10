package com.darkages.core.tech;

import com.darkages.api.age.Age;
import com.darkages.api.event.DarkAgesEvents;
import com.darkages.api.tech.Tech;
import com.darkages.api.tech.TechRegistry;
import com.darkages.core.age.AgeManager;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Reads and changes the techs players have unlocked. Server side only. */
public final class TechManager {

    private TechManager() {
    }

    /** The ids of the techs the player has unlocked. */
    public static Set<ResourceLocation> getUnlocked(ServerPlayer player) {
        return PlayerTechData.get(serverOf(player)).getUnlocked(player.getUUID());
    }

    public static boolean isUnlocked(ServerPlayer player, Tech tech) {
        return getUnlocked(player).contains(tech.id());
    }

    /** Whether the player may learn the tech now, using the normal rules (age and prerequisites). */
    public static UnlockCheck check(ServerPlayer player, Tech tech) {
        return TechRules.check(tech, AgeManager.getAge(player), getUnlocked(player));
    }

    /** The loaded techs this player may learn right now. */
    public static List<Tech> getAvailable(ServerPlayer player) {
        Set<ResourceLocation> unlocked = getUnlocked(player);
        Age age = AgeManager.getAge(player);
        return TechRegistry.getAll().stream()
                .filter(tech -> TechRules.check(tech, age, unlocked) == UnlockCheck.OK)
                .toList();
    }

    /**
     * Unlocks the tech if the normal rules allow it.
     *
     * @return the result of the check; the tech was only unlocked if it is {@link UnlockCheck#OK}
     */
    public static UnlockCheck learn(ServerPlayer player, Tech tech) {
        UnlockCheck result = check(player, tech);
        if (result == UnlockCheck.OK) {
            grant(player, tech);
        }
        return result;
    }

    /**
     * Unlocks the tech and ignores age and prerequisites (for admins and rewards).
     *
     * @return true if the tech was newly unlocked, false if the player already had it
     */
    public static boolean grant(ServerPlayer player, Tech tech) {
        boolean added = PlayerTechData.get(serverOf(player)).unlock(player.getUUID(), tech.id());
        if (added) {
            DarkAgesEvents.TECH_UNLOCKED.invoker().onTechUnlocked(player, tech);
        }
        return added;
    }

    /**
     * Takes a tech away from the player. Techs that required it stay unlocked.
     *
     * @return true if the tech was removed, false if the player did not have it
     */
    public static boolean revoke(ServerPlayer player, Tech tech) {
        return PlayerTechData.get(serverOf(player)).lock(player.getUUID(), tech.id());
    }

    private static MinecraftServer serverOf(ServerPlayer player) {
        return Objects.requireNonNull(player.getServer(), "player is not on a server");
    }
}
