package com.example.skibidi.alliance;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public class AllianceEntities {
    public static final EntityType<SkibidiMutantBossEntity> SKIBIDI_MUTANT_BOSS = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of("skibidi", "skibidi_mutant_boss"),
            EntityType.Builder.create(SkibidiMutantBossEntity::new, SpawnGroup.MONSTER).dimensions(1.4f, 3.2f).build()
    );

    public static final EntityType<AllianceAllyEntity> ALLIANCE_ALLY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of("skibidi", "alliance_ally"),
            EntityType.Builder.create(AllianceAllyEntity::new, SpawnGroup.CREATURE).dimensions(0.8f, 2.0f).build()
    );

    public static void register() {
        FabricDefaultAttributeRegistry.register(SKIBIDI_MUTANT_BOSS, SkibidiMutantBossEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ALLIANCE_ALLY, AllianceAllyEntity.createAttributes());
    }

    public static class SkibidiMutantBossEntity extends HostileEntity {
        private final ServerBossBar bossBar = new ServerBossBar(Text.literal("§4§lСкибиди-Мутант (Берсерк)"), BossBar.Color.PURPLE, BossBar.Style.NOTCHED_12);
        private int laserCooldown = 0;

        public SkibidiMutantBossEntity(EntityType<? extends HostileEntity> type, World world) {
            super(type, world);
            this.experiencePoints = 400;
        }

        public static DefaultAttributeContainer.Builder createAttributes() {
            return HostileEntity.createHostileAttributes()
                    .add(EntityAttributes.GENERIC_MAX_HEALTH, 850.0)
                    .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
                    .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 20.0)
                    .add(EntityAttributes.GENERIC_ARMOR, 14.0)
                    .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9);
        }

        @Override
        protected void initGoals() {
            this.goalSelector.add(1, new SwimGoal(this));
            this.goalSelector.add(2, new MeleeAttackGoal(this, 1.25, false));
            this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.8));
            this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
            this.targetSelector.add(1, new RevengeGoal(this));
            this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
            this.targetSelector.add(3, new ActiveTargetGoal<>(this, AllianceAllyEntity.class, true));
        }

        @Override
        public void tick() {
            super.tick();
            bossBar.setPercent(getHealth() / getMaxHealth());
            if (!getWorld().isClient && getTarget() != null && getTarget().isAlive()) {
                if (laserCooldown > 0) laserCooldown--;
                else if (squaredDistanceTo(getTarget()) < 625.0 && canSee(getTarget())) {
                    Vec3d dir = getTarget().getEyePos().subtract(getEyePos()).normalize();
                    SmallFireballEntity shot = new SmallFireballEntity(getWorld(), this, dir);
                    shot.setPosition(getX(), getEyeY(), getZ());
                    getWorld().spawnEntity(shot);
                    playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.3f, 0.8f);
                    laserCooldown = 35;
                }
            }
        }

        @Override
        public void onDeath(DamageSource damageSource) {
            super.onDeath(damageSource);
            if (!getWorld().isClient && getWorld() instanceof ServerWorld sw) {
                this.dropStack(new ItemStack(AllianceItems.TITAN_CAMERA_HEART));
                CameraBaseGenerator.triggerBaseLiberationAnimation(sw, getBlockPos());
            }
        }

        @Override public void onStartedTrackingBy(ServerPlayerEntity player) { super.onStartedTrackingBy(player); bossBar.addPlayer(player); }
        @Override public void onStoppedTrackingBy(ServerPlayerEntity player) { super.onStoppedTrackingBy(player); bossBar.removePlayer(player); }
    }

    public static class AllianceAllyEntity extends PathAwareEntity {
        private static final TrackedData<Integer> UNIT_TYPE = DataTracker.registerData(AllianceAllyEntity.class, TrackedDataHandlerRegistry.INTEGER);
        private static final TrackedData<Boolean> RESIDENT_MODE = DataTracker.registerData(AllianceAllyEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
        @Nullable private UUID ownerUuid;
        private int lifeTicks = 2400;

        public AllianceAllyEntity(EntityType<? extends PathAwareEntity> type, World world) { super(type, world); }

        public static DefaultAttributeContainer.Builder createAttributes() {
            return PathAwareEntity.createMobAttributes()
                    .add(EntityAttributes.GENERIC_MAX_HEALTH, 60.0)
                    .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
                    .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10.0)
                    .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
        }

        @Override
        protected void initDataTracker(DataTracker.Builder builder) {
            super.initDataTracker(builder);
            builder.add(UNIT_TYPE, 0);
            builder.add(RESIDENT_MODE, false);
        }

        @Override
        protected void initGoals() {
            this.goalSelector.add(1, new SwimGoal(this));
            this.goalSelector.add(2, new MeleeAttackGoal(this, 1.2, false));
            this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.8));
            this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f));
            this.targetSelector.add(1, new RevengeGoal(this));
            this.targetSelector.add(2, new ActiveTargetGoal<>(this, HostileEntity.class, true));
        }

        public void configureUnit(int unitType, @Nullable UUID owner) {
            dataTracker.set(UNIT_TYPE, unitType);
            this.ownerUuid = owner;
            boolean isBig = unitType >= 3 && unitType <= 5;
            boolean isSpider = unitType >= 6;
            double hp = isBig ? 160.0 : (isSpider ? 120.0 : 55.0);
            double dmg = isBig ? 22.0 : (isSpider ? 16.0 : 9.0);
            float scale = isBig ? 1.55f : (isSpider ? 1.3f : 1.0f);

            if (getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH) != null) {
                getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(hp);
                setHealth((float) hp);
            }
            if (getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE) != null) {
                getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(dmg);
            }
            if (getAttributeInstance(EntityAttributes.GENERIC_SCALE) != null) {
                getAttributeInstance(EntityAttributes.GENERIC_SCALE).setBaseValue(scale);
            }

            String nameKey = switch (unitType) {
                case 1 -> "§cСпикермен";
                case 2 -> "§5ТВ-мен";
                case 3 -> "§9§lБольшой Камерамен";
                case 4 -> "§c§lБольшой Спикермен";
                case 5 -> "§5§lБольшой ТВ-мен";
                case 6 -> "§9Камера-паук";
                case 7 -> "§cСпикер-паук";
                case 8 -> "§5ТВ-паук";
                default -> "§9Камерамен";
            };
            setCustomName(Text.literal(nameKey));
        }

        public void setResidentMode(boolean resident) { dataTracker.set(RESIDENT_MODE, resident); }
        public int getUnitType() { return dataTracker.get(UNIT_TYPE); }

        @Override
        public void tick() {
            super.tick();
            if (!getWorld().isClient && !dataTracker.get(RESIDENT_MODE)) {
                lifeTicks--;
                if (lifeTicks <= 0) discard();
                else if (ownerUuid != null && age % 40 == 0 && getTarget() == null) {
                    PlayerEntity owner = getWorld().getPlayerByUuid(ownerUuid);
                    if (owner != null && squaredDistanceTo(owner) > 144.0) getNavigation().startMovingTo(owner, 1.25);
                }
            }
        }

        @Override
        public void writeCustomDataToNbt(NbtCompound nbt) {
            super.writeCustomDataToNbt(nbt);
            nbt.putInt("UnitType", getUnitType());
            nbt.putBoolean("Resident", dataTracker.get(RESIDENT_MODE));
            if (ownerUuid != null) nbt.putUuid("Owner", ownerUuid);
        }

        @Override
        public void readCustomDataFromNbt(NbtCompound nbt) {
            super.readCustomDataFromNbt(nbt);
            configureUnit(nbt.getInt("UnitType"), nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null);
            setResidentMode(nbt.getBoolean("Resident"));
        }
    }
}
