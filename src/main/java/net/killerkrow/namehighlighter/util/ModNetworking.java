package net.killerkrow.namehighlighter.util;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.killerkrow.namehighlighter.NameHighlighter;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ModNetworking {
    public static final Identifier SYNC_NAMES_ID = new Identifier(NameHighlighter.MOD_ID, "sync_names");
    public static final Map<UUID, String> CLIENT_NAMES = new HashMap<>();

    public static void registerServerNetworking() {
        //syncs all the saved names to the new player when they join
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            syncToPlayer(handler.getPlayer(), server);
        });
    }

    public static void syncToPlayer(ServerPlayerEntity target, MinecraftServer server) {
        CrosshairNameState state = CrosshairNameState.getServerState(server);
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(state.playerNames.size());
        state.playerNames.forEach((uuid, name) -> {
            buf.writeUuid(uuid);
            buf.writeString(name);
        });
        ServerPlayNetworking.send(target, SYNC_NAMES_ID, buf);
    }

    public static void syncToAll(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            syncToPlayer(player, server);
        }
    }

    public static void registerClientNetworking() {
        ClientPlayNetworking.registerGlobalReceiver(SYNC_NAMES_ID, (client, handler, buf, responseSender) -> {
            int size = buf.readInt();
            Map<UUID, String> incoming = new HashMap<>();
            for (int i = 0; i < size; i++) {
                incoming.put(buf.readUuid(), buf.readString());
            }
            client.execute(() -> {
                CLIENT_NAMES.clear();
                CLIENT_NAMES.putAll(incoming);
            });
        });
    }
}