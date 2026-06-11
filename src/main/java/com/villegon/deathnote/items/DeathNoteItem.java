package com.villegon.deathnote.items;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WritableBookItem;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class DeathNoteItem extends WritableBookItem {
    public DeathNoteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand){
        ItemStack itemStack = player.getItemInHand(hand);

        // Abrir la GUI en el cliente; en el servidor solo contabilizar la estadística
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                player.inventoryMenu.broadcastChanges();
                mataBicho(level, player, itemStack);
            }
        }else {
            if (level.isClientSide) {
                Minecraft.getInstance().setScreen(new BookEditScreen(player, itemStack, hand));
            }
        }

        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
    }

    private void mataBicho(Level level, Player player, ItemStack itemStack) {
        WritableBookContent content = itemStack.get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (content == null || content.pages().isEmpty()) return;

        net.minecraft.locale.Language language = net.minecraft.locale.Language.getInstance();

        // Recorremos las páginas (o solo la primera con .get(0))
        boolean found = false;
        for (net.minecraft.server.network.Filterable<String> page : content.pages()) {
            // CORTAMOS el texto por cada salto de línea (Enter)
            String[] nombresEnPagina = page.raw().split("\\r?\\n");

            for (String nombreEscrito : nombresEnPagina) {
                String targetName = nombreEscrito.trim().toLowerCase();
                if (targetName.isEmpty()) continue;

                // Buscamos entidades en el área
                AABB area = player.getBoundingBox().inflate(100);
                List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, area);

                for (LivingEntity target : entities) {
                    String customName = target.getName().getString().toLowerCase();

                    String entityPath = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).getPath();

                    String translationKey = target.getType().getDescriptionId();
                    String translatedName = language.getOrDefault(translationKey).toLowerCase();

                    // Si el nombre de la línea coincide con el bicho
                    if ((customName.equals(targetName) || entityPath.equals(targetName) || translatedName.equals(targetName)) && target != player) {
                        if (level instanceof ServerLevel) {
                            // Rayo y muerte
                            target.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
                            found = true;

                            // Mensaje individual para cada ejecución
                            player.displayClientMessage(Component.translatable("deathnote.message.target_died", target.getName().getString()).withStyle(ChatFormatting.RED, ChatFormatting.DARK_RED), true);
                        }
                    }
                }
            }
        }
        if (found) {
            ItemStack offHandItem = player.getOffhandItem();
            if (offHandItem.is(ModItems.DEATH_NOTE_PAGE)) {
                offHandItem.shrink(1);
                player.displayClientMessage(Component.translatable("deathnote.message.page_consumed").withStyle(ChatFormatting.GRAY), false);
            }else {
                itemStack.shrink(1);
            }
        }

    }
}
