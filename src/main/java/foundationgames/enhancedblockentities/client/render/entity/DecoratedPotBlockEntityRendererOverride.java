package foundationgames.enhancedblockentities.client.render.entity;

import com.google.common.collect.ImmutableMap;
import foundationgames.enhancedblockentities.client.model.ModelIdentifiers;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.EBEUtil;
import net.minecraft.block.DecoratedPotPattern;
import net.minecraft.block.DecoratedPotPatterns;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.DecoratedPotBlockEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import java.util.Map;

public class DecoratedPotBlockEntityRendererOverride extends BlockEntityRendererOverride {
    public static final float WOBBLE_STRENGTH = 1f / 64;

    private BlockStateModel baseModel = null;
    private Map<RegistryKey<DecoratedPotPattern>, BlockStateModel[]> potPatternModels = null;

    private void tryGetModels() {
        var models = MinecraftClient.getInstance().getBakedModelManager();

        if (this.baseModel == null) {
            this.baseModel = models.getModel(ModelIdentifiers.key(ModelIdentifiers.DECORATED_POT_BASE));
        }

        if (this.potPatternModels == null) {
            var builder = ImmutableMap.<RegistryKey<DecoratedPotPattern>, BlockStateModel[]>builder();

            Registries.DECORATED_POT_PATTERN.getKeys().forEach(k -> {
                var patternModelIDs = ModelIdentifiers.POTTERY_PATTERNS.get(k);
                BlockStateModel[] patternPerFaceModels = new BlockStateModel[patternModelIDs.length];

                for (int i = 0; i < patternModelIDs.length; i++) {
                    patternPerFaceModels[i] = models.getModel(ModelIdentifiers.key(patternModelIDs[i]));
                }

                builder.put(k, patternPerFaceModels);
            });

            this.potPatternModels = builder.build();
        }
    }

    @Override
    public void render(BlockEntityRenderer<?, ?> renderer, BlockEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        tryGetModels();

        if (state instanceof DecoratedPotBlockEntityRenderState pot) {
            matrices.push();

            var dir = pot.facing;

            matrices.translate(0.5f, 0, 0.5f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - EBEUtil.angle(dir)));
            matrices.translate(-0.5f, 0, -0.5f);

            var wobbleType = pot.wobbleType;
            if (wobbleType != null) {
                float tilt = pot.wobbleAnimationProgress;
                if (tilt >= 0.0F && tilt <= 1.0F) {
                    if (wobbleType == DecoratedPotBlockEntity.WobbleType.POSITIVE) {
                        float animPeriod = tilt * MathHelper.TAU;

                        float tiltX = -1.5f * (MathHelper.cos(animPeriod) + 0.5f) * MathHelper.sin(animPeriod * 0.5f);
                        matrices.multiply(RotationAxis.POSITIVE_X.rotation(tiltX * WOBBLE_STRENGTH), 0.5f, 0f, 0.5f);

                        float tiltZ = MathHelper.sin(animPeriod);
                        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(tiltZ * WOBBLE_STRENGTH), 0.5f, 0f, 0.5f);
                    } else {
                        float yaw = (1f - tilt) * MathHelper.sin(-tilt * 3 * MathHelper.PI) * 0.125f;
                        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(yaw), 0.5f, 0f, 0.5f);
                    }
                }
            }

            var sherds = pot.sherds;
            EBEUtil.renderBakedModel(queue, pot.blockState, matrices, this.baseModel, pot.lightmapCoordinates, OverlayTexture.DEFAULT_UV);

            EBEUtil.renderBakedModel(queue, pot.blockState, matrices,
                    this.potPatternModels.get(
                            sherds.back().map(DecoratedPotPatterns::fromSherd).orElse(DecoratedPotPatterns.BLANK)
                    )[0], pot.lightmapCoordinates, OverlayTexture.DEFAULT_UV);
            EBEUtil.renderBakedModel(queue, pot.blockState, matrices,
                    this.potPatternModels.get(
                            sherds.left().map(DecoratedPotPatterns::fromSherd).orElse(DecoratedPotPatterns.BLANK)
                    )[1], pot.lightmapCoordinates, OverlayTexture.DEFAULT_UV);
            EBEUtil.renderBakedModel(queue, pot.blockState, matrices,
                    this.potPatternModels.get(
                            sherds.right().map(DecoratedPotPatterns::fromSherd).orElse(DecoratedPotPatterns.BLANK)
                    )[2], pot.lightmapCoordinates, OverlayTexture.DEFAULT_UV);
            EBEUtil.renderBakedModel(queue, pot.blockState, matrices,
                    this.potPatternModels.get(
                            sherds.front().map(DecoratedPotPatterns::fromSherd).orElse(DecoratedPotPatterns.BLANK)
                    )[3], pot.lightmapCoordinates, OverlayTexture.DEFAULT_UV);

            matrices.pop();
        }
    }

    @Override
    public void onModelsReload() {
        this.baseModel = null;
        this.potPatternModels = null;
    }
}