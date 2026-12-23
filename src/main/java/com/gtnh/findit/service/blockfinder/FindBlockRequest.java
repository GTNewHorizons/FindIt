package com.gtnh.findit.service.blockfinder;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.gtnh.findit.FindIt;
import com.gtnh.findit.util.ItemKeys;
import com.gtnh.findit.util.ProtoUtils;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class FindBlockRequest implements IMessage {

    private Block blockToFind;
    private int metaToFind;
    private Set<Integer> items = Collections.emptySet();
    private Set<Integer> itemIds;

    public FindBlockRequest(Block block, int meta) {
        this.blockToFind = block;
        this.metaToFind = meta;
    }

    public FindBlockRequest(Set<Integer> items) {
        this.blockToFind = Blocks.air;
        this.items = items;
    }

    public FindBlockRequest() {}

    @Override
    public void fromBytes(ByteBuf buf) {
        blockToFind = Block.getBlockById(buf.readShort());
        metaToFind = buf.readShort();
        if (buf.isReadable()) items = ProtoUtils.readInts(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeShort(Block.getIdFromBlock(blockToFind));
        buf.writeShort(metaToFind);
        ProtoUtils.writeInts(buf, items);
    }

    public boolean mayMatch(Block block) {
        if (items.isEmpty()) {
            return blockToFind.equals(block);
        }

        if (itemIds == null) {
            itemIds = items.stream().map(key -> key >>> 16).collect(Collectors.toSet());
        }
        return itemIds.contains(Block.getIdFromBlock(block));
    }

    public boolean matches(Block block, int meta) {
        if (items.isEmpty()) {
            return blockToFind.equals(block) && metaToFind == meta;
        }

        var item = Item.getItemFromBlock(block);
        return item != null && items.contains(ItemKeys.of(new ItemStack(item, 1, meta)));
    }

    public static class Handler implements IMessageHandler<FindBlockRequest, BlockFoundResponse> {

        @Override
        public BlockFoundResponse onMessage(FindBlockRequest message, MessageContext ctx) {
            if (message.blockToFind != Blocks.air || !message.items.isEmpty()) {
                FindIt.getBlockFindService().handleRequest(ctx.getServerHandler().playerEntity, message);
            }
            return null;
        }
    }
}
