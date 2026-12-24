package foundationgames.enhancedblockentities.client.model;

import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public class DynamicBakedModel implements BlockStateModel {
    private final BlockModelPart[] models;
    private final ModelSelector selector;
    private final DynamicModelEffects effects;

    private final ThreadLocal<int[]> activeModelIndices;
    private final ThreadLocal<BlockModelPart[]> displayedModels;

    public DynamicBakedModel(BlockModelPart[] models, ModelSelector selector, DynamicModelEffects effects) {
        this.models = models;
        this.selector = selector;
        this.effects = effects;

        this.activeModelIndices = ThreadLocal.withInitial(() -> new int[selector.displayedModelCount]);
        this.displayedModels = ThreadLocal.withInitial(() -> new BlockModelPart[selector.displayedModelCount]);
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockRenderView view, BlockPos pos, BlockState state, Random rng, Predicate<@Nullable Direction> cullTest) {
        var indices = this.activeModelIndices.get();
        var models = this.displayedModels.get();

        getSelector().writeModelIndices(view, state, pos, () -> rng, indices);
        for (int i = 0; i < indices.length; i++) {
            int modelIndex = indices[i];

            if (modelIndex >= 0) {
                models[i] = this.models[modelIndex];
            } else {
                models[i] = null;
            }
        }

        for (BlockModelPart model : models) {
            if (model != null) {
                model.emitQuads(emitter, cullTest);
            }
        }
    }

    @Override
    public @Nullable Object createGeometryKey(BlockRenderView view, BlockPos pos, BlockState state, Random random) {
        var indices = this.activeModelIndices.get();
        getSelector().writeModelIndices(view, state, pos, () -> random, indices);
        return new GeometryKey(this, Arrays.copyOf(indices, indices.length));
    }

    @Override
    public void addParts(Random random, List<BlockModelPart> parts) {
        parts.add(this.models[0]);
    }

    @Override
    public Sprite particleSprite() {
        return models[getSelector().getParticleModelIndex()].particleSprite();
    }

    @Override
    public Sprite particleSprite(BlockRenderView view, BlockPos pos, BlockState state) {
        return models[getSelector().getParticleModelIndex()].particleSprite();
    }

    public BlockModelPart[] getModels() {
        return models;
    }

    public ModelSelector getSelector() {
        return selector;
    }

    public DynamicModelEffects getEffects() {
        return effects;
    }

    private record GeometryKey(DynamicBakedModel model, int[] indices) {
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof GeometryKey other)) return false;
            return this.model == other.model && Arrays.equals(this.indices, other.indices);
        }

        @Override
        public int hashCode() {
            return 31 * System.identityHashCode(this.model) + Arrays.hashCode(this.indices);
        }
    }
}
