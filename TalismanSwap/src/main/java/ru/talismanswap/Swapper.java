package ru.talismanswap;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

import java.util.Locale;

public final class Swapper {
    /** Номер "кнопки" для SlotActionType.SWAP, означающий левую руку. */
    private static final int OFFHAND_BUTTON = 40;
    /** Слоты PlayerScreenHandler: 9-35 инвентарь, 36-44 хотбар. */
    private static final int FIRST_SLOT = 9;
    private static final int LAST_SLOT = 44;

    private Swapper() {
    }

    public static void swap(MinecraftClient client, Config config) {
        if (client.player == null || client.interactionManager == null) return;
        PlayerScreenHandler handler = client.player.playerScreenHandler;
        // Открыт сундук или меню сервера - не кликаем
        if (client.player.currentScreenHandler != handler) return;

        SwapMode mode = config.mode;
        ItemStack offhand = client.player.getOffHandStack();

        boolean toSecond;
        if (mode.first == mode.second && !config.secondName.isBlank()
                && matches(offhand, mode.second, config.secondName)) {
            toSecond = false;
        } else {
            toSecond = matches(offhand, mode.first, config.firstName);
        }

        Item item = toSecond ? mode.second : mode.first;
        String name = toSecond ? config.secondName : config.firstName;

        for (int i = FIRST_SLOT; i <= LAST_SLOT; i++) {
            Slot slot = handler.slots.get(i);
            ItemStack stack = slot.getStack();
            if (!matches(stack, item, name)) continue;
            // Одинаковый предмет менять на себя бессмысленно
            if (ItemStack.areItemsAndComponentsEqual(stack, offhand)) continue;

            // Один ванильный клик: то же, что нажать F над слотом в инвентаре
            client.interactionManager.clickSlot(handler.syncId, slot.id, OFFHAND_BUTTON,
                    SlotActionType.SWAP, client.player);
            return;
        }
        client.player.sendMessage(Text.literal("§cНет предмета для свапа"), true);
    }

    private static boolean matches(ItemStack stack, Item item, String name) {
        if (stack.isEmpty() || !stack.isOf(item)) return false;
        return name.isBlank() || clean(stack.getName().getString()).contains(clean(name));
    }

    /** Убирает цветовые коды и регистр. */
    public static String clean(String text) {
        return text.replaceAll("§.", "").trim().toLowerCase(Locale.ROOT);
    }
}
