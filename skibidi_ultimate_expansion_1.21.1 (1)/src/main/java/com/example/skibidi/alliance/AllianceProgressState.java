package com.example.skibidi.alliance;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

public class AllianceProgressState extends PersistentState {
    private boolean baseLiberated = false;

    public static AllianceProgressState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(AllianceProgressState::new, AllianceProgressState::fromNbt, null),
                "skibidi_alliance_progress"
        );
    }

    public static boolean isBaseLiberated(ServerWorld world) { return get(world).baseLiberated; }

    public static void setBaseLiberated(ServerWorld world, boolean value) {
        AllianceProgressState state = get(world);
        state.baseLiberated = value;
        state.markDirty();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putBoolean("BaseLiberated", baseLiberated);
        return nbt;
    }

    public static AllianceProgressState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        AllianceProgressState state = new AllianceProgressState();
        state.baseLiberated = nbt.getBoolean("BaseLiberated");
        return state;
    }
}
