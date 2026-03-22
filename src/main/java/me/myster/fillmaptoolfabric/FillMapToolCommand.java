package me.myster.fillmaptoolfabric;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class FillMapToolCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("fillmaptool")
                        .executes(context -> execute(context, 0))
                        .then(Commands.argument("mapId", IntegerArgumentType.integer())
                                      .executes(context ->
                                                        execute(context, IntegerArgumentType.getInteger(context, "mapId"))))
        );
    }

    private static int execute(CommandContext<CommandSourceStack> context, int mapId) {
        CommandSourceStack source = context.getSource();

        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("This command can only be used by a player."));
            return 0;
        }

        ItemStack itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (FillMapToolItem.isFillMapToolItem(itemStack)) {
            FillMapToolItem.setToolId(itemStack, mapId);
            FillMapToolItem.giveFilledMap(player, mapId);
        } else {
            FillMapToolItem.giveFillMapToolItem(player, mapId);
        }
        return 1;
    }
}