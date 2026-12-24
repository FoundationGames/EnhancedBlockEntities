package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.util.WorldUtil;
import foundationgames.enhancedblockentities.util.duck.AppearanceStateHolder;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.storage.ReadView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DecoratedPotBlockEntity.class)
public class DecoratedPotBlockEntityMixin implements AppearanceStateHolder {
    @Unique private volatile int enhanced_bes$modelState = 0;
    @Unique private volatile int enhanced_bes$renderState = 0;

    @Inject(method = "readData", at = @At("TAIL"))
    private void enhanced_bes$updateChunkOnPatternsLoaded(ReadView view, CallbackInfo ci) {
        var self = (DecoratedPotBlockEntity)(Object)this;

        if (self.getWorld() != null && self.getWorld().isClient()) {
            WorldUtil.rebuildChunk(self.getWorld(), self.getPos());
        }
    }

    @Inject(method = "onSyncedBlockEvent", at = @At(value = "RETURN", shift = At.Shift.BEFORE, ordinal = 0))
    private void enhanced_bes$updateOnWobble(int type, int data, CallbackInfoReturnable<Boolean> cir) {
        var self = (DecoratedPotBlockEntity)(Object)this;
        var world = self.getWorld();

        if (world == null || !world.isClient() || self.lastWobbleType == null) {
            return;
        }

        this.updateAppearanceState(1, world, self.getPos());

        long endTime = self.lastWobbleTime + self.lastWobbleType.lengthInTicks;
        WorldUtil.scheduleTimed(world, endTime,
                () -> {
                    var currentWorld = self.getWorld();
                    var currentWobbleType = self.lastWobbleType;
                    if (currentWorld != null && currentWobbleType != null
                            && currentWorld.getTime() >= self.lastWobbleTime + currentWobbleType.lengthInTicks) {
                        this.updateAppearanceState(0, currentWorld, self.getPos());
                    }
                });
    }

    @Override
    public int getModelState() {
        return enhanced_bes$modelState;
    }

    @Override
    public void setModelState(int state) {
        this.enhanced_bes$modelState = state;
    }

    @Override
    public int getRenderState() {
        return enhanced_bes$renderState;
    }

    @Override
    public void setRenderState(int state) {
        this.enhanced_bes$renderState = state;
    }
}
