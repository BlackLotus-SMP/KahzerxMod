package com.kahzerx.kahzerxmod.extensions.whereExtension;

import net.minecraft.commands.suggestions.SuggestionProviders;
import com.kahzerx.kahzerxmod.utils.PermUtils;
import com.kahzerx.kahzerxmod.extensions.permsExtension.PermsLevels;
import com.kahzerx.kahzerxmod.utils.DimUtils;
import com.kahzerx.kahzerxmod.utils.PlayerUtils;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import static net.minecraft.commands.suggestions.SuggestionContext.suggest;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class WhereCommand {
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, WhereExtension where) {
        dispatcher.register(literal("where").
                requires(PermUtils.requires(permissions -> where.extensionSettings().isEnabled() && where.getPermsExtension().extensionSettings().isEnabled() && permissions.hasPermission(PermsLevels.MEMBER.permission()))).
                then(argument("player", StringArgument.word()).
                        suggests(SuggestionProviders.serverOnly((server, c, b) -> suggest(server.getPlayerNames(), b))).
                        executes(context -> {
                            ServerPlayer playerEntity = context.getSource().getServer().getPlayerList().getPlayerByName(StringArgument.getString(context, "player"));
                            if (playerEntity != null) {
                                context.getSource().sendSuccess(() -> Component.literal(String.format(
                                        "%s %s %s",
                                        PlayerUtils.getPlayerWithColor(playerEntity),
                                        DimUtils.getDimensionWithColor(playerEntity.level()),
                                        DimUtils.formatCoords(playerEntity.getX(), playerEntity.getY(), playerEntity.getZ())
                                )), false);
                            }
                            return 1;
                        })));
    }
}
