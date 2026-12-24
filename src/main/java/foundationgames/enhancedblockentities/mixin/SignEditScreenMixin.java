package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.EnhancedBlockEntityRegistry;
import foundationgames.enhancedblockentities.client.render.gui.BakedSignGuiElementRenderState;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SignEditScreen.class)
public class SignEditScreenMixin {
    @Inject(method = "renderSignBackground", at = @At("HEAD"), cancellable = true)
    private void enhanced_bes$renderBakedModelSign(DrawContext context, CallbackInfo ci) {
        SignEditScreen self = (SignEditScreen) (Object) this;
        BlockState state = self.blockEntity.getCachedState();

        boolean enhanceSigns = EnhancedBlockEntities.CONFIG.renderEnhancedSigns;

        if (!EnhancedBlockEntityRegistry.BLOCKS.contains(state.getBlock())) return;

        if (enhanceSigns) {
            var models = MinecraftClient.getInstance().getBakedModelManager().getBlockModels();
            float up = 0;
            if (state.contains(Properties.HORIZONTAL_FACING)) {
                state = state.with(Properties.HORIZONTAL_FACING, Direction.SOUTH);
                up += 5f/16;
            } else if (state.contains(Properties.ROTATION)) {
                state = state.with(Properties.ROTATION, 0);
            }

            var signModel = models.getModel(state);
            int centerX = self.width / 2;
            context.state.addSpecialElement(new BakedSignGuiElementRenderState(
                    state, signModel, up, centerX - 48, 66, centerX + 48, 168, 93.75f, context.scissorStack.peekLast()
            ));

            ci.cancel();
        }
    }
}
