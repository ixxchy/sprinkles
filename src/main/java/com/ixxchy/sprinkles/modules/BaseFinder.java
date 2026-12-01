package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

import java.io.FileWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Counts storage blocks per loaded chunk and reports chunks that hit the threshold. */
public class BaseFinder extends Module {
    public static final Map<ChunkPos, Integer> flagged = new HashMap<>();
    /** World position of the on-screen waypoint for each flagged chunk (above the storage cluster). */
    public static final Map<ChunkPos, Vec3d> waypoints = new HashMap<>();
    private final Set<ChunkPos> announced = new HashSet<>();
    private int timer;

    public BaseFinder() {
        super("BaseFinder", "Flags chunks with lots of storage blocks.");
        settings.put("minBlocks", 6.0);
        settings.put("interval", 40.0);
        settings.put("logToFile", 1.0);
        settings.put("waypoints", 1.0);
    }

    @Override
    public void onDisable() {
        flagged.clear();
        waypoints.clear();
        announced.clear();
    }

    private static boolean isStorage(BlockEntity be) {
        return be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity
            || be instanceof ShulkerBoxBlockEntity || be instanceof HopperBlockEntity
            || be instanceof AbstractFurnaceBlockEntity || be instanceof DispenserBlockEntity;
    }

    @Override
    public void onTick() {
        if (++timer < num("interval")) return;
        timer = 0;

        int radius = mc.options.getViewDistance().getValue();
        ChunkPos center = mc.player.getChunkPos();

        for (int cx = center.x - radius; cx <= center.x + radius; cx++) {
            for (int cz = center.z - radius; cz <= center.z + radius; cz++) {
                WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) continue;

                int count = 0;
                double sumX = 0, sumZ = 0;
                int maxY = Integer.MIN_VALUE;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (!isStorage(be)) continue;
                    BlockPos bp = be.getPos();
                    count++;
                    sumX += bp.getX() + 0.5;
                    sumZ += bp.getZ() + 0.5;
                    maxY = Math.max(maxY, bp.getY());
                }

                ChunkPos pos = chunk.getPos();
                if (count >= num("minBlocks")) {
                    flagged.put(pos, count);
                    waypoints.put(pos, new Vec3d(sumX / count, maxY + 4.0, sumZ / count));
                    if (announced.add(pos)) report(pos, count);
                } else {
                    flagged.remove(pos);
                    waypoints.remove(pos);
                }
            }
        }
    }

    private void report(ChunkPos pos, int count) {
        int x = pos.getStartX() + 8, z = pos.getStartZ() + 8;
        Util.msg("Possible base: " + count + " storage blocks near " + x + ", " + z);
        if (on("logToFile")) {
            try (FileWriter w = new FileWriter(
                FabricLoader.getInstance().getGameDir().resolve("sprinkles-finds.txt").toFile(), true)) {
                w.write("x=" + x + " z=" + z + " blocks=" + count + System.lineSeparator());
            } catch (Exception ignored) {}
        }
    }
}
