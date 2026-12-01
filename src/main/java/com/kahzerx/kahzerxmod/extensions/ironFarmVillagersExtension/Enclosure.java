package com.kahzerx.kahzerxmod.extensions.ironFarmVillagersExtension;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.phys.AABB;

/**
 * Whether the villager's own vanilla node evaluator offers any step out of its start node.
 *
 * <p>With zero neighbours the vanilla A* in PathFinder only ever visits the start node, so every path
 * this villager can compute is that single node, "reached" exactly when a target lies within the
 * requested Manhattan reach of it. The result is a pure function of the villager's bounding box and
 * movement state plus the blocks the evaluator reads (at most 2 blocks around the start node
 * horizontally, from the max fall distance below to the jump height above), so it is cached and only
 * trusted while all of those are unchanged: the box, the state flags, and the change counter of every
 * chunk section that box of blocks touches.
 */
public final class Enclosure {
    private static final int UNKNOWN = -2;
    private static final int OPEN = -1;
    /** Compute only for villagers that kept the same box this long; moving villagers never pay for it. */
    private static final int STATIONARY_TICKS = 100;
    /** Evaluator reads up to 2 blocks from the start node horizontally, +1 for the bounding box corners. */
    private static final int HORIZONTAL_READ = 3;
    /** Jump node + mob height + neighbour block checks. */
    private static final int UP_READ = 4;
    /** Below the max fall distance: the floor block + neighbour block checks. */
    private static final int DOWN_READ_MARGIN = 3;
    private static final LevelChunkSection[] NO_SECTIONS = new LevelChunkSection[0];
    private static final int[] NO_CHANGES = new int[0];

    private int startOffset = UNKNOWN;
    private Level level;
    private AABB box;
    private boolean onGround;
    private boolean floating;
    private int maxFall;
    private float upStep;
    private LevelChunkSection[] sections = NO_SECTIONS;
    private int[] changes = NO_CHANGES;

    private AABB seenBox;
    private long seenSince;

    /**
     * Ceil of the distance from the villager's block position to its pathfinding start node when it
     * is enclosed, or -1 when it is not (or when that is not known yet).
     */
    public int startOffset(Villager villager) {
        if (this.startOffset != UNKNOWN && this.isCurrent(villager)) {
            return this.startOffset;
        }
        this.startOffset = UNKNOWN;
        AABB current = villager.getBoundingBox();
        long now = villager.level().getGameTime();
        if (!current.equals(this.seenBox)) {
            this.seenBox = current;
            this.seenSince = now;
            return OPEN;
        }
        if (now - this.seenSince < STATIONARY_TICKS || !(villager.level() instanceof ServerLevel level)) {
            return OPEN;
        }
        this.compute(villager, level);
        return this.startOffset;
    }

    private boolean isCurrent(Villager villager) {
        if (this.level != villager.level()
                || this.onGround != villager.onGround()
                || this.floating != villager.isInFloatableFluid()
                || this.maxFall != villager.getMaxFallDistance()
                || this.upStep != villager.maxUpStep()
                || !this.box.equals(villager.getBoundingBox())) {
            return false;
        }
        for (int i = 0; i < this.sections.length; i++) {
            if (((SectionChangeCounter) this.sections[i]).kahzerx$changes() != this.changes[i]) {
                return false;
            }
        }
        return true;
    }

    private void compute(Villager villager, ServerLevel level) {
        this.level = level;
        this.box = villager.getBoundingBox();
        this.onGround = villager.onGround();
        this.floating = villager.isInFloatableFluid();
        this.maxFall = villager.getMaxFallDistance();
        this.upStep = villager.maxUpStep();

        BlockPos pos = villager.blockPosition();
        Node start = null;
        int neighbors = -1;
        // getStart() only stays inside the tracked blocks when the villager stands on the ground.
        if (this.onGround && !this.floating) {
            int reach = HORIZONTAL_READ + 1;
            PathNavigationRegion region = new PathNavigationRegion(level, pos.offset(-reach, -reach, -reach), pos.offset(reach, reach, reach));
            NodeEvaluator evaluator = villager.getNavigation().getNodeEvaluator();
            evaluator.prepare(region, villager);
            try {
                start = evaluator.getStart();
                if (start != null) {
                    neighbors = evaluator.getNeighbors(new Node[32], start);
                }
            } finally {
                evaluator.done();
            }
        }

        BlockPos startPos = start != null ? start.asBlockPos() : pos;
        if (!this.trackSections(level, pos, startPos)) {
            this.startOffset = UNKNOWN;
            return;
        }
        this.startOffset = neighbors == 0 ? Mth.ceil(Math.sqrt(startPos.distSqr(pos))) : OPEN;
    }

    private boolean trackSections(ServerLevel level, BlockPos a, BlockPos b) {
        int minSectionX = (Math.min(a.getX(), b.getX()) - HORIZONTAL_READ) >> 4;
        int maxSectionX = (Math.max(a.getX(), b.getX()) + HORIZONTAL_READ) >> 4;
        int minSectionZ = (Math.min(a.getZ(), b.getZ()) - HORIZONTAL_READ) >> 4;
        int maxSectionZ = (Math.max(a.getZ(), b.getZ()) + HORIZONTAL_READ) >> 4;
        int minSectionY = Math.max(level.getMinSectionY(), (Math.min(a.getY(), b.getY()) - this.maxFall - DOWN_READ_MARGIN) >> 4);
        int maxSectionY = Math.min(level.getMaxSectionY(), (Math.max(a.getY(), b.getY()) + UP_READ) >> 4);
        int count = Math.max(0, (maxSectionX - minSectionX + 1) * (maxSectionZ - minSectionZ + 1) * (maxSectionY - minSectionY + 1));
        LevelChunkSection[] tracked = new LevelChunkSection[count];
        int[] counts = new int[count];
        int i = 0;
        for (int sectionX = minSectionX; sectionX <= maxSectionX; sectionX++) {
            for (int sectionZ = minSectionZ; sectionZ <= maxSectionZ; sectionZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(sectionX, sectionZ);
                if (chunk == null) {
                    this.sections = NO_SECTIONS;
                    this.changes = NO_CHANGES;
                    return false;
                }
                for (int sectionY = minSectionY; sectionY <= maxSectionY; sectionY++) {
                    LevelChunkSection section = chunk.getSection(level.getSectionIndexFromSectionY(sectionY));
                    tracked[i] = section;
                    counts[i] = ((SectionChangeCounter) section).kahzerx$changes();
                    i++;
                }
            }
        }
        this.sections = tracked;
        this.changes = counts;
        return true;
    }
}
