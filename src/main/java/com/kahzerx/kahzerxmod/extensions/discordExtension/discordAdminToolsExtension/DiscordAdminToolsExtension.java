package com.kahzerx.kahzerxmod.extensions.discordExtension.discordAdminToolsExtension;

import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import com.kahzerx.kahzerxmod.ExtensionManager;
import com.kahzerx.kahzerxmod.Extensions;
import com.kahzerx.kahzerxmod.extensions.discordExtension.DiscordGenericExtension;
import com.kahzerx.kahzerxmod.extensions.discordExtension.commands.BanCommand;
import com.kahzerx.kahzerxmod.extensions.discordExtension.commands.ExaddCommand;
import com.kahzerx.kahzerxmod.extensions.discordExtension.commands.ExremoveCommand;
import com.kahzerx.kahzerxmod.extensions.discordExtension.commands.PardonCommand;
import com.kahzerx.kahzerxmod.extensions.discordExtension.discordExtension.DiscordExtension;
import com.kahzerx.kahzerxmod.extensions.discordExtension.discordWhitelistExtension.DiscordWhitelistExtension;
import com.kahzerx.kahzerxmod.extensions.discordExtension.utils.DiscordUtils;
import com.kahzerx.kahzerxmod.utils.MarkEnum;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.LongArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import java.util.HashMap;

