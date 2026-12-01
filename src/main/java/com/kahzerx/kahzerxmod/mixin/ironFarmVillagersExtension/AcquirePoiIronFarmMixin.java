package com.kahzerx.kahzerxmod.mixin.ironFarmVillagersExtension;

import com.kahzerx.kahzerxmod.extensions.ironFarmVillagersExtension.EnclosedVillagers;
import com.kahzerx.kahzerxmod.extensions.ironFarmVillagersExtension.IronFarmVillagersExtension;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.AcquirePoi;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

/**
 * Shrinks the 48 block POI scan radius for enclosed villagers. Only the constant is touched, so
 * Lithium's redirect of the scan itself (it captures the radius argument) keeps working on top.
 */
@Mixin(AcquirePoi.class)
public abstract class AcquirePoiIronFarmMixin {
    @ModifyExpressionValue(method = "lambda$create$3", at = @At(value = "CONSTANT", args = "intValue=48"))
    private static int kahzerx$enclosedScanRadius(int radius, @Local(argsOnly = true) Predicate<Holder<PoiType>> poiType, @Local(argsOnly = true) PathfinderMob body) {
        if (IronFarmVillagersExtension.isExtensionEnabled && body instanceof Villager villager) {
            return EnclosedVillagers.scanRadius(villager, poiType, radius);
        }
        return radius;
    }
}
