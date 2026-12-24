package foundationgames.enhancedblockentities.mixin.compat.sodium;

import foundationgames.enhancedblockentities.util.WorldUtil;
import foundationgames.enhancedblockentities.util.duck.ChunkRebuildTaskAccess;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkUpdateTypes;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation.UploadResourceBudget;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.executor.ChunkJobCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.minecraft.util.math.ChunkSectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * <p>Adapted from {@link foundationgames.enhancedblockentities.mixin.WorldRendererMixin}</p>
 */
@Pseudo
@Mixin(value = RenderSectionManager.class, remap = false)
public class RenderSectionManagerMixin {
    @Inject(method = "submitSectionTask(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/executor/ChunkJobCollector;Lnet/caffeinemc/mods/sodium/client/render/chunk/RenderSection;ILnet/caffeinemc/mods/sodium/client/render/chunk/compile/estimation/UploadResourceBudget;Z)V",
            at = @At("HEAD"), require = 0)
    private void enhanced_bes$compat_sodium$cacheUpdatingChunk(
            ChunkJobCollector collector, RenderSection section, int type, UploadResourceBudget budget, boolean important, CallbackInfo ci) {
        if (!section.isDisposed() && (ChunkUpdateTypes.isInitialBuild(type) || ChunkUpdateTypes.isRebuild(type)) && !WorldUtil.CHUNK_UPDATE_TASKS.isEmpty()) {
            var pos = ChunkSectionPos.from(section.getChunkX(), section.getChunkY(), section.getChunkZ());
            var task = WorldUtil.CHUNK_UPDATE_TASKS.remove(pos);
            if (task != null) {
                ((ChunkRebuildTaskAccess) section).enhanced_bes$appendTaskAfterRebuild(task);
            }
        }
    }

    @Inject(method = "updateSectionInfo(Lnet/caffeinemc/mods/sodium/client/render/chunk/RenderSection;Lnet/caffeinemc/mods/sodium/client/render/chunk/data/BuiltSectionInfo;)Z",
            at = @At("RETURN"), require = 0)
    private void enhanced_bes$compat_sodium$runPostRebuildTask(RenderSection section, BuiltSectionInfo info, CallbackInfoReturnable<Boolean> cir) {
        if (info != null) {
            ((ChunkRebuildTaskAccess) section).enhanced_bes$runAfterRebuildTask();
        }
    }
}
