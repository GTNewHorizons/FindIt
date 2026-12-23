package com.gtnh.findit.util;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.gtnh.findit.FindIt;
import com.gtnh.findit.service.itemfinder.SearchCriteria;

import codechicken.nei.ItemPanels;
import codechicken.nei.LayoutManager;
import codechicken.nei.NEIClientConfig;

public class SearchLine {

    public static final int MIN_LENGTH = 3;
    private static final int MAX_ITEMS = 4096;
    private static final int MAX_FLUIDS = 256;

    public static String read() {
        if (LayoutManager.searchField == null || NEIClientConfig.isHidden()) return "";
        return LayoutManager.searchField.text().trim().toLowerCase();
    }

    public static SearchCriteria itemCriteria(String text) {
        Set<String> aspects = FindIt.isThaumcraftLoaded() ? ThaumcraftAspects.named(text) : Collections.emptySet();
        if (!aspects.isEmpty() && (text.startsWith("%") || text.length() < MIN_LENGTH)) {
            return SearchCriteria.ofAspects(aspects);
        }
        if (isTooShort(text)) return null;

        var items = shownItems();
        var fluids = fluids(text);
        return isTooBroad(items, fluids) ? null : new SearchCriteria(items, fluids, aspects, text);
    }

    public static Set<Integer> shownItems() {
        return ItemPanels.itemPanel.realItems.stream().map(ItemKeys::of).collect(Collectors.toSet());
    }

    public static Set<String> fluids(String text) {
        return FluidRegistry.getRegisteredFluids().values().stream()
                .filter(fluid -> new FluidStack(fluid, 1).getLocalizedName().toLowerCase().contains(text))
                .map(Fluid::getName).collect(Collectors.toSet());
    }

    public static boolean isTooShort(String text) {
        return text.length() < MIN_LENGTH && warn("findit.search.too_short", MIN_LENGTH);
    }

    public static boolean isTooBroad(Set<?> items, Set<?> fluids) {
        return (items.size() > MAX_ITEMS || fluids.size() > MAX_FLUIDS) && warn("findit.search.too_broad");
    }

    private static boolean warn(String key, Object... args) {
        Minecraft.getMinecraft().thePlayer.addChatMessage(new ChatComponentTranslation(key, args));
        return true;
    }
}
