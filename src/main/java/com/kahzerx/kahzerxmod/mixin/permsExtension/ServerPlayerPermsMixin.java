package com.kahzerx.kahzerxmod.mixin.permsExtension;

import com.kahzerx.kahzerxmod.extensions.permsExtension.PermsExtension;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// ServerPlayer#permissions se recalcula en cada llamada y es lo que ven el árbol de comandos del jugador
// (ServerPlayerSuggestionContext), el parseo al ejecutar (CommandSourceStack) y las sugerencias.
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerPermsMixin {
    @ModifyReturnValue(method = "permissions", at = @At("RETURN"))
    private PermissionSet addPermsLevels(PermissionSet permissions) {
        return PermsExtension.withPlayerLevels((ServerPlayer) (Object) this, permissions);
    }
}
