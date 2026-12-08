package com.kahzerx.kahzerxmod.mixin.helperKickExtension;

import com.kahzerx.kahzerxmod.extensions.helperKickExtension.HelperKickExtension;
import com.kahzerx.kahzerxmod.extensions.permsExtension.PermsLevels;
import com.kahzerx.kahzerxmod.utils.PermUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.KickCommand;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(KickCommand.class)
public class KickCommandExtension {
    // En 26.4 /kick usa .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)); se amplía para que
    // también puedan los helpers. Tiene que seguir siendo un PermissionProviderCheck o el árbol vanilla no se convierte.
    @ModifyArg(method = "register", at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;requires(Ljava/util/function/Predicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;"))
    private static Predicate<CommandSourceStack> permissionLevel(Predicate<CommandSourceStack> original) {
        PermissionCheck admins = ((PermissionProviderCheck<?>) original).test();
        return PermUtils.requires(permissions -> admins.check(permissions) || kahzerx$isHelper(permissions));
    }

    @Unique
    private static boolean kahzerx$isHelper(PermissionSet permissions) {
        return HelperKickExtension.isExtensionEnabled &&
                HelperKickExtension.permsExtension != null &&
                HelperKickExtension.permsExtension.extensionSettings().isEnabled() &&
                permissions.hasPermission(PermsLevels.HELPER.permission());
    }
}
