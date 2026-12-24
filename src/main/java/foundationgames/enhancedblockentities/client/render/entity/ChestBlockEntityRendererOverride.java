package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.EBEUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LidOpenable;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.ChestBlockEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

import java.util.function.Function;
import java.util.function.Supplier;

public class ChestBlockEntityRendererOverride extends BlockEntityRendererOverride {
    private BlockStateModel[] models = null;
    private final Supplier<BlockStateModel[]> modelGetter;
    private final Function<BlockState, Integer> modelSelector;

    public ChestBlockEntityRendererOverride(Supplier<BlockStateModel[]> modelGetter, Function<BlockState, Integer> modelSelector) {
        this.modelGetter = modelGetter;
        this.modelSelector = modelSelector;
    }

    @Override
    public void render(BlockEntityRenderer<?, ?> renderer, BlockEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        if (models == null) models = modelGetter.get();
        if (state instanceof ChestBlockEntityRenderState chestState) {
            matrices.push();

            matrices.translate(0.5f, 0, 0.5f);
            Direction dir = chestState.blockState.get(ChestBlock.FACING);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - EBEUtil.angle(dir)));
            matrices.translate(-0.5f, 0, -0.5f);
            float yPiv = 9f / 16;
            float zPiv = 15f / 16;
            matrices.translate(0, yPiv, zPiv);
            float rot = chestState.lidAnimationProgress;
            rot = 1f - rot;
            rot = 1f - (rot * rot * rot);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rot * 90));
            matrices.translate(0, -yPiv, -zPiv);
            EBEUtil.renderBakedModel(queue, chestState.blockState, matrices, models[modelSelector.apply(chestState.blockState)], chestState.lightmapCoordinates, OverlayTexture.DEFAULT_UV);

            matrices.pop();
        }
    }

    public static LidOpenable getLidAnimationHolder(BlockEntity blockEntity, float tickDelta) {
        LidOpenable chest = (LidOpenable)blockEntity;

        BlockState state = blockEntity.getCachedState();
        if (state.contains(ChestBlock.CHEST_TYPE) && state.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
            BlockEntity neighbor = null;
            BlockPos pos = blockEntity.getPos();
            Direction facing = state.get(ChestBlock.FACING);
            switch (state.get(ChestBlock.CHEST_TYPE)) {
                case LEFT -> neighbor = blockEntity.getWorld().getBlockEntity(pos.offset(facing.rotateYClockwise()));
                case RIGHT -> neighbor = blockEntity.getWorld().getBlockEntity(pos.offset(facing.rotateYCounterclockwise()));
            }
            if (neighbor instanceof LidOpenable) {
                float nAnim = ((LidOpenable)neighbor).getAnimationProgress(tickDelta);
                if (nAnim > chest.getAnimationProgress(tickDelta)) {
                    chest = ((LidOpenable)neighbor);
                }
            }
        }

        return chest;
    }

    @Override
    public void onModelsReload() {
        this.models = null;
    }
}
