package com.darkages.core.command;

import com.darkages.api.tech.Tech;
import com.darkages.api.tech.TechRegistry;
import com.darkages.core.age.AgeManager;
import com.darkages.core.tech.TechManager;
import com.darkages.core.tech.TechRules;
import com.darkages.core.tech.UnlockCheck;
import com.darkages.util.Texts;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * The {@code /darkages tech} commands:
 * <ul>
 *   <li>{@code tech list [player]} shows the techs a player has unlocked</li>
 *   <li>{@code tech available} shows the techs you can learn right now</li>
 *   <li>{@code tech info <tech>} shows the age and prerequisites of a tech</li>
 *   <li>{@code tech learn <tech>} learns a tech using the normal rules (operators only, a
 *       testing command until research is added)</li>
 *   <li>{@code tech unlock <player> <tech>} gives a tech and ignores the rules (operators only)</li>
 *   <li>{@code tech lock <player> <tech>} takes a tech away (operators only)</li>
 * </ul>
 */
final class TechCommands {
    private static final SuggestionProvider<CommandSourceStack> TECH_SUGGESTIONS = (context, builder) -> {
        for (Tech tech : TechRegistry.getAll()) {
            builder.suggest(tech.id().toString());
        }
        return builder.buildFuture();
    };

    private TechCommands() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("tech")
                .then(Commands.literal("list")
                        .executes(ctx -> list(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(DarkAgesCommands::isOperator)
                                .executes(ctx -> list(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("available")
                        .executes(ctx -> available(ctx.getSource(), ctx.getSource().getPlayerOrException())))
                .then(Commands.literal("info")
                        .then(Commands.argument("tech", ResourceLocationArgument.id())
                                .suggests(TECH_SUGGESTIONS)
                                .executes(ctx -> info(ctx.getSource(), ResourceLocationArgument.getId(ctx, "tech")))))
                .then(Commands.literal("learn")
                        .requires(DarkAgesCommands::isOperator)
                        .then(Commands.argument("tech", ResourceLocationArgument.id())
                                .suggests(TECH_SUGGESTIONS)
                                .executes(ctx -> learn(ctx.getSource(), ctx.getSource().getPlayerOrException(),
                                        ResourceLocationArgument.getId(ctx, "tech")))))
                .then(Commands.literal("unlock")
                        .requires(DarkAgesCommands::isOperator)
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("tech", ResourceLocationArgument.id())
                                        .suggests(TECH_SUGGESTIONS)
                                        .executes(ctx -> unlock(ctx.getSource(),
                                                EntityArgument.getPlayer(ctx, "player"),
                                                ResourceLocationArgument.getId(ctx, "tech"))))))
                .then(Commands.literal("lock")
                        .requires(DarkAgesCommands::isOperator)
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("tech", ResourceLocationArgument.id())
                                        .suggests(TECH_SUGGESTIONS)
                                        .executes(ctx -> lock(ctx.getSource(),
                                                EntityArgument.getPlayer(ctx, "player"),
                                                ResourceLocationArgument.getId(ctx, "tech"))))));
    }

    private static int list(CommandSourceStack source, ServerPlayer player) {
        Set<ResourceLocation> unlocked = TechManager.getUnlocked(player);
        // Only techs that are loaded right now are shown, in age order.
        List<Tech> techs = TechRegistry.getAll().stream().filter(tech -> unlocked.contains(tech.id())).toList();
        if (techs.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.list.none",
                    player.getDisplayName()), false);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.list",
                    player.getDisplayName(), techs.size(), techNames(techs)), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int available(CommandSourceStack source, ServerPlayer player) {
        List<Tech> techs = TechManager.getAvailable(player);
        if (techs.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.available.none"), false);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.available",
                    techNames(techs)), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int info(CommandSourceStack source, ResourceLocation id) {
        Optional<Tech> found = requireTech(source, id);
        if (found.isEmpty()) {
            return 0;
        }
        Tech tech = found.get();
        source.sendSuccess(() -> Component.translatable("commands.darkages.tech.info",
                techName(tech), Component.translatable(tech.age().translationKey())), false);
        source.sendSuccess(() -> Component.translatable(tech.descriptionTranslationKey()), false);

        List<Component> prerequisites = tech.prerequisites().stream().map(TechCommands::prerequisiteName).toList();
        if (prerequisites.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.info.requires.none"), false);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.info.requires",
                    Texts.joinWithCommas(prerequisites)), false);
        }

        ServerPlayer player = source.getPlayer();
        if (player != null) {
            String key = TechManager.isUnlocked(player, tech)
                    ? "commands.darkages.tech.info.unlocked"
                    : "commands.darkages.tech.info.not_unlocked";
            source.sendSuccess(() -> Component.translatable(key), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int learn(CommandSourceStack source, ServerPlayer player, ResourceLocation id) {
        Optional<Tech> found = requireTech(source, id);
        if (found.isEmpty()) {
            return 0;
        }
        Tech tech = found.get();
        UnlockCheck result = TechManager.learn(player, tech);
        switch (result) {
            case OK -> source.sendSuccess(() -> Component.translatable("commands.darkages.tech.learn.ok",
                    player.getDisplayName(), techName(tech)), false);
            case ALREADY_UNLOCKED -> source.sendFailure(Component.translatable("commands.darkages.tech.learn.already",
                    player.getDisplayName(), techName(tech)));
            case AGE_TOO_EARLY -> source.sendFailure(Component.translatable("commands.darkages.tech.learn.age",
                    techName(tech), Component.translatable(tech.age().translationKey())));
            case MISSING_PREREQUISITES -> {
                Set<ResourceLocation> unlocked = TechManager.getUnlocked(player);
                List<Component> missing = TechRules.missingPrerequisites(tech, unlocked).stream()
                        .map(TechCommands::prerequisiteName).toList();
                source.sendFailure(Component.translatable("commands.darkages.tech.learn.prerequisites",
                        techName(tech), Texts.joinWithCommas(missing)));
            }
        }
        return result == UnlockCheck.OK ? Command.SINGLE_SUCCESS : 0;
    }

    private static int unlock(CommandSourceStack source, ServerPlayer player, ResourceLocation id) {
        Optional<Tech> found = requireTech(source, id);
        if (found.isEmpty()) {
            return 0;
        }
        Tech tech = found.get();
        if (TechManager.grant(player, tech)) {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.unlock",
                    techName(tech), player.getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.learn.already",
                    player.getDisplayName(), techName(tech)), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int lock(CommandSourceStack source, ServerPlayer player, ResourceLocation id) {
        Optional<Tech> found = requireTech(source, id);
        if (found.isEmpty()) {
            return 0;
        }
        Tech tech = found.get();
        if (TechManager.revoke(player, tech)) {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.lock",
                    techName(tech), player.getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.darkages.tech.lock.not_unlocked",
                    player.getDisplayName(), techName(tech)), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static Optional<Tech> requireTech(CommandSourceStack source, ResourceLocation id) {
        Optional<Tech> tech = TechRegistry.get(id);
        if (tech.isEmpty()) {
            source.sendFailure(Component.translatable("commands.darkages.tech.unknown", id.toString()));
        }
        return tech;
    }

    private static Component techName(Tech tech) {
        return Component.translatable(tech.translationKey());
    }

    /** The name of a prerequisite. Falls back to the plain id if that tech is not loaded. */
    private static Component prerequisiteName(ResourceLocation id) {
        return TechRegistry.get(id).map(TechCommands::techName).orElseGet(() -> Component.literal(id.toString()));
    }

    private static Component techNames(List<Tech> techs) {
        return Texts.joinWithCommas(techs.stream().map(TechCommands::techName).toList());
    }
}
