package com.claba.petsnod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class PetsMod implements ModInitializer {
    public static final String MOD_ID = "petsnod";

    public static final Block PETS_CUBE = registerBlock("pets_cube",
            new Block(BlockBehaviour.Properties.of().strength(2.0f)));

    public static final CreativeModeTab PETS_GROUP = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            new ResourceLocation(MOD_ID, "pets"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(PETS_CUBE))
                    .title(Component.literal("Питомцы"))
                    .displayItems((params, output) -> output.accept(PETS_CUBE))
                    .build()
    );

    @Override
    public void onInitialize() {
    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation(MOD_ID, name), block);
    }

    private static Item registerBlockItem(String name, Block block) {
        return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, name),
                new BlockItem(block, new Item.Properties()));
    }
}
