package com.bubie.job;

import com.bubie.entity.WorkArea;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Miner's branch tunnel in an area: a 1×2 corridor on the area's bottom layer, along {@code forward} from the
 * area's edge, with side branches every 4 blocks that reach the area's sides, and a torch every 8 blocks. The server
 * digs it (MinerJob) and the 3D view draws it, from the same numbers.
 * <p>
 * Without a direction (areas from before, or marked with the Clipboard) it runs along the area's long side, east or
 * south, from its lowest corner.
 */
public record TunnelPlan(List<BlockPos> floors, Set<BlockPos> torches, List<AABB> segments, Direction forward) {
    /** Blocks between branches, and between torches along the corridor. */
    public static final int BRANCH_EVERY = 4, TORCH_EVERY = 8;

    public static TunnelPlan of(WorkArea area, @Nullable Direction direction) {
        Direction forward = direction != null && direction.getAxis().isHorizontal() ? direction
                : area.sizeX() >= area.sizeZ() ? Direction.EAST : Direction.SOUTH;
        boolean alongX = forward.getAxis() == Direction.Axis.X;
        int length = alongX ? area.sizeX() : area.sizeZ();
        int width = alongX ? area.sizeZ() : area.sizeX();
        int half = (width - 1) / 2;
        int y = area.min().getY();
        BlockPos min = area.min(), max = area.max();
        // the entrance is on the edge the corridor leaves from, in the middle of it
        int startAlong = forward.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? (alongX ? min.getX() : min.getZ()) : (alongX ? max.getX() : max.getZ());
        BlockPos start = alongX ? new BlockPos(startAlong, y, min.getZ() + half) : new BlockPos(min.getX() + half, y, startAlong);

        Direction left = forward.getCounterClockWise(), right = forward.getClockWise();
        int leftLen = reach(left, half, width), rightLen = reach(right, half, width);

        List<BlockPos> floors = new ArrayList<>();
        Set<BlockPos> torches = new HashSet<>();
        List<AABB> segments = new ArrayList<>();
        BlockPos end = start.relative(forward, Math.max(0, length - 1));
        segments.add(cells(start, end));
        for (int i = 0; i < length; i++) {
            BlockPos main = start.relative(forward, i);
            floors.add(main);
            if (i % TORCH_EVERY == BRANCH_EVERY) torches.add(main);
            if (i > 0 && i % BRANCH_EVERY == 0) {
                for (int j = 1; j <= leftLen; j++) floors.add(main.relative(left, j));
                for (int j = 1; j <= rightLen; j++) floors.add(main.relative(right, j));
                if (leftLen > 0) segments.add(cells(main.relative(left, 1), main.relative(left, leftLen)));
                if (rightLen > 0) segments.add(cells(main.relative(right, 1), main.relative(right, rightLen)));
            }
        }
        return new TunnelPlan(floors, torches, segments, forward);
    }

    /** How far a branch goes to one side: to the area's edge on that side of the corridor. */
    private static int reach(Direction side, int half, int width) {
        return side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? width - 1 - half : half;
    }

    /** The 2-high box of tunnel between two floor cells. */
    private static AABB cells(BlockPos a, BlockPos b) {
        return new AABB(Math.min(a.getX(), b.getX()), a.getY(), Math.min(a.getZ(), b.getZ()),
                Math.max(a.getX(), b.getX()) + 1, a.getY() + 2, Math.max(a.getZ(), b.getZ()) + 1);
    }

    /** The direction of a drag from {@code from} to {@code to} on the ground: the larger of the two moves. */
    public static Direction dragDirection(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ();
        if (Math.abs(dx) >= Math.abs(dz)) return dx >= 0 ? Direction.EAST : Direction.WEST;
        return dz >= 0 ? Direction.SOUTH : Direction.NORTH;
    }
}
