package name.modid.mcclient.client.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.codec.StreamCodec.composite
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

data class ClientHelloPayload(
    val mod_version: Int
) : CustomPacketPayload 
{
    companion object {
        @JvmField
        val TYPE: CustomPacketPayload.Type<ClientHelloPayload> = CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("reliquary", "client_hello_payload"))
        @JvmField
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, ClientHelloPayload> = composite(
            ByteBufCodecs.INT, ClientHelloPayload::mod_version,
            ::ClientHelloPayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}