package net.aevyx.client.mixin;

import net.minecraft.client.render.chunk.ChunkRendererRegion;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Stub — future hook for async chunk rebuild optimization.
 * Will intercept ChunkBuilder.BuiltChunk.RebuildTask.run() 
 * to prioritize visible chunks over occluded ones.
 */
@Mixin(targets = "net.minecraft.client.render.chunk.ChunkBuilder$BuiltChunk$RebuildTask")
public class MixinChunkRebuildTask {}