import static net.minecraft.commands.suggestions.SuggestionContext.suggest;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class DiscordAdminToolsExtension extends DiscordGenericExtension implements Extensions {
    private DiscordExtension discordExtension;
    private DiscordWhitelistExtension discordWhitelistExtension;

    private ExtensionManager em = null;

    private final BanCommand banCommand = new BanCommand();
    private final PardonCommand pardonCommand = new PardonCommand();
    private final ExaddCommand exaddCommand = new ExaddCommand();
    private final ExremoveCommand exremoveCommand = new ExremoveCommand();

    public DiscordAdminToolsExtension(HashMap<String, String> fileSettings) {
        super(new DiscordAdminToolsSettings(fileSettings, "discordAdminTools", "Enables !ban, !pardon, !exadd, !exremove on discord AdminChats."));
        this.addCommands(this.banCommand, this.pardonCommand, this.exaddCommand, this.exremoveCommand);
    }

    @Override
    public void onExtensionsReady(ExtensionManager em) {
        this.em = em;
        this.discordWhitelistExtension = (DiscordWhitelistExtension) em.getExtensions().get("discordWhitelist");
        this.discordExtension = (DiscordExtension) em.getExtensions().get("discord");
        if (this.extensionSettings().isEnabled() && (!this.discordWhitelistExtension.extensionSettings().isEnabled() || !this.discordExtension.extensionSettings().isEnabled())) {
            this.extensionSettings().setEnabled(false);
            em.saveSettings();
        }
    }

    @Override
    public void onServerStarted(MinecraftServer minecraftServer) {
        this.getDiscordExtension().getBot().addExtensions(this);
    }

    public DiscordExtension getDiscordExtension() {
        return discordExtension;
    }

    public ExtensionManager getEm() {
        return em;
    }

    @Override
    public DiscordAdminToolsSettings extensionSettings() {
        return (DiscordAdminToolsSettings) this.getSettings();
    }

    @Override
    public void onExtensionEnabled(CommandSourceStack source) {}

    @Override
    public void onExtensionDisabled(CommandSourceStack source) {}

    @Override
    public boolean processCommands(MessageReceivedEvent event, String message, MinecraftServer server) {
        CommandFound commandFound = this.findValidCommand(event, message, this.extensionSettings().getAdminChats(), this.extensionSettings().isShouldFeedback(), this.getDiscordExtension().extensionSettings().getPrefix());
        if (!commandFound.found()) {
            return false;
        }
        if (commandFound.command() != null) {
            commandFound.command().executeCommand(event, server, this.getEm());
            return true;
        }
        return false;
    }

    @Override
    public void settingsCommand(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.
                then(literal("shouldFeedback").
                        then(argument("feedback", BooleanArgument.bool()).
                                executes(context -> {
                                    this.extensionSettings().setShouldFeedback(BooleanArgument.getBool(context, "feedback"));
                                    context.getSource().sendSuccess(() -> this.getBooleanSettingMessage(true, this.extensionSettings().isShouldFeedback(), this.em.getSettingsBaseCommand(), this.extensionSettings().getName(), "shouldFeedback"), false);
                                    this.em.saveSettings();
                                    return 1;
                                })).
                        executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal("\n" + this.extensionSettings().getName() + "/shouldFeedback\n").withStyle(style -> style.withBold(true)).
                                    append(MarkEnum.INFO.appendMsg("The bot should respond to user commands\n", ChatFormatting.GRAY).withStyle(style -> style.withBold(false))).
                                    append(this.getBooleanSettingMessage(false, this.extensionSettings().isShouldFeedback(), this.em.getSettingsBaseCommand(), this.extensionSettings().getName(), "shouldFeedback")), false);
                            return 1;
                        })).
                then(literal("adminChats").
                        then(literal("add").
                                then(argument("chatID", LongArgument.longArg()).
                                        suggests(SuggestLiteralString.suggestLiteral("1234")).
                                        executes(context -> {
                                            long chat = LongArgument.getLong(context, "chatID");
                                            if (this.extensionSettings().getAdminChats().contains(chat)) {
                                                context.getSource().sendSuccess(() -> MarkEnum.CROSS.appendText(this.formatLongID("The chat ID ", chat, " was already on the list", true, false, this.em.getSettingsBaseCommand(), this.extensionSettings().getName(), "adminChats")), false);
                                            } else {
                                                this.extensionSettings().addAdminChatID(chat);
                                                context.getSource().sendSuccess(() -> MarkEnum.TICK.appendText(this.formatLongID("The chat with ID ", chat, " has been", true, true, this.em.getSettingsBaseCommand(), this.extensionSettings().getName(), "adminChats")), false);
                                                this.em.saveSettings();
                                            }
                                            return 1;
                                        }))).
                        then(literal("remove").
                                then(argument("chatID", LongArgument.longArg()).
                                        suggests(SuggestionProviders.serverOnly((server, c, b) -> suggest(this.extensionSettings().getAdminChats().stream().map(Object::toString), b))).
                                        executes(context -> {
                                            long chat = LongArgument.getLong(context, "chatID");
                                            if (this.extensionSettings().getAdminChats().contains(chat)) {
                                                this.extensionSettings().removeAdminChatID(chat);
                                                context.getSource().sendSuccess(() -> MarkEnum.TICK.appendText(this.formatLongID("The chat with ID ", chat, " has been", false, true, this.em.getSettingsBaseCommand(), this.extensionSettings().getName(), "adminChats")), false);
                                                this.em.saveSettings();
                                            } else {
                                                context.getSource().sendSuccess(() -> MarkEnum.CROSS.appendText(this.formatLongID("The chat ID ", chat, " does not exist!", false, false, this.em.getSettingsBaseCommand(), this.extensionSettings().getName(), "adminChats")), false);
                                            }
                                            return 1;
                                        }))).
                        then(literal("list").
                                executes(context -> {
                                    MutableComponent chats = Component.literal("");
                                    int chatCount = this.extensionSettings().getAdminChats().size();
                                    if (chatCount == 0) {
                                        chats.append(Component.literal("Not set!").withStyle(style -> style.
                                                withColor(ChatFormatting.RED).
                                                withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to add!"))).
                                                withClickEvent(new ClickEvent.SuggestCommand(String.format("/%s %s adminChats add ", this.em.getSettingsBaseCommand(), this.extensionSettings().getName())))));
                                    } else {
                                        chats.
                                                append(Component.literal("[+]").withStyle(style -> style.
                                                        withColor(ChatFormatting.GREEN).
                                                        withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to add!"))).
                                                        withClickEvent(new ClickEvent.SuggestCommand(String.format("/%s %s adminChats add ", this.em.getSettingsBaseCommand(), this.extensionSettings().getName()))))).
                                                append(Component.literal(" ")).
                                                append(Component.literal("[-]\n").withStyle(style -> style.
                                                        withColor(ChatFormatting.RED).
                                                        withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to remove!"))).
                                                        withClickEvent(new ClickEvent.SuggestCommand(String.format("/%s %s adminChats remove ", this.em.getSettingsBaseCommand(), this.extensionSettings().getName())))));
                                        for (int i = 0; i < chatCount; i++) {
                                            long chat = this.extensionSettings().getAdminChats().get(i);
                                            chats.
                                                    append(MarkEnum.DOT.appendText(Component.literal(String.format("%d", chat)).withStyle(style -> style.
                                                            withHoverEvent(new HoverEvent.ShowText(Component.literal(String.format("Click to copy %d", chat)))).
                                                            withBold(false).
                                                            withClickEvent(new ClickEvent.CopyToClipboard(String.format("%d", chat)))), ChatFormatting.GRAY)).
                                                    append(Component.literal(" ")).
                                                    append(MarkEnum.CROSS.getFormattedIdentifier().withStyle(style -> style.
                                                            withHoverEvent(new HoverEvent.ShowText(Component.literal(String.format("Click to delete %d", chat)))).
                                                            withClickEvent(new ClickEvent.RunCommand(String.format("/%s %s adminChats remove %d", this.em.getSettingsBaseCommand(), this.extensionSettings().getName(), chat))))).
                                                    append(i == chatCount-1 ? Component.literal("") : Component.literal("\n"));
                                        }
                                    }
                                    context.getSource().sendSuccess(() -> Component.literal("\n" + this.extensionSettings().getName() + "/adminChats/list" + "\n").withStyle(style -> style.withBold(true)).
                                            append(chats), false);
                                    return 1;
                                })).
                        executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal("\n" + this.extensionSettings().getName() + "/adminChats\n").withStyle(style -> style.withBold(true)).
                                    append(MarkEnum.INFO.appendMsg("ChatIDs where !ban, !pardon, !exadd and !exremove work\n", ChatFormatting.GRAY).withStyle(style -> style.withBold(false))).
                                    append(Component.literal("[Chats]").withStyle(style -> style.
                                            withColor(ChatFormatting.DARK_GRAY).
                                            withUnderlined(true).
                                            withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to display the already added adminChats chat IDs"))).
                                            withClickEvent(new ClickEvent.RunCommand(String.format("/%s %s adminChats list", this.em.getSettingsBaseCommand(), this.extensionSettings().getName()))))), false);
                            return 1;
                        }));
    }
}
