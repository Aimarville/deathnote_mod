package com.villegon.deathnote.items;

import com.mojang.serialization.MapCodec;
import com.villegon.deathnote.DeathNote;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.WritableBookContent;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.UUID;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "deathnote");

    public static final DeferredHolder<Item, Item> DEATH_NOTE_BOOK = ITEMS.register("death_note_book",
            () -> new DeathNoteItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
                    .component(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(
                            List.of(
                                    //Primera pagina
                                    Filterable.passThrough("REGLAS:\n\n" +
                                            "1. Escribe el nombre del objetivo.\n" +
                                            "2. Al añadir un nombre hay que abrir y cerrar el inventario.\n" +
                                            "3. Para que la orden funciona hay que pulsar Shift + Click derecho con el libro en la mano."),
                                    //Segunda pagina
                                    Filterable.passThrough("4. El nombre del objetivo tiene que ser exacto, incluyendo mayúsculas y minúsculas.\n" +
                                            "5. Escribe los nombres a partir de la siguiente pagina")
                            )
                    ))));

    public static final DeferredHolder<Item, Item> SHINIGAMI_FEATHER = ITEMS.register("shinigami_feather",
            () -> new Item(new Item.Properties()
                    .rarity(Rarity.RARE)));

    public static final DeferredHolder<Item, Item> DEATH_NOTE_PAGE = ITEMS.register("death_note_page",
            () -> new Item(new Item.Properties()
                    .rarity(Rarity.RARE)));


    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "deathnote");

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddItemModifier>> ADD_ITEM =
            LOOT_MODIFIER_SERIALIZERS.register("add_item", () -> AddItemModifier.CODEC);

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, DeathNote.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> OWNER_UUID =
            DATA_COMPONENT_TYPES.register("owner_uuid", () -> DataComponentType.<UUID>builder()
                    .persistent(UUIDUtil.CODEC)
                    .build());
}
