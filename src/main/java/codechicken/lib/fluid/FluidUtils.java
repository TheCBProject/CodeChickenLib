package codechicken.lib.fluid;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.FluidType;

public class FluidUtils {

    public static int B = FluidType.BUCKET_VOLUME;
    public static FluidStackTemplate water = new FluidStackTemplate(Fluids.WATER, 1000);
    public static FluidStackTemplate lava = new FluidStackTemplate(Fluids.LAVA, 1000);

    public static int getLuminosity(FluidStack stack, double density) {
        if (stack.isEmpty()) {
            return 0;
        }
        Fluid fluid = stack.getFluid();
        FluidType type = fluid.getFluidType();
        int light = type.getLightLevel(stack);
        if (type.isLighterThanAir()) {
            light = (int) (light * density);
        }
        return light;
    }
}
