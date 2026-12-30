package com.example.skibidi.alliance;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;

public class CameraBaseGenerator {
    public static void registerCommand() {
        CommandRegistrationCallback.EVENT.register((CommandDispatcher<ServerCommandSource> dispatcher, net.minecraft.command.CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment environment) -> {
            dispatcher.register(CommandManager.literal("skibidi_spawn_camera_base")
                    .requires(src -> src.hasPermissionLevel(2))
                    .executes(ctx -> {
                        ServerWorld world = ctx.getSource().getWorld();
                        BlockPos pos = BlockPos.ofFloored(ctx.getSource().getPosition()).add(4, 0, 4);
                        buildCapturedCameraBase(world, pos, world.getRandom());
                        ctx.getSource().sendFeedback(() -> Text.literal("§9Захваченная база Камераменов создана на координатах " + pos.toShortString()), true);
                        return 1;
                    }));
        });
    }

    public static void buildCapturedCameraBase(StructureWorldAccess world, BlockPos origin, Random random) {
        int width = 26, height = 10, length = 42;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < length; z++) {
                    BlockPos p = origin.add(x, y, z);
                    boolean isEdge = x == 0 || x == width - 1 || z == 0 || z == length - 1 || y == 0 || y == height - 1;
                    world.setBlockState(p, isEdge ? ((x + z) % 4 == 0 ? Blocks.BLUE_CONCRETE.getDefaultState() : Blocks.POLISHED_DEEPSLATE.getDefaultState()) : Blocks.AIR.getDefaultState(), 3);
                }
            }
        }
        for (int x = width / 2 - 3; x <= width / 2 + 3; x++) {
            for (int y = 1; y <= 5; y++) world.setBlockState(origin.add(x, y, 0), Blocks.AIR.getDefaultState(), 3);
        }
        for (int z = 6; z <= 32; z += 8) {
            for (int y = 3; y <= 6; y++) {
                world.setBlockState(origin.add(1, y, z), Blocks.GLOWSTONE.getDefaultState(), 3);
                world.setBlockState(origin.add(1, y, z + 1), Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState(), 3);
                world.setBlockState(origin.add(width - 2, y, z), Blocks.GLOWSTONE.getDefaultState(), 3);
                world.setBlockState(origin.add(width - 2, y, z + 1), Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState(), 3);
            }
        }
        for (int room = 0; room < 2; room++) {
            int rz = 8 + room * 10;
            world.setBlockState(origin.add(3, 1, rz), Blocks.BLUE_BED.getDefaultState(), 3);
            world.setBlockState(origin.add(5, 1, rz), Blocks.CRAFTING_TABLE.getDefaultState(), 3);
            world.setBlockState(origin.add(6, 1, rz), Blocks.FURNACE.getDefaultState(), 3);
            world.setBlockState(origin.add(7, 1, rz), Blocks.CHEST.getDefaultState(), 3);
            if (world.getBlockEntity(origin.add(7, 1, rz)) instanceof ChestBlockEntity chest) {
                chest.setLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("skibidi", "chests/camera_base_loot")), random.nextLong());
            }
        }
        world.setBlockState(origin.add(width / 2, 1, length - 4), AllianceUpgradeTableBlock.ALLIANCE_UPGRADE_TABLE.getDefaultState(), 3);
        if (world instanceof ServerWorld sw) {
            AllianceEntities.SkibidiMutantBossEntity boss = AllianceEntities.SKIBIDI_MUTANT_BOSS.create(sw);
            if (boss != null) {
                boss.refreshPositionAndAngles(origin.getX() + width / 2.0, origin.getY() + 1.0, origin.getZ() + length - 8.0, 180.0f, 0.0f);
                sw.spawnEntity(boss);
            }
        }
    }

    public static void triggerBaseLiberationAnimation(ServerWorld world, BlockPos center) {
        AllianceProgressState.setBaseLiberated(world, true);
        world.spawnParticles(ParticleTypes.END_ROD, center.getX(), center.getY() + 2, center.getZ(), 120, 8.0, 4.0, 8.0, 0.1);
        world.playSound(null, center, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.AMBIENT, 2.0f, 1.0f);
        FireworkRocketEntity firework = new FireworkRocketEntity(EntityType.FIREWORK_ROCKET, world);
        firework.setPosition(center.getX(), center.getY() + 2, center.getZ());
        world.spawnEntity(firework);
        for (int i = 0; i < 8; i++) {
            AllianceEntities.AllianceAllyEntity resident = AllianceEntities.ALLIANCE_ALLY.create(world);
            if (resident != null) {
                resident.configureUnit(i % 4 == 0 ? 3 : 0, null);
                resident.setResidentMode(true);
                resident.refreshPositionAndAngles(center.getX() + world.getRandom().nextBetween(-6, 6), center.getY() + 1.0, center.getZ() + world.getRandom().nextBetween(-6, 6), 0.0f, 0.0f);
                world.spawnEntity(resident);
            }
        }
        world.getPlayers().forEach(p -> p.sendMessage(Text.literal("§9§l[БАЗА ОСВОБОЖДЕНА] §fКамерамены вернулись на базу! Живите здесь и призывайте Альянс клавишей §e[R]§f!"), false));
    }
}
