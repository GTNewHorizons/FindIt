package com.gtnh.findit.service.itemfinder;

import java.util.Collections;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;

import com.gtnh.findit.FindIt;
import com.gtnh.findit.util.ItemKeys;
import com.gtnh.findit.util.ProtoUtils;
import com.gtnh.findit.util.ThaumcraftAspects;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

public class SearchCriteria {

    private final Set<Integer> items;
    private final Set<String> fluids;
    private final Set<String> aspects;
    private final String name;
    private Predicate<ItemStack> scannedAspects;

    public SearchCriteria(Set<Integer> items, Set<String> fluids, Set<String> aspects, String name) {
        this.items = items;
        this.fluids = fluids;
        this.aspects = aspects;
        this.name = name;
    }

    public static SearchCriteria variantsOf(ItemStack stack) {
        return new SearchCriteria(
                Collections.singleton(ItemKeys.of(stack)),
                Collections.emptySet(),
                Collections.emptySet(),
                "");
    }

    public static SearchCriteria ofAspects(Set<String> aspects) {
        return new SearchCriteria(Collections.emptySet(), Collections.emptySet(), aspects, "");
    }

    public static SearchCriteria aspectsOf(ItemStack stack) {
        boolean hasAspects = stack != null && FindIt.isThaumcraftLoaded();
        return ofAspects(hasAspects ? ThaumcraftAspects.of(stack) : Collections.emptySet());
    }

    static SearchCriteria read(ByteBuf buf) {
        var items = ProtoUtils.readInts(buf);
        var fluids = ProtoUtils.readStrings(buf);
        var aspects = ProtoUtils.readStrings(buf);
        if (FindIt.isThaumcraftLoaded()) ThaumcraftAspects.removeUnknown(aspects);
        return new SearchCriteria(items, fluids, aspects, ByteBufUtils.readUTF8String(buf));
    }

    void write(ByteBuf buf) {
        ProtoUtils.writeInts(buf, items);
        ProtoUtils.writeStrings(buf, fluids);
        ProtoUtils.writeStrings(buf, aspects);
        ByteBufUtils.writeUTF8String(buf, name);
    }

    public boolean isEmpty() {
        return items.isEmpty() && fluids.isEmpty() && aspects.isEmpty() && name.isEmpty();
    }

    public Set<String> getAspects() {
        return aspects;
    }

    public boolean matchesItem(ItemStack stack) {
        if (items.contains(ItemKeys.of(stack))) return true;

        return !name.isEmpty() && stack.hasDisplayName() && stack.getDisplayName().toLowerCase().contains(name);
    }

    public boolean matchesFluid(Fluid fluid) {
        return fluids.contains(fluid.getName());
    }

    public boolean matchesScannedAspects(EntityPlayer player, ItemStack stack) {
        if (aspects.isEmpty()) return false;
        if (scannedAspects == null) {
            scannedAspects = ThaumcraftAspects.scannedWith(player, aspects);
        }
        return scannedAspects.test(stack);
    }
}
