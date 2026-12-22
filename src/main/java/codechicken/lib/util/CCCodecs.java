package codechicken.lib.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.connection.ConnectionType;

/**
 * Created by covers1624 on 7/26/26.
 */
public class CCCodecs {

    public static final Codec<ItemStack> SINGLE_ITEM_CODEC = Codec.lazyInitialized(() ->
            RecordCodecBuilder.create(b -> b.group(
                            Item.CODEC.fieldOf("id").forGetter(ItemStack::typeHolder),
                            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemStack::getComponentsPatch))
                    .apply(b, (p_332614_, p_332615_) -> new ItemStack(p_332614_, 1, p_332615_))
            ));

    public static Codec<RegistryFriendlyByteBuf> embeddedPacket(RegistryAccess registryAccess) {
        return new PrimitiveCodec<>() {
            @Override
            public <T> DataResult<RegistryFriendlyByteBuf> read(DynamicOps<T> ops, T input) {
                return Codec.BYTE_BUFFER.read(ops, input)
                        .map(b -> new RegistryFriendlyByteBuf(
                                Unpooled.wrappedBuffer(b),
                                registryAccess,
                                ConnectionType.NEOFORGE
                        ));
            }

            @Override
            public <T> T write(DynamicOps<T> ops, RegistryFriendlyByteBuf buf) {
                buf.readerIndex(0);
                return Codec.BYTE_BUFFER.write(ops, buf.nioBuffer());
            }
        };
    }
}
