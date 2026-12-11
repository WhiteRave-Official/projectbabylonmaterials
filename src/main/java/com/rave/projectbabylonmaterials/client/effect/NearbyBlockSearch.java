package com.rave.projectbabylonmaterials.client.effect;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.Predicate;

final class NearbyBlockSearch {
    private NearbyBlockSearch() {
    }

    static void collect(ClientLevel level, BlockPos origin, int range, Predicate<BlockState> matches, List<BlockPos> results) {
        results.clear();
        int minX = origin.getX() - range;
        int maxX = origin.getX() + range;
        int minY = Math.max(level.getMinBuildHeight(), origin.getY() - range);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, origin.getY() + range);
        int minZ = origin.getZ() - range;
        int maxZ = origin.getZ() + range;
        var cursor = new BlockPos.MutableBlockPos();
        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (int sectionY = minY >> 4; sectionY <= maxY >> 4; sectionY++) {
                    var section = chunk.getSection(level.getSectionIndexFromSectionY(sectionY));
                    if (section.hasOnlyAir() || !section.maybeHas(matches)) {
                        continue;
                    }
                    for (int y = Math.max(minY, sectionY << 4); y <= Math.min(maxY, (sectionY << 4) + 15); y++) {
                        for (int x = Math.max(minX, cx << 4); x <= Math.min(maxX, (cx << 4) + 15); x++) {
                            for (int z = Math.max(minZ, cz << 4); z <= Math.min(maxZ, (cz << 4) + 15); z++) {
                                if (matches.test(section.getBlockState(x & 15, y & 15, z & 15))) {
                                    results.add(cursor.set(x, y, z).immutable());
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
