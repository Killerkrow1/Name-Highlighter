package net.killerkrow.namehighlighter.util;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CrosshairNameState extends PersistentState {
    public final Map<UUID, String> playerNames = new HashMap<>();

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound namesNbt = new NbtCompound();
        playerNames.forEach((uuid, name) -> namesNbt.putString(uuid.toString(), name));
        nbt.put("CrosshairNames", namesNbt);
        return nbt;
    }

    public static CrosshairNameState createFromNbt(NbtCompound tag) {
        CrosshairNameState state = new CrosshairNameState();
        NbtCompound namesNbt = tag.getCompound("CrosshairNames");
        for (String key : namesNbt.getKeys()) {
            state.playerNames.put(UUID.fromString(key), namesNbt.getString(key));
        }
        return state;
    }

    public static CrosshairNameState getServerState(MinecraftServer server) {
        PersistentStateManager manager = server.getWorld(World.OVERWORLD).getPersistentStateManager();
        CrosshairNameState state = manager.getOrCreate(
                CrosshairNameState::createFromNbt,
                CrosshairNameState::new,
                "crosshair_names"
        );
        state.markDirty();
        return state;
    }
}