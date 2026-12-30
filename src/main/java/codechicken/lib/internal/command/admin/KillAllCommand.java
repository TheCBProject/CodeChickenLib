package codechicken.lib.internal.command.admin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.covers1624.quack.collection.FastStream;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Enemy;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

import static codechicken.lib.math.MathHelper.floor;
import static net.minecraft.ChatFormatting.*;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * Created by covers1624 on 17/9/20.
 */
public class KillAllCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(literal("ccl")
                .then(literal("killall")
                        .requires(Commands.hasPermission(Commands.LEVEL_ADMINS))
                        .then(argument("entity", ResourceArgument.resource(context, Registries.ENTITY_TYPE))
                                .executes(ctx -> {
                                    EntityType<?> entityType = ResourceArgument.getEntityType(ctx, "entity").value();
                                    return killallForce(ctx, entityType, e -> Objects.equals(e.getType(), entityType));
                                })
                        )
                        .executes(ctx -> killallForce(ctx, null, e -> e instanceof Enemy))
                        .then(literal("gracefully")
                                .then(argument("entity", ResourceArgument.resource(context, Registries.ENTITY_TYPE))
                                        .executes(ctx -> {
                                            EntityType<?> entityType = ResourceArgument.getEntityType(ctx, "entity").value();
                                            return killAllGracefully(ctx, entityType, e -> Objects.equals(e.getType(), entityType));
                                        })
                                )
                                .executes(ctx -> killAllGracefully(ctx, null, e -> e instanceof Enemy))
                        )
                )
        );
    }

    private static int killAllGracefully(CommandContext<CommandSourceStack> ctx, @Nullable EntityType<?> type, Predicate<Entity> predicate) {
        return killEntities(ctx, type, predicate, (l, e) -> e.kill(l));
    }

    private static int killallForce(CommandContext<CommandSourceStack> ctx, @Nullable EntityType<?> type, Predicate<Entity> predicate) {
        return killEntities(ctx, type, predicate, (l, e) -> e.discard());
    }

    private static int killEntities(CommandContext<CommandSourceStack> ctx, @Nullable EntityType<?> type, Predicate<Entity> predicate, BiConsumer<ServerLevel, Entity> killFunc) {
        if (type == EntityTypes.PLAYER) {
            ctx.getSource().sendSuccess(
                    () -> Component.translatable("ccl.commands.killall.fail.player").withStyle(RED),
                    false);
            return 0;
        }
        CommandSourceStack source = ctx.getSource();
        ServerLevel world = source.getLevel();
        ServerChunkCache provider = world.getChunkSource();
        Object2IntMap<EntityType<?>> counts = new Object2IntOpenHashMap<>();
        counts.defaultReturnValue(0);
        List<Entity> entities = FastStream.of(world.getEntities().getAll())
                .filter(Objects::nonNull)
                .filter(predicate)
                .filter(e -> provider.hasChunk(floor(e.getX()) >> 4, floor(e.getZ()) >> 4))
                .toList();

        for (Entity e : entities) {
            killFunc.accept(world, e);
            int count = counts.getInt(e.getType());
            counts.put(e.getType(), count + 1);
        }

        List<EntityType<?>> order = new ArrayList<>(counts.keySet());
        order.sort(Comparator.comparingInt(counts::getInt));

        int total = 0;
        for (EntityType<?> t : order) {
            int count = counts.getInt(t);
            String name = BuiltInRegistries.ENTITY_TYPE.getKey(t).toString();
            ctx.getSource().sendSuccess(() -> Component.translatable("ccl.commands.killall.success.line", RED + name + RESET + " x " + AQUA + count), false);
            total += count;
        }
        if (order.isEmpty()) {
            ctx.getSource().sendSuccess(() -> Component.translatable("ccl.commands.killall.fail"), false);
        } else if (order.size() > 1) {
            int finalTotal = total;
            ctx.getSource().sendSuccess(() -> Component.translatable("ccl.commands.killall.success", AQUA.toString() + finalTotal + RESET), false);
        }
        return total;
    }

}
