package com.kahzerx.kahzerxmod.utils;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

import java.util.function.Consumer;

// Lo implementa Commands vía CommandEventsMixin. Desde 26.4 Commands copia su dispatcher a un SuggestionBox
// y a un ParseBox al construirse, así que los comandos que se añaden después obligan a regenerar ambas copias.
public interface CommandTreeHolder {
    void kahzerx$registerCommands(Consumer<CommandDispatcher<CommandSourceStack>> registration);
}
