package net.killerkrow.namehighlighter.util;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class CrosshairCommand {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("crosshairname")
                    .then(CommandManager.literal("set")
                            .then(CommandManager.argument("name", StringArgumentType.greedyString())
                                    .executes(context -> {
                                        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                                        String rawInput = StringArgumentType.getString(context, "name");
                                        //converts & to squiqlry line
                                        String formatted = rawInput.replace('&', '\u00A7');

                                        CrosshairNameState state = CrosshairNameState.getServerState(player.getServer());
                                        state.playerNames.put(player.getUuid(), formatted);
                                        state.markDirty();

                                        ModNetworking.syncToAll(player.getServer());
                                        player.sendMessage(Text.literal("Crosshair Name Has Been Set To: " + formatted), false);
                                        return 1;
                                    })
                            )
                    )
                    .then(CommandManager.literal("reset")
                            .executes(context -> {
                                ServerPlayerEntity player = context.getSource().getPlayerOrThrow();

                                CrosshairNameState state = CrosshairNameState.getServerState(player.getServer());
                                state.playerNames.remove(player.getUuid());
                                state.markDirty();

                                ModNetworking.syncToAll(player.getServer());
                                player.sendMessage(Text.literal("Crosshair Name Has Been Reset."), false);
                                return 1;
                            })
                    )
            );
        });
    }
}