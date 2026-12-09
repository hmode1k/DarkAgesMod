package com.darkages.core.age;

import com.darkages.api.age.Age;
import com.darkages.api.event.DarkAgesEvents;
import java.util.Objects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Reads and changes the age of players. Server side only. */
public final class AgeManager {

    private AgeManager() {
    }

    public static Age getAge(ServerPlayer player) {
        return PlayerAgeData.get(serverOf(player)).getAge(player.getUUID());
    }

    /**
     * Sets the player's age and fires {@link DarkAgesEvents#AGE_CHANGED}.
     *
     * @return true if the age changed, false if the player was already in that age
     */
    public static boolean setAge(ServerPlayer player, Age age) {
        PlayerAgeData data = PlayerAgeData.get(serverOf(player));
        Age oldAge = data.getAge(player.getUUID());
        if (oldAge.equals(age)) {
            return false;
        }
        data.setAge(player.getUUID(), age);
        DarkAgesEvents.AGE_CHANGED.invoker().onAgeChanged(player, oldAge, age);
        return true;
    }

    private static MinecraftServer serverOf(ServerPlayer player) {
        return Objects.requireNonNull(player.getServer(), "player is not on a server");
    }
}
