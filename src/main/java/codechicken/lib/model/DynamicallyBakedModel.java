package codechicken.lib.model;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A simple cache around some dynamically loaded model.
 * <p>
 * Created by covers1624 on 7/26/26.
 */
public abstract class DynamicallyBakedModel<S> extends DynamicModel {

    private final Map<S, BakedState> parts = new ConcurrentHashMap<>();

    public DynamicallyBakedModel(Identifier identifier) {
        super(identifier);
    }

    /**
     * Collect this models parts.
     *
     * @param state  The model state.
     * @param output The parts to add to.
     */
    public final void collect(S state, List<BlockStateModelPart> output) {
        output.addAll(ensureBaked(state).parts);
    }

    /**
     * Get the material flags for this model.
     *
     * @param state The model state.
     * @return The flags.
     */
    public final int materialFlags(S state) {
        return ensureBaked(state).materialFlags;
    }

    /**
     * Called to bake your model into parts.
     *
     * @param state The state.
     * @return The baked parts.
     */
    protected abstract List<BlockStateModelPart> bake(S state);

    @Override
    protected void clear() {
        super.clear();
        parts.clear();
    }

    private BakedState ensureBaked(S state) {
        return parts.computeIfAbsent(state, e -> new BakedState(bake(e)));
    }

    private record BakedState(List<BlockStateModelPart> parts, int materialFlags) {

        public BakedState(List<BlockStateModelPart> parts) {
            int flags = 0;
            for (var part : parts) {
                flags |= part.materialFlags();
            }
            this(parts, flags);
        }
    }
}
