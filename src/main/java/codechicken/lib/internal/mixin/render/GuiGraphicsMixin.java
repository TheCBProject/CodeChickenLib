package codechicken.lib.internal.mixin.render;

import codechicken.lib.gui.render.CCGuiGraphicsExtractorExtension;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Created by covers1624 on 7/25/26.
 */
@Mixin (GuiGraphicsExtractor.class)
public class GuiGraphicsMixin implements CCGuiGraphicsExtractorExtension {
}
