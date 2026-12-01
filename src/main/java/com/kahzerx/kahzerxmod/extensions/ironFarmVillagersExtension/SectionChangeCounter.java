package com.kahzerx.kahzerxmod.extensions.ironFarmVillagersExtension;

/**
 * Implemented by LevelChunkSection: bumped on every setBlockState, so a cached result that depends
 * on the blocks of a section can tell whether any of them changed since it was computed.
 */
public interface SectionChangeCounter {
    int kahzerx$changes();
}
