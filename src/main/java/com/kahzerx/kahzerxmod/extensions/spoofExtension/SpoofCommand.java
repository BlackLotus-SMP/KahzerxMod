package com.kahzerx.kahzerxmod.extensions.spoofExtension;

import net.minecraft.commands.suggestions.SuggestionProviders;
import com.kahzerx.kahzerxmod.utils.PermUtils;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import static net.minecraft.commands.suggestions.SuggestionContext.suggest;
import static net.minecraft.commands.Commands.literal;

public class SpoofCommand {
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, SpoofExtension spoof) {
        dispatcher.register(literal("spoof").
                requires(PermUtils.requires(permissions -> PermUtils.hasPermission(permissions, 2) && spoof.extensionSettings().isEnabled())).
                then(Commands.argument("player", StringArgument.word()).
                        suggests(SuggestionProviders.serverOnly((server, c, b) -> suggest(server.getPlayerNames(), b))).
                        then(Commands.literal("enderChest").
                                executes(context -> spoof.spoofEC(
                                        context.getSource(),
                                        StringArgument.getString(context, "player"))))
                        /* then(CommandManager.literal("inventory"). // TODO either fix the player interaction or disable completely as in readonly
                                executes(context -> spoof.spoofInv(
                                        context.getSource(),
                                        StringArgument.getString(context, "player"))))*/));
    }
}
