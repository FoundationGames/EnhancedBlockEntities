package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.client.model.ModelIdentifiers;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.EBEUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.state.BellBlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class BellBlockEntityRendererOverride extends BlockEntityRendererOverride {
    private BlockStateModel bellModel = null;

    @Override
    public void render(BlockEntityRenderer<?, ?> renderer, BlockEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        if (bellModel == null) bellModel = getBellModel();
        if (bellModel != null && state instanceof BellBlockEntityRenderState self) {
            float ringTicks = self.ringTicks;
            float bellPitch = 0.0F;
            float bellRoll = 0.0F;
            if (self.shakeDirection != null) {
                float swingAngle = MathHelper.sin(ringTicks / (float)Math.PI) / (4.0F + ringTicks / 3.0F);
                if (self.shakeDirection == Direction.NORTH) {
                    bellPitch = -swingAngle;
                } else if (self.shakeDirection == Direction.SOUTH) {
                    bellPitch = swingAngle;
                } else if (self.shakeDirection == Direction.EAST) {
                    bellRoll = -swingAngle;
                } else if (self.shakeDirection == Direction.WEST) {
                    bellRoll = swingAngle;
                }
            }
            matrices.push();
            matrices.translate(8f/16, 12f/16, 8f/16);
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(bellPitch));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(bellRoll));
            matrices.translate(-8f/16, -12f/16, -8f/16);
            EBEUtil.renderBakedModel(queue, self.blockState, matrices, bellModel, self.lightmapCoordinates, OverlayTexture.DEFAULT_UV);

            matrices.pop();
        }
    }

    private BlockStateModel getBellModel() {
        return MinecraftClient.getInstance().getBakedModelManager().getModel(ModelIdentifiers.key(ModelIdentifiers.BELL_BODY));
    }

    @Override
    public void onModelsReload() {
        bellModel = null;
    }
}
