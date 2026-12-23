package com.gtnh.findit.service.itemfinder;

import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.gtnh.findit.FindIt;
import com.gtnh.findit.FindItConfig;
import com.gtnh.findit.IStackFilter;
import com.gtnh.findit.IStackFilter.IStackFilterProvider;
import com.gtnh.findit.service.blockfinder.BlockFoundResponse;
import com.gtnh.findit.util.ProtoUtils;

import codechicken.nei.recipe.StackInfo;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import crazypants.enderio.conduit.TileConduitBundle;
import gregtech.api.metatileentity.BaseMetaPipeEntity;
import io.netty.buffer.ByteBuf;

public class FindItemRequest implements IMessage {

    private ItemStack targetStack;
    private FluidStack targetFluidStack;
    private SearchCriteria criteria;
    private boolean highlightingEmptyItemStacks;
    private boolean searchInGTPipes;
    private boolean searchConduits;

    public FindItemRequest(ItemStack targetStack) {
        this(SearchCriteria.aspectsOf(targetStack));
        this.targetStack = targetStack;
        this.targetFluidStack = StackInfo.getFluid(targetStack);
    }

    public FindItemRequest(SearchCriteria criteria) {
        this.criteria = criteria;
        readConfig();
    }

    public FindItemRequest() {}

    // Fields added after the original ones go last, so that clients and servers of older versions can still talk to us.
    @Override
    public void fromBytes(ByteBuf buf) {
        this.targetStack = ProtoUtils.readItemStack(buf);
        this.targetFluidStack = StackInfo.getFluid(targetStack);

        if (buf.isReadable()) {
            this.highlightingEmptyItemStacks = buf.readBoolean();
            this.searchInGTPipes = buf.readBoolean();
            this.searchConduits = buf.readBoolean();
        } else {
            readConfig();
        }

        this.criteria = buf.isReadable() ? SearchCriteria.read(buf) : SearchCriteria.aspectsOf(targetStack);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ProtoUtils.writeItemStack(buf, this.targetStack);
        buf.writeBoolean(this.highlightingEmptyItemStacks);
        buf.writeBoolean(this.searchInGTPipes);
        buf.writeBoolean(this.searchConduits);
        this.criteria.write(buf);
    }

    private void readConfig() {
        this.highlightingEmptyItemStacks = FindItConfig.ITEM_HIGHLIGHTING_EMPTY_ITEMSTACKS;
        this.searchInGTPipes = FindItConfig.SEARCH_IN_GT_PIPES;
        this.searchConduits = FindItConfig.SEARCH_IN_ENDERIO_CONDUITS;
    }

    public boolean isExactStackSearch() {
        return this.targetStack != null && getAspects().isEmpty();
    }

    public boolean isEmpty() {
        return this.targetStack == null && this.criteria.isEmpty();
    }

    public Set<String> getAspects() {
        return this.criteria.getAspects();
    }

    public boolean matchesScannedAspects(EntityPlayer player, ItemStack stack) {
        return this.criteria.matchesScannedAspects(player, stack);
    }

    public boolean matchesItem(ItemStack stack) {
        if (this.targetStack != null && StackInfo.equalItemAndNBT(this.targetStack, stack, true)) return true;

        return this.criteria.matchesItem(stack);
    }

    public ItemStack getStackToFind() {
        return this.targetStack;
    }

    public boolean isFluidSatisfies(FluidStack fluid) {
        if (fluid == null || !this.highlightingEmptyItemStacks && fluid.amount == 0) return false;
        if (fluid.getFluid() == FluidRegistry.WATER && fluid.amount == 0) return false;

        if (this.criteria.matchesFluid(fluid.getFluid())) return true;

        return this.targetFluidStack != null && this.targetFluidStack.isFluidEqual(fluid);
    }

    public boolean isStackSatisfies(EntityPlayer player, ItemStack stack) {
        if (stack == null || !this.highlightingEmptyItemStacks && stack.stackSize == 0) return false;

        for (IStackFilterProvider provider : FindIt.INSTANCE.pluginsList) {
            IStackFilter filter = provider.getFilter(player, stack);
            if (filter != null && filter.matches(this)) {
                return true;
            }
        }

        return false;
    }

    public boolean isTileSatisfies(EntityPlayer player, TileEntity tileEntity) {
        if (FindIt.isGregTechLoaded() && !this.searchInGTPipes && tileEntity instanceof BaseMetaPipeEntity) {
            return false;
        }

        if (FindIt.isEnderIOLoaded() && !this.searchConduits && tileEntity instanceof TileConduitBundle) {
            return false;
        }

        for (IStackFilterProvider provider : FindIt.INSTANCE.pluginsList) {
            IStackFilter filter = provider.getFilter(player, tileEntity);
            if (filter != null && filter.matches(this)) {
                return true;
            }
        }

        return false;
    }

    public static class Handler implements IMessageHandler<FindItemRequest, BlockFoundResponse> {

        @Override
        public BlockFoundResponse onMessage(FindItemRequest message, MessageContext ctx) {
            if (!message.isEmpty()) {
                FindIt.getItemFindService().handleRequest(ctx.getServerHandler().playerEntity, message);
            }
            return null;
        }
    }
}
