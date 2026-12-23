package com.gtnh.findit.util;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemKeys {

    public static int of(ItemStack stack) {
        var item = stack.getItem();
        int damage = item.isDamageable() ? 0 : stack.getItemDamage() & 0xFFFF;
        return Item.getIdFromItem(item) << 16 | damage;
    }
}
