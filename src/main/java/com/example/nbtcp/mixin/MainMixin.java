package com.example.nbtcp.mixin;

import com.example.nbtcp.Nbtcp;
import com.example.nbtcp.Protocol;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;

@Mixin(Main.class)
public class MainMixin {
    @Inject(method = "main", at = @At("HEAD"), cancellable = true)
    private static void injectMain(CallbackInfo ci) {
        ci.cancel();

        var port = 8000;

        try (var serverSocket = new ServerSocket(port)) {
            Nbtcp.LOGGER.info("started tcp server on port {}", port);

            while (true) {
                var socket = serverSocket.accept();

                new Thread(() -> {
                    try (socket) {
                        Nbtcp.LOGGER.debug("accepted connection");

                        var in = new DataInputStream(socket.getInputStream());
                        var out = new DataOutputStream(socket.getOutputStream());

                        var fromByte = in.readByte();
                        var from = Protocol.Nbt;
                        if (fromByte == 1) {
                            from = Protocol.Snbt;
                        }

                        var toByte = in.readByte();
                        var to = Protocol.Nbt;
                        if (toByte == 1) {
                            to = Protocol.Snbt;
                        }

                        Nbtcp.LOGGER.info("client requesting {} -> {}", from, to);

                        Tag tag;
                        if (from == Protocol.Snbt) {
                            var parser = TagParser.create(NbtOps.INSTANCE);
                            var input = in.readUTF();
                            tag = parser.parseFully(input);
                        } else {
                            tag = NbtIo.readUnnamedTag(in, NbtAccounter.unlimitedHeap());
                        }

                        if (to == Protocol.Snbt) {
                            out.writeUTF(tag.toString());
                        } else {
                            out.writeByte(tag.getId());
                            tag.write(out);
                        }
                    } catch (EOFException ignored) {
                        Nbtcp.LOGGER.debug("received eof");
                    } catch (Exception e) {
                        Nbtcp.LOGGER.error("caught exception", e);
                    } finally {
                        Nbtcp.LOGGER.debug("closed connection");
                    }
                }).start();
            }
        } catch (Exception e) {
            Nbtcp.LOGGER.error("caught exception", e);
        }
    }
}