package com.claba.petsmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class PetsMod implements ModInitializer {
    public static final String MOD_ID = "petsmod";

    public static final Block PETS_CUBE = registerBlock("pets_cube",
            new Block(BlockBehaviour.Properties.of().strength(2.0f)));

    public static final EntityType<CobbleGolemEntity> COBBLE_GOLEM = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(MOD_ID, "cobble_golem"),
            FabricEntityTypeBuilder.create(MobCategory.CREATURE, CobbleGolemEntity::new)
                    .dimensions(EntityDimensions.scalable(0.8f, 1.1f))
                    .trackRangeChunks(10)
                    .build()
    );

    public static final Item COBBLE_GOLEM_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(MOD_ID, "cobble_golem_spawn_egg"),
            new SpawnEggItem(COBBLE_GOLEM, 0x8B8B8B, 0x4E9A6E, new Item.Properties()) {
                @Override
                public InteractionResult useOn(UseOnContext context) {
                    InteractionResult result = super.useOn(context);
                    if (result.consumesAction() && context.getPlayer() != null && context.getPlayer().isCreative()) {
                        context.getItemInHand().shrink(1);
                    }
                    return result;
                }
            }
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
                    golem.setPos(player.getX() + 1.5, player.getY(), player.getZ() + 1.5);
                    golem.setOwnerUUID(player.getUUID());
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

    public static class CobbleGolemEntity extends PathfinderMob {
        @Nullable
        private UUID ownerUUID;

        public CobbleGolemEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level);
            this.setCustomName(Component.literal("Голем-шахтёр"));
            this.setCustomNameVisible(true);
            this.setPersistenceRequired();
        }

        public static AttributeSupplier.Builder createAttributes() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 10.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.28D)
                    .add(Attributes.ATTACK_DAMAGE, 4.0D)
                    .add(Attributes.FOLLOW_RANGE, 24.0D);
        }

        public void setOwnerUUID(@Nullable UUID uuid) { this.ownerUUID = uuid; }

        @Nullable
        public Player getOwner() { return this.ownerUUID == null ? null : this.level().getPlayerByUUID(this.ownerUUID); }

        @Override
        public void onAddedToWorld() {
            super.onAddedToWorld();
            if (!this.level().isClientSide && this.ownerUUID == null) {
                Player nearest = this.level().getNearestPlayer(this, 12.0D);
                if (nearest != null) this.ownerUUID = nearest.getUUID();
            }
        }

        @Override
        public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            if (this.ownerUUID != null) tag.putUUID("Owner", this.ownerUUID);
        }

        @Override
        public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            if (tag.hasUUID("Owner")) this.ownerUUID = tag.getUUID("Owner");
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(1, new FollowOwnerGoal());
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3D, true));
            this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8D));
            this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
            this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
            this.targetSelector.addGoal(1, new FindAndAttackMonstersGoal());
        }

        @Override
        public boolean canAttack(LivingEntity target) {
            if (target instanceof Player && this.ownerUUID != null && target.getUUID().equals(this.ownerUUID)) return false;
            return super.canAttack(target);
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            boolean damaged = super.hurt(source, amount);
            if (damaged && source.getEntity() instanceof LivingEntity attacker) {
                if (this.ownerUUID == null || !attacker.getUUID().equals(this.ownerUUID)) this.setTarget(attacker);
                else this.setTarget(null);
            }
            return damaged;
        }

        @Override
        public float getWalkTargetValue(BlockPos pos, LevelReader level) { return 0.0F; }

        private class FindAndAttackMonstersGoal extends Goal {
            private LivingEntity target;
            private int cooldown;

            FindAndAttackMonstersGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

            @Override
            public boolean canUse() {
                Player owner = getOwner();
                if (owner == null || cooldown-- > 0) return false;
                List<Monster> monsters = level().getEntitiesOfClass(Monster.class, owner.getBoundingBox().inflate(16.0));
                for (Monster m : monsters) {
                    if (m.isAlive()) { this.target = m; return true; }
                }
                return false;
            }

            @Override
            public void start() { setTarget(this.target); }

            @Override
            public void tick() { if (this.target != null && this.target.isAlive()) setTarget(this.target); }

            @Override
            public void stop() { this.target = null; this.cooldown = 20; setTarget(null); }
        }

        private class FollowOwnerGoal extends Goal {
            FollowOwnerGoal() { this.setFlags(EnumSet.of(Flag.MOVE)); }

            @Override
            public boolean canUse() {
                Player owner = getOwner();
                return owner != null && owner.isAlive() && distanceTo(owner) > 3.0F;
            }
                        @Override
            public void tick() {
                Player owner = getOwner();
                if (owner == null) return;
                if (distanceTo(owner) > 16.0F) teleportTo(owner.getX(), owner.getY(), owner.getZ());
                else getNavigation().moveTo(owner, 1.1D);
            }
        }
    }
}


