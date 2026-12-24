package foundationgames.enhancedblockentities.mixin;

import net.minecraft.client.render.model.BlockStateModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockStateModel.CachedUnbaked.class)
public interface CachedUnbakedAccessor {
    @Accessor("delegate")
    BlockStateModel.Unbaked enhanced_bes$getDelegate();
}
