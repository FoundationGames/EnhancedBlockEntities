package foundationgames.enhancedblockentities.client.model;

import foundationgames.enhancedblockentities.mixin.CachedUnbakedAccessor;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.model.ModelBakeSettings;
import net.minecraft.client.render.model.SimpleBlockStateModel;
import net.minecraft.util.Identifier;

import java.util.function.Function;

public class DynamicModelProvidingPlugin implements ModelLoadingPlugin, ModelModifier.OnLoadBlock {
    private final Function<ModelBakeSettings, DynamicUnbakedModel> model;
    private final Identifier id;

    public DynamicModelProvidingPlugin(Identifier id, Function<ModelBakeSettings, DynamicUnbakedModel> model) {
        this.model = model;
        this.id = id;
    }

    @Override
    public void initialize(ModelLoadingPlugin.Context ctx) {
        ctx.modifyBlockModelOnLoad().register(this);
    }

    @Override
    public BlockStateModel.UnbakedGrouped modifyModelOnLoad(BlockStateModel.UnbakedGrouped model, ModelModifier.OnLoadBlock.Context context) {
        BlockStateModel.Unbaked unbaked = null;
        if (model instanceof CachedUnbakedAccessor accessor) {
            unbaked = accessor.enhanced_bes$getDelegate();
        }
        if (unbaked instanceof SimpleBlockStateModel.Unbaked simple && simple.variant().modelId().equals(this.id)) {
            return this.model.apply(simple.variant().modelState().asModelBakeSettings()).cached();
        }
        return model;
    }
}
