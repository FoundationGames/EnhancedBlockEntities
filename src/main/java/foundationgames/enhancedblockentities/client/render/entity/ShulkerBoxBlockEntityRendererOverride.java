package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.EBEUtil;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.ShulkerBoxBlockEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class ShulkerBoxBlockEntityRendererOverride extends BlockEntityRendererOverride {
    private final Map<DyeColor, BlockStateModel> models = new HashMap<>();
    private final Consumer<Map<DyeColor, BlockStateModel>> modelMapFiller;

    public ShulkerBoxBlockEntityRendererOverride(Consumer<Map<DyeColor, BlockStateModel>> modelMapFiller) {
        this.modelMapFiller = modelMapFiller;
    }

    @Override
    public void render(BlockEntityRenderer<?, ?> renderer, BlockEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        if (models.isEmpty()) modelMapFiller.accept(models);
        if (state instanceof ShulkerBoxBlockEntityRenderState shulkerState) {
            Direction dir = shulkerState.facing;
            matrices.push();

            float animation = shulkerState.animationProgress;

            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(dir.getRotationQuaternion());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(270 * animation));
            matrices.translate(-0.5, -0.5, -0.5);

            matrices.translate(0, animation * 0.5f, 0);

            var lidModel = models.get(shulkerState.dyeColor);
            if (lidModel != null) {
                EBEUtil.renderBakedModel(queue, shulkerState.blockState, matrices, lidModel, shulkerState.lightmapCoordinates, OverlayTexture.DEFAULT_UV);
            }

            matrices.pop();
        }
    }

    @Override
    public void onModelsReload() {
        this.models.clear();
    }
}
