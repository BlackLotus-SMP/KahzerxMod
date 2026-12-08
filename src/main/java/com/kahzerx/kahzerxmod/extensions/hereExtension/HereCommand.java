package com.kahzerx.kahzerxmod.extensions.hereExtension;

import net.minecraft.commands.suggestions.SuggestionProviders;
import com.kahzerx.kahzerxmod.utils.PermUtils;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import static net.minecraft.commands.suggestions.SuggestionContext.suggest;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class HereCommand {
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, HereExtension here) {
        dispatcher.register(literal("here").
                requires(PermUtils.whenEnabled(() -> here.extensionSettings().isEnabled())).
                then(literal("to").
                        then(argument("player", StringArgument.word()).
                                suggests(SuggestionProviders.serverOnly((server, c, b) -> suggest(server.getPlayerNames(), b))).
                                executes(context -> {
                                    ServerPlayer playerEntity = context.getSource().getServer().getPlayerList().getPlayerByName(StringArgument.getString(context, "player"));
                                    if (playerEntity != null) {
                                        return here.sendLocation(context.getSource(), playerEntity);
                                    }
                                    return 1;
                                }))).
                executes(context -> here.sendLocation(context.getSource(), null)));
    }
}
