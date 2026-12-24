package foundationgames.enhancedblockentities.client.render.gui;

import net.minecraft.block.BlockState;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.special.SpecialGuiElementRenderState;
import net.minecraft.client.render.model.BlockStateModel;
import org.jspecify.annotations.Nullable;

public record BakedSignGuiElementRenderState(
        BlockState blockState,
        BlockStateModel model,
        float upOffset,
        int x1,
        int y1,
        int x2,
        int y2,
        float scale,
        @Nullable ScreenRect scissorArea,
        @Nullable ScreenRect bounds
) implements SpecialGuiElementRenderState {
    public BakedSignGuiElementRenderState(
            BlockState blockState,
            BlockStateModel model,
            float upOffset,
            int x1,
            int y1,
            int x2,
            int y2,
            float scale,
            @Nullable ScreenRect scissorArea
    ) {
        this(blockState, model, upOffset, x1, y1, x2, y2, scale, scissorArea, SpecialGuiElementRenderState.createBounds(x1, y1, x2, y2, scissorArea));
    }
}
