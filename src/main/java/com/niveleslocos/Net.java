package com.niveleslocos;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Mensajes entre servidor y cliente. */
public final class Net {
    private Net() {}

    /** Servidor -> cliente: todos los datos del jugador. */
    public record SyncPayload(int[] data) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<SyncPayload> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(NivelesMod.MOD_ID, "sync"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncPayload> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.data().length);
                    for (int x : p.data()) {
                        buf.writeVarInt(x);
                    }
                },
                buf -> {
                    int n = buf.readVarInt();
                    int[] arr = new int[n];
                    for (int i = 0; i < n; i++) {
                        arr[i] = buf.readVarInt();
                    }
                    return new SyncPayload(arr);
                });

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Cliente -> servidor: comprar rangos de una habilidad. */
    public record BuyPayload(int tree, int perk, int count) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<BuyPayload> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(NivelesMod.MOD_ID, "buy"));

        public static final StreamCodec<RegistryFriendlyByteBuf, BuyPayload> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.tree());
                    buf.writeVarInt(p.perk());
                    buf.writeVarInt(p.count());
                },
                buf -> new BuyPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
