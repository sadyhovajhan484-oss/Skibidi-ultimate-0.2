package com.example.skibidi.alliance;

import com.mojang.serialization.MapCodec;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;
import java.util.Optional;

public class CameraBaseStructure extends Structure {
    public static final MapCodec<CameraBaseStructure> CODEC = createCodec(CameraBaseStructure::new);
    public static StructureType<CameraBaseStructure> TYPE;
    public static StructurePieceType PIECE_TYPE;

    public CameraBaseStructure(Config config) { super(config); }

    @Override
    public Optional<StructurePosition> getStructurePosition(Context context) {
        int x = context.chunkPos().getStartX();
        int z = context.chunkPos().getStartZ();
        int y = context.chunkGenerator().getHeightInGround(x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
        BlockPos pos = new BlockPos(x, y, z);
        return Optional.of(new StructurePosition(pos, collector -> collector.addPiece(new Piece(pos))));
    }

    @Override public StructureType<?> getType() { return TYPE; }

    public static void register() {
        TYPE = Registry.register(Registries.STRUCTURE_TYPE, Identifier.of("skibidi", "captured_camera_base"), () -> CODEC);
        PIECE_TYPE = Registry.register(Registries.STRUCTURE_PIECE, Identifier.of("skibidi", "captured_camera_base_piece"),
                (StructureContext ctx, net.minecraft.nbt.NbtCompound nbt) -> new Piece(new BlockPos(nbt.getInt("X"), nbt.getInt("Y"), nbt.getInt("Z"))));
    }

    public static class Piece extends StructurePiece {
        private final BlockPos origin;
        public Piece(BlockPos origin) {
            super(PIECE_TYPE, 0, new BlockBox(origin.getX(), origin.getY(), origin.getZ(), origin.getX() + 26, origin.getY() + 10, origin.getZ() + 42));
            this.origin = origin;
        }
        @Override protected void writeNbt(StructureContext context, net.minecraft.nbt.NbtCompound nbt) {
            nbt.putInt("X", origin.getX()); nbt.putInt("Y", origin.getY()); nbt.putInt("Z", origin.getZ());
        }
        @Override public void generate(StructureWorldAccess world, StructureAccessor structureAccessor, ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
            CameraBaseGenerator.buildCapturedCameraBase(world, origin, random);
        }
    }
}
