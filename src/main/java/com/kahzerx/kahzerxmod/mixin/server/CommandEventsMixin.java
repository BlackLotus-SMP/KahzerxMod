package com.kahzerx.kahzerxmod.mixin.server;

import com.kahzerx.kahzerxmod.utils.CommandTreeHolder;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.SuggestionBox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(Commands.class)
public class CommandEventsMixin implements CommandTreeHolder {
    @Shadow @Final @Mutable private SuggestionBox suggestionBox;
    @Shadow @Final @Mutable private ParseBox parseBox;
    @Unique private CommandDispatcher<CommandSourceStack> kahzerx$dispatcher;

    // El constructor convierte su dispatcher en las dos cajas y lo descarta; se guarda el árbol completo
    // porque las extensiones se cargan después de construir Commands.
    @Inject(method = "<init>", at = @At("TAIL"))
    private void keepDispatcher(Consumer<CommandDispatcher<CommandSourceStack>> commandRegistration, CallbackInfo ci, @Local CommandDispatcher<CommandSourceStack> dispatcher) {
        this.kahzerx$dispatcher = dispatcher;
    }

    @Override
    public void kahzerx$registerCommands(Consumer<CommandDispatcher<CommandSourceStack>> registration) {
        registration.accept(this.kahzerx$dispatcher);
        this.suggestionBox = SuggestionBox.fromFullTree(this.kahzerx$dispatcher);
        this.parseBox = ParseBox.fromFullTree(this.kahzerx$dispatcher);
    }
}
