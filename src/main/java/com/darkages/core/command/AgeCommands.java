package com.darkages.core.command;

import com.darkages.api.age.Age;
import com.darkages.api.age.AgeRegistry;
import com.darkages.core.age.AgeManager;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * The {@code /darkages age} commands:
 * <ul>
 *   <li>{@code age get} shows your own age</li>
 *   <li>{@code age get <player>} shows another player's age (operators only)</li>
 *   <li>{@code age set <player> <age>} changes a player's age (operators only)</li>
 * </ul>
 */
final class AgeCommands {
    static final SuggestionProvider<CommandSourceStack> AGE_SUGGESTIONS = (context, builder) -> {
        for (Age age : AgeRegistry.getAll()) {
            builder.suggest(age.id().toString());
        }
        return builder.buildFuture();
    };

    private AgeCommands() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("age")
                .then(Commands.literal("get")
                        .executes(ctx -> showAge(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(DarkAgesCommands::isOperator)
                                .executes(ctx -> showAge(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("set")
                        .requires(DarkAgesCommands::isOperator)
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("age", ResourceLocationArgument.id())
                                        .suggests(AGE_SUGGESTIONS)
                                        .executes(ctx -> changeAge(ctx.getSource(),
                                                EntityArgument.getPlayer(ctx, "player"),
                                                ResourceLocationArgument.getId(ctx, "age"))))));
    }

    private static int showAge(CommandSourceStack source, ServerPlayer player) {
        Age age = AgeManager.getAge(player);
        source.sendSuccess(() -> Component.translatable("commands.darkages.age.get",
                player.getDisplayName(), Component.translatable(age.translationKey())), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int changeAge(CommandSourceStack source, ServerPlayer player, ResourceLocation id) {
        Optional<Age> age = AgeRegistry.get(id);
        if (age.isEmpty()) {
            source.sendFailure(Component.translatable("commands.darkages.age.unknown", id.toString()));
            return 0;
        }
        Component ageName = Component.translatable(age.get().translationKey());
        if (AgeManager.setAge(player, age.get())) {
            source.sendSuccess(() -> Component.translatable("commands.darkages.age.set",
                    player.getDisplayName(), ageName), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.darkages.age.unchanged",
                    player.getDisplayName(), ageName), false);
        }
        return Command.SINGLE_SUCCESS;
    }
}
