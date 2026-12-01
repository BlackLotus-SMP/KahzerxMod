package com.kahzerx.kahzerxmod.mixin.ironFarmVillagersExtension;

import com.kahzerx.kahzerxmod.extensions.ironFarmVillagersExtension.Enclosure;
import com.kahzerx.kahzerxmod.extensions.ironFarmVillagersExtension.EnclosureHolder;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Villager.class)
public abstract class VillagerIronFarmMixin implements EnclosureHolder {
    @Unique private Enclosure kahzerx$enclosure;

    @Override
    public Enclosure kahzerx$getEnclosure() {
        if (this.kahzerx$enclosure == null) {
            this.kahzerx$enclosure = new Enclosure();
        }
        return this.kahzerx$enclosure;
    }
}
