package com.kahzerx.kahzerxmod.extensions.ironFarmVillagersExtension;

import com.kahzerx.kahzerxmod.Extensions;
import com.kahzerx.kahzerxmod.extensions.ExtensionSettings;
import com.kahzerx.kahzerxmod.extensions.GenericExtension;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

import java.util.HashMap;

public class IronFarmVillagersExtension extends GenericExtension implements Extensions {
    public static boolean isExtensionEnabled = false;

    public IronFarmVillagersExtension(HashMap<String, String> fileSettings) {
        super(new ExtensionSettings(fileSettings, "ironFarmVillagers", "Villagers that cannot take a single step only search for job sites, beds and bells within the range they could claim them from. Same result as vanilla, without the 48 block scan."));
    }

    @Override
    public ExtensionSettings extensionSettings() {
        return this.getSettings();
    }

    @Override
    public void onServerRun(MinecraftServer minecraftServer) {
        isExtensionEnabled = this.getSettings().isEnabled();
    }

    @Override
    public void onExtensionEnabled(CommandSourceStack source) {
        isExtensionEnabled = true;
    }

    @Override
    public void onExtensionDisabled(CommandSourceStack source) {
        isExtensionEnabled = false;
    }
}
