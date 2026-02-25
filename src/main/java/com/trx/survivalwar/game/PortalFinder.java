package com.trx.survivalwar.game;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.util.StructureSearchResult;

import java.util.ArrayList;
import java.util.List;

public class PortalFinder {

    public static Location findEndPortalCenter(World world) {
        StructureSearchResult result = world.locateNearestStructure(
                new Location(world, 0, 64, 0),
                org.bukkit.generator.structure.Structure.STRONGHOLD,
                100,
                false
        );

        if (result == null) {
            result = world.locateNearestStructure(
                    new Location(world, 0, 64, 0),
                    org.bukkit.generator.structure.Structure.STRONGHOLD,
                    500,
                    false
            );
        }

        if (result == null) return null;

        Location strongholdLoc = result.getLocation();

        List<Location> frameBlocks = new ArrayList<>();
        int bx = strongholdLoc.getBlockX();
        int bz = strongholdLoc.getBlockZ();

        int startX = bx - 150, endX = bx + 150;
        int startZ = bz - 150, endZ = bz + 150;
        int startY = Math.max(world.getMinHeight(), -64);
        int endY = Math.min(64, world.getMaxHeight());

        for (int x = startX; x <= endX; x++)
            for (int z = startZ; z <= endZ; z++)
                for (int y = startY; y <= endY; y++)
                    if (world.getBlockAt(x, y, z).getType() == Material.END_PORTAL_FRAME)
                        frameBlocks.add(new Location(world, x, y, z));

        if (frameBlocks.isEmpty()) return null;

        double sumX = 0, sumY = 0, sumZ = 0;
        for (Location loc : frameBlocks) { sumX += loc.getX(); sumY += loc.getY(); sumZ += loc.getZ(); }
        int count = frameBlocks.size();

        return new Location(world, sumX / count + 0.5, sumY / count, sumZ / count + 0.5);
    }
}
