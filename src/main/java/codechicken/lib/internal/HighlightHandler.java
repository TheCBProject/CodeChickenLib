package codechicken.lib.internal;

import codechicken.lib.colour.EnumColour;
import codechicken.lib.render.CCRenderPipelines;
import codechicken.lib.render.RenderUtils;
import codechicken.lib.render.buffer.TransformingVertexConsumer;
import codechicken.lib.vec.Cuboid6;
import codechicken.lib.vec.Matrix4;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.submit.RenderPhaseKeys;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import static codechicken.lib.CodeChickenLib.MOD_ID;

/**
 * Created by covers1624 on 9/06/18.
 */
public class HighlightHandler {

    private static final CrashLock LOCK = new CrashLock("Already Initialized");

    private static final Cuboid6 BOX = Cuboid6.full.copy().expand(0.02);
    private static final float[] RED = EnumColour.RED.getColour(128).packArray();

    @Nullable
    public static BlockPos highlight;
    public static boolean useDepth = true;

    private static final RenderType box = RenderType.create(
            MOD_ID + ":box",
            RenderSetup.builder(CCRenderPipelines.POSITION_COLOR)
                    .createRenderSetup()
    );

    private static final RenderType boxNoDepth = RenderType.create(
            MOD_ID + ":box_no_depth",
            RenderSetup.builder(CCRenderPipelines.POSITION_COLOR_NO_DEPTH)
                    .createRenderSetup()
    );

    public static void init() {
        LOCK.lock();
        NeoForge.EVENT_BUS.addListener(HighlightHandler::extractRenderState);
        NeoForge.EVENT_BUS.addListener(HighlightHandler::submitCustomGeometry);
    }

    private static void extractRenderState(ExtractLevelRenderStateEvent event) {
        if (highlight != null) {
            event.getRenderState().setRenderData(
                    HighlightState.KEY,
                    new HighlightState(
                            highlight,
                            useDepth
                    )
            );
        }
    }

    private static void submitCustomGeometry(SubmitCustomGeometryEvent event) {
        var levelState = event.getLevelRenderState();
        var state = levelState.getRenderData(HighlightState.KEY);
        if (state == null) return;

        var cam = levelState.cameraRenderState.pos;
        var collector = event.getSubmitNodeCollector();
        var pStack = event.getPoseStack();

        pStack.pushPose();
        pStack.translate(state.pos.getX() - cam.x(), state.pos.getY() - cam.y(), state.pos.getZ() - cam.z());
        if (state.useDepth) {
            collector.submitCustomGeometry(pStack, box, HighlightHandler::bufferBox);
        } else {
            collector.cc$submitCustomGeometrySpecial(RenderPhaseKeys.ALWAYS_ON_TOP, pStack, boxNoDepth, HighlightHandler::bufferBox);
        }
        pStack.popPose();
    }

    private static void bufferBox(PoseStack.Pose pose, VertexConsumer r) {
        RenderUtils.bufferCuboidSolid(
                new TransformingVertexConsumer(r, new Matrix4(pose)),
                BOX,
                RED[0], RED[1], RED[2], RED[3]
        );
    }

    private record HighlightState(BlockPos pos, boolean useDepth) {

        private static final ContextKey<HighlightState> KEY = new ContextKey<>(Identifier.fromNamespaceAndPath(MOD_ID, "highlight_state"));
    }
}
