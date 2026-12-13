package net.killerkrow.namehighlighter;

import com.mojang.brigadier.arguments.StringArgumentType;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.killerkrow.namehighlighter.config.CrosshairNameConfig;
import net.killerkrow.namehighlighter.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class NameHighlighter implements ModInitializer {
	public static final String MOD_ID = "namehighlighter";

	@Override
	public void onInitialize() {
		MidnightConfig.init(MOD_ID, CrosshairNameConfig.class);

		PayloadTypeRegistry.playS2C().register(SyncCrosshairNamesPayload.ID, SyncCrosshairNamesPayload.CODEC);

// Sync all saved names when a player joins the server
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			CrosshairNameState state = CrosshairNameState.getServerState(server);
			ServerPlayNetworking.send(handler.player, new SyncCrosshairNamesPayload(state.customNames));
		});

		//command registery
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(CommandManager.literal("crosshairname")
					.then(CommandManager.literal("set")
							.then(CommandManager.argument("name", StringArgumentType.greedyString())
									.executes(context -> {
										ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
										String rawName = StringArgumentType.getString(context, "name");
										MinecraftServer server = context.getSource().getServer();

										CrosshairNameState state = CrosshairNameState.getServerState(server);
										state.customNames.put(player.getUuid(), rawName);
										state.markDirty();

										SyncCrosshairNamesPayload payload = new SyncCrosshairNamesPayload(state.customNames);
										for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
											ServerPlayNetworking.send(p, payload);
										}

										context.getSource().sendFeedback(() ->
												Text.literal("Crosshair Name Has Been Set To: ").append(formatName(rawName)), false);
										return 1;
									})
							)
					)
					.then(CommandManager.literal("reset")
							.executes(context -> {
								ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
								MinecraftServer server = context.getSource().getServer();

								CrosshairNameState state = CrosshairNameState.getServerState(server);
								state.customNames.remove(player.getUuid());
								state.markDirty();

								SyncCrosshairNamesPayload payload = new SyncCrosshairNamesPayload(state.customNames);
								for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
									ServerPlayNetworking.send(p, payload);
								}

								context.getSource().sendFeedback(() -> Text.literal("Crosshair Name Has Been Reset."), false);
								return 1;
							})
					)
			);
		});
	}

	public static Text formatName(String raw) {
		return Text.literal(raw.replace('&', '§'));
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
