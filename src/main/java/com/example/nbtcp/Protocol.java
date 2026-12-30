package com.example.nbtcp;

import com.google.common.io.ByteStreams;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;

import java.io.IOException;

public enum Protocol {
    Nbt,
    Snbt;

    public Tag parse(byte[] bytes) throws CommandSyntaxException, IOException {
        if (this == Protocol.Snbt) {
            var parser = TagParser.create(NbtOps.INSTANCE);
            var input = new String(bytes);
            return parser.parseFully(input);
        } else {
            return NbtIo.readUnnamedTag(ByteStreams.newDataInput(bytes), NbtAccounter.unlimitedHeap());
        }
    }
}
