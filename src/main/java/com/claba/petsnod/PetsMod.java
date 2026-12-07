package com.claba.petsmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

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
                    .dimensions(EntityDimensions.scalable(0.9f, 1.8f)) // Размер хитбокса (подгони под модель)
                    .trackRangeChunks(10)
                    .build()
    );

    // --- ЯЙЦО ПРИЗЫВА ---
    public static final Item COBBLE_GOLEM_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(MOD_ID, "cobble_golem_spawn_egg"),
            new SpawnEggItem(COBBLE_GOLEM, 0x8B8B8B, 0x5A5A5A, new Item.Properties()) // Серые цвета (как булыжник)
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
        // 1. Регистрация характеристик (ХП и т.д.)
        FabricDefaultAttributeRegistry.register(COBBLE_GOLEM, CobbleGolemEntity.createAttributes());

        // 2. Настройка естественного спавна в мире (в любом биоме Верхнего мира)
        BiomeModifications.addSpawn(
                BiomeSelectors.foundInOverworld(),
                MobCategory.CREATURE,
                COBBLE_GOLEM,
                10, // Вес спавна (чем выше, тем чаще)
                1,  // Минимальное количество в группе
                2   // Максимальное количество в группе
        );
    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation(MOD_ID, name), block);
    }

    private static Item registerBlockItem(String name, Block block) {
        return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, name),
                new BlockItem(block, new Item.Properties()));
    }

    // ==========================================
    // ВНУТРЕННИЙ КЛАСС МОБА (Вся логика в одном файле)
    // ==========================================
    public static class CobbleGolemEntity extends Animal {
        public CobbleGolemEntity(EntityType<? extends Animal> entityType, Level world) {
            super(entityType, world);
        }

        // Регистрация ХП, скорости и других атрибутов
        public static AttributeSupplier.Builder createAttributes() {
            return Animal.createLivingAttributes()
                    .add(Attributes.MAX_HEALTH, 20.0D)       // 10 сердец
                    .add(Attributes.MOVEMENT_SPEED, 0.25D)   // Скорость ходьбы
                    .add(Attributes.FOLLOW_RANGE, 16.0D);    // Дальность обнаружения игрока
        }

        // Настройка ИИ
        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(0, new FloatGoal(this)); // Не тонуть
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D)); // Бродить, избегая воды
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F)); // Смотреть на игрока
        }

        @Override
        public boolean isFood(ItemStack stack) {
            return false; // Оставь false, или верни true для конкретного предмета, если хочешь его разводить
        }
    }
}
