package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.util.WorldUtil;
import foundationgames.enhancedblockentities.util.duck.ChunkRebuildTaskAccess;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.chunk.ChunkRendererRegionBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkBuilder.BuiltChunk.class)
public abstract class BuiltChunkMixin implements ChunkRebuildTaskAccess {
    @Shadow
    public abstract BlockPos getOrigin();

    private @Unique
    @Nullable volatile Runnable enhanced_bes$taskAfterRebuild = null;

    @Inject(method = "createRebuildTask", at = @At("HEAD"))
    private void enhanced_bes$attachPostRebuildTask(ChunkRendererRegionBuilder builder, CallbackInfoReturnable<ChunkBuilder.BuiltChunk.Task> cir) {
        if (!WorldUtil.CHUNK_UPDATE_TASKS.isEmpty()) {
            var pos = ChunkSectionPos.from(this.getOrigin());
            var task = WorldUtil.CHUNK_UPDATE_TASKS.remove(pos);
            if (task != null) {
                this.enhanced_bes$appendTaskAfterRebuild(task);
            }
        }
    }

    @Override
    public Runnable enhanced_bes$getTaskAfterRebuild() {
        return enhanced_bes$taskAfterRebuild;
    }

    @Override
    public void enhanced_bes$setTaskAfterRebuild(Runnable task) {
        enhanced_bes$taskAfterRebuild = task;
    }
}
