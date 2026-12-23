package com.gtnh.findit.service.itemfinder;

import net.minecraft.client.Minecraft;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

public class ItemFoundResponse implements IMessage {

    private FindItemRequest request;

    public ItemFoundResponse(FindItemRequest request) {
        this.request = request;
    }

    public ItemFoundResponse() {}

    @Override
    public void fromBytes(ByteBuf buf) {
        request = new FindItemRequest();
        request.fromBytes(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        request.toBytes(buf);
    }

    public FindItemRequest getRequest() {
        return request;
    }

    public static class Handler implements IMessageHandler<ItemFoundResponse, IMessage> {

        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(ItemFoundResponse message, MessageContext ctx) {
            ClientItemFindService.getInstance().handleResponse(Minecraft.getMinecraft().thePlayer, message);
            return null;
        }
    }

}
