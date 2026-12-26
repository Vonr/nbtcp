package com.example.nbtcp.mixin;

import com.example.nbtcp.Nbtcp;
import com.example.nbtcp.Protocol;
import com.google.common.io.ByteStreams;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.Main;
import org.apache.commons.io.charset.CharsetDecoders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;

@Mixin(Main.class)
public class MainMixin {
    @Inject(method = "main", at = @At("HEAD"), cancellable = true)
    private static void injectMain(CallbackInfo ci) {
        ci.cancel();

        var port = 8000;
        var prop = System.getProperty("nbtcp_port");
        if (prop != null) {
            try {
                port = Integer.parseInt(prop);
            } catch (NumberFormatException e) {
                Nbtcp.LOGGER.error("failed to parse -Dnbtcp_port {}", prop, e);
                return;
            }
        }

        try (var serverSocket = new ServerSocket(port)) {
            Nbtcp.LOGGER.info("started tcp server on port {}", serverSocket.getLocalPort());

            while (true) {
                var socket = serverSocket.accept();

                Nbtcp.EXECUTOR.execute(() -> {
                    try (socket) {
                        Nbtcp.LOGGER.debug("accepted connection");

                        var in = new DataInputStream(socket.getInputStream());
                        var out = new DataOutputStream(socket.getOutputStream());

                        var protocolByte = in.readByte();
                        var fromNibble = (byte) ((protocolByte & 0b1111_0000) >> 4);
                        var toNibble = (byte) (protocolByte & 0b0000_1111);
                        Protocol from, to;

                        if (fromNibble == 0) {
                            from = Protocol.Nbt;
                        } else if (fromNibble == 1) {
                            from = Protocol.Snbt;
                        } else {
                            return;
                        }

                        if (toNibble == 0) {
                            to = Protocol.Nbt;
                        } else if (toNibble == 1) {
                            to = Protocol.Snbt;
                        } else {
                            return;
                        }

                        var bytes = in.readNBytes(in.available());
                        Nbtcp.LOGGER.info("{} requesting {} -> {} of {} bytes", socket.getInetAddress(), from, to, bytes.length);

                        Tag tag;
                        try {
                            if (from == Protocol.Snbt) {
                                var parser = TagParser.create(NbtOps.INSTANCE);
                                var input = new String(bytes);
                                tag = parser.parseFully(input);
                            } else {
                                tag = NbtIo.readUnnamedTag(ByteStreams.newDataInput(bytes), NbtAccounter.unlimitedHeap());
                            }
                        } catch (Exception e) {
                            Nbtcp.LOGGER.debug("caught exception in parse");
                            return;
                        }

                        if (to == Protocol.Snbt) {
                            var byteOut = ByteStreams.newDataOutput();
                            byteOut.writeUTF(tag.toString());
                            var serialized = byteOut.toByteArray();
                            out.write(serialized, 2, serialized.length - 2);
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
                });
            }
        } catch (Exception e) {
            Nbtcp.LOGGER.error("caught exception", e);
        }
    }
}