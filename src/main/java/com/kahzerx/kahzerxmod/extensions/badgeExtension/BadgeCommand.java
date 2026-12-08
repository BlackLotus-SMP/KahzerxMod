package com.kahzerx.kahzerxmod.extensions.badgeExtension;

import net.minecraft.commands.suggestions.SuggestionProviders;
import com.kahzerx.kahzerxmod.utils.PermUtils;
import com.kahzerx.kahzerxmod.extensions.permsExtension.PermsLevels;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.arguments.TeamColorArgument;
import net.minecraft.commands.arguments.MessageArgument;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class BadgeCommand {
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, BadgeExtension badge) {
        dispatcher.register(literal("badge").
                requires(PermUtils.requires(permissions -> badge.extensionSettings().isEnabled() && badge.permsExtension.extensionSettings().isEnabled() && permissions.hasPermission(PermsLevels.HELPER.permission()))).
                then(literal("create").
                        then(argument("badge", MessageArgument.message()).
                                executes(context -> {
                                    badge.insertBadge(context.getSource(), MessageArgument.getMessage(context, "badge").getString());
                                    return 1;
                                }))).
                then(literal("remove").
                        then(argument("badge", MessageArgument.message()).
                                suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(badge.getAllBadges(), builder))).
                                executes(context -> {
                                    badge.removeBadge(context.getSource(), MessageArgument.getMessage(context, "badge").getString());
                                    return 1;
                                }))).
                then(literal("id").
                        then(argument("badge", MessageArgument.message()).
                                suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(badge.getAllBadges(), builder))).
                                executes(context -> {
                                    badge.getID(context.getSource(), MessageArgument.getMessage(context, "badge").getString());
                                    return 1;
                                }))).
                then(literal("reload").
                        executes(context -> {
                            badge.reload();
                            return 1;
                        })).
                then(literal("modify").
                        then(argument("badge_id", IntegerArgument.integer()).
                                suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(badge.getAllIDs(), builder))).
                                then(literal("color").
                                        then(argument("color", TeamColorArgument.teamColor()).
                                                executes(context -> {
                                                    badge.modifyBadgeColor(context.getSource(), IntegerArgument.getInteger(context, "badge_id"), TeamColorArgument.getTeamColor(context, "color"));
                                                    return 1;
                                                }))).
                                then(literal("description").
                                        then(argument("desc", MessageArgument.message()).
                                                executes(context -> {
                                                    badge.modifyBadgeDesc(context.getSource(), IntegerArgument.getInteger(context, "badge_id"), MessageArgument.getMessage(context, "desc").getString());
                                                    return 1;
                                                }))))).
                then(literal("add").
                        then(argument("player", StringArgument.word()).
                                suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(badge.getAllPlayers(), builder))).
                                then(argument("badge", MessageArgument.message()).
                                        suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(badge.getNotPlayerBadges(StringArgument.getString(context, "player")), builder))).
                                        executes(context -> {
                                            badge.addBadge(context.getSource(), MessageArgument.getMessage(context, "badge").getString(), StringArgument.getString(context, "player"));
                                            return 1;
                                        })))).
                then(literal("delete").
                        then(argument("player", StringArgument.word()).
                                suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(badge.getAllPlayers(), builder))).
                                then(argument("badge", MessageArgument.message()).
                                        suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(badge.getPlayerBadges(StringArgument.getString(context, "player")), builder))).
                                        executes(context -> {
                                            badge.deleteBadge(context.getSource(), MessageArgument.getMessage(context, "badge").getString(), StringArgument.getString(context, "player"));
                                            return 1;
                                        })))));
    }
}
