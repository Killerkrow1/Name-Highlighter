package net.killerkrow.namehighlighter.util;

import net.killerkrow.namehighlighter.NameHighlighter;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record SyncCrosshairNamesPayload(Map<UUID, String> names) implements CustomPayload {
    public static final CustomPayload.Id<SyncCrosshairNamesPayload> ID =
            new CustomPayload.Id<>(Identifier.of(NameHighlighter.MOD_ID, "sync_crosshair_names"));

    public static final PacketCodec<RegistryByteBuf, SyncCrosshairNamesPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.map(HashMap::new, Uuids.PACKET_CODEC, PacketCodecs.STRING),
            SyncCrosshairNamesPayload::names,
            SyncCrosshairNamesPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}