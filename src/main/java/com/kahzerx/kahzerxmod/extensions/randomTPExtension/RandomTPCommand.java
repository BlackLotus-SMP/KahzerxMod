package com.kahzerx.kahzerxmod.extensions.randomTPExtension;

import com.kahzerx.kahzerxmod.utils.PermUtils;
import com.kahzerx.kahzerxmod.extensions.permsExtension.PermsLevels;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

import static net.minecraft.commands.Commands.literal;

public class RandomTPCommand {
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, RandomTPExtension rTP) {
        dispatcher.register(literal("randomTP").
                requires(PermUtils.requires(permissions -> rTP.extensionSettings().isEnabled() && rTP.getPermsExtension().extensionSettings().isEnabled() && permissions.hasPermission(PermsLevels.MEMBER.permission()))).
                executes(context -> rTP.tpAndSpawnPoint(context.getSource())));
        dispatcher.register(literal("rTP").
                requires(PermUtils.requires(permissions -> rTP.extensionSettings().isEnabled() && rTP.getPermsExtension().extensionSettings().isEnabled() && permissions.hasPermission(PermsLevels.MEMBER.permission()))).
                executes(context -> rTP.tpAndSpawnPoint(context.getSource())));
    }
}
