package ru.talismanswap;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

public enum SwapMode {
    TALISMAN_SPHERE("Талисман ↔ Сфера", Items.TOTEM_OF_UNDYING, Items.PLAYER_HEAD),
    TALISMAN_TALISMAN("Талисман ↔ Талисман", Items.TOTEM_OF_UNDYING, Items.TOTEM_OF_UNDYING),
    SPHERE_SPHERE("Сфера ↔ Сфера", Items.PLAYER_HEAD, Items.PLAYER_HEAD);

    public final String title;
    public final Item first;
    public final Item second;

    SwapMode(String title, Item first, Item second) {
        this.title = title;
        this.first = first;
        this.second = second;
    }

    public SwapMode next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
