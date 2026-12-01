package com.kahzerx.kahzerxmod.mixin.ironFarmVillagersExtension;

import com.kahzerx.kahzerxmod.extensions.ironFarmVillagersExtension.SectionChangeCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LevelChunkSection.class)
public abstract class LevelChunkSectionIronFarmMixin implements SectionChangeCounter {
    @Unique private int kahzerx$changes;

    // ModifyVariable instead of Inject: no CallbackInfo allocation on the hottest block write path.
    @ModifyVariable(method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("HEAD"), argsOnly = true)
    private BlockState kahzerx$countChange(BlockState state) {
        this.kahzerx$changes++;
        return state;
    }

    @Override
    public int kahzerx$changes() {
        return this.kahzerx$changes;
    }
}
