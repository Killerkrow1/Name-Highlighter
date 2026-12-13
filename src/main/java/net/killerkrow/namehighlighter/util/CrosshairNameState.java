package net.killerkrow.namehighlighter.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.PersistentStateType;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CrosshairNameState extends PersistentState {
    private final Map<UUID, String> names;

    public static final Codec<CrosshairNameState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING.xmap(UUID::fromString, UUID::toString), Codec.STRING)
                    .fieldOf("names")
                    .forGetter(state -> state.names)
    ).apply(instance, CrosshairNameState::new));

    public static final PersistentStateType<CrosshairNameState> TYPE = new PersistentStateType<>(
            "crosshair_names",
            CrosshairNameState::new,
            CODEC,
            DataFixTypes.LEVEL
    );

    public CrosshairNameState() {
        this.names = new HashMap<>();
    }

    private CrosshairNameState(Map<UUID, String> names) {
        this.names = new HashMap<>(names);
    }

    public void setName(UUID uuid, String rawFormattedName) {
        if (rawFormattedName == null || rawFormattedName.isEmpty()) {
            names.remove(uuid);
        } else {
            names.put(uuid, rawFormattedName);
        }
        markDirty(); // Ensures Minecraft saves this to disk on world save/exit
    }

    public String getRawName(UUID uuid) {
        return names.get(uuid);
    }

    public Map<UUID, String> getAllNames() {
        return names;
    }

    public static CrosshairNameState getServerState(MinecraftServer server) {
        PersistentStateManager manager = server.getWorld(World.OVERWORLD).getPersistentStateManager();
        return manager.getOrCreate(TYPE);
    }
}