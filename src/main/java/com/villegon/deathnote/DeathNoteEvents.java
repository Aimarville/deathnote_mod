package com.villegon.deathnote;

import com.villegon.deathnote.items.DeathNoteItem;
import com.villegon.deathnote.items.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.Optional;
import java.util.UUID;

@EventBusSubscriber(modid = DeathNote.MODID)
public class DeathNoteEvents {

    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        ItemStack stack = event.getItemEntity().getItem();

        if (stack.getItem() instanceof DeathNoteItem) {
            Player currentPicker = event.getPlayer();
            UUID ownerUUID = stack.get(ModItems.OWNER_UUID.get());
/*
            // LÍNEA TEMPORAL PARA TESTEO SOLITARIO
            if (ownerUUID != null && ownerUUID.equals(currentPicker.getUUID())) {
                currentPicker.sendSystemMessage(Component.literal("DEBUG: Reconocido como dueño actual"));
            }
*/
            if (ownerUUID == null) {
                stack.set(ModItems.OWNER_UUID.get(), currentPicker.getUUID());
                currentPicker.displayClientMessage(Component.translatable("deathnote.message.chosen"), true);            } else if (!ownerUUID.equals(currentPicker.getUUID())) {
                Player previousOwner = currentPicker.level().getPlayerByUUID(ownerUUID);

                if (previousOwner != null && previousOwner.isAlive()) {
                    previousOwner.hurt(currentPicker.damageSources().magic(), Float.MAX_VALUE);
                }

                stack.set(ModItems.OWNER_UUID.get(), currentPicker.getUUID());
                currentPicker.displayClientMessage(Component.translatable("deathnote.message.claimed"), true);            }
        }
    }

    @SubscribeEvent
    public static void addWandererTrades(WandererTradesEvent event) {
        event.getRareTrades().add((entity, random) -> new MerchantOffer(
                new ItemCost(Items.EMERALD, 64),
                Optional.of(new ItemCost(ModItems.SHINIGAMI_FEATHER.get(), 32)),
                new ItemStack(ModItems.DEATH_NOTE_PAGE.get()),
                1, 1, 0.05f
        ));
    }
}
