package com.kahzerx.kahzerxmod.extensions.ironFarmVillagersExtension;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Vanilla AcquirePoi (job site, bed, bell) looks for the 5 closest free POIs within 48 blocks, asks
 * the villager's navigation for a path to them with reach = their validRange, and claims one only if
 * that path reaches it. An enclosed villager's path is just its start node (see {@link Enclosure}), so
 * only POIs within validRange (Manhattan, hence also Euclidean) of the start node can ever be claimed,
 * and those are always among the closest ones. Searching validRange + the start node offset around
 * the villager therefore claims exactly the POI vanilla would, without walking every POI section of
 * the 48 block radius every 20-40 ticks.
 */
public final class EnclosedVillagers {
    /** Vanilla builds one predicate per profession plus beds and bells; the cap only guards against mods minting one per villager. */
    private static final int MAX_CACHED_PREDICATES = 256;
    private static final Map<Predicate<Holder<PoiType>>, CachedRange> VALID_RANGES = new ConcurrentHashMap<>();

    private EnclosedVillagers() {
    }

    public static int scanRadius(Villager villager, Predicate<Holder<PoiType>> poiType, int vanillaRadius) {
        // createPath returns the navigation's current path when its target is among the POIs; keep
        // vanilla's POI set whenever there is one so that shortcut sees the same targets.
        if (!villager.getNavigation().isDone() || !(villager.level() instanceof ServerLevel level)) {
            return vanillaRadius;
        }
        int validRange = uniformValidRange(level, poiType);
        if (validRange < 0) {
            return vanillaRadius;
        }
        int startOffset = ((EnclosureHolder) villager).kahzerx$getEnclosure().startOffset(villager);
        if (startOffset < 0) {
            return vanillaRadius;
        }
        return Math.min(vanillaRadius, Math.max(1, validRange) + startOffset);
    }

    /**
     * The reach AcquirePoi pathfinds with is the max validRange among the POIs it found, so the cut is
     * only exact when every POI type the behavior accepts shares one validRange (true for every
     * vanilla job site, beds and bells). Returns -1 otherwise. The predicates test POI type tags, so
     * the answer is cached per datapack reload (the server swaps its resource manager on each one).
     */
    private static int uniformValidRange(ServerLevel level, Predicate<Holder<PoiType>> poiType) {
        Object generation = level.getServer().getResourceManager();
        CachedRange cached = VALID_RANGES.get(poiType);
        if (cached != null && cached.generation() == generation) {
            return cached.range();
        }
        int range = computeUniformValidRange(poiType);
        if (cached != null || VALID_RANGES.size() < MAX_CACHED_PREDICATES) {
            VALID_RANGES.put(poiType, new CachedRange(generation, range));
        }
        return range;
    }

    private static int computeUniformValidRange(Predicate<Holder<PoiType>> poiType) {
        int range = -1;
        for (Holder<PoiType> holder : BuiltInRegistries.POINT_OF_INTEREST_TYPE.asHolderIdMap()) {
            if (!poiType.test(holder)) {
                continue;
            }
            int validRange = holder.value().validRange();
            if (range == -1) {
                range = validRange;
            } else if (range != validRange) {
                return -1;
            }
        }
        return range;
    }

    private record CachedRange(Object generation, int range) {
    }
}
