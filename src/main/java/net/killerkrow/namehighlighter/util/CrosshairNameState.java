package net.killerkrow.namehighlighter.util;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CrosshairNameState extends PersistentState {
    public final Map<UUID, String> customNames = new HashMap<>();

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound namesNbt = new NbtCompound();
        customNames.forEach((uuid, name) -> namesNbt.putString(uuid.toString(), name));
        nbt.put("CustomNames", namesNbt);
        return nbt;
    }

    public static CrosshairNameState createFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        CrosshairNameState state = new CrosshairNameState();
        NbtCompound namesNbt = tag.getCompound("CustomNames");
        for (String key : namesNbt.getKeys()) {
            state.customNames.put(UUID.fromString(key), namesNbt.getString(key));
        }
        return state;
    }

    private static final Type<CrosshairNameState> TYPE = new Type<>(
            CrosshairNameState::new,
            CrosshairNameState::createFromNbt,
            null
    );

    public static CrosshairNameState getServerState(MinecraftServer server) {
        PersistentStateManager manager = server.getWorld(World.OVERWORLD).getPersistentStateManager();
        CrosshairNameState state = manager.getOrCreate(TYPE, "crosshair_names");
        state.markDirty();
        return state;
    }
}