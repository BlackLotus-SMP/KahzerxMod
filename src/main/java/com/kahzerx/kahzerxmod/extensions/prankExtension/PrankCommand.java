package com.kahzerx.kahzerxmod.extensions.prankExtension;

import net.minecraft.commands.suggestions.SuggestLiteralString;
import com.kahzerx.kahzerxmod.utils.PermUtils;
import com.kahzerx.kahzerxmod.utils.MarkEnum;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class PrankCommand {
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, PrankExtension prankExtension) {
        dispatcher.register(literal("prank").
                requires(PermUtils.whenEnabled(() -> prankExtension.extensionSettings().isEnabled())).
                then(argument("level", IntegerArgument.integer(0, 5)).
                        suggests(SuggestLiteralString.suggestLiteral("0", "1", "2", "3", "4", "5")).
                        executes(context -> {
                            prankExtension.updateLevel(context.getSource().getPlayer(), PrankLevel.idToLevel(IntegerArgument.getInteger(context, "level")));
                            context.getSource().sendSuccess(MarkEnum.TICK.appendMessage(String.format("Prank level > %d", IntegerArgument.getInteger(context, "level"))), false);
                            return 1;
                        })).
                then(literal("info").
                        then(argument("level", IntegerArgument.integer(0, 5)).
                                suggests(SuggestLiteralString.suggestLiteral("0", "1", "2", "3", "4", "5")).
                                executes(context -> {
                                    PrankLevel level = PrankLevel.idToLevel(IntegerArgument.getInteger(context, "level"));
                                    context.getSource().sendSuccess(() -> MarkEnum.INFO.appendText(Component.literal(
                                            String.format("Nivel %d", level.getID())
                                    ).withStyle(style -> style.
                                            withBold(true).
                                            withColor(level.getFormatting())
                                    ).append(Component.literal(
                                            String.format(": %s", level.getDescription())
                                    ).withStyle(style -> style.
                                            withBold(false).
                                            withColor(ChatFormatting.WHITE)))), false);
                                    return 1;
                                }))));
    }
}
