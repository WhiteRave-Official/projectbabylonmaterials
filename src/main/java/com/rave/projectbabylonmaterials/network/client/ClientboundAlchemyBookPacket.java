package com.rave.projectbabylonmaterials.network.client;

import com.rave.projectbabylonmaterials.client.gui.screen.AlchemyBookScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public record ClientboundAlchemyBookPacket(List<ResourceLocation> discoveries) {
    public static void encode(ClientboundAlchemyBookPacket packet, FriendlyByteBuf buffer) {
        buffer.writeCollection(packet.discoveries, FriendlyByteBuf::writeResourceLocation);
    }

    public static ClientboundAlchemyBookPacket decode(FriendlyByteBuf buffer) {
        return new ClientboundAlchemyBookPacket(buffer.readList(FriendlyByteBuf::readResourceLocation));
    }

    public static void handle(ClientboundAlchemyBookPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> AlchemyBookScreen.open(Set.copyOf(packet.discoveries)));
        context.setPacketHandled(true);
    }
}
