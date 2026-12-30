package com.example.skibidi.alliance;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AllianceUpgradeTableBlock extends Block {
    public static final Block ALLIANCE_UPGRADE_TABLE = Registry.register(
            Registries.BLOCK,
            Identifier.of("skibidi", "alliance_upgrade_table"),
            new AllianceUpgradeTableBlock(AbstractBlock.Settings.create().mapColor(MapColor.LAPIS_BLUE).strength(4.0f, 1200.0f).sounds(BlockSoundGroup.NETHERITE).luminance(s -> 8))
    );

    public static final Item ALLIANCE_UPGRADE_TABLE_ITEM = Registry.register(
            Registries.ITEM,
            Identifier.of("skibidi", "alliance_upgrade_table"),
            new BlockItem(ALLIANCE_UPGRADE_TABLE, new Item.Settings())
    );

    public AllianceUpgradeTableBlock(Settings settings) { super(settings); }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(e -> e.add(ALLIANCE_UPGRADE_TABLE_ITEM));
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            ItemStack held = player.getMainHandStack();
            if (held.isOf(AllianceItems.ANCIENT_LENS_SHARD) || held.isOf(AllianceItems.SONIC_RESONATOR) ||
                held.isOf(AllianceItems.GMAN_CORE_ARTIFACT) || held.isOf(AllianceItems.PARASITE_LAB_ARTIFACT) ||
                held.isOf(AllianceItems.TITAN_CAMERA_HEART)) {
                if (!player.isCreative()) held.decrement(1);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 12000, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 12000, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 12000, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 12000, 2));
                world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 1.0f, 1.2f);
                player.sendMessage(Text.literal("§b§l[Верстак Альянса] §fУлучшения Титана успешно применены на 10 минут!"), false);
            } else {
                player.sendMessage(Text.literal("§eВозьмите в руку любой артефакт с локаций и нажмите ПКМ по верстаку!"), false);
            }
        }
        return ActionResult.SUCCESS;
    }
}
