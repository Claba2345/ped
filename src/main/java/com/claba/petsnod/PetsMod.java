package com.claba.petsmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PetsMod implements ModInitializer {
    public static final String MOD_ID = "petsmod";

    // --- БЛОК ---
    public static final Block PETS_CUBE = registerBlock("pets_cube",
            new Block(BlockBehaviour.Properties.of().strength(2.0f)));

    // --- МОБ ---
    public static final EntityType<CobbleGolemEntity> COBBLE_GOLEM = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(MOD_ID, "cobble_golem"),
            FabricEntityTypeBuilder.create(MobCategory.CREATURE, CobbleGolemEntity::new)
                    .dimensions(EntityDimensions.scalable(0.9f, 1.8f))
                    .trackRangeChunks(10)
                    .build()
    );

    // --- ЯЙЦО ПРИЗЫВА ---
    public static final Item COBBLE_GOLEM_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(MOD_ID, "cobble_golem_spawn_egg"),
            new SpawnEggItem(COBBLE_GOLEM, 0x7F7F7F, 0x4A4A4A, new Item.Properties())
    );

    // --- ВКЛАДКА КРЕАТИВА ---
    public static final CreativeModeTab PETS_GROUP = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            new ResourceLocation(MOD_ID, "pets"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(PETS_CUBE))
                    .title(Component.literal("Питомцы"))
                    .displayItems((params, output) -> {
                        output.accept(PETS_CUBE);
                        output.accept(COBBLE_GOLEM_SPAWN_EGG);
                    })
                    .build()
    );

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(COBBLE_GOLEM, CobbleGolemEntity.createAttributes());

        // Спавн голема при ПЕРВОМ входе игрока в мир
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            if (!player.getTags().contains("petsmod_has_miner_golem")) {
                player.addTag("petsmod_has_miner_golem");
                ServerLevel level = player.serverLevel();
                CobbleGolemEntity golem = COBBLE_GOLEM.create(level);
                if (golem != null) {
                    golem.setPos(player.getX() + 1.5, player.getY(), player.getZ());
                    golem.setOwnerUUID(player.getUUID());
                    level.addFreshEntity(golem);
                }
            }
        });
    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation(MOD_ID, name), block);
    }

    private static Item registerBlockItem(String name, Block block) {
        return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, name),
                new BlockItem(block, new Item.Properties()));
    }

    // ============================================================
    // ВНУТРЕННИЙ КЛАСС МОБА (PathfinderMob — без размножения)
    // ============================================================
    public static class CobbleGolemEntity extends PathfinderMob {
        private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
                SynchedEntityData.defineId(CobbleGolemEntity.class, EntityDataSerializers.OPTIONAL_UUID);

        public CobbleGolemEntity(EntityType<? extends CobbleGolemEntity> type, Level level) {
            super(type, level);
            this.setCustomName(Component.literal("Голем-шахтёр"));
            this.setCustomNameVisible(true);
            this.setPersistenceRequired();
        }

        // Ровно 10.0D ХП = 5 сердечек
        public static AttributeSupplier.Builder createAttributes() {
            return Mob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 10.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.25D)
                    .add(Attributes.ATTACK_DAMAGE, 6.0D)
                    .add(Attributes.FOLLOW_RANGE, 24.0D);
        }

        @Override
        protected void defineSynchedData() {
            super.defineSynchedData();
            this.entityData.set(DATA_OWNER, Optional.empty());
        }

        public void setOwnerUUID(UUID uuid) { this.entityData.set(DATA_OWNER, Optional.ofNullable(uuid)); }

        public UUID getOwnerUUID() { return this.entityData.get(DATA_OWNER).orElse(null); }

        public Player getOwner() {
            UUID id = getOwnerUUID();
            return id == null ? null : this.level().getPlayerByUUID(id);
        }

        @Override
        public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            UUID id = getOwnerUUID();
            if (id != null) tag.putUUID("Owner", id);
        }

        @Override
        public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            if (tag.hasUUID("Owner")) setOwnerUUID(tag.getUUID("Owner"));
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(1, new FollowOwnerGoal());
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
            this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
            this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
            // Кастомный goal для поиска и атаки монстров
            this.targetSelector.addGoal(1, new FindAndAttackMonstersGoal());
        }

        // PathfinderMob требует реализовать этот метод — должен быть public
        @Override
        public float getWalkTargetValue(BlockPos pos, LevelReader level) {
            return 0.0F;
        }

        // Кастомный goal для поиска монстров рядом с владельцем
        private class FindAndAttackMonstersGoal extends Goal {
            private LivingEntity target;
            private int searchCooldown;

            FindAndAttackMonstersGoal() {
                this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
            }

            @Override
            public boolean canUse() {
                Player owner = getOwner();
                if (owner == null) return false;

                if (searchCooldown > 0) {
                    searchCooldown--;
                    return false;
                }

                // Ищем монстров в радиусе 16 блоков от владельца
                List<Monster> monsters = CobbleGolemEntity.this.level().getEntitiesOfClass(
                        Monster.class,
                        owner.getBoundingBox().inflate(16.0)
                );

                for (Monster monster : monsters) {
                    if (monster.isAlive() && monster.distanceTo(owner) < 16.0) {
                        target = monster;
                        return true;
                    }
                }

                return false;
            }

            @Override
            public void start() {
                if (target != null) {
                    CobbleGolemEntity.this.setTarget(target);
                }
            }

            @Override
            public void tick() {
                if (target != null && target.isAlive()) {
                    CobbleGolemEntity.this.getLookControl().setLookAt(target);
                }
            }

            @Override
            public void stop() {
                target = null;
                searchCooldown = 20; // Пауза перед следующим поиском
                CobbleGolemEntity.this.setTarget(null);
            }
        }

        // Следование за владельцем + телепорт, если отошёл дальше 16 блоков
        private class FollowOwnerGoal extends Goal {
            FollowOwnerGoal() { this.setFlags(EnumSet.of(Goal.Flag.MOVE)); }

            @Override
            public boolean canUse() {
                Player owner = getOwner();
                return owner != null && owner.isAlive()
                        && CobbleGolemEntity.this.distanceTo(owner) > 3.0;
            }

            @Override
            public void tick() {
                Player owner = getOwner();
                if (owner == null) return;
                if (CobbleGolemEntity.this.distanceTo(owner) > 16.0) {
                    CobbleGolemEntity.this.teleportTo(owner.getX(), owner.getY(), owner.getZ());
                } else {
                    CobbleGolemEntity.this.getNavigation()
                            .moveTo(owner.getX(), owner.getY(), owner.getZ(), 1.1);
                }
            }
        }
    }
}
