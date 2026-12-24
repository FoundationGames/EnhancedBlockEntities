package foundationgames.enhancedblockentities.client.model;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import net.minecraft.client.render.model.BakedGeometry;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BakedSimpleModel;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.model.GeometryBakedModel;
import net.minecraft.client.render.model.ModelBakeSettings;
import net.minecraft.client.render.model.ModelTextures;
import net.minecraft.client.render.model.ResolvableModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Identifier;

public class DynamicUnbakedModel implements BlockStateModel.Unbaked {
    private final Identifier[] models;
    private final ModelBakeSettings settings;
    private final ModelSelector selector;
    private final DynamicModelEffects effects;

    public DynamicUnbakedModel(Identifier[] models, ModelBakeSettings settings, ModelSelector selector, DynamicModelEffects effects) {
        this.models = models;
        this.settings = settings;
        this.selector = selector;
        this.effects = effects;
    }

    @Override
    public void resolve(ResolvableModel.Resolver resolver) {
        for (Identifier modelId : models) {
            if (modelId == null) continue;
            resolver.markDependency(modelId);
        }
    }

    @Override
    public BlockStateModel bake(Baker baker) {
        BlockModelPart[] baked = new BlockModelPart[models.length];
        boolean ao = effects.ambientOcclusion();
        for (int i = 0; i < models.length; i++) {
            Identifier id = models[i];
            BakedSimpleModel simpleModel = baker.getModel(id);
            ModelTextures textures = simpleModel.getTextures();
            Sprite particle = simpleModel.getParticleTexture(textures, baker);
            BakedGeometry geometry = simpleModel.bakeGeometry(textures, baker, settings);
            Multimap<Identifier, Identifier> badAtlases = null;
            for (BakedQuad quad : geometry.getAllQuads()) {
                Sprite quadSprite = quad.sprite();
                if (!quadSprite.getAtlasId().equals(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)) {
                    if (badAtlases == null) {
                        badAtlases = HashMultimap.create();
                    }
                    badAtlases.put(quadSprite.getAtlasId(), quadSprite.getContents().getId());
                }
            }
            if (badAtlases != null) {
                EnhancedBlockEntities.LOG.warn("Rejecting block model {}, since it contains sprites from outside of supported atlas: {}", id, badAtlases);
                baked[i] = baker.getBlockPart();
            } else {
                baked[i] = new GeometryBakedModel(geometry, ao, particle);
            }
        }
        return new DynamicBakedModel(baked, selector, effects);
    }
}
