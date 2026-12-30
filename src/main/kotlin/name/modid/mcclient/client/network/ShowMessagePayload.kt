package name.modid.mcclient.client.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.codec.StreamCodec.composite
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

data class ShowMessagePayload(
    val name_size: Float,
    val description_size: Float,
    val minHeight: Float,
    val maxWidth: Float,
    val name: String,
    val description: String,
    val is_has_response: Boolean,
    val id: Int
): CustomPacketPayload {
    companion object {
        @JvmField
        val TYPE: CustomPacketPayload.Type<ShowMessagePayload> = CustomPacketPayload.Type(Identifier.fromNamespaceAndPath("reliquary", "message_payload"))
        @JvmField
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, ShowMessagePayload> = composite(
            ByteBufCodecs.FLOAT, ShowMessagePayload::name_size,
            ByteBufCodecs.FLOAT, ShowMessagePayload::description_size,
            ByteBufCodecs.FLOAT, ShowMessagePayload::minHeight,
            ByteBufCodecs.FLOAT, ShowMessagePayload::maxWidth,
            ByteBufCodecs.STRING_UTF8, ShowMessagePayload::name,
            ByteBufCodecs.STRING_UTF8, ShowMessagePayload::description,
            ByteBufCodecs.BOOL, ShowMessagePayload::is_has_response,
            ByteBufCodecs.INT, ShowMessagePayload::id,
            ::ShowMessagePayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}