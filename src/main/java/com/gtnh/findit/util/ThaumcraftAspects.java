package com.gtnh.findit.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.gtnewhorizons.aspectrecipeindex.common.items.ItemAspect;

import cpw.mods.fml.common.Loader;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.aspects.IEssentiaContainerItem;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.crafting.ThaumcraftCraftingManager;
import thaumcraft.common.lib.research.ScanManager;

public class ThaumcraftAspects {

    private static final boolean ASPECT_RECIPE_INDEX = Loader.isModLoaded("aspectrecipeindex");
    private static final boolean TC_NEI_PLUGIN = Loader.isModLoaded("thaumcraftneiplugin");

    public static Set<String> of(ItemStack stack) {
        var item = stack.getItem();
        AspectList aspects = null;

        if (item instanceof IEssentiaContainerItem container) {
            aspects = container.getAspects(stack);
        } else if (ASPECT_RECIPE_INDEX && item instanceof ItemAspect) {
            var aspect = ItemAspect.getAspect(stack);
            if (aspect != null) return Collections.singleton(aspect.getTag());
        } else if (TC_NEI_PLUGIN && item instanceof com.djgiannuzz.thaumcraftneiplugin.items.ItemAspect) {
            aspects = com.djgiannuzz.thaumcraftneiplugin.items.ItemAspect.getAspects(stack);
        }

        if (aspects == null) return Collections.emptySet();

        return Arrays.stream(aspects.getAspects()).filter(Objects::nonNull).map(Aspect::getTag)
                .collect(Collectors.toSet());
    }

    public static Set<String> named(String text) {
        boolean prefixed = text.startsWith("%");
        var name = prefixed ? text.substring(1) : text;

        return Aspect.aspects.values().stream()
                .filter(aspect -> name.equalsIgnoreCase(aspect.getTag()) || prefixed && isCalled(aspect, name))
                .map(Aspect::getTag).collect(Collectors.toSet());
    }

    private static boolean isCalled(Aspect aspect, String name) {
        return Arrays.stream(aspect.getLocalizedDescription().split(","))
                .anyMatch(word -> word.trim().equalsIgnoreCase(name));
    }

    public static void removeUnknown(Set<String> tags) {
        tags.removeIf(tag -> Aspect.getAspect(tag) == null);
    }

    public static boolean contains(AspectList aspects, Set<String> tags) {
        for (String tag : tags) {
            if (aspects.getAmount(Aspect.getAspect(tag)) > 0) return true;
        }
        return false;
    }

    public static Predicate<ItemStack> scannedWith(EntityPlayer player, Set<String> tags) {
        var scanned = Thaumcraft.proxy.getScannedObjects().get(player.getCommandSenderName());
        if (scanned == null) return stack -> false;

        var lookup = new HashSet<>(scanned);
        var cache = new HashMap<Integer, Boolean>();
        return stack -> {
            if (stack.hasTagCompound()) return isScannedWith(stack, lookup, tags);

            int key = Item.getIdFromItem(stack.getItem()) << 16 | stack.getItemDamage() & 0xFFFF;
            return cache.computeIfAbsent(key, ignored -> isScannedWith(stack, lookup, tags));
        };
    }

    private static boolean isScannedWith(ItemStack stack, Set<String> scanned, Set<String> tags) {
        var aspects = ThaumcraftCraftingManager.getBonusTags(stack, ThaumcraftCraftingManager.getObjectTags(stack));
        if (aspects == null || !contains(aspects, tags)) return false;

        int hash = ScanManager.generateItemHash(stack.getItem(), stack.getItemDamage());
        return scanned.contains("@" + hash) || scanned.contains("#" + hash);
    }
}
