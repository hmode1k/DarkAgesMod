package com.darkages.core.command;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/**
 * Registers the {@code /darkages} command. The sub-commands live in their own classes
 * ({@link AgeCommands}, {@link TechCommands}) so this file stays small.
 */
public final class DarkAgesCommands {
    private static final int OPERATOR_LEVEL = 2;

    private DarkAgesCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("darkages")
                        .then(AgeCommands.build())
                        .then(TechCommands.build())));
    }

    /** Operators (permission level 2) only. Used by commands that change other players or data. */
    static boolean isOperator(CommandSourceStack source) {
        return source.hasPermission(OPERATOR_LEVEL);
    }
}
