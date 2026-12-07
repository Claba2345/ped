package com.claba.petsmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

public class PetsMod implements ModInitializer {
    public static final String MOD_ID = "petsmod";

    public static final Block PETS_CUBE = registerBlock("pets_cube",
            new Block(BlockBehaviour.Properties.of().strength(2.0f)));

    public static final EntityType<CobbleGolemEntity> COBBLE_GOLEM = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(MOD_ID, "cobble_golem"),
            FabricEntityTypeBuilder.create(MobCategory.CREATURE, CobbleGolemEntity::new)
                    .dimensions(EntityDimensions.scalable(0.75f, 1.1f))
                    .trackRangeChunks(10)
                    .build()
    );

    public static final Item COBBLE_GOLEM_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(MOD_ID, "cobble_golem_spawn_egg"),
            new SpawnEggItem(COBBLE_GOLEM, 0x8B8B8B, 0x4E9A6E, new Item.Properties())
    );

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

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            if (!player.getTags().contains("petsmod_has_miner_golem")) {
                ServerLevel world = player.serverLevel();
                CobbleGolemEntity golem = COBBLE_GOLEM.create(world);
                if (golem != null) {
                    golem.moveTo(player.getX() + 1.5, player.getY(), player.getZ() + 1.5, player.getYRot(), 0.0F);
                    golem.setOwnerUUID(player.getUUID());
                    golem.setCustomName(Component.literal("Голем-шахтёр"));
                    golem.setCustomNameVisible(true);
                    world.addFreshEntity(golem);
                    player.addTag("petsmod_has_miner_golem");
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

    public static class CobbleGolemEntity extends Animal {
        @Nullable
        private UUID ownerUUID;

        public CobbleGolemEntity(EntityType<? extends Animal> entityType, Level world) {
            super(entityType, world);
            this.setCustomName(Component.literal("Голем-шахтёр"));
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Animal.createLivingAttributes()
                    .add(Attributes.MAX_HEALTH, 10.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.30D)
                    .add(Attributes.ATTACK_DAMAGE, 4.0D)
                    .add(Attributes.FOLLOW_RANGE, 24.0D);
        }

        public void setOwnerUUID(@Nullable UUID uuid) {
            this.ownerUUID = uuid;
        }

        @Nullable
        public UUID getOwnerUUID() {
            return this.ownerUUID;
        }

        @Nullable
        public LivingEntity getOwner() {
            if (this.ownerUUID == null) return null;
            return this.level().getPlayerByUUID(this.ownerUUID);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
            this.goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.15D, 4.0F, 2.0F));
            this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
            this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
            this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

            this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, true));
        }

        @Override
        public boolean canAttack(LivingEntity target) {
            if (target instanceof Player && this.ownerUUID != null && target.getUUID().equals(this.ownerUUID)) {
                return false;
            }
            return super.canAttack(target);
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            boolean damaged = super.hurt(source, amount);
            if (damaged && source.getEntity() instanceof LivingEntity attacker) {
                if (this.ownerUUID == null || !attacker.getUUID().equals(this.ownerUUID)) {
                    this.setTarget(attacker);
                } else {
                    this.setTarget(null);
                }
            }
            return damaged;
        }

        @Override
        public void onAddedToWorld() {
            super.onAddedToWorld();
            if (!this.level().isClientSide && this.ownerUUID == null) {
                Player nearest = this.level().getNearestPlayer(this, 10.0D);
                if (nearest != null) {
                    this.ownerUUID = nearest.getUUID();
                }
            }
        }

        @Override
        public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            if (this.ownerUUID != null) {
                tag.putUUID("OwnerUUID", this.ownerUUID);
            }
        }

        @Override
        public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            if (tag.hasUUID("OwnerUUID")) {
                this.ownerUUID = tag.getUUID("OwnerUUID");
            }
        }

        @Override
        public boolean isFood(ItemStack stack) {
            return false;
        }

        @Nullable
        @Override
        public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
            return null;
        }

        static class FollowOwnerGoal extends Goal {
            private final CobbleGolemEntity golem;
            private LivingEntity owner;
            private final double speedModifier;
            private final float startDistance;
            private final float stopDistance;
            private int timeToRecalcPath;

            public FollowOwnerGoal(CobbleGolemEntity golem, double speed, float startDist, float stopDist) {
                this.golem = golem;
                this.speedModifier = speed;
                this.startDistance = startDist;
                this.stopDistance = stopDist;
                this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
            }

            @Override
            public boolean canUse() {
                LivingEntity livingEntity = this.golem.getOwner();
                if (livingEntity == null || livingEntity.isSpectator()) return false;
        }
    }
}
