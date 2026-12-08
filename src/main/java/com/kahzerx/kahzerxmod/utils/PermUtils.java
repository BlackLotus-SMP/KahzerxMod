package com.kahzerx.kahzerxmod.utils;

import com.mojang.serialization.MapCodec;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public class PermUtils {
    // Equivalente al antiguo CommandSourceStack#hasPermission(int) (niveles de op 0-4).
    public static boolean hasPermission(CommandSourceStack source, int level) {
        return hasPermission(source.permissions(), level);
    }

    public static boolean hasPermission(PermissionSet permissions, int level) {
        return permissions.hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
    }

    // Desde 26.4 el requires de un nodo tiene que ser un PermissionProviderCheck: cualquier otro Predicate lanza
    // UnsupportedOperationException al convertir el árbol (CommandBox#convertNodePermissionCheck). El check solo
    // recibe el PermissionSet del source, no el source; los niveles de PermsExtension viajan en él (ServerPlayerPermsMixin).
    public static PermissionProviderCheck<CommandSourceStack> requires(Predicate<PermissionSet> check) {
        return Commands.hasPermission(new DynamicCheck(check));
    }

    public static PermissionProviderCheck<CommandSourceStack> whenEnabled(BooleanSupplier enabled) {
        return requires(permissions -> enabled.getAsBoolean());
    }

    public static PermissionProviderCheck<CommandSourceStack> opLevel(int level) {
        return Commands.hasPermission(new PermissionCheck.Require(new Permission.HasCommandLevel(PermissionLevel.byId(level))));
    }

    private record DynamicCheck(Predicate<PermissionSet> test) implements PermissionCheck {
        @Override
        public boolean check(PermissionSet permissions) {
            return this.test.test(permissions);
        }

        // Solo el informe de comandos del data generator (CommandsReport) serializa los requisitos.
        @Override
        public MapCodec<? extends PermissionCheck> codec() {
            throw new UnsupportedOperationException("KahzerxMod command requirements are not serializable");
        }
    }
}
