package foundationgames.enhancedblockentities.client.render.gui;

import foundationgames.enhancedblockentities.util.EBEUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.render.SpecialGuiElementRenderer;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

public class BakedSignGuiElementRenderer extends SpecialGuiElementRenderer<BakedSignGuiElementRenderState> {
    public BakedSignGuiElementRenderer(VertexConsumerProvider.Immediate vertexConsumers) {
        super(vertexConsumers);
    }

    @Override
    public Class<BakedSignGuiElementRenderState> getElementClass() {
        return BakedSignGuiElementRenderState.class;
    }

    @Override
    protected void render(BakedSignGuiElementRenderState state, MatrixStack matrices) {
        MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_FLAT);
        // SpecialGuiElementRenderer translates to bottom-center (y=168) and scales by (s, s, -s).
        // Flip Y and Z to get (s, -s, s) matching 1.21.4, keeping block model Y-up and SOUTH front face facing camera.
        matrices.scale(1.0F, -1.0F, -1.0F);
        matrices.translate(-0.5F, state.upOffset(), -0.5F);
        EBEUtil.renderBakedModel(this.vertexConsumers, state.blockState(), matrices, state.model(), 15728880, OverlayTexture.DEFAULT_UV);
    }

    @Override
    protected String getName() {
        return "ebe_baked_sign";
    }
}
