package com.kahzerx.kahzerxmod.extensions.permsExtension;

import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import com.kahzerx.kahzerxmod.utils.PermUtils;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.CommandSourceStack;

import static net.minecraft.commands.arguments.StringArgument.word;
import static net.minecraft.commands.suggestions.SuggestionContext.suggest;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class PermsCommand {
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, PermsExtension perms) {
        dispatcher.register(literal("kPerms").
                requires(PermUtils.requires(permissions -> PermUtils.hasPermission(permissions, 2) && perms.extensionSettings().isEnabled())).
                then(literal("give").
                        then(argument("player", word()).
                                suggests(SuggestionProviders.serverOnly((server, c, b) -> suggest(perms.getPlayers(), b))).
                                then(argument("level", word()).
                                        suggests(SuggestLiteralString.suggestLiteral(PermsLevels.permNames())).
                                        executes(context -> perms.updatePerms(
                                                context.getSource(),
                                                StringArgument.getString(context, "player"),
                                                StringArgument.getString(context, "level")))))));
    }
}
