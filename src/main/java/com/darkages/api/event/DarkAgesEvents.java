package com.darkages.api.event;

import com.darkages.api.age.Age;
import com.darkages.api.tech.Tech;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;

/** Events that addon mods can listen to. */
public final class DarkAgesEvents {

    /** Fired on the server after a player's age changed. */
    public static final Event<AgeChanged> AGE_CHANGED = EventFactory.createArrayBacked(AgeChanged.class,
            listeners -> (player, oldAge, newAge) -> {
                for (AgeChanged listener : listeners) {
                    listener.onAgeChanged(player, oldAge, newAge);
                }
            });

    /** Fired on the server after a player unlocked a tech. */
    public static final Event<TechUnlocked> TECH_UNLOCKED = EventFactory.createArrayBacked(TechUnlocked.class,
            listeners -> (player, tech) -> {
                for (TechUnlocked listener : listeners) {
                    listener.onTechUnlocked(player, tech);
                }
            });

    private DarkAgesEvents() {
    }

    @FunctionalInterface
    public interface AgeChanged {
        void onAgeChanged(ServerPlayer player, Age oldAge, Age newAge);
    }

    @FunctionalInterface
    public interface TechUnlocked {
        void onTechUnlocked(ServerPlayer player, Tech tech);
    }
}
