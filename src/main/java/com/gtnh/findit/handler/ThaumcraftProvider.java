package com.gtnh.findit.handler;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.gtnh.findit.IStackFilter;
import com.gtnh.findit.IStackFilter.IStackFilterProvider;
import com.gtnh.findit.util.ThaumcraftAspects;

import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.aspects.IAspectContainer;
import thaumcraft.api.aspects.IEssentiaContainerItem;

public class ThaumcraftProvider implements IStackFilterProvider {

    @Override
    public IStackFilter getFilter(EntityPlayer player, TileEntity tileEntity) {
        if (!(tileEntity instanceof IAspectContainer container)) return null;
        return filterContents(container.getAspects());
    }

    @Override
    public IStackFilter getFilter(EntityPlayer player, ItemStack stack) {
        if (stack.getItem() instanceof IEssentiaContainerItem container) {
            return filterContents(container.getAspects(stack));
        }

        return request -> request.matchesScannedAspects(player, stack);
    }

    private static IStackFilter filterContents(AspectList aspects) {
        if (aspects == null) return null;
        return request -> ThaumcraftAspects.contains(aspects, request.getAspects());
    }
}
