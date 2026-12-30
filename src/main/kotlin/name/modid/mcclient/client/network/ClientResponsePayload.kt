package name.modid.mcclient.client.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.codec.StreamCodec.composite
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

class ClientResponsePayload(
    val id: Int,
    val meta: Byte,
    val metaAdditionalFirst: Byte,
    val metaAdditionalTwo: Byte,
    val metaAdditionalThree: Byte,
) : CustomPacketPayload
{
    companion object {
        @JvmField
        val TYPE: CustomPacketPayload.Type<ClientResponsePayload> = CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("reliquary", "client_response"))
        @JvmField
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, ClientResponsePayload> = composite(
            ByteBufCodecs.INT, ClientResponsePayload::id,
            ByteBufCodecs.BYTE, ClientResponsePayload::meta,
            ByteBufCodecs.BYTE, ClientResponsePayload::metaAdditionalFirst,
            ByteBufCodecs.BYTE, ClientResponsePayload::metaAdditionalTwo,
            ByteBufCodecs.BYTE, ClientResponsePayload::metaAdditionalThree,
            ::ClientResponsePayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}