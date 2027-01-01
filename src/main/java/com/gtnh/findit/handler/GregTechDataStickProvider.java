package com.gtnh.findit.handler;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.gtnh.findit.IStackFilter;
import com.gtnh.findit.IStackFilter.IStackFilterProvider;

import gregtech.api.util.AssemblyLineUtils;
import gregtech.api.util.GTUtility;

public class GregTechDataStickProvider implements IStackFilterProvider {

    @Override
    public IStackFilter getFilter(EntityPlayer player, TileEntity tileEntity) {
        return null;
    }

    @Override
    public IStackFilter getFilter(EntityPlayer player, ItemStack stack) {
        if (!AssemblyLineUtils.isItemDataStick(stack)) {
            return null;
        }

        return request -> {
            ItemStack outputToFind = AssemblyLineUtils.getDataStickOutput(request.getStackToFind());
            if (outputToFind == null) return false;
            return GTUtility.areStacksEqual(outputToFind, AssemblyLineUtils.getDataStickOutput(stack));
        };
    }

}
