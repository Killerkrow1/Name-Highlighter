package net.killerkrow.namehighlighter;

import com.mojang.brigadier.arguments.StringArgumentType;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.killerkrow.namehighlighter.config.CrosshairNameConfig;
import net.killerkrow.namehighlighter.util.*;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class NameHighlighter implements ModInitializer {
	public static final String MOD_ID = "namehighlighter";

	@Override
	public void onInitialize() {
		MidnightConfig.init(MOD_ID, CrosshairNameConfig.class);

		//registers the S2C packet
		PayloadTypeRegistry.playS2C().register(SyncCrosshairNamesPayload.ID, SyncCrosshairNamesPayload.CODEC);

		//syncs saved names when a player joins
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			CrosshairNameState state = CrosshairNameState.getServerState(server);
			ServerPlayNetworking.send(handler.player, new SyncCrosshairNamesPayload(state.getAllNames()));
		});

		//registers the commands, both set name and the reset one
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(CommandManager.literal("crosshairname")
					.then(CommandManager.literal("reset")
							.executes(ctx -> {
								ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
								CrosshairNameState state = CrosshairNameState.getServerState(ctx.getSource().getServer());
								state.setName(player.getUuid(), null);

								syncToAll(ctx.getSource().getServer(), state);
								player.sendMessage(Text.literal("Crosshair Name Has Been Reset."), false);
								return 1;
							}))
					.then(CommandManager.literal("set")
					.then(CommandManager.argument("name", StringArgumentType.greedyString())
							.executes(ctx -> {
								ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
								String rawInput = StringArgumentType.getString(ctx, "name");

								CrosshairNameState state = CrosshairNameState.getServerState(ctx.getSource().getServer());
								state.setName(player.getUuid(), rawInput);

								syncToAll(ctx.getSource().getServer(), state);
								player.sendMessage(Text.literal("Crosshair Name Has Been Set To: ").append(parseFormattedText(rawInput)), false);
								return 1;
							}))
			));
		});
	}

	private void syncToAll(net.minecraft.server.MinecraftServer server, CrosshairNameState state) {
		SyncCrosshairNamesPayload payload = new SyncCrosshairNamesPayload(state.getAllNames());
		for (ServerPlayerEntity p : PlayerLookup.all(server)) {
			ServerPlayNetworking.send(p, payload);
		}
	}

	public static Text parseFormattedText(String raw) {
		//converts the & to that weird line so that minecraft formatting works, but && goes to & in case someone wants it
		String formatted = raw.replaceAll("&([0-9a-fA-Fk-oK-OrR])", "§$1").replace("&&", "&");
		return Text.literal(formatted);
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
