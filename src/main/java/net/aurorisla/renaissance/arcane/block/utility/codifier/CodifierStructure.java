package net.aurorisla.renaissance.arcane.block.utility.codifier;

import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Structure check for the codifier: 7 wide, 2 deep, 3 high shell of frame blocks around the core.
 * The core sits at the front centre of the bottom layer.
 */
public final class CodifierStructure {
    private static final List<BlockPos> FRAME_OFFSETS = buildOffsets();

    private CodifierStructure() {
    }

    private static List<BlockPos> buildOffsets() {
        List<BlockPos> offsets = new ArrayList<>();
        for (int y = 0; y < 3; y++) {
            for (int x = -2; x <= 2; x++) {
                offsets.add(new BlockPos(x, y, 1));
            }
            offsets.add(new BlockPos(-3, y, 0));
            offsets.add(new BlockPos(3, y, 0));
        }
        return List.copyOf(offsets);
    }

    public static List<BlockPos> framePositions(BlockPos core) {
        List<BlockPos> positions = new ArrayList<>(FRAME_OFFSETS.size());
        for (BlockPos offset : FRAME_OFFSETS) {
            positions.add(core.offset(offset));
        }
        return positions;
    }

    public static boolean isValid(Level level, BlockPos core) {
        for (BlockPos pos : framePositions(core)) {
            if (!level.getBlockState(pos).is(ARBlocks.CODIFIER_FRAME.get())) {
                return false;
            }
        }
        return true;
    }
}
