package com.gtnh.findit.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.ChunkPosition;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

public class ProtoUtils {

    public static void writePositions(ByteBuf buf, List<ChunkPosition> positions) {
        buf.writeInt(positions.size());
        for (ChunkPosition pos : positions) {
            buf.writeInt(pos.chunkPosX);
            buf.writeInt(pos.chunkPosY);
            buf.writeInt(pos.chunkPosZ);
        }
    }

    public static void writeInts(ByteBuf buf, Set<Integer> values) {
        buf.writeInt(values.size());
        values.forEach(buf::writeInt);
    }

    public static Set<Integer> readInts(ByteBuf buf) {
        var values = new HashSet<Integer>();
        for (int left = buf.readInt(); left > 0; left--) {
            values.add(buf.readInt());
        }
        return values;
    }

    public static void writeStrings(ByteBuf buf, Set<String> values) {
        buf.writeInt(values.size());
        values.forEach(value -> ByteBufUtils.writeUTF8String(buf, value));
    }

    public static Set<String> readStrings(ByteBuf buf) {
        var values = new HashSet<String>();
        for (int left = buf.readInt(); left > 0; left--) {
            values.add(ByteBufUtils.readUTF8String(buf));
        }
        return values;
    }

    public static void writeItemStack(ByteBuf buf, ItemStack stack) {
        PacketBuffer packetBuffer = new PacketBuffer(buf);
        try {
            packetBuffer.writeItemStackToBuffer(stack);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<ChunkPosition> readPositions(ByteBuf buf) {
        int amount = buf.readInt();
        List<ChunkPosition> positions = new ArrayList<>();
        while (amount > 0) {
            final int x = buf.readInt();
            final int y = buf.readInt();
            final int z = buf.readInt();
            positions.add(new ChunkPosition(x, y, z));
            --amount;
        }
        return positions;
    }

    public static ItemStack readItemStack(ByteBuf buf) {
        PacketBuffer packetBuffer = new PacketBuffer(buf);
        try {
            return packetBuffer.readItemStackFromBuffer();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
