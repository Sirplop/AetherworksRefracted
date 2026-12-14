package net.sirplop.aetherworks.item;

import com.google.common.math.StatsAccumulator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.sirplop.aetherworks.worldgen.MeteorPlacer;
import net.sirplop.aetherworks.worldgen.MeteorStructure;
import net.sirplop.aetherworks.worldgen.PlacedMeteorSettings;

public class DebugMeteorItem extends Item {
    public DebugMeteorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide)
            return InteractionResult.SUCCESS;

        RandomSource random = level.random;
        ChunkPos chunkPos = new ChunkPos(context.getClickedPos());

        final int centerX = chunkPos.getMinBlockX() + 4 + random.nextInt(8);
        final int centerZ = chunkPos.getMinBlockZ() + 4 + random.nextInt(8);

        float[] sizes = MeteorStructure.rollMeteorSizes(random);
        final float meteoriteXSize = sizes[0];
        final float meteoriteYSize = sizes[1];
        final float meteoriteZSize = sizes[2];

        final int yOffset = (int) Math.ceil(meteoriteYSize) + 2;
        StatsAccumulator stats = new StatsAccumulator();
        int scanRadiusX = (int) Math.max(1, meteoriteXSize * 2);
        int scanRadiusZ = (int) Math.max(1, meteoriteZSize * 2);
        for (int x = -scanRadiusX; x <= scanRadiusX; x++) {
            for (int z = -scanRadiusZ; z <= scanRadiusZ; z++) {
                stats.add(level.getHeight(Heightmap.Types.OCEAN_FLOOR, centerX + x, centerZ + z));
            }
        }
        int centerY = (int) stats.mean();
        if (stats.populationVariance() > 5) {
            centerY -= (int) ((stats.mean() - stats.min()) * 0.75);
        }
        centerY -= yOffset;
        centerY = Math.max(level.getMinBuildHeight() + yOffset, centerY);

        BlockPos actualPos = new BlockPos(centerX, centerY, centerZ);
        final int range = 16;
        BoundingBox boundingBox = new BoundingBox(chunkPos.getMinBlockX() - range, actualPos.getY() - (int)meteoriteYSize,
                chunkPos.getMinBlockZ() - range, chunkPos.getMaxBlockX() + range, actualPos.getY() + (int)meteoriteYSize,
                chunkPos.getMaxBlockZ() + range);

        MeteorPlacer.place(level, new PlacedMeteorSettings(actualPos, meteoriteXSize, meteoriteYSize, meteoriteZSize, false),
                boundingBox, random);
        return InteractionResult.SUCCESS;
    }
}
