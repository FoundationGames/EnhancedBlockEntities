package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.mixin.AbstractSignBlockEntityRenderAccessor;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.SignBlockEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;

public class SignBlockEntityRendererOverride extends BlockEntityRendererOverride {
    public SignBlockEntityRendererOverride() {}

    @Override
    public void render(BlockEntityRenderer<?, ?> renderer, BlockEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        if (state instanceof SignBlockEntityRenderState signState) {
            var blockState = signState.blockState;
            AbstractSignBlock block = (AbstractSignBlock) blockState.getBlock();
            var sign = (AbstractSignBlockEntityRenderAccessor) renderer;
            matrices.push();
            sign.enhanced_bes$applyTransforms(matrices, -block.getRotationDegrees(blockState), blockState);
            sign.enhanced_bes$renderText(signState, matrices, queue, true);
            sign.enhanced_bes$renderText(signState, matrices, queue, false);
            matrices.pop();
        }
    }
}
