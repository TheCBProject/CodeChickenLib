package codechicken.lib.render;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.Optional;

import static codechicken.lib.CodeChickenLib.MOD_ID;

/**
 * Created by covers1624 on 7/6/26.
 */
public class CCRenderPipelines {

    public static final RenderPipeline SOLID_TRIANGLES = RenderPipelines.SOLID_BLOCK.toBuilder()
            .withVertexBinding(0, DefaultVertexFormat.BLOCK)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/solid_triangles"))
            .build();

    public static final RenderPipeline POSITION_COLOR = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true)) // Overwritten from DEBUG_FILLED_SNIPPET as we very much want depth here.
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/position_color"))
            .build();

    public static final RenderPipeline POSITION_COLOR_NO_DEPTH = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/position_color_no_depth"))
            .withDepthStencilState(Optional.empty())
            .build();
}
