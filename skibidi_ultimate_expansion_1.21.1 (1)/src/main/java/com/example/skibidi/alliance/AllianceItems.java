package com.example.skibidi.alliance;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import java.util.List;

public class AllianceItems {
    public static final Item ANCIENT_LENS_SHARD = register("ancient_lens_shard",
            new ArtifactItem(Rarity.UNCOMMON, "§7Артефакт руин", "§8ПКМ: Ночное зрение и ускорение", (sw, user) -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 1));
            }, 180));

    public static final Item SONIC_RESONATOR = register("sonic_resonator",
            new ArtifactItem(Rarity.RARE, "§bАртефакт заброшенных деревень", "§8ПКМ: Мощная звуковая волна", (sw, user) -> {
                Box box = user.getBoundingBox().expand(8.0);
                for (Entity e : sw.getOtherEntities(user, box, ent -> ent instanceof LivingEntity)) {
                    e.damage(user.getDamageSources().magic(), 18.0f);
                    Vec3d push = e.getPos().subtract(user.getPos()).normalize().multiply(2.0);
                    e.addVelocity(push.x, 0.6, push.z);
                }
                sw.spawnParticles(ParticleTypes.SONIC_BOOM, user.getX(), user.getEyeY(), user.getZ(), 2, 0, 0, 0, 0);
            }, 120));

    public static final Item GMAN_CORE_ARTIFACT = register("gman_core_artifact",
            new ArtifactItem(Rarity.EPIC, "§6Артефакт разрушенных городов", "§8ПКМ: Плазменный луч Джи-Мэна", (sw, user) -> {
                Vec3d look = user.getRotationVector();
                for (int i = 1; i <= 28; i++) {
                    Vec3d p = user.getEyePos().add(look.multiply(i));
                    sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 6, 0.2, 0.2, 0.2, 0.02);
                }
                Box beam = user.getBoundingBox().stretch(look.multiply(28.0)).expand(2.2);
                for (Entity e : sw.getOtherEntities(user, beam, ent -> ent instanceof LivingEntity)) {
                    e.damage(user.getDamageSources().magic(), 42.0f);
                    e.setOnFireFor(6);
                }
            }, 100));

    public static final Item PARASITE_LAB_ARTIFACT = register("parasite_lab_artifact",
            new ArtifactItem(Rarity.EPIC, "§dАртефакт лаборатории туалетов", "§8ПКМ: Импульс Учёного и щит", (sw, user) -> {
                Box wave = user.getBoundingBox().expand(10.0);
                for (Entity e : sw.getOtherEntities(user, wave, ent -> ent instanceof LivingEntity)) {
                    e.damage(user.getDamageSources().magic(), 35.0f);
                }
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 300, 1));
                sw.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, user.getX(), user.getY() + 1, user.getZ(), 1, 0, 0, 0, 0);
            }, 100));

    public static final Item TITAN_CAMERA_HEART = register("titan_camera_heart",
            new ArtifactItem(Rarity.EPIC, "§9§lАртефакт базы Камераменов", "§8Усиливает призыв Альянса [R] и даёт мощь Титана", (sw, user) -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400, 2));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 1));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1));
            }, 160));

    private static Item register(String id, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of("skibidi", id), item);
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(ANCIENT_LENS_SHARD);
            entries.add(SONIC_RESONATOR);
            entries.add(GMAN_CORE_ARTIFACT);
            entries.add(PARASITE_LAB_ARTIFACT);
            entries.add(TITAN_CAMERA_HEART);
        });
    }

    @FunctionalInterface
    public interface ArtifactEffect { void apply(ServerWorld world, PlayerEntity user); }

    public static class ArtifactItem extends Item {
        private final String originLine;
        private final String descLine;
        private final ArtifactEffect effect;
        private final int cooldown;

        public ArtifactItem(Rarity rarity, String originLine, String descLine, ArtifactEffect effect, int cooldown) {
            super(new Item.Settings().maxCount(1).rarity(rarity).fireproof());
            this.originLine = originLine;
            this.descLine = descLine;
            this.effect = effect;
            this.cooldown = cooldown;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && world instanceof ServerWorld sw) {
                effect.apply(sw, user);
                world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.2f);
                user.getItemCooldownManager().set(this, cooldown);
            }
            return TypedActionResult.success(stack);
        }

        @Override
        public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
            tooltip.add(Text.literal(originLine));
            tooltip.add(Text.literal(descLine));
        }
    }
}
